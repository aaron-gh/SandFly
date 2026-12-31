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

package io.github.aaron_gh.sandfly.brailleime

import io.github.aaron_gh.sandfly.braille.common.BrailleImeAction
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter
import io.github.aaron_gh.sandfly.brailleime.input.DotHoldSwipe
import io.github.aaron_gh.sandfly.brailleime.input.Gesture
import io.github.aaron_gh.sandfly.brailleime.input.Swipe
import io.github.aaron_gh.sandfly.brailleime.input.UnassignedGesture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BrailleImeGestureActionTest {
  private val holdDot4SwipeRight =
    DotHoldSwipe(Swipe(Swipe.Direction.RIGHT, /* touchCount= */ 1), BrailleCharacter("4"))
  private val holdDot1SwipeRight =
    DotHoldSwipe(Swipe(Swipe.Direction.RIGHT, /* touchCount= */ 1), BrailleCharacter("1"))

  @Test
  fun dictateIsHoldingDot4OrDot1AndSwipingRight() {
    assertEquals(
      listOf<Gesture>(holdDot4SwipeRight, holdDot1SwipeRight),
      BrailleImeGestureAction.getDefaultGesture(BrailleImeAction.DICTATE),
    )
  }

  @Test
  fun holdingDot4OrDot1AndSwipingRightRunsOnlyDictate() {
    assertEquals(
      listOf(BrailleImeAction.DICTATE),
      BrailleImeGestureAction.getDefaultAction(holdDot4SwipeRight),
    )
    assertEquals(
      listOf(BrailleImeAction.DICTATE),
      BrailleImeGestureAction.getDefaultAction(holdDot1SwipeRight),
    )
  }

  @Test
  fun dictateIsABasicControlWhoseGestureCanBeChanged() {
    assertTrue(BrailleImeGestureAction.isValid(holdDot4SwipeRight))
    val dictate =
      SupportedCommand.getSupportedCommands(RuntimeEnvironment.getApplication()).single {
        it.brailleImeAction == BrailleImeAction.DICTATE
      }
    assertEquals(SupportedCommand.Category.BASIC, dictate.category)
    assertTrue(dictate.isEditable)
  }

  @Test
  fun fieldSuggestionsAreHoldingDots56Or23AndSwiping() {
    val expected =
      mapOf(
        BrailleImeAction.PREVIOUS_FIELD_SUGGESTION to Swipe.Direction.UP,
        BrailleImeAction.NEXT_FIELD_SUGGESTION to Swipe.Direction.DOWN,
        BrailleImeAction.CHOOSE_FIELD_SUGGESTION to Swipe.Direction.RIGHT,
      )
    for ((action, direction) in expected) {
      val swipe = Swipe(direction, /* touchCount= */ 1)
      val gestures =
        listOf<Gesture>(
          DotHoldSwipe(swipe, BrailleCharacter("56")),
          DotHoldSwipe(swipe, BrailleCharacter("23")),
        )
      assertEquals(gestures, BrailleImeGestureAction.getDefaultGesture(action))
      for (gesture in gestures) {
        assertTrue(BrailleImeGestureAction.isValid(gesture))
        assertEquals(listOf(action), BrailleImeGestureAction.getDefaultAction(gesture))
      }
      val command =
        SupportedCommand.getSupportedCommands(RuntimeEnvironment.getApplication()).single {
          it.brailleImeAction == action
        }
      assertEquals(SupportedCommand.Category.BASIC, command.category)
      assertTrue(command.isEditable)
    }
  }

  @Test
  fun noTwoActionsHaveTheSameDefaultGesture() {
    val owners = mutableMapOf<Gesture, BrailleImeAction>()
    for (action in BrailleImeAction.values().filter { it == it.rootAction }) {
      for (gesture in BrailleImeGestureAction.getDefaultGesture(action)) {
        if (gesture is UnassignedGesture) continue
        val other = owners.put(gesture, action)
        assertTrue("$action and $other share ${gesture.id}", other == null)
      }
    }
  }

  @Test
  fun oneHandedGesturesKeepSwipesAndDropHeldDots() {
    assertEquals(
      listOf<Gesture>(Swipe(Swipe.Direction.RIGHT, /* touchCount= */ 1)),
      BrailleImeGestureAction.getDefaultGesture(
        BrailleImeAction.ADD_SPACE_OR_NEXT_ITEM,
        /* oneHanded= */ true,
      ),
    )
    assertEquals(
      listOf<Gesture>(UnassignedGesture()),
      BrailleImeGestureAction.getDefaultGesture(BrailleImeAction.NEXT_WORD, /* oneHanded= */ true),
    )
    assertEquals(
      listOf<Gesture>(Swipe(Swipe.Direction.RIGHT, /* touchCount= */ 4)),
      BrailleImeGestureAction.getDefaultGesture(BrailleImeAction.DICTATE, /* oneHanded= */ true),
    )
    assertEquals(
      listOf(BrailleImeAction.NEXT_BRAILLE_TABLE),
      BrailleImeGestureAction.getDefaultAction(
        Swipe(Swipe.Direction.UP, /* touchCount= */ 4),
        /* oneHanded= */ true,
      ),
    )
    assertTrue(
      BrailleImeGestureAction.getDefaultAction(holdDot4SwipeRight, /* oneHanded= */ true).isEmpty()
    )
  }

  @Test
  fun oneHandedGesturesAreSwipesOfUpToFourFingers() {
    val fourFingers = Swipe(Swipe.Direction.LEFT, /* touchCount= */ 4)
    assertTrue(BrailleImeGestureAction.isValid(fourFingers, /* oneHanded= */ true))
    assertTrue(BrailleImeGestureAction.isValid(fourFingers, /* oneHanded= */ false))
    assertTrue(!BrailleImeGestureAction.isValid(holdDot4SwipeRight, /* oneHanded= */ true))
    assertTrue(BrailleImeGestureAction.isValid(holdDot4SwipeRight, /* oneHanded= */ false))
  }

  @Test
  fun commandGivenToSpaceSwipeTakesItFromSpace() {
    val context = RuntimeEnvironment.getApplication()
    val swipeRight = Swipe(Swipe.Direction.RIGHT, /* touchCount= */ 1)
    BrailleImeGestureAction.assignCommand(context, swipeRight, "NEXT", /* oneHanded= */ false)
    assertEquals("NEXT", BrailleImeGestureAction.getCommand(context, swipeRight, false))
    assertTrue(BrailleImeGestureAction.getAction(context, swipeRight, false).isEmpty())
    assertEquals(
      listOf(swipeRight.id),
      BrailleImeGestureAction.getCommandGestures(context, "NEXT", false),
    )
    assertTrue(
      !BrailleImeGestureAction.getGesture(context, BrailleImeAction.ADD_SPACE_OR_NEXT_ITEM, false)
        .contains(swipeRight)
    )
  }

  @Test
  fun commandsOfOneHandedGesturesAreKeptApart() {
    val context = RuntimeEnvironment.getApplication()
    val swipeUp = Swipe(Swipe.Direction.UP, /* touchCount= */ 4)
    BrailleImeGestureAction.assignCommand(context, swipeUp, "BACK", /* oneHanded= */ false)
    assertEquals("BACK", BrailleImeGestureAction.getCommand(context, swipeUp, false))
    assertEquals(null, BrailleImeGestureAction.getCommand(context, swipeUp, true))
  }

  @Test
  fun gestureIdsReadBack() {
    assertEquals(holdDot4SwipeRight, BrailleImeGestureAction.gestureFromId(holdDot4SwipeRight.id))
    assertEquals(null, BrailleImeGestureAction.gestureFromId(UnassignedGesture().id))
  }
}
