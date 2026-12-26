/*
 * Copyright (C) 2017 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.screenreader.focusmanagement.interpreter;

import static io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker.INPUT_MODE_TOUCH;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.accessibility.AccessibilityEvent;
import androidx.annotation.Nullable;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.HomeScreenPages;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.TouchExplorationAction;
import io.github.aaron_gh.sandfly.screenreader.gesture.HoverlessWindows;
import io.github.aaron_gh.sandfly.screenreader.report.LateInputNotes;
import io.github.aaron_gh.sandfly.screenreader.screenelements.ScreenElements;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventListener;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.WeakReferenceHandler;
import io.github.aaron_gh.sandfly.utils.gestures.GestureUtils;
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.util.ArrayList;
import java.util.List;

/**
 * Interprets {@link AccessibilityEvent} for touch exploration actions.
 *
 * <p>This class handles the events during touch exploration, and works around some unexpected
 * events:
 *
 * <ul>
 *   <li>Filters duplicated {@link AccessibilityEvent#TYPE_VIEW_HOVER_ENTER} events from a single
 *       hover enter action.
 *   <li>Filters unexpected {@link AccessibilityEvent#TYPE_VIEW_HOVER_ENTER} events from container
 *       node when touching on a child node.
 * </ul>
 */
public class TouchExplorationInterpreter implements AccessibilityEventListener {

  private static final String TAG = "TouchExplorationInterpreter";

  /** Listens to {@link TouchExplorationAction}. */
  public interface TouchExplorationActionListener {

    /**
     * Callback when the user performs a touch exploration action.
     *
     * @return {@code true} if any accessibility action is successfully performed.
     */
    boolean onTouchExplorationAction(TouchExplorationAction action, EventId eventId);
  }

  private static final int EVENT_MASK =
      AccessibilityEvent.TYPE_TOUCH_INTERACTION_START
          | AccessibilityEvent.TYPE_TOUCH_INTERACTION_END
          | AccessibilityEvent.TYPE_VIEW_HOVER_ENTER
          | AccessibilityEvent.TYPE_VIEW_HOVER_EXIT;

  private final InputModeTracker inputModeTracker;
  private final Context context;
  private final PostDelayHandler postDelayHandler;

  private AccessibilityNodeInfoCompat lastTouchedNode;

  /**
   * The node of the hover whose empty touch action is pending: a hover that found nothing to focus.
   * See {@link HoverlessWindows}.
   */
  private @Nullable AccessibilityNodeInfoCompat emptyTouchedNode;

  /**
   * The source of the last hover that found an item to focus, kept across touches. Chrome reports
   * no hover for the node it reported last, so a touch on that node again reaches only its
   * window's root view.
   */
  private @Nullable AccessibilityNodeInfoCompat lastItemHover;

  // Whether a hover of the current touch found an item to focus.
  private boolean itemHoveredThisTouch;

  /**
   * The item that the current touch's empty touch action focused, found by SandFly. Focusing it
   * again clears Chrome's record of the node hovered last, so Chrome then reports a hover for it,
   * which is passed over.
   */
  private @Nullable AccessibilityNodeInfoCompat emptyTouchFocused;

  /**
   * How late a hover must be to be set aside rather than handled. Normal exploring keeps up, so it
   * is unchanged.
   */
  private static final long LATE_HOVER_MS = 100;

  /**
   * The newest hover that came too late to handle, or null. While dragging fast, hovers can come
   * faster than focusing each node takes, since each one waits on the app, so they queue up and
   * Backtalk falls behind. A late hover's node would only be focused and then cut off by the
   * hovers after it, so late hovers are set aside, each replacing the last, and only the newest
   * is handled once the hovers waiting before it have been seen.
   */
  private @Nullable AccessibilityEvent pendingHover;

  private @Nullable EventId pendingHoverEventId;
  private final Handler mainHandler = new Handler(Looper.getMainLooper());
  private boolean pendingHoverPosted;
  private final Runnable handlePendingHoverLater =
      () -> {
        pendingHoverPosted = false;
        handlePendingHover();
      };

  private final List<TouchExplorationActionListener> listeners = new ArrayList<>();

  // Whether the current touch was ended when its finger lifted, before Android's touch-end event.
  private boolean touchEndedEarly;

  public TouchExplorationInterpreter(InputModeTracker inputModeTracker, Context context) {
    this.context = context;
    this.inputModeTracker = inputModeTracker;
    postDelayHandler = new PostDelayHandler(this);
  }

  public void addTouchExplorationActionListener(TouchExplorationActionListener listener) {
    if (listener == null) {
      throw new IllegalArgumentException("Listener must not be null.");
    }
    listeners.add(listener);
  }

  @Override
  public int getEventTypes() {
    return EVENT_MASK;
  }

  @Override
  public void onAccessibilityEvent(AccessibilityEvent event, EventId eventId) {
    final boolean result;
    switch (event.getEventType()) {
      case AccessibilityEvent.TYPE_TOUCH_INTERACTION_START ->
          result = handleTouchInteractionStartEvent(eventId);
      case AccessibilityEvent.TYPE_TOUCH_INTERACTION_END -> {
        if (touchEndedEarly) {
          // The touch already ended when its finger lifted; see onTouchEndedEarly.
          touchEndedEarly = false;
          result = false;
        } else if (FeatureSupport.hoverEventOutOfOrder()) {
          // REFERTO. In some case, framework sends a Hover_Enter event enter after
          // User_Interaction_end event. Defer the action for workaround.
          result = false;
          postDelayHandler.postDelayTouchEndAction(eventId);
        } else {
          result = handleTouchInteractionEndEvent(eventId);
        }
      }
      case AccessibilityEvent.TYPE_VIEW_HOVER_EXIT -> result = handleHoverExitEvent(event, eventId);
      default -> {
        long startMs = SystemClock.uptimeMillis();
        if (startMs - event.getEventTime() > LATE_HOVER_MS) {
          setHoverAside(event, eventId);
          result = false;
        } else {
          pendingHover = null;
          result = handleHoverEnterEvent(event, eventId);
          LateInputNotes.onHoverHandled(
              event.getEventTime(), startMs, SystemClock.uptimeMillis());
        }
      }
    }
    if (result) {
      setInputTouchMode();
    }
  }

  /** Sets a late hover aside, and makes sure the newest one is handled after those waiting. */
  @SuppressWarnings("deprecation") // AccessibilityEvent(AccessibilityEvent) needs Android 11.
  private void setHoverAside(AccessibilityEvent event, EventId eventId) {
    // The event is recycled after this call, so keep a copy.
    pendingHover = AccessibilityEvent.obtain(event);
    pendingHoverEventId = eventId;
    if (!pendingHoverPosted) {
      pendingHoverPosted = true;
      mainHandler.post(handlePendingHoverLater);
    }
  }

  /** Handles the hover set aside, if there is one. */
  private void handlePendingHover() {
    @Nullable AccessibilityEvent event = pendingHover;
    if (event == null) {
      return;
    }
    pendingHover = null;
    long startMs = SystemClock.uptimeMillis();
    boolean result = handleHoverEnterEvent(event, pendingHoverEventId);
    LateInputNotes.onHoverHandled(event.getEventTime(), startMs, SystemClock.uptimeMillis());
    if (result) {
      setInputTouchMode();
    }
  }

  /**
   * Ends the touch now, when its finger lifted, and passes over the touch-end event that follows.
   * Android sends that event after a delay, and a key on Gboard explored without touch exploration
   * is typed only when the touch ends. See {@link
   * io.github.aaron_gh.sandfly.screenreader.gesture.KeyboardExploration}.
   */
  public void onTouchEndedEarly(EventId eventId) {
    if (handleTouchInteractionEndEvent(eventId)) {
      setInputTouchMode();
    }
    touchEndedEarly = true;
  }

  /** @return {@code true} if any accessibility action is successfully performed. */
  private boolean handleTouchInteractionStartEvent(EventId eventId) {
    // Android sends a touch's end before the next touch starts, so a passed-over end can't be due.
    touchEndedEarly = false;
    pendingHover = null;
    itemHoveredThisTouch = false;
    emptyTouchFocused = null;
    postDelayHandler.executePendingTouchEndAction();
    setLastTouchedNode(/*touchedNode= */ null);
    postDelayHandler.cancelPendingEmptyTouchAction(/* dispatchPendingActionImmediately= */ false);
    LogUtils.v(
        TAG,
        "handleTouchInteractionStartEvent: TOUCH_INTERACTION_START,"
            + " touchedFocusableNode=null");
    return dispatchTouchExplorationAction(
        new TouchExplorationAction(
            TouchExplorationAction.TOUCH_INTERACTION_START, /* touchedFocusableNode= */ null),
        eventId);
  }

  /** @return {@code true} if any accessibility action is successfully performed. */
  private boolean handleTouchInteractionEndEvent(EventId eventId) {
    // The node under the finger as it lifted is handled before the touch ends.
    handlePendingHover();
    setLastTouchedNode(/*touchedNode= */ null);
    // Dispatch pending empty touch action immediately.
    postDelayHandler.cancelPendingEmptyTouchAction(/* dispatchPendingActionImmediately= */ true);
    LogUtils.v(
        TAG,
        "handleTouchInteractionEndEvent: TOUCH_INTERACTION_END," + " touchedFocusableNode=null");
    return dispatchTouchExplorationAction(
        new TouchExplorationAction(
            TouchExplorationAction.TOUCH_INTERACTION_END, /* touchedFocusableNode= */ null),
        eventId);
  }

  /** @return {@code true} if any accessibility action is successfully performed. */
  private boolean handleHoverEnterEvent(AccessibilityEvent event, EventId eventId) {
    final AccessibilityNodeInfoCompat touchedNode =
        AccessibilityNodeInfoUtils.toCompat(event.getSource());
    if (touchedNode == null) {
      // Invalid event.
      return false;
    }
    return handleTouchedNode(touchedNode, eventId);
  }

  /**
   * Handles {@code touchedNode}, found under the finger by SandFly itself, as the source of a hover
   * enter event. See {@link
   * io.github.aaron_gh.sandfly.screenreader.gesture.KeyboardExploration}.
   */
  public void onNodeTouched(AccessibilityNodeInfoCompat touchedNode, EventId eventId) {
    pendingHover = null;
    if (handleTouchedNode(touchedNode, eventId)) {
      setInputTouchMode();
    }
  }

  /**
   * Handles a touch that SandFly found on nothing itself, as on empty space between the items of a
   * web page in its browse buffer: as touch exploration's hover on nothing to focus.
   */
  public void onNothingTouched(EventId eventId) {
    pendingHover = null;
    setLastTouchedNode(/* touchedNode= */ null);
    postDelayHandler.cancelPendingEmptyTouchAction(/* dispatchPendingActionImmediately= */ false);
    dispatchTouchExplorationAction(
        new TouchExplorationAction(TouchExplorationAction.HOVER_ENTER, /* touchedFocusableNode= */ null),
        eventId);
  }

  /**
   * Forgets the node touched last, so that touching it again is reported, as when the finger moves
   * back to it from SandFly's strip at the bottom of the screen, which reports no nodes.
   */
  public void forgetTouchedNode() {
    setLastTouchedNode(/* touchedNode= */ null);
  }

  private boolean handleTouchedNode(AccessibilityNodeInfoCompat touchedNode, EventId eventId) {
    if (touchedNode.equals(lastTouchedNode)) {
      // If two consecutive Hover_Enter events have the same source node, we won't dispatch it
      // because it doesn't change anything.
      return false;
    }

    setLastTouchedNode(touchedNode);

    AccessibilityNodeInfoCompat focusableNode =
        AccessibilityNodeInfoUtils.findFocusFromHover(touchedNode);
    if (focusableNode != null && HoverlessWindows.touchesEmptyPartOf(focusableNode)) {
      // A touch on an empty part of a container as large as the window, which would read text from
      // elsewhere in it, such as a status, touches nothing.
      focusableNode = null;
    } else if (focusableNode != null) {
      // An app can report its hover for a silent view over the whole page, under the items it
      // draws; see HoverlessWindows.
      AccessibilityNodeInfoCompat item = HoverlessWindows.itemOverSilentCover(focusableNode);
      if (item != null) {
        focusableNode = item;
      }
    }
    final AccessibilityNodeInfoCompat touchedFocusableNode = focusableNode;
    if (touchedFocusableNode != null && touchedFocusableNode.equals(emptyTouchFocused)) {
      // Already focused and spoken for this touch; see emptyTouchFocused.
      emptyTouchFocused = null;
      lastItemHover = touchedNode;
      itemHoveredThisTouch = true;
      postDelayHandler.cancelPendingEmptyTouchAction(/* dispatchPendingActionImmediately= */ false);
      return false;
    }
    LogUtils.v(
        TAG,
        "handleHoverEnterEvent: touchedNode=%s, touchedFocusableNode=%s",
        touchedNode,
        touchedFocusableNode);

    if (touchedFocusableNode != null && HomeScreenPages.isPage(context, touchedFocusableNode)) {
      // Between the icons of the home screen, focus stays on the icon touched last.
      postDelayHandler.cancelPendingEmptyTouchAction(/* dispatchPendingActionImmediately= */ false);
      return false;
    }
    if (touchedFocusableNode != null && ScreenElements.isCoveredHost(touchedFocusableNode)) {
      // Between recognised screen elements over an app view that has nothing of its own to read,
      // focus stays on the element touched last.
      postDelayHandler.cancelPendingEmptyTouchAction(/* dispatchPendingActionImmediately= */ false);
      return false;
    }
    if (touchedFocusableNode == null && ScreenElements.replaces(touchedNode.getWindowId())) {
      // Between recognised screen elements that replace the app's nodes, focus stays on the
      // element touched last.
      postDelayHandler.cancelPendingEmptyTouchAction(/* dispatchPendingActionImmediately= */ false);
      return false;
    }
    if (touchedFocusableNode == null) {
      // REFERTO. If no focusable node is being touched, don't dispatch empty touch
      // event immediately. Instead, we post delay to dispatch it. If we receive hover enter event
      // from other node before timeout, we cancel this post-delayed action.
      // Chrome's hover of the web item under the finger comes up to 75 ms after its root view's.
      postDelayHandler.postDelayEmptyTouchAction(
          eventId,
          HoverlessWindows.isEmptyWindowCover(touchedNode)
              ? PostDelayHandler.WINDOW_COVER_TOUCH_DELAY_MS
              : PostDelayHandler.EMPTY_TOUCH_AREA_DELAY_MS);
      emptyTouchedNode = touchedNode;
    } else {
      postDelayHandler.cancelPendingEmptyTouchAction(/* dispatchPendingActionImmediately= */ false);
      lastItemHover = touchedNode;
      itemHoveredThisTouch = true;
      LogUtils.v(
          TAG, "handleHoverEnterEvent: HOVER_ENTER, touchedFocusableNode=%s", touchedFocusableNode);
      return dispatchTouchExplorationAction(
          new TouchExplorationAction(TouchExplorationAction.HOVER_ENTER, touchedFocusableNode),
          eventId);
    }
    return false;
  }

  /**
   * Handles a hover leaving the empty container whose empty touch action is pending. When that
   * container covers its app window, a view inside it took the hover, and the app reports a hover
   * for the item under the finger after it. Chrome doesn't when the item is the node it reported
   * last: when the hover leaves the root view again during a touch on an item, the finger is still
   * on that item.
   *
   * @return {@code true} if any accessibility action is successfully performed.
   */
  private boolean handleHoverExitEvent(AccessibilityEvent event, EventId eventId) {
    @Nullable AccessibilityNodeInfoCompat empty = emptyTouchedNode;
    @Nullable AccessibilityNodeInfoCompat item = lastItemHover;
    if (empty == null
        || item == null
        || !postDelayHandler.hasPendingEmptyTouchAction()
        || item.getWindowId() != empty.getWindowId()
        || !empty.equals(AccessibilityNodeInfoUtils.toCompat(event.getSource()))
        || !HoverlessWindows.isEmptyWindowCover(empty)) {
      return false;
    }
    if (itemHoveredThisTouch) {
      // The finger rests on the item the touch is on; nothing changed.
      LogUtils.d(TAG, "Hover left the window's root view again: the finger is on the item");
      postDelayHandler.cancelPendingEmptyTouchAction(/* dispatchPendingActionImmediately= */ false);
      setLastTouchedNode(item);
    }
    // At the start of a touch, the app's hover of the item under the finger can still come: Chrome
    // finds it 15 to 75 ms after its root view's hover. The empty touch action waits for it.
    return false;
  }

  /** The item under the finger, or within the Single-tap distance of it, for an empty hover. */
  private @Nullable AccessibilityNodeInfoCompat itemUnderFinger(
      AccessibilityNodeInfoCompat touched) {
    DisplayMetrics metrics = context.getResources().getDisplayMetrics();
    return HoverlessWindows.itemUnderFinger(
        touched,
        singleTapDistancePx(metrics),
        metrics.widthPixels,
        metrics.heightPixels,
        lastItemHover);
  }

  /**
   * The Single-tap distance in pixels: a touch that finds nothing this close to the item touched
   * last is taken for one on it.
   */
  private float singleTapDistancePx(DisplayMetrics metrics) {
    int tenthsOfCm =
        SharedPreferencesUtils.getIntFromStringPref(
            SharedPreferencesUtils.getSharedPreferences(context),
            context.getResources(),
            R.string.pref_single_tap_distance_key,
            R.string.pref_single_tap_distance_default);
    return metrics.ydpi / GestureUtils.CM_PER_INCH * tenthsOfCm / 10f;
  }

  /**
   * Dispatches the hover that found nothing to focus, once no other hover followed it. If the app
   * reported it for an empty container as large as its window, the item under the finger is
   * focused instead; see {@link HoverlessWindows}.
   */
  private void dispatchEmptyTouchAction(@Nullable EventId eventId) {
    @Nullable AccessibilityNodeInfoCompat touched = emptyTouchedNode;
    emptyTouchedNode = null;
    @Nullable AccessibilityNodeInfoCompat item =
        touched == null ? null : itemUnderFinger(touched);
    LogUtils.v(TAG, "dispatchEmptyTouchAction: HOVER_ENTER, touchedFocusableNode=%s", item);
    emptyTouchFocused = item;
    if (dispatchTouchExplorationAction(
            new TouchExplorationAction(TouchExplorationAction.HOVER_ENTER, item), eventId)
        && item != null) {
      setInputTouchMode();
    }
  }

  /** @return {@code true} if any accessibility action is successfully performed. */
  private boolean dispatchTouchExplorationAction(TouchExplorationAction action, EventId eventId) {
    boolean result = false;
      for (TouchExplorationActionListener listener : listeners) {
        result |= listener.onTouchExplorationAction(action, eventId);
      }
    return result;
  }

  private void setInputTouchMode() {
    inputModeTracker.setInputMode(INPUT_MODE_TOUCH);
  }

  /** Saves the last touched node. */
  private void setLastTouchedNode(@Nullable AccessibilityNodeInfoCompat touchedNode) {
    lastTouchedNode = touchedNode;
  }

  /**
   * A {@link WeakReferenceHandler} to post delay dispatching empty touch action.
   *
   * <p>An empty touch action is defined as hovering enter non accessibility focusable node.
   */
  private static final class PostDelayHandler
      extends WeakReferenceHandler<TouchExplorationInterpreter> {
    // Long enough for the hover event of a focusable item under the finger, which came 3 to 10 ms
    // after its containers' on a fast phone, with room for slower phones, and short enough that
    // empty space answers almost as fast as an item.
    private static final int EMPTY_TOUCH_AREA_DELAY_MS = 40;
    // For a hover of a window's empty root view, after which Chrome reports the web item under the
    // finger up to 75 ms later.
    private static final int WINDOW_COVER_TOUCH_DELAY_MS = 100;
    private static final int TOUCH_END_DELAY_MS = 70;

    private static final int MSG_EMPTY_TOUCH_ACTION = 0;
    private static final int MSG_TOUCH_END_ACTION = 1;
    /**
     * A temp variable to save {@link EventId} of pending {@link
     * TouchExplorationAction#TOUCH_INTERACTION_END}
     */
    @Nullable private EventId touchEndEventId = null;

    PostDelayHandler(TouchExplorationInterpreter parent) {
      super(parent);
    }

    @Override
    protected void handleMessage(Message msg, TouchExplorationInterpreter parent) {
      if (msg.what == MSG_EMPTY_TOUCH_ACTION) {
        LogUtils.v(TAG, "handleMessage: MSG_EMPTY_TOUCH_ACTION");
        parent.dispatchEmptyTouchAction((EventId) msg.obj);
      } else if (msg.what == MSG_TOUCH_END_ACTION) {
        handleTouchEndAction();
      }
    }

    void postDelayEmptyTouchAction(EventId eventId, int delayMs) {
      sendMessageDelayed(obtainMessage(MSG_EMPTY_TOUCH_ACTION, eventId), delayMs);
    }

    boolean hasPendingEmptyTouchAction() {
      return hasMessages(MSG_EMPTY_TOUCH_ACTION);
    }

    void cancelPendingEmptyTouchAction(boolean dispatchPendingActionImmediately) {
      boolean shouldDispatchEmptyTouchAction =
          dispatchPendingActionImmediately && hasMessages(MSG_EMPTY_TOUCH_ACTION);
      removeMessages(MSG_EMPTY_TOUCH_ACTION);
      TouchExplorationInterpreter parent = getParent();
      if (parent == null) {
        return;
      }
      if (shouldDispatchEmptyTouchAction) {
        LogUtils.v(TAG, "cancelPendingEmptyTouchAction: shouldDispatchEmptyTouchAction");
        parent.dispatchEmptyTouchAction(/* eventId= */ null);
      } else {
        parent.emptyTouchedNode = null;
      }
    }

    void postDelayTouchEndAction(EventId eventId) {
      touchEndEventId = eventId;
      sendMessageDelayed(obtainMessage(MSG_TOUCH_END_ACTION), TOUCH_END_DELAY_MS);
    }

    void executePendingTouchEndAction() {
      if (hasMessages(MSG_TOUCH_END_ACTION)) {
        removeMessages(MSG_TOUCH_END_ACTION);
        handleTouchEndAction();
      }
    }

    private void handleTouchEndAction() {
      TouchExplorationInterpreter parent = getParent();
      if (parent == null || touchEndEventId == null) {
        return;
      }

      boolean handled = parent.handleTouchInteractionEndEvent((touchEndEventId));
      if (handled) {
        parent.setInputTouchMode();
      }
      touchEndEventId = null;
    }
  }
}
