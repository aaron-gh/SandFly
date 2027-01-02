/*
 * Copyright (C) 2015 Google Inc.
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

package io.github.aaron_gh.sandfly.screenreader.gesture;

import static android.accessibilityservice.AccessibilityService.GESTURE_DOUBLE_TAP_AND_HOLD;
import static android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_ACCESSIBILITY_ALL_APPS;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.AdjustVolume.Action.DECREASE_VOLUME;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.AdjustVolume.Action.INCREASE_VOLUME;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.AdjustVolume.StreamType.STREAM_TYPE_ACCESSIBILITY;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.BrailleDisplay.Action.TOGGLE_BRAILLE_DISPLAY_ON_OR_OFF;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.ContinuousRead.Action.START_AT_CURSOR;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.ContinuousRead.Action.START_AT_CURSOR_BY_READING_CONTROL;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.ContinuousRead.Action.START_AT_TOP;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.DimScreen.Action.BRIGHTEN;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.DimScreen.Action.DIM;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.CLEAR_SELECTION;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.APPEND_COPY;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.COPY;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.CURSOR_TO_BEGINNING;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.CURSOR_TO_END;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.CUT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.END_SELECT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.INSERT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.PASTE;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.CLEAR_TEXT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.SELECT_ALL;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.EditText.Action.START_SELECT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.CLICK_CURRENT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.DOUBLE_CLICK_CURRENT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.LONG_CLICK_CURRENT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.TOUCH_CLICK_CURRENT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.CLICK_NODE;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.NEXT_GRANULARITY;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.NEXT_PAGE;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.PREVIOUS_GRANULARITY;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.TEXT_END;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.TEXT_START;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.PREVIOUS_PAGE;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.SCROLL_DOWN;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.SCROLL_LEFT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.SCROLL_RIGHT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.FocusDirection.Action.SCROLL_UP;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.PassThroughMode.Action.PASSTHROUGH_CONFIRM_DIALOG;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Speech.Action.APPEND_LAST;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Speech.Action.COPY_LAST;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Speech.Action.REPEAT_LAST;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Speech.Action.REPEAT_LAST_SLOWER;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Speech.Action.SPELL_LAST;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Speech.Action.TOGGLE_VOICE_FEEDBACK;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.UniversalSearch.Action.CANCEL_SEARCH;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.UniversalSearch.Action.TOGGLE_SEARCH;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.VoiceRecognition.Action.START_LISTENING_IF_SCREEN_NOT_LOCKED;
import static io.github.aaron_gh.sandfly.screenreader.actor.SystemActionPerformer.GLOBAL_ACTION_ACCESSIBILITY_BUTTON;
import static io.github.aaron_gh.sandfly.screenreader.actor.SystemActionPerformer.GLOBAL_ACTION_ACCESSIBILITY_BUTTON_CHOOSER;
import static io.github.aaron_gh.sandfly.screenreader.actor.SystemActionPerformer.GLOBAL_ACTION_KEYCODE_HEADSETHOOK;
import static io.github.aaron_gh.sandfly.screenreader.actor.SandFlyUIActor.Type.GESTURE_OR_KEYBOARD_ACTION_OVERLAY;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.BRAILLE_COMMAND_PROFILE;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.CONTEXT;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.CUSTOM_ACTION;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.EDITING;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.GESTURE_PROFILE;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.LANGUAGE;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.SETTINGS_PROFILE;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.SPLIT_SCREEN;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.TEXT_ENTITIES;
import static io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager.MenuId.VOICE_PROFILE;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.ANNOUNCE_REAL_ACTION;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.UNKNOWN_ANNOUNCEMENT;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_FAKED_SPLIT_TYPING_AND_HOLD;
import static io.github.aaron_gh.sandfly.utils.input.CursorGranularity.DEFAULT;
import static io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker.INPUT_MODE_TOUCH;
import static io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH;
import static io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_BACKWARD;
import static io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_FORWARD;
import static io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_LEFT;
import static io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_RIGHT;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.FingerprintGestureController;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.recognition.PictureDescriptionActivity;
import io.github.aaron_gh.sandfly.screenreader.report.AiResponseReport;
import io.github.aaron_gh.sandfly.screenreader.ActorState;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Feedback.GeminiRequest;
import io.github.aaron_gh.sandfly.screenreader.Feedback.SandFlyUI;
import io.github.aaron_gh.sandfly.screenreader.Feedback.SandFlyUI.Item;
import io.github.aaron_gh.sandfly.screenreader.Feedback.TriggerIntent.Action;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.commands.AppGestureFragment;
import io.github.aaron_gh.sandfly.screenreader.commands.ItemGestureRuleFragment;
import io.github.aaron_gh.sandfly.screenreader.commands.GestureListFragment;
import io.github.aaron_gh.sandfly.screenreader.commands.ButtonCommands;
import io.github.aaron_gh.sandfly.screenreader.commands.Commands;
import io.github.aaron_gh.sandfly.screenreader.screengrid.ScreenGrid;
import io.github.aaron_gh.sandfly.screenreader.commands.RemovedCommands;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.actor.ContinuousCopy;
import io.github.aaron_gh.sandfly.screenreader.appwidgets.AppWidgetCommands;
import io.github.aaron_gh.sandfly.screenreader.appwidgets.AppWidgetReader;
import io.github.aaron_gh.sandfly.screenreader.appwidgets.AppWidgetStore;
import io.github.aaron_gh.sandfly.screenreader.appwidgets.SavedWidget;
import io.github.aaron_gh.sandfly.screenreader.actor.DocumentEdgeEdit;
import io.github.aaron_gh.sandfly.screenreader.actor.ImageSharer;
import io.github.aaron_gh.sandfly.screenreader.actor.ScreenTextReader;
import io.github.aaron_gh.sandfly.screenreader.actor.SubtitleReader;
import io.github.aaron_gh.sandfly.screenreader.actor.SpeechRateAndPitchActor;
import io.github.aaron_gh.sandfly.screenreader.actor.SystemActionPerformer;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics;
import io.github.aaron_gh.sandfly.screenreader.backup.SettingsProfiles;
import io.github.aaron_gh.sandfly.screenreader.commands.CommandMenus;
import io.github.aaron_gh.sandfly.screenreader.commands.MenuCommands;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.radial.RadialMenuController;
import io.github.aaron_gh.sandfly.screenreader.dialog.WordSelectionDialog;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorPhoneticLetters;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.EditCommandField;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusFeedbackMapper;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.HomeScreenPages;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.NavigationTarget;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.TextInsideItemsSetting;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.interpreter.ScreenStateMonitor;
import io.github.aaron_gh.sandfly.screenreader.blackberry.BlackBerryMode;
import io.github.aaron_gh.sandfly.screenreader.blackberry.BlackBerryModeDialog;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping.SandFlyAction;
import io.github.aaron_gh.sandfly.screenreader.interpreters.AccessibilityFocusInterpreter;
import io.github.aaron_gh.sandfly.screenreader.macros.MacroRecorder;
import io.github.aaron_gh.sandfly.screenreader.macros.MacroRunner;
import io.github.aaron_gh.sandfly.screenreader.macros.Macros;
import io.github.aaron_gh.sandfly.screenreader.macros.MacrosFragment;
import io.github.aaron_gh.sandfly.screenreader.menurules.RuleTextFormatting;
import io.github.aaron_gh.sandfly.screenreader.math.MathEditor;
import io.github.aaron_gh.sandfly.screenreader.math.MathExplorer;
import io.github.aaron_gh.sandfly.screenreader.monitor.BatteryMonitor;
import io.github.aaron_gh.sandfly.screenreader.monitor.BluetoothBattery;
import io.github.aaron_gh.sandfly.screenreader.monitor.VolumeMonitor;
import io.github.aaron_gh.sandfly.screenreader.monitor.VolumeMonitor.VolumeChangedListener;
import io.github.aaron_gh.sandfly.screenreader.monitor.VolumeNames;
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationReader;
import io.github.aaron_gh.sandfly.screenreader.notifications.SpokenSchedules;
import io.github.aaron_gh.sandfly.screenreader.quicksettings.TileCommands;
import io.github.aaron_gh.sandfly.screenreader.placemarkers.PlaceMarkerCommands;
import io.github.aaron_gh.sandfly.screenreader.recognition.LiveRecognition;
import io.github.aaron_gh.sandfly.screenreader.scripting.ItemInspector;
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptCommands;
import io.github.aaron_gh.sandfly.screenreader.scripting.Scripts;
import io.github.aaron_gh.sandfly.screenreader.calls.AnswerCall;
import io.github.aaron_gh.sandfly.screenreader.calls.CallNotifications;
import io.github.aaron_gh.sandfly.screenreader.calls.CallerAnnouncer;
import io.github.aaron_gh.sandfly.screenreader.calls.EndCall;
import io.github.aaron_gh.sandfly.screenreader.actor.voicecommands.VoiceEditing;
import io.github.aaron_gh.sandfly.screenreader.dictation.AiDictation;
import io.github.aaron_gh.sandfly.screenreader.dictation.CorrectFieldCommand;
import io.github.aaron_gh.sandfly.screenreader.directtouch.DirectTouchController;
import io.github.aaron_gh.sandfly.screenreader.doubletaptaps.DoubleTapTapsApps;
import io.github.aaron_gh.sandfly.screenreader.keyboard.CtrlToApps;
import io.github.aaron_gh.sandfly.screenreader.clipboard.ClipboardHistoryOverlay;
import io.github.aaron_gh.sandfly.screenreader.itemmonitor.ItemMonitor;
import io.github.aaron_gh.sandfly.screenreader.speech.SpeechEarpiece;
import io.github.aaron_gh.sandfly.screenreader.speechdictionary.SpeechDictionary;
import io.github.aaron_gh.sandfly.screenreader.speechhistory.SpeechHistoryFragment;
import io.github.aaron_gh.sandfly.screenreader.granularediting.CharacterCount;
import io.github.aaron_gh.sandfly.screenreader.granularediting.TextFieldContents;
import io.github.aaron_gh.sandfly.screenreader.granularediting.GranularEditing;
import io.github.aaron_gh.sandfly.screenreader.applauncher.BrailleScreenInput;
import io.github.aaron_gh.sandfly.screenreader.applauncher.BrailleScreenInputHost;
import io.github.aaron_gh.sandfly.screenreader.braille.SandFlyForBrailleUtils;
import io.github.aaron_gh.sandfly.screenreader.braille.BrailleSpeechOutput;
import io.github.aaron_gh.sandfly.screenreader.keypresses.KeyPresses;
import io.github.aaron_gh.sandfly.screenreader.braillecommands.BrailleCommands;
import io.github.aaron_gh.sandfly.screenreader.handwriting.HandwritingAppLauncher;
import io.github.aaron_gh.sandfly.screenreader.applauncher.KeyboardAppSearch;
import io.github.aaron_gh.sandfly.screenreader.handwriting.HandwritingCommand;
import io.github.aaron_gh.sandfly.screenreader.handwriting.HandwritingKeyboardHost;
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.GestureKeys;
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.NvdaRemote;
import io.github.aaron_gh.sandfly.screenreader.sandflyai.ProHooks;
import io.github.aaron_gh.sandfly.screenreader.sandflyai.SandflyAi;
import io.github.aaron_gh.sandfly.screenreader.speech.LanguageSwitchCommands;
import io.github.aaron_gh.sandfly.screenreader.selector.ReadingControlLists;
import io.github.aaron_gh.sandfly.screenreader.translation.TranslateCommand;
import io.github.aaron_gh.sandfly.screenreader.translation.TranslateFieldCommand;
import io.github.aaron_gh.sandfly.screenreader.selector.ReadingControlCommands;
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController;
import io.github.aaron_gh.sandfly.screenreader.selector.TypingMethodControl;
import io.github.aaron_gh.sandfly.screenreader.preference.base.TypingMethodPrefFragment.TypingMethodPref;
import io.github.aaron_gh.sandfly.screenreader.speech.VoiceProfileNames;
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.AnnounceType;
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting;
import io.github.aaron_gh.sandfly.screenreader.selector.SwipeValueDirection;
import io.github.aaron_gh.sandfly.screenreader.status.StatusItem;
import io.github.aaron_gh.sandfly.screenreader.status.StatusReader;
import io.github.aaron_gh.sandfly.screenreader.status.StatusSettings;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.TrainingActivity;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.content.TutorialGestureUses;
import io.github.aaron_gh.sandfly.screenreader.trainer.GestureTrainerHooks;
import io.github.aaron_gh.sandfly.screenreader.tutorial.TutorialHooks;
import io.github.aaron_gh.sandfly.screenreader.utils.DateTimeUtils;
import io.github.aaron_gh.sandfly.screenreader.utils.TimeAnnouncement;
import io.github.aaron_gh.sandfly.screenreader.utils.DebugProperties;
import io.github.aaron_gh.sandfly.screenreader.utils.FocusIndicatorUtils;
import io.github.aaron_gh.sandfly.screenreader.utils.GeminiCommandUtils;
import io.github.aaron_gh.sandfly.screenreader.keyboard.CharacterChooser;
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyComboManager;
import io.github.aaron_gh.sandfly.screenreader.keyboard.SandFlyKeyboardHost;
import io.github.aaron_gh.sandfly.screenreader.labeling.LabelDialogManager;
import io.github.aaron_gh.sandfly.screenreader.labeling.SandFlyLabelManager;
import io.github.aaron_gh.sandfly.screenreader.listreading.ListReading;
import io.github.aaron_gh.sandfly.screenreader.keyboard.NextKeyboard;
import io.github.aaron_gh.sandfly.screenreader.overview.PreviousApp;
import io.github.aaron_gh.sandfly.screenreader.overview.RecentAppSteps;
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.monitor.RecentUserInput;
import io.github.aaron_gh.sandfly.screenreader.touchlock.TouchLock;
import io.github.aaron_gh.sandfly.utils.output.OutputMute;
import io.github.aaron_gh.sandfly.utils.KeepScreenOn;
import io.github.aaron_gh.sandfly.utils.KeyboardUtils;
import io.github.aaron_gh.sandfly.utils.labeling.Label;
import io.github.aaron_gh.sandfly.utils.labeling.LabelManager;
import io.github.aaron_gh.sandfly.utils.Performance;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.StringBuilderUtils;
import io.github.aaron_gh.sandfly.utils.TreeDebug;
import io.github.aaron_gh.sandfly.utils.TreeDebugRenderer;
import io.github.aaron_gh.sandfly.utils.WindowUtils;
import io.github.aaron_gh.sandfly.utils.gestures.GestureConfiguration;
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold;
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity;
import io.github.aaron_gh.sandfly.utils.input.ScrollEventInterpreter;
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem;
import io.github.aaron_gh.sandfly.utils.output.GestureSpeechTiming;
import io.github.aaron_gh.sandfly.utils.output.SpeechController;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;
import io.github.aaron_gh.sandfly.utils.output.SpeechControllerImpl;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.common.collect.ImmutableMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.function.Consumer;
import java.util.Map;
import java.util.Set;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Class to handle incoming gestures to TalkBack. Make sure tutorial still works TODO: Map
 * actions to ints, and store in a map that changes with prefs
 */
public class GestureController {

  private static final String LOG_TAG = "GestureController";

  private static final String BRAILLE_NOTES_ACTIVITY =
      "io.github.aaron_gh.sandfly.braille.brailledisplay.notes.BrailleNotesActivity";

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Member variables

  private final SandFlyService service;
  private final Pipeline.FeedbackReturner pipeline;
  private final ActorState actorState;
  private final ListMenuManager menuManager;
  private final SelectorController selectorController;
  private final AccessibilityFocusMonitor accessibilityFocusMonitor;
  private final AccessibilityFocusInterpreter accessibilityFocusInterpreter;
  // The item that Copy and Add to clipboard use instead of the focused one, while a menu item runs.
  private @Nullable AccessibilityNodeInfoCompat copyTarget;
  // While a command typed in braille runs, the commands it runs in turn, such as the command a
  // reading control's Activate runs, run over input overlays as it does.
  private boolean runningBrailleCommand;
  private final GestureShortcutMapping gestureShortcutMapping;
  private final SandFlyAnalytics analytics;
  private final VolumeMonitor volumeMonitor;
  private final BatteryMonitor batteryMonitor;
  private final StatusReader statusReader;
  private final SpeechRateAndPitchActor speechRateAndPitchActor;
  private final SpeechControllerImpl speaker;
  private final ScreenStateMonitor.State screenState;
  private final ProcessorPhoneticLetters processorPhoneticLetters;
  private final ListEdgeScroller listEdgeScroller;
  private final PullToRefresh pullToRefresh;
  private final SwipeUp swipeUp;
  private final HandwritingCommand handwritingCommand;
  private final TranslateCommand translateCommand;
  private final TranslateFieldCommand translateFieldCommand;
  private final CorrectFieldCommand correctFieldCommand;
  private final HandwritingAppLauncher handwritingAppLauncher;
  private final BrailleScreenInput brailleScreenInput;
  private final AiDictation dictation;
  private final ScreenTextReader screenTextReader;
  private final SubtitleReader subtitleReader;
  // For Speak position. Set once the service has made them.
  private @Nullable ScrollEventInterpreter scrollEventInterpreter;
  private @Nullable TextTraversalTracker textTraversalTracker;

  private final @NonNull Map<Integer, Integer> captureGestureIdToAnnouncements = new HashMap<>();
  // Whether an open training page, such as Practice gestures, takes back-and-forth or angle
  // gestures, so that swipes wait for the lift as if those gestures had commands.
  private static volatile boolean trainingTakesTwoDirectionSwipes;
  // Whether an open training page takes any gesture, so that multi-finger taps wait for a further
  // tap as if the gestures that go on after them had commands.
  private static volatile boolean trainingTakesGestures;
  private final @NonNull Map<Integer, Integer> captureFingerprintGestureIdToAnnouncements =
      new HashMap<>();
  // The gesture whose action is being performed, or NO_GESTURE.
  private int performingGestureId = NO_GESTURE;
  // Whether the action being performed is that of a gesture of the gesture profile in use.
  private boolean performingProfileGesture;
  private static final int NO_GESTURE = -1;

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Constructor methods

  public GestureController(
      SandFlyService service,
      Pipeline.FeedbackReturner pipeline,
      ActorState actorState,
      ListMenuManager menuManager,
      SelectorController selectorController,
      AccessibilityFocusMonitor accessibilityFocusMonitor,
      AccessibilityFocusInterpreter accessibilityFocusInterpreter,
      GestureShortcutMapping gestureShortcutMapping,
      SandFlyAnalytics analytics,
      VolumeMonitor volumeMonitor,
      BatteryMonitor batteryMonitor,
      StatusReader statusReader,
      SpeechRateAndPitchActor speechRateAndPitchActor,
      SpeechControllerImpl speaker,
      ScreenStateMonitor.State screenState,
      ProcessorPhoneticLetters processorPhoneticLetters) {
    if (pipeline == null) {
      throw new IllegalStateException();
    }
    if (menuManager == null) {
      throw new IllegalStateException();
    }
    if (selectorController == null) {
      throw new IllegalStateException();
    }

    this.pipeline = pipeline;
    this.actorState = actorState;
    this.menuManager = menuManager;
    this.service = service;
    this.selectorController = selectorController;
    this.accessibilityFocusMonitor = accessibilityFocusMonitor;
    this.accessibilityFocusInterpreter = accessibilityFocusInterpreter;
    this.gestureShortcutMapping = gestureShortcutMapping;
    this.analytics = analytics;
    this.volumeMonitor = volumeMonitor;
    this.batteryMonitor = batteryMonitor;
    this.statusReader = statusReader;
    this.speechRateAndPitchActor = speechRateAndPitchActor;
    this.speaker = speaker;
    this.screenState = screenState;
    this.processorPhoneticLetters = processorPhoneticLetters;
    listEdgeScroller = new ListEdgeScroller(service, pipeline, accessibilityFocusMonitor);
    pullToRefresh = new PullToRefresh(service, pipeline, accessibilityFocusMonitor);
    swipeUp = new SwipeUp(service);
    handwritingCommand = new HandwritingCommand(service, pipeline, actorState, selectorController);
    handwritingAppLauncher = new HandwritingAppLauncher(service, pipeline, actorState);
    brailleScreenInput = new BrailleScreenInput(service, pipeline, actorState, new BrailleHost());
    translateCommand = new TranslateCommand(service);
    translateFieldCommand =
        new TranslateFieldCommand(service, pipeline, menuManager, translateCommand);
    correctFieldCommand = new CorrectFieldCommand(service, pipeline);
    dictation = new AiDictation(service, pipeline);
    screenTextReader = new ScreenTextReader(service, pipeline);
    subtitleReader = new SubtitleReader(service, pipeline);
  }

  /** Stops what gestures started that is still going on. */
  public void shutdown() {
    listEdgeScroller.cancel();
    pullToRefresh.cancel();
    swipeUp.cancel();
    SidewaysSwipe.cancel();
    PdfViewSwipe.cancel();
    LauncherFling.cancel(/* runFallback= */ false);
    handwritingCommand.shutdown();
    handwritingAppLauncher.shutdown();
    brailleScreenInput.shutdown();
    translateCommand.shutdown();
    translateFieldCommand.shutdown();
    correctFieldCommand.shutdown();
    // Before dictation, whose shutdown answers the recording of voice editing.
    VoiceEditing.shutdown();
    dictation.shutdown();
    screenTextReader.shutdown();
    subtitleReader.shutdown();
    QuickTasks.stop();
  }

  /**
   * Stops scrolling to the top or bottom, and swipes still waiting, when the user touches the
   * screen or presses a key.
   */
  public void onUserInputStarted() {
    listEdgeScroller.cancel();
    pullToRefresh.cancel();
    swipeUp.cancel();
    SidewaysSwipe.cancel();
    PdfViewSwipe.cancel();
    // A fling still waiting moves the page with the page action instead.
    LauncherFling.cancel(/* runFallback= */ true);
    selectorController.cancelPageScroll();
  }

  ////////////////////////////////////////////////////////////////////////////////////////////////
  // Screen-swipe-shortcut methods

  /**
   * Maps fingerprint gesture Id to TalkBack action.
   *
   * @param gesture Fingerprint gesture Id
   * @return Mapped action shortcut
   */
  private String actionFromFingerprintGesture(int gesture) {
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(service);
    return switch (gesture) {
      case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_UP ->
          GestureLayout.read(
              service,
              prefs,
              service.getString(R.string.pref_shortcut_fingerprint_up_key),
              service.getString(R.string.pref_shortcut_fingerprint_up_default));
      case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_DOWN ->
          GestureLayout.read(
              service,
              prefs,
              service.getString(R.string.pref_shortcut_fingerprint_down_key),
              service.getString(R.string.pref_shortcut_fingerprint_down_default));
      case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_LEFT ->
          GestureLayout.read(
              service,
              prefs,
              service.getString(R.string.pref_shortcut_fingerprint_left_key),
              service.getString(R.string.pref_shortcut_fingerprint_left_default));
      case FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_RIGHT ->
          GestureLayout.read(
              service,
              prefs,
              service.getString(R.string.pref_shortcut_fingerprint_right_key),
              service.getString(R.string.pref_shortcut_fingerprint_right_default));
      default -> service.getString(R.string.shortcut_value_unassigned);
    };
  }

  public void performAction(String action, EventId eventId) {
    performAction(action, eventId, /* automated= */ false);
  }

  /**
   * Runs {@code action} as {@link #performAction} does, with Copy and Add to clipboard using
   * {@code target}, the item focused when a menu opened, instead of the item focused now.
   */
  public void performActionOn(
      String action, @Nullable AccessibilityNodeInfoCompat target, EventId eventId) {
    copyTarget = target;
    try {
      performAction(action, eventId, /* automated= */ false);
    } finally {
      copyTarget = null;
    }
  }

  /** The item that Copy and Add to clipboard use. */
  private @Nullable AccessibilityNodeInfoCompat copySource() {
    return copyTarget != null
        ? copyTarget
        : accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true);
  }

  /** Runs {@code action} for a script or macro, which SandFly Pro's module tells apart. */
  public void performAutomatedAction(String action, EventId eventId) {
    performAction(action, eventId, /* automated= */ true);
  }

  private void performAction(String action, EventId eventId, boolean automated) {
    // Scripts and macros can name a command that another replaced.
    action = RemovedCommands.current(action);
    if (automated
        ? ProHooks.interceptAutomatedCommand(action)
        : ProHooks.interceptCommand(action)) {
      return;
    }
    if (!runningBrailleCommand
        && isInputOverlayShown()
        && !runsOverInputOverlay(action)
        && !runsOverBrailleKeyboard(action)) {
      // A window would open over the braille keyboard, braille input or handwriting.
      LogUtils.d(LOG_TAG, "Not run over an input overlay: [%s]", action);
      pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
      return;
    }
    runAction(action, eventId);
  }

  /** Runs Dictate from the braille keyboard, whose field it types into. */
  public void dictateFromBrailleKeyboard() {
    runAction(service.getString(R.string.shortcut_value_dictate), EVENT_ID_UNTRACKED);
  }

  /**
   * Runs the command saved as {@code value} for a gesture of the handwriting keyboard, as a gesture
   * given it does, if it opens no window: the keyboard covers the screen. Otherwise plays the
   * failure sound. Returns whether it ran.
   */
  public boolean runHandwritingCommand(String value) {
    String action = RemovedCommands.current(value);
    if (!runsOverInputOverlay(action)) {
      LogUtils.d(LOG_TAG, "Not run over the handwriting keyboard: [%s]", action);
      pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.sound(R.raw.complete));
      return false;
    }
    performAction(action, EVENT_ID_UNTRACKED);
    return true;
  }

  /**
   * Whether the on-screen braille keyboard, braille input, the handwriting keyboard or a
   * handwriting overlay is shown.
   */
  private boolean isInputOverlayShown() {
    return service.isOnScreenBrailleKeyboardShown()
        || brailleScreenInput.isShowing()
        || HandwritingKeyboardHost.isTyping()
        || handwritingCommand.isShowing()
        || handwritingAppLauncher.isShowing();
  }

  private @Nullable Set<String> commandsOverInputOverlay;

  /** Whether {@code action} runs while an input overlay is shown: it opens no window. */
  private boolean runsOverInputOverlay(String action) {
    if (commandsOverInputOverlay == null) {
      Set<String> commands = new HashSet<>();
      commands.add(service.getString(R.string.switch_gesture_set));
      for (int id : COMMANDS_OVER_INPUT_OVERLAY) {
        commands.add(service.getString(id));
      }
      commandsOverInputOverlay = commands;
    }
    return commandsOverInputOverlay.contains(action)
        || NavigationGestureActions.isAction(action)
        || ReadingControlCommands.isSelection(action)
        || ReadingControlLists.isCommand(action)
        || ReadingControlCommands.settingOf(action) != null
        || GestureProfiles.isAction(action)
        || VoiceProfileNames.isCommand(action)
        || PlaceMarkerCommands.opensNoWindow(action)
        || AppWidgetCommands.isCommand(action)
        || BrailleCommands.isAction(action)
        || KeyPresses.handles(action);
  }

  /**
   * Whether {@code action} is a script command with {@code overKeyboard} and the on-screen braille
   * keyboard is the only input overlay shown. The command's touches pass through that keyboard
   * only: over braille screen input or handwriting they would type or draw.
   */
  private boolean runsOverBrailleKeyboard(String action) {
    return service.isOnScreenBrailleKeyboardShown()
        && !brailleScreenInput.isShowing()
        && !HandwritingKeyboardHost.isTyping()
        && !handwritingCommand.isShowing()
        && !handwritingAppLauncher.isShowing()
        && ScriptCommands.isCommand(action)
        && Scripts.runsOverKeyboard(action);
  }

  /** Commands that open no window, so they run over the braille keyboard and handwriting. */
  private static final int[] COMMANDS_OVER_INPUT_OVERLAY = {
    R.string.shortcut_value_unassigned,
    R.string.shortcut_value_previous,
    R.string.shortcut_value_next,
    R.string.shortcut_value_move_to_item_below,
    R.string.shortcut_value_move_to_item_above,
    R.string.shortcut_value_move_to_item_left,
    R.string.shortcut_value_move_to_item_right,
    R.string.shortcut_value_first_in_screen,
    R.string.shortcut_value_last_in_screen,
    R.string.shortcut_value_next_granularity,
    R.string.shortcut_value_next_by_navigation_setting,
    R.string.shortcut_value_previous_by_navigation_setting,
    R.string.shortcut_value_previous_granularity,
    R.string.shortcut_value_prev_container,
    R.string.shortcut_value_next_container,
    R.string.shortcut_value_previous_window,
    R.string.shortcut_value_next_window,
    R.string.shortcut_value_scroll_back,
    R.string.shortcut_value_scroll_forward,
    R.string.shortcut_value_scroll_to_top,
    R.string.shortcut_value_scroll_to_bottom,
    R.string.shortcut_value_scroll_up,
    R.string.shortcut_value_scroll_down,
    R.string.shortcut_value_scroll_left,
    R.string.shortcut_value_scroll_right,
    R.string.shortcut_value_refresh,
    R.string.shortcut_value_toggle_browse_mode,
    R.string.shortcut_value_toggle_arrow_key_nav,
    R.string.shortcut_value_toggle_touch_lock,
    R.string.shortcut_value_toggle_keep_screen_on,
    R.string.shortcut_value_row_up,
    R.string.shortcut_value_row_down,
    R.string.shortcut_value_column_left,
    R.string.shortcut_value_column_right,
    R.string.shortcut_value_read_from_top,
    R.string.shortcut_value_read_from_current,
    R.string.shortcut_value_read_from_current_by_reading_control,
    R.string.shortcut_value_perform_click_action,
    R.string.shortcut_value_perform_double_click_action,
    R.string.shortcut_value_touch_click_action,
    R.string.shortcut_value_activate_confirm_button,
    R.string.shortcut_value_activate_cancel_button,
    R.string.shortcut_value_perform_long_click_action,
    R.string.shortcut_value_action_setting_activate_current_action,
    R.string.shortcut_value_select_next_setting,
    R.string.shortcut_value_select_previous_setting,
    R.string.shortcut_value_select_first_setting,
    R.string.shortcut_value_selected_setting_next_action,
    R.string.shortcut_value_selected_setting_previous_action,
    R.string.shortcut_value_next_reading_control_list,
    R.string.shortcut_value_previous_reading_control_list,
    R.string.shortcut_value_back,
    R.string.shortcut_value_home,
    R.string.shortcut_value_lock_screen,
    R.string.shortcut_value_take_screenshot,
    R.string.shortcut_value_answer_call,
    R.string.shortcut_value_end_call,
    R.string.shortcut_value_media_control,
    R.string.shortcut_value_press_key_tab,
    R.string.shortcut_value_press_key_shift_tab,
    R.string.shortcut_value_press_key_escape,
    R.string.shortcut_value_press_key_enter,
    R.string.shortcut_value_press_key_up,
    R.string.shortcut_value_press_key_down,
    R.string.shortcut_value_press_key_left,
    R.string.shortcut_value_press_key_right,
    R.string.shortcut_value_press_key_home,
    R.string.shortcut_value_press_key_end,
    R.string.shortcut_value_press_key_page_up,
    R.string.shortcut_value_press_key_page_down,
    R.string.shortcut_value_press_key_forward_delete,
    R.string.shortcut_value_key_modifier_control,
    R.string.shortcut_value_key_modifier_alt,
    R.string.shortcut_value_key_modifier_shift,
    R.string.shortcut_value_toggle_braille_speech,
    R.string.shortcut_value_dictate_or_media_control,
    R.string.shortcut_value_dictate,
    R.string.shortcut_value_voice_editing,
    R.string.shortcut_value_increase_volume,
    R.string.shortcut_value_decrease_volume,
    R.string.shortcut_value_increase_media_volume,
    R.string.shortcut_value_decrease_media_volume,
    R.string.shortcut_value_next_track,
    R.string.shortcut_value_previous_track,
    R.string.shortcut_value_rewind,
    R.string.shortcut_value_fast_forward,
    R.string.shortcut_value_read_notifications,
    R.string.shortcut_value_toggle_notification_speech,
    R.string.shortcut_value_toggle_time_announcements,
    R.string.shortcut_value_read_last_notification,
    R.string.shortcut_value_stop_notification,
    R.string.shortcut_value_start_selection_mode,
    R.string.shortcut_value_text_start,
    R.string.shortcut_value_text_end,
    R.string.shortcut_value_select_all,
    R.string.shortcut_value_clear_selection,
    R.string.shortcut_value_copy,
    R.string.shortcut_value_add_to_clipboard,
    R.string.shortcut_value_cut,
    R.string.shortcut_value_paste,
    R.string.shortcut_value_copy_last_spoken_phrase,
    R.string.shortcut_value_add_last_spoken_phrase_to_clipboard,
    R.string.shortcut_value_continuous_copy,
    R.string.shortcut_value_submit_text,
    R.string.shortcut_value_new_line,
    R.string.shortcut_value_clear_text,
    R.string.shortcut_value_copy_to_start_of_document,
    R.string.shortcut_value_copy_to_end_of_document,
    R.string.shortcut_value_delete_to_start_of_document,
    R.string.shortcut_value_delete_to_end_of_document,
    R.string.shortcut_value_character_count,
    R.string.shortcut_value_character_count_of_focused_item,
    R.string.shortcut_value_read_text_field,
    R.string.shortcut_value_split_typing,
    // Dictation types through the braille keyboard while it is shown.
    R.string.shortcut_value_dictate,
    R.string.shortcut_value_dictate_or_media_control,
    R.string.shortcut_value_braille_keyboard,
    // Braille commands and app search show over the braille keyboard on purpose.
    R.string.shortcut_value_braille_commands,
    R.string.shortcut_value_braille_app_name,
    R.string.shortcut_value_braille_find_text,
    R.string.shortcut_value_braille_find_next_text,
    R.string.shortcut_value_braille_find_previous_text,
    R.string.shortcut_value_toggle_braille_display,
    R.string.shortcut_value_pause_or_resume_feedback,
    R.string.shortcut_value_toggle_voice_feedback,
    R.string.shortcut_value_control_telling_time,
    R.string.shortcut_value_control_text_formatting,
    R.string.shortcut_value_describe_text_formatting,
    R.string.shortcut_value_announce_current_time_and_date,
    R.string.shortcut_value_speak_current_time,
    R.string.shortcut_value_announce_battery_state,
    R.string.shortcut_value_speak_bluetooth_battery,
    R.string.shortcut_value_say_caller,
    R.string.shortcut_value_announce_status,
    R.string.shortcut_value_announce_current_title,
    R.string.shortcut_value_announce_phonetic_pronunciation,
    R.string.shortcut_value_speak_position,
    R.string.shortcut_value_speak_coordinates,
    R.string.shortcut_value_toggle_list_reading,
    R.string.shortcut_value_toggle_item_monitoring,
    R.string.shortcut_value_toggle_tap_to_move_focus,
    R.string.shortcut_value_copy_item_details,
    R.string.shortcut_value_copy_screen_tree,
    R.string.shortcut_value_repeat_last_spoken_phrase,
    R.string.shortcut_value_repeat_last_spoken_phrase_slower,
    R.string.shortcut_value_spell_last_spoken_phrase,
    R.string.shortcut_value_translate_last_spoken_phrase,
    R.string.shortcut_value_toggle_scripts,
    R.string.shortcut_value_toggle_focus_indicator,
    R.string.shortcut_value_toggle_focus_text_inside_items,
    R.string.shortcut_value_toggle_direct_touch_app,
    R.string.shortcut_value_toggle_double_tap_taps_app,
    R.string.shortcut_value_toggle_ctrl_to_app,
    R.string.shortcut_value_toggle_color_inversion,
    R.string.shortcut_value_toggle_do_not_disturb,
    R.string.shortcut_value_toggle_auto_translation,
    R.string.shortcut_value_toggle_equalizer,
    R.string.shortcut_value_toggle_switch_languages,
    R.string.shortcut_value_toggle_identify_languages_from_words,
    R.string.shortcut_value_toggle_speech_dictionary,
    R.string.shortcut_value_toggle_speech_earpiece,
    R.string.shortcut_value_speech_pitch_decrease,
    R.string.shortcut_value_speech_pitch_increase,
    R.string.shortcut_value_speech_rate_decrease,
    R.string.shortcut_value_speech_rate_increase,
    R.string.shortcut_value_previous_voice_profile,
    R.string.shortcut_value_next_voice_profile,
    R.string.shortcut_value_previous_gesture_profile,
    R.string.shortcut_value_next_gesture_profile,
    R.string.shortcut_value_previous_settings_profile,
    R.string.shortcut_value_next_settings_profile,
    R.string.shortcut_value_toggle_blackberry_mode,
    R.string.shortcut_value_quick_tasks,
    R.string.shortcut_value_previous_braille_command_profile,
    R.string.shortcut_value_next_braille_command_profile,
  };

  /** Whether {@code action} copies, pastes or selects text: its result is command feedback. */
  private boolean isTextEditingAction(String action) {
    return action.equals(service.getString(R.string.shortcut_value_copy))
        || action.equals(service.getString(R.string.shortcut_value_cut))
        || action.equals(service.getString(R.string.shortcut_value_paste))
        || action.equals(service.getString(R.string.shortcut_value_select_all))
        || action.equals(service.getString(R.string.shortcut_value_clear_selection))
        || action.equals(service.getString(R.string.shortcut_value_add_to_clipboard))
        || action.equals(service.getString(R.string.shortcut_value_copy_to_start_of_document))
        || action.equals(service.getString(R.string.shortcut_value_copy_to_end_of_document));
  }

  /** Copy or Delete to start or end of document. */
  private boolean isDocumentEdgeEdit(String action) {
    return action.equals(service.getString(R.string.shortcut_value_copy_to_start_of_document))
        || action.equals(service.getString(R.string.shortcut_value_copy_to_end_of_document))
        || action.equals(service.getString(R.string.shortcut_value_delete_to_start_of_document))
        || action.equals(service.getString(R.string.shortcut_value_delete_to_end_of_document));
  }

  /** Runs {@code action}, over an input overlay as well. */
  private void runAction(String action, EventId eventId) {
    RecentUserInput.mark();
    MacroRecorder.onCommand(service, action);
    Scripts.onCommand(action);
    NotificationReader.onUserAction(isTextEditingAction(action));
    boolean defaultItemNavigation =
        action.equals(service.getString(R.string.shortcut_value_next))
            || action.equals(service.getString(R.string.shortcut_value_previous));
    // Next/previous item explicitly use DEFAULT, independent of the selected reading control.
    // Any command that can use that control still resolves its pending context before it runs.
    if (defaultItemNavigation) selectorController.applyPendingSwitchForDefaultNavigation();
    else selectorController.applyPendingSwitch();
    Performance.getInstance().onPerformAction(eventId, action);
    SandFlyAction actionEvent = gestureShortcutMapping.getActionEvent(action);
    if (actionEvent != null) {
      analytics.onShortcutActionEvent(actionEvent);
    }

    maybeInterruptAllFeedback(action);
    boolean continuousCopyAction =
        action.equals(service.getString(R.string.shortcut_value_continuous_copy));
    if (!continuousCopyAction) {
      // Another command ends a collection, as a touch or key does.
      service.stopContinuousCopy();
    }
    if (action.equals(service.getString(R.string.shortcut_value_dictate))
        || action.equals(service.getString(R.string.shortcut_value_dictate_or_media_control))
        || action.equals(service.getString(R.string.shortcut_value_voice_commands))) {
      // These record speech too, which voice editing does between its commands.
      VoiceEditing.end();
    }
    boolean result = true;
    if (action.equals(service.getString(R.string.switch_gesture_set))) {
      speak(
          service.getString(
              R.string.switch_gesture_set_to,
              gestureShortcutMapping.switchGestureSet(/* isNext= */ true)));
    } else if (action.equals(service.getString(R.string.shortcut_value_split_typing))) {
      accessibilityFocusInterpreter.performSplitTap(EVENT_ID_UNTRACKED);
    } else if (action.equals(service.getString(R.string.shortcut_value_unassigned))) {
      // Do Nothing
    } else if (action.equals(service.getString(R.string.shortcut_value_previous))) {
      result =
          pipeline.returnFeedback(
              eventId,
              Feedback.focusDirection(SEARCH_FOCUS_BACKWARD)
                  // Sets granularity to default because "Previous item" action always moves at
                  // default granularity.
                  .setGranularity(DEFAULT)
                  .setInputMode(INPUT_MODE_TOUCH)
                  .setDefaultToInputFocus(true)
                  .setScroll(true)
                  .setWrap(true));
    } else if (action.equals(service.getString(R.string.shortcut_value_next))) {
      result =
          pipeline.returnFeedback(
              eventId,
              Feedback.focusDirection(SEARCH_FOCUS_FORWARD)
                  // Sets granularity to default because "Next item" action always moves at default
                  // granularity.
                  .setGranularity(DEFAULT)
                  .setInputMode(INPUT_MODE_TOUCH)
                  .setDefaultToInputFocus(true)
                  .setScroll(true)
                  .setWrap(true));
    } else if (action.equals(service.getString(R.string.shortcut_value_next_by_navigation_setting))
        || action.equals(
            service.getString(R.string.shortcut_value_previous_by_navigation_setting))) {
      // By the navigation setting chosen, such as words, as the keyboard's Next by navigation
      // setting moves.
      boolean next =
          action.equals(service.getString(R.string.shortcut_value_next_by_navigation_setting));
      Feedback.FocusDirection.Builder builder =
          Feedback.focusDirection(next ? SEARCH_FOCUS_FORWARD : SEARCH_FOCUS_BACKWARD)
              .setInputMode(INPUT_MODE_TOUCH)
              .setDefaultToInputFocus(true)
              .setScroll(true)
              .setWrap(true);
      CursorGranularity granularity =
          actorState.getDirectionNavigation().getCurrentGranularity();
      if (granularity == CursorGranularity.CONTAINER) {
        builder.setToContainer(true);
      } else if (granularity == CursorGranularity.WINDOWS) {
        builder.setToWindow(true);
      }
      result = pipeline.returnFeedback(eventId, builder);
    } else if (action.equals(service.getString(R.string.shortcut_value_move_to_item_below))) {
      selectorController.moveVertically(eventId, /* isNext= */ true);
    } else if (action.equals(service.getString(R.string.shortcut_value_move_to_item_above))) {
      selectorController.moveVertically(eventId, /* isNext= */ false);
    } else if (action.equals(service.getString(R.string.shortcut_value_move_to_item_left))
        || action.equals(service.getString(R.string.shortcut_value_move_to_item_right))) {
      // The nearest item on screen in that direction, as a D-pad moves.
      boolean left = action.equals(service.getString(R.string.shortcut_value_move_to_item_left));
      result =
          pipeline.returnFeedback(
              eventId,
              Feedback.focusDirection(left ? SEARCH_FOCUS_LEFT : SEARCH_FOCUS_RIGHT)
                  .setGranularity(DEFAULT)
                  .setInputMode(INPUT_MODE_TOUCH)
                  .setDefaultToInputFocus(true)
                  .setScroll(true));
    } else if (OpenAppActions.isAction(action)) {
      result = OpenAppActions.open(service, action);
    } else if (AppShortcutActions.isAction(action)) {
      AppShortcutActions.open(
          service,
          action,
          opened -> {
            if (opened != AppShortcutActions.Opened.YES) {
              pipeline.returnFeedback(
                  EVENT_ID_UNTRACKED,
                  Feedback.requestedSpeech(
                      service.getString(
                          opened == AppShortcutActions.Opened.NEEDS_SHIZUKU
                              ? R.string.app_shortcut_needs_shizuku
                              : R.string.app_shortcut_not_opened)));
              pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.sound(R.raw.complete));
            }
            return kotlin.Unit.INSTANCE;
          });
    } else if (AccessibilityShortcutActions.isAction(action)) {
      AccessibilityShortcutActions.run(
          service,
          action,
          outcome -> {
            if (outcome != AccessibilityShortcutActions.Result.RAN) {
              @Nullable String why =
                  switch (outcome) {
                    case NEEDS_SHIZUKU ->
                        service.getString(
                            R.string.accessibility_shortcut_needs_shizuku,
                            AccessibilityShortcutActions.label(service, action));
                    case SHIZUKU_SERVICE_NOT_STARTED ->
                        service.getString(R.string.shizuku_service_not_started);
                    default -> null;
                  };
              if (why != null) {
                pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.requestedSpeech(why));
              }
              pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.sound(R.raw.complete));
            }
            return kotlin.Unit.INSTANCE;
          });
    } else if (TileCommands.isAction(action)) {
      TileCommands.run(
          service,
          action,
          text -> {
            speak(text);
            return kotlin.Unit.INSTANCE;
          });
    } else if (Commands.keyboardActionOf(service, action) != null) {
      KeyComboManager keyComboManager = service.getKeyComboManager();
      result =
          keyComboManager != null
              && keyComboManager.performKeyboardAction(
                  Commands.keyboardActionOf(service, action), eventId);
    } else if (NavigationGestureActions.isAction(action)) {
      result =
          NavigationGestureActions.perform(
              action,
              pipeline,
              actorState.getDirectionNavigation().hasNavigableWebContent(),
              actorState.getDirectionNavigation().isSelectionModeActive(),
              // In a gesture profile, such as Navigate by text, moves through text stay in the item.
              performingProfileGesture,
              eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_scroll_back))) {
      // At the top of a list, scrolling back pulls it down to refresh, as two fingers do.
      result =
          swipeForVerticalScroll(action)
              || pullToRefresh.pullIfAtTop(eventId)
              || scrollPage(/* forward= */ false, eventId)
              || swipeSidewaysForPageScroll(action);
    } else if (action.equals(service.getString(R.string.shortcut_value_scroll_forward))) {
      result =
          swipeForVerticalScroll(action)
              || scrollPage(/* forward= */ true, eventId)
              || swipeSidewaysForPageScroll(action);
    } else if (action.equals(service.getString(R.string.shortcut_value_scroll_up))) {
      // Scroll up moves the content up, toward the end of the list.
      result =
          swipeForVerticalScroll(action)
              || pipeline.returnFeedback(eventId, Feedback.focusDirection(SCROLL_UP));
    } else if (action.equals(service.getString(R.string.shortcut_value_scroll_down))) {
      // Scroll down moves the content down, toward the top, where it pulls the list to refresh.
      result =
          swipeForVerticalScroll(action)
              || pullToRefresh.pullIfAtTop(eventId)
              || pipeline.returnFeedback(eventId, Feedback.focusDirection(SCROLL_DOWN));
    } else if (action.equals(service.getString(R.string.shortcut_value_scroll_left))) {
      result =
          pipeline.returnFeedback(eventId, Feedback.focusDirection(SCROLL_LEFT))
              || swipeSidewaysOnHomeScreen(action, /* left= */ true);
    } else if (action.equals(service.getString(R.string.shortcut_value_scroll_right))) {
      result =
          pipeline.returnFeedback(eventId, Feedback.focusDirection(SCROLL_RIGHT))
              || swipeSidewaysOnHomeScreen(action, /* left= */ false);
    } else if (action.equals(service.getString(R.string.shortcut_value_first_in_screen))) {
      result = pipeline.returnFeedback(eventId, Feedback.focusTop(INPUT_MODE_TOUCH));
    } else if (action.equals(service.getString(R.string.shortcut_value_last_in_screen))) {
      result = pipeline.returnFeedback(eventId, Feedback.focusBottom(INPUT_MODE_TOUCH));
    } else if (action.equals(service.getString(R.string.shortcut_value_write_reading_control))) {
      handwritingCommand.show();
      result = true;
    } else if (action.equals(service.getString(R.string.shortcut_value_write_app_name))) {
      handwritingAppLauncher.show();
      result = true;
    } else if (action.equals(service.getString(R.string.shortcut_value_braille_app_name))) {
      brailleScreenInput.showApps();
      result = true;
    } else if (action.equals(service.getString(R.string.shortcut_value_keyboard_app_name))) {
      @Nullable KeyboardAppSearch keyboardAppSearch = service.getKeyboardAppSearch();
      if (keyboardAppSearch != null) {
        keyboardAppSearch.show();
        result = true;
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_braille_command_line))) {
      // Typed commands run as voice commands, which aren't available while the screen is locked.
      if (!service.sayIfVoiceCommandsLocked()) {
        brailleScreenInput.showCommandLine();
      }
      result = true;
    } else if (action.equals(service.getString(R.string.shortcut_value_keyboard_command_line))) {
      @Nullable KeyboardAppSearch keyboardAppSearch = service.getKeyboardAppSearch();
      if (keyboardAppSearch != null) {
        if (!service.sayIfVoiceCommandsLocked()) {
          keyboardAppSearch.showCommandLine();
        }
        result = true;
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_braille_speech))) {
      @Nullable Boolean show = BrailleSpeechOutput.toggle(service);
      if (show != null) {
        result =
            pipeline.returnFeedback(
                eventId,
                Feedback.speech(
                    service.getString(
                        show
                            ? R.string.braille_display_shows_speech
                            : R.string.braille_display_shows_focus)));
      }
    } else if (KeyPresses.handles(action)) {
      result =
          KeyPresses.run(
              service, action, said -> pipeline.returnFeedback(eventId, Feedback.speech(said)));
    } else if (action.equals(service.getString(R.string.shortcut_value_braille_commands))) {
      brailleScreenInput.showCommands();
      result = true;
    } else if (action.equals(service.getString(R.string.shortcut_value_braille_find_text))) {
      brailleScreenInput.find(/* forward= */ true, /* wrap= */ true, /* newText= */ true);
    } else if (action.equals(service.getString(R.string.shortcut_value_braille_find_next_text))) {
      brailleScreenInput.find(/* forward= */ true, /* wrap= */ false, /* newText= */ false);
    } else if (action.equals(
        service.getString(R.string.shortcut_value_braille_find_previous_text))) {
      brailleScreenInput.find(/* forward= */ false, /* wrap= */ false, /* newText= */ false);
    } else if (action.equals(service.getString(R.string.shortcut_value_braille_command_profiles))) {
      result =
          menuManager.showMenu(
              BRAILLE_COMMAND_PROFILE, eventId, R.string.no_braille_command_profiles);
    } else if (action.equals(
        service.getString(R.string.shortcut_value_previous_braille_command_profile))) {
      changeBrailleCommandProfile(/* next= */ false);
    } else if (action.equals(
        service.getString(R.string.shortcut_value_next_braille_command_profile))) {
      changeBrailleCommandProfile(/* next= */ true);
    } else if (BrailleCommands.isAction(action)) {
      @Nullable String name =
          BrailleCommands.select(
              service,
              SharedPreferencesUtils.getSharedPreferences(service),
              BrailleCommands.idOf(action));
      result = name != null;
      if (name != null) {
        speak(name);
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_scroll_to_top))) {
      result = listEdgeScroller.scroll(/* toStart= */ true, eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_scroll_to_bottom))) {
      result = listEdgeScroller.scroll(/* toStart= */ false, eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_browse_mode))) {
      KeyComboManager keyComboManager = service.getKeyComboManager();
      result = keyComboManager != null && keyComboManager.toggleBrowseModeByUser();
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_arrow_key_nav))) {
      KeyComboManager keyComboManager = service.getKeyComboManager();
      if (keyComboManager != null) {
        keyComboManager.toggleArrowKeyNav();
      }
      result = keyComboManager != null;
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_touch_lock))) {
      result = TouchLock.toggle();
    } else if (action.equals(
        service.getString(R.string.shortcut_value_toggle_tap_to_move_focus))) {
      // Only SandFly's own gesture detection sees the taps; the mode can always be turned off.
      if (!TapToMoveFocus.isOn() && !SyntheticTouches.isAvailable()) {
        speak(service.getString(R.string.tap_to_move_focus_unavailable));
        result = false;
      } else {
        boolean on = TapToMoveFocus.toggle();
        speak(service.getString(on ? R.string.tap_to_move_focus_on : R.string.tap_to_move_focus_off));
        result = true;
      }
    } else if (action.equals(
        service.getString(R.string.shortcut_value_toggle_explore_by_touch))) {
      Boolean on = service.toggleTouchExplorationByCommand();
      result = on != null;
      if (on != null) {
        speak(
            service.getString(
                on ? R.string.explore_by_touch_now_on : R.string.explore_by_touch_now_off));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_search_emoji))
        || action.equals(service.getString(R.string.shortcut_value_choose_symbol))) {
      result =
          SandFlyKeyboardHost.openChooser(
              action.equals(service.getString(R.string.shortcut_value_search_emoji))
                  ? CharacterChooser.Kind.EMOJI
                  : CharacterChooser.Kind.SYMBOL);
      if (!result) {
        SandFlyKeyboardHost.speak(service.getString(R.string.sandfly_keyboard_needed));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_editing_mode))) {
      result = SandFlyKeyboardHost.toggleEditingMode();
      if (!result) {
        SandFlyKeyboardHost.speak(service.getString(R.string.sandfly_keyboard_needed));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_braille_input))) {
      result = SandFlyKeyboardHost.toggleBrailleInput(service);
    } else if (action.equals(service.getString(R.string.shortcut_value_spell_password_field))) {
      // Only the SandFly keyboard has the text of a password field.
      result = SandFlyKeyboardHost.spellPasswordField();
      if (!result) {
        SandFlyKeyboardHost.speak(service.getString(R.string.sandfly_keyboard_needed));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_next_word_suggestion))
        || action.equals(service.getString(R.string.shortcut_value_previous_word_suggestion))) {
      String said =
          SandFlyKeyboardHost.stepSuggestion(
              action.equals(service.getString(R.string.shortcut_value_next_word_suggestion)));
      result = said != null;
      SandFlyKeyboardHost.speak(
          said != null ? said : service.getString(R.string.sandfly_keyboard_needed));
    } else if (action.equals(service.getString(R.string.shortcut_value_type_word_suggestion))) {
      result = SandFlyKeyboardHost.typeSuggestion();
      if (!result) {
        SandFlyKeyboardHost.speak(service.getString(R.string.sandfly_keyboard_needed));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_next_keyboard_language))
        || action.equals(service.getString(R.string.shortcut_value_previous_keyboard_language))) {
      result =
          SandFlyKeyboardHost.switchLanguage(
              service,
              action.equals(service.getString(R.string.shortcut_value_next_keyboard_language)));
    } else if (action.equals(service.getString(R.string.shortcut_value_refresh))) {
      result = pullToRefresh.refresh(eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_media_control))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.systemAction(GLOBAL_ACTION_KEYCODE_HEADSETHOOK));
    } else if (action.equals(service.getString(R.string.shortcut_value_dictate_or_media_control))) {
      // Stops a dictation that is on; starts one in a text field being edited, unless a call is
      // on, when play or pause answers or ends it.
      AccessibilityNodeInfoCompat field = null;
      if (!dictation.isActive() && !service.isPhoneCallActive()) {
        field = editingTextField();
      }
      if (dictation.isActive() || field != null) {
        result = dictation.start(field);
      } else if (!service.isPhoneCallActive() && CallNotifications.mayHaveAppCall(service)) {
        // Apps such as Telegram set no call state, and play or pause doesn't reach their calls:
        // their call notifications answer or end them.
        CallNotifications.answerOrEnd(
            service,
            sent -> {
              switch (sent) {
                case NONE ->
                    pipeline.returnFeedback(
                        EVENT_ID_UNTRACKED,
                        Feedback.systemAction(GLOBAL_ACTION_KEYCODE_HEADSETHOOK));
                case FAILED ->
                    pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.sound(R.raw.complete));
                case SENT -> {}
              }
            });
      } else {
        result =
            pipeline.returnFeedback(
                eventId, Feedback.systemAction(GLOBAL_ACTION_KEYCODE_HEADSETHOOK));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_increase_volume))) {
      changeAccessibilityVolume(eventId, /* decrease= */ false);
    } else if (action.equals(service.getString(R.string.shortcut_value_decrease_volume))) {
      changeAccessibilityVolume(eventId, /* decrease= */ true);
    } else if (action.equals(service.getString(R.string.shortcut_value_read_notifications))) {
      result = NotificationReader.readSummary();
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_notification_speech))) {
      NotificationReader.setSpeechOn(service, null, /* announce= */ true);
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_time_announcements))) {
      boolean on =
          SpokenSchedules.toggleClock(SharedPreferencesUtils.getSharedPreferences(service));
      speak(
          service.getString(
              on ? R.string.notification_clock_now_on : R.string.notification_clock_now_off));
    } else if (action.equals(service.getString(R.string.shortcut_value_read_last_notification))) {
      result = NotificationReader.readLastAgain();
      if (!result) {
        pipeline.returnFeedback(
            eventId,
            Feedback.requestedSpeech(service.getString(R.string.notification_no_last_notification)));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_stop_notification))) {
      NotificationReader.stop();
    } else if (action.equals(service.getString(R.string.shortcut_value_increase_media_volume))) {
      changeMediaVolume(eventId, /* decrease= */ false);
    } else if (action.equals(service.getString(R.string.shortcut_value_decrease_media_volume))) {
      changeMediaVolume(eventId, /* decrease= */ true);
    } else if (action.equals(service.getString(R.string.shortcut_value_next_track))) {
      result = dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT);
    } else if (action.equals(service.getString(R.string.shortcut_value_previous_track))) {
      result = dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS);
    } else if (action.equals(service.getString(R.string.shortcut_value_rewind))
        || action.equals(service.getString(R.string.shortcut_value_fast_forward))) {
      MediaSeek.seek(
          service,
          action.equals(service.getString(R.string.shortcut_value_fast_forward)),
          AppGestures.appShown());
    } else if (action.equals(service.getString(R.string.shortcut_value_back))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.systemAction(AccessibilityService.GLOBAL_ACTION_BACK));
    } else if (action.equals(service.getString(R.string.shortcut_value_home))
        && GestureLayout.isOtherScreenReader(SharedPreferencesUtils.getSharedPreferences(service))
        && SyntheticTouches.isAvailable()
        && swipeUp.isLockScreenShown()) {
      // As on an iPhone or a BlackBerry 10 phone, Home on the lock screen unlocks it, or shows the
      // PIN, pattern or password: Android's lock screen does that for a one-finger swipe up.
      result = swipeUp.swipeUp();
    } else if (action.equals(service.getString(R.string.shortcut_value_home))) {
      // Dismiss overlays such as TalkBack menu, Gemini bottom sheet dialog and screen search.
      menuManager.dismissAll();
      pipeline.returnFeedback(
          eventId, Feedback.geminiAction(GeminiRequest.Action.DISMISS_BOTTOM_SHEET));
      pipeline.returnFeedback(eventId, Feedback.universalSearch(CANCEL_SEARCH));

      result =
          pipeline.returnFeedback(
              eventId, Feedback.systemAction(AccessibilityService.GLOBAL_ACTION_HOME));
    } else if (action.equals(service.getString(R.string.shortcut_value_voice_commands))) {
      result =
          pipeline.returnFeedback(
              eventId,
              Feedback.voiceRecognition(
                  START_LISTENING_IF_SCREEN_NOT_LOCKED,
                  /* checkDialog= */ true,
                  gestureShortcutMapping.nodeMenuShortcut() != null
                      ? gestureShortcutMapping.nodeMenuShortcut().toString()
                      : ""));
    } else if (action.equals(service.getString(R.string.shortcut_value_overview))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.systemAction(AccessibilityService.GLOBAL_ACTION_RECENTS));
    } else if (action.equals(service.getString(R.string.shortcut_value_system_overview))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.systemAction(SystemActionPerformer.GLOBAL_ACTION_SYSTEM_OVERVIEW));
    } else if (action.equals(service.getString(R.string.shortcut_value_take_screenshot))) {
      result =
          Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
              && service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT);
    } else if (action.equals(service.getString(R.string.shortcut_value_answer_call))) {
      AnswerCall.answer(
          service,
          service.getVoiceActionMonitor().getCurrentCallState(),
          callResult ->
              onCallResult(
                  callResult, R.string.answer_call_no_call, R.string.answer_call_permission));
    } else if (action.equals(service.getString(R.string.shortcut_value_end_call))) {
      EndCall.end(
          service,
          service.getVoiceActionMonitor().getCurrentCallState(),
          callResult ->
              onCallResult(callResult, R.string.end_call_no_call, R.string.end_call_permission));
    } else if (action.equals(service.getString(R.string.shortcut_value_previous_app))
        || action.equals(service.getString(R.string.shortcut_value_older_app))) {
      result = RecentAppSteps.step(service, /* back= */ true);
    } else if (action.equals(service.getString(R.string.shortcut_value_newer_app))) {
      result = RecentAppSteps.step(service, /* back= */ false);
    } else if (action.equals(service.getString(R.string.shortcut_value_last_app))) {
      result = PreviousApp.switchToLast(service);
    } else if (action.equals(service.getString(R.string.shortcut_value_notifications))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.systemAction(AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS));
    } else if (action.equals(service.getString(R.string.shortcut_value_system_notifications))) {
      result =
          pipeline.returnFeedback(
              eventId,
              Feedback.systemAction(SystemActionPerformer.GLOBAL_ACTION_SYSTEM_NOTIFICATIONS));
    } else if (action.equals(service.getString(R.string.shortcut_value_quick_settings))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.systemAction(AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS));
    } else if (action.equals(service.getString(R.string.shortcut_value_system_quick_settings))) {
      result =
          pipeline.returnFeedback(
              eventId,
              Feedback.systemAction(SystemActionPerformer.GLOBAL_ACTION_SYSTEM_QUICK_SETTINGS));
    } else if (action.equals(service.getString(R.string.shortcut_value_lock_screen))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.systemAction(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN));
    } else if (action.equals(service.getString(R.string.shortcut_value_power_menu))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.systemAction(AccessibilityService.GLOBAL_ACTION_POWER_DIALOG));
    } else if (PowerCommands.isAction(service, action)) {
      PowerCommands.run(service, pipeline, action);
    } else if (action.equals(service.getString(R.string.shortcut_value_all_apps))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.systemAction(GLOBAL_ACTION_ACCESSIBILITY_ALL_APPS));
    } else if (action.equals(service.getString(R.string.shortcut_value_sandfly_breakout))) {
      result = menuManager.showMenu(CONTEXT, eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_local_breakout))) {
      result = menuManager.showMenu(CONTEXT, eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_show_custom_actions))) {
      result = menuManager.showMenu(CUSTOM_ACTION, eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_editing))) {
      // Combines editing menu and custom action menu. If user set the gesture to editing menu, it
      // will launch custom action menu.
      result = menuManager.showMenu(CUSTOM_ACTION, eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_show_language_options))) {
      result = menuManager.showMenu(LANGUAGE, eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_voice_profiles))) {
      result = menuManager.showMenu(VOICE_PROFILE, eventId, R.string.no_voice_profiles);
    } else if (action.equals(service.getString(R.string.shortcut_value_split_screen))) {
      result = menuManager.showMenu(SPLIT_SCREEN, eventId, R.string.split_screen_not_active);
    } else if (action.equals(service.getString(R.string.shortcut_value_editing_menu))) {
      result = menuManager.showMenu(EDITING, eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_previous_voice_profile))) {
      selectorController.changeVoiceProfile(eventId, /* isNext= */ false);
    } else if (action.equals(service.getString(R.string.shortcut_value_next_voice_profile))) {
      selectorController.changeVoiceProfile(eventId, /* isNext= */ true);
    } else if (action.equals(service.getString(R.string.shortcut_value_turn_off_sandfly))) {
      service.showDisableSandFlyDialog();
      result = true;
    } else if (action.equals(service.getString(R.string.shortcut_value_gesture_profiles))) {
      result = menuManager.showMenu(GESTURE_PROFILE, eventId, R.string.no_gesture_profiles);
    } else if (action.equals(service.getString(R.string.shortcut_value_previous_gesture_profile))) {
      selectorController.changeGestureProfile(eventId, /* isNext= */ false);
    } else if (action.equals(service.getString(R.string.shortcut_value_next_gesture_profile))) {
      selectorController.changeGestureProfile(eventId, /* isNext= */ true);
    } else if (action.equals(
        service.getString(R.string.shortcut_value_previous_reading_control_list))) {
      selectorController.changeReadingControlList(eventId, /* isNext= */ false);
    } else if (action.equals(service.getString(R.string.shortcut_value_next_reading_control_list))) {
      selectorController.changeReadingControlList(eventId, /* isNext= */ true);
    } else if (action.equals(service.getString(R.string.shortcut_value_app_gestures_for_app))) {
      result = AppGestureFragment.open(service, AppGestures.appShown());
    } else if (action.equals(service.getString(R.string.shortcut_value_add_macro_for_app))) {
      result = MacrosFragment.addForApp(service, AppGestures.appShown());
    } else if (action.equals(service.getString(R.string.shortcut_value_item_gestures_for_item))) {
      @Nullable AccessibilityNodeInfoCompat focus = accessibilityFocusMonitor.getAccessibilityFocus(false);
      if (focus == null) {
        speak(service.getString(R.string.touch_hold_no_focus));
      } else {
        result = ItemGestureRuleFragment.openForItem(service, focus);
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_list_gestures))) {
      result = GestureListFragment.open(service, /* packageName= */ null);
    } else if (action.equals(service.getString(R.string.shortcut_value_list_app_gestures))) {
      String app = AppGestures.appShown();
      if (GestureListFragment.hasAppGestures(service, app)) {
        result = GestureListFragment.open(service, app);
      } else {
        speak(service.getString(R.string.list_app_gestures_none));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_settings_profiles))) {
      result = menuManager.showMenu(SETTINGS_PROFILE, eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_previous_settings_profile))) {
      SettingsProfiles.switchToPrevious(
          service, said -> pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(said)));
    } else if (action.equals(service.getString(R.string.shortcut_value_next_settings_profile))) {
      SettingsProfiles.switchToNext(
          service, said -> pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(said)));
    } else if (action.equals(service.getString(R.string.shortcut_value_quick_tasks))) {
      QuickTasks.start(
          service,
          () ->
              pipeline.returnFeedback(
                  EVENT_ID_UNTRACKED,
                  Feedback.sound(R.raw.quick_tasks_ended)
                      .vibration(R.array.view_clicked_pattern)));
      speak(service.getString(R.string.shortcut_quick_tasks));
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_blackberry_mode))) {
      // Turning it off is at once; turning it on asks first, as its gestures are unfamiliar to
      // most people.
      SettingsProfiles.inBackground(
          service,
          BlackBerryMode::isOn,
          on -> {
            Consumer<String> say =
                said -> pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(said));
            if (on) {
              BlackBerryMode.set(service, false, say);
            } else {
              new BlackBerryModeDialog(
                      service, pipeline, () -> BlackBerryMode.set(service, true, say))
                  .showDialog();
            }
          });
    } else if (ReadingControlCommands.isSelection(action)) {
      result =
          selectorController.selectReadingControlByKey(
              eventId, ReadingControlCommands.selectedKey(action));
    } else if (ReadingControlLists.isCommand(action)) {
      List<String> controls =
          ReadingControlLists.controls(
              service,
              SharedPreferencesUtils.getSharedPreferences(service),
              ReadingControlLists.idOf(action));
      result =
          controls != null
              && selectorController.selectInReadingControlList(
                  eventId, controls, ReadingControlLists.isNext(action));
    } else if (GestureProfiles.isAction(action)) {
      result = selectorController.selectGestureProfile(eventId, GestureProfiles.idOf(action));
    } else if (VoiceProfileNames.isCommand(action)) {
      result = selectorController.selectVoiceProfile(eventId, VoiceProfileNames.idOfCommand(action));
    } else if (action.equals(service.getString(R.string.shortcut_value_previous_granularity))) {
      result = pipeline.returnFeedback(eventId, Feedback.focusDirection(PREVIOUS_GRANULARITY));
    } else if (action.equals(service.getString(R.string.shortcut_value_next_granularity))) {
      result = pipeline.returnFeedback(eventId, Feedback.focusDirection(NEXT_GRANULARITY));
    } else if (action.equals(service.getString(R.string.shortcut_value_previous_window))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.previousWindow(INPUT_MODE_TOUCH).setDefaultToInputFocus(true));
    } else if (action.equals(service.getString(R.string.shortcut_value_next_window))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.nextWindow(INPUT_MODE_TOUCH).setDefaultToInputFocus(true));
    } else if (action.equals(service.getString(R.string.shortcut_value_prev_container))) {
      result = pipeline.returnFeedback(eventId, Feedback.prevContainer(INPUT_MODE_TOUCH));
    } else if (action.equals(service.getString(R.string.shortcut_value_next_container))) {
      result = pipeline.returnFeedback(eventId, Feedback.nextContainer(INPUT_MODE_TOUCH));
    } else if (action.equals(service.getString(R.string.shortcut_value_read_from_top))) {
      result = pipeline.returnFeedback(eventId, Feedback.continuousRead(START_AT_TOP));
    } else if (action.equals(service.getString(R.string.shortcut_value_read_from_current))) {
      result = pipeline.returnFeedback(eventId, Feedback.continuousRead(START_AT_CURSOR));
    } else if (action.equals(
        service.getString(R.string.shortcut_value_read_from_current_by_reading_control))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.continuousRead(START_AT_CURSOR_BY_READING_CONTROL));
    } else if (action.equals(service.getString(R.string.shortcut_value_print_node_tree))) {
      TreeDebugRenderer.FocusIndicatorSpec focusIndicatorSpec = null;
      if (DebugProperties.includeScreenshotWithTreeDebug(service)) {
        SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(service);
        int color =
            FocusIndicatorUtils.getSandFlyFocusColor(service, prefs, service.getResources());
        float strokeWidth =
            FocusIndicatorUtils.getSandFlyFocusStrokeWidth(prefs, service.getResources());
        focusIndicatorSpec = new TreeDebugRenderer.FocusIndicatorSpec(color, strokeWidth);
      }
      TreeDebug.logNodeTreesOnAllDisplaysAndWriteScreenshot(service, focusIndicatorSpec);
      pipeline.returnFeedback(
          eventId, Feedback.speech(service.getString(R.string.dump_node_tree_description)));
    } else if (action.equals(service.getString(R.string.shortcut_value_print_performance_stats))) {
      Performance.getInstance().displayLabelToStats();
      Performance.getInstance().displayStatToLabelCompare();
      Performance.getInstance().displayAllEventStats();
    } else if (action.equals(
        service.getString(R.string.shortcut_value_perform_long_click_action))) {
      result = pipeline.returnFeedback(eventId, Feedback.focus(LONG_CLICK_CURRENT));
    } else if (action.equals(service.getString(R.string.shortcut_value_touch_click_action))) {
      result = pipeline.returnFeedback(eventId, Feedback.focus(TOUCH_CLICK_CURRENT));
    } else if (action.equals(service.getString(R.string.shortcut_value_zoom_in))
        || action.equals(service.getString(R.string.shortcut_value_zoom_out))) {
      result =
          Zoom.zoom(
              service,
              accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false),
              action.equals(service.getString(R.string.shortcut_value_zoom_in)));
    } else if (ItemSwipe.commandOf(service, action) != null) {
      @Nullable
      String message =
          ItemSwipe.perform(
              service,
              accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false),
              ItemSwipe.commandOf(service, action));
      if (message != null) {
        pipeline.returnFeedback(eventId, Feedback.requestedSpeech(message));
      }
    } else if (ButtonCommands.kindOf(service, action) != null) {
      ButtonCommands.Kind kind = ButtonCommands.kindOf(service, action);
      ButtonCommands.perform(
          service,
          kind,
          service.getVoiceActionMonitor().getCurrentCallState(),
          () -> activateButton(kind, eventId),
          callResult -> onCallResult(callResult, kind.getNoneRes(), kind.getPermissionRes()));
    } else if (action.equals(service.getString(R.string.shortcut_value_select_previous_setting))) {
      selectorController.selectPreviousOrNextSetting(
          eventId, AnnounceType.DESCRIPTION_AND_HINT, false);
    } else if (action.equals(service.getString(R.string.shortcut_value_select_next_setting))) {
      selectorController.selectPreviousOrNextSetting(
          eventId, AnnounceType.DESCRIPTION_AND_HINT, true);
    } else if (action.equals(service.getString(R.string.shortcut_value_select_first_setting))) {
      selectorController.selectFirstSetting(eventId, AnnounceType.DESCRIPTION_AND_HINT);
    } else if (action.equals(
        service.getString(R.string.shortcut_value_selected_setting_previous_action))) {
      selectorController.adjustSelectedSetting(eventId, false, swipeIncreasesValue());
    } else if (action.equals(
        service.getString(R.string.shortcut_value_selected_setting_next_action))) {
      selectorController.adjustSelectedSetting(eventId, true, swipeIncreasesValue());
    } else if (action.equals(
            service.getString(R.string.shortcut_value_action_setting_activate_current_action))
        || action.equals(service.getString(R.string.shortcut_value_perform_click_action))) {
      // Activate does what the one-finger double tap does, from any gesture, voice command,
      // braille command or script that runs it.
      if (!selectorController.activateBeforeClick(eventId)) {
        result = pipeline.returnFeedback(eventId, Feedback.focus(CLICK_CURRENT));
      }
    } else if (FeatureFlagReader.enableDoubleClickKeyboard(service)
        && action.equals(service.getString(R.string.shortcut_value_perform_double_click_action))) {
      result = pipeline.returnFeedback(eventId, Feedback.focus(DOUBLE_CLICK_CURRENT));
    } else if (action.equals(service.getString(R.string.shortcut_value_screen_search))) {
      result = pipeline.returnFeedback(eventId, Feedback.universalSearch(TOGGLE_SEARCH));
    } else if (action.equals(service.getString(R.string.shortcut_value_show_hide_screen))) {
      if (actorState.getDimScreen().isDimmingEnabled()) {
        result = pipeline.returnFeedback(eventId, Feedback.dimScreen(BRIGHTEN));
      } else {
        result = pipeline.returnFeedback(eventId, Feedback.dimScreen(DIM));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_keep_screen_on))) {
      Boolean held = KeepScreenOn.toggleHeld();
      result = held != null;
      if (held != null) {
        speak(
            service.getString(
                held ? R.string.keep_screen_on_now_on : R.string.keep_screen_on_now_off));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_focus_indicator))) {
      boolean shown =
          FocusIndicatorUtils.toggleFocusIndicatorShown(
              SharedPreferencesUtils.getSharedPreferences(service), service.getResources());
      speak(
          service.getString(
              shown ? R.string.focus_indicator_now_on : R.string.focus_indicator_now_off));
    } else if (action.equals(
        service.getString(R.string.shortcut_value_toggle_focus_text_inside_items))) {
      // Goes through the choices: Off, Only text not in the item's label, Always.
      SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(service);
      String choice = TextInsideItemsSetting.next(TextInsideItemsSetting.read(prefs));
      // The service applies the setting when it changes.
      prefs.edit().putString(TextInsideItemsSetting.KEY, choice).apply();
      int spoken;
      if (choice.equals(TextInsideItemsSetting.ALWAYS)) {
        spoken = R.string.focus_text_inside_items_now_on;
      } else if (choice.equals(TextInsideItemsSetting.NOT_IN_LABEL)) {
        spoken = R.string.focus_text_inside_items_now_not_in_label;
      } else {
        spoken = R.string.focus_text_inside_items_now_off;
      }
      speak(service.getString(spoken));
    } else if (action.equals(service.getString(R.string.shortcut_value_pause_sandfly))) {
      if (service.getPauseController() != null) {
        service.getPauseController().requestPause();
      }
    } else if (action.equals(
        service.getString(R.string.shortcut_value_pass_through_next_gesture))) {
      result =
          pipeline.returnFeedback(eventId, Feedback.passThroughMode(PASSTHROUGH_CONFIRM_DIALOG));
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_direct_touch_app))) {
      DirectTouchController directTouch = service.getDirectTouchController();
      Boolean on = (directTouch == null) ? null : directTouch.toggleForAppInFront();
      if (on == null) {
        speak(service.getString(R.string.direct_touch_no_app));
      } else {
        speak(service.getString(on ? R.string.direct_touch_on : R.string.direct_touch_off));
      }
    } else if (action.equals(
        service.getString(R.string.shortcut_value_toggle_double_tap_taps_app))) {
      DirectTouchController directTouch = service.getDirectTouchController();
      String pkg = (directTouch == null) ? null : directTouch.appInFront();
      if (pkg == null) {
        speak(service.getString(R.string.double_tap_taps_no_app));
      } else {
        boolean on =
            DoubleTapTapsApps.toggle(SharedPreferencesUtils.getSharedPreferences(service), pkg);
        speak(service.getString(on ? R.string.double_tap_taps_on : R.string.double_tap_taps_off));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_screen_grid))) {
      result = ScreenGrid.toggle(service);
    } else if (action.equals(service.getString(R.string.shortcut_value_saved_points))) {
      result = ScreenGrid.showSavedPoints(service, eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_ctrl_to_app))) {
      DirectTouchController directTouch = service.getDirectTouchController();
      String pkg = (directTouch == null) ? null : directTouch.appInFront();
      if (pkg == null) {
        speak(service.getString(R.string.double_tap_taps_no_app));
      } else {
        boolean on = CtrlToApps.toggle(SharedPreferencesUtils.getSharedPreferences(service), pkg);
        speak(service.getString(on ? R.string.ctrl_to_app_on : R.string.ctrl_to_app_off));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_a11y_button))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.systemAction(GLOBAL_ACTION_ACCESSIBILITY_BUTTON));
    } else if (action.equals(service.getString(R.string.shortcut_value_a11y_button_long_press))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.systemAction(GLOBAL_ACTION_ACCESSIBILITY_BUTTON_CHOOSER));
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_magnification))) {
      result = MagnificationToggle.toggle(service);
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_color_inversion))) {
      result =
          ColorInversionToggle.toggle(
              service, said -> pipeline.returnFeedback(eventId, Feedback.speech(said)));
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_do_not_disturb))) {
      DoNotDisturbToggle.Result toggled = DoNotDisturbToggle.toggle(service);
      pipeline.returnFeedback(eventId, Feedback.speech(toggled.text));
      result = toggled.changed;
    } else if (action.equals(service.getString(R.string.shortcut_value_pause_or_resume_feedback))) {
      pipeline.returnFeedback(eventId, Feedback.speech(Feedback.Speech.Action.PAUSE_OR_RESUME));
    } else if (action.equals(service.getString(R.string.shortcut_value_start_selection_mode))) {
      if (actorState.getDirectionNavigation().isSelectionModeActive()) {
        // Copying mode can be ended with nothing focused, as it goes from window to window.
        result =
            pipeline.returnFeedback(
                eventId, Feedback.edit(getSelectTextFocus(/* speakIfNone= */ false), END_SELECT));
      } else {
        AccessibilityNodeInfoCompat node = getSelectTextFocus(/* speakIfNone= */ true);
        // Editable or non-editable selectable text found.
        result = node != null && pipeline.returnFeedback(eventId, Feedback.edit(node, START_SELECT));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_text_start))) {
      result = moveToTextEdge(/* end= */ false, eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_text_end))) {
      result = moveToTextEdge(/* end= */ true, eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_select_all))) {
      AccessibilityNodeInfoCompat node = getSelectTextFocus(/* speakIfNone= */ true);
      if (node == null) {
        result = false;
      } else {
        pipeline.returnFeedback(eventId, Feedback.edit(node, SELECT_ALL));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_granular_editing))) {
      AccessibilityNodeInfoCompat focus =
          accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true);
      AccessibilityNodeInfoCompat editing =
          accessibilityFocusMonitor.getEditingNodeFromFocusedKeyboard(focus);
      result = GranularEditing.open(service, editing != null ? editing : focus);
    } else if (action.equals(service.getString(R.string.shortcut_value_insert_math))) {
      AccessibilityNodeInfoCompat focus =
          accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true);
      AccessibilityNodeInfoCompat editing =
          accessibilityFocusMonitor.getEditingNodeFromFocusedKeyboard(focus);
      result = MathEditor.open(service, editing != null ? editing : focus);
    } else if (action.equals(service.getString(R.string.shortcut_value_explore_chart))) {
      result =
          MathExplorer.startChart(
              service,
              accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false));
    } else if (action.equals(service.getString(R.string.shortcut_value_explore_math))) {
      result =
          MathExplorer.start(
              service,
              accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false));
    } else if (action.equals(service.getString(R.string.shortcut_value_dictate))) {
      result = dictation.start(dictationField());
    } else if (action.equals(service.getString(R.string.shortcut_value_voice_editing))) {
      result = VoiceEditing.toggle(dictationTarget());
    } else if (action.equals(service.getString(R.string.shortcut_value_typing_method_menu))) {
      result = showTypingMethodMenu(eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_switch_keyboard))) {
      result = NextKeyboard.switchKeyboard(service, said -> speak(said.toString()));
    } else if (action.equals(service.getString(R.string.shortcut_value_previous_keyboard))) {
      result = NextKeyboard.previousKeyboard(service, said -> speak(said.toString()));
    } else if (action.equals(service.getString(R.string.shortcut_value_clear_selection))) {
      // The field the keyboard types into when focus is on the keyboard.
      AccessibilityNodeInfoCompat node = getSelectTextFocus(/* speakIfNone= */ false);
      result = pipeline.returnFeedback(eventId, Feedback.edit(node, CLEAR_SELECTION));
    } else if (action.equals(service.getString(R.string.shortcut_value_copy))) {
      result = pipeline.returnFeedback(eventId, Feedback.edit(copySource(), COPY));
    } else if (action.equals(service.getString(R.string.shortcut_value_add_to_clipboard))) {
      result = pipeline.returnFeedback(eventId, Feedback.edit(copySource(), APPEND_COPY));
    } else if (action.equals(service.getString(R.string.shortcut_value_clipboard_history))) {
      result = ClipboardHistoryOverlay.open(service);
    } else if (action.equals(service.getString(R.string.shortcut_value_cut))) {
      AccessibilityNodeInfoCompat node = getEditTextFocus();
      if (node == null) {
        result = false;
      } else {
        // Edit text found.
        result = pipeline.returnFeedback(eventId, Feedback.edit(node, CUT));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_clear_text))) {
      AccessibilityNodeInfoCompat node = getEditTextFocus();
      if (node == null) {
        result = false;
      } else {
        result = pipeline.returnFeedback(eventId, Feedback.edit(node, CLEAR_TEXT));
      }
    } else if (isDocumentEdgeEdit(action)) {
      boolean copyToStart =
          action.equals(service.getString(R.string.shortcut_value_copy_to_start_of_document));
      boolean copyToEnd =
          action.equals(service.getString(R.string.shortcut_value_copy_to_end_of_document));
      boolean deleteToEnd =
          action.equals(service.getString(R.string.shortcut_value_delete_to_end_of_document));
      AccessibilityNodeInfoCompat node = getEditTextFocus();
      Feedback.EditText.Builder edit =
          node == null
              ? null
              : DocumentEdgeEdit.feedback(
                  service,
                  node,
                  /* copy= */ copyToStart || copyToEnd,
                  /* end= */ copyToEnd || deleteToEnd,
                  said -> speak(said.toString()));
      result = edit != null && pipeline.returnFeedback(eventId, edit);
    } else if (action.equals(service.getString(R.string.shortcut_value_character_count))) {
      AccessibilityNodeInfoCompat node = getEditTextFocus();
      if (node == null) {
        result = false;
      } else {
        speak(CharacterCount.describe(service, node));
      }
    } else if (action.equals(
        service.getString(R.string.shortcut_value_character_count_of_focused_item))) {
      AccessibilityNodeInfoCompat node =
          accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true);
      if (node == null) {
        speak(service.getString(R.string.continuous_copy_no_focus));
        result = false;
      } else {
        // On a key of the keyboard, the text field that it types into.
        AccessibilityNodeInfoCompat field = accessibilityFocusMonitor.getNodeForEditingActions(node);
        speak(CharacterCount.describeItem(service, field != null ? field : node));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_translate_text_field))) {
      AccessibilityNodeInfoCompat field = dictationTarget();
      if (!AccessibilityNodeInfoUtils.isEditField(field)) {
        field = getEditTextInputFocus();
      }
      result = translateFieldCommand.translate(field, eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_correct_text_field))) {
      AccessibilityNodeInfoCompat field = dictationTarget();
      if (!AccessibilityNodeInfoUtils.isEditField(field)) {
        field = getEditTextInputFocus();
      }
      result = correctFieldCommand.correct(field);
    } else if (action.equals(service.getString(R.string.shortcut_value_read_text_field))) {
      AccessibilityNodeInfoCompat field =
          TextFieldContents.field(
              accessibilityFocusMonitor.getInputFocus(),
              accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false));
      if (field == null) {
        field =
            EditCommandField.find(
                /* inputFocus= */ null,
                () -> AccessibilityServiceCompatUtils.getRootInActiveWindow(service));
      }
      if (field == null) {
        speak(service.getString(R.string.not_editable));
      } else {
        // The text goes into the speech history, to repeat or copy, unless it is a password.
        int flags =
            FeedbackItem.FLAG_FORCE_FEEDBACK_ALL
                | (field.isPassword() ? FeedbackItem.FLAG_NO_HISTORY : 0);
        pipeline.returnFeedback(
            eventId,
            Feedback.speech(
                TextFieldContents.describe(service, field),
                SpeakOptions.create().setFlags(flags)));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_paste))) {
      AccessibilityNodeInfoCompat node = getEditTextFocus();
      if (node == null) {
        result = false;
      } else {
        // Edit text found.
        result = pipeline.returnFeedback(eventId, Feedback.edit(node, PASTE));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_voice_feedback))) {
      pipeline.returnFeedback(eventId, Feedback.speech(TOGGLE_VOICE_FEEDBACK));
    } else if (action.equals(service.getString(R.string.shortcut_value_submit_text))) {
      result = SubmitText.submit(service);
      if (!result) {
        pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_new_line))) {
      AccessibilityNodeInfoCompat node = getEditTextFocus();
      if (node == null) {
        result = false;
      } else if (NewLine.typesNewLine(node)) {
        result = pipeline.returnFeedback(eventId, Feedback.edit(node, INSERT).setText("\n"));
        if (result) {
          // Only "New line", not the text of the field.
          speak(service.getString(R.string.shortcut_new_line));
        }
      } else {
        result = NewLine.performAction(service, node);
        if (!result) {
          pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
        }
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_copy_last_spoken_phrase))) {
      pipeline.returnFeedback(
          eventId, Feedback.part().setSpeech(Feedback.Speech.create(COPY_LAST)));
    } else if (action.equals(
        service.getString(R.string.shortcut_value_add_last_spoken_phrase_to_clipboard))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.part().setSpeech(Feedback.Speech.create(APPEND_LAST)));
    } else if (action.equals(
        service.getString(R.string.shortcut_value_select_last_spoken_phrase_word_by_word))) {
      WordSelectionDialog.showForLastUtterance(service, pipeline, /* fromMenu= */ false);
    } else if (action.equals(service.getString(R.string.shortcut_value_copy_text_from_screen))) {
      WordSelectionDialog.showForScreen(service, pipeline);
    } else if (continuousCopyAction) {
      ContinuousCopy continuousCopy = service.getContinuousCopy();
      result = continuousCopy != null && continuousCopy.start(eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_braille_keyboard))
        && brailleScreenInput.isShowing()) {
      result = brailleScreenInput.switchToBrailleKeyboard();
    } else if (action.equals(service.getString(R.string.shortcut_value_braille_keyboard))) {
      String inputMethodInfoId = SandFlyForBrailleUtils.enabledBrailleKeyboardId(service);
      if (!TextUtils.isEmpty(inputMethodInfoId)) {
        result = service.getSoftKeyboardController().switchToInputMethod(inputMethodInfoId);
      } else {
        result =
            pipeline.returnFeedback(
                eventId,
                Feedback.speech(
                    service.getString(R.string.switch_to_braille_keyboard_failure_msg)));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_braille_notes))) {
      try {
        service.startActivity(
            new Intent()
                .setClassName(service, BRAILLE_NOTES_ACTIVITY)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP));
      } catch (ActivityNotFoundException e) {
        result = false;
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_braille_display_settings))) {
      pipeline.returnFeedback(
          eventId, Feedback.triggerIntent(Action.TRIGGER_BRAILLE_DISPLAY_SETTINGS));
    } else if (action.equals(service.getString(R.string.shortcut_value_tutorial))) {
      pipeline.returnFeedback(eventId, Feedback.triggerIntent(Action.TRIGGER_TUTORIAL));
    } else if (action.equals(service.getString(R.string.shortcut_value_practice_gestures))) {
      pipeline.returnFeedback(eventId, Feedback.triggerIntent(Action.TRIGGER_PRACTICE_GESTURE));
    } else if (action.equals(service.getString(R.string.shortcut_value_report_gesture))) {
      result = pipeline.returnFeedback(eventId, Feedback.reportGesture());
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_braille_display))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.performBrailleDisplayAction(TOGGLE_BRAILLE_DISPLAY_ON_OR_OFF));
    } else if (action.equals(service.getString(R.string.shortcut_value_report_ai_response))) {
      result = AiResponseReport.open(service);
      if (!result) {
        pipeline.returnFeedback(
            eventId, Feedback.speech(service.getString(R.string.report_no_ai_response)));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_screen_overview))) {
      result =
          pipeline.returnFeedback(
              EVENT_ID_UNTRACKED,
              GeminiCommandUtils.feedbackForScreenOverview(
                  service,
                  accessibilityFocusMonitor.getAccessibilityFocus(
                      /* useInputFocusIfEmpty= */ false)));
    } else if (action.equals(service.getString(R.string.shortcut_value_label))) {
      result = addOrEditLabel();
    } else if (action.equals(service.getString(R.string.shortcut_value_take_picture_and_describe))) {
      service.startActivity(
          new Intent(service, PictureDescriptionActivity.class)
              .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
      result = true;
    } else if (action.equals(service.getString(R.string.shortcut_value_describe_image))) {
      result =
          pipeline.returnFeedback(
              EVENT_ID_UNTRACKED,
              GeminiCommandUtils.feedbackForDescribeImage(
                  service,
                  accessibilityFocusMonitor.getAccessibilityFocus(
                      /* useInputFocusIfEmpty= */ false),
                  actorState));
    } else if (action.equals(service.getString(R.string.shortcut_value_speak_screen_description))) {
      result =
          pipeline.returnFeedback(
              EVENT_ID_UNTRACKED,
              GeminiCommandUtils.feedbackForScreenOverview(
                  service,
                  accessibilityFocusMonitor.getAccessibilityFocus(
                      /* useInputFocusIfEmpty= */ false),
                  /* speak= */ true));
    } else if (action.equals(service.getString(R.string.shortcut_value_speak_image_description))) {
      result =
          pipeline.returnFeedback(
              EVENT_ID_UNTRACKED,
              GeminiCommandUtils.feedbackForDescribeImage(
                  service,
                  accessibilityFocusMonitor.getAccessibilityFocus(
                      /* useInputFocusIfEmpty= */ false),
                  actorState,
                  /* speak= */ true));
    } else if (action.equals(service.getString(R.string.shortcut_value_read_text_in_image))
        || action.equals(service.getString(R.string.shortcut_value_read_text_on_screen))) {
      result =
          screenTextReader.read(
              accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false),
              /* wholeScreen= */ action.equals(
                  service.getString(R.string.shortcut_value_read_text_on_screen)));
    } else if (action.equals(service.getString(R.string.shortcut_value_read_subtitles))
        || action.equals(
            service.getString(R.string.shortcut_value_read_subtitles_in_focused_item))) {
      result =
          subtitleReader.toggle(
              accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false),
              /* inFocusedItem= */ action.equals(
                  service.getString(R.string.shortcut_value_read_subtitles_in_focused_item)));
    } else if (action.equals(service.getString(R.string.shortcut_value_share_focused_image))
        || action.equals(service.getString(R.string.shortcut_value_share_screenshot))) {
      result =
          ImageSharer.share(
              service,
              accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false),
              /* wholeScreen= */ action.equals(
                  service.getString(R.string.shortcut_value_share_screenshot)),
              message -> pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(message)));
    } else if (action.equals(service.getString(R.string.shortcut_value_save_focused_image))) {
      result =
          ImageSharer.saveToPictures(
              service,
              accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false),
              message -> pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(message)));
    } else if (action.equals(service.getString(R.string.shortcut_value_ask_about_screen))
        || action.equals(service.getString(R.string.shortcut_value_ask_about_image))) {
      result =
          pipeline.returnFeedback(
              EVENT_ID_UNTRACKED,
              GeminiCommandUtils.feedbackForAskAbout(
                  service,
                  accessibilityFocusMonitor.getAccessibilityFocus(
                      /* useInputFocusIfEmpty= */ false),
                  actorState,
                  /* wholeScreen= */ action.equals(
                      service.getString(R.string.shortcut_value_ask_about_screen))));
    } else if (action.equals(service.getString(R.string.shortcut_value_row_up))) {
      result =
          pipeline.returnFeedback(
              eventId,
              Feedback.navigateTable(SEARCH_FOCUS_BACKWARD, NavigationTarget.TARGET_ROW)
                  .setInputMode(INPUT_MODE_TOUCH));
    } else if (action.equals(service.getString(R.string.shortcut_value_row_down))) {
      result =
          pipeline.returnFeedback(
              eventId,
              Feedback.navigateTable(SEARCH_FOCUS_FORWARD, NavigationTarget.TARGET_ROW)
                  .setInputMode(INPUT_MODE_TOUCH));
    } else if (action.equals(service.getString(R.string.shortcut_value_column_left))) {
      result =
          pipeline.returnFeedback(
              eventId,
              Feedback.navigateTable(SEARCH_FOCUS_BACKWARD, NavigationTarget.TARGET_COLUMN)
                  .setInputMode(INPUT_MODE_TOUCH));
    } else if (action.equals(service.getString(R.string.shortcut_value_column_right))) {
      result =
          pipeline.returnFeedback(
              eventId,
              Feedback.navigateTable(SEARCH_FOCUS_FORWARD, NavigationTarget.TARGET_COLUMN)
                  .setInputMode(INPUT_MODE_TOUCH));
    } else if (action.equals(service.getString(R.string.shortcut_value_control_telling_time))) {
      SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(service);
      boolean enabledTellTime =
          SharedPreferencesUtils.getBooleanPref(
              prefs,
              service.getResources(),
              R.string.pref_speak_time_key,
              R.bool.pref_tell_time_default);
      analytics.onManuallyChangeSetting(
          service.getString(R.string.pref_speak_time_key), SandFlyAnalytics.TYPE_GESTURE);
      SharedPreferencesUtils.putBooleanPref(
          prefs, service.getResources(), R.string.pref_speak_time_key, !enabledTellTime);
      pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.sound(R.raw.complete));
    } else if (action.equals(service.getString(R.string.shortcut_value_control_text_formatting))) {
      SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(service);
      boolean enabledTextFormatting =
          SharedPreferencesUtils.getBooleanPref(
              prefs,
              service.getResources(),
              R.string.pref_formatting_inline_key,
              R.bool.pref_formatting_inline_default);
      boolean toggleTextFormatting = !enabledTextFormatting;
      analytics.onManuallyChangeSetting(
          service.getString(R.string.pref_formatting_inline_key), SandFlyAnalytics.TYPE_GESTURE);
      SharedPreferencesUtils.putBooleanPref(
          prefs, service.getResources(), R.string.pref_formatting_inline_key, toggleTextFormatting);
      pipeline.returnFeedback(
          EVENT_ID_UNTRACKED,
          Feedback.speech(
              service.getString(
                  R.string.text_formatting_state,
                  toggleTextFormatting
                      ? service.getString(R.string.value_on)
                      : service.getString(R.string.value_off))));
    } else if (action.equals(service.getString(R.string.shortcut_value_describe_text_formatting))) {
      result =
          RuleTextFormatting.describeTextFormatting(
              service,
              accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false),
              pipeline);
    } else if (FeatureFlagReader.enableAnnounceCurrentTimeAndDate(service)
        && action.equals(
            service.getString(R.string.shortcut_value_announce_current_time_and_date))) {
      result =
          pipeline.returnFeedback(
              eventId,
              TimeAnnouncement.feedback(
                  service,
                  SharedPreferencesUtils.getSharedPreferences(service),
                  DateTimeUtils.getCurrentTimeAndDate(service)));
    } else if (action.equals(service.getString(R.string.shortcut_value_speak_current_time))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.requestedSpeech(DateTimeUtils.getCurrentTime(service)));
    } else if (FeatureFlagReader.enableAnnounceBatteryState(service)
        && action.equals(service.getString(R.string.shortcut_value_announce_battery_state))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.requestedSpeech(batteryMonitor.getBatteryStateDescription()));
    } else if (action.equals(service.getString(R.string.shortcut_value_speak_bluetooth_battery))) {
      String text = BluetoothBattery.announcement(service);
      // Without the Nearby devices permission, Android's permission dialog opens instead.
      result = text == null || pipeline.returnFeedback(eventId, Feedback.requestedSpeech(text));
    } else if (action.equals(service.getString(R.string.shortcut_value_say_caller))) {
      CallerAnnouncer callerAnnouncer = service.getCallerAnnouncer();
      result =
          callerAnnouncer != null
              && pipeline.returnFeedback(
                  eventId,
                  Feedback.speech(
                      callerAnnouncer.sayCallerText(),
                      SpeakOptions.create()
                          .setFlags(
                              FeedbackItem.FLAG_FORCE_FEEDBACK_ALL
                                  | FeedbackItem.FLAG_COMMAND_FEEDBACK
                                  | FeedbackItem.FLAG_CALLER_FEEDBACK)));
    } else if (action.equals(service.getString(R.string.shortcut_value_announce_status))) {
      result = announceStatus(eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_speak_position))) {
      result =
          pipeline.returnFeedback(
              eventId,
              Feedback.requestedSpeech(describePosition()));
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_list_reading))) {
      ListReading.toggleAround(
          service, accessibilityFocusMonitor.getAccessibilityFocus(false), pipeline);
      result = true;
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_item_monitoring))) {
      @Nullable ItemMonitor itemMonitor = service.getItemMonitor();
      if (itemMonitor != null) {
        itemMonitor.toggle(accessibilityFocusMonitor.getAccessibilityFocus(false));
      }
    } else if (action.equals(service.getString(R.string.shortcut_value_speak_coordinates))) {
      result =
          pipeline.returnFeedback(
              eventId,
              Feedback.requestedSpeech(
                  ItemPosition.coordinates(
                      service, accessibilityFocusMonitor.getAccessibilityFocus(false))));
    } else if (action.equals(service.getString(R.string.shortcut_value_inspect_item))) {
      AccessibilityNodeInfoCompat focused =
          accessibilityFocusMonitor.getAccessibilityFocus(false);
      @Nullable String message = ItemInspector.show(service, focused, ItemInspector.SOURCE_COMMAND);
      result =
          message == null
              || pipeline.returnFeedback(eventId, Feedback.requestedSpeech(message));
    } else if (action.equals(service.getString(R.string.shortcut_value_copy_item_details))) {
      AccessibilityNodeInfoCompat focused =
          accessibilityFocusMonitor.getAccessibilityFocus(false);
      result =
          pipeline.returnFeedback(
              eventId, Feedback.requestedSpeech(ItemInspector.copy(service, focused)));
    } else if (action.equals(service.getString(R.string.shortcut_value_copy_screen_tree))) {
      AccessibilityNodeInfoCompat focused =
          accessibilityFocusMonitor.getAccessibilityFocus(false);
      ItemInspector.copyScreenTree(
          service,
          focused,
          message ->
              pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.requestedSpeech(message)));
    } else if (action.equals(service.getString(R.string.shortcut_value_nvda_remote_connect))) {
      NvdaRemote.toggleConnection();
    } else if (action.equals(
        service.getString(R.string.shortcut_value_nvda_remote_connect_link))) {
      NvdaRemote.connectWithLink();
    } else if (action.equals(service.getString(R.string.shortcut_value_nvda_remote_switch))) {
      NvdaRemote.switchInput();
    } else if (action.equals(
        service.getString(R.string.shortcut_value_nvda_remote_gesture_keys))) {
      NvdaRemote.toggleGestureKeys();
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_scripts))) {
      @Nullable Boolean scriptsOn = Scripts.toggleAll();
      int message =
          scriptsOn == null
              ? R.string.scripts_unavailable
              : scriptsOn ? R.string.scripts_now_on : R.string.scripts_now_off;
      result =
          pipeline.returnFeedback(eventId, Feedback.requestedSpeech(service.getString(message)));
    } else if (FeatureFlagReader.enableAnnounceCurrentTitle(service)
        && action.equals(service.getString(R.string.shortcut_value_announce_current_title))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.requestedSpeech(screenState.getActiveWindowTitle()));
    } else if (FeatureFlagReader.enableAnnouncePhoneticPronunciation(service)
        && action.equals(
            service.getString(R.string.shortcut_value_announce_phonetic_pronunciation))) {
      result =
          pipeline.returnFeedback(
              eventId,
              Feedback.requestedSpeech(
                  processorPhoneticLetters.getPhoneticText(
                      AccessibilityNodeInfoUtils.getNodeText(
                          accessibilityFocusMonitor.getAccessibilityFocus(
                              /* useInputFocusIfEmpty= */ false)))));
    } else if (action.equals(
        service.getString(R.string.shortcut_value_repeat_last_spoken_phrase))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.part().setSpeech(Feedback.Speech.create(REPEAT_LAST)));
    } else if (action.equals(
        service.getString(R.string.shortcut_value_repeat_last_spoken_phrase_slower))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.part().setSpeech(Feedback.Speech.create(REPEAT_LAST_SLOWER)));
    } else if (action.equals(service.getString(R.string.shortcut_value_spell_last_spoken_phrase))) {
      result =
          pipeline.returnFeedback(
              eventId, Feedback.part().setSpeech(Feedback.Speech.create(SPELL_LAST)));
    } else if (action.equals(service.getString(R.string.shortcut_value_speech_history))) {
      result = SpeechHistoryFragment.open(service);
    } else if (action.equals(
        service.getString(R.string.shortcut_value_translate_last_spoken_phrase))) {
      AccessibilityNodeInfoCompat focus =
          accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true);
      AccessibilityNodeInfoCompat editing =
          accessibilityFocusMonitor.getEditingNodeFromFocusedKeyboard(focus);
      translateCommand.translateLast(editing != null ? editing : focus);
      result = true;
    } else if (ScriptCommands.isCommand(action)) {
      if (!Scripts.runCommand(action)) {
        pipeline.returnFeedback(
            eventId, Feedback.speech(service.getString(R.string.script_command_not_running)));
      }
    } else if (Macros.isFolderCommand(action)) {
      result = menuManager.showMacroFolder(action, eventId);
    } else if (Macros.isCommand(action)) {
      result = MacroRunner.runCommand(action);
    } else if (CommandMenus.isCommand(action)) {
      result = menuManager.showCustomMenu(action, eventId);
    } else if (MenuCommands.isMenuOnly(service, action)) {
      result = menuManager.showMenuItemCommand(action, eventId);
    } else if (ReadingControlCommands.settingOf(action) != null) {
      selectorController.adjustSettingByCommand(
          eventId, ReadingControlCommands.settingOf(action), ReadingControlCommands.isNext(action));
    } else if (LiveRecognition.isCommand(action)) {
      result = LiveRecognition.runCommand(service, action);
    } else if (PlaceMarkerCommands.isCommand(action)) {
      result = selectorController.runPlaceMarkerCommand(eventId, action);
    } else if (AppWidgetCommands.isCommand(action)) {
      AppWidgetReader.readForSpeech(
          service,
          AppWidgetCommands.idOf(action),
          text -> pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.requestedSpeech(text)));
      result = true;
    } else if (action.equals(service.getString(R.string.shortcut_value_text_entities))) {
      result = menuManager.showMenu(TEXT_ENTITIES, eventId);
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_auto_translation))) {
      selectorController.switchOnOrOffAutoTranslation(eventId, /* hint= */ null);
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_equalizer))) {
      selectorController.switchEqualizerOnOrOff(eventId, /* hint= */ null);
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_switch_languages))) {
      boolean on =
          LanguageSwitchCommands.toggleSwitchLanguages(
              service, SharedPreferencesUtils.getSharedPreferences(service));
      speak(
          service.getString(
              on ? R.string.switch_languages_now_on : R.string.switch_languages_now_off));
    } else if (action.equals(
        service.getString(R.string.shortcut_value_toggle_identify_languages_from_words))) {
      boolean on =
          LanguageSwitchCommands.toggleIdentifyFromWords(
              SharedPreferencesUtils.getSharedPreferences(service));
      speak(
          service.getString(
              on
                  ? R.string.identify_languages_from_words_now_on
                  : R.string.identify_languages_from_words_now_off));
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_speech_dictionary))) {
      boolean on =
          SpeechDictionary.toggle(service, SharedPreferencesUtils.getSharedPreferences(service));
      speak(
          service.getString(
              on ? R.string.speech_dictionary_now_on : R.string.speech_dictionary_now_off));
    } else if (action.equals(service.getString(R.string.shortcut_value_toggle_speech_earpiece))) {
      String stream = SpeechEarpiece.toggle(SharedPreferencesUtils.getSharedPreferences(service));
      speak(SpeechEarpiece.streamName(service, stream));
    } else if (SandflyAi.getFeatures() != null
        && action.equals(service.getString(R.string.shortcut_value_ai_agent))) {
      SandflyAi.getFeatures().startAgent(service);
      result = true;
    } else if (SandflyAi.getFeatures() != null
        && SandflyAi.getFeatures().runCommand(service, action)) {
      result = true;
    } else if (FeatureFlagReader.enableSpeechPitchKeyboard(service)
        && action.equals(service.getString(R.string.shortcut_value_speech_pitch_decrease))) {
      result = speechRateAndPitchActor.changeSpeechPitch(false);
    } else if (FeatureFlagReader.enableSpeechPitchKeyboard(service)
        && action.equals(service.getString(R.string.shortcut_value_speech_pitch_increase))) {
      result = speechRateAndPitchActor.changeSpeechPitch(true);
    } else if (FeatureFlagReader.enableSpeechRateKeyboard(service)
        && action.equals(service.getString(R.string.shortcut_value_speech_rate_decrease))) {
      selectorController.changeSpeechRate(eventId, false);
    } else if (FeatureFlagReader.enableSpeechRateKeyboard(service)
        && action.equals(service.getString(R.string.shortcut_value_speech_rate_increase))) {
      selectorController.changeSpeechRate(eventId, true);
    } else if (action.equals(service.getString(R.string.shortcut_long_press_sandfly_exit))) {
      service.requestDisableSandFlyBySandFlyExitBanner();
    }

    if (!result) {
      // Show failure hint if perform action fail.
      pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
    }
  }

  public boolean isFingerprintGestureAssigned(int fingerprintGestureId) {
    return !TextUtils.equals(
        service.getString(R.string.shortcut_value_unassigned),
        actionFromFingerprintGesture(fingerprintGestureId));
  }

  @SuppressWarnings("NewApi")
  public void onGesture(int gestureId, EventId eventId) {
    RecentUserInput.mark();
    OutputMute.onUserInput("gesture");
    if (gestureId == GESTURE_FAKED_SPLIT_TYPING_AND_HOLD) {
      // The intended behavior is simulating the non-customizable gesture "double-tap-and-hold".
      gestureId = GESTURE_DOUBLE_TAP_AND_HOLD;
    }
    if (GestureTrainerHooks.onGesture(gestureId)) {
      return;
    }
    if (gestureHandledByTraining(gestureId, /* isFingerprintGesture= */ false)) {
      return;
    }
    if (disabledGestures.contains(gestureId)) {
      return;
    }
    if (menuManager.consumeGestureForRadialMenu()) {
      return;
    }

    if (LiveRecognition.onGesture(gestureId)) {
      return;
    }
    // The math explorer takes swipes and double tap while it is on.
    if (MathExplorer.onGesture(service, gestureId)) {
      return;
    }
    // Quick Tasks take a few gestures for the three seconds after the Quick Tasks command.
    String quickTask = QuickTasks.action(gestureShortcutMapping.getGestureKey(gestureId));
    if (quickTask != null) {
      stopSpeechForGesture(quickTask, eventId);
      performGestureAction(quickTask, eventId, gestureId);
      return;
    }
    // While this phone controls a computer through NVDA Remote with gesture keys on, a gesture with
    // a key sends it to the computer, unless it runs an NVDA Remote command.
    if (GestureKeys.isActive()
        && GestureKeys.onGesture(
            gestureShortcutMapping.getGestureKey(gestureId),
            gestureShortcutMapping.getActionKeyFromGestureId(gestureId))) {
      return;
    }
    // Scripts take the gesture unless a source before them in Gestures > Gesture order gives it a
    // command.
    GestureOrder.@Nullable Source source = gestureShortcutMapping.getActionSource(gestureId);
    boolean beforeScripts = source != null && GestureOrder.beforeScripts(source);
    boolean fromProfile = source == GestureOrder.Source.PROFILE;
    String action = gestureShortcutMapping.getActionKeyFromGestureId(gestureId);
    // Rows and columns, the table reading control, always takes Swipe left and Swipe right, whatever
    // a gesture profile, an app or a script gives them.
    boolean columnSwipe =
        actorState.getDirectionNavigation().getCurrentGranularity() == CursorGranularity.ROW_COLUMN
            && (gestureId == AccessibilityService.GESTURE_SWIPE_LEFT
                || gestureId == AccessibilityService.GESTURE_SWIPE_RIGHT);
    if (columnSwipe) {
      action =
          service.getString(
              gestureId == AccessibilityService.GESTURE_SWIPE_LEFT
                  ? R.string.shortcut_value_column_left
                  : R.string.shortcut_value_column_right);
    }
    LogUtils.v(
        LOG_TAG,
        "Recognized gesture id: %d [%s] , action: [%s]",
        gestureId,
        GestureShortcutMapping.getGestureString(service, gestureId),
        action);
    stopSpeechForGesture(action, eventId);
    GestureSpeechTiming.onGesture(action);
    if (TutorialHooks.onGesture(gestureId, action)) {
      return;
    }
    String fallbackAction = action;
    int fallbackGestureId = gestureId;
    // A script can hand the gesture back later, so the fallback keeps which gesture it was.
    if (!beforeScripts
        && !columnSwipe
        && !turnsScriptsOff(action)
        && Scripts.onGesture(
            gestureId,
            () -> performGestureAction(fallbackAction, eventId, fallbackGestureId))) {
      return;
    }
    performingProfileGesture = fromProfile && !columnSwipe;
    try {
      performGestureAction(action, eventId, gestureId);
    } finally {
      performingProfileGesture = false;
    }
  }

  /**
   * The direction of the swipe the scroll command [action], run by the gesture [gestureId], sends to
   * the lock screen or the home screen: see {@link ScrollSwipeDirection#forCommand}. {@link
   * ScrollSwipeDirection#NONE} for other commands.
   */
  private int homeScreenSwipeDirection(@Nullable String action, int gestureId) {
    if (action == null) {
      return ScrollSwipeDirection.NONE;
    }
    int named;
    if (action.equals(service.getString(R.string.shortcut_value_scroll_up))) {
      named = ScrollSwipeDirection.UP;
    } else if (action.equals(service.getString(R.string.shortcut_value_scroll_down))) {
      named = ScrollSwipeDirection.DOWN;
    } else if (action.equals(service.getString(R.string.shortcut_value_scroll_left))) {
      named = ScrollSwipeDirection.LEFT;
    } else if (action.equals(service.getString(R.string.shortcut_value_scroll_right))) {
      named = ScrollSwipeDirection.RIGHT;
    } else if (action.equals(service.getString(R.string.shortcut_value_scroll_forward))
        || action.equals(service.getString(R.string.shortcut_value_scroll_back))) {
      named = ScrollSwipeDirection.NONE;
    } else {
      return ScrollSwipeDirection.NONE;
    }
    return ScrollSwipeDirection.forCommand(named, gestureId);
  }

  /**
   * The lock screen and the launcher never see the gesture that runs a scroll command, so a gesture
   * whose scroll goes up or down sends SandFly's own swipe there instead of scrolling, whatever its
   * gesture: Scroll up, and Scroll forward or Scroll back on a swipe up, such as Two-finger swipe up
   * or VoiceOver's Three-finger swipe up, send one finger up on the lock screen to unlock it or
   * show the PIN, pattern or password, and on the launcher to open its apps list.
   * Scroll down, and the two on a swipe down, send one finger down on the launcher, which opens the
   * notification shade where the launcher does that. The launcher's lists, such as its apps list,
   * and a lock screen list that can scroll up scroll as in other apps; see {@link
   * SwipeUp#verticalScrollSwipe}. Runs only for the gesture being performed, after the tutorial and
   * scripts had it, not for keys or other commands. Returns whether the swipe was sent.
   */
  private boolean swipeForVerticalScroll(String action) {
    if (performingGestureId == NO_GESTURE) {
      return false;
    }
    int direction = homeScreenSwipeDirection(action, performingGestureId);
    if (direction != ScrollSwipeDirection.UP && direction != ScrollSwipeDirection.DOWN) {
      return false;
    }
    boolean up = direction == ScrollSwipeDirection.UP;
    int target = swipeUp.verticalScrollSwipe(up);
    boolean sent;
    if (target == SwipeUp.LOCK_SCREEN) {
      sent = swipeUp.swipeUp();
    } else if (target == SwipeUp.HOME_SCREEN) {
      sent = up ? swipeUp.swipeUp() : swipeUp.swipeDown();
    } else {
      sent = false;
    }
    if (sent) {
      LogUtils.i(
          LOG_TAG,
          "%s sent a swipe %s to the lock screen or the launcher",
          action,
          up ? "up" : "down");
    } else {
      logNoHomeScreenSwipe(action);
    }
    return sent;
  }

  /**
   * Scrolls a page for Scroll forward or Scroll back. Outside the home screen and the lock screen, a
   * list that doesn't move for its scroll action gets a swipe, as with the Scroll reading control.
   */
  private boolean scrollPage(boolean forward, EventId eventId) {
    if (swipeUp.isHomeScreenShown() || swipeUp.isLockScreenShown()) {
      return pipeline.returnFeedback(
          eventId, Feedback.focusDirection(forward ? NEXT_PAGE : PREVIOUS_PAGE));
    }
    return selectorController.scrollForwardBackward(eventId, forward);
  }

  /**
   * Scroll forward or Scroll back that scrolled nothing, run by a swipe left or right, sends a
   * swipe across the home screen in the direction of that swipe; see {@link
   * #swipeSidewaysOnHomeScreen}.
   */
  private boolean swipeSidewaysForPageScroll(String action) {
    int direction = homeScreenSwipeDirection(action, performingGestureId);
    return (direction == ScrollSwipeDirection.LEFT || direction == ScrollSwipeDirection.RIGHT)
        && swipeSidewaysOnHomeScreen(action, direction == ScrollSwipeDirection.LEFT);
  }

  /**
   * Scroll left or Scroll right on the home screen that scrolled nothing, as Scroll right does on
   * the first page, sends a one-finger swipe across the screen, as a two-finger swipe passed to the
   * launcher does, whatever gesture or key ran it: One UI Home shows Samsung Free or Google
   * Discover to the left of the first page. The swipe isn't sent if the launcher reports a scroll
   * or an announcement first: its scroll action moved the page although it reported failure, and
   * the swipe would move a second page (report 1044). Returns whether the swipe is to be sent.
   */
  private boolean swipeSidewaysOnHomeScreen(String action, boolean left) {
    if (!swipeUp.isHomeScreenShown()) {
      logNoHomeScreenSwipe(action);
      return false;
    }
    DisplayMetrics metrics = service.getResources().getDisplayMetrics();
    Rect screen = new Rect(0, 0, metrics.widthPixels, metrics.heightPixels);
    float[] line = SidewaysSwipe.swipeLine(screen, screen, left);
    boolean sent = line != null && SidewaysSwipe.sendUnlessHomeScreenMoves(service, line);
    if (sent) {
      LogUtils.i(LOG_TAG, "%s sent a swipe %s to the launcher", action, left ? "left" : "right");
    } else {
      logNoHomeScreenSwipe(action);
    }
    return sent;
  }

  /** Logs why [action] sent no swipe to the lock screen or the launcher. */
  private void logNoHomeScreenSwipe(String action) {
    if (!LogUtils.shouldLog(Log.DEBUG)) {
      return;
    }
    LogUtils.d(
        LOG_TAG,
        "%s sent no swipe: lock screen %b, active window of %s, app in front %s, home apps %s,"
            + " touches can be sent %b",
        action,
        swipeUp.isLockScreenShown(),
        swipeUp.activeWindowPackage(),
        AppGestures.appShown(),
        HomeScreenPages.launcherPackages(service),
        SyntheticTouches.isAvailable());
  }

  /** Opens the Add label or Edit label dialog for the focused item. */
  private boolean addOrEditLabel() {
    AccessibilityNodeInfoCompat node =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    LabelManager.State labels = actorState.getLabelManagerState();
    if (node == null || !labels.supportsLabel(node)) {
      pipeline.returnFeedback(
          EVENT_ID_UNTRACKED,
          Feedback.speech(service.getString(R.string.voice_commands_cannot_label_feedback)));
      return false;
    }
    long labelId = labels.getLabelIdForNode(node);
    return labelId == Label.NO_ID
        ? LabelDialogManager.addLabel(
            service,
            SandFlyLabelManager.labelResourceName(node),
            /* needToRestoreFocus= */ true,
            pipeline)
        : LabelDialogManager.editLabel(service, labelId, /* needToRestoreFocus= */ true, pipeline);
  }

  /**
   * Stops speech, playing or queued, before the command {@code action} of a recognised gesture
   * runs, with Stop speech when touching the screen off. With the setting on, the start of the
   * touch has already stopped it. With it off, nothing else stops window names, notifications,
   * announcements and other speech that new speech can't interrupt, and the gesture's speech
   * would wait for them. Commands that adjust speech, such as volume or speech rate, leave it
   * playing; see {@link SpeechAdjustingCommands}.
   */
  private void stopSpeechForGesture(@Nullable String action, EventId eventId) {
    if (FocusFeedbackMapper.touchStopsSpeech()
        || TextUtils.isEmpty(action)
        || !actorState.getSpeechState().isSpeakingOrQueued()
        || action.equals(service.getString(R.string.shortcut_value_unassigned))
        || SpeechAdjustingCommands.keepsSpeech(service, action)) {
      return;
    }
    pipeline.returnFeedback(eventId, Feedback.part().setInterruptGentle(true));
  }

  /**
   * Stops speech as the second finger of a one-finger double tap goes down, as {@link
   * #stopSpeechForGesture} does when the double tap ends. Speech plays on where the double tap
   * would not run its command, and where a triple tap, which the touch may still become, runs a
   * command that adjusts speech.
   */
  public void stopSpeechForDoubleTap(EventId eventId) {
    int doubleTap = AccessibilityService.GESTURE_DOUBLE_TAP;
    if (FocusFeedbackMapper.touchStopsSpeech()
        || disabledGestures.contains(doubleTap)
        || captureGestureIdToAnnouncements.containsKey(doubleTap)
        || RadialMenuController.getAnyShowing()) {
      return;
    }
    String tripleTap = gestureAction(GestureManifold.GESTURE_TRIPLE_TAP);
    if (!TextUtils.isEmpty(tripleTap) && SpeechAdjustingCommands.keepsSpeech(service, tripleTap)) {
      return;
    }
    stopSpeechForGesture(gestureAction(doubleTap), eventId);
  }

  /** Returns the command that the gesture {@code gestureId} runs now, a Quick Task's first. */
  private @Nullable String gestureAction(int gestureId) {
    String quickTask = QuickTasks.action(gestureShortcutMapping.getGestureKey(gestureId));
    return quickTask != null ? quickTask : gestureShortcutMapping.getActionKeyFromGestureId(gestureId);
  }

  /** Performs [action] of the gesture [gestureId], noting the gesture. */
  private void performGestureAction(String action, EventId eventId, int gestureId) {
    int previousGestureId = performingGestureId;
    performingGestureId = gestureId;
    try {
      performAction(action, eventId);
    } finally {
      performingGestureId = previousGestureId;
    }
  }

  /**
   * Whether the gesture being performed increases a value, such as a slider's, or null when no
   * straight swipe is being performed.
   */
  private @Nullable Boolean swipeIncreasesValue() {
    if (performingGestureId == NO_GESTURE) {
      return null;
    }
    return SwipeValueDirection.increases(performingGestureId, GestureMirroring.isOn(service));
  }

  public void setCaptureGestureIdToAnnouncements(
      @NonNull ImmutableMap<Integer, Integer> captureGestureIdToAnnouncements,
      @NonNull ImmutableMap<Integer, Integer> captureFingerprintGestureIdToAnnouncements) {
    this.captureGestureIdToAnnouncements.clear();
    if (!captureGestureIdToAnnouncements.isEmpty()) {
      this.captureGestureIdToAnnouncements.putAll(captureGestureIdToAnnouncements);
    }

    this.captureFingerprintGestureIdToAnnouncements.clear();
    if (!captureFingerprintGestureIdToAnnouncements.isEmpty()) {
      this.captureFingerprintGestureIdToAnnouncements.putAll(
          captureFingerprintGestureIdToAnnouncements);
    }
    onTrainingOpen(/* open= */ true);
  }

  /** Sets where Speak position finds scroll positions and the cursor in text that apps move. */
  public void setPositionSources(
      ScrollEventInterpreter scrollEventInterpreter, TextTraversalTracker textTraversalTracker) {
    this.scrollEventInterpreter = scrollEventInterpreter;
    this.textTraversalTracker = textTraversalTracker;
  }

  /** Returns the position of the focused item for Speak position. */
  private String describePosition() {
    @Nullable AccessibilityNodeInfoCompat focused =
        accessibilityFocusMonitor.getAccessibilityFocus(false);
    @Nullable ScrollEventInterpreter scrolls = scrollEventInterpreter;
    @Nullable TextTraversalTracker traversals = textTraversalTracker;
    @Nullable TextCursor cursor =
        TextPosition.cursorOf(
            focused,
            actorState.getDirectionNavigation().ownTextCursor(focused),
            traversals == null ? null : traversals.cursor());
    return ItemPosition.describe(
        service,
        focused,
        cursor,
        node -> scrolls == null ? -1 : scrolls.scrollPercent(node));
  }

  /** Notes whether the training is open, whose current page may take gestures. */
  public void onTrainingOpen(boolean open) {
    boolean takes = false;
    if (open) {
      for (int gestureId : captureGestureIdToAnnouncements.keySet()) {
        if (GestureConfiguration.isTwoDirectionSwipe(gestureId)) {
          takes = true;
          break;
        }
      }
    }
    trainingTakesTwoDirectionSwipes = takes;
    trainingTakesGestures = open && !captureGestureIdToAnnouncements.isEmpty();
  }

  /**
   * Returns whether an open training page takes gestures, which then need multi-finger taps to wait
   * for a further tap.
   */
  public static boolean trainingTakesGestures() {
    return trainingTakesGestures;
  }

  /**
   * Returns whether an open training page takes back-and-forth or angle gestures, which then need
   * swipes to wait for the lift.
   */
  public static boolean trainingTakesTwoDirectionSwipes() {
    return trainingTakesTwoDirectionSwipes;
  }

  /**
   * Whether the action is the one that turns all scripts off. Scripts are never offered the gesture
   * it is assigned to, so a script that takes over gestures can't take that one.
   */
  private boolean turnsScriptsOff(@Nullable String action) {
    return service.getString(R.string.shortcut_value_toggle_scripts).equals(action);
  }

  private boolean gestureHandledByTraining(int gestureId, boolean isFingerprintGesture) {
    // TalkBack can ignore the gesture, which is handled by OnGestureListener.onCaptureGesture(), if
    // captured gesture list exists and the current window is training.
    @Nullable Integer feedbackResId =
        isFingerprintGesture
            ? captureFingerprintGestureIdToAnnouncements.get(gestureId)
            : captureGestureIdToAnnouncements.get(gestureId);
    if (feedbackResId == null || feedbackResId == UNKNOWN_ANNOUNCEMENT) {
      return false;
    }
    // Checked last: it asks the app for the window's nodes, which holds up every gesture.
    if (!isOnTrainingPage()) {
      return false;
    }

    // An announcement says what the gesture does by default. If the user gave the gesture another
    // action, say the gesture and that action instead.
    if (!isFingerprintGesture
        && feedbackResId != ANNOUNCE_REAL_ACTION
        && !TutorialGestureUses.announcementStillTrue(
            service, feedbackResId, gestureShortcutMapping.getActionKeyFromGestureId(gestureId))) {
      feedbackResId = ANNOUNCE_REAL_ACTION;
    }

    String feedbackString;
    if (feedbackResId == ANNOUNCE_REAL_ACTION) {
      SpannableStringBuilder gestureAndAction = new SpannableStringBuilder();
      if (isFingerprintGesture) {
        StringBuilderUtils.appendWithSeparator(
            gestureAndAction,
            GestureShortcutMapping.getFingerprintGestureString(service, gestureId),
            GestureShortcutMapping.getActionString(
                service, gestureShortcutMapping.getActionKeyFromFingerprintGestureId(gestureId)));
      } else {
        StringBuilderUtils.appendWithSeparator(
            gestureAndAction,
            GestureShortcutMapping.getGestureString(service, gestureId),
            GestureShortcutMapping.getActionString(
                service, gestureShortcutMapping.getActionKeyFromGestureId(gestureId)));
      }
      feedbackString = gestureAndAction.toString();
    } else {
      feedbackString = service.getString(feedbackResId);
    }
    pipeline.returnFeedback(
        /* eventId= */ null,
        Feedback.speech(
            feedbackString,
            SpeakOptions.create().setQueueMode(QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH)));
    return true;
  }

  /** Returns true if the active window is training activity. */
  private boolean isOnTrainingPage() {
    // Compares resource ID with all child nodes on the active window if navigate-up arrow is
    // shown because the first child node is the navigate-up arrow which is no resource ID.
    return WindowUtils.rootChildMatchesResId(service, TrainingActivity.ROOT_RES_ID);
  }

  /**
   * Runs the command of a back tap or a shake, named by its preference key on the Gestures screen
   * without a gesture set.
   */
  public void onAccelerometerGesture(String key, EventId eventId) {
    String unassigned = service.getString(R.string.shortcut_value_unassigned);
    String action = gestureShortcutMapping.getActionKeyFromPrefKey(key, unassigned);
    LogUtils.v(LOG_TAG, "Accelerometer gesture [%s], action: [%s]", key, action);
    Runnable perform =
        () -> {
          if (TextUtils.isEmpty(action) || action.equals(unassigned)) {
            return;
          }
          pipeline.returnFeedback(eventId, Feedback.part().setInterruptGentle(true));
          performAction(action, eventId);
        };
    // While this phone controls a computer through NVDA Remote with gesture keys on, a gesture with
    // a key sends it to the computer, unless it runs an NVDA Remote command.
    if (GestureKeys.isActive() && GestureKeys.onGesture(key, action)) {
      return;
    }
    // Scripts take the gesture unless a source before them in Gestures > Gesture order gives it a
    // command.
    GestureOrder.@Nullable Source source = gestureShortcutMapping.getActionSourceFromPrefKey(key);
    boolean beforeScripts = source != null && GestureOrder.beforeScripts(source);
    if (!beforeScripts && !turnsScriptsOff(action) && Scripts.onAccelerometerGesture(key, perform)) {
      return;
    }
    perform.run();
  }

  /**
   * The interruptAllFeedback inside performAction is effective only when CRM is active.. Here to
   * perform an equivalent logic(by interruptGentle) to interrupt feedback when CRM is inactive.
   */
  public void onFingerprintGesture(int fingerprintGestureId, EventId eventId) {
    if (GestureTrainerHooks.onFingerprintGesture(fingerprintGestureId)) {
      return;
    }
    if (gestureHandledByTraining(fingerprintGestureId, /* isFingerprintGesture= */ true)) {
      return;
    }
    pipeline.returnFeedback(eventId, Feedback.part().setInterruptGentle(true));
    String action = actionFromFingerprintGesture(fingerprintGestureId);

    LogUtils.v(
        LOG_TAG,
        "Recognized fingerprint gesture id: %d [%s] , action: [%s]",
        fingerprintGestureId,
        GestureShortcutMapping.getFingerprintGestureString(service, fingerprintGestureId),
        action);
    if (!turnsScriptsOff(action)
        && Scripts.onFingerprintGesture(
            fingerprintGestureId, () -> performAction(action, eventId))) {
      return;
    }
    performAction(action, eventId);
  }

  /**
   * Change the action if it's not allowed in continuous reading mode.
   *
   * @param action the action mapping from preference
   */
  private void maybeInterruptAllFeedback(String action) {
    if (action.equals(service.getString(R.string.shortcut_value_previous))
        || action.equals(service.getString(R.string.shortcut_value_next))
        || action.equals(service.getString(R.string.shortcut_value_unassigned))) {
      return;
    }
    if (!actorState.getContinuousRead().isActive()) {
      if (action.equals(service.getString(R.string.shortcut_value_pause_or_resume_feedback))
          && speaker.readyToPause()) {
        // When the pause gesture is triggered in non CRM, the FullScreenReadActor must be informed
        // to reset the pause record for pending CRM.
        service.interruptFullScreenReadActor();
      }
      return;
    }

    if (action.equals(service.getString(R.string.shortcut_value_pause_or_resume_feedback))) {
      // Continuous reading pauses mid-word, as other speech does at the start of the touch.
      service.interruptAllFeedbackHoldingForPause();
    } else {
      service.interruptAllFeedback(false);
    }
  }

  /** Checks if users have changed gestures manually. */
  public static boolean isAnyGestureChanged(Context context) {
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(context);
    String[] gestureKeys = context.getResources().getStringArray(R.array.pref_shortcut_keys);
    for (String key : gestureKeys) {
      if (prefs.contains(key)) {
        return true;
      }
    }
    return false;
  }

  private @Nullable AccessibilityNodeInfoCompat getSelectTextFocus(boolean speakIfNone) {
    @Nullable AccessibilityNodeInfoCompat node =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true);
    if (AccessibilityNodeInfoUtils.isTextSelectable(node)) {
      return node;
    }
    @Nullable AccessibilityNodeInfoCompat editingNode =
        accessibilityFocusMonitor.getEditingNodeFromFocusedKeyboard(node);
    if (editingNode != null) {
      return editingNode;
    }
    // Other text is selected for copying by Backtalk; it speaks if there is none.
    if (node != null) {
      return node;
    }
    if (speakIfNone) {
      speak(service.getString(R.string.not_selectable));
    }
    return null;
  }

  /**
   * Moves the cursor to the start or end of the focused text field or of the one the keyboard in
   * focus types into, or else to the start or end of the focused item's text. Without text there,
   * moves the cursor of the text field with input focus, or of the first one on the screen.
   */
  private boolean moveToTextEdge(boolean end, EventId eventId) {
    @Nullable AccessibilityNodeInfoCompat focus =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true);
    if (accessibilityFocusMonitor.getNodeForEditingActions(focus) == null
        && pipeline.returnFeedback(
            eventId, Feedback.focusDirection(end ? TEXT_END : TEXT_START))) {
      return true;
    }
    AccessibilityNodeInfoCompat field = getEditTextFocus();
    return field != null
        && pipeline.returnFeedback(
            eventId, Feedback.edit(field, end ? CURSOR_TO_END : CURSOR_TO_BEGINNING));
  }

  /**
   * Returns the focused text field, or the text field that the keyboard in focus types into, or
   * else the text field with input focus or the first one on screen, or says that there is none
   * and returns null.
   */
  private @Nullable AccessibilityNodeInfoCompat getEditTextFocus() {
    @Nullable AccessibilityNodeInfoCompat node =
        accessibilityFocusMonitor.getTextFieldForEditingCommands(
            accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true));
    if (node != null) {
      return node;
    }
    speak(service.getString(R.string.not_editable));
    return null;
  }

  /** Returns the field that the keyboard in focus types into, or else the focused node. */
  private @Nullable AccessibilityNodeInfoCompat dictationTarget() {
    AccessibilityNodeInfoCompat focus =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true);
    AccessibilityNodeInfoCompat editing =
        accessibilityFocusMonitor.getEditingNodeFromFocusedKeyboard(focus);
    return editing != null ? editing : focus;
  }

  /**
   * The field that Dictate types into: the focused text field, or the one that the keyboard in
   * focus types into, or else, as for Paste and Clear text, the text field with input focus or the
   * first one on screen. Without one, the focused node, which dictation says isn't editable. A
   * dictation that is on is stopped, without looking for a field.
   */
  private @Nullable AccessibilityNodeInfoCompat dictationField() {
    AccessibilityNodeInfoCompat target = dictationTarget();
    if (dictation.isActive() || Role.getRole(target) == Role.ROLE_EDIT_TEXT) {
      return target;
    }
    AccessibilityNodeInfoCompat field =
        accessibilityFocusMonitor.getTextFieldForEditingCommands(target);
    return field != null ? field : target;
  }

  /**
   * Returns the text field that has input focus while a keyboard is active, or null when no field
   * is in its editing state.
   */
  private @Nullable AccessibilityNodeInfoCompat editingTextField() {
    if (!KeyboardUtils.isKeyboardActive(service)) {
      return null;
    }
    AccessibilityNodeInfoCompat field = dictationTarget();
    if (Role.getRole(field) != Role.ROLE_EDIT_TEXT || !field.isFocused()) {
      field = getEditTextInputFocus();
    }
    return field != null && field.isFocused() && field.isVisibleToUser() ? field : null;
  }

  private @Nullable AccessibilityNodeInfoCompat getEditTextInputFocus() {
    @Nullable AccessibilityNodeInfoCompat node = accessibilityFocusMonitor.getInputFocus();
    if (Role.getRole(node) == Role.ROLE_EDIT_TEXT) {
      return node;
    } else {
      return null;
    }
  }

  /** Changes to the next or previous braille command profile, with Default first, and says it. */
  private void changeBrailleCommandProfile(boolean next) {
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(service);
    if (!BrailleCommands.hasProfiles(prefs)) {
      speak(service.getString(R.string.no_braille_command_profiles));
      return;
    }
    @Nullable String name =
        BrailleCommands.select(service, prefs, BrailleCommands.adjacentId(prefs, next));
    speak(name != null ? name : service.getString(R.string.no_braille_command_profiles));
  }

  /** Braille commands, app search and typing on the screen. */
  public BrailleScreenInput getBrailleScreenInput() {
    return brailleScreenInput;
  }

  /**
   * Runs the command saved as {@code value} for a braille gesture or cell, as a gesture assigned to
   * it would. It runs even when it opens a window.
   */
  public void runBrailleCommand(String value) {
    boolean outer = runningBrailleCommand;
    runningBrailleCommand = true;
    try {
      runAction(value, EVENT_ID_UNTRACKED);
    } finally {
      runningBrailleCommand = outer;
    }
  }

  /** What braille commands reach here. */
  private final class BrailleHost implements BrailleScreenInputHost {
    @Override
    public void runCommand(String value) {
      runBrailleCommand(value);
    }

    @Override
    public void runTypedCommand(String text) {
      service.runTypedCommand(text);
    }

    @Override
    public boolean canType() {
      return isBrailleKeyboardShown() || editingTextField() != null;
    }

    @Override
    public boolean isBrailleKeyboardShown() {
      return service.isBrailleKeyboardShown();
    }

    @Override
    public boolean switchToBrailleKeyboard() {
      String id = SandFlyForBrailleUtils.enabledBrailleKeyboardId(service);
      if (TextUtils.isEmpty(id)
          || Build.VERSION.SDK_INT < Build.VERSION_CODES.R
          || !service.getSoftKeyboardController().switchToInputMethod(id)) {
        speak(service.getString(R.string.switch_to_braille_keyboard_failure_msg));
        return false;
      }
      return true;
    }

    @Override
    public boolean findText(String text, boolean forward, boolean wrap, Runnable onWrap) {
      return service.findText(text, forward, wrap, onWrap);
    }
  }

  /**
   * Speaks the result of a call command, such as Answer call: {@code noCall} when there is no call, {@code
   * permission} when Android asks for the permission, and the failure sound when it failed.
   */
  private void onCallResult(AnswerCall.Result callResult, int noCall, int permission) {
    switch (callResult) {
      case NO_CALL -> speak(service.getString(noCall));
      case PERMISSION_REQUESTED -> speak(service.getString(permission));
      case FAILED -> pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.sound(R.raw.complete));
      case DONE -> {}
    }
  }

  /**
   * Activates the button of Primary action or Secondary action, and returns whether there is one.
   * Plays the failure sound when the click fails.
   */
  private boolean activateButton(ButtonCommands.Kind kind, EventId eventId) {
    AccessibilityNodeInfoCompat button =
        ButtonCommands.find(service, SharedPreferencesUtils.getSharedPreferences(service), kind);
    if (button == null) {
      return false;
    }
    // Activating stops speech, as double tap does.
    pipeline.returnFeedback(eventId, Feedback.part().setInterruptGentle(true));
    if (!pipeline.returnFeedback(eventId, Feedback.focus(CLICK_NODE).setTarget(button))) {
      pipeline.returnFeedback(eventId, Feedback.sound(R.raw.complete));
    }
    return true;
  }

  /**
   * Speaks the status readout. With the App widgets item on, the widgets in it are read first,
   * which takes up to {@link AppWidgetReader#WAIT_MS} for widgets with lists that load their items.
   */
  private boolean announceStatus(EventId eventId) {
    List<StatusItem> items =
        StatusSettings.enabledItems(SharedPreferencesUtils.getSharedPreferences(service));
    List<SavedWidget> widgets =
        items.contains(StatusItem.APP_WIDGETS) && AppWidgetReader.isSupported(service)
            ? AppWidgetStore.inStatus(service)
            : Collections.emptyList();
    if (widgets.isEmpty()) {
      return pipeline.returnFeedback(
          eventId, Feedback.requestedSpeech(statusReader.describe(items)));
    }
    AppWidgetReader.readForStatus(
        service,
        widgets,
        texts ->
            pipeline.returnFeedback(
                EVENT_ID_UNTRACKED,
                Feedback.requestedSpeech(
                    statusReader.describe(items, /* askForLocation= */ true, texts))));
    return true;
  }

  /** voice feedback function */
  /**
   * Opens the menu of Typing > Typing methods to switch between. The method chosen becomes Typing >
   * Typing method, and its name is spoken.
   */
  private boolean showTypingMethodMenu(EventId eventId) {
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(service);
    List<TypingMethodPref> methods = TypingMethodControl.listed(service, prefs);
    if (methods.isEmpty()) {
      speak(service.getString(R.string.typing_methods_listed_none));
      return false;
    }
    return menuManager.showChoices(
        service.getString(R.string.title_pref_typing_confirmation),
        TypingMethodControl.menuItems(service, prefs, methods),
        index -> {
          TypingMethodPref method = methods.get(index);
          TypingMethodControl.use(service, prefs, method);
          speak(service.getString(method.getTitleId()));
        },
        eventId);
  }

  private void speak(String text) {
    SpeakOptions speakOptions =
        SpeakOptions.create()
            .setFlags(
                FeedbackItem.FLAG_NO_HISTORY
                    | FeedbackItem.FLAG_FORCE_FEEDBACK_ALL);
    pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(text, speakOptions));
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
          String volumeText =
              VolumeNames.announcement(
                  service,
                  type,
                  percent,
                  service.getString(
                      value < prevValue
                          ? R.string.template_accessibility_volume_change_decrease
                          : R.string.template_accessibility_volume_change_increase,
                      percent));
          SandFlyUI.Item item =
              value < prevValue
                  ? Item.ITEM_ACCESSIBILITY_VOLUME_DECREASE
                  : Item.ITEM_ACCESSIBILITY_VOLUME_INCREASE;
          announceChangedAccessibilityVolume(lastChangeAccessibilityEventId, volumeText, item);

          handler.post(() -> volumeMonitor.removeVolumeChangedListener(a11yVolumeChangedListener));
        }
      };

  private void changeAccessibilityVolume(EventId eventId, boolean decrease) {
    boolean result =
        pipeline.returnFeedback(
            eventId,
            Feedback.adjustVolume(
                decrease ? DECREASE_VOLUME : INCREASE_VOLUME, STREAM_TYPE_ACCESSIBILITY));
    if (result) {
      refreshVolumeChangedListener(eventId);
    } else {
      String volumeText =
          service.getString(
              decrease
                  ? R.string.template_volume_change_minimum
                  : R.string.template_volume_change_maximum);
      SandFlyUI.Item item =
          decrease
              ? Item.ITEM_ACCESSIBILITY_VOLUME_MINIMUM
              : Item.ITEM_ACCESSIBILITY_VOLUME_MAXIMUM;
      announceChangedAccessibilityVolume(eventId, volumeText, item);
    }
  }

  /** Changes the media volume a step and says the new volume. */
  private void changeMediaVolume(EventId eventId, boolean decrease) {
    AudioManager audioManager = (AudioManager) service.getSystemService(Context.AUDIO_SERVICE);
    if (audioManager == null) {
      return;
    }
    int stream = AudioManager.STREAM_MUSIC;
    int min =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.P ? audioManager.getStreamMinVolume(stream) : 0;
    int max = audioManager.getStreamMaxVolume(stream);
    int volume = audioManager.getStreamVolume(stream);
    String volumeText;
    if (max <= min || (decrease && volume <= min) || (!decrease && volume >= max)) {
      volumeText =
          service.getString(
              decrease
                  ? R.string.template_volume_change_minimum
                  : R.string.template_volume_change_maximum);
    } else {
      service.ignoreSelfVolumeChange(stream);
      audioManager.adjustStreamVolume(
          stream, decrease ? AudioManager.ADJUST_LOWER : AudioManager.ADJUST_RAISE, 0);
      volume = audioManager.getStreamVolume(stream);
      int percent = Math.round(100f * (volume - min) / (max - min));
      // Consecutive changes of the media volume say its name only first.
      volumeText =
          VolumeNames.announcement(
              service,
              stream,
              percent,
              service.getString(
                  R.string.template_stream_volume_set,
                  service.getString(R.string.value_stream_music),
                  percent));
    }
    announceChangedAccessibilityVolume(
        eventId,
        volumeText,
        decrease ? Item.ITEM_ACCESSIBILITY_VOLUME_DECREASE : Item.ITEM_ACCESSIBILITY_VOLUME_INCREASE);
  }

  /** Sends a media key press to the active media session. */
  private boolean dispatchMediaKey(int keyCode) {
    AudioManager audioManager = (AudioManager) service.getSystemService(Context.AUDIO_SERVICE);
    if (audioManager == null) {
      return false;
    }
    audioManager.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, keyCode));
    audioManager.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, keyCode));
    return true;
  }

  private void refreshVolumeChangedListener(EventId eventId) {
    lastChangeAccessibilityEventId = eventId;
    // Just in case that we get interrupted in VolumeChangedListener#onVolumeChanged so we failed to
    // remove this listener when the callback is finished.
    volumeMonitor.removeVolumeChangedListener(a11yVolumeChangedListener);
    volumeMonitor.addVolumeChangedListener(a11yVolumeChangedListener);
  }

  private void announceChangedAccessibilityVolume(
      EventId eventId, String volumeText, SandFlyUI.Item item) {
    pipeline.returnFeedback(
        eventId,
        Feedback.speech(
            volumeText,
            SpeakOptions.create()
                .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT)
                .setFlags(
                    FeedbackItem.FLAG_NO_HISTORY
                        | FeedbackItem.FLAG_FORCE_FEEDBACK_ALL
                        | FeedbackItem.FLAG_SKIP_DUPLICATE)));

    pipeline.returnFeedback(
        eventId,
        Feedback.sandFlyUI(
            SandFlyUI.Action.SHOW_GESTURE_OR_KEYBOARD_ACTION_UI,
            GESTURE_OR_KEYBOARD_ACTION_OVERLAY,
            volumeText,
            /* showIcon= */ false,
            item));
  }

  private final HashSet<Integer> disabledGestures = new HashSet<>();

  public void disableGestures(int... gestures) {
    for (int gesture : gestures) {
      disabledGestures.add(gesture);
    }
  }

  public void enabledGestures(int... gestures) {
    for (int gesture : gestures) {
      disabledGestures.remove(gesture);
    }
  }
}
