package io.github.aaron_gh.sandfly.screenreader.braille;

import android.app.Activity;
import java.util.function.Consumer;
import java.util.ArrayList;
import io.github.aaron_gh.sandfly.screenreader.commands.CommandPicker;
import io.github.aaron_gh.sandfly.screenreader.commands.Commands;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import kotlin.Unit;
import static android.view.accessibility.AccessibilityNodeInfo.FOCUS_ACCESSIBILITY;
import static android.view.accessibility.AccessibilityNodeInfo.FOCUS_INPUT;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.PassThroughMode.Action.LOCK_PASS_THROUGH;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.GRANULARITY_CHARACTERS;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.GRANULARITY_LINES;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.GRANULARITY_PARAGRAPHS;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.GRANULARITY_TYPO;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.GRANULARITY_WORDS;
import static io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting.TABLET_HELD_UP_FACES_AWAY;
import static io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED;
import static io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker.INPUT_MODE_BRAILLE_KEYBOARD;
import static com.google.common.collect.ImmutableSet.toImmutableSet;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Region;
import android.text.TextUtils;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleImeForSandFly;
import io.github.aaron_gh.sandfly.braille.interfaces.ScreenReaderActionPerformer;
import io.github.aaron_gh.sandfly.braille.interfaces.ScreenReaderActionPerformer.ScreenReaderAction;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleIme;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.actor.DimScreenActor;
import io.github.aaron_gh.sandfly.screenreader.applauncher.BrailleScreenInput;
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo;
import io.github.aaron_gh.sandfly.screenreader.keyboard.BrailleWordSource;
import io.github.aaron_gh.sandfly.screenreader.keyboardecho.KeyboardEchoSettings;
import io.github.aaron_gh.sandfly.screenreader.monitor.ProximitySensorMonitor;
import io.github.aaron_gh.sandfly.screenreader.pause.PauseController;
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes;
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController;
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.AnnounceType;
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController.Setting;
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils;
import io.github.aaron_gh.sandfly.utils.ArrayUtils;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.FocusFinder;
import io.github.aaron_gh.sandfly.utils.Performance;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.input.TextEventFilter.TypingInput;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Implements TalkBack functionalities exposed to BrailleIme. */
public class SandFlyForBrailleImeImpl implements SandFlyForBrailleIme {
  private final Pipeline.FeedbackReturner feedbackReturner;
  private final SandFlyService service;
  private final DimScreenActor dimScreenController;
  private final ProximitySensorMonitor proximitySensorMonitor;
  private final SandFlyPrivateMethodProvider sandFlyPrivateMethodProvider;
  private final ScreenReaderActionPerformer screenReaderActionPerformer;
  private final SelectorController selectorController;
  private final SharedPreferences prefs;

  /** A reference to the active Braille IME if any. */
  private @Nullable BrailleImeForSandFly brailleImeForSandFly;

  private static final int LARGER_THAN_ANY_SCREEN_PX = 1 << 16;

  private boolean overlayPassThroughLocked;
  private boolean touchGoesToOverlayKeyboard;

  private final FieldSuggestionWatcher fieldSuggestionWatcher =
      new FieldSuggestionWatcher(() -> brailleImeForSandFly, this::findInputField);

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
  public interface SandFlyPrivateMethodProvider {
    void requestTouchExploration(boolean enabled);

    GlobalVariables getGlobalVariables();
  }

  public SandFlyForBrailleImeImpl(
      SandFlyService service,
      Pipeline.FeedbackReturner feedbackReturner,
      DimScreenActor dimScreenController,
      ProximitySensorMonitor proximitySensorMonitor,
      SandFlyPrivateMethodProvider sandFlyPrivateMethodProvider,
      ScreenReaderActionPerformer sandFlyActionPerformer,
      SelectorController selectorController) {
    this.prefs = SharedPreferencesUtils.getSharedPreferences(service);
    this.feedbackReturner = feedbackReturner;
    this.service = service;
    this.dimScreenController = dimScreenController;
    this.proximitySensorMonitor = proximitySensorMonitor;
    this.sandFlyPrivateMethodProvider = sandFlyPrivateMethodProvider;
    this.screenReaderActionPerformer = sandFlyActionPerformer;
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
  public boolean isActiveWindowOf(String packageName) {
    for (AccessibilityWindowInfo window : AccessibilityServiceCompatUtils.getWindows(service)) {
      if (!window.isActive()) {
        continue;
      }
      if (window.getType() != AccessibilityWindowInfo.TYPE_APPLICATION) {
        return false;
      }
      @Nullable AccessibilityNodeInfo root = window.getRoot();
      return root != null && TextUtils.equals(root.getPackageName(), packageName);
    }
    return false;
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
        sandFlyPrivateMethodProvider.requestTouchExploration(!disableEbt);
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
      sandFlyPrivateMethodProvider.requestTouchExploration(true);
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
    if (SandFlyService.getInstance() != null) {
      return SandFlyForBrailleUtils.setBrailleKeyboardEnabled(service);
    }
    return false;
  }

  @Override
  public WindowManager getWindowManager() {
    return (WindowManager) service.getSystemService(Context.WINDOW_SERVICE);
  }

  @Override
  public ServiceStatus getServiceStatus() {
    if (!SandFlyService.isServiceActive()) {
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
  public BrailleImeForSandFlyProvider getBrailleImeForSandFlyProvider() {
    return () -> brailleImeForSandFly;
  }

  @Override
  public void setBrailleImeForSandFly(BrailleImeForSandFly brailleImeForSandFly) {
    this.brailleImeForSandFly = brailleImeForSandFly;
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
  public boolean runCommand(String value) {
    return service.runBrailleCommand(value);
  }

  @Override
  public void chooseCommand(Activity activity, Consumer<String> then) {
    List<Commands.Category> categories = Commands.categories(activity);
    List<CharSequence> groups = new ArrayList<>();
    for (Commands.Category category : categories) {
      groups.add(activity.getString(category.getTitleRes()));
    }
    CommandPicker.Chooser chooser =
        (title, items, onChoose) ->
            new MaterialAlertDialogBuilder(activity)
                .setTitle(title)
                .setItems(
                    items.toArray(new CharSequence[0]), (dialog, which) -> onChoose.invoke(which))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    chooser.choose(
        activity.getString(R.string.app_gestures_choose_command),
        groups,
        index -> {
          Commands.Category category = categories.get(index);
          CommandPicker.INSTANCE.choose(
              category,
              groups.get(index),
              chooser,
              command -> {
                then.accept(command.getValue());
                return Unit.INSTANCE;
              });
          return Unit.INSTANCE;
        });
  }

  @Override
  public String commandLabel(String value) {
    String label = Commands.label(service, value);
    return label == null ? value : label;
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

  @Override
  public void prepareWordSuggestions(EditorInfo editorInfo, @Nullable Locale locale) {
    BrailleWordSource source = BrailleWordSource.getInstance();
    if (source != null) {
      source.prepare(service, editorInfo, locale);
    }
  }

  @Override
  public List<String> getWordSuggestions(
      InputConnection connection,
      String pendingText,
      EditorInfo editorInfo,
      @Nullable Locale locale,
      boolean nextWords) {
    BrailleWordSource source = BrailleWordSource.getInstance();
    return source == null
        ? List.of()
        : source.suggestions(service, connection, pendingText, editorInfo, locale, nextWords);
  }

  @Override
  public boolean typeWordSuggestion(InputConnection connection, String word) {
    BrailleWordSource source = BrailleWordSource.getInstance();
    return source != null && source.type(connection, word);
  }

  @Override
  public @Nullable String expandAbbreviation(
      InputConnection connection, EditorInfo editorInfo, char ending) {
    BrailleWordSource source = BrailleWordSource.getInstance();
    return source == null
        ? null
        : source.expandAbbreviation(service, connection, editorInfo, ending);
  }

  @Override
  public @Nullable String undoAbbreviationExpansion(InputConnection connection) {
    BrailleWordSource source = BrailleWordSource.getInstance();
    return source == null ? null : source.undoAbbreviationExpansion(service, connection);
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
    // One lookup of the available reading controls: each lookup reads the focused node.
    return isSwitchGranularityValid(selectorController.getFilteredSettings());
  }

  /** Whether the braille keyboard can switch granularity with {@code available} controls. */
  @VisibleForTesting
  static boolean isSwitchGranularityValid(List<Setting> available) {
    int validCursorGranularity = 0;
    int validNonCursorGranularity = 0;
    for (Setting setting : VALID_CURSOR_GRANULARITIES) {
      if (available.contains(setting)) {
        validCursorGranularity++;
      }
    }
    for (Setting setting :
        ArrayUtils.concat(VALID_NON_CURSOR_GRANULARITIES, VALID_KEYBOARD_SETTINGS)) {
      if (available.contains(setting)) {
        validNonCursorGranularity++;
      }
    }
    // At least 2 available granularities and at least one cursor granularity to prevent stuck in
    // some mode such as typo correction.
    return validCursorGranularity >= 1 && (validNonCursorGranularity + validCursorGranularity) >= 2;
  }
}
