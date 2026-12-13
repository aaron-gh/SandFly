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

package io.github.aaron_gh.sandfly.utils.gestures;

import android.accessibilityservice.AccessibilityService;

/**
 * The gesture IDs of hold gestures, such as {@link GestureManifold#GESTURE_HOLD_1_FINGER_SWIPE_RIGHT}:
 * one finger held on the screen, then a gesture with one to three other fingers. Only SandFly's own
 * gesture detection, from Android 13, reports them.
 *
 * <p>For each number of fingers, from {@link GestureManifold#GESTURE_HOLD_1_FINGER_TAP} down: the
 * single, double and triple tap, then the swipes in the order of {@link #SWIPES}. The edge swipes and
 * the corner taps follow.
 */
public final class HoldGestureIds {

  private HoldGestureIds() {}

  /** The most fingers that can tap or swipe while one finger holds. */
  public static final int MAX_FINGERS = 3;

  /** The most taps of a tap gesture. */
  public static final int MAX_TAPS = 3;

  /**
   * The swipes of hold gestures, as one-finger swipes: one direction, back-and-forth, then angle.
   */
  public static final int[] SWIPES = {
    AccessibilityService.GESTURE_SWIPE_UP,
    AccessibilityService.GESTURE_SWIPE_DOWN,
    AccessibilityService.GESTURE_SWIPE_LEFT,
    AccessibilityService.GESTURE_SWIPE_RIGHT,
    AccessibilityService.GESTURE_SWIPE_UP_AND_DOWN,
    AccessibilityService.GESTURE_SWIPE_DOWN_AND_UP,
    AccessibilityService.GESTURE_SWIPE_LEFT_AND_RIGHT,
    AccessibilityService.GESTURE_SWIPE_RIGHT_AND_LEFT,
    AccessibilityService.GESTURE_SWIPE_UP_AND_LEFT,
    AccessibilityService.GESTURE_SWIPE_UP_AND_RIGHT,
    AccessibilityService.GESTURE_SWIPE_DOWN_AND_LEFT,
    AccessibilityService.GESTURE_SWIPE_DOWN_AND_RIGHT,
    AccessibilityService.GESTURE_SWIPE_LEFT_AND_UP,
    AccessibilityService.GESTURE_SWIPE_LEFT_AND_DOWN,
    AccessibilityService.GESTURE_SWIPE_RIGHT_AND_UP,
    AccessibilityService.GESTURE_SWIPE_RIGHT_AND_DOWN
  };

  private static final int PER_FINGER_COUNT = MAX_TAPS + SWIPES.length;

  /** The edges of the screen and the corners, for the edge swipes and corner taps. */
  public static final int TOP = 0;

  public static final int BOTTOM = 1;
  public static final int LEFT = 2;
  public static final int RIGHT = 3;

  public static final int TOP_LEFT = 0;
  public static final int TOP_RIGHT = 1;
  public static final int BOTTOM_LEFT = 2;
  public static final int BOTTOM_RIGHT = 3;

  /** Returns every hold gesture. */
  public static int[] all() {
    int count =
        GestureManifold.GESTURE_HOLD_1_FINGER_TAP
            - GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TRIPLE_TAP
            + 1;
    int[] gestures = new int[count];
    for (int i = 0; i < count; i++) {
      gestures[i] = GestureManifold.GESTURE_HOLD_1_FINGER_TAP - i;
    }
    return gestures;
  }

  /** Returns whether {@code gestureId} is a hold gesture. */
  public static boolean isHoldGesture(int gestureId) {
    return gestureId <= GestureManifold.GESTURE_HOLD_1_FINGER_TAP
        && gestureId >= GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TRIPLE_TAP;
  }

  /** Returns the hold gesture of {@code taps} taps with {@code fingers} fingers, or 0 for none. */
  public static int tap(int fingers, int taps) {
    if (fingers < 1 || fingers > MAX_FINGERS || taps < 1 || taps > MAX_TAPS) {
      return 0;
    }
    return GestureManifold.GESTURE_HOLD_1_FINGER_TAP - (fingers - 1) * PER_FINGER_COUNT - (taps - 1);
  }

  /**
   * Returns the hold gesture of the one-finger swipe {@code swipeGestureId} made with {@code
   * fingers} fingers, or 0 for none.
   */
  public static int swipe(int fingers, int swipeGestureId) {
    if (fingers < 1 || fingers > MAX_FINGERS) {
      return 0;
    }
    for (int i = 0; i < SWIPES.length; i++) {
      if (SWIPES[i] == swipeGestureId) {
        return GestureManifold.GESTURE_HOLD_1_FINGER_TAP
            - (fingers - 1) * PER_FINGER_COUNT
            - MAX_TAPS
            - i;
      }
    }
    return 0;
  }

  /** Returns the hold gesture that slides one finger in from {@code edge}. */
  public static int edgeSwipeIn(int edge) {
    return switch (edge) {
      case TOP -> GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_FROM_TOP;
      case BOTTOM -> GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_FROM_BOTTOM;
      case LEFT -> GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_FROM_LEFT;
      case RIGHT -> GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_FROM_RIGHT;
      default -> 0;
    };
  }

  /**
   * Returns the hold gesture that slides one finger along {@code edge} in the direction of the
   * one-finger swipe {@code swipeGestureId}, or 0 when it doesn't run along that edge.
   */
  public static int edgeSwipeAlong(int edge, int swipeGestureId) {
    boolean up = swipeGestureId == AccessibilityService.GESTURE_SWIPE_UP;
    boolean down = swipeGestureId == AccessibilityService.GESTURE_SWIPE_DOWN;
    boolean left = swipeGestureId == AccessibilityService.GESTURE_SWIPE_LEFT;
    boolean right = swipeGestureId == AccessibilityService.GESTURE_SWIPE_RIGHT;
    return switch (edge) {
      case LEFT ->
          up
              ? GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_LEFT
              : down ? GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_LEFT : 0;
      case RIGHT ->
          up
              ? GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_RIGHT
              : down ? GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_RIGHT : 0;
      case TOP ->
          left
              ? GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_TOP
              : right ? GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_TOP : 0;
      case BOTTOM ->
          left
              ? GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_BOTTOM
              : right ? GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_BOTTOM : 0;
      default -> 0;
    };
  }

  /** Returns the hold gesture of {@code taps} one-finger taps in {@code corner}, or 0 for none. */
  public static int cornerTap(int corner, int taps) {
    if (corner < TOP_LEFT || corner > BOTTOM_RIGHT || taps < 1 || taps > MAX_TAPS) {
      return 0;
    }
    return GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TAP - corner * MAX_TAPS - (taps - 1);
  }
}
