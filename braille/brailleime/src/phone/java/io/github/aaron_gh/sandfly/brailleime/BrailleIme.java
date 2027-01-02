/*
 * Copyright 2019 Google Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.brailleime;

import static io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences.BRAILLE_SHARED_PREFS_FILENAME;
import static io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences.getCurrentTypingLanguageType;
import static io.github.aaron_gh.sandfly.braille.common.ImeConnection.AnnounceType.NORMAL;
import static io.github.aaron_gh.sandfly.braille.common.ImeConnection.AnnounceType.SILENCE;
import static io.github.aaron_gh.sandfly.brailleime.Utils.collapseNotificationPanel;
import static io.github.aaron_gh.sandfly.brailleime.Utils.highlightSandFlySettings;
import static io.github.aaron_gh.sandfly.brailleime.tutorial.TutorialView.TutorialState.State.INTRO;
import static io.github.aaron_gh.sandfly.brailleime.tutorial.TutorialView.TutorialState.State.NONE;
import static io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils.isAccessibilityServiceEnabled;
import static io.github.aaron_gh.sandfly.utils.input.CursorGranularity.CHARACTER;
import static io.github.aaron_gh.sandfly.utils.input.CursorGranularity.LINE;
import static io.github.aaron_gh.sandfly.utils.input.CursorGranularity.PARAGRAPH;
import static io.github.aaron_gh.sandfly.utils.input.CursorGranularity.WORD;

import android.app.KeyguardManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.graphics.Region;
import android.inputmethodservice.InputMethodService;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Size;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import io.github.aaron_gh.sandfly.braille.common.BrailleCommonSandFlySpeaker;
import io.github.aaron_gh.sandfly.braille.common.BrailleCommonUtils;
import io.github.aaron_gh.sandfly.braille.common.BrailleImeAction;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.braille.common.BrailleUtils;
import io.github.aaron_gh.sandfly.braille.common.FeedbackManager;
import io.github.aaron_gh.sandfly.braille.common.ImeConnection;
import io.github.aaron_gh.sandfly.braille.common.ImeConnection.AnnounceType;
import io.github.aaron_gh.sandfly.braille.common.SandFlySpeaker;
import io.github.aaron_gh.sandfly.braille.common.TouchDots;
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages;
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages.Code;
import io.github.aaron_gh.sandfly.braille.common.translate.EditBuffer;
import io.github.aaron_gh.sandfly.braille.common.translate.EditBufferUtils;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleDisplayForBrailleIme;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleDisplayForBrailleIme.ResultForDisplay;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleImeForBrailleDisplay;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleImeForSandFly;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleWord;
import io.github.aaron_gh.sandfly.braille.interfaces.ImeAction;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleCommon;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleIme;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleIme.ServiceStatus;
import io.github.aaron_gh.sandfly.braille.translate.BrailleTranslator;
import io.github.aaron_gh.sandfly.braille.translate.TranslatorFactory;
import io.github.aaron_gh.sandfly.brailleime.BrailleImeVibrator.VibrationType;
import io.github.aaron_gh.sandfly.brailleime.LayoutOrientator.LayoutOrientatorCallback;
import io.github.aaron_gh.sandfly.brailleime.analytics.BrailleImeAnalytics;
import io.github.aaron_gh.sandfly.brailleime.dialog.ContextMenuDialog;
import io.github.aaron_gh.sandfly.brailleime.dialog.SandFlyOffDialog;
import io.github.aaron_gh.sandfly.brailleime.dialog.SandFlySuspendDialog;
import io.github.aaron_gh.sandfly.brailleime.dialog.TooFewTouchPointsDialog;
import io.github.aaron_gh.sandfly.brailleime.dialog.ViewAttachedDialog;
import io.github.aaron_gh.sandfly.brailleime.input.BrailleDisplayImeStripView;
import io.github.aaron_gh.sandfly.brailleime.input.BrailleInputView;
import io.github.aaron_gh.sandfly.brailleime.input.BrailleInputView.CalibrationTriggeredType;
import io.github.aaron_gh.sandfly.brailleime.input.BrailleInputView.FingersPattern;
import io.github.aaron_gh.sandfly.brailleime.input.DotHoldSwipe;
import io.github.aaron_gh.sandfly.brailleime.input.DotPlacement;
import io.github.aaron_gh.sandfly.brailleime.input.DotStartSwipe;
import io.github.aaron_gh.sandfly.brailleime.input.DotsOrientation;
import io.github.aaron_gh.sandfly.brailleime.input.PortPosition;
import io.github.aaron_gh.sandfly.brailleime.input.Swipe;
import io.github.aaron_gh.sandfly.brailleime.keyboardview.AccessibilityOverlayKeyboardView;
import io.github.aaron_gh.sandfly.brailleime.keyboardview.KeyboardView;
import io.github.aaron_gh.sandfly.brailleime.keyboardview.KeyboardView.KeyboardViewCallback;
import io.github.aaron_gh.sandfly.brailleime.keyboardview.StandardKeyboardView;
import io.github.aaron_gh.sandfly.brailleime.settings.BrailleImeGestureCommandActivity;
import io.github.aaron_gh.sandfly.brailleime.settings.BrailleImePreferencesActivity;
import io.github.aaron_gh.sandfly.brailleime.tutorial.TutorialView.TutorialCallback;
import io.github.aaron_gh.sandfly.brailleime.tutorial.TutorialView.TutorialState.State;
import io.github.aaron_gh.sandfly.utils.input.AccessibilityTextInput;
import io.github.aaron_gh.sandfly.utils.math.NemethReader;
import io.github.aaron_gh.sandfly.utils.OwnKeyboards;
import io.github.aaron_gh.sandfly.utils.Performance;
import io.github.aaron_gh.sandfly.utils.output.FeedbackController;
import io.github.aaron_gh.sandfly.utils.output.LanguageSwitch;
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils.Constants;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.monitor.RecentUserInput;
import io.github.aaron_gh.sandfly.utils.BuildVersionUtils;
import io.github.aaron_gh.sandfly.utils.KeyboardUtils;
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity;
import io.github.aaron_gh.sandfly.utils.output.SpeechController;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.UtteranceCompleteRunnable;
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableSet;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.lang.Thread.UncaughtExceptionHandler;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * An input method intended for blind/low-vision users that displays braille dot touch targets and
 * converts taps on those braille dots into print characters.
 *
 * <p>Since it is the root of the object graph and the class that has access to the {@link
 * InputConnection}, this class coordinates the flow of user input. Chronologically, that input
 * begins with the {@link BrailleInputView}, which is instantiated and owned by this class, and
 * which converts touch events into {@link BrailleInputView.Callback} callbacks, which are
 * implemented inside this class. In the case of {@link
 * BrailleInputView.Callback#onBrailleProduced(BrailleCharacter)} this class passes the {@link
 * BrailleCharacter} object to the {@link EditBuffer}, which holds a list of accumulated {@link
 * BrailleCharacter} until the time comes to translate braille to print and send it to the IME
 * Editor via the {@link InputConnection}.
 *
 * <p>Difficulty arises because the prototypical IME envisioned by the super class has an input area
 * with a candidates bar atop it, and possibly an extracted Editor view at the very top in case the
 * IME needs to be fullscreen. This IME differs from that protoype in two major ways:
 *
 * <ol>
 *   <li>It wants to be immersive - as fullscreen as possible
 *   <li>It has no need to display the underlying Editor nor an extracted Editor
 * </ol>
 *
 * <p>Therefore this class avoids the default View structure of the super class-provided Window in a
 * somewhat complex way, with the strategy depending on the version of the operating system. For
 * more information, see {@link KeyboardView}. One of these strategies involves adding a whole new
 * Window object to the WindowManager, and the other involves defining touch exploration passthrough
 * regions; both of these abilities rely on the BrailleIme being colocated with an
 * AccessibilityService, namely TalkBack. Indeed BrailleIme has a close dependency upon TalkBack,
 * which means that moving BrailleIme out of the TalkBack application would require much work.
 */
public class BrailleIme extends InputMethodService {

  private static final String TAG = "BrailleIme";

  // Follow the lifecycle of keyboard, onDestroy() when switching to other keyboard. onCreate() when
  // switching from other keyboard.
  @SuppressWarnings("NonFinalStaticField")
  private static BrailleIme instance;

  // A note on how the desired hiding of the default IME views is achieved:
  // - Hiding the candidatesArea is simple - simply do not override onCreateCandidatesView.
  // - Hiding the extractArea can be accomplished in either of two ways - either override
  // onEvaluateFullscreenMode() to always return false (which is counterintuitive since this IME is
  // to be fullscreen), or expand the bounds of the inputArea by overriding setInputView(View)
  // and making an ill-advised modification to the LayoutParams of the parent of the
  // BrailleInputView. This code uses the first of these two options; this allows our inputArea,
  // which we furnish in the override of onCreateInputView, to take up the entire view region.
  @SuppressWarnings("NonFinalStaticField")
  @Nullable
  private static SandFlyForBrailleIme sandFlyForBrailleIme;

  @SuppressWarnings("NonFinalStaticField")
  @Nullable
  private static SandFlyForBrailleCommon sandFlyForBrailleCommon;

  @SuppressWarnings("NonFinalStaticField")
  @Nullable
  private static BrailleDisplayForBrailleIme brailleDisplayForBrailleIme;

  private static final String BARD_PACKAGE_NAME = "gov.loc.nls.dtb";
  /**
   * How long to wait for the device to settle where the charging port can be said after
   * screen-away mode is detected.
   */
  private static final long SCREEN_AWAY_SETTLE_MS = 1000;
  private static final int ANNOUNCE_DELAY_MS =
      800; // Delay, so that it follows previous-IME-is-hidden announcement.
  private static final int ANNOUNCE_CALIBRATION_DELAY_MS = 1500;
  private static final int CALIBRATION_EARCON_DELAY_MS = 500;
  private static final int CALIBRATION_EARCON_REPEAT_COUNT = 3;
  private static final int CALIBRATION_ANNOUNCEMENT_REPEAT_MS = 8000;
  /**
   * How long to wait before each try at pressing a chat app's send button, while it updates for
   * the text just committed.
   */
  private static final int[] SEND_BUTTON_ATTEMPT_DELAYS_MS = {100, 200, 300};
  /**
   * How long Return to the previous keyboard waits after the input ends, so that the same field
   * starting again, as when an app recreates its window, cancels it.
   */
  private static final long RETURN_TO_PREVIOUS_KEYBOARD_DELAY_MS = 500;
  /** An input that ends this soon after a configuration change, such as rotation, isn't left. */
  private static final long CONFIGURATION_CHANGE_FINISH_INPUT_MS = 1000;

  // An Immutable set includes the granularities which are related to editing.
  private static final ImmutableSet<CursorGranularity> VALID_GRANULARITIES =
      ImmutableSet.of(CHARACTER, WORD, LINE, PARAGRAPH);

  private final AtomicInteger instructionSpeechId = new AtomicInteger();
  private State tutorialState;
  private EditBuffer editBuffer;
  private Thread.UncaughtExceptionHandler originalDefaultUncaughtExceptionHandler;
  private OrientationMonitor.Callback orientationCallbackDelegate;

  /** The "Tablet held up faces away" setting, kept here as it is read for every reading. */
  private boolean tabletHeldUpFacesAway = true;

  /** How the device was held when the user last heard where the charging port is. */
  private OrientationMonitor.Orientation knownPortSide = OrientationMonitor.Orientation.UNKNOWN;

  /**
   * Holds the screen-away announcement while the device is still being lifted, until it settles
   * where the charging port can be said.
   */
  private final Handler screenAwayAnnouncementHandler = new Handler(Looper.getMainLooper());

  private boolean screenAwayAnnouncementPending;

  /** Whether the keyboard was last told the device stands up facing the user. */
  private boolean wasUprightFacingUser;

  /**
   * Whether the pending screen-away announcement is the first since the keyboard opened, so it
   * must still follow TalkBack saying the previous keyboard is hidden.
   */
  private boolean screenAwayAnnouncementFirst;

  /** When the pending screen-away announcement was held back, in uptime milliseconds. */
  private long screenAwayAnnouncementHeldAtMs;

  /** Notices the device being turned while it lies flat in tabletop mode. */
  private FlatTurnDetector flatTurnDetector;

  /** Says plain screen-away mode when the device never settles where the port can be said. */
  private final Runnable screenAwayAnnouncementTimeout =
      () -> {
        screenAwayAnnouncementPending = false;
        speakScreenAwayAnnouncement(getString(R.string.screen_away));
      };
  private ViewAttachedDialog sandflyOffDialog;
  private ViewAttachedDialog contextMenuDialog;
  private ViewAttachedDialog tooFewTouchPointsDialog;
  private ViewAttachedDialog sandFlySuspendDialog;
  private LayoutOrientator layoutOrientator;
  private EscapeReminder escapeReminder;
  private BrailleImeAnalytics brailleImeAnalytics;
  private KeyboardView keyboardView;
  private BrailleImeGestureController brailleImeGestureController;
  private BrailleImeActor brailleImeActor;
  private BrailleEmojiSearch emojiSearch;
  private Handler mainHandler;
  private Handler calibrationAnnouncementHandler;
  private boolean brailleDisplayConnectedAndNotSuspended;
  // The braille keyboard was shown in the current text field, so leaving the field returns to the
  // previous keyboard while that setting is on.
  private boolean returnToPreviousKeyboardOnFinishInput;
  // The field whose input ended while the return to the previous keyboard waits.
  @Nullable private String finishedInputPackage;
  private int finishedInputFieldId = View.NO_ID;
  private long lastConfigurationChangeUptimeMs = -CONFIGURATION_CHANGE_FINISH_INPUT_MS;
  // The last hide by the user, so that a request to show again right after it is refused.
  private final ShowAfterHide showAfterHide = new ShowAfterHide();
  /** How often the keyboard checks whether to come back after the system took it down. */
  private static final long RESTORE_AFTER_SYSTEM_CHECK_MS = 300;

  /** How long after the system took the keyboard down it keeps checking. */
  private static final long RESTORE_AFTER_SYSTEM_MAX_MS = 60_000;

  private long restoreAfterSystemStartUptimeMs;

  /** Whether the last check found the keyboard's app in front with the input method shown. */
  private boolean restoreAfterSystemFoundBack;

  /**
   * Shows the keyboard again when the system's Home, Recents or assistant took it down but the
   * input method stayed open: a navigation bar gesture that was started and then cancelled, or an
   * assistant that closed. Waits for two checks in a row, so that it doesn't come back while a
   * Home or Recents gesture is still under way.
   */
  private final Runnable restoreAfterSystem =
      new Runnable() {
        @Override
        public void run() {
          if (keyboardView == null || keyboardView.isViewContainerCreated()) {
            return;
          }
          PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
          if (!pm.isInteractive()
              || SystemClock.uptimeMillis() - restoreAfterSystemStartUptimeMs
                  > RESTORE_AFTER_SYSTEM_MAX_MS) {
            return;
          }
          @Nullable EditorInfo editorInfo = getCurrentInputEditorInfo();
          boolean back =
              isInputViewShown()
                  && getCurrentInputStarted()
                  && editorInfo != null
                  && editorInfo.packageName != null
                  && sandFlyForBrailleIme != null
                  && sandFlyForBrailleIme.isActiveWindowOf(editorInfo.packageName);
          if (back && restoreAfterSystemFoundBack) {
            BrailleImeLog.d(TAG, "restoreAfterSystem");
            if (showKeyboardView()) {
              createViewContainerAndAddView();
            }
            return;
          }
          restoreAfterSystemFoundBack = back;
          mainHandler.postDelayed(this, RESTORE_AFTER_SYSTEM_CHECK_MS);
        }
      };

  private void cancelRestoreAfterSystem() {
    if (mainHandler != null) {
      mainHandler.removeCallbacks(restoreAfterSystem);
    }
  }

  private final Runnable returnToPreviousKeyboardAfterFinishInput =
      () -> {
        if (isScreenOnAndUnlocked() && !configurationChangedRecently()) {
          returnToPreviousKeyboard(/* interruptSpeech= */ false);
        }
      };
  // Set while the Switch to next braille table gesture changes the language, which it says itself.
  private boolean switchingBrailleTable;

  /** Whether the keyboard is shown in a field, so that keyboard echo is in the table's language. */
  private boolean typingInField;
  private int orientation;
  private boolean isVisible;
  private boolean activeSoundPlayed;
  private FeedbackManager feedbackManager;

  /** An interface to notify orientation change. */
  public interface OrientationSensitive {
    void onOrientationChanged(int orientation, Size screenSize);
  }

  @Nullable private static AccessibilityBrailleTyping accessibilityTyping;

  /** TalkBack invokes this to provide us with the SandFlyForBrailleIme instance. */
  public static void initialize(
      Context context,
      SandFlyForBrailleIme sandFlyForBrailleIme,
      SandFlyForBrailleCommon sandFlyForBrailleCommon,
      BrailleDisplayForBrailleIme brailleDisplayForBrailleIme) {
    BrailleIme.sandFlyForBrailleIme = sandFlyForBrailleIme;
    BrailleIme.sandFlyForBrailleCommon = sandFlyForBrailleCommon;
    BrailleIme.brailleDisplayForBrailleIme = brailleDisplayForBrailleIme;
    HeldOrientationTracker.start(context);
    if (sandFlyForBrailleIme != null) {
      sandFlyForBrailleIme.setBrailleImeForSandFly(
          instance == null ? null : instance.brailleImeForSandFly);
    }
    if (instance != null && sandFlyForBrailleCommon != null) {
      instance.feedbackManager =
          new FeedbackManager(sandFlyForBrailleCommon.getFeedBackController());
    }
    BrailleCommonSandFlySpeaker.getInstance().initialize(sandFlyForBrailleCommon);
    BrailleImePreferencesActivity.initialize(sandFlyForBrailleIme);
    BrailleImeGestureCommandActivity.initialize(sandFlyForBrailleIme);
    Utils.setComponentEnabled(context, Constants.BRAILLE_KEYBOARD, true);
    if (accessibilityTyping != null) {
      accessibilityTyping.shutdown();
      accessibilityTyping = null;
    }
    if (AccessibilityTextInput.isSupported()
        && sandFlyForBrailleIme != null
        && sandFlyForBrailleCommon != null
        && brailleDisplayForBrailleIme != null) {
      accessibilityTyping =
          new AccessibilityBrailleTyping(
              context,
              sandFlyForBrailleIme,
              brailleDisplayForBrailleIme,
              new FeedbackManager(sandFlyForBrailleCommon.getFeedBackController()));
    }
  }

  /**
   * Typing from a braille display into the focused field without this keyboard (Android 13+), or
   * null.
   */
  @Nullable
  public static BrailleImeForBrailleDisplay accessibilityTypingForBrailleDisplay() {
    return accessibilityTyping;
  }

  /**
   * Braille typed on a braille display or on the screen, into the focused field without this
   * keyboard (Android 13+), or null.
   */
  @Nullable
  public static AccessibilityBrailleTyping accessibilityTyping() {
    return accessibilityTyping;
  }

  /** Text change at a time with no braille typed without this keyboard just before. */
  public static final int TYPING_NONE = 0;

  /** Text change from braille typed on the screen without this keyboard. */
  public static final int TYPING_FROM_SCREEN = 1;

  /** Text change from braille typed on a braille display without this keyboard. */
  public static final int TYPING_FROM_DISPLAY = 2;

  /**
   * Where the text change at {@code eventTime} comes from, when braille was typed without this
   * keyboard just before it: {@link #TYPING_FROM_SCREEN}, {@link #TYPING_FROM_DISPLAY} or {@link
   * #TYPING_NONE}.
   */
  public static int accessibilityTypingInput(long eventTime) {
    AccessibilityBrailleTyping typing = accessibilityTyping;
    if (typing == null || !typing.isRecentEdit(eventTime)) {
      return TYPING_NONE;
    }
    return typing.isLastEditFromScreen() ? TYPING_FROM_SCREEN : TYPING_FROM_DISPLAY;
  }

  /** SandFly's sound and vibration feedback, or null before SandFly starts the keyboard. */
  static @Nullable FeedbackController feedbackController() {
    return sandFlyForBrailleCommon == null
        ? null
        : sandFlyForBrailleCommon.getFeedBackController();
  }

  /** Releases what {@link #initialize} started, when TalkBack shuts down. */
  public static void shutdown() {
    HeldOrientationTracker.stop();
    if (accessibilityTyping != null) {
      accessibilityTyping.shutdown();
      accessibilityTyping = null;
    }
  }

  @Override
  public void onCreate() {
    super.onCreate();
    instance = this;
    BrailleImeLog.d(TAG, "onCreate");
    if (sandFlyForBrailleCommon != null) {
      feedbackManager = new FeedbackManager(sandFlyForBrailleCommon.getFeedBackController());
    }
    orientation = getResources().getConfiguration().orientation;
    mainHandler = new Handler();
    calibrationAnnouncementHandler = new Handler();
    if (brailleDisplayForBrailleIme != null) {
      brailleDisplayConnectedAndNotSuspended =
          brailleDisplayForBrailleIme.isBrailleDisplayConnectedAndNotSuspended();
    }
    emojiSearch = new BrailleEmojiSearch(this, this::insertText);
    keyboardView = createKeyboardView();
    escapeReminder = new EscapeReminder(this, escapeReminderCallback);
    sandflyOffDialog = new SandFlyOffDialog(this, sandFlyOffDialogCallback);
    contextMenuDialog = new ContextMenuDialog(this, contextMenuDialogCallback);
    tooFewTouchPointsDialog = new TooFewTouchPointsDialog(this, tooFewTouchPointsDialogCallback);
    sandFlySuspendDialog = new SandFlySuspendDialog(this, sandFlySuspendDialogCallback);
    tutorialState = NONE;
    originalDefaultUncaughtExceptionHandler = Thread.getDefaultUncaughtExceptionHandler();
    Thread.setDefaultUncaughtExceptionHandler(localUncaughtExceptionHandler);

    BrailleUserPreferences.getSharedPreferences(this, BRAILLE_SHARED_PREFS_FILENAME)
        .registerOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);

    ContextCompat.registerReceiver(
        this,
        imeChangeListener,
        new IntentFilter(Intent.ACTION_INPUT_METHOD_CHANGED),
        ContextCompat.RECEIVER_NOT_EXPORTED);
    Uri uri = Settings.Secure.getUriFor(Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
    getContentResolver()
        .registerContentObserver(uri, false, accessibilityServiceStatusChangeObserver);

    brailleImeAnalytics = BrailleImeAnalytics.getInstance(this);
    OrientationMonitor.init(this);
    flatTurnDetector = new FlatTurnDetector(this, this::onTurnedFlat);
    layoutOrientator = new LayoutOrientator(this, layoutOrientatorCallback);
    tabletHeldUpFacesAway = BrailleUserPreferences.readTabletHeldUpFacesAway(this);

    if (sandFlyForBrailleIme != null) {
      sandFlyForBrailleIme.setBrailleImeForSandFly(brailleImeForSandFly);
    }
  }

  @Override
  public void onBindInput() {
    super.onBindInput();
    BrailleImeLog.d(TAG, "onBindInput");
  }

  @Override
  public View onCreateInputView() {
    View viewForImeFrameworks = keyboardView.createImeInputView();
    if (viewForImeFrameworks.getParent() != null) {
      // Remove any old one, to prevent a leak.
      ((ViewGroup) viewForImeFrameworks.getParent()).removeView(viewForImeFrameworks);
    }
    return viewForImeFrameworks;
  }

  private KeyboardView createKeyboardView() {
    return Utils.useImeSuppliedInputWindow() || brailleDisplayConnectedAndNotSuspended
        ? new StandardKeyboardView(
            this, keyboardViewCallback, /* fullScreen= */ !brailleDisplayConnectedAndNotSuspended)
        : new AccessibilityOverlayKeyboardView(this, keyboardViewCallback);
  }

  @Override
  public boolean onShowInputRequested(int flags, boolean configChange) {
    if (OwnKeyboards.held) {
      BrailleImeLog.d(TAG, "Held closed while the SandFly Pro agent acts.");
      return false;
    }
    if (sandFlyForBrailleIme != null) {
      if (sandFlyForBrailleIme.isContextMenuExist()) {
        BrailleImeLog.d(TAG, "TalkBack context menu is running.");
        // Reject the request since TalkBack context menu is showing.
        return false;
      }
    }
    @Nullable EditorInfo editorInfo = getCurrentInputEditorInfo();
    if (editorInfo != null
        && showAfterHide.refuses(
            SystemClock.uptimeMillis(), editorInfo.packageName, editorInfo.fieldId)) {
      BrailleImeLog.i(TAG, "Not shown again right after it was hidden in the same field");
      return false;
    }

    return super.onShowInputRequested(flags, configChange);
  }

  @Override
  public void onStartInputView(EditorInfo info, boolean restarting) {
    BrailleImeLog.d(TAG, "onStartInputView");
    cancelRestoreAfterSystem();
    getWindow().setTitle(Utils.getBrailleKeyboardDisplayName(this));

    // Surprisingly, framework sometimes invokes onStartInputView just after the screen turns off;
    // therefore we first confirm that the screen is indeed on before invoking activateIfNeeded.
    PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
    if (pm.isInteractive()) {
      boolean shown = showKeyboardView();
      if (shown) {
        showAfterHide.clear();
        returnToPreviousKeyboardOnFinishInput = true;
        useSubtypeOfTable();
        typingInField = true;
        followTypingLanguage();
        // Into or out of a field that takes braille cells: type cells there, text elsewhere.
        if (editBuffer != null && takesBrailleCells(info) != editBufferForCells) {
          editBuffer.commit(getImeConnection());
          createEditBuffer();
        }
        if (sandFlyForBrailleIme != null && BrailleUserPreferences.readWordSuggestions(this)) {
          sandFlyForBrailleIme.prepareWordSuggestions(
              info, BrailleUserPreferences.readCurrentActiveInputCodeAndCorrect(this).getLocale());
        }
      }
      if (shown && !restarting) {
        playActiveSound(true);
        if (isBrailleDisplayStateChanged()) {
          updateInputView();
        } else {
          createViewContainerAndAddView();
        }
      }
    } else {
      hideSelf();
    }
  }

  @Override
  public void onConfigurationChanged(Configuration newConfig) {
    super.onConfigurationChanged(newConfig);
    lastConfigurationChangeUptimeMs = SystemClock.uptimeMillis();
    mainHandler.removeCallbacks(returnToPreviousKeyboardAfterFinishInput);
    if (orientation != newConfig.orientation) {
      orientation = newConfig.orientation;
      keyboardView.onOrientationChanged(newConfig.orientation);
    }
  }

  @Override
  public boolean onEvaluateInputViewShown() {
    // Shown while a braille display is connected: typing on the display goes into text fields
    // through this keyboard, and Android counts a display connected over HID as a physical
    // keyboard. Otherwise hidden while a physical keyboard is connected, like other keyboards,
    // unless the system's Use on-screen keyboard setting is on.
    if (brailleDisplayForBrailleIme != null
        && brailleDisplayForBrailleIme.isBrailleDisplayConnectedAndNotSuspended()) {
      return true;
    }
    return super.onEvaluateInputViewShown();
  }

  @Override
  public void onStartInput(EditorInfo attribute, boolean restarting) {
    super.onStartInput(attribute, restarting);
    if (brailleImeActor != null && !restarting) {
      brailleImeActor.resetFieldSuggestion();
    }
    // The same field again: its app recreated the window rather than the field being left.
    if (attribute != null
        && attribute.inputType != InputType.TYPE_NULL
        && attribute.fieldId != View.NO_ID
        && attribute.fieldId != 0
        && attribute.fieldId == finishedInputFieldId
        && TextUtils.equals(attribute.packageName, finishedInputPackage)) {
      mainHandler.removeCallbacks(returnToPreviousKeyboardAfterFinishInput);
    }
  }

  @Override
  public void onFinishInput() {
    EditorInfo finishedInfo = getCurrentInputEditorInfo();
    super.onFinishInput();
    if (!returnToPreviousKeyboardOnFinishInput) {
      return;
    }
    returnToPreviousKeyboardOnFinishInput = false;
    if (!BrailleUserPreferences.readReturnToPreviousKeyboard(this)) {
      return;
    }
    // The input also ends when the screen turns off or locks, and when an app recreates its window
    // after a configuration change such as rotation. Neither leaves the field.
    if (!isScreenOnAndUnlocked() || configurationChangedRecently()) {
      return;
    }
    finishedInputPackage = finishedInfo == null ? null : finishedInfo.packageName;
    finishedInputFieldId = finishedInfo == null ? View.NO_ID : finishedInfo.fieldId;
    mainHandler.removeCallbacks(returnToPreviousKeyboardAfterFinishInput);
    mainHandler.postDelayed(
        returnToPreviousKeyboardAfterFinishInput, RETURN_TO_PREVIOUS_KEYBOARD_DELAY_MS);
  }

  private boolean isScreenOnAndUnlocked() {
    PowerManager powerManager = (PowerManager) getSystemService(Context.POWER_SERVICE);
    KeyguardManager keyguardManager = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
    return powerManager != null
        && powerManager.isInteractive()
        && (keyguardManager == null || !keyguardManager.isKeyguardLocked());
  }

  private boolean configurationChangedRecently() {
    return SystemClock.uptimeMillis() - lastConfigurationChangeUptimeMs
        < CONFIGURATION_CHANGE_FINISH_INPUT_MS;
  }

  /**
   * Changes to the keyboard used before the braille keyboard while Return to the previous keyboard
   * is on, so that the braille keyboard only stays for the field it was opened in.
   * Returns whether it changed the keyboard.
   */
  @CanIgnoreReturnValue
  private boolean returnToPreviousKeyboard(boolean interruptSpeech) {
    if (!BuildVersionUtils.isAtLeastP()
        || !PreviousKeyboard.INSTANCE.shouldReturn(
            BrailleUserPreferences.readReturnToPreviousKeyboard(this),
            brailleDisplayConnectedAndNotSuspended,
            KeyboardUtils.areMultipleImesEnabled(this),
            PreviousKeyboard.INSTANCE.isCurrent(
                KeyboardUtils.getCurrentInputMethod(this), getPackageName(), getClass().getName()))) {
      return false;
    }
    BrailleImeLog.d(TAG, "Returning to the previous keyboard");
    if (isConnectionValid() && editBuffer != null) {
      editBuffer.commit(getImeConnection());
    }
    // The system knows which keyboard was used before; without one, the next keyboard is used, as
    // with the gesture that switches keyboards. The system also reports a change when the keyboard
    // it takes as the previous one is this keyboard with its subtype of another braille table, and
    // then only the subtype changes.
    boolean reported = switchToPreviousInputMethod();
    boolean stillCurrent =
        PreviousKeyboard.INSTANCE.isCurrent(
            KeyboardUtils.getCurrentInputMethod(this), getPackageName(), getClass().getName());
    BrailleImeLog.i(
        TAG,
        "Previous keyboard: reported " + reported + ", braille keyboard current " + stillCurrent);
    if (!PreviousKeyboard.INSTANCE.returned(reported, stillCurrent)) {
      if (interruptSpeech) {
        switchToNextInputMethod();
      } else {
        switchToNextKeyboard();
      }
    }
    return true;
  }

  @Override
  public void onFinishInputView(boolean finishingInput) {
    cancelRestoreAfterSystem();
    if (brailleImeGestureController != null) {
      brailleImeGestureController.resetCell();
    }
    super.onFinishInputView(finishingInput);
    // Of the teardown methods, this is the most reliable, so we use it to deactivate.
    BrailleImeLog.d(TAG, "onFinishInputView");
    typingInField = false;
    LanguageSwitch.clearKeyboardLanguage(this);
    playActiveSound(false);
    dismissDialogs();
    if (!keyboardView.isViewContainerCreated()) {
      BrailleImeLog.d(TAG, "already deactivated");
      // Deactivation is not needed because we're already deactivated (this is not an error).
      return;
    }
    keyboardView.tearDown();
  }

  @Override
  public void onUpdateSelection(
      int oldSelStart,
      int oldSelEnd,
      int newSelStart,
      int newSelEnd,
      int candidatesStart,
      int candidatesEnd) {
    super.onUpdateSelection(
        oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd);
    // Cursor movements that don't go through this keyboard's commands, such as screen reader
    // gestures, leave the word being typed as composing text where it is.
    if (editBuffer != null && isConnectionValid()) {
      editBuffer.onSelectionUpdated(
          getImeConnection(), newSelStart, newSelEnd, candidatesStart, candidatesEnd);
    }
  }

  @Override
  public boolean onEvaluateFullscreenMode() {
    // Why return false here? - see the note atop the class regarding how we suppress Views.
    return false;
  }

  @Override
  public void onDestroy() {
    super.onDestroy();
    BrailleImeLog.d(TAG, "onDestroy");
    cancelRestoreAfterSystem();
    typingInField = false;
    LanguageSwitch.clearKeyboardLanguage(this);
    instance = null;
    mainHandler.removeCallbacks(returnToPreviousKeyboardAfterFinishInput);
    escapeReminder.cancelTimer();
    if (sandFlyForBrailleIme != null) {
      sandFlyForBrailleIme.setBrailleImeForSandFly(null);
    }
    BrailleUserPreferences.getSharedPreferences(this, BRAILLE_SHARED_PREFS_FILENAME)
        .unregisterOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);
    unregisterReceiver(imeChangeListener);
    getContentResolver().unregisterContentObserver(accessibilityServiceStatusChangeObserver);
    keyboardView.tearDown();
    keyboardView = null;
    emojiSearch.stop(/* announce= */ false);
    brailleImeAnalytics.sendAllLogs();
  }

  @CanIgnoreReturnValue
  private boolean activateIfNeeded() {
    BrailleImeLog.d(TAG, "activateIfNeeded");
    if (Utils.isPhonePermissionGranted(this)) {
      TelephonyManager telephonyManager =
          (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
      telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_CALL_STATE);
    }
    if (sandFlyForBrailleIme.isVibrationFeedbackEnabled()) {
      BrailleImeVibrator.getInstance(this).enable();
    }
    sandFlyForBrailleIme.resetGranularity();
    if (tutorialState == NONE) {
      escapeReminder.startTimer();
    }
    activateBrailleIme();
    createEditBuffer();
    OrientationMonitor.getInstance().enable();
    OrientationMonitor.getInstance().registerCallback(orientationMonitorCallback);
    // A tablet says where the charging port is once how it is held settles, as its dots turn then.
    HeldOrientationTracker.setLastHeldListener(
        () -> {
          OrientationTrace.add(
              "lastHeld "
                  + HeldOrientationTracker.getLastHeld()
                  + " rotation="
                  + HeldOrientationTracker.getLastHeldRotation());
          if (BrailleUtils.isPhoneSizedDevice(getResources())) {
            return;
          }
          if (layoutOrientator.isUprightFacingUser()) {
            followHeldWhileFacingUser();
          } else if (!(layoutOrientatorCallback.useSensorsToDetectLayout()
              && layoutOrientatorCallback.uprightFacesUser())) {
            // Held so it faces the user, the next reading switches the layout and says so instead.
            announcePortSideIfTurned(HeldOrientationTracker.getLastHeld());
          }
        });
    // Watches the whole time, so that a turn on the table that tilts the device for a moment counts.
    flatTurnDetector.start();
    layoutOrientator.startIfNeeded();
    updateNavigationBarColor();
    brailleImeActor =
        new BrailleImeActor(
            BrailleIme.this,
            brailleImeActorCallback,
            sandFlyForBrailleIme,
            feedbackManager);
    brailleImeGestureController = new BrailleImeGestureController(BrailleIme.this, brailleImeActor);
    brailleImeGestureController.setCommandRunner(
        value -> sandFlyForBrailleIme != null && sandFlyForBrailleIme.runCommand(value));
    return true;
  }

  private boolean isBrailleDisplayStateChanged() {
    boolean brailleDisplayConnectedAndNotIgnored =
        brailleDisplayForBrailleIme != null
            && brailleDisplayForBrailleIme.isBrailleDisplayConnectedAndNotSuspended();
    if (this.brailleDisplayConnectedAndNotSuspended != brailleDisplayConnectedAndNotIgnored) {
      this.brailleDisplayConnectedAndNotSuspended = brailleDisplayConnectedAndNotIgnored;
      return true;
    }
    return false;
  }

  private boolean showKeyboardView() {
    if (keyboardView == null) {
      BrailleImeLog.e(TAG, "keyboardView is null. Activate should not invoke before onCreate()");
      return false;
    }
    if (!isInputViewShown()) {
      // Defer to superclass, if it knows that our input view is not showing (this is not an error).
      return false;
    }
    if (sandFlyForBrailleIme == null
        || sandFlyForBrailleIme.getServiceStatus() == ServiceStatus.OFF) {
      BrailleImeLog.e(TAG, "talkBackForBrailleIme is null or Talkback is off.");
      showSandFlyOffDialog();
      return false;
    } else if (sandFlyForBrailleIme.getServiceStatus() == ServiceStatus.SUSPEND) {
      BrailleImeLog.e(TAG, "Talkback is suspend.");
      showSandFlySuspendDialog();
      return false;
    }
    if (FeatureFlagReader.enableBrailleImeOnDeviceWithoutFivePointers(getApplicationContext())
        && !Utils.isMultiTouchSupported(this)) {
      BrailleUserPreferences.setTutorialFinished(getApplicationContext());
    }
    if (shouldShowTooFewTouchPointsDialog()) {
      showTooFewTouchPointsDialog();
      return false;
    }
    return true;
  }

  private void createViewContainerAndAddView() {
    BrailleImeLog.d(TAG, "createViewContainerAndAddView");
    keyboardView.setWindowManager(sandFlyForBrailleIme.getWindowManager());
    keyboardView.updateImeView();
    keyboardView.createViewContainer();
    if (brailleDisplayConnectedAndNotSuspended) {
      keyboardView.createAndAddStripView(brailleDisplayKeyboardCallback);
    } else if (tutorialState != NONE
        || BrailleUserPreferences.shouldLaunchTutorial(getApplicationContext())) {
      if (tutorialState == NONE) {
        // Launch tutorial for the first usage.
        tutorialState = INTRO;
      }
      // Restore to previous tutorial state.
      createAndAddTutorialView();
    } else if (!keyboardView.isInputViewCreated()) {
      keyboardView.createAndAddInputView(inputPlaneCallback, isCurrentTableTopMode());
    }
  }

  private void createAndAddTutorialView() {
    BrailleImeLog.d(TAG, "createAndAddTutorialView");
    // Correct tutorial state according to phone size.
    if (BrailleUtils.isPhoneSizedDevice(getResources())) {
      if (tutorialState == State.HOLD_6_FINGERS) {
        tutorialState = State.ROTATE_ORIENTATION;
      }
    } else {
      if (tutorialState == State.ROTATE_ORIENTATION
          || tutorialState == State.ROTATE_ORIENTATION_CONTINUE) {
        tutorialState = State.HOLD_6_FINGERS;
      }
    }
    keyboardView.createAndAddTutorialView(tutorialState, tutorialCallback);
    sandFlyForBrailleIme.disableSilenceOnProximity();
  }

  private void activateBrailleIme() {
    BrailleImeLog.d(TAG, "activateBrailleIme");
    if (sandFlyForBrailleIme != null && isInputViewShown()) {
      sandFlyForBrailleIme.onBrailleImeActivated(
          !brailleDisplayConnectedAndNotSuspended,
          Utils.useImeSuppliedInputWindow(),
          // Region might be null for short time before onSandFlyResumed() is called.
          keyboardView.obtainImeViewRegion().orElse(null));
      if (brailleDisplayForBrailleIme != null
          && brailleDisplayConnectedAndNotSuspended
          && !isVisible) {
        isVisible = true;
        brailleDisplayForBrailleIme.onImeVisibilityChanged(true);
      }
    }
  }

  private void deactivateBrailleIme() {
    BrailleImeLog.d(TAG, "deactivateBrailleIme");
    if (sandFlyForBrailleIme != null) {
      sandFlyForBrailleIme.onBrailleImeInactivated(Utils.useImeSuppliedInputWindow());
    }
    if (brailleDisplayForBrailleIme != null
        && brailleDisplayConnectedAndNotSuspended
        && isVisible) {
      isVisible = false;
      brailleDisplayForBrailleIme.onImeVisibilityChanged(false);
    }
  }

  /** Plays the sound for the keyboard opening or closing, once for each change. */
  private void playActiveSound(boolean active) {
    if (activeSoundPlayed == active) {
      return;
    }
    activeSoundPlayed = active;
    FeedbackController feedback = feedbackController();
    if (feedback != null) {
      feedback.playAuditory(
          active
              ? io.github.aaron_gh.sandfly.braille.common.R.raw.keyboard_opened
              : io.github.aaron_gh.sandfly.braille.common.R.raw.keyboard_closed,
          Performance.EVENT_ID_UNTRACKED);
    }
  }

  private void showSandFlyOffDialog() {
    // When screen rotates, onStartInputView is called and if there is a dialog showing, keep it
    // showing instead of adding a new one.
    if (!sandflyOffDialog.isShowing()) {
      brailleImeAnalytics.logSandFlyOffDialogDisplay();
      keyboardView.showViewAttachedDialog(sandflyOffDialog);
    }
  }

  private void showSandFlySuspendDialog() {
    // When screen rotates, onStartInputView is called and if there is a dialog showing, keep it
    // showing instead of adding a new one.
    if (!sandFlySuspendDialog.isShowing()) {
      brailleImeAnalytics.logSandFlyOffDialogDisplay();
      keyboardView.showViewAttachedDialog(sandFlySuspendDialog);
    }
  }

  private void showTooFewTouchPointsDialog() {
    // When screen rotates, onStartInputView is called and if there is a dialog showing, keep it
    // showing instead of adding a new one.
    if (!tooFewTouchPointsDialog.isShowing()) {
      brailleImeAnalytics.logFewTouchPointsDialogDisplay();
      keyboardView.showViewAttachedDialog(tooFewTouchPointsDialog);
    }
  }

  /**
   * Whether the edit buffer types Unicode braille, for a field with {@link
   * NemethReader#BRAILLE_CELLS_IME_OPTION}.
   */
  private boolean editBufferForCells;

  static boolean takesBrailleCells(@Nullable EditorInfo info) {
    return info != null
        && info.privateImeOptions != null
        && info.privateImeOptions.contains(NemethReader.BRAILLE_CELLS_IME_OPTION);
  }

  private void createEditBuffer() {
    Code code = BrailleUserPreferences.readCurrentActiveInputCodeAndCorrect(this);
    boolean contractedMode =
        BrailleUserPreferences.readContractedMode(this) && code.isSupportsContracted(this);
    editBufferForCells = takesBrailleCells(getCurrentInputEditorInfo());
    if (editBufferForCells) {
      code = Code.UNICODE_BRAILLE;
      contractedMode = false;
    }
    BrailleImeLog.d(
        TAG, "Code: " + code.getUserFacingName(BrailleIme.this) + " contracted: " + contractedMode);

    TranslatorFactory translatorFactory = BrailleUserPreferences.readTranslatorFactory(this);
    editBuffer =
        BrailleLanguages.createEditBuffer(
            this,
            BrailleCommonSandFlySpeaker.getInstance(),
            code,
            translatorFactory,
            contractedMode);
  }

  /**
   * Returns true if device can not support at least 5 pointers and not connected to braille
   * display. Otherwise, returns false.
   */
  private boolean shouldShowTooFewTouchPointsDialog() {
    if (brailleDisplayForBrailleIme != null
        && brailleDisplayForBrailleIme.isBrailleDisplayConnectedAndNotSuspended()) {
      return false;
    }
    return !Utils.isMultiTouchSupported(this);
  }

  @Override
  public void onComputeInsets(Insets outInsets) {
    if (Utils.useImeSuppliedInputWindow()) {
      // Set the contentTopInsets, which is measured from the top edge of the display, positively
      // downward, to be as tall as possible allowing the underlying framework to provide plenty of
      // vertical space to layout the underlying Activity.  In the absence of setting this value to
      // be large, the underlying Activity, in case it uses windowSoftInputMode adjustResize or
      // adjustUnspecified, will have very little (or zero) vertical room to perform a valid layout
      // - and that causes many problems, such as the IME getting closed or the Editor not receiving
      // our input.
      outInsets.contentTopInsets = Utils.getDisplaySizeInPixels(this).getHeight();
    }
    if (keyboardView.obtainImeViewRegion().isPresent()) {
      Region region = keyboardView.obtainImeViewRegion().get();
      if (Build.VERSION.SDK_INT == Build.VERSION_CODES.P) {
        if (brailleDisplayConnectedAndNotSuspended) {
          outInsets.visibleTopInsets = region.getBounds().top;
        } else {
          // In Android P, we need to manually set the size of the outInsets which represent the
          // area north of the IME window, otherwise any dialog attached to the unused IME window
          // will not show any foreground contents. But we also need to take care not to set this
          // insets area to be the entire screen, because doing that causes the inputView to be
          // ignored by an accessibility framework class responsible for sending info to Talkback,
          // and this prevents the proper announcement of the IME by TalkBack.
          outInsets.visibleTopInsets = region.getBounds().bottom - 1;
        }
        outInsets.contentTopInsets = outInsets.visibleTopInsets;
      }
    }
  }

  @CanIgnoreReturnValue
  private boolean deactivateIfNeeded() {
    BrailleImeLog.d(TAG, "deactivateIfNeeded");
    if (Utils.isPhonePermissionGranted(this)) {
      TelephonyManager telephonyManager =
          (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
      telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE);
    }
    escapeReminder.cancelTimer();
    emojiSearch.stop(/* announce= */ false);
    layoutOrientator.stop();
    BrailleImeVibrator.getInstance(this).disable();
    if (editBuffer != null && isConnectionValid()) {
      editBuffer.commit(getImeConnection());
    }
    deactivateBrailleIme();
    calibrationAnnouncementHandler.removeCallbacksAndMessages(null);
    OrientationMonitor.getInstance().unregisterCallback();
    OrientationMonitor.getInstance().disable();
    HeldOrientationTracker.setLastHeldListener(null);
    knownPortSide = OrientationMonitor.Orientation.UNKNOWN;
    cancelScreenAwayAnnouncement();
    flatTurnDetector.stop();
    return true;
  }

  private void reactivate(State state) {
    tutorialState = state;
    keyboardView.tearDown();
    createViewContainerAndAddView();
  }

  private void hideSelf() {
    requestHideSelf(0);
  }

  /** Notes that the user hid the keyboard in the current field. */
  private void noteHiddenByUser() {
    @Nullable EditorInfo editorInfo = getCurrentInputEditorInfo();
    if (editorInfo != null) {
      showAfterHide.onHidden(
          SystemClock.uptimeMillis(), editorInfo.packageName, editorInfo.fieldId);
    }
  }

  /**
   * Hides the braille keyboard after Submit text, so that accessibility focus can go to the next
   * field. The keyboard stays the current one.
   */
  private void hideAfterSubmit() {
    returnToPreviousKeyboardOnFinishInput = false;
    noteHiddenByUser();
    hideSelf();
    escapeReminder.increaseExitKeyboardCounter();
  }

  /**
   * Performs the 'actions' specified, via imeOptions, by the application such as 'Send'. A typical
   * IME usually surfaces the trigger for such an action with an (often blue-colored) action button.
   *
   * <p>By far the most common case is for an application to specify a single action (as opposed to
   * multiple). We don't currently support the distinguishment of multiple actions in that case.
   *
   * <p>Chat apps such as Messages, WhatsApp and Telegram send with a button next to the field
   * instead: their fields specify no action, or say not to perform it on enter, and ignore it. For
   * those, the send button is pressed, and the action is the fallback when there is none.
   */
  private void performEditorAction(InputConnection inputConnection, boolean hideUnlessSent) {
    EditorInfo editorInfo = getCurrentInputEditorInfo();
    int editorAction = editorInfo.imeOptions & EditorInfo.IME_MASK_ACTION;
    BrailleImeLog.d(TAG, "performEnterAction editorAction = " + editorAction);
    if (SubmitAction.sendsWithButton(editorInfo.imeOptions)) {
      clickSendButton(inputConnection, editorInfo, editorAction, /* attempt= */ 0, hideUnlessSent);
    } else {
      performEditorAction(inputConnection, editorInfo, editorAction);
    }
  }

  private void performEditorAction(
      InputConnection inputConnection, EditorInfo editorInfo, int editorAction) {
    if (TextUtils.equals(editorInfo.packageName, Constants.ANDROID_MESSAGES_PACKAGE_NAME)) {
      // Messages uses async thread to check conditions when performing submit. We pend the task
      // with 50 millis seconds to avoid perform action failed.
      new Handler().postDelayed(() -> inputConnection.performEditorAction(editorAction), 50);
    } else {
      inputConnection.performEditorAction(editorAction);
    }
    if (editorAction == EditorInfo.IME_ACTION_NEXT) {
      BrailleCommonSandFlySpeaker.getInstance().speak(getString(R.string.perform_action_next));
    } else {
      speakSubmitting();
    }
  }

  private void speakSubmitting() {
    if (BrailleUserPreferences.readSpeakSubmitting(this)) {
      BrailleCommonSandFlySpeaker.getInstance()
          .speak(getString(R.string.perform_action_submitting));
    }
  }

  /**
   * Presses the send button next to the field, trying again while the app updates for the text
   * just committed, since some, like WhatsApp, only show it once the field has text. Without one,
   * performs the editor action, or presses enter in a single line field. With {@code
   * hideUnlessSent}, hides the braille keyboard unless the send button was pressed.
   */
  private void clickSendButton(
      InputConnection inputConnection,
      EditorInfo editorInfo,
      int editorAction,
      int attempt,
      boolean hideUnlessSent) {
    mainHandler.postDelayed(
        () -> {
          if (sandFlyForBrailleIme != null
              && sandFlyForBrailleIme.clickSendButton(getSendWords(editorInfo))) {
            speakSubmitting();
            return;
          }
          if (attempt + 1 < SEND_BUTTON_ATTEMPT_DELAYS_MS.length) {
            clickSendButton(inputConnection, editorInfo, editorAction, attempt + 1, hideUnlessSent);
            return;
          }
          if (hideUnlessSent) {
            hideAfterSubmit();
          }
          if (hasEditorAction(editorAction)) {
            performEditorAction(inputConnection, editorInfo, editorAction);
          } else if (!isMultiLine(editorInfo)) {
            inputConnection.sendKeyEvent(
                new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
            inputConnection.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
            speakSubmitting();
          } else {
            BrailleCommonSandFlySpeaker.getInstance()
                .speak(getString(R.string.perform_action_no_send_button));
          }
        },
        SEND_BUTTON_ATTEMPT_DELAYS_MS[attempt]);
  }

  /** Returns the words a send button for {@code editorInfo} can be labeled with. */
  private List<String> getSendWords(EditorInfo editorInfo) {
    Set<String> words = new LinkedHashSet<>();
    if (!TextUtils.isEmpty(editorInfo.actionLabel)) {
      words.add(editorInfo.actionLabel.toString());
    }
    CharSequence send = getTextForImeAction(EditorInfo.IME_ACTION_SEND);
    if (!TextUtils.isEmpty(send)) {
      words.add(send.toString());
    }
    words.add("Send");
    return new ArrayList<>(words);
  }

  private static boolean hasEditorAction(int editorAction) {
    return editorAction != EditorInfo.IME_ACTION_UNSPECIFIED
        && editorAction != EditorInfo.IME_ACTION_NONE;
  }

  private static boolean isMultiLine(EditorInfo editorInfo) {
    return (editorInfo.inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_TEXT
        && (editorInfo.inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0;
  }

  private void updateInputView() {
    if (keyboardView != null) {
      keyboardView.tearDown();
    }
    keyboardView = createKeyboardView();
    setInputView(keyboardView.createImeInputView());
    createViewContainerAndAddView();
  }

  /**
   * Attempt to exit this IME and switch to another.
   *
   * <p>First, try switching to Gboard if it exists. Otherwise, switch to the next IME if one
   * exists.
   *
   * <p>If switching to the next IME fails (which can happen because there are no other IMEs
   * installed and enabled OR for an unknown reason (which DOES occur on some phones), show the
   * system IME picker if there is another IME installed and enabled.
   *
   * <p>Finally, if there are not other IMEs installed and enabled, launch IME Settings.
   */
  @VisibleForTesting
  boolean switchToNextInputMethod() {
    if (sandFlyForBrailleIme != null) {
      sandFlyForBrailleIme.interruptSpeak();
    }
    return switchToNextKeyboard();
  }

  /** Switches to the next keyboard as {@link #switchToNextInputMethod()} does, without silencing. */
  private boolean switchToNextKeyboard() {
    if (isConnectionValid() && editBuffer != null) {
      // Commit holdings here, otherwise InputConnect will become invalid after switch keyboard.
      editBuffer.commit(getImeConnection());
    }
    if (!KeyboardUtils.areMultipleImesEnabled(this)) {
      // Show a toast and bring up Ime settings to user.
      Toast.makeText(this, getString(R.string.bring_ime_settings_page), Toast.LENGTH_SHORT).show();
      Intent intent = new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS);
      intent.addFlags(
          Intent.FLAG_ACTIVITY_NEW_TASK
              | Intent.FLAG_ACTIVITY_CLEAR_TASK
              | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
      startActivity(intent);
      return false;
    }
    boolean succeeded;
    // Default switch to gboard.
    String inputMethodInfoId = KeyboardUtils.getEnabledImeId(this, Constants.GBOARD_PACKAGE_NAME);
    if (!TextUtils.isEmpty(inputMethodInfoId)) {
      // This api doesn't tell us switch succeed or not. Assume it switch successfully.
      switchInputMethod(inputMethodInfoId);
      succeeded = true;
    } else if (BuildVersionUtils.isAtLeastP()) {
      succeeded = switchToNextInputMethod(false);
    } else {
      IBinder token = getWindow().getWindow().getAttributes().token;
      InputMethodManager inputMethodManager =
          (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
      succeeded = inputMethodManager.switchToNextInputMethod(token, false);
    }
    // REFERTO: Switch to next keyboard manually by giving ime id.
    if (!succeeded) {
      // This api doesn't tell us switch succeed or not. Assume it switch successfully.
      switchInputMethod(KeyboardUtils.getNextEnabledImeId(this));
    }
    BrailleImeLog.i(
        TAG,
        "Next keyboard: Gboard "
            + !TextUtils.isEmpty(inputMethodInfoId)
            + ", reported "
            + succeeded
            + ", now "
            + KeyboardUtils.getCurrentInputMethod(this));
    return true;
  }

  private void dismissDialogs() {
    sandflyOffDialog.dismiss();
    contextMenuDialog.dismiss();
    tooFewTouchPointsDialog.dismiss();
    sandFlySuspendDialog.dismiss();
  }

  // Starts to log keyboard session only in non tutorial mode.
  private void startAnalyticsPossibly() {
    if (tutorialState == NONE) {
      brailleImeAnalytics.startSession();
    }
  }

  private void updateNavigationBarColor() {
    getWindow()
        .getWindow()
        .setNavigationBarColor(
            ContextCompat.getColor(
                this,
                brailleDisplayConnectedAndNotSuspended
                    ? R.color.braille_keyboard_background
                    : R.color.google_transparent));
  }

  private boolean isEightDotsBraille() {
    return BrailleUserPreferences.isCurrentActiveInputCodeEightDot(getApplicationContext());
  }

  private String getTwoStepsCalibrationAnnounceString(FingersPattern fingersPattern) {
    boolean reverseDot = BrailleUserPreferences.readReverseDotsMode(BrailleIme.this);
    StringBuilder sb = new StringBuilder();
    return switch (fingersPattern) {
      case NO_FINGERS, FIVE_FINGERS, SIX_FINGERS, SEVEN_FINGERS -> {
        sb.append(
                getString(
                    R.string.calibration_step1_hold_left_or_right_finger_announcement,
                    getString(reverseDot ? R.string.right_hand : R.string.left_hand)))
            .append(" ")
            .append(
                getString(
                    isEightDotsBraille()
                        ? R.string.calibration_hold_left_or_right_four_finger_announcement
                        : R.string.calibration_hold_left_or_right_three_finger_announcement,
                    getString(reverseDot ? R.string.right_hand : R.string.left_hand)));
        yield sb.toString();
      }
      case FIRST_THREE_FINGERS -> {
        sb.append(
                getString(
                    R.string.calibration_step2_hold_left_or_right_finger_announcement,
                    getString(reverseDot ? R.string.left_hand : R.string.right_hand)))
            .append(" ")
            .append(
                getString(
                    isEightDotsBraille()
                        ? R.string.calibration_hold_left_or_right_four_finger_announcement
                        : R.string.calibration_hold_left_or_right_three_finger_announcement,
                    getString(reverseDot ? R.string.left_hand : R.string.right_hand)));
        yield sb.toString();
      }
      case FIRST_FOUR_FINGERS -> {
        sb.append(
                getString(
                    R.string
                        .eightDot_braille_calibration_step2_hold_left_or_right_finger_announcement,
                    getString(reverseDot ? R.string.left_hand : R.string.right_hand)))
            .append(" ")
            .append(
                getString(
                    isEightDotsBraille()
                        ? R.string.calibration_hold_left_or_right_four_finger_announcement
                        : R.string.calibration_hold_left_or_right_three_finger_announcement,
                    getString(reverseDot ? R.string.left_hand : R.string.right_hand)));
        yield sb.toString();
      }
      default -> "";
    };
  }

  private String getRepeatedTwoStepCalibrationAnnounceString(FingersPattern fingersPattern) {
    boolean reverseDot = BrailleUserPreferences.readReverseDotsMode(BrailleIme.this);
    return switch (fingersPattern) {
      case NO_FINGERS, FIVE_FINGERS, SIX_FINGERS, SEVEN_FINGERS ->
          getString(
              isEightDotsBraille()
                  ? R.string.calibration_hold_left_or_right_four_finger_announcement
                  : R.string.calibration_hold_left_or_right_three_finger_announcement,
              getString(reverseDot ? R.string.right_hand : R.string.left_hand));
      case FIRST_THREE_FINGERS, FIRST_FOUR_FINGERS ->
          getString(
              isEightDotsBraille()
                  ? R.string.calibration_hold_left_or_right_four_finger_announcement
                  : R.string.calibration_hold_left_or_right_three_finger_announcement,
              getString(reverseDot ? R.string.left_hand : R.string.right_hand));
      default -> "";
    };
  }

  private void speakAnnouncementRepeatedly(CharSequence announcement, int delay) {
    calibrationAnnouncementHandler.removeCallbacksAndMessages(null);
    // Do not use the delay in Talkback because we want to be able to cancel it.
    calibrationAnnouncementHandler.postDelayed(
        () ->
            BrailleCommonSandFlySpeaker.getInstance()
                .speak(announcement, getRepeatAnnouncementRunnable(announcement)),
        delay);
  }

  private UtteranceCompleteRunnable getRepeatAnnouncementRunnable(
      CharSequence repeatedAnnouncement) {
    int speechId = instructionSpeechId.incrementAndGet();
    return status -> {
      if (speechId == instructionSpeechId.get()
          && (keyboardView.inTwoStepCalibration() || keyboardView.inDotPlacement())) {
        speakAnnouncementRepeatedly(repeatedAnnouncement, CALIBRATION_ANNOUNCEMENT_REPEAT_MS);
      }
    };
  }

  private boolean isSandFlyEnabled() {
    return isAccessibilityServiceEnabled(
        BrailleIme.this, Constants.SANDFLY_SERVICE.flattenToShortString());
  }

  private final LayoutOrientatorCallback layoutOrientatorCallback =
      new LayoutOrientatorCallback() {
        @Override
        public boolean useSensorsToDetectLayout() {
          return BrailleUserPreferences.readLayoutMode(BrailleIme.this) == TouchDots.AUTO_DETECT
              && !keyboardView.isTutorialShown()
              && !brailleDisplayConnectedAndNotSuspended;
        }

        @Override
        public boolean uprightFacesUser() {
          // Checked first, so that with the setting on nothing more is done for each reading.
          return !tabletHeldUpFacesAway
              && DotsOrientation.heldFacingUser(
                  HeldOrientationTracker.getLastHeld(),
                  BrailleUtils.isPhoneSizedDevice(getResources()),
                  tabletHeldUpFacesAway);
        }

        @Override
        public void onDetectionChanged(boolean isTabletop, boolean isFirstChangedEvent) {
          cancelScreenAwayAnnouncement();
          boolean facing = layoutOrientator.isUprightFacingUser();
          OrientationTrace.add(
              "detection tabletop="
                  + isTabletop
                  + " facing="
                  + facing
                  + " first="
                  + isFirstChangedEvent
                  + " monitor="
                  + OrientationMonitor.getInstance().getCurrentOrientation()
                  + " lastHeld="
                  + HeldOrientationTracker.getLastHeld()
                  + " locked="
                  + isOrientationLocked());
          boolean laidDownFromFacing =
              isTabletop && !facing && wasUprightFacingUser && !isFirstChangedEvent;
          wasUprightFacingUser = facing;
          // Switch first, so that tabletop mode decides which side the charging port is on.
          keyboardView.setTableMode(isTabletop);
          if (facing) {
            keyboardView.faceHeldRotation();
          } else if (laidDownFromFacing) {
            // Tipping it flat is not a turn on the table.
            flatTurnDetector.reset();
          }
          if (!isTabletop
              && !keyboardView.inTwoStepCalibration()
              && !isOrientationLocked()
              && !isPortSide(getHeldOrientation())) {
            // The device is still being lifted, so wait for it to settle before saying where the
            // charging port is.
            screenAwayAnnouncementPending = true;
            screenAwayAnnouncementFirst = isFirstChangedEvent;
            screenAwayAnnouncementHeldAtMs = SystemClock.uptimeMillis();
            screenAwayAnnouncementHandler.postDelayed(
                screenAwayAnnouncementTimeout, SCREEN_AWAY_SETTLE_MS);
            return;
          }
          String layout =
              facing
                  ? getFacingAnnouncement()
                  : isTabletop ? getTabletopAnnouncement() : getScreenAwayAnnouncement();
          OrientationTrace.add("say \"" + layout + "\"");
          String calibrationTips = "";
          if (keyboardView.inTwoStepCalibration()) {
            if (!isFirstChangedEvent) {
              calibrationTips = getTwoStepsCalibrationAnnounceString(FingersPattern.NO_FINGERS);
            }
          } else if (isTabletop
              && sandFlyForBrailleIme != null
              && sandFlyForBrailleIme.isUsageHintEnabled()) {
            calibrationTips =
                getString(
                    R.string.calibration_tip_announcement,
                    getCurrentTypingLanguageType(getApplicationContext()).getDotCount());
          }
          if (isFirstChangedEvent) {
            String finalCalibrationTips = calibrationTips;
            BrailleCommonSandFlySpeaker.getInstance().speak(layout, ANNOUNCE_DELAY_MS);
            calibrationAnnouncementHandler.postDelayed(
                () -> BrailleCommonSandFlySpeaker.getInstance().speak(finalCalibrationTips),
                ANNOUNCE_DELAY_MS);
          } else {
            BrailleCommonSandFlySpeaker.getInstance()
                .speak(layout, SandFlySpeaker.AnnounceType.INTERRUPT);
            calibrationAnnouncementHandler.removeCallbacksAndMessages(null);
            BrailleCommonSandFlySpeaker.getInstance()
                .speak(
                    calibrationTips,
                    keyboardView.inTwoStepCalibration()
                        ? getRepeatAnnouncementRunnable(
                            getRepeatedTwoStepCalibrationAnnounceString(FingersPattern.NO_FINGERS))
                        : null);
          }
        }
      };

  private final Thread.UncaughtExceptionHandler localUncaughtExceptionHandler =
      new UncaughtExceptionHandler() {
        @Override
        public void uncaughtException(Thread thread, Throwable throwable) {
          BrailleImeLog.e(TAG, "Uncaught exception", throwable);
          try {
            keyboardView.tearDown();
            if (isInputViewShown()) {
              switchToNextInputMethod();
            }
          } catch (RuntimeException e) {
            BrailleImeLog.e(TAG, "Uncaught exception in handler", throwable);
          } finally {
            if (originalDefaultUncaughtExceptionHandler != null) {
              originalDefaultUncaughtExceptionHandler.uncaughtException(thread, throwable);
            }
          }
        }
      };

  private final BroadcastReceiver imeChangeListener =
      new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
          if (intent.getAction().equals(Intent.ACTION_INPUT_METHOD_CHANGED)) {
            dismissDialogs();
          }
        }
      };

  private final BrailleImeForSandFly brailleImeForSandFly =
      new BrailleImeForSandFly() {
        @Override
        public void onSandFlySuspended() {
          BrailleImeLog.d(TAG, "onTalkBackSuspended");
          // We might get service state off when TalkBack turns off, but we'll handle it in
          // accessibilityServiceStatusChangeObserver.
          if (isInputViewShown()
              && sandFlyForBrailleIme.getServiceStatus() == ServiceStatus.SUSPEND) {
            if (keyboardView.isTutorialShown()) {
              brailleImeAnalytics.logTutorialFinishedBySandFlyStop();
            }
            if (KeyboardUtils.areMultipleImesEnabled(BrailleIme.this)) {
              switchToNextInputMethod();
            } else {
              keyboardView.tearDown();
              showSandFlySuspendDialog();
            }
          }
        }

        @Override
        public void onSandFlyResumed() {
          BrailleImeLog.d(TAG, "onTalkBackResumed");
          // This callback won't be triggered when service state changes from off to on because it's
          // set to null when off so we register it back in
          // accessibilityServiceStatusChangeObserver.
          if (isInputViewShown()) {
            dismissDialogs();
            createViewContainerAndAddView();
          }
        }

        @Override
        public boolean isTouchInteracting() {
          return !brailleDisplayConnectedAndNotSuspended && keyboardView.isTouchInteracting();
        }

        @Override
        public BrailleImeForBrailleDisplay getBrailleImeForBrailleDisplay() {
          return brailleImeForBrailleDisplay;
        }

        @Override
        public void onScreenDim() {
          keyboardView.setKeyboardViewTransparent(true);
        }

        @Override
        public void onScreenBright() {
          keyboardView.setKeyboardViewTransparent(false);
        }

        @Override
        public boolean isGranularityValid(CursorGranularity cursorGranularity) {
          return VALID_GRANULARITIES.contains(cursorGranularity);
        }

        @Override
        public boolean isBrailleKeyboardActivated() {
          return isInputViewShown();
        }

        @Override
        public BrailleTyping getBrailleTyping() {
          if (!isInputViewShown()) {
            return BrailleTyping.NONE;
          }
          return brailleDisplayConnectedAndNotSuspended
              ? BrailleTyping.BRAILLE_DISPLAY
              : BrailleTyping.ON_SCREEN;
        }

        @Override
        public boolean commitText(CharSequence text) {
          return isInputViewShown() && insertText(text);
        }

        @Override
        public boolean announcesFieldSuggestions() {
          return BrailleUserPreferences.readAnnounceFieldSuggestions(BrailleIme.this);
        }

        @Override
        public void onFieldSuggestionsChanged(int count) {
          if (!isInputViewShown() || brailleDisplayConnectedAndNotSuspended) {
            return;
          }
          BrailleCommonSandFlySpeaker.getInstance()
              .speak(
                  getResources()
                      .getQuantityString(R.plurals.field_suggestions_announcement, count, count),
                  SandFlySpeaker.AnnounceType.ENQUEUE);
        }
      };

  // We need this because in some situations BrailleImeForSandFly is set to null. There is no
  // callback (set when onBrailleImeActivated()) in TB for us to know it turns off or on. For
  // example, when SandFlyOff dialog shows up, first page of tutorial or context menu shows up.
  // Note: TalkBack turns from active to suspended and suspended to resumed will not come in through
  // this callback.
  private final ContentObserver accessibilityServiceStatusChangeObserver =
      new ContentObserver(new Handler()) {
        @Override
        public void onChange(boolean selfChange) {
          super.onChange(selfChange);
          if (!isInputViewShown()) {
            return;
          }
          if (isSandFlyEnabled()) {
            BrailleImeLog.d(TAG, "TalkBack becomes active.");
            // This listener is triggered before TB service is ready. Call activateIfNeeded() will
            // get service state is off so we need to set BrailleImeForSandFly in TB to get
            // onSandFlyResumed() to make sure the state has been set to active.
            activateBrailleIme();
          } else {
            BrailleImeLog.d(TAG, "TalkBack becomes inactive.");
            if (KeyboardUtils.areMultipleImesEnabled(BrailleIme.this)) {
              switchToNextInputMethod();
            } else {
              keyboardView.tearDown();
              showSandFlyOffDialog();
            }
          }
        }
      };

  private final BrailleImeActor.Callback brailleImeActorCallback =
      new BrailleImeActor.Callback() {
        @Override
        public void toggleOrientationLock() {
          BrailleIme.this.toggleOrientationLock();
        }

        @Override
        public void switchToNextBrailleTable() {
          BrailleIme.this.switchToNextBrailleTable();
        }

        @Override
        public void startEmojiSearch() {
          if (!brailleDisplayConnectedAndNotSuspended) {
            emojiSearch.start();
          }
        }

        @Override
        public void hideBrailleKeyboard() {
          noteHiddenByUser();
          hideSelf();
          escapeReminder.increaseExitKeyboardCounter();
          returnToPreviousKeyboardOnFinishInput = false;
          returnToPreviousKeyboard(/* interruptSpeech= */ true);
        }

        @Override
        public void switchToNextInputMethod() {
          if (sandFlyForBrailleIme != null) {
            sandFlyForBrailleIme.interruptSpeak();
          }
          if (!returnToPreviousKeyboard(/* interruptSpeech= */ true)) {
            BrailleIme.this.switchToNextInputMethod();
          }
          escapeReminder.increaseExitKeyboardCounter();
        }

        @Override
        public void showContextMenu() {
          keyboardView.showViewAttachedDialog(contextMenuDialog);
          brailleImeAnalytics.logGestureActionOpenOptionsMenu();
          escapeReminder.increaseOptionDialogCounter();
        }

        @Override
        public void performEditorAction() {
          BrailleIme.this.performEditorAction(
              getImeConnection().inputConnection, /* hideUnlessSent= */ false);
        }

        @Override
        public void submitText() {
          EditorInfo editorInfo = getCurrentInputEditorInfo();
          // With Keep the keyboard open after sending on, the keyboard stays open only when the send
          // button next to the field sends the text, as in chat apps, where the field stays for the
          // next message. Otherwise it hides: that brings touch exploration back, so that
          // accessibility focus can go to the next field. Neither returns to the previous keyboard.
          boolean keepOpen = BrailleUserPreferences.readKeepOpenAfterSending(BrailleIme.this);
          if (editorInfo == null
              || !keepOpen
              || !SubmitAction.sendsWithButton(editorInfo.imeOptions)) {
            hideAfterSubmit();
          }
          BrailleIme.this.performEditorAction(
              getImeConnection().inputConnection, /* hideUnlessSent= */ keepOpen);
        }

        @Override
        public boolean isConnectionValid() {
          return BrailleIme.this.isConnectionValid();
        }

        @Override
        public ImeConnection getImeConnection() {
          return BrailleIme.this.getImeConnection();
        }

        @Override
        public EditBuffer getEditBuffer() {
          return editBuffer;
        }
      };

  /** Commits the text being typed, then inserts {@code text} at the cursor. */
  private boolean insertText(CharSequence text) {
    if (!isConnectionValid()) {
      return false;
    }
    ImeConnection imeConnection = getImeConnection();
    if (editBuffer != null) {
      editBuffer.commit(imeConnection);
    }
    return imeConnection.inputConnection.commitText(text, 1);
  }

  /**
   * Performs a swipe in emoji search: one finger up or down for the previous or next emoji, right
   * for a space between words and left to delete, two fingers right to insert the emoji. Any other
   * swipe closes emoji search.
   */
  private void performEmojiSearchSwipe(Swipe swipe) {
    BrailleImeVibrator vibrator = BrailleImeVibrator.getInstance(this);
    int touchCount = swipe.getTouchCount();
    Swipe.Direction direction = swipe.getDirection();
    if (touchCount == 1 && (direction == Swipe.Direction.UP || direction == Swipe.Direction.DOWN)) {
      vibrator.vibrate(VibrationType.SPACE_OR_MOVE_CURSOR_OR_GRANULARITY);
      emojiSearch.move(/* forward= */ direction == Swipe.Direction.DOWN);
    } else if (touchCount == 1 && direction == Swipe.Direction.RIGHT) {
      vibrator.vibrate(VibrationType.SPACE_OR_MOVE_CURSOR_OR_GRANULARITY);
      BrailleImeTypingSounds.play(this, BrailleImeTypingSounds.Key.SPACE);
      emojiSearch.addSpace();
    } else if (touchCount == 1 && direction == Swipe.Direction.LEFT) {
      if (emojiSearch.deleteCell()) {
        vibrator.vibrate(VibrationType.DELETE);
        BrailleImeTypingSounds.play(this, BrailleImeTypingSounds.Key.DELETE);
      } else {
        vibrator.vibrate(VibrationType.NOTHING_TO_DELETE);
      }
    } else if (touchCount == 2 && direction == Swipe.Direction.RIGHT) {
      vibrator.vibrate(VibrationType.NEWLINE_OR_DELETE_WORD);
      emojiSearch.insert();
    } else {
      vibrator.vibrate(VibrationType.OTHER_GESTURES);
      emojiSearch.stop(/* announce= */ true);
    }
  }

  /** Says screen-away mode, and where the charging port is when that is known. */
  private String getScreenAwayAnnouncement() {
    PortPosition position;
    if (isOrientationLocked()) {
      position = keyboardView.getLockedPortPosition();
    } else {
      OrientationMonitor.Orientation orientation = getHeldOrientation();
      position = heldPortPosition(orientation);
      if (position != null) {
        knownPortSide = orientation;
      }
    }
    return getString(
        position == null
            ? R.string.screen_away
            : switch (position) {
              case LEFT -> R.string.screen_away_port_left_announcement;
              case RIGHT -> R.string.screen_away_port_right_announcement;
              case DOWN -> R.string.screen_away_port_down_announcement;
              case UP -> R.string.screen_away_port_up_announcement;
              case NEAR, FAR -> R.string.screen_away;
            });
  }

  /**
   * Where the charging port is, from behind the screen, when the device is held like this in
   * screen-away mode, or null when that cannot be said. Only a tablet whose natural orientation is
   * portrait, with the port at the bottom, says where the port is.
   */
  @Nullable
  private PortPosition heldPortPosition(OrientationMonitor.Orientation orientation) {
    boolean phone = BrailleUtils.isPhoneSizedDevice(getResources());
    if (!phone && !Utils.isDeviceDefaultPortrait(this)) {
      return null;
    }
    return DotsOrientation.heldPortPosition(orientation, phone);
  }

  /** Says the screen is toward the user, and where the charging port is when that is known. */
  private String getFacingAnnouncement() {
    PortPosition position = getUprightPortPosition();
    return getString(
        position == null
            ? R.string.screen_toward_announcement
            : switch (position) {
              case LEFT -> R.string.screen_toward_port_left_announcement;
              case RIGHT -> R.string.screen_toward_port_right_announcement;
              case DOWN -> R.string.screen_toward_port_down_announcement;
              case UP -> R.string.screen_toward_port_up_announcement;
              case NEAR, FAR -> R.string.screen_toward_announcement;
            });
  }

  /** Where the charging port is on a tablet standing up facing the user, or null if not known. */
  @Nullable
  private PortPosition getUprightPortPosition() {
    PortPosition tabletop = keyboardView.getTabletopPortPosition();
    return tabletop == null ? null : DotsOrientation.uprightPortPosition(tabletop);
  }

  /**
   * A tablet standing up facing the user was turned, so its dots follow, and it says where the
   * charging port is now unless the dots are locked.
   */
  private void followHeldWhileFacingUser() {
    if (keyboardView == null
        || !keyboardView.isInputViewCreated()
        || !keyboardView.faceHeldRotation()
        || isOrientationLocked()) {
      return;
    }
    PortPosition position = getUprightPortPosition();
    if (position != null) {
      BrailleCommonSandFlySpeaker.getInstance()
          .speak(getPortAnnouncement(position), SandFlySpeaker.AnnounceType.INTERRUPT);
    }
  }

  /** Says tabletop mode, and where the charging port is when that is known. */
  private String getTabletopAnnouncement() {
    PortPosition position = keyboardView.getTabletopPortPosition();
    return getString(
        position == null
            ? R.string.switch_to_tabletop_announcement
            : switch (position) {
              case LEFT -> R.string.tabletop_port_left_announcement;
              case RIGHT -> R.string.tabletop_port_right_announcement;
              case NEAR -> R.string.tabletop_port_near_announcement;
              case FAR -> R.string.tabletop_port_far_announcement;
              case DOWN, UP -> R.string.switch_to_tabletop_announcement;
            });
  }

  /** Says where the charging port is, without the mode. */
  private String getPortAnnouncement(PortPosition position) {
    return getString(
        switch (position) {
          case LEFT -> R.string.port_left_announcement;
          case RIGHT -> R.string.port_right_announcement;
          case NEAR -> R.string.port_near_announcement;
          case FAR -> R.string.port_far_announcement;
          case DOWN -> R.string.port_down_announcement;
          case UP -> R.string.port_up_announcement;
        });
  }

  /**
   * The device was turned while lying flat, so the charging port is somewhere else in tabletop
   * mode. Says where when it is lying flat and not locked. Out of tabletop mode, the side still
   * turns, in case it is only tilted for a moment, but laying it flat after holding it up decides
   * the side afresh. While locked, the side still turns, so unlocking finds it.
   */
  private void onTurnedFlat(int quarters) {
    if (keyboardView == null || !keyboardView.isInputViewCreated()) {
      return;
    }
    if (layoutOrientator.isUprightFacingUser()) {
      // Standing up, the dots follow how it is held instead.
      return;
    }
    PortPosition position = keyboardView.turnTabletop(quarters);
    OrientationTrace.add(
        "turn quarters="
            + quarters
            + " port="
            + position
            + " tabletop="
            + isCurrentTableTopMode()
            + " locked="
            + isOrientationLocked());
    if (position == null || !isCurrentTableTopMode() || isOrientationLocked()) {
      return;
    }
    OrientationTrace.add("say \"" + getPortAnnouncement(position) + "\"");
    BrailleCommonSandFlySpeaker.getInstance()
        .speak(getPortAnnouncement(position), SandFlySpeaker.AnnounceType.INTERRUPT);
  }

  /** Locks the dots facing the way they are now in the current mode, or unlocks them. */
  private void toggleOrientationLock() {
    if (keyboardView == null || !keyboardView.isInputViewCreated()) {
      return;
    }
    String announcement;
    if (keyboardView.toggleOrientationLock()) {
      PortPosition position = keyboardView.getLockedPortPosition();
      announcement =
          position == null
              ? getString(R.string.orientation_locked_announcement)
              : getString(
                  R.string.orientation_locked_port_announcement, getPortAnnouncement(position));
    } else {
      // Following the device again, so the next turn in screen-away mode is said.
      knownPortSide = getHeldOrientation();
      announcement = getString(R.string.orientation_unlocked_announcement);
    }
    OrientationTrace.add("lock \"" + announcement + "\"");
    BrailleCommonSandFlySpeaker.getInstance()
        .speak(announcement, SandFlySpeaker.AnnounceType.INTERRUPT);
  }

  /**
   * Switches to the next of the user's braille languages, with contracted braille on or off as it
   * was when that language was last used, and says the language and which braille it is. Speech
   * changes to the first voice profile in the language of the table, if there is one.
   */
  private void switchToNextBrailleTable() {
    Code current = BrailleUserPreferences.readCurrentActiveInputCodeAndCorrect(this);
    Code next = BrailleUserPreferences.getNextInputCode(this);
    boolean contracted = BrailleUserPreferences.readContractedMode(this);
    BrailleUserPreferences.writeContractedModeForCode(this, current, contracted);
    boolean nextContracted =
        BrailleUserPreferences.readContractedModeForCode(this, next, contracted);
    // The preference listener would say the language and the contracted mode one over the other.
    switchingBrailleTable = true;
    try {
      BrailleUserPreferences.writeContractedMode(this, nextContracted);
      BrailleUserPreferences.writeCurrentActiveInputCode(this, next);
    } finally {
      switchingBrailleTable = false;
    }
    useVoiceProfileFor(current, next);
    String name = next.getUserFacingName(this);
    String announcement =
        next.isSupportsContracted(this)
            ? getString(
                nextContracted
                    ? R.string.switch_to_language_contracted_announcement
                    : R.string.switch_to_language_uncontracted_announcement,
                name)
            : getString(R.string.switch_to_language_announcement, name);
    if (!brailleDisplayConnectedAndNotSuspended) {
      BrailleCommonSandFlySpeaker.getInstance()
          .speak(announcement, SandFlySpeaker.AnnounceType.INTERRUPT);
    }
  }

  /**
   * Turns on the first voice profile in the language of {@code next}, or, when there is none and
   * the profile in use is in the language of {@code previous}, SandFly's default voice. A table of
   * no language, such as Unicode braille, keeps the voice in use.
   */
  private void useVoiceProfileFor(Code previous, Code next) {
    if (next.hasNoLanguage()) {
      return;
    }
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(this);
    String activeId = VoiceProfiles.activeId(prefs);
    String activeLanguage =
        activeId.isEmpty() ? "" : VoiceProfiles.read(prefs, activeId).language();
    if (isLanguageOf(activeLanguage, next)) {
      return;
    }
    String newId = null;
    for (String id : VoiceProfiles.ids(prefs)) {
      if (isLanguageOf(VoiceProfiles.read(prefs, id).language(), next)) {
        newId = id;
        break;
      }
    }
    if (newId == null && !activeId.isEmpty() && isLanguageOf(activeLanguage, previous)) {
      newId = "";
    }
    if (newId != null) {
      prefs.edit().putString(VoiceProfiles.PREF_ACTIVE, newId).apply();
    }
  }

  /**
   * Makes the keyboard's subtype the language of the braille table in use, so that apps' spell
   * checkers and dictation, which take the language from the keyboard, use it. A table of no
   * language, such as Unicode braille, keeps the subtype in use.
   */
  private void useSubtypeOfTable() {
    Code code = BrailleUserPreferences.readCurrentActiveInputCodeAndCorrect(this);
    @Nullable Locale locale = code.hasNoLanguage() ? null : code.getLocale();
    if (locale == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
      return;
    }
    String tag = locale.toLanguageTag();
    try {
      InputMethodManager imm = getSystemService(InputMethodManager.class);
      if (imm == null) {
        return;
      }
      @Nullable InputMethodSubtype current = imm.getCurrentInputMethodSubtype();
      if (current != null && tag.equals(current.getLanguageTag())) {
        return;
      }
      String imeId = new ComponentName(this, getClass()).flattenToShortString();
      InputMethodSubtype subtype =
          new InputMethodSubtype.InputMethodSubtypeBuilder()
              .setSubtypeNameResId(R.string.braille_ime_service_name)
              .setLanguageTag(tag)
              .setSubtypeLocale(locale.toString())
              .setSubtypeMode("keyboard")
              .setIsAsciiCapable(true)
              .setSubtypeId(("braille:" + tag).hashCode())
              .build();
      imm.setAdditionalInputMethodSubtypes(imeId, new InputMethodSubtype[] {subtype});
      switchInputMethod(imeId, subtype);
      BrailleImeLog.d(TAG, "Subtype language " + tag);
    } catch (RuntimeException e) {
      BrailleImeLog.w(TAG, "Cannot set the subtype language: " + e);
    }
  }

  /**
   * Gives speech the language of the braille table in use, which keyboard echo is said in where
   * speech has a voice for it. A table of no language, such as Unicode braille, gives none.
   */
  private void followTypingLanguage() {
    Code code = BrailleUserPreferences.readCurrentActiveInputCodeAndCorrect(this);
    LanguageSwitch.setKeyboardLanguage(this, code.hasNoLanguage() ? null : code.getLocale());
  }

  /** Whether the language tag {@code tag} is the language of the braille table {@code code}. */
  private static boolean isLanguageOf(String tag, Code code) {
    if (tag.isEmpty() || code.getLocale() == null) {
      return false;
    }
    return Locale.forLanguageTag(tag).getLanguage().equals(code.getLocale().getLanguage());
  }

  /** Whether the dots are locked facing one way in the current mode. */
  private boolean isOrientationLocked() {
    return keyboardView != null && keyboardView.isOrientationLocked();
  }

  /**
   * Says the held-back screen-away announcement. The first since the keyboard opened is queued
   * after the same delay as before, so it still follows TalkBack saying the previous keyboard is
   * hidden. Later ones interrupt, as they answer the user moving the device.
   */
  private void speakScreenAwayAnnouncement(String announcement) {
    OrientationTrace.add("say \"" + announcement + "\"");
    if (screenAwayAnnouncementFirst) {
      long waited = SystemClock.uptimeMillis() - screenAwayAnnouncementHeldAtMs;
      BrailleCommonSandFlySpeaker.getInstance()
          .speak(announcement, (int) Math.max(0, ANNOUNCE_DELAY_MS - waited));
    } else {
      BrailleCommonSandFlySpeaker.getInstance()
          .speak(announcement, SandFlySpeaker.AnnounceType.INTERRUPT);
    }
    screenAwayAnnouncementFirst = false;
  }

  private void cancelScreenAwayAnnouncement() {
    screenAwayAnnouncementPending = false;
    screenAwayAnnouncementHandler.removeCallbacks(screenAwayAnnouncementTimeout);
  }

  /**
   * How the device is held, as its dots follow it: a phone's dots turn by the reading at the start
   * of each gesture, while a tablet's turn by the settled orientation, which does not flicker near
   * 45 degrees.
   */
  private OrientationMonitor.Orientation getHeldOrientation() {
    return BrailleUtils.isPhoneSizedDevice(getResources())
        ? OrientationMonitor.getInstance().getCurrentOrientation()
        : HeldOrientationTracker.getLastHeld();
  }

  /** Whether holding the device like this in screen-away mode shows where the charging port is. */
  private boolean isPortSide(OrientationMonitor.Orientation orientation) {
    return heldPortPosition(orientation) != null;
  }

  /**
   * Says where the charging port is when the user turns the device in screen-away mode. The first
   * position after the keyboard opens is only remembered, because the screen-away announcement says
   * it, and turning through a position that cannot be said says nothing.
   */
  private void announcePortSideIfTurned(OrientationMonitor.Orientation orientation) {
    if (BrailleUserPreferences.readLayoutMode(this).isSlate()) {
      return;
    }
    if (screenAwayAnnouncementPending && isPortSide(orientation)) {
      cancelScreenAwayAnnouncement();
      speakScreenAwayAnnouncement(getScreenAwayAnnouncement());
      return;
    }
    if (!isPortSide(orientation)
        || orientation == knownPortSide
        || keyboardView == null
        || !keyboardView.isInputViewCreated()
        || isCurrentTableTopMode()
        || isOrientationLocked()) {
      return;
    }
    boolean turned = knownPortSide != OrientationMonitor.Orientation.UNKNOWN;
    knownPortSide = orientation;
    if (turned) {
      OrientationTrace.add("say \"" + getPortAnnouncement(heldPortPosition(orientation)) + "\"");
      BrailleCommonSandFlySpeaker.getInstance()
          .speak(
              getPortAnnouncement(heldPortPosition(orientation)),
              SandFlySpeaker.AnnounceType.INTERRUPT);
    }
  }

  private final OrientationMonitor.Callback orientationMonitorCallback =
      new OrientationMonitor.Callback() {
        @Override
        public void onOrientationChanged(OrientationMonitor.Orientation orientation) {
          OrientationTrace.add("monitor " + orientation);
          if (orientationCallbackDelegate != null) {
            orientationCallbackDelegate.onOrientationChanged(orientation);
          }
          if (BrailleUtils.isPhoneSizedDevice(getResources())) {
            announcePortSideIfTurned(orientation);
          }
        }
      };

  private final BrailleInputView.Callback inputPlaneCallback =
      new BrailleInputView.Callback() {
        @Override
        public void onTabletopPortSideDecided() {
          flatTurnDetector.reset();
        }

        @Override
        public boolean wasHeldUprightInScreenAway() {
          // With the layout chosen by hand, screen-away mode is always screen-away typing.
          return !layoutOrientatorCallback.useSensorsToDetectLayout()
              || layoutOrientator.wasHeldUprightInScreenAway();
        }

        @Override
        public boolean onSwipeProduced(Swipe swipe) {
          RecentUserInput.mark();
          if (emojiSearch.isActive()) {
            performEmojiSearchSwipe(swipe);
            escapeReminder.restartTimer();
            return true;
          }
          if (brailleImeGestureController.performSwipeAction(swipe)) {
            showOnBrailleDisplay();
            if (!brailleDisplayConnectedAndNotSuspended) {
              escapeReminder.restartTimer();
            }
            return true;
          }
          return false;
        }

        @Override
        public boolean onDotHoldAndDotSwipe(DotHoldSwipe dotHoldSwipe) {
          RecentUserInput.mark();
          if (emojiSearch.isActive()) {
            BrailleImeVibrator.getInstance(BrailleIme.this).vibrate(VibrationType.OTHER_GESTURES);
            emojiSearch.stop(/* announce= */ true);
            return true;
          }
          if (brailleImeGestureController.performDotHoldAndSwipeAction(dotHoldSwipe)) {
            showOnBrailleDisplay();
            return true;
          }
          return false;
        }

        @Override
        public boolean hasDotStartSwipeAction(DotStartSwipe dotStartSwipe) {
          // Emoji search keeps its own swipes.
          return !emojiSearch.isActive() && brailleImeGestureController.hasAction(dotStartSwipe);
        }

        @Override
        public boolean onDotStartSwipe(DotStartSwipe dotStartSwipe) {
          RecentUserInput.mark();
          if (brailleImeGestureController.performDotStartSwipeAction(dotStartSwipe)) {
            showOnBrailleDisplay();
            if (!brailleDisplayConnectedAndNotSuspended) {
              escapeReminder.restartTimer();
            }
            return true;
          }
          return false;
        }

        @Override
        public boolean isCalibrationHoldRecognized(
            boolean inTwoStepCalibration, int pointersHeldCount) {
          return isSixDotCalibration(pointersHeldCount)
              || isEightDotCalibration(pointersHeldCount)
              || (inTwoStepCalibration && isConfirmedTwoStepCalibration(pointersHeldCount));
        }

        @Override
        public boolean isQuickCalibrationEnabled() {
          return BrailleUserPreferences.readQuickCalibration(BrailleIme.this);
        }

        @Override
        public boolean isDotTrackingEnabled() {
          return BrailleUserPreferences.readDotTracking(BrailleIme.this);
        }

        @Override
        public boolean onHoldProduced(int pointersHeldCount) {
          RecentUserInput.mark();
          return brailleImeGestureController.performDotHoldAction(pointersHeldCount);
        }

        @Nullable
        @Override
        public String onBrailleProduced(BrailleCharacter brailleChar) {
          RecentUserInput.mark();
          if (emojiSearch.isActive()) {
            BrailleImeVibrator.getInstance(BrailleIme.this)
                .vibrate(VibrationType.BRAILLE_COMMISSION);
            BrailleImeTypingSounds.play(BrailleIme.this, BrailleImeTypingSounds.Key.CHARACTER);
            emojiSearch.addCell(brailleChar);
            escapeReminder.restartTimer();
            return null;
          }
          String result = brailleImeGestureController.performTyping(brailleChar);
          if (!TextUtils.isEmpty(result)) {
            escapeReminder.restartTimer();
          }
          return result;
        }

        @Override
        public boolean onCalibration(
            CalibrationTriggeredType calibration, FingersPattern fingersPattern) {
          calibrationAnnouncementHandler.removeCallbacksAndMessages(null);
          boolean processed = false;
          if (isCalibrationSucceeded(fingersPattern)) {
            playCalibrationDoneSoundAndAnnouncement(
                getString(
                    fingersPattern == FingersPattern.REMAINING_THREE_FINGERS
                            || fingersPattern == FingersPattern.REMAINING_FOUR_FINGERS
                        ? R.string.remaining_calibration_finish_announcement
                        : R.string.calibration_finish_announcement));
            keyboardView.saveInputViewPoints();
            escapeReminder.startTimer();
            processed = true;
            brailleImeAnalytics.logCalibrationFinish(
                mapCalibrationToType(calibration), isCurrentTableTopMode(), isEightDotsBraille());
          } else if ((calibration == CalibrationTriggeredType.MANUAL
                  && fingersPattern == FingersPattern.NO_FINGERS)
              || fingersPattern == FingersPattern.FIVE_FINGERS
              || fingersPattern == FingersPattern.SIX_FINGERS
              || fingersPattern == FingersPattern.SEVEN_FINGERS) {
            escapeReminder.cancelTimer();
            processed = true;
            brailleImeAnalytics.logCalibrationStarted(
                mapCalibrationToType(calibration), isCurrentTableTopMode(), isEightDotsBraille());
            // Add 6/7 dots calibration for 8-dot braille. Wait for showing braille keyboard and
            // layout mode announcement finish.
            calibrationAnnouncementHandler.postDelayed(
                () ->
                    BrailleCommonSandFlySpeaker.getInstance()
                        .speak(
                            getTwoStepsCalibrationAnnounceString(fingersPattern),
                            getRepeatAnnouncementRunnable(
                                getRepeatedTwoStepCalibrationAnnounceString(fingersPattern))),
                ANNOUNCE_CALIBRATION_DELAY_MS);
          } else if (fingersPattern == FingersPattern.FIRST_THREE_FINGERS
              || fingersPattern == FingersPattern.FIRST_FOUR_FINGERS) {
            processed = true;
            playCalibrationDoneSoundAndAnnouncement(
                getTwoStepsCalibrationAnnounceString(fingersPattern));
          }
          return processed;
        }

        @Override
        public void onCalibrationFailed(CalibrationTriggeredType calibration) {
          brailleImeAnalytics.logCalibrationFailed(
              mapCalibrationToType(calibration), isCurrentTableTopMode(), isEightDotsBraille());
          calibrationAnnouncementHandler.removeCallbacksAndMessages(null);
          BrailleCommonSandFlySpeaker.getInstance()
              .speak(
                  getString(R.string.calibration_fail_announcement),
                  SandFlySpeaker.AnnounceType.INTERRUPT);
          if (calibration != CalibrationTriggeredType.MANUAL) {
            BrailleCommonSandFlySpeaker.getInstance()
                .speak(
                    getString(
                        R.string.calibration_fail_try_again_announcement,
                        getCurrentTypingLanguageType(getApplicationContext()).getDotCount()));
          }
        }

        @Override
        public void onDotToPlace(int dot, int tooCloseTo) {
          calibrationAnnouncementHandler.removeCallbacksAndMessages(null);
          String next = getString(R.string.place_dot_announcement, dot);
          String announcement =
              tooCloseTo == 0
                  ? next
                  : getString(R.string.place_dot_too_close_announcement, tooCloseTo) + " " + next;
          BrailleCommonSandFlySpeaker.getInstance()
              .speak(
                  announcement,
                  SandFlySpeaker.AnnounceType.INTERRUPT,
                  getRepeatAnnouncementRunnable(next));
        }

        @Override
        public void onDotPlacementEnded(int result) {
          calibrationAnnouncementHandler.removeCallbacksAndMessages(null);
          // Stops the prompts that repeat.
          instructionSpeechId.incrementAndGet();
          if (result == DotPlacement.DONE) {
            playCalibrationDoneSoundAndAnnouncement(
                getString(R.string.remaining_calibration_finish_announcement));
            keyboardView.saveInputViewPoints();
          } else {
            BrailleCommonSandFlySpeaker.getInstance()
                .speak(
                    getString(
                        result == DotPlacement.OUT_OF_ORDER
                            ? R.string.place_dots_out_of_order_announcement
                            : R.string.place_dots_cancelled_announcement),
                    SandFlySpeaker.AnnounceType.INTERRUPT);
          }
          // Also cancelled as the keyboard hides, when no reminder is due.
          if (result != DotPlacement.CANCELLED) {
            escapeReminder.startTimer();
          }
        }

        @Override
        public void onTwoStepCalibrationRetry(boolean isFirstStep) {
          calibrationAnnouncementHandler.removeCallbacksAndMessages(null);
          boolean reverseDot = BrailleUserPreferences.readReverseDotsMode(BrailleIme.this);
          String announcement =
              getString(
                  isEightDotsBraille()
                      ? R.string.calibration_hold_left_or_right_four_finger_announcement
                      : R.string.calibration_hold_left_or_right_three_finger_announcement,
                  isFirstStep
                      ? getString(reverseDot ? R.string.right_hand : R.string.left_hand)
                      : getString(reverseDot ? R.string.left_hand : R.string.right_hand));
          BrailleCommonSandFlySpeaker.getInstance()
              .speak(
                  announcement,
                  SandFlySpeaker.AnnounceType.INTERRUPT,
                  getRepeatAnnouncementRunnable(announcement));
        }

        private boolean isCalibrationSucceeded(FingersPattern fingersPattern) {
          boolean currentInputCodeEightDot = isEightDotsBraille();
          return (fingersPattern == FingersPattern.REMAINING_THREE_FINGERS
                  && !currentInputCodeEightDot)
              || (fingersPattern == FingersPattern.REMAINING_FOUR_FINGERS
                  && currentInputCodeEightDot)
              || (fingersPattern == FingersPattern.SIX_FINGERS && !currentInputCodeEightDot)
              || (fingersPattern == FingersPattern.EIGHT_FINGERS && currentInputCodeEightDot);
        }

        private BrailleImeAnalytics.CalibrationTriggeredType mapCalibrationToType(
            CalibrationTriggeredType calibration) {
          return switch (calibration) {
            case FIVE_FINGERS -> BrailleImeAnalytics.CalibrationTriggeredType.FIVE_FINGER;
            case SIX_FINGERS -> BrailleImeAnalytics.CalibrationTriggeredType.SIX_FINGER;
            case SEVEN_FINGERS -> BrailleImeAnalytics.CalibrationTriggeredType.SEVEN_FINGER;
            case EIGHT_FINGERS -> BrailleImeAnalytics.CalibrationTriggeredType.EIGHT_FINGER;
            case MANUAL -> BrailleImeAnalytics.CalibrationTriggeredType.MANUAL;
          };
        }

        private void playCalibrationDoneSoundAndAnnouncement(String announcement) {
          for (int i = 0; i < CALIBRATION_EARCON_REPEAT_COUNT; i++) {
            feedbackManager.emitFeedback(
                FeedbackManager.Type.CALIBRATION, CALIBRATION_EARCON_DELAY_MS * i);
          }
          // Wait a second for playing sound and then speak the post-action announcement.
          BrailleCommonSandFlySpeaker.getInstance()
              .speak(
                  announcement,
                  ANNOUNCE_CALIBRATION_DELAY_MS,
                  SandFlySpeaker.AnnounceType.INTERRUPT);
        }

        private boolean isEightDotCalibration(int pointersHeldCount) {
          // Do 2-step calibration for 5/6/7 dots.
          return (5 <= pointersHeldCount && pointersHeldCount <= 8) && isEightDotsBraille();
        }

        private boolean isSixDotCalibration(int pointersHeldCount) {
          return (pointersHeldCount == 5 || pointersHeldCount == 6) && !isEightDotsBraille();
        }

        private boolean isConfirmedTwoStepCalibration(int pointersHeldCount) {
          return isEightDotsBraille() ? pointersHeldCount == 4 : pointersHeldCount == 3;
        }
      };

  private final KeyboardViewCallback keyboardViewCallback =
      new KeyboardViewCallback() {
        @Override
        public void onViewReady() {
          BrailleImeLog.d(TAG, "onViewReady");
          activateIfNeeded();
          startAnalyticsPossibly();
          if (!keyboardView.isTutorialShown()) {
            showOnBrailleDisplay();
          }
        }

        @Override
        public void onViewUpdated() {
          BrailleImeLog.d(TAG, "onViewUpdated");
          if (!contextMenuDialog.isShowing() && tutorialState != INTRO) {
            activateBrailleIme();
          }
        }

        @Override
        public void onViewCleared() {
          BrailleImeLog.d(TAG, "onViewCleared");
          deactivateIfNeeded();
          // Finish session while screen off because no called onFinishInputView() in this case.
          brailleImeAnalytics.collectSessionEvents();
        }

        @Override
        public void onViewClearedForSystem() {
          cancelRestoreAfterSystem();
          restoreAfterSystemStartUptimeMs = SystemClock.uptimeMillis();
          restoreAfterSystemFoundBack = false;
          mainHandler.postDelayed(restoreAfterSystem, RESTORE_AFTER_SYSTEM_CHECK_MS);
        }

        @Override
        public boolean isHideScreenMode() {
          return sandFlyForBrailleIme.isHideScreenMode();
        }
      };

  private final BrailleDisplayImeStripView.CallBack brailleDisplayKeyboardCallback =
      new BrailleDisplayImeStripView.CallBack() {
        @Override
        public void onSwitchToOnscreenKeyboard() {
          BrailleImeLog.d(TAG, "onStripClicked");
          brailleDisplayConnectedAndNotSuspended = false;
          updateInputView();
          BrailleCommonSandFlySpeaker.getInstance()
              .speak(
                  getString(R.string.switch_on_screen_keyboard_announcement),
                  SandFlySpeaker.AnnounceType.INTERRUPT);
          keyboardView.setTableMode(isCurrentTableTopMode());
          brailleDisplayForBrailleIme.suspendInFavorOfBrailleKeyboard();
        }

        @Override
        public void onSwitchToNextKeyboard() {
          switchToNextInputMethod();
        }
      };

  private void showOnBrailleDisplay() {
    showOnBrailleDisplay(/* retranslate= */ false);
  }

  private void showOnBrailleDisplay(boolean retranslate) {
    if (!isInputViewShown()) {
      return;
    }
    mainHandler.post(
        () -> {
          if (brailleDisplayForBrailleIme == null || editBuffer == null || !isConnectionValid()) {
            return;
          }
          ResultForDisplay result =
              ResultForDisplay.builder()
                  .setHoldingsInfo(editBuffer.getHoldingsInfo(getImeConnection()))
                  .setOnScreenText(EditBufferUtils.getTextFieldText(getCurrentInputConnection()))
                  .setTextSelection(
                      BrailleCommonUtils.getTextSelection(getCurrentInputConnection()))
                  .setIsMultiLine(
                      EditBufferUtils.isMultiLineField(getCurrentInputEditorInfo().inputType))
                  .setAction(Utils.getActionLabel(this, getCurrentInputEditorInfo()).toString())
                  .setHint(Utils.getHint(getImeConnection()).toString())
                  .setTextMasked(
                      BrailleCommonUtils.isPasswordField(getCurrentInputEditorInfo())
                          && !BrailleCommonUtils.isVisiblePasswordField(
                              getCurrentInputEditorInfo()))
                  .setRetranslate(retranslate)
                  .build();
          brailleDisplayForBrailleIme.showOnDisplay(result);
        });
  }

  private boolean isConnectionValid() {
    if (getCurrentInputConnection() == null) {
      BrailleImeLog.e(TAG, "lack of InputConnection");
      return false;
    }
    if (getCurrentInputEditorInfo() == null) {
      BrailleImeLog.e(TAG, "lack of InputEditorInfo");
      return false;
    }
    return true;
  }

  @VisibleForTesting
  boolean isCurrentTableTopMode() {
    Optional<TouchDots> layoutOptional = layoutOrientator.getDetectedLayout();
    TouchDots mode = BrailleUserPreferences.readLayoutMode(this);
    return mode == TouchDots.TABLETOP
        || (mode == TouchDots.AUTO_DETECT
            && layoutOptional.isPresent()
            && layoutOptional.get() == TouchDots.TABLETOP);
  }

  private ImeConnection getImeConnection() {
    AnnounceType announceType = SILENCE;
    if (sandFlyForBrailleIme != null
        && sandFlyForBrailleIme.shouldEchoBrailleCharacters(
            brailleDisplayForBrailleIme.isBrailleDisplayConnectedAndNotSuspended())) {
      announceType = NORMAL;
    }
    return new ImeConnection(
        getCurrentInputConnection(), getCurrentInputEditorInfo(), announceType);
  }

  private final OnSharedPreferenceChangeListener onSharedPreferenceChangeListener =
      new OnSharedPreferenceChangeListener() {
        @Override
        public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
          if (key.equals(getString(R.string.pref_brailleime_translator_code))) {
            Code newCode =
                BrailleUserPreferences.readCurrentActiveInputCodeAndCorrect(BrailleIme.this);
            if (!brailleDisplayConnectedAndNotSuspended && !switchingBrailleTable) {
              BrailleCommonSandFlySpeaker.getInstance()
                  .speak(
                      getString(
                          R.string.switch_to_language_announcement,
                          newCode.getUserFacingName(BrailleIme.this)),
                      SandFlySpeaker.AnnounceType.INTERRUPT);
            }
            if (keyboardView.getBrailleInputViewDotCount()
                != BrailleUserPreferences.getCurrentTypingLanguageType(BrailleIme.this)
                    .getDotCount()) {
              keyboardView.refreshInputView();
            }
            refreshEditBufferAndBrailleDisplay();
            useSubtypeOfTable();
            if (typingInField) {
              followTypingLanguage();
            }
          } else if (key.equals(getString(R.string.pref_brailleime_layout_mode))) {
            // A slate layout, or back from one.
            if (keyboardView != null && keyboardView.isInputViewCreated()) {
              keyboardView.refreshInputView();
            }
          } else if (key.startsWith(getString(R.string.pref_brailleime_orientation_lock))) {
            // Set in the braille keyboard settings, or by Lock or unlock orientation.
            if (keyboardView != null && keyboardView.isInputViewCreated()) {
              keyboardView.updateOrientationLock();
            }
          } else if (key.equals(getString(R.string.pref_brailleime_tablet_held_up_faces_away))) {
            tabletHeldUpFacesAway =
                BrailleUserPreferences.readTabletHeldUpFacesAway(BrailleIme.this);
          } else if (key.equals(getString(R.string.pref_braille_contracted_mode))) {
            boolean contractedMode = BrailleUserPreferences.readContractedMode(BrailleIme.this);
            if (BrailleUserPreferences.readCurrentActiveInputCodeAndCorrect(BrailleIme.this)
                .isSupportsContracted(BrailleIme.this)) {
              BrailleImeAnalytics.getInstance(BrailleIme.this).logContractedToggle(contractedMode);
            }
            if (!brailleDisplayConnectedAndNotSuspended && !switchingBrailleTable) {
              BrailleCommonSandFlySpeaker.getInstance()
                  .speak(
                      getString(
                          contractedMode
                              ? R.string.switched_to_contracted_announcement
                              : R.string.switched_to_uncontracted_announcement),
                      SandFlySpeaker.AnnounceType.INTERRUPT);
            }
            refreshEditBufferAndBrailleDisplay();
          }
        }

        private void refreshEditBufferAndBrailleDisplay() {
          if (editBuffer != null) {
            editBuffer.commit(getImeConnection());
          }
          createEditBuffer();
          getWindow().setTitle(Utils.getBrailleKeyboardDisplayName(BrailleIme.this));
          showOnBrailleDisplay(/* retranslate= */ true);
        }
      };

  private final ContextMenuDialog.Callback contextMenuDialogCallback =
      new ContextMenuDialog.Callback() {
        @Override
        public void onDialogHidden() {
          activateBrailleIme();
          startAnalyticsPossibly();
          layoutOrientator.startIfNeeded();
          escapeReminder.startTimer();
          showOnBrailleDisplay();
        }

        @Override
        public void onDialogShown() {
          deactivateBrailleIme();
          brailleImeAnalytics.collectSessionEvents();
          escapeReminder.cancelTimer();
          layoutOrientator.stop();
        }

        @Override
        public void onLaunchSettings() {
          Intent intent = new Intent();
          ComponentName name =
              new ComponentName(getPackageName(), BrailleImePreferencesActivity.class.getName());
          intent.setComponent(name);
          intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
          startActivity(intent);
        }

        @Override
        public void onTutorialOpen() {
          reactivate(INTRO);
        }

        @Override
        public void onTutorialClosed() {}

        @Override
        public void onCalibration() {
          activateBrailleIme();
          layoutOrientator.startIfNeeded();
          keyboardView.calibrateBrailleInputView();
        }

        @Override
        public void onDotPlacement() {
          activateBrailleIme();
          layoutOrientator.startIfNeeded();
          calibrationAnnouncementHandler.removeCallbacksAndMessages(null);
          if (!keyboardView.startDotPlacement()) {
            BrailleCommonSandFlySpeaker.getInstance()
                .speak(
                    getString(R.string.calibration_fail_announcement),
                    SandFlySpeaker.AnnounceType.INTERRUPT);
            return;
          }
          escapeReminder.cancelTimer();
          String prompt =
              getString(R.string.place_dots_start_announcement)
                  + " "
                  + getString(R.string.place_dot_announcement, 1);
          // After the keyboard shows again and says its layout, as for Update dot positions.
          calibrationAnnouncementHandler.postDelayed(
              () ->
                  BrailleCommonSandFlySpeaker.getInstance()
                      .speak(
                          prompt,
                          getRepeatAnnouncementRunnable(
                              getString(R.string.place_dot_announcement, 1))),
              ANNOUNCE_CALIBRATION_DELAY_MS);
        }
      };

  private final TutorialCallback tutorialCallback =
      new TutorialCallback() {
        @Override
        public void onBrailleImeActivated() {
          activateBrailleIme();
        }

        @Override
        public void onBrailleImeInactivated() {
          deactivateBrailleIme();
        }

        @Override
        public void onAudialAnnounce(
            String announcement,
            int delayMs,
            SandFlySpeaker.AnnounceType announceType,
            UtteranceCompleteRunnable utteranceCompleteRunnable) {
          BrailleCommonSandFlySpeaker.getInstance()
              .speak(announcement, delayMs, announceType, utteranceCompleteRunnable);
        }

        @Override
        public void onPlaySound(FeedbackManager.Type type) {
          feedbackManager.emitFeedback(type);
        }

        @Override
        public void onSwitchToNextInputMethod() {
          switchToNextInputMethod();
          brailleImeAnalytics.logTutorialFinishedBySwitchToNextInputMethod();
        }

        @Override
        public void onLaunchSettings() {
          contextMenuDialogCallback.onLaunchSettings();
          brailleImeAnalytics.logTutorialFinishedByLaunchSettings();
        }

        @Override
        public void onTutorialFinished() {
          BrailleUserPreferences.setTutorialFinished(getApplicationContext());
          sandFlyForBrailleIme.restoreSilenceOnProximity();
          brailleImeAnalytics.logTutorialFinishedByTutorialCompleted();
          reactivate(NONE);
        }

        @Override
        public void onRestartTutorial() {
          reactivate(keyboardView.getTutorialStatus());
        }

        @Override
        public void registerOrientationChange(OrientationMonitor.Callback callBack) {
          orientationCallbackDelegate = callBack;
        }

        @Override
        public void unregisterOrientationChange() {
          orientationCallbackDelegate = null;
        }
      };

  private final EscapeReminder.Callback escapeReminderCallback =
      new EscapeReminder.Callback() {
        @Override
        public void onRemind(SpeechController.UtteranceCompleteRunnable utteranceCompleteRunnable) {
          BrailleCommonSandFlySpeaker.getInstance()
              .speak(
                  getString(R.string.reminder_announcement),
                  ANNOUNCE_DELAY_MS,
                  utteranceCompleteRunnable);
        }

        @Override
        public boolean shouldAnnounce() {
          // A reminder spoken as the keyboard closes completes after onDestroy.
          return keyboardView != null
              && keyboardView.isViewContainerCreated()
              && tutorialState == NONE;
        }
      };

  private final SandFlyOffDialog.Callback sandFlyOffDialogCallback =
      new SandFlyOffDialog.Callback() {
        @Override
        public void onSwitchToNextIme() {
          switchToNextInputMethod();
        }

        @Override
        public void onLaunchSettings() {
          // Highlight TalkBack item in Accessibility Settings upon arriving there (Pixel only).
          highlightSandFlySettings(BrailleIme.this);
          // Collapse notification panel (quick settings).
          collapseNotificationPanel(BrailleIme.this);
        }
      };

  private final SandFlySuspendDialog.Callback sandFlySuspendDialogCallback =
      new SandFlySuspendDialog.Callback() {
        @Override
        public void onSwitchToNextIme() {
          switchToNextInputMethod();
        }
      };

  private final TooFewTouchPointsDialog.Callback tooFewTouchPointsDialogCallback =
      new TooFewTouchPointsDialog.Callback() {
        @Override
        public void onSwitchToNextIme() {
          switchToNextInputMethod();
        }
      };

  private final PhoneStateListener phoneStateListener =
      new PhoneStateListener() {
        @Override
        public void onCallStateChanged(int state, String incomingNumber) {
          if (state == TelephonyManager.CALL_STATE_RINGING) {
            // Close keyboard when phone call coming.
            if (keyboardView.isViewContainerCreated()) {
              hideSelf();
            }
          }
        }
      };

  private final BrailleImeForBrailleDisplay brailleImeForBrailleDisplay =
      new BrailleImeForBrailleDisplay() {
        @Override
        public void onBrailleDisplayConnected() {
          BrailleImeLog.d(TAG, "onBrailleDisplayConnected");
          brailleDisplayConnectedAndNotSuspended = true;
          // Typing on the display needs no touch points.
          tooFewTouchPointsDialog.dismiss();
          // A display that is also a physical keyboard, over HID, shows this keyboard again.
          updateInputViewShown();
          updateInputView();
        }

        @Override
        public void onBrailleDisplayDisconnected() {
          BrailleImeLog.d(TAG, "onBrailleDisplayDisconnected");
          brailleDisplayConnectedAndNotSuspended = false;
          // With a physical keyboard still connected, this keyboard hides again.
          updateInputViewShown();
          if (isInputViewShown() && shouldShowTooFewTouchPointsDialog()) {
            // The display's strip goes; showKeyboardView() shows the touch points dialog.
            keyboardView.tearDown();
          }
          if (showKeyboardView()) {
            updateInputView();
          }
        }

        @Override
        public boolean performImeAction(ImeAction action) {
          boolean result = brailleImeActor.performAction((BrailleImeAction) action);
          if (result) {
            showOnBrailleDisplay();
          }
          return result;
        }

        @Override
        public boolean sendBrailleDots(BrailleCharacter brailleCharacter) {
          keyboardView.getStripView().animateInput(brailleCharacter.toDotNumbers());
          boolean result;
          if (brailleCharacter.isEmpty()) {
            result = brailleImeActor.performAction(BrailleImeAction.ADD_SPACE_OR_NEXT_ITEM);
          } else if (brailleCharacter.equals(BrailleCharacter.DOT7)) {
            result =
                brailleImeActor.performAction(BrailleImeAction.DELETE_CHARACTER_OR_PREVIOUS_ITEM);
          } else if (brailleCharacter.equals(BrailleCharacter.DOT8)) {
            result = commitHoldingsAndPerformEnterKeyAction();
          } else {
            result =
                !TextUtils.isEmpty(brailleImeActor.performTyping(brailleCharacter, () -> {}));
          }
          if (result) {
            showOnBrailleDisplay();
          }
          return result;
        }

        @Override
        public boolean moveTextFieldCursor(int toIndex) {
          boolean result = editBuffer.moveTextFieldCursor(getImeConnection(), toIndex);
          if (result) {
            speakCharacterAtRouting(toIndex);
            showOnBrailleDisplay();
          }
          return result;
        }

        /** Speaks the character that a routing key moved the cursor to, when turned on. */
        private void speakCharacterAtRouting(int index) {
          if (!BrailleUserPreferences.readSpeakCharacterAtRouting(BrailleIme.this)
              || BrailleCommonUtils.isPasswordField(getCurrentInputEditorInfo())
              || getCurrentInputConnection() == null) {
            return;
          }
          String text = EditBufferUtils.getTextFieldText(getCurrentInputConnection());
          if (index < 0 || index >= text.length()) {
            return;
          }
          int end = index + Character.charCount(text.codePointAt(index));
          EditBufferUtils.speak(
              BrailleIme.this,
              BrailleCommonSandFlySpeaker.getInstance(),
              text.substring(index, end));
        }

        @Override
        public boolean moveHoldingsCursor(int toIndex) {
          boolean result = editBuffer.moveHoldingsCursor(getImeConnection(), toIndex);
          if (result) {
            showOnBrailleDisplay();
          }
          return result;
        }

        @Override
        public void commitHoldings() {
          if (editBuffer != null) {
            editBuffer.commit(getImeConnection());
          }
        }

        @Override
        public boolean commitHoldingsAndPerformEnterKeyAction() {
          if (EditBufferUtils.isMultiLineField(getCurrentInputEditorInfo().inputType)) {
            return performImeAction(BrailleImeAction.ADD_NEWLINE);
          }
          commitHoldings();
          if (getCurrentInputConnection()
              .sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))) {
            return getCurrentInputConnection()
                .sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
          }
          return false;
        }

        @Override
        public void updateResultForDisplay() {
          showOnBrailleDisplay();
        }

        @Override
        public boolean isBrailleKeyboardActivated() {
          return isInputViewShown() && isSandFlyEnabled();
        }

        @Override
        public boolean handleBrailleKeyForBARDMobile(int keyCode) {
          // Only handle Bard application.
          if (getCurrentInputEditorInfo() == null
              || !Objects.equals(getCurrentInputEditorInfo().packageName, BARD_PACKAGE_NAME)) {
            return false;
          }
          // To allow BARD Mobile to receive keyboard shortcuts, must use English computer braille.
          // See BARD Mobile keyboard shortcuts:
          // https://nlsbard.loc.gov/apidocs/BARDMobile.userguide.iOS.1.0.html#BrailleShortcutKeys7.3
          BrailleTranslator translator =
              BrailleUserPreferences.readTranslatorFactory(BrailleIme.this)
                  .create(BrailleIme.this, Code.EN_NABCC.name(), /* contractedMode= */ false);
          String key = translator.translateToPrint(new BrailleWord(new byte[] {(byte) keyCode}));
          return getCurrentInputConnection().commitText(key, /* newCursorPosition= */ 1);
        }
      };

  @VisibleForTesting
  public ContextMenuDialog.Callback testing_getContextMenuDialogCallback() {
    return contextMenuDialogCallback;
  }

  @VisibleForTesting
  public BrailleImeForSandFly testing_getBrailleImeForSandFly() {
    return brailleImeForSandFly;
  }

  @VisibleForTesting
  public BrailleInputView.Callback testing_getInputPlaneCallback() {
    return inputPlaneCallback;
  }

  @VisibleForTesting
  public BrailleImeActor.Callback testing_getActorCallback() {
    return brailleImeActorCallback;
  }

  @VisibleForTesting
  public void testing_setGestureController(BrailleImeGestureController gestureController) {
    this.brailleImeGestureController = gestureController;
  }

  @VisibleForTesting
  public BrailleImeGestureController testing_getGestureController() {
    return brailleImeGestureController;
  }

  @VisibleForTesting
  public void testing_setEditBuffer(EditBuffer editBuffer) {
    this.editBuffer = editBuffer;
  }

  @VisibleForTesting
  public KeyboardView testing_getKeyboardView() {
    return keyboardView;
  }

  @VisibleForTesting
  public void testing_setBrailleImeAnalytics(BrailleImeAnalytics brailleImeAnalytics) {
    this.brailleImeAnalytics = brailleImeAnalytics;
  }

  @VisibleForTesting
  public void testing_setSandFlyOffDialog(SandFlyOffDialog dialog) {
    sandflyOffDialog = dialog;
  }

  @VisibleForTesting
  public BrailleDisplayImeStripView.CallBack testing_getStripViewCallback() {
    return brailleDisplayKeyboardCallback;
  }

  @VisibleForTesting
  public BrailleDisplayForBrailleIme testing_getBrailleDisplayForBrailleIme() {
    return brailleDisplayForBrailleIme;
  }

  @VisibleForTesting
  public void testing_setTutorialState(State state) {
    tutorialState = state;
  }

  @Override
  protected void dump(FileDescriptor fd, PrintWriter writer, String[] args) {
    super.dump(fd, writer, args);
    OrientationTrace.dump(writer);
  }
}
