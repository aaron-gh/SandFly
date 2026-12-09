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

package io.github.aaron_gh.sandfly.brailleime.input

import android.view.MotionEvent

/**
 * Leaves out of the braille keyboard gestures the fingers that went down in an ignored edge, for as
 * long as they stay down, and gives each touch event the action it would have for the other fingers
 * alone: the first of them to go down is [MotionEvent.ACTION_DOWN] and the last to lift
 * [MotionEvent.ACTION_UP], so a finger resting on an edge doesn't hold a gesture open.
 */
class IgnoredPointers {
  private val ignored = HashSet<Int>()
  private val tracked = HashSet<Int>()

  /**
   * Returns the masked action of the event for the fingers that aren't ignored, or [NONE] when the
   * event is only about ignored fingers.
   *
   * @param action the masked action of the event
   * @param pointerId the ID of the pointer of the action
   * @param inIgnoredEdge whether the pointer went down in an ignored edge; used for down actions
   */
  fun filter(action: Int, pointerId: Int, inIgnoredEdge: Boolean): Int =
    when (action) {
      MotionEvent.ACTION_DOWN -> {
        ignored.clear()
        tracked.clear()
        if (inIgnoredEdge) {
          ignored.add(pointerId)
          NONE
        } else {
          tracked.add(pointerId)
          MotionEvent.ACTION_DOWN
        }
      }
      MotionEvent.ACTION_POINTER_DOWN ->
        if (inIgnoredEdge) {
          ignored.add(pointerId)
          NONE
        } else {
          val first = tracked.isEmpty()
          tracked.add(pointerId)
          if (first) MotionEvent.ACTION_DOWN else MotionEvent.ACTION_POINTER_DOWN
        }
      MotionEvent.ACTION_MOVE -> if (tracked.isEmpty()) NONE else MotionEvent.ACTION_MOVE
      MotionEvent.ACTION_POINTER_UP ->
        if (ignored.remove(pointerId) || !tracked.remove(pointerId)) {
          NONE
        } else if (tracked.isEmpty()) {
          MotionEvent.ACTION_UP
        } else {
          MotionEvent.ACTION_POINTER_UP
        }
      MotionEvent.ACTION_UP -> {
        val wasTracked = tracked.contains(pointerId)
        ignored.clear()
        tracked.clear()
        if (wasTracked) MotionEvent.ACTION_UP else NONE
      }
      MotionEvent.ACTION_CANCEL -> {
        ignored.clear()
        tracked.clear()
        MotionEvent.ACTION_CANCEL
      }
      else -> action
    }

  companion object {
    /** The event is only about ignored fingers. */
    const val NONE = -1
  }
}
