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

import android.os.Bundle
import androidx.annotation.StringRes
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping
import io.github.aaron_gh.sandfly.screenreader.gesture.TwoFingerSwipes
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationCodeFragment
import io.github.aaron_gh.sandfly.screenreader.trainer.GestureTrainerActivity

/**
 * A screen with gestures that run other commands than on the Gestures screen, each named by its
 * key on the Gestures screen without the gesture set: the screen of an app in Gestures in apps,
 * and a rule of Gestures on items.
 */
abstract class GestureCommandsFragment(@StringRes title: Int) : NotificationCodeFragment(title) {

  // The gestures that can be assigned, named and in order as on the Gestures screen, with the
  // two-finger swipes and 2 finger angle gestures.
  private var allSlots: List<CommandBindings.GestureSlot> = emptyList()

  // The same gestures, in the categories of the Gestures screen.
  private var allCategories: List<CommandBindings.GestureCategory> = emptyList()

  // The two-finger swipes and 2 finger angle gestures, by preference key.
  private var twoFingerKeys: Set<String> = emptySet()

  /**
   * Whether SandFly handles two-finger swipes where this screen's gestures run, so that they can be
   * assigned here.
   */
  protected open fun handlesTwoFingerSwipes(): Boolean =
    TwoFingerSwipes.isOnIn(requireContext(), null)

  // The gestures that can be assigned, named and in order as on the Gestures screen.
  protected val slots: List<CommandBindings.GestureSlot>
    get() = if (handlesTwoFingerSwipes()) allSlots else allSlots.filter { it.baseKey !in twoFingerKeys }

  // The same gestures, in the categories of the Gestures screen.
  protected val categories: List<CommandBindings.GestureCategory>
    get() =
      if (handlesTwoFingerSwipes()) allCategories
      else CommandBindings.withoutTwoFingerSwipes(requireContext(), allCategories)

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    preferenceManager.setStorageDeviceProtected()
    // Read from the Gestures screen, which the screen built in code then replaces. Two-finger
    // swipes are read also while Handle two-finger swipes in SandFly is off on the Gestures screen,
    // since this screen's own switch decides whether they are shown.
    addPreferencesFromResource(R.xml.gesture_preferences)
    allCategories =
      CommandBindings.gestureCategories(requireContext(), preferenceScreen, twoFingerSwipes = true)
    allSlots = CommandBindings.gesturesOf(allCategories)
    twoFingerKeys = GestureShortcutMapping.twoFingerSwipeKeys(requireContext())
    super.onCreatePreferences(savedInstanceState, rootKey)
  }

  /**
   * Adds Add gesture and a row for each of [gestures] to [group]; [save] keeps the gestures after a
   * change.
   */
  protected fun addGestures(
    group: PreferenceGroup,
    gestures: Map<String, String>,
    save: (Map<String, String>) -> Unit,
  ) {
    group.action(getString(R.string.command_add_gesture)) {
      chooseGesture { slot, value -> save(gestures + (slot.baseKey to value)) }
    }
    for (slot in slots) {
      val value = gestures[slot.baseKey] ?: continue
      entry(
        group,
        slot.name,
        value,
        { chooseCommand(gestureKey = slot.baseKey) { save(gestures + (slot.baseKey to it)) } },
      ) {
        save(gestures - slot.baseKey)
      }
    }
    // Back tap sensitivity and Shake sensitivity, which apply everywhere, while such a gesture is here.
    val shown = slots.map { it.baseKey }.filter { it in gestures }
    for (kind in AccelerometerSensitivityRows.kindsOfGestures(requireContext(), shown)) {
      group.addPreference(AccelerometerSensitivityRows.row(requireContext(), kind))
    }
  }

  /** Adds a gesture or keyboard shortcut named [name] that runs [value], to change or remove. */
  protected fun entry(
    group: PreferenceGroup,
    name: CharSequence,
    value: String,
    change: () -> Unit,
    remove: () -> Unit,
  ) {
    val title = getString(R.string.command_gesture_assigned, name, label(value))
    group.action(title) {
      choose(
        title,
        listOf(getString(R.string.app_gestures_choose_command), getString(R.string.notification_remove)),
      ) {
        if (it == 0) change() else remove()
      }
    }
  }

  protected fun label(value: String): String =
    if (value == getString(R.string.shortcut_value_unassigned)) getString(R.string.keycombo_unassigned)
    else Commands.label(requireContext(), value) ?: value

  /**
   * Lists the categories of the Gestures screen, with Perform gesture first while the screen reader
   * is on, then the gestures of the category chosen, then asks for the command and gives both to
   * [assign]. A category inside another is listed after it, named by the path to it.
   */
  protected fun chooseGesture(assign: (CommandBindings.GestureSlot, String) -> Unit) {
    val context = requireContext()
    val perform = PerformGesture.isAvailable()
    val groups = CommandBindings.groupsOf(categories)
    val names =
      listOfNotNull<CharSequence>(if (perform) getString(R.string.command_perform_gesture) else null) +
        groups.map { it.first }
    choose(getString(R.string.command_choose_gesture), names) { index ->
      if (perform && index == 0) {
        PerformGesture.start(this, slots.map { it.baseKey }) { baseKey ->
          slots.firstOrNull { it.baseKey == baseKey }?.let { slot ->
            // Named by the gesture performed, to choose its command or cancel.
            chooseCommand(slot.name, slot.baseKey) { assign(slot, it) }
          }
        }
        return@choose
      }
      val (title, gestures) = groups[if (perform) index - 1 else index]
      choose(title, gestures.map { "${it.name}: ${label(it.value(context, prefs))}" }) { gesture ->
        val slot = gestures[gesture]
        chooseCommand(gestureKey = slot.baseKey) { assign(slot, it) }
      }
    }
  }

  /**
   * Asks for a command, first its group in a list titled [title], and gives its value to [then].
   * For the gesture with preference key [gestureKey], the list starts with Try gesture, which opens
   * the gesture trainer at the gesture's exercise and leaves the list open under it.
   */
  protected fun chooseCommand(
    title: CharSequence = getString(R.string.app_gestures_choose_command),
    gestureKey: String? = null,
    then: (String) -> Unit,
  ) {
    val context = requireContext()
    val categories = Commands.categories(context)
    val tryGesture = gestureKey?.let { GestureTrainerActivity.tryGestureIntent(context, it) }
    val first = if (tryGesture != null) 1 else 0
    val groups =
      listOfNotNull(tryGesture?.let { getString(R.string.gesture_trainer_try_gesture) }) +
        getString(R.string.keycombo_unassigned) +
        categories.map { getString(it.titleRes) }
    choose(title, groups) { group ->
      when {
        group < first -> {
          // The list is back when the trainer closes, as on the Gestures screen.
          chooseCommand(title, gestureKey, then)
          startActivity(tryGesture!!)
        }
        group == first -> then(getString(R.string.shortcut_value_unassigned))
        else -> chooseCommandIn(categories[group - first - 1], groups[group]) { then(it.value) }
      }
    }
  }
}
