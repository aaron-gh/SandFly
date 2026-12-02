package com.google.android.accessibility.talkback.braille;

import static android.view.accessibility.AccessibilityNodeInfo.FOCUS_ACCESSIBILITY;
import static android.view.accessibility.AccessibilityNodeInfo.FOCUS_INPUT;
import static com.google.android.accessibility.talkback.Feedback.PassThroughMode.Action.LOCK_PASS_THROUGH;
import static com.google.android.accessibility.talkback.selector.SelectorController.Setting.GRANULARITY_CHARACTERS;
import static com.google.android.accessibility.talkback.selector.SelectorController.Setting.GRANULARITY_LINES;
import static com.google.android.accessibility.talkback.selector.SelectorController.Setting.GRANULARITY_PARAGRAPHS;
import static com.google.android.accessibility.talkback.selector.SelectorController.Setting.GRANULARITY_TYPO;
import static com.google.android.accessibility.talkback.selector.SelectorController.Setting.GRANULARITY_WORDS;
import static com.google.android.accessibility.talkback.selector.SelectorController.Setting.TABLET_HELD_UP_FACES_AWAY;
import static com.google.android.accessibility.utils.Performance.EVENT_ID_UNTRACKED;
import static com.google.android.accessibility.utils.monitor.InputModeTracker.INPUT_MODE_BRAILLE_KEYBOARD;
import static com.google.common.collect.ImmutableSet.toImmutableSet;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Region;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import com.google.android.accessibility.braille.interfaces.BrailleImeForTalkBack;
import com.google.android.accessibility.braille.interfaces.ScreenReaderActionPerformer;
import com.google.android.accessibility.braille.interfaces.ScreenReaderActionPerformer.ScreenReaderAction;
import com.google.android.accessibility.braille.interfaces.TalkBackForBrailleIme;
import com.google.android.accessibility.talkback.Feedback;
import com.google.android.accessibility.talkback.Pipeline;
import com.google.android.accessibility.talkback.R;
import com.google.android.accessibility.talkback.TalkBackService;
import com.google.android.accessibility.talkback.actor.DimScreenActor;
import com.google.android.accessibility.talkback.applauncher.BrailleScreenInput;
import com.google.android.accessibility.talkback.compositor.GlobalVariables;
import com.google.android.accessibility.talkback.focusmanagement.record.FocusActionInfo;
import com.google.android.accessibility.talkback.keyboardecho.KeyboardEchoSettings;
import com.google.android.accessibility.talkback.monitor.ProximitySensorMonitor;
import com.google.android.accessibility.talkback.pause.PauseController;
import com.google.android.accessibility.talkback.report.ReportNotes;
import com.google.android.accessibility.talkback.selector.SelectorController;
import com.google.android.accessibility.talkback.selector.SelectorController.AnnounceType;
import com.google.android.accessibility.talkback.selector.SelectorController.Setting;
import com.google.android.accessibility.utils.ArrayUtils;
import com.google.android.accessibility.utils.FeatureSupport;
import com.google.android.accessibility.utils.FocusFinder;
import com.google.android.accessibility.utils.Performance;
import com.google.android.accessibility.utils.Role;
import com.google.android.accessibility.utils.SharedPreferencesUtils;
import com.google.android.accessibility.utils.input.TextEventFilter.TypingInput;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Implements TalkBack functionalities exposed to BrailleIme. */
public class TalkBackForBrailleImeImpl implements TalkBackForBrailleIme {
  private final Pipeline.FeedbackReturner feedbackReturner;
  private final TalkBackService service;
  private final DimScreenActor dimScreenController;
  private final ProximitySensorMonitor proximitySensorMonitor;
  private final TalkBackPrivateMethodProvider talkBackPrivateMethodProvider;
  private final ScreenReaderActionPerformer screenReaderActionPerformer;
  private final SelectorController selectorController;
  private final SharedPreferences prefs;

  /** A reference to the active Braille IME if any. */
  private @Nullable BrailleImeForTalkBack brailleImeForTalkBack;

  private static final int LARGER_THAN_ANY_SCREEN_PX = 1 << 16;

  private boolean overlayPassThroughLocked;
  private boolean touchGoesToOverlayKeyboard;

  private final FieldSuggestionWatcher fieldSuggestionWatcher =
      new FieldSuggestionWatcher(() -> brailleImeForTalkBack, this::findInputField);

  @VisibleForTesting
  static final Setting[] VALID_CURSOR_GRANULARITIES =
      new Setting[] {
        GRANULARITY_CHARACTERS, GRANULARITY_WORDS, GRANULARITY_LINES, GRANULARITY_PARAGRAPHS
      };

  @VisibleForTesting
  static final Setting[] VALID_NON_CURSOR_GRANULARITIES = new Setting[] {GRANULARITY_TYPO};

  /**
   * Braille keyboard settings that can be reading controls while the keyboard is open. Like typo
   * correction, they don't move the cursor: the keyboard's gestures for moving it change them.
   */
  @VisibleForTesting
  static final Setting[] VALID_KEYBOARD_SETTINGS = new Setting[] {TABLET_HELD_UP_FACES_AWAY};

  @VisibleForTesting
  static final Set<Setting> VALID_GRANULARITIES =
      Arrays.stream(
              ArrayUtils.concat(
                  ArrayUtils.concat(VALID_CURSOR_GRANULARITIES, VALID_NON_CURSOR_GRANULARITIES),
                  VALID_KEYBOARD_SETTINGS))
          .collect(toImmutableSet());

  /** Provides functionality of private methods. */
  public interface TalkBackPrivateMethodProvider {
    void requestTouchExploration(boolean enabled);

    GlobalVariables getGlobalVariables();
  }

  public TalkBackForBrailleImeImpl(
      TalkBackService service,
      Pipeline.FeedbackReturner feedbackReturner,
      DimScreenActor dimScreenController,
      ProximitySensorMonitor proximitySensorMonitor,
      TalkBackPrivateMethodProvider talkBackPrivateMethodProvider,
      ScreenReaderActionPerformer talkBackActionPerformer,
      SelectorController selectorController) {
    this.prefs = SharedPreferencesUtils.getSharedPreferences(service);
    this.feedbackReturner = feedbackReturner;
    this.service = service;
    this.dimScreenController = dimScreenController;
    this.proximitySensorMonitor = proximitySensorMonitor;
    this.talkBackPrivateMethodProvider = talkBackPrivateMethodProvider;
    this.screenReaderActionPerformer = talkBackActionPerformer;
    this.selectorController = selectorController;
  }

  @Override
  public boolean performAction(ScreenReaderAction action, Object... args) {
    switch (action) {
      case NEXT_READING_CONTROL -> {
        return switchGranularity(/* isNext */ true);
      }
      case PREVIOUS_READING_CONTROL -> {
        return switchGranularity(/* isNext */ false);
      }
      case NAVIGATE_BY_READING_GRANULARITY_OR_ADJUST_READING_CONTROL_BACKWARD -> {
        if (VALID_GRANULARITIES.contains(SelectorController.getCurrentSetting(service))) {
          return screenReaderActionPerformer.performAction(
              action, INPUT_MODE_BRAILLE_KEYBOARD, args);
        }
        return false;
      }
      case NAVIGATE_BY_READING_GRANULARITY_OR_ADJUST_READING_CONTROL_FORWARD -> {
        if (VALID_GRANULARITIES.contains(SelectorController.getCurrentSetting(service))) {
          return screenReaderActionPerformer.performAction(
              action, INPUT_MODE_BRAILLE_KEYBOARD, args);
        }
        return false;
      }
      default -> {
        return screenReaderActionPerformer.performAction(action, INPUT_MODE_BRAILLE_KEYBOARD, args);
      }
    }
  }

  @Override
  public void focusInputField() {
    FocusFinder focusFinder = createFocusFinder();
    AccessibilityNodeInfoCompat inputFocus = focusFinder.findFocusCompat(FOCUS_INPUT);
    if (inputFocus == null
        || !(inputFocus.isEditable() || Role.getRole(inputFocus) == Role.ROLE_EDIT_TEXT)
        || inputFocus.equals(focusFinder.findFocusCompat(FOCUS_ACCESSIBILITY))) {
      return;
    }
    // Text navigation and the available reading controls follow accessibility focus, which is on
    // another node if the user swiped away from the field or the app moved focus.
    feedbackReturner.returnFeedback(
        EVENT_ID_UNTRACKED,
        Feedback.focus(
            inputFocus,
            new FocusActionInfo.Builder()
                .setSourceAction(FocusActionInfo.FOCUS_SYNCHRONIZATION)
                .setInitialFocusType(FocusActionInfo.SYNCED_INPUT_FOCUS)
                .setForceMuteFeedback(true)
                .build()));
  }

  @Override
  public boolean clickSendButton(List<String> sendWords) {
    AccessibilityNodeInfoCompat inputFocus = createFocusFinder().findFocusCompat(FOCUS_INPUT);
    if (inputFocus == null) {
      ReportNotes.sendButton.add("No send button: no field has input focus");
      return false;
    }
    inputFocus.refresh();
    AccessibilityNodeInfoCompat sendButton = SendButtonFinder.find(inputFocus, sendWords);
    if (sendButton == null) {
      ReportNotes.sendButton.add(SendButtonFinder.describeMiss(inputFocus, sendWords));
      return false;
    }
    boolean clicked = sendButton.performAction(AccessibilityNodeInfoCompat.ACTION_CLICK);
    ReportNotes.sendButton.add(
        (clicked ? "Pressed the send button in " : "The send button took no click in ")
            + inputFocus.getPackageName()
            + ": class "
            + sendButton.getClassName()
            + ", view ID "
            + sendButton.getViewIdResourceName());
    return clicked;
  }

  @Override
  public void onBrailleImeActivated(
      boolean disableEbt, boolean usePassThrough, Region passThroughRegion) {
    if (usePassThrough) {
      feedbackReturner.returnFeedback(
          Performance.EVENT_ID_UNTRACKED,
          Feedback.passThroughMode(LOCK_PASS_THROUGH, passThroughRegion));
    } else {
      service.getInputModeTracker().setInputMode(INPUT_MODE_BRAILLE_KEYBOARD);
      if (disableEbt && FeatureSupport.supportPassthrough()) {
        passWholeScreenThroughKeepingExploreByTouchOn();
      } else {
        // A braille display connected while the on-screen keyboard was up replaces it with the
        // strip, which needs touch exploration.
        if (overlayPassThroughLocked) {
          releaseOverlayPassThrough();
        }
        talkBackPrivateMethodProvider.requestTouchExploration(!disableEbt);
      }
    }
    BrailleScreenInput input = service.getBrailleScreenInput();
    if (input != null) {
      input.onBrailleKeyboardShown();
    }
    fieldSuggestionWatcher.onKeyboardShown();
  }

  private void passWholeScreenThroughKeepingExploreByTouchOn() {
    overlayPassThroughLocked = true;
    feedbackReturner.returnFeedback(
        Performance.EVENT_ID_UNTRACKED,
        Feedback.passThroughMode(LOCK_PASS_THROUGH, regionOfEveryOrientationAndFold()));
    applyExploreByTouchPreference();
  }

  private void releaseOverlayPassThrough() {
    overlayPassThroughLocked = false;
    feedbackReturner.returnFeedback(
        Performance.EVENT_ID_UNTRACKED,
        Feedback.passThroughMode(LOCK_PASS_THROUGH, /* region= */ null));
  }

  private static Region regionOfEveryOrientationAndFold() {
    return new Region(0, 0, LARGER_THAN_ANY_SCREEN_PX, LARGER_THAN_ANY_SCREEN_PX);
  }

  private void applyExploreByTouchPreference() {
    boolean ebtEnabled =
        SharedPreferencesUtils.getBooleanPref(
            prefs,
            service.getResources(),
            R.string.pref_explore_by_touch_key,
            R.bool.pref_explore_by_touch_default);
    if (ebtEnabled) {
      talkBackPrivateMethodProvider.requestTouchExploration(true);
    }
  }

  /**
   * Whether the screen reader should ignore this touch interaction event because the touch goes to
   * the overlay braille keyboard, as it did when explore by touch was off for the keyboard.
   */
  public boolean isTouchOfOverlayKeyboard(AccessibilityEvent event) {
    switch (event.getEventType()) {
      case AccessibilityEvent.TYPE_TOUCH_INTERACTION_START -> {
        touchGoesToOverlayKeyboard = overlayPassThroughLocked;
        return touchGoesToOverlayKeyboard;
      }
      case AccessibilityEvent.TYPE_TOUCH_INTERACTION_END -> {
        boolean startWasIgnored = touchGoesToOverlayKeyboard;
        touchGoesToOverlayKeyboard = false;
        return startWasIgnored;
      }
      default -> {
        return false;
      }
    }
  }

  @Override
  public void onBrailleImeInactivated(boolean usePassThrough) {
    fieldSuggestionWatcher.onKeyboardHidden();
    if (overlayPassThroughLocked) {
      releaseOverlayPassThrough();
    }
    if (getServiceStatus() != ServiceStatus.ON) {
      return;
    }
    if (usePassThrough) {
      feedbackReturner.returnFeedback(
          Performance.EVENT_ID_UNTRACKED,
          Feedback.passThroughMode(LOCK_PASS_THROUGH, /* region= */ null));
    } else {
      applyExploreByTouchPreference();
    }
    BrailleScreenInput input = service.getBrailleScreenInput();
    if (input != null) {
      input.onBrailleKeyboardHidden();
    }
  }

  @Override
  public boolean setInputMethodEnabled() {
    if (TalkBackService.getInstance() != null) {
      return TalkBackForBrailleUtils.setBrailleKeyboardEnabled(service);
    }
    return false;
  }

  @Override
  public WindowManager getWindowManager() {
    return (WindowManager) service.getSystemService(Context.WINDOW_SERVICE);
  }

  @Override
  public ServiceStatus getServiceStatus() {
    if (!TalkBackService.isServiceActive()) {
      return ServiceStatus.OFF;
    }
    return PauseController.isPaused() ? ServiceStatus.SUSPEND : ServiceStatus.ON;
  }

  @Override
  public void interruptSpeak() {
    service.interruptAllFeedback(false);
  }

  @Override
  public void disableSilenceOnProximity() {
    proximitySensorMonitor.setSilenceOnProximity(false);
  }

  @Override
  public void restoreSilenceOnProximity() {
    proximitySensorMonitor.reloadSilenceOnProximity();
  }

  @Override
  public boolean isContextMenuExist() {
    return service.getMenuManager().isMenuExist();
  }

  @Override
  public boolean isUsageHintEnabled() {
    return SharedPreferencesUtils.getBooleanPref(
        prefs, service.getResources(), R.string.pref_a11y_hints_key, R.bool.pref_a11y_hints_default);
  }

  @Override
  public boolean isVibrationFeedbackEnabled() {
    return FeatureSupport.isVibratorSupported(service)
        && SharedPreferencesUtils.getBooleanPref(
            prefs,
            service.getResources(),
            R.string.pref_vibration_key,
            R.bool.pref_vibration_default);
  }

  @Override
  public boolean shouldEchoBrailleCharacters(boolean fromBrailleDisplay) {
    return KeyboardEchoSettings.echoesCharacters(
        KeyboardEchoSettings.read(
            prefs,
            service.getResources(),
            fromBrailleDisplay ? TypingInput.BRAILLE_DISPLAY : TypingInput.BRAILLE_KEYBOARD));
  }

  @Override
  public boolean shouldUseCharacterGranularity() {
    Setting granularity = SelectorController.getCurrentSetting(service);
    return granularity == GRANULARITY_CHARACTERS || !isSwitchGranularityValid();
  }

  @Override
  public boolean isCurrentGranularityTypoCorrection() {
    return SelectorController.getCurrentSetting(service) == GRANULARITY_TYPO
        && isSwitchGranularityValid();
  }

  @Override
  public boolean isHideScreenMode() {
    return dimScreenController.isDimmingEnabled();
  }

  @Override
  public BrailleImeForTalkBackProvider getBrailleImeForTalkBackProvider() {
    return () -> brailleImeForTalkBack;
  }

  @Override
  public void setBrailleImeForTalkBack(BrailleImeForTalkBack brailleImeForTalkBack) {
    this.brailleImeForTalkBack = brailleImeForTalkBack;
  }

  @Override
  public FocusFinder createFocusFinder() {
    return new FocusFinder(service);
  }

  @Override
  public boolean showBrailleCommands() {
    BrailleScreenInput input = service.getBrailleScreenInput();
    if (input == null) {
      return false;
    }
    input.showCommands();
    return input.isShowing();
  }

  @Override
  public void toggleDictation() {
    service.dictateFromBrailleKeyboard();
  }

  @Override
  public List<String> getFieldSuggestions() {
    AccessibilityNodeInfoCompat field = findInputField();
    FieldSuggestionFinder.Suggestions suggestions =
        field == null ? null : FieldSuggestionFinder.find(field);
    return suggestions == null ? List.of() : suggestions.getLabels();
  }

  @Override
  public boolean chooseFieldSuggestion(int index, String label) {
    AccessibilityNodeInfoCompat field = findInputField();
    FieldSuggestionFinder.Suggestions suggestions =
        field == null ? null : FieldSuggestionFinder.find(field);
    if (suggestions == null) {
      return false;
    }
    List<String> labels = suggestions.getLabels();
    int at =
        index >= 0 && index < labels.size() && labels.get(index).equals(label)
            ? index
            : labels.indexOf(label);
    return at >= 0 && FieldSuggestionFinder.click(suggestions.getItems().get(at));
  }

  /**
   * Looks for autocomplete suggestions after windows or the text change, while the braille keyboard
   * is shown.
   */
  public void onAccessibilityEvent(AccessibilityEvent event) {
    fieldSuggestionWatcher.onAccessibilityEvent(event);
  }

  private @Nullable AccessibilityNodeInfoCompat findInputField() {
    AccessibilityNodeInfoCompat field = createFocusFinder().findFocusCompat(FOCUS_INPUT);
    return field != null && (field.isEditable() || Role.getRole(field) == Role.ROLE_EDIT_TEXT)
        ? field
        : null;
  }

  @Override
  public void resetGranularity() {
    if (SelectorController.getCurrentSetting(service) == GRANULARITY_CHARACTERS) {
      return;
    }
    boolean unused = selectorController.selectSettingSilently(GRANULARITY_CHARACTERS);
  }

  private boolean switchGranularity(boolean isNext) {
    if (!isSwitchGranularityValid()) {
      return false;
    }
    return selectorController.selectPreviousOrNextSettingOf(
        EVENT_ID_UNTRACKED, AnnounceType.DESCRIPTION, isNext, VALID_GRANULARITIES);
  }

  private boolean isSwitchGranularityValid() {
    int validCursorGranularity = 0;
    int validNonCursorGranularity = 0;
    for (Setting setting : VALID_CURSOR_GRANULARITIES) {
      if (selectorController.isSettingAvailable(setting)) {
        validCursorGranularity++;
      }
    }
    for (Setting setting :
        ArrayUtils.concat(VALID_NON_CURSOR_GRANULARITIES, VALID_KEYBOARD_SETTINGS)) {
      if (selectorController.isSettingAvailable(setting)) {
        validNonCursorGranularity++;
      }
    }
    // At least 2 available granularities and at least one cursor granularity to prevent stuck in
    // some mode such as typo correction.
    return validCursorGranularity >= 1 && (validNonCursorGranularity + validCursorGranularity) >= 2;
  }
}
