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

import android.os.SystemClock
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.NodeOverrides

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
    val runtime: ScriptRuntime?,
  ) {
    /** Whether the rule's match looks only at the item itself, not at items in or around it. */
    val isLightweight: Boolean =
      rule.match == null || (rule.match.has == null && rule.match.inside.isEmpty())
  }

  private data class Key(
    val node: AccessibilityNodeInfoCompat,
    val text: String?,
    val description: String?,
  )

  /** The rules that match an item, merged, and the parts read for it. */
  private class Resolved(val rule: NodeRule?, val readParts: List<ReadPart>?)

  private val changes = Index(entries)
  private val withActions = Index(actionEntries)
  // The apps whose items a rule can change, or null when a rule is for every app.
  private val activePackages: Set<String>? =
    if (entries.any { it.packages == null }) null
    else entries.flatMapTo(HashSet()) { it.packages.orEmpty() }
  // Whether a rule looks at the texts of items. Without one, an item's text isn't part of its key.
  private val dependsOnText = entries.any { it.rule.match?.usesTextOrDescription == true }
  private val cache =
    object : LinkedHashMap<Key, Resolved>(CACHE_SIZE, 0.75f, true) {
      override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Key, Resolved>) =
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
  private val groupsAny = entries.any { it.rule.group }
  private val hasReadParts = entries.any { it.rule.read.isNotEmpty() }
  private val silencesAny = entries.any { it.rule.silence != Hide.NONE }
  private val silencesInside = entries.any { it.rule.silence == Hide.ALL }

  /** Whether an answer for an item can change when the items around it do. */
  val dependsOnAncestors =
    hidesInside ||
      silencesInside ||
      (entries + actionEntries).any { it.rule.match?.inside?.isNotEmpty() == true }

  private fun keyOf(node: AccessibilityNodeInfoCompat): Key =
    if (dependsOnText) {
      Key(node, node.text?.toString(), node.contentDescription?.toString())
    } else {
      Key(node, null, null)
    }

  /** Whether a rule can be for the app of [node]. Rules never change SandFly's own items. */
  private fun mayMatchPackage(node: AccessibilityNodeInfoCompat): Boolean {
    val packageName = node.packageName?.toString()
    return packageName != ownPackage && (activePackages == null || packageName in activePackages)
  }

  private fun cached(node: AccessibilityNodeInfoCompat): Resolved? {
    val key = keyOf(node)
    return synchronized(cache) { cache[key] }
  }

  private fun resolved(
    node: AccessibilityNodeInfoCompat,
    aspect: RuleAspect = RuleAspect.ANY,
  ): Resolved? {
    if (changes.isEmpty || aspect !in aspects || !mayMatchPackage(node)) {
      return null
    }
    val key = keyOf(node)
    synchronized(cache) { cache[key]?.let { return it } }
    val matching = changes.matching(node)
    val resolved =
      if (matching.isEmpty()) {
        NOTHING
      } else {
        Resolved(
          mergeRules(matching.map { it.rule }, matching.map { it.source }),
          matching.firstNotNullOfOrNull { entry -> entry.rule.read.takeIf { it.isNotEmpty() } },
        )
      }
    synchronized(cache) { cache[key] = resolved }
    return resolved
  }

  fun resolve(node: AccessibilityNodeInfoCompat, aspect: RuleAspect = RuleAspect.ANY): NodeRule? =
    resolved(node, aspect)?.rule

  /** The parts read for [node] instead of what it says, from the first rule for it that has them. */
  fun readParts(node: AccessibilityNodeInfoCompat): List<ReadPart>? =
    if (hasReadParts) resolved(node)?.readParts else null

  /** The rules that make the buttons in [node] its actions, with their scripts. */
  fun buttonRules(node: AccessibilityNodeInfoCompat): List<Pair<ScriptRuntime, ScriptRule>> =
    withActions.matching(node).filter { it.rule.buttonActions }.mapNotNull { entry ->
      entry.runtime?.let { it to entry.rule }
    }

  fun actions(node: AccessibilityNodeInfoCompat): List<Pair<ScriptRuntime, RuleItemAction>> =
    withActions.matching(node).flatMap { entry ->
      entry.runtime?.let { runtime -> entry.rule.actions.map { runtime to it } }.orEmpty()
    }

  /**
   * Whether a rule groups [node]. Rules that look only at the item decide first, so that a rule
   * whose `has` or `inside` walks other items is checked only when none of them groups it.
   */
  fun isGrouped(node: AccessibilityNodeInfoCompat): Boolean {
    if (!groupsAny || !mayMatchPackage(node)) return false
    cached(node)?.let { return it.rule?.group == true }
    return when (changes.quickAny(node) { it.group }) {
      Quick.YES -> true
      Quick.NO -> false
      Quick.UNKNOWN -> resolve(node, RuleAspect.GROUP)?.group == true
    }
  }

  fun isHidden(node: AccessibilityNodeInfoCompat): Boolean {
    if (!hidesAny || !mayMatchPackage(node)) return false
    return hidesSelf(node) || hidesInside && isHiddenInside(node)
  }

  private fun hidesSelf(node: AccessibilityNodeInfoCompat): Boolean {
    cached(node)?.let { return it.rule?.hide == true }
    return when (changes.quickAny(node) { it.hide != Hide.NONE }) {
      Quick.YES -> true
      Quick.NO -> false
      Quick.UNKNOWN -> resolve(node)?.hide == true
    }
  }

  private fun hidesDescendants(node: AccessibilityNodeInfoCompat): Boolean {
    if (!mayMatchPackage(node)) return false
    cached(node)?.let { return it.rule?.hidesDescendants == true }
    // Grouping is any rule's, so one decides; hiding all is the first hiding rule's.
    if (changes.quickAny(node) { it.group } == Quick.YES) return true
    if (changes.quickAny(node) { it.group || it.hide == Hide.ALL } == Quick.NO) return false
    return resolve(node)?.hidesDescendants == true
  }

  private fun isHiddenInside(node: AccessibilityNodeInfoCompat): Boolean =
    insideCached(node, hiddenInsideCache, ::hidesDescendants)

  fun isSilenced(node: AccessibilityNodeInfoCompat): Boolean {
    if (!silencesAny || !mayMatchPackage(node)) return false
    return silencesSelf(node) || silencesInside && isSilencedInside(node)
  }

  private fun silencesSelf(node: AccessibilityNodeInfoCompat): Boolean {
    cached(node)?.let { return it.rule?.silence == true }
    return when (changes.quickAny(node) { it.silence != Hide.NONE }) {
      Quick.YES -> true
      Quick.NO -> false
      Quick.UNKNOWN -> resolve(node, RuleAspect.SILENCE)?.silence == true
    }
  }

  private fun silencesDescendants(node: AccessibilityNodeInfoCompat): Boolean {
    if (!mayMatchPackage(node)) return false
    cached(node)?.let { return it.rule?.silenceInside == true }
    // Silencing all is the first silencing rule's, so only its absence decides.
    if (changes.quickAny(node) { it.silence == Hide.ALL } == Quick.NO) return false
    return resolve(node, RuleAspect.SILENCE)?.silenceInside == true
  }

  private fun isSilencedInside(node: AccessibilityNodeInfoCompat): Boolean =
    insideCached(node, silencedInsideCache, ::silencesDescendants)

  /**
   * Whether an ancestor of [node], up to [MAX_ANCESTORS] levels up, is [affects], with the answer
   * kept in [cache] for [node] and each ancestor walked below the one that decided: the next item
   * in the same list stops at their shared parent.
   */
  private fun insideCached(
    node: AccessibilityNodeInfoCompat,
    cache: MutableMap<AccessibilityNodeInfoCompat, Boolean>,
    affects: (AccessibilityNodeInfoCompat) -> Boolean,
  ): Boolean {
    synchronized(cache) { cache[node]?.let { return it } }
    val path = ArrayList<AccessibilityNodeInfoCompat>(8)
    path.add(node)
    var current = node.parent
    var answer = false
    // Whether every item in path has all its ancestors checked, so the answer holds for each.
    var settled = true
    while (true) {
      if (current == null) break
      if (path.size > MAX_ANCESTORS) {
        settled = false
        break
      }
      val known = synchronized(cache) { cache[current] }
      if (known != null) {
        answer = known || affects(current)
        break
      }
      if (affects(current)) {
        answer = true
        break
      }
      path.add(current)
      current = current.parent
    }
    synchronized(cache) {
      if (settled) path.forEach { cache[it] = answer } else cache[node] = answer
    }
    return answer
  }

  fun clearCache() {
    synchronized(cache) { cache.clear() }
    synchronized(hiddenInsideCache) { hiddenInsideCache.clear() }
    synchronized(silencedInsideCache) { silencedInsideCache.clear() }
  }

  private enum class Quick {
    YES,
    NO,
    UNKNOWN,
  }

  private inner class Index(entries: List<Entry>) {
    private val byId = entries.filter { it.rule.id != null }.groupBy { it.rule.id }
    private val byMatch = entries.filter { it.rule.id == null }
    private val order = entries.withIndex().associate { (index, entry) -> entry to index }

    val isEmpty: Boolean
      get() = order.isEmpty()

    /**
     * Whether a rule that matches [node] has [flag], for a flag that any matching rule sets, such
     * as group. Rules that look only at the item are matched; when none of them has it, a rule with
     * `has` or `inside` that has it leaves the answer [Quick.UNKNOWN] without walking other items.
     */
    fun quickAny(node: AccessibilityNodeInfoCompat, flag: (ScriptRule) -> Boolean): Quick {
      if (isEmpty) return Quick.NO
      val packageName = node.packageName?.toString()
      if (packageName == ownPackage) return Quick.NO
      val (activity, window) = front()
      var walking = false
      for (entry in candidates(node)) {
        val rule = entry.rule
        if (!flag(rule) || !appliesHere(entry, packageName, activity, window)) continue
        if (!entry.isLightweight) {
          walking = true
        } else if (rule.match == null || rule.match.matches(node)) {
          return Quick.YES
        }
      }
      return if (walking) Quick.UNKNOWN else Quick.NO
    }

    fun matching(node: AccessibilityNodeInfoCompat): List<Entry> {
      if (isEmpty) return emptyList()
      val packageName = node.packageName?.toString()
      if (packageName == ownPackage) return emptyList()
      val (activity, window) = front()
      return candidates(node)
        .filter { entry ->
          appliesHere(entry, packageName, activity, window) &&
            (entry.rule.match == null || entry.rule.match.matches(node))
        }
        .sortedBy { order[it] }
    }

    /** The rules for the id of [node], and those without an id, each once. */
    private fun candidates(node: AccessibilityNodeInfoCompat): List<Entry> {
      val id = node.viewIdResourceName ?: return byMatch
      val short = id.substringAfter(":id/", id)
      val full = byId[id].orEmpty()
      val shortMatches = if (short != id) byId[short].orEmpty() else emptyList()
      if (full.isEmpty() && shortMatches.isEmpty()) return byMatch
      return (full + shortMatches + byMatch).distinct()
    }

    private fun appliesHere(
      entry: Entry,
      packageName: String?,
      activity: String?,
      window: String?,
    ): Boolean {
      val rule = entry.rule
      return (entry.packages == null || packageName in entry.packages) &&
        // An activity not known yet is taken to match, as in AppMatcher.
        (rule.activity == null || activity?.endsWith(rule.activity) != false) &&
        (rule.window == null || window?.contains(rule.window, ignoreCase = true) == true)
    }
  }

  companion object {
    private const val ACTIVATE_LIMIT_MS = 150L
    private const val CACHE_SIZE = 512
    /** As far up as [ancestors] goes. */
    private const val MAX_ANCESTORS = 50
    private val NOTHING = Resolved(null, null)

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
            runtime.rules.map {
              runtime to Entry(it, packages, "${manifest.name}: ${it.target}", runtime)
            }
          }
      val entries =
        all
          .filter { (runtime, entry) ->
            entry.rule.changesItem && runtime.allowed(ScriptPermission.SPEECH, "Rules")
          }
          .map { it.second }
      val actionEntries =
        all
          .filter { (runtime, entry) ->
            (entry.rule.actions.isNotEmpty() || entry.rule.buttonActions) &&
              runtime.allowed(ScriptPermission.INPUT, "Actions in rules")
          }
          .map { it.second }
      return if (all.isEmpty()) EMPTY else ScriptRules(entries, actionEntries, ownPackage, front)
    }

    /** [rules] that change items, without a script, for the apps [packages] or all when null. */
    @VisibleForTesting
    internal fun ofRules(
      rules: List<ScriptRule>,
      packages: Set<String>? = null,
      ownPackage: String? = null,
    ): ScriptRules =
      ScriptRules(
        rules.filter { it.changesItem }.map { Entry(it, packages, it.target, null) },
        emptyList(),
        ownPackage,
      ) {
        null to null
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
