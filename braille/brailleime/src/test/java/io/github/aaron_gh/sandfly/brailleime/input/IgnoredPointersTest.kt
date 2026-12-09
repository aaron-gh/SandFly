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

import android.view.MotionEvent.ACTION_CANCEL
import android.view.MotionEvent.ACTION_DOWN
import android.view.MotionEvent.ACTION_MOVE
import android.view.MotionEvent.ACTION_POINTER_DOWN
import android.view.MotionEvent.ACTION_POINTER_UP
import android.view.MotionEvent.ACTION_UP
import io.github.aaron_gh.sandfly.brailleime.input.IgnoredPointers.Companion.NONE
import org.junit.Assert.assertEquals
import org.junit.Test

class IgnoredPointersTest {
  private val pointers = IgnoredPointers()

  @Test
  fun withoutIgnoredFingers_actionsAreUnchanged() {
    assertEquals(ACTION_DOWN, pointers.filter(ACTION_DOWN, 0, false))
    assertEquals(ACTION_POINTER_DOWN, pointers.filter(ACTION_POINTER_DOWN, 1, false))
    assertEquals(ACTION_MOVE, pointers.filter(ACTION_MOVE, 0, false))
    assertEquals(ACTION_POINTER_UP, pointers.filter(ACTION_POINTER_UP, 1, false))
    assertEquals(ACTION_UP, pointers.filter(ACTION_UP, 0, false))
  }

  @Test
  fun aFingerOnTheEdgeFirst_theNextFingerStartsTheGesture() {
    assertEquals(NONE, pointers.filter(ACTION_DOWN, 0, true))
    assertEquals(NONE, pointers.filter(ACTION_MOVE, 0, false))
    assertEquals(ACTION_DOWN, pointers.filter(ACTION_POINTER_DOWN, 1, false))
    assertEquals(ACTION_POINTER_DOWN, pointers.filter(ACTION_POINTER_DOWN, 2, false))
    assertEquals(ACTION_MOVE, pointers.filter(ACTION_MOVE, 1, false))
    assertEquals(ACTION_POINTER_UP, pointers.filter(ACTION_POINTER_UP, 2, false))
    // The last finger that counts lifts while the edge finger stays down: the gesture ends here.
    assertEquals(ACTION_UP, pointers.filter(ACTION_POINTER_UP, 1, false))
    assertEquals(NONE, pointers.filter(ACTION_MOVE, 0, false))
    assertEquals(NONE, pointers.filter(ACTION_UP, 0, false))
  }

  @Test
  fun aFingerOnTheEdgeDuringAGesture_isLeftOut() {
    assertEquals(ACTION_DOWN, pointers.filter(ACTION_DOWN, 0, false))
    assertEquals(NONE, pointers.filter(ACTION_POINTER_DOWN, 1, true))
    assertEquals(ACTION_MOVE, pointers.filter(ACTION_MOVE, 0, false))
    assertEquals(NONE, pointers.filter(ACTION_POINTER_UP, 1, false))
    assertEquals(ACTION_UP, pointers.filter(ACTION_UP, 0, false))
  }

  @Test
  fun anEdgeFingerThatMovesInward_staysIgnored() {
    assertEquals(NONE, pointers.filter(ACTION_DOWN, 0, true))
    // Moves are about all fingers; with none counted, they are left out.
    assertEquals(NONE, pointers.filter(ACTION_MOVE, 0, false))
    assertEquals(NONE, pointers.filter(ACTION_UP, 0, false))
  }

  @Test
  fun gesturesAfterAnEdgeFingerLifts_startAfresh() {
    assertEquals(NONE, pointers.filter(ACTION_DOWN, 0, true))
    assertEquals(ACTION_DOWN, pointers.filter(ACTION_POINTER_DOWN, 1, false))
    assertEquals(ACTION_UP, pointers.filter(ACTION_POINTER_UP, 1, false))
    // A second gesture while the edge finger is still down.
    assertEquals(ACTION_DOWN, pointers.filter(ACTION_POINTER_DOWN, 2, false))
    assertEquals(NONE, pointers.filter(ACTION_POINTER_UP, 0, false))
    assertEquals(ACTION_UP, pointers.filter(ACTION_UP, 2, false))
    // A new touch, with pointer ID 0 reused, counts.
    assertEquals(ACTION_DOWN, pointers.filter(ACTION_DOWN, 0, false))
    assertEquals(ACTION_UP, pointers.filter(ACTION_UP, 0, false))
  }

  @Test
  fun cancel_forgetsTheIgnoredFingers() {
    assertEquals(NONE, pointers.filter(ACTION_DOWN, 0, true))
    assertEquals(ACTION_CANCEL, pointers.filter(ACTION_CANCEL, 0, false))
    assertEquals(ACTION_DOWN, pointers.filter(ACTION_DOWN, 0, false))
  }
}
