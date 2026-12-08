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
import androidx.appcompat.app.AlertDialog
import androidx.preference.Preference
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.preference.BasePreferencesActivity
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FocusDelayPrefFragmentTest {
  private val context = RuntimeEnvironment.getApplication()
  private val prefs by lazy { SharedPreferencesUtils.getSharedPreferences(context) }
  private var controller: ActivityController<SandFlyPreferencesActivity.SandFlySubSettings>? = null

  @After
  fun tearDown() {
    prefs.edit().clear().commit()
    controller?.pause()?.stop()?.destroy()
  }

  @Test
  fun restoresSingleTapWhenReturningFromAutoEnabledShortDelay() {
    val fragment = launchFocusDelayFragment()

    findPreferenceByTitle(fragment, R.string.value_focus_delay_50ms).performClick()
    shadowOf(Looper.getMainLooper()).idle()
    val dialog = ShadowDialog.getLatestDialog() as AlertDialog
    dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
    shadowOf(Looper.getMainLooper()).idle()

    assertTrue(prefs.getBoolean(context.getString(R.string.pref_single_tap_key), false))
    assertTrue(prefs.getBoolean(FocusDelayPrefFragment.PREF_SINGLE_TAP_AUTO_ENABLED, false))
    assertTrue(prefs.getBoolean(context.getString(R.string.pref_double_tap_after_swipe_key), false))
    assertTrue(
      prefs.getBoolean(FocusDelayPrefFragment.PREF_DOUBLE_TAP_AFTER_SWIPE_AUTO_ENABLED, false)
    )

    findPreferenceByTitle(fragment, R.string.value_focus_delay_100ms_default).performClick()
    shadowOf(Looper.getMainLooper()).idle()

    assertFalse(prefs.getBoolean(context.getString(R.string.pref_single_tap_key), true))
    assertFalse(prefs.contains(FocusDelayPrefFragment.PREF_SINGLE_TAP_AUTO_ENABLED))
    assertFalse(prefs.getBoolean(context.getString(R.string.pref_double_tap_after_swipe_key), true))
    assertFalse(prefs.contains(FocusDelayPrefFragment.PREF_DOUBLE_TAP_AFTER_SWIPE_AUTO_ENABLED))
  }

  @Test
  fun turnsOnOnlyDoubleTapAfterASwipeWhenSingleTapIsAlreadyOn() {
    prefs.edit().putBoolean(context.getString(R.string.pref_single_tap_key), true).commit()
    val fragment = launchFocusDelayFragment()

    findPreferenceByTitle(fragment, R.string.value_focus_delay_50ms).performClick()
    shadowOf(Looper.getMainLooper()).idle()
    val dialog = ShadowDialog.getLatestDialog() as AlertDialog
    dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
    shadowOf(Looper.getMainLooper()).idle()

    assertTrue(prefs.getBoolean(context.getString(R.string.pref_double_tap_after_swipe_key), false))
    assertFalse(prefs.contains(FocusDelayPrefFragment.PREF_SINGLE_TAP_AUTO_ENABLED))

    findPreferenceByTitle(fragment, R.string.value_focus_delay_100ms_default).performClick()
    shadowOf(Looper.getMainLooper()).idle()

    assertTrue(prefs.getBoolean(context.getString(R.string.pref_single_tap_key), false))
    assertFalse(prefs.getBoolean(context.getString(R.string.pref_double_tap_after_swipe_key), true))
  }

  @Test
  fun keepsSingleTapWhenAlreadyEnabledBeforeShortDelay() {
    prefs.edit().putBoolean(context.getString(R.string.pref_single_tap_key), true).commit()
    val fragment = launchFocusDelayFragment()

    findPreferenceByTitle(fragment, R.string.value_focus_delay_50ms).performClick()
    shadowOf(Looper.getMainLooper()).idle()
    findPreferenceByTitle(fragment, R.string.value_focus_delay_100ms_default).performClick()
    shadowOf(Looper.getMainLooper()).idle()

    assertTrue(prefs.getBoolean(context.getString(R.string.pref_single_tap_key), false))
  }

  @Test
  fun clearsAutoEnabledFlagWhenUserTogglesSingleTapManually() {
    prefs
      .edit()
      .putBoolean(context.getString(R.string.pref_single_tap_key), true)
      .putBoolean(FocusDelayPrefFragment.PREF_SINGLE_TAP_AUTO_ENABLED, true)
      .commit()

    FormFactorUtils.initialize(context)
    val intent =
      Intent(context, SandFlyPreferencesActivity.SandFlySubSettings::class.java)
        .putExtra(BasePreferencesActivity.FRAGMENT_NAME, TouchActivationFragment::class.java.name)
    controller = Robolectric.buildActivity(SandFlyPreferencesActivity.SandFlySubSettings::class.java, intent).setup()
    shadowOf(Looper.getMainLooper()).idle()
    val touchFragment = controller!!.get().supportFragmentManager.fragments.filterIsInstance<TouchActivationFragment>().single()
    val singleTap = touchFragment.findPreference<Preference>(context.getString(R.string.pref_single_tap_key))!!
    singleTap.onPreferenceChangeListener!!.onPreferenceChange(singleTap, false)
    shadowOf(Looper.getMainLooper()).idle()

    assertFalse(prefs.contains(FocusDelayPrefFragment.PREF_SINGLE_TAP_AUTO_ENABLED))
  }

  @Test
  fun clearsAutoEnabledFlagWhenUserTogglesDoubleTapAfterASwipeManually() {
    prefs
      .edit()
      .putBoolean(context.getString(R.string.pref_single_tap_key), true)
      .putBoolean(context.getString(R.string.pref_double_tap_after_swipe_key), true)
      .putBoolean(FocusDelayPrefFragment.PREF_DOUBLE_TAP_AFTER_SWIPE_AUTO_ENABLED, true)
      .commit()

    FormFactorUtils.initialize(context)
    val intent =
      Intent(context, SandFlyPreferencesActivity.SandFlySubSettings::class.java)
        .putExtra(BasePreferencesActivity.FRAGMENT_NAME, TouchActivationFragment::class.java.name)
    controller = Robolectric.buildActivity(SandFlyPreferencesActivity.SandFlySubSettings::class.java, intent).setup()
    shadowOf(Looper.getMainLooper()).idle()
    val touchFragment = controller!!.get().supportFragmentManager.fragments.filterIsInstance<TouchActivationFragment>().single()
    val afterSwipe =
      touchFragment.findPreference<Preference>(context.getString(R.string.pref_double_tap_after_swipe_key))!!
    afterSwipe.onPreferenceChangeListener!!.onPreferenceChange(afterSwipe, false)
    shadowOf(Looper.getMainLooper()).idle()

    assertFalse(prefs.contains(FocusDelayPrefFragment.PREF_DOUBLE_TAP_AFTER_SWIPE_AUTO_ENABLED))
  }

  private fun launchFocusDelayFragment(): FocusDelayPrefFragment {
    FormFactorUtils.initialize(context)
    val intent =
      Intent(context, SandFlyPreferencesActivity.SandFlySubSettings::class.java)
        .putExtra(BasePreferencesActivity.FRAGMENT_NAME, FocusDelayPrefFragment::class.java.name)
    controller = Robolectric.buildActivity(SandFlyPreferencesActivity.SandFlySubSettings::class.java, intent).setup()
    shadowOf(Looper.getMainLooper()).idle()
    return controller!!.get().supportFragmentManager.fragments.filterIsInstance<FocusDelayPrefFragment>().single()
  }

  private fun findPreferenceByTitle(fragment: FocusDelayPrefFragment, titleRes: Int): Preference {
    val title = context.getString(titleRes)
    val category = fragment.findPreference<androidx.preference.PreferenceGroup>(
      context.getString(R.string.pref_touch_focus_time_out_key)
    )!!
    for (i in 0 until category.preferenceCount) {
      val pref = category.getPreference(i)
      if (pref.title?.toString() == title) return pref
    }
    error("Preference not found: $title")
  }
}
