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

package io.github.aaron_gh.sandfly.screenreader.actor

import android.content.Context
import android.provider.Settings
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.quicksettings.BrightnessCurve
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Raises the system screen brightness while SandFly is off or paused, when it is set so low that
 * the screen can't be seen, and sets it back when SandFly runs again (report #1124). The raised
 * level is the one that SandFly's brightness controls last lowered from, or else half of the
 * system slider.
 *
 * The hidden screen's own window brightness ends with its window; only the system setting stays.
 */
object BrightnessWhileOff {
  private const val TAG = "BrightnessWhileOff"
  private const val PREFS_NAME = "brightness_while_off"
  /** The setting while SandFly ran, to set again when it runs again. */
  private const val KEY_SANDFLY_LEVEL = "sandfly_level"
  /** The setting that SandFly raised the brightness to. */
  private const val KEY_RAISED_LEVEL = "raised_level"
  /** The visible setting that SandFly's brightness controls started lowering from. */
  private const val KEY_VISIBLE_LEVEL = "visible_level"

  /** Below this percentage of the system slider, the screen counts as not visible. */
  @VisibleForTesting internal const val VISIBLE_PERCENT = 10
  @VisibleForTesting internal const val DEFAULT_PERCENT = 50
  /** Android can round a written setting through its float brightness. */
  private const val SAME_SETTING_TOLERANCE = 2

  @VisibleForTesting
  internal var writePermission: (Context) -> Boolean = { Settings.System.canWrite(it) }

  @VisibleForTesting internal var curve: () -> BrightnessCurve = { deviceCurve }

  private val deviceCurve by lazy { BrightnessCurve.forDevice() }

  private fun state(context: Context) =
    SharedPreferencesUtils.getSharedPreferences(context, PREFS_NAME)

  private fun enabled(context: Context): Boolean =
    SharedPreferencesUtils.getBooleanPref(
      SharedPreferencesUtils.getSharedPreferences(context),
      context.resources,
      R.string.pref_raise_brightness_while_off_key,
      R.bool.pref_raise_brightness_while_off_default,
    )

  private fun percent(setting: Int, curve: BrightnessCurve): Int =
    (curve.toSlider(setting) * 100).roundToInt()

  /**
   * Records a change of the brightness setting by SandFly, so that a later [raise] goes back to the
   * level the screen had before SandFly's controls started lowering it, step by step, rather than
   * to the dimmest step before the lowest.
   */
  @JvmStatic
  fun onChangedBySandFly(context: Context, oldSetting: Int, newSetting: Int) {
    val state = state(context)
    if (newSetting > oldSetting) {
      state.edit().remove(KEY_VISIBLE_LEVEL).apply()
    } else if (newSetting < oldSetting &&
      percent(oldSetting, curve()) >= VISIBLE_PERCENT &&
      !state.contains(KEY_VISIBLE_LEVEL)
    ) {
      state.edit().putInt(KEY_VISIBLE_LEVEL, oldSetting).apply()
    }
  }

  /** Raises the brightness if it is too low to see, as SandFly turns off or pauses. */
  @JvmStatic
  fun raise(context: Context) {
    val state = state(context)
    if (state.contains(KEY_SANDFLY_LEVEL) || !enabled(context) || !writePermission(context)) {
      return
    }
    val resolver = context.contentResolver
    try {
      if (Settings.System.getInt(
          resolver,
          Settings.System.SCREEN_BRIGHTNESS_MODE,
          Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
        ) != Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
      ) {
        return
      }
      val current = Settings.System.getInt(resolver, Settings.System.SCREEN_BRIGHTNESS, -1)
      val curve = curve()
      if (current < 0 || percent(current, curve) >= VISIBLE_PERCENT) {
        return
      }
      val raised = raisedLevel(state.getInt(KEY_VISIBLE_LEVEL, -1), curve)
      // Saved first: SandFly may be stopped at any moment while it turns off.
      state.edit().putInt(KEY_SANDFLY_LEVEL, current).putInt(KEY_RAISED_LEVEL, raised).commit()
      if (!Settings.System.putInt(resolver, Settings.System.SCREEN_BRIGHTNESS, raised)) {
        LogUtils.w(TAG, "Cannot raise the screen brightness")
        state.edit().remove(KEY_SANDFLY_LEVEL).remove(KEY_RAISED_LEVEL).commit()
        return
      }
      LogUtils.i(TAG, "Screen brightness raised from %d to %d", current, raised)
    } catch (e: RuntimeException) {
      // Such as a SecurityException when the permission was taken back meanwhile.
      LogUtils.w(TAG, "Cannot raise the screen brightness: %s", e)
      state.edit().remove(KEY_SANDFLY_LEVEL).remove(KEY_RAISED_LEVEL).commit()
    }
  }

  @VisibleForTesting
  internal fun raisedLevel(visibleLevel: Int, curve: BrightnessCurve): Int =
    if (visibleLevel >= 0 && percent(visibleLevel, curve) >= VISIBLE_PERCENT) {
      visibleLevel.coerceIn(curve.min, curve.max)
    } else {
      curve.toSetting(DEFAULT_PERCENT / 100.0)
    }

  /**
   * Sets the brightness SandFly ran with again, as SandFly starts or resumes, unless the
   * brightness was changed while SandFly was off.
   */
  @JvmStatic
  fun restore(context: Context) {
    val state = state(context)
    val sandflyLevel = state.getInt(KEY_SANDFLY_LEVEL, -1)
    if (sandflyLevel < 0) {
      return
    }
    val raised = state.getInt(KEY_RAISED_LEVEL, -1)
    if (!writePermission(context)) {
      // Kept for a start that has the permission again.
      LogUtils.w(TAG, "Cannot restore the screen brightness without permission")
      return
    }
    val resolver = context.contentResolver
    try {
      val current = Settings.System.getInt(resolver, Settings.System.SCREEN_BRIGHTNESS, -1)
      val manual =
        Settings.System.getInt(
          resolver,
          Settings.System.SCREEN_BRIGHTNESS_MODE,
          Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
        ) == Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
      if (manual && current >= 0 && abs(current - raised) <= SAME_SETTING_TOLERANCE) {
        if (!Settings.System.putInt(resolver, Settings.System.SCREEN_BRIGHTNESS, sandflyLevel)) {
          LogUtils.w(TAG, "Cannot restore the screen brightness")
        }
      } else {
        LogUtils.i(TAG, "Screen brightness changed while SandFly was off; kept")
      }
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Cannot restore the screen brightness: %s", e)
    }
    state.edit().remove(KEY_SANDFLY_LEVEL).remove(KEY_RAISED_LEVEL).commit()
  }
}
