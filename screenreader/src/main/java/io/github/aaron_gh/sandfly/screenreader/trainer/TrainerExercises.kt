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

package io.github.aaron_gh.sandfly.screenreader.trainer

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.os.Build
import android.view.ViewConfiguration
import androidx.annotation.RequiresApi
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.flags.FeatureFlagReader
import io.github.aaron_gh.sandfly.screenreader.gesture.AndroidGestureNavigation
import io.github.aaron_gh.sandfly.screenreader.gesture.CornerTapTracker
import io.github.aaron_gh.sandfly.screenreader.gesture.CornerTapTracker.Corner
import io.github.aaron_gh.sandfly.screenreader.gesture.EdgeMenus
import io.github.aaron_gh.sandfly.screenreader.gesture.EdgeSwipeTracker
import io.github.aaron_gh.sandfly.screenreader.gesture.EdgeSwipeTracker.Edge
import io.github.aaron_gh.sandfly.screenreader.gesture.EdgeSwipeTracker.MenuEdge
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureLayout
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping
import io.github.aaron_gh.sandfly.screenreader.gesture.HoldGestureTracker
import io.github.aaron_gh.sandfly.screenreader.gesture.SwipesBeforeLift
import io.github.aaron_gh.sandfly.screenreader.gesture.TwoStrokeSwipes
import io.github.aaron_gh.sandfly.screenreader.trainer.Direction.DOWN
import io.github.aaron_gh.sandfly.screenreader.trainer.Direction.LEFT
import io.github.aaron_gh.sandfly.screenreader.trainer.Direction.RIGHT
import io.github.aaron_gh.sandfly.screenreader.trainer.Direction.UP
import io.github.aaron_gh.sandfly.utils.BuildVersionUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.gestures.GestureConfiguration
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold
import io.github.aaron_gh.sandfly.utils.gestures.GestureUtils
import io.github.aaron_gh.sandfly.utils.gestures.HoldGestureIds
import io.github.aaron_gh.sandfly.utils.gestures.TwoStrokeSwipeIds

/** A direction on the screen, where y grows downward. */
enum class Direction(val dx: Float, val dy: Float) {
  UP(0f, -1f),
  DOWN(0f, 1f),
  LEFT(-1f, 0f),
  RIGHT(1f, 0f);

  companion object {
    /** The direction a movement goes, as the gesture matchers decide it: the larger axis wins. */
    fun of(dx: Float, dy: Float): Direction =
      if (kotlin.math.abs(dx) > kotlin.math.abs(dy)) {
        if (dx < 0) LEFT else RIGHT
      } else {
        if (dy < 0) UP else DOWN
      }
  }
}

/** What the fingers do in a gesture. */
sealed interface Shape {
  /**
   * A swipe of [fingers] in one direction, or in two that meet at a turn. With [hold], the finger
   * then stays still before it lifts.
   */
  data class Swipe(val fingers: Int, val directions: List<Direction>, val hold: Boolean = false) :
    Shape

  /** Taps; with [half], in that half of the screen. */
  data class Taps(
    val fingers: Int,
    val taps: Int,
    val hold: Boolean,
    val half: ScreenHalf? = null,
  ) : Shape

  /** Taps of [fingers], then at once a swipe of [swipeFingers] toward [direction]. */
  data class TapSwipe(
    val fingers: Int,
    val taps: Int,
    val swipeFingers: Int,
    val direction: Direction,
  ) : Shape

  /** Taps on the back of the device. */
  data class BackTaps(val taps: Int) : Shape

  /** Shaking the device back and forth. */
  data object Shake : Shape

  /** A one-finger swipe toward [first], the finger lifted, and a second one toward [second]. */
  data class TwoStroke(val first: Direction, val second: Direction) : Shape

  data class Pinch(val fingers: Int, val spread: Boolean) : Shape

  data class Rotate(val clockwise: Boolean) : Shape

  data object Scrub : Shape

  data class EdgeSlide(val edge: Edge, val long: Boolean) : Shape

  data class CornerTaps(val corner: Corner, val taps: Int, val hold: Boolean = false) : Shape

  /**
   * Choosing [item] of the menu along [edge], whose items are [names]: the user's menu, or sample
   * items when [sample] is true, as the edge has no menu. When [horizontal] is true, the menu goes
   * across the screen, through a slide in from the edge. A menu split into halves has the first
   * [topHalfItems] items in its top half, otherwise [EdgeSwipeTracker.NOT_SPLIT].
   */
  data class EdgeMenu(
    val edge: MenuEdge,
    val item: Int,
    val names: List<String>,
    val sample: Boolean,
    val horizontal: Boolean = false,
    val topHalfItems: Int = EdgeSwipeTracker.NOT_SPLIT,
  ) : Shape {
    /** The half of the edge that [item] is in, or null when the menu is not split. */
    val half: ScreenHalf?
      get() =
        when {
          topHalfItems == EdgeSwipeTracker.NOT_SPLIT -> null
          item < topHalfItems -> ScreenHalf.TOP
          else -> ScreenHalf.BOTTOM
        }

    /** The index of the first item of [half], or 0 when the menu is not split. */
    fun firstOf(half: ScreenHalf?): Int = if (half == ScreenHalf.BOTTOM) topHalfItems else 0

    /** The number of items of [half], or of the whole menu when it is not split. */
    fun countOf(half: ScreenHalf?): Int =
      when (half) {
        null -> names.size
        ScreenHalf.TOP -> topHalfItems
        else -> names.size - topHalfItems
      }
  }

  /**
   * One finger held on the screen, in [zone], a zone of [HoldGestureIds] such as
   * [HoldGestureIds.TOP_HALF] or [HoldGestureIds.ANYWHERE], while other fingers make [stroke].
   */
  data class Hold(val zone: Int, val stroke: HoldStroke) : Shape
}

/** What the other fingers do while one finger is held, in a hold gesture. */
sealed interface HoldStroke {
  /** The number of fingers that make the stroke. */
  val fingers: Int

  /** [taps] taps of [fingers] fingers. */
  data class Taps(override val fingers: Int, val taps: Int) : HoldStroke

  /** A swipe of [fingers] in one direction, or in two: back and forth, or at an angle. */
  data class Swipe(override val fingers: Int, val directions: List<Direction>) : HoldStroke

  /** One finger that starts at [side] and swipes [direction], into the screen or along the edge. */
  data class EdgeSwipe(val side: ScreenSide, val direction: Direction) : HoldStroke {
    override val fingers: Int
      get() = 1

    val along: Boolean
      get() =
        when (side) {
          ScreenSide.LEFT, ScreenSide.RIGHT -> direction == UP || direction == DOWN
          ScreenSide.TOP, ScreenSide.BOTTOM -> direction == LEFT || direction == RIGHT
        }
  }

  /** [taps] taps of one finger in [corner]. */
  data class CornerTaps(val corner: Corner, val taps: Int) : HoldStroke {
    override val fingers: Int
      get() = 1
  }

  /** Two fingers that turn around each other. */
  data class Rotate(val clockwise: Boolean) : HoldStroke {
    override val fingers: Int
      get() = 2
  }
}

enum class ScreenHalf {
  TOP,
  BOTTOM,
  /** One finger in the top third of the screen and the other in the bottom third. */
  TOP_AND_BOTTOM,
}

class Exercise(val gestureId: Int, val shape: Shape)

/** The groups of exercises the trainer offers. */
enum class TrainerGroup(val title: Int) {
  ONE_FINGER(R.string.gesture_trainer_group_one_finger),
  TWO_FINGERS(R.string.gesture_trainer_group_two_fingers),
  THREE_FINGERS(R.string.gesture_trainer_group_three_fingers),
  FOUR_FINGERS(R.string.gesture_trainer_group_four_fingers),
  PINCH_ROTATE_SCRUB(R.string.gesture_trainer_group_pinch_rotate_scrub),
  TAP_SWIPE(R.string.gesture_trainer_group_tap_swipe),
  HOLD(R.string.hold_gestures_title),
  HOLD_IN_ZONES(R.string.gesture_trainer_group_hold_zones),
  THREE_PART_SWIPES(R.string.gesture_trainer_group_three_part),
  TWO_STROKE_SWIPES(R.string.gesture_trainer_group_two_stroke),
  EDGE_SWIPES(R.string.gesture_trainer_group_edge_swipes),
  ALONG_EDGES(R.string.gesture_trainer_group_along_edges),
  EDGE_MENUS(R.string.gesture_trainer_group_edge_menus),
  CORNERS(R.string.gesture_trainer_group_corners),
  BACK_TAP(R.string.gesture_trainer_group_back_tap),
  SHAKE(R.string.gesture_trainer_group_shake),
}

/** A group's exercises, easy ones first, and why some gestures are left out. */
class ExerciseList(val exercises: List<Exercise>, val leftOut: List<String>)

object TrainerExercises {
  /**
   * Returns whether [group] is off with the settings in use: edge and corner gestures while their
   * touches pass through to Android's gesture navigation.
   */
  fun isOff(context: Context, group: TrainerGroup): Boolean =
    group in EDGE_AND_CORNER_GROUPS && AndroidGestureNavigation.isOn(context)

  private val EDGE_AND_CORNER_GROUPS =
    setOf(TrainerGroup.EDGE_SWIPES, TrainerGroup.ALONG_EDGES, TrainerGroup.EDGE_MENUS, TrainerGroup.CORNERS)

  /**
   * The exercises of [group] that SandFly recognizes with the settings in use. When [gestureKey] is
   * the preference key of a hold gesture in a half or quarter, [TrainerGroup.HOLD_IN_ZONES] has
   * that gesture in place of its exercise for that half or quarter.
   */
  fun of(context: Context, group: TrainerGroup, gestureKey: String? = null): ExerciseList {
    // SandFly recognizes gestures itself from Android 13.
    if (!BuildVersionUtils.isAtLeastT()) return ExerciseList(emptyList(), emptyList())
    if (isOff(context, group)) return ExerciseList(emptyList(), emptyList())
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val twoDirectionSwipes = !SwipesBeforeLift.isOn(context)
    val twoFingerSwipes = GestureLayout.handlesTwoFingerSwipes(prefs)
    val leftOut = ArrayList<String>()
    val exercises = ArrayList<Exercise>()
    when (group) {
      TrainerGroup.ONE_FINGER -> {
        exercises += swipes(1)
        exercises += taps(1, AccessibilityService.GESTURE_DOUBLE_TAP, 2, hold = false)
        exercises += taps(1, AccessibilityService.GESTURE_DOUBLE_TAP_AND_HOLD, 2, hold = true)
        exercises += swipes(1).map(::andHold)
        if (twoDirectionSwipes) {
          exercises += backAndForth()
          exercises += backAndForth().map(::andHold)
          exercises += oneFingerAngles()
          exercises += oneFingerAngles().map(::andHold)
        } else {
          leftOut +=
            context.getString(
              R.string.gesture_trainer_left_out_swipes_before_lift,
              context.getString(R.string.title_pref_swipes_before_lift),
            )
        }
      }
      TrainerGroup.TWO_FINGERS -> {
        exercises += taps(2, AccessibilityService.GESTURE_2_FINGER_SINGLE_TAP, 1, hold = false)
        exercises += taps(2, AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP, 2, hold = false)
        exercises += taps(2, AccessibilityService.GESTURE_2_FINGER_TRIPLE_TAP, 3, hold = false)
        exercises += taps(2, GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_AND_HOLD, 1, hold = true)
        exercises +=
          taps(2, AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP_AND_HOLD, 2, hold = true)
        exercises +=
          taps(2, AccessibilityService.GESTURE_2_FINGER_TRIPLE_TAP_AND_HOLD, 3, hold = true)
        exercises +=
          Exercise(
            GestureManifold.GESTURE_2_FINGER_DOUBLE_TAP_TOP_AND_BOTTOM,
            Shape.Taps(2, 2, hold = false, half = ScreenHalf.TOP_AND_BOTTOM),
          )
        if (twoFingerSwipes) {
          exercises += swipes(2)
          if (twoDirectionSwipes) exercises += twoFingerAngles()
        } else {
          leftOut +=
            context.getString(
              R.string.gesture_trainer_left_out_two_finger_swipes,
              context.getString(R.string.title_pref_handle_two_finger_swipes),
            )
        }
      }
      TrainerGroup.THREE_FINGERS -> {
        exercises += taps(3, AccessibilityService.GESTURE_3_FINGER_SINGLE_TAP, 1, hold = false)
        exercises += taps(3, AccessibilityService.GESTURE_3_FINGER_DOUBLE_TAP, 2, hold = false)
        exercises += taps(3, AccessibilityService.GESTURE_3_FINGER_TRIPLE_TAP, 3, hold = false)
        exercises += taps(3, GestureManifold.GESTURE_3_FINGER_QUADRUPLE_TAP, 4, hold = false)
        exercises +=
          taps(3, AccessibilityService.GESTURE_3_FINGER_SINGLE_TAP_AND_HOLD, 1, hold = true)
        exercises +=
          taps(3, AccessibilityService.GESTURE_3_FINGER_DOUBLE_TAP_AND_HOLD, 2, hold = true)
        exercises +=
          taps(3, AccessibilityService.GESTURE_3_FINGER_TRIPLE_TAP_AND_HOLD, 3, hold = true)
        exercises += swipes(3)
      }
      TrainerGroup.FOUR_FINGERS -> {
        exercises += taps(4, AccessibilityService.GESTURE_4_FINGER_SINGLE_TAP, 1, hold = false)
        exercises +=
          Exercise(
            GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_TOP,
            Shape.Taps(4, 1, hold = false, half = ScreenHalf.TOP),
          )
        exercises +=
          Exercise(
            GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_BOTTOM,
            Shape.Taps(4, 1, hold = false, half = ScreenHalf.BOTTOM),
          )
        exercises += taps(4, AccessibilityService.GESTURE_4_FINGER_DOUBLE_TAP, 2, hold = false)
        exercises += taps(4, AccessibilityService.GESTURE_4_FINGER_TRIPLE_TAP, 3, hold = false)
        exercises +=
          taps(4, AccessibilityService.GESTURE_4_FINGER_DOUBLE_TAP_AND_HOLD, 2, hold = true)
        exercises += swipes(4)
      }
      TrainerGroup.PINCH_ROTATE_SCRUB -> {
        exercises += Exercise(GestureManifold.GESTURE_2_FINGER_PINCH, Shape.Pinch(2, false))
        exercises += Exercise(GestureManifold.GESTURE_2_FINGER_SPREAD, Shape.Pinch(2, true))
        exercises += Exercise(GestureManifold.GESTURE_3_FINGER_PINCH, Shape.Pinch(3, false))
        exercises += Exercise(GestureManifold.GESTURE_3_FINGER_SPREAD, Shape.Pinch(3, true))
        exercises += Exercise(GestureManifold.GESTURE_4_FINGER_PINCH, Shape.Pinch(4, false))
        exercises += Exercise(GestureManifold.GESTURE_4_FINGER_SPREAD, Shape.Pinch(4, true))
        exercises +=
          Exercise(GestureManifold.GESTURE_2_FINGER_ROTATE_CLOCKWISE, Shape.Rotate(true))
        exercises +=
          Exercise(GestureManifold.GESTURE_2_FINGER_ROTATE_COUNTERCLOCKWISE, Shape.Rotate(false))
        // Shown also while two-finger swipes scroll the app; its results then say how to turn
        // them on, as the scrub needs them.
        exercises += Exercise(GestureManifold.GESTURE_2_FINGER_SCRUB, Shape.Scrub)
      }
      TrainerGroup.TAP_SWIPE -> {
        // The swipe after the taps stays with SandFly also while two-finger swipes scroll the app.
        for (fingers in 2..4) exercises += tapSwipes(fingers, swipeFingers = fingers)
        exercises += tapSwipes(2, swipeFingers = 1)
      }
      TrainerGroup.HOLD -> exercises += holdExercises(HoldGestureIds.ANYWHERE)
      TrainerGroup.HOLD_IN_ZONES -> exercises += holdInZones(zonedHoldGesture(context, gestureKey))
      TrainerGroup.THREE_PART_SWIPES ->
        if (twoDirectionSwipes) {
          exercises += threePartSwipes()
        } else {
          leftOut +=
            context.getString(
              R.string.gesture_trainer_left_out_three_part_before_lift,
              context.getString(R.string.title_pref_swipes_before_lift),
            )
        }
      TrainerGroup.TWO_STROKE_SWIPES ->
        if (twoStrokeSwipeTimeMs(context) > 0) {
          exercises += twoStrokeSwipes()
        } else {
          leftOut +=
            context.getString(
              R.string.gesture_trainer_left_out_two_stroke_off,
              context.getString(R.string.title_pref_two_stroke_swipe_time),
              context.getString(R.string.value_two_stroke_swipe_time_off),
            )
        }
      TrainerGroup.EDGE_SWIPES -> {
        val menus = acrossMenuEdges(context, prefs)
        exercises += edgeSlides(long = false).filter { it.slideSide() !in menus }
        exercises += edgeSlides(long = true).filter { it.slideSide() !in menus }
        leftOut +=
          menus.map { side ->
            context.getString(R.string.gesture_trainer_left_out_in_menu, alongEdgeName(context, side))
          }
      }
      TrainerGroup.ALONG_EDGES -> {
        val taken = takenEdges(context, prefs)
        exercises += alongSlides(taken)
        leftOut += taken.map { (side, reason) -> context.getString(reason, alongEdgeName(context, side)) }
      }
      TrainerGroup.EDGE_MENUS -> {
        exercises += edgeMenu(context, prefs, MenuEdge.LEFT)
        exercises += edgeMenu(context, prefs, MenuEdge.RIGHT)
      }
      TrainerGroup.CORNERS -> exercises += cornerTaps()
      TrainerGroup.BACK_TAP -> {
        exercises += Exercise(BACK_DOUBLE_TAP_ID, Shape.BackTaps(2))
        exercises += Exercise(BACK_TRIPLE_TAP_ID, Shape.BackTaps(3))
        exercises += Exercise(BACK_QUADRUPLE_TAP_ID, Shape.BackTaps(4))
      }
      TrainerGroup.SHAKE -> exercises += Exercise(SHAKE_ID, Shape.Shake)
    }
    return ExerciseList(exercises, leftOut)
  }

  private fun swipes(fingers: Int): List<Exercise> =
    listOf(RIGHT, LEFT, DOWN, UP).map { Exercise(swipeId(fingers, it), Shape.Swipe(fingers, listOf(it))) }

  private fun swipeId(fingers: Int, direction: Direction): Int =
    when (fingers) {
      1 ->
        when (direction) {
          UP -> AccessibilityService.GESTURE_SWIPE_UP
          DOWN -> AccessibilityService.GESTURE_SWIPE_DOWN
          LEFT -> AccessibilityService.GESTURE_SWIPE_LEFT
          RIGHT -> AccessibilityService.GESTURE_SWIPE_RIGHT
        }
      2 ->
        when (direction) {
          UP -> AccessibilityService.GESTURE_2_FINGER_SWIPE_UP
          DOWN -> AccessibilityService.GESTURE_2_FINGER_SWIPE_DOWN
          LEFT -> AccessibilityService.GESTURE_2_FINGER_SWIPE_LEFT
          RIGHT -> AccessibilityService.GESTURE_2_FINGER_SWIPE_RIGHT
        }
      3 ->
        when (direction) {
          UP -> AccessibilityService.GESTURE_3_FINGER_SWIPE_UP
          DOWN -> AccessibilityService.GESTURE_3_FINGER_SWIPE_DOWN
          LEFT -> AccessibilityService.GESTURE_3_FINGER_SWIPE_LEFT
          RIGHT -> AccessibilityService.GESTURE_3_FINGER_SWIPE_RIGHT
        }
      else ->
        when (direction) {
          UP -> AccessibilityService.GESTURE_4_FINGER_SWIPE_UP
          DOWN -> AccessibilityService.GESTURE_4_FINGER_SWIPE_DOWN
          LEFT -> AccessibilityService.GESTURE_4_FINGER_SWIPE_LEFT
          RIGHT -> AccessibilityService.GESTURE_4_FINGER_SWIPE_RIGHT
        }
    }

  private fun taps(fingers: Int, gestureId: Int, taps: Int, hold: Boolean) =
    Exercise(gestureId, Shape.Taps(fingers, taps, hold))

  private fun backAndForth(): List<Exercise> =
    listOf(
      Exercise(AccessibilityService.GESTURE_SWIPE_UP_AND_DOWN, Shape.Swipe(1, listOf(UP, DOWN))),
      Exercise(AccessibilityService.GESTURE_SWIPE_DOWN_AND_UP, Shape.Swipe(1, listOf(DOWN, UP))),
      Exercise(
        AccessibilityService.GESTURE_SWIPE_LEFT_AND_RIGHT,
        Shape.Swipe(1, listOf(LEFT, RIGHT)),
      ),
      Exercise(
        AccessibilityService.GESTURE_SWIPE_RIGHT_AND_LEFT,
        Shape.Swipe(1, listOf(RIGHT, LEFT)),
      ),
    )

  private fun oneFingerAngles(): List<Exercise> =
    listOf(
      AccessibilityService.GESTURE_SWIPE_UP_AND_LEFT to listOf(UP, LEFT),
      AccessibilityService.GESTURE_SWIPE_UP_AND_RIGHT to listOf(UP, RIGHT),
      AccessibilityService.GESTURE_SWIPE_DOWN_AND_LEFT to listOf(DOWN, LEFT),
      AccessibilityService.GESTURE_SWIPE_DOWN_AND_RIGHT to listOf(DOWN, RIGHT),
      AccessibilityService.GESTURE_SWIPE_LEFT_AND_UP to listOf(LEFT, UP),
      AccessibilityService.GESTURE_SWIPE_LEFT_AND_DOWN to listOf(LEFT, DOWN),
      AccessibilityService.GESTURE_SWIPE_RIGHT_AND_UP to listOf(RIGHT, UP),
      AccessibilityService.GESTURE_SWIPE_RIGHT_AND_DOWN to listOf(RIGHT, DOWN),
    )
      .map { (id, directions) -> Exercise(id, Shape.Swipe(1, directions)) }

  private fun twoFingerAngles(): List<Exercise> =
    listOf(
      GestureManifold.GESTURE_2_FINGER_SWIPE_UP_AND_LEFT to listOf(UP, LEFT),
      GestureManifold.GESTURE_2_FINGER_SWIPE_UP_AND_RIGHT to listOf(UP, RIGHT),
      GestureManifold.GESTURE_2_FINGER_SWIPE_DOWN_AND_LEFT to listOf(DOWN, LEFT),
      GestureManifold.GESTURE_2_FINGER_SWIPE_DOWN_AND_RIGHT to listOf(DOWN, RIGHT),
      GestureManifold.GESTURE_2_FINGER_SWIPE_LEFT_AND_UP to listOf(LEFT, UP),
      GestureManifold.GESTURE_2_FINGER_SWIPE_LEFT_AND_DOWN to listOf(LEFT, DOWN),
      GestureManifold.GESTURE_2_FINGER_SWIPE_RIGHT_AND_UP to listOf(RIGHT, UP),
      GestureManifold.GESTURE_2_FINGER_SWIPE_RIGHT_AND_DOWN to listOf(RIGHT, DOWN),
    )
      .map { (id, directions) -> Exercise(id, Shape.Swipe(2, directions)) }

  /**
   * The one-finger swipes in three directions, each turning from the one before, numbered as the
   * gesture matchers number them: by first direction, then second, then third, each up, down, left,
   * right.
   */
  private fun threePartSwipes(): List<Exercise> {
    val ways = listOf(UP, DOWN, LEFT, RIGHT)
    var id = GestureManifold.GESTURE_SWIPE_UP_AND_DOWN_AND_UP
    val exercises = ArrayList<Exercise>()
    for (first in ways) {
      for (second in ways - first) {
        for (third in ways - second) {
          exercises += Exercise(id--, Shape.Swipe(1, listOf(first, second, third)))
        }
      }
    }
    return exercises
  }

  /** The two-stroke swipes of two one-direction swipes, numbered as TwoStrokeSwipeIds numbers them. */
  private fun twoStrokeSwipes(): List<Exercise> {
    val ways = listOf(UP, DOWN, LEFT, RIGHT)
    return ways.flatMap { first ->
      ways.map { second ->
        Exercise(
          TwoStrokeSwipeIds.twoStrokeSwipeOf(swipeId(1, first), swipeId(1, second)),
          Shape.TwoStroke(first, second),
        )
      }
    }
  }

  /**
   * Every hold gesture with the finger held in [zone], in the order of the Gestures screen: for 1,
   * 2 and 3 fingers the taps, then the swipes, with the rotations after those of 2 fingers; then the
   * edge swipes and the corner taps.
   */
  private fun holdExercises(zone: Int): List<Exercise> {
    val exercises = ArrayList<Exercise>()
    for (fingers in 1..HoldGestureIds.MAX_FINGERS) {
      for (taps in 1..HoldGestureIds.MAX_TAPS) {
        exercises += holdExercise(zone, HoldGestureIds.tap(fingers, taps), HoldStroke.Taps(fingers, taps))
      }
      for (swipe in HoldGestureIds.SWIPES) {
        exercises +=
          holdExercise(
            zone,
            HoldGestureIds.swipe(fingers, swipe),
            HoldStroke.Swipe(fingers, swipeDirections(swipe)),
          )
      }
      if (fingers == 2) {
        for (clockwise in listOf(true, false)) {
          exercises +=
            holdExercise(zone, HoldGestureIds.rotate(clockwise), HoldStroke.Rotate(clockwise))
        }
      }
    }
    for ((side, edge) in HOLD_EDGES) {
      val into =
        when (side) {
          ScreenSide.TOP -> DOWN
          ScreenSide.BOTTOM -> UP
          ScreenSide.LEFT -> RIGHT
          ScreenSide.RIGHT -> LEFT
        }
      exercises += holdExercise(zone, HoldGestureIds.edgeSwipeIn(edge), HoldStroke.EdgeSwipe(side, into))
    }
    // Along the side edges first, as the Gestures screen lists them.
    for ((side, edge) in HOLD_EDGES.sortedBy { it.first != ScreenSide.LEFT && it.first != ScreenSide.RIGHT }) {
      val ways = if (side == ScreenSide.LEFT || side == ScreenSide.RIGHT) listOf(UP, DOWN) else listOf(LEFT, RIGHT)
      for (way in ways) {
        exercises +=
          holdExercise(
            zone,
            HoldGestureIds.edgeSwipeAlong(edge, swipeId(1, way)),
            HoldStroke.EdgeSwipe(side, way),
          )
      }
    }
    for ((corner, holdCorner) in HOLD_CORNERS) {
      for (taps in 1..HoldGestureIds.MAX_TAPS) {
        exercises +=
          holdExercise(zone, HoldGestureIds.cornerTap(holdCorner, taps), HoldStroke.CornerTaps(corner, taps))
      }
    }
    return exercises
  }

  private fun holdExercise(zone: Int, anywhereId: Int, stroke: HoldStroke): Exercise =
    Exercise(HoldGestureIds.inZone(zone, anywhereId), Shape.Hold(zone, stroke))

  /** The halves and quarters, in the order of [HoldGestureIds]. */
  private val HOLD_ZONES = (HoldGestureIds.TOP_HALF..HoldGestureIds.BOTTOM_RIGHT_QUARTER).toList()

  /**
   * One exercise for each half and quarter: a tap with one finger while the finger is held there.
   * The gestures of the other fingers are those of the whole screen, practised in
   * [TrainerGroup.HOLD]; here the place of the held finger is practised. [chosen], a hold gesture in
   * a half or quarter, takes the place of the exercise of its half or quarter.
   */
  private fun holdInZones(chosen: Int): List<Exercise> {
    val chosenZone = if (chosen == 0) HoldGestureIds.ANYWHERE else HoldGestureIds.zoneOf(chosen)
    val all = if (chosenZone == HoldGestureIds.ANYWHERE) emptyList() else holdExercises(chosenZone)
    return HOLD_ZONES.map { zone ->
      all.firstOrNull { zone == chosenZone && it.gestureId == chosen }
        ?: holdExercise(zone, GestureManifold.GESTURE_HOLD_1_FINGER_TAP, HoldStroke.Taps(1, 1))
    }
  }

  /**
   * The hold gesture in a half or quarter whose preference key is [gestureKey], or 0 when it is
   * none.
   */
  private fun zonedHoldGesture(context: Context, gestureKey: String?): Int {
    if (gestureKey == null || !gestureKey.startsWith(HOLD_KEY_PREFIX)) return 0
    return HoldGestureIds.all().firstOrNull { id ->
      HoldGestureIds.zoneOf(id) != HoldGestureIds.ANYWHERE &&
        GestureShortcutMapping.getGestureBaseKey(context, id, false) == gestureKey
    } ?: 0
  }

  private const val HOLD_KEY_PREFIX = "pref_shortcut_hold_"

  private val HOLD_EDGES =
    listOf(
      ScreenSide.TOP to HoldGestureIds.TOP,
      ScreenSide.BOTTOM to HoldGestureIds.BOTTOM,
      ScreenSide.LEFT to HoldGestureIds.LEFT,
      ScreenSide.RIGHT to HoldGestureIds.RIGHT,
    )

  private val HOLD_CORNERS =
    listOf(
      Corner.TOP_LEFT to HoldGestureIds.TOP_LEFT,
      Corner.TOP_RIGHT to HoldGestureIds.TOP_RIGHT,
      Corner.BOTTOM_LEFT to HoldGestureIds.BOTTOM_LEFT,
      Corner.BOTTOM_RIGHT to HoldGestureIds.BOTTOM_RIGHT,
    )

  /**
   * The directions of the one-finger swipe [swipeId]: one direction, back and forth, or an angle,
   * or none for any other gesture.
   */
  fun swipeDirections(swipeId: Int): List<Direction> =
    (swipes(1) + backAndForth() + oneFingerAngles())
      .firstOrNull { it.gestureId == swipeId }
      ?.let { (it.shape as Shape.Swipe).directions } ?: emptyList()

  /** Time between two-stroke swipes, in ms, or 0 while they are off, as TwoStrokeSwipes takes it. */
  fun twoStrokeSwipeTimeMs(context: Context): Int {
    if (!BuildVersionUtils.isAtLeastT()) return 0
    return SharedPreferencesUtils.getIntFromStringPref(
        SharedPreferencesUtils.getSharedPreferences(context),
        context.resources,
        R.string.pref_two_stroke_swipe_time_key,
        R.string.pref_two_stroke_swipe_time_default,
      )
      .takeIf { it in TwoStrokeSwipes.TIMES_MS } ?: 0
  }

  /** Corner taps, the simplest first: every corner with one tap, then with two, and so on. */
  private fun cornerTaps(): List<Exercise> =
    CornerTapTracker.Kind.entries.flatMap { kind ->
      CORNERS.map { corner ->
        Exercise(cornerGestureId(corner, kind), Shape.CornerTaps(corner, kind.taps, kind.hold))
      }
    }

  private val CORNERS = listOf(Corner.TOP_LEFT, Corner.TOP_RIGHT, Corner.BOTTOM_LEFT, Corner.BOTTOM_RIGHT)

  private fun cornerGestureId(corner: Corner, kind: CornerTapTracker.Kind): Int =
    CORNER_GESTURE_IDS.getValue(corner).getValue(kind)

  private val CORNER_GESTURE_IDS =
    mapOf(
      Corner.TOP_LEFT to
        mapOf(
          CornerTapTracker.Kind.TAP to GestureManifold.GESTURE_CORNER_TOP_LEFT_TAP,
          CornerTapTracker.Kind.DOUBLE_TAP to GestureManifold.GESTURE_CORNER_TOP_LEFT_DOUBLE_TAP,
          CornerTapTracker.Kind.TRIPLE_TAP to GestureManifold.GESTURE_CORNER_TOP_LEFT_TRIPLE_TAP,
          CornerTapTracker.Kind.DOUBLE_TAP_AND_HOLD to
            GestureManifold.GESTURE_CORNER_TOP_LEFT_DOUBLE_TAP_AND_HOLD,
          CornerTapTracker.Kind.TRIPLE_TAP_AND_HOLD to
            GestureManifold.GESTURE_CORNER_TOP_LEFT_TRIPLE_TAP_AND_HOLD,
        ),
      Corner.TOP_RIGHT to
        mapOf(
          CornerTapTracker.Kind.TAP to GestureManifold.GESTURE_CORNER_TOP_RIGHT_TAP,
          CornerTapTracker.Kind.DOUBLE_TAP to GestureManifold.GESTURE_CORNER_TOP_RIGHT_DOUBLE_TAP,
          CornerTapTracker.Kind.TRIPLE_TAP to GestureManifold.GESTURE_CORNER_TOP_RIGHT_TRIPLE_TAP,
          CornerTapTracker.Kind.DOUBLE_TAP_AND_HOLD to
            GestureManifold.GESTURE_CORNER_TOP_RIGHT_DOUBLE_TAP_AND_HOLD,
          CornerTapTracker.Kind.TRIPLE_TAP_AND_HOLD to
            GestureManifold.GESTURE_CORNER_TOP_RIGHT_TRIPLE_TAP_AND_HOLD,
        ),
      Corner.BOTTOM_LEFT to
        mapOf(
          CornerTapTracker.Kind.TAP to GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_TAP,
          CornerTapTracker.Kind.DOUBLE_TAP to GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_DOUBLE_TAP,
          CornerTapTracker.Kind.TRIPLE_TAP to GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_TRIPLE_TAP,
          CornerTapTracker.Kind.DOUBLE_TAP_AND_HOLD to
            GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_DOUBLE_TAP_AND_HOLD,
          CornerTapTracker.Kind.TRIPLE_TAP_AND_HOLD to
            GestureManifold.GESTURE_CORNER_BOTTOM_LEFT_TRIPLE_TAP_AND_HOLD,
        ),
      Corner.BOTTOM_RIGHT to
        mapOf(
          CornerTapTracker.Kind.TAP to GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_TAP,
          CornerTapTracker.Kind.DOUBLE_TAP to GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_DOUBLE_TAP,
          CornerTapTracker.Kind.TRIPLE_TAP to GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_TRIPLE_TAP,
          CornerTapTracker.Kind.DOUBLE_TAP_AND_HOLD to
            GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_DOUBLE_TAP_AND_HOLD,
          CornerTapTracker.Kind.TRIPLE_TAP_AND_HOLD to
            GestureManifold.GESTURE_CORNER_BOTTOM_RIGHT_TRIPLE_TAP_AND_HOLD,
        ),
    )

  /** The swipe and hold version of a one-finger [swipe] exercise. */
  @RequiresApi(Build.VERSION_CODES.TIRAMISU)
  private fun andHold(swipe: Exercise): Exercise =
    Exercise(
      GestureManifold.swipeAndHoldOf(swipe.gestureId),
      (swipe.shape as Shape.Swipe).copy(hold = true),
    )

  private val TAP_SWIPE_DIRECTIONS = listOf(UP, DOWN, LEFT, RIGHT)

  /** One, two and three taps of [fingers], each then with a swipe of [swipeFingers] four ways. */
  private fun tapSwipes(fingers: Int, swipeFingers: Int): List<Exercise> =
    (1..3).flatMap { taps ->
      TAP_SWIPE_DIRECTIONS.map { direction ->
        Exercise(
          tapSwipeId(fingers, taps, swipeFingers, direction),
          Shape.TapSwipe(fingers, taps, swipeFingers, direction),
        )
      }
    }

  /**
   * The gesture of [taps] with [fingers] and then a swipe of [swipeFingers]. Each kind's ids count
   * down from its single tap and swipe up: up, down, left and right, for one tap, then two, then
   * three.
   */
  private fun tapSwipeId(fingers: Int, taps: Int, swipeFingers: Int, direction: Direction): Int {
    val singleTapSwipeUp =
      if (swipeFingers == 1) GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_1_FINGER_SWIPE_UP
      else
        when (fingers) {
          2 -> GestureManifold.GESTURE_2_FINGER_SINGLE_TAP_SWIPE_UP
          3 -> GestureManifold.GESTURE_3_FINGER_SINGLE_TAP_SWIPE_UP
          else -> GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_SWIPE_UP
        }
    return singleTapSwipeUp - (taps - 1) * TAP_SWIPE_DIRECTIONS.size -
      TAP_SWIPE_DIRECTIONS.indexOf(direction)
  }

  private fun edgeSlides(long: Boolean): List<Exercise> =
    listOf(
      Edge.BOTTOM to
        (if (long) GestureManifold.GESTURE_EDGE_LONG_SWIPE_UP_FROM_BOTTOM
        else GestureManifold.GESTURE_EDGE_SWIPE_UP_FROM_BOTTOM),
      Edge.TOP_LEFT to
        (if (long) GestureManifold.GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_LEFT
        else GestureManifold.GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_LEFT),
      Edge.TOP_RIGHT to
        (if (long) GestureManifold.GESTURE_EDGE_LONG_SWIPE_DOWN_FROM_TOP_RIGHT
        else GestureManifold.GESTURE_EDGE_SWIPE_DOWN_FROM_TOP_RIGHT),
      Edge.LEFT_TOP to
        (if (long) GestureManifold.GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_TOP
        else GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_FROM_LEFT_TOP),
      Edge.LEFT_BOTTOM to
        (if (long) GestureManifold.GESTURE_EDGE_LONG_SWIPE_RIGHT_FROM_LEFT_BOTTOM
        else GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_FROM_LEFT_BOTTOM),
      Edge.RIGHT_TOP to
        (if (long) GestureManifold.GESTURE_EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_TOP
        else GestureManifold.GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_TOP),
      Edge.RIGHT_BOTTOM to
        (if (long) GestureManifold.GESTURE_EDGE_LONG_SWIPE_LEFT_FROM_RIGHT_BOTTOM
        else GestureManifold.GESTURE_EDGE_SWIPE_LEFT_FROM_RIGHT_BOTTOM),
    )
      .map { (edge, id) -> Exercise(id, Shape.EdgeSlide(edge, long)) }

  /** The number of sample items in the practice menu of an edge that has no menu. */
  const val SAMPLE_MENU_ITEMS = 4

  /**
   * Exercises in the menu along [edge]: items drawn at random from all of them, a new draw each
   * time the group opens, so that the user aims at a different item each time. An edge with no menu is
   * practised with sample items, Option 1 to Option [SAMPLE_MENU_ITEMS].
   */
  private fun edgeMenu(
    context: Context,
    prefs: android.content.SharedPreferences,
    edge: MenuEdge,
  ): List<Exercise> {
    val menu = EdgeMenus.read(prefs, edge, context.getString(R.string.shortcut_value_unassigned))
    val sample = menu.size == 0
    val names =
      if (sample) sampleMenuItems(context)
      else (0 until menu.size).map { menu.name(context, it) }
    // The sample menu goes along the edge, as touch gives it.
    val horizontal = !sample && menu.horizontal
    val topHalfItems = if (sample) EdgeSwipeTracker.NOT_SPLIT else menu.topHalfItems
    return names.indices
      .shuffled()
      .take(MENU_EXERCISES_PER_EDGE)
      .map { Exercise(MENU_GESTURE_ID, Shape.EdgeMenu(edge, it, names, sample, horizontal, topHalfItems)) }
  }

  fun sampleMenuItems(context: Context): List<String> =
    (1..SAMPLE_MENU_ITEMS).map { context.getString(R.string.gesture_trainer_menu_option, it) }

  private const val MENU_EXERCISES_PER_EDGE = 3

  /** An edge menu choice is no gesture. */
  const val MENU_GESTURE_ID = 0

  /**
   * Back taps and the shake are no gestures of the gesture matchers, so the trainer gives them ids
   * of its own, far from the matchers' ids, which go down to two-stroke swipes near -1300.
   */
  const val BACK_DOUBLE_TAP_ID = -90002

  const val BACK_TRIPLE_TAP_ID = -90003

  const val BACK_QUADRUPLE_TAP_ID = -90004

  const val SHAKE_ID = -90010

  /**
   * Returns the preference key on the Gestures screen, without a gesture layout or set, of the
   * gesture of [exercise], or null for an edge menu choice, which is no gesture.
   */
  fun gestureKey(context: Context, exercise: Exercise): String? =
    when (exercise.gestureId) {
      MENU_GESTURE_ID -> null
      BACK_DOUBLE_TAP_ID -> context.getString(R.string.pref_shortcut_back_tap_double_key)
      BACK_TRIPLE_TAP_ID -> context.getString(R.string.pref_shortcut_back_tap_triple_key)
      BACK_QUADRUPLE_TAP_ID -> context.getString(R.string.pref_shortcut_back_tap_quadruple_key)
      SHAKE_ID -> context.getString(R.string.pref_shortcut_shake_key)
      else -> GestureShortcutMapping.getGestureBaseKey(context, exercise.gestureId, false)
    }

  /**
   * Returns the group of the exercise of the gesture with preference key [gestureKey], and its
   * place in the group, or null when the trainer has no exercise for it with the settings in use.
   */
  fun find(context: Context, gestureKey: String): Pair<TrainerGroup, Int>? {
    for (group in TrainerGroup.entries) {
      // Edge menu choices are no gestures, and their items are drawn anew each time.
      if (group == TrainerGroup.EDGE_MENUS) continue
      val index =
        of(context, group, gestureKey).exercises.indexOfFirst { gestureKey(context, it) == gestureKey }
      if (index >= 0) return group to index
    }
    return null
  }

  /** The trainer's id of [taps] on the back, or null for a number of taps that is no gesture. */
  fun backTapId(taps: Int): Int? =
    when (taps) {
      2 -> BACK_DOUBLE_TAP_ID
      3 -> BACK_TRIPLE_TAP_ID
      4 -> BACK_QUADRUPLE_TAP_ID
      else -> null
    }

  private val ALONG_SLIDES =
    listOf(
      Edge.ALONG_LEFT_UP to GestureManifold.GESTURE_EDGE_SWIPE_UP_ALONG_LEFT,
      Edge.ALONG_LEFT_DOWN to GestureManifold.GESTURE_EDGE_SWIPE_DOWN_ALONG_LEFT,
      Edge.ALONG_RIGHT_UP to GestureManifold.GESTURE_EDGE_SWIPE_UP_ALONG_RIGHT,
      Edge.ALONG_RIGHT_DOWN to GestureManifold.GESTURE_EDGE_SWIPE_DOWN_ALONG_RIGHT,
      Edge.ALONG_TOP_LEFT to GestureManifold.GESTURE_EDGE_SWIPE_LEFT_ALONG_TOP,
      Edge.ALONG_TOP_RIGHT to GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_ALONG_TOP,
      Edge.ALONG_BOTTOM_LEFT to GestureManifold.GESTURE_EDGE_SWIPE_LEFT_ALONG_BOTTOM,
      Edge.ALONG_BOTTOM_RIGHT to GestureManifold.GESTURE_EDGE_SWIPE_RIGHT_ALONG_BOTTOM,
    )

  /**
   * The edges whose slides along them do something else than a gesture, each with the text that
   * says what: it has an edge menu, or it scrolls the app.
   */
  private fun takenEdges(
    context: Context,
    prefs: android.content.SharedPreferences,
  ): Map<ScreenSide, Int> {
    fun scrolls(key: Int) =
      prefs.getBoolean(
        context.getString(key),
        context.resources.getBoolean(R.bool.pref_edge_scroll_default),
      )
    val unassigned = context.getString(R.string.shortcut_value_unassigned)
    // A menu across the screen leaves the slides along its edge to gestures and scrolling.
    fun isMenu(edge: MenuEdge) =
      EdgeMenus.read(prefs, edge, unassigned).let { it.size > 0 && !it.horizontal }
    val taken = LinkedHashMap<ScreenSide, Int>()
    fun take(side: ScreenSide, menu: Boolean, scrollKey: Int) {
      when {
        menu -> taken[side] = R.string.gesture_trainer_left_out_along_menu
        scrolls(scrollKey) -> taken[side] = R.string.gesture_trainer_left_out_along_scroll
      }
    }
    take(ScreenSide.LEFT, isMenu(MenuEdge.LEFT), R.string.pref_edge_scroll_left_key)
    take(ScreenSide.RIGHT, isMenu(MenuEdge.RIGHT), R.string.pref_edge_scroll_right_key)
    take(ScreenSide.TOP, isMenu(MenuEdge.TOP), R.string.pref_edge_scroll_top_key)
    take(ScreenSide.BOTTOM, isMenu(MenuEdge.BOTTOM), R.string.pref_edge_scroll_bottom_key)
    return taken
  }

  /**
   * The edges whose menu goes in from the edge, so that a slide in from them opens the menu instead
   * of running a gesture.
   */
  private fun acrossMenuEdges(
    context: Context,
    prefs: android.content.SharedPreferences,
  ): List<ScreenSide> {
    val unassigned = context.getString(R.string.shortcut_value_unassigned)
    return listOf(
        MenuEdge.LEFT to ScreenSide.LEFT,
        MenuEdge.RIGHT to ScreenSide.RIGHT,
        MenuEdge.TOP to ScreenSide.TOP,
        MenuEdge.BOTTOM to ScreenSide.BOTTOM,
      )
      .filter { (edge, _) -> EdgeMenus.read(prefs, edge, unassigned).let { it.size > 0 && it.horizontal } }
      .map { (_, side) -> side }
  }

  private fun Exercise.slideSide(): ScreenSide? = (shape as? Shape.EdgeSlide)?.edge?.side

  /** "the left edge" and so on, as in "along the left edge". */
  fun alongEdgeName(context: Context, side: ScreenSide): String =
    context.getString(
      when (side) {
        ScreenSide.LEFT -> R.string.gesture_trainer_along_left
        ScreenSide.RIGHT -> R.string.gesture_trainer_along_right
        ScreenSide.TOP -> R.string.gesture_trainer_along_top
        ScreenSide.BOTTOM -> R.string.gesture_trainer_along_bottom
      }
    )

  /** Slides along the edges that are not [taken]. */
  private fun alongSlides(taken: Map<ScreenSide, Int>): List<Exercise> =
    ALONG_SLIDES.filter { (edge, _) -> edge.side !in taken }
      .map { (edge, id) -> Exercise(id, Shape.EdgeSlide(edge, long = false)) }
}

/** The limits the gesture matchers and trackers use, with the user's settings, in pixels and ms. */
class TrainerLimits(
  val pxPerCm: Float,
  val touchSlopPx: Float,
  val doubleTapSlopPx: Float,
  val tapTimeoutMs: Long,
  val longPressMs: Long,
  val multiTapGapMs: Long,
  val multiFingerTapGapMs: Long,
  /** The time a one-finger swipe has to travel its first centimetre. */
  val swipeStartMs: Long,
  /** The time a one-finger swipe has to travel each further centimetre. */
  val swipeContinueMs: Long,
  val edgeZonePx: Float,
  /** The zone that leaving an edge menu counts in, as EdgeSwipeTracker takes it. */
  val edgeMenuZonePx: Float = edgeZonePx,
  val edgeFirstStagePx: Float,
  val edgeSecondStagePx: Float,
  val cornerSizePx: Float,
  val cornerTapMs: Long,
  val screenWidth: Int,
  val screenHeight: Int,
  /** How long the finger must stay still after a swipe for the swipe and hold. */
  val swipeHoldMs: Long = 500,
  /** How soon after the first swipe of a two-stroke swipe lifts the second must start. */
  val twoStrokeMs: Long = 1000,
  /** The rotation of the display, a [android.view.Surface] rotation. */
  val rotation: Int = 0,
  /** How long the finger of each tap of a one-finger double tap or other multi-tap stays down. */
  val oneFingerTapMs: Long = tapTimeoutMs,
  /** How long the finger of the last tap of a one-finger double tap or other multi-tap stays down. */
  val oneFingerLastTapMs: Long = oneFingerTapMs,
  /** How long the held finger of a hold gesture is down, at least, before the next finger lands. */
  val holdStartMs: Long = multiTapGapMs + 50,
  /**
   * How long a tap of the other fingers of a hold gesture lasts, at most, from the first finger
   * landing to the last lifting.
   */
  val holdTapMs: Long = tapTimeoutMs,
) {
  /** How far the other fingers of a hold gesture move, on average, for a swipe. */
  val holdSwipeMinPx: Float
    get() = pxPerCm * HoldGestureTracker.SWIPE_MIN_CM

  /** How close to an edge the swipe of a hold gesture starts, as the edge menus' zone. */
  val holdEdgeZonePx: Float
    get() = edgeMenuZonePx

  fun toMm(px: Float): Float = px / pxPerCm * 10f

  /**
   * How long the last tap of [shape] must be held. Two fingers held once is TalkBack's recovery
   * gesture, which waits much longer than a long press. Other multi-finger holds wait at least a
   * little longer than [tapMs], as the matchers do.
   */
  fun holdMs(shape: Shape.Taps): Long =
    when {
      isRecoveryHold(shape) -> GestureConfiguration.TWO_FINGER_LONG_HOLD_MS.toLong()
      shape.fingers > 1 ->
        maxOf(longPressMs, tapMs(shape.fingers) + GestureConfiguration.MULTI_FINGER_HOLD_MARGIN_MS)
      else -> longPressMs
    }

  /**
   * How long the fingers of a tap of [fingers] fingers that isn't held may stay down, from the last
   * landing to the first lifting, as the tap matchers allow: one finger has the Longest one-finger
   * tap setting.
   */
  fun tapMs(fingers: Int): Long = if (fingers == 1) oneFingerTapMs else fingers * tapTimeoutMs

  companion object {
    private const val SWIPE_START_MS_PER_CM = 150
    private const val SWIPE_CONTINUE_MS_PER_CM = 350

    /** Whether [shape] is two fingers held once, TalkBack's recovery gesture. */
    fun isRecoveryHold(shape: Shape.Taps): Boolean =
      shape.hold && shape.fingers == 2 && shape.taps == 1

    fun read(context: Context, screenWidth: Int, screenHeight: Int, rotation: Int): TrainerLimits {
      val prefs = SharedPreferencesUtils.getSharedPreferences(context)
      val res = context.resources
      val config = ViewConfiguration.get(context)
      val pxPerCm = res.displayMetrics.ydpi / GestureUtils.CM_PER_INCH
      fun mm(key: Int, default: Int) =
        SharedPreferencesUtils.getIntFromStringPref(prefs, res, key, default)
      val edgeZoneMm = mm(R.string.pref_edge_zone_mm_key, R.string.pref_edge_zone_mm_default)
      val cornerMm =
        mm(R.string.pref_corner_size_mm_key, R.string.pref_corner_size_mm_default).takeIf {
          it > 0
        } ?: maxOf(edgeZoneMm, EdgeSwipeTracker.MIN_FOLLOWING_ZONE_MM)
      val firstClickMm =
        maxOf(mm(R.string.pref_edge_first_click_mm_key, R.string.pref_edge_first_click_mm_default), 1)
      val secondClickMm =
        maxOf(mm(R.string.pref_edge_second_click_mm_key, R.string.pref_edge_second_click_mm_default), 1)
      val cornerTapMs =
        mm(R.string.pref_corner_tap_time_ms_key, R.string.pref_corner_tap_time_ms_default)
      val continueMs =
        if (FeatureFlagReader.invalidSwipeGestureEarlyDetection(context)) {
          SWIPE_CONTINUE_MS_PER_CM * 3
        } else {
          SWIPE_CONTINUE_MS_PER_CM
        }
      return TrainerLimits(
        pxPerCm = pxPerCm,
        touchSlopPx = config.scaledTouchSlop.toFloat(),
        doubleTapSlopPx =
          config.scaledDoubleTapSlop * FeatureFlagReader.gestureDoubleTapSlopMultiplier(context),
        tapTimeoutMs = ViewConfiguration.getTapTimeout().toLong(),
        longPressMs = GestureConfiguration.getTapHoldTimeMs().toLong(),
        multiTapGapMs = GestureConfiguration.getMultiTapTimeoutMs().toLong(),
        multiFingerTapGapMs = GestureConfiguration.getMultiFingerTapTimeoutMs().toLong(),
        swipeStartMs =
          GestureConfiguration.scaleSwipeStartThresholdMs(SWIPE_START_MS_PER_CM).toLong(),
        swipeContinueMs = continueMs.toLong(),
        edgeZonePx = pxPerCm * maxOf(edgeZoneMm, 1) / 10f,
        edgeMenuZonePx = pxPerCm * maxOf(edgeZoneMm, EdgeSwipeTracker.MIN_FOLLOWING_ZONE_MM) / 10f,
        edgeFirstStagePx = pxPerCm * firstClickMm / 10f,
        // The second click setting is the way on from the first click, as EdgeSwipeTracker takes it.
        edgeSecondStagePx = pxPerCm * (firstClickMm + secondClickMm) / 10f,
        cornerSizePx = pxPerCm * maxOf(cornerMm, 1) / 10f,
        cornerTapMs = if (cornerTapMs > 0) cornerTapMs.toLong() else ViewConfiguration.getTapTimeout().toLong(),
        screenWidth = screenWidth,
        screenHeight = screenHeight,
        swipeHoldMs = GestureConfiguration.getSwipeHoldTimeMs().toLong(),
        twoStrokeMs = TrainerExercises.twoStrokeSwipeTimeMs(context).toLong(),
        rotation = rotation,
        oneFingerTapMs = GestureConfiguration.getOneFingerTapTimeMs().toLong(),
        oneFingerLastTapMs = GestureConfiguration.getOneFingerLastTapTimeMs().toLong(),
        holdStartMs = GestureConfiguration.getMultiTapCompletionTimeoutMs().toLong(),
        holdTapMs =
          maxOf(
              ViewConfiguration.getTapTimeout(),
              GestureConfiguration.getLongOneFingerTapTimeMs(),
            )
            .toLong(),
      )
    }
  }
}
