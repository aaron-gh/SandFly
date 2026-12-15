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

package io.github.aaron_gh.sandfly.screenreader.focusmanagement.record;

import android.content.Context;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityEvent;
import androidx.annotation.VisibleForTesting;
import androidx.collection.LruCache;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.interpreter.ScreenState;
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.FocusFinder;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.PackageManagerUtils;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.auto.value.AutoValue;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * A data structure to cache and query history of accessibility focus action.
 *
 * <p>Accessibility service performs {@link AccessibilityNodeInfoCompat#ACTION_ACCESSIBILITY_FOCUS}
 * on nodes via framework, and receives the result {@link
 * AccessibilityEvent#TYPE_VIEW_ACCESSIBILITY_FOCUSED} event from framework. These two processes are
 * asynchronous. Sometimes we need the information of source action when generating feedback for the
 * result event. This class is used to fill in the gap between actions and events.
 *
 * <p><strong>Usage:</strong>The service should call {@link
 * #onAccessibilityFocusAction(AccessibilityNodeInfoCompat, FocusActionInfo, long, ScreenState)}
 * every time when successfully performing focus action, and query action information with {@link
 * #matchFocusActionRecordFromEvent(AccessibilityEvent)}, {@link
 * #getLastFocusActionRecordInWindow(int, CharSequence)} and {@link
 * #getLastEditableFocusActionRecord()}.
 */
public final class AccessibilityFocusActionHistory {
  private static final String TAG = "AccessibilityFocusActionHistory";

  //////////////////////////////////////////////////////////////////////////////////////////
  // Restricted read-only interface, for use in actor-state pass-back to interpreters

  /** Read-only limited interface. */
  public class Reader {

    public boolean isEventFromFocusManagement(AccessibilityEvent event) {
      return matchFocusActionRecordFromEvent(event) != null;
    }

    public @Nullable FocusActionInfo getFocusActionInfoFromEvent(AccessibilityEvent event) {
      FocusActionRecord record = matchFocusActionRecordFromEvent(event);
      return (record == null) ? null : record.getExtraInfo();
    }

    public FocusActionRecord matchFocusActionRecordFromEvent(AccessibilityEvent event) {
      return AccessibilityFocusActionHistory.this.matchFocusActionRecordFromEvent(event);
    }

    public @Nullable FocusActionRecord getLastFocusActionRecordInWindow(
        WindowIdentifier windowIdentifier) {
      return AccessibilityFocusActionHistory.this.getLastFocusActionRecordInWindow(
          windowIdentifier);
    }

    public @Nullable FocusActionRecord getLastEditableFocusActionRecord() {
      return AccessibilityFocusActionHistory.this.getLastEditableFocusActionRecord();
    }

    /**
     * Returns {@link FocusActionRecord#getFocusableNodeFromFocusRecord}, or null without a search
     * if the record's node was not found in the window of {@code root} since {@link
     * AccessibilityFocusActionHistory#startRefocus}. The search has a time limit only between
     * {@link AccessibilityFocusActionHistory#startRefocus} and {@link
     * AccessibilityFocusActionHistory#endRefocus}.
     */
    public @Nullable AccessibilityNodeInfoCompat getFocusableNodeFromFocusRecord(
        @Nullable AccessibilityNodeInfoCompat root,
        @NonNull FocusFinder focusFinder,
        @NonNull FocusActionRecord record) {
      return AccessibilityFocusActionHistory.this.getFocusableNodeFromFocusRecord(
          root, focusFinder, record);
    }

    public boolean hasFocusedOther(AccessibilityNodeInfoCompat node, long time) {
      return AccessibilityFocusActionHistory.this.hasFocusedOther(node, time);
    }

    /** The page sent this focus before a later move in the same window had even started. */
    public boolean hasNewerPendingWebNavigation(int windowId, long eventTime) {
      return pendingWebPivot != null
          && windowId >= 0
          && pendingWebPivot.getWindowId() == windowId
          && eventTime > 0
          && eventTime < pendingWebFocusActionTime;
    }

    public @Nullable FocusActionRecord getLastFocusActionRecord() {
      return AccessibilityFocusActionHistory.this.getLastFocusActionRecord();
    }

    public @Nullable NodePathDescription getLastFocusAncestorIdentityPath() {
      return AccessibilityFocusActionHistory.this.getLastFocusAncestorIdentityPath();
    }

    public boolean lastAccessibilityFocusedNodeEquals(AccessibilityNodeInfoCompat targetNode) {
      return AccessibilityFocusActionHistory.this.lastAccessibilityFocusedNodeEquals(targetNode);
    }

    public boolean focusOnSandFlyUiBeforeWindowTransition() {
      return AccessibilityFocusActionHistory.this.focusOnSandFlyUiBeforeWindowTransition();
    }

    public boolean isBackPendingAtFocus(
        long now, int windowId, @NonNull AccessibilityNodeInfoCompat focus) {
      return AccessibilityFocusActionHistory.this.isBackPendingAtFocus(now, windowId, focus);
    }

    public boolean isBackPendingInWindow(long now, int windowId) {
      return AccessibilityFocusActionHistory.this.isBackPendingInWindow(now, windowId);
    }
  }

  /** Restricted-access interface for reading focus state. */
  public final Reader reader = new Reader();

  //////////////////////////////////////////////////////////////////////////////////////////
  // Constants

  /** Maximum size of {@link #windowIdentifierToFocusActionRecordMap} */
  @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
  static final int MAXIMUM_WINDOW_MAP_SIZE = 10;

  /** Most list items kept by {@link #onItemActivated}. */
  @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
  static final int MAXIMUM_ACTIVATED_ITEMS = 16;

  /** How long after Back focus may return to the list item activated before. */
  @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
  static final long RESTORE_AFTER_BACK_MS = 2000;

  /** A second Back within this long of the first is the same Back, as a key and its action. */
  @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
  static final long SAME_BACK_MS = 300;

  /** Maximum size of {@link #focusActionRecordList} */
  @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
  static final int MAXIMUM_RECORD_QUEUE_SIZE = 5;

  /**
   * Maximum difference between action time and event time within which we think the event might
   * result from the action.
   */
  @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
  static final int TIMEOUT_TOLERANCE_MS = 300;

  /**
   * Maximum difference between action time and event time within which we think the event might
   * result from the action.
   *
   * <p>It needs more time for webview to focus on the new element.
   */
  static final int WEB_TIMEOUT_TOLERANCE_MS = 500;

  /** A boundary move can be acknowledged late by a busy web provider. */
  public static final long WEB_BOUNDARY_FOCUS_TIMEOUT_MS = 2000L;

  /**
   * Maximum difference between action time and event time on TV, within which we think the event
   * might result from the action.
   *
   * <p>On TV, specially Sony TV, the customized ATV contains rich animiation on FOCUS action. Thus
   * it needs more tolerance than others platform.
   */
  @VisibleForTesting(otherwise = VisibleForTesting.PRIVATE)
  static final int TV_TIMEOUT_TOLERANCE_MS = 400;

  //////////////////////////////////////////////////////////////////////////////////////////
  // Member variables

  /**
   * A queue of {@link FocusActionRecord} with maximum size of {@link #MAXIMUM_RECORD_QUEUE_SIZE}.
   * The earliest record will be dropped when the queue grows up to its maximum size.
   */
  private final Deque<FocusActionRecord> focusActionRecordList;

  /**
   * Keeps the last focus action record in each window. Map from window ID and title pair to {@link
   * FocusActionRecord} in each window with maximum size of {@link #MAXIMUM_WINDOW_MAP_SIZE}. The
   * eldest-accessed record will be removed when the map grows up to its maximum size.
   */
  private final LruCache<WindowIdentifier, FocusActionRecord>
      windowIdentifierToFocusActionRecordMap;

  /** The last {@link FocusActionRecord} on an editable node. */
  private @Nullable FocusActionRecord lastEditableFocusActionRecord;

  private @Nullable AccessibilityNodeInfoCompat cachedNodeToRestoreFocus;

  private @Nullable FocusActionInfo pendingWebFocusActionInfo = null;
  private @Nullable ScreenState pendingScreenState = null;

  private boolean focusOnSandFlyUiBeforeWindowTransition = false;
  private long pendingWebFocusActionTime = -1;
  /** For event-driven default navigation, its old pivot and pre-action timestamp. */
  private @Nullable AccessibilityNodeInfoCompat pendingWebPivot = null;

  /** The number of {@link #startRefocus} calls not yet ended by {@link #endRefocus}. */
  private int refocusDepth = 0;

  /**
   * During a refocus, the record whose node was last not found, and the window it was sought in.
   */
  private @Nullable FocusActionRecord recordNotFound;

  private int windowIdNotFound;

  /** List items activated, oldest first, at most {@link #MAXIMUM_ACTIVATED_ITEMS}. */
  private final ArrayDeque<ActivatedItem> activatedItems = new ArrayDeque<>();

  /** {@link SystemClock#uptimeMillis()} of the last Back, or -1 when no Back is pending. */
  private long backTime = -1;

  /** The window focus was in at the last Back. */
  private int backWindowId = -1;

  /** Whether the app has run the pending Back, such as SandFly's settings showing a screen. */
  private boolean backRunByApp;

  /** Focus at the last Back, and its item label then. */
  private @Nullable AccessibilityNodeInfoCompat focusAtBack;

  private @Nullable String focusLabelAtBack;

  //////////////////////////////////////////////////////////////////////////////////////////
  // Construction

  public AccessibilityFocusActionHistory(Context context) {
    focusActionRecordList = new ArrayDeque<>();
    windowIdentifierToFocusActionRecordMap = new LruCache<>(MAXIMUM_WINDOW_MAP_SIZE);
  }

  //////////////////////////////////////////////////////////////////////////////////////////
  // Methods

  /**
   * Registers the action information. Called immediately after an accessibility focus action is
   * performed.
   *
   * @param node Node being accessibility focused.
   * @param extraData Extra information of the action.
   * @param actionTime {@link SystemClock#uptimeMillis()} right before performing focus action.
   * @param currentScreenState Current {@link ScreenState}.
   */
  public void onAccessibilityFocusAction(
      @NonNull AccessibilityNodeInfoCompat node,
      @NonNull FocusActionInfo extraData,
      long actionTime,
      @Nullable ScreenState currentScreenState) {
    FocusActionRecord lastFocus = getLastFocusActionRecord();
    // FocusActionRecord handles making a copy of 'node'. We don't nee to call obtain() here.
    FocusActionRecord record = new FocusActionRecord(node, extraData, actionTime);

    if (lastFocus != null) {
      AccessibilityNodeInfoCompat lastFocusedNode = lastFocus.getFocusedNode();
      focusOnSandFlyUiBeforeWindowTransition =
          node.getWindowId() != lastFocusedNode.getWindowId()
              && PackageManagerUtils.isSandFlyPackage(lastFocusedNode.getPackageName());
    }

    // Add to the record queue.
    focusActionRecordList.offer(record);
    if (focusActionRecordList.size() > MAXIMUM_RECORD_QUEUE_SIZE) {
      // Poll the eldest order if the queue grows up its maximum size.
      FocusActionRecord evicted = focusActionRecordList.pollFirst();
      // A finished capture needs no cancelling, nor the search for the records sharing it.
      if (evicted != null && evicted.isPathCapturePending() && !isPathCaptureKept(evicted)) {
        evicted.cancelPathCapture();
      }
    }

    final int windowId = node.getWindowId();
    WindowIdentifier windowIdentifier = WindowIdentifier.create(windowId, currentScreenState);
    // Add to the window record map.
    windowIdentifierToFocusActionRecordMap.put(windowIdentifier, FocusActionRecord.copy(record));

    // Update the last editable node focus action.
    if (node.isEditable() || (Role.getRole(node) == Role.ROLE_EDIT_TEXT)) {
      lastEditableFocusActionRecord = FocusActionRecord.copy(record);
    }
  }

  /** Whether a record outside the action queue shares the path capture of {@code record}. */
  private boolean isPathCaptureKept(FocusActionRecord record) {
    if (record.sharesPathCapture(lastEditableFocusActionRecord)
        || record.sharesPathCapture(recordNotFound)) {
      return true;
    }
    for (FocusActionRecord kept : windowIdentifierToFocusActionRecordMap.snapshot().values()) {
      if (record.sharesPathCapture(kept)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Registers the action information on WebView element when the new focus is known.
   *
   * @param extraData Extra information of the action.
   * @param actionTime {@link SystemClock#uptimeMillis()} right before performing focus action.
   */
  public void onPendingAccessibilityFocusActionOnWebElement(
      FocusActionInfo extraData, long actionTime, ScreenState currentScreenState) {
    pendingWebFocusActionInfo = extraData;
    pendingScreenState = currentScreenState;
    pendingWebFocusActionTime = actionTime;
    pendingWebPivot = null;
  }

  public void onPendingWebNavigationAction(
      @NonNull FocusActionInfo info, long actionTime, @Nullable ScreenState state,
      @NonNull AccessibilityNodeInfoCompat pivot) {
    onPendingAccessibilityFocusActionOnWebElement(info, actionTime, state);
    pendingWebPivot = AccessibilityNodeInfoCompat.obtain(pivot);
  }

  /** A newer command may run before the earlier focus event. Its fresh pivot completes it. */
  public void completePendingWebFocusFromPivot(@NonNull AccessibilityNodeInfoCompat pivot) {
    if (pendingWebPivot != null) {
      tryMatchingPendingFocusAction(pivot, SystemClock.uptimeMillis(), /* eventAction= */ 0);
    }
  }

  public @Nullable FocusActionRecord getLastFocusActionRecordInWindow(
      WindowIdentifier windowIdentifier) {
    return windowIdentifierToFocusActionRecordMap.get(windowIdentifier);
  }

  /**
   * Starts a refocus after the screen changed. Until {@link #endRefocus}, the search for a record's
   * node has a time limit, and a record whose node is not found in a window is not sought in that
   * window again: restoring focus and its failover both seek the last record's node, and each
   * search asks the app for many nodes. A search stopped at its time limit is not counted as not
   * found.
   */
  public void startRefocus() {
    refocusDepth++;
  }

  /** Ends a refocus started by {@link #startRefocus}. */
  public void endRefocus() {
    if (refocusDepth > 0) {
      refocusDepth--;
    }
    if (refocusDepth == 0) {
      recordNotFound = null;
    }
  }

  private @Nullable AccessibilityNodeInfoCompat getFocusableNodeFromFocusRecord(
      @Nullable AccessibilityNodeInfoCompat root,
      @NonNull FocusFinder focusFinder,
      @NonNull FocusActionRecord record) {
    boolean refocusing = (refocusDepth > 0) && (root != null);
    if (refocusing
        && (root.getWindowId() == windowIdNotFound)
        && record.equals(recordNotFound)) {
      LogUtils.d(TAG, "Focus record not sought again in window %d", windowIdNotFound);
      return null;
    }
    AtomicBoolean stopped = new AtomicBoolean(false);
    @Nullable AccessibilityNodeInfoCompat node =
        FocusActionRecord.getFocusableNodeFromFocusRecord(
            root, focusFinder, record, /* timeLimited= */ refocusing, stopped);
    if (refocusing && (node == null) && !stopped.get()) {
      recordNotFound = record;
      windowIdNotFound = root.getWindowId();
    }
    return node;
  }

  public boolean focusOnSandFlyUiBeforeWindowTransition() {
    return focusOnSandFlyUiBeforeWindowTransition;
  }

  public @Nullable FocusActionRecord getLastFocusActionRecordInWindow(int windowId) {
    Map<WindowIdentifier, FocusActionRecord> orderedMap =
        windowIdentifierToFocusActionRecordMap.snapshot();
    List<WindowIdentifier> list = new ArrayList<>(orderedMap.keySet());
    // Traverse in reversed order, from MRU to LRU.
    for (int i = list.size() - 1; i >= 0; i--) {
      WindowIdentifier windowIdentifier = list.get(i);
      if (windowIdentifier.windowId() == windowId) {
        return orderedMap.get(windowIdentifier);
      }
    }
    return null;
  }

  /** Returns whether SandFly focused another node than {@code node} after {@code time}. */
  public boolean hasFocusedOther(AccessibilityNodeInfoCompat node, long time) {
    for (FocusActionRecord record : focusActionRecordList) {
      if (record.getActionTime() > time && !record.focusedNodeEquals(node)) {
        return true;
      }
    }
    return false;
  }

  /** Returns the last focus action. */
  public @Nullable FocusActionRecord getLastFocusActionRecord() {
    return focusActionRecordList.peekLast();
  }

  /**
   * Returns the last focused node and its ancestors. See {@link
   * FocusActionRecord#getAncestorIdentityPath}.
   */
  @Nullable NodePathDescription getLastFocusAncestorIdentityPath() {
    @Nullable FocusActionRecord record = getLastFocusActionRecord();
    return (record == null) ? null : record.getAncestorIdentityPath();
  }

  /** Returns the last focus action on editable node. */
  public @Nullable FocusActionRecord getLastEditableFocusActionRecord() {
    return lastEditableFocusActionRecord;
  }

  /** Returns {@code true} if last accessibility focus is the same as targetNode. */
  public boolean lastAccessibilityFocusedNodeEquals(AccessibilityNodeInfoCompat targetNode) {
    @Nullable FocusActionRecord record = getLastFocusActionRecord();
    return (record != null) && record.focusedNodeEquals(targetNode);
  }

  /**
   * Matches {@link AccessibilityEvent#TYPE_VIEW_ACCESSIBILITY_FOCUSED} event to the source action.
   *
   * @param event The {@link AccessibilityEvent} queried.
   * @return The matched FocusActionRecord or null.
   */
  public @Nullable FocusActionRecord matchFocusActionRecordFromEvent(AccessibilityEvent event) {
    if (!AccessibilityEventUtils.eventMatchesAnyType(
        event, AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED)) {
      return null;
    }
    AccessibilityNodeInfoCompat eventNode = AccessibilityNodeInfoUtils.toCompat(event.getSource());
    if (eventNode == null) {
      return null;
    }
    // We don't use the AccessibilityEvent.getEventTime() here because the potential race condition
    // that the event could be earlier than the actionTime of
    // onPendingAccessibilityFocusActionOnWebElement.
    long eventTime = SystemClock.uptimeMillis();

    tryMatchingPendingFocusAction(
        eventNode, pendingWebPivot == null ? eventTime : event.getEventTime(), event.getAction());

    FocusActionRecord result = null;
    // Iterate from the newest(last) record to the eldest(first) record.
    Iterator<FocusActionRecord> iterator = focusActionRecordList.descendingIterator();
    int timeoutToleranceMs = getTimeoutToleranceMs(eventNode);
    while (iterator.hasNext()) {
      FocusActionRecord record = iterator.next();
      boolean boundary = continuesOutsideWeb(record.getExtraInfo());
      long timeDiff = (boundary ? event.getEventTime() : eventTime) - record.getActionTime();
      AccessibilityNodeInfoCompat recordNode = record.getFocusedNode();

      boolean timeMatches =
          timeDiff >= 0 && timeDiff < (boundary ? WEB_BOUNDARY_FOCUS_TIMEOUT_MS : timeoutToleranceMs);
      boolean nodeMatches = eventNode.equals(recordNode);
      if (nodeMatches) {
        if (timeMatches) {
          result = FocusActionRecord.copy(record);
          break;
        } else {
          LogUtils.w(TAG, "node matches but timeDiff=%d not matches", timeDiff);
        }
      }
    }
    return result;
  }

  private void tryMatchingPendingFocusAction(
      @NonNull AccessibilityNodeInfoCompat focusedNode, long focusEventTime, int eventAction) {
    boolean boundary = continuesOutsideWeb(pendingWebFocusActionInfo);
    long elapsed = focusEventTime - pendingWebFocusActionTime;
    if (boundary && !isWebBoundaryFocusEvent(eventAction, elapsed)) {
      return;
    }
    if ((pendingWebFocusActionInfo != null)
        && (focusEventTime - pendingWebFocusActionTime >= 0)
        && (pendingWebPivot != null || focusEventTime > pendingWebFocusActionTime)
        && (pendingWebPivot == null
            || (pendingWebPivot.getWindowId() == focusedNode.getWindowId()
                && !pendingWebPivot.equals(focusedNode)))
        && WebInterfaceUtils.supportsWebActions(focusedNode)
        && (elapsed < (boundary ? WEB_BOUNDARY_FOCUS_TIMEOUT_MS : getTimeoutToleranceMs(focusedNode)))) {
      onAccessibilityFocusAction(
          focusedNode, pendingWebFocusActionInfo, pendingWebFocusActionTime, pendingScreenState);
      clearPendingFocusAction();
    }
  }

  /**
   * A list item that was activated, such as a folder in a file manager, described well enough to
   * find it again when Back shows the list again, also as another node.
   */
  public static final class ActivatedItem {
    public final int windowId;
    public final @NonNull String className;
    public final @Nullable String viewId;
    /** The text of the item and its descendants. */
    public final @NonNull String label;
    /** Vertical center of the item on the screen, to choose among items with the same label. */
    public final int centerY;

    public ActivatedItem(
        int windowId,
        @NonNull String className,
        @Nullable String viewId,
        @NonNull String label,
        int centerY) {
      this.windowId = windowId;
      this.className = className;
      this.viewId = viewId;
      this.label = label;
      this.centerY = centerY;
    }

    boolean sameItem(ActivatedItem other) {
      return windowId == other.windowId
          && className.equals(other.className)
          && Objects.equals(viewId, other.viewId)
          && label.equals(other.label);
    }
  }

  /** Keeps {@code item}, activated, to focus it again after Back. */
  public void onItemActivated(@NonNull ActivatedItem item) {
    ActivatedItem newest = activatedItems.peekLast();
    if (newest != null && newest.sameItem(item)) {
      activatedItems.pollLast();
    }
    activatedItems.addLast(item);
    while (activatedItems.size() > MAXIMUM_ACTIVATED_ITEMS) {
      activatedItems.pollFirst();
    }
  }

  /**
   * Notes a Back, before it runs.
   *
   * @param time {@link SystemClock#uptimeMillis()} of the Back
   * @param windowId the window focus is in, or the active window
   * @param focus accessibility focus, or null
   * @param focusLabel the item label of {@code focus}
   * @param windowIds the windows on the screen, for the log, or null. Activated items in other
   *     windows are kept: the window of a screen that another app screen covers, such as a
   *     Settings page under the page it opened, is not on the screen at the Back that shows it
   *     again.
   */
  public void onBack(
      long time,
      int windowId,
      @Nullable AccessibilityNodeInfoCompat focus,
      @Nullable String focusLabel,
      @Nullable Collection<Integer> windowIds) {
    if (backTime >= 0 && time - backTime >= 0 && time - backTime < SAME_BACK_MS) {
      return;
    }
    endBack();
    String note =
        String.format(
            Locale.ROOT,
            "Back in window %d, windows %s, activated items kept: %d",
            windowId,
            windowIds,
            activatedItems.size());
    LogUtils.d(TAG, "%s", note);
    ReportNotes.focusAfterBack.add(note);
    if (activatedItems.isEmpty()) {
      return;
    }
    backTime = time;
    backWindowId = windowId;
    backRunByApp = false;
    focusAtBack = (focus == null) ? null : AccessibilityNodeInfoCompat.obtain(focus);
    focusLabelAtBack = focusLabel;
  }

  /**
   * Ends the pending Back without focus returning to an activated item. The newest item in its
   * window is dropped: Back left the list it was in.
   */
  public void endBack() {
    if (backTime < 0) {
      return;
    }
    Iterator<ActivatedItem> newestFirst = activatedItems.descendingIterator();
    while (newestFirst.hasNext()) {
      if (newestFirst.next().windowId == backWindowId) {
        newestFirst.remove();
        break;
      }
    }
    clearBack();
  }

  /**
   * Ends the pending Back without dropping an activated item, as when a Back gesture is given up
   * and the list it was to leave stays.
   */
  public void cancelBack() {
    if (backTime < 0) {
      return;
    }
    ReportNotes.focusAfterBack.add("Back cancelled");
    clearBack();
  }

  /**
   * Notes that the app runs a Back. Returns true when it runs the pending Back, one that SandFly ran
   * or saw as a key, which the app runs once: otherwise the app's Back is a new one, to be noted
   * with {@link #onBack} and {@link #onBackRunByApp()}.
   */
  public boolean takePendingBackForApp(long now) {
    if (backRunByApp || !isBackPending(now)) {
      return false;
    }
    backRunByApp = true;
    return true;
  }

  /** Notes that the app runs the Back just noted with {@link #onBack}. */
  public void onBackRunByApp() {
    backRunByApp = true;
  }

  private void clearBack() {
    backRunByApp = false;
    backTime = -1;
    focusAtBack = null;
    focusLabelAtBack = null;
  }

  /** Returns whether a Back within {@link #RESTORE_AFTER_BACK_MS} waits for its list. */
  public boolean isBackPending(long now) {
    if (backTime < 0) {
      return false;
    }
    if (now - backTime > RESTORE_AFTER_BACK_MS) {
      ReportNotes.focusAfterBack.add(
          "After Back: activated item not found within " + RESTORE_AFTER_BACK_MS + " ms");
      endBack();
      return false;
    }
    return true;
  }

  /**
   * Returns whether a Back in {@code windowId} within {@link #RESTORE_AFTER_BACK_MS} waits for its
   * list while accessibility focus is still on {@code focus}, the node focused at the Back. Unlike
   * {@link #isBackPending}, it doesn't end an expired Back, so that {@link Reader} only reads.
   */
  public boolean isBackPendingAtFocus(
      long now, int windowId, @NonNull AccessibilityNodeInfoCompat focus) {
    return isBackPendingInWindow(now, windowId) && focus.equals(focusAtBack);
  }

  /**
   * Returns whether a Back in {@code windowId} within {@link #RESTORE_AFTER_BACK_MS} waits for its
   * list. Like {@link #isBackPendingAtFocus}, it only reads.
   */
  public boolean isBackPendingInWindow(long now, int windowId) {
    return backTime >= 0 && now - backTime <= RESTORE_AFTER_BACK_MS && backWindowId == windowId;
  }

  /**
   * Notes that the pending Back closed its window and showed {@code windowId} again, whose
   * activated items are sought from now on, and whose newest item is dropped if none is found.
   */
  public void onBackWindowClosed(int windowId) {
    if (backTime >= 0) {
      backWindowId = windowId;
    }
  }

  public long getBackTime() {
    return backTime;
  }

  public int getBackWindowId() {
    return backWindowId;
  }

  public @Nullable AccessibilityNodeInfoCompat getFocusAtBack() {
    return focusAtBack;
  }

  public @Nullable String getFocusLabelAtBack() {
    return focusLabelAtBack;
  }

  /** Returns the activated items in the window of the pending Back, newest first. */
  public List<ActivatedItem> getActivatedItemsAfterBack(long now) {
    return getActivatedItemsAfterBack(now, backWindowId);
  }

  /**
   * Returns the activated items in {@code windowId} while a Back is pending, newest first, such as
   * the window shown again after the Back closed the window it was in.
   */
  public List<ActivatedItem> getActivatedItemsAfterBack(long now, int windowId) {
    List<ActivatedItem> items = new ArrayList<>();
    if (!isBackPending(now)) {
      return items;
    }
    Iterator<ActivatedItem> newestFirst = activatedItems.descendingIterator();
    while (newestFirst.hasNext()) {
      ActivatedItem item = newestFirst.next();
      if (item.windowId == windowId) {
        items.add(item);
      }
    }
    return items;
  }

  /**
   * Ends the pending Back with focus on {@code item}. The item and the newer items in its window,
   * from lists below it, are dropped.
   */
  public void onActivatedItemRestored(@NonNull ActivatedItem item) {
    Iterator<ActivatedItem> newestFirst = activatedItems.descendingIterator();
    while (newestFirst.hasNext()) {
      ActivatedItem newer = newestFirst.next();
      if (newer.windowId != item.windowId) {
        continue;
      }
      newestFirst.remove();
      if (newer == item) {
        break;
      }
    }
    clearBack();
  }

  @VisibleForTesting
  int getActivatedItemCount() {
    return activatedItems.size();
  }

  /**
   * Caches current focused node especially for context menu and dialogs, which is used to restore
   * focus when context menu or dialog closes.
   */
  public void cacheNodeToRestoreFocus(AccessibilityNodeInfoCompat focus) {
    cachedNodeToRestoreFocus = focus;
  }

  /** Returns the cached node for context menu/dialog closes and clears it. */
  public @Nullable AccessibilityNodeInfoCompat popCachedNodeToRestoreFocus() {
    AccessibilityNodeInfoCompat nodeToReturn = cachedNodeToRestoreFocus;
    cachedNodeToRestoreFocus = null;
    return nodeToReturn;
  }

  /** Clears all the action records. */
  public void clear() {
    // Clear the record list.
    focusActionRecordList.clear();

    // Clear the LruCache.
    windowIdentifierToFocusActionRecordMap.evictAll();

    // Clear editable node focus record.
    lastEditableFocusActionRecord = null;
    cachedNodeToRestoreFocus = null;
    recordNotFound = null;

    activatedItems.clear();
    backTime = -1;
    backRunByApp = false;
    focusAtBack = null;
    focusLabelAtBack = null;

    clearPendingFocusAction();
  }

  /** Drops a boundary move when the service requests focus explicitly. */
  public void cancelPendingWebBoundaryNavigation() {
    if (continuesOutsideWeb(pendingWebFocusActionInfo)) {
      clearPendingFocusAction();
    }
  }

  private static boolean continuesOutsideWeb(@Nullable FocusActionInfo info) {
    return info != null && info.navigationAction != null
        && info.navigationAction.shouldContinueOutsideWeb;
  }

  private boolean isWebBoundaryFocusEvent(int eventAction, long elapsed) {
    int expectedAction =
        pendingWebFocusActionInfo.navigationAction.searchDirection
                == TraversalStrategy.SEARCH_FOCUS_FORWARD
            ? AccessibilityNodeInfoCompat.ACTION_NEXT_HTML_ELEMENT
            : AccessibilityNodeInfoCompat.ACTION_PREVIOUS_HTML_ELEMENT;
    // Some WebViews omit the action. Match those only within the ordinary web window.
    return eventAction == expectedAction || (eventAction == 0 && elapsed < WEB_TIMEOUT_TOLERANCE_MS);
  }

  private void clearPendingFocusAction() {
    pendingWebFocusActionInfo = null;
    pendingWebFocusActionTime = -1;
    pendingWebPivot = null;
  }

  private int getTimeoutToleranceMs(AccessibilityNodeInfoCompat node) {
    if (WebInterfaceUtils.supportsWebActions(node)) {
      return WEB_TIMEOUT_TOLERANCE_MS;
    }
    if (FormFactorUtils.isAndroidTv()) {
      return TV_TIMEOUT_TOLERANCE_MS;
    }
    return TIMEOUT_TOLERANCE_MS;
  }

  // For verification at
  // navigateToHtmlElement_hasNoNewFocusNode_updatePendingWebAccessibilityFocusActionInfo() of
  // FocusActorTest if pendingWebFocusActionInfo is updated by
  // onPendingAccessibilityFocusActionOnWebElement()
  @VisibleForTesting
  public FocusActionInfo getPendingWebFocusActionInfo() {
    return pendingWebFocusActionInfo;
  }

  /** An identifier for essential accessibility data pertaining to a window. */
  @AutoValue
  public abstract static class WindowIdentifier {
    abstract int windowId();

    abstract CharSequence windowTitle();

    abstract CharSequence accessibilityPaneTitle();

    public static WindowIdentifier create(int windowId, ScreenState screenState) {
      CharSequence windowTitle = "";
      CharSequence accessibilityPaneTitle = "";
      if (screenState != null) {
        CharSequence winTitleCandidate = screenState.getWindowTitle(windowId);
        if (winTitleCandidate != null) {
          windowTitle = winTitleCandidate;
        }
        accessibilityPaneTitle = screenState.getAccessibilityPaneTitle(windowId);
      }

      return new AutoValue_AccessibilityFocusActionHistory_WindowIdentifier(
          windowId, windowTitle, accessibilityPaneTitle);
    }

    @Override
    public final boolean equals(Object object) {
      if (this == object) {
        return true;
      }
      if (!(object instanceof WindowIdentifier windowIdentifier)) {
        return false;
      }
      boolean result =
          windowIdentifier.windowId() == windowId()
              && TextUtils.equals(windowIdentifier.windowTitle(), windowTitle())
              && TextUtils.equals(
                  windowIdentifier.accessibilityPaneTitle(), accessibilityPaneTitle());
      return result;
    }

    @Override
    public final int hashCode() {
      return Objects.hash(
          windowId(), windowTitle().toString(), accessibilityPaneTitle().toString());
    }
  }
}
