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

package io.github.aaron_gh.sandfly.screenreader.compositor.roledescription

import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor.HandleEventOptions
import io.github.aaron_gh.sandfly.screenreader.compositor.EventFeedback
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.EventTypeViewClickedFeedbackRule
import io.github.aaron_gh.sandfly.screenreader.directtouch.FakeSharedPreferences
import io.github.aaron_gh.sandfly.utils.monitor.CollectionState
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker
import java.util.function.Function
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class InsertionPointTest {
  private lateinit var service: SandFlyService
  private lateinit var globalVariables: GlobalVariables

  @Before
  fun setUp() {
    service = Robolectric.buildService(SandFlyService::class.java).get()
    globalVariables = GlobalVariables(service, InputModeTracker(), CollectionState(), null)
  }

  private fun editField(configure: AccessibilityNodeInfoCompat.() -> Unit = {}) =
    AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain()).apply {
      className = "android.widget.EditText"
      isEditable = true
      isFocusable = true
      isVisibleToUser = true
      addAction(AccessibilityNodeInfoCompat.ACTION_SET_SELECTION)
      configure()
    }

  private fun describe(node: AccessibilityNodeInfoCompat) =
    InsertionPoint.describe(service, node).toString()

  @Test
  fun emptyAndPlaceholderFieldsAreAtStart() {
    assertEquals("Insertion point at start", describe(editField { text = "" }))
    assertEquals(
      "Insertion point at start",
      describe(
        editField {
          text = "Search"
          isShowingHintText = true
          setTextSelection(6, 6)
        }
      ),
    )
    // The placeholder is the text, without the hint text flag.
    assertEquals(
      "Insertion point at start",
      describe(
        editField {
          text = "Message"
          hintText = "Message"
          setTextSelection(-1, -1)
        }
      ),
    )
    // A field without the set selection action reports its placeholder as its text.
    val placeholder =
      AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain()).apply {
        className = "android.widget.EditText"
        isEditable = true
        text = "Message"
        setTextSelection(-1, -1)
      }
    assertEquals("Insertion point at start", describe(placeholder))
  }

  @Test
  fun startEndWordAndCharacter() {
    fun at(text: String, offset: Int) =
      describe(
        editField {
          this.text = text
          setTextSelection(offset, offset)
        }
      )
    assertEquals("Insertion point at start", at("Hello world", 0))
    assertEquals("Insertion point at end", at("Hello world", 11))
    assertEquals("Insertion point before world", at("Hello world", 6))
    assertEquals("Insertion point before l", at("Hello", 2))
    assertEquals("insertion point before space", at("Hello world", 5).lowercase())
  }

  @Test
  fun aLongWordIsCut() {
    val word = "a".repeat(100)
    val spoken =
      describe(
        editField {
          text = "x $word"
          setTextSelection(2, 2)
        }
      )
    assertEquals("Insertion point before " + "a".repeat(64), spoken)
  }

  @Test
  fun passwordFieldsGiveTheCharacterNumber() {
    val spoken =
      describe(
        editField {
          text = "x9z!q2"
          isPassword = true
          setTextSelection(2, 2)
        }
      )
    assertEquals("Insertion point at character 3 of 6", spoken)
    assertFalse(spoken.contains("z"))
    assertEquals(
      "Insertion point at end",
      describe(
        editField {
          text = "secret"
          isPassword = true
          setTextSelection(6, 6)
        }
      ),
    )
  }

  @Test
  fun unknownCursorInTextSaysNothing() {
    assertEquals(
      "",
      describe(
        editField {
          text = "Hello"
          setTextSelection(-1, -1)
        }
      ),
    )
  }

  @Test
  fun theSwitchIsOffByDefault() {
    val prefs = FakeSharedPreferences()
    assertFalse(InsertionPoint.isSpoken(prefs))
    prefs.edit().putBoolean(InsertionPoint.PREF_SPEAK, true).apply()
    assertTrue(InsertionPoint.isSpoken(prefs))
  }

  @Test
  fun stateIncludesTheInsertionPointOnlyWithTheSwitchAndInputFocus() {
    val focused = editField {
      text = "Hello world"
      isFocused = true
      setTextSelection(6, 6)
    }
    assertFalse(stateOf(focused).contains("Insertion point"))
    globalVariables.setSpeakInsertionPoint(true)
    assertTrue(stateOf(focused).contains("Insertion point before world"))
    val unfocused = editField {
      text = "Hello world"
      setTextSelection(6, 6)
    }
    assertFalse(stateOf(unfocused).contains("Insertion point"))
  }

  @Test
  fun activatingAFieldSaysTheInsertionPointOnlyWithTheSwitch() {
    val field = editField {
      text = "Hello"
      isFocused = true
      setTextSelection(5, 5)
    }
    assertEquals("", clickSpeech(field))
    globalVariables.setSpeakInsertionPoint(true)
    assertEquals("Insertion point at end", clickSpeech(field))
    val button =
      AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain()).apply {
        className = "android.widget.Button"
        isFocused = true
        isClickable = true
      }
    assertEquals("", clickSpeech(button))
  }

  private fun stateOf(node: AccessibilityNodeInfoCompat) =
    EditTextDescription.stateDescription(node, service, globalVariables).toString()

  private fun clickSpeech(node: AccessibilityNodeInfoCompat): String {
    val rules = HashMap<Int, Function<HandleEventOptions, EventFeedback>>()
    EventTypeViewClickedFeedbackRule.addFeedbackRule(rules, service, globalVariables)
    val feedback = rules[Compositor.EVENT_TYPE_VIEW_CLICKED]!!.apply(HandleEventOptions().source(node))
    return feedback.ttsOutput().orElse("").toString()
  }
}
