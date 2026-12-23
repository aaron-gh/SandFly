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

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Looper
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreferenceCategory
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.macros.Macros
import io.github.aaron_gh.sandfly.screenreader.preference.base.ContextMenuFragment
import io.github.aaron_gh.sandfly.screenreader.preference.base.SelectorMenuFragment
import io.github.aaron_gh.sandfly.screenreader.preference.base.VerbosityPrefFragment
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.preference.BasePreferencesActivity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

/** Opens the settings screens as a watch does, with the watch's resources and form factor. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "watch")
class WatchSettingsScreensTest {
  private val context = RuntimeEnvironment.getApplication()
  private val opened = mutableListOf<ActivityController<*>>()

  @Before
  fun setUp() {
    setWatch(true)
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
  }

  @After
  fun tearDown() {
    opened.forEach { it.pause().stop().destroy() }
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
    setWatch(false)
  }

  private fun setWatch(watch: Boolean) {
    shadowOf(context.packageManager).setSystemFeature(PackageManager.FEATURE_WATCH, watch)
    FormFactorUtils.initialize(context)
  }

  /** Opens [fragment] with [args] as a watch does, in an activity of its own. */
  private fun open(fragment: String?, args: android.os.Bundle? = null): PreferenceFragmentCompat {
    val intent =
      Intent(context, SandFlyPreferencesActivity.SandFlySubSettings::class.java).apply {
        fragment?.let { putExtra(BasePreferencesActivity.FRAGMENT_NAME, it) }
        args?.let { putExtra(BasePreferencesActivity.FRAGMENT_ARGS, it) }
      }
    val controller =
      Robolectric.buildActivity(SandFlyPreferencesActivity.SandFlySubSettings::class.java, intent)
        .setup()
    opened += controller
    shadowOf(Looper.getMainLooper()).idle()
    return controller.get().supportFragmentManager.fragments.filterIsInstance<PreferenceFragmentCompat>().last()
  }

  /**
   * Expands the categories of [group], which collapse only with the phone build's classes, that the
   * phone build's tests run these tests with too.
   */
  private fun expand(group: PreferenceGroup) {
    if (group is AccessibilitySuitePreferenceCategory) group.isCollapsed = false
    for (i in 0 until group.preferenceCount) {
      (group.getPreference(i) as? PreferenceGroup)?.let { expand(it) }
    }
  }

  /** The visible preferences of [group] and of the groups in it. */
  private fun visible(group: PreferenceGroup): List<Preference> =
    expand(group).let { visibleExpanded(group) }

  private fun visibleExpanded(group: PreferenceGroup): List<Preference> =
    (0 until group.preferenceCount)
      .map { group.getPreference(it) }
      .filter { it.isVisible }
      .flatMap { if (it is PreferenceGroup) listOf(it) + visibleExpanded(it) else listOf(it) }

  private fun shown(screen: PreferenceFragmentCompat, keyRes: Int): Boolean =
    shown(screen, context.getString(keyRes))

  private fun shown(screen: PreferenceFragmentCompat, key: String): Boolean {
    expand(screen.preferenceScreen)
    return screen.findPreference<Preference>(key)?.isVisible == true
  }

  @Test
  fun everyScreenOfTheMainScreenAndTheScreensInItOpens() {
    val failures = mutableListOf<String>()
    val seen = mutableSetOf<String>()
    fun openAll(screen: PreferenceFragmentCompat, depth: Int) {
      for (preference in visible(screen.preferenceScreen)) {
        val fragment = preference.fragment ?: continue
        if (!seen.add(fragment) || fragment in NOT_OPENED) continue
        val child =
          try {
            open(fragment, preference.extras)
          } catch (e: Throwable) {
            failures += "$fragment: $e"
            continue
          }
        if (child.javaClass.name != fragment) {
          failures += "$fragment: ${child.javaClass.name} shown"
        } else if (depth > 0) {
          openAll(child, depth - 1)
        }
      }
    }
    openAll(open(null), depth = 1)
    assertTrue("No settings screens found", seen.size > 20)
    assertEquals(emptyList<String>(), failures)
  }

  private companion object {
    /** Updates reads SandFly's package info, which Robolectric doesn't have for a library's tests. */
    val NOT_OPENED = setOf("io.github.aaron_gh.sandfly.screenreader.preference.base.UpdatesFragment")
  }

  @Test
  fun mainScreen_hasTheScreensThatWorkOnWatches() {
    val main = open(null)
    assertTrue(shown(main, R.string.pref_custom_menus_key))
    assertTrue(shown(main, R.string.pref_macros_key))
    assertTrue(shown(main, R.string.pref_voice_commands_screen_key))
    // Scripts need the phone build.
    assertFalse(shown(main, R.string.pref_scripts_key))
  }

  @Test
  fun verbosity_hasThePhoneSettings() {
    val verbosity = open(VerbosityPrefFragment::class.java.name)
    assertTrue(shown(verbosity, "pref_actions_available_sound_timing"))
    assertTrue(shown(verbosity, R.string.pref_a11y_hints_key))
    assertTrue(shown(verbosity, R.string.pref_speak_user_focus_key))
  }

  @Test
  fun readingControls_listWhatWatchesCanUse() {
    val controls = open(SelectorMenuFragment::class.java.name)
    assertTrue(shown(controls, R.string.pref_selector_control_telling_time))
    assertTrue(shown(controls, R.string.pref_selector_audio_output_key))
    for (setting in SelectorController.hiddenSettings(context)) {
      assertFalse(setting.name, shown(controls, setting.prefKeyResId))
    }
  }

  @Test
  fun sandflyMenu_hasTellingTimeOnWatchesOnly() {
    assertTrue(
      shown(
        open(ContextMenuFragment::class.java.name),
        R.string.pref_show_context_menu_control_telling_time_setting_key,
      )
    )
    setWatch(false)
    assertFalse(
      shown(
        open(ContextMenuFragment::class.java.name),
        R.string.pref_show_context_menu_control_telling_time_setting_key,
      )
    )
  }

  @Test
  fun macros_offerOnlyStepsThisBuildRuns() {
    val kinds = Macros.offeredDoKinds()
    assertFalse(Macros.DoKind.SHARE_TEXT in kinds)
    if (Macros.deviceSteps() == null) {
      assertTrue(kinds.none { it.usesDeviceSteps })
    }
    assertTrue(Macros.DoKind.VIBRATE in kinds)
  }
}
