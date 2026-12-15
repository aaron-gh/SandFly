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
import android.view.MotionEvent
import io.github.aaron_gh.sandfly.utils.gestures.HoldGestureIds
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot

/**
 * Recognizes hold gestures: one finger held on the screen, the anchor, while one to three other
 * fingers tap or swipe. Each tap or swipe of the other fingers is a stroke, and the anchor can stay
 * down for any number of strokes, so that a gesture can be repeated without lifting it.
 *
 * The caller [start]s the tracker when a second finger lands on a held finger, and then passes it
 * every motion event of the touch. A stroke:
 * - that lifts within [tapTimeoutMs] of its first finger landing, without moving [touchSlop], is a
 *   tap with the most fingers that were down at once. Taps with as many fingers follow each other
 *   when the next lands within [multiTapTimeoutMs] of the last lift. The taps wait for a further
 *   tap only while a gesture of more taps has an action; time passes in [onTimeout], which the
 *   caller runs at [deadline]. A one-finger tap that starts in a corner is a corner tap when that
 *   corner gesture has an action. A single one-finger tap without an action of its own is reported
 *   through [Listener.onSplitTap], as the split tap it was before hold gestures;
 * - that moves [swipeMinPx] is a swipe in one direction, back and forth, or at an angle, by the
 *   average movement of its fingers. A one-finger swipe in one direction that starts within
 *   [edgeZonePx] of an edge is an edge swipe, into the screen or along the edge, when that edge
 *   gesture has an action;
 * - of two fingers that turn around each other is a rotation, reported clockwise or
 *   counterclockwise for each step of [TwoFingerRotationTracker.currentStepDegrees] while the
 *   fingers are down, the first after [FIRST_ROTATION_STEP_DEGREES]. A stroke that rotated is no tap
 *   or swipe.
 *
 * Each gesture has a copy for the anchor held in each half and quarter of the screen. The copy for
 * the quarter where the anchor is at the start of the stroke runs when it has an action, else the
 * copy for its top or bottom half, then its left or right half, then the gesture for anywhere.
 *
 * A gesture without an action does nothing. A finger that lands after the stroke has moved, or a
 * fifth finger, spoils the stroke. Lifting the anchor ends the hold gestures with the stroke in
 * progress.
 *
 * [Listener.onFocusHeld] reports whether touch exploration by the anchor should leave the accessibility
 * focus where it is: from the start, and after a gesture ran until the anchor moves
 * [resumeExplorePx].
 */
class HoldGestureTracker(
  private val touchSlop: Float,
  private val swipeMinPx: Float,
  private val resumeExplorePx: Float,
  private val tapTimeoutMs: () -> Long,
  private val multiTapTimeoutMs: () -> Long,
  private val isAssigned: (Int) -> Boolean,
  private val listener: Listener,
) {
  /** Receives what the tracker recognizes. */
  interface Listener {
    /** Runs the hold gesture [gestureId]. */
    fun onGesture(gestureId: Int)

    /** Runs a one-finger tap without a hold gesture as a split tap. */
    fun onSplitTap()

    /** Sets whether touch exploration leaves the accessibility focus where it is. */
    fun onFocusHeld(held: Boolean)
  }

  var edgeZonePx = 0f
  var cornerSizePx = 0f

  /** Whether the tracker follows the touch in progress. */
  var isActive = false
    private set

  /** When the waiting taps complete, or [NO_DEADLINE]. */
  var deadline = NO_DEADLINE
    private set

  private var width = 0
  private var height = 0
  private var anchorId = NO_POINTER
  private var anchorX = 0f
  private var anchorY = 0f
  private var focusHeld = false
  // Where the anchor was when the last gesture ran, while the focus waits for it to move.
  private var heldAtX = Float.NaN
  private var heldAtY = Float.NaN

  // The stroke in progress: its fingers, where each landed, and the average movement.
  private val strokeDown = LinkedHashMap<Int, FloatArray>()
  private var strokeFingers = 0
  private var strokeDownTime = 0L
  private var strokeStartX = 0f
  private var strokeStartY = 0f
  private var strokeSpoiled = false
  private var strokeMoved = false
  // Points of the average movement, a quarter of the touch slop apart at least, and the latest.
  private val path = ArrayList<FloatArray>()
  private var tailX = 0f
  private var tailY = 0f
  // The zones where the anchor was held at the start of the stroke, the most specific first.
  private var zones = IntArray(0)
  // The turn of two fingers: the angle between them at the last move, the rotation since then
  // counted from the last step, and whether the stroke reported a step.
  private var lastAngle = Float.NaN
  private var rotation = 0f
  private var rotated = false
  private var lastClockwise = false

  // Taps waiting for a further tap.
  private var taps = 0
  private var tapFingers = 0
  private var tapCorner = NO_CORNER
  private var lastTapUpTime = 0L

  /**
   * Starts following the touch at [event], the landing of a second finger on the held one, on a
   * screen of [screenWidth] by [screenHeight].
   */
  fun start(event: MotionEvent, screenWidth: Int, screenHeight: Int) {
    clear()
    isActive = true
    width = screenWidth
    height = screenHeight
    val landing = event.actionIndex
    for (index in 0 until event.pointerCount) {
      if (index != landing) {
        anchorId = event.getPointerId(index)
        anchorX = event.getX(index)
        anchorY = event.getY(index)
        break
      }
    }
    setFocusHeld(true)
    onMotionEvent(event)
  }

  /** Follows [event] of the touch. */
  fun onMotionEvent(event: MotionEvent) {
    if (!isActive) {
      return
    }
    val time = event.eventTime
    when (event.actionMasked) {
      MotionEvent.ACTION_POINTER_DOWN -> {
        val index = event.actionIndex
        val id = event.getPointerId(index)
        if (id == anchorId) {
          return
        }
        if (strokeDown.isEmpty()) {
          startStroke(event, index)
        } else if (strokeMoved) {
          strokeSpoiled = true
        }
        strokeDown[id] = floatArrayOf(event.getX(index), event.getY(index))
        lastAngle = Float.NaN
        strokeFingers = maxOf(strokeFingers, strokeDown.size)
        if (strokeFingers > HoldGestureIds.MAX_FINGERS) {
          strokeSpoiled = true
        }
      }
      MotionEvent.ACTION_MOVE -> {
        trackAnchor(event)
        if (strokeDown.isEmpty()) {
          resumeExploreIfMoved()
        } else {
          sample(event)
          turn(event)
        }
      }
      MotionEvent.ACTION_POINTER_UP -> {
        val index = event.actionIndex
        val id = event.getPointerId(index)
        if (id == anchorId) {
          anchorId = NO_POINTER
          return
        }
        if (strokeDown.containsKey(id)) {
          sample(event)
          strokeDown.remove(id)
          lastAngle = Float.NaN
          if (strokeDown.isEmpty()) {
            endStroke(time)
          }
        }
      }
      MotionEvent.ACTION_UP -> {
        val id = event.getPointerId(event.actionIndex)
        if (strokeDown.containsKey(id)) {
          sample(event)
          strokeDown.remove(id)
          endStroke(time)
        }
        // No further tap can come.
        completeTaps()
        clear()
      }
      MotionEvent.ACTION_CANCEL -> clear()
      else -> {}
    }
  }

  /** Completes the waiting taps when [timeMs] has reached [deadline]. */
  fun onTimeout(timeMs: Long) {
    if (!isActive || deadline == NO_DEADLINE || timeMs < deadline) {
      return
    }
    completeTaps()
    if (strokeDown.isEmpty() && !waitsForMove()) {
      setFocusHeld(false)
    }
  }

  /** Stops following the touch. */
  fun clear() {
    isActive = false
    anchorId = NO_POINTER
    strokeDown.clear()
    path.clear()
    strokeFingers = 0
    strokeSpoiled = false
    strokeMoved = false
    taps = 0
    tapFingers = 0
    tapCorner = NO_CORNER
    deadline = NO_DEADLINE
    heldAtX = Float.NaN
    heldAtY = Float.NaN
    setFocusHeld(false)
  }

  private fun startStroke(event: MotionEvent, index: Int) {
    if (taps > 0 && event.eventTime - lastTapUpTime > multiTapTimeoutMs()) {
      completeTaps()
    }
    strokeDownTime = event.eventTime
    strokeStartX = event.getX(index)
    strokeStartY = event.getY(index)
    strokeFingers = 0
    strokeSpoiled = anchorId == NO_POINTER
    strokeMoved = false
    path.clear()
    path.add(floatArrayOf(0f, 0f))
    tailX = 0f
    tailY = 0f
    zones = HoldGestureIds.zonesAt(anchorX, anchorY, width, height)
    lastAngle = Float.NaN
    rotation = 0f
    rotated = false
    setFocusHeld(true)
  }

  private fun trackAnchor(event: MotionEvent) {
    val index = event.findPointerIndex(anchorId)
    if (index >= 0) {
      anchorX = event.getX(index)
      anchorY = event.getY(index)
    }
  }

  /** Adds the average movement of the stroke's fingers in [event] to the path. */
  private fun sample(event: MotionEvent) {
    var sumX = 0f
    var sumY = 0f
    var count = 0
    for (index in 0 until event.pointerCount) {
      val down = strokeDown[event.getPointerId(index)] ?: continue
      sumX += event.getX(index) - down[0]
      sumY += event.getY(index) - down[1]
      count++
    }
    if (count == 0) {
      return
    }
    val x = sumX / count
    val y = sumY / count
    if (hypot(x, y) > touchSlop) {
      strokeMoved = true
    }
    tailX = x
    tailY = y
    val last = path.last()
    if (path.size < MAX_PATH_POINTS && hypot(x - last[0], y - last[1]) >= touchSlop / 4) {
      path.add(floatArrayOf(x, y))
    }
  }

  /** Follows two fingers of the stroke turning around each other, and reports each step. */
  private fun turn(event: MotionEvent) {
    if (strokeSpoiled || strokeDown.size != 2 || strokeFingers != 2) {
      return
    }
    val ids = strokeDown.keys.toList()
    val first = event.findPointerIndex(ids[0])
    val second = event.findPointerIndex(ids[1])
    if (first < 0 || second < 0) {
      return
    }
    val angle =
      Math.toDegrees(
          atan2(
            (event.getY(second) - event.getY(first)).toDouble(),
            (event.getX(second) - event.getX(first)).toDouble(),
          )
        )
        .toFloat()
    if (!lastAngle.isNaN()) {
      var delta = angle - lastAngle
      if (delta > 180f) delta -= 360f
      if (delta < -180f) delta += 360f
      if (rotated && delta != 0f && (delta > 0) != lastClockwise && (rotation > 0) == lastClockwise) {
        // Turned back: the next step is counted from where the fingers turned.
        rotation = 0f
      }
      rotation += delta
    }
    lastAngle = angle
    val step = if (rotated) TwoFingerRotationTracker.currentStepDegrees() else FIRST_ROTATION_STEP_DEGREES
    if (abs(rotation) < step) {
      return
    }
    // Y grows down the screen, so a growing angle turns clockwise.
    val clockwise = rotation > 0
    rotation -= if (clockwise) step else -step
    val gesture = resolve(HoldGestureIds.rotate(clockwise))
    if (gesture != 0) {
      rotated = true
      lastClockwise = clockwise
      run(gesture)
    }
  }

  /**
   * Returns the copy of the gesture [anywhere] for the zone of the anchor that has an action, the
   * most specific first, or [anywhere] when it has one, or 0.
   */
  private fun resolve(anywhere: Int): Int {
    if (anywhere == 0) {
      return 0
    }
    for (zone in zones) {
      val gesture = HoldGestureIds.inZone(zone, anywhere)
      if (gesture != 0 && isAssigned(gesture)) {
        return gesture
      }
    }
    return if (isAssigned(anywhere)) anywhere else 0
  }

  /** The points of the stroke, with where its fingers are now last. */
  private fun strokePath(): List<FloatArray> {
    val last = path.last()
    return if (last[0] == tailX && last[1] == tailY) path else path + listOf(floatArrayOf(tailX, tailY))
  }

  private fun endStroke(time: Long) {
    if (strokeSpoiled) {
      completeTaps()
      releaseFocusUnlessWaiting()
      return
    }
    if (rotated) {
      completeTaps()
      return
    }
    if (!strokeMoved) {
      if (time - strokeDownTime > tapTimeoutMs()) {
        completeTaps()
        releaseFocusUnlessWaiting()
      } else {
        onTap(time)
      }
      return
    }
    completeTaps()
    val swipe = classifySwipe(strokePath(), swipeMinPx)
    var gesture = 0
    if (swipe != 0) {
      if (strokeFingers == 1) {
        gesture = edgeSwipe(swipe)
      }
      if (gesture == 0) {
        gesture = resolve(HoldGestureIds.swipe(strokeFingers, swipe))
      }
    }
    if (gesture != 0) {
      run(gesture)
    } else {
      releaseFocusUnlessWaiting()
    }
  }

  private fun onTap(time: Long) {
    val corner = if (strokeFingers == 1) cornerAt(strokeStartX, strokeStartY) else NO_CORNER
    if (taps > 0 && (strokeFingers != tapFingers || corner != tapCorner)) {
      completeTaps()
    }
    taps++
    tapFingers = strokeFingers
    tapCorner = corner
    lastTapUpTime = time
    if (taps >= HoldGestureIds.MAX_TAPS || !moreTapsAssigned()) {
      completeTaps()
      releaseFocusUnlessWaiting()
    } else {
      deadline = time + multiTapTimeoutMs()
    }
  }

  private fun moreTapsAssigned(): Boolean {
    for (count in taps + 1..HoldGestureIds.MAX_TAPS) {
      if (resolve(HoldGestureIds.tap(tapFingers, count)) != 0) {
        return true
      }
      if (tapCorner != NO_CORNER && resolve(HoldGestureIds.cornerTap(tapCorner, count)) != 0) {
        return true
      }
    }
    return false
  }

  /** Reports the waiting taps, if any. */
  private fun completeTaps() {
    if (taps == 0) {
      return
    }
    val count = taps
    val fingers = tapFingers
    val corner = tapCorner
    taps = 0
    tapFingers = 0
    tapCorner = NO_CORNER
    deadline = NO_DEADLINE
    val cornerGesture =
      if (corner != NO_CORNER) resolve(HoldGestureIds.cornerTap(corner, count)) else 0
    val plain = resolve(HoldGestureIds.tap(fingers, count))
    when {
      cornerGesture != 0 -> run(cornerGesture)
      plain != 0 -> run(plain)
      fingers == 1 && count == 1 -> listener.onSplitTap()
      else -> {}
    }
  }

  private fun run(gesture: Int) {
    listener.onGesture(gesture)
    // The focus stays where the gesture left it until the anchor moves on.
    heldAtX = anchorX
    heldAtY = anchorY
  }

  private fun waitsForMove(): Boolean = !heldAtX.isNaN()

  private fun releaseFocusUnlessWaiting() {
    if (taps == 0 && !waitsForMove()) {
      setFocusHeld(false)
    }
  }

  private fun resumeExploreIfMoved() {
    if (taps > 0 || !waitsForMove() || anchorId == NO_POINTER) {
      return
    }
    if (hypot(anchorX - heldAtX, anchorY - heldAtY) >= resumeExplorePx) {
      heldAtX = Float.NaN
      heldAtY = Float.NaN
      setFocusHeld(false)
    }
  }

  private fun setFocusHeld(held: Boolean) {
    if (focusHeld != held) {
      focusHeld = held
      listener.onFocusHeld(held)
    }
  }

  /** Returns the edge swipe of the one-finger [swipe] from where the stroke started, or 0. */
  private fun edgeSwipe(swipe: Int): Int {
    if (edgeZonePx <= 0f || width <= 0 || height <= 0) {
      return 0
    }
    val top = strokeStartY <= edgeZonePx
    val bottom = strokeStartY >= height - edgeZonePx
    val left = strokeStartX <= edgeZonePx
    val right = strokeStartX >= width - edgeZonePx
    val candidates = ArrayList<Int>(4)
    // Into the screen first, then along the edge, as the edge gestures without a hold.
    if (top && swipe == AccessibilityService.GESTURE_SWIPE_DOWN) {
      candidates.add(HoldGestureIds.edgeSwipeIn(HoldGestureIds.TOP))
    }
    if (bottom && swipe == AccessibilityService.GESTURE_SWIPE_UP) {
      candidates.add(HoldGestureIds.edgeSwipeIn(HoldGestureIds.BOTTOM))
    }
    if (left && swipe == AccessibilityService.GESTURE_SWIPE_RIGHT) {
      candidates.add(HoldGestureIds.edgeSwipeIn(HoldGestureIds.LEFT))
    }
    if (right && swipe == AccessibilityService.GESTURE_SWIPE_LEFT) {
      candidates.add(HoldGestureIds.edgeSwipeIn(HoldGestureIds.RIGHT))
    }
    if (top) {
      candidates.add(HoldGestureIds.edgeSwipeAlong(HoldGestureIds.TOP, swipe))
    }
    if (bottom) {
      candidates.add(HoldGestureIds.edgeSwipeAlong(HoldGestureIds.BOTTOM, swipe))
    }
    if (left) {
      candidates.add(HoldGestureIds.edgeSwipeAlong(HoldGestureIds.LEFT, swipe))
    }
    if (right) {
      candidates.add(HoldGestureIds.edgeSwipeAlong(HoldGestureIds.RIGHT, swipe))
    }
    for (candidate in candidates) {
      val gesture = resolve(candidate)
      if (gesture != 0) {
        return gesture
      }
    }
    return 0
  }

  private fun cornerAt(x: Float, y: Float): Int {
    if (cornerSizePx <= 0f || width <= 0 || height <= 0) {
      return NO_CORNER
    }
    val left = x <= cornerSizePx
    val right = !left && x >= width - cornerSizePx
    val top = y <= cornerSizePx
    val bottom = !top && y >= height - cornerSizePx
    return when {
      top && left -> HoldGestureIds.TOP_LEFT
      top && right -> HoldGestureIds.TOP_RIGHT
      bottom && left -> HoldGestureIds.BOTTOM_LEFT
      bottom && right -> HoldGestureIds.BOTTOM_RIGHT
      else -> NO_CORNER
    }
  }

  companion object {
    const val NO_DEADLINE = Long.MAX_VALUE
    private const val NO_POINTER = -1
    private const val NO_CORNER = -1
    private const val MAX_PATH_POINTS = 512

    /** How far the other fingers move, on average, for a swipe, in cm. */
    const val SWIPE_MIN_CM = 0.8f

    /** The turn of two fingers that reports the first step of a rotation, in degrees. */
    const val FIRST_ROTATION_STEP_DEGREES = 20f

    // The shortest second part of a back-and-forth or angle swipe, as a share of the swipe minimum.
    private const val TURN_SHARE = 0.6f

    /**
     * Returns the one-finger swipe that [path], points of movement from where the stroke started,
     * makes: one direction, back and forth, or an angle; or 0 when it moves less than [minPx].
     */
    @JvmStatic
    fun classifySwipe(path: List<FloatArray>, minPx: Float): Int {
      if (path.size < 2) {
        return 0
      }
      val end = path.last()
      // The farthest point from the start: where a back-and-forth swipe, or an angle sharper than
      // a right angle, turns.
      var farthest = 0
      var farthestDistance = 0f
      for (i in path.indices) {
        val d = hypot(path[i][0], path[i][1])
        if (d > farthestDistance) {
          farthestDistance = d
          farthest = i
        }
      }
      if (farthestDistance < minPx) {
        return 0
      }
      val turnMin = minPx * TURN_SHARE
      var turn = -1
      val turnPoint = path[farthest]
      if (hypot(end[0] - turnPoint[0], end[1] - turnPoint[1]) >= turnMin) {
        turn = farthest
      } else {
        // The point farthest from the line from the start to the end: where a right angle turns.
        val length = hypot(end[0], end[1])
        if (length > 0f) {
          var best = 0f
          var bestIndex = -1
          for (i in path.indices) {
            val p = path[i]
            val distance = abs(p[0] * end[1] - p[1] * end[0]) / length
            if (distance > best) {
              best = distance
              bestIndex = i
            }
          }
          if (bestIndex >= 0 && best >= turnMin) {
            val p = path[bestIndex]
            if (hypot(p[0], p[1]) >= turnMin &&
              hypot(end[0] - p[0], end[1] - p[1]) >= turnMin) {
              turn = bestIndex
            }
          }
        }
      }
      if (turn < 0) {
        return direction(turnPoint[0], turnPoint[1])
      }
      val corner = path[turn]
      val first = direction(corner[0], corner[1])
      val second = direction(end[0] - corner[0], end[1] - corner[1])
      return combine(first, second)
    }

    private fun direction(x: Float, y: Float): Int =
      if (abs(x) > abs(y)) {
        if (x > 0) AccessibilityService.GESTURE_SWIPE_RIGHT
        else AccessibilityService.GESTURE_SWIPE_LEFT
      } else {
        if (y > 0) AccessibilityService.GESTURE_SWIPE_DOWN
        else AccessibilityService.GESTURE_SWIPE_UP
      }

    private fun combine(first: Int, second: Int): Int {
      if (first == second) {
        return first
      }
      val up = AccessibilityService.GESTURE_SWIPE_UP
      val down = AccessibilityService.GESTURE_SWIPE_DOWN
      val left = AccessibilityService.GESTURE_SWIPE_LEFT
      val right = AccessibilityService.GESTURE_SWIPE_RIGHT
      return when (first) {
        up ->
          when (second) {
            down -> AccessibilityService.GESTURE_SWIPE_UP_AND_DOWN
            left -> AccessibilityService.GESTURE_SWIPE_UP_AND_LEFT
            else -> AccessibilityService.GESTURE_SWIPE_UP_AND_RIGHT
          }
        down ->
          when (second) {
            up -> AccessibilityService.GESTURE_SWIPE_DOWN_AND_UP
            left -> AccessibilityService.GESTURE_SWIPE_DOWN_AND_LEFT
            else -> AccessibilityService.GESTURE_SWIPE_DOWN_AND_RIGHT
          }
        left ->
          when (second) {
            right -> AccessibilityService.GESTURE_SWIPE_LEFT_AND_RIGHT
            up -> AccessibilityService.GESTURE_SWIPE_LEFT_AND_UP
            else -> AccessibilityService.GESTURE_SWIPE_LEFT_AND_DOWN
          }
        else ->
          when (second) {
            left -> AccessibilityService.GESTURE_SWIPE_RIGHT_AND_LEFT
            up -> AccessibilityService.GESTURE_SWIPE_RIGHT_AND_UP
            else -> AccessibilityService.GESTURE_SWIPE_RIGHT_AND_DOWN
          }
      }
    }
  }
}
