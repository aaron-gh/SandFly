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

package com.google.android.accessibility.talkback.focusmanagement

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.accessibility.talkback.focusmanagement.action.NavigationAction
import com.google.android.accessibility.talkback.gesture.PdfViewSwipe
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

/**
 * The scroll commands swipe over a PDF view that has no scroll actions, such as the PdfView of
 * androidx.pdf in Google's PDF viewers (report 670), and only over a known PDF view.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PdfViewSwipeTest {
  private var nextId = 1L
  private var lookups = 0
  private val screen = Rect(0, 0, 1080, 2340)

  private inner class Node(className: String, bounds: Rect, viewId: String? = null) :
    AccessibilityNodeInfoCompat(info(className, bounds, viewId)) {
    var parentNode: Node? = null
    val children = mutableListOf<Node>()

    override fun getParent(): AccessibilityNodeInfoCompat? = parentNode

    override fun getChildCount(): Int = children.size

    override fun getChild(index: Int): AccessibilityNodeInfoCompat? = children[index]

    /** As Android finds nodes by view ID: in this node and its descendants. */
    override fun findAccessibilityNodeInfosByViewId(
      viewId: String
    ): List<AccessibilityNodeInfoCompat> {
      lookups++
      return descendants().filter { it.viewIdResourceName == viewId }
    }

    private fun descendants(): List<Node> = listOf(this) + children.flatMap { it.descendants() }

    fun add(vararg nodes: Node): Node {
      nodes.forEach {
        it.parentNode = this
        children.add(it)
      }
      return this
    }
  }

  @Suppress("DEPRECATION")
  private fun info(className: String, bounds: Rect, viewId: String?) =
    AccessibilityNodeInfo.obtain().apply {
      ReflectionHelpers.setField(this, "mSourceNodeId", nextId++)
      this.className = className
      packageName = PACKAGE
      viewIdResourceName = viewId
      isVisibleToUser = true
      setBoundsInParent(bounds)
      setBoundsInScreen(bounds)
    }

  /**
   * A PDF in Drive as androidx.pdf shows it: PdfView reports the class name of a view group and
   * has the view ID of the fragment's layout, and its pages are virtual views under it.
   */
  private class Pdf(val root: Node, val pdfView: Node, val page: Node, val toolbar: Node)

  private fun drive(): Pdf {
    val page = Node("android.view.View", Rect(0, 300, 1080, 1700))
    val pdfView =
      Node("android.view.ViewGroup", Rect(0, 200, 1080, 2340), "$PACKAGE:id/pdfView").add(page)
    val toolbar = Node("android.widget.Button", Rect(0, 0, 200, 200))
    val content = Node("android.widget.FrameLayout", Rect(0, 200, 1080, 2340)).add(pdfView)
    val root = Node("android.widget.FrameLayout", screen).add(toolbar, content)
    return Pdf(root, pdfView, page, toolbar)
  }

  @Test
  fun pdfViewsAreKnownByClassNameOrViewId() {
    assertTrue(PdfViewSwipe.isPdfView("androidx.pdf.view.PdfView", null))
    assertTrue(PdfViewSwipe.isPdfView("android.view.ViewGroup", "com.example:id/pdfView"))
    assertFalse(PdfViewSwipe.isPdfView("android.view.ViewGroup", "com.example:id/pdfViewer"))
    assertFalse(PdfViewSwipe.isPdfView("androidx.recyclerview.widget.RecyclerView", null))
    assertFalse(PdfViewSwipe.isPdfView(null, null))
  }

  @Test
  fun aPageFindsThePdfViewAroundIt() {
    val pdf = drive()
    assertSame(pdf.pdfView, PdfViewSwipe.pdfViewAround(pdf.page))
  }

  @Test
  fun aPageNeedsNoLookupOfTheWindow() {
    PdfViewSwipe.pdfViewAround(drive().page)
    assertEquals(0, lookups)
  }

  @Test
  fun focusOutsideThePdfViewFindsTheOneInItsWindowInOneLookup() {
    val pdf = drive()
    assertSame(pdf.pdfView, PdfViewSwipe.pdfViewAround(pdf.toolbar))
    assertEquals(1, lookups)
  }

  @Test
  fun theLookupUsesTheAppsPackage() {
    assertEquals("$PACKAGE:id/pdfView", PdfViewSwipe.pdfViewId(PACKAGE))
  }

  @Test
  fun otherAppsHaveNoPdfView() {
    val item = Node("android.widget.LinearLayout", Rect(0, 300, 1080, 500))
    Node("android.widget.FrameLayout", screen)
      .add(Node("androidx.recyclerview.widget.RecyclerView", Rect(0, 200, 1080, 2340)).add(item))
    assertNull(PdfViewSwipe.pdfViewAround(item))
    assertEquals(1, lookups)
  }

  @Test
  fun scrollForwardSwipesUpOverMostOfThePdfView() {
    // The screen less 86 px on the sides and 187 px at the top and bottom, cut to the view:
    // 86 to 994 across and 200 to 2153 down. The finger goes from 85% of that height to 15%.
    val line = PdfViewSwipe.swipeLine(Rect(0, 200, 1080, 2340), screen, PdfViewSwipe.UP)
    assertArrayEquals(floatArrayOf(540f, 1860.05f, 540f, 492.95f), line, 0.01f)
  }

  @Test
  fun scrollBackSwipesDown() {
    val line = PdfViewSwipe.swipeLine(Rect(0, 200, 1080, 2340), screen, PdfViewSwipe.DOWN)
    assertArrayEquals(floatArrayOf(540f, 492.95f, 540f, 1860.05f), line, 0.01f)
  }

  @Test
  fun scrollLeftSwipesLeftAndScrollRightRight() {
    val bounds = Rect(0, 200, 1080, 2340)
    assertArrayEquals(
      floatArrayOf(857.8f, 1176.5f, 222.2f, 1176.5f),
      PdfViewSwipe.swipeLine(bounds, screen, PdfViewSwipe.LEFT),
      0.01f,
    )
    assertArrayEquals(
      floatArrayOf(222.2f, 1176.5f, 857.8f, 1176.5f),
      PdfViewSwipe.swipeLine(bounds, screen, PdfViewSwipe.RIGHT),
      0.01f,
    )
  }

  @Test
  fun aPdfViewOffTheScreenGetsNoSwipe() {
    assertNull(PdfViewSwipe.swipeLine(Rect(0, 2300, 1080, 2340), screen, PdfViewSwipe.UP))
    assertNull(PdfViewSwipe.swipeLine(Rect(), screen, PdfViewSwipe.UP))
  }

  @Test
  fun scrollCommandsMapToTheWayTheDocumentMoves() {
    fun direction(type: Int) = FocusProcessorForLogicalNavigation.pdfSwipeDirection(type)
    assertEquals(PdfViewSwipe.UP, direction(NavigationAction.SCROLL_FORWARD))
    assertEquals(PdfViewSwipe.UP, direction(NavigationAction.SCROLL_UP))
    assertEquals(PdfViewSwipe.DOWN, direction(NavigationAction.SCROLL_BACKWARD))
    assertEquals(PdfViewSwipe.DOWN, direction(NavigationAction.SCROLL_DOWN))
    assertEquals(PdfViewSwipe.LEFT, direction(NavigationAction.SCROLL_LEFT))
    assertEquals(PdfViewSwipe.RIGHT, direction(NavigationAction.SCROLL_RIGHT))
    assertEquals(-1, direction(NavigationAction.DIRECTIONAL_NAVIGATION))
  }

  private companion object {
    const val PACKAGE = "com.google.android.apps.docs"
  }
}
