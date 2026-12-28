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

package io.github.aaron_gh.sandfly.screenreader.gesture;

import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Rect;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;

/**
 * The area in which a tap runs the double-tap command with Single-tap to activate: the focused
 * item, and the Single-tap distance around it, except around an item that covers more than half
 * of the screen, where only taps on the item count.
 */
public final class SingleTapZone {

  /** Focus delays below this, in applied milliseconds, use the zone. */
  public static final int ZONE_FOCUS_DELAY_MS = 100;

  private SingleTapZone() {}

  /**
   * The Focus delay that applies for the stored setting {@code stored}: up to 0.3 seconds, 50 ms
   * less, as TalkBack stores it; from 0.5 seconds, as stored.
   */
  public static int appliedTouchFocusDelay(int stored) {
    return stored <= 300 ? stored - 50 : stored;
  }

  /**
   * Whether Single-tap to activate clicks the focused item through touch exploration of a tap, as
   * where SandFly doesn't recognize gestures, rather than through the zone: with a Focus delay of
   * 0.1 seconds or longer, set as {@code prefs} store it. Taps then wait for a second tap, and a
   * double-tap anywhere runs the double-tap command.
   */
  public static boolean singleTapByExploration(SharedPreferences prefs, Resources res) {
    return appliedTouchFocusDelay(
            SharedPreferencesUtils.getIntFromStringPref(
                prefs,
                res,
                R.string.pref_touch_focus_time_out_key,
                R.string.pref_touch_focus_time_out_default))
        >= ZONE_FOCUS_DELAY_MS;
  }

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
