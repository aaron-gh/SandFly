/*
 * Copyright 2027 SandFly contributors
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

import android.os.Looper
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.Interpretation
import io.github.aaron_gh.sandfly.screenreader.Interpretation.Touch.Action.LIFT
import io.github.aaron_gh.sandfly.screenreader.Interpretation.Touch.Action.LONG_PRESS
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.TouchExplorationAction
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Touch and hold delay when typing at Off: a key held for any time is never long-pressed, and
 * lifting types it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TypingLongPressOffTest {
  private val context = RuntimeEnvironment.getApplication()
  private val key = key()

  private val touches = mutableListOf<Pair<Interpretation.Touch.Action, AccessibilityNodeInfoCompat?>>()

  private val processor =
    FocusProcessorForTapAndTouchExploration(context, object : SandFlyAnalytics {})

  init {
    processor.setTypingMethod(FocusProcessorForTapAndTouchExploration.KEYBOARD_WITHOUT_GESTURES)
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
  private fun key(): AccessibilityNodeInfoCompat {
    val node = AccessibilityNodeInfo.obtain(View(context))
    node.isTextEntryKey = true
    node.isLongClickable = true
    return AccessibilityNodeInfoCompat.wrap(node)
  }

  private fun send(type: Int, node: AccessibilityNodeInfoCompat? = null) {
    processor.onTouchExplorationAction(TouchExplorationAction(type, node), EVENT_ID_UNTRACKED)
  }

  private fun holdFor(ms: Long) {
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
  }

  private fun longPresses() = touches.filter { it.first == LONG_PRESS }.map { it.second }

  private fun lifts() = touches.filter { it.first == LIFT }.map { it.second }

  @Test
  fun offNeverLongPressesAHeldKey() {
    processor.setTypingLongPressDurationMs(0)

    send(TouchExplorationAction.HOVER_ENTER, key)
    holdFor(10_000)

    assertTrue(longPresses().isEmpty())
    assertFalse(processor.clickLongPressedKey(EVENT_ID_UNTRACKED))
    send(TouchExplorationAction.TOUCH_INTERACTION_END)
    assertEquals(listOf(key), lifts())
  }

  @Test
  fun aDelayLongPressesTheKeyWhenItEnds() {
    processor.setTypingLongPressDurationMs(500)

    send(TouchExplorationAction.HOVER_ENTER, key)
    holdFor(400)
    assertTrue(longPresses().isEmpty())
    holdFor(200)

    assertEquals(listOf(key), longPresses())
  }
}
