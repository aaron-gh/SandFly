/*
 * Copyright 2010 Google Inc.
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

package io.github.aaron_gh.sandfly.screenreader.preference.base;

import static io.github.aaron_gh.sandfly.utils.preference.PreferencesActivity.FRAGMENT_ARGS;
import static io.github.aaron_gh.sandfly.utils.preference.PreferencesActivity.FRAGMENT_NAME;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.text.TextUtils;
import androidx.annotation.Nullable;
import androidx.preference.ListPreference;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import androidx.preference.Preference;
import androidx.preference.PreferenceDialogFragmentCompat;
import androidx.preference.PreferenceGroup;
import androidx.preference.TwoStatePreference;
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreferenceCategory;
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity.SandFlySubSettings;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFileLauncher;
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFiles;
import io.github.aaron_gh.sandfly.screenreader.commands.PerformGesture;
import io.github.aaron_gh.sandfly.screenreader.gesture.AndroidGestureNavigation;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureLayout;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureOrder;
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping;
import io.github.aaron_gh.sandfly.screenreader.gesture.SwipesBeforeLift;
import io.github.aaron_gh.sandfly.screenreader.gesture.VibrationWatchGestureSettings;
import io.github.aaron_gh.sandfly.screenreader.preference.PreferencesActivityUtils;
import io.github.aaron_gh.sandfly.screenreader.preference.search.LiveSearch;
import io.github.aaron_gh.sandfly.screenreader.preference.search.SettingsSearch;
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes;
import io.github.aaron_gh.sandfly.screenreader.trainer.GestureTrainerActivity;
import io.github.aaron_gh.sandfly.screenreader.training.TutorialInitiator;
import io.github.aaron_gh.sandfly.utils.Consumer;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.SettingsUtils;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.material.A11yAlertDialogWrapper;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import kotlin.Unit;

/** Panel holding a set of shortcut preferences. Recreated when preset value changes. */
public class SandFlyGestureShortcutPreferenceFragment extends SandFlyBaseFragment
    implements SettingsSearch.FoundKey {
  private static final String TAG = "SandFlyGestureShortcutPreferenceFragment";

  /** Preferences managed by this activity. */
  private SharedPreferences prefs;

  private boolean shouldUpdatePreferenceOnResume = false;

  private static final String EXPORT_KEY = "pref_export_gesture_layout";
  private static final String PERFORM_GESTURE_KEY = "pref_perform_gesture";
  private static final String IMPORT_KEY = "pref_import_gesture_layout";
  private static final String GESTURE_ORDER_SCREEN_KEY = "pref_gesture_order_screen";
  private static final String STATE_OPENED_GESTURE = "opened_gesture";

  // The base key of the gesture whose list of commands was opened, shown again on return from it.
  private @Nullable String openedGesture;

  // Import from file gives a file's gesture profile to the gestures of this screen.
  private final ItemFileLauncher files =
      new ItemFileLauncher(
          this,
          /* intoGestureLayout= */ true,
          () -> {
            for (GestureListPreference row : gestureRows()) {
              row.refresh();
            }
            return Unit.INSTANCE;
          });

  public SandFlyGestureShortcutPreferenceFragment() {
    super(R.xml.gesture_preferences);
  }

  private final DialogInterface.OnClickListener resetGestureConfirmDialogPositive =
      (dialogInterface, i) -> {
        PreferencesActivityUtils.announceText(
            getString(R.string.gestures_announce_reset_gesture_settings), getContext());
        // Reset logic here
        resetGestureShortcut();
        dialogInterface.dismiss();
      };

  private final Preference.OnPreferenceClickListener resetGesturePreferenceClickListener =
      (preference) -> {
        boolean gestureSetEnabled =
            GestureShortcutMapping.isGestureSetEnabled(
                getContext(),
                prefs,
                R.string.pref_multiple_gesture_set_key,
                R.bool.pref_multiple_gesture_set_default);

        // Show confirm dialog.
        A11yAlertDialogWrapper.materialDialogBuilder(
                getContext(), getActivity().getSupportFragmentManager())
            .setTitle(
                getString(
                    gestureSetEnabled
                        ? R.string.Reset_gesture_settings_set_dialog_title
                        : R.string.Reset_gesture_settings_dialog_title))
            .setMessage(getString(R.string.message_reset_gesture_settings_confirm_dialog))
            .setPositiveButton(
                R.string.reset_button_in_reset_gesture_settings_confirm_dialog,
                resetGestureConfirmDialogPositive)
            .setNegativeButton(android.R.string.cancel, (dialog, i) -> dialog.cancel())
            .create()
            .show();

        return true;
      };

  @Override
  public void onDisplayPreferenceDialog(Preference preference) {
    if (preference instanceof GestureListPreference gesturePreference) {
      shouldUpdatePreferenceOnResume = true;
      openedGesture = gesturePreference.getBaseKey();
      GestureListPreference.showCommandList(this, gesturePreference);
    } else {
      super.onDisplayPreferenceDialog(preference);
    }
  }

  @Override
  public CharSequence getTitle() {
    return getText(R.string.title_pref_category_manage_gestures);
  }

  @Override
  public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    super.onCreatePreferences(savedInstanceState, rootKey);
    Context context = getContext();

    prefs = SharedPreferencesUtils.getSharedPreferences(context);

    // Launches Practice gestures page.
    @Nullable
    Preference practiceGesturesPreference =
        findPreference(getString(R.string.pref_practice_gestures_entry_point_key));
    if (practiceGesturesPreference != null) {
      practiceGesturesPreference.setIntent(TutorialInitiator.createPracticeGesturesIntent(context));
    }
    @Nullable Preference perform = findPreference(PERFORM_GESTURE_KEY);
    if (perform != null) {
      perform.setEnabled(PerformGesture.isAvailable());
      perform.setOnPreferenceClickListener(
          preference -> {
            PerformGesture.chooseRow(this, GestureListPreference::getBaseKey);
            return true;
          });
    }
    @Nullable Preference trainer = findPreference("pref_gesture_trainer_gestures");
    if (trainer != null) {
      if (FormFactorUtils.isAndroidWear() || FormFactorUtils.isAndroidTv()) {
        trainer.setVisible(false);
      } else {
        trainer.setIntent(GestureTrainerActivity.intent(context));
      }
    }

    boolean gestureSetEnabled =
        GestureShortcutMapping.isGestureSetEnabled(
            context,
            prefs,
            R.string.pref_multiple_gesture_set_key,
            R.bool.pref_multiple_gesture_set_default);

    @Nullable
    Preference gestureSetPreference = findPreference(getString(R.string.pref_gesture_set_key));
    if (!gestureSetEnabled && gestureSetPreference != null) {
      getPreferenceScreen().removePreference(gestureSetPreference);
    }
    setUpGestureLayout();
    updatePreferenceKeys();
    setUpGestureFiles();

    Preference resetGesturePreferenceScreen =
        (Preference) findPreference(getString(R.string.pref_reset_gesture_settings_key));
    resetGesturePreferenceScreen.setOnPreferenceClickListener(resetGesturePreferenceClickListener);

    updateTwoFingerSwipeRows();
    updateAndroidGestureNavigation();
    if (!FormFactorUtils.isAndroidWear()) {
      Preference vibrationWatch =
          findPreference(getString(R.string.pref_reserve_vibration_watch_gestures_key));
      if (vibrationWatch != null) {
        vibrationWatch.setVisible(false);
      }
    }
    getCustomizationMap().forEach(this::runPreferencesCustomization);
    if (savedInstanceState == null) {
      // The categories start collapsed each time the screen opens, and keep their state while it is
      // open.
      forgetExpandedCategories();
    } else {
      openedGesture = savedInstanceState.getString(STATE_OPENED_GESTURE);
    }
    collapseCategories();
  }

  /** Finds a gesture by its name or the command it runs, and opens its list of commands. */
  @Override
  protected LiveSearch createLiveSearch() {
    return new LiveSearch(
        this,
        getString(android.R.string.search_go),
        R.plurals.settings_search_results,
        SettingsSearch.rowFinder(
            this,
            preference -> preference instanceof GestureListPreference,
            this::onDisplayPreferenceDialog));
  }

  private HashMap<List<Integer>, Consumer<Preference>> getCustomizationMap() {
    HashMap<List<Integer>, Consumer<Preference>> customizations = new HashMap<>();
    if (FormFactorUtils.isAndroidWear()) {
      List<Integer> keys = new ArrayList<>();
      keys.add(R.string.pref_shortcut_2finger_1tap_key);
      keys.add(R.string.pref_shortcut_2finger_2tap_key);
      customizations.put(
          keys,
          preference -> {
            GestureListPreference gestureListPreference = (GestureListPreference) preference;
            gestureListPreference.setSummaryWhenDisabled(
                requireContext().getString(R.string.shortcut_disabled_due_to_vibration_watch));
          });
    }
    return customizations;
  }

  private void runPreferencesCustomization(
      List<Integer> keys, Consumer<Preference> preferenceModifier) {
    for (int keyId : keys) {
      Preference preference = findGestureRow(getString(keyId));
      if (preference == null) {
        preference = findPreferenceByResId(keyId);
      }
      if (preference != null) {
        preferenceModifier.accept(preference);
      }
    }
  }

  @Override
  public void onResume() {
    super.onResume();
    prefs.registerOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);
    updatePreferencesOnResume();
    updatePreferencesForVibrationWatchIfNeeded();
    // Android's navigation mode can change while the screen is in the background.
    updateAndroidGestureNavigation();
    showOpenedGesture();
    @Nullable Preference gestureOrder = findPreference(GESTURE_ORDER_SCREEN_KEY);
    if (gestureOrder != null) {
      gestureOrder.setSummary(GestureOrder.summary(requireContext(), prefs));
    }
  }

  @Override
  public void onSaveInstanceState(Bundle outState) {
    super.onSaveInstanceState(outState);
    if (openedGesture != null) {
      outState.putString(STATE_OPENED_GESTURE, openedGesture);
    }
  }

  /**
   * After a gesture's list of commands, also one opened by Perform gesture, expands the category of
   * the gesture and focuses its row. While the search field lists gestures, the search focuses the
   * gesture it opened.
   */
  private void showOpenedGesture() {
    @Nullable String baseKey = openedGesture;
    openedGesture = null;
    @Nullable LiveSearch search = getLiveSearch();
    if (baseKey == null || (search != null && search.isShowingResults())) {
      return;
    }
    @Nullable GestureListPreference row = findGestureRow(baseKey);
    if (row != null && isShownWhenExpanded(row)) {
      SettingsSearch.showRow(this, row);
    }
  }

  /**
   * Whether {@code preference} and the categories holding it are visible, or hidden only because a
   * category is collapsed.
   */
  private static boolean isShownWhenExpanded(Preference preference) {
    Preference child = preference;
    @Nullable PreferenceGroup parent = preference.getParent();
    while (parent != null) {
      boolean hiddenByCollapse =
          parent instanceof AccessibilitySuitePreferenceCategory category
              && category.isHiddenByCollapse(child);
      if (!child.isVisible() && !hiddenByCollapse) {
        return false;
      }
      child = parent;
      parent = parent.getParent();
    }
    return true;
  }

  private void updatePreferencesOnResume() {
    if (!shouldUpdatePreferenceOnResume) {
      return;
    }
    updatePreferenceKeys();
    shouldUpdatePreferenceOnResume = false;
  }

  private void updatePreferencesForVibrationWatchIfNeeded() {

    if (!FormFactorUtils.isAndroidWear()) {
      return;
    }

    boolean manuallyReserved = VibrationWatchGestureSettings.isEnabled(prefs);
    boolean unavailable =
        manuallyReserved || SettingsUtils.isVibrationWatchEnabled(requireContext());
    for (int keyId :
        new int[] {R.string.pref_shortcut_2finger_1tap_key, R.string.pref_shortcut_2finger_2tap_key}) {
      GestureListPreference preference = findGestureRow(getString(keyId));
      if (preference != null) {
        preference.setSummaryWhenDisabled(
            getString(
                manuallyReserved
                    ? R.string.shortcut_reserved_for_vibration_watch
                    : R.string.shortcut_disabled_due_to_vibration_watch));
        preference.setEnabled(!unavailable);
      }
    }
  }

  @Override
  public void onPause() {
    super.onPause();
    prefs.unregisterOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);
  }

  /** Listener for preference changes. */
  private final OnSharedPreferenceChangeListener onSharedPreferenceChangeListener =
      (prefs, key) -> {
        if (getActivity() == null) {
          LogUtils.w(
              TAG, "Fragment is not attached to activity, do not update verbosity setting page.");
          return;
        }
        if (TextUtils.equals(key, getString(R.string.pref_gesture_set_key))) {
          ListPreference preference =
              (ListPreference) findPreference(getString(R.string.pref_gesture_set_key));

          String newValueString =
              prefs.getString(
                  getString(R.string.pref_gesture_set_key),
                  getString(R.string.pref_gesture_set_value_default));
          if (preference != null) {
            preference.setValue(newValueString);
          }

          updatePreferenceKeys();
          updatePreferencesForVibrationWatchIfNeeded();
        } else if (TextUtils.equals(key, GestureLayout.KEY)) {
          ListPreference layout = findPreference(GestureLayout.KEY);
          if (layout != null) {
            layout.setValue(GestureLayout.current(prefs));
          }
          updatePreferenceKeys();
        } else if (TextUtils.equals(key, GestureLayout.TWO_FINGER_SWIPES_KEY)) {
          TwoStatePreference twoFingerSwipes = findPreference(GestureLayout.TWO_FINGER_SWIPES_KEY);
          if (twoFingerSwipes != null) {
            twoFingerSwipes.setChecked(GestureLayout.handlesTwoFingerSwipes(prefs));
          }
          updateTwoFingerSwipeRows();
          updateTwoDirectionCategories();
        } else if (TextUtils.equals(key, VibrationWatchGestureSettings.PREF_RESERVED)) {
          updatePreferencesForVibrationWatchIfNeeded();
        } else if (TextUtils.equals(key, getString(R.string.pref_swipes_before_lift_key))
            || TextUtils.equals(key, getString(R.string.pref_two_stroke_swipe_time_key))) {
          updateTwoDirectionCategories();
        } else if (TextUtils.equals(key, getString(R.string.pref_android_gesture_navigation_key))) {
          updateAndroidGestureNavigation();
        }
      };

  /**
   * Use Android navigation gestures shows on every phone from Android 11, and edge and corner
   * gestures are hidden while it is on.
   */
  private void updateAndroidGestureNavigation() {
    Context context = requireContext();
    TwoStatePreference toggle = findPreference(getString(R.string.pref_android_gesture_navigation_key));
    if (toggle != null) {
      toggle.setVisible(AndroidGestureNavigation.isSupported());
      toggle.setChecked(AndroidGestureNavigation.isSwitchedOn(context));
      if (AndroidGestureNavigation.isSupported()
          && !AndroidGestureNavigation.isGestureNavigation(context)) {
        // For reports from phones whose gesture navigation SandFly doesn't recognize.
        ReportNotes.passthrough.add(
            "Gesture navigation not recognized: "
                + AndroidGestureNavigation.describeNavigation(context));
      }
    }
    for (String key : AndroidGestureNavigation.categoryKeys(context)) {
      Preference category = findPreference(key);
      if (category != null) {
        category.setVisible(!AndroidGestureNavigation.hidesCategory(context, key));
      }
    }
  }

  /**
   * Back-and-forth and angle gestures are hidden while swipes run before the finger lifts,
   * two-stroke swipes while Time between two-stroke swipes is Off, and two-finger angle gestures
   * while two-finger swipes scroll in the app.
   */
  private void updateTwoDirectionCategories() {
    for (String key : SwipesBeforeLift.categoryKeys(requireContext())) {
      Preference category = findPreference(key);
      if (category != null) {
        category.setVisible(!SwipesBeforeLift.hidesCategory(requireContext(), key));
      }
    }
  }

  /** Returns the gesture set in use, 0 with only one. */
  private int gestureSet() {
    if (!GestureShortcutMapping.isGestureSetEnabled(
        getContext(),
        prefs,
        R.string.pref_multiple_gesture_set_key,
        R.bool.pref_multiple_gesture_set_default)) {
      return 0;
    }
    return SharedPreferencesUtils.getIntFromStringPref(
        prefs, getResources(), R.string.pref_gesture_set_key, R.string.pref_gesture_set_value_default);
  }

  /** Returns every gesture row of the screen. */
  private List<GestureListPreference> gestureRows() {
    List<GestureListPreference> rows = new ArrayList<>();
    collectGestureRows(getPreferenceScreen(), rows);
    return rows;
  }

  private static void collectGestureRows(PreferenceGroup group, List<GestureListPreference> rows) {
    for (int i = 0; i < group.getPreferenceCount(); i++) {
      Preference preference = group.getPreference(i);
      if (preference instanceof GestureListPreference gesture) {
        rows.add(gesture);
      } else if (preference instanceof PreferenceGroup child) {
        collectGestureRows(child, rows);
      }
    }
  }

  /** Returns the row of the gesture whose key without a layout or set is {@code baseKey}. */
  @Nullable
  private GestureListPreference findGestureRow(String baseKey) {
    for (GestureListPreference row : gestureRows()) {
      if (TextUtils.equals(row.getBaseKey(), baseKey)) {
        return row;
      }
    }
    return null;
  }

  /** Points each gesture row at its key and default command in the layout and set in use. */
  private void updatePreferenceKeys() {
    int gestureSet = gestureSet();
    for (GestureListPreference row : gestureRows()) {
      String baseKey = row.getBaseKey();
      row.useKey(
          GestureShortcutMapping.getPrefKeyWithGestureSet(
              GestureLayout.key(prefs, baseKey), gestureSet),
          GestureLayout.defaultValue(getContext(), prefs, baseKey, row.getSandFlyDefault()));
    }
  }

  /** Gesture layout list and two-finger swipe switch at the top of the screen. */
  private void setUpGestureLayout() {
    ListPreference layout = findPreference(GestureLayout.KEY);
    if (layout != null) {
      layout.setValue(GestureLayout.current(prefs));
      layout.setOnPreferenceChangeListener(
          (preference, newValue) -> {
            String chosen = String.valueOf(newValue);
            // BlackBerry's gestures are unfamiliar to most people, so they ask first.
            if (GestureLayout.BLACKBERRY.equals(chosen)
                && !GestureLayout.BLACKBERRY.equals(GestureLayout.current(prefs))) {
              new MaterialAlertDialogBuilder(requireActivity())
                  .setTitle(R.string.blackberry_gestures_confirm_title)
                  .setMessage(R.string.blackberry_gestures_confirm_message)
                  .setPositiveButton(
                      R.string.blackberry_gestures_confirm_button,
                      (dialog, which) -> {
                        GestureLayout.select(prefs, chosen);
                        layout.setValue(chosen);
                      })
                  .setNegativeButton(android.R.string.cancel, null)
                  .show();
              return false;
            }
            GestureLayout.select(prefs, chosen);
            return true;
          });
    }
    TwoStatePreference twoFingerSwipes = findPreference(GestureLayout.TWO_FINGER_SWIPES_KEY);
    if (twoFingerSwipes != null) {
      if (FeatureSupport.isMultiFingerGestureSupported()) {
        twoFingerSwipes.setChecked(GestureLayout.handlesTwoFingerSwipes(prefs));
      } else {
        twoFingerSwipes.setVisible(false);
      }
    }
  }

  /**
   * Export to file saves every gesture of the layout and set in use as a gesture profile; Import
   * from file gives them the gestures of a file's gesture profile, after a confirmation.
   */
  private void setUpGestureFiles() {
    @Nullable Preference export = findPreference(EXPORT_KEY);
    @Nullable Preference imported = findPreference(IMPORT_KEY);
    if (export == null || imported == null) {
      return;
    }
    if (!ItemFileLauncher.isAvailable()) {
      export.setVisible(false);
      imported.setVisible(false);
      return;
    }
    export.setOnPreferenceClickListener(
        preference -> {
          files.export(
              ItemFiles.INSTANCE.gestureLayoutName(requireContext(), GestureLayout.current(prefs)),
              ItemFiles.INSTANCE::exportGestureLayout);
          return true;
        });
    imported.setOnPreferenceClickListener(
        preference -> {
          A11yAlertDialogWrapper.materialDialogBuilder(
                  getContext(), getActivity().getSupportFragmentManager())
              .setTitle(R.string.gesture_layout_import_title)
              .setMessage(
                  getString(
                      R.string.gesture_layout_import_message,
                      ItemFiles.INSTANCE.gestureLayoutName(
                          requireContext(), GestureLayout.current(prefs))))
              .setPositiveButton(R.string.item_file_import, (dialog, which) -> files.importFile())
              .setNegativeButton(android.R.string.cancel, (dialog, which) -> dialog.cancel())
              .create()
              .show();
          return true;
        });
  }

  /**
   * Two-finger swipes scroll in the app unless SandFly handles them, and can't be assigned while
   * they do.
   */
  private void updateTwoFingerSwipeRows() {
    if (!FeatureSupport.isMultiFingerGestureSupported()) {
      return;
    }
    boolean reserved = !GestureLayout.handlesTwoFingerSwipes(prefs);
    String[] keys = getResources().getStringArray(R.array.pref_2finger_pass_through_shortcut_keys);
    String[] summaries =
        getResources().getStringArray(R.array.pref_2finger_pass_through_shortcut_summary);
    if (keys.length != summaries.length) {
      return;
    }
    for (int i = 0; i < keys.length; i++) {
      GestureListPreference row = findGestureRow(keys[i]);
      if (row != null) {
        row.setSummaryWhenDisabled(
            reserved ? getString(R.string.shortcut_not_customizable, summaries[i]) : null);
        row.setEnabled(!reserved);
      }
    }
  }

  /** Gestures' keys end with the layout and set in use. */
  @Override
  public String foundKey(String key) {
    if (prefs == null) {
      return key;
    }
    @Nullable GestureListPreference row = findGestureRow(key);
    return row != null ? row.getKey() : key;
  }

  private void resetGestureShortcut() {
    // Reset preference to default
    final SharedPreferences.Editor prefEditor = prefs.edit();
    final String[] gesturePrefKeys = getResources().getStringArray(R.array.pref_shortcut_keys);
    int gestureSet = gestureSet();
    for (String defaultKey : gesturePrefKeys) {
      prefEditor.remove(
          GestureShortcutMapping.getPrefKeyWithGestureSet(
              GestureLayout.key(prefs, defaultKey), gestureSet));
    }
    prefEditor.apply();
    for (GestureListPreference row : gestureRows()) {
      row.refresh();
    }
  }
}
