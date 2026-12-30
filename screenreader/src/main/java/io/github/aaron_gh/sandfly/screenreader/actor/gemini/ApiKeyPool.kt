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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini

import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap

/**
 * Tracks per-(provider, key, model) quota cooldowns and preferred working key order.
 *
 * Only quota/rate-limit failures ([GeminiFailure.Kind.QUOTA], HTTP 429) rotate to another key:
 * - Daily quota errors and `insufficient_quota` ban the (key, model) pair until the next midnight
 *   Pacific Time (when Gemini RPD quotas reset).
 * - Per-minute (RPM) 429s parse `"retry in Xs"` from the error message (with a 500 ms buffer), or
 *   fall back to a short 15 s cooldown when multiple keys are configured.
 * - Hard errors (400, 401, 403), server busy errors (5xx), and network/timeout errors never rotate
 *   keys.
 */
object ApiKeyPool {
  private const val DEFAULT_RPM_COOLDOWN_MS = 15_000L
  private const val MIN_RPM_COOLDOWN_MS = 1_000L
  private const val MAX_RPM_COOLDOWN_MS = 5 * 60_000L
  private const val RETRY_DELAY_BUFFER_MS = 500L
  private const val MAX_BANNED_ENTRIES = 128
  private val PACIFIC_TIME_ZONE: TimeZone = TimeZone.getTimeZone("America/Los_Angeles")
  private val RETRY_IN_SECONDS_REGEX = Regex("""retry\s+in\s+([\d.]+)\s*s""", RegexOption.IGNORE_CASE)
  private val DAILY_QUOTA_KEYWORDS =
    listOf(
      "daily",
      "per day",
      "per_day",
      "per-day",
      "perday",
      "requestsperday",
      "quota_exceeded_daily",
      "insufficient_quota",
    )

  private data class BanKey(val scope: String, val key: String, val model: String)

  private val bannedUntilMs = ConcurrentHashMap<BanKey, Long>()
  private val workingKeyByScope = ConcurrentHashMap<String, String>()

  /**
   * Returns [keys] ordered starting from the last known working key for [scope], keeping only keys
   * not currently banned for [model]. If every key is banned, returns only the single key whose
   * ban expires soonest so callers make at most one probe instead of walking every banned key.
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
    if (unbanned.isNotEmpty()) return unbanned
    val soonest = ordered.minBy { bannedUntilMs[BanKey(scope, it, model)] ?: 0L }
    return listOf(soonest)
  }

  /** Returns the first available key for [scope] and [model], or empty string if [keys] is empty. */
  @JvmStatic
  @JvmOverloads
  fun preferredKey(
    scope: String,
    keys: List<String>,
    model: String = "",
    nowMs: Long = System.currentTimeMillis(),
  ): String = availableKeys(scope, keys, model, nowMs).firstOrNull().orEmpty()

  /**
   * Runs [block] across available keys for [scope], rotating to the next key on HTTP 429 quota
   * errors and recording success on the working key.
   */
  inline fun <T> runWithKeys(
    scope: String,
    allKeys: List<String>,
    model: String,
    isQuotaException: (Throwable) -> String?,
    block: (String) -> T,
  ): T {
    if (allKeys.isEmpty()) return block("")
    val candidates = availableKeys(scope, allKeys, model)
    var lastError: Throwable? = null
    for (index in candidates.indices) {
      val key = candidates[index]
      try {
        val result = block(key)
        noteSuccess(scope, key)
        return result
      } catch (e: Throwable) {
        val quotaMsg = isQuotaException(e) ?: throw e
        lastError = e
        val failure = GeminiFailure(GeminiFailure.Kind.QUOTA, 429, "", quotaMsg)
        val shouldRotate = onFailure(scope, key, model, failure, allKeys.size)
        if (!shouldRotate || index + 1 >= candidates.size) throw e
      }
    }
    throw lastError!!
  }

  /** Notes that [key] succeeded for [scope], so future requests try it first. */
  @JvmStatic
  fun noteSuccess(scope: String, key: String) {
    if (key.isNotEmpty()) {
      workingKeyByScope[scope] = key
    }
  }

  /** Records a quota failure for [key] on [model] from a streaming/Live session. */
  @JvmStatic
  @JvmOverloads
  fun noteQuotaFailure(
    scope: String,
    key: String,
    model: String,
    message: String,
    nowMs: Long = System.currentTimeMillis(),
  ) {
    onFailure(
      scope,
      key,
      model,
      GeminiFailure(GeminiFailure.Kind.QUOTA, 429, "", message),
      totalKeys = 2,
      nowMs = nowMs,
    )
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
    if (failure.isDailyQuota || isDailyQuotaMessage(failure.message)) {
      recordBan(BanKey(scope, key, model), nextPacificMidnightMs(nowMs), nowMs)
    } else if (totalKeys > 1) {
      val cooldownMs = parseRetryDelayMs(failure.message) ?: DEFAULT_RPM_COOLDOWN_MS
      recordBan(BanKey(scope, key, model), nowMs + cooldownMs, nowMs)
    }
    return totalKeys > 1
  }

  private fun recordBan(banKey: BanKey, untilMs: Long, nowMs: Long) {
    bannedUntilMs.entries.removeIf { it.value <= nowMs }
    while (bannedUntilMs.size >= MAX_BANNED_ENTRIES && !bannedUntilMs.containsKey(banKey)) {
      val oldest = bannedUntilMs.entries.minByOrNull { it.value }?.key ?: break
      bannedUntilMs.remove(oldest)
    }
    bannedUntilMs[banKey] = untilMs
  }

  @JvmStatic
  fun parseRetryDelayMs(message: String): Long? {
    val match = RETRY_IN_SECONDS_REGEX.find(message) ?: return null
    val seconds = match.groupValues[1].toDoubleOrNull() ?: return null
    return ((seconds * 1000.0).toLong() + RETRY_DELAY_BUFFER_MS)
      .coerceIn(MIN_RPM_COOLDOWN_MS, MAX_RPM_COOLDOWN_MS)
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
  fun nextPacificMidnightMs(nowMs: Long): Long {
    val cal = Calendar.getInstance(PACIFIC_TIME_ZONE)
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
