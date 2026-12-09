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

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class ManifestParser(private val strict: Boolean) {

  fun parse(json: String): ScriptManifest {
    val obj =
      try {
        JSONObject(json)
      } catch (e: JSONException) {
        manifestError("The manifest is not an object")
      }
    val id = obj.requiredString("id")
    manifestCheck(ID_PATTERN.matches(id)) {
      "The id must be lowercase letters, digits, dots, dashes or underscores: $id"
    }
    val permissions =
      obj.stringList("permissions")
        .map { ScriptPermission.fromKey(it) ?: manifestError("Unknown permission: $it") }
        .filter { it in ScriptPermission.available }
        .toSet()
    val minApi = apiVersion(obj, "minApiVersion", 1)
    val testedApi = apiVersion(obj, "testedApiVersion", minApi)
    manifestCheck(testedApi >= minApi) { "testedApiVersion cannot be lower than minApiVersion" }
    val homepage = obj.optionalString("homepage")
    manifestCheck(homepage == null || HOMEPAGE_PATTERN.matches(homepage)) {
      "The homepage must be an http or https address: $homepage"
    }
    return ScriptManifest(
      id = id,
      name = obj.requiredString("name"),
      version = obj.optString("version", "1"),
      description = obj.optionalString("description"),
      author = if (strict) obj.requiredString("author") else obj.optionalString("author") ?: "?",
      homepage = homepage,
      minApiVersion = minApi,
      testedApiVersion = testedApi,
      apps = apps(obj.opt("apps")),
      permissions = permissions,
      settings = settings(obj.optJSONArray("settings")),
      rules = rules(obj.optJSONArray("rules")),
      commands = commands(obj.optJSONArray("commands"), permissions),
      navigation = navigation(obj.optJSONArray("navigation"), permissions),
      json = obj.toString(),
      readingControls = readingControls(obj.optJSONArray("readingControls"), permissions),
      onDemand = obj.optBoolean("onDemand", false),
      keepLoaded = obj.optBoolean("keepLoaded", false),
    ).also {
      if (it.onDemand) checkOnDemand(it)
      if (it.keepLoaded) checkKeepLoaded(it)
    }
  }

  /** A script for some apps is unloaded when they leave, whatever the screen does. */
  private fun checkKeepLoaded(manifest: ScriptManifest) {
    manifestCheck(manifest.isGlobal && !manifest.onDemand) {
      "A keepLoaded script can't have apps or onDemand"
    }
  }

  /** An unloaded script can't apply rules, take gestures or keys, or answer its settings page. */
  private fun checkOnDemand(manifest: ScriptManifest) {
    manifestCheck(manifest.commands.isNotEmpty()) { "An onDemand script needs commands" }
    manifestCheck(
      manifest.apps.isEmpty() &&
        manifest.rules.isEmpty() &&
        manifest.navigation.isEmpty() &&
        manifest.readingControls.isEmpty()
    ) {
      "An onDemand script can't have apps, rules, navigation or readingControls"
    }
    manifestCheck(manifest.commands.all { it.bindings.isEmpty() }) {
      "An onDemand script's commands have only id and title"
    }
    manifestCheck(manifest.settings.none { it.type == ScriptSetting.Type.BUTTON }) {
      "An onDemand script can't have button settings"
    }
  }

  fun rule(json: JSONObject): ScriptRule {
    json.allowOnly(RULE_KEYS, "rule")
    val rule =
      ScriptRule(
        id = json.optionalString("id"),
        match = json.optJSONObject("match")?.let { query(it) },
        window = json.optionalString("window"),
        activity = json.optionalString("activity"),
        label = json.optionalString("label"),
        speak = json.optionalString("speak"),
        hide = hideOf(json.opt("hide"), "hide"),
        silence = hideOf(json.opt("silence"), "silence"),
        role = json.optionalString("role"),
        state = json.optionalString("state"),
        hint = json.optionalString("hint"),
        heading = if (json.isNull("heading")) null else json.getBoolean("heading"),
        group = json.optBoolean("group", false),
        readBefore = targetOf(json.opt("readBefore")),
        readAfter = targetOf(json.opt("readAfter")),
        actions = itemActions(json.optJSONArray("actions")),
        activate = json.optJSONObject("activate")?.let { query(it) },
        liftToActivate = json.optBoolean("liftToActivate", false),
        longPressAfter = longPressAfterOf(json.opt("longPressAfter")),
        touchToActivate = json.optBoolean("touchToActivate", false),
        buttonActions = json.optBoolean("buttonActions", false),
        skipButtons = json.optJSONArray("skipButtons").strings().take(MAX_SKIP_BUTTONS),
        read = json.optJSONArray("read").objects("read part", MAX_READ_PARTS).map(::readPart),
      )
    with(rule) {
      manifestCheck(id != null || match != null) { "A rule needs id or match" }
      checkRole(role)
      manifestCheck(readBefore == null || readAfter == null) {
        "The rule for $target has both readBefore and readAfter"
      }
      manifestCheck(changesItem || actions.isNotEmpty() || buttonActions) {
        "The rule for $target needs label, speak, hide, silence, role, state, hint, heading, " +
          "group, readBefore, readAfter, activate, liftToActivate, longPressAfter, " +
          "touchToActivate, read, actions or buttonActions"
      }
    }
    return rule
  }

  private fun apiVersion(obj: JSONObject, key: String, fallback: Int): Int =
    if (!strict && !obj.has(key)) {
      fallback
    } else {
      (obj.opt(key) as? Number)
        ?.takeIf { it.toDouble() == it.toInt().toDouble() && it.toInt() >= 1 }
        ?.toInt()
        ?: manifestError(
          "The manifest needs $key, a script API version such as ${ScriptManifest.API_VERSION}"
        )
    }

  private fun apps(value: Any?): List<AppMatcher> =
    when (value) {
      null,
      JSONObject.NULL -> emptyList()
      is String -> listOf(value)
      is JSONArray -> value.items()
      else -> manifestError("apps must be a list")
    }.map { app ->
      when (app) {
        is String -> AppMatcher(packageName(app), null, null)
        is JSONObject ->
          AppMatcher(
            packageName(app.requiredString("package")),
            app.optionalString("activity"),
            app.optionalString("window"),
          )
        else -> manifestError("Each app must be a package name or an object")
      }
    }

  private fun settings(array: JSONArray?): List<ScriptSetting> {
    val keys = HashSet<String>()
    return array.objects("setting").map { setting ->
      val key = uniqueKey(setting.requiredString("key"), keys, "Setting keys")
      val typeKey = setting.optString("type", "switch")
      val type =
        ScriptSetting.Type.entries.firstOrNull { it.key == typeKey }
          ?: manifestError("Unknown setting type: $typeKey")
      val options = setting.optJSONArray("options").options()
      manifestCheck(type != ScriptSetting.Type.LIST || options.isNotEmpty()) {
        "The list setting $key needs options"
      }
      val command = type == ScriptSetting.Type.COMMAND
      // A command setting's default is a text; null, like no default, is no command.
      val default = setting.opt("default")?.takeUnless { command && it == JSONObject.NULL }
      manifestCheck(!command || default == null || default is String) {
        "The default of the command setting $key is a command id or an option's value"
      }
      manifestCheck(!command || options.none { it.first.isEmpty() }) {
        "An option of the command setting $key needs a value: an empty one is Unassigned"
      }
      ScriptSetting(
        key = key,
        type = type,
        title = setting.requiredString("title"),
        summary = setting.optionalString("summary"),
        defaultJson = if (default != null) jsonOf(default) else defaultJson(type, options),
        options = options,
      )
    }
  }

  private fun defaultJson(type: ScriptSetting.Type, options: List<Pair<String, String>>): String =
    when (type) {
      ScriptSetting.Type.SWITCH -> "false"
      ScriptSetting.Type.LIST -> jsonOf(options.first().first)
      ScriptSetting.Type.TEXT -> jsonOf("")
      ScriptSetting.Type.NUMBER -> "0"
      ScriptSetting.Type.BUTTON -> "null"
      ScriptSetting.Type.COMMAND -> jsonOf("")
    }

  private fun rules(array: JSONArray?): List<ScriptRule> {
    val rules = array.objects("rule", MAX_RULES).map(::rule)
    manifestCheck(rules.count { it.match != null } <= MAX_MATCH_RULES) {
      "A script can have at most $MAX_MATCH_RULES rules with match"
    }
    return rules
  }

  private fun query(json: JSONObject, nested: Boolean = false): NodeQuery {
    json.allowOnly(NodeQuery.KEYS, "match")
    val inside = json.opt("inside")
    manifestCheck(
      inside == null ||
        inside is JSONObject ||
        (inside is JSONArray &&
          inside.length() in 1..MAX_INSIDE &&
          (0 until inside.length()).all { inside.opt(it) is JSONObject })
    ) {
      "inside is an object, like match, or a list of up to $MAX_INSIDE of them"
    }
    manifestCheck(!nested || inside == null) { "inside can't hold another inside" }
    when (inside) {
      is JSONObject -> query(inside, nested = true)
      is JSONArray -> (0 until inside.length()).forEach { query(inside.getJSONObject(it), nested = true) }
    }
    manifestCheck(!json.has("has") || json.opt("has") is JSONObject) { "has is an object, like match" }
    manifestCheck(!nested || !json.has("has")) { "has can't hold another has, and inside can't hold has" }
    json.optJSONObject("has")?.let {
      manifestCheck(!it.has("inside")) { "has can't hold inside" }
      query(it, nested = true)
    }
    NodeQuery.problem(json)?.let(::manifestError)
    val query = NodeQuery.of(json)
    manifestCheck(query != NodeQuery()) { "A match needs at least one field" }
    checkRole(query.role)
    return query
  }

  private fun checkRole(role: String?) =
    manifestCheck(role == null || role in ScriptRoles.names) {
      "Unknown role $role. Roles: ${ScriptRoles.names.sorted().joinToString()}"
    }

  private fun itemActions(array: JSONArray?): List<RuleItemAction> =
    array.objects("action", MAX_RULE_ACTIONS).map(::itemAction)

  private fun itemAction(json: JSONObject): RuleItemAction {
    val verbs = RuleItemAction.Verb.entries
    json.allowOnly(verbs.map { it.key }.toSet() + "title" + "first" + "steps", "action")
    val title = json.optionalString("title")?.trim().orEmpty()
    manifestCheck(title.isNotEmpty()) { "An action needs a title" }
    val first =
      when (val flag = json.opt("first")) {
        null,
        JSONObject.NULL -> false
        is Boolean -> flag
        else -> manifestError("first in the action $title is true or false")
      }
    if (json.has("steps")) {
      manifestCheck(verbs.none { json.has(it.key) }) { "The action $title has steps or one of ${verbs.joinToString { it.key }}, not both" }
      val steps = json.optJSONArray("steps").objects("step", MAX_ACTION_STEPS).map { actionStep(title, it) }
      manifestCheck(steps.isNotEmpty()) { "The action $title needs at least one step" }
      return RuleItemAction(title, RuleItemAction.Verb.CLICK, first = first, steps = steps)
    }
    val verb =
      verbs.singleOrNull { json.has(it.key) }
        ?: manifestError("The action $title needs one of ${verbs.joinToString { it.key }}")
    val value = json.get(verb.key)
    if (verb != RuleItemAction.Verb.SPEAK) {
      return RuleItemAction(title, verb, requiredTarget(value), first = first)
    }
    return when (value) {
      is String -> RuleItemAction(title, verb, text = value, first = first)
      is JSONObject if value.keys().asSequence().toList() == listOf("textOf") ->
        RuleItemAction(title, verb, requiredTarget(value.get("textOf")), first = first)
      else -> manifestError("The action $title speaks text or { textOf: item }")
    }
  }

  /** A part of what is read for a rule's item: { from = query } or { path = { 2, 1 } }, before, fromAbove. */
  private fun readPart(json: JSONObject): ReadPart {
    json.allowOnly(setOf("from", "path", "before", "fromAbove"), "read part")
    val path =
      json.optJSONArray("path")?.let { list ->
        manifestCheck(list.length() in 1..MAX_PATH) { "A read part's path has 1 to $MAX_PATH child numbers" }
        (0 until list.length()).map { i ->
          val number = list.opt(i) as? Number
          manifestCheck(number != null && number.toDouble() == number.toInt().toDouble() && number.toInt() >= 1) {
            "A read part's path is child numbers from 1"
          }
          number!!.toInt()
        }
      }
    val from =
      when (val value = json.opt("from")) {
        null, JSONObject.NULL -> null
        // The item's own text. Lua reads an empty table as an empty list.
        is JSONObject if value.length() == 0 -> NodeQuery()
        is JSONArray if value.length() == 0 -> NodeQuery()
        else -> requiredTarget(value)
      }
    manifestCheck((path == null) != (from == null)) { "A read part has path or from" }
    val fromAbove =
      when (val flag = json.opt("fromAbove")) {
        null, JSONObject.NULL -> false
        is Boolean -> flag
        else -> manifestError("fromAbove in a read part is true or false")
      }
    return ReadPart(from, path, json.optionalString("before"), fromAbove)
  }

  /**
   * A step of the action [title]: { click = query, where = 'item' or 'screen' }, or longClick,
   * focus, scrollForward or scrollBackward; a list of queries are alternatives, the first found
   * used. { command = id } runs a SandFly command.
   */
  private fun actionStep(title: String, json: JSONObject): RuleItemAction.Step {
    val verbs = RuleItemAction.Verb.entries.filter { it != RuleItemAction.Verb.SPEAK }
    if (json.has(COMMAND_STEP)) {
      json.allowOnly(setOf(COMMAND_STEP), "command step")
      val command = json.opt(COMMAND_STEP) as? String
      manifestCheck(!command.isNullOrBlank() && command.length <= MAX_COMMAND_ID) {
        "command in a step of the action $title is the id of a command, as sf.commands.list() gives it"
      }
      return RuleItemAction.Step.command(command!!)
    }
    json.allowOnly(verbs.map { it.key }.toSet() + "where", "step")
    val verb =
      verbs.singleOrNull { json.has(it.key) }
        ?: manifestError("A step of the action $title needs one of ${(verbs.map { it.key } + COMMAND_STEP).joinToString()}")
    val onScreen =
      when (val where = json.opt("where")) {
        null, JSONObject.NULL, "item" -> false
        "screen" -> true
        else -> manifestError("where in a step of the action $title is 'item' or 'screen', not $where")
      }
    val value = json.get(verb.key)
    // An empty query is the action's item itself. Lua reads an empty table as an empty list.
    if ((value is JSONObject && value.length() == 0) || (value is JSONArray && value.length() == 0)) {
      manifestCheck(!onScreen) { "A step of the action $title on screen names no item" }
      return RuleItemAction.Step(verb, listOf(NodeQuery()), onScreen = false)
    }
    val targets =
      when (value) {
        is JSONArray -> value.objects("alternative", MAX_STEP_ALTERNATIVES).map(::query)
        else -> listOf(requiredTarget(value))
      }
    manifestCheck(targets.isNotEmpty()) { "A step of the action $title names no item" }
    return RuleItemAction.Step(verb, targets, onScreen)
  }

  private fun requiredTarget(value: Any?): NodeQuery =
    targetOf(value) ?: manifestError("An item is named by an id or a match")

  private fun targetOf(value: Any?): NodeQuery? =
    when (value) {
      null,
      JSONObject.NULL -> null
      is String -> NodeQuery(id = value.ifEmpty { manifestError("An item id can't be empty") })
      is JSONObject -> query(value)
      else -> manifestError("An item is named by an id or a match")
    }

  private fun longPressAfterOf(value: Any?): Int? =
    when (value) {
      null,
      JSONObject.NULL -> null
      else ->
        (value as? Number)
          ?.takeIf { it.toDouble() == it.toInt().toDouble() }
          ?.toInt()
          ?.takeIf { it in MIN_LONG_PRESS_AFTER..MAX_LONG_PRESS_AFTER }
          ?: manifestError(
            "longPressAfter is a number of milliseconds from $MIN_LONG_PRESS_AFTER to " +
              "$MAX_LONG_PRESS_AFTER"
          )
    }

  private fun hideOf(value: Any?, key: String): Hide =
    when (value) {
      null,
      JSONObject.NULL,
      false -> Hide.NONE
      true -> Hide.SELF
      "all" -> Hide.ALL
      else -> manifestError("$key is true, false or 'all'")
    }

  private fun commands(array: JSONArray?, permissions: Set<ScriptPermission>): List<ScriptCommand> {
    val list = array.objects("command", MAX_COMMANDS)
    // A command the user assigns in Commands needs nothing; one that brings its own gesture, keys,
    // menu item or reading control adds to SandFly's input.
    val bindsItself = list.any { command -> BINDING_KEYS.any { command.has(it) && !command.isNull(it) && command.opt(it) != false } }
    manifestCheck(!bindsItself || ScriptPermission.INPUT in permissions) {
      "Commands with a gesture, keys, menu or control need the input permission"
    }
    val ids = HashSet<String>()
    return list.map { command ->
      val id = uniqueKey(command.requiredString("id"), ids, "Command ids")
      val gestures = command.stringList("gesture").distinct()
      gestures
        .firstOrNull { !ScriptInput.isGesture(it) }
        ?.let { manifestError("Unknown gesture $it. docs/scripting.md lists the gestures.") }
      ScriptCommand(
          id = id,
          title = command.requiredString("title"),
          gestures = gestures,
          keys =
            command.stringList("keys").distinct().map {
              asManifestError { ScriptInput.parseKeys(it) }
            },
          menu = command.optBoolean("menu", false),
          control = command.optBoolean("control", false),
          overKeyboard = command.optBoolean("overKeyboard", false),
        )
    }
  }

  private fun navigation(
    array: JSONArray?,
    permissions: Set<ScriptPermission>,
  ): List<ScriptNavigation> {
    val list = array.objects("navigation item", MAX_NAVIGATION)
    manifestCheck(list.isEmpty() || ScriptPermission.INPUT in permissions) {
      "navigation needs the input permission"
    }
    return list.map { json ->
      json.allowOnly(NAVIGATION_KEYS, "navigation")
      val title = json.requiredString("title")
      val match = json.optJSONObject("match")?.let { query(it) } ?: NodeQuery()
      val query = json.optionalString("id")?.let { match.copy(id = it) } ?: match
      manifestCheck(query != NodeQuery()) { "The navigation item $title needs id or match" }
      ScriptNavigation(title, query)
    }
  }

  private fun readingControls(
    array: JSONArray?,
    permissions: Set<ScriptPermission>,
  ): List<ScriptActionControl> {
    val list = array.objects("reading control", MAX_NAVIGATION)
    manifestCheck(list.isEmpty() || ScriptPermission.INPUT in permissions) {
      "readingControls needs the input permission"
    }
    val ids = HashSet<String>()
    return list.map { json ->
      json.allowOnly(READING_CONTROL_KEYS, "reading control")
      ScriptActionControl(
        uniqueKey(json.requiredString("id"), ids, "Reading control ids"),
        json.requiredString("title"),
      )
    }
  }

  private fun uniqueKey(key: String, seen: MutableSet<String>, what: String): String =
    key.also {
      manifestCheck(KEY_PATTERN.matches(it) && seen.add(it)) {
        "$what must be unique letters, digits, . - or _: $it"
      }
    }

  private fun packageName(name: String): String =
    name.also { manifestCheck(it.isNotBlank() && ' ' !in it) { "Not a package name: $it" } }

  private fun JSONObject.allowOnly(keys: Set<String>, what: String) {
    val unknown = keys().asSequence().filterNot { it in keys }.toList()
    manifestCheck(unknown.isEmpty()) { "Unknown $what fields: ${unknown.joinToString()}" }
  }

  private fun JSONObject.requiredString(key: String): String =
    optionalString(key)?.takeIf { it.isNotBlank() } ?: manifestError("The manifest needs $key")

  private fun JSONObject.optionalString(key: String): String? =
    if (has(key) && !isNull(key)) get(key).toString() else null

  private fun JSONObject.stringList(key: String): List<String> =
    when (val value = opt(key)) {
      null,
      JSONObject.NULL -> emptyList()
      is String -> listOf(value)
      is JSONArray -> value.items().map { it as? String ?: notStrings(key) }
      else -> notStrings(key)
    }

  private fun notStrings(key: String): Nothing =
    manifestError("$key must be a string or a list of strings")

  private fun JSONArray?.objects(what: String, max: Int = Int.MAX_VALUE): List<JSONObject> {
    val items = items()
    manifestCheck(items.size <= max) { "At most $max ${what}s" }
    return items.map { it as? JSONObject ?: manifestError("Each $what must be an object") }
  }

  private companion object {
    val ID_PATTERN = Regex("^[a-z0-9][a-z0-9._-]{0,63}$")
    val KEY_PATTERN = Regex("^[A-Za-z0-9_.-]{1,64}$")
    val HOMEPAGE_PATTERN = Regex("^https?://[^\\s/?#]+\\S*$", RegexOption.IGNORE_CASE)
    const val MAX_RULES = 500
    const val MAX_MATCH_RULES = 100
    const val MAX_RULE_ACTIONS = 10
    private const val MAX_ACTION_STEPS = 10
    private const val COMMAND_STEP = "command"
    private const val MAX_COMMAND_ID = 200
    private const val MAX_SKIP_BUTTONS = 20
    private const val MAX_READ_PARTS = 12
    private const val MAX_PATH = 12
    private const val MAX_STEP_ALTERNATIVES = 6
    const val MAX_COMMANDS = 50
    const val MAX_NAVIGATION = 20
    const val MAX_INSIDE = 4
    const val MIN_LONG_PRESS_AFTER = 100
    const val MAX_LONG_PRESS_AFTER = 10_000
    val NAVIGATION_KEYS = setOf("title", "id", "match")
    val READING_CONTROL_KEYS = setOf("id", "title")
    val BINDING_KEYS = listOf("gesture", "keys", "menu", "control")
    val RULE_KEYS =
      setOf(
        "id",
        "match",
        "window",
        "activity",
        "label",
        "speak",
        "hide",
        "silence",
        "role",
        "state",
        "hint",
        "heading",
        "group",
        "readBefore",
        "readAfter",
        "actions",
        "activate",
        "liftToActivate",
        "longPressAfter",
        "touchToActivate",
        "buttonActions",
        "skipButtons",
        "read",
      )
  }
}
