/*
 * Copyright 2027 SandFly contributors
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

package io.github.aaron_gh.sandfly.brailleime.input

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** A one-finger swipe is a swipe from a dot only when that gesture has an action. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DotStartSwipeTest {
  private val swipeRight = Swipe(Swipe.Direction.RIGHT, /* touchCount= */ 1)
  private val fromDot4 = DotStartSwipe(Swipe.Direction.RIGHT, 4)

  @Test
  fun withoutAnAction_theSwipeStaysAPlainSwipe() {
    val asked = mutableListOf<DotStartSwipe>()
    val gesture =
      DotStartSwipe.choose(swipeRight, 4) {
        asked.add(it)
        false
      }
    assertEquals(swipeRight, gesture)
    assertEquals(listOf(fromDot4), asked)
  }

  @Test
  fun withAnAction_theSwipeIsTheSwipeFromItsDot() {
    assertEquals(fromDot4, DotStartSwipe.choose(swipeRight, 4) { it == fromDot4 })
  }

  @Test
  fun onlyTheDotAndDirectionWithAnActionCount() {
    assertEquals(swipeRight, DotStartSwipe.choose(swipeRight, 5) { it == fromDot4 })
    val swipeLeft = Swipe(Swipe.Direction.LEFT, /* touchCount= */ 1)
    assertEquals(swipeLeft, DotStartSwipe.choose(swipeLeft, 4) { it == fromDot4 })
  }

  @Test
  fun swipesOfMoreFingers_orOnNoDot_areNeverSwipesFromADot() {
    val twoFingers = Swipe(Swipe.Direction.RIGHT, /* touchCount= */ 2)
    assertEquals(twoFingers, DotStartSwipe.choose(twoFingers, 4) { true })
    assertEquals(swipeRight, DotStartSwipe.choose(swipeRight, 0) { true })
    assertEquals(swipeRight, DotStartSwipe.choose(swipeRight, 9) { true })
  }

  @Test
  fun eightDotBrailleDotsCount() {
    val fromDot8 = DotStartSwipe(Swipe.Direction.UP, 8)
    assertEquals(
      fromDot8,
      DotStartSwipe.choose(Swipe(Swipe.Direction.UP, /* touchCount= */ 1), 8) { true },
    )
    assertEquals(8, fromDot8.startDot)
  }

  @Test
  fun idsReadBack_andDifferFromOtherGestures() {
    assertEquals("start_dot4_swipe_right_1", fromDot4.id)
    assertEquals(fromDot4, DotStartSwipe(fromDot4.id))
    assertNotEquals(swipeRight as Any, fromDot4 as Any)
    assertNotEquals(swipeRight.id, fromDot4.id)
    assertTrue(runCatching { Swipe(fromDot4.id) }.isFailure)
    assertTrue(runCatching { DotHoldSwipe(fromDot4.id) }.isFailure)
    assertTrue(runCatching { DotStartSwipe(swipeRight.id) }.isFailure)
    assertTrue(runCatching { DotStartSwipe("start_dot9_swipe_right_1") }.isFailure)
    assertTrue(runCatching { DotStartSwipe("start_dot4_swipe_right_2") }.isFailure)
  }

  @Test
  fun hasNoMirroredGesture() {
    assertEquals(fromDot4, fromDot4.mirrorDots())
    assertTrue(fromDot4.heldDots.isEmpty)
  }

  @Test
  fun describesTheDirectionAndDot() {
    assertEquals(
      "Swipe right from dot 4",
      fromDot4.getDescription(RuntimeEnvironment.getApplication().resources),
    )
  }
}
