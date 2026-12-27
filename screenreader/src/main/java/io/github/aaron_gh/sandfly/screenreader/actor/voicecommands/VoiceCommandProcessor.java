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
package io.github.aaron_gh.sandfly.screenreader.actor.voicecommands;

import static io.github.aaron_gh.sandfly.screenreader.Feedback.UniversalSearch.Action.TOGGLE_SEARCH;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_ALL_APPS;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_BACK;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_BRIGHTEN_SCREEN;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_COPY;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_COPY_LAST_SPOKEN_UTTERANCE;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_CUT;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_DELETE;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_DIM_SCREEN;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_END_SELECT;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_FIND;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_FIRST;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_HOME;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_INSERT;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_LABEL;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_LAST;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_NEXT_GRANULARITY;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_NOTIFICATIONS;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_PASTE;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_QUICK_SETTINGS;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_RECENT;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_REPEAT_SEARCH;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_SELECT_ALL;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_SHOW_COMMAND_LIST;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_START_AT_CURSOR;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_START_AT_TOP;
import static io.github.aaron_gh.sandfly.screenreader.Interpretation.VoiceCommand.Action.VOICE_COMMAND_START_SELECT;
import static io.github.aaron_gh.sandfly.screenreader.actor.voicecommands.VoiceCommandActor.RECOGNITION_SPEECH_DELAY_MS;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_RECOGNIZED;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_ALL_APPS;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_ASSISTANT;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_BACK;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_COPY;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_COPY_LAST_UTTERANCE;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_CUSTOM_ACTION;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_CUT;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_DELETE;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_END_SELECT;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_FIND;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_FIRST;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_GEMINI;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_GRANULARITY;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_HELP;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_HIDE_SCREEN;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_HOME;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_INSERT;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_LABEL;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_LANGUAGE;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_LAST;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_NEXT_CONTROL;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_NEXT_HEADING;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_NEXT_LANDMARK;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_NEXT_LINK;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_NOTIFICATION;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_PASTE;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_QUICK_SETTING;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_QUIT;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_READ_FROM_CURSOR;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_READ_FROM_TOP;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_RECENT_APPS;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_SCREEN_SEARCH;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_SELECT_ALL;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_SHOW_SCREEN;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_SPEECH_RATE_DECREASE;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_SPEECH_RATE_INCREASE;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_START_SELECT;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_TYPE_SANDFLY_SETTING;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VOICE_COMMAND_UNRECOGNIZED;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.CUSTOM_ACTION;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.LANGUAGE;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;

import android.content.Intent;
import android.text.TextUtils;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity;
import io.github.aaron_gh.sandfly.screenreader.preference.SettingsScreenLauncher;
import io.github.aaron_gh.sandfly.screenreader.ActorState;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Interpretation;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.actor.DimScreenActor;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiConfiguration;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.VoiceCommandTypeId;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.EditCommandField;
import io.github.aaron_gh.sandfly.screenreader.menurules.RuleAction;
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController;
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting;
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.LocaleUtils;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.SettingsUtils;
import io.github.aaron_gh.sandfly.utils.SpannableUtils;
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils;
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity;
import io.github.aaron_gh.sandfly.utils.monitor.RecentUserInput;
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;
import io.github.aaron_gh.sandfly.utils.screencapture.ScreenshotCapture;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.ArrayList;
import java.util.List;
import org.checkerframework.checker.nullness.qual.Nullable;

// TODO: Refactoring this class as a feedback-mapper class
/** Class to handle voice commands and calls from {@link VoiceCommandActor}. */
public class VoiceCommandProcessor {

  private static final String LOG_TAG = "VoiceCommandProcessor";

  private final SandFlyService service;
  private Pipeline.FeedbackReturner pipeline;
  private Pipeline.InterpretationReceiver interpretationReceiver;
  private final AccessibilityFocusMonitor accessibilityFocusMonitor;
  private ListMenuManager menuManager;
  private SelectorController selectorController;
  private ActorState actorState;
  private final SandFlyAnalytics analytics;

  private boolean echoNotRecognizedTextEnabled;

  // While handleIfRecognized runs: whether the command was recognized, and that a command that
  // isn't says nothing.
  private boolean recognized;
  private boolean quietWhenNotRecognized;

  ////////////////////////////////////////////////////////////////////////////////////////////////
  private List<String> granularityCommandList;

  private static final int[] typeCommandResArray = {
    R.string.voice_commands_type,
    R.string.voice_commands_input,
    R.string.voice_commands_dictate,
    R.string.voice_commands_write,
    R.string.voice_commands_Spell
  };

  private static final int[] sandflySettingCommandResArray = {
    R.string.voice_commands_sandfly_settings,
    R.string.voice_commands_sandfly_setting,
    R.string.voice_commands_talkback_settings,
    R.string.voice_commands_talkback_setting
  };

  private static final int[] finishSelectCommandResArray = {
    R.string.voice_commands_finish_select,
    R.string.voice_commands_finish_selection_mode,
    R.string.voice_commands_finish_selection,
    R.string.voice_commands_end_select
  };

  private static final int[] selectCommandResArray = {
    R.string.voice_commands_select,
    R.string.voice_commands_start_select,
    R.string.voice_commands_start_selection,
    R.string.voice_commands_start_selection_mode
  };

  private static final int[] languageCommandResArray = {
    R.string.voice_commands_language, R.string.voice_commands_languages
  };

  private static final int[] actionsCommandResArray = {
    R.string.title_custom_action,
    R.string.voice_commands_custom_actions,
    R.string.voice_commands_action
  };

  private static final int[] quickSettingCommandResArray = {
    R.string.voice_commands_quick_settings, R.string.voice_commands_quick_setting
  };

  private static final int[] showScreenCommandResArray = {
    R.string.shortcut_disable_dimming,
    R.string.voice_commands_brighten_screen,
    R.string.voice_commands_restore_screen,
    R.string.voice_commands_cancel_hide_screen
  };

  private static final int[] notificationsCommandResArray = {
    R.string.voice_commands_notification, R.string.voice_commands_notifications
  };

  private static final int[] hideScreenCommandResArray = {
    R.string.voice_commands_dim, R.string.voice_commands_darken
  };

  private static final int[] readFromNextCommandResArray = {
    R.string.shortcut_read_from_current, R.string.voice_commands_read_from_next
  };

  private static final int[] overviewCommandResArray = {
    R.string.voice_commands_overview, R.string.voice_commands_recent_apps,
    R.string.voice_commands_recent, R.string.voice_commands_recents
  };

  private static final int[] granularityCommandArray = {
    R.string.voice_commands_navigation_by_parameter,
    R.string.voice_commands_parameter_navigation,
    R.string.voice_commands_parameter_granularity,
    R.string.voice_commands_read_by_parameter
  };

  // This sequence of granularity mode should always aligns with
  // SelectorController.SELECTOR_SETTINGS
  private static final int[] granularityModeArray = {
    R.string.granularity_character,
    R.string.granularity_word,
    R.string.granularity_line,
    R.string.granularity_paragraph,
    R.string.granularity_native_heading, // headings
    R.string.granularity_native_control, // controls
    R.string.granularity_web_landmark, // landmarks
    R.string.granularity_window,
    R.string.granularity_default
  };

  private static final int[] findCommandResArray = {
    R.string.voice_commands_find, R.string.voice_commands_search_for, R.string.voice_commands_search
  };

  public VoiceCommandProcessor(
      SandFlyService service,
      AccessibilityFocusMonitor accessibilityFocusMonitor,
      SelectorController selectorController,
      SandFlyAnalytics analytics) {
    this.service = service;
    this.accessibilityFocusMonitor = accessibilityFocusMonitor;
    this.selectorController = selectorController;
    this.analytics = analytics;
  }

  public void setPipeline(Pipeline.FeedbackReturner pipeline) {
    this.pipeline = pipeline;
  }

  public void setActorState(ActorState actorState) {
    this.actorState = actorState;
  }

  public void setPipelineInterpretationReceiver(
      Pipeline.InterpretationReceiver interpretationReceiver) {
    this.interpretationReceiver = interpretationReceiver;
  }

  public void setListMenuManager(ListMenuManager menuManager) {
    this.menuManager = menuManager;
  }

  public void setEchoRecognizedTextEnabled(boolean enable) {
    echoNotRecognizedTextEnabled = enable;
  }

  public void setSelectorController(SelectorController selectorController) {
    this.selectorController = selectorController;
  }

  private void dimScreenVoiceCommand(EventId eventId) {
    if (DimScreenActor.isSupported(service)) {
      sendInterpretation(VOICE_COMMAND_DIM_SCREEN, eventId);
    }
  }

  private void performGeminiCommand(EventId eventId, String prompt) {
    // TODO: Verify takeScreenshot by faking ScreenshotCapture.
    ScreenshotCapture.takeScreenshot(
        service,
        (screenCapture, isFormatSupported) -> {
          pipeline.returnFeedback(
              eventId, Feedback.geminiRequest(/* requestId= */ -1, prompt, screenCapture));
        });
  }

  /* Returns true if the recognized string is one of the voice commands. */
  @CanIgnoreReturnValue
  public boolean handleSpeechCommand(String command, boolean isPartialResult) {
    if (TextUtils.isEmpty(command)) {
      return false;
    }
    LogUtils.i(LOG_TAG, "handleSpeechCommand() command=\"%s\"", command);
    RecentUserInput.mark();
    EventId eventId = EVENT_ID_UNTRACKED;

    // Gemini voice command
    // command format: Gemini
    // TODO: When the code structure allows to test taking screenshot, add unit tests
    // of Gemini voice command.
    if (GeminiConfiguration.isGeminiVoiceCommandEnabled(service)
        && startsWith(command, R.string.voice_commands_gemini)) {
      performGeminiCommand(
          eventId, command.substring(service.getString(R.string.voice_commands_gemini).length()));
      pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_GEMINI);
      return true;
    }

    @Nullable AccessibilityNodeInfoCompat node = null;
    // select all voice command
    // command format: Select all
    if (equals(command, android.R.string.selectAll)) {
      node = getEditTextFocus();
      if (node != null) {
        sendInterpretation(VOICE_COMMAND_SELECT_ALL, node, eventId);
      }
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_SELECT_ALL);
      return true;
    }

    // hide screen command
    // command format: Hide screen,
    if (equals(command, R.string.shortcut_enable_dimming)) {
      dimScreenVoiceCommand(eventId);
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_HIDE_SCREEN);
      return true;
    }

    // finish selection mode voice command
    // command format: Finish select, Finish selection, Finish selection mode, End select
    int finishSelectCommand = equals(command, finishSelectCommandResArray);
    if (finishSelectCommand >= 0) {
      node = getEditTextFocus();
      if (node != null) {
        // TODO Separate VoiceCommandProcessor as feedback mapper and
        // command-pattern-matching.
        sendInterpretation(VOICE_COMMAND_END_SELECT, node, eventId);
      }
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_END_SELECT);
      return true;
    }

    // screen search voice command
    // command format: screen search, search on screen
    if (!FormFactorUtils.isAndroidWear()
        && (equals(command, R.string.voice_commands_screen_search)
            || equals(command, R.string.voice_commands_search_on_screen))) {
      pipeline.returnFeedback(eventId, Feedback.universalSearch(TOGGLE_SEARCH));
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_SCREEN_SEARCH);
      return true;
    }

    // select voice command
    // command format: select, start select, start selection mode, start selection
    int selectCommand = equals(command, selectCommandResArray);
    if (selectCommand >= 0) {
      node = getEditTextFocus();
      if (node != null) {
        sendInterpretation(VOICE_COMMAND_START_SELECT, node, eventId);
      }
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_START_SELECT);
      return true;
    }

    // actions voice command
    // command format: actions, custom actions
    int actionCommand = equals(command, actionsCommandResArray);
    if (actionCommand >= 0) {
      node = accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true);
      RuleAction ruleAction =
          new RuleAction(pipeline, actorState, accessibilityFocusMonitor, analytics);
      List<ContextMenuItem> menuItems =
          ruleAction.getMenuItemsForNode(service, node, /* includeAncestors= */ true);
      if (node == null || menuItems.isEmpty()) {
        menuManager.showMenu(CUSTOM_ACTION, eventId, R.string.voice_commands_no_actions_feedback);
      } else {
        menuManager.showMenu(CUSTOM_ACTION, eventId);
      }

      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_CUSTOM_ACTION);
      return true;
    }

    // next heading voice command
    // command format: next heading
    if (equals(command, R.string.voice_commands_next_heading)) {
      boolean result;
      node = accessibilityFocusMonitor.getAccessibilityFocus(false);
      result =
          sendInterpretation(VOICE_COMMAND_NEXT_GRANULARITY, CursorGranularity.HEADING, eventId);

      if (!result) {
        pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
        speakDelayed(service.getString(R.string.voice_commands_no_next_heading_feedback));
      }

      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_NEXT_HEADING);
      return true;
    }

    // next control voice command
    // command format: next control
    if (equals(command, R.string.voice_commands_next_control)) {
      node = accessibilityFocusMonitor.getAccessibilityFocus(false);

      if (!sendInterpretation(VOICE_COMMAND_NEXT_GRANULARITY, CursorGranularity.CONTROL, eventId)) {
        pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
        speakDelayed(service.getString(R.string.voice_commands_no_next_control_feedback));
      }
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_NEXT_CONTROL);
      return true;
    }

    // next link voice command
    // command format: next link
    if (equals(command, R.string.voice_commands_next_link)) {
      node = accessibilityFocusMonitor.getAccessibilityFocus(false);

      if (!sendInterpretation(VOICE_COMMAND_NEXT_GRANULARITY, CursorGranularity.LINK, eventId)) {
        pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
        speakDelayed(service.getString(R.string.voice_commands_no_next_link_feedback));
      }
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_NEXT_LINK);
      return true;
    }

    // word/characters/line/etc navigation set granularity command
    // command format: navigation by %s, %s granularity, read by %s
    if (granularityCommandList == null) {
      granularityCommandList = getCommandList(granularityCommandArray, granularityModeArray);
    }
    String granularityCommand = equals(command, granularityCommandList);
    if (granularityCommand != null) {
      int index = contains(granularityCommand, granularityModeArray);
      if (index >= 0) {
        Setting setting = SelectorController.getSettingByGranularityId(granularityModeArray[index]);
        // TODO Apply selector-changes to pipeline on VoiceCommandProcessor.
        selectorController.selectSetting(setting, /* showOverlay= */ false);
      }
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_GRANULARITY);
      return true;
    }

    // next landmark voice command
    // command format: next landmark
    if (equals(command, R.string.voice_commands_next_landmark)) {
      node = accessibilityFocusMonitor.getAccessibilityFocus(false);

      if (!WebInterfaceUtils.supportsWebActions(node)
          || !sendInterpretation(
              VOICE_COMMAND_NEXT_GRANULARITY, CursorGranularity.WEB_LANDMARK, eventId)) {
        pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
        speakDelayed(service.getString(R.string.voice_commands_no_next_landmark_feedback));
      }

      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_NEXT_LANDMARK);
      return true;
    }

    // show screen command
    // command format:show screen, brighten screen, restore screen, cancel hide screen
    int showScreenCommand = equals(command, showScreenCommandResArray);
    if (showScreenCommand >= 0) {
      if (DimScreenActor.isSupported(service)) {
        sendInterpretation(VOICE_COMMAND_BRIGHTEN_SCREEN, eventId);
      }
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_SHOW_SCREEN);
      return true;
    }

    // back voice command
    // command format: back, go back
    if (equals(command, R.string.voice_commands_back)
        || equals(command, R.string.voice_commands_go_back)) {
      sendInterpretation(VOICE_COMMAND_BACK, eventId);
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_BACK);
      return true;
    }

    // talk faster voice command
    // command format: increase speech rate
    if (equals(command, R.string.voice_commands_increase_speech_rate)) {
      selectorController.changeSpeechRate(eventId, /* isIncrease= */ true);
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_SPEECH_RATE_INCREASE);
      return true;
    }
    // talk slower voice command
    // command format: decrease speech rate
    if (equals(command, R.string.voice_commands_decrease_speech_rate)) {
      selectorController.changeSpeechRate(eventId, /* isIncrease= */ false);
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_SPEECH_RATE_DECREASE);
      return true;
    }

    // find voice command
    // command format: find *, search for *, search *, find
    int findCommand = startsWith(command, findCommandResArray);
    if (findCommand >= 0) {
      // "Find X": Find argument, starting from root (not focused node), so user need not navigate
      // to root before searching.
      boolean found = false;
      final CharSequence text = remainder(command, findCommand);
      if (TextUtils.isEmpty(text)) {
        found = sendInterpretation(VOICE_COMMAND_REPEAT_SEARCH, eventId);
      } else {
        found = sendInterpretation(VOICE_COMMAND_FIND, text, eventId);
      }
      if (!found) {
        speakDelayed(service.getString(R.string.msg_no_matches));
      }
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_FIND);
      return true;
    }

    // type voice command
    // command format: Type *, Input *, Dictate *, Write *, Spell *
    int inputCommand = startsWith(command, typeCommandResArray);
    if (inputCommand >= 0) {
      node = getEditTextFocus();
      if (node != null) {
        CharSequence inputText = remainder(command, inputCommand);
        if (!TextUtils.isEmpty(inputText)) {
          sendInterpretation(VOICE_COMMAND_INSERT, node, inputText, eventId);
        }
      }
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_INSERT);
      return true;
    }

    // label voice command
    // command format: Label *
    if (startsWith(command, R.string.voice_commands_label)) {
      CharSequence label = remainder(command, R.string.voice_commands_label);
      label = SpannableUtils.trimText(label);
      node = accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
      if (node != null && !TextUtils.isEmpty(label)) {
        boolean success = sendInterpretation(VOICE_COMMAND_LABEL, node, label, eventId);
        if (success) {
          String successFeedback = service.getString(R.string.voice_commands_label_saved);
          pipeline.returnFeedback(
              eventId, Feedback.speech(successFeedback, SpeakOptions.create()).setDelayMs(500));
        } else {
          speakDelayed(service.getString(R.string.voice_commands_cannot_label_feedback));
        }
      }
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_LABEL);
      return true;
    }

    // read from cursor voice command
    // command format: Read from cursor position, Read from cursor
    int readFromNextCommand = startsWith(command, readFromNextCommandResArray);
    if (readFromNextCommand >= 0) {
      sendInterpretation(VOICE_COMMAND_START_AT_CURSOR, eventId);
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_READ_FROM_CURSOR);
      return true;
    }

    // read from top voice command
    // command format: Read from top
    if (startsWith(command, R.string.shortcut_read_from_top)) {
      sendInterpretation(VOICE_COMMAND_START_AT_TOP, eventId);
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_READ_FROM_TOP);
      return true;
    }

    // Copy last spoken phrase
    // command format: Copy last spoken phrase
    if (startsWith(command, R.string.title_copy_last_spoken_phrase)) {
      sendInterpretation(VOICE_COMMAND_COPY_LAST_SPOKEN_UTTERANCE, eventId);
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_COPY_LAST_UTTERANCE);
      return true;
    }

    // quick setting voice command
    // command format: * quick setting *, * quick settings *
    int quickSettingCommand = contains(command, quickSettingCommandResArray);
    if (quickSettingCommand >= 0) {
      sendInterpretation(VOICE_COMMAND_QUICK_SETTINGS, eventId);
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_QUICK_SETTING);
      return true;
    }

    // start talkback setting voice command
    // command format: * talkback setting *, * talkback settings *
    int sandflySettingCommand = contains(command, sandflySettingCommandResArray);
    if (sandflySettingCommand >= 0 && SettingsUtils.allowLinksOutOfSettings(service)) {
      Intent intent = new Intent(service, SandFlyPreferencesActivity.class);
      intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
      SettingsScreenLauncher.start(service, intent);
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_SANDFLY_SETTING);
      return true;
    }

    // hide screen command
    // command format: * dim *, * darken *
    if (contains(command, hideScreenCommandResArray) >= 0) {
      dimScreenVoiceCommand(eventId);
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_HIDE_SCREEN);
      return true;
    }

    // copy voice command
    // command format: * copy *
    if (containsWord(command, R.string.voice_commands_copy)) {
      node = getEditTextFocus();
      if (node != null) {
        sendInterpretation(VOICE_COMMAND_COPY, node, eventId);
      }
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_COPY);
      return true;
    }

    // paste voice command
    // command format: * paste *
    if (containsWord(command, R.string.voice_commands_paste)) {
      node = getEditTextFocus();
      if (node != null) {
        sendInterpretation(VOICE_COMMAND_PASTE, node, eventId);
      }

      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_PASTE);
      return true;
    }

    // delete voice command
    // command format: * delete *
    if (containsWord(command, R.string.voice_commands_delete)) {
      node = getEditTextFocus();
      if (node != null) {
        sendInterpretation(VOICE_COMMAND_DELETE, node, eventId);
      }

      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_DELETE);
      return true;
    }

    // first voice command
    // command format: * first *, * top *
    if (containsWord(command, R.string.voice_commands_first)
        || (containsWord(command, R.string.voice_commands_top))) {
      boolean result = sendInterpretation(VOICE_COMMAND_FIRST, eventId);
      if (!result) {
        pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
      }
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_FIRST);
      return true;
    }

    // last voice command
    // command format: * last *, * bottom *
    if (containsWord(command, R.string.voice_commands_last)
        || containsWord(command, R.string.voice_commands_bottom)) {
      boolean result = sendInterpretation(VOICE_COMMAND_LAST, eventId);
      if (!result) {
        pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
      }
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_LAST);
      return true;
    }

    // language voice command
    // command format: * language *, * languages *
    int languageCommand = contains(command, languageCommandResArray);
    if (languageCommand >= 0) {
      menuManager.showMenu(LANGUAGE, eventId);
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_LANGUAGE);
      return true;
    }

    // notifications command
    // command format: * notification *, * notifications *
    int notificationCommand = contains(command, notificationsCommandResArray);
    if (notificationCommand >= 0) {
      boolean result = sendInterpretation(VOICE_COMMAND_NOTIFICATIONS, eventId);
      if (!result) {
        pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
      }

      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_NOTIFICATION);
      return true;
    }

    // all apps command
    // command format: * apps *
    if (containsWord(command, R.string.voice_commands_apps)
        && FeatureSupport.supportGetSystemActions(service)
        && !containsWord(command, R.string.voice_commands_recent)
        && !containsWord(command, R.string.voice_commands_recents)) {
      boolean result = sendInterpretation(VOICE_COMMAND_ALL_APPS, eventId);
      if (!result) {
        pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
      }
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_ALL_APPS);
      return true;
    }

    // Overview command
    // command format: " recent apps *, * recents *, * recent *, * overview *
    int overviewCommand = contains(command, overviewCommandResArray);
    if (overviewCommand >= 0) {
      boolean result = sendInterpretation(VOICE_COMMAND_RECENT, eventId);
      if (!result) {
        pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
      }
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_RECENT_APPS);
      return true;
    }

    // assistant voice command
    // command format: * assistant *
    if (containsWord(command, R.string.voice_commands_assistant)) {
      service.startActivity(
          new Intent(Intent.ACTION_VOICE_COMMAND).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_ASSISTANT);
      return true;
    }

    // home voice command
    // command format: * home *, * desktop *
    if (containsWord(command, R.string.voice_commands_home)
        || containsWord(command, R.string.voice_commands_desktop)) {
      sendInterpretation(VOICE_COMMAND_HOME, eventId);
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_HOME);
      return true;
    }

    // stop voice command
    // command format: * stop *, * quit *, * quite *, " pause *, nevermind, shut up
    if (containsWord(command, R.string.voice_commands_stop)
        || containsWord(command, R.string.voice_commands_quit)
        || containsWord(command, R.string.voice_commands_quiet)
        || containsWord(command, R.string.voice_commands_pause)
        || equals(command, R.string.voice_commands_nevermind)
        || equals(command, R.string.voice_commands_shut_up)) {
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_QUIT);
      return true;
    }

    // talk faster voice command
    // command format: * faster *, increase speech rate
    if (containsWord(command, R.string.voice_commands_faster)) {
      selectorController.changeSpeechRate(eventId, /* isIncrease= */ true);
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_SPEECH_RATE_INCREASE);
      return true;
    }

    // talk slower voice command
    // command format: * slower *, decrease speech rate
    if (containsWord(command, R.string.voice_commands_slower)) {
      selectorController.changeSpeechRate(eventId, /* isIncrease= */ false);
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_SPEECH_RATE_DECREASE);
      return true;
    }

    // cut voice command
    // command format: * cut *
    if (containsWord(command, R.string.voice_commands_cut)) {
      node = getEditTextFocus();
      if (node != null) {
        sendInterpretation(VOICE_COMMAND_CUT, node, eventId);
      }

      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_CUT);
      return true;
    }

    // help voice command
    // command format: * help *, * what * && * say *
    if (containsAll(command, R.string.voice_commands_what, R.string.voice_commands_say)
        || containsWord(command, R.string.title_pref_help)) {
      sendInterpretation(VOICE_COMMAND_SHOW_COMMAND_LIST, eventId);
      handleVoiceCommandRecognized(VOICE_COMMAND_TYPE_HELP);
      return true;
    }

    if (quietWhenNotRecognized) {
      return false;
    }
    if (echoNotRecognizedTextEnabled) {
      speakDelayed(
          service.getString(R.string.voice_commands_echo_feedback_not_recognized, command));
    } else {
      speakDelayed(
          service.getString(
              R.string.voice_commands_partial_result, service.getString(R.string.title_pref_help)));
    }
    if (!isPartialResult) {
      // To expect further partial/final result from speech recognizer could match the supported
      // commands, we don't log the unrecognized metrics for partial result. On the other hand, for
      // final result, we should return true even the command match failed so that the entire
      // session will be terminated.
      analytics.onVoiceCommandEvent(VOICE_COMMAND_UNRECOGNIZED);
      return true;
    }

    return false;
  }

  private List<String> getCommandList(int[] formattedCommandArray, int[] parameterArrays) {
    List<String> commandList = new ArrayList<>();
    for (int i = 0; i < formattedCommandArray.length; i++) {
      for (int j = 0; j < parameterArrays.length; j++) {
        commandList.add(
            service.getString(formattedCommandArray[i], service.getString(parameterArrays[j])));
      }
    }

    return commandList;
  }

  /**
   * Runs {@code command}, in lower case, when it is one of these voice commands, and returns whether
   * it is. Says nothing when it isn't.
   */
  public boolean handleIfRecognized(String command) {
    recognized = false;
    quietWhenNotRecognized = true;
    try {
      handleSpeechCommand(command, /* isPartialResult= */ false);
    } finally {
      quietWhenNotRecognized = false;
    }
    return recognized;
  }

  /**
   * Runs {@code command}, in lower case, when it is one of the text editing voice commands that came
   * with TalkBack: typing, select all, selection mode, copy, cut, paste and delete. Returns whether
   * it is one. Says nothing when it isn't. Used by voice editing, which runs only editing commands.
   */
  public boolean handleEditingIfRecognized(String command) {
    if (TextUtils.isEmpty(command) || !isEditingCommand(command)) {
      return false;
    }
    return handleIfRecognized(command);
  }

  /**
   * Whether {@code command} is one of the text editing voice commands, said as the whole command,
   * so that no other voice command before them in {@link #handleSpeechCommand} takes it.
   */
  private boolean isEditingCommand(String command) {
    return equals(command, android.R.string.selectAll)
        || equals(command, selectCommandResArray) >= 0
        || equals(command, finishSelectCommandResArray) >= 0
        || (startsWith(command, typeCommandResArray) >= 0
            && startsWith(command, findCommandResArray) < 0)
        || equals(command, R.string.voice_commands_copy)
        || equals(command, R.string.voice_commands_cut)
        || equals(command, R.string.voice_commands_paste)
        || equals(command, R.string.voice_commands_delete);
  }

  /** Says that {@code command} isn't a voice command, as when no command matches it. */
  public void sayNotRecognized(String command) {
    sayNotRecognized(command, /* after= */ null);
  }

  /**
   * Says that {@code command} isn't a voice command, then {@code after}, when it isn't null, in the
   * same utterance.
   */
  public void sayNotRecognized(String command, @Nullable String after) {
    String text =
        echoNotRecognizedTextEnabled
            ? service.getString(R.string.voice_commands_echo_feedback_not_recognized, command)
            : service.getString(
                R.string.voice_commands_partial_result,
                service.getString(R.string.title_pref_help));
    speakDelayed(after == null ? text : text + " " + after);
    analytics.onVoiceCommandEvent(VOICE_COMMAND_UNRECOGNIZED);
  }

  private void handleVoiceCommandRecognized(@VoiceCommandTypeId int type) {
    recognized = true;
    analytics.onVoiceCommandEvent(VOICE_COMMAND_RECOGNIZED);
    analytics.onVoiceCommandType(type);
  }

  private boolean containsAll(String command, int stringResId1, int stringResId2) {
    return containsWord(command, stringResId1) && containsWord(command, stringResId2);
  }

  private int contains(String command, int[] stringResIdArray) {
    if (command == null || stringResIdArray == null) {
      return -1;
    }
    for (int i = 0; i < stringResIdArray.length; i++) {
      if (containsWord(command, stringResIdArray[i])) {
        return i;
      }
    }
    return -1;
  }

  private boolean containsWord(String command, int stringResId) {
    String[] commandSplit = command.split("\\s|\\p{Punct}");
    if (equals((command), stringResId)) {
      return true;
    }
    // A command word of several words, as many are in other languages, is found as a phrase.
    String phrase = service.getString(stringResId).toLowerCase().trim();
    if (phrase.indexOf(' ') > 0 && (" " + command + " ").contains(" " + phrase + " ")) {
      return true;
    }
    for (int i = 0; i < commandSplit.length; i++) {
      if (equals(commandSplit[i], stringResId)) {
        return true;
      }
    }
    return false;
  }

  private @Nullable String equals(String command, List<String> stringList) {
    for (int i = 0; i < stringList.size(); i++) {
      if (command.equals(stringList.get(i).toLowerCase())) {
        return command;
      }
    }
    return null;
  }

  private boolean equals(String command, int stringResId) {
    return command.equals(service.getString(stringResId).toLowerCase());
  }

  private boolean startsWith(String command, int stringResId) {
    return command.startsWith(service.getString(stringResId).toLowerCase());
  }

  private int startsWith(String command, int[] stringResIdArray) {
    if (command == null || stringResIdArray == null) {
      return -1;
    }
    for (int i = 0; i < stringResIdArray.length; i++) {
      if (command.startsWith(service.getString(stringResIdArray[i]).toLowerCase())) {
        return stringResIdArray[i];
      }
    }
    return -1;
  }

  private int equals(String command, int[] stringResIdArray) {
    if (command == null || stringResIdArray == null) {
      return -1;
    }
    for (int i = 0; i < stringResIdArray.length; i++) {
      if (command.equals(service.getString(stringResIdArray[i]).toLowerCase())) {
        return stringResIdArray[i];
      }
    }
    return -1;
  }

  /* Returns the tail of command-string after the stringResId prefix. */
  private CharSequence remainder(String command, int stringResId) {
    CharSequence prefix = service.getString(stringResId).toLowerCase();
    return command.substring(prefix.length());
  }

  /**
   * The focused text field, or else the text field with input focus or the first one on screen;
   * says "Not editable" and returns null when there is none.
   */
  private @Nullable AccessibilityNodeInfoCompat getEditTextFocus() {
    // TODO: Apply the input focus node if the accessibility focus is on IME window.
    @Nullable AccessibilityNodeInfoCompat node =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true);
    if (Role.getRole(node) == Role.ROLE_EDIT_TEXT) {
      return node;
    }
    node =
        EditCommandField.find(
            accessibilityFocusMonitor.getInputFocus(),
            () -> AccessibilityServiceCompatUtils.getRootInActiveWindow(service));
    if (node != null) {
      return node;
    } else {
      speakDelayed(service.getString(R.string.not_editable));
      return null;
    }
  }

  /** Delay to announce message to inform user. */
  private void speakDelayed(String text) {
    SpeakOptions speakOptions =
        SpeakOptions.create()
            .setFlags(
                FeedbackItem.FLAG_NO_HISTORY
                    | FeedbackItem.FLAG_FORCE_FEEDBACK_ALL);
    pipeline.returnFeedback(
        EVENT_ID_UNTRACKED,
        Feedback.speech(text, speakOptions).setDelayMs(RECOGNITION_SPEECH_DELAY_MS));
  }

  private boolean sendInterpretation(Interpretation.VoiceCommand.Action action, EventId eventId) {
    return sendInterpretation(action, /* node= */ null, /* text= */ null, eventId);
  }

  private boolean sendInterpretation(
      Interpretation.VoiceCommand.Action action,
      AccessibilityNodeInfoCompat node,
      EventId eventId) {
    return sendInterpretation(action, node, /* text= */ null, eventId);
  }

  private boolean sendInterpretation(
      Interpretation.VoiceCommand.Action action, CharSequence text, EventId eventId) {
    return sendInterpretation(action, /* node= */ null, text, eventId);
  }

  private boolean sendInterpretation(
      Interpretation.VoiceCommand.Action action,
      AccessibilityNodeInfoCompat node,
      CharSequence text,
      EventId eventId) {
    return interpretationReceiver.input(
        eventId,
        /* event= */ null,
        Interpretation.VoiceCommand.create(action, node, /* granularity= */ null, text));
  }

  private boolean sendInterpretation(
      Interpretation.VoiceCommand.Action action, CursorGranularity granularity, EventId eventId) {
    return interpretationReceiver.input(
        eventId,
        /* event= */ null,
        Interpretation.VoiceCommand.create(
            action, /* targetNode= */ null, granularity, /* text= */ null));
  }
}
