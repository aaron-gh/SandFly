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
package io.github.aaron_gh.sandfly.screenreader.focusmanagement;

import android.graphics.Rect;
import android.text.TextUtils;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import java.util.List;

/**
 * The end of the message list of an open WhatsApp chat. The list accepts a scroll forward from its
 * last message without moving or sending a scroll event, and puts focus on an earlier message
 * while it lays out its rows. A swipe from the last message goes on to the Emoji, GIFs and stickers
 * button without scrolling.
 *
 * <p>A chat is told by its window, not by its activity: on an unfolded Fold the chat list and the
 * chat share one activity.
 */
final class WhatsAppChatEnd {

  static final String PACKAGE = "com.whatsapp";

  /** The message list of a chat. */
  static final String LIST_ID = "android:id/list";

  /** The message field below the message list of an open chat. */
  static final String ENTRY_ID = "com.whatsapp:id/entry";

  /**
   * The button that scrolls a chat to its last message. WhatsApp shows it while the chat is scrolled
   * up from its end, where a message shown whole at the bottom of the list isn't the last one.
   */
  static final String SCROLL_BOTTOM_ID = "com.whatsapp:id/scroll_bottom";

  /** How far above the bottom of the list its last message can end and count as at the end. */
  static final float END_SLACK_DP = 8;

  /** How many pixels of the last message can be cut off by rounding and count as shown whole. */
  private static final int ROUNDING_PX = 1;

  private static final int MAX_ITEM_DEPTH = 8;

  private WhatsAppChatEnd() {}

  /**
   * Whether {@code pivot} is in the last message of the message list {@code list} of an open
   * WhatsApp chat, shown whole at the bottom of the list, within {@code slackPx}.
   */
  static boolean isAtChatEnd(
      AccessibilityNodeInfoCompat list, AccessibilityNodeInfoCompat pivot, int slackPx) {
    if (!isMessageList(list)) {
      return false;
    }
    Rect listBounds = new Rect();
    list.getBoundsInScreen(listBounds);
    if (!lastRowEndsList(list, pivot, listBounds, slackPx)) {
      return false;
    }
    AccessibilityNodeInfoCompat root = AccessibilityNodeInfoUtils.getRoot(list);
    if (root == null || anyShown(root.findAccessibilityNodeInfosByViewId(SCROLL_BOTTOM_ID))) {
      return false;
    }
    List<AccessibilityNodeInfoCompat> entries = root.findAccessibilityNodeInfosByViewId(ENTRY_ID);
    for (AccessibilityNodeInfoCompat entry : entries) {
      if (!entry.isVisibleToUser()) {
        continue;
      }
      Rect entryBounds = new Rect();
      entry.getBoundsInScreen(entryBounds);
      if (isEntryBelowList(entryBounds, listBounds, slackPx)) {
        return true;
      }
    }
    return false;
  }

  /** Whether any of {@code nodes} is shown on the screen. */
  @VisibleForTesting
  static boolean anyShown(List<AccessibilityNodeInfoCompat> nodes) {
    for (AccessibilityNodeInfoCompat node : nodes) {
      if (node == null || !node.isVisibleToUser()) {
        continue;
      }
      Rect bounds = new Rect();
      node.getBoundsInScreen(bounds);
      if (!bounds.isEmpty()) {
        return true;
      }
    }
    return false;
  }

  /** Whether {@code list} is the message list of a WhatsApp chat. */
  @VisibleForTesting
  static boolean isMessageList(AccessibilityNodeInfoCompat list) {
    return TextUtils.equals(list.getPackageName(), PACKAGE)
        && TextUtils.equals(list.getViewIdResourceName(), LIST_ID);
  }

  /**
   * Whether {@code pivot} is in the last shown child of {@code list}, at {@code listBounds}, and
   * that child is shown whole and ends within {@code slackPx} of the list's bottom.
   */
  @SuppressWarnings("deprecation") // getBoundsInParent is the only unclipped size a node reports.
  @VisibleForTesting
  static boolean lastRowEndsList(
      AccessibilityNodeInfoCompat list,
      AccessibilityNodeInfoCompat pivot,
      Rect listBounds,
      int slackPx) {
    AccessibilityNodeInfoCompat row = rowOf(list, pivot);
    if (row == null || !row.equals(lastShownChild(list))) {
      return false;
    }
    Rect shown = new Rect();
    row.getBoundsInScreen(shown);
    Rect size = new Rect();
    row.getBoundsInParent(size);
    return endsListWhole(shown, size.height(), listBounds, slackPx);
  }

  /**
   * Whether a row shown at {@code shown}, {@code height} tall unclipped, is shown whole inside a
   * list at {@code list} and ends within {@code slackPx} of the list's bottom. A row cut off at the
   * bottom can have more rows after it, which the list hasn't laid out.
   */
  @VisibleForTesting
  static boolean endsListWhole(Rect shown, int height, Rect list, int slackPx) {
    return !shown.isEmpty()
        && !list.isEmpty()
        && shown.height() >= height - ROUNDING_PX
        && shown.top >= list.top
        && shown.bottom <= list.bottom
        && shown.bottom >= list.bottom - slackPx;
  }

  /**
   * Whether the message field at {@code entry} is below the list at {@code list}, in the same
   * pane: an open chat. On an unfolded Fold the chat list beside it has no field below it.
   */
  @VisibleForTesting
  static boolean isEntryBelowList(Rect entry, Rect list, int slackPx) {
    return !entry.isEmpty()
        && !list.isEmpty()
        && entry.top >= list.bottom - slackPx
        && entry.centerX() >= list.left
        && entry.centerX() <= list.right;
  }

  /** Returns the child of {@code list} that holds {@code node}, or null. */
  private static @Nullable AccessibilityNodeInfoCompat rowOf(
      AccessibilityNodeInfoCompat list, AccessibilityNodeInfoCompat node) {
    AccessibilityNodeInfoCompat item = node;
    for (int depth = 0; item != null && depth <= MAX_ITEM_DEPTH; depth++) {
      AccessibilityNodeInfoCompat parent = item.getParent();
      if (list.equals(parent)) {
        return item;
      }
      item = parent;
    }
    return null;
  }

  /** Returns the last child of {@code list} that is shown, or null. */
  private static @Nullable AccessibilityNodeInfoCompat lastShownChild(
      AccessibilityNodeInfoCompat list) {
    for (int i = list.getChildCount() - 1; i >= 0; i--) {
      AccessibilityNodeInfoCompat child = list.getChild(i);
      if (child == null || !child.isVisibleToUser()) {
        continue;
      }
      Rect bounds = new Rect();
      child.getBoundsInScreen(bounds);
      if (!bounds.isEmpty()) {
        return child;
      }
    }
    return null;
  }
}
