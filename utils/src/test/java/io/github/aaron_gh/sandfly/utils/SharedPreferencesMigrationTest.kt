/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.utils

import android.content.Context
import android.os.UserManager
import android.preference.PreferenceManager
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** A credential-protected copy of the default preferences never replaces the settings. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SharedPreferencesMigrationTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val name = PreferenceManager.getDefaultSharedPreferencesName(context)

  private fun settings() = SharedPreferencesUtils.getSharedPreferences(context)

  private fun copy() = context.getSharedPreferences(name, Context.MODE_PRIVATE)

  private fun file(storage: Context) = File(File(storage.dataDir, "shared_prefs"), "$name.xml")

  @Test
  fun copy_addsOnlyMissingSettingsAndIsRemoved() {
    assertNotEquals(file(context), file(context.createDeviceProtectedStorageContext()))
    settings().edit().putString("rate", "150").putBoolean("echo", false).commit()
    copy()
      .edit()
      .putString("rate", "100")
      .putString("keymap", "default")
      .putInt("count", 3)
      .putLong("time", 4L)
      .putFloat("scale", 1.5f)
      .putStringSet("apps", setOf("a"))
      .commit()

    SharedPreferencesUtils.migrateSharedPreferences(context)

    val settings = settings()
    assertEquals("150", settings.getString("rate", null))
    assertFalse(settings.getBoolean("echo", true))
    assertEquals("default", settings.getString("keymap", null))
    assertEquals(3, settings.getInt("count", 0))
    assertEquals(4L, settings.getLong("time", 0))
    assertEquals(1.5f, settings.getFloat("scale", 0f))
    assertEquals(setOf("a"), settings.getStringSet("apps", null))
    assertFalse(file(context).exists())
    assertTrue(file(context.createDeviceProtectedStorageContext()).exists())
  }

  @Test
  fun noCopy_leavesSettings() {
    settings().edit().putString("rate", "150").commit()

    SharedPreferencesUtils.migrateSharedPreferences(context)

    assertEquals("150", settings().getString("rate", null))
  }

  @Test
  fun locked_leavesCopy() {
    settings().edit().putString("rate", "150").commit()
    copy().edit().putString("keymap", "default").commit()
    shadowOf(context.getSystemService(UserManager::class.java)).setUserUnlocked(false)

    SharedPreferencesUtils.migrateSharedPreferences(context)

    assertFalse(settings().contains("keymap"))
    assertTrue(file(context).exists())
  }
}
