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
import android.content.SharedPreferences
import androidx.core.content.edit
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.commands.Commands
import io.github.aaron_gh.sandfly.screenreader.keyboard.SandFlyPhysicalKeyboardShortcut as Key
import io.github.aaron_gh.sandfly.utils.FormFactorUtils

/**
 * The gesture profiles that SandFly comes with: Navigate by text, Object navigation and Reading
 * controls. They are added once, as profiles like any other, so that those deleted stay deleted.
 * Reading controls came later, so it has its own key and is added to phones that have the others.
 */
object DefaultGestureProfiles {

  /** Whether Navigate by text and Object navigation were added. Synced with the profiles. */
  const val ADDED_KEY = "pref_default_gesture_profiles_added"

  /** Whether Reading controls was added. Synced with the profiles. */
  const val READING_CONTROLS_ADDED_KEY = "pref_default_gesture_profile_reading_controls_added"

  // The same on every phone, so that sync doesn't add the profiles twice.
  private const val TEXT_ID = "default_text"
  private const val OBJECTS_ID = "default_objects"
  private const val READING_CONTROLS_ID = "default_reading_controls"

  /** Adds the profiles after those in [prefs], unless they were added before. */
  @JvmStatic
  fun add(context: Context, prefs: SharedPreferences) {
    val first = !prefs.getBoolean(ADDED_KEY, false)
    val readingControls = !prefs.getBoolean(READING_CONTROLS_ADDED_KEY, false)
    if (!first && !readingControls) return
    if (FormFactorUtils.isAndroidWear() || FormFactorUtils.isAndroidTv()) return
    val existing = GestureProfiles.read(prefs)
    val added =
      profiles(context)
        .filter { if (it.id == READING_CONTROLS_ID) readingControls else first }
        .filter { profile ->
          existing.none { it.id == profile.id || it.name.equals(profile.name, ignoreCase = true) }
        }
    val readingControl = context.getString(R.string.pref_selector_gesture_profile_key)
    prefs.edit {
      putString(GestureProfiles.KEY, GestureProfiles.toJson(existing + added))
      // The reading control was on by default for people with profiles before SandFly added its own.
      if (first && existing.isNotEmpty() && !prefs.contains(readingControl)) {
        putBoolean(readingControl, true)
      }
      putBoolean(ADDED_KEY, true)
      putBoolean(READING_CONTROLS_ADDED_KEY, true)
    }
  }

  internal fun profiles(context: Context): List<GestureProfiles.Profile> {
    fun profile(id: String, nameRes: Int, vararg gestures: Pair<Int, String>) =
      GestureProfiles.Profile(
        id,
        context.getString(nameRes),
        (gestures.toList() + (R.string.pref_shortcut_left_and_down_key to GestureProfiles.valueOf("")))
          .associate { (key, value) -> context.getString(key) to value },
        // Angle gestures, such as the one back to Default, are off while swipes run before the lift.
        swipesBeforeLift = false,
      )
    fun command(valueRes: Int) = context.getString(valueRes)
    fun command(action: Key) = Commands.keyboardValue(context, action)
    return listOf(
      profile(
        TEXT_ID,
        R.string.shortcut_title_navigate_by_text,
        R.string.pref_shortcut_right_key to "NEXT_CHARACTER",
        R.string.pref_shortcut_left_key to "PREVIOUS_CHARACTER",
        R.string.pref_shortcut_down_key to "NEXT_LINE",
        R.string.pref_shortcut_up_key to "PREVIOUS_LINE",
        R.string.pref_shortcut_right_and_left_key to "NEXT_WORD",
        R.string.pref_shortcut_left_and_right_key to "PREVIOUS_WORD",
        R.string.pref_shortcut_right_and_down_key to "NEXT_PARAGRAPH",
        R.string.pref_shortcut_left_and_up_key to "PREVIOUS_PARAGRAPH",
        R.string.pref_shortcut_up_and_down_key to command(R.string.shortcut_value_text_start),
        R.string.pref_shortcut_down_and_up_key to command(R.string.shortcut_value_text_end),
        R.string.pref_shortcut_up_and_right_key to command(R.string.shortcut_value_start_selection_mode),
        R.string.pref_shortcut_right_and_up_key to command(R.string.shortcut_value_copy),
      ),
      profile(
        OBJECTS_ID,
        R.string.commands_category_object_navigation,
        R.string.pref_shortcut_right_key to command(Key.OBJECT_FIRST_CHILD),
        R.string.pref_shortcut_left_key to command(Key.OBJECT_PARENT),
        R.string.pref_shortcut_down_key to command(Key.OBJECT_NEXT),
        R.string.pref_shortcut_up_key to command(Key.OBJECT_PREVIOUS),
      ),
      // Swipe down and up choose the reading control, and swipe right and left move by it.
      profile(
        READING_CONTROLS_ID,
        R.string.title_pref_category_selector_menu,
        R.string.pref_shortcut_down_key to command(R.string.shortcut_value_select_next_setting),
        R.string.pref_shortcut_up_key to command(R.string.shortcut_value_select_previous_setting),
        R.string.pref_shortcut_right_key to
          command(R.string.shortcut_value_selected_setting_next_action),
        R.string.pref_shortcut_left_key to
          command(R.string.shortcut_value_selected_setting_previous_action),
      ),
    )
  }
}
