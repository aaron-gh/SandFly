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
package com.google.android.accessibility.talkback.keyboard

import android.view.KeyEvent
import com.google.android.accessibility.talkback.R

/**
 * The default shortcuts of the keyboard phone one-handed keymap: the single-key keymap's keys, each
 * pressed on its own, for a phone held and typed on with one hand. A key held down does what Shift
 * with the key does in the single-key keymap, such as H held for the previous heading, Enter held
 * for a long press and Del held for Home. Single keys and keys held work outside text fields being
 * edited.
 *
 * Space moves to the next item, and the SandFly key pressed twice to the previous one, anywhere, so
 * it moves out of a text field too. The SandFly key held turns browse mode on or off; in browse
 * mode, letters move by element as in the single-key keymap, held for backwards, such as B held
 * for the previous button.
 *
 * Only Turn keyboard input on or off and the SandFly keyboard's commands in text fields keep the
 * SandFly key with another key: with keyboard input off, and in text fields, single keys are typing.
 *
 * Written for Sym as the SandFly key; none uses Meta, so Right Alt, Alt and Meta can be the SandFly
 * key too. Where Alt is the SandFly key, Alt pressed twice stays Play or pause, and Space held moves
 * to the previous item.
 */
object KeyboardPhoneOneHandedKeymap : KeymapDefaults() {
  override val defaults: Map<Int, KeyCombo> =
    buildMap {
      // Moving.
      put(R.string.keycombo_shortcut_navigate_next_default, plain(NONE, KeyEvent.KEYCODE_SPACE))
      put(
        R.string.keycombo_shortcut_navigate_previous_default,
        KeyCombo.modifierKeys(NONE, /* triggerModifierUsed= */ true)
          .withPressType(KeyCombo.PRESSED_TWICE),
      )
      put(R.string.keycombo_shortcut_navigate_first, plain(NONE, KeyEvent.KEYCODE_T))
      put(R.string.keycombo_shortcut_navigate_last, plain(NONE, KeyEvent.KEYCODE_B))
      put(R.string.keycombo_shortcut_global_scroll_forward_reading_menu, plain(NONE, KeyEvent.KEYCODE_L))
      put(R.string.keycombo_shortcut_global_scroll_backward_reading_menu, plain(NONE, KeyEvent.KEYCODE_J))
      put(R.string.keycombo_shortcut_global_adjust_reading_setting_next, plain(NONE, KeyEvent.KEYCODE_K))
      put(R.string.keycombo_shortcut_global_adjust_reading_settings_previous, plain(NONE, KeyEvent.KEYCODE_I))
      heldPair(
        R.string.keycombo_shortcut_navigate_next_heading,
        R.string.keycombo_shortcut_navigate_previous_heading,
        KeyEvent.KEYCODE_H,
      )
      heldPair(
        R.string.keycombo_shortcut_navigate_next_link,
        R.string.keycombo_shortcut_navigate_previous_link,
        KeyEvent.KEYCODE_U,
      )
      heldPair(
        R.string.keycombo_shortcut_navigate_next_control,
        R.string.keycombo_shortcut_navigate_previous_control,
        KeyEvent.KEYCODE_F,
      )
      heldPair(
        R.string.keycombo_shortcut_navigate_next_edit_field,
        R.string.keycombo_shortcut_navigate_previous_edit_field,
        KeyEvent.KEYCODE_E,
      )
      heldPair(
        R.string.keycombo_shortcut_navigate_next_graphic,
        R.string.keycombo_shortcut_navigate_previous_graphic,
        KeyEvent.KEYCODE_G,
      )

      // Browse mode: the single-key keymap's letters, held for backwards.
      put(
        R.string.keycombo_shortcut_other_toggle_browse_mode_extra,
        KeyCombo.modifierKeys(NONE, /* triggerModifierUsed= */ true)
          .withPressType(KeyCombo.HELD_DOWN),
      )
      browseHeldPair(
        R.string.keycombo_shortcut_navigate_next_aria_landmark,
        R.string.keycombo_shortcut_navigate_previous_aria_landmark,
        KeyEvent.KEYCODE_D,
      )
      browseHeldPair(
        R.string.keycombo_shortcut_navigate_next_button,
        R.string.keycombo_shortcut_navigate_previous_button,
        KeyEvent.KEYCODE_B,
      )
      browseHeldPair(
        R.string.keycombo_shortcut_navigate_next_checkbox,
        R.string.keycombo_shortcut_navigate_previous_checkbox,
        KeyEvent.KEYCODE_X,
      )
      browseHeldPair(
        R.string.keycombo_shortcut_navigate_next_combobox,
        R.string.keycombo_shortcut_navigate_previous_combobox,
        KeyEvent.KEYCODE_C,
      )
      browseHeldPair(
        R.string.keycombo_shortcut_navigate_next_link_extra,
        R.string.keycombo_shortcut_navigate_previous_link_extra,
        KeyEvent.KEYCODE_K,
      )
      browseHeldPair(
        R.string.keycombo_shortcut_navigate_next_list,
        R.string.keycombo_shortcut_navigate_previous_list,
        KeyEvent.KEYCODE_L,
      )
      browseHeldPair(
        R.string.keycombo_shortcut_navigate_next_list_item,
        R.string.keycombo_shortcut_navigate_previous_list_item,
        KeyEvent.KEYCODE_I,
      )
      browseHeldPair(
        R.string.keycombo_shortcut_navigate_next_radio,
        R.string.keycombo_shortcut_navigate_previous_radio,
        KeyEvent.KEYCODE_R,
      )
      browseHeldPair(
        R.string.keycombo_shortcut_navigate_next_table,
        R.string.keycombo_shortcut_navigate_previous_table,
        KeyEvent.KEYCODE_T,
      )
      browseHeldPair(
        R.string.keycombo_shortcut_navigate_next_visited_link,
        R.string.keycombo_shortcut_navigate_previous_visited_link,
        KeyEvent.KEYCODE_V,
      )
      browseHeldPair(
        R.string.keycombo_shortcut_navigate_next_unvisited_link,
        R.string.keycombo_shortcut_navigate_previous_unvisited_link,
        KeyEvent.KEYCODE_U,
      )
      browseHeldPair(R.string.keycombo_shortcut_navigate_next_heading_1, R.string.keycombo_shortcut_navigate_previous_heading_1, KeyEvent.KEYCODE_1)
      browseHeldPair(R.string.keycombo_shortcut_navigate_next_heading_2, R.string.keycombo_shortcut_navigate_previous_heading_2, KeyEvent.KEYCODE_2)
      browseHeldPair(R.string.keycombo_shortcut_navigate_next_heading_3, R.string.keycombo_shortcut_navigate_previous_heading_3, KeyEvent.KEYCODE_3)
      browseHeldPair(R.string.keycombo_shortcut_navigate_next_heading_4, R.string.keycombo_shortcut_navigate_previous_heading_4, KeyEvent.KEYCODE_4)
      browseHeldPair(R.string.keycombo_shortcut_navigate_next_heading_5, R.string.keycombo_shortcut_navigate_previous_heading_5, KeyEvent.KEYCODE_5)
      browseHeldPair(R.string.keycombo_shortcut_navigate_next_heading_6, R.string.keycombo_shortcut_navigate_previous_heading_6, KeyEvent.KEYCODE_6)

      // Acting.
      heldPair(
        R.string.keycombo_shortcut_perform_click,
        R.string.keycombo_shortcut_perform_long_click,
        KeyEvent.KEYCODE_ENTER,
      )
      put(
        R.string.keycombo_shortcut_global_play_pause_media,
        KeyCombo.modifierKeys(ALT, false).withPressType(KeyCombo.PRESSED_TWICE),
      )
      heldPair(R.string.keycombo_shortcut_global_back, R.string.keycombo_shortcut_global_home, KeyEvent.KEYCODE_DEL)
      heldPair(
        R.string.keycombo_shortcut_global_notifications,
        R.string.keycombo_shortcut_global_recents,
        KeyEvent.KEYCODE_N,
      )
      heldPair(
        R.string.keycombo_shortcut_other_talkback_context_menu,
        R.string.keycombo_shortcut_other_custom_actions,
        KeyEvent.KEYCODE_M,
      )
      heldPair(
        R.string.keycombo_shortcut_other_toggle_search,
        R.string.keycombo_shortcut_other_open_talkback_settings,
        KeyEvent.KEYCODE_S,
      )

      // Reading.
      heldPair(
        R.string.keycombo_shortcut_other_read_from_cursor_item,
        R.string.keycombo_shortcut_other_read_from_top,
        KeyEvent.KEYCODE_R,
      )
      put(R.string.keycombo_shortcut_global_announce_current_title, plain(NONE, KeyEvent.KEYCODE_W))
      heldPair(
        R.string.keycombo_shortcut_global_announce_current_time_and_date,
        R.string.keycombo_shortcut_global_announce_battery_state,
        KeyEvent.KEYCODE_D,
      )
      heldPair(
        R.string.keycombo_shortcut_other_repeat_last_spoken_phrase,
        R.string.keycombo_shortcut_other_copy_last_spoken_phrase,
        KeyEvent.KEYCODE_X,
      )
      put(R.string.keycombo_shortcut_global_describe_image, plain(NONE, KeyEvent.KEYCODE_A))
      put(R.string.keycombo_shortcut_global_hide_or_show_screen, plain(NONE, KeyEvent.KEYCODE_Z))

      // SandFly and the keyboard.
      heldPair(
        R.string.keycombo_shortcut_other_show_keyboard_shortcuts_dialog,
        R.string.keycombo_shortcut_toggle_pass_keys_to_app,
        KeyEvent.KEYCODE_Q,
      )
      put(R.string.keycombo_shortcut_global_toggle_key_combo_pass_through_once, plain(NONE, KeyEvent.KEYCODE_P))
      // With keyboard input off, every key but this one goes to the app, so it can't be a single key.
      put(R.string.keycombo_shortcut_toggle_keyboard_input, sandFly(NONE, KeyEvent.KEYCODE_P))
      // Keyboard practice speaks each key and its command: K for keys.
      put(R.string.keycombo_shortcut_toggle_key_practice, held(KeyEvent.KEYCODE_K))
      // A touch held on the focused item while V is held, as for recording a voice message.
      put(R.string.keycombo_shortcut_touch_hold_focus, plain(NONE, KeyEvent.KEYCODE_V))
    }

  // Touch can be locked from the keyboard, next to Z, which hides the screen. In text fields, with
  // the SandFly keyboard, the SandFly key with O searches emoji, with C turns editing mode on or off
  // and with Y spells the password field, and Alt + Space chooses a symbol, as in the single-key
  // keymap.
  override val commandDefaults: Map<Int, KeyCombo> =
    mapOf(
      R.string.shortcut_value_toggle_touch_lock to held(KeyEvent.KEYCODE_Z),
      R.string.shortcut_value_search_emoji to sandFly(NONE, KeyEvent.KEYCODE_O),
      R.string.shortcut_value_toggle_editing_mode to sandFly(NONE, KeyEvent.KEYCODE_C),
      R.string.shortcut_value_spell_password_field to sandFly(NONE, KeyEvent.KEYCODE_Y),
      R.string.shortcut_value_choose_symbol to editing(ALT, KeyEvent.KEYCODE_SPACE),
    )

  // Where Alt is the SandFly key, as in the keyboard phone keymap.
  override val typingCommandDefaults: Map<Int, KeyCombo> = KeyboardPhoneKeymap.typingCommandDefaults

  // Where Alt is the SandFly key, Alt pressed twice stays Play or pause, and Space held moves to the
  // previous item.
  override val fallbackDefaults: Map<Int, KeyCombo> =
    mapOf(R.string.keycombo_shortcut_navigate_previous_default to held(KeyEvent.KEYCODE_SPACE))

  /** [keyCode] held down on its own, outside text fields being edited. */
  private fun held(keyCode: Int): KeyCombo = plain(NONE, keyCode).withPressType(KeyCombo.HELD_DOWN)

  /** Puts [keyCode] for [pressed] and [keyCode] held down for [heldDown]. */
  private fun MutableMap<Int, KeyCombo>.heldPair(pressed: Int, heldDown: Int, keyCode: Int) {
    put(pressed, plain(NONE, keyCode))
    put(heldDown, held(keyCode))
  }

  /** Puts [keyCode] for [next] and [keyCode] held down for [previous], only in browse mode. */
  private fun MutableMap<Int, KeyCombo>.browseHeldPair(next: Int, previous: Int, keyCode: Int) {
    put(next, inBrowseMode(NONE, keyCode))
    put(previous, held(keyCode).withInBrowseMode(true))
  }
}
