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

package io.github.aaron_gh.sandfly.screenreader.listreading

import io.github.aaron_gh.sandfly.screenreader.listreading.NewListItems.Direction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NewListItemsTest {

  private fun find(previous: List<String>, current: List<String>, direction: Direction? = null, topAllowed: Boolean = true) =
    NewListItems.find(previous, current, direction, topAllowed)

  @Test
  fun itemsAddedAtTheEndWithOldOnesDroppedAtTheTop() {
    val result = find(listOf("a", "b", "c", "d"), listOf("c", "d", "e", "f"))
    assertEquals(listOf("e", "f"), result.added)
    assertEquals(Direction.END, result.direction)
  }

  @Test
  fun itemsAddedAtTheEndOfAListThatKeepsItsRows() {
    assertEquals(listOf("c"), find(listOf("a", "b"), listOf("a", "b", "c")).added)
  }

  @Test
  fun itemsAddedAtTheTopAreReadOldestFirst() {
    val result = find(listOf("c", "b", "a"), listOf("e", "d", "c"))
    assertEquals(listOf("d", "e"), result.added)
    assertEquals(Direction.TOP, result.direction)
  }

  @Test
  fun aKnownDirectionIsKept() {
    val result = find(listOf("c", "b", "a"), listOf("d", "c", "b"), Direction.TOP)
    assertEquals(listOf("d"), result.added)
    assertEquals(Direction.TOP, result.direction)
  }

  @Test
  fun nothingIsNewWhenTheRowsAreTheSame() {
    val result = find(listOf("a", "b"), listOf("a", "b"), Direction.END)
    assertTrue(result.added.isEmpty())
    assertEquals(Direction.END, result.direction)
  }

  @Test
  fun theFirstReadingIsOnlyAStart() {
    assertTrue(find(emptyList(), listOf("a", "b")).added.isEmpty())
  }

  @Test
  fun rowsOnlyDroppedAddNothingAndDontSetTheDirection() {
    val result = find(listOf("a", "b", "c"), listOf("b", "c"))
    assertTrue(result.added.isEmpty())
    assertNull(result.direction)
  }

  @Test
  fun repeatedTextsCountEachRow() {
    // A third "joined" arrived: the run of two kept rows lines up, the third is new.
    assertEquals(
      listOf("Ali joined"),
      find(listOf("hi", "Ali joined", "Ali joined"), listOf("Ali joined", "Ali joined", "Ali joined")).added,
    )
  }

  @Test
  fun theSameTextAgainIsNew() {
    assertEquals(listOf("Rose"), find(listOf("x", "Rose"), listOf("x", "Rose", "Rose")).added)
  }

  @Test
  fun aLastRowThatChangedIsNotReadAgain() {
    // The gift row counts up while a new message arrives below it.
    val result = find(listOf("a", "b", "Rose x1"), listOf("a", "b", "Rose x2", "hello"), Direction.END)
    assertEquals(listOf("hello"), result.added)
  }

  @Test
  fun aLastRowThatChangedAloneAddsNothing() {
    assertTrue(find(listOf("a", "b", "Rose x1"), listOf("a", "b", "Rose x2"), Direction.END).added.isEmpty())
  }

  @Test
  fun aScrollBackInAListThatAddsAtTheEndReadsNothing() {
    val result = find(listOf("c", "d", "e"), listOf("a", "b", "c"), Direction.END)
    assertTrue(result.added.isEmpty())
    assertTrue(result.resync)
  }

  @Test
  fun rowsAboveAreNotTakenAsNewWhenTheListCanScrollFurtherUp() {
    val result = find(listOf("c", "d", "e"), listOf("a", "b", "c"), direction = null, topAllowed = false)
    assertTrue(result.added.isEmpty())
    assertNull(result.direction)
  }

  @Test
  fun whenEveryRowIsNewTheNewestAreRead() {
    val result = find(listOf("a", "b"), listOf("c", "d", "e", "f", "g"), Direction.END)
    assertEquals(listOf("e", "f", "g"), result.added)
    assertFalse(result.resync)
  }

  @Test
  fun whenEveryRowIsNewAtTheTopTheNewestAreReadOldestFirst() {
    val result = find(listOf("a", "b"), listOf("g", "f", "e", "d"), Direction.TOP)
    assertEquals(listOf("e", "f", "g"), result.added)
  }

  @Test
  fun anEmptyReadingAddsNothing() {
    assertTrue(find(listOf("a"), emptyList()).added.isEmpty())
  }

  @Test
  fun aChatFollowedOverSeveralReadings() {
    var rows = listOf("Ece: merhaba", "Can joined")
    var direction: Direction? = null
    val read = mutableListOf<String>()
    for (next in
      listOf(
        listOf("Ece: merhaba", "Can joined", "Can sent Rose"),
        listOf("Can joined", "Can sent Rose", "Ali: selam", "Deniz joined"),
        listOf("Can sent Rose", "Ali: selam", "Deniz joined"),
        listOf("Ali: selam", "Deniz joined", "Ece: merhaba"),
      )) {
      val result = find(rows, next, direction)
      direction = result.direction
      read += result.added
      rows = next
    }
    assertEquals(listOf("Can sent Rose", "Ali: selam", "Deniz joined", "Ece: merhaba"), read)
    assertEquals(Direction.END, direction)
  }

  @Test
  fun appendedPrefersTheLongestRun() {
    val match = NewListItems.appended(listOf("a", "b", "a", "b"), listOf("a", "b", "a", "b", "c"))
    assertEquals(4, match!!.overlap)
    assertEquals(listOf("c"), match.added)
  }
}
