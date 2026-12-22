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

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityWindowInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.ActorState
import io.github.aaron_gh.sandfly.screenreader.ActorStateWritable
import io.github.aaron_gh.sandfly.screenreader.Interpretation
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.TouchInteractionMonitor
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForScreenStateChange.FocusResult
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.interpreter.ScreenState
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.AccessibilityFocusActionHistory
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.input.WindowsDelegate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * A window change whose initial focus is placed while a finger is on the screen: returning to One
 * UI Home and touching an icon at once said the icon placed by the window change, then the touch
 * stopped it and said the icon again.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TouchDuringWindowChangeTest {
  private val context = RuntimeEnvironment.getApplication()

  private val windows =
    object : WindowsDelegate {
      override fun getWindowTitle(windowId: Int): CharSequence = "Window $windowId"

      override fun getAccessibilityPaneTitle(windowId: Int): CharSequence = ""

      override fun isSplitScreenMode(displayId: Int): Boolean = false

      override fun hasAccessibilityPane(windowId: Int): Boolean = false
    }

  private val processor =
    FocusProcessorForScreenStateChange(
      object : AccessibilityFocusMonitor(null, null, null) {
        override fun getAccessibilityFocus(
          useInputFocusIfEmpty: Boolean
        ): AccessibilityNodeInfoCompat? = null
      }
    )

  /** Window changes sent on to place initial focus. */
  private val windowChanges = mutableListOf<Interpretation>()

  @Before
  fun setUp() {
    val history = AccessibilityFocusActionHistory(context)
    processor.setActorState(
      ActorState(
        ActorStateWritable(
          null, null, null, null, history.reader, null, null, null, null, null, null, null, null,
          null,
        )
      )
    )
    processor.setPipeline(
      Pipeline.InterpretationReceiver { _, _, interpretation, _ ->
        windowChanges += interpretation!!
        true
      }
    )
  }

  @After
  fun clearTouch() {
    TouchInteractionMonitor.setOwnTouchForTesting(false, 0)
  }

  @Test
  fun noTouch_placesInitialFocus() {
    assertEquals(FocusResult.SUCCESS, windowChange(TRANSITION_START))
    assertEquals(1, windowChanges.size)
  }

  @Test
  fun touchStartedAfterTheWindowChange_leavesInitialFocusOut() {
    TouchInteractionMonitor.setOwnTouchForTesting(true, TRANSITION_START + 300)

    assertEquals(FocusResult.FAIL_HAS_INTERACTION, windowChange(TRANSITION_START))
    assertTrue(windowChanges.isEmpty())
  }

  @Test
  fun touchStartedBeforeTheWindowChange_placesInitialFocus() {
    // Such as a hold that opens a menu while the finger stays down.
    TouchInteractionMonitor.setOwnTouchForTesting(true, TRANSITION_START - 300)

    assertEquals(FocusResult.SUCCESS, windowChange(TRANSITION_START))
    assertEquals(1, windowChanges.size)
  }

  @Test
  fun touchEndedAfterTheWindowChange_placesInitialFocus() {
    TouchInteractionMonitor.setOwnTouchForTesting(false, TRANSITION_START + 300)

    assertEquals(FocusResult.SUCCESS, windowChange(TRANSITION_START))
    assertEquals(1, windowChanges.size)
  }

  private fun windowChange(transitionStart: Long): FocusResult {
    val window = AccessibilityWindowInfo()
    shadowOf(window).apply {
      setId(APP)
      setType(AccessibilityWindowInfo.TYPE_APPLICATION)
      setActive(true)
      setFocused(true)
      setBoundsInScreen(Rect(0, 0, 1080, 2340))
      setRoot(android.view.accessibility.AccessibilityNodeInfo.obtain(View(context)))
    }
    return processor.onScreenStateChangedInternal(
      ScreenState(windows, window, transitionStart),
      EVENT_ID_UNTRACKED,
    )
  }

  private companion object {
    const val APP = 10
    const val TRANSITION_START = 10_000L
  }
}
