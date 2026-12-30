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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.content.SharedPreferences
import io.github.aaron_gh.sandfly.screenreader.macros.Macros
import java.util.UUID
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Settings > Gestures > Gestures on items: gestures that run another command while the item with
 * focus meets the condition of a rule. A rule's condition is made of the macro tests about the
 * focused item, the item it is in, the app in front, the keyboard and the lock screen. They come
 * after gesture profiles and before gestures in apps and the Gestures screen; the first rule in the
 * list whose condition is met and that assigns the gesture decides. Each gesture is named by its
 * preference key on the Gestures screen, without a gesture set, and the command by its value.
 */
object ItemGestures {

  const val KEY = "pref_item_gestures"

  /** The most rules kept. */
  const val MAX_RULES = 100

  /** The longest name of a rule. */
  const val MAX_NAME = 100

  private const val SWIPE_HOLD_ON_LIFT = "swipeHoldOnLift"

  private const val HELD_TOUCH_EXPLORES = "heldTouchExplores"

  private const val TWO_FINGER_SWIPES = "twoFingerSwipes"

  /**
   * A rule: its [gestures] run their commands while [condition] is met. A rule without tests
   * applies nowhere. [swipeHoldOnLift] is whether its swipe and hold gestures run after the finger
   * lifts, and [heldTouchExplores] whether the rest of the touch explores after its gestures that
   * run before lifting, and [twoFingerSwipes] whether SandFly handles two-finger swipes while its
   * condition is met; null follows Default.
   */
  data class Rule(
    val id: String,
    val name: String,
    val condition: Macros.Condition,
    val gestures: Map<String, String> = emptyMap(),
    val swipeHoldOnLift: Boolean? = null,
    val heldTouchExplores: Boolean? = null,
    val twoFingerSwipes: Boolean? = null,
  )

  /** What the prefilled condition of a rule for an item is made from. */
  data class Item(
    /** The package of the item, when its window is an app window, else null. */
    val appPackage: String?,
    val viewId: String?,
    val description: CharSequence?,
    val text: CharSequence?,
    /** The view ID of the list the item is in, or null. */
    val listId: String?,
  )

  @Volatile private var rules: List<Rule> = emptyList()

  // The gestures that some rule assigns, so that other gestures check no condition.
  @Volatile private var used: Set<String> = emptySet()

  // Whether any rule sets Handle two-finger swipes in SandFly, so that touches check no condition
  // otherwise.
  @Volatile private var anyTwoFingerSwipes = false

  // Checks a test of a condition, set while the screen reader runs.
  @Volatile private var check: ((Macros.Test) -> Boolean)? = null

  /** Sets what checks a test of a rule's condition, or null when nothing can. */
  @JvmStatic
  fun setCheck(check: ((Macros.Test) -> Boolean)?) {
    this.check = check
  }

  @JvmStatic
  fun load(prefs: SharedPreferences) {
    val read = read(prefs)
    rules = read
    used = read.flatMapTo(HashSet()) { it.gestures.keys }
    anyTwoFingerSwipes = read.any { it.twoFingerSwipes != null }
  }

  /**
   * Returns the command that the gesture of preference key [gestureKey] runs on the focused item,
   * or null when no rule for the item assigns it.
   */
  @JvmStatic
  fun action(gestureKey: String?): String? = ruleFor(gestureKey)?.gestures?.get(gestureKey)

  /**
   * Whether the swipe and hold gestures of the rule that gives the gesture of preference key
   * [gestureKey] its command run after the finger lifts, or null when no rule gives it one or the
   * rule doesn't say.
   */
  @JvmStatic
  fun swipeHoldOnLift(gestureKey: String?): Boolean? = ruleFor(gestureKey)?.swipeHoldOnLift

  /**
   * Whether the rest of the touch explores after the gesture of preference key [gestureKey] when it
   * runs before lifting, as the rule that gives the gesture its command has it, or null when no
   * rule gives it one or the rule doesn't say.
   */
  @JvmStatic
  fun heldTouchExplores(gestureKey: String?): Boolean? = ruleFor(gestureKey)?.heldTouchExplores

  /**
   * Whether SandFly handles two-finger swipes on the focused item, as the first rule whose condition
   * is met and that sets it has it, or null when no such rule does.
   */
  @JvmStatic
  fun twoFingerSwipes(): Boolean? {
    if (!anyTwoFingerSwipes) return null
    val check = check ?: return null
    return twoFingerSwipesFor(rules) { test -> safeCheck(check, test) }
  }

  /**
   * The value of Handle two-finger swipes in SandFly in the first of [rules] that sets it and whose
   * condition is met, checking each distinct test with [check] at most once, or null.
   */
  internal fun twoFingerSwipesFor(rules: List<Rule>, check: (Macros.Test) -> Boolean): Boolean? {
    val results = HashMap<Macros.Test, Boolean>()
    for (rule in rules) {
      val value = rule.twoFingerSwipes ?: continue
      if (rule.condition.clauses.isEmpty()) continue
      if (rule.condition.isMet { test -> results.getOrPut(test) { check(test) } }) return value
    }
    return null
  }

  /** The rule that gives the gesture of [gestureKey] its command on the focused item, or null. */
  private fun ruleFor(gestureKey: String?): Rule? {
    if (gestureKey == null || gestureKey !in used) return null
    val check = check ?: return null
    return ruleFor(rules, gestureKey) { test -> safeCheck(check, test) }
  }

  private fun safeCheck(check: (Macros.Test) -> Boolean, test: Macros.Test): Boolean =
    try {
      check(test)
    } catch (e: RuntimeException) {
      // A window or item that went away; the rule doesn't apply.
      false
    }

  /**
   * The command of [gestureKey] in the first of [rules] that assigns it and whose condition is met,
   * checking each distinct test with [check] at most once, and only for rules that assign it.
   */
  internal fun actionFor(rules: List<Rule>, gestureKey: String, check: (Macros.Test) -> Boolean): String? =
    ruleFor(rules, gestureKey, check)?.gestures?.get(gestureKey)

  /** The first of [rules] that assigns [gestureKey] and whose condition is met, as [actionFor]. */
  internal fun ruleFor(rules: List<Rule>, gestureKey: String, check: (Macros.Test) -> Boolean): Rule? {
    val results = HashMap<Macros.Test, Boolean>()
    for (rule in rules) {
      if (gestureKey !in rule.gestures) continue
      if (rule.condition.clauses.isEmpty()) continue
      if (rule.condition.isMet { test -> results.getOrPut(test) { check(test) } }) return rule
    }
    return null
  }

  /** Whether any rule gives the gesture of preference key [gestureKey] a command. */
  @JvmStatic fun usesGesture(gestureKey: String): Boolean = gestureKey in used

  /** Whether [test] can be part of a rule's condition: the tests that are quick to check. */
  @JvmStatic
  fun isAllowed(test: Macros.Test): Boolean =
    when (test) {
      is Macros.FocusedItem,
      is Macros.FocusInside,
      is Macros.AppInFront,
      Macros.KeyboardShown,
      Macros.ScreenLocked -> true
      is Macros.ItemOnScreen,
      is Macros.ValueIs -> false
    }

  /**
   * The condition of a new rule for [item]: its app, its view ID or else its description or text,
   * and the list it is in.
   */
  fun conditionFor(item: Item): Macros.Condition {
    val tests = ArrayList<Macros.Test>()
    item.appPackage?.takeIf { it.isNotEmpty() }?.let { tests += Macros.AppInFront(it) }
    val shortId = item.viewId?.substringAfter(":id/")?.takeIf { it.isNotBlank() }
    val description = item.description?.toString()?.trim()?.takeIf { it.isNotEmpty() }
    val text = item.text?.toString()?.trim()?.takeIf { it.isNotEmpty() }
    when {
      shortId != null -> tests += Macros.FocusedItem(exactly(shortId), regex = true, field = Macros.Field.RESOURCE_ID)
      description != null ->
        tests += Macros.FocusedItem(description.take(Macros.MAX_LABEL), field = Macros.Field.DESCRIPTION)
      text != null -> tests += Macros.FocusedItem(text.take(Macros.MAX_LABEL), field = Macros.Field.TEXT)
    }
    item.listId?.substringAfter(":id/")?.takeIf { it.isNotBlank() }?.let {
      tests += Macros.FocusInside(exactly(it), regex = true, field = Macros.Field.RESOURCE_ID)
    }
    return Macros.Condition(tests.map { Macros.Clause(it) })
  }

  /** The name of a new rule for [item]: its description, text or view ID, or [fallback]. */
  fun nameFor(item: Item, fallback: String): String =
    (listOf(item.description, item.text).firstNotNullOfOrNull { it?.toString()?.trim()?.takeIf(String::isNotEmpty) }
        ?: item.viewId?.substringAfter(":id/")?.takeIf { it.isNotBlank() }
        ?: fallback)
      .take(MAX_NAME)

  /** A regular expression that matches [id] and nothing longer. */
  private fun exactly(id: String): String = "^" + id.replace(REGEX_PUNCTUATION) { "\\" + it.value } + "$"

  private val REGEX_PUNCTUATION = Regex("[!-/:-@\\[-`{-~]")

  fun newId(): String = UUID.randomUUID().toString()

  fun read(prefs: SharedPreferences): List<Rule> = fromJson(prefs.getString(KEY, null))

  fun write(prefs: SharedPreferences, rules: List<Rule>) {
    prefs.edit().putString(KEY, toJson(rules)).apply()
  }

  /**
   * Reads rules saved by [toJson]. Settings can be imported, so names and counts are kept within
   * their limits, and tests a rule can't have are left out.
   */
  fun fromJson(json: String?): List<Rule> {
    if (json.isNullOrEmpty()) return emptyList()
    return try {
      val array = JSONArray(json)
      (0 until array.length())
        .mapNotNull { index ->
          val item = array.optJSONObject(index) ?: return@mapNotNull null
          val id = item.optString("id").takeIf { it.isNotEmpty() } ?: return@mapNotNull null
          val condition = Macros.conditionFromJson(item.optJSONArray("condition"))
          val gestures = item.optJSONObject("gestures") ?: JSONObject()
          Rule(
            id,
            item.optString("name").take(MAX_NAME),
            Macros.Condition(condition.clauses.filter { isAllowed(it.test) }),
            gestures.keys().asSequence().associateWith { gestures.getString(it) },
            if (item.has(SWIPE_HOLD_ON_LIFT)) item.optBoolean(SWIPE_HOLD_ON_LIFT) else null,
            if (item.has(HELD_TOUCH_EXPLORES)) item.optBoolean(HELD_TOUCH_EXPLORES) else null,
            if (item.has(TWO_FINGER_SWIPES)) item.optBoolean(TWO_FINGER_SWIPES) else null,
          )
        }
        .distinctBy { it.id }
        .take(MAX_RULES)
    } catch (e: JSONException) {
      emptyList()
    }
  }

  fun toJson(rules: List<Rule>): String {
    val array = JSONArray()
    for (rule in rules) {
      val gestures = JSONObject()
      rule.gestures.forEach { (key, value) -> gestures.put(key, value) }
      val json =
        JSONObject()
          .put("id", rule.id)
          .put("name", rule.name)
          .put("condition", Macros.conditionToJson(rule.condition))
          .put("gestures", gestures)
      rule.swipeHoldOnLift?.let { json.put(SWIPE_HOLD_ON_LIFT, it) }
      rule.heldTouchExplores?.let { json.put(HELD_TOUCH_EXPLORES, it) }
      rule.twoFingerSwipes?.let { json.put(TWO_FINGER_SWIPES, it) }
      array.put(json)
    }
    return array.toString()
  }
}
