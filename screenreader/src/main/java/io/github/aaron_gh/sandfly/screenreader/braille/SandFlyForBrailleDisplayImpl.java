package io.github.aaron_gh.sandfly.screenreader.braille;

import static io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker.INPUT_MODE_BRAILLE_DISPLAY;
import static io.github.aaron_gh.sandfly.utils.preference.BasePreferencesActivity.FRAGMENT_NAME;

import android.accessibilityservice.AccessibilityService;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityWindowInfo;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity;
import io.github.aaron_gh.sandfly.screenreader.preference.SettingsScreenLauncher;
import io.github.aaron_gh.sandfly.braille.interfaces.ScreenReaderActionPerformer;
import io.github.aaron_gh.sandfly.braille.interfaces.ScreenReaderActionPerformer.ScreenReaderAction;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleDisplay;
import io.github.aaron_gh.sandfly.screenreader.touchlock.TouchLock;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.labeling.LabelDialogManager;
import io.github.aaron_gh.sandfly.screenreader.labeling.SandFlyLabelManager;
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyKeyboardShortcutPreferenceFragment;
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.FocusFinder;
import io.github.aaron_gh.sandfly.utils.KeyboardUtils;
import io.github.aaron_gh.sandfly.utils.labeling.Label;
import io.github.aaron_gh.sandfly.utils.monitor.CollectionState;
import io.github.aaron_gh.sandfly.utils.output.SpeechControllerImpl;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.List;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Implements TalkBack functionalities exposed to BrailleDisplay. */
public class SandFlyForBrailleDisplayImpl implements SandFlyForBrailleDisplay {
  private SandFlyService service;
  private Pipeline.FeedbackReturner feedbackReturner;
  private SpeechControllerImpl speechController;
  private SandFlyLabelManager labelManager;
  private ScreenReaderActionPerformer screenReaderActionPerformer;

  public SandFlyForBrailleDisplayImpl(
      SandFlyService service,
      Pipeline.FeedbackReturner feedbackReturner,
      ScreenReaderActionPerformer sandFlyActionPerformer,
      SpeechControllerImpl speechController) {
    this.service = service;
    this.feedbackReturner = feedbackReturner;
    this.speechController = speechController;
    this.labelManager = service.getLabelManager();
    this.screenReaderActionPerformer = sandFlyActionPerformer;
  }

  @Override
  public AccessibilityService getAccessibilityService() {
    return service;
  }

  @Override
  public boolean performAction(ScreenReaderAction action, Object... args) {
    return screenReaderActionPerformer.performAction(action, INPUT_MODE_BRAILLE_DISPLAY, args);
  }

  @Override
  public boolean setVoiceFeedback(boolean enabled) {
    if (enabled == speechController.isMute()) {
      return performAction(ScreenReaderAction.TOGGLE_VOICE_FEEDBACK);
    }
    return false;
  }

  @Override
  public boolean getVoiceFeedbackEnabled() {
    return !speechController.isMute();
  }

  /** Whether speech was turned off because a braille display connected. */
  private boolean mutedForBrailleDisplay;

  @Override
  public void onBrailleDisplayActive(boolean active, boolean muteSpeech, boolean lockTouch) {
    boolean mute = active && muteSpeech;
    if (mute && !mutedForBrailleDisplay && !speechController.isMute()) {
      mutedForBrailleDisplay = performAction(ScreenReaderAction.TOGGLE_VOICE_FEEDBACK);
    } else if (!mute && mutedForBrailleDisplay) {
      // Speech that was turned on again meanwhile stays on.
      if (speechController.isMute()) {
        performAction(ScreenReaderAction.TOGGLE_VOICE_FEEDBACK);
      }
      mutedForBrailleDisplay = false;
    }
    TouchLock.setBrailleDisplayLock(active && lockTouch);
  }

  @Override
  public AccessibilityNodeInfoCompat getAccessibilityFocusNode(boolean fallbackOnRoot) {
    return FocusFinder.getAccessibilityFocusNode(SandFlyService.getInstance(), fallbackOnRoot);
  }

  @Override
  public FocusFinder createFocusFinder() {
    return new FocusFinder(SandFlyService.getInstance());
  }

  @Override
  public boolean showLabelDialog(CustomLabelAction action, AccessibilityNodeInfoCompat node) {
    if (action == CustomLabelAction.ADD_LABEL) {
      return LabelDialogManager.addLabel(
          SandFlyService.getInstance(),
          SandFlyLabelManager.labelResourceName(node),
          /* needToRestoreFocus= */ true,
          feedbackReturner);
    } else if (action == CustomLabelAction.EDIT_LABEL) {
      Label label = labelManager.getLabelForNode(node);
      return label != null
          && LabelDialogManager.editLabel(
              SandFlyService.getInstance(),
              label.getId(),
              /* needToRestoreFocus= */ true,
              feedbackReturner);
    }
    return false;
  }

  @Override
  public @Nullable String getCustomLabelText(AccessibilityNodeInfoCompat node) {
    Label label = labelManager.getLabelForNode(node);
    if (label != null) {
      return label.getText();
    }
    return null;
  }

  @Override
  public @Nullable String getReplacingLabelText(AccessibilityNodeInfoCompat node) {
    return SandFlyLabelManager.getReplacingLabel(node, labelManager);
  }

  @Override
  public boolean needsLabel(AccessibilityNodeInfoCompat node) {
    return labelManager.stateReader().needsLabel(node);
  }

  @Override
  public boolean supportsLabel(AccessibilityNodeInfoCompat node) {
    return labelManager.stateReader().supportsLabel(node);
  }

  @Override
  public boolean isOnscreenKeyboardActive() {
    return AccessibilityServiceCompatUtils.isInputWindowOnScreen(service);
  }

  @Override
  public boolean isBrowseMode() {
    return SandFlyService.getInstance().getKeyComboManager().isBrowseModeEnabled();
  }

  @Override
  public boolean isBrowseModeFlagEnabled() {
    return FeatureFlagReader.enableBrowseMode(SandFlyService.getInstance());
  }

  @Override
  public void launchSandFlyKeyboardSettings() {
    Intent intent = new Intent(service, SandFlyPreferencesActivity.class);
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    intent.putExtra(FRAGMENT_NAME, SandFlyKeyboardShortcutPreferenceFragment.class.getName());
    SettingsScreenLauncher.start(service, intent);
  }

  @Override
  public boolean isTableNavigationEnabled() {
    return FeatureFlagReader.enableRowAndColumnOneGranularity(service)
        && SandFlyService.getInstance()
            .getActorState()
            .getDirectionNavigation()
            .hasNavigableTableContent();
  }

  @Override
  public CharSequence getOnScreenKeyboardName() {
    AccessibilityWindowInfo window =
        AccessibilityServiceCompatUtils.getOnscreenInputWindowInfo(service);
    return window == null ? "" : window.getTitle();
  }

  @CanIgnoreReturnValue
  @Override
  public boolean switchInputMethodToBrailleKeyboard() {
    if (FeatureSupport.supportSwitchToInputMethod()) {
      String id = SandFlyForBrailleUtils.enabledBrailleKeyboardId(service);
      return !TextUtils.isEmpty(id) && service.getSoftKeyboardController().switchToInputMethod(id);
    }
    return false;
  }

  @Override
  public boolean switchToNextInputMethod() {
    if (FeatureSupport.supportSwitchToInputMethod()) {
      String current = KeyboardUtils.getCurrentInputMethod(service);
      String nextKeyboard = getNextKeyboard(current);
      if (!TextUtils.isEmpty(nextKeyboard) && !TextUtils.equals(current, nextKeyboard)) {
        return service.getSoftKeyboardController().switchToInputMethod(nextKeyboard);
      }
    }
    return false;
  }

  @Override
  public CollectionState getCollectionState() {
    return service.getCollectionState();
  }

  @VisibleForTesting
  String getNextKeyboard(String current) {
    String nextKeyboard = null;
    boolean next = false;
    InputMethodManager inputMethodManager =
        (InputMethodManager) service.getSystemService(Context.INPUT_METHOD_SERVICE);
    List<InputMethodInfo> list = inputMethodManager.getEnabledInputMethodList();
    for (InputMethodInfo inputMethodInfo : list) {
      if (next) {
        return inputMethodInfo.getId();
      } else if (inputMethodInfo
          .getPackageName()
          .equals(ComponentName.unflattenFromString(current).getPackageName())) {
        next = true;
      }
    }
    if (next && TextUtils.isEmpty(nextKeyboard)) {
      // First element is the next keyboard.
      return list.get(0).getId();
    }
    return nextKeyboard;
  }

  @Override
  public boolean performCommand(String value) {
    return service.performCommand(value);
  }
}
