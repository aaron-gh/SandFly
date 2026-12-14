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

package io.github.aaron_gh.sandfly.utils.monitor

import android.media.AudioAttributes
import android.media.AudioPlaybackConfiguration
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.annotation.VisibleForTesting
import java.util.concurrent.CopyOnWriteArrayList

/**
 * The audio that SandFly's own speech engine connections play, such as notifications read at
 * another volume, so that what watches the audio of other apps leaves it out.
 *
 * Android doesn't tell an app which app plays a player, and the engine plays the speech in its own
 * process. Each connection reports the audio usages of the text its engine has taken and not
 * finished, and for each such usage one player with that usage and the speech content type, which
 * SandFly sets on the text, is left out. Other players of that usage, and players of other content
 * types, still count. A usage stays counted for [END_MS] after its text ends, as Android can report
 * the end of the player after the engine reports the end of the text; the listeners are told once
 * that time is over, to check the players again.
 *
 * SandFly's own players, such as the Bluetooth keep-awake track, are registered with [setPlayer]
 * by their usage and content type, and one player of each such pair is left out, also for
 * [END_MS] after [removePlayer].
 */
object OwnPlayback {
  @VisibleForTesting const val END_MS = 1_000L

  private val lock = Any()
  /** The usages of each connection's text. */
  private val usagesByOwner = HashMap<Any, Set<Int>>()
  /** Usages whose text ended, with when they stop counting. */
  private val ended = ArrayList<Pair<Int, Long>>()
  /** SandFly's own players by owner: their usage and content type. */
  private val players = HashMap<Any, Pair<Int, Int>>()
  /** Own players that stopped, with when they stop counting. */
  private val endedPlayers = ArrayList<Pair<Pair<Int, Int>, Long>>()
  private val listeners = CopyOnWriteArrayList<Runnable>()
  private val handler by lazy { Handler(Looper.getMainLooper()) }
  private val endedCheck = Runnable { onEndedCheck() }

  /**
   * Sets the audio [usages] of the text that [owner], one engine connection, has given its engine
   * and that hasn't finished. Empty when there is none.
   */
  @JvmStatic
  fun update(owner: Any, usages: Set<Int>) {
    var ending = false
    synchronized(lock) {
      val before = usagesByOwner[owner].orEmpty()
      if (before == usages) return
      if (usages.isEmpty()) usagesByOwner.remove(owner) else usagesByOwner[owner] = usages.toSet()
      val until = SystemClock.uptimeMillis() + END_MS
      val gone = before - usages
      gone.forEach { ended += it to until }
      ending = gone.isNotEmpty()
    }
    if (ending) checkWhenEnded()
  }

  /** Registers [owner]'s player of [usage] and [contentType], which plays or is about to. */
  @JvmStatic
  fun setPlayer(owner: Any, usage: Int, contentType: Int) {
    synchronized(lock) { players[owner] = usage to contentType }
  }

  /** [owner]'s player stopped. It still counts for [END_MS]. */
  @JvmStatic
  fun removePlayer(owner: Any) {
    synchronized(lock) {
      val player = players.remove(owner) ?: return
      endedPlayers += player to SystemClock.uptimeMillis() + END_MS
    }
    checkWhenEnded()
  }

  /** Whether an own player is registered or stopped less than [END_MS] ago. */
  @JvmStatic
  fun hasPlayers(): Boolean =
    synchronized(lock) {
      val now = SystemClock.uptimeMillis()
      endedPlayers.removeAll { it.second <= now }
      players.isNotEmpty() || endedPlayers.isNotEmpty()
    }

  private fun ownPlayers(now: Long = SystemClock.uptimeMillis()): List<Pair<Int, Int>> =
    synchronized(lock) {
      endedPlayers.removeAll { it.second <= now }
      if (players.isEmpty() && endedPlayers.isEmpty()) emptyList()
      else players.values + endedPlayers.map { it.first }
    }

  private fun checkWhenEnded() {
    handler.removeCallbacks(endedCheck)
    handler.postDelayed(endedCheck, END_MS)
  }

  /** Adds [listener], run on the main thread once an ended usage no longer counts. */
  @JvmStatic
  fun addListener(listener: Runnable) {
    listeners.addIfAbsent(listener)
  }

  @JvmStatic
  fun removeListener(listener: Runnable) {
    listeners.remove(listener)
  }

  /** How many players of each usage are SandFly's own at [now], an uptime. */
  @JvmStatic
  fun counts(now: Long = SystemClock.uptimeMillis()): Map<Int, Int> {
    synchronized(lock) {
      ended.removeAll { it.second <= now }
      if (usagesByOwner.isEmpty() && ended.isEmpty()) return emptyMap()
      val counts = HashMap<Int, Int>()
      usagesByOwner.values.forEach { usages -> usages.forEach { counts.merge(it, 1, Int::plus) } }
      ended.forEach { counts.merge(it.first, 1, Int::plus) }
      return counts
    }
  }

  /** The players of [configs] that aren't SandFly's own. */
  @JvmStatic
  fun others(configs: List<AudioPlaybackConfiguration>): List<AudioPlaybackConfiguration> {
    val rest = withoutPlayers(configs)
    val own = counts()
    if (own.isEmpty()) return rest
    return withoutOwn(
      rest,
      own,
      usageOf = { it.audioAttributes.usage },
      isSpeech = { it.audioAttributes.contentType == AudioAttributes.CONTENT_TYPE_SPEECH },
    )
  }

  /**
   * [configs] without SandFly's own players registered with [setPlayer], leaving the speech of its
   * engine connections in.
   */
  @JvmStatic
  fun withoutPlayers(configs: List<AudioPlaybackConfiguration>): List<AudioPlaybackConfiguration> {
    val own = ownPlayers()
    if (own.isEmpty()) return configs
    return withoutPlayers(
      configs,
      own,
      usageOf = { it.audioAttributes.usage },
      contentTypeOf = { it.audioAttributes.contentType },
    )
  }

  /** [items] without one item of each usage and content type pair in [own]. */
  @VisibleForTesting
  @JvmStatic
  fun <T> withoutPlayers(
    items: List<T>,
    own: List<Pair<Int, Int>>,
    usageOf: (T) -> Int,
    contentTypeOf: (T) -> Int,
  ): List<T> {
    if (own.isEmpty()) return items
    val left = own.groupingBy { it }.eachCount().toMutableMap()
    return items.filter { item ->
      val key = usageOf(item) to contentTypeOf(item)
      val count = left[key] ?: 0
      if (count > 0) {
        left[key] = count - 1
        false
      } else {
        true
      }
    }
  }

  /** The usages of the players of [configs] that aren't SandFly's own. */
  @JvmStatic
  fun otherUsages(configs: List<AudioPlaybackConfiguration>): List<Int> =
    others(configs).map { it.audioAttributes.usage }

  /**
   * [items] without, for each usage in [own], as many speech items of that usage as [own] counts.
   */
  @VisibleForTesting
  @JvmStatic
  fun <T> withoutOwn(
    items: List<T>,
    own: Map<Int, Int>,
    usageOf: (T) -> Int,
    isSpeech: (T) -> Boolean,
  ): List<T> {
    if (own.isEmpty()) return items
    val left = HashMap(own)
    return items.filter { item ->
      val usage = usageOf(item)
      val count = left[usage] ?: 0
      if (count > 0 && isSpeech(item)) {
        left[usage] = count - 1
        false
      } else {
        true
      }
    }
  }

  /** Forgets every connection's text, for tests. */
  @VisibleForTesting
  @JvmStatic
  fun clear() {
    synchronized(lock) {
      usagesByOwner.clear()
      ended.clear()
      players.clear()
      endedPlayers.clear()
    }
    handler.removeCallbacks(endedCheck)
  }

  private fun onEndedCheck() {
    val now = SystemClock.uptimeMillis()
    var next: Long? = null
    synchronized(lock) {
      ended.removeAll { it.second <= now }
      endedPlayers.removeAll { it.second <= now }
      next = (ended.map { it.second } + endedPlayers.map { it.second }).minOrNull()
    }
    next?.let { handler.postDelayed(endedCheck, maxOf(it - now, 1L)) }
    listeners.forEach { it.run() }
  }
}
