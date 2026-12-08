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
import android.os.Bundle;
import androidx.annotation.StringRes;
import androidx.preference.ListPreference;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.utils.output.BeforeUnlockSpeech;
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech;
import java.text.NumberFormat;
import java.util.List;

/**
 * The speech engine, rate, pitch and volume used after the device starts, until the user unlocks
 * it for the first time. Each list starts with the setting on the Speech screen.
 */
public class BeforeUnlockSpeechFragment extends SandFlyBaseFragment {

  public BeforeUnlockSpeechFragment() {
    super(R.xml.before_unlock_speech_preferences);
  }

  @Override
  public CharSequence getTitle() {
    return getText(R.string.title_pref_before_unlock_speech);
  }

  @Override
  public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    super.onCreatePreferences(savedInstanceState, rootKey);
    setUpEngine();
    setUpPercents(
        BeforeUnlockSpeech.PREF_RATE, R.string.title_pref_sandfly_speech_rate, BeforeUnlockSpeech.RATES);
    setUpPercents(
        BeforeUnlockSpeech.PREF_PITCH, R.string.title_pref_speech_pitch, BeforeUnlockSpeech.PITCHES);
    setUpPercents(
        BeforeUnlockSpeech.PREF_VOLUME, R.string.title_pref_speech_volume, BeforeUnlockSpeech.VOLUMES);
  }

  /** Lists the engines that can run before the first unlock. */
  private void setUpEngine() {
    if (!(findPreference(BeforeUnlockSpeech.PREF_ENGINE) instanceof ListPreference list)) {
      return;
    }
    Context context = requireContext();
    List<String> engines =
        FailoverTextToSpeech.getDirectBootAwareTtsEngines(context.getPackageManager());
    CharSequence[] entries = new CharSequence[engines.size() + 1];
    CharSequence[] values = new CharSequence[engines.size() + 1];
    entries[0] = getString(R.string.value_same_as_setting, getString(R.string.title_pref_tts_engine));
    values[0] = "";
    for (int i = 0; i < engines.size(); i++) {
      entries[i + 1] = FailoverTextToSpeech.getEngineDisplayName(context, engines.get(i));
      values[i + 1] = engines.get(i);
    }
    list.setEntries(entries);
    list.setEntryValues(values);
    // An engine that was chosen and has since been removed isn't used, so the usual one is shown.
    list.setSummaryProvider(
        preference -> {
          CharSequence entry = ((ListPreference) preference).getEntry();
          return (entry == null) ? entries[0] : entry;
        });
  }

  /** Lists {@code percents}, after the choice of the setting named {@code titleResId}. */
  private void setUpPercents(String key, @StringRes int titleResId, int[] percents) {
    if (!(findPreference(key) instanceof ListPreference list)) {
      return;
    }
    NumberFormat percent = NumberFormat.getPercentInstance();
    CharSequence[] entries = new CharSequence[percents.length + 1];
    CharSequence[] values = new CharSequence[percents.length + 1];
    entries[0] = getString(R.string.value_same_as_setting, getString(titleResId));
    values[0] = "";
    for (int i = 0; i < percents.length; i++) {
      entries[i + 1] = percent.format(percents[i] / 100.0);
      values[i + 1] = Integer.toString(percents[i]);
    }
    list.setEntries(entries);
    list.setEntryValues(values);
    String value = list.getValue();
    if (value == null || list.findIndexOfValue(value) < 0) {
      list.setValue("");
    }
  }
}
