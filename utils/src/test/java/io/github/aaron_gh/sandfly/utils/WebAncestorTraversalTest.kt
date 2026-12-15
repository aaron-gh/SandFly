/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils

import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WebAncestorTraversalTest {
  private class Node(web: Boolean = false) : AccessibilityNodeInfoCompat(
    AccessibilityNodeInfo.obtain(View(RuntimeEnvironment.getApplication()))) {
    var owner: Node? = null
    var ordinaryReads = 0
    var missingParents = 0
    val flags = mutableListOf<Int>()
    init { if (web) addAction(ACTION_NEXT_HTML_ELEMENT) }
    override fun getParent(): AccessibilityNodeInfoCompat? { ordinaryReads++; return owner }
    override fun getParent(strategy: Int): AccessibilityNodeInfoCompat? {
      flags.add(strategy)
      if (missingParents > 0) {
        missingParents--
        return null
      }
      return owner
    }
  }

  @Test fun webAncestorSearchPrefetchesOnlyTheAncestorsItActuallyWalks() {
    val root = Node()
    val middle = Node(true).apply { owner = root }
    val leaf = Node(true).apply { owner = middle }
    assertSame(root, AccessibilityNodeInfoUtils.getMatchingAncestor(leaf,
      Filter.node { it === root }))
    val wanted = AccessibilityNodeInfoCompat.FLAG_PREFETCH_ANCESTORS or
      AccessibilityNodeInfoCompat.FLAG_PREFETCH_UNINTERRUPTIBLE
    assertEquals(listOf(wanted), leaf.flags)
    assertEquals(listOf(wanted), middle.flags)
    assertEquals(0, leaf.ordinaryReads + middle.ordinaryReads)
  }

  @Test fun nativeAncestorSearchAndCycleDetectionAreUnchanged() {
    val a = Node(); val b = Node(); a.owner = b; b.owner = a
    assertNull(AccessibilityNodeInfoUtils.getMatchingAncestor(a, Filter.node { false }))
    assertEquals(1, a.ordinaryReads)
    assertEquals(1, b.ordinaryReads)
    assertTrue(a.flags.isEmpty() && b.flags.isEmpty())
  }

  private fun webItem(parent: Node? = null) = Node(true).apply {
    className = "android.view.View"
    isVisibleToUser = true
    isEnabled = true
    owner = parent
  }

  // The hover sees the control. The first read of its path cannot reach the WebView,
  // but the walk looking for a focusable ancestor can.
  private fun buttonInFooter(): Pair<Node, Node> {
    val web = webItem().apply { className = "android.webkit.WebView" }
    val footer = webItem(web)
    val button = webItem(footer).apply {
      isClickable = true
      isFocusable = true
      contentDescription = "No thanks"
      missingParents = 1
    }
    return button to footer
  }

  @Test fun hoverKeepsTheWebButtonOnceTheMissingParentIsAvailable() {
    val (button, _) = buttonInFooter()
    assertSame(button, AccessibilityNodeInfoUtils.findFocusFromHover(button))
  }

  @Test fun hoverDoesNotRetryAnOrdinaryWebButton() {
    val (button, _) = buttonInFooter()
    button.missingParents = 0
    assertSame(button, AccessibilityNodeInfoUtils.findFocusFromHover(button))
    assertEquals(1, button.flags.size)
  }

  @Test fun hoverKeepsAnActionableOrNamedParent() {
    val (button, footer) = buttonInFooter()
    footer.isClickable = true
    assertSame(footer, AccessibilityNodeInfoUtils.findFocusFromHover(button))
    button.missingParents = 1
    footer.isClickable = false
    footer.contentDescription = "Actions"
    assertSame(footer, AccessibilityNodeInfoUtils.findFocusFromHover(button))
  }

  @Test fun hoverDoesNotTryToRestoreAnInvisibleOrDisabledControl() {
    val (button, footer) = buttonInFooter()
    button.isVisibleToUser = false
    assertSame(footer, AccessibilityNodeInfoUtils.findFocusFromHover(button))
    button.missingParents = 1
    button.isVisibleToUser = true
    button.isEnabled = false
    assertSame(footer, AccessibilityNodeInfoUtils.findFocusFromHover(button))
  }

  @Test fun noWebViewMeansNoWebFocus() {
    val (button, footer) = buttonInFooter()
    footer.owner = null
    assertNull(AccessibilityNodeInfoUtils.findFocusFromHover(button))
  }
}
