/*
 * Copyright (C) 2023 Google Inc.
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

package io.github.aaron_gh.sandfly.screenreader.training;

import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.NavigationButtonBar.BUTTON_TYPE_EXIT;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.NavigationButtonBar.DEFAULT_BUTTONS;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.LinkInfo.NAVIGATION_SETTINGS;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.LinkInfo.BRAILLE_DISPLAY;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.LinkInfo.KEYBOARD_SHORTCUT;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.LinkInfo.TEXT_FORMATTING_OPTIONS;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.LinkInfo.TUTORIAL;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageAndContentPredicate.SANDFLY_PRO;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageAndContentPredicate.SUPPORT_EXIT_BANNER;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageAndContentPredicate.SUPPORT_KEYBOARD_ENHANCED_KEYMAP;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageAndContentPredicate.SUPPORT_KEYBOARD_TUTORIAL;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageAndContentPredicate.SUPPORT_SPLIT_TAP_EVERYWHERE;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageAndContentPredicate.SUPPORT_TEXT_FORMATTING;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageAndContentPredicate.SUPPORT_VOICE_DICTATION_WITHOUT_GOOGLE_PLAY;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageAndContentPredicate.SUPPORT_VOICE_DICTATION_WITH_GOOGLE_PLAY;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_ANNOUNCING_TEXT_FORMATTING;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_KEYBOARD_ENHANCED_KEYMAP;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_KEYBOARD_SMART_BROWSE_MODE;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_KEYBOARD_TUTORIAL;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_NEW_SETTINGS_LAYOUT;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SHORTCUT_FOR_DICTATION;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SHORTCUT_FOR_DICTATION_WITHOUT_GOOGLE_PLAY;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SPLIT_TAP_EVERYWHERE;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SANDFLY_GESTURES;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SANDFLY_SPEECH;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SANDFLY_COMMANDS;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SANDFLY_AI;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SANDFLY_BRAILLE;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SANDFLY_OTHER;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SANDFLY_EDGES;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SANDFLY_GESTURE_TOOLS;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SANDFLY_TYPING;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SANDFLY_PHYSICAL_KEYBOARDS;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SANDFLY_BRAILLE_KEYBOARD;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SANDFLY_ANNOUNCEMENTS;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SANDFLY_VOICES;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SANDFLY_RECOGNITION;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SANDFLY_CALLS;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SANDFLY_MACROS;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_SANDFLY_SCRIPTS;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_UPDATE_WELCOME;

import android.accessibilityservice.AccessibilityService;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageAndContentPredicate;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.TrainingConfig;
import com.google.common.collect.ImmutableList;

// LINT.IfChange(onboarding_update)
final class OnboardingConfigs {

  private OnboardingConfigs() {}

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Pages
  static final PageConfig.Builder welcomeToUpdatedSandFlyForMultiFingerGestures =
      PageConfig.builder(
              PageId.PAGE_ID_WELCOME_TO_UPDATED_SANDFLY_FOR_MULTIFINGER_GESTURES,
              R.string.welcome_to_updated_sandfly_title)
          .addText(R.string.welcome_to_android11_text)
          .addNote(R.string.new_shortcut_gesture_note, PageAndContentPredicate.GESTURE_CHANGED)
          .addTextWithIcon(
              R.string.new_shortcut_gesture_pause_or_play_media_text,
              R.string.new_shortcut_gesture_pause_or_play_media_subtext,
              R.drawable.ic_gesture_2fingerdoubletap)
          .captureGesture(
              AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP,
              R.string.new_shortcut_gesture_pause_media_announcement)
          .addTextWithIcon(
              R.string.new_shortcut_gesture_stop_speech_text, R.drawable.ic_gesture_2fingertap)
          .captureGesture(
              AccessibilityService.GESTURE_2_FINGER_SINGLE_TAP,
              R.string.new_shortcut_gesture_stop_speech_announcement)
          .addTextWithIcon(
              R.string.new_shortcut_gesture_reading_menu_text, R.drawable.ic_gesture_3fingerright)
          .addTextWithIcon(
              R.string.new_shortcut_gesture_copy_text_text, R.drawable.ic_gesture_3fingerdoubletap)
          .captureGesture(
              AccessibilityService.GESTURE_3_FINGER_DOUBLE_TAP,
              R.string.new_shortcut_gesture_copy_text_announcement)
          .addTextWithIcon(
              R.string.new_shortcut_gesture_paste_text_text, R.drawable.ic_gesture_3fingertripletap)
          .captureGesture(
              AccessibilityService.GESTURE_3_FINGER_TRIPLE_TAP,
              R.string.new_shortcut_gesture_paste_text_announcement)
          .addTextWithIcon(
              R.string.new_shortcut_gesture_cut_text_text,
              R.drawable.ic_gesture_3fingerdoubletaphold)
          .captureGesture(
              AccessibilityService.GESTURE_3_FINGER_DOUBLE_TAP_AND_HOLD,
              R.string.new_shortcut_gesture_cut_text_announcement)
          .addTextWithIcon(
              R.string.new_shortcut_gesture_selection_mode_text,
              R.drawable.ic_gesture_2fingerdoubletaphold)
          .captureGesture(
              AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP_AND_HOLD,
              R.string.new_shortcut_gesture_selection_mode_on_announcement);
  // SandFly 27.0: a page for each area, with a heading for each feature. Each release replaces
  // these pages and raises NEW_FEATURE_SHOWN_KEY in OnboardingInitiator, so that they show once
  // after the update. SandFly Pro features go on the first page, shown only with
  // SandflyAi.isAvailable().
  static final PageConfig.Builder sandflyPro =
      PageConfig.builder(PAGE_ID_SANDFLY_AI, R.string.new_features_27_0_pro_title)
          .setShowingPredicate(SANDFLY_PRO)
          .addHeading(R.string.new_features_27_0_remote_heading)
          .addText(R.string.new_features_27_0_remote)
          .addHeading(R.string.new_features_27_0_sync_heading)
          .addText(R.string.new_features_27_0_sync)
          .addHeading(R.string.new_features_27_0_explore_heading)
          .addText(R.string.new_features_27_0_explore)
          .addHeading(R.string.new_features_27_0_replace_heading)
          .addText(R.string.new_features_27_0_replace)
          .addHeading(R.string.new_features_27_0_buy_heading)
          .addText(R.string.new_features_27_0_buy)
          .addHeading(R.string.new_features_27_0_f5_heading)
          .addText(R.string.new_features_27_0_f5);

  static final PageConfig.Builder sandflyWeb =
      PageConfig.builder(PAGE_ID_SANDFLY_OTHER, R.string.new_features_27_0_web_title)
          .addHeading(R.string.new_features_27_0_browse_heading)
          .addText(R.string.new_features_27_0_browse)
          .addHeading(R.string.new_features_27_0_math_heading)
          .addText(R.string.new_features_27_0_math)
          .addHeading(R.string.new_features_27_0_chart_heading)
          .addText(R.string.new_features_27_0_chart)
          .addHeading(R.string.new_features_27_0_f62_heading)
          .addText(R.string.new_features_27_0_f62);

  static final PageConfig.Builder sandflyGestures =
      PageConfig.builder(PAGE_ID_SANDFLY_GESTURES, R.string.new_features_27_0_gestures_title)
          .addHeading(R.string.new_features_27_0_hold_heading)
          .addText(R.string.new_features_27_0_hold)
          .addHeading(R.string.new_features_27_0_items_heading)
          .addText(R.string.new_features_27_0_items)
          .addHeading(R.string.new_features_27_0_order_heading)
          .addText(R.string.new_features_27_0_order)
          .addHeading(R.string.new_features_27_0_swipes_heading)
          .addText(R.string.new_features_27_0_swipes)
          .addHeading(R.string.new_features_27_0_grid_heading)
          .addText(R.string.new_features_27_0_grid)
          .addHeading(R.string.new_features_27_0_tap_heading)
          .addText(R.string.new_features_27_0_tap);

  static final PageConfig.Builder sandflyKeyboards =
      PageConfig.builder(PAGE_ID_SANDFLY_BRAILLE, R.string.new_features_27_0_keyboards_title)
          .addHeading(R.string.new_features_27_0_nvda_heading)
          .addText(R.string.new_features_27_0_nvda)
          .addHeading(R.string.new_features_27_0_keymap_heading)
          .addText(R.string.new_features_27_0_keymap)
          .addHeading(R.string.new_features_27_0_languages_heading)
          .addText(R.string.new_features_27_0_languages)
          .addHeading(R.string.new_features_27_0_multiline_heading)
          .addText(R.string.new_features_27_0_multiline)
          .addHeading(R.string.new_features_27_0_chords_heading)
          .addText(R.string.new_features_27_0_chords);

  static final PageConfig.Builder sandflySpeech =
      PageConfig.builder(PAGE_ID_SANDFLY_SPEECH, R.string.new_features_27_0_speech_title)
          .addHeading(R.string.new_features_27_0_boost_heading)
          .addText(R.string.new_features_27_0_boost)
          .addHeading(R.string.new_features_27_0_bluetooth_heading)
          .addText(R.string.new_features_27_0_bluetooth)
          .addHeading(R.string.new_features_27_0_insertion_heading)
          .addText(R.string.new_features_27_0_insertion)
          .addHeading(R.string.new_features_27_0_parakeet_heading)
          .addText(R.string.new_features_27_0_parakeet)
          .addHeading(R.string.new_features_27_0_ocr_heading)
          .addText(R.string.new_features_27_0_ocr)
          .addHeading(R.string.new_features_27_0_new_items_heading)
          .addText(R.string.new_features_27_0_new_items)
          .addHeading(R.string.new_features_27_0_subtitles_heading)
          .addText(R.string.new_features_27_0_subtitles);

  static final PageConfig.Builder sandflyMore =
      PageConfig.builder(PAGE_ID_SANDFLY_COMMANDS, R.string.new_features_27_0_more_title)
          .addHeading(R.string.new_features_27_0_volume_heading)
          .addText(R.string.new_features_27_0_volume)
          .addHeading(R.string.new_features_27_0_folders_heading)
          .addText(R.string.new_features_27_0_folders)
          .addHeading(R.string.new_features_27_0_menu_grid_heading)
          .addText(R.string.new_features_27_0_menu_grid)
          .addHeading(R.string.new_features_27_0_updates_heading)
          .addText(R.string.new_features_27_0_updates);

  static final PageConfig.Builder sandflyEdges =
      PageConfig.builder(PAGE_ID_SANDFLY_EDGES, R.string.new_features_27_0_edges_title)
          .addHeading(R.string.new_features_27_0_f15_heading)
          .addText(R.string.new_features_27_0_f15)
          .addHeading(R.string.new_features_27_0_f16_heading)
          .addText(R.string.new_features_27_0_f16)
          .addHeading(R.string.new_features_27_0_f17_heading)
          .addText(R.string.new_features_27_0_f17)
          .addHeading(R.string.new_features_27_0_f18_heading)
          .addText(R.string.new_features_27_0_f18)
          .addHeading(R.string.new_features_27_0_f19_heading)
          .addText(R.string.new_features_27_0_f19)
          .addHeading(R.string.new_features_27_0_f21_heading)
          .addText(R.string.new_features_27_0_f21)
          .addHeading(R.string.new_features_27_0_f22_heading)
          .addText(R.string.new_features_27_0_f22)
          .addHeading(R.string.new_features_27_0_f23_heading)
          .addText(R.string.new_features_27_0_f23)
          .addHeading(R.string.new_features_27_0_f24_heading)
          .addText(R.string.new_features_27_0_f24)
          .addHeading(R.string.new_features_27_0_f25_heading)
          .addText(R.string.new_features_27_0_f25)
          .addHeading(R.string.new_features_27_0_f31_heading)
          .addText(R.string.new_features_27_0_f31);

  static final PageConfig.Builder sandflyGestureTools =
      PageConfig.builder(PAGE_ID_SANDFLY_GESTURE_TOOLS, R.string.new_features_27_0_gesturetools_title)
          .addHeading(R.string.new_features_27_0_f20_heading)
          .addText(R.string.new_features_27_0_f20)
          .addHeading(R.string.new_features_27_0_f27_heading)
          .addText(R.string.new_features_27_0_f27)
          .addHeading(R.string.new_features_27_0_f28_heading)
          .addText(R.string.new_features_27_0_f28)
          .addHeading(R.string.new_features_27_0_f29_heading)
          .addText(R.string.new_features_27_0_f29)
          .addHeading(R.string.new_features_27_0_f30_heading)
          .addText(R.string.new_features_27_0_f30)
          .addHeading(R.string.new_features_27_0_f35_heading)
          .addText(R.string.new_features_27_0_f35)
          .addHeading(R.string.new_features_27_0_f36_heading)
          .addText(R.string.new_features_27_0_f36)
          .addHeading(R.string.new_features_27_0_f37_heading)
          .addText(R.string.new_features_27_0_f37)
          .addHeading(R.string.new_features_27_0_f45_heading)
          .addText(R.string.new_features_27_0_f45)
          .addHeading(R.string.new_features_27_0_f46_heading)
          .addText(R.string.new_features_27_0_f46)
          .addHeading(R.string.new_features_27_0_f47_heading)
          .addText(R.string.new_features_27_0_f47)
          .addHeading(R.string.new_features_27_0_f48_heading)
          .addText(R.string.new_features_27_0_f48);

  static final PageConfig.Builder sandflyTyping =
      PageConfig.builder(PAGE_ID_SANDFLY_TYPING, R.string.new_features_27_0_typing_title)
          .addHeading(R.string.new_features_27_0_f83_heading)
          .addText(R.string.new_features_27_0_f83)
          .addHeading(R.string.new_features_27_0_f84_heading)
          .addText(R.string.new_features_27_0_f84)
          .addHeading(R.string.new_features_27_0_f85_heading)
          .addText(R.string.new_features_27_0_f85)
          .addHeading(R.string.new_features_27_0_f86_heading)
          .addText(R.string.new_features_27_0_f86)
          .addHeading(R.string.new_features_27_0_f87_heading)
          .addText(R.string.new_features_27_0_f87)
          .addHeading(R.string.new_features_27_0_f88_heading)
          .addText(R.string.new_features_27_0_f88)
          .addHeading(R.string.new_features_27_0_f90_heading)
          .addText(R.string.new_features_27_0_f90)
          .addHeading(R.string.new_features_27_0_f98_heading)
          .addText(R.string.new_features_27_0_f98)
          .addHeading(R.string.new_features_27_0_f99_heading)
          .addText(R.string.new_features_27_0_f99)
          .addHeading(R.string.new_features_27_0_f100_heading)
          .addText(R.string.new_features_27_0_f100)
          .addHeading(R.string.new_features_27_0_f101_heading)
          .addText(R.string.new_features_27_0_f101)
          .addHeading(R.string.new_features_27_0_f113_heading)
          .addText(R.string.new_features_27_0_f113);

  static final PageConfig.Builder sandflyPhysicalKeyboards =
      PageConfig.builder(PAGE_ID_SANDFLY_PHYSICAL_KEYBOARDS, R.string.new_features_27_0_physical_title)
          .addHeading(R.string.new_features_27_0_f92_heading)
          .addText(R.string.new_features_27_0_f92)
          .addHeading(R.string.new_features_27_0_f93_heading)
          .addText(R.string.new_features_27_0_f93)
          .addHeading(R.string.new_features_27_0_f95_heading)
          .addText(R.string.new_features_27_0_f95)
          .addHeading(R.string.new_features_27_0_f96_heading)
          .addText(R.string.new_features_27_0_f96)
          .addHeading(R.string.new_features_27_0_f97_heading)
          .addText(R.string.new_features_27_0_f97);

  static final PageConfig.Builder sandflyBraille =
      PageConfig.builder(PAGE_ID_SANDFLY_BRAILLE_KEYBOARD, R.string.new_features_27_0_braille_title)
          .addHeading(R.string.new_features_27_0_f91_heading)
          .addText(R.string.new_features_27_0_f91)
          .addHeading(R.string.new_features_27_0_f102_heading)
          .addText(R.string.new_features_27_0_f102)
          .addHeading(R.string.new_features_27_0_f103_heading)
          .addText(R.string.new_features_27_0_f103)
          .addHeading(R.string.new_features_27_0_f104_heading)
          .addText(R.string.new_features_27_0_f104)
          .addHeading(R.string.new_features_27_0_f106_heading)
          .addText(R.string.new_features_27_0_f106)
          .addHeading(R.string.new_features_27_0_f107_heading)
          .addText(R.string.new_features_27_0_f107)
          .addHeading(R.string.new_features_27_0_f108_heading)
          .addText(R.string.new_features_27_0_f108)
          .addHeading(R.string.new_features_27_0_f109_heading)
          .addText(R.string.new_features_27_0_f109)
          .addHeading(R.string.new_features_27_0_f110_heading)
          .addText(R.string.new_features_27_0_f110)
          .addHeading(R.string.new_features_27_0_f111_heading)
          .addText(R.string.new_features_27_0_f111)
          .addHeading(R.string.new_features_27_0_f112_heading)
          .addText(R.string.new_features_27_0_f112);

  static final PageConfig.Builder sandflyAnnouncements =
      PageConfig.builder(PAGE_ID_SANDFLY_ANNOUNCEMENTS, R.string.new_features_27_0_announce_title)
          .addHeading(R.string.new_features_27_0_f50_heading)
          .addText(R.string.new_features_27_0_f50)
          .addHeading(R.string.new_features_27_0_f51_heading)
          .addText(R.string.new_features_27_0_f51)
          .addHeading(R.string.new_features_27_0_f52_heading)
          .addText(R.string.new_features_27_0_f52)
          .addHeading(R.string.new_features_27_0_f53_heading)
          .addText(R.string.new_features_27_0_f53)
          .addHeading(R.string.new_features_27_0_f54_heading)
          .addText(R.string.new_features_27_0_f54)
          .addHeading(R.string.new_features_27_0_f55_heading)
          .addText(R.string.new_features_27_0_f55)
          .addHeading(R.string.new_features_27_0_f57_heading)
          .addText(R.string.new_features_27_0_f57)
          .addHeading(R.string.new_features_27_0_f79_heading)
          .addText(R.string.new_features_27_0_f79)
          .addHeading(R.string.new_features_27_0_f80_heading)
          .addText(R.string.new_features_27_0_f80)
          .addHeading(R.string.new_features_27_0_f81_heading)
          .addText(R.string.new_features_27_0_f81)
          .addHeading(R.string.new_features_27_0_f82_heading)
          .addText(R.string.new_features_27_0_f82);

  static final PageConfig.Builder sandflyVoices =
      PageConfig.builder(PAGE_ID_SANDFLY_VOICES, R.string.new_features_27_0_voices_title)
          .addHeading(R.string.new_features_27_0_f64_heading)
          .addText(R.string.new_features_27_0_f64)
          .addHeading(R.string.new_features_27_0_f65_heading)
          .addText(R.string.new_features_27_0_f65)
          .addHeading(R.string.new_features_27_0_f66_heading)
          .addText(R.string.new_features_27_0_f66)
          .addHeading(R.string.new_features_27_0_f67_heading)
          .addText(R.string.new_features_27_0_f67)
          .addHeading(R.string.new_features_27_0_f68_heading)
          .addText(R.string.new_features_27_0_f68)
          .addHeading(R.string.new_features_27_0_f69_heading)
          .addText(R.string.new_features_27_0_f69)
          .addHeading(R.string.new_features_27_0_f70_heading)
          .addText(R.string.new_features_27_0_f70)
          .addHeading(R.string.new_features_27_0_f71_heading)
          .addText(R.string.new_features_27_0_f71)
          .addHeading(R.string.new_features_27_0_f72_heading)
          .addText(R.string.new_features_27_0_f72)
          .addHeading(R.string.new_features_27_0_f73_heading)
          .addText(R.string.new_features_27_0_f73)
          .addHeading(R.string.new_features_27_0_f74_heading)
          .addText(R.string.new_features_27_0_f74)
          .addHeading(R.string.new_features_27_0_f75_heading)
          .addText(R.string.new_features_27_0_f75)
          .addHeading(R.string.new_features_27_0_f76_heading)
          .addText(R.string.new_features_27_0_f76)
          .addHeading(R.string.new_features_27_0_f77_heading)
          .addText(R.string.new_features_27_0_f77);

  static final PageConfig.Builder sandflyRecognition =
      PageConfig.builder(PAGE_ID_SANDFLY_RECOGNITION, R.string.new_features_27_0_ai_title)
          .addHeading(R.string.new_features_27_0_f114_heading)
          .addText(R.string.new_features_27_0_f114)
          .addHeading(R.string.new_features_27_0_f115_heading)
          .addText(R.string.new_features_27_0_f115)
          .addHeading(R.string.new_features_27_0_f116_heading)
          .addText(R.string.new_features_27_0_f116)
          .addHeading(R.string.new_features_27_0_f117_heading)
          .addText(R.string.new_features_27_0_f117)
          .addHeading(R.string.new_features_27_0_f118_heading)
          .addText(R.string.new_features_27_0_f118)
          .addHeading(R.string.new_features_27_0_f119_heading)
          .addText(R.string.new_features_27_0_f119)
          .addHeading(R.string.new_features_27_0_f120_heading)
          .addText(R.string.new_features_27_0_f120)
          .addHeading(R.string.new_features_27_0_f121_heading)
          .addText(R.string.new_features_27_0_f121)
          .addHeading(R.string.new_features_27_0_f122_heading)
          .addText(R.string.new_features_27_0_f122)
          .addHeading(R.string.new_features_27_0_f123_heading)
          .addText(R.string.new_features_27_0_f123)
          .addHeading(R.string.new_features_27_0_f126_heading)
          .addText(R.string.new_features_27_0_f126)
          .addHeading(R.string.new_features_27_0_f127_heading)
          .addText(R.string.new_features_27_0_f127)
          .addHeading(R.string.new_features_27_0_f128_heading)
          .addText(R.string.new_features_27_0_f128)
          .addHeading(R.string.new_features_27_0_f130_heading)
          .addText(R.string.new_features_27_0_f130);

  static final PageConfig.Builder sandflyCalls =
      PageConfig.builder(PAGE_ID_SANDFLY_CALLS, R.string.new_features_27_0_calls_title)
          .addHeading(R.string.new_features_27_0_f131_heading)
          .addText(R.string.new_features_27_0_f131)
          .addHeading(R.string.new_features_27_0_f132_heading)
          .addText(R.string.new_features_27_0_f132)
          .addHeading(R.string.new_features_27_0_f133_heading)
          .addText(R.string.new_features_27_0_f133)
          .addHeading(R.string.new_features_27_0_f134_heading)
          .addText(R.string.new_features_27_0_f134)
          .addHeading(R.string.new_features_27_0_f135_heading)
          .addText(R.string.new_features_27_0_f135)
          .addHeading(R.string.new_features_27_0_f136_heading)
          .addText(R.string.new_features_27_0_f136)
          .addHeading(R.string.new_features_27_0_f137_heading)
          .addText(R.string.new_features_27_0_f137)
          .addHeading(R.string.new_features_27_0_f38_heading)
          .addText(R.string.new_features_27_0_f38)
          .addHeading(R.string.new_features_27_0_f39_heading)
          .addText(R.string.new_features_27_0_f39)
          .addHeading(R.string.new_features_27_0_f40_heading)
          .addText(R.string.new_features_27_0_f40)
          .addHeading(R.string.new_features_27_0_f43_heading)
          .addText(R.string.new_features_27_0_f43)
          .addHeading(R.string.new_features_27_0_f44_heading)
          .addText(R.string.new_features_27_0_f44);

  static final PageConfig.Builder sandflyMacros =
      PageConfig.builder(PAGE_ID_SANDFLY_MACROS, R.string.new_features_27_0_commands_title)
          .addHeading(R.string.new_features_27_0_f58_heading)
          .addText(R.string.new_features_27_0_f58)
          .addHeading(R.string.new_features_27_0_f59_heading)
          .addText(R.string.new_features_27_0_f59)
          .addHeading(R.string.new_features_27_0_f60_heading)
          .addText(R.string.new_features_27_0_f60)
          .addHeading(R.string.new_features_27_0_f61_heading)
          .addText(R.string.new_features_27_0_f61)
          .addHeading(R.string.new_features_27_0_f12_heading)
          .addText(R.string.new_features_27_0_f12)
          .addHeading(R.string.new_features_27_0_f13_heading)
          .addText(R.string.new_features_27_0_f13)
          .addHeading(R.string.new_features_27_0_f139_heading)
          .addText(R.string.new_features_27_0_f139)
          .addHeading(R.string.new_features_27_0_f140_heading)
          .addText(R.string.new_features_27_0_f140)
          .addHeading(R.string.new_features_27_0_f141_heading)
          .addText(R.string.new_features_27_0_f141)
          .addHeading(R.string.new_features_27_0_f142_heading)
          .addText(R.string.new_features_27_0_f142)
          .addHeading(R.string.new_features_27_0_f143_heading)
          .addText(R.string.new_features_27_0_f143);

  static final PageConfig.Builder sandflyScripts =
      PageConfig.builder(PAGE_ID_SANDFLY_SCRIPTS, R.string.new_features_27_0_scripts_title)
          .addHeading(R.string.new_features_27_0_f144_heading)
          .addText(R.string.new_features_27_0_f144)
          .addHeading(R.string.new_features_27_0_f145_heading)
          .addText(R.string.new_features_27_0_f145)
          .addHeading(R.string.new_features_27_0_f146_heading)
          .addText(R.string.new_features_27_0_f146)
          .addHeading(R.string.new_features_27_0_f147_heading)
          .addText(R.string.new_features_27_0_f147)
          .addHeading(R.string.new_features_27_0_f148_heading)
          .addText(R.string.new_features_27_0_f148)
          .addHeading(R.string.new_features_27_0_f149_heading)
          .addText(R.string.new_features_27_0_f149)
          .addHeading(R.string.new_features_27_0_f150_heading)
          .addText(R.string.new_features_27_0_f150)
          .addHeading(R.string.new_features_27_0_f151_heading)
          .addText(R.string.new_features_27_0_f151)
          .addHeading(R.string.new_features_27_0_f152_heading)
          .addText(R.string.new_features_27_0_f152)
          .addHeading(R.string.new_features_27_0_f154_heading)
          .addText(R.string.new_features_27_0_f154)
          .addHeading(R.string.new_features_27_0_f155_heading)
          .addText(R.string.new_features_27_0_f155)
          .addHeading(R.string.new_features_27_0_f156_heading)
          .addText(R.string.new_features_27_0_f156)
          .addHeading(R.string.new_features_27_0_f157_heading)
          .addText(R.string.new_features_27_0_f157)
          .addHeading(R.string.new_features_27_0_f159_heading)
          .addText(R.string.new_features_27_0_f159);

  // For TB 16.2
  static final PageConfig.Builder updateWelcome =
      PageConfig.builder(PAGE_ID_UPDATE_WELCOME, R.string.welcome_to_updated_sandfly_title)
          .addExitBanner(SUPPORT_EXIT_BANNER)
          .addTextWithTtsSpan(
              R.string.update_welcome_sandfly_16_2, R.string.update_welcome_sandfly_16_2_tts);

  static final PageConfig.Builder newSettingsLayout =
      PageConfig.builder(PAGE_ID_NEW_SETTINGS_LAYOUT, R.string.new_settings_layout_title)
          .addText(R.string.new_settings_layout_text);

  static final PageConfig.Builder announcingTextFormatting =
      PageConfig.builder(
              PAGE_ID_ANNOUNCING_TEXT_FORMATTING, R.string.announcing_text_formatting_title)
          .setShowingPredicate(SUPPORT_TEXT_FORMATTING)
          .addText(R.string.announcing_text_formatting_header)
          .addTextWithBullet(R.string.announcing_text_formatting_option1)
          .addTextWithBullet(R.string.announcing_text_formatting_option2, /* subText= */ true)
          .addText(R.string.announcing_text_formatting_middle)
          .addHtml(R.string.announcing_text_formatiing_sample)
          .addTextWithSettingsLinks(
              R.string.announcing_text_formatting_tail,
              ImmutableList.of(R.string.text_formatting_options_settings_path),
              ImmutableList.of(R.string.text_formatting_options_settings_path_tts),
              ImmutableList.of(TEXT_FORMATTING_OPTIONS));

  static final PageConfig.Builder shortcutForDictation =
      PageConfig.builder(PAGE_ID_SHORTCUT_FOR_DICTATION, R.string.shortcut_for_dictation_title)
          .setShowingPredicate(SUPPORT_VOICE_DICTATION_WITH_GOOGLE_PLAY)
          .addHtml(R.string.shortcut_for_dictation_content);

  static final PageConfig.Builder shortcutForDictationWithoutGooglePlay =
      PageConfig.builder(
              PAGE_ID_SHORTCUT_FOR_DICTATION_WITHOUT_GOOGLE_PLAY,
              R.string.shortcut_for_dictation_title)
          .setShowingPredicate(SUPPORT_VOICE_DICTATION_WITHOUT_GOOGLE_PLAY)
          .addHtml(R.string.shortcut_for_dictation_content_without_google_play);

  static final PageConfig.Builder splitTapEverywhere =
      PageConfig.builder(PAGE_ID_SPLIT_TAP_EVERYWHERE, R.string.split_tap_everywhere_title)
          .setShowingPredicate(SUPPORT_SPLIT_TAP_EVERYWHERE)
          .addText(R.string.split_tap_everywhere_text);

  static final PageConfig.Builder enhancedKeymap =
      PageConfig.builder(PAGE_ID_KEYBOARD_ENHANCED_KEYMAP, R.string.keyboard_enhanced_keymap_title)
          .setShowingPredicate(SUPPORT_KEYBOARD_ENHANCED_KEYMAP)
          .addTextWithSettingsLinks(
              R.string.keyboard_enhanced_keymap_text,
              ImmutableList.of(
                  R.string.keyboard_shortcuts_link, R.string.braille_display_settings_link),
              ImmutableList.of(
                  R.string.keyboard_shortcuts_link_tts, R.string.braille_display_settings_link),
              ImmutableList.of(KEYBOARD_SHORTCUT, BRAILLE_DISPLAY));

  static final PageConfig.Builder smartBrowseMode =
      PageConfig.builder(
              PAGE_ID_KEYBOARD_SMART_BROWSE_MODE, R.string.keyboard_smart_browse_mode_title)
          .addTextWithSettingsLinks(
              R.string.keyboard_smart_browse_mode_text,
              ImmutableList.of(R.string.navigation_settings_link),
              ImmutableList.of(R.string.navigation_settings_link_tts),
              ImmutableList.of(NAVIGATION_SETTINGS));

  static final PageConfig.Builder keyboardTutorial =
      PageConfig.builder(PAGE_ID_KEYBOARD_TUTORIAL, R.string.keyboard_tutorial_title)
          .setShowingPredicate(SUPPORT_KEYBOARD_TUTORIAL)
          .addTextWithSettingsLinks(
              R.string.keyboard_tutorial_text,
              ImmutableList.of(R.string.tutorial_link),
              ImmutableList.of(R.string.tutorial_link_tts),
              ImmutableList.of(TUTORIAL));

  // Training
  static TrainingConfig getSandFlyOnBoardingForSettings() {
    return constructOnBoardingConfigBuilder()
        .setSupportNavigateUpArrow(true)
        .setExitButtonOnlyShowOnLastPage(true)
        .build();
  }

  static TrainingConfig getSandFlyOnBoardingForUpdated() {
    return constructOnBoardingConfigBuilder().build();
  }

  static final TrainingConfig ON_BOARDING_FOR_MULTIFINGER_GESTURES =
      TrainingConfig.builder(R.string.welcome_to_updated_sandfly_title)
          .setPages(ImmutableList.of(welcomeToUpdatedSandFlyForMultiFingerGestures))
          .setButtons(ImmutableList.of(BUTTON_TYPE_EXIT))
          .build();

  private static TrainingConfig.Builder constructOnBoardingConfigBuilder() {
    return TrainingConfig.builder(R.string.new_feature_in_sandfly_title)
        .setPages(
            ImmutableList.of(
                sandflyPro,
                sandflyWeb,
                sandflyGestures,
                sandflyEdges,
                sandflyGestureTools,
                sandflyKeyboards,
                sandflyTyping,
                sandflyPhysicalKeyboards,
                sandflyBraille,
                sandflySpeech,
                sandflyAnnouncements,
                sandflyVoices,
                sandflyRecognition,
                sandflyCalls,
                sandflyMore,
                sandflyMacros))
        .addPageEndOfSection(sandflyScripts)
        .setButtons(DEFAULT_BUTTONS);
  }
}
// LINT.ThenChange(
// //depot/google3/java/io/github/aaron_gh/sandfly/screenreader/res/values/donottranslate.xml:onboarding_update,
// //depot/google3/java/io/github/aaron_gh/sandfly/screenreader/training/OnboardingInitiator.java:onboarding_update)
