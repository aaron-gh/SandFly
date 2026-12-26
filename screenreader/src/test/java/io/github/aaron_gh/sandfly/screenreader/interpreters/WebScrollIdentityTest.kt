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

package io.github.aaron_gh.sandfly.screenreader.interpreters

import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Telling whether a web scroll comes from the same node as the user's last one. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WebScrollIdentityTest {

  private class IdentityNode(val identity: Int, uid: String?, native: Boolean = false,
    val testWindow: Int = 12) : AccessibilityNodeInfoCompat(AccessibilityNodeInfo.obtain()) {
    init {
      uniqueId = uid
      className = if (native) "android.webkit.WebView" else "android.view.View"
      if (!native) addAction(ACTION_NEXT_HTML_ELEMENT)
    }
    override fun getWindowId() = testWindow
    override fun equals(other: Any?) = other is IdentityNode && identity == other.identity
      && testWindow == other.testWindow
    override fun hashCode() = identity * 31 + testWindow
  }

  @Test
  fun aRecycledScrollSourceCannotContinueTheOldManualFling() {
    assertTrue(WebScrollFocus.sameIdentity(IdentityNode(1, "old"), IdentityNode(1, "old")))
    assertFalse(WebScrollFocus.sameIdentity(IdentityNode(1, "old"), IdentityNode(1, "new")))
    assertFalse(
      WebScrollFocus.sameIdentity(IdentityNode(1, "old"), IdentityNode(1, "old", testWindow = 13)))
  }

  @Test
  fun nativeAndVirtualScrollSourcesMustBeTheSameDirectlyOwnedDocument() {
    val host = IdentityNode(3, null, true)
    fun document(id: Int, uid: String) = IdentityNode(id, uid).apply {
      className = "android.webkit.WebView"
      extras.putString("AccessibilityNodeInfo.chromeRole", "rootWebArea")
    }
    val document = document(2, "document")
    val path = listOf(IdentityNode(1, "item"), document, host)
    assertTrue(WebScrollFocus.sameNativeViewport(host, document, path))
    assertTrue(WebScrollFocus.sameNativeViewport(document, host, path))
    assertFalse(WebScrollFocus.sameNativeViewport(host, document(2, "replacement"), path))
    assertFalse(WebScrollFocus.sameNativeViewport(IdentityNode(4, null, true), document, path))
    assertFalse(WebScrollFocus.sameNativeViewport(host, document, emptyList()))
    val frame = document(5, "inner frame")
    val nested = listOf(frame, IdentityNode(6, "frame element"), document, host)
    assertFalse(WebScrollFocus.sameNativeViewport(host, frame, nested))
  }
}
