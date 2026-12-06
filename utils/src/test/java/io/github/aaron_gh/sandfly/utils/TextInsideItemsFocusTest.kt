/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction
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
class TextInsideItemsFocusTest {
  @After fun tearDown() = AccessibilityNodeInfoUtils.setFocusTextInsideItems(false)

  // Each node gets a view of its own, so that nodes don't compare equal to each other.
  private fun node(label: String? = null) = AccessibilityNodeInfo.obtain().apply {
    setSource(View(RuntimeEnvironment.getApplication()))
    className = "android.widget.TextView"
    packageName = "example.app"
    isVisibleToUser = true
    isImportantForAccessibility = true
    setBoundsInScreen(Rect(100, 100, 200, 200))
    text = label
  }

  private fun group(vararg children: AccessibilityNodeInfo) = node().apply {
    className = "android.widget.LinearLayout"
    children.forEach { shadowOf(this).addChild(it) }
  }

  private fun row(vararg children: AccessibilityNodeInfo) = group(*children).apply {
    isClickable = true
    isFocusable = true
    addAction(AccessibilityNodeInfo.ACTION_CLICK)
  }

  private fun accepts(node: AccessibilityNodeInfo) =
    AccessibilityNodeInfoUtils.shouldFocusNode(AccessibilityNodeInfoCompat.wrap(node))

  private fun hoverTarget(touched: AccessibilityNodeInfo) =
    AccessibilityNodeInfoUtils.findFocusFromHover(AccessibilityNodeInfoCompat.wrap(touched))

  @Test fun offTheRowIsOneItem() {
    val title = node("Battery")
    val summary = node("Last charged 2 hours ago")
    val item = row(title, summary)
    assertTrue(accepts(item))
    assertFalse(accepts(title))
    assertFalse(accepts(summary))
    assertEquals(AccessibilityNodeInfoCompat.wrap(item), hoverTarget(summary))
  }

  @Test fun onEachTextIsAnItemAndTheRowIsNot() {
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(true)
    val title = node("Battery")
    val summary = node("Last charged 2 hours ago")
    val item = row(title, group(summary))
    assertFalse(accepts(item))
    assertTrue(accepts(title))
    assertTrue(accepts(summary))
    assertEquals(AccessibilityNodeInfoCompat.wrap(summary), hoverTarget(summary))
  }

  @Test fun onARowWithItsOwnLabelKeepsFocus() {
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(true)
    val summary = node("Last charged 2 hours ago")
    val item = row(node("Battery"), summary).apply { contentDescription = "Battery, 80 percent" }
    assertTrue(accepts(item))
    assertTrue(accepts(summary))
  }

  @Test fun onARowWithCustomActionsKeepsFocus() {
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(true)
    val item = row(node("Message")).apply { addAction(AccessibilityAction(0x7f0a0001, "Archive")) }
    assertTrue(accepts(item))
  }

  @Test fun onACheckableRowKeepsFocus() {
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(true)
    val item = row(node("Wi-Fi")).apply { isCheckable = true }
    assertTrue(accepts(item))
  }

  @Test fun onASelectedTabKeepsFocus() {
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(true)
    val tab = row(node("Chats")).apply { isSelected = true }
    assertTrue(accepts(tab))
  }

  @Test fun onAnItemWithARoleDescriptionKeepsFocus() {
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(true)
    val tab = row(node("Calls"))
    AccessibilityNodeInfoCompat.wrap(tab).roleDescription = "Tab"
    assertTrue(accepts(tab))
  }

  @Test fun onAHeadingItemKeepsFocus() {
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(true)
    val item = row(node("Network")).apply { isHeading = true }
    assertTrue(accepts(item))
  }

  @Suppress("DEPRECATION")
  @Test fun onASelectedCollectionItemKeepsFocus() {
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(true)
    val item =
      row(node("Inbox")).apply {
        collectionItemInfo =
          AccessibilityNodeInfo.CollectionItemInfo.obtain(0, 1, 0, 1, false, /* selected= */ true)
      }
    assertTrue(accepts(item))
  }

  @Test fun onTextPastTheNodeLimitLeavesTheRowAsOneItem() {
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(true)
    val wrappers =
      Array(AccessibilityNodeInfoUtils.MAX_TEXT_INSIDE_NODES) { node().apply { text = null } }
    val item = row(*wrappers, node("Battery"))
    assertTrue(accepts(item))
  }

  @Test fun onAStateInsideTheRowIsAnItem() {
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(true)
    val toggle = node().apply {
      className = "android.widget.Switch"
      isCheckable = true
      isChecked = true
    }
    val item = row(node("Wi-Fi"), toggle)
    assertFalse(accepts(item))
    assertTrue(accepts(toggle))
  }

  @Test fun onTextOfAButtonInsideTheRowBelongsToTheButton() {
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(true)
    val label = node("Details")
    val button = row(label)
    val item = row(button)
    assertFalse(accepts(item))
    assertFalse(accepts(button))
    assertTrue(accepts(label))
  }

  @Test fun onARowWithoutTextInsideIsUnchanged() {
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(true)
    val item = row(node().apply { contentDescription = null }).apply { contentDescription = "Play" }
    assertTrue(accepts(item))
  }

  @Test fun onAnInvisibleTextDoesNotTakeTheRowsPlace() {
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(true)
    val hidden = node("Hidden").apply { isVisibleToUser = false }
    val visible = node("Shown")
    val item = row(hidden, visible)
    assertFalse(accepts(hidden))
    assertTrue(accepts(visible))
    assertFalse(accepts(item))
  }

  private fun notInLabel() =
    AccessibilityNodeInfoUtils.setFocusTextInsideItems(
      AccessibilityNodeInfoUtils.FOCUS_TEXT_INSIDE_ITEMS_NOT_IN_LABEL
    )

  @Test fun notInLabelTextMissingFromTheItemsDescriptionIsAnItem() {
    notInLabel()
    val title = node("Kitchen")
    val status = node("Mopping, 12 minutes left")
    val item = row(title, group(status)).apply { contentDescription = "Kitchen" }
    assertTrue(accepts(item))
    assertFalse(accepts(title))
    assertTrue(accepts(status))
    assertEquals(AccessibilityNodeInfoCompat.wrap(status), hoverTarget(status))
    assertEquals(AccessibilityNodeInfoCompat.wrap(item), hoverTarget(title))
  }

  @Test fun notInLabelTextInTheDescriptionIgnoresCasePunctuationAndSpaces() {
    notInLabel()
    val name = node("living-room  CARPET")
    val item = row(name).apply { contentDescription = "Clean the Living room carpet." }
    assertTrue(accepts(item))
    assertFalse(accepts(name))
  }

  @Test fun notInLabelTextReadWithAnItemWithoutDescriptionIsNotAnItem() {
    notInLabel()
    val title = node("Battery")
    val summary = node("Last charged 2 hours ago")
    val item = row(title, group(summary))
    assertTrue(accepts(item))
    assertFalse(accepts(title))
    assertFalse(accepts(summary))
  }

  @Test fun notInLabelTextUnderADescribedWrapperIsComparedWithIt() {
    notInLabel()
    val hidden = node("Error 42")
    val wrapper = group(hidden).apply { contentDescription = "Status" }
    val item = row(node("Robot"), wrapper)
    assertTrue(accepts(item))
    assertTrue(accepts(hidden))
  }

  @Test fun notInLabelAStateWithoutTextIsAnItem() {
    notInLabel()
    val toggle = node().apply {
      className = "android.widget.Switch"
      isCheckable = true
      isChecked = true
    }
    val item = row(node("Wi-Fi"), toggle).apply { contentDescription = "Wi-Fi" }
    assertTrue(accepts(item))
    assertTrue(accepts(toggle))
  }

  @Test fun labelContainsWholeWordsOnly() {
    assertTrue(AccessibilityNodeInfoUtils.labelContains("Suction: max", "MAX"))
    assertTrue(AccessibilityNodeInfoUtils.labelContains("Room 1, Room 2", "room 2"))
    assertTrue(AccessibilityNodeInfoUtils.labelContains("Kitchen", " - "))
    assertFalse(AccessibilityNodeInfoUtils.labelContains("Room 12", "Room 1"))
    assertFalse(AccessibilityNodeInfoUtils.labelContains("Kitchen", "Kitchen, 20 m²"))
    assertFalse(AccessibilityNodeInfoUtils.labelContains("Kitchen", null))
  }
}
