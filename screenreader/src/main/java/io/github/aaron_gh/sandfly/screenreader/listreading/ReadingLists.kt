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

package io.github.aaron_gh.sandfly.screenreader.listreading

import android.content.Context
import android.content.SharedPreferences
import androidx.core.os.UserManagerCompat
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * A list whose new items SandFly reads: the list of [packageName] with the resource ID [viewId]
 * and the class [className]. A list without a resource ID is told from others by its [ancestors],
 * each the class and resource ID of a node above it, nearest first. [name] is what the list of
 * such lists shows for it, which plays no part in finding it.
 */
data class ReadingList(
  val packageName: String,
  val viewId: String?,
  val className: String?,
  val ancestors: List<String>,
  val name: String?,
) {
  /** Whether [other] describes the same list, whatever its name. */
  fun sameAs(other: ReadingList): Boolean =
    packageName == other.packageName &&
      viewId == other.viewId &&
      className == other.className &&
      (viewId != null || ancestors == other.ancestors)

  companion object {
    /** How many nodes above a list without a resource ID are kept to tell it from others. */
    const val MAX_ANCESTORS = 4

    /** Returns the class and resource ID of a node, as [ancestors] keeps them. */
    fun ancestorOf(className: CharSequence?, viewId: String?): String = "${className ?: ""}#${viewId ?: ""}"
  }
}

/**
 * The lists whose new items are read, kept in a file of their own. They hold no text of the lists'
 * items. The file is in storage encrypted until the person first unlocks the device; until then no
 * list is read.
 */
object ReadingLists {
  /** The name of the lists' file. */
  const val FILE = "list_reading"

  private const val KEY = "lists"

  /** The most lists kept; adding another drops the one added longest ago. */
  const val MAX_LISTS = 50

  private const val MAX_TEXT = 200

  private val lock = Any()

  /** The lists as last read, and the JSON they were read from. */
  private var cached: List<ReadingList> = emptyList()
  private var cachedJson: String? = null

  /** Changes each time the lists read change, so that the reader knows to look at them again. */
  @Volatile
  var version = 0
    private set

  /**
   * Returns the lists, the one added most recently first, or none until the device is unlocked.
   * The file is read again when a restored backup or settings sync changed it.
   */
  fun lists(context: Context): List<ReadingList> =
    synchronized(lock) {
      val json = prefs(context)?.getString(KEY, null) ?: return emptyList<ReadingList>().also { cache(null, it) }
      if (json != cachedJson) cache(json, parse(json))
      cached
    }

  /** Whether lists can be read and saved, which they can't before the device is first unlocked. */
  fun isAvailable(context: Context): Boolean = synchronized(lock) { prefs(context) != null }

  /** Returns the saved list that is the same as [list], or null when its new items aren't read. */
  fun find(context: Context, list: ReadingList): ReadingList? = lists(context).firstOrNull { it.sameAs(list) }

  /** Adds [list] first, in place of the same list saved before. Returns false before unlock. */
  fun add(context: Context, list: ReadingList): Boolean =
    write(context) { lists -> (listOf(list) + lists.filterNot { it.sameAs(list) }).take(MAX_LISTS) }

  /** Removes [list]. Returns whether it was saved. */
  fun remove(context: Context, list: ReadingList): Boolean {
    var removed = false
    write(context) { lists -> lists.filterNot { it.sameAs(list) }.also { removed = it.size != lists.size } }
    return removed
  }

  /** Removes every list and returns how many there were. */
  fun removeAll(context: Context): Int {
    var count = 0
    write(context) { lists ->
      count = lists.size
      emptyList()
    }
    return count
  }

  private fun cache(json: String?, lists: List<ReadingList>) {
    if (json == cachedJson && lists == cached) return
    cachedJson = json
    cached = lists
    version++
  }

  private fun write(context: Context, change: (List<ReadingList>) -> List<ReadingList>): Boolean =
    synchronized(lock) {
      val prefs = prefs(context) ?: return false
      val updated = change(lists(context))
      val json = serialize(updated)
      cache(json, updated)
      prefs.edit().putString(KEY, json).apply()
      true
    }

  /** Whether the device was unlocked since it started, after which it stays so. */
  private var unlocked = false

  private fun prefs(context: Context): SharedPreferences? {
    if (!unlocked) unlocked = UserManagerCompat.isUserUnlocked(context)
    if (!unlocked) return null
    return (context.applicationContext ?: context).getSharedPreferences(FILE, Context.MODE_PRIVATE)
  }

  /** Returns [lists] as JSON. */
  fun serialize(lists: List<ReadingList>): String =
    JSONArray()
      .apply {
        for (list in lists) {
          put(
            JSONObject()
              .put("package", list.packageName)
              .putOpt("id", list.viewId)
              .putOpt("class", list.className)
              .put("ancestors", JSONArray(list.ancestors))
              .putOpt("name", list.name)
          )
        }
      }
      .toString()

  /** Returns the lists in [json], leaving out entries that can't be read. */
  fun parse(json: String): List<ReadingList> {
    val array =
      try {
        JSONArray(json)
      } catch (e: JSONException) {
        return emptyList()
      }
    val lists = mutableListOf<ReadingList>()
    for (i in 0 until minOf(array.length(), MAX_LISTS)) {
      val entry = array.optJSONObject(i) ?: continue
      val packageName = string(entry, "package") ?: continue
      val ancestors = entry.optJSONArray("ancestors")
      lists +=
        ReadingList(
          packageName,
          string(entry, "id"),
          string(entry, "class"),
          (0 until minOf(ancestors?.length() ?: 0, ReadingList.MAX_ANCESTORS)).map {
            ancestors!!.optString(it).take(MAX_TEXT)
          },
          string(entry, "name"),
        )
    }
    return lists
  }

  private fun string(json: JSONObject, name: String): String? =
    if (json.isNull(name)) null else json.optString(name).take(MAX_TEXT).ifEmpty { null }
}
