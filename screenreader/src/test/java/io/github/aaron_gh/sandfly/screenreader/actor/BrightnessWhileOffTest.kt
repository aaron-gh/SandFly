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
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.quicksettings.BrightnessCurve
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BrightnessWhileOffTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val resolver = context.contentResolver
  private val curve = BrightnessCurve()
  private val defaultLevel = curve.toSetting(BrightnessWhileOff.DEFAULT_PERCENT / 100.0)
  private var canWrite = true

  @Before
  fun setUp() {
    BrightnessWhileOff.writePermission = { canWrite }
    BrightnessWhileOff.curve = { curve }
    SharedPreferencesUtils.getSharedPreferences(context, "brightness_while_off")
      .edit()
      .clear()
      .commit()
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .remove(context.getString(R.string.pref_raise_brightness_while_off_key))
      .commit()
    setBrightness(1)
    Settings.System.putInt(
      resolver,
      Settings.System.SCREEN_BRIGHTNESS_MODE,
      Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
    )
  }

  @After
  fun tearDown() {
    BrightnessWhileOff.writePermission = { Settings.System.canWrite(it) }
  }

  private fun setBrightness(value: Int) {
    Settings.System.putInt(resolver, Settings.System.SCREEN_BRIGHTNESS, value)
  }

  private fun brightness() = Settings.System.getInt(resolver, Settings.System.SCREEN_BRIGHTNESS)

  @Test
  fun lowestBrightness_isRaisedToHalfAndSetBack() {
    BrightnessWhileOff.raise(context)
    assertEquals(defaultLevel, brightness())

    BrightnessWhileOff.restore(context)
    assertEquals(1, brightness())
  }

  @Test
  fun visibleBrightness_isLeftAlone() {
    setBrightness(40)
    BrightnessWhileOff.raise(context)
    assertEquals(40, brightness())

    BrightnessWhileOff.restore(context)
    assertEquals(40, brightness())
  }

  @Test
  fun raise_goesBackToTheLevelSandFlyLoweredFrom() {
    BrightnessWhileOff.onChangedBySandFly(context, 128, 1)
    BrightnessWhileOff.raise(context)
    assertEquals(128, brightness())
  }

  @Test
  fun raise_goesBackToTheLevelBeforeTheStepsDown() {
    BrightnessWhileOff.onChangedBySandFly(context, 128, 64)
    BrightnessWhileOff.onChangedBySandFly(context, 64, 2)
    BrightnessWhileOff.onChangedBySandFly(context, 2, 1)
    BrightnessWhileOff.raise(context)
    assertEquals(128, brightness())
  }

  @Test
  fun stepUp_startsANewRecord() {
    BrightnessWhileOff.onChangedBySandFly(context, 128, 1)
    BrightnessWhileOff.onChangedBySandFly(context, 1, 80)
    BrightnessWhileOff.onChangedBySandFly(context, 80, 1)
    BrightnessWhileOff.raise(context)
    assertEquals(80, brightness())
  }

  @Test
  fun loweringFromTooDimToSee_isNotRecorded() {
    BrightnessWhileOff.onChangedBySandFly(context, 1, 0)
    BrightnessWhileOff.raise(context)
    assertEquals(defaultLevel, brightness())
  }

  @Test
  fun secondRaise_keepsTheFirstSavedLevel() {
    BrightnessWhileOff.raise(context)
    BrightnessWhileOff.raise(context)
    BrightnessWhileOff.restore(context)
    assertEquals(1, brightness())
  }

  @Test
  fun brightnessChangedWhileOff_isKept() {
    BrightnessWhileOff.raise(context)
    setBrightness(200)
    BrightnessWhileOff.restore(context)
    assertEquals(200, brightness())

    // Nothing is left to set back later.
    setBrightness(defaultLevel)
    BrightnessWhileOff.restore(context)
    assertEquals(defaultLevel, brightness())
  }

  @Test
  fun settingOff_leavesTheBrightness() {
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .putBoolean(context.getString(R.string.pref_raise_brightness_while_off_key), false)
      .commit()
    BrightnessWhileOff.raise(context)
    assertEquals(1, brightness())
  }

  @Test
  fun adaptiveBrightness_isLeftAlone() {
    Settings.System.putInt(
      resolver,
      Settings.System.SCREEN_BRIGHTNESS_MODE,
      Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC,
    )
    BrightnessWhileOff.raise(context)
    assertEquals(1, brightness())
  }

  @Test
  fun withoutPermission_nothingChanges() {
    canWrite = false
    BrightnessWhileOff.raise(context)
    assertEquals(1, brightness())
  }

  @Test
  fun restoreWithoutPermission_waitsForTheNextStart() {
    BrightnessWhileOff.raise(context)
    canWrite = false
    BrightnessWhileOff.restore(context)
    assertEquals(defaultLevel, brightness())

    canWrite = true
    BrightnessWhileOff.restore(context)
    assertEquals(1, brightness())
  }
}
