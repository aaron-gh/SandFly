/*
 * Copyright 2026 Backtalk contributors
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

import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.os.Bundle;
import androidx.preference.TwoStatePreference;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.TextInsideItemsSetting;
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController;
import io.github.aaron_gh.sandfly.utils.PreferenceSettingsUtils;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;

/** Settings for where focus goes as the user moves through the screen. */
public class NavigationPrefFragment extends SandFlyBaseFragment {

  /** Shows Wrap around in reading controls following Wrap around while it isn't set. */
  private final OnSharedPreferenceChangeListener wrapListener =
      (prefs, key) -> {
        if (getString(R.string.pref_wrap_around_key).equals(key)) {
          showReadingControlsWrap(prefs);
        }
      };

  public NavigationPrefFragment() {
    super(R.xml.navigation_preferences);
  }

  @Override
  public CharSequence getTitle() {
    return getText(R.string.title_pref_navigation);
  }

  @Override
  public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    // Before the list shows its value, as when SandFly hasn't run since the switch it replaced.
    TextInsideItemsSetting.migrate(SharedPreferencesUtils.getSharedPreferences(getContext()));
    super.onCreatePreferences(savedInstanceState, rootKey);
    if (!FeatureFlagReader.enableSmartBrowseMode(getContext())) {
      PreferenceSettingsUtils.hidePreference(
          getContext(), getPreferenceScreen(), R.string.pref_smart_browse_mode_key);
    }
    if (!FeatureFlagReader.enableBrowseMode(getContext())) {
      PreferenceSettingsUtils.hidePreference(
          getContext(), getPreferenceScreen(), R.string.pref_browse_mode_per_app_key);
    }
  }

  @Override
  public void onResume() {
    super.onResume();
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(getContext());
    showReadingControlsWrap(prefs);
    prefs.registerOnSharedPreferenceChangeListener(wrapListener);
  }

  @Override
  public void onPause() {
    SharedPreferencesUtils.getSharedPreferences(getContext())
        .unregisterOnSharedPreferenceChangeListener(wrapListener);
    super.onPause();
  }

  /**
   * Shows the value of Wrap around in reading controls, without saving it, while it isn't set and
   * follows Wrap around.
   */
  private void showReadingControlsWrap(SharedPreferences prefs) {
    String key = getString(R.string.pref_wrap_around_reading_controls_key);
    TwoStatePreference preference = findPreference(key);
    if (preference == null || prefs.contains(key)) {
      return;
    }
    preference.setPersistent(false);
    preference.setChecked(
        SelectorController.wrapsReadingControlValues(prefs, getResources()));
    preference.setPersistent(true);
  }
}
