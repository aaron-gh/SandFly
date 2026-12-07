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

package io.github.aaron_gh.sandfly.screenreader.screengrid

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import kotlin.math.abs
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * A named place on the screen of an app, saved from the screen grid. [x] and [y] are fractions of
 * the width and height of the screen, 0 to 1, so the point stays at the same place of the screen
 * after the screen turns or changes size. [screen] is the activity the point was saved on, or null
 * for a point of every screen of the app: one saved while the activity wasn't known, or before
 * points were kept by screen.
 */
data class SavedPoint(val name: String, val x: Float, val y: Float, val screen: String? = null) {
  /** The point in pixels on a screen of [width] by [height] pixels, kept on the screen. */
  fun pixelX(width: Int): Float = (x * width).coerceIn(0f, (width - 1).coerceAtLeast(0).toFloat())

  fun pixelY(height: Int): Float = (y * height).coerceIn(0f, (height - 1).coerceAtLeast(0).toFloat())
}

/**
 * The saved points of the screen grid, by app package, each for one screen (activity) of the app
 * or for all of them, in a preference file of their own, which settings backups include and
 * settings profiles leave alone. The file is read again each time, so that a restored backup is
 * used at once. Main thread only.
 */
object ScreenGridPoints {
  /** The name of the points' preference file. */
  const val FILE = "screen_grid_points"

  private const val KEY = "apps"

  @VisibleForTesting const val MAX_APPS = 200
  const val MAX_POINTS = 100
  const val MAX_NAME = 100

  /** The longest activity name kept for a point; a longer one isn't an activity's. */
  private const val MAX_SCREEN = 500

  /** How close two points are, as a fraction of the screen, to be the same point. */
  private const val SAME = 0.001f

  /** Every app with points, the one saved to most recently first. */
  fun apps(context: Context): Map<String, List<SavedPoint>> =
    prefs(context).getString(KEY, null)?.let(::parse) ?: emptyMap()

  /** The points of [packageName], of all its screens, in the order they were saved. */
  fun points(context: Context, packageName: String): List<SavedPoint> =
    apps(context)[packageName].orEmpty()

  /**
   * The points of [points] shown on [screen]: its own and those of every screen, except one of
   * every screen at the place of one of its own. With [screen] not known, all of them.
   */
  fun onScreen(points: List<SavedPoint>, screen: String?): List<SavedPoint> {
    if (screen == null) return points
    val own = points.filter { it.screen == screen }
    return points.filter { point ->
      point.screen == screen || (point.screen == null && own.none { isSamePlace(it, point) })
    }
  }

  /**
   * Saves [point] for [packageName]. A point of the same screen at the same place is replaced.
   * Returns false when the app already has [MAX_POINTS] other points.
   */
  fun save(context: Context, packageName: String, point: SavedPoint): Boolean {
    val updated = withPoint(apps(context), packageName, point) ?: return false
    write(context, updated)
    return true
  }

  /** Renames the point at [index] of [packageName] to [name]. */
  fun rename(context: Context, packageName: String, index: Int, name: String) {
    val points = points(context, packageName).toMutableList()
    val point = points.getOrNull(index) ?: return
    val trimmed = name.trim().take(MAX_NAME)
    if (trimmed.isEmpty()) return
    points[index] = point.copy(name = trimmed)
    write(context, apps(context) + (packageName to points))
  }

  /** Deletes the point at [index] of [packageName], and the app when it was its last. */
  fun remove(context: Context, packageName: String, index: Int) {
    val points = points(context, packageName)
    if (index !in points.indices) return
    val left = points.filterIndexed { i, _ -> i != index }
    write(context, if (left.isEmpty()) apps(context) - packageName else apps(context) + (packageName to left))
  }

  /** Deletes every point of [packageName]. */
  fun removeApp(context: Context, packageName: String) {
    if (packageName !in apps(context)) return
    write(context, apps(context) - packageName)
  }

  /**
   * [apps] with [point] added for [packageName], replacing a point of the same screen at the same
   * place, and with the app first; or null when the app has [MAX_POINTS] other points. The app
   * saved to longest ago goes when there are more than [MAX_APPS].
   */
  @VisibleForTesting
  fun withPoint(
    apps: Map<String, List<SavedPoint>>,
    packageName: String,
    point: SavedPoint,
  ): Map<String, List<SavedPoint>>? {
    val name = point.name.trim().take(MAX_NAME)
    if (name.isEmpty()) return null
    val saved =
      SavedPoint(name, point.x.coerceIn(0f, 1f), point.y.coerceIn(0f, 1f), screenOrNull(point.screen))
    val existing = apps[packageName].orEmpty()
    val same = existing.indexOfFirst { it.screen == saved.screen && isSamePlace(it, saved) }
    val points =
      if (same >= 0) {
        existing.toMutableList().also { it[same] = saved }
      } else {
        if (existing.size >= MAX_POINTS) return null
        existing + saved
      }
    val result = LinkedHashMap<String, List<SavedPoint>>()
    result[packageName] = points
    for ((app, list) in apps) {
      if (app != packageName && result.size < MAX_APPS) result[app] = list
    }
    return result
  }

  /** Whether [a] and [b] are at the same place of the screen. */
  fun isSamePlace(a: SavedPoint, b: SavedPoint): Boolean = abs(a.x - b.x) < SAME && abs(a.y - b.y) < SAME

  /** The points of [points] that are in [left] to [right] and [top] to [bottom], in pixels. */
  fun inArea(
    points: List<SavedPoint>,
    width: Int,
    height: Int,
    left: Int,
    top: Int,
    right: Int,
    bottom: Int,
  ): List<SavedPoint> =
    points.filter {
      val x = it.pixelX(width)
      val y = it.pixelY(height)
      x >= left && x < right && y >= top && y < bottom
    }

  @VisibleForTesting
  fun parse(json: String): Map<String, List<SavedPoint>> {
    val result = LinkedHashMap<String, List<SavedPoint>>()
    val apps =
      try {
        JSONArray(json)
      } catch (e: JSONException) {
        return result
      }
    for (i in 0 until minOf(apps.length(), MAX_APPS)) {
      val app = apps.optJSONObject(i) ?: continue
      val packageName = app.optString("app")
      if (packageName.isEmpty() || packageName in result) continue
      val list = app.optJSONArray("points") ?: continue
      val points = ArrayList<SavedPoint>()
      for (j in 0 until minOf(list.length(), MAX_POINTS)) {
        val item = list.optJSONObject(j) ?: continue
        val name = item.optString("name").trim().take(MAX_NAME)
        val x = item.optDouble("x", Double.NaN)
        val y = item.optDouble("y", Double.NaN)
        if (name.isEmpty() || x !in 0.0..1.0 || y !in 0.0..1.0) continue
        // Points saved before points were kept by screen have none, and are of every screen.
        val screen = if (item.isNull("screen")) null else screenOrNull(item.optString("screen")) ?: continue
        points += SavedPoint(name, x.toFloat(), y.toFloat(), screen)
      }
      if (points.isNotEmpty()) result[packageName] = points
    }
    return result
  }

  @VisibleForTesting
  fun serialize(apps: Map<String, List<SavedPoint>>): String {
    val array = JSONArray()
    for ((packageName, points) in apps) {
      if (points.isEmpty()) continue
      val list = JSONArray()
      for (point in points) {
        list.put(
          JSONObject()
            .put("name", point.name)
            .put("x", point.x.toDouble())
            .put("y", point.y.toDouble())
            .putOpt("screen", point.screen)
        )
      }
      array.put(JSONObject().put("app", packageName).put("points", list))
    }
    return array.toString()
  }

  /** [screen] as kept for a point: null when it is empty or too long to be an activity's. */
  private fun screenOrNull(screen: String?): String? =
    screen?.trim()?.takeIf { it.isNotEmpty() && it.length <= MAX_SCREEN }

  private fun write(context: Context, apps: Map<String, List<SavedPoint>>) {
    prefs(context).edit().putString(KEY, serialize(apps)).apply()
  }

  private fun prefs(context: Context): SharedPreferences =
    SharedPreferencesUtils.getSharedPreferences(context, FILE)
}
