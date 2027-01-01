/*
 * Copyright (C) 2015 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.utils;

import android.os.Bundle;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;

/** Used to perform an action on a AccessibilityNodeInfoCompat and log relevant information. */
public class PerformActionUtils {
  private static final String TAG = "PerformActionUtils";

  /** Whether an app may move the cursor or change the text of a field after {@code action}. */
  private static boolean changesTextOrCursor(int action) {
    return action == AccessibilityNodeInfoCompat.ACTION_CLICK
        || action == AccessibilityNodeInfoCompat.ACTION_LONG_CLICK
        || action == AccessibilityNodeInfoCompat.ACTION_SET_SELECTION
        || action == AccessibilityNodeInfoCompat.ACTION_SET_TEXT
        || action == AccessibilityNodeInfoCompat.ACTION_CUT
        || action == AccessibilityNodeInfoCompat.ACTION_PASTE
        || action == AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY
        || action == AccessibilityNodeInfoCompat.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY;
  }

  // Far in the past, without overflowing when subtracted from an event time.
  private static volatile long lastActionOutsideKeyboard = Long.MIN_VALUE / 2;

  /**
   * When SandFly last clicked an item or moved a cursor outside the keyboard, in uptime
   * milliseconds: the cursor moves and text changes that follow are SandFly's, not the keyboard's.
   */
  public static long lastActionOutsideKeyboard() {
    return lastActionOutsideKeyboard;
  }

  /** Sets when SandFly last acted outside the keyboard, in uptime milliseconds, for tests. */
  @VisibleForTesting
  public static void setLastActionOutsideKeyboard(long uptimeMs) {
    lastActionOutsideKeyboard = uptimeMs;
  }

  /** How long after a move by character an app's cursor move counts as that move. */
  private static final long CHARACTER_MOVE_MS = 1000;

  // When SandFly last moved through text by character with the app's own movement, in uptime
  // milliseconds, taken before the move.
  private static volatile long lastCharacterMove = Long.MIN_VALUE / 2;

  /**
   * Whether a cursor move at {@code eventTime}, in uptime milliseconds, is SandFly's move by
   * character through the text of a field, which the app reports as a cursor move.
   */
  public static boolean isCharacterMoveAt(long eventTime) {
    long sinceMove = eventTime - lastCharacterMove;
    return sinceMove >= 0 && sinceMove <= CHARACTER_MOVE_MS;
  }

  /** Whether {@code action} with {@code args} moves through text by character. */
  @VisibleForTesting
  static boolean isCharacterMove(int action, @Nullable Bundle args) {
    return (action == AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY
            || action == AccessibilityNodeInfoCompat.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY)
        && args != null
        && args.getInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_MOVEMENT_GRANULARITY_INT)
            == AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_CHARACTER;
  }

  /**
   * Records a move by character through the text of a field starting at {@code uptimeMs}, for
   * speech of the move given before the app makes it.
   */
  public static void setLastCharacterMove(long uptimeMs) {
    lastCharacterMove = uptimeMs;
  }

  /** Told of each action the screen reader performs on an item, such as a click. */
  public interface ActionListener {
    void onActionPerformed(AccessibilityNodeInfoCompat node, int action);

    /** Told of an action about to be performed, while the screen is still as it was. */
    default void onActionPerforming(AccessibilityNodeInfoCompat node, int action) {}
  }

  private static final java.util.concurrent.CopyOnWriteArrayList<ActionListener> actionListeners =
      new java.util.concurrent.CopyOnWriteArrayList<>();

  /** Adds a listener told of actions performed, once. */
  public static void addActionListener(ActionListener listener) {
    actionListeners.addIfAbsent(listener);
  }

  public static void removeActionListener(ActionListener listener) {
    actionListeners.remove(listener);
  }

  public static boolean performAction(
      @Nullable AccessibilityNodeInfoCompat node, int action, @Nullable EventId eventId) {
    return performAction(node, action, null /* args */, eventId);
  }

  public static boolean performAction(
      @Nullable AccessibilityNodeInfoCompat node,
      int action,
      Bundle args,
      @Nullable EventId eventId) {
    if (node == null) {
      return false;
    }

    for (ActionListener listener : actionListeners) {
      listener.onActionPerforming(node, action);
    }
    long start = SystemClock.uptimeMillis();
    boolean result = node.performAction(action, args);
    if (result && changesTextOrCursor(action) && !AccessibilityNodeInfoUtils.isKeyboard(node)) {
      lastActionOutsideKeyboard = SystemClock.uptimeMillis();
    }
    if (result && isCharacterMove(action, args)) {
      lastCharacterMove = start;
    }
    if (result) {
      for (ActionListener listener : actionListeners) {
        listener.onActionPerformed(node, action);
      }
    }
    LogUtils.d(
        TAG,
        "perform action=%d=%s returns %s with args=%s on node=%s for event=%s",
        action,
        AccessibilityNodeInfoUtils.actionToString(action),
        result,
        args,
        node,
        eventId);

    return result;
  }

  public static boolean showOnScreen(
      @Nullable AccessibilityNodeInfoCompat node, @Nullable EventId eventId) {
    return performAction(node, AccessibilityAction.ACTION_SHOW_ON_SCREEN.getId(), eventId);
  }

  public static boolean isNodeSupportAction(AccessibilityNodeInfoCompat node, int actionId) {
    if (node == null) {
      return false;
    }

    for (AccessibilityActionCompat action : node.getActionList()) {
      if (actionId == action.getId()) {
        return true;
      }
    }

    return false;
  }
}
