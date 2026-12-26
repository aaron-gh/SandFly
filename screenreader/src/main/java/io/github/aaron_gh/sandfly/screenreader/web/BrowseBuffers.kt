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

package io.github.aaron_gh.sandfly.screenreader.web

import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityWindowInfo
import androidx.annotation.MainThread
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.NavigationTarget
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.WebTreeOrder
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.Role
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.concurrent.Executors

/**
 * The browse buffers of the web pages on the screen, one per window, built from each page's node
 * tree when browse mode first needs it and again after the page changes.
 *
 * Browse mode reads the page from its buffer, as NVDA's virtual buffer does, instead of relying on
 * the page's own search for the next item, its hover events for touch, and its focus events for
 * speech, which Chromium and WebView versions keep changing.
 */
/** Its state is used on the main thread; pages are read again on a thread of their own. */
@MainThread
object BrowseBuffers {
  private const val TAG = "BrowseBuffers"

  /** Most nodes read to build one buffer off the main thread. */
  @VisibleForTesting const val MAX_NODES = 15000

  /**
   * Longest a read on the main thread takes, as the first read of a page that a move or touch
   * waits for: the start of the page, with the rest read off the main thread after.
   */
  private const val QUICK_READ_MS = 80L

  /** Deepest node read below the page. */
  private const val MAX_DEPTH = 80

  /** Most parents read to find the page that a node is on. */
  private const val MAX_PAGE_LEVELS = 80

  private const val WEB_VIEW_CLASS = "android.webkit.WebView"

  private val buffers = HashMap<Int, BrowseBuffer>()
  private val stale = HashSet<Int>()

  /** How long after a change in a page its buffer is read again, so that a burst of changes is one read. */
  private const val READ_DELAY_MS = 150L

  private val mainHandler = Handler(Looper.getMainLooper())

  /** Reads pages off the main thread, one at a time. */
  private val reader =
    Executors.newSingleThreadExecutor { runnable ->
      Thread(runnable, "BrowseBufferReader").apply { isDaemon = true }
    }

  /** Windows whose page is waiting to be read again or being read. */
  private val reading = HashSet<Int>()

  /** Counts the changes in each window, to tell whether one came during a read. */
  private val changes = HashMap<Int, Int>()

  /**
   * The page item that browse mode focused last, by a move or a touch, until focus goes to
   * something else. Single taps go by it, as the page's own focus events can be late or missing.
   */
  @JvmStatic
  var focusedItem: AccessibilityNodeInfoCompat? = null
    private set

  @JvmStatic
  fun noteFocused(node: AccessibilityNodeInfoCompat?) {
    focusedItem = node
  }

  /**
   * The item browse mode moves from: [focusedItem] if it is on the same page as [focused], the
   * accessibility focus, which can lag behind a move that SandFly just made; otherwise [focused].
   */
  @JvmStatic
  fun pivotFor(focused: AccessibilityNodeInfoCompat, buffer: BrowseBuffer): AccessibilityNodeInfoCompat {
    val item = focusedItem ?: return focused
    return if (buffer.indexOf(item) >= 0) item else focused
  }

  /** Whether [node] is a page itself, and browse mode's focused item is on it. */
  @JvmStatic
  fun isPageItselfOverItem(node: AccessibilityNodeInfoCompat): Boolean {
    val item = focusedItem ?: return false
    if (Role.getRole(node) != Role.ROLE_WEB_VIEW) return false
    val buffer = buffers[node.windowId] ?: return false
    return buffer.root == node && buffer.indexOf(item) >= 0
  }

  /** Whether [node] is web content: on a page, or the page itself. */
  @JvmStatic
  fun isWeb(node: AccessibilityNodeInfoCompat?): Boolean = node != null && pageOf(node) != null

  /**
   * The page that [node] is on: its outermost web view, which holds the page's frames, or null if
   * [node] is not web content.
   */
  @JvmStatic
  fun pageOf(node: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    var page: AccessibilityNodeInfoCompat? = null
    var current: AccessibilityNodeInfoCompat? = node
    var level = 0
    while (current != null && level < MAX_PAGE_LEVELS) {
      if (Role.getRole(current) == Role.ROLE_WEB_VIEW) page = current
      current = parentOf(current)
      level++
    }
    return page
  }

  /**
   * The parent of [node], or null if the app gave none. Android 16 throws when the app answers the
   * request with no nodes.
   */
  @JvmStatic
  fun parentOf(node: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? =
    try {
      node.parent
    } catch (e: NullPointerException) {
      LogUtils.w(TAG, "Could not read a parent: %s", e)
      null
    }

  /** The buffer of the page that [node] is on, built again if the page changed. Null off pages. */
  @JvmStatic
  fun bufferFor(node: AccessibilityNodeInfoCompat): BrowseBuffer? {
    val page = pageOf(node) ?: return null
    val buffer = buffers[page.windowId]
    // A buffer that a change made stale is being read again off the main thread: moves go by it
    // meanwhile, and one that finds its item gone reads the page again at once.
    if (buffer != null && buffer.root == page && buffer.size > 0) return buffer
    return quickRead(page)
  }

  /**
   * Told the option that became the selected one of a list while a combobox has browse mode's
   * focus, such as the suggestion that the arrow keys moved to: pages report it with
   * aria-activedescendant, which Chromium sends no event for that a screen reader would speak.
   */
  fun interface ActiveOptionListener {
    fun onActiveOption(text: String)
  }

  @JvmStatic var activeOptionListener: ActiveOptionListener? = null

  /** The option that was selected at the last read of each window's page. */
  private val selectedOptions = HashMap<Int, AccessibilityNodeInfoCompat>()

  private val OPTION_ROLES = setOf("listBoxOption", "menuListOption", "option", "treeItem", "gridCell", "row")
  private val COMBOBOX_ROLES =
    setOf("textFieldWithComboBox", "comboBoxGrouping", "comboBoxMenuButton", "searchBox", "textField")

  /** Speaks the option that became the selected one in [buffer], if a combobox has focus. */
  private fun noteSelectedOption(windowId: Int, buffer: BrowseBuffer) {
    val selected =
      buffer.items.firstOrNull { item ->
        item.shown && item.node.isSelected && chromeRole(item.node) in OPTION_ROLES
      }
    val before = selectedOptions[windowId]
    if (selected == null) {
      selectedOptions.remove(windowId)
      return
    }
    selectedOptions[windowId] = selected.node
    if (selected.node == before) return
    val focused = focusedItem ?: return
    if (focused.windowId != windowId || chromeRole(focused) !in COMBOBOX_ROLES) return
    LogUtils.d(TAG, "Active option: %s", selected.text)
    activeOptionListener?.onActiveOption(selected.text)
  }

  /** Windows found to have no page, with when they were searched. */
  private val noPage = HashMap<Int, Long>()

  /** How long a window searched without finding a page is not searched again. */
  private const val NO_PAGE_MS = 2_000L

  /** Most nodes read to find the page in a window. */
  private const val MAX_PAGE_SEARCH_NODES = 300

  /**
   * The buffer of the page in [window] that holds [x], [y], read if it hasn't been or the page
   * changed, or null if there is no page there.
   */
  @JvmStatic
  fun bufferAt(window: AccessibilityWindowInfo, x: Float, y: Float): BrowseBuffer? =
    bufferIn(window)?.takeIf { it.contains(x, y) }

  /**
   * The buffer of the page in [window], read if it hasn't been or only stale, or null if there is
   * no page in it.
   */
  @JvmStatic
  fun bufferIn(window: AccessibilityWindowInfo): BrowseBuffer? {
    val windowId = window.id
    if (windowId !in buffers) {
      val searched = noPage[windowId]
      if (searched != null && SystemClock.uptimeMillis() - searched < NO_PAGE_MS) return null
      val page = window.root?.let { findPage(AccessibilityNodeInfoCompat.wrap(it)) }
      if (page == null) {
        noPage[windowId] = SystemClock.uptimeMillis()
        return null
      }
      noPage.remove(windowId)
      quickRead(page)
    }
    return bufferIn(windowId)
  }

  /** The outermost web view under [root], found breadth first, or null. */
  private fun findPage(root: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    val pending = ArrayDeque<AccessibilityNodeInfoCompat>()
    pending.add(root)
    var reads = 0
    while (pending.isNotEmpty() && reads < MAX_PAGE_SEARCH_NODES) {
      val node = pending.removeFirst()
      if (Role.getRole(node) == Role.ROLE_WEB_VIEW) return node
      for (i in 0 until node.childCount) {
        reads++
        node.getChild(i)?.let { pending.add(it) }
      }
    }
    return null
  }

  /**
   * The buffer of the page in window [windowId] whose page holds [x], [y], built again if the page
   * changed, or null if no page there has been read.
   */
  @JvmStatic
  fun bufferAt(windowId: Int, x: Float, y: Float): BrowseBuffer? =
    bufferIn(windowId)?.takeIf { it.contains(x, y) }

  private fun bufferIn(windowId: Int): BrowseBuffer? {
    val buffer = buffers[windowId] ?: return null
    val current =
      if (buffer.size == 0) {
        if (!buffer.root.refresh()) {
          buffers.remove(windowId)
          stale.remove(windowId)
          return null
        }
        quickRead(buffer.root)
      } else {
        buffer
      }
    return current
  }

  /** The windows with a page read into a buffer. */
  @JvmStatic
  fun windowsWithPages(): Set<Int> = buffers.keys

  /**
   * Notes [event]: a change in a window with a buffer marks it to be built again, and an event
   * from a web view makes its page known for touches on it before any navigation there.
   */
  @JvmStatic
  fun onAccessibilityEvent(event: AccessibilityEvent) {
    when (event.eventType) {
      AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED,
      AccessibilityEvent.TYPE_VIEW_SCROLLED -> {
        val windowId = event.windowId
        if (windowId in buffers) {
          markChanged(windowId)
        } else if (WEB_VIEW_CLASS.contentEquals(event.className)) {
          val source = event.source ?: return
          val page = pageOf(AccessibilityNodeInfoCompat.wrap(source)) ?: return
          buffers[windowId] = BrowseBuffer(page, emptyList())
          stale.add(windowId)
        }
      }
      AccessibilityEvent.TYPE_WINDOWS_CHANGED -> {
        buffers.keys.toList().forEach(::markChanged)
        noPage.clear()
      }
      AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> noPage.remove(event.windowId)
      else -> {}
    }
  }

  /** Notes a change in window [windowId], whose page is then read again off the main thread. */
  private fun markChanged(windowId: Int) {
    stale.add(windowId)
    changes[windowId] = (changes[windowId] ?: 0) + 1
    if (reading.add(windowId)) {
      mainHandler.postDelayed({ startRead(windowId) }, READ_DELAY_MS)
    }
  }

  private fun startRead(windowId: Int) {
    val buffer = buffers[windowId]
    if (buffer == null) {
      reading.remove(windowId)
      return
    }
    val changesAtStart = changes[windowId] ?: 0
    @Suppress("DEPRECATION") // obtain(): a copy for the reader thread.
    val page = AccessibilityNodeInfoCompat.obtain(buffer.root)
    reader.execute {
      val builder =
        try {
          if (page.refresh()) Builder(deadline = Long.MAX_VALUE).also { it.children(page, 0, listOf(page), false) } else null
        } catch (e: RuntimeException) {
          LogUtils.w(TAG, "Could not read the page: %s", e)
          null
        }
      mainHandler.post {
        finishRead(windowId, page, builder?.items, builder?.stopped == false, changesAtStart)
      }
    }
  }

  private fun finishRead(
    windowId: Int,
    page: AccessibilityNodeInfoCompat,
    items: List<BrowseItem>?,
    complete: Boolean,
    changesAtStart: Int,
  ) {
    reading.remove(windowId)
    if (windowId !in buffers) return
    if (items == null) {
      // The page is gone: the next move or touch finds what is there now.
      buffers.remove(windowId)
      stale.remove(windowId)
      return
    }
    val buffer = BrowseBuffer(page, items, complete)
    buffers[windowId] = buffer
    noteSelectedOption(windowId, buffer)
    LogUtils.d(TAG, "Page read again: %d items%s", items.size, if (complete) "" else ", not all")
    dump(items)
    if ((changes[windowId] ?: 0) == changesAtStart) {
      stale.remove(windowId)
    } else if (reading.add(windowId)) {
      // The page changed during the read: read it again.
      mainHandler.postDelayed({ startRead(windowId) }, READ_DELAY_MS)
    }
  }

  /** Forgets every buffer, as when SandFly stops. */
  @JvmStatic
  fun clear() {
    focusedItem = null
    buffers.clear()
    stale.clear()
    noPage.clear()
    selectedOptions.clear()
    reading.clear()
    changes.clear()
    mainHandler.removeCallbacksAndMessages(null)
  }

  /** Reads [page] into a buffer, whole, and keeps it for its window. */
  @JvmStatic
  fun build(page: AccessibilityNodeInfoCompat): BrowseBuffer = read(page, Long.MAX_VALUE)

  /**
   * Reads the start of [page] for at most [QUICK_READ_MS], and the rest off the main thread after,
   * for a move or touch that waits for it.
   */
  private fun quickRead(page: AccessibilityNodeInfoCompat): BrowseBuffer {
    val buffer = read(page, SystemClock.uptimeMillis() + QUICK_READ_MS)
    if (!buffer.complete) markChanged(page.windowId)
    return buffer
  }

  private fun read(page: AccessibilityNodeInfoCompat, deadline: Long): BrowseBuffer {
    val start = SystemClock.uptimeMillis()
    val builder = Builder(deadline)
    builder.children(page, depth = 0, ancestors = listOf(page), insideControl = false)
    val buffer = BrowseBuffer(page, builder.items, complete = !builder.stopped)
    buffers[page.windowId] = buffer
    if (buffer.complete) stale.remove(page.windowId)
    dump(buffer.items)
    LogUtils.d(
      TAG,
      "Page read%s: %d items from %d nodes in %d ms",
      if (buffer.complete) "" else " in part",
      buffer.size,
      builder.reads,
      SystemClock.uptimeMillis() - start,
    )
    return buffer
  }

  /** Logs [items] at the verbose level, for checking what the buffer holds against the page. */
  private fun dump(items: List<BrowseItem>) {
    if (!LogUtils.shouldLog(android.util.Log.VERBOSE)) return
    items.take(MAX_DUMPED_ITEMS).forEachIndexed { i, item ->
      val node = item.node
      LogUtils.v(
        TAG,
        "Item %d: role=%s desc=%s level=%d line=%s label=%s state=%s bounds=%s shown=%b",
        i,
        AccessibilityNodeInfoUtils.getChromeRole(node),
        node.roleDescription,
        headingLevel(node),
        item.text,
        node.contentDescription,
        node.stateDescription,
        item.bounds.toShortString(),
        item.shown,
      )
    }
  }

  private const val MAX_DUMPED_ITEMS = 600

  /** Most text runs a line of text holds to be read as one item. */
  private const val MAX_LINE_RUNS = 40

  /** Reads a page's nodes into items, until [deadline] in uptime milliseconds. */
  private class Builder(private val deadline: Long) {
    val items = ArrayList<BrowseItem>()
    var reads = 0

    /** Whether the read stopped before the end of the page, at [MAX_NODES] or [deadline]. */
    var stopped = false

    fun children(
      node: AccessibilityNodeInfoCompat,
      depth: Int,
      ancestors: List<AccessibilityNodeInfoCompat>,
      insideControl: Boolean,
    ) {
      val count = WebTreeOrder.childCountOf(node)
      for (i in 0 until count) {
        if (stopped) return
        if (reads >= MAX_NODES ||
            (deadline != Long.MAX_VALUE && reads % 16 == 0 && SystemClock.uptimeMillis() > deadline)) {
          stopped = true
          return
        }
        val child = node.getChild(i) ?: continue
        reads++
        visit(child, depth + 1, ancestors, insideControl)
      }
    }

    fun visit(
      node: AccessibilityNodeInfoCompat,
      depth: Int,
      ancestors: List<AccessibilityNodeInfoCompat>,
      insideControl: Boolean,
    ) {
      val count = WebTreeOrder.childCountOf(node)
      if (count > 0 && node.isEditable) {
        // An editable region, such as a rich text editor, is one item: the field, which holds its
        // text.
        add(node, ancestors)
        return
      }
      if (count > 0 && chromeRole(node) in OUTLINE_ROLES) {
        // An open tree item is one item, like a link, followed by the items inside it, such as
        // the tree items of its group: its own label and icons are part of it.
        add(node, ancestors)
        if (depth < MAX_DEPTH) children(node, depth, ancestors + node, insideControl = true)
        return
      }
      when (WebTreeOrder.kindOf(node, count)) {
        WebTreeOrder.Kind.TEXT ->
          // A list's bullet is no stop of its own; a number, as in an ordered list, is.
          if (!insideControl && !isBullet(node)) add(node, ancestors)
        WebTreeOrder.Kind.ACTION -> add(node, ancestors)
        WebTreeOrder.Kind.SKIP -> {}
        WebTreeOrder.Kind.CONTROL -> {
          add(node, ancestors)
          if (depth < MAX_DEPTH) children(node, depth, ancestors + node, insideControl = true)
        }
        WebTreeOrder.Kind.CONTAINER,
        WebTreeOrder.Kind.UNSURE -> {
          val line = if (insideControl) null else lineOfText(node, count)
          if (line != null) {
            // A paragraph of text runs, such as plain, bold and marked text, or a list item with
            // its marker: one item, read whole, as a line.
            add(node, ancestors, line)
            return
          }
          val before = items.size
          if (depth < MAX_DEPTH) children(node, depth, ancestors + node, insideControl)
          // A clickable section with nothing to stop at inside is an item of its own.
          if (items.size == before && (hasText(node) || isActionable(node))) add(node, ancestors)
        }
      }
    }

    /**
     * The text of [node], with [count] children, if it is a block of text runs: a paragraph-like
     * node whose children are at least two runs of text, with no children of their own and nothing
     * to act on among them, such as a paragraph with bold text in it. Null otherwise.
     */
    private fun lineOfText(node: AccessibilityNodeInfoCompat, count: Int): String? {
      if (count < 2 || count > MAX_LINE_RUNS || isActionable(node) || node.isEditable) return null
      val role = chromeRole(node)
      if (role != null && role !in LINE_ROLES) return null
      var texts = 0
      val text = StringBuilder()
      for (i in 0 until count) {
        val child = node.getChild(i) ?: return null
        reads++
        if (WebTreeOrder.childCountOf(child) > 0 || isActionable(child)) return null
        // Only runs of text within a line; a heading or paragraph is a line of its own.
        val childRole = chromeRole(child)
        if (childRole != null && childRole !in INLINE_ROLES) return null
        if (hasText(child)) texts++
        text.append(textOf(child))
      }
      return if (texts >= 2) text.toString().trim() else null
    }

    private fun add(
      node: AccessibilityNodeInfoCompat,
      ancestors: List<AccessibilityNodeInfoCompat>,
      text: String = textOf(node),
    ) {
      val bounds = Rect()
      node.getBoundsInScreen(bounds)
      items.add(BrowseItem(node, bounds, ancestors, node.isVisibleToUser && !bounds.isEmpty, text))
    }
  }

  /** What [node] says as text: its text, or its description, as a link's. */
  private fun textOf(node: AccessibilityNodeInfoCompat): String =
    (node.text?.takeIf { it.isNotEmpty() } ?: node.contentDescription ?: "").toString()

  /** Whether [node] is a list's bullet, a marker with no letter or digit. */
  private fun isBullet(node: AccessibilityNodeInfoCompat): Boolean =
    chromeRole(node) == "listMarker" && textOf(node).none { it.isLetterOrDigit() }

  /** Chromium roles of runs of text within a line. */
  private val INLINE_ROLES =
    setOf(
      "staticText", "inlineTextBox", "strong", "emphasis", "mark", "contentDeletion",
      "contentInsertion", "subscript", "superscript", "abbr", "code", "time", "listMarker",
      "lineBreak", "ruby", "rubyAnnotation", "genericContainer", "labelText", "",
    )

  /** Chromium roles of items of an outline that hold their own items when open. */
  private val OUTLINE_ROLES = setOf("treeItem")

  /** Chromium roles of tables, including ARIA grids; a layout table has none of them. */
  private val TABLE_ROLES = setOf("table", "grid", "treeGrid")

  /** Chromium roles of blocks whose runs of text are read as one line. */
  private val LINE_ROLES =
    setOf(
      "paragraph", "genericContainer", "listItem", "blockquote", "caption", "cell", "gridCell",
      "columnHeader", "rowHeader", "heading", "figcaption", "legend", "labelText", "term",
      "definition", "note", "status", "contentDeletion", "contentInsertion", "mark", "emphasis",
      "strong", "code", "time", "abbr", "pre", "section", "article", "region",
    )

  private fun hasText(node: AccessibilityNodeInfoCompat): Boolean =
    !node.text.isNullOrBlank() || !node.contentDescription.isNullOrBlank()

  private fun isActionable(node: AccessibilityNodeInfoCompat): Boolean =
    node.isClickable || node.isLongClickable || node.isFocusable || node.isEditable

  /**
   * Whether the item at [index] is one that a move to [targetType] stops at, coming from the item at
   * [from]. Containers, such as lists, tables and landmarks, are stopped at by their first item.
   */
  @JvmStatic
  fun accepts(buffer: BrowseBuffer, index: Int, from: Int, targetType: Int): Boolean =
    when (targetType) {
      NavigationTarget.TARGET_DEFAULT -> true
      NavigationTarget.TARGET_HEADING ->
        firstItemOf(buffer, index, from) { node -> headingLevel(node) >= 0 }
      NavigationTarget.TARGET_HTML_ELEMENT_HEADING_1,
      NavigationTarget.TARGET_HTML_ELEMENT_HEADING_2,
      NavigationTarget.TARGET_HTML_ELEMENT_HEADING_3,
      NavigationTarget.TARGET_HTML_ELEMENT_HEADING_4,
      NavigationTarget.TARGET_HTML_ELEMENT_HEADING_5,
      NavigationTarget.TARGET_HTML_ELEMENT_HEADING_6 -> {
        val level = targetType - NavigationTarget.TARGET_HTML_ELEMENT_HEADING_1 + 1
        firstItemOf(buffer, index, from) { node -> headingLevel(node) == level }
      }
      NavigationTarget.TARGET_CONTAINER,
      NavigationTarget.TARGET_HTML_ELEMENT_LIST,
      NavigationTarget.TARGET_HTML_ELEMENT_TABLE,
      NavigationTarget.TARGET_HTML_ELEMENT_ARIA_LANDMARK -> {
        val filter = NavigationTarget.createContainerFilter(targetType)
        firstItemOf(buffer, index, from, levels = Int.MAX_VALUE) { node ->
          filter.accept(node) ||
            (targetType == NavigationTarget.TARGET_HTML_ELEMENT_ARIA_LANDMARK &&
              AccessibilityNodeInfoUtils.isWebLandmark(node)) ||
            (targetType == NavigationTarget.TARGET_HTML_ELEMENT_TABLE &&
              chromeRole(node) in TABLE_ROLES)
        }
      }
      NavigationTarget.TARGET_HTML_ELEMENT_LIST_ITEM ->
        firstItemOf(buffer, index, from) { node ->
          chromeRole(node) == "listItem" ||
            node.collectionItemInfo != null ||
            AccessibilityNodeInfoUtils.nodeIsListOrGridItem(node)
        }
      NavigationTarget.TARGET_HTML_ELEMENT_VISITED_LINK -> false
      else -> {
        val roles = ROLES[targetType]
        val matches: (AccessibilityNodeInfoCompat) -> Boolean =
          when (targetType) {
            NavigationTarget.TARGET_CONTROL -> { node -> isControl(node) }
            NavigationTarget.TARGET_HTML_ELEMENT_EDIT_FIELD -> { node ->
                node.isEditable || chromeRole(node) in EDIT_ROLES
              }
            NavigationTarget.TARGET_HTML_ELEMENT_FOCUSABLE_ITEM -> { node -> node.isFocusable }
            NavigationTarget.TARGET_HTML_ELEMENT_GRAPHIC -> { node ->
                chromeRole(node) in GRAPHIC_ROLES || Role.getRole(node) == Role.ROLE_IMAGE
              }
            else -> { node -> roles != null && chromeRole(node) in roles }
          }
        firstItemOf(buffer, index, from, matches = matches)
      }
    }

  /**
   * The level of heading [node], 0 for a heading without one, or -1 if it is no heading. Chromium
   * reports headings by their role and its description, such as "heading 2", and not always as
   * Android headings.
   */
  @JvmStatic
  fun headingLevel(node: AccessibilityNodeInfoCompat): Int {
    val chromeRole = AccessibilityNodeInfoUtils.getChromeRole(node)?.toString()
    // Chromium marks table headers as Android headings too; its role tells them apart.
    val heading =
      if (chromeRole.isNullOrEmpty()) AccessibilityNodeInfoUtils.isHeading(node)
      else chromeRole == "heading"
    if (!heading) return -1
    val description = node.roleDescription?.toString() ?: return 0
    return Regex("\\d").find(description)?.value?.toIntOrNull() ?: 0
  }

  private fun chromeRole(node: AccessibilityNodeInfoCompat): String? =
    AccessibilityNodeInfoUtils.getChromeRole(node)?.toString()

  /** Whether [node] is a control: something to act on other than a link. */
  private fun isControl(node: AccessibilityNodeInfoCompat): Boolean {
    val role = chromeRole(node)
    return role in CONTROL_ROLES || node.isEditable || node.isCheckable
  }

  private val BUTTON_ROLES = setOf("button", "toggleButton", "popUpButton", "menuButton")
  private val CHECK_ROLES = setOf("checkBox", "switch", "menuItemCheckBox", "toggleButton")
  private val RADIO_ROLES = setOf("radioButton", "menuItemRadio")
  private val EDIT_ROLES = setOf("textField", "searchBox", "textFieldWithComboBox", "spinButton")
  private val COMBO_ROLES =
    setOf("comboBoxSelect", "comboBoxMenuButton", "comboBoxGrouping", "textFieldWithComboBox", "listBox")
  private val GRAPHIC_ROLES = setOf("image", "svgRoot", "graphicsDocument", "graphicsSymbol", "figure")
  private val CONTROL_ROLES =
    BUTTON_ROLES + CHECK_ROLES + RADIO_ROLES + EDIT_ROLES + COMBO_ROLES +
      setOf("slider", "tab", "menuItem", "listBoxOption", "disclosureTriangle", "colorWell", "date", "dateTime", "inputTime")

  /** The Chromium roles that a move to each kind of web element stops at. */
  private val ROLES =
    mapOf(
      NavigationTarget.TARGET_LINK to setOf("link"),
      NavigationTarget.TARGET_HTML_ELEMENT_UNVISITED_LINK to setOf("link"),
      NavigationTarget.TARGET_HTML_ELEMENT_BUTTON to BUTTON_ROLES,
      NavigationTarget.TARGET_HTML_ELEMENT_CHECKBOX to CHECK_ROLES,
      NavigationTarget.TARGET_HTML_ELEMENT_RADIO to RADIO_ROLES,
      NavigationTarget.TARGET_HTML_ELEMENT_COMBOBOX to COMBO_ROLES,
    )

  /**
   * Whether the item at [index] is the first item inside a node that [matches], one of its own
   * nodes or one of the few nearest nodes holding it, that doesn't also hold the item at [from].
   */
  private fun firstItemOf(
    buffer: BrowseBuffer,
    index: Int,
    from: Int,
    levels: Int = MAX_HOLDING_LEVELS,
    matches: (AccessibilityNodeInfoCompat) -> Boolean,
  ): Boolean {
    val item = buffer.items[index]
    val candidates = listOf(item.node) + item.ancestors.asReversed().take(levels)
    val holder = candidates.firstOrNull { it != buffer.root && matches(it) } ?: return false
    if (holder == item.node) return true
    if (from >= 0 && buffer.items[from].ancestors.contains(holder)) return false
    return index == 0 || !buffer.items[index - 1].ancestors.contains(holder)
  }

  /** How many of the nodes holding an item are checked for the heading or container it starts. */
  private const val MAX_HOLDING_LEVELS = 4
}
