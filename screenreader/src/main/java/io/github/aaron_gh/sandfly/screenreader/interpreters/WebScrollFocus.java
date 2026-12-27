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

package io.github.aaron_gh.sandfly.screenreader.interpreters;

import android.graphics.Rect;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.NavigationTarget;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.NavigationAction;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils;
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity;
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker;
import java.util.List;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Tells the user's scrolls of web content from the page's own, and where focus is after them.
 *
 * <p>Web content keeps accessibility focus on an item that scrolls out of view. So after a manual
 * scroll that leaves focus out of view, focus moves to the browse buffer's first item in view, or
 * the last when scrolling back.
 *
 * <p>Chrome clips the bounds of web nodes at the top and bottom of its viewport. A node above or
 * below the viewport has an inverted or zero-height rectangle at that edge, and a node that lies
 * across an edge ends at that edge.
 */
final class WebScrollFocus {

  /** How long after the fingers leave the screen the page can still be moving from a fling. */
  @VisibleForTesting static final long FLING_MS = 3000;

  private WebScrollFocus() {}

  static boolean isPlainTouchNavigation(@Nullable NavigationAction action) {
    return action != null && action.actionType == NavigationAction.DIRECTIONAL_NAVIGATION
        && action.targetType == NavigationTarget.TARGET_DEFAULT
        && action.inputMode == InputModeTracker.INPUT_MODE_TOUCH
        && action.originalNavigationGranularity == CursorGranularity.DEFAULT;
  }

  /** A flick to an item already in view does not stop a preceding manual fling. */
  static boolean continuesManualScrollAfterNavigation(
      long eventTime, long manualTime, long focusTime, int focusSource, boolean forward,
      AccessibilityNodeInfoCompat focusedThen, AccessibilityNodeInfoCompat viewportNode) {
    if (manualTime < 0 || focusTime <= manualTime || eventTime < focusTime
        || eventTime - manualTime > FLING_MS
        || focusSource != FocusActionInfo.LOGICAL_NAVIGATION
        || focusedThen.getWindowId() != viewportNode.getWindowId()
        || focusedThen.isEditable()
        || !WebInterfaceUtils.supportsWebActions(focusedThen)) {
      return false;
    }
    Rect focusBounds = new Rect();
    Rect viewport = new Rect();
    focusedThen.getBoundsInScreen(focusBounds);
    viewportNode.getBoundsInScreen(viewport);
    if (viewport.isEmpty()) return false;
    // A normal browser scroll moves towards an offscreen navigation target. A preceding
    // manual fling can instead keep moving away from it, even if focus delivery was late.
    boolean wasInView = focusedThen.isVisibleToUser() && !focusBounds.isEmpty()
        && !isOutside(focusBounds, viewport);
    return wasInView || (forward ? isAbove(focusBounds, viewport) : isBelow(focusBounds, viewport));
  }

  /** Whether a scroll from {@code node} can concern focus in web content. Asks the app nothing. */
  static boolean isWebContent(@Nullable AccessibilityNodeInfoCompat node) {
    return WebInterfaceUtils.supportsWebActions(node) || Role.getRole(node) == Role.ROLE_WEB_VIEW;
  }

  /**
   * Whether {@code node} scrolls only sideways, as a strip of category tabs does. Chrome gives a
   * scrollable node the directions it can scroll in as actions. Asks the app nothing.
   */
  static boolean scrollsOnlySideways(@Nullable AccessibilityNodeInfoCompat node) {
    if (node == null) {
      return false;
    }
    boolean sideways = false;
    for (AccessibilityActionCompat action : node.getActionList()) {
      int id = action.getId();
      if (id == AccessibilityActionCompat.ACTION_SCROLL_UP.getId()
          || id == AccessibilityActionCompat.ACTION_SCROLL_DOWN.getId()) {
        return false;
      }
      sideways |=
          id == AccessibilityActionCompat.ACTION_SCROLL_LEFT.getId()
              || id == AccessibilityActionCompat.ACTION_SCROLL_RIGHT.getId();
    }
    return sideways;
  }

  /**
   * Whether a scroll at {@code scrollTime} came from the user's fingers: a touch interaction that
   * started before it was still going on, or ended less than {@link #FLING_MS} before it. A swipe
   * is a touch interaction too, so the scroll does not count if focus moved after the touch
   * started: the page then scrolls to show the item that a swipe or continuous reading focused.
   * All times are {@link android.os.SystemClock#uptimeMillis} times, or -1 when not known.
   */
  static boolean isUserScroll(
      long scrollTime,
      long touchStartTime,
      long touchEndTime,
      boolean touching,
      long previousTouchStartTime,
      long previousTouchEndTime,
      long focusTime) {
    if (touchStartTime > scrollTime) {
      // A new touch started after the scroll, such as a swipe before the scroll was handled.
      return isUserScroll(
          scrollTime, previousTouchStartTime, previousTouchEndTime, /* touching= */ false, focusTime);
    }
    return isUserScroll(scrollTime, touchStartTime, touchEndTime, touching, focusTime);
  }

  /**
   * The time of the last focus action for {@link #isUserScroll}. Focus placed by manual scroll
   * recovery doesn't end the fling that caused it, which can move that item out of view again.
   */
  static long focusTimeForUserScroll(int sourceAction, long focusTime) {
    return sourceAction == FocusActionInfo.MANUAL_SCROLL ? -1 : focusTime;
  }

  /** {@link #isUserScroll} for a scroll during or after the touch interaction given. */
  static boolean isUserScroll(
      long scrollTime, long touchStartTime, long touchEndTime, boolean touching, long focusTime) {
    if (touchStartTime < 0 || scrollTime < touchStartTime || focusTime >= touchStartTime) {
      return false;
    }
    return touching || (touchEndTime >= touchStartTime && scrollTime - touchEndTime < FLING_MS);
  }

  /**
   * Whether {@code bounds} lie outside {@code viewport}. Bounds that are all zero are unknown, and
   * not outside.
   */
  static boolean isOutside(Rect bounds, Rect viewport) {
    if (bounds.left == 0 && bounds.top == 0 && bounds.right == 0 && bounds.bottom == 0) {
      return false;
    }
    return !(Math.min(bounds.left, bounds.right) < viewport.right
        && Math.max(bounds.left, bounds.right) > viewport.left
        && Math.min(bounds.top, bounds.bottom) < viewport.bottom
        && Math.max(bounds.top, bounds.bottom) > viewport.top);
  }

  /**
   * Returns the part of {@code viewport} below {@code strip}, when the strip lies across the top of
   * the viewport and the page keeps it there, such as a strip of category tabs fixed below a page
   * header. Items that scroll under the strip and the header above it are hidden. Returns {@code
   * viewport} for a strip elsewhere.
   */
  static Rect belowFixedStrip(Rect viewport, Rect strip) {
    Rect result = new Rect(viewport);
    Rect bounds = new Rect(strip);
    bounds.sort();
    int height = viewport.height();
    if (bounds.isEmpty()
        || height <= 0
        || bounds.top >= viewport.top + height / 3
        || bounds.bottom <= viewport.top
        || bounds.bottom > viewport.top + height / 2
        || bounds.left >= viewport.right
        || bounds.right <= viewport.left
        || bounds.width() * 2 < viewport.width()) {
      return result;
    }
    result.top = bounds.bottom;
    return result;
  }

  /**
   * Whether {@code bounds} lie under a strip fixed across the top of {@code viewport}, or the
   * header above it: outside the part of the viewport below the strip, and not in the strip.
   */
  static boolean isUnderFixedStrip(Rect bounds, Rect viewport, Rect strip) {
    Rect below = belowFixedStrip(viewport, strip);
    if (below.top <= viewport.top) {
      return false;
    }
    Rect sortedStrip = new Rect(strip);
    sortedStrip.sort();
    if (Math.min(bounds.top, bounds.bottom) >= sortedStrip.top
        && Math.max(bounds.top, bounds.bottom) <= sortedStrip.bottom) {
      // In the strip.
      return false;
    }
    return isOutside(bounds, below);
  }

  /** Whether {@code bounds} lie above {@code viewport}. Bounds that are all zero are unknown. */
  private static boolean isAbove(Rect bounds, Rect viewport) {
    return isOutside(bounds, viewport) && Math.max(bounds.top, bounds.bottom) <= viewport.top;
  }

  /** Whether {@code bounds} lie below {@code viewport}. Bounds that are all zero are unknown. */
  private static boolean isBelow(Rect bounds, Rect viewport) {
    return isOutside(bounds, viewport) && Math.min(bounds.top, bounds.bottom) >= viewport.bottom;
  }

  /** Whether {@code node} is an app's WebView itself, outside the web content Chromium reports. */
  private static boolean isNativeWebView(AccessibilityNodeInfoCompat node) {
    return Role.getRole(node) == Role.ROLE_WEB_VIEW
        && !WebInterfaceUtils.supportsWebActions(node);
  }

  /** Whether {@code current} is the node {@code saved} was, not another node with its ID. */
  static boolean sameIdentity(
      AccessibilityNodeInfoCompat saved, AccessibilityNodeInfoCompat current) {
    if (!saved.equals(current) || saved.getWindowId() != current.getWindowId()) return false;
    String id = saved.getUniqueId();
    return id != null ? id.equals(current.getUniqueId())
        : current.getUniqueId() == null && isNativeWebView(saved) && isNativeWebView(current);
  }

  /** A native WebView and its own root document report the same physical viewport. */
  @VisibleForTesting
  static boolean sameNativeViewport(AccessibilityNodeInfoCompat first,
      AccessibilityNodeInfoCompat second, List<AccessibilityNodeInfoCompat> path) {
    for (int i = 0; i + 1 < path.size(); i++) {
      AccessibilityNodeInfoCompat document = path.get(i);
      AccessibilityNodeInfoCompat host = path.get(i + 1);
      if (isNativeWebView(host) && Role.getRole(document) == Role.ROLE_WEB_VIEW
          && "rootWebArea".contentEquals(String.valueOf(
              AccessibilityNodeInfoUtils.getChromeRole(document)))
          && ((sameIdentity(first, host) && sameIdentity(second, document))
              || (sameIdentity(second, host) && sameIdentity(first, document)))) return true;
    }
    return false;
  }
}
