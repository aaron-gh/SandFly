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

package com.google.android.accessibility.talkback.soundthemes

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Where installed sound themes came from, for updates: a theme source and file, or the SandFly
 * directory, as ScriptUpdater keeps it for scripts. [Origin.tag] is what the source last listed for
 * the file, such as a Git blob ID, so that a theme is downloaded only when its file changed. Also
 * the newer versions that wait for the user.
 */
object SoundThemeOrigins {
  data class Origin(val origin: String, val tag: String?)

  /** A newer version of the installed theme [id], to install from [url]. */
  data class Available(
    val id: String,
    val name: String,
    val version: String,
    val origin: String,
    val url: String,
    val tag: String?,
  )

  /** Not in settings files or sync: it describes what this phone installed. */
  const val PREFS = "sound_theme_updates"
  private const val KEY_ORIGINS = "origins"
  private const val KEY_AVAILABLE = "available"
  private const val KEY_AUTO = "auto"
  private const val KEY_LAST_CHECK = "last_check"

  private fun prefs(context: Context) =
    context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

  @Synchronized
  fun all(context: Context): Map<String, Origin> {
    val json = readObject(prefs(context).getString(KEY_ORIGINS, null))
    return json.keys().asSequence().mapNotNull { id ->
      json.optJSONObject(id)?.let { o ->
        o.optString("origin").takeIf { it.isNotEmpty() }?.let {
          id to Origin(it, o.optString("tag").ifEmpty { null })
        }
      }
    }.toMap()
  }

  fun get(context: Context, id: String): Origin? = all(context)[id]

  /** Keeps where the theme [id] came from, or forgets it when [origin] is null. */
  @Synchronized
  fun set(context: Context, id: String, origin: String?, tag: String? = null) {
    val json = readObject(prefs(context).getString(KEY_ORIGINS, null))
    if (origin == null) json.remove(id)
    else json.put(id, JSONObject().put("origin", origin).apply { tag?.let { put("tag", it) } })
    prefs(context).edit { putString(KEY_ORIGINS, json.toString()) }
    if (origin == null || tag != null) saveAvailable(context, available(context).filter { it.id != id })
  }

  @Synchronized
  fun remove(context: Context, id: String) = set(context, id, null)

  fun isAutomatic(context: Context): Boolean = prefs(context).getBoolean(KEY_AUTO, true)

  fun setAutomatic(context: Context, on: Boolean) = prefs(context).edit { putBoolean(KEY_AUTO, on) }

  fun lastCheck(context: Context): Long = prefs(context).getLong(KEY_LAST_CHECK, 0L)

  fun setLastCheck(context: Context, time: Long) = prefs(context).edit { putLong(KEY_LAST_CHECK, time) }

  @Synchronized
  fun available(context: Context): List<Available> {
    val array =
      try {
        JSONArray(prefs(context).getString(KEY_AVAILABLE, null) ?: "[]")
      } catch (e: JSONException) {
        JSONArray()
      }
    return (0 until array.length()).mapNotNull { i ->
      array.optJSONObject(i)?.let {
        Available(
          it.optString("id"),
          it.optString("name"),
          it.optString("version"),
          it.optString("origin"),
          it.optString("url"),
          it.optString("tag").ifEmpty { null },
        )
      }
    }
  }

  @Synchronized
  fun saveAvailable(context: Context, available: List<Available>) =
    prefs(context).edit {
      putString(
        KEY_AVAILABLE,
        JSONArray(
            available.map {
              JSONObject()
                .put("id", it.id)
                .put("name", it.name)
                .put("version", it.version)
                .put("origin", it.origin)
                .put("url", it.url)
                .apply { it.tag?.let { tag -> put("tag", tag) } }
            }
          )
          .toString(),
      )
    }

  private fun readObject(text: String?): JSONObject =
    try {
      JSONObject(text ?: "{}")
    } catch (e: JSONException) {
      JSONObject()
    }
}
