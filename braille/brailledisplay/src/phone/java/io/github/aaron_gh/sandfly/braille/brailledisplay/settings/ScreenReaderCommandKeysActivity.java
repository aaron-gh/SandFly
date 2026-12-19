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

package io.github.aaron_gh.sandfly.braille.brailledisplay.settings;

import static io.github.aaron_gh.sandfly.braille.brailledisplay.settings.KeyBindingsActivity.PROPERTY_KEY;
import static io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences.BRAILLE_SHARED_PREFS_FILENAME;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceScreen;
import io.github.aaron_gh.sandfly.braille.brailledisplay.R;
import io.github.aaron_gh.sandfly.braille.brailledisplay.controller.utils.DisplayKeys;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.Connectioneer;
import io.github.aaron_gh.sandfly.braille.brailledisplay.platform.Connectioneer.AspectDisplayer;
import io.github.aaron_gh.sandfly.braille.brltty.BrailleDisplayProperties;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.braille.common.DisplayKeyOverrides;
import io.github.aaron_gh.sandfly.braille.interfaces.ScreenReaderCommands;
import io.github.aaron_gh.sandfly.utils.preference.PreferencesActivity;
import java.util.List;

/**
 * Lists the screen reader commands that gestures run, by category, with the braille display keys
 * assigned to them. A category with groups, such as the folders and apps of Macros, lists its groups
 * first.
 */
public class ScreenReaderCommandKeysActivity extends PreferencesActivity {
  private static final String TAG = "ScreenReaderCommandKeysActivity";
  private static final String CATEGORY_KEY = "category";
  private static final String GROUP_KEY = "group";

  @Override
  protected PreferenceFragmentCompat createPreferenceFragment() {
    return new ScreenReaderCommandKeysFragment();
  }

  @Override
  protected String getFragmentTag() {
    return TAG;
  }

  /** Fragment that lists the categories, the groups of one category, or the commands of either. */
  public static class ScreenReaderCommandKeysFragment extends PreferenceFragmentCompat {
    private Connectioneer connectioneer;
    @Nullable private BrailleDisplayProperties props;

    @Override
    public void onCreate(Bundle savedInstanceState) {
      super.onCreate(savedInstanceState);
      connectioneer = Connectioneer.getInstance(getContext());
    }

    @Override
    public void onResume() {
      super.onResume();
      connectioneer.aspectDisplayer.attach(displayerCallback);
    }

    @Override
    public void onPause() {
      super.onPause();
      connectioneer.aspectDisplayer.detach(displayerCallback);
    }

    @Override
    public void onCreatePreferences(Bundle bundle, String rootKey) {
      getPreferenceManager().setSharedPreferencesName(BRAILLE_SHARED_PREFS_FILENAME);
      setPreferenceScreen(getPreferenceManager().createPreferenceScreen(getContext()));
      refresh(getActivity().getIntent().getParcelableExtra(PROPERTY_KEY));
    }

    private void refresh(@Nullable BrailleDisplayProperties props) {
      this.props = props;
      PreferenceScreen screen = getPreferenceScreen();
      screen.removeAll();
      ScreenReaderCommands commands = ScreenReaderCommands.Provider.get();
      if (commands == null) {
        return;
      }
      List<ScreenReaderCommands.Category> categories = commands.categories(getContext());
      Intent shown = getActivity().getIntent();
      int index = shown.getIntExtra(CATEGORY_KEY, -1);
      if (index < 0 || index >= categories.size()) {
        getActivity().setTitle(R.string.bd_key_bindings_sandfly_commands);
        for (int i = 0; i < categories.size(); i++) {
          Preference preference = new Preference(getContext());
          preference.setTitle(categories.get(i).title);
          Intent intent = new Intent(getContext(), ScreenReaderCommandKeysActivity.class);
          intent.putExtra(CATEGORY_KEY, i);
          intent.putExtra(PROPERTY_KEY, props);
          preference.setIntent(intent);
          screen.addPreference(preference);
        }
        return;
      }
      ScreenReaderCommands.Category category = categories.get(index);
      List<ScreenReaderCommands.Command> listed = category.commands;
      String title = category.title;
      if (!category.groups.isEmpty()) {
        int groupIndex = shown.getIntExtra(GROUP_KEY, -1);
        if (groupIndex < 0 || groupIndex >= category.groups.size()) {
          getActivity().setTitle(category.title);
          for (int i = 0; i < category.groups.size(); i++) {
            ScreenReaderCommands.Group group = category.groups.get(i);
            if (!hasAssignable(group.commands)) {
              continue;
            }
            Preference preference = new Preference(getContext());
            preference.setTitle(group.title);
            Intent intent = new Intent(getContext(), ScreenReaderCommandKeysActivity.class);
            intent.putExtra(CATEGORY_KEY, index);
            intent.putExtra(GROUP_KEY, i);
            intent.putExtra(PROPERTY_KEY, props);
            preference.setIntent(intent);
            screen.addPreference(preference);
          }
          return;
        }
        ScreenReaderCommands.Group group = category.groups.get(groupIndex);
        listed = group.commands;
        title = group.title;
      }
      getActivity().setTitle(title);
      DisplayKeys.Describer describer = new DisplayKeys.Describer(getContext(), props);
      DisplayKeyOverrides overrides = BrailleUserPreferences.readDisplayKeyOverrides(getContext());
      for (ScreenReaderCommands.Command command : listed) {
        if (!isAssignable(command)) {
          continue;
        }
        String target = DisplayKeyOverrides.screenReaderTarget(command.value);
        String keys = describer.describeKeysFor(overrides, target);
        Preference preference = new Preference(getContext());
        preference.setTitle(
            getString(
                R.string.bd_commands_description_template,
                command.label,
                keys.isEmpty() ? getString(R.string.bd_key_bindings_no_keys) : keys));
        preference.setOnPreferenceClickListener(
            p -> {
              DisplayKeyAssigner.showOptions(
                  requireActivity(), target, command.label, describer, this::refreshIfAdded);
              return true;
            });
        screen.addPreference(preference);
      }
    }

    /** Whether display keys can be assigned to {@code command}. */
    private static boolean isAssignable(ScreenReaderCommands.Command command) {
      return DisplayKeyOverrides.screenReaderValueOf(
              DisplayKeyOverrides.screenReaderTarget(command.value))
          != null;
    }

    private static boolean hasAssignable(List<ScreenReaderCommands.Command> commands) {
      for (ScreenReaderCommands.Command command : commands) {
        if (isAssignable(command)) {
          return true;
        }
      }
      return false;
    }

    private void refreshIfAdded() {
      if (isAdded()) {
        refresh(props);
      }
    }

    private final AspectDisplayer.Callback displayerCallback =
        new AspectDisplayer.Callback() {
          @Override
          public void onDisplayStarted(BrailleDisplayProperties brailleDisplayProperties) {
            refresh(brailleDisplayProperties);
          }

          @Override
          public void onDisplayStopped() {
            refresh(null);
          }
        };
  }
}
