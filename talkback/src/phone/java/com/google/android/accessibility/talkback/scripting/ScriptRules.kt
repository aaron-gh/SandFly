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

package com.google.android.accessibility.talkback.scripting

import android.os.SystemClock
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.accessibility.utils.NodeOverrides

class ScriptRules
private constructor(
  entries: List<Entry>,
  actionEntries: List<Entry>,
  private val ownPackage: String?,
  private val front: () -> Pair<String?, String?>,
) {
  class Entry(
    val rule: ScriptRule,
    val packages: Set<String>?,
    val source: String,
    val runtime: ScriptRuntime,
  )

  private data class Key(
    val node: AccessibilityNodeInfoCompat,
    val text: String?,
    val description: String?,
  )

  private val changes = Index(entries)
  private val withActions = Index(actionEntries)
  private val cache =
    object : LinkedHashMap<Key, NodeRule?>(CACHE_SIZE, 0.75f, true) {
      override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Key, NodeRule?>) =
        size > CACHE_SIZE
    }
  // Whether an ancestor hides the item. Finding out asks the app for each ancestor in turn, and
  // Backtalk asks about every item it considers for focus.
  private val hiddenInsideCache =
    object : LinkedHashMap<AccessibilityNodeInfoCompat, Boolean>(CACHE_SIZE, 0.75f, true) {
      override fun removeEldestEntry(
        eldest: MutableMap.MutableEntry<AccessibilityNodeInfoCompat, Boolean>
      ) = size > CACHE_SIZE
    }
  // Whether an ancestor silences the item. Content changes come often, and finding out asks the
  // app for each ancestor in turn.
  private val silencedInsideCache =
    object : LinkedHashMap<AccessibilityNodeInfoCompat, Boolean>(CACHE_SIZE, 0.75f, true) {
      override fun removeEldestEntry(
        eldest: MutableMap.MutableEntry<AccessibilityNodeInfoCompat, Boolean>
      ) = size > CACHE_SIZE
    }
  private val aspects: Set<RuleAspect> =
    entries.flatMapTo(mutableSetOf(RuleAspect.ANY)) { aspectsOf(it.rule) }

  /** Whether a rule sets the place of a node in the reading order. */
  val ordersNodes = RuleAspect.ORDER in aspects

  val hidesAny = entries.any { it.rule.hide != Hide.NONE || it.rule.group }
  private val hidesInside = entries.any { it.rule.hide == Hide.ALL || it.rule.group }
  private val silencesAny = entries.any { it.rule.silence != Hide.NONE }
  private val silencesInside = entries.any { it.rule.silence == Hide.ALL }

  /** Whether an answer for an item can change when the items around it do. */
  val dependsOnAncestors =
    hidesInside ||
      silencesInside ||
      (entries + actionEntries).any { it.rule.match?.inside?.isNotEmpty() == true }

  fun resolve(node: AccessibilityNodeInfoCompat, aspect: RuleAspect = RuleAspect.ANY): NodeRule? {
    if (changes.isEmpty || aspect !in aspects) {
      return null
    }
    val key = Key(node, node.text?.toString(), node.contentDescription?.toString())
    synchronized(cache) {
      if (cache.containsKey(key)) {
        return cache[key]
      }
    }
    val matching = changes.matching(node)
    val resolved = mergeRules(matching.map { it.rule }, matching.map { it.source })
    synchronized(cache) { cache[key] = resolved }
    return resolved
  }

  /** The parts read for [node] instead of what it says, from the first rule for it that has them. */
  fun readParts(node: AccessibilityNodeInfoCompat): List<ReadPart>? =
    changes.matching(node).firstNotNullOfOrNull { entry -> entry.rule.read.takeIf { it.isNotEmpty() } }

  /** The rules that make the buttons in [node] its actions, with their scripts. */
  fun buttonRules(node: AccessibilityNodeInfoCompat): List<Pair<ScriptRuntime, ScriptRule>> =
    withActions.matching(node).filter { it.rule.buttonActions }.map { it.runtime to it.rule }

  fun actions(node: AccessibilityNodeInfoCompat): List<Pair<ScriptRuntime, RuleItemAction>> =
    withActions.matching(node).flatMap { entry -> entry.rule.actions.map { entry.runtime to it } }

  fun isHidden(node: AccessibilityNodeInfoCompat): Boolean =
    hidesAny && (resolve(node)?.hide == true || hidesInside && isHiddenInside(node))

  private fun isHiddenInside(node: AccessibilityNodeInfoCompat): Boolean {
    synchronized(hiddenInsideCache) { hiddenInsideCache[node]?.let { return it } }
    val hidden = node.ancestors().any { resolve(it)?.hidesDescendants == true }
    synchronized(hiddenInsideCache) { hiddenInsideCache[node] = hidden }
    return hidden
  }

  fun isSilenced(node: AccessibilityNodeInfoCompat): Boolean =
    silencesAny &&
      (resolve(node, RuleAspect.SILENCE)?.silence == true ||
        silencesInside && isSilencedInside(node))

  private fun isSilencedInside(node: AccessibilityNodeInfoCompat): Boolean {
    synchronized(silencedInsideCache) { silencedInsideCache[node]?.let { return it } }
    val silenced = node.ancestors().any { resolve(it, RuleAspect.SILENCE)?.silenceInside == true }
    synchronized(silencedInsideCache) { silencedInsideCache[node] = silenced }
    return silenced
  }

  fun clearCache() {
    synchronized(cache) { cache.clear() }
    synchronized(hiddenInsideCache) { hiddenInsideCache.clear() }
    synchronized(silencedInsideCache) { silencedInsideCache.clear() }
  }

  private inner class Index(entries: List<Entry>) {
    private val byId = entries.filter { it.rule.id != null }.groupBy { it.rule.id }
    private val byMatch = entries.filter { it.rule.id == null }
    private val order = entries.withIndex().associate { (index, entry) -> entry to index }

    val isEmpty: Boolean
      get() = order.isEmpty()

    fun matching(node: AccessibilityNodeInfoCompat): List<Entry> {
      if (isEmpty) return emptyList()
      val id = node.viewIdResourceName
      val idMatches =
        id?.let { byId[it].orEmpty() + byId[it.substringAfter(":id/", it)].orEmpty() }
      val (activity, window) = front()
      val packageName = node.packageName?.toString()
      if (packageName == ownPackage) return emptyList()
      return (idMatches.orEmpty() + byMatch)
        .distinct()
        .filter { entry ->
          val rule = entry.rule
          (entry.packages == null || packageName in entry.packages) &&
            // An activity not known yet is taken to match, as in AppMatcher.
            (rule.activity == null || activity?.endsWith(rule.activity) != false) &&
            (rule.window == null || window?.contains(rule.window, ignoreCase = true) == true) &&
            (rule.match == null || rule.match.matches(node))
        }
        .sortedBy { order[it] }
    }
  }

  companion object {
    private const val ACTIVATE_LIMIT_MS = 150L
    private const val CACHE_SIZE = 512

    val EMPTY = ScriptRules(emptyList(), emptyList(), null) { null to null }

    /**
     * Combines the rules that match one item, earliest first. For each thing a rule can change, the
     * first rule that sets it wins.
     */
    fun mergeRules(rules: List<ScriptRule>, sources: List<String> = emptyList()): NodeRule? {
      if (rules.isEmpty()) {
        return null
      }
      fun <T> first(pick: (ScriptRule) -> T?): T? = rules.firstNotNullOfOrNull(pick)
      val hide = first { it.hide.takeIf { hide -> hide != Hide.NONE } }
      val silence = first { it.silence.takeIf { silence -> silence != Hide.NONE } }
      return NodeRule(
        label = first { it.label },
        speak = first { it.speak },
        hide = hide != null,
        hideInside = hide == Hide.ALL,
        role = first { it.role }?.let(ScriptRoles::of),
        state = first { it.state },
        hint = first { it.hint },
        heading = first { it.heading },
        group = rules.any { it.group },
        order = first(::orderOf),
        sources = sources,
        // On the main thread at each double tap, so the search gives up rather than hold it.
        activate =
          first { it.activate }?.let { query ->
            { node -> query.firstIn(node, SystemClock.uptimeMillis() + ACTIVATE_LIMIT_MS) }
          },
        silence = silence != null,
        silenceInside = silence == Hide.ALL,
        liftToActivate = rules.any { it.liftToActivate },
        longPressAfter = first { it.longPressAfter },
        touchToActivate = rules.any { it.touchToActivate },
      )
    }

    fun of(
      runtimes: Collection<ScriptRuntime>,
      ownPackage: String?,
      front: () -> Pair<String?, String?>,
    ): ScriptRules {
      val all =
        runtimes
          .filter { it.rules.isNotEmpty() }
          .flatMap { runtime ->
            val manifest = runtime.script.manifest
            val packages =
              manifest.apps.map { it.packageName }.toSet().takeUnless { manifest.isGlobal }
            runtime.rules.map { Entry(it, packages, "${manifest.name}: ${it.target}", runtime) }
          }
      val entries =
        all.filter { it.rule.changesItem && it.runtime.allowed(ScriptPermission.SPEECH, "Rules") }
      val actionEntries =
        all.filter {
          (it.rule.actions.isNotEmpty() || it.rule.buttonActions) &&
            it.runtime.allowed(ScriptPermission.INPUT, "Actions in rules")
        }
      return if (all.isEmpty()) EMPTY else ScriptRules(entries, actionEntries, ownPackage, front)
    }

    private fun orderOf(rule: ScriptRule): NodeOverrides.Order? =
      rule.readBefore?.let { ReadOrder(true, it) } ?: rule.readAfter?.let { ReadOrder(false, it) }

    private fun aspectsOf(rule: ScriptRule): List<RuleAspect> =
      listOfNotNull(
        RuleAspect.LABEL.takeIf { rule.label != null },
        RuleAspect.SPEAK.takeIf { rule.speak != null || rule.hide != Hide.NONE },
        RuleAspect.ROLE.takeIf { rule.role != null },
        RuleAspect.STATE.takeIf { rule.state != null },
        RuleAspect.HINT.takeIf { rule.hint != null },
        RuleAspect.HEADING.takeIf { rule.heading != null },
        RuleAspect.GROUP.takeIf { rule.group },
        RuleAspect.ORDER.takeIf { rule.readBefore != null || rule.readAfter != null },
        RuleAspect.ACTIVATE.takeIf { rule.activate != null },
        RuleAspect.SILENCE.takeIf { rule.silence != Hide.NONE },
        RuleAspect.LIFT.takeIf { rule.liftToActivate || rule.longPressAfter != null },
        RuleAspect.TOUCH.takeIf { rule.touchToActivate },
      )
  }

  private class ReadOrder(private val before: Boolean, private val target: NodeQuery) :
    NodeOverrides.Order {
    override fun isBefore(): Boolean = before

    override fun isTarget(node: AccessibilityNodeInfoCompat): Boolean = target.matches(node)
  }
}
