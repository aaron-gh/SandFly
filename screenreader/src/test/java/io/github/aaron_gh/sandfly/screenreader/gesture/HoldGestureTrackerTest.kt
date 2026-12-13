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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.accessibilityservice.AccessibilityService
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold
import io.github.aaron_gh.sandfly.utils.gestures.HoldGestureIds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HoldGestureTrackerTest {
  /** A path through each offset in [legs], as x and y pairs, in steps of 5 pixels. */
  private fun path(vararg legs: Float): List<FloatArray> {
    val points = mutableListOf(floatArrayOf(0f, 0f))
    var x = 0f
    var y = 0f
    for (i in legs.indices step 2) {
      repeat(10) {
        x += legs[i] / 10
        y += legs[i + 1] / 10
        points.add(floatArrayOf(x, y))
      }
    }
    return points
  }

  private fun classify(vararg legs: Float) = HoldGestureTracker.classifySwipe(path(*legs), MIN)

  @Test
  fun straightSwipes() {
    assertEquals(AccessibilityService.GESTURE_SWIPE_RIGHT, classify(100f, 0f))
    assertEquals(AccessibilityService.GESTURE_SWIPE_LEFT, classify(-100f, 10f))
    assertEquals(AccessibilityService.GESTURE_SWIPE_UP, classify(5f, -100f))
    assertEquals(AccessibilityService.GESTURE_SWIPE_DOWN, classify(0f, 100f))
  }

  @Test
  fun tooShortIsNoSwipe() {
    assertEquals(0, classify(40f, 0f))
  }

  @Test
  fun backAndForthSwipes() {
    assertEquals(AccessibilityService.GESTURE_SWIPE_RIGHT_AND_LEFT, classify(100f, 0f, -100f, 0f))
    assertEquals(AccessibilityService.GESTURE_SWIPE_UP_AND_DOWN, classify(0f, -100f, 0f, 90f))
  }

  @Test
  fun angleSwipes() {
    assertEquals(AccessibilityService.GESTURE_SWIPE_RIGHT_AND_UP, classify(100f, 0f, 0f, -100f))
    assertEquals(AccessibilityService.GESTURE_SWIPE_DOWN_AND_LEFT, classify(0f, 100f, -80f, 0f))
    assertEquals(AccessibilityService.GESTURE_SWIPE_LEFT_AND_DOWN, classify(-100f, 0f, 0f, 60f))
  }

  @Test
  fun aShortTurnAtTheEndIsAStraightSwipe() {
    assertEquals(AccessibilityService.GESTURE_SWIPE_RIGHT, classify(100f, 0f, 0f, -15f))
  }

  @Test
  fun idsFollowTheirOrder() {
    assertEquals(GestureManifold.GESTURE_HOLD_1_FINGER_TAP, HoldGestureIds.tap(1, 1))
    assertEquals(GestureManifold.GESTURE_HOLD_3_FINGER_TRIPLE_TAP, HoldGestureIds.tap(3, 3))
    assertEquals(
      GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_DOWN,
      HoldGestureIds.swipe(2, AccessibilityService.GESTURE_SWIPE_LEFT_AND_DOWN),
    )
    assertEquals(
      GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_DOWN,
      HoldGestureIds.swipe(3, AccessibilityService.GESTURE_SWIPE_RIGHT_AND_DOWN),
    )
    assertEquals(
      GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_DOUBLE_TAP,
      HoldGestureIds.cornerTap(HoldGestureIds.BOTTOM_LEFT, 2),
    )
    assertEquals(
      GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_BOTTOM,
      HoldGestureIds.edgeSwipeAlong(HoldGestureIds.BOTTOM, AccessibilityService.GESTURE_SWIPE_LEFT),
    )
    assertEquals(0, HoldGestureIds.edgeSwipeAlong(HoldGestureIds.BOTTOM, AccessibilityService.GESTURE_SWIPE_UP))
    assertEquals(83 * 9, HoldGestureIds.all().size)
    assertEquals(83 * 9, HoldGestureIds.all().toSet().size)
    assertTrue(HoldGestureIds.all().all { HoldGestureIds.isHoldGesture(it) })
  }

  @Test
  fun zonedGesturesMapBackToTheirGestureAndZone() {
    for (zone in 1..HoldGestureIds.ZONES) {
      for (i in 0 until HoldGestureIds.PER_ZONE) {
        val anywhere = GestureManifold.GESTURE_HOLD_1_FINGER_TAP - i
        val zoned = HoldGestureIds.inZone(zone, anywhere)
        assertEquals(zone, HoldGestureIds.zoneOf(zoned))
        assertEquals(anywhere, HoldGestureIds.anywhereOf(zoned))
        assertEquals((zone - 1) * HoldGestureIds.PER_ZONE + i, HoldGestureIds.zonedIndex(zoned))
      }
    }
    assertEquals(-1, HoldGestureIds.zonedIndex(GestureManifold.GESTURE_HOLD_1_FINGER_TAP))
    assertEquals(-1, HoldGestureIds.zonedIndex(-1000))
    assertEquals(
      listOf(HoldGestureIds.BOTTOM_LEFT_QUARTER, HoldGestureIds.BOTTOM_HALF, HoldGestureIds.LEFT_HALF),
      HoldGestureIds.zonesAt(10f, 400f, 320, 470).toList(),
    )
  }

  private companion object {
    const val MIN = 50f
  }
}
