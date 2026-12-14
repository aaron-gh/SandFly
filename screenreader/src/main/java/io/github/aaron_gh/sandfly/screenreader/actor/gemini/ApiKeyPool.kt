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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini

import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap

/**
 * Tracks per-(provider, key, model) quota cooldowns and preferred working key order.
 *
 * Only quota/rate-limit failures ([GeminiFailure.Kind.QUOTA], HTTP 429) rotate to another key:
 * - Daily quota errors ban the (key, model) pair until the next UTC midnight.
 * - Non-daily 429 rate limits cool down the (key, model) pair for 5 minutes when multiple keys are
 *   configured.
 * - Hard errors (400, 401, 403), server busy errors (5xx), and network/timeout errors never rotate
 *   keys.
 */
object ApiKeyPool {
  private const val SHORT_COOLDOWN_MS = 5 * 60_000L
  private val DAILY_QUOTA_KEYWORDS =
    listOf(
      "daily",
      "per day",
      "per_day",
      "per-day",
      "perday",
      "requestsperday",
      "quota_exceeded_daily",
    )

  private data class BanKey(val scope: String, val key: String, val model: String)

  private val bannedUntilMs = ConcurrentHashMap<BanKey, Long>()
  private val workingKeyByScope = ConcurrentHashMap<String, String>()

  /**
   * Returns [keys] ordered starting from the last known working key for [scope], keeping only keys
   * not currently banned for [model]. If every key is banned, returns the ordered [keys] as a
   * fallback so callers still attempt once and surface the failure if needed.
   */
  @JvmStatic
  @JvmOverloads
  fun availableKeys(
    scope: String,
    keys: List<String>,
    model: String,
    nowMs: Long = System.currentTimeMillis(),
  ): List<String> {
    if (keys.isEmpty()) return emptyList()
    val ordered = orderFromWorking(scope, keys)
    val unbanned = ordered.filter { !isBanned(scope, it, model, nowMs) }
    return unbanned.ifEmpty { ordered }
  }

  /** Notes that [key] succeeded for [scope], so future requests try it first. */
  @JvmStatic
  fun noteSuccess(scope: String, key: String) {
    if (key.isNotEmpty()) {
      workingKeyByScope[scope] = key
    }
  }

  /**
   * Handles a failed request for [key] on [model].
   *
   * Returns `true` when [failure] is a quota error ([GeminiFailure.Kind.QUOTA]) and the caller
   * should try another key if one is available; returns `false` for 403/401/400/5xx/network errors.
   */
  @JvmStatic
  @JvmOverloads
  fun onFailure(
    scope: String,
    key: String,
    model: String,
    failure: GeminiFailure,
    totalKeys: Int,
    nowMs: Long = System.currentTimeMillis(),
  ): Boolean {
    if (failure.kind != GeminiFailure.Kind.QUOTA) return false
    if (key.isEmpty()) return false
    if (failure.isDailyQuota) {
      bannedUntilMs[BanKey(scope, key, model)] = nextUtcMidnightMs(nowMs)
    } else if (totalKeys > 1) {
      bannedUntilMs[BanKey(scope, key, model)] = nowMs + SHORT_COOLDOWN_MS
    }
    return totalKeys > 1
  }

  /** Clears bans and working-key state for [scope], e.g. after the user edits keys. */
  @JvmStatic
  fun clearScope(scope: String) {
    workingKeyByScope.remove(scope)
    bannedUntilMs.keys.removeIf { it.scope == scope }
  }

  /** Clears all state (for tests). */
  @JvmStatic
  fun clearAll() {
    workingKeyByScope.clear()
    bannedUntilMs.clear()
  }

  @JvmStatic
  @JvmOverloads
  fun isBanned(
    scope: String,
    key: String,
    model: String,
    nowMs: Long = System.currentTimeMillis(),
  ): Boolean {
    val banKey = BanKey(scope, key, model)
    val until = bannedUntilMs[banKey] ?: return false
    if (nowMs >= until) {
      bannedUntilMs.remove(banKey, until)
      return false
    }
    return true
  }

  @JvmStatic
  fun isDailyQuotaMessage(message: String): Boolean {
    if (message.isBlank()) return false
    val lower = message.lowercase()
    return DAILY_QUOTA_KEYWORDS.any { it in lower }
  }

  @JvmStatic
  fun nextUtcMidnightMs(nowMs: Long): Long {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    cal.timeInMillis = nowMs
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    cal.add(Calendar.DAY_OF_MONTH, 1)
    return cal.timeInMillis
  }

  private fun orderFromWorking(scope: String, keys: List<String>): List<String> {
    if (keys.size <= 1) return keys
    val working = workingKeyByScope[scope] ?: return keys
    val idx = keys.indexOf(working)
    if (idx <= 0) return keys
    return keys.subList(idx, keys.size) + keys.subList(0, idx)
  }
}
