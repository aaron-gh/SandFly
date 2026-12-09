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

package io.github.aaron_gh.sandfly.screenreader.preference.base

import android.content.Intent
import android.os.Looper
import androidx.preference.Preference
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.preference.BasePreferencesActivity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config

/** Keyboard shortcuts, opened while SandFly is off, with nothing saved. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class KeyboardShortcutScreenTest {
  private val context = RuntimeEnvironment.getApplication()
  private lateinit var controller: ActivityController<SandFlyPreferencesActivity.SandFlySubSettings>
  private lateinit var fragment: SandFlyKeyboardShortcutPreferenceFragment

  @Before
  fun setUp() {
    FormFactorUtils.initialize(context)
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
    val intent =
      Intent(context, SandFlyPreferencesActivity.SandFlySubSettings::class.java)
        .putExtra(
          BasePreferencesActivity.FRAGMENT_NAME,
          SandFlyKeyboardShortcutPreferenceFragment::class.java.name,
        )
    controller =
      Robolectric.buildActivity(SandFlyPreferencesActivity.SandFlySubSettings::class.java, intent)
        .setup()
    shadowOf(Looper.getMainLooper()).idle()
    fragment =
      controller.get().supportFragmentManager.findFragmentById(
        io.github.aaron_gh.sandfly.utils.R.id.preference_root
      ) as SandFlyKeyboardShortcutPreferenceFragment
  }

  @After
  fun tearDown() {
    controller.pause().stop().destroy()
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
  }

  private fun rows(group: PreferenceGroup, into: MutableList<Preference> = mutableListOf()): List<Preference> {
    for (i in 0 until group.preferenceCount) {
      val preference = group.getPreference(i)
      into += preference
      if (preference is PreferenceGroup) rows(preference, into)
    }
    return into
  }

  @Test
  fun theShortcutsShareOneKeyComboManager() {
    val field = KeyboardShortcutDialogPreference::class.java.getDeclaredField("keyComboManager")
    field.isAccessible = true
    val shortcuts = rows(fragment.preferenceScreen).filterIsInstance<KeyboardShortcutDialogPreference>()
    assertTrue(shortcuts.size > 100)
    assertEquals(1, shortcuts.map { System.identityHashCode(field.get(it)) }.toSet().size)
  }

  @Test
  fun eachRowIsOnTheScreenOnce() {
    val keys = rows(fragment.preferenceScreen).mapNotNull { it.key }
    assertEquals(keys.groupingBy { it }.eachCount().filterValues { it > 1 }, emptyMap<String, Int>())
  }
}
