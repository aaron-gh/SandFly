/*
 * Copyright 2026 Backtalk contributors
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

import android.os.Handler
import android.os.SystemClock
import android.util.Log
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.macros.Macros
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import java.util.concurrent.ConcurrentHashMap
import org.json.JSONObject

/**
 * The actions scripts add to an item's Actions menu, and those their reading controls list for an
 * item. [windowRoots] gives the top item of each app window, top first, where a step finds a menu
 * entry; [back] presses Back.
 */
class ScriptItemActions(
  private val handler: Handler,
  private val feedback: ScriptFeedback,
  private val windowRoots: () -> List<AccessibilityNodeInfoCompat> = { emptyList() },
  private val back: () -> Unit = {},
  /** Holds a touch on an item, passed through to the app; gives whether it was performed. */
  private val touchHold: (AccessibilityNodeInfoCompat) -> Boolean = { false },
  /** Runs a SandFly command, as a macro's step does; gives whether it ran. */
  private val runCommand: (String) -> Boolean = { false },
) {
  private class Offered(
    val node: AccessibilityNodeInfoCompat,
    val time: Long,
    val actions: List<ScriptItemAction>,
  )

  @Volatile private var scripts: List<ScriptRuntime> = emptyList()
  @Volatile private var offered: Offered? = null
  // The actions each reading control of a running script last listed, by the key of the control.
  private val controlOffers = ConcurrentHashMap<String, Offered>()
  // The wait for the reading controls' lists of one gesture, which asks each control in turn.
  private val controlWait = WaitBudget(WAIT_MS, BURST_MS, SystemClock::uptimeMillis)

  fun update(runtimes: List<ScriptRuntime>) {
    scripts =
      runtimes.filter {
        HOOK in it.hooks && it.allowed(ScriptPermission.INPUT, ScriptRuntime.handlerName(HOOK))
      }
    offered = null
    controlOffers.clear()
  }

  fun clear() {
    scripts = emptyList()
    offered = null
    controlOffers.clear()
  }

  /**
   * The actions the reading control [controlId] of [runtime] lists for [node], as its
   * `sf.onReadingControl` handler gives them within [WAIT_MS] for all controls asked together. The
   * list is kept for the same node for [REUSE_MS], and longer when the wait is used up.
   */
  fun ofControl(
    runtime: ScriptRuntime,
    controlId: String,
    node: AccessibilityNodeInfoCompat,
  ): List<ScriptItemAction> {
    val key = ScriptActionControl.keyOf(runtime.id, controlId)
    val now = SystemClock.uptimeMillis()
    val kept = controlOffers[key]?.takeIf { it.node == node }
    kept?.takeIf { now - it.time < REUSE_MS }?.let { return it.actions }
    val wait = controlWait.left()
    // The script's offer of a kept list stays until the control offers again.
    if (wait <= 0 || ScriptThread.heldUpFor(WAIT_MS)) return kept?.actions.orEmpty()
    @Suppress("DEPRECATION") val copy = AccessibilityNodeInfoCompat.obtain(node)
    val data = jsonObject("id" to controlId)
    return try {
      handler
        .await(wait, CONTROL_HOOK) {
          if (runtime.isLoaded) offer(runtime, CONTROL_HOOK, copy, data) else emptyList()
        }
        .orEmpty()
        .also { controlOffers[key] = Offered(node, now, it) }
    } finally {
      controlWait.spend(SystemClock.uptimeMillis() - now)
    }
  }

  fun of(node: AccessibilityNodeInfoCompat, rules: ScriptRules): List<ScriptItemAction> {
    val now = SystemClock.uptimeMillis()
    offered?.takeIf { it.node == node && now - it.time < REUSE_MS }?.let { return it.actions }
    return (fromRules(node, rules) + fromScripts(node)).also { offered = Offered(node, now, it) }
  }

  private fun fromRules(
    node: AccessibilityNodeInfoCompat,
    rules: ScriptRules,
  ): List<ScriptItemAction> {
    val own = fromSteps(node, rules)
    // A rule's own action for a button comes first; the button isn't listed again.
    val titles = own.map { it.title.lowercase() }.toSet()
    return own + fromButtons(node, rules).filter { it.title.lowercase() !in titles }
  }

  /**
   * An action for each button in [node], for rules with buttonActions: named by its description,
   * its text or the first text in it, and left out when a rule's skipButtons names it.
   */
  private fun fromButtons(node: AccessibilityNodeInfoCompat, rules: ScriptRules): List<ScriptItemAction> {
    val buttonRules =
      rules.buttonRules(node).filter { (runtime, _) -> runtime.allowed(ScriptPermission.ACTIONS, "Buttons inside as actions") }
    if (buttonRules.isEmpty()) return emptyList()
    val skip = buttonRules.flatMap { it.second.skipButtons }
    val runtime = buttonRules.first().first
    return buttonsIn(node, skip).map { (title, button) ->
      ScriptItemAction(title, false) {
        handler.post {
          ScriptThread.busy(runtime.id) {
            val id = AccessibilityNodeInfoCompat.ACTION_CLICK
            if (!doerOf(button, id).performAction(id)) feedback.playSound(R.raw.complete)
          }
        }
      }
    }
  }

  private fun fromSteps(
    node: AccessibilityNodeInfoCompat,
    rules: ScriptRules,
  ): List<ScriptItemAction> =
    rules
      .actions(node)
      .filter { (runtime, action) ->
        action.permission?.let { runtime.allowed(it, "The action ${action.title}") } != false
      }
      .map { (runtime, action) ->
        @Suppress("DEPRECATION") val copy = AccessibilityNodeInfoCompat.obtain(node)
        // Finding the action's target can visit every item on screen.
        ScriptItemAction(action.title, action.first) {
          handler.post { ScriptThread.busy(runtime.id) { run(runtime, action, copy) } }
        }
      }

  private fun fromScripts(node: AccessibilityNodeInfoCompat): List<ScriptItemAction> {
    val viewId = node.viewIdResourceName
    val chain = scripts.filter { it.matchesHookFilter(HOOK, viewId) }.ifEmpty { return emptyList() }
    if (ScriptThread.heldUpFor(WAIT_MS)) return emptyList()
    @Suppress("DEPRECATION") val copy = AccessibilityNodeInfoCompat.obtain(node)
    return handler
      .await(WAIT_MS, HOOK) {
        chain.filter { it.isLoaded }.flatMap { offer(it, HOOK, copy, JSONObject()) }
      }
      .orEmpty()
  }

  /** The actions the script's [hook] gives for [node] and [data], each run by the script when chosen. */
  private fun offer(
    runtime: ScriptRuntime,
    hook: String,
    node: AccessibilityNodeInfoCompat,
    data: JSONObject,
  ): List<ScriptItemAction> {
    val result =
      runtime.dispatchWithItem(hook, node, data, LIMIT_MS)?.let(::JSONObject) ?: return emptyList()
    val offer = result.optInt("offer")
    val first = result.optJSONArray("first").strings().toSet()
    return result.optJSONArray("titles").strings().map { title ->
      val chosen = jsonObject("offer" to offer, "title" to title)
      ScriptItemAction(title, title in first) {
        handler.post {
          runtime.userActed()
          runtime.dispatch("runAction", chosen)
        }
      }
    }
  }

  private fun run(
    runtime: ScriptRuntime,
    action: RuleItemAction,
    node: AccessibilityNodeInfoCompat,
  ) {
    if (action.steps.isNotEmpty()) return runSteps(runtime, action, node)
    val target = action.target?.let { find(node, it) ?: return missing(runtime, action) }
    when (action.verb) {
      RuleItemAction.Verb.SPEAK -> {
        val text = action.text ?: target?.let { runtime.textOf(it) ?: it.contentDescription }
        feedback.speak(text?.toString().orEmpty(), interrupt = true)
      }
      RuleItemAction.Verb.FOCUS -> target?.let { feedback.focus(it) {} }
      RuleItemAction.Verb.TOUCH_HOLD -> target?.let { if (!touchHold(it)) feedback.playSound(R.raw.complete) }
      else -> {
        val id = NodeBridge.ACTIONS.getValue(action.verb.key)
        target?.let { doerOf(it, id) }?.performAction(id)
      }
    }
  }

  /**
   * Does the steps of [action] in order. A step waits up to [STEP_WAIT_MS] for its item, such as an
   * entry of the menu the step before opened, or, after a command, which can open the notification
   * shade or Quick Settings, as long as a macro's step waits. When one isn't found, what the steps
   * opened is closed with Back, and the step is logged at warning level, which problem reports
   * include. An action with a command it may not run does nothing.
   */
  private fun runSteps(runtime: ScriptRuntime, action: RuleItemAction, node: AccessibilityNodeInfoCompat) {
    if (action.steps.any { step -> step.command?.let { !runtime.mayRunStepCommand(it, action.title) } == true }) {
      feedback.playSound(R.raw.complete)
      return
    }
    // SandFly's Actions menu closes first; a long click under it would not reach the app.
    Thread.sleep(MENU_CLOSE_MS)
    var afterCommand = false
    action.steps.forEachIndexed { index, step ->
      val command = step.command
      if (command != null) {
        if (!runCommand(command)) {
          ScriptLog.add(runtime.id, ScriptLog.Level.WARN, "${action.title}: step ${index + 1} didn't run $command")
          Log.w(TAG, "Action of a rule stopped at step ${index + 1} of ${action.steps.size}: command not run")
          feedback.playSound(R.raw.complete)
          if (index > 0) back()
          return
        }
        // The window the command opens appears; the next step waits for its item as well.
        Thread.sleep(COMMAND_GAP_MS)
        afterCommand = true
        return@forEachIndexed
      }
      val deadline = SystemClock.uptimeMillis() + if (afterCommand) Macros.DEFAULT_TAP_TIMEOUT_MS else STEP_WAIT_MS
      afterCommand = false
      var found: AccessibilityNodeInfoCompat?
      while (true) {
        found = step.targets.firstNotNullOfOrNull { query -> findForStep(node, step, index, query) }
        if (found != null || SystemClock.uptimeMillis() >= deadline) break
        Thread.sleep(STEP_POLL_MS)
      }
      val target = found
      if (target == null) {
        ScriptLog.add(runtime.id, ScriptLog.Level.WARN, "${action.title}: step ${index + 1} found no ${step.targets.joinToString(" or ")}")
        // Without texts, which the script log has, so that problem reports show it at any log level.
        Log.w(TAG, "Action of a rule stopped at step ${index + 1} of ${action.steps.size}: no ${if (step.onScreen) "screen" else "item"} target")
        feedback.playSound(R.raw.complete)
        if (index > 0) back()
        return
      }
      when (step.verb) {
        RuleItemAction.Verb.FOCUS -> feedback.focus(target) {}
        RuleItemAction.Verb.TOUCH_HOLD -> if (!touchHold(target)) {
          feedback.playSound(R.raw.complete)
          return
        }
        else -> {
          val id = NodeBridge.ACTIONS.getValue(step.verb.key)
          doerOf(target, id).performAction(id)
        }
      }
    }
  }

  private fun findForStep(
    node: AccessibilityNodeInfoCompat,
    step: RuleItemAction.Step,
    index: Int,
    query: NodeQuery,
  ): AccessibilityNodeInfoCompat? =
    findStepTarget(node, step.onScreen, index, query, windowRoots, SystemClock.uptimeMillis() + FIND_LIMIT_MS)

  /**
   * [node], or the nearest item around it, up to [MAX_PARENTS] levels up, that has the action [id]:
   * the text of a button is often an item in it, which can't be clicked itself.
   */
  private fun doerOf(node: AccessibilityNodeInfoCompat, id: Int): AccessibilityNodeInfoCompat {
    var item: AccessibilityNodeInfoCompat? = node
    repeat(MAX_PARENTS + 1) {
      val current = item ?: return node
      if (current.actionList.any { it.id == id }) return current
      item = current.parent
    }
    return node
  }

  private fun missing(runtime: ScriptRuntime, action: RuleItemAction) {
    ScriptLog.add(runtime.id, ScriptLog.Level.WARN, "${action.title}: found no ${action.target}")
    feedback.playSound(R.raw.complete)
  }

  private fun find(node: AccessibilityNodeInfoCompat, query: NodeQuery): AccessibilityNodeInfoCompat? {
    val deadline = SystemClock.uptimeMillis() + FIND_LIMIT_MS
    return query.firstIn(node, deadline)
      ?: AccessibilityNodeInfoUtils.getRoot(node)?.let { query.firstIn(it, deadline) }
  }

  /**
   * A wait of [totalMs] shared by the requests that start within [burstMs] of the first, such as
   * those of one gesture. Used on one thread.
   */
  internal class WaitBudget(
    private val totalMs: Long,
    private val burstMs: Long,
    private val clock: () -> Long,
  ) {
    private var start = Long.MIN_VALUE / 2
    private var left = totalMs

    /** The time left to wait, starting a new burst when the last one is over. */
    fun left(): Long {
      val now = clock()
      if (now - start >= burstMs) {
        start = now
        left = totalMs
      }
      return left
    }

    /** Takes [ms] off the time left. */
    fun spend(ms: Long) {
      left -= ms.coerceAtLeast(0)
    }
  }

  private companion object {
    const val TAG = "ScriptItemActions"
    const val HOOK = "actions"
    const val CONTROL_HOOK = "controlActions"
    const val WAIT_MS = 50L
    const val LIMIT_MS = 250L
    const val REUSE_MS = 1000L
    /** Requests this close to the first of a gesture's share its wait. */
    const val BURST_MS = 300L
    const val FIND_LIMIT_MS = 1000L
    const val MAX_PARENTS = 6
    const val MENU_CLOSE_MS = 400L
    const val STEP_WAIT_MS = 2000L
    const val STEP_POLL_MS = 100L
    /** As long as a macro waits after a command before its next step. */
    const val COMMAND_GAP_MS = 300L
  }
}

/**
 * The item step [index] of an action acts on: found by [query] in the action's [item], or with
 * [onScreen] in the windows [roots] gives. When the item is gone, as after the step before opened
 * another screen, a step after the first looks on screen too. The first step and a step on the item
 * itself don't: another item on screen can be another row.
 */
internal fun findStepTarget(
  item: AccessibilityNodeInfoCompat,
  onScreen: Boolean,
  index: Int,
  query: NodeQuery,
  roots: () -> List<AccessibilityNodeInfoCompat>,
  deadline: Long,
): AccessibilityNodeInfoCompat? {
  if (!onScreen) {
    if (item.refresh()) return query.firstIn(item, deadline)
    if (index == 0 || query == NodeQuery()) return null
  }
  return roots().firstNotNullOfOrNull { root -> query.firstIn(root, deadline) }
}

/** The buttons in [node], in reading order, outermost only: a button in a button is pressed by it. */
internal fun buttonsIn(node: AccessibilityNodeInfoCompat, skip: List<String>): List<Pair<String, AccessibilityNodeInfoCompat>> {
  val found = mutableListOf<Pair<String, AccessibilityNodeInfoCompat>>()
  val titles = HashSet<String>()
  val deadline = SystemClock.uptimeMillis() + BUTTONS_LIMIT_MS
  fun visit(item: AccessibilityNodeInfoCompat, depth: Int) {
    for (child in item.childrenInReadingOrder()) {
      if (found.size >= MAX_BUTTONS || SystemClock.uptimeMillis() > deadline) return
      if (!child.isVisibleToUser) continue
      if (child.isClickable) {
        val title = labelOf(child, LABEL_DEPTH)
        if (title.isNotEmpty() && skip.none { title.contains(it, ignoreCase = true) } && titles.add(title.lowercase())) {
          found += title to child
        }
        continue
      }
      if (depth < MAX_BUTTON_DEPTH) visit(child, depth + 1)
    }
  }
  visit(node, 1)
  return found
}

/** The description or text of [node], or else the first in the items in it. */
private fun labelOf(node: AccessibilityNodeInfoCompat, depth: Int): String {
  val own = (node.contentDescription?.takeIf { it.isNotBlank() } ?: node.text)?.toString()?.trim().orEmpty()
  if (own.isNotEmpty() || depth == 0) return own
  return node.childrenInReadingOrder().map { labelOf(it, depth - 1) }.firstOrNull { it.isNotEmpty() }.orEmpty()
}

private const val BUTTONS_LIMIT_MS = 150L
private const val MAX_BUTTONS = 20
private const val MAX_BUTTON_DEPTH = 8
private const val LABEL_DEPTH = 3
