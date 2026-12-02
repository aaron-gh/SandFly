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

package com.google.android.accessibility.talkback.compositor

import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import java.time.Duration
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemClock
import org.robolectric.util.ReflectionHelpers

/** Which input focus events count as the answer to SandFly's own input focus move. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OwnInputFocusTest {
  private fun node(id: Long): AccessibilityNodeInfoCompat {
    val info = AccessibilityNodeInfo.obtain()
    ReflectionHelpers.setField(info, "mSourceNodeId", id)
    ReflectionHelpers.setField(info, "mWindowId", 3)
    return AccessibilityNodeInfoCompat.wrap(info)
  }

  @Test
  fun theNotedItemCountsOnce() {
    val item = node(1)
    OwnInputFocus.note(item)
    assertTrue(OwnInputFocus.take(item))
    assertFalse(OwnInputFocus.take(item))
  }

  @Test
  fun otherItemsAndMissingItemsDoNotCount() {
    val item = node(1)
    OwnInputFocus.note(item)
    assertFalse(OwnInputFocus.take(node(2)))
    assertFalse(OwnInputFocus.take(null))
    assertTrue(OwnInputFocus.take(item))
  }

  @Test
  fun anEventLongAfterDoesNotCount() {
    val item = node(1)
    OwnInputFocus.note(item)
    ShadowSystemClock.advanceBy(Duration.ofMillis(1_100))
    assertFalse(OwnInputFocus.take(item))
  }
}
