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

package io.github.aaron_gh.sandfly.screenreader.preference.base

import org.junit.Assert.assertEquals
import org.junit.Test

class MoveOffsetsTest {
  private val items = listOf("A", "B", "C", "D", "E")

  // Moves as the lists do: the item taken out at [index] and put in again at [index] + [offset].
  private fun moved(index: Int, offset: Int): List<String> =
    items.toMutableList().apply { add(index + offset, removeAt(index)) }

  @Test
  fun moveToTopPutsTheItemFirst() {
    assertEquals(listOf("D", "A", "B", "C", "E"), moved(3, MoveOffsets.toTop(3)))
    assertEquals(0, MoveOffsets.toTop(0))
  }

  @Test
  fun moveToBottomPutsTheItemLast() {
    assertEquals(listOf("A", "C", "D", "E", "B"), moved(1, MoveOffsets.toBottom(1, items.size)))
    assertEquals(0, MoveOffsets.toBottom(4, items.size))
  }

  @Test
  fun moveBeforeAnEarlierItem() {
    assertEquals(listOf("A", "E", "B", "C", "D"), moved(4, MoveOffsets.before(4, 1)))
    assertEquals(listOf("C", "A", "B", "D", "E"), moved(2, MoveOffsets.before(2, 0)))
  }

  @Test
  fun moveBeforeALaterItemEndsRightAboveIt() {
    assertEquals(listOf("B", "C", "D", "A", "E"), moved(0, MoveOffsets.before(0, 4)))
    assertEquals(listOf("A", "C", "D", "B", "E"), moved(1, MoveOffsets.before(1, 4)))
  }

  @Test
  fun moveBeforeTheNextItemLeavesTheItemInPlace() {
    assertEquals(0, MoveOffsets.before(2, 3))
    assertEquals(items, moved(2, MoveOffsets.before(2, 3)))
  }
}
