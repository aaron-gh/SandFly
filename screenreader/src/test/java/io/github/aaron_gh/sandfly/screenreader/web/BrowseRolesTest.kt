/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.web

import android.graphics.Rect
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** A page as Gecko, the engine of Firefox, reports it. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BrowseRolesTest {

  @Before
  fun setUp() {
    BrowseBuffers.clear()
  }

  private fun node(geckoRole: String, bounds: Rect = Rect(0, 300, 1000, 350)) =
    AccessibilityNodeInfo().apply {
      setSource(View(RuntimeEnvironment.getApplication()))
      packageName = "org.mozilla.firefox"
      className = "android.view.View"
      setBoundsInScreen(bounds)
      isVisibleToUser = true
      extras.putCharSequence("AccessibilityNodeInfo.geckoRole", geckoRole)
    }

  private fun wrap(node: AccessibilityNodeInfo) = AccessibilityNodeInfoCompat.wrap(node)

  private fun text(value: String, geckoRole: String = "text leaf") =
    node(geckoRole).apply { text = value }

  private fun withRoleDescription(node: AccessibilityNodeInfo, description: String) =
    node.apply { wrap(this).roleDescription = description }

  private fun parent(geckoRole: String, vararg children: AccessibilityNodeInfo) =
    node(geckoRole).apply { for (child in children) shadowOf(this).addChild(child) }

  @Test
  fun geckoRolesMapToChromiumNames() {
    assertEquals("button", BrowseRoles.of(wrap(node("pushbutton"))))
    assertEquals("listMarker", BrowseRoles.of(wrap(node("list item marker"))))
    assertEquals("treeItem", BrowseRoles.of(wrap(node("outlineitem"))))
    assertEquals("group", BrowseRoles.of(wrap(node("grouping"))))
  }

  @Test
  fun headingsAndLandmarksAreKnownByTheirDescription() {
    assertEquals("heading", BrowseRoles.of(wrap(withRoleDescription(node(""), "heading level 2"))))
    assertEquals("landmark", BrowseRoles.of(wrap(withRoleDescription(node(""), "navigation"))))
    assertEquals(2, BrowseBuffers.headingLevel(wrap(withRoleDescription(node(""), "heading level 2"))))
  }

  @Test
  fun aListItemsTextIsReadWithoutItsBullet() {
    val item = parent("menuitem", text("• ", "list item marker"), text("Copy")).apply { text = "• Copy" }
    assertEquals("Copy", BrowseRoles.withoutBullet(wrap(item), item.text).toString())
    val numbered = parent("listitem", text("3. ", "list item marker"), text("Three")).apply { text = "3. Three" }
    assertEquals("3. Three", BrowseRoles.withoutBullet(wrap(numbered), numbered.text).toString())
  }

  @Test
  fun childrenWithTheirParentsTextAddNothing() {
    val label = text("Copy")
    val item = parent("menuitem", label).apply { text = "• Copy" }
    assertTrue(BrowseRoles.isPartOfParentText(wrap(item), wrap(label)))
    val other = text("Paste")
    assertFalse(BrowseRoles.isPartOfParentText(wrap(item), wrap(other)))
  }

  @Test
  fun aTreeItemIsOneItemWithoutItsBulletIconOrClickableText() {
    val bullet = text("• ", "list item marker").apply { isClickable = true }
    val icon = text("").apply { isClickable = true }
    val name = text("Folder").apply { isClickable = true }
    val treeItem =
      parent("outlineitem", bullet, icon, name).apply {
        text = "• Folder"
        isClickable = true
        isFocusable = true
      }
    val tree = parent("outline", treeItem)
    val root = parent("document", tree).apply { className = "android.webkit.WebView" }
    val buffer = BrowseBuffers.build(wrap(root))
    assertEquals(listOf(wrap(treeItem)), buffer.items.map { it.node })
  }
}
