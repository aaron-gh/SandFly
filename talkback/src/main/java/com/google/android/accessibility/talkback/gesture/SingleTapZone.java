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

import android.graphics.Rect;

/**
 * The area in which a tap runs the double-tap command with Single-tap to activate: the focused
 * item, and the Single-tap distance around it, except around an item that covers more than half
 * of the screen, where only taps on the item count.
 */
public final class SingleTapZone {

  private SingleTapZone() {}

  /**
   * Whether a tap at ({@code x}, {@code y}) is in the zone of the focused item at {@code focused},
   * with a distance of {@code distancePx} around it, on a screen of {@code screenWidth} by {@code
   * screenHeight} pixels.
   */
  public static boolean contains(
      Rect focused, float x, float y, float distancePx, int screenWidth, int screenHeight) {
    if (focused.isEmpty()) {
      return false;
    }
    long itemArea = (long) focused.width() * focused.height();
    long screenArea = (long) screenWidth * screenHeight;
    float margin = itemArea * 2 > screenArea ? 0 : distancePx;
    return x >= focused.left - margin
        && x <= focused.right + margin
        && y >= focused.top - margin
        && y <= focused.bottom + margin;
  }
}
