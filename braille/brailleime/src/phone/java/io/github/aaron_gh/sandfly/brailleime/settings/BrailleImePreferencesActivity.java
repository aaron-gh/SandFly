/*
 * Copyright 2018 Google Inc.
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

import static android.provider.Settings.ACTION_INPUT_METHOD_SETTINGS;
import static java.util.Arrays.stream;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import androidx.appcompat.app.AlertDialog;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.TextView;
import androidx.annotation.VisibleForTesting;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;
import io.github.aaron_gh.sandfly.braille.common.BrailleCommonUtils;
import io.github.aaron_gh.sandfly.braille.common.BraillePreferenceUtils;
import io.github.aaron_gh.sandfly.braille.common.BrailleUtils;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.braille.common.TouchDots;
import io.github.aaron_gh.sandfly.braille.common.settings.BrailleLanguagesActivity;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleIme;
import io.github.aaron_gh.sandfly.braille.interfaces.SandFlyForBrailleIme.ServiceStatus;
import io.github.aaron_gh.sandfly.brailleime.FeatureFlagReader;
import io.github.aaron_gh.sandfly.brailleime.R;
import io.github.aaron_gh.sandfly.brailleime.Utils;
import io.github.aaron_gh.sandfly.brailleime.input.DotsOrientation;
import io.github.aaron_gh.sandfly.brailleime.input.PortPosition;
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils.Constants;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.PackageManagerUtils;
import io.github.aaron_gh.sandfly.utils.PreferenceSettingsUtils;
import io.github.aaron_gh.sandfly.utils.SettingsUtils;
import io.github.aaron_gh.sandfly.utils.material.MaterialComponentUtils;
import io.github.aaron_gh.sandfly.utils.preference.PreferencesActivity;
import java.text.NumberFormat;

/** Activity used to set BrailleIme's user options. */
public class BrailleImePreferencesActivity extends PreferencesActivity {

  private static final String TAG = "BrailleImePreferencesActivity";
  private static final int REQUEST_CODE_IME_SETTINGS = 100;
  private static final String KEYBOARD_ICON_TOKEN = "KEYBOARD_ICON";
  private PreferenceFragmentCompat preferenceFragmentCompat;

  private static SandFlyForBrailleIme sandFlyForBrailleIme;

  /** TalkBack invokes this to provide us with the SandFlyForBrailleIme instance. */
  public static void initialize(SandFlyForBrailleIme sandFlyForBrailleIme) {
    BrailleImePreferencesActivity.sandFlyForBrailleIme = sandFlyForBrailleIme;
  }

  @Override
  public boolean onOptionsItemSelected(MenuItem item) {
    if (item.getItemId() == android.R.id.home) {
      Intent startSandFlySettings = new Intent();
      startSandFlySettings.setComponent(Constants.SETTINGS_ACTIVITY);
      startSandFlySettings.addFlags(Intent.FLAG_ACTIVITY_PREVIOUS_IS_TOP);
      startActivity(startSandFlySettings);
      finish();
      return true;
    }
    return super.onOptionsItemSelected(item);
  }

  @Override
  protected PreferenceFragmentCompat createPreferenceFragment() {
    preferenceFragmentCompat = new BrailleImePrefFragment();
    return preferenceFragmentCompat;
  }

  @Override
  protected String getFragmentTag() {
    return TAG;
  }

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    getContentResolver()
        .registerContentObserver(
            Settings.Secure.getUriFor(Settings.Secure.ENABLED_INPUT_METHODS),
            /* notifyForDescendants= */ false,
            imeSettingsContentObserver);
  }

  @Override
  protected void onDestroy() {
    getContentResolver().unregisterContentObserver(imeSettingsContentObserver);
    super.onDestroy();
  }

  /** Panel holding a set of developer preferences. */
    public static class BrailleImePrefFragment extends PreferenceFragmentCompat {
    private static final String SANDFLY_SETTINGS_ACTIVITY =
        "io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity";
    private static final String CUSTOM_CHARACTERS_FRAGMENT =
        "io.github.aaron_gh.sandfly.screenreader.braille.CustomBrailleCharactersFragment";
    private static final String ABBREVIATIONS_FRAGMENT =
        "io.github.aaron_gh.sandfly.screenreader.keyboard.AbbreviationsFragment";
    /** The widths offered for each ignored edge of the keyboard, in millimeters; 0 is off. */
    private static final int[] IGNORED_EDGE_CHOICES_MM = {0, 2, 4, 6, 8, 10, 15, 20, 30};
    private Preference brailleGradePreference;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
      getPreferenceManager()
          .setSharedPreferencesName(BrailleUserPreferences.BRAILLE_SHARED_PREFS_FILENAME);
      PreferenceSettingsUtils.addPreferencesFromResource(this, R.xml.brailleime_preferences);
      brailleGradePreference = findPreference(getString(R.string.pref_braille_contracted_mode));
      Preference preference =
          findPreference(getString(R.string.pref_brailleime_review_all_gestures));
      preference.setTitle(
          FeatureFlagReader.useGestureCustomization(getContext())
              ? R.string.review_and_customize_gestures_title
              : R.string.review_all_gestures_title);
      getPreferenceManager()
          .getSharedPreferences()
          .registerOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);
    }

    @Override
    public void onResume() {
      super.onResume();
      configurePrefs();
    }

    @Override
    public void onDestroy() {
      super.onDestroy();
      getPreferenceManager()
          .getSharedPreferences()
          .unregisterOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);
    }

    private void configurePrefs() {
      {
        // Turn on keyboard preference.
        Preference turnOnKeyboardPref =
            findPreference(getString(R.string.pref_brailleime_turn_on_braille_keyboard));
        turnOnKeyboardPref.setOnPreferenceClickListener(
            preference -> {
              ((BrailleImePreferencesActivity) getActivity()).showTurnOnKeyboardDialog();
              return true;
            });
        turnOnKeyboardPref.setTitle(
            (BrailleCommonUtils.isBrailleKeyboardEnabled(getContext())
                ? getString(R.string.how_to_use_braille_keyboard)
                : getString(R.string.set_up_braille_keyboard)));
      }

      {
        // Typing codes preference.
        Preference typingCodesPref =
            findPreference(getString(R.string.pref_brailleime_translator_codes_preferred));
        typingCodesPref.setIntent(new Intent(getContext(), BrailleLanguagesActivity.class));
        BraillePreferenceUtils.setupPreferredCodePreference(
            getContext(),
            typingCodesPref,
            (preference, newValue) -> {
              configurePrefs();
              return false;
            });
      }

      {
        // Preferred input codes preference.
        ListPreference preferredInputCodePref =
            findPreference(getString(R.string.pref_brailleime_translator_code));
        if (preferredInputCodePref != null) {
          BraillePreferenceUtils.setupLanguageListPreference(
              getContext(),
              preferredInputCodePref,
              BrailleUserPreferences::readCurrentActiveInputCodeAndCorrect,
              BrailleUserPreferences::writeCurrentActiveInputCode,
              (preference, newValue) -> {
                if (BrailleUserPreferences.readShowSwitchBrailleKeyboardInputCodeGestureTip(
                    getContext())) {
                  showSwitchInputCodeGestureTipDialog();
                }
                return false;
              });
        }
      }

      {
        // Custom braille characters, a screen of SandFly's settings.
        Preference customCharactersPref =
            findPreference(getString(R.string.pref_brailleime_custom_characters));
        customCharactersPref.setIntent(
            new Intent()
                .setClassName(getContext(), SANDFLY_SETTINGS_ACTIVITY)
                .putExtra(PreferencesActivity.FRAGMENT_NAME, CUSTOM_CHARACTERS_FRAGMENT));
      }

      {
        // See all actions preference.
        Preference seeAllActionPref =
            findPreference(getString(R.string.pref_brailleime_review_all_gestures));
        seeAllActionPref.setIntent(new Intent(getContext(), BrailleImeGestureActivity.class));
        // The gestures of the slate layouts and of cells built one dot at a time.
        Preference oneHandedPref =
            findPreference(getString(R.string.pref_brailleime_one_handed_gestures));
        oneHandedPref.setIntent(
            new Intent(getContext(), BrailleImeGestureActivity.class)
                .putExtra(BrailleImeGestureActivity.ONE_HANDED, true));
      }

      {
        // Accumulate mode preference.
        SwitchPreferenceCompat accumulateModePref =
            findPreference(getString(R.string.pref_brailleime_accumulate_mode));
        accumulateModePref.setChecked(BrailleUserPreferences.readAccumulateMode(getContext()));
        accumulateModePref.setOnPreferenceClickListener(
            preference -> {
              BrailleUserPreferences.writeAccumulateMode(
                  getContext(), ((SwitchPreferenceCompat) preference).isChecked());
              return true;
            });
        accumulateModePref.setChecked(BrailleUserPreferences.readAccumulateMode(getContext()));
      }

      {
        // Reverse dots mode preference.
        SwitchPreferenceCompat reverseDotsModePref =
            findPreference(getString(R.string.pref_brailleime_reverse_dots_mode));
        reverseDotsModePref.setChecked(BrailleUserPreferences.readReverseDotsMode(getContext()));
        reverseDotsModePref.setOnPreferenceClickListener(
            preference -> {
              BrailleUserPreferences.writeReverseDotsMode(
                  getContext(), ((SwitchPreferenceCompat) preference).isChecked());
              return true;
            });
        reverseDotsModePref.setChecked(BrailleUserPreferences.readReverseDotsMode(getContext()));
      }

      {
        // Typing sounds preference.
        SwitchPreferenceCompat typingSoundsPref =
            findPreference(getString(R.string.pref_brailleime_typing_sounds));
        typingSoundsPref.setChecked(BrailleUserPreferences.readTypingSounds(getContext()));
        typingSoundsPref.setOnPreferenceClickListener(
            preference -> {
              BrailleUserPreferences.writeTypingSounds(
                  getContext(), ((SwitchPreferenceCompat) preference).isChecked());
              return true;
            });
      }

      {
        // Update dot positions with one hand, then the other preference.
        SwitchPreferenceCompat quickCalibrationPref =
            findPreference(getString(R.string.pref_brailleime_quick_calibration));
        quickCalibrationPref.setChecked(BrailleUserPreferences.readQuickCalibration(getContext()));
        quickCalibrationPref.setOnPreferenceClickListener(
            preference -> {
              BrailleUserPreferences.writeQuickCalibration(
                  getContext(), ((SwitchPreferenceCompat) preference).isChecked());
              return true;
            });
      }

      {
        // Update dot positions while typing preference.
        SwitchPreferenceCompat dotTrackingPref =
            findPreference(getString(R.string.pref_brailleime_dot_tracking));
        dotTrackingPref.setChecked(BrailleUserPreferences.readDotTracking(getContext()));
        dotTrackingPref.setOnPreferenceClickListener(
            preference -> {
              BrailleUserPreferences.writeDotTracking(
                  getContext(), ((SwitchPreferenceCompat) preference).isChecked());
              return true;
            });
      }

      {
        // Separate overlapping chords preference.
        SwitchPreferenceCompat overlappingChordsPref =
            findPreference(getString(R.string.pref_brailleime_overlapping_chords));
        overlappingChordsPref.setChecked(BrailleUserPreferences.readOverlappingChords(getContext()));
        overlappingChordsPref.setOnPreferenceClickListener(
            preference -> {
              BrailleUserPreferences.writeOverlappingChords(
                  getContext(), ((SwitchPreferenceCompat) preference).isChecked());
              return true;
            });
      }

      {
        // Build cells one dot at a time preference.
        SwitchPreferenceCompat oneDotPref =
            findPreference(getString(R.string.pref_brailleime_one_dot_at_a_time));
        oneDotPref.setChecked(BrailleUserPreferences.readOneDotAtATime(getContext()));
        oneDotPref.setOnPreferenceClickListener(
            preference -> {
              BrailleUserPreferences.writeOneDotAtATime(
                  getContext(), ((SwitchPreferenceCompat) preference).isChecked());
              return true;
            });
      }

      {
        // Say "Submitting text" preference.
        SwitchPreferenceCompat speakSubmittingPref =
            findPreference(getString(R.string.pref_brailleime_speak_submitting));
        speakSubmittingPref.setChecked(BrailleUserPreferences.readSpeakSubmitting(getContext()));
        speakSubmittingPref.setOnPreferenceClickListener(
            preference -> {
              BrailleUserPreferences.writeSpeakSubmitting(
                  getContext(), ((SwitchPreferenceCompat) preference).isChecked());
              return true;
            });
      }

      {
        SwitchPreferenceCompat keepOpenAfterSendingPref =
            findPreference(getString(R.string.pref_brailleime_keep_open_after_sending));
        keepOpenAfterSendingPref.setChecked(
            BrailleUserPreferences.readKeepOpenAfterSending(getContext()));
        keepOpenAfterSendingPref.setOnPreferenceClickListener(
            preference -> {
              BrailleUserPreferences.writeKeepOpenAfterSending(
                  getContext(), ((SwitchPreferenceCompat) preference).isChecked());
              return true;
            });
      }

      {
        SwitchPreferenceCompat announceFieldSuggestionsPref =
            findPreference(getString(R.string.pref_brailleime_announce_field_suggestions));
        announceFieldSuggestionsPref.setChecked(
            BrailleUserPreferences.readAnnounceFieldSuggestions(getContext()));
        announceFieldSuggestionsPref.setOnPreferenceClickListener(
            preference -> {
              BrailleUserPreferences.writeAnnounceFieldSuggestions(
                  getContext(), ((SwitchPreferenceCompat) preference).isChecked());
              return true;
            });
      }

      {
        SwitchPreferenceCompat wordSuggestionsPref =
            findPreference(getString(R.string.pref_brailleime_word_suggestions));
        wordSuggestionsPref.setChecked(BrailleUserPreferences.readWordSuggestions(getContext()));
        wordSuggestionsPref.setOnPreferenceClickListener(
            preference -> {
              BrailleUserPreferences.writeWordSuggestions(
                  getContext(), ((SwitchPreferenceCompat) preference).isChecked());
              return true;
            });
      }

      {
        SwitchPreferenceCompat nextWordSuggestionsPref =
            findPreference(getString(R.string.pref_brailleime_next_word_suggestions));
        nextWordSuggestionsPref.setChecked(
            BrailleUserPreferences.readNextWordSuggestions(getContext()));
        nextWordSuggestionsPref.setOnPreferenceClickListener(
            preference -> {
              BrailleUserPreferences.writeNextWordSuggestions(
                  getContext(), ((SwitchPreferenceCompat) preference).isChecked());
              return true;
            });
      }

      {
        SwitchPreferenceCompat expandAbbreviationsPref =
            findPreference(getString(R.string.pref_brailleime_expand_abbreviations));
        expandAbbreviationsPref.setChecked(
            BrailleUserPreferences.readExpandAbbreviations(getContext()));
        expandAbbreviationsPref.setOnPreferenceClickListener(
            preference -> {
              BrailleUserPreferences.writeExpandAbbreviations(
                  getContext(), ((SwitchPreferenceCompat) preference).isChecked());
              return true;
            });
        // The Abbreviations list of the SandFly keyboard, a screen of SandFly's settings.
        Preference abbreviationsPref =
            findPreference(getString(R.string.pref_brailleime_abbreviations));
        abbreviationsPref.setIntent(
            new Intent()
                .setClassName(getContext(), SANDFLY_SETTINGS_ACTIVITY)
                .putExtra(PreferencesActivity.FRAGMENT_NAME, ABBREVIATIONS_FRAGMENT));
      }

      {
        SwitchPreferenceCompat returnToPreviousKeyboardPref =
            findPreference(getString(R.string.pref_brailleime_return_to_previous_keyboard));
        returnToPreviousKeyboardPref.setChecked(
            BrailleUserPreferences.readReturnToPreviousKeyboard(getContext()));
        returnToPreviousKeyboardPref.setOnPreferenceClickListener(
            preference -> {
              BrailleUserPreferences.writeReturnToPreviousKeyboard(
                  getContext(), ((SwitchPreferenceCompat) preference).isChecked());
              return true;
            });
      }

      {
        // Capitalize sentences preference.
        SwitchPreferenceCompat capitalizeSentencesPref =
            findPreference(getString(R.string.pref_brailleime_capitalize_sentences));
        capitalizeSentencesPref.setChecked(
            BrailleUserPreferences.readCapitalizeSentences(getContext()));
        capitalizeSentencesPref.setOnPreferenceClickListener(
            preference -> {
              BrailleUserPreferences.writeCapitalizeSentences(
                  getContext(), ((SwitchPreferenceCompat) preference).isChecked());
              return true;
            });
      }

      {
        // Swap top and bottom dots preference.
        SwitchPreferenceCompat flipDotsVerticallyPref =
            findPreference(getString(R.string.pref_brailleime_flip_dots_vertically));
        flipDotsVerticallyPref.setChecked(
            BrailleUserPreferences.readFlipDotsVertically(getContext()));
        flipDotsVerticallyPref.setOnPreferenceClickListener(
            preference -> {
              BrailleUserPreferences.writeFlipDotsVertically(
                  getContext(), ((SwitchPreferenceCompat) preference).isChecked());
              return true;
            });
      }

      {
        // Tablet held up faces away preference.
        SwitchPreferenceCompat tabletHeldUpFacesAwayPref =
            findPreference(getString(R.string.pref_brailleime_tablet_held_up_faces_away));
        tabletHeldUpFacesAwayPref.setChecked(
            BrailleUserPreferences.readTabletHeldUpFacesAway(getContext()));
        tabletHeldUpFacesAwayPref.setOnPreferenceClickListener(
            preference -> {
              BrailleUserPreferences.writeTabletHeldUpFacesAway(
                  getContext(), ((SwitchPreferenceCompat) preference).isChecked());
              return true;
            });
      }

      {
        // Layout settings preference.
        ListPreference layoutModePref =
            findPreference(getString(R.string.pref_brailleime_layout_mode));
        if (layoutModePref != null) {
          layoutModePref.setEntryValues(
              stream(TouchDots.values()).map(Enum::name).toArray(CharSequence[]::new));
          layoutModePref.setEntries(
              stream(TouchDots.values())
                  .map(value -> value.getLayoutDescription(getResources()))
                  .toArray(CharSequence[]::new));
          layoutModePref.setValue(BrailleUserPreferences.readLayoutMode(getContext()).name());
          layoutModePref.setSummaryProvider(
              preference ->
                  BrailleUserPreferences.readLayoutMode(getContext())
                      .getLayoutName(getResources()));
          layoutModePref.setOnPreferenceChangeListener(
              (preference, newValue) -> {
                BrailleUserPreferences.writeLayoutMode(
                    getContext(), TouchDots.valueOf(newValue.toString()));
                return true;
              });
        }
      }

      configureOrientationLockPref(
          R.string.pref_brailleime_orientation_lock_screen_away_setting, /* tabletop= */ false);
      configureOrientationLockPref(
          R.string.pref_brailleime_orientation_lock_tabletop_setting, /* tabletop= */ true);

      configureIgnoredEdgePref(R.string.pref_brailleime_ignored_edge_top);
      configureIgnoredEdgePref(R.string.pref_brailleime_ignored_edge_bottom);
      configureIgnoredEdgePref(R.string.pref_brailleime_ignored_edge_left);
      configureIgnoredEdgePref(R.string.pref_brailleime_ignored_edge_right);

      configureDotHoldDelayPref();
      configureSwipePrefs();

      // Preferred braille grade
      updateBrailleGradeSummary();
    }

    /**
     * Sets up the orientation lock of a mode for this screen size: the lock that Lock or unlock
     * orientation sets on the keyboard, so a foldable has one folded and one unfolded.
     */
    private void configureOrientationLockPref(int keyId, boolean tabletop) {
      ListPreference pref = findPreference(getString(keyId));
      if (pref == null) {
        return;
      }
      Context context = getContext();
      boolean phone = BrailleUtils.isPhoneSizedDevice(getResources());
      boolean portraitNatural = Utils.isDeviceDefaultPortrait(context);
      int[] choices = DotsOrientation.lockChoices(phone);
      CharSequence[] values = new CharSequence[choices.length];
      CharSequence[] entries = new CharSequence[choices.length];
      for (int i = 0; i < choices.length; i++) {
        values[i] = String.valueOf(choices[i]);
        entries[i] = orientationLockName(choices[i], phone, tabletop, portraitNatural);
      }
      pref.setEntryValues(values);
      pref.setEntries(entries);
      String value =
          String.valueOf(BrailleUserPreferences.readOrientationLock(context, !phone, tabletop));
      pref.setValue(
          pref.findIndexOfValue(value) < 0 ? String.valueOf(DotsOrientation.UNLOCKED) : value);
      pref.setSummaryProvider(preference -> ((ListPreference) preference).getEntry());
      pref.setOnPreferenceChangeListener(
          (preference, newValue) -> {
            BrailleUserPreferences.writeOrientationLock(
                context, !phone, tabletop, Integer.parseInt(newValue.toString()));
            return true;
          });
    }

    /** Sets up the width of an ignored edge of the keyboard, stored in millimeters, shown in cm. */
    private void configureIgnoredEdgePref(int keyId) {
      ListPreference pref = findPreference(getString(keyId));
      if (pref == null) {
        return;
      }
      NumberFormat centimeters = NumberFormat.getNumberInstance();
      centimeters.setMaximumFractionDigits(1);
      CharSequence[] values = new CharSequence[IGNORED_EDGE_CHOICES_MM.length];
      CharSequence[] entries = new CharSequence[IGNORED_EDGE_CHOICES_MM.length];
      for (int i = 0; i < IGNORED_EDGE_CHOICES_MM.length; i++) {
        int mm = IGNORED_EDGE_CHOICES_MM[i];
        values[i] = String.valueOf(mm);
        entries[i] =
            mm == 0
                ? getString(R.string.value_ignored_edge_off)
                : getString(R.string.value_ignored_edge_cm, centimeters.format(mm / 10.0));
      }
      pref.setEntryValues(values);
      pref.setEntries(entries);
      if (pref.findIndexOfValue(pref.getValue()) < 0) {
        pref.setValue("0");
      }
      pref.setSummaryProvider(preference -> ((ListPreference) preference).getEntry());
    }

    /** Sets up how long dots are held before they count as held dots, stored in milliseconds. */
    private void configureDotHoldDelayPref() {
      ListPreference pref = findPreference(getString(R.string.pref_brailleime_dot_hold_delay));
      if (pref == null) {
        return;
      }
      NumberFormat milliseconds = NumberFormat.getIntegerInstance();
      int[] choices = BrailleUserPreferences.DOT_HOLD_DELAY_CHOICES_MS;
      CharSequence[] values = new CharSequence[choices.length];
      CharSequence[] entries = new CharSequence[choices.length];
      for (int i = 0; i < choices.length; i++) {
        int ms = choices[i];
        values[i] = String.valueOf(ms);
        entries[i] =
            ms == 0
                ? getString(
                    R.string.value_dot_hold_delay_system,
                    milliseconds.format(ViewConfiguration.getLongPressTimeout()))
                : getString(R.string.value_dot_hold_delay_ms, milliseconds.format(ms));
      }
      pref.setEntryValues(values);
      pref.setEntries(entries);
      if (pref.findIndexOfValue(pref.getValue()) < 0) {
        pref.setValue("0");
      }
      pref.setSummaryProvider(preference -> ((ListPreference) preference).getEntry());
    }

    /**
     * Sets up Minimum swipe distance, stored in millimeters, and Swipe sensitivity, stored as a
     * number from 1 to 9.
     */
    private void configureSwipePrefs() {
      NumberFormat numbers = NumberFormat.getIntegerInstance();
      ListPreference distance = findPreference(getString(R.string.pref_brailleime_swipe_min_distance));
      if (distance != null) {
        int[] choices = BrailleUserPreferences.SWIPE_MIN_DISTANCE_CHOICES_MM;
        CharSequence[] values = new CharSequence[choices.length];
        CharSequence[] entries = new CharSequence[choices.length];
        for (int i = 0; i < choices.length; i++) {
          int mm = choices[i];
          values[i] = String.valueOf(mm);
          entries[i] =
              getString(
                  mm == BrailleUserPreferences.SWIPE_MIN_DISTANCE_DEFAULT_MM
                      ? R.string.value_swipe_min_distance_mm_default
                      : R.string.value_swipe_min_distance_mm,
                  numbers.format(mm));
        }
        setChoices(
            distance,
            values,
            entries,
            String.valueOf(BrailleUserPreferences.readSwipeMinDistanceMm(getContext())));
      }
      ListPreference sensitivity =
          findPreference(getString(R.string.pref_brailleime_swipe_sensitivity));
      if (sensitivity != null) {
        int count =
            BrailleUserPreferences.SWIPE_SENSITIVITY_MAX
                - BrailleUserPreferences.SWIPE_SENSITIVITY_MIN
                + 1;
        CharSequence[] values = new CharSequence[count];
        CharSequence[] entries = new CharSequence[count];
        for (int i = 0; i < count; i++) {
          int level = BrailleUserPreferences.SWIPE_SENSITIVITY_MIN + i;
          values[i] = String.valueOf(level);
          entries[i] =
              level == BrailleUserPreferences.SWIPE_SENSITIVITY_DEFAULT
                  ? getString(R.string.value_swipe_sensitivity_default, numbers.format(level))
                  : numbers.format(level);
        }
        setChoices(
            sensitivity,
            values,
            entries,
            String.valueOf(BrailleUserPreferences.readSwipeSensitivity(getContext())));
      }
    }

    /**
     * Gives {@code pref} its choices, and the value in effect, {@code inEffect}, when the stored
     * value isn't one of them.
     */
    private static void setChoices(
        ListPreference pref, CharSequence[] values, CharSequence[] entries, String inEffect) {
      pref.setEntryValues(values);
      pref.setEntries(entries);
      if (pref.findIndexOfValue(pref.getValue()) < 0) {
        pref.setValue(inEffect);
      }
      pref.setSummaryProvider(preference -> ((ListPreference) preference).getEntry());
    }

    private String orientationLockName(
        int lock, boolean phone, boolean tabletop, boolean portraitNatural) {
      if (lock == DotsOrientation.UNLOCKED) {
        return getString(R.string.orientation_lock_unlocked);
      }
      PortPosition position =
          DotsOrientation.lockPortPosition(lock, phone, tabletop, portraitNatural);
      if (position == null) {
        return getString(R.string.orientation_lock_rotation, lock * 90);
      }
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

    private void showSwitchInputCodeGestureTipDialog() {
      BraillePreferenceUtils.createDontShowAgainDialog(
              getContext(),
              getString(R.string.switch_input_code_gesture_tip_dialog_title),
              getString(R.string.switch_input_code_gesture_tip_dialog_message),
              (Context context, Boolean checked) ->
                  BrailleUserPreferences.writeShowSwitchBrailleKeyboardInputCodeGestureTip(
                      context, !checked))
          .show();
    }

    private void updateBrailleGradeSummary() {
      brailleGradePreference.setSummary(
          getString(
              BrailleUserPreferences.readContractedMode(getContext())
                  ? R.string.bd_preference_braille_contracted
                  : R.string.bd_preference_braille_uncontracted));
    }

    private final OnSharedPreferenceChangeListener onSharedPreferenceChangeListener =
        new OnSharedPreferenceChangeListener() {
          @Override
          public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
            if (key.equals(getString(R.string.pref_braille_contracted_mode))) {
              updateBrailleGradeSummary();
            }
          }
        };
  }

  private void showTurnOnKeyboardDialog() {
    AlertDialog.Builder builder = MaterialComponentUtils.alertDialogBuilder(this);
    builder.setTitle(
        BrailleCommonUtils.isBrailleKeyboardEnabled(this)
            ? getString(R.string.how_to_use_braille_keyboard)
            : getString(R.string.set_up_braille_keyboard));
    if (BrailleCommonUtils.isBrailleKeyboardEnabled(this)) {
      builder
          .setMessage(getDialogMessageForImeEnabled())
          .setPositiveButton(android.R.string.ok, null);
    } else {
      builder
          .setMessage(getDialogMessageForImeDisabled())
          .setPositiveButton(
              getString(
                  supportEnableIme()
                      ? R.string.use_brailleime_pref_button_case_ime_disabled_turn_on
                      : R.string.use_brailleime_pref_button_case_ime_disabled_settings),
              (dialogInterface, i) -> {
                Utils.setComponentEnabled(this, Constants.BRAILLE_KEYBOARD, true);
                if (supportEnableIme() && sandFlyForBrailleIme.setInputMethodEnabled()) {
                  ((BrailleImePrefFragment) getSupportFragmentManager().findFragmentByTag(TAG))
                      .configurePrefs();
                  return;
                }
                startActivityForResult(
                    new Intent(ACTION_INPUT_METHOD_SETTINGS), REQUEST_CODE_IME_SETTINGS);
              })
          .setNegativeButton(
              android.R.string.cancel, (dialogInterface, i) -> dialogInterface.dismiss());
    }
    AlertDialog dialog = builder.create();
    if (!BrailleCommonUtils.isBrailleKeyboardEnabled(this) && supportEnableIme()) {
      dialog.setOnShowListener(
          dialogInterface ->
              dialog
                  .getButton(AlertDialog.BUTTON_POSITIVE)
                  .setContentDescription(
                      getString(
                          R.string
                              .use_brailleime_pref_button_case_ime_disabled_turn_on_announcement)));
    }
    dialog.show();

    // Set movement method to url link.
    View message = dialog.findViewById(android.R.id.message);
    if (message instanceof TextView) {
      ((TextView) message).setMovementMethod(LinkMovementMethod.getInstance());
    }
  }

  private boolean supportEnableIme() {
    return FeatureSupport.supportEnableDisableIme()
        && sandFlyForBrailleIme != null
        && sandFlyForBrailleIme.getServiceStatus() != ServiceStatus.OFF;
  }

  @VisibleForTesting
  Spanned getDialogMessageForImeEnabled() {
    String gboardName = getString(R.string.gboard_name);
    String gboardMessage =
        getString(R.string.use_brailleime_pref_dialog_case_ime_enabled_gboard, gboardName);
    StringBuilder message = new StringBuilder();
    message.append(
        getString(
            R.string.use_brailleime_pref_dialog_case_ime_enabled,
            KEYBOARD_ICON_TOKEN,
            getString(R.string.braille_ime_service_name)));
    if (PackageManagerUtils.hasGmsCorePackage(this)) {
      message.append("\n\n").append(gboardMessage);
    }

    SpannableString spannableMessageString = SpannableString.valueOf(message);
    spannableMessageString = replaceKeyboardIconTokenToIconDrawable(spannableMessageString);
    if (SettingsUtils.allowLinksOutOfSettings(this)) {
      insertHyperLinkToSubString(spannableMessageString, gboardName);
    }

    return spannableMessageString;
  }

  @VisibleForTesting
  Spanned getDialogMessageForImeDisabled() {
    String gboardName = getString(R.string.gboard_name);
    String gboardMessage =
        getString(
            supportEnableIme()
                ? R.string.use_brailleime_pref_dialog_case_ime_disabled_turn_on_gboard
                : R.string.use_brailleime_pref_dialog_case_ime_enabled_gboard,
            gboardName);
    StringBuilder message = new StringBuilder();
    message.append(
        this.getString(
            /* resId= */ supportEnableIme()
                ? R.string.use_brailleime_pref_dialog_case_ime_disabled_turn_on
                : R.string.use_brailleime_pref_dialog_case_ime_disabled_settings,
            getString(R.string.braille_ime_service_name),
            KEYBOARD_ICON_TOKEN));
    if (PackageManagerUtils.hasGmsCorePackage(this)) {
      message.append("\n\n").append(gboardMessage);
    }

    SpannableString spannableMessageString = SpannableString.valueOf(message);
    spannableMessageString = replaceKeyboardIconTokenToIconDrawable(spannableMessageString);
    if (SettingsUtils.allowLinksOutOfSettings(this)) {
      insertHyperLinkToSubString(spannableMessageString, gboardName);
    }
    return spannableMessageString;
  }

  private SpannableString replaceKeyboardIconTokenToIconDrawable(SpannableString spannableString) {
    return Utils.formatSubstringAsDrawable(
        spannableString,
        KEYBOARD_ICON_TOKEN,
        getDrawable(R.drawable.quantum_ic_keyboard_grey600_24));
  }

  private static void insertHyperLinkToSubString(
      SpannableString spannableString, String subString) {
    Utils.formatSubstringAsUrl(
        spannableString,
        subString,
        "http://play.google.com/store/apps/details?id=" + Constants.GBOARD_PACKAGE_NAME);
  }

  private final ContentObserver imeSettingsContentObserver =
      new ContentObserver(new Handler()) {
        @Override
        public boolean deliverSelfNotifications() {
          return false;
        }

        @Override
        public void onChange(boolean selfChange) {
          this.onChange(selfChange, null);
        }

        @Override
        public void onChange(boolean selfChange, Uri uri) {
          if (BrailleCommonUtils.isBrailleKeyboardEnabled(BrailleImePreferencesActivity.this)) {
            finishActivity(REQUEST_CODE_IME_SETTINGS);
          }
        }
      };
}
