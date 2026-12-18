/*
 * Copyright (C) 2021 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.utils.gestures;

import static android.util.Log.VERBOSE;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureUtils.MM_PER_CM;

import android.content.Context;
import android.graphics.PointF;
import android.os.Build;
import android.os.Handler;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import androidx.annotation.RequiresApi;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.R;
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GestureConfigProvider;
import java.util.ArrayList;
import java.util.List;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * This class is responsible for matching one-finger swipe gestures. Each instance matches one swipe
 * gesture. A swipe is specified as a series of one to three directions e.g. left, left and up, etc.
 * A swipe in three directions is SandFly's own, and is matched only while it has an action.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
class Swipe extends GestureMatcher {

  // Direction constants.
  public static final int NONE = -1;
  public static final int LEFT = 0;
  public static final int RIGHT = 1;
  public static final int UP = 2;
  public static final int DOWN = 3;
  // This is the calculated movement threshold used track if the user is still
  // moving their finger.
  private final float gestureDetectionThresholdPixels;

  // Buffer for storing points for gesture detection.
  private final ArrayList<PointF> strokeBuffer = new ArrayList<>(100);

  // Constants for sampling motion event points.
  // We sample based on a minimum distance between points, primarily to improve accuracy by
  // reducing noisy minor changes in direction.
  private static final float MIN_CM_BETWEEN_SAMPLES = 0.25f;
  private final int[] directions;
  private float baseX;
  private float baseY;
  private long baseTime;
  private float previousGestureX;
  private float previousGestureY;
  private final float minPixelsBetweenSamplesX;
  private final float minPixelsBetweenSamplesY;
  // Time threshold in millisecond to determine if an interaction is a gesture or not.
  private final int maxStartThreshold;
  // Time threshold in millisecond to determine if a gesture should be cancelled.
  private final int maxContinueThreshold;
  // The minimum distance the finger must travel before we evaluate the initial direction of the
  // swipe.
  // Anything less is still considered a touch.
  private final int touchSlop;

  // Constants for separating gesture segments
  private static final float ANGLE_THRESHOLD = 0.0f;
  private final boolean invalidSwipeGestureEarlyDetection;

  // The swipe and hold version of this swipe, reported when the finger has rested at the end of
  // the stroke for the hold time, or 0 if there is none.
  private final int holdGestureId;
  private final GestureConfigProvider configProvider;
  // Whether the swipe and hold has an action in this touch. Without one, a rest is handled as
  // before: a long rest cancels the swipe.
  private boolean holdAssigned;
  // Whether this one-direction swipe runs once it has moved the gesture confirm distance, before
  // the finger lifts. Decided when the finger goes down, from the actions gestures have then.
  private boolean runsBeforeLift;
  // When the finger went down. A swipe that runs before the lift waits until a second finger can
  // no longer land for a two-finger swipe.
  private long downTime;
  private final int secondFingerTimeoutMs = GestureConfiguration.multiFingerSwipeFingerTimeoutMs(2);
  // Where the finger last moved beyond the touch slop, and when.
  private float restX;
  private float restY;
  private long restStartTime;
  // Whether a rest after a matching stroke has outlasted the time a swipe may pause.
  private boolean resting;
  // With swipe and hold after lifting, whether the finger rested for the hold time at the end of a
  // matching stroke and then moved on: the lift reports the swipe and hold wherever it lifts.
  private boolean heldUntilLift;
  // Reports the swipe and hold when the finger has rested for the hold time without lifting.
  private final Handler handler;
  private final Runnable holdTimeout = this::onHoldTimeout;
  // Whether the hold timer is posted. It is posted once, and posted again when it fires before the
  // end of a rest that started later, rather than on every move.
  private boolean holdPending;
  // The rest the hold timer is for, and when it ends, in uptime ms.
  private long holdRestStartTime;
  private long holdDeadline;
  // A copy of a move of this touch, taken once, for the event the swipe and hold is reported with.
  private @Nullable MotionEvent holdTemplate;
  // Where and when the finger last moved while the hold timer is pending, and the move's event ID.
  private float holdX;
  private float holdY;
  private long holdEventTime;
  private @Nullable EventId holdEventId;

  Swipe(
      Context context,
      int direction,
      int gesture,
      GestureMatcher.StateChangeListener listener,
      GestureConfigProvider configProvider,
      GestureMatcher.AnalyticsEventLogger logger) {
    this(context, new int[] {direction}, gesture, listener, configProvider, logger);
  }

  Swipe(
      Context context,
      int direction1,
      int direction2,
      int gesture,
      GestureMatcher.StateChangeListener listener,
      GestureConfigProvider configProvider,
      GestureMatcher.AnalyticsEventLogger logger) {
    this(context, new int[] {direction1, direction2}, gesture, listener, configProvider, logger);
  }

  Swipe(
      Context context,
      int direction1,
      int direction2,
      int direction3,
      int gesture,
      GestureMatcher.StateChangeListener listener,
      GestureConfigProvider configProvider,
      GestureMatcher.AnalyticsEventLogger logger) {
    this(
        context,
        new int[] {direction1, direction2, direction3},
        gesture,
        listener,
        configProvider,
        logger);
  }

  private Swipe(
      Context context,
      int[] directions,
      int gesture,
      GestureMatcher.StateChangeListener listener,
      GestureConfigProvider configProvider,
      GestureMatcher.AnalyticsEventLogger logger) {
    this(
        context,
        directions,
        gesture,
        new Handler(context.getMainLooper()),
        listener,
        configProvider,
        logger);
  }

  private Swipe(
      Context context,
      int[] directions,
      int gesture,
      Handler handler,
      GestureMatcher.StateChangeListener listener,
      GestureConfigProvider configProvider,
      GestureMatcher.AnalyticsEventLogger logger) {
    super(gesture, handler, listener, logger);
    this.handler = handler;
    float gestureConfirmDistanceCm =
        context.getResources().getFloat(R.dimen.config_gesture_confirm_distance_cm);
    int maxTimeToStartSwipeMsPerCm =
        context.getResources().getInteger(R.integer.config_max_time_to_start_swipe_ms_per_cm);
    int maxTimeToContinueSwipeMsPerCm =
        context.getResources().getInteger(R.integer.config_max_time_to_continue_swipe_ms_per_cm);
    invalidSwipeGestureEarlyDetection = configProvider.invalidSwipeGestureEarlyDetection();
    this.configProvider = configProvider;
    holdGestureId = GestureManifold.swipeAndHoldOf(gesture);
    maxStartThreshold = (int) (maxTimeToStartSwipeMsPerCm * gestureConfirmDistanceCm);
    maxContinueThreshold =
        // The tolerance of gesture time was actually greater than this value. Considering the
        // swiping
        // distance in large screen devices (such as Tablet) could be quite long, and the value
        // doesn't affect the detection time, we increase the value.
        invalidSwipeGestureEarlyDetection
            ? ((int) ((maxTimeToContinueSwipeMsPerCm * gestureConfirmDistanceCm) * 3))
            : (int) (maxTimeToContinueSwipeMsPerCm * gestureConfirmDistanceCm);

    this.directions = directions;
    DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
    gestureDetectionThresholdPixels =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_MM, MM_PER_CM, displayMetrics)
            * gestureConfirmDistanceCm;
    // Calculate minimum gesture velocity
    final float pixelsPerCmX = displayMetrics.xdpi / 2.54f;
    final float pixelsPerCmY = displayMetrics.ydpi / 2.54f;
    minPixelsBetweenSamplesX = MIN_CM_BETWEEN_SAMPLES * pixelsPerCmX;
    minPixelsBetweenSamplesY = MIN_CM_BETWEEN_SAMPLES * pixelsPerCmY;
    touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    clear();
  }

  @Override
  public void clear() {
    baseX = Float.NaN;
    baseY = Float.NaN;
    baseTime = 0;
    previousGestureX = Float.NaN;
    previousGestureY = Float.NaN;
    holdAssigned = false;
    runsBeforeLift = false;
    restX = Float.NaN;
    restY = Float.NaN;
    restStartTime = 0;
    resting = false;
    heldUntilLift = false;
    cancelHoldTimeout();
    strokeBuffer.clear();
    super.clear();
  }

  @Override
  protected void onDown(EventId eventId, MotionEvent event) {
    if (Float.isNaN(baseX) && Float.isNaN(baseY)) {
      if (directions.length > 2 && !configProvider.isGestureAssigned(getGestureId())) {
        // Nothing to run, so the touch is matched as before.
        cancelGesture(event, /* notify= */ false);
        return;
      }
      baseX = event.getX();
      baseY = event.getY();
      baseTime = event.getEventTime();
      downTime = baseTime;
      previousGestureX = baseX;
      previousGestureY = baseY;
      holdAssigned = holdGestureId != 0 && configProvider.isGestureAssigned(holdGestureId);
      // A swipe and hold needs the rest at the end, and a back-and-forth or angle gesture the turn,
      // so a swipe that one of them with an action starts with still waits for the lift.
      runsBeforeLift =
          directions.length == 1
              && GestureConfiguration.runsBeforeLift(
                  getGestureId(),
                  GestureConfiguration.swipesBeforeLift(),
                  configProvider.swipesBeforeLiftWhenNothingFollows(),
                  configProvider::isGestureAssigned);
      restX = baseX;
      restY = baseY;
      restStartTime = baseTime;
    }
    // Otherwise do nothing because this event doesn't make sense in the middle of a gesture.
  }

  @Override
  protected void onMove(EventId eventId, MotionEvent event) {
    if (heldUntilLift) {
      return;
    }
    if (holdAssigned
        && getState() == STATE_GESTURE_STARTED
        && configProvider.swipeHoldRunsOnLift(holdGestureId)
        && leavesRestAfterHold(event)) {
      // The swipe and hold is made: moving on before the lift is no other gesture and explores
      // nothing, as with the command run at the end of the hold time.
      gestureMotionEventLog(VERBOSE, "Held, waiting for the lift.");
      heldUntilLift = true;
      return;
    }
    trackMove(eventId, event);
    // With swipe and hold after lifting, the lift reports it; see onUp.
    if (holdAssigned
        && getState() == STATE_GESTURE_STARTED
        && !configProvider.swipeHoldRunsOnLift(holdGestureId)) {
      noteHoldMove(eventId, event);
    } else {
      cancelHoldTimeout();
    }
  }

  /**
   * Whether {@code event} moves the finger on from a rest that lasted the hold time at the end of a
   * stroke matching this swipe.
   */
  private boolean leavesRestAfterHold(MotionEvent event) {
    return Math.hypot(event.getX() - restX, event.getY() - restY) >= touchSlop
        && event.getEventTime() - restStartTime >= GestureConfiguration.getSwipeHoldTimeMs()
        && strokeMatches(strokeWith(restX, restY));
  }

  private void trackMove(EventId eventId, MotionEvent event) {
    final float x = event.getX();
    final float y = event.getY();
    final long time = event.getEventTime();
    final float dX = Math.abs(x - previousGestureX);
    final float dY = Math.abs(y - previousGestureY);
    final double moveDelta = Math.hypot(Math.abs(x - baseX), Math.abs(y - baseY));
    final long timeDelta = time - baseTime;
    if (holdAssigned && Math.hypot(x - restX, y - restY) >= touchSlop) {
      if (resting) {
        // Moving on after a long rest is no longer this swipe, as before.
        cancelGesture(event);
        return;
      }
      restX = x;
      restY = y;
      restStartTime = time;
    }
    gestureMotionEventLog(
        VERBOSE,
        "moveDelta: %g,  mGestureDetectionThreshold: %g",
        moveDelta,
        gestureDetectionThresholdPixels);
    if (getState() == STATE_CLEAR) {
      if (moveDelta < touchSlop) {
        // This still counts as a touch not a swipe.
        return;
      } else if (strokeBuffer.isEmpty()) {
        // First, make sure the pointer is going in the right direction.
        int direction = toDirection(x - baseX, y - baseY);
        // Swipes run before the lift leave no time for a second direction.
        if (direction != directions[0]
            || (directions.length > 1 && GestureConfiguration.swipesBeforeLift())) {
          cancelGesture(event);
          return;
        }
        // This is confirmed to be some kind of swipe so start tracking points.
        strokeBuffer.add(new PointF(baseX, baseY));
        // A swipe that starts slowly hasn't reached the detection distance when the touch
        // exploration timer fires. Ask for the timer to wait while this one can still start.
        processGesture(eventId, event);
      }
    }
    if (moveDelta > gestureDetectionThresholdPixels) {
      if (invalidSwipeGestureEarlyDetection && timeDelta > maxContinueThreshold) {
        cancelGesture(event);
        return;
      }
      if (!invalidSwipeGestureEarlyDetection || (getState() == STATE_CLEAR)) {
        // This is a gesture, not touch exploration.
        baseX = x;
        baseY = y;
        baseTime = time;
        startGesture(event);
      }
    } else if (getState() == STATE_CLEAR
        && timeDelta > GestureConfiguration.scaleSwipeStartThresholdMs(maxStartThreshold)) {
        cancelGesture(event);
        return;
    } else if (getState() == STATE_GESTURE_STARTED && (timeDelta > maxContinueThreshold)) {
      // A rest at the end of a matching stroke waits for the hold timer.
      if (holdAssigned && (resting || (resting = strokeMatches(strokeWith(x, y))))) {
        return;
      }
      cancelGesture(event);
      return;
    }

    if (dX >= minPixelsBetweenSamplesX || dY >= minPixelsBetweenSamplesY) {
      // At this point gesture detection has started and we are sampling points.
      previousGestureX = x;
      previousGestureY = y;
      strokeBuffer.add(new PointF(x, y));
    }
    // Before the second finger's time is up, the next move checks again.
    if (runsBeforeLift
        && getState() == STATE_GESTURE_STARTED
        && time - downTime >= secondFingerTimeoutMs
        && !configProvider.holdsSwipeUntilLift()
        && strokeMatches(strokeWith(x, y))) {
      gestureMotionEventLog(VERBOSE, "Completed before the lift.");
      completeGesture(eventId, event);
    }
  }

  @Override
  protected void onUp(EventId eventId, MotionEvent event) {
    cancelHoldTimeout();
    switch (getState()) {
      case STATE_GESTURE_STARTED -> {}
      case STATE_CLEAR -> {
        // For Swipe gestures, this is the very last motion event. When any of the swipe gesture
        // detectors matches, the others will enter the clear state. We should not Cancel the
        // detector again for the Up event, or it cannot detect new gesture immediately.
        // On the other hand, if we don't do clear(), the followed onDown event will credit the last
        // stroke data, which caused miss-identified gesture.
        clear();
        return;
      }
      default -> {
        cancelGesture(event);
        return;
      }
    }

    if (heldUntilLift) {
      gestureMotionEventLog(VERBOSE, "Completed with a hold.");
      completeGestureAs(holdGestureId, eventId, event);
      return;
    }
    final float x = event.getX();
    final float y = event.getY();
    final float dX = Math.abs(x - previousGestureX);
    final float dY = Math.abs(y - previousGestureY);
    if (dX >= minPixelsBetweenSamplesX || dY >= minPixelsBetweenSamplesY) {
      strokeBuffer.add(new PointF(x, y));
    }
    if (restedBeforeLift(event) && strokeMatches(strokeBuffer)) {
      gestureMotionEventLog(VERBOSE, "Completed with a hold.");
      completeGestureAs(holdGestureId, eventId, event);
      return;
    }
    recognizeGesture(eventId, event);
  }

  /** Whether the finger rested where it lifts for the hold time, with the hold assigned. */
  private boolean restedBeforeLift(MotionEvent up) {
    return holdAssigned
        && Math.hypot(up.getX() - restX, up.getY() - restY) < touchSlop
        && up.getEventTime() - restStartTime >= GestureConfiguration.getSwipeHoldTimeMs();
  }

  /**
   * Reports the swipe and hold once the finger has stayed where it last moved to for the hold time,
   * whether or not it sends further moves. Notes the move, and posts the hold timer when the rest
   * started with this move and the timer isn't posted yet.
   */
  private void noteHoldMove(EventId eventId, MotionEvent event) {
    holdX = event.getX();
    holdY = event.getY();
    holdEventTime = event.getEventTime();
    holdEventId = eventId;
    if (holdTemplate == null) {
      holdTemplate = MotionEvent.obtain(event);
    }
    if (holdPending && restStartTime == holdRestStartTime) {
      return;
    }
    holdRestStartTime = restStartTime;
    holdDeadline =
        SystemClock.uptimeMillis()
            + Math.max(0, restStartTime + GestureConfiguration.getSwipeHoldTimeMs() - holdEventTime);
    if (!holdPending) {
      holdPending = true;
      handler.postAtTime(holdTimeout, holdDeadline);
    }
  }

  private void cancelHoldTimeout() {
    handler.removeCallbacks(holdTimeout);
    holdPending = false;
    if (holdTemplate != null) {
      holdTemplate.recycle();
      holdTemplate = null;
    }
    holdEventId = null;
  }

  private void onHoldTimeout() {
    holdPending = false;
    // The finger moved on and rested again since the timer was posted.
    if (SystemClock.uptimeMillis() < holdDeadline) {
      holdPending = true;
      handler.postAtTime(holdTimeout, holdDeadline);
      return;
    }
    MotionEvent template = holdTemplate;
    EventId eventId = holdEventId;
    holdEventId = null;
    if (template == null) {
      return;
    }
    if (getState() == STATE_GESTURE_STARTED && strokeMatches(strokeWith(holdX, holdY))) {
      gestureMotionEventLog(VERBOSE, "Completed with a hold before the lift.");
      MotionEvent event = latestHoldMove(template);
      completeGestureAs(holdGestureId, eventId, event);
      event.recycle();
    }
  }

  /** The last move noted for the hold timer, made from {@code template}, a move of this touch. */
  private MotionEvent latestHoldMove(MotionEvent template) {
    int count = template.getPointerCount();
    MotionEvent.PointerProperties[] properties = new MotionEvent.PointerProperties[count];
    MotionEvent.PointerCoords[] coords = new MotionEvent.PointerCoords[count];
    for (int i = 0; i < count; i++) {
      properties[i] = new MotionEvent.PointerProperties();
      template.getPointerProperties(i, properties[i]);
      coords[i] = new MotionEvent.PointerCoords();
      template.getPointerCoords(i, coords[i]);
    }
    coords[0].x = holdX;
    coords[0].y = holdY;
    return MotionEvent.obtain(
        template.getDownTime(),
        holdEventTime,
        template.getAction(),
        count,
        properties,
        coords,
        template.getMetaState(),
        template.getButtonState(),
        template.getXPrecision(),
        template.getYPrecision(),
        template.getDeviceId(),
        template.getEdgeFlags(),
        template.getSource(),
        template.getFlags());
  }

  /**
   * The stroke so far, ending at ({@code x}, {@code y}) when that is a sample apart from the last
   * point, as the lift samples it.
   */
  private ArrayList<PointF> strokeWith(float x, float y) {
    ArrayList<PointF> stroke = new ArrayList<>(strokeBuffer);
    if (Math.abs(x - previousGestureX) >= minPixelsBetweenSamplesX
        || Math.abs(y - previousGestureY) >= minPixelsBetweenSamplesY) {
      stroke.add(new PointF(x, y));
    }
    return stroke;
  }

  @Override
  protected void onPointerDown(EventId eventId, MotionEvent event) {
    cancelGesture(event);
  }

  @Override
  protected void onPointerUp(EventId eventId, MotionEvent event) {
    cancelGesture(event);
  }

  /**
   * Looks at the sequence of motions in mStrokeBuffer, classifies the gesture, then calls Listener
   * callbacks for success or failure.
   *
   * @param event The raw motion event to pass to the listener callbacks.
   */
  private void recognizeGesture(EventId eventId, MotionEvent event) {
    if (strokeMatches(strokeBuffer)) {
      gestureMotionEventLog(VERBOSE, "Completed.");
      completeGesture(eventId, event);
    } else {
      cancelGesture(event);
    }
  }

  /** Whether the sampled points of {@code stroke} follow this swipe's directions. */
  private boolean strokeMatches(ArrayList<PointF> stroke) {
    if (stroke.size() < 2) {
      return false;
    }
    ArrayList<PointF> path = segments(stroke);
    gestureMotionEventLog(VERBOSE, "path = %s", path);
    return pathMatches(path);
  }

  /**
   * Splits the sampled points of {@code stroke}, at least two, into line segments where the
   * direction changes by about 90 degrees. Returns the points where the segments start, and the
   * last point.
   */
  static ArrayList<PointF> segments(List<PointF> stroke) {
    // Look at mStrokeBuffer and extract 2 line segments, delimited by near-perpendicular
    // direction change.
    // Method: for each sampled motion event, check the angle of the most recent motion vector
    // versus the preceding motion vector, and segment the line if the angle is about
    // 90 degrees.

    ArrayList<PointF> path = new ArrayList<>();
    PointF lastDelimiter = stroke.get(0);
    path.add(lastDelimiter);

    float dX = 0; // Sum of unit vectors from last delimiter to each following point
    float dY = 0;
    int count = 0; // Number of points since last delimiter
    float length = 0; // Vector length from delimiter to most recent point

    PointF next = null;
    for (int i = 1; i < stroke.size(); ++i) {
      next = stroke.get(i);
      if (count > 0) {
        // Average of unit vectors from delimiter to following points
        float currentDX = dX / count;
        float currentDY = dY / count;

        // newDelimiter is a possible new delimiter, based on a vector with length from
        // the last delimiter to the previous point, but in the direction of the average
        // unit vector from delimiter to previous points.
        // Using the averaged vector has the effect of "squaring off the curve",
        // creating a sharper angle between the last motion and the preceding motion from
        // the delimiter. In turn, this sharper angle achieves the splitting threshold
        // even in a gentle curve.
        PointF newDelimiter =
            new PointF(length * currentDX + lastDelimiter.x, length * currentDY + lastDelimiter.y);

        // Unit vector from newDelimiter to the most recent point
        float nextDX = next.x - newDelimiter.x;
        float nextDY = next.y - newDelimiter.y;
        float nextLength = (float) Math.hypot(nextDX, nextDY);
        nextDX = nextDX / nextLength;
        nextDY = nextDY / nextLength;

        // Compare the initial motion direction to the most recent motion direction,
        // and segment the line if direction has changed by about 90 degrees.
        float dot = currentDX * nextDX + currentDY * nextDY;
        if (dot < ANGLE_THRESHOLD) {
          path.add(newDelimiter);
          lastDelimiter = newDelimiter;
          dX = 0;
          dY = 0;
          count = 0;
        }
      }

      // Vector from last delimiter to most recent point
      float currentDX = next.x - lastDelimiter.x;
      float currentDY = next.y - lastDelimiter.y;
      length = (float) Math.hypot(currentDX, currentDY);

      // Increment sum of unit vectors from delimiter to each following point
      count = count + 1;
      dX = dX + currentDX / length;
      dY = dY + currentDY / length;
    }

    path.add(next);
    return path;
  }

  /**
   * Classifies a pair of line segments, by direction.
   *
   * @param path A sequence of motion line segments derived from the motion points of a stroke.
   */
  private boolean pathMatches(ArrayList<PointF> path) {
    if (path.size() != directions.length + 1) {
      return false;
    }
    for (int i = 0; i < path.size() - 1; ++i) {
      PointF start = path.get(i);
      PointF end = path.get(i + 1);

      float dX = end.x - start.x;
      float dY = end.y - start.y;
      int direction = toDirection(dX, dY);
      if (direction != directions[i]) {
        gestureMotionEventLog(
            VERBOSE,
            "Found direction %s  when expecting %s",
            directionToString(direction),
            directionToString(directions[i]));
        return false;
      }
    }
    return true;
  }

  private static int toDirection(float dX, float dY) {
    if (Math.abs(dX) > Math.abs(dY)) {
      // Horizontal
      return (dX < 0) ? LEFT : RIGHT;
    } else {
      // Vertical
      return (dY < 0) ? UP : DOWN;
    }
  }

  public static String directionToString(int direction) {
    return switch (direction) {
      case LEFT -> "left";
      case RIGHT -> "right";
      case UP -> "up";
      case DOWN -> "down";
      default -> "Unknown Direction";
    };
  }

  @Override
  protected String getGestureName() {
    StringBuilder builder = new StringBuilder();
    builder.append("Swipe ").append(directionToString(directions[0]));
    for (int i = 1; i < directions.length; ++i) {
      builder.append(" and ").append(directionToString(directions[i]));
    }
    return builder.toString();
  }

  @Override
  public String toString() {
    StringBuilder builder = new StringBuilder(super.toString());
    if (getState() != STATE_GESTURE_CANCELED) {
      builder
          .append(", mBaseX: ")
          .append(baseX)
          .append(", mBaseY: ")
          .append(baseY)
          .append(", mGestureDetectionThreshold:")
          .append(gestureDetectionThresholdPixels)
          .append(", mMinPixelsBetweenSamplesX:")
          .append(minPixelsBetweenSamplesX)
          .append(", mMinPixelsBetweenSamplesY:")
          .append(minPixelsBetweenSamplesY);
    }
    return builder.toString();
  }
}
