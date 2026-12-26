/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.focusmanagement.interpreter

import android.graphics.Rect
import android.os.Looper
import android.view.Display
import java.time.Duration
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.TouchExplorationAction
import io.github.aaron_gh.sandfly.screenreader.gesture.HoverlessWindows
import io.github.aaron_gh.sandfly.utils.monitor.InputModeTracker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

/**
 * Chrome reports a touch's first hover for its window's root view, and the hover of the web node
 * under the finger only after, and none at all for the node it reported last. A touch on a link
 * touched before reached only the root view and was taken as one on empty space.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w1080dp-h2400dp-mdpi")
class TouchExplorationInterpreterTest {

  private lateinit var window: AccessibilityWindowInfo
  private lateinit var root: AccessibilityNodeInfo
  private lateinit var link: AccessibilityNodeInfo
  private lateinit var page: AccessibilityNodeInfo
  private lateinit var interpreter: TouchExplorationInterpreter
  private val actions = mutableListOf<TouchExplorationAction>()

  @Before
  fun setUp() {
    HoverlessWindows.clear()
    window = AccessibilityWindowInfo()
    shadowOf(window).apply {
      setId(APP_ID)
      setType(AccessibilityWindowInfo.TYPE_APPLICATION)
      setBoundsInScreen(SCREEN)
      setDisplayId(Display.DEFAULT_DISPLAY)
    }
    root = node(SCREEN).apply { className = "android.widget.FrameLayout" }
    shadowOf(window).setRoot(root)
    page = node(Rect(0, 200, 1080, 2300)).apply { className = "android.webkit.WebView" }
    link =
      node(LINK).apply {
        contentDescription = "Developers room"
        isClickable = true
        isFocusable = true
        addAction(AccessibilityNodeInfo.ACTION_CLICK)
      }
    shadowOf(page).addChild(link)
    shadowOf(root).addChild(page)
    interpreter =
      TouchExplorationInterpreter(InputModeTracker(), RuntimeEnvironment.getApplication())
    interpreter.addTouchExplorationActionListener { action, _ ->
      actions.add(action)
      false
    }
  }

  private fun node(bounds: Rect) =
    AccessibilityNodeInfo().apply {
      setSource(View(RuntimeEnvironment.getApplication()))
      packageName = "com.android.chrome"
      className = "android.view.View"
      setBoundsInScreen(bounds)
      isVisibleToUser = true
      ReflectionHelpers.setField(this, "mWindowId", APP_ID)
      shadowOf(this).setAccessibilityWindowInfo(this@TouchExplorationInterpreterTest.window)
    }

  private fun send(type: Int, source: AccessibilityNodeInfo? = null) {
    val event =
      AccessibilityEvent(type).apply {
        eventTime = android.os.SystemClock.uptimeMillis()
        if (source != null) {
          shadowOf(this).setSourceNode(source)
        }
      }
    interpreter.onAccessibilityEvent(event, null)
  }

  private fun hovers() =
    actions
      .filter { it.type == TouchExplorationAction.HOVER_ENTER }
      .map { it.touchedFocusableNode }

  private fun touchLinkThenLift() {
    send(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START)
    HoverlessWindows.onTouchExplorationRequested(500f, 1100f)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_ENTER, root)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_EXIT, root)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_ENTER, link)
    send(AccessibilityEvent.TYPE_TOUCH_INTERACTION_END)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
  }

  @Test
  fun aSecondTouchOnTheLinkTouchesTheLink() {
    touchLinkThenLift()
    actions.clear()
    // On Chrome, the lookup from the window's root that finds the item under the finger of an
    // empty touch didn't find the link either.
    shadowOf(window).setRoot(null)

    send(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START)
    HoverlessWindows.onTouchExplorationRequested(500f, 1100f)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_ENTER, root)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_EXIT, root)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))

    assertEquals(listOf(AccessibilityNodeInfoCompat.wrap(link)), hovers())
  }

  @Test
  fun aSecondTouchJustBesideTheLinkTouchesTheLink() {
    touchLinkThenLift()
    actions.clear()
    shadowOf(window).setRoot(null)

    // Within the Single-tap distance above the link, where Chrome reports no item.
    send(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START)
    HoverlessWindows.onTouchExplorationRequested(500f, LINK.top - 15f)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_ENTER, root)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_EXIT, root)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))

    assertEquals(listOf(AccessibilityNodeInfoCompat.wrap(link)), hovers())
  }

  @Test
  fun theAppsLateHoverOfAnotherItemWins() {
    touchLinkThenLift()
    actions.clear()
    val text =
      node(Rect(100, 1220, 900, 1400)).apply {
        text = "If you've developed a new game"
        isFocusable = true
      }
    shadowOf(root).addChild(text)

    // Near the link, but Chrome finds the text under the finger 50 ms after its root view's hover.
    send(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START)
    HoverlessWindows.onTouchExplorationRequested(500f, LINK.bottom + 25f)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_ENTER, root)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_EXIT, root)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
    send(AccessibilityEvent.TYPE_VIEW_HOVER_ENTER, text)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))

    assertEquals(listOf(AccessibilityNodeInfoCompat.wrap(text)), hovers())
  }

  @Test
  fun aTouchOnAnotherItemThatTheWindowsRootDoesNotReachIsFoundFromThePage() {
    val other =
      node(Rect(100, 1500, 900, 1600)).apply {
        text = "Sticky, Closed: Database submissions"
        isFocusable = true
      }
    shadowOf(page).addChild(other)
    touchLinkThenLift()
    actions.clear()
    // Chrome's window root doesn't lead to the page's nodes.
    shadowOf(window).setRoot(node(SCREEN))

    send(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START)
    HoverlessWindows.onTouchExplorationRequested(500f, 1550f)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_ENTER, root)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_EXIT, root)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(150))
    send(AccessibilityEvent.TYPE_VIEW_HOVER_ENTER, other)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))

    // Chrome's hover for the item, which focusing it brings, is passed over.
    assertEquals(listOf(AccessibilityNodeInfoCompat.wrap(other)), hovers())
  }

  @Test
  fun aFirstTouchJustBesideALinkTouchesTheLink() {
    // Chrome reports no item in the gap beside a link; the nearest item within the Single-tap
    // distance is touched.
    send(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START)
    HoverlessWindows.onTouchExplorationRequested(500f, LINK.top - 15f)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_ENTER, root)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_EXIT, root)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))

    assertEquals(listOf(AccessibilityNodeInfoCompat.wrap(link)), hovers())
  }

  @Test
  fun aFirstTouchFarFromAnyItemIsEmpty() {
    send(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START)
    HoverlessWindows.onTouchExplorationRequested(500f, LINK.top - 300f)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_ENTER, root)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_EXIT, root)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))

    assertEquals(listOf<AccessibilityNodeInfoCompat?>(null), hovers())
  }

  @Test
  fun aSecondTouchOnTheHeadingAroundTheLinkTouchesTheLink() {
    // A heading around its link is wider than the link's text, and Chrome's hit test takes a
    // touch beside the text for one on the link.
    val heading =
      node(Rect(100, 990, 1000, 1210)).apply {
        text = "Developers room"
        isHeading = true
      }
    val headedLink =
      node(Rect(100, 1000, 500, 1200)).apply {
        contentDescription = "Developers room"
        isClickable = true
        isFocusable = true
        addAction(AccessibilityNodeInfo.ACTION_CLICK)
      }
    shadowOf(heading).addChild(headedLink)
    shadowOf(root).addChild(heading)
    send(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START)
    HoverlessWindows.onTouchExplorationRequested(300f, 1100f)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_ENTER, headedLink)
    send(AccessibilityEvent.TYPE_TOUCH_INTERACTION_END)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
    actions.clear()
    shadowOf(window).setRoot(null)

    send(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START)
    HoverlessWindows.onTouchExplorationRequested(800f, 1100f)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_ENTER, root)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_EXIT, root)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))

    // The link, or the heading that touch exploration focuses for it.
    val focusedForLink =
      setOf(AccessibilityNodeInfoCompat.wrap(headedLink), AccessibilityNodeInfoCompat.wrap(heading))
    assertEquals(1, hovers().size)
    assertTrue(hovers()[0] in focusedForLink)
  }

  @Test
  fun theRootViewsHoverWhileTheFingerRestsOnTheLinkIsNoEmptyTouch() {
    send(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START)
    HoverlessWindows.onTouchExplorationRequested(500f, 1100f)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_ENTER, link)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_ENTER, root)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_EXIT, root)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))

    assertEquals(listOf(AccessibilityNodeInfoCompat.wrap(link)), hovers())
  }

  @Test
  fun aSecondTouchAwayFromTheLinkIsEmpty() {
    touchLinkThenLift()
    actions.clear()

    send(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START)
    HoverlessWindows.onTouchExplorationRequested(500f, 1700f)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_ENTER, root)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_EXIT, root)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))

    assertEquals(listOf<AccessibilityNodeInfoCompat?>(null), hovers())
  }

  @Test
  fun theRootViewsHoverWithNoExitIsEmpty() {
    send(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START)
    HoverlessWindows.onTouchExplorationRequested(500f, 1700f)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_ENTER, link)
    send(AccessibilityEvent.TYPE_VIEW_HOVER_ENTER, root)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))

    assertEquals(listOf(AccessibilityNodeInfoCompat.wrap(link), null), hovers())
  }

  private companion object {
    const val APP_ID = 7
    val SCREEN = Rect(0, 0, 1080, 2400)
    val LINK = Rect(100, 1000, 900, 1200)
  }
}
