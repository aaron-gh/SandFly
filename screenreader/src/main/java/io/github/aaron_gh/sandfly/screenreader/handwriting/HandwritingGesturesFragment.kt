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
package io.github.aaron_gh.sandfly.screenreader.handwriting

import android.os.Bundle
import androidx.preference.ListPreference
import androidx.preference.Preference
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.commands.CommandPicker
import io.github.aaron_gh.sandfly.screenreader.commands.Commands
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyBaseFragment

/**
 * Typing > Handwriting keyboard gestures: what each gesture of the handwriting keyboard runs, an
 * action of the keyboard or a SandFly command. The keyboard reads them as it opens.
 */
class HandwritingGesturesFragment : SandFlyBaseFragment(R.xml.handwriting_gestures_preferences) {
  public override fun getTitle(): CharSequence = getText(R.string.title_pref_handwriting_gestures)

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    super.onCreatePreferences(savedInstanceState, rootKey)
    for (gesture in HandwritingGesture.entries) {
      val preference = findPreference<ListPreference>(gesture.key) ?: continue
      preference.summaryProvider =
        Preference.SummaryProvider<ListPreference> { summaryOf(it) }
    }
  }

  override fun onResume() {
    super.onResume()
    // Settings > Commands > a command can change the gestures meanwhile.
    val prefs = preferenceManager.sharedPreferences ?: return
    for (gesture in HandwritingGesture.entries) {
      val preference = findPreference<ListPreference>(gesture.key) ?: continue
      val stored = prefs.getString(gesture.key, null) ?: HandwritingGestures.defaultAction(gesture).value
      if (preference.value != stored) preference.value = stored
    }
  }

  override fun onDisplayPreferenceDialog(preference: Preference) {
    val gesture = HandwritingGesture.entries.firstOrNull { it.key == preference.key }
    if (gesture == null || preference !is ListPreference) {
      super.onDisplayPreferenceDialog(preference)
      return
    }
    choose(preference)
  }

  /** The action or the name of the command that [preference] runs. */
  private fun summaryOf(preference: ListPreference): CharSequence? =
    when (val binding = HandwritingBinding.fromStored(preference.value)) {
      is HandwritingBinding.Command -> Commands.label(requireContext(), binding.value) ?: binding.value
      else -> preference.entry
    }

  /**
   * Asks for what the gesture of [preference] runs: an action of the keyboard, or SandFly command,
   * which then asks for the command in the lists of SandFly commands.
   */
  private fun choose(preference: ListPreference) {
    val context = requireContext()
    val actions = HandwritingAction.entries
    val items: List<CharSequence> =
      actions.map { context.getString(it.title) } + context.getString(R.string.handwriting_action_command)
    val checked =
      when (val binding = HandwritingBinding.fromStored(preference.value)) {
        is HandwritingBinding.Action -> actions.indexOf(binding.action)
        is HandwritingBinding.Command -> actions.size
        null -> -1
      }
    MaterialAlertDialogBuilder(context)
      .setTitle(preference.title)
      .setSingleChoiceItems(items.toTypedArray(), checked) { dialog, which ->
        dialog.dismiss()
        if (which < actions.size) {
          preference.value = HandwritingBinding.Action(actions[which]).stored
        } else {
          CommandPicker.chooseInDialogs(requireActivity()) { command ->
            if (isAdded) preference.value = HandwritingBinding.Command(command.value).stored
          }
        }
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }
}
