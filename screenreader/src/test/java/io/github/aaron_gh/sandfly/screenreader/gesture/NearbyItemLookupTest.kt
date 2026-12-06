/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.robolectric.RuntimeEnvironment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * A chat screen as Telegram lays it out: the message list fills the screen and its rows scroll
 * under the toolbar, which is drawn after it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NearbyItemLookupTest {
  private val lookup = NearbyItemLookup()

  private fun node(bounds: Rect, drawingOrder: Int, clickable: Boolean, text: String? = null) =
    AccessibilityNodeInfo.obtain(View(RuntimeEnvironment.getApplication())).apply {
      setBoundsInScreen(bounds)
      setVisibleToUser(true)
      setDrawingOrder(drawingOrder)
      isClickable = clickable
      isFocusable = clickable
      if (text != null) contentDescription = text
    }

  private class Screen(
    val root: AccessibilityNodeInfo,
    val row: AccessibilityNodeInfo,
    val back: AccessibilityNodeInfo,
  )

  private fun chatScreen(toolbarOnTop: Boolean = true): Screen {
    val root = node(Rect(0, 0, 1080, 2000), 1, clickable = false)
    val list = node(Rect(0, 0, 1080, 2000), if (toolbarOnTop) 1 else 2, clickable = false)
    val row = node(Rect(0, 0, 1080, 300), 1, clickable = true, text = "Message")
    val toolbar = node(Rect(0, 0, 1080, 150), if (toolbarOnTop) 2 else 1, clickable = false)
    val back = node(Rect(0, 0, 150, 150), 1, clickable = true, text = "Go back")
    shadowOf(list).addChild(row)
    shadowOf(toolbar).addChild(back)
    shadowOf(root).addChild(list)
    shadowOf(root).addChild(toolbar)
    return Screen(root, row, back)
  }

  @Test
  fun rowScrolledUnderTheToolbarIsNotAnItemAtTheFocusedButton() {
    val screen = chatScreen()

    assertNull(lookup.otherItemAt(AccessibilityNodeInfoCompat.wrap(screen.back), 75, 75))
  }

  @Test
  fun rowDrawnOverTheFocusedButtonIsAnItemAtIt() {
    val screen = chatScreen(toolbarOnTop = false)

    assertEquals(
      AccessibilityNodeInfoCompat.wrap(screen.row),
      lookup.otherItemAt(AccessibilityNodeInfoCompat.wrap(screen.back), 75, 75),
    )
  }

  @Test
  fun rowBesideTheFocusedButtonIsAnItemThere() {
    val screen = chatScreen()

    assertEquals(
      AccessibilityNodeInfoCompat.wrap(screen.row),
      lookup.otherItemAt(AccessibilityNodeInfoCompat.wrap(screen.back), 200, 75),
    )
  }
}
