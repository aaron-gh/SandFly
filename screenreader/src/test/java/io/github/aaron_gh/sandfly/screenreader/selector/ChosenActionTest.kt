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

package io.github.aaron_gh.sandfly.screenreader.selector

import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem.ContextMenuItemId
import org.junit.Assert.assertEquals
import org.junit.Test

/** The action chosen in Actions is found again on the item when the double tap runs it (R1178). */
class ChosenActionTest {

  private val click = ContextMenuItemId.create(CLICK, "Activate")

  @Test
  fun sameIdAndNameIsFound() {
    val ids = listOf(click, id(0x3f000001, "Show route"), id(0x3f000002, "Save route"))

    assertEquals(2, SelectorController.indexOfChosenAction(ids, id(0x3f000002, "Save route")))
    assertEquals(0, SelectorController.indexOfChosenAction(ids, click))
  }

  @Test
  fun actionWithNewIdIsFoundByName() {
    // React Native before 0.82 numbers custom actions again each time the item is read.
    val chosen = id(0x3f000002, "Save route")
    val reread = listOf(click, id(0x3f000005, "Show route"), id(0x3f000006, "Save route"))

    assertEquals(2, SelectorController.indexOfChosenAction(reread, chosen))
  }

  @Test
  fun sameIdIsPreferredToSameName() {
    val chosen = id(0x3f000002, "Save")
    val ids = listOf(click, id(0x3f000009, "Save"), id(0x3f000002, "Save"))

    assertEquals(2, SelectorController.indexOfChosenAction(ids, chosen))
  }

  @Test
  fun nameOfTwoActionsWithOtherIdsIsNotFound() {
    val chosen = id(0x3f000002, "Save")
    val ids = listOf(click, id(0x3f000005, "Save"), id(0x3f000006, "Save"))

    assertEquals(-1, SelectorController.indexOfChosenAction(ids, chosen))
  }

  @Test
  fun missingActionIsNotFound() {
    val ids = listOf(click, id(0x3f000005, "Show route"), id(0x3f000006, ""))

    assertEquals(-1, SelectorController.indexOfChosenAction(ids, id(0x3f000002, "Save route")))
    // An unlabelled action is found only by its ID.
    assertEquals(-1, SelectorController.indexOfChosenAction(ids, id(0x3f000002, "")))
  }

  private fun id(itemId: Int, title: String) = ContextMenuItemId.create(itemId, title)

  private companion object {
    const val CLICK = 0x10
  }
}
