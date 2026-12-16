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

package io.github.aaron_gh.sandfly.utils.output;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.core.os.UserManagerCompat;
import java.util.Collection;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Speech settings used from the start of the device until the user unlocks it for the first time:
 * engine, rate, pitch and volume. Until then, only engines that are direct-boot aware can run. Each
 * setting is empty by default, which means the usual setting applies. After the first unlock, the
 * usual settings always apply.
 *
 * <p>The settings are in SandFly's preferences, which are in device-protected storage, so they can
 * be read before the first unlock.
 */
public final class BeforeUnlockSpeech {

  /** The engine's package, or empty for the usual engine. */
  public static final String PREF_ENGINE = "pref_before_unlock_engine";

  /** The speech rate in percent, or empty for the usual rate. */
  public static final String PREF_RATE = "pref_before_unlock_rate";

  /** The speech pitch in percent, or empty for the usual pitch. */
  public static final String PREF_PITCH = "pref_before_unlock_pitch";

  /** The speech volume, from 1 to 100, or empty for the usual volume. */
  public static final String PREF_VOLUME = "pref_before_unlock_volume";

  /** The rates the setting offers, in percent, within the range of the Speech rate slider. */
  public static final int[] RATES = {
    10, 20, 30, 40, 50, 60, 70, 80, 90, 100, 110, 120, 130, 140, 150, 160, 170, 180, 190, 200, 210,
    220, 230, 240, 250, 260, 270, 280, 290, 300, 350, 400, 450, 500, 550, 600
  };

  /** The pitches the setting offers, in percent, within the range of the Speech pitch slider. */
  public static final int[] PITCHES = {
    20, 30, 40, 50, 60, 70, 80, 90, 100, 110, 120, 130, 140, 150, 160, 170, 180, 190, 200
  };

  /** The volumes the setting offers, within the range of the Speech volume slider. */
  public static final int[] VOLUMES = {
    1, 5, 10, 15, 20, 25, 30, 35, 40, 45, 50, 55, 60, 65, 70, 75, 80, 85, 90, 95, 100
  };

  /**
   * Whether the user has unlocked the device since it started. Once true it stays true, since
   * the process doesn't outlive the next start of the device.
   */
  private static volatile boolean unlocked;

  private BeforeUnlockSpeech() {}

  /** Whether the user hasn't unlocked the device since it started. */
  public static boolean isBeforeFirstUnlock(Context context) {
    if (unlocked) {
      return false;
    }
    if (UserManagerCompat.isUserUnlocked(context)) {
      unlocked = true;
      return false;
    }
    return true;
  }

  /**
   * Returns the engine to use before the first unlock, or null for the usual engine: after the
   * first unlock, when the setting is empty, or when the engine isn't one of {@code available}.
   */
  public static @Nullable String engine(
      SharedPreferences prefs, boolean beforeFirstUnlock, Collection<String> available) {
    if (!beforeFirstUnlock) {
      return null;
    }
    String engine = prefs.getString(PREF_ENGINE, "");
    return (engine == null || engine.isEmpty() || !available.contains(engine)) ? null : engine;
  }

  /** Returns the speech rate multiplier to use: the one set here before the first unlock. */
  public static float rate(SharedPreferences prefs, boolean beforeFirstUnlock, float usual) {
    int percent = percent(prefs, PREF_RATE, beforeFirstUnlock, RATES);
    return (percent < 0) ? usual : percent / 100f;
  }

  /** Returns the speech pitch multiplier to use: the one set here before the first unlock. */
  public static float pitch(SharedPreferences prefs, boolean beforeFirstUnlock, float usual) {
    int percent = percent(prefs, PREF_PITCH, beforeFirstUnlock, PITCHES);
    return (percent < 0) ? usual : percent / 100f;
  }

  /** Returns the speech volume, from 0 to 100, to use: the one set here before the first unlock. */
  public static int volume(SharedPreferences prefs, boolean beforeFirstUnlock, int usual) {
    int volume = percent(prefs, PREF_VOLUME, beforeFirstUnlock, VOLUMES);
    return (volume < 0) ? usual : volume;
  }

  /**
   * Reads the value of {@code key}, limited to the range of {@code offered}, or returns -1 after
   * the first unlock or when the setting is empty or not a number.
   */
  private static int percent(
      SharedPreferences prefs, String key, boolean beforeFirstUnlock, int[] offered) {
    if (!beforeFirstUnlock) {
      return -1;
    }
    String value = prefs.getString(key, "");
    if (value == null || value.isEmpty()) {
      return -1;
    }
    int percent;
    try {
      percent = Integer.parseInt(value.trim());
    } catch (NumberFormatException e) {
      return -1;
    }
    return Math.max(offered[0], Math.min(offered[offered.length - 1], percent));
  }
}
