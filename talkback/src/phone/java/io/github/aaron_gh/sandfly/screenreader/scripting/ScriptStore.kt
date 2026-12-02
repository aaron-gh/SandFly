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

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.util.Base64
import androidx.core.content.edit
import com.google.android.accessibility.talkback.backup.SettingsBackup
import com.google.android.libraries.accessibility.utils.log.LogUtils
import java.io.File
import java.io.IOException
import java.util.Locale
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

data class InstalledScript(
  val manifest: ScriptManifest,
  val enabled: Boolean,
  val granted: Set<ScriptPermission>,
  val revision: Long,
  val language: String = "",
  /** Where the script was installed from, as [ScriptUpdater.originOf] gives it, or empty. */
  val origin: String = "",
  /**
   * Whether the user turned on Keep running with the screen off. It applies only while the
   * manifest has keepLoaded.
   */
  val keepRunning: Boolean = false,
) {
  val id: String
    get() = manifest.id

  fun has(permission: ScriptPermission): Boolean = permission in granted
}

class ScriptStore private constructor(private val context: Context) {

  interface Listener {
    fun onScriptsChanged() {}

    fun onSettingChanged(id: String, key: String) {}

    fun onButtonPressed(id: String, key: String) {}
  }

  private val index: SharedPreferences =
    context.getSharedPreferences(INDEX_PREFS, Context.MODE_PRIVATE)
  private val listeners = mutableListOf<Listener>()
  private val mainHandler = Handler(Looper.getMainLooper())
  private var scripts: List<InstalledScript> = load()
  private var translated: Pair<String, List<InstalledScript>>? = null

  @Synchronized
  fun all(): List<InstalledScript> {
    val locale = ScriptTranslations.languageOf(context)
    val tag = locale.toLanguageTag()
    translated?.takeIf { it.first == tag }?.let { return it.second }
    return scripts.map { translate(it, locale) }.also { translated = tag to it }
  }

  @Synchronized fun find(id: String): InstalledScript? = all().firstOrNull { it.id == id }

  /** Whether a script that is turned on is loaded without waiting for a command. */
  @Synchronized fun anyAlwaysLoaded(): Boolean = scripts.any { it.enabled && !it.manifest.onDemand }

  /** Whether any script stays loaded while the screen is off. */
  @Synchronized fun anyKeptWithScreenOff(): Boolean = scripts.any(ScriptLoading::keptWithScreenOff)

  /** Whether the enabled script command saved as [value] has `overKeyboard`. */
  fun runsOverKeyboard(value: String): Boolean = runsOverKeyboard(all(), value)

  /** Returns the turned on onDemand script with the command saved as [value], or null. */
  fun onDemandScriptOf(value: String): InstalledScript? =
    all().firstOrNull { script ->
      script.enabled &&
        script.manifest.onDemand &&
        script.manifest.commands.any { ScriptCommands.valueOf(script.id, it.id) == value }
    }

  /** Turns every script off without changing which ones are switched on. */
  var allOff: Boolean
    get() = index.getBoolean(KEY_ALL_OFF, false)
    set(value) {
      if (value == allOff) return
      index.edit { putBoolean(KEY_ALL_OFF, value) }
      notify { it.onScriptsChanged() }
    }

  fun translations(id: String): ScriptTranslations =
    ScriptTranslations.load(ScriptTranslations.languageOf(context)) { readFile(id, it) }

  fun addListener(listener: Listener) = synchronized(listeners) { listeners.add(listener) }

  fun removeListener(listener: Listener) = synchronized(listeners) { listeners.remove(listener) }

  /**
   * Installs [pkg], or replaces the installed script with its id. [origin] is where it came from;
   * null keeps what the installed script has.
   */
  @Synchronized
  @Throws(IOException::class)
  fun install(
    pkg: ScriptPackage,
    granted: Set<ScriptPermission>,
    enabled: Boolean = true,
    origin: String? = null,
  ) {
    val id = pkg.manifest.id
    placeCode(id, pkg.files)
    dropOptionsOfNonLists(id, pkg.manifest)
    updateScripts { list ->
      val existing = list.firstOrNull { it.id == id }
      val installed =
        InstalledScript(
          pkg.manifest,
          existing?.enabled ?: enabled,
          granted intersect pkg.manifest.permissions,
          System.currentTimeMillis(),
          origin = origin ?: existing?.origin.orEmpty(),
          keepRunning = existing?.keepRunning ?: false,
        )
      if (existing == null) list + installed else list.map { if (it.id == id) installed else it }
    }
  }

  /**
   * Removes the options that the script [id] set for settings that [manifest] doesn't have as
   * lists, so that they don't come back when a later version makes the setting a list again.
   */
  private fun dropOptionsOfNonLists(id: String, manifest: ScriptManifest) {
    val lists = manifest.settings.filter { it.type == ScriptSetting.Type.LIST }.map { it.key }
    val prefs = dataPrefs(id)
    val stale =
      prefs.all.keys.filter { it.startsWith(OPTIONS) && it.removePrefix(OPTIONS) !in lists }
    if (stale.isNotEmpty()) prefs.edit { stale.forEach { remove(it) } }
  }

  /** Writes [files] as the code of the script [id], replacing its code. */
  @Throws(IOException::class)
  private fun placeCode(id: String, files: Map<String, ByteArray>) {
    val staging = File(scriptsDir(), ".$id.new").apply { deleteRecursively() }
    for ((path, bytes) in files) {
      val file = File(staging, path).insideOf(staging) ?: throw IOException("Bad path $path")
      file.parentFile?.mkdirs()
      file.writeBytes(bytes)
    }
    // The old code is moved aside until the new code is in place, so a failed install leaves the
    // script as it was rather than listed with no code.
    val code = codeDir(id)
    val old = File(scriptsDir(), ".$id.old").apply { deleteRecursively() }
    val replaces = code.exists()
    if (replaces && !code.renameTo(old)) {
      staging.deleteRecursively()
      throw IOException("Could not replace $id")
    }
    if (!staging.renameTo(code)) {
      if (replaces) old.renameTo(code)
      staging.deleteRecursively()
      throw IOException("Could not install $id")
    }
    old.deleteRecursively()
  }

  /** The files of each installed script, by script ID and by path, for Export settings. */
  @Synchronized
  @Throws(IOException::class)
  fun codeFiles(): Map<String, Map<String, ByteArray>> =
    scripts
      .associate { script -> script.id to codeFilesOf(script.id) }
      .filterValues { it.isNotEmpty() }

  /** The files of the script [id] by path, or none when it has no code. */
  @Synchronized
  @Throws(IOException::class)
  fun codeFilesOf(id: String): Map<String, ByteArray> {
    val code = codeDir(id)
    return code.walkTopDown().filter { it.isFile }.associate { file ->
      file.relativeTo(code).invariantSeparatorsPath to file.readBytes()
    }
  }

  /**
   * Writes [files] as the code of the script [id], replacing its code, without changing the list
   * of scripts: Import settings sets the list, and then [reload] reads it.
   */
  @Synchronized
  @Throws(IOException::class)
  fun restoreCode(id: String, files: Map<String, ByteArray>) = placeCode(id, files)

  /**
   * The scripts for Settings sync, by key: "index/<key>" for the list of scripts, "data/<id>/<key>"
   * for a script's settings and bindings, and "code/<id>/<path>" for its files. What a script keeps
   * in its storage stays on the phone.
   */
  @Synchronized
  @Throws(IOException::class)
  fun syncValues(): Map<String, JSONObject> {
    val values = LinkedHashMap<String, JSONObject>()
    for ((key, value) in index.all.toSortedMap()) {
      SettingsBackup.encode(value)?.let { values[SYNC_INDEX + key] = it }
    }
    for (script in scripts) {
      for ((key, value) in dataPrefs(script.id).all.toSortedMap()) {
        if (key.startsWith(STORAGE)) continue
        SettingsBackup.encode(value)?.let { values["$SYNC_DATA${script.id}/$key"] = it }
      }
      for ((path, bytes) in codeFilesOf(script.id).toSortedMap()) {
        values["$SYNC_CODE${script.id}/$path"] =
          JSONObject()
            .put("type", SYNC_FILE)
            .put("value", Base64.encodeToString(bytes, Base64.NO_WRAP))
      }
    }
    return values
  }

  /**
   * Sets each of [changes], keyed as [syncValues] keys them, and removes those that are null.
   * Scripts that are no longer listed lose their code and settings, as when removed.
   */
  @Throws(IOException::class)
  fun applySync(changes: Map<String, JSONObject?>) {
    synchronized(this) {
      val before = scripts.map { it.id }.toSet()
      val indexChanges = LinkedHashMap<String, Any?>()
      val dataChanges = LinkedHashMap<String, MutableMap<String, Any?>>()
      val codeChanges = LinkedHashMap<String, MutableMap<String, ByteArray?>>()
      for ((key, json) in changes) {
        if (key.startsWith(SYNC_INDEX)) {
          val value = if (json == null) null else SettingsBackup.decode(json) ?: continue
          indexChanges[key.removePrefix(SYNC_INDEX)] = value
          continue
        }
        val isData = key.startsWith(SYNC_DATA)
        if (!isData && !key.startsWith(SYNC_CODE)) continue
        val rest = key.substringAfter('/')
        val id = rest.substringBefore('/')
        val sub = rest.substringAfter('/', "")
        if (!SYNC_ID.matches(id) || sub.isEmpty()) continue
        if (isData) {
          if (sub.startsWith(STORAGE)) continue
          val value = if (json == null) null else SettingsBackup.decode(json) ?: continue
          dataChanges.getOrPut(id) { LinkedHashMap() }[sub] = value
        } else {
          val bytes =
            if (json == null) {
              null
            } else {
              if (json.optString("type") != SYNC_FILE) continue
              try {
                Base64.decode(json.optString("value"), Base64.NO_WRAP)
              } catch (e: IllegalArgumentException) {
                continue
              }
            }
          codeChanges.getOrPut(id) { LinkedHashMap() }[sub] = bytes
        }
      }
      // The code goes first, so that the list never names a script without it. Code that this
      // version can't take, or none, leaves the script as it was: its code is kept, and it is
      // listed as before or not at all.
      val kept = mutableSetOf<String>()
      for ((id, files) in codeChanges) {
        val code = codeFilesOf(id).toMutableMap()
        for ((path, bytes) in files) if (bytes == null) code.remove(path) else code[path] = bytes
        if (code.isNotEmpty() && ScriptHostFactory.isScript(id, code)) placeCode(id, code)
        else kept += id
      }
      for ((id, values) in dataChanges) {
        if (id !in kept && hasCode(id)) dataPrefs(id).edit(commit = true) { putAll(values) }
      }
      (indexChanges[KEY_INDEX] as? String)?.let { list ->
        indexChanges[KEY_INDEX] = listWithCode(list, index.getString(KEY_INDEX, null), kept)
      }
      if (indexChanges.isNotEmpty()) index.edit(commit = true) { putAll(indexChanges) }
      scripts = load()
      translated = null
      for (id in before - scripts.map { it.id }.toSet()) {
        codeDir(id).deleteRecursively()
        context.deleteSharedPreferences(dataPrefsName(id))
      }
    }
    notify { it.onScriptsChanged() }
  }

  private fun hasCode(id: String) = File(codeDir(id), ScriptPackage.MAIN).isFile

  /**
   * The list of scripts [list] from Settings sync, with each script that has no code here, or
   * whose code is in [kept], as in [old], the list before, or left out.
   */
  private fun listWithCode(list: String, old: String?, kept: Set<String>): String {
    val entries =
      try {
        JSONArray(list)
      } catch (e: JSONException) {
        return list
      }
    val before =
      try {
        JSONArray(old ?: "[]").items().filterIsInstance<JSONObject>().associateBy(::entryId)
      } catch (e: JSONException) {
        emptyMap()
      }
    val result = JSONArray()
    for (entry in entries.items()) {
      val id = (entry as? JSONObject)?.let(::entryId)
      when {
        id == null -> result.put(entry)
        id !in kept && hasCode(id) -> result.put(entry)
        hasCode(id) -> before[id]?.let { result.put(it) }
      }
    }
    return result.toString()
  }

  /** The script ID of an entry of the list of scripts, or null when its manifest can't be read. */
  private fun entryId(entry: JSONObject): String? =
    try {
      ScriptManifest.parse(entry.getString("manifest"), strict = false).id
    } catch (e: ManifestException) {
      null
    } catch (e: JSONException) {
      null
    }

  private fun SharedPreferences.Editor.putAll(values: Map<String, Any?>) {
    for ((key, value) in values) {
      @Suppress("UNCHECKED_CAST")
      when (value) {
        null -> remove(key)
        is Boolean -> putBoolean(key, value)
        is Int -> putInt(key, value)
        is Long -> putLong(key, value)
        is Float -> putFloat(key, value)
        is String -> putString(key, value)
        is Set<*> -> putStringSet(key, value as Set<String>)
      }
    }
  }

  /** Reads the list of scripts again, after Import settings replaced it. */
  fun reload() {
    synchronized(this) {
      scripts = load()
      translated = null
    }
    notify { it.onScriptsChanged() }
  }

  /**
   * Replaces the installed script with [pkg], keeping its permissions and switch, unless the script
   * was removed meanwhile. Returns whether it was installed.
   */
  @Synchronized
  @Throws(IOException::class)
  fun update(pkg: ScriptPackage, origin: String): Boolean {
    val existing = find(pkg.manifest.id) ?: return false
    install(pkg, existing.granted, existing.enabled, origin)
    return true
  }

  @Synchronized
  fun remove(id: String) {
    updateScripts { list -> list.filterNot { it.id == id } }
    codeDir(id).deleteRecursively()
    dataPrefs(id).edit { clear() }
    context.deleteSharedPreferences(dataPrefsName(id))
  }

  fun setEnabled(id: String, enabled: Boolean) = update(id) { it.copy(enabled = enabled) }

  fun setOrigin(id: String, origin: String) = update(id) { it.copy(origin = origin) }

  fun setKeepRunning(id: String, on: Boolean) = update(id) { it.copy(keepRunning = on) }

  fun setGranted(id: String, permission: ScriptPermission, granted: Boolean) =
    update(id) { script ->
      script.copy(
        granted = if (granted) script.granted + permission else script.granted - permission
      )
    }

  fun move(id: String, delta: Int) = updateScripts { list ->
    val from = list.indexOfFirst { it.id == id }
    if (from < 0) list
    else list.toMutableList().apply { add((from + delta).coerceIn(indices), removeAt(from)) }
  }

  fun file(id: String, path: String): File? =
    File(codeDir(id), path).insideOf(codeDir(id))?.takeIf { it.isFile }

  fun readFile(id: String, path: String): ByteArray? =
    file(id, path)?.let { runCatching { it.readBytes() }.getOrNull() }

  fun storageGet(id: String, key: String): String? = dataPrefs(id).getString(STORAGE + key, null)

  fun storageSet(id: String, key: String, json: String?): Boolean {
    val prefs = dataPrefs(id)
    if (json != null) {
      val used =
        prefs.entriesWith(STORAGE).entries.filter { it.key != key }.sumOf {
          it.key.length + it.value.toString().length
        }
      if (used + key.length + json.length > MAX_STORAGE_CHARS) return false
    }
    prefs.edit { if (json == null) remove(STORAGE + key) else putString(STORAGE + key, json) }
    return true
  }

  fun storageKeys(id: String): List<String> = dataPrefs(id).entriesWith(STORAGE).keys.toList()

  fun storageClear(id: String) {
    val prefs = dataPrefs(id)
    prefs.edit { prefs.entriesWith(STORAGE).keys.forEach { remove(STORAGE + it) } }
  }

  fun settingJson(script: InstalledScript, key: String): String? =
    script.manifest.settings
      .firstOrNull { it.key == key && it.type.hasValue }
      ?.let { dataPrefs(script.id).getString(SETTING + key, null) ?: it.defaultJson }

  fun settingsJson(script: InstalledScript): JSONObject =
    JSONObject().apply {
      script.manifest.settings
        .filter { it.type.hasValue }
        .forEach { put(it.key, parseJson(settingJson(script, it.key))) }
    }

  fun setSetting(id: String, key: String, json: String) {
    dataPrefs(id).edit { putString(SETTING + key, json) }
    notify { it.onSettingChanged(id, key) }
  }

  fun pressButton(id: String, key: String) = notify { it.onButtonPressed(id, key) }

  /**
   * The options of [setting], as the script last set them, or the manifest's. Scripts set options
   * only for a list, so options kept from a version in which the setting was a list don't apply
   * once it is another type, such as a command setting. [install] removes them then.
   */
  fun settingOptions(script: InstalledScript, setting: ScriptSetting): List<Pair<String, String>> =
    if (setting.type != ScriptSetting.Type.LIST) {
      setting.options
    } else {
      dataPrefs(script.id).getString(OPTIONS + setting.key, null)?.let { JSONArray(it).options() }
        ?: setting.options
    }

  /** The title of [setting], as the script last set it, or the manifest's. */
  fun settingTitle(script: InstalledScript, setting: ScriptSetting): String =
    dataPrefs(script.id).getString(TITLE + setting.key, null) ?: setting.title

  /** The summary of [setting], as the script last set it, or the manifest's. */
  fun settingSummary(script: InstalledScript, setting: ScriptSetting): String? =
    if (dataPrefs(script.id).contains(SUMMARY + setting.key)) {
      dataPrefs(script.id).getString(SUMMARY + setting.key, null)
    } else {
      setting.summary
    }

  /** Sets the title of setting [key], or goes back to the manifest's for null. */
  fun setSettingTitle(id: String, key: String, title: String?) =
    changeData(id) { if (title == null) remove(TITLE + key) else putString(TITLE + key, title) }

  /** Sets the summary of setting [key], or goes back to the manifest's for null. */
  fun setSettingSummary(id: String, key: String, summary: String?) =
    changeData(id) {
      if (summary == null) remove(SUMMARY + key) else putString(SUMMARY + key, summary)
    }

  fun setSettingOptions(id: String, key: String, options: List<Pair<String, String>>) {
    val json =
      JSONArray(options.map { (value, label) -> jsonObject("value" to value, "label" to label) })
    changeData(id) { putString(OPTIONS + key, json.toString()) }
  }

  fun bindingsOf(id: String, command: ScriptCommand): List<CommandBinding> {
    val removed = keys(id, REMOVED + command.id)
    val added = keys(id, BINDINGS + command.id).mapNotNull(CommandBinding::fromKey)
    return (command.bindings.filterNot { it.key in removed } + added).distinctBy { it.key }
  }

  fun setBinding(id: String, command: ScriptCommand, binding: CommandBinding, present: Boolean) {
    if (present) dataPrefs(id).edit { remove(bindingKey(command.id, binding)) }
    val default = command.isDefault(binding)
    val list = if (default) REMOVED else BINDINGS
    editKeys(id, list + command.id) {
      if (present != default) it + binding.key else it - binding.key
    }
  }

  fun isBindingOn(id: String, command: String, binding: CommandBinding): Boolean =
    !dataPrefs(id).getBoolean(bindingKey(command, binding), false)

  fun setBindingOn(id: String, command: String, binding: CommandBinding, on: Boolean) =
    changeData(id) { putBoolean(bindingKey(command, binding), !on) }

  fun hasChangedDefaults(id: String, command: ScriptCommand): Boolean =
    keys(id, REMOVED + command.id).isNotEmpty() ||
      command.bindings.any { !isBindingOn(id, command.id, it) }

  fun restoreDefaults(id: String, command: ScriptCommand) = changeData(id) {
    remove(REMOVED + command.id)
    command.bindings.forEach { remove(bindingKey(command.id, it)) }
  }

  /** The example script that comes with Backtalk, for the Scripts screen to offer. */
  @Throws(IOException::class)
  fun exampleBytes(): ByteArray = context.assets.open(EXAMPLE_ASSET).use { it.readBytes() }

  private fun keys(id: String, key: String): List<String> =
    dataPrefs(id).getString(key, null)?.let { JSONArray(it).strings() }.orEmpty()

  private fun editKeys(id: String, key: String, change: (List<String>) -> List<String>) {
    val json = JSONArray(change(keys(id, key)).distinct())
    changeData(id) { putString(key, json.toString()) }
  }

  private fun changeData(id: String, change: SharedPreferences.Editor.() -> Unit) {
    dataPrefs(id).edit(action = change)
    notify { it.onScriptsChanged() }
  }

  private fun update(id: String, change: (InstalledScript) -> InstalledScript) =
    updateScripts { list -> list.map { if (it.id == id) change(it) else it } }

  private fun translate(script: InstalledScript, locale: Locale): InstalledScript {
    val translations = ScriptTranslations.load(locale) { readFile(script.id, it) }
    return script.copy(
      manifest = script.manifest.translated(translations::text),
      language = translations.language,
    )
  }

  private fun updateScripts(change: (List<InstalledScript>) -> List<InstalledScript>) {
    synchronized(this) {
      scripts = change(scripts)
      translated = null
      save()
    }
    notify { it.onScriptsChanged() }
  }

  private fun notify(event: (Listener) -> Unit) {
    val copy = synchronized(listeners) { listeners.toList() }
    mainHandler.post { copy.forEach(event) }
  }

  private fun bindingKey(command: String, binding: CommandBinding) =
    "$BINDING_OFF$command/${binding.key}"

  private fun dataPrefsName(id: String) = "backtalk_script_$id"

  private fun dataPrefs(id: String): SharedPreferences =
    context.getSharedPreferences(dataPrefsName(id), Context.MODE_PRIVATE)

  private fun scriptsDir(): File = File(context.filesDir, "scripts").apply { mkdirs() }

  private fun codeDir(id: String): File = File(scriptsDir(), id)

  private fun load(): List<InstalledScript> =
    try {
      JSONArray(index.getString(KEY_INDEX, null) ?: "[]").items().filterIsInstance<JSONObject>()
        .mapNotNull { entry ->
          try {
            InstalledScript(
              ScriptManifest.parse(entry.getString("manifest"), strict = false),
              entry.optBoolean("enabled", false),
              entry.optJSONArray("granted").strings().mapNotNull(ScriptPermission::fromKey).toSet(),
              entry.optLong("revision", 0L),
              origin = entry.optString("origin"),
              keepRunning = entry.optBoolean("keepRunning", false),
            )
          } catch (e: ManifestException) {
            LogUtils.e(TAG, "Dropping a script whose manifest no longer parses: %s", e.message)
            null
          }
        }
    } catch (e: JSONException) {
      LogUtils.e(TAG, "The script list is damaged: %s", e)
      emptyList()
    }

  private fun save() {
    val array =
      JSONArray(
        scripts.map {
          jsonObject(
            "manifest" to it.manifest.json,
            "enabled" to it.enabled,
            "granted" to JSONArray(it.granted.map(ScriptPermission::key)),
            "revision" to it.revision,
            "origin" to it.origin,
            "keepRunning" to it.keepRunning,
          )
        }
      )
    index.edit { putString(KEY_INDEX, array.toString()) }
  }

  companion object {
    private const val TAG = "ScriptStore"

    /** Whether a turned on script of [scripts] has the command saved as [value], with `overKeyboard`. */
    fun runsOverKeyboard(scripts: List<InstalledScript>, value: String): Boolean =
      scripts.any { script ->
        script.enabled &&
          script.manifest.commands.any {
            it.overKeyboard && ScriptCommands.valueOf(script.id, it.id) == value
          }
      }
    private const val INDEX_PREFS = "backtalk_scripts"
    private const val SYNC_INDEX = "index/"
    private const val SYNC_DATA = "data/"
    private const val SYNC_CODE = "code/"
    private const val SYNC_FILE = "file"
    // A script ID, as manifests allow them.
    private val SYNC_ID = Regex("^[a-z0-9][a-z0-9._-]{0,63}$")
    private const val KEY_INDEX = "index"
    private const val KEY_ALL_OFF = "all_off"
    const val EXAMPLE_ID = "example-plugin"
    private const val EXAMPLE_ASSET = "scripting/example-plugin.lua"
    private const val STORAGE = "storage/"
    private const val SETTING = "setting/"
    private const val BINDING_OFF = "off/"
    private const val BINDINGS = "bindings/"
    private const val REMOVED = "removed/"
    private const val OPTIONS = "options/"
    private const val TITLE = "title/"
    private const val SUMMARY = "summary/"
    private const val MAX_STORAGE_CHARS = 512 * 1024

    @Volatile private var instance: ScriptStore? = null

    @JvmStatic
    fun get(context: Context): ScriptStore =
      instance
        ?: synchronized(this) {
          instance ?: ScriptStore(context.applicationContext).also { instance = it }
        }

    private fun File.insideOf(dir: File): File? =
      takeIf { canonicalPath.startsWith(dir.canonicalPath + File.separator) }

    private fun SharedPreferences.entriesWith(prefix: String): Map<String, Any?> =
      all.filterKeys { it.startsWith(prefix) }.mapKeys { it.key.removePrefix(prefix) }
  }
}
