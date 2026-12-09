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

package io.github.aaron_gh.sandfly.screenreader.report

import android.view.accessibility.AccessibilityWindowInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The notes of the Windows log in problem reports (#957). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WindowNotesTest {
  private class Node(
    val visible: Boolean = true,
    val text: Boolean = false,
    val actionable: Boolean = false,
    val children: List<Node> = emptyList(),
  )

  private object FakeTree : WindowNotes.Tree<Node> {
    override fun childCount(node: Node) = node.children.size

    override fun child(node: Node, index: Int) = node.children[index]

    override fun isVisible(node: Node) = node.visible

    override fun hasText(node: Node) = node.text

    override fun isActionable(node: Node) = node.actionable
  }

  private fun budget(clock: () -> Long = { 0L }) = WindowNotes.Budget(clock)

  @Test
  fun countTree_countsEveryItemAndItsKinds() {
    val root =
      Node(
        children =
          listOf(
            Node(text = true),
            Node(actionable = true, children = listOf(Node(text = true, actionable = true))),
            Node(visible = false),
          )
      )

    val counts = WindowNotes.countTree(root, budget(), FakeTree)

    assertEquals(5, counts.nodes)
    assertEquals(4, counts.visible)
    assertEquals(2, counts.withText)
    assertEquals(2, counts.actionable)
    assertNull(counts.stopped)
    assertEquals(
      "5 items, 4 visible, 2 with text or description, 2 actionable",
      counts.describe(),
    )
  }

  @Test
  fun countTree_aWindowWithOnlyItsRoot_saysSo() {
    assertEquals(
      "1 items, 1 visible, 0 with text or description, 0 actionable",
      WindowNotes.countTree(Node(), budget(), FakeTree).describe(),
    )
  }

  @Test
  fun countTree_stopsAtTheItemLimitSharedByTheWindows() {
    val wide = Node(children = List(WindowNotes.MAX_NODES) { Node() })
    val shared = budget()

    val first = WindowNotes.countTree(wide, shared, FakeTree)
    val second = WindowNotes.countTree(Node(), shared, FakeTree)

    assertEquals(WindowNotes.MAX_NODES, first.nodes)
    assertEquals("item limit", first.stopped)
    assertEquals(0, second.nodes)
    assertEquals("item limit", second.stopped)
  }

  @Test
  fun countTree_stopsBelowTheDepthLimit() {
    var deep = Node()
    repeat(WindowNotes.MAX_DEPTH + 10) { deep = Node(children = listOf(deep)) }

    val counts = WindowNotes.countTree(deep, budget(), FakeTree)

    assertEquals(WindowNotes.MAX_DEPTH + 1, counts.nodes)
    assertEquals("depth limit", counts.stopped)
  }

  @Test
  fun countTree_stopsAtTheTimeLimit() {
    var now = 0L
    val clock = { now.also { now += 200 } }
    val root = Node(children = List(10) { Node() })

    val counts = WindowNotes.countTree(root, WindowNotes.Budget(clock), FakeTree)

    assertTrue(counts.nodes < 11)
    assertEquals("time limit", counts.stopped)
  }

  @Test
  fun appendWindow_namesTypeLayerPackageAndShortTitle() {
    val note = StringBuilder()
    WindowNotes.appendWindow(
      note,
      3945,
      AccessibilityWindowInfo.TYPE_APPLICATION,
      2,
      "rs.Raiffeisen.mobile",
      "Moja mBanka",
      active = true,
      focused = true,
    )
    assertEquals(
      "window 3945, TYPE_APPLICATION, layer 2, rs.Raiffeisen.mobile, title \"Moja mBanka\", " +
        "active, focused",
      note.toString(),
    )

    val long = StringBuilder()
    WindowNotes.appendWindow(
      long,
      1,
      AccessibilityWindowInfo.TYPE_SYSTEM,
      0,
      null,
      "x".repeat(WindowNotes.MAX_TITLE + 5),
      active = false,
      focused = false,
    )
    assertEquals(
      "window 1, TYPE_SYSTEM, layer 0, no package, title \"" +
        "x".repeat(WindowNotes.MAX_TITLE) +
        "…\"",
      long.toString(),
    )
  }
}
