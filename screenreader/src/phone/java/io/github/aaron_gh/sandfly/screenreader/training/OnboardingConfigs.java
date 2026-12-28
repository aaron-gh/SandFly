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
          .addHeading(R.string.new_features_27_0_also_heading)
          .addText(R.string.new_features_27_0_pro_also);

  static final PageConfig.Builder sandflyWeb =
      PageConfig.builder(PAGE_ID_SANDFLY_OTHER, R.string.new_features_27_0_web_title)
          .addHeading(R.string.new_features_27_0_browse_heading)
          .addText(R.string.new_features_27_0_browse)
          .addHeading(R.string.new_features_27_0_math_heading)
          .addText(R.string.new_features_27_0_math)
          .addHeading(R.string.new_features_27_0_chart_heading)
          .addText(R.string.new_features_27_0_chart)
          .addHeading(R.string.new_features_27_0_also_heading)
          .addText(R.string.new_features_27_0_web_also);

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
          .addText(R.string.new_features_27_0_tap)
          .addHeading(R.string.new_features_27_0_also_heading)
          .addText(R.string.new_features_27_0_gestures_also);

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
          .addText(R.string.new_features_27_0_chords)
          .addHeading(R.string.new_features_27_0_also_heading)
          .addText(R.string.new_features_27_0_keyboards_also);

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
          .addText(R.string.new_features_27_0_subtitles)
          .addHeading(R.string.new_features_27_0_also_heading)
          .addText(R.string.new_features_27_0_speech_also);

  static final PageConfig.Builder sandflyMore =
      PageConfig.builder(PAGE_ID_SANDFLY_COMMANDS, R.string.new_features_27_0_more_title)
          .addHeading(R.string.new_features_27_0_volume_heading)
          .addText(R.string.new_features_27_0_volume)
          .addHeading(R.string.new_features_27_0_folders_heading)
          .addText(R.string.new_features_27_0_folders)
          .addHeading(R.string.new_features_27_0_menu_grid_heading)
          .addText(R.string.new_features_27_0_menu_grid)
          .addHeading(R.string.new_features_27_0_updates_heading)
          .addText(R.string.new_features_27_0_updates)
          .addHeading(R.string.new_features_27_0_also_heading)
          .addText(R.string.new_features_27_0_more_also);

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
            ImmutableList.of(sandflyPro, sandflyWeb, sandflyGestures, sandflyKeyboards, sandflySpeech))
        .addPageEndOfSection(sandflyMore)
        .setButtons(DEFAULT_BUTTONS);
  }
}
// LINT.ThenChange(
// //depot/google3/java/io/github/aaron_gh/sandfly/screenreader/res/values/donottranslate.xml:onboarding_update,
// //depot/google3/java/io/github/aaron_gh/sandfly/screenreader/training/OnboardingInitiator.java:onboarding_update)
