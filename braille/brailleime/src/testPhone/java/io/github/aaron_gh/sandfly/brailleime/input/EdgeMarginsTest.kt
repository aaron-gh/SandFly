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

import io.github.aaron_gh.sandfly.brailleime.input.Swipe.Direction
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EdgeMarginsTest {
  private val width = 1000f
  private val height = 500f

  /** Margins of the layout edges: left, top, right, bottom. */
  private fun margins(left: Float, top: Float, right: Float, bottom: Float) =
    floatArrayOf(left, top, right, bottom)

  @Test
  fun contains_noMargins_ignoresNothingEvenAtOrOutsideTheEdges() {
    val none = margins(0f, 0f, 0f, 0f)
    assertFalse(EdgeMargins.contains(0f, 0f, width, height, none))
    assertFalse(EdgeMargins.contains(-1f, -1f, width, height, none))
    assertFalse(EdgeMargins.contains(width, height, width, height, none))
    assertFalse(EdgeMargins.contains(width + 1, height + 1, width, height, none))
  }

  @Test
  fun contains_eachMarginCoversOnlyItsOwnEdge() {
    val left = margins(50f, 0f, 0f, 0f)
    assertTrue(EdgeMargins.contains(10f, 250f, width, height, left))
    assertTrue(EdgeMargins.contains(49f, 250f, width, height, left))
    assertFalse(EdgeMargins.contains(50f, 250f, width, height, left))
    assertFalse(EdgeMargins.contains(990f, 250f, width, height, left))
    assertFalse(EdgeMargins.contains(500f, 1f, width, height, left))

    val top = margins(0f, 40f, 0f, 0f)
    assertTrue(EdgeMargins.contains(500f, 39f, width, height, top))
    assertFalse(EdgeMargins.contains(500f, 40f, width, height, top))
    assertFalse(EdgeMargins.contains(500f, 499f, width, height, top))

    val right = margins(0f, 0f, 30f, 0f)
    assertTrue(EdgeMargins.contains(971f, 250f, width, height, right))
    assertFalse(EdgeMargins.contains(970f, 250f, width, height, right))
    assertFalse(EdgeMargins.contains(1f, 250f, width, height, right))

    val bottom = margins(0f, 0f, 0f, 20f)
    assertTrue(EdgeMargins.contains(500f, 481f, width, height, bottom))
    assertFalse(EdgeMargins.contains(500f, 480f, width, height, bottom))
    assertFalse(EdgeMargins.contains(500f, 1f, width, height, bottom))
  }

  @Test
  fun contains_corners_areIgnoredByEitherEdge() {
    val leftAndBottom = margins(50f, 0f, 0f, 50f)
    assertTrue(EdgeMargins.contains(10f, 10f, width, height, leftAndBottom))
    assertTrue(EdgeMargins.contains(990f, 490f, width, height, leftAndBottom))
    assertFalse(EdgeMargins.contains(990f, 10f, width, height, leftAndBottom))
  }

  @Test
  fun contains_marginsCoveringTheWholeWidth_areNotApplied() {
    val tooWide = margins(600f, 100f, 400f, 0f)
    assertFalse(EdgeMargins.contains(10f, 250f, width, height, tooWide))
    assertFalse(EdgeMargins.contains(990f, 250f, width, height, tooWide))
    // The other axis still applies.
    assertTrue(EdgeMargins.contains(500f, 50f, width, height, tooWide))
  }

  @Test
  fun userEdge_isTheEdgeASwipeMovesToward() {
    assertEquals(EdgeMargins.TOP, EdgeMargins.userEdge(Direction.UP))
    assertEquals(EdgeMargins.RIGHT, EdgeMargins.userEdge(Direction.RIGHT))
    assertEquals(EdgeMargins.BOTTOM, EdgeMargins.userEdge(Direction.DOWN))
    assertEquals(EdgeMargins.LEFT, EdgeMargins.userEdge(Direction.LEFT))
  }

  /** User margins, indexed by user edge. */
  private val user = FloatArray(4).also {
    it[EdgeMargins.TOP] = 1f
    it[EdgeMargins.RIGHT] = 2f
    it[EdgeMargins.BOTTOM] = 3f
    it[EdgeMargins.LEFT] = 4f
  }

  /** The user edge of each layout edge when the keyboard reports swipes through [reorient]. */
  private fun userEdges(reorient: (Swipe) -> Swipe) =
    IntArray(4) { EdgeMargins.userEdge(reorient(Swipe(EdgeMargins.TOWARD_LAYOUT_EDGE[it], 1)).direction) }

  @Test
  fun layoutMargins_asDisplayed_keepTheEdges() {
    // Slate layouts and tabletop mode in landscape report swipes as they are on the layout.
    assertArrayEquals(
      margins(4f, 1f, 2f, 3f),
      EdgeMargins.layoutMargins(user, userEdges { Swipe(it) }),
      0f,
    )
  }

  @Test
  fun layoutMargins_screenAway_swapLeftAndRight() {
    // Held screen away, the left edge of the layout is on the right of the user.
    assertArrayEquals(
      margins(2f, 1f, 4f, 3f),
      EdgeMargins.layoutMargins(user, userEdges { Swipe.createFromMirror(it) }),
      0f,
    )
  }

  @Test
  fun layoutMargins_phonePortraitLayout_turnAQuarter() {
    // A phone laid out in portrait and typed on in landscape on a table.
    val turned = userEdges { Swipe.createFromRotation90(it) }
    val margins = EdgeMargins.layoutMargins(user, turned)
    for (layoutEdge in 0 until 4) {
      val direction = Swipe.createFromRotation90(Swipe(EdgeMargins.TOWARD_LAYOUT_EDGE[layoutEdge], 1)).direction
      assertEquals(user[EdgeMargins.userEdge(direction)], margins[layoutEdge], 0f)
    }
    // Every user margin lands on exactly one layout edge.
    assertEquals(setOf(1f, 2f, 3f, 4f), margins.toSet())
  }
}
