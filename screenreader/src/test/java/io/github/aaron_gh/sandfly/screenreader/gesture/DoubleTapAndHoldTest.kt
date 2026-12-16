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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DoubleTapAndHoldTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val res = context.resources
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)
  private val key = context.getString(R.string.pref_double_tap_and_hold_key)

  @After
  fun tearDown() {
    prefs.edit().remove(key).commit()
  }

  @Test
  fun default_isLongPressAndDrag() {
    assertEquals(
      DoubleTapAndHold.LONG_PRESS_AND_DRAG,
      context.getString(R.string.pref_double_tap_and_hold_default),
    )
    assertFalse(DoubleTapAndHold.runsCommand(prefs, res))
  }

  @Test
  fun assignedCommand_runsCommand() {
    prefs.edit().putString(key, DoubleTapAndHold.COMMAND).commit()
    assertTrue(DoubleTapAndHold.runsCommand(prefs, res))
    prefs.edit().putString(key, DoubleTapAndHold.LONG_PRESS_AND_DRAG).commit()
    assertFalse(DoubleTapAndHold.runsCommand(prefs, res))
    prefs.edit().putString(key, "something restored from elsewhere").commit()
    assertFalse(DoubleTapAndHold.runsCommand(prefs, res))
  }

  @Test
  fun values_matchTheSettingsChoices() {
    assertArrayEquals(
      arrayOf(DoubleTapAndHold.LONG_PRESS_AND_DRAG, DoubleTapAndHold.COMMAND),
      res.getStringArray(R.array.pref_double_tap_and_hold_values),
    )
    assertEquals(2, res.getStringArray(R.array.pref_double_tap_and_hold_entries).size)
  }

  @Test
  fun gesturesElsewhere_alwaysRunTheCommand() {
    assertFalse(DoubleTapAndHold.runsCommand(commandSetting = false, gesturesActElsewhere = false))
    assertTrue(DoubleTapAndHold.runsCommand(commandSetting = true, gesturesActElsewhere = false))
    assertTrue(DoubleTapAndHold.runsCommand(commandSetting = false, gesturesActElsewhere = true))
  }
}
