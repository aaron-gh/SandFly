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

package io.github.aaron_gh.sandfly.screenreader.itemmonitor

/**
 * The text of the monitored item that waits to be spoken: only the newest, and only when it differs
 * from the text spoken last. One text is spoken at a time, at least [minGapMs] after the one before
 * started.
 */
class MonitorQueue(private val minGapMs: Long, initial: String?) {
  /** The text spoken last, or the text when monitoring started. */
  var lastText: String? = initial
    private set

  private var pending: String? = null
  private var lastStart = Long.MIN_VALUE / 2

  /** Whether a text taken is still being spoken. */
  var speaking = false
    private set

  /** Records [text], the item's text now; it replaces a text waiting. Null or blank is passed over. */
  fun offer(text: String?) {
    if (text.isNullOrBlank()) return
    pending = if (text == lastText) null else text
  }

  /** Returns how long to wait at [now] before [take] returns a text: 0 now, -1 when it won't yet. */
  fun waitMs(now: Long): Long =
    if (speaking || pending == null) -1 else maxOf(0L, lastStart + minGapMs - now)

  /** Returns the text to speak at [now], or null when none may start now. */
  fun take(now: Long): String? {
    if (waitMs(now) != 0L) return null
    val text = pending ?: return null
    pending = null
    lastText = text
    speaking = true
    lastStart = now
    return text
  }

  /** Records that the text taken was spoken, or stopped. */
  fun done() {
    speaking = false
  }
}
