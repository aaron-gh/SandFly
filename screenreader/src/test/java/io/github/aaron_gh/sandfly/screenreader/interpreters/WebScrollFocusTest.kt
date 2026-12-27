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

package io.github.aaron_gh.sandfly.screenreader.interpreters

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.NavigationTarget
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.NavigationAction
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** After a manual scroll, focus out of view in web content moves to an item in view. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WebScrollFocusTest {
  /** The WebView on screen. */
  private val viewport = Rect(0, 100, 1000, 2000)
  private var reads = 0

  private inner class Node(
    bounds: Rect,
    text: String? = null,
    clickable: Boolean = false,
    webView: Boolean = false,
    vararg children: Node,
  ) : AccessibilityNodeInfoCompat(AccessibilityNodeInfo.obtain()) {
    val nodes = children.toList()

    init {
      setBoundsInScreen(bounds)
      className = if (webView) "android.webkit.WebView" else "android.view.View"
      this.text = text
      isClickable = clickable
      isVisibleToUser = true
      addAction(ACTION_NEXT_HTML_ELEMENT)
      addAction(ACTION_PREVIOUS_HTML_ELEMENT)
    }

    override fun getChild(index: Int, flags: Int): AccessibilityNodeInfoCompat? = getChild(index)

    override fun getChildCount() = nodes.size

    override fun getChild(index: Int): AccessibilityNodeInfoCompat {
      reads++
      return nodes[index]
    }


    override fun equals(other: Any?) = this === other

    override fun hashCode() = System.identityHashCode(this)
  }

  private fun item(top: Int, bottom: Int, text: String) =
    Node(Rect(0, top, 1000, bottom), text = text)

  /** Chrome clips a node above the viewport to its top edge. */
  private fun above(text: String) = Node(Rect(0, 100, 1000, 40), text = text)

  /** Chrome clips a node below the viewport to its bottom edge. */
  private fun below(text: String) = Node(Rect(0, 2300, 1000, 2000), text = text)

  @Test
  fun onlyDefaultTouchNavigationCanContinueTheManualFling() {
    fun action() = NavigationAction.Builder().setAction(NavigationAction.DIRECTIONAL_NAVIGATION)
      .setTarget(NavigationTarget.TARGET_DEFAULT).setInputMode(InputModeTracker.INPUT_MODE_TOUCH)
      .setOriginalNavigationGranularity(CursorGranularity.DEFAULT)
    assertTrue(WebScrollFocus.isPlainTouchNavigation(action().build()))
    assertFalse(WebScrollFocus.isPlainTouchNavigation(null))
    assertFalse(WebScrollFocus.isPlainTouchNavigation(
      action().setTarget(NavigationTarget.TARGET_HEADING).build()))
    assertFalse(WebScrollFocus.isPlainTouchNavigation(
      action().setInputMode(InputModeTracker.INPUT_MODE_KEYBOARD).build()))
    assertFalse(WebScrollFocus.isPlainTouchNavigation(
      action().setOriginalNavigationGranularity(CursorGranularity.WORD).build()))
    assertFalse(WebScrollFocus.isPlainTouchNavigation(
      action().setAction(NavigationAction.JUMP_TO_TOP).build()))
  }

  @Test
  fun aManualFlingCanContinueAfterAFlickToAnAlreadyVisibleItem() {
    val focus = item(400, 600, "Next visible item")
    val page = Node(viewport, null, false, true)
    assertTrue(WebScrollFocus.continuesManualScrollAfterNavigation(
      900, 100, 200, FocusActionInfo.LOGICAL_NAVIGATION, true, focus, page))
  }

  @Test
  fun aFlingMovingAwayFromALateNavigationTargetIsStillManual() {
    val page = Node(viewport, null, false, true)
    assertTrue(WebScrollFocus.continuesManualScrollAfterNavigation(
      900, 100, 200, FocusActionInfo.LOGICAL_NAVIGATION, true, above("Focus left above"), page))
    assertTrue(WebScrollFocus.continuesManualScrollAfterNavigation(
      900, 100, 200, FocusActionInfo.LOGICAL_NAVIGATION, false, below("Focus left below"), page))
  }

  @Test
  fun unrelatedOrOldNavigationDoesNotBecomeManualScrolling() {
    val focus = item(400, 600, "Next visible item")
    val page = Node(viewport, null, false, true)
    for ((event, manual, navigation) in listOf(Triple(150L, 100L, 200L),
      Triple(900L, 200L, 100L), Triple(4000L, 100L, 200L), Triple(900L, -1L, 200L))) {
      assertFalse(WebScrollFocus.continuesManualScrollAfterNavigation(
        event, manual, navigation, FocusActionInfo.LOGICAL_NAVIGATION, true, focus, page))
    }
    for (source in listOf(FocusActionInfo.MANUAL_SCROLL, FocusActionInfo.TOUCH_EXPLORATION,
      FocusActionInfo.SCREEN_STATE_CHANGE, FocusActionInfo.UNKNOWN)) {
      assertFalse(WebScrollFocus.continuesManualScrollAfterNavigation(
        900, 100, 200, source, true, focus, page))
    }
  }

  @Test
  fun browserNavigationToAnOffscreenItemKeepsItsNormalScrollHandling() {
    val page = Node(viewport, null, false, true)
    assertFalse(WebScrollFocus.continuesManualScrollAfterNavigation(
      900, 100, 200, FocusActionInfo.LOGICAL_NAVIGATION, false, above("Earlier item"), page))
    assertFalse(WebScrollFocus.continuesManualScrollAfterNavigation(
      900, 100, 200, FocusActionInfo.LOGICAL_NAVIGATION, true, below("Later item"), page))
    for (focus in listOf(item(400, 600, "Hidden item").apply { isVisibleToUser = false },
      item(400, 600, "Text being edited").apply { isEditable = true },
      Node(Rect(), text = "Unknown bounds"))) {
      assertFalse(WebScrollFocus.continuesManualScrollAfterNavigation(
        900, 100, 200, FocusActionInfo.LOGICAL_NAVIGATION, true, focus, page))
    }
  }

  @Test
  fun boundsClippedAtAnEdgeOfTheViewportAreOutsideIt() {
    assertTrue(WebScrollFocus.isOutside(Rect(0, 100, 1000, 40), viewport))
    assertTrue(WebScrollFocus.isOutside(Rect(0, 2300, 1000, 2000), viewport))
    assertTrue(WebScrollFocus.isOutside(Rect(0, 100, 1000, 100), viewport))
    assertTrue(WebScrollFocus.isOutside(Rect(1000, 500, 1400, 600), viewport))
  }

  @Test
  fun boundsInTheViewportAreNotOutsideIt() {
    assertFalse(WebScrollFocus.isOutside(Rect(0, 100, 1000, 300), viewport))
    assertFalse(WebScrollFocus.isOutside(Rect(900, 500, 1400, 600), viewport))
    assertFalse(WebScrollFocus.isOutside(Rect(0, 500, 1000, 500), viewport))
  }

  @Test
  fun boundsThatAreAllZeroAreUnknownAndNotOutside() {
    assertFalse(WebScrollFocus.isOutside(Rect(), viewport))
  }























  @Test
  fun aStripAcrossTheTopOfTheViewHidesTheItemsAboveItsBottom() {
    val view = Rect(0, 150, 1220, 2600)
    // The bounds recorded in an Uber Eats restaurant menu.
    val strip = Rect(179, 550, 1220, 740)

    assertEquals(Rect(0, 740, 1220, 2600), WebScrollFocus.belowFixedStrip(view, strip))
    assertTrue(WebScrollFocus.isUnderFixedStrip(Rect(57, 150, 598, 592), view, strip))
    assertFalse(WebScrollFocus.isUnderFixedStrip(Rect(57, 600, 598, 900), view, strip))
    // A tab in the strip.
    assertFalse(WebScrollFocus.isUnderFixedStrip(Rect(400, 560, 600, 730), view, strip))
  }

  @Test
  fun aStripLowInTheViewOrNarrowHidesNothing() {
    val view = Rect(0, 150, 1220, 2600)

    assertEquals(view, WebScrollFocus.belowFixedStrip(view, Rect(0, 1200, 1220, 1400)))
    assertEquals(view, WebScrollFocus.belowFixedStrip(view, Rect(0, 550, 400, 740)))
    assertEquals(view, WebScrollFocus.belowFixedStrip(view, Rect()))
    assertFalse(WebScrollFocus.isUnderFixedStrip(Rect(0, 150, 1220, 500), view, Rect()))
  }

  @Test
  fun aScrollWhileTouchingIsTheUsers() {
    assertTrue(WebScrollFocus.isUserScroll(1500, 1000, 900, true, 500))
  }

  @Test
  fun aScrollShortlyAfterTheTouchEndedIsTheUsersFling() {
    val end = 1200L
    assertTrue(WebScrollFocus.isUserScroll(end + WebScrollFocus.FLING_MS - 1, 1000, end, false, 500))
    assertFalse(WebScrollFocus.isUserScroll(end + WebScrollFocus.FLING_MS, 1000, end, false, 500))
  }

  @Test
  fun aScrollAfterFocusMovedSinceTheTouchStartedIsThePagesOwn() {
    // A swipe: the touch starts, focus moves, the page scrolls to the focused item.
    assertFalse(WebScrollFocus.isUserScroll(1300, 1000, 1100, false, 1150))
  }

  @Test
  fun aScrollWithoutATouchIsNotTheUsers() {
    assertFalse(WebScrollFocus.isUserScroll(1300, -1, -1, false, 500))
    assertFalse(WebScrollFocus.isUserScroll(900, 1000, 1100, false, 500))
  }






  @Test
  fun aScrollBeforeANewTouchIsCheckedAgainstTheTouchBefore() {
    // Scrolled at 1500 with the touch of 1000 to 1400; a swipe started at 1600.
    assertTrue(WebScrollFocus.isUserScroll(1500, 1600, 1400, true, 1000, 1400, 500))
    // Focus moved during the touch before.
    assertFalse(WebScrollFocus.isUserScroll(1500, 1600, 1400, true, 1000, 1400, 1100))
    assertFalse(WebScrollFocus.isUserScroll(1500, 1600, 1400, true, -1, -1, 500))
  }

  private fun sideways(node: Node) =
    node.apply {
      isScrollable = true
      addAction(AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_SCROLL_LEFT)
      addAction(AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_SCROLL_RIGHT)
    }

  @Test
  fun aStripWithOnlySidewaysScrollActionsScrollsOnlySideways() {
    assertTrue(WebScrollFocus.scrollsOnlySideways(sideways(Node(Rect(0, 100, 1000, 200)))))
  }

  @Test
  fun aNodeThatAlsoScrollsDownDoesNotScrollOnlySideways() {
    val node = sideways(Node(Rect(0, 100, 1000, 2000)))
    node.addAction(AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_SCROLL_DOWN)

    assertFalse(WebScrollFocus.scrollsOnlySideways(node))
  }

  @Test
  fun aNodeWithoutScrollActionsDoesNotScrollOnlySideways() {
    assertFalse(WebScrollFocus.scrollsOnlySideways(Node(Rect(0, 100, 1000, 200))))
  }



  @Test
  fun recoveryFocus_keepsTheFlingAUserScroll() {
    // Times from the capture in SandFly#37: the recovery focused an item during the fling.
    val touchStart = 83851810L
    val touchEnd = 83851991L
    val focus = 83852158L
    val scroll = 83852665L
    val recovery = WebScrollFocus.focusTimeForUserScroll(FocusActionInfo.MANUAL_SCROLL, focus)
    assertTrue(WebScrollFocus.isUserScroll(scroll, touchStart, touchEnd, false, recovery))
  }

  @Test
  fun navigationFocus_endsTheFling() {
    val focus = WebScrollFocus.focusTimeForUserScroll(FocusActionInfo.LOGICAL_NAVIGATION, 1150L)
    assertFalse(WebScrollFocus.isUserScroll(1300, 1000, 1100, false, focus))
  }
}
