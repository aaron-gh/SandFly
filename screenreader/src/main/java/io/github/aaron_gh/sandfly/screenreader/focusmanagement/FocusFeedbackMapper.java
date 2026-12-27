/*
 * Copyright (C) 2020 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.screenreader.focusmanagement;

import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.CLEAR;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.CLICK_NODE;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.FOCUS_FOR_TOUCH;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.INITIAL_FOCUS_FIRST_CONTENT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.INITIAL_FOCUS_FOLLOW_INPUT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.INITIAL_FOCUS_RESTORE;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.LONG_CLICK_NODE;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.RESTORE_FOCUS_KEPT_AFTER_BACK;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.RESTORE_TO_CACHE;

import android.graphics.Rect;
import android.os.Build;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat;
import androidx.core.view.accessibility.AccessibilityWindowInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.gesture.HoverlessWindows;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Feedback.Focus;
import io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action;
import io.github.aaron_gh.sandfly.screenreader.Feedback.NodeAction;
import io.github.aaron_gh.sandfly.screenreader.Feedback.Part;
import io.github.aaron_gh.sandfly.screenreader.Mappers;
import io.github.aaron_gh.sandfly.screenreader.Mappers.Variables;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.interpreter.ScreenState;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo;
import io.github.aaron_gh.sandfly.screenreader.web.BrowseBuffers;
import io.github.aaron_gh.sandfly.utils.AccessibilityNode;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.Filter;
import io.github.aaron_gh.sandfly.utils.FocusFinder;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.LogDepth;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SearchDirectionOrUnknown;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategyUtils;
import java.util.ArrayList;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Feedback-mapper for window & touch events generating focus actions. */
public class FocusFeedbackMapper {

  // Static methods only
  private FocusFeedbackMapper() {}

  /** Maps window-events to focus actions. */
  public static Feedback mapWindowChangeToFocusAction(
      EventId eventId, Variables variables, int depth) {

    LogDepth.logFunc(Mappers.LOG_TAG, ++depth, "mapWindowChangeToFocusAction");

    @Nullable ScreenState screenState = variables.screenState(depth);

    // A Back left focus on a control that both screens show, such as Navigate up: focus returns to
    // the screen shown again, or stays on the control when nothing there is found.
    if (variables.focusKeptAfterBack(depth)) {
      return Feedback.create(eventId, toFeedbackPart(RESTORE_FOCUS_KEPT_AFTER_BACK, screenState));
    }

    // On TV, we only try to follow input focus.
    if (FormFactorUtils.isAndroidTv()) {
      return Feedback.create(eventId, toFeedbackPart(INITIAL_FOCUS_FOLLOW_INPUT, screenState));
    }

    // The active window has no valid focus. Clear focus left in another window, so that the next
    // swipe starts in the active window.
    if (!FocusProcessorForScreenStateChange.focusesNewWindows()) {
      return Feedback.create(eventId, toFeedbackPart(CLEAR, screenState));
    }

    ArrayList<Part> feedbackFailovers = new ArrayList<>();
    // Force restore accessibility-focus.
    if (variables.forceRestoreFocus(depth)) {
      feedbackFailovers.add(toFeedbackPart(RESTORE_TO_CACHE, screenState));
    }
    // Fail-over to restore accessibility-focus on resurfaced window.
    feedbackFailovers.add(toFeedbackPart(INITIAL_FOCUS_RESTORE, screenState));
    // Fail-over to move accessibility-focus to input-focus.
    feedbackFailovers.add(toFeedbackPart(INITIAL_FOCUS_FOLLOW_INPUT, screenState));
    // Fail-over to accessibility-focus on first non-title content.
    feedbackFailovers.add(toFeedbackPart(INITIAL_FOCUS_FIRST_CONTENT, screenState));

    return Feedback.create(eventId, feedbackFailovers);
  }

  private static Part toFeedbackPart(Action action, @Nullable ScreenState screenState) {
    return Feedback.part()
        .setFocus(Feedback.focus(action).setScreenState(screenState).build())
        .build();
  }

  // Whether touching the screen, or touching an item before it is focused, stops speech.
  private static volatile boolean touchStopsSpeech = true;

  public static void setTouchStopsSpeech(boolean stops) {
    touchStopsSpeech = stops;
  }

  public static boolean touchStopsSpeech() {
    return touchStopsSpeech;
  }

  /** Maps touch-events to focus actions. */
  public static @Nullable Feedback mapTouchToFocusAction(
      EventId eventId, Variables variables, int depth) {

    LogDepth.logFunc(Mappers.LOG_TAG, ++depth, "mapTouchToFocusAction");

    @Nullable AccessibilityNodeInfoCompat touchTarget = variables.touchTarget(depth); // Not owner

    switch (variables.touchAction(depth)) {
      case TOUCH_NOTHING -> {
        return Feedback.create(
            eventId,
            Feedback.sound(R.raw.view_entered).vibration(R.array.view_hovered_pattern).build());
      }
      case TOUCH_START, TOUCH_ENTERED_UNFOCUSED_NODE -> {
        // Without this, speech stops when touch focuses an item instead, below.
        return touchStopsSpeech
            ? Feedback.create(eventId, Feedback.part().setInterruptGentle(true).build())
            : null;
      }
      case TOUCH_FOCUSED_NODE -> {
        // Focus is moved again, so the item is spoken again.
        return toTouchFocusFeedback(
            eventId,
            Feedback.focus(FOCUS_FOR_TOUCH).setTarget(touchTarget).setForceRefocus(true),
            /* speaks= */ true);
      }
      case TOUCH_UNFOCUSED_NODE -> {
        // A finger that moves onto another part of the focused item, such as its label, leaves
        // focus where it is, and the item's speech plays on.
        return toTouchFocusFeedback(
            eventId,
            Feedback.focus(FOCUS_FOR_TOUCH).setTarget(touchTarget),
            /* speaks= */ touchTarget != null && !touchTarget.isAccessibilityFocused());
      }
      case LIFT -> {
        return toFeedback(eventId, Feedback.focus(CLICK_NODE).setTarget(touchTarget));
      }
      case TAP -> {
        if (variables.singleTap(depth)) {
          return toFeedback(eventId, Feedback.focus(CLICK_NODE).setTarget(touchTarget));
        }
      }
      case LONG_PRESS -> {
        return toFeedback(eventId, Feedback.focus(LONG_CLICK_NODE).setTarget(touchTarget));
      }
      default -> {
        return null;
      }
    }
    return null;
  }

  private static Feedback toFeedback(@Nullable EventId eventId, Focus.Builder focus) {
    return Feedback.create(eventId, Feedback.part().setFocus(focus.build()).build());
  }

  /**
   * Focuses an item by touch. With Stop speech when touching the screen off, focusing an item that
   * is then spoken ({@code speaks}) stops all speech first. The item's own speech only interrupts
   * speech that new speech can interrupt, so notifications, window titles, live regions and other
   * such speech would otherwise play on, and the item would be spoken only after them.
   */
  private static Feedback toTouchFocusFeedback(
      @Nullable EventId eventId, Focus.Builder focus, boolean speaks) {
    return Feedback.create(
        eventId,
        Feedback.part()
            .setInterruptGentle(speaks && !touchStopsSpeech)
            .setFocus(focus.build())
            .build());
  }

  /**
   * Returns the item to focus on the page {@code pager} has just turned to: the item the app asks
   * to focus first, if it has something to speak, or else the first item in view on the page that
   * has, or null. TikTok's video feed starts each page with an unlabelled frame, and the pager
   * itself takes focus, so the page's first item would be read as "Unlabelled" or "Page" on every
   * video.
   */
  public static @Nullable AccessibilityNodeInfoCompat firstSpokenItemOfPage(
      AccessibilityNodeInfoCompat pager,
      TraversalStrategy traversalStrategy,
      Filter<AccessibilityNodeInfoCompat> nodeFilter,
      @Nullable Map<AccessibilityNodeInfoCompat, Boolean> speakingNodesCache) {
    Filter<AccessibilityNodeInfoCompat> pageFilter =
        nodeFilter.and(
            Filter.node(
                (node) ->
                    !pager.equals(node)
                        && AccessibilityNodeInfoUtils.isSpeakingNode(node, speakingNodesCache)));
    @Nullable AccessibilityNodeInfoCompat initial = traversalStrategy.focusInitial(pager);
    if (pageFilter.accept(initial)) {
      return initial;
    }
    return TraversalStrategyUtils.findFirstFocusInNodeTree(
        traversalStrategy, pager, TraversalStrategy.SEARCH_FOCUS_FORWARD, pageFilter);
  }

  /**
   * Whether {@code pager} is a feed of full-screen pages that turn up and down, as TikTok, Reels
   * and Shorts are: it covers most of its window, and it turned vertically, as {@code scrollEvent}
   * reports, or it scrolls only up and down.
   */
  public static boolean isFeedPager(
      AccessibilityNodeInfoCompat pager, @Nullable AccessibilityEvent scrollEvent) {
    AccessibilityWindowInfoCompat window = AccessibilityNodeInfoUtils.getWindow(pager);
    if (window == null) {
      return false;
    }
    Rect windowBounds = new Rect();
    window.getBoundsInScreen(windowBounds);
    Rect pagerBounds = new Rect();
    pager.getBoundsInScreen(pagerBounds);
    return HoverlessWindows.coversMostOf(pagerBounds, windowBounds)
        && turnsVertically(pager, scrollEvent);
  }

  private static boolean turnsVertically(
      AccessibilityNodeInfoCompat pager, @Nullable AccessibilityEvent scrollEvent) {
    // Android 9 and later report how far the view scrolled; -1 is no value.
    if (scrollEvent != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
      int dx = scrollEvent.getScrollDeltaX();
      int dy = scrollEvent.getScrollDeltaY();
      if (dy != 0 && dy != -1) {
        return dx == 0 || dx == -1;
      }
      if (dx != 0 && dx != -1) {
        return false;
      }
    }
    boolean upDown = false;
    boolean sideways = false;
    for (AccessibilityActionCompat action : pager.getActionList()) {
      int id = action.getId();
      if (id == AccessibilityActionCompat.ACTION_SCROLL_UP.getId()
          || id == AccessibilityActionCompat.ACTION_SCROLL_DOWN.getId()
          || id == AccessibilityActionCompat.ACTION_PAGE_UP.getId()
          || id == AccessibilityActionCompat.ACTION_PAGE_DOWN.getId()) {
        upDown = true;
      } else if (id == AccessibilityActionCompat.ACTION_SCROLL_LEFT.getId()
          || id == AccessibilityActionCompat.ACTION_SCROLL_RIGHT.getId()
          || id == AccessibilityActionCompat.ACTION_PAGE_LEFT.getId()
          || id == AccessibilityActionCompat.ACTION_PAGE_RIGHT.getId()) {
        sideways = true;
      }
    }
    return upDown && !sideways;
  }

  /**
   * Feedback-mapping function. {@code ownPackage} is the screen reader's package, whose windows are
   * not read ahead; see {@link WindowNodePrefetcher#prefetch}.
   */
  public static Part.@Nullable Builder onNodeManuallyScrolled(
      Variables variables, int depth, FocusFinder focusFinder, String ownPackage) {

    LogDepth.logFunc(Mappers.LOG_TAG, ++depth, "onNodeManuallyScrolled");

    // Showing an item that is already in view could move the content the user just scrolled.
    @Nullable AccessibilityNodeInfoCompat item = variables.itemInView(depth);
    if (item != null) {
      // On a page, the browse buffer's item, such as a heading rather than its text.
      item = BrowseBuffers.itemFor(item);
      return Feedback.part()
          .setFocus(
              Feedback.focus(
                      item,
                      new FocusActionInfo.Builder()
                          .setSourceAction(FocusActionInfo.MANUAL_SCROLL)
                          .build())
                  .build());
    }

    @SearchDirectionOrUnknown int direction = variables.scrollDirection(depth);
    @Nullable AccessibilityNodeInfoCompat scrolledNode = variables.source(depth); // Not owner.
    if (scrolledNode == null) {
      return null;
    }
    @Nullable AccessibilityNodeInfoCompat browseItem = BrowseBuffers.getFocusedItem();
    if (browseItem != null
        && browseItem.getWindowId() == scrolledNode.getWindowId()
        && BrowseBuffers.windowsWithPages().contains(scrolledNode.getWindowId())) {
      // A page scrolled to show an item that browse mode moved to, whose node the page then drew
      // again: browse mode keeps its place, and the page itself isn't focused.
      return null;
    }

    // The scroll cleared the scrolled node's subtree from Android's node cache, and the order
    // below reads it again one node at a time: a launcher's pages took 350 to 440 ms on each page
    // turn (#541). Read it on several threads first, as a swipe does before it builds its order.
    // The order reads nothing below web content, which is read through its own actions.
    if (!WebInterfaceUtils.supportsWebActions(scrolledNode)) {
      WindowNodePrefetcher.prefetch(scrolledNode, ownPackage);
    }

    // Try to focus on the next/previous focusable node.
    TraversalStrategy traversalStrategy =
        TraversalStrategyUtils.getTraversalStrategy(scrolledNode, focusFinder, direction);
    final @Nullable Map<AccessibilityNodeInfoCompat, Boolean> speakingNodesCache =
        traversalStrategy.getSpeakingNodesCache();
    Filter<AccessibilityNodeInfoCompat> nodeFilter =
        Filter.node((node) -> AccessibilityNodeInfoUtils.shouldFocusNode(node, speakingNodesCache));

    @Nullable AccessibilityNodeInfoCompat nodeToFocus = null;

    // If the app developer requests the initial focus position on the ViewPager, use it as the
    // initial focus instead of focusing on the first or last item on the page.
    boolean pageTurned = Role.getRole(scrolledNode) == Role.ROLE_PAGER;
    if (pageTurned) {
      LogDepth.logFunc(Mappers.LOG_TAG, ++depth, "ViewPager switches pages.");
      nodeToFocus =
          firstSpokenItemOfPage(scrolledNode, traversalStrategy, nodeFilter, speakingNodesCache);
    }

    if (nodeToFocus == null) {
      @Nullable AccessibilityNodeInfoCompat currentNode = variables.currentNode(depth);
      if (currentNode == null) {
        nodeToFocus =
            TraversalStrategyUtils.findFirstFocusInNodeTree(
                traversalStrategy, scrolledNode, direction, nodeFilter);
      } else {
        nodeToFocus =
            TraversalStrategyUtils.searchFocus(
                traversalStrategy, currentNode, direction, nodeFilter);
        // If searchFocus can not find a node, we fallback to find initial focus in node tree.
        if (nodeToFocus == null) {
          nodeToFocus =
              TraversalStrategyUtils.findFirstFocusInNodeTree(
                  traversalStrategy, scrolledNode, direction, nodeFilter);
        }
      }
    }

    if (nodeToFocus == null) {
      return null;
    }

    // A feed of full-screen videos turned with the fingers, such as TikTok's, is heard by its scroll
    // sound, as with TalkBack, which leaves focus where it was. Focus moves to the new video without
    // speaking, and the next swipe reads it. Other pagers, such as onboarding screens and galleries,
    // read the new page's first item as before.
    boolean silent = pageTurned && isFeedPager(scrolledNode, variables.event(depth));
    FocusActionInfo focusActionInfo =
        new FocusActionInfo.Builder()
            .setSourceAction(FocusActionInfo.MANUAL_SCROLL)
            .setForceMuteFeedback(silent)
            .build();

    return Feedback.part()
        .setFocus(Feedback.focus(nodeToFocus, focusActionInfo).build())
        .setNodeAction(
            NodeAction.builder()
                .setTarget(AccessibilityNode.takeOwnership(nodeToFocus))
                .setActionId(AccessibilityAction.ACTION_SHOW_ON_SCREEN.getId())
                .build());
  }
}
