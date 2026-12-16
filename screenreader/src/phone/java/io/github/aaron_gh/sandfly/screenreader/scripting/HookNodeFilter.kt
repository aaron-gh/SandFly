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

package io.github.aaron_gh.sandfly.screenreader.scripting

import org.json.JSONObject

/**
 * The ids of items that the functions of a script's `sf.onFocus` or `sf.onActions` take, from the
 * `{ id, idContains }` filters they were added with. Checked on the main thread, so an item no
 * function takes doesn't wait for the script thread. An [ids] entry without a colon is compared
 * with the part after `:id/`, as in rules; an [idParts] entry is found anywhere in the id.
 */
class HookNodeFilter(private val ids: List<String>, private val idParts: List<String>) {
  fun matches(viewId: String?): Boolean =
    viewId != null &&
      (ids.any { NodeQuery.idMatches(it, viewId) } || idParts.any { viewId.contains(it) })

  companion object {
    /** The hooks whose functions can have a filter. */
    val HOOKS = setOf("focus", "actions")

    /** More than this, all functions together, and the script is called for every item. */
    const val MAX_TEXTS = 1000

    /** The filters by hook, from what the prelude sends with the hook names. */
    fun parseAll(json: JSONObject?): Map<String, HookNodeFilter> =
      HOOKS.mapNotNull { hook -> json?.optJSONObject(hook)?.let(::parse)?.let { hook to it } }.toMap()

    fun parse(spec: JSONObject): HookNodeFilter? {
      val ids = spec.optJSONArray("id").strings().filter { it.isNotEmpty() }
      val parts = spec.optJSONArray("idContains").strings().filter { it.isNotEmpty() }
      val count = ids.size + parts.size
      return if (count == 0 || count > MAX_TEXTS) null else HookNodeFilter(ids, parts)
    }
  }
}
