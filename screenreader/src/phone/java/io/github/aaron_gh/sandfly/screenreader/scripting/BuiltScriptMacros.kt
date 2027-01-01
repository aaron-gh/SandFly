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

import android.app.Application
import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.macros.Macros
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.io.IOException
import org.json.JSONArray
import org.json.JSONObject

/**
 * The steps of the commands and triggers of scripts made in the script builder, as macros, so
 * that the macro editor edits them. Their ids are script:, the script's id, the list they are in
 * (commands or triggers) and their own id, separated by colons.
 */
object BuiltScriptMacros : Macros.ExternalMacros {
  private data class Place(val scriptId: String, val list: String, val entryId: String)

  fun idOf(scriptId: String, list: String, entryId: String): String =
    "${Macros.EXTERNAL_PREFIX}$scriptId:$list:$entryId"

  private fun placeOf(id: String): Place? {
    val parts = id.removePrefix(Macros.EXTERNAL_PREFIX).split(':')
    if (parts.size != 3 || parts[1] !in LISTS) return null
    return Place(parts[0], parts[1], parts[2])
  }

  private val context: Context?
    get() = appContext ?: currentApplication()

  @Volatile private var appContext: Context? = null

  fun init(context: Context) {
    appContext = context.applicationContext
  }

  @Suppress("PrivateApi")
  private fun currentApplication(): Context? =
    try {
      Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null) as? Application
    } catch (e: ReflectiveOperationException) {
      null
    }

  private fun entry(draft: JSONObject, place: Place): JSONObject? =
    draft.optJSONArray(place.list)?.let { list ->
      (0 until list.length()).mapNotNull(list::optJSONObject).firstOrNull { it.optString("id") == place.entryId }
    }

  override fun find(id: String): Macros.Macro? {
    val place = placeOf(id) ?: return null
    val context = context ?: return null
    val draft = ScriptBuilder.draft(ScriptStore.get(context), place.scriptId) ?: return null
    val entry = entry(draft, place) ?: return null
    val macro = macroOf(entry) ?: Macros.Macro(id, "", emptyList())
    val name = if (place.list == COMMANDS) entry.optString("title") else ScriptBuilder.triggerText(context, entry)
    return macro.copy(id = id, name = name)
  }

  override fun update(macro: Macros.Macro) {
    val place = placeOf(macro.id) ?: return
    val context = context ?: return
    val draft = ScriptBuilder.draft(ScriptStore.get(context), place.scriptId) ?: return
    val entry = entry(draft, place) ?: return
    entry.put("macro", JSONObject(macroJson(macro.copy(id = place.entryId))))
    if (place.list == COMMANDS && macro.name.isNotBlank()) entry.put("title", macro.name)
    save(context, draft)
  }

  override fun canRename(id: String): Boolean = placeOf(id)?.list == COMMANDS

  /** Whether the script that has the macro [id] has the passwords permission. */
  override fun maySeePasswords(id: String): Boolean {
    val place = placeOf(id) ?: return false
    val context = context ?: return false
    return ScriptStore.get(context).find(place.scriptId)?.has(ScriptPermission.PASSWORDS) == true
  }

  override fun assignScreen(id: String): Pair<String, android.os.Bundle>? {
    val place = placeOf(id)?.takeIf { it.list == COMMANDS } ?: return null
    return ScriptCommandFragment::class.java.name to
      android.os.Bundle().apply {
        putString(ScriptScreenFragment.ARG_ID, place.scriptId)
        putString(ScriptCommandFragment.ARG_COMMAND, place.entryId)
      }
  }

  override fun delete(id: String) {
    val place = placeOf(id) ?: return
    val context = context ?: return
    val draft = ScriptBuilder.draft(ScriptStore.get(context), place.scriptId) ?: return
    val list = draft.optJSONArray(place.list) ?: return
    val index = (0 until list.length()).firstOrNull { list.optJSONObject(it)?.optString("id") == place.entryId } ?: return
    list.remove(index)
    // A script run on demand needs a command. Without its last one, a script that has nothing else
    // to run is an ordinary script; one with triggers or code stays as it was, as save refuses it.
    if (place.list == COMMANDS && list.length() == 0 && doesNothingElse(draft)) {
      draft.remove("onDemand")
    }
    save(context, draft)
  }

  private fun doesNothingElse(draft: JSONObject): Boolean =
    (draft.optJSONArray(TRIGGERS)?.length() ?: 0) == 0 && draft.optString("code").isBlank()

  private fun save(context: Context, draft: JSONObject) {
    try {
      ScriptBuilder.save(context, draft)
    } catch (e: IOException) {
      // The draft stays as it was; the editor shows the macro as saved before.
      LogUtils.w(TAG, "Built script not saved: %s", e.message)
    } catch (e: IllegalArgumentException) {
      // A manifest SandFly refuses, such as a ManifestException for a change that made the draft
      // invalid. The script stays as it was, and SandFly keeps running.
      LogUtils.w(TAG, "Built script not saved: %s", e.message)
    } catch (e: ScriptApiException) {
      LogUtils.w(TAG, "Built script not saved: %s", e.message)
    }
  }

  /** The macro of a command or trigger of a draft, or null when it has no steps yet. */
  fun macroOf(entry: JSONObject): Macros.Macro? =
    entry.optJSONObject("macro")?.let { Macros.macroFromJson(JSONArray().put(it).toString()) }

  /** [macro] as the JSON object a draft keeps, and a macro file holds in a list. */
  fun macroJson(macro: Macros.Macro): String = JSONArray(Macros.macroToJson(macro)).getJSONObject(0).toString()

  private const val TAG = "BuiltScriptMacros"
  const val COMMANDS = "commands"
  const val TRIGGERS = "triggers"
  private val LISTS = setOf(COMMANDS, TRIGGERS)
}
