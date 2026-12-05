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

/**
 * New items waiting to be read, one at a time: the next starts when the one before has been spoken
 * and at least [minGapMs] after it started. At most [maxPending] wait; more drop the oldest, so that
 * what is read stays close to the newest items.
 */
class ReadQueue(private val maxPending: Int, private val minGapMs: Long) {
  private val pending = ArrayDeque<String>()
  private var lastStart = Long.MIN_VALUE / 2

  /** Whether an item taken is still being spoken. */
  var speaking = false
    private set

  /** The number of items waiting. */
  val size: Int
    get() = pending.size

  /** Adds [items], oldest first. */
  fun add(items: List<String>) {
    for (item in items) {
      pending.addLast(item)
      while (pending.size > maxPending) pending.removeFirst()
    }
  }

  /** Returns how long to wait at [now] before [take] returns an item: 0 now, -1 when it won't yet. */
  fun waitMs(now: Long): Long =
    if (speaking || pending.isEmpty()) -1 else maxOf(0L, lastStart + minGapMs - now)

  /** Returns the next item to speak at [now], or null when none may start now. */
  fun take(now: Long): String? {
    if (waitMs(now) != 0L) return null
    speaking = true
    lastStart = now
    return pending.removeFirst()
  }

  /** Records that the item taken was spoken, or stopped. */
  fun done() {
    speaking = false
  }

  /** Drops the items waiting and the one being spoken. */
  fun clear() {
    pending.clear()
    speaking = false
  }
}
