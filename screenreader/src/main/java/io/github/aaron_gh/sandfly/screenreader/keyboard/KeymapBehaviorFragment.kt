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
import android.os.Bundle
import androidx.preference.ListPreference
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyBaseFragment

/** Defaults for all keymaps: the settings of Keymap behavior that every keymap takes by default. */
class KeymapBehaviorFragment : SandFlyBaseFragment() {
  public override fun getTitle(): CharSequence = getText(R.string.title_pref_keymap_behavior_all)

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    val context = requireContext()
    // The settings are the screen reader's, in device-protected storage.
    preferenceManager.setStorageDeviceProtected()
    preferenceScreen = preferenceManager.createPreferenceScreen(context)
    KeymapBehaviorPreferences.add(context, preferenceScreen, behavior = null)
  }
}

/** The lists of Keymap behavior, for the keymap in use and for all keymaps. */
object KeymapBehaviorPreferences {
  /**
   * Adds a list for each setting of [behavior] to [group], or for each default for all keymaps where
   * [behavior] is null. Returns the lists by setting.
   */
  @JvmStatic
  fun add(
    context: Context,
    group: PreferenceGroup,
    behavior: KeymapBehavior?,
  ): Map<KeymapSetting, ListPreference> =
    KeymapSetting.entries.associateWith { setting ->
      ListPreference(context).apply {
        key = KeymapBehaviors.prefKey(setting, behavior?.scope ?: KeymapBehaviors.ALL)
        setTitle(setting.titleRes)
        dialogTitle = context.getString(setting.titleRes)
        setDefaultValue(KeymapBehaviors.DEFAULT)
        summary = "%s"
        isIconSpaceReserved = false
        setChoices(context, this, setting, behavior)
        group.addPreference(this)
      }
    }

  /** Shows in [list] the values of [setting], with the default [behavior] takes now. */
  @JvmStatic
  fun setChoices(
    context: Context,
    list: ListPreference,
    setting: KeymapSetting,
    behavior: KeymapBehavior?,
  ) {
    val choices = choices(context, setting)
    val first =
      if (behavior == null) {
        context.getString(R.string.keymap_behavior_each_keymap)
      } else {
        context.getString(
          R.string.keymap_behavior_default,
          nameOf(context, setting, behavior.defaultValue(setting)),
        )
      }
    list.entries = (listOf(first) + choices.map { it.second }).toTypedArray()
    list.entryValues = (listOf(KeymapBehaviors.DEFAULT) + choices.map { it.first }).toTypedArray()
  }

  /** The values of [setting], each with its name. */
  private fun choices(context: Context, setting: KeymapSetting): List<Pair<String, String>> =
    when (setting) {
      KeymapSetting.TEXT_FIELDS ->
        TextFieldEditing.entries.map { it.value to context.getString(it.nameRes) }
      KeymapSetting.KEYS ->
        KeysWithoutSandFlyKey.entries.map { it.value to context.getString(it.nameRes) }
      KeymapSetting.SEQUENCES,
      KeymapSetting.PRESSES ->
        listOf(
          KeymapBehaviors.ON to context.getString(R.string.quick_settings_on),
          KeymapBehaviors.OFF to context.getString(R.string.quick_settings_off),
        )
    }

  private fun nameOf(context: Context, setting: KeymapSetting, value: String): String =
    choices(context, setting).firstOrNull { it.first == value }?.second ?: value

  /**
   * Whether choosing [newValue] for Shortcuts of two keys in a row in [behavior] turns them on where
   * they are off.
   */
  @JvmStatic
  fun turnsSequencesOn(behavior: KeymapBehavior, newValue: Any?): Boolean {
    val value = if (newValue == KeymapBehaviors.DEFAULT) behavior.defaultValue(KeymapSetting.SEQUENCES) else newValue
    return value == KeymapBehaviors.ON && !behavior.sequences
  }

  /**
   * The commands of [model] whose shortcut is the SandFly key + R or + O, which start shortcuts of
   * two keys in a row once those are on.
   */
  @JvmStatic
  fun sequencePrefixCommands(model: KeyComboModel): List<String> =
    model.keyComboMap.entries
      .filter { (_, keys) ->
        keys.isTriggerModifierUsed &&
          keys.modifiers == KeyComboModel.NO_MODIFIER &&
          keys.prefixKeyCode == KeyComboModel.NO_PREFIX_KEY_CODE &&
          keys.keyCode in KeyCombo.SEQUENCE_KEY_COMBO_CODE_PREFIX_KEYS
      }
      .map { it.key }
      .sorted()
}
