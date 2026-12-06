/*
 * Copyright 2026 SandFly contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.braille.brailledisplay.settings;

import android.content.Context;
import android.os.Bundle;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceScreen;
import androidx.preference.SwitchPreference;
import io.github.aaron_gh.sandfly.braille.brailledisplay.R;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.access.DisplayAccessApproval;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.access.DisplayAccessApps;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.external.ExternalDisplayApps;
import io.github.aaron_gh.sandfly.utils.preference.PreferencesActivity;
import java.util.List;
import java.util.Locale;

/** Lists the apps that can use the braille display, with a switch to allow each. */
public class DisplayAccessAppsActivity extends PreferencesActivity {
  private static final String TAG = "DisplayAccessAppsActivity";

  @Override
  protected PreferenceFragmentCompat createPreferenceFragment() {
    return new DisplayAccessAppsFragment();
  }

  @Override
  protected String getFragmentTag() {
    return TAG;
  }

  /** Fragment that lists the apps. */
  public static class DisplayAccessAppsFragment extends PreferenceFragmentCompat {
    @Override
    public void onCreatePreferences(Bundle bundle, String rootKey) {}

    @Override
    public void onResume() {
      super.onResume();
      buildScreen();
    }

    private void buildScreen() {
      Context context = requireContext();
      PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(context);
      Preference about = new Preference(context);
      about.setSummary(R.string.display_access_apps_summary);
      about.setSelectable(false);
      about.setIconSpaceReserved(false);
      screen.addPreference(about);
      List<String> apps = DisplayAccessApps.packages(context);
      apps.sort(
          (a, b) ->
              label(context, a).toLowerCase(Locale.getDefault())
                  .compareTo(label(context, b).toLowerCase(Locale.getDefault())));
      if (apps.isEmpty()) {
        Preference none = new Preference(context);
        none.setSummary(R.string.display_access_apps_none);
        none.setSelectable(false);
        none.setIconSpaceReserved(false);
        screen.addPreference(none);
      }
      for (String app : apps) {
        SwitchPreference allowed = new SwitchPreference(context);
        allowed.setPersistent(false);
        allowed.setIconSpaceReserved(false);
        allowed.setTitle(label(context, app));
        allowed.setChecked(
            DisplayAccessApps.state(context, app) == ExternalDisplayApps.State.ALLOWED);
        allowed.setOnPreferenceChangeListener(
            (preference, newValue) -> {
              if (!(Boolean) newValue) {
                DisplayAccessApps.setAllowed(context, app, false);
                return true;
              }
              // Turning one on warns first; the switch moves once the user allows.
              DisplayAccessApproval.confirm(
                  requireActivity(),
                  app,
                  () -> {
                    DisplayAccessApps.setAllowed(context, app, true);
                    allowed.setChecked(true);
                  },
                  () -> DisplayAccessApps.setAllowed(context, app, false),
                  () -> {});
              return false;
            });
        screen.addPreference(allowed);
      }
      setPreferenceScreen(screen);
    }

    private static String label(Context context, String app) {
      return ExternalDisplayApps.label(context, app).toString();
    }
  }
}
