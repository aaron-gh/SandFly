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

package io.github.aaron_gh.sandfly.screenreader.quicksettings

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.core.content.edit
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuGrants
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.io.IOException

/** An app's tile, which apps offer for the system's quick settings. */
data class AppTile(val component: ComponentName, val label: CharSequence, val appName: CharSequence)

/**
 * What SystemUI shows for a tile in the system's quick settings. [state] is one of [Tile]'s
 * states. [isSwitch] is whether SystemUI presents the tile as a switch rather than a button.
 */
data class TileState(
  val spec: String,
  val label: String?,
  val secondaryLabel: String?,
  val state: Int,
  val isSwitch: Boolean,
)

/**
 * The tiles of the system's quick settings. Android lets only SystemUI bind to apps' tiles, so
 * SandFly reads their state from SystemUI's dump, which needs the DUMP permission and usage access,
 * and clicks them through Shizuku with `cmd statusbar click-tile`. Both work only for tiles that are
 * in the system's quick settings.
 */
object SystemTiles {
  private const val TAG = "SystemTiles"

  /** The tiles found last. State of this phone, left out of exported settings and profiles. */
  const val PREF_FOUND = "pref_system_tiles_found"

  /** The tiles that installed apps offer, by label. */
  fun appTiles(context: Context): List<AppTile> {
    val packageManager = context.packageManager
    return packageManager
      .queryIntentServices(Intent(TileService.ACTION_QS_TILE), 0)
      .map { it.serviceInfo }
      .filter { it.permission == Manifest.permission.BIND_QUICK_SETTINGS_TILE }
      .map { info ->
        AppTile(
          ComponentName(info.packageName, info.name),
          info.loadLabel(packageManager),
          info.applicationInfo.loadLabel(packageManager),
        )
      }
      .sortedBy { it.label.toString().lowercase() }
  }

  /** The permissions that reading SystemUI's dump needs. */
  val GRANTS = listOf(ShizukuGrants.Grant.DUMP, ShizukuGrants.Grant.USAGE_STATS)

  fun canRead(context: Context): Boolean = GRANTS.all { it.isGranted(context) }

  /** The spec of an app's tile in SystemUI's tile list. */
  fun spec(component: ComponentName): String = "custom(${component.flattenToShortString()})"

  /**
   * Finds the system's own tiles, such as Hotspot, for Add system tile: from SystemUI's dump,
   * giving SandFly what reading it needs through Shizuku first, and otherwise, or when the dump has
   * no tiles, by looking through the system's quick settings, which takes a few seconds. [onDone]
   * gets them, or null, on the main thread. The tiles found, and the names the dump gives apps'
   * tiles, are kept for the tile commands.
   */
  fun find(context: Context, onDone: (List<QuickItem.SystemTile>?) -> Unit) {
    val handler = Handler(Looper.getMainLooper())
    if (!canRead(context) && ShizukuGrants.isReady()) {
      ShizukuGrants.requestAll(context, GRANTS) { handler.post { findNow(context, onDone) } }
    } else {
      findNow(context, onDone)
    }
  }

  /**
   * Reads the tiles from SystemUI's dump again and keeps them, when SandFly can read it. Grants
   * nothing.
   */
  @JvmStatic
  fun refresh(context: Context) {
    if (!canRead(context)) return
    readLater(context) { tiles -> keep(context, tiles) }
  }

  private fun findNow(context: Context, onDone: (List<QuickItem.SystemTile>?) -> Unit) {
    val scan = {
      SystemPanelClicker.scan { labels ->
        val tiles = labels?.map { QuickItem.SystemTile("", it) }
        keep(context, tiles)
        onDone(tiles)
      }
    }
    if (!canRead(context)) {
      scan()
      return
    }
    readLater(context) { tiles ->
      if (tiles == null) {
        scan()
      } else {
        keep(context, tiles)
        onDone(tiles.filterNot { isAppTile(it.spec) })
      }
    }
  }

  /** Reads SystemUI's dump on a thread of its own, and gives [onDone] its tiles on the main thread. */
  internal fun readLater(context: Context, onDone: (List<QuickItem.SystemTile>?) -> Unit) {
    val handler = Handler(context.mainLooper)
    Thread({
        val tiles =
          try {
            fromDump(read(context))
          } catch (e: Throwable) {
            LogUtils.w(TAG, "Cannot read the system's tiles: %s", e)
            null
          }
        handler.post { onDone(tiles) }
      }, "QuickSettingsTiles")
      .start()
  }

  /**
   * The named tiles of SystemUI's dump, or null when there are none, as on a phone whose SystemUI
   * dumps its tiles in another way.
   */
  internal fun fromDump(tiles: Map<String, TileState>?): List<QuickItem.SystemTile>? =
    tiles
      ?.values
      ?.mapNotNull { tile -> tile.label?.let { QuickItem.SystemTile(tile.spec, it) } }
      ?.ifEmpty { null }

  /** Keeps [tiles] as the ones found last, unless none were found. */
  internal fun keep(context: Context, tiles: List<QuickItem.SystemTile>?) {
    if (!tiles.isNullOrEmpty()) remember(context, tiles)
  }

  /** Keeps [tiles] as the ones found last. */
  internal fun remember(context: Context, tiles: List<QuickItem.SystemTile>) {
    SharedPreferencesUtils.getSharedPreferences(context).edit {
      putString(PREF_FOUND, tiles.joinToString("\n") { it.id })
    }
  }

  /** The system's own tiles that were found last, which the lists of commands offer. */
  fun lastFound(context: Context): List<QuickItem.SystemTile> =
    remembered(context).filterNot { isAppTile(it.spec) }

  /**
   * The names that the system's quick settings gave apps' tiles when SandFly last read them, by
   * spec, such as a device's name that a tile shows in place of its own.
   */
  fun appTileNames(context: Context): Map<String, String> =
    remembered(context).filter { isAppTile(it.spec) }.associate { it.spec to it.label }

  private fun remembered(context: Context): List<QuickItem.SystemTile> =
    SharedPreferencesUtils.getSharedPreferences(context)
      .getString(PREF_FOUND, null)
      .orEmpty()
      .split('\n')
      .mapNotNull { QuickItem.parse(it) as? QuickItem.SystemTile }

  private fun isAppTile(spec: String): Boolean = spec.startsWith("custom(")

  /**
   * Reads the tiles from SystemUI's dump, by spec, with the states of [GLOBAL_SETTING_TILES] taken
   * from their settings. Runs `dumpsys`, so it must not run on the main thread. Returns null if the
   * dump can't be read.
   */
  fun read(context: Context): Map<String, TileState>? {
    val text =
      Dumpsys.run("activity", "service", "com.android.systemui/.SystemUIService", "QSTileHost")
        ?: return null
    val tiles = parse(text)
    if (tiles.isEmpty()) {
      LogUtils.w(TAG, "No tiles in SystemUI's dump: %s", text.take(200))
      return tiles
    }
    LogUtils.d(TAG, "Read %d tiles from SystemUI's dump", tiles.size)
    val resolver = context.contentResolver
    return withSettings(tiles) { name ->
      runCatching { Settings.Global.getInt(resolver, name) }.getOrNull()
    }
  }

  /**
   * App tiles whose state is a Settings.Global value, by spec. SystemUI updates an app's tile only
   * while the system's quick settings are open, so its dump keeps an old state after the setting
   * changes; One UI keeps Wireless debugging on after it is turned off.
   */
  internal val GLOBAL_SETTING_TILES =
    mapOf(
      "custom(com.android.settings/.development.qstile.DevelopmentTiles\$WirelessDebugging)" to
        "adb_wifi_enabled",
      "custom(com.android.settings/.development.qstile.DevelopmentTiles\$ForceRTL)" to
        "debug.force_rtl",
    )

  /**
   * [tiles] with the state of each of [GLOBAL_SETTING_TILES] that is on or off taken from its
   * setting, which [readGlobal] reads, or null when it can't. Unavailable tiles stay unavailable.
   */
  internal fun withSettings(
    tiles: Map<String, TileState>,
    readGlobal: (String) -> Int?,
  ): Map<String, TileState> {
    if (GLOBAL_SETTING_TILES.keys.none { it in tiles }) return tiles
    return tiles.mapValues { (spec, tile) ->
      val name = GLOBAL_SETTING_TILES[spec] ?: return@mapValues tile
      if (tile.state != Tile.STATE_ACTIVE && tile.state != Tile.STATE_INACTIVE) return@mapValues tile
      val value = readGlobal(name) ?: return@mapValues tile
      tile.copy(state = if (value != 0) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE)
    }
  }

  private val LABEL = Regex(""",label=(.*?),secondaryLabel=""")
  private val SECONDARY_LABEL = Regex(""",secondaryLabel=(.*?),contentDescription=""")
  private val CLASS_NAME = Regex(""",expandedAccessibilityClassName=([^,]*),""")
  private val STATE = Regex(""",state=(\d+)[,\]]""")
  private val LINE_BREAK = Regex("""\s*\n\s*""")
  private val DIRECTION_MARKS = Regex("""[\x{200E}\x{200F}\x{202A}-\x{202E}\x{2066}-\x{2069}]""")

  /**
   * Reads the tiles from the text of SystemUI's QSTileHost dump, which prints each tile's
   * `QSTile$State[spec=…,label=…,…,state=…]`. Some phones wrap long labels onto new lines, which
   * become spaces.
   */
  fun parse(dump: String): Map<String, TileState> {
    val result = LinkedHashMap<String, TileState>()
    val text = dump.replace(LINE_BREAK, " ")
    for (entry in text.split("State[spec=").drop(1)) {
      val spec = entry.substringBefore(',').trim()
      val state = STATE.find(entry)?.groupValues?.get(1)?.toIntOrNull() ?: continue
      if (spec.isEmpty() || spec in result) continue
      result[spec] =
        TileState(
          spec = spec,
          label = clean(LABEL.find(entry)?.groupValues?.get(1)),
          secondaryLabel = clean(SECONDARY_LABEL.find(entry)?.groupValues?.get(1)),
          state = state,
          isSwitch = CLASS_NAME.find(entry)?.groupValues?.get(1) == "android.widget.Switch",
        )
    }
    return result
  }

  private fun clean(value: String?): String? =
    value?.takeIf { it != "null" }?.replace(DIRECTION_MARKS, "")?.trim()?.ifEmpty { null }
}

/** Runs `dumpsys`, which needs the DUMP permission, and reads what it prints, up to a limit. */
object Dumpsys {
  private const val TAG = "Dumpsys"
  private const val TIMEOUT_MS = 3_000L
  private const val MAX_CHARS = 1_000_000

  private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

  /** Must not run on the main thread. Returns null if `dumpsys` can't run. */
  fun run(vararg args: String): String? {
    val process =
      try {
        ProcessBuilder(listOf("dumpsys") + args).redirectErrorStream(true).start()
      } catch (e: IOException) {
        LogUtils.w(TAG, "dumpsys failed: %s", e)
        return null
      }
    // Reading a pipe can't be interrupted, so a dumpsys that hangs is killed instead, which ends
    // the read.
    val kill = Runnable { process.destroyForcibly() }
    mainHandler.postDelayed(kill, TIMEOUT_MS)
    return try {
      val text = StringBuilder()
      process.inputStream.bufferedReader().use { reader ->
        val buffer = CharArray(8192)
        while (text.length < MAX_CHARS) {
          val count = reader.read(buffer)
          if (count < 0) break
          text.append(buffer, 0, count)
        }
      }
      text.toString()
    } catch (e: IOException) {
      LogUtils.w(TAG, "dumpsys failed: %s", e)
      null
    } finally {
      mainHandler.removeCallbacks(kill)
      process.destroyForcibly()
    }
  }
}

/**
 * Whether the microphone and camera are blocked by their switches in the system's quick settings.
 * Android tells only system apps, so SandFly reads `dumpsys sensor_privacy`, which needs DUMP.
 */
object SensorPrivacy {
  const val MICROPHONE = 1
  const val CAMERA = 2

  /** The software switch, rather than a hardware one on some devices. */
  private const val SOFTWARE_TOGGLE = 1
  private const val STATE_BLOCKED = 1

  private val USER = Regex("""^\s*user_id=(\d+)""")
  private val SENSOR = Regex("""^\s*sensor=(\d+)""")
  private val TOGGLE = Regex("""^\s*toggle_type=(\d+)""")
  private val STATE = Regex("""^\s*state_type=(\d+)""")

  /** Must not run on the main thread. Returns null if the dump can't be read. */
  fun read(userId: Int): Map<Int, Boolean>? = Dumpsys.run("sensor_privacy")?.let { parse(it, userId) }

  /**
   * Whether each sensor that has a switch is blocked for [userId]. A sensor that the dump leaves
   * out has never been blocked.
   */
  fun parse(dump: String, userId: Int): Map<Int, Boolean> {
    if (!dump.contains("SENSOR PRIVACY")) return emptyMap()
    val result = mutableMapOf(MICROPHONE to false, CAMERA to false)
    var user = -1
    var sensor = -1
    var toggle = -1
    for (line in dump.lineSequence()) {
      USER.find(line)?.let { user = it.groupValues[1].toInt() }
      SENSOR.find(line)?.let { sensor = it.groupValues[1].toInt() }
      TOGGLE.find(line)?.let { toggle = it.groupValues[1].toInt() }
      STATE.find(line)?.let {
        if (user == userId && toggle == SOFTWARE_TOGGLE && sensor in result) {
          result[sensor] = it.groupValues[1].toInt() == STATE_BLOCKED
        }
      }
    }
    return result
  }
}
