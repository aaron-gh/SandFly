/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils

import android.content.res.Resources
import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.traversal.OrderedTraversalController
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A ChatGPT answer written as a document: one clickable item taller than the screen. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LongItemTest {
  private val screen = Resources.getSystem().displayMetrics.heightPixels

  /** A node at [top] to [bottom], on screen if any of it is. */
  private inner class Node(
    val name: String,
    val top: Int,
    val bottom: Int,
    vararg nodes: Node,
  ) : AccessibilityNodeInfoCompat(AccessibilityNodeInfo.obtain()) {
    val nodes = nodes.toList()
    var above: Node? = null
    var before: Node? = null
    var reads = 0

    init {
      nodes.forEach { it.above = this }
      setBoundsInScreen(Rect(0, top, 100, bottom))
      isVisibleToUser = bottom > 0 && top < screen
    }

    override fun getChildCount() = nodes.size

    override fun getChild(index: Int): AccessibilityNodeInfoCompat = nodes[index].also { it.reads++ }

    override fun getParent(): AccessibilityNodeInfoCompat? = above

    override fun getTraversalBefore(): AccessibilityNodeInfoCompat? = before

    override fun getTraversalAfter(): AccessibilityNodeInfoCompat? = null

    override fun equals(other: Any?) = this === other

    override fun hashCode() = System.identityHashCode(this)
  }

  private fun paragraph(name: String, top: Int) = Node(name, top, top + 40).apply { text = name }

  private fun heading(name: String, top: Int) =
    Node(name, top, top + 40).apply {
      text = name
      isHeading = true
      isScreenReaderFocusable = true
    }

  private fun item(top: Int, bottom: Int, vararg nodes: Node) =
    Node("item", top, bottom, *nodes).apply {
      isClickable = true
      isFocusable = true
      isScreenReaderFocusable = true
    }

  private fun focuses(node: Node) = AccessibilityNodeInfoUtils.shouldFocusNode(node)

  @Test
  fun paragraphsOfALongItemTakeFocusAndTheItemDoesNot() {
    val title = heading("title", 0)
    val text = paragraph("text", 50)
    val item = item(0, screen * 3, title, text)
    assertFalse(focuses(item))
    assertTrue(focuses(title))
    assertTrue(focuses(text))
  }

  @Test
  fun aCardThatFitsTheScreenStaysOneItem() {
    val title = heading("title", 0)
    val text = paragraph("text", 50)
    val item = item(0, screen / 2, title, text)
    assertTrue(focuses(item))
    assertFalse(focuses(text))
  }

  @Test
  fun aTallItemWithoutHeadingsStaysOneItem() {
    val text = paragraph("text", 50)
    val item = item(0, screen * 3, text)
    assertTrue(focuses(item))
    assertFalse(focuses(text))
  }

  @Test
  fun aTallItemWithItsOwnLabelStaysOneItem() {
    val text = paragraph("text", 50)
    val item = item(0, screen * 3, heading("title", 0), text).apply { contentDescription = "Post" }
    assertTrue(focuses(item))
    assertFalse(focuses(text))
  }

  @Test
  fun textElsewhereInTheWindowIsNotSplit() {
    val item = item(0, screen * 3, heading("title", 0), paragraph("text", 50))
    val label = paragraph("label", 200)
    val card = item(200, 250, label)
    Node("root", 0, screen, item, card)
    assertTrue(focuses(card))
    assertFalse(focuses(label))
  }

  @Test
  fun headingsKeepTheirPlaceAndTheItemItsPlaceInTheWindow() {
    val title = heading("title", 0)
    val text1 = paragraph("text1", 50)
    val part = heading("part", 100)
    val text2 = paragraph("text2", 150)
    val item = item(0, screen * 3, title, text1, part, text2)
    val share = paragraph("share", 10)
    val copy = paragraph("copy", 300)
    val root = Node("root", 0, screen, copy, item, share)
    // Compose orders only the nodes that take focus, the item among its headings.
    share.before = title
    title.before = item
    item.before = part
    part.before = copy
    assertEquals(
      listOf("root", "share", "item", "title", "text1", "part", "text2", "copy"),
      order(root),
    )
  }

  @Test
  fun onlyParagraphsInViewAreRead() {
    val nodes = Array(400) { if (it == 0) heading("0", -4000) else paragraph("$it", -4000 + it * 50) }
    val item = item(-4000, 16000, *nodes)
    val range = LongItem.childrenInView(item)!!
    val inView = nodes.indices.filter { nodes[it].isVisibleToUser }
    assertEquals(inView.first() - 1, range.first)
    assertEquals(inView.last() + 1, range.last)
    assertTrue(nodes.sumOf { it.reads } < 40)
    assertEquals(range.count() + 1, order(item).size)
  }

  @Test
  fun paragraphsOutOfOrderAreAllRead() {
    val nodes = Array(400) { paragraph("$it", if (it % 2 == 0) it * 50 else 8000 - it * 50) }
    assertNull(LongItem.childrenInView(item(0, 20000, *nodes)))
  }

  private fun order(root: Node): List<String> {
    val controller = OrderedTraversalController()
    controller.setSpeakingNodesCache(HashMap())
    controller.initOrder(root, false)
    return generateSequence(controller.findFirst()) { controller.findNext(it) }
      .take(1000)
      .map { (it as Node).name }
      .toList()
  }
}
