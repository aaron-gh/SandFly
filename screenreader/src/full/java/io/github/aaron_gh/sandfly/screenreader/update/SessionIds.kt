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

package io.github.aaron_gh.sandfly.screenreader.update

/** Install session IDs noted for one purpose, the newest [limit] of them. Thread-safe. */
internal class SessionIds(private val limit: Int = 8) {
  private val ids = LinkedHashSet<Int>()

  /** Notes [id]. Returns false if it was already noted. */
  @Synchronized
  fun add(id: Int): Boolean {
    if (!ids.add(id)) return false
    while (ids.size > limit) {
      ids.remove(ids.first())
    }
    return true
  }

  @Synchronized fun contains(id: Int): Boolean = id in ids

  /** Forgets [id]. Returns whether it was noted. */
  @Synchronized fun remove(id: Int): Boolean = ids.remove(id)
}
