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

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.compositor.Compositor
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.action.NavigationAction
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.Filter
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.Role
import io.github.aaron_gh.sandfly.utils.traversal.OrderedTraversalStrategy
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_BACKWARD
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategy.SEARCH_FOCUS_FORWARD
import io.github.aaron_gh.sandfly.utils.traversal.TraversalStrategyUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

/**
 * Report 1087, Telegram > Settings > Energy saving: swipes passed the Energy saving mode slider,
 * the first item of the list. Telegram's PowerSaverSlider is a FrameLayout that its
 * SeekBarAccessibilityDelegate gives the class android.widget.SeekBar and scroll backward or
 * forward, with no text, no state and no range. It isn't focusable or clickable, and its two
 * children, the header and the values, hide their texts. It sets its content description, "Energy
 * saving mode, Always on", only when it fills in an accessibility event, as when it is touched, so
 * the swipes before that found nothing to speak in it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TelegramEnergySliderTest {
  private lateinit var processor: FocusProcessorForLogicalNavigation
  private val feedback = ArrayList<Feedback>()
  private var nextId = 1L
  private var focusedNode: AccessibilityNodeInfoCompat? = null

  private inner class Node(className: String, bounds: Rect, vararg actions: AccessibilityAction) :
    AccessibilityNodeInfoCompat(info(className, bounds, actions)) {
    var parentNode: Node? = null
    val children = mutableListOf<Node>()

    override fun getParent(): AccessibilityNodeInfoCompat? = parentNode

    override fun refresh(): Boolean = true

    override fun getChildCount(): Int = children.size

    override fun getChild(index: Int): AccessibilityNodeInfoCompat? = children[index]

    fun add(vararg nodes: Node): Node {
      nodes.forEach {
        it.parentNode = this
        children.add(it)
      }
      return this
    }
  }

  private fun info(className: String, bounds: Rect, actions: Array<out AccessibilityAction>) =
    AccessibilityNodeInfo.obtain().apply {
      ReflectionHelpers.setField(this, "mSourceNodeId", nextId++)
      this.className = className
      packageName = "org.telegram.messenger"
      isVisibleToUser = true
      isEnabled = true
      setBoundsInScreen(bounds)
      actions.forEach { addAction(it) }
      isScrollable =
        actions.any {
          it.id == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD ||
            it.id == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
        }
    }

  private val screen = Rect(0, 0, 1280, 2800)

  private fun text(text: String, bounds: Rect) =
    Node("android.widget.TextView", bounds).apply { this.text = text }

  private fun row(label: String, bounds: Rect) =
    Node("android.widget.FrameLayout", bounds, AccessibilityAction.ACTION_CLICK).apply {
      isClickable = true
      isFocusable = true
      contentDescription = label
    }

  private lateinit var root: Node
  private lateinit var back: Node
  private lateinit var title: Node
  private lateinit var slider: Node
  private lateinit var info: Node

  private fun buildTree() {
    back =
      Node("android.widget.ImageView", Rect(0, 100, 160, 260), AccessibilityAction.ACTION_CLICK).apply {
        isClickable = true
        isFocusable = true
        contentDescription = "Go back"
      }
    val actionBar =
      Node("android.widget.FrameLayout", Rect(0, 100, 1280, 300))
        .add(back, text("Energy saving", Rect(200, 140, 800, 220)).also { title = it })
    slider =
      Node(
          "android.widget.SeekBar",
          Rect(39, 347, 1241, 711),
          AccessibilityAction.ACTION_SELECT,
          AccessibilityAction.ACTION_CLEAR_SELECTION,
          AccessibilityAction.ACTION_NEXT_AT_MOVEMENT_GRANULARITY,
          AccessibilityAction.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY,
          AccessibilityAction.ACTION_SCROLL_BACKWARD,
          AccessibilityAction.ACTION_SET_SELECTION,
          AccessibilityAction.ACTION_SHOW_ON_SCREEN,
        )
        .add(
          Node("android.widget.LinearLayout", Rect(102, 398, 1178, 460)),
          Node("android.widget.FrameLayout", Rect(102, 503, 1178, 560)),
        )
    info = text("Telegram turns off battery-heavy features at this level.", Rect(0, 711, 1280, 900))
    val list =
      Node(
          "androidx.recyclerview.widget.RecyclerView",
          Rect(0, 300, 1280, 2800),
          AccessibilityAction.ACTION_SCROLL_FORWARD,
        )
        .add(
          slider,
          info,
          row("Animated stickers", Rect(0, 900, 1280, 1100)),
          row("Animated emoji", Rect(0, 1100, 1280, 1300)),
        )
    root =
      Node("android.widget.FrameLayout", screen)
        .add(actionBar, Node("android.widget.FrameLayout", Rect(0, 300, 1280, 2800)).add(list))
  }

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
        ): AccessibilityNodeInfoCompat? = focusedNode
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
        .apply {
          setPipeline(
            Pipeline.FeedbackReturner {
              feedback.add(it)
              true
            }
          )
        }
    buildTree()
  }

  private fun action(direction: Int) =
    NavigationAction.Builder()
      .setAction(NavigationAction.DIRECTIONAL_NAVIGATION)
      .setDirection(direction)
      .setTarget(NavigationTarget.TARGET_DEFAULT)
      .setShouldScroll(true)
      .build()

  private fun focusFeedback(): List<Feedback.Focus> =
    feedback.flatMap { it.failovers() }.mapNotNull { it.focus() }

  @Test
  fun anAdjustableSliderWithNothingToSpeakTakesFocus() {
    assertEquals(Role.ROLE_SEEK_CONTROL, Role.getRole(slider))
    assertTrue(AccessibilityNodeInfoUtils.shouldFocusNode(slider))
  }

  @Test
  fun aSliderThatCannotBeAdjustedAndHasNothingToSpeakTakesNoFocus() {
    slider.removeAction(AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_SCROLL_BACKWARD)
    assertFalse(AccessibilityNodeInfoUtils.shouldFocusNode(slider))
  }

  @Test
  fun theSliderComesAfterTheTitleAndBeforeTheText() {
    val strategy = OrderedTraversalStrategy(root)
    val filter =
      NavigationTarget.createNodeFilter(NavigationTarget.TARGET_DEFAULT, strategy.speakingNodesCache)
    assertEquals(slider, TraversalStrategyUtils.searchFocus(strategy, title, SEARCH_FOCUS_FORWARD, filter))
    assertEquals(slider, TraversalStrategyUtils.searchFocus(strategy, info, SEARCH_FOCUS_BACKWARD, filter))
  }

  @Test
  fun aSwipeFromTheTitleFocusesTheSlider() {
    focusedNode = title
    processor.onNavigationAction(action(SEARCH_FOCUS_FORWARD), EVENT_ID_UNTRACKED)
    assertEquals(slider, focusFeedback().last().target())
  }

  @Test
  fun aSwipeBackFromTheTextFocusesTheSlider() {
    focusedNode = info
    processor.onNavigationAction(action(SEARCH_FOCUS_BACKWARD), EVENT_ID_UNTRACKED)
    assertEquals(slider, focusFeedback().last().target())
  }
}
