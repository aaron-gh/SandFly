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

package io.github.aaron_gh.sandfly.screenreader.report

import android.content.Context
import android.os.Process
import android.os.SystemClock
import android.os.health.HealthStats
import android.os.health.ProcessHealthStats
import android.os.health.SystemHealthManager
import android.os.health.TimerStat
import android.os.health.UidHealthStats
import android.system.Os
import android.system.OsConstants
import androidx.annotation.VisibleForTesting
import androidx.annotation.WorkerThread
import io.github.aaron_gh.sandfly.screenreader.audio.AudioDeviceRouter
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.BluetoothKeepAwake
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech
import io.github.aaron_gh.sandfly.utils.output.LowLatencyAudio
import java.io.File

/**
 * SandFly's battery use for a problem report: Android's figures for SandFly since the last charge,
 * the CPU time of each thread of this process, and how long SandFly's own audio tracks played.
 */
object BatteryNotes {
  private const val MAX_THREADS = 15
  private const val MAX_ENTRIES = 10

  /** The battery use, or null if Android gives none and nothing ran. */
  @JvmStatic
  @WorkerThread
  fun describe(context: Context): String? {
    val lines = mutableListOf<String>()
    runCatching { sinceCharge(context) }.getOrNull()?.let { lines += it }
    lines += thisProcess()
    lines += audio(context)
    return lines.joinToString("\n").ifBlank { null }
  }

  /** Android's figures for SandFly's UID since the device was last charged. */
  private fun sinceCharge(context: Context): List<String> {
    val stats =
      context.getSystemService(SystemHealthManager::class.java)?.takeMyUidSnapshot()
        ?: return emptyList()
    val lines = mutableListOf<String>()
    val onBattery = measurement(stats, UidHealthStats.MEASUREMENT_REALTIME_BATTERY_MS)
    val screenOff = measurement(stats, UidHealthStats.MEASUREMENT_REALTIME_SCREEN_OFF_BATTERY_MS)
    if (onBattery != null) {
      lines +=
        "Since the last charge: on battery ${duration(onBattery)}" +
          (screenOff?.let { ", screen on ${duration(onBattery - it)}" } ?: "")
    }
    val user = measurement(stats, UidHealthStats.MEASUREMENT_USER_CPU_TIME_MS)
    val system = measurement(stats, UidHealthStats.MEASUREMENT_SYSTEM_CPU_TIME_MS)
    if (user != null || system != null) {
      lines +=
        "CPU: ${duration((user ?: 0) + (system ?: 0))} " +
          "(user ${duration(user ?: 0)}, system ${duration(system ?: 0)})"
    }
    val states =
      listOf(
          "top" to UidHealthStats.TIMER_PROCESS_STATE_TOP_MS,
          "foreground service" to UidHealthStats.TIMER_PROCESS_STATE_FOREGROUND_SERVICE_MS,
          "top while sleeping" to UidHealthStats.TIMER_PROCESS_STATE_TOP_SLEEPING_MS,
          "foreground" to UidHealthStats.TIMER_PROCESS_STATE_FOREGROUND_MS,
          "background" to UidHealthStats.TIMER_PROCESS_STATE_BACKGROUND_MS,
          "cached" to UidHealthStats.TIMER_PROCESS_STATE_CACHED_MS,
        )
        .mapNotNull { (name, key) -> time(stats, key)?.takeIf { it > 0 }?.let { name to it } }
    if (states.isNotEmpty()) {
      lines += "Process states: " + states.joinToString { "${it.first} ${duration(it.second)}" }
    }
    timer(stats, UidHealthStats.TIMER_AUDIO)?.let { lines += "Audio playback: ${describe(it)}" }
    timer(stats, UidHealthStats.TIMER_VIDEO)?.let { lines += "Video playback: ${describe(it)}" }
    timer(stats, UidHealthStats.TIMER_VIBRATOR)?.let { lines += "Vibrator: ${describe(it)}" }
    timer(stats, UidHealthStats.TIMER_FOREGROUND_ACTIVITY)?.let {
      lines += "Activities in front: ${describe(it)}"
    }
    timers(stats, UidHealthStats.TIMERS_WAKELOCKS_FULL)?.let { lines += "Full wake locks: $it" }
    timers(stats, UidHealthStats.TIMERS_WAKELOCKS_PARTIAL)?.let {
      lines += "Partial wake locks: $it"
    }
    timers(stats, UidHealthStats.TIMERS_WAKELOCKS_WINDOW)?.let {
      lines += "Window wake locks: $it"
    }
    timers(stats, UidHealthStats.TIMERS_SENSORS)?.let { lines += "Sensors by handle: $it" }
    timers(stats, UidHealthStats.TIMERS_JOBS)?.let { lines += "Jobs: $it" }
    val received =
      (measurement(stats, UidHealthStats.MEASUREMENT_WIFI_RX_BYTES) ?: 0) +
        (measurement(stats, UidHealthStats.MEASUREMENT_MOBILE_RX_BYTES) ?: 0)
    val sent =
      (measurement(stats, UidHealthStats.MEASUREMENT_WIFI_TX_BYTES) ?: 0) +
        (measurement(stats, UidHealthStats.MEASUREMENT_MOBILE_TX_BYTES) ?: 0)
    if (received > 0 || sent > 0) {
      lines += "Network: ${received / 1_000_000} MB received, ${sent / 1_000_000} MB sent"
    }
    if (stats.hasStats(UidHealthStats.STATS_PROCESSES)) {
      val processes =
        stats.getStats(UidHealthStats.STATS_PROCESSES).entries.joinToString { (name, process) ->
          val cpu =
            (measurement(process, ProcessHealthStats.MEASUREMENT_USER_TIME_MS) ?: 0) +
              (measurement(process, ProcessHealthStats.MEASUREMENT_SYSTEM_TIME_MS) ?: 0)
          val starts = measurement(process, ProcessHealthStats.MEASUREMENT_STARTS_COUNT)
          "$name CPU ${duration(cpu)}" + (starts?.let { ", $it starts" } ?: "")
        }
      if (processes.isNotEmpty()) lines += "Processes: $processes"
    }
    return lines
  }

  /** The CPU time of this process and its busiest threads, since it started. */
  private fun thisProcess(): List<String> {
    val running = SystemClock.uptimeMillis() - Process.getStartUptimeMillis()
    val lines =
      mutableListOf(
        "This process: running ${duration(running)} of uptime, " +
          "CPU ${duration(Process.getElapsedCpuTime())}"
      )
    val ticks = runCatching { Os.sysconf(OsConstants._SC_CLK_TCK) }.getOrDefault(100L)
    val threads =
      File("/proc/self/task").listFiles().orEmpty().mapNotNull {
        runCatching { File(it, "stat").readText() }.getOrNull()
      }
    val byName = threadTimes(threads, ticks, Process.myPid())
    if (byName.isNotEmpty()) {
      lines +=
        "Threads by CPU: " +
          byName.entries.take(MAX_THREADS).joinToString { "${it.key} ${duration(it.value)}" }
    }
    return lines
  }

  /** How long SandFly's own audio tracks played since it started, and the speech settings. */
  private fun audio(context: Context): List<String> {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val lowLatency =
      prefs.getBoolean(
        FailoverTextToSpeech.PREF_LOW_LATENCY_AUDIO_KEY,
        FailoverTextToSpeech.lowLatencyAudioDefault(context),
      )
    val engine = FailoverTextToSpeech.getSelectedEngine(context) ?: "system default"
    return listOf(
      "Speech engine: $engine, Low-latency audio ${if (lowLatency) "on" else "off"}",
      "Low-latency track: played ${duration(LowLatencyAudio.playedMs())}, " +
        "started ${LowLatencyAudio.trackStarts()} times",
      "Audio output keep-alive track: played ${duration(AudioDeviceRouter.keepAlivePlayedMs())}",
      "Bluetooth keep-awake track: played ${duration(BluetoothKeepAwake.playedMs())}, setting " +
        (prefs.getString(BluetoothKeepAwake.PREF_DURATION, null) ?: "0"),
      "Silent tail track: played ${duration(BluetoothKeepAwake.tailPlayedMs())}",
    )
  }

  /**
   * CPU milliseconds by thread name, busiest first, from the text of each thread's stat file
   * [stats], with [ticks] clock ticks a second. The thread with ID [mainId] is named "main".
   * Numbered threads of one kind, such as binder threads and pool threads, are added together
   * under one name.
   */
  @VisibleForTesting
  internal fun threadTimes(stats: List<String>, ticks: Long, mainId: Int): Map<String, Long> {
    val times = mutableMapOf<String, Long>()
    for (stat in stats) {
      val open = stat.indexOf('(')
      val close = stat.lastIndexOf(')')
      if (open < 0 || close < open) continue
      val id = stat.substring(0, open).trim().toIntOrNull()
      val name = if (id == mainId) "main" else groupName(stat.substring(open + 1, close))
      // After the name: state is field 3, utime field 14 and stime field 15 of the whole line.
      val fields = stat.substring(close + 1).trim().split(' ')
      val utime = fields.getOrNull(11)?.toLongOrNull() ?: continue
      val stime = fields.getOrNull(12)?.toLongOrNull() ?: continue
      times[name] = (times[name] ?: 0L) + (utime + stime) * 1000 / ticks.coerceAtLeast(1)
    }
    return times.entries.sortedByDescending { it.value }.associate { it.key to it.value }
  }

  /** [name] without the numbers that tell threads of one kind apart. */
  @VisibleForTesting
  internal fun groupName(name: String): String =
    name.replace(Regex("^(binder:\\d+)_[0-9A-F]+$"), "binder").replace(Regex("[-_:]?\\d+$"), "")

  /** A duration in milliseconds, as "1h 2m 3s", or "350 ms" under a second. */
  @VisibleForTesting
  internal fun duration(ms: Long): String {
    if (ms < 1000) return "$ms ms"
    val seconds = ms / 1000
    val h = seconds / 3600
    val m = seconds % 3600 / 60
    val s = seconds % 60
    return when {
      h > 0 -> "${h}h ${m}m ${s}s"
      m > 0 -> "${m}m ${s}s"
      else -> "${s}s"
    }
  }

  private fun describe(timer: TimerStat): String = "${duration(timer.time)} (${timer.count} times)"

  private fun measurement(stats: HealthStats, key: Int): Long? =
    if (stats.hasMeasurement(key)) stats.getMeasurement(key) else null

  private fun timer(stats: HealthStats, key: Int): TimerStat? =
    if (stats.hasTimer(key)) stats.getTimer(key)?.takeIf { it.time > 0 || it.count > 0 }
    else null

  /** A timer's time, or a measurement's for keys that Android keeps as one. */
  private fun time(stats: HealthStats, key: Int): Long? =
    if (stats.hasTimer(key)) stats.getTimerTime(key) else measurement(stats, key)

  /** The longest of the named timers under [key], or null if there are none. */
  private fun timers(stats: HealthStats, key: Int): String? {
    if (!stats.hasTimers(key)) return null
    // Copied out while iterating: Android's ArrayMap gives the same entry object for every entry.
    val entries =
      stats
        .getTimers(key)
        .map { it.key to it.value }
        .filter { it.second.time > 0 }
        .sortedByDescending { it.second.time }
    if (entries.isEmpty()) return null
    return entries.take(MAX_ENTRIES).joinToString { "${it.first} ${describe(it.second)}" }
  }
}
