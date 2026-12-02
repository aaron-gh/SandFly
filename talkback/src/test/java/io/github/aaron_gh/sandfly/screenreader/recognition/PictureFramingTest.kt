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

package com.google.android.accessibility.talkback.recognition

import com.google.android.accessibility.talkback.recognition.FramingInstruction.HOLD_STILL
import com.google.android.accessibility.talkback.recognition.FramingInstruction.MOVE_CLOSER
import com.google.android.accessibility.talkback.recognition.FramingInstruction.MOVE_DOWN
import com.google.android.accessibility.talkback.recognition.FramingInstruction.MOVE_FARTHER
import com.google.android.accessibility.talkback.recognition.FramingInstruction.MOVE_LEFT
import com.google.android.accessibility.talkback.recognition.FramingInstruction.MOVE_RIGHT
import com.google.android.accessibility.talkback.recognition.FramingInstruction.MOVE_UP
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PictureFramingTest {
  // An upright portrait frame, as a phone held upright shows it: 720 wide, 1280 high.
  private val w = 720
  private val h = 1280

  private fun decide(vararg boxes: TextBox, width: Int = w, height: Int = h) =
    PictureFraming.decide(PictureFraming.union(boxes.toList(), width, height)!!, width, height)

  @Test
  fun unionCoversEveryBox_clippedToTheFrame() {
    assertEquals(
      TextBox(0, 100, 600, 900),
      PictureFraming.union(listOf(TextBox(-20, 100, 300, 400), TextBox(200, 500, 600, 900)), w, h),
    )
  }

  @Test
  fun noBoxOrOnlyEmptyBoxes_isNoText() {
    assertNull(PictureFraming.union(emptyList(), w, h))
    assertNull(PictureFraming.union(listOf(TextBox(10, 10, 10, 50), TextBox(800, 10, 900, 50)), w, h))
    assertNull(PictureFraming.union(listOf(TextBox(10, 10, 100, 50)), 0, 0))
  }

  @Test
  fun centredTextFillingTheFrame_holdsStill() {
    assertEquals(HOLD_STILL, decide(TextBox(100, 200, 620, 1080)))
  }

  @Test
  fun smallTextInTheMiddle_movesCloser() {
    // 200 x 300 of 720 x 1280 is 6.5%.
    assertEquals(MOVE_CLOSER, decide(TextBox(260, 490, 460, 790)))
  }

  /**
   * Text cut off at an edge of the upright frame goes on beyond that edge of what the rear camera
   * sees, so the phone moves that way: the image isn't mirrored for the rear camera.
   */
  @Test
  fun textTouchingOneEdge_movesTowardsThatEdge() {
    assertEquals(MOVE_LEFT, decide(TextBox(0, 300, 500, 1000)))
    assertEquals(MOVE_RIGHT, decide(TextBox(200, 300, 720, 1000)))
    assertEquals(MOVE_UP, decide(TextBox(100, 0, 620, 900)))
    assertEquals(MOVE_DOWN, decide(TextBox(100, 300, 620, 1280)))
  }

  @Test
  fun textWithinTheMargin_touchesTheEdge() {
    // 3% of 720 is 21.6 pixels.
    assertEquals(MOVE_LEFT, decide(TextBox(20, 300, 500, 1000)))
    assertEquals(HOLD_STILL, decide(TextBox(30, 300, 500, 1000)))
  }

  @Test
  fun edgeMovesFollowTheUprightFrame_inLandscapeToo() {
    // With the phone and screen turned to landscape, the frame is 1280 wide and 720 high.
    assertEquals(MOVE_RIGHT, decide(TextBox(400, 100, 1280, 600), width = 1280, height = 720))
    assertEquals(MOVE_UP, decide(TextBox(300, 0, 1000, 500), width = 1280, height = 720))
  }

  @Test
  fun textPastOppositeEdgesOrThreeEdges_movesFarther() {
    assertEquals(MOVE_FARTHER, decide(TextBox(0, 300, 720, 1000)))
    assertEquals(MOVE_FARTHER, decide(TextBox(100, 0, 600, 1280)))
    assertEquals(MOVE_FARTHER, decide(TextBox(0, 0, 720, 900)))
  }

  @Test
  fun textInACorner_movesAlongTheSideWithMoreRoom() {
    // Top left corner: 420 pixels free on the right, 280 below.
    assertEquals(MOVE_LEFT, decide(TextBox(0, 0, 300, 1000)))
    // Top left corner: 120 pixels free on the right, 680 below.
    assertEquals(MOVE_UP, decide(TextBox(0, 0, 600, 600)))
    // Bottom right corner: 500 pixels free on the left, 100 above.
    assertEquals(MOVE_RIGHT, decide(TextBox(500, 100, 720, 1280)))
    // Bottom right corner: 100 pixels free on the left, 900 above.
    assertEquals(MOVE_DOWN, decide(TextBox(100, 900, 720, 1280)))
  }

  @Test
  fun edgesComeBeforeSize() {
    // Small, but cut off at the left edge.
    assertEquals(MOVE_LEFT, decide(TextBox(0, 600, 100, 700)))
  }

  @Test
  fun severalBlocks_areFramedTogether() {
    // Each block is small, but together they fill the frame.
    assertEquals(HOLD_STILL, decide(TextBox(100, 100, 300, 200), TextBox(400, 1000, 620, 1100)))
    // One block at the right edge moves the phone right.
    assertEquals(MOVE_RIGHT, decide(TextBox(100, 100, 400, 1000), TextBox(500, 400, 720, 500)))
  }

  @Test
  fun moved_comparesCentreAndSize() {
    val text = TextBox(100, 200, 600, 1000)
    assertFalse(PictureFraming.moved(text, TextBox(110, 210, 610, 1010), w, h))
    assertTrue(PictureFraming.moved(text, TextBox(140, 200, 640, 1000), w, h))
    assertTrue(PictureFraming.moved(text, TextBox(100, 200, 600, 1100), w, h))
  }

  @Test
  fun rotating_aboveTheAngularSpeed() {
    assertFalse(PictureFraming.rotating(0.05f, 0.05f, 0.05f))
    assertTrue(PictureFraming.rotating(0.1f, 0.1f, 0.1f))
  }

  @Test
  fun throttle_speaksChangesOnly_andNotTooOften() {
    val throttle = InstructionThrottle(1_500L)
    assertEquals(MOVE_LEFT, throttle.next(MOVE_LEFT, 0L))
    assertNull(throttle.next(MOVE_LEFT, 2_000L))
    val later = InstructionThrottle(1_500L)
    assertEquals(MOVE_LEFT, later.next(MOVE_LEFT, 10_000L))
    // Changed too soon: not spoken, and spoken once the interval has passed if it still holds.
    assertNull(later.next(MOVE_UP, 10_500L))
    assertNull(later.next(MOVE_UP, 11_400L))
    assertEquals(MOVE_UP, later.next(MOVE_UP, 11_500L))
    assertNull(later.next(MOVE_UP, 20_000L))
    assertEquals(HOLD_STILL, later.next(HOLD_STILL, 20_000L))
  }

  @Test
  fun throttle_speaksTheFirstInstructionAtOnce() {
    assertEquals(HOLD_STILL, InstructionThrottle().next(HOLD_STILL, 0L))
  }

  @Test
  fun steady_afterStillForTheWholeTime() {
    val steady = SteadyDetector(1_000L)
    assertFalse(steady.isSteady(0L))
    steady.update(0L, moving = false)
    steady.update(500L, moving = false)
    assertFalse(steady.isSteady(999L))
    assertTrue(steady.isSteady(1_000L))
  }

  @Test
  fun steady_restartsAfterAMove() {
    val steady = SteadyDetector(1_000L)
    steady.update(0L, moving = false)
    steady.update(800L, moving = true)
    steady.update(900L, moving = false)
    assertFalse(steady.isSteady(1_500L))
    assertTrue(steady.isSteady(1_900L))
  }
}
