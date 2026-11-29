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

package com.google.android.accessibility.talkback.training;

import static com.google.android.accessibility.talkback.trainingcommon.NavigationButtonBar.DEFAULT_BUTTONS;
import static com.google.android.accessibility.talkback.trainingcommon.PageConfig.PageAndContentPredicate.SUPPORT_SYSTEM_ACTIONS;

import com.google.android.accessibility.talkback.R;
import com.google.android.accessibility.talkback.trainingcommon.PageConfig;
import com.google.android.accessibility.talkback.trainingcommon.PageConfig.PageId;
import com.google.android.accessibility.talkback.trainingcommon.TrainingConfig;
import com.google.android.accessibility.talkback.trainingcommon.content.VoicePhrases;
import com.google.common.collect.ImmutableList;

/** The {@link PageConfig} and {@link TrainingConfig} of voice command and help page. */
final class VoiceCommandAndHelpConfigs {

  private VoiceCommandAndHelpConfigs() {}

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Pages
  static final PageConfig.Builder VoiceCommandOverView =
      PageConfig.builder(PageId.PAGE_ID_VOICE_COMMAND_OVERVIEW, R.string.voice_commands_help_title)
          .hidePageNumber()
          .setEndOfSection()
          .addText(
              R.string.voice_commands_help_description, ImmutableList.of(R.string.title_pref_help))
          .addText(R.string.voice_commands_help_hint)
          .addLink(
              R.string.shortcut_title_reading_control,
              R.string.voice_commands_help_reading_controls_description,
              R.drawable.quantum_gm_ic_hearing_googblue_24,
              R.string.voice_commands_help_reading_controls_title)
          .addLink(
              R.string.voice_commands_help_find_items_title,
              R.string.voice_commands_help_find_items_description,
              R.drawable.quantum_gm_ic_search_googblue_24,
              R.string.voice_commands_help_find_items_title)
          .addLink(
              R.string.shortcut_title_text_editing,
              R.string.voice_commands_help_text_editing_description,
              R.drawable.quantum_gm_ic_text_fields_alt_googblue_24,
              R.string.shortcut_title_text_editing)
          .addLink(
              R.string.voice_commands_help_text_field_title,
              R.string.voice_commands_help_text_field_description,
              R.drawable.quantum_gm_ic_text_fields_alt_googblue_24,
              R.string.voice_commands_help_text_field_title)
          .addLink(
              R.string.voice_commands_help_device_navigation_title,
              R.string.voice_commands_help_device_navigation_description,
              R.drawable.quantum_gm_ic_smartphone_googblue_24,
              R.string.voice_commands_help_device_navigation_title)
          .addLink(
              R.string.voice_commands_help_other_commands_title,
              R.string.voice_commands_help_other_commands_description,
              R.drawable.quantum_gm_ic_more_horiz_googblue_24,
              R.string.voice_commands_help_other_commands_title)
          .addLink(
              R.string.voice_commands_help_more_title,
              R.string.voice_commands_help_more_description,
              R.drawable.quantum_gm_ic_more_horiz_googblue_24,
              R.string.voice_commands_help_more_title)
          .addText(R.string.voice_commands_help_user_guide);

  static final PageConfig.Builder VoiceCommandReadingControls =
      PageConfig.builder(
              PageId.PAGE_ID_VOICE_COMMAND_READING_CONTROLS,
              R.string.voice_commands_help_reading_controls_title)
          .addTextWithBullet(R.string.shortcut_read_from_current)
          .addTextWithBullet(R.string.title_read_from_top)
          .addTextWithBullet(R.string.voice_commands_help_next)
          .addSubText(R.string.voice_commands_help_next_description)
          .addTextWithBullet(R.string.voice_commands_help_navigation)
          .addSubText(R.string.voice_commands_help_navigation_description)
          .addTextWithBullet(R.string.voice_commands_help_speech_rate)
          .addSubText(R.string.voice_commands_help_speech_rate_description)
          .addTextWithBullet(R.string.voice_commands_help_verbosity)
          .addSubText(R.string.voice_commands_help_verbosity_description)
          .addTextWithBullet(R.string.voice_commands_first)
          .addSubText(R.string.voice_commands_help_first_description)
          .addTextWithBullet(R.string.voice_commands_last)
          .addSubText(R.string.voice_commands_help_last_description)
          .addTextWithBullet(R.string.voice_commands_languages)
          .addSubText(R.string.voice_commands_help_languages_description);

  static final PageConfig.Builder VoiceCommandFindItems =
      PageConfig.builder(
              PageId.PAGE_ID_VOICE_COMMAND_FIND_ITEMS,
              R.string.voice_commands_help_find_items_title)
          .addTextWithBullet(R.string.voice_commands_help_find_text)
          .addSubText(R.string.voice_commands_help_find_text_description)
          .addTextWithBullet(R.string.voice_commands_find)
          .addSubText(R.string.voice_commands_help_find_description)
          .addTextWithBullet(R.string.voice_commands_screen_search)
          .addSubText(R.string.voice_commands_help_screen_search_description);

  static final PageConfig.Builder VoiceCommandTextEditing =
      PageConfig.builder(
              PageId.PAGE_ID_VOICE_COMMAND_TEXT_EDITING, R.string.shortcut_title_text_editing)
          .addTextWithBullet(R.string.voice_commands_help_type_text)
          .addTextWithBullet(android.R.string.selectAll)
          .addTextWithBullet(R.string.voice_commands_select)
          .addTextWithBullet(R.string.voice_commands_deselect)
          .addTextWithBullet(android.R.string.copy)
          .addSubText(R.string.voice_commands_help_copy_description)
          .addTextWithBullet(android.R.string.cut)
          .addSubText(R.string.voice_commands_help_cut_description)
          .addTextWithBullet(R.string.voice_commands_delete)
          .addSubText(R.string.voice_commands_help_delete_description)
          .addTextWithBullet(android.R.string.paste)
          .addTextWithBullet(R.string.voice_commands_edit_options);

  /** SandFly's phrases for the text of a text field, from the phrases voice commands accept. */
  static final PageConfig.Builder VoiceCommandTextField =
      PageConfig.builder(
              PageId.PAGE_ID_VOICE_COMMAND_TEXT_FIELD, R.string.voice_commands_help_text_field_title)
          .addGeneratedText(
              /* bullet= */ false,
              context ->
                  VoicePhrases.withUnitWords(context, R.string.voice_commands_help_text_field_units))
          .addVoicePhrases(R.array.voice_commands_text_next)
          .addSubText(R.string.voice_commands_help_text_next_description)
          .addVoicePhrases(R.array.voice_commands_text_previous)
          .addSubText(R.string.voice_commands_help_text_previous_description)
          .addVoicePhrases(R.array.voice_commands_text_start)
          .addSubText(R.string.voice_commands_help_text_start_description)
          .addVoicePhrases(R.array.voice_commands_text_end)
          .addSubText(R.string.voice_commands_help_text_end_description)
          .addVoicePhrases(R.array.voice_commands_text_move)
          .addSubText(R.string.voice_commands_help_text_move_description)
          .addVoicePhrases(R.array.voice_commands_text_select)
          .addSubText(R.string.voice_commands_help_text_select_description)
          .addVoicePhrases(R.array.voice_commands_text_copy)
          .addSubText(R.string.voice_commands_help_text_copy_description)
          .addVoicePhrases(R.array.voice_commands_text_cut)
          .addSubText(R.string.voice_commands_help_text_cut_description)
          .addVoicePhrases(R.array.voice_commands_text_delete)
          .addSubText(R.string.voice_commands_help_text_delete_description)
          .addVoicePhrases(R.array.voice_commands_type_text)
          .addSubText(R.string.voice_commands_help_type_description)
          .addVoicePhrases(R.array.voice_commands_new_line)
          .addSubText(R.string.voice_commands_help_new_line_description);

  /** SandFly's other phrases, from the phrases voice commands accept. */
  static final PageConfig.Builder VoiceCommandMore =
      PageConfig.builder(PageId.PAGE_ID_VOICE_COMMAND_MORE, R.string.voice_commands_help_more_title)
          .addVoicePhrases(R.array.voice_commands_open)
          .addSubText(R.string.voice_commands_help_open_description)
          .addVoicePhrases(R.array.voice_commands_run)
          .addSubText(R.string.voice_commands_help_run_description)
          .addVoicePhrases(R.array.voice_commands_tap)
          .addSubText(R.string.voice_commands_help_tap_description)
          .addVoicePhrases(R.array.voice_commands_call)
          .addSubText(R.string.voice_commands_help_call_description)
          .addVoicePhrases(R.array.voice_commands_message)
          .addSubText(R.string.voice_commands_help_message_description)
          .addVoicePhrases(R.array.voice_commands_describe_screen)
          .addSubText(R.string.voice_commands_help_describe_screen_description)
          .addVoicePhrases(R.array.voice_commands_describe_image)
          .addSubText(R.string.voice_commands_help_describe_image_description)
          .addVoicePhrases(R.array.voice_commands_send_image_description)
          .addSubText(R.string.voice_commands_help_send_image_description)
          .addVoicePhrases(R.array.voice_commands_send_screen_description)
          .addSubText(R.string.voice_commands_help_send_screen_description)
          .addVoicePhrases(R.array.voice_commands_send_previous)
          .addSubText(R.string.voice_commands_help_send_previous_description)
          .addVoicePhrases(R.array.voice_commands_copy_result)
          .addSubText(R.string.voice_commands_help_copy_result_description)
          .addVoicePhrases(R.array.voice_commands_wait)
          .addSubText(R.string.voice_commands_help_wait_description)
          .addGeneratedText(
              /* bullet= */ true,
              context -> VoicePhrases.withChainWords(context, R.string.voice_commands_help_chain));

  static final PageConfig.Builder VoiceCommandDeviceNavigation =
      PageConfig.builder(
              PageId.PAGE_ID_VOICE_COMMAND_DEVICE_NAVIGATION,
              R.string.voice_commands_help_device_navigation_title)
          .hidePageNumber()
          .addTextWithBullet(R.string.voice_commands_home)
          .addTextWithBullet(R.string.voice_commands_back)
          .addTextWithBullet(R.string.voice_commands_notifications)
          .addTextWithBullet(R.string.voice_commands_quick_settings)
          .addTextWithBullet(R.string.voice_commands_overview)
          .addSubText(R.string.voice_commands_help_overview_description)
          .addTextWithBullet(R.string.voice_commands_all_apps, SUPPORT_SYSTEM_ACTIONS)
          .addTextWithBullet(R.string.voice_commands_assistant)
          .addSubText(R.string.voice_commands_help_assistant_description);

  static final PageConfig.Builder VoiceCommandOtherCommands =
      PageConfig.builder(
              PageId.PAGE_ID_VOICE_COMMAND_OTHER_COMMANDS,
              R.string.voice_commands_help_other_commands_title)
          .addTextWithBullet(R.string.voice_commands_sandfly_settings)
          .addTextWithBullet(R.string.shortcut_enable_dimming)
          .addSubText(R.string.voice_commands_help_hide_screen_description)
          .addTextWithBullet(R.string.shortcut_disable_dimming)
          .addSubText(R.string.voice_commands_help_show_screen_description)
          .addTextWithBullet(R.string.title_custom_action)
          .addSubText(R.string.voice_commands_help_actions_description)
          .addTextWithBullet(R.string.voice_commands_help_label)
          .addSubText(R.string.voice_commands_help_label_description)
          .addTextWithBullet(R.string.voice_commands_stop)
          .addSubText(R.string.voice_commands_help_stop_description);

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Training

  public static final TrainingConfig VOICE_COMMAND_HELP =
      TrainingConfig.builder(R.string.voice_commands_help_title)
          .addPageWithoutNumberAndNavigationBar(VoiceCommandOverView)
          .addPageEndOfSection(VoiceCommandReadingControls)
          .addPageEndOfSection(VoiceCommandFindItems)
          .addPageEndOfSection(VoiceCommandTextEditing)
          .addPageEndOfSection(VoiceCommandTextField)
          .addPageEndOfSection(VoiceCommandDeviceNavigation)
          .addPageEndOfSection(VoiceCommandOtherCommands)
          .addPageEndOfSection(VoiceCommandMore)
          .setButtons(DEFAULT_BUTTONS)
          .setSupportNavigateUpArrow(true)
          .build();
}
