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

package io.github.aaron_gh.sandfly.screenreader.scripting

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity
import io.github.aaron_gh.sandfly.screenreader.utils.NotificationUtils
import io.github.aaron_gh.sandfly.utils.PerformActionUtils
import io.github.aaron_gh.sandfly.utils.preference.BasePreferencesActivity
import org.json.JSONObject

/**
 * Records an action of a built script's rule as the user does it: each item pressed or
 * long-pressed, with SandFly or by touch, becomes a step, and so does each system action run as a
 * SandFly command, such as Quick Settings or Back ([COMMANDS]). The first press on an item the rule
 * names makes it the action's item; presses and commands before it aren't steps. When the rule's
 * item is on screen and can't be pressed, such as a status bar icon, the first command or press
 * starts the steps instead, with that item as the action's item, but not a command on SandFly's
 * own screen that leaves it. Later presses in the item are found in it, and others, such as menu
 * entries, on screen: in the app, and in windows of other apps, such as the share sheet, which the
 * action looks through too. Presses in SandFly, System UI
 * and the home app, where the recording is ended, aren't steps, nor the press on the notification
 * that ends it; presses in System UI are, when the item is in System UI or after a command that
 * opened the notification shade or Quick Settings. Commands that open what ends the recording, at
 * the end of the steps, aren't kept. Steps are kept as queries that find the same item in any item
 * like it; a press on an item without an ID or a label can't be found again, and is counted in
 * [Recording.unnamed] instead.
 */
object ScriptActionRecorder {
  /**
   * What is being recorded: the action [title] of rule [ruleIndex] of the script [scriptId].
   * Presses in the apps [ignored] aren't steps, unless the action's item is in one. A press on an
   * item showing [notificationTitle], the notification that ends the recording, isn't a step.
   */
  class Recording(
    val scriptId: String,
    val ruleIndex: Int,
    val title: String,
    val query: NodeQuery,
    val ignored: Set<String> = emptySet(),
    val notificationTitle: String? = null,
    /** SandFly's own app, where commands other than opening the shade don't start the steps. */
    val ownPackage: String? = null,
  ) {
    var item: AccessibilityNodeInfoCompat? = null
    /** Whether the rule's item was found on screen and can be pressed, so a press on it starts the steps. */
    var itemPressable = false
    /** Whether a command step opened the notification shade or Quick Settings, whose presses are then steps. */
    var shadeOpened = false
    /** When the last command step was recorded. */
    var commandTime = 0L
    var row: JSONObject? = null
    val steps = mutableListOf<JSONObject>()
    var lastNode: AccessibilityNodeInfoCompat? = null
    var lastTime = 0L
    /** The presses after the item's that weren't kept, as their item has no ID or label. */
    @Volatile var unnamed = 0
  }

  @Volatile private var recording: Recording? = null

  private val listener =
    PerformActionUtils.ActionListener { node, action -> record(node, action, fromSandFly = true) }

  /** Starts recording, ending any recording before it, and shows the notification that ends it. */
  fun start(context: Context, scriptId: String, ruleIndex: Int, title: String, match: JSONObject) {
    val query = NodeQuery.of(match)
    val heading = context.getString(R.string.script_builder_recording_notification, title)
    recording = Recording(scriptId, ruleIndex, title, query, ignoredApps(context), heading, context.packageName)
    PerformActionUtils.addActionListener(listener)
    notify(context, scriptId, ruleIndex, heading)
  }

  /** The recording for rule [ruleIndex] of [scriptId], or null when that isn't being recorded. */
  fun recordingFor(scriptId: String, ruleIndex: Int): Recording? =
    recording?.takeIf { it.scriptId == scriptId && it.ruleIndex == ruleIndex }

  /**
   * Ends the recording, and gives its steps. Commands at the end that open the notification shade,
   * Quick Settings, recent apps or all apps are left out: they are how the recording was ended, as
   * is a Back at the end run up to [BACK_ENDS_MS] before.
   */
  fun stop(context: Context): List<JSONObject> {
    val ended = recording
    recording = null
    PerformActionUtils.removeActionListener(listener)
    context.getSystemService(NotificationManager::class.java)?.cancel(NOTIFICATION_ID)
    ended ?: return emptyList()
    return synchronized(ended) {
      var steps = ended.steps.toList()
      // Back that returned to the builder, just before this.
      if (steps.lastOrNull()?.optString("command") == BACK && SystemClock.uptimeMillis() - ended.commandTime < BACK_ENDS_MS) {
        steps = steps.dropLast(1)
      }
      steps.dropLastWhile { it.optString("command") in ENDING_COMMANDS }
    }
  }

  /**
   * The SandFly command [value], about to run: one of [COMMANDS] is a step, when the steps have
   * started or the rule's item can't be pressed. Before the steps start, a command on SandFly's
   * own screen, such as Home to leave the builder, isn't one, unless it opens the notification
   * shade or Quick Settings, which open over it.
   */
  fun onCommand(value: String) {
    val current = recording ?: return
    if (value !in COMMANDS) return
    synchronized(current) {
      if (current.item == null) {
        if (value !in SHADE_COMMANDS && current.ownPackage != null && frontPackage() == current.ownPackage) return
        if (!startsWithoutPress(current)) return
      }
      current.steps += JSONObject().put("command", value)
      current.commandTime = SystemClock.uptimeMillis()
      if (value in SHADE_COMMANDS) current.shadeOpened = true
    }
  }

  /** The app of the top app window, under SandFly's menus, which are windows of SandFly too. */
  internal var frontPackage: () -> String? = {
    try {
      SandFlyService.getInstance()
        ?.windows
        ?.filter { it.type == AccessibilityWindowInfo.TYPE_APPLICATION }
        ?.maxByOrNull { it.layer }
        ?.root
        ?.packageName
        ?.toString()
    } catch (e: RuntimeException) {
      null
    }
  }

  /**
   * The top item of each window on screen, top first, where the rule's item is looked for when a
   * command or another press comes before a press on it.
   */
  internal var windowRoots: () -> List<AccessibilityNodeInfoCompat> = roots@{
    val service = SandFlyService.getInstance() ?: return@roots emptyList()
    service.windows
      .sortedByDescending { it.layer }
      .mapNotNull { window -> window.root?.takeIf { it.packageName?.toString() != service.packageName } }
      .map(AccessibilityNodeInfoCompat::wrap)
  }

  /**
   * Whether the steps start without a press on the rule's item: when the item is on screen, and
   * neither it nor an item in it can be pressed. The item found is then the action's item. While
   * it isn't found, it is looked for again at the next command or press.
   */
  private fun startsWithoutPress(current: Recording): Boolean {
    if (current.itemPressable) return false
    val deadline = SystemClock.uptimeMillis() + FIND_LIMIT_MS
    val found =
      try {
        windowRoots().firstNotNullOfOrNull { root -> current.query.firstIn(root, deadline) }
      } catch (e: RuntimeException) {
        null
      } ?: return false
    if (canBePressed(found)) {
      current.itemPressable = true
      return false
    }
    current.item = found
    current.row = ItemInspector.snapshot(found)
    return true
  }

  /** Whether [node], or an item in it, can be pressed; up to [MAX_SEARCHED] items are looked at. */
  private fun canBePressed(node: AccessibilityNodeInfoCompat): Boolean =
    anyWithin(node) { it.isClickable || it.isLongClickable }

  /** A press made by touch, which the app reports. Presses SandFly made are recorded already. */
  fun onEvent(event: AccessibilityEvent) {
    if (recording == null) return
    val action =
      when (event.eventType) {
        AccessibilityEvent.TYPE_VIEW_CLICKED -> AccessibilityNodeInfo.ACTION_CLICK
        AccessibilityEvent.TYPE_VIEW_LONG_CLICKED -> AccessibilityNodeInfo.ACTION_LONG_CLICK
        else -> return
      }
    val source = event.source ?: return
    record(AccessibilityNodeInfoCompat.wrap(source), action, fromSandFly = false)
  }

  private fun record(node: AccessibilityNodeInfoCompat, action: Int, fromSandFly: Boolean) {
    if (action != AccessibilityNodeInfo.ACTION_CLICK && action != AccessibilityNodeInfo.ACTION_LONG_CLICK) return
    val current = recording ?: return
    synchronized(current) {
      val now = SystemClock.uptimeMillis()
      // The app reports a press SandFly made too, on the same item or one around it.
      if (!fromSandFly && now - current.lastTime < SAME_PRESS_MS) return
      if (node == current.lastNode && now - current.lastTime < SAME_PRESS_MS) return
      // With the action's item in System UI, its presses are kept, but not the one that ends this.
      if (node.packageName == SYSTEM_UI && current.notificationTitle?.let { showsText(node, it) } == true) return
      var item = current.item
      val pressedItem = if (item == null) (sequenceOf(node) + node.ancestors().take(MAX_ITEM_LEVELS)).firstOrNull { current.query.matches(it) } else null
      if (pressedItem != null) {
        item = pressedItem
        current.item = item
        current.row = ItemInspector.snapshot(item)
      } else {
        if (item == null) {
          if (!startsWithoutPress(current)) return
          item = current.item ?: return
        }
        val pkg = node.packageName?.toString()
        val keptInShade = pkg == SYSTEM_UI && current.shadeOpened
        if (node.packageName != item.packageName && pkg in current.ignored && !keptInShade) return
      }
      val inItem = node == item || node.ancestors().take(MAX_LEVELS).any { it == item }
      val target =
        if (node == item) JSONObject()
        else ItemPattern.target(current.row, ItemInspector.snapshot(node, TARGET_DEPTH))
      if (target == null) {
        current.unnamed++
        return
      }
      // A long press by touch, or SandFly's double-tap and hold, which passes a held touch to the
      // app, is kept as a held touch: some apps act only on that.
      val verb =
        when {
          action != AccessibilityNodeInfo.ACTION_LONG_CLICK -> "click"
          fromSandFly -> "longClick"
          else -> "touchHold"
        }
      current.steps += JSONObject().put(verb, target).put("where", if (inItem) "item" else "screen")
      current.lastNode = node
      current.lastTime = now
    }
  }

  /** Whether [node], or an item inside it, shows [text]; up to [MAX_SEARCHED] items are looked at. */
  private fun showsText(node: AccessibilityNodeInfoCompat, text: String): Boolean =
    anyWithin(node) { it.text?.contains(text) == true || it.contentDescription?.contains(text) == true }

  /** Whether [node], or an item inside it, is one [test] accepts; up to [MAX_SEARCHED] items are looked at. */
  private fun anyWithin(node: AccessibilityNodeInfoCompat, test: (AccessibilityNodeInfoCompat) -> Boolean): Boolean {
    val queue = ArrayDeque(listOf(node))
    var searched = 0
    while (queue.isNotEmpty() && searched++ < MAX_SEARCHED) {
      val next = queue.removeFirst()
      if (test(next)) return true
      for (i in 0 until next.childCount) {
        if (searched + queue.size >= MAX_SEARCHED) break
        next.getChild(i)?.let(queue::addLast)
      }
    }
    return false
  }

  /** SandFly, System UI and the home app, which has the recent apps on most phones. */
  private fun ignoredApps(context: Context): Set<String> {
    val home =
      try {
        context.packageManager
          .resolveActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), PackageManager.MATCH_DEFAULT_ONLY)
          ?.activityInfo?.packageName
          // With no home app chosen, Android's chooser answers, which also shows the share sheet.
          ?.takeIf { it != "android" }
      } catch (e: RuntimeException) {
        null
      }
    return setOfNotNull(context.packageName, SYSTEM_UI, home)
  }

  private fun notify(context: Context, scriptId: String, ruleIndex: Int, heading: String) {
    val manager = context.getSystemService(NotificationManager::class.java) ?: return
    val open =
      Intent(context, SandFlyPreferencesActivity.SandFlySubSettings::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        .putExtra(BasePreferencesActivity.FRAGMENT_NAME, ScriptRuleFragment::class.java.name)
        .putExtra(
          BasePreferencesActivity.FRAGMENT_ARGS,
          Bundle().apply {
            putString(ScriptScreenFragment.ARG_ID, scriptId)
            putInt(ScriptRuleFragment.ARG_INDEX, ruleIndex)
          },
        )
    val pending =
      PendingIntent.getActivity(context, NOTIFICATION_ID, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    val text = context.getString(R.string.script_builder_recording_notification_text)
    try {
      manager.notify(NOTIFICATION_ID, NotificationUtils.createNotification(context, heading, heading, text, pending))
    } catch (e: SecurityException) {
      // Notifications aren't allowed; the builder ends the recording when it is opened again.
    }
  }

  private const val SYSTEM_UI = "com.android.systemui"
  private const val BACK = "BACK"
  /** How long before the recording ends a Back at the end of it counts as the one that returned to the builder. */
  private const val BACK_ENDS_MS = 2_000L

  /** Commands that open the notification shade or Quick Settings. */
  private val SHADE_COMMANDS = setOf("NOTIFICATIONS", "SYSTEM_NOTIFICATIONS", "QUICK_SETTINGS", "SYSTEM_QUICK_SETTINGS")

  /** Commands that open what ends a recording: the notification shade, Quick Settings, recent apps or all apps. */
  private val ENDING_COMMANDS = SHADE_COMMANDS + setOf("OVERVIEW", "SYSTEM_OVERVIEW", "ALL_APPS")

  /**
   * The commands kept as steps: the System actions of Commands, but not those that open a SandFly
   * window, restart the phone or turn it off.
   */
  internal val COMMANDS =
    ENDING_COMMANDS +
      setOf(
        "HOME", "BACK", "PREVIOUS_APP", "OLDER_APP", "NEWER_APP", "LAST_APP", "TAKE_SCREENSHOT", "ANSWER_CALL",
        "END_CALL", "SPLIT_SCREEN", "LOCK_SCREEN", "POWER_MENU", "ACCESSIBILITY_BUTTON",
        "ACCESSIBILITY_BUTTON_CHOOSER", "TOGGLE_MAGNIFICATION", "TOGGLE_COLOR_INVERSION",
        "TOGGLE_DO_NOT_DISTURB",
      )
  private const val NOTIFICATION_ID = 0x5f_ac70
  private const val SAME_PRESS_MS = 600L
  /** How far up from a pressed item the item the rule names is looked for. */
  private const val MAX_ITEM_LEVELS = 8
  private const val MAX_LEVELS = 30
  private const val TARGET_DEPTH = 2
  /** How many items of an item are looked through for a text or an item that can be pressed. */
  private const val MAX_SEARCHED = 200
  /** How long the rule's item is looked for on screen. */
  private const val FIND_LIMIT_MS = 300L
}
