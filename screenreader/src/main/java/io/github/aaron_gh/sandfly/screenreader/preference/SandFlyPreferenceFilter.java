/*
 * Copyright (C) 2020 The Android Open Source Project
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
package io.github.aaron_gh.sandfly.screenreader.preference;

import android.content.Context;
import android.text.TextUtils;
import androidx.annotation.IntDef;
import androidx.preference.Preference;
import androidx.preference.PreferenceGroup;
import androidx.preference.PreferenceScreen;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.actor.ImageCaptioner;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiConfiguration;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.gesture.AndroidGestureNavigation;
import io.github.aaron_gh.sandfly.screenreader.gesture.SwipesBeforeLift;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.tv.TvTutorialInitiator;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.tv.VendorConfigReader;
import io.github.aaron_gh.sandfly.utils.BuildConfig;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.SettingsUtils;
import io.github.aaron_gh.sandfly.utils.monitor.InputDeviceMonitor;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Filters TalkBack preferences by feature flag. It will hide the preference if device doesn't
 * support the related feature.
 */
public class SandFlyPreferenceFilter {
  /** Flags to filter TalkBack preference setting. */
  @IntDef({
    HIDDEN_ON_TV,
    HIDDEN_ON_TV_NO_KEYBOARD,
    HIDDEN_ON_WATCH,
    SHOWN_ON_WATCH_ONLY,
    HIDDEN_NO_VIBRATION,
    HIDDEN_SETUP,
    HIDE_NO_PROXIMITY_SENSOR,
    HIDE_HAS_VOLUME_KEY,
    HIDE_NO_BRAILLE_KEYBOARD,
    HIDE_NO_BRAILLE_DISPLAY,
    HIDE_IF_NO_USER_DISABLING_OF_GLOBAL_ANIMATIONS,
    SHOW_IF_MULTI_FINGER,
    SHOW_IF_FINGER_PRINT,
    SHOW_SYSTEM_ACTION,
    SHOW_IF_MULTI_FINGER_TAP_AND_HOLD,
    SHOW_IF_SERVICE_GESTURE_DETECTION,
    SHOW_FOCUS_INDICATOR,
    HIDE_NO_ACCESSIBILITY_AUDIO_STREAM,
    HIDDEN_NO_MEDIA_CONTROL,
    HIDDEN_ON_RELEASE_BUILD,
    HIDE_ICON_DETECTION,
    HIDE_MULTIPLE_GESTURE_SET,
    HIDE_GEMINI_SETTINGS,
    HIDE_SERVER_SIDE_GEMINI,
    HIDE_FEATURE_TABLE_NAVIGATION_ROW_OR_COLUMN,
    HIDE_FEATURE_TABLE_NAVIGATION_ROW_AND_COLUMN,
    HIDE_SCREEN_OVERVIEW,
    HIDE_FEATURE_FORMATTING_SUMMARY,
    HIDE_FEATURE_FORMATTING_INLINE,
    HIDDEN_ON_XR,
    HIDDEN_TYPING_LATENCY_SETTING,
    HIDDEN_TOUCH_LATENCY_SETTING,
    HIDDEN
  })
  @Retention(RetentionPolicy.SOURCE)
  private @interface FilterFlag {}

  /** Flag to hide preference in all cases. */
  private static final int HIDDEN = Integer.MAX_VALUE;
  /** Flag to hide preference on TV. */
  private static final int HIDDEN_ON_TV = 0x02;
  /** Flag to hide preference on TV when no physical keyboard is connected. */
  private static final int HIDDEN_ON_TV_NO_KEYBOARD = 0x80;
  /** Flag to hide preference on watch. */
  private static final int HIDDEN_ON_WATCH = 0x08;
  /** Flag to hide preference on everything but a watch. */
  private static final int SHOWN_ON_WATCH_ONLY = 0x01;
  /** Flag to hide preference if the device doesn't support vibration. */
  private static final int HIDDEN_NO_VIBRATION = 0x10;
  /** Flag to hide preference during device setup. */
  private static final int HIDDEN_SETUP = 0x20;
  /** Flag to hide preference if no proximity sensor. */
  private static final int HIDE_NO_PROXIMITY_SENSOR = 0x100;
  /** Flag to hide volume settings if system supports volume keys. */
  private static final int HIDE_HAS_VOLUME_KEY = 0x200;
  /** Flag to hide Braille keyboard if system doesn't support it. */
  private static final int HIDE_NO_BRAILLE_KEYBOARD = 0x400;
  /** Flag to hide if system doesn't support multi-finger gesture. */
  private static final int SHOW_IF_MULTI_FINGER = 0x800;
  /** Flag to hide finger print gesture when finger print is not supported. */
  private static final int SHOW_IF_FINGER_PRINT = 0x1000;
  /** Flag to show system action. */
  private static final int SHOW_SYSTEM_ACTION = 0x2000;
  /** Flag to show multi-finger gesture extended. */
  private static final int SHOW_IF_MULTI_FINGER_TAP_AND_HOLD = 0x4000;
  /** Flag to hide gestures that only TalkBack's own gesture detection recognizes. */
  private static final int SHOW_IF_SERVICE_GESTURE_DETECTION = 0x40;
  /** Flag to show focus indicator. */
  private static final int SHOW_FOCUS_INDICATOR = 0x8000;
  /** Flag to hide if the runtime is a release build. */
  private static final int HIDDEN_ON_RELEASE_BUILD = 0x10000;
  /** Flag to hide Braille display if system doesn't support it. */
  private static final int HIDE_NO_BRAILLE_DISPLAY = 0x20000;

  private static final int HIDE_NO_ACCESSIBILITY_AUDIO_STREAM = 0x40000;
  /** Flag to hide media control (play/pause) if system doesn't support it. */
  private static final int HIDDEN_NO_MEDIA_CONTROL = 0x80000;
  /** Flag to hide if no animation control capability. */
  private static final int HIDE_IF_NO_USER_DISABLING_OF_GLOBAL_ANIMATIONS = 0x100000;
  /** Flag to hide icon detection if system doesn't support it. */
  private static final int HIDE_ICON_DETECTION = 0x200000;

  private static final int HIDE_MULTIPLE_GESTURE_SET = 0x400000;
  private static final int HIDE_GEMINI_SETTINGS = 0x800000;
  private static final int HIDE_SERVER_SIDE_GEMINI = 0x1000000;
  private static final int HIDE_SCREEN_OVERVIEW = 0x2000000;
  public static final boolean DISABLE_FREQUENT_UPDATE_UI = true;
  private static final int HIDE_FREQUENT_UPDATE_UI_FLAG =
      (DISABLE_FREQUENT_UPDATE_UI ? HIDDEN : HIDDEN_ON_WATCH);
  private static final int HIDE_FEATURE_TABLE_NAVIGATION_ROW_OR_COLUMN = 0x4000000;
  private static final int HIDE_FEATURE_TABLE_NAVIGATION_ROW_AND_COLUMN = 0x8000000;
  private static final int HIDE_FEATURE_FORMATTING_SUMMARY = 0x10000000;
  private static final int HIDE_FEATURE_FORMATTING_INLINE = 0x20000000;

  /** Flag to hide preference on XR Device. */
  private static final int HIDDEN_ON_XR = 0x40000000;

  private static final int HIDDEN_TYPING_LATENCY_SETTING = 0x80000000;
  private static final int HIDDEN_TOUCH_LATENCY_SETTING = 0x4;

  /** List TalkBack preferences that do not appear on all devices. */
  enum SandFlyPreference {
    // Sound and vibration.
    A11Y_VOLUME(R.string.pref_a11y_volume_key, HIDE_NO_ACCESSIBILITY_AUDIO_STREAM),
    AUDIO_DUCKING(R.string.pref_use_audio_focus_key, HIDDEN_ON_TV),
    AUDIO_DUCKING_LEVEL(R.string.pref_audio_ducking_level_key, HIDDEN_ON_TV),
    VIBRATION_FEEDBACK(R.string.pref_vibration_key, HIDDEN_NO_VIBRATION),
    SPEECH_FOOTER(
        R.string.pref_speech_footer_key, HIDE_NO_ACCESSIBILITY_AUDIO_STREAM | HIDDEN_ON_XR),
    // Advanced settings.
    CUSTOM_LABELS(
        R.string.pref_manage_labels_key,
        HIDDEN_ON_TV | HIDDEN_SETUP | HIDDEN_ON_XR),
    // Scripts run on phones only; the watch build has no Scripts screen to open.
    SCRIPTS(R.string.pref_scripts_key, HIDDEN_ON_WATCH),
    // Place markers are on phones only; the watch build hides their reading control and commands.
    PLACE_MARKERS(R.string.pref_place_markers_key, HIDDEN_ON_WATCH),
    // Watches have no app widgets, and TVs have none to read.
    APP_WIDGETS(R.string.pref_app_widgets_key, HIDDEN_ON_WATCH | HIDDEN_ON_TV),
    // The screen grid taps with dispatched gestures, on phones and tablets only.
    SCREEN_GRID(R.string.pref_screen_grid_key, HIDDEN_ON_WATCH | HIDDEN_ON_TV),
    // Only phones and tablets have SandFly's wallpaper.
    SANDFLY_WALLPAPER(R.string.pref_sandfly_wallpaper_key, HIDDEN_ON_WATCH | HIDDEN_ON_TV),
    SANDFLY_WALLPAPER_IMAGE(
        R.string.pref_sandfly_wallpaper_image_key, HIDDEN_ON_WATCH | HIDDEN_ON_TV),
    SINGLE_TAP_ACTIVATION(
        R.string.pref_single_tap_key, HIDDEN_ON_TV | HIDDEN_ON_XR),
    REDUCE_WINDOW_DELAY(
        R.string.pref_reduce_window_delay_key, HIDE_IF_NO_USER_DISABLING_OF_GLOBAL_ANIMATIONS),
    KEYBOARD_SHORTCUTS(
        R.string.pref_category_manage_keyboard_shortcut_key,
        HIDDEN_ON_TV_NO_KEYBOARD | HIDDEN_ON_WATCH),
    PLAY_PAUSE_MEDIA(R.string.keycombo_shortcut_global_play_pause_media, HIDDEN_NO_MEDIA_CONTROL),
    // The delay settings work on watches as on phones, so watches show them too.
    TYPING_CONFIRMATION(R.string.pref_typing_confirmation_key, HIDDEN_ON_TV),
    TYPING_METHODS_LISTED(R.string.pref_typing_methods_listed_key, HIDDEN_ON_TV),
    TYPING_LONG_PRESS_DURATION(R.string.pref_typing_long_press_duration_key, HIDDEN_ON_TV),
    TYPING_HOLD_KEYS_DOWN(R.string.pref_typing_hold_keys_down_key, HIDDEN_ON_TV),
    // The typing sounds are the braille keyboard's, which watches don't have.
    KEYBOARD_TYPING_SOUNDS(
        R.string.pref_keyboard_typing_sounds_key, HIDDEN_ON_TV | HIDDEN_ON_WATCH),
    PIN_PAD_TYPING(R.string.pref_pin_pad_typing_key, HIDDEN_ON_TV),
    SPEAK_PASSWORD_KEYS(R.string.pref_speak_password_keys_key, HIDDEN_ON_TV),
    TYPING_LATENCY_SETTINGS(
        R.string.pref_typing_focus_time_out_key, HIDDEN_ON_TV | HIDDEN_TYPING_LATENCY_SETTING),
    TOUCH_LATENCY_SETTINGS(
        R.string.pref_touch_focus_time_out_key, HIDDEN_ON_TV | HIDDEN_TOUCH_LATENCY_SETTING),
    // Taps are timed by Backtalk's own gesture detection, so without it this does nothing.
    MULTI_TAP_TIMEOUT(
        R.string.pref_multi_tap_timeout_key, HIDDEN_ON_TV | SHOW_IF_SERVICE_GESTURE_DETECTION),
    SWIPE_HOLD_TIME(
        R.string.pref_swipe_hold_time_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | SHOW_IF_SERVICE_GESTURE_DETECTION),
    TAP_HOLD_TIME(
        R.string.pref_tap_hold_time_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | SHOW_IF_SERVICE_GESTURE_DETECTION),
    ONE_FINGER_TAP_TIME(
        R.string.pref_one_finger_tap_time_key,
        HIDDEN_ON_TV | SHOW_IF_SERVICE_GESTURE_DETECTION),
    // Android's own touch exploration runs double-tap and hold's command already.
    DOUBLE_TAP_AND_HOLD(
        R.string.pref_double_tap_and_hold_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | SHOW_IF_SERVICE_GESTURE_DETECTION),
    SWIPE_START_TIME(
        R.string.pref_swipe_start_time_key, HIDDEN_ON_TV | SHOW_IF_SERVICE_GESTURE_DETECTION),
    SWIPES_BEFORE_LIFT(
        R.string.pref_swipes_before_lift_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | SHOW_IF_SERVICE_GESTURE_DETECTION),
    // TVs have no swipes on a screen.
    MIRROR_GESTURES_RTL(R.string.pref_mirror_gestures_rtl_key, HIDDEN_ON_TV),
    SWIPE_HOLD_ON_LIFT(
        R.string.pref_swipe_hold_on_lift_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | SHOW_IF_SERVICE_GESTURE_DETECTION),
    HELD_TOUCH_EXPLORES(
        R.string.pref_held_touch_explores_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | SHOW_IF_SERVICE_GESTURE_DETECTION),
    // One-finger taps beyond the double tap, which only SandFly's own gesture detection recognizes.
    CUSTOMIZE_GESTURE_1FINGER_3TAP(
        R.string.pref_shortcut_1finger_3tap_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_1FINGER_4TAP(
        R.string.pref_shortcut_1finger_4tap_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    // Swipes that end with a rest, which only SandFly's own gesture detection recognizes.
    CUSTOMIZE_GESTURE_UP_AND_HOLD(
        R.string.pref_shortcut_up_and_hold_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_DOWN_AND_HOLD(
        R.string.pref_shortcut_down_and_hold_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_LEFT_AND_HOLD(
        R.string.pref_shortcut_left_and_hold_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_RIGHT_AND_HOLD(
        R.string.pref_shortcut_right_and_hold_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_UP_AND_DOWN_AND_HOLD(
        R.string.pref_shortcut_up_and_down_and_hold_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_DOWN_AND_UP_AND_HOLD(
        R.string.pref_shortcut_down_and_up_and_hold_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_LEFT_AND_RIGHT_AND_HOLD(
        R.string.pref_shortcut_left_and_right_and_hold_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_RIGHT_AND_LEFT_AND_HOLD(
        R.string.pref_shortcut_right_and_left_and_hold_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_UP_AND_LEFT_AND_HOLD(
        R.string.pref_shortcut_up_and_left_and_hold_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_UP_AND_RIGHT_AND_HOLD(
        R.string.pref_shortcut_up_and_right_and_hold_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_DOWN_AND_LEFT_AND_HOLD(
        R.string.pref_shortcut_down_and_left_and_hold_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_DOWN_AND_RIGHT_AND_HOLD(
        R.string.pref_shortcut_down_and_right_and_hold_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_LEFT_AND_UP_AND_HOLD(
        R.string.pref_shortcut_left_and_up_and_hold_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_LEFT_AND_DOWN_AND_HOLD(
        R.string.pref_shortcut_left_and_down_and_hold_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_RIGHT_AND_UP_AND_HOLD(
        R.string.pref_shortcut_right_and_up_and_hold_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_RIGHT_AND_DOWN_AND_HOLD(
        R.string.pref_shortcut_right_and_down_and_hold_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    PRIVACY_POLICY(R.string.pref_policy_key, HIDDEN_SETUP),
    TERMS_OF_SERVICE(R.string.pref_show_tos_key, HIDDEN_SETUP),
    // Help & Tutorial.
    HELP_AND_FEEDBACK(R.string.pref_help_and_feedback_key, HIDDEN_SETUP),
    PRACTICE_GESTURES(
        R.string.pref_practice_gestures_entry_point_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    // Tutorial is sometimes hidden on TV, see method hide() below.
    TUTORIAL(R.string.pref_tutorial_entry_point_key, 0),
    // Basic settings.
    NEW_FEATURE(R.string.pref_new_feature_in_talkback_entry_point_key, HIDDEN_ON_TV | HIDDEN_ON_XR),
    PROXIMITY(R.string.pref_proximity_key, HIDDEN_ON_TV | HIDE_NO_PROXIMITY_SENSOR | HIDDEN_ON_XR),
    // A watch is not held to the ear for calls.
    SPEAKERPHONE_AWAY_FROM_EAR(
        R.string.pref_speakerphone_away_from_ear_key, HIDDEN_ON_WATCH | HIDDEN_ON_TV),
    // Watches and TVs have no earpiece for accessibility audio to be left on.
    RESET_ACCESSIBILITY_AUDIO(
        R.string.pref_reset_accessibility_audio_key, HIDDEN_ON_WATCH | HIDDEN_ON_TV),
    // Pausing is turned off on watches, so there is nothing to resume.
    RESUME_SANDFLY(R.string.pref_resume_backtalk_key, HIDDEN_ON_WATCH | HIDDEN_ON_TV),
    RESUME_VOLUME_KEY(R.string.pref_resume_volume_key_key, HIDDEN_ON_WATCH | HIDDEN_ON_TV),
    // Pausing is turned off on TVs too: the volume keys often go to the TV or a soundbar, and there
    // is no notification shade to resume from.
    PAUSE_SANDFLY_MENU_ITEM(
        R.string.pref_show_context_menu_pause_backtalk_setting_key, HIDDEN_ON_WATCH | HIDDEN_ON_TV),
    // Telling time on or off, a command of watches only.
    SANDFLY_MENU_TELLING_TIME(
        R.string.pref_show_context_menu_control_telling_time_setting_key, SHOWN_ON_WATCH_ONLY),
    READING_CONTROL_TELLING_TIME(R.string.pref_selector_control_telling_time, SHOWN_ON_WATCH_ONLY),
    // A TV has no touchscreen for direct touch, and no gesture for the status readout.
    DIRECT_TOUCH(R.string.pref_direct_touch_key, HIDDEN_ON_WATCH | HIDDEN_ON_TV),
    DOUBLE_TAP_TAPS(R.string.pref_double_tap_taps_key, HIDDEN_ON_WATCH | HIDDEN_ON_TV),
    STATUS_READOUT(R.string.pref_status_readout_key, HIDDEN_ON_TV),
    // A TV has no notification shade for Backtalk's list to replace.
    NOTIFICATION_LIST(R.string.pref_notification_list_key, HIDDEN_ON_TV),
    NOTIFICATION_LIST_BY_TIME(R.string.pref_notification_list_by_time_key, HIDDEN_ON_TV),
    NOTIFICATION_LIST_SKIP_MEDIA(R.string.pref_notification_list_skip_media_key, HIDDEN_ON_TV),
    NOTIFICATION_PARTS(R.string.pref_notification_parts_key, HIDDEN_ON_TV),
    // A TV's launcher has its own recent apps.
    OVERVIEW(R.string.pref_overview_key, HIDDEN_ON_TV),
    OVERVIEW_NEWEST_LAST(R.string.pref_overview_newest_last_key, HIDDEN_ON_TV),
    OVERVIEW_COLUMNS(R.string.pref_overview_columns_key, HIDDEN_ON_TV),
    SPEECH_VOLUME(R.string.pref_speech_volume_key, HIDE_HAS_VOLUME_KEY),
    BRAILLE_KEYBOARD(
        R.string.pref_brailleime_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDE_NO_BRAILLE_KEYBOARD | HIDDEN_ON_XR),
    // The handwriting keyboard is in the phone build only.
    HANDWRITING_KEYBOARD(
        R.string.pref_handwriting_keyboard_key, HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    HANDWRITING_WAIT(
        R.string.pref_handwriting_wait_key, HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    HANDWRITING_GESTURES(
        R.string.pref_handwriting_gestures_key, HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    // The SandFly keyboard is in the phone build only.
    SANDFLY_KEYBOARD(
        R.string.pref_sandfly_keyboard_key, HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_HELD_KEYS(
        R.string.pref_sandfly_keyboard_held_keys_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_DOUBLE_PRESS(
        R.string.pref_sandfly_keyboard_double_press_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_DOUBLE_SPACE_PERIOD(
        R.string.pref_sandfly_keyboard_double_space_period_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_BRAILLE_INPUT(
        R.string.pref_sandfly_keyboard_braille_input_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_BRAILLE_PRESSES(
        R.string.pref_sandfly_keyboard_braille_presses_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_BRAILLE_KEYS(
        R.string.pref_sandfly_keyboard_braille_keys_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_UEB_CONTRACTIONS(
        R.string.pref_sandfly_keyboard_ueb_contractions_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_ABBREVIATIONS(
        R.string.pref_sandfly_keyboard_abbreviations_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SPEAK_PASSWORD_CHARACTERS(
        R.string.pref_speak_password_characters_key, HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_AUTOCORRECT(
        R.string.pref_sandfly_keyboard_autocorrect_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_SUGGESTIONS(
        R.string.pref_sandfly_keyboard_suggestions_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_NEXT_WORDS(
        R.string.pref_sandfly_keyboard_next_words_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_SUGGESTION_PAUSE(
        R.string.pref_sandfly_keyboard_suggestion_pause_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_ENTER_TYPES_SUGGESTION(
        R.string.pref_sandfly_keyboard_enter_types_suggestion_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_WORD_LANGUAGE(
        R.string.pref_sandfly_keyboard_word_language_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_LANGUAGES(
        R.string.pref_sandfly_keyboard_languages_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_DELETE_LEARNED_WORDS(
        R.string.pref_sandfly_keyboard_delete_learned_words_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_SPELL_CHECKER(
        R.string.pref_sandfly_keyboard_spell_checker_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_SPELL_LANGUAGE(
        R.string.pref_sandfly_keyboard_spell_language_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_DOWNLOAD_DICTIONARY(
        R.string.pref_sandfly_keyboard_download_dictionary_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SANDFLY_KEYBOARD_DELETE_DICTIONARY(
        R.string.pref_sandfly_keyboard_delete_dictionary_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    BRAILLE_DISPLAY(
        R.string.pref_brailledisplay_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDE_NO_BRAILLE_DISPLAY | HIDDEN_ON_XR),
    CUSTOMIZE_CONTEXT_MENU(R.string.pref_category_manage_context_menu_key, HIDDEN_ON_TV),
    CUSTOMIZE_SELECTOR_MENU(R.string.pref_category_manage_selector_menu_key, HIDDEN_ON_TV),
    // TalkBack/Reading Menu
    CUSTOMIZE_SANDFLY_MENU_VOICE_COMMAND_CONTROLS(
        R.string.pref_show_context_menu_voice_commands_setting_key, HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    CUSTOMIZE_SANDFLY_MENU_SCREEN_SEARCH(
        R.string.pref_show_context_menu_find_on_screen_setting_key, HIDDEN_ON_WATCH),
    SUPPORT_SYSTEM_ACTION(
        R.string.pref_show_context_menu_system_action_setting_key, SHOW_SYSTEM_ACTION),
    CUSTOMIZE_SANDFLY_MENU_VIBRATION_FEEDBACK(
        R.string.pref_show_context_menu_vibration_feedback_setting_key, HIDDEN_NO_VIBRATION),
    CUSTOMIZE_SANDFLY_MENU_SCREEN_OVERVIEW(
        R.string.pref_show_context_menu_summarize_view_setting_key,
        HIDE_SCREEN_OVERVIEW | HIDDEN_ON_XR),
    CUSTOMIZE_SANDFLY_MENU_IMAGE_CAPTION(
        R.string.pref_show_context_menu_image_caption_setting_key, HIDDEN_ON_XR),
    CUSTOMIZE_SANDFLY_MENU_DIM_OR_BRIGHTEN(
        R.string.pref_show_context_menu_dim_or_brighten_setting_key, HIDDEN_ON_XR),
    CUSTOMIZE_SANDFLY_MENU_BRAILLE_DISPLAY(
        R.string.pref_show_context_menu_braille_display_settings_setting_key, HIDDEN_ON_XR),

    CUSTOMIZE_SANDFLY_SERVER_SIDE_GEMINI(
        R.string.pref_detailed_image_description_key,
        HIDDEN_ON_TV | HIDE_SERVER_SIDE_GEMINI | HIDDEN_ON_XR),
    // Descriptions are saved from Describe image and Describe screen, which use the AI service.
    SAVE_DESCRIPTIONS(
        R.string.pref_save_descriptions_key,
        HIDDEN_ON_TV | HIDE_SERVER_SIDE_GEMINI | HIDDEN_ON_XR),
    DELETE_SAVED_DESCRIPTIONS(
        R.string.pref_delete_saved_descriptions_key,
        HIDDEN_ON_TV | HIDE_SERVER_SIDE_GEMINI | HIDDEN_ON_XR),

    CUSTOMIZE_READING_MENU_ADJUST_VOLUME(
        R.string.pref_selector_change_a11y_volume_key, HIDE_NO_ACCESSIBILITY_AUDIO_STREAM),
    CUSTOMIZE_READING_MENU_DIM_OR_BRIGHTEN(R.string.pref_selector_hide_screen_key, HIDDEN_ON_XR),
    CUSTOMIZE_READING_MENU_FOCUS_LATENCY(
        R.string.pref_selector_change_touch_focus_latency_key,
        HIDDEN_ON_TV | HIDDEN_TOUCH_LATENCY_SETTING | HIDDEN_ON_XR),
    CUSTOMIZE_READING_MENU_TYPING_FOCUS_LATENCY(
        R.string.pref_selector_change_typing_focus_latency_key,
        HIDDEN_ON_TV | HIDDEN_TYPING_LATENCY_SETTING | HIDDEN_ON_XR),
    // Developer settings
    GESTURE_HANDLING(R.string.pref_talkback_gesture_detection_key, HIDDEN_ON_TV),
    EXPLORE_BY_TOUCH(R.string.pref_explore_by_touch_reflect_key, HIDDEN_ON_TV | HIDDEN_ON_XR),
    // Gesture/Verbosity Settings.
    CONFIG_PHYSICAL_KEYBOARD_ECHO(R.string.pref_echo_physical_keyboard_key, HIDDEN_ON_WATCH),
    BRAILLE_KEYBOARD_ECHO(
        R.string.pref_echo_braille_keyboard_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDE_NO_BRAILLE_KEYBOARD | HIDDEN_ON_XR),
    BRAILLE_DISPLAY_ECHO(
        R.string.pref_echo_braille_display_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDE_NO_BRAILLE_DISPLAY | HIDDEN_ON_XR),
    SELECTOR_PHYSICAL_KEYBOARD_ECHO(
        R.string.pref_selector_keyboard_echo_physical_key, HIDDEN_ON_WATCH),
    SELECTOR_BRAILLE_KEYBOARD_ECHO(
        R.string.pref_selector_keyboard_echo_braille_keyboard_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDE_NO_BRAILLE_KEYBOARD | HIDDEN_ON_XR),
    SELECTOR_BRAILLE_DISPLAY_ECHO(
        R.string.pref_selector_keyboard_echo_braille_display_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDE_NO_BRAILLE_DISPLAY | HIDDEN_ON_XR),
    MENU_PHYSICAL_KEYBOARD_ECHO(
        R.string.pref_show_context_menu_keyboard_echo_physical_setting_key, HIDDEN_ON_WATCH),
    MENU_BRAILLE_KEYBOARD_ECHO(
        R.string.pref_show_context_menu_keyboard_echo_braille_keyboard_setting_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDE_NO_BRAILLE_KEYBOARD | HIDDEN_ON_XR),
    MENU_BRAILLE_DISPLAY_ECHO(
        R.string.pref_show_context_menu_keyboard_echo_braille_display_setting_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDE_NO_BRAILLE_DISPLAY | HIDDEN_ON_XR),
    HANDWRITING_KEYBOARD_ECHO(
        R.string.pref_echo_handwriting_keyboard_key, HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    SELECTOR_HANDWRITING_KEYBOARD_ECHO(
        R.string.pref_selector_keyboard_echo_handwriting_keyboard_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    MENU_HANDWRITING_KEYBOARD_ECHO(
        R.string.pref_show_context_menu_keyboard_echo_handwriting_keyboard_setting_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | HIDDEN_ON_XR),
    INTERRUPT_TYPING(R.string.pref_interrupt_typing_key, HIDDEN_ON_WATCH),
    INTERRUPT_ENTER(R.string.pref_interrupt_enter_key, HIDDEN_ON_WATCH),
    LIMIT_FREQUENT_CONTENT_CHANGE_ANNOUNCEMENT(
        R.string.pref_allow_frequent_content_change_announcement_key, HIDE_FREQUENT_UPDATE_UI_FLAG),
    SPEAK_PUNCTUATION_LEGACY(R.string.pref_punctuation_key, HIDDEN), // Temporarily hide the legacy
    CUSTOMIZE_GESTURE(R.string.pref_category_manage_gestures_key, HIDDEN_ON_TV | HIDDEN_ON_XR),
    MULTIPLE_GESTURE_SET(
        R.string.pref_gesture_set_key, HIDDEN_ON_TV | HIDE_MULTIPLE_GESTURE_SET),
    CUSTOMIZE_GESTURE_GROUP_2FINGER(
        R.string.pref_category_2finger_shortcuts_key, SHOW_IF_MULTI_FINGER),
    // Only SandFly's gesture detection recognizes two-finger angle gestures, and watches pass
    // two-finger swipes to the app.
    CUSTOMIZE_GESTURE_GROUP_2FINGER_ANGLE(
        R.string.pref_category_2finger_angle_shortcuts_key,
        SHOW_IF_MULTI_FINGER | SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_3FINGER(
        R.string.pref_category_3finger_shortcuts_key, SHOW_IF_MULTI_FINGER),
    CUSTOMIZE_GESTURE_GROUP_4FINGER(
        R.string.pref_category_4finger_shortcuts_key, SHOW_IF_MULTI_FINGER),
    CUSTOMIZE_GESTURE_FINGERPRINT(
        R.string.pref_category_fingerprint_touch_shortcuts_key, SHOW_IF_FINGER_PRINT),
    CUSTOMIZE_GESTURE_BACK_TAP(
        R.string.pref_category_back_tap_key, HIDDEN_ON_WATCH | HIDDEN_ON_TV | HIDDEN_ON_XR),
    CUSTOMIZE_GESTURE_SHAKE(
        R.string.pref_category_shake_key, HIDDEN_ON_WATCH | HIDDEN_ON_TV | HIDDEN_ON_XR),
    CUSTOMIZE_GESTURE_2FINGER_3TAP_HOLD(
        R.string.pref_shortcut_2finger_3tap_hold_key, SHOW_IF_MULTI_FINGER_TAP_AND_HOLD),
    CUSTOMIZE_GESTURE_3FINGER_1TAP_HOLD(
        R.string.pref_shortcut_3finger_1tap_hold_key, SHOW_IF_MULTI_FINGER_TAP_AND_HOLD),
    CUSTOMIZE_GESTURE_3FINGER_3TAP_HOLD(
        R.string.pref_shortcut_3finger_3tap_hold_key, SHOW_IF_MULTI_FINGER_TAP_AND_HOLD),
    CUSTOMIZE_GESTURE_3FINGER_QUADRUPLE_TAP(
        R.string.pref_shortcut_3finger_4tap_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    // Only SandFly's gesture detection reports where the fingers were.
    CUSTOMIZE_GESTURE_2FINGER_2TAP_TOP_BOTTOM(
        R.string.pref_shortcut_2finger_2tap_top_bottom_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_4FINGER_1TAP_TOP(
        R.string.pref_shortcut_4finger_1tap_top_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_4FINGER_1TAP_BOTTOM(
        R.string.pref_shortcut_4finger_1tap_bottom_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_2FINGER_ROTATE_CLOCKWISE(
        R.string.pref_shortcut_2finger_rotate_clockwise_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION),
    CUSTOMIZE_GESTURE_2FINGER_ROTATE_COUNTERCLOCKWISE(
        R.string.pref_shortcut_2finger_rotate_counterclockwise_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION),
    // Two fingers can't make the scrub's strokes on a watch screen.
    CUSTOMIZE_GESTURE_2FINGER_SCRUB(
        R.string.pref_shortcut_2finger_scrub_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    // Pinches and spreads, which need room for the fingers to move apart.
    CUSTOMIZE_GESTURE_2FINGER_PINCH(
        R.string.pref_shortcut_2finger_pinch_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_2FINGER_SPREAD(
        R.string.pref_shortcut_2finger_spread_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_3FINGER_PINCH(
        R.string.pref_shortcut_3finger_pinch_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_3FINGER_SPREAD(
        R.string.pref_shortcut_3finger_spread_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_4FINGER_PINCH(
        R.string.pref_shortcut_4finger_pinch_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_4FINGER_SPREAD(
        R.string.pref_shortcut_4finger_spread_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    // Watches have their own edge swipes.
    CUSTOMIZE_GESTURE_GROUP_EDGES(
        R.string.pref_category_edge_shortcuts_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_CORNERS(
        R.string.pref_category_corner_shortcuts_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    // Swipes in three directions, which only SandFly's own gesture detection recognizes.
    CUSTOMIZE_GESTURE_GROUP_THREE_PART_SWIPES(
        R.string.pref_category_1finger_three_part_shortcuts_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    // Two swipes with the finger lifted between them, which SandFly's own gesture detection pairs.
    CUSTOMIZE_GESTURE_GROUP_TWO_STROKE_SWIPES(
        R.string.pref_category_1finger_two_stroke_shortcuts_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_TWO_STROKE_SWIPES_TURN_SECOND(
        R.string.pref_category_1finger_two_stroke_turn_second_shortcuts_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_TWO_STROKE_SWIPES_UP_AND_DOWN(
        R.string.pref_category_1finger_two_stroke_up_and_down_shortcuts_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_TWO_STROKE_SWIPES_DOWN_AND_UP(
        R.string.pref_category_1finger_two_stroke_down_and_up_shortcuts_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_TWO_STROKE_SWIPES_LEFT_AND_RIGHT(
        R.string.pref_category_1finger_two_stroke_left_and_right_shortcuts_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_TWO_STROKE_SWIPES_RIGHT_AND_LEFT(
        R.string.pref_category_1finger_two_stroke_right_and_left_shortcuts_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_TWO_STROKE_SWIPES_UP_AND_LEFT(
        R.string.pref_category_1finger_two_stroke_up_and_left_shortcuts_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_TWO_STROKE_SWIPES_UP_AND_RIGHT(
        R.string.pref_category_1finger_two_stroke_up_and_right_shortcuts_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_TWO_STROKE_SWIPES_DOWN_AND_LEFT(
        R.string.pref_category_1finger_two_stroke_down_and_left_shortcuts_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_TWO_STROKE_SWIPES_DOWN_AND_RIGHT(
        R.string.pref_category_1finger_two_stroke_down_and_right_shortcuts_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_TWO_STROKE_SWIPES_LEFT_AND_UP(
        R.string.pref_category_1finger_two_stroke_left_and_up_shortcuts_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_TWO_STROKE_SWIPES_LEFT_AND_DOWN(
        R.string.pref_category_1finger_two_stroke_left_and_down_shortcuts_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_TWO_STROKE_SWIPES_RIGHT_AND_UP(
        R.string.pref_category_1finger_two_stroke_right_and_up_shortcuts_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_TWO_STROKE_SWIPES_RIGHT_AND_DOWN(
        R.string.pref_category_1finger_two_stroke_right_and_down_shortcuts_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    TWO_STROKE_SWIPE_TIME(
        R.string.pref_two_stroke_swipe_time_key,
        HIDDEN_ON_TV | HIDDEN_ON_WATCH | SHOW_IF_SERVICE_GESTURE_DETECTION),
    CUSTOMIZE_GESTURE_GROUP_TAP_SWIPE(
        R.string.pref_category_tap_swipe_shortcuts_key,
        SHOW_IF_MULTI_FINGER | SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    // One finger held while other fingers tap or swipe, which only SandFly's own detection sees.
    CUSTOMIZE_GESTURE_GROUP_HOLD(
        R.string.pref_category_hold_shortcuts_key,
        SHOW_IF_MULTI_FINGER | SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_HOLD_TOP_HALF(
        R.string.pref_category_hold_top_half_shortcuts_key,
        SHOW_IF_MULTI_FINGER | SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_HOLD_BOTTOM_HALF(
        R.string.pref_category_hold_bottom_half_shortcuts_key,
        SHOW_IF_MULTI_FINGER | SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_HOLD_LEFT_HALF(
        R.string.pref_category_hold_left_half_shortcuts_key,
        SHOW_IF_MULTI_FINGER | SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_HOLD_RIGHT_HALF(
        R.string.pref_category_hold_right_half_shortcuts_key,
        SHOW_IF_MULTI_FINGER | SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_HOLD_TOP_LEFT_QUARTER(
        R.string.pref_category_hold_top_left_quarter_shortcuts_key,
        SHOW_IF_MULTI_FINGER | SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_HOLD_TOP_RIGHT_QUARTER(
        R.string.pref_category_hold_top_right_quarter_shortcuts_key,
        SHOW_IF_MULTI_FINGER | SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_HOLD_BOTTOM_LEFT_QUARTER(
        R.string.pref_category_hold_bottom_left_quarter_shortcuts_key,
        SHOW_IF_MULTI_FINGER | SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CUSTOMIZE_GESTURE_GROUP_HOLD_BOTTOM_RIGHT_QUARTER(
        R.string.pref_category_hold_bottom_right_quarter_shortcuts_key,
        SHOW_IF_MULTI_FINGER | SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CORNER_SIZE(
        R.string.pref_corner_size_mm_key, SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    CORNER_TAP_TIME(
        R.string.pref_corner_tap_time_ms_key, SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    ROTOR_STEP_DEGREES(R.string.pref_rotor_step_degrees_key, SHOW_IF_SERVICE_GESTURE_DETECTION),
    EDGE_ZONE(R.string.pref_edge_zone_mm_key, SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    EDGE_FIRST_CLICK(
        R.string.pref_edge_first_click_mm_key, SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    EDGE_SECOND_CLICK(
        R.string.pref_edge_second_click_mm_key, SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    EDGE_SPEAK_COMMANDS(
        R.string.pref_edge_speak_commands_key, SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    EDGE_SCROLL_LEFT(
        R.string.pref_edge_scroll_left_key, SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    EDGE_SCROLL_RIGHT(
        R.string.pref_edge_scroll_right_key, SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    EDGE_SCROLL_TOP(
        R.string.pref_edge_scroll_top_key, SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    EDGE_SCROLL_BOTTOM(
        R.string.pref_edge_scroll_bottom_key, SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    EDGE_MENU_LEFT(
        R.string.pref_screen_edge_menu_left_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    EDGE_MENU_RIGHT(
        R.string.pref_screen_edge_menu_right_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    EDGE_MENU_TOP(
        R.string.pref_screen_edge_menu_top_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    EDGE_MENU_BOTTOM(
        R.string.pref_screen_edge_menu_bottom_key,
        SHOW_IF_SERVICE_GESTURE_DETECTION | HIDDEN_ON_WATCH),
    // SandFly's own double-tap handling moves the cursor.
    DOUBLE_TAP_MOVES_CURSOR(
        R.string.pref_double_tap_moves_cursor_key, SHOW_IF_SERVICE_GESTURE_DETECTION),
    CUSTOMIZE_FOCUS_INDICATOR(
        R.string.pref_category_manage_focus_indicator_key, SHOW_FOCUS_INDICATOR),
    AUTOMATIC_DESCRIPTIONS(R.string.pref_auto_image_captioning_key, HIDDEN_ON_TV | HIDDEN_ON_XR),
    GEMINI_SUPPORT(
        R.string.pref_gemini_settings_key, HIDDEN_ON_WATCH | HIDDEN_ON_TV | HIDE_GEMINI_SETTINGS),
    ICON_DETECTION(R.string.pref_icon_detection_key, HIDDEN_ON_WATCH | HIDE_ICON_DETECTION),
    // A watch cannot hold an on-device model, so descriptions there use the Gemini API.
    ON_DEVICE_AI(R.string.pref_on_device_ai_key, HIDDEN_ON_WATCH),
    // Whisper and on-device AI models aren't downloaded on a watch.
    MODEL_DOWNLOAD_SERVER(R.string.pref_model_download_server_key, HIDDEN_ON_WATCH),
    ROW_COLUMN_SELECTOR(
        R.string.pref_selector_granularity_row_column_key,
        HIDE_FEATURE_TABLE_NAVIGATION_ROW_AND_COLUMN),
    ROW_SELECTOR(
        R.string.pref_selector_granularity_row_key, HIDE_FEATURE_TABLE_NAVIGATION_ROW_OR_COLUMN),
    COLUMN_SELECTOR(
        R.string.pref_selector_granularity_column_key, HIDE_FEATURE_TABLE_NAVIGATION_ROW_OR_COLUMN),
    ROW_COLUMN_MENU(
        R.string.pref_show_navigation_menu_row_column_setting_key,
        HIDE_FEATURE_TABLE_NAVIGATION_ROW_AND_COLUMN),
    ROW_MENU(
        R.string.pref_show_navigation_menu_row_setting_key,
        HIDE_FEATURE_TABLE_NAVIGATION_ROW_OR_COLUMN),
    COLUMN_MENU(
        R.string.pref_show_navigation_menu_column_setting_key,
        HIDE_FEATURE_TABLE_NAVIGATION_ROW_OR_COLUMN),
    AUTO_ENTER_TABLE_NAVIGATION(
        R.string.pref_auto_enter_table_navigation_key,
        HIDE_FEATURE_TABLE_NAVIGATION_ROW_AND_COLUMN),
    FORMATTING_MENU(
        R.string.pref_show_context_menu_text_formatting_setting_key,
        HIDE_FEATURE_FORMATTING_SUMMARY),
    FORMATTING_VERBOSITY(R.string.pref_formatting_inline_key, HIDE_FEATURE_FORMATTING_INLINE),
    FORMATTING_VERBOSITY_DETAILS(
        R.string.pref_formatting_inline_detail_key, HIDE_FEATURE_FORMATTING_INLINE),
    FORMATTING_SELECTOR(
        R.string.pref_selector_text_formatting_inline_key, HIDE_FEATURE_FORMATTING_INLINE);

    SandFlyPreference(int resId, int hideFlags) {
      this.resId = resId;
      this.hideFlags = hideFlags;
    }

    final int resId;
    final int hideFlags;
  }

  private final Context context;

  public SandFlyPreferenceFilter(Context context) {
    this.context = context;
  }

  /**
   * Filters preferences from given {@link PreferenceGroup}. For each preference, we'll hide it if
   * the device met flags defines in {@link SandFlyPreference#hideFlags}.
   */
  public void filterPreferences(PreferenceGroup preferenceGroup) {
    removePreferences(hiddenPreferences(preferenceGroup));
  }

  /** A preference that {@link #filterPreferences} removes, with the group that it is in. */
  public static final class Removal {
    public final PreferenceGroup group;
    public final Preference preference;

    Removal(PreferenceGroup group, Preference preference) {
      this.group = group;
      this.preference = preference;
    }
  }

  /**
   * Returns what {@link #filterPreferences} removes from {@code preferenceGroup}, in the order it
   * removes them, each group after the preferences in it, and hides the categories that it hides
   * rather than removes. It removes nothing: after a removal, a group clears its cache of removed
   * keys on the main thread, so preferences read on another thread can be skipped instead.
   */
  public List<Removal> hiddenPreferences(PreferenceGroup preferenceGroup) {
    List<Removal> hidden = new ArrayList<>();
    addHidden(preferenceGroup, hidden);
    return hidden;
  }

  /** Removes {@code hidden}, which {@link #hiddenPreferences} returned. */
  private static void removePreferences(List<Removal> hidden) {
    for (Removal removal : hidden) {
      removal.group.removePreference(removal.preference);
    }
  }

  /**
   * Adds what {@link #filterPreferences} removes from {@code preferenceGroup} to {@code hidden},
   * and returns how many of the group's own preferences that is.
   */
  private int addHidden(PreferenceGroup preferenceGroup, List<Removal> hidden) {
    int removed = 0;
    for (int i = 0; i < preferenceGroup.getPreferenceCount(); ++i) {
      Preference preference = preferenceGroup.getPreference(i);
      // Hidden rather than removed, so that the Gestures screen can show them again.
      if (SwipesBeforeLift.hidesCategory(context, preference.getKey())
          || AndroidGestureNavigation.hidesCategory(context, preference.getKey())) {
        preference.setVisible(false);
      }
      if (hide(preference)) {
        hidden.add(new Removal(preferenceGroup, preference));
        ++removed;
      } else {
        if (preference instanceof PreferenceGroup) {
          PreferenceGroup group = (PreferenceGroup) preference;
          // Skip PreferenceScreen since PreferenceScreen is subclass of PreferenceGroup and may be
          // used as the element of xml file.
          if ((preference instanceof PreferenceScreen) && (group.getPreferenceCount() == 0)) {
            continue;
          }
          if (addHidden(group, hidden) == group.getPreferenceCount()) {
            // When all of the preferences under the group removed, the group should be removed too.
            hidden.add(new Removal(preferenceGroup, preference));
            ++removed;
          }
        }
      }
    }
    return removed;
  }

  private boolean hide(Preference preference) {
    Optional<SandFlyPreference> pref =
        Stream.of(SandFlyPreference.values())
            .filter(p -> TextUtils.equals(preference.getKey(), context.getString(p.resId)))
            .findFirst();

    if (pref.isEmpty()) {
      // Doesn't hide the preference if it's not in SandFlyPreference. That means no situation
      // needs to hide the preference.
      return false;
    }

    if (hasFlag(pref.get(), HIDDEN_ON_TV) && FormFactorUtils.isAndroidTv()) {
      return true;
    }

    if (hasFlag(pref.get(), HIDDEN_ON_TV_NO_KEYBOARD)
        && FormFactorUtils.isAndroidTv()
        && !new InputDeviceMonitor(context).hasPhysicalKeyboard()) {
      return true;
    }

    if (hasFlag(pref.get(), HIDDEN_ON_WATCH) && FormFactorUtils.isAndroidWear()) {
      return true;
    }

    if (hasFlag(pref.get(), SHOWN_ON_WATCH_ONLY) && !FormFactorUtils.isAndroidWear()) {
      return true;
    }

    if (hasFlag(pref.get(), HIDDEN_ON_XR) && FormFactorUtils.isAndroidXr()) {
      return true;
    }

    if (hasFlag(pref.get(), HIDDEN_NO_VIBRATION) && !FeatureSupport.isVibratorSupported(context)) {
      return true;
    }

    if (hasFlag(pref.get(), HIDDEN_SETUP) && !SettingsUtils.allowLinksOutOfSettings(context)) {
      return true;
    }

    if (hasFlag(pref.get(), HIDE_NO_PROXIMITY_SENSOR)
        && !FeatureSupport.supportProximitySensor(context)) {
      return true;
    }

    if (hasFlag(pref.get(), HIDE_HAS_VOLUME_KEY)
        && FeatureSupport.hasAccessibilityAudioStream(context)) {
      return true;
    }

    if (hasFlag(pref.get(), HIDE_NO_BRAILLE_KEYBOARD)
        && !FeatureSupport.supportBrailleKeyboard(context)) {
      return true;
    }

    if (hasFlag(pref.get(), HIDE_NO_BRAILLE_DISPLAY)
        && !FeatureSupport.supportBrailleDisplay(context)) {
      return true;
    }

    if (hasFlag(pref.get(), HIDE_IF_NO_USER_DISABLING_OF_GLOBAL_ANIMATIONS)
        && !FeatureSupport.supportsUserDisablingOfGlobalAnimations()) {
      return true;
    }

    if (hasFlag(pref.get(), SHOW_IF_MULTI_FINGER)
        && !FeatureSupport.isMultiFingerGestureSupported()) {
      return true;
    }

    if (hasFlag(pref.get(), SHOW_IF_MULTI_FINGER_TAP_AND_HOLD)
        && !FeatureSupport.multiFingerTapAndHold()) {
      return true;
    }

    if (hasFlag(pref.get(), SHOW_IF_SERVICE_GESTURE_DETECTION)
        && !FeatureSupport.supportGestureDetection()) {
      return true;
    }

    if (hasFlag(pref.get(), SHOW_IF_FINGER_PRINT)
        && !FeatureSupport.isFingerprintGestureSupported(context)) {
      return true;
    }

    if (hasFlag(pref.get(), SHOW_SYSTEM_ACTION)
        && !FeatureSupport.supportGetSystemActions(context)) {
      return true;
    }

    if (hasFlag(pref.get(), SHOW_FOCUS_INDICATOR)
        && !FeatureSupport.supportCustomizingFocusIndicator()) {
      return true;
    }

    if (hasFlag(pref.get(), HIDE_NO_ACCESSIBILITY_AUDIO_STREAM)
        && !FeatureSupport.hasAccessibilityAudioStream(context)) {
      return true;
    }
    if (hasFlag(pref.get(), HIDDEN_NO_MEDIA_CONTROL) && !FeatureSupport.supportMediaControls()) {
      return true;
    }

    if (hasFlag(pref.get(), HIDE_ICON_DETECTION)
        && !ImageCaptioner.supportsIconDetection(context)) {
      return true;
    }

    if (hasFlag(pref.get(), HIDE_MULTIPLE_GESTURE_SET)
        && !(FeatureSupport.supportMultipleGestureSet()
            && FeatureFlagReader.useMultipleGestureSet(context))) {
      return true;
    }

    if (hasFlag(pref.get(), HIDE_GEMINI_SETTINGS)
        && !GeminiConfiguration.isGeminiVoiceCommandEnabled(context)) {
      return true;
    }

    if (hasFlag(pref.get(), HIDE_SERVER_SIDE_GEMINI)
        && !GeminiConfiguration.isServerSideGeminiImageCaptioningEnabled(context)) {
      return true;
    }

    if (hasFlag(pref.get(), HIDE_SCREEN_OVERVIEW)
        && !GeminiConfiguration.screenOverviewEnabled(context)) {
      return true;
    }

    if (pref.get() == SandFlyPreference.TUTORIAL
        && FormFactorUtils.isAndroidTv()
        && !TvTutorialInitiator.shouldShowTraining(VendorConfigReader.retrieveConfig(context))) {
      return true;
    }

    if (hasFlag(pref.get(), HIDE_FEATURE_TABLE_NAVIGATION_ROW_OR_COLUMN)
        && !FeatureFlagReader.enableRowColumnTwoGranularities(context)) {
      return true;
    }

    if (hasFlag(pref.get(), HIDE_FEATURE_TABLE_NAVIGATION_ROW_AND_COLUMN)
        && !FeatureFlagReader.enableRowAndColumnOneGranularity(context)) {
      return true;
    }

    if (hasFlag(pref.get(), HIDE_FEATURE_FORMATTING_SUMMARY)
        && !FeatureFlagReader.enableTextFormattingSummary(context)) {
      return true;
    }

    if (hasFlag(pref.get(), HIDE_FEATURE_FORMATTING_INLINE)
        && !FeatureFlagReader.enableTextFormattingInline(context)) {
      return true;
    }

    if (hasFlag(pref.get(), HIDDEN_TYPING_LATENCY_SETTING)
        && !FeatureFlagReader.typingFocusTimeout(context)) {
      return true;
    }

    if (hasFlag(pref.get(), HIDDEN_TOUCH_LATENCY_SETTING)
        && !FeatureFlagReader.touchFocusTimeout(context)) {
      return true;
    }

    if (hasFlag(pref.get(), HIDDEN)) {
      return true;
    }

    if (!BuildConfig.DEBUG && hasFlag(pref.get(), HIDDEN_ON_RELEASE_BUILD)) {
      return true;
    }

    return false;
  }

  private boolean hasFlag(SandFlyPreference preference, @FilterFlag int flag) {
    return (preference.hideFlags & flag) == flag;
  }
}
