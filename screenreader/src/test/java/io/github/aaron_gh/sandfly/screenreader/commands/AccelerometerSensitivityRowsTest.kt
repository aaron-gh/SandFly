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

package io.github.aaron_gh.sandfly.screenreader.commands

import android.annotation.SuppressLint
import android.content.Context
import android.view.ContextThemeWrapper
import androidx.preference.ListPreference
import androidx.preference.PreferenceManager
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.commands.AccelerometerSensitivityRows.Kind
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Checks the sensitivity rows shown with back taps and the shake outside the Gestures screen. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AccelerometerSensitivityRowsTest {
  private lateinit var context: Context

  @Before
  fun setUp() {
    val app = RuntimeEnvironment.getApplication()
    FormFactorUtils.initialize(app)
    context = ContextThemeWrapper(app, R.style.SandFlySettings)
  }

  private fun s(id: Int): String = context.getString(id)

  @Test
  fun categories_backTapAndShakeOnly() {
    assertEquals(
      Kind.BACK_TAP,
      AccelerometerSensitivityRows.kindOfCategory(context, s(R.string.pref_category_back_tap_key)),
    )
    assertEquals(
      Kind.SHAKE,
      AccelerometerSensitivityRows.kindOfCategory(context, s(R.string.pref_category_shake_key)),
    )
    assertNull(
      AccelerometerSensitivityRows.kindOfCategory(
        context,
        s(R.string.pref_category_1finger_three_part_shortcuts_key),
      )
    )
    assertNull(AccelerometerSensitivityRows.kindOfCategory(context, null))
  }

  @Test
  fun gestures_rowsForTheKindsAssigned() {
    val tripleTap = s(R.string.pref_shortcut_back_tap_triple_key)
    val shake = s(R.string.pref_shortcut_shake_key)
    assertEquals(emptyList<Kind>(), AccelerometerSensitivityRows.kindsOfGestures(context, emptyList()))
    assertEquals(
      listOf(Kind.BACK_TAP),
      AccelerometerSensitivityRows.kindsOfGestures(context, listOf(tripleTap)),
    )
    assertEquals(listOf(Kind.SHAKE), AccelerometerSensitivityRows.kindsOfGestures(context, listOf(shake)))
    // One row each, back taps first, however many back taps.
    assertEquals(
      listOf(Kind.BACK_TAP, Kind.SHAKE),
      AccelerometerSensitivityRows.kindsOfGestures(
        context,
        listOf(shake, tripleTap, s(R.string.pref_shortcut_back_tap_double_key)),
      ),
    )
  }

  @SuppressLint("RestrictedApi")
  @Test
  fun rows_sameSettingsAsGesturesScreen() {
    val screen = PreferenceManager(context).inflateFromResource(context, R.xml.gesture_preferences, null)
    for (kind in Kind.entries) {
      val row = AccelerometerSensitivityRows.row(context, kind)
      val original = screen.findPreference<ListPreference>(row.key)
      assertNotNull(row.key, original)
      assertEquals(original!!.title.toString(), row.title.toString())
      assertArrayEquals(original.entryValues, row.entryValues)
      assertArrayEquals(original.entries, row.entries)
    }
  }
}
