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

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HookNodeFilterTest {
  @Test
  fun anIdWithoutAColonIsThePartAfterId() {
    val filter = HookNodeFilter(listOf("send"), emptyList())

    assertTrue(filter.matches("com.app:id/send"))
    assertTrue(filter.matches("send"))
    assertFalse(filter.matches("com.app:id/send_button"))
    assertFalse(filter.matches(null))
  }

  @Test
  fun anIdWithAColonIsTheWholeId() {
    val filter = HookNodeFilter(listOf("com.app:id/send"), emptyList())

    assertTrue(filter.matches("com.app:id/send"))
    assertFalse(filter.matches("com.other:id/send"))
  }

  @Test
  fun idContainsFindsAPartWithCase() {
    val filter = HookNodeFilter(emptyList(), listOf("message"))

    assertTrue(filter.matches("com.app:id/message_text"))
    assertFalse(filter.matches("com.app:id/Message_text"))
  }

  @Test
  fun onlyFocusAndActionsHaveFilters() {
    val json =
      JSONObject()
        .put("focus", JSONObject().put("id", JSONArray().put("a")))
        .put("actions", JSONObject().put("idContains", JSONArray().put("b")))
        .put("speech", JSONObject().put("id", JSONArray().put("c")))

    assertEquals(setOf("focus", "actions"), HookNodeFilter.parseAll(json).keys)
    assertTrue(HookNodeFilter.parseAll(null).isEmpty())
  }

  @Test
  fun anEmptyOrHugeFilterTakesEveryItem() {
    val huge = JSONArray().apply { repeat(HookNodeFilter.MAX_TEXTS + 1) { put("id$it") } }

    assertNull(HookNodeFilter.parse(JSONObject()))
    assertNull(HookNodeFilter.parse(JSONObject().put("id", JSONArray().put(""))))
    assertNull(HookNodeFilter.parse(JSONObject().put("id", huge)))
  }
}
