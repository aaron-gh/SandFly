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

package io.github.aaron_gh.sandfly.screenreader.appwidgets

import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * A widget added in App widgets: its [id] with SandFly's widget host, its [provider], the [name]
 * its commands and the status readout use, and whether the status readout reads it.
 */
data class SavedWidget(
  val id: Int,
  val provider: ComponentName,
  val name: String,
  val inStatus: Boolean = true,
)

/**
 * The widgets added in App widgets, in the order they were added. They are kept in a file of their
 * own, which settings files and profiles leave out: widget ids belong to this phone.
 */
object AppWidgetStore {
  private const val TAG = "AppWidgetStore"

  /** The preferences file. [io.github.aaron_gh.sandfly.screenreader.backup.SettingsBackup] skips it. */
  const val FILE = "app_widgets"

  private const val KEY_WIDGETS = "widgets"

  /** The id allocated by an add that hasn't finished, which [sync] must not delete. */
  private const val KEY_PENDING = "pending_id"

  /** The most widgets that can be added. */
  const val MAX_WIDGETS = 20

  /** The longest name kept. */
  const val MAX_NAME = 100

  private fun prefs(context: Context): SharedPreferences =
    SharedPreferencesUtils.getSharedPreferences(context, FILE)

  @JvmStatic fun read(context: Context): List<SavedWidget> = parse(prefs(context).getString(KEY_WIDGETS, null))

  @JvmStatic fun find(context: Context, id: Int): SavedWidget? = read(context).firstOrNull { it.id == id }

  /** The widgets that the App widgets item of the status readout reads. */
  @JvmStatic fun inStatus(context: Context): List<SavedWidget> = read(context).filter { it.inStatus }

  private fun write(context: Context, widgets: List<SavedWidget>) {
    prefs(context).edit().putString(KEY_WIDGETS, format(widgets)).apply()
  }

  /** Adds [widget] with a name no other widget has. Returns false when [MAX_WIDGETS] are added. */
  fun add(context: Context, widget: SavedWidget): Boolean {
    val widgets = read(context)
    if (widgets.size >= MAX_WIDGETS) return false
    val name = uniqueName(widgets.map { it.name }, widget.name)
    write(context, widgets.filter { it.id != widget.id } + widget.copy(name = name))
    return true
  }

  fun rename(context: Context, id: Int, name: String) {
    val widgets = read(context)
    val others = widgets.filter { it.id != id }.map { it.name }
    val clean = clean(name) ?: return
    write(context, widgets.map { if (it.id == id) it.copy(name = uniqueName(others, clean)) else it })
  }

  fun setInStatus(context: Context, id: Int, inStatus: Boolean) {
    write(context, read(context).map { if (it.id == id) it.copy(inStatus = inStatus) else it })
  }

  /** Takes [id] out of the list. The caller deletes the widget from the host. */
  fun remove(context: Context, id: Int) {
    write(context, read(context).filter { it.id != id })
  }

  fun pendingId(context: Context): Int? = prefs(context).getInt(KEY_PENDING, 0).takeIf { it > 0 }

  fun setPendingId(context: Context, id: Int?) {
    val edit = prefs(context).edit()
    if (id == null) edit.remove(KEY_PENDING) else edit.putInt(KEY_PENDING, id)
    edit.apply()
  }

  /**
   * Makes the list match the widgets the system keeps for SandFly's host, given as [systemIds]:
   * widgets the system deleted, such as those of an uninstalled app, leave the list, and widgets
   * of the host that aren't in the list or [pending], left by an add that didn't finish, are
   * returned to be deleted.
   */
  @VisibleForTesting
  internal fun reconcile(
    saved: List<SavedWidget>,
    systemIds: IntArray,
    pending: Int?,
  ): Pair<List<SavedWidget>, List<Int>> {
    val system = systemIds.toSet()
    val kept = saved.filter { it.id in system }
    val keptIds = kept.map { it.id }.toSet()
    val orphans = systemIds.filter { it !in keptIds && it != pending }.distinct()
    return kept to orphans
  }

  /** Applies [reconcile] with what the system keeps, when it can tell. */
  fun sync(context: Context) {
    val ids =
      try {
        AppWidgetReader.hostIds(context) ?: return
      } catch (e: RuntimeException) {
        // Before the first unlock, the system refuses to tell.
        LogUtils.w(TAG, "Cannot read the widget ids: %s", e)
        return
      }
    val saved = read(context)
    val (kept, orphans) = reconcile(saved, ids, pendingId(context))
    if (kept.size != saved.size) {
      LogUtils.i(TAG, "Widgets removed by the system: %d", saved.size - kept.size)
      write(context, kept)
    }
    orphans.forEach { AppWidgetReader.deleteId(context, it) }
  }

  @VisibleForTesting
  internal fun uniqueName(taken: List<String>, base: String): String {
    val names = taken.map { it.lowercase() }.toSet()
    if (base.lowercase() !in names) return base
    var number = 2
    while ("$base $number".lowercase() in names) number++
    return "$base $number"
  }

  /** [name] without surrounding space, cut to [MAX_NAME], or null when blank. */
  fun clean(name: CharSequence?): String? =
    name?.toString()?.replace(Regex("\\s+"), " ")?.trim()?.take(MAX_NAME)?.takeIf { it.isNotEmpty() }

  @VisibleForTesting
  internal fun parse(json: String?): List<SavedWidget> {
    if (json.isNullOrEmpty()) return emptyList()
    val array =
      try {
        JSONArray(json)
      } catch (e: JSONException) {
        LogUtils.w(TAG, "Unreadable widget list: %s", e)
        return emptyList()
      }
    val widgets = ArrayList<SavedWidget>()
    for (i in 0 until array.length()) {
      if (widgets.size >= MAX_WIDGETS) break
      val item = array.optJSONObject(i) ?: continue
      val id = item.optInt("id", 0)
      val provider = ComponentName.unflattenFromString(item.optString("provider"))
      val name = clean(item.optString("name"))
      if (id <= 0 || provider == null || name == null || widgets.any { it.id == id }) continue
      widgets += SavedWidget(id, provider, name, item.optBoolean("inStatus", true))
    }
    return widgets
  }

  @VisibleForTesting
  internal fun format(widgets: List<SavedWidget>): String =
    JSONArray(
        widgets.map {
          JSONObject()
            .put("id", it.id)
            .put("provider", it.provider.flattenToString())
            .put("name", it.name)
            .put("inStatus", it.inStatus)
        }
      )
      .toString()
}
