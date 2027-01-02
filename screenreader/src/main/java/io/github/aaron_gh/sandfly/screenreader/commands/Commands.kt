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

import io.github.aaron_gh.sandfly.screenreader.keypresses.KeyPresses
import android.content.Context
import android.os.Build
import androidx.annotation.StringRes
import io.github.aaron_gh.sandfly.screenreader.braillecommands.BrailleCommands
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.actor.GestureReporter
import io.github.aaron_gh.sandfly.screenreader.actor.ImageCaptioner
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiConfiguration
import io.github.aaron_gh.sandfly.screenreader.appwidgets.AppWidgetCommands
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader
import io.github.aaron_gh.sandfly.screenreader.gesture.AccessibilityShortcutActions
import io.github.aaron_gh.sandfly.screenreader.gesture.AppShortcutActions
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureProfiles
import io.github.aaron_gh.sandfly.screenreader.gesture.ItemSwipe
import io.github.aaron_gh.sandfly.screenreader.gesture.NavigationGestureActions
import io.github.aaron_gh.sandfly.screenreader.gesture.OpenAppActions
import io.github.aaron_gh.sandfly.screenreader.gesture.Zoom
import io.github.aaron_gh.sandfly.screenreader.keyboard.SandFlyPhysicalKeyboardShortcut
import io.github.aaron_gh.sandfly.screenreader.keyboard.SandFlyPhysicalKeyboardShortcut as Key
import io.github.aaron_gh.sandfly.screenreader.macros.Macros
import io.github.aaron_gh.sandfly.screenreader.placemarkers.PlaceMarkerCommands
import io.github.aaron_gh.sandfly.screenreader.quicksettings.TileCommands
import io.github.aaron_gh.sandfly.screenreader.recognition.LiveRecognition
import io.github.aaron_gh.sandfly.screenreader.recognition.RecognitionMode
import io.github.aaron_gh.sandfly.screenreader.sandflyai.SandflyAi
import io.github.aaron_gh.sandfly.screenreader.screengrid.ScreenGrid
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptCommands
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptHostFactory
import io.github.aaron_gh.sandfly.screenreader.selector.ReadingControlCommands
import io.github.aaron_gh.sandfly.screenreader.selector.ReadingControlLists
import io.github.aaron_gh.sandfly.screenreader.selector.SelectorController
import io.github.aaron_gh.sandfly.screenreader.speech.VoiceProfileNames
import io.github.aaron_gh.sandfly.screenreader.utils.SandFlyFeatureSupport
import io.github.aaron_gh.sandfly.utils.FeatureSupport
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SettingsUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles

/**
 * Every command that a gesture or a keyboard shortcut can run, in one list.
 *
 * A command is identified by its value, the string saved in a gesture preference. Commands that
 * only the keyboard code performs get the value [KEYBOARD_PREFIX] + the keyboard shortcut key, so a
 * gesture can run them too. Commands with a keyboard shortcut key of their own keep it, so their
 * default shortcuts and the shortcuts users set before still apply; any other command gets its
 * keyboard shortcut under [shortcutKey].
 */
object Commands {

  /** Prefix of the value of a command that the keyboard code performs. */
  const val KEYBOARD_PREFIX = "KEYCOMBO:"

  /** Prefix of the key combo model key that holds the keyboard shortcut of a command. */
  const val SHORTCUT_KEY_PREFIX = "command_shortcut_"

  /** Prefixes of the [Group.id] of a folder of macros, by its ID, and of an app's macros. */
  private const val GROUP_FOLDER = "macro_folder:"
  private const val GROUP_APP = "macro_app:"

  /** The [Group.id] of the folder commands, Stop macro and Record a macro. */
  private const val GROUP_OTHERS = "macro_commands"

  /** A titled group of commands. */
  class Category(@StringRes val titleRes: Int, val commands: List<Command>) {
    /**
     * The commands by [Command.group], in the order of each group's first command, when every
     * command has a group, such as the scripts of Scripts. Otherwise empty: command lists show the
     * commands without groups.
     */
    val groups: List<GroupCommands> by lazy {
      if (commands.isEmpty() || commands.any { it.group == null }) {
        emptyList()
      } else {
        commands
          .groupBy { it.group!!.id }
          .values
          .map { GroupCommands(it.first().group!!, it) }
      }
    }
  }

  /**
   * A part of a category that command lists show as a list of its own, such as one script's
   * commands in Scripts. [id] tells groups with the same [title] apart.
   */
  class Group(val id: String, val title: String)

  /** The commands of [group] in a category. */
  class GroupCommands(val group: Group, val commands: List<Command>)

  /**
   * One command. [keyboardAction] is the keyboard action that performs the same thing, if there is
   * one. [secondKeyboardAction] performs it too, with a keyboard shortcut of its own, which only
   * keyboard shortcut lists show. In a list of its [group]'s commands, the command is named
   * [labelInGroup]; elsewhere [label], which also names the group.
   */
  class Command(
    val value: String,
    val label: String,
    val keyboardAction: SandFlyPhysicalKeyboardShortcut?,
    val secondKeyboardAction: SandFlyPhysicalKeyboardShortcut? = null,
    val group: Group? = null,
    val labelInGroup: String = label,
  ) {
    /** Returns the key under which the key combo model keeps this command's keyboard shortcut. */
    fun keyboardKey(context: Context): String =
      keyboardAction?.getKey(context.resources) ?: shortcutKey(value)
  }

  /** Returns the key combo model key for the keyboard shortcut of the command saved as [value]. */
  @JvmStatic fun shortcutKey(value: String): String = SHORTCUT_KEY_PREFIX + value

  /** Returns the command value kept under a key combo model [key], or null for other keys. */
  @JvmStatic
  fun valueOfShortcutKey(key: String?): String? =
    key?.takeIf { it.startsWith(SHORTCUT_KEY_PREFIX) }?.substring(SHORTCUT_KEY_PREFIX.length)

  /** Returns the value of the command performed by the keyboard [action]. */
  @JvmStatic
  fun keyboardValue(context: Context, action: SandFlyPhysicalKeyboardShortcut): String =
    KEYBOARD_PREFIX + action.getKey(context.resources)

  /** Returns the keyboard action that the command saved as [value] runs, or null. */
  @JvmStatic
  fun keyboardActionOf(context: Context, value: String?): SandFlyPhysicalKeyboardShortcut? {
    if (value == null || !value.startsWith(KEYBOARD_PREFIX)) {
      return null
    }
    // Open keyboard shortcuts settings had no key of its own before, so it was saved as the prefix.
    if (value == KEYBOARD_PREFIX) {
      return Key.OPEN_MANAGE_KEYBOARD_SHORTCUTS
    }
    val action =
      SandFlyPhysicalKeyboardShortcut.getActionFromKey(
        context.resources,
        value.substring(KEYBOARD_PREFIX.length),
      )
    return if (action == Key.ACTION_UNKNOWN) null else action
  }

  @Volatile private var keyboardActions: Map<String, SandFlyPhysicalKeyboardShortcut>? = null

  /**
   * Returns the keyboard action that runs the command saved as [value], whether the command has a
   * keyboard action of its own or only the keyboard code performs it, or null.
   */
  @JvmStatic
  fun keyboardActionFor(context: Context, value: String): SandFlyPhysicalKeyboardShortcut? {
    keyboardActionOf(context, value)?.let {
      return it
    }
    val actions =
      keyboardActions
        ?: categoriesWithoutApps(context)
          .flatMap { it.commands }
          .mapNotNull { command -> command.keyboardAction?.let { command.value to it } }
          .toMap()
          .also { keyboardActions = it }
    return actions[value]
  }

  @Volatile private var actionValues: Map<SandFlyPhysicalKeyboardShortcut, String>? = null

  /**
   * Returns the value of the command that the keyboard [action] runs: the command that has it as
   * its keyboard action or second keyboard action, otherwise the keyboard action's own command.
   */
  @JvmStatic
  fun valueOfKeyboardAction(context: Context, action: SandFlyPhysicalKeyboardShortcut): String {
    val values =
      actionValues
        ?: categoriesWithoutApps(context)
          .flatMap { it.commands }
          .flatMap { command ->
            listOfNotNull(command.keyboardAction, command.secondKeyboardAction).map {
              it to command.value
            }
          }
          .distinctBy { it.first }
          .toMap()
          .also { actionValues = it }
    return values[action] ?: keyboardValue(context, action)
  }

  /**
   * Returns the commands available on this device, by category, ending with Scripts, Custom menus,
   * Macros, App widgets, Gesture profiles, Voice profiles, Open app, App shortcuts and
   * Accessibility shortcuts.
   */
  @JvmStatic
  fun categories(context: Context): List<Category> = Builder(context, withApps = true).build()

  /**
   * Returns the commands available on this device, by category, without Scripts, Custom menus,
   * Macros, App widgets, Gesture profiles, Voice profiles, Open app, App shortcuts and
   * Accessibility shortcuts.
   */
  private fun categoriesWithoutApps(context: Context): List<Category> =
    Builder(context, withApps = false).build()

  /** The values of the commands this device offers, without those of [categories] that follow apps. */
  @JvmStatic
  fun offeredValues(context: Context): Set<String> =
    categoriesWithoutApps(context).flatMapTo(HashSet()) { category -> category.commands.map { it.value } }

  /** Returns the command saved as [value], or null when it isn't one. */
  @JvmStatic
  fun find(context: Context, value: String?): Command? {
    if (value == null) {
      return null
    }
    OpenAppActions.label(context, value)?.let {
      return Command(value, it, keyboardAction = null)
    }
    AppShortcutActions.label(context, value)?.let {
      return Command(value, it, keyboardAction = null)
    }
    AccessibilityShortcutActions.label(context, value)?.let {
      return Command(value, it, keyboardAction = null)
    }
    TileCommands.label(context, value)?.let {
      return Command(value, it, keyboardAction = null)
    }
    gestureProfileLabel(context, value)?.let {
      return Command(value, it, keyboardAction = null)
    }
    BrailleCommands.label(context, SharedPreferencesUtils.getSharedPreferences(context), value)?.let {
      return Command(value, it, keyboardAction = null)
    }
    readingControlListLabel(context, value)?.let {
      return Command(value, it, keyboardAction = null)
    }
    customMenuLabel(context, value)?.let {
      return Command(value, it, keyboardAction = null)
    }
    macroLabel(context, value)?.let {
      return Command(value, it, keyboardAction = null)
    }
    AppWidgetCommands.label(context, value)?.let {
      return Command(value, it, keyboardAction = null)
    }
    scriptCommandLabel(context, value)?.let {
      return Command(value, it, keyboardAction = null)
    }
    ReadingControlCommands.selectionLabel(context, value)?.let {
      return Command(value, it, keyboardAction = null)
    }
    voiceProfileLabel(context, value)?.let {
      return Command(value, it, keyboardAction = null)
    }
    unlistedLabel(context, value)?.let {
      return Command(value, it, keyboardAction = null)
    }
    categoriesWithoutApps(context).forEach { category ->
      category.commands.firstOrNull { it.value == value }?.let {
        return it
      }
    }
    return null
  }

  /**
   * The name of a command that still runs where it is assigned but is no longer listed, or null.
   * Older app does what Previous app does.
   */
  private fun unlistedLabel(context: Context, value: String): String? =
    if (value == context.getString(R.string.shortcut_value_older_app)) {
      context.getString(R.string.shortcut_previous_app)
    } else {
      null
    }

  /** Whether [value] is a command that still runs but is no longer listed. */
  @JvmStatic
  fun isUnlisted(context: Context, value: String): Boolean = unlistedLabel(context, value) != null

  /** Returns the name of the command saved as [value], or null when it isn't one. */
  @JvmStatic
  fun label(context: Context, value: String?): String? {
    if (value == null) {
      return null
    }
    return labelOutsideList(context, value) ?: find(context, value)?.label
  }

  /**
   * Returns the names of the commands saved as [values], in order, as [label] gives them, building
   * the list of commands at most once. A value that is no command has null.
   */
  @JvmStatic
  fun labels(context: Context, values: List<String>): List<String?> {
    var listed: Map<String, String>? = null
    return values.map { value ->
      labelOutsideList(context, value)
        ?: (listed ?: listedLabels(context).also { listed = it })[value]
    }
  }

  /** The name of a command that [label] finds without the list of commands, or null. */
  private fun labelOutsideList(context: Context, value: String): String? =
    OpenAppActions.label(context, value)
      ?: AppShortcutActions.label(context, value)
      ?: AccessibilityShortcutActions.label(context, value)
      ?: TileCommands.label(context, value)
      ?: gestureProfileLabel(context, value)
      ?: BrailleCommands.label(context, SharedPreferencesUtils.getSharedPreferences(context), value)
      ?: readingControlListLabel(context, value)
      ?: customMenuLabel(context, value)
      ?: macroLabel(context, value)
      ?: AppWidgetCommands.label(context, value)
      ?: scriptCommandLabel(context, value)
      ?: ReadingControlCommands.selectionLabel(context, value)
      ?: voiceProfileLabel(context, value)
      ?: unlistedLabel(context, value)
      ?: NavigationGestureActions.label(context, value)
      ?: keyboardActionOf(context, value)?.getDescription(context.resources)

  /** The names of the commands in [categoriesWithoutApps] by value, the first one for each. */
  private fun listedLabels(context: Context): Map<String, String> {
    val labels = HashMap<String, String>()
    categoriesWithoutApps(context).forEach { category ->
      category.commands.forEach { labels.getOrPut(it.value) { it.label } }
    }
    return labels
  }

  private fun gestureProfileLabel(context: Context, value: String): String? =
    if (GestureProfiles.isAction(value)) {
      GestureProfiles.label(context, SharedPreferencesUtils.getSharedPreferences(context), value)
    } else {
      null
    }

  private fun readingControlListLabel(context: Context, value: String): String? =
    ReadingControlLists.label(context, SharedPreferencesUtils.getSharedPreferences(context), value)

  private fun customMenuLabel(context: Context, value: String): String? =
    CommandMenus.label(SharedPreferencesUtils.getSharedPreferences(context), value)

  private fun macroLabel(context: Context, value: String): String? =
    if (Macros.isCommand(value) || Macros.isFolderCommand(value)) {
      Macros.label(context, SharedPreferencesUtils.getSharedPreferences(context), value)
    } else {
      null
    }

  private fun scriptCommandLabel(context: Context, value: String): String? =
    if (ScriptCommands.isCommand(value)) {
      ScriptHostFactory.commands(context, all = true).firstOrNull { it.value == value }?.label
    } else {
      null
    }

  private fun voiceProfileLabel(context: Context, value: String): String? =
    VoiceProfileNames.commandLabel(context, SharedPreferencesUtils.getSharedPreferences(context), value)

  /**
   * Returns the name of the command whose keyboard shortcut is kept under the key combo model
   * [key], or null when no command has it.
   */
  @JvmStatic
  fun labelOfKeyboardKey(context: Context, key: String): String? {
    valueOfShortcutKey(key)?.let {
      return label(context, it)
    }
    categoriesWithoutApps(context).forEach { category ->
      category.commands.firstOrNull { it.keyboardAction?.getKey(context.resources) == key }?.let {
        return it.label
      }
    }
    val action = SandFlyPhysicalKeyboardShortcut.getActionFromKey(context.resources, key)
    return if (action == Key.ACTION_UNKNOWN) null else action.getDescription(context.resources)
  }

  private class Builder(private val context: Context, private val withApps: Boolean) {
    private val categories = mutableListOf<Category>()
    private var commands = mutableListOf<Command>()

    private val wear = FormFactorUtils.isAndroidWear()

    fun build(): List<Category> {
      navigation()
      navigationSetting()
      objectNavigation()
      activation()
      itemSwipes()
      scrolling()
      textNavigation()
      elementNavigation()
      tables()
      placeMarkers()
      web()
      reading()
      screenReview()
      speech()
      readingControls()
      textEditing()
      device()
      media()
      notifications()
      descriptions()
      liveRecognition()
      braille()
      keyboardKeys()
      sandFly()
      developer()
      settingValues()
      if (withApps) {
        scripts()
        customMenus()
        macros()
        appWidgets()
        gestureProfiles()
        brailleCommandProfiles()
        readingControlLists()
        voiceProfiles()
        openApp()
        appShortcuts()
        accessibilityShortcuts()
        tiles(R.string.shortcut_title_app_tiles, TileCommands.appTiles(context))
        tiles(R.string.shortcut_title_system_tiles, TileCommands.systemTiles(context))
      }
      return categories
    }

    private fun category(@StringRes titleRes: Int, add: () -> Unit) {
      commands = mutableListOf()
      add()
      if (commands.isNotEmpty()) {
        categories.add(Category(titleRes, commands))
      }
    }

    /** Adds a gesture command whose value is [valueRes]. */
    private fun gesture(
      @StringRes valueRes: Int,
      @StringRes labelRes: Int,
      keyboard: SandFlyPhysicalKeyboardShortcut? = null,
      available: Boolean = true,
    ) {
      if (available) {
        commands.add(Command(context.getString(valueRes), context.getString(labelRes), keyboard))
      }
    }

    /** Adds a command only the keyboard code performs. */
    private fun keyboard(action: SandFlyPhysicalKeyboardShortcut, available: Boolean = true) {
      if (available) {
        commands.add(
          Command(
            keyboardValue(context, action),
            action.getDescription(context.resources),
            keyboardAction = null,
          )
        )
      }
    }

    /** Adds the navigation actions of [category], with the keyboard actions that match them. */
    private fun navigationActions(category: Int) {
      for (action in NavigationGestureActions.CATEGORIES[category].actions) {
        val keyboardAction = NAVIGATION_KEYS[action.value]
        commands.add(
          Command(
            action.value,
            context.getString(action.labelRes),
            keyboardAction,
            SECOND_KEYS[keyboardAction],
          )
        )
      }
    }

    private fun navigation() =
      category(R.string.title_pref_navigation) {
        gesture(R.string.shortcut_value_next, R.string.shortcut_next, Key.NAVIGATE_NEXT_DEFAULT)
        gesture(
          R.string.shortcut_value_previous,
          R.string.shortcut_previous,
          Key.NAVIGATE_PREVIOUS_DEFAULT,
        )
        gesture(R.string.shortcut_value_move_to_item_below, R.string.shortcut_move_to_item_below)
        gesture(R.string.shortcut_value_move_to_item_above, R.string.shortcut_move_to_item_above)
        gesture(R.string.shortcut_value_move_to_item_left, R.string.shortcut_move_to_item_left)
        gesture(R.string.shortcut_value_move_to_item_right, R.string.shortcut_move_to_item_right)
        keyboard(Key.NAVIGATE_BELOW)
        keyboard(Key.NAVIGATE_ABOVE)
        gesture(
          R.string.shortcut_value_first_in_screen,
          R.string.shortcut_first_in_screen,
          Key.NAVIGATE_FIRST,
        )
        gesture(
          R.string.shortcut_value_last_in_screen,
          R.string.shortcut_last_in_screen,
          Key.NAVIGATE_LAST,
        )
        gesture(
          R.string.shortcut_value_next_container,
          R.string.shortcut_next_container,
          Key.NAVIGATE_NEXT_CONTAINER,
        )
        gesture(
          R.string.shortcut_value_prev_container,
          R.string.shortcut_prev_container,
          Key.NAVIGATE_PREVIOUS_CONTAINER,
        )
        gesture(
          R.string.shortcut_value_next_window,
          R.string.shortcut_next_window,
          Key.NAVIGATE_NEXT_WINDOW,
        )
        gesture(
          R.string.shortcut_value_previous_window,
          R.string.shortcut_previous_window,
          Key.NAVIGATE_PREVIOUS_WINDOW,
        )
        keyboard(Key.REFOCUS_CURRENT_NODE)
        keyboard(Key.NAVIGATE_NEXT_FOCUSABLE)
        keyboard(Key.NAVIGATE_PREVIOUS_FOCUSABLE)
        gesture(
          R.string.shortcut_value_toggle_focus_text_inside_items,
          R.string.title_pref_focus_text_inside_items,
        )
      }

    private fun navigationSetting() =
      category(R.string.commands_category_navigation_setting) {
        gesture(R.string.shortcut_value_granularity_menu, R.string.title_granularity)
        gesture(R.string.shortcut_value_page_navigation, R.string.title_viewpager_controls)
        gesture(
          R.string.shortcut_value_next_by_navigation_setting,
          R.string.keycombo_menu_navigate_next_by_setting,
          Key.NAVIGATE_NEXT,
        )
        gesture(
          R.string.shortcut_value_previous_by_navigation_setting,
          R.string.keycombo_menu_navigate_previous_by_setting,
          Key.NAVIGATE_PREVIOUS,
        )
        gesture(
          R.string.shortcut_value_next_granularity,
          R.string.keycombo_menu_granularity_increase,
          Key.NEXT_NAVIGATION_SETTING,
        )
        gesture(
          R.string.shortcut_value_previous_granularity,
          R.string.keycombo_menu_granularity_decrease,
          Key.PREVIOUS_NAVIGATION_SETTING,
        )
      }

    private fun objectNavigation() =
      category(R.string.commands_category_object_navigation) {
        keyboard(Key.OBJECT_PARENT)
        keyboard(Key.OBJECT_FIRST_CHILD)
        keyboard(Key.OBJECT_NEXT)
        keyboard(Key.OBJECT_PREVIOUS)
      }

    private fun screenReview() =
      category(R.string.commands_category_screen_review) {
        keyboard(Key.REVIEW_PREVIOUS_LINE)
        keyboard(Key.REVIEW_CURRENT_LINE)
        keyboard(Key.REVIEW_NEXT_LINE)
        keyboard(Key.REVIEW_PREVIOUS_WORD)
        keyboard(Key.REVIEW_CURRENT_WORD)
        keyboard(Key.REVIEW_NEXT_WORD)
        keyboard(Key.REVIEW_PREVIOUS_CHARACTER)
        keyboard(Key.REVIEW_CURRENT_CHARACTER)
        keyboard(Key.REVIEW_NEXT_CHARACTER)
        keyboard(Key.REVIEW_TOP)
        keyboard(Key.REVIEW_BOTTOM)
        keyboard(Key.REVIEW_LINE_START)
        keyboard(Key.REVIEW_LINE_END)
        keyboard(Key.REVIEW_CLICK)
        keyboard(Key.REVIEW_LONG_CLICK)
        keyboard(Key.REVIEW_MOVE_TO_FOCUS)
        keyboard(Key.FOCUS_REVIEW_CURSOR)
        keyboard(Key.REVIEW_CURSOR_ON)
        keyboard(Key.REVIEW_CURSOR_OFF)
        keyboard(Key.RECOGNIZE_SCREEN_TEXT, available = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
      }

    private fun itemSwipes() =
      category(R.string.commands_category_item_swipes) {
        for (command in ItemSwipe.Command.entries) {
          gesture(command.valueRes, command.labelRes, available = ItemSwipe.isSupported())
        }
      }

    private fun activation() =
      category(R.string.commands_category_activation) {
        gesture(
          R.string.shortcut_value_perform_click_action,
          R.string.shortcut_perform_click_action,
          Key.PERFORM_CLICK,
        )
        gesture(
          R.string.shortcut_value_perform_long_click_action,
          R.string.shortcut_perform_long_click_action,
          Key.PERFORM_LONG_CLICK,
        )
        gesture(R.string.shortcut_value_touch_click_action, R.string.shortcut_touch_click_action)
        keyboard(Key.TOUCH_HOLD_FOCUS, available = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
        for (kind in ButtonCommands.Kind.entries) {
          gesture(kind.valueRes, kind.labelRes)
        }
        gesture(
          R.string.shortcut_value_perform_double_click_action,
          R.string.shortcut_perform_double_click_action,
          Key.PERFORM_DOUBLE_CLICK,
          available = FeatureFlagReader.enableDoubleClickKeyboard(context),
        )
        gesture(
          R.string.shortcut_value_show_custom_actions,
          R.string.shortcut_show_custom_actions,
          Key.SHOW_ACTIONS,
        )
        gesture(R.string.shortcut_value_text_entities, R.string.title_text_entities)
        gesture(R.string.shortcut_value_label, R.string.title_labeling_show_or_hide_controls)
        gesture(
          R.string.shortcut_value_sandfly_breakout,
          R.string.shortcut_sandfly_breakout,
          Key.SHOW_GLOBAL_CONTEXT_MENU,
        )
        gesture(
          R.string.shortcut_value_pass_through_next_gesture,
          R.string.shortcut_pass_through_next,
          available = FeatureSupport.supportPassthrough(),
        )
        gesture(
          R.string.shortcut_value_toggle_direct_touch_app,
          R.string.shortcut_toggle_direct_touch_app,
          available = FeatureSupport.supportPassthrough(),
        )
        gesture(
          R.string.shortcut_value_toggle_double_tap_taps_app,
          R.string.shortcut_toggle_double_tap_taps_app,
          available = FeatureSupport.supportPassthrough(),
        )
        gesture(
          R.string.shortcut_value_screen_grid,
          R.string.screen_grid_title,
          available = ScreenGrid.isSupported() && !wear,
        )
        gesture(
          R.string.shortcut_value_saved_points,
          R.string.saved_points_title,
          available = ScreenGrid.isSupported() && !wear,
        )
        gesture(
          R.string.shortcut_value_name_grid_point,
          R.string.screen_grid_name_point,
          available = ScreenGrid.isSupported() && !wear,
        )
        keyboard(Key.TOGGLE_KEY_COMBO_PASS_THROUGH_ONCE)
        keyboard(Key.TOGGLE_PASS_KEYS_TO_APP)
        gesture(R.string.shortcut_value_toggle_ctrl_to_app, R.string.shortcut_toggle_ctrl_to_app)
        keyboard(Key.TOGGLE_KEYBOARD_INPUT)
      }

    private fun scrolling() =
      category(R.string.commands_category_scrolling) {
        gesture(R.string.shortcut_value_scroll_forward, R.string.shortcut_scroll_forward)
        gesture(R.string.shortcut_value_scroll_back, R.string.shortcut_scroll_back)
        val directions = FeatureSupport.isMultiFingerGestureSupported() && !wear
        gesture(R.string.shortcut_value_scroll_up, R.string.shortcut_scroll_up, available = directions)
        gesture(
          R.string.shortcut_value_scroll_down,
          R.string.shortcut_scroll_down,
          available = directions,
        )
        gesture(
          R.string.shortcut_value_scroll_left,
          R.string.shortcut_scroll_left,
          available = directions,
        )
        gesture(
          R.string.shortcut_value_scroll_right,
          R.string.shortcut_scroll_right,
          available = directions,
        )
        gesture(R.string.shortcut_value_scroll_to_top, R.string.shortcut_scroll_to_top)
        gesture(R.string.shortcut_value_scroll_to_bottom, R.string.shortcut_scroll_to_bottom)
        // The pull passes through touch exploration, which needs Android 11.
        gesture(
          R.string.shortcut_value_refresh,
          R.string.shortcut_refresh,
          Key.REFRESH,
          available = FeatureSupport.supportPassthrough(),
        )
        gesture(
          R.string.shortcut_value_zoom_in,
          R.string.shortcut_zoom_in,
          available = Zoom.isSupported(),
        )
        gesture(
          R.string.shortcut_value_zoom_out,
          R.string.shortcut_zoom_out,
          available = Zoom.isSupported(),
        )
      }

    private fun textNavigation() =
      category(R.string.shortcut_title_navigate_by_text) {
        navigationActions(0)
        gesture(R.string.shortcut_value_text_start, R.string.shortcut_text_start)
        gesture(R.string.shortcut_value_text_end, R.string.shortcut_text_end)
      }

    private fun elementNavigation() =
      category(R.string.shortcut_title_navigate_by_element) {
        navigationActions(1)
        navigationActions(2)
      }

    private fun tables() =
      category(R.string.commands_category_tables) {
        val tableGestures = FeatureFlagReader.enableTableNavigation(context)
        gesture(R.string.shortcut_value_row_down, R.string.shortcut_row_down, available = tableGestures)
        gesture(R.string.shortcut_value_row_up, R.string.shortcut_row_up, available = tableGestures)
        gesture(
          R.string.shortcut_value_column_right,
          R.string.shortcut_column_right,
          available = tableGestures,
        )
        gesture(
          R.string.shortcut_value_column_left,
          R.string.shortcut_column_left,
          available = tableGestures,
        )
        keyboard(Key.NAVIGATE_NEXT_ROW)
        keyboard(Key.NAVIGATE_PREVIOUS_ROW)
        keyboard(Key.NAVIGATE_NEXT_COLUMN)
        keyboard(Key.NAVIGATE_PREVIOUS_COLUMN)
        keyboard(Key.NAVIGATE_PREVIOUS_ROW_BOUNDS)
        keyboard(Key.NAVIGATE_NEXT_ROW_BOUNDS)
        keyboard(Key.NAVIGATE_PREVIOUS_COLUMN_BOUNDS)
        keyboard(Key.NAVIGATE_NEXT_COLUMN_BOUNDS)
        keyboard(Key.NAVIGATE_PREVIOUS_TABLE_BOUNDS)
        keyboard(Key.NAVIGATE_NEXT_TABLE_BOUNDS)
        keyboard(Key.ANNOUNCE_ROW_HEADER)
        keyboard(Key.ANNOUNCE_COLUMN_HEADER)
      }

    private fun web() =
      category(R.string.commands_category_web) {
        gesture(
          R.string.shortcut_value_toggle_browse_mode,
          R.string.keycombo_menu_other_toggle_browse_mode,
          Key.TOGGLE_BROWSE_MODE_EXTRA,
        )
        keyboard(Key.SHOW_HEADING_LIST)
        keyboard(Key.SHOW_LANDMARK_LIST)
        keyboard(Key.SHOW_LINK_LIST)
        keyboard(Key.SHOW_CONTROL_LIST)
        keyboard(Key.SHOW_TABLE_LIST)
        keyboard(Key.READ_LINK_URL)
        keyboard(Key.READ_CURRENT_URL)
      }

    private fun reading() =
      category(R.string.shortcut_title_reading_control) {
        gesture(
          R.string.shortcut_value_read_from_top,
          R.string.shortcut_read_from_top,
          Key.READ_FROM_TOP,
        )
        gesture(
          R.string.shortcut_value_read_from_current,
          R.string.shortcut_read_from_current,
          Key.READ_FROM_CURSOR_ITEM,
        )
        gesture(
          R.string.shortcut_value_read_from_current_by_reading_control,
          R.string.shortcut_read_from_current_by_reading_control,
        )
        gesture(
          R.string.shortcut_value_repeat_last_spoken_phrase,
          R.string.title_repeat_last_spoken_phrase,
          Key.REPEAT_LAST_SPOKEN_PHRASE,
        )
        gesture(
          R.string.shortcut_value_repeat_last_spoken_phrase_slower,
          R.string.title_repeat_last_spoken_phrase_slower,
        )
        gesture(
          R.string.shortcut_value_spell_last_spoken_phrase,
          R.string.title_spell_last_spoken_phrase,
        )
        gesture(R.string.shortcut_value_speech_history, R.string.title_speech_history)
        gesture(
          R.string.shortcut_value_translate_last_spoken_phrase,
          R.string.title_translate_last_spoken_phrase,
        )
        gesture(
          R.string.shortcut_value_toggle_auto_translation,
          R.string.title_pref_translation_auto,
        )
        gesture(
          R.string.shortcut_value_announce_phonetic_pronunciation,
          R.string.shortcut_announce_phonetic_pronunciation,
          Key.ANNOUNCE_PHONETIC_PRONUNCIATION,
          available = FeatureFlagReader.enableAnnouncePhoneticPronunciation(context),
        )
        gesture(
          R.string.shortcut_value_describe_text_formatting,
          R.string.title_text_formatting_menu,
          Key.ANNOUNCE_RICH_TEXT_DESCRIPTION,
          available = FeatureFlagReader.enableTextFormattingSummary(context),
        )
        gesture(R.string.shortcut_value_announce_status, R.string.shortcut_announce_status)
        gesture(R.string.shortcut_value_speak_position, R.string.shortcut_speak_position)
        gesture(R.string.shortcut_value_speak_coordinates, R.string.shortcut_speak_coordinates)
        gesture(R.string.shortcut_value_toggle_list_reading, R.string.list_reading_action_on)
        gesture(R.string.shortcut_value_explore_math, R.string.math_explore)
        gesture(R.string.shortcut_value_explore_chart, R.string.math_explore_chart)
        gesture(R.string.shortcut_value_math_menu, R.string.math_menu)
        gesture(
          R.string.shortcut_value_toggle_item_monitoring,
          R.string.shortcut_toggle_item_monitoring,
        )
        gesture(
          R.string.shortcut_value_announce_current_time_and_date,
          R.string.shortcut_announce_current_time_and_date,
          Key.ANNOUNCE_CURRENT_TIME_AND_DATE,
          available = FeatureFlagReader.enableAnnounceCurrentTimeAndDate(context),
        )
        gesture(R.string.shortcut_value_speak_current_time, R.string.shortcut_speak_current_time)
        gesture(
          R.string.shortcut_value_announce_battery_state,
          R.string.shortcut_announce_battery_state,
          Key.ANNOUNCE_BATTERY_STATE,
          available = FeatureFlagReader.enableAnnounceBatteryState(context),
        )
        gesture(
          R.string.shortcut_value_speak_bluetooth_battery,
          R.string.shortcut_speak_bluetooth_battery,
        )
        gesture(R.string.shortcut_value_say_caller, R.string.shortcut_say_caller)
        gesture(
          R.string.shortcut_value_announce_current_title,
          R.string.shortcut_announce_current_title,
          Key.ANNOUNCE_CURRENT_TITLE,
          available = FeatureFlagReader.enableAnnounceCurrentTitle(context),
        )
        gesture(
          R.string.shortcut_value_control_telling_time,
          R.string.shortcut_control_speak_time,
          available = wear,
        )
      }

    private fun speech() =
      category(R.string.commands_category_speech) {
        gesture(
          R.string.shortcut_value_pause_or_resume_feedback,
          R.string.shortcut_pause_or_resume_feedback,
        )
        gesture(
          R.string.shortcut_value_toggle_voice_feedback,
          R.string.shortcut_toggle_voice_feedback,
          Key.TOGGLE_VOICE_FEEDBACK,
        )
        gesture(
          R.string.shortcut_value_speech_rate_increase,
          R.string.shortcut_speech_rate_increase,
          Key.SPEECH_RATE_INCREASE,
          available = FeatureFlagReader.enableSpeechRateKeyboard(context),
        )
        gesture(
          R.string.shortcut_value_speech_rate_decrease,
          R.string.shortcut_speech_rate_decrease,
          Key.SPEECH_RATE_DECREASE,
          available = FeatureFlagReader.enableSpeechRateKeyboard(context),
        )
        gesture(
          R.string.shortcut_value_speech_pitch_increase,
          R.string.shortcut_speech_pitch_increase,
          Key.SPEECH_PITCH_INCREASE,
          available = FeatureFlagReader.enableSpeechPitchKeyboard(context),
        )
        gesture(
          R.string.shortcut_value_speech_pitch_decrease,
          R.string.shortcut_speech_pitch_decrease,
          Key.SPEECH_PITCH_DECREASE,
          available = FeatureFlagReader.enableSpeechPitchKeyboard(context),
        )
        keyboard(Key.SPEECH_VOLUME_INCREASE)
        keyboard(Key.SPEECH_VOLUME_DECREASE)
        keyboard(Key.RESET_SPEECH_SETTINGS)
        gesture(
          R.string.shortcut_value_show_language_options,
          R.string.shortcut_show_language_options,
          Key.SHOW_LANGUAGES_AVAILABLE,
        )
        gesture(
          R.string.shortcut_value_toggle_switch_languages,
          R.string.title_pref_switch_languages,
        )
        gesture(
          R.string.shortcut_value_toggle_identify_languages_from_words,
          R.string.title_pref_identify_languages_from_words,
        )
        gesture(
          R.string.shortcut_value_toggle_speech_dictionary,
          R.string.shortcut_toggle_speech_dictionary,
        )
        gesture(
          R.string.shortcut_value_toggle_speech_earpiece,
          R.string.shortcut_toggle_speech_earpiece,
        )
        gesture(
          R.string.shortcut_value_voice_profiles,
          R.string.shortcut_voice_profiles,
          Key.SHOW_VOICE_PROFILES,
        )
        gesture(
          R.string.shortcut_value_next_voice_profile,
          R.string.shortcut_next_voice_profile,
          Key.NEXT_VOICE_PROFILE,
        )
        gesture(
          R.string.shortcut_value_previous_voice_profile,
          R.string.shortcut_previous_voice_profile,
          Key.PREVIOUS_VOICE_PROFILE,
        )
        keyboard(Key.CYCLE_PUNCTUATION_VERBOSITY)
        keyboard(Key.CYCLE_TYPING_ECHO)
        gesture(
          R.string.shortcut_value_control_text_formatting,
          R.string.title_switch_text_formatting,
          available = FeatureFlagReader.enableTextFormattingInline(context),
        )
        gesture(
          R.string.shortcut_value_toggle_equalizer,
          R.string.title_pref_speech_equalizer_on,
          available = !wear,
        )
        gesture(R.string.shortcut_value_emoji_menu, R.string.title_pref_emoji_speech)
        gesture(R.string.shortcut_value_keyboard_echo_on_screen, R.string.title_keyboard_echo_on_screen)
        gesture(
          R.string.shortcut_value_keyboard_echo_physical,
          R.string.title_keyboard_echo_physical,
          available = !wear,
        )
        gesture(
          R.string.shortcut_value_keyboard_echo_braille_keyboard,
          R.string.title_keyboard_echo_braille_keyboard,
          available = !wear,
        )
        gesture(
          R.string.shortcut_value_keyboard_echo_braille_display,
          R.string.title_keyboard_echo_braille_display,
          available = !wear,
        )
        gesture(
          R.string.shortcut_value_keyboard_echo_handwriting,
          R.string.title_keyboard_echo_handwriting_keyboard,
          available = !wear,
        )
        gesture(R.string.shortcut_value_toggle_audio_ducking, R.string.title_pref_use_audio_focus)
        gesture(
          R.string.shortcut_value_toggle_vibration,
          R.string.title_pref_vibration,
          available = FeatureSupport.isVibratorSupported(context),
        )
        keyboard(Key.TOGGLE_SOUND_FEEDBACK)
        keyboard(Key.OPEN_TTS_SETTINGS)
      }

    private fun readingControls() =
      category(R.string.title_pref_category_selector_menu) {
        gesture(
          R.string.shortcut_value_select_next_setting,
          R.string.shortcut_select_next_setting,
          Key.SELECT_NEXT_READING_MENU,
        )
        gesture(
          R.string.shortcut_value_select_previous_setting,
          R.string.shortcut_select_previous_setting,
          Key.SELECT_PREVIOUS_READING_MENU,
        )
        gesture(
          R.string.shortcut_value_select_first_setting,
          R.string.shortcut_select_first_setting,
        )
        gesture(
          R.string.shortcut_value_selected_setting_next_action,
          R.string.shortcut_selected_setting_next_action,
          Key.ADJUST_READING_MENU_DOWN,
        )
        gesture(
          R.string.shortcut_value_selected_setting_previous_action,
          R.string.shortcut_selected_setting_previous_action,
          Key.ADJUST_READING_MENU_UP,
        )
        gesture(
          R.string.shortcut_value_write_reading_control,
          R.string.shortcut_write_reading_control,
        )
        gesture(
          R.string.shortcut_value_next_reading_control_list,
          R.string.shortcut_next_reading_control_list,
        )
        gesture(
          R.string.shortcut_value_previous_reading_control_list,
          R.string.shortcut_previous_reading_control_list,
        )
        val prefs = SharedPreferencesUtils.getSharedPreferences(context)
        for (selection in ReadingControlCommands.selections(context, prefs)) {
          commands.add(Command(selection.value, selection.label, keyboardAction = null))
        }
      }

    private fun textEditing() =
      category(R.string.shortcut_title_text_editing) {
        gesture(
          R.string.shortcut_value_start_selection_mode,
          R.string.title_edittext_breakout_start_selection_mode,
          Key.TOGGLE_SELECTION,
        )
        gesture(R.string.shortcut_value_select_all, android.R.string.selectAll)
        gesture(R.string.shortcut_value_clear_selection, R.string.title_clear_selection)
        gesture(R.string.shortcut_value_copy, android.R.string.copy)
        gesture(R.string.shortcut_value_add_to_clipboard, R.string.shortcut_add_to_clipboard)
        gesture(R.string.shortcut_value_clipboard_history, R.string.title_clipboard_history)
        gesture(R.string.shortcut_value_editing_menu, R.string.title_editing_menu)
        gesture(R.string.shortcut_value_cut, android.R.string.cut)
        gesture(R.string.shortcut_value_paste, android.R.string.paste)
        gesture(R.string.shortcut_value_submit_text, R.string.shortcut_submit_text)
        gesture(R.string.shortcut_value_new_line, R.string.shortcut_new_line)
        gesture(R.string.shortcut_value_clear_text, R.string.shortcut_clear_text)
        gesture(
          R.string.shortcut_value_copy_to_start_of_document,
          R.string.shortcut_copy_to_start_of_document,
        )
        gesture(
          R.string.shortcut_value_copy_to_end_of_document,
          R.string.shortcut_copy_to_end_of_document,
        )
        gesture(
          R.string.shortcut_value_delete_to_start_of_document,
          R.string.shortcut_delete_to_start_of_document,
        )
        gesture(
          R.string.shortcut_value_delete_to_end_of_document,
          R.string.shortcut_delete_to_end_of_document,
        )
        gesture(R.string.shortcut_value_character_count, R.string.shortcut_character_count)
        gesture(
          R.string.shortcut_value_character_count_of_focused_item,
          R.string.shortcut_character_count_of_focused_item,
        )
        gesture(R.string.shortcut_value_read_text_field, R.string.shortcut_read_text_field)
        gesture(
          R.string.shortcut_value_translate_text_field,
          R.string.shortcut_translate_text_field,
        )
        gesture(
          R.string.shortcut_value_correct_text_field,
          R.string.shortcut_correct_text_field,
        )
        gesture(
          R.string.shortcut_value_copy_last_spoken_phrase,
          R.string.title_copy_last_spoken_phrase,
          Key.COPY_LAST_SPOKEN_PHRASE,
        )
        gesture(
          R.string.shortcut_value_add_last_spoken_phrase_to_clipboard,
          R.string.title_add_last_spoken_phrase_to_clipboard,
        )
        gesture(
          R.string.shortcut_value_select_last_spoken_phrase_word_by_word,
          R.string.title_select_last_spoken_phrase_word_by_word,
        )
        gesture(
          R.string.shortcut_value_copy_text_from_screen,
          R.string.title_copy_text_from_screen,
        )
        gesture(R.string.shortcut_value_continuous_copy, R.string.title_continuous_copy)
        gesture(R.string.shortcut_value_granular_editing, R.string.granular_editing_title)
        gesture(R.string.shortcut_value_insert_math, R.string.math_editor_title)
        gesture(R.string.shortcut_value_typo_suggestions, R.string.title_edittext_typo_suggestions)
        // The SandFly keyboard is in the phone build only.
        gesture(
          R.string.shortcut_value_search_emoji,
          R.string.shortcut_search_emoji,
          available = !FormFactorUtils.isAndroidWear(),
        )
        gesture(
          R.string.shortcut_value_choose_symbol,
          R.string.shortcut_choose_symbol,
          available = !FormFactorUtils.isAndroidWear(),
        )
        gesture(
          R.string.shortcut_value_toggle_editing_mode,
          R.string.shortcut_toggle_editing_mode,
          available = !FormFactorUtils.isAndroidWear(),
        )
        gesture(
          R.string.shortcut_value_spell_password_field,
          R.string.shortcut_spell_password_field,
          available = !FormFactorUtils.isAndroidWear(),
        )
        gesture(
          R.string.shortcut_value_toggle_braille_input,
          R.string.shortcut_toggle_braille_input,
          available = !FormFactorUtils.isAndroidWear(),
        )
        gesture(
          R.string.shortcut_value_next_word_suggestion,
          R.string.shortcut_next_word_suggestion,
          available = !FormFactorUtils.isAndroidWear(),
        )
        gesture(
          R.string.shortcut_value_previous_word_suggestion,
          R.string.shortcut_previous_word_suggestion,
          available = !FormFactorUtils.isAndroidWear(),
        )
        gesture(
          R.string.shortcut_value_type_word_suggestion,
          R.string.shortcut_type_word_suggestion,
          available = !FormFactorUtils.isAndroidWear(),
        )
        gesture(
          R.string.shortcut_value_next_keyboard_language,
          R.string.shortcut_next_keyboard_language,
          available = !FormFactorUtils.isAndroidWear(),
        )
        gesture(
          R.string.shortcut_value_previous_keyboard_language,
          R.string.shortcut_previous_keyboard_language,
          available = !FormFactorUtils.isAndroidWear(),
        )
        gesture(R.string.shortcut_value_dictate, R.string.shortcut_dictate)
        gesture(R.string.shortcut_value_voice_editing, R.string.shortcut_voice_editing)
        gesture(
          R.string.shortcut_value_typing_method_menu,
          R.string.shortcut_typing_method_menu,
          available = !FormFactorUtils.isAndroidTv(),
        )
        gesture(
          R.string.shortcut_value_switch_keyboard,
          R.string.shortcut_switch_keyboard,
          available = FeatureSupport.supportSwitchToInputMethod(),
        )
        gesture(
          R.string.shortcut_value_previous_keyboard,
          R.string.shortcut_previous_keyboard,
          available = FeatureSupport.supportSwitchToInputMethod(),
        )
      }

    private fun device() =
      category(R.string.shortcut_title_system_actions) {
        gesture(R.string.shortcut_value_home, R.string.shortcut_home, Key.HOME)
        gesture(R.string.shortcut_value_back, R.string.shortcut_back, Key.BACK)
        gesture(R.string.shortcut_value_overview, R.string.shortcut_overview, Key.RECENT_APPS)
        gesture(R.string.shortcut_value_system_overview, R.string.shortcut_system_overview)
        gesture(R.string.shortcut_value_previous_app, R.string.shortcut_previous_app)
        gesture(R.string.shortcut_value_newer_app, R.string.shortcut_next_app)
        gesture(R.string.shortcut_value_last_app, R.string.shortcut_last_app)
        gesture(R.string.shortcut_value_take_screenshot, R.string.shortcut_take_screenshot)
        gesture(R.string.shortcut_value_answer_call, R.string.shortcut_answer_call)
        gesture(R.string.shortcut_value_end_call, R.string.shortcut_end_call)
        gesture(R.string.shortcut_value_split_screen, R.string.title_split_screen, Key.SHOW_SPLIT_SCREEN)
        gesture(
          R.string.shortcut_value_notifications,
          R.string.shortcut_notifications,
          Key.NOTIFICATIONS,
        )
        gesture(
          R.string.shortcut_value_system_notifications,
          R.string.shortcut_system_notifications,
        )
        gesture(R.string.shortcut_value_quick_settings, R.string.shortcut_quick_settings)
        gesture(
          R.string.shortcut_value_system_quick_settings,
          R.string.shortcut_system_quick_settings,
        )
        gesture(R.string.shortcut_value_lock_screen, R.string.shortcut_lock_screen)
        gesture(R.string.shortcut_value_power_menu, R.string.shortcut_power_menu)
        gesture(R.string.shortcut_value_restart_phone, R.string.shortcut_restart_phone)
        gesture(R.string.shortcut_value_power_off_phone, R.string.shortcut_power_off_phone)
        val systemActions = FeatureSupport.supportGetSystemActions(context)
        gesture(R.string.shortcut_value_all_apps, R.string.shortcut_all_apps, available = systemActions)
        gesture(
          R.string.shortcut_value_a11y_button,
          R.string.shortcut_a11y_button,
          available = systemActions,
        )
        gesture(
          R.string.shortcut_value_a11y_button_long_press,
          R.string.shortcut_a11y_button_long_press,
          available = systemActions,
        )
        gesture(R.string.shortcut_value_toggle_magnification, R.string.shortcut_toggle_magnification)
        gesture(
          R.string.shortcut_value_toggle_color_inversion,
          R.string.shortcut_toggle_color_inversion,
        )
        gesture(
          R.string.shortcut_value_toggle_do_not_disturb,
          R.string.shortcut_toggle_do_not_disturb,
        )
        gesture(
          R.string.shortcut_value_system_actions_menu,
          R.string.system_actions,
          available = systemActions,
        )
        gesture(R.string.shortcut_value_write_app_name, R.string.shortcut_write_app_name)
        gesture(R.string.shortcut_value_braille_app_name, R.string.shortcut_braille_app_name)
        gesture(R.string.shortcut_value_keyboard_app_name, R.string.shortcut_keyboard_app_name)
        gesture(
          R.string.shortcut_value_braille_command_line,
          R.string.shortcut_braille_command_line,
          available = !wear,
        )
        gesture(R.string.shortcut_value_keyboard_command_line, R.string.shortcut_keyboard_command_line)
        gesture(
          R.string.shortcut_value_voice_commands,
          R.string.shortcut_voice_commands,
          Key.OPEN_VOICE_COMMANDS,
          available = SandFlyFeatureSupport.supportSpeechRecognize(),
        )
      }

    private fun media() =
      category(R.string.commands_category_media) {
        if (FeatureSupport.supportMediaControls()) {
          gesture(
            R.string.shortcut_value_dictate_or_media_control,
            R.string.shortcut_dictate_or_media_control,
          )
          gesture(
            R.string.shortcut_value_media_control,
            R.string.shortcut_media_control,
            Key.PLAY_PAUSE_MEDIA,
          )
        }
        gesture(R.string.shortcut_value_next_track, R.string.shortcut_next_track)
        gesture(R.string.shortcut_value_previous_track, R.string.shortcut_previous_track)
        gesture(R.string.shortcut_value_rewind, R.string.shortcut_rewind)
        gesture(R.string.shortcut_value_fast_forward, R.string.shortcut_fast_forward)
        gesture(R.string.shortcut_value_increase_volume, R.string.shortcut_increase_volume)
        gesture(R.string.shortcut_value_decrease_volume, R.string.shortcut_decrease_volume)
        gesture(
          R.string.shortcut_value_increase_media_volume,
          R.string.shortcut_increase_media_volume,
        )
        gesture(
          R.string.shortcut_value_decrease_media_volume,
          R.string.shortcut_decrease_media_volume,
        )
      }

    private fun notifications() =
      category(R.string.notification_category_title) {
        gesture(R.string.shortcut_value_read_notifications, R.string.shortcut_read_notifications)
        gesture(
          R.string.shortcut_value_read_last_notification,
          R.string.shortcut_read_last_notification,
        )
        gesture(R.string.shortcut_value_stop_notification, R.string.shortcut_stop_notification)
        gesture(
          R.string.shortcut_value_toggle_notification_speech,
          R.string.shortcut_toggle_notification_speech,
        )
        gesture(
          R.string.shortcut_value_toggle_time_announcements,
          R.string.shortcut_toggle_time_announcements,
        )
      }

    private fun descriptions() =
      category(R.string.title_pref_image_and_screen_descriptions) {
        val captions = ImageCaptioner.supportsImageCaption(context)
        gesture(
          R.string.shortcut_value_take_picture_and_describe,
          R.string.title_take_picture_and_describe,
          available = captions && LiveRecognition.isSupported(context),
        )
        gesture(
          R.string.shortcut_value_describe_image,
          R.string.title_image_caption,
          Key.DESCRIBE_IMAGE,
          available = captions,
        )
        gesture(
          R.string.shortcut_value_speak_image_description,
          R.string.title_speak_image_description,
          available = captions,
        )
        gesture(
          R.string.shortcut_value_ask_about_image,
          R.string.title_ask_about_image,
          available = captions && GeminiConfiguration.imageQnaEnabled(context),
        )
        val screen = captions && GeminiConfiguration.screenOverviewEnabled(context)
        gesture(
          R.string.shortcut_value_screen_overview,
          R.string.title_summarize_view,
          Key.SCREEN_OVERVIEW,
          available = screen,
        )
        gesture(
          R.string.shortcut_value_speak_screen_description,
          R.string.title_speak_screen_description,
          available = screen,
        )
        gesture(
          R.string.shortcut_value_ask_about_screen,
          R.string.title_ask_about_screen,
          available = screen,
        )
        val screenshots = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
        gesture(
          R.string.shortcut_value_read_text_in_image,
          R.string.title_read_text_in_image,
          available = captions,
        )
        gesture(
          R.string.shortcut_value_read_text_on_screen,
          R.string.title_read_text_on_screen,
          available = captions,
        )
        gesture(
          R.string.shortcut_value_read_subtitles,
          R.string.title_read_subtitles,
          available = screenshots,
        )
        gesture(
          R.string.shortcut_value_read_subtitles_in_focused_item,
          R.string.title_read_subtitles_in_focused_item,
          available = screenshots,
        )
        gesture(
          R.string.shortcut_value_share_focused_image,
          R.string.title_share_focused_image,
          available = screenshots,
        )
        gesture(
          R.string.shortcut_value_share_screenshot,
          R.string.title_share_screenshot,
          available = screenshots,
        )
        gesture(
          R.string.shortcut_value_save_focused_image,
          R.string.title_save_focused_image,
          available = screenshots,
        )
        // Every AI response can be reported, whichever feature gave it.
        gesture(R.string.shortcut_value_report_ai_response, R.string.shortcut_report_ai_response)
        // SandFly Pro's screen recognition commands, named by the module.
        SandflyAi.features?.let {
          for ((value, label) in it.commands(context)) {
            commands.add(Command(value, label, null))
          }
        }
      }

    private fun placeMarkers() =
      category(R.string.title_place_markers) {
        // Watches have no Place markers reading control, and don't know which activity is shown.
        if (wear) return@category
        commands.addAll(PlaceMarkerCommands.commands(context))
      }

    private fun liveRecognition() =
      category(R.string.live_recognition_title) {
        if (!LiveRecognition.isSupported(context)) return@category
        for (mode in RecognitionMode.entries) {
          commands.add(
            Command(
              LiveRecognition.commandOf(mode),
              context.getString(R.string.shortcut_live_recognition_mode, context.getString(mode.label)),
              keyboardAction = null,
            )
          )
        }
        commands.add(
          Command(
            LiveRecognition.STOP_COMMAND,
            context.getString(R.string.shortcut_stop_live_recognition),
            keyboardAction = null,
          )
        )
      }

    private fun keyboardKeys() =
      category(R.string.shortcut_title_keyboard_keys) {
        gesture(R.string.shortcut_value_press_key_tab, R.string.shortcut_press_key_tab, available = !wear)
        gesture(R.string.shortcut_value_press_key_shift_tab, R.string.shortcut_press_key_shift_tab, available = !wear)
        gesture(R.string.shortcut_value_press_key_escape, R.string.shortcut_press_key_escape, available = !wear)
        gesture(R.string.shortcut_value_press_key_enter, R.string.shortcut_press_key_enter, available = !wear)
        gesture(R.string.shortcut_value_press_key_up, R.string.shortcut_press_key_up, available = !wear)
        gesture(R.string.shortcut_value_press_key_down, R.string.shortcut_press_key_down, available = !wear)
        gesture(R.string.shortcut_value_press_key_left, R.string.shortcut_press_key_left, available = !wear)
        gesture(R.string.shortcut_value_press_key_right, R.string.shortcut_press_key_right, available = !wear)
        gesture(R.string.shortcut_value_press_key_home, R.string.shortcut_press_key_home, available = !wear)
        gesture(R.string.shortcut_value_press_key_end, R.string.shortcut_press_key_end, available = !wear)
        gesture(R.string.shortcut_value_press_key_page_up, R.string.shortcut_press_key_page_up, available = !wear)
        gesture(R.string.shortcut_value_press_key_page_down, R.string.shortcut_press_key_page_down, available = !wear)
        gesture(R.string.shortcut_value_press_key_forward_delete, R.string.shortcut_press_key_forward_delete, available = !wear)
        if (!wear) {
          for (number in 1..12) {
            commands.add(
              Command(
                KeyPresses.PRESS_PREFIX + "F" + number,
                context.getString(R.string.shortcut_press_key_function, number),
                keyboardAction = null,
              )
            )
          }
        }
        gesture(R.string.shortcut_value_key_modifier_control, R.string.shortcut_key_modifier_control, available = !wear)
        gesture(R.string.shortcut_value_key_modifier_alt, R.string.shortcut_key_modifier_alt, available = !wear)
        gesture(R.string.shortcut_value_key_modifier_shift, R.string.shortcut_key_modifier_shift, available = !wear)
      }

    private fun braille() =
      category(R.string.title_pref_braille) {
        val display = FeatureSupport.supportBrailleDisplay(context)
        gesture(
          R.string.shortcut_value_braille_keyboard,
          R.string.shortcut_braille_keyboard,
          available = FeatureSupport.supportSwitchToInputMethod() && !wear,
        )
        gesture(
          R.string.shortcut_value_braille_commands,
          R.string.shortcut_braille_commands,
          available = !wear,
        )
        gesture(R.string.shortcut_value_braille_find_text, R.string.shortcut_braille_find_text, available = !wear)
        gesture(
          R.string.shortcut_value_braille_find_next_text,
          R.string.shortcut_braille_find_next_text,
          available = !wear,
        )
        gesture(
          R.string.shortcut_value_braille_find_previous_text,
          R.string.shortcut_braille_find_previous_text,
          available = !wear,
        )
        gesture(
          R.string.shortcut_value_toggle_braille_speech,
          R.string.shortcut_toggle_braille_speech,
          available = display,
        )
        gesture(
          R.string.shortcut_value_braille_command_profiles,
          R.string.shortcut_braille_command_profiles,
          available = !wear,
        )
        gesture(
          R.string.shortcut_value_next_braille_command_profile,
          R.string.shortcut_next_braille_command_profile,
          available = !wear,
        )
        gesture(
          R.string.shortcut_value_previous_braille_command_profile,
          R.string.shortcut_previous_braille_command_profile,
          available = !wear,
        )
        gesture(
          R.string.shortcut_value_toggle_braille_display,
          R.string.shortcut_toggle_braille_display,
          available = display && FeatureFlagReader.useGestureBrailleDisplayOnOff(context),
        )
        gesture(
          R.string.shortcut_value_braille_display_settings,
          R.string.shortcut_braille_display_settings,
          available = display,
        )
        gesture(R.string.shortcut_value_braille_notes, R.string.shortcut_braille_notes, available = !wear)
        keyboard(Key.TOGGLE_BRAILLE_CONTRACTED_MODE, available = display)
        keyboard(Key.TOGGLE_BRAILLE_ON_SCREEN_OVERLAY, available = display)
      }

    private fun sandFly() =
      category(R.string.commands_category_sandfly) {
        gesture(
          R.string.shortcut_value_pause_sandfly,
          R.string.title_pause_sandfly,
          Key.PAUSE_OR_RESUME_SANDFLY,
        )
        gesture(
          R.string.shortcut_value_show_hide_screen,
          R.string.title_show_hide_screen,
          Key.HIDE_OR_SHOW_SCREEN,
        )
        gesture(
          R.string.shortcut_value_toggle_keep_screen_on,
          R.string.shortcut_toggle_keep_screen_on,
        )
        gesture(
          R.string.shortcut_value_toggle_focus_indicator,
          R.string.title_pref_show_focus_indicator,
          available = FeatureSupport.supportCustomizingFocusIndicator(),
        )
        gesture(
          R.string.shortcut_value_screen_search,
          R.string.title_show_screen_search,
          Key.SEARCH_SCREEN_FOR_ITEM,
          available = !wear,
        )
        // SandFly AI names its own command, so its label is only in builds that include it.
        SandflyAi.features?.let {
          val value = context.getString(R.string.shortcut_value_ai_agent)
          commands.add(Command(value, it.agentCommandLabel(context), null))
        }
        gesture(R.string.shortcut_value_gesture_profiles, R.string.shortcut_gesture_profiles)
        gesture(
          R.string.shortcut_value_next_gesture_profile,
          R.string.shortcut_next_gesture_profile,
        )
        gesture(
          R.string.shortcut_value_previous_gesture_profile,
          R.string.shortcut_previous_gesture_profile,
        )
        gesture(R.string.shortcut_value_app_gestures_for_app, R.string.shortcut_app_gestures_for_app)
        gesture(R.string.shortcut_value_add_macro_for_app, R.string.shortcut_add_macro_for_app)
        gesture(R.string.shortcut_value_item_gestures_for_item, R.string.shortcut_item_gestures_for_item)
        gesture(R.string.shortcut_value_list_gestures, R.string.shortcut_list_gestures)
        gesture(R.string.shortcut_value_list_app_gestures, R.string.shortcut_list_app_gestures)
        gesture(R.string.shortcut_value_settings_profiles, R.string.shortcut_settings_profiles)
        gesture(
          R.string.shortcut_value_next_settings_profile,
          R.string.shortcut_next_settings_profile,
        )
        gesture(
          R.string.shortcut_value_previous_settings_profile,
          R.string.shortcut_previous_settings_profile,
        )
        gesture(R.string.shortcut_value_quick_tasks, R.string.shortcut_quick_tasks)
        gesture(
          R.string.shortcut_value_toggle_blackberry_mode,
          R.string.shortcut_toggle_blackberry_mode,
        )
        gesture(R.string.shortcut_value_toggle_arrow_key_nav, R.string.arrow_key_nav_toggle)
        gesture(
          R.string.shortcut_value_toggle_touch_lock,
          R.string.shortcut_toggle_touch_lock,
          available = FeatureSupport.supportGestureDetection(),
        )
        gesture(
          R.string.shortcut_value_toggle_tap_to_move_focus,
          R.string.shortcut_toggle_tap_to_move_focus,
          available = FeatureSupport.supportGestureDetection(),
        )
        gesture(
          R.string.shortcut_value_toggle_explore_by_touch,
          R.string.shortcut_toggle_explore_by_touch,
          available = !wear && !FormFactorUtils.isAndroidTv(),
        )
        gesture(R.string.shortcut_value_toggle_scripts, R.string.shortcut_toggle_scripts)
        gesture(
          R.string.shortcut_value_nvda_remote_connect,
          R.string.shortcut_nvda_remote_connect,
          available = !wear,
        )
        gesture(
          R.string.shortcut_value_nvda_remote_connect_link,
          R.string.shortcut_nvda_remote_connect_link,
          available = !wear,
        )
        gesture(
          R.string.shortcut_value_nvda_remote_switch,
          R.string.shortcut_nvda_remote_switch,
          available = !wear,
        )
        gesture(
          R.string.shortcut_value_nvda_remote_gesture_keys,
          R.string.shortcut_nvda_remote_gesture_keys,
          available = !wear,
        )
        gesture(R.string.shortcut_value_script_commands, R.string.shortcut_script_commands)
        gesture(R.string.shortcut_value_verbosity_settings, R.string.title_pref_selector_verbosity)
        gesture(R.string.shortcut_value_turn_off_sandfly, R.string.turn_off_sandfly)
        keyboard(Key.OPEN_SANDFLY_SETTINGS)
        keyboard(Key.OPEN_MANAGE_KEYBOARD_SHORTCUTS)
        gesture(R.string.shortcut_value_tutorial, R.string.shortcut_tutorial, Key.SHOW_TUTORIAL)
        gesture(
          R.string.shortcut_value_practice_gestures,
          R.string.shortcut_practice_gestures,
          available = !wear,
        )
        keyboard(
          Key.SHOW_LEARN_MODE_PAGE,
          available = FeatureFlagReader.enableKeyboardLearnModePage(context),
        )
        keyboard(Key.TOGGLE_KEY_PRACTICE)
        keyboard(Key.SHOW_KEYBOARD_SHORTCUTS_DIALOG)
        keyboard(Key.REPORT_ISSUE)
      }

    private fun developer() =
      category(R.string.title_pref_category_developer_settings) {
        val prefs = SharedPreferencesUtils.getSharedPreferences(context)
        gesture(R.string.shortcut_value_inspect_item, R.string.shortcut_inspect_item)
        gesture(R.string.shortcut_value_copy_item_details, R.string.shortcut_copy_item_details)
        gesture(R.string.shortcut_value_copy_screen_tree, R.string.shortcut_copy_screen_tree)
        gesture(
          R.string.shortcut_value_print_node_tree,
          R.string.shortcut_print_node_tree,
          available = prefs.getBoolean(context.getString(R.string.pref_tree_debug_key), false),
        )
        gesture(
          R.string.shortcut_value_print_performance_stats,
          R.string.shortcut_print_performance_stats,
          available =
            prefs.getBoolean(context.getString(R.string.pref_performance_stats_key), false),
        )
        gesture(
          R.string.shortcut_value_report_gesture,
          R.string.shortcut_report_gesture,
          available = GestureReporter.ENABLED && SettingsUtils.allowLinksOutOfSettings(context),
        )
      }

    private fun settingValues() =
      category(R.string.commands_category_setting_values) {
        val hidden = SelectorController.hiddenSettings(context).toSet()
        for (entry in ReadingControlCommands.ENTRIES) {
          if (entry.setting in hidden) continue
          val title = context.getString(entry.title)
          if (entry.toggle) {
            commands.add(Command(ReadingControlCommands.valueOf(entry.setting, true), title, null))
            continue
          }
          commands.add(
            Command(
              ReadingControlCommands.valueOf(entry.setting, true),
              context.getString(R.string.command_next_value, title),
              null,
            )
          )
          commands.add(
            Command(
              ReadingControlCommands.valueOf(entry.setting, false),
              context.getString(R.string.command_previous_value, title),
              null,
            )
          )
        }
      }

    private fun scripts() =
      category(R.string.title_pref_scripts) {
        for (entry in ScriptHostFactory.commands(context, all = false)) {
          commands.add(
            Command(
              entry.value,
              entry.label,
              keyboardAction = null,
              group = Group(entry.scriptId, entry.scriptName),
              labelInGroup = entry.title,
            )
          )
        }
      }

    private fun customMenus() =
      category(R.string.title_pref_custom_menus) {
        for (menu in CommandMenus.custom(SharedPreferencesUtils.getSharedPreferences(context))) {
          commands.add(Command(CommandMenus.commandOf(menu.id), menu.name, keyboardAction = null))
        }
      }

    /**
     * The macros in groups, in the order Macros lists them: each folder for all apps, the other
     * macros for all apps, then for each app, by name, its folders and its other macros. The folder
     * commands, Stop macro and Record a macro are in a last group, so every command has a group and
     * command lists show the groups; without a macro, they have none. Each command keeps the macro's
     * name as its label.
     */
    private fun macros() =
      category(R.string.title_pref_macros) {
        val prefs = SharedPreferencesUtils.getSharedPreferences(context)
        val macros = Macros.read(prefs)
        val folders = Macros.foldersWithIds(prefs)
        val appNames = HashMap<String, String>()
        fun appName(app: String) = appNames.getOrPut(app) { Macros.appName(context, app) }
        val byName = HashMap<Pair<String?, String>, Macros.Folder>()
        for (folder in folders) byName.putIfAbsent(folder.app to folder.name.lowercase(), folder)
        val inFolder = macros.groupBy { macro -> macro.folder?.let { byName[macro.app to it.lowercase()] } }
        val labels = HashMap<Macros.Folder, String>()
        fun label(folder: Macros.Folder) = labels.getOrPut(folder) { Macros.folderLabel(context, folder) }
        fun add(group: Group, list: List<Macros.Macro>) {
          for (macro in list) {
            commands.add(Command(Macros.commandOf(macro.id), macro.name, keyboardAction = null, group = group))
          }
        }
        fun addApp(app: String?) {
          for (folder in folders.filter { it.app == app }.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })) {
            add(Group(GROUP_FOLDER + folder.id, label(folder)), inFolder[folder].orEmpty())
          }
          val title = if (app == null) context.getString(R.string.macro_all_apps) else appName(app)
          add(Group(GROUP_APP + app.orEmpty(), title), inFolder[null].orEmpty().filter { it.app == app })
        }
        addApp(null)
        val apps = (macros.mapNotNull { it.app } + folders.mapNotNull { it.app }).distinct()
        for (app in apps.sortedWith(compareBy<String> { appName(it).lowercase() }.thenBy { it })) addApp(app)
        // Each folder opens a menu of its macros: the folders for all apps first, then those of apps.
        // Without a macro, this is the only group, and the list shows its commands without it.
        val others = if (macros.isEmpty()) null else Group(GROUP_OTHERS, context.getString(R.string.title_pref_macros))
        val order =
          compareBy<Macros.Folder>({ it.app != null }, { it.app?.let(::appName)?.lowercase() }, { it.app })
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.name }
        for (folder in folders.sortedWith(order)) {
          commands.add(Command(Macros.folderCommandOf(folder.id!!), label(folder), keyboardAction = null, group = others))
        }
        // Without a macro, there is nothing to stop.
        if (macros.isNotEmpty()) {
          commands.add(
            Command(Macros.STOP_COMMAND, context.getString(R.string.shortcut_stop_macro), keyboardAction = null, group = others)
          )
        }
        commands.add(
          Command(Macros.RECORD_COMMAND, context.getString(R.string.macro_record_new), keyboardAction = null, group = others)
        )
      }

    /** The Read widget command of each widget added in App widgets. */
    private fun appWidgets() =
      category(R.string.title_app_widgets) { commands.addAll(AppWidgetCommands.commands(context)) }

    private fun gestureProfiles() =
      category(R.string.title_pref_gesture_profiles) {
        val prefs = SharedPreferencesUtils.getSharedPreferences(context)
        // Without a profile, Default is the only choice and changes nothing.
        if (GestureProfiles.read(prefs).isEmpty()) return@category
        for ((id, name) in GestureProfiles.choices(context, prefs)) {
          commands.add(
            Command(
              GestureProfiles.valueOf(id),
              context.getString(R.string.shortcut_use_gesture_profile, name),
              keyboardAction = null,
            )
          )
        }
      }

    private fun brailleCommandProfiles() =
      category(R.string.title_braille_command_profiles) {
        val prefs = SharedPreferencesUtils.getSharedPreferences(context)
        // Without a profile, Default is the only choice and changes nothing.
        if (!BrailleCommands.hasProfiles(prefs)) return@category
        for ((id, name) in BrailleCommands.choices(context, prefs)) {
          commands.add(
            Command(
              BrailleCommands.valueOf(id),
              context.getString(R.string.shortcut_use_braille_command_profile, name),
              keyboardAction = null,
            )
          )
        }
      }

    private fun readingControlLists() =
      category(R.string.title_pref_reading_control_lists) {
        val prefs = SharedPreferencesUtils.getSharedPreferences(context)
        for (list in ReadingControlLists.read(prefs)) {
          for (next in listOf(true, false)) {
            commands.add(
              Command(
                ReadingControlLists.valueOf(list.id, next),
                ReadingControlLists.commandLabel(context, list.name, next),
                keyboardAction = null,
              )
            )
          }
        }
      }

    private fun voiceProfiles() =
      category(R.string.title_pref_voice_profiles) {
        val prefs = SharedPreferencesUtils.getSharedPreferences(context)
        // Without a profile, the default is the only choice and changes nothing.
        if (VoiceProfiles.ids(prefs).isEmpty()) return@category
        val ids = listOf("") + VoiceProfiles.ids(prefs)
        for (id in ids) {
          val label = VoiceProfileNames.commandLabel(context, prefs, VoiceProfileNames.commandOf(id))
          if (label != null) {
            commands.add(Command(VoiceProfileNames.commandOf(id), label, keyboardAction = null))
          }
        }
      }

    private fun openApp() =
      category(R.string.shortcut_title_open_app) {
        for (app in OpenAppActions.apps(context)) {
          commands.add(
            Command(
              app.value,
              context.getString(R.string.shortcut_open_app, app.label),
              keyboardAction = null,
            )
          )
        }
      }

    private fun appShortcuts() =
      category(R.string.title_pref_app_shortcuts) {
        for (shortcut in AppShortcutActions.shortcuts(context)) {
          commands.add(Command(shortcut.value, shortcut.label, keyboardAction = null))
        }
      }

    private fun accessibilityShortcuts() =
      category(R.string.shortcut_title_accessibility_shortcuts) {
        for (target in AccessibilityShortcutActions.targets(context)) {
          commands.add(Command(target.value, target.label, keyboardAction = null))
        }
      }

    private fun tiles(@StringRes titleRes: Int, tiles: List<TileCommands.Tile>) =
      category(titleRes) {
        for (tile in tiles) {
          commands.add(Command(tile.value, tile.label, keyboardAction = null))
        }
      }
  }

  /** The second keyboard actions of keyboard actions, which do the same with other keys. */
  private val SECOND_KEYS: Map<SandFlyPhysicalKeyboardShortcut?, SandFlyPhysicalKeyboardShortcut> =
    mapOf(
      Key.NAVIGATE_NEXT_PARAGRAPH to Key.NAVIGATE_NEXT_PARAGRAPH_EXTRA,
      Key.NAVIGATE_PREVIOUS_PARAGRAPH to Key.NAVIGATE_PREVIOUS_PARAGRAPH_EXTRA,
      Key.NAVIGATE_NEXT_LINK to Key.NAVIGATE_NEXT_LINK_EXTRA,
      Key.NAVIGATE_PREVIOUS_LINK to Key.NAVIGATE_PREVIOUS_LINK_EXTRA,
    )

  /** The keyboard actions that move to the same items as navigation gesture actions. */
  private val NAVIGATION_KEYS: Map<String, SandFlyPhysicalKeyboardShortcut> =
    buildMap {
      fun pair(name: String, keyName: String = name) {
        put("NEXT_$name", Key.valueOf("NAVIGATE_NEXT_$keyName"))
        put("PREVIOUS_$name", Key.valueOf("NAVIGATE_PREVIOUS_$keyName"))
      }
      listOf(
          "CHARACTER",
          "WORD",
          "LINE",
          "PARAGRAPH",
          "HEADING",
          "LINK",
          "CONTROL",
          "BUTTON",
          "CHECKBOX",
          "RADIO",
          "EDIT_FIELD",
          "COMBOBOX",
          "FOCUSABLE_ITEM",
          "GRAPHIC",
          "LIST",
          "LIST_ITEM",
          "TABLE",
          "VISITED_LINK",
          "UNVISITED_LINK",
          "HEADING_1",
          "HEADING_2",
          "HEADING_3",
          "HEADING_4",
          "HEADING_5",
          "HEADING_6",
        )
        .forEach { pair(it) }
      pair("LANDMARK", "ARIA_LANDMARK")
    }
}
