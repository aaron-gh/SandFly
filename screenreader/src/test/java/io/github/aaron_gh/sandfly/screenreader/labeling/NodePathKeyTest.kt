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

package io.github.aaron_gh.sandfly.screenreader.labeling

import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.labeling.Label
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Checks the keys of labels for nodes without a view ID, and finding labels by them. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NodePathKeyTest {
  private companion object {
    const val PACKAGE = "com.example"
  }

  /** A node of a tree built in the test, which counts how often its parent is asked for. */
  @Suppress("DEPRECATION")
  private class Node(className: String, id: String? = null, clickable: Boolean = false) :
    AccessibilityNodeInfoCompat(
      AccessibilityNodeInfo().apply {
        // A source, so that nodes can be told apart.
        setSource(View(RuntimeEnvironment.getApplication()))
        this.className = className
        viewIdResourceName = id
        packageName = PACKAGE
        isClickable = clickable
        isEnabled = true
      }
    ) {
    var parentNode: Node? = null
    val children = mutableListOf<AccessibilityNodeInfoCompat>()
    var parentCalls = 0

    override fun getParent(): AccessibilityNodeInfoCompat? {
      parentCalls++
      return parentNode
    }

    override fun getChildCount(): Int = children.size

    override fun getChild(index: Int): AccessibilityNodeInfoCompat? = children[index]

    fun add(child: Node): Node {
      child.parentNode = this
      children += child
      return child
    }
  }

  /** Labels kept by resource name, with labels by path for the packages in [pathPackages]. */
  private class Labels(
    private val labels: Map<String, String>,
    private val pathPackages: Set<String> = setOf(PACKAGE),
  ) : StoragelessLabelManager() {
    override fun getLabelForViewIdFromCache(resourceName: String?): Label? =
      labels[resourceName]?.let {
        Label(PACKAGE, null, resourceName!!.substringAfter(":id/"), it, "en", 1, null, 0)
      }

    override fun hasPathLabels(packageName: String): Boolean = packageName in pathPackages
  }

  /** content > FrameLayout > (TextView, ImageView, LinearLayout > (ImageView, ImageView)) */
  private val content = Node("android.widget.FrameLayout", id = "android:id/content")
  private val frame = content.add(Node("android.widget.FrameLayout"))
  private val title = frame.add(Node("android.widget.TextView"))
  private val firstIcon = frame.add(Node("android.widget.ImageView", clickable = true))
  private val row = frame.add(Node("android.widget.LinearLayout"))
  private val rowIcon = row.add(Node("android.widget.ImageView", clickable = true))
  private val secondRowIcon = row.add(Node("android.widget.ImageView", clickable = true))

  @Test
  fun keyStartsAtTheNearestAncestorWithAViewId() {
    assertEquals(
      "~path:android:id/content/FrameLayout[0]/LinearLayout[0]/ImageView[1]",
      NodePathKey.of(secondRowIcon),
    )
  }

  @Test
  fun indexesCountOnlySiblingsOfTheSameClass() {
    // The TextView before it doesn't count.
    assertEquals("~path:android:id/content/FrameLayout[0]/ImageView[0]", NodePathKey.of(firstIcon))
    assertEquals(
      "~path:android:id/content/FrameLayout[0]/LinearLayout[0]/ImageView[0]",
      NodePathKey.of(rowIcon),
    )
  }

  @Test
  fun withoutAnAncestorWithAViewIdTheKeyStartsAtTheRoot() {
    val root = Node("android.widget.FrameLayout")
    val button = root.add(Node("android.view.View")).add(Node("android.widget.Button"))
    assertEquals("~path:~root/View[0]/Button[0]", NodePathKey.of(button))
  }

  @Test
  fun someNodesHaveNoKey() {
    // A node with a view ID is labelled by it.
    assertNull(NodePathKey.of(content))
    // Web content.
    val web = Node("android.webkit.WebView", id = "com.example:id/web")
    assertNull(NodePathKey.of(web.add(Node("android.view.View"))))
    // A parent that doesn't list the node.
    val orphan = Node("android.widget.ImageView").apply { parentNode = Node("android.view.View") }
    assertNull(NodePathKey.of(orphan))
    // A parent with too many children.
    val list = Node("android.view.View", id = "com.example:id/list")
    repeat(NodePathKey.MAX_CHILDREN) { list.add(Node("android.view.View")) }
    assertNull(NodePathKey.of(list.add(Node("android.view.View"))))
  }

  @Test
  fun pathKeysAreNotViewNames() {
    assertTrue(NodePathKey.isPathKey(NodePathKey.of(rowIcon)))
    assertFalse(NodePathKey.isPathKey("send_button"))
    assertFalse(NodePathKey.isPathKey(null))
    assertEquals(
      "com.example:id/~path:~root/Button[0]",
      NodePathKey.resourceName(PACKAGE, NodePathKey.format("~root", listOf("Button[0]"))),
    )
  }

  @Test
  fun aLabelIsFoundByThePathOfANodeWithoutAViewId() {
    val labels =
      Labels(mapOf("com.example:id/" + NodePathKey.of(secondRowIcon) to "Call"))
    assertEquals("Call", labels.getLabelForNode(secondRowIcon)?.text)
    assertNull(labels.getLabelForNode(rowIcon))
    assertEquals("Call", SandFlyLabelManager.getNodeText(secondRowIcon, labels).toString())
    assertEquals(
      "com.example:id/" + NodePathKey.of(secondRowIcon),
      SandFlyLabelManager.labelResourceName(secondRowIcon),
    )
  }

  @Test
  fun appsWithoutLabelsByPathAreNotWalked() {
    val labels = Labels(emptyMap(), pathPackages = emptySet())
    assertNull(labels.getLabelForNode(secondRowIcon))
    assertEquals(0, secondRowIcon.parentCalls)
  }

  @Test
  fun keysAreComputedOnceUntilNodesMayHaveMoved() {
    val labels = Labels(emptyMap())
    labels.getLabelForNode(secondRowIcon)
    labels.getLabelForNode(secondRowIcon)
    assertEquals(1, secondRowIcon.parentCalls)

    // Text changes leave nodes in place.
    labels.onAccessibilityEvent(
      AccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED).apply {
        contentChangeTypes = AccessibilityEvent.CONTENT_CHANGE_TYPE_TEXT
      },
      null,
    )
    labels.getLabelForNode(secondRowIcon)
    assertEquals(1, secondRowIcon.parentCalls)

    labels.onAccessibilityEvent(AccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SCROLLED), null)
    labels.getLabelForNode(secondRowIcon)
    assertEquals(2, secondRowIcon.parentCalls)
  }
}
