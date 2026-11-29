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

package com.google.android.accessibility.talkback.report

import androidx.annotation.VisibleForTesting
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The last preference keys that changed, with their times, for stall records: a main thread kept
 * busy by settings changes shows which settings were written. Keys only, never values. A key
 * changed again right after itself is counted on its entry. Kept in memory only.
 */
object PreferenceChangeLog {
  @VisibleForTesting internal const val MAX_ENTRIES = 20

  private class Entry(val time: String, val key: String, var count: Int)

  private val entries = ArrayDeque<Entry>()

  /** Records that [key] changed, or that all preferences were removed when it is null. */
  @JvmStatic
  fun onChanged(key: String?) {
    val name = key ?: "(all removed)"
    val time = SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.ROOT).format(Date())
    synchronized(entries) {
      val last = entries.lastOrNull()
      if (last != null && last.key == name) {
        last.count++
        return
      }
      entries.addLast(Entry(time, name, 1))
      while (entries.size > MAX_ENTRIES) entries.removeFirst()
    }
  }

  /** The entries, oldest first, or null if there are none. */
  @JvmStatic
  fun read(): String? =
    synchronized(entries) {
      if (entries.isEmpty()) null
      else
        entries.joinToString("\n") {
          "${it.time} ${it.key}" + if (it.count > 1) " (${it.count} times)" else ""
        }
    }

  @VisibleForTesting
  internal fun clear() {
    synchronized(entries) { entries.clear() }
  }
}
