/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.screenreader.individualfeedback

import android.content.SharedPreferences
import io.github.aaron_gh.sandfly.screenreader.R

/**
 * One sound or vibration the user can turn off on its own. [resourceNames] are resource entry names
 * rather than IDs, because IDs change between builds and the braille sounds live in a module
 * talkback cannot see. An item can cover more than one resource, like the eight radial menu notes.
 */
data class FeedbackItem(val key: String, val title: Int, val resourceNames: List<String>) {
  constructor(key: String, title: Int) : this(key, title, listOf(key))
}

/**
 * Settings for turning single sounds and vibrations off while sound feedback and vibration feedback
 * stay on. Everything is on by default, and only the items the user turned off are stored.
 */
object IndividualFeedbackSettings {
  const val PREF_MUTED_SOUNDS = "pref_individual_muted_sounds"
  const val PREF_MUTED_VIBRATIONS = "pref_individual_muted_vibrations"

  /** The Actions available sound, for items with actions of their app. */
  const val ACTIONS_AVAILABLE = "actions_available"

  /** The sound after emoji names, with Verbosity > After emoji names set to Play a sound. */
  const val EMOJI = "emoji"

  /**
   * The sound when the phone is unlocked. It has no file of SandFly's own, so it plays only when the
   * sound theme gives it one.
   */
  const val UNLOCK = "unlock"

  private const val SCROLL_SOUND = "scroll_tone"

  /** Focus on a password field. */
  const val PASSWORD_FIELD = "password_field"

  /** Focus on a field that must be filled in. */
  const val REQUIRED_FIELD = "required_field"

  /** A progress bar that SandFly follows moved on. */
  const val PROGRESS_CHANGED = "progress_changed"

  /** A notification dismissed by the user, and all of them dismissed with Clear all. */
  const val NOTIFICATION_REMOVED = "notification_removed"
  const val NOTIFICATIONS_CLEARED = "notifications_cleared"

  /**
   * A charger connected or disconnected, with Verbosity > Announce charging started or stopped set
   * to Play sound, and the battery becoming low.
   */
  const val CHARGING_STARTED = "charging_started"
  const val CHARGING_STOPPED = "charging_stopped"
  const val BATTERY_LOW = "battery_low"

  /** Quick Tasks ended by running out of time. */
  const val QUICK_TASKS_ENDED = "quick_tasks_ended"

  /** Drag and drop, with Verbosity > Announce drag and drop set to Play sound. */
  val DRAG_SOUNDS =
    listOf(
      FeedbackItem("drag_started", R.string.individual_sound_drag_started),
      FeedbackItem("drag_dropped", R.string.individual_sound_drag_dropped),
      FeedbackItem("drag_cancelled", R.string.individual_sound_drag_cancelled),
    )

  /** Sounds without a file of SandFly's own, which play only when the sound theme gives them one. */
  @JvmField val NO_BUILT_IN_SOUND: Set<String> = setOf(UNLOCK)

  /** SandFly AI's agent sounds, which builds without SandFly AI leave out. */
  val AGENT_SOUNDS =
    listOf(
      FeedbackItem("agentic_interaction_start", R.string.individual_sound_agentic_interaction_start),
      FeedbackItem(
        "agentic_interaction_complete",
        R.string.individual_sound_agentic_interaction_complete,
      ),
      FeedbackItem("agentic_interaction_ask", R.string.individual_sound_agentic_interaction_ask),
      FeedbackItem(
        "agentic_interaction_sensitive_stop",
        R.string.individual_sound_agentic_interaction_sensitive_stop,
      ),
      FeedbackItem("agentic_interaction_fail", R.string.individual_sound_agentic_interaction_fail),
    )

  /** The vibrations of the agent sounds. */
  val AGENT_SOUND_VIBRATIONS = AGENT_SOUNDS.map { FeedbackItem("${it.key}_pattern", it.title) }

  val SOUNDS =
    listOf(
      FeedbackItem("focus", R.string.individual_sound_focus),
      FeedbackItem("focus_actionable", R.string.individual_sound_focus_actionable),
      FeedbackItem(ACTIONS_AVAILABLE, R.string.individual_sound_actions_available),
      FeedbackItem("view_entered", R.string.individual_sound_view_entered),
      FeedbackItem("tick", R.string.individual_sound_tick),
      FeedbackItem("long_clicked", R.string.individual_sound_long_clicked),
      *DRAG_SOUNDS.toTypedArray(),
      FeedbackItem("scroll_tone", R.string.individual_sound_scroll_tone),
      FeedbackItem(PROGRESS_CHANGED, R.string.individual_sound_progress_changed),
      FeedbackItem("chime_up", R.string.individual_sound_chime_up),
      FeedbackItem("chime_down", R.string.individual_sound_chime_down),
      FeedbackItem("complete", R.string.individual_sound_complete),
      FeedbackItem("window_state", R.string.individual_sound_window_state),
      FeedbackItem("next_reading_control", R.string.individual_sound_next_reading_control),
      FeedbackItem(
        "previous_reading_control",
        R.string.individual_sound_previous_reading_control,
      ),
      FeedbackItem("edge_gesture_bottom", R.string.individual_sound_edge_gesture_bottom),
      FeedbackItem("edge_gesture_middle", R.string.individual_sound_edge_gesture_middle),
      FeedbackItem("edge_gesture_top", R.string.individual_sound_edge_gesture_top),
      FeedbackItem("insertion_point_moved", R.string.individual_sound_insertion_point_moved),
      FeedbackItem("column_wrap", R.string.individual_sound_column_wrap),
      FeedbackItem("column_wrap_back", R.string.individual_sound_column_wrap_back),
      FeedbackItem("wrap_around", R.string.title_pref_wrap_around),
      *AGENT_SOUNDS.toTypedArray(),
      FeedbackItem("typo", R.string.individual_sound_typo),
      FeedbackItem("hyperlink", R.string.individual_sound_hyperlink),
      FeedbackItem("formatting", R.string.individual_sound_formatting),
      FeedbackItem(PASSWORD_FIELD, R.string.individual_sound_password_field),
      FeedbackItem(REQUIRED_FIELD, R.string.individual_sound_required_field),
      FeedbackItem(EMOJI, R.string.individual_sound_emoji),
      FeedbackItem("screen_off", R.string.individual_sound_screen_off),
      FeedbackItem("screen_on", R.string.individual_sound_screen_on),
      FeedbackItem(UNLOCK, R.string.individual_sound_unlock),
      FeedbackItem("screen_hidden", R.string.individual_sound_screen_hidden),
      FeedbackItem("screen_shown", R.string.individual_sound_screen_shown),
      FeedbackItem("loading", R.string.individual_sound_loading),
      FeedbackItem("model_loading", R.string.individual_sound_model_loading),
      FeedbackItem("browse_mode_on_v4_2", R.string.individual_sound_browse_mode_on),
      FeedbackItem("browse_mode_off_v4_2", R.string.individual_sound_browse_mode_off),
      FeedbackItem("keyboard_opened", R.string.individual_sound_keyboard_opened),
      FeedbackItem("keyboard_closed", R.string.individual_sound_keyboard_closed),
      FeedbackItem("sandfly_notification", R.string.individual_sound_sandfly_notification),
      FeedbackItem(NOTIFICATION_REMOVED, R.string.individual_sound_notification_removed),
      FeedbackItem(NOTIFICATIONS_CLEARED, R.string.individual_sound_notifications_cleared),
      FeedbackItem("full_charge", R.string.individual_sound_full_charge),
      FeedbackItem(CHARGING_STARTED, R.string.individual_sound_charging_started),
      FeedbackItem(CHARGING_STOPPED, R.string.individual_sound_charging_stopped),
      FeedbackItem(BATTERY_LOW, R.string.individual_sound_battery_low),
      FeedbackItem(QUICK_TASKS_ENDED, R.string.individual_sound_quick_tasks_ended),
      FeedbackItem(
        "radial_menu",
        R.string.individual_sound_radial_menu,
        (1..8).map { "radial_menu_$it" },
      ),
      FeedbackItem("display_connected", R.string.individual_sound_display_connected),
      FeedbackItem("display_disconnected", R.string.individual_sound_display_disconnected),
      FeedbackItem("double_beep", R.string.individual_sound_double_beep),
      FeedbackItem("turn_on", R.string.individual_sound_turn_on),
      FeedbackItem("turn_off", R.string.individual_sound_turn_off),
      FeedbackItem("calibration_done", R.string.individual_sound_calibration_done),
      FeedbackItem("control_button", R.string.individual_sound_control_button),
      FeedbackItem("control_checkbox", R.string.individual_sound_control_checkbox),
      FeedbackItem("control_radio_button", R.string.individual_sound_control_radio_button),
      FeedbackItem("control_edit_text", R.string.individual_sound_control_edit_text),
      FeedbackItem("control_combo_box", R.string.individual_sound_control_combo_box),
      FeedbackItem("control_slider", R.string.individual_sound_control_slider),
      FeedbackItem("control_progress_bar", R.string.individual_sound_control_progress_bar),
      FeedbackItem("control_link", R.string.individual_sound_control_link),
      FeedbackItem("control_image", R.string.individual_sound_control_image),
      FeedbackItem("control_clock", R.string.individual_sound_control_clock),
      FeedbackItem("control_tab", R.string.individual_sound_control_tab),
      FeedbackItem("control_menu_item", R.string.individual_sound_control_menu_item),
      FeedbackItem("control_list_item", R.string.individual_sound_control_list_item),
      FeedbackItem("control_tree_item", R.string.individual_sound_control_tree_item),
    )

  /**
   * The braille keyboard's vibrations, which play without a sound. Their switches are named after
   * the vibrations, as sound themes name them.
   */
  val BRAILLE_KEYBOARD_VIBRATIONS =
    listOf(
      FeedbackItem("braille_keyboard_character", R.string.individual_vibration_braille_character),
      FeedbackItem(
        BRAILLE_SPACE_VIBRATION,
        R.string.individual_vibration_braille_space_or_cursor,
      ),
      FeedbackItem(BRAILLE_DELETE_VIBRATION, R.string.individual_vibration_braille_delete),
      FeedbackItem("braille_keyboard_new_line", R.string.individual_vibration_braille_new_line),
      FeedbackItem("braille_keyboard_hold", R.string.individual_vibration_braille_hold),
      FeedbackItem("braille_keyboard_gesture", R.string.individual_vibration_braille_gesture),
      FeedbackItem(
        "braille_keyboard_nothing_to_delete",
        R.string.individual_vibration_braille_nothing_to_delete,
      ),
    )

  /**
   * The taps of an edge gesture sliding back. The switch once also turned off the clicks of the
   * stages, which now have switches of their own.
   */
  val EDGE_GESTURE_VIBRATIONS =
    FeedbackItem(
      "edge_gesture_pattern",
      R.string.individual_vibration_edge_gesture_back,
      listOf("edge_swipe_back_pattern", "edge_swipe_cancel_pattern"),
    )

  /** The vibrations of the edge gesture sounds, which watches leave out. */
  val EDGE_GESTURE_SOUND_VIBRATIONS =
    listOf(
      FeedbackItem("edge_gesture_bottom_pattern", R.string.individual_sound_edge_gesture_bottom),
      FeedbackItem("edge_gesture_middle_pattern", R.string.individual_sound_edge_gesture_middle),
      FeedbackItem("edge_gesture_top_pattern", R.string.individual_sound_edge_gesture_top),
    )

  /**
   * One switch for each sound's vibration, in the same order and with the same titles as the
   * sounds, one for announcements and one for each of the braille keyboard's vibrations, which
   * vibrate without a sound.
   */
  val VIBRATIONS =
    listOf(
      FeedbackItem("view_hovered_pattern", R.string.individual_vibration_focus),
      FeedbackItem("view_actionable_pattern", R.string.individual_vibration_focus_actionable),
      FeedbackItem("${ACTIONS_AVAILABLE}_pattern", R.string.individual_sound_actions_available),
      FeedbackItem("view_entered_pattern", R.string.individual_sound_view_entered),
      FeedbackItem("view_clicked_pattern", R.string.individual_vibration_clicked),
      FeedbackItem("view_long_clicked_pattern", R.string.individual_vibration_long_clicked),
      *DRAG_SOUNDS.map { FeedbackItem("${it.key}_pattern", it.title) }.toTypedArray(),
      FeedbackItem(
        "scroll_pattern",
        R.string.individual_sound_scroll_tone,
        listOf("scroll_pattern", "scroll_item_pattern"),
      ),
      FeedbackItem("${PROGRESS_CHANGED}_pattern", R.string.individual_sound_progress_changed),
      FeedbackItem("list_entered_pattern", R.string.individual_sound_chime_up),
      FeedbackItem("list_exited_pattern", R.string.individual_sound_chime_down),
      FeedbackItem("complete_pattern", R.string.individual_sound_complete),
      FeedbackItem("window_state_pattern", R.string.individual_vibration_window_state),
      FeedbackItem(
        "next_reading_control_pattern",
        R.string.individual_sound_next_reading_control,
      ),
      FeedbackItem(
        "previous_reading_control_pattern",
        R.string.individual_sound_previous_reading_control,
      ),
      *EDGE_GESTURE_SOUND_VIBRATIONS.toTypedArray(),
      FeedbackItem(
        "insertion_point_moved_pattern",
        R.string.individual_sound_insertion_point_moved,
      ),
      FeedbackItem("column_wrap_pattern", R.string.individual_sound_column_wrap),
      FeedbackItem("column_wrap_back_pattern", R.string.individual_sound_column_wrap_back),
      FeedbackItem("wrap_around_pattern", R.string.title_pref_wrap_around),
      *AGENT_SOUND_VIBRATIONS.toTypedArray(),
      FeedbackItem("typo_pattern", R.string.individual_vibration_typo),
      FeedbackItem("hyperlink_pattern", R.string.individual_sound_hyperlink),
      FeedbackItem("formatting_pattern", R.string.individual_sound_formatting),
      FeedbackItem("${PASSWORD_FIELD}_pattern", R.string.individual_sound_password_field),
      FeedbackItem("${REQUIRED_FIELD}_pattern", R.string.individual_sound_required_field),
      FeedbackItem("${EMOJI}_pattern", R.string.individual_sound_emoji),
      FeedbackItem("screen_off_pattern", R.string.individual_sound_screen_off),
      FeedbackItem("screen_on_pattern", R.string.individual_sound_screen_on),
      FeedbackItem("${UNLOCK}_pattern", R.string.individual_sound_unlock),
      FeedbackItem("screen_hidden_pattern", R.string.individual_sound_screen_hidden),
      FeedbackItem("screen_shown_pattern", R.string.individual_sound_screen_shown),
      FeedbackItem("loading_pattern", R.string.individual_sound_loading),
      FeedbackItem("model_loading_pattern", R.string.individual_sound_model_loading),
      FeedbackItem("browse_mode_on_pattern", R.string.individual_sound_browse_mode_on),
      FeedbackItem("browse_mode_off_pattern", R.string.individual_sound_browse_mode_off),
      FeedbackItem("keyboard_opened_pattern", R.string.individual_sound_keyboard_opened),
      FeedbackItem("keyboard_closed_pattern", R.string.individual_sound_keyboard_closed),
      FeedbackItem(
        "sandfly_notification_pattern",
        R.string.individual_sound_sandfly_notification,
      ),
      FeedbackItem(
        "${NOTIFICATION_REMOVED}_pattern",
        R.string.individual_sound_notification_removed,
      ),
      FeedbackItem(
        "${NOTIFICATIONS_CLEARED}_pattern",
        R.string.individual_sound_notifications_cleared,
      ),
      FeedbackItem("full_charge_pattern", R.string.individual_sound_full_charge),
      FeedbackItem("${CHARGING_STARTED}_pattern", R.string.individual_sound_charging_started),
      FeedbackItem("${CHARGING_STOPPED}_pattern", R.string.individual_sound_charging_stopped),
      FeedbackItem("${BATTERY_LOW}_pattern", R.string.individual_sound_battery_low),
      FeedbackItem("${QUICK_TASKS_ENDED}_pattern", R.string.individual_sound_quick_tasks_ended),
      FeedbackItem(
        "radial_menu_pattern",
        R.string.individual_sound_radial_menu,
        (1..8).map { "radial_menu_${it}_pattern" },
      ),
      FeedbackItem("display_connected_pattern", R.string.individual_sound_display_connected),
      FeedbackItem("display_disconnected_pattern", R.string.individual_sound_display_disconnected),
      FeedbackItem("double_beep_pattern", R.string.individual_sound_double_beep),
      FeedbackItem("turn_on_pattern", R.string.individual_sound_turn_on),
      FeedbackItem("turn_off_pattern", R.string.individual_sound_turn_off),
      FeedbackItem("calibration_done_pattern", R.string.individual_sound_calibration_done),
      FeedbackItem("notification_pattern", R.string.individual_vibration_notification),
      EDGE_GESTURE_VIBRATIONS,
      *BRAILLE_KEYBOARD_VIBRATIONS.toTypedArray(),
      FeedbackItem("control_button_pattern", R.string.individual_sound_control_button),
      FeedbackItem("control_checkbox_pattern", R.string.individual_sound_control_checkbox),
      FeedbackItem("control_radio_button_pattern", R.string.individual_sound_control_radio_button),
      FeedbackItem("control_edit_text_pattern", R.string.individual_sound_control_edit_text),
      FeedbackItem("control_combo_box_pattern", R.string.individual_sound_control_combo_box),
      FeedbackItem("control_slider_pattern", R.string.individual_sound_control_slider),
      FeedbackItem(
        "control_progress_bar_pattern",
        R.string.individual_sound_control_progress_bar,
      ),
      FeedbackItem("control_image_pattern", R.string.individual_sound_control_image),
      FeedbackItem("control_clock_pattern", R.string.individual_sound_control_clock),
      FeedbackItem("control_tab_pattern", R.string.individual_sound_control_tab),
      FeedbackItem("control_menu_item_pattern", R.string.individual_sound_control_menu_item),
      FeedbackItem("control_list_item_pattern", R.string.individual_sound_control_list_item),
      FeedbackItem("control_tree_item_pattern", R.string.individual_sound_control_tree_item),
    )

  /**
   * The Selection vibration switch from before every sound had its own vibration. Selection now
   * plays the vibration of its sound, the actionable focus vibration.
   */
  private const val OLD_SELECTION_VIBRATION = "view_focused_or_selected_pattern"
  private const val SELECTION_VIBRATION = "view_actionable_pattern"

  /**
   * Screen off used to play the volume beep and its vibration, under switches named Volume change,
   * though no volume change plays them. Set once screen off has been given those switches' state.
   */
  private const val OLD_VOLUME_SOUND = "volume_beep"
  private const val OLD_VOLUME_VIBRATION = "volume_pattern"
  private const val PREF_SCREEN_OFF_SPLIT = "pref_individual_screen_off_split"

  /**
   * The Edge gestures vibration switch turned off every edge gesture vibration. Set once the
   * stages' own switches have been given its state.
   */
  private const val PREF_EDGE_GESTURE_SPLIT = "pref_individual_edge_gesture_split"

  /**
   * The edge gesture sounds were first named start, middle and end, for the first stage, the second
   * stage and lifting. Their switches, sound and vibration, by their new names: the first stage is
   * now the middle and the second the top, and lifting plays nothing. Set once they are renamed.
   */
  private val OLD_EDGE_GESTURE_SWITCHES =
    mapOf(
      "edge_gesture_start" to "edge_gesture_middle",
      "edge_gesture_middle" to "edge_gesture_top",
      "edge_gesture_end" to null,
    )
  private const val PREF_EDGE_GESTURE_POSITIONS = "pref_individual_edge_gesture_positions"

  /**
   * The braille keyboard's space vibration also played for delete. Set once delete's own switch has
   * been given its state.
   */
  private const val BRAILLE_SPACE_VIBRATION = "braille_keyboard_space"
  private const val BRAILLE_DELETE_VIBRATION = "braille_keyboard_delete"
  private const val PREF_BRAILLE_DELETE_SPLIT = "pref_individual_braille_delete_split"

  /**
   * Progress bars played the Scroll sound before they had Progress changed. Set once Progress
   * changed has been given the Scroll switch's state.
   */
  private const val PREF_PROGRESS_SPLIT = "pref_individual_progress_split"

  /**
   * Carries over switches that no longer exist, once: if Selection was turned off, the vibration
   * selection now plays is turned off instead. If Volume change was turned off, which only
   * silenced screen off, Screen off is turned off instead. If Edge gestures was turned off, the
   * vibrations of the edge gesture sounds are turned off too. And the edge gesture switches of their
   * first names are renamed. If the braille keyboard's space vibration was turned off, its delete
   * vibration is turned off too. If the Scroll sound was turned off, Progress changed is too.
   */
  fun migrate(prefs: SharedPreferences) {
    val muted = stringSet(prefs, PREF_MUTED_VIBRATIONS)
    if (OLD_SELECTION_VIBRATION in muted) {
      prefs
        .edit()
        .putStringSet(PREF_MUTED_VIBRATIONS, muted - OLD_SELECTION_VIBRATION + SELECTION_VIBRATION)
        .apply()
    }
    if (!prefs.getBoolean(PREF_SCREEN_OFF_SPLIT, false)) {
      val mutedSounds = stringSet(prefs, PREF_MUTED_SOUNDS)
      val mutedVibrations = stringSet(prefs, PREF_MUTED_VIBRATIONS)
      prefs
        .edit()
        .putStringSet(
          PREF_MUTED_SOUNDS,
          if (OLD_VOLUME_SOUND in mutedSounds) mutedSounds - OLD_VOLUME_SOUND + "screen_off"
          else mutedSounds,
        )
        .putStringSet(
          PREF_MUTED_VIBRATIONS,
          if (OLD_VOLUME_VIBRATION in mutedVibrations) {
            mutedVibrations - OLD_VOLUME_VIBRATION + "screen_off_pattern"
          } else {
            mutedVibrations
          },
        )
        .putBoolean(PREF_SCREEN_OFF_SPLIT, true)
        .apply()
    }
    if (!prefs.getBoolean(PREF_EDGE_GESTURE_POSITIONS, false)) {
      // Only switches set while they had the old names are renamed. Before that, the split below
      // gives the new names.
      val renamed = prefs.getBoolean(PREF_EDGE_GESTURE_SPLIT, false)
      prefs
        .edit()
        .putStringSet(
          PREF_MUTED_SOUNDS,
          renameEdgeGestureSwitches(stringSet(prefs, PREF_MUTED_SOUNDS), renamed, ""),
        )
        .putStringSet(
          PREF_MUTED_VIBRATIONS,
          renameEdgeGestureSwitches(stringSet(prefs, PREF_MUTED_VIBRATIONS), renamed, "_pattern"),
        )
        .putBoolean(PREF_EDGE_GESTURE_POSITIONS, true)
        .apply()
    }
    if (!prefs.getBoolean(PREF_EDGE_GESTURE_SPLIT, false)) {
      val mutedVibrations = stringSet(prefs, PREF_MUTED_VIBRATIONS)
      prefs
        .edit()
        .putStringSet(
          PREF_MUTED_VIBRATIONS,
          if (EDGE_GESTURE_VIBRATIONS.key in mutedVibrations) {
            mutedVibrations + EDGE_GESTURE_SOUND_VIBRATIONS.map { it.key }
          } else {
            mutedVibrations
          },
        )
        .putBoolean(PREF_EDGE_GESTURE_SPLIT, true)
        .apply()
    }
    if (!prefs.getBoolean(PREF_BRAILLE_DELETE_SPLIT, false)) {
      val mutedVibrations = stringSet(prefs, PREF_MUTED_VIBRATIONS)
      prefs
        .edit()
        .putStringSet(
          PREF_MUTED_VIBRATIONS,
          if (BRAILLE_SPACE_VIBRATION in mutedVibrations) {
            mutedVibrations + BRAILLE_DELETE_VIBRATION
          } else {
            mutedVibrations
          },
        )
        .putBoolean(PREF_BRAILLE_DELETE_SPLIT, true)
        .apply()
    }
    if (!prefs.getBoolean(PREF_PROGRESS_SPLIT, false)) {
      val mutedSounds = stringSet(prefs, PREF_MUTED_SOUNDS)
      prefs
        .edit()
        .putStringSet(
          PREF_MUTED_SOUNDS,
          if (SCROLL_SOUND in mutedSounds) mutedSounds + PROGRESS_CHANGED else mutedSounds,
        )
        .putBoolean(PREF_PROGRESS_SPLIT, true)
        .apply()
    }
  }

  private fun renameEdgeGestureSwitches(
    muted: Set<String>,
    rename: Boolean,
    suffix: String,
  ): Set<String> {
    if (!rename) {
      return muted
    }
    val old = OLD_EDGE_GESTURE_SWITCHES.mapKeys { it.key + suffix }
    return muted.filter { it !in old }.toSet() +
      muted.mapNotNull { name -> old[name]?.let { it + suffix } }
  }

  fun isSoundOn(prefs: SharedPreferences, item: FeedbackItem): Boolean =
    item.key !in stringSet(prefs, PREF_MUTED_SOUNDS)

  fun setSoundOn(prefs: SharedPreferences, item: FeedbackItem, on: Boolean) =
    setOn(prefs, PREF_MUTED_SOUNDS, item, on)

  fun isVibrationOn(prefs: SharedPreferences, item: FeedbackItem): Boolean =
    item.key !in stringSet(prefs, PREF_MUTED_VIBRATIONS)

  fun setVibrationOn(prefs: SharedPreferences, item: FeedbackItem, on: Boolean) =
    setOn(prefs, PREF_MUTED_VIBRATIONS, item, on)

  /** Resource names of the sounds that are turned off, for the feedback controller. */
  fun mutedSoundResources(prefs: SharedPreferences): Set<String> =
    mutedResources(prefs, PREF_MUTED_SOUNDS, SOUNDS)

  /** Resource names of the vibration patterns that are turned off, for the feedback controller. */
  fun mutedVibrationResources(prefs: SharedPreferences): Set<String> =
    mutedResources(prefs, PREF_MUTED_VIBRATIONS, VIBRATIONS)

  private fun setOn(prefs: SharedPreferences, pref: String, item: FeedbackItem, on: Boolean) {
    val muted = stringSet(prefs, pref)
    prefs.edit().putStringSet(pref, if (on) muted - item.key else muted + item.key).apply()
  }

  private fun mutedResources(
    prefs: SharedPreferences,
    pref: String,
    items: List<FeedbackItem>,
  ): Set<String> {
    val muted = stringSet(prefs, pref)
    return items.filter { it.key in muted }.flatMap { it.resourceNames }.toSet()
  }

  // Copied, because the set the preferences return must not be changed.
  private fun stringSet(prefs: SharedPreferences, pref: String): Set<String> =
    prefs.getStringSet(pref, null)?.toSet() ?: emptySet()
}
