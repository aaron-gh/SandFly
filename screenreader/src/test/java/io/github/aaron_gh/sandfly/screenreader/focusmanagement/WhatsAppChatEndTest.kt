/*
 * Copyright 2026 SandFly contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.github.aaron_gh.sandfly.screenreader.focusmanagement

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WhatsAppChatEndTest {

  // The chat on a folded Galaxy Z Fold7 (report log of 2026-12-23).
  private val listBounds = Rect(0, 228, 1080, 2361)
  private val slack = 21

  @Test
  fun onlyWhatsAppsMessageListCounts() {
    assertTrue(WhatsAppChatEnd.isMessageList(chatList()))
    val other = chatList()
    other.packageName = "org.telegram.messenger"
    assertFalse(WhatsAppChatEnd.isMessageList(other))
    val otherList = chatList()
    otherList.viewIdResourceName = "com.whatsapp:id/list"
    assertFalse(WhatsAppChatEnd.isMessageList(otherList))
  }

  @Test
  fun theLastMessageShownWholeAtTheBottomEndsTheList() {
    val list = chatList()
    row(list, Rect(0, 1300, 1080, 1957))
    val last = row(list, Rect(0, 1957, 1080, 2361))
    val text = node(last, Rect(0, 1957, 1080, 2361))
    assertTrue(WhatsAppChatEnd.lastRowEndsList(list, last, listBounds, slack))
    assertTrue(WhatsAppChatEnd.lastRowEndsList(list, text, listBounds, slack))
  }

  @Test
  fun anEarlierMessageDoesNotEndTheList() {
    val list = chatList()
    val earlier = row(list, Rect(0, 1300, 1080, 1957))
    row(list, Rect(0, 1957, 1080, 2361))
    assertFalse(WhatsAppChatEnd.lastRowEndsList(list, earlier, listBounds, slack))
  }

  @Test
  fun aMessageCutOffAtTheBottomDoesNotEndTheList() {
    // Shown to the list's bottom, 16 px of it below: more messages can follow it.
    val list = chatList()
    val last = row(list, Rect(0, 1973, 1080, 2361), height = 404)
    assertFalse(WhatsAppChatEnd.lastRowEndsList(list, last, listBounds, slack))
  }

  @Test
  fun aRowNotShownAfterTheLastMessageIsLeftOut() {
    val list = chatList()
    val last = row(list, Rect(0, 1957, 1080, 2361))
    val hidden = row(list, Rect(0, 2361, 1080, 2361))
    hidden.unwrap().isVisibleToUser = false
    assertTrue(WhatsAppChatEnd.lastRowEndsList(list, last, listBounds, slack))
  }

  @Test
  fun endsListWholeWithinTheSlack() {
    assertTrue(WhatsAppChatEnd.endsListWhole(Rect(0, 1957, 1080, 2361), 404, listBounds, slack))
    assertTrue(WhatsAppChatEnd.endsListWhole(Rect(0, 1937, 1080, 2341), 404, listBounds, slack))
    // Further above the bottom, cut off, or past the list.
    assertFalse(WhatsAppChatEnd.endsListWhole(Rect(0, 1900, 1080, 2300), 400, listBounds, slack))
    assertFalse(WhatsAppChatEnd.endsListWhole(Rect(0, 1973, 1080, 2361), 404, listBounds, slack))
    assertFalse(WhatsAppChatEnd.endsListWhole(Rect(0, 1957, 1080, 2400), 443, listBounds, slack))
    assertFalse(WhatsAppChatEnd.endsListWhole(Rect(), 0, listBounds, slack))
  }

  @Test
  fun theMessageFieldBelowTheListShowsAnOpenChat() {
    assertTrue(WhatsAppChatEnd.isEntryBelowList(Rect(150, 2380, 800, 2500), listBounds, slack))
    // Unfolded: the chat list on the left, the chat with its field on the right.
    val chatListPane = Rect(0, 228, 900, 2000)
    assertFalse(WhatsAppChatEnd.isEntryBelowList(Rect(1100, 2050, 1700, 2150), chatListPane, slack))
    // A field above the list, or none.
    assertFalse(WhatsAppChatEnd.isEntryBelowList(Rect(150, 100, 800, 200), listBounds, slack))
    assertFalse(WhatsAppChatEnd.isEntryBelowList(Rect(), listBounds, slack))
  }

  @Test
  fun aShownScrollToBottomButtonMeansTheChatIsScrolledUp() {
    val button = node(null, Rect(930, 2200, 1050, 2320))
    assertTrue(WhatsAppChatEnd.anyShown(listOf(button)))
    val hidden = node(null, Rect(930, 2200, 1050, 2320))
    hidden.isVisibleToUser = false
    assertFalse(WhatsAppChatEnd.anyShown(listOf(hidden)))
    assertFalse(WhatsAppChatEnd.anyShown(listOf(node(null, Rect()))))
    assertFalse(WhatsAppChatEnd.anyShown(emptyList()))
  }

  private fun chatList(): AccessibilityNodeInfoCompat {
    val list = node(null, listBounds)
    list.packageName = WhatsAppChatEnd.PACKAGE
    list.viewIdResourceName = WhatsAppChatEnd.LIST_ID
    return list
  }

  private fun row(
    list: AccessibilityNodeInfoCompat,
    shown: Rect,
    height: Int = shown.height(),
  ): AccessibilityNodeInfoCompat = node(list, shown, height)

  @Suppress("DEPRECATION")
  private fun node(
    parent: AccessibilityNodeInfoCompat?,
    shown: Rect,
    height: Int = shown.height(),
  ): AccessibilityNodeInfoCompat {
    val raw = AccessibilityNodeInfo.obtain()
    // Distinct sources keep the nodes unequal.
    raw.setSource(View(RuntimeEnvironment.getApplication()))
    raw.className = "android.view.ViewGroup"
    raw.isVisibleToUser = true
    raw.setBoundsInScreen(shown)
    raw.setBoundsInParent(Rect(0, 0, shown.width(), height))
    val node = AccessibilityNodeInfoCompat.wrap(raw)
    if (parent != null) {
      shadowOf(parent.unwrap()).addChild(raw)
    }
    return node
  }
}
