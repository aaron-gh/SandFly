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

package com.google.android.accessibility.talkback.compositor.roledescription

import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESCRIPTION_AFTER_NAME
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESCRIPTION_AFTER_ROLE
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESCRIPTION_AFTER_STATE
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESCRIPTION_FIRST
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESC_ORDER_NAME_ROLE_STATE_POSITION
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESC_ORDER_NAME_STATE_ROLE_POSITION
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESC_ORDER_ROLE_NAME_STATE_POSITION
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESC_ORDER_ROLE_STATE_NAME_POSITION
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESC_ORDER_STATE_NAME_ROLE_POSITION
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESC_ORDER_STATE_ROLE_NAME_POSITION
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ItemDetailsOrderTest {
  private fun value(order: String) = "pref_node_desc_order_value_${order}_pos"

  @Test
  fun olderValuesHaveTheDescriptionAfterTheName() {
    val legacy =
      mapOf(
        "state_name_role" to DESC_ORDER_STATE_NAME_ROLE_POSITION,
        "role_name_state" to DESC_ORDER_ROLE_NAME_STATE_POSITION,
        "name_role_state" to DESC_ORDER_NAME_ROLE_STATE_POSITION,
        "name_state_role" to DESC_ORDER_NAME_STATE_ROLE_POSITION,
        "role_state_name" to DESC_ORDER_ROLE_STATE_NAME_POSITION,
        "state_role_name" to DESC_ORDER_STATE_ROLE_NAME_POSITION,
      )
    for ((order, descriptionOrder) in legacy) {
      val details = ItemDetailsOrder.details(value(order))!!
      assertEquals(details.indexOf("name") + 1, details.indexOf("description"))
      assertEquals(descriptionOrder, ItemDetailsOrder.descriptionOrder(details))
      assertEquals(DESCRIPTION_AFTER_NAME, ItemDetailsOrder.descriptionPosition(details))
      // Saved unchanged, so older versions and the watch setting still read it.
      assertEquals(value(order), ItemDetailsOrder.value(details))
    }
  }

  @Test
  fun descriptionCanBeAnywhere() {
    val details = ItemDetailsOrder.details(value("name_state_description_role"))!!
    assertEquals(listOf("name", "state", "description", "role"), details)
    assertEquals(DESC_ORDER_NAME_STATE_ROLE_POSITION, ItemDetailsOrder.descriptionOrder(details))
    assertEquals(DESCRIPTION_AFTER_STATE, ItemDetailsOrder.descriptionPosition(details))
    assertEquals(value("name_state_description_role"), ItemDetailsOrder.value(details))

    val first = ItemDetailsOrder.details(value("description_state_name_role"))!!
    assertEquals(DESCRIPTION_FIRST, ItemDetailsOrder.descriptionPosition(first))
    assertEquals(DESC_ORDER_STATE_NAME_ROLE_POSITION, ItemDetailsOrder.descriptionOrder(first))

    val afterRole = ItemDetailsOrder.details(value("role_description_name_state"))!!
    assertEquals(DESCRIPTION_AFTER_ROLE, ItemDetailsOrder.descriptionPosition(afterRole))
    assertEquals(DESC_ORDER_ROLE_NAME_STATE_POSITION, ItemDetailsOrder.descriptionOrder(afterRole))
  }

  @Test
  fun descriptionMovedBackAfterTheNameSavesTheOlderValue() {
    assertEquals(
      value("state_name_role"),
      ItemDetailsOrder.value(listOf("state", "name", "description", "role")),
    )
  }

  @Test
  fun everyOrderRoundTrips() {
    val all = listOf("name", "role", "state", "description")
    fun permutations(items: List<String>): List<List<String>> =
      if (items.size <= 1) listOf(items)
      else items.flatMap { item -> permutations(items - item).map { listOf(item) + it } }
    val orders = permutations(all)
    assertEquals(24, orders.size)
    for (order in orders) {
      assertEquals(order, ItemDetailsOrder.details(ItemDetailsOrder.value(order)))
    }
  }

  @Test
  fun otherValuesAreRejected() {
    assertNull(ItemDetailsOrder.details(null))
    assertNull(ItemDetailsOrder.details(""))
    assertNull(ItemDetailsOrder.details("pref_node_desc_order_value__pos"))
    assertNull(ItemDetailsOrder.details(value("name_role")))
    assertNull(ItemDetailsOrder.details(value("name_name_role")))
    assertNull(ItemDetailsOrder.details(value("name_role_state_hint")))
    assertNull(ItemDetailsOrder.details(value("name_role_state_description_description")))
    assertNull(ItemDetailsOrder.details("name_role_state"))
  }
}
