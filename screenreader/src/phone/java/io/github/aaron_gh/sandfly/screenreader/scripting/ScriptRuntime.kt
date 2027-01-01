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

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Rect
import android.os.Handler
import android.os.SystemClock
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.appwidgets.AppWidgetReader
import io.github.aaron_gh.sandfly.screenreader.appwidgets.AppWidgetStore
import io.github.aaron_gh.sandfly.screenreader.commands.Commands
import io.github.aaron_gh.sandfly.screenreader.gesture.AppShortcutActions
import io.github.aaron_gh.sandfly.screenreader.gesture.OpenAppActions
import io.github.aaron_gh.sandfly.screenreader.macros.DeviceActions
import io.github.aaron_gh.sandfly.screenreader.macros.MacroRunner
import io.github.aaron_gh.sandfly.screenreader.macros.Macros
import io.github.aaron_gh.sandfly.screenreader.translation.Translator
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptPermission.ACTIONS
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptPermission.CLIPBOARD
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptPermission.DIALOGS
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptPermission.FILES
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptPermission.INPUT
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptPermission.JAVA
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptPermission.NETWORK
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptPermission.PASSWORDS
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptPermission.SCREEN
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptPermission.SPEECH
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptPermission.SYSTEM
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Future
import java.util.concurrent.atomic.AtomicInteger
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptBuilder.objects
import io.github.aaron_gh.sandfly.screenreader.touchlock.TouchLock
import io.github.aaron_gh.sandfly.screenreader.math.ChartReading
import io.github.aaron_gh.sandfly.screenreader.math.MathExplorer
import io.github.aaron_gh.sandfly.screenreader.math.MathReading
import io.github.aaron_gh.sandfly.screenreader.math.MathScripting
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.chart.Chart
import io.github.aaron_gh.sandfly.utils.chart.ChartSpeech
import io.github.aaron_gh.sandfly.utils.math.MathText
import io.github.aaron_gh.sandfly.utils.monitor.ScreenMonitor
import io.github.aaron_gh.sandfly.utils.output.OutputMute
import org.json.JSONArray
import org.json.JSONObject

class ScriptRuntime(
  val script: InstalledScript,
  private val manager: ScriptManager,
  private val handler: Handler,
) : LuaEngine.Host {

  private class HostCall(val permission: ScriptPermission?, val handle: (JSONObject) -> Any?)

  val id: String
    get() = script.id

  var hooks: Set<String> = emptySet()
    private set

  var commands: Set<String> = emptySet()
    private set

  /** The ids of the manifest's reading controls that have an `sf.onReadingControl` handler. */
  var readingControls: Set<String> = emptySet()
    private set

  // The ids the functions of onFocus and onActions take, set on the script thread, read on main.
  @Volatile private var hookFilters: Map<String, HookNodeFilter> = emptyMap()

  private val addedRules = LinkedHashMap<Int, ScriptRule>()
  private var nextRule = 1

  val rules: List<ScriptRule>
    get() = addedRules.values.toList() + script.manifest.rules

  val isLoaded: Boolean
    get() = lua?.isClosed == false

  /** Whether the script is waiting for something, has a timer set, or shows a dialog or window. */
  val isBusy: Boolean
    get() = unsettled > 0 || timers.isNotEmpty() || dialogs.hasOpen(id) || watchedProxies.isNotEmpty()

  private var lua: LuaEngine? = null
  private val store = manager.store
  private val dialogs = manager.dialogs
  private val nodes = NodeBridge(script.has(PASSWORDS))
  private val clipboard =
    ScriptClipboard(manager.service, script.has(PASSWORDS), script.manifest, manager::frontPackage)
  private val timers = HashMap<Int, Runnable>()
  private val fetches = HashSet<Future<*>>()
  private val warned = HashSet<String>()
  private var nextPromise = 1
  private var unsettled = 0
  // Called on whichever thread a script's proxy is called on.
  private val watchedProxies = ConcurrentHashMap<Int, Runnable>()
  private val nextWatchedProxy = AtomicInteger(1)
  private var recognizing = 0
  private var readingWidgets = 0
  @Volatile private var askingForFiles = false
  // Set on the main thread by the answers to dialogs.
  @Volatile private var lastUserAction = Long.MIN_VALUE / 2
  // When the script's current call runs out of time. The prelude's hook only stops Lua, so host
  // calls that walk the screen stop at this themselves.
  private var deadline = Long.MAX_VALUE
  private val calls: Map<String, HostCall> = hostCalls()

  @Throws(LuaEngine.ScriptError::class)
  fun load(prelude: String) {
    val engine = LuaEngine(this, script.has(JAVA)).also { lua = it }
    val main =
      store.readFile(id, ScriptPackage.MAIN)
        ?: throw LuaEngine.ScriptError("${ScriptPackage.MAIN} is missing")
    ScriptThread.busy(id) {
      timed(LOAD_LIMIT_MS) { engine.start(prelude, MEMORY_LIMIT) }
      timed(LOAD_LIMIT_MS) { engine.runMain(main.decodeToString(), ScriptPackage.MAIN) }
    }
  }

  fun dispatch(type: String, data: Any?, timeLimitMs: Long = CALL_LIMIT_MS): String? =
    calling(type, timeLimitMs) { runtime ->
      runtime.dispatch(jsonObject("type" to type, "data" to data).toString())
    }

  /**
   * Calls the hook [type] with [item], which the script gets without the screen permission as
   * `nil`, and otherwise as a handle whose fields it reads when it uses them, and the rest of the
   * event in [data].
   */
  fun dispatchWithItem(
    type: String,
    item: AccessibilityNodeInfoCompat?,
    data: JSONObject,
    timeLimitMs: Long = CALL_LIMIT_MS,
  ): String? =
    calling(type, timeLimitMs) { runtime ->
      val given = item?.takeIf { script.has(SCREEN) }
      val handle = given?.let(nodes::handleOf)
      runtime.dispatchWithItem(type, handle, given?.viewIdResourceName, data.toString())
    }

  private fun calling(
    type: String,
    timeLimitMs: Long,
    call: (LuaEngine) -> String?,
  ): String? {
    val runtime = lua?.takeUnless { it.isClosed || manager.isClosed } ?: return null
    return try {
      ScriptThread.busy(id) { timed(timeLimitMs) { call(runtime) } }
    } catch (e: LuaEngine.ScriptError) {
      manager.onScriptError(this, "$type: ${e.message}", e.interrupted)
      null
    } finally {
      if (script.manifest.onDemand) manager.scheduleOnDemandRelease()
    }
  }

  /** Whether a function of [hook] can take the item with [viewId], by the filters it was added with. */
  fun matchesHookFilter(hook: String, viewId: String?): Boolean =
    hookFilters[hook]?.matches(viewId) ?: true

  fun notify(hook: String, data: Any?, timeLimitMs: Long = CALL_LIMIT_MS): String? =
    if (hook in hooks) dispatch(hook, data, timeLimitMs) else null

  /** Called when the user runs a command of the script, or uses one of its actions or dialogs. */
  fun userActed() {
    lastUserAction = SystemClock.uptimeMillis()
  }

  /**
   * Whether the call with [args] comes from something the user did in the script, and not long
   * ago. The prelude sets `user` in a task that a command, an action or a dialog started.
   */
  private fun isByUser(args: JSONObject): Boolean =
    args.optBoolean("user") && SystemClock.uptimeMillis() - lastUserAction < USER_ACTION_MS

  /**
   * Tells the script which app is in front. A script for all apps needs the screen permission for
   * that, or it could keep a record of the apps someone uses. A script for named apps already knows
   * where it runs.
   */
  fun notifyApp(hook: String, app: Any?, timeLimitMs: Long = CALL_LIMIT_MS): String? =
    if (hook in hooks && seesApps(handlerName(hook))) dispatch(hook, app, timeLimitMs) else null

  private fun seesApps(user: String): Boolean = !script.manifest.isGlobal || allowed(SCREEN, user)

  private inline fun <T> timed(timeLimitMs: Long, block: () -> T): T {
    val outer = deadline
    deadline = minOf(outer, SystemClock.uptimeMillis() + timeLimitMs)
    try {
      return block()
    } finally {
      deadline = outer
    }
  }

  fun close() {
    OutputMute.releaseOwner(id, "script unloaded")
    TouchLock.releaseOwner(id, "script unloaded")
    dialogs.close(id)
    timers.values.forEach(handler::removeCallbacks)
    timers.clear()
    watchedProxies.values.forEach(handler::removeCallbacks)
    watchedProxies.clear()
    fetches.forEach { it.cancel(true) }
    fetches.clear()
    lua?.close()
    lua = null
  }

  /** Whether [commandId] is one of this script's commands with `overKeyboard`. */
  private fun isOverKeyboardCommand(commandId: String): Boolean =
    script.manifest.commands.any { it.overKeyboard && it.id == commandId }

  fun appliesTo(packageName: String?): Boolean = script.manifest.runsIn(packageName)

  fun allowed(permission: ScriptPermission, user: String): Boolean =
    script.has(permission).also {
      if (!it) warnOnce(user, "$user needs the ${permission.key} permission, so it is not used")
    }

  fun textOf(node: AccessibilityNodeInfoCompat): String? = nodes.textOf(node)

  fun hidesPassword(password: Boolean): Boolean = password && !script.has(PASSWORDS)

  fun snapshotIfAllowed(node: AccessibilityNodeInfoCompat?): Any =
    if (script.has(SCREEN)) nodes.snapshot(node) else JSONObject.NULL

  fun warnOnce(key: String, message: String) {
    if (warned.add(key)) {
      ScriptLog.add(id, ScriptLog.Level.WARN, message)
    }
  }

  override fun loadModule(name: String): ByteArray? = store.readFile(id, name)

  override fun isOvertime(): Boolean = SystemClock.uptimeMillis() > deadline

  override fun nodeField(handle: Int, key: String): Any? {
    requirePermission(SCREEN)
    return nodes.fieldOf(handle, key)
  }

  override fun nodeFields(handle: Int): JSONObject? {
    requirePermission(SCREEN)
    return nodes.snapshotOf(handle)
  }

  override fun call(method: String, json: String?): String? {
    val call = calls[method] ?: apiError("SandFly has no $method")
    call.permission?.let(::requirePermission)
    // Otherwise a script could keep Backtalk's settings from being used, or turn its own
    // permissions back on there.
    apiCheck(call.permission !in REFUSED_IN_SANDFLY || !manager.inSandFly) {
      "Scripts can't use ${call.permission?.key} on SandFly's own screens"
    }
    // An empty Lua table is encoded as [].
    val result = call.handle(json?.takeUnless { it == "[]" }?.let { JSONObject(it) } ?: JSONObject())
    return result.takeUnless { it == Unit }?.let(::jsonOf)
  }

  private fun hostCalls(): Map<String, HostCall> = buildMap {
    fun on(name: String, permission: ScriptPermission? = null, handle: (JSONObject) -> Any?) {
      put(name, HostCall(permission, handle))
    }
    on("log") { ScriptLog.add(id, logLevel(it.optString("level")), it.optString("message")) }
    on("error") {
      val message = "${it.optString("where")}: ${it.optString("message")}"
      manager.onScriptError(this@ScriptRuntime, message, interrupted = false)
    }
    on("hooks") {
      hooks = it.optJSONArray("names").strings().toSet()
      commands = it.optJSONArray("commands").strings().toSet()
      readingControls = it.optJSONArray("controls").strings().toSet()
      hookFilters = HookNodeFilter.parseAll(it.optJSONObject("filters"))
      manager.onHooksChanged()
    }
    on("manifest") { JSONObject(script.manifest.json) }
    on("apiVersion") { ScriptManifest.API_VERSION }
    on("locale") { ScriptTranslations.languageOf(manager.service).toLanguageTag() }
    on("i18n") {
      val translations = store.translations(id)
      jsonObject("language" to translations.language, "messages" to translations.messages)
    }
    on("app") {
      if (script.manifest.isGlobal) requirePermission(SCREEN)
      JSONObject(manager.appInfo().toString()).apply {
        put("label", manager.device.appLabel(optString("package").ifEmpty { null }))
      }
    }
    on("speak", SPEECH) { args ->
      val interrupt = args.optBoolean("interrupt") && !manager.inSandFly
      if (args.optBoolean("wait")) {
        promise { settle ->
          manager.feedback.speak(args.text("text"), interrupt, voice(args)) { settle(true, it) }
        }
      } else {
        manager.feedback.speak(args.text("text"), interrupt, voice(args))
      }
    }
    on("speech.stop", SPEECH) { if (!manager.inSandFly) manager.feedback.stopSpeech() }
    on("speech.isSpeaking") { manager.feedback.services.isSpeaking() }
    on("feedback.mute", SPEECH) { args ->
      apiCheck(!manager.inSandFly) { "Scripts can't mute SandFly on its own screens" }
      val ms = args.optDouble("ms", Double.NaN)
      apiCheck(ms.isFinite() && ms > 0) {
        "sf.feedback.mute needs a time in milliseconds, up to ${OutputMute.MAX_MS}"
      }
      val speech = args.optBoolean("speech")
      val sounds = args.optBoolean("sounds")
      val vibration = args.optBoolean("vibration")
      apiCheck(speech || sounds || vibration) {
        "sf.feedback.mute needs speech, sounds or vibration set to true"
      }
      val app = manager.appInfo().optString("package").ifEmpty { null }
      val token = OutputMute.start(id, app, speech, sounds, vibration, minOf(ms, OutputMute.MAX_MS.toDouble()).toLong())
      // Speech under way is muted as well.
      if (speech) manager.feedback.stopSpeech()
      token
    }
    on("feedback.release") { OutputMute.release(it.optInt("token")) }
    on("feedback.unmute") { OutputMute.releaseOwner(id, "unmuted") }
    on("speech.last", SCREEN) {
      promise { settle -> manager.feedback.lastSpeech { settle(true, it) } }
    }
    on("braille.show", SPEECH) {
      manager.feedback.showBraille(it.optString("text").take(MAX_BRAILLE_CHARS))
    }
    on("commands.list") { commandList() }
    on("commands.run", INPUT) { args ->
      apiCheck(!manager.inSandFly) { "Scripts can't run commands on SandFly's own screens" }
      val value = args.optString("id")
      apiCheck(isKnownCommand(value)) {
        "Unknown command $value. sf.commands.list() gives the commands."
      }
      // Commands that do what other calls need a permission for need that permission too.
      val macro =
        Macros.idOf(value)?.let {
          Macros.find(SharedPreferencesUtils.getSharedPreferences(manager.service), it)
        }
      runPermissions(value, macro).forEach(::requirePermission)
      promise { settle ->
        manager.feedback.runCommand(value, script.has(PASSWORDS)) { settle(true, it) }
      }
    }
    // The permissions a macro needs are those of its steps, checked below.
    on("macros.run") { args ->
      apiCheck(!manager.inSandFly) { "Scripts can't run macros on SandFly's own screens" }
      val path = args.optString("file")
      apiCheck(path.isNotEmpty() && !path.startsWith("/")) { "macros.run needs a path in the script" }
      val file = store.file(id, path)
      apiCheck(file != null && file.isFile && file.length() <= MAX_FILE_BYTES) { "No macro file $path" }
      val macro = Macros.macroFromJson(file!!.readText())
      apiCheck(macro != null) { "$path holds no macro" }
      val refused = macro!!.steps.firstOrNull { it is Macros.RunCommand && it.value in REFUSED_COMMANDS }
      apiCheck(refused == null) { "Scripts can't run ${(refused as Macros.RunCommand).value}" }
      macroPermissions(macro).forEach(::requirePermission)
      val given = args.optJSONObject("values")
      val values =
        given?.keys()?.asSequence()?.filter { Macros.VALUE_NAME.matches(it) }?.take(Macros.MAX_VALUES)
          ?.associateWith { given.opt(it)?.toString().orEmpty().take(Macros.MAX_VALUE_CHARS) }.orEmpty()
      // A trigger leaves a running macro alone: its first step can open a window or move focus,
      // which runs the trigger again, and would stop the macro after that step.
      val ifNoneRunning = args.optBoolean("ifNoneRunning")
      if (ifNoneRunning && MacroRunner.isRunning()) {
        ScriptLog.add(id, ScriptLog.Level.INFO, "$path not run: a macro is running")
        return@on false
      }
      // The macro runs on the main thread, after the script carries on. MacroRunner checks again
      // there for a macro started in between.
      val scriptMacro = macro.copy(id = Macros.EXTERNAL_PREFIX + id + ":" + path)
      android.os.Handler(android.os.Looper.getMainLooper()).post {
        MacroRunner.runMacro(scriptMacro, values, ifNoneRunning, passwords = script.has(PASSWORDS))
      }
      true
    }
    on("macros.stop") {
      android.os.Handler(android.os.Looper.getMainLooper()).post {
        if (MacroRunner.runningId()?.startsWith(Macros.EXTERNAL_PREFIX + id + ":") == true) MacroRunner.stop()
      }
      JSONObject.NULL
    }
    on("screen.inputFocused", SCREEN) { nodes.snapshot(manager.inputFocusedNode()) }
    on("screen.windows", SCREEN) { manager.screen.windows(nodes::snapshot) }
    on("screen.at", SCREEN) { args ->
      nodes.snapshot(manager.screen.itemAt(args.optInt("x"), args.optInt("y"), deadline))
    }
    on("screen.recognizeText", SCREEN) { args ->
      val bounds = if (args.has("handle")) Rect().also(node(args)::getBoundsInScreen) else null
      apiCheck(recognizing < MAX_RECOGNITIONS) {
        "A script can recognize text $MAX_RECOGNITIONS times at once"
      }
      recognizing++
      promise { settle ->
        manager.screen.recognizeText(bounds) { result, error ->
          handler.post { recognizing-- }
          if (result != null) settle(true, result) else settle(false, error)
        }
      }
    }
    on("node.labeledBy", SCREEN) { nodes.labeledBy(handle(it)) }
    on("node.labelFor", SCREEN) { nodes.labelFor(handle(it)) }
    on("touch.lock", ACTIONS) { args ->
      apiCheck(!manager.inSandFly) { "Scripts can't lock touch on SandFly's own screens" }
      val ms = args.optDouble("ms", Double.NaN)
      apiCheck(ms.isFinite() && ms > 0) {
        "sf.touch.lock needs a time in milliseconds, up to ${TouchLock.MAX_SCRIPT_MS}"
      }
      val app = manager.appInfo().optString("package").ifEmpty { null }
      TouchLock.lockForScript(id, app, minOf(ms, TouchLock.MAX_SCRIPT_MS.toDouble()).toLong())
    }
    on("touch.release") { TouchLock.release(it.optInt("token")) }
    on("touch.unlock") { TouchLock.releaseOwner(id, "unlocked") }
    on("touch.gesture", ACTIONS) { args ->
      val strokes = args.optJSONArray("strokes")
      val overKeyboard = isOverKeyboardCommand(args.optString("command"))
      promise { settle -> manager.touch.gesture(strokes, overKeyboard) { settle(true, it) } }
    }
    on("keys.press", ACTIONS) { args ->
      val keys = args.optJSONArray("keys").strings()
      promise { settle -> manager.touch.pressKeys(keys) { settle(true, it) } }
    }
    on("keys.passAll", INPUT) { args -> manager.setPassAllKeys(id, args.optBoolean("on")) }
    on("keys.type", ACTIONS) { args ->
      val text = args.optString("text")
      val focused = manager.inputFocusedNode()
      promise { settle -> manager.touch.type(text, focused) { settle(true, it) } }
    }
    on("device.info") { manager.device.info() }
    on("device.battery") { manager.device.battery() }
    on("device.network") { manager.device.network() }
    on("device.volume") { manager.device.volume(it) }
    on("device.setVolume", SYSTEM) { manager.device.setVolume(it) }
    on("device.ringerMode") { manager.device.ringerMode() }
    on("device.setRingerMode", SYSTEM) { manager.device.setRingerMode(it) }
    on("text.edit") { args ->
      val edits = args.optJSONArray("edits") ?: JSONArray()
      edits.objects().firstNotNullOfOrNull { SpeechEdits.problem(it) }?.let { apiError(it) }
      SpeechEdits.hookResult(SpeechEdits.apply(args.optString("text"), edits))
    }
    on("text.replace") { args ->
      val find = args.optString("pattern")
      apiCheck(Macros.compilePattern(find) != null) { "Not a usable regular expression: $find" }
      SpeechEdits.replace(args.optString("text").take(MAX_TEXT_EDIT), find, args.optString("with"), regex = true)
    }
    on("math.parse") { args -> MathScripting.parse(manager.service, args.optString("text")) }
    on("math.find") { args -> MathScripting.find(manager.service, args.optString("text")) }
    on("math.has") { args -> MathText.hasMath(args.optString("text").take(MAX_TEXT_EDIT)) }
    on("science.sequences") { args -> MathScripting.sequences(manager.service, args.optString("text")) }
    on("science.protein") { args -> MathScripting.protein(args.optString("text")) }
    on("chart.parse") { args -> Chart.fromText(args.optString("text").take(MAX_TEXT_EDIT))?.toJson() }
    on("chart.summary") { args ->
      args.optJSONObject("chart")?.let { Chart.fromJson(it) }?.let { ChartSpeech(manager.service).summary(it) }
    }
    on("chart.explore", SCREEN) { args ->
      val chart = args.optJSONObject("chart")?.let { Chart.fromJson(it) }
      chart != null && MathExplorer.exploreChart(manager.service, chart)
    }
    on("text.find") { args ->
      val find = args.optString("pattern")
      apiCheck(Macros.compilePattern(find) != null) { "Not a usable regular expression: $find" }
      SpeechEdits.has(args.optString("text").take(MAX_TEXT_EDIT), find, regex = true)
    }
    on("device.controls") { JSONArray(DeviceActions.availableControls(manager.service)) }
    on("device.get") { args ->
      when (val state = DeviceActions.state(manager.service, args.optString("name"))) {
        null -> JSONObject.NULL
        is DeviceActions.State.Switch -> state.on
        is DeviceActions.State.Slider ->
          jsonObject("value" to state.value, "min" to state.min, "max" to state.max)
        is DeviceActions.State.Choice ->
          jsonObject(
              "value" to state.value,
              "label" to state.label,
              "options" to JSONArray(state.options.map { (value, label) -> jsonObject("value" to value, "label" to label) }),
            )
            .apply {
              state.range?.let {
                put("min", it.first)
                put("max", it.last)
              }
            }
      }
    }
    on("device.set", SYSTEM) { args ->
      val name = args.optString("name")
      apiCheck(name in DeviceActions.CONTROLS) {
        "Unknown control $name. Controls: ${DeviceActions.CONTROLS.keys.joinToString()}"
      }
      val value = args.opt("value").let { if (it is Boolean) (if (it) "on" else "off") else it?.toString().orEmpty() }
      promise { settle ->
        manager.feedback.onMain { DeviceActions.set(manager.service, name, value) { worked, why -> settle(worked, why ?: true) } }
      }
    }
    on("device.media", SYSTEM) { args ->
      val key = args.optString("key")
      apiCheck(key in DeviceActions.MEDIA_KEYS) { "Unknown media key $key. Keys: ${DeviceActions.MEDIA_KEYS.keys.joinToString()}" }
      DeviceActions.media(manager.service, key)
    }
    on("system.setTimer", SYSTEM) { args ->
      DeviceActions.setTimer(manager.service, args.optInt("seconds"), args.optString("label").ifEmpty { null })
    }
    on("system.setAlarm", SYSTEM) { args ->
      DeviceActions.setAlarm(manager.service, args.optInt("hour"), args.optInt("minute"), args.optString("label").ifEmpty { null })
    }
    on("system.call", SYSTEM) { args ->
      val number = args.optString("number")
      apiCheck(number.isNotBlank()) { "call needs a number" }
      DeviceActions.call(manager.service, number)
    }
    on("system.message", SYSTEM) { args ->
      val number = args.optString("number")
      apiCheck(number.isNotBlank()) { "message needs a number" }
      DeviceActions.message(manager.service, number, args.optString("text").ifEmpty { null })
    }
    on("system.camera", SYSTEM) { args -> DeviceActions.camera(manager.service, args.optBoolean("video")) }
    on("system.openUrl", SYSTEM) { manager.device.openUrl(it) }
    on("system.share", SYSTEM) { manager.device.share(it) }
    on("system.openSettings", SYSTEM) { manager.device.openSettings(it) }
    on("system.startActivity", SYSTEM) { manager.device.startActivity(it) }
    on("system.sendBroadcast", SYSTEM) { manager.device.sendBroadcast(it) }
    on("system.apps", SYSTEM) { manager.device.apps() }
    on("system.shizuku", SYSTEM) { manager.device.shizuku() }
    on("translate", NETWORK) { args -> translate(args) }
    on("files.read") { args ->
      val path = args.optString("path")
      apiCheck(path.isNotEmpty() && !path.startsWith("/")) { "readFile needs a path in the script" }
      val file = store.file(id, path) ?: return@on JSONObject.NULL
      apiCheck(file.length() <= MAX_FILE_BYTES) { "readFile reads files up to 1 MB" }
      file.readBytes().decodeToString()
    }
    on("sharedFiles.read") { sharedFiles(it).read(it.optString("path")) ?: JSONObject.NULL }
    on("sharedFiles.write") {
      sharedFiles(it).write(it.optString("path"), it.optString("text"), it.optBoolean("append"))
    }
    on("sharedFiles.list") { sharedFiles(it).list(it.optString("path"), ::isOvertime) ?: JSONObject.NULL }
    on("sharedFiles.delete") { sharedFiles(it).delete(it.optString("path")) }
    on("clock") { SystemClock.uptimeMillis() }
    on("proxy.watch") { watchProxy() }
    on("proxy.done") { finishProxy(it.optInt("id")) }
    on("audio") { playAudio(it) }
    on("sound") { args ->
      val name = args.optString("name")
      SOUNDS[name]?.let { return@on resolved(manager.feedback.playSound(it)) }
      val file =
        store.file(id, name)
          ?: apiError(
            "Unknown sound $name. Use a file in the script, such as sounds/chime.wav, or one of " +
              SOUNDS.keys.joinToString()
          )
      promise { settle -> manager.feedback.playFile(file) { settle(true, it) } }
    }
    on("vibrate") { manager.feedback.vibrate(vibrationPattern(it.optJSONArray("pattern"))) }
    on("resume", SYSTEM) { manager.feedback.resume() }
    on("storage.get") { args ->
      store.storageGet(id, key(args))?.let { jsonObject("value" to parseJson(it)) }
    }
    on("storage.set") { args ->
      val value = if (args.has("value")) jsonOf(args.get("value")) else null
      apiCheck(store.storageSet(id, key(args), value)) { "Storage is full" }
    }
    on("storage.remove") { store.storageSet(id, key(it), null) }
    on("storage.keys") { JSONArray(store.storageKeys(id)) }
    on("storage.clear") { store.storageClear(id) }
    on("settings.get") { args ->
      val key = key(args)
      parseJson(store.settingJson(script, key) ?: apiError("The manifest declares no setting $key"))
    }
    on("settings.all") { store.settingsJson(script) }
    on("settings.set") { args ->
      val declared = setting(key(args)) { it.type.hasValue }
      val value = jsonOf(args.opt("value"))
      apiCheck(value.length <= MAX_SETTING_CHARS) {
        "A setting holds at most $MAX_SETTING_CHARS characters. Keep larger data in storage."
      }
      store.setSetting(id, declared.key, value)
    }
    on("settings.setOptions") { args ->
      val declared = setting(key(args)) { it.type == ScriptSetting.Type.LIST }
      val options = args.optJSONArray("options").options()
      apiCheck(options.size in 1..MAX_OPTIONS) { "A list has 1 to $MAX_OPTIONS options" }
      apiCheck(options.sumOf { it.first.length + it.second.length } <= MAX_SETTING_CHARS) {
        "The options of a list hold at most $MAX_SETTING_CHARS characters"
      }
      store.setSettingOptions(id, declared.key, options)
    }
    on("settings.setTitle") { args ->
      val declared = setting(key(args)) { true }
      store.setSettingTitle(id, declared.key, settingText(args))
    }
    on("settings.setSummary") { args ->
      val declared = setting(key(args)) { true }
      store.setSettingSummary(id, declared.key, settingText(args))
    }
    on("rules.add", SPEECH) { args ->
      apiCheck(addedRules.size < MAX_ADDED_RULES) {
        "A script can add at most $MAX_ADDED_RULES rules"
      }
      val json = args.optJSONObject("rule") ?: JSONObject()
      val rule = asApiError { ManifestParser(strict = true).rule(json) }
      nextRule++.also {
        addedRules[it] = rule
        manager.onRulesChanged()
      }
    }
    on("rules.remove", SPEECH) { changeRules(addedRules.remove(it.optInt("id")) != null) }
    on("rules.clear", SPEECH) { changeRules(addedRules.isNotEmpty().also { addedRules.clear() }) }
    on("bindings.add", INPUT) {
      val (command, binding) = commandBinding(it)
      store.setBinding(id, command, binding, present = true)
    }
    on("bindings.remove", INPUT) {
      val (command, binding) = commandBinding(it)
      store.setBinding(id, command, binding, present = false)
    }
    on("screen.focused", SCREEN) { nodes.snapshot(manager.focusedNode()) }
    on("screen.root", SCREEN) { nodes.snapshot(manager.activeRoot()) }
    on("screen.find", SCREEN) { args ->
      val root = if (args.has("root")) nodes.node(args.getInt("root")) else manager.activeRoot()
      val query = args.optJSONObject("query") ?: JSONObject()
      root?.let { nodes.find(it, query, args.optInt("limit", 1).coerceIn(1, MAX_FIND), deadline) }
        ?: JSONArray()
    }
    on("node.parent", SCREEN) { nodes.snapshot(node(it).parent) }
    on("node.children", SCREEN) { nodes.children(handle(it)) }
    on("node.chart", SCREEN) { args -> ChartReading.chartOf(node(args))?.toJson() }
    on("node.math", SCREEN) { args ->
      MathReading.mathOf(node(args))?.let { MathScripting.describe(manager.service, it) }
    }
    on("node.refresh", SCREEN) { args -> nodes.snapshot(node(args).takeIf { it.refresh() }) }
    on("node.action", ACTIONS) { args ->
      resolved(performAction(node(args), args.opt("action"), args.optJSONObject("args")))
    }
    on("node.focus", ACTIONS) { args ->
      val node = node(args)
      promise { settle -> manager.feedback.focus(node) { settle(true, it) } }
    }
    on("fetch", NETWORK) { args -> fetch(args) }
    on("widgets.list", SCREEN) { widgetList() }
    on("widgets.text", SCREEN) { args ->
      val widgetId = args.optInt("id", 0)
      apiCheck(AppWidgetStore.find(manager.service, widgetId) != null) {
        "No widget $widgetId. sf.widgets.list() gives the widgets."
      }
      // Each read makes the widget's views on the main thread.
      apiCheck(readingWidgets < MAX_WIDGET_READS) {
        "A script can read $MAX_WIDGET_READS widgets at once"
      }
      readingWidgets++
      promise { settle ->
        manager.feedback.onMain {
          AppWidgetReader.read(manager.service, widgetId) { result ->
            handler.post { readingWidgets-- }
            settle(true, (result as? AppWidgetReader.Result.Text)?.parts?.joinToString("\n"))
          }
        }
      }
    }
    on("clipboard.get", CLIPBOARD) { clipboard.text() ?: JSONObject.NULL }
    on("clipboard.set", CLIPBOARD) {
      clipboard.set(it.optString("text")) { text ->
        manager.service.copyToClipboard(script.manifest.name, text)
      }
    }
    on("clipboard.save", CLIPBOARD) { clipboard.save() ?: JSONObject.NULL }
    on("clipboard.restore", CLIPBOARD) {
      val saved = it.opt("saved")
      apiCheck(saved == null || saved is JSONObject) { ScriptClipboard.NOT_SAVED }
      clipboard.restore(saved as JSONObject?)
    }
    on("system.action", SYSTEM) { args ->
      val name = args.optString("name")
      val action =
        GLOBAL_ACTIONS[name]
          ?: apiError("Unknown system action $name. Actions: ${GLOBAL_ACTIONS.keys.joinToString()}")
      resolved(manager.service.performGlobalAction(action))
    }
    on("system.openApp", SYSTEM) { args ->
      val packageName =
        args.optString("package").ifEmpty { apiError("openApp needs a package name") }
      promise { settle -> manager.feedback.openApp(packageName) { settle(true, it) } }
    }
    on("ui.choose", DIALOGS) { args ->
      val options = args.optJSONArray("options").options()
      apiCheck(options.size in 1..MAX_CHOICES) { "choose takes 1 to $MAX_CHOICES options" }
      val selected = args.optString("selected").ifEmpty { null }
      promise { settle -> dialogs.choose(id, title(args), options, selected) { answered(settle, it) } }
    }
    on("ui.prompt", DIALOGS) { args ->
      val text = args.text("text")
      val hint = args.text("hint")
      promise { settle -> dialogs.prompt(id, title(args), text, hint) { answered(settle, it) } }
    }
    on("ui.confirm", DIALOGS) { args ->
      val message = args.text("message")
      val ok = args.text("ok").ifEmpty { null }
      val cancel = args.text("cancel").ifEmpty { null }
      promise { settle ->
        dialogs.confirm(id, title(args), message, ok, cancel) { answered(settle, it) }
      }
    }
    on("ui.alert", DIALOGS) { args ->
      val message = args.text("message")
      promise { settle -> dialogs.alert(id, title(args), message) { answered(settle, null) } }
    }
    on("ui.dialog", DIALOGS) { args ->
      val items = args.optJSONArray("items")
      apiCheck(items.items().isNotEmpty() && ScriptForm.count(items) <= MAX_DIALOG_ITEMS) {
        "A dialog has 1 to $MAX_DIALOG_ITEMS items, counting each row and the items in it"
      }
      ScriptForm.check(items)
      val emit = { event: JSONObject ->
        // The script can close a form itself.
        if (event.optString("event") != "close") userActed()
        handler.post { dispatch("dialogEvent", event) }
        Unit
      }
      if (args.optBoolean("activity")) {
        checkActivity(args)
        dialogs.activityForm(id, script.manifest.name, args.getInt("dialog"), title(args), items, emit)
      } else {
        dialogs.form(id, args.getInt("dialog"), title(args), items, args.optBoolean("fullScreen"), emit)
      }
    }
    on("ui.add", DIALOGS) { args ->
      val item = args.optJSONObject("item")
      ScriptForm.checkItem(item)
      dialogs.add(id, args.getInt("dialog"), item!!, args.optString("after").ifEmpty { null })
    }
    on("ui.remove", DIALOGS) { dialogs.remove(id, it.getInt("dialog"), it.optString("item")) }
    on("ui.focus", DIALOGS) { dialogs.focus(id, it.getInt("dialog"), it.optString("item")) }
    on("ui.setTitle", DIALOGS) { dialogs.setTitle(id, it.getInt("dialog"), title(it)) }
    on("ui.update", DIALOGS) { args ->
      val props = args.optJSONObject("props") ?: JSONObject()
      apiCheck(props.optJSONArray("items").items().size <= ScriptForm.MAX_ROWS) {
        "A list has at most ${ScriptForm.MAX_ROWS} items"
      }
      dialogs.update(id, args.getInt("dialog"), args.optString("item"), props)
    }
    on("ui.close", DIALOGS) { dialogs.close(id, it.getInt("dialog")) }
    on("timer.set") { setTimer(it.getInt("id"), it.optLong("ms", 0L)) }
    on("timer.clear") { timers.remove(it.getInt("id"))?.let(handler::removeCallbacks) }
  }

  /** Shared storage, for a script that may use it, once the user allowed All files access. */
  private fun sharedFiles(args: JSONObject): ScriptSharedFiles {
    ScriptSharedFiles.unavailable()?.let { apiError(it) }
    requirePermission(FILES)
    if (!ScriptSharedFiles.isAllowed()) {
      if (isByUser(args)) askForFiles()
      apiError("SandFly doesn't have All files access, which the user allows in Android's settings")
    }
    return manager.sharedFiles
  }

  /**
   * Asks to open All files access in Android's settings. Java code isn't limited by the permissions
   * of scripts, so the question names the other scripts that get the access with it.
   */
  private fun askForFiles() {
    if (askingForFiles) return
    askingForFiles = true
    val service = manager.service
    val others =
      store.all()
        .filter { it.enabled && it.id != id && it.has(JAVA) && !it.has(FILES) }
        .joinToString(", ") { it.manifest.name }
    val message =
      listOfNotNull(
          service.getString(R.string.script_files_access),
          others.ifEmpty { null }?.let { service.getString(R.string.script_files_access_java, it) },
        )
        .joinToString("\n\n")
    val open = service.getString(R.string.quick_settings_open_settings)
    dialogs.confirm(id, script.manifest.name, message, open, null) {
      askingForFiles = false
      if (it) ScriptSharedFiles.openSettings(service)
    }
  }

  private fun answered(settle: (Boolean, Any?) -> Unit, value: Any?) {
    userActed()
    settle(true, value)
  }

  /**
   * Refuses to open an activity for anything but what the user did. Android lets an accessibility
   * service start activities from the background, so it doesn't check this.
   */
  private fun checkActivity(args: JSONObject) {
    // Such a script unloads, and its windows close, when its app leaves the screen.
    apiCheck(script.manifest.isGlobal) { "A script with apps can't open a window with activity = true" }
    if (ScriptWindows.front == id) return
    apiCheck(isByUser(args)) {
      "A window with activity = true opens only from a command, an action or a dialog that the user uses"
    }
    apiCheck(!ScreenMonitor.isDeviceLocked(manager.service)) { "The device is locked" }
  }

  // Every dialog starts with the script's name. A dialog is drawn over whatever app is in front,
  // and someone who can't see it has only the title to tell it from the app's own dialogs.
  private fun JSONObject.text(name: String): String = optString(name).take(MAX_TEXT_CHARS)

  private fun title(args: JSONObject): String {
    val name = script.manifest.name
    val title = args.text("title")
    return if (title.isEmpty() || title == name) {
      name
    } else {
      manager.service.getString(R.string.script_dialog_title, name, title)
    }
  }

  private var commandListCache: JSONArray? = null

  /**
   * SandFly's commands that a script may run: all but script commands, Open app, App shortcuts and
   * turning scripts off.
   */
  private fun commandList(): JSONArray =
    commandListCache
      ?: JSONArray(
          runnableCommands(manager.service).flatMap { category ->
            val title = manager.service.getString(category.titleRes)
            category.commands.map {
              jsonObject("id" to it.value, "title" to it.label, "category" to title)
            }
          }
        )
        .also { commandListCache = it }

  /**
   * Whether [value] is in [commandList], read again when it isn't: a command setting offers the
   * commands as they are now, such as a macro made after the list was read.
   */
  /**
   * Whether a step of the rule action [title] may run the command [value]: one sf.commands.run
   * runs, other than the Actions menu and macros, with the permissions it needs. Logged once when
   * not.
   */
  fun mayRunStepCommand(value: String, title: String): Boolean {
    val user = "The action $title"
    if (value in ACTIONS_MENU_COMMANDS || Macros.isCommand(value) || Macros.isFolderCommand(value) || !isKnownCommand(value)) {
      warnOnce("$user:$value", "$user can't run the command $value, so it is not used")
      return false
    }
    return commandPermissions(value).all { allowed(it, user) }
  }

  private fun isKnownCommand(value: String): Boolean {
    fun listed() = commandList().items().any { (it as JSONObject).optString("id") == value }
    if (listed() || Commands.isUnlisted(manager.service, value)) return true
    commandListCache = null
    return listed()
  }

  /** The widgets added in App widgets, in their order, for sf.widgets.list. */
  private fun widgetList(): JSONArray {
    val context = manager.service
    val supported = AppWidgetReader.isSupported(context)
    return JSONArray(
      AppWidgetStore.read(context).map {
        jsonObject(
          "id" to it.id,
          "name" to it.name,
          "package" to it.provider.packageName,
          "available" to (supported && AppWidgetReader.providerInfo(context, it.id) != null),
        )
      }
    )
  }

  private fun translate(args: JSONObject): JSONObject {
    val text = args.optString("text")
    apiCheck(text.isNotBlank()) { "translate needs text" }
    val from = args.optString("from").ifEmpty { null }
    val to = args.optString("to").ifEmpty { null }
    return promise { settle ->
      manager.feedback.onMain {
        // Turning scripts off meanwhile shut the translator down; don't make a new one.
        if (manager.isClosed) return@onMain settle(false, "Scripts are off")
        manager.translator.translateTo(text, from, to) { result ->
          when (result) {
            is Translator.Result.Done ->
              settle(
                true,
                jsonObject(
                  "text" to result.translation.text,
                  "from" to result.translation.from,
                  "to" to result.translation.to,
                ),
              )
            is Translator.Result.Failed -> settle(false, "Translation failed: ${result.failure.kind}")
            is Translator.Result.Downloading -> {}
          }
        }
      }
    }
  }

  private fun changeRules(changed: Boolean) {
    if (changed) manager.onRulesChanged()
  }

  private fun voice(args: JSONObject): ScriptFeedback.Voice {
    fun scale(key: String) =
      args.optDouble(key, 1.0).toFloat().coerceIn(MIN_SPEECH_SCALE, MAX_SPEECH_SCALE)
    val language = args.optString("language").ifEmpty { null }
    return ScriptFeedback.Voice(scale("rate"), scale("pitch"), language)
  }

  private fun playAudio(args: JSONObject) {
    val sampleRate = args.optInt("sampleRate", DEFAULT_SAMPLE_RATE)
    apiCheck(sampleRate in MIN_SAMPLE_RATE..MAX_SAMPLE_RATE) {
      "The sample rate is $MIN_SAMPLE_RATE to $MAX_SAMPLE_RATE"
    }
    val samples = args.optJSONArray("samples").items()
    apiCheck(samples.size in 1..sampleRate * MAX_AUDIO_SECONDS) {
      "A sound has samples for at most $MAX_AUDIO_SECONDS seconds"
    }
    manager.feedback.playAudio(
      FloatArray(samples.size) { (samples[it] as? Number)?.toFloat() ?: 0f },
      sampleRate,
      args.optDouble("volume", 1.0).toFloat().coerceIn(0f, 1f),
    )
  }

  /** The text of a setting's title or summary, or null to go back to the manifest's. */
  private fun settingText(args: JSONObject): String? {
    if (!args.has("text") || args.isNull("text")) return null
    val text = args.optString("text")
    apiCheck(text.length <= MAX_SETTING_TEXT_CHARS) {
      "A setting's title or summary is at most $MAX_SETTING_TEXT_CHARS characters"
    }
    return text
  }

  private fun setting(key: String, accepts: (ScriptSetting) -> Boolean): ScriptSetting =
    script.manifest.settings.firstOrNull { it.key == key && accepts(it) }
      ?: apiError("The manifest declares no such setting $key")

  private fun commandBinding(args: JSONObject): Pair<ScriptCommand, CommandBinding> {
    apiCheck(!script.manifest.onDemand) { "An onDemand script's commands are assigned in Commands" }
    val commandId = args.optString("command")
    val command =
      script.manifest.commands.firstOrNull { it.id == commandId }
        ?: apiError("The manifest declares no command $commandId")
    val gesture = args.optString("gesture")
    val keys = args.optString("keys")
    val binding =
      when {
        ScriptInput.isGesture(gesture) -> CommandBinding.Gesture(gesture)
        gesture.isNotEmpty() -> apiError("Unknown gesture $gesture")
        keys.isNotEmpty() -> CommandBinding.KeyCombo(asApiError { ScriptInput.parseKeys(keys) })
        else -> apiError("A binding needs gesture or keys")
      }
    return command to binding
  }

  private fun fetch(args: JSONObject): JSONObject {
    apiCheck(fetches.size < MAX_FETCHES) {
      "A script can make at most $MAX_FETCHES requests at once"
    }
    val request = ScriptFetch.request(args)
    return promise { settle ->
      lateinit var future: Future<*>
      future =
        ScriptFetch.start(request) { ok, value ->
          settle(ok, value)
          handler.post { fetches.remove(future) }
        }
      fetches.add(future)
    }
  }

  private fun promise(start: ((Boolean, Any?) -> Unit) -> Unit): JSONObject {
    val promiseId = nextPromise++
    unsettled++
    var settled = false
    start { ok, value ->
      handler.post {
        if (!settled) {
          settled = true
          unsettled--
        }
        val outcome =
          if (ok) "value" to value else "error" to (value as? String ?: "SandFly could not do it")
        dispatch("settle", jsonObject("id" to promiseId, "ok" to ok, outcome))
      }
    }
    return jsonObject("promise" to promiseId)
  }

  private fun resolved(value: Any?): JSONObject = promise { settle -> settle(true, value) }

  /** Keeps an onDemand script loaded until its new proxy has been called, or for a time. */
  private fun watchProxy(): Int? {
    if (watchedProxies.size >= MAX_WATCHED_PROXIES) return null
    val proxyId = nextWatchedProxy.getAndIncrement()
    val expire = Runnable {
      if (watchedProxies.remove(proxyId) != null) manager.scheduleOnDemandRelease()
    }
    watchedProxies[proxyId] = expire
    handler.postDelayed(expire, PROXY_WATCH_MS)
    return proxyId
  }

  private fun finishProxy(proxyId: Int) {
    watchedProxies.remove(proxyId)?.let {
      handler.removeCallbacks(it)
      manager.scheduleOnDemandRelease()
    }
  }

  private fun setTimer(timerId: Int, delayMs: Long) {
    timers.remove(timerId)?.let(handler::removeCallbacks)
    apiCheck(timers.size < MAX_TIMERS) { "A script can have at most $MAX_TIMERS timers at once" }
    val runnable = Runnable {
      if (timers.remove(timerId) != null) {
        dispatch("timer", jsonObject("id" to timerId))
      }
    }
    timers[timerId] = runnable
    handler.postDelayed(runnable, delayMs.coerceAtLeast(0L))
  }

  private fun performAction(node: AccessibilityNodeInfoCompat, action: Any?, args: JSONObject?) =
    NodeBridge.ARGUMENT_ACTIONS[action]?.let { id ->
      node.performAction(id, NodeBridge.arguments(action as String, args))
    } ?: node.performAction(NodeBridge.actionId(node, action))

  private fun requirePermission(permission: ScriptPermission) =
    apiCheck(script.has(permission)) {
      "This script needs the ${permission.key} permission. Add it to the manifest's " +
        "permissions, and turn it on on the script's page."
    }

  private fun key(args: JSONObject): String =
    args.optString("key").takeIf { it.length in 1..MAX_KEY_LENGTH }
      ?: apiError("Keys must be 1 to $MAX_KEY_LENGTH characters")

  private fun handle(args: JSONObject): Int =
    if (args.has("handle")) args.getInt("handle") else apiError("Not an item")

  private fun node(args: JSONObject): AccessibilityNodeInfoCompat = nodes.node(handle(args))

  private fun vibrationPattern(array: JSONArray?): LongArray {
    val pattern =
      array.items().map { (it as? Number)?.toLong()?.coerceIn(0L, MAX_VIBRATION_PART_MS) ?: 0L }
    apiCheck(pattern.size in 1..MAX_PATTERN) {
      "A vibration is 1 to $MAX_PATTERN durations in milliseconds"
    }
    apiCheck(pattern.sum() <= MAX_VIBRATION_MS) { "A vibration lasts at most 5 seconds" }
    return pattern.toLongArray()
  }

  private fun logLevel(level: String): ScriptLog.Level =
    ScriptLog.Level.entries.firstOrNull { it.name.equals(level, ignoreCase = true) }
      ?: ScriptLog.Level.INFO

  companion object {
    private val REFUSED_IN_SANDFLY = setOf(SCREEN, ACTIONS, SYSTEM, DIALOGS)
    const val LOAD_LIMIT_MS = 2000L
    const val CALL_LIMIT_MS = 2000L
    private const val MEMORY_LIMIT = 32L * 1024 * 1024
    private const val MAX_FIND = 200
    /**
     * The most characters of text a script speaks or shows in a dialog at once. Laying out or
     * speaking megabytes of text holds up the main thread, which the screen reader shares.
     */
    private const val MAX_TEXT_CHARS = 20_000
    private const val MAX_KEY_LENGTH = 200
    private const val MAX_PATTERN = 20
    private const val MAX_VIBRATION_PART_MS = 2000L
    private const val MAX_VIBRATION_MS = 5000L
    private const val USER_ACTION_MS = 60_000L
    private const val MAX_FETCHES = 8
    private const val MAX_TIMERS = 100
    private const val MAX_WATCHED_PROXIES = 100
    private const val PROXY_WATCH_MS = 30_000L
    private const val MAX_SETTING_CHARS = 16 * 1024
    private const val MAX_SETTING_TEXT_CHARS = 500
    private const val MAX_ADDED_RULES = 200
    private const val MAX_OPTIONS = 500
    private const val MAX_CHOICES = 5000
    private const val MAX_DIALOG_ITEMS = 50
    private const val MAX_AUDIO_SECONDS = 10
    private const val DEFAULT_SAMPLE_RATE = 22050
    private const val MIN_SAMPLE_RATE = 8000
    private const val MAX_SAMPLE_RATE = 48000
    private const val MIN_SPEECH_SCALE = 0.25f
    private const val MAX_SPEECH_SCALE = 4f
    private const val MAX_BRAILLE_CHARS = 1000
    private const val MAX_RECOGNITIONS = 2
    private const val MAX_WIDGET_READS = 4
    private const val MAX_FILE_BYTES = 1024L * 1024
    private const val MAX_TEXT_EDIT = 10_000
    // A script passes keys with sf.keys.passAll, which ends when the script unloads.
    private val REFUSED_COMMANDS =
      setOf("TOGGLE_SCRIPTS", "KEYCOMBO:keycombo_shortcut_toggle_keyboard_input")

    /** The commands that open the Actions menu, which a step of an action there doesn't run. */
    private val ACTIONS_MENU_COMMANDS = setOf("SHOW_CUSTOM_ACTIONS", "EDITING")

    /** The permissions a script needs to run the command [value]: input, and those of [COMMAND_PERMISSIONS]. */
    fun commandPermissions(value: String): Set<ScriptPermission> =
      setOfNotNull(INPUT, if (value.startsWith(SANDFLY_PRO_COMMAND_PREFIX)) SYSTEM else COMMAND_PERMISSIONS[value])

    /**
     * The permissions a script needs to run the command [value] with sf.commands.run: those of
     * [commandPermissions], and clipboard for the command of the user's macro [macro] when it uses
     * the clipboard, as the script can hear what the macro says. Its other steps need none: the
     * user made them, and can choose the macro in a command setting of the script.
     */
    @VisibleForTesting
    fun runPermissions(value: String, macro: Macros.Macro?): Set<ScriptPermission> =
      if (macro != null && usesClipboard(macro)) commandPermissions(value) + CLIPBOARD
      else commandPermissions(value)

    /**
     * Whether [macro] puts {clipboard} in a text, has a condition that tests the clipboard, or runs
     * a command that needs the clipboard permission, such as Clipboard history.
     */
    private fun usesClipboard(macro: Macros.Macro): Boolean {
      val key = Macros.RunValue.CLIPBOARD.key
      val conditions = macro.steps.mapNotNull(Macros::conditionOf) + macro.condition
      return macro.steps.any {
        "{$key}" in Macros.describeRaw(it) ||
          (it is Macros.RunCommand && CLIPBOARD in commandPermissions(it.value))
      } ||
        conditions.flatMap { it.clauses }.any { (it.test as? Macros.ValueIs)?.name == key }
    }

    /**
     * The commands that scripts may run, by category: not those of scripts, opening apps, app
     * shortcuts or [REFUSED_COMMANDS]. sf.commands.list gives them, and a command setting offers
     * them.
     */
    @JvmStatic
    fun runnableCommands(context: Context): List<Commands.Category> =
      Commands.categories(context)
        .map { category ->
          Commands.Category(
            category.titleRes,
            category.commands.filter {
              !ScriptCommands.isCommand(it.value) &&
                !OpenAppActions.isAction(it.value) &&
                !AppShortcutActions.isAction(it.value) &&
                it.value !in REFUSED_COMMANDS
            },
          )
        }
        .filter { it.commands.isNotEmpty() }

    /**
     * The permissions a script needs to run [macro] with sf.macros.run: reading the screen and
     * acting on it, as its steps do, reading the clipboard, and those of the commands it runs and
     * of opening apps.
     */
    fun macroPermissions(macro: Macros.Macro): Set<ScriptPermission> {
      val needed = mutableSetOf<ScriptPermission>()
      fun test(condition: Macros.Condition?) {
        condition?.clauses?.forEach { clause ->
          when (val test = clause.test) {
            // A test tells what the value has, as putting {clipboard} or {item} in a text does.
            is Macros.ValueIs ->
              when (test.name) {
                Macros.RunValue.CLIPBOARD.key -> needed += CLIPBOARD
                Macros.RunValue.ITEM.key -> needed += SCREEN
              }
            is Macros.ItemOnScreen, is Macros.FocusedItem, is Macros.FocusInside, is Macros.AppInFront, Macros.KeyboardShown ->
              needed += SCREEN
            else -> {}
          }
        }
      }
      test(macro.condition)
      for (step in macro.steps) {
        test(Macros.conditionOf(step))
        when (step) {
          is Macros.RunCommand -> needed += commandPermissions(step.value)
          is Macros.Tap, is Macros.TouchHold, is Macros.FocusItem, is Macros.ActOnItem -> needed += setOf(SCREEN, ACTIONS)
          is Macros.TapPosition, is Macros.TypeText -> needed += ACTIONS
          is Macros.SpeakItem -> needed += setOf(SCREEN, SPEECH)
          is Macros.SpeakText -> needed += SPEECH
          is Macros.OpenApp -> needed += SYSTEM
          is Macros.Do ->
            when (step.kind) {
              Macros.DoKind.COPY_TEXT -> needed += CLIPBOARD
              Macros.DoKind.OPEN_LINK, Macros.DoKind.OPEN_SETTINGS, Macros.DoKind.SHARE_TEXT,
              Macros.DoKind.SET_VOLUME, Macros.DoKind.SET_RINGER, Macros.DoKind.DEVICE_CONTROL,
              Macros.DoKind.MEDIA, Macros.DoKind.SET_TIMER, Macros.DoKind.SET_ALARM, Macros.DoKind.CALL,
              Macros.DoKind.SEND_MESSAGE, Macros.DoKind.OPEN_CAMERA -> needed += SYSTEM
              Macros.DoKind.PRESS_KEYS -> needed += ACTIONS
              Macros.DoKind.SHOW_MESSAGE -> needed += DIALOGS
              Macros.DoKind.FETCH, Macros.DoKind.TRANSLATE -> needed += NETWORK
              // The AI service in use, or SandFly Pro's monthly allowance, as SandFly Pro's commands.
              Macros.DoKind.ASK_AI -> needed += setOf(NETWORK, SYSTEM)
              else -> {}
            }
          else -> {}
        }
        val texts = Macros.describeRaw(step)
        if ("{clipboard}" in texts) needed += CLIPBOARD
        if ("{item}" in texts) needed += SCREEN
      }
      return needed
    }

    /** SandFly Pro's commands, which use the person's monthly allowance. */
    private const val SANDFLY_PRO_COMMAND_PREFIX = "SFPRO_"

    /**
     * Commands that pause or silence SandFly, act on the system or the microphone, or use the
     * clipboard: they need the permission of the calls that do the same.
     */
    private val COMMAND_PERMISSIONS: Map<String, ScriptPermission> =
      listOf(
          "PAUSE_BACKTALK", "PAUSE_FEEDBACK", "TOGGLE_VOICE_FEEDBACK", "TOGGLE_NOTIFICATION_SPEECH",
          "LOCK_SCREEN", "POWER_MENU", "RESTART_PHONE", "POWER_OFF_PHONE", "BACK", "HOME", "OVERVIEW", "SYSTEM_OVERVIEW", "PREVIOUS_APP", "OLDER_APP", "NEWER_APP", "LAST_APP", "TAKE_SCREENSHOT", "ANSWER_CALL", "END_CALL", "ALL_APPS", "NOTIFICATIONS",
          "SYSTEM_NOTIFICATIONS", "QUICK_SETTINGS", "SYSTEM_QUICK_SETTINGS", "ACCESSIBILITY_BUTTON",
          "ACCESSIBILITY_BUTTON_CHOOSER", "INCREASE_VOLUME", "DECREASE_VOLUME",
          "INCREASE_MEDIA_VOLUME", "DECREASE_MEDIA_VOLUME", "DICTATE", "SWITCH_KEYBOARD",
          "PREVIOUS_KEYBOARD", "VOICE_COMMANDS", "DICTATE_OR_MEDIA_CONTROL", "TOGGLE_MAGNIFICATION",
          "TOGGLE_BRAILLE_DISPLAY", "ENABLE_PASS_THROUGH", "TOGGLE_DIRECT_TOUCH_APP", "AI_AGENT",
          "TOGGLE_EXPLORE_BY_TOUCH", "TOGGLE_KEEP_SCREEN_ON", "TOGGLE_DO_NOT_DISTURB",
        )
        .associateWith { SYSTEM } +
        listOf(
            "COPY", "CUT", "PASTE", "ADD_TO_CLIPBOARD", "COPY_LAST_SPOKEN_UTTERANCE",
            "ADD_LAST_SPOKEN_PHRASE_TO_CLIPBOARD",
            "SELECT_LAST_SPOKEN_PHRASE_WORD_BY_WORD", "COPY_TEXT_FROM_SCREEN", "CONTINUOUS_COPY",
            "COPY_SCREEN_TREE", "COPY_ITEM_DETAILS", "CLIPBOARD_HISTORY", "SPEECH_HISTORY",
            "COPY_TO_START_OF_DOCUMENT", "COPY_TO_END_OF_DOCUMENT",
          )
          .associateWith { CLIPBOARD }

    private val SOUNDS: Map<String, Int> =
      mapOf(
        "focus" to R.raw.focus,
        "actionable" to R.raw.focus_actionable,
        "click" to R.raw.tick,
        "longClick" to R.raw.long_clicked,
        "scroll" to R.raw.scroll_tone,
        "listEnter" to R.raw.chime_up,
        "listExit" to R.raw.chime_down,
        "end" to R.raw.complete,
        "enter" to R.raw.view_entered,
        "typo" to R.raw.typo,
        "beep" to R.raw.volume_beep,
      )

    @SuppressLint("InlinedApi")
    private val GLOBAL_ACTIONS: Map<String, Int> =
      mapOf(
        "back" to AccessibilityService.GLOBAL_ACTION_BACK,
        "home" to AccessibilityService.GLOBAL_ACTION_HOME,
        "recents" to AccessibilityService.GLOBAL_ACTION_RECENTS,
        "notifications" to AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS,
        "quickSettings" to AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS,
        "powerDialog" to AccessibilityService.GLOBAL_ACTION_POWER_DIALOG,
        "lockScreen" to AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN,
        "takeScreenshot" to AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT,
        "allApps" to AccessibilityService.GLOBAL_ACTION_ACCESSIBILITY_ALL_APPS,
      )

    fun handlerName(hook: String): String = "on" + hook.replaceFirstChar { it.uppercase() }
  }
}
