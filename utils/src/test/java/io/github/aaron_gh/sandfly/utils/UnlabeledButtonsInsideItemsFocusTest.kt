/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class UnlabeledButtonsInsideItemsFocusTest {
  @After fun tearDown() = AccessibilityNodeInfoUtils.setFocusUnlabeledButtonsInsideItems(false)

  // Each node gets a view of its own, so that nodes don't compare equal to each other.
  private fun node(className: String = "android.view.View") = AccessibilityNodeInfo.obtain().apply {
    setSource(View(RuntimeEnvironment.getApplication()))
    this.className = className
    packageName = "example.app"
    isVisibleToUser = true
    isImportantForAccessibility = true
    setBoundsInScreen(Rect(100, 100, 200, 200))
  }

  private fun image() = node("android.widget.ImageView")

  private fun AccessibilityNodeInfo.holding(vararg children: AccessibilityNodeInfo) = apply {
    children.forEach { shadowOf(this).addChild(it) }
  }

  private fun clickable(vararg children: AccessibilityNodeInfo) =
    node().holding(*children).apply {
      isClickable = true
      isFocusable = true
      addAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

  private fun accepts(node: AccessibilityNodeInfo) =
    AccessibilityNodeInfoUtils.shouldFocusNode(AccessibilityNodeInfoCompat.wrap(node))

  private fun isUnlabeledButton(node: AccessibilityNodeInfo) =
    AccessibilityNodeInfoUtils.isUnlabeledButtonInsideItem(AccessibilityNodeInfoCompat.wrap(node))

  private fun hoverTarget(touched: AccessibilityNodeInfo) =
    AccessibilityNodeInfoUtils.findFocusFromHover(AccessibilityNodeInfoCompat.wrap(touched))

  /** The temperature control of report 916: "24 / ℃" with unlabeled minus and plus buttons. */
  private class Temperature(
    val item: AccessibilityNodeInfo,
    val down: AccessibilityNodeInfo,
    val downImage: AccessibilityNodeInfo,
    val up: AccessibilityNodeInfo,
  )

  private fun temperature(): Temperature {
    val downImage = image()
    val down = clickable(downImage)
    val up = clickable(image())
    val item = clickable(down, up).apply { contentDescription = "24 / ℃" }
    return Temperature(item, down, downImage, up)
  }

  @Test fun offTheButtonsInsideTheItemAreSkipped() {
    val t = temperature()
    assertTrue(accepts(t.item))
    assertFalse(accepts(t.down))
    assertFalse(accepts(t.up))
    assertFalse(isUnlabeledButton(t.down))
    assertEquals(AccessibilityNodeInfoCompat.wrap(t.item), hoverTarget(t.downImage))
  }

  @Test fun onTheItemAndEachButtonTakeFocus() {
    AccessibilityNodeInfoUtils.setFocusUnlabeledButtonsInsideItems(true)
    val t = temperature()
    assertTrue(accepts(t.item))
    assertTrue(accepts(t.down))
    assertTrue(accepts(t.up))
    assertFalse(accepts(t.downImage))
    assertTrue(isUnlabeledButton(t.down))
  }

  @Test fun onTouchLandsOnTheButtonRatherThanTheItem() {
    AccessibilityNodeInfoUtils.setFocusUnlabeledButtonsInsideItems(true)
    val t = temperature()
    assertEquals(AccessibilityNodeInfoCompat.wrap(t.down), hoverTarget(t.downImage))
  }

  @Test fun labeledButtonsInsideAnItemTakeFocusWithTheSettingOff() {
    val button = clickable(image()).apply { contentDescription = "Lower temperature" }
    val item = clickable(button).apply { contentDescription = "24 / ℃" }
    assertTrue(accepts(item))
    assertTrue(accepts(button))
    assertFalse(isUnlabeledButton(button))
  }

  @Test fun onALongClickableButtonTakesFocus() {
    AccessibilityNodeInfoUtils.setFocusUnlabeledButtonsInsideItems(true)
    val button = node().holding(image()).apply {
      isLongClickable = true
      addAction(AccessibilityNodeInfo.ACTION_LONG_CLICK)
    }
    clickable(button).apply { contentDescription = "Fan" }
    assertTrue(accepts(button))
  }

  @Test fun onAButtonInsideALongClickableItemTakesFocus() {
    AccessibilityNodeInfoUtils.setFocusUnlabeledButtonsInsideItems(true)
    val button = clickable(image())
    node().holding(button).apply {
      isLongClickable = true
      addAction(AccessibilityNodeInfo.ACTION_LONG_CLICK)
      contentDescription = "Fan"
    }
    assertTrue(accepts(button))
  }

  @Test fun onAButtonNotInsideAnItemIsStillSkipped() {
    AccessibilityNodeInfoUtils.setFocusUnlabeledButtonsInsideItems(true)
    val button = clickable(image())
    node().holding(button)
    assertFalse(accepts(button))
    assertFalse(isUnlabeledButton(button))
  }

  @Test fun onAnImageInsideNestedLayoutsStillMakesAButton() {
    AccessibilityNodeInfoUtils.setFocusUnlabeledButtonsInsideItems(true)
    val button = clickable(node("android.widget.FrameLayout").holding(image()))
    clickable(button).apply { contentDescription = "24 / ℃" }
    assertTrue(accepts(button))
  }

  @Test fun onAContainerAroundAnotherButtonIsStillSkipped() {
    AccessibilityNodeInfoUtils.setFocusUnlabeledButtonsInsideItems(true)
    val inner = clickable(image())
    val container = clickable(inner)
    clickable(container).apply { contentDescription = "24 / ℃" }
    assertFalse(accepts(container))
    assertTrue(accepts(inner))
  }

  @Test fun onAContainerAroundAFocusableViewIsStillSkipped() {
    AccessibilityNodeInfoUtils.setFocusUnlabeledButtonsInsideItems(true)
    val container = clickable(node().apply { isFocusable = true })
    clickable(container).apply { contentDescription = "24 / ℃" }
    assertFalse(isUnlabeledButton(container))
  }

  @Test fun onAScrollingChildIsNotADrawing() {
    AccessibilityNodeInfoUtils.setFocusUnlabeledButtonsInsideItems(true)
    val button = clickable(node().apply { isScrollable = true })
    clickable(button).apply { contentDescription = "24 / ℃" }
    assertFalse(accepts(button))
  }

  @Test fun onAButtonWithTextInsideIsReadByItsTextNotAsUnlabeled() {
    AccessibilityNodeInfoUtils.setFocusUnlabeledButtonsInsideItems(true)
    val button = clickable(node("android.widget.TextView").apply { text = "+" })
    clickable(button).apply { contentDescription = "24 / ℃" }
    assertTrue(accepts(button))
    assertFalse(isUnlabeledButton(button))
  }

  @Test fun onAnInvisibleButtonIsStillSkipped() {
    AccessibilityNodeInfoUtils.setFocusUnlabeledButtonsInsideItems(true)
    val button = clickable(image()).apply { isVisibleToUser = false }
    clickable(button).apply { contentDescription = "24 / ℃" }
    assertFalse(accepts(button))
  }

  @Test fun anUnlabeledLeafButtonIsLeftToTheExistingRule() {
    AccessibilityNodeInfoUtils.setFocusUnlabeledButtonsInsideItems(true)
    val button = clickable()
    clickable(button).apply { contentDescription = "24 / ℃" }
    assertTrue(accepts(button))
    assertFalse(isUnlabeledButton(button))
  }
}
