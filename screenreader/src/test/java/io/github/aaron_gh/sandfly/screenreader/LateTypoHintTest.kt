/*
 * Copyright 2026 SandFly contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */

package io.github.aaron_gh.sandfly.screenreader

import android.content.Context
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.textservice.SentenceSuggestionsInfo
import android.view.textservice.SpellCheckerSession
import android.view.textservice.SpellCheckerSession.SpellCheckerSessionListener
import android.view.textservice.SuggestionsInfo
import android.view.textservice.TextInfo
import android.view.textservice.TextServicesManager
import android.widget.EditText
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.TextComposer
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorAccessibilityHints
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.SpellChecker
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadow.api.Shadow

/** The number of typos in the hint of a text field focused before the spell checker answers. */
@RunWith(RobolectricTestRunner::class)
@Config(
  sdk = [34],
  shadows = [LateTypoHintTest.FakeTextServices::class, LateTypoHintTest.FakeSession::class],
)
class LateTypoHintTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private var proofread = true

  /** Composes a hint as NodeRoleHint does. */
  private val composer = TextComposer { node, _, _ ->
    val typos =
      if (proofread && node != null) AccessibilityNodeInfoUtils.getTypoCount(context, node) else 0
    if (typos > 0) "Double-tap to edit, $typos typos" else "Double-tap to edit"
  }

  @After
  fun tearDown() {
    SpellChecker.shutdown()
    listeners.clear()
  }

  private fun textField(text: String): AccessibilityNodeInfo {
    @Suppress("DEPRECATION") val node = AccessibilityNodeInfo.obtain()
    node.className = EditText::class.java.name
    node.text = text
    node.isAccessibilityFocused = true
    shadowOf(node).setRefreshReturnValue(true)
    return node
  }

  private fun focus(node: AccessibilityNodeInfo): Feedback.Speech =
    ProcessorAccessibilityHints.nodeEventToHint(
        AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED,
        AccessibilityNodeInfoCompat.wrap(node),
        context,
        composer,
      )
      .build()
      .speech()!!

  /** What is spoken after the focus utterance completes. */
  private fun spokenHint(focus: Feedback.Speech): String? =
    Pipeline.hintPart(focus).speech()!!.textToSpeak()?.toString()

  @Test
  fun hasTheTyposFoundBeforeTheFocusUtteranceCompletes() {
    val focus = focus(textField("helo wrld"))
    assertEquals("Double-tap to edit", focus.hint().toString())
    // Nothing is spoken by itself when the spell checker answers.
    assertNull(focus.textToSpeak())
    answer(0 to 4, 5 to 4)
    assertEquals("Double-tap to edit, 2 typos", spokenHint(focus))
    assertEquals(1, listeners.size)
  }

  @Test
  fun hasTheTyposFoundWhileTheHintWaitsForItsDelay() {
    val hint = Pipeline.hintPart(focus(textField("helo wrld"))).speech()!!
    answer(0 to 4)
    assertEquals("Double-tap to edit, 1 typos", hint.textToSpeak().toString())
  }

  @Test
  fun hasNoTyposIfTheSpellCheckerHasNotAnswered() {
    assertEquals("Double-tap to edit", spokenHint(focus(textField("helo wrld"))))
  }

  @Test
  fun hasNoTyposAfterProofreadIsRemoved() {
    val focus = focus(textField("helo wrld"))
    answer(0 to 4)
    proofread = false
    assertEquals("Double-tap to edit", spokenHint(focus))
  }

  @Test
  fun hasNoTyposAfterTheFieldIsGone() {
    val node = textField("helo wrld")
    val focus = focus(node)
    answer(0 to 4)
    shadowOf(node).setRefreshReturnValue(false)
    assertEquals("Double-tap to edit", spokenHint(focus))
  }

  @Test
  fun hasNoTyposAfterTheTextChanged() {
    val node = textField("helo wrld")
    val focus = focus(node)
    answer(0 to 4)
    node.text = "helo"
    assertEquals("Double-tap to edit", spokenHint(focus))
  }

  @Test
  fun hasNoTyposAfterFocusMoved() {
    val node = textField("helo wrld")
    val focus = focus(node)
    answer(0 to 4)
    node.isAccessibilityFocused = false
    assertEquals("Double-tap to edit", spokenHint(focus))
  }

  @Test
  fun hasTheTyposAtOnceForTextAlreadyChecked() {
    focus(textField("helo wrld"))
    answer(0 to 4)
    val focus = focus(textField("helo wrld"))
    assertEquals("Double-tap to edit, 1 typos", focus.hint().toString())
    assertNull(focus.lateHint())
  }

  @Implements(TextServicesManager::class)
  class FakeTextServices {
    @Implementation
    protected fun newSpellCheckerSession(
      bundle: Bundle?,
      locale: Locale?,
      listener: SpellCheckerSessionListener,
      referToSpellCheckerLanguageSettings: Boolean,
    ): SpellCheckerSession {
      listeners += listener
      return Shadow.newInstanceOf(SpellCheckerSession::class.java)
    }
  }

  @Implements(SpellCheckerSession::class)
  class FakeSession {
    @Implementation
    protected fun getSentenceSuggestions(textInfos: Array<TextInfo>, suggestionsLimit: Int) {}

    @Implementation protected fun close() {}
  }

  private companion object {
    val listeners = mutableListOf<SpellCheckerSessionListener>()

    /** Answers the latest check with typos at the given starts and lengths. */
    fun answer(vararg typos: Pair<Int, Int>) {
      val info = SuggestionsInfo(SuggestionsInfo.RESULT_ATTR_LOOKS_LIKE_TYPO, arrayOf("word"))
      listeners
        .last()
        .onGetSentenceSuggestions(
          arrayOf(
            SentenceSuggestionsInfo(
              Array(typos.size) { info },
              IntArray(typos.size) { typos[it].first },
              IntArray(typos.size) { typos[it].second },
            )
          )
        )
    }
  }
}
