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

package com.google.android.accessibility.talkback.actor;

import static com.google.android.accessibility.utils.Performance.EVENT_ID_UNTRACKED;
import static com.google.android.accessibility.utils.input.CursorGranularity.DEFAULT;
import static com.google.android.accessibility.utils.traversal.TraversalStrategy.SEARCH_FOCUS_FORWARD;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.text.TextUtils;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import com.google.android.accessibility.talkback.Feedback;
import com.google.android.accessibility.talkback.Pipeline;
import com.google.android.accessibility.talkback.R;
import com.google.android.accessibility.talkback.TalkBackService;
import com.google.android.accessibility.talkback.dialog.WordSelectionDialog;
import com.google.android.accessibility.talkback.focusmanagement.AccessibilityFocusMonitor;
import com.google.android.accessibility.talkback.focusmanagement.record.FocusActionInfo;
import com.google.android.accessibility.utils.AccessibilityNodeInfoUtils;
import com.google.android.accessibility.utils.Performance.EventId;
import com.google.android.accessibility.utils.output.ScrollActionRecord;
import com.google.android.accessibility.utils.output.SpeechController;
import com.google.android.libraries.accessibility.utils.log.LogUtils;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Continuous copy: moves focus from the focused item through every following one, as read from
 * next item does, scrolling lists and pages on the way, but without speaking, and collects each
 * item's text. It speaks when it starts and plays the scroll sound for each scroll on the way. At
 * the last item, at the limits, or when the user touches the screen, presses a key or runs another
 * command, the texts are shown in a window, one check box each, to save the checked ones to the
 * clipboard; when the user stopped it, the window's title says so. Select more in the window goes on
 * from the item after the last one collected and shows the texts of both runs together.
 */
public final class ContinuousCopy {

  private static final String TAG = "ContinuousCopy";
  private static final String WAKE_LOCK_TAG = "SandFly:ContinuousCopy";

  /** The most items collected. */
  @VisibleForTesting static final int MAX_ITEMS = 2000;

  /** The most characters collected, of all items together. */
  @VisibleForTesting static final int MAX_CHARS = 200_000;

  /** The longest a collection runs. */
  private static final long MAX_DURATION_MS = 10 * 60_000L;

  /** Time between moving to an item and moving on, for the app's focus events to arrive. */
  private static final long STEP_DELAY_MS = 20;

  /**
   * Time between closing the window for Select more and moving focus back to the last item
   * collected, for the focus changes of the window closing to pass first.
   */
  private static final long RESUME_DELAY_MS = 500;

  /** How often focus is looked at while a scroll brings the next item on screen. */
  private static final long POLL_MS = 50;

  /** The least time between two scroll sounds. */
  private static final long SCROLL_SOUND_SEPARATION_MS = 250;

  /** How many times focus is looked at before the collection ends, 3 seconds. */
  private static final int MAX_POLLS = 60;

  /**
   * How long after the user stopped a collection the command does not start one again: the touch
   * or key that stops it may be the one that runs the command.
   */
  private static final long RESTART_BLOCK_MS = 2000;

  /** The texts collected, without empty texts and without a text equal to the one before it. */
  @VisibleForTesting
  static final class Lines {
    final List<String> texts = new ArrayList<>();
    /** The type of the item of each text, see {@link ContinuousCopy#itemType}. */
    final List<String> types = new ArrayList<>();
    int chars;
    boolean truncated;

    boolean add(@Nullable CharSequence text) {
      return add(text, "");
    }

    /**
     * Adds {@code text}, trimmed, cut to the room left, of an item of {@code type}; returns false
     * once {@link #MAX_ITEMS} or {@link #MAX_CHARS} is reached, and sets {@link #truncated}.
     */
    boolean add(@Nullable CharSequence text, String type) {
      if (truncated || isFull()) {
        truncated = true;
        return false;
      }
      String line = (text == null) ? "" : text.toString().trim();
      // The same text again is the item focused again after a scroll.
      if (line.isEmpty() || (!texts.isEmpty() && texts.get(texts.size() - 1).equals(line))) {
        return true;
      }
      int room = MAX_CHARS - chars;
      if (line.length() > room) {
        int end = room;
        if (end > 0 && Character.isHighSurrogate(line.charAt(end - 1))) {
          end--;
        }
        line = line.substring(0, end);
        truncated = true;
      }
      texts.add(line);
      types.add(type);
      chars += line.length();
      if (truncated || isFull()) {
        truncated = true;
        return false;
      }
      return true;
    }

    boolean isFull() {
      return texts.size() >= MAX_ITEMS || chars >= MAX_CHARS;
    }
  }

  private final TalkBackService service;
  private final AccessibilityFocusMonitor focusMonitor;
  private final FocusActor focuser;
  private final FullScreenReadActor continuousReader;
  private final PowerManager.WakeLock wakeLock;
  private final Handler handler = new Handler(Looper.getMainLooper());
  private final Runnable step = this::step;
  private final Runnable checkFocus = this::checkFocus;
  private Pipeline.@Nullable FeedbackReturner pipeline;
  private AutoScrollActor.@Nullable StateReader scrollState;

  /** The scroll the scroll sound was played for last, or the one before the collection. */
  private int lastScrollId = AutoScrollActor.UNKNOWN_SCROLL_INSTANCE_ID;

  /** The texts collected so far, null when no collection runs. */
  private @Nullable Lines lines;

  /** The item collected last. */
  private @Nullable AccessibilityNodeInfoCompat last;

  /** The texts shown in the window, which Select more adds to; null when there is no window. */
  private @Nullable Lines shownLines;

  /** The item collected last of {@link #shownLines}, where Select more goes on from. */
  private @Nullable AccessibilityNodeInfoCompat shownLast;

  /**
   * While Select more collects, which of the texts collected before were checked in the window;
   * null otherwise.
   */
  private @Nullable BitSet checkedBefore;

  /** While Select more collects, how many texts were collected before. */
  private int itemsBefore;

  /** The Select more collection waiting for the window to close, or null. */
  private @Nullable Runnable pendingResume;

  private int polls;
  private long startTime;
  private long userStopTime = -RESTART_BLOCK_MS;

  @SuppressWarnings("deprecation") // SCREEN_DIM_WAKE_LOCK, as continuous reading uses.
  public ContinuousCopy(
      TalkBackService service,
      AccessibilityFocusMonitor focusMonitor,
      FocusActor focuser,
      FullScreenReadActor continuousReader) {
    this.service = service;
    this.focusMonitor = focusMonitor;
    this.focuser = focuser;
    this.continuousReader = continuousReader;
    wakeLock =
        ((PowerManager) service.getSystemService(Context.POWER_SERVICE))
            .newWakeLock(
                PowerManager.SCREEN_DIM_WAKE_LOCK | PowerManager.ON_AFTER_RELEASE,
                WAKE_LOCK_TAG);
    wakeLock.setReferenceCounted(false);
  }

  public void setPipeline(Pipeline.FeedbackReturner pipeline) {
    this.pipeline = pipeline;
  }

  /** The scroll actions SandFly runs, to play the scroll sound for those the collection makes. */
  public void setScrollState(AutoScrollActor.StateReader scrollState) {
    this.scrollState = scrollState;
  }

  public boolean isActive() {
    return lines != null;
  }

  /**
   * Starts collecting from the focused item, or ends the collection that runs and shows its texts.
   * Returns false when nothing has focus.
   */
  public boolean start(EventId eventId) {
    if (isActive()) {
      finish(/* show= */ true, /* byUser= */ true);
      return true;
    }
    if (SystemClock.uptimeMillis() - userStopTime < RESTART_BLOCK_MS) {
      // The touch or key of this command ended a collection already.
      return true;
    }
    Pipeline.@Nullable FeedbackReturner feedback = pipeline;
    if (feedback == null) {
      return false;
    }
    @Nullable AccessibilityNodeInfoCompat node =
        focusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    if (node == null) {
      feedback.returnFeedback(
          eventId, Feedback.speech(service.getString(R.string.continuous_copy_no_focus)));
      return false;
    }
    forgetShown();
    Lines collected = new Lines();
    begin(feedback, eventId, collected, node);
    if (collected.add(itemText(node), itemType(node))) {
      handler.post(step);
    } else {
      finish(/* show= */ true, /* byUser= */ false);
    }
    return true;
  }

  /**
   * Goes on collecting from the item after the last one shown in the window, for its Select more
   * button, which closed the window. {@code checked} has the texts checked in the window.
   */
  public void selectMore(BitSet checked) {
    @Nullable Lines collected = shownLines;
    @Nullable AccessibilityNodeInfoCompat from = shownLast;
    forgetShown();
    if (collected == null || from == null || isActive()) {
      return;
    }
    BitSet checks = (BitSet) checked.clone();
    Runnable resume =
        () -> {
          pendingResume = null;
          resume(collected, from, checks);
        };
    pendingResume = resume;
    handler.postDelayed(resume, RESUME_DELAY_MS);
  }

  private void resume(Lines collected, AccessibilityNodeInfoCompat from, BitSet checked) {
    Pipeline.@Nullable FeedbackReturner feedback = pipeline;
    if (feedback == null || isActive() || !TalkBackService.isServiceActive()) {
      return;
    }
    checkedBefore = checked;
    itemsBefore = collected.texts.size();
    begin(feedback, EVENT_ID_UNTRACKED, collected, from);
    boolean focused;
    try {
      focused =
          feedback.returnFeedback(
              EVENT_ID_UNTRACKED,
              Feedback.focus(
                      from,
                      FocusActionInfo.builder()
                          .setSourceAction(FocusActionInfo.LOGICAL_NAVIGATION)
                          .build())
                  .setForceRefocus(true));
    } catch (RuntimeException e) {
      LogUtils.w(TAG, "Cannot focus the last item collected: %s", e);
      focused = false;
    }
    if (!focused) {
      // The item is gone, such as after the app changed the screen: the window shows the texts
      // collected before.
      LogUtils.w(TAG, "Select more: the last item collected can't be focused");
      finish(/* show= */ true, /* byUser= */ false);
      return;
    }
    handler.postDelayed(step, STEP_DELAY_MS);
  }

  /** Starts a collection into {@code collected} at {@code node}, with its speech and settings. */
  private void begin(
      Pipeline.FeedbackReturner feedback,
      EventId eventId,
      Lines collected,
      AccessibilityNodeInfoCompat node) {
    if (continuousReader.isActive()) {
      continuousReader.interrupt();
    }
    feedback.returnFeedback(eventId, Feedback.part().setInterruptAllFeedback(true));
    feedback.returnFeedback(
        eventId,
        Feedback.speech(
            service.getString(R.string.continuous_copy_started),
            SpeechController.SpeakOptions.create()
                .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT)));
    lines = collected;
    last = node;
    startTime = SystemClock.uptimeMillis();
    lastScrollId = currentScrollId();
    focuser.setMuteFocus(true);
    wakeLock.acquire(MAX_DURATION_MS + 10_000L);
  }

  /** Drops the texts of the window and a Select more that hasn't started yet. */
  private void forgetShown() {
    shownLines = null;
    shownLast = null;
    @Nullable Runnable resume = pendingResume;
    if (resume != null) {
      handler.removeCallbacks(resume);
      pendingResume = null;
    }
  }

  /** Ends the collection that runs, as the user's touch, key or command does, and shows it. */
  public void stopByUser() {
    if (isActive()) {
      userStopTime = SystemClock.uptimeMillis();
      finish(/* show= */ true, /* byUser= */ true);
    }
  }

  /** Ends the collection that runs and drops its texts, as when the screen turns off. */
  public void cancel() {
    finish(/* show= */ false, /* byUser= */ false);
    forgetShown();
  }

  private void step() {
    @Nullable Lines collected = lines;
    Pipeline.@Nullable FeedbackReturner feedback = pipeline;
    if (collected == null || feedback == null) {
      return;
    }
    if (SystemClock.uptimeMillis() - startTime > MAX_DURATION_MS) {
      collected.truncated = true;
      finish(/* show= */ true, /* byUser= */ false);
      return;
    }
    boolean moved;
    try {
      moved =
          feedback.returnFeedback(
              EVENT_ID_UNTRACKED,
              Feedback.focusDirection(SEARCH_FOCUS_FORWARD)
                  .setGranularity(DEFAULT)
                  .setScroll(true));
    } catch (RuntimeException e) {
      LogUtils.w(TAG, "Cannot move to the next item: %s", e);
      moved = false;
    }
    if (!moved) {
      // The last item.
      finish(/* show= */ true, /* byUser= */ false);
      return;
    }
    polls = 0;
    checkFocus();
  }

  /** Collects the item focus moved to, or waits for a scroll to move it. */
  private void checkFocus() {
    @Nullable Lines collected = lines;
    if (collected == null) {
      return;
    }
    soundNewScroll();
    @Nullable AccessibilityNodeInfoCompat node;
    try {
      node = focusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    } catch (RuntimeException e) {
      LogUtils.w(TAG, "Cannot get the focused item: %s", e);
      node = null;
    }
    if (node != null && !node.equals(last)) {
      last = node;
      if (collected.add(itemText(node), itemType(node))) {
        handler.postDelayed(step, STEP_DELAY_MS);
      } else {
        finish(/* show= */ true, /* byUser= */ false);
      }
      return;
    }
    if (++polls > MAX_POLLS) {
      // A scroll that brought nothing new, or focus that didn't move.
      finish(/* show= */ true, /* byUser= */ false);
      return;
    }
    handler.postDelayed(checkFocus, POLL_MS);
  }

  /** The id of SandFly's scroll action that runs or ended last, or none. */
  private int currentScrollId() {
    AutoScrollActor.@Nullable StateReader state = scrollState;
    if (state == null) {
      return AutoScrollActor.UNKNOWN_SCROLL_INSTANCE_ID;
    }
    @Nullable ScrollActionRecord record = state.get();
    if (record == null) {
      record = state.getFinishedScrollActionRecord();
    }
    return (record == null) ? AutoScrollActor.UNKNOWN_SCROLL_INSTANCE_ID : record.scrollInstanceId;
  }

  /** Plays the scroll sound once for each scroll the collection makes, as it pages on. */
  private void soundNewScroll() {
    Pipeline.@Nullable FeedbackReturner feedback = pipeline;
    int id = currentScrollId();
    if (feedback == null || id == AutoScrollActor.UNKNOWN_SCROLL_INSTANCE_ID || id == lastScrollId) {
      return;
    }
    lastScrollId = id;
    feedback.returnFeedback(
        EVENT_ID_UNTRACKED,
        Feedback.part()
            .setSound(
                Feedback.Sound.create(
                    R.raw.scroll_tone,
                    /* rate= */ 1.0f,
                    /* volume= */ 1.0f,
                    /* ignoreVolumeAdjustment= */ false,
                    SCROLL_SOUND_SEPARATION_MS)));
  }

  private void finish(boolean show, boolean byUser) {
    @Nullable Lines collected = lines;
    if (collected == null) {
      return;
    }
    @Nullable AccessibilityNodeInfoCompat lastCollected = last;
    @Nullable BitSet checkedEarlier = checkedBefore;
    int itemsEarlier = itemsBefore;
    lines = null;
    last = null;
    checkedBefore = null;
    itemsBefore = 0;
    handler.removeCallbacks(step);
    handler.removeCallbacks(checkFocus);
    focuser.setMuteFocus(false);
    if (wakeLock.isHeld()) {
      wakeLock.release();
    }
    LogUtils.d(
        TAG,
        "Collected %d items, %d characters, truncated=%s, shown=%s, byUser=%s",
        collected.texts.size(),
        collected.chars,
        collected.truncated,
        show,
        byUser);
    Pipeline.@Nullable FeedbackReturner feedback = pipeline;
    if (!show || feedback == null || !TalkBackService.isServiceActive()) {
      return;
    }
    if (collected.texts.isEmpty()) {
      feedback.returnFeedback(
          EVENT_ID_UNTRACKED, Feedback.speech(service.getString(R.string.no_text_on_screen)));
      return;
    }
    // Select more goes on from the last item collected, while there is room for more.
    boolean more = !collected.truncated && lastCollected != null;
    shownLines = more ? collected : null;
    shownLast = more ? lastCollected : null;
    WordSelectionDialog.showForLines(
        service,
        feedback,
        collected.texts,
        collected.types,
        collected.truncated,
        byUser,
        checkedEarlier,
        itemsEarlier,
        more ? this::selectMore : null);
  }

  /**
   * The type of {@code node} for the window's All items of this type: its class and its view ID,
   * which tell, for example, the messages of a chat from the date headings between them.
   */
  @VisibleForTesting
  static String itemType(AccessibilityNodeInfoCompat node) {
    @Nullable CharSequence className = node.getClassName();
    @Nullable String viewId = node.getViewIdResourceName();
    return (className == null ? "" : className.toString()) + "/" + (viewId == null ? "" : viewId);
  }

  /** The text Copy copies from {@code node}: its own, or that of the items inside it. */
  private static @Nullable CharSequence itemText(AccessibilityNodeInfoCompat node) {
    if (node.isPassword()) {
      return null;
    }
    @Nullable CharSequence text = AccessibilityNodeInfoUtils.getNodeText(node);
    return TextUtils.isEmpty(text) ? TextEditActor.childrenText(node) : text;
  }
}
