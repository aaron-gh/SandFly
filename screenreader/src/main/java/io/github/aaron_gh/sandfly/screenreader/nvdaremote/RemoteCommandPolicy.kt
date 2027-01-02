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

package io.github.aaron_gh.sandfly.screenreader.nvdaremote

import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.commands.Commands
import io.github.aaron_gh.sandfly.screenreader.keyboard.SandFlyPhysicalKeyboardShortcut as Key

/**
 * The SandFly commands that keys from NVDA on a computer may run on this phone: the commands of
 * the categories that navigate, read, activate, scroll, edit text and use the system, media and
 * notifications, and Pause or resume speech, but not those of them that change settings, record
 * audio, run typed voice commands, turn the phone off or restart it, lock the screen or open other
 * accessibility features.
 * Every other command is refused: scripts, macros, custom menus, profiles, settings, Shizuku's
 * Quick Settings tiles and app shortcuts, descriptions, braille, developer commands and NVDA
 * Remote's own.
 */
class RemoteCommandPolicy(context: Context) {
  private val allowed: Set<String>

  init {
    val categories = ALLOWED_CATEGORIES.toSet()
    val denied = DENIED.map { context.getString(it) }.toSet() + DENIED_KEYS.map { Commands.keyboardValue(context, it) }
    val values = HashSet<String>()
    for (category in Commands.categories(context)) {
      if (category.titleRes !in categories) continue
      for (command in category.commands) {
        if (command.value !in denied) values += command.value
      }
    }
    for (extra in ALSO_ALLOWED) values += context.getString(extra)
    allowed = values
  }

  fun allows(value: String): Boolean = value in allowed

  private companion object {
    val ALLOWED_CATEGORIES =
      intArrayOf(
        R.string.title_pref_navigation,
        R.string.commands_category_navigation_setting,
        R.string.commands_category_object_navigation,
        R.string.commands_category_screen_review,
        R.string.commands_category_item_swipes,
        R.string.commands_category_activation,
        R.string.commands_category_scrolling,
        R.string.shortcut_title_navigate_by_text,
        R.string.shortcut_title_navigate_by_element,
        R.string.commands_category_tables,
        R.string.commands_category_web,
        R.string.shortcut_title_reading_control,
        R.string.shortcut_title_text_editing,
        R.string.shortcut_title_system_actions,
        R.string.commands_category_media,
        R.string.notification_category_title,
      )

    val ALSO_ALLOWED = intArrayOf(R.string.shortcut_value_pause_or_resume_feedback)

    /**
     * Commands of the allowed categories that change settings, record, run voice commands or lock
     * the phone.
     */
    val DENIED =
      intArrayOf(
        R.string.shortcut_value_toggle_focus_text_inside_items,
        R.string.shortcut_value_toggle_direct_touch_app,
        R.string.shortcut_value_toggle_double_tap_taps_app,
        R.string.shortcut_value_toggle_ctrl_to_app,
        R.string.shortcut_value_label,
        R.string.shortcut_value_name_grid_point,
        R.string.shortcut_value_toggle_auto_translation,
        R.string.shortcut_value_toggle_list_reading,
        R.string.shortcut_value_toggle_item_monitoring,
        R.string.shortcut_value_control_telling_time,
        R.string.shortcut_value_translate_last_spoken_phrase,
        R.string.shortcut_value_translate_text_field,
        R.string.shortcut_value_correct_text_field,
        R.string.shortcut_value_typing_method_menu,
        R.string.shortcut_value_dictate,
        R.string.shortcut_value_voice_editing,
        R.string.shortcut_value_toggle_braille_input,
        R.string.shortcut_value_restart_phone,
        R.string.shortcut_value_power_off_phone,
        R.string.shortcut_value_lock_screen,
        R.string.shortcut_value_toggle_magnification,
        R.string.shortcut_value_toggle_color_inversion,
        R.string.shortcut_value_toggle_do_not_disturb,
        R.string.shortcut_value_a11y_button,
        R.string.shortcut_value_a11y_button_long_press,
        R.string.shortcut_value_voice_commands,
        R.string.shortcut_value_braille_command_line,
        R.string.shortcut_value_keyboard_command_line,
        R.string.shortcut_value_dictate_or_media_control,
        R.string.shortcut_value_toggle_notification_speech,
        R.string.shortcut_value_toggle_time_announcements,
      )

    val DENIED_KEYS =
      listOf(Key.TOGGLE_PASS_KEYS_TO_APP, Key.TOGGLE_KEYBOARD_INPUT, Key.OPEN_VOICE_COMMANDS)
  }
}
