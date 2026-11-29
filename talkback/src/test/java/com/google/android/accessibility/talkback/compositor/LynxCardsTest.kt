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

package com.google.android.accessibility.talkback.compositor

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.accessibility.talkback.TalkBackService
import com.google.android.accessibility.utils.AccessibilityNodeInfoUtils
import com.google.android.accessibility.utils.LynxCards
import com.google.android.accessibility.utils.monitor.CollectionState
import com.google.android.accessibility.utils.monitor.InputModeTracker
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * The flash sale cards of TikTok Shop, issue #302: a card with its texts as siblings. Android 12,
 * since Robolectric doesn't read children with a prefetch, which is used on Android 13 and later.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [32])
class LynxCardsTest {
  private lateinit var globalVariables: GlobalVariables

  @Before
  fun setUp() {
    LynxCards.clear()
    val service = Robolectric.buildService(TalkBackService::class.java).get()
    globalVariables = GlobalVariables(service, InputModeTracker(), CollectionState(), null)
  }

  @After
  fun tearDown() {
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(false)
    LynxCards.clear()
  }

  // Each node gets a view of its own, so that nodes don't compare equal to each other.
  private fun node(className: String, bounds: Rect, label: String? = null) =
    AccessibilityNodeInfo.obtain().apply {
      setSource(View(RuntimeEnvironment.getApplication()))
      this.className = className
      packageName = "com.ss.android.ugc.trill"
      isVisibleToUser = true
      isImportantForAccessibility = true
      setBoundsInScreen(bounds)
      text = label
    }

  private fun card(bounds: Rect, className: String = CARD) =
    node(className, bounds).apply {
      isClickable = true
      addAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

  private fun text(label: String, bounds: Rect, className: String = TEXT) =
    node(className, bounds, label)

  private fun parent(vararg children: AccessibilityNodeInfo) =
    node(CONTAINER, Rect(0, 0, 1000, 2000)).apply {
      children.forEach { shadowOf(this).addChild(it) }
    }

  private fun wrap(node: AccessibilityNodeInfo) = AccessibilityNodeInfoCompat.wrap(node)

  private fun focuses(node: AccessibilityNodeInfo) =
    AccessibilityNodeInfoUtils.shouldFocusNode(wrap(node))

  private fun spokenName(node: AccessibilityNodeInfo) =
    AccessibilityNodeFeedbackUtils.getNodeTextDescription(
        wrap(node),
        RuntimeEnvironment.getApplication(),
        globalVariables,
      )
      .toString()

  @Test
  fun cardIsNamedByTheTextsInsideIt() {
    val card = card(Rect(0, 0, 500, 700))
    val price = text("Rp27.000", Rect(20, 500, 300, 560))
    val discount = text("97%", Rect(320, 500, 480, 560))
    val name = text("JAMAY", Rect(20, 600, 480, 680))
    val next = card(Rect(500, 0, 1000, 700))
    val nextPrice = text("Rp15.000", Rect(520, 500, 800, 560))
    parent(card, price, discount, name, next, nextPrice)

    assertEquals("Rp27.000, 97%, JAMAY", spokenName(card))
    assertEquals("Rp27.000, 97%, JAMAY", AccessibilityNodeInfoUtils.getNodeText(wrap(card)).toString())
    assertEquals("Rp15.000", spokenName(next))
    assertTrue(AccessibilityNodeInfoUtils.isSpeakingNode(wrap(card), null))
  }

  @Test
  fun textsOfACardAreNotFocusedAndTouchingOneFocusesTheCard() {
    val card = card(Rect(0, 0, 500, 700))
    val price = text("Rp27.000", Rect(20, 500, 300, 560))
    val name = text("JAMAY", Rect(20, 600, 480, 680))
    parent(card, price, name)

    assertTrue(focuses(card))
    assertFalse(focuses(price))
    assertFalse(focuses(name))
    assertEquals(wrap(card), AccessibilityNodeInfoUtils.findFocusFromHover(wrap(name)))
    assertEquals(wrap(card), AccessibilityNodeInfoUtils.findFocusFromHover(wrap(card)))
  }

  @Test
  fun textsOutsideTheCardOrBeforeItAreItemsOfTheirOwn() {
    val heading = text("Flash sale", Rect(20, 20, 300, 80))
    val card = card(Rect(0, 100, 500, 700))
    val price = text("Rp27.000", Rect(20, 500, 300, 560))
    val below = text("See all", Rect(20, 720, 300, 780))
    parent(heading, card, price, below)

    assertEquals("Rp27.000", spokenName(card))
    assertTrue(focuses(heading))
    assertTrue(focuses(below))
    assertFalse(focuses(price))
    assertEquals(wrap(below), AccessibilityNodeInfoUtils.findFocusFromHover(wrap(below)))
  }

  @Test
  fun aButtonOnTheCardKeepsItsFocus() {
    val card = card(Rect(0, 0, 500, 700))
    val price = text("Rp27.000", Rect(20, 500, 300, 560))
    val buy = text("Buy", Rect(320, 600, 480, 680)).apply {
      isClickable = true
      addAction(AccessibilityNodeInfo.ACTION_CLICK)
    }
    parent(card, price, buy)

    assertEquals("Rp27.000", spokenName(card))
    assertTrue(focuses(buy))
  }

  @Test
  fun onlyViewsCloseAfterTheCardAreChecked() {
    val card = card(Rect(0, 0, 500, 700))
    val others = Array(LynxCards.MAX_SIBLINGS) { text("Elsewhere $it", Rect(600, 0, 900, 50)) }
    val late = text("Late", Rect(20, 500, 300, 560))
    parent(card, *others, late)

    assertNull(LynxCards.label(wrap(card)))
    assertTrue(focuses(late))
  }

  @Test
  fun otherAppsAreUnchanged() {
    val card = card(Rect(0, 0, 500, 700), className = "android.view.ViewGroup")
    val price = text("Rp27.000", Rect(20, 500, 300, 560), className = "android.widget.TextView")
    parent(card, price)

    assertNull(LynxCards.label(wrap(card)))
    assertEquals("", spokenName(card))
    assertTrue(focuses(price))
  }

  @Test
  fun aCardWithItsOwnDescriptionKeepsIt() {
    val card = card(Rect(0, 0, 500, 700)).apply { contentDescription = "Product" }
    val price = text("Rp27.000", Rect(20, 500, 300, 560))
    parent(card, price)

    assertEquals("Product", spokenName(card))
    assertTrue(focuses(price))
  }

  @Test
  fun withTextInsideItemsSeparateTheCardsAreAsLynxHasThem() {
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(true)
    val card = card(Rect(0, 0, 500, 700))
    val price = text("Rp27.000", Rect(20, 500, 300, 560))
    parent(card, price)

    assertNull(LynxCards.label(wrap(card)))
    assertTrue(focuses(price))
  }

  @Test
  fun cardsReadAreForgottenOnClear() {
    val card = card(Rect(0, 0, 500, 700))
    val price = text("Rp27.000", Rect(20, 500, 300, 560))
    val parent = parent(card, price)
    assertEquals("Rp27.000", spokenName(card))

    shadowOf(parent).addChild(text("97%", Rect(320, 500, 480, 560)))
    assertEquals("Rp27.000", spokenName(card))
    LynxCards.clear()
    assertEquals("Rp27.000, 97%", spokenName(card))
  }

  private companion object {
    const val CARD = "com.lynx.tasm.behavior.ui.LynxFlattenUI"
    const val TEXT = "com.lynx.tasm.behavior.ui.text.FlattenUIText"
    const val CONTAINER = "com.lynx.tasm.behavior.ui.view.UIView"
  }
}
