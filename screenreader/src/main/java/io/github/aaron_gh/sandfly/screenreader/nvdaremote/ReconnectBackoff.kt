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

package io.github.aaron_gh.sandfly.screenreader.nvdaremote

/**
 * Waits between reconnection attempts: doubling from 1 second up to 5 minutes, each wait a random
 * time between half and all of that, so that clients that lost the same relay don't all come back
 * at once.
 */
class ReconnectBackoff(private val random: () -> Double = Math::random) {
  private var attempts = 0

  /** The wait before the next attempt, in milliseconds. */
  fun next(): Long {
    val ceiling = (INITIAL_MS shl minOf(attempts, MAX_SHIFT)).coerceAtMost(MAX_MS)
    attempts++
    val jitter = random().coerceIn(0.0, 1.0)
    return ceiling / 2 + (ceiling / 2 * jitter).toLong()
  }

  /** Starts again from the shortest wait, after a connection that worked. */
  fun reset() {
    attempts = 0
  }

  companion object {
    const val INITIAL_MS = 1_000L
    const val MAX_MS = 5 * 60_000L
    private const val MAX_SHIFT = 20
  }
}
