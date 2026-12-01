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

import com.google.android.accessibility.talkback.compositor.CompositorUtils
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESCRIPTION_AFTER_NAME
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESCRIPTION_AFTER_ROLE
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESCRIPTION_AFTER_STATE
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESCRIPTION_FIRST
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESC_ORDER_NAME_ROLE_STATE_POSITION
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESC_ORDER_NAME_STATE_ROLE_POSITION
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESC_ORDER_ROLE_NAME_STATE_POSITION
import com.google.android.accessibility.talkback.compositor.roledescription.RoleDescriptionExtractor.DESC_ORDER_STATE_NAME_ROLE_POSITION
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DescriptionPositionTest {
  @After
  fun tearDown() {
    CompositorUtils.setRoleWithoutPause(false)
  }

  private fun join(
    order: Int,
    position: Int,
    description: CharSequence = "Speaks items with a higher tone",
    state: CharSequence = "On",
  ) =
    RoleDescriptionExtractor.joinInOrder(
        order,
        position,
        "Change pitch",
        description,
        "Switch",
        state,
      )
      .toString()

  @Test
  fun afterTheName_isReadAsBefore() {
    assertEquals(
      "On, Change pitch, Speaks items with a higher tone, Switch",
      join(DESC_ORDER_STATE_NAME_ROLE_POSITION, DESCRIPTION_AFTER_NAME),
    )
    assertEquals(
      RoleDescriptionExtractor.joinInOrder(
          DESC_ORDER_NAME_STATE_ROLE_POSITION,
          "Change pitch, Speaks items with a higher tone",
          "Switch",
          "On",
        )
        .toString(),
      join(DESC_ORDER_NAME_STATE_ROLE_POSITION, DESCRIPTION_AFTER_NAME),
    )
  }

  @Test
  fun afterTheState() {
    assertEquals(
      "Change pitch, On, Speaks items with a higher tone, Switch",
      join(DESC_ORDER_NAME_STATE_ROLE_POSITION, DESCRIPTION_AFTER_STATE),
    )
  }

  @Test
  fun firstAndAfterTheRole() {
    assertEquals(
      "Speaks items with a higher tone, On, Change pitch, Switch",
      join(DESC_ORDER_STATE_NAME_ROLE_POSITION, DESCRIPTION_FIRST),
    )
    assertEquals(
      "Change pitch, Switch, Speaks items with a higher tone, On",
      join(DESC_ORDER_NAME_ROLE_STATE_POSITION, DESCRIPTION_AFTER_ROLE),
    )
  }

  @Test
  fun emptyDescription_isLeftOut() {
    assertEquals(
      "Change pitch, On, Switch",
      join(DESC_ORDER_NAME_STATE_ROLE_POSITION, DESCRIPTION_AFTER_STATE, description = ""),
    )
  }

  @Test
  fun descriptionSameAsTheState_isSaidOnce() {
    assertEquals(
      "Change pitch, On, Switch",
      join(DESC_ORDER_NAME_STATE_ROLE_POSITION, DESCRIPTION_AFTER_STATE, description = "on"),
    )
  }

  @Test
  fun roleWithoutPause_joinsNameAndRoleOnlyWhenAdjacent() {
    CompositorUtils.setRoleWithoutPause(true)
    assertEquals(
      "Change pitch Switch, Speaks items with a higher tone, On",
      join(DESC_ORDER_NAME_ROLE_STATE_POSITION, DESCRIPTION_AFTER_ROLE),
    )
    assertEquals(
      "Switch Change pitch, On, Speaks items with a higher tone",
      join(DESC_ORDER_ROLE_NAME_STATE_POSITION, DESCRIPTION_AFTER_STATE),
    )
    assertEquals(
      "Change pitch, On, Speaks items with a higher tone, Switch",
      join(DESC_ORDER_NAME_STATE_ROLE_POSITION, DESCRIPTION_AFTER_STATE),
    )
  }

  @Test
  fun nameAndDescription_splitsAtTheFirstText() {
    val texts = listOf<CharSequence>("", "Change pitch", "", "Speaks items", "with a higher tone")
    val split = TreeNodesDescription.nameAndDescription(texts, true)
    assertEquals("Change pitch", split[0].toString())
    assertEquals("Speaks items, with a higher tone", split[1].toString())
  }

  @Test
  fun nameAndDescription_unsplitIsOneName() {
    val texts = listOf<CharSequence>("", "Change pitch", "Speaks items")
    val split = TreeNodesDescription.nameAndDescription(texts, false)
    assertEquals("Change pitch, Speaks items", split[0].toString())
    assertEquals("", split[1].toString())
  }

  @Test
  fun nameAndDescription_singleTextHasNoDescription() {
    val split = TreeNodesDescription.nameAndDescription(listOf("", "Change pitch"), true)
    assertEquals("Change pitch", split[0].toString())
    assertEquals("", split[1].toString())
    val empty = TreeNodesDescription.nameAndDescription(listOf("", ""), true)
    assertEquals("", empty[0].toString())
    assertEquals("", empty[1].toString())
  }
}
