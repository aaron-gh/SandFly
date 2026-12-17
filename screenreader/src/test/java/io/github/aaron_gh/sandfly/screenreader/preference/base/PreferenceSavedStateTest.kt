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

import android.os.Bundle
import android.os.Parcel
import androidx.preference.PreferenceManager
import androidx.preference.PreferenceScreen
import androidx.preference.SwitchPreferenceCompat
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureProfiles
import io.github.aaron_gh.sandfly.screenreader.gesture.QuickTasks
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.preference.BasePreferencesFragment
import io.github.aaron_gh.sandfly.utils.preference.PreferencesActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Checks that the saved state of a settings screen with hundreds of gesture rows, such as Quick
 * Tasks, stays small, and that an activity's saved state too large for Android is dropped.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PreferenceSavedStateTest {

  private val context = RuntimeEnvironment.getApplication()

  @Before
  fun setUp() {
    FormFactorUtils.initialize(context)
  }

  private fun screen(): PreferenceScreen {
    val screen = PreferenceManager(context).createPreferenceScreen(context)
    for (i in 0 until ROWS) {
      val row =
        GestureListPreference(
          context,
          QuickTasks.rowKey("pref_shortcut_hold_two_finger_swipe_up_$i"),
          "Gesture $i",
          GestureProfiles.DEFAULT_VALUE,
        )
      row.isPersistent = false
      screen.addPreference(row)
    }
    screen.addPreference(
      SwitchPreferenceCompat(context).apply {
        key = SWITCH_KEY
        isPersistent = false
      }
    )
    return screen
  }

  @Test
  fun gestureRowsLeaveNoState() {
    val screen = screen()
    screen.findPreference<SwitchPreferenceCompat>(SWITCH_KEY)!!.isChecked = true
    val container = Bundle()
    screen.saveHierarchyState(container)
    // The report's Quick Tasks screen kept 276 KB.
    assertTrue(size(container) > 100_000)

    BasePreferencesFragment.dropEmptyStates(container)

    assertTrue(size(container) < 4_096)
    assertEquals(setOf(SWITCH_KEY), container.keySet())
    val restored = screen()
    restored.restoreHierarchyState(container)
    assertTrue(restored.findPreference<SwitchPreferenceCompat>(SWITCH_KEY)!!.isChecked)
  }

  @Test
  fun largeActivityStateIsDropped() {
    val large = Bundle().apply { putByteArray("state", ByteArray(300 * 1024)) }
    assertTrue(PreferencesActivity.dropSavedStateIfTooLarge(large))
    assertTrue(large.isEmpty)

    val small = Bundle().apply { putByteArray("state", ByteArray(1024)) }
    assertFalse(PreferencesActivity.dropSavedStateIfTooLarge(small))
    assertEquals(1, small.size())
  }

  private fun size(bundle: Bundle): Int {
    val parcel = Parcel.obtain()
    try {
      parcel.writeBundle(bundle)
      return parcel.dataSize()
    } finally {
      parcel.recycle()
    }
  }

  private companion object {
    const val ROWS = 1100
    const val SWITCH_KEY = "switch"
  }
}
