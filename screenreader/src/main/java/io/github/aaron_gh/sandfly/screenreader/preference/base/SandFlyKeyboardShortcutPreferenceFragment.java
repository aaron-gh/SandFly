/*
 * Copyright 2015 Google Inc.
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

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.EditText;
import androidx.preference.ListPreference;
import androidx.preference.Preference.OnPreferenceChangeListener;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceGroup;
import androidx.preference.PreferenceScreen;
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreferenceCategory;
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuiteSwitchPreference;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService.SandFlyServiceStateNotifier.SandFlyServiceStateChangeListener;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.backup.ItemDirectory;
import io.github.aaron_gh.sandfly.screenreader.backup.ItemDirectoryFragment;
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFileLauncher;
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFiles;
import io.github.aaron_gh.sandfly.screenreader.scripting.DirectoryKind;
import io.github.aaron_gh.sandfly.screenreader.commands.CommandBindings;
import io.github.aaron_gh.sandfly.screenreader.commands.Commands;
import io.github.aaron_gh.sandfly.screenreader.gesture.AppShortcutActions;
import io.github.aaron_gh.sandfly.screenreader.keyboard.ArrowKeyNav;
import io.github.aaron_gh.sandfly.screenreader.keyboard.ArrowKeys;
import io.github.aaron_gh.sandfly.screenreader.keyboard.CustomKeymap;
import io.github.aaron_gh.sandfly.screenreader.keyboard.CustomKeymaps;
import io.github.aaron_gh.sandfly.screenreader.keyboard.FastSearchKey;
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyCombo;
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyComboManager;
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyComboModel;
import io.github.aaron_gh.sandfly.screenreader.keyboard.Keymap;
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeymapBehavior;
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeymapBehaviorFragment;
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeymapBehaviorPreferences;
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeymapBehaviors;
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeymapSetting;
import io.github.aaron_gh.sandfly.screenreader.keyboard.NewKeyComboModel;
import io.github.aaron_gh.sandfly.screenreader.keyboard.SandFlyKey;
import io.github.aaron_gh.sandfly.screenreader.keyboard.SandFlyPhysicalKeyboardShortcut;
import io.github.aaron_gh.sandfly.screenreader.preference.PreferencesActivityUtils;
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferenceFilter;
import io.github.aaron_gh.sandfly.screenreader.preference.search.LiveSearch;
import io.github.aaron_gh.sandfly.screenreader.preference.search.SettingsSearch;
import io.github.aaron_gh.sandfly.utils.PreferenceSettingsUtils;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.material.A11yAlertDialogWrapper;
import io.github.aaron_gh.sandfly.utils.widget.KeyboardSafeEditText;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import kotlin.Unit;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Panel holding a set of keyboard shortcut preferences. */
public class SandFlyKeyboardShortcutPreferenceFragment extends SandFlyBaseFragment {
  private static final String TAG = "SandFlyKeyboardShortcutPreferenceFragment";
  // The end of the setting key of each shortcut, as SandFlySharedPreferencesUtils makes it.
  private static final String KEY_COMBO_CODE = "key_combo_code";
  // android.content.res.Resources.ID_NULL was introduced in API 29, but the min SDK version of
  // TalkBack is API 26. For compatibility, define a constant here instead of using ID_NULL.
  private static final int RESOURCE_ID_NULL = 0;

  private String keymap;
  private SharedPreferences prefs;
  /** The lists of Keymap behavior on the screen, by setting. */
  private Map<KeymapSetting, ListPreference> behaviorLists = Collections.emptyMap();
  private PreferenceScreen resetKeymapPreference;

  private final ItemFileLauncher files =
      new ItemFileLauncher(
          this,
          () -> {
            updateFragment();
            return Unit.INSTANCE;
          });

  public SandFlyKeyboardShortcutPreferenceFragment() {
    super(R.xml.new_key_combo_preferences);
  }

  @Override
  public CharSequence getTitle() {
    return getText(R.string.title_pref_manage_keyboard_shortcuts);
  }

  @Override
  public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    SandFlyService.SandFlyServiceStateNotifier.getInstance()
        .registerSandFlyServiceStateChangeListener(serviceStateChangeListener);
  }

  /** Updates fragment whenever their values change. */
  private final OnSharedPreferenceChangeListener sharedPreferenceChangeListener =
      (prefs, key) -> {
        if (TextUtils.equals(key, getString(R.string.pref_select_keymap_key))
            || TextUtils.equals(
                key, getKeyComboManager().getKeyComboModel().getPreferenceKeyForTriggerModifier())) {
          // Refreshes key combo model after keymap or SandFly key changes.
          KeyComboManager keyComboManager = getKeyComboManager();
          keyComboManager.refreshKeyComboModel();
          keymap = getKeymap();
          updateFragment();
        } else if (key != null
            && (key.startsWith(KeymapBehaviors.PREF_PREFIX) || key.endsWith(KEY_COMBO_CODE))) {
          // A shortcut of the arrow keys changes the default of Start editing text fields.
          refreshKeymapBehavior();
        }
      };

  private final DialogInterface.OnClickListener resetKeymapConfirmDialogPositive =
      (dialogInterface, i) -> {
        resetKeymap();
        dialogInterface.dismiss();

        PreferencesActivityUtils.announceText(
            getString(R.string.keycombo_menu_announce_reset_keymap), getActivity());
      };

  private final Preference.OnPreferenceClickListener resetKeymapPreferenceClickListener =
      (preference) -> {
        // Show confirm dialog.
        A11yAlertDialogWrapper.materialDialogBuilder(getActivity())
            .setTitle(getString(R.string.keycombo_menu_reset_keymap))
            .setMessage(getString(R.string.message_in_reset_keymap_confirm_dialog))
            .setPositiveButton(
                R.string.reset_button_in_reset_keymap_confirm_dialog,
                resetKeymapConfirmDialogPositive)
            .setNegativeButton(
                android.R.string.cancel,
                (DialogInterface dialogInterface, int i) -> dialogInterface.cancel())
            .create()
            .show();
        return true;
      };

  private final Preference.OnPreferenceClickListener
      viewSystemKeyboardShortcutsPreferenceClickListener =
          (preference) -> {
            if (getActivity() != null) {
              getActivity().requestShowKeyboardShortcuts();
            } else {
              LogUtils.w(TAG, "Could not resolve activity to call requestShowKeyboardShortcuts");
            }
            return true;
          };

  /** Turns keyboard practice on, in SandFly, which keeps it on outside settings too. */
  private final Preference.OnPreferenceClickListener keyPracticePreferenceClickListener =
      (preference) -> {
        startKeyPractice();
        return true;
      };

  /** Turns keyboard practice on while SandFly is active, if it isn't on already. */
  static void startKeyPractice() {
    SandFlyService service = SandFlyService.getInstance();
    if (service != null && SandFlyService.isServiceActive()) {
      KeyComboManager keyComboManager = service.getKeyComboManager();
      if (keyComboManager != null && !keyComboManager.isKeyPracticeOn()) {
        keyComboManager.toggleKeyPractice();
      }
    }
  }

  private final OnPreferenceChangeListener preferenceChangeListener =
      (preference, newValue) -> {
        String preferenceKeyForTriggerModifier =
            getKeyComboManager().getKeyComboModel().getPreferenceKeyForTriggerModifier();
        if (preference instanceof KeyboardShortcutDialogPreference keyboardPreference
            && newValue instanceof KeyCombo customizedKeyCombo) {
          keyboardPreference.setKeyCombo(customizedKeyCombo);
          keyboardPreference.notifyChanged();
        } else if (preference.getKey() != null
            && preference.getKey().equals(getString(R.string.pref_select_keymap_key))
            && newValue instanceof String chosenKeymap) {
          // Do nothing if keymap is the same.
          if (keymap.equals(chosenKeymap)) {
            return false;
          }

          // Announce new keymap.
          PreferencesActivityUtils.announceText(
              String.format(
                  getString(R.string.keycombo_menu_announce_active_keymap),
                  getKeymapName(chosenKeymap)),
              getActivity());
        } else if (preference.getKey() != null
            && preference.getKey().equals(preferenceKeyForTriggerModifier)
            && newValue instanceof String chosenTriggerModifier) {
          ListPreference listPreference = (ListPreference) preference;
          if (listPreference.getValue().equals(chosenTriggerModifier)) {
            return false;
          }
          PreferencesActivityUtils.announceText(
              getString(
                  R.string.keycombo_menu_announce_new_trigger_modifier,
                  listPreference.getEntries()[
                      listPreference.findIndexOfValue(chosenTriggerModifier)]),
              getActivity());
          return true;
        }
        return true;
      };

  private void resetKeymap() {
    KeyComboModel keyComboModel = getKeyComboManager().getKeyComboModel();
    for (String key : keyComboModel.getKeyComboMap().keySet()) {
      KeyCombo defaultKeyCombo = keyComboModel.getDefaultKeyCombo(key);
      // Do nothing if key combo code is not changed from default one.
      if (defaultKeyCombo.equals(keyComboModel.getKeyComboForKey(key))) {
        continue;
      }
      // Save with default key combo.
      keyComboModel.saveKeyCombo(key, defaultKeyCombo);

      // Update UI.
      if (findPreference(key) instanceof KeyboardShortcutDialogPreference preference) {
        preference.setKeyCombo(defaultKeyCombo);
        preference.notifyChanged();
      }
    }

    ArrowKeyNav.reset(getContext());
    refreshArrowKeys();
    if (keyComboModel instanceof NewKeyComboModel model) {
      KeymapBehaviors.clear(getContext(), model.getBehavior().getScope());
      updateFragment();
    }
  }

  /** The key combo manager made for this screen while SandFly has none, or null. */
  @Nullable private KeyComboManager ownKeyComboManager;

  /**
   * Returns SandFly's key combo manager, or while SandFly is off or hasn't made its own yet, one
   * made once for this screen. Making one reads every shortcut of the keymap, which made the screen
   * take most of a minute when each of its several hundred shortcuts made its own.
   */
  private KeyComboManager getKeyComboManager() {
    SandFlyService sandFlyService = SandFlyService.getInstance();
    @Nullable
    KeyComboManager manager = sandFlyService == null ? null : sandFlyService.getKeyComboManager();
    if (manager != null) {
      ownKeyComboManager = null;
      return manager;
    }
    if (ownKeyComboManager == null) {
      ownKeyComboManager = KeyComboManager.create(requireContext());
    }
    return ownKeyComboManager;
  }

  private String getKeymapName(String keymap) {
    @Nullable CustomKeymap custom = CustomKeymaps.of(getContext(), keymap);
    return custom != null ? custom.getName() : getString(Keymap.of(getContext(), keymap).getNameRes());
  }

  private String getKeymap() {
    KeyComboManager keyComboManager = getKeyComboManager();
    return keyComboManager.getKeymap();
  }

  private int getPreferenceResourceId() {
    return R.xml.new_key_combo_preferences;
  }

  @Override
  public void onDestroy() {
    super.onDestroy();
    prefs.unregisterOnSharedPreferenceChangeListener(sharedPreferenceChangeListener);
    SandFlyService.SandFlyServiceStateNotifier.getInstance()
        .unregisterSandFlyServiceStateChangeListener(serviceStateChangeListener);
  }

  @Override
  public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    super.onCreatePreferences(savedInstanceState, rootKey);

    keymap = getKeymap();
    int preferenceResourceId = getPreferenceResourceId();
    if (preferenceResourceId == RESOURCE_ID_NULL) {
      LogUtils.w(TAG, "Preference resource id is null, can't create preferences.");
      return;
    }
    setPreferencesFromResource(preferenceResourceId, rootKey);

    prefs = SharedPreferencesUtils.getSharedPreferences(getContext());
    prefs.registerOnSharedPreferenceChangeListener(sharedPreferenceChangeListener);

    updatePreference();
    // Shizuku's app shortcuts can change the App shortcuts category.
    AppShortcutActions.refresh(
        requireContext(),
        () -> {
          if (isAdded()) {
            updateFragment();
          }
        });
  }

  /** Updates Fragment when KeyComboModel changes or resets keymap. */
  private void updateFragment() {
    PreferenceSettingsUtils.setPreferencesFromResource(this, getPreferenceResourceId(), null);
    updatePreference();
  }

  /** Updates preference, including UI, by KeyComboModel. */
  private void updatePreference() {
    // By default, the preference filter is applied in SandFlyBaseFragment which is only performed
    // 1st time the fragment created. Keyboard shortcut preference group can change between default
    // key map and new key map, so need to redo the filter when the preference changed.
    SandFlyPreferenceFilter sandFlyPreferenceFilter =
        new SandFlyPreferenceFilter(getActivity().getApplicationContext());
    sandFlyPreferenceFilter.filterPreferences(getPreferenceScreen());

    updateSelectKeymapPreferenceWithAvailableKeymaps();
    // The keymap's actions come after its other settings, which the SandFly key goes between.
    addCustomKeymapActions();
    addSandFlyKeyPreference();

    resetKeymapPreference = findPreference(getString(R.string.pref_reset_keymap_key));
    resetKeymapPreference.setOnPreferenceClickListener(resetKeymapPreferenceClickListener);
    Preference viewSystemKeyboardShortcutsPreference =
        findPreference(getString(R.string.pref_view_system_keyboard_shortcuts_key));
    if (viewSystemKeyboardShortcutsPreference != null) {
      viewSystemKeyboardShortcutsPreference.setOnPreferenceClickListener(
          viewSystemKeyboardShortcutsPreferenceClickListener);
    }

    Preference keyPracticePreference = findPreference(getString(R.string.pref_key_practice_key));
    if (keyPracticePreference != null) {
      keyPracticePreference.setOnPreferenceClickListener(keyPracticePreferenceClickListener);
      keyPracticePreference.setEnabled(isServiceActive());
    }

    initPreferenceUIs(getPreferenceScreen());
    addKeymapBehavior();
    addArrowKeys();
    addFastSearch();
    addCommandCategories();
    updateDialogAndResetKeymapPreference();
    @Nullable LiveSearch search = getLiveSearch();
    if (search != null) {
      // The rows found are this screen's new rows.
      search.refresh();
    }
  }

  /** Finds a command or arrow key by its name or keys, and opens its keyboard shortcut. */
  @Override
  protected LiveSearch createLiveSearch() {
    return new LiveSearch(
        this,
        getString(android.R.string.search_go),
        R.plurals.settings_search_results,
        SettingsSearch.rowFinder(
            this,
            preference ->
                preference instanceof KeyboardShortcutDialogPreference
                    || preference instanceof GestureListPreference,
            preference -> {
              if (preference instanceof KeyboardShortcutDialogPreference shortcut) {
                shortcut.showSetUpKeyComboDialog();
              } else {
                onDisplayPreferenceDialog(preference);
              }
            }));
  }

  /**
   * Adds Keymap behavior: the settings of how the keys of the keymap in use work, which every keymap
   * has, and Defaults for all keymaps.
   */
  private void addKeymapBehavior() {
    Context context = getContext();
    if (context == null
        || !(getKeyComboManager().getKeyComboModel() instanceof NewKeyComboModel model)) {
      behaviorLists = Collections.emptyMap();
      return;
    }
    PreferenceCategory category = new PreferenceCategory(context);
    category.setKey("pref_keymap_behavior_category");
    category.setTitle(R.string.title_pref_category_keymap_behavior);
    category.setIconSpaceReserved(false);
    getPreferenceScreen().addPreference(category);
    KeymapBehavior behavior = model.getBehavior();
    behaviorLists = KeymapBehaviorPreferences.add(context, category, behavior);
    // Turning on shortcuts of two keys in a row takes SandFly key + R and + O from their commands,
    // which it says first.
    ListPreference sequences = behaviorLists.get(KeymapSetting.SEQUENCES);
    sequences.setOnPreferenceChangeListener(
        (preference, newValue) -> {
          if (!KeymapBehaviorPreferences.turnsSequencesOn(behavior, newValue)) {
            return true;
          }
          List<String> commands = KeymapBehaviorPreferences.sequencePrefixCommands(model);
          if (commands.isEmpty()) {
            return true;
          }
          List<String> titles = new ArrayList<>();
          for (String key : commands) {
            Preference shortcut = findPreference(key);
            titles.add(shortcut != null && shortcut.getTitle() != null
                ? shortcut.getTitle().toString()
                : key);
          }
          A11yAlertDialogWrapper.materialDialogBuilder(getActivity())
              .setTitle(R.string.title_pref_key_sequences)
              .setMessage(
                  getString(
                      R.string.keymap_sequences_conflict,
                      getString(model.getSandFlyKey().getNameRes()),
                      TextUtils.join(", ", titles)))
              .setPositiveButton(
                  android.R.string.ok, (dialog, which) -> sequences.setValue((String) newValue))
              .setNegativeButton(android.R.string.cancel, null)
              .create()
              .show();
          return false;
        });
    Preference all = new Preference(context);
    all.setKey("pref_keymap_behavior_all");
    all.setTitle(R.string.title_pref_keymap_behavior_all);
    all.setFragment(KeymapBehaviorFragment.class.getName());
    all.setPersistent(false);
    all.setIconSpaceReserved(false);
    category.addPreference(all);
  }

  /**
   * Shows the defaults that the settings of Keymap behavior take now, which Defaults for all keymaps
   * changes, and whether arrow key navigation is on, which Keys without the SandFly key changes
   * where it wasn't turned on or off.
   */
  private void refreshKeymapBehavior() {
    Context context = getContext();
    if (context == null
        || !(getKeyComboManager().getKeyComboModel() instanceof NewKeyComboModel model)) {
      return;
    }
    model.refreshBehavior();
    for (Map.Entry<KeymapSetting, ListPreference> entry : behaviorLists.entrySet()) {
      KeymapBehaviorPreferences.setChoices(
          context, entry.getValue(), entry.getKey(), model.getBehavior());
    }
    if (findPreference(ArrowKeyNav.onKey(context))
        instanceof AccessibilitySuiteSwitchPreference arrowKeyNav) {
      // Shown, not saved: a switch never turned on or off keeps following the keymap's default.
      arrowKeyNav.setPersistent(false);
      arrowKeyNav.setChecked(ArrowKeyNav.isOn(context));
      arrowKeyNav.setPersistent(true);
    }
  }

  /**
   * Adds arrow key navigation: whether it is on, and the command each of its arrow keys runs, chosen
   * from the same list as a gesture's.
   */
  private void addArrowKeys() {
    Context context = getContext();
    if (context == null) {
      return;
    }
    ArrowKeyNav.migrate(context);
    KeyComboManager keyComboManager = getKeyComboManager();
    PreferenceCategory category = new PreferenceCategory(context);
    category.setKey("pref_arrow_key_nav_category");
    category.setTitle(R.string.keycombo_menu_category_arrow_key_nav);
    category.setIconSpaceReserved(false);
    getPreferenceScreen().addPreference(category);
    AccessibilitySuiteSwitchPreference on = new AccessibilitySuiteSwitchPreference(context);
    on.setKey(ArrowKeyNav.onKey(context));
    on.setTitle(R.string.keycombo_menu_category_arrow_key_nav);
    on.setDefaultValue(ArrowKeyNav.isOnByDefault(context));
    on.setIconSpaceReserved(false);
    category.addPreference(on);
    for (ArrowKeys arrowKeys : ArrowKeys.values()) {
      GestureListPreference preference =
          new GestureListPreference(
              context,
              ArrowKeyNav.prefKey(context, arrowKeys),
              keyComboManager.getArrowKeysStringRepresentation(arrowKeys.getKeys()),
              arrowKeys.getDefaultCommand());
      preference.setIconSpaceReserved(false);
      category.addPreference(preference);
    }
  }

  /**
   * Adds fast search: the key that, with a letter or digit in browse mode, focuses the next item
   * starting with it, from the modifiers that aren't the keymap's SandFly key, and Wrap around.
   */
  private void addFastSearch() {
    Context context = getContext();
    KeyComboManager keyComboManager = getKeyComboManager();
    if (context == null || !keyComboManager.isBrowseModeSupported()) {
      return;
    }
    @Nullable SandFlyKey sandFlyKey =
        keyComboManager.getKeyComboModel() instanceof NewKeyComboModel model
            ? model.getSandFlyKey()
            : null;
    PreferenceCategory category = new PreferenceCategory(context);
    category.setKey("pref_fast_search_category");
    category.setTitle(R.string.title_pref_category_fast_search);
    category.setIconSpaceReserved(false);
    getPreferenceScreen().addPreference(category);
    List<CharSequence> entries = new ArrayList<>();
    List<CharSequence> entryValues = new ArrayList<>();
    entries.add(getString(R.string.fast_search_key_off));
    entryValues.add(FastSearchKey.OFF);
    for (FastSearchKey key : FastSearchKey.available(sandFlyKey)) {
      entries.add(getString(key.getNameRes()));
      entryValues.add(key.getValue());
    }
    ListPreference key = new ListPreference(context);
    key.setKey(getString(R.string.pref_fast_search_key));
    key.setTitle(R.string.title_pref_fast_search_key);
    key.setDialogTitle(R.string.title_pref_fast_search_key);
    key.setEntries(entries.toArray(new CharSequence[0]));
    key.setEntryValues(entryValues.toArray(new CharSequence[0]));
    key.setDefaultValue(FastSearchKey.OFF);
    key.setSummary("%s");
    key.setIconSpaceReserved(false);
    category.addPreference(key);
    // A key saved for a keymap whose SandFly key it isn't part of shows Off here, and stays saved.
    if (key.findIndexOfValue(key.getValue()) < 0) {
      key.setPersistent(false);
      key.setValue(FastSearchKey.OFF);
      key.setPersistent(true);
    }
    AccessibilitySuiteSwitchPreference wrap = new AccessibilitySuiteSwitchPreference(context);
    wrap.setKey(getString(R.string.pref_fast_search_wrap_key));
    wrap.setTitle(R.string.title_pref_fast_search_wrap);
    wrap.setDefaultValue(getResources().getBoolean(R.bool.pref_fast_search_wrap_default));
    wrap.setIconSpaceReserved(false);
    category.addPreference(wrap);
  }

  /** Shows the commands the arrow keys run now, such as after a reset or the list closes. */
  private void refreshArrowKeys() {
    for (ArrowKeys arrowKeys : ArrowKeys.values()) {
      if (findPreference(ArrowKeyNav.prefKey(getContext(), arrowKeys))
          instanceof GestureListPreference preference) {
        preference.refresh();
      }
    }
  }

  @Override
  public void onDisplayPreferenceDialog(Preference preference) {
    if (preference instanceof GestureListPreference gesturePreference) {
      GestureListPreference.showCommandList(this, gesturePreference);
    } else {
      super.onDisplayPreferenceDialog(preference);
    }
  }

  @Override
  public void onResume() {
    super.onResume();
    refreshArrowKeys();
    refreshKeymapBehavior();
  }

  /** Adds every command, by category, each with its keyboard shortcut. */
  private void addCommandCategories() {
    Context context = getContext();
    KeyComboManager keyComboManager = getKeyComboManager();
    KeyComboModel model = keyComboManager.getKeyComboModel();
    if (context == null || model == null) {
      return;
    }
    Set<String> browseModeOnlyCommands =
        keyComboManager.isBrowseModeSupported()
            ? keyComboManager.getBrowseModeOnlyCommands()
            : Set.of();
    String browseModeTitle = getString(R.string.template_keycombo_menu_browse_mode_command);
    // The keys on the screen, which each shortcut is looked up in once it is added: looking each up
    // through the whole screen took time in proportion to the number of shortcuts squared.
    Set<String> keys = new HashSet<>();
    collectKeys(getPreferenceScreen(), keys);
    for (Commands.Category category : Commands.categories(context)) {
      AccessibilitySuitePreferenceCategory group = new AccessibilitySuitePreferenceCategory(context);
      group.setKey("pref_keyboard_commands_" + category.getTitleRes());
      group.setTitle(category.getTitleRes());
      group.setIconSpaceReserved(false);
      getPreferenceScreen().addPreference(group);
      List<Commands.GroupCommands> parts = category.getGroups();
      if (parts.isEmpty()) {
        addShortcutPreferences(
            context,
            model,
            group,
            category.getCommands(),
            /* inGroup= */ false,
            browseModeOnlyCommands,
            browseModeTitle,
            keys);
        continue;
      }
      // A category with groups, such as Scripts, lists a collapsible group for each.
      for (Commands.GroupCommands part : parts) {
        AccessibilitySuitePreferenceCategory sub = new AccessibilitySuitePreferenceCategory(context);
        sub.setKey(
            "pref_keyboard_commands_" + category.getTitleRes() + "_" + part.getGroup().getId());
        sub.setTitle(part.getGroup().getTitle());
        sub.setIconSpaceReserved(false);
        group.addPreference(sub);
        addShortcutPreferences(
            context,
            model,
            sub,
            part.getCommands(),
            /* inGroup= */ true,
            browseModeOnlyCommands,
            browseModeTitle,
            keys);
      }
    }
    collapseCategories();
  }

  /**
   * Adds the shortcuts of {@code commands} to {@code group}, named {@link
   * Commands.Command#getLabelInGroup} when {@code inGroup}.
   */
  private void addShortcutPreferences(
      Context context,
      KeyComboModel model,
      AccessibilitySuitePreferenceCategory group,
      List<Commands.Command> commands,
      boolean inGroup,
      Set<String> browseModeOnlyCommands,
      String browseModeTitle,
      Set<String> keys) {
    KeyComboManager keyComboManager = getKeyComboManager();
    for (Commands.Command command : commands) {
      String key = CommandBindings.keyboardKey(context, model, command);
      if (!keys.add(key)) {
        // A keymap without a key of its own for this command keeps it under the command.
        continue;
      }
      KeyboardShortcutDialogPreference preference =
          addShortcutPreference(
              context,
              keyComboManager,
              group,
              key,
              inGroup ? command.getLabelInGroup() : command.getLabel(),
              browseModeOnlyCommands,
              browseModeTitle);
      if (inGroup) {
        // Search finds it by its name with the group's.
        preference.getExtras().putString(SettingsSearch.EXTRA_SEARCH_NAME, command.getLabel());
      }
      // A second key of the command, such as P for Next paragraph in the NVDA keymap.
      @Nullable SandFlyPhysicalKeyboardShortcut second = command.getSecondKeyboardAction();
      if (second != null) {
        String secondKey = second.getKey(context.getResources());
        if (model.getKeyComboMap().containsKey(secondKey) && keys.add(secondKey)) {
          addShortcutPreference(
              context,
              keyComboManager,
              group,
              secondKey,
              second.getDescription(context.getResources()),
              browseModeOnlyCommands,
              browseModeTitle);
        }
      }
    }
  }

  /** Adds the keys of {@code group} and of the preferences in it to {@code keys}. */
  private static void collectKeys(PreferenceGroup group, Set<String> keys) {
    for (int i = 0; i < group.getPreferenceCount(); i++) {
      Preference preference = group.getPreference(i);
      if (preference.getKey() != null) {
        keys.add(preference.getKey());
      }
      if (preference instanceof PreferenceGroup childGroup) {
        collectKeys(childGroup, keys);
      }
    }
  }

  /** Adds the shortcut kept under {@code key}, titled {@code label}, to {@code group}. */
  @CanIgnoreReturnValue
  private KeyboardShortcutDialogPreference addShortcutPreference(
      Context context,
      KeyComboManager keyComboManager,
      AccessibilitySuitePreferenceCategory group,
      String key,
      String label,
      Set<String> browseModeOnlyCommands,
      String browseModeTitle) {
    CharSequence title =
        browseModeOnlyCommands.contains(key) ? String.format(browseModeTitle, label) : label;
    KeyboardShortcutDialogPreference preference =
        new KeyboardShortcutDialogPreference(context, key, title, keyComboManager);
    preference.setIconSpaceReserved(false);
    preference.setOnPreferenceChangeListener(preferenceChangeListener);
    group.addPreference(preference);
    return preference;
  }

  /**
   * Adds Choose SandFly key for the keymap in use, after Choose a keymap: each keymap has its own,
   * offering the keys that keep all of its shortcuts, and a custom keymap any key.
   */
  private void addSandFlyKeyPreference() {
    PreferenceCategory category = findPreference(getString(R.string.pref_keymap_category_key));
    Context context = getContext();
    if (category == null || context == null) {
      return;
    }
    @Nullable CustomKeymap custom = CustomKeymaps.of(context, keymap);
    Keymap builtIn = Keymap.of(context, keymap);
    List<SandFlyKey> sandFlyKeys =
        custom != null ? Arrays.asList(SandFlyKey.values()) : builtIn.getSandFlyKeys();
    SandFlyKey used = custom != null ? custom.sandFlyKey(context) : builtIn.sandFlyKey(context);
    List<CharSequence> entries = new ArrayList<>();
    List<CharSequence> entryValues = new ArrayList<>();
    for (SandFlyKey sandFlyKey : sandFlyKeys) {
      entries.add(getString(sandFlyKey.getNameRes()));
      entryValues.add(getString(sandFlyKey.getValueRes()));
    }
    // Choose a keymap first, then this, then the rest in their order.
    for (int i = 0; i < category.getPreferenceCount(); i++) {
      category.getPreference(i).setOrder(i == 0 ? 0 : i * 2 + 2);
    }
    ListPreference preference = new ListPreference(context);
    preference.setKey(getKeyComboManager().getKeyComboModel().getPreferenceKeyForTriggerModifier());
    preference.setPersistent(true);
    preference.setTitle(R.string.keycombo_menu_choose_trigger_modifier);
    preference.setDialogTitle(R.string.keycombo_menu_choose_trigger_modifier);
    preference.setEntries(entries.toArray(new CharSequence[0]));
    preference.setEntryValues(entryValues.toArray(new CharSequence[0]));
    preference.setSummary("%s");
    preference.setOrder(1);
    preference.setIconSpaceReserved(false);
    category.addPreference(preference);
    // Shows the key in use where none, or one this keymap doesn't offer, was saved. Shown, not
    // saved: the keymap takes the same key unsaved, and saving it here built the whole screen
    // again from inside this build, which then added its later rows to that screen a second time.
    String usedValue = getString(used.getValueRes());
    if (!usedValue.equals(preference.getValue())) {
      preference.setPersistent(false);
      preference.setValue(usedValue);
      preference.setPersistent(true);
    }
  }

  /**
   * Adds New keymap, which copies the keymap in use under a name, and for a custom keymap, Rename
   * keymap and Delete keymap.
   */
  private void addCustomKeymapActions() {
    PreferenceCategory category = findPreference(getString(R.string.pref_keymap_category_key));
    Context context = getContext();
    if (category == null || context == null) {
      return;
    }
    Preference create = new Preference(context);
    create.setKey("pref_new_keymap");
    create.setTitle(R.string.keycombo_menu_new_keymap);
    create.setIconSpaceReserved(false);
    create.setOnPreferenceClickListener(
        preference -> {
          askForKeymapName(
              R.string.keycombo_menu_new_keymap,
              "",
              getString(R.string.keycombo_new_keymap_default_name, getKeymapName(keymap)),
              this::createKeymap);
          return true;
        });
    category.addPreference(create);
    addKeymapFileActions(category, context);
    @Nullable CustomKeymap custom = CustomKeymaps.of(context, keymap);
    if (custom == null) {
      return;
    }
    Preference rename = new Preference(context);
    rename.setKey("pref_rename_keymap");
    rename.setTitle(R.string.keycombo_menu_rename_keymap);
    rename.setIconSpaceReserved(false);
    rename.setOnPreferenceClickListener(
        preference -> {
          askForKeymapName(
              R.string.keycombo_menu_rename_keymap,
              custom.getName(),
              custom.getName(),
              name -> {
                CustomKeymaps.rename(getContext(), custom, name);
                updateFragment();
              });
          return true;
        });
    category.addPreference(rename);
    Preference delete = new Preference(context);
    delete.setKey("pref_delete_keymap");
    delete.setTitle(R.string.keycombo_menu_delete_keymap);
    delete.setIconSpaceReserved(false);
    delete.setOnPreferenceClickListener(
        preference -> {
          A11yAlertDialogWrapper.materialDialogBuilder(getActivity())
              .setTitle(getString(R.string.keycombo_delete_keymap_title, custom.getName()))
              .setPositiveButton(
                  R.string.keycombo_delete_keymap_button, (dialog, which) -> deleteKeymap(custom))
              .setNegativeButton(android.R.string.cancel, null)
              .create()
              .show();
          return true;
        });
    category.addPreference(delete);
  }

  /**
   * Adds Export to file and Upload to the SandFly directory, which save the keymap in use, SandFly
   * directory, and Import from file.
   */
  private void addKeymapFileActions(PreferenceCategory category, Context context) {
    if (!ItemFileLauncher.isAvailable()) {
      return;
    }
    Preference export = new Preference(context);
    export.setKey("pref_export_keymap");
    export.setTitle(R.string.item_file_export);
    export.setIconSpaceReserved(false);
    export.setOnPreferenceClickListener(
        preference -> {
          KeyComboManager manager = getKeyComboManager();
          if (!(manager.getKeyComboModel() instanceof NewKeyComboModel model)) {
            return true;
          }
          String name = getKeymapName(keymap);
          // Read now, while the keymap is the one shown.
          String text = ItemFiles.INSTANCE.exportKeymap(context, model, name, manager.getSandFlyKey());
          files.export(name, unused -> text);
          return true;
        });
    category.addPreference(export);
    Preference upload = new Preference(context);
    upload.setKey("pref_upload_keymap");
    upload.setTitle(R.string.directory_upload);
    upload.setIconSpaceReserved(false);
    upload.setOnPreferenceClickListener(
        preference -> {
          KeyComboManager manager = getKeyComboManager();
          if (!(manager.getKeyComboModel() instanceof NewKeyComboModel model)) {
            return true;
          }
          String name = getKeymapName(keymap);
          // Read now, while the keymap is the one shown.
          String text = ItemFiles.INSTANCE.exportKeymap(context, model, name, manager.getSandFlyKey());
          ItemDirectory.upload(this, DirectoryKind.KEYMAP, name, name, null, unused -> text);
          return true;
        });
    category.addPreference(upload);
    Preference directory = new Preference(context);
    directory.setKey("pref_keymap_directory");
    directory.setTitle(R.string.sandfly_directory);
    directory.setIconSpaceReserved(false);
    directory.setFragment(ItemDirectoryFragment.class.getName());
    directory.getExtras().putString(ItemDirectoryFragment.ARG_KIND, DirectoryKind.KEYMAP.getApi());
    category.addPreference(directory);
    Preference imported = new Preference(context);
    imported.setKey("pref_import_keymap");
    imported.setTitle(R.string.item_file_import);
    imported.setIconSpaceReserved(false);
    imported.setOnPreferenceClickListener(
        preference -> {
          files.importFile();
          return true;
        });
    category.addPreference(imported);
  }

  /** Asks for a keymap's name, starting from [current], or suggesting [suggested] when empty. */
  private void askForKeymapName(
      int titleRes, String current, String suggested, Consumer<String> onName) {
    Context context = getContext();
    if (context == null) {
      return;
    }
    EditText field = new KeyboardSafeEditText(context);
    field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
    field.setSingleLine(true);
    if (current.isEmpty()) {
      field.setHint(suggested);
    } else {
      field.setText(current);
      field.setSelection(field.length());
    }
    new AlertDialog.Builder(context)
        .setTitle(titleRes)
        .setView(VoiceProfilesFragment.padded(context, field))
        .setPositiveButton(
            android.R.string.ok,
            (dialog, which) -> {
              String name = field.getText().toString().trim();
              onName.accept(name.isEmpty() ? suggested : name);
            })
        .setNegativeButton(android.R.string.cancel, null)
        .show();
    field.requestFocus();
  }

  /** Makes a keymap named [name] from the shortcuts of the keymap in use, and uses it. */
  private void createKeymap(String name) {
    KeyComboModel model = getKeyComboManager().getKeyComboModel();
    boolean usesSequences =
        model instanceof NewKeyComboModel sequenceModel && sequenceModel.usesSequences();
    // The copy keeps the keymap's SandFly key, which its shortcuts are pressed with.
    @Nullable SandFlyKey sandFlyKey = getKeyComboManager().getSandFlyKey();
    CustomKeymap custom =
        CustomKeymaps.create(
            getContext(),
            name,
            usesSequences,
            sandFlyKey != null ? sandFlyKey : SandFlyKey.META,
            model.getKeyComboMap(),
            model instanceof NewKeyComboModel newModel && newModel.arrowsNavigate(),
            model instanceof NewKeyComboModel plainModel && plainModel.plainKeys());
    // The copy keeps the settings chosen for the keymap; those it takes from the defaults it still
    // takes from them.
    if (model instanceof NewKeyComboModel behaviorModel) {
      KeymapBehaviors.copy(
          getContext(), behaviorModel.getBehavior().getScope(), custom.getScope());
    }
    prefs.edit().putString(getString(R.string.pref_select_keymap_key), custom.getValue()).apply();
    PreferencesActivityUtils.announceText(
        getString(R.string.keycombo_menu_announce_active_keymap, name), getActivity());
  }

  /** Forgets [custom] and uses the default keymap where it was in use. */
  private void deleteKeymap(CustomKeymap custom) {
    CustomKeymaps.delete(getContext(), custom);
    Keymap fallback = Keymap.defaultKeymap();
    prefs
        .edit()
        .putString(getString(R.string.pref_select_keymap_key), getString(fallback.getValueRes()))
        .apply();
    PreferencesActivityUtils.announceText(
        getString(R.string.keycombo_menu_announce_active_keymap, getString(fallback.getNameRes())),
        getActivity());
  }

  /** Updates select keymap preference with available keymaps. */
  private void updateSelectKeymapPreferenceWithAvailableKeymaps() {
    ListPreference keymapPreference = findPreference(getString(R.string.pref_select_keymap_key));
    List<CharSequence> entries = new ArrayList<>();
    List<CharSequence> entryValues = new ArrayList<>();
    for (Keymap available : Keymap.values()) {
      entries.add(getString(available.getNameRes()));
      entryValues.add(getString(available.getValueRes()));
    }
    for (CustomKeymap custom : CustomKeymaps.all(getContext())) {
      entries.add(custom.getName());
      entryValues.add(custom.getValue());
    }
    keymapPreference.setEntries(entries.toArray(new CharSequence[entries.size()]));
    keymapPreference.setEntryValues(entryValues.toArray(new CharSequence[entryValues.size()]));
    keymapPreference.setDefaultValue(getString(Keymap.defaultKeymap().getValueRes()));
  }

  /**
   * Initialize preference UIs.
   *
   * @param root Root element of preference UIs.
   */
  private void initPreferenceUIs(PreferenceGroup root) {
    if (root == null) {
      return;
    }

    final KeyComboModel keyComboModel = getKeyComboManager().getKeyComboModel();
    final String preferenceKeyForTriggerModifier =
        keyComboModel.getPreferenceKeyForTriggerModifier();
    final Map<String, KeyCombo> keyComboMap = keyComboModel.getKeyComboMap();
    for (int i = root.getPreferenceCount() - 1; i >= 0; i--) {
      final Preference preference = root.getPreference(i);
      final String key = preference.getKey();
      if (key != null && preference instanceof KeyboardShortcutDialogPreference) {
        if (!keyComboMap.containsKey(key)) {
          // Hide preference of unavailable key combo on this device.
          root.removePreference(preference);
          if (root.getPreferenceCount() == 0) {
            getPreferenceScreen().removePreference(root);
          }
        } else {
          // Set onPreferenceChangeListener.
          preference.setOnPreferenceChangeListener(preferenceChangeListener);
        }
      } else if ((key != null && key.equals(getString(R.string.pref_select_keymap_key)))
          || (key != null && key.equals(preferenceKeyForTriggerModifier))) {
        // Set onPreferenceChangeListener.
        preference.setOnPreferenceChangeListener(preferenceChangeListener);
      } else if (preference instanceof PreferenceGroup) {
        initPreferenceUIs((PreferenceGroup) preference);
      }
    }
  }

  private void setUpDialogPreference(Consumer<KeyboardShortcutDialogPreference> consumer) {
    forEachDialogPreference(getPreferenceScreen(), consumer);
  }

  private static void forEachDialogPreference(
      PreferenceGroup group, Consumer<KeyboardShortcutDialogPreference> consumer) {
    for (int i = 0; i < group.getPreferenceCount(); i++) {
      Preference preference = group.getPreference(i);
      if (preference instanceof KeyboardShortcutDialogPreference dialogPreference) {
        consumer.accept(dialogPreference);
      } else if (preference instanceof PreferenceGroup childGroup) {
        forEachDialogPreference(childGroup, consumer);
      }
    }
  }

  private void updateDialogAndResetKeymapPreference() {
    resetKeymapPreference.setEnabled(isServiceActive());
    setUpDialogPreference(
        preference ->
            preference.setEnabled(isServiceActive()));
  }

  private boolean isServiceActive() {
    return SandFlyService.isServiceActive();
  }

  /** Enabled or disabled the dialog preference if the state of SandFlyService is changed. */
  SandFlyService.SandFlyServiceStateNotifier.SandFlyServiceStateChangeListener
      serviceStateChangeListener =
          new SandFlyServiceStateChangeListener() {
            @Override
            public void onServiceStateChange(boolean isServiceActive) {
              resetKeymapPreference.setEnabled(isServiceActive);
              Preference keyPracticePreference =
                  isAdded() ? findPreference(getString(R.string.pref_key_practice_key)) : null;
              if (keyPracticePreference != null) {
                keyPracticePreference.setEnabled(isServiceActive);
              }
              setUpDialogPreference(
                  preference -> {
                    preference.setEnabled(isServiceActive);
                    if (isServiceActive) {
                      preference.updateKeyComboManager();
                      preference.onTriggerModifierChanged();
                    }
                  });
            }
          };
}
