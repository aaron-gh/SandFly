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

package com.google.android.accessibility.talkback.focusmanagement

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Moving a text cursor keeps the saved reading order and prepared speech. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CursorActionOrderTest {
  @Test
  fun cursorActionsDoNotChangeNodes() {
    assertFalse(
      TraversalTreeCache.changesNodes(AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY)
    )
    assertFalse(
      TraversalTreeCache.changesNodes(
        AccessibilityNodeInfoCompat.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY
      )
    )
    assertFalse(TraversalTreeCache.changesNodes(AccessibilityNodeInfoCompat.ACTION_SET_SELECTION))
  }

  @Test
  fun otherActionsStillDo() {
    assertTrue(TraversalTreeCache.changesNodes(AccessibilityNodeInfoCompat.ACTION_CLICK))
    assertTrue(TraversalTreeCache.changesNodes(AccessibilityNodeInfoCompat.ACTION_SCROLL_FORWARD))
    assertTrue(TraversalTreeCache.changesNodes(AccessibilityNodeInfoCompat.ACTION_SET_TEXT))
    assertTrue(
      TraversalTreeCache.changesNodes(AccessibilityNodeInfoCompat.ACTION_NEXT_HTML_ELEMENT)
    )
  }
}
