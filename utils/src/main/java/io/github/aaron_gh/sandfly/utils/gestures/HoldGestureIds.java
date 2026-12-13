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
 * single, double and triple tap, then the swipes in the order of {@link #SWIPES}. The edge swipes,
 * the corner taps and the two-finger rotations follow. These are the gestures with the finger held
 * anywhere. Each has a copy for the finger held in each half and quarter of the screen, the zones
 * from {@link #TOP_HALF} to {@link #BOTTOM_RIGHT_QUARTER}, numbered down from {@link
 * #ZONED_BASE} in blocks of {@link #ZONE_BLOCK}, in the same order.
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

  /** Where the finger is held: anywhere, or in a half or quarter of the screen. */
  public static final int ANYWHERE = 0;

  public static final int TOP_HALF = 1;
  public static final int BOTTOM_HALF = 2;
  public static final int LEFT_HALF = 3;
  public static final int RIGHT_HALF = 4;
  public static final int TOP_LEFT_QUARTER = 5;
  public static final int TOP_RIGHT_QUARTER = 6;
  public static final int BOTTOM_LEFT_QUARTER = 7;
  public static final int BOTTOM_RIGHT_QUARTER = 8;
  public static final int ZONES = 8;

  private static final int FIRST = GestureManifold.GESTURE_HOLD_1_FINGER_TAP;
  private static final int LAST = GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE;

  /** The number of hold gestures with the finger held anywhere. */
  public static final int PER_ZONE = FIRST - LAST + 1;

  private static final int ZONED_BASE = -1400;
  private static final int ZONE_BLOCK = 100;

  public static final int TOP_LEFT = 0;
  public static final int TOP_RIGHT = 1;
  public static final int BOTTOM_LEFT = 2;
  public static final int BOTTOM_RIGHT = 3;

  /** Returns every hold gesture, with the finger held anywhere and in each zone. */
  public static int[] all() {
    int[] gestures = new int[PER_ZONE * (ZONES + 1)];
    for (int zone = ANYWHERE; zone <= ZONES; zone++) {
      for (int i = 0; i < PER_ZONE; i++) {
        gestures[zone * PER_ZONE + i] = inZone(zone, FIRST - i);
      }
    }
    return gestures;
  }

  /** Returns whether {@code gestureId} is a hold gesture. */
  public static boolean isHoldGesture(int gestureId) {
    return (gestureId <= FIRST && gestureId >= LAST) || zonedIndex(gestureId) >= 0;
  }

  /**
   * Returns the hold gesture {@code anywhereGestureId}, with the finger held anywhere, with the
   * finger held in {@code zone} instead, or 0 when {@code anywhereGestureId} is no such gesture.
   */
  public static int inZone(int zone, int anywhereGestureId) {
    if (anywhereGestureId > FIRST || anywhereGestureId < LAST || zone < ANYWHERE || zone > ZONES) {
      return 0;
    }
    if (zone == ANYWHERE) {
      return anywhereGestureId;
    }
    return ZONED_BASE - (zone - 1) * ZONE_BLOCK - (FIRST - anywhereGestureId);
  }

  /**
   * Returns the place of the hold gesture {@code gestureId} with the finger held in a zone among
   * all of them, from 0 for the first gesture of {@link #TOP_HALF}, or -1 for every other gesture.
   */
  public static int zonedIndex(int gestureId) {
    int offset = ZONED_BASE - gestureId;
    if (offset < 0) {
      return -1;
    }
    int zoneIndex = offset / ZONE_BLOCK;
    int index = offset % ZONE_BLOCK;
    if (zoneIndex >= ZONES || index >= PER_ZONE) {
      return -1;
    }
    return zoneIndex * PER_ZONE + index;
  }

  /** Returns the zone of the hold gesture {@code gestureId}, or {@link #ANYWHERE}. */
  public static int zoneOf(int gestureId) {
    int index = zonedIndex(gestureId);
    return index < 0 ? ANYWHERE : index / PER_ZONE + 1;
  }

  /** Returns the hold gesture {@code gestureId} with the finger held anywhere. */
  public static int anywhereOf(int gestureId) {
    int index = zonedIndex(gestureId);
    return index < 0 ? gestureId : FIRST - index % PER_ZONE;
  }

  /** Returns the hold rotation step of two fingers, clockwise or not. */
  public static int rotate(boolean clockwise) {
    return clockwise
        ? GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_CLOCKWISE
        : GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE;
  }

  /**
   * Returns the zones that contain the point ({@code x}, {@code y}) of a screen of {@code width}
   * by {@code height}, the most specific first: its quarter, its top or bottom half, then its left
   * or right half.
   */
  public static int[] zonesAt(float x, float y, int width, int height) {
    boolean top = y < height / 2f;
    boolean left = x < width / 2f;
    int quarter =
        top
            ? (left ? TOP_LEFT_QUARTER : TOP_RIGHT_QUARTER)
            : (left ? BOTTOM_LEFT_QUARTER : BOTTOM_RIGHT_QUARTER);
    return new int[] {quarter, top ? TOP_HALF : BOTTOM_HALF, left ? LEFT_HALF : RIGHT_HALF};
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
