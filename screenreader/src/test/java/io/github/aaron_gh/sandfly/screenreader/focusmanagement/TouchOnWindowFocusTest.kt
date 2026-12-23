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
import io.github.aaron_gh.sandfly.screenreader.Mappers
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.TouchExplorationAction
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionRecord
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * A touch whose finger went down before a window change focused an item, such as the icon focused
 * last on One UI Home, which a busy main thread focused while the finger was already on it. Touching
 * that item said it, stopped it, and said it again.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TouchOnWindowFocusTest {
  private val context = RuntimeEnvironment.getApplication()
  private val icon = View(context)
  private val otherIcon = View(context)

  /** The item that has focus in the app, whatever the copies of it say. */
  private var focused: AccessibilityNodeInfoCompat? = null
  private var lastFocus: FocusActionRecord? = null
  private var speaking = true

  /** "stop" for each stop of speech, "focus" for each focus by touch. */
  private val steps = mutableListOf<String>()

  private val processor =
    object : FocusProcessorForTapAndTouchExploration(context, null) {
      override fun hasAccessibilityFocusNow(node: AccessibilityNodeInfoCompat) = node == focused

      override fun lastFocusAction() = lastFocus

      override fun isSpeaking() = speaking
    }

  init {
    processor.setInterpretationReceiver(
      Pipeline.InterpretationReceiver { _, _, interpretation, _ ->
        val touch = interpretation as? Interpretation.Touch ?: return@InterpretationReceiver false
        val variables = Mappers.Variables(context, null, touch, null)
        val part =
          FocusFeedbackMapper.mapTouchToFocusAction(EVENT_ID_UNTRACKED, variables, 0)
            ?.failovers()
            ?.first()
        if (part?.interruptGentle() == true) steps += "stop"
        if (part?.focus() != null) {
          steps += "focus"
          focused = touch.target()
        }
        true
      }
    )
  }

  @Test
  fun windowFocusAfterTheFingerWentDown_touchOnItKeepsItsSpeech() {
    windowFocus(icon, at = TOUCH_DOWN + 400)
    touchStart()
    hover(icon)

    assertEquals(emptyList<String>(), steps)
  }

  @Test
  fun windowFocusAfterTheFingerWentDown_copyThatShowsTheFocusKeepsItsSpeech() {
    windowFocus(icon, at = TOUCH_DOWN + 400)
    touchStart()
    hover(icon, showsFocus = true)

    assertEquals(emptyList<String>(), steps)
  }

  @Test
  fun windowFocusAfterTheFingerWentDown_touchOnAnotherItemStopsItAndFocusesThatItem() {
    windowFocus(icon, at = TOUCH_DOWN + 400)
    touchStart()
    hover(otherIcon)

    assertEquals(listOf("stop", "focus"), steps)
  }

  @Test
  fun windowFocusBeforeTheFingerWentDown_touchStopsItAndSaysTheItemAgain() {
    windowFocus(icon, at = TOUCH_DOWN - 400)
    touchStart()
    hover(icon, showsFocus = true)

    // Stopped at the start of the touch and on the focused item, then focused again and spoken.
    assertEquals(listOf("stop", "stop", "focus"), steps)
  }

  @Test
  fun focusBySwipeAfterTheFingerWentDown_touchStopsItAndSaysTheItemAgain() {
    lastFocus =
      FocusActionRecord(
        node(icon),
        FocusActionInfo.builder().setSourceAction(FocusActionInfo.LOGICAL_NAVIGATION).build(),
        TOUCH_DOWN + 400,
      )
    focused = node(icon)
    touchStart()
    hover(icon, showsFocus = true)

    assertEquals(listOf("stop", "stop", "focus"), steps)
  }

  @Test
  fun mutedWindowFocus_isNotKept() {
    val muted =
      FocusActionInfo.builder()
        .setSourceAction(FocusActionInfo.SCREEN_STATE_CHANGE)
        .setForceMuteFeedback(true)
        .build()
    assertFalse(
      FocusProcessorForTapAndTouchExploration.isWindowFocusAfterTouchDown(
        FocusActionRecord(node(icon), muted, TOUCH_DOWN + 400),
        node(icon),
        TOUCH_DOWN,
      )
    )
    assertTrue(
      FocusProcessorForTapAndTouchExploration.isWindowFocusAfterTouchDown(
        FocusActionRecord(node(icon), windowInfo(), TOUCH_DOWN + 400),
        node(icon),
        TOUCH_DOWN,
      )
    )
  }

  private fun windowFocus(item: View, at: Long) {
    lastFocus = FocusActionRecord(node(item), windowInfo(), at)
    focused = node(item)
  }

  private fun windowInfo() =
    FocusActionInfo.builder().setSourceAction(FocusActionInfo.SCREEN_STATE_CHANGE).build()

  private fun touchStart() {
    processor.onTouchExplorationAction(
      TouchExplorationAction(TouchExplorationAction.TOUCH_INTERACTION_START, null),
      EventId(TOUCH_DOWN, 0, 0),
    )
  }

  @Suppress("DEPRECATION") // obtain(): a new copy for each hover, as events carry.
  private fun hover(item: View, showsFocus: Boolean = false) {
    val node = AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain(item))
    node.isAccessibilityFocused = showsFocus
    processor.onTouchExplorationAction(
      TouchExplorationAction(TouchExplorationAction.HOVER_ENTER, node),
      EVENT_ID_UNTRACKED,
    )
  }

  @Suppress("DEPRECATION")
  private fun node(item: View) = AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain(item))

  private companion object {
    const val TOUCH_DOWN = 10_000L
  }
}
