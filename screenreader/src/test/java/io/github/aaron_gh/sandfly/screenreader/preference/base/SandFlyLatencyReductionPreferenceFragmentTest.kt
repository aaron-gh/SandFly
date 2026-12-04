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
import androidx.preference.TwoStatePreference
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SandFlyLatencyReductionPreferenceFragmentTest {
  private val context = RuntimeEnvironment.getApplication()
  private val prefs by lazy { SharedPreferencesUtils.getSharedPreferences(context) }
  private var controller: ActivityController<SandFlyPreferencesActivity.SandFlySubSettings>? = null

  @After
  fun tearDown() {
    prefs.edit().clear().commit()
    controller?.pause()?.stop()?.destroy()
  }

  @Test
  fun onResumeSyncsSingleTapAndEnablesDoubleTapAfterSwipe() {
    FormFactorUtils.initialize(context)
    val intent =
      Intent(context, SandFlyPreferencesActivity.SandFlySubSettings::class.java)
        .putExtra(BasePreferencesActivity.FRAGMENT_NAME, TouchActivationFragment::class.java.name)
    controller =
      Robolectric.buildActivity(SandFlyPreferencesActivity.SandFlySubSettings::class.java, intent)
        .setup()
    shadowOf(Looper.getMainLooper()).idle()

    val fragment =
      controller!!.get().supportFragmentManager.fragments.filterIsInstance<TouchActivationFragment>().single()
    val singleTap =
      fragment.findPreference<TwoStatePreference>(context.getString(R.string.pref_single_tap_key))!!
    val doubleTapAfterSwipe =
      fragment.findPreference<Preference>(context.getString(R.string.pref_double_tap_after_swipe_key))!!

    assertFalse(singleTap.isChecked)
    assertFalse(doubleTapAfterSwipe.isEnabled)

    controller!!.pause()
    prefs.edit().putBoolean(context.getString(R.string.pref_single_tap_key), true).commit()
    controller!!.resume()
    shadowOf(Looper.getMainLooper()).idle()

    assertTrue(singleTap.isChecked)
    assertTrue(doubleTapAfterSwipe.isEnabled)

    controller!!.pause()
    prefs.edit().putBoolean(context.getString(R.string.pref_single_tap_key), false).commit()
    controller!!.resume()
    shadowOf(Looper.getMainLooper()).idle()

    assertFalse(singleTap.isChecked)
    assertFalse(doubleTapAfterSwipe.isEnabled)
  }
}
