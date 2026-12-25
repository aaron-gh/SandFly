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

package io.github.aaron_gh.sandfly.screenreader.preference

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.view.ContextThemeWrapper
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceGroup
import androidx.preference.PreferenceManager
import androidx.preference.PreferenceScreen
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SandFlyPreferenceFilterTest {
  private lateinit var context: Context
  private var previousFormFactor: Any? = null
  private var previousWatchFeature = false

  // Watches hide these settings.
  private lateinit var scripts: String
  private lateinit var placeMarkers: String
  private lateinit var screenGrid: String
  private lateinit var directTouch: String

  @Before
  fun setUp() {
    val app = RuntimeEnvironment.getApplication()
    previousFormFactor = ReflectionHelpers.getStaticField(FormFactorUtils::class.java, "instance")
    previousWatchFeature = app.packageManager.hasSystemFeature(PackageManager.FEATURE_WATCH)
    shadowOf(app.packageManager).setSystemFeature(PackageManager.FEATURE_WATCH, true)
    FormFactorUtils.initialize(app)
    context = ContextThemeWrapper(app, R.style.SandFlySettings)
    scripts = context.getString(R.string.pref_scripts_key)
    placeMarkers = context.getString(R.string.pref_place_markers_key)
    screenGrid = context.getString(R.string.pref_screen_grid_key)
    directTouch = context.getString(R.string.pref_direct_touch_key)
  }

  @After
  fun tearDown() {
    ReflectionHelpers.setStaticField(FormFactorUtils::class.java, "instance", previousFormFactor)
    shadowOf(RuntimeEnvironment.getApplication().packageManager)
      .setSystemFeature(PackageManager.FEATURE_WATCH, previousWatchFeature)
  }

  @Test
  fun hiddenPreferencesListsTheRemovalsInOrderWithoutRemoving() {
    val screen = screen()
    val hidden = SandFlyPreferenceFilter(context).hiddenPreferences(screen)
    assertEquals(
      listOf(
        "screen" to scripts,
        "all_hidden" to placeMarkers,
        "all_hidden" to screenGrid,
        "screen" to "all_hidden",
        "mixed" to directTouch,
        "screen" to "empty_category",
      ),
      hidden.map { it.group.key to it.preference.key },
    )
    assertEquals("Nothing is removed yet", keys(screen()), keys(screen))
  }

  @Test
  fun filterPreferencesRemovesHiddenSettingsAndEmptyGroups() {
    val filtered = screen()
    SandFlyPreferenceFilter(context).filterPreferences(filtered)
    assertEquals("screen[kept, mixed[kept_in_mixed], empty_screen[]]", keys(filtered))
  }

  /**
   * A screen with a setting that stays, one that watches hide, a category of only those, a category
   * with both, and an empty screen and category.
   */
  @SuppressLint("RestrictedApi")
  private fun screen(): PreferenceScreen {
    val manager = PreferenceManager(context)
    val screen = manager.createPreferenceScreen(context).apply { key = "screen" }
    screen.addPreference(preference("kept"))
    screen.addPreference(preference(scripts))
    val allHidden = category("all_hidden")
    screen.addPreference(allHidden)
    allHidden.addPreference(preference(placeMarkers))
    allHidden.addPreference(preference(screenGrid))
    val mixed = category("mixed")
    screen.addPreference(mixed)
    mixed.addPreference(preference("kept_in_mixed"))
    mixed.addPreference(preference(directTouch))
    screen.addPreference(manager.createPreferenceScreen(context).apply { key = "empty_screen" })
    screen.addPreference(category("empty_category"))
    return screen
  }

  private fun preference(key: String) = Preference(context).apply { this.key = key }

  private fun category(key: String) = PreferenceCategory(context).apply { this.key = key }

  /** The keys of [group] and of the preferences in it, with those of groups in brackets. */
  private fun keys(group: PreferenceGroup): String =
    group.key + (0 until group.preferenceCount).joinToString(", ", "[", "]") {
      val preference = group.getPreference(it)
      if (preference is PreferenceGroup) keys(preference) else preference.key
    }
}
