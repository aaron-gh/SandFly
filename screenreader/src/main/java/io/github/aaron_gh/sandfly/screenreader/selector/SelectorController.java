/*
 * Copyright (C) 2017 Google Inc.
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

package io.github.aaron_gh.sandfly.screenreader.selector;

import static android.accessibilityservice.AccessibilityServiceInfo.FLAG_SERVICE_HANDLES_DOUBLE_TAP;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.AdjustValue.Action.DECREASE_VALUE;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.AdjustValue.Action.INCREASE_VALUE;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.AdjustVolume.Action.DECREASE_VOLUME;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.AdjustVolume.Action.INCREASE_VOLUME;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.AdjustVolume.StreamType.STREAM_TYPE_ACCESSIBILITY;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.DimScreen.Action.BRIGHTEN;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.DimScreen.Action.DIM;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.CURSOR_TO_BEGINNING;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.CURSOR_TO_END;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.CLICK_CURRENT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.NEXT_PAGE;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.PREVIOUS_PAGE;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Language.Action.NEXT_LANGUAGE;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Language.Action.PREVIOUS_LANGUAGE;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.ServiceFlag.Action.DISABLE_FLAG;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.ServiceFlag.Action.ENABLE_FLAG;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.TouchLatency.LatencyAction.TOUCH_FOCUS_LATENCY_ACTION;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.TouchLatency.LatencyAction.TYPING_FOCUS_LATENCY_ACTION;
import static io.github.aaron_gh.sandfly.screenreader.actor.SandFlyUIActor.Type.SELECTOR_ITEM_ACTION_OVERLAY;
import static io.github.aaron_gh.sandfly.screenreader.actor.SandFlyUIActor.Type.SELECTOR_MENU_ITEM_OVERLAY_MULTI_FINGER;
import static io.github.aaron_gh.sandfly.screenreader.actor.SandFlyUIActor.Type.SELECTOR_MENU_ITEM_OVERLAY_SINGLE_FINGER;
import static io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo.RESTORED_LAST_FOCUS;
import static io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo.SCREEN_STATE_CHANGE;
import static io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo.TOUCH_EXPLORATION;
import static io.github.aaron_gh.sandfly.screenreader.menurules.NodeMenuRuleCreator.MenuRules.RULE_CUSTOM_ACTION;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.AnnounceType.DESCRIPTION_AND_HINT;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.ACTIONS;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.ADJUSTABLE_WIDGET;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.CHANGE_TOUCH_FOCUS_LATENCY;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.CHANGE_TYPING_FOCUS_LATENCY;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.FORMATTING;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.GRANULARITY_CHARACTERS;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.GRANULARITY_CONTAINERS;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.GRANULARITY_SEARCH;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.GRANULARITY_TYPO;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.GRANULARITY_WINDOWS;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.TABLET_HELD_UP_FACES_AWAY;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;
import static io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker.INPUT_MODE_TOUCH;
import static io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_BACKWARD;
import static io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_FORWARD;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.content.res.Resources;
import android.media.AudioManager;
import android.os.Handler;
import android.os.LocaleList;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Menu;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import androidx.annotation.IdRes;
import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.ActorState;
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSounds;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Feedback.Speech;
import io.github.aaron_gh.sandfly.screenreader.Feedback.SpeechRate.Action;
import io.github.aaron_gh.sandfly.screenreader.Feedback.SandFlyUI;
import io.github.aaron_gh.sandfly.screenreader.Feedback.SandFlyUI.Item;
import io.github.aaron_gh.sandfly.screenreader.Interpretation;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.placemarkers.PlaceMarkerCommands;
import io.github.aaron_gh.sandfly.screenreader.placemarkers.PlaceMarkerNavigator;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.clipboard.ClipboardHistoryOverlay;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureLayout;
import io.github.aaron_gh.sandfly.screenreader.keyboard.SandFlyKeyboardHost;
import io.github.aaron_gh.sandfly.screenreader.preference.ItemOrder;
import io.github.aaron_gh.sandfly.screenreader.UserInterface.UserInputEventListener;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics;
import io.github.aaron_gh.sandfly.screenreader.audio.AudioDeviceRouter;
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor;
import io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenu;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem.ContextMenuItemId;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorAccessibilityHints;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.feedbackpolicy.AppSpeechFilter;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.LiftToActivateMode;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.NavigationAction;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureHints;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureProfiles;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping;
import io.github.aaron_gh.sandfly.screenreader.keyboardecho.KeyboardEchoSettings;
import io.github.aaron_gh.sandfly.screenreader.menurules.NodeMenuRuleCreator;
import io.github.aaron_gh.sandfly.screenreader.menurules.TextEntityMenu;
import io.github.aaron_gh.sandfly.screenreader.monitor.VolumeMonitor;
import io.github.aaron_gh.sandfly.screenreader.monitor.VolumeMonitor.VolumeChangedListener;
import io.github.aaron_gh.sandfly.screenreader.monitor.VolumeNames;
import io.github.aaron_gh.sandfly.screenreader.preference.base.FocusDelayPrefFragment;
import io.github.aaron_gh.sandfly.screenreader.preference.base.TypingFocusDelayPrefFragment;
import io.github.aaron_gh.sandfly.screenreader.recognition.LiveRecognition;
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptItemAction;
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptReadingControl;
import io.github.aaron_gh.sandfly.screenreader.scripting.Scripts;
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.DescriptionAndHint;
import io.github.aaron_gh.sandfly.screenreader.speech.SpeechRateBoostNames;
import io.github.aaron_gh.sandfly.screenreader.speech.VoiceProfileNames;
import io.github.aaron_gh.sandfly.screenreader.translation.TranslationSettings;
import io.github.aaron_gh.sandfly.screenreader.utils.VerbosityPreferences;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.ClipboardHistory;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.KeyboardUtils;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.ValueSteps;
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils;
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity;
import io.github.aaron_gh.sandfly.utils.input.TextEventFilter.TypingInput;
import io.github.aaron_gh.sandfly.utils.monitor.CollectionState;
import io.github.aaron_gh.sandfly.utils.monitor.ScreenMonitor;
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech;
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem;
import io.github.aaron_gh.sandfly.utils.output.SessionEqualizer;
import io.github.aaron_gh.sandfly.utils.output.SpeechController;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;
import io.github.aaron_gh.sandfly.utils.output.SpeechEqualizer;
import io.github.aaron_gh.sandfly.utils.output.SpeechRateBoost;
import io.github.aaron_gh.sandfly.utils.output.SpeechOutput;
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.common.base.Ascii;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Class to handle changes to selector and calls from {@link GestureController}. */
public class SelectorController implements UserInputEventListener {

  /** The type of granularity. */
  @IntDef({GRANULARITY_FOR_ALL_NODE, GRANULARITY_FOR_NATIVE_NODE})
  @Retention(RetentionPolicy.SOURCE)
  public @interface GranularityType {}

  private static final String TAG = "SelectorController";
  private static final int GRANULARITY_FOR_ALL_NODE = 0;
  @VisibleForTesting static final int GRANULARITY_FOR_NATIVE_NODE = 1;

  /** The current action id selected for the actions setting. */
  private ContextMenuItemId currentActionId;

  private boolean hasRequestServiceHandlesDoubleTap = false;
  // To reduce the frequency of currentSetting update, we don't update the setting while the touch
  // interaction's ongoing. This flag records the touch interaction start/end, respectively. So that
  // the currentSetting will only happen when touch event's ended.
  private boolean touchActive = false;
  // Accompanying the 'touchActive' flag, this variable avoids the reassign of the same node.
  private AccessibilityNodeInfo lastFocusedNode = null;
  // Matching the reading control to an item asks the app about it. Right after a touch ends, as
  // when a key is typed, the app is busy, and asking would hold up what the touch says. So the
  // match waits until touches have paused, or until something uses the reading control.
  private static final long SWITCH_AFTER_TOUCH_MS = 200;
  private final Runnable switchAfterTouch = this::applyPendingSwitch;
  // Finds the addresses and numbers in the focused item's text for their reading control.
  private final TextEntityMenu textEntityMenu;
  // The address or number that the reading control last said, which double-tap opens, calls or
  // copies until focus moves.
  private TextEntityMenu.@Nullable Entity chosenTextEntity;
  // The Clipboard history reading control, in edit boxes.
  private final ClipboardHistorySetting clipboardHistorySetting;

  /** Audial feedback announce types. */
  public enum AnnounceType {
    SILENCE,
    DESCRIPTION,
    DESCRIPTION_AND_HINT,
  }

  /** Selector settings. */
  public enum Setting {
    SPEECH_RATE(
        R.string.pref_selector_speech_rate_key,
        R.string.selector_speech_rate,
        R.bool.pref_selector_speech_rate_default),
    SPEECH_RATE_BOOST(
        R.string.pref_selector_speech_rate_boost_key,
        R.string.selector_speech_rate_boost,
        R.bool.pref_selector_speech_rate_boost_default),
    LANGUAGE(
        R.string.pref_selector_language_key,
        R.string.selector_language,
        R.bool.pref_selector_language_default),
    VERBOSITY(
        R.string.pref_selector_verbosity_key,
        R.string.selector_verbosity,
        R.bool.pref_selector_verbosity_default),
    PUNCTUATION(
        R.string.pref_selector_punctuation_key,
        R.string.selector_punctuation,
        R.bool.pref_selector_punctuation_default),
    EMOJI(
        R.string.pref_selector_emoji_key,
        R.string.selector_emoji,
        R.bool.pref_selector_emoji_default),
    KEYBOARD_ECHO_ON_SCREEN(
        R.string.pref_selector_keyboard_echo_on_screen_key,
        R.string.selector_keyboard_echo_on_screen,
        R.bool.pref_selector_keyboard_echo_default),
    KEYBOARD_ECHO_PHYSICAL(
        R.string.pref_selector_keyboard_echo_physical_key,
        R.string.selector_keyboard_echo_physical,
        R.bool.pref_selector_keyboard_echo_default),
    KEYBOARD_ECHO_BRAILLE_KEYBOARD(
        R.string.pref_selector_keyboard_echo_braille_keyboard_key,
        R.string.selector_keyboard_echo_braille_keyboard,
        R.bool.pref_selector_keyboard_echo_default),
    KEYBOARD_ECHO_BRAILLE_DISPLAY(
        R.string.pref_selector_keyboard_echo_braille_display_key,
        R.string.selector_keyboard_echo_braille_display,
        R.bool.pref_selector_keyboard_echo_default),
    KEYBOARD_ECHO_HANDWRITING_KEYBOARD(
        R.string.pref_selector_keyboard_echo_handwriting_keyboard_key,
        R.string.selector_keyboard_echo_handwriting_keyboard,
        R.bool.pref_selector_keyboard_echo_default),
    GRANULARITY(
        R.string.pref_selector_granularity_key,
        R.string.selector_granularity,
        R.bool.pref_selector_granularity_default),
    HIDE_SCREEN(
        R.string.pref_selector_hide_screen_key,
        R.string.selector_hide_screen,
        R.bool.pref_selector_hide_screen_default),
    AUDIO_FOCUS(
        R.string.pref_selector_audio_focus_key,
        R.string.selector_audio_focus,
        R.bool.pref_selector_audio_focus_default),
    SCROLLING_SEQUENTIAL(
        R.string.pref_selector_scroll_seq_key,
        R.string.selector_scroll_seq,
        R.bool.pref_selector_scroll_seq_default),
    CHANGE_ACCESSIBILITY_VOLUME(
        R.string.pref_selector_change_a11y_volume_key,
        R.string.selector_a11y_volume_change,
        R.bool.pref_selector_a11y_volume_default),
    MEDIA_VOLUME(
        R.string.pref_selector_media_volume_key,
        R.string.selector_media_volume,
        R.bool.pref_selector_stream_volume_default),
    CALL_VOLUME(
        R.string.pref_selector_call_volume_key,
        R.string.selector_call_volume,
        R.bool.pref_selector_stream_volume_default),
    RING_VOLUME(
        R.string.pref_selector_ring_volume_key,
        R.string.selector_ring_volume,
        R.bool.pref_selector_stream_volume_default),
    NOTIFICATION_VOLUME(
        R.string.pref_selector_notification_volume_key,
        R.string.selector_notification_volume,
        R.bool.pref_selector_stream_volume_default),
    ALARM_VOLUME(
        R.string.pref_selector_alarm_volume_key,
        R.string.selector_alarm_volume,
        R.bool.pref_selector_stream_volume_default),
    SOUND_MODE(
        R.string.pref_selector_sound_mode_key,
        R.string.selector_sound_mode,
        R.bool.pref_selector_sound_mode_default),
    AUTO_TRANSLATION(
        R.string.pref_selector_auto_translation_key,
        R.string.selector_auto_translation,
        R.bool.pref_selector_auto_translation_default),
    SPEAK_USER_FOCUS(
        R.string.pref_selector_speak_user_focus_key,
        R.string.selector_speak_user_focus,
        R.bool.pref_selector_speak_user_focus_default),
    CHANGE_BRIGHTNESS(
        R.string.pref_selector_change_brightness_key,
        R.string.selector_brightness_change,
        R.bool.pref_selector_brightness_default),
    CHANGE_TOUCH_FOCUS_LATENCY(
        R.string.pref_selector_change_touch_focus_latency_key,
        R.string.selector_touch_focus_latency_change,
        R.bool.pref_selector_touch_focus_latency_default),
    CHANGE_TYPING_FOCUS_LATENCY(
        R.string.pref_selector_change_typing_focus_latency_key,
        R.string.selector_typing_focus_latency_change,
        R.bool.pref_selector_typing_focus_latency_default),
    CHANGE_LIFT_TO_ACTIVATE(
        R.string.pref_selector_change_lift_to_activate_key,
        R.string.selector_lift_to_activate_change,
        R.bool.pref_selector_lift_to_activate_default),
    WRAP_AROUND(
        R.string.pref_selector_wrap_around_key,
        R.string.selector_wrap_around,
        R.bool.pref_selector_wrap_around_default),
    TABLET_HELD_UP_FACES_AWAY(
        R.string.pref_selector_tablet_held_up_faces_away_key,
        R.string.selector_tablet_held_up_faces_away,
        R.bool.pref_selector_tablet_held_up_faces_away_default),
    LIVE_RECOGNITION(
        R.string.pref_selector_live_recognition_key,
        R.string.selector_live_recognition,
        R.bool.pref_selector_live_recognition_default),
    AI_ACTIONS(
        R.string.pref_selector_ai_actions_key,
        R.string.selector_ai_actions,
        R.bool.pref_selector_ai_actions_default),
    TEXT_ENTITIES(
        R.string.pref_selector_text_entities_key,
        R.string.selector_text_entities,
        R.bool.pref_selector_text_entities_default),
    CLIPBOARD_HISTORY(
        R.string.pref_selector_clipboard_history_key,
        R.string.selector_clipboard_history,
        R.bool.pref_selector_clipboard_history_default),
    WORD_SUGGESTIONS(
        R.string.pref_selector_word_suggestions_key,
        R.string.selector_word_suggestions,
        R.bool.pref_selector_word_suggestions_default),
    ACTIONS(
        R.string.pref_selector_actions_key,
        R.string.selector_actions,
        R.bool.pref_selector_actions_default),
    GRANULARITY_HEADINGS(
        R.string.pref_selector_granularity_headings_key,
        R.string.selector_granularity_headings,
        R.bool.pref_selector_granularity_headings_default),
    GRANULARITY_WORDS(
        R.string.pref_selector_granularity_words_key,
        R.string.selector_granularity_words,
        R.bool.pref_selector_granularity_words_default),
    GRANULARITY_PARAGRAPHS(
        R.string.pref_selector_granularity_paragraphs_key,
        R.string.selector_granularity_paragraphs,
        R.bool.pref_selector_granularity_paragraphs_default),
    GRANULARITY_CHARACTERS(
        R.string.pref_selector_granularity_characters_key,
        R.string.selector_granularity_characters,
        R.bool.pref_selector_granularity_characters_default),
    GRANULARITY_LINES(
        R.string.pref_selector_granularity_lines_key,
        R.string.selector_granularity_lines,
        R.bool.pref_selector_granularity_lines_default),
    GRANULARITY_SENTENCES(
        R.string.pref_selector_granularity_sentences_key,
        R.string.selector_granularity_sentences,
        R.bool.pref_selector_granularity_sentences_default),
    GRANULARITY_LINKS(
        R.string.pref_selector_granularity_links_key,
        R.string.selector_granularity_links,
        R.bool.pref_selector_granularity_links_default),
    GRANULARITY_CONTROLS(
        R.string.pref_selector_granularity_controls_key,
        R.string.selector_granularity_controls,
        R.bool.pref_selector_granularity_controls_default),
    GRANULARITY_ROW_COLUMN(
        R.string.pref_selector_granularity_row_column_key,
        R.string.selector_granularity_row_column,
        R.bool.pref_selector_granularity_row_column_default),
    GRANULARITY_ROW(
        R.string.pref_selector_granularity_row_key,
        R.string.selector_granularity_row,
        R.bool.pref_selector_granularity_row_default),
    GRANULARITY_COLUMN(
        R.string.pref_selector_granularity_column_key,
        R.string.selector_granularity_column,
        R.bool.pref_selector_granularity_column_default),
    GRANULARITY_WEB_LANDMARKS(
        R.string.pref_selector_granularity_landmarks_key,
        R.string.selector_granularity_landmarks,
        R.bool.pref_selector_granularity_landmarks_default),
    GRANULARITY_WEB_BUTTONS(
        R.string.pref_selector_granularity_buttons_key,
        R.string.selector_granularity_buttons,
        R.bool.pref_selector_granularity_buttons_default),
    GRANULARITY_WEB_CHECKBOXES(
        R.string.pref_selector_granularity_checkboxes_key,
        R.string.selector_granularity_checkboxes,
        R.bool.pref_selector_granularity_checkboxes_default),
    GRANULARITY_WEB_EDITFIELDS(
        R.string.pref_selector_granularity_editfields_key,
        R.string.selector_granularity_editfields,
        R.bool.pref_selector_granularity_editfields_default),
    GRANULARITY_WEB_FOCUSABLES(
        R.string.pref_selector_granularity_focusables_key,
        R.string.selector_granularity_focusables,
        R.bool.pref_selector_granularity_focusables_default),
    GRANULARITY_WEB_H1(
        R.string.pref_selector_granularity_h1_key,
        R.string.selector_granularity_h1,
        R.bool.pref_selector_granularity_h1_default),
    GRANULARITY_WEB_H2(
        R.string.pref_selector_granularity_h2_key,
        R.string.selector_granularity_h2,
        R.bool.pref_selector_granularity_h2_default),
    GRANULARITY_WEB_H3(
        R.string.pref_selector_granularity_h3_key,
        R.string.selector_granularity_h3,
        R.bool.pref_selector_granularity_h3_default),
    GRANULARITY_WEB_H4(
        R.string.pref_selector_granularity_h4_key,
        R.string.selector_granularity_h4,
        R.bool.pref_selector_granularity_h4_default),
    GRANULARITY_WEB_H5(
        R.string.pref_selector_granularity_h5_key,
        R.string.selector_granularity_h5,
        R.bool.pref_selector_granularity_h5_default),
    GRANULARITY_WEB_H6(
        R.string.pref_selector_granularity_h6_key,
        R.string.selector_granularity_h6,
        R.bool.pref_selector_granularity_h6_default),
    GRANULARITY_WEB_GRAPHICS(
        R.string.pref_selector_granularity_graphics_key,
        R.string.selector_granularity_graphics,
        R.bool.pref_selector_granularity_graphics_default),
    GRANULARITY_WEB_LISTS(
        R.string.pref_selector_granularity_lists_key,
        R.string.selector_granularity_lists,
        R.bool.pref_selector_granularity_lists_default),
    GRANULARITY_WEB_LISTITEMS(
        R.string.pref_selector_granularity_listitems_key,
        R.string.selector_granularity_listitems,
        R.bool.pref_selector_granularity_listitems_default),
    GRANULARITY_WEB_TABLES(
        R.string.pref_selector_granularity_tables_key,
        R.string.selector_granularity_tables,
        R.bool.pref_selector_granularity_tables_default),
    GRANULARITY_WEB_COMBOBOXES(
        R.string.pref_selector_granularity_comboboxes_key,
        R.string.selector_granularity_comboboxes,
        R.bool.pref_selector_granularity_comboboxes_default),
    GRANULARITY_WEB_VISITED_LINKS(
        R.string.pref_selector_granularity_visited_links_key,
        R.string.selector_granularity_visited_links,
        R.bool.pref_selector_granularity_visited_links_default),
    GRANULARITY_WEB_UNVISITED_LINKS(
        R.string.pref_selector_granularity_unvisited_links_key,
        R.string.selector_granularity_unvisited_links,
        R.bool.pref_selector_granularity_unvisited_links_default),
    GRANULARITY_WEB_RADIOS(
        R.string.pref_selector_granularity_radios_key,
        R.string.selector_granularity_radios,
        R.bool.pref_selector_granularity_radios_default),
    GRANULARITY_WINDOWS(
        R.string.pref_selector_granularity_windows_key,
        R.string.selector_granularity_windows,
        R.bool.pref_selector_granularity_windows_default),
    GRANULARITY_CONTAINERS(
        R.string.pref_selector_granularity_containers_key,
        R.string.selector_granularity_containers,
        R.bool.pref_selector_granularity_containers_default),
    GRANULARITY_SEARCH(
        R.string.pref_selector_granularity_search_key,
        R.string.selector_granularity_search,
        R.bool.pref_selector_granularity_search_default),
    GRANULARITY_DEFAULT(
        R.string.pref_selector_granularity_key,
        R.string.granularity_default,
        R.bool.pref_show_navigation_menu_granularity_default),
    ADJUSTABLE_WIDGET(
        R.string.pref_selector_special_widget_key,
        R.string.selector_special_widget,
        R.bool.pref_selector_special_widget_default),
    GRANULARITY_TYPO(
        R.string.pref_selector_granularity_typo_key,
        R.string.selector_granularity_typo,
        R.bool.pref_selector_granularity_typo_default),
    CONTROL_TELLING_TIME(
        R.string.pref_selector_control_telling_time,
        R.string.selector_control_telling_time,
        R.bool.pref_selector_control_telling_time_default),
    FORMATTING(
        R.string.pref_selector_text_formatting_inline_key,
        R.string.title_switch_text_formatting,
        R.bool.pref_selector_text_formatting_inline_default),
    SWITCH_TTS_ENGINE(
        R.string.pref_selector_switch_tts_engine_key,
        R.string.selector_switch_tts_engine,
        R.bool.pref_selector_switch_tts_engine_default),
    VERTICAL_NAVIGATION(
        R.string.pref_selector_vertical_navigation_key,
        R.string.selector_vertical_navigation,
        R.bool.pref_selector_vertical_navigation_default),
    PLACE_MARKERS(
        R.string.pref_selector_place_markers_key,
        R.string.selector_place_markers,
        R.bool.pref_selector_place_markers_default),
    SPEECH_STREAM(
        R.string.pref_selector_speech_stream_key,
        R.string.selector_speech_stream,
        R.bool.pref_selector_speech_stream_default),
    SWITCH_VOICE_PROFILE(
        R.string.pref_selector_voice_profile_key,
        R.string.selector_voice_profile,
        R.bool.pref_selector_voice_profile_default),
    EQUALIZER(
        R.string.pref_selector_equalizer_key,
        R.string.selector_equalizer,
        R.bool.pref_selector_equalizer_default),
    EQUALIZER_64(
        R.string.pref_selector_equalizer_64_key,
        R.string.selector_equalizer_64,
        R.bool.pref_selector_equalizer_default),
    EQUALIZER_125(
        R.string.pref_selector_equalizer_125_key,
        R.string.selector_equalizer_125,
        R.bool.pref_selector_equalizer_default),
    EQUALIZER_250(
        R.string.pref_selector_equalizer_250_key,
        R.string.selector_equalizer_250,
        R.bool.pref_selector_equalizer_default),
    EQUALIZER_500(
        R.string.pref_selector_equalizer_500_key,
        R.string.selector_equalizer_500,
        R.bool.pref_selector_equalizer_default),
    EQUALIZER_1K(
        R.string.pref_selector_equalizer_1k_key,
        R.string.selector_equalizer_1k,
        R.bool.pref_selector_equalizer_default),
    EQUALIZER_2K(
        R.string.pref_selector_equalizer_2k_key,
        R.string.selector_equalizer_2k,
        R.bool.pref_selector_equalizer_default),
    EQUALIZER_3K(
        R.string.pref_selector_equalizer_3k_key,
        R.string.selector_equalizer_3k,
        R.bool.pref_selector_equalizer_default),
    EQUALIZER_4K(
        R.string.pref_selector_equalizer_4k_key,
        R.string.selector_equalizer_4k,
        R.bool.pref_selector_equalizer_default),
    EQUALIZER_6K(
        R.string.pref_selector_equalizer_6k_key,
        R.string.selector_equalizer_6k,
        R.bool.pref_selector_equalizer_default),
    EQUALIZER_8K(
        R.string.pref_selector_equalizer_8k_key,
        R.string.selector_equalizer_8k,
        R.bool.pref_selector_equalizer_default),
    EQUALIZER_16K(
        R.string.pref_selector_equalizer_16k_key,
        R.string.selector_equalizer_16k,
        R.bool.pref_selector_equalizer_default),
    GESTURE_PROFILE(
        R.string.pref_selector_gesture_profile_key,
        R.string.selector_gesture_profile,
        R.bool.pref_selector_gesture_profile_default),
    AUDIO_OUTPUT(
        R.string.pref_selector_audio_output_key,
        R.string.selector_audio_output,
        R.bool.pref_selector_audio_output_default),
    AI_SERVICE(
        R.string.pref_selector_ai_service_key,
        R.string.selector_ai_service,
        R.bool.pref_selector_ai_service_default),
    TYPING_METHOD(
        R.string.pref_selector_typing_method_key,
        R.string.selector_typing_method,
        R.bool.pref_selector_typing_method_default);

    /** The preference key of the filter in the selector settings page. */
    public final int prefKeyResId;

    /**
     * When the user select the setting, the value will be saved in the current setting preference.
     */
    final int prefValueResId;

    /** The setting is on or off in default. */
    final int defaultValueResId;

    /** Constructor of a new Setting with the specific preference key and value. */
    Setting(int prefKeyResId, int prefValueResId, int defaultValueResId) {
      this.prefKeyResId = prefKeyResId;
      this.prefValueResId = prefValueResId;
      this.defaultValueResId = defaultValueResId;
    }

    /** Returns a Setting associated with the given preference value. */
    public static @Nullable Setting getSettingFromPrefValue(Context context, String prefValue) {
      // The values are read from resources, and Formatting's is translated, so the last match is
      // kept with the locales it was found in.
      LocaleList locales = context.getResources().getConfiguration().getLocales();
      PrefValueMatch last = lastPrefValueMatch;
      if (last != null && TextUtils.equals(last.prefValue, prefValue) && last.locales.equals(locales)) {
        return last.setting;
      }
      Setting found = null;
      for (Setting setting : values()) {
        if (TextUtils.equals(context.getString(setting.prefValueResId), prefValue)) {
          found = setting;
          break;
        }
      }
      lastPrefValueMatch = new PrefValueMatch(prefValue, locales, found);
      return found;
    }

    /** Class wraps the {@link Setting} description and hint. */
    public static class DescriptionAndHint {
      public final String description;
      public final String hint;

      public DescriptionAndHint(String description, String hint) {
        this.description = description;
        this.hint = hint;
      }
    }
  }

  /** A preference value of a reading control, and the reading control it named. */
  private static final class PrefValueMatch {
    final @Nullable String prefValue;
    final LocaleList locales;
    final @Nullable Setting setting;

    PrefValueMatch(@Nullable String prefValue, LocaleList locales, @Nullable Setting setting) {
      this.prefValue = prefValue;
      this.locales = locales;
      this.setting = setting;
    }
  }

  // The last reading control looked up by its preference value.
  private static volatile @Nullable PrefValueMatch lastPrefValueMatch;

  /** Granularities are provided by the selector. */
  public enum Granularity {
    HEADINGS(Setting.GRANULARITY_HEADINGS, CursorGranularity.HEADING, GRANULARITY_FOR_ALL_NODE),
    WORDS(Setting.GRANULARITY_WORDS, CursorGranularity.WORD, GRANULARITY_FOR_ALL_NODE),
    PARAGRAPHS(
        Setting.GRANULARITY_PARAGRAPHS, CursorGranularity.PARAGRAPH, GRANULARITY_FOR_ALL_NODE),
    CHARACTERS(
        Setting.GRANULARITY_CHARACTERS, CursorGranularity.CHARACTER, GRANULARITY_FOR_ALL_NODE),
    LINES(Setting.GRANULARITY_LINES, CursorGranularity.LINE, GRANULARITY_FOR_ALL_NODE),
    SENTENCES(Setting.GRANULARITY_SENTENCES, CursorGranularity.SENTENCE, GRANULARITY_FOR_ALL_NODE),
    LINKS(Setting.GRANULARITY_LINKS, CursorGranularity.LINK, GRANULARITY_FOR_ALL_NODE),
    CONTROLS(Setting.GRANULARITY_CONTROLS, CursorGranularity.CONTROL, GRANULARITY_FOR_ALL_NODE),
    ROW_COLUMN(
        Setting.GRANULARITY_ROW_COLUMN, CursorGranularity.ROW_COLUMN, GRANULARITY_FOR_ALL_NODE),
    ROW(Setting.GRANULARITY_ROW, CursorGranularity.ROW, GRANULARITY_FOR_ALL_NODE),
    COLUMN(Setting.GRANULARITY_COLUMN, CursorGranularity.COLUMN, GRANULARITY_FOR_ALL_NODE),
    WINDOWS(GRANULARITY_WINDOWS, CursorGranularity.WINDOWS, GRANULARITY_FOR_ALL_NODE),
    CONTAINERS(
        Setting.GRANULARITY_CONTAINERS, CursorGranularity.CONTAINER, GRANULARITY_FOR_ALL_NODE),
    SEARCH(Setting.GRANULARITY_SEARCH, CursorGranularity.SEARCH, GRANULARITY_FOR_ALL_NODE),
    DEFAULT(Setting.GRANULARITY_DEFAULT, CursorGranularity.DEFAULT, GRANULARITY_FOR_ALL_NODE),

    // For WebView.
    WEB_LANDMARKS(
        Setting.GRANULARITY_WEB_LANDMARKS,
        CursorGranularity.WEB_LANDMARK,
        GRANULARITY_FOR_ALL_NODE),
    WEB_BUTTONS(
        Setting.GRANULARITY_WEB_BUTTONS, CursorGranularity.WEB_BUTTON, GRANULARITY_FOR_ALL_NODE),
    WEB_CHECKBOXES(
        Setting.GRANULARITY_WEB_CHECKBOXES,
        CursorGranularity.WEB_CHECKBOX,
        GRANULARITY_FOR_ALL_NODE),
    WEB_EDITFIELDS(
        Setting.GRANULARITY_WEB_EDITFIELDS,
        CursorGranularity.WEB_EDITFIELD,
        GRANULARITY_FOR_ALL_NODE),
    WEB_FOCUSABLES(
        Setting.GRANULARITY_WEB_FOCUSABLES,
        CursorGranularity.WEB_FOCUSABLE,
        GRANULARITY_FOR_ALL_NODE),
    WEB_H1(Setting.GRANULARITY_WEB_H1, CursorGranularity.WEB_H1, GRANULARITY_FOR_ALL_NODE),
    WEB_H2(Setting.GRANULARITY_WEB_H2, CursorGranularity.WEB_H2, GRANULARITY_FOR_ALL_NODE),
    WEB_H3(Setting.GRANULARITY_WEB_H3, CursorGranularity.WEB_H3, GRANULARITY_FOR_ALL_NODE),
    WEB_H4(Setting.GRANULARITY_WEB_H4, CursorGranularity.WEB_H4, GRANULARITY_FOR_ALL_NODE),
    WEB_H5(Setting.GRANULARITY_WEB_H5, CursorGranularity.WEB_H5, GRANULARITY_FOR_ALL_NODE),
    WEB_H6(Setting.GRANULARITY_WEB_H6, CursorGranularity.WEB_H6, GRANULARITY_FOR_ALL_NODE),
    WEB_GRAPHICS(
        Setting.GRANULARITY_WEB_GRAPHICS, CursorGranularity.WEB_GRAPHIC, GRANULARITY_FOR_ALL_NODE),
    WEB_LISTS(Setting.GRANULARITY_WEB_LISTS, CursorGranularity.WEB_LIST, GRANULARITY_FOR_ALL_NODE),
    WEB_LISTITEMS(
        Setting.GRANULARITY_WEB_LISTITEMS,
        CursorGranularity.WEB_LISTITEM,
        GRANULARITY_FOR_ALL_NODE),
    WEB_TABLES(
        Setting.GRANULARITY_WEB_TABLES, CursorGranularity.WEB_TABLE, GRANULARITY_FOR_ALL_NODE),
    WEB_COMBOBOXES(
        Setting.GRANULARITY_WEB_COMBOBOXES,
        CursorGranularity.WEB_COMBOBOX,
        GRANULARITY_FOR_ALL_NODE),
    WEB_VISITED_LINKS(
        Setting.GRANULARITY_WEB_VISITED_LINKS,
        CursorGranularity.WEB_VISITED_LINK,
        GRANULARITY_FOR_ALL_NODE),
    WEB_UNVISITED_LINKS(
        Setting.GRANULARITY_WEB_UNVISITED_LINKS,
        CursorGranularity.WEB_UNVISITED_LINK,
        GRANULARITY_FOR_ALL_NODE),
    WEB_RADIOS(
        Setting.GRANULARITY_WEB_RADIOS, CursorGranularity.WEB_RADIO, GRANULARITY_FOR_ALL_NODE);

    final Setting setting;
    final CursorGranularity cursorGranularity;
    @GranularityType final int granularityType;

    Granularity(
        Setting setting,
        CursorGranularity cursorGranularity,
        @GranularityType int granularityType) {
      this.setting = setting;
      this.cursorGranularity = cursorGranularity;
      this.granularityType = granularityType;
    }

    /**
     * Returns a list of Granularity associated with the given Setting.
     *
     * <p>Related Granularity can have more than one because different Granularity can connect to
     * the same Setting. For example, the Setting of Granularity.HEADINGS and
     * Granularity.WEB_HEADINGS are the same (Setting.GRANULARITY_HEADINGS).
     */
    public static List<Granularity> getFromSetting(Setting setting) {
      List<Granularity> granularities = new ArrayList<>();
      for (Granularity granularity : values()) {
        if (granularity.setting.prefKeyResId == setting.prefKeyResId) {
          granularities.add(granularity);
        }
      }
      return granularities;
    }

    /** Returns a Granularity, which is the supported granularity of the focused node. */
    public static @Nullable Granularity getSupportedGranularity(
        ActorState actorState, Setting setting) {
      List<Granularity> granularities = Granularity.getFromSetting(setting);
      if (granularities.size() == 1) {
        return granularities.get(0);
      }

      for (Granularity granularity : granularities) {
        if (isValid(granularity, actorState)) {
          return granularity;
        }
      }

      return null;
    }

    /** Returns a Setting, which is for setting the given CursorGranularity. */
    public static @Nullable Setting getSettingFromCursorGranularity(
        CursorGranularity cursorGranularity) {
      for (Granularity granularity : values()) {
        if (granularity.cursorGranularity == cursorGranularity) {
          return granularity.setting;
        }
      }
      return null;
    }

    static boolean isValid(Granularity granularity, ActorState actorState) {
      if (granularity.granularityType == GRANULARITY_FOR_ALL_NODE) {
        return true;
      }

      boolean isWebContent = actorState.getDirectionNavigation().hasNavigableWebContent();
      return granularity.granularityType == GRANULARITY_FOR_NATIVE_NODE && !isWebContent;
    }
  }

  private final Context context;
  private final AccessibilityFocusMonitor accessibilityFocusMonitor;
  private final Pipeline.FeedbackReturner pipeline;
  private final VerticalNavigator verticalNavigator;
  private final @Nullable PlaceMarkerNavigator placeMarkers;
  private final @Nullable PageScroller pageScroller;
  private final ActorState actorState;
  private final NodeMenuRuleCreator nodeMenuCreator;
  private final SandFlyAnalytics analytics;
  private final SharedPreferences prefs;
  private final GestureShortcutMapping gestureMapping;
  @NonNull private final Compositor.TextComposer compositor;

  /**
   * Keeps gestures to announce the usage hint for how to adjust selected setting (change quick menu
   * item action).
   */
  private @Nullable String cachedAdjustSelectedSettingGestureNames;

  // Flattening granularities into the quick menu for all devices from TalkBack 9.1.
  // This index of GRANULARITY_XXX is used in granularity voice command array.
  public static final ImmutableList<Setting> SELECTOR_SETTINGS =
      ImmutableList.of(
          Setting.GRANULARITY_TYPO,
          Setting.ACTIONS,
          Setting.TEXT_ENTITIES,
          Setting.CLIPBOARD_HISTORY,
          Setting.WORD_SUGGESTIONS,
          // Puts table navigation granularities on top of the selector.
          Setting.GRANULARITY_ROW_COLUMN,
          Setting.GRANULARITY_ROW,
          Setting.GRANULARITY_COLUMN,
          Setting.GRANULARITY_CHARACTERS,
          Setting.GRANULARITY_WORDS,
          Setting.GRANULARITY_LINES,
          Setting.GRANULARITY_SENTENCES,
          Setting.GRANULARITY_PARAGRAPHS,
          Setting.GRANULARITY_HEADINGS,
          Setting.GRANULARITY_CONTROLS,
          Setting.GRANULARITY_LINKS,
          Setting.GRANULARITY_WEB_LANDMARKS,
          Setting.GRANULARITY_WEB_BUTTONS,
          Setting.GRANULARITY_WEB_CHECKBOXES,
          Setting.GRANULARITY_WEB_EDITFIELDS,
          Setting.GRANULARITY_WEB_FOCUSABLES,
          Setting.GRANULARITY_WEB_H1,
          Setting.GRANULARITY_WEB_H2,
          Setting.GRANULARITY_WEB_H3,
          Setting.GRANULARITY_WEB_H4,
          Setting.GRANULARITY_WEB_H5,
          Setting.GRANULARITY_WEB_H6,
          Setting.GRANULARITY_WEB_GRAPHICS,
          Setting.GRANULARITY_WEB_LISTS,
          Setting.GRANULARITY_WEB_LISTITEMS,
          Setting.GRANULARITY_WEB_TABLES,
          Setting.GRANULARITY_WEB_COMBOBOXES,
          Setting.GRANULARITY_WEB_VISITED_LINKS,
          Setting.GRANULARITY_WEB_UNVISITED_LINKS,
          Setting.GRANULARITY_WEB_RADIOS,
          Setting.GRANULARITY_WINDOWS,
          Setting.GRANULARITY_CONTAINERS,
          Setting.GRANULARITY_SEARCH,
          Setting.GRANULARITY_DEFAULT,
          Setting.VERTICAL_NAVIGATION,
          Setting.PLACE_MARKERS,
          // TODO Supports special content.
          Setting.SPEECH_RATE,
          Setting.SPEECH_RATE_BOOST,
          Setting.PUNCTUATION,
          Setting.EMOJI,
          Setting.KEYBOARD_ECHO_ON_SCREEN,
          Setting.KEYBOARD_ECHO_PHYSICAL,
          Setting.KEYBOARD_ECHO_BRAILLE_KEYBOARD,
          Setting.KEYBOARD_ECHO_BRAILLE_DISPLAY,
          Setting.KEYBOARD_ECHO_HANDWRITING_KEYBOARD,
          Setting.FORMATTING,
          Setting.LANGUAGE,
          // TODO Supports sound feedback and vibration feedback.
          Setting.LIVE_RECOGNITION,
          Setting.AI_ACTIONS,
          Setting.AI_SERVICE,
          Setting.HIDE_SCREEN,
          Setting.AUDIO_FOCUS,
          Setting.SCROLLING_SEQUENTIAL,
          Setting.CHANGE_ACCESSIBILITY_VOLUME,
          Setting.MEDIA_VOLUME,
          Setting.CALL_VOLUME,
          Setting.RING_VOLUME,
          Setting.NOTIFICATION_VOLUME,
          Setting.ALARM_VOLUME,
          Setting.SOUND_MODE,
          Setting.AUTO_TRANSLATION,
          Setting.SPEAK_USER_FOCUS,
          Setting.CHANGE_BRIGHTNESS,
          Setting.CHANGE_TOUCH_FOCUS_LATENCY,
          Setting.CHANGE_TYPING_FOCUS_LATENCY,
          Setting.TYPING_METHOD,
          Setting.CHANGE_LIFT_TO_ACTIVATE,
          Setting.WRAP_AROUND,
          Setting.TABLET_HELD_UP_FACES_AWAY,
          Setting.ADJUSTABLE_WIDGET,
          Setting.CONTROL_TELLING_TIME,
          Setting.SWITCH_TTS_ENGINE,
          Setting.SPEECH_STREAM,
          Setting.AUDIO_OUTPUT,
          Setting.SWITCH_VOICE_PROFILE,
          Setting.EQUALIZER,
          Setting.EQUALIZER_64,
          Setting.EQUALIZER_125,
          Setting.EQUALIZER_250,
          Setting.EQUALIZER_500,
          Setting.EQUALIZER_1K,
          Setting.EQUALIZER_2K,
          Setting.EQUALIZER_3K,
          Setting.EQUALIZER_4K,
          Setting.EQUALIZER_6K,
          Setting.EQUALIZER_8K,
          Setting.EQUALIZER_16K,
          Setting.GESTURE_PROFILE);

  // Whether a command, not a gesture on the selected reading control, is changing a value.
  private boolean adjustingByCommand;

  // Whether the swipe adjusting the selected reading control increases a value or scrolls forward,
  // or null when no swipe sets the direction. See SwipeValueDirection.
  private @Nullable Boolean swipeIncreases;

  /** Lists all {@link Setting} that should be hidden for users. */
  private final ImmutableList<Setting> hiddenSettings;

  /** Lists all {@link ContextualSetting} that should be supported. */
  private final ImmutableList<ContextualSetting> contextualSettings;

  private final RowColumnGranularity rowColumnGranularity;

  /** Selector event notifier. */
  private final SelectorEventNotifier selectorEventNotifier;

  private final OnSharedPreferenceChangeListener sharedPreferenceChangeListener =
      (prefs, key) -> {
        // Clears selector gestures but doesn't update them now because GestureShortcutMapping
        // hasn't finished reloading yet.
        cachedAdjustSelectedSettingGestureNames = null;
      };

  private Setting settingToRestore;

  // Change reading control automatically: its preference key and default.
  private final String autoSwitchKey;
  private final boolean autoSwitchDefault;

  /** The reading control last chosen from a Reading control list, which the main list can omit. */
  private @Nullable Setting settingFromReadingControlList;
  // Whether focus switched the reading control to Actions, rather than the user choosing it.
  private boolean actionsSwitchedAutomatically;

  private @Nullable String scriptControlKey;
  // The title of the action last said by a script reading control that lists actions, which
  // double-tap runs, until focus moves or another reading control is selected.
  private @Nullable String chosenScriptAction;
  // The app whose window focus was last in, for Remember reading control in each app.
  private @Nullable String readingControlApp;
  // Whether double-tap toggles the chosen live recognition mode or runs the chosen AI action.
  private boolean doubleTapArmed;

  private final VolumeMonitor volumeMonitor;

  /**
   * Interface for contextual settings, the selector will automatically select the setting if {@link
   * #shouldActivateSetting(Context, AccessibilityNodeInfoCompat)} return true.
   */
  interface ContextualSetting {
    /** Returns the dependent item in {@link Setting}. */
    Setting getSetting();

    /** Returns whether the {@link AccessibilityNodeInfoCompat} support the setting. */
    boolean isNodeSupportSetting(Context context, AccessibilityNodeInfoCompat node);

    /** Returns whether the setting should be activated automatically. */
    default boolean shouldActivateSetting(Context context, AccessibilityNodeInfoCompat node) {
      return isNodeSupportSetting(context, node);
    }
  }

  /** Notifier notifies {@link SelectorController} events. */
  public interface SelectorEventNotifier {
    /**
     * Callbacks when the reading control such as speech rate, word, line, character change is
     * announced.
     */
    void onSelectorSettingAnnounced(CharSequence message);

    /** Callbacks when the granularity such as word, line, paragraph is adjusted. */
    void onSelectorGranularityAdjusted();
  }

  public SelectorController(
      @NonNull Context context,
      @NonNull Pipeline.FeedbackReturner pipeline,
      @NonNull ActorState actorState,
      @NonNull AccessibilityFocusMonitor accessibilityFocusMonitor,
      @NonNull NodeMenuRuleCreator nodeMenuCreator,
      @NonNull SandFlyAnalytics analytics,
      @NonNull GestureShortcutMapping gestureMapping,
      @NonNull Compositor.TextComposer compositor,
      @NonNull SelectorEventNotifier selectorEventNotifier,
      VolumeMonitor volumeMonitor,
      CollectionState collectionState) {
    this.context = context;
    autoSwitchKey = context.getString(R.string.pref_selector_auto_switch_key);
    autoSwitchDefault = context.getResources().getBoolean(R.bool.pref_selector_auto_switch_default);
    this.pipeline = pipeline;
    this.actorState = actorState;
    this.accessibilityFocusMonitor = accessibilityFocusMonitor;
    verticalNavigator = new VerticalNavigator(pipeline, accessibilityFocusMonitor, context.getPackageName());
    AccessibilityService accessibilityService =
        context instanceof AccessibilityService service ? service : null;
    pageScroller =
        accessibilityService != null
            ? new PageScroller(accessibilityService, pipeline, accessibilityFocusMonitor)
            : null;
    placeMarkers =
        accessibilityService != null
            ? new PlaceMarkerNavigator(accessibilityService, pipeline, accessibilityFocusMonitor)
            : null;
    this.nodeMenuCreator = nodeMenuCreator;
    this.analytics = analytics;
    this.gestureMapping = gestureMapping;
    this.compositor = compositor;
    this.selectorEventNotifier = selectorEventNotifier;
    this.volumeMonitor = volumeMonitor;

    hiddenSettings = hiddenSettings(context);

    // Initialize contextual Setting List by priority. The earlier the setting is added, the higher
    // the priority is.
    ImmutableList.Builder<ContextualSetting> contextualSettingsBuilder = ImmutableList.builder();
    rowColumnGranularity = new RowColumnGranularity(collectionState, actorState);
    contextualSettingsBuilder.add(rowColumnGranularity);
    contextualSettingsBuilder.add(new AdjustableWidgetSetting());
    contextualSettingsBuilder.add(new ActionsSetting(nodeMenuCreator, accessibilityFocusMonitor));
    contextualSettingsBuilder.add(new TypoGranularity(accessibilityFocusMonitor));
    clipboardHistorySetting = new ClipboardHistorySetting(accessibilityFocusMonitor);
    contextualSettingsBuilder.add(clipboardHistorySetting);
    contextualSettings = contextualSettingsBuilder.build();

    resetActionMenuToDefault();
    textEntityMenu = new TextEntityMenu(pipeline);

    prefs = SharedPreferencesUtils.getSharedPreferences(context);
    prefs.registerOnSharedPreferenceChangeListener(sharedPreferenceChangeListener);
  }

  /** The reading controls this device leaves out of the list, the settings and the commands. */
  public static ImmutableList<Setting> hiddenSettings(Context context) {
    ImmutableList.Builder<Setting> hiddenSettingsBuilder = ImmutableList.builder();
    if (FormFactorUtils.isAndroidWear()) {
      // Proofreading needs the phone build.
      hiddenSettingsBuilder.add(GRANULARITY_TYPO);
      hiddenSettingsBuilder.add(TABLET_HELD_UP_FACES_AWAY);
      hiddenSettingsBuilder.add(Setting.KEYBOARD_ECHO_PHYSICAL);
      hiddenSettingsBuilder.add(Setting.KEYBOARD_ECHO_BRAILLE_KEYBOARD);
      hiddenSettingsBuilder.add(Setting.KEYBOARD_ECHO_BRAILLE_DISPLAY);
      hiddenSettingsBuilder.add(Setting.KEYBOARD_ECHO_HANDWRITING_KEYBOARD);
      // Watches have no low-latency audio, which the equalizer needs.
      hiddenSettingsBuilder.add(Setting.EQUALIZER);
      hiddenSettingsBuilder.addAll(EQUALIZER_BANDS);
      // Nor place markers: watches don't know which activity is shown.
      hiddenSettingsBuilder.add(Setting.PLACE_MARKERS);
    } else {
      // Telling time on or off is a watch command.
      hiddenSettingsBuilder.add(Setting.CONTROL_TELLING_TIME);
    }
    if (!FeatureSupport.doesServiceHandleDoubleTap()) {
      hiddenSettingsBuilder.add(ACTIONS);
      hiddenSettingsBuilder.add(Setting.LIVE_RECOGNITION);
      hiddenSettingsBuilder.add(Setting.AI_ACTIONS);
      hiddenSettingsBuilder.add(Setting.TEXT_ENTITIES);
      hiddenSettingsBuilder.add(Setting.CLIPBOARD_HISTORY);
      hiddenSettingsBuilder.add(Setting.WORD_SUGGESTIONS);
    }
    // Hide SEARCH in selector.
    if (!FeatureFlagReader.enableScreenSearchNavigation(context)
        || FormFactorUtils.isAndroidWear()) {
      hiddenSettingsBuilder.add(GRANULARITY_SEARCH);
    }
    if (!FeatureFlagReader.enableTextFormattingInline(context)) {
      hiddenSettingsBuilder.add(FORMATTING);
    }
    if (!FeatureFlagReader.touchFocusTimeout(context)) {
      hiddenSettingsBuilder.add(CHANGE_TOUCH_FOCUS_LATENCY);
    }
    if (!FeatureFlagReader.typingFocusTimeout(context)) {
      hiddenSettingsBuilder.add(CHANGE_TYPING_FOCUS_LATENCY);
    }
    // Typing > Typing method isn't on televisions.
    if (FormFactorUtils.isAndroidTv()) {
      hiddenSettingsBuilder.add(Setting.TYPING_METHOD);
    }
    return hiddenSettingsBuilder.build();
  }

  /** Gets the Setting for by granularity resources ID. */
  public static @Nullable Setting getSettingByGranularityId(@IdRes int granularity) {
    if (granularity == R.string.granularity_character) {
      return Setting.GRANULARITY_CHARACTERS;
    } else if (granularity == R.string.granularity_word) {
      return Setting.GRANULARITY_WORDS;
    } else if (granularity == R.string.granularity_line) {
      return Setting.GRANULARITY_LINES;
    } else if (granularity == R.string.granularity_sentence) {
      return Setting.GRANULARITY_SENTENCES;
    } else if (granularity == R.string.granularity_paragraph) {
      return Setting.GRANULARITY_PARAGRAPHS;
    } else if (granularity == R.string.granularity_native_heading) {
      return Setting.GRANULARITY_HEADINGS;
    } else if (granularity == R.string.granularity_native_control) {
      return Setting.GRANULARITY_CONTROLS;
    } else if (granularity == R.string.granularity_web_landmark) {
      return Setting.GRANULARITY_WEB_LANDMARKS;
    } else if (granularity == R.string.granularity_web_button) {
      return Setting.GRANULARITY_WEB_BUTTONS;
    } else if (granularity == R.string.granularity_web_checkbox) {
      return Setting.GRANULARITY_WEB_CHECKBOXES;
    } else if (granularity == R.string.granularity_web_editfield) {
      return Setting.GRANULARITY_WEB_EDITFIELDS;
    } else if (granularity == R.string.granularity_web_focusable) {
      return Setting.GRANULARITY_WEB_FOCUSABLES;
    } else if (granularity == R.string.granularity_web_h1) {
      return Setting.GRANULARITY_WEB_H1;
    } else if (granularity == R.string.granularity_web_h2) {
      return Setting.GRANULARITY_WEB_H2;
    } else if (granularity == R.string.granularity_web_h3) {
      return Setting.GRANULARITY_WEB_H3;
    } else if (granularity == R.string.granularity_web_h4) {
      return Setting.GRANULARITY_WEB_H4;
    } else if (granularity == R.string.granularity_web_h5) {
      return Setting.GRANULARITY_WEB_H5;
    } else if (granularity == R.string.granularity_web_h6) {
      return Setting.GRANULARITY_WEB_H6;
    } else if (granularity == R.string.granularity_web_graphic) {
      return Setting.GRANULARITY_WEB_GRAPHICS;
    } else if (granularity == R.string.granularity_web_list) {
      return Setting.GRANULARITY_WEB_LISTS;
    } else if (granularity == R.string.granularity_web_listitem) {
      return Setting.GRANULARITY_WEB_LISTITEMS;
    } else if (granularity == R.string.granularity_web_table) {
      return Setting.GRANULARITY_WEB_TABLES;
    } else if (granularity == R.string.granularity_web_combobox) {
      return Setting.GRANULARITY_WEB_COMBOBOXES;
    } else if (granularity == R.string.granularity_web_visited_link) {
      return Setting.GRANULARITY_WEB_VISITED_LINKS;
    } else if (granularity == R.string.granularity_web_unvisited_link) {
      return Setting.GRANULARITY_WEB_UNVISITED_LINKS;
    } else if (granularity == R.string.granularity_web_radio) {
      return Setting.GRANULARITY_WEB_RADIOS;
    } else if (granularity == R.string.granularity_window) {
      return Setting.GRANULARITY_WINDOWS;
    } else if (granularity == R.string.granularity_container) {
      return Setting.GRANULARITY_CONTAINERS;
    } else if (granularity == R.string.granularity_search) {
      return Setting.GRANULARITY_SEARCH;
    } else if (granularity == R.string.granularity_row_column) {
      return Setting.GRANULARITY_ROW_COLUMN;
    } else if (granularity == R.string.granularity_row) {
      return Setting.GRANULARITY_ROW;
    } else if (granularity == R.string.granularity_column) {
      return Setting.GRANULARITY_COLUMN;
    } else if (granularity == R.string.granularity_default) {
      return Setting.GRANULARITY_DEFAULT;
    }
    return null;
  }

  /** Gets the default Setting. */
  private static Setting getDefaultSetting() {
    return SELECTOR_SETTINGS.get(0);
  }

  /** Updates the current setting in preference. */
  private static void updateSettingPref(Context context, Setting newSetting) {
    SharedPreferencesUtils.getSharedPreferences(context)
        .edit()
        .putString(
            context.getString(R.string.pref_current_selector_setting_key),
            context.getString(newSetting.prefValueResId))
        .apply();
  }

  /**
   * Sets current setting preference according to the given CursorGranularity.
   *
   * <p>The granularity, which is selected from the talkback context menu, should sync to the
   * selector. It's happened only if the selected setting is a granularity.
   */
  public static void updateSettingPrefForGranularity(
      Context context, CursorGranularity cursorGranularity) {
    Setting setting = Granularity.getSettingFromCursorGranularity(cursorGranularity);
    if (setting != null) {
      switch (setting) {
        case GRANULARITY_HEADINGS,
            GRANULARITY_WORDS,
            GRANULARITY_PARAGRAPHS,
            GRANULARITY_CHARACTERS,
            GRANULARITY_LINES,
            GRANULARITY_SENTENCES,
            GRANULARITY_LINKS,
            GRANULARITY_CONTROLS,
            GRANULARITY_WEB_LANDMARKS,
            GRANULARITY_WEB_BUTTONS,
            GRANULARITY_WEB_CHECKBOXES,
            GRANULARITY_WEB_EDITFIELDS,
            GRANULARITY_WEB_FOCUSABLES,
            GRANULARITY_WEB_H1,
            GRANULARITY_WEB_H2,
            GRANULARITY_WEB_H3,
            GRANULARITY_WEB_H4,
            GRANULARITY_WEB_H5,
            GRANULARITY_WEB_H6,
            GRANULARITY_WEB_GRAPHICS,
            GRANULARITY_WEB_LISTS,
            GRANULARITY_WEB_LISTITEMS,
            GRANULARITY_WEB_TABLES,
            GRANULARITY_WEB_COMBOBOXES,
            GRANULARITY_WEB_VISITED_LINKS,
            GRANULARITY_WEB_UNVISITED_LINKS,
            GRANULARITY_WEB_RADIOS,
            GRANULARITY_WINDOWS,
            GRANULARITY_CONTAINERS,
            GRANULARITY_SEARCH,
            GRANULARITY_ROW_COLUMN,
            GRANULARITY_ROW,
            GRANULARITY_COLUMN,
            GRANULARITY_DEFAULT -> {
          updateSettingPref(context, setting);
          return;
        }
        default -> {}
      }
    }
  }

  /** Returns the action description of the ACTIONS setting. */
  public String getSelectorActionSettingsDescription() {
    return context.getString(R.string.title_pref_selector_actions);
  }

  /** Retrieves the {@link Setting} action description and hint in a {@link DescriptionAndHint}. */
  private DescriptionAndHint getSettingActionDescriptionAndHint(Setting setting, EventId eventId) {
    String actionDescription = null;
    String hint = null;
    switch (setting) {
      case SPEECH_RATE -> {
        actionDescription = context.getString(R.string.title_pref_selector_speech_rate);
        hint = getAdjustSelectedSettingGestures();
      }
      case LANGUAGE -> {
        actionDescription = context.getString(R.string.spoken_language);
        hint = getAdjustSelectedSettingGestures();
      }
      case VERBOSITY -> {
        actionDescription = context.getString(R.string.title_pref_selector_verbosity);
        hint = getAdjustSelectedSettingGestures();
      }
      case PUNCTUATION -> {
        actionDescription = context.getString(R.string.title_pref_selector_punctuation);
        hint = getAdjustSelectedSettingGestures();
      }
      case EMOJI -> {
        actionDescription = context.getString(R.string.title_pref_emoji_speech);
        hint = getAdjustSelectedSettingGestures();
      }
      case KEYBOARD_ECHO_ON_SCREEN,
          KEYBOARD_ECHO_PHYSICAL,
          KEYBOARD_ECHO_BRAILLE_KEYBOARD,
          KEYBOARD_ECHO_BRAILLE_DISPLAY,
          KEYBOARD_ECHO_HANDWRITING_KEYBOARD -> {
        actionDescription =
            KeyboardEchoSettings.title(context.getResources(), keyboardEchoInput(setting));
        hint = getAdjustSelectedSettingGestures();
      }
      case FORMATTING -> {
        actionDescription = context.getString(R.string.title_switch_text_formatting);
        hint = getAdjustSelectedSettingGestures();
      }
      case HIDE_SCREEN -> {
        actionDescription = context.getString(R.string.shortcut_enable_dimming);
        hint = getAdjustSelectedSettingGestures();
      }
      case AUDIO_FOCUS -> {
        actionDescription = context.getString(R.string.title_pref_selector_audio_focus);
        hint = getAdjustSelectedSettingGestures();
      }
      case SCROLLING_SEQUENTIAL -> {
        actionDescription = context.getString(R.string.title_pref_support_scroll_seq);
        hint = getAdjustSelectedSettingGestures();
      }
      case CHANGE_ACCESSIBILITY_VOLUME -> {
        actionDescription = context.getString(R.string.title_pref_a11y_volume);
        hint = getAdjustSelectedSettingGestures();
      }
      case MEDIA_VOLUME, CALL_VOLUME, RING_VOLUME, NOTIFICATION_VOLUME, ALARM_VOLUME -> {
        actionDescription = context.getString(STREAM_VOLUMES.get(setting).titleResId);
        hint = getAdjustSelectedSettingGestures();
      }
      case SOUND_MODE -> {
        actionDescription = context.getString(R.string.quick_settings_sound_mode);
        hint = getAdjustSelectedSettingGestures();
      }
      case AUTO_TRANSLATION -> {
        actionDescription = context.getString(R.string.title_pref_translation_auto);
        hint = getAdjustSelectedSettingGestures();
      }
      case SPEAK_USER_FOCUS -> {
        actionDescription = context.getString(R.string.title_pref_speak_user_focus);
        hint = getAdjustSelectedSettingGestures();
      }
      case CHANGE_BRIGHTNESS -> {
        actionDescription = context.getString(R.string.title_pref_brightness);
        hint = getAdjustSelectedSettingGestures();
      }
      case CHANGE_TOUCH_FOCUS_LATENCY -> {
        actionDescription = context.getString(R.string.title_pref_touch_focus_latency);
        hint = getAdjustSelectedSettingGestures();
      }
      case CHANGE_TYPING_FOCUS_LATENCY -> {
        actionDescription = context.getString(R.string.title_pref_touch_explore_latency);
        hint = getAdjustSelectedSettingGestures();
      }
      case CHANGE_LIFT_TO_ACTIVATE -> {
        actionDescription = context.getString(R.string.title_pref_lift_to_activate);
        hint = getAdjustSelectedSettingGestures();
      }
      case WRAP_AROUND -> {
        actionDescription = context.getString(R.string.title_pref_wrap_around);
        hint = getAdjustSelectedSettingGestures();
      }
      case TABLET_HELD_UP_FACES_AWAY -> {
        actionDescription = context.getString(R.string.title_selector_tablet_held_up_faces_away);
        hint = getAdjustSelectedSettingGestures();
      }
      case CONTROL_TELLING_TIME -> {
        actionDescription = context.getString(R.string.title_control_speak_time);
        hint = getAdjustSelectedSettingGestures();
      }
      case SWITCH_TTS_ENGINE -> {
        actionDescription = context.getString(R.string.title_selector_switch_tts_engine);
        hint = getAdjustSelectedSettingGestures();
      }
      case SPEECH_STREAM -> {
        actionDescription = context.getString(R.string.title_pref_speech_stream);
        hint = getAdjustSelectedSettingGestures();
      }
      case SPEECH_RATE_BOOST -> {
        actionDescription = context.getString(R.string.title_pref_speech_rate_boost);
        hint = getAdjustSelectedSettingGestures();
      }
      case AUDIO_OUTPUT -> {
        actionDescription = context.getString(R.string.title_pref_audio_output_device);
        hint = getAdjustSelectedSettingGestures();
      }
      case AI_SERVICE -> {
        actionDescription = context.getString(R.string.title_pref_ai_provider);
        hint = getAdjustSelectedSettingGestures();
      }
      case TYPING_METHOD -> {
        actionDescription = context.getString(R.string.title_pref_typing_confirmation);
        hint = getAdjustSelectedSettingGestures();
      }
      case VERTICAL_NAVIGATION -> {
        actionDescription = context.getString(R.string.title_selector_vertical_navigation);
        hint = getAdjustSelectedSettingGestures();
      }
      case PLACE_MARKERS -> {
        actionDescription = context.getString(R.string.title_place_markers);
        hint = getAdjustSelectedSettingGestures();
      }
      case SWITCH_VOICE_PROFILE -> {
        actionDescription = context.getString(R.string.title_selector_voice_profile);
        hint = getAdjustSelectedSettingGestures();
      }
      case EQUALIZER -> {
        actionDescription = context.getString(R.string.title_pref_speech_equalizer);
        hint = getAdjustSelectedSettingGestures();
      }
      case EQUALIZER_64,
          EQUALIZER_125,
          EQUALIZER_250,
          EQUALIZER_500,
          EQUALIZER_1K,
          EQUALIZER_2K,
          EQUALIZER_3K,
          EQUALIZER_4K,
          EQUALIZER_6K,
          EQUALIZER_8K,
          EQUALIZER_16K -> {
        actionDescription =
            context.getString(EQUALIZER_BAND_TITLES[EQUALIZER_BANDS.indexOf(setting)]);
        hint = getAdjustSelectedSettingGestures();
      }
      case GESTURE_PROFILE -> {
        actionDescription = context.getString(R.string.title_gesture_profile);
        hint = getAdjustSelectedSettingGestures();
      }
      case LIVE_RECOGNITION -> {
        actionDescription = context.getString(R.string.live_recognition_title) + ", "
            + LiveRecognition.selection(context);
        hint = context.getString(R.string.live_recognition_hint);
      }
      case AI_ACTIONS -> {
        AiActions.Action action = AiActions.current(context);
        actionDescription = context.getString(R.string.title_selector_ai_actions);
        if (action != null) {
          actionDescription += ", " + action.getLabel();
        }
        hint = context.getString(R.string.ai_actions_hint);
      }
      case TEXT_ENTITIES -> {
        chosenTextEntity = null;
        actionDescription = context.getString(R.string.title_text_entities);
        hint = context.getString(R.string.text_entities_hint);
      }
      case CLIPBOARD_HISTORY -> {
        clipboardHistorySetting.reset();
        actionDescription = context.getString(R.string.title_clipboard_history);
        hint = context.getString(R.string.clipboard_history_hint);
      }
      case WORD_SUGGESTIONS -> {
        actionDescription = context.getString(R.string.title_pref_sandfly_keyboard_suggestions);
        hint = context.getString(R.string.word_suggestions_hint);
      }
      case ACTIONS -> {
        // Reset currentActionId to the default action.
        resetActionMenuToDefault();
        actionDescription = getSelectorActionSettingsDescription();
        hint = getAdjustSelectedSettingGestures();
      }
      case GRANULARITY_HEADINGS,
          GRANULARITY_WORDS,
          GRANULARITY_PARAGRAPHS,
          GRANULARITY_CHARACTERS,
          GRANULARITY_LINES,
          GRANULARITY_SENTENCES,
          GRANULARITY_LINKS,
          GRANULARITY_CONTROLS,
          GRANULARITY_WEB_LANDMARKS,
          GRANULARITY_WEB_BUTTONS,
          GRANULARITY_WEB_CHECKBOXES,
          GRANULARITY_WEB_EDITFIELDS,
          GRANULARITY_WEB_FOCUSABLES,
          GRANULARITY_WEB_H1,
          GRANULARITY_WEB_H2,
          GRANULARITY_WEB_H3,
          GRANULARITY_WEB_H4,
          GRANULARITY_WEB_H5,
          GRANULARITY_WEB_H6,
          GRANULARITY_WEB_GRAPHICS,
          GRANULARITY_WEB_LISTS,
          GRANULARITY_WEB_LISTITEMS,
          GRANULARITY_WEB_TABLES,
          GRANULARITY_WEB_COMBOBOXES,
          GRANULARITY_WEB_VISITED_LINKS,
          GRANULARITY_WEB_UNVISITED_LINKS,
          GRANULARITY_WEB_RADIOS,
          GRANULARITY_WINDOWS,
          GRANULARITY_CONTAINERS,
          GRANULARITY_SEARCH,
          GRANULARITY_ROW_COLUMN,
          GRANULARITY_ROW,
          GRANULARITY_COLUMN,
          GRANULARITY_DEFAULT -> {
        {
          @Nullable Granularity granularity =
              Granularity.getSupportedGranularity(actorState, setting);
          if (granularity != null) {
            actionDescription = context.getString(granularity.cursorGranularity.resourceId);
            hint = getAdjustSelectedGranularityGestures(granularity);
          }
        }
      }
      case ADJUSTABLE_WIDGET -> {
        @Nullable AccessibilityNodeInfoCompat node =
            accessibilityFocusMonitor.getSupportedAdjustableNode();
        if (node != null) {
          if (Role.getRole(node) == Role.ROLE_SEEK_CONTROL) {
            actionDescription =
                context.getString(R.string.title_pref_selector_adjustable_widget_slider);
          } else {
            actionDescription =
                context.getString(R.string.title_pref_selector_adjustable_widget_number_picker);
          }
        }
        hint = getAdjustSelectedSettingGestures();
      }
      case GRANULARITY_TYPO -> {
        actionDescription = context.getString(R.string.title_pref_selector_typo_granularity);
        hint = getNavigateTypoGestures();
      }
      default -> {}
    }
    return new DescriptionAndHint(actionDescription, hint);
  }

  /**
   * The value of {@code setting} said after its name when it is selected, such as "60 percent" for
   * Speech rate, or null for a reading control without a value.
   */
  private @Nullable String settingValue(Setting setting) {
    switch (setting) {
      case SPEECH_RATE -> {
        return context.getString(
            R.string.tb_template_percent,
            String.valueOf(actorState.getSpeechRateState().getSpeechRatePercentage()));
      }
      case LANGUAGE -> {
        // A voice profile in use sets the language, and the reading control can't change it.
        return VoiceProfiles.isProfileActive()
            ? null
            : actorState.getLanguageState().getCurrentLanguageString();
      }
      case HIDE_SCREEN -> {
        return ReadingControlValues.onOff(context, actorState.getDimScreen().isDimmingEnabled());
      }
      case MEDIA_VOLUME, CALL_VOLUME, RING_VOLUME, NOTIFICATION_VOLUME, ALARM_VOLUME -> {
        return StreamVolumeControl.percentText(context, STREAM_VOLUMES.get(setting).stream);
      }
      case EQUALIZER_64,
          EQUALIZER_125,
          EQUALIZER_250,
          EQUALIZER_500,
          EQUALIZER_1K,
          EQUALIZER_2K,
          EQUALIZER_3K,
          EQUALIZER_4K,
          EQUALIZER_6K,
          EQUALIZER_8K,
          EQUALIZER_16K -> {
        String id = VoiceProfiles.activeId(prefs);
        return equalizerGainText(
            SpeechEqualizer.readValues(prefs, id, equalizerTarget(id)).gains()[
                EQUALIZER_BANDS.indexOf(setting)]);
      }
      default -> {
        return ReadingControlValues.of(context, prefs, setting);
      }
    }
  }

  /** {@code name} followed by {@code value}, or {@code name} alone without a value. */
  private static String withValue(String name, @Nullable String value) {
    return ReadingControlValues.withValue(name, value);
  }

  /**
   * Called after screen search action performed. It set search granularity in selector settings
   * automatically that make user easier to use screen search navigation.
   */
  public void searchActionPerformed() {
    applyPendingSwitch();
    settingToRestore = GRANULARITY_SEARCH;
    setCurrentSetting(
        EVENT_ID_UNTRACKED,
        GRANULARITY_SEARCH,
        /* announceType= */ DESCRIPTION_AND_HINT,
        /* showOverlay= */ false);
  }

  /**
   * Selects the Search reading control after a search moved focus to a match, as {@link
   * #searchActionPerformed} does, but says it after the match instead of over it, and not at all
   * when it is selected already.
   */
  public void searchFocused() {
    applyPendingSwitch();
    settingToRestore = GRANULARITY_SEARCH;
    boolean selected = getCurrentSetting(context, prefs) == GRANULARITY_SEARCH;
    setCurrentSetting(
        EVENT_ID_UNTRACKED,
        GRANULARITY_SEARCH,
        selected ? AnnounceType.SILENCE : DESCRIPTION_AND_HINT,
        /* showOverlay= */ false,
        SpeechController.QUEUE_MODE_QUEUE);
  }

  /** Sets the current Setting and announces depends on {@code announceType}. */
  private void setCurrentSetting(
      EventId eventId, Setting newSetting, AnnounceType announceType, boolean showOverlay) {
    setCurrentSetting(
        eventId, newSetting, announceType, showOverlay, SpeechController.QUEUE_MODE_INTERRUPT);
  }

  /**
   * Sets the current Setting and announces depends on {@code announceType}, in {@code queueMode}.
   */
  private void setCurrentSetting(
      EventId eventId,
      Setting newSetting,
      AnnounceType announceType,
      boolean showOverlay,
      int queueMode) {
    scriptControlKey = null;
    actionsSwitchedAutomatically = false;
    Setting previousSetting = getCurrentSetting(context, prefs);
    updateSettingPref(context, newSetting);
    DescriptionAndHint descriptionAndHint = getSettingActionDescriptionAndHint(newSetting, eventId);

    // There's no setting needed to handle double-tap by default, reset it once setting changed.
    // Live recognition takes double-tap to turn the mode it says on or off, and AI actions to run
    // the action it says, when the user chose it. Not when it comes back silently after focus
    // moved, or double-tap on the focused item, such as the Live recognition checkbox in
    // settings, would turn a mode on instead.
    doubleTapArmed =
        (newSetting == Setting.LIVE_RECOGNITION || newSetting == Setting.AI_ACTIONS)
            && announceType != AnnounceType.SILENCE;
    requestServiceHandlesDoubleTap(EVENT_ID_UNTRACKED, doubleTapArmed);

    if (TextUtils.isEmpty(descriptionAndHint.description)) {
      return;
    }

    if (announceType != AnnounceType.SILENCE || showOverlay) {
      String description = withValue(descriptionAndHint.description, settingValue(newSetting));
      if (announceType == AnnounceType.DESCRIPTION) {
        announceSetting(eventId, description, null, queueMode);
      } else if (announceType == AnnounceType.DESCRIPTION_AND_HINT) {
        announceSetting(eventId, description, descriptionAndHint.hint, queueMode);
      }
      if (showOverlay) {
        if (actorState.getDimScreen().isDimmingEnabled()
            && !actorState.getDimScreen().isInstructionDisplayed()) {
          LogUtils.d(TAG, "Hide the UI if the screen is dimming.");
        } else {
          showQuickMenuOverlay(eventId, description);
        }
      }
    }
    // Update cursor granularity if the setting related to granularity.
    updateCursorGranularity(previousSetting, newSetting, eventId);
  }

  private void updateCursorGranularity(
      Setting previousSetting, Setting newSetting, EventId eventId) {
    @Nullable Granularity previousGranularity =
        Granularity.getSupportedGranularity(actorState, previousSetting);
    @Nullable Granularity currentGranularity =
        Granularity.getSupportedGranularity(actorState, newSetting);
    if (currentGranularity != null) {
      // Changes the current granularity.
      pipeline.returnFeedback(eventId, Feedback.granularity(currentGranularity.cursorGranularity));
    } else if (previousGranularity != null && previousGranularity != Granularity.CHARACTERS) {
      // Resets to default CHARACTERS granularity because the previous granularity is not available
      // now.
      LogUtils.d(TAG, "setCurrentSetting and reset granularity to default CHARACTERS");
      pipeline.returnFeedback(eventId, Feedback.granularity(CursorGranularity.CHARACTER));
    }
  }

  /**
   * The granularity that Read from focused item by reading control moves by: that of the selected
   * reading control when it moves between items of one kind, such as headings, links or controls;
   * otherwise {@link CursorGranularity#DEFAULT}, every item.
   */
  public static CursorGranularity readingGranularity(Context context) {
    return readingGranularityOf(getCurrentSetting(context));
  }

  /** {@link #readingGranularity(Context)} for the reading control {@code setting}. */
  @VisibleForTesting
  static CursorGranularity readingGranularityOf(Setting setting) {
    for (Granularity granularity : Granularity.getFromSetting(setting)) {
      CursorGranularity cursorGranularity = granularity.cursorGranularity;
      if (cursorGranularity.isNativeMacroGranularity()
          || cursorGranularity.isWebOnlyGranularity()) {
        return cursorGranularity;
      }
    }
    return CursorGranularity.DEFAULT;
  }

  /**
   * Whether {@code key} is the preference that holds the reading control in use. It changes each
   * time focus moves to an item that switches the reading control automatically, and no other
   * setting is loaded from it, so a change of it needs no reload of the settings or gestures.
   */
  public static boolean isCurrentSettingKey(Context context, @Nullable String key) {
    return context.getString(R.string.pref_current_selector_setting_key).equals(key);
  }

  /** Gets the current setting from the preference. */
  public static Setting getCurrentSetting(Context context) {
    return getCurrentSetting(context, SharedPreferencesUtils.getSharedPreferences(context));
  }

  /** Gets the current setting from the preference. */
  private static Setting getCurrentSetting(Context context, SharedPreferences prefs) {
    @Nullable Setting currentSetting =
        Setting.getSettingFromPrefValue(
            context,
            prefs.getString(
                context.getString(R.string.pref_current_selector_setting_key),
                context.getString(R.string.pref_selector_setting_default)));
    // Verbosity is no longer a reading control, and one saved from before would do nothing.
    return currentSetting == null || currentSetting == Setting.VERBOSITY
        ? getDefaultSetting()
        : currentSetting;
  }

  /**
   * The text granularity of a reading control that selection mode can keep: characters, words,
   * paragraphs, and lines where text selection by lines works. Null for any other reading control.
   */
  public static @Nullable CursorGranularity selectionGranularityOf(Setting setting) {
    return switch (setting) {
      case GRANULARITY_CHARACTERS -> CursorGranularity.CHARACTER;
      case GRANULARITY_WORDS -> CursorGranularity.WORD;
      case GRANULARITY_PARAGRAPHS -> CursorGranularity.PARAGRAPH;
      case GRANULARITY_LINES ->
          FeatureSupport.supportInputConnectionByA11yService() ? CursorGranularity.LINE : null;
      default -> null;
    };
  }

  /**
   * When selection mode starts, a reading control that moves through text stays, so selection goes
   * by the characters, words, lines or paragraphs the user was reading by. Any other reading control
   * changes to GRANULARITY_CHARACTERS. Users still can change setting by themselves. If users did
   * not change the setting during the selection mode life time, system will change the setting back
   * to its original value when the selection mode stops.
   */
  @Override
  public void editTextOrSelectableTextSelected(boolean isSelected) {
    applyPendingSwitch();
    if (isSelected) {
      Setting current = getCurrentSetting(context, prefs);
      if (selectionGranularityOf(current) != null) {
        settingToRestore = null;
        return;
      }
      settingToRestore = current;
      setCurrentSetting(
          EVENT_ID_UNTRACKED,
          Setting.GRANULARITY_CHARACTERS,
          /* announceType= */ AnnounceType.SILENCE,
          /* showOverlay= */ false);
      return;
    }

    // When ending the selection mode, restore to the original setting if it is allowed by the
    // current focused node.
    if (settingToRestore != null) {
      restoreSetting();
    }
  }

  /**
   * Processes the accessibility focus changed event.
   *
   * <p>Note: We need to consider to adjust the reading menu setting. The argument {@code nodeInfo}
   * is wrapped into AccessibilityNodeInfoCompat node.
   */
  @Override
  public void newItemFocused(
      AccessibilityNodeInfo nodeInfo, @NonNull Interpretation.AccessibilityFocused axFocused) {
    // Double-tap activates the newly focused item again, such as a permission dialog button.
    if (doubleTapArmed) {
      doubleTapArmed = false;
      requestServiceHandlesDoubleTap(EVENT_ID_UNTRACKED, false);
    }
    chosenTextEntity = null;
    chosenScriptAction = null;
    clipboardHistorySetting.reset();
    // Reset currentActionId to the default action.
    resetActionMenuToDefault();
    applyRememberedSetting(nodeInfo);

    FocusActionInfo focusActionInfo = axFocused.focusActionInfo();
    if (focusActionInfo == null) {
      if (focusesItsOwnItems(nodeInfo)) {
        handler.removeCallbacks(switchAfterTouch);
        switchCurrentSetting(nodeInfo);
      } else {
        LogUtils.w(TAG, "newItemFocused Return. FocusActionInfo is null");
      }
      return;
    }

    if (!allowSwitchSettingByFocusChange(focusActionInfo)) {
      return;
    }

    if (nodeInfo == null || nodeInfo.equals(lastFocusedNode)) {
      return;
    }
    NavigationAction navigation = focusActionInfo.navigationAction;
    boolean defaultTouchNavigation = WebInterfaceUtils.supportsWebActions(
        AccessibilityNodeInfoCompat.wrap(nodeInfo)) && navigation != null
        && navigation.inputMode == INPUT_MODE_TOUCH
        && navigation.actionType == NavigationAction.DIRECTIONAL_NAVIGATION
        && (navigation.originalNavigationGranularity == null
            || navigation.originalNavigationGranularity == CursorGranularity.DEFAULT)
        && !needsImmediateTableSwitch(nodeInfo);
    if (touchActive || defaultTouchNavigation) {
      handler.removeCallbacks(switchAfterTouch);
      lastFocusedNode = nodeInfo;
      // Browser focus often arrives after touch-end. It is still the answer to a swipe, and
      // matching controls for that item can wait until the same short idle interval ends.
      if (!touchActive) handler.postDelayed(switchAfterTouch, SWITCH_AFTER_TOUCH_MS);
    } else {
      handler.removeCallbacks(switchAfterTouch);
      switchCurrentSetting(nodeInfo);
    }
  }

  /**
   * Whether {@code nodeInfo} is in one of SandFly's own windows, which move focus themselves, such
   * as the notification list to its first notification.
   */
  private boolean focusesItsOwnItems(@Nullable AccessibilityNodeInfo nodeInfo) {
    return nodeInfo != null
        && TextUtils.equals(nodeInfo.getPackageName(), context.getPackageName());
  }

  /**
   * When focus moves into another app's window, remembers the reading control selected in the app
   * focus left and selects the one last selected in the new app, if Remember reading control in
   * each app is on. A reading control selected automatically, such as Actions, is remembered as the
   * one it replaced. Focus in SandFly's own windows, the keyboard or the system's windows leaves
   * the reading control as it is.
   */
  private void applyRememberedSetting(@Nullable AccessibilityNodeInfo nodeInfo) {
    if (nodeInfo == null
        || nodeInfo.getPackageName() == null
        || !ReadingControlApps.isOn(context)) {
      return;
    }
    String app = nodeInfo.getPackageName().toString();
    if (app.equals(readingControlApp) || app.equals(context.getPackageName())) {
      return;
    }
    if (AccessibilityNodeInfoUtils.getWindowType(AccessibilityNodeInfoCompat.wrap(nodeInfo))
        != AccessibilityWindowInfo.TYPE_APPLICATION) {
      return;
    }
    @Nullable String previousApp = readingControlApp;
    readingControlApp = app;
    Setting current = getCurrentSetting(context, prefs);
    if (previousApp != null) {
      Setting chosen =
          isContextualSetting(current) && settingToRestore != null ? settingToRestore : current;
      if (!isContextualSetting(chosen) && chosen != GRANULARITY_SEARCH) {
        ReadingControlApps.remember(context, previousApp, context.getString(chosen.prefValueResId));
      }
    }
    @Nullable String remembered = ReadingControlApps.remembered(context, app);
    @Nullable
    Setting setting =
        remembered == null ? null : Setting.getSettingFromPrefValue(context, remembered);
    LogUtils.i(TAG, "Reading control remembered in %s: %s", app, setting);
    if (setting == null || setting == current || !canRestore(setting)) {
      return;
    }
    // A reading control waiting for an item in the app focus left doesn't apply here.
    handler.removeCallbacks(switchAfterTouch);
    lastFocusedNode = null;
    settingToRestore = null;
    setCurrentSetting(
        EVENT_ID_UNTRACKED, setting, AnnounceType.SILENCE, /* showOverlay= */ false);
  }

  /**
   * Returns true if the selector should switch to the {@link ContextualSetting} automatically when
   * the accessibility focus changed.
   *
   * <p>Allow switching the setting when:
   *
   * <ul>
   *   <li>Focus change triggered by touch exploration.
   *   <li>Focus change triggered by window changes.
   *   <li>Focus change triggered by default granularity.
   * </ul>
   */
  private boolean allowSwitchSettingByFocusChange(FocusActionInfo focusActionInfo) {
    if (focusActionInfo.sourceAction == TOUCH_EXPLORATION
        || focusActionInfo.sourceAction == SCREEN_STATE_CHANGE) {
      // Keep current Search settings if it is screen restore focus. Assumption that search settings
      // is just set after screen search overlay is hidden.
      return focusActionInfo.initialFocusType != RESTORED_LAST_FOCUS
          || !actorState.getFocusHistory().focusOnSandFlyUiBeforeWindowTransition()
          || getCurrentSetting(context, prefs) != GRANULARITY_SEARCH;
    }

    NavigationAction navigationAction = focusActionInfo.navigationAction;
    if (navigationAction != null) {
      CursorGranularity cursorGranularity = navigationAction.originalNavigationGranularity;
      if (cursorGranularity == null || cursorGranularity == CursorGranularity.DEFAULT) {
        return true;
      }
    }

    return false;
  }

  private void switchCurrentSetting(AccessibilityNodeInfo nodeInfo) {
    Setting currentSetting = getCurrentSetting(context, prefs);
    if (nodeInfo == null) {
      return;
    }
    lastFocusedNode = null;
    Optional<ContextualSetting> contextualMenu =
        autoSwitchEnabled()
            ? getMatchedContextualSettingForActivation(
                context, AccessibilityNodeInfoCompat.wrap(nodeInfo), hiddenSettings)
            : Optional.empty();
    if (contextualMenu.isPresent()) {
      // If a matched contextual setting is available, switch to that setting automatically.
      Setting newSetting = contextualMenu.get().getSetting();
      if (newSetting != currentSetting) {
        settingToRestore = currentSetting;
        setCurrentSetting(
            EVENT_ID_UNTRACKED,
            newSetting,
            /* announceType= */ AnnounceType.SILENCE,
            /* showOverlay= */ false);
        actionsSwitchedAutomatically = newSetting == ACTIONS;
        return;
      }
    }
    // Table navigation chosen elsewhere doesn't carry over into a table that focus enters.
    if (isTableNavigation(currentSetting)
        && rowColumnGranularity.enteredTableWithoutAutoEnter(context)) {
      restoreSetting();
      return;
    }
    if (leavesActionsOnWebPage(currentSetting, AccessibilityNodeInfoCompat.wrap(nodeInfo))
        || leavesActionsForMacros(currentSetting, AccessibilityNodeInfoCompat.wrap(nodeInfo))) {
      restoreSetting();
      return;
    }
    if (keepsChosenActions(currentSetting)) {
      return;
    }
    if (isContextualSettingNotSupported(
        currentSetting, AccessibilityNodeInfoCompat.wrap(nodeInfo))) {
      // If the current setting is a contextual setting and no longer allowed by the new focused
      // node, then restore to the cached setting or move the setting to the first available
      // item if the cached setting is also unavailable.
      restoreSetting();
    }
  }

  private boolean autoSwitchEnabled() {
    return prefs.getBoolean(autoSwitchKey, autoSwitchDefault);
  }

  /**
   * Whether Actions stays the reading control on an item without actions: with Change reading
   * control automatically off, when the user selected Actions.
   */
  private boolean keepsChosenActions(Setting currentSetting) {
    return currentSetting == ACTIONS && !actionsSwitchedAutomatically && !autoSwitchEnabled();
  }

  /**
   * Whether focus moved from the item that switched the reading control to Actions to an item on a
   * web page that wouldn't switch to it, such as text with links. On web pages, Actions is then
   * left even where it lists something.
   */
  private boolean leavesActionsOnWebPage(Setting currentSetting, AccessibilityNodeInfoCompat node) {
    if (currentSetting != ACTIONS
        || !actionsSwitchedAutomatically
        || !WebInterfaceUtils.isWebContainer(node)) {
      return false;
    }
    Optional<ContextualSetting> actions = findContextualSetting(ACTIONS);
    return actions.isPresent() && !actions.get().shouldActivateSetting(context, node);
  }

  /**
   * Whether focus moved from the item that switched the reading control to Actions to an item whose
   * only actions are the user's macros, which every item of their app lists. Actions is then left,
   * as on an item without actions.
   */
  private boolean leavesActionsForMacros(
      Setting currentSetting, AccessibilityNodeInfoCompat node) {
    if (currentSetting != ACTIONS || !actionsSwitchedAutomatically) {
      return false;
    }
    Optional<ContextualSetting> actions = findContextualSetting(ACTIONS);
    return actions.isPresent()
        && actions.get() instanceof ActionsSetting
        && ((ActionsSetting) actions.get()).hasOnlyMacros(context, node);
  }

  @Override
  public void touchInteractionState(boolean active) {
    touchActive = active;
    if (active) {
      verticalNavigator.cancel();
      cancelPageScroll();
    }
    handler.removeCallbacks(switchAfterTouch);
    if (!touchActive && lastFocusedNode != null) {
      handler.postDelayed(switchAfterTouch, SWITCH_AFTER_TOUCH_MS);
    }
  }

  /**
   * Matches the reading control to the item that the last touch focused, if that is still waiting,
   * so that the reading control is used as it would be for that item.
   */
  public void applyPendingSwitch() {
    handler.removeCallbacks(switchAfterTouch);
    if (lastFocusedNode != null) {
      switchCurrentSetting(lastFocusedNode);
    }
  }

  /** Table navigation can change what left/right gestures mean; keep that match immediate. */
  public void applyPendingSwitchForDefaultNavigation() {
    if (lastFocusedNode != null && (!WebInterfaceUtils.supportsWebActions(
        AccessibilityNodeInfoCompat.wrap(lastFocusedNode)) || needsImmediateTableSwitch(lastFocusedNode))) {
      applyPendingSwitch();
    }
  }

  private boolean needsImmediateTableSwitch(AccessibilityNodeInfo node) {
    return isTableNavigation(getCurrentSetting(context, prefs))
        || rowColumnGranularity.shouldActivateSetting(context, AccessibilityNodeInfoCompat.wrap(node));
  }

  /** Forgets the item waiting for its reading control, such as when SandFly turns off. */
  public void shutdown() {
    handler.removeCallbacks(switchAfterTouch);
    cancelPageScroll();
    if (placeMarkers != null) {
      placeMarkers.shutdown();
    }
    lastFocusedNode = null;
    chosenTextEntity = null;
    clipboardHistorySetting.reset();
  }

  /** Selects the previous or next setting. For selecting setting via gesture. */
  public void selectPreviousOrNextSetting(
      EventId eventId, AnnounceType announceType, boolean isNext) {
    if (selectPreviousOrNext(eventId, announceType, isNext, true)) {
      analytics.onSelectorEvent();
    }
  }

  /**
   * Selects the nearest reading control of {@code wanted} after or before the selected one, without
   * the overlay: in the list that next and previous reading control go through, or in the main list
   * when that list has none of them. The selected one again when it is the only one.
   *
   * @return {@code false} if neither list has one that can be used now.
   */
  public boolean selectPreviousOrNextSettingOf(
      EventId eventId, AnnounceType announceType, boolean isNext, Set<Setting> wanted) {
    applyPendingSwitch();
    List<Object> entries = rotorEntries();
    @Nullable Setting setting =
        adjacentSettingOf(entries, currentRotorIndex(entries), isNext, wanted);
    if (setting == null) {
      List<Object> main = new ArrayList<>(getFilteredSettings());
      setting = adjacentSettingOf(main, currentRotorIndex(main), isNext, wanted);
    }
    if (setting == null) {
      return false;
    }
    pipeline.returnFeedback(
        eventId,
        Feedback.sound(isNext ? R.raw.next_reading_control : R.raw.previous_reading_control));
    setCurrentSetting(eventId, setting, announceType, /* showOverlay= */ false);
    return true;
  }

  /**
   * The nearest entry of {@code entries} after or before {@code index} that is a setting of {@code
   * wanted}, wrapping around, or null if there is none. From the start or end of the list when
   * {@code index} is -1.
   */
  @VisibleForTesting
  static @Nullable Setting adjacentSettingOf(
      List<?> entries, int index, boolean isNext, Set<Setting> wanted) {
    int size = entries.size();
    for (int step = 1; step <= size; step++) {
      int i =
          index < 0
              ? (isNext ? step - 1 : size - step)
              : Math.floorMod(index + (isNext ? step : -step), size);
      if (entries.get(i) instanceof Setting setting && wanted.contains(setting)) {
        return setting;
      }
    }
    return null;
  }

  /**
   * Selects the next or previous reading control of the list with the preference keys {@code
   * controls}, in their order, as the current reading control. A list's controls need not be in the
   * main list.
   *
   * @return {@code false} if the list has no control that can be used now.
   */
  public boolean selectInReadingControlList(
      EventId eventId, List<String> controls, boolean isNext) {
    applyPendingSwitch();
    @Nullable AccessibilityNodeInfoCompat node =
        accessibilityFocusMonitor.getAccessibilityFocus(false);
    NodeAvailability availability = new NodeAvailability(node);
    Map<String, Setting> byKey = new HashMap<>();
    for (Setting setting : SELECTOR_SETTINGS) {
      byKey.put(context.getString(setting.prefKeyResId), setting);
    }
    List<Setting> settings = new ArrayList<>();
    for (String key : controls) {
      @Nullable Setting setting = byKey.get(key);
      if (setting != null
          && !settings.contains(setting)
          && !hiddenSettings.contains(setting)
          && availableHere(setting, node, availability)) {
        settings.add(setting);
      }
    }
    if (settings.isEmpty()) {
      return false;
    }
    int index = settings.indexOf(getCurrentSetting(context, prefs));
    int newIndex =
        index < 0
            ? (isNext ? 0 : settings.size() - 1)
            : Math.floorMod(index + (isNext ? 1 : -1), settings.size());
    pipeline.returnFeedback(
        eventId,
        Feedback.sound(isNext ? R.raw.next_reading_control : R.raw.previous_reading_control));
    settingFromReadingControlList = settings.get(newIndex);
    setCurrentSetting(
        eventId, settings.get(newIndex), AnnounceType.DESCRIPTION_AND_HINT, /* showOverlay= */ false);
    return true;
  }

  /**
   * Makes the reading control with the preference key or script key {@code key} the selected one.
   *
   * @return {@code false} if there is no such control or it can't be used now.
   */
  public boolean selectReadingControlByKey(EventId eventId, String key) {
    applyPendingSwitch();
    @Nullable AccessibilityNodeInfoCompat node =
        accessibilityFocusMonitor.getAccessibilityFocus(false);
    for (ScriptReadingControl control : dynamicControls()) {
      if (control.getKey().equals(key)) {
        if (!control.isAvailableFor(node)) {
          return false;
        }
        pipeline.returnFeedback(eventId, Feedback.sound(R.raw.next_reading_control));
        selectScriptControl(
            eventId, control, AnnounceType.DESCRIPTION_AND_HINT, /* showOverlay= */ false);
        return true;
      }
    }
    for (Setting setting : SELECTOR_SETTINGS) {
      if (key.equals(context.getString(setting.prefKeyResId))
          && !hiddenSettings.contains(setting)
          && availableHere(setting, node)) {
        pipeline.returnFeedback(eventId, Feedback.sound(R.raw.next_reading_control));
        settingFromReadingControlList = setting;
        setCurrentSetting(
            eventId, setting, AnnounceType.DESCRIPTION_AND_HINT, /* showOverlay= */ false);
        return true;
      }
    }
    return false;
  }

  private boolean selectPreviousOrNext(
      EventId eventId, AnnounceType announceType, boolean isNext, boolean showOverlay) {
    applyPendingSwitch();
    List<Object> entries = rotorEntries();
    int size = entries.size();
    if (size == 0) {
      return false;
    }

    // If the current settings is not valid, the index (-1) will fall-back to 0 or size - 1
    // depending on isNext
    int index = currentRotorIndex(entries);
    if (isNext) {
      index = index + 1 >= size || index < 0 ? 0 : index + 1;
    } else {
      index = index - 1 < 0 ? size - 1 : index - 1;
    }
    pipeline.returnFeedback(
        eventId,
        Feedback.sound(isNext ? R.raw.next_reading_control : R.raw.previous_reading_control));
    selectRotorEntry(eventId, entries.get(index), announceType, showOverlay);
    return true;
  }

  /**
   * Selects the first reading control of the list that next and previous reading control go
   * through, and announces it as they do. For selecting the setting via gesture.
   */
  public void selectFirstSetting(EventId eventId, AnnounceType announceType) {
    applyPendingSwitch();
    @Nullable Object entry = firstRotorEntry();
    if (entry == null) {
      return;
    }
    pipeline.returnFeedback(eventId, Feedback.sound(R.raw.previous_reading_control));
    selectRotorEntry(eventId, entry, announceType, /* showOverlay= */ true);
    analytics.onSelectorEvent();
  }

  /** The first of the reading controls that gestures move through, or null if there are none. */
  @VisibleForTesting
  @Nullable Object firstRotorEntry() {
    List<Object> entries = rotorEntries();
    return entries.isEmpty() ? null : entries.get(0);
  }

  private void selectRotorEntry(
      EventId eventId, Object entry, AnnounceType announceType, boolean showOverlay) {
    if (entry instanceof Setting setting) {
      setCurrentSetting(eventId, setting, announceType, showOverlay);
    } else {
      selectScriptControl(eventId, (ScriptReadingControl) entry, announceType, showOverlay);
    }
  }

  /**
   * Selects the next reading control after the current one whose name starts with {@code letter},
   * in the order of the reading controls, as a letter written by hand does. Writing the same letter
   * again moves on to the next one. Returns the name of the reading control, or null if no
   * available reading control starts with the letter.
   */
  public @Nullable String selectSettingStartingWith(EventId eventId, String letter) {
    String wanted = foldForLetter(letter);
    if (wanted.isEmpty()) {
      return null;
    }
    List<Object> entries = rotorEntries();
    int size = entries.size();
    int current = currentRotorIndex(entries);
    // A control given this letter comes first; several with the same letter take turns.
    if (wanted.length() == 1) {
      char letterWanted = Character.toUpperCase(wanted.charAt(0));
      for (int step = 1; step <= size; step++) {
        int index = Math.floorMod(current + step, size);
        if (!(entries.get(index) instanceof Setting setting)) {
          continue;
        }
        Character assigned = ReadingControlLetters.letterOf(prefs, setting);
        if (assigned == null || assigned != letterWanted) {
          continue;
        }
        pipeline.returnFeedback(eventId, Feedback.sound(R.raw.next_reading_control));
        setCurrentSetting(eventId, setting, AnnounceType.DESCRIPTION_AND_HINT, false);
        return getSettingActionDescriptionAndHint(setting, EVENT_ID_UNTRACKED).description;
      }
    }
    // Otherwise, the next control whose name starts with it.
    for (int step = 1; step <= size; step++) {
      int index = Math.floorMod(current + step, size);
      Object entry = entries.get(index);
      String name =
          entry instanceof Setting setting
              ? getSettingActionDescriptionAndHint(setting, EVENT_ID_UNTRACKED).description
              : ((ScriptReadingControl) entry).getTitle();
      if (name == null || !foldForLetter(name).startsWith(wanted)) {
        continue;
      }
      pipeline.returnFeedback(eventId, Feedback.sound(R.raw.next_reading_control));
      if (entry instanceof Setting setting) {
        setCurrentSetting(eventId, setting, AnnounceType.DESCRIPTION_AND_HINT, false);
      } else {
        selectScriptControl(
            eventId,
            (ScriptReadingControl) entry,
            AnnounceType.DESCRIPTION_AND_HINT,
            /* showOverlay= */ false);
      }
      return name;
    }
    return null;
  }

  /** The custom reading controls, in or out of the list, and the reading controls of scripts. */
  private List<ScriptReadingControl> dynamicControls() {
    List<ScriptReadingControl> controls = new ArrayList<>(customControls());
    controls.addAll(Scripts.readingControls());
    return controls;
  }

  private List<ScriptReadingControl> customControls() {
    return CustomReadingControls.controls(
        context,
        prefs,
        text ->
            announceSetting(
                EVENT_ID_UNTRACKED, text, context.getString(R.string.ai_actions_hint)));
  }

  /**
   * The reading controls gestures move through: each is a {@link Setting} or a {@link
   * ScriptReadingControl}. Custom reading controls and the controls of scripts that list actions
   * take their places in the list, the latter only for items they have actions for. The other
   * controls of scripts come last.
   */
  private List<Object> rotorEntries() {
    @Nullable AccessibilityNodeInfoCompat node =
        accessibilityFocusMonitor.getAccessibilityFocus(false);
    @Nullable List<Setting> inList = listInUseSettings(node);
    if (inList != null && !inList.isEmpty()) {
      return new ArrayList<>(inList);
    }
    List<Setting> settings = getFilteredSettings(node);
    List<ScriptReadingControl> custom = new ArrayList<>(customControls());
    List<ScriptReadingControl> scriptLast = new ArrayList<>();
    for (ScriptReadingControl control : Scripts.readingControls()) {
      if (!control.getListsActions()) {
        scriptLast.add(control);
      } else if (FeatureSupport.doesServiceHandleDoubleTap()
          && prefs.getBoolean(control.getKey(), true)
          && control.isAvailableFor(node)) {
        // Listed on the Reading controls screen, where they can be turned off and moved.
        custom.add(control);
      }
    }
    List<Object> entries = new ArrayList<>();
    if (custom.isEmpty()) {
      entries.addAll(settings);
    } else {
      Map<String, Object> byKey = new HashMap<>();
      for (Setting setting : settings) {
        byKey.put(context.getString(setting.prefKeyResId), setting);
      }
      List<String> defaults = new ArrayList<>(defaultOrderKeys(context));
      for (ScriptReadingControl control : custom) {
        defaults.add(control.getKey());
        if (prefs.getBoolean(control.getKey(), true)) {
          byKey.put(control.getKey(), control);
        }
      }
      for (String key : ItemOrder.ordered(prefs, ItemOrder.READING_CONTROLS_KEY, defaults)) {
        @Nullable Object entry = byKey.get(key);
        if (entry != null) {
          entries.add(entry);
        }
      }
    }
    entries.addAll(scriptLast);
    return entries;
  }

  /** The index in {@code entries} of the selected reading control, or -1. */
  private int currentRotorIndex(List<Object> entries) {
    @Nullable ScriptReadingControl current =
        scriptControlKey == null ? null : currentScriptControl(dynamicControls());
    Setting setting = getCurrentSetting(context, prefs);
    for (int i = 0; i < entries.size(); i++) {
      Object entry = entries.get(i);
      if (current != null
          ? entry instanceof ScriptReadingControl control
              && control.getKey().equals(current.getKey())
          : entry == setting) {
        return i;
      }
    }
    return -1;
  }

  /** Text in lower case without accents, so that a written "e" finds "É". */
  private static String foldForLetter(CharSequence text) {
    String decomposed = Normalizer.normalize(text.toString().trim(), Normalizer.Form.NFD);
    return decomposed.replaceAll("\\p{M}+", "").toLowerCase(Locale.getDefault());
  }

  private @Nullable ScriptReadingControl currentScriptControl(
      List<ScriptReadingControl> controls) {
    if (scriptControlKey == null) {
      return null;
    }
    for (ScriptReadingControl control : controls) {
      if (control.getKey().equals(scriptControlKey)) {
        return control;
      }
    }
    scriptControlKey = null;
    return null;
  }

  private void selectScriptControl(
      EventId eventId,
      ScriptReadingControl control,
      AnnounceType announceType,
      boolean showOverlay) {
    doubleTapArmed = control.getActivates() && announceType != AnnounceType.SILENCE;
    requestServiceHandlesDoubleTap(EVENT_ID_UNTRACKED, doubleTapArmed);
    scriptControlKey = control.getKey();
    chosenScriptAction = null;
    if (announceType == AnnounceType.DESCRIPTION) {
      announceSetting(eventId, control.announcement(), null);
    } else if (announceType == AnnounceType.DESCRIPTION_AND_HINT) {
      announceSetting(
          eventId,
          control.announcement(),
          control.getActivates()
              ? context.getString(R.string.ai_actions_hint)
              : getAdjustSelectedSettingGestures());
    }
    if (showOverlay
        && !(actorState.getDimScreen().isDimmingEnabled()
            && !actorState.getDimScreen().isInstructionDisplayed())) {
      showQuickMenuOverlay(eventId, control.getTitle());
    }
  }

  /**
   * Selects the first setting from {@link #getFilteredSettings()} if trying to use an unavailable
   * setting.
   */
  private void selectFirstAvailableSetting() {
    @Nullable AccessibilityNodeInfoCompat node =
        accessibilityFocusMonitor.getAccessibilityFocus(false);
    @Nullable List<Setting> inList = listInUseSettings(node);
    if (inList != null && !inList.isEmpty()) {
      applyPendingSwitch();
      setCurrentSetting(
          EVENT_ID_UNTRACKED,
          firstAutomaticSetting(inList),
          AnnounceType.SILENCE,
          /* showOverlay= */ false);
      return;
    }
    List<Setting> settings = getFilteredSettings(node);
    if (!settings.isEmpty()) {
      selectSetting(firstAutomaticSetting(settings), AnnounceType.SILENCE, false);
    } else {
      requestServiceHandlesDoubleTap(EVENT_ID_UNTRACKED, false);
      resetSelectedSetting(context);
    }
  }

  /**
   * Returns the first of {@code settings} to select automatically. Table navigation is at the top
   * of the list, and is selected automatically only with Switch to table navigation in tables on.
   */
  private Setting firstAutomaticSetting(List<Setting> settings) {
    if (!RowColumnGranularity.autoEnterEnabled(context)) {
      for (Setting setting : settings) {
        if (!isTableNavigation(setting)) {
          return setting;
        }
      }
    }
    return settings.get(0);
  }

  private static boolean isTableNavigation(Setting setting) {
    return setting == Setting.GRANULARITY_ROW_COLUMN
        || setting == Setting.GRANULARITY_ROW
        || setting == Setting.GRANULARITY_COLUMN;
  }

  /**
   * Restores the cached setting, or switches to the first allowed item if the cached setting is
   * rejected.
   */
  private void restoreSetting() {
    if (settingToRestore != null && canRestore(settingToRestore)) {
      setCurrentSetting(
          EVENT_ID_UNTRACKED,
          settingToRestore,
          /* announceType= */ AnnounceType.SILENCE,
          /* showOverlay= */ false);
    } else {
      selectFirstAvailableSetting();
    }

    // Clear the cache setting.
    settingToRestore = null;
  }

  /** Returns whether {@code setting}, replaced automatically, can be current again. */
  private boolean canRestore(Setting setting) {
    ReadingControlLists.@Nullable ControlList inUse = ReadingControlLists.inUse(prefs);
    boolean inListInUse =
        inUse != null && inUse.getControls().contains(context.getString(setting.prefKeyResId));
    return setting == settingFromReadingControlList || inListInUse
        ? !hiddenSettings.contains(setting) && availableHere(setting, /* node= */ null)
        : allowedSetting(setting);
  }

  /** Selects setting silently. For selecting setting automatically. */
  public boolean selectSettingSilently(@Nullable Setting setting) {
    return selectSetting(
        setting, /* announceType= */ AnnounceType.SILENCE, /* showOverlay= */ false);
  }

  /** Selects setting and announces selected setting. For selecting setting via voice-shortcut. */
  public boolean selectSetting(@Nullable Setting setting) {
    return selectSetting(
        setting, /* announceType= */ AnnounceType.DESCRIPTION_AND_HINT, /* showOverlay= */ true);
  }

  /** Selects setting and announces selected setting. For selecting setting via voice-shortcut. */
  public boolean selectSetting(@Nullable Setting setting, boolean showOverlay) {
    return selectSetting(
        setting, /* announceType= */ AnnounceType.DESCRIPTION_AND_HINT, showOverlay);
  }

  /** Selects setting and announces selected setting. For selecting setting via voice-shortcut. */
  private boolean selectSetting(
      @Nullable Setting setting, AnnounceType announceType, boolean showOverlay) {
    if (setting == null || !allowedSetting(setting)) {
      return false;
    }
    applyPendingSwitch();

    setCurrentSetting(EVENT_ID_UNTRACKED, setting, announceType, showOverlay);
    return true;
  }

  /** Returns whether the setting is in selector preferences. */
  public boolean validSetting(Setting setting) {
    return SELECTOR_SETTINGS.contains(setting);
  }

  /** Returns whether the {@link Setting} is available or not. */
  private boolean allowedSetting(Setting setting) {
    return allowedSetting(setting, /* node= */ null);
  }

  /** Returns whether the {@link Setting} is available or not. */
  private boolean allowedSetting(Setting setting, @Nullable AccessibilityNodeInfoCompat node) {
    return allowedSetting(setting, node, /* availability= */ null);
  }

  private boolean allowedSetting(
      Setting setting,
      @Nullable AccessibilityNodeInfoCompat node,
      @Nullable NodeAvailability availability) {
    String preferenceKey = context.getString(setting.prefKeyResId);

    // Check if the SwitchPreference is on for this setting.
    if (!prefs.getBoolean(
        preferenceKey, context.getResources().getBoolean(setting.defaultValueResId))) {
      return false;
    }
    return availableHere(setting, node, availability);
  }

  /** Returns whether {@code setting} can be used now, whether or not the main list includes it. */
  private boolean availableHere(Setting setting, @Nullable AccessibilityNodeInfoCompat node) {
    return availableHere(setting, node, /* availability= */ null);
  }

  /** Per-pass memoization of node checks so one rotor build does not repeat binder walks. */
  private final class NodeAvailability {
    private final @Nullable AccessibilityNodeInfoCompat node;
    private @Nullable Boolean hasTableContent;
    private @Nullable Boolean hasWebContent;
    private boolean editingNodeChecked;
    private @Nullable AccessibilityNodeInfoCompat editingNode;

    NodeAvailability(@Nullable AccessibilityNodeInfoCompat node) {
      this.node = node;
    }

    boolean hasTableContent() {
      if (hasTableContent == null) {
        hasTableContent = actorState.getDirectionNavigation().hasNavigableTableContent(node);
      }
      return hasTableContent;
    }

    boolean hasWebContent() {
      if (hasWebContent == null) {
        hasWebContent = WebInterfaceUtils.hasNavigableWebContent(node);
      }
      return hasWebContent;
    }

    @Nullable AccessibilityNodeInfoCompat editingNode() {
      if (!editingNodeChecked) {
        editingNodeChecked = true;
        editingNode = accessibilityFocusMonitor.getNodeForEditingActions(node);
      }
      return editingNode;
    }
  }

  private boolean availableHere(
      Setting setting,
      @Nullable AccessibilityNodeInfoCompat node,
      @Nullable NodeAvailability availability) {
    switch (setting) {
      case LANGUAGE -> {
        return actorState.getLanguageState().allowSelectLanguage();
      }
      case AUDIO_FOCUS -> {
        // Audio focus is supported in all platforms.
        return true;
      }
      case GESTURE_PROFILE -> {
        return GestureProfiles.hasProfiles();
      }
      case SCROLLING_SEQUENTIAL -> {
        return true;
      }
      case EMOJI,
          KEYBOARD_ECHO_ON_SCREEN,
          KEYBOARD_ECHO_PHYSICAL,
          KEYBOARD_ECHO_BRAILLE_KEYBOARD,
          KEYBOARD_ECHO_BRAILLE_DISPLAY,
          KEYBOARD_ECHO_HANDWRITING_KEYBOARD -> {
        return true;
      }
      case CHANGE_ACCESSIBILITY_VOLUME -> {
        return FeatureSupport.hasAccessibilityAudioStream(context);
      }
      case CHANGE_BRIGHTNESS -> {
        return true;
      }
      case CHANGE_TOUCH_FOCUS_LATENCY -> {
        return true;
      }
      case CHANGE_TYPING_FOCUS_LATENCY -> {
        return true;
      }
      case CHANGE_LIFT_TO_ACTIVATE -> {
        return true;
      }
      case WRAP_AROUND -> {
        return true;
      }
      case TABLET_HELD_UP_FACES_AWAY -> {
        return true;
      }
      case LIVE_RECOGNITION -> {
        return LiveRecognition.isSupported(context) && FeatureSupport.doesServiceHandleDoubleTap();
      }
      case PLACE_MARKERS -> {
        // Markers hold the text of items in apps, which isn't read while the device is locked.
        return placeMarkers != null && !ScreenMonitor.isDeviceLocked(context);
      }
      case AI_ACTIONS -> {
        return FeatureSupport.doesServiceHandleDoubleTap()
            && !AiActions.available(context).isEmpty();
      }
      case TEXT_ENTITIES -> {
        return FeatureSupport.doesServiceHandleDoubleTap()
            && !TextEntityMenu.included(context).isEmpty();
      }
      case WORD_SUGGESTIONS -> {
        // While a word is typed with the SandFly keyboard, with Word suggestions on.
        return FeatureSupport.doesServiceHandleDoubleTap()
            && SandFlyKeyboardHost.hasWordSuggestions();
      }
      case CLIPBOARD_HISTORY -> {
        // The history can hold private text.
        if (!FeatureSupport.doesServiceHandleDoubleTap() || ScreenMonitor.isDeviceLocked(context)) {
          return false;
        }
        if (availability != null) {
          AccessibilityNodeInfoCompat editingNode = availability.editingNode();
          return editingNode != null && editingNode.isEditable();
        }
        return clipboardHistorySetting.isNodeSupportSetting(context, node);
      }
      case ACTIONS -> {
        Optional<ContextualSetting> actions = findContextualSetting(ACTIONS);
        if (actions.isEmpty()) {
          return false;
        }

        if (node == null && availability == null) {
          node = accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
        }
        return actions.get().isNodeSupportSetting(context, node);
      }
      case GRANULARITY_LINES -> {
        // TODO: As the text selection for line granularity movement does not work,
        // we mask off the LINE granularity temporarily.
        return FeatureSupport.supportInputConnectionByA11yService()
            || !actorState.getDirectionNavigation().isSelectionModeActive();
      }
      case GRANULARITY_SENTENCES -> {
        // Moving by sentence does not extend a selection.
        return !actorState.getDirectionNavigation().isSelectionModeActive();
      }
      case GRANULARITY_LINKS, GRANULARITY_CONTROLS -> {
        if (!prefs.getBoolean(
            context.getString(R.string.pref_selector_links_controls_web_only_key),
            context.getResources().getBoolean(R.bool.pref_selector_links_controls_web_only_default))) {
          return true;
        }
        if (availability != null) {
          return availability.hasWebContent();
        }
        if (node == null) {
          node = accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
        }
        return WebInterfaceUtils.hasNavigableWebContent(node);
      }
      case GRANULARITY_ROW_COLUMN -> {
        return FeatureFlagReader.enableRowAndColumnOneGranularity(context)
            && (availability != null
                ? availability.hasTableContent()
                : actorState.getDirectionNavigation().hasNavigableTableContent());
      }
      case GRANULARITY_ROW, GRANULARITY_COLUMN -> {
        return FeatureFlagReader.enableRowColumnTwoGranularities(context)
            && (availability != null
                ? availability.hasTableContent()
                : actorState.getDirectionNavigation().hasNavigableTableContent());
      }
      case GRANULARITY_WEB_LANDMARKS,
          GRANULARITY_WEB_BUTTONS,
          GRANULARITY_WEB_CHECKBOXES,
          GRANULARITY_WEB_EDITFIELDS,
          GRANULARITY_WEB_FOCUSABLES,
          GRANULARITY_WEB_H1,
          GRANULARITY_WEB_H2,
          GRANULARITY_WEB_H3,
          GRANULARITY_WEB_H4,
          GRANULARITY_WEB_H5,
          GRANULARITY_WEB_H6,
          GRANULARITY_WEB_GRAPHICS,
          GRANULARITY_WEB_LISTS,
          GRANULARITY_WEB_LISTITEMS,
          GRANULARITY_WEB_TABLES,
          GRANULARITY_WEB_COMBOBOXES,
          GRANULARITY_WEB_VISITED_LINKS,
          GRANULARITY_WEB_UNVISITED_LINKS,
          GRANULARITY_WEB_RADIOS -> {
        return true;
      }
      case ADJUSTABLE_WIDGET -> {
        Optional<ContextualSetting> adjustableWidget = findContextualSetting(ADJUSTABLE_WIDGET);
        if (adjustableWidget.isEmpty()) {
          return false;
        }

        if (node == null && availability == null) {
          node = accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
        }
        return adjustableWidget.get().isNodeSupportSetting(context, node);
      }
      case GRANULARITY_TYPO -> {
        if (availability != null && node != null) {
          return availability.editingNode() != null;
        }
        Optional<ContextualSetting> typoGranularity = findContextualSetting(GRANULARITY_TYPO);
        if (typoGranularity.isEmpty()) {
          return false;
        }
        return typoGranularity.get().isNodeSupportSetting(context, node);
      }
      default -> {
        return true;
      }
    }
  }

  /**
   * The reading controls of the reading control list in use that can be used now, in the list's
   * order, or null while the main list is in use.
   */
  private @Nullable List<Setting> listInUseSettings(@Nullable AccessibilityNodeInfoCompat node) {
    ReadingControlLists.@Nullable ControlList inUse = ReadingControlLists.inUse(prefs);
    if (inUse == null) {
      return null;
    }
    NodeAvailability availability = new NodeAvailability(node);
    Map<String, Setting> byKey = new HashMap<>();
    for (Setting setting : SELECTOR_SETTINGS) {
      byKey.put(context.getString(setting.prefKeyResId), setting);
    }
    List<Setting> settings = new ArrayList<>();
    // In the list's own order, or the main list's for a list never ordered in settings.
    @Nullable List<String> keys = ReadingControlLists.controls(context, prefs, inUse.getId());
    for (String key : keys != null ? keys : inUse.getControls()) {
      @Nullable Setting setting = byKey.get(key);
      if (setting != null
          && !settings.contains(setting)
          && !hiddenSettings.contains(setting)
          && availableHere(setting, node, availability)) {
        settings.add(setting);
      }
    }
    return settings;
  }

  /**
   * Changes the reading control list that next and previous reading control go through to the next
   * or previous one, with Reading controls first, and says its name. When the selected reading
   * control is not in the new list, the list's first one is selected and its name said too.
   */
  public void changeReadingControlList(EventId eventId, boolean isNext) {
    applyPendingSwitch();
    String displayText;
    if (ReadingControlLists.read(prefs).isEmpty()) {
      displayText = context.getString(R.string.no_reading_control_lists);
    } else {
      ReadingControlLists.setInUse(prefs, ReadingControlLists.adjacentId(prefs, isNext));
      ReadingControlLists.@Nullable ControlList inUse = ReadingControlLists.inUse(prefs);
      displayText =
          inUse != null
              ? inUse.getName()
              : context.getString(R.string.title_pref_category_selector_menu);
      List<Object> entries = rotorEntries();
      if (!entries.isEmpty() && currentRotorIndex(entries) < 0) {
        Object first = entries.get(0);
        if (first instanceof Setting) {
          List<Setting> settings = new ArrayList<>();
          for (Object entry : entries) {
            if (entry instanceof Setting setting) {
              settings.add(setting);
            }
          }
          first = firstAutomaticSetting(settings);
        }
        CharSequence controlName;
        if (first instanceof Setting setting) {
          setCurrentSetting(eventId, setting, AnnounceType.SILENCE, /* showOverlay= */ false);
          controlName = getSettingActionDescriptionAndHint(setting, EVENT_ID_UNTRACKED).description;
        } else {
          ScriptReadingControl control = (ScriptReadingControl) first;
          selectScriptControl(eventId, control, AnnounceType.SILENCE, /* showOverlay= */ false);
          controlName = control.getTitle();
        }
        if (!TextUtils.isEmpty(controlName)) {
          displayText =
              context.getString(R.string.reading_control_list_changed, displayText, controlName);
        }
      }
      pipeline.returnFeedback(
          eventId,
          Feedback.sound(isNext ? R.raw.next_reading_control : R.raw.previous_reading_control));
    }
    announceSetting(eventId, displayText, /* hint= */ null);
    showQuickMenuActionOverlay(eventId, displayText);
  }

  /** Returns {@code true} if the reading control contains the {@code setting}. */
  public boolean isSettingAvailable(Setting setting) {
    return getFilteredSettings().contains(setting);
  }

  /**
   * Returns {@code true} if {@code setting} is in the reading control list in use, or the main
   * list while no other is in use, and not hidden on this device, whatever the focused node.
   */
  public boolean isSettingInList(Setting setting) {
    if (hiddenSettings.contains(setting)) {
      return false;
    }
    String key = context.getString(setting.prefKeyResId);
    ReadingControlLists.@Nullable ControlList inUse = ReadingControlLists.inUse(prefs);
    if (inUse != null) {
      return inUse.getControls().contains(key);
    }
    return prefs.getBoolean(key, context.getResources().getBoolean(setting.defaultValueResId));
  }

  /**
   * Filter settings based on device and the focused node. Filter out the settings turned off by
   * users in selector preferences. Each call reads the focused node.
   */
  public ImmutableList<Setting> getFilteredSettings() {
    return getFilteredSettings(accessibilityFocusMonitor.getAccessibilityFocus(false));
  }

  private ImmutableList<Setting> getFilteredSettings(@Nullable AccessibilityNodeInfoCompat node) {
    ImmutableList.Builder<Setting> filteredSettingsBuilder = ImmutableList.builder();
    NodeAvailability availability = new NodeAvailability(node);

    for (Setting setting : orderedSettings()) {
      if (hiddenSettings.contains(setting)) {
        continue;
      }
      if (allowedSetting(setting, node, availability)) {
        filteredSettingsBuilder.add(setting);
      }
    }
    return filteredSettingsBuilder.build();
  }

  @Nullable private String orderedSettingsSource;
  private ImmutableList<Setting> orderedSettings = SELECTOR_SETTINGS;

  /** Returns every reading control in the order the user gave them in Reading controls. */
  private ImmutableList<Setting> orderedSettings() {
    String saved = prefs.getString(ItemOrder.READING_CONTROLS_KEY, null);
    if (saved == null) {
      return SELECTOR_SETTINGS;
    }
    if (!saved.equals(orderedSettingsSource)) {
      orderedSettings = orderSettings(context, ItemOrder.stored(saved));
      orderedSettingsSource = saved;
    }
    return orderedSettings;
  }

  /** Returns {@link #SELECTOR_SETTINGS} in the order of the setting keys in {@code keys}. */
  public static ImmutableList<Setting> orderSettings(Context context, List<String> keys) {
    Map<String, Setting> byKey = new HashMap<>();
    List<String> defaults = new ArrayList<>();
    for (Setting setting : SELECTOR_SETTINGS) {
      String key = context.getString(setting.prefKeyResId);
      byKey.put(key, setting);
      defaults.add(key);
    }
    ImmutableList.Builder<Setting> builder = ImmutableList.builder();
    for (String key : ItemOrder.ordered(keys, defaults)) {
      builder.add(byKey.get(key));
    }
    return builder.build();
  }

  /** Returns the setting key of each reading control, in the default order. */
  public static List<String> defaultOrderKeys(Context context) {
    List<String> keys = new ArrayList<>();
    for (Setting setting : SELECTOR_SETTINGS) {
      keys.add(context.getString(setting.prefKeyResId));
    }
    return keys;
  }

  /** Announces the quick menu item or action, and the usage hint. */
  private void announceSetting(
      EventId eventId, @Nullable CharSequence announcement, @Nullable String hint) {
    announceSetting(eventId, announcement, hint, SpeechController.QUEUE_MODE_INTERRUPT);
  }

  private void announceSetting(
      EventId eventId,
      @Nullable CharSequence announcement,
      @Nullable String hint,
      int queueMode) {
    if (!TextUtils.isEmpty(announcement)) {
      if (!TextUtils.isEmpty(hint)) {
        pipeline.returnFeedback(
            eventId, ProcessorAccessibilityHints.selectorEventToHint(hint, context, compositor));
      }
      pipeline.returnFeedback(
          eventId,
          Feedback.speech(
              announcement,
              SpeakOptions.create()
                  .setQueueMode(queueMode)
                  .setFlags(
                      FeedbackItem.FLAG_NO_HISTORY
                          | FeedbackItem.FLAG_FORCE_FEEDBACK_ALL
                          | FeedbackItem.FLAG_SKIP_DUPLICATE)));
      selectorEventNotifier.onSelectorSettingAnnounced(announcement);
    }
  }

  /**
   * Returns the usage hint for choosing another reading control, for when the selected one can't
   * be used: a line for each action with its gesture, such as "Next reading control: Swipe down
   * then up".
   */
  @NonNull
  private String getSelectSettingGestures() {
    return actionLines(
        R.string.shortcut_value_select_previous_setting,
        R.string.shortcut_value_select_next_setting);
  }

  /**
   * Returns the usage hint when selecting or changing a setting: a line for each action with its
   * gesture, such as "Move reading control down or forward: Swipe down".
   */
  private String getAdjustSelectedSettingGestures() {
    if (adjustingByCommand) {
      // The command ran without selecting the reading control, so its gestures don't apply.
      return "";
    }
    return actionLines(
        R.string.shortcut_value_selected_setting_previous_action,
        R.string.shortcut_value_selected_setting_next_action);
  }

  /**
   * Returns a line for each of two gesture actions, named from translated action titles and
   * gesture names, or the gesture settings for an action with no gesture.
   */
  private String actionLines(@StringRes int firstAction, @StringRes int secondAction) {
    return GestureHints.actionLine(context, gestureMapping, firstAction)
        + "\n"
        + GestureHints.actionLine(context, gestureMapping, secondAction);
  }

  /**
   * Returns the usage hint when selecting a typo granularity like "swipe up or swipe down to start
   * spell check"
   */
  private String getNavigateTypoGestures() {
    String adjustSelectedSettingsGestureNames = getAdjustSelectedSettingGestureNames();
    if (adjustSelectedSettingsGestureNames.isEmpty()) {
      // There is no gesture to navigate typo.
      return context.getString(R.string.no_navigate_typo_gesture);
    }
    return context.getString(R.string.adjust_typo_hint, adjustSelectedSettingsGestureNames);
  }

  /**
   * Returns the usage hint when selected setting is a granularity, like "swipe up or swipe down to
   * read by word."
   */
  private String getAdjustSelectedGranularityGestures(Granularity granularity) {
    String cursorGranularity =
        (granularity.setting == Setting.GRANULARITY_DEFAULT)
            ? context.getString(R.string.title_granularity_default)
            : context.getString(granularity.cursorGranularity.resourceId);
    // Screen-search has additional hint tell user the search keyword.
    if (granularity.setting == GRANULARITY_SEARCH) {
      CharSequence keyword = actorState.getSearchState().getLastKeyword();
      if (TextUtils.isEmpty(keyword)) {
        return gestureMapping.screenSearchNoKeywordHint().toString();
      }
      CharSequence keywordHint =
          keyword.length() < 15
              ? context.getString(R.string.screen_search_keyword_hint, keyword)
              : context.getString(R.string.screen_search_keyword_hint, keyword.subSequence(0, 15));
      return keywordHint
          + CompositorUtils.getSeparator()
          + getAdjustSelectedGranularityGestures(cursorGranularity);
    }
    return getAdjustSelectedGranularityGestures(cursorGranularity);
  }

  private String getAdjustSelectedGranularityGestures(String cursorGranularity) {
    String adjustSelectedSettingsGestureNames = getAdjustSelectedSettingGestureNames();
    if (adjustSelectedSettingsGestureNames.isEmpty()) {
      // There is no gesture to read by selected granularity.
      return context.getString(
          R.string.no_adjust_setting_gesture,
          Ascii.toLowerCase(context.getString(R.string.shortcut_selected_setting_next_action)));
    }
    return context.getString(
        R.string.adjust_granularity_hint,
        adjustSelectedSettingsGestureNames,
        Ascii.toLowerCase(cursorGranularity));
  }

  @NonNull
  private String getAdjustSelectedSettingGestureNames() {
    String adjustSelectedSettingGestureNames = cachedAdjustSelectedSettingGestureNames;
    if (adjustSelectedSettingGestureNames == null) {
      List<String> rawNames =
          gestureMapping.getGestureTextsFromActionKeys(
              context.getString(R.string.shortcut_value_selected_setting_previous_action),
              context.getString(R.string.shortcut_value_selected_setting_next_action));
      if (rawNames.isEmpty()) {
        adjustSelectedSettingGestureNames = "";
      } else if (rawNames.size() == 1) {
        adjustSelectedSettingGestureNames = Ascii.toLowerCase(rawNames.get(0));
      } else {
        adjustSelectedSettingGestureNames =
            context.getString(
                R.string.gesture_1_or_2,
                Ascii.toLowerCase(rawNames.get(0)),
                Ascii.toLowerCase(rawNames.get(1)));
      }
      cachedAdjustSelectedSettingGestureNames = adjustSelectedSettingGestureNames;
    }
    return adjustSelectedSettingGestureNames;
  }

  /**
   * Changes the value of the selected reading control, as {@link #adjustSelectedSetting(EventId,
   * boolean)} does, for a swipe: a value such as a slider's goes up when {@code swipeIncreases} is
   * true and down when it is false. Null leaves it to {@code isNext}.
   */
  public void adjustSelectedSetting(
      EventId eventId, boolean isNext, @Nullable Boolean swipeIncreases) {
    @Nullable Boolean previous = this.swipeIncreases;
    this.swipeIncreases = swipeIncreases;
    try {
      adjustSelectedSetting(eventId, isNext);
    } finally {
      this.swipeIncreases = previous;
    }
  }

  /**
   * Whether adjusting a reading control with {@code isNext} increases a value, such as a slider's or
   * Speech rate's, or scrolls forward with the Scroll reading control.
   */
  private boolean increases(boolean isNext) {
    return SwipeValueDirection.commandIncreases(isNext, swipeIncreases);
  }

  /** Change the value of the selected setting or scroll forward/backard of the seeker. */
  public void adjustSelectedSetting(EventId eventId, boolean isNext) {
    applyPendingSwitch();
    @Nullable ScriptReadingControl scriptControl = currentScriptControl(dynamicControls());
    if (scriptControl != null && scriptControl.getListsActions()) {
      adjustValues(eventId, () -> changeScriptAction(eventId, scriptControl, isNext));
      return;
    }
    if (scriptControl != null) {
      adjustValues(eventId, () -> scriptControl.adjust(isNext));
      if (scriptControl.getActivates()) {
        doubleTapArmed = true;
        requestServiceHandlesDoubleTap(eventId, true);
      }
      return;
    }
    Setting currentSetting = getCurrentSetting(context, prefs);
    if (isContextualSetting(currentSetting)
        && !keepsChosenActions(currentSetting)
        && !accessibilityFocusMonitor.hasAccessibilityFocus(/* useInputFocusIfEmpty= */ false)) {
      restoreSetting();
      currentSetting = getCurrentSetting(context, prefs);
    }
    if (!ACTIONS.equals(currentSetting)) {
      // Log for ACTION is counted when double-tapping.
      analytics.onSelectorActionEvent(currentSetting);
    }

    adjustSetting(eventId, currentSetting, isNext);
  }

  /** Changes the value of {@code setting}, which need not be the selected reading control. */
  public void adjustSettingByCommand(EventId eventId, Setting setting, boolean isNext) {
    adjustingByCommand = true;
    try {
      adjustSetting(eventId, setting, isNext);
    } finally {
      adjustingByCommand = false;
    }
  }

  private void adjustSetting(EventId eventId, Setting currentSetting, boolean isNext) {
    adjustValues(eventId, () -> adjustSettingValue(eventId, currentSetting, isNext));
  }

  /**
   * Whether the values of a reading control go around from the last to the first and back: Wrap
   * around in reading controls, which follows Wrap around until it is set.
   */
  public static boolean wrapsReadingControlValues(SharedPreferences prefs, Resources res) {
    String key = res.getString(R.string.pref_wrap_around_reading_controls_key);
    if (prefs.contains(key)) {
      return prefs.getBoolean(key, true);
    }
    return SharedPreferencesUtils.getBooleanPref(
        prefs, res, R.string.pref_wrap_around_key, R.bool.pref_wrap_around_default);
  }

  /**
   * Runs {@code adjust}, which changes a reading control's value. With Wrap around in reading
   * controls off, a list of values stops at its first and last value, where the value is said again
   * with the end sound.
   */
  private void adjustValues(EventId eventId, Runnable adjust) {
    if (ValueSteps.run(wrapsReadingControlValues(prefs, context.getResources()), adjust)) {
      pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
    }
  }

  private void adjustSettingValue(EventId eventId, Setting currentSetting, boolean isNext) {
    switch (currentSetting) {
      case LIVE_RECOGNITION -> {
        doubleTapArmed = true;
        requestServiceHandlesDoubleTap(eventId, true);
        announceSetting(eventId, LiveRecognition.step(context, isNext),
            context.getString(R.string.live_recognition_hint));
        return;
      }
      case AI_ACTIONS -> {
        AiActions.Action action = AiActions.step(context, isNext);
        if (action == null) {
          return;
        }
        doubleTapArmed = true;
        requestServiceHandlesDoubleTap(eventId, true);
        announceSetting(eventId, action.getLabel(), context.getString(R.string.ai_actions_hint));
        return;
      }
      case TEXT_ENTITIES -> {
        changeTextEntity(eventId, isNext);
        return;
      }
      case CLIPBOARD_HISTORY -> {
        changeClipboardEntry(eventId, isNext);
        return;
      }
      case WORD_SUGGESTIONS -> {
        changeWordSuggestion(eventId, isNext);
        return;
      }
      case SPEECH_RATE -> {
        changeSpeechRate(eventId, increases(isNext));
        return;
      }
      case LANGUAGE -> {
        changeLanguage(eventId, isNext);
        return;
      }
      case VERBOSITY -> {
        // The verbosity presets were removed; the setting is never shown.
        return;
      }
      case PUNCTUATION -> {
        cycleSpeakPunctuationVerbosity(eventId, SandFlyAnalytics.TYPE_SELECTOR, isNext);
        return;
      }
      case EMOJI -> {
        cycleEmojiSpeech(eventId, isNext);
        return;
      }
      case KEYBOARD_ECHO_ON_SCREEN,
          KEYBOARD_ECHO_PHYSICAL,
          KEYBOARD_ECHO_BRAILLE_KEYBOARD,
          KEYBOARD_ECHO_BRAILLE_DISPLAY,
          KEYBOARD_ECHO_HANDWRITING_KEYBOARD -> {
        cycleKeyboardEcho(eventId, keyboardEchoInput(currentSetting), isNext);
        return;
      }
      case FORMATTING -> {
        toggleTextFormatting(eventId);
        return;
      }
      case HIDE_SCREEN -> {
        showOrHideScreen(eventId);
        return;
      }
      case AUDIO_FOCUS -> {
        switchOnOrOffAudioDucking(eventId);
        return;
      }
      case SCROLLING_SEQUENTIAL -> {
        scrollForwardBackward(eventId, /* forward= */ increases(isNext));
        return;
      }
      case CHANGE_ACCESSIBILITY_VOLUME -> {
        changeAccessibilityVolume(eventId, /* decreaseVolume= */ !increases(isNext));
        return;
      }
      case MEDIA_VOLUME, CALL_VOLUME, RING_VOLUME, NOTIFICATION_VOLUME, ALARM_VOLUME -> {
        String displayText =
            StreamVolumeControl.change(
                context,
                STREAM_VOLUMES.get(currentSetting).stream,
                /* lower= */ !increases(isNext));
        announceSetting(eventId, displayText, getAdjustSelectedSettingGestures());
        showQuickMenuActionOverlay(eventId, displayText);
        return;
      }
      case SOUND_MODE -> {
        String displayText = SoundModeControl.change(context, isNext);
        announceSetting(eventId, displayText, getAdjustSelectedSettingGestures());
        showQuickMenuActionOverlay(eventId, displayText);
        return;
      }
      case AUTO_TRANSLATION -> {
        switchOnOrOffAutoTranslation(eventId, getAdjustSelectedSettingGestures());
        return;
      }
      case SPEAK_USER_FOCUS -> {
        changeSpeakUserFocus(eventId, isNext);
        return;
      }
      case CHANGE_BRIGHTNESS -> {
        changeBrightness(eventId, /* increase= */ increases(isNext));
        return;
      }
      case CHANGE_TOUCH_FOCUS_LATENCY -> {
        changeTouchFocusLatency(eventId, isNext);
        return;
      }
      case CHANGE_TYPING_FOCUS_LATENCY -> {
        changeTypingFocusLatency(eventId, isNext);
        return;
      }
      case CHANGE_LIFT_TO_ACTIVATE -> {
        changeLiftToActivate(eventId, isNext);
        return;
      }
      case WRAP_AROUND -> {
        switchWrapAroundOnOrOff(eventId);
        return;
      }
      case TABLET_HELD_UP_FACES_AWAY -> {
        switchTabletHeldUpFacesAwayOnOrOff(eventId);
        return;
      }
      case CONTROL_TELLING_TIME -> {
        switchTellingTimeOnOrOff(eventId);
        return;
      }
      case SWITCH_TTS_ENGINE -> {
        changeTtsEngine(eventId, isNext);
        return;
      }
      case SPEECH_STREAM -> {
        changeSpeechStream(eventId, isNext);
        return;
      }
      case SPEECH_RATE_BOOST -> {
        String displayText =
            SpeechRateBoostNames.of(
                context, SpeechRateBoost.step(prefs, VoiceProfiles.activeId(prefs), increases(isNext)));
        announceSetting(eventId, displayText, getSelectSettingGestures());
        showQuickMenuActionOverlay(eventId, displayText);
        return;
      }
      case AUDIO_OUTPUT -> {
        changeAudioOutput(eventId, isNext);
        return;
      }
      case AI_SERVICE -> {
        String displayText = AiServiceControl.change(context, prefs, isNext);
        announceSetting(eventId, displayText, getAdjustSelectedSettingGestures());
        showQuickMenuActionOverlay(eventId, displayText);
        return;
      }
      case TYPING_METHOD -> {
        String displayText = TypingMethodControl.change(context, prefs, isNext);
        announceSetting(eventId, displayText, getAdjustSelectedSettingGestures());
        showQuickMenuActionOverlay(eventId, displayText);
        return;
      }
      case VERTICAL_NAVIGATION -> {
        moveVertically(eventId, isNext);
        return;
      }
      case PLACE_MARKERS -> {
        if (placeMarkers != null) {
          placeMarkers.move(eventId, isNext);
        }
        return;
      }
      case SWITCH_VOICE_PROFILE -> {
        changeVoiceProfile(eventId, isNext, getAdjustSelectedSettingGestures());
        return;
      }
      case EQUALIZER -> {
        switchEqualizerOnOrOff(eventId, getAdjustSelectedSettingGestures());
        return;
      }
      case EQUALIZER_64,
          EQUALIZER_125,
          EQUALIZER_250,
          EQUALIZER_500,
          EQUALIZER_1K,
          EQUALIZER_2K,
          EQUALIZER_3K,
          EQUALIZER_4K,
          EQUALIZER_6K,
          EQUALIZER_8K,
          EQUALIZER_16K -> {
        changeEqualizerGain(eventId, EQUALIZER_BANDS.indexOf(currentSetting), increases(isNext));
        return;
      }
      case GESTURE_PROFILE -> {
        changeGestureProfile(eventId, isNext, getAdjustSelectedSettingGestures());
        return;
      }
      case GRANULARITY -> {
        // Granularity is phased out. Assigns to the character setting.
        updateSettingPref(context, GRANULARITY_CHARACTERS);
        adjustSelectedSetting(eventId, isNext);
        return;
      }
      case GRANULARITY_HEADINGS,
          GRANULARITY_WORDS,
          GRANULARITY_PARAGRAPHS,
          GRANULARITY_CHARACTERS,
          GRANULARITY_LINES,
          GRANULARITY_SENTENCES,
          GRANULARITY_LINKS,
          GRANULARITY_CONTROLS,
          GRANULARITY_WEB_LANDMARKS,
          GRANULARITY_WEB_BUTTONS,
          GRANULARITY_WEB_CHECKBOXES,
          GRANULARITY_WEB_EDITFIELDS,
          GRANULARITY_WEB_FOCUSABLES,
          GRANULARITY_WEB_H1,
          GRANULARITY_WEB_H2,
          GRANULARITY_WEB_H3,
          GRANULARITY_WEB_H4,
          GRANULARITY_WEB_H5,
          GRANULARITY_WEB_H6,
          GRANULARITY_WEB_GRAPHICS,
          GRANULARITY_WEB_LISTS,
          GRANULARITY_WEB_LISTITEMS,
          GRANULARITY_WEB_TABLES,
          GRANULARITY_WEB_COMBOBOXES,
          GRANULARITY_WEB_VISITED_LINKS,
          GRANULARITY_WEB_UNVISITED_LINKS,
          GRANULARITY_WEB_RADIOS,
          GRANULARITY_WINDOWS,
          GRANULARITY_CONTAINERS,
          GRANULARITY_SEARCH,
          GRANULARITY_ROW_COLUMN,
          GRANULARITY_ROW,
          GRANULARITY_COLUMN,
          GRANULARITY_DEFAULT -> {
        {
          List<Granularity> granularities = Granularity.getFromSetting(currentSetting);
          if (granularities.isEmpty()) {
            return;
          }

          for (Granularity granularity : granularities) {
            if (!Granularity.isValid(granularity, actorState)) {
              continue;
            }
            moveAtGranularity(eventId, granularity, isNext);
            return;
          }
          showGranularityNotSupported(eventId, granularities.get(0));
        }
        return;
      }
      case ACTIONS -> {
        changeAction(eventId, isNext);
        return;
      }
      case ADJUSTABLE_WIDGET -> {
        handleAdjustable(eventId, isNext);
        return;
      }
      case GRANULARITY_TYPO -> {
        navigateTypo(eventId, isNext);
        return;
      }
    }
  }

  private void showGranularityNotSupported(EventId eventId, Granularity granularity) {
    String text = "";
    if (granularity.granularityType == GRANULARITY_FOR_NATIVE_NODE) {
      text =
          context.getString(
              R.string.native_granularity_not_supported,
              context.getString(granularity.cursorGranularity.resourceId));
    }
    if (!TextUtils.isEmpty(text)) {
      pipeline.returnFeedback(eventId, Feedback.speech(text));
    }
  }

  /**
   * Toggles the chosen live recognition mode, runs the chosen AI action or opens, calls or copies
   * the chosen address or number, if its reading control was chosen or adjusted since focus last
   * moved.
   */
  public boolean activateDoubleTapSetting() {
    if (!doubleTapArmed) {
      return false;
    }
    if (scriptControlKey != null) {
      @Nullable ScriptReadingControl control = currentScriptControl(dynamicControls());
      if (control != null && control.getListsActions()) {
        return runScriptAction(control);
      }
      return control != null && control.activate();
    }
    Setting setting = getCurrentSetting(context);
    if (setting == Setting.LIVE_RECOGNITION) {
      LiveRecognition.toggle(context);
      return true;
    }
    if (setting == Setting.AI_ACTIONS) {
      AiActions.Action action = AiActions.current(context);
      SandFlyService service = SandFlyService.getInstance();
      if (action == null || service == null) {
        return false;
      }
      return service.performCommand(action.getValue());
    }
    if (setting == Setting.TEXT_ENTITIES) {
      TextEntityMenu.Entity entity = chosenTextEntity;
      return entity != null && textEntityMenu.choose(context, entity);
    }
    if (setting == Setting.CLIPBOARD_HISTORY) {
      return pasteClipboardEntry();
    }
    if (setting == Setting.WORD_SUGGESTIONS) {
      return SandFlyKeyboardHost.typeSuggestion();
    }
    return false;
  }

  /**
   * Says the next or previous text of the clipboard history, newest first, which double-tap then
   * pastes into the edit box.
   */
  private void changeClipboardEntry(EventId eventId, boolean isNext) {
    List<String> entries =
        ScreenMonitor.isDeviceLocked(context) ? List.of() : ClipboardHistory.entries(context);
    @Nullable String text = clipboardHistorySetting.step(entries, isNext);
    if (text == null) {
      doubleTapArmed = false;
      requestServiceHandlesDoubleTap(eventId, false);
      announceSetting(eventId, context.getString(R.string.clipboard_history_empty), null);
      return;
    }
    doubleTapArmed = true;
    requestServiceHandlesDoubleTap(eventId, true);
    announceSetting(
        eventId,
        ClipboardHistoryOverlay.shortened(text),
        context.getString(R.string.clipboard_history_hint));
  }

  /**
   * Says the next or previous suggestion for the word typed with the SandFly keyboard, which
   * double-tap then types.
   */
  private void changeWordSuggestion(EventId eventId, boolean isNext) {
    @Nullable String said = SandFlyKeyboardHost.stepSuggestion(isNext);
    doubleTapArmed = said != null && SandFlyKeyboardHost.hasWordSuggestions();
    requestServiceHandlesDoubleTap(eventId, doubleTapArmed);
    announceSetting(
        eventId,
        said != null ? said : context.getString(R.string.sandfly_keyboard_needed),
        doubleTapArmed ? context.getString(R.string.word_suggestions_hint) : null);
  }

  /** Pastes the clipboard history's text said last into the edit box with focus. */
  private boolean pasteClipboardEntry() {
    @Nullable String text = clipboardHistorySetting.getChosen();
    @Nullable AccessibilityNodeInfoCompat editBox = clipboardHistorySetting.editBox(null);
    if (text == null
        || editBox == null
        || !(context instanceof AccessibilityService service)
        || ScreenMonitor.isDeviceLocked(context)) {
      return false;
    }
    return ClipboardHistoryOverlay.pasteEntry(service, editBox.unwrap(), text);
  }

  /**
   * Says the next or previous address or number in the focused item's text, which double-tap then
   * opens, calls or copies.
   */
  private void changeTextEntity(EventId eventId, boolean isNext) {
    AccessibilityNodeInfoCompat node =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    List<TextEntityMenu.Entity> entities =
        node == null ? List.of() : textEntityMenu.entitiesOf(context, node);
    if (entities.isEmpty()) {
      chosenTextEntity = null;
      doubleTapArmed = false;
      requestServiceHandlesDoubleTap(eventId, false);
      announceSetting(eventId, context.getString(R.string.no_text_entities), null);
      return;
    }
    int index = chosenTextEntity == null ? -1 : entities.indexOf(chosenTextEntity);
    int size = entities.size();
    if (index == -1) {
      index = isNext ? 0 : size - 1;
    } else {
      index = ValueSteps.step(index, size, isNext);
    }
    chosenTextEntity = entities.get(index);
    doubleTapArmed = true;
    requestServiceHandlesDoubleTap(eventId, true);
    announceSetting(
        eventId,
        TextEntityMenu.labelOf(context, chosenTextEntity),
        context.getString(R.string.text_entities_hint));
  }

  /**
   * Runs what Activate does before a click on the focused item, from a double tap, a gesture, a
   * braille display or a keyboard: the double-tap action of the reading control, the action chosen
   * in Actions, or the cursor move of Double-tap moves cursor to start or end. Returns false when
   * the focused item is to be clicked.
   */
  public boolean activateBeforeClick(EventId eventId) {
    if (activateDoubleTapSetting()) {
      return true;
    }
    if (getCurrentSetting(context).equals(ACTIONS)) {
      // Activate, chosen until another action is, does what double tap does with any other
      // reading control, including moving the cursor.
      boolean activateChosen = currentActionId.itemId() == AccessibilityNodeInfoCompat.ACTION_CLICK;
      if (!(activateChosen && moveCursorToStartOrEnd(eventId))) {
        activateCurrentAction(eventId);
      }
      return true;
    }
    return moveCursorToStartOrEnd(eventId);
  }

  /**
   * With Double-tap moves cursor to start or end on, moves the cursor of the text field that
   * accessibility focus is on, while it has input focus and the keyboard is shown, to the start of
   * its text, or to the end when it is at the start. Returns whether it moved the cursor.
   */
  private boolean moveCursorToStartOrEnd(EventId eventId) {
    if (!SharedPreferencesUtils.getBooleanPref(
            prefs,
            context.getResources(),
            R.string.pref_double_tap_moves_cursor_key,
            R.bool.pref_double_tap_moves_cursor_default)
        || !(context instanceof AccessibilityService service)
        || !KeyboardUtils.isSoftKeyboardActive(service)) {
      return false;
    }
    @Nullable AccessibilityNodeInfoCompat field =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    if (field == null
        || Role.getRole(field) != Role.ROLE_EDIT_TEXT
        || !field.isFocused()
        || field.isShowingHintText()
        || TextUtils.isEmpty(AccessibilityNodeInfoUtils.getText(field))) {
      return false;
    }
    boolean atStart = field.getTextSelectionStart() == 0 && field.getTextSelectionEnd() == 0;
    return pipeline.returnFeedback(
        eventId, Feedback.edit(field, atStart ? CURSOR_TO_END : CURSOR_TO_BEGINNING));
  }

  /** Activate the currently selected action in the actions setting. */
  public void activateCurrentAction(EventId eventId) {
    applyPendingSwitch();
    if (!accessibilityFocusMonitor.hasAccessibilityFocus(/* useInputFocusIfEmpty= */ false)) {
      return;
    }

    // Check if the SwitchPreference is on for ACTION setting.
    if (!prefs.getBoolean(
        context.getString(ACTIONS.prefKeyResId),
        context.getResources().getBoolean(ACTIONS.defaultValueResId))) {
      pipeline.returnFeedback(
          eventId, Feedback.speech(context.getString(R.string.actions_setting_not_enabled)));
      return;
    }

    @Nullable AccessibilityNodeInfoCompat node =
        accessibilityFocusMonitor.getAccessibilityFocus(false);
    if (node == null) {
      return;
    }
    if (!performActionOnNodeOrAncestor(eventId, node)) {
      pipeline.returnFeedback(
          eventId,
          Feedback.Part.builder()
              .setSpeech(
                  Speech.builder()
                      .setAction(Speech.Action.SPEAK)
                      .setText(context.getString(R.string.action_not_supported))
                      .setHintSpeakOptions(
                          SpeechController.SpeakOptions.create()
                              .setFlags(FeedbackItem.FLAG_NO_HISTORY))
                      .setHint(context.getString(R.string.hint_select_action))
                      .build()));
    }
  }

  /**
   * Perform the selected action on this node or its parents. Starting from this node, this function
   * will search up to find a node which has qualified actions. If the node found has the selected
   * action, the action will be performed and return true. Otherwise, this function will return
   * false.
   *
   * @param eventId An event id that can be used to track performance through later stages.
   * @param node The current node.
   * @return If the node found has the selected action, the action will be performed and return
   *     true. Otherwise, it will return false.
   */
  private boolean performActionOnNodeOrAncestor(
      EventId eventId, @Nullable AccessibilityNodeInfoCompat node) {
    if (node == null) {
      return false;
    }

    // Click activates the focused item as double tap does with any other reading control, so that
    // a list item activated with it, such as a folder, is focused again after Back.
    if (currentActionId.itemId() == AccessibilityNodeInfoCompat.ACTION_CLICK) {
      pipeline.returnFeedback(eventId, Feedback.focus(CLICK_CURRENT));
      return true;
    }

    List<ContextMenuItem> menuItems =
        nodeMenuCreator.getNodeMenuByRule(
            RULE_CUSTOM_ACTION, context, node, /* includeAncestors= */ true);
    if (menuItems.isEmpty()) {
      return false;
    }

    int index = indexOfChosenAction(actionIds(menuItems), currentActionId);
    if (index < 0) {
      return false;
    }
    analytics.onSelectorActionEvent(getCurrentSetting(context, prefs));
    // Telegram-based apps run some actions, such as Message options, and still return false, so
    // an offered action counts as supported whatever the app returns.
    if (!menuItems.get(index).onClickPerformed()) {
      LogUtils.w(TAG, "The app returned false for action %s", currentActionId);
    }
    return true;
  }

  /**
   * Returns the index in {@code ids} of the action {@code chosen} in Actions, or -1. An action
   * whose ID changed since it was chosen is found by its name, where no other action has that
   * name: React Native before 0.82 gives a custom action a new ID each time the item is read again.
   */
  @VisibleForTesting
  static int indexOfChosenAction(List<ContextMenuItemId> ids, ContextMenuItemId chosen) {
    int sameName = -1;
    int sameNameCount = 0;
    for (int i = 0; i < ids.size(); i++) {
      ContextMenuItemId id = ids.get(i);
      if (id.equals(chosen)) {
        return i;
      }
      if (!chosen.title().isEmpty() && id.title().equals(chosen.title())) {
        sameName = i;
        sameNameCount++;
      }
    }
    return sameNameCount == 1 ? sameName : -1;
  }

  private static List<ContextMenuItemId> actionIds(List<ContextMenuItem> items) {
    List<ContextMenuItemId> ids = new ArrayList<>(items.size());
    for (ContextMenuItem item : items) {
      ids.add(item.getContextMenuItemId());
    }
    return ids;
  }

  private void resetActionMenuToDefault() {
    currentActionId =
        ContextMenuItemId.create(
            AccessibilityNodeInfoCompat.ACTION_CLICK,
            context.getString(R.string.shortcut_perform_click_action));
  }

  private void handleAdjustable(EventId eventId, boolean isNext) {
    pipeline.returnFeedback(
        eventId, Feedback.adjustValue(increases(isNext) ? INCREASE_VALUE : DECREASE_VALUE));
  }

  private void navigateTypo(EventId eventId, boolean isNext) {
    // Sets granularity and locks navigate within the focused node.
    // When using braille keyboard, accessibility focus is null so use input focus.
    pipeline.returnFeedback(
        eventId, Feedback.navigateTypo(isNext, /* useInputFocusIfEmpty= */ true));
  }

  /** Moves to the next or previous at specific granularity. */
  private void moveAtGranularity(EventId eventId, Granularity granularity, boolean isNext) {
    // Sets granularity and locks navigate within the focused node.
    pipeline.returnFeedback(eventId, Feedback.granularity(granularity.cursorGranularity));

    Setting setting = Granularity.getSettingFromCursorGranularity(granularity.cursorGranularity);
    boolean result =
        pipeline.returnFeedback(
            eventId,
            Feedback.focusDirection(isNext ? SEARCH_FOCUS_FORWARD : SEARCH_FOCUS_BACKWARD)
                .setInputMode(INPUT_MODE_TOUCH)
                .setToWindow(setting.equals(GRANULARITY_WINDOWS))
                .setToContainer(setting.equals(GRANULARITY_CONTAINERS))
                .setDefaultToInputFocus(true)
                .setScroll(true)
                .setWrap(true));
    if (!result) {
      pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
    }
    selectorEventNotifier.onSelectorGranularityAdjusted();
  }

  public void changeSpeechRate(EventId eventId, boolean isIncrease) {
    pipeline.returnFeedback(
        eventId, Feedback.speechRate(isIncrease ? Action.INCREASE_RATE : Action.DECREASE_RATE));
    String displayText =
        context.getString(
            R.string.template_speech_rate_change,
            actorState.getSpeechRateState().getSpeechRatePercentage());
    announceSetting(eventId, displayText, getAdjustSelectedSettingGestures());
    showQuickMenuActionOverlay(eventId, displayText);
  }

  /**
   * Moves to the item below or above the focused one, past the other items of its row, and scrolls
   * the list when there is none on screen. Used by the Vertical navigation reading control and the
   * Move to item below and Move to item above commands, which leave the selected reading control
   * as it is.
   */
  public void moveVertically(EventId eventId, boolean isNext) {
    verticalNavigator.move(eventId, isNext);
  }

  /**
   * Lets a vertical move waiting for its list to scroll see the events that clear its nodes, and a
   * place marker search the scroll events of its list.
   */
  public void onAccessibilityEvent(AccessibilityEvent event) {
    verticalNavigator.onAccessibilityEvent(event);
    if (placeMarkers != null) {
      placeMarkers.onAccessibilityEvent(event);
    }
  }

  /**
   * Runs the place marker command saved as {@code value}, which says what it did. Returns false
   * when markers can't be used here.
   */
  public boolean runPlaceMarkerCommand(EventId eventId, String value) {
    PlaceMarkerCommands.Command command = PlaceMarkerCommands.parse(value);
    if (placeMarkers == null || command == null) {
      return false;
    }
    placeMarkers.run(eventId, command);
    return true;
  }

  /** Stops a place marker command still looking for its item, such as when the user takes over. */
  public void cancelPlaceMarkers() {
    if (placeMarkers != null) {
      placeMarkers.cancelPending();
    }
  }

  /** Changes the volume speech and sounds play at to the next or previous of the four. */
  /** The reading controls of the equalizer bands, in the order of {@link SpeechEqualizer}. */
  private static final ImmutableList<Setting> EQUALIZER_BANDS =
      ImmutableList.of(
          Setting.EQUALIZER_64,
          Setting.EQUALIZER_125,
          Setting.EQUALIZER_250,
          Setting.EQUALIZER_500,
          Setting.EQUALIZER_1K,
          Setting.EQUALIZER_2K,
          Setting.EQUALIZER_3K,
          Setting.EQUALIZER_4K,
          Setting.EQUALIZER_6K,
          Setting.EQUALIZER_8K,
          Setting.EQUALIZER_16K);

  private static final int[] EQUALIZER_BAND_TITLES = {
    R.string.title_selector_equalizer_64,
    R.string.title_selector_equalizer_125,
    R.string.title_selector_equalizer_250,
    R.string.title_selector_equalizer_500,
    R.string.title_selector_equalizer_1k,
    R.string.title_selector_equalizer_2k,
    R.string.title_selector_equalizer_3k,
    R.string.title_selector_equalizer_4k,
    R.string.title_selector_equalizer_6k,
    R.string.title_selector_equalizer_8k,
    R.string.title_selector_equalizer_16k
  };

  /** The stream and title of a stream volume reading control. */
  private static final class StreamVolume {
    final int stream;
    @StringRes final int titleResId;

    StreamVolume(int stream, @StringRes int titleResId) {
      this.stream = stream;
      this.titleResId = titleResId;
    }
  }

  /** The stream volume reading controls, which change a volume without Shizuku. */
  private static final ImmutableMap<Setting, StreamVolume> STREAM_VOLUMES =
      ImmutableMap.of(
          Setting.MEDIA_VOLUME,
          new StreamVolume(AudioManager.STREAM_MUSIC, R.string.quick_settings_media_volume),
          Setting.CALL_VOLUME,
          new StreamVolume(AudioManager.STREAM_VOICE_CALL, R.string.quick_settings_call_volume),
          Setting.RING_VOLUME,
          new StreamVolume(AudioManager.STREAM_RING, R.string.quick_settings_ring_volume),
          Setting.NOTIFICATION_VOLUME,
          new StreamVolume(
              AudioManager.STREAM_NOTIFICATION, R.string.quick_settings_notification_volume),
          Setting.ALARM_VOLUME,
          new StreamVolume(AudioManager.STREAM_ALARM, R.string.quick_settings_alarm_volume));

  /** A band's gain as spoken, such as "+3 dB". */
  private String equalizerGainText(int gain) {
    return ReadingControlValues.equalizerGainText(context, gain);
  }

  /**
   * Turns the equalizer of the voice in use on or off. Its gains are kept. Without low-latency
   * audio, the equalizer has no effect, which is said too.
   */
  /** Turns the equalizer of the voice in use on or off, and says so, followed by {@code hint}. */
  public void switchEqualizerOnOrOff(EventId eventId, @Nullable String hint) {
    String id = VoiceProfiles.activeId(prefs);
    boolean on = !SpeechEqualizer.isOn(prefs, id);
    SpeechEqualizer.setOn(prefs, id, on);
    String displayText =
        context.getString(
            on ? R.string.speech_equalizer_turned_on : R.string.speech_equalizer_turned_off);
    announceSetting(eventId, withLowLatencyNeeded(displayText), hint);
    showQuickMenuActionOverlay(
        eventId, context.getString(on ? R.string.value_on : R.string.value_off));
  }

  /**
   * The effects the Equalizer reading controls change for profile {@code id}: those of the
   * Bluetooth device or output speech plays on if it has its own, or else of every output.
   */
  private SpeechEqualizer.Target equalizerTarget(String id) {
    return SpeechEqualizer.effectsTarget(
        prefs, id, SpeechOutput.current(), SpeechOutput.currentDevice());
  }

  /**
   * Changes band {@code band} of the equalizer of the voice in use, for the output speech plays on,
   * by 1 dB, and says its gain, which is spoken with the new gain.
   */
  private void changeEqualizerGain(EventId eventId, int band, boolean increase) {
    String id = VoiceProfiles.activeId(prefs);
    int gain =
        SpeechEqualizer.changeGain(prefs, id, band, increase ? 1 : -1, equalizerTarget(id));
    String displayText = equalizerGainText(gain);
    String announcement =
        SpeechEqualizer.isOn(prefs, id)
            ? displayText
            : displayText + ", " + context.getString(R.string.speech_equalizer_turned_off);
    announceSetting(
        eventId, withLowLatencyNeeded(announcement), getAdjustSelectedSettingGestures());
    showQuickMenuActionOverlay(eventId, displayText);
  }

  /**
   * {@code text}, and that the equalizer needs low-latency audio while that is off, where Android
   * has no effect for speech the engine plays.
   */
  private String withLowLatencyNeeded(String text) {
    boolean lowLatency =
        prefs.getBoolean(
            FailoverTextToSpeech.PREF_LOW_LATENCY_AUDIO_KEY,
            FailoverTextToSpeech.lowLatencyAudioDefault(context));
    return lowLatency || SessionEqualizer.isAvailable()
        ? text
        : text + ", " + context.getString(R.string.summary_speech_equalizer_needs_low_latency);
  }

  private void changeSpeechStream(EventId eventId, boolean isNext) {
    List<String> streams = FailoverTextToSpeech.STREAM_VALUES;
    int index = streams.indexOf(FailoverTextToSpeech.chosenSpeechStream(prefs));
    String stream = streams.get(ValueSteps.step(index, streams.size(), isNext));
    prefs.edit().putString(FailoverTextToSpeech.PREF_SPEECH_STREAM_KEY, stream).apply();
    String[] names = context.getResources().getStringArray(R.array.pref_speech_stream_entries);
    String displayText = names[streams.indexOf(stream)];
    announceSetting(eventId, displayText, getSelectSettingGestures());
    showQuickMenuActionOverlay(eventId, displayText);
  }

  /**
   * Moves the Audio output device setting to the next or previous of System default, Phone speaker
   * and the outputs connected now, and says its name.
   */
  private void changeAudioOutput(EventId eventId, boolean isNext) {
    List<kotlin.Pair<String, String>> choices = AudioDeviceRouter.outputChoices(context);
    List<String> values = new ArrayList<>();
    for (kotlin.Pair<String, String> choice : choices) {
      values.add(choice.getFirst());
    }
    String current =
        SharedPreferencesUtils.getStringPref(
            prefs,
            context.getResources(),
            R.string.pref_audio_output_device_key,
            R.string.pref_audio_output_device_default);
    int index = AudioDeviceRouter.AudioTarget.adjacentChoice(values, current, isNext);
    if (index < 0) {
      return;
    }
    prefs
        .edit()
        .putString(context.getString(R.string.pref_audio_output_device_key), values.get(index))
        .apply();
    String displayText = choices.get(index).getSecond();
    announceSetting(eventId, displayText, getSelectSettingGestures());
    showQuickMenuActionOverlay(eventId, displayText);
  }

  private void changeTtsEngine(EventId eventId, boolean isNext) {
    // The engine of a voice profile in use is set in the profile, so changing Backtalk default's
    // engine would do nothing.
    if (VoiceProfiles.isProfileActive()) {
      String displayText = context.getString(R.string.speech_engine_unavailable_with_profile);
      announceSetting(eventId, displayText, getSelectSettingGestures());
      showQuickMenuActionOverlay(eventId, displayText);
      return;
    }
    List<String> engines =
        FailoverTextToSpeech.getInstalledTtsEngines(context.getPackageManager());
    if (engines.size() <= 1) {
      announceSetting(
          eventId,
          context.getString(R.string.title_selector_switch_tts_engine),
          getSelectSettingGestures());
      return;
    }

    int currentIndex = engines.indexOf(FailoverTextToSpeech.getSelectedEngine(context));
    int nextIndex =
        (currentIndex < 0)
            ? (isNext ? 0 : engines.size() - 1)
            : ValueSteps.step(currentIndex, engines.size(), isNext);
    String nextEngine = engines.get(nextIndex);
    VoiceProfiles.saveDefaultEngine(prefs, nextEngine);

    String displayText = FailoverTextToSpeech.getEngineDisplayName(context, nextEngine);
    announceSetting(eventId, displayText, getSelectSettingGestures());
    showQuickMenuActionOverlay(eventId, displayText);
  }

  /**
   * Changes to the previous or next voice profile from a gesture or keyboard shortcut, with
   * Backtalk's default first.
   */
  public void changeVoiceProfile(EventId eventId, boolean isNext) {
    changeVoiceProfile(eventId, isNext, /* hint= */ null);
  }

  /**
   * Changes to the previous or next voice profile, with Backtalk's default first, or says there are
   * none to change to.
   */
  private void changeVoiceProfile(EventId eventId, boolean isNext, @Nullable String hint) {
    if (VoiceProfiles.ids(prefs).isEmpty()) {
      String displayText = context.getString(R.string.no_voice_profiles);
      announceSetting(eventId, displayText, hint);
      showQuickMenuActionOverlay(eventId, displayText);
      return;
    }
    String nextId = VoiceProfiles.adjacentId(prefs, isNext);
    prefs.edit().putString(VoiceProfiles.PREF_ACTIVE, nextId).apply();

    String displayText = VoiceProfileNames.nameOf(context, prefs, nextId);
    announceSetting(eventId, displayText, hint);
    showQuickMenuActionOverlay(eventId, displayText);
  }

  /**
   * Changes to the voice profile {@code id}, or Backtalk default's for "", and says its name.
   * Returns false when the profile was deleted.
   */
  public boolean selectVoiceProfile(EventId eventId, String id) {
    if (!id.isEmpty() && !VoiceProfiles.ids(prefs).contains(id)) {
      return false;
    }
    prefs.edit().putString(VoiceProfiles.PREF_ACTIVE, id).apply();
    String displayText = VoiceProfileNames.nameOf(context, prefs, id);
    announceSetting(eventId, displayText, /* hint= */ null);
    showQuickMenuActionOverlay(eventId, displayText);
    return true;
  }

  /** Changes to the previous or next gesture profile from a gesture, with Default first. */
  public void changeGestureProfile(EventId eventId, boolean isNext) {
    changeGestureProfile(eventId, isNext, /* hint= */ null);
  }

  /**
   * Changes to the previous or next gesture profile, with Default first, and says its name, or says
   * there are none to change to.
   */
  private void changeGestureProfile(EventId eventId, boolean isNext, @Nullable String hint) {
    String displayText;
    if (GestureProfiles.read(prefs).isEmpty()) {
      displayText = context.getString(R.string.no_gesture_profiles);
    } else {
      String name =
          GestureProfiles.select(context, prefs, GestureProfiles.adjacentId(prefs, isNext));
      displayText = name != null ? name : context.getString(R.string.no_gesture_profiles);
    }
    announceSetting(eventId, displayText, hint);
    showQuickMenuActionOverlay(eventId, displayText);
  }

  /**
   * Changes to the gesture profile {@code id}, or Default for "", and says its name. Returns false
   * when the profile was deleted.
   */
  public boolean selectGestureProfile(EventId eventId, String id) {
    @Nullable String name = GestureProfiles.select(context, prefs, id);
    if (name == null) {
      return false;
    }
    announceSetting(eventId, name, /* hint= */ null);
    showQuickMenuActionOverlay(eventId, name);
    return true;
  }

  /** Changes to the previous or next installed language. */
  private void changeLanguage(EventId eventId, boolean isNext) {
    // The reading control is hidden while a voice profile is in use, but it stays selected if the
    // profile was chosen in settings.
    if (VoiceProfiles.isProfileActive()) {
      String displayText = context.getString(R.string.spoken_language_unavailable_with_profile);
      announceSetting(eventId, displayText, getSelectSettingGestures());
      showQuickMenuActionOverlay(eventId, displayText);
      return;
    }
    pipeline.returnFeedback(eventId, Feedback.language(isNext ? NEXT_LANGUAGE : PREVIOUS_LANGUAGE));
    announceSetting(
        eventId,
        actorState.getLanguageState().getCurrentLanguageString(),
        getAdjustSelectedSettingGestures());
    showQuickMenuActionOverlay(eventId, actorState.getLanguageState().getCurrentLanguageString());
  }

  /** Moves how emoji are read to the next or previous choice of the Emoji setting. */
  private void cycleEmojiSpeech(EventId eventId, boolean isNext) {
    String[] values = context.getResources().getStringArray(R.array.pref_emoji_speech_values);
    String[] entries = context.getResources().getStringArray(R.array.pref_emoji_speech_entries);
    String current =
        SharedPreferencesUtils.getStringPref(
            prefs,
            context.getResources(),
            R.string.pref_emoji_speech_key,
            R.string.pref_emoji_speech_default);
    int index = Math.max(0, Arrays.asList(values).indexOf(current));
    index = ValueSteps.step(index, values.length, isNext);
    SharedPreferencesUtils.putStringPref(
        prefs, context.getResources(), R.string.pref_emoji_speech_key, values[index]);
    announceSetting(
        eventId,
        context.getString(R.string.emoji_speech_state, entries[index]),
        getAdjustSelectedSettingGestures());
    showQuickMenuActionOverlay(eventId, entries[index]);
  }

  /** Returns the way of typing whose keyboard echo a keyboard echo reading control changes. */
  static TypingInput keyboardEchoInput(Setting setting) {
    return switch (setting) {
      case KEYBOARD_ECHO_PHYSICAL -> TypingInput.PHYSICAL_KEYBOARD;
      case KEYBOARD_ECHO_BRAILLE_KEYBOARD -> TypingInput.BRAILLE_KEYBOARD;
      case KEYBOARD_ECHO_BRAILLE_DISPLAY -> TypingInput.BRAILLE_DISPLAY;
      case KEYBOARD_ECHO_HANDWRITING_KEYBOARD -> TypingInput.HANDWRITING_KEYBOARD;
      default -> TypingInput.ON_SCREEN_KEYBOARD;
    };
  }

  /** Moves the keyboard echo for {@code input} to the next or previous choice. */
  private void cycleKeyboardEcho(EventId eventId, TypingInput input, boolean isNext) {
    Resources res = context.getResources();
    int echo = KeyboardEchoSettings.cycle(prefs, res, input, isNext);
    announceSetting(
        eventId, KeyboardEchoSettings.state(res, input, echo), getAdjustSelectedSettingGestures());
    showQuickMenuActionOverlay(eventId, KeyboardEchoSettings.choiceName(res, echo));
  }

  /** Cycle the punctuation verbosity to the next value */
  public void cycleSpeakPunctuationVerbosity(EventId eventId, int triggerAction) {
    cycleSpeakPunctuationVerbosity(eventId, triggerAction, /* isNext= */ true);
  }

  /** Moves the punctuation verbosity to the next or previous value. */
  private void cycleSpeakPunctuationVerbosity(EventId eventId, int triggerAction, boolean isNext) {
    Resources res = context.getResources();
    int punctuationLevel =
        Integer.parseInt(
            SharedPreferencesUtils.getStringPref(
                prefs,
                res,
                R.string.pref_punctuation_verbosity,
                R.string.pref_punctuation_verbosity_default));
    analytics.onManuallyChangeSetting(
        res.getString(R.string.pref_punctuation_verbosity), triggerAction);
    String[] punctuationValues =
        context.getResources().getStringArray(R.array.pref_punctuation_values);
    punctuationLevel = ValueSteps.step(punctuationLevel, punctuationValues.length, isNext);
    String[] punctuationEntries =
        context.getResources().getStringArray(R.array.pref_punctuation_entries);
    SharedPreferencesUtils.putStringPref(
        prefs, res, R.string.pref_punctuation_verbosity, punctuationValues[punctuationLevel]);
    announceSetting(
        eventId,
        context.getString(R.string.punctuation_state, punctuationEntries[punctuationLevel]),
        getAdjustSelectedSettingGestures());
    showQuickMenuActionOverlay(eventId, punctuationEntries[punctuationLevel]);
  }

  private void toggleTextFormatting(EventId eventId) {
    Resources res = context.getResources();
    boolean textFormattingOn =
        SharedPreferencesUtils.getBooleanPref(
            prefs, res, R.string.pref_formatting_inline_key, R.bool.pref_formatting_inline_default);
    boolean toggleTextFormatting = !textFormattingOn;
    analytics.onManuallyChangeSetting(
        res.getString(R.string.pref_formatting_inline_key), SandFlyAnalytics.TYPE_SELECTOR);
    SharedPreferencesUtils.putBooleanPref(
        prefs, res, R.string.pref_formatting_inline_key, toggleTextFormatting);
    announceSetting(
        eventId,
        context.getString(
            R.string.text_formatting_state,
            toggleTextFormatting
                ? context.getString(R.string.value_on)
                : context.getString(R.string.value_off)),
        getAdjustSelectedSettingGestures());
    showQuickMenuActionOverlay(
        eventId, context.getString(toggleTextFormatting ? R.string.value_on : R.string.value_off));
  }

  /** Shows (brightens) or hides (dims) the screen. */
  private void showOrHideScreen(EventId eventId) {
    if (actorState.getDimScreen().isDimmingEnabled()) {
      // Brightens the screen.
      pipeline.returnFeedback(eventId, Feedback.dimScreen(BRIGHTEN));
      announceSetting(
          eventId,
          context.getString(R.string.screen_brightness_restored),
          getAdjustSelectedSettingGestures());
      showQuickMenuActionOverlay(eventId, context.getString(R.string.shortcut_disable_dimming));
    } else {
      // Dims the screen.
      pipeline.returnFeedback(eventId, Feedback.dimScreen(DIM));
      // TODO Speaks the usage hint when dim screen dialog is dismissed.
      showQuickMenuActionOverlay(eventId, context.getString(R.string.shortcut_enable_dimming));
    }
  }

  /** Switch on or off audio ducking. */
  private void switchOnOrOffAudioDucking(EventId eventId) {
    Resources res = context.getResources();
    boolean audioFocusOn =
        SharedPreferencesUtils.getBooleanPref(
            prefs, res, R.string.pref_use_audio_focus_key, R.bool.pref_use_audio_focus_default);
    analytics.onManuallyChangeSetting(
        res.getString(R.string.pref_use_audio_focus_key), SandFlyAnalytics.TYPE_SELECTOR);
    SharedPreferencesUtils.putBooleanPref(
        prefs, res, R.string.pref_use_audio_focus_key, !audioFocusOn);
    announceSetting(
        eventId,
        context.getString(
            R.string.audio_focus_state,
            !audioFocusOn
                ? context.getString(R.string.value_on)
                : context.getString(R.string.value_off)),
        getAdjustSelectedSettingGestures());
    showQuickMenuActionOverlay(
        eventId, context.getString(!audioFocusOn ? R.string.value_on : R.string.value_off));
  }

  /**
   * Changes Speak only focus moved by the user to the next or previous choice, or, from the command,
   * turns it off or back on, see {@link AppSpeechFilter#toggle}.
   */
  private void changeSpeakUserFocus(EventId eventId, boolean isNext) {
    String mode = AppSpeechFilter.mode(context, prefs);
    String updated =
        adjustingByCommand
            ? AppSpeechFilter.toggle(mode, !AppSpeechFilter.apps(context, prefs).isEmpty())
            : AppSpeechFilter.step(mode, isNext);
    AppSpeechFilter.setMode(context, prefs, updated);
    String modeName = AppSpeechFilter.modeName(context, updated);
    announceSetting(
        eventId,
        context.getString(R.string.template_speak_user_focus_changed, modeName),
        getAdjustSelectedSettingGestures());
    showQuickMenuActionOverlay(eventId, modeName);
  }

  /** Turns automatic translation on or off, and says so, followed by {@code hint}. */
  public void switchOnOrOffAutoTranslation(EventId eventId, @Nullable String hint) {
    boolean on = !TranslationSettings.INSTANCE.auto(prefs);
    TranslationSettings.INSTANCE.setAuto(prefs, on);
    EventSounds.play(on ? R.id.translation_on : R.id.translation_off);
    String state = context.getString(on ? R.string.value_on : R.string.value_off);
    announceSetting(
        eventId,
        context.getString(R.string.translation_auto_state, state),
        hint);
    showQuickMenuActionOverlay(eventId, state);
  }

  /**
   * Scrolls a page forward or back, for the Scroll reading control and the Scroll forward and Scroll
   * back commands. Lists that don't move for their scroll action get a swipe instead. Returns
   * whether the scroll action was performed or a swipe is waiting.
   */
  public boolean scrollForwardBackward(EventId eventId, boolean forward) {
    if (pageScroller != null) {
      return pageScroller.scroll(eventId, forward);
    }
    return pipeline.returnFeedback(
        eventId, Feedback.focusDirection(forward ? NEXT_PAGE : PREVIOUS_PAGE));
  }

  /** Stops a swipe that a page scroll has waiting, such as when a key is pressed. */
  public void cancelPageScroll() {
    if (pageScroller != null) {
      pageScroller.cancel();
    }
  }

  private EventId lastChangeAccessibilityEventId;
  private final Handler handler = new Handler(Looper.getMainLooper());
  private final VolumeChangedListener a11yVolumeChangedListener =
      new VolumeChangedListener() {

        @Override
        public void onVolumeChanged(int type, int value, int prevValue, int percent) {
          if (type != AudioManager.STREAM_ACCESSIBILITY) {
            return;
          }

          // Consecutive changes of the accessibility volume say its name only first.
          String displayText =
              VolumeNames.announcement(
                  context,
                  type,
                  percent,
                  context.getString(
                      value < prevValue
                          ? R.string.template_accessibility_volume_change_decrease
                          : R.string.template_accessibility_volume_change_increase,
                      percent));
          announceSetting(lastChangeAccessibilityEventId, displayText, getAdjustSelectedSettingGestures());
          SandFlyUI.Item item =
              value < prevValue
                  ? Item.ITEM_ACCESSIBILITY_VOLUME_DECREASE
                  : Item.ITEM_ACCESSIBILITY_VOLUME_INCREASE;
          showQuickMenuActionOverlay(lastChangeAccessibilityEventId, displayText, item);

          handler.post(() -> volumeMonitor.removeVolumeChangedListener(a11yVolumeChangedListener));
        }
      };

  /** Perform Accessibility volume change. */
  public void changeAccessibilityVolume(EventId eventId, boolean decreaseVolume) {
    boolean result =
        pipeline.returnFeedback(
            eventId,
            Feedback.adjustVolume(
                decreaseVolume ? DECREASE_VOLUME : INCREASE_VOLUME, STREAM_TYPE_ACCESSIBILITY));
    if (result) {
      refreshVolumeChangedListener(eventId);
    } else {
      String displayText =
          atLimit(
              decreaseVolume
                  ? R.string.template_volume_change_minimum
                  : R.string.template_volume_change_maximum,
              context.getString(
                  R.string.tb_template_percent, String.valueOf(accessibilityVolumePercent())));
      announceSetting(eventId, displayText, getAdjustSelectedSettingGestures());
      SandFlyUI.Item item =
          decreaseVolume
              ? Item.ITEM_ACCESSIBILITY_VOLUME_MINIMUM
              : Item.ITEM_ACCESSIBILITY_VOLUME_MAXIMUM;
      showQuickMenuActionOverlay(eventId, displayText, item);
    }
  }

  private void changeBrightness(EventId eventId, boolean increase) {
    String displayText;
    if (!ScreenBrightness.canWrite(context)) {
      displayText = context.getString(R.string.brightness_needs_permission);
      ScreenBrightness.requestWritePermission(context);
    } else if (ScreenBrightness.isAdaptive(context)) {
      displayText = context.getString(R.string.brightness_adaptive_on);
    } else if (ScreenBrightness.adjust(context, increase)) {
      displayText =
          context.getString(
              R.string.template_brightness_changed, ScreenBrightness.getPercent(context));
    } else {
      displayText =
          atLimit(
              increase
                  ? R.string.template_volume_change_maximum
                  : R.string.template_volume_change_minimum,
              context.getString(
                  R.string.template_brightness_changed, ScreenBrightness.getPercent(context)));
    }
    announceSetting(eventId, displayText, getAdjustSelectedSettingGestures());
    showQuickMenuActionOverlay(eventId, displayText);
  }

  private void changeTouchFocusLatency(EventId eventId, boolean decreaseLatency) {
    boolean result =
        pipeline.returnFeedback(
            eventId,
            Feedback.touchLatency(
                /* increaseLatency= */ !decreaseLatency, TOUCH_FOCUS_LATENCY_ACTION));

    if (result) {
      updateFocusDelayPreference(eventId);
    } else {
      String displayText =
          atLimit(
              decreaseLatency
                  ? R.string.template_touch_latency_reach_minimum
                  : R.string.template_touch_latency_reach_maximum,
              focusDelayText());
      announceSetting(eventId, displayText, getAdjustSelectedSettingGestures());
      showQuickMenuActionOverlay(eventId, displayText);
    }
  }

  private void changeTypingFocusLatency(EventId eventId, boolean decreaseLatency) {
    boolean result =
        pipeline.returnFeedback(
            eventId,
            Feedback.touchLatency(
                /* increaseLatency= */ !decreaseLatency, TYPING_FOCUS_LATENCY_ACTION));

    if (result) {
      updateTypingFocusDelayPreference(eventId);
    } else {
      String displayText =
          atLimit(
              decreaseLatency
                  ? R.string.template_touch_latency_reach_minimum
                  : R.string.template_touch_latency_reach_maximum,
              typingFocusDelayText());
      announceSetting(eventId, displayText, getAdjustSelectedSettingGestures());
      showQuickMenuActionOverlay(eventId, displayText);
    }
  }

  private void changeLiftToActivate(EventId eventId, boolean isNext) {
    LiftToActivateMode current =
        LiftToActivateMode.fromPrefValue(
            prefs.getString(context.getString(R.string.pref_lift_to_activate_key), null));
    LiftToActivateMode updated = isNext ? current.next() : current.previous();
    prefs
        .edit()
        .putString(context.getString(R.string.pref_lift_to_activate_key), updated.getPrefValue())
        .apply();

    String modeName =
        context.getResources().getStringArray(R.array.pref_lift_to_activate_entries)[
            updated.ordinal()];
    String displayText = context.getString(R.string.template_lift_to_activate_changed, modeName);
    announceSetting(eventId, displayText, getAdjustSelectedSettingGestures());
    showQuickMenuActionOverlay(eventId, displayText);
  }

  /**
   * Says that a setting is at its lowest or highest, as {@code limitResId} does, followed by its
   * value, so that each swipe past the end still says what the setting is.
   */
  private String atLimit(@StringRes int limitResId, CharSequence value) {
    return context.getString(R.string.template_setting_limit, context.getString(limitResId), value);
  }

  private int accessibilityVolumePercent() {
    return ReadingControlValues.accessibilityVolumePercent(context);
  }

  private String focusDelayText() {
    return ReadingControlValues.focusDelayText(context, prefs);
  }

  private String typingFocusDelayText() {
    return ReadingControlValues.typingFocusDelayText(context, prefs);
  }

  private void updateFocusDelayPreference(EventId eventId) {
    int timeout =
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            context.getResources(),
            R.string.pref_touch_focus_time_out_key,
            R.string.pref_touch_focus_time_out_default);
    FocusDelayPrefFragment.restoreSingleTap(context, prefs, timeout);

    for (FocusDelayPrefFragment.FocusDelayPref source :
        FocusDelayPrefFragment.FocusDelayPref.values()) {
      if (timeout == source.getDelay()) {
        announcement(source.getTitleId());
        showQuickMenuActionOverlay(eventId, context.getString(source.getTitleId()));
        break;
      }
    }
  }

  private void updateTypingFocusDelayPreference(EventId eventId) {
    int timeout =
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            context.getResources(),
            R.string.pref_typing_focus_time_out_key,
            R.string.pref_touch_explore_time_out_default);
    for (TypingFocusDelayPrefFragment.TypingFocusDelayPref source :
        TypingFocusDelayPrefFragment.TypingFocusDelayPref.values()) {
      if (timeout == source.getDelay()) {
        announcement(source.getTitleId());
        showQuickMenuActionOverlay(eventId, context.getString(source.getTitleId()));
        break;
      }
    }
  }

  private void announcement(int resourceId) {
    if (pipeline == null) {
      return;
    }
    pipeline.returnFeedback(
        EVENT_ID_UNTRACKED,
        Feedback.speech(
            context.getString(resourceId),
            SpeakOptions.create()
                .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT)
                .setFlags(
                    FeedbackItem.FLAG_NO_HISTORY
                        | FeedbackItem.FLAG_FORCE_FEEDBACK_ALL
                        | FeedbackItem.FLAG_SKIP_DUPLICATE)));
  }

  private void refreshVolumeChangedListener(EventId eventId) {
    lastChangeAccessibilityEventId = eventId;
    volumeMonitor.removeVolumeChangedListener(a11yVolumeChangedListener);
    volumeMonitor.addVolumeChangedListener(a11yVolumeChangedListener);
  }

  private void switchWrapAroundOnOrOff(EventId eventId) {
    boolean switchedValue =
        !SharedPreferencesUtils.getBooleanPref(
            prefs,
            context.getResources(),
            R.string.pref_wrap_around_key,
            R.bool.pref_wrap_around_default);
    SharedPreferencesUtils.putBooleanPref(
        prefs, context.getResources(), R.string.pref_wrap_around_key, switchedValue);
    announceSetting(
        eventId,
        context.getString(switchedValue ? R.string.wrap_around_on : R.string.wrap_around_off),
        getAdjustSelectedSettingGestures());
    showQuickMenuActionOverlay(
        eventId, context.getString(switchedValue ? R.string.value_on : R.string.value_off));
  }

  /** Turns the braille keyboard's "Tablet held up faces away" setting on or off. */
  private void switchTabletHeldUpFacesAwayOnOrOff(EventId eventId) {
    boolean switchedValue = BrailleKeyboardSettings.toggleTabletHeldUpFacesAway(context);
    announceSetting(
        eventId,
        context.getString(
            switchedValue
                ? R.string.tablet_held_up_faces_away_on
                : R.string.tablet_held_up_faces_away_off),
        getAdjustSelectedSettingGestures());
    showQuickMenuActionOverlay(
        eventId, context.getString(switchedValue ? R.string.value_on : R.string.value_off));
  }

  private void switchTellingTimeOnOrOff(EventId eventId) {
    analytics.onManuallyChangeSetting(
        context.getString(R.string.pref_speak_time_key), SandFlyAnalytics.TYPE_SELECTOR);

    boolean switchedValue =
        !SharedPreferencesUtils.getBooleanPref(
            prefs,
            context.getResources(),
            R.string.pref_speak_time_key,
            R.bool.pref_tell_time_default);
    SharedPreferencesUtils.putBooleanPref(
        prefs, context.getResources(), R.string.pref_speak_time_key, switchedValue);
    String announcementText;
    if (switchedValue) {
      announcementText = context.getString(R.string.speak_time_on);
    } else {
      announcementText = context.getString(R.string.speak_time_off);
    }
    announceSetting(eventId, announcementText, getAdjustSelectedSettingGestures());
    showQuickMenuActionOverlay(
        eventId, context.getString(switchedValue ? R.string.value_on : R.string.value_off));
  }

  /**
   * Says the action after or before the one last said among those {@code control} lists for the
   * focused item, which double-tap then runs, as the Actions reading control does.
   */
  private void changeScriptAction(EventId eventId, ScriptReadingControl control, boolean isNext) {
    @Nullable AccessibilityNodeInfoCompat node =
        accessibilityFocusMonitor.getAccessibilityFocus(false);
    List<ScriptItemAction> actions =
        node == null ? new ArrayList<>() : control.actionsFor(node);
    if (actions.isEmpty()) {
      chosenScriptAction = null;
      announceSetting(
          eventId, context.getString(R.string.no_action_available), getSelectSettingGestures());
      return;
    }
    int index = -1;
    for (int i = 0; i < actions.size(); i++) {
      if (actions.get(i).getTitle().equals(chosenScriptAction)) {
        index = i;
        break;
      }
    }
    int next =
        index < 0
            ? (isNext ? 0 : actions.size() - 1)
            : ValueSteps.step(index, actions.size(), isNext);
    String title = actions.get(next).getTitle();
    chosenScriptAction = title;
    doubleTapArmed = true;
    requestServiceHandlesDoubleTap(eventId, true);
    announceSetting(eventId, title, context.getString(R.string.use_action_hint));
    showQuickMenuActionOverlay(eventId, title);
  }

  /** Runs the action {@code control} last said for the focused item. */
  private boolean runScriptAction(ScriptReadingControl control) {
    @Nullable String title = chosenScriptAction;
    @Nullable AccessibilityNodeInfoCompat node =
        accessibilityFocusMonitor.getAccessibilityFocus(false);
    if (title == null || node == null) {
      return false;
    }
    for (ScriptItemAction action : control.actionsFor(node)) {
      if (action.getTitle().equals(title)) {
        action.run();
        return true;
      }
    }
    return false;
  }

  private void changeAction(EventId eventId, boolean isNext) {
    CharSequence displayText;
    @Nullable AccessibilityNodeInfoCompat node =
        accessibilityFocusMonitor.getAccessibilityFocus(false);
    if (node != null) {
      List<ContextMenuItem> menuItems = new ArrayList<>();
      int currentActionIndex = populateActionItemsForNode(node, menuItems);
      int actionSize = menuItems.size();
      if (actionSize == 0) {
        // Actions stayed on an item without actions, such as after focus moved without the
        // reading control being matched. The swipe uses the reading control that Actions replaced
        // automatically, unless the user selected Actions with automatic changes off.
        if (!keepsChosenActions(ACTIONS)
            && settingToRestore != null
            && settingToRestore != ACTIONS
            && canRestore(settingToRestore)) {
          restoreSetting();
          adjustSelectedSetting(eventId, isNext);
          return;
        }
        announceSetting(
            eventId, context.getString(R.string.no_action_available), getSelectSettingGestures());
        return;
      }
      final ContextMenuItem item;
      if (currentActionIndex == -1) {
        item = menuItems.get(0);
      } else {
        item = menuItems.get(ValueSteps.step(currentActionIndex, actionSize, isNext));
      }
      currentActionId = item.getContextMenuItemId();
      displayText = item.getTitle();

      if (currentActionId.itemId() == AccessibilityNodeInfoCompat.ACTION_CLICK) {
        requestServiceHandlesDoubleTap(eventId, false);
      } else {
        // Actions request FLAG_SERVICE_HANDLES_DOUBLE_TAP to allow triggering by double-tap.
        requestServiceHandlesDoubleTap(eventId, true);
      }

      if (displayText == null) {
        displayText = context.getString(R.string.value_unlabelled);
      }

      announceSetting(
          eventId,
          displayText,
          item.getItemId() == R.id.typo_suggestions_menu
              ? context.getString(R.string.use_spelling_suggestion_hint)
              : context.getString(R.string.use_action_hint));
      showQuickMenuActionOverlay(eventId, displayText);
    } else {
      // Actions, kept with Change reading control automatically off, with nothing focused.
      announceSetting(
          eventId, context.getString(R.string.no_action_available), getSelectSettingGestures());
    }
  }

  /**
   * Populate eligible actions for the node. If this node doesn't have any eligible actions, search
   * it parents until eligible actions are found or until all the parents are searched.
   *
   * @param node current node.
   * @param menuItems list of eligible action.
   * @return the index of the action that has the same id with {@code currentActionIndex}, otherwise
   *     -1
   */
  private int populateActionItemsForNode(
      @Nullable AccessibilityNodeInfoCompat node, List<ContextMenuItem> menuItems) {
    if (node == null) {
      return -1;
    }

    List<ContextMenuItem> actions =
        nodeMenuCreator.getNodeMenuByRule(
            RULE_CUSTOM_ACTION, context, node, /* includeAncestors= */ true);
    if (actions.isEmpty()) {
      return -1;
    }

    // Add default action ACTION_CLICK to the menu.
    menuItems.add(
        ContextMenu.createMenuItem(
            context,
            Menu.NONE,
            AccessibilityNodeInfoCompat.ACTION_CLICK,
            Menu.NONE,
            context.getString(R.string.shortcut_perform_click_action)));

    menuItems.addAll(actions);
    int currentActionIndex = indexOfChosenAction(actionIds(menuItems), currentActionId);
    // Without the chosen action, point to the default action "Click".
    return Math.max(currentActionIndex, 0);
  }

  private boolean isContextualSetting(Setting setting) {
    if (setting == null) {
      return false;
    }
    return contextualSettings.stream().anyMatch((s) -> s.getSetting() == setting);
  }

  private boolean isContextualSettingNotSupported(
      Setting setting, AccessibilityNodeInfoCompat node) {
    if (setting == null) {
      return false;
    }
    return contextualSettings.stream()
        .anyMatch((s) -> s.getSetting() == setting && !s.isNodeSupportSetting(context, node));
  }

  private void requestServiceHandlesDoubleTap(EventId eventId, boolean enableFlag) {
    if (enableFlag) {
      if (!hasRequestServiceHandlesDoubleTap) {
        pipeline.returnFeedback(
            eventId, Feedback.requestServiceFlag(ENABLE_FLAG, FLAG_SERVICE_HANDLES_DOUBLE_TAP));
        hasRequestServiceHandlesDoubleTap = true;
      }
    } else {
      if (hasRequestServiceHandlesDoubleTap) {
        pipeline.returnFeedback(
            eventId, Feedback.requestServiceFlag(DISABLE_FLAG, FLAG_SERVICE_HANDLES_DOUBLE_TAP));
        hasRequestServiceHandlesDoubleTap = false;
      }
    }
  }

  private Optional<ContextualSetting> findContextualSetting(Setting setting) {
    return contextualSettings.stream().filter((s) -> s.getSetting() == setting).findFirst();
  }

  private Optional<ContextualSetting> getMatchedContextualSettingForActivation(
      Context context, AccessibilityNodeInfoCompat node, List<Setting> hiddenSettings) {
    Optional<ContextualSetting> matchedSetting =
        contextualSettings.stream()
            .filter(
                (s) ->
                    !hiddenSettings.contains(s.getSetting())
                        && s.shouldActivateSetting(context, node)
                        && s.isNodeSupportSetting(context, node))
            .findFirst();
    Optional<ContextualSetting> currentSetting = findContextualSetting(getCurrentSetting(context));
    if (matchedSetting.isPresent()
        && currentSetting.isPresent()
        && currentSetting.get().isNodeSupportSetting(context, node)) {
      int matchedSettingIndex = contextualSettings.indexOf(matchedSetting.get());
      int currentSettingIndex = contextualSettings.indexOf(currentSetting.get());
      if (currentSettingIndex >= 0 && currentSettingIndex < matchedSettingIndex) {
        // The current setting still works and has higher priority than the matched setting, so no
        // need to activate the matched setting.
        LogUtils.w(
            TAG,
            "Return, the current setting %s has higher priority than the matched setting %s.",
            currentSetting,
            matchedSetting);
        return Optional.empty();
      }
    }
    return matchedSetting;
  }

  /**
   * Resets the selector and removes non-useful preferences.
   *
   * <p>Resets the setting to granularity to ensure the behavior is the same as before.
   */
  public static void resetSelectorPreferences(Context context) {
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(context);

    // Remove legacy preferences
    String hasActivated = context.getString(R.string.pref_selector_first_time_activation_key);
    if (prefs.contains(hasActivated)) {
      prefs.edit().remove(hasActivated).apply();
      removeLegacyPreference(context);
    }
    String selectorActivationKey = context.getString(R.string.pref_selector_activation_key);
    if (prefs.contains(selectorActivationKey)) {
      prefs.edit().remove(selectorActivationKey).apply();
    }

    resetSelectedSetting(context);
    assignSelectorShortcuts(context);
    resetSelectorFilterValue(context);
  }

  /** Resets the selected setting to characters, then allows to read by character. */
  private static void resetSelectedSetting(Context context) {
    Setting defaultGranularitySetting = Setting.GRANULARITY_CHARACTERS;
    SharedPreferencesUtils.getSharedPreferences(context)
        .edit()
        .putString(
            context.getString(R.string.pref_current_selector_setting_key),
            context.getString(defaultGranularitySetting.prefValueResId))
        .putBoolean(context.getString(defaultGranularitySetting.prefKeyResId), true)
        .apply();
  }

  /** Assigns selector shortcuts by default. */
  private static void assignSelectorShortcuts(Context context) {
    String[] initialSelectorGestures =
        context.getResources().getStringArray(R.array.initial_selector_gestures);
    String[] selectorShortcutValues =
        context.getResources().getStringArray(R.array.selector_shortcut_values);

    if (initialSelectorGestures.length != selectorShortcutValues.length) {
      return;
    }

    Editor editor = SharedPreferencesUtils.getSharedPreferences(context).edit();
    for (int i = 0; i < initialSelectorGestures.length; i++) {
      // Assigns selector shortcuts to gestures.
      editor.putString(initialSelectorGestures[i], selectorShortcutValues[i]);
    }
    editor.apply();
  }

  private static void resetSelectorFilterValue(Context context) {
    Editor editor = SharedPreferencesUtils.getSharedPreferences(context).edit();
    for (Setting setting : Setting.values()) {
      editor.putBoolean(
          context.getString(setting.prefKeyResId),
          context.getResources().getBoolean(setting.defaultValueResId));
    }
    editor.apply();
  }

  /**
   * Removes selector/non-selector saved shortcuts.
   *
   * <p>From 9.0, the selector is always on and the backup preferences are unnecessary.
   *
   * <p>The method is for upgrading from a version earlier than 9.0.
   */
  private static void removeLegacyPreference(Context context) {
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(context);
    String[] gestureShortcutKeys =
        context.getResources().getStringArray(R.array.pref_shortcut_keys);
    String selectorSavedKeySuffix = context.getString(R.string.pref_selector_saved_gesture_suffix);
    String notSelectorSavedKeySuffix =
        context.getString(R.string.pref_not_selector_saved_gesture_suffix);

    // Iterates through all the gestures and their shortcut assignments.
    for (String gestureShortcutKey : gestureShortcutKeys) {
      SharedPreferencesUtils.remove(
          prefs,
          gestureShortcutKey + selectorSavedKeySuffix,
          gestureShortcutKey + notSelectorSavedKeySuffix);
    }
  }

  private void showQuickMenuOverlay(EventId eventId, @Nullable CharSequence message) {
    String selectPreviousSetting =
        context.getString(R.string.shortcut_value_select_previous_setting);
    String selectNextSetting = context.getString(R.string.shortcut_value_select_next_setting);

    if (FormFactorUtils.isAndroidWear()) {
      // Watch never uses multi-finger and won't show surrounding icons.
      pipeline.returnFeedback(
          eventId,
          Feedback.showSelectorUI(
              SELECTOR_MENU_ITEM_OVERLAY_SINGLE_FINGER, message, /* showIcon= */ false));
    } else if (FormFactorUtils.isAndroidXr()) {
      // XR doesn't uses multi-finger gestures and won't show surrounding icons.
      pipeline.returnFeedback(
          eventId,
          Feedback.showSelectorUI(
              SELECTOR_MENU_ITEM_OVERLAY_SINGLE_FINGER, message, /* showIcon= */ false));
    } else if (FeatureSupport.isMultiFingerGestureSupported()
        && selectPreviousSetting.equals(
            GestureLayout.read(
                context, prefs, context.getString(R.string.pref_shortcut_3finger_swipe_left_key), context.getString(R.string.pref_shortcut_3finger_swipe_left_default)))
        && selectNextSetting.equals(
            GestureLayout.read(
                context, prefs, context.getString(R.string.pref_shortcut_3finger_swipe_right_key), context.getString(R.string.pref_shortcut_3finger_swipe_right_default)))) {
      // Shows a selector overlay with 3-finger swipe left/right gesture icons.
      pipeline.returnFeedback(
          eventId,
          Feedback.showSelectorUI(
              SELECTOR_MENU_ITEM_OVERLAY_MULTI_FINGER, message, /* showIcon= */ true));
    } else {
      boolean isSwipeUpDownAndDownUpForSelector =
          selectPreviousSetting.equals(
                  GestureLayout.read(
                context, prefs, context.getString(R.string.pref_shortcut_up_and_down_key), context.getString(R.string.pref_shortcut_up_and_down_default)))
              && selectNextSetting.equals(
                  GestureLayout.read(
                context, prefs, context.getString(R.string.pref_shortcut_down_and_up_key), context.getString(R.string.pref_shortcut_down_and_up_default)));
      // Shows a selector overlay with swipe up-down/down-up gesture icons if swiping
      // up-down/down-up gestures are for selecting selector items. Otherwise, shows a selector
      // overlay without gesture icons.
      pipeline.returnFeedback(
          eventId,
          Feedback.showSelectorUI(
              SELECTOR_MENU_ITEM_OVERLAY_SINGLE_FINGER,
              message,
              isSwipeUpDownAndDownUpForSelector));
    }
  }

  private void showQuickMenuActionOverlay(EventId eventId, CharSequence message) {
    showQuickMenuActionOverlay(eventId, message, Item.ITEM_UNSPECIFIED);
  }

  private void showQuickMenuActionOverlay(
      EventId eventId, CharSequence message, SandFlyUI.Item item) {
    if (actorState.getDimScreen().isDimmingEnabled()) {
      // No need to show the UI when the screen is dimming.
      return;
    }

    String selectedSettingPreviousAction =
        context.getString(R.string.shortcut_value_selected_setting_previous_action);
    String selectedSettingNextAction =
        context.getString(R.string.shortcut_value_selected_setting_next_action);
    boolean isSwipeUpDownForSelector =
        !FormFactorUtils.isAndroidWear()
            && selectedSettingPreviousAction.equals(
                GestureLayout.read(
                context, prefs, context.getString(R.string.pref_shortcut_up_key), context.getString(R.string.pref_shortcut_up_default)))
            && selectedSettingNextAction.equals(
                GestureLayout.read(
                context, prefs, context.getString(R.string.pref_shortcut_down_key), context.getString(R.string.pref_shortcut_down_default)));
    // Shows a selector overlay with swipe up/down gesture icons if swiping up/down gestures are
    // for adjusting selected settings. Otherwise, shows a selector overlay without gesture icons.
    pipeline.returnFeedback(
        eventId,
        Feedback.showSelectorUI(
            SELECTOR_ITEM_ACTION_OVERLAY, message, isSwipeUpDownForSelector, item));
  }
}
