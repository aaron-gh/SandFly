/*
 * Copyright 2019 Google Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.brailleime.input;

import static com.google.common.collect.ImmutableList.toImmutableList;

import android.annotation.SuppressLint;
import android.content.res.Resources;
import android.graphics.PointF;
import android.os.Handler;
import android.os.SystemClock;
import android.util.Range;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.brailleime.BrailleImeLog;
import io.github.aaron_gh.sandfly.brailleime.Utils;
import io.github.aaron_gh.sandfly.brailleime.input.Swipe.Direction;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * Provides custom multi-pointer touch input support by processing MotionEvents and returning {@link
 * MultitouchResult} from {@link MultitouchHandler#onTouchEvent} if commission occurred.
 *
 * <p>A client uses this class by continuously forwarding MotionEvents to it via {@link
 * MultitouchHandler#onTouchEvent}. If that method decides that a commission has occurred, then it
 * will return a present {@link MultitouchResult}. There are 3 types of commission that can occur:
 * {@link MultitouchResult#TYPE_TAP}, {@link MultitouchResult#TYPE_SWIPE}, {@link
 * MultitouchResult#TYPE_HOLD}.
 *
 * <p>A {@link MultitouchResult#TYPE_TAP} occurs if the finger(s) press down and eventually all lift
 * up with the final pointer having not travelled too long a distance.
 *
 * <p>A {@link MultitouchResult#TYPE_SWIPE} occurs if the finger(s) press down and eventually all
 * lift up with the final pointer having travelled a sufficient distance, with sufficient speed.
 * Motions that would otherwise produce a Swipe but are not cardinal enough, or not fast enough, do
 * not produce a Swipe, nor do they produce anything else.
 *
 * <p>A {@link MultitouchResult#TYPE_HOLD} occurs if the finger(s) press down and no new pointers
 * are added or removed for a fixed duration, provided that a {@link HoldRecognizer} has been
 * provided to decide how many pointers are needed in order for a Hold to occur.
 */
class MultitouchHandler {

  private static final String TAG = "MultitouchHandler";

  /**
   * Pointers that were released this close in time to the final pointer release are considered
   * recent enough to contribute to a {@link MultitouchResult#TYPE_TAP} or {@link
   * MultitouchResult#TYPE_SWIPE}, even if accumulation mode is false.
   */
  private static final int RECENCY_MAX_MS = 250;

  /** A Tap is not recognizable if any of the pointers travelled more than this distance. */
  private static final int TAP_MAX_DISTANCE_MM = 5;

  /**
   * A Swipe is not recognizable if the max ratio of the x and y components of the absolute
   * displacement vector (between final and initial points) is less than the following threshold.
   * For example, a value of 1.0f means that a perfectly diagonal swipe is recognizable. A value of
   * 2.0f means that the distance travelled in the dominant direction must be twice as long as the
   * distance travelled in the non-dominant direction. This value must exceed 1.0f. At 1.4f a swipe
   * may go up to about 35 degrees off the horizontal or vertical; TalkBack's 2.0f, about 27
   * degrees, missed many swipes that went a little diagonally.
   */
  private static final float SWIPE_MIN_RATIO = 1.4f;

  /**
   * A Swipe is not recognizable if the speed in the dominant direction does not exceed the
   * following threshold.
   */
  private static final int SWIPE_MIN_SPEED_MM_PER_SECOND = 45;

  /**
   * A Swipe is not recognizable if the distance from initial to final point in the dominant
   * direction does not exceed the following threshold. TalkBack's 9 mm missed quick, short
   * swipes; at 5 mm, the most a tap may move, there is no gap between a tap and a swipe.
   */
  private static final int SWIPE_MIN_DISTANCE_MM = 5;

  /**
   * The swipe sensitivity at which swipes need {@link #SWIPE_MIN_RATIO} and {@link
   * #SWIPE_MIN_SPEED_MM_PER_SECOND}. Higher sensitivities take slower and less straight movements as
   * swipes; see {@link #swipeMinSpeedMmPerSecond} and {@link #swipeMinRatio}.
   */
  static final int SWIPE_SENSITIVITY_DEFAULT = BrailleUserPreferences.SWIPE_SENSITIVITY_DEFAULT;

  /**
   * Pointers held for this duration, without additional pointers added or removed, qualify as a
   * possible hold. Whether a hold is actually produced depends on the {@link HoldRecognizer}.
   */
  static final long HOLD_MIN_DURATION_MS = 2000;

  /** Maps pointerId's to active PointerWithHistory objects. */
  @SuppressLint("UseSparseArrays")
  private final HashMap<Integer, PointerWithHistory> activePointers = new HashMap<>();

  /**
   * Maps pointerId's to inactive PointerWithHistory objects. A lifted finger whose pointerId a new
   * finger takes is kept under a negative key of its own.
   */
  @SuppressLint("UseSparseArrays")
  private final HashMap<Integer, PointerWithHistory> inactivePointers = new HashMap<>();

  private final Handler handler = new Handler();
  private final HoldRecognizer holdRecognizer;
  private final MultitouchResultListener multitouchResultListener;

  private boolean isAccumulationMode;
  private boolean isProcessed;

  /** Whether a finger that goes down while a chord's fingers lift starts the next chord. */
  private boolean overlappingChords;

  /**
   * The fingers of the chord being lifted that were still down when the next chord began. Empty
   * when no chord overlaps another.
   */
  private final Set<Integer> closingChordIds = new HashSet<>();

  /** The fingers that went down after the chord in {@link #closingChordIds} began to lift. */
  private final Set<PointerWithHistory> nextChord =
      Collections.newSetFromMap(new IdentityHashMap<>());

  /** The key for the next lifted finger whose pointerId a new finger takes. */
  private int nextRetiredKey = -1;

  private float tapMaxDistancePixels;
  private float swipeMinSpeedPixelsPerSecond;
  private float swipeMinDistancePixels;
  private float swipeMinRatio = SWIPE_MIN_RATIO;
  private final float pixelsPerMm;

  private long longHoldDurationMinMillis;

  /**
   * How long fingers stay down, with none added or lifted, before they are held for a hold-and-swipe
   * gesture, in milliseconds.
   */
  private long holdDelayMillis = ViewConfiguration.getLongPressTimeout();

  /** Where a finger that goes down is ignored until it lifts, or null to ignore none. */
  @Nullable private IgnoredArea ignoredArea;

  private final IgnoredPointers ignoredPointers = new IgnoredPointers();

  /** An area of the touch screen where fingers are ignored. */
  interface IgnoredArea {
    /** Whether a finger that goes down at ({@code x}, {@code y}) is ignored. */
    boolean contains(float x, float y);
  }

  /** Gives the dot nearest to a point. */
  interface DotFinder {
    /** The number of the dot nearest to {@code point}, or 0 when there is none. */
    int dotAt(PointF point);
  }

  @Nullable private DotFinder dotFinder;

  /** Interface for recognizing a Hold. */
  interface HoldRecognizer {
    /**
     * Returns true if, in the current context, a Hold for calibration should occur.
     *
     * @param pointersHeldCount how many pointers are currently being held
     */
    boolean isCalibrationHoldRecognized(int pointersHeldCount);

    /**
     * Return true if, in the current context, a Hold should occur.
     *
     * @param pointersHeldCount how many pointers are currently being held
     */
    boolean isHoldRecognized(int pointersHeldCount);

    /**
     * Returns the number of fingers of the quick calibration gesture, half on each hand, or 0 if
     * quick calibration isn't recognized now.
     */
    default int quickCalibrationPointerCount() {
      return 0;
    }
  }

  /** Listens multi-touch events. */
  interface MultitouchResultListener {
    @CanIgnoreReturnValue
    boolean detect(Optional<MultitouchResult> resultOptional);
  }

  /** Constructs a MultitouchHandler with an optional {@link HoldRecognizer}. */
  MultitouchHandler(
      Resources resources,
      @Nullable HoldRecognizer holdRecognizer,
      MultitouchResultListener multitouchResultListener) {
    tapMaxDistancePixels = Utils.mmToPixels(resources, TAP_MAX_DISTANCE_MM);
    pixelsPerMm = Utils.mmToPixels(resources, 1);
    swipeMinSpeedPixelsPerSecond = Utils.mmToPixels(resources, SWIPE_MIN_SPEED_MM_PER_SECOND);
    swipeMinDistancePixels = Utils.mmToPixels(resources, SWIPE_MIN_DISTANCE_MM);
    longHoldDurationMinMillis = HOLD_MIN_DURATION_MS;
    this.multitouchResultListener = multitouchResultListener;
    isAccumulationMode = false;
    this.holdRecognizer = holdRecognizer;
  }

  /**
   * Sets the accumulation mode on or off.
   *
   * <p>In accumulation mode, all pointers pressed after the initial pointer will contribute to a
   * potential final commission regardless of when they are released. With accumulation mode off,
   * only those pointers released just prior to the release of the initial pointer will contribute
   * to a potential final commission.
   */
  void setAccumulationMode(boolean accumulationMode) {
    this.isAccumulationMode = accumulationMode;
  }

  /**
   * Sets how far, in millimetres, a finger must move for a swipe, and the swipe sensitivity, which
   * sets how fast and how straight it must move: see {@link #swipeMinSpeedMmPerSecond} and {@link
   * #swipeMinRatio}. Change them only at the start of a gesture, as the first finger goes down.
   */
  void setSwipeThresholds(int minDistanceMm, int sensitivity) {
    swipeMinDistancePixels = minDistanceMm * pixelsPerMm;
    swipeMinSpeedPixelsPerSecond = swipeMinSpeedMmPerSecond(sensitivity) * pixelsPerMm;
    swipeMinRatio = swipeMinRatio(sensitivity);
  }

  /**
   * The speed in millimetres per second that a swipe must exceed at {@code sensitivity}: {@link
   * #SWIPE_MIN_SPEED_MM_PER_SECOND} at {@link #SWIPE_SENSITIVITY_DEFAULT}, halved for every two
   * steps above it and doubled for every two steps below.
   */
  @VisibleForTesting
  static float swipeMinSpeedMmPerSecond(int sensitivity) {
    if (sensitivity == SWIPE_SENSITIVITY_DEFAULT) {
      return SWIPE_MIN_SPEED_MM_PER_SECOND;
    }
    return (float) (SWIPE_MIN_SPEED_MM_PER_SECOND * sensitivityFactor(sensitivity));
  }

  /**
   * How many times longer a swipe must go in its direction than across it at {@code
   * sensitivity}: {@link #SWIPE_MIN_RATIO} at {@link #SWIPE_SENSITIVITY_DEFAULT}, with its excess
   * over 1, where any diagonal would do, halved for every two steps above it and doubled for every
   * two steps below.
   */
  @VisibleForTesting
  static float swipeMinRatio(int sensitivity) {
    if (sensitivity == SWIPE_SENSITIVITY_DEFAULT) {
      return SWIPE_MIN_RATIO;
    }
    return (float) (1 + (SWIPE_MIN_RATIO - 1) * sensitivityFactor(sensitivity));
  }

  private static double sensitivityFactor(int sensitivity) {
    return Math.pow(2, (SWIPE_SENSITIVITY_DEFAULT - sensitivity) / 2.0);
  }

  /**
   * Sets where fingers that go down are ignored for as long as they stay down, or null to ignore
   * none. Change it only at the start of a gesture, as the first finger goes down.
   */
  void setIgnoredArea(@Nullable IgnoredArea ignoredArea) {
    this.ignoredArea = ignoredArea;
  }

  /**
   * Sets whether a finger that goes down after a chord's first finger lifted starts the next
   * chord, which is typed as soon as the last finger of the chord before it lifts. Fast typists
   * put the next chord down before the last one is fully lifted. In accumulation mode, only a
   * finger on the dot of a finger of the chord that lifted starts the next chord, as a cell has
   * each dot once. Not while dots are held for a hold-and-swipe gesture.
   */
  void setOverlappingChords(boolean overlappingChords) {
    this.overlappingChords = overlappingChords;
  }

  /** Sets how a point is matched to a dot, for overlapping chords in accumulation mode. */
  void setDotFinder(@Nullable DotFinder dotFinder) {
    this.dotFinder = dotFinder;
  }

  /**
   * Sets how long fingers stay down, with none added or lifted, before they are held for a
   * hold-and-swipe gesture, in milliseconds; 0 or less uses the touch and hold delay of the system.
   * Change it only at the start of a gesture, as the first finger goes down.
   */
  void setHoldDelayMillis(long holdDelayMillis) {
    this.holdDelayMillis =
        holdDelayMillis > 0 ? holdDelayMillis : ViewConfiguration.getLongPressTimeout();
  }

  /** Gets the accumulation mode. */
  boolean isAccumulationMode() {
    return isAccumulationMode;
  }

  /** Gets a copy of the currently active touch points. */
  ImmutableList<PointF> getActivePoints() {
    return activePointers.values().stream()
        .map(pointerWithHistory -> pointerWithHistory.pointCurrent)
        .collect(toImmutableList());
  }

  /**
   * Decides on the tap or swipe that ended when the last finger lifted at [eventTime], at once, so
   * that it doesn't wait for other work on the main thread, and fingers lifted just before still
   * count however late the lift is handled.
   */
  private void tapOrSwipe(long eventTime) {
    BrailleImeLog.d(TAG, "tap or swipe is decided.");
    Optional<Swipe> swipe =
        createSwipe(
            getLastRecentlyInactivatedPointsHistory(eventTime),
            getRecentlyInactivatedPointsHistory(eventTime));
    BrailleImeLog.d(TAG, "swipe is present: " + swipe.isPresent());
    if (swipe.isPresent()) {
      isProcessed =
          multitouchResultListener.detect(
              Optional.of(
                  MultitouchResult.createSwipe(
                      swipe.get(),
                      getRecentlyInactivatedInitialPoints(eventTime))));
      BrailleImeLog.d(TAG, "swipe result: " + isProcessed);
    } else if (getMaximumDistanceMovedAmongInactivePointers() <= tapMaxDistancePixels) {
      // Check if the motion is a legitimate tap.
      isProcessed =
          multitouchResultListener.detect(
              Optional.of(
                  MultitouchResult.createTap(
                      getRecentlyInactivatedCurrentPoints(eventTime))));
      BrailleImeLog.d(TAG, "tap result: " + isProcessed);
    } else {
      isProcessed =
          multitouchResultListener.detect(
              Optional.of(MultitouchResult.createInvalidGesture()));
      BrailleImeLog.d(TAG, "invalid gesture result: " + isProcessed);
    }
    clearPointerCollections();
    handler.removeCallbacksAndMessages(null);
  }

  private final Runnable holdRunnable =
      new Runnable() {
        @Override
        public void run() {
          BrailleImeLog.d(TAG, "hold task is running.");
          if (holdRecognizer != null && holdRecognizer.isHoldRecognized(getActivePoints().size())) {
            for (MultitouchHandler.PointerWithHistory value : activePointers.values()) {
              value.isHoldInProgress = true;
            }
            Optional<PointerWithHistory> inactivePointHistory =
                getLastRecentlyInactivatedPointsHistory(
                    SystemClock.uptimeMillis() - holdDelayMillis);
            if (inactivePointHistory.isPresent()
                && !inactivePointHistory.get().isHoldInProgress
                && !holdRecognizer.isHoldRecognized(getActivePoints().size() + 1)) {
              return;
            }
            isProcessed =
                multitouchResultListener.detect(
                    Optional.of(MultitouchResult.createHold(getHeldPoints())));
            BrailleImeLog.d(TAG, "hold result: " + isProcessed);
          }
        }
      };

  private final Runnable longHoldRunnable =
      new Runnable() {
        @Override
        public void run() {
          BrailleImeLog.d(TAG, "long hold task is running.");
          if (holdRecognizer != null
              && holdRecognizer.isCalibrationHoldRecognized(getActivePoints().size())) {
            MultitouchResult result = MultitouchResult.createCalibrationHold(getActivePoints());
            isProcessed = multitouchResultListener.detect(Optional.of(result));
            BrailleImeLog.d(TAG, "long hold result: " + isProcessed);
          }
        }
      };

  private final Runnable quickCalibrationRunnable =
      new Runnable() {
        @Override
        public void run() {
          BrailleImeLog.d(TAG, "quick calibration task is running.");
          Optional<MultitouchResult> result = createQuickCalibration();
          if (result.isPresent()) {
            isProcessed = multitouchResultListener.detect(result);
            BrailleImeLog.d(TAG, "quick calibration result: " + isProcessed);
            if (isProcessed) {
              // The dots are calibrated; holding on must not calibrate them again.
              handler.removeCallbacks(holdRunnable);
              handler.removeCallbacks(longHoldRunnable);
            }
          }
        }
      };

  /** Decides, when a finger lifted at [eventTime] with others held, whether it swiped. */
  private void holdAndSwipe(long eventTime) {
    BrailleImeLog.d(TAG, "hold and swipe is decided.");
    ImmutableList<PointF> heldPoints = getHeldPoints();
    if (!heldPoints.isEmpty()) {
      if (heldPoints.size() == getActivePoints().size()) {
        // A finger that swiped before, while the same fingers were held, made its own gesture and
        // doesn't count again, however soon the next swipe ends.
        ImmutableList<PointerWithHistory> swiped =
            getRecentlyInactivatedPointsHistory(eventTime).stream()
                .filter(pointer -> !pointer.isSwipeDecided)
                .collect(toImmutableList());
        Optional<Swipe> swipe =
            createSwipe(swiped.stream().findFirst(), swiped);
        BrailleImeLog.d(
            TAG, "swipe is present: " + (swipe.isPresent() ? swipe.get() : false));
        if (swipe.isPresent()) {
          for (PointerWithHistory pointer : swiped) {
            pointer.isSwipeDecided = true;
          }
          MultitouchResult result =
              MultitouchResult.createHoldAndDotSwipe(
                  getActivePoints(),
                  swipe.get(),
                  swiped.stream().map(pointer -> pointer.pointInitial).collect(toImmutableList()));
          isProcessed = multitouchResultListener.detect(Optional.of(result));
          BrailleImeLog.d(TAG, "hold and swipe result: " + isProcessed);
          handler.removeCallbacksAndMessages(null);
        }
      }
    }
  }

  /**
   * Processes touch input and returns a {@link MultitouchResult} if commission occurred.
   *
   * <p>The types of commission are discussed atop this file. If no commission has occurred, then an
   * empty {@link Optional} is returned.
   *
   * <p>If a {@code TYPE_HOLD} has occurred, then all subsequent calls to this method will return
   * null until the motion is resolved by either being cancelled or the final pointer has come up.
   *
   * @param event the {@link MotionEvent} as received by the owning view.
   */
  boolean onTouchEvent(MotionEvent event) {
    int action = event.getActionMasked();
    int actionPointerIndex = event.getActionIndex();
    int actionPointerId = event.getPointerId(actionPointerIndex);
    long eventTime = event.getEventTime();
    if (ignoredArea != null) {
      // Fingers that went down in the ignored area count as if they weren't there.
      boolean down = action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN;
      action =
          ignoredPointers.filter(
              action,
              actionPointerId,
              down
                  && ignoredArea.contains(
                      event.getX(actionPointerIndex), event.getY(actionPointerIndex)));
    }

    if (!activePointers.isEmpty()) {
      // Update the active pointers
      // All of the PointerWithHistory objects get updated because ACTION_MOVE events are not sent
      // on a per pointer basis (instead they ride along the initial 'action' pointer).
      for (int pointerIndex = 0; pointerIndex < event.getPointerCount(); pointerIndex++) {
        int pointerId = event.getPointerId(pointerIndex);
        if (activePointers.containsKey(pointerId)) {
          PointerWithHistory pointerWithHistory = activePointers.get(pointerId);
          pointerWithHistory.updateCurrentPoint(
              (int) event.getX(pointerIndex), (int) event.getY(pointerIndex));
          if (pointerWithHistory.momentLeftTapArea < 0
              && pointerWithHistory.distanceMoved() > tapMaxDistancePixels) {
            pointerWithHistory.momentLeftTapArea = eventTime;
          }
          activePointers.replace(pointerId, pointerWithHistory);
        }
      }
    }

    if (action == MotionEvent.ACTION_POINTER_DOWN) {
      startNextChordIfOverlapping(
          new PointF(event.getX(actionPointerIndex), event.getY(actionPointerIndex)), eventTime);
    }
    if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
      isProcessed = false;
      handler.removeCallbacksAndMessages(null);
      // Android gives a new finger the pointerId of one that lifted.
      PointerWithHistory lifted = inactivePointers.remove(actionPointerId);
      if (lifted != null) {
        inactivePointers.put(nextRetiredKey--, lifted);
      }
      PointF point = new PointF(event.getX(actionPointerIndex), event.getY(actionPointerIndex));
      PointerWithHistory pointerWithHistory =
          new PointerWithHistory(actionPointerId, point, eventTime);
      activePointers.put(actionPointerId, pointerWithHistory);
      if (!closingChordIds.isEmpty()) {
        nextChord.add(pointerWithHistory);
      }
      handler.postDelayed(holdRunnable, holdDelayMillis);
      handler.postDelayed(longHoldRunnable, longHoldDurationMinMillis);
      if (isQuickCalibrationTiming()) {
        handler.postDelayed(quickCalibrationRunnable, QuickCalibration.SETTLE_MS);
      }
    } else if (action == MotionEvent.ACTION_CANCEL) {
      clearPointerCollections();
      handler.removeCallbacksAndMessages(null);
    } else if (action == MotionEvent.ACTION_POINTER_UP) {
      // ACTION_POINTER_UP: non-final pointer was released.
      PointerWithHistory lifted = activePointers.get(actionPointerId);
      transferPointerToInactive(actionPointerId, eventTime);
      handler.removeCallbacksAndMessages(null);
      handler.postDelayed(holdRunnable, holdDelayMillis);
      handler.postDelayed(longHoldRunnable, longHoldDurationMinMillis);
      if (closingChordIds.remove(actionPointerId)) {
        if (closingChordIds.isEmpty()) {
          finishClosingChord(eventTime);
        }
      } else if (!finishSwipeBeforeNextGesture(lifted)) {
        // After the holds are scheduled: a hold and swipe cancels them.
        holdAndSwipe(eventTime);
      }
    } else if (action == MotionEvent.ACTION_UP) {
      // ACTION_UP: final pointer was released.
      if (isProcessed) {
        clearPointerCollections();
      } else {
        // If no previous callback is processed.
        PointerWithHistory lifted = activePointers.get(actionPointerId);
        transferPointerToInactive(actionPointerId, eventTime);
        if (!closingChordIds.isEmpty()) {
          // The chord before lifted last, after the overlapping one: type them in order.
          closingChordIds.clear();
          finishClosingChord(eventTime);
        }
        nextChord.clear();
        finishSwipeBeforeNextGesture(lifted);
        if (inactivePointers.isEmpty()) {
          clearPointerCollections();
          handler.removeCallbacksAndMessages(null);
        } else {
          tapOrSwipe(eventTime);
        }
      }
    }
    // Must be true so that next touch event would come.
    return true;
  }

  /**
   * Whether the fingers down now were put down one hand and then the other, as quick calibration,
   * with none lifted.
   */
  private boolean isQuickCalibrationTiming() {
    if (holdRecognizer == null || !inactivePointers.isEmpty()) {
      return false;
    }
    int pointerCount = holdRecognizer.quickCalibrationPointerCount();
    return pointerCount > 0
        && activePointers.size() == pointerCount
        && QuickCalibration.isOneHandThenOther(getActiveDownTimes(), pointerCount);
  }

  /**
   * Creates the quick calibration result from the fingers that are down, with the first hand's
   * fingers in {@link MultitouchResult#firstHandPoints}, if they still match and haven't moved.
   */
  private Optional<MultitouchResult> createQuickCalibration() {
    if (!isQuickCalibrationTiming()) {
      return Optional.empty();
    }
    ImmutableList<PointerWithHistory> pointers = ImmutableList.copyOf(activePointers.values());
    for (PointerWithHistory pointer : pointers) {
      if (pointer.distanceMoved() > tapMaxDistancePixels) {
        return Optional.empty();
      }
    }
    long[] downTimes = new long[pointers.size()];
    for (int i = 0; i < pointers.size(); i++) {
      downTimes[i] = pointers.get(i).momentMadeInitial;
    }
    ImmutableList.Builder<PointF> firstHandPoints = ImmutableList.builder();
    for (int index : QuickCalibration.firstHand(downTimes)) {
      firstHandPoints.add(pointers.get(index).pointCurrent);
    }
    return Optional.of(
        MultitouchResult.createQuickCalibration(
            pointers.stream().map(pointer -> pointer.pointCurrent).collect(toImmutableList()),
            firstHandPoints.build()));
  }

  private long[] getActiveDownTimes() {
    return activePointers.values().stream()
        .mapToLong(pointer -> pointer.momentMadeInitial)
        .toArray();
  }

  private Optional<Swipe> createSwipe(
      Optional<PointerWithHistory> finalPointer,
      List<PointerWithHistory> recentlyInactivatedPoints) {
    if (finalPointer.isEmpty()) {
      return Optional.empty();
    }
    float xDiff = finalPointer.get().pointCurrent.x - finalPointer.get().pointInitial.x;
    float yDiff = finalPointer.get().pointCurrent.y - finalPointer.get().pointInitial.y;
    float xExcess = Math.abs(xDiff) - swipeMinDistancePixels;
    float yExcess = Math.abs(yDiff) - swipeMinDistancePixels;
    // Check if the motion is a legitimate swipe.
    if (xExcess > 0
        && yExcess > 0
        && !Utils.isVectorNearlyCardinal(new PointF(xDiff, yDiff), swipeMinRatio)) {
      // Both x and y displacement thresholds were met, but the vector is too diagonal.
      return Optional.empty();
    }
    Optional<Direction> optionalDirection = getDirection(xExcess, yExcess, xDiff, yDiff);
    if (optionalDirection.isEmpty()) {
      return Optional.empty();
    }
    Direction direction = optionalDirection.get();
    Speed speed = finalPointer.get().computeSpeed();
    if (direction == Direction.LEFT || direction == Direction.RIGHT) {
      // X displacement threshold was met, and exceeds y displacement.
      if (speed.x < swipeMinSpeedPixelsPerSecond
          || !fingersTravelSameDirection(
              recentlyInactivatedPoints,
              pointer -> pointer.pointCurrent.x - pointer.pointInitial.x)) {
        // Not quick enough or fingers moving different directions.
        return Optional.empty();
      }
    } else if (direction == Direction.UP || direction == Direction.DOWN) {
      // Y displacement threshold was met, and exceeds x displacement.
      if (speed.y < swipeMinSpeedPixelsPerSecond
          || !fingersTravelSameDirection(
              recentlyInactivatedPoints,
              pointer -> pointer.pointCurrent.y - pointer.pointInitial.y)) {
        // Not quick enough or fingers moving different directions.
        return Optional.empty();
      }
    }
    return Optional.of(new Swipe(direction, recentlyInactivatedPoints.size()));
  }

  private Optional<Direction> getDirection(float xExcess, float yExcess, float xDiff, float yDiff) {
    if (xExcess > 0 && (xExcess > yExcess)) {
      return Optional.of(xDiff < 0 ? Direction.LEFT : Direction.RIGHT);
    }
    if (yExcess > 0 && (yExcess > xExcess)) {
      return Optional.of(yDiff < 0 ? Direction.UP : Direction.DOWN);
    }
    return Optional.empty();
  }

  private boolean fingersTravelSameDirection(
      List<PointerWithHistory> recentlyInactivatedPoints,
      Function<PointerWithHistory, Float> directionProvider) {
    int signedAccumulation =
        recentlyInactivatedPoints.stream()
            .mapToInt(point -> Integer.signum(directionProvider.apply(point).intValue()))
            .sum();
    return Math.abs(signedAccumulation) == recentlyInactivatedPoints.size();
  }

  private double getMaximumDistanceMovedAmongInactivePointers() {
    return inactivePointers.values().stream()
        .mapToDouble(PointerWithHistory::distanceMoved)
        .max()
        .orElse(Double.MAX_VALUE);
  }

  private void clearPointerCollections() {
    activePointers.clear();
    inactivePointers.clear();
    closingChordIds.clear();
    nextChord.clear();
    nextRetiredKey = -1;
    isProcessed = false;
  }

  /**
   * Starts the next chord as a finger goes down at [point] and [eventTime], when the chord whose
   * fingers are down has begun to lift: some of its fingers lifted, all as taps, and none is held.
   * In accumulation mode, the finger must go down on the dot of one that lifted; the fingers that
   * went down after the chord's first lift then go with it to the next chord.
   */
  private void startNextChordIfOverlapping(PointF point, long eventTime) {
    if (!overlappingChords
        || isProcessed
        || !closingChordIds.isEmpty()
        || inactivePointers.isEmpty()
        || activePointers.isEmpty()
        || getMaximumDistanceMovedAmongInactivePointers() > tapMaxDistancePixels) {
      return;
    }
    for (PointerWithHistory pointer : activePointers.values()) {
      if (pointer.isHoldInProgress) {
        return;
      }
    }
    if (isAccumulationMode) {
      int dot = dotFinder == null ? 0 : dotFinder.dotAt(point);
      if (dot == 0
          || inactivePointers.values().stream()
              .noneMatch(pointer -> dotFinder.dotAt(pointer.pointCurrent) == dot)) {
        return;
      }
    }
    long firstLift =
        inactivePointers.values().stream()
            .mapToLong(pointer -> pointer.momentMadeInactive)
            .min()
            .getAsLong();
    for (PointerWithHistory pointer : activePointers.values()) {
      if (pointer.momentMadeInitial <= firstLift) {
        closingChordIds.add(pointer.pointerId);
      } else {
        nextChord.add(pointer);
      }
    }
    if (closingChordIds.isEmpty()) {
      // Every finger of the chord had lifted, while fingers of the next one were down.
      finishClosingChord(eventTime);
    }
  }

  /**
   * Types the swipe of [lifted], a finger that just lifted, on its own when the next gesture began
   * before it lifted: every other finger went down after [lifted] had moved further than a tap, and
   * hasn't moved further than a tap itself. Fast typists start the next chord or swipe before the
   * lift of a quick swipe is reported. Returns whether the swipe was typed and [lifted] forgotten.
   */
  private boolean finishSwipeBeforeNextGesture(@Nullable PointerWithHistory lifted) {
    if (lifted == null
        || isProcessed
        || lifted.isHoldInProgress
        || lifted.momentLeftTapArea < 0
        || activePointers.size() + inactivePointers.size() < 2) {
      return false;
    }
    for (PointerWithHistory pointer :
        Iterables.concat(activePointers.values(), inactivePointers.values())) {
      if (pointer != lifted
          && (pointer.isHoldInProgress
              || pointer.momentMadeInitial <= lifted.momentLeftTapArea
              || pointer.distanceMoved() > tapMaxDistancePixels)) {
        return false;
      }
    }
    Optional<Swipe> swipe = createSwipe(Optional.of(lifted), ImmutableList.of(lifted));
    if (swipe.isEmpty()) {
      return false;
    }
    inactivePointers.values().removeIf(pointer -> pointer == lifted);
    nextChord.remove(lifted);
    BrailleImeLog.d(TAG, "swipe before the next gesture is decided.");
    boolean processed =
        multitouchResultListener.detect(
            Optional.of(
                MultitouchResult.createSwipe(swipe.get(), ImmutableList.of(lifted.pointInitial))));
    BrailleImeLog.d(TAG, "swipe before the next gesture result: " + processed);
    return true;
  }

  /**
   * Types the chord whose last finger lifted at [eventTime] while the next chord is down, and
   * forgets its fingers, so that the next chord is decided on its own.
   */
  private void finishClosingChord(long eventTime) {
    BrailleImeLog.d(TAG, "overlapping chord is decided.");
    Range<Long> recentRange = new Range<>(eventTime - RECENCY_MAX_MS, eventTime);
    ImmutableList<PointerWithHistory> chord =
        inactivePointers.values().stream()
            .filter(pointer -> !nextChord.contains(pointer))
            .collect(toImmutableList());
    inactivePointers.values().removeIf(pointer -> !nextChord.contains(pointer));
    if (chord.stream().allMatch(pointer -> pointer.distanceMoved() <= tapMaxDistancePixels)) {
      ImmutableList<PointF> points =
          chord.stream()
              .filter(
                  pointer ->
                      isAccumulationMode || recentRange.contains(pointer.momentMadeInactive))
              .map(pointer -> pointer.pointCurrent)
              .collect(toImmutableList());
      if (!points.isEmpty()) {
        boolean processed =
            multitouchResultListener.detect(Optional.of(MultitouchResult.createTap(points)));
        BrailleImeLog.d(TAG, "overlapping tap result: " + processed);
      }
    }
    nextChord.clear();
  }

  private ImmutableList<PointF> getRecentlyInactivatedCurrentPoints(long eventTime) {
    Range<Long> recentRange = new Range<>(eventTime - RECENCY_MAX_MS, eventTime);
    return inactivePointers.values().stream()
        .filter(
            pointerWithHistory ->
                isAccumulationMode || recentRange.contains(pointerWithHistory.momentMadeInactive))
        .map(pointerWithHistory -> pointerWithHistory.pointCurrent)
        .collect(toImmutableList());
  }

  private ImmutableList<PointF> getRecentlyInactivatedInitialPoints(long eventTime) {
    Range<Long> recentRange = new Range<>(eventTime - RECENCY_MAX_MS, eventTime);
    return inactivePointers.values().stream()
        .filter(pointerWithHistory -> recentRange.contains(pointerWithHistory.momentMadeInactive))
        .map(pointerWithHistory -> pointerWithHistory.pointInitial)
        .collect(toImmutableList());
  }

  private ImmutableList<PointerWithHistory> getRecentlyInactivatedPointsHistory(long eventTime) {
    long now = eventTime;
    Range<Long> recentRange = new Range<>(now - RECENCY_MAX_MS, now);
    return inactivePointers.values().stream()
        .filter(pointerWithHistory -> recentRange.contains(pointerWithHistory.momentMadeInactive))
        .collect(toImmutableList());
  }

  private Optional<PointerWithHistory> getLastRecentlyInactivatedPointsHistory(long eventTime) {
    Range<Long> recentRange = new Range<>(eventTime - RECENCY_MAX_MS, eventTime);
    return inactivePointers.values().stream()
        .filter(pointerWithHistory -> recentRange.contains(pointerWithHistory.momentMadeInactive))
        .findFirst();
  }

  private ImmutableList<PointF> getHeldPoints() {
    return activePointers.values().stream()
        .filter(pointerWithHistory -> pointerWithHistory.isHoldInProgress)
        .map(pointerWithHistory -> pointerWithHistory.pointCurrent)
        .collect(toImmutableList());
  }

  private void transferPointerToInactive(int pointerId, long eventTime) {
    PointerWithHistory pointerWithHistory = activePointers.get(pointerId);
    if (pointerWithHistory != null) {
      pointerWithHistory.markReleased(eventTime);
      inactivePointers.put(pointerId, pointerWithHistory);
      activePointers.remove(pointerId);
    }
  }

  private static class Speed {
    final float x;
    final float y;

    private Speed(float x, float y) {
      this.x = x;
      this.y = y;
    }
  }

  private static class PointerWithHistory {
    final int pointerId;
    final PointF pointInitial;
    final PointF pointCurrent;
    long momentMadeInactive;
    final long momentMadeInitial;
    boolean isHoldInProgress;
    // Whether the finger lifted as part of a hold-and-swipe gesture that was decided.
    boolean isSwipeDecided;
    // When the finger first moved further than a tap may move, or -1 while it hasn't.
    long momentLeftTapArea = -1;

    private PointerWithHistory(int pointerId, PointF pointInitial, long initialEventTime) {
      this.pointerId = pointerId;
      this.pointInitial = new PointF(pointInitial.x, pointInitial.y);
      this.pointCurrent = new PointF(pointInitial.x, pointInitial.y);
      momentMadeInitial = initialEventTime;
    }

    private void markReleased(long eventTime) {
      this.momentMadeInactive = eventTime;
    }

    private void updateCurrentPoint(int x, int y) {
      pointCurrent.x = x;
      pointCurrent.y = y;
    }

    private double distanceMoved() {
      return Utils.distance(pointCurrent, pointInitial);
    }

    private Speed computeSpeed() {
      double pointerDurationInSeconds = pointerDurationInMillis() / 1000.0;
      try {
        return new Speed(
            (float) Math.abs(displacementX() / pointerDurationInSeconds),
            (float) Math.abs(displacementY() / pointerDurationInSeconds));
      } catch (ArithmeticException exception) {
        BrailleImeLog.e(
            TAG, "Divided by zero: pointerDurationInSeconds = " + pointerDurationInSeconds);
        return new Speed(0, 0);
      }
    }

    private float displacementX() {
      return pointCurrent.x - pointInitial.x;
    }

    private float displacementY() {
      return pointCurrent.y - pointInitial.y;
    }

    private long pointerDurationInMillis() {
      return momentMadeInactive - momentMadeInitial;
    }
  }

  @VisibleForTesting
  void testing_set_holdDurationMinMillis(int holdDurationMinMillis) {
    this.longHoldDurationMinMillis = holdDurationMinMillis;
  }

  @VisibleForTesting
  void testing_set_tapMaxDistancePixels(int tapMaxDistancePixels) {
    this.tapMaxDistancePixels = tapMaxDistancePixels;
  }

  @VisibleForTesting
  void testing_set_swipeMinDistance(int swipeMinDistancePixels) {
    this.swipeMinDistancePixels = swipeMinDistancePixels;
  }

  @VisibleForTesting
  void testing_set_swipeMinSpeedPixelsPerSecond(int swipeMinSpeedPixelsPerSecond) {
    this.swipeMinSpeedPixelsPerSecond = swipeMinSpeedPixelsPerSecond;
  }
}
