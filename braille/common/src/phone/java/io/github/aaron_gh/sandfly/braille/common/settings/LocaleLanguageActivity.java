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

package io.github.aaron_gh.sandfly.braille.common.settings;

import static io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences.BRAILLE_SHARED_PREFS_FILENAME;

import android.content.Context;
import android.os.Bundle;
import androidx.preference.CheckBoxPreference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import io.github.aaron_gh.sandfly.braille.common.BrailleStringUtils;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.braille.common.R;
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages;
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages.Code;
import io.github.aaron_gh.sandfly.utils.PreferenceSettingsUtils;
import io.github.aaron_gh.sandfly.utils.preference.PreferencesActivity;
import java.text.Collator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Preferred language pick up activity based on specific locale. */
public class LocaleLanguageActivity extends PreferencesActivity {
  private static final String TAG = "PreferredLocaleLanguageActivity";

  public static final String LOCALE_KEY = "locale";

  /** Whether the activity lists the imported tables rather than the tables of a language. */
  public static final String IMPORTED_KEY = "imported";

  private Locale locale;
  private boolean imported;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setTitle(imported ? getString(R.string.braille_imported_tables_title) : title(this, locale));
  }

  /**
   * The name of the group of tables in {@code locale}: its language, or, for tables of no language,
   * Unicode braille.
   */
  static CharSequence title(Context context, Locale locale) {
    if (locale.getLanguage().isEmpty()) {
      return context.getString(R.string.code_user_facing_name_unicode_braille);
    }
    return BrailleStringUtils.toCharacterTitleCase(locale.getDisplayLanguage());
  }

  @Override
  protected PreferenceFragmentCompat createPreferenceFragment() {
    imported = getIntent().getBooleanExtra(IMPORTED_KEY, false);
    String tag = getIntent().getStringExtra(LOCALE_KEY);
    locale = tag == null ? BrailleLanguages.LOCALE_NONE : Locale.forLanguageTag(tag);
    PreferredLocaleLanguageFragment fragment = new PreferredLocaleLanguageFragment();
    fragment.setLocale(locale, imported);
    return fragment;
  }

  @Override
  protected String getFragmentTag() {
    return TAG;
  }

  /** Preferred language pick up fragment based on specific locale. */
    public static class PreferredLocaleLanguageFragment extends PreferenceFragmentCompat {

    private PreferenceCategory languages;
    private Locale locale;
    private boolean imported;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
      getPreferenceManager().setSharedPreferencesName(BRAILLE_SHARED_PREFS_FILENAME);
      PreferenceSettingsUtils.addPreferencesFromResource(
          this, R.xml.braille_language_locale_preferences);

      languages =
          findPreference(getString(R.string.pref_braille_preferred_locale_languages_category_key));
      refresh();
    }

    private void setLocale(Locale locale, boolean imported) {
      this.locale = locale;
      this.imported = imported;
    }

    private void refresh() {
      languages.removeAll();
      List<Code> codes =
          BrailleLanguages.getAvailableCodes(getContext()).stream()
              .filter(
                  code ->
                      imported
                          ? code.isImported()
                          : !code.isImported()
                              && code.getLocale().getLanguage().equals(locale.getLanguage()))
              .distinct()
              .collect(Collectors.toList());
      final Collator collator = Collator.getInstance(Locale.getDefault());
      codes.sort(
          (code1, code2) ->
              collator.compare(
                  code1.getUserFacingName(getContext()), code2.getUserFacingName(getContext())));
      List<Code> preferredCodes = BrailleUserPreferences.readAvailablePreferredCodes(getContext());
      for (Code code : codes) {
        languages.addPreference(createPreference(code, preferredCodes));
      }
    }

    private CheckBoxPreference createPreference(Code code, List<Code> preferredCodes) {
      CheckBoxPreference preference = new CheckBoxPreference(getContext());
      preference.setTitle(code.getUserFacingName(getContext()));
      preference.setChecked(preferredCodes.contains(code));
      preference.setOnPreferenceClickListener(
          preference1 -> {
            boolean checked = ((CheckBoxPreference) preference1).isChecked();
            if (checked) {
              preferredCodes.add(code);
              BrailleUserPreferences.writePreferredCodes(getContext(), preferredCodes);
            } else {
              BrailleUserPreferences.removePreferredCode(getContext(), code);
            }
            return true;
          });
      return preference;
    }
  }
}
