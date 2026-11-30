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

import android.content.SharedPreferences
import androidx.annotation.StringRes
import com.google.android.accessibility.talkback.R
import kotlin.math.abs
import kotlin.math.sqrt

/** What Framing guidance in Take picture and describe says. */
internal enum class FramingInstruction(@StringRes val text: Int) {
  MOVE_LEFT(R.string.picture_framing_move_left),
  MOVE_RIGHT(R.string.picture_framing_move_right),
  MOVE_UP(R.string.picture_framing_move_up),
  MOVE_DOWN(R.string.picture_framing_move_down),
  MOVE_CLOSER(R.string.picture_framing_move_closer),
  MOVE_FARTHER(R.string.picture_framing_move_farther),
  HOLD_STILL(R.string.picture_framing_hold_still),
}

/** A rectangle in pixels, such as the bounds of a text block, with [right] and [bottom] excluded. */
internal data class TextBox(val left: Int, val top: Int, val right: Int, val bottom: Int) {
  val width: Int
    get() = right - left

  val height: Int
    get() = bottom - top
}

/**
 * Framing guidance for Take picture and describe: where the text found in a camera frame is, and
 * which way the phone moves to frame it.
 *
 * Boxes are in the coordinates of the upright frame, as the frame is turned by the camera's
 * rotation before text is recognized in it, so that the top of the frame is the top of the screen.
 * The rear camera's frame isn't mirrored: text cut off at the left edge of the frame goes on to the
 * left of what the camera sees, and moving the phone left brings it into view. The same holds for
 * the other edges.
 */
internal object PictureFraming {
  const val GUIDANCE_PREF = "pref_picture_framing_guidance"
  const val TORCH_PREF = "pref_picture_framing_torch"

  /** How close to an edge of the frame, as a fraction of its width or height, text touches it. */
  const val EDGE_MARGIN = 0.03f

  /** The smallest part of the frame that the text fills before the phone needs to move closer. */
  const val MIN_AREA = 0.25f

  /** How far the text moves between two frames, as a fraction of the frame, while held still. */
  const val MAX_SHIFT = 0.04f

  /** The angular speed, in radians per second, above which the phone is moving. */
  const val MAX_ANGULAR_SPEED = 0.15f

  fun isOn(prefs: SharedPreferences): Boolean = prefs.getBoolean(GUIDANCE_PREF, false)

  /** Whether the torch is turned on in the dark, which needs [isOn] too. */
  fun usesTorch(prefs: SharedPreferences): Boolean = isOn(prefs) && prefs.getBoolean(TORCH_PREF, false)

  /**
   * The bounds of all of [boxes] within a frame of [width] by [height] pixels, or null when no box
   * has an area inside the frame.
   */
  fun union(boxes: List<TextBox>, width: Int, height: Int): TextBox? {
    if (width <= 0 || height <= 0) return null
    var left = Int.MAX_VALUE
    var top = Int.MAX_VALUE
    var right = Int.MIN_VALUE
    var bottom = Int.MIN_VALUE
    for (box in boxes) {
      val l = box.left.coerceIn(0, width)
      val t = box.top.coerceIn(0, height)
      val r = box.right.coerceIn(0, width)
      val b = box.bottom.coerceIn(0, height)
      if (r <= l || b <= t) continue
      left = minOf(left, l)
      top = minOf(top, t)
      right = maxOf(right, r)
      bottom = maxOf(bottom, b)
    }
    return if (left == Int.MAX_VALUE) null else TextBox(left, top, right, bottom)
  }

  /**
   * What the user does so that [text], the bounds of the text in a [width] by [height] frame, is
   * framed: move the phone towards each edge that the text touches, closer when the text fills
   * less than [MIN_AREA] of the frame, farther when it goes past opposite edges or three edges,
   * and hold still when it is framed.
   */
  fun decide(text: TextBox, width: Int, height: Int): FramingInstruction {
    val marginX = width * EDGE_MARGIN
    val marginY = height * EDGE_MARGIN
    val left = text.left <= marginX
    val right = text.right >= width - marginX
    val top = text.top <= marginY
    val bottom = text.bottom >= height - marginY
    val edges = listOf(left, right, top, bottom).count { it }
    if (edges >= 3 || (left && right) || (top && bottom)) return FramingInstruction.MOVE_FARTHER
    if (edges == 2) {
      // A corner: move along the side with more room on the other side of the text.
      val roomX = if (left) width - text.right else text.left
      val roomY = if (top) height - text.bottom else text.top
      return if (roomX >= roomY) horizontal(left) else vertical(top)
    }
    if (left || right) return horizontal(left)
    if (top || bottom) return vertical(top)
    val area = text.width.toFloat() * text.height / (width.toFloat() * height)
    return if (area < MIN_AREA) FramingInstruction.MOVE_CLOSER else FramingInstruction.HOLD_STILL
  }

  private fun horizontal(left: Boolean) =
    if (left) FramingInstruction.MOVE_LEFT else FramingInstruction.MOVE_RIGHT

  private fun vertical(top: Boolean) =
    if (top) FramingInstruction.MOVE_UP else FramingInstruction.MOVE_DOWN

  /**
   * Whether the text moved from [before] to [after] in a [width] by [height] frame: its centre or
   * its size changed by more than [MAX_SHIFT] of the frame.
   */
  fun moved(before: TextBox, after: TextBox, width: Int, height: Int): Boolean {
    val dx = abs((before.left + before.right) - (after.left + after.right)) / 2f / width
    val dy = abs((before.top + before.bottom) - (after.top + after.bottom)) / 2f / height
    val dw = abs(before.width - after.width).toFloat() / width
    val dh = abs(before.height - after.height).toFloat() / height
    return maxOf(dx, dy, dw, dh) > MAX_SHIFT
  }

  /** Whether a gyroscope reading of [x], [y] and [z] radians per second means the phone moves. */
  fun rotating(x: Float, y: Float, z: Float): Boolean =
    sqrt(x * x + y * y + z * z) > MAX_ANGULAR_SPEED
}

/** Lets an instruction be spoken only when it changes, and not sooner than [minIntervalMs]. */
internal class InstructionThrottle(private val minIntervalMs: Long = MIN_INTERVAL_MS) {
  private var last: FramingInstruction? = null
  private var lastAt = 0L

  /** The instruction to speak now for [instruction] at [now], or null to say nothing. */
  fun next(instruction: FramingInstruction, now: Long): FramingInstruction? {
    if (instruction == last) return null
    if (last != null && now - lastAt < minIntervalMs) return null
    last = instruction
    lastAt = now
    return instruction
  }

  companion object {
    const val MIN_INTERVAL_MS = 1_500L
  }
}

/** Says whether the phone has been still for [steadyMs], from readings that it moves or not. */
internal class SteadyDetector(private val steadyMs: Long = STEADY_MS) {
  private var stillSince = -1L

  fun update(now: Long, moving: Boolean) {
    if (moving) {
      stillSince = -1L
    } else if (stillSince < 0) {
      stillSince = now
    }
  }

  fun isSteady(now: Long): Boolean = stillSince >= 0 && now - stillSince >= steadyMs

  companion object {
    const val STEADY_MS = 1_000L
  }
}
