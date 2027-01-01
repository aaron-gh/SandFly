/*
 * Copyright 2027 SandFly contributors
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
package io.github.aaron_gh.sandfly.screenreader.commands

import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreference
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreferenceCategory
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.handwriting.HandwritingBinding
import io.github.aaron_gh.sandfly.screenreader.handwriting.HandwritingGesture
import io.github.aaron_gh.sandfly.screenreader.handwriting.HandwritingGestures
import io.github.aaron_gh.sandfly.screenreader.preference.PreferencesActivityUtils
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils

/**
 * The Handwriting keyboard gestures section of a command's screen in Settings > Commands, on
 * devices that have the handwriting keyboard, as Typing shows it.
 */
object HandwritingGestureRows {

  /**
   * Adds to [screen] the gestures of the handwriting keyboard that run [command], then Add, which
   * gives it a gesture chosen in a list. [fill] builds the screen again.
   */
  @JvmStatic
  fun add(fragment: Fragment, screen: PreferenceGroup, command: Commands.Command, fill: () -> Unit) {
    if (FormFactorUtils.isAndroidTv() || FormFactorUtils.isAndroidWear() || FormFactorUtils.isAndroidXr()) {
      return
    }
    val context = fragment.requireContext()
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val category =
      AccessibilitySuitePreferenceCategory(context).apply {
        key = "pref_command_handwriting_gestures"
        title = context.getString(R.string.title_pref_handwriting_gestures)
        isIconSpaceReserved = false
      }
    screen.addPreference(category)
    val gestures = HandwritingGestures.gesturesOf(prefs, command.value)
    if (gestures.isEmpty()) {
      category.addPreference(
        AccessibilitySuitePreference(context).apply {
          key = "pref_command_no_handwriting_gestures"
          isPersistent = false
          isIconSpaceReserved = false
          isSelectable = false
          title = context.getString(R.string.command_no_handwriting_gestures)
        }
      )
    }
    for (gesture in gestures) {
      category.addPreference(
        AccessibilitySuitePreference(context).apply {
          key = "pref_command_handwriting_gesture_${gesture.name}"
          isPersistent = false
          isIconSpaceReserved = false
          title = context.getString(gesture.title)
          setOnPreferenceClickListener {
            AlertDialog.Builder(context)
              .setTitle(title)
              .setPositiveButton(R.string.command_remove_handwriting_gesture) { _, _ ->
                // The gesture gets its default action back.
                prefs.edit().remove(gesture.key).apply()
                fill()
              }
              .setNegativeButton(android.R.string.cancel, null)
              .show()
            true
          }
        }
      )
    }
    category.addPreference(
      AccessibilitySuitePreference(context).apply {
        key = "pref_command_add_handwriting_gesture"
        isPersistent = false
        isIconSpaceReserved = false
        title = context.getString(R.string.command_add_handwriting_gesture)
        setOnPreferenceClickListener {
          val all = HandwritingGesture.entries
          AlertDialog.Builder(context)
            .setTitle(title)
            .setItems(all.map { context.getString(it.title) }.toTypedArray()) { _, which ->
              if (fragment.isAdded) assign(fragment, command, all[which], fill)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
          true
        }
      }
    )
  }

  /**
   * Gives [gesture] to [command], first asking whether to take it from the action or command it
   * runs.
   */
  private fun assign(
    fragment: Fragment,
    command: Commands.Command,
    gesture: HandwritingGesture,
    fill: () -> Unit,
  ) {
    val context = fragment.requireContext()
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val name = context.getString(gesture.title)
    val current =
      when (val binding = HandwritingGestures.read(prefs, gesture)) {
        is HandwritingBinding.Command ->
          if (binding.value == command.value) {
            PreferencesActivityUtils.announceText(
              context.getString(R.string.command_gesture_assigned, name, command.label),
              context,
            )
            return
          } else {
            Commands.label(context, binding.value) ?: binding.value
          }
        is HandwritingBinding.Action ->
          if (binding.isNone) null else context.getString(binding.action.title)
      }
    val save = {
      HandwritingGestures.write(prefs, gesture, HandwritingBinding.Command(command.value))
      fill()
      PreferencesActivityUtils.announceText(
        context.getString(R.string.command_gesture_assigned, name, command.label),
        context,
      )
    }
    if (current == null) {
      save()
      return
    }
    AlertDialog.Builder(context)
      .setMessage(context.getString(R.string.command_replace_gesture, name, current, command.label))
      .setPositiveButton(R.string.command_replace) { _, _ -> save() }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }
}
