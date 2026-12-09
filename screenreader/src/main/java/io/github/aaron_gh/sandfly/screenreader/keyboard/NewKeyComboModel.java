/*
 * Copyright (C) 2025 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.screenreader.keyboard;

import android.content.Context;
import android.view.KeyEvent;
import androidx.annotation.Nullable;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.commands.Commands;
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiConfiguration;
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader;
import io.github.aaron_gh.sandfly.screenreader.utils.SandFlyFeatureSupport;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** The key combo model of the SandFly and VoiceOver keymaps. */
public class NewKeyComboModel implements KeyComboModel {
  public static final String PREF_KEY_PREFIX = "new_key_combo_model";

  private final Context context;
  // TODO: b/407061139 - Consider refactoring the key combo map to use a more efficient data
  // structure; e.g., a static ImmutableMap.
  private final Map<String, KeyCombo> keyComboMap = new TreeMap<>();
  private final KeyComboPersister persister;
  private final Keymap keymap;
  // The user's own keymap, or null for a built-in one.
  @Nullable private final CustomKeymap customKeymap;
  // A custom keymap's shortcuts as it was made, which are its defaults.
  @Nullable private final KeyComboPersister originalPersister;
  private final SandFlyKey sandFlyKey;
  // Default shortcuts as pressed with the chosen SandFly key, by key, and the ones given out.
  private final Map<String, KeyCombo> defaultKeyCombos = new HashMap<>();
  private final Set<KeyCombo> givenDefaultKeyCombos = new HashSet<>();
  // Shortcuts saved before this model was made.
  private final Set<KeyCombo> savedKeyCombos = new HashSet<>();
  // Made again when shortcuts change: the default of Start editing text fields follows whether the
  // arrow keys alone move by item.
  private KeymapBehavior behavior;

  public NewKeyComboModel(Context context) {
    this(context, Keymap.SANDFLY);
  }

  public NewKeyComboModel(Context context, Keymap keymap) {
    this(context, keymap, /* customKeymap= */ null);
  }

  /** Makes the model of [customKeymap], which any SandFly key can be used with. */
  public NewKeyComboModel(Context context, CustomKeymap customKeymap) {
    this(context, Keymap.SANDFLY, customKeymap);
  }

  private NewKeyComboModel(
      Context context, Keymap keymap, @Nullable CustomKeymap customKeymap) {
    this.context = context;
    this.keymap = keymap;
    this.customKeymap = customKeymap;
    behavior = KeymapBehaviors.of(context, keymap, customKeymap);
    if (customKeymap != null) {
      sandFlyKey = customKeymap.sandFlyKey(context);
      persister = new KeyComboPersister(context, customKeymap.getPersisterPrefix());
      originalPersister = new KeyComboPersister(context, customKeymap.getOriginalPersisterPrefix());
    } else {
      sandFlyKey = keymap.sandFlyKey(context);
      KeymapDefaultsUpdate.update(context, keymap, sandFlyKey, keymap.persisterPrefix(sandFlyKey));
      persister = new KeyComboPersister(context, keymap.persisterPrefix(sandFlyKey));
      originalPersister = null;
    }
    moveBrowseModeToggle();
    // A default new to this version doesn't take keys the user or an earlier version gave a command.
    for (String key : persister.keysStartingWith("")) {
      KeyCombo keyCombo = persister.getKeyCombo(key);
      if (keyCombo.getKeyComboCode() != KEY_COMBO_CODE_UNASSIGNED) {
        savedKeyCombos.add(keyCombo);
      }
    }

    addKeyCombos();
    addCommandShortcuts();
    // The defaults just saved can move by item with the arrow keys.
    refreshBehavior();
  }

  /** Reads the keymap's settings again, whose defaults follow its shortcuts. */
  public void refreshBehavior() {
    behavior = KeymapBehaviors.of(context, keymap, customKeymap);
  }

  @Override
  public int getTriggerModifier() {
    return sandFlyKey.getModifiers();
  }

  /** Returns the key keymap shortcuts are pressed with. */
  public SandFlyKey getSandFlyKey() {
    return sandFlyKey;
  }

  /** Returns the built-in keymap, or the SandFly keymap for a custom one. */
  public Keymap getKeymap() {
    return keymap;
  }

  /** Returns the user's own keymap this model is, or null. */
  @Nullable
  public CustomKeymap getCustomKeymap() {
    return customKeymap;
  }

  /** Returns the settings of how the keymap's keys work. */
  public KeymapBehavior getBehavior() {
    return behavior;
  }

  /**
   * Returns whether arrow keys and other shortcuts without the SandFly key move SandFly focus
   * anywhere but in a text field being edited, and Enter clicks it, as in NVDA.
   */
  public boolean arrowsNavigate() {
    return behavior.getKeys().getArrowsNavigate();
  }

  /**
   * Returns whether the keymap works as the keymaps for keyboards without Ctrl, Meta or arrow keys:
   * its shortcuts without the SandFly key work outside text fields being typed into, and the SandFly
   * key with one of them does the same anywhere.
   */
  public boolean plainKeys() {
    return behavior.getKeys().getPlainKeys();
  }

  /** Returns whether shortcuts without the SandFly key work outside browse mode. */
  public boolean keysWorkOutsideBrowseMode() {
    return behavior.getKeys().getOutsideBrowseMode();
  }

  /** Returns whether SandFly key + R or O starts a shortcut of two keys one after the other. */
  public boolean usesSequences() {
    return behavior.getSequences();
  }

  /**
   * Returns whether shortcuts can be modifier keys pressed alone, keys pressed twice and keys held
   * down.
   */
  public boolean usesPresses() {
    return behavior.getPresses();
  }

  @Override
  public void notifyTriggerModifierChanged() {
    // KeyComboManager makes a new model for a new SandFly key, whose shortcuts are kept apart.
  }

  @Override
  public String getPreferenceKeyForTriggerModifier() {
    return customKeymap != null ? customKeymap.getSandFlyKeyPref() : keymap.getSandFlyKeyPref();
  }

  @Override
  public Map<String, KeyCombo> getKeyComboMap() {
    return keyComboMap;
  }

  @Nullable
  @Override
  public String getKeyForKeyCombo(KeyCombo keyCombo) {
    if (keyCombo.getKeyComboCode() == KEY_COMBO_CODE_UNASSIGNED) {
      return null;
    }

    for (Map.Entry<String, KeyCombo> entry : keyComboMap.entrySet()) {
      if (entry.getValue().equals(keyCombo)) {
        return entry.getKey();
      }
    }

    return null;
  }

  @Override
  public KeyCombo getKeyComboForKey(@Nullable String key) {
    if (key != null && keyComboMap.containsKey(key)) {
      return keyComboMap.get(key);
    } else {
      return new KeyCombo();
    }
  }

  @Override
  public KeyCombo getDefaultKeyCombo(@Nullable String key) {
    if (key == null) {
      return new KeyCombo();
    }
    KeyCombo keyCombo = defaultKeyCombos.get(key);
    if (keyCombo != null) {
      return keyCombo;
    }
    return adaptedDefaultKeyCombo(key);
  }

  /** Returns the default shortcut of [key] as pressed with the chosen SandFly key. */
  private KeyCombo adaptedDefaultKeyCombo(String key) {
    // A custom keymap's defaults are its shortcuts as it was made, pressed as they were.
    if (originalPersister != null) {
      return originalPersister.contains(key) ? originalPersister.getKeyCombo(key) : new KeyCombo();
    }
    KeyCombo keyCombo = getNativeDefaultKeyCombo(key);
    // Two keys held together, such as Ctrl + Alt, can't be pressed twice: browse mode turns on and
    // off with SandFly key + Q instead.
    if (keyCombo.isSandFlyKeyPressedTwice() && !sandFlyKey.getCanBePressedTwice()) {
      return new KeyCombo(
          NO_MODIFIER, NO_PREFIX_KEY_CODE, KeyEvent.KEYCODE_Q, /* triggerModifierUsed= */ true);
    }
    // A keymap's own fallback where the SandFly key makes two defaults the same keys.
    if (keymap.getDefaults() != null) {
      return keymap.getDefaults().defaultKeyCombo(context, key, keymap.getNativeKey(), sandFlyKey);
    }
    return SandFlyKey.adapt(keyCombo, keymap.getNativeKey(), sandFlyKey);
  }

  /**
   * Returns the default shortcut of [key] as pressed with the chosen SandFly key. Where two
   * defaults become the same keys with it, the first keeps them and the later one is unassigned.
   */
  private KeyCombo giveDefaultKeyCombo(String key) {
    KeyCombo keyCombo = defaultKeyCombos.get(key);
    if (keyCombo != null) {
      return keyCombo;
    }
    keyCombo = adaptedDefaultKeyCombo(key);
    if (keyCombo.getKeyComboCode() != KEY_COMBO_CODE_UNASSIGNED
        && (!givenDefaultKeyCombos.add(keyCombo)
            || (!persister.contains(key) && savedKeyCombos.contains(keyCombo)))) {
      keyCombo = new KeyCombo();
    }
    defaultKeyCombos.put(key, keyCombo);
    return keyCombo;
  }

  /** Returns the default shortcut of [key] as written for the keymap's own SandFly key. */
  private KeyCombo getNativeDefaultKeyCombo(String key) {
    if (keymap.getDefaults() != null) {
      return keymap.getDefaults().defaultKeyCombo(context, key);
    }

    if (key.equals(context.getString(R.string.keycombo_shortcut_perform_click))) {
      return new KeyCombo(
          NO_MODIFIER, NO_PREFIX_KEY_CODE, KeyEvent.KEYCODE_SPACE, /* triggerModifierUsed= */ true);
    }

    // Every key goes to Android, or to SandFly again.
    if (key.equals(context.getString(R.string.keycombo_shortcut_toggle_keyboard_input))) {
      return new KeyCombo(
          KeyEvent.META_SHIFT_ON,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_K,
          /* triggerModifierUsed= */ true);
    }

    // Browse mode turns on and off with the SandFly key pressed twice.
    if (key.equals(context.getString(R.string.keycombo_shortcut_other_toggle_browse_mode_extra))) {
      return KeyCombo.sandFlyKeyPressedTwice();
    }

    if (key.equals(context.getString(R.string.keycombo_shortcut_perform_long_click))) {
      return new KeyCombo(
          KeyEvent.META_SHIFT_ON,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_SPACE,
          /* triggerModifierUsed= */ true);
    }

    if (FeatureFlagReader.enableDoubleClickKeyboard(context)) {
      if (key.equals(context.getString(R.string.keycombo_shortcut_perform_double_click))) {
        return new KeyCombo(
            KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_SPACE,
            /* triggerModifierUsed= */ true);
      }
    }

    if (key.equals(context.getString(R.string.keycombo_shortcut_other_read_from_top))) {
      return new KeyCombo(
          KeyEvent.META_CTRL_ON | KeyEvent.META_SHIFT_ON,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_R,
          /* triggerModifierUsed= */ true);
    }

    if (key.equals(context.getString(R.string.keycombo_shortcut_other_read_from_cursor_item))) {
      return new KeyCombo(
          KeyEvent.META_CTRL_ON,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_R,
          /* triggerModifierUsed= */ true);
    }

    if (key.equals(context.getString(R.string.keycombo_shortcut_other_sandfly_context_menu))) {
      return new KeyCombo(
          KeyEvent.META_CTRL_ON,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_M,
          /* triggerModifierUsed= */ true);
    }

    if (key.equals(context.getString(R.string.keycombo_shortcut_other_custom_actions))) {
      return new KeyCombo(
          KeyEvent.META_CTRL_ON,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_A,
          /* triggerModifierUsed= */ true);
    }

    if (key.equals(context.getString(R.string.keycombo_shortcut_other_language_options))) {
      return new KeyCombo(
          KeyEvent.META_CTRL_ON,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_L,
          /* triggerModifierUsed= */ true);
    }

    if (key.equals(context.getString(R.string.keycombo_shortcut_other_toggle_search))) {
      return new KeyCombo(
          KeyEvent.META_CTRL_ON,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_SLASH,
          /* triggerModifierUsed= */ true);
    }

    if (FeatureSupport.supportMediaControls()
        && key.equals(context.getString(R.string.keycombo_shortcut_global_play_pause_media))) {
      return new KeyCombo(
          KeyEvent.META_CTRL_ON,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_ENTER,
          /* triggerModifierUsed= */ true);
    }

    if (key.equals(
        context.getString(R.string.keycombo_shortcut_global_scroll_forward_reading_menu))) {
      return new KeyCombo(
          KeyEvent.META_SHIFT_ON,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_DPAD_RIGHT,
          /* triggerModifierUsed= */ true);
    }

    if (key.equals(
        context.getString(R.string.keycombo_shortcut_global_scroll_backward_reading_menu))) {
      return new KeyCombo(
          KeyEvent.META_SHIFT_ON,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_DPAD_LEFT,
          /* triggerModifierUsed= */ true);
    }

    if (key.equals(
        context.getString(R.string.keycombo_shortcut_global_adjust_reading_setting_next))) {
      return new KeyCombo(
          KeyEvent.META_SHIFT_ON,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_DPAD_DOWN,
          /* triggerModifierUsed= */ true);
    }

    if (key.equals(
        context.getString(R.string.keycombo_shortcut_global_adjust_reading_settings_previous))) {
      return new KeyCombo(
          KeyEvent.META_SHIFT_ON,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_DPAD_UP,
          /* triggerModifierUsed= */ true);
    }

    if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_default))) {
      return new KeyCombo(
          NO_MODIFIER,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_DPAD_RIGHT,
          /* triggerModifierUsed= */ true);
    }

    if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_default))) {
      return new KeyCombo(
          NO_MODIFIER,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_DPAD_LEFT,
          /* triggerModifierUsed= */ true);
    }

    if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_up))) {
      return new KeyCombo(
          NO_MODIFIER,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_DPAD_UP,
          /* triggerModifierUsed= */ true);
    }

    if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_down))) {
      return new KeyCombo(
          NO_MODIFIER,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_DPAD_DOWN,
          /* triggerModifierUsed= */ true);
    }

    if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_first))) {
      return new KeyCombo(
          KeyEvent.META_CTRL_ON,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_DPAD_LEFT,
          /* triggerModifierUsed= */ true);
    }

    if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_last))) {
      return new KeyCombo(
          KeyEvent.META_CTRL_ON,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_DPAD_RIGHT,
          /* triggerModifierUsed= */ true);
    }

    if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_window))) {
      return new KeyCombo(
          KeyEvent.META_ALT_ON | KeyEvent.META_CTRL_ON,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_DPAD_DOWN,
          /* triggerModifierUsed= */ true);
    }

    if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_window))) {
      return new KeyCombo(
          KeyEvent.META_ALT_ON | KeyEvent.META_CTRL_ON,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_DPAD_UP,
          /* triggerModifierUsed= */ true);
    }

    if (FeatureFlagReader.enableContainerNavigationKeyboard(context)) {
      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_container))) {
        return new KeyCombo(
            KeyEvent.META_ALT_ON | KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_DPAD_RIGHT,
            /* triggerModifierUsed= */ true);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_container))) {
        return new KeyCombo(
            KeyEvent.META_ALT_ON | KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_DPAD_LEFT,
            /* triggerModifierUsed= */ true);
      }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // Beginning of the Browse Mode only commands.
    if (FeatureFlagReader.enableBrowseMode(context)) {
      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_character))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_DPAD_RIGHT,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_character))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_DPAD_LEFT,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_word))) {
        return new KeyCombo(
            KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_DPAD_RIGHT,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_word))) {
        return new KeyCombo(
            KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_DPAD_LEFT,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_line))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_DPAD_UP,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_line))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_DPAD_DOWN,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_paragraph))) {
        return new KeyCombo(
            KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_DPAD_UP,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_paragraph))) {
        return new KeyCombo(
            KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_DPAD_DOWN,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_aria_landmark))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_D,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(
          context.getString(R.string.keycombo_shortcut_navigate_previous_aria_landmark))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_D,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_button))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_B,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_button))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_B,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_checkbox))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_X,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_checkbox))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_X,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_combobox))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_C,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_combobox))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_C,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_control))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_F,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_control))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_F,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_edit_field))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_E,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_edit_field))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_E,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_graphic))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_G,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_graphic))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_G,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_heading))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_H,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_heading))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_H,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_heading_1))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_1,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_heading_1))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_1,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_heading_2))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_2,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_heading_2))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_2,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_heading_3))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_3,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_heading_3))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_3,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_heading_4))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_4,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_heading_4))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_4,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_heading_5))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_5,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_heading_5))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_5,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_heading_6))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_6,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_heading_6))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_6,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_link))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_K,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_link))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_K,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_list))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_L,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_list))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_L,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_list_item))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_I,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_list_item))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_I,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_radio))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_R,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_radio))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_R,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_table))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_T,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_table))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_T,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_visited_link))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_V,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(
          context.getString(R.string.keycombo_shortcut_navigate_previous_visited_link))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_V,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_unvisited_link))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_U,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(
          context.getString(R.string.keycombo_shortcut_navigate_previous_unvisited_link))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_U,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_column))) {
        return new KeyCombo(
            KeyEvent.META_ALT_ON | KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_DPAD_RIGHT,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_column))) {
        return new KeyCombo(
            KeyEvent.META_ALT_ON | KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_DPAD_LEFT,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_column_bounds))) {
        return new KeyCombo(
            KeyEvent.META_ALT_ON | KeyEvent.META_CTRL_ON | KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_DPAD_DOWN,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(
          context.getString(R.string.keycombo_shortcut_navigate_previous_column_bounds))) {
        return new KeyCombo(
            KeyEvent.META_ALT_ON | KeyEvent.META_CTRL_ON | KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_DPAD_UP,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_row))) {
        return new KeyCombo(
            KeyEvent.META_ALT_ON | KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_DPAD_DOWN,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_row))) {
        return new KeyCombo(
            KeyEvent.META_ALT_ON | KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_DPAD_UP,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_row_bounds))) {
        return new KeyCombo(
            KeyEvent.META_ALT_ON | KeyEvent.META_CTRL_ON | KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_DPAD_RIGHT,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_previous_row_bounds))) {
        return new KeyCombo(
            KeyEvent.META_ALT_ON | KeyEvent.META_CTRL_ON | KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_DPAD_LEFT,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_navigate_next_table_bounds))) {
        return new KeyCombo(
            KeyEvent.META_ALT_ON | KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_MOVE_END,
            /* triggerModifierUsed= */ false);
      }

      if (key.equals(
          context.getString(R.string.keycombo_shortcut_navigate_previous_table_bounds))) {
        return new KeyCombo(
            KeyEvent.META_ALT_ON | KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_MOVE_HOME,
            /* triggerModifierUsed= */ false);
      }

      if (FeatureFlagReader.enableAnnounceTableHeader(context)) {
        if (key.equals(
            context.getString(R.string.keycombo_shortcut_other_announce_column_header))) {
          return new KeyCombo(
              KeyEvent.META_ALT_ON | KeyEvent.META_CTRL_ON,
              NO_PREFIX_KEY_CODE,
              KeyEvent.KEYCODE_C,
              /* triggerModifierUsed= */ false);
        }
        if (key.equals(context.getString(R.string.keycombo_shortcut_other_announce_row_header))) {
          return new KeyCombo(
              KeyEvent.META_ALT_ON | KeyEvent.META_CTRL_ON,
              NO_PREFIX_KEY_CODE,
              KeyEvent.KEYCODE_R,
              /* triggerModifierUsed= */ false);
        }
      }

      if (FeatureFlagReader.enableSequenceKeyInfra(context)
          && FeatureFlagReader.enableReadCurrentUrl(context)
          && key.equals(context.getString(R.string.keycombo_shortcut_other_read_current_url))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            KeyEvent.KEYCODE_R,
            KeyEvent.KEYCODE_U,
            /* triggerModifierUsed= */ true);
      }
    }
    // End of the Browse Mode only commands.
    ////////////////////////////////////////////////////////////////////////////////////////////////

    if (FeatureFlagReader.enableSpeechVolumeKeyboard(context)) {
      if (key.equals(context.getString(R.string.keycombo_shortcut_global_speech_volume_increase))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_VOLUME_UP,
            /* triggerModifierUsed= */ true);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_global_speech_volume_decrease))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_VOLUME_DOWN,
            /* triggerModifierUsed= */ true);
      }
    }

    if (FeatureFlagReader.enableSpeechPitchKeyboard(context)) {
      if (key.equals(context.getString(R.string.keycombo_shortcut_global_speech_pitch_increase))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_VOLUME_UP,
            /* triggerModifierUsed= */ true);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_global_speech_pitch_decrease))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_VOLUME_DOWN,
            /* triggerModifierUsed= */ true);
      }
    }

    if (FeatureFlagReader.enableSpeechRateKeyboard(context)) {
      if (key.equals(context.getString(R.string.keycombo_shortcut_global_speech_rate_increase))) {
        return new KeyCombo(
            KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_VOLUME_UP,
            /* triggerModifierUsed= */ true);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_global_speech_rate_decrease))) {
        return new KeyCombo(
            KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_VOLUME_DOWN,
            /* triggerModifierUsed= */ true);
      }
    }

    if (FeatureFlagReader.enableResetSpeechSettingsKeyboard(context)) {
      if (key.equals(context.getString(R.string.keycombo_shortcut_global_reset_speech_settings))) {
        return new KeyCombo(
            KeyEvent.META_CTRL_ON | KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_BACKSLASH,
            /* triggerModifierUsed= */ true);
      }
    }

    if (FeatureFlagReader.enableToggleVoiceFeedback(context)) {
      if (key.equals(context.getString(R.string.keycombo_shortcut_global_toggle_voice_feedback))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_VOLUME_MUTE,
            /* triggerModifierUsed= */ true);
      }
    }

    if (key.equals(context.getString(R.string.keycombo_shortcut_other_copy_last_spoken_phrase))) {
      return new KeyCombo(
          KeyEvent.META_CTRL_ON,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_C,
          /* triggerModifierUsed= */ true);
    }

    if (key.equals(context.getString(R.string.keycombo_shortcut_global_hide_or_show_screen))) {
      return new KeyCombo(
          KeyComboModel.NO_MODIFIER,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_BRIGHTNESS_UP,
          /* triggerModifierUsed= */ true);
    }

    if (FeatureFlagReader.enableShowTutorialKeyboard(context)) {
      if (key.equals(context.getString(R.string.keycombo_shortcut_other_show_tutorial))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_0,
            /* triggerModifierUsed= */ true);
      }
    }

    if (FeatureFlagReader.enableToggleBrailleOnScreenOverlay(context)) {
      if (key.equals(
          context.getString(R.string.keycombo_shortcut_other_toggle_braille_on_screen_overlay))) {
        return new KeyCombo(
            KeyEvent.META_CTRL_ON | KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_O,
            /* triggerModifierUsed= */ true);
      }
    }

    if (FeatureFlagReader.enableToggleBrailleContractedMode(context)) {
      if (key.equals(
          context.getString(R.string.keycombo_shortcut_other_toggle_braille_contracted_mode))) {
        return new KeyCombo(
            KeyEvent.META_CTRL_ON | KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_G,
            /* triggerModifierUsed= */ true);
      }
    }

    if (FeatureFlagReader.enableToggleSelection(context)) {
      if (key.equals(context.getString(R.string.keycombo_shortcut_other_toggle_selection))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_S,
            /* triggerModifierUsed= */ true);
      }
    }

    if (FeatureFlagReader.enableToggleSoundFeedback(context)) {
      if (key.equals(context.getString(R.string.keycombo_shortcut_global_toggle_sound_feedback))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_E,
            /* triggerModifierUsed= */ true);
      }
    }

    if (FeatureFlagReader.enableCyclePunctuationVerbosityKeyboard(context)) {
      if (key.equals(
          context.getString(R.string.keycombo_shortcut_global_cycle_punctuation_verbosity))) {
        return new KeyCombo(
            KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_P,
            /* triggerModifierUsed= */ true);
      }
    }

    if (FeatureFlagReader.enableShowKeyboardShortcutsDialog(context)) {
      if (key.equals(
          context.getString(R.string.keycombo_shortcut_other_show_keyboard_shortcuts_dialog))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_SLASH,
            /* triggerModifierUsed= */ true);
      }
    }

    if (FeatureFlagReader.enableShowLearnModePageKeyboard(context)) {
      if (key.equals(context.getString(R.string.keycombo_shortcut_global_show_learn_mode_page))) {
        return new KeyCombo(
            KeyComboModel.NO_MODIFIER,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_0,
            /* triggerModifierUsed= */ true);
      }
    }

    if (FeatureFlagReader.enableShowVariousListOnScreenSearch(context)) {
      if (key.equals(context.getString(R.string.keycombo_shortcut_other_show_landmark_list))) {
        return new KeyCombo(
            KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_D,
            /* triggerModifierUsed= */ true);
      }
      if (key.equals(context.getString(R.string.keycombo_shortcut_other_show_link_list))) {
        return new KeyCombo(
            KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_K,
            /* triggerModifierUsed= */ true);
      }
      if (key.equals(context.getString(R.string.keycombo_shortcut_other_show_control_list))) {
        return new KeyCombo(
            KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_F,
            /* triggerModifierUsed= */ true);
      }
      if (key.equals(context.getString(R.string.keycombo_shortcut_other_show_table_list))) {
        return new KeyCombo(
            KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_T,
            /* triggerModifierUsed= */ true);
      }

      if (key.equals(context.getString(R.string.keycombo_shortcut_other_show_heading_list))) {
        return new KeyCombo(
            KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_H,
            /* triggerModifierUsed= */ true);
      }
    }

    if (FeatureFlagReader.enableSequenceKeyInfra(context)) {
      if (FeatureFlagReader.enableAnnounceBatteryState(context)) {
        if (key.equals(
            context.getString(R.string.keycombo_shortcut_global_announce_battery_state))) {
          return new KeyCombo(
              KeyComboModel.NO_MODIFIER,
              KeyEvent.KEYCODE_R,
              KeyEvent.KEYCODE_B,
              /* triggerModifierUsed= */ true);
        }
      }
      if (FeatureFlagReader.enableAnnounceCurrentTimeAndDate(context)) {
        if (key.equals(
            context.getString(R.string.keycombo_shortcut_global_announce_current_time_and_date))) {
          return new KeyCombo(
              KeyComboModel.NO_MODIFIER,
              KeyEvent.KEYCODE_R,
              KeyEvent.KEYCODE_D,
              /* triggerModifierUsed= */ true);
        }
      }
      if (FeatureFlagReader.enableAnnounceCurrentTitle(context)) {
        if (key.equals(
            context.getString(R.string.keycombo_shortcut_global_announce_current_title))) {
          return new KeyCombo(
              KeyComboModel.NO_MODIFIER,
              KeyEvent.KEYCODE_R,
              KeyEvent.KEYCODE_T,
              /* triggerModifierUsed= */ true);
        }
      }
      if (FeatureFlagReader.enableAnnouncePhoneticPronunciation(context)) {
        if (key.equals(
            context.getString(R.string.keycombo_shortcut_global_announce_phonetic_pronunciation))) {
          return new KeyCombo(
              KeyComboModel.NO_MODIFIER,
              KeyEvent.KEYCODE_R,
              KeyEvent.KEYCODE_C,
              /* triggerModifierUsed= */ true);
        }
      }

      if (FeatureFlagReader.enableAnnounceRichTextDescription(context)) {
        if (key.equals(
            context.getString(R.string.keycombo_shortcut_global_announce_rich_text_description))) {
          return new KeyCombo(
              KeyComboModel.NO_MODIFIER,
              KeyEvent.KEYCODE_R,
              KeyEvent.KEYCODE_F,
              /* triggerModifierUsed= */ true);
        }
      }

      if (isScreenOverviewFeatureEnabled()) {
        if (key.equals(context.getString(R.string.keycombo_shortcut_global_screen_overview))) {
          return new KeyCombo(
              KeyComboModel.NO_MODIFIER,
              KeyEvent.KEYCODE_R,
              KeyEvent.KEYCODE_S,
              /* triggerModifierUsed= */ true);
        }
      }
      if (isDescribeImageFeatureEnabled()) {
        if (key.equals(context.getString(R.string.keycombo_shortcut_global_describe_image))) {
          return new KeyCombo(
              KeyComboModel.NO_MODIFIER,
              KeyEvent.KEYCODE_R,
              KeyEvent.KEYCODE_I,
              /* triggerModifierUsed= */ true);
        }
      }
      if (FeatureFlagReader.enableRefocusCurrentNodeKeyboard(context)) {
        if (key.equals(context.getString(R.string.keycombo_shortcut_global_refocus_current_node))) {
          return new KeyCombo(
              KeyComboModel.NO_MODIFIER,
              KeyEvent.KEYCODE_R,
              KeyEvent.KEYCODE_R,
              /* triggerModifierUsed= */ true);
        }
      }
      if (FeatureFlagReader.enableReadLinkUrl(context)) {
        if (key.equals(context.getString(R.string.keycombo_shortcut_other_read_link_url))) {
          return new KeyCombo(
              KeyComboModel.NO_MODIFIER,
              KeyEvent.KEYCODE_R,
              KeyEvent.KEYCODE_L,
              /* triggerModifierUsed= */ true);
        }
      }
      if (FeatureFlagReader.enableOpenSandFlySettingsKeyboard(context)) {
        if (key.equals(
            context.getString(R.string.keycombo_shortcut_other_open_sandfly_settings))) {
          return new KeyCombo(
              KeyComboModel.NO_MODIFIER,
              KeyEvent.KEYCODE_O,
              KeyEvent.KEYCODE_S,
              /* triggerModifierUsed= */ true);
        }
      }
      if (FeatureFlagReader.enableOpenTtsSettingsKeyboard(context)) {
        if (key.equals(context.getString(R.string.keycombo_shortcut_other_open_tts_settings))) {
          return new KeyCombo(
              KeyComboModel.NO_MODIFIER,
              KeyEvent.KEYCODE_O,
              KeyEvent.KEYCODE_T,
              /* triggerModifierUsed= */ true);
        }
      }
      if (FeatureFlagReader.enableReportIssueKeyboard(context)) {
        if (key.equals(context.getString(R.string.keycombo_shortcut_other_report_issue))) {
          return new KeyCombo(
              KeyComboModel.NO_MODIFIER,
              KeyEvent.KEYCODE_O,
              KeyEvent.KEYCODE_I,
              /* triggerModifierUsed= */ true);
        }
      }
    }

    if (FeatureFlagReader.enableToggleKeyComboPassThroughOnce(context)) {
      if (key.equals(
          context.getString(
              R.string.keycombo_shortcut_global_toggle_key_combo_pass_through_once))) {
        return new KeyCombo(
            KeyEvent.META_SHIFT_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_ESCAPE,
            /* triggerModifierUsed= */ true);
      }
    }

    if (FeatureFlagReader.enableCycleTypingEchoKeyboard(context)) {
      if (key.equals(context.getString(R.string.keycombo_shortcut_other_cycle_typing_echo))) {
        return new KeyCombo(
            KeyEvent.META_CTRL_ON,
            NO_PREFIX_KEY_CODE,
            KeyEvent.KEYCODE_2,
            /* triggerModifierUsed= */ true);
      }
    }

    if (FeatureFlagReader.enableOpenVoiceCommands(context)
        && SandFlyFeatureSupport.supportSpeechRecognize()
        && key.equals(context.getString(R.string.keycombo_shortcut_other_open_voice_commands))) {
      return new KeyCombo(
          KeyComboModel.NO_MODIFIER,
          NO_PREFIX_KEY_CODE,
          KeyEvent.KEYCODE_BACKSLASH,
          /* triggerModifierUsed= */ true);
    }

    return new KeyCombo();
  }

  @Override
  public void saveKeyCombo(String key, KeyCombo keyCombo) {
    persister.saveKeyCombo(key, keyCombo);
    keyComboMap.put(key, keyCombo);
    refreshBehavior();
  }

  @Override
  public void clearKeyCombo(String key) {
    saveKeyCombo(key, new KeyCombo());
  }

  @Override
  public boolean isEligibleKeyCombo(KeyCombo keyCombo) {
    if (keyCombo.getKeyComboCode() == KEY_COMBO_CODE_UNASSIGNED) {
      return true;
    }

    if (FeatureFlagReader.enableSequenceKeyInfra(context) && usesSequences()) {
      // Check whether the key combo contains an eligible prefix key if it is a sequence key combo.
      int prefixKeyCode = keyCombo.getPrefixKeyCode();
      if (prefixKeyCode != NO_PREFIX_KEY_CODE
          && (!KeyCombo.SEQUENCE_KEY_COMBO_CODE_PREFIX_KEYS.contains(prefixKeyCode)
              || keyCombo.getModifiers() != NO_MODIFIER
              || !keyCombo.isTriggerModifierUsed())) {
        return false;
      }
    }

    int keyCode = keyCombo.getKeyCode();
    // Do not allow a key combo which consists of only modifiers, or of only the SandFly key.
    if (KeyEvent.isModifierKey(keyCode)
        || keyCode == KeyEvent.KEYCODE_UNKNOWN
        || (sandFlyKey.isHeldKey() && keyCode == sandFlyKey.getKeyCode())) {
      return false;
    }

    // It's not allowed to include the trigger modifier as part of KeyCombo's modifiers.
    if ((keyCombo.getModifiers() & getTriggerModifier()) != 0) {
      return false;
    }

    // Shortcuts while editing are keys without the SandFly key, pressed once, in any keymap.
    if (keyCombo.isWhileEditing()) {
      return !keyCombo.isTriggerModifierUsed()
          && (keyCombo.getModifiers() & KeyCombo.PRESS_TYPES) == 0
          && keyCombo.getPrefixKeyCode() == NO_PREFIX_KEY_CODE;
    }

    // Shortcuts in browse mode are keys without the SandFly key, pressed once or held down, in
    // keymaps whose keys without the SandFly key work outside browse mode too.
    if (keyCombo.isInBrowseMode()) {
      return keysWorkOutsideBrowseMode()
          && !keyCombo.isTriggerModifierUsed()
          && !keyCombo.isWhileEditing()
          && !keyCombo.isPressedTwice()
          && !keyCombo.isModifierKeys()
          && keyCombo.getPrefixKeyCode() == NO_PREFIX_KEY_CODE;
    }

    // Any keys: keys without the SandFly key work where Keys without the SandFly key says.
    return true;
  }

  @Override
  public String getDescriptionOfEligibleKeyCombo() {
    return context.getString(R.string.keycombo_assign_dialog_custom_keymap_instruction);
  }

  private void addKeyCombos() {
    addKeyCombo(context.getString(R.string.keycombo_shortcut_perform_click));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_perform_long_click));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_other_read_from_top));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_other_read_from_cursor_item));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_other_sandfly_context_menu));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_other_custom_actions));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_other_language_options));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_other_toggle_search));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_global_back));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_default));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_default));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_up));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_down));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_first));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_last));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_window));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_window));

    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_character));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_character));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_word));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_word));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_line));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_line));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_paragraph));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_paragraph));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_paragraph_extra));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_paragraph_extra));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_button));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_button));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_control));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_control));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_checkbox));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_radio));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_radio));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_checkbox));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_aria_landmark));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_aria_landmark));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_edit_field));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_edit_field));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_graphic));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_graphic));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_heading));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_heading));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_heading_1));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_heading_1));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_heading_2));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_heading_2));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_heading_3));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_heading_3));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_heading_4));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_heading_4));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_heading_5));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_heading_5));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_heading_6));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_heading_6));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_list_item));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_list_item));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_link));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_link));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_link_extra));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_link_extra));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_list));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_list));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_table));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_table));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_combobox));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_combobox));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_visited_link));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_visited_link));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_unvisited_link));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_unvisited_link));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_focusable_item));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_focusable_item));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_row));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_row));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_column));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_column));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_row_bounds));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_row_bounds));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_column_bounds));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_column_bounds));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_table_bounds));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_table_bounds));

    addKeyCombo(context.getString(R.string.keycombo_shortcut_global_home));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_global_recents));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_global_notifications));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_global_play_pause_media));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_global_scroll_forward_reading_menu));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_global_scroll_backward_reading_menu));
    addKeyCombo(
        context.getString(R.string.keycombo_shortcut_global_adjust_reading_settings_previous));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_global_adjust_reading_setting_next));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_other_copy_last_spoken_phrase));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_other_repeat_last_spoken_phrase));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_global_hide_or_show_screen));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_global_pause_sandfly));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_other_voice_profiles));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_global_previous_voice_profile));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_global_next_voice_profile));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_global_refresh));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_other_toggle_browse_mode_extra));

    if (FeatureFlagReader.enableAnnounceCurrentTimeAndDate(context)) {
      addKeyCombo(
          context.getString(R.string.keycombo_shortcut_global_announce_current_time_and_date));
    }
    if (FeatureFlagReader.enableAnnounceBatteryState(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_global_announce_battery_state));
    }
    if (FeatureFlagReader.enableAnnounceCurrentTitle(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_global_announce_current_title));
    }

    if (FeatureFlagReader.enableAnnouncePhoneticPronunciation(context)) {
      addKeyCombo(
          context.getString(R.string.keycombo_shortcut_global_announce_phonetic_pronunciation));
    }

    if (FeatureFlagReader.enableAnnounceRichTextDescription(context)) {
      addKeyCombo(
          context.getString(R.string.keycombo_shortcut_global_announce_rich_text_description));
    }

    if (FeatureFlagReader.enableAnnounceTableHeader(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_other_announce_column_header));
      addKeyCombo(context.getString(R.string.keycombo_shortcut_other_announce_row_header));
    }
    if (FeatureFlagReader.enableContainerNavigationKeyboard(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_container));
      addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_container));
    }
    if (isScreenOverviewFeatureEnabled()) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_global_screen_overview));
    }
    if (isDescribeImageFeatureEnabled()) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_global_describe_image));
    }
    if (FeatureFlagReader.enableSpeechRateKeyboard(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_global_speech_rate_increase));
      addKeyCombo(context.getString(R.string.keycombo_shortcut_global_speech_rate_decrease));
    }
    if (FeatureFlagReader.enableSpeechVolumeKeyboard(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_global_speech_volume_increase));
      addKeyCombo(context.getString(R.string.keycombo_shortcut_global_speech_volume_decrease));
    }
    if (FeatureFlagReader.enableSpeechPitchKeyboard(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_global_speech_pitch_increase));
      addKeyCombo(context.getString(R.string.keycombo_shortcut_global_speech_pitch_decrease));
    }
    if (FeatureFlagReader.enableToggleSelection(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_other_toggle_selection));
    }
    if (FeatureFlagReader.enableToggleSoundFeedback(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_global_toggle_sound_feedback));
    }
    if (FeatureFlagReader.enableOpenTtsSettingsKeyboard(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_other_open_tts_settings));
    }
    if (FeatureFlagReader.enableResetSpeechSettingsKeyboard(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_global_reset_speech_settings));
    }
    if (FeatureFlagReader.enableOpenSandFlySettingsKeyboard(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_other_open_sandfly_settings));
    }
    if (FeatureFlagReader.enableShowKeyboardShortcutsDialog(context)) {
      addKeyCombo(
          context.getString(R.string.keycombo_shortcut_other_show_keyboard_shortcuts_dialog));
    }
    if (FeatureFlagReader.enableShowTutorialKeyboard(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_other_show_tutorial));
    }
    if (FeatureFlagReader.enableShowLearnModePageKeyboard(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_global_show_learn_mode_page));
    }
    if (FeatureFlagReader.enableToggleVoiceFeedback(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_global_toggle_voice_feedback));
    }
    if (FeatureFlagReader.enableToggleBrailleContractedMode(context)) {
      addKeyCombo(
          context.getString(R.string.keycombo_shortcut_other_toggle_braille_contracted_mode));
    }
    if (FeatureFlagReader.enableToggleBrailleOnScreenOverlay(context)) {
      addKeyCombo(
          context.getString(R.string.keycombo_shortcut_other_toggle_braille_on_screen_overlay));
    }
    if (FeatureFlagReader.enableReportIssueKeyboard(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_other_report_issue));
    }
    if (FeatureFlagReader.enableCyclePunctuationVerbosityKeyboard(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_global_cycle_punctuation_verbosity));
    }
    if (FeatureFlagReader.enableShowVariousListOnScreenSearch(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_other_show_table_list));
      addKeyCombo(context.getString(R.string.keycombo_shortcut_other_show_heading_list));
      addKeyCombo(context.getString(R.string.keycombo_shortcut_other_show_landmark_list));
      addKeyCombo(context.getString(R.string.keycombo_shortcut_other_show_link_list));
      addKeyCombo(context.getString(R.string.keycombo_shortcut_other_show_control_list));
    }
    if (FeatureFlagReader.enableReadCurrentUrl(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_other_read_current_url));
    }
    if (FeatureFlagReader.enableReadLinkUrl(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_other_read_link_url));
    }
    if (FeatureFlagReader.enableToggleKeyComboPassThroughOnce(context)) {
      addKeyCombo(
          context.getString(R.string.keycombo_shortcut_global_toggle_key_combo_pass_through_once));
    }
    if (FeatureFlagReader.enableDoubleClickKeyboard(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_perform_double_click));
    }
    if (FeatureFlagReader.enableCycleTypingEchoKeyboard(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_other_cycle_typing_echo));
    }
    if (FeatureFlagReader.enableRefocusCurrentNodeKeyboard(context)) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_global_refocus_current_node));
    }
    if (FeatureFlagReader.enableOpenVoiceCommands(context)
        && SandFlyFeatureSupport.supportSpeechRecognize()) {
      addKeyCombo(context.getString(R.string.keycombo_shortcut_other_open_voice_commands));
    }

    // Tab between focusable items, object navigation and screen review.
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_next_focusable));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_navigate_previous_focusable));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_object_parent));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_object_first_child));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_object_next));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_object_previous));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_review_previous_line));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_review_current_line));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_review_next_line));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_review_previous_word));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_review_current_word));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_review_next_word));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_review_previous_character));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_review_current_character));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_review_next_character));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_review_top));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_review_bottom));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_review_line_start));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_review_line_end));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_review_click));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_review_long_click));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_review_move_to_focus));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_focus_review_cursor));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_review_cursor_on));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_review_cursor_off));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_recognize_screen_text));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_toggle_pass_keys_to_app));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_toggle_keyboard_input));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_toggle_key_practice));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_touch_hold_focus));
    addKeyCombo(context.getString(R.string.keycombo_shortcut_split_screen));
  }

  /**
   * Browse mode had two shortcuts: the SandFly key pressed twice, which couldn't be changed, and
   * SandFly key + Q. They are one now. Where the first was saved and the second is still SandFly key
   * + Q or unassigned, the SandFly key pressed twice takes its place.
   */
  private void moveBrowseModeToggle() {
    String oldKey = context.getString(R.string.keycombo_shortcut_other_toggle_browse_mode);
    String key = context.getString(R.string.keycombo_shortcut_other_toggle_browse_mode_extra);
    KeyCombo plusQ =
        new KeyCombo(NO_MODIFIER, NO_PREFIX_KEY_CODE, KeyEvent.KEYCODE_Q, /* triggerModifierUsed= */ true);
    for (KeyComboPersister saved :
        originalPersister == null
            ? java.util.List.of(persister)
            : java.util.List.of(persister, originalPersister)) {
      if (!saved.contains(oldKey)) {
        continue;
      }
      boolean twice = saved.getKeyCombo(oldKey).isSandFlyKeyPressedTwice();
      saved.remove(oldKey);
      if (!twice) {
        continue;
      }
      KeyCombo current = saved.contains(key) ? saved.getKeyCombo(key) : new KeyCombo();
      if (current.equals(plusQ) || current.getKeyComboCode() == KEY_COMBO_CODE_UNASSIGNED) {
        if (originalPersister == null) {
          // The keymap's default, the SandFly key pressed twice where it can be, takes its place.
          saved.remove(key);
        } else {
          saved.saveKeyCombo(key, KeyCombo.sandFlyKeyPressedTwice());
        }
      }
    }
  }

  /** Adds the keyboard shortcuts set for commands that have no keyboard action of their own. */
  private void addCommandShortcuts() {
    // A custom keymap's shortcuts as it was made move too, so that its defaults match.
    if (originalPersister != null) {
      moveCommandShortcutsToActions(originalPersister);
    }
    moveCommandShortcutsToActions(persister);
    for (String key : persister.keysStartingWith(Commands.SHORTCUT_KEY_PREFIX)) {
      keyComboMap.put(key, persister.getKeyCombo(key));
    }
    // Commands the keymap gives a shortcut, such as Lock or unlock touch in the keyboard phone
    // keymap, have it until it is changed.
    if (keymap.getDefaults() != null && originalPersister == null) {
      for (String key : keymap.getDefaults().commandKeys(context)) {
        if (!keyComboMap.containsKey(key)) {
          addKeyCombo(key);
        }
      }
    }
  }

  /**
   * Moves the shortcuts [saved] keeps under commands that have a keyboard action to the action's
   * key, where settings show them.
   */
  private void moveCommandShortcutsToActions(KeyComboPersister saved) {
    for (String key : saved.keysStartingWith(Commands.SHORTCUT_KEY_PREFIX)) {
      @Nullable String actionKey = actionKeyOfCommandShortcut(key);
      if (actionKey == null || !keyComboMap.containsKey(actionKey)) {
        continue;
      }
      KeyCombo keyCombo = saved.getKeyCombo(key);
      if (keyCombo.getKeyComboCode() != KEY_COMBO_CODE_UNASSIGNED) {
        saved.saveKeyCombo(actionKey, keyCombo);
        if (saved == persister) {
          keyComboMap.put(actionKey, keyCombo);
        }
      }
      saved.remove(key);
      if (saved == originalPersister) {
        // Defaults were read before the move.
        defaultKeyCombos.remove(actionKey);
      }
    }
  }

  /**
   * Returns the key of the keyboard action of the command whose shortcut is saved under [key], for
   * commands that earlier versions kept shortcuts for under the command, or null.
   */
  @Nullable
  private String actionKeyOfCommandShortcut(String key) {
    @Nullable String value = Commands.valueOfShortcutKey(key);
    if (value == null) {
      return null;
    }
    // Open keyboard shortcuts settings, saved as the prefix alone before it had a key.
    if (value.equals(Commands.KEYBOARD_PREFIX)) {
      return context.getString(R.string.keycombo_shortcut_open_manage_keyboard_shortcuts);
    }
    // A command only the keyboard code performs.
    if (value.startsWith(Commands.KEYBOARD_PREFIX)) {
      return value.substring(Commands.KEYBOARD_PREFIX.length());
    }
    // A command that got a keyboard action later.
    if (value.equals(context.getString(R.string.shortcut_value_repeat_last_spoken_phrase))) {
      return context.getString(R.string.keycombo_shortcut_other_repeat_last_spoken_phrase);
    }
    return null;
  }

  private void addKeyCombo(String key) {
    KeyCombo defaultKeyCombo = giveDefaultKeyCombo(key);
    if (!persister.contains(key)) {
      persister.saveKeyCombo(key, defaultKeyCombo);
    }

    KeyCombo keyCombo = persister.getKeyCombo(key);
    keyComboMap.put(key, keyCombo);
  }

  private boolean isScreenOverviewFeatureEnabled() {
    return GeminiConfiguration.screenOverviewEnabled(context)
        && FeatureFlagReader.enableScreenOverview(context)
        && FeatureSupport.supportTakeScreenshotByWindow();
  }

  private boolean isDescribeImageFeatureEnabled() {
    return GeminiConfiguration.isServerSideGeminiImageCaptioningEnabled(context)
        && FeatureFlagReader.enableDescribeImage(context)
        && FeatureSupport.supportTakeScreenshotByWindow();
  }
}
