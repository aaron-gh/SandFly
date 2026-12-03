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
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Several hovers for one item in one touch, as dialer tiles and notifications send them. Until the
 * app's focus event arrives, each hover's copy of the item says it has no focus.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RepeatedHoverTest {
  private val context = RuntimeEnvironment.getApplication()
  private val itemA = View(context)
  private val itemB = View(context)

  /** The item that has focus in the app, whatever the copies of it say. */
  private var focused: AccessibilityNodeInfoCompat? = null
  private var focusSucceeds = true

  /** "stop" for each stop of speech, "focus" for each focus by touch. */
  private val steps = mutableListOf<String>()

  private val processor =
    object : FocusProcessorForTapAndTouchExploration(context, null) {
      override fun hasAccessibilityFocusNow(node: AccessibilityNodeInfoCompat) = node == focused
    }

  init {
    processor.setInterpretationReceiver(
      Pipeline.InterpretationReceiver { _, _, interpretation, _ ->
        val touch = interpretation as Interpretation.Touch
        val variables = Mappers.Variables(context, null, touch, null)
        val part =
          FocusFeedbackMapper.mapTouchToFocusAction(EVENT_ID_UNTRACKED, variables, 0)
            ?.failovers()
            ?.first()
        if (part?.interruptGentle() == true) steps += "stop"
        if (part?.focus() != null) {
          steps += "focus"
          if (focusSucceeds) focused = touch.target()
        }
        focusSucceeds
      }
    )
  }

  @After
  fun restoreDefault() {
    FocusFeedbackMapper.setTouchStopsSpeech(true)
  }

  @Suppress("DEPRECATION") // obtain(): a new copy for each hover, as events carry.
  private fun hover(item: View) {
    val node = AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain(item))
    processor.onTouchExplorationAction(
      TouchExplorationAction(TouchExplorationAction.HOVER_ENTER, node),
      EVENT_ID_UNTRACKED,
    )
  }

  @Test
  fun repeatedHover_doesNotStopTheItemsSpeech() {
    hover(itemA)
    hover(itemA)
    hover(itemA)

    assertEquals(listOf("stop", "focus"), steps)
  }

  @Test
  fun repeatedHover_touchDoesNotStopSpeech_doesNotStopTheItemsSpeech() {
    FocusFeedbackMapper.setTouchStopsSpeech(false)

    hover(itemA)
    hover(itemA)

    assertEquals(listOf("stop", "focus"), steps)
  }

  @Test
  fun hoverOfAnotherItem_stopsSpeechAndFocusesIt() {
    hover(itemA)
    hover(itemB)
    hover(itemB)
    hover(itemA)

    assertEquals(listOf("stop", "focus", "stop", "focus", "stop", "focus"), steps)
  }

  @Test
  fun repeatedHoverOfItemWithoutFocus_focusesItAgain() {
    focusSucceeds = false

    hover(itemA)
    hover(itemA)

    assertEquals(listOf("stop", "focus", "stop", "focus"), steps)
  }
}
