/*
 * Copyright (C) 2020 The Android Open Source Project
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
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.actor.ImageCaptioner;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiConfiguration;
import io.github.aaron_gh.sandfly.screenreader.commands.Commands;
import io.github.aaron_gh.sandfly.screenreader.commands.MenuCommands;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.preference.ItemOrder;
import io.github.aaron_gh.sandfly.screenreader.preference.PreferencesActivityUtils;
import io.github.aaron_gh.sandfly.screenreader.sandflyai.SandflyAi;
import io.github.aaron_gh.sandfly.screenreader.sandflyai.SandflyAiFeatures;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import java.util.List;
import java.util.Set;

/** SandFly menu: the items in the menu, in order, and those that aren't. */
public class ContextMenuFragment extends ItemListFragment {

  // Prevents from runtime exception that will occur in some cases during state restore if the
  // no-argument constructor is not available.
  public ContextMenuFragment() {
    super(R.xml.context_menu_preferences);
  }

  @Override
  public CharSequence getTitle() {
    return getText(R.string.title_pref_category_context_menu);
  }

  @Override
  public void onCreate(Bundle bundle) {
    PreferencesActivityUtils.removeEditingKey(getContext());
    super.onCreate(bundle);
  }

  @Override
  protected String getOrderKey() {
    return ItemOrder.SANDFLY_MENU_KEY;
  }

  @Override
  protected int getNotInListTitle() {
    return R.string.item_list_not_in_sandfly_menu;
  }

  @Override
  protected List<String> defaultOrder(Context context) {
    return MenuCommands.defaultOrderKeys(context);
  }

  @Override
  protected void hideUnavailable(PreferenceScreen screen) {
    Context context = requireContext();
    hide(
        screen,
        R.string.pref_show_context_menu_summarize_view_setting_key,
        ImageCaptioner.supportsImageCaption(context));
    Preference screenOverview =
        screen.findPreference(
            context.getString(R.string.pref_show_context_menu_summarize_view_setting_key));
    if (screenOverview != null && GeminiConfiguration.isScreenQnaActionsEnabled(context)) {
      screenOverview.setSummary(R.string.summary_screen_overview);
    }
    hide(
        screen,
        R.string.pref_show_context_menu_image_caption_setting_key,
        ImageCaptioner.supportsImageCaption(context));
    hide(
        screen,
        R.string.pref_show_context_menu_show_keyboard_shortcuts_setting_key,
        FeatureFlagReader.enableShowKeyboardShortcutsDialog(context));
    titleSandflyProItem(
        screen,
        R.string.pref_show_context_menu_recognize_screen_setting_key,
        SandflyAi.COMMAND_RECOGNIZE_SCREEN);
    titleSandflyProItem(
        screen,
        R.string.pref_show_context_menu_screen_recognition_app_setting_key,
        SandflyAi.COMMAND_SCREEN_RECOGNITION_IN_APP);
    titleSandflyProItem(
        screen,
        R.string.pref_show_context_menu_screen_recognition_replace_setting_key,
        SandflyAi.COMMAND_SCREEN_RECOGNITION_REPLACE);
    titleSandflyProItem(
        screen,
        R.string.pref_show_context_menu_explore_screen_setting_key,
        SandflyAi.COMMAND_EXPLORE_SCREEN);
    titleSandflyProItem(
        screen,
        R.string.pref_show_context_menu_explore_image_setting_key,
        SandflyAi.COMMAND_EXPLORE_IMAGE);
    titleSandflyProItem(
        screen,
        R.string.pref_show_context_menu_remote_control_setting_key,
        SandflyAi.COMMAND_REMOTE_CONTROL_SETTINGS);
    updateNavigationOptions(screen);
    if (FormFactorUtils.isAndroidWear()) {
      hideCommandsNotOffered(screen, context);
    }
  }

  /** Hides the items whose command this device doesn't offer, which the menu leaves out. */
  private void hideCommandsNotOffered(PreferenceScreen screen, Context context) {
    Set<String> offered = Commands.offeredValues(context);
    for (MenuCommands.Row row : MenuCommands.rows(context)) {
      if (row.getShowKey() != 0 && !row.getMenuOnly() && !offered.contains(row.getValue())) {
        hide(screen, row.getShowKey(), false);
      }
    }
  }

  /** Gives a SandFly Pro item the name of its command, or hides it in builds without SandFly Pro. */
  private void titleSandflyProItem(PreferenceScreen screen, int keyResId, String command) {
    Preference preference = screen.findPreference(getString(keyResId));
    if (preference == null) {
      return;
    }
    SandflyAiFeatures features = SandflyAi.getFeatures();
    String title = features == null ? null : features.commands(requireContext()).get(command);
    if (title == null) {
      preference.setVisible(false);
    } else {
      preference.setTitle(title);
    }
  }

  private void hide(PreferenceScreen screen, int keyResId, boolean visible) {
    Preference preference = screen.findPreference(getString(keyResId));
    if (preference != null && !visible) {
      preference.setVisible(false);
    }
  }

  @Override
  protected void onMembershipChanged(String key, boolean inList) {
    if (TextUtils.equals(key, getString(R.string.pref_show_context_menu_granularity_setting_key))) {
      updateNavigationOptions(getPreferenceScreen());
    }
  }

  /** The navigation options only apply while Navigation is in the menu. */
  private void updateNavigationOptions(PreferenceScreen screen) {
    Preference navigationOptions =
        screen.findPreference(
            getString(R.string.pref_show_context_menu_granularity_detail_setting_key));
    if (navigationOptions == null) {
      return;
    }
    SharedPreferences prefs = SharedPreferencesUtils.getSharedPreferences(requireContext());
    navigationOptions.setEnabled(
        SharedPreferencesUtils.getBooleanPref(
            prefs,
            getResources(),
            R.string.pref_show_context_menu_granularity_setting_key,
            R.bool.pref_show_context_menu_granularity_default));
  }
}
