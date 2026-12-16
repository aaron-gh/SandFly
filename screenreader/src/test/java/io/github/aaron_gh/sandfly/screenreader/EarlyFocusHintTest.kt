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

import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.TextComposer
import io.github.aaron_gh.sandfly.screenreader.compositor.EarlyFocusMatch
import io.github.aaron_gh.sandfly.screenreader.compositor.EarlyFocusSpeech
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorAccessibilityHints
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.NavigationAction
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.AccessibilityFocusActionHistory
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo
import io.github.aaron_gh.sandfly.screenreader.interpreters.HintEventInterpreter
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** The usage hint of focus spoken before the app's focus event arrives. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EarlyFocusHintTest {
  private val context = RuntimeEnvironment.getApplication()
  private var now = 100L
  private val earlyFocusSpeech = EarlyFocusSpeech { now }
  private val recorded = mutableListOf<Interpretation>()
  private lateinit var interpreter: HintEventInterpreter
  private var composed = 0

  /** Composes a hint as AccessibilityFocusHint does: only for a node with focus. */
  private val composer = TextComposer { node, _, _ ->
    composed++
    if (node != null && node.isAccessibilityFocused) "Double-tap to activate" else ""
  }

  @Before
  fun setUp() {
    FormFactorUtils.initialize(context)
    interpreter = HintEventInterpreter(context)
    interpreter.setActorState(
      ActorState(
        ActorStateWritable(
          null,
          null,
          null,
          null,
          AccessibilityFocusActionHistory(context).reader,
          null,
          null,
          null,
          null,
          null,
          null,
          null,
          null,
          null,
        )
      )
    )
    interpreter.setEarlyFocusSpeech(earlyFocusSpeech)
    interpreter.setPipelineInterpretationReceiver { _, _, interpretation, _ ->
      if (interpretation != null) recorded.add(interpretation)
      true
    }
  }

  private fun node(): AccessibilityNodeInfo =
    AccessibilityNodeInfo.obtain(View(context)).apply {
      text = "Item"
      isEnabled = true
      isClickable = true
      shadowOf(this).setRefreshReturnValue(true)
    }

  private fun focusEvent(node: AccessibilityNodeInfo, time: Long): AccessibilityEvent =
    AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED).apply {
      eventTime = time
      shadowOf(this).setSourceNode(node)
    }

  private fun swipe(granularity: CursorGranularity? = null, muted: Boolean = false) =
    FocusActionInfo.builder()
      .setSourceAction(FocusActionInfo.LOGICAL_NAVIGATION)
      .setForceMuteFeedback(muted)
      .setNavigationAction(
        NavigationAction.Builder()
          .setAction(NavigationAction.DIRECTIONAL_NAVIGATION)
          .apply { if (granularity != null) setOriginalNavigationGranularity(granularity) }
          .build()
      )
      .build()

  private fun feedback(interpretation: Interpretation): Feedback.Part? =
    ProcessorAccessibilityHints.toFeedback(
        Mappers.Variables(context, null, interpretation, null),
        0,
        context,
        composer,
      )
      ?.build()

  private fun earlyHint(node: AccessibilityNodeInfo): Feedback.Part =
    feedback(
      Interpretation.HintableEvent.earlyFocus(AccessibilityNodeInfoCompat.wrap(node), false, false)
    )!!

  /** What is spoken after the utterance the hint of [part] waits for completes. */
  private fun spokenHint(part: Feedback.Part): String? =
    Pipeline.hintPart(part.speech()!!).speech()!!.textToSpeak()?.toString()

  @Test
  fun earlyFocusSchedulesTheHintAndItsFocusEventDoesNot() {
    val first = node()
    val compat = AccessibilityNodeInfoCompat.wrap(first)
    interpreter.onEarlyFocusSpoken(compat, swipe(), EVENT_ID_UNTRACKED)
    assertEquals(1, recorded.size)
    assertSame(compat, (recorded[0] as Interpretation.HintableEvent).earlyFocusNode)

    earlyFocusSpeech.addSpoken(compat, now)
    val event = focusEvent(first, now + 10)
    interpreter.onAccessibilityEvent(event, EVENT_ID_UNTRACKED)
    assertEquals(1, recorded.size)
    // The node is left for the speech of the event, which consumes it.
    assertEquals(EarlyFocusMatch.SPOKEN, earlyFocusSpeech.consume(event))
  }

  @Test
  fun focusEventOfAnotherNodeSchedulesItsOwnHint() {
    val first = node()
    interpreter.onEarlyFocusSpoken(AccessibilityNodeInfoCompat.wrap(first), swipe(), null)
    earlyFocusSpeech.addSpoken(AccessibilityNodeInfoCompat.wrap(first), now)

    // The app moved the focus on to another node.
    interpreter.onAccessibilityEvent(focusEvent(node(), now + 10), EVENT_ID_UNTRACKED)
    assertEquals(2, recorded.size)
    val hint = recorded[1] as Interpretation.HintableEvent
    // A hint from the event, which replaces the one that waits.
    assertNull(hint.earlyFocusNode)
    assertFalse(hint.cancelFocusHint)
  }

  @Test
  fun staleFocusEventSchedulesNoHint() {
    val first = node()
    val second = node()
    earlyFocusSpeech.addSpoken(AccessibilityNodeInfoCompat.wrap(second), 200)
    interpreter.onAccessibilityEvent(focusEvent(first, 150), EVENT_ID_UNTRACKED)
    assertTrue(recorded.isEmpty())
  }

  @Test
  fun mutedAndMicroGranularityFocusHaveNoHint() {
    val compat = AccessibilityNodeInfoCompat.wrap(node())
    interpreter.onEarlyFocusSpoken(compat, swipe(muted = true), null)
    interpreter.onEarlyFocusSpoken(compat, swipe(CursorGranularity.CHARACTER), null)
    assertTrue(recorded.isEmpty())
  }

  @Test
  fun focusNotSpokenCancelsTheHint() {
    interpreter.onEarlyFocusNotSpoken(null)
    val cancel = recorded.single() as Interpretation.HintableEvent
    assertTrue(cancel.cancelFocusHint)
    val part = feedback(cancel)!!
    assertEquals(Feedback.HINT, part.interruptGroup())
    assertEquals(2, part.interruptLevel())
    assertNull(part.speech())
  }

  @Test
  fun hintIsComposedWhenSpokenFromTheFocusedNode() {
    val first = node()
    val part = earlyHint(first)
    assertEquals(Feedback.HINT, part.interruptGroup())
    assertEquals(2, part.interruptLevel())
    val speech = part.speech()!!
    assertNotNull(speech.hint())
    assertEquals(2, speech.hintInterruptLevel())
    // Nothing is composed or spoken before the focus speech.
    assertNull(speech.textToSpeak())
    assertEquals(0, composed)

    first.isAccessibilityFocused = true
    assertEquals("Double-tap to activate", spokenHint(part))
  }

  @Test
  fun hintIsNotSpokenAfterFocusMovedOff() {
    val first = node()
    val part = earlyHint(first)
    first.isAccessibilityFocused = false
    assertNull(spokenHint(part))
    assertEquals(0, composed)
  }

  @Test
  fun hintIsNotSpokenAfterTheNodeIsGone() {
    val first = node()
    val part = earlyHint(first)
    first.isAccessibilityFocused = true
    shadowOf(first).setRefreshReturnValue(false)
    assertNull(spokenHint(part))
  }
}
