/*
 * Copyright 2026 SandFly contributors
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

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.text.format.Formatter;
import android.widget.Toast;
import androidx.preference.MultiSelectListPreference;
import androidx.preference.Preference;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeypadKeys;
import io.github.aaron_gh.sandfly.screenreader.keyboard.SandFlyKeyboardHost;
import io.github.aaron_gh.sandfly.screenreader.keyboard.SpeakPasswordSetting;
import io.github.aaron_gh.sandfly.screenreader.keyboard.SpellDictionaries;
import io.github.aaron_gh.sandfly.screenreader.keyboard.SpellingSettings;
import io.github.aaron_gh.sandfly.screenreader.keyboard.words.WordLanguage;
import io.github.aaron_gh.sandfly.screenreader.preference.base.TypingMethodPrefFragment.TypingMethodPref;
import io.github.aaron_gh.sandfly.screenreader.selector.TypingMethodControl;
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuGrants;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.PreferenceSettingsUtils;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.material.A11yAlertDialogWrapper;
import io.github.aaron_gh.sandfly.utils.monitor.InputDeviceMonitor;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;

/** Typing: the on-screen keyboard, keyboard echo, dictation and other ways to type. */
public class TypingFragment extends SandFlyLatencyReductionPreferenceFragment {

  /** Updates the dictionary items when a download ends. */
  private final Function2<WordLanguage, Boolean, Unit> dictionaryListener =
      (language, succeeded) -> {
        updateSpellingPreferences();
        return Unit.INSTANCE;
      };

  /** Updates the spell checker items when their settings change. */
  private final SharedPreferences.OnSharedPreferenceChangeListener spellingSettingsListener =
      (prefs, key) -> updateSpellingPreferences();

  public TypingFragment() {
    super(R.xml.typing_preferences, R.string.title_pref_typing);
  }

  @Override
  public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    super.onCreatePreferences(savedInstanceState, rootKey);
    MultiSelectListPreference typingMethods =
        (MultiSelectListPreference) findPreferenceByResId(R.string.pref_typing_methods_listed_key);
    if (typingMethods != null) {
      List<TypingMethodPref> supported = TypingMethodControl.supported(getResources());
      CharSequence[] entries = new CharSequence[supported.size()];
      CharSequence[] values = new CharSequence[supported.size()];
      for (int i = 0; i < supported.size(); i++) {
        entries[i] = getString(supported.get(i).getTitleId());
        values[i] = String.valueOf(supported.get(i).getMethod());
      }
      typingMethods.setEntries(entries);
      typingMethods.setEntryValues(values);
    }
    Preference deleteLearned =
        findPreferenceByResId(R.string.pref_sandfly_keyboard_delete_learned_words_key);
    if (deleteLearned != null) {
      deleteLearned.setOnPreferenceClickListener(
          preference -> {
            confirmDeleteLearnedWords();
            return true;
          });
    }
    Preference download =
        findPreferenceByResId(R.string.pref_sandfly_keyboard_download_dictionary_key);
    if (download != null) {
      download.setOnPreferenceClickListener(
          preference -> {
            confirmDownload();
            return true;
          });
    }
    Preference delete = findPreferenceByResId(R.string.pref_sandfly_keyboard_delete_dictionary_key);
    if (delete != null) {
      delete.setOnPreferenceClickListener(
          preference -> {
            Context context = getContext();
            WordLanguage language = spellLanguage();
            if (context != null && language != null) {
              SpellDictionaries.delete(context, language);
              Toast.makeText(
                      context, R.string.sandfly_keyboard_dictionary_deleted, Toast.LENGTH_SHORT)
                  .show();
              updateSpellingPreferences();
            }
            return true;
          });
    }
  }

  @Override
  public void onResume() {
    super.onResume();
    updatePhysicalKeyboardPreference();
    updateSpeakPasswordKeysPreference();
    SpellDictionaries.addListener(dictionaryListener);
    Context context = getContext();
    if (context != null) {
      SharedPreferencesUtils.getSharedPreferences(context)
          .registerOnSharedPreferenceChangeListener(spellingSettingsListener);
    }
    updateSpellingPreferences();
  }

  @Override
  public void onPause() {
    SpellDictionaries.removeListener(dictionaryListener);
    Context context = getContext();
    if (context != null) {
      SharedPreferencesUtils.getSharedPreferences(context)
          .unregisterOnSharedPreferenceChangeListener(spellingSettingsListener);
    }
    super.onPause();
  }

  /** The spell checker language, or null if none has a word list. */
  private WordLanguage spellLanguage() {
    Context context = getContext();
    if (context == null) {
      return null;
    }
    return SpellingSettings.language(context, SharedPreferencesUtils.getSharedPreferences(context));
  }

  /** Asks before deleting the learned words of every language. */
  private void confirmDeleteLearnedWords() {
    Context context = getContext();
    if (context == null) {
      return;
    }
    A11yAlertDialogWrapper.materialDialogBuilder(context, getChildFragmentManager())
        .setTitle(R.string.sandfly_keyboard_delete_learned_words_confirm)
        .setPositiveButton(
            R.string.confirm_delete,
            (dialog, which) -> {
              SandFlyKeyboardHost.deleteLearnedWords(context);
              Toast.makeText(
                      context, R.string.sandfly_keyboard_learned_words_deleted, Toast.LENGTH_SHORT)
                  .show();
            })
        .setNegativeButton(android.R.string.cancel, null)
        .create()
        .show();
  }

  /** Asks to download the dictionary of the spell checker language, with its size. */
  private void confirmDownload() {
    Context context = getContext();
    WordLanguage language = spellLanguage();
    if (context == null || language == null) {
      return;
    }
    String size = Formatter.formatShortFileSize(context, SpellDictionaries.sizeBytes(language));
    A11yAlertDialogWrapper.materialDialogBuilder(context, getChildFragmentManager())
        .setTitle(R.string.title_pref_sandfly_keyboard_download_dictionary)
        .setMessage(
            getString(
                R.string.sandfly_keyboard_download_dictionary_message,
                language.getDisplayName(),
                size))
        .setPositiveButton(
            R.string.confirm_download_positive_button_text,
            (dialog, which) -> {
              SpellDictionaries.startDownload(context, language);
              updateSpellingPreferences();
            })
        .setNegativeButton(android.R.string.cancel, null)
        .create()
        .show();
  }

  /**
   * Shows Spell checker language unless the spell checker is off, and Download dictionary or Delete
   * dictionary while the downloaded dictionary is chosen.
   */
  private void updateSpellingPreferences() {
    Context context = getContext();
    if (context == null) {
      return;
    }
    Preference category = findPreference("pref_typing_category_spelling");
    if (category != null) {
      // Proofreading, handwriting and the SandFly keyboard's spelling need the phone build.
      category.setVisible(!FormFactorUtils.isAndroidWear() && !FormFactorUtils.isAndroidTv());
    }
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(context);
    SpellingSettings.Checker checker = SpellingSettings.checker(context, prefs);
    WordLanguage language = SpellingSettings.language(context, prefs);
    boolean dictionary = checker == SpellingSettings.Checker.DICTIONARY && language != null;
    boolean downloaded = dictionary && SpellDictionaries.isComplete(context, language);
    boolean downloading = dictionary && SpellDictionaries.isDownloading(language);
    Preference spellLanguage =
        findPreferenceByResId(R.string.pref_sandfly_keyboard_spell_language_key);
    if (spellLanguage != null) {
      spellLanguage.setVisible(checker != SpellingSettings.Checker.OFF);
    }
    Preference download =
        findPreferenceByResId(R.string.pref_sandfly_keyboard_download_dictionary_key);
    if (download != null) {
      download.setVisible(dictionary && !downloaded);
      download.setEnabled(!downloading);
      download.setTitle(
          downloading
              ? R.string.title_pref_sandfly_keyboard_downloading_dictionary
              : R.string.title_pref_sandfly_keyboard_download_dictionary);
    }
    Preference delete = findPreferenceByResId(R.string.pref_sandfly_keyboard_delete_dictionary_key);
    if (delete != null) {
      delete.setVisible(downloaded);
    }
  }

  /**
   * Speak password keys without headphones shows Android's secure setting speak_password, and
   * turning it on or off writes 1 or 0. Without WRITE_SECURE_SETTINGS, the summary has the adb
   * command, which the actions menu copies, and the switch is disabled unless Shizuku is running,
   * which grants the permission when the switch is changed.
   */
  private void updateSpeakPasswordKeysPreference() {
    Context context = getContext();
    Preference preference = findPreferenceByResId(R.string.pref_speak_password_keys_key);
    if (context == null || !(preference instanceof CommandSwitchPreference)) {
      return;
    }
    CommandSwitchPreference pref = (CommandSwitchPreference) preference;
    boolean canChange = SpeakPasswordSetting.canChange(context);
    String command = SpeakPasswordSetting.grantCommand(context);
    pref.setChecked(SpeakPasswordSetting.isOn(context));
    pref.setEnabled(canChange || ShizukuGrants.INSTANCE.isReady());
    pref.setCommand(canChange ? null : command);
    pref.setSummary(
        canChange ? null : getString(R.string.summary_pref_speakerphone_needs_permission, command));
    Context appContext = context.getApplicationContext();
    pref.setOnToggle(
        (checked, done) ->
            ShizukuGrants.INSTANCE.request(
                appContext,
                ShizukuGrants.Grant.WRITE_SECURE_SETTINGS,
                granted -> {
                  done.accept(granted && SpeakPasswordSetting.set(appContext, checked));
                  if (isAdded()) {
                    updateSpeakPasswordKeysPreference();
                  }
                  return Unit.INSTANCE;
                }));
  }

  /**
   * Shows the physical keyboard settings only while a keyboard is connected, and letter keys on
   * keypads only for keyboards whose letters carry numbers.
   */
  private void updatePhysicalKeyboardPreference() {
    Context context = getContext();
    Preference preference = findPreferenceByResId(R.string.pref_physical_keyboard_key);
    if (context == null || preference == null) {
      return;
    }
    boolean connected = new InputDeviceMonitor(context).hasPhysicalKeyboard();
    Preference category = findPreference("pref_typing_category_physical_keyboard");
    if (category != null) {
      category.setVisible(connected);
    }
    Preference keypadKeys = findPreferenceByResId(R.string.pref_keypad_letter_keys_key);
    if (keypadKeys != null) {
      keypadKeys.setVisible(KeypadKeys.isAvailable());
    }
    if (connected) {
      Intent intent = new Intent(Settings.ACTION_HARD_KEYBOARD_SETTINGS);
      intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
      if (PreferenceSettingsUtils.canHandleIntent(context, intent)) {
        preference.setIntent(intent);
      }
    }
    preference.setVisible(connected);
  }
}
