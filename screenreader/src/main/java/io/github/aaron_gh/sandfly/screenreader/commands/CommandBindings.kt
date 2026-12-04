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

import android.content.Context
import android.content.SharedPreferences
import androidx.preference.Preference
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureLayout
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureProfiles
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping
import io.github.aaron_gh.sandfly.screenreader.gesture.QuickTasks
import io.github.aaron_gh.sandfly.screenreader.gesture.SwipesBeforeLift
import io.github.aaron_gh.sandfly.screenreader.keyboard.ArrowKeyNav
import io.github.aaron_gh.sandfly.screenreader.keyboard.ArrowKeys
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyComboManager
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyComboModel
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferenceFilter
import io.github.aaron_gh.sandfly.screenreader.preference.base.GestureListPreference
import io.github.aaron_gh.sandfly.screenreader.preference.search.SettingsSearch
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptInput
import io.github.aaron_gh.sandfly.utils.FeatureSupport
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils

/** Which gestures and keyboard shortcuts run each command, for the settings screens. */
object CommandBindings {

  /**
   * A gesture that can run a command: its preference key in the current gesture layout and set, and
   * [baseKey], its key without either, which names it in gesture profiles and the gestures of apps.
   */
  open class GestureSlot(
    val key: String,
    val name: CharSequence,
    private val defaultValue: String,
    val baseKey: String = key,
  ) {
    /** Returns the value of the command this gesture runs. */
    open fun value(context: Context, prefs: SharedPreferences): String {
      val value = prefs.getString(key, defaultValue) ?: defaultValue
      // Older values that the gesture list shows as other commands.
      return when (value) {
        context.getString(R.string.shortcut_value_local_breakout) ->
          context.getString(R.string.shortcut_value_sandfly_breakout)
        context.getString(R.string.shortcut_value_editing) ->
          context.getString(R.string.shortcut_value_show_custom_actions)
        else -> value
      }
    }

    /** Makes this gesture run the command [value]. */
    open fun save(context: Context, prefs: SharedPreferences, value: String) {
      prefs.edit().putString(key, value).apply()
    }
  }

  /**
   * A gesture in Quick Tasks, [baseKey] without a gesture layout or set. Its value is the command
   * it runs while Quick Tasks are on, or Unassigned while it isn't one of the Quick Tasks; saving
   * Unassigned takes it out of them.
   */
  class QuickTaskSlot(baseKey: String, name: CharSequence) :
    GestureSlot(QuickTasks.rowKey(baseKey), name, "", baseKey) {
    override fun value(context: Context, prefs: SharedPreferences): String {
      val value = QuickTasks.rowValue(context, prefs, key)
      return if (value == null || value == GestureProfiles.DEFAULT_VALUE) {
        context.getString(R.string.shortcut_value_unassigned)
      } else {
        value
      }
    }

    override fun save(context: Context, prefs: SharedPreferences, value: String) {
      QuickTasks.setRowValue(
        context,
        prefs,
        key,
        if (value == context.getString(R.string.shortcut_value_unassigned)) {
          GestureProfiles.DEFAULT_VALUE
        } else {
          value
        },
      )
    }
  }

  /**
   * A category of the Gestures screen, such as One finger gestures, with its gestures and the
   * categories inside it, such as 2 fingers in Tap, then swipe.
   */
  class GestureCategory(
    val key: String?,
    val title: CharSequence?,
    val gestures: List<GestureSlot>,
    val subcategories: List<GestureCategory> = emptyList(),
  )

  /**
   * Returns the gestures that can be assigned on this device, in the order of the Gestures screen,
   * read from that screen's own definition: [screen] is the inflated Gestures screen.
   */
  @JvmStatic
  fun gestures(context: Context, screen: PreferenceGroup): List<GestureSlot> {
    SandFlyPreferenceFilter(context).filterPreferences(screen)
    return slots(context, listPreferences(screen))
  }

  /**
   * Returns the categories of the Gestures screen that have gestures to assign, in order, as
   * [gestures] reads them. With [twoFingerSwipes], the two-finger swipes and 2 finger angle
   * gestures are in them also while Handle two-finger swipes in SandFly is off.
   */
  @JvmStatic
  @JvmOverloads
  fun gestureCategories(
    context: Context,
    screen: PreferenceGroup,
    swipesBeforeLift: Boolean = SwipesBeforeLift.isOnByDefault(context),
    twoFingerSwipes: Boolean = false,
  ): List<GestureCategory> {
    SandFlyPreferenceFilter(context).filterPreferences(screen)
    // The filter hides back-and-forth and angle gestures as Default has them; a gesture profile can
    // have them the other way.
    val twoFingerAngles = context.getString(R.string.pref_category_2finger_angle_shortcuts_key)
    for (key in SwipesBeforeLift.categoryKeys(context)) {
      val hidden =
        if (twoFingerSwipes && key == twoFingerAngles) swipesBeforeLift
        else SwipesBeforeLift.hidesCategory(context, key, swipesBeforeLift)
      screen.findPreference<Preference>(key)?.isVisible = !hidden
    }
    return subcategories(context, screen, twoFingerSwipes)
  }

  /**
   * Returns the categories of Gestures > Quick Tasks, read as [gestureCategories] reads them: all
   * but back taps, shake and fingerprint gestures, which don't reach Quick Tasks. Two-finger swipes
   * and 2 finger angle gestures are in them also while Handle two-finger swipes in SandFly is off,
   * as Quick Tasks take two-finger swipes while they are on.
   */
  @JvmStatic
  @JvmOverloads
  fun quickTaskCategories(
    context: Context,
    screen: PreferenceGroup,
    swipesBeforeLift: Boolean = SwipesBeforeLift.isOnByDefault(context),
  ): List<GestureCategory> {
    val left =
      setOf(
        context.getString(R.string.pref_category_back_tap_key),
        context.getString(R.string.pref_category_shake_key),
        context.getString(R.string.pref_category_fingerprint_touch_shortcuts_key),
      )
    return gestureCategories(context, screen, swipesBeforeLift, twoFingerSwipes = true).filter {
      it.key !in left
    }
  }

  /** Returns the gestures of [categories] and the categories inside them, in order. */
  @JvmStatic
  fun gesturesOf(categories: List<GestureCategory>): List<GestureSlot> =
    categories.flatMap { it.gestures + gesturesOf(it.subcategories) }

  /**
   * The gestures of [categories] and the categories inside them, each group with its title: the
   * title of its category, or for a category inside another, the path to it.
   */
  @JvmStatic
  fun groupsOf(
    categories: List<GestureCategory>,
    path: List<CharSequence> = emptyList(),
  ): List<Pair<String, List<GestureSlot>>> =
    categories.flatMap { category ->
      val titles = path + listOfNotNull(category.title)
      listOf(SettingsSearch.path(titles) to category.gestures).filter { it.second.isNotEmpty() } +
        groupsOf(category.subcategories, titles)
    }

  // The visible categories of [group] that have gestures, themselves or in categories inside them.
  private fun subcategories(
    context: Context,
    group: PreferenceGroup,
    twoFingerSwipes: Boolean,
  ): List<GestureCategory> =
    (0 until group.preferenceCount)
      .mapNotNull { group.getPreference(it) as? PreferenceGroup }
      .filter { it.isVisible }
      .map { category ->
        val gestures =
          (0 until category.preferenceCount)
            .map { category.getPreference(it) }
            .filter { it.isVisible }
            .filterIsInstance<GestureListPreference>()
        GestureCategory(
          category.key,
          category.title,
          slots(context, gestures, twoFingerSwipes),
          subcategories(context, category, twoFingerSwipes),
        )
      }
      .filter { it.gestures.isNotEmpty() || it.subcategories.isNotEmpty() }

  /** Returns the gesture set in use, 0 while there is only one. */
  @JvmStatic
  fun gestureSet(context: Context, prefs: SharedPreferences): Int =
    if (
      GestureShortcutMapping.isGestureSetEnabled(
        context,
        prefs,
        R.string.pref_multiple_gesture_set_key,
        R.bool.pref_multiple_gesture_set_default,
      )
    ) {
      SharedPreferencesUtils.getIntFromStringPref(
        prefs,
        context.resources,
        R.string.pref_gesture_set_key,
        R.string.pref_gesture_set_value_default,
      )
    } else {
      0
    }

  private fun slots(
    context: Context,
    preferences: List<GestureListPreference>,
    twoFingerSwipes: Boolean = false,
  ): List<GestureSlot> {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val gestureSet = gestureSet(context, prefs)
    // Two-finger swipes scroll on their own while multi-finger gestures work, unless SandFly
    // handles them, or [twoFingerSwipes] asks for them.
    val reserved =
      if (
        !twoFingerSwipes &&
          FeatureSupport.isMultiFingerGestureSupported() &&
          !GestureLayout.handlesTwoFingerSwipes(prefs)
      ) {
        context.resources.getStringArray(R.array.pref_2finger_pass_through_shortcut_keys).toSet()
      } else {
        emptySet()
      }
    return preferences
      .filter { it.baseKey !in reserved }
      .map {
        GestureSlot(
          GestureShortcutMapping.getPrefKeyWithGestureSet(
            GestureLayout.key(prefs, it.baseKey),
            gestureSet,
          ),
          it.title ?: it.baseKey,
          GestureLayout.defaultValue(context, prefs, it.baseKey, it.sandFlyDefault),
          it.baseKey,
        )
      }
  }

  // Hidden gestures are off, such as angle gestures while swipes run before the finger lifts.
  private fun listPreferences(group: PreferenceGroup): List<GestureListPreference> =
    (0 until group.preferenceCount)
      .map { group.getPreference(it) }
      .filter { it.isVisible }
      .flatMap { preference ->
        when (preference) {
          is GestureListPreference -> listOf(preference)
          is PreferenceGroup -> listPreferences(preference)
          else -> emptyList()
        }
      }

  /**
   * Returns the gesture of [slots] that [binding] names, a gesture performed while one is chosen by
   * performing it, or null for keys or a gesture that none of [slots] is.
   */
  @JvmStatic
  fun performedGesture(context: Context, slots: List<GestureSlot>, binding: String): GestureSlot? {
    if (!binding.startsWith(ScriptInput.GESTURE_BINDING)) {
      return null
    }
    val baseKey =
      ScriptInput.gestureBaseKey(context, binding.removePrefix(ScriptInput.GESTURE_BINDING))
        ?: return null
    return slots.firstOrNull { it.baseKey == baseKey }
  }

  /** Returns the name of the gesture or keys that [binding] names, as performed. */
  @JvmStatic
  fun performedTitle(context: Context, binding: String): String =
    when {
      binding.startsWith(ScriptInput.GESTURE_BINDING) ->
        ScriptInput.gestureTitle(context, binding.removePrefix(ScriptInput.GESTURE_BINDING))
      binding.startsWith(ScriptInput.KEYS_BINDING) ->
        ScriptInput.keysFromId(binding.removePrefix(ScriptInput.KEYS_BINDING))?.let {
          ScriptInput.keysTitle(context, it)
        } ?: binding
      else -> binding
    }

  /** Returns the arrow keys of arrow key navigation, each of which runs a command. */
  @JvmStatic
  fun arrowKeys(context: Context): List<GestureSlot> {
    ArrowKeyNav.migrate(context)
    if (!ArrowKeyNav.isAvailable(context)) {
      return emptyList()
    }
    val manager = keyComboManager(context)
    return ArrowKeys.entries.map {
      GestureSlot(
        ArrowKeyNav.prefKey(context, it),
        manager.getArrowKeysStringRepresentation(it.keys),
        ArrowKeyNav.defaultCommand(context, it),
      )
    }
  }

  /** Returns the key combo manager of the running screen reader, or one for settings. */
  @JvmStatic
  fun keyComboManager(context: Context): KeyComboManager =
    SandFlyService.getInstance()?.keyComboManager ?: KeyComboManager.create(context)

  /**
   * Returns the key under which [model] keeps the keyboard shortcut of [command]: the key of the
   * command's keyboard action, or of the action it is, when this keymap has it, otherwise a key for
   * the command.
   */
  @JvmStatic
  fun keyboardKey(context: Context, model: KeyComboModel, command: Commands.Command): String {
    // A command only the keyboard code performs is its keyboard action.
    val actionKey =
      (command.keyboardAction ?: Commands.keyboardActionOf(context, command.value))
        ?.getKey(context.resources)
    return if (!actionKey.isNullOrEmpty() && model.keyComboMap.containsKey(actionKey)) {
      actionKey
    } else {
      Commands.shortcutKey(command.value)
    }
  }

  /** Returns the text of the keyboard shortcut kept under [key], or null when there is none. */
  @JvmStatic
  fun keyboardShortcutText(manager: KeyComboManager, key: String): String? {
    val model = manager.keyComboModel ?: return null
    val keyCombo = model.getKeyComboForKey(key)
    if (keyCombo.keyComboCode == KeyComboModel.KEY_COMBO_CODE_UNASSIGNED.toLong()) {
      return null
    }
    return manager.getKeyComboStringRepresentation(keyCombo)
  }
}
