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

package io.github.aaron_gh.sandfly.screenreader.keyboard

import android.Manifest
import android.app.Application
import android.provider.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Speak password keys without headphones writes Android's secure setting speak_password. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SpeakPasswordSettingTest {
  private val context: Application = RuntimeEnvironment.getApplication()

  private fun value(): Int = Settings.Secure.getInt(context.contentResolver, "speak_password", -1)

  @Test
  fun isOff_whenTheSettingIsUnset() {
    assertFalse(SpeakPasswordSetting.isOn(context))
  }

  @Test
  fun set_withoutPermission_writesNothing() {
    assertFalse(SpeakPasswordSetting.canChange(context))
    assertFalse(SpeakPasswordSetting.set(context, true))
    assertFalse(SpeakPasswordSetting.isOn(context))
    assertEquals(-1, value())
  }

  @Test
  fun set_withPermission_writesOneAndThenZero() {
    shadowOf(context).grantPermissions(Manifest.permission.WRITE_SECURE_SETTINGS)
    assertTrue(SpeakPasswordSetting.set(context, true))
    assertEquals(1, value())
    assertTrue(SpeakPasswordSetting.isOn(context))

    assertTrue(SpeakPasswordSetting.set(context, false))
    assertEquals(0, value())
    assertFalse(SpeakPasswordSetting.isOn(context))
  }

  @Test
  fun isOn_followsAValueSetOutsideSandFly() {
    Settings.Secure.putInt(context.contentResolver, "speak_password", 1)
    assertTrue(SpeakPasswordSetting.isOn(context))
  }

  @Test
  fun grantCommand_namesThisPackage() {
    assertEquals(
      "adb shell pm grant ${context.packageName} android.permission.WRITE_SECURE_SETTINGS",
      SpeakPasswordSetting.grantCommand(context),
    )
  }
}
