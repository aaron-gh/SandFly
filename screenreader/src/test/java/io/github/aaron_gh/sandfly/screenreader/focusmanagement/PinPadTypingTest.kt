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

package io.github.aaron_gh.sandfly.screenreader.focusmanagement

import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.Interpretation
import io.github.aaron_gh.sandfly.screenreader.Interpretation.Touch.Action.LIFT
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForTapAndTouchExploration.DOUBLE_TAP
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForTapAndTouchExploration.LIFT_TO_TYPE
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForTapAndTouchExploration.PIN_PAD_DOUBLE_TAP
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForTapAndTouchExploration.PIN_PAD_LIFT_TO_TYPE
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForTapAndTouchExploration.PIN_PAD_SAME_AS_KEYBOARD
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.TouchExplorationAction
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * PIN pad typing sets whether lifting the finger on a text entry key outside the keyboard, such as
 * a key of the lock screen PIN pad, types it, whatever the keyboard's typing method.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PinPadTypingTest {
  private val context = RuntimeEnvironment.getApplication()
  private val pinKey = node(textEntryKey = true)

  private val touches = mutableListOf<Pair<Interpretation.Touch.Action, AccessibilityNodeInfoCompat?>>()

  private val processor =
    FocusProcessorForTapAndTouchExploration(context, object : SandFlyAnalytics {})

  init {
    processor.setInterpretationReceiver(
      Pipeline.InterpretationReceiver { _, _, interpretation, _ ->
        if (interpretation is Interpretation.Touch) {
          touches += interpretation.action() to interpretation.target()
        }
        true
      }
    )
  }

  @Suppress("DEPRECATION")
  private fun node(textEntryKey: Boolean): AccessibilityNodeInfoCompat {
    val node = AccessibilityNodeInfo.obtain(View(context))
    node.isTextEntryKey = textEntryKey
    node.isClickable = true
    return AccessibilityNodeInfoCompat.wrap(node)
  }

  private fun liftOn(key: AccessibilityNodeInfoCompat): List<AccessibilityNodeInfoCompat?> {
    processor.onTouchExplorationAction(
      TouchExplorationAction(TouchExplorationAction.HOVER_ENTER, key),
      EVENT_ID_UNTRACKED,
    )
    processor.onTouchExplorationAction(
      TouchExplorationAction(TouchExplorationAction.TOUCH_INTERACTION_END, null),
      EVENT_ID_UNTRACKED,
    )
    return touches.filter { it.first == LIFT }.map { it.second }
  }

  private fun setUp(typingMethod: Int, pinPadTyping: Int) {
    processor.setTypingMethod(typingMethod)
    processor.setPinPadTyping(pinPadTyping)
  }

  @Test
  fun sameAsKeyboard_followsLiftToType() {
    setUp(LIFT_TO_TYPE, PIN_PAD_SAME_AS_KEYBOARD)
    assertEquals(listOf(pinKey), liftOn(pinKey))
  }

  @Test
  fun sameAsKeyboard_followsDoubleTap() {
    setUp(DOUBLE_TAP, PIN_PAD_SAME_AS_KEYBOARD)
    assertTrue(liftOn(pinKey).isEmpty())
  }

  @Test
  fun liftToType_typesWithDoubleTapKeyboard() {
    setUp(DOUBLE_TAP, PIN_PAD_LIFT_TO_TYPE)
    assertEquals(listOf(pinKey), liftOn(pinKey))
  }

  @Test
  fun doubleTap_doesNotTypeOnLiftWithLiftToTypeKeyboard() {
    setUp(LIFT_TO_TYPE, PIN_PAD_DOUBLE_TAP)
    assertTrue(liftOn(pinKey).isEmpty())
  }

  @Test
  fun liftToType_leavesOtherItemsToDoubleTap() {
    setUp(DOUBLE_TAP, PIN_PAD_LIFT_TO_TYPE)
    assertTrue(liftOn(node(textEntryKey = false)).isEmpty())
  }

  @Test
  fun pinPadKey_isATextEntryKeyOutsideTheKeyboard() {
    assertTrue(FocusProcessorForTapAndTouchExploration.isPinPadKey(pinKey))
    assertFalse(FocusProcessorForTapAndTouchExploration.isPinPadKey(node(textEntryKey = false)))
    assertFalse(FocusProcessorForTapAndTouchExploration.isPinPadKey(null))
  }
}
