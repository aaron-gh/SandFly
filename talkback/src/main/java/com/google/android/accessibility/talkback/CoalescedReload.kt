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

package com.google.android.accessibility.talkback

/**
 * Reloads the screen reader's settings for preference changes without reloading once per change.
 * A change while no reload is waiting reloads at once, as before, so code that changes a setting
 * and uses it right away still sees it. The changes that come after it, until the main thread
 * gets to a reload posted then, only mark that reload as needed, which then runs once for all of
 * them. Android calls the listener once for each key of a commit, and a commit made on another
 * thread reaches the main thread as one message, so a batch of N keys reloaded N times (#727: the
 * main thread stopped for 31 s).
 *
 * Used on the main thread only.
 */
class CoalescedReload(
  /** Posts to the end of the main thread's queue. */
  private val post: (Runnable) -> Unit,
  /** Removes a posted runnable. */
  private val removePosted: (Runnable) -> Unit,
  /** Reloads the settings for the changed [keys]; null among them stands for all. */
  private val reload: (keys: Set<String?>) -> Unit,
) {
  private val pendingKeys = LinkedHashSet<String?>()
  private var posted = false
  private var reloading = false

  private val trailing = Runnable {
    posted = false
    runPending()
  }

  /** Called for each changed preference [key], or null when all were removed. */
  fun onChanged(key: String?) {
    if (posted || reloading) {
      pendingKeys += key
      postOnce()
      return
    }
    postOnce()
    runReload(setOf(key))
  }

  /** Forgets a waiting reload, such as when the screen reader stops. */
  fun cancel() {
    if (posted) removePosted(trailing)
    posted = false
    pendingKeys.clear()
  }

  private fun postOnce() {
    if (posted) return
    posted = true
    post(trailing)
  }

  private fun runPending() {
    if (pendingKeys.isEmpty()) return
    val keys = LinkedHashSet(pendingKeys)
    pendingKeys.clear()
    runReload(keys)
  }

  private fun runReload(keys: Set<String?>) {
    reloading = true
    try {
      reload(keys)
    } finally {
      reloading = false
    }
  }

  companion object {
    /**
     * The key to pass to a reload of [keys]: the one key, or null (all settings) when one of them
     * is null, or else [specialKey] when it is among them, since only it has a reload of its own.
     */
    @JvmStatic
    fun keyFor(keys: Set<String?>, specialKey: String): String? =
      when {
        keys.size == 1 -> keys.first()
        null in keys -> null
        specialKey in keys -> specialKey
        else -> keys.first()
      }
  }
}
