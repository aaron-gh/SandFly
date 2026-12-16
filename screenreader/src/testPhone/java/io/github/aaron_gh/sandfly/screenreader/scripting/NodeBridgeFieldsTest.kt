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

package io.github.aaron_gh.sandfly.screenreader.scripting

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The fields a script reads one at a time are those of the snapshot it got before. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NodeBridgeFieldsTest {
  @Suppress("DEPRECATION")
  private val node =
    AccessibilityNodeInfoCompat.wrap(
      AccessibilityNodeInfo.obtain().apply {
        text = "Volume"
        contentDescription = "Media volume"
        hintText = "Slide"
        stateDescription = "50 percent"
        viewIdResourceName = "com.example:id/seek"
        className = "android.widget.SeekBar"
        packageName = "com.example"
        setBoundsInScreen(Rect(10, 20, 300, 80))
        isCheckable = true
        isClickable = true
        isFocusable = true
        isEnabled = true
        isVisibleToUser = true
        isScrollable = true
        tooltipText = "Tip"
        paneTitle = "Pane"
        error = "Too loud"
        maxTextLength = 40
        inputType = 2
        liveRegion = 1
        rangeInfo = AccessibilityNodeInfo.RangeInfo.obtain(1, 0f, 100f, 50f)
        collectionInfo = AccessibilityNodeInfo.CollectionInfo.obtain(3, 2, false)
        collectionItemInfo = AccessibilityNodeInfo.CollectionItemInfo.obtain(1, 1, 0, 1, true)
        addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK)
        addAction(AccessibilityNodeInfo.AccessibilityAction(0x7f000001, "Reply"))
      }
    )

  @Test
  fun eachFieldIsTheSnapshotsField() {
    val bridge = NodeBridge(showPasswords = false)
    val snapshot = bridge.snapshot(node) as JSONObject
    val handle = snapshot.getInt("handle")

    assertEquals(NodeBridge.FIELDS.toSet(), snapshot.keys().asSequence().toSet())
    for (key in NodeBridge.FIELDS) {
      val field = bridge.fieldOf(handle, key)
      assertEquals(key, snapshot.opt(key).takeUnless { it == JSONObject.NULL }?.toString(), field?.toString())
    }
    assertEquals(snapshot.toString(), bridge.snapshotOf(handle).toString())
  }

  @Test
  fun anItemNoLongerKeptHasNoFields() {
    val bridge = NodeBridge(showPasswords = false)
    val handle = (bridge.snapshot(node) as JSONObject).getInt("handle")

    assertNull(bridge.fieldOf(handle + 1, "text"))
    assertNull(bridge.fieldOf(handle, "parent"))
    assertNull(bridge.snapshotOf(handle + 1))
  }
}
