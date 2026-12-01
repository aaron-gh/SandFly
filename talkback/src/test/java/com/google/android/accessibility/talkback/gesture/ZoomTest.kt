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

package com.google.android.accessibility.talkback.gesture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ZoomTest {
  private val width = 1080
  private val height = 2400
  private val pxPerMm = 16f

  private fun plan(item: Zoom.Box?, zoomIn: Boolean = true): Zoom.Pinch {
    val pinch = Zoom.plan(item, width, height, pxPerMm, zoomIn)
    assertNotNull(pinch)
    return pinch!!
  }

  @Test
  fun withoutFocusSpreadsAlongTheLongerSideOfTheScreenFromItsMiddle() {
    val pinch = plan(null)
    assertFalse(pinch.horizontal)
    assertEquals(540f, pinch.centreX, 0.01f)
    assertEquals(1200f, pinch.centreY, 0.01f)
    assertEquals(0.8f * height, pinch.toSpan, 0.01f)
    assertEquals(0.4f * 0.8f * height, pinch.fromSpan, 0.01f)
  }

  @Test
  fun zoomOutPinchesTheSameSpansTheOtherWay() {
    val item = Zoom.Box(0, 300, 1080, 1500)
    val spread = plan(item, zoomIn = true)
    val pinch = plan(item, zoomIn = false)
    assertTrue(spread.toSpan > spread.fromSpan)
    assertEquals(spread.fromSpan, pinch.toSpan, 0.01f)
    assertEquals(spread.toSpan, pinch.fromSpan, 0.01f)
    assertEquals(spread.centreX, pinch.centreX, 0.01f)
    assertEquals(spread.centreY, pinch.centreY, 0.01f)
  }

  @Test
  fun aWideItemGetsAHorizontalPinchOnItsCentre() {
    val pinch = plan(Zoom.Box(0, 300, 1080, 1100))
    assertTrue(pinch.horizontal)
    assertEquals(700f, pinch.centreY, 0.01f)
    assertEquals(540f, pinch.centreX, 0.01f)
  }

  @Test
  fun fingersStayAtLeastTheMinimumSpanApart() {
    val pinch = plan(Zoom.Box(400, 400, 500, 500))
    assertTrue(pinch.fromSpan >= Zoom.MIN_SPAN_MM * pxPerMm - 0.01f)
    assertTrue(pinch.toSpan > pinch.fromSpan)
  }

  @Test
  fun aSmallItemAtTheEdgeMovesThePinchOntoTheScreen() {
    val pinch = plan(Zoom.Box(0, 0, 200, 200))
    val margin = Zoom.EDGE_MARGIN_MM * pxPerMm
    for (index in 0..1) {
      val finger = pinch.finger(index)
      for (x in listOf(finger[0], finger[2])) {
        assertTrue("x $x", x >= margin - 0.01f && x <= width - margin + 0.01f)
      }
    }
    assertEquals(100f, pinch.centreY, 0.01f)
  }

  @Test
  fun anItemPartlyOffTheScreenIsCentredOnItsVisiblePart() {
    val pinch = plan(Zoom.Box(0, 1600, 1080, 4000))
    assertEquals(2000f, pinch.centreY, 0.01f)
  }

  @Test
  fun anItemOffTheScreenIsTreatedAsTheScreen() {
    assertEquals(plan(null), plan(Zoom.Box(0, 3000, 1080, 3500)))
  }

  @Test
  fun everyFingerStaysOnTheScreen() {
    val items =
      listOf(
        null,
        Zoom.Box(0, 0, width, height),
        Zoom.Box(1000, 2300, 1080, 2400),
        Zoom.Box(-500, -500, 50, 50),
        Zoom.Box(10, 1000, 1070, 1050),
      )
    for (item in items) {
      for (zoomIn in listOf(true, false)) {
        val pinch = plan(item, zoomIn)
        for (index in 0..1) {
          val finger = pinch.finger(index)
          for (i in listOf(0, 2)) assertTrue("$item x", finger[i] in 0f..width.toFloat())
          for (i in listOf(1, 3)) assertTrue("$item y", finger[i] in 0f..height.toFloat())
        }
      }
    }
  }

  @Test
  fun theTwoFingersMoveInOppositeDirections() {
    val pinch = plan(null)
    val first = pinch.finger(0)
    val second = pinch.finger(1)
    assertEquals(pinch.fromSpan, second[1] - first[1], 0.01f)
    assertEquals(pinch.toSpan, second[3] - first[3], 0.01f)
    assertTrue(first[3] < first[1])
    assertTrue(second[3] > second[1])
  }

  @Test
  fun noPinchWithoutAScreen() {
    assertNull(Zoom.plan(null, 0, 0, pxPerMm, zoomIn = true))
  }
}
