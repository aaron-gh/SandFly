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
package io.github.aaron_gh.sandfly.screenreader.keyboard

import android.content.Context
import android.content.SharedPreferences
import android.view.KeyEvent
import androidx.annotation.StringRes
import androidx.core.content.edit
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils

/** When a text field reached with the keyboard starts taking typed text and its keys. */
enum class TextFieldEditing(val value: String, @StringRes val nameRes: Int) {
  /** Moving SandFly focus to the field gives it input focus. */
  ON_REACHING("on_reaching", R.string.text_field_editing_on_reaching),
  /**
   * Tab, Shift + Tab and activation start editing; other keys read the field and move past it.
   */
  ON_TAB_OR_ACTIVATION("on_tab_or_activation", R.string.text_field_editing_on_tab_or_activation),
  /** Only activation, or typing into the field, starts editing. */
  ON_ACTIVATION("on_activation", R.string.text_field_editing_on_activation);

  companion object {
    @JvmStatic fun of(value: String?): TextFieldEditing? = entries.firstOrNull { it.value == value }
  }
}

/** Where shortcuts pressed without the SandFly key work, and what else such keys do. */
enum class KeysWithoutSandFlyKey(val value: String, @StringRes val nameRes: Int) {
  /** Only in browse mode, as in the SandFly and VoiceOver keymaps. */
  BROWSE_MODE("browse_mode", R.string.keycombo_only_in_browse_mode),
  /**
   * Anywhere except in a text field being edited, where shortcuts with Ctrl or Alt still work, as
   * in keymaps copied from the SandFly and VoiceOver keymaps.
   */
  OUTSIDE_EDITING("outside_editing", R.string.keys_without_sandfly_key_outside_editing),
  /**
   * Anywhere except in a text field being edited; Enter clicks SandFly focus, as in the NVDA, JAWS
   * and Orca keymaps.
   */
  DESKTOP("desktop", R.string.keys_without_sandfly_key_desktop),
  /**
   * As in the keyboard phone keymaps: anywhere except while typing, and the SandFly key with such a
   * shortcut runs it anywhere.
   */
  KEYBOARD_PHONE("keyboard_phone", R.string.keys_without_sandfly_key_keyboard_phone);

  /** Whether arrow keys and other shortcuts without the SandFly key move SandFly focus anywhere. */
  val arrowsNavigate: Boolean
    get() = this == DESKTOP || this == KEYBOARD_PHONE

  /** Whether the keymap works as the keyboard phone keymaps do. */
  val plainKeys: Boolean
    get() = this == KEYBOARD_PHONE

  /** Whether shortcuts without the SandFly key work outside browse mode. */
  val outsideBrowseMode: Boolean
    get() = this != BROWSE_MODE

  companion object {
    @JvmStatic
    fun of(value: String?): KeysWithoutSandFlyKey? = entries.firstOrNull { it.value == value }

    /** The setting a keymap with these properties has until changed. */
    @JvmStatic
    fun ownDefault(arrowsNavigate: Boolean, plainKeys: Boolean, custom: Boolean) =
      when {
        plainKeys -> KEYBOARD_PHONE
        arrowsNavigate -> DESKTOP
        custom -> OUTSIDE_EDITING
        else -> BROWSE_MODE
      }
  }
}

/** The settings of how the keys of a keymap work, which every keymap has. */
enum class KeymapSetting(val id: String, @StringRes val titleRes: Int) {
  TEXT_FIELDS("text_fields", R.string.title_pref_text_field_editing),
  KEYS("keys", R.string.title_pref_keys_without_sandfly_key),
  SEQUENCES("sequences", R.string.title_pref_key_sequences),
  PRESSES("presses", R.string.title_pref_key_presses),
}

/**
 * The settings of one keymap. Each is the keymap's own value where the user chose one, otherwise
 * the value chosen in Defaults for all keymaps, otherwise the keymap's own default.
 */
class KeymapBehavior
internal constructor(
  private val prefs: SharedPreferences,
  /** The part of the setting keys that names the keymap. */
  val scope: String,
  /** The keymap's own defaults. */
  val ownDefaults: Defaults,
) {
  /** The values a keymap has until the user chooses others. */
  data class Defaults(
    val textFields: TextFieldEditing,
    val keys: KeysWithoutSandFlyKey,
    val sequences: Boolean,
    val presses: Boolean,
  ) {
    /** The value of [setting], as saved. */
    fun valueOf(setting: KeymapSetting): String =
      when (setting) {
        KeymapSetting.TEXT_FIELDS -> textFields.value
        KeymapSetting.KEYS -> keys.value
        KeymapSetting.SEQUENCES -> booleanValue(sequences)
        KeymapSetting.PRESSES -> booleanValue(presses)
      }
  }

  val textFields: TextFieldEditing
    get() = TextFieldEditing.of(value(KeymapSetting.TEXT_FIELDS)) ?: ownDefaults.textFields

  val keys: KeysWithoutSandFlyKey
    get() = KeysWithoutSandFlyKey.of(value(KeymapSetting.KEYS)) ?: ownDefaults.keys

  /** Whether SandFly key + R or O starts a shortcut of two keys one after the other. */
  val sequences: Boolean
    get() = booleanOf(value(KeymapSetting.SEQUENCES)) ?: ownDefaults.sequences

  /**
   * Whether shortcuts can be modifier keys pressed alone, keys pressed twice and keys held down, and
   * the shortcut dialog records them so.
   */
  val presses: Boolean
    get() = booleanOf(value(KeymapSetting.PRESSES)) ?: ownDefaults.presses

  /** The saved value of [setting]: the keymap's own, else the one for all keymaps, else null. */
  fun value(setting: KeymapSetting): String? =
    ownValue(setting) ?: KeymapBehaviors.sharedValue(prefs, setting)

  /** The value the user chose for [setting] in this keymap, or null. */
  fun ownValue(setting: KeymapSetting): String? =
    prefs.getString(KeymapBehaviors.prefKey(setting, scope), null)?.takeIf {
      it != KeymapBehaviors.DEFAULT
    }

  /** The value [setting] has where the keymap takes the default: for all keymaps, or its own. */
  fun defaultValue(setting: KeymapSetting): String =
    KeymapBehaviors.sharedValue(prefs, setting) ?: ownDefaults.valueOf(setting)

  private companion object {
    fun booleanOf(value: String?): Boolean? =
      when (value) {
        KeymapBehaviors.ON -> true
        KeymapBehaviors.OFF -> false
        else -> null
      }
  }
}

private fun booleanValue(on: Boolean): String = if (on) KeymapBehaviors.ON else KeymapBehaviors.OFF

/** Where the settings of every keymap and the defaults for all keymaps are saved. */
object KeymapBehaviors {
  /** The start of the setting keys, which settings sync keeps with the keymaps. */
  const val PREF_PREFIX = "pref_keymap_behavior_"

  /** The scope of the defaults for all keymaps. */
  const val ALL = "all"

  /** The value of a keymap's setting that takes the default. */
  const val DEFAULT = "default"

  const val ON = "on"
  const val OFF = "off"

  @JvmStatic fun prefKey(setting: KeymapSetting, scope: String): String = PREF_PREFIX + setting.id + "_" + scope

  /** The part of the setting keys that names [keymap], or [custom] where it is one. */
  @JvmStatic
  fun scopeOf(context: Context, keymap: Keymap, custom: CustomKeymap?): String =
    custom?.scope ?: context.getString(keymap.valueRes)

  /**
   * The defaults of [keymap], or of [custom] where it is one. [arrowsMoveItems] is whether Right
   * Arrow or Left Arrow alone moves to the next or previous item in it: text fields then start
   * editing on Tab or activation, as with arrow key navigation, so that the arrow keys move on past
   * them (report 897).
   */
  @JvmStatic
  @JvmOverloads
  fun ownDefaults(
    keymap: Keymap,
    custom: CustomKeymap?,
    arrowsMoveItems: Boolean = false,
  ): KeymapBehavior.Defaults {
    val arrowsNavigate = custom?.arrowsNavigate ?: keymap.arrowsNavigate
    val plainKeys = custom?.plainKeys ?: keymap.plainKeys
    return KeymapBehavior.Defaults(
      textFields =
        when {
          plainKeys -> TextFieldEditing.ON_ACTIVATION
          arrowsMoveItems -> TextFieldEditing.ON_TAB_OR_ACTIVATION
          else -> TextFieldEditing.ON_REACHING
        },
      keys = KeysWithoutSandFlyKey.ownDefault(arrowsNavigate, plainKeys, custom != null),
      sequences = custom?.usesSequences ?: keymap.usesSequences,
      presses = plainKeys,
    )
  }

  /** The settings of [keymap], or of [custom] where it is one. */
  @JvmStatic
  fun of(context: Context, keymap: Keymap, custom: CustomKeymap?): KeymapBehavior =
    KeymapBehavior(
      prefs(context),
      scopeOf(context, keymap, custom),
      ownDefaults(keymap, custom, arrowsMoveItems(context, keymap, custom)),
    )

  /** The commands that move to the next or previous item, by the reading control or by item. */
  private val ITEM_MOVES =
    intArrayOf(
      R.string.keycombo_shortcut_navigate_next,
      R.string.keycombo_shortcut_navigate_previous,
      R.string.keycombo_shortcut_navigate_next_default,
      R.string.keycombo_shortcut_navigate_previous_default,
    )

  /**
   * Whether Right Arrow or Left Arrow alone, without the SandFly key or another modifier, is a
   * saved shortcut of [keymap], or of [custom] where it is one, that moves to the next or previous
   * item.
   */
  @JvmStatic
  fun arrowsMoveItems(context: Context, keymap: Keymap, custom: CustomKeymap?): Boolean {
    val persister =
      KeyComboPersister(
        context,
        custom?.persisterPrefix ?: keymap.persisterPrefix(keymap.sandFlyKey(context)),
      )
    return ITEM_MOVES.any { isPlainArrow(persister.getKeyCombo(context.getString(it))) }
  }

  private fun isPlainArrow(keys: KeyCombo): Boolean =
    !keys.isTriggerModifierUsed &&
      keys.modifiers == KeyComboModel.NO_MODIFIER &&
      keys.prefixKeyCode == KeyComboModel.NO_PREFIX_KEY_CODE &&
      (keys.keyCode == KeyEvent.KEYCODE_DPAD_RIGHT || keys.keyCode == KeyEvent.KEYCODE_DPAD_LEFT)

  /** The settings of the keymap in use. */
  @JvmStatic
  fun inUse(context: Context): KeymapBehavior {
    val value = prefs(context).getString(context.getString(R.string.pref_select_keymap_key), null)
    return of(context, Keymap.of(context, value), CustomKeymaps.of(context, value))
  }

  /** The value of [setting] chosen for all keymaps, or null where each keymap has its own. */
  @JvmStatic
  fun sharedValue(prefs: SharedPreferences, setting: KeymapSetting): String? =
    prefs.getString(prefKey(setting, ALL), null)?.takeIf { it != DEFAULT }

  /** Forgets the values chosen for the keymap of [scope], which then takes the defaults. */
  @JvmStatic
  fun clear(context: Context, scope: String) {
    prefs(context).edit { KeymapSetting.entries.forEach { remove(prefKey(it, scope)) } }
  }

  /** Gives the keymap of [to] the values chosen for the keymap of [from]. */
  @JvmStatic
  fun copy(context: Context, from: String, to: String) {
    val prefs = prefs(context)
    prefs.edit {
      for (setting in KeymapSetting.entries) {
        val value = prefs.getString(prefKey(setting, from), null)
        if (value == null || value == DEFAULT) remove(prefKey(setting, to))
        else putString(prefKey(setting, to), value)
      }
    }
  }

  /** The values chosen for the keymap of [scope], by setting ID, for keymap files. */
  @JvmStatic
  fun ownValues(context: Context, scope: String): Map<String, String> {
    val prefs = prefs(context)
    return KeymapSetting.entries
      .mapNotNull { setting ->
        prefs.getString(prefKey(setting, scope), null)?.takeIf { it != DEFAULT }?.let {
          setting.id to it
        }
      }
      .toMap()
  }

  /** Saves [values], by setting ID, for the keymap of [scope]; others take the defaults. */
  @JvmStatic
  fun setOwnValues(context: Context, scope: String, values: Map<String, String>) {
    prefs(context).edit {
      for (setting in KeymapSetting.entries) {
        val value = values[setting.id]?.takeIf { isValid(setting, it) }
        if (value == null) remove(prefKey(setting, scope)) else putString(prefKey(setting, scope), value)
      }
    }
  }

  /** Whether [value] is a value of [setting]. */
  @JvmStatic
  fun isValid(setting: KeymapSetting, value: String): Boolean =
    when (setting) {
      KeymapSetting.TEXT_FIELDS -> TextFieldEditing.of(value) != null
      KeymapSetting.KEYS -> KeysWithoutSandFlyKey.of(value) != null
      KeymapSetting.SEQUENCES,
      KeymapSetting.PRESSES -> value == ON || value == OFF
    }

  private fun prefs(context: Context): SharedPreferences =
    SharedPreferencesUtils.getSharedPreferences(context)
}
