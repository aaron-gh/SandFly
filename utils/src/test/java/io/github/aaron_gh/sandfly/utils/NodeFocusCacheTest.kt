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

package com.google.android.accessibility.utils

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

/** A reading order's answers of shouldFocusNode are kept, and forgotten when their inputs change. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NodeFocusCacheTest {
  private val window = 5
  private var nextId = 1L
  private var parentReads = 0

  @After
  fun tearDown() {
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(false)
    NodeOverrides.set(null)
  }

  private inner class Node(
    val name: String,
    text: String? = null,
    clickable: Boolean = false,
    windowId: Int = window,
  ) : AccessibilityNodeInfoCompat(info(text, clickable, windowId)) {
    val kids = ArrayList<Node>()
    var up: Node? = null

    fun add(vararg children: Node): Node {
      for (child in children) {
        kids.add(child)
        child.up = this
      }
      return this
    }

    override fun getChildCount(): Int = kids.size

    override fun getChild(index: Int): AccessibilityNodeInfoCompat? = kids[index]

    override fun getParent(): AccessibilityNodeInfoCompat? {
      parentReads++
      return up
    }

    override fun toString() = name
  }

  private fun info(text: String?, clickable: Boolean, windowId: Int) =
    AccessibilityNodeInfo.obtain().apply {
      ReflectionHelpers.setField(this, "mSourceNodeId", nextId++)
      ReflectionHelpers.setField(this, "mWindowId", windowId)
      setBoundsInScreen(Rect(0, 0, 100, 100))
      isVisibleToUser = true
      isClickable = clickable
      isFocusable = clickable
      if (clickable) {
        addAction(AccessibilityNodeInfo.ACTION_CLICK)
      }
      this.text = text
      className = if (text != null) "android.widget.TextView" else "android.widget.LinearLayout"
    }

  private fun all(node: Node): List<Node> = listOf(node) + node.kids.flatMap { all(it) }

  /** Rows of two texts, plain texts, and containers, some nested. */
  private fun screen(): Node {
    val root = Node("root")
    val list = Node("list")
    for (i in 0 until 4) {
      list.add(
        Node("row$i", clickable = true)
          .add(Node("row$i.title", text = "Title $i"), Node("row$i.box").add(Node("row$i.summary", text = "Summary $i")))
      )
    }
    val section = Node("section").add(Node("heading", text = "Heading"), Node("deep").add(Node("deep.text", text = "Text")))
    return root.add(section, list, Node("button", text = "OK", clickable = true), Node("empty"))
  }

  private fun focus(node: Node, cache: MutableMap<AccessibilityNodeInfoCompat, Boolean>?, checkChildren: Boolean = true) =
    AccessibilityNodeInfoUtils.shouldFocusNode(node, cache, checkChildren)

  private fun assertSameAnswers(root: Node) {
    val cache = NodeFocusCache(window)
    for (pass in 0 until 2) {
      for (node in all(root)) {
        for (checkChildren in listOf(true, false)) {
          assertEquals(
            "$node, checkChildren=$checkChildren, pass $pass",
            focus(node, null, checkChildren),
            focus(node, cache, checkChildren),
          )
        }
      }
    }
  }

  @Test
  fun answersAreTheSameAsWithoutTheCache() {
    assertSameAnswers(screen())
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(true)
    assertSameAnswers(screen())
  }

  @Test
  fun keptAnswersReadNoAncestors() {
    val root = screen()
    val cache = NodeFocusCache(window)
    all(root).forEach { focus(it, cache) }
    parentReads = 0
    all(root).forEach { focus(it, cache) }
    assertEquals(0, parentReads)
  }

  @Test
  fun ancestorsAreReadOnceForAllDescendants() {
    // A text at the end of a long chain of containers, and texts beside each container.
    var top = Node("top")
    val root = top
    for (i in 0 until 20) {
      val next = Node("level$i")
      top.add(Node("text$i", text = "Text $i"), next)
      top = next
    }
    val texts = all(root).filter { it.text != null }
    parentReads = 0
    texts.forEach { focus(it, null) }
    val withoutCache = parentReads
    parentReads = 0
    val cache = NodeFocusCache(window)
    texts.forEach { focus(it, cache) }
    assertTrue("$parentReads reads with the cache, $withoutCache without", parentReads * 4 < withoutCache)
  }

  @Test
  fun focusingTextInsideItemsForgetsTheAnswers() {
    val root = screen()
    val title = all(root).first { it.name == "row0.title" }
    val cache = NodeFocusCache(window)
    assertFalse(focus(title, cache))
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(true)
    assertTrue(focus(title, cache))
  }

  @Test
  fun scriptRulesForgetTheAnswers() {
    val button = all(screen()).first { it.name == "button" }
    val cache = NodeFocusCache(window)
    assertTrue(focus(button, cache))
    NodeOverrides.set(
      object : NodeOverrides.Source {
        override fun role(node: AccessibilityNodeInfoCompat): Int? = null

        override fun state(node: AccessibilityNodeInfoCompat): CharSequence? = null

        override fun hidden(node: AccessibilityNodeInfoCompat) = node == button

        override fun heading(node: AccessibilityNodeInfoCompat): Boolean? = null

        override fun grouped(node: AccessibilityNodeInfoCompat) = false

        override fun order(node: AccessibilityNodeInfoCompat): NodeOverrides.Order? = null
      }
    )
    assertFalse(focus(button, cache))
  }

  @Test
  fun clearingFocusResultsKeepsWhichNodesSpeak() {
    val root = screen()
    val cache = NodeFocusCache(window)
    all(root).forEach { focus(it, cache) }
    val speaking = HashMap(cache)
    cache.clearFocusResults()
    assertEquals(speaking, HashMap(cache))
    parentReads = 0
    all(root).forEach { focus(it, cache) }
    assertTrue(parentReads > 0)
  }

  @Test
  fun nodesOfOtherWindowsAreNotKept() {
    val text = Node("text", text = "Text", windowId = 6)
    Node("parent", windowId = 6).add(text)
    val cache = NodeFocusCache(window)
    focus(text, cache)
    parentReads = 0
    focus(text, cache)
    assertTrue(parentReads > 0)
  }
}
