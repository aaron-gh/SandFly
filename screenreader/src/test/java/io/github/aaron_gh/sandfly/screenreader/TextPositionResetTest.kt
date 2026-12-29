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

import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** The position in an item's text is forgotten when focus goes to another item and back (#874). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TextPositionResetTest {
  private var focusLeft = false

  private val monitor =
    object : AccessibilityFocusMonitor(null, null, null) {
      override fun getEditingNodeFromFocusedKeyboard(node: AccessibilityNodeInfoCompat?): AccessibilityNodeInfoCompat? = null

      override fun hasFocusedOther(node: AccessibilityNodeInfoCompat, time: Long) = focusLeft
    }

  private val item =
    AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain()).apply {
      className = "android.view.ViewGroup"
      packageName = "org.telegram.messenger"
      text = "See you at the station"
      // Focused, so that locking navigation to it clears no selection.
      isFocused = true
    }

  private val manager = CursorGranularityManager(null, monitor, null, RuntimeEnvironment.getApplication())

  private fun nextWord() {
    manager.setCurrentGranularityAt(item, CursorGranularity.WORD, null)
    manager.navigate(AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY, null)
  }

  @Test
  fun movesGoOnWhileFocusStays() {
    nextWord()
    nextWord()
    assertEquals(7, manager.ownTextCursor(item)?.offset)
  }

  @Test
  fun theCursorKnowsWhichWayItWasMoved() {
    nextWord()
    nextWord()
    assertEquals(true, manager.ownTextCursor(item)?.forward)
    manager.navigate(AccessibilityNodeInfoCompat.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY, null)
    assertEquals(false, manager.ownTextCursor(item)?.forward)
  }

  @Test
  fun movesStartAgainAfterFocusWasElsewhere() {
    nextWord()
    nextWord()
    focusLeft = true
    nextWord()
    assertEquals(3, manager.ownTextCursor(item)?.offset)
    manager.forgetPositionIfFocusLeft()
    assertNull(manager.ownTextCursor(item))
  }
}
