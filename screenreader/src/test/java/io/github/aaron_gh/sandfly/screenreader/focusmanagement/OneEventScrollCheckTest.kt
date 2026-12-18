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

package io.github.aaron_gh.sandfly.screenreader.focusmanagement

import android.os.SystemClock
import android.util.Pair
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.NavigationAction
import io.github.aaron_gh.sandfly.utils.Filter
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import java.util.ArrayDeque
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_FORWARD
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

/**
 * The scroll events of a page scroll of a list known to scroll in one event are counted until a
 * navigation starts, or the list is scrolled to show an item, after the page has had no event for
 * 150 ms: a second one before then takes the list off those lists, and those that come after, such
 * as of showing the item a swipe focuses whole, don't. Sooner, the next scroll's start checks the
 * page.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class OneEventScrollCheckTest {
  private lateinit var processor: FocusProcessorForLogicalNavigation
  private val focused =
    AccessibilityNodeInfoCompat(AccessibilityNodeInfo.obtain()).apply { isVisibleToUser = true }
  private val list =
    AccessibilityNodeInfoCompat(
      AccessibilityNodeInfo.obtain().apply {
        ReflectionHelpers.setField(this, "mSourceNodeId", 4242L)
        ReflectionHelpers.setField(this, "mWindowId", 42)
      }
    )

  @Before
  fun setUp() {
    val service = Robolectric.buildService(SandFlyService::class.java).get()
    FormFactorUtils.initialize(service)
    val monitor =
      object : AccessibilityFocusMonitor(service, null, null) {
        override fun getAccessibilityFocus(
          useInputFocusIfEmpty: Boolean,
          requireEditable: Boolean,
          isCurrent: Filter<AccessibilityNodeInfoCompat>?,
        ): AccessibilityNodeInfoCompat = focused
      }
    processor =
      FocusProcessorForLogicalNavigation(
          service,
          null,
          monitor,
          null,
          null,
          Compositor.TextComposer { _, _, _ -> null },
          null,
        )
        .apply { setPipeline(Pipeline.FeedbackReturner { true }) }
    // Two page scrolls of one event each have taught that the list scrolls in one event.
    FocusProcessorForLogicalNavigation.learnOneEventList(list, 1, 150)
    FocusProcessorForLogicalNavigation.learnOneEventList(list, 1, 150)
    assertTrue(FocusProcessorForLogicalNavigation.isOneEventList(list))
    // A swipe scrolled the list a page, and the page sent its event.
    ReflectionHelpers.setField(processor, "scrollOfOneEventList", true)
    ReflectionHelpers.setField(processor, "oneEventScrollList", list)
    ReflectionHelpers.setField(processor, "scrollStartEventCount", scrollEventCount())
    addScrollEvents(1)
    quietFor(200)
  }

  @After
  fun tearDown() {
    ReflectionHelpers.getStaticField<MutableMap<AccessibilityNodeInfoCompat, Int>>(
        FocusProcessorForLogicalNavigation::class.java,
        "oneEventLists",
      )
      .remove(list)
  }

  private fun scrollEventCount(): Int = FocusProcessorForLogicalNavigation.scrollEventCount()

  private fun addScrollEvents(count: Int) =
    ReflectionHelpers.setStaticField(
      FocusProcessorForLogicalNavigation::class.java,
      "scrollEventCount",
      scrollEventCount() + count,
    )

  private fun quietFor(ms: Long) =
    ReflectionHelpers.setStaticField(
      FocusProcessorForLogicalNavigation::class.java,
      "lastScrollEventUptime",
      SystemClock.uptimeMillis() - ms,
    )

  // As the next page scroll starts.
  private fun nextPageStarts() =
    ReflectionHelpers.callInstanceMethod<Any>(processor, "checkOneEventScroll")

  private fun swipe() =
    processor.onNavigationAction(forward(), EVENT_ID_UNTRACKED)

  private fun forward() =
    NavigationAction.Builder()
      .setAction(NavigationAction.DIRECTIONAL_NAVIGATION)
      .setDirection(SEARCH_FOCUS_FORWARD)
      .setTarget(NavigationTarget.TARGET_DEFAULT)
      .build()

  @Test
  fun eventsOfTheNextNavigationAreNotThePages() {
    swipe()
    // The swipe's item is shown whole, which scrolls the list a little.
    addScrollEvents(2)
    nextPageStarts()
    assertTrue(FocusProcessorForLogicalNavigation.isOneEventList(list))
  }

  @Test
  fun aSwipeThatWaitedForTheListEndsTheCheckToo() {
    // Nothing scrolls for navigation now, so the waiting swipe runs at once.
    ReflectionHelpers.setField(processor, "lastAutoScrollUptime", Long.MIN_VALUE / 2)
    ReflectionHelpers.setField(processor, "coveredRevealSerial", -1)
    ReflectionHelpers.setField(processor, "pendingScrollSearchSerial", -1)
    val waiting =
      ReflectionHelpers.getField<ArrayDeque<Pair<NavigationAction, EventId>>>(
        processor,
        "deferredNavigations",
      )
    waiting.add(Pair(forward(), EVENT_ID_UNTRACKED))
    ReflectionHelpers.callInstanceMethod<Any>(processor, "runDeferredNavigations")
    assertTrue(waiting.isEmpty())
    addScrollEvents(2)
    nextPageStarts()
    assertTrue(FocusProcessorForLogicalNavigation.isOneEventList(list))
  }

  @Test
  fun showingTheFocusedItemWholeAfterThePageIsNotThePages() {
    ReflectionHelpers.callInstanceMethod<Any>(
      processor,
      "ensureOnScreenInternal",
      ClassParameter.from(AccessibilityNodeInfoCompat::class.java, list),
      ClassParameter.from(AccessibilityNodeInfoCompat::class.java, focused),
      ClassParameter.from(EventId::class.java, null),
    )
    addScrollEvents(1)
    nextPageStarts()
    assertTrue(FocusProcessorForLogicalNavigation.isOneEventList(list))
  }

  @Test
  fun aSwipeBeforeTheListIsQuietLeavesTheCheckToTheNextPage() {
    quietFor(50)
    swipe()
    // A late event of an animated list's page.
    addScrollEvents(1)
    nextPageStarts()
    assertFalse(FocusProcessorForLogicalNavigation.isOneEventList(list))
  }

  @Test
  fun aSecondEventOfThePageStillTakesTheListOff() {
    // A late event of an animated list, before the next swipe.
    addScrollEvents(1)
    swipe()
    assertFalse(FocusProcessorForLogicalNavigation.isOneEventList(list))
  }
}
