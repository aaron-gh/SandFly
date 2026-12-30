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
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFiles
import io.github.aaron_gh.sandfly.screenreader.commands.Commands
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Checks that the gesture profiles SandFly comes with are added once and run real commands. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DefaultGestureProfilesTest {

  private val context = RuntimeEnvironment.getApplication()
  private val prefs = context.getSharedPreferences("default_gesture_profiles_test", Context.MODE_PRIVATE)
  private val readingControl = context.getString(R.string.pref_selector_gesture_profile_key)
  private val driving = GestureProfiles.Profile("a", "Driving", emptyMap())

  @Before
  fun initialize() = FormFactorUtils.initialize(context)

  @After
  fun forget() {
    prefs.edit().clear().apply()
    GestureProfiles.load(prefs)
  }

  @Test
  fun addedAfterTheUsersProfilesWithoutChangingTheOneInUse() {
    GestureProfiles.write(prefs, listOf(driving))
    DefaultGestureProfiles.add(context, prefs)
    assertEquals(listOf(driving) + DefaultGestureProfiles.profiles(context), GestureProfiles.read(prefs))
    assertEquals("", GestureProfiles.activeId(prefs))
    assertTrue(prefs.getBoolean(readingControl, false))
  }

  @Test
  fun deletedProfilesStayDeleted() {
    DefaultGestureProfiles.add(context, prefs)
    assertFalse(prefs.contains(readingControl))
    GestureProfiles.write(prefs, emptyList())
    DefaultGestureProfiles.add(context, prefs)
    assertTrue(GestureProfiles.read(prefs).isEmpty())
  }

  @Test
  fun profileWithTheSameNameIsKept() {
    val own = GestureProfiles.Profile("b", context.getString(R.string.commands_category_object_navigation), emptyMap())
    GestureProfiles.write(prefs, listOf(own))
    DefaultGestureProfiles.add(context, prefs)
    val defaults = DefaultGestureProfiles.profiles(context)
    assertEquals(listOf(own, defaults[0], defaults[2]), GestureProfiles.read(prefs))
  }

  @Test
  fun readingControlsIsAddedWhereTheOthersWere() {
    // A phone that had the first two profiles, one of them deleted.
    val text = DefaultGestureProfiles.profiles(context).first()
    GestureProfiles.write(prefs, listOf(driving, text))
    prefs.edit().putBoolean(DefaultGestureProfiles.ADDED_KEY, true).apply()
    DefaultGestureProfiles.add(context, prefs)
    assertEquals(
      listOf(driving, text, DefaultGestureProfiles.profiles(context).last()),
      GestureProfiles.read(prefs),
    )
    // Only phones that get the first profiles now have the reading control turned on.
    assertFalse(prefs.contains(readingControl))
    assertTrue(prefs.getBoolean(DefaultGestureProfiles.READING_CONTROLS_ADDED_KEY, false))

    GestureProfiles.write(prefs, listOf(driving))
    DefaultGestureProfiles.add(context, prefs)
    assertEquals(listOf(driving), GestureProfiles.read(prefs))
  }

  @Test
  fun readingControlsChoosesAndMovesByTheReadingControl() {
    val readingControls = DefaultGestureProfiles.profiles(context).last()
    assertEquals(context.getString(R.string.title_pref_category_selector_menu), readingControls.name)
    val gestures = readingControls.gestures
    fun of(key: Int) = gestures[context.getString(key)]
    assertEquals(context.getString(R.string.shortcut_value_select_next_setting), of(R.string.pref_shortcut_down_key))
    assertEquals(context.getString(R.string.shortcut_value_select_previous_setting), of(R.string.pref_shortcut_up_key))
    assertEquals(
      context.getString(R.string.shortcut_value_selected_setting_next_action),
      of(R.string.pref_shortcut_right_key),
    )
    assertEquals(
      context.getString(R.string.shortcut_value_selected_setting_previous_action),
      of(R.string.pref_shortcut_left_key),
    )
  }

  @Test
  fun gesturesAndCommandsExistAndOneGoesBackToDefault() {
    val gestures = ItemFiles.gestures(context).keys
    for (profile in DefaultGestureProfiles.profiles(context)) {
      for ((key, value) in profile.gestures) {
        assertTrue("$key isn't a gesture", key in gestures)
        assertNotNull("$value isn't a command", Commands.label(context, value))
      }
      assertTrue(GestureProfiles.valueOf("") in profile.gestures.values)
    }
  }
}
