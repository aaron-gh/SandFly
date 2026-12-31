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
package io.github.aaron_gh.sandfly.screenreader.commands

import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences
import io.github.aaron_gh.sandfly.brailleime.BrailleImeGestureAction
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreference
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreferenceCategory
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.preference.PreferencesActivityUtils

/** The Braille gestures section of a command's screen in Settings > Commands. */
object BrailleGestureRows {

  /**
   * Adds to [screen] the gestures of the braille keyboard and braille surface that run [command],
   * of the gestures in use (one-handed with a slate layout or cells built one dot at a time), then
   * Add, which records a gesture performed on the braille surface. [fill] builds the screen again.
   */
  @JvmStatic
  fun add(
    fragment: Fragment,
    screen: PreferenceGroup,
    command: Commands.Command,
    fill: () -> Unit,
  ) {
    val context = fragment.requireContext()
    val oneHanded = BrailleUserPreferences.readOneHandedGestures(context)
    val category =
      AccessibilitySuitePreferenceCategory(context).apply {
        key = "pref_command_braille_gestures"
        title = context.getString(R.string.command_braille_gestures)
        isIconSpaceReserved = false
      }
    screen.addPreference(category)
    val gestures =
      BrailleImeGestureAction.getCommandGestures(context, command.value, oneHanded).mapNotNull {
        BrailleImeGestureAction.gestureFromId(it)
      }
    if (gestures.isEmpty()) {
      category.addPreference(
        AccessibilitySuitePreference(context).apply {
          key = "pref_command_no_braille_gestures"
          isPersistent = false
          isIconSpaceReserved = false
          isSelectable = false
          title = context.getString(R.string.command_no_braille_gestures)
        }
      )
    }
    for (gesture in gestures) {
      category.addPreference(
        AccessibilitySuitePreference(context).apply {
          key = "pref_command_braille_gesture_${gesture.id}"
          isPersistent = false
          isIconSpaceReserved = false
          title = gesture.getDescription(context.resources)
          setOnPreferenceClickListener {
            AlertDialog.Builder(context)
              .setTitle(title)
              .setPositiveButton(R.string.command_remove_braille_gesture) { _, _ ->
                BrailleUserPreferences.writeGestureCommand(context, gesture.id, null, oneHanded)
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
        key = "pref_command_add_braille_gesture"
        isPersistent = false
        isIconSpaceReserved = false
        title = context.getString(R.string.command_add_braille_gesture)
        // The gesture is performed on SandFly's braille surface.
        isEnabled = SandFlyService.isServiceActive()
        setOnPreferenceClickListener {
          val input = SandFlyService.getInstance()?.brailleScreenInput
          val shown =
            input != null &&
              input.recordGesture { id ->
                if (id != null && fragment.isAdded) assign(fragment, command, id, oneHanded, fill)
              }
          if (!shown) {
            PreferencesActivityUtils.announceText(
              context.getString(R.string.braille_app_not_available),
              context,
            )
          }
          true
        }
      }
    )
  }

  /**
   * Gives the braille gesture [id] to [command], first asking whether to take it from the command
   * or braille keyboard action it runs.
   */
  private fun assign(
    fragment: Fragment,
    command: Commands.Command,
    id: String,
    oneHanded: Boolean,
    fill: () -> Unit,
  ) {
    val context = fragment.requireContext()
    val gesture = BrailleImeGestureAction.gestureFromId(id) ?: return
    val currentCommand = BrailleImeGestureAction.getCommand(context, gesture, oneHanded)
    if (currentCommand == command.value) return
    val current =
      if (currentCommand != null) {
        Commands.label(context, currentCommand) ?: currentCommand
      } else {
        BrailleImeGestureAction.getAction(context, gesture, oneHanded)
          .firstOrNull { it == it.rootAction }
          ?.getDescriptionRes(context.resources)
      }
    val name = gesture.getDescription(context.resources)
    val save = {
      BrailleImeGestureAction.assignCommand(context, gesture, command.value, oneHanded)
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
