/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.gesture

import android.graphics.Rect
import android.view.Display
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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
 * Threads (SandFly#440): on its main tabs, touch exploration's hover reaches only an empty
 * container as large as the window, over Compose items with correct bounds.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HoverlessWindowsTest {

  private lateinit var window: AccessibilityWindowInfo
  private lateinit var root: AccessibilityNodeInfo
  private lateinit var post: AccessibilityNodeInfo
  private lateinit var overlay: AccessibilityNodeInfo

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
    root = node(SCREEN)
    shadowOf(window).setRoot(root)
    val feed = node(Rect(0, 200, 1080, 2200))
    post =
      node(Rect(0, 1000, 1080, 1400)).apply {
        text = "Post by someone"
        isClickable = true
        isFocusable = true
        addAction(AccessibilityNodeInfo.ACTION_CLICK)
      }
    shadowOf(feed).addChild(post)
    shadowOf(root).addChild(feed)
    // Drawn over the feed, it takes the hover and reports it for itself.
    overlay = node(SCREEN).apply { className = "android.view.ViewGroup" }
    shadowOf(root).addChild(overlay)
  }

  private fun node(bounds: Rect) =
    AccessibilityNodeInfo().apply {
      // Distinct sources keep the nodes unequal.
      setSource(View(RuntimeEnvironment.getApplication()))
      packageName = "com.instagram.barcelona"
      className = "android.view.View"
      setBoundsInScreen(bounds)
      isVisibleToUser = true
      ReflectionHelpers.setField(this, "mWindowId", APP_ID)
      shadowOf(this).setAccessibilityWindowInfo(this@HoverlessWindowsTest.window)
    }

  private fun itemFor(touched: AccessibilityNodeInfo) =
    HoverlessWindows.itemUnderFinger(AccessibilityNodeInfoCompat.wrap(touched))

  @Test
  fun hoverOnTheEmptyContainerFocusesThePostUnderTheFinger() {
    HoverlessWindows.onTouchExplorationRequested(500f, 1200f)
    assertEquals(AccessibilityNodeInfoCompat.wrap(post), itemFor(overlay))
  }

  @Test
  fun aFocusableContainerInAnInvisibleViewFocusesTheItemUnderTheFinger() {
    // ChatGPT reports the view that holds its answers as not visible.
    val answer =
      node(Rect(72, 300, 1008, 2100)).apply {
        text = "An answer"
        isClickable = true
        isFocusable = true
        addAction(AccessibilityNodeInfo.ACTION_CLICK)
      }
    val container = node(SCREEN).apply { isFocusable = true }
    shadowOf(container).addChild(answer)
    val view = node(SCREEN).apply { isVisibleToUser = false }
    shadowOf(view).addChild(container)
    shadowOf(root).addChild(view)
    // Away from the post of the setup.
    HoverlessWindows.onTouchExplorationRequested(500f, 1700f)
    assertEquals(AccessibilityNodeInfoCompat.wrap(answer), itemFor(container))
  }

  @Test
  fun aStatusItemUnderAnEmptyTouchIsNotFocused() {
    // Gemini: a touch on an empty part of the chat found its "Response completed" status.
    val status =
      node(Rect(0, 1500, 1080, 1600)).apply {
        text = "Response completed"
        liveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
      }
    val container = node(SCREEN).apply { isFocusable = true }
    shadowOf(container).addChild(status)
    shadowOf(root).addChild(container)
    HoverlessWindows.onTouchExplorationRequested(500f, 1550f)
    assertNull(itemFor(container))
  }

  @Test
  fun aBackdropAsLargeAsTheWindowIsNotFocused() {
    val backdrop = node(Rect(0, 100, 1080, 2300)).apply { text = "Chat" }
    val container = node(SCREEN).apply { isFocusable = true }
    shadowOf(container).addChild(backdrop)
    shadowOf(root).addChild(container)
    HoverlessWindows.onTouchExplorationRequested(500f, 1700f)
    assertNull(itemFor(container))
  }

  /** Gemini (report #879): its chat is a focusable container that reads only its status. */
  private fun geminiChat(): AccessibilityNodeInfoCompat {
    val status = node(Rect(0, 1500, 1080, 1600)).apply { text = "Response completed" }
    val message =
      node(Rect(0, 400, 1080, 1000)).apply {
        text = "An answer"
        isFocusable = true
      }
    val container = node(SCREEN).apply { isFocusable = true }
    shadowOf(container).addChild(message)
    shadowOf(container).addChild(status)
    shadowOf(root).addChild(container)
    return AccessibilityNodeInfoCompat.wrap(container)
  }

  @Test
  fun aTouchOnAnEmptyPartOfAContainerThatReadsAStatusTouchesNothing() {
    val chat = geminiChat()
    HoverlessWindows.onTouchExplorationRequested(500f, 2000f)
    assertTrue(HoverlessWindows.touchesEmptyPartOf(chat))
    // The app's further hover of the same touch.
    assertTrue(HoverlessWindows.touchesEmptyPartOf(chat))
  }

  @Test
  fun aTouchOnTheTextAContainerReadsFocusesTheContainer() {
    val chat = geminiChat()
    HoverlessWindows.onTouchExplorationRequested(500f, 1550f)
    assertFalse(HoverlessWindows.touchesEmptyPartOf(chat))
  }

  @Test
  fun onlyTheFirstHoverOfATouchIsAtItsStartPosition() {
    val chat = geminiChat()
    HoverlessWindows.onTouchExplorationRequested(500f, 700f)
    assertFalse(HoverlessWindows.touchesEmptyPartOf(AccessibilityNodeInfoCompat.wrap(post)))
    assertFalse(HoverlessWindows.touchesEmptyPartOf(chat))
  }

  @Test
  fun aContainerWithALabelOrActionOrNothingToReadIsLeftAlone() {
    val chat = geminiChat()
    HoverlessWindows.onTouchExplorationRequested(500f, 2000f)
    chat.isClickable = true
    assertFalse(HoverlessWindows.touchesEmptyPartOf(chat))
    val labelled = node(SCREEN).apply { isFocusable = true; contentDescription = "Chat" }
    shadowOf(root).addChild(labelled)
    HoverlessWindows.onTouchExplorationRequested(500f, 2000f)
    assertFalse(HoverlessWindows.touchesEmptyPartOf(AccessibilityNodeInfoCompat.wrap(labelled)))
    val silent = node(SCREEN).apply { isFocusable = true }
    shadowOf(root).addChild(silent)
    HoverlessWindows.onTouchExplorationRequested(500f, 2000f)
    assertFalse(HoverlessWindows.touchesEmptyPartOf(AccessibilityNodeInfoCompat.wrap(silent)))
  }

  @Test
  fun withoutAFingerPositionNothingIsFound() {
    assertNull(itemFor(overlay))
    HoverlessWindows.onTouchExplorationRequested(500f, 1200f)
    HoverlessWindows.clearStart()
    assertNull(itemFor(overlay))
  }

  @Test
  fun emptySpaceFindsNothing() {
    HoverlessWindows.onTouchExplorationRequested(500f, 600f)
    assertNull(itemFor(overlay))
  }

  @Test
  fun aLabelledContainerIsLeftAlone() {
    HoverlessWindows.onTouchExplorationRequested(500f, 1200f)
    overlay.contentDescription = "Home"
    assertNull(itemFor(overlay))
  }

  @Test
  fun aSmallContainerIsLeftAlone() {
    HoverlessWindows.onTouchExplorationRequested(500f, 1200f)
    overlay.setBoundsInScreen(Rect(0, 900, 1080, 1500))
    assertNull(itemFor(overlay))
  }

  @Test
  fun otherWindowTypesAreLeftAlone() {
    HoverlessWindows.onTouchExplorationRequested(500f, 1200f)
    shadowOf(window).setType(AccessibilityWindowInfo.TYPE_SYSTEM)
    assertNull(itemFor(overlay))
  }

  /**
   * TikTok's video page: a clickable frame with no label over the page takes every hover. The
   * Like button is drawn over it, and the clickable "Video" view over the page is listed after it.
   */
  private fun tikTokPage(
    parent: AccessibilityNodeInfo = root
  ): Triple<AccessibilityNodeInfo, AccessibilityNodeInfo, AccessibilityNodeInfo> {
    val frame = clickable(node(SCREEN))
    val like = clickable(node(Rect(880, 1300, 1080, 1480))).apply { contentDescription = "Like video" }
    val buttons = clickable(node(Rect(0, 1000, 1080, 2200))).apply { addChild(like) }
    val widgets = node(SCREEN).apply { addChild(frame) }
    shadowOf(widgets).addChild(buttons)
    val video = clickable(node(SCREEN)).apply { contentDescription = "Video" }
    shadowOf(parent).addChild(widgets)
    shadowOf(parent).addChild(video)
    return Triple(frame, like, video)
  }

  private fun clickable(node: AccessibilityNodeInfo) =
    node.apply {
      isClickable = true
      isFocusable = true
      addAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

  private fun AccessibilityNodeInfo.addChild(child: AccessibilityNodeInfo) {
    shadowOf(this).addChild(child)
  }

  private fun coverItemFor(touched: AccessibilityNodeInfo) =
    HoverlessWindows.itemOverSilentCover(AccessibilityNodeInfoCompat.wrap(touched))

  @Test
  fun silentCover_focusesTheButtonUnderTheFinger() {
    val (frame, like, _) = tikTokPage()
    HoverlessWindows.onTouchExplorationRequested(980f, 1390f)
    assertEquals(AccessibilityNodeInfoCompat.wrap(like), coverItemFor(frame))
  }

  @Test
  fun silentCover_awayFromTheButtons_focusesTheVideo() {
    val (frame, _, video) = tikTokPage()
    HoverlessWindows.onTouchExplorationRequested(400f, 600f)
    assertEquals(AccessibilityNodeInfoCompat.wrap(video), coverItemFor(frame))
  }

  @Test
  fun pagerOverThePage_focusesTheButtonUnderTheFinger() {
    // TikTok reports the hover for the feed's pager first, read as "Page". The page is in it.
    val pager =
      node(SCREEN).apply {
        className = "androidx.viewpager.widget.ViewPager"
        isFocusable = true
        isScrollable = true
        addAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
        addChild(node(Rect(0, 100, 1080, 200)).apply { text = "LIVE now" })
      }
    shadowOf(root).addChild(pager)
    val (_, like, _) = tikTokPage(pager)
    HoverlessWindows.onTouchExplorationRequested(980f, 1390f)
    assertEquals(AccessibilityNodeInfoCompat.wrap(like), coverItemFor(pager))
  }

  @Test
  fun pagerOverThePage_awayFromTheButtons_focusesTheVideoAndNotThePager() {
    // Smaller than the "Video" view, the pager would be the smallest item that speaks.
    val pager =
      node(Rect(0, 0, 1080, 2300)).apply {
        className = "androidx.viewpager.widget.ViewPager"
        isFocusable = true
        isScrollable = true
        addAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
        addChild(node(Rect(0, 100, 1080, 200)).apply { text = "LIVE now" })
      }
    shadowOf(root).addChild(pager)
    val (frame, _, video) = tikTokPage(pager)
    HoverlessWindows.onTouchExplorationRequested(400f, 600f)
    assertEquals(AccessibilityNodeInfoCompat.wrap(video), coverItemFor(pager))
    assertEquals(AccessibilityNodeInfoCompat.wrap(video), coverItemFor(frame))
  }

  @Test
  fun silentCover_aLabelledCoverIsLeftAlone() {
    val (frame, _, _) = tikTokPage()
    frame.contentDescription = "Page"
    HoverlessWindows.onTouchExplorationRequested(980f, 1390f)
    assertNull(coverItemFor(frame))
  }

  @Test
  fun silentCover_aSmallSilentButtonIsLeftAlone() {
    val (_, like, _) = tikTokPage()
    like.contentDescription = null
    HoverlessWindows.onTouchExplorationRequested(980f, 1390f)
    assertNull(coverItemFor(like))
  }

  @Test
  fun silentCover_withoutAFingerPositionNothingIsFound() {
    val (frame, _, _) = tikTokPage()
    assertNull(coverItemFor(frame))
  }

  @Test
  fun silentCover_theAppsFurtherHoversOfTheTouch_getTheSameItem() {
    val (frame, like, _) = tikTokPage()
    HoverlessWindows.onTouchExplorationRequested(980f, 1390f)
    assertEquals(AccessibilityNodeInfoCompat.wrap(like), coverItemFor(frame))
    // TikTok reports the frame again a few milliseconds later, as for the pager before it.
    assertEquals(AccessibilityNodeInfoCompat.wrap(like), coverItemFor(frame))
  }

  @Test
  fun silentCover_aFingerThatStartsOnAButtonAndSlidesOntoTheCover_doesNotTakeTheButton() {
    val (frame, like, _) = tikTokPage()
    HoverlessWindows.onTouchExplorationRequested(980f, 1390f)
    // The touch's first hover is the labelled button itself.
    assertNull(coverItemFor(like))
    // The finger slides onto the video; the frame is focused, not the button.
    assertNull(coverItemFor(frame))
  }

  @Test
  fun silentCover_onlyTheFirstHoverOfATouchSearches() {
    val (frame, like, _) = tikTokPage()
    HoverlessWindows.onTouchExplorationRequested(400f, 600f)
    assertNull(coverItemFor(like))
    HoverlessWindows.onTouchExplorationRequested(980f, 1390f)
    assertEquals(AccessibilityNodeInfoCompat.wrap(like), coverItemFor(frame))
  }

  @Test
  fun scrimDrawnOverThePage_keepsItsHover() {
    val (_, _, _) = tikTokPage()
    // A dialog's scrim over the whole window, clickable and with no label, drawn last.
    val scrim = clickable(node(SCREEN))
    shadowOf(root).addChild(scrim)
    HoverlessWindows.onTouchExplorationRequested(980f, 1390f)
    assertNull(coverItemFor(scrim))
  }

  @Test
  fun silentFrameDrawnOverTheVideoOfAFeedPage_focusesTheVideo() {
    // On some TikTok videos the frame with no label is drawn over the "Video" view of its page.
    val pager =
      node(SCREEN).apply {
        className = "androidx.viewpager.widget.ViewPager"
        isFocusable = true
        isScrollable = true
        addAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
      }
    shadowOf(root).addChild(pager)
    val page = node(SCREEN)
    shadowOf(pager).addChild(page)
    val video = clickable(node(SCREEN)).apply { contentDescription = "Video" }
    val frame = clickable(node(SCREEN))
    // Listed, and drawn, after the video.
    shadowOf(page).addChild(video)
    shadowOf(page).addChild(frame)
    HoverlessWindows.onTouchExplorationRequested(400f, 600f)
    assertEquals(AccessibilityNodeInfoCompat.wrap(video), coverItemFor(frame))
  }

  @Test
  fun silentFrameDrawnOverTheButtonsOfAFeedPage_focusesTheButtonUnderTheFinger() {
    // On many TikTok videos the frame is drawn over the buttons of its page too.
    val pager =
      node(SCREEN).apply {
        className = "androidx.viewpager.widget.ViewPager"
        isScrollable = true
        addAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
      }
    shadowOf(root).addChild(pager)
    val page = node(SCREEN)
    shadowOf(pager).addChild(page)
    val video = clickable(node(SCREEN)).apply { contentDescription = "Video" }
    val like = clickable(node(Rect(880, 1300, 1080, 1480))).apply { contentDescription = "Like video" }
    val frame = clickable(node(SCREEN))
    shadowOf(page).addChild(video)
    shadowOf(page).addChild(like)
    shadowOf(page).addChild(frame)
    HoverlessWindows.onTouchExplorationRequested(980f, 1390f)
    assertEquals(AccessibilityNodeInfoCompat.wrap(like), coverItemFor(frame))
  }

  /**
   * A TikTok feed page whose "Video" view has no label while the video plays (report 1239): the
   * view, which can be long pressed, and the clickable frame with no label drawn over it.
   */
  private fun playingVideoPage(): Pair<AccessibilityNodeInfo, AccessibilityNodeInfo> {
    val pager =
      node(SCREEN).apply {
        className = "androidx.viewpager.widget.ViewPager"
        isScrollable = true
        addAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
      }
    shadowOf(root).addChild(pager)
    val page = node(SCREEN)
    shadowOf(pager).addChild(page)
    val video =
      clickable(node(Rect(0, 0, 1080, 2250))).apply {
        isLongClickable = true
        addAction(AccessibilityNodeInfo.ACTION_LONG_CLICK)
      }
    val frame = clickable(node(Rect(0, 0, 1080, 2250)))
    shadowOf(page).addChild(video)
    shadowOf(page).addChild(frame)
    return video to frame
  }

  @Test
  fun silentFrameOverAVideoWithNoLabel_focusesTheVideoThatCanBeLongPressed() {
    val (video, frame) = playingVideoPage()
    HoverlessWindows.onTouchExplorationRequested(400f, 600f)
    assertEquals(AccessibilityNodeInfoCompat.wrap(video), coverItemFor(frame))
  }

  @Test
  fun silentFrameOverAVideoWithNoLabel_aFrameThatCanBeLongPressedIsLeftAlone() {
    val (_, frame) = playingVideoPage()
    frame.isLongClickable = true
    HoverlessWindows.onTouchExplorationRequested(400f, 600f)
    assertNull(coverItemFor(frame))
  }

  @Test
  fun silentFrameOverAViewThatCanOnlyBeClicked_isLeftAlone() {
    val (video, frame) = playingVideoPage()
    video.isLongClickable = false
    HoverlessWindows.onTouchExplorationRequested(400f, 600f)
    assertNull(coverItemFor(frame))
  }

  @Test
  fun silentFrameOverAPressableLayerOutsideAPager_isLeftAlone() {
    val layer =
      clickable(node(SCREEN)).apply {
        isLongClickable = true
        addAction(AccessibilityNodeInfo.ACTION_LONG_CLICK)
      }
    val frame = clickable(node(SCREEN))
    shadowOf(root).addChild(layer)
    shadowOf(root).addChild(frame)
    HoverlessWindows.onTouchExplorationRequested(400f, 600f)
    assertNull(coverItemFor(frame))
  }

  @Test
  fun silentLayer_needsAPagerAroundCoverAndItem() {
    val card = clickable(node(Rect(0, 400, 1080, 1400))).apply { contentDescription = "Card" }
    val frame = clickable(node(SCREEN))
    shadowOf(root).addChild(card)
    shadowOf(root).addChild(frame)
    val framePath = listOf(frame, root).map { AccessibilityNodeInfoCompat.wrap(it) }
    assertFalse(HoverlessWindows.isSilentLayerOf(AccessibilityNodeInfoCompat.wrap(card), framePath))
  }

  @Test
  fun silentLayer_isNotThePageThatHoldsTheCover() {
    val pager =
      node(SCREEN).apply {
        className = "androidx.viewpager.widget.ViewPager"
        isScrollable = true
        addAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
      }
    shadowOf(root).addChild(pager)
    val page = clickable(node(SCREEN)).apply { contentDescription = "Page" }
    shadowOf(pager).addChild(page)
    val frame = clickable(node(SCREEN))
    shadowOf(page).addChild(frame)
    val framePath = listOf(frame, page, pager, root).map { AccessibilityNodeInfoCompat.wrap(it) }
    assertFalse(HoverlessWindows.isSilentLayerOf(AccessibilityNodeInfoCompat.wrap(page), framePath))
  }

  @Test
  fun labelledScrollingViewOverTheWindow_isNoSilentCover() {
    val article =
      node(SCREEN).apply {
        isScrollable = true
        addAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
        contentDescription = "Article"
      }
    shadowOf(root).addChild(article)
    assertFalse(HoverlessWindows.coversWindowSilently(AccessibilityNodeInfoCompat.wrap(article)))
  }

  @Test
  fun windowFirstItemIsASilentCover_focusGoesToTheFirstItemRead() {
    val (frame, like, _) = tikTokPage()
    val rootCompat = AccessibilityNodeInfoCompat.wrap(root)
    val strategy =
      io.github.aaron_gh.sandfly.utils.traversal.OrderedTraversalStrategy(rootCompat)
    val filter =
      io.github.aaron_gh.sandfly.utils.Filter.node {
        io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils.shouldFocusNode(it)
      }
    val first = AccessibilityNodeInfoCompat.wrap(frame)
    val focused = HoverlessWindows.firstSpokenItemAfterSilentCover(first, strategy, filter)
    assertEquals(AccessibilityNodeInfoCompat.wrap(like), focused)
    assertTrue(HoverlessWindows.coversWindowSilently(first))
    assertFalse(HoverlessWindows.coversWindowSilently(AccessibilityNodeInfoCompat.wrap(like)))
  }

  @Test
  fun windowFirstItemThatIsRead_staysTheFirstItem() {
    val (_, like, _) = tikTokPage()
    val strategy =
      io.github.aaron_gh.sandfly.utils.traversal.OrderedTraversalStrategy(
        AccessibilityNodeInfoCompat.wrap(root)
      )
    val likeCompat = AccessibilityNodeInfoCompat.wrap(like)
    assertEquals(
      likeCompat,
      HoverlessWindows.firstSpokenItemAfterSilentCover(
        likeCompat,
        strategy,
        io.github.aaron_gh.sandfly.utils.Filter.node { true },
      ),
    )
  }

  /**
   * TikTok's video page opened from a profile: a clickable frame as large as the window holds the
   * feed's page and a comment bar at the bottom, whose "Add comment..." field can't be focused and
   * lies inside the bar's clickable item. Returns the outer frame, the page's Like button and its
   * "Video" view, and the comment bar's item.
   */
  private fun profileVideoPage(withBarItem: Boolean = true): List<AccessibilityNodeInfo> {
    val outer = clickable(node(SCREEN))
    shadowOf(root).addChild(outer)
    val page = node(Rect(0, 0, 1080, 2280))
    outer.addChild(page)
    val (_, like, video) = tikTokPage(page)
    val bar = node(Rect(0, 2290, 1080, 2400))
    outer.addChild(bar)
    val barItem = clickable(node(Rect(40, 2290, 1040, 2400)))
    if (withBarItem) {
      bar.addChild(barItem)
    }
    bar.addChild(
      node(Rect(80, 2300, 700, 2390)).apply {
        className = "android.widget.EditText"
        text = "Add comment..."
      }
    )
    return listOf(outer, like, video, barItem)
  }

  @Test
  fun coverThatReadsOnlyTheCommentFieldUnderTheCommentBar_isASilentCover() {
    val (outer, _, _, _) = profileVideoPage()
    val outerCompat = AccessibilityNodeInfoCompat.wrap(outer)
    assertTrue(HoverlessWindows.speaksOnlyTextOfOtherItems(outerCompat, SCREEN))
    assertTrue(HoverlessWindows.coversWindowSilently(outerCompat))
  }

  @Test
  fun coverThatReadsOnlyTheCommentField_focusesTheVideoOrButtonUnderTheFinger() {
    val (outer, like, video, _) = profileVideoPage()
    HoverlessWindows.onTouchExplorationRequested(400f, 600f)
    assertEquals(AccessibilityNodeInfoCompat.wrap(video), coverItemFor(outer))
    HoverlessWindows.onTouchExplorationRequested(980f, 1390f)
    assertEquals(AccessibilityNodeInfoCompat.wrap(like), coverItemFor(outer))
  }

  @Test
  fun coverThatReadsOnlyTheCommentField_firstFocusGoesToAnItemRead() {
    val (outer, like, _, _) = profileVideoPage()
    val strategy =
      io.github.aaron_gh.sandfly.utils.traversal.OrderedTraversalStrategy(
        AccessibilityNodeInfoCompat.wrap(root)
      )
    val filter =
      io.github.aaron_gh.sandfly.utils.Filter.node {
        io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils.shouldFocusNode(it)
      }
    val outerCompat = AccessibilityNodeInfoCompat.wrap(outer)
    val focused = HoverlessWindows.firstSpokenItemAfterSilentCover(outerCompat, strategy, filter)
    assertEquals(AccessibilityNodeInfoCompat.wrap(like), focused)
  }

  /** A clickable container as large as the window, with no label, holding [children]. */
  private fun containerOver(vararg children: AccessibilityNodeInfo): AccessibilityNodeInfo {
    val outer = clickable(node(SCREEN))
    shadowOf(root).addChild(outer)
    children.forEach { outer.addChild(it) }
    return outer
  }

  @Test
  fun captionDrawnOverAPhoto_isTheContainersOwn() {
    val photo = clickable(node(Rect(0, 200, 1080, 1200))).apply { contentDescription = "Photo" }
    val caption = node(Rect(40, 1000, 1040, 1100)).apply { text = "Sunset at the beach" }
    val outer = containerOver(photo, caption)
    val outerCompat = AccessibilityNodeInfoCompat.wrap(outer)
    assertFalse(HoverlessWindows.speaksOnlyTextOfOtherItems(outerCompat, SCREEN))
    assertFalse(HoverlessWindows.coversWindowSilently(outerCompat))
    HoverlessWindows.onTouchExplorationRequested(500f, 1050f)
    assertNull(coverItemFor(outer))
  }

  @Test
  fun authorAndCaptionOverTheTapZonesOfAStory_areTheContainersOwn() {
    val previous =
      clickable(node(Rect(0, 0, 300, 2400))).apply { contentDescription = "Previous story" }
    val next = clickable(node(Rect(300, 0, 1080, 2400))).apply { contentDescription = "Next story" }
    val author = node(Rect(40, 100, 600, 180)).apply { text = "Author" }
    val caption = node(Rect(40, 2000, 1040, 2200)).apply { text = "A day at the lake" }
    val outer = containerOver(previous, next, author, caption)
    val outerCompat = AccessibilityNodeInfoCompat.wrap(outer)
    assertFalse(HoverlessWindows.speaksOnlyTextOfOtherItems(outerCompat, SCREEN))
    assertFalse(HoverlessWindows.coversWindowSilently(outerCompat))
    HoverlessWindows.onTouchExplorationRequested(500f, 2100f)
    assertNull(coverItemFor(outer))
  }

  @Test
  fun textUnderAnItemWhoseLabelHoldsIt_isReadByTheItem() {
    val share = clickable(node(Rect(880, 1500, 1080, 1700))).apply { contentDescription = "Share 12" }
    val count = node(Rect(900, 1620, 1060, 1690)).apply { text = "12" }
    val outer = containerOver(share, count)
    assertTrue(
      HoverlessWindows.speaksOnlyTextOfOtherItems(AccessibilityNodeInfoCompat.wrap(outer), SCREEN)
    )
  }

  @Test
  fun textUnderAnItemThatDoesNotReadIt_isTheContainersOwn() {
    val share = clickable(node(Rect(880, 1500, 1080, 1700))).apply { contentDescription = "Share" }
    val count = node(Rect(900, 1620, 1060, 1690)).apply { text = "12" }
    val outer = containerOver(share, count)
    assertFalse(
      HoverlessWindows.speaksOnlyTextOfOtherItems(AccessibilityNodeInfoCompat.wrap(outer), SCREEN)
    )
  }

  @Test
  fun fieldThatCanBeFocused_isAnItemOfItsOwn_andTheContainerReadsNothingElse() {
    val (outer, _, _, _) = profileVideoPage(withBarItem = false)
    val field = outer.getChild(1).getChild(0).apply { isFocusable = true }
    assertTrue(field.className == "android.widget.EditText")
    assertFalse(
      HoverlessWindows.speaksOnlyTextOfOtherItems(AccessibilityNodeInfoCompat.wrap(outer), SCREEN)
    )
  }

  @Test
  fun invisibleItemOverTheText_doesNotReadIt() {
    val (outer, _, _, barItem) = profileVideoPage()
    barItem.isVisibleToUser = false
    assertFalse(
      HoverlessWindows.speaksOnlyTextOfOtherItems(AccessibilityNodeInfoCompat.wrap(outer), SCREEN)
    )
  }

  @Test
  fun invisibleTextUnderTheContainer_isNotRead() {
    val (outer, _, _, _) = profileVideoPage()
    outer.addChild(node(Rect(40, 300, 1040, 400)).apply {
      text = "Hidden caption"
      isVisibleToUser = false
    })
    assertTrue(
      HoverlessWindows.speaksOnlyTextOfOtherItems(AccessibilityNodeInfoCompat.wrap(outer), SCREEN)
    )
  }

  @Test
  fun checkStateTheContainerReads_isItsOwn() {
    val (outer, _, _, _) = profileVideoPage()
    outer.addChild(node(Rect(40, 300, 140, 400)).apply {
      isCheckable = true
      isChecked = true
    })
    assertFalse(
      HoverlessWindows.speaksOnlyTextOfOtherItems(AccessibilityNodeInfoCompat.wrap(outer), SCREEN)
    )
  }

  @Test
  fun stateDescriptionTheContainerReads_isItsOwn() {
    val (outer, _, _, _) = profileVideoPage()
    outer.addChild(node(Rect(40, 300, 140, 400)).apply { stateDescription = "Playing" })
    assertFalse(
      HoverlessWindows.speaksOnlyTextOfOtherItems(AccessibilityNodeInfoCompat.wrap(outer), SCREEN)
    )
  }

  @Test
  fun coverWithTextNotShownByAnotherItem_isNoSilentCover() {
    val (outer, _, _, _) = profileVideoPage(withBarItem = false)
    val outerCompat = AccessibilityNodeInfoCompat.wrap(outer)
    assertFalse(HoverlessWindows.speaksOnlyTextOfOtherItems(outerCompat, SCREEN))
    assertFalse(HoverlessWindows.coversWindowSilently(outerCompat))
    HoverlessWindows.onTouchExplorationRequested(400f, 600f)
    assertNull(coverItemFor(outer))
  }

  @Test
  fun textUnderAnItemAsLargeAsTheWindow_isTheCoversOwn() {
    val outer = clickable(node(SCREEN))
    shadowOf(root).addChild(outer)
    val video = clickable(node(SCREEN)).apply { contentDescription = "Video" }
    outer.addChild(video)
    outer.addChild(node(Rect(80, 1000, 700, 1100)).apply { text = "Caption" })
    assertFalse(
      HoverlessWindows.speaksOnlyTextOfOtherItems(AccessibilityNodeInfoCompat.wrap(outer), SCREEN)
    )
  }

  @Test
  fun coverWithALabel_isNoCoverThatReadsOthersText() {
    val (outer, _, _, _) = profileVideoPage()
    outer.contentDescription = "Post"
    assertFalse(
      HoverlessWindows.speaksOnlyTextOfOtherItems(AccessibilityNodeInfoCompat.wrap(outer), SCREEN)
    )
  }

  @Test
  fun drawingOrder_decidesOverTheOrderOfChildren() {
    val (frame, like, _) = tikTokPage()
    val framePath = listOf(frame, frame.parent, root).map { AccessibilityNodeInfoCompat.wrap(it) }
    val likeCompat = AccessibilityNodeInfoCompat.wrap(like)
    // Listed after the frame, the buttons are drawn over it.
    assertFalse(HoverlessWindows.isDrawnUnder(likeCompat, framePath))
    // Drawn first, though listed after the frame, the buttons are under it.
    frame.drawingOrder = 2
    like.parent.drawingOrder = 1
    assertTrue(HoverlessWindows.isDrawnUnder(likeCompat, framePath))
  }

  @Test
  fun mostOfTheWindowIsThreeQuartersOfItsArea() {
    assertTrue(HoverlessWindows.coversMostOf(Rect(0, 0, 1080, 1800), SCREEN))
    assertFalse(HoverlessWindows.coversMostOf(Rect(0, 0, 1080, 1700), SCREEN))
    assertFalse(HoverlessWindows.coversMostOf(Rect(0, 0, 1080, 2400), Rect()))
  }

  private companion object {
    const val APP_ID = 3
    val SCREEN = Rect(0, 0, 1080, 2400)
  }
}
