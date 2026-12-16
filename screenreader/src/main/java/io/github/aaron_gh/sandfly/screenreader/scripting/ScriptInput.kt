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

package io.github.aaron_gh.sandfly.screenreader.scripting

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.FingerprintGestureController
import android.annotation.SuppressLint
import android.content.Context
import android.view.KeyEvent
import androidx.annotation.StringRes
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold
import io.github.aaron_gh.sandfly.utils.gestures.HoldGestureIds
import io.github.aaron_gh.sandfly.utils.gestures.TwoStrokeSwipeIds

@SuppressLint("InlinedApi")
object ScriptInput {
  /**
   * Keys that run a command. [plain] keys are pressed without the SandFly modifier. Only the first
   * keys of two after each other can be plain; the second never includes the SandFly modifier.
   */
  data class Keys(
    val modifiers: Int,
    val keyCode: Int,
    val next: Keys? = null,
    val plain: Boolean = false,
  ) {
    val id: String
      get() =
        (if (plain) PLAIN_ID else "") + "$modifiers:$keyCode" + next?.let { ">${it.id}" }.orEmpty()

    val first: Keys
      get() = copy(next = null)
  }

  // The zones of hold gestures by name, set before the gestures that use them.
  private val HOLD_ZONE_NAMES =
    listOf(
      HoldGestureIds.TOP_HALF to "TopHalf",
      HoldGestureIds.BOTTOM_HALF to "BottomHalf",
      HoldGestureIds.LEFT_HALF to "LeftHalf",
      HoldGestureIds.RIGHT_HALF to "RightHalf",
      HoldGestureIds.TOP_LEFT_QUARTER to "TopLeftQuarter",
      HoldGestureIds.TOP_RIGHT_QUARTER to "TopRightQuarter",
      HoldGestureIds.BOTTOM_LEFT_QUARTER to "BottomLeftQuarter",
      HoldGestureIds.BOTTOM_RIGHT_QUARTER to "BottomRightQuarter",
    )

  private val gestures: Map<String, Int> =
    linkedMapOf(
      "swipeUp" to AccessibilityService.GESTURE_SWIPE_UP,
      "swipeDown" to AccessibilityService.GESTURE_SWIPE_DOWN,
      "swipeLeft" to AccessibilityService.GESTURE_SWIPE_LEFT,
      "swipeRight" to AccessibilityService.GESTURE_SWIPE_RIGHT,
      "swipeUpThenDown" to AccessibilityService.GESTURE_SWIPE_UP_AND_DOWN,
      "swipeDownThenUp" to AccessibilityService.GESTURE_SWIPE_DOWN_AND_UP,
      "swipeLeftThenRight" to AccessibilityService.GESTURE_SWIPE_LEFT_AND_RIGHT,
      "swipeRightThenLeft" to AccessibilityService.GESTURE_SWIPE_RIGHT_AND_LEFT,
      "swipeUpThenLeft" to AccessibilityService.GESTURE_SWIPE_UP_AND_LEFT,
      "swipeUpThenRight" to AccessibilityService.GESTURE_SWIPE_UP_AND_RIGHT,
      "swipeDownThenLeft" to AccessibilityService.GESTURE_SWIPE_DOWN_AND_LEFT,
      "swipeDownThenRight" to AccessibilityService.GESTURE_SWIPE_DOWN_AND_RIGHT,
      "swipeLeftThenUp" to AccessibilityService.GESTURE_SWIPE_LEFT_AND_UP,
      "swipeLeftThenDown" to AccessibilityService.GESTURE_SWIPE_LEFT_AND_DOWN,
      "swipeRightThenUp" to AccessibilityService.GESTURE_SWIPE_RIGHT_AND_UP,
      "swipeRightThenDown" to AccessibilityService.GESTURE_SWIPE_RIGHT_AND_DOWN,
      "doubleTap" to AccessibilityService.GESTURE_DOUBLE_TAP,
      "doubleTapAndHold" to AccessibilityService.GESTURE_DOUBLE_TAP_AND_HOLD,
      "twoFingerTap" to AccessibilityService.GESTURE_2_FINGER_SINGLE_TAP,
      "twoFingerDoubleTap" to AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP,
      "twoFingerTripleTap" to AccessibilityService.GESTURE_2_FINGER_TRIPLE_TAP,
      "twoFingerTapAndHold" to GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_AND_HOLD,
      "twoFingerDoubleTapAndHold" to AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP_AND_HOLD,
      "twoFingerTripleTapAndHold" to AccessibilityService.GESTURE_2_FINGER_TRIPLE_TAP_AND_HOLD,
      "twoFingerSwipeUp" to AccessibilityService.GESTURE_2_FINGER_SWIPE_UP,
      "twoFingerSwipeDown" to AccessibilityService.GESTURE_2_FINGER_SWIPE_DOWN,
      "twoFingerSwipeLeft" to AccessibilityService.GESTURE_2_FINGER_SWIPE_LEFT,
      "twoFingerSwipeRight" to AccessibilityService.GESTURE_2_FINGER_SWIPE_RIGHT,
      "twoFingerRotateClockwise" to GestureManifold.GESTURE_2_FINGER_ROTATE_CLOCKWISE,
      "twoFingerRotateCounterclockwise" to
        GestureManifold.GESTURE_2_FINGER_ROTATE_COUNTERCLOCKWISE,
      "threeFingerTap" to AccessibilityService.GESTURE_3_FINGER_SINGLE_TAP,
      "threeFingerDoubleTap" to AccessibilityService.GESTURE_3_FINGER_DOUBLE_TAP,
      "threeFingerTripleTap" to AccessibilityService.GESTURE_3_FINGER_TRIPLE_TAP,
      "threeFingerQuadrupleTap" to GestureManifold.GESTURE_3_FINGER_QUADRUPLE_TAP,
      "threeFingerTapAndHold" to AccessibilityService.GESTURE_3_FINGER_SINGLE_TAP_AND_HOLD,
      "threeFingerDoubleTapAndHold" to AccessibilityService.GESTURE_3_FINGER_DOUBLE_TAP_AND_HOLD,
      "threeFingerTripleTapAndHold" to AccessibilityService.GESTURE_3_FINGER_TRIPLE_TAP_AND_HOLD,
      "threeFingerSwipeUp" to AccessibilityService.GESTURE_3_FINGER_SWIPE_UP,
      "threeFingerSwipeDown" to AccessibilityService.GESTURE_3_FINGER_SWIPE_DOWN,
      "threeFingerSwipeLeft" to AccessibilityService.GESTURE_3_FINGER_SWIPE_LEFT,
      "threeFingerSwipeRight" to AccessibilityService.GESTURE_3_FINGER_SWIPE_RIGHT,
      "fourFingerTap" to AccessibilityService.GESTURE_4_FINGER_SINGLE_TAP,
      "fourFingerDoubleTap" to AccessibilityService.GESTURE_4_FINGER_DOUBLE_TAP,
      "fourFingerTripleTap" to AccessibilityService.GESTURE_4_FINGER_TRIPLE_TAP,
      "fourFingerDoubleTapAndHold" to AccessibilityService.GESTURE_4_FINGER_DOUBLE_TAP_AND_HOLD,
      "fourFingerSwipeUp" to AccessibilityService.GESTURE_4_FINGER_SWIPE_UP,
      "fourFingerSwipeDown" to AccessibilityService.GESTURE_4_FINGER_SWIPE_DOWN,
      "fourFingerSwipeLeft" to AccessibilityService.GESTURE_4_FINGER_SWIPE_LEFT,
      "fourFingerSwipeRight" to AccessibilityService.GESTURE_4_FINGER_SWIPE_RIGHT,
      // SandFly's own gestures, which it recognizes only while a command or a script uses them.
      "tripleTap" to GestureManifold.GESTURE_TRIPLE_TAP,
      "quadrupleTap" to GestureManifold.GESTURE_QUADRUPLE_TAP,
      "edgeSwipeUpFromBottom" to GestureManifold.GESTURE_EDGE_SWIPE_UP_FROM_BOTTOM,
      "edgeLongSwipeUpFromBottom" to GestureManifold.GESTURE_EDGE_LONG_SWIPE_UP_FROM_BOTTOM,
      "edgeSwipeDownFromTopLeft" to GestureManifold.GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_LEFT,
      "edgeLongSwipeDownFromTopLeft" to GestureManifold.GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_LEFT,
      "edgeSwipeDownFromTopRight" to GestureManifold.GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_RIGHT,
      "edgeLongSwipeDownFromTopRight" to GestureManifold.GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_RIGHT,
      "edgeSwipeRightFromLeftTop" to GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_FROM_LEFT_TOP,
      "edgeLongSwipeRightFromLeftTop" to GestureManifold.GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_TOP,
      "edgeSwipeRightFromLeftBottom" to GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_FROM_LEFT_BOTTOM,
      "edgeLongSwipeRightFromLeftBottom" to GestureManifold.GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_BOTTOM,
      "edgeSwipeLeftFromRightTop" to GestureManifold.GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_TOP,
      "edgeLongSwipeLeftFromRightTop" to GestureManifold.GESTURE_EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_TOP,
      "edgeSwipeLeftFromRightBottom" to GestureManifold.GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_BOTTOM,
      "edgeLongSwipeLeftFromRightBottom" to GestureManifold.GESTURE_EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_BOTTOM,
      "edgeSwipeUpAlongLeft" to GestureManifold.GESTURE_EDGE_SWIPE_UP_ALONG_LEFT,
      "edgeSwipeDownAlongLeft" to GestureManifold.GESTURE_EDGE_SWIPE_DOWN_ALONG_LEFT,
      "edgeSwipeUpAlongRight" to GestureManifold.GESTURE_EDGE_SWIPE_UP_ALONG_RIGHT,
      "edgeSwipeDownAlongRight" to GestureManifold.GESTURE_EDGE_SWIPE_DOWN_ALONG_RIGHT,
      "edgeSwipeLeftAlongTop" to GestureManifold.GESTURE_EDGE_SWIPE_LEFT_ALONG_TOP,
      "edgeSwipeRightAlongTop" to GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_ALONG_TOP,
      "edgeSwipeLeftAlongBottom" to GestureManifold.GESTURE_EDGE_SWIPE_LEFT_ALONG_BOTTOM,
      "edgeSwipeRightAlongBottom" to GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_ALONG_BOTTOM,
      "cornerTapTopLeft" to GestureManifold.GESTURE_CORNER_TOP_LEFT_TAP,
      "cornerDoubleTapTopLeft" to GestureManifold.GESTURE_CORNER_TOP_LEFT_DOUBLE_TAP,
      "cornerTripleTapTopLeft" to GestureManifold.GESTURE_CORNER_TOP_LEFT_TRIPLE_TAP,
      "cornerDoubleTapAndHoldTopLeft" to
        GestureManifold.GESTURE_CORNER_TOP_LEFT_DOUBLE_TAP_AND_HOLD,
      "cornerTripleTapAndHoldTopLeft" to
        GestureManifold.GESTURE_CORNER_TOP_LEFT_TRIPLE_TAP_AND_HOLD,
      "cornerTapTopRight" to GestureManifold.GESTURE_CORNER_TOP_RIGHT_TAP,
      "cornerDoubleTapTopRight" to GestureManifold.GESTURE_CORNER_TOP_RIGHT_DOUBLE_TAP,
      "cornerTripleTapTopRight" to GestureManifold.GESTURE_CORNER_TOP_RIGHT_TRIPLE_TAP,
      "cornerDoubleTapAndHoldTopRight" to
        GestureManifold.GESTURE_CORNER_TOP_RIGHT_DOUBLE_TAP_AND_HOLD,
      "cornerTripleTapAndHoldTopRight" to
        GestureManifold.GESTURE_CORNER_TOP_RIGHT_TRIPLE_TAP_AND_HOLD,
      "cornerTapBottomLeft" to GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_TAP,
      "cornerDoubleTapBottomLeft" to GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_DOUBLE_TAP,
      "cornerTripleTapBottomLeft" to GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_TRIPLE_TAP,
      "cornerDoubleTapAndHoldBottomLeft" to
        GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_DOUBLE_TAP_AND_HOLD,
      "cornerTripleTapAndHoldBottomLeft" to
        GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_TRIPLE_TAP_AND_HOLD,
      "cornerTapBottomRight" to GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_TAP,
      "cornerDoubleTapBottomRight" to GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_DOUBLE_TAP,
      "cornerTripleTapBottomRight" to GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_TRIPLE_TAP,
      "cornerDoubleTapAndHoldBottomRight" to
        GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_DOUBLE_TAP_AND_HOLD,
      "cornerTripleTapAndHoldBottomRight" to
        GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_TRIPLE_TAP_AND_HOLD,
      "twoFingerTapThenSwipeUp" to GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_SWIPE_UP,
      "twoFingerTapThenSwipeDown" to GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_SWIPE_DOWN,
      "twoFingerTapThenSwipeLeft" to GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_SWIPE_LEFT,
      "twoFingerTapThenSwipeRight" to GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_SWIPE_RIGHT,
      "twoFingerDoubleTapThenSwipeUp" to GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_UP,
      "twoFingerDoubleTapThenSwipeDown" to GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_DOWN,
      "twoFingerDoubleTapThenSwipeLeft" to GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_LEFT,
      "twoFingerDoubleTapThenSwipeRight" to GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_SWIPE_RIGHT,
      "twoFingerTripleTapThenSwipeUp" to GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_UP,
      "twoFingerTripleTapThenSwipeDown" to GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_DOWN,
      "twoFingerTripleTapThenSwipeLeft" to GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_LEFT,
      "twoFingerTripleTapThenSwipeRight" to GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_SWIPE_RIGHT,
      "threeFingerTapThenSwipeUp" to GestureManifold.GESTURE_3_FINGER_SINGLE_TAP_SWIPE_UP,
      "threeFingerTapThenSwipeDown" to GestureManifold.GESTURE_3_FINGER_SINGLE_TAP_SWIPE_DOWN,
      "threeFingerTapThenSwipeLeft" to GestureManifold.GESTURE_3_FINGER_SINGLE_TAP_SWIPE_LEFT,
      "threeFingerTapThenSwipeRight" to GestureManifold.GESTURE_3_FINGER_SINGLE_TAP_SWIPE_RIGHT,
      "threeFingerDoubleTapThenSwipeUp" to GestureManifold.GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_UP,
      "threeFingerDoubleTapThenSwipeDown" to GestureManifold.GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_DOWN,
      "threeFingerDoubleTapThenSwipeLeft" to GestureManifold.GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_LEFT,
      "threeFingerDoubleTapThenSwipeRight" to
        GestureManifold.GESTURE_3_FINGER_DOUBLE_TAP_SWIPE_RIGHT,
      "threeFingerTripleTapThenSwipeUp" to GestureManifold.GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_UP,
      "threeFingerTripleTapThenSwipeDown" to GestureManifold.GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_DOWN,
      "threeFingerTripleTapThenSwipeLeft" to GestureManifold.GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_LEFT,
      "threeFingerTripleTapThenSwipeRight" to
        GestureManifold.GESTURE_3_FINGER_TRIPLE_TAP_SWIPE_RIGHT,
      "fourFingerTapThenSwipeUp" to GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_SWIPE_UP,
      "fourFingerTapThenSwipeDown" to GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_SWIPE_DOWN,
      "fourFingerTapThenSwipeLeft" to GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_SWIPE_LEFT,
      "fourFingerTapThenSwipeRight" to GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_SWIPE_RIGHT,
      "fourFingerDoubleTapThenSwipeUp" to GestureManifold.GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_UP,
      "fourFingerDoubleTapThenSwipeDown" to GestureManifold.GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_DOWN,
      "fourFingerDoubleTapThenSwipeLeft" to GestureManifold.GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_LEFT,
      "fourFingerDoubleTapThenSwipeRight" to
        GestureManifold.GESTURE_4_FINGER_DOUBLE_TAP_SWIPE_RIGHT,
      "fourFingerTripleTapThenSwipeUp" to GestureManifold.GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_UP,
      "fourFingerTripleTapThenSwipeDown" to GestureManifold.GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_DOWN,
      "fourFingerTripleTapThenSwipeLeft" to GestureManifold.GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_LEFT,
      "fourFingerTripleTapThenSwipeRight" to
        GestureManifold.GESTURE_4_FINGER_TRIPLE_TAP_SWIPE_RIGHT,
      "twoFingerTapThenOneFingerSwipeUp" to
        GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_UP,
      "twoFingerTapThenOneFingerSwipeDown" to
        GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_DOWN,
      "twoFingerTapThenOneFingerSwipeLeft" to
        GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_LEFT,
      "twoFingerTapThenOneFingerSwipeRight" to
        GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_RIGHT,
      "twoFingerDoubleTapThenOneFingerSwipeUp" to
        GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_UP,
      "twoFingerDoubleTapThenOneFingerSwipeDown" to
        GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_DOWN,
      "twoFingerDoubleTapThenOneFingerSwipeLeft" to
        GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_LEFT,
      "twoFingerDoubleTapThenOneFingerSwipeRight" to
        GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_1_FINGER_SWIPE_RIGHT,
      "twoFingerTripleTapThenOneFingerSwipeUp" to
        GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_UP,
      "twoFingerTripleTapThenOneFingerSwipeDown" to
        GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_DOWN,
      "twoFingerTripleTapThenOneFingerSwipeLeft" to
        GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_LEFT,
      "twoFingerTripleTapThenOneFingerSwipeRight" to
        GestureManifold.GESTURE_2_FINGER_TRIPLE_TAP_1_FINGER_SWIPE_RIGHT,
      "twoFingerPinch" to GestureManifold.GESTURE_2_FINGER_PINCH,
      "twoFingerSpread" to GestureManifold.GESTURE_2_FINGER_SPREAD,
      "threeFingerPinch" to GestureManifold.GESTURE_3_FINGER_PINCH,
      "threeFingerSpread" to GestureManifold.GESTURE_3_FINGER_SPREAD,
      "fourFingerPinch" to GestureManifold.GESTURE_4_FINGER_PINCH,
      "fourFingerSpread" to GestureManifold.GESTURE_4_FINGER_SPREAD,
      "twoFingerScrub" to GestureManifold.GESTURE_2_FINGER_SCRUB,
      "twoFingerSwipeUpThenLeft" to GestureManifold.GESTURE_2_FINGER_SWIPE_UP_AND_LEFT,
      "twoFingerSwipeUpThenRight" to GestureManifold.GESTURE_2_FINGER_SWIPE_UP_AND_RIGHT,
      "twoFingerSwipeDownThenLeft" to GestureManifold.GESTURE_2_FINGER_SWIPE_DOWN_AND_LEFT,
      "twoFingerSwipeDownThenRight" to GestureManifold.GESTURE_2_FINGER_SWIPE_DOWN_AND_RIGHT,
      "twoFingerSwipeLeftThenUp" to GestureManifold.GESTURE_2_FINGER_SWIPE_LEFT_AND_UP,
      "twoFingerSwipeLeftThenDown" to GestureManifold.GESTURE_2_FINGER_SWIPE_LEFT_AND_DOWN,
      "twoFingerSwipeRightThenUp" to GestureManifold.GESTURE_2_FINGER_SWIPE_RIGHT_AND_UP,
      "twoFingerSwipeRightThenDown" to GestureManifold.GESTURE_2_FINGER_SWIPE_RIGHT_AND_DOWN,
      "swipeUpAndHold" to GestureManifold.GESTURE_SWIPE_UP_AND_HOLD,
      "swipeDownAndHold" to GestureManifold.GESTURE_SWIPE_DOWN_AND_HOLD,
      "swipeLeftAndHold" to GestureManifold.GESTURE_SWIPE_LEFT_AND_HOLD,
      "swipeRightAndHold" to GestureManifold.GESTURE_SWIPE_RIGHT_AND_HOLD,
      "swipeUpThenDownAndHold" to GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_AND_HOLD,
      "swipeDownThenUpAndHold" to GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_AND_HOLD,
      "swipeLeftThenRightAndHold" to GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_AND_HOLD,
      "swipeRightThenLeftAndHold" to GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_AND_HOLD,
      "swipeUpThenLeftAndHold" to GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_AND_HOLD,
      "swipeUpThenRightAndHold" to GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_AND_HOLD,
      "swipeDownThenLeftAndHold" to GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_AND_HOLD,
      "swipeDownThenRightAndHold" to GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_AND_HOLD,
      "swipeLeftThenUpAndHold" to GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_AND_HOLD,
      "swipeLeftThenDownAndHold" to GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_AND_HOLD,
      "swipeRightThenUpAndHold" to GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_AND_HOLD,
      "swipeRightThenDownAndHold" to GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_AND_HOLD,
      "swipeUpThenDownThenUp" to GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_AND_UP,
      "swipeUpThenDownThenLeft" to GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_AND_LEFT,
      "swipeUpThenDownThenRight" to GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_AND_RIGHT,
      "swipeUpThenLeftThenUp" to GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_AND_UP,
      "swipeUpThenLeftThenDown" to GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_AND_DOWN,
      "swipeUpThenLeftThenRight" to GestureManifold.GESTURE_SWIPE_UP_AND_LEFT_AND_RIGHT,
      "swipeUpThenRightThenUp" to GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_AND_UP,
      "swipeUpThenRightThenDown" to GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_AND_DOWN,
      "swipeUpThenRightThenLeft" to GestureManifold.GESTURE_SWIPE_UP_AND_RIGHT_AND_LEFT,
      "swipeDownThenUpThenDown" to GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_AND_DOWN,
      "swipeDownThenUpThenLeft" to GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_AND_LEFT,
      "swipeDownThenUpThenRight" to GestureManifold.GESTURE_SWIPE_DOWN_AND_UP_AND_RIGHT,
      "swipeDownThenLeftThenUp" to GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_AND_UP,
      "swipeDownThenLeftThenDown" to GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_AND_DOWN,
      "swipeDownThenLeftThenRight" to GestureManifold.GESTURE_SWIPE_DOWN_AND_LEFT_AND_RIGHT,
      "swipeDownThenRightThenUp" to GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_AND_UP,
      "swipeDownThenRightThenDown" to GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_AND_DOWN,
      "swipeDownThenRightThenLeft" to GestureManifold.GESTURE_SWIPE_DOWN_AND_RIGHT_AND_LEFT,
      "swipeLeftThenUpThenDown" to GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_AND_DOWN,
      "swipeLeftThenUpThenLeft" to GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_AND_LEFT,
      "swipeLeftThenUpThenRight" to GestureManifold.GESTURE_SWIPE_LEFT_AND_UP_AND_RIGHT,
      "swipeLeftThenDownThenUp" to GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_AND_UP,
      "swipeLeftThenDownThenLeft" to GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_AND_LEFT,
      "swipeLeftThenDownThenRight" to GestureManifold.GESTURE_SWIPE_LEFT_AND_DOWN_AND_RIGHT,
      "swipeLeftThenRightThenUp" to GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_AND_UP,
      "swipeLeftThenRightThenDown" to GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_AND_DOWN,
      "swipeLeftThenRightThenLeft" to GestureManifold.GESTURE_SWIPE_LEFT_AND_RIGHT_AND_LEFT,
      "swipeRightThenUpThenDown" to GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_AND_DOWN,
      "swipeRightThenUpThenLeft" to GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_AND_LEFT,
      "swipeRightThenUpThenRight" to GestureManifold.GESTURE_SWIPE_RIGHT_AND_UP_AND_RIGHT,
      "swipeRightThenDownThenUp" to GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_AND_UP,
      "swipeRightThenDownThenLeft" to GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_AND_LEFT,
      "swipeRightThenDownThenRight" to GestureManifold.GESTURE_SWIPE_RIGHT_AND_DOWN_AND_RIGHT,
      "swipeRightThenLeftThenUp" to GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_AND_UP,
      "swipeRightThenLeftThenDown" to GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_AND_DOWN,
      "swipeRightThenLeftThenRight" to GestureManifold.GESTURE_SWIPE_RIGHT_AND_LEFT_AND_RIGHT,
      "holdThenTap" to GestureManifold.GESTURE_HOLD_1_FINGER_TAP,
      "holdThenDoubleTap" to GestureManifold.GESTURE_HOLD_1_FINGER_DOUBLE_TAP,
      "holdThenTripleTap" to GestureManifold.GESTURE_HOLD_1_FINGER_TRIPLE_TAP,
      "holdThenSwipeUp" to GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP,
      "holdThenSwipeDown" to GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN,
      "holdThenSwipeLeft" to GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT,
      "holdThenSwipeRight" to GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT,
      "holdThenSwipeUpThenDown" to GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_DOWN,
      "holdThenSwipeDownThenUp" to GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_UP,
      "holdThenSwipeLeftThenRight" to GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_RIGHT,
      "holdThenSwipeRightThenLeft" to GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_LEFT,
      "holdThenSwipeUpThenLeft" to GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_LEFT,
      "holdThenSwipeUpThenRight" to GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_UP_AND_RIGHT,
      "holdThenSwipeDownThenLeft" to GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_LEFT,
      "holdThenSwipeDownThenRight" to GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_DOWN_AND_RIGHT,
      "holdThenSwipeLeftThenUp" to GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_UP,
      "holdThenSwipeLeftThenDown" to GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_LEFT_AND_DOWN,
      "holdThenSwipeRightThenUp" to GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_UP,
      "holdThenSwipeRightThenDown" to GestureManifold.GESTURE_HOLD_1_FINGER_SWIPE_RIGHT_AND_DOWN,
      "holdThenTwoFingerTap" to GestureManifold.GESTURE_HOLD_2_FINGER_TAP,
      "holdThenTwoFingerDoubleTap" to GestureManifold.GESTURE_HOLD_2_FINGER_DOUBLE_TAP,
      "holdThenTwoFingerTripleTap" to GestureManifold.GESTURE_HOLD_2_FINGER_TRIPLE_TAP,
      "holdThenTwoFingerSwipeUp" to GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP,
      "holdThenTwoFingerSwipeDown" to GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN,
      "holdThenTwoFingerSwipeLeft" to GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT,
      "holdThenTwoFingerSwipeRight" to GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT,
      "holdThenTwoFingerSwipeUpThenDown" to GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_DOWN,
      "holdThenTwoFingerSwipeDownThenUp" to GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_UP,
      "holdThenTwoFingerSwipeLeftThenRight" to GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_RIGHT,
      "holdThenTwoFingerSwipeRightThenLeft" to GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_LEFT,
      "holdThenTwoFingerSwipeUpThenLeft" to GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_LEFT,
      "holdThenTwoFingerSwipeUpThenRight" to GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_UP_AND_RIGHT,
      "holdThenTwoFingerSwipeDownThenLeft" to GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_LEFT,
      "holdThenTwoFingerSwipeDownThenRight" to GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_DOWN_AND_RIGHT,
      "holdThenTwoFingerSwipeLeftThenUp" to GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_UP,
      "holdThenTwoFingerSwipeLeftThenDown" to GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_LEFT_AND_DOWN,
      "holdThenTwoFingerSwipeRightThenUp" to GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_UP,
      "holdThenTwoFingerSwipeRightThenDown" to GestureManifold.GESTURE_HOLD_2_FINGER_SWIPE_RIGHT_AND_DOWN,
      "holdThenThreeFingerTap" to GestureManifold.GESTURE_HOLD_3_FINGER_TAP,
      "holdThenThreeFingerDoubleTap" to GestureManifold.GESTURE_HOLD_3_FINGER_DOUBLE_TAP,
      "holdThenThreeFingerTripleTap" to GestureManifold.GESTURE_HOLD_3_FINGER_TRIPLE_TAP,
      "holdThenThreeFingerSwipeUp" to GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP,
      "holdThenThreeFingerSwipeDown" to GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN,
      "holdThenThreeFingerSwipeLeft" to GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT,
      "holdThenThreeFingerSwipeRight" to GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT,
      "holdThenThreeFingerSwipeUpThenDown" to GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_DOWN,
      "holdThenThreeFingerSwipeDownThenUp" to GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_UP,
      "holdThenThreeFingerSwipeLeftThenRight" to GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_RIGHT,
      "holdThenThreeFingerSwipeRightThenLeft" to GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_LEFT,
      "holdThenThreeFingerSwipeUpThenLeft" to GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_LEFT,
      "holdThenThreeFingerSwipeUpThenRight" to GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_UP_AND_RIGHT,
      "holdThenThreeFingerSwipeDownThenLeft" to GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_LEFT,
      "holdThenThreeFingerSwipeDownThenRight" to GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_DOWN_AND_RIGHT,
      "holdThenThreeFingerSwipeLeftThenUp" to GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_UP,
      "holdThenThreeFingerSwipeLeftThenDown" to GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_LEFT_AND_DOWN,
      "holdThenThreeFingerSwipeRightThenUp" to GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_UP,
      "holdThenThreeFingerSwipeRightThenDown" to GestureManifold.GESTURE_HOLD_3_FINGER_SWIPE_RIGHT_AND_DOWN,
      "holdThenEdgeSwipeDownFromTop" to GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_FROM_TOP,
      "holdThenEdgeSwipeUpFromBottom" to GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_FROM_BOTTOM,
      "holdThenEdgeSwipeRightFromLeft" to GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_FROM_LEFT,
      "holdThenEdgeSwipeLeftFromRight" to GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_FROM_RIGHT,
      "holdThenEdgeSwipeUpAlongLeft" to GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_LEFT,
      "holdThenEdgeSwipeDownAlongLeft" to GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_LEFT,
      "holdThenEdgeSwipeUpAlongRight" to GestureManifold.GESTURE_HOLD_EDGE_SWIPE_UP_ALONG_RIGHT,
      "holdThenEdgeSwipeDownAlongRight" to GestureManifold.GESTURE_HOLD_EDGE_SWIPE_DOWN_ALONG_RIGHT,
      "holdThenEdgeSwipeLeftAlongTop" to GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_TOP,
      "holdThenEdgeSwipeRightAlongTop" to GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_TOP,
      "holdThenEdgeSwipeLeftAlongBottom" to GestureManifold.GESTURE_HOLD_EDGE_SWIPE_LEFT_ALONG_BOTTOM,
      "holdThenEdgeSwipeRightAlongBottom" to GestureManifold.GESTURE_HOLD_EDGE_SWIPE_RIGHT_ALONG_BOTTOM,
      "holdThenCornerTapTopLeft" to GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TAP,
      "holdThenCornerDoubleTapTopLeft" to GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_DOUBLE_TAP,
      "holdThenCornerTripleTapTopLeft" to GestureManifold.GESTURE_HOLD_CORNER_TOP_LEFT_TRIPLE_TAP,
      "holdThenCornerTapTopRight" to GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TAP,
      "holdThenCornerDoubleTapTopRight" to GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_DOUBLE_TAP,
      "holdThenCornerTripleTapTopRight" to GestureManifold.GESTURE_HOLD_CORNER_TOP_RIGHT_TRIPLE_TAP,
      "holdThenCornerTapBottomLeft" to GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TAP,
      "holdThenCornerDoubleTapBottomLeft" to GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_DOUBLE_TAP,
      "holdThenCornerTripleTapBottomLeft" to GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_LEFT_TRIPLE_TAP,
      "holdThenCornerTapBottomRight" to GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TAP,
      "holdThenCornerDoubleTapBottomRight" to GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_DOUBLE_TAP,
      "holdThenCornerTripleTapBottomRight" to GestureManifold.GESTURE_HOLD_CORNER_BOTTOM_RIGHT_TRIPLE_TAP,
      "holdThenTwoFingerRotateClockwise" to GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_CLOCKWISE,
      "holdThenTwoFingerRotateCounterclockwise" to GestureManifold.GESTURE_HOLD_2_FINGER_ROTATE_COUNTERCLOCKWISE,
    )
      .apply {
        // Hold gestures with the finger held in a half or quarter of the screen, such as
        // holdInTopHalfThenSwipeRight.
        val holds = filterValues { HoldGestureIds.isHoldGesture(it) }
        for ((zone, zoneName) in HOLD_ZONE_NAMES) {
          for ((name, gesture) in holds) {
            put("holdIn" + zoneName + name.removePrefix("hold"), HoldGestureIds.inZone(zone, gesture))
          }
        }
      }
      .apply {
        // Two-stroke swipes, named after their swipes, such as swipeUpLiftSwipeRight and
        // swipeUpThenLeftLiftSwipeRightThenDown.
        val strokes = filterValues { TwoStrokeSwipeIds.twoStrokeSwipesStartingWith(it).isNotEmpty() }
        for ((firstName, first) in strokes) {
          for ((secondName, second) in strokes) {
            put(
              firstName + "Lift" + secondName.replaceFirstChar { it.uppercaseChar() },
              TwoStrokeSwipeIds.twoStrokeSwipeOf(first, second),
            )
          }
        }
      }

  private val fingerprintGestures: Map<String, Int> =
    linkedMapOf(
      "fingerprintSwipeUp" to FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_UP,
      "fingerprintSwipeDown" to FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_DOWN,
      "fingerprintSwipeLeft" to FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_LEFT,
      "fingerprintSwipeRight" to FingerprintGestureController.FINGERPRINT_GESTURE_SWIPE_RIGHT,
    )

  /**
   * Back taps and the shake, which have no gesture ID: the preference keys of their rows on the
   * Gestures screen and their titles.
   */
  private class AccelerometerGesture(val key: String, @StringRes val title: Int)

  private val accelerometerGestures: Map<String, AccelerometerGesture> =
    linkedMapOf(
      "backDoubleTap" to
        AccelerometerGesture(
          "pref_shortcut_back_tap_double",
          R.string.title_pref_shortcut_back_tap_double,
        ),
      "backTripleTap" to
        AccelerometerGesture(
          "pref_shortcut_back_tap_triple",
          R.string.title_pref_shortcut_back_tap_triple,
        ),
      "backQuadrupleTap" to
        AccelerometerGesture(
          "pref_shortcut_back_tap_quadruple",
          R.string.title_pref_shortcut_back_tap_quadruple,
        ),
      "shake" to AccelerometerGesture("pref_shortcut_shake", R.string.title_pref_shortcut_shake),
    )

  private val accelerometerGesturesByKey: Map<String, String> =
    accelerometerGestures.entries.associate { (name, gesture) -> gesture.key to name }

  private val gesturesById = gestures.inverted()
  private val fingerprintGesturesById = fingerprintGestures.inverted()

  private val modifierFlags: Map<String, Int> =
    mapOf(
      "shift" to KeyEvent.META_SHIFT_ON,
      "ctrl" to KeyEvent.META_CTRL_ON,
      "control" to KeyEvent.META_CTRL_ON,
      "alt" to KeyEvent.META_ALT_ON,
      "meta" to KeyEvent.META_META_ON,
      "search" to KeyEvent.META_META_ON,
    )

  private val modifierTitles: Map<Int, String> =
    linkedMapOf(
      KeyEvent.META_CTRL_ON to "Ctrl",
      KeyEvent.META_ALT_ON to "Alt",
      KeyEvent.META_SHIFT_ON to "Shift",
      KeyEvent.META_META_ON to "Meta",
    )

  private val keyAliases: Map<String, Int> =
    mapOf(
      "up" to KeyEvent.KEYCODE_DPAD_UP,
      "down" to KeyEvent.KEYCODE_DPAD_DOWN,
      "left" to KeyEvent.KEYCODE_DPAD_LEFT,
      "right" to KeyEvent.KEYCODE_DPAD_RIGHT,
      "backspace" to KeyEvent.KEYCODE_DEL,
      "delete" to KeyEvent.KEYCODE_FORWARD_DEL,
      "esc" to KeyEvent.KEYCODE_ESCAPE,
      "home" to KeyEvent.KEYCODE_MOVE_HOME,
      "end" to KeyEvent.KEYCODE_MOVE_END,
      "pageup" to KeyEvent.KEYCODE_PAGE_UP,
      "pagedown" to KeyEvent.KEYCODE_PAGE_DOWN,
      "return" to KeyEvent.KEYCODE_ENTER,
      "," to KeyEvent.KEYCODE_COMMA,
      "." to KeyEvent.KEYCODE_PERIOD,
      "/" to KeyEvent.KEYCODE_SLASH,
      ";" to KeyEvent.KEYCODE_SEMICOLON,
      "'" to KeyEvent.KEYCODE_APOSTROPHE,
      "-" to KeyEvent.KEYCODE_MINUS,
      "=" to KeyEvent.KEYCODE_EQUALS,
      "[" to KeyEvent.KEYCODE_LEFT_BRACKET,
      "]" to KeyEvent.KEYCODE_RIGHT_BRACKET,
      "\\" to KeyEvent.KEYCODE_BACKSLASH,
      "`" to KeyEvent.KEYCODE_GRAVE,
    )

  const val GESTURE_BINDING = "gesture/"
  const val KEYS_BINDING = "keys/"
  private const val PLAIN_ID = "p"

  fun gestureBinding(name: String): String = GESTURE_BINDING + name

  fun keysBinding(keys: Keys): String = KEYS_BINDING + keys.id

  val gestureNames: List<String> =
    (gestures.keys + fingerprintGestures.keys + accelerometerGestures.keys).toList()

  fun isGesture(name: String): Boolean =
    name in gestures || name in fingerprintGestures || name in accelerometerGestures

  fun keysFromId(id: String): Keys? {
    val plain = id.startsWith(PLAIN_ID)
    val steps =
      id.removePrefix(PLAIN_ID).split('>').map { step ->
        val numbers = step.split(':').mapNotNull { it.toIntOrNull() }
        if (numbers.size != 2) {
          return null
        }
        Keys(numbers[0], numbers[1])
      }
    return steps.reduceRight { step, next -> step.copy(next = next) }.copy(plain = plain)
  }

  @JvmStatic fun gestureName(gestureId: Int): String? = gesturesById[gestureId]

  @JvmStatic
  fun fingerprintGestureName(gestureId: Int): String? = fingerprintGesturesById[gestureId]

  /** The name of the back tap or shake of preference key [key] on the Gestures screen, or null. */
  @JvmStatic fun accelerometerGestureName(key: String): String? = accelerometerGesturesByKey[key]

  fun gestureTitle(context: Context, name: String): String =
    gestures[name]?.let { GestureShortcutMapping.getGestureString(context, it) }
      ?: fingerprintGestures[name]?.let {
        GestureShortcutMapping.getFingerprintGestureString(context, it)
      }
      ?: accelerometerGestures[name]?.let { context.getString(it.title) }
      ?: name

  fun parseKeys(text: String): Keys {
    val steps = text.split(',').map { it.trim() }
    require(steps.size <= 2) { "Keys are one combination, or two after each other: $text" }
    val first = parseStep(steps.first(), text, isFirst = true)
    return if (steps.size == 2) first.copy(next = parseStep(steps[1], text, isFirst = false))
    else first
  }

  fun keysTitle(context: Context, keys: Keys): String {
    val modifier =
      if (keys.plain) emptyList()
      else listOf(context.getString(R.string.script_keys_sandfly_modifier))
    val first = (modifier + stepTitle(keys)).joinToString("+")
    val next = keys.next ?: return first
    return context.getString(R.string.script_keys_then, first, stepTitle(next).joinToString("+"))
  }

  private fun parseStep(step: String, text: String, isFirst: Boolean): Keys {
    val parts = step.split('+').map { it.trim() }
    require(parts.none { it.isEmpty() }) {
      "Keys look like sf+shift+n, sf+t, s or shift+n: $text"
    }
    val modifiers = parts.dropLast(1).map { it.lowercase() }
    val withModifier = "sf" in modifiers
    require(isFirst || !withModifier) { "Only the first keys include sf: $text" }
    val flags =
      modifiers
        .filter { it != "sf" }
        .fold(0) { flags, name ->
          val flag = modifierFlags[name]
          require(flag != null) { "Unknown modifier $name in $text" }
          flags or flag
        }
    val keyCode =
      keyCode(parts.last())?.takeUnless { KeyEvent.isModifierKey(it) }
        ?: throw IllegalArgumentException("Unknown key ${parts.last()} in $text")
    return Keys(flags, keyCode, plain = isFirst && !withModifier)
  }

  private fun stepTitle(keys: Keys): List<String> =
    modifierTitles.filterKeys { keys.modifiers and it != 0 }.values + keyName(keys.keyCode)

  private fun keyCode(name: String): Int? =
    keyAliases[name.lowercase()]
      ?: KeyEvent.keyCodeFromString("KEYCODE_" + upperSnake(name)).takeIf {
        it != KeyEvent.KEYCODE_UNKNOWN
      }

  private fun keyName(keyCode: Int): String =
    when (keyCode) {
      KeyEvent.KEYCODE_DEL -> "Backspace"
      KeyEvent.KEYCODE_FORWARD_DEL -> "Delete"
      else ->
        KeyEvent.keyCodeToString(keyCode)
          .removePrefix("KEYCODE_")
          .removePrefix("DPAD_")
          .removePrefix("MOVE_")
          .split('_')
          .joinToString(" ") { part -> part.lowercase().replaceFirstChar { it.uppercase() } }
    }

  private fun upperSnake(name: String): String =
    name.replace(Regex("([a-z0-9])([A-Z])"), "$1_$2").uppercase()

  private fun <K, V> Map<K, V>.inverted(): Map<V, K> = entries.associate { (k, v) -> v to k }
}
