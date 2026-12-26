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

import android.accessibilityservice.AccessibilityService
import android.os.Build
import androidx.annotation.MainThread
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.ConcurrentNodeQueries
import io.github.aaron_gh.sandfly.utils.Role
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils
import io.github.aaron_gh.sandfly.utils.math.AccessibilityMath
import java.util.concurrent.Future
import java.util.function.Function

/**
 * What the nodes of a web page are to the browse buffer, as Chromium tells items apart: an item is
 * a node without children that has text or can be acted on, or a control with children, such as a
 * link, whose children are items only if they can be acted on. Also hints for reading a focused web
 * item's parents along with it.
 */
object WebTreeOrder {

  /** Chromium roles of text and of a line of text, the inline text box. */
  private const val STATIC_TEXT_ROLE = "staticText"
  private const val INLINE_TEXT_BOX_ROLE = "inlineTextBox"
  private const val TEXT_VIEW_CLASS = "android.widget.TextView"

  /**
   * Chromium roles of controls, whose children are not items unless they can be acted on
   * themselves. Role names as in [AccessibilityNodeInfoUtils.getChromeRole].
   */
  private val CONTROL_ROLES =
    setOf(
      "link",
      "button",
      "toggleButton",
      "popUpButton",
      "checkBox",
      "radioButton",
      "switch",
      "tab",
      "menuItem",
      "menuItemCheckBox",
      "menuItemRadio",
      "menuListOption",
      "listBoxOption",
      "disclosureTriangle",
      "comboBoxMenuButton",
      "comboBoxSelect",
    )

  /** What a node is to the browse buffer. */
  enum class Kind {
    /** A node without children that has text: an item, except inside a control. */
    TEXT,
    /** A node without children that can be acted on: an item. */
    ACTION,
    /** A node without children that is not an item, such as white space. */
    SKIP,
    /** A node whose children are searched, such as a paragraph or a list. */
    CONTAINER,
    /** A control with children, such as a link: an item before its children. */
    CONTROL,
    /** Any other node with children that can be acted on, such as a clickable section. */
    UNSURE,
  }

  /** The node tree, read from the app or, in tests, made up. */
  interface Tree<N : Any> {
    fun parent(node: N): N?

    fun childCount(node: N): Int

    fun child(node: N, index: Int): N?

    /** Whether [node] is web content: an item, a container, a frame or the page itself. */
    fun isWeb(node: N): Boolean

    /** Whether [node] is the page itself or one of its frames. */
    fun isFrame(node: N): Boolean

    fun kind(node: N, childCount: Int): Kind
  }

  /**
   * A hint from one focus record, never an answer to a search. On a page with a clickable
   * section, finding that the page has to decide can itself cost one frame per parent.
   * Read those parents alongside the usual refresh of the pivot. Search still follows every
   * current link and decides from the live tree, including when a node moved or disappeared.
   */
  class ParentHint {
    @Volatile private var path: List<AccessibilityNodeInfoCompat> = emptyList()

    private var reachedAmbiguity = false

    /** The history worker visits the pivot first. Search stops at the first uncertain node. */
    fun needsPath(node: AccessibilityNodeInfoCompat, depth: Int): Boolean {
      if (reachedAmbiguity || depth > MAX_PARENTS || node.childCount == 0 ||
          CompatTree.isText(node) || CompatTree.kind(node, node.childCount) != Kind.UNSURE) {
        return false
      }
      reachedAmbiguity = true
      // At the pivot there is nothing to fetch. One parent cannot be read in parallel.
      return depth >= 2
    }

    fun remember(nodes: List<AccessibilityNodeInfoCompat>) {
      if (nodes.size !in 3..(MAX_PARENTS + 1)) return
      val window = nodes.first().windowId
      if (nodes.all { it.windowId == window && WebInterfaceUtils.supportsWebActions(it) }) {
        path = nodes
      }
    }

    /** A single-use refresh. Never wait for it or substitute another node for Android's focus. */
    class FocusRead internal constructor() :
      Function<AccessibilityNodeInfoCompat, AccessibilityNodeInfoCompat?> {
      @Volatile private var refreshed: AccessibilityNodeInfoCompat? = null

      internal fun refresh(copy: AccessibilityNodeInfoCompat) {
        if (copy.refresh()) refreshed = copy
      }

      override fun apply(node: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
        val checked = refreshed ?: return null
        return checked.takeIf {
          it == node && it.windowId == node.windowId && it.packageName == node.packageName &&
            it.uniqueId == node.uniqueId && it.isAccessibilityFocused && it.isVisibleToUser &&
            WebInterfaceUtils.supportsWebActions(it) && WebInterfaceUtils.supportsWebActions(node)
        }
      }
    }

    /**
     * With no cached pivot both findFocus and refresh have to ask the app. Start the ordinary
     * refresh on a copy alongside findFocus, in the same bounded batch as its missing parents.
     * Android still decides which node has focus. A miss or late answer takes the normal path.
     */
    @MainThread
    fun startRead(service: AccessibilityService, pivot: AccessibilityNodeInfoCompat): FocusRead? {
      val nodes = path
      if (nodes.isEmpty() || nodes.first() != pivot ||
          Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || !ConcurrentNodeQueries.canRead(pivot) ||
          inFlight.any { !it.isDone } || service.isNodeInCache(pivot.unwrap())) return null
      val copy = AccessibilityNodeInfoCompat.obtain(pivot)
      val result = FocusRead()
      val read = ConcurrentNodeQueries.readAlongsidePath(copy) { result.refresh(copy) } ?: return null
      warm(service, pivot)
      inFlight.add(read)
      return result
    }

    @MainThread
    fun warm(service: AccessibilityService, pivot: AccessibilityNodeInfoCompat) {
      warm(service, pivot) { node ->
        val child = AccessibilityNodeInfoCompat.obtain(node)
        ConcurrentNodeQueries.readAlongsidePath(child) {
          child.getParent(0)
          Unit // Do not keep the parent in the completed future.
        }
      }
    }

    @MainThread
    @VisibleForTesting
    internal fun warm(
      service: AccessibilityService,
      pivot: AccessibilityNodeInfoCompat,
      submit: (AccessibilityNodeInfoCompat) -> Future<*>?,
    ) {
      val nodes = path
      if (nodes.isEmpty() || nodes.first() != pivot ||
          Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || !ConcurrentNodeQueries.canRead(pivot)) {
        return
      }
      // A slow app can still be answering the last swipe, even from a different pivot.
      // Skip this hint rather than queueing another batch alongside focus and speech.
      if (inFlight.any { !it.isDone }) return
      inFlight.clear()
      for (i in 0 until nodes.lastIndex) {
        if (!service.isNodeInCache(nodes[i + 1].unwrap())) {
          submit(nodes[i])?.let { inFlight.add(it) }
        }
      }
    }

    private companion object {
      const val MAX_PARENTS = 5
      // All hints share one batch. Only the main thread touches this list.
      val inFlight = ArrayList<Future<*>>(MAX_PARENTS + 1)
    }
  }

  /**
   * The number of children of [node] that count, and what [node] is: a text node's lines don't
   * count as children.
   */
  @JvmStatic
  fun childCountOf(node: AccessibilityNodeInfoCompat): Int =
    if (CompatTree.isText(node)) 0 else node.childCount

  @JvmStatic
  fun kindOf(node: AccessibilityNodeInfoCompat, childCount: Int): Kind =
    CompatTree.kind(node, childCount)

  /** The nodes that the app gives. */
  private object CompatTree : Tree<AccessibilityNodeInfoCompat> {
    override fun parent(node: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? =
      node.parent

    // Chromium gives a text node with focus a child for each line of its text, its inline text
    // boxes. They repeat the text, so the text node counts as having no children.
    override fun childCount(node: AccessibilityNodeInfoCompat): Int {
      if (isText(node)) return 0
      return node.childCount
    }

    fun isText(node: AccessibilityNodeInfoCompat): Boolean {
      val role = AccessibilityNodeInfoUtils.getChromeRole(node)?.toString()
      return if (role != null) {
        role == STATIC_TEXT_ROLE || role == INLINE_TEXT_BOX_ROLE
      } else {
        node.className?.toString() == TEXT_VIEW_CLASS && hasText(node.text)
      }
    }

    override fun child(node: AccessibilityNodeInfoCompat, index: Int): AccessibilityNodeInfoCompat? =
      node.getChild(index)

    override fun isWeb(node: AccessibilityNodeInfoCompat): Boolean =
      WebInterfaceUtils.supportsWebActions(node) || isFrame(node)

    override fun isFrame(node: AccessibilityNodeInfoCompat): Boolean =
      Role.getRole(node) == Role.ROLE_WEB_VIEW

    override fun kind(node: AccessibilityNodeInfoCompat, childCount: Int): Kind =
      // An equation is one item, read as math, not a stop at each of its numbers and letters.
      if (childCount > 0 && AccessibilityMath.isMathRoot(node)) Kind.CONTROL
      else kindOf(
        actionable =
          node.isFocusable ||
            node.isClickable ||
            node.isLongClickable ||
            node.isCheckable ||
            node.isEditable ||
            node.isScreenReaderFocusable,
        text = hasText(node.text) || hasText(node.contentDescription),
        control =
          childCount > 0 &&
            AccessibilityNodeInfoUtils.getChromeRole(node)?.toString() in CONTROL_ROLES,
        childCount = childCount,
      )
  }

  /**
   * What a node is from whether it can be [actionable], has [text] and has a [control] role. Every
   * web node has the web navigation actions, so those don't count.
   */
  @VisibleForTesting
  @JvmStatic
  fun kindOf(actionable: Boolean, text: Boolean, control: Boolean, childCount: Int): Kind =
    when {
      childCount == 0 ->
        when {
          actionable -> Kind.ACTION
          text -> Kind.TEXT
          else -> Kind.SKIP
        }
      !actionable -> Kind.CONTAINER
      control -> Kind.CONTROL
      else -> Kind.UNSURE
    }

  /** Whether [text] has anything but white space, which Chromium doesn't stop on. */
  @VisibleForTesting
  @JvmStatic
  fun hasText(text: CharSequence?): Boolean = text != null && text.isNotBlank()
}
