/*
 * Copyright (C) 2012 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.screenreader;

import static android.accessibilityservice.AccessibilityServiceInfo.FLAG_SERVICE_HANDLES_DOUBLE_TAP;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Focus.Action.RENEW_ENSURE_FOCUS;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.PassThroughMode.Action.DISABLE_PASSTHROUGH;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.Speech.Action.INVALIDATE_FREQUENT_CONTENT_CHANGE_CACHE;
import static io.github.aaron_gh.sandfly.screenreader.SandFlyExitController.SandFlyMistriggeringRecoveryType.EVENT_SHOW_SANDFLY_EXIT_WATERMARK;
import static io.github.aaron_gh.sandfly.screenreader.SandFlyExitController.SandFlyMistriggeringRecoveryType.TYPE_ACCESSIBILITY_SHORTCUT;
import static io.github.aaron_gh.sandfly.screenreader.SandFlyExitController.SandFlyMistriggeringRecoveryType.TYPE_SANDFLY_EXIT_BANNER;
import static io.github.aaron_gh.sandfly.screenreader.SandFlyExitController.SandFlyMistriggeringRecoveryType.TYPE_SANDFLY_EXIT_WATERMARK;
import static io.github.aaron_gh.sandfly.screenreader.SandFlyServiceDumpHelperKt.getConditionDefault;
import static io.github.aaron_gh.sandfly.screenreader.SandFlyServiceDumpHelperKt.getConditionDefaultVerboseOnly;
import static io.github.aaron_gh.sandfly.screenreader.SandFlyServiceDumpHelperKt.getConditionGivenArgs;
import static io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.GESTURE_SPLIT_TAP;
import static io.github.aaron_gh.sandfly.screenreader.dynamicfeature.ModuleDownloadPrompter.Requester.ONBOARDING;
import static io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionUtils.CaptionType.ICON_LABEL;
import static io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionUtils.CaptionType.IMAGE_DESCRIPTION;
import static io.github.aaron_gh.sandfly.screenreader.ipc.IpcService.EXTRA_IS_ANY_GESTURE_CHANGED;
import static io.github.aaron_gh.sandfly.screenreader.ipc.IpcService.EXTRA_IS_ICON_DETECTION_UNAVAILABLE;
import static io.github.aaron_gh.sandfly.screenreader.ipc.IpcService.EXTRA_IS_IMAGE_DESCRIPTION_UNAVAILABLE;
import static io.github.aaron_gh.sandfly.screenreader.logging.EventLatencyLogger.EVENTS_TO_LOG_ATTRIBUTES;
import static io.github.aaron_gh.sandfly.screenreader.speech.SpeechCacheController.DEFAULT_CACHE_SUPPORT_TTS_ENGINE;
import static io.github.aaron_gh.sandfly.screenreader.speech.SpeechCacheController.DEFAULT_MAX_CACHED_WINDOWS_SIZE;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_FINISHED;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_UNKNOWN;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_UPDATE_WELCOME;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId.PAGE_ID_WELCOME_TO_SANDFLY;
import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.UNKNOWN_PAGE_INDEX;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureAnalyticsEvent.EVENT_DOUBLE_TAP_SLOP_OVER_RANGE;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureAnalyticsEvent.EVENT_TAP_TO_TOUCH_EXPLORE;
import static io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.GESTURE_FAKED_SPLIT_TYPING;
import static io.github.aaron_gh.sandfly.utils.output.SpeechControllerImpl.CAPITAL_LETTERS_TYPE_SPEAK_CAP;
import static java.util.stream.Collectors.toCollection;

import android.Manifest.permission;
import android.accessibilityservice.AccessibilityGestureEvent;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.accessibilityservice.FingerprintGestureController;
import android.accessibilityservice.FingerprintGestureController.FingerprintGestureCallback;
import android.accessibilityservice.TouchInteractionController;
import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.media.AudioManager;
import android.graphics.Region;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Build.VERSION;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import android.util.SparseArray;
import android.view.Display;
import android.view.InputDevice;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import androidx.annotation.RequiresApi;
import androidx.annotation.VisibleForTesting;
import androidx.core.content.ContextCompat;
import androidx.core.os.UserManagerCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.PageItems;
import io.github.aaron_gh.sandfly.utils.ConcurrentNodeQueries;
import io.github.aaron_gh.sandfly.utils.Filter;
import io.github.aaron_gh.sandfly.screenreader.actor.search.SearchScreenNodeStrategy;
import io.github.aaron_gh.sandfly.screenreader.applauncher.BrailleScreenInput;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionRecord;
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils;
import io.github.aaron_gh.sandfly.braille.brailledisplay.BrailleDisplay;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleImeForBrailleDisplay;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleImeForSandFly;
import io.github.aaron_gh.sandfly.braille.interfaces.ScreenReaderActionPerformer;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleCommon;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleIme.BrailleImeForSandFlyProvider;
import io.github.aaron_gh.sandfly.brailleime.BrailleIme;
import io.github.aaron_gh.sandfly.material.flags.MaterialFlags;
import io.github.aaron_gh.sandfly.screenreader.Feedback.DeviceInfo.Action;
import io.github.aaron_gh.sandfly.screenreader.PrimesController.TimerAction;
import io.github.aaron_gh.sandfly.screenreader.SandFlyExitController.TrainingState;
import io.github.aaron_gh.sandfly.screenreader.actor.AutoScrollActor;
import io.github.aaron_gh.sandfly.screenreader.actor.BrailleDisplayActor;
import io.github.aaron_gh.sandfly.screenreader.actor.ContinuousCopy;
import io.github.aaron_gh.sandfly.screenreader.actor.DimScreenActor;
import io.github.aaron_gh.sandfly.screenreader.actor.DimScreenActor.DimScreenNotifier;
import io.github.aaron_gh.sandfly.screenreader.actor.DirectionNavigationActor;
import io.github.aaron_gh.sandfly.screenreader.actor.FocusActor;
import io.github.aaron_gh.sandfly.screenreader.actor.FocusActorForScreenStateChange;
import io.github.aaron_gh.sandfly.screenreader.actor.FocusActorForTapAndTouchExploration;
import io.github.aaron_gh.sandfly.screenreader.actor.FocusManagerInternal;
import io.github.aaron_gh.sandfly.screenreader.actor.FullScreenReadActor;
import io.github.aaron_gh.sandfly.screenreader.actor.GestureReporter;
import io.github.aaron_gh.sandfly.screenreader.actor.ImageCaptioner;
import io.github.aaron_gh.sandfly.screenreader.actor.KeepScreenOnWindow;
import io.github.aaron_gh.sandfly.screenreader.actor.KeyboardActor;
import io.github.aaron_gh.sandfly.screenreader.actor.LanguageActor;
import io.github.aaron_gh.sandfly.screenreader.actor.NodeActionPerformer;
import io.github.aaron_gh.sandfly.screenreader.actor.NumberAdjustor;
import io.github.aaron_gh.sandfly.screenreader.actor.PassThroughModeActor;
import io.github.aaron_gh.sandfly.screenreader.actor.SpeechRateAndPitchActor;
import io.github.aaron_gh.sandfly.screenreader.actor.SystemActionPerformer;
import io.github.aaron_gh.sandfly.screenreader.actor.SandFlyUIActor;
import io.github.aaron_gh.sandfly.screenreader.actor.TextEditActor;
import io.github.aaron_gh.sandfly.screenreader.actor.TouchLatencyAdjustor;
import io.github.aaron_gh.sandfly.screenreader.actor.TypoNavigator;
import io.github.aaron_gh.sandfly.screenreader.actor.VolumeAdjustor;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiCoreEndpoint;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.ArateaEndpoint;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiConfiguration;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiFunctionUtils;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiRestEndpoint;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.LocalGemmaRequestPerformer;
import io.github.aaron_gh.sandfly.screenreader.actor.search.UniversalSearchActor;
import io.github.aaron_gh.sandfly.screenreader.actor.search.UniversalSearchManager;
import io.github.aaron_gh.sandfly.screenreader.actor.voicecommands.VoiceCommandActor;
import io.github.aaron_gh.sandfly.screenreader.actor.voicecommands.VoiceCommandProcessor;
import io.github.aaron_gh.sandfly.screenreader.analytics.SandFlyAnalytics.PeriodicDataProvider;
import io.github.aaron_gh.sandfly.screenreader.audio.AudioDeviceChanges;
import io.github.aaron_gh.sandfly.screenreader.audio.AudioDeviceRouter;
import io.github.aaron_gh.sandfly.screenreader.audio.AccessibilityAudioWatcher;
import io.github.aaron_gh.sandfly.screenreader.backup.SettingsProfiles;
import io.github.aaron_gh.sandfly.screenreader.braille.BrailleHelper;
import io.github.aaron_gh.sandfly.screenreader.braille.SandFlyForBrailleCommonImpl;
import io.github.aaron_gh.sandfly.screenreader.braille.SandFlyForBrailleDisplayImpl;
import io.github.aaron_gh.sandfly.screenreader.braille.SandFlyForBrailleImeImpl;
import io.github.aaron_gh.sandfly.screenreader.braille.SandFlyForBrailleImeImpl.SandFlyPrivateMethodProvider;
import io.github.aaron_gh.sandfly.screenreader.commands.RemovedCommands;
import io.github.aaron_gh.sandfly.screenreader.calls.CallNotifications;
import io.github.aaron_gh.sandfly.screenreader.calls.CallerAnnouncer;
import io.github.aaron_gh.sandfly.screenreader.clipboard.ClipboardHistoryOverlay;
import io.github.aaron_gh.sandfly.screenreader.screengrid.ScreenGrid;
import io.github.aaron_gh.sandfly.screenreader.compositor.ActionsAvailable;
import io.github.aaron_gh.sandfly.screenreader.compositor.ClickFeedback;
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor;
import io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.EarlyFocusSpeech;
import io.github.aaron_gh.sandfly.screenreader.compositor.EventFilter;
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables;
import io.github.aaron_gh.sandfly.screenreader.compositor.ItemTypes;
import io.github.aaron_gh.sandfly.screenreader.compositor.PreparedFocusSpeech;
import io.github.aaron_gh.sandfly.screenreader.compositor.roledescription.InsertionPoint;
import io.github.aaron_gh.sandfly.screenreader.compositor.roledescription.ItemDetailsOrder;
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ListMenuManager;
import io.github.aaron_gh.sandfly.screenreader.controller.TelevisionNavigationController;
import io.github.aaron_gh.sandfly.screenreader.controlsounds.ControlSoundsSettings;
import io.github.aaron_gh.sandfly.screenreader.dictation.DictationSettings;
import io.github.aaron_gh.sandfly.screenreader.dictation.RecognitionModelKeeper;
import io.github.aaron_gh.sandfly.screenreader.dictation.SandflyDictation;
import io.github.aaron_gh.sandfly.screenreader.directtouch.DirectTouchController;
import io.github.aaron_gh.sandfly.screenreader.keyboard.CtrlToApps;
import io.github.aaron_gh.sandfly.screenreader.feedbackpolicy.KeyboardWindowSounds;
import io.github.aaron_gh.sandfly.screenreader.directtouch.DirectTouchSettings;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.AccessibilityEventProcessor;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.AccessibilityEventProcessor.SandFlyListener;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.AccessibilityAudioVolumeKeys;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.SpeechVolumeKeys;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.PhoneticLetterMode;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.RepeatedSymbols;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorEmojiTraversal;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorEventQueue;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorMagnification;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorPhoneticLetters;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorVolumeStream;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorVolumeStream.TouchInteractingIndicator;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.VolumeKeyCommands;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.VolumeKeyIgnoredApps;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.VolumeKeyTextMoves;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.VolumeKeyPresses;
import io.github.aaron_gh.sandfly.screenreader.feedbackpolicy.AppSpeechFilter;
import io.github.aaron_gh.sandfly.screenreader.feedbackpolicy.ScreenFeedbackManager;
import io.github.aaron_gh.sandfly.screenreader.feedbackpolicy.SoundOrSpeech;
import io.github.aaron_gh.sandfly.screenreader.feedbackpolicy.WindowNamesSetting;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.flags.Flags;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusFeedbackMapper;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForLogicalNavigation;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.ScrollAhead;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.TextInsideItemsSetting;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForScreenStateChange;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.HomeScreenPages;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.LiftCancelStrip;
import io.github.aaron_gh.sandfly.screenreader.gesture.AndroidGestureNavigation;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.LiftToActivateMode;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.TraversalTreeCache;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.WindowNodePrefetcher;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.interpreter.ScreenStateMonitor;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.interpreter.TouchExplorationInterpreter;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.AccessibilityFocusActionHistory;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo;
import io.github.aaron_gh.sandfly.screenreader.gesture.AccelerometerGestures;
import io.github.aaron_gh.sandfly.screenreader.gesture.GboardPopupNotes;
import io.github.aaron_gh.sandfly.screenreader.gesture.SingleTapZone;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureController;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureLayout;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureLayoutActivity;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureHistory;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureOrder;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureProfiles;
import io.github.aaron_gh.sandfly.screenreader.gesture.ItemGestures;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping;
import io.github.aaron_gh.sandfly.screenreader.gesture.KeyboardExploration;
import io.github.aaron_gh.sandfly.screenreader.web.BrowseBuffers;
import io.github.aaron_gh.sandfly.screenreader.gesture.KeyboardHover;
import io.github.aaron_gh.sandfly.screenreader.gesture.OtherTouchServices;
import io.github.aaron_gh.sandfly.screenreader.gesture.PowerCommands;
import io.github.aaron_gh.sandfly.screenreader.gesture.QuickTasks;
import io.github.aaron_gh.sandfly.screenreader.gesture.SidewaysSwipe;
import io.github.aaron_gh.sandfly.screenreader.gesture.SyntheticTouches;
import io.github.aaron_gh.sandfly.screenreader.gesture.TapToMoveFocus;
import io.github.aaron_gh.sandfly.screenreader.gesture.TextTraversalTracker;
import io.github.aaron_gh.sandfly.screenreader.touchlock.TouchLock;
import io.github.aaron_gh.sandfly.screenreader.gesture.TwoFingerRotationTracker;
import io.github.aaron_gh.sandfly.screenreader.gesture.VibrationWatchGestureSettings;
import io.github.aaron_gh.sandfly.screenreader.handwriting.HandwritingKeyboardHost;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionStorage;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageCaptionUtils.CaptionType;
import io.github.aaron_gh.sandfly.screenreader.imagecaption.ImageContents;
import io.github.aaron_gh.sandfly.screenreader.individualfeedback.IndividualFeedbackSettings;
import io.github.aaron_gh.sandfly.screenreader.individualfeedback.SoundVibrations;
import io.github.aaron_gh.sandfly.screenreader.interpreters.AccessibilityEventIdleInterpreter;
import io.github.aaron_gh.sandfly.screenreader.interpreters.AccessibilityFocusInterpreter;
import io.github.aaron_gh.sandfly.screenreader.interpreters.AutoScrollInterpreter;
import io.github.aaron_gh.sandfly.screenreader.interpreters.DirectionNavigationInterpreter;
import io.github.aaron_gh.sandfly.screenreader.interpreters.FullScreenReadInterpreter;
import io.github.aaron_gh.sandfly.screenreader.interpreters.HintEventInterpreter;
import io.github.aaron_gh.sandfly.screenreader.interpreters.InputFocusInterpreter;
import io.github.aaron_gh.sandfly.screenreader.interpreters.ManualScrollInterpreter;
import io.github.aaron_gh.sandfly.screenreader.interpreters.PassThroughModeInterpreter;
import io.github.aaron_gh.sandfly.screenreader.interpreters.ScrollPositionInterpreter;
import io.github.aaron_gh.sandfly.screenreader.interpreters.StateChangeEventInterpreter;
import io.github.aaron_gh.sandfly.screenreader.interpreters.SubtreeChangeEventInterpreter;
import io.github.aaron_gh.sandfly.screenreader.interpreters.UiChangeEventInterpreter;
import io.github.aaron_gh.sandfly.screenreader.ipc.IpcService;
import io.github.aaron_gh.sandfly.screenreader.ipc.IpcService.IpcClientCallback;
import io.github.aaron_gh.sandfly.screenreader.ipc.IpcService.ServerOnDestroyListener;
import io.github.aaron_gh.sandfly.screenreader.keyboard.ArrowKeyNav;
import io.github.aaron_gh.sandfly.screenreader.keyboard.BackspaceAtStart;
import io.github.aaron_gh.sandfly.screenreader.keyboard.FastSearch;
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyComboManager;
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyFocusSync;
import io.github.aaron_gh.sandfly.screenreader.keyboard.AccessibilityBrailleKeys;
import io.github.aaron_gh.sandfly.screenreader.keyboard.SandFlyKeyboardHost;
import io.github.aaron_gh.sandfly.screenreader.keyboard.SandFlyKey;
import io.github.aaron_gh.sandfly.screenreader.keyboardinput.KeyboardInputController;
import io.github.aaron_gh.sandfly.screenreader.keyboardecho.KeyboardEchoSettings;
import io.github.aaron_gh.sandfly.screenreader.labeling.CustomLabelManager;
import io.github.aaron_gh.sandfly.screenreader.labeling.StoragelessLabelManager;
import io.github.aaron_gh.sandfly.screenreader.labeling.SandFlyLabelManager;
import io.github.aaron_gh.sandfly.screenreader.itemmonitor.ItemMonitor;
import io.github.aaron_gh.sandfly.screenreader.listreading.ListReader;
import io.github.aaron_gh.sandfly.screenreader.logging.EventLatencyLogger;
import io.github.aaron_gh.sandfly.screenreader.macros.MacroRecorder;
import io.github.aaron_gh.sandfly.screenreader.macros.MacroRunner;
import io.github.aaron_gh.sandfly.screenreader.menurules.NodeMenuRuleCreator;
import io.github.aaron_gh.sandfly.screenreader.menurules.NodeMenuRuleProcessor;
import io.github.aaron_gh.sandfly.screenreader.math.MathReading;
import io.github.aaron_gh.sandfly.screenreader.monitor.BatteryMonitor;
import io.github.aaron_gh.sandfly.screenreader.monitor.CallDurationAnnouncer;
import io.github.aaron_gh.sandfly.screenreader.monitor.CallStateMonitor;
import io.github.aaron_gh.sandfly.screenreader.monitor.DeviceConfigurationMonitor;
import io.github.aaron_gh.sandfly.screenreader.monitor.InputMethodMonitor;
import io.github.aaron_gh.sandfly.screenreader.monitor.KeyboardLockMonitor;
import io.github.aaron_gh.sandfly.screenreader.monitor.ProximitySensorMonitor;
import io.github.aaron_gh.sandfly.screenreader.monitor.RingerModeAndScreenMonitor;
import io.github.aaron_gh.sandfly.screenreader.monitor.ScreenAnnouncementSettings;
import io.github.aaron_gh.sandfly.screenreader.monitor.VolumeChangeFeedback;
import io.github.aaron_gh.sandfly.screenreader.monitor.VolumeMonitor;
import io.github.aaron_gh.sandfly.screenreader.notificationlist.NotificationListService;
import io.github.aaron_gh.sandfly.screenreader.notificationlist.SensitiveNotifications;
import io.github.aaron_gh.sandfly.screenreader.applauncher.HomeScreenApps;
import io.github.aaron_gh.sandfly.screenreader.applauncher.KeyboardAppSearch;
import io.github.aaron_gh.sandfly.screenreader.overview.AppSwitcherKeys;
import io.github.aaron_gh.sandfly.screenreader.overview.RecentAppSteps;
import io.github.aaron_gh.sandfly.screenreader.overview.RecentApps;
import io.github.aaron_gh.sandfly.screenreader.overview.SplitScreen;
import io.github.aaron_gh.sandfly.screenreader.overview.SystemOverviewRedirect;
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationReader;
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationSettings;
import io.github.aaron_gh.sandfly.screenreader.speechdictionary.BrailleDictionary;
import io.github.aaron_gh.sandfly.screenreader.speechdictionary.SpeechDictionary;
import io.github.aaron_gh.sandfly.screenreader.speechdictionary.SymbolDictionary;
import io.github.aaron_gh.sandfly.screenreader.gesture.AppGestures;
import io.github.aaron_gh.sandfly.screenreader.gesture.DefaultGestureProfiles;
import io.github.aaron_gh.sandfly.screenreader.granularediting.GranularEditing;
import io.github.aaron_gh.sandfly.screenreader.pause.PauseController;
import io.github.aaron_gh.sandfly.screenreader.preference.PreferencesActivityUtils;
import io.github.aaron_gh.sandfly.screenreader.quicksettings.SystemPanelClicker;
import io.github.aaron_gh.sandfly.screenreader.recognition.LiveRecognition;
import io.github.aaron_gh.sandfly.screenreader.scripting.DirectoryInbox;
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptHost;
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptHostFactory;
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptServices;
import io.github.aaron_gh.sandfly.screenreader.scripting.Scripts;
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController;
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.SelectorEventNotifier;
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.GestureKeys;
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.NvdaRemote;
import io.github.aaron_gh.sandfly.screenreader.sandflyai.ProHooks;
import io.github.aaron_gh.sandfly.screenreader.sandflyai.SandflyAi;
import io.github.aaron_gh.sandfly.screenreader.screenelements.ScreenElements;
import io.github.aaron_gh.sandfly.screenreader.distribution.Distribution;
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuClipboard;
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuGrants;
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSounds;
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSoundsMonitor;
import io.github.aaron_gh.sandfly.screenreader.soundthemes.SoundThemes;
import io.github.aaron_gh.sandfly.screenreader.soundthemes.ThemeFeedback;
import io.github.aaron_gh.sandfly.screenreader.speech.SpeechCacheController;
import io.github.aaron_gh.sandfly.screenreader.speech.VoiceProfileNames;
import io.github.aaron_gh.sandfly.screenreader.speechbubble.DisableSandFlyDialog;
import io.github.aaron_gh.sandfly.screenreader.migration.AppIdHandOver;
import io.github.aaron_gh.sandfly.screenreader.speechcontrol.KeyboardSpeech;
import io.github.aaron_gh.sandfly.screenreader.speechcontrol.SpeechControl;
import io.github.aaron_gh.sandfly.screenreader.status.StatusReader;
import io.github.aaron_gh.sandfly.screenreader.stucktouch.StuckTouchController;
import io.github.aaron_gh.sandfly.screenreader.stucktouch.TouchExplorerReset;
import io.github.aaron_gh.sandfly.screenreader.training.OnboardingInitiator;
import io.github.aaron_gh.sandfly.screenreader.training.TutorialInitiator;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.PageConfig.PageId;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.TutorialShortcuts;
import io.github.aaron_gh.sandfly.screenreader.trainer.GestureTrainerHooks;
import io.github.aaron_gh.sandfly.screenreader.tutorial.TutorialHooks;
import io.github.aaron_gh.sandfly.screenreader.report.LateInputNotes;
import io.github.aaron_gh.sandfly.screenreader.report.PreferenceChangeLog;
import io.github.aaron_gh.sandfly.screenreader.report.ProblemReportSender;
import io.github.aaron_gh.sandfly.screenreader.report.ReportInbox;
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes;
import io.github.aaron_gh.sandfly.screenreader.report.StallLog;
import io.github.aaron_gh.sandfly.screenreader.report.TextMoveNotes;
import io.github.aaron_gh.sandfly.screenreader.report.TypingNotes;
import io.github.aaron_gh.sandfly.screenreader.report.TurnOffLog;
import io.github.aaron_gh.sandfly.screenreader.report.EnterKeyLog;
import io.github.aaron_gh.sandfly.screenreader.report.VolumeKeyLog;
import io.github.aaron_gh.sandfly.screenreader.translation.AutomaticTranslation;
import io.github.aaron_gh.sandfly.screenreader.translation.WordLanguageGuesser;
import io.github.aaron_gh.sandfly.screenreader.updatetasks.SandFlyUpdateHelper;
import io.github.aaron_gh.sandfly.screenreader.utils.DiagnosticOverlayControllerImpl;
import io.github.aaron_gh.sandfly.screenreader.utils.ExperimentalUtils;
import io.github.aaron_gh.sandfly.screenreader.utils.FocusIndicatorUtils;
import io.github.aaron_gh.sandfly.screenreader.utils.NotificationUtils;
import io.github.aaron_gh.sandfly.screenreader.utils.SpeechRecognizerPerformer;
import io.github.aaron_gh.sandfly.screenreader.utils.SandFlyFeatureSupport;
import io.github.aaron_gh.sandfly.screenreader.utils.VerbosityPreferences;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventListener;
import io.github.aaron_gh.sandfly.utils.monitor.RecentUserInput;
import io.github.aaron_gh.sandfly.utils.ocr.LanguageTextRecognizer;
import io.github.aaron_gh.sandfly.utils.output.OutputMute;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils;
import io.github.aaron_gh.sandfly.utils.AudioModes;
import io.github.aaron_gh.sandfly.utils.BuildVersionUtils;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.FocusFinder;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.KeepScreenOn;
import io.github.aaron_gh.sandfly.utils.KeyboardUtils;
import io.github.aaron_gh.sandfly.utils.Logger;
import io.github.aaron_gh.sandfly.utils.LynxCards;
import io.github.aaron_gh.sandfly.utils.PackageManagerUtils;
import io.github.aaron_gh.sandfly.utils.Performance;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.Performance.StageId;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.ServiceKeyEventListener;
import io.github.aaron_gh.sandfly.utils.ServiceStateListener;
import io.github.aaron_gh.sandfly.utils.SettingsUtils;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.TelegramReplyQuote;
import io.github.aaron_gh.sandfly.utils.input.IndicMarkStops;
import io.github.aaron_gh.sandfly.utils.SpannableUtils;
import io.github.aaron_gh.sandfly.utils.SpellChecker;
import io.github.aaron_gh.sandfly.utils.Statistics;
import io.github.aaron_gh.sandfly.utils.TreeDebug;
import io.github.aaron_gh.sandfly.utils.WindowUtils;
import io.github.aaron_gh.sandfly.utils.gestures.GestureAnalyticsEvent;
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold.TapToTouchExploreAnalyticsEvent;
import io.github.aaron_gh.sandfly.utils.gestures.MultiTap.MultiTapAnalyticsEvent;
import io.github.aaron_gh.sandfly.utils.input.AccessibilityTextInput;
import io.github.aaron_gh.sandfly.utils.input.SoftKeyboardHiding;
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity;
import io.github.aaron_gh.sandfly.utils.input.HeadsUpNotificationEventInterpreter;
import io.github.aaron_gh.sandfly.utils.input.HiddenFieldEcho;
import io.github.aaron_gh.sandfly.utils.input.NonmodalAlertEventInterpreter;
import io.github.aaron_gh.sandfly.utils.input.ScrollEventInterpreter;
import io.github.aaron_gh.sandfly.utils.input.SelectionEventInterpreter;
import io.github.aaron_gh.sandfly.utils.input.SpokenTyping;
import io.github.aaron_gh.sandfly.utils.input.TextCursorTracker;
import io.github.aaron_gh.sandfly.utils.input.TextEventFilter;
import io.github.aaron_gh.sandfly.utils.input.TextEventInterpretation;
import io.github.aaron_gh.sandfly.utils.input.TextEventFilter.TypingInput;
import io.github.aaron_gh.sandfly.utils.input.TextEventHistory;
import io.github.aaron_gh.sandfly.utils.input.TextEventInterpreter;
import io.github.aaron_gh.sandfly.utils.input.WindowEventInterpreter;
import io.github.aaron_gh.sandfly.utils.material.A11yAlertDialogWrapper;
import io.github.aaron_gh.sandfly.utils.monitor.AudioPlaybackMonitor;
import io.github.aaron_gh.sandfly.utils.monitor.CollectionState;
import io.github.aaron_gh.sandfly.utils.monitor.DisplayMonitor;
import io.github.aaron_gh.sandfly.utils.monitor.HeadphoneStateMonitor;
import io.github.aaron_gh.sandfly.utils.monitor.InputDeviceMonitor;
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker;
import io.github.aaron_gh.sandfly.utils.monitor.ScreenMonitor;
import io.github.aaron_gh.sandfly.utils.monitor.SpeechStateMonitor;
import io.github.aaron_gh.sandfly.utils.monitor.TouchMonitor;
import io.github.aaron_gh.sandfly.utils.output.ActorStateProvider;
import io.github.aaron_gh.sandfly.utils.output.BeforeUnlockSpeech;
import io.github.aaron_gh.sandfly.utils.output.BluetoothKeepAwake;
import io.github.aaron_gh.sandfly.utils.output.EditTextActionHistory;
import io.github.aaron_gh.sandfly.utils.output.EmojiSpeech;
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem;
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech;
import io.github.aaron_gh.sandfly.utils.output.FeedbackController;
import io.github.aaron_gh.sandfly.utils.output.MediaVolumeDucking;
import io.github.aaron_gh.sandfly.utils.output.FeedbackProcessingUtils;
import io.github.aaron_gh.sandfly.utils.output.LowLatencyAudio;
import io.github.aaron_gh.sandfly.utils.output.NumberSpeech;
import io.github.aaron_gh.sandfly.utils.output.ScrollActionRecord;
import io.github.aaron_gh.sandfly.utils.output.SelectionStateReader;
import io.github.aaron_gh.sandfly.utils.output.SpeechController;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.UtteranceCompleteRunnable;
import io.github.aaron_gh.sandfly.utils.output.SpeechCleanupUtils;
import io.github.aaron_gh.sandfly.utils.output.SpeechControllerImpl;
import io.github.aaron_gh.sandfly.utils.output.SpeechControllerImpl.CapitalLetterHandlingMethod;
import io.github.aaron_gh.sandfly.utils.output.SpeechHistory;
import io.github.aaron_gh.sandfly.utils.output.TextFormattingUtils;
import io.github.aaron_gh.sandfly.utils.output.ThemeVibrations;
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles;
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles.VoiceProfile;
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import io.github.aaron_gh.sandfly.libraries.utils.servicecompat.AccessibilityServiceCompat;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.lang.Thread.UncaughtExceptionHandler;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import kotlin.Unit;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

/** An {@link AccessibilityService} that provides spoken, haptic, and audible feedback. */
public class SandFlyService extends AccessibilityServiceCompat
    implements Thread.UncaughtExceptionHandler, SpeechController.Delegate {
  /** Shortcut Menu, which turns accessibility services on and off from the shortcut. */
  private static final String SHORTCUT_MENU_PACKAGE = "io.github.aaron_gh.shortcutmenu";


  private static class IpcClientCallbackImpl
      implements IpcService.IpcClientCallback, TrainingState {

    public boolean hasTrainingPageSwitched;
    public boolean hasRequestDisableSandFlyFromMistrigger;

    private final SandFlyService sandFlyService;
    private ServerOnDestroyListener serverOnDestroyListener;

    private PageId currentPageId = PAGE_ID_UNKNOWN;
    private long clientDisconnectedTimeStamp = -1;

    /**
     * If Training has TalkBack-exit banner. Tutorial and Onboarding that are initiated from
     * TalkBack settings don't have TalkBack-exit banner.
     */
    private boolean hasExitBanner = false;

    private boolean hasTrainingFinished = false;

    /** Training is recent active within the specified IPC disconnected timeout. */
    private static final int TRAINING_ACTIVE_DISCONNECTED_TIMEOUT_MS = 1000;

    IpcClientCallbackImpl(SandFlyService sandFlyService) {
      this.sandFlyService = sandFlyService;
    }

    public void notifyServerOnDestroyIfNecessary() {
      if (serverOnDestroyListener != null) {
        serverOnDestroyListener.onServerDestroy();
      }
    }

    public void clearServerOnDestroyListener() {
      serverOnDestroyListener = null;
    }

    @Override
    public PageId getCurrentPageId() {
      return currentPageId;
    }

    private void setCurrentPageId(PageId pageId) {
      currentPageId = pageId;
    }

    @Override
    public void onClientConnected(ServerOnDestroyListener serverOnDestroyListener) {
      this.serverOnDestroyListener = serverOnDestroyListener;
      clientDisconnectedTimeStamp = 0;
      @Nullable GestureController gestureController = sandFlyService.gestureController;
      if (gestureController != null) {
        gestureController.onTrainingOpen(/* open= */ true);
      }
    }

    @Override
    public void onClientDisconnected() {
      clearServerOnDestroyListener();
      clientDisconnectedTimeStamp = System.currentTimeMillis();
      @Nullable GestureController gestureController = sandFlyService.gestureController;
      if (gestureController != null) {
        gestureController.onTrainingOpen(/* open= */ false);
      }
      setCaptureTrainingCombos(false);

      // Show TalkBack-exit watermark if training UI has TalkBack-exit banner. It means Training
      // activity initiated from TalkBack settings will not have TalkBack-exit banner in training
      // and TalkBack-exit watermark.
      if (hasExitBanner && !hasTrainingFinished) {
        sandFlyService.updateSandFlyExitWatermark();
      }
    }

    @Override
    public boolean isTrainingRecentActive() {
      return serverOnDestroyListener != null
          || (clientDisconnectedTimeStamp > 0
              && (System.currentTimeMillis() - clientDisconnectedTimeStamp)
                  < TRAINING_ACTIVE_DISCONNECTED_TIMEOUT_MS);
    }

    @Override
    public Bundle onRequestGesture(Context context) {
      GestureShortcutMapping mapping = new GestureShortcutMapping(context);
      HashMap<String, String> actionKeyToGestureText = mapping.getAllGestureTexts();

      Bundle data = new Bundle();
      actionKeyToGestureText.forEach(data::putString);
      TutorialShortcuts.put(data, mapping, sandFlyService.keyComboManager);
      data.putBoolean(EXTRA_IS_ANY_GESTURE_CHANGED, GestureController.isAnyGestureChanged(context));
      // The mapping listens to preference changes until unbound.
      mapping.onUnbind();
      return data;
    }

    @Override
    public void onPageSwitched(PageId pageId) {
      @Nullable GestureController gestureController = sandFlyService.gestureController;
      if (gestureController != null) {
        @Nullable PageConfig pageConfig =
            PageConfig.getPage(
                pageId, /* context= */ sandFlyService, /* vendorPageIndex= */ UNKNOWN_PAGE_INDEX);
        if (pageConfig == null) {
          gestureController.setCaptureGestureIdToAnnouncements(
              /* captureGestureIdToAnnouncements= */ ImmutableMap.of(),
              /* captureFingerprintGestureIdToAnnouncements= */ ImmutableMap.of());
        } else {
          gestureController.setCaptureGestureIdToAnnouncements(
              pageConfig.getCaptureGestureIdToAnnouncements(),
              pageConfig.getCaptureFingerprintGestureIdToAnnouncements());
        }
      }

      // Store the current non-finished page ID.
      if (pageId != PAGE_ID_FINISHED) {
        // If training page has been switched by user, it means the user may be TalkBack user.
        if (currentPageId != PAGE_ID_UNKNOWN && pageId != currentPageId) {
          hasTrainingPageSwitched = true;
        }
        setCurrentPageId(pageId);
      }

      if (pageId == PAGE_ID_WELCOME_TO_SANDFLY || pageId == PAGE_ID_UPDATE_WELCOME) {
        sandFlyService.registerSandFlyExitEventListener();
      } else {
        sandFlyService.unregisterSandFlyExitEventListener();
      }

      setCaptureTrainingCombos(pageId == PageId.PAGE_ID_PRACTICE_KEYBOARD_GESTURES);
    }

    @Override
    public void onTrainingFinish() {
      hasTrainingFinished = true;
      sandFlyService.setTrainingFinished(hasTrainingFinished);
      @Nullable GestureController gestureController = sandFlyService.gestureController;
      if (gestureController != null) {
        gestureController.onTrainingOpen(/* open= */ false);
      }
      setCaptureTrainingCombos(false);

      // Request permissions after TalkBack tutorial is finished.
      NotificationUtils.requestPostNotificationPermissionIfNeeded(sandFlyService);
      // Phone permission.
      @Nullable CallStateMonitor callStateMonitor = sandFlyService.callStateMonitor;
      @Nullable SharedPreferences prefs = sandFlyService.prefs;
      if (callStateMonitor != null && prefs != null) {
        callStateMonitor.requestPhonePermissionIfNeeded(prefs);
      }
    }

    @Override
    public void onRequestDisableSandFly() {
      sandFlyService.requestDisableSandFly(TYPE_SANDFLY_EXIT_BANNER.getIndex());
    }

    @Override
    public Bundle onRequestDynamicFeatureState(Context context) {
      Bundle data = new Bundle();
      data.putBoolean(
          EXTRA_IS_ICON_DETECTION_UNAVAILABLE,
          sandFlyService.getImageCaptioner().needDownloadDialog(ICON_LABEL, ONBOARDING));
      data.putBoolean(
          EXTRA_IS_IMAGE_DESCRIPTION_UNAVAILABLE,
          sandFlyService.getImageCaptioner().needDownloadDialog(IMAGE_DESCRIPTION, ONBOARDING));
      return data;
    }

    @Override
    public void onRequestDownloadLibrary(CaptionType type) {
      sandFlyService.imageCaptioner.showDownloadDialogOrAnnounceState(type, ONBOARDING);
    }

    @Override
    public void notifyHasExitBanner(boolean hasExitBanner) {
      this.hasExitBanner = hasExitBanner;
    }

    private void setCaptureTrainingCombos(boolean captureTrainingCombos) {
      @Nullable KeyComboManager keyComboManager = sandFlyService.keyComboManager;
      if (keyComboManager != null) {
        keyComboManager.setCaptureTrainingCombos(captureTrainingCombos);
      }
    }
  }

  /** Accesses the current speech language. */
  public class SpeechLanguage {
    /** Gets the current speech language. */
    public @Nullable Locale getCurrentLanguage() {
      return SandFlyService.this.getUserPreferredLocale();
    }

    /**
     * Sets the current speech language.
     *
     * @param speechLanguage null is using the system language.
     */
    public void setCurrentLanguage(@Nullable Locale speechLanguage) {
      SandFlyService.this.setUserPreferredLocale(speechLanguage);
    }
  }

  /** Interface for asking service flags to an {@link AccessibilityService}. */
  public interface ServiceFlagRequester {
    /**
     * Attempts to change the service info flag.
     *
     * @param flag to specify the service flag to change.
     * @param requestedState {@code true} to request the service flag, or {@code false} to disable
     *     the flag from the service.
     */
    void requestFlag(int flag, boolean requestedState);
  }

  /**
   * Check whether gesture detection is enabled in service side.
   *
   * @return true for Android T and 'handle gesture detection' is on.
   */
  public interface GestureDetectionState {
    boolean gestureDetector();
  }

  /** Whether the user has seen the TalkBack tutorial. */
  public static final String PREF_FIRST_TIME_USER = "first_time_user";

  /** Whether TalkBack training has been exited by user's request. */
  public static final String PREF_HAS_TRAINING_FINISHED = "has_training_exit";

  /**
   * Whether SandFly's tutorial has opened. A tutorial left with Home or another app isn't opened
   * again at the next start; it stays in the settings, on the same lesson.
   */
  public static final String PREF_TUTORIAL_OPENED = "sandfly_tutorial_opened";

  /** Whether TalkBack onboarding has been exited by user's request. */
  public static final String PREF_HAS_ONBOARDING_FINISHED = "has_onboarding_exit";

  /** Intent to open text-to-speech settings. */
  public static final String INTENT_TTS_SETTINGS = "com.android.settings.TTS_SETTINGS";

  /** Intent to open text-to-speech settings. */
  public static final String INTENT_TTS_TV_SETTINGS = "android.settings.TTS_SETTINGS";

  /** Intent to notify talkback was enabled. */
  public static final String INTENT_SANDFLY_ENABLED =
      "com.google.android.accessibility.talkback.ENABLED";

  /** Default interactive UI timeout in milliseconds. */
  public static final int DEFAULT_INTERACTIVE_UI_TIMEOUT_MILLIS = 10000;

  /** Timeout to turn off TalkBack without waiting for callback from TTS. */
  private static final long TURN_OFF_TIMEOUT_MS = 5000;

  private static final long TURN_OFF_WAIT_PERIOD_MS = 1000;

  /** An active instance of TalkBack. */
  private static volatile @Nullable SandFlyService instance = null;

  /* Call setAnimationScale with this value will disable animation. */
  private static final float ANIMATION_OFF = 0;

  private static final String TAG = "SandFlyService";

  private static final boolean IS_DEBUG_BUILD =
      "eng".equals(Build.TYPE) || "userdebug".equals(Build.TYPE);

  /**
   * List of key event processors. Processors in the list are sent the event in the order they were
   * added until a processor consumes the event.
   */
  private final List<ServiceKeyEventListener> keyEventListeners = new ArrayList<>();

  /** The current state of the service. */
  private volatile int serviceState;

  /** Components to receive callbacks on changes in the service's state. */
  private List<ServiceStateListener> serviceStateListeners = new ArrayList<>();

  /** Controller for speech feedback. */
  private SpeechControllerImpl speechController;

  /** Controller for diagnostic overlay (developer mode). */
  private DiagnosticOverlayControllerImpl diagnosticOverlayController;

  /** Staged pipeline for separating interpreters, feedback-mappers, and actors. */
  private Pipeline pipeline;
  private @Nullable TouchExplorationInterpreter touchExplorationInterpreter;

  /** Controller for audio and haptic feedback. */
  private FeedbackController feedbackController;
  private ScrollTicks scrollTicks;

  /** Watches the proximity sensor, and silences feedback when triggered. */
  private ProximitySensorMonitor proximitySensorMonitor;

  private PassThroughModeActor passThroughModeActor;
  private SpeechRateAndPitchActor speechRateAndPitchActor;
  private CollectionState collectionState;
  private EarlyFocusSpeech earlyFocusSpeech;
  private GlobalVariables globalVariables;
  private EventFilter eventFilter;
  private TextEventInterpreter textEventInterpreter;
  private Compositor compositor;
  private DirectionNavigationActor.StateReader directionNavigationActorStateReader;
  private @Nullable DirectionNavigationActor directionNavigationActor;
  private FullScreenReadActor fullScreenReadActor;
  private @Nullable ContinuousCopy continuousCopy;
  private GeminiActor geminiActor;
  private EditTextActionHistory editTextActionHistory;

  /** Interface for monitoring current and previous cursor position in editable node */
  private TextCursorTracker textCursorTracker;

  /** Monitors the call state for the phone device. */
  private CallStateMonitor callStateMonitor;

  /** Announce caller repeats and the Say caller command. */
  private @Nullable CallerAnnouncer callerAnnouncer;

  /** Monitors voice actions from other applications */
  private VoiceActionMonitor voiceActionMonitor;

  /** Monitors speech actions from other applications */
  private SpeechStateMonitor speechStateMonitor;

  /** Controller for manage keyboard commands */
  private KeyComboManager keyComboManager;

  /** Manager for showing radial menus. */
  private ListMenuManager menuManager;

  /** Manager for detecting missing labels and handling custom labels. */
  private SandFlyLabelManager labelManager;

  /** Manager for the screen search feature. */
  private UniversalSearchManager universalSearchManager;

  /** Orientation monitor for watching orientation changes. */
  private DeviceConfigurationMonitor deviceConfigurationMonitor;

  /** {@link BroadcastReceiver} for tracking the ringer and screen states. */
  private RingerModeAndScreenMonitor ringerModeAndScreenMonitor;

  /** {@link BroadcastReceiver} for tracking volume changes. */
  private VolumeMonitor volumeMonitor;

  /** Volume keys > Volume change feedback. */
  private VolumeChangeFeedback volumeChangeFeedback;

  /** {@link android.content.BroadcastReceiver} for tracking battery status changes. */
  private BatteryMonitor batteryMonitor;
  private StatusReader statusReader;

  /** {@link BroadcastReceiver} for tracking headphone connected status changes. */
  private HeadphoneStateMonitor headphoneStateMonitor;

  /** Tracks changes to audio output and provides information on what types of audio are playing. */
  private AudioPlaybackMonitor audioPlaybackMonitor;

  /** Manages screen dimming */
  private DimScreenActor dimScreenController;

  /** The television controller; non-null if the device is a television (Android TV). */
  private TelevisionNavigationController televisionNavigationController;

  private TelevisionDPadManager televisionDPadManager;

  /** The analytics instance, used for sending data to Google Analytics. */
  private SandFlyAnalyticsImpl analytics;

  /** The instance handle tts events for logging needed. */
  private TtsLogger ttsLogger;

  /** Callback to be invoked when fingerprint gestures are being used for accessibility. */
  private FingerprintGestureCallback fingerprintGestureCallback;

  /** Controller for the selector */
  private SelectorController selectorController;

  /** Controller for handling gestures */
  protected GestureController gestureController;

  /** Speech recognition wrapper for voice commands */
  private VoiceCommandActor voiceCommandActor;

  /** Processor for voice commands */
  private VoiceCommandProcessor voiceCommandProcessor;

  /** Shared preferences used within TalkBack. */
  private SharedPreferences prefs;

  /** The system's uncaught exception handler */
  private UncaughtExceptionHandler systemUeh;

  /** The system feature if the device supports touch screen */
  private boolean supportsTouchScreen = true;

  /**
   * Whether the Turn explore by touch on or off command turned touch exploration off. It stays off
   * until the command runs again or SandFly starts again; the setting doesn't change.
   */
  private boolean touchExplorationOffByCommand = false;

  /** Feature flag from P/H experimentation framework, for using service gesture detection. */
  private boolean gestureDetectionFeatureFlag = true;

  /** Whether the current root node is dirty or not. */
  private boolean isRootNodeDirty = true;

  /** Keep Track of current root node. */
  private AccessibilityNodeInfo rootNode;

  private AccessibilityEventProcessor accessibilityEventProcessor;

  /** Interprets subtree-change event, and sends interpretations to the pipeline. */
  private SubtreeChangeEventInterpreter subtreeChangeEventInterpreter;

  /** Keeps track of whether we need to run the locked-boot-completed callback when connected. */
  private boolean lockedBootCompletedPending;

  // Whether onUnlockedBootCompleted() has run, since both checkUnlockedBoot() and BOOT_COMPLETED
  // call it.
  private boolean unlockedBootCompleted;

  private final Handler unlockedBootHandler = new Handler(Looper.getMainLooper());
  private final Runnable checkUnlockedBoot = this::checkUnlockedBoot;

  private final InputModeTracker inputModeTracker = new InputModeTracker();
  private WindowEventInterpreter windowEventInterpreter;
  private ScreenFeedbackManager processorScreen;
  private KeyboardWindowSounds keyboardWindowSounds;
  private KeyboardHover.WindowHandler keyboardHoverWindows;

  // Values of the "Interrupt speech when typing" setting.
  private static final int INTERRUPT_TYPING_ALWAYS = 0;
  private static final int INTERRUPT_TYPING_EDIT_FIELDS = 1;
  private static final int INTERRUPT_TYPING_KEYBOARD_ECHO = 2;

  /** "Interrupt speech when typing" setting. */
  private int typingInterruptsSpeech = INTERRUPT_TYPING_ALWAYS;

  /** "Interrupt speech on Enter" setting. */
  private boolean enterInterruptsSpeech = true;

  /** "Physical keyboard echo" setting. */
  @TextEventFilter.KeyboardEchoType
  private int physicalKeyboardEcho = TextEventFilter.PREF_ECHO_CHARACTERS_AND_WORDS;

  private final BackspaceAtStart backspaceAtStart = new BackspaceAtStart();

  private @Nullable ProcessorMagnification processorMagnification;
  /** The app of the last window that came up, for the turn-off log. */
  private @Nullable CharSequence lastWindowPackage;

  private final DisableSandFlyCompleteAction disableSandFlyCompleteAction =
      new DisableSandFlyCompleteAction();

  // Focus logic
  private AccessibilityFocusMonitor accessibilityFocusMonitor;
  private AccessibilityFocusInterpreter accessibilityFocusInterpreter;
  private FocusActor focuser;
  private FocusFinder focusFinder;
  private InputFocusInterpreter inputFocusInterpreter;
  private ScrollPositionInterpreter scrollPositionInterpreter;
  private ScreenStateMonitor screenStateMonitor;
  private DirectTouchController directTouchController;
  private @Nullable KeyboardInputController keyboardInputController;
  private AndroidGestureNavigation.@Nullable RegionUpdater androidGestureNavigation;
  private StuckTouchController stuckTouchController;
  private @Nullable TouchExplorerReset touchExplorerReset;
  private PauseController pauseController;
  private AudioDeviceRouter audioDeviceRouter;
  // Audio outputs that connect and disconnect, for the macros and scripts that run then.
  private @Nullable AudioDeviceChanges audioDeviceChanges;
  private @Nullable AccessibilityAudioWatcher accessibilityAudioWatcher;
  private @Nullable AccessibilityAudioVolumeKeys accessibilityAudioVolumeKeys;

  // Volume key presses that change the speech volume while SandFly speaks, on other phones.
  private @Nullable SpeechVolumeKeys speechVolumeKeys;
  private @Nullable ScriptHost scriptHost;
  private InputMethodMonitor inputMethodMonitor;
  private DisplayMonitor displayMonitor;
  private ProcessorEventQueue processorEventQueue;
  private ProcessorPhoneticLetters processorPhoneticLetters;
  private @Nullable ListReader listReader;
  private @Nullable ItemMonitor itemMonitor;

  /** Characters the braille keyboard said as it typed them, so the app's report isn't echoed. */
  private final SpokenTyping brailleKeyboardSpokenTyping = new SpokenTyping();

  private BrailleDisplay brailleDisplay;
  private BrailleImeForSandFlyProvider brailleImeForSandFlyProvider;
  private @Nullable SandFlyForBrailleImeImpl sandFlyForBrailleIme;

  private GestureShortcutMapping gestureShortcutMapping;
  private NodeMenuRuleProcessor nodeMenuRuleProcessor;
  private PrimesController primesController;
  private SpeechLanguage speechLanguage;
  private ImageCaptioner imageCaptioner;
  private SandFlyExitController sandFlyExitController;

  private @Nullable SpeechCacheController speechCacheController;
  private @Nullable Boolean useServiceGestureDetection;
  private @Nullable OtherTouchServices otherTouchServices;
  /**
   * When gesture detection was last set up again because Android detected a gesture itself, or
   * {@link Long#MIN_VALUE}. Setting it up takes time on the main thread, so it isn't repeated on
   * every touch if Android goes on detecting gestures.
   */
  private long gestureDetectionRefreshedMs = Long.MIN_VALUE;
  private LanguageActor languageActor;
  // In general, volume key should work as pass through mode, unless the touch interaction is
  // ongoing or in continuous reading mode. isTouchInteracting denotes the occurrence of key
  // event is in the time window between TYPE_TOUCH_INTERACTION_START and
  // TYPE_TOUCH_INTERACTION_END will be considered as passthrough window.
  private boolean isTouchInteracting = false;

  /** The shortest time between two set-ups of gesture detection on Android's own detection. */
  private static final long GESTURE_DETECTION_REFRESH_INTERVAL_MS = 5000;

  /**
   * The service flags that make Android set up touch exploration again when they change, ending
   * the touch in progress without a {@link AccessibilityEvent#TYPE_TOUCH_INTERACTION_END}.
   */
  private static final int TOUCH_EXPLORATION_SETUP_FLAGS =
      AccessibilityServiceInfo.FLAG_REQUEST_TOUCH_EXPLORATION_MODE
          | FLAG_SERVICE_HANDLES_DOUBLE_TAP
          | AccessibilityServiceInfo.FLAG_REQUEST_MULTI_FINGER_GESTURES
          | AccessibilityServiceInfo.FLAG_REQUEST_2_FINGER_PASSTHROUGH
          | AccessibilityServiceInfo.FLAG_SEND_MOTION_EVENTS;

  @Nullable private ProcessorVolumeStream processorVolumeStream;

  // In order to handle key action down/up in pair for the same functions.
  // Records whether the last keystroke of VolumeUp key occurred in the passthrough window.
  private boolean volumeUpKeyPressedInPassThroughWindow = false;
  // Records whether the last keystroke of VolumeDown key occurred in the passthrough window.
  private boolean volumeDownKeyPressedInPassThroughWindow = false;
  // What the last press of VolumeUp or VolumeDown did instead of changing the volume.
  private static final int VOLUME_KEY_CHANGES_VOLUME = 0;
  private static final int VOLUME_KEY_ADJUSTS_SLIDER = 1;
  private static final int VOLUME_KEY_MOVES_CURSOR = 2;
  private static final int VOLUME_KEY_MOVES_BY_READING_CONTROL = 3;
  private static final int VOLUME_KEY_MOVES_BY_NAVIGATION_SETTING = 4;
  private int volumeUpKeyUse = VOLUME_KEY_CHANGES_VOLUME;
  private int volumeDownKeyUse = VOLUME_KEY_CHANGES_VOLUME;
  // What the presses of VolumeUp or VolumeDown being counted by volumeKeyCommands do when they run
  // no command, instead of changing the volume: a key with a press command moves the cursor or
  // adjusts the slider only once its presses are known to run none.
  private int volumeUpDeferredUse = VOLUME_KEY_CHANGES_VOLUME;
  private int volumeDownDeferredUse = VOLUME_KEY_CHANGES_VOLUME;

  /** "Volume keys adjust sliders" setting. */
  private boolean volumeKeysAdjustSliders = false;

  /** "Volume keys move the cursor" setting. */
  private boolean volumeKeysMoveCursor = false;

  /** "Volume keys move through text" setting. */
  private boolean volumeKeysTextNavigation = false;

  /** Volume keys > double, triple and long presses of each volume key. */
  @Nullable private VolumeKeyCommands volumeKeyCommands;

  /** Volume keys > Ignore volume keys in apps. */
  private final VolumeKeyIgnoredApps volumeKeyIgnoredApps = new VolumeKeyIgnoredApps();

  /** Adjusts sliders and number pickers; skips slider steps that don't change the value. */
  @Nullable private NumberAdjustor numberAdjustor;

  /** Alt+Tab through SandFly's overview. */
  @Nullable private AppSwitcherKeys appSwitcherKeys;
  @Nullable private KeyboardAppSearch keyboardAppSearch;
  @Nullable private SplitScreen splitScreen;
  @Nullable private AccelerometerGestures accelerometerGestures;
  // Keep recognition models loaded, Until SandFly stops.
  @Nullable private RecognitionModelKeeper recognitionModelKeeper;
  // The strip at the bottom of the screen where lifting activates nothing with Lift to activate.
  @Nullable private LiftCancelStrip liftCancelStrip;

  private final @NonNull SparseArray<TouchInteractionMonitor> displayIdToTouchInteractionMonitors =
      new SparseArray<>();
  // Sets up gesture detection on a display that appears or changes after it was set up on the
  // others, such as the cover screen of a flip phone that was open when SandFly started.
  private DisplayManager.@Nullable DisplayListener gestureDetectionDisplayListener;

  private IpcClientCallbackImpl ipcClientCallback;
  private BootReceiver bootReceiver;


  private EventLatencyLogger eventLatencyLogger;

  private UserInterface userInterface;
  private DisableSandFlyDialog disableSandFlyDialog;

  private Configuration lastConfiguration;

  private InputDeviceMonitor inputDeviceMonitor;

  @Override
  public void onCreate() {
    bootReceiver = new BootReceiver();
    ContextCompat.registerReceiver(this, bootReceiver, BootReceiver.getFilter(), RECEIVER_EXPORTED);
    super.onCreate();

    this.setTheme(R.style.SandFlyBaseTheme);

    instance = this;
    setServiceState(ServiceStateListener.SERVICE_STATE_INACTIVE);
    FailoverTextToSpeech.setSettingsProfileWriting(SettingsProfiles::isWriting);

    systemUeh = Thread.getDefaultUncaughtExceptionHandler();
    Thread.setDefaultUncaughtExceptionHandler(this);
    Performance.setEventMasksForLoggingAccessibilityAttributes(EVENTS_TO_LOG_ATTRIBUTES);

    disableSandFlyDialog = new DisableSandFlyDialog(this);
    inflateDumpComponents(new ArrayList<>());
  }

  /**
   * Calculates the volume for {@link SpeechControllerImpl#setSpeechVolume(float)} when announcing
   * "TalkBack off".
   *
   * <p>TalkBack switches to use {@link AudioManager#STREAM_ACCESSIBILITY} from Android O. However,
   * when announcing "TalkBack off" before turning TalkBack off, the audio goes through {@link
   * AudioManager#STREAM_MUSIC}. It's because accessibility stream has already been shut down before
   * {@link #onUnbind(Intent)} is called.
   *
   * <p>To work around this issue, it's not recommended to directly override media stream volume.
   * Instead, we can adjust the relative TTS volume to match the original accessibility stream
   * volume.
   *
   * @return TTS volume in [0.0f, 1.0f].
   */
  private float calculateFinalAnnouncementVolume() {
    float speechVolume = userSpeechVolume();
    if (!FeatureSupport.hasAccessibilityAudioStream(this)
        || !FailoverTextToSpeech.shouldUseAccessibilityStream(this)) {
      // Speech already uses the media volume.
      return speechVolume;
    }
    return FinalAnnouncementVolume.calculate(
        (AudioManager) getSystemService(Context.AUDIO_SERVICE),
        speechVolume,
        (volumeMonitor == null) ? -1 : volumeMonitor.getCachedAccessibilityStreamVolume(),
        (volumeMonitor == null) ? -1 : volumeMonitor.getCachedAccessibilityMaxVolume());
  }

  /**
   * The user's speech volume, from 0 to 1, from the voice profile in use if any, or the one set for
   * before the first unlock until the user unlocks the device.
   */
  private float userSpeechVolume() {
    @Nullable VoiceProfile voiceProfile = VoiceProfiles.readActive(prefs);
    int usual =
        (voiceProfile != null)
            ? voiceProfile.volume()
            : SharedPreferencesUtils.getIntFromStringPref(
                prefs,
                getResources(),
                R.string.pref_speech_volume_key,
                R.string.pref_speech_volume_default);
    int speechVolume =
        Math.max(
            BeforeUnlockSpeech.volume(prefs, BeforeUnlockSpeech.isBeforeFirstUnlock(this), usual),
            getResources().getInteger(R.integer.pref_speech_volume_min));
    return speechVolume / 100.0f;
  }

  /**
   * Sets the speech rate and pitch of the voice profile in use if any, or the ones set for before
   * the first unlock until the user unlocks the device.
   */
  private void applySpeechRateAndPitch() {
    Resources res = getResources();
    @Nullable VoiceProfile voiceProfile = VoiceProfiles.readActive(prefs);
    boolean beforeFirstUnlock = BeforeUnlockSpeech.isBeforeFirstUnlock(this);
    float pitch =
        (voiceProfile != null)
            ? voiceProfile.pitch()
            : SharedPreferencesUtils.getFloatFromStringPref(
                prefs, res, R.string.pref_speech_pitch_key, R.string.pref_speech_pitch_default);
    pipeline.setSpeechPitch(BeforeUnlockSpeech.pitch(prefs, beforeFirstUnlock, pitch));
    float rate =
        (voiceProfile != null)
            ? voiceProfile.rate()
            : SharedPreferencesUtils.getFloatFromStringPref(
                prefs, res, R.string.pref_speech_rate_key, R.string.pref_speech_rate_default);
    pipeline.setSpeechRate(BeforeUnlockSpeech.rate(prefs, beforeFirstUnlock, rate));
  }

  @Override
  public boolean onUnbind(Intent intent) {
    LogUtils.d(TAG, "onUnbind start");
    StallLog.stop();
    stopNodeQueries();
    // First, while Android may still be connected to SandFly.
    boolean touchHandlingReleased = releaseTouchHandling();
    TurnOffLog.record(this, lastWindowPackage, touchHandlingReleased);
    final long turningOffTime = SystemClock.uptimeMillis();
    cancelContinuousCopy();
    interruptAllFeedback(/* stopTtsSpeechCompletely= */ false);
    // On a player of its own, since the sounds are shut down with the last speech queued below.
    if (!PauseController.isPaused()) {
      EventSounds.playDetached(this, R.id.sandfly_off);
    }
    storeSandFlyUserUsage();
    if (pipeline != null) {
      pipeline.onUnbind(calculateFinalAnnouncementVolume(), disableSandFlyCompleteAction);
    } else {
      // Nothing can say the last speech before the pipeline exists.
      disableSandFlyCompleteAction.run(SpeechController.STATUS_NOT_SPOKEN);
    }
    if (gestureShortcutMapping != null) {
      gestureShortcutMapping.onUnbind();
    }
    if (ringerModeAndScreenMonitor != null) {
      ringerModeAndScreenMonitor.stopMonitoring(this);
      ringerModeAndScreenMonitor.clearListeners();
    }
    synchronized (disableSandFlyCompleteAction) {
      // Checked before waiting: the last speech can end before this, as it does at once while
      // SandFly is paused, and waiting would then miss its notification.
      while (!disableSandFlyCompleteAction.isDone
          && SystemClock.uptimeMillis() - turningOffTime <= TURN_OFF_TIMEOUT_MS) {
        try {
          disableSandFlyCompleteAction.wait(TURN_OFF_WAIT_PERIOD_MS);
        } catch (InterruptedException e) {
          // Do nothing
        }
      }
    }
    // Resume animation if necessary.
    if (prefs != null) { // Protect from early unbind case which the preference is not yet created.
      enableAnimation(/* enable= */ true);
    }
    LogUtils.d(TAG, "onUnbind finish");
    return false;
  }

  @Override
  public void onDestroy() {
    unlockedBootHandler.removeCallbacks(checkUnlockedBoot);
    AppGestures.setFrontAppRefresh(null);
    AppGestures.setSystemUiActive(null);
    ItemGestures.setCheck(null);
    QuickTasks.setTwoFingerSwipesListener(null);
    if (userInterface != null) {
      userInterface.unregisterAllListeners();
    }

    if (eventLatencyLogger != null) {
      eventLatencyLogger.destroy();
    }

    stopOtherTouchServices();
    if (shouldUseSandFlyGestureDetection()) {
      unregisterGestureDetection();
    }

    if (bootReceiver != null) {
      unregisterReceiver(bootReceiver);
      bootReceiver = null;
    }

    if (pauseController != null) {
      pauseController.shutdown();
    }

    if (gestureController != null) {
      gestureController.shutdown();
    }
    HomeScreenPages.stopWatchingPackages(this);
    if (keyboardAppSearch != null) {
      keyboardAppSearch.shutdown();
    }
    AutomaticTranslation.stop();
    WordLanguageGuesser.stop();
    EventSounds.setPlayer(null);
    EventSounds.setSoundPlayer(null);
    SoundOrSpeech.setPlayable(null);

    if (keyboardWindowSounds != null) {
      keyboardWindowSounds.shutdown();
      keyboardWindowSounds = null;
    }
    AppSpeechFilter.stop();
    if (keyboardHoverWindows != null) {
      keyboardHoverWindows.shutdown();
      keyboardHoverWindows = null;
    }

    if (directTouchController != null) {
      directTouchController.shutdown();
      directTouchController = null;
    }
    if (keyboardInputController != null) {
      keyboardInputController.shutdown();
      keyboardInputController = null;
    }
    keysPassedToApps.clear();
    if (androidGestureNavigation != null) {
      androidGestureNavigation.shutdown();
      androidGestureNavigation = null;
    }

    if (splitScreen != null) {
      splitScreen.shutdown();
      splitScreen = null;
    }

    if (touchExplorerReset != null) {
      touchExplorerReset.shutdown();
      touchExplorerReset = null;
    }
    if (stuckTouchController != null) {
      stuckTouchController.shutdown();
      stuckTouchController = null;
    }

    if (scriptHost != null) {
      Scripts.setHost(null);
      scriptHost.shutdown();
      scriptHost = null;
    }
    SpeechControl.detach();
    if (speechController != null) {
      speechController.setCommandVoice(null);
      speechController.setPopupVoice(null);
      speechController.setKeyboardEchoVoice(null);
      speechController.setCallerVoice(null);
    }
    NotificationReader.detach();
    if (callerAnnouncer != null) {
      callerAnnouncer.shutdown();
    }
    NotificationListService.onSandFlyStopped();

    if (accessibilityAudioVolumeKeys != null) {
      accessibilityAudioVolumeKeys.stop();
      accessibilityAudioVolumeKeys = null;
    }
    if (volumeChangeFeedback != null) {
      volumeChangeFeedback.release();
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        && accessibilityAudioWatcher != null) {
      accessibilityAudioWatcher.stop();
      accessibilityAudioWatcher = null;
    }
    if (audioDeviceRouter != null) {
      audioDeviceRouter.shutdown();
      audioDeviceRouter = null;
    }
    if (audioDeviceChanges != null) {
      audioDeviceChanges.shutdown();
      audioDeviceChanges = null;
    }
    BluetoothKeepAwake.shutdown();

    if (passThroughModeActor != null) {
      passThroughModeActor.onDestroy();
    }

    if (displayMonitor != null) {
      displayMonitor.clearListeners();
    }

    if (ipcClientCallback != null) {
      ipcClientCallback.notifyServerOnDestroyIfNecessary();
      ipcClientCallback.clearServerOnDestroyListener();
    }

    if (speechCacheController != null) {
      speechCacheController.destroy();
    }

    super.onDestroy();

    if (isServiceActive()) {
      suspendInfrastructure();
    }

    Distribution.onServiceDestroyed();
    ReportInbox.stopFollowing();
    DirectoryInbox.stopFollowing();
    ExitAfterTurnOff.schedule(getApplication());
    ShizukuGrants.onServiceDestroyed();
    ScreenElements.detach();
    passwordFocusHandler.removeCallbacks(readPasswordFocus);
    SpeechHistory.stop();
    ClipboardHistoryOverlay.close();
    ScreenGrid.close();
    if (SandflyAi.getFeatures() != null) {
      SandflyAi.getFeatures().onServiceDestroyed(this);
    }
    NvdaRemote.onServiceDestroyed();
    HandwritingKeyboardHost.setFeedback(null);
    SandFlyKeyboardHost.setFeedback(null);
    SandFlyKeyboardHost.setSuggestionStopper(null);
    TutorialHooks.setFeedback(null);
    instance = null;
    // Shutdown and unregister all components.
    shutdownInfrastructure();
    setServiceState(ServiceStateListener.SERVICE_STATE_INACTIVE);
    serviceStateListeners.clear();
    if (televisionNavigationController != null) {
      televisionNavigationController.onDestroy();
    }

    // When TalkBack off, also disable the option of TalkBack gesture detection if the flag from the
    // P/H experimental framework is off. So next time when the user turns on TalkBack, it will not
    // use the gesture detection.
    if (!gestureDetectionFeatureFlag) {
      prefs
          .edit()
          .putBoolean(getString(R.string.pref_talkback_gesture_detection_key), false)
          .apply();
    }
  }

  @Override
  public void onTrimMemory(int level) {
    super.onTrimMemory(level);
    if (feedbackController != null) {
      feedbackController.onTrimMemory(level);
    }
  }

  @Override
  public void onConfigurationChanged(Configuration newConfig) {
    this.getTheme().applyStyle(R.style.SandFlyBaseTheme, /* force= */ true);

    // onConfigurationChanged may be called before TalkBack initialization. To avoid crash, each
    // listener should checks the instance is null or not.
    if (universalSearchManager != null) {
      pipeline
          .getFeedbackReturner()
          .returnFeedback(EVENT_ID_UNTRACKED, Feedback.renewOverlay(newConfig));
    }

    if (isServiceActive() && (deviceConfigurationMonitor != null)) {
      deviceConfigurationMonitor.onConfigurationChanged(newConfig);
    }

    if (gestureShortcutMapping != null) {
      gestureShortcutMapping.onConfigurationChanged(newConfig);
    }

    if (keyComboManager != null) {
      keyComboManager.onConfigurationChanged(newConfig);
    }

    ClipboardHistoryOverlay.onConfigurationChanged(newConfig);
    ScreenGrid.onConfigurationChanged(newConfig);

    if (pipeline != null) {
      updateSpeechOverlayOnConfigChange(newConfig);
      resetTouchExplorePassThrough();
      if (androidGestureNavigation != null) {
        androidGestureNavigation.onConfigurationChanged();
      }
      pipeline
          .getFeedbackReturner()
          .returnFeedback(
              EVENT_ID_UNTRACKED, Feedback.deviceInfo(Action.CONFIG_CHANGED, newConfig));
    }
  }

  /**
   * Starts touch lock, which ignores touches while it is on: by the command, automatically, or for
   * a script.
   */
  private void startTouchLock() {
    ringerModeAndScreenMonitor.addScreenChangedListener(
        (isInteractive, eventId) -> TouchLock.onScreenChanged(isInteractive));
    ringerModeAndScreenMonitor.addDeviceUnlockedListener(TouchLock::onDeviceUnlocked);
    TouchLock.start(
        this,
        new TouchLock.Host() {
          @Override
          public boolean isAvailable() {
            return SyntheticTouches.isAvailable();
          }

          @Override
          public void speak(CharSequence text) {
            pipeline
                .getFeedbackReturner()
                .returnFeedback(
                    EVENT_ID_UNTRACKED,
                    Feedback.speech(
                        text,
                        SpeechController.SpeakOptions.create()
                            .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT)
                            .setFlags(FeedbackItem.FLAG_FORCE_FEEDBACK_ALL)));
          }

          @Override
          public void lockedTouch(TouchLock.LockedTouchFeedback feedback) {
            pipeline
                .getFeedbackReturner()
                .returnFeedback(
                    EVENT_ID_UNTRACKED,
                    feedback == TouchLock.LockedTouchFeedback.SOUND
                        ? Feedback.sound(R.raw.typo)
                        : Feedback.vibration(R.array.typo_pattern));
          }

          @Override
          public void onLockChanged(boolean locked) {
            if (passThroughModeActor != null) {
              passThroughModeActor.setTouchLocked(locked);
            }
          }

          @Override
          public void onVolumeKeysTaken() {
            if (volumeKeyCommands != null) {
              volumeKeyCommands.cancel();
            }
            if (pauseController != null) {
              pauseController.onVolumeKeysTaken();
            }
          }
        });
    callStateMonitor.addCallStateChangedListener(
        (oldState, newState) -> TouchLock.onCallStateChanged(newState));
    TouchLock.onCallStateChanged(callStateMonitor.getCurrentCallState());
  }

  /**
   * Says that text in {@code language} was read with the Latin recognizer, since its Tesseract
   * model isn't downloaded. Said once each time the screen reader starts. Called from any thread.
   */
  private void speakMissingTextModel(Locale language) {
    String text =
        getString(
            R.string.text_recognition_model_missing, language.getDisplayLanguage(Locale.getDefault()));
    new Handler(Looper.getMainLooper())
        .post(
            () -> {
              if (pipeline != null) {
                // Not cut off by the recognized text that follows.
                pipeline
                    .getFeedbackReturner()
                    .returnFeedback(
                        EVENT_ID_UNTRACKED,
                        Feedback.speech(
                            text,
                            SpeakOptions.create()
                                .setQueueMode(
                                    SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH)));
              }
            });
  }

  /** Says why the model on the phone could not answer, such as low memory. */
  private void speakOnDeviceAiProblem(String text) {
    if (pipeline != null) {
      pipeline.getFeedbackReturner().returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(text));
    }
  }

  private void updateSpeechOverlayOnConfigChange(Configuration newConfig) {
    if (lastConfiguration == null
        || didScreenPropertiesChange(lastConfiguration, newConfig)
        || didFontScaleChange(lastConfiguration, newConfig)) {
      pipeline
          .getFeedbackReturner()
          .returnFeedback(EVENT_ID_UNTRACKED, Feedback.updateSpeechOverlayLayout());
    }

    lastConfiguration = new Configuration(newConfig);
  }

  private boolean didFontScaleChange(Configuration oldConfig, Configuration newConfig) {
    return oldConfig.fontScale != newConfig.fontScale;
  }

  private boolean didScreenPropertiesChange(Configuration oldConfig, Configuration newConfig) {
    int diff = newConfig.diff(oldConfig);

    final int screenConfigFlags =
        ActivityInfo.CONFIG_ORIENTATION
            | ActivityInfo.CONFIG_SCREEN_LAYOUT
            | ActivityInfo.CONFIG_SCREEN_SIZE;

    return (diff & screenConfigFlags) != 0;
  }

  /** Notes window changes and touch ends handled late for problem reports. */
  private static void noteLateInput(AccessibilityEvent event) {
    int eventType = event.getEventType();
    if (eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        || eventType == AccessibilityEvent.TYPE_WINDOWS_CHANGED) {
      LateInputNotes.onWindowChange(SystemClock.uptimeMillis());
    } else if (eventType == AccessibilityEvent.TYPE_TOUCH_INTERACTION_END) {
      LateInputNotes.onTouchEnd(event.getEventTime(), SystemClock.uptimeMillis());
    }
  }

  @Override
  public void onAccessibilityEvent(AccessibilityEvent event) {
    noteLateInput(event);
    ProHooks.onAccessibilityEvent(event);
    // Keeps the text of new notifications that Android hides from the notification list.
    SensitiveNotifications.onAccessibilityEvent(this, event);
    // Before anything that drops the event or reads the cached root.
    if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        || event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        || event.getEventType() == AccessibilityEvent.TYPE_WINDOWS_CHANGED) {
      setRootDirty(true);
    }
    if ((event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            || event.getEventType() == AccessibilityEvent.TYPE_WINDOWS_CHANGED)
        && FeatureSupport.supportGestureDetection()) {
      // Touches read the window list again, such as to find the keyboard.
      for (int i = 0; i < displayIdToTouchInteractionMonitors.size(); i++) {
        displayIdToTouchInteractionMonitors.valueAt(i).onWindowsChanged();
      }
    }
    if (event.getEventType() == AccessibilityEvent.TYPE_TOUCH_INTERACTION_START
        && FeatureSupport.supportGestureDetection()) {
      // Before the touch's first motion event: a touch that Android held back is told by when its
      // interaction started.
      TouchInteractionMonitor touchInteractionMonitor =
          displayIdToTouchInteractionMonitors.get(event.getDisplayId());
      if (touchInteractionMonitor != null) {
        touchInteractionMonitor.onTouchInteractionStart(event.getEventTime());
      }
    }
    BrowseBuffers.onAccessibilityEvent(event);
    if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_SCROLLED
        && FeatureSupport.supportGestureDetection()) {
      // The focused item may have moved, so single taps go by where it is once it is focused
      // again.
      for (int i = 0; i < displayIdToTouchInteractionMonitors.size(); i++) {
        displayIdToTouchInteractionMonitors.valueAt(i).onContentMoved();
      }
    }
    SidewaysSwipe.onAccessibilityEvent(this, event);
    updatePasswordFocus(event);
    // Paused Backtalk drops events, except the end of a touch that started before the pause, so
    // that nothing still thinks a finger is down after resuming. Its feedback is dropped too.
    if (PauseController.isPaused()
        && event.getEventType() != AccessibilityEvent.TYPE_TOUCH_INTERACTION_END) {
      return;
    }
    if (sandFlyForBrailleIme != null && sandFlyForBrailleIme.isTouchOfOverlayKeyboard(event)) {
      return;
    }
    if (sandFlyForBrailleIme != null) {
      sandFlyForBrailleIme.onAccessibilityEvent(event);
    }
    // The quick settings panel is using the system's quick settings for the user, who doesn't need
    // to hear them open and close. Notifications that arrive meanwhile are still read.
    if (SystemPanelClicker.shouldDrop(event.getPackageName())
        && event.getEventType() != AccessibilityEvent.TYPE_TOUCH_INTERACTION_END
        && event.getEventType() != AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED) {
      return;
    }
    // Android says that the shell pasted from the clipboard each time SandFly reads a copy through
    // Shizuku for the clipboard history.
    if (ShizukuClipboard.isReadToast(event)) {
      return;
    }
    // The type of a window state change's window, read once since it asks the app for the
    // event's source.
    boolean windowStateChange =
        event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED;
    int windowStateChangeType =
        windowStateChange
            ? AccessibilityEventUtils.getWindowType(event)
            : AccessibilityWindowInfoUtils.WINDOW_TYPE_NONE;
    // SandFly's overview takes the place of the system's, which isn't announced.
    if (SystemOverviewRedirect.onAccessibilityEvent(
        this, event, windowStateChange && isAppWindowType(windowStateChangeType, event))) {
      return;
    }
    if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_SCROLLED) {
      FocusProcessorForLogicalNavigation.onScrollEventReceived(event);
    }
    HiddenFieldEcho.onAccessibilityEvent(event);
    GboardPopupNotes.onEventReceived(event);
    ScrollAhead.onAccessibilityEvent(event);
    if (event.getEventType() == AccessibilityEvent.TYPE_TOUCH_INTERACTION_START) {
      ScrollEventInterpreter.onTouchInteractionStart();
      if (keyboardAppSearch != null) {
        keyboardAppSearch.onTouchInteractionStart();
      }
    }
    MacroRecorder.onAccessibilityEvent(this, event);
    if (scriptHost != null) {
      scriptHost.onAccessibilityEvent(event);
    }
    ScreenElements.onAccessibilityEvent(event);
    if (audioDeviceRouter != null) {
      audioDeviceRouter.ensureRouting();
    }
    Performance perf = Performance.getInstance();
    EventId eventId = perf.onEventReceived(event);
    TypingNotes.onEvent(event, eventId);
    int eventType = event.getEventType();
    if (eventType == AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED
        && SettingsProfiles.watchesFocus()) {
      SettingsProfiles.onFocused(AccessibilityEventUtils.sourceCompat(event));
    }
    if (eventType == AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED && pipeline != null) {
      AccessibilityFocusActionHistory.Reader history = pipeline.getActorState().getFocusHistory();
      FocusActionRecord record = history.getLastFocusActionRecord();
      AccessibilityNodeInfo source = AccessibilityEventUtils.getSource(event);
      if (source != null && record != null
          && source.getWindowId() == record.getFocusedNode().getWindowId()
          && WebInterfaceUtils.supportsWebActions(AccessibilityNodeInfoCompat.wrap(source))) {
        // Resolve queued alerts alongside focus metadata, before the later speech listener
        // needs their answers. No event or feedback is delivered from these worker reads.
        if (processorEventQueue != null) processorEventQueue.prepareWebFocus(event);
      }
    }
    if (eventType == AccessibilityEvent.TYPE_VIEW_CLICKED && focuser != null) {
      // Where Android runs the double tap, the click is all that shows the focused item activated,
      // for focus to return to it after Back.
      focuser.onViewClicked(event);
    }
    // Some launchers, such as Hyperion, don't report that their home screen is shown again after
    // the apps list, so Android's copy of its nodes keeps them hidden, and only the dock can be
    // reached until the copy is cleared.
    if (eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        && !"com.android.systemui".contentEquals(String.valueOf(event.getPackageName()))) {
      NotificationReader.onActiveApp(event.getPackageName());
    }
    if (eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
      lastWindowPackage = event.getPackageName();
      // The app in front decides which app's gestures, keys and dictionary entries apply. The
      // keyboard, the volume panel and the notification shade send this event too, and closing
      // them sends none for the app under them.
      int windowType = windowStateChangeType;
      if (showsWindow(event) && isAppWindowType(windowType, event)) {
        SpeechDictionary.onWindowShown(lastWindowPackage);
        AppGestures.onWindowShown(lastWindowPackage);
        // An event from SandFly whose window can't be told may be one of its overlays; the window
        // list decides on the windows change that follows.
        SettingsProfiles.onAppShown(
            lastWindowPackage,
            windowType == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY
                || (windowType == AccessibilityWindowInfoUtils.WINDOW_TYPE_NONE
                    && TextUtils.equals(lastWindowPackage, getPackageName())));
        ClipboardHistoryOverlay.onAppWindowShown(lastWindowPackage);
        ScreenGrid.onAppWindowShown(lastWindowPackage);
        if (keyboardAppSearch != null) {
          keyboardAppSearch.onAppWindowShown(lastWindowPackage);
        }
        if (windowType != AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY) {
          RecentApps.onAppShown(this, lastWindowPackage);
          LeftTaskRemover.onAppShown(
              this, lastWindowPackage, windowType == AccessibilityWindowInfo.TYPE_APPLICATION);
        }
        appWindowId = event.getWindowId();
        appWindowSeen = false;
      }
    } else if (eventType == AccessibilityEvent.TYPE_WINDOWS_CHANGED && changesFrontWindow(event)) {
      // Some launchers, such as Xiaomi's, send no window state change when the home screen is shown
      // again, so the window list decides as well.
      updateFrontApp();
      // The keyboard window comes and goes with a windows change.
      boolean keyboardShown = AccessibilityServiceCompatUtils.isInputWindowOnScreen(this);
      LowLatencyAudio.setKeyboardShown(keyboardShown);
      if (SettingsProfiles.watchesKeyboards() || AppSpeechFilter.watchesKeyboards()) {
        @Nullable String keyboard =
            keyboardShown ? KeyboardUtils.getCurrentInputMethod(this) : null;
        if (SettingsProfiles.watchesKeyboards()) {
          SettingsProfiles.onKeyboardShown(keyboard);
        }
        if (AppSpeechFilter.watchesKeyboards()) {
          AppSpeechFilter.onKeyboardShown(keyboard);
        }
      }
      // An assistant records what the user says as soon as its window is shown, along with any
      // speech that is playing.
      if (AppSpeechFilter.onWindowsChanged(this)) {
        interruptAllFeedback(/* stopTtsSpeechCompletely= */ false);
      }
    }
    if (eventType == AccessibilityEvent.TYPE_WINDOWS_CHANGED) {
      // The screen grid waits for the keyboard's window to go.
      ScreenGrid.onWindowsChanged(this);
      // Braille commands kept open over SandFly's menus and dialogs go back on top of a new one.
      BrailleScreenInput brailleScreenInput = getBrailleScreenInput();
      if (brailleScreenInput != null) {
        brailleScreenInput.onWindowsChanged();
      }
    }
    if (eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        && HomeScreenPages.isHomePackage(this, event.getPackageName())) {
      HomeScreenApps.refresh(this);
    }
    if (eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        && HomeScreenPages.isHomePackage(this, event.getPackageName())) {
      clearCache();
    }
    TraversalTreeCache.onAccessibilityEvent(event);
    if ((event.getEventType() & TraversalTreeCache.IGNORED_EVENT_TYPES) == 0) {
      LynxCards.clear();
    }
    WindowNodePrefetcher.onAccessibilityEvent(event);
    if (selectorController != null) {
      selectorController.onAccessibilityEvent(event);
    }
    PreparedFocusSpeech.onAccessibilityEvent(event);
    if (directTouchController != null) {
      directTouchController.onAccessibilityEvent(event);
    }
    if (keyboardInputController != null) {
      keyboardInputController.onAccessibilityEvent(event);
    }
    if (splitScreen != null) {
      splitScreen.onAccessibilityEvent(event);
    }
    if (stuckTouchController != null) {
      stuckTouchController.onAccessibilityEvent(event);
    }
    if (eventType == AccessibilityEvent.TYPE_TOUCH_INTERACTION_START
        || eventType == AccessibilityEvent.TYPE_TOUCH_INTERACTION_END) {
      RecentUserInput.mark();
    }
    if (eventType == AccessibilityEvent.TYPE_TOUCH_INTERACTION_END && voiceActionMonitor != null) {
      voiceActionMonitor.onTouchInteractionEnd();
    }
    // A touch while touch is locked does nothing, so it doesn't end a mute or stop speech either.
    boolean touchLocked = TouchLock.isLocked();
    if (eventType == AccessibilityEvent.TYPE_TOUCH_INTERACTION_START && !touchLocked) {
      OutputMute.onUserInput("touch");
    }
    if (eventType == AccessibilityEvent.TYPE_TOUCH_INTERACTION_START
        && gestureController != null
        && !touchLocked) {
      gestureController.onUserInputStarted();
      // A touch stops a place marker search where it is.
      if (selectorController != null) {
        selectorController.cancelPlaceMarkers();
      }
      // And the reading of the lock screen notifications.
      NotificationReader.onLockScreenLeft(/* screenOff= */ false);
    }
    if (eventType == AccessibilityEvent.TYPE_TOUCH_INTERACTION_START) {
      // TODO: Could move the logic of TOUCH_INTERACTION related event handling out of
      // SandFlyService, and concentrated in a dedicated module such as ?
      isTouchInteracting = true;
      stopContinuousCopy();
      if (globalVariables != null) {
        globalVariables.setTapToType(false);
      }
      pipeline
          .getFeedbackReturner()
          .returnFeedback(EVENT_ID_UNTRACKED, Feedback.focus(RENEW_ENSURE_FOCUS));
      pipeline
          .getFeedbackReturner()
          .returnFeedback(
              Performance.EVENT_ID_UNTRACKED,
              Feedback.speech(INVALIDATE_FREQUENT_CONTENT_CHANGE_CACHE));
    } else if (eventType == AccessibilityEvent.TYPE_TOUCH_INTERACTION_END) {
      isTouchInteracting = false;
      NotificationReader.onTouchEnded();
      if (accessibilityFocusInterpreter != null) {
        accessibilityFocusInterpreter.onTouchInteractionEnd();
      }
    } else if (eventType == AccessibilityEvent.TYPE_GESTURE_DETECTION_START
        && FeatureSupport.supportGestureDetection()
        && shouldUseSandFlyGestureDetection()
        && displayIdToTouchInteractionMonitors.get(gestureEventDisplayId(event.getDisplayId()))
            != null) {
      // Android sends this only while it detects gestures itself. Whether a service detects
      // gestures is one value per display, and another screen reader that turns off after SandFly
      // set up its own detection, as in a quick switch, clears it: edge gestures, rotation, swipe
      // and hold and taps on the focus then stop working, and a double-tap and hold runs a long
      // click action in place of Android's long press and drag. The current touch stays with
      // Android.
      long nowMs = SystemClock.uptimeMillis();
      if (gestureDetectionRefreshedMs == Long.MIN_VALUE
          || nowMs - gestureDetectionRefreshedMs >= GESTURE_DETECTION_REFRESH_INTERVAL_MS) {
        gestureDetectionRefreshedMs = nowMs;
        LogUtils.w(
            TAG,
            "Android detects gestures on display %d; setting up gesture detection again",
            event.getDisplayId());
        refreshGestureDetection();
      } else {
        LogUtils.w(TAG, "Android detects gestures again soon after gesture detection was set up");
      }
    } else if (eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        && (event.getContentChangeTypes() & AccessibilityEvent.CONTENT_CHANGE_TYPE_PANE_APPEARED)
            != 0
        && FeatureSupport.supportGestureDetection()) {
      TouchInteractionMonitor touchInteractionMonitor =
          displayIdToTouchInteractionMonitors.get(event.getDisplayId());
      @Nullable AccessibilityNodeInfoCompat pane = AccessibilityEventUtils.sourceCompat(event);
      if (touchInteractionMonitor != null && pane != null) {
        touchInteractionMonitor.onGboardPaneOpened(pane);
      }
    } else if (eventType == AccessibilityEvent.TYPE_VIEW_HOVER_ENTER) {
      if (FeatureSupport.supportGestureDetection()) {
        TouchInteractionMonitor touchInteractionMonitor =
            displayIdToTouchInteractionMonitors.get(event.getDisplayId());
        if (touchInteractionMonitor != null) {
          touchInteractionMonitor.onHoverEntered();
          if (!KeyboardHover.isSentHover(event)) {
            touchInteractionMonitor.onGboardHoverEntered(event);
          }
        }
      }
    } else if (eventType == AccessibilityEvent.TYPE_ANNOUNCEMENT
        && isTouchInteracting
        && FeatureSupport.supportGestureDetection()) {
      TouchInteractionMonitor touchInteractionMonitor =
          displayIdToTouchInteractionMonitors.get(event.getDisplayId());
      if (touchInteractionMonitor != null) {
        touchInteractionMonitor.onGboardAnnouncement(event);
      }
    }

    accessibilityEventProcessor.onAccessibilityEvent(event, eventId);
    perf.onHandlerDone(eventId);

    if (brailleDisplay != null) {
      brailleDisplay.onAccessibilityEvent(event);
    }

    // Re-apply diagnosis-mode logging, in case other accessibility-services changed the shared
    // log-level preference.
    enforceDiagnosisModeLogging();

    if (diagnosticOverlayController != null) {
      diagnosticOverlayController.displayEvent(event);
    }
  }

  public boolean supportsTouchScreen() {
    return supportsTouchScreen;
  }

  @Override
  public @Nullable AccessibilityNodeInfo getRootInActiveWindow() {
    if (isRootNodeDirty || rootNode == null) {
      try {
        rootNode = super.getRootInActiveWindow();
      } catch (SecurityException | IllegalStateException e) {
        // The active window is closing or still starting.
        LogUtils.e(TAG, "Cannot read the root of the active window: %s", e);
        rootNode = null;
      }
      isRootNodeDirty = false;
    }
    return rootNode == null ? null : AccessibilityNodeInfo.obtain(rootNode);
  }

  public void setRootDirty(boolean rootIsDirty) {
    isRootNodeDirty = rootIsDirty;
  }

  private void setServiceState(int newState) {
    if (serviceState == newState) {
      return;
    }

    serviceState = newState;
    if (volumeKeyCommands != null) {
      volumeKeyCommands.setScreenOffAllowed(isServiceActive() && !PauseController.isPaused());
    }
    if (newState != ServiceStateListener.SERVICE_STATE_ACTIVE) {
      LiveRecognition.stop();
      MacroRunner.stop();
      RecentAppSteps.stop();
      if (voiceCommandActor != null) {
        voiceCommandActor.stopCommand();
      }
    }
    for (ServiceStateListener listener : serviceStateListeners) {
      listener.onServiceStateChanged(newState);
    }
  }

  public @Nullable SplitScreen getSplitScreen() {
    return splitScreen;
  }

  public ListMenuManager getListMenuManager() {
    return menuManager;
  }

  /** Stops all delayed events in the service. */
  public void clearQueues() {
    interruptAllFeedback(/* stopTtsSpeechCompletely= */ false);
    processorEventQueue.clearQueue();
    if (earlyFocusSpeech != null) {
      // A focus spoken early whose event is thrown away must not hide a later focus of its node.
      earlyFocusSpeech.clear();
    }
    if (windowEventInterpreter != null) {
      windowEventInterpreter.clearQueue();
    }
    // TODO: Clear queues wherever there are message handlers that delay event processing.
  }

  private boolean shouldInterruptByAnyKeyEvent() {
    return !fullScreenReadActor.isActive();
  }

  // What a key press on a physical keyboard does to speech. A typed character stops speech without
  // dropping the announcement of a window change, such as a dialog that appears while typing.
  private static final int KEY_KEEPS_SPEECH = 0;
  private static final int KEY_STOPS_SPEECH = 1;
  private static final int TYPED_KEY_STOPS_SPEECH = 2;

  /** Whether Ctrl is held on a physical keyboard with no other key pressed since it went down. */
  private boolean ctrlTapPending = false;

  /** Whether the press of Ctrl now held was kept from apps, so its release is kept from them too. */
  private boolean ctrlKeptFromApps = false;

  /** Keys whose press went to an app that takes them, so that their repeats and release go too. */
  private final Set<Integer> keysPassedToApps = new HashSet<>();

  /**
   * Returns whether the key goes to Android untouched because an app takes it from SandFly; see
   * {@link KeyboardInputController}. A key's repeats and release go where its press went. The keys
   * of Turn SandFly keyboard input on or off stay with SandFly, so that it can take keys back.
   */
  private boolean passKeyToApps(KeyEvent keyEvent) {
    int keyCode = keyEvent.getKeyCode();
    if (keyEvent.getAction() != KeyEvent.ACTION_DOWN || keyEvent.getRepeatCount() > 0) {
      boolean passed =
          keyEvent.getAction() == KeyEvent.ACTION_UP
              ? keysPassedToApps.remove(keyCode)
              : keysPassedToApps.contains(keyCode);
      if (passed && keyComboManager != null) {
        keyComboManager.trackSandFlyKey(keyEvent);
      }
      return passed;
    }
    if (keyboardInputController == null || !keyboardInputController.takesKey(keyCode)) {
      keysPassedToApps.remove(keyCode);
      return false;
    }
    if (keyComboManager != null) {
      // A held SandFly key counts for the keys of the command.
      keyComboManager.trackSandFlyKey(keyEvent);
      if (keyComboManager.isKeyboardInputToggle(keyEvent)) {
        keysPassedToApps.remove(keyCode);
        return false;
      }
    }
    keysPassedToApps.add(keyCode);
    return true;
  }

  /** Returns whether SandFly keyboard input is off, so that every key goes to Android. */
  private boolean isKeyboardInputOff() {
    return keyComboManager != null && keyComboManager.isKeyboardInputOff();
  }

  /**
   * Returns whether a press or release of Ctrl on a physical keyboard is kept from apps, so that an
   * app such as YouTube doesn't act on Ctrl alone, which pauses speech. Ctrl shortcuts still reach
   * apps, since the other key's event says that Ctrl is held. While SandFly keyboard input is off,
   * and in the apps chosen in Keyboard shortcuts > Ctrl in apps, Ctrl reaches apps.
   */
  private boolean keepCtrlFromApps(KeyEvent keyEvent) {
    int keyCode = keyEvent.getKeyCode();
    if (keyCode != KeyEvent.KEYCODE_CTRL_LEFT && keyCode != KeyEvent.KEYCODE_CTRL_RIGHT) {
      return false;
    }
    if (keyEvent.getAction() == KeyEvent.ACTION_DOWN) {
      if (keyEvent.getRepeatCount() == 0) {
        ctrlKeptFromApps =
            isServiceActive()
                && isFromPhysicalKeyboard(keyEvent)
                && !isKeyboardInputOff()
                && !ctrlGoesToAppInFront();
      }
      return ctrlKeptFromApps;
    }
    boolean kept = ctrlKeptFromApps;
    ctrlKeptFromApps = false;
    return kept;
  }

  /** Whether the app in front is one of the apps chosen to get Ctrl. */
  private boolean ctrlGoesToAppInFront() {
    if (directTouchController == null) {
      return false;
    }
    return CtrlToApps.isOn(
        SharedPreferencesUtils.getSharedPreferences(this), directTouchController.appInFront());
  }

  /**
   * Pauses or resumes speech when Ctrl on a physical keyboard is pressed and released with no other
   * key, as a two-finger tap does. A shortcut with Ctrl doesn't, nor does Ctrl while SandFly
   * keyboard input is off.
   */
  private void handleCtrlTap(KeyEvent keyEvent, EventId eventId) {
    int keyCode = keyEvent.getKeyCode();
    boolean isCtrl =
        keyCode == KeyEvent.KEYCODE_CTRL_LEFT || keyCode == KeyEvent.KEYCODE_CTRL_RIGHT;
    if (keyEvent.getAction() == KeyEvent.ACTION_DOWN) {
      if (!isCtrl) {
        ctrlTapPending = false;
      } else if (keyEvent.getRepeatCount() == 0) {
        // In keyboard practice, Ctrl is said, and doesn't pause speech.
        ctrlTapPending =
            isFromPhysicalKeyboard(keyEvent)
                && !isKeyboardInputOff()
                && (keyComboManager == null || !keyComboManager.isKeyPracticeOn());
      }
      return;
    }
    if (!isCtrl || !ctrlTapPending) {
      return;
    }
    ctrlTapPending = false;
    if (!pipeline.getActorState().getContinuousRead().isActive()
        && speechController.readyToPause()) {
      // As the gesture does, clear the pause that read from top keeps for itself.
      interruptFullScreenReadActor();
    }
    pipeline
        .getFeedbackReturner()
        .returnFeedback(eventId, Feedback.speech(Feedback.Speech.Action.PAUSE_OR_RESUME));
  }

  /**
   * Returns what a key press on a physical keyboard does to speech. Every key that isn't a
   * modifier, lock or volume key stops it, except typed characters and Enter, which follow their
   * settings. Ctrl alone pauses speech instead, see {@link #handleCtrlTap}.
   */
  /** Whether a modifier key is held with {@code keyEvent}, as keyboard shortcuts have. */
  private static boolean hasShortcutModifier(KeyEvent keyEvent) {
    return (keyEvent.getMetaState()
            & (KeyEvent.META_CTRL_MASK
                | KeyEvent.META_META_MASK
                | KeyEvent.META_ALT_MASK
                | KeyEvent.META_SYM_ON
                | KeyEvent.META_FUNCTION_ON))
        != 0;
  }

  private int keyEffectOnSpeech(KeyEvent keyEvent) {
    int keyCode = keyEvent.getKeyCode();
    if (KeyEvent.isModifierKey(keyCode)
        || keyCode == KeyEvent.KEYCODE_CAPS_LOCK
        || keyCode == KeyEvent.KEYCODE_NUM_LOCK
        || keyCode == KeyEvent.KEYCODE_SCROLL_LOCK
        || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
        || keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
      return KEY_KEEPS_SPEECH;
    }
    // Shortcuts. Right Alt is AltGr on many layouts, which types characters.
    if (keyEvent.isCtrlPressed()
        || keyEvent.isMetaPressed()
        || (keyEvent.getMetaState() & KeyEvent.META_ALT_LEFT_ON) != 0) {
      return KEY_STOPS_SPEECH;
    }
    if (keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER) {
      return enterInterruptsSpeech ? KEY_STOPS_SPEECH : KEY_KEEPS_SPEECH;
    }
    int character = keyEvent.getUnicodeChar();
    if ((character & KeyCharacterMap.COMBINING_ACCENT) != 0) {
      // A dead key types nothing until the next key.
      return KEY_KEEPS_SPEECH;
    }
    if (character == 0 || Character.isISOControl(character)) {
      return KEY_STOPS_SPEECH;
    }
    boolean inEditField = inputFocusInterpreter.isInputFocusEditable();
    if (character == ' ' && !inEditField) {
      // Space activates controls and scrolls pages outside edit fields.
      return KEY_STOPS_SPEECH;
    }
    return typedCharacterInterruptsSpeech(character, inEditField)
        ? TYPED_KEY_STOPS_SPEECH
        : KEY_KEEPS_SPEECH;
  }

  /**
   * Returns whether the key comes from a physical keyboard, not a virtual device, headset or watch
   * buttons, or a game controller.
   */
  private static boolean isFromPhysicalKeyboard(KeyEvent keyEvent) {
    InputDevice inputDevice = InputDevice.getDevice(keyEvent.getDeviceId());
    return inputDevice != null
        && !inputDevice.isVirtual()
        && inputDevice.getKeyboardType() == InputDevice.KEYBOARD_TYPE_ALPHABETIC;
  }

  /** Returns whether typing {@code character} stops speech. */
  private boolean typedCharacterInterruptsSpeech(int character, boolean inEditField) {
    return switch (typingInterruptsSpeech) {
      case INTERRUPT_TYPING_ALWAYS -> true;
      case INTERRUPT_TYPING_EDIT_FIELDS -> inEditField;
      // On keyboard echo: only when it speaks the character, or the word it ends.
      default ->
          inEditField
              && switch (physicalKeyboardEcho) {
                case TextEventFilter.PREF_ECHO_CHARACTERS,
                    TextEventFilter.PREF_ECHO_CHARACTERS_AND_WORDS ->
                    true;
                case TextEventFilter.PREF_ECHO_WORDS ->
                    Character.isBmpCodePoint(character)
                        && TextEventInterpreter.endsWordForEcho((char) character);
                default -> false;
              };
    };
  }

  /**
   * Wrapper around {@link #onKeyEventInternal} that measures the latency.
   *
   * <p>Subclasses can override {@link #onKeyEventInternal} instead of this.
   */
  @Override
  protected final boolean onKeyEvent(KeyEvent keyEvent) {
    boolean result = onKeyEventInternal(keyEvent);
    if (result && keyEvent.getAction() == KeyEvent.ACTION_DOWN) {
      SandFlyKeyboardHost.onKeyTaken();
    }
    if (EnterKeyLog.isLogged(keyEvent.getKeyCode())
        && keyEvent.getAction() == KeyEvent.ACTION_DOWN
        && keyEvent.getRepeatCount() == 0) {
      EnterKeyLog.onKeyDown(
          keyEvent,
          result,
          keyComboManager == null ? "no keyboard shortcuts" : keyComboManager.describeEnterState());
    }
    if (VolumeKeyPresses.isVolumeKey(keyEvent.getKeyCode())) {
      VolumeKeyLog.onKeyEvent(
          keyEvent,
          result,
          volumeKeyCommands == null ? "no volume key commands" : volumeKeyCommands.describeState());
    }

    if (primesController != null) {
      // We use keyEvent.getEventTime() as starting point because we don't know how long the
      // message was enqueued before onKeyEvent() has started.
      primesController.recordDuration(
          TimerAction.KEY_EVENT, keyEvent.getEventTime(), SystemClock.uptimeMillis());
    }

    return result;
  }

  /**
   * Handles a key from NVDA on a computer that controls this phone through NVDA Remote, as a key of
   * a keyboard on this phone. Returns whether SandFly took it.
   */
  public boolean onRemoteKeyEvent(KeyEvent keyEvent) {
    return onKeyEventInternal(keyEvent);
  }

  /** Handles a key event and returns whether it should be considered consumed. */
  protected boolean onKeyEventInternal(KeyEvent keyEvent) {
    if (keyEvent.getAction() == KeyEvent.ACTION_DOWN) {
      LowLatencyAudio.noteKeyPressed();
    }
    if (volumeKeyCommands != null) {
      volumeKeyCommands.onKeyEventSeen(keyEvent);
    }
    // Both volume keys unlock touch, whatever else is going on, SandFly Pro's remote control too.
    if (TouchLock.onKeyEvent(keyEvent)) {
      ProHooks.onKeyTakenBefore(keyEvent);
      return true;
    }
    // Volume keys > Ignore volume keys in apps, with the app in front found as for Shortcut Menu.
    // While SandFly is paused, the resume key works in these apps too.
    if (volumeKeyIgnoredApps.passes(
        keyEvent.getKeyCode(),
        keyEvent.getAction(),
        keyEvent.getRepeatCount(),
        PauseController.isPaused() ? null : AppGestures.appShown())) {
      if (keyEvent.getAction() == KeyEvent.ACTION_DOWN && keyEvent.getRepeatCount() == 0) {
        VolumeKeyLog.note("Volume keys ignored in " + AppGestures.appShown());
      }
      return false;
    }
    // Volume up and down together, while touch isn't locked. Its command goes through
    // performAction, so SandFly Pro's remote control refuses Lock touch as from any gesture.
    if (volumeKeyCommands != null
        && volumeKeyCommands.onKeysTogether(
            keyEvent,
            () -> volumeKeysTogetherOffReason(keyEvent.getKeyCode()),
            () -> {
              if (pauseController != null) {
                pauseController.onVolumeKeysTaken();
              }
              return Unit.INSTANCE;
            })) {
      ProHooks.onKeyTakenBefore(keyEvent);
      return true;
    }
    if (ProHooks.interceptKey(keyEvent)) {
      return true;
    }
    // App search for the keyboard takes the keys while it shows, also keys an app takes.
    if (keyboardAppSearch != null && keyboardAppSearch.onKeyEvent(keyEvent)) {
      return true;
    }
    // Keys an app takes go to Android untouched, before anything in SandFly sees them.
    if (passKeyToApps(keyEvent)) {
      return false;
    }
    if (keyEvent.getAction() == KeyEvent.ACTION_DOWN) {
      RecentUserInput.mark();
      OutputMute.onUserInput("key");
      ScrollAhead.cancelAll("key");
      // Repeats of a held key, such as the one that started the collection, don't end it.
      if (keyEvent.getRepeatCount() == 0) {
        stopContinuousCopy();
        // A key pressed stops a place marker search where it is; the repeats of a held key, such as
        // the one of the shortcut that started it, don't.
        if (selectorController != null) {
          selectorController.cancelPlaceMarkers();
        }
        if (keyEvent.getKeyCode() == KeyEvent.KEYCODE_BACK && focuser != null) {
          focuser.onBack();
        }
      }
      if (gestureController != null) {
        gestureController.onUserInputStarted();
      }
    }
    if (pauseController != null) {
      // While paused, keys pass to apps except the ones that resume Backtalk.
      Boolean handled = pauseController.onKeyEvent(keyEvent);
      if (handled != null) {
        return handled;
      }
    }
    if (keyEvent.getAction() == KeyEvent.ACTION_DOWN
        && volumeChangeFeedback != null
        && VolumeKeyPresses.isVolumeKey(keyEvent.getKeyCode())) {
      // For Change speech volume silently while speaking.
      ActorState actorState = pipeline.getActorState();
      volumeChangeFeedback.onVolumeKeyDown(
          actorState.getSpeechState().isSpeakingOrQueuedAndNotSourceIsVolumeAnnouncement()
              || actorState.getContinuousRead().isActive(),
          isTouchInteracting || isBrailleImeTouchInteracting());
    }

    if (brailleDisplay.onKeyEvent(keyEvent)) {
      return true;
    }

    // Braille keys of a physical keyboard in a text field, with any keyboard in use.
    if (AccessibilityBrailleKeys.onKeyEvent(keyEvent)) {
      return true;
    }

    // Back and Escape close the clipboard history, which doesn't take input focus when it is
    // opened for an edit box: the keys would otherwise go to the screen under it.
    if (ClipboardHistoryOverlay.onKeyEvent(keyEvent)) {
      return true;
    }

    // Back and Escape close the screen grid, which doesn't take input focus.
    if (ScreenGrid.onKeyEvent(keyEvent)) {
      return true;
    }

    if (appSwitcherKeys != null && isServiceActive() && appSwitcherKeys.onKeyEvent(keyEvent)) {
      return true;
    }

    int keyCode = keyEvent.getKeyCode();
    int keyAction = keyEvent.getAction();

    if (keyCode == KeyEvent.KEYCODE_UNKNOWN) {
      // Tapping on fingerprint sensor somehow files KeyEvent with KEYCODE_UNKNOWN, which will
      // change input mode to keyboard, and cancel pending accessibility hints. It is OK to just
      // ignore these KeyEvents since they're unused in TalkBack.
      return false;
    }
    boolean passThroughThisKey = false;
    boolean triggerModifierPressed =
        FeatureFlagReader.enableSpeechVolumeKeyboard(this)
            && keyComboManager.isSandFlyKeyPressed(keyEvent);
    if (NotificationReader.onKeyEvent(keyEvent)) {
      if (volumeKeyCommands != null) {
        volumeKeyCommands.cancel();
      }
      return true;
    }
    if (adjustSliderWithVolumeKey(keyEvent, triggerModifierPressed)) {
      return true;
    }
    if (speechVolumeKeys != null
        && keyAction == KeyEvent.ACTION_DOWN
        && VolumeKeyPresses.isVolumeKey(keyCode)) {
      speechVolumeKeys.onVolumeKeyDown(
          SystemClock.uptimeMillis(),
          () ->
              pipeline
                      .getActorState()
                      .getSpeechState()
                      .isSpeakingOrQueuedAndNotSourceIsVolumeAnnouncement()
                  && canUseVolumeKeyPresses(triggerModifierPressed)
                  && (accessibilityAudioVolumeKeys == null
                      || !accessibilityAudioVolumeKeys.isAppCall()));
    }
    // Volume up/down long press while touching the screen, before the speech volume change of a
    // finger on the screen.
    if (volumeKeyCommands != null
        && volumeKeyCommands.onKeyEventWhileTouching(
            keyEvent,
            duringCall ->
                volumeKeysTakenOffReason(
                    triggerModifierPressed, duringCall, /* whileTouching= */ true))) {
      return true;
    }
    // The lambda uses keyCode, not keyEvent: the event may be recycled by the time a long press
    // asks.
    if (volumeKeyCommands != null
        && volumeKeyCommands.onKeyEvent(
            keyEvent,
            duringCall ->
                volumeKeyCommandsOffReason(triggerModifierPressed, keyCode, duringCall))) {
      return true;
    }
    if (useDeferredVolumeKeyNow(keyEvent)) {
      return true;
    }
    // A series of presses that started while SandFly spoke goes on changing the speech volume
    // after speech ends, before the presses after accessibility audio change the media volume.
    if (speechVolumeKeys != null && speechVolumeKeys.onKeyEvent(keyEvent)) {
      return true;
    }
    if (accessibilityAudioVolumeKeys != null
        && accessibilityAudioVolumeKeys.onKeyEvent(
            keyEvent, () -> canUseVolumeKeyPresses(triggerModifierPressed))) {
      return true;
    }
    if (keyAction == KeyEvent.ACTION_DOWN) {
      boolean handleVolumeKeyInSandFly =
          isTouchInteracting
              || triggerModifierPressed
              || isBrailleImeTouchInteracting()
              || pipeline.getActorState().getContinuousRead().isActive();
      switch (keyCode) {
        case KeyEvent.KEYCODE_VOLUME_DOWN -> {
          passThroughThisKey = !handleVolumeKeyInSandFly;
          volumeDownKeyPressedInPassThroughWindow = passThroughThisKey;
        }
        case KeyEvent.KEYCODE_VOLUME_UP -> {
          passThroughThisKey = !handleVolumeKeyInSandFly;
          volumeUpKeyPressedInPassThroughWindow = passThroughThisKey;
        }
        default -> {}
      }
    } else { // KeyEvent.ACTION_UP
      switch (keyCode) {
        case KeyEvent.KEYCODE_VOLUME_DOWN -> {
          passThroughThisKey = volumeDownKeyPressedInPassThroughWindow;
          volumeDownKeyPressedInPassThroughWindow = false;
        }
        case KeyEvent.KEYCODE_VOLUME_UP -> {
          passThroughThisKey = volumeUpKeyPressedInPassThroughWindow;
          volumeUpKeyPressedInPassThroughWindow = false;
        }
        default -> {}
      }
    }
    if (passThroughThisKey) {
      // When the key is passed to talkback, we are always adjusting the talkback volume and no
      // hints on how to adjust talkback volume is needed.
      if (FeatureSupport.hasAccessibilityAudioStream(this)
          && (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || keyCode == KeyEvent.KEYCODE_VOLUME_UP)) {
        volumeMonitor.onVolumeKeyPressed();
      }
      return false;
    }

    if (keyAction == KeyEvent.ACTION_DOWN) {
      textEventInterpreter.setLastKeyEventTime(keyEvent.getEventTime());
      InputFocusInterpreter.setLastKeyDownTime(keyEvent.getEventTime());
      textEventInterpreter.resetLastKeyDown();
    }
    Performance perf = Performance.getInstance();
    EventId eventId = perf.onEventReceived(keyEvent);

    if (isServiceActive()) {
      handleCtrlTap(keyEvent, eventId);
      if (keyAction == KeyEvent.ACTION_DOWN
          && shouldInterruptByAnyKeyEvent()
          && isFromPhysicalKeyboard(keyEvent)) {
        int effect = keyEffectOnSpeech(keyEvent);
        if (effect != KEY_KEEPS_SPEECH) {
          // The keyboard's pause shortcuts are pressed with a modifier or the SandFly key, so speech
          // is held mid-word for those keys, where the pause can carry on from it. Other keys, such
          // as Space moving to the next item, stop the engine at once.
          if (hasShortcutModifier(keyEvent) || triggerModifierPressed) {
            interruptAllFeedbackHoldingForPause();
          } else {
            interruptAllFeedback(/* stopTtsSpeechCompletely= */ false);
          }
        }
        if (effect == KEY_STOPS_SPEECH && processorScreen != null) {
          processorScreen.onSpeechStoppedByKey(keyEvent);
        }
      }
    }

    // Pass KeyEvents to Mappers, un-consumed.
    if (pipeline != null) {
      pipeline.getInterpretationReceiver().input(eventId, new Interpretation.Key(keyEvent));
    }

    for (ServiceKeyEventListener listener : keyEventListeners) {
      if (!isServiceActive() && !listener.processWhenServiceSuspended()) {
        continue;
      }

      if (!isTouchInteracting
          && !isBrailleImeTouchInteracting()
          && triggerModifierPressed
          && listener instanceof ProcessorVolumeStream) {
        // If either volume key is pressed with the modifier specified in the current keymap, we
        // bypass `ProcessorVolumeStream` so that `KeyComboManager` can handle them.
        continue;
      }

      if (listener.onKeyEvent(keyEvent, eventId)) {
        perf.onHandlerDone(eventId);
        return true;
      }
    }

    if (keyAction == KeyEvent.ACTION_DOWN) {
      textEventInterpreter.setLastKeyDown(keyCode, keyEvent.getModifiers());
      if (isServiceActive() && isFromPhysicalKeyboard(keyEvent)) {
        KeyFocusSync.beforeKeyToApp(keyEvent, accessibilityFocusMonitor, focuser, eventId);
        playBackspaceAtStart(keyEvent, eventId);
      }
    }

    return keepCtrlFromApps(keyEvent);
  }

  /**
   * Plays the edge sound for Backspace on a physical keyboard with nothing to delete.
   */
  private void playBackspaceAtStart(KeyEvent keyEvent, EventId eventId) {
    if (keyEvent.getKeyCode() != KeyEvent.KEYCODE_DEL || pipeline == null) {
      return;
    }
    @Nullable AccessibilityNodeInfoCompat inputFocus =
        AccessibilityNodeInfoUtils.toCompat(findFocus(AccessibilityNodeInfo.FOCUS_INPUT));
    // The cursor of a held key's last repeat may not be in the cached node yet.
    if (inputFocus != null && !inputFocus.refresh()) {
      inputFocus = null;
    }
    if (backspaceAtStart.onKeyDown(keyEvent, inputFocus)) {
      pipeline.getFeedbackReturner().returnFeedback(eventId, Feedback.sound(R.raw.complete));
    }
  }

  /**
   * Returns whether SandFly may keep a volume key press from Android now: where the key would
   * otherwise change the volume through Android, with the screen on and no call.
   */
  private boolean canUseVolumeKeyPresses(boolean triggerModifierPressed) {
    return canTakeVolumeKeys(triggerModifierPressed)
        && ringerModeAndScreenMonitor != null
        && ringerModeAndScreenMonitor.isInteractive();
  }

  /**
   * Returns null when double, triple and long presses of the volume key {@code keyCode} run their
   * commands now, and otherwise why they don't. They run as for {@link #canUseVolumeKeyPresses},
   * and also while an always-on display shows the lock screen. While a call rings, only a key with
   * Answer call, End call or Say caller among its presses' commands is counted. {@code duringCall}
   * presses, during a call with Volume key commands during calls on, are counted during a phone
   * call.
   */
  private @Nullable String volumeKeyCommandsOffReason(
      boolean triggerModifierPressed, int keyCode, boolean duringCall) {
    String reason =
        volumeKeysTakenOffReason(
            triggerModifierPressed, duringCall || isRingingCallAnsweredBy(keyCode));
    if (reason != null) {
      return reason;
    }
    if (ringerModeAndScreenMonitor == null) {
      return "no screen monitor";
    }
    if (!ringerModeAndScreenMonitor.isInteractive()
        && !VolumeKeyCommands.canCountWhileNotInteractive(this)) {
      return "screen not interactive";
    }
    return null;
  }

  /**
   * Returns null when Volume up and down together may take both volume keys now, with the second,
   * {@code keyCode}, just pressed, and otherwise why it may not: as for the other volume key
   * commands, and also while SandFly is paused or SandFly keyboard input leaves the key to an app.
   */
  private @Nullable String volumeKeysTogetherOffReason(int keyCode) {
    if (PauseController.isPaused()) {
      return "paused";
    }
    if (keyboardInputController != null && keyboardInputController.takesKey(keyCode)) {
      return "app takes the key";
    }
    return volumeKeyCommandsOffReason(
        /* triggerModifierPressed= */ false, keyCode, /* duringCall= */ false);
  }

  /**
   * Whether a call rings and a press of the volume key {@code keyCode} has Answer call, End call or
   * Say caller.
   */
  private boolean isRingingCallAnsweredBy(int keyCode) {
    return volumeKeyCommands != null
        && voiceActionMonitor != null
        && voiceActionMonitor.getCurrentCallState() == TelephonyManager.CALL_STATE_RINGING
        && (volumeKeyCommands.hasCommand(keyCode, getString(R.string.shortcut_value_answer_call))
            || volumeKeyCommands.hasCommand(keyCode, getString(R.string.shortcut_value_end_call))
            || volumeKeyCommands.hasCommand(keyCode, getString(R.string.shortcut_value_say_caller)));
  }

  private boolean canTakeVolumeKeys(boolean triggerModifierPressed) {
    return canTakeVolumeKeys(triggerModifierPressed, /* duringPhoneCall= */ false);
  }

  /**
   * Returns whether SandFly may keep volume key presses from Android now. {@code duringPhoneCall}
   * allows it while a phone call rings or goes on.
   */
  private boolean canTakeVolumeKeys(boolean triggerModifierPressed, boolean duringPhoneCall) {
    return volumeKeysTakenOffReason(triggerModifierPressed, duringPhoneCall) == null;
  }

  /** Why {@link #canTakeVolumeKeys} is false, or null when it is true. */
  private @Nullable String volumeKeysTakenOffReason(
      boolean triggerModifierPressed, boolean duringPhoneCall) {
    return volumeKeysTakenOffReason(
        triggerModifierPressed, duringPhoneCall, /* whileTouching= */ false);
  }

  /**
   * Why {@link #canTakeVolumeKeys} is false, or null when it is true. {@code whileTouching} leaves
   * out the finger on the screen, for the volume key long presses while touching the screen.
   */
  private @Nullable String volumeKeysTakenOffReason(
      boolean triggerModifierPressed, boolean duringPhoneCall, boolean whileTouching) {
    if (!isServiceActive()) {
      return "service not active";
    }
    // Shortcut Menu starts its safe mode, for a screen reader that stopped working, with three
    // presses of volume up, so its keys go to it as they are.
    if (SHORTCUT_MENU_PACKAGE.contentEquals(AppGestures.appShown())) {
      return "Shortcut Menu shown";
    }
    if (isTouchInteracting && !whileTouching) {
      return "touch interaction";
    }
    if (triggerModifierPressed) {
      return "SandFly key held";
    }
    if (isBrailleImeTouchInteracting()) {
      return "braille keyboard touched";
    }
    if (pipeline.getActorState().getContinuousRead().isActive()) {
      return "continuous reading";
    }
    if (!duringPhoneCall && isPhoneCallActive()) {
      return "phone call, state " + voiceActionMonitor.getCurrentCallState();
    }
    if (!duringPhoneCall && isPhoneCallAudioModeWithoutCallState()) {
      return "phone call audio mode";
    }
    return null;
  }

  /**
   * Whether the audio mode is a phone call's while the call state can't be read, without the phone
   * permission. With the permission, the call state counts instead: some phones keep the mode after
   * a call.
   */
  private boolean isPhoneCallAudioModeWithoutCallState() {
    if (ContextCompat.checkSelfPermission(this, permission.READ_PHONE_STATE)
        == PackageManager.PERMISSION_GRANTED) {
      return false;
    }
    AudioManager audioManager = getSystemService(AudioManager.class);
    return audioManager != null && AudioModes.current(audioManager) == AudioManager.MODE_IN_CALL;
  }

  /**
   * Adjusts the focused slider, moves by the reading control or navigation setting while it moves
   * through text, or moves the cursor a character in the focused text field, with the volume keys,
   * when the setting is on, and returns whether the key was consumed. Volume up moves back and
   * volume down moves on, as swiping up and down does. Volume keys pressed while touching the
   * screen, with the keyboard shortcut modifier, or during continuous reading keep adjusting speech
   * volume. The key up that ends a press which adjusted the slider or moved the cursor is consumed
   * too. A key with a press command is left to volumeKeyCommands, which moves the cursor or adjusts
   * the slider for presses that run no command.
   */
  private boolean adjustSliderWithVolumeKey(KeyEvent keyEvent, boolean triggerModifierPressed) {
    int keyCode = keyEvent.getKeyCode();
    boolean isUp = keyCode == KeyEvent.KEYCODE_VOLUME_UP;
    if (!isUp && keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) {
      return false;
    }
    if (keyEvent.getAction() != KeyEvent.ACTION_DOWN) {
      int use = isUp ? volumeUpKeyUse : volumeDownKeyUse;
      if (isUp) {
        volumeUpKeyUse = VOLUME_KEY_CHANGES_VOLUME;
      } else {
        volumeDownKeyUse = VOLUME_KEY_CHANGES_VOLUME;
      }
      return use != VOLUME_KEY_CHANGES_VOLUME;
    }
    // Holding the key repeats the adjustment, even if focus leaves the slider meanwhile.
    if (keyEvent.getRepeatCount() == 0) {
      int use = VOLUME_KEY_CHANGES_VOLUME;
      boolean canUse =
          (volumeKeysAdjustSliders || volumeKeysMoveCursor || volumeKeysTextNavigation)
              && isServiceActive()
              && !isTouchInteracting
              && !triggerModifierPressed
              && !isBrailleImeTouchInteracting()
              && !pipeline.getActorState().getContinuousRead().isActive()
              && ringerModeAndScreenMonitor != null
              && ringerModeAndScreenMonitor.isInteractive();
      if (canUse
          && volumeKeysAdjustSliders
          && Role.getRole(accessibilityFocusMonitor.getSupportedAdjustableNode())
              == Role.ROLE_SEEK_CONTROL) {
        use = VOLUME_KEY_ADJUSTS_SLIDER;
      } else if (canUse && volumeKeysTextNavigation && isTextReadingControl()) {
        use = VOLUME_KEY_MOVES_BY_READING_CONTROL;
      } else if (canUse && volumeKeysTextNavigation && isTextNavigationSetting()) {
        use = VOLUME_KEY_MOVES_BY_NAVIGATION_SETTING;
      } else if (canUse && volumeKeysMoveCursor) {
        AccessibilityNodeInfoCompat focus =
            accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
        if (focus != null && focus.isEditable()) {
          use = VOLUME_KEY_MOVES_CURSOR;
        }
      }
      int deferred = VOLUME_KEY_CHANGES_VOLUME;
      if (use != VOLUME_KEY_CHANGES_VOLUME
          && volumeKeyCommands != null
          && volumeKeyCommands.hasAnyCommand(keyCode)) {
        // Left to volumeKeyCommands, which counts the presses first so that a long, double or
        // triple press can run its command.
        deferred = use;
        use = VOLUME_KEY_CHANGES_VOLUME;
      }
      if (isUp) {
        volumeUpKeyUse = use;
        volumeUpDeferredUse = deferred;
      } else {
        volumeDownKeyUse = use;
        volumeDownDeferredUse = deferred;
      }
    }
    int use = isUp ? volumeUpKeyUse : volumeDownKeyUse;
    if (use == VOLUME_KEY_CHANGES_VOLUME) {
      return false;
    }
    moveCursorOrAdjustSlider(isUp, use);
    return true;
  }

  /**
   * When volumeKeyCommands didn't keep a press that was left to it, such as during a call, moves
   * the cursor or adjusts the slider at once, as for a key with no press command, and returns
   * whether it did. The repeats and release of the press then go to {@link
   * #adjustSliderWithVolumeKey}.
   */
  private boolean useDeferredVolumeKeyNow(KeyEvent keyEvent) {
    int keyCode = keyEvent.getKeyCode();
    boolean isUp = keyCode == KeyEvent.KEYCODE_VOLUME_UP;
    if ((!isUp && keyCode != KeyEvent.KEYCODE_VOLUME_DOWN)
        || keyEvent.getAction() != KeyEvent.ACTION_DOWN
        || keyEvent.getRepeatCount() != 0) {
      return false;
    }
    int deferred = isUp ? volumeUpDeferredUse : volumeDownDeferredUse;
    if (deferred == VOLUME_KEY_CHANGES_VOLUME) {
      return false;
    }
    if (isUp) {
      volumeUpKeyUse = deferred;
      volumeUpDeferredUse = VOLUME_KEY_CHANGES_VOLUME;
    } else {
      volumeDownKeyUse = deferred;
      volumeDownDeferredUse = VOLUME_KEY_CHANGES_VOLUME;
    }
    moveCursorOrAdjustSlider(isUp, deferred);
    return true;
  }

  /**
   * Whether the reading control moves through text: Characters, Words, Lines, Sentences or
   * Paragraphs, and an item has focus.
   */
  private boolean isTextReadingControl() {
    return VolumeKeyTextMoves.isTextReadingControl(SelectorController.getCurrentSetting(this))
        && accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true)
            != null;
  }

  /**
   * Whether the navigation setting moves through the text of the focused item now: Characters,
   * Words, Lines, Sentences or Paragraphs, chosen on that item, such as with the keyboard.
   */
  private boolean isTextNavigationSetting() {
    DirectionNavigationActor.StateReader navigation =
        pipeline.getActorState().getDirectionNavigation();
    CursorGranularity granularity = navigation.getCurrentGranularity();
    if (granularity == null || !granularity.isMicroGranularity()) {
      return false;
    }
    AccessibilityNodeInfoCompat focus =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ true);
    return focus != null && navigation.getGranularityAt(focus) == granularity;
  }

  /**
   * Moves the cursor by a character, moves by the reading control or navigation setting in text,
   * or adjusts the slider, as a volume key press does.
   */
  private void moveCursorOrAdjustSlider(boolean isUp, int use) {
    if (use == VOLUME_KEY_MOVES_BY_READING_CONTROL
        || use == VOLUME_KEY_MOVES_BY_NAVIGATION_SETTING) {
      if (gestureController != null) {
        int command =
            VolumeKeyTextMoves.command(isUp, use == VOLUME_KEY_MOVES_BY_READING_CONTROL);
        gestureController.performAction(getString(command), Performance.EVENT_ID_UNTRACKED);
      }
      return;
    }
    if (use == VOLUME_KEY_MOVES_CURSOR) {
      pipeline
          .getFeedbackReturner()
          .returnFeedback(
              Performance.EVENT_ID_UNTRACKED,
              Feedback.focusDirection(
                      isUp
                          ? TraversalStrategy.SEARCH_FOCUS_BACKWARD
                          : TraversalStrategy.SEARCH_FOCUS_FORWARD)
                  .setInputMode(InputModeTracker.INPUT_MODE_KEYBOARD)
                  .setGranularity(CursorGranularity.CHARACTER));
      return;
    }
    pipeline
        .getFeedbackReturner()
        .returnFeedback(
            Performance.EVENT_ID_UNTRACKED,
            Feedback.adjustValue(
                isUp ? Feedback.AdjustValue.Action.INCREASE_VALUE
                    : Feedback.AdjustValue.Action.DECREASE_VALUE));
  }

  private int deferredVolumeKeyUse(int keyCode) {
    switch (keyCode) {
      case KeyEvent.KEYCODE_VOLUME_UP:
        return volumeUpDeferredUse;
      case KeyEvent.KEYCODE_VOLUME_DOWN:
        return volumeDownDeferredUse;
      default:
        return VOLUME_KEY_CHANGES_VOLUME;
    }
  }

  private boolean isBrailleImeTouchInteracting() {
    return getBrailleImeForSandFly() != null && getBrailleImeForSandFly().isTouchInteracting();
  }

  /**
   * Ends the touch interaction in progress, for when Android ends it without a {@link
   * AccessibilityEvent#TYPE_TOUCH_INTERACTION_END}: when touch exploration is set up again or the
   * touch is cancelled. Otherwise, until the next touch, the volume keys change speech volume only,
   * their commands and cursor movement stay off, and notifications held for the touch stay held.
   */
  private void forgetTouchInteraction(String reason) {
    if (!isTouchInteracting) {
      return;
    }
    Log.i(TAG, "Touch interaction ended without its event: " + reason);
    isTouchInteracting = false;
    if (processorVolumeStream != null) {
      processorVolumeStream.forgetTouchInteraction();
    }
    NotificationReader.onTouchEnded();
  }

  /** Finds an item in a native list whose scroll moved the old focus off screen. */
  public @Nullable AccessibilityNodeInfoCompat itemInRecentlyScrolledList(
      @TraversalStrategy.SearchDirectionOrUnknown int direction) {
    return accessibilityFocusInterpreter == null
        ? null
        : accessibilityFocusInterpreter.itemInRecentlyScrolledList(direction);
  }

  @Override
  protected boolean onGesture(int gestureId) {
    return handleOnGestureById(Display.DEFAULT_DISPLAY, gestureId);
  }

  @Override
  public boolean onGesture(AccessibilityGestureEvent accessibilityGestureEvent) {
    if (handleOnGestureById(
        accessibilityGestureEvent.getDisplayId(), accessibilityGestureEvent.getGestureId())) {
      pipeline
          .getFeedbackReturner()
          .returnFeedback(
              Performance.EVENT_ID_UNTRACKED, Feedback.saveGesture(accessibilityGestureEvent));
      return true;
    }
    return false;
  }

  /**
   * Sets up Android's touch explorer again, for when it keeps fingers that have lifted and detects
   * no more gestures.
   */
  void resetTouchExplorer(String reason) {
    if (touchExplorerReset != null) {
      touchExplorerReset.reset(reason);
    }
  }

  private void provisionTouchExplore(boolean enabled) {
    requestTouchExploration(enabled);
  }

  @SuppressLint("NewApi")
  private void onGestureDebug(GestureAnalyticsEvent analyticsEvent) {
    if (analyticsEvent.event == EVENT_DOUBLE_TAP_SLOP_OVER_RANGE) {
      if (analyticsEvent instanceof MultiTapAnalyticsEvent) {
        MultiTapAnalyticsEvent multiTapAnalyticsEvent = (MultiTapAnalyticsEvent) analyticsEvent;
        analytics.onGestureDebug(
            EVENT_DOUBLE_TAP_SLOP_OVER_RANGE,
            analyticsEvent.gestureId,
            multiTapAnalyticsEvent.doubleTapSlopOverRange);
      }
    } else if (analyticsEvent.event == EVENT_TAP_TO_TOUCH_EXPLORE) {
      if (analyticsEvent instanceof TapToTouchExploreAnalyticsEvent) {
        TapToTouchExploreAnalyticsEvent tapToTouchExploreAnalyticsEvent =
            (TapToTouchExploreAnalyticsEvent) analyticsEvent;
        analytics.onGestureDebug(
            EVENT_TAP_TO_TOUCH_EXPLORE,
            analyticsEvent.gestureId,
            tapToTouchExploreAnalyticsEvent.savedTimeMs);
      }
    }
  }

  /** Called by {@link TouchInteractionMonitor} when gesture detection started. */
  public void onGestureDetectionStarted() {
    if (processorPhoneticLetters != null) {
      processorPhoneticLetters.cancelPhoneticLetter(EVENT_ID_UNTRACKED);
    }
  }

  /**
   * Called by {@link TouchInteractionMonitor} as the second finger of a one-finger double tap that
   * runs the double-tap command goes down.
   */
  public void onDoubleTapStarted() {
    if (!isServiceActive() || PauseController.isPaused() || gestureController == null) {
      return;
    }
    gestureController.stopSpeechForDoubleTap(EVENT_ID_UNTRACKED);
  }

  private boolean handleOnGestureById(int displayId, int gestureId) {
    if (!isServiceActive() || PauseController.isPaused()) {
      return false;
    }
    // Return before feedback, training, menus and gesture recording. Both callback overloads
    // use this entry point; ignoring an action in GestureController still reports it as handled.
    if (VibrationWatchGestureSettings.shouldReserve(
        prefs, FormFactorUtils.isAndroidWear(), gestureId)) {
      return false;
    }
    Performance perf = Performance.getInstance();
    EventId eventId = perf.onGestureEventReceived(gestureId);
    primesController.startTimer(TimerAction.GESTURE_EVENT);

    switch (gestureId) {
      case GESTURE_FAKED_SPLIT_TYPING -> analytics.onGesture(GESTURE_SPLIT_TAP);
      default -> analytics.onGesture(gestureId);
    }

    if (accessibilityFocusInterpreter != null) {
      // A swipe right after a scroll of web content moves on from the content in view.
      accessibilityFocusInterpreter.finishWebScrollFocus();
    }
    gestureController.onGesture(gestureId, eventId);
    if (FeatureSupport.supportGestureDetection()) {
      TouchInteractionMonitor touchInteractionMonitor =
          displayIdToTouchInteractionMonitors.get(displayId);
      if (gestureId == GESTURE_FAKED_SPLIT_TYPING && touchInteractionMonitor != null) {
        touchInteractionMonitor.requestTouchExploration("handleOnGestureById");
      }
    }

    // Measure latency.
    // Preceding event handling frequently initiates a framework action, which in turn
    // cascades a focus event, which in turn generates feedback.
    perf.onHandlerDone(eventId);
    primesController.stopTimer(TimerAction.GESTURE_EVENT);
    return true;
  }

  /** The gesture settings, or null before the service has connected. */
  public @Nullable GestureShortcutMapping getGestureShortcutMapping() {
    return gestureShortcutMapping;
  }

  /**
   * Runs [text], typed in braille or on a physical keyboard, as a voice command, or says that voice
   * commands aren't available while the screen is locked.
   */
  public void runTypedCommand(String text) {
    if (voiceCommandActor != null && !sayIfVoiceCommandsLocked()) {
      voiceCommandActor.runTypedCommand(text);
    }
  }

  /**
   * Says that voice commands aren't available while the screen is locked, when it is, and returns
   * whether it is.
   */
  public boolean sayIfVoiceCommandsLocked() {
    if (voiceCommandActor == null) {
      return false;
    }
    @Nullable CharSequence menuGesture =
        gestureShortcutMapping != null ? gestureShortcutMapping.nodeMenuShortcut() : null;
    return voiceCommandActor.sayIfScreenLocked(menuGesture != null ? menuGesture.toString() : "");
  }

  public SpeechControllerImpl getSpeechController() {
    if (speechController == null) {
      throw new IllegalStateException("mSpeechController has not been initialized");
    }

    return speechController;
  }

  public FeedbackController getFeedbackController() {
    if (feedbackController == null) {
      throw new IllegalStateException("mFeedbackController has not been initialized");
    }

    return feedbackController;
  }

  /** Announce caller repeats and the Say caller command, or null before SandFly has started. */
  public @Nullable CallerAnnouncer getCallerAnnouncer() {
    return callerAnnouncer;
  }

  /**
   * Handles a call notification received from {@link
   * io.github.aaron_gh.sandfly.screenreader.notificationlist.NotificationListService} while the
   * device is locked and accessibility events only carry a redacted public version.
   */
  public void onCallNotificationFromListener(
      String packageName, Notification notification, boolean allowedByDndFilter) {
    CallNotifications.onNotificationEvent(this, packageName, notification);
    boolean dnd = SettingsUtils.getDoNotDisturbState(this) > 0;
    boolean dndAllowed = NotificationReader.callAllowedDuringDnd(allowedByDndFilter);
    if (callerAnnouncer != null
        && callerAnnouncer.onCallNotificationFromListener(
            packageName, notification, dnd, dndAllowed)) {
      NotificationReader.noteCall(packageName, notification);
    }
  }

  public VoiceActionMonitor getVoiceActionMonitor() {
    if (voiceActionMonitor == null) {
      throw new IllegalStateException("mVoiceActionMonitor has not been initialized");
    }

    return voiceActionMonitor;
  }

  public KeyComboManager getKeyComboManager() {
    return keyComboManager;
  }

  /** Returns the actor that sends AI requests, or null before initialization. */
  public @Nullable GeminiActor getGeminiActor() {
    return geminiActor;
  }

  /** Returns the controller that pauses and resumes Backtalk, or null before initialization. */
  public @Nullable PauseController getPauseController() {
    return pauseController;
  }

  /** Returns the direct touch controller, or null before initialization and after shutdown. */
  public @Nullable DirectTouchController getDirectTouchController() {
    return directTouchController;
  }

  /**
   * Keeps the speech history's record of whether a password field has focus, from {@code event}.
   * After a window change while one may have focus, the focus is read again once the changes
   * settle, as the field may have gone with its window without a focus event. Until then, speech
   * is not recorded.
   */
  private void updatePasswordFocus(AccessibilityEvent event) {
    SpeechHistory.onAccessibilityEvent(event);
    int type = event.getEventType();
    if ((type == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            || type == AccessibilityEvent.TYPE_WINDOWS_CHANGED)
        && SpeechHistory.isPasswordFocused()) {
      passwordFocusHandler.removeCallbacks(readPasswordFocus);
      passwordFocusHandler.postDelayed(readPasswordFocus, PASSWORD_FOCUS_READ_DELAY_MS);
    }
  }

  private final Handler passwordFocusHandler = new Handler(Looper.getMainLooper());

  /** How long window changes have to settle before the focus is read again. */
  private static final long PASSWORD_FOCUS_READ_DELAY_MS = 300;

  private final Runnable readPasswordFocus =
      () -> {
        if (!SpeechHistory.isPasswordFocused()) {
          return;
        }
        SpeechHistory.onFocusRead(
            isPassword(findFocus(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY)),
            isPassword(findFocus(AccessibilityNodeInfo.FOCUS_INPUT)));
      };

  private static boolean isPassword(@Nullable AccessibilityNodeInfo node) {
    return node != null && node.isPassword();
  }

  /** Returns the actor state. */
  public ActorState getActorState() {
    return pipeline.getActorState();
  }

  public SandFlyLabelManager getLabelManager() {
    if (labelManager == null) {
      throw new IllegalStateException("mLabelManager has not been initialized");
    }

    return labelManager;
  }

  public SandFlyAnalyticsImpl getAnalytics() {
    if (analytics == null) {
      throw new IllegalStateException("mAnalytics has not been initialized");
    }

    return analytics;
  }

  @VisibleForTesting
  public ImageCaptioner getImageCaptioner() {
    if (imageCaptioner == null) {
      throw new IllegalArgumentException("imageCaptioner has not been initialized");
    }
    return imageCaptioner;
  }

  /**
   * Obtains the shared instance of TalkBack's {@link TelevisionNavigationController} if the current
   * device is a television. Otherwise returns {@code null}.
   */
  public TelevisionNavigationController getTelevisionNavigationController() {
    return televisionNavigationController;
  }

  @VisibleForTesting
  public TextCursorTracker getTextCursorTracker() {
    return textCursorTracker;
  }

  @VisibleForTesting
  public RingerModeAndScreenMonitor getRingerModeAndScreenMonitor() {
    return ringerModeAndScreenMonitor;
  }

  @VisibleForTesting
  public GlobalVariables getGlobalVariables() {
    return globalVariables;
  }

  /** Says phonetic letters, null before the service is set up. */
  public @Nullable ProcessorPhoneticLetters getProcessorPhoneticLetters() {
    return processorPhoneticLetters;
  }

  /**
   * Returns the controller of the exit watermark, or null before the service is connected. Settings
   * screens can resume in that time, such as when they are opened as Backtalk restarts.
   */
  public @Nullable SandFlyExitController getSandFlyExitController() {
    if (sandFlyExitController == null) {
      if (pipeline == null) {
        return null;
      }
      sandFlyExitController = new SandFlyExitController(this, pipeline.getFeedbackReturner());
    }
    return sandFlyExitController;
  }

  @VisibleForTesting
  IpcClientCallback getIpcClientCallback() {
    return ipcClientCallback;
  }

  /**
   * Registers the dialog to {@link RingerModeAndScreenMonitor} for screen monitor and {@link
   * DeviceConfigurationMonitor} for device orientation..
   */
  public void registerDialog(DialogInterface dialog, boolean hasEditText) {
    if (ringerModeAndScreenMonitor != null) {
      ringerModeAndScreenMonitor.registerDialog(dialog);
    }
    if (deviceConfigurationMonitor != null
        && hasEditText
        && dialog instanceof A11yAlertDialogWrapper) {
      deviceConfigurationMonitor.setDialogWithEditText((A11yAlertDialogWrapper) dialog);
    }
  }

  /**
   * Unregisters the dialog from {@link RingerModeAndScreenMonitor} for screen monitor {@link
   * DeviceConfigurationMonitor} for device orientation.
   */
  public void unregisterDialog(DialogInterface dialog) {
    if (ringerModeAndScreenMonitor != null) {
      ringerModeAndScreenMonitor.unregisterDialog(dialog);
    }
    if (deviceConfigurationMonitor != null) {
      deviceConfigurationMonitor.setDialogWithEditText(null);
    }
  }

  @Override
  public void onInterrupt() {
    if (ringerModeAndScreenMonitor != null) {
      ringerModeAndScreenMonitor.onSystemInterrupt(
          () -> interruptAllFeedback(/* stopTtsSpeechCompletely= */ false));
    } else {
      interruptAllFeedback(/* stopTtsSpeechCompletely= */ false);
    }
  }

  @Override
  public boolean isAudioPlaybackActive() {
    return voiceActionMonitor.isAudioPlaybackActive();
  }

  @Override
  public boolean isMicrophoneActiveAndHeadphoneOff() {
    return voiceActionMonitor.isMicrophoneActiveAndHeadphoneOff();
  }

  @Override
  public boolean isHeldRecordingQuiet() {
    return voiceActionMonitor != null && voiceActionMonitor.isHeldRecordingQuiet();
  }

  @Override
  public boolean isRecordingQuiet() {
    return voiceActionMonitor != null && voiceActionMonitor.isRecordingQuiet();
  }

  @Override
  public boolean isSsbActive() {
    return voiceActionMonitor.isSsbActive();
  }

  @Override
  public boolean isPhoneCallActive() {
    return voiceActionMonitor.isPhoneCallActive();
  }

  @Override
  public void onSpeakingForcedFeedback() {
    voiceActionMonitor.onSpeakingForcedFeedback();
  }

  @VisibleForTesting
  public @Nullable Locale localeByName(String localeName) {
    // TODO - b/388600688: Once TTS configurations are submitted for TALKBACK, we will be able to
    // filter voices by id.
    // Prior to Q1 2025, Talkback and SelectToSpeak shared the same TTS voice policy due to both
    // being in the same package. Q1 2025 onwards, Talkback and SelectToSpeak will have separate
    // TTS voice policies so that the latter can have assistant voices without affecting the former.
    // The code below ensures that logic relying on getVoices is compatible before and after the TTS
    // configuration is submitted.
    @Nullable Set<Voice> sandflyVoices = getSpeechController().getVoices("TALKBACK");

    // Case: tts successfully calls getVoices(ttsid) and no voices found
    if (sandflyVoices != null && sandflyVoices.isEmpty()) {
      @Nullable Set<Voice> s2sVoices = getSpeechController().getVoices("SELECT_TO_SPEAK");
      // Case: tts successfully calls getVoices(ttsid) and no voices found, must not be configured
      // as a tts sub application yet, use original logic
      if (s2sVoices != null && s2sVoices.isEmpty()) {
        sandflyVoices = getSpeechController().getVoices();
      }
    }

    if (localeName == null || sandflyVoices == null) {
      return null;
    }
    Optional<Voice> result =
        sandflyVoices.stream()
            .filter(
                voice -> {
                  Set<String> features = voice.getFeatures();
                  return ((features != null)
                      && !features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
                      && !voice.isNetworkConnectionRequired()
                      && localeName.equals(voice.getLocale().getDisplayName()));
                })
            .findFirst();

    return result.map(Voice::getLocale).orElse(null);
  }

  @Override
  public void onTtsReady() {
    @Nullable String localeName =
        SharedPreferencesUtils.getStringPref(
            prefs, getResources(), R.string.pref_talkback_prefer_locale_key, 0);
    compositor.setUserPreferredLanguage(localeByName(localeName));
    voiceActionMonitor.onTtsReady();
  }

  // Interrupts all Talkback feedback. Stops speech from other apps if stopTtsSpeechCompletely
  // is true.
  public void interruptAllFeedback(boolean stopTtsSpeechCompletely) {
    if (fullScreenReadActor != null) {
      fullScreenReadActor.interrupt();
    }

    if (pipeline != null) {
      pipeline.interruptAllFeedback(stopTtsSpeechCompletely);
    }
  }

  /**
   * Interrupts all SandFly feedback for the pause command, holding low-latency speech mid-word so
   * that the pause carries on from where it stopped.
   */
  public void interruptAllFeedbackHoldingForPause() {
    if (fullScreenReadActor != null) {
      fullScreenReadActor.interrupt();
    }

    if (pipeline != null) {
      pipeline.interruptAllFeedbackHoldingForPause();
    }
  }

  public void interruptFullScreenReadActor() {
    if (fullScreenReadActor != null) {
      fullScreenReadActor.stopContinuousReadingMode();
    }
  }

  /** Continuous copy, null before the service is set up. */
  public @Nullable ContinuousCopy getContinuousCopy() {
    return continuousCopy;
  }

  /** Ends a Continuous copy collection and shows what it collected, as the user's input does. */
  public void stopContinuousCopy() {
    if (continuousCopy != null) {
      continuousCopy.stopByUser();
    }
  }

  /** Ends a Continuous copy collection and drops what it collected. */
  private void cancelContinuousCopy() {
    if (continuousCopy != null) {
      continuousCopy.cancel();
    }
  }

  /**
   * Notes for problem reports what was spoken when the screen turned off, and whether the screen
   * was kept on, as screen off stops speech.
   */
  private void noteScreenOff() {
    @Nullable FeedbackItem item = speechController == null ? null : speechController.getSpokenItem();
    boolean reading = fullScreenReadActor != null && fullScreenReadActor.isActive();
    String keptOn = KeepScreenOn.describe();
    if (item == null) {
      ReportNotes.screenOff.add(ReportNotes.screenOffNote(null, null, 0, 0, reading, keptOn));
      return;
    }
    CharSequence text = item.getAggregateText();
    ReportNotes.screenOff.add(
        ReportNotes.screenOffNote(
            ReportNotes.speechSource(item.getEventId()),
            FeedbackItem.flagsToString(item.getFlags()),
            text == null ? 0 : text.length(),
            System.currentTimeMillis() - item.getCreationTime(),
            reading,
            keptOn));
  }

  @Override
  @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
  public android.accessibilityservice.InputMethod onCreateInputMethod() {
    return AccessibilityTextInput.createInputMethod(this);
  }

  @Override
  protected void onServiceConnected() {
    ExitAfterTurnOff.cancel();
    super.onServiceConnected();
    AccessibilityTextInput.setService(this);
    AccessibilityBrailleKeys.start(this);
    // A report sent after the screen reader is turned off, from a new process, includes its log.
    ProblemReportSender.rememberProcess(this, "screen reader");
    StallLog.start(this);
    // Menus read the settings profiles on the main thread.
    SettingsProfiles.preload(this);
    AppGestures.setFrontAppRefresh(this::updateFrontApp);
    AppGestures.setSystemUiActive(this::isSystemUiActive);
    ItemGestures.setCheck(test -> MacroRunner.check(this, test));
    TraversalTreeCache.startBackgroundBuilds(getPackageName());
    QuickTasks.setTwoFingerSwipesListener(this::onQuickTasksTakeTwoFingerSwipes);
    EventId sandflyOnEventId =
        Performance.getInstance().onHintEventReceived(Performance.HINT_SUB_TYPE_SANDFLY_ON);

    LogUtils.v(TAG, "System bound to service.");
    primesController = new PrimesController();
    primesController.initialize(getApplication());
    primesController.startTimer(TimerAction.START_UP);

    SharedPreferencesUtils.migrateSharedPreferences(this);
    prefs = SharedPreferencesUtils.getSharedPreferences(this);
    // Bindings of removed commands move to the commands that replaced them, before the keyboard
    // shortcuts are loaded.
    RemovedCommands.migrate(prefs);
    DefaultGestureProfiles.add(this, prefs);

    if (FeatureFlagReader.usePeriodAsSeparator(getBaseContext())) {
      CompositorUtils.usePeriodAsSeparator();
    }

    initializeInfrastructure();

    // Configure logs.
    LogUtils.setTagPrefix("talkback: ");
    LogUtils.setParameterCustomizer(
        (object) -> {
          if (object instanceof AccessibilityNodeInfoCompat) {
            return AccessibilityNodeInfoUtils.toStringShort((AccessibilityNodeInfoCompat) object)
                + "    ";
          } else if (object instanceof AccessibilityNodeInfo) {
            return AccessibilityNodeInfoUtils.toStringShort((AccessibilityNodeInfo) object)
                + "    ";
          } else if (object instanceof AccessibilityEvent) {
            return AccessibilityEventUtils.toStringShort((AccessibilityEvent) object) + "    ";
          } else {
            return object;
          }
        });

    // The service must be connected before getFingerprintGestureController() is called, thus we
    // cannot initialize fingerprint gesture detection in onCreate().
    initializeFingerprintGestureCallback();

    resumeInfrastructure();

    // Handle any update actions.
    new SandFlyUpdateHelper(this).checkUpdate();
    Distribution.onServiceConnected(this);
    ReportInbox.startFollowing(this);
    DirectoryInbox.startFollowing(this);
    ShizukuGrants.onServiceConnected(this);
    ScreenElements.attach(this, () -> pipeline == null ? null : pipeline.getFeedbackReturner());
    SpeechHistory.start();
    if (SandflyAi.getFeatures() != null) {
      SandflyAi.getFeatures().onServiceConnected(this);
    }
    NvdaRemote.onServiceConnected(this);
    // Turns Backtalk under its old app ID off, before this one says it is on.
    AppIdHandOver.onServiceConnected(this, this::refreshGestureDetection);

    compositor.handleEvent(Compositor.EVENT_SPOKEN_FEEDBACK_ON, sandflyOnEventId);

    // Hides the screen after announcing that TalkBack is on, so "Screen hidden" is spoken second.
    dimScreenController.resume();

    // If the locked-boot-completed intent was fired before onServiceConnected, we queued it,
    // so now we need to run it.
    if (lockedBootCompletedPending) {
      onLockedBootCompletedInternal();
      lockedBootCompletedPending = false;
    }

    // Someone who used an earlier version gets the new features pages of an update before the
    // tutorial, even if they never finished the tutorial of that version.
    boolean showedNewFeatures =
        !isFirstTimeUser()
            && Settings.Secure.getInt(getContentResolver(), Settings.Global.DEVICE_PROVISIONED, 1)
                != 0
            && !OnboardingInitiator.hasOnboardingForNewFeaturesBeenShown(prefs, this)
            && OnboardingInitiator.showOnboardingIfNecessary(this);
    boolean shouldShowTutorial = !showedNewFeatures && shouldShowTutorial();

    if (shouldShowTutorial) {
      // Ignore Onboarding for the first-time user.
      if (isFirstTimeUser()) {
        OnboardingInitiator.markAllOnboardingAsShown(this);
      }
      if (skipShowingTutorialInLaunching()) {
        // Jump to training finished state if RRO overlays the skip tutorial in launching TalkBack
        // stage.
        ipcClientCallback.onTrainingFinish();
      } else if (prefs.getBoolean(PREF_TUTORIAL_OPENED, false)) {
        // Opened at an earlier start and left without closing it: counts as closed.
        ipcClientCallback.onTrainingFinish();
      } else {
        // The method of requestPhonePermissionIfNeeded, which is triggered after the tutorial is
        // finished, is dependent on hasOnboardingForNewFeaturesBeenShown, so we move it at the rear
        // of markAllOnboardingAsShown.
        if (shouldAskGestureLayout()) {
          // The tutorial teaches the gestures chosen, so it opens after the choice.
          GestureLayout.markAskPending(prefs);
          startFirstRunActivity(
              GestureLayoutActivity.intent(
                  this, TutorialInitiator.createFirstRunTutorialIntent(getApplicationContext())));
        } else {
          startFirstRunActivity(
              TutorialInitiator.createFirstRunTutorialIntent(getApplicationContext()));
        }
      }
    } else {
      if (Settings.Secure.getInt(getContentResolver(), Settings.Global.DEVICE_PROVISIONED, 1)
          != 0) {
        // When the Tutorial is blocked, during the OOBE for instance, we should delay the
        // on-boarding to next TalkBack cycle.
        // Show watermark again if onboarding is not confirmed finished by user.
        if (!OnboardingInitiator.showOnboardingIfNecessary(this)
            && OnboardingInitiator.hasOnboardingForNewFeaturesBeenShown(prefs, this)
            && !prefs.getBoolean(PREF_HAS_ONBOARDING_FINISHED, false)) {
          updateSandFlyExitWatermark();
        }
      }
    }

    if (shouldShowTutorial || FormFactorUtils.isAndroidTv()) {
      setFirstTimeUser(false);
    }

    updateSandFlyEnabledCount();

    // Service gesture detection.
    if (shouldUseSandFlyGestureDetection()) {
      registerGestureDetection();
      setSupportClickableLinks(true);
      if (VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && otherTouchServices == null) {
        otherTouchServices = new OtherTouchServices(this, this::onOtherTouchServiceOff);
        otherTouchServices.start();
      }
    }

    Intent intent = new Intent(INTENT_SANDFLY_ENABLED);
    intent.setPackage(getPackageName());
    sendBroadcast(intent);

    primesController.stopTimer(TimerAction.START_UP);
  }

  protected void setSupportClickableLinks(boolean supportClickableLinks) {
    globalVariables.setSupportClickableLinks(supportClickableLinks);
  }

  /**
   * ReturnsThe current state of the TalkBack service, or {@code INACTIVE} if the service is not
   * initialized.
   */
  public static int getServiceState() {
    final SandFlyService service = getInstance();
    if (service == null) {
      return ServiceStateListener.SERVICE_STATE_INACTIVE;
    }

    return service.serviceState;
  }

  /**
   * Whether the current SandFlyService instance is running and initialized. This method is useful
   * for testing because it can be overridden by mocks.
   */
  public boolean isInstanceActive() {
    return serviceState == ServiceStateListener.SERVICE_STATE_ACTIVE;
  }

  /** Returns{@code true} if TalkBack is running and initialized, {@code false} otherwise. */
  public static boolean isServiceActive() {
    return (getServiceState() == ServiceStateListener.SERVICE_STATE_ACTIVE);
  }

  /** Returns the active TalkBack instance, or {@code null} if not available. */
  /**
   * Shows an equation being explored on the braille display, in Nemeth or UEB as its Math braille
   * code setting says; null for both removes it.
   */
  public void showMathOnBrailleDisplay(@Nullable CharSequence nemeth, @Nullable CharSequence ueb) {
    if (brailleDisplay != null) {
      brailleDisplay.showMath(nemeth, ueb);
    }
  }

  public static @Nullable SandFlyService getInstance() {
    return instance;
  }

  /** Returns whether a braille display is connected and used for typing. */
  public boolean isBrailleDisplayConnected() {
    return brailleDisplay != null && brailleDisplay.isBrailleDisplayConnectedAndNotSuspended();
  }

  /**
   * Notes a Back that one of SandFly's own screens runs, such as its settings showing the screen
   * before in the same window, so that focus returns to the item activated there. Called on the
   * main thread before the screen changes.
   */
  public static void onBackInOwnScreen() {
    SandFlyService service = instance;
    if (service != null && service.focuser != null) {
      service.focuser.onBackInApp();
    }
  }

  /** Ends a Back noted by {@link #onBackInOwnScreen}, given up before it ran. */
  public static void onBackCancelledInOwnScreen() {
    SandFlyService service = instance;
    if (service != null && service.focuser != null) {
      service.focuser.onBackCancelled();
    }
  }

  /**
   * Keeps the volume monitor from announcing a volume change that SandFly made and has spoken
   * itself, such as in its quick settings panel.
   */
  public void ignoreSelfVolumeChange(int streamType) {
    if (volumeMonitor != null) {
      volumeMonitor.ignoreSelfAdjustment(streamType);
    }
    // The change can be reported under another stream that shares the volume.
    markOwnVolumeChange();
  }

  /** Keeps a volume change SandFly is about to make from getting Volume change feedback. */
  public void markOwnVolumeChange() {
    if (volumeChangeFeedback != null) {
      volumeChangeFeedback.noteOwnChange();
    }
  }

  /** Initialize {@link FingerprintGestureCallback} for detecting fingerprint gestures. */
  private void initializeFingerprintGestureCallback() {
    if (fingerprintGestureCallback != null || !FeatureSupport.isFingerprintGestureSupported(this)) {
      return;
    }
    fingerprintGestureCallback =
        new FingerprintGestureCallback() {
          @Override
          public void onGestureDetected(int gesture) {
            if (isServiceActive() && !PauseController.isPaused() && gestureController != null) {
              Performance perf = Performance.getInstance();
              EventId eventId = perf.onFingerprintGestureEventReceived(gesture);

              LogUtils.v(TAG, "Recognized fingerprint gesture %s", gesture);

              // TODO: Update analytics data.
              // TODO: Check if we should dismiss radial menu.
              gestureController.onFingerprintGesture(gesture, eventId);

              // Measure latency.
              // Preceding event handling frequently initiates a framework action, which in turn
              // cascades a focus event, which in turn generates feedback.
              perf.onHandlerDone(eventId);
            }
          }

          @Override
          public void onGestureDetectionAvailabilityChanged(boolean available) {
            LogUtils.v(
                TAG,
                "Fingerprint gesture detection is now "
                    + (available ? "available" : "unavailable")
                    + ".");
          }
        };
  }

  /**
   * Initializes the controllers, managers, and processors. This should only be called once from
   * {@link #onServiceConnected()}.
   */
  private void initializeInfrastructure() {
    ConcurrentNodeQueries.start();
    LanguageTextRecognizer.setMissingModelListener(this::speakMissingTextModel);
    FocusActionRecord.startNodeQueries();
    ScrollEventInterpreter.resetNavigation();
    // TODO: we still need it keep true for TV until TouchExplore and Accessibility focus is
    // not unpaired
    // supportsTouchScreen = packageManager.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN);
    displayMonitor = new DisplayMonitor(this);
    accessibilityEventProcessor = new AccessibilityEventProcessor(this, displayMonitor);
    feedbackController = new FeedbackController(this);
    feedbackController.setSoundHaptics(SoundVibrations.patternIds(this));
    // Play sound announcements are spoken when their sound doesn't play.
    SoundOrSpeech.setPlayable(
        soundId -> feedbackController == null || feedbackController.canPlaySound(soundId));
    // Event sounds that SandFly plays outside the compositor, such as typing and Speech off.
    EventSounds.setPlayer(
        soundId -> {
          if (feedbackController != null && isServiceActive() && !PauseController.isPaused()) {
            feedbackController.playAuditoryWithoutHaptic(soundId, EVENT_ID_UNTRACKED);
          }
        });
    // SandFly's own sounds of device events, such as a notification dismissed, with vibrations.
    EventSounds.setSoundPlayer(
        soundId -> {
          if (feedbackController != null && isServiceActive() && !PauseController.isPaused()) {
            feedbackController.playAuditory(soundId, EVENT_ID_UNTRACKED);
          }
        });
    audioDeviceRouter = new AudioDeviceRouter(this);
    audioDeviceRouter.setSpeechPlaying(
        () -> speechController != null && speechController.isSpeakingOrSpeechQueued());
    audioDeviceRouter.startMonitoring();
    audioDeviceChanges =
        new AudioDeviceChanges(
            this,
            new AudioDeviceChanges.Listener() {
              @Override
              public boolean wantsChanges() {
                return isServiceActive()
                    && !PauseController.isPaused()
                    && (MacroRunner.runsOnAudioDevices(SandFlyService.this)
                        || (scriptHost != null && scriptHost.wantsAudioDevices()));
              }

              @Override
              public void onChanges(List<AudioDeviceChanges.Change> changes) {
                MacroRunner.runOnAudioDevices(SandFlyService.this, changes);
                if (scriptHost != null) {
                  for (AudioDeviceChanges.Change change : changes) {
                    scriptHost.onAudioDevice(
                        change.getName(), change.getKind().getKey(), change.getConnected());
                  }
                }
              }
            });
    audioDeviceChanges.start();
    BluetoothKeepAwake.start(this);
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      accessibilityAudioWatcher = new AccessibilityAudioWatcher(this);
      accessibilityAudioWatcher.start();
    }
    accessibilityAudioVolumeKeys =
        new AccessibilityAudioVolumeKeys(
            this,
            () -> {
              if (FeatureSupport.hasAccessibilityAudioStream(this)) {
                volumeMonitor.onVolumeKeyPressed();
              }
              return Unit.INSTANCE;
            },
            AppGestures::appShown);
    accessibilityAudioVolumeKeys.start();
    speechVolumeKeys = new SpeechVolumeKeys(this);
    speechController =
        new SpeechControllerImpl(
            this,
            this,
            feedbackController,
            FeatureFlagReader.removeUnnecessarySpans(this),
            FeatureFlagReader.catchIndexOutOfBounds(this),
            "TALKBACK",
            FeatureFlagReader.hasLocalCacheCapability(this));
    speechController.setSpeechListener(TypingNotes.speechListener);

    if (FeatureFlagReader.enableAggressiveChunking(this)) {
      FeedbackProcessingUtils.enableAggressiveChunking();
    }
    speechStateMonitor = new SpeechStateMonitor();
    diagnosticOverlayController = new DiagnosticOverlayControllerImpl(this);

    gestureShortcutMapping = new GestureShortcutMapping(this);

    collectionState = new CollectionState();
    earlyFocusSpeech = new EarlyFocusSpeech();
    globalVariables =
        new GlobalVariables(this, inputModeTracker, collectionState, gestureShortcutMapping);

    labelManager =
        FormFactorUtils.isAndroidTv()
            ? new StoragelessLabelManager()
            : new CustomLabelManager(this);
    addEventListener(labelManager);

    ImageCaptionStorage imageCaptionStorage = new ImageCaptionStorage();
    ImageContents imageContents =
        ImageCaptioner.supportsImageCaption(this)
            ? new ImageContents(labelManager, imageCaptionStorage)
            : new ImageContents(labelManager, /* imageCaptionStorage= */ null);

    processorPhoneticLetters = new ProcessorPhoneticLetters(this, globalVariables);
    speechController.setLetterSpeller(processorPhoneticLetters::getPhoneticForSpelling);
    speechController.setSpeechApartFromMedia(
        () -> audioDeviceRouter != null && audioDeviceRouter.isSpeechApartFromMedia());

    compositor =
        new Compositor(
            this,
            /* speechController= */ null,
            imageContents,
            globalVariables,
            processorPhoneticLetters,
            getCompositorFlavor());
    // TODO: Make pipeline run Compositor, which returns speech feedback, no callback.

    analytics =
        new SandFlyAnalyticsImpl(
            this,
            new PeriodicDataProvider() {
              @Override
              public long getSpeechCacheSizeMb() {
                if (speechCacheController == null) {
                  return -1;
                }
                return speechCacheController.getCacheSizeMb();
              }

              @Override
              public long getSpeechCacheWindowCounts() {
                if (speechCacheController == null) {
                  return -1;
                }
                return speechCacheController.getCacheWindowCounts();
              }
            });

    focusFinder = new FocusFinder(this);

    // Construct system-monitors.
    batteryMonitor = new BatteryMonitor(this);
    statusReader = new StatusReader(this, batteryMonitor);
    callStateMonitor = new CallStateMonitor(this);
    // The call's screen comes up under the clipboard history, which would hide it.
    callStateMonitor.addCallStateChangedListener(
        (oldState, newState) -> {
          if (newState == TelephonyManager.CALL_STATE_RINGING
              || newState == TelephonyManager.CALL_STATE_OFFHOOK) {
            ClipboardHistoryOverlay.onCallStarted();
            ScreenGrid.close();
          }
        });
    inputMethodMonitor = new InputMethodMonitor(this);
    audioPlaybackMonitor = new AudioPlaybackMonitor(this);
    @NonNull TouchMonitor touchMonitor = new TouchMonitor();

    // Construct event-interpreters.
    screenStateMonitor = new ScreenStateMonitor(/* service= */ this, inputMethodMonitor);
    FullScreenReadInterpreter fullScreenReadInterpreter = new FullScreenReadInterpreter();
    scrollPositionInterpreter = new ScrollPositionInterpreter();
    ScrollEventInterpreter scrollEventInterpreter =
        new ScrollEventInterpreter(
            audioPlaybackMonitor, touchMonitor, /* supportMultipleAutoScroll= */ true);
    scrollTicks =
        new ScrollTicks(
            feedbackController,
            getResources().getDisplayMetrics().density,
            touchMonitor::getTouchStartTime);
    scrollEventInterpreter.addListener(scrollTicks);
    ManualScrollInterpreter manualScrollInterpreter = new ManualScrollInterpreter();

    // Constructor output-actor-state.
    textCursorTracker = new TextCursorTracker();
    editTextActionHistory = new EditTextActionHistory();
    AccessibilityFocusActionHistory focusHistory = new AccessibilityFocusActionHistory(this);

    // Construct output-actors.
    AutoScrollActor scroller = new AutoScrollActor();
    accessibilityFocusMonitor =
        new AccessibilityFocusMonitor(this, focusFinder, focusHistory.reader);
    AutoScrollInterpreter autoScrollInterpreter = new AutoScrollInterpreter();

    imageCaptioner =
        new ImageCaptioner(
            this, imageCaptionStorage, accessibilityFocusMonitor, analytics, primesController);
    GeminiFunctionUtils.setImageCaptioner(imageCaptioner);
    GeminiFunctionUtils.clearSupportLocaleList();

    // TODO: ScreenState should be passed through pipeline.
    focuser =
        new FocusActor(
            this,
            focusFinder,
            screenStateMonitor.state,
            focusHistory,
            accessibilityFocusMonitor,
            this::shouldUseSandFlyGestureDetection,
            globalVariables);

    userInterface = new UserInterface();
    userInterface.registerListener(focuser);

    inputDeviceMonitor = new InputDeviceMonitor(this);
    UniversalSearchActor universalSearchActor =
        new UniversalSearchActor(
            this, screenStateMonitor.state, focusFinder, labelManager, inputDeviceMonitor);

    autoScrollInterpreter.setUniversalSearchActor(universalSearchActor);

    DirectionNavigationActor directionNavigationActor =
        this.directionNavigationActor =
        new DirectionNavigationActor(
            inputModeTracker,
            globalVariables,
            analytics,
            this,
            focusFinder,
            processorPhoneticLetters,
            accessibilityFocusMonitor,
            screenStateMonitor.state,
            universalSearchActor.state,
            compositor.getTextComposer());
    directionNavigationActorStateReader = directionNavigationActor.state;
    userInterface.registerListener(directionNavigationActor);
    TextEditActor editor =
        new TextEditActor(
            this,
            editTextActionHistory,
            textCursorTracker,
            directionNavigationActorStateReader,
            getSystemService(ClipboardManager.class),
            focusFinder);
    fullScreenReadActor =
        new FullScreenReadActor(
            accessibilityFocusMonitor, this, speechController, screenStateMonitor.state);
    dimScreenController =
        new DimScreenActor(this, universalSearchActor, gestureShortcutMapping, dimScreenNotifier);
    statusReader.setScreenHidden(dimScreenController::isScreenHidden);

    accessibilityFocusInterpreter =
        new AccessibilityFocusInterpreter(
            this, accessibilityFocusMonitor, screenStateMonitor.state, touchMonitor, analytics);
    accessibilityFocusInterpreter.setLiftCancelledFeedback(this::playLiftCancelledFeedback);
    accessibilityFocusInterpreter.setKeyHolder(this::holdFocusedItemDown);

    inputFocusInterpreter =
        new InputFocusInterpreter(accessibilityFocusInterpreter, focusFinder, globalVariables);

    proximitySensorMonitor =
        new ProximitySensorMonitor(
            this,
            isClose -> {
              // Stop feedback if the user is close to proximity sensor.
              if (isClose) {
                interruptAllFeedback(/* stopTtsSpeechCompletely= */ false);
              }
            });

    speechLanguage = new SpeechLanguage();

    DirectionNavigationInterpreter directionNavigationInterpreter =
        new DirectionNavigationInterpreter(this);
    HintEventInterpreter hintEventInterpreter = new HintEventInterpreter(this);
    hintEventInterpreter.setEarlyFocusSpeech(earlyFocusSpeech);

    passThroughModeActor = new PassThroughModeActor(this);
    speechRateAndPitchActor = new SpeechRateAndPitchActor(this);
    ttsLogger = new TtsLogger(analytics, speechRateAndPitchActor.rateState);

    voiceCommandProcessor =
        new VoiceCommandProcessor(this, accessibilityFocusMonitor, selectorController, analytics);
    voiceCommandActor =
        new VoiceCommandActor(
            this,
            voiceCommandProcessor,
            analytics,
            new SpeechRecognizerPerformer(
                this, VoiceCommandActor.TURN_OFF_RECOGNITION_DELAY_MS, true));
    UiChangeEventInterpreter uiChangeEventInterpreter = new UiChangeEventInterpreter();
    addEventListener(uiChangeEventInterpreter);

    userInterface.registerListener(imageCaptioner);
    subtreeChangeEventInterpreter =
        new SubtreeChangeEventInterpreter(screenStateMonitor.state, displayMonitor);

    languageActor = new LanguageActor(this, speechLanguage);

    LocalGemmaRequestPerformer requestPerformer =
        GeminiConfiguration.useAratea(this)
            ? null
            : new LocalGemmaRequestPerformer(this, this::speakOnDeviceAiProblem);
    geminiActor =
        new GeminiActor(
            this,
            analytics,
            primesController,
            requestPerformer == null
                ? new ArateaEndpoint(this, getApplication())
                : new GeminiRestEndpoint(this, BuildConfig.GEMINI_API_KEY, requestPerformer),
            new AiCoreEndpoint(this));
    if (requestPerformer != null) {
      requestPerformer.setStageListener(geminiActor.modelStageListener());
    }

    KeyboardActor keyboardActor = new KeyboardActor(this);

    numberAdjustor = new NumberAdjustor(this, accessibilityFocusMonitor);
    // Construct pipeline.
    pipeline =
        new Pipeline(
            this,
            new Monitors(
                batteryMonitor,
                callStateMonitor,
                touchMonitor,
                speechStateMonitor,
                collectionState,
                earlyFocusSpeech),
            new Interpreters(
                inputFocusInterpreter,
                scrollEventInterpreter,
                manualScrollInterpreter,
                autoScrollInterpreter,
                scrollPositionInterpreter,
                new SelectionEventInterpreter(),
                accessibilityFocusInterpreter,
                fullScreenReadInterpreter,
                new StateChangeEventInterpreter(),
                directionNavigationInterpreter,
                hintEventInterpreter,
                voiceCommandProcessor,
                new PassThroughModeInterpreter(),
                subtreeChangeEventInterpreter,
                new AccessibilityEventIdleInterpreter(),
                uiChangeEventInterpreter,
                FeatureSupport.supportQuickNavigationToHeadsUpNotifications()
                        && FeatureFlagReader.enableQuickNavigationToHunGesture(this)
                    ? new HeadsUpNotificationEventInterpreter(this)
                    : null,
                FeatureFlagReader.enableQuickNavigationToNonmodalAlerts(this)
                    ? new NonmodalAlertEventInterpreter(this)
                    : null),
            new Mappers(this, compositor, focusFinder),
            new Actors(
                this,
                analytics,
                accessibilityFocusMonitor,
                dimScreenController,
                speechController,
                fullScreenReadActor,
                feedbackController,
                scroller,
                focuser,
                new FocusActorForScreenStateChange(
                    this, inputMethodMonitor, focusFinder, primesController),
                new FocusActorForTapAndTouchExploration(),
                directionNavigationActor,
                editor,
                labelManager,
                new NodeActionPerformer(compositor.clickFeedback()),
                new SystemActionPerformer(this),
                languageActor,
                passThroughModeActor,
                new SandFlyUIActor(this),
                speechRateAndPitchActor,
                numberAdjustor,
                new TypoNavigator(this, editor, accessibilityFocusMonitor, textCursorTracker),
                new VolumeAdjustor(this),
                voiceCommandActor,
                new GestureReporter(this, new GestureHistory()),
                keyboardActor,
                imageCaptioner,
                universalSearchActor,
                geminiActor,
                new TouchLatencyAdjustor(this),
                this::requestServiceFlag,
                new BrailleDisplayActor(() -> brailleDisplay),
                inputDeviceMonitor),
            proximitySensorMonitor,
            speechController,
            diagnosticOverlayController,
            compositor,
            userInterface);

    if (FeatureFlagReader.hasLocalCacheCapability(this)) {
      speechCacheController =
          new SpeechCacheController(
              this,
              speechController,
              pipeline.getInterpretationReceiver(),
              DEFAULT_MAX_CACHED_WINDOWS_SIZE,
              DEFAULT_CACHE_SUPPORT_TTS_ENGINE);
      addEventListener(speechCacheController);
    }

    voiceCommandProcessor.setActorState(pipeline.getActorState());
    voiceCommandProcessor.setPipeline(pipeline.getFeedbackReturner());

    continuousCopy =
        new ContinuousCopy(this, accessibilityFocusMonitor, focuser, fullScreenReadActor);
    continuousCopy.setPipeline(pipeline.getFeedbackReturner());
    continuousCopy.setScrollState(pipeline.getActorState().getScrollerState());

    accessibilityEventProcessor.setActorState(pipeline.getActorState());
    accessibilityEventProcessor.setAccessibilityEventIdleListener(pipeline);

    autoScrollInterpreter.setDirectionNavigationActor(directionNavigationActor);

    // TalkBack menu and Reading Controls.
    NodeMenuRuleCreator nodeMenuCreator =
        new NodeMenuRuleCreator(
            pipeline.getFeedbackReturner(),
            pipeline.getActorState(),
            accessibilityFocusMonitor,
            analytics);
    nodeMenuRuleProcessor = new NodeMenuRuleProcessor(this, nodeMenuCreator);
    globalVariables.setNodeMenuProvider(nodeMenuRuleProcessor);

    menuManager =
        new ListMenuManager(
            this,
            pipeline.getFeedbackReturner(),
            pipeline.getActorState(),
            accessibilityFocusMonitor,
            nodeMenuRuleProcessor,
            analytics);
    voiceCommandProcessor.setListMenuManager(menuManager);
    focuser.setMenuManager(menuManager);

    volumeMonitor = new VolumeMonitor(pipeline.getFeedbackReturner(), this, callStateMonitor);
    volumeChangeFeedback = new VolumeChangeFeedback(this);
    volumeMonitor.setVolumeChangeFeedback(volumeChangeFeedback);
    // Audio ducking level lowers and sets back the media volume, which gets no announcement.
    speechController.setBeforeMediaVolumeChange(
        volume -> {
          if (volumeMonitor != null) {
            volumeMonitor.ignoreSelfAdjustment(AudioManager.STREAM_MUSIC, volume);
          }
        });
    speechController.restoreLoweredMediaVolume();
    selectorController =
        new SelectorController(
            this,
            pipeline.getFeedbackReturner(),
            pipeline.getActorState(),
            accessibilityFocusMonitor,
            nodeMenuCreator,
            analytics,
            gestureShortcutMapping,
            compositor.getTextComposer(),
            selectorEventNotifier,
            volumeMonitor,
            collectionState);
    userInterface.registerListener(selectorController);
    voiceCommandProcessor.setSelectorController(selectorController);
    globalVariables.setSelectorController(selectorController);
    universalSearchActor.setSelectorController(selectorController);

    compositor.setSpeaker(pipeline.getSpeaker());

    touchExplorationInterpreter = new TouchExplorationInterpreter(inputModeTracker, this);

    if (FeatureSupport.supportMagnificationController()) {
      processorMagnification =
          new ProcessorMagnification(
              getMagnificationController(),
              globalVariables,
              compositor,
              analytics,
              FeatureSupport.supportWindowMagnification(this));
    }

    // Register AccessibilityEventListeners
    addEventListener(touchExplorationInterpreter);
    addEventListener(directionNavigationInterpreter);
    if (processorMagnification != null) {
      addEventListener(processorMagnification);
    }
    addEventListener(pipeline);
    addEventListener(numberAdjustor);

    touchExplorationInterpreter.addTouchExplorationActionListener(accessibilityFocusInterpreter);
    screenStateMonitor.addScreenStateChangeListener(accessibilityFocusInterpreter);

    screenStateMonitor.addScreenStateChangeListener(inputFocusInterpreter);

    voiceActionMonitor = new VoiceActionMonitor(this, callStateMonitor, speechStateMonitor);
    accessibilityEventProcessor.setVoiceActionMonitor(voiceActionMonitor);
    scrollEventInterpreter.setVoiceActionDelegate(voiceActionMonitor);

    keyEventListeners.add(inputModeTracker);

    keyComboManager =
        new KeyComboManager(
            this,
            pipeline.getFeedbackReturner(),
            pipeline.getActorState(),
            selectorController,
            speechRateAndPitchActor,
            menuManager,
            fullScreenReadActor,
            analytics,
            directionNavigationActorStateReader,
            batteryMonitor,
            screenStateMonitor.state,
            accessibilityFocusMonitor,
            processorPhoneticLetters,
            collectionState,
            gestureShortcutMapping);
    if (FeatureFlagReader.enableSmartBrowseMode(this)) {
      addEventListener(keyComboManager);
    }

    globalVariables.setKeyComboManager(keyComboManager);
    keyboardActor.setKeyComboManager(keyComboManager);

    ringerModeAndScreenMonitor =
        new RingerModeAndScreenMonitor(
            menuManager,
            pipeline.getFeedbackReturner(),
            callStateMonitor,
            displayMonitor,
            statusReader,
            this);
    callStateMonitor.addCallStateChangedListener(
        CallDurationAnnouncer.create(this, pipeline.getFeedbackReturner()));
    callerAnnouncer =
        CallerAnnouncer.create(
            this,
            pipeline.getFeedbackReturner(),
            callStateMonitor::getCurrentCallState,
            () -> speechController != null && speechController.isSpeaking());
    callStateMonitor.addCallStateChangedListener(callerAnnouncer);
    if (speechCacheController != null) {
      ringerModeAndScreenMonitor.addScreenChangedListener(speechCacheController);
    }

    accessibilityEventProcessor.setRingerModeAndScreenMonitor(ringerModeAndScreenMonitor);
    startTouchLock();

    headphoneStateMonitor = new HeadphoneStateMonitor(this);

    processorVolumeStream =
        new ProcessorVolumeStream(pipeline.getActorState(), this, touchInteractingIndicator);
    addEventListener(processorVolumeStream);
    keyEventListeners.add(processorVolumeStream);

    volumeKeyCommands =
        new VolumeKeyCommands(
            this,
            action -> {
              if (gestureController != null) {
                gestureController.performAction(action, EVENT_ID_UNTRACKED);
              }
              return Unit.INSTANCE;
            },
            () -> {
              if (FeatureSupport.hasAccessibilityAudioStream(this)) {
                volumeMonitor.onVolumeKeyPressed();
              }
              return Unit.INSTANCE;
            },
            () ->
                (accessibilityAudioVolumeKeys != null)
                    ? accessibilityAudioVolumeKeys.suggestedStream()
                    : AudioManager.USE_DEFAULT_STREAM_TYPE,
            new VolumeKeyCommands.VolumeChangeReplacement() {
              @Override
              public boolean replaces(int keyCode) {
                return deferredVolumeKeyUse(keyCode) != VOLUME_KEY_CHANGES_VOLUME;
              }

              @Override
              public void replace(int keyCode) {
                int use = deferredVolumeKeyUse(keyCode);
                if (use != VOLUME_KEY_CHANGES_VOLUME) {
                  moveCursorOrAdjustSlider(keyCode == KeyEvent.KEYCODE_VOLUME_UP, use);
                }
              }
            },
            () ->
                (voiceActionMonitor != null
                        && voiceActionMonitor.getCurrentCallState()
                            == TelephonyManager.CALL_STATE_OFFHOOK)
                    || isPhoneCallAudioModeWithoutCallState(),
            keyCode -> speechVolumeKeys != null && speechVolumeKeys.adjust(keyCode),
            () -> isTouchInteracting && isServiceActive(),
            keyCode -> {
              if (processorVolumeStream != null) {
                processorVolumeStream.onPressKeptForCommand(keyCode);
              }
              return Unit.INSTANCE;
            },
            () -> {
              // The finger held on the screen for the press activates and types nothing on lift.
              if (accessibilityFocusInterpreter != null) {
                accessibilityFocusInterpreter.dropLiftActivation();
              }
              return Unit.INSTANCE;
            });
    // The proximity sensor turns the display off during a call while the device stays interactive,
    // so no screen off follows. A touch in progress is cancelled then, also with no
    // TYPE_TOUCH_INTERACTION_END, and the volume keys would go on changing the speech volume in
    // place of the call volume until the next touch.
    displayMonitor.addDisplayStateChangedListener(
        displayOn -> {
          if (displayOn || !isTouchInteracting) {
            return;
          }
          forgetTouchInteraction("display off");
          resetTouchExplorer("display off during a touch");
        });
    ringerModeAndScreenMonitor.addScreenChangedListener(
        (isInteractive, eventId) -> {
          if (!isInteractive) {
            // Before anything stops speech; the queues are cleared after the listeners.
            noteScreenOff();
            boolean touching = isTouchInteracting;
            // Android cancels the touch, which ends with no TYPE_TOUCH_INTERACTION_END.
            forgetTouchInteraction("screen off");
            if (touching) {
              // Android's touch explorer doesn't get that cancel, and keeps the fingers as down.
              resetTouchExplorer("screen off during a touch");
            }
          }
          if (volumeKeyCommands != null) {
            if (!isInteractive) {
              volumeKeyCommands.onScreenOff();
            }
            volumeKeyCommands.refreshScreenOffKeys();
          }
          if (!isInteractive && accessibilityAudioVolumeKeys != null) {
            accessibilityAudioVolumeKeys.onScreenOff();
          }
          if (!isInteractive && appSwitcherKeys != null) {
            appSwitcherKeys.reset();
          }
          if (!isInteractive && keyboardAppSearch != null) {
            keyboardAppSearch.dismiss();
          }
          if (!isInteractive && pauseController != null) {
            pauseController.onScreenOff();
          }
          if (!isInteractive) {
            cancelContinuousCopy();
          }
          if (isInteractive) {
            // Before the screen state, so the window isn't shown on the lock screen at all.
            KeepScreenOn.setLocked(ScreenMonitor.isDeviceLocked(this));
          }
          KeepScreenOn.setScreenOn(isInteractive);
        });
    ringerModeAndScreenMonitor.addDeviceUnlockedListener(() -> KeepScreenOn.setLocked(false));
    PowerManager powerManager = getSystemService(PowerManager.class);
    KeepScreenOn.attach(
        new KeepScreenOnWindow(this),
        powerManager == null || powerManager.isInteractive(),
        ScreenMonitor.isDeviceLocked(this));
    splitScreen = new SplitScreen(this);
    appSwitcherKeys =
        new AppSwitcherKeys(
            this,
            pipeline.getFeedbackReturner(),
            () ->
                keyComboManager != null
                    && keyComboManager.getSandFlyKey() == SandFlyKey.ALT,
            () -> keyComboManager != null && keyComboManager.isPassingKeysToAndroid());
    keyboardAppSearch =
        new KeyboardAppSearch(
            this,
            pipeline.getFeedbackReturner(),
            event -> {
              if (keyComboManager == null) {
                return false;
              }
              // The key events taken don't reach the key combo manager, which tracks this key.
              keyComboManager.trackSandFlyKey(event);
              @Nullable SandFlyKey sandFlyKey = keyComboManager.getSandFlyKey();
              return (sandFlyKey != null && sandFlyKey.isKey(event))
                  || keyComboManager.isSandFlyKeyPressed(event);
            },
            this::runTypedCommand);

    accelerometerGestures =
        new AccelerometerGestures(
            this,
            key -> {
              if (gestureController != null
                  && isServiceActive()
                  && !PauseController.isPaused()) {
                gestureController.onAccelerometerGesture(key, EVENT_ID_UNTRACKED);
              }
              return Unit.INSTANCE;
            });
    addEventListener(accelerometerGestures);
    Scripts.setBindingsListener(accelerometerGestures::onScriptBindingsChanged);
    GestureTrainerHooks.setListenerChanged(accelerometerGestures::onGestureCaptureChanged);
    if (recognitionModelKeeper != null) {
      recognitionModelKeeper.stop();
    }
    recognitionModelKeeper = new RecognitionModelKeeper(this);
    recognitionModelKeeper.start();
    ringerModeAndScreenMonitor.addScreenChangedListener(
        (isInteractive, eventId) -> {
          if (accelerometerGestures != null) {
            accelerometerGestures.onScreenChanged(isInteractive);
          }
        });

    HomeScreenPages.startWatchingPackages(this);
    gestureController =
        new GestureController(
            this,
            pipeline.getFeedbackReturner(),
            pipeline.getActorState(),
            menuManager,
            selectorController,
            accessibilityFocusMonitor,
            accessibilityFocusInterpreter,
            gestureShortcutMapping,
            analytics,
            volumeMonitor,
            batteryMonitor,
            statusReader,
            speechRateAndPitchActor,
            speechController,
            screenStateMonitor.state,
            processorPhoneticLetters);

    TextTraversalTracker textTraversalTracker = new TextTraversalTracker();
    addEventListener(textTraversalTracker);
    gestureController.setPositionSources(scrollEventInterpreter, textTraversalTracker);

    keyComboManager.setCommandPerformer(gestureController::performAction);

    pauseController =
        new PauseController(
            this,
            pipeline.getFeedbackReturner(),
            keyComboManager,
            new PauseController.Host() {
              @Override
              public void stopForPause() {
                if (menuManager != null) {
                  menuManager.dismissAll();
                }
                ClipboardHistoryOverlay.close();
                ScreenGrid.close();
                if (keyboardAppSearch != null) {
                  keyboardAppSearch.dismiss();
                }
                interruptFullScreenReadActor();
                cancelContinuousCopy();
                clearQueues();
              }

              @Override
              public void onPausedChanged(boolean paused) {
                onPauseChanged(paused);
              }

              @Override
              public void onResumeAnnounced() {
                // Hidden again after "resumed", so "Screen hidden" is spoken second.
                dimScreenController.resumeAfterPause();
              }
            });

    startScripts();

    audioPlaybackMonitor = new AudioPlaybackMonitor(this);

    // Add event processors. These will process incoming AccessibilityEvents
    // in the order they are added.
    // The option that the arrow keys select in a page's combobox, which Chromium sends no event for.
    BrowseBuffers.setActiveOptionListener(
        text -> {
          if (pipeline != null) {
            pipeline
                .getFeedbackReturner()
                .returnFeedback(
                    EVENT_ID_UNTRACKED,
                    Feedback.speech(
                        text,
                        SpeakOptions.create()
                            .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT)
                            .setFlags(FeedbackItem.FLAG_FORCE_FEEDBACK)));
          }
        });
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      BrowseBuffers.setCacheClearer(node -> clearCachedSubtree(node.unwrap()));
    }
    // A braille display's pages of a web page go by the browse buffer's items.
    PageItems.setSource(
        new PageItems.Source() {
          @Override
          public boolean handles(AccessibilityNodeInfoCompat node) {
            return BrowseBuffers.hasWholeBuffer(node);
          }

          @Override
          public @Nullable AccessibilityNodeInfoCompat step(
              AccessibilityNodeInfoCompat node, boolean forward) {
            return BrowseBuffers.step(node, forward);
          }
        });
    eventFilter =
        new EventFilter(this, compositor, touchMonitor, globalVariables, earlyFocusSpeech);
    eventFilter.setCallerAnnouncer(callerAnnouncer);
    eventFilter.setEarlyFocusHintListener(hintEventInterpreter);
    focuser.setFocusSetListener(
        new FocusManagerInternal.FocusSetListener() {
          @Override
          public boolean beforeAccessibilityFocusSet(
              AccessibilityNodeInfoCompat node,
              FocusActionInfo info,
              @Nullable EventId eventId,
              long actionTime) {
            return eventFilter.speakBeforeFocusSet(node, info, eventId, continuousReading());
          }

          @Override
          public void onAccessibilityFocusSet(
              AccessibilityNodeInfoCompat node,
              FocusActionInfo info,
              @Nullable EventId eventId,
              long actionTime) {
            eventFilter.onAccessibilityFocusSet(
                node, info, eventId, actionTime, continuousReading());
          }

          @Override
          public void onAccessibilityFocusNotSet(AccessibilityNodeInfoCompat node) {
            eventFilter.onAccessibilityFocusNotSet(node);
          }

          private boolean continuousReading() {
            return fullScreenReadActor != null && fullScreenReadActor.isActive();
          }
        });
    eventFilter.setTargetPredictor(directionNavigationActor::predictTarget);
    ScrollAhead.setOnNextItemShown(eventFilter::prepareSwipeTargetsNow);
    eventFilter.setLastDirection(directionNavigationActor::lastLogicalDirection);
    eventFilter.setFingerDownSupplier(
        () ->
            FeatureSupport.supportGestureDetection()
                ? TouchInteractionMonitor.isFingerDown()
                : touchMonitor.isUserTouchingScreen());
    eventFilter.setVoiceActionDelegate(voiceActionMonitor);
    eventFilter.setAccessibilityFocusEventInterpreter(accessibilityFocusInterpreter);
    ActorStateProvider actorStateProvider =
        new ActorStateProvider() {
          @Override
          public boolean resettingNodeCursor() {
            return globalVariables.resettingNodeCursor();
          }

          @Override
          public @Nullable ScrollActionRecord scrollState() {
            return pipeline.getActorState().getScrollerState().get();
          }

          @Override
          public @NonNull SelectionStateReader selectionState() {
            return directionNavigationActor.state;
          }

          @Override
          public EditTextActionHistory.@NonNull Provider editHistory() {
            return editTextActionHistory.provider;
          }
        };
    final TextEventHistory textEventHistory = new TextEventHistory();
    final TextEventFilter textEventFilter =
        new TextEventFilter(this, textCursorTracker, textEventHistory);
    // The handwriting keyboard echoes what it types itself, as its keyboard echo setting says.
    textEventFilter.setEchoSuppressor(eventTime -> HandwritingKeyboardHost.isTyping());
    // So does a keyboard that speaks through SandFly and says so.
    textEventFilter.setOnScreenKeyboardEchoSuppressor(() -> KeyboardSpeech.isTypingSpoken(this));
    // The braille keyboard says the characters it types before the app reports them.
    textEventFilter.setBrailleKeyboardSpokenTyping(brailleKeyboardSpokenTyping);
    // Dictation that speaks the text it types.
    // And edits that say what they changed, such as text typed by voice.
    textEventFilter.setTextChangeSuppressor(
        eventTime ->
            SandflyDictation.typedSpokenText(eventTime)
                || editTextActionHistory.hasSpokenEditAtTime(eventTime)
                // Braille input of the SandFly keyboard, which says the cells and words typed.
                || SandFlyKeyboardHost.isBrailleEdit(eventTime));
    // The SandFly keyboard, which says the characters of a password field with Speak password
    // characters on.
    textEventFilter.setPasswordCharacterSuppressor(SandFlyKeyboardHost::speaksPasswordCharacters);
    // The SandFly keyboard's corrections and word suggestions, which it says.
    textEventFilter.setKeyboardEditSuppressor(SandFlyKeyboardHost::isKeyboardEdit);
    // The SandFly keyboard's suggestion said right after the keyboard echo of a key.
    textEventFilter.setTextChangeHandledListener(SandFlyKeyboardHost::onTextChangeHandled);
    // Moves by character, word and paragraph through text that the app moves through are spoken
    // before the app makes them, and the app's events for them are then not spoken again.
    textEventFilter.setSpokenMoveFilter(directionNavigationActor::isTextMoveSpokenFirst);
    directionNavigationActor.setTextMoveSpeaker(
        new FrameworkTextMoves.Speaker() {
          @Override
          public boolean canSpeak() {
            return !textEventFilter.isVoiceRecognitionActive();
          }

          @Override
          public void speak(
              AccessibilityEvent event,
              AccessibilityNodeInfoCompat node,
              TextEventInterpretation interpretation,
              @Nullable EventId eventId) {
            eventFilter.speakTextEvent(event, node, interpretation, eventId);
          }

          @Override
          public void stop() {
            if (speechController != null) {
              speechController.stopUtteranceGroup(
                  SpeechController.UTTERANCE_GROUP_TEXT_SELECTION);
            }
          }
        });
    // Text changes after typing from Gboard's popup of alternative characters, for problem reports.
    textEventFilter.addListener(
        interpretation -> GboardPopupNotes.onTextEventKept(interpretation.event));
    SandFlyKeyboardHost.setSuggestionStopper(
        () -> {
          if (speechController != null) {
            speechController.stopUtteranceGroup(
                SpeechController.UTTERANCE_GROUP_KEYBOARD_SUGGESTIONS);
          }
          return kotlin.Unit.INSTANCE;
        });
    textEventFilter.setBrailleInputReader(
        () -> {
          switch (BrailleIme.accessibilityTypingInput(SystemClock.uptimeMillis())) {
            case BrailleIme.TYPING_FROM_SCREEN -> {
              return TypingInput.BRAILLE_KEYBOARD;
            }
            case BrailleIme.TYPING_FROM_DISPLAY -> {
              return TypingInput.BRAILLE_DISPLAY;
            }
            default -> {}
          }
          BrailleImeForSandFly brailleIme = getBrailleImeForSandFly();
          if (brailleIme == null) {
            return null;
          }
          return switch (brailleIme.getBrailleTyping()) {
            case ON_SCREEN -> TypingInput.BRAILLE_KEYBOARD;
            case BRAILLE_DISPLAY -> TypingInput.BRAILLE_DISPLAY;
            case NONE -> null;
          };
        });
    textEventInterpreter =
        new TextEventInterpreter(
            this,
            textCursorTracker,
            inputModeTracker,
            textEventHistory,
            actorStateProvider,
            voiceActionMonitor,
            /* voiceDictationDelegate= */ null,
            textEventFilter,
            FeatureFlagReader.cacheAndDropFrequentEvents(this),
            FeatureFlagReader.readLineWhenMoveToAdjacentLineByUpDownKey(this));
    textEventInterpreter.setMoveEventObserver(TextMoveNotes.observer);
    textEventInterpreter.setTextChangeObserver(TypingNotes.observer);
    // Event-interpreters are chained: textEventInterpreter -> hintEventInterpreter
    textEventInterpreter.addListener(hintEventInterpreter);
    hintEventInterpreter.setTypoHintOn(globalVariables::isTypoHintOn);
    processorEventQueue = new ProcessorEventQueue(eventFilter, textEventInterpreter);

    addEventListener(processorEventQueue);
    addEventListener(processorPhoneticLetters);
    addEventListener(new ProcessorEmojiTraversal(this, pipeline.getFeedbackReturner()));
    addEventListener(new EventSoundsMonitor(this));
    listReader = new ListReader(this, pipeline.getFeedbackReturner());
    addEventListener(listReader);
    itemMonitor = new ItemMonitor(this, pipeline.getFeedbackReturner());
    addEventListener(itemMonitor);

    // Create window event interpreter and announcer.
    windowEventInterpreter = new WindowEventInterpreter(this, displayMonitor);
    processorScreen =
        new ScreenFeedbackManager(
            this,
            windowEventInterpreter,
            compositor.getTextComposer(),
            focusFinder,
            gestureShortcutMapping,
            pipeline.getFeedbackReturner());
    globalVariables.setWindowsDelegate(windowEventInterpreter);
    screenStateMonitor.setWindowsDelegate(windowEventInterpreter);
    addEventListener(processorScreen);

    // Monitor window transition status by registering listeners.
    if (windowEventInterpreter != null) {
      windowEventInterpreter.addListener(menuManager);
      windowEventInterpreter.addListener(screenStateMonitor);
      windowEventInterpreter.addListener(uiChangeEventInterpreter);
      windowEventInterpreter.addListener(imageCaptioner);
      keyboardWindowSounds =
          new KeyboardWindowSounds(
              this,
              soundResId -> {
                pipeline
                    .getFeedbackReturner()
                    .returnFeedback(EVENT_ID_UNTRACKED, Feedback.sound(soundResId));
                return Unit.INSTANCE;
              },
              () ->
                  isServiceActive()
                      && !PauseController.isPaused()
                      && SoundOrSpeech.KEYBOARD_SHOWN_HIDDEN.playsSound(prefs));
      windowEventInterpreter.addListener(keyboardWindowSounds);
      keyboardHoverWindows = new KeyboardHover.WindowHandler(this);
      windowEventInterpreter.addListener(keyboardHoverWindows);
      directTouchController =
          new DirectTouchController(
              this, prefs, pipeline.getFeedbackReturner(), windowEventInterpreter);
      directTouchController.setOnTouchesDirectChanged(this::updateLiftCancelStrip);
      windowEventInterpreter.addListener(directTouchController);
      ringerModeAndScreenMonitor.addScreenChangedListener(directTouchController);
      displayMonitor.addDisplayStateChangedListener(directTouchController);
    }
    if (windowEventInterpreter != null) {
      keyboardInputController =
          new KeyboardInputController(
              this, prefs, pipeline.getFeedbackReturner(), windowEventInterpreter);
      windowEventInterpreter.addListener(keyboardInputController);
      ringerModeAndScreenMonitor.addScreenChangedListener(keyboardInputController);
      KeyboardInputController controller = keyboardInputController;
      ringerModeAndScreenMonitor.addDeviceUnlockedListener(controller::onDeviceUnlocked);
    }
    if (AndroidGestureNavigation.isSupported()) {
      androidGestureNavigation =
          new AndroidGestureNavigation.RegionUpdater(
              this,
              prefs,
              region -> {
                pipeline
                    .getFeedbackReturner()
                    .returnFeedback(
                        EVENT_ID_UNTRACKED,
                        Feedback.passThroughMode(
                            Feedback.PassThroughMode.Action.SYSTEM_NAVIGATION_REGION, region));
                return Unit.INSTANCE;
              });
      androidGestureNavigation.start();
    }

    StuckTouchController.TouchExploration touchExploration =
        new StuckTouchController.TouchExploration() {
          @Override
          public boolean isOn() {
            return Boolean.TRUE.equals(isTouchExplorationEnabled());
          }

          @Override
          public void turnOff() {
            requestTouchExploration(false);
          }

          @Override
          public void restore() {
            applyTouchExplorationPreference();
          }
        };
    stuckTouchController =
        new StuckTouchController(
            this, prefs, pipeline.getFeedbackReturner(), touchExploration);
    touchExplorerReset = new TouchExplorerReset(this, touchExploration);

    universalSearchManager =
        new UniversalSearchManager(
            pipeline.getFeedbackReturner(), ringerModeAndScreenMonitor, windowEventInterpreter);

    keyEventListeners.add(keyComboManager);
    serviceStateListeners.add(keyComboManager);

    deviceConfigurationMonitor = new DeviceConfigurationMonitor(compositor, this);
    deviceConfigurationMonitor.addConfigurationChangedListener(dimScreenController);
    deviceConfigurationMonitor.setMenuManager(menuManager);

    KeyboardLockMonitor keyboardLockMonitor = new KeyboardLockMonitor(compositor);
    keyEventListeners.add(keyboardLockMonitor);

    ipcClientCallback = new IpcClientCallbackImpl(this);

    sandFlyExitController = new SandFlyExitController(this, pipeline.getFeedbackReturner());
    if (!hasTrainingFinishedByUser()
        || !OnboardingInitiator.hasOnboardingForNewFeaturesBeenShown(prefs, this)) {
      if (FeatureFlagReader.allowAutomaticTurnOff(this)) {
        sandFlyExitController.setActorState(pipeline.getActorState());
        sandFlyExitController.setTrainingState(ipcClientCallback);
        ringerModeAndScreenMonitor.addScreenChangedListener(sandFlyExitController);
      }
    }

    SpellChecker.setEnabled(FeatureFlagReader.supportActiveSpellCheck(this));

    if (Build.VERSION.SDK_INT >= TelevisionNavigationController.MIN_API_LEVEL
        && FormFactorUtils.isAndroidTv()) {
      televisionNavigationController =
          new TelevisionNavigationController(
              /* service= */ this,
              accessibilityFocusMonitor,
              inputMethodMonitor,
              primesController,
              menuManager,
              pipeline.getFeedbackReturner(),
              TvNavigation.useHandlerThread(/* context= */ this));
      keyEventListeners.add(televisionNavigationController);
      televisionDPadManager = new TelevisionDPadManager(televisionNavigationController, this);
      addEventListener(televisionDPadManager);
      onTelevisionNavigationControllerInitialized(televisionNavigationController);
    }

    ScreenReaderActionPerformer screenReaderActionPerformer =
        new BrailleHelper(
            this,
            pipeline.getFeedbackReturner(),
            pipeline.getActorState(),
            menuManager,
            selectorController,
            focusFinder);

    SandFlyForBrailleCommon sandFlyForBrailleCommon =
        new SandFlyForBrailleCommonImpl(
            this, pipeline.getFeedbackReturner(), brailleKeyboardSpokenTyping);

    brailleDisplay =
        new BrailleDisplay(
            this,
            new SandFlyForBrailleDisplayImpl(
                this,
                pipeline.getFeedbackReturner(),
                screenReaderActionPerformer,
                speechController),
            sandFlyForBrailleCommon,
            this::getBrailleImeForBrailleDisplay);

    HandwritingKeyboardHost.setFeedback(pipeline.getFeedbackReturner());
    SandFlyKeyboardHost.setFeedback(pipeline.getFeedbackReturner());
    TutorialHooks.setFeedback(pipeline.getFeedbackReturner());
    sandFlyForBrailleIme =
        new SandFlyForBrailleImeImpl(
            this,
            pipeline.getFeedbackReturner(),
            dimScreenController,
            proximitySensorMonitor,
            new SandFlyPrivateMethodProvider() {
              @Override
              public void requestTouchExploration(boolean enabled) {
                // TouchInteractionMonitor implements a callback from Android 13, so it cannot even
                // be loaded before then. Getting it before the check crashed the braille keyboard
                // on older Android, as it turns off touch exploration when it opens.
                if (FeatureSupport.supportGestureDetection()) {
                  TouchInteractionMonitor touchInteractionMonitor =
                      displayIdToTouchInteractionMonitors.get(Display.DEFAULT_DISPLAY);
                  if (touchInteractionMonitor != null) {
                    touchInteractionMonitor.requestA11yTouchExploreState(enabled);
                    return;
                  }
                }
                getInstance().requestTouchExploration(enabled);
              }

              @Override
              public GlobalVariables getGlobalVariables() {
                return globalVariables;
              }
            },
            screenReaderActionPerformer,
            selectorController);
    brailleImeForSandFlyProvider = sandFlyForBrailleIme.getBrailleImeForSandFlyProvider();

    BrailleIme.initialize(this, sandFlyForBrailleIme, sandFlyForBrailleCommon, brailleDisplay);
    speechController.getFailoverTts().addListener(ttsLogger);
    analytics.onSandFlyServiceStarted();
    if (FeatureFlagReader.logEventBasedLatency(getBaseContext())) {
      eventLatencyLogger = new EventLatencyLogger(primesController, getApplicationContext(), prefs);
    }

    onSandFlyInitialized(pipeline);
    SandFlyServiceStateNotifier.getInstance().notifySandFlyServiceStateChanged(true);
  }

  /** Called after the initialization is done. */
  protected void onSandFlyInitialized(Pipeline pipeline) {}

  /** Callback that is invoked after a {@link TelevisionNavigationController} has been set up. */
  protected void onTelevisionNavigationControllerInitialized(
      TelevisionNavigationController televisionNavigationController) {}

  @VisibleForTesting
  public WindowEventInterpreter getWindowEventInterpreter() {
    return windowEventInterpreter;
  }

  private final TouchInteractingIndicator touchInteractingIndicator =
      new TouchInteractingIndicator() {
        @Override
        public boolean isTouchInteracting() {
          return isBrailleImeTouchInteracting();
        }
      };

  private final SelectorController.SelectorEventNotifier selectorEventNotifier =
      new SelectorEventNotifier() {
        @Override
        public void onSelectorSettingAnnounced(CharSequence message) {
          if (brailleDisplay != null) {
            brailleDisplay.onReadingControlSettingsChanged(message);
          }
        }

        @Override
        public void onSelectorGranularityAdjusted() {
          if (brailleDisplay != null) {
            brailleDisplay.onReadingControlValueChanged();
          }
        }
      };

  private final DimScreenNotifier dimScreenNotifier =
      new DimScreenNotifier() {
        @Override
        public void onScreenDim() {
          if (getBrailleImeForSandFly() != null) {
            getBrailleImeForSandFly().onScreenDim();
          }
        }

        @Override
        public void onScreenBright() {
          if (getBrailleImeForSandFly() != null) {
            getBrailleImeForSandFly().onScreenBright();
          }
        }
      };

  /**
   * Where braille typed on a braille display goes: the braille keyboard while it is open, else the
   * focused field through SandFly's own input connection (Android 13+).
   */
  @Nullable
  private BrailleImeForBrailleDisplay getBrailleImeForBrailleDisplay() {
    BrailleImeForSandFly brailleIme = getBrailleImeForSandFly();
    BrailleImeForBrailleDisplay keyboard =
        brailleIme == null ? null : brailleIme.getBrailleImeForBrailleDisplay();
    if (keyboard != null && keyboard.isBrailleKeyboardActivated()) {
      return keyboard;
    }
    BrailleImeForBrailleDisplay typing = BrailleIme.accessibilityTypingForBrailleDisplay();
    if (typing != null && typing.isBrailleKeyboardActivated()) {
      return typing;
    }
    return keyboard;
  }

  private BrailleImeForSandFly getBrailleImeForSandFly() {
    return brailleImeForSandFlyProvider.getBrailleImeForSandFly();
  }

  private boolean isBrailleKeyboardActivated() {
    return getBrailleImeForSandFly() == null
        ? false
        : getBrailleImeForSandFly().isBrailleKeyboardActivated();
  }

  /**
   * Focuses the next item on the screen whose text contains {@code text}, or the previous one when
   * {@code forward} is false. With {@code wrap}, a forward search that finds nothing after the
   * focused item starts again from the top and runs {@code onWrap} before focusing what it finds.
   * Returns whether an item was focused.
   */
  public boolean findText(String text, boolean forward, boolean wrap, Runnable onWrap) {
    DirectionNavigationActor navigator = directionNavigationActor;
    String trimmed = text.trim();
    if (navigator == null || trimmed.isEmpty()) {
      return false;
    }
    Filter<AccessibilityNodeInfoCompat> filter =
        SearchScreenNodeStrategy.textFilter(trimmed, labelManager);
    if (navigator.searchAndFocus(/* startAtRoot= */ false, forward, null, filter)) {
      return true;
    }
    return wrap
        && forward
        && navigator.searchAndFocus(/* startAtRoot= */ true, /* forward= */ true, onWrap, filter);
  }

  /**
   * Focuses the next item on the screen whose text starts with {@code codePoint}, ignoring case and
   * accents, or the previous one when {@code forward} is false. With {@code wrap}, a search that
   * finds nothing goes on from the other end of the screen. Returns whether an item was focused.
   */
  public boolean focusItemStartingWith(int codePoint, boolean forward, boolean wrap) {
    DirectionNavigationActor navigator = directionNavigationActor;
    if (navigator == null) {
      return false;
    }
    Filter<AccessibilityNodeInfoCompat> filter = FastSearch.itemFilter(codePoint, labelManager);
    if (navigator.searchAndFocus(/* startAtRoot= */ false, forward, null, filter)) {
      return true;
    }
    return wrap && navigator.searchAndFocus(/* startAtRoot= */ true, forward, null, filter);
  }

  /** Whether the on-screen braille keyboard is shown. */
  public boolean isBrailleKeyboardShown() {
    return isBrailleKeyboardActivated();
  }

  /** Whether the braille keyboard takes touches on the screen, not typing from a display. */
  public boolean isOnScreenBrailleKeyboardShown() {
    BrailleImeForSandFly brailleIme = getBrailleImeForSandFly();
    return brailleIme != null
        && brailleIme.getBrailleTyping() == BrailleImeForSandFly.BrailleTyping.ON_SCREEN;
  }

  /** Runs Dictate from the braille keyboard. Does nothing while SandFly is off. */
  public void dictateFromBrailleKeyboard() {
    if (gestureController != null) {
      gestureController.dictateFromBrailleKeyboard();
    }
  }

  /**
   * Types {@code text} at the cursor through the braille keyboard while it is the input method in
   * use, after the braille being typed, and returns whether it did.
   */
  public boolean typeWithBrailleKeyboard(CharSequence text) {
    BrailleImeForSandFly brailleIme =
        brailleImeForSandFlyProvider == null ? null : getBrailleImeForSandFly();
    return brailleIme != null && brailleIme.commitText(text);
  }

  /**
   * The text typed in {@code field}, without the label that some apps report after it. Finding its
   * end can move the cursor and put it back, which isn't read.
   */
  public String typedText(AccessibilityNodeInfoCompat field) {
    editTextActionHistory.beforeSetText();
    try {
      return GranularEditing.fieldText(field);
    } finally {
      editTextActionHistory.afterSetText();
    }
  }

  /** Runs the command saved as {@code value} for a braille gesture; returns whether it ran. */
  public boolean runBrailleCommand(String value) {
    if (gestureController == null) {
      return false;
    }
    gestureController.runBrailleCommand(value);
    return true;
  }

  /**
   * Runs the command saved as {@code value} for a gesture of the handwriting keyboard, if it opens
   * no window; returns whether it ran.
   */
  public boolean runHandwritingCommand(String value) {
    return gestureController != null && gestureController.runHandwritingCommand(value);
  }

  /**
   * Braille commands, app search and recording of braille cells on the screen, or null while
   * SandFly is off.
   */
  public @Nullable BrailleScreenInput getBrailleScreenInput() {
    return gestureController == null ? null : gestureController.getBrailleScreenInput();
  }

  @Compositor.Flavor
  public int getCompositorFlavor() {
    if (FormFactorUtils.isAndroidTv()) {
      return Compositor.FLAVOR_TV;
    } else {
      return Compositor.FLAVOR_NONE;
    }
  }

  public UniversalSearchManager getUniversalSearchManager() {
    return universalSearchManager;
  }

  @VisibleForTesting
  public SpeechLanguage getSpeechLanguage() {
    return speechLanguage;
  }

  // Gets the user preferred locale changed using language switcher.
  public Locale getUserPreferredLocale() {
    return compositor.getUserPreferredLanguage();
  }

  // Sets the user preferred locale changed using language switcher.
  private void setUserPreferredLocale(Locale locale) {
    if (locale == null) {
      prefs.edit().remove(getString(R.string.pref_talkback_prefer_locale_key)).apply();
    } else {
      prefs
          .edit()
          .putString(getString(R.string.pref_talkback_prefer_locale_key), locale.getDisplayName())
          .apply();
    }
    compositor.setUserPreferredLanguage(locale);
  }

  public ListMenuManager getMenuManager() {
    return menuManager;
  }

  /**
   * Registers listeners, sets service info, loads preferences. This should be called from {@link
   * #onServiceConnected} and when TalkBack resumes from a suspended state.
   */
  private void resumeInfrastructure() {

    // Load log-level preference early, so that we can log it and use it during startup.
    reloadPreferenceLogLevel();
    // Log meta-data about service, disregarding log-level pref, in 1 line for easy log filtering.
    if (Log.isLoggable(TAG, Log.INFO)) {
      Log.i(
          TAG,
          "resumeInfrastructure() android Build.VERSION.SDK_INT="
              + Build.VERSION.SDK_INT
              + " talkback getVersionName="
              + PackageManagerUtils.getVersionName(this)
              + " LogUtils.getLogLevel="
              + LogUtils.getLogLevel()
              + " System preload="
              + io.github.aaron_gh.sandfly.utils.BuildConfig.IS_SYSTEM_PRELOAD
              + " utils.BuildConfig.DEBUG="
              + io.github.aaron_gh.sandfly.utils.BuildConfig.DEBUG);
    }

    LogUtils.i(
        TAG,
        "System preload=%s",
        io.github.aaron_gh.sandfly.utils.BuildConfig.IS_SYSTEM_PRELOAD);

    if (isServiceActive()) {
      LogUtils.e(TAG, "Attempted to resume while not suspended");
      return;
    }

    setServiceState(ServiceStateListener.SERVICE_STATE_ACTIVE);
    stopForeground(true);
    // Touch exploration that the command turned off is on again each time SandFly starts.
    touchExplorationOffByCommand = false;

    AccessibilityServiceInfo info = getServiceInfo();
    if (info == null) {
      LogUtils.e(TAG, "Fail to get service flag!");
    } else {
      info.flags |= ExperimentalUtils.getAdditionalSandFlyServiceFlags();
      if (FeatureSupport.isMultiFingerGestureSupported()) {
        info.flags |= AccessibilityServiceInfo.FLAG_REQUEST_MULTI_FINGER_GESTURES;
        if (GestureLayout.handlesTwoFingerSwipes(prefs)) {
          info.flags &= ~AccessibilityServiceInfo.FLAG_REQUEST_2_FINGER_PASSTHROUGH;
        } else {
          info.flags |= AccessibilityServiceInfo.FLAG_REQUEST_2_FINGER_PASSTHROUGH;
        }
        resetTouchExplorePassThrough();
      } else {
        info.flags &=
            ~(AccessibilityServiceInfo.FLAG_REQUEST_MULTI_FINGER_GESTURES
                | AccessibilityServiceInfo.FLAG_REQUEST_2_FINGER_PASSTHROUGH);
      }
      if (GestureReporter.ENABLED) {
        info.flags |= AccessibilityServiceInfo.FLAG_SEND_MOTION_EVENTS;
      }
      if (usesAccessibilityVolume()) {
        info.flags |= AccessibilityServiceInfo.FLAG_ENABLE_ACCESSIBILITY_VOLUME;
      } else {
        info.flags &= ~AccessibilityServiceInfo.FLAG_ENABLE_ACCESSIBILITY_VOLUME;
      }
      info.notificationTimeout = 0;
      if (BuildVersionUtils.isAtLeastQ()) {
        info.setInteractiveUiTimeoutMillis(DEFAULT_INTERACTIVE_UI_TIMEOUT_MILLIS);
      }

      // Ensure the initial touch exploration request mode is correct.
      if (supportsTouchScreen
          && getBooleanPref(
              R.string.pref_explore_by_touch_key, R.bool.pref_explore_by_touch_default)) {
        info.flags |= AccessibilityServiceInfo.FLAG_REQUEST_TOUCH_EXPLORATION_MODE;
      }

      // Required for the "read current URL" keyboard shortcut. It uses getViewIdResourceName() in
      // its implementation, which requires this flag to be set.
      if (FeatureFlagReader.enableReadCurrentUrl(this)) {
        info.flags |= AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS;
      }

      // The FLAG_SERVICE_HANDLES_DOUBLE_TAP will be set when registerGestureDetection is enabled.
      info.flags &= ~FLAG_SERVICE_HANDLES_DOUBLE_TAP;

      LogUtils.v(TAG, "Accessibility Service flag set: 0x%X", info.flags);
      setServiceInfoKeepingPassthrough(info);
      forgetTouchInteraction("service flags set");
    }

    if (windowEventInterpreter != null) {
      // The windows open before the service started don't appear at the next window event.
      windowEventInterpreter.initializeRoles();
    }

    if (callStateMonitor != null) {
      // If we need to show the tutorial, we will ask permission after completing it.
      if (!shouldShowTutorial()) {
        callStateMonitor.requestPhonePermissionIfNeeded(prefs);
      }
      callStateMonitor.startMonitoring();
    }

    // If we need to show the tutorial, we will ask permission after completing it.
    if (!shouldShowTutorial()) {
      NotificationUtils.requestPostNotificationPermissionIfNeeded(this);
    }

    if (voiceActionMonitor != null) {
      voiceActionMonitor.onResumeInfrastructure();
    }

    if (inputMethodMonitor != null) {
      inputMethodMonitor.onResumeInfrastructure();
    }

    if (audioPlaybackMonitor != null) {
      audioPlaybackMonitor.onResumeInfrastructure();
    }

    if (displayMonitor != null) {
      displayMonitor.startMonitoring();
    }

    if (accessibilityEventProcessor != null) {
      accessibilityEventProcessor.onResumeInfrastructure();
    }

    if (subtreeChangeEventInterpreter != null) {
      subtreeChangeEventInterpreter.onResumeInfrastructure();
    }

    if (windowEventInterpreter != null) {
      windowEventInterpreter.onResumeInfrastructure();
    }

    if (ringerModeAndScreenMonitor != null) {
      ringerModeAndScreenMonitor.startMonitoring(this);
    }

    if (headphoneStateMonitor != null) {
      headphoneStateMonitor.startMonitoring();
    }

    if (volumeMonitor != null) {
      ContextCompat.registerReceiver(
          this, volumeMonitor, volumeMonitor.getFilter(), RECEIVER_EXPORTED);
      if (FeatureSupport.hasAccessibilityAudioStream(this)) {
        // Cache the initial volume in case that the volume is never changed during runtime.
        volumeMonitor.cacheAccessibilityStreamVolume();
      }
    }

    if (batteryMonitor != null) {
      ContextCompat.registerReceiver(
          this, batteryMonitor, batteryMonitor.getFilter(), RECEIVER_EXPORTED);
    }

    if (statusReader != null) {
      statusReader.start();
    }

    if (labelManager != null) {
      labelManager.onResume(/* context= */ this);
    }

    prefs.registerOnSharedPreferenceChangeListener(sharedPreferenceChangeListener);
    prefs.registerOnSharedPreferenceChangeListener(analytics);

    if (processorMagnification != null) {
      processorMagnification.onResumeInfrastructure();
    }

    if ((fingerprintGestureCallback != null) && (getFingerprintGestureController() != null)) {
      getFingerprintGestureController()
          .registerFingerprintGestureCallback(fingerprintGestureCallback, null);
    }

    // Gives a name of its own to any voice profile that a damaged setting left without one, before
    // anything says it.
    VoiceProfileNames.saveNames(this, prefs);
    // Moves the keyboard echo out of the verbosity presets and the braille keyboard's settings.
    KeyboardEchoSettings.migrate(this, prefs);
    // Combines the two window name switches into the Window names setting.
    WindowNamesSetting.migrate(prefs, getResources());
    // The switch for "emoji" after emoji names became After emoji names, with a sound.
    EmojiSpeech.migrateSuffix(prefs);
    // The Count repeated symbols switch became a list of how many repeats are counted.
    RepeatedSymbols.migrate(prefs);
    // The Focus text inside items separately switch became a list with Only text not in the item's
    // label.
    TextInsideItemsSetting.migrate(prefs);
    // The battery switch for when the screen turns on became a list with Only while charging.
    ScreenAnnouncementSettings.migrateBattery(prefs);
    // Switches for announcements that also played a sound became lists of sound, speech or off.
    SoundOrSpeech.migrateAll(prefs);
    // Speak dictated text became on by default.
    DictationSettings.migrateSpeakTextDefault(prefs);
    // Verbosity's switch for notifications with the screen off became the Notifications one.
    NotificationSettings.migrateScreenOff(
        prefs,
        VerbosityPreferences.getPresetValueBool(
            prefs,
            getResources(),
            getString(R.string.pref_screenoff_key),
            getResources().getBoolean(R.bool.pref_screenoff_default)));
    // The verbosity presets were removed: each setting keeps the chosen preset's value.
    PhoneticLetterMode.migrate(prefs, getResources());
    VerbosityPreferences.removePresets(prefs, getResources());
    // Speak letters phonetically became one setting for reviewing and one for typing.
    PhoneticLetterMode.split(prefs, getResources());
    // Arrow key navigation's own commands became arrow keys that run any command.
    ArrowKeyNav.migrate(this);
    VoiceProfiles.moveReadingControl(
        prefs,
        getString(R.string.pref_selector_voice_profile_moved_key),
        getString(R.string.pref_selector_switch_tts_engine_key),
        getString(R.string.pref_selector_voice_profile_key),
        getString(R.string.pref_current_selector_setting_key),
        getString(R.string.selector_switch_tts_engine),
        getString(R.string.selector_voice_profile));
    reloadPreferences();
    if (accelerometerGestures != null) {
      accelerometerGestures.setAllowed(!PauseController.isPaused());
    }

    inputFocusInterpreter.initLastEditableFocusForGlobalVariables();

    gestureDetectionFeatureFlag = FeatureFlagReader.useSandFlyGestureDetection(this);

    if (getBrailleImeForSandFly() != null) {
      getBrailleImeForSandFly().onSandFlyResumed();
    }
    brailleDisplay.start();

    if (eventLatencyLogger != null) {
      Performance.getInstance().addLatencyTracker(eventLatencyLogger);
      speechController.getFailoverTts().addListener(eventLatencyLogger);
    }
    IpcService.setClientCallback(ipcClientCallback);
  }

  @Override
  public void unregisterReceiver(BroadcastReceiver receiver) {
    try {
      if (receiver != null) {
        super.unregisterReceiver(receiver);
      }
    } catch (IllegalArgumentException e) {
      LogUtils.e(
          TAG,
          "Do not unregister receiver as it was never registered: "
              + receiver.getClass().getSimpleName());
    }
  }

  private void unregisterReceivers(BroadcastReceiver... receivers) {
    if (receivers == null) {
      return;
    }
    for (BroadcastReceiver receiver : receivers) {
      unregisterReceiver(receiver);
    }
  }

  /**
   * Suspends components, unloads preferences, and unregisters listeners. This should be called from
   * {@link #onDestroy}.
   */
  private void suspendInfrastructure() {
    if (!isServiceActive()) {
      LogUtils.e(TAG, "Attempted to suspend while already suspended");
      return;
    }

    setServiceState(ServiceStateListener.SERVICE_STATE_SHUTTING_DOWN);
    ClipboardHistoryOverlay.close();
    ScreenGrid.close();
    if (keyboardAppSearch != null) {
      keyboardAppSearch.dismiss();
    }
    cancelContinuousCopy();
    if (itemMonitor != null) {
      itemMonitor.shutdown();
    }
    if (liftCancelStrip != null) {
      liftCancelStrip.setShown(false);
    }
    KeepScreenOn.detach();

    if (volumeKeyCommands != null) {
      volumeKeyCommands.cancel();
    }
    if (numberAdjustor != null) {
      numberAdjustor.stopSkipping();
    }
    if (accelerometerGestures != null) {
      accelerometerGestures.setAllowed(false);
    }

    if (displayMonitor != null) {
      displayMonitor.stopMonitoring();
    }

    if (accessibilityEventProcessor != null) {
      accessibilityEventProcessor.onSuspendInfrastructure();
    }

    if (subtreeChangeEventInterpreter != null) {
      subtreeChangeEventInterpreter.onSuspendInfrastructure();
    }

    if (windowEventInterpreter != null) {
      windowEventInterpreter.onSuspendInfrastructure();
    }

    if (callStateMonitor != null) {
      callStateMonitor.stopMonitoring();
    }

    if (voiceActionMonitor != null) {
      voiceActionMonitor.onSuspendInfrastructure();
    }

    if (audioPlaybackMonitor != null) {
      audioPlaybackMonitor.onSuspendInfrastructure();
    }

    if (inputMethodMonitor != null) {
      inputMethodMonitor.onSuspendInfrastructure();
    }

    // Turning off: a plain suspend would clear the mark that turns Hide screen off at the next
    // start when the phone turned SandFly off right after the screen was hidden.
    dimScreenController.suspendForTurnOff();

    interruptAllFeedback(/* stopTtsSpeechCompletely */ false);

    // Some apps depend on these being set to false when TalkBack is disabled.
    if (supportsTouchScreen) {
      requestTouchExploration(false);
    }

    prefs.unregisterOnSharedPreferenceChangeListener(sharedPreferenceChangeListener);
    preferenceReload.cancel();
    prefs.unregisterOnSharedPreferenceChangeListener(analytics);
    // Profiles used in apps and contexts don't apply while SandFly is off.
    SettingsProfiles.onServiceStopped(this);
    AppSpeechFilter.stop();

    unregisterReceivers(batteryMonitor, volumeMonitor);

    if (statusReader != null) {
      statusReader.stop();
    }

    if (labelManager != null) {
      labelManager.onSuspend(/* context= */ this);
    }

    if (volumeMonitor != null) {
      volumeMonitor.releaseControl();
      volumeMonitor.clearVolumeChangedListener();
    }
    if (volumeChangeFeedback != null) {
      volumeChangeFeedback.release();
    }

    if (headphoneStateMonitor != null) {
      headphoneStateMonitor.stopMonitoring();
    }

    // Remove any pending notifications that shouldn't persist.
    final NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
    nm.cancelAll();

    if (processorMagnification != null) {
      processorMagnification.onSuspendInfrastructure();
    }

    if ((fingerprintGestureCallback != null) && (getFingerprintGestureController() != null)) {
      getFingerprintGestureController()
          .unregisterFingerprintGestureCallback(fingerprintGestureCallback);
    }

    if (FeatureSupport.isFingerprintGestureSupported(this)) {
      requestServiceFlag(AccessibilityServiceInfo.FLAG_REQUEST_FINGERPRINT_GESTURES, false);
    }

    SandFlyServiceStateNotifier.getInstance().notifySandFlyServiceStateChanged(false);

    if (getBrailleImeForSandFly() != null) {
      getBrailleImeForSandFly().onSandFlySuspended();
    }
    brailleDisplay.stop();
    if (eventLatencyLogger != null) {
      Performance.getInstance().removeLatencyTracker(eventLatencyLogger);
      speechController.getFailoverTts().removeListener(eventLatencyLogger);
    }

    IpcService.setClientCallback(null);
  }

  /** Cancels reads and pending context before the service can deliver more feedback. */
  private void stopNodeQueries() {
    if (accessibilityFocusInterpreter != null) accessibilityFocusInterpreter.shutdown();
    if (selectorController != null) selectorController.shutdown();
    if (processorEventQueue != null) processorEventQueue.clearQueue();
    ConcurrentNodeQueries.shutdown();
    FocusActionRecord.stopNodeQueries();
    ScrollEventInterpreter.resetNavigation();
  }

  /** Shuts down the infrastructure in case it has been initialized. */
  protected void shutdownInfrastructure() {
    BrowseBuffers.clear();
    PageItems.setSource(null);
    stopNodeQueries();
    setServiceState(ServiceStateListener.SERVICE_STATE_SHUTTING_DOWN);
    if (liftCancelStrip != null) {
      liftCancelStrip.setShown(false);
    }
    KeepScreenOn.detach();
    // we put it first to be sure that screen dimming would be removed even if code below
    // will crash by any reason. Because leaving user with dimmed screen is super bad
    // We check the instance against null to prevent the premature service destroy (aka destroy
    // before connected).
    if (dimScreenController != null) {
      dimScreenController.shutdown();
    }

    // The saved reading order holds nodes, which would outlive the service and could be reused,
    // stale, when Backtalk is turned on again.
    TraversalTreeCache.shutdown();
    TraversalTreeCache.clear("shutdown");
    LynxCards.clear();
    SpellChecker.shutdown();
    if (selectorController != null) {
      selectorController.shutdown();
    }
    ClickFeedback.clear();

    if (fullScreenReadActor != null) {
      fullScreenReadActor.shutdown();
    }
    if (listReader != null) {
      listReader.shutdown();
    }
    if (itemMonitor != null) {
      itemMonitor.shutdown();
    }
    if (numberAdjustor != null) {
      numberAdjustor.stopSkipping();
    }
    cancelContinuousCopy();

    if (labelManager != null) {
      labelManager.shutdown();
    }

    if (imageCaptioner != null) {
      imageCaptioner.shutdown();
    }
    LanguageTextRecognizer.setMissingModelListener(null);

    if (proximitySensorMonitor != null) {
      proximitySensorMonitor.shutdown();
    }
    TouchLock.stop();
    TapToMoveFocus.stop();
    if (accelerometerGestures != null) {
      Scripts.setBindingsListener(null);
      GestureTrainerHooks.setListenerChanged(null);
      accelerometerGestures.shutdown();
    }
    if (recognitionModelKeeper != null) {
      recognitionModelKeeper.stop();
      recognitionModelKeeper = null;
    }
    if (feedbackController != null) {
      feedbackController.shutdown();
    }
    EmojiSpeech.release();
    NumberSpeech.release();
    if (accessibilityAudioVolumeKeys != null) {
      accessibilityAudioVolumeKeys.stop();
      accessibilityAudioVolumeKeys = null;
    }
    if (volumeChangeFeedback != null) {
      volumeChangeFeedback.release();
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        && accessibilityAudioWatcher != null) {
      accessibilityAudioWatcher.stop();
      accessibilityAudioWatcher = null;
    }
    if (audioDeviceRouter != null) {
      audioDeviceRouter.shutdown();
      audioDeviceRouter = null;
    }
    if (audioDeviceChanges != null) {
      audioDeviceChanges.shutdown();
      audioDeviceChanges = null;
    }
    BluetoothKeepAwake.shutdown();
    if (keyComboManager != null) {
      keyComboManager.shutdown();
    }
    if (pipeline != null) {
      pipeline.shutdown();
    }
    if (shouldLogAliveTime()) {
      analytics.sendAliveTimeLog();
    }
    if (speechController != null) {
      speechController.getFailoverTts().removeListener(ttsLogger);
    }
    if (analytics != null) {
      analytics.onSandFlyServiceStopped();
    }
    BrailleIme.shutdown();
    AccessibilityBrailleKeys.stop();
    AccessibilityTextInput.setService(null);
    SoftKeyboardHiding.clear();
  }

  /** Called on any thread when a two-finger drag is passed to the app. */
  public void onDragStarted() {
    if (scrollTicks != null) {
      scrollTicks.onDragStarted();
    }
  }

  /** Returns the windows on the display, from top to bottom. */
  @RequiresApi(Build.VERSION_CODES.R)
  public List<AccessibilityWindowInfo> getWindowsOnDisplay(int displayId) {
    List<AccessibilityWindowInfo> windows = getWindowsOnAllDisplays().get(displayId);
    return windows == null ? ImmutableList.of() : windows;
  }

  /** Called when a one-finger tap on the keyboard types the key under it. */
  /**
   * Handles {@code node}, found under a finger on Gboard without touch exploration, as touch
   * exploration's hover enter event would be handled.
   */
  public void onKeyboardNodeTouched(AccessibilityNodeInfoCompat node) {
    if (touchExplorationInterpreter != null) {
      touchExplorationInterpreter.onNodeTouched(node, EVENT_ID_UNTRACKED);
    }
  }

  /** Tries to handle the item under a stationary finger while Android has no hover event for it. */
  @RequiresApi(Build.VERSION_CODES.R)
  public boolean onStationaryContinuedTouch(int displayId, float x, float y, boolean tap) {
    if (touchExplorationInterpreter == null || PauseController.isPaused()) {
      return false;
    }
    @Nullable AccessibilityNodeInfoCompat target =
        KeyboardExploration.stationaryTouchTargetAt(this, displayId, x, y);
    if (target == null) {
      return false;
    }
    if (tap) {
      onTapExploration();
    }
    touchExplorationInterpreter.onNodeTouched(target, EVENT_ID_UNTRACKED);
    return true;
  }

  /**
   * Handles the item at {@code x}, {@code y}, where the finger of a tap lifted, when Android ended
   * the touch interaction before the request for the tap's touch exploration reached it, as touch
   * exploration would have: the item is touched, and the touch ends.
   */
  @RequiresApi(Build.VERSION_CODES.R)
  public void onTapExplorationDropped(int displayId, float x, float y) {
    if (touchExplorationInterpreter == null || PauseController.isPaused()) {
      return;
    }
    @Nullable AccessibilityNodeInfoCompat target =
        KeyboardExploration.stationaryTouchTargetAt(this, displayId, x, y);
    if (target == null) {
      return;
    }
    onTapExploration();
    touchExplorationInterpreter.onNodeTouched(target, EVENT_ID_UNTRACKED);
    touchExplorationInterpreter.onTouchEndedEarly(EVENT_ID_UNTRACKED);
  }

  /**
   * Handles a tap on a web page whose item {@code node} SandFly found in the page's browse buffer
   * where the finger lifted, or null for none, as touch exploration would: the item is touched, and
   * the touch ends.
   */
  public void onWebItemTapped(@Nullable AccessibilityNodeInfoCompat node) {
    if (touchExplorationInterpreter == null || PauseController.isPaused()) {
      return;
    }
    onTapExploration();
    if (node != null) {
      touchExplorationInterpreter.onNodeTouched(node, EVENT_ID_UNTRACKED);
    } else {
      touchExplorationInterpreter.onNothingTouched(EVENT_ID_UNTRACKED);
    }
    touchExplorationInterpreter.onTouchEndedEarly(EVENT_ID_UNTRACKED);
  }

  /** Handles a touch that SandFly found on empty space of a web page in its browse buffer. */
  public void onWebNothingTouched() {
    if (touchExplorationInterpreter != null && !PauseController.isPaused()) {
      touchExplorationInterpreter.onNothingTouched(EVENT_ID_UNTRACKED);
    }
  }

  /** Types the key explored on Gboard when a second finger touches the screen: split tap. */
  public void onKeyboardSplitTap() {
    if (accessibilityFocusInterpreter != null) {
      accessibilityFocusInterpreter.performSplitTap(EVENT_ID_UNTRACKED);
    }
  }

  /**
   * Forgets the key touched on Gboard when the finger of a touch explored without touch exploration
   * leaves the keyboard, so that lifting it there types nothing.
   */
  public void onKeyboardTouchLeft() {
    if (touchExplorationInterpreter != null) {
      touchExplorationInterpreter.forgetTouchedNode();
    }
    if (accessibilityFocusInterpreter != null) {
      accessibilityFocusInterpreter.forgetTouchedNode();
    }
  }

  /** Clicks the key long-pressed during a touch on Gboard. Returns false if none was. */
  public boolean clickLongPressedKey() {
    return accessibilityFocusInterpreter != null
        && accessibilityFocusInterpreter.clickLongPressedKey(EVENT_ID_UNTRACKED);
  }

  /** Ends a touch on Gboard explored without touch exploration when its finger lifts. */
  public void onKeyboardTouchEnded() {
    if (touchExplorationInterpreter != null) {
      touchExplorationInterpreter.onTouchEndedEarly(EVENT_ID_UNTRACKED);
    }
  }

  /**
   * Sets whether the finger is at the edge of the screen, where lifting it activates nothing.
   * Reaching the edge where lifting would have activated the item or typed the key the finger
   * touched plays the feedback of a cancelled activation.
   */
  public void setFingerAtScreenEdge(boolean atEdge) {
    if (accessibilityFocusInterpreter == null) {
      return;
    }
    accessibilityFocusInterpreter.setFingerAtScreenEdge(atEdge);
    if (atEdge && accessibilityFocusInterpreter.liftActivates()) {
      playLiftCancelledFeedback();
    }
  }

  /** The edge sound, with the vibration of a cancelled edge slide. */
  private void playLiftCancelledFeedback() {
    if (feedbackController != null) {
      feedbackController.playAuditoryWithoutHaptic(R.raw.edge_gesture_bottom, EVENT_ID_UNTRACKED);
      feedbackController.playHaptic(R.array.edge_swipe_cancel_pattern, EVENT_ID_UNTRACKED);
    }
  }

  /** Where the finger is, from the strip at the bottom of the screen. */
  private final LiftCancelStrip.Listener liftCancelStripListener =
      new LiftCancelStrip.Listener() {
        @Override
        public void onFingerEnteredStrip(long timeMs) {
          setFingerAtScreenEdge(true);
          // Moving back up to the item touched before reports it again.
          if (touchExplorationInterpreter != null) {
            touchExplorationInterpreter.forgetTouchedNode();
          }
        }

        @Override
        public void onFingerLeftStrip(long timeMs) {
          if (accessibilityFocusInterpreter != null) {
            accessibilityFocusInterpreter.onFingerLeftScreenEdge(timeMs);
          }
        }
      };

  /**
   * Returns whether a quick tap now activates the item under it as the finger lifts, without
   * waiting for a second tap. See Tap to activate.
   */
  public boolean quickTapActivatesAtOnce() {
    return accessibilityFocusInterpreter != null
        && accessibilityFocusInterpreter.quickTapActivatesAtOnce();
  }

  /** Called when touch exploration starts after the finger of the touch lifted: a tap. */
  public void onTapExploration() {
    if (accessibilityFocusInterpreter != null) {
      accessibilityFocusInterpreter.onTapExploration();
    }
  }

  /**
   * Sets whether touch exploration of the touch in progress leaves the accessibility focus where it
   * is, while other fingers make hold gestures.
   */
  public void setHoldGestureFocus(boolean held) {
    if (accessibilityFocusInterpreter != null) {
      accessibilityFocusInterpreter.setHoverFocusHeld(held);
    }
  }

  /** Makes lifting the finger of the touch in progress activate and type nothing. */
  public void dropLiftActivation() {
    if (accessibilityFocusInterpreter != null) {
      accessibilityFocusInterpreter.dropLiftActivation();
    }
  }

  /**
   * Shows the strip at the bottom of the screen where lifting activates nothing, while needed. The
   * strip takes the touches that reach it, so it is shown only while touch exploration is on and no
   * direct touch region passes touches to the windows under it.
   */
  private void updateLiftCancelStrip() {
    boolean shown =
        isServiceActive()
            && !PauseController.isPaused()
            && LiftToActivateMode.fromPrefValue(
                    prefs.getString(getString(R.string.pref_lift_to_activate_key), null))
                != LiftToActivateMode.DISABLED
            && Boolean.TRUE.equals(isTouchExplorationEnabled())
            && (directTouchController == null || !directTouchController.takesTouchesDirectly());
    if (shown && liftCancelStrip == null) {
      liftCancelStrip = new LiftCancelStrip(this, liftCancelStripListener);
    }
    if (liftCancelStrip != null) {
      liftCancelStrip.setShown(shown);
    }
  }

  /**
   * Notes the tap that Tap to type sent to the keyboard, so that a click the keyboard reports for
   * the key is only echoed, as with a key typed with the click action.
   */
  public void onKeyTapSent() {
    if (globalVariables != null) {
      globalVariables.noteTapToType(SystemClock.uptimeMillis());
    }
  }

  public void onTapToType() {
    if (accessibilityFocusInterpreter != null) {
      accessibilityFocusInterpreter.onTapToType();
    }
    if (globalVariables != null) {
      globalVariables.setTapToType(true);
      globalVariables.noteTapToType(SystemClock.uptimeMillis());
    }
  }

  /**
   * Adds an event listener.
   *
   * @param listener The listener to add.
   */
  public void addEventListener(AccessibilityEventListener listener) {
    accessibilityEventProcessor.addAccessibilityEventListener(listener);
  }

  /**
   * Posts a {@link Runnable} to removes an event listener. This is safe to call from inside {@link
   * AccessibilityEventListener#onAccessibilityEvent(AccessibilityEvent, EventId)}.
   *
   * @param listener The listener to remove.
   */
  public void postRemoveEventListener(final AccessibilityEventListener listener) {
    accessibilityEventProcessor.postRemoveAccessibilityEventListener(listener);
  }

  /** Returns a boolean preference by resource id. */
  private boolean getBooleanPref(int prefKeyResId, int prefDefaultResId) {
    return SharedPreferencesUtils.getBooleanPref(
        prefs, getResources(), prefKeyResId, prefDefaultResId);
  }

  /**
   * When the device supports {@link AccessibilityService#setAnimationScale(float)}, system will
   * determine to disable animation feature when TalkBack is on, and resume it after TalkBack is
   * off.
   *
   * @param enable {@code false} to request the disable of animation, and {@code true} to resume the
   *     animation.
   */
  private void enableAnimation(boolean enable) {
    if (!FeatureSupport.supportsServiceControlOfGlobalAnimations()) {
      return;
    }
    if (enable) {
      if (prefs.contains(getString(R.string.pref_previous_global_window_animation_scale_key))) {
        float scale =
            SharedPreferencesUtils.getFloatFromStringPref(
                prefs,
                getResources(),
                R.string.pref_previous_global_window_animation_scale_key,
                R.string.pref_window_animation_scale_default);
        if (scale > ANIMATION_OFF && SettingsUtils.isAnimationDisabled(this)) {
          // Resume animation when the record value is meaningful (greater than zero);
          setAnimationScale(scale);
        }
        prefs
            .edit()
            .remove(getString(R.string.pref_previous_global_window_animation_scale_key))
            .apply();
      }
    } else {
      if (!SettingsUtils.isAnimationDisabled(this)) {
        prefs
            .edit()
            .putString(
                getString(R.string.pref_previous_global_window_animation_scale_key),
                Float.toString(
                    Settings.Global.getFloat(
                        getContentResolver(), Settings.Global.WINDOW_ANIMATION_SCALE, 1)))
            .apply();
      }
      // Disable animation;
      setAnimationScale(ANIMATION_OFF);
    }
  }

  /** Reloads service preferences. */
  protected void reloadPreferences() {
    reloadPreferences(null);
  }

  // TODO: handle the needed preference changes for the specified keys.
  /**
   * Reloads service preferences by the specified key change. If the key is null, it would reload
   * all the preferences.
   */
  protected void reloadPreferences(@Nullable String key) {
    final Resources res = getResources();

    LogUtils.v(
        TAG,
        "TalkBackService.reloadPreferences() diagnostic mode=%s, key=%s",
        PreferencesActivityUtils.isDiagnosisModeOn(prefs, res),
        key);

    // Preference to turn off animations, so that windows are announced sooner.
    boolean reduceDelayPref =
        getBooleanPref(
            R.string.pref_reduce_window_delay_key, R.bool.pref_reduce_window_delay_default);
    if (windowEventInterpreter != null) {
      enableAnimation(!reduceDelayPref);
    }
    WindowEventInterpreter.setReduceWindowDelay(reduceDelayPref);
    String windowNames = WindowNamesSetting.read(prefs, res);
    ScreenFeedbackManager.setWindowNames(windowNames);
    ScreenFeedbackManager.setWindowNamesOnAppChange(
        getBooleanPref(
            R.string.pref_window_names_on_app_change_key,
            R.bool.pref_window_names_on_app_change_default));
    AppSpeechFilter.load(this, prefs);
    ScreenFeedbackManager.setKeyboardShownOrHidden(
        SoundOrSpeech.KEYBOARD_SHOWN_HIDDEN.read(prefs));
    ScreenFeedbackManager.setKeyboardShownInterrupts(
        getBooleanPref(
            R.string.pref_keyboard_shown_interrupts_key,
            R.bool.pref_keyboard_shown_interrupts_default));

    FocusProcessorForLogicalNavigation.setWrapAround(
        getBooleanPref(R.string.pref_wrap_around_key, R.bool.pref_wrap_around_default));
    FocusProcessorForLogicalNavigation.setStopBeforeWrap(
        getBooleanPref(R.string.pref_stop_before_wrap_key, R.bool.pref_stop_before_wrap_default));
    FocusProcessorForLogicalNavigation.setLeaveSystemBars(
        getBooleanPref(
            R.string.pref_leave_system_bars_key, R.bool.pref_leave_system_bars_default));
    AutomaticTranslation.update(this);
    WordLanguageGuesser.update(prefs);
    SymbolDictionary.load(prefs);
    SpeechDictionary.load(this, prefs);
    SpeechControllerImpl.setLineBreaksAsSpaces(
        getBooleanPref(
            R.string.pref_line_breaks_as_spaces_key, R.bool.pref_line_breaks_as_spaces_default));
    BrailleDictionary.load(this, prefs);
    AppGestures.load(prefs);
    ItemGestures.load(prefs);
    GestureProfiles.load(prefs);
    GestureOrder.load(prefs);
    FocusFeedbackMapper.setTouchStopsSpeech(
        getBooleanPref(
            R.string.pref_touch_stops_speech_key, R.bool.pref_touch_stops_speech_default));
    updateLiftCancelStrip();
    if (accessibilityFocusInterpreter != null) {
      accessibilityFocusInterpreter.setTapToActivateEnabled(
          getBooleanPref(R.string.pref_tap_to_activate_key, R.bool.pref_tap_to_activate_default));
      accessibilityFocusInterpreter.setHoldToCancelMs(
          SharedPreferencesUtils.getIntFromStringPref(
              prefs, res, R.string.pref_hold_to_cancel_key, R.string.pref_hold_to_cancel_default));
    }
    // TV navigation relies on focus following input focus, so the switch is hidden there.
    FocusProcessorForScreenStateChange.setFocusNewWindows(
        FormFactorUtils.isAndroidTv()
            || getBooleanPref(
                R.string.pref_focus_new_windows_key, R.bool.pref_focus_new_windows_default));
    EventFilter.setSpeakItemsBeforeScroll(
        getBooleanPref(
            R.string.pref_speak_items_before_scroll_key,
            R.bool.pref_speak_items_before_scroll_default));
    ScrollAhead.setEnabled(
        getBooleanPref(R.string.pref_scroll_ahead_key, R.bool.pref_scroll_ahead_default));
    FocusProcessorForLogicalNavigation.setSpeakWhileScrolling(
        getBooleanPref(
            R.string.pref_speak_while_scrolling_key, R.bool.pref_speak_while_scrolling_default));
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(
        TextInsideItemsSetting.toNodeChoice(TextInsideItemsSetting.read(prefs)));
    AccessibilityNodeInfoUtils.setFocusUnlabeledButtonsInsideItems(
        getBooleanPref(
            R.string.pref_focus_unlabeled_buttons_inside_items_key,
            R.bool.pref_focus_unlabeled_buttons_inside_items_default));

    // If performance statistics changing enabled setting... clear collected stats.
    boolean performanceEnabled =
        getBooleanPref(R.string.pref_performance_stats_key, R.bool.pref_performance_stats_default);
    Performance performance = Performance.getInstance();
    if (performance.getComputeStatsEnabled() != performanceEnabled) {
      performance.clearRecentEvents();
      performance.clearAllStats();
      performance.setComputeStatsEnabled(performanceEnabled);
    }

    boolean logOverlayEnabled =
        PreferencesActivityUtils.getDiagnosticPref(
            prefs, res, R.string.pref_log_overlay_key, R.bool.pref_log_overlay_default);
    diagnosticOverlayController.setLogOverlayEnabled(logOverlayEnabled);

    accessibilityEventProcessor.setSpeakWhenScreenOff(NotificationSettings.readsWhenScreenOff(prefs));

    accessibilityEventProcessor.setDumpEventMask(
        prefs.getInt(res.getString(R.string.pref_dump_event_mask_key), 0));

    proximitySensorMonitor.reloadSilenceOnProximity();
    reloadPreferenceLogLevel();

    globalVariables.setIsDndEnabled(SettingsUtils.getDoNotDisturbState(this) > 0);
    globalVariables.setSpeakNotifications(
        getBooleanPref(
            R.string.pref_speak_notifications_key, R.bool.pref_speak_notifications_default));

    final boolean useSingleTap =
        getBooleanPref(R.string.pref_single_tap_key, R.bool.pref_single_tap_default);
    globalVariables.setUseSingleTap(useSingleTap);
    // Where SandFly recognizes gestures and the Focus delay is under 0.1 seconds, the touch monitor
    // runs single taps near the focused item; otherwise a tap that explores the focused item clicks
    // it.
    accessibilityFocusInterpreter.setSingleTapEnabled(
        useSingleTap
            && (!shouldUseSandFlyGestureDetection()
                || SingleTapZone.singleTapByExploration(prefs, res)));
    accessibilityFocusInterpreter.setTypingMethod(
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            res,
            R.string.pref_typing_confirmation_key,
            R.string.pref_typing_confirmation_default));
    accessibilityFocusInterpreter.setTypingLongPressDurationMs(
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            res,
            R.string.pref_typing_long_press_duration_key,
            R.string.pref_typing_long_press_duration_default));
    accessibilityFocusInterpreter.setHoldKeysDown(
        getBooleanPref(
            R.string.pref_typing_hold_keys_down_key, R.bool.pref_typing_hold_keys_down_default));
    accessibilityFocusInterpreter.setPinPadTyping(
        SharedPreferencesUtils.getIntFromStringPref(
            prefs, res, R.string.pref_pin_pad_typing_key, R.string.pref_pin_pad_typing_default));
    TwoFingerRotationTracker.setStepDegrees(
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            res,
            R.string.pref_rotor_step_degrees_key,
            R.string.pref_rotor_step_degrees_default));
    globalVariables.setTypingMethod(accessibilityFocusInterpreter.getTypingMethod());
    FocusProcessorForLogicalNavigation.setTypingMethod(
        accessibilityFocusInterpreter.getTypingMethod());
    FocusProcessorForLogicalNavigation.setSwipesThroughKeys(
        getBooleanPref(
            R.string.pref_typing_swipes_through_keys_key,
            R.bool.pref_typing_swipes_through_keys_default));

    applyTouchExplorationPreference();

    if (FeatureSupport.isMultiFingerGestureSupported()) {
      boolean handlesTwoFingerSwipes = GestureLayout.handlesTwoFingerSwipes(prefs);
      requestServiceFlag(
          AccessibilityServiceInfo.FLAG_REQUEST_MULTI_FINGER_GESTURES, /* newValue= */ true);
      requestServiceFlag(
          AccessibilityServiceInfo.FLAG_REQUEST_2_FINGER_PASSTHROUGH,
          /* newValue= */ !handlesTwoFingerSwipes);
      if (FeatureSupport.supportGestureDetection()) {
        for (int i = 0; i < displayIdToTouchInteractionMonitors.size(); i++) {
          displayIdToTouchInteractionMonitors
              .valueAt(i)
              .setTwoFingerPassthroughEnabled(!handlesTwoFingerSwipes);
        }
      }
      resetTouchExplorePassThrough();
    }

    voiceCommandProcessor.setEchoRecognizedTextEnabled(
        PreferencesActivityUtils.getDiagnosticPref(
            this,
            R.string.pref_echo_recognized_text_speech_key,
            R.bool.pref_echo_recognized_text_default));

    // Reload speech preferences.
    pipeline.setOverlayEnabled(
        PreferencesActivityUtils.getDiagnosticPref(
            this, R.string.pref_tts_overlay_key, R.bool.pref_tts_overlay_default));

    pipeline.setUseIntonation(
        VerbosityPreferences.getPreferenceValueBool(
            prefs,
            res,
            res.getString(R.string.pref_intonation_key),
            res.getBoolean(R.bool.pref_intonation_default)));
    pipeline.setUsePunctuation(
        getBooleanPref(R.string.pref_punctuation_key, R.bool.pref_punctuation_default));
    pipeline.setPunctuationVerbosity(
        Integer.parseInt(
            SharedPreferencesUtils.getStringPref(
                prefs,
                res,
                R.string.pref_punctuation_verbosity,
                R.string.pref_punctuation_verbosity_default)));
    SpeechCleanupUtils.setKeepsSymbolsThatChangeMeaning(
        getBooleanPref(
            R.string.pref_punctuation_none_keep_meaning_key,
            R.bool.pref_punctuation_none_keep_meaning_default));
    MathReading.setReadsLatex(
        getBooleanPref(R.string.pref_latex_as_math_key, R.bool.pref_latex_as_math_default));
    NumberSpeech.setVoice(prefs);
    // Before the mode, which keeps the emoji loaded while emoji have a voice or rate of their own,
    // or a sound after them.
    EmojiSpeech.setVoice(prefs);
    EmojiSpeech.setAfterName(prefs);
    EmojiSpeech.setMode(
        this,
        SharedPreferencesUtils.getStringPref(
            prefs, res, R.string.pref_emoji_speech_key, R.string.pref_emoji_speech_default));
    EmojiSpeech.setRepeatCount(
        Integer.parseInt(
            SharedPreferencesUtils.getStringPref(
                prefs,
                res,
                R.string.pref_emoji_repeat_count_key,
                R.string.pref_emoji_repeat_count_default)));

    int formattingOptions = TextFormattingUtils.OPTION_NONE;
    int formattingFeedbackMode = TextFormattingUtils.FEEDBACK_MODE_NONE;
    boolean enableInlineSettings =
        getBooleanPref(R.string.pref_formatting_inline_key, R.bool.pref_formatting_inline_default);
    if (FeatureFlagReader.enableTextFormattingInline(getApplicationContext())
        && enableInlineSettings) {
      if (getBooleanPref(
          R.string.pref_text_formatting_option_bold_key,
          R.bool.pref_text_formatting_option_bold_default)) {
        formattingOptions |= TextFormattingUtils.OPTION_BOLD;
      }
      if (getBooleanPref(
          R.string.pref_text_formatting_option_italic_key,
          R.bool.pref_text_formatting_option_italic_default)) {
        formattingOptions |= TextFormattingUtils.OPTION_ITALIC;
      }
      if (getBooleanPref(
          R.string.pref_text_formatting_option_underline_key,
          R.bool.pref_text_formatting_option_underline_default)) {
        formattingOptions |= TextFormattingUtils.OPTION_UNDERLINE;
      }
      if (getBooleanPref(
          R.string.pref_text_formatting_option_strikethrough_key,
          R.bool.pref_text_formatting_option_strikethrough_default)) {
        formattingOptions |= TextFormattingUtils.OPTION_STRIKETHROUGH;
      }
      if (getBooleanPref(
          R.string.pref_text_formatting_option_text_color_name_key,
          R.bool.pref_text_formatting_option_text_color_name_default)) {
        formattingOptions |= TextFormattingUtils.OPTION_FONT_COLOR_NAME;
      }
      if (getBooleanPref(
          R.string.pref_text_formatting_option_text_color_hex_key,
          R.bool.pref_text_formatting_option_text_color_hex_default)) {
        formattingOptions |= TextFormattingUtils.OPTION_FONT_COLOR_HEX;
      }
      if (getBooleanPref(
          R.string.pref_text_formatting_option_text_size_key,
          R.bool.pref_text_formatting_option_text_size_default)) {
        formattingOptions |= TextFormattingUtils.OPTION_FONT_SIZE;
      }
      if (getBooleanPref(
          R.string.pref_text_formatting_option_font_family_key,
          R.bool.pref_text_formatting_option_font_family_default)) {
        formattingOptions |= TextFormattingUtils.OPTION_FONT_FAMILY;
      }
      String mode =
          SharedPreferencesUtils.getStringPref(
              prefs,
              res,
              R.string.pref_text_formatting_announcement_mode_key,
              R.string.pref_text_formatting_announcement_mode_value_default);
      if (mode.equals(
          res.getString(R.string.pref_text_formatting_announcement_mode_value_speech_sound))) {
        formattingFeedbackMode = TextFormattingUtils.FEEDBACK_MODE_SPEECH_SOUND;
      } else if (mode.equals(
          res.getString(R.string.pref_text_formatting_announcement_mode_value_speech))) {
        formattingFeedbackMode = TextFormattingUtils.FEEDBACK_MODE_SPEECH;
      } else if (mode.equals(
          res.getString(R.string.pref_text_formatting_announcement_mode_value_sound))) {
        formattingFeedbackMode = TextFormattingUtils.FEEDBACK_MODE_SOUND;
      }
    }
    pipeline.setFormattingOptions(formattingOptions);
    pipeline.setFormattingFeedbackMode(formattingFeedbackMode);

    @CapitalLetterHandlingMethod
    int capLetterFeedback =
        Integer.parseInt(
            VerbosityPreferences.getPreferenceValueString(
                prefs,
                res,
                res.getString(R.string.pref_capital_letters_key),
                res.getString(R.string.pref_capital_letters_default)));
    speechController.setCapLetterFeedback(capLetterFeedback);
    globalVariables.setGlobalSayCapital(capLetterFeedback == CAPITAL_LETTERS_TYPE_SPEAK_CAP);
    globalVariables.setCapitalLetterFeedback(capLetterFeedback);
    applySpeechRateAndPitch();
    for (TypingInput input : TypingInput.values()) {
      textEventInterpreter.setKeyboardEcho(input, KeyboardEchoSettings.read(prefs, res, input));
    }
    physicalKeyboardEcho = KeyboardEchoSettings.read(prefs, res, TypingInput.PHYSICAL_KEYBOARD);
    String typingValue =
        SharedPreferencesUtils.getStringPref(
            prefs, res, R.string.pref_interrupt_typing_key, R.string.pref_interrupt_typing_default);
    if (typingValue.equals(res.getString(R.string.value_interrupt_typing_edit_fields))) {
      typingInterruptsSpeech = INTERRUPT_TYPING_EDIT_FIELDS;
    } else if (typingValue.equals(res.getString(R.string.value_interrupt_typing_keyboard_echo))) {
      typingInterruptsSpeech = INTERRUPT_TYPING_KEYBOARD_ECHO;
    } else {
      typingInterruptsSpeech = INTERRUPT_TYPING_ALWAYS;
    }
    enterInterruptsSpeech =
        getBooleanPref(R.string.pref_interrupt_enter_key, R.bool.pref_interrupt_enter_default);
    volumeKeysAdjustSliders =
        getBooleanPref(
            R.string.pref_volume_keys_adjust_sliders_key,
            R.bool.pref_volume_keys_adjust_sliders_default);
    volumeKeysMoveCursor =
        getBooleanPref(
            R.string.pref_volume_keys_move_cursor_key, R.bool.pref_volume_keys_move_cursor_default);
    volumeKeysTextNavigation =
        getBooleanPref(
            R.string.pref_volume_keys_text_navigation_key,
            R.bool.pref_volume_keys_text_navigation_default);
    TelegramReplyQuote.setReadWithMessage(
        getBooleanPref(
            R.string.pref_telegram_reply_quotes_key, R.bool.pref_telegram_reply_quotes_default));
    IndicMarkStops.setOn(
        getBooleanPref(R.string.pref_indic_mark_stops_key, R.bool.pref_indic_mark_stops_default));
    if (volumeKeyCommands != null) {
      volumeKeyCommands.setScreenOffAllowed(isServiceActive() && !PauseController.isPaused());
      volumeKeyCommands.reload(prefs);
    }
    volumeKeyIgnoredApps.reload(prefs);
    boolean speechVolumeWhileSpeaking =
        getBooleanPref(
            R.string.pref_volume_keys_speech_volume_while_speaking_key,
            R.bool.pref_volume_keys_speech_volume_while_speaking_default);
    if (accessibilityAudioVolumeKeys != null) {
      accessibilityAudioVolumeKeys.setSpeechVolumeWhileSpeaking(speechVolumeWhileSpeaking);
    }
    if (speechVolumeKeys != null) {
      speechVolumeKeys.setEnabled(speechVolumeWhileSpeaking && SpeechVolumeKeys.isSupported(this));
    }
    if (volumeChangeFeedback != null) {
      volumeChangeFeedback.reload(prefs);
    }
    if (accelerometerGestures != null) {
      accelerometerGestures.reload(prefs);
    }

    boolean useAudioFocus =
        getBooleanPref(R.string.pref_use_audio_focus_key, R.bool.pref_use_audio_focus_default);
    pipeline.setUseAudioFocus(useAudioFocus);
    if (speechController != null) {
      speechController.setAudioDuckingPercent(
          MediaVolumeDucking.percentOf(
              prefs.getString(getString(R.string.pref_audio_ducking_level_key), null)));
    }

    pipeline.setSpeechVolume(userSpeechVolume());

    // Reload feedback preferences.
    int adjustment =
        SharedPreferencesUtils.getIntFromStringPref(
            prefs, res, R.string.pref_soundback_volume_key, R.string.pref_soundback_volume_default);
    feedbackController.setVolumeAdjustment(adjustment / 100.0f);

    boolean hapticEnabled =
        FeatureSupport.isVibratorSupported(getApplicationContext())
            && getBooleanPref(R.string.pref_vibration_key, R.bool.pref_vibration_default);
    feedbackController.setHapticEnabled(hapticEnabled);
    feedbackController.setHapticStrength(
        prefs.getInt(
                getString(R.string.pref_vibration_strength_key),
                getResources().getInteger(R.integer.pref_vibration_strength_default))
            / 100f);
    feedbackController.setVibrationType(
        prefs.getString(getString(R.string.pref_vibration_type_key), null));

    boolean auditoryEnabled =
        getBooleanPref(R.string.pref_soundback_key, R.bool.pref_soundback_default);
    feedbackController.setAuditoryEnabled(auditoryEnabled);
    // Before the theme's sounds are loaded below, so that they load with the new volume.
    feedbackController.setSpeechUsage(FailoverTextToSpeech.speechUsage(this));
    requestServiceFlag(
        AccessibilityServiceInfo.FLAG_ENABLE_ACCESSIBILITY_VOLUME, usesAccessibilityVolume());
    feedbackController.setLowLatencyAudio(
        prefs.getBoolean(
            FailoverTextToSpeech.PREF_LOW_LATENCY_AUDIO_KEY,
            FailoverTextToSpeech.lowLatencyAudioDefault(this)));
    BluetoothKeepAwake.reload();
    IndividualFeedbackSettings.INSTANCE.migrate(prefs);
    Set<String> mutedSounds = IndividualFeedbackSettings.INSTANCE.mutedSoundResources(prefs);
    feedbackController.setMutedAuditory(mutedSounds);
    Set<String> mutedVibrations =
        IndividualFeedbackSettings.INSTANCE.mutedVibrationResources(prefs);
    feedbackController.setMutedHaptic(mutedVibrations);
    ThemeFeedback soundTheme = SoundThemes.feedback(this, prefs);
    Map<String, String> customSounds = soundTheme.getSoundPaths();
    feedbackController.setCustomSounds(customSounds);
    EventSounds.update(customSounds, auditoryEnabled);
    if (volumeChangeFeedback != null) {
      volumeChangeFeedback.setCustomSound(customSounds.get(SoundThemes.VOLUME_CHANGE));
    }
    Map<String, int[]> themeVibrations = soundTheme.vibrationsPlaying(mutedVibrations);
    feedbackController.setThemeVibrations(themeVibrations);
    // For the braille keyboard and direct touch, which play their own vibrations.
    ThemeVibrations.set(themeVibrations);
    feedbackController.setSpatialMode(ControlSoundsSettings.spatialMode(prefs));
    // A control's sound is asked for if it can be heard or felt, so with sound feedback off its
    // vibration still tells what kind of control it is.
    Set<Integer> heardControls =
        ControlSoundsSettings.playingSounds(
            prefs, auditoryEnabled, mutedSounds, soundTheme.silencedSoundNames());
    Set<Integer> controlFeedback = new HashSet<>(heardControls);
    controlFeedback.addAll(
        ControlSoundsSettings.vibratingSounds(
            prefs, hapticEnabled, mutedVibrations, soundTheme.unfelt()));
    globalVariables.setControlSounds(
        auditoryEnabled && ControlSoundsSettings.isOn(prefs),
        controlFeedback,
        heardControls,
        ControlSoundsSettings.speakRoles(prefs));

    if (audioDeviceRouter != null) {
      String audioOutputPref =
          SharedPreferencesUtils.getStringPref(
              prefs,
              res,
              R.string.pref_audio_output_device_key,
              R.string.pref_audio_output_device_default);
      audioDeviceRouter.setPreferredDevice(audioOutputPref);
    }

    // Update preference: time feedback format.
    String timeFeedbackFormat =
        SharedPreferencesUtils.getStringPref(
            prefs,
            res,
            R.string.pref_time_feedback_format_key,
            R.string.pref_time_feedback_format_default);
    ringerModeAndScreenMonitor.setTimeFeedbackFormat(
        RingerModeAndScreenMonitor.prefValueToTimeFeedbackFormat(res, timeFeedbackFormat));

    if (scrollPositionInterpreter != null) {
      scrollPositionInterpreter.setVerboseAnnouncement(
          VerbosityPreferences.getPreferenceValueBool(
              prefs,
              res,
              res.getString(R.string.pref_verbose_scroll_announcement_key),
              res.getBoolean(R.bool.pref_verbose_scroll_announcement_default)));
    }

    boolean isFingerprintGestureAssigned =
        FeatureSupport.isFingerprintGestureSupported(this)
            && (gestureController.isFingerprintGestureAssigned(
                    FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_UP)
                || gestureController.isFingerprintGestureAssigned(
                    FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_DOWN)
                || gestureController.isFingerprintGestureAssigned(
                    FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_LEFT)
                || gestureController.isFingerprintGestureAssigned(
                    FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_RIGHT));
    requestServiceFlag(
        AccessibilityServiceInfo.FLAG_REQUEST_FINGERPRINT_GESTURES, isFingerprintGestureAssigned);

    // Update compositor preferences.
    if (compositor != null) {
      // Update preference: speak collection info.
      boolean speakCollectionInfo =
          VerbosityPreferences.getPreferenceValueBool(
              prefs,
              res,
              res.getString(R.string.pref_speak_container_element_positions_key),
              res.getBoolean(R.bool.pref_speak_container_element_positions_default));
      globalVariables.setSpeakCollectionInfo(speakCollectionInfo);
      // The switch once covered grids too, so a new one starts as that switch was.
      String speakGridInfoKey = res.getString(R.string.pref_speak_grid_positions_key);
      if (!prefs.contains(speakGridInfoKey)) {
        prefs.edit().putBoolean(speakGridInfoKey, speakCollectionInfo).apply();
      }
      globalVariables.setSpeakGridInfo(prefs.getBoolean(speakGridInfoKey, speakCollectionInfo));

      // Update preference: table column headers order/visibility.
      String tableColumnHeaders =
          SharedPreferencesUtils.getStringPref(
              prefs,
              res,
              R.string.pref_table_column_headers_key,
              R.string.pref_table_column_headers_default);
      globalVariables.setTableColumnHeaders(tableColumnHeaders);

      // Update preference: speak table row and column numbers.
      boolean speakTableRowColNumbers =
          VerbosityPreferences.getPreferenceValueBool(
              prefs,
              res,
              res.getString(R.string.pref_table_speak_row_column_numbers_key),
              res.getBoolean(R.bool.pref_table_speak_row_column_numbers_default));
      globalVariables.setSpeakTableRowColumnNumbers(speakTableRowColNumbers);

      // Update preference: speak roles.
      boolean speakRoles =
          VerbosityPreferences.getPreferenceValueBool(
              prefs,
              res,
              res.getString(R.string.pref_speak_roles_key),
              res.getBoolean(R.bool.pref_speak_roles_default));
      globalVariables.setSpeakRoles(speakRoles);
      globalVariables.setUnspokenItemTypes(
          speakRoles ? ItemTypes.unspoken(prefs) : Collections.emptySet());
      CompositorUtils.setRoleWithoutPause(
          SharedPreferencesUtils.getBooleanPref(
              prefs,
              res,
              R.string.pref_speak_role_without_pause_key,
              R.bool.pref_speak_role_without_pause_default));

      // Update preference: speak the window's name when focus moves into another window.
      globalVariables.setSpeakWindowNamesOnFocusMove(
          windowNames.equals(WindowNamesSetting.ALWAYS)
              || windowNames.equals(WindowNamesSetting.UNTIL_FIRST_ITEM));

      // Update preference: limit frequent content change announcement.
      boolean rateLimitTextChange =
          SharedPreferencesUtils.getBooleanPref(
              prefs,
              res,
              R.string.pref_allow_frequent_content_change_announcement_key,
              R.bool.pref_allow_frequent_content_change_announcement_default);
      globalVariables.setTextChangeRateUnlimited(rateLimitTextChange);

      // Update preference: description order.
      String descriptionOrder =
          SharedPreferencesUtils.getStringPref(
              prefs, res, R.string.pref_node_desc_order_key, R.string.pref_node_desc_order_default);
      List<String> itemDetails = ItemDetailsOrder.details(descriptionOrder);
      if (itemDetails == null) {
        LogUtils.e(TAG, "Unhandled description order preference value \"%s\"", descriptionOrder);
        itemDetails =
            ItemDetailsOrder.details(res.getString(R.string.pref_node_desc_order_default));
      }
      globalVariables.setDescriptionOrder(ItemDetailsOrder.descriptionOrder(itemDetails));
      globalVariables.setDescriptionPosition(ItemDetailsOrder.descriptionPosition(itemDetails));

      // Update preference: speak element IDs.
      boolean speakElementIds =
          getBooleanPref(
              R.string.pref_speak_element_ids_key, R.bool.pref_speak_element_ids_default);
      globalVariables.setSpeakElementIds(speakElementIds);

      // Update preference: speak only the digit on dialpad keys.
      globalVariables.setDialpadDigitsOnly(
          getBooleanPref(
              R.string.pref_dialpad_digits_only_key, R.bool.pref_dialpad_digits_only_default));

      // Update preference: speak usage hints.
      boolean speakUsageHints =
          VerbosityPreferences.getPreferenceValueBool(
              prefs,
              res,
              res.getString(R.string.pref_a11y_hints_key),
              res.getBoolean(R.bool.pref_a11y_hints_default));
      globalVariables.setUsageHintEnabled(speakUsageHints);

      // Update preferences: Speak Actions available, and when the Actions available sound plays.
      // Spoken also when the sound doesn't play; after the feedback controller's settings above.
      globalVariables.setSpeakActionsAvailable(
          ActionsAvailable.isSpoken(prefs)
              || (ActionsAvailable.isSoundOn(prefs)
                  && !SoundOrSpeech.soundPlays(R.raw.actions_available)));
      globalVariables.setActionsSoundOn(ActionsAvailable.isSoundOn(prefs));
      globalVariables.setActionsSoundAfterSpeech(ActionsAvailable.isSoundAfterSpeech(prefs));

      // Update preference: Speak insertion point.
      globalVariables.setSpeakInsertionPoint(InsertionPoint.isSpoken(prefs));

      // Update preference: speak phonetic letters.
      globalVariables.setPhoneticLetterModes(
          PhoneticLetterMode.readReview(prefs, res), PhoneticLetterMode.readTyping(prefs, res));

      // Update preference: count repeated symbols.
      int repeatedSymbols = RepeatedSymbols.read(prefs);
      globalVariables.setCountRepeatedSymbols(repeatedSymbols != RepeatedSymbols.OFF);
      if (repeatedSymbols != RepeatedSymbols.OFF) {
        SpeechCleanupUtils.setRepeatedSymbolMinimum(repeatedSymbols);
      }
    }

    // Update watermark preference and UI.
    boolean showExitWatermark =
        getBooleanPref(
            R.string.pref_show_exit_watermark_key, R.bool.pref_show_exit_watermark_default);
    SandFlyExitController sandFlyExitController = getSandFlyExitController();
    if (sandFlyExitController == null) {
      // Not connected yet.
    } else if (showExitWatermark && SandFlyFeatureSupport.supportSandFlyExitBanner(this)) {
      if (!sandFlyExitController.isSandFlyExitWatermarkShown()
          && TextUtils.equals(key, getString(R.string.pref_show_exit_watermark_key))) {
        // Show watermark that respects user settings.
        sandFlyExitController.showSandFlyExitWatermark();
        analytics.sendMistriggerAndAliveTimeLog(EVENT_SHOW_SANDFLY_EXIT_WATERMARK.getIndex());
      } else if ((SharedPreferencesUtils.getFloatFromStringPref(
                  prefs,
                  getResources(),
                  R.string.pref_speech_rate_key,
                  R.string.pref_speech_rate_default)
              > Float.parseFloat(getString(R.string.pref_speech_rate_default))
          || dimScreenController.isDimmingEnabled()
          || prefs.getBoolean(getString(R.string.has_training_page_switched), false))) {
        // Disable watermark if we assume the user is genuine user by
        // TalkBack preferences. It helps genuine user skip unnecessary watermark UI.
        sandFlyExitController.disableSandFlyExitWatermark(this);
      }
    } else if (sandFlyExitController.isSandFlyExitWatermarkShown()) {
      // Hide watermark UI that by user preference.
      updateSandFlyExitWatermark();
    }

    boolean enabledTellTime =
        SharedPreferencesUtils.getBooleanPref(
            prefs, res, R.string.pref_speak_time_key, R.bool.pref_tell_time_default);
    ringerModeAndScreenMonitor.enableTellingTime(enabledTellTime);

    FocusIndicatorUtils.applyFocusAppearancePreference(this, prefs, res);

    enableCacheTextEntryKeyIfNeeded(key);
  }

  /**
   * Presses down the item with accessibility focus for the rest of the touch on the display where a
   * finger is exploring by touch. Returns whether it is held down.
   */
  private boolean holdFocusedItemDown() {
    // TouchInteractionMonitor can't be loaded before Android 13.
    if (!FeatureSupport.supportGestureDetection()) {
      return false;
    }
    for (int i = 0; i < displayIdToTouchInteractionMonitors.size(); i++) {
      if (displayIdToTouchInteractionMonitors.valueAt(i).holdFocusedItemDown()) {
        return true;
      }
    }
    return false;
  }

  private void enableCacheTextEntryKeyIfNeeded(@Nullable String key) {
    // Reload cache settings if the key is null (all preferences) or if the preference for caching
    // keyboard keys has changed.
    if (key != null && !TextUtils.equals(key, getString(R.string.pref_cache_keyboard_keys))) {
      return;
    }
    boolean cacheEnabled =
        SharedPreferencesUtils.getBooleanPref(
            prefs,
            getResources(),
            R.string.pref_cache_keyboard_keys,
            R.bool.pref_cache_keyboard_keys_default);
    LogUtils.d(TAG, "enableCacheTextEntryKeyIfNeeded enabled=" + cacheEnabled);
    if (speechCacheController != null) {
      speechCacheController.setEnabled(cacheEnabled);
    }
  }

  private void reloadPreferenceLogLevel() {
    LogUtils.setLogLevel(
        SharedPreferencesUtils.getIntFromStringPref(
            prefs, getResources(), R.string.pref_log_level_key, R.string.pref_log_level_default));
    diagnosisModeOn = PreferencesActivityUtils.isDiagnosisModeOn(prefs, getResources());
    enforceDiagnosisModeLogging();
    MainThreadStallLogger.setEnabled(LogUtils.shouldLog(Log.DEBUG));
  }

  /**
   * The diagnosis mode setting, read when the settings are reloaded, as it is checked after every
   * accessibility event.
   */
  private boolean diagnosisModeOn;

  private void enforceDiagnosisModeLogging() {
    if (diagnosisModeOn && (LogUtils.getLogLevel() != Log.VERBOSE)) {
      LogUtils.setLogLevel(Log.VERBOSE);
      MainThreadStallLogger.setEnabled(true);
    }
  }

  /**
   * Attempts to return the state of touch exploration.
   *
   * <p>Should only be called if {@link #supportsTouchScreen} is true.
   *
   * <p>Returns{@code true} if touch exploration is enabled, {@code false} if touch exploration is
   * disabled or {@code null} if we couldn't get the state of touch exploration.
   */
  private @Nullable Boolean isTouchExplorationEnabled() {
    final AccessibilityServiceInfo info = getServiceInfo();
    if (info == null) {
      LogUtils.e(TAG, "Failed to read touch exploration request state, service info was null");
      return null;
    }

    return ((info.flags & AccessibilityServiceInfo.FLAG_REQUEST_TOUCH_EXPLORATION_MODE) != 0);
  }

  /**
   * Attempts to change the state of touch exploration.
   *
   * <p>Should only be called if {@link #supportsTouchScreen} is true.
   *
   * @param requestedState {@code true} to request exploration.
   * @return {@code true} if touch exploration is now enabled, {@code false} if touch exploration is
   *     now disabled or {@code null} if we couldn't get the state of touch exploration which means
   *     no change to touch exploration state occurred.
   */
  private @Nullable Boolean requestTouchExploration(boolean requestedState) {
    if (requestedState && (PauseController.isPaused() || touchExplorationOffByCommand)) {
      // Touch works as if no screen reader is on until Backtalk resumes, or until the command
      // turns touch exploration on again.
      requestedState = false;
    }
    requestServiceFlag(
        AccessibilityServiceInfo.FLAG_REQUEST_TOUCH_EXPLORATION_MODE, requestedState);
    // Touches that are not explored would go to the strip.
    updateLiftCancelStrip();
    return isTouchExplorationEnabled();
  }

  /**
   * Turns touch exploration off, or on again, for the Turn explore by touch on or off command.
   * Turning it on also turns on the Explore by touch setting when that is off. Returns whether
   * touch exploration is now on, or null when the screen has no touch exploration to change.
   */
  public @Nullable Boolean toggleTouchExplorationByCommand() {
    if (!supportsTouchScreen || FormFactorUtils.isAndroidTv() || isBrailleKeyboardActivated()) {
      return null;
    }
    if (Boolean.TRUE.equals(isTouchExplorationEnabled())) {
      touchExplorationOffByCommand = true;
      requestTouchExploration(false);
      return false;
    }
    touchExplorationOffByCommand = false;
    if (!getBooleanPref(
        R.string.pref_explore_by_touch_key, R.bool.pref_explore_by_touch_default)) {
      // Applied when the preferences reload, and below in case they already did.
      SharedPreferencesUtils.putBooleanPref(
          prefs, getResources(), R.string.pref_explore_by_touch_key, true);
    }
    applyTouchExplorationPreference();
    return Boolean.TRUE.equals(isTouchExplorationEnabled());
  }

  /** Whether the Turn explore by touch on or off command has touch exploration off now. */
  public static boolean isTouchExplorationOffByCommand() {
    SandFlyService service = getInstance();
    return service != null && service.touchExplorationOffByCommand;
  }

  /** Turns explore by touch on or off as the preference says. */
  private void applyTouchExplorationPreference() {
    if (supportsTouchScreen && !isBrailleKeyboardActivated()) {
      // Touch exploration *must* be enabled on TVs for TalkBack to function.
      final boolean touchExploration =
          (FormFactorUtils.isAndroidTv()
              || getBooleanPref(
                  R.string.pref_explore_by_touch_key, R.bool.pref_explore_by_touch_default));
      requestTouchExploration(touchExploration);
    }
  }

  /** Turns off, or back on, what pausing Backtalk turns off besides events and feedback. */
  private void onPauseChanged(boolean paused) {
    if (volumeKeyCommands != null) {
      volumeKeyCommands.setScreenOffAllowed(!paused && isServiceActive());
    }
    if (paused) {
      // A hidden screen would stay black while paused SandFly can't show it again.
      dimScreenController.suspend();
      if (volumeKeyCommands != null) {
        // The release of a key held now goes to the pause, not to the volume key presses.
        volumeKeyCommands.cancel();
      }
      if (supportsTouchScreen) {
        requestTouchExploration(false);
      }
    } else {
      applyTouchExplorationPreference();
    }
    if (directTouchController != null) {
      directTouchController.setPaused(paused);
    }
    if (accelerometerGestures != null) {
      accelerometerGestures.setAllowed(!paused && isServiceActive());
    }
    // While paused, touches go to the apps, which the strip would take at the bottom of the screen.
    updateLiftCancelStrip();
    KeepScreenOn.setPaused(paused);
    if (scriptHost != null) {
      scriptHost.onPausedChanged(paused);
    }
    BrailleImeForSandFly brailleIme = getBrailleImeForSandFly();
    if (brailleIme != null) {
      // The braille keyboard closes while paused, as it did while TalkBack was suspended.
      if (paused) {
        brailleIme.onSandFlySuspended();
      } else {
        brailleIme.onSandFlyResumed();
      }
    }
  }

  /**
   * Whether the accessibility volume is separate from the media volume. Android keeps it separate
   * only while a service asks for it, and other apps, such as keyboards playing voice typing
   * sounds, play at it, so it is asked for only while speech plays at it.
   */
  private boolean usesAccessibilityVolume() {
    return FailoverTextToSpeech.shouldUseAccessibilityStream(this);
  }

  /**
   * Sets the service info. On Android 11, that starts touch exploration again without the
   * passthrough region, so the region SandFly holds is given back.
   */
  private void setServiceInfoKeepingPassthrough(AccessibilityServiceInfo info) {
    setServiceInfo(info);
    if (VERSION.SDK_INT == Build.VERSION_CODES.R && passThroughModeActor != null) {
      passThroughModeActor.reapplyRegion();
    }
  }

  /**
   * Attempts to change the service info flag.
   *
   * @param flags to specify the service flags to change.
   * @param newValue {@code true} to request service flag change.
   */
  private void requestServiceFlag(int flags, boolean newValue) {
    final AccessibilityServiceInfo info = getServiceInfo();
    if (info == null) {
      return;
    }

    // No need to make changes if
    // 1. newValue is true and current value of the requested flags are all set, or
    // 2. newValue is false and current value of the requested flags are all clear.
    boolean noChange = newValue ? ((info.flags & flags) == flags) : ((info.flags & flags) == 0);
    if (noChange) {
      return;
    }

    if (((flags & FLAG_SERVICE_HANDLES_DOUBLE_TAP) != 0)
        && displayIdToTouchInteractionMonitors.size() != 0) {
      // Mask off double-tap service flag. When gesture detection's activated, in Android T, change
      // this flag causes the touch interaction controller reset the state.
      flags &= ~FLAG_SERVICE_HANDLES_DOUBLE_TAP;
    }
    if (newValue) {
      info.flags |= flags;
    } else {
      info.flags &= ~flags;
    }

    LogUtils.v(TAG, "Accessibility Service flag changed: 0x%X", info.flags);
    setServiceInfoKeepingPassthrough(info);
    if ((flags & TOUCH_EXPLORATION_SETUP_FLAGS) != 0) {
      forgetTouchInteraction("touch exploration set up again");
    }
    if ((flags & AccessibilityServiceInfo.FLAG_REQUEST_TOUCH_EXPLORATION_MODE)
            == AccessibilityServiceInfo.FLAG_REQUEST_TOUCH_EXPLORATION_MODE
        && newValue
        && shouldUseSandFlyGestureDetection()) {
      // Modifies the explore-by-touch flag will invalidate the gesture detection from the service
      // side. Here is the workaround to re-configure the gesture detection.
      unregisterGestureDetection();
      registerGestureDetection();
    }
  }

  /**
   * Checks the condition for showing tutorial.
   *
   * @return {@code true} if the tutorial should be shown
   */
  public boolean shouldShowTutorial() {
    if (FormFactorUtils.isAndroidTv()) {
      return false;
    }

    boolean hasPerformedRestore =
        SharedPreferencesUtils.getBooleanPref(
            prefs,
            getResources(),
            R.string.pref_has_performed_restore_key,
            R.bool.pref_has_performed_restore_default);

    // Training should show not again if the user has finished training or performed restore.
    if (hasPerformedRestore || (!isFirstTimeUser() && hasTrainingFinishedByUser())) {
      return false;
    }

    final int touchscreenState = getResources().getConfiguration().touchscreen;

    return touchscreenState != Configuration.TOUCHSCREEN_NOTOUCH && supportsTouchScreen;
  }

  /** The SandFly tutorial was closed, so it doesn't open again when SandFly starts. */
  public void onTutorialClosed() {
    // Before the service is connected there are no preferences to read.
    if (prefs != null && ipcClientCallback != null && !hasTrainingFinishedByUser()) {
      ipcClientCallback.onTrainingFinish();
    }
  }

  public void showTutorial() {
    startActivity(TutorialInitiator.createFirstRunTutorialIntent(getApplicationContext()));
  }

  /** The first-run screen to open once the user unlocks, when SandFly started before that. */
  @Nullable private Intent firstRunIntentAfterUnlock;

  /**
   * Opens a first-run screen, such as the gesture choice or the tutorial, or opens it once the user
   * unlocks: before the first unlock after a restart, its activity can't start.
   */
  private void startFirstRunActivity(Intent intent) {
    if (UserManagerCompat.isUserUnlocked(this)) {
      startActivity(intent);
    } else {
      firstRunIntentAfterUnlock = intent;
    }
  }

  /**
   * Whether to ask, before the tutorial the first time SandFly starts on a touch screen, for
   * SandFly's gestures or VoiceOver's, or again when the dialog was left without a choice.
   */
  private boolean shouldAskGestureLayout() {
    return (isFirstTimeUser() || GestureLayout.isAskPending(prefs))
        && !GestureLayout.isChosen(prefs)
        && supportsTouchScreen
        && getResources().getConfiguration().touchscreen != Configuration.TOUCHSCREEN_NOTOUCH
        && !FormFactorUtils.isAndroidTv()
        && !FormFactorUtils.isAndroidWear()
        && !FormFactorUtils.isAndroidXr();
  }

  private void setFirstTimeUser(boolean newValue) {
    prefs.edit().putBoolean(PREF_FIRST_TIME_USER, newValue).apply();
  }

  private boolean isFirstTimeUser() {
    return prefs.getBoolean(PREF_FIRST_TIME_USER, true);
  }

  void setTrainingFinished(boolean newValue) {
    prefs
        .edit()
        .putBoolean(PREF_HAS_TRAINING_FINISHED, newValue)
        .putBoolean(PREF_HAS_ONBOARDING_FINISHED, newValue)
        .apply();
  }

  /**
   * Updates TalkBack-exit watermark UI if needed.
   *
   * <ul>
   *   <li>Show watermark when training is not confirmed finished by user but training lifecycle
   *       ends,
   *   <li>Hide watermark if user turns off show watermark preference when it shows,
   *   <li>Hide watermark if user performs any TalkBack action on TalkBack menu when it shows,
   * </ul>
   */
  void updateSandFlyExitWatermark() {
    if (!SandFlyFeatureSupport.supportSandFlyExitBanner(this)) {
      return;
    }
    // Show or hide by preference.
    if (getBooleanPref(
        R.string.pref_show_exit_watermark_key, R.bool.pref_show_exit_watermark_default)) {
      sandFlyExitController.showSandFlyExitWatermark();
      analytics.sendMistriggerAndAliveTimeLog(EVENT_SHOW_SANDFLY_EXIT_WATERMARK.getIndex());
    } else {
      sandFlyExitController.hideSandFlyExitWatermark();
    }
  }

  boolean hasTrainingFinishedByUser() {
    return prefs.getBoolean(PREF_HAS_TRAINING_FINISHED, false);
  }

  private void updateSandFlyEnabledCount() {
    String enabledCountKey = getString(R.string.sandfly_enabled_count);
    int enabledCount = prefs.getInt(enabledCountKey, 0) + 1;
    prefs.edit().putInt(enabledCountKey, enabledCount).apply();
  }

  /** Stores TalkBack user usage when service is on unbind. */
  private void storeSandFlyUserUsage() {
    if (ipcClientCallback == null) {
      return;
    }
    // Log if TalkBack is off during training by accessibility shortcut.
    if (ipcClientCallback.isTrainingRecentActive()
        && !ipcClientCallback.hasRequestDisableSandFlyFromMistrigger) {
      analytics.sendMistriggerAndAliveTimeLog(TYPE_ACCESSIBILITY_SHORTCUT.getIndex());
    }

    if (ipcClientCallback.hasTrainingPageSwitched) {
      prefs.edit().putBoolean(getString(R.string.has_training_page_switched), true).apply();
    }
    prefs
        .edit()
        .putLong(getString(R.string.sandfly_off_timestamp), System.currentTimeMillis())
        .apply();
  }

  /**
   * User requests to disable TalkBack by two-finger press and long hold for 5 secs. When TalkBack
   * restarts next time, it will show tutorial again.
   */
  public void requestDisableSandFlyBySandFlyExitBanner() {
    if (!sandFlyExitController.isSandFlyExitWatermarkShown()) {
      return;
    }
    requestDisableSandFly(TYPE_SANDFLY_EXIT_WATERMARK.getIndex());
  }

  public void showDisableSandFlyDialog() {
    disableSandFlyDialog.setOnSandFlyDisableListener(this::turnOff);
    disableSandFlyDialog.showDialog();
  }

  /** Turns SandFly off, after giving touch handling back to Android. */
  public void turnOff() {
    releaseTouchHandling();
    disableSelf();
  }

  /**
   * Gives touch handling back to Android: ends SandFly's own gesture detection and clears its
   * passthrough regions. Android keeps the gesture detection flag for the touch screen after SandFly
   * is turned off while another accessibility service still uses touch input, so a screen reader
   * turned on next would get no gestures. This works only while Android is still connected to
   * SandFly, which it may no longer be by the time {@link #onUnbind} runs.
   *
   * @return whether Android was still connected
   */
  private boolean releaseTouchHandling() {
    // Android returns no service info once it has disconnected the service.
    boolean connected = getServiceInfo() != null;
    stopOtherTouchServices();
    if (shouldUseSandFlyGestureDetection()) {
      unregisterGestureDetection();
    }
    if (connected && VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      for (Display display : WindowUtils.getAllDisplays(getApplicationContext())) {
        setTouchExplorationPassthroughRegion(display.getDisplayId(), new Region());
        setGestureDetectionPassthroughRegion(display.getDisplayId(), new Region());
      }
    }
    LogUtils.i(
        TAG,
        connected
            ? "Touch handling given back to Android"
            : "Android had already disconnected SandFly; touch handling not given back");
    return connected;
  }

  /**
   * User requests to disable TalkBack. And it will enter tutorial when TalkBack restarts.
   *
   * @param type that turns off TalkBack
   */
  void requestDisableSandFly(int type) {
    LogUtils.d(TAG, "mis-triggering: requestDisableTalkBack  type=%d", type);
    ipcClientCallback.hasRequestDisableSandFlyFromMistrigger = true;
    analytics.sendMistriggerAndAliveTimeLog(type);
    setTrainingFinished(false);
    turnOff();
  }

  private boolean skipShowingTutorialInLaunching() {
    return getResources().getBoolean(R.bool.skip_tutorial_in_launching);
  }

  /**
   * Reloads the settings for preference changes: at once for a lone change, and once for all the
   * changes that follow it before the main thread gets to the next one.
   */
  private final Handler preferenceReloadHandler = new Handler(Looper.getMainLooper());

  private final CoalescedReload preferenceReload =
      new CoalescedReload(
          runnable -> {
            preferenceReloadHandler.post(runnable);
            return Unit.INSTANCE;
          },
          runnable -> {
            preferenceReloadHandler.removeCallbacks(runnable);
            return Unit.INSTANCE;
          },
          keys -> {
            reloadPreferences(
                CoalescedReload.keyFor(keys, getString(R.string.pref_cache_keyboard_keys)));
            return Unit.INSTANCE;
          });

  /** Reloads preferences whenever their values change. */
  private final OnSharedPreferenceChangeListener sharedPreferenceChangeListener =
      (prefs, key) -> {
        LogUtils.d(TAG, "A shared preference changed: %s", key);
        PreferenceChangeLog.onChanged(key);
        // The prepared announcements may have been worked out with the setting as it was, such as
        // a verbosity setting changed from the reading controls.
        PreparedFocusSpeech.clear("setting changed");
        // Skip reloadPreferences to avoid the additional of Talkback re-configuration for some
        // settings changes.
        if (getString(R.string.pref_previous_global_window_animation_scale_key).equals(key)
            || getString(R.string.sandfly_enabled_count).equals(key)
            || getString(R.string.sandfly_off_timestamp).equals(key)
            || PREF_HAS_TRAINING_FINISHED.equals(key)
            || PREF_HAS_ONBOARDING_FINISHED.equals(key)
            || DirectTouchSettings.PREF_SEEN.equals(key)
            || SelectorController.isCurrentSettingKey(this, key)) {
          return;
        }
        // Settings profiles write many settings at once, and reload them once afterwards.
        if (SettingsProfiles.isWriting()) {
          return;
        }
        preferenceReload.onChanged(key);
      };

  /**
   * Reloads the settings after settings profiles changed them, and the keyboard shortcuts when
   * [keyboard] ones changed.
   */
  public void onSettingsProfilesApplied(boolean keyboard) {
    // The gestures skip the settings that profiles write, and are loaded here once instead.
    if (gestureShortcutMapping != null) {
      gestureShortcutMapping.onSettingsProfilesApplied();
    }
    if (serviceState == ServiceStateListener.SERVICE_STATE_INACTIVE) {
      return;
    }
    PreparedFocusSpeech.clear("settings profile");
    reloadPreferences();
    if (keyboard && keyComboManager != null) {
      keyComboManager.refreshKeyComboModel();
    }
  }

  public void onLockedBootCompleted(EventId eventId) {
    if (serviceState == ServiceStateListener.SERVICE_STATE_INACTIVE) {
      // onServiceConnected has not completed yet. We need to defer the boot completion
      // callback until after onServiceConnected has run.
      lockedBootCompletedPending = true;
    } else {
      // onServiceConnected has already completed, so we should run the callback now.
      onLockedBootCompletedInternal();
    }
  }

  private void onLockedBootCompletedInternal() {
    // Update TTS quietly.
    // If the TTS changes here, it is probably a non-FBE TTS that didn't appear in the TTS
    // engine list when TalkBack initialized during system boot, so we want the change to be
    // invisible to the user.
    pipeline.onBoot(/* quiet= */ true);
    checkUnlockedBoot();
  }

  /**
   * Runs onUnlockedBootCompleted() as soon as the user is unlocked. BOOT_COMPLETED comes after the
   * rest of the boot's broadcasts, many seconds later on a slow device, and until then Backtalk
   * speaks with the engine it could use while locked instead of the user's own.
   */
  private void checkUnlockedBoot() {
    if (unlockedBootCompleted) {
      return;
    }
    if (UserManagerCompat.isUserUnlocked(this)) {
      onUnlockedBootCompleted();
    } else {
      unlockedBootHandler.postDelayed(checkUnlockedBoot, 1000);
    }
  }

  public void onUnlockedBootCompleted() {
    if (unlockedBootCompleted) {
      return;
    }
    unlockedBootCompleted = true;
    unlockedBootHandler.removeCallbacks(checkUnlockedBoot);
    if (firstRunIntentAfterUnlock != null) {
      Intent firstRun = firstRunIntentAfterUnlock;
      firstRunIntentAfterUnlock = null;
      startActivity(firstRun);
    }
    // Update TTS and allow announcement.
    // If the TTS changes here, it is probably a non-FBE TTS that is available after the user
    // unlocks their phone. In this case, the user heard Google TTS at the lock screen, so we
    // should let them know that we're using their preferred TTS now.
    if (pipeline != null) {
      // pipeline can be null if a Boot Complete event arrives in between invocations of onCreated
      // and onServiceConnected.
      pipeline.onBoot(/* quiet= */ false);
      // The usual rate, pitch and volume replace the ones set for before the first unlock.
      applySpeechRateAndPitch();
      pipeline.setSpeechVolume(userSpeechVolume());
    }

    if (labelManager != null) {
      labelManager.onUnlockedBoot();
    }

    if (imageCaptioner != null) {
      imageCaptioner.onUnlockedBoot();
    }

    startScripts();
  }

  private void startScripts() {
    if (pipeline != null && speechController != null) {
      SpeechControl.attach(this, pipeline.getFeedbackReturner(), speechController);
      NotificationReader.attach(
          this,
          pipeline.getFeedbackReturner(),
          () -> speechController.stopUtteranceGroup(SpeechController.UTTERANCE_GROUP_NOTIFICATIONS),
          completedAction -> {
            speechController.stopItem(completedAction);
            return kotlin.Unit.INSTANCE;
          },
          () -> speechController.isSpeaking(),
          // What silences SandFly's own speech silences the notification voice too, and nothing is
          // said while SandFly is paused.
          (overMedia, duringCalls) ->
              speechController.isMute()
                  || speechController.getShouldSilentSpeech()
                  || PauseController.isPaused()
                  || (!duringCalls && isPhoneCallActive())
                  || isMicrophoneActiveAndHeadphoneOff()
                  || isSsbActive()
                  || (!overMedia && isAudioPlaybackActive()),
          () -> isTouchInteracting);
      // The result of commands can be said in a voice profile, which the notification reader sets up.
      speechController.setCommandVoice(NotificationReader.commandVoice);
      speechController.setPopupVoice(NotificationReader.popupVoice);
      speechController.setKeyboardEchoVoice(NotificationReader.keyboardEchoVoice);
      speechController.setCallerVoice(NotificationReader.callerVoice);
      NotificationListService.onSandFlyStarted(this);
    }
    if (scriptHost != null || pipeline == null || !UserManagerCompat.isUserUnlocked(this)) {
      return;
    }
    scriptHost =
        ScriptHostFactory.create(
            this,
            pipeline.getFeedbackReturner(),
            () -> {
              if (pauseController != null) {
                pauseController.resume();
              }
            },
            new ScriptServicesImpl());
    Scripts.setHost(scriptHost);
    if (scriptHost != null) {
      scriptHost.onPausedChanged(PauseController.isPaused());
    }
  }

  /** Returns the text of the last phrase spoken, as Copy last spoken phrase copies it, or null. */
  public @Nullable String getLastSpokenText() {
    FeedbackItem last = speechController == null ? null : speechController.getLastUtterance();
    if (last == null) {
      return null;
    }
    CharSequence text =
        EmojiSpeech.restoreOriginalText(SpannableUtils.getCopyableText(last.getAggregateText()));
    return text == null ? null : text.toString().trim();
  }

  /** Runs the command saved as {@code value}, as a gesture assigned to it would. */
  public boolean performCommand(String value) {
    if (gestureController == null) {
      return false;
    }
    gestureController.performAction(value, EVENT_ID_UNTRACKED);
    return true;
  }

  /**
   * Runs the command saved as {@code value}, with Copy and Add to clipboard copying {@code target}
   * rather than the item focused now.
   */
  public boolean performCommandOn(String value, @Nullable AccessibilityNodeInfoCompat target) {
    if (gestureController == null) {
      return false;
    }
    gestureController.performActionOn(value, target, EVENT_ID_UNTRACKED);
    return true;
  }

  /** Runs the command saved as {@code value} for a script or macro. */
  public boolean performAutomatedCommand(String value) {
    if (gestureController == null) {
      return false;
    }
    gestureController.performAutomatedAction(value, EVENT_ID_UNTRACKED);
    return true;
  }

  /** What scripts reach in SandFly beyond feedback. */
  private class ScriptServicesImpl implements ScriptServices {
    @Override
    public boolean runCommand(String value) {
      return performAutomatedCommand(value);
    }

    @Override
    public void stopSpeech() {
      if (speechController != null) {
        speechController.interrupt(/* stopTtsSpeechCompletely= */ true);
      }
    }

    @Override
    public boolean isSpeaking() {
      return speechController != null && speechController.isSpeaking();
    }

    @Override
    public boolean isPassThroughActive() {
      return pipeline != null
          && pipeline.getActorState().getPassThroughModeState().isPassThroughModeActive();
    }

    @Override
    public @Nullable String lastSpeech() {
      return getLastSpokenText();
    }

    @Override
    public void showBraille(CharSequence text) {
      if (brailleDisplay == null) {
        return;
      }
      @SuppressWarnings("deprecation") // The constructor that replaces it needs Android 11.
      AccessibilityEvent event = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_ANNOUNCEMENT);
      event.setPackageName(getPackageName());
      event.setEventTime(SystemClock.uptimeMillis());
      event.getText().add(text);
      brailleDisplay.onAccessibilityEvent(event);
    }
  }

  public void onShutDown() {
    PowerCommands.onShutDown();
    if (shouldLogAliveTime()) {
      analytics.sendAliveTimeLog();
    }
    if (sandFlyExitController != null) {
      sandFlyExitController.onShutDown();
    }
  }

  private boolean shouldLogAliveTime() {
    // Mis-trigger log also record the alive time as well. This method is for only log alive time
    // individually so ignore the case mis-trigger has logged.
    return ipcClientCallback != null
        && !ipcClientCallback.isTrainingRecentActive()
        && !ipcClientCallback.hasRequestDisableSandFlyFromMistrigger;
  }

  @Override
  public void uncaughtException(Thread thread, Throwable ex) {
    try {
      if (dimScreenController != null) {
        dimScreenController.shutdown();
      }

      if (menuManager != null && menuManager.isMenuShowing()) {
        menuManager.dismissAll();
      }
    } catch (Exception e) {
      // Do nothing.
    } finally {
      if (systemUeh != null
          && getServiceState() != ServiceStateListener.SERVICE_STATE_SHUTTING_DOWN) {
        systemUeh.uncaughtException(thread, ex);
      } else {
        // There is either no default exception handler available, or the service is in the middle
        // of shutting down.
        // If the service is in the middle of shutting down exceptions would cause the service to
        // crash.
        LogUtils.e(TAG, "Received exception while shutting down.", ex);
      }
    }
  }

  public void setTestingListener(SandFlyListener testingListener) {
    accessibilityEventProcessor.setTestingListener(testingListener);
  }

  public InputModeTracker getInputModeTracker() {
    return inputModeTracker;
  }

  public void registerSandFlyExitEventListener() {
    if (sandFlyExitController != null) {
      addEventListener(sandFlyExitController);
    }
  }

  public void unregisterSandFlyExitEventListener() {
    if (sandFlyExitController != null) {
      postRemoveEventListener(sandFlyExitController);
    }
  }

  /** Returns the collection state. */
  public CollectionState getCollectionState() {
    return collectionState;
  }

  /** Runnable to run after announcing "TalkBack off". */
  private static final class DisableSandFlyCompleteAction implements UtteranceCompleteRunnable {
    boolean isDone = false;

    @Override
    public void run(int status) {
      synchronized (DisableSandFlyCompleteAction.this) {
        isDone = true;
        DisableSandFlyCompleteAction.this.notifyAll();
      }
    }
  }

  /** Notifier notifies when TalkBack state changed. */
  public static class SandFlyServiceStateNotifier {
    private final Set<SandFlyServiceStateChangeListener> serviceStateChangeListeners;
    private static SandFlyServiceStateNotifier serviceStateChangeNotifier;

    public static SandFlyServiceStateNotifier getInstance() {
      if (serviceStateChangeNotifier == null) {
        serviceStateChangeNotifier = new SandFlyServiceStateNotifier();
      }
      return serviceStateChangeNotifier;
    }

    private SandFlyServiceStateNotifier() {
      serviceStateChangeListeners = ConcurrentHashMap.newKeySet();
    }

    private void notifySandFlyServiceStateChanged(boolean enabled) {
      for (SandFlyServiceStateChangeListener serviceStateChangeListener :
          serviceStateChangeListeners) {
        serviceStateChangeListener.onServiceStateChange(enabled);
      }
    }

    public void registerSandFlyServiceStateChangeListener(
        SandFlyServiceStateChangeListener listener) {
      serviceStateChangeListeners.add(listener);
    }

    public void unregisterSandFlyServiceStateChangeListener(
        SandFlyServiceStateChangeListener listener) {
      serviceStateChangeListeners.remove(listener);
    }

    /** Notifies SandFlyService state changed events. */
    public interface SandFlyServiceStateChangeListener {
      /** Callbacks when SandFlyService state changed. */
      void onServiceStateChange(boolean isServiceActive);
    }
  }

  private void resetTouchExplorePassThrough() {
    if (FeatureSupport.supportPassthrough()) {
      if (isBrailleKeyboardActivated()) {
        return;
      }
      pipeline
          .getFeedbackReturner()
          .returnFeedback(
              Performance.EVENT_ID_UNTRACKED, Feedback.passThroughMode(DISABLE_PASSTHROUGH));
    }
  }

  /**
   * Gives two-finger swipes to SandFly while Quick Tasks or NVDA Remote gesture keys with a
   * two-finger swipe are on, and back to the app when they end, where Handle two-finger swipes in
   * SandFly is off and Android detects the gestures. SandFly's own gesture detection switches at
   * the first finger of each touch. Main thread.
   */
  public void updateTwoFingerSwipesTaken() {
    onQuickTasksTakeTwoFingerSwipes(QuickTasks.takesTwoFingerSwipes());
  }

  private void onQuickTasksTakeTwoFingerSwipes(boolean taking) {
    taking = taking || GestureKeys.takesTwoFingerSwipes();
    if (prefs == null
        || !FeatureSupport.isMultiFingerGestureSupported()
        || shouldUseSandFlyGestureDetection()
        || GestureLayout.handlesTwoFingerSwipes(prefs)) {
      return;
    }
    requestServiceFlag(AccessibilityServiceInfo.FLAG_REQUEST_2_FINGER_PASSTHROUGH, !taking);
  }

  protected boolean shouldUseSandFlyGestureDetection() {
    if (!FeatureSupport.supportGestureDetection()) {
      return false;
    }
    if (useServiceGestureDetection == null) {
      SharedPreferences sharedPreferences = SharedPreferencesUtils.getSharedPreferences(this);
      useServiceGestureDetection =
          sharedPreferences.getBoolean(
              getString(R.string.pref_talkback_gesture_detection_key),
              getResources().getBoolean(R.bool.pref_talkback_gesture_detection_default));
    }
    return useServiceGestureDetection;
  }

  private void registerGestureDetection() {
    AccessibilityServiceInfo info = getServiceInfo();
    if (info != null) {
      // When gesture detection's enabled in the service side, FLAG_SERVICE_HANDLES_DOUBLE_TAP
      // will be set. And it won't be changed during the life time of service. Otherwise the touch
      // interaction controller will be affected.
      boolean changed = (info.flags & FLAG_SERVICE_HANDLES_DOUBLE_TAP) == 0;
      info.flags |= FLAG_SERVICE_HANDLES_DOUBLE_TAP;
      setServiceInfoKeepingPassthrough(info);
      if (changed) {
        forgetTouchInteraction("touch exploration set up again");
      }
    }

    List<Display> displays = WindowUtils.getAllDisplays(getApplicationContext());
    for (Display display : displays) {
      registerGestureDetectionOnDisplay(display);
    }
    SyntheticTouches.setDetectionRegistered(displayIdToTouchInteractionMonitors.size() != 0);
    registerGestureDetectionDisplayListener();
  }

  /**
   * Sets up gesture detection on one display, unless it is set up there already.
   *
   * @return whether gesture detection is set up on the display
   */
  @SuppressLint("NewApi")
  private boolean registerGestureDetectionOnDisplay(Display display) {
    int displayId = display.getDisplayId();
    if (displayIdToTouchInteractionMonitors.get(displayId) != null) {
      return true;
    }
    @Nullable TouchInteractionController touchInteractionController =
        getTouchInteractionController(displayId);
    if (touchInteractionController == null) {
      return false;
    }
    TouchInteractionMonitor touchInteractionMonitor =
        new TouchInteractionMonitor(
            display,
            prefs,
            touchInteractionController,
            this,
            primesController,
            new TouchExplorationModeFailureReporter(analytics),
            this::provisionTouchExplore,
            this::onGestureDebug);
    touchInteractionMonitor.setMultiFingerGesturesEnabled(true);
    touchInteractionMonitor.setTwoFingerPassthroughEnabled(
        !GestureLayout.handlesTwoFingerSwipes(prefs));
    touchInteractionMonitor.setServiceHandlesDoubleTap(true);
    // The controller calls the monitor on the main thread as each event comes in, in order with
    // the timeouts that gesture detection counts there. The executor runs it there at once. It
    // must not be null: Android's unregisterCallback reports a callback with a null executor as
    // not registered and then leaves the touch screen's gesture detection flag set, so the next
    // screen reader gets no touches.
    touchInteractionController.registerCallback(Runnable::run, touchInteractionMonitor);
    displayIdToTouchInteractionMonitors.put(displayId, touchInteractionMonitor);
    userInterface.registerListener(touchInteractionMonitor);
    LogUtils.i(TAG, "Enabling service gesture detection on display %d", displayId);
    return true;
  }

  /** Stops gesture detection on one display, if it is set up there. */
  @SuppressLint("NewApi")
  private void unregisterGestureDetectionOnDisplay(int displayId) {
    TouchInteractionMonitor touchInteractionMonitor =
        displayIdToTouchInteractionMonitors.get(displayId);
    if (touchInteractionMonitor == null) {
      return;
    }
    userInterface.unregisterListener(touchInteractionMonitor);
    touchInteractionMonitor.stop();
    @Nullable TouchInteractionController touchInteractionController =
        getTouchInteractionController(displayId);
    if (touchInteractionController != null) {
      touchInteractionController.unregisterCallback(touchInteractionMonitor);
    }
    displayIdToTouchInteractionMonitors.remove(displayId);
    LogUtils.i(TAG, "Disabling service gesture detection on display %d", displayId);
  }

  /**
   * Listens for displays that appear or change after gesture detection was set up. When SandFly
   * starts with a flip phone open, such as a Galaxy Z Flip, its cover screen gets no gesture
   * detection then, so touching the cover screen once the phone is closed speaks nothing. The
   * cover screen is set up when it appears or changes, as when the phone is closed.
   */
  private void registerGestureDetectionDisplayListener() {
    if (gestureDetectionDisplayListener != null) {
      return;
    }
    DisplayManager displayManager = getSystemService(DisplayManager.class);
    if (displayManager == null) {
      return;
    }
    gestureDetectionDisplayListener =
        new DisplayManager.DisplayListener() {
          @Override
          public void onDisplayAdded(int displayId) {
            addGestureDetectionOnDisplay(displayId);
          }

          @Override
          public void onDisplayChanged(int displayId) {
            addGestureDetectionOnDisplay(displayId);
          }

          @Override
          public void onDisplayRemoved(int displayId) {
            unregisterGestureDetectionOnDisplay(displayId);
            SyntheticTouches.setDetectionRegistered(
                displayIdToTouchInteractionMonitors.size() != 0);
          }
        };
    displayManager.registerDisplayListener(
        gestureDetectionDisplayListener, new Handler(Looper.getMainLooper()));
  }

  private void unregisterGestureDetectionDisplayListener() {
    if (gestureDetectionDisplayListener == null) {
      return;
    }
    DisplayManager displayManager = getSystemService(DisplayManager.class);
    if (displayManager != null) {
      displayManager.unregisterDisplayListener(gestureDetectionDisplayListener);
    }
    gestureDetectionDisplayListener = null;
  }

  /** Sets up gesture detection on a display that appeared or changed, if it has none yet. */
  private void addGestureDetectionOnDisplay(int displayId) {
    // Displays change often, as when their brightness or refresh rate changes, so a display that
    // has gesture detection already is skipped first.
    if (displayIdToTouchInteractionMonitors.get(displayId) != null
        || !isServiceActive()
        || !shouldUseSandFlyGestureDetection()) {
      return;
    }
    DisplayManager displayManager = getSystemService(DisplayManager.class);
    @Nullable Display display =
        (displayManager == null) ? null : displayManager.getDisplay(displayId);
    if (display != null && registerGestureDetectionOnDisplay(display)) {
      SyntheticTouches.setDetectionRegistered(true);
    }
  }

  /**
   * The display of a {@link AccessibilityEvent#TYPE_GESTURE_DETECTION_START} event whose display
   * is {@code eventDisplayId}. Android clears the window of touch and gesture events, so it can't
   * tell their display and leaves it {@link Display#INVALID_DISPLAY}; such an event is taken as
   * being on the default display.
   */
  @VisibleForTesting
  static int gestureEventDisplayId(int eventDisplayId) {
    return eventDisplayId == Display.INVALID_DISPLAY ? Display.DEFAULT_DISPLAY : eventDisplayId;
  }

  /**
   * Sets up gesture detection again, after Android set up touch handling again and dropped it, as
   * when another accessibility service is turned off.
   */
  private void refreshGestureDetection() {
    if (isServiceActive() && shouldUseSandFlyGestureDetection()) {
      unregisterGestureDetection();
      registerGestureDetection();
    }
  }

  /**
   * Sets up gesture detection again after another service that explores by touch turned off: its
   * release of gesture detection leaves Android detecting gestures, so gestures that only SandFly
   * detects stop working.
   */
  private void onOtherTouchServiceOff() {
    if (displayIdToTouchInteractionMonitors.size() == 0) {
      return;
    }
    LogUtils.i(TAG, "Another service that explores by touch is off; setting up gestures again");
    refreshGestureDetection();
  }

  private void stopOtherTouchServices() {
    if (VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && otherTouchServices != null) {
      otherTouchServices.stop();
      otherTouchServices = null;
    }
  }

  private void unregisterGestureDetection() {
    unregisterGestureDetectionDisplayListener();
    // By the displays that have gesture detection rather than the displays listed now, so that a
    // display that is no longer listed is stopped too.
    while (displayIdToTouchInteractionMonitors.size() > 0) {
      unregisterGestureDetectionOnDisplay(displayIdToTouchInteractionMonitors.keyAt(0));
    }
    SyntheticTouches.setDetectionRegistered(false);
  }

  /** Reads the new items of the lists in Read new items in lists, or null before it is set up. */
  public @Nullable ListReader getListReader() {
    return listReader;
  }

  /** App search for a physical keyboard, or null before it is set up. */
  public @Nullable KeyboardAppSearch getKeyboardAppSearch() {
    return keyboardAppSearch;
  }

  /** Speaks the changes of the monitored item, or null before it is set up. */
  public @Nullable ItemMonitor getItemMonitor() {
    return itemMonitor;
  }

  /** Public for the SandFly AI module, which runs outside this package. */
  public Pipeline.@Nullable FeedbackReturner getFeedbackReturner() {
    if (pipeline != null) {
      return pipeline.getFeedbackReturner();
    }
    return null;
  }

  public @Nullable Statistics getPerformanceStatisticsByLabelAndStageId(
      String label, @StageId int stageId) {
    return Performance.getInstance().getStatisticsByLabelAndStageId(label, stageId);
  }

  final DumpComponent componentNodeHierarchy =
      new DumpComponent(
          "node_hierarchy",
          "dump the node hierarchy of the current layout as TalkBack perceives them (DEBUG mode"
              + " only)",
          getConditionDefaultVerboseOnly(),
          dumpLogger -> {
            if (!IS_DEBUG_BUILD) {
              dumpLogger.log("Can not dump information for node_hierarchy in a non-debug type.");
              return Unit.INSTANCE;
            }
            dumpLogger.log("Current Node Hierarchy:");
            TreeDebug.logNodeTreesOnAllDisplays(this, dumpLogger);
            dumpLogger.log("");
            return Unit.INSTANCE;
          });
  final DumpComponent componentBasicInfo =
      new DumpComponent(
          "basic_info",
          "dump the basic information of the TalkBackService",
          dumpLogger -> {
            dumpBasicInfo(dumpLogger);
            return Unit.INSTANCE;
          });
  final DumpComponent componentDevInfo =
      new DumpComponent(
          "dev_info",
          "dump the developer information of the TalkBackService",
          dumpLogger -> {
            dumpDevInfo(dumpLogger);
            return Unit.INSTANCE;
          });
  final DumpComponent componentGestureMapping =
      new DumpComponent(
          "gesture_mapping",
          "dump the gesture mapping in the TalkBackService settings",
          dumpLogger -> {
            dumpGestureMapping(dumpLogger);
            return Unit.INSTANCE;
          });
  final DumpComponent componentCompositorState =
      new DumpComponent(
          "compositor_state",
          "dump the compositor state relevant to the feedback and its control logic of the"
              + " TalkBackService",
          dumpLogger -> {
            dumpCompositorState(dumpLogger);
            return Unit.INSTANCE;
          });
  final DumpComponent componentSpeechController =
      new DumpComponent(
          "speech_controller",
          "dump the supported languages in the speech controller",
          dumpLogger -> {
            dumpSpeechController(dumpLogger);
            return Unit.INSTANCE;
          });
  final DumpComponent componentPerfMetrics =
      new DumpComponent(
          "perf_metrics",
          "dump the metrics from the performance recorder",
          getConditionGivenArgs(),
          dumpLogger -> {
            Performance.getInstance().dump(dumpLogger);
            return Unit.INSTANCE;
          });
  final DumpComponent componentPerfMetricsClear =
      new DumpComponent(
          "clear_perf_metrics",
          "clear the metrics in the performance recorder",
          getConditionGivenArgs(),
          dumpLogger -> {
            Performance.getInstance().clearAllStatsAndRecords(dumpLogger);
            return Unit.INSTANCE;
          });
  final DumpComponent componentSpeechCache =
      new DumpComponent(
          "speech_cache",
          "dump the window title of the cached speech",
          getConditionDefault(),
          dumpLogger -> {
            if (speechCacheController != null) {
              speechCacheController.dump(dumpLogger);
            }
            return Unit.INSTANCE;
          });
  final DumpComponent componentHelp =
      new DumpComponent(
          "help",
          "show the help message",
          getConditionGivenArgs(),
          dumpLogger -> {
            dumpLogger.log("adb shell dumpsys activity service TalkBackService [components...]");
            dumpLogger.log("");
            dumpLogger.log(
                "usage1: `adb shell dumpsys activity service TalkBackService` - no parameter"
                    + " request would dump all DEFAULT components");
            dumpLogger.log(
                "usage2: `adb shell dumpsys activity service TalkBackService help` - show the help"
                    + " message");
            dumpLogger.log(
                "usage3: `adb shell dumpsys activity service TalkBackService help basic_info` -"
                    + " show the help message and the basic information of the TalkBack");
            dumpLogger.log("");
            for (DumpComponent component : this.dumpComponents) {
              dumpLogger.log(
                  "%s: %s\n  %s",
                  component.component1(), component.conditionToString(), component.component2());
            }
            return Unit.INSTANCE;
          });
  private ImmutableList<DumpComponent> dumpComponents = null;

  protected void inflateDumpComponents(List<DumpComponent> outDumpComponentList) {
    dumpComponents =
        ImmutableList.sortedCopyOf(
            Comparator.comparing(DumpComponent::component1),
            Stream.of(
                    componentBasicInfo,
                    componentCompositorState,
                    componentDevInfo,
                    componentGestureMapping,
                    componentHelp,
                    componentNodeHierarchy,
                    componentPerfMetrics,
                    componentPerfMetricsClear,
                    componentSpeechController,
                    componentSpeechCache)
                .collect(toCollection(() -> outDumpComponentList)));
  }

  @Override
  protected void dump(FileDescriptor fd, PrintWriter writer, String[] args) {
    super.dump(fd, writer, args);
    if (dumpComponents == null) {
      writer.println("TalkBackService hasn't been initialized due to null dumpComponents.");
      return;
    }
    writer.println(
        "============ Talkback Service Dump: args=" + TextUtils.join(",", args) + " ============");

    Set<String> argsSet = new HashSet<>(Arrays.asList(args));
    Logger dumpLogger = (format, formatArgs) -> writer.println(String.format(format, formatArgs));

    SandFlyServiceDumpHelper.dump(dumpLogger, argsSet, dumpComponents);
  }

  private void dumpGestureMapping(Logger dumpLogger) {
    if (gestureShortcutMapping != null) {
      gestureShortcutMapping.dump(dumpLogger);
    }
  }

  private void dumpCompositorState(Logger dumpLogger) {
    if (globalVariables != null) {
      globalVariables.dump(dumpLogger);
    }
  }

  private void dumpSpeechController(Logger dumpLogger) {
    if (speechController != null) {
      Set<Locale> sandflyLanguages = speechController.state.getLanguages("TALKBACK");
      Set<Locale> selectToSpeakLanguages =
          (sandflyLanguages != null)
              ? null
              : speechController.state.getLanguages("SELECT_TO_SPEAK");
      if (sandflyLanguages == null && selectToSpeakLanguages == null) {
        sandflyLanguages = speechController.state.getLanguages();
      }
      speechController.dump(dumpLogger, sandflyLanguages);
    }
  }

  private void dumpBasicInfo(Logger dumpLogger) {
    dumpLogger.log("TalkBackService basic information: ");
    dumpLogger.log("  versionName=" + PackageManagerUtils.getVersionName(this));
    dumpLogger.log("  versionCode=" + PackageManagerUtils.getVersionCode(this));
    dumpLogger.log("  LogUtils.getLogLevel=" + LogUtils.getLogLevelName());
    dumpLogger.log("  Build.VERSION.SDK_INT=" + VERSION.SDK_INT);
    dumpLogger.log(
        "  BuildConfig.DEBUG=" + io.github.aaron_gh.sandfly.utils.BuildConfig.DEBUG);
    dumpLogger.log("  Flags.BUILD_TYPE=" + Flags.BUILD_TYPE);
    dumpLogger.log("  MaterialFlags.BUILD_TYPE=" + MaterialFlags.BUILD_TYPE);
    dumpLogger.log("");
  }

  private void dumpDevInfo(Logger dumpLogger) {
    dumpLogger.log("TalkBackService developer information: ");
    SharedPreferences sharedPreferences = prefs;
    if (sharedPreferences == null) {
      dumpLogger.log(
          "  TalkBackService hasn't been connected and SharedPreferences hasn't been initialized.");
      return;
    }
    Resources res = getResources();
    dumpLogger.log(
        String.format(
            "  %s=%b",
            res.getString(R.string.title_pref_diagnosis_mode),
            SharedPreferencesUtils.getBooleanPref(
                prefs, res, R.string.pref_diagnosis_mode_key, R.bool.pref_diagnosis_mode_default)));
    dumpLogger.log(
        String.format(
            "  %s=%b",
            res.getString(R.string.title_pref_tts_overlay),
            SharedPreferencesUtils.getBooleanPref(
                prefs, res, R.string.pref_tts_overlay_key, R.bool.pref_tts_overlay_default)));
    dumpLogger.log(
        String.format(
            "  %s=%b",
            res.getString(R.string.title_pref_sandfly_gesture_detection),
            SharedPreferencesUtils.getBooleanPref(
                prefs,
                res,
                R.string.pref_talkback_gesture_detection_key,
                R.bool.pref_talkback_gesture_detection_default)));
    dumpLogger.log(
        String.format(
            "  %s=%b",
            res.getString(R.string.title_pref_multiple_gesture_set),
            SharedPreferencesUtils.getBooleanPref(
                prefs,
                res,
                R.string.pref_multiple_gesture_set_key,
                R.bool.pref_multiple_gesture_set_default)));
    dumpLogger.log(
        String.format(
            "  %s=%b",
            res.getString(R.string.title_pref_echo_recognized_text_speech),
            SharedPreferencesUtils.getBooleanPref(
                prefs,
                res,
                R.string.pref_echo_recognized_text_speech_key,
                R.bool.pref_echo_recognized_text_default)));
    dumpLogger.log(
        String.format(
            "  %s=%b",
            res.getString(R.string.title_pref_performance_stats),
            SharedPreferencesUtils.getBooleanPref(
                prefs,
                res,
                R.string.pref_performance_stats_reflect_key,
                R.bool.pref_performance_stats_default)));
    dumpLogger.log(
        String.format(
            "  %s=%b",
            res.getString(R.string.title_pref_explore_by_touch),
            SharedPreferencesUtils.getBooleanPref(
                prefs,
                res,
                R.string.pref_explore_by_touch_reflect_key,
                R.bool.pref_explore_by_touch_default)));
    dumpLogger.log(
        String.format(
            "  %s=%b",
            res.getString(R.string.title_pref_tree_debug),
            SharedPreferencesUtils.getBooleanPref(
                prefs, res, R.string.pref_tree_debug_reflect_key, R.bool.pref_tree_debug_default)));
    dumpLogger.log(
        String.format(
            "  %s=%b",
            res.getString(R.string.title_pref_log_overlay),
            SharedPreferencesUtils.getBooleanPref(
                prefs, res, R.string.pref_log_overlay_key, R.bool.pref_log_overlay_default)));
    dumpLogger.log("");
  }

  /**
   * Whether [event], from a window of [windowType], counts as from an app's window, or from an
   * accessibility overlay, rather than from the keyboard, a system window or a System UI window
   * over the app. When its window can't be told, only the system UI's events count as not an app's.
   */
  private static boolean isAppWindowType(int windowType, AccessibilityEvent event) {
    return FrontAppWindows.countsAsApp(
        windowType, event.getPackageName(), () -> isSourceWindowFocused(event));
  }

  /** Whether the window of [event]'s source has input focus. */
  private static boolean isSourceWindowFocused(AccessibilityEvent event) {
    @Nullable AccessibilityNodeInfo source = AccessibilityEventUtils.getSource(event);
    @Nullable AccessibilityWindowInfo window = AccessibilityNodeInfoUtils.getWindow(source);
    return window != null && window.isFocused();
  }

  /**
   * Whether a window state change shows a window or pane, rather than reporting a change of text or
   * content inside one, such as the clock of vivo's System UI plugin every minute.
   */
  private static boolean showsWindow(AccessibilityEvent event) {
    int types = event.getContentChangeTypes();
    return types == AccessibilityEvent.CONTENT_CHANGE_TYPE_UNDEFINED
        || (types & AccessibilityEvent.CONTENT_CHANGE_TYPE_PANE_APPEARED) != 0;
  }

  /**
   * Whether a windows change may have changed the window in front: a window came or went, or
   * another became active or focused. Bounds, title and layer changes come in bursts and don't.
   */
  private static boolean changesFrontWindow(AccessibilityEvent event) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
      return true;
    }
    return (event.getWindowChanges()
            & (AccessibilityEvent.WINDOWS_CHANGE_ADDED
                | AccessibilityEvent.WINDOWS_CHANGE_REMOVED
                | AccessibilityEvent.WINDOWS_CHANGE_ACTIVE
                | AccessibilityEvent.WINDOWS_CHANGE_FOCUSED))
        != 0;
  }

  // The window frontAppPackage last found in front, whose package was then taken.
  private int lastFrontWindowId = -1;
  // The window the app in use was taken from: the window last found in front, or the window of
  // the last window state change that counted. -1 when not known.
  private int appWindowId = -1;
  // Whether appWindowId has been in the window list. A window state change can come before its
  // window is listed.
  private boolean appWindowSeen;
  // Whether the window frontAppPackage last found in front is one of SandFly's own overlays.
  private boolean frontAppIsOverlay;

  /**
   * Whether the active window is System UI's, such as the notification shade, quick settings or the
   * lock screen. These are system windows, which don't change the app in front, as closing them
   * sends no event for the app under them.
   */
  private boolean isSystemUiActive() {
    for (AccessibilityWindowInfo window : AccessibilityServiceCompatUtils.getWindows(this)) {
      if (window == null || !window.isActive()) {
        continue;
      }
      @Nullable AccessibilityNodeInfo root =
          AccessibilityWindowInfoUtils.getRootWithoutPrefetch(window);
      return root != null
          && AppGestures.SYSTEM_UI.contentEquals(String.valueOf(root.getPackageName()));
    }
    return false;
  }

  /** Takes the app in front from the window list, when it changed. */
  private void updateFrontApp() {
    @Nullable CharSequence frontApp = frontAppPackage();
    if (frontApp != null) {
      SpeechDictionary.onWindowShown(frontApp);
      AppGestures.onWindowShown(frontApp);
      SettingsProfiles.onAppShown(frontApp, frontAppIsOverlay);
      ClipboardHistoryOverlay.onAppWindowShown(frontApp);
      ScreenGrid.onAppWindowShown(frontApp);
      if (keyboardAppSearch != null) {
        keyboardAppSearch.onAppWindowShown(frontApp);
      }
      RecentApps.onAppShown(this, frontApp);
      if (!frontAppIsOverlay) {
        LeftTaskRemover.onAppShown(this, frontApp, /* ownScreen= */ true);
      }
    }
  }

  /**
   * The package of the app window in front: the active window if it is an app's or one of
   * SandFly's own overlays, else the focused app window. Null when neither is shown, or when
   * nothing changed: the window in front is the one the app in use was taken from, or the one last
   * found while the window of a later window state change is not yet listed or still shown. An
   * unknown window decides only until the next windows change. Recognized screen elements, other
   * services' overlays and System UI's application windows without input focus, such as for
   * magnification, are over the app, which stays the app in front.
   */
  @Nullable
  private CharSequence frontAppPackage() {
    @Nullable AccessibilityWindowInfo front = null;
    // The root of the window in front, when already asked for to check its package. Only the roots'
    // packages are read, so their descendants aren't fetched.
    @Nullable AccessibilityNodeInfo frontRoot = null;
    List<AccessibilityWindowInfo> windows = AccessibilityServiceCompatUtils.getWindows(this);
    boolean appWindowShown = false;
    for (AccessibilityWindowInfo window : windows) {
      if (window != null && window.getId() == appWindowId) {
        appWindowShown = true;
        break;
      }
    }
    for (AccessibilityWindowInfo window : windows) {
      if (window == null) {
        continue;
      }
      int type = window.getType();
      if (type != AccessibilityWindowInfo.TYPE_APPLICATION
          && type != AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY) {
        continue;
      }
      boolean candidate = window.isActive() || (front == null && window.isFocused());
      if (!candidate) {
        continue;
      }
      @Nullable AccessibilityNodeInfo candidateRoot = null;
      if (type == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY) {
        if (ScreenElements.isElementWindow(window.getId())) {
          continue;
        }
        candidateRoot = AccessibilityWindowInfoUtils.getRootWithoutPrefetch(window);
        if (candidateRoot == null
            || !TextUtils.equals(candidateRoot.getPackageName(), getPackageName())) {
          continue;
        }
      } else if (!window.isFocused()) {
        // System UI's windows that take no input, such as for magnification, are over the app.
        candidateRoot = AccessibilityWindowInfoUtils.getRootWithoutPrefetch(window);
        if (candidateRoot != null
            && !FrontAppWindows.countsAsApp(type, candidateRoot.getPackageName(), () -> false)) {
          continue;
        }
      }
      front = window;
      frontRoot = candidateRoot;
      if (window.isActive()) {
        break;
      }
    }
    if (front == null) {
      return null;
    }
    int frontId = front.getId();
    if (appWindowShown) {
      appWindowSeen = true;
    }
    // A window state change from another window, such as the SandFly menu's, decides until that
    // window is gone. Closing it sends no window state change for the app under it.
    if (frontId == appWindowId
        || (frontId == lastFrontWindowId
            && appWindowId != -1
            && (appWindowShown || !appWindowSeen))) {
      return null;
    }
    @Nullable AccessibilityNodeInfo root =
        frontRoot != null ? frontRoot : AccessibilityWindowInfoUtils.getRootWithoutPrefetch(front);
    @Nullable CharSequence packageName = root == null ? null : root.getPackageName();
    // A window just added can have no content yet; the next windows change asks again.
    if (packageName == null) {
      return null;
    }
    lastFrontWindowId = frontId;
    appWindowId = frontId;
    appWindowSeen = true;
    frontAppIsOverlay = front.getType() == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY;
    return packageName;
  }
}
