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

package com.google.android.accessibility.talkback.gesture;

/**
 * Recognizes a double tap whose first tap was already explored. With a Focus delay shorter than a
 * tap, touch exploration starts while the first tap of a double tap is still down, which ends
 * gesture detection for that touch: the second tap would be a new first tap. A touch that touch
 * exploration took and that lasted no longer than a tap, followed within the time between taps
 * and near it by a touch that lifts as a tap, is a double tap instead. It activates the item the
 * first tap focused.
 *
 * <p>Times are in {@link android.os.SystemClock#uptimeMillis()} milliseconds, positions in pixels.
 * Main thread.
 */
public final class ExploredTapDoubleTap {

  private static final long NONE = Long.MIN_VALUE;

  // The explored tap: when it ended, and where its finger went down.
  private long tapEndTime = NONE;
  private float tapX;
  private float tapY;

  // The touch that may be its second tap: when and where it went down.
  private long secondDownTime = NONE;
  private float secondX;
  private float secondY;

  /**
   * Notes that a touch that went down at {@code downTime} at ({@code x}, {@code y}), and that
   * touch exploration took, ended at {@code endTime}. It counts as a first tap if it lasted at most
   * {@code maxTapMs}.
   */
  public void onExploredTouchEnded(long downTime, long endTime, float x, float y, long maxTapMs) {
    secondDownTime = NONE;
    if (endTime - downTime > maxTapMs) {
      tapEndTime = NONE;
      return;
    }
    tapEndTime = endTime;
    tapX = x;
    tapY = y;
  }

  /**
   * Notes the first finger of a touch going down at {@code time} at ({@code x}, {@code y}).
   * Returns whether it may be the second tap of a double tap: it came at most {@code maxGapMs}
   * after an explored tap ended and within {@code slopPx} of it. Its touch exploration must then
   * wait until it can no longer be a tap.
   */
  public boolean onDown(long time, float x, float y, long maxGapMs, float slopPx) {
    long tapEnd = tapEndTime;
    tapEndTime = NONE;
    secondDownTime = NONE;
    if (tapEnd == NONE
        || time - tapEnd > maxGapMs
        || time < tapEnd
        || distance(x, y, tapX, tapY) > slopPx) {
      return false;
    }
    secondDownTime = time;
    secondX = x;
    secondY = y;
    return true;
  }

  /**
   * Returns whether the lift of a touch at {@code time} at ({@code x}, {@code y}) completes a
   * double tap: the touch went down as a possible second tap, stayed down at most {@code maxTapMs}
   * and moved at most {@code touchSlopPx}.
   */
  public boolean onUp(long time, float x, float y, long maxTapMs, float touchSlopPx) {
    long down = secondDownTime;
    secondDownTime = NONE;
    return down != NONE
        && time - down <= maxTapMs
        && distance(x, y, secondX, secondY) <= touchSlopPx;
  }

  /** Forgets any tap waiting for its second tap, as when a second finger goes down. */
  public void reset() {
    tapEndTime = NONE;
    secondDownTime = NONE;
  }

  private static double distance(float x1, float y1, float x2, float y2) {
    return Math.hypot(x1 - x2, y1 - y2);
  }
}
