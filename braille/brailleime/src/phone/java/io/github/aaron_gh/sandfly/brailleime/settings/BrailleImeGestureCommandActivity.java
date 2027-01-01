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

package io.github.aaron_gh.sandfly.brailleime.settings;

import static io.github.aaron_gh.sandfly.braille.common.BrailleImeAction.HIDE_KEYBOARD;
import static io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences.BRAILLE_SHARED_PREFS_FILENAME;
import static io.github.aaron_gh.sandfly.brailleime.BrailleImeGestureAction.getActionWithSameRoot;
import static io.github.aaron_gh.sandfly.brailleime.SupportedCommand.Category.TEXT_SELECTION_AND_EDITING;
import static io.github.aaron_gh.sandfly.brailleime.SupportedCommand.SubCategory.LINE;
import static io.github.aaron_gh.sandfly.brailleime.Utils.collapseNotificationPanel;
import static io.github.aaron_gh.sandfly.brailleime.Utils.highlightSandFlySettings;
import static io.github.aaron_gh.sandfly.brailleime.settings.BrailleImeGestureActivity.CATEGORY;
import static com.google.common.collect.ImmutableList.toImmutableList;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.util.Pair;
import android.view.ContextThemeWrapper;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import io.github.aaron_gh.sandfly.braille.common.BrailleCommonSandFlySpeaker;
import io.github.aaron_gh.sandfly.braille.common.BrailleImeAction;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleIme;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleIme.ServiceStatus;
import io.github.aaron_gh.sandfly.brailleime.BrailleImeGestureAction;
import io.github.aaron_gh.sandfly.brailleime.BrailleImeGestureController;
import io.github.aaron_gh.sandfly.brailleime.BrailleImeLog;
import io.github.aaron_gh.sandfly.brailleime.BrailleImeVibrator;
import io.github.aaron_gh.sandfly.brailleime.CustomGestureView;
import io.github.aaron_gh.sandfly.brailleime.CustomGestureView.CustomGestureCallback;
import io.github.aaron_gh.sandfly.brailleime.FeatureFlagReader;
import io.github.aaron_gh.sandfly.brailleime.R;
import io.github.aaron_gh.sandfly.brailleime.SupportedCommand;
import io.github.aaron_gh.sandfly.brailleime.SupportedCommand.Category;
import io.github.aaron_gh.sandfly.brailleime.SupportedCommand.SubCategory;
import io.github.aaron_gh.sandfly.brailleime.Utils;
import io.github.aaron_gh.sandfly.brailleime.dialog.ChangeGestureDialog;
import io.github.aaron_gh.sandfly.brailleime.dialog.CustomGestureDialog;
import io.github.aaron_gh.sandfly.brailleime.dialog.CustomGestureSandFlyOffDialog;
import io.github.aaron_gh.sandfly.brailleime.dialog.CustomGestureTooFewTouchPointsDialog;
import io.github.aaron_gh.sandfly.brailleime.dialog.MirroredGestureDialog;
import io.github.aaron_gh.sandfly.brailleime.dialog.MirroredGestureDialog.ButtonClickListener;
import io.github.aaron_gh.sandfly.brailleime.dialog.ResetToDefaultDialog;
import io.github.aaron_gh.sandfly.brailleime.input.DotHoldSwipe;
import io.github.aaron_gh.sandfly.brailleime.input.DotStartSwipe;
import io.github.aaron_gh.sandfly.brailleime.input.Gesture;
import io.github.aaron_gh.sandfly.brailleime.input.Swipe;
import io.github.aaron_gh.sandfly.brailleime.input.UnassignedGesture;
import io.github.aaron_gh.sandfly.brailleime.keyboardview.AccessibilityOverlayKeyboardView;
import io.github.aaron_gh.sandfly.brailleime.keyboardview.KeyboardView;
import io.github.aaron_gh.sandfly.brailleime.keyboardview.KeyboardView.KeyboardViewCallback;
import io.github.aaron_gh.sandfly.utils.PreferenceSettingsUtils;
import io.github.aaron_gh.sandfly.utils.preference.PreferencesActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.Optional;

/** An activity for showing BrailleIme gesture commands. */
public class BrailleImeGestureCommandActivity extends PreferencesActivity {
  private static SandFlyForBrailleIme sandFlyForBrailleIme;

  /** TalkBack invokes this to provide us with the SandFlyForBrailleIme instance. */
  public static void initialize(SandFlyForBrailleIme sandFlyForBrailleIme) {
    BrailleImeGestureCommandActivity.sandFlyForBrailleIme = sandFlyForBrailleIme;
  }

  @Override
  protected PreferenceFragmentCompat createPreferenceFragment() {
    return new BrailleImeGestureCommandFragment();
  }

  /** Fragment that holds the braille keyboard gesture command preference. */
    public static class BrailleImeGestureCommandFragment extends PreferenceFragmentCompat {
    private static final String TAG = "BrailleImeGestureCommandFragment";
    private static final Duration CUSTOM_GESTURE_TIMEOUT = Duration.ofSeconds(30);
    private static final UnassignedGesture UNASSIGNED_GESTURE = new UnassignedGesture();
    private static final Duration PERFORM_GESTURE_REPLAY_INTERVAL = Duration.ofSeconds(15);
    private static final int MSG_GESTURE_TIMEOUT = 1;
    private static final int MSG_PERFORM_GESTURE_REPLAY = 2;
    private static final String ADD_COMMAND_KEY = "add_command";
    private static final String COMMAND_ROW_KEY_PREFIX = "command_";
    private KeyboardView keyboardView;
    private CustomGestureDialog customGesturedialog;
    private ChangeGestureDialog changeGestureDialog;
    private CustomGestureSandFlyOffDialog customGestureSandFlyOffDialog;
    private CustomGestureTooFewTouchPointsDialog customGestureTooFewTouchPointsDialog;
    private ResetToDefaultDialog resetToDefaultDialog;
    private MirroredGestureDialog mirroredGestureDialog;
    /** The last dialog of Swipe from a dot. */
    @Nullable private AlertDialog choiceDialog;
    private BrailleImeAction brailleImeAction;
    /** The SandFly command whose gesture is recorded, on the SandFly commands screen. */
    @Nullable private String commandValue;
    /** The gesture of {@link #commandValue} that the recorded gesture replaces, or null. */
    @Nullable private String replacedGestureId;
    /** Whether this is the screen of SandFly commands given to gestures. */
    private boolean commandsScreen;
    private Gesture assignedGesture;
    private Handler handler;
    private int orientation;

    /** Whether this is the list of one-handed gestures. */
    private boolean oneHanded;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
      getPreferenceManager().setSharedPreferencesName(BRAILLE_SHARED_PREFS_FILENAME);
      oneHanded =
          getActivity().getIntent().getBooleanExtra(BrailleImeGestureActivity.ONE_HANDED, false);
      commandsScreen =
          getActivity().getIntent().getBooleanExtra(BrailleImeGestureActivity.COMMANDS, false);
      PreferenceSettingsUtils.addPreferencesFromResource(this, R.xml.brailleime_gesture_commands);
      setUpGestureRecording();
      if (commandsScreen) {
        getActivity().setTitle(R.string.braille_keyboard_sandfly_commands);
        getPreferenceScreen()
            .removePreference(
                findPreference(getString(R.string.pref_key_brailleime_action_category_description)));
        addCommandRows();
        return;
      }
      Category category = (Category) getActivity().getIntent().getSerializableExtra(CATEGORY);
      getActivity().setTitle(category.getTitle(getResources()));

      String description = category.getDescription(getResources());
      Preference descriptionPreference =
          findPreference(getString(R.string.pref_key_brailleime_action_category_description));
      if (TextUtils.isEmpty(description)) {
        getPreferenceScreen().removePreference(descriptionPreference);
      } else {
        descriptionPreference.setSummary(description);
      }

      for (SubCategory subCategory : category.getSubCategories()) {
        if (category == TEXT_SELECTION_AND_EDITING && subCategory == LINE) {
          // TODO: As the text selection for line granularity movement does not work,
          // we mask off the preference of selecting text by line.
          continue;
        }
        String subCategoryTitle = subCategory.getName(getResources());
        PreferenceCategory preferenceCategory = null;
        if (!TextUtils.isEmpty(subCategoryTitle)) {
          preferenceCategory = new PreferenceCategory(getContext());
          preferenceCategory.setTitle(subCategory.getName(getResources()));
          getPreferenceScreen().addPreference(preferenceCategory);
        }
        ImmutableList<SupportedCommand> filteredCommands =
            SupportedCommand.getSupportedCommands(getContext()).stream()
                .filter(
                    (SupportedCommand supportedCommand) ->
                        supportedCommand.getCategory() == category
                            && supportedCommand.getSubCategory() == subCategory)
                .collect(toImmutableList());
        for (SupportedCommand command : filteredCommands) {
          Preference preference = new Preference(getContext());
          preference.setTitle(command.getActionDescription(getContext()));
          preference.setSummary(command.getGestureDescription(getContext(), oneHanded));
          // setEnabled is to gray out preference. In older design, it's not gray out.
          preference.setEnabled(
              !FeatureFlagReader.useGestureCustomization(getContext()) || command.isEditable());
          BrailleImeAction action = command.getBrailleImeAction();
          preference.setKey(action.name());
          preference.setOnPreferenceClickListener(
              clickedPreference -> {
                brailleImeAction = action;
                commandValue = null;
                customGesturedialog.setAction(action);
                customGesturedialog.show();
                return true;
              });
          if (preferenceCategory != null) {
            preferenceCategory.addPreference(preference);
          } else {
            getPreferenceScreen().addPreference(preference);
          }
        }
      }
    }

    /** Makes the views and dialogs that record a gesture. */
    private void setUpGestureRecording() {
      handler =
          new Handler(
              msg -> {
                return switch (msg.what) {
                  case MSG_GESTURE_TIMEOUT -> {
                    showNoGesturePerformedHint();
                    yield true;
                  }
                  case MSG_PERFORM_GESTURE_REPLAY -> {
                    BrailleCommonSandFlySpeaker.getInstance().speak(getPerformGestureHint());
                    yield true;
                  }
                  default -> false;
                };
              });
      orientation = getResources().getConfiguration().orientation;
      keyboardView = new AccessibilityOverlayKeyboardView(getContext(), keyboardViewCallback);
      customGesturedialog = new CustomGestureDialog(getContext(), customGestureDialogCallback);
      customGesturedialog.setOneHanded(oneHanded);
      changeGestureDialog = new ChangeGestureDialog(getContext(), changeGestureDialogCallback);
      customGestureSandFlyOffDialog =
          new CustomGestureSandFlyOffDialog(getContext(), sandflyOffDialogCallback);
      customGestureTooFewTouchPointsDialog = new CustomGestureTooFewTouchPointsDialog(getContext());
      resetToDefaultDialog = new ResetToDefaultDialog(getContext(), resetToDefaultDialogCallback);
      resetToDefaultDialog.setOneHanded(oneHanded);
      mirroredGestureDialog =
          new MirroredGestureDialog(getContext(), mirroredGestureDialogCallback);
      mirroredGestureDialog.setOneHanded(oneHanded);
    }

    /**
     * Adds Add command and a row for each gesture given a SandFly command, which changes its
     * gesture or command, or removes it.
     */
    private void addCommandRows() {
      Preference add = new Preference(getContext());
      add.setKey(ADD_COMMAND_KEY);
      add.setTitle(R.string.braille_gesture_add_command);
      add.setOnPreferenceClickListener(
          clicked -> {
            chooseCommand(
                value -> {
                  commandValue = value;
                  replacedGestureId = null;
                  startRecording();
                });
            return true;
          });
      getPreferenceScreen().addPreference(add);
      Map<String, String> commands =
          BrailleUserPreferences.readGestureCommandMap(getContext(), oneHanded);
      for (Map.Entry<String, String> entry : commands.entrySet()) {
        String gestureId = entry.getKey();
        String value = entry.getValue();
        Gesture gesture = gestureOf(gestureId);
        if (gesture == null) {
          continue;
        }
        Preference row = new Preference(getContext());
        row.setKey(COMMAND_ROW_KEY_PREFIX + gestureId);
        String label = commandLabel(value);
        row.setTitle(label);
        row.setSummary(gesture.getDescription(getResources()));
        row.setOnPreferenceClickListener(
            clicked -> {
              CharSequence[] choices = {
                getString(R.string.custom_gestures_dialog_change_gesture_button),
                getString(R.string.custom_gestures_dialog_dot_start_swipe_button),
                getString(R.string.braille_gesture_change_command),
                getString(R.string.custom_gestures_dialog_remove_button),
              };
              new MaterialAlertDialogBuilder(getContext())
                  .setTitle(label)
                  .setItems(
                      choices,
                      (dialog, which) -> {
                        switch (which) {
                          case 0 -> {
                            commandValue = value;
                            replacedGestureId = gestureId;
                            startRecording();
                          }
                          case 1 -> {
                            commandValue = value;
                            replacedGestureId = gestureId;
                            chooseSwipeFromDot();
                          }
                          case 2 ->
                              chooseCommand(
                                  newValue -> {
                                    BrailleUserPreferences.writeGestureCommand(
                                        getContext(), gestureId, newValue, oneHanded);
                                    rebuildCommandRows();
                                    showSnackBar(
                                        R.string.braille_keyboard_snackbar_change,
                                        Snackbar.LENGTH_LONG);
                                  });
                          default -> {
                            BrailleUserPreferences.writeGestureCommand(
                                getContext(), gestureId, null, oneHanded);
                            rebuildCommandRows();
                            showSnackBar(
                                R.string.braille_keyboard_snackbar_remove, Snackbar.LENGTH_LONG);
                          }
                        }
                      })
                  .setNegativeButton(android.R.string.cancel, null)
                  .show();
              return true;
            });
        getPreferenceScreen().addPreference(row);
      }
    }

    private void rebuildCommandRows() {
      for (int i = getPreferenceScreen().getPreferenceCount() - 1; i >= 0; i--) {
        Preference preference = getPreferenceScreen().getPreference(i);
        String key = preference.getKey();
        if (key != null && (key.equals(ADD_COMMAND_KEY) || key.startsWith(COMMAND_ROW_KEY_PREFIX))) {
          getPreferenceScreen().removePreference(preference);
        }
      }
      addCommandRows();
    }

    private void chooseCommand(Consumer<String> then) {
      if (sandFlyForBrailleIme == null
          || sandFlyForBrailleIme.getServiceStatus() == ServiceStatus.OFF) {
        customGestureSandFlyOffDialog.show();
        return;
      }
      sandFlyForBrailleIme.chooseCommand(getActivity(), then);
    }

    private String commandLabel(String value) {
      return sandFlyForBrailleIme == null ? value : sandFlyForBrailleIme.commandLabel(value);
    }

    @Nullable
    private static Gesture gestureOf(String id) {
      return BrailleImeGestureAction.gestureFromId(id);
    }

    /** Records a gesture for the action or command chosen, after the checks Change gesture makes. */
    private void startRecording() {
      if (sandFlyForBrailleIme == null
          || sandFlyForBrailleIme.getServiceStatus() == ServiceStatus.OFF) {
        customGestureSandFlyOffDialog.show();
      } else if (!BrailleUserPreferences.readChangeGestureIntroNeverShow(getContext())) {
        changeGestureDialog.show();
      } else if (!Utils.isMultiTouchSupported(getContext())) {
        customGestureTooFewTouchPointsDialog.show();
      } else {
        addInputView();
      }
    }

    /** What the gesture being recorded is for: the action or command, as it is named. */
    private String targetDescription() {
      return commandValue != null
          ? commandLabel(commandValue)
          : brailleImeAction.getDescriptionRes(getResources());
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
      super.onConfigurationChanged(newConfig);
      if (orientation != newConfig.orientation) {
        orientation = newConfig.orientation;
        keyboardView.onOrientationChanged(newConfig.orientation);
      }
    }

    @Override
    public void onStop() {
      super.onStop();
      BrailleImeLog.d(TAG, "onStop");
      changeGestureDialog.dismiss();
      customGesturedialog.dismiss();
      customGestureSandFlyOffDialog.dismiss();
      customGestureTooFewTouchPointsDialog.dismiss();
      resetToDefaultDialog.dismiss();
      if (choiceDialog != null) {
        choiceDialog.dismiss();
        choiceDialog = null;
      }
      assignedGesture = null;
      keyboardView.tearDown();
      handler.removeCallbacksAndMessages(null);
    }

    private void addInputView() {
      if (keyboardView.isViewContainerCreated()) {
        return;
      }
      keyboardView.setWindowManager(sandFlyForBrailleIme.getWindowManager());
      keyboardView.createViewContainer();
      keyboardView.createAndAddCustomGestureView(customGestureCallback);
      keyboardView.getCustomGestureView().setOneHanded(oneHanded);
      showPerformGestureHint();
      handler.sendEmptyMessageDelayed(MSG_GESTURE_TIMEOUT, CUSTOM_GESTURE_TIMEOUT.toMillis());
      handler.sendEmptyMessageDelayed(
          MSG_PERFORM_GESTURE_REPLAY, PERFORM_GESTURE_REPLAY_INTERVAL.toMillis());
    }

    private void setUpGesture(Gesture gesture) {
      if (assignedGesture == null) {
        if (isEditable(gesture)) {
          assignedGesture = gesture;
        }
        showGestureResultHint(gesture);
      } else if (assignedGesture.equals(gesture)) {
        assignedGesture = null;
        keyboardView.tearDown();
        assignGesture(gesture);
      } else {
        assignedGesture = null;
        showGestureNotMatchHint();
      }
    }

    /**
     * Gives the action or command a one-finger swipe from a dot, chosen from lists of the
     * directions and of the dots, in place of recording a gesture. A gesture that has another action
     * or command is replaced after a confirmation, as Change gesture replaces it when it is
     * performed again.
     */
    private void chooseSwipeFromDot() {
      Swipe.Direction[] directions = {
        Swipe.Direction.RIGHT, Swipe.Direction.LEFT, Swipe.Direction.UP, Swipe.Direction.DOWN
      };
      CharSequence[] directionChoices = new CharSequence[directions.length];
      for (int i = 0; i < directions.length; i++) {
        directionChoices[i] =
            new Swipe(directions[i], /* touchCount= */ 1).getDescription(getResources());
      }
      showChoiceDialog(
          new MaterialAlertDialogBuilder(getContext())
              .setTitle(R.string.custom_gestures_dialog_dot_start_swipe_button)
              .setItems(directionChoices, (dialog, which) -> chooseDot(directions[which]))
              .setNegativeButton(android.R.string.cancel, null));
    }

    private void chooseDot(Swipe.Direction direction) {
      int dotCount =
          Math.min(
              DotStartSwipe.MAX_DOT,
              BrailleUserPreferences.getCurrentTypingLanguageType(getContext()).getDotCount());
      DotStartSwipe[] gestures = new DotStartSwipe[dotCount];
      CharSequence[] choices = new CharSequence[dotCount];
      for (int dot = 1; dot <= dotCount; dot++) {
        gestures[dot - 1] = new DotStartSwipe(direction, dot);
        choices[dot - 1] = gestures[dot - 1].getDescription(getResources());
      }
      showChoiceDialog(
          new MaterialAlertDialogBuilder(getContext())
              .setTitle(new Swipe(direction, /* touchCount= */ 1).getDescription(getResources()))
              .setItems(choices, (dialog, which) -> confirmSwipeFromDot(gestures[which]))
              .setNegativeButton(android.R.string.cancel, null));
    }

    /** Assigns {@code gesture}, after asking to replace the action or command it has, if any. */
    private void confirmSwipeFromDot(Gesture gesture) {
      String other = null;
      String otherCommand = BrailleImeGestureAction.getCommand(getContext(), gesture, oneHanded);
      ImmutableList<BrailleImeAction> otherAction = getOtherAction(gesture);
      if (otherCommand != null && !otherCommand.equals(commandValue)) {
        other = commandLabel(otherCommand);
      } else if (!otherAction.isEmpty()) {
        other = otherAction.get(0).getDescriptionRes(getResources());
      }
      if (other == null) {
        assignGesture(gesture);
        return;
      }
      showChoiceDialog(
          new MaterialAlertDialogBuilder(getContext())
              .setTitle(gesture.getDescription(getResources()))
              .setMessage(getString(R.string.custom_gesture_conflict_replace, other))
              .setPositiveButton(android.R.string.ok, (dialog, which) -> assignGesture(gesture))
              .setNegativeButton(android.R.string.cancel, null));
    }

    /** Shows the next dialog of Swipe from a dot, in place of the one before. */
    private void showChoiceDialog(MaterialAlertDialogBuilder builder) {
      choiceDialog = builder.show();
    }

    /** Gives {@code gesture}, performed twice or chosen, to the action or command being changed. */
    private void assignGesture(Gesture gesture) {
      removeGestureAndUpdatePreferenceSummary(gesture);
      if (commandValue != null) {
        if (replacedGestureId != null && !replacedGestureId.equals(gesture.getId())) {
          BrailleUserPreferences.writeGestureCommand(
              getContext(), replacedGestureId, null, oneHanded);
        }
        BrailleUserPreferences.writeGestureCommand(
            getContext(), gesture.getId(), commandValue, oneHanded);
        commandValue = null;
        replacedGestureId = null;
        rebuildCommandRows();
        showSnackBar(R.string.braille_keyboard_snackbar_change, Snackbar.LENGTH_LONG);
        return;
      }
      // The gesture no longer runs the SandFly command it may have had.
      BrailleUserPreferences.writeGestureCommand(getContext(), gesture.getId(), null, oneHanded);
      writeGestureAction(brailleImeAction, ImmutableList.of(gesture.getId()));
      updatePreferenceSummary(brailleImeAction);
      updateMirroredGesture(gesture);
    }

    private void writeGestureAction(BrailleImeAction action, List<String> gestures) {
      BrailleUserPreferences.writeGestureAction(
          getContext(), new Pair<>(action, gestures), oneHanded);
      List<BrailleImeAction> sameActions = getActionWithSameRoot(action);
      for (BrailleImeAction sameAction : sameActions) {
        BrailleUserPreferences.writeGestureAction(
            getContext(), new Pair<>(sameAction, gestures), oneHanded);
      }
    }

    private void resetGestureAction(BrailleImeAction action) {
      BrailleUserPreferences.resetGestureAction(getContext(), action, oneHanded);
      List<BrailleImeAction> sameActions = getActionWithSameRoot(action);
      for (BrailleImeAction sameAction : sameActions) {
        BrailleUserPreferences.resetGestureAction(getContext(), sameAction, oneHanded);
      }
    }

    private void removeGestureAndUpdatePreferenceSummary(Gesture gesture) {
      ImmutableList<BrailleImeAction> otherActions = getOtherAction(gesture);
      if (otherActions.isEmpty()) {
        return;
      }
      for (BrailleImeAction oldAction : otherActions) {
        List<Gesture> gestures = BrailleImeGestureAction.getGesture(getContext(), oldAction, oneHanded);
        gestures.remove(gesture);
        writeGestureAction(
            oldAction,
            gestures.isEmpty()
                ? ImmutableList.of(UNASSIGNED_GESTURE.getId())
                : gestures.stream().map(Gesture::getId).collect(toImmutableList()));
        updatePreferenceSummary(oldAction);
      }
    }

    private void showGestureInvalidHint() {
      String title = getString(R.string.custom_gesture_cannot_used);
      String hint =
          getString(R.string.custom_gesture_try_another, getString(R.string.custom_gesture_cancel));
      SpannableStringBuilder hintText =
          new SpannableStringBuilder().append(title).append("\n\n").append(hint);
      keyboardView.getCustomGestureView().showHint(hintText, title, hint, /* warning= */ true);
      BrailleCommonSandFlySpeaker.getInstance().speak(hintText);
    }

    private void showPerformGestureHint() {
      String title =
          getString(
              R.string.custom_gesture_perform,
              getString(R.string.custom_gesture_action, targetDescription()));
      String hint = getString(R.string.custom_gesture_cancel);
      SpannableStringBuilder hintText =
          new SpannableStringBuilder().append(title).append("\n\n").append(hint);
      keyboardView.getCustomGestureView().showHint(hintText, title, hint, /* warning= */ false);
      BrailleCommonSandFlySpeaker.getInstance()
          .speak(
              getString(
                  R.string.custom_gesture_hint_announcement,
                  getLayoutMode(),
                  getPerformGestureHint()));
    }

    private void showNoGesturePerformedHint() {
      String title = getString(R.string.custom_gesture_no_gesture);
      String hint =
          getString(R.string.custom_gesture_try_another, getString(R.string.custom_gesture_cancel));
      SpannableStringBuilder hintText =
          new SpannableStringBuilder().append(title).append("\n\n").append(hint);
      keyboardView.getCustomGestureView().showHint(hintText, title, hint, /* warning= */ true);
      BrailleCommonSandFlySpeaker.getInstance().speak(hintText);
    }

    private void showGestureNotMatchHint() {
      String title = getString(R.string.custom_gesture_no_match);
      String hint =
          getString(
              R.string.custom_gesture_perform_again, getString(R.string.custom_gesture_cancel));
      SpannableStringBuilder hintText =
          new SpannableStringBuilder().append(title).append("\n\n").append(hint);
      keyboardView.getCustomGestureView().showHint(hintText, title, hint, /* warning= */ true);
      BrailleCommonSandFlySpeaker.getInstance().speak(hintText);
    }

    private void showGestureResultHint(Gesture gesture) {
      String title = gesture.getDescription(getResources());
      String hint = getString(R.string.custom_gesture_confirm);
      ImmutableList<BrailleImeAction> otherAction = getOtherAction(gesture);
      String otherCommand =
          BrailleImeGestureAction.getCommand(getContext(), gesture, oneHanded);
      if (otherCommand != null && !otherCommand.equals(commandValue)) {
        hint =
            getString(
                R.string.custom_gesture_conflict,
                commandLabel(otherCommand),
                getString(R.string.custom_gesture_cancel));
      } else if (!otherAction.isEmpty()) {
        hint =
            getString(
                isEditable(gesture)
                    ? R.string.custom_gesture_conflict
                    : R.string.custom_gesture_conflict_try_another,
                otherAction.get(0).getDescriptionRes(getResources()),
                getString(R.string.custom_gesture_cancel));
      }
      SpannableStringBuilder hintText =
          new SpannableStringBuilder().append(title).append("\n\n").append(hint);
      keyboardView.getCustomGestureView().showHint(hintText, title, hint, /* warning= */ false);
      BrailleCommonSandFlySpeaker.getInstance().speak(hintText);
    }

    private String getPerformGestureHint() {
      String performHint = getString(R.string.custom_gesture_perform, targetDescription());
      String cancelHint = getString(R.string.custom_gesture_cancel);
      return getString(R.string.custom_gesture_hint_announcement_repeat, performHint, cancelHint);
    }

    private void updateMirroredGesture(Gesture gesture) {
      if (gesture.equals(gesture.mirrorDots())) {
        showSnackBar(R.string.braille_keyboard_snackbar_change, Snackbar.LENGTH_LONG);
      } else {
        mirroredGestureDialog.setGestureAction(brailleImeAction, gesture);
        mirroredGestureDialog.show();
      }
    }

    private ImmutableList<BrailleImeAction> getOtherAction(Gesture gesture) {
      List<BrailleImeAction> brailleImeActionList =
          BrailleImeGestureAction.getAction(getContext(), gesture, oneHanded);
      return brailleImeActionList.stream()
          .filter(action -> commandValue != null || !action.equals(brailleImeAction))
          .collect(toImmutableList());
    }

    private boolean closeKeyboard(Swipe swipe) {
      if (!BrailleImeGestureAction.getGesture(getContext(), HIDE_KEYBOARD, oneHanded).contains(swipe)) {
        return false;
      }
      keyboardView.tearDown();
      handler.removeCallbacksAndMessages(null);
      showSnackBar(R.string.braille_keyboard_snackbar_cancel, Snackbar.LENGTH_SHORT);
      if (commandValue == null) {
        customGesturedialog.show();
      }
      commandValue = null;
      return true;
    }

    private void updatePreferenceSummary(BrailleImeAction action) {
      Optional<SupportedCommand> supportedCommand =
          SupportedCommand.getSupportedCommands(getContext()).stream()
              .filter(command -> command.getBrailleImeAction().equals(action))
              .findAny();
      supportedCommand.ifPresent(
          command -> {
            Preference preference = findPreference(action.name());
            if (preference != null) {
              preference.setSummary(command.getGestureDescription(getContext(), oneHanded));
            }
          });
    }

    private boolean isEditable(Gesture gesture) {
      // Gestures might not be listed in supported commands, so those not in uneditable are
      // editable.
      return SupportedCommand.getSupportedCommands(getContext()).stream()
          .noneMatch(
              command ->
                  !command.isEditable()
                      && command.getBrailleImeGesture(getContext(), oneHanded).contains(gesture));
    }

    private String getLayoutMode() {
      CustomGestureView view = keyboardView.getCustomGestureView();
      return getString(
          view.isUprightFacingUser()
              ? R.string.screen_toward_announcement
              : view.isCurrentTableTopMode() ? R.string.tabletop : R.string.screen_away);
    }

    private final CustomGestureCallback customGestureCallback =
        new CustomGestureCallback() {
          @Override
          public boolean onInvalidGesture() {
            BrailleImeLog.v(TAG, "onInvalidGesture");
            sandFlyForBrailleIme.interruptSpeak();
            if (assignedGesture != null) {
              showGestureNotMatchHint();
              return true;
            }
            showGestureInvalidHint();
            return true;
          }

          @Override
          public boolean onSwipeProduced(Swipe swipe) {
            BrailleImeLog.v(TAG, "onSwipeProduced");
            sandFlyForBrailleIme.interruptSpeak();
            handler.removeCallbacksAndMessages(null);
            if (closeKeyboard(swipe)) {
              return true;
            }
            setUpGesture(swipe);
            return true;
          }

          @Override
          public boolean onDotHoldAndDotSwipe(DotHoldSwipe dotHoldSwipe) {
            BrailleImeLog.v(TAG, "onDotHoldAndDotSwipe");
            sandFlyForBrailleIme.interruptSpeak();
            handler.removeCallbacksAndMessages(null);
            setUpGesture(dotHoldSwipe);
            return true;
          }

          @Override
          public boolean onHoldProduced(int pointersHeldCount) {
            BrailleImeLog.v(TAG, "onHoldProduced");
            return new BrailleImeGestureController(getContext(), /* brailleImeActor= */ null)
                .performDotHoldAction(pointersHeldCount);
          }

          @Override
          public void onDetectionChanged(boolean isTabletop) {
            sandFlyForBrailleIme.interruptSpeak();
            keyboardView.setTableMode(isTabletop);
            BrailleCommonSandFlySpeaker.getInstance().speak(getLayoutMode());
          }
        };

    private final KeyboardViewCallback keyboardViewCallback =
        new KeyboardViewCallback() {
          @Override
          public void onViewReady() {
            BrailleImeLog.d(TAG, "onViewReady");
            if (sandFlyForBrailleIme.isVibrationFeedbackEnabled()) {
              BrailleImeVibrator.getInstance(getContext()).enable();
            }
            sandFlyForBrailleIme.onBrailleImeActivated(
                /* disableEbt= */ true,
                Utils.useImeSuppliedInputWindow(),
                // Region might be null for short time before onSandFlyResumed() is called.
                keyboardView.obtainImeViewRegion().orElse(null));
          }

          @Override
          public void onViewUpdated() {
            BrailleImeLog.d(TAG, "onViewUpdated");
          }

          @Override
          public void onViewCleared() {
            BrailleImeLog.d(TAG, "onViewCleared");
            BrailleImeVibrator.getInstance(getContext()).disable();
            if (sandFlyForBrailleIme != null) {
              sandFlyForBrailleIme.onBrailleImeInactivated(Utils.useImeSuppliedInputWindow());
            }
          }

          @Override
          public boolean isHideScreenMode() {
            return sandFlyForBrailleIme != null && sandFlyForBrailleIme.isHideScreenMode();
          }
        };

    private final CustomGestureDialog.ButtonClickListener customGestureDialogCallback =
        new CustomGestureDialog.ButtonClickListener() {
          @Override
          public void onChangeGesture() {
            startRecording();
          }

          @Override
          public void onSwipeFromDot() {
            chooseSwipeFromDot();
          }

          @Override
          public void onResetToDefault() {
            resetToDefaultDialog.setAction(brailleImeAction);
            resetToDefaultDialog.show();
          }

          @Override
          public void onRemove() {
            writeGestureAction(brailleImeAction, ImmutableList.of(UNASSIGNED_GESTURE.getId()));
            updatePreferenceSummary(brailleImeAction);
            showSnackBar(R.string.braille_keyboard_snackbar_remove, Snackbar.LENGTH_LONG);
          }
        };

    private final ChangeGestureDialog.ButtonClickListener changeGestureDialogCallback =
        new ChangeGestureDialog.ButtonClickListener() {
          @Override
          public void onContinue() {
            addInputView();
          }

          @Override
          public void onNeverShown() {
            BrailleUserPreferences.writeChangeGestureIntroNeverShow(getContext());
          }
        };

    private final CustomGestureSandFlyOffDialog.ButtonClickListener sandflyOffDialogCallback =
        new CustomGestureSandFlyOffDialog.ButtonClickListener() {
          @Override
          public void onLaunchSettings() {
            // Highlight TalkBack item in Accessibility Settings upon arriving there (Pixel only).
            highlightSandFlySettings(getContext());
            // Collapse notification panel (quick settings).
            collapseNotificationPanel(getContext());
          }
        };

    private final ResetToDefaultDialog.ButtonClickListener resetToDefaultDialogCallback =
        new ResetToDefaultDialog.ButtonClickListener() {
          @Override
          public void onReset() {
            List<Gesture> defaultGestures =
                BrailleImeGestureAction.getDefaultGesture(brailleImeAction, oneHanded);
            for (Gesture gesture : defaultGestures) {
              if (gesture.equals(UNASSIGNED_GESTURE)) {
                continue;
              }
              removeGestureAndUpdatePreferenceSummary(gesture);
            }
            resetGestureAction(brailleImeAction);
            updatePreferenceSummary(brailleImeAction);
            showSnackBar(R.string.reset_to_default_dialog_snackbar, Snackbar.LENGTH_LONG);
          }
        };

    private final MirroredGestureDialog.ButtonClickListener mirroredGestureDialogCallback =
        new ButtonClickListener() {
          @Override
          public void onMirrored(Gesture gesture) {
            ImmutableList<BrailleImeAction> action = getOtherAction(gesture.mirrorDots());
            if (!action.isEmpty()) {
              // Mirrored is being used.
              writeGestureAction(action.get(0), ImmutableList.of(UNASSIGNED_GESTURE.getId()));
              updatePreferenceSummary(action.get(0));
            }
            writeGestureAction(
                brailleImeAction, ImmutableList.of(gesture.getId(), gesture.mirrorDots().getId()));
            updatePreferenceSummary(brailleImeAction);
            showSnackBar(
                R.string.braille_keyboard_snackbar_change_mirrored_gesture, Snackbar.LENGTH_LONG);
          }
        };

    private void showSnackBar(@StringRes int resId, int duration) {
      Context themedContext = getContext();
      Snackbar.make(themedContext, getView(), themedContext.getString(resId), duration).show();
    }

    @VisibleForTesting
    public KeyboardView testing_getKeyboardView() {
      return keyboardView;
    }
  }
}
