/*
 * Copyright 2026 Backtalk contributors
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

package com.google.android.accessibility.talkback.selector

import android.graphics.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A row of a title and a button beside it, with the next row below. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class VerticalNavigationTest {
  private val title = Rect(0, 100, 800, 300)
  private val button = Rect(850, 150, 1000, 250)
  private val nextTitle = Rect(0, 320, 800, 520)

  @Test
  fun theButtonBesideIsOnTheSameRow() {
    assertFalse(VerticalNavigation.isOnOtherRow(button, title, forward = true))
    assertTrue(VerticalNavigation.isOnSameRow(button, title))
  }

  @Test
  fun theNextRowIsBelowAndThePreviousAbove() {
    assertTrue(VerticalNavigation.isOnOtherRow(nextTitle, title, forward = true))
    assertTrue(VerticalNavigation.isOnOtherRow(title, nextTitle, forward = false))
    assertFalse(VerticalNavigation.isOnSameRow(nextTitle, title))
  }

  @Test
  fun aKeyMovesToTheKeyInItsColumn() {
    val keys = listOf(Rect(0, 600, 300, 800), Rect(390, 600, 690, 800), Rect(780, 600, 1080, 800))
    val middleKeyAbove = Rect(390, 380, 690, 580)
    assertEquals(1, VerticalNavigation.columnItem(keys, middleKeyAbove))
  }

  @Test
  fun aWideItemOrARowStartMovesToTheStartOfTheRow() {
    assertEquals(0, VerticalNavigation.columnItem(listOf(nextTitle, button), Rect(0, 100, 1000, 300)))
    assertEquals(0, VerticalNavigation.columnItem(listOf(nextTitle, button), title))
  }

  @Test
  fun anItemOverNothingMovesToTheNearestItem() {
    val shortRow = listOf(Rect(0, 600, 300, 800), Rect(390, 600, 690, 800))
    assertEquals(1, VerticalNavigation.columnItem(shortRow, Rect(780, 380, 1080, 580)))
  }

  @Test
  fun aListHasStoppedWhenTheSameItemIsWhereItWas() {
    val motion = ListMotion()
    val item = Any()
    assertFalse(motion.look(item, Rect(0, 600, 800, 800)))
    assertTrue(motion.look(item, Rect(0, 600, 800, 800)))
  }

  @Test
  fun aListThatMovedOrShowsAnotherItemHasNotStopped() {
    val motion = ListMotion()
    val item = Any()
    motion.look(item, Rect(0, 600, 800, 800))
    assertFalse(motion.look(item, Rect(0, 560, 800, 760)))
    assertFalse(motion.look(Any(), Rect(0, 560, 800, 760)))
  }

  @Test
  fun aListWithNoItemToLookAtHasNotStopped() {
    val motion = ListMotion()
    assertFalse(motion.look(null, Rect()))
    assertFalse(motion.look(null, Rect()))
    val item = Any()
    motion.look(item, Rect(0, 600, 800, 800))
    assertFalse(motion.look(null, Rect(0, 600, 800, 800)))
  }

  @Test
  fun aListHasScrolledWhenTheFocusedItemMovedLeftOrChanged() {
    val before = Rect(0, 1800, 800, 2000)
    assertFalse(VerticalNavigation.hasScrolled(shown = true, sameContent = true, before, Rect(before)))
    assertTrue(
      VerticalNavigation.hasScrolled(shown = true, sameContent = true, before, Rect(0, 1000, 800, 1200))
    )
    assertTrue(VerticalNavigation.hasScrolled(shown = false, sameContent = false, before, null))
    // A list reuses the item's view for another item.
    assertTrue(VerticalNavigation.hasScrolled(shown = true, sameContent = false, before, Rect(before)))
  }

  @Test
  fun aMoveFindsItsTargetOnlyOnceTheListScrolledStoppedAndItsNodesWereClearedSinceTheLastLook() {
    assertTrue(VerticalNavigation.isScrollDone(scrolled = true, stopped = true, cleared = true))
    // The scroll hasn't started yet.
    assertFalse(VerticalNavigation.isScrollDone(scrolled = false, stopped = true, cleared = true))
    // Still moving.
    assertFalse(VerticalNavigation.isScrollDone(scrolled = true, stopped = false, cleared = true))
    // No event since the last look: the node cache can still have where the items were.
    assertFalse(VerticalNavigation.isScrollDone(scrolled = true, stopped = true, cleared = false))
  }
}
