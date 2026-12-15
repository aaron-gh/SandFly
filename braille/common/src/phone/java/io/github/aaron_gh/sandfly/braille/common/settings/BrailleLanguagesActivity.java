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
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceViewHolder;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.braille.common.R;
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages.Code;
import io.github.aaron_gh.sandfly.braille.translate.japanese.JapaneseDictionary;
import io.github.aaron_gh.sandfly.utils.PreferenceSettingsUtils;
import io.github.aaron_gh.sandfly.utils.preference.PreferencesActivity;
import java.util.ArrayList;
import java.util.List;

/** Picks up braille preferred languages activity. */
public class BrailleLanguagesActivity extends PreferencesActivity {
  private static final String TAG = "BrailleLanguageActivity";

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
  }

  @Override
  protected PreferenceFragmentCompat createPreferenceFragment() {
    return new BrailleLanguageFragment();
  }

  @Override
  protected String getFragmentTag() {
    return TAG;
  }

  /** Picks up preferred languages fragment. */
    public static class BrailleLanguageFragment extends PreferenceFragmentCompat {
    private static final String SANDFLY_SETTINGS_ACTIVITY =
        "io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity";
    private static final String IMPORTED_TABLES_FRAGMENT =
        "io.github.aaron_gh.sandfly.screenreader.braille.ImportedBrailleTablesFragment";

    private PreferenceCategory languagesPreferenceCategory;
    private final Runnable dictionaryChanged = this::refresh;

    @Override
    public void onCreatePreferences(Bundle bundle, String rootKey) {
      getPreferenceManager().setSharedPreferencesName(BRAILLE_SHARED_PREFS_FILENAME);
      PreferenceSettingsUtils.addPreferencesFromResource(this, R.xml.braille_languages_preferences);
      languagesPreferenceCategory =
          findPreference(getString(R.string.pref_braille_preferred_languages_category_key));
      Preference addLanguagePreference =
          findPreference(getString(R.string.pref_braille_add_language_preference_key));
      addLanguagePreference.setIntent(new Intent(getContext(), AddLanguageActivity.class));
      DrawableCompat.setTint(
          addLanguagePreference.getIcon(), getContext().getColor(R.color.settings_primary_text));
      // A screen of SandFly's settings.
      Preference importedTablesPreference =
          findPreference(getString(R.string.pref_braille_imported_tables_key));
      importedTablesPreference.setIntent(
          new Intent()
              .setClassName(getContext(), SANDFLY_SETTINGS_ACTIVITY)
              .putExtra(PreferencesActivity.FRAGMENT_NAME, IMPORTED_TABLES_FRAGMENT));

      refresh();
    }

    @Override
    public void onResume() {
      super.onResume();
      JapaneseDictionary.addListener(dictionaryChanged);
      refresh();
    }

    @Override
    public void onPause() {
      JapaneseDictionary.removeListener(dictionaryChanged);
      super.onPause();
    }

    private void refresh() {
      List<Code> codes = BrailleUserPreferences.readAvailablePreferredCodes(getContext());
      List<Preference> languagesCategoryList = getLanguagesCategoryList();
      for (int i = 0; i < codes.size(); i++) {
        if (i < languagesCategoryList.size()) {
          if (!codes.get(i).name().equals(languagesCategoryList.get(i).getKey())) {
            updateLanguagePreference(languagesPreferenceCategory.getPreference(i), codes.get(i));
          }
        } else {
          languagesPreferenceCategory.addPreference(createLanguagePreference(codes.get(i)));
        }
      }
      for (int i = languagesPreferenceCategory.getPreferenceCount() - 1; i >= codes.size(); i--) {
        languagesPreferenceCategory.removePreference(languagesPreferenceCategory.getPreference(i));
      }
      Preference japanese = languagesPreferenceCategory.findPreference(Code.JAPANESE_KANA.name());
      if (japanese != null) {
        showDictionary(japanese);
      }
    }

    /** Shows the state of the dictionary that Japanese braille needs; a click downloads it. */
    private void showDictionary(Preference preference) {
      JapaneseDictionary.State state = JapaneseDictionary.state(getContext());
      if (state == JapaneseDictionary.State.MISSING) {
        JapaneseDictionary.download(getContext(), /* retryNow= */ false);
        state = JapaneseDictionary.state(getContext());
      }
      preference.setSummary(
          switch (state) {
            case MISSING -> getString(R.string.japanese_dictionary_missing);
            case DOWNLOADING -> getString(R.string.japanese_dictionary_downloading);
            case FAILED -> getString(R.string.japanese_dictionary_failed);
            case READY -> null;
          });
      boolean retry =
          state == JapaneseDictionary.State.MISSING || state == JapaneseDictionary.State.FAILED;
      preference.setSelectable(retry);
      preference.setOnPreferenceClickListener(
          retry
              ? p -> {
                JapaneseDictionary.download(getContext(), /* retryNow= */ true);
                return true;
              }
              : null);
    }

    private Preference createLanguagePreference(Code code) {
      Preference preference = new LanguagePreference(getContext());
      preference.setTitle(code.getUserFacingName(getContext()));
      preference.setKey(code.name());
      return preference;
    }

    private void updateLanguagePreference(Preference preference, Code code) {
      preference.setTitle(code.getUserFacingName(getContext()));
      preference.setKey(code.name());
      preference.setSummary(null);
      preference.setSelectable(false);
      preference.setOnPreferenceClickListener(null);
    }

    private List<Preference> getLanguagesCategoryList() {
      List<Preference> preferences = new ArrayList<>();
      for (int i = 0; i < languagesPreferenceCategory.getPreferenceCount(); i++) {
        preferences.add(languagesPreferenceCategory.getPreference(i));
      }
      return preferences;
    }

    private static class LanguagePreference extends Preference {

      public LanguagePreference(Context context) {
        super(context);
        // Prevent triggered by clicking preference.
        setSelectable(false);
        setWidgetLayoutResource(R.layout.image_preference);
      }

      @Override
      public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        ImageButton removeButton = (ImageButton) holder.findViewById(R.id.remove_button);
        DrawableCompat.setTint(
            removeButton.getDrawable(), getContext().getColor(R.color.settings_primary_text));
        removeButton.setContentDescription(
            getContext()
                .getString(R.string.remove_language_button_content_description, getTitle()));
        removeButton.setOnClickListener(
            v -> {
              BrailleUserPreferences.removePreferredCode(getContext(), Code.valueOf(getKey()));
              this.getParent().removePreference(this);
            });
      }
    }
  }
}
