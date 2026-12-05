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

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat

/**
 * The key of a custom label for a node without a view ID: the path to the node from its nearest
 * ancestor with a view ID, or from the root of its window when no ancestor has one. Each step is
 * the class of the node and its index among the children of its parent that have the same class,
 * such as "~path:com.example:id/toolbar/LinearLayout[0]/ImageView[1]".
 *
 * The key is kept in the view name of the label, in place of the name after ":id/". Resource entry
 * names can't start with "~", so a key can't match a label kept by view ID.
 *
 * The key stays the same while the app lays out the screen the same way. It changes, and the label
 * is lost, when the app adds or removes ancestors between the anchor and the node, or renames the
 * anchor ID. The label attaches to another control when siblings of the same class are added or
 * removed before the node, or when another screen of the app has the same anchor and the same
 * classes at the same indexes, such as each row of a list for an anchor inside the row.
 */
object NodePathKey {
  const val PREFIX = "~path:"

  /** The anchor of a path that starts at the root of the window. */
  private const val ROOT = "~root"

  /** Deeper nodes, and nodes with more siblings, get no key. */
  const val MAX_DEPTH = 40
  const val MAX_CHILDREN = 300

  /** Web content changes with each page; pages label their own controls. */
  private const val WEB_VIEW = "android.webkit.WebView"

  /** Whether [viewName], the part of a label after ":id/", is a path key. */
  @JvmStatic fun isPathKey(viewName: String?): Boolean = viewName?.startsWith(PREFIX) == true

  /** The steps of [key] after its prefix, for showing in the label dialog. */
  @JvmStatic fun describe(key: String): String = key.removePrefix(PREFIX)

  /**
   * Returns the key of [node], or null when it has a view ID, is in web content, is deeper than
   * [MAX_DEPTH] below its anchor, or a parent has more than [MAX_CHILDREN] children or doesn't list
   * it. Walks only from the node up to its anchor, and through the children of each parent on the
   * way.
   */
  @JvmStatic
  fun of(node: AccessibilityNodeInfoCompat): String? {
    if (node.viewIdResourceName != null) return null
    val steps = ArrayList<String>()
    var current = node
    while (steps.size < MAX_DEPTH) {
      if (WEB_VIEW.contentEquals(current.className)) return null
      val parent = current.parent ?: return format(ROOT, steps)
      if (WEB_VIEW.contentEquals(parent.className)) return null
      val index = indexAmongSameClass(parent, current) ?: return null
      steps += step(current.className, index)
      val anchor = parent.viewIdResourceName
      if (anchor != null) return format(anchor, steps)
      current = parent
    }
    return null
  }

  /** The index of [child] among the children of [parent] with its class, or null. */
  private fun indexAmongSameClass(
    parent: AccessibilityNodeInfoCompat,
    child: AccessibilityNodeInfoCompat,
  ): Int? {
    val count = parent.childCount
    if (count > MAX_CHILDREN) return null
    val className = child.className
    var index = 0
    for (i in 0 until count) {
      val sibling = parent.getChild(i) ?: continue
      if (sibling == child) return index
      if (className.contentEqualsOrBothNull(sibling.className)) index++
    }
    return null
  }

  private fun CharSequence?.contentEqualsOrBothNull(other: CharSequence?): Boolean =
    if (this == null) other == null else other != null && contentEquals(other)

  /** The step for a node of [className], the simple name of the class, at [index]. */
  @JvmStatic
  fun step(className: CharSequence?, index: Int): String {
    val name = className?.toString().orEmpty().substringAfterLast('.').ifEmpty { "?" }
    return "$name[$index]"
  }

  /** The key for [steps], listed from the node up, below [anchor]. */
  @JvmStatic
  fun format(anchor: String, steps: List<String>): String =
    buildString {
      append(PREFIX).append(anchor)
      for (i in steps.indices.reversed()) append('/').append(steps[i])
    }

  /** The resource name under which [CustomLabelManager] keeps the label with [key]. */
  @JvmStatic fun resourceName(packageName: CharSequence, key: String): String = "$packageName:id/$key"
}
