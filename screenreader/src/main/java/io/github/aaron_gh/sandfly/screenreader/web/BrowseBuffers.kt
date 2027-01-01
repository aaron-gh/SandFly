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
import android.os.Build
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
import java.util.function.Consumer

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
  @VisibleForTesting const val MAX_NODES = 200_000

  /** Longest a read of a whole page on the main thread takes, as for a list of its links. */
  private const val WHOLE_READ_MS = 2000L

  /**
   * Longest a read on the main thread takes, as the first read of a page that a move or touch
   * waits for: the start of the page, with the rest read off the main thread after.
   */
  private const val QUICK_READ_MS = 80L

  /** Characters of a node's own text from which it is one item, without reading inside it. */
  private const val LONG_TEXT = 2000

  /** Most nodes looked at in a block of long text for links and other controls. */
  private const val MAX_NEAR_NODES = 24

  /** Deepest node read below the page. */
  private const val MAX_DEPTH = 80

  /** Most parents read to find the page that a node is on. */
  private const val MAX_PAGE_LEVELS = 80

  private const val WEB_VIEW_CLASS = "android.webkit.WebView"

  private val buffers = HashMap<Int, BrowseBuffer>()
  private val stale = HashSet<Int>()

  /**
   * The windows whose page scrolled after the read of its buffer began, with the count of changes
   * at the scroll: where the buffer has its items on the screen is out of date until a read that
   * began after the scroll ends.
   */
  private val scrolledAt = HashMap<Int, Int>()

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

  /** How long each window's page took to read last, which spaces out reads of large pages. */
  private val readTimes = HashMap<Int, Long>()

  /** A move that waits for more of a page to be read than its start. */
  fun interface PendingMove {
    /** Runs the move; [lastChance] once the read has ended, when it waits no more. */
    fun run(lastChance: Boolean)
  }

  /** The moves, in order, that wait for more of the page in [pendingWindow] to be read. */
  private val pendingMoves = ArrayList<PendingMove>()
  private var pendingWindow = -1

  /** Whether waiting moves are running, whose own focus changes keep the rest waiting. */
  private var runningPendingMoves = false

  /** How often a read in progress gives waiting moves the items read so far. */
  private const val READ_PROGRESS_MS = 200L

  /**
   * Items that SandFly focused, whose focus events have not come yet. A late event for one of them
   * leaves browse mode's position at the item focused since.
   */
  private val focusEventsDue = LinkedHashSet<AccessibilityNodeInfoCompat>()
  private const val MAX_FOCUS_EVENTS_DUE = 8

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
    if (node != null) notePlace(node)
    GeckoScroll.cancel()
  }

  /**
   * As [noteFocused], for [node], the item at [index] of [buffer] or the node the page drew in its
   * place, which isn't in [buffer].
   */
  @JvmStatic
  fun noteFocused(node: AccessibilityNodeInfoCompat, buffer: BrowseBuffer, index: Int) {
    noteFocused(node)
    val item = buffer.items.getOrNull(index) ?: return
    lastPlace =
      Place(buffer.root, index, item.text, BrowseRoles.of(item.node), node.takeUnless { it == item.node })
  }

  /**
   * Where browse mode's focused item was on its page, by its index, text and role: a page that
   * replaces its nodes, as a long list does while it loads, is read again with new nodes, in which
   * the item is found again by these.
   */
  private class Place(
    val root: AccessibilityNodeInfoCompat,
    val index: Int,
    val text: String,
    val role: String?,
    val replacement: AccessibilityNodeInfoCompat? = null,
  )

  private var lastPlace: Place? = null

  private fun notePlace(node: AccessibilityNodeInfoCompat) {
    val buffer = buffers[node.windowId] ?: return
    val index = buffer.itemIndex(node)
    if (index < 0) return
    lastPlace = Place(buffer.root, index, buffer.items[index].text, BrowseRoles.of(node))
  }

  /** [placeIn]'s answer when the place is known but not read yet in a buffer read only in part. */
  const val PLACE_NOT_READ_YET = -2

  /**
   * The index in [buffer] of the item browse mode was on when its node isn't in [buffer], as after
   * the page replaced its nodes: the item with the same text and role nearest to where it was, or,
   * with [settled] (no more of the page to come), the item at its old index. [PLACE_NOT_READ_YET]
   * if [buffer] is in part and has no such item yet, or an item not read yet could be nearer than
   * the one found, as when a menu lists an item early on and again further down. -1 with no place
   * on this page.
   */
  @JvmStatic
  fun placeIn(buffer: BrowseBuffer, settled: Boolean): Int {
    val place = lastPlace ?: return -1
    if (place.root != buffer.root || buffer.size == 0) return -1
    if (place.text.isNotBlank()) {
      var best = -1
      var bestDistance = Int.MAX_VALUE
      for (i in buffer.scope) {
        val item = buffer.items[i]
        if (item.text != place.text || BrowseRoles.of(item.node) != place.role) continue
        val distance = kotlin.math.abs(i - place.index)
        if (distance < bestDistance) {
          best = i
          bestDistance = distance
        }
      }
      // A read in part holds the items before the place first: an earlier copy of the item, such
      // as one listed under a menu's featured items, is taken only once no item still to be read
      // can be nearer to the place (SandFly#553).
      if (best >= 0) {
        val nearest = settled || bestDistance <= unreadDistance(buffer.size, place.index)
        return if (nearest) best else PLACE_NOT_READ_YET
      }
    }
    if (!settled) return PLACE_NOT_READ_YET
    return place.index.coerceIn(buffer.scope.first, buffer.scope.last)
  }

  /** The least distance from [index] of an item not read yet, after the first [read] items. */
  private fun unreadDistance(read: Int, index: Int): Int = maxOf(0, read - index)

  /**
   * The buffer of the page that browse mode's place is on, in window [windowId], for when its item's
   * node is gone; null if the place is on no page there.
   */
  @JvmStatic
  fun bufferOfPlace(windowId: Int): BrowseBuffer? {
    val buffer = buffers[windowId] ?: return null
    return if (lastPlace?.root == buffer.root && buffer.size > 0) buffer else null
  }

  /**
   * Marks the page in window [windowId] as changed, as when an item that a move goes to is gone,
   * and has it read again off the main thread at once, rather than after the wait that gathers a
   * burst of changes into one read.
   */
  @JvmStatic
  fun markPageChanged(windowId: Int) {
    if (windowId !in buffers) return
    stale.add(windowId)
    changes[windowId] = (changes[windowId] ?: 0) + 1
    readAtOnce(windowId)
  }

  /**
   * Notes that SandFly set accessibility focus on [node], by any command, such as a place marker,
   * a list or a search: browse mode moves on from its item. The page itself keeps the item that
   * was focused on it.
   */
  @JvmStatic
  fun onFocusSet(node: AccessibilityNodeInfoCompat, byTouch: Boolean) {
    dropPendingMove()
    focusEventsDue.remove(node)
    focusEventsDue.add(node)
    if (focusEventsDue.size > MAX_FOCUS_EVENTS_DUE) focusEventsDue.remove(focusEventsDue.first())
    val buffer = buffers[node.windowId]
    if (buffer == null || buffer.size == 0) {
      focusedItem = null
      return
    }
    if (node == buffer.root) return
    val item = itemFor(node)
    focusedItem = if (buffer.indexOf(item) >= 0) item else null
    focusedItem?.let(::notePlace)
    // Gecko shows no item that gets focus: its page scrolls to it, as for a list's or a place
    // marker's item. A touched item is on screen already.
    if (!byTouch && BrowseRoles.isGecko(node)) GeckoScroll.show(node, buffer.root)
  }

  /**
   * Whether a focus event for [node] comes late: for an item that SandFly focused before the item
   * it focused since, as when the page reports a move's focus after the next move.
   */
  @JvmStatic
  fun isLateFocusEvent(node: AccessibilityNodeInfoCompat): Boolean {
    if (!focusEventsDue.remove(node)) return false
    val current = focusedItem ?: return false
    return itemFor(node) != current
  }

  /** The page item just focused, if its event is still on the way and the app confirms focus. */
  @JvmStatic
  fun unreportedBackwardPivot(buffer: BrowseBuffer): AccessibilityNodeInfoCompat? {
    val item = focusedItem ?: return null
    if (item !in focusEventsDue) return null
    // At the first item the move should wrap as usual.
    val index = buffer.itemIndex(item)
    if (index !in buffer.scope || index == buffer.scope.first) return null
    return item.takeIf { it.refresh() && it.isAccessibilityFocused }
  }

  /** Whether [node] is an item of a page's browse buffer itself, not only inside one. */
  @JvmStatic
  fun isItem(node: AccessibilityNodeInfoCompat): Boolean =
    buffers[node.windowId]?.isItem(node) == true

  /**
   * The whole browse buffer of the page in the window with [windowRoot], read again at once if the
   * last read was partial or older than a change; null if the window shows no page.
   */
  @JvmStatic
  fun wholeBufferIn(windowRoot: AccessibilityNodeInfoCompat): BrowseBuffer? {
    val windowId = windowRoot.windowId
    val buffer = buffers[windowId]
    val page = buffer?.root?.takeIf { it.refresh() } ?: findPage(windowRoot) ?: return null
    if (buffer != null &&
        buffer.root == page &&
        buffer.complete &&
        buffer.size > 0 &&
        windowId !in stale) {
      return buffer
    }
    return read(page, SystemClock.uptimeMillis() + WHOLE_READ_MS).also {
      if (!it.complete) markChanged(windowId)
    }
  }

  /**
   * The first item of the page in the window with [windowRoot], or of the dialog shown on it; null
   * if the window shows no page.
   */
  @JvmStatic
  fun firstItemIn(windowRoot: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    val buffer =
      buffers[windowRoot.windowId]?.takeIf { it.size > 0 && it.root.refresh() }
        ?: findPage(windowRoot)?.let(::quickRead)
        ?: return null
    if (buffer.size == 0) return null
    return buffer.items[buffer.scope.first].node
  }

  /** Whether [node] is on a page whose whole browse buffer is read. */
  @JvmStatic
  fun hasWholeBuffer(node: AccessibilityNodeInfoCompat): Boolean {
    val buffer = bufferFor(node) ?: return false
    return buffer.complete && buffer.size > 0
  }

  /** The item of [node]'s page after the one [node] is, or is in, or before it if not [forward]. */
  @JvmStatic
  fun step(node: AccessibilityNodeInfoCompat, forward: Boolean): AccessibilityNodeInfoCompat? {
    val buffer = bufferFor(node) ?: return null
    val found = buffer.indexOf(node)
    val from = if (buffer.isAtOrInside(node, found)) found else found - 1
    val index = buffer.next(from, forward) { true }
    return if (index < 0) null else buffer.items[index].node
  }

  /**
   * The item of the page with [scrolled] that is in view after the user scrolled it: the first
   * item from the top of the view if the page moved on [forward], or the last one to its bottom.
   * Null off pages, or if the page changed so that the buffer's items are gone.
   */
  @JvmStatic
  fun itemInView(scrolled: AccessibilityNodeInfoCompat, forward: Boolean): AccessibilityNodeInfoCompat? {
    val buffer = bufferFor(scrolled) ?: return null
    if (buffer.size == 0 || !buffer.root.refresh()) return null
    val view = Rect()
    buffer.root.getBoundsInScreen(view)
    if (view.isEmpty) return null
    val scope = buffer.scope
    // Items are in page order, top to bottom: the first one whose top is in view or below it.
    var low = scope.first
    var high = scope.last + 1
    while (low < high) {
      val middle = (low + high) / 2
      val place = placeOf(buffer.items[middle].node) ?: return null
      if (place.bottom <= view.top) low = middle + 1 else high = middle
    }
    // low: the first item reaching into the view or below it.
    var last: AccessibilityNodeInfoCompat? = null
    for (i in low..scope.last) {
      val node = buffer.items[i].node
      val place = placeOf(node) ?: return null
      if (place.top >= view.bottom) break
      if (forward) {
        // The first item whose top is in view; an item cut at the top only if none is.
        if (place.top >= view.top) return node
        if (last == null) last = node
      } else {
        // The last item whose bottom is in view.
        if (place.bottom <= view.bottom) last = node else if (last == null) last = node
      }
      if (i - low > MAX_VIEW_ITEMS) break
    }
    return last
  }

  /** Most items read in a view to find the one to focus after a scroll. */
  private const val MAX_VIEW_ITEMS = 400

  /**
   * Where [node] is now on the screen, unclipped: Chromium clips an item outside the page's view to
   * the view's edge and reports where it is in extras; Gecko reports where it is.
   */
  private fun placeOf(node: AccessibilityNodeInfoCompat): Rect? =
    if (node.refresh()) unclippedBoundsOf(node) else null

  /** Where [node] was on the screen when it was read, unclipped as [placeOf] says. */
  private fun unclippedBoundsOf(node: AccessibilityNodeInfoCompat): Rect {
    val place = Rect()
    node.getBoundsInScreen(place)
    val extras = node.extras
    if (extras.containsKey(UNCLIPPED_TOP_KEY) && extras.containsKey(UNCLIPPED_BOTTOM_KEY)) {
      place.top = extras.getInt(UNCLIPPED_TOP_KEY)
      place.bottom = extras.getInt(UNCLIPPED_BOTTOM_KEY)
    }
    return place
  }

  /**
   * Whether [run], the text of [node], starts a line of its own after [before], the text of the
   * runs before it on its line, the last of which with text is [last]: it is below [last] on the
   * screen, or beside it with a gap, with no space between their texts, as the lines of an email
   * in blocks of their own and cards in a row are. Bold words and other runs of one line are not, nor is text that wraps onto the next line,
   * which wraps at a space, or anywhere in scripts written without spaces, such as Chinese.
   */
  private fun startsLine(
    before: CharSequence,
    last: AccessibilityNodeInfoCompat?,
    run: String,
    node: AccessibilityNodeInfoCompat,
  ): Boolean {
    if (last == null || before.isEmpty() || run.isEmpty()) return false
    val end = Character.codePointBefore(before, before.length)
    val start = Character.codePointAt(run, 0)
    if (isSpace(end) || isSpace(start) || end in WRAP_AFTER) return false
    if (wrapsAnywhere(end) || wrapsAnywhere(start)) return false
    val above = unclippedBoundsOf(last)
    val below = unclippedBoundsOf(node)
    // A node outside the page's view that the page gives no unclipped place for has no height.
    if (above.height() <= 0 || below.height() <= 0) return false
    // Side by side with a gap wider than half a line between them, as cards in a row or the two
    // ends of a flex row are, in either direction. Runs of one line touch.
    val gap = maxOf(below.left - above.right, above.left - below.right)
    if (gap > maxOf(above.height(), below.height()) / 2) return true
    return below.top >= above.bottom - SAME_LINE_OVERLAP_PX
  }

  private fun isSpace(codePoint: Int): Boolean =
    Character.isWhitespace(codePoint) || Character.isSpaceChar(codePoint)

  /** Characters after which text can wrap onto the next line with no space. */
  private val WRAP_AFTER = setOf('-'.code, '/'.code, 0x00AD, 0x2010, 0x2013, 0x2014)

  /** Whether text wraps anywhere around [codePoint], as in scripts written without spaces. */
  private fun wrapsAnywhere(codePoint: Int): Boolean =
    try {
      Character.UnicodeScript.of(codePoint) in NO_SPACE_SCRIPTS
    } catch (e: IllegalArgumentException) {
      false
    }

  private val NO_SPACE_SCRIPTS =
    setOf(
      Character.UnicodeScript.HAN,
      Character.UnicodeScript.HIRAGANA,
      Character.UnicodeScript.KATAKANA,
      Character.UnicodeScript.BOPOMOFO,
      Character.UnicodeScript.THAI,
      Character.UnicodeScript.LAO,
      Character.UnicodeScript.KHMER,
      Character.UnicodeScript.MYANMAR,
      Character.UnicodeScript.TIBETAN,
    )

  /** How far a run can reach into the line below the run before it and still be on its line. */
  private const val SAME_LINE_OVERLAP_PX = 4

  private const val UNCLIPPED_TOP_KEY = "AccessibilityNodeInfo.unclippedTop"
  private const val UNCLIPPED_BOTTOM_KEY = "AccessibilityNodeInfo.unclippedBottom"

  /** [tableMove]'s answer when the item it moves from is in no table's cell. */
  const val NOT_IN_TABLE = -2

  /**
   * The item that a move to the next row, or the next column if not [byRow], [forward] or back
   * from the item at [from] goes to: the first item of the cell in the same column of the next
   * row, or the next cell of the same row. -1 at the table's edge, or [NOT_IN_TABLE].
   */
  @JvmStatic
  fun tableMove(buffer: BrowseBuffer, from: Int, byRow: Boolean, forward: Boolean): Int {
    val grid = gridOf(buffer, from) ?: return NOT_IN_TABLE
    val step = if (forward) 1 else -1
    if (byRow) {
      val next = grid.rows.getOrNull(grid.row + step) ?: return -1
      return next[minOf(grid.column, next.size - 1)].second
    }
    return grid.rows[grid.row].getOrNull(grid.column + step)?.second ?: -1
  }

  /** Which edge [tableEdge] goes to: of the row, of the column, or of the whole table. */
  const val EDGE_OF_ROW = 0
  const val EDGE_OF_COLUMN = 1
  const val EDGE_OF_TABLE = 2

  /**
   * The item that a move to the last cell, or the first if not [forward], of the row, column or
   * table ([edge]) that the item at [from] is in goes to; -1 if it is there already, or
   * [NOT_IN_TABLE].
   */
  @JvmStatic
  fun tableEdge(buffer: BrowseBuffer, from: Int, edge: Int, forward: Boolean): Int {
    val grid = gridOf(buffer, from) ?: return NOT_IN_TABLE
    val rows = grid.rows
    val target =
      when (edge) {
        EDGE_OF_ROW -> {
          val cells = rows[grid.row]
          if (forward) cells.last() else cells.first()
        }
        EDGE_OF_COLUMN -> {
          val cells = if (forward) rows.last() else rows.first()
          cells[minOf(grid.column, cells.size - 1)]
        }
        else -> if (forward) rows.last().last() else rows.first().first()
      }
    return if (target.first == grid.cell) -1 else target.second
  }

  /** A table's rows of cells, each cell with its first item, and where an item's cell is. */
  private class Grid(
    val rows: List<List<Pair<AccessibilityNodeInfoCompat, Int>>>,
    val cell: AccessibilityNodeInfoCompat,
    val row: Int,
    val column: Int,
  )

  /** The table that the item at [from] is in, or null if it is in no table's cell. */
  private fun gridOf(buffer: BrowseBuffer, from: Int): Grid? {
    if (from !in 0 until buffer.size) return null
    val cell = cellOf(buffer.items[from]) ?: return null
    val table = buffer.items[from].ancestors.lastOrNull { chromeRole(it) in TABLE_ROLES } ?: return null
    // The table's rows of cells, each cell with its first item, in page order.
    val rows = ArrayList<MutableList<Pair<AccessibilityNodeInfoCompat, Int>>>()
    val rowNodes = ArrayList<AccessibilityNodeInfoCompat?>()
    for (i in 0 until buffer.size) {
      val item = buffer.items[i]
      if (!item.ancestors.contains(table)) continue
      val itemCell = cellOf(item) ?: continue
      val row = item.ancestors.lastOrNull { chromeRole(it) == "row" }
      val cells =
        if (rows.isNotEmpty() && rowNodes.last() == row) rows.last()
        else ArrayList<Pair<AccessibilityNodeInfoCompat, Int>>().also {
          rows.add(it)
          rowNodes.add(row)
        }
      if (cells.none { it.first == itemCell }) cells.add(itemCell to i)
    }
    val row = rows.indexOfFirst { cells -> cells.any { it.first == cell } }
    if (row < 0) return null
    return Grid(rows, cell, row, rows[row].indexOfFirst { it.first == cell })
  }

  /**
   * The links that the user activated, by their target, which make them visited links: Chromium
   * reports no link as visited. Kept for as long as SandFly runs, not saved.
   */
  private val visitedTargets = HashSet<String>()

  /** Notes that [node], a link of a page, was activated, so that it counts as visited. */
  @JvmStatic
  fun noteActivated(node: AccessibilityNodeInfoCompat) {
    targetOf(node)?.let { visitedTargets.add(it) }
  }

  private fun targetOf(node: AccessibilityNodeInfoCompat): String? =
    node.extras.getCharSequence(TARGET_URL_KEY)?.toString()?.takeIf { it.isNotEmpty() }

  private const val TARGET_URL_KEY = "AccessibilityNodeInfo.targetUrl"

  /** The table cell that [item] is in, or is. */
  private fun cellOf(item: BrowseItem): AccessibilityNodeInfoCompat? =
    (item.ancestors + item.node).lastOrNull { chromeRole(it) in CELL_ROLES }

  /** Chromium roles of a table's cells, headers included. */
  private val CELL_ROLES = setOf("cell", "gridCell", "columnHeader", "rowHeader")

  /** An entry of a list of a page's headings, links or other items, and the item it goes to. */
  class ListEntry(@JvmField val item: AccessibilityNodeInfoCompat, @JvmField val text: String)

  /**
   * The items of [buffer] that a move to [targetType] stops at, in page order, each with its text:
   * a landmark or table by its name, or its first item's text without one.
   */
  @JvmStatic
  fun listOf(buffer: BrowseBuffer, targetType: Int): List<ListEntry> {
    val entries = ArrayList<ListEntry>()
    for (i in 0 until buffer.size) {
      val holder = holderOf(buffer, i, -1, targetType) ?: continue
      val item = buffer.items[i]
      val text =
        if (holder == item.node) item.text.ifBlank { textOf(item.node) }.ifBlank { labelOf(item.node) }
        else nameOf(holder).ifBlank { item.text }
      if (text.isNotBlank()) entries.add(ListEntry(item.node, text.trim()))
    }
    return entries
  }

  /** The label of [node], such as an empty text field's: its label's text, or its hint. */
  private fun labelOf(node: AccessibilityNodeInfoCompat): String =
    listOf(node.labeledBy?.text, node.labeledBy?.contentDescription, node.hintText, node.roleDescription)
      .firstOrNull { !it.isNullOrBlank() }
      ?.toString()
      .orEmpty()

  /** The name of a container such as a landmark or table, with what it is, as "Main, region". */
  private fun nameOf(node: AccessibilityNodeInfoCompat): String {
    val name =
      listOf(node.contentDescription, node.text, node.containerTitle, node.paneTitle)
        .firstOrNull { !it.isNullOrBlank() }
        ?.toString()
        .orEmpty()
    val role = node.roleDescription?.toString().orEmpty()
    return listOf(name, role).filter { it.isNotBlank() }.joinToString(", ")
  }

  /**
   * The item browse mode moves from: [focusedItem] if it is on the same page as [focused], the
   * accessibility focus, which can lag behind a move that SandFly just made; otherwise [focused].
   */
  @JvmStatic
  fun pivotFor(focused: AccessibilityNodeInfoCompat, buffer: BrowseBuffer): AccessibilityNodeInfoCompat {
    val item = focusedItem ?: return focused
    if (buffer.indexOf(item) >= 0) return item
    // The page drew the item again as a new node, and accessibility focus is left on the page or
    // on no item of it: the move finds the item again by its place.
    val placeHere = lastPlace?.root == buffer.root && item.windowId == buffer.root.windowId
    return if (placeHere && (focused == buffer.root || buffer.indexOf(focused) < 0)) item else focused
  }

  /**
   * The browse buffer's item that [node] is part of, such as the heading that holds a run of its
   * text; [node] itself if it is no page's or no item's.
   */
  @JvmStatic
  fun itemFor(node: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat {
    val buffer = buffers[node.windowId] ?: return node
    val index = buffer.indexOf(node)
    if (index < 0 || !buffer.isAtOrInside(node, index)) return node
    return buffer.items[index].node
  }

  /**
   * The node that the page now draws in place of the item at [index] of [buffer], which is gone
   * from the page: the node at the item's place in the page's tree, if it has the item's role and
   * text. Null if there is none, as where the page has changed more than its nodes.
   */
  @JvmStatic
  fun findAgain(buffer: BrowseBuffer, index: Int): AccessibilityNodeInfoCompat? {
    val item = buffer.items.getOrNull(index) ?: return null
    if (item.path.isEmpty() || !buffer.root.refresh()) return null
    var node = buffer.root
    for (level in 0 until item.path.size - 1) {
      val i = item.path[level]
      val child = if (i < node.childCount) node.getChild(i) else null
      // Rows may have moved while a button was redrawn. Prefer the same row if
      // the page still has it directly under the same list.
      val row = item.ancestors.getOrNull(level + 1)
      if (row != null && row != child && item.ancestors[level] == node && chromeRole(node) == "list") {
        @Suppress("DEPRECATION") // Leave the buffer's copy alone.
        val current = AccessibilityNodeInfoCompat.obtain(row)
        if (current.refresh() && current.parent == node && chromeRole(current) == chromeRole(row)) {
          node = current
          continue
        }
      }
      node = child ?: return null
    }
    // The page may have added or removed items before it, as a menu does while its sections load:
    // the item is looked for among the nodes near its old place too.
    val parent = node
    val last = item.path.last()
    val count = parent.childCount
    for (offset in 0..MAX_SIBLINGS_AWAY) {
      for (i in if (offset == 0) intArrayOf(last) else intArrayOf(last + offset, last - offset)) {
        if (i < 0 || i >= count) continue
        val candidate = parent.getChild(i) ?: continue
        if (chromeRole(candidate) == chromeRole(item.node) &&
            textOf(candidate) == textOf(item.node)) {
          // A list can move another row's identically labelled button into this slot.
          // Focusing a stop already in the buffer would resume from that other row.
          val known = buffer.itemIndex(candidate)
          return candidate.takeIf { known < 0 || known == index }
        }
      }
    }
    return null
  }

  /** How far from its old place among its parent's children a drawn-again item is looked for. */
  private const val MAX_SIBLINGS_AWAY = 8

  /**
   * The heading that browse mode's item [node] is in or holds, where [node] isn't a heading
   * itself: the heading around a link, or inside a link around it. Null for any other node.
   */
  @JvmStatic
  fun headingOf(node: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    val buffer = buffers[node.windowId]
    val index = buffer?.itemIndex(node) ?: -1
    if (buffer == null || index < 0) return headingOfLink(node)
    val item = buffer.items[index]
    if (item.node != node || headingLevel(node) >= 0) return null
    item.headingInside?.let { return it }
    return item.ancestors.asReversed().take(MAX_HOLDING_LEVELS).firstOrNull {
      it != buffer.root && headingLevel(it) >= 0
    }
  }

  /**
   * The heading around or inside [node] if it is a link, found from its parent and children, for
   * a page that browse mode hasn't read yet. Null otherwise.
   */
  private fun headingOfLink(node: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    if (chromeRole(node) != "link") return null
    node.parent?.takeIf { headingLevel(it) >= 0 }?.let { return it }
    for (i in 0 until minOf(node.childCount, MAX_LINK_CHILDREN)) {
      node.getChild(i)?.takeIf { headingLevel(it) >= 0 }?.let { return it }
    }
    return null
  }

  /** Most children of a link looked at for a heading inside it. */
  private const val MAX_LINK_CHILDREN = 3

  /** The item a move by heading just went to, and the whole text of its heading, to say. */
  private var wholeHeadingItem: AccessibilityNodeInfoCompat? = null
  private var wholeHeadingText: String? = null
  private var wholeHeadingUntil = 0L

  /**
   * Notes that the move about to focus [node], the item at [index] of [buffer], went there by
   * heading: where the heading holds other items too, such as links beside its text, [node] says
   * the text of the whole heading. Null [node] forgets it.
   */
  @JvmStatic
  fun sayWholeHeadingFor(node: AccessibilityNodeInfoCompat?, buffer: BrowseBuffer, index: Int) {
    wholeHeadingItem = null
    wholeHeadingText = null
    if (node == null) return
    val item = buffer.items.getOrNull(index) ?: return
    if (headingLevel(item.node) >= 0) return
    val heading =
      item.headingInside
        ?: item.ancestors.asReversed().take(MAX_HOLDING_LEVELS).firstOrNull {
          it != buffer.root && headingLevel(it) >= 0
        }
        ?: return
    if (heading == item.headingInside) return
    val parts = ArrayList<String>()
    for (i in index until buffer.items.size) {
      val other = buffer.items[i]
      if (other.node != heading && !other.ancestors.contains(heading)) break
      if (other.text.isNotBlank()) parts.add(other.text.trim())
    }
    if (parts.size < 2) return
    wholeHeadingItem = node
    wholeHeadingText = parts.joinToString(" ")
    wholeHeadingUntil = SystemClock.uptimeMillis() + WHOLE_HEADING_MS
  }

  /** The whole text of the heading that a move by heading just went to [node] in, or null. */
  @JvmStatic
  fun wholeHeadingOf(node: AccessibilityNodeInfoCompat): String? {
    val item = wholeHeadingItem ?: return null
    if (SystemClock.uptimeMillis() > wholeHeadingUntil || item != node) return null
    return wholeHeadingText
  }

  /** How long after a move by heading its item says the whole heading. */
  private const val WHOLE_HEADING_MS = 3000L

  /**
   * The text of the item that [node] starts, where the item is runs of text read as one line, such
   * as the text before a link with bold words in it; null for any other node.
   */
  @JvmStatic
  fun lineOfRuns(node: AccessibilityNodeInfoCompat): String? {
    val buffer = buffers[node.windowId] ?: return null
    val index = buffer.itemIndex(node)
    if (index < 0) return null
    val item = buffer.items[index]
    return if (item.node == node && item.runs.isNotEmpty()) item.text else null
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
    // A node of a page read already: reading every parent up to the window's root took up to
    // 300 ms on each move in a large page.
    buffers[node.windowId]?.let { if (it.size > 0 && it.holds(node)) return it.root }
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

  /**
   * Clears Android's cache of a node and the nodes inside it. Gecko sends no event that clears the
   * cache when part of a page is shown or hidden, so a page of Firefox is read past it.
   */
  fun interface CacheClearer {
    fun clearSubtree(node: AccessibilityNodeInfoCompat)
  }

  @JvmStatic var cacheClearer: CacheClearer? = null

  /** Clears the cache of [page] if Gecko shows it, so that it is read as it is now. */
  private fun clearCacheOfGeckoPage(page: AccessibilityNodeInfoCompat) {
    if (BrowseRoles.isGecko(page)) cacheClearer?.clearSubtree(page)
  }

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
   * The buffer of the page in [window], read if it hasn't been or only stale, or null if no page
   * in it is known. A window not searched yet is searched off the main thread: reading its nodes
   * here held up touches in windows without pages by up to 850 ms.
   */
  @JvmStatic
  fun bufferIn(window: AccessibilityWindowInfo): BrowseBuffer? {
    val windowId = window.id
    if (windowId !in buffers) {
      val found = foundPages.remove(windowId)
      if (found == null) {
        searchForPage(window)
        return null
      }
      quickRead(found)
    }
    return bufferIn(windowId)
  }

  /** Windows whose page search is running. */
  private val searching = HashSet<Int>()

  /**
   * Pages that the search found, by window, read on the first touch there. They are not read
   * before: a WebView read while its page loads can stay empty to accessibility services after.
   */
  private val foundPages = HashMap<Int, AccessibilityNodeInfoCompat>()

  /** Searches [window] for a page off the main thread, unless it was searched just now. */
  private fun searchForPage(window: AccessibilityWindowInfo) {
    val windowId = window.id
    if (windowId in buffers || windowId in foundPages || windowId in searching) return
    val searched = noPage[windowId]
    if (searched != null && SystemClock.uptimeMillis() - searched < NO_PAGE_MS) return
    searching.add(windowId)
    pageFinder.execute {
      val page =
        try {
          window.root?.let { findPage(AccessibilityNodeInfoCompat.wrap(it)) }
        } catch (e: RuntimeException) {
          LogUtils.w(TAG, "Could not search for a page: %s", e)
          null
        }
      mainHandler.post {
        if (!searching.remove(windowId)) return@post // Cleared meanwhile.
        if (page == null) {
          noPage[windowId] = SystemClock.uptimeMillis()
        } else if (windowId !in buffers) {
          noPage.remove(windowId)
          LogUtils.d(TAG, "Page found in window %d: %s", windowId, page)
          foundPages[windowId] = page
        }
      }
    }
  }

  /** Searches windows for pages, off the main thread. */
  private val pageFinder =
    Executors.newSingleThreadExecutor { runnable ->
      Thread(runnable, "BrowsePageFinder").apply { isDaemon = true }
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

  /**
   * Whether [buffer], of the page in window [windowId], has the item at [x], [y] where the page
   * shows it now, so that a touch there can go by the buffer. After the page scrolled, such as to
   * a heading that a link on it goes to, the buffer has its items where they were until the page is
   * read again, which takes seconds on a long page: the item that the buffer has at [x], [y] is
   * read from the page, and must be where it was. Nothing there counts as out of date.
   */
  @JvmStatic
  fun isPlaceCurrent(windowId: Int, buffer: BrowseBuffer, x: Float, y: Float): Boolean {
    if (windowId !in scrolledAt) return true
    // The read that the scroll started begins now, rather than after its wait.
    readAtOnce(windowId)
    val index = buffer.itemAt(x, y, /* distancePx= */ 0f, 0, 0)
    if (index < 0) return false
    val item = buffer.items[index]
    // An item of several runs of text has their bounds together, which no node of it has.
    if (item.runs.isNotEmpty()) return false
    return try {
      if (!item.node.refresh()) return false
      val now = Rect()
      item.node.getBoundsInScreen(now)
      now == item.bounds
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Could not read a web item again: %s", e)
      false
    }
  }

  private fun bufferIn(windowId: Int): BrowseBuffer? {
    val buffer = buffers[windowId] ?: return null
    val current =
      if (buffer.size == 0) {
        if (!buffer.root.refresh()) {
          buffers.remove(windowId)
          stale.remove(windowId)
          scrolledAt.remove(windowId)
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
          if (event.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED) {
            scrolledAt[windowId] = changes[windowId] ?: 0
          }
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
        foundPages.clear()
      }
      AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
        noPage.remove(event.windowId)
        foundPages.remove(event.windowId)
        // Searched now, so that the first touch on its page finds it known.
        event.source?.window?.let(::searchForPage)
      }
      AccessibilityEvent.TYPE_VIEW_CLICKED ->
        // A link clicked by any means, such as Android's double tap, counts as visited.
        if (event.windowId in buffers) {
          event.source?.let { noteActivated(AccessibilityNodeInfoCompat.wrap(it)) }
        }
      else -> {}
    }
  }

  /** Notes a change in window [windowId], whose page is then read again off the main thread. */
  private fun markChanged(windowId: Int) {
    stale.add(windowId)
    changes[windowId] = (changes[windowId] ?: 0) + 1
    if (reading.add(windowId)) scheduleRead(windowId, readDelay(windowId))
  }

  /** Reads waiting for their delay to pass, by window, which a move that needs the page starts. */
  private val scheduledReads = HashMap<Int, Runnable>()

  /** Reads the page in window [windowId] again after [delayMs], unless a move starts it sooner. */
  private fun scheduleRead(windowId: Int, delayMs: Long) {
    val read = Runnable {
      scheduledReads.remove(windowId)
      startRead(windowId)
    }
    scheduledReads[windowId] = read
    mainHandler.postDelayed(read, delayMs)
  }

  /**
   * Reads the page in window [windowId] at once: starts a read that waits for its delay, which is
   * as long as the last read of the page took, 8 seconds on a long menu (SandFly#549), or a new
   * read if none is running. A read that is running already goes on.
   */
  private fun readAtOnce(windowId: Int) {
    val scheduled = scheduledReads.remove(windowId)
    if (scheduled != null) {
      mainHandler.removeCallbacks(scheduled)
      mainHandler.post { startRead(windowId) }
    } else if (reading.add(windowId)) {
      mainHandler.post { startRead(windowId) }
    }
  }

  /** How long after a change a page is read again: longer for a page that takes long to read. */
  private fun readDelay(windowId: Int): Long = maxOf(READ_DELAY_MS, readTimes[windowId] ?: 0L)

  /**
   * Runs [move] once the whole page in window [windowId] is read, for a move past the part read
   * so far. A later move, or focus set by anything else, drops it.
   */
  @JvmStatic
  fun afterWholeRead(windowId: Int, move: PendingMove) {
    if (pendingWindow != windowId) clearPendingMoves()
    pendingMoves.add(move)
    pendingWindow = windowId
    readAtOnce(windowId)
  }

  /**
   * Backward entry waits for the read to finish, even if it cannot read the whole page. A read
   * that stopped at its limit on a page that hasn't changed since is final: use it at once.
   */
  @JvmStatic
  fun afterPageEnd(page: AccessibilityNodeInfoCompat, move: Consumer<BrowseBuffer>) {
    val windowId = page.windowId
    val buffer = buffers[windowId]
    if (
      buffer != null && buffer.root == page && buffer.size > 0 && !buffer.complete &&
        windowId !in stale && windowId !in reading
    ) {
      clearPendingMoves()
      move.accept(buffer)
      return
    }
    afterWholeRead(windowId, PageEnd(page, move))
  }

  private class PageEnd(
    val page: AccessibilityNodeInfoCompat,
    val move: Consumer<BrowseBuffer>,
  ) : PendingMove {
    override fun run(lastChance: Boolean) {
      val buffer = buffers[page.windowId] ?: return
      // Like other waiting moves, use what the reader got if it hit its limit or lost nodes.
      if (lastChance && buffer.root == page && buffer.size > 0) move.accept(buffer)
    }
  }

  /** Whether moves wait for more of a page to be read. */
  @JvmStatic
  fun hasPendingMoves(): Boolean = pendingMoves.isNotEmpty()

  /**
   * Drops the moves waiting for a page's read, as when focus moves some other way or a different
   * move comes. Not while they run.
   */
  @JvmStatic
  fun dropPendingMove() {
    if (runningPendingMoves) return
    clearPendingMoves()
  }

  private fun clearPendingMoves() {
    pendingMoves.clear()
    pendingWindow = -1
    waitingPart = null
  }

  /**
   * Runs the moves waiting in window [windowId], in order, until one waits again for more of the
   * page, which the moves after it then wait behind.
   */
  private fun runPendingMoves(windowId: Int, lastChance: Boolean) {
    if (pendingWindow != windowId || pendingMoves.isEmpty()) return
    val moves = ArrayList(pendingMoves)
    clearPendingMoves()
    runningPendingMoves = true
    try {
      for ((i, move) in moves.withIndex()) {
        move.run(lastChance)
        if (pendingMoves.isNotEmpty()) {
          pendingMoves.addAll(moves.subList(i + 1, moves.size))
          break
        }
      }
    } finally {
      runningPendingMoves = false
    }
  }

  /**
   * Gives the moves waiting in window [windowId] the [items] read so far of [page], while its read
   * goes on: those whose item is read go on at once.
   */
  @VisibleForTesting
  internal fun onReadProgress(windowId: Int, page: AccessibilityNodeInfoCompat, items: List<BrowseItem>) {
    if (pendingWindow != windowId || pendingMoves.isEmpty()) return
    if (pendingMoves.first() is PageEnd) return
    val current = buffers[windowId] ?: return
    if (current.root != page) return
    // A whole buffer that the page changed under, as when a move's item is gone, gives way to the
    // new read's items once they reach browse mode's place; a buffer in part, to more of them, or
    // to fewer that reach the place, as the page may have dropped items since.
    if (current.complete && windowId !in stale) return
    val read = BrowseBuffer(page, items, complete = false)
    val reachesPlace =
      focusedItem?.let { read.itemIndex(it) >= 0 } == true ||
        (lastPlace?.let { placeIn(read, settled = false) >= 0 } ?: true)
    if (!reachesPlace && (current.complete || items.size <= current.size)) return
    buffers[windowId] = read
    runPendingMoves(windowId, lastChance = false)
  }

  // The main thread asks for the part of the page a move is waiting for. The page reader
  // tries once, between batches of its normal read. Dropping the move drops the answer.
  @Volatile
  @get:VisibleForTesting
  internal var waitingPart: PartRead? = null
    private set

  /** Called after a default move has queued a wait for a node that is gone. */
  @JvmStatic
  fun readForMove(buffer: BrowseBuffer, from: Int, to: Int, pivot: AccessibilityNodeInfoCompat) {
    if (runningPendingMoves || pendingMoves.isEmpty()) return
    if (pendingWindow != buffer.root.windowId || pivot != focusedItem) return
    waitingPart = partForMove(buffer, from, to, pivot)
  }

  @VisibleForTesting
  internal fun partForMove(
    buffer: BrowseBuffer,
    from: Int,
    to: Int,
    pivot: AccessibilityNodeInfoCompat,
  ): PartRead? {
    if (from == to || from !in buffer.scope || to !in buffer.scope) return null
    if (buffer.scope != buffer.items.indices || BrowseRoles.isGecko(pivot)) return null
    val item = buffer.items[from]
    // A button found again at its old place isn't in the old buffer. Only use the
    // replacement we actually focused. It must turn up in the same list below.
    val replaced = item.node != pivot
    if (replaced) {
      val place = lastPlace ?: return null
      if (
        place.root != buffer.root || place.index != from || place.replacement != pivot ||
          buffer.itemIndex(pivot) >= 0 || item.text.isBlank() || item.text != textOf(pivot) ||
          chromeRole(item.node) != chromeRole(pivot)
      ) {
        return null
      }
    }
    val depth = item.ancestors.indexOfLast { chromeRole(it) == "list" }
    if (depth in 1 until item.path.size) {
      val list = item.ancestors[depth]
      if (list == buffer.items[to].ancestors.getOrNull(depth)) {
        if (list.childCount !in 1..MAX_LIST_CHILDREN) return null
        return PartRead(buffer, from, to, depth, pivot)
      }
    }
    // A move back into an earlier part of the very same read. If more of that read
    // would just give it the same missing item, read from the start to the focus again.
    if (!replaced && !buffer.complete && to < from && from < MAX_PART_NODES) {
      return PartRead(buffer, from, to, 0)
    }
    return null
  }

  // Limit both the number of rows and the work inside them. Use the existing progress
  // interval for a prefix and two for a list. A single call can still take longer.
  private const val MAX_LIST_CHILDREN = 48
  private const val MAX_PART_NODES = 240

  // Ask for descendants in the order the small read visits them.
  private const val PART_CHILDREN =
    AccessibilityNodeInfoCompat.FLAG_PREFETCH_DESCENDANTS_DEPTH_FIRST or
      AccessibilityNodeInfoCompat.FLAG_PREFETCH_UNINTERRUPTIBLE

  internal class PartRead(
    val buffer: BrowseBuffer,
    private val from: Int,
    private val to: Int,
    private val depth: Int,
    val pivot: AccessibilityNodeInfoCompat = buffer.items[from].node,
  ) {
    // Taken on the main thread: the reader must not read nodes of the live buffer.
    private val oldRole: String? = chromeRole(buffer.items[from].node)

    // Only the page reader sets this. One attempt per move, including a failed read.
    private var started = false

    // Progress can repeat the very item that failed. In a list it can also
    // reach the old index with a different row, after rows were added or removed.
    fun needsRead(progress: List<BrowseItem>) =
      progress.getOrNull(to) === buffer.items[to] ||
        (depth > 0 && progress.getOrNull(from)?.node != pivot)

    fun start(page: AccessibilityNodeInfoCompat, progress: List<BrowseItem>): Boolean {
      if (started || page != buffer.root || !needsRead(progress)) return false
      started = true
      return true
    }

    /** Follow the same path from the page. A different list at this index is no match. */
    fun read(page: AccessibilityNodeInfoCompat): List<BrowseItem>? {
      val old = buffer.items[from]
      val deadline = SystemClock.uptimeMillis() + if (depth == 0) READ_PROGRESS_MS else 2 * READ_PROGRESS_MS
      if (depth == 0) {
        @Suppress("DEPRECATION")
        val root = AccessibilityNodeInfoCompat.obtain(page)
        if (!root.refresh()) return null
        val builder = Builder(deadline, partOnly = true, throughNext = pivot)
        builder.children(root, 0, listOf(root), false)
        if (builder.lost) return null
        return builder.items
      }
      val parents = ArrayList<AccessibilityNodeInfoCompat>(depth)
      var node = page
      for (i in 0 until depth) {
        if (node != old.ancestors[i] || SystemClock.uptimeMillis() >= deadline) return null
        if (
          node.isEditable ||
            chromeRole(node) in ITEM_ROLES ||
            WebTreeOrder.kindOf(node, node.childCount) == WebTreeOrder.Kind.CONTROL
        ) {
          return null
        }
        parents.add(node)
        node =
          (if (i == depth - 1 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            node.getChild(old.path[i], PART_CHILDREN)
          } else {
            node.getChild(old.path[i])
          }) ?: return null
      }
      if (node != old.ancestors[depth] || !node.refresh() || chromeRole(node) != "list") return null
      if (node.childCount !in 1..MAX_LIST_CHILDREN || node.isEditable) return null
      val builder = Builder(deadline, partOnly = true)
      builder.readList(node, parents, old.path)
      if (builder.lost || builder.stopped) return null
      return builder.items
    }

    /** Build the replacement and its index on the reader thread. Check the focus by identity. */
    fun replace(items: List<BrowseItem>): BrowseBuffer? {
      val old = buffer.items[from]
      val at = items.indexOfFirst { it.node == pivot }
      if (at < 0 || at + to - from !in items.indices) return null
      if (items[at].text != old.text || chromeRole(items[at].node) != oldRole) return null
      if (depth == 0) {
        // A disappearing section may have changed the path of the focus. Do not join the
        // new start to a suffix from the old layout. The page read supplies the rest.
        if (at < items.lastIndex - 1) return null
        return BrowseBuffer(buffer.root, items, complete = false).takeIf { it.scope == items.indices }
      }
      val list = old.ancestors[depth]
      if (items.any { it.ancestors.getOrNull(depth) != list }) return null
      fun inList(i: Int) = buffer.items[i].ancestors.getOrNull(depth) == list
      var first = from
      var end = from + 1
      while (first > 0 && inList(first - 1)) first--
      while (end < buffer.size && inList(end)) end++
      // A page can move an item here from another list. Do not leave a second copy
      // of it in the part of the buffer that would be kept.
      fun outside(node: AccessibilityNodeInfoCompat): Boolean {
        val i = buffer.itemIndex(node)
        return i >= 0 && i !in first until end
      }
      if (items.any { outside(it.node) || it.runs.any(::outside) }) return null
      val size = buffer.size - (end - first) + items.size
      if (to !in first until end || size > MAX_NODES) return null
      val all = ArrayList<BrowseItem>(size)
      all.addAll(buffer.items.subList(0, first))
      all.addAll(items)
      all.addAll(buffer.items.subList(end, buffer.size))
      val read = BrowseBuffer(buffer.root, all, buffer.complete)
      return read.takeIf { it.scope == all.indices && it.itemIndex(pivot) == first + at }
    }
  }

  /** On the page reader, at most once while the first move waits. */
  private fun PartRead.readIfNeeded(page: AccessibilityNodeInfoCompat, progress: List<BrowseItem>) {
    try {
      if (!start(page, progress)) return
      val items = read(page) ?: return
      if (waitingPart !== this) return
      val result = replace(items) ?: return
      mainHandler.post { onPartRead(this, result, items.size) }
    } catch (_: Throwable) {
      LogUtils.w(TAG, "Could not read part of the page")
    }
  }

  // Earlier progress must not displace a request that still needs a read.
  // Once the reader has checked it, let progress through even if the read failed.
  @VisibleForTesting
  internal fun canUseProgress(checked: PartRead?, items: List<BrowseItem>): Boolean {
    val request = waitingPart ?: return true
    return request === checked || !request.needsRead(items)
  }

  @VisibleForTesting
  internal fun onPartRead(request: PartRead, result: BrowseBuffer, count: Int) {
    val id = request.buffer.root.windowId
    if (
      waitingPart !== request || buffers[id] !== request.buffer || focusedItem != request.pivot
    ) {
      return
    }
    buffers[id] = result
    LogUtils.d(TAG, "Read part of the page for a waiting move: %d items", count)
    runPendingMoves(id, lastChance = false)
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
    val started = SystemClock.uptimeMillis()
    reader.execute {
      val builder =
        try {
          clearCacheOfGeckoPage(page)
          if (page.refresh()) {
            waitingPart?.readIfNeeded(page, emptyList())
            Builder(deadline = Long.MAX_VALUE) { items ->
                val request = waitingPart
                request?.readIfNeeded(page, items)
                mainHandler.post {
                  if (canUseProgress(request, items)) {
                    onReadProgress(windowId, page, items)
                  } else {
                    LogUtils.d(TAG, "Earlier progress cannot supply the waiting move")
                  }
                }
              }
              .also { it.children(page, 0, listOf(page), false) }
          } else {
            null
          }
        } catch (e: RuntimeException) {
          LogUtils.w(TAG, "Could not read the page: %s", e)
          null
        }
      val took = SystemClock.uptimeMillis() - started
      mainHandler.post {
        readTimes[windowId] = took
        // A read that lost nodes of a page that changed meanwhile has only part of it.
        val cut = builder?.lost == true && (changes[windowId] ?: 0) != changesAtStart
        finishRead(windowId, page, builder?.items, builder?.stopped == false && !cut, changesAtStart)
      }
    }
  }

  @VisibleForTesting
  internal fun finishRead(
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
      scrolledAt.remove(windowId)
      if (pendingWindow == windowId) {
        clearPendingMoves()
      }
      return
    }
    val buffer = BrowseBuffer(page, items, complete)
    buffers[windowId] = buffer
    // Read after the page last scrolled: its items are where the buffer has them.
    scrolledAt[windowId]?.let { if (changesAtStart >= it) scrolledAt.remove(windowId) }
    // The moves past the part read before go on, by the whole page.
    runPendingMoves(windowId, lastChance = true)
    noteSelectedOption(windowId, buffer)
    LogUtils.d(TAG, "Page read again: %d items%s", items.size, if (complete) "" else ", not all")
    dump(items)
    if ((changes[windowId] ?: 0) == changesAtStart) {
      stale.remove(windowId)
    } else if (reading.add(windowId)) {
      // The page changed during the read: read it again.
      scheduleRead(windowId, readDelay(windowId))
    }
  }

  /** Forgets every buffer and listener, as when SandFly stops. */
  @JvmStatic
  fun clear() {
    activeOptionListener = null
    cacheClearer = null
    focusedItem = null
    GeckoScroll.cancel()
    buffers.clear()
    stale.clear()
    scrolledAt.clear()
    noPage.clear()
    searching.clear()
    foundPages.clear()
    selectedOptions.clear()
    reading.clear()
    scheduledReads.clear()
    changes.clear()
    readTimes.clear()
    visitedTargets.clear()
    focusEventsDue.clear()
    lastPlace = null
    clearPendingMoves()
    mainHandler.removeCallbacksAndMessages(null)
  }

  /**
   * Reads [page] again at once, as when an item that a move goes to is gone: for at most
   * [WHOLE_READ_MS], with the rest read off the main thread after.
   */
  @JvmStatic
  fun readNow(page: AccessibilityNodeInfoCompat): BrowseBuffer =
    read(page, SystemClock.uptimeMillis() + WHOLE_READ_MS).also {
      if (!it.complete) markChanged(page.windowId)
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
    clearCacheOfGeckoPage(page)
    val builder = Builder(deadline)
    builder.children(page, depth = 0, ancestors = listOf(page), insideControl = false)
    val buffer = BrowseBuffer(page, builder.items, complete = !builder.stopped)
    buffers[page.windowId] = buffer
    if (buffer.complete) stale.remove(page.windowId)
    // The items read are where the page shows them now.
    scrolledAt.remove(page.windowId)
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
        "Item %d: role=%s parent=%s desc=%s level=%d line=%s label=%s state=%s bounds=%s shown=%b",
        i,
        BrowseRoles.of(node),
        item.ancestors.lastOrNull()?.let { BrowseRoles.of(it) },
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

  /** How deep inline elements in a line of text are read for their runs of text. */
  private const val MAX_RUN_DEPTH = 3

  /** Most text runs a line of text holds to be read as one item. */
  private const val MAX_LINE_RUNS = 40

  /** Reads a page's nodes into items, until [deadline] in uptime milliseconds. */
  private class Builder(
    private val deadline: Long,
    private val partOnly: Boolean = false,
    /** For a fresh start, stop after the item following this focus, so a reversal can go back. */
    private val throughNext: AccessibilityNodeInfoCompat? = null,
    /** Given copies of the items read so far, every [READ_PROGRESS_MS], on the reading thread. */
    private val onProgress: ((List<BrowseItem>) -> Unit)? = null,
  ) {
    val items = ArrayList<BrowseItem>()

    // Inline runs and the quick check for controls also fetch children. Count those
    // against the same budget. A missing child makes a replacement unsafe.
    private fun childOf(parent: AccessibilityNodeInfoCompat, index: Int): AccessibilityNodeInfoCompat? {
      if (!partOnly) return parent.getChild(index)
      val child =
        when {
          stopped || reads >= MAX_PART_NODES || SystemClock.uptimeMillis() >= deadline -> null
          Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> parent.getChild(index, PART_CHILDREN)
          else -> parent.getChild(index)
        }
      if (child == null) {
        lost = true
        stopped = true
      }
      return child
    }

    var reads = 0
    private var lastProgress = SystemClock.uptimeMillis()
    private var checked: PartRead? = null

    /** Whether the read stopped before the end of the page, at [MAX_NODES] or [deadline]. */
    var stopped = false

    /** Whether nodes were gone from the page as it was read, as when it draws its items again. */
    var lost = false

    /** The child indexes from the page down to the node being visited. */
    private val path = ArrayList<Int>()

    fun readList(
      list: AccessibilityNodeInfoCompat,
      ancestors: List<AccessibilityNodeInfoCompat>,
      indexes: IntArray,
    ) {
      for (i in ancestors.indices) path.add(indexes[i])
      visit(list, ancestors.size, ancestors, insideControl = false)
    }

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
        val child = childOf(node, i)
        if (child == null) {
          lost = true
          continue
        }
        reads++
        path.add(i)
        visit(child, depth + 1, ancestors, insideControl)
        path.removeAt(path.size - 1)
      }
    }

    fun visit(
      node: AccessibilityNodeInfoCompat,
      depth: Int,
      ancestors: List<AccessibilityNodeInfoCompat>,
      insideControl: Boolean,
    ) {
      val count = WebTreeOrder.childCountOf(node)
      // A list's bullet is no stop of its own, even where Gecko lets it be clicked, as inside a
      // tree item; a number, as in an ordered list, is.
      if (count == 0 && (isBullet(node) || isIcon(node) || isEmptyText(node))) return
      if (insideControl &&
          !node.isFocusable &&
          !node.isEditable &&
          chromeRole(node) !in ITEM_ROLES) {
        // Inside a link or other control, what takes no focus of its own is part of it, as a
        // heading or text inside a link, which browsers mark clickable with the link. A heading
        // there makes the control a stop for moves by heading.
        val control = items.lastOrNull()
        if (control != null && control.headingInside == null && headingLevel(node) >= 0) {
          control.headingInside = node
        }
        if (count > 0 && depth < MAX_DEPTH) children(node, depth, ancestors + node, insideControl = true)
        return
      }
      if (count > 0 &&
          !isActionable(node) &&
          (node.text?.length ?: 0) >= LONG_TEXT &&
          !holdsControlsNear(node, count)) {
        // A block of long text, such as a licence's in a cell, is one item with the text it has:
        // apps can take seconds to give the nodes inside it, which then time out.
        add(node, ancestors)
        return
      }
      if (count > 0 && node.isEditable) {
        // An editable region, such as a rich text editor, is one item: the field, which holds its
        // text.
        add(node, ancestors)
        return
      }
      val role = chromeRole(node)
      if (count > 0 && role in BUFFER_CONTROL_ROLES) {
        // A link, button or other control is one item, as Chromium's are; Gecko gives it a text
        // leaf of its own, which is part of it. A select's options are chosen in its own list.
        add(node, ancestors)
        if (depth < MAX_DEPTH && role != "comboBoxSelect") {
          children(node, depth, ancestors + node, insideControl = true)
        }
        return
      }
      if (count > 0 && role == "heading" && !insideControl) {
        // A heading is one item, as Chromium's are, with the text that Gecko puts in it.
        // A heading that a page can move focus to, as to a section's start, is one too.
        val line = lineOfText(node, count, minimumRuns = 1, focusable = true, splitLines = false)
        if (line != null) {
          add(node, ancestors, line)
          return
        }
      }
      if (count > 0 && role in OUTLINE_ROLES) {
        // An open tree item is one item, like a link, followed by the items inside it, such as
        // the tree items of its group: its own label and icons are part of it.
        add(node, ancestors)
        if (depth < MAX_DEPTH) children(node, depth, ancestors + node, insideControl = true)
        return
      }
      when (WebTreeOrder.kindOf(node, count)) {
        WebTreeOrder.Kind.TEXT -> if (!insideControl) add(node, ancestors)
        WebTreeOrder.Kind.ACTION ->
          add(node, ancestors)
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
          if (depth < MAX_DEPTH) {
            if (!insideControl && holdsLineAroundControls(node, count)) {
              childrenWithLines(node, depth, ancestors + node)
            } else {
              children(node, depth, ancestors + node, insideControl)
            }
          }
          // A clickable section with nothing to stop at inside is an item of its own.
          // Inside a control, it is part of the control.
          if (items.size == before &&
              !insideControl &&
              (hasText(node) || isActionable(node)) &&
              !isEmptyText(node)) {
            add(node, ancestors)
          }
        }
      }
    }

    /**
     * Whether [node], with [count] children, has a link or other control among its children or
     * theirs, as a table cell with a topic's link and a long summary: such a block is read for its
     * items, not as one item of long text. Looks at [MAX_NEAR_NODES] nodes at most.
     */
    private fun holdsControlsNear(node: AccessibilityNodeInfoCompat, count: Int): Boolean {
      var looked = 0
      for (i in 0 until minOf(count, MAX_NEAR_NODES)) {
        val child = childOf(node, i) ?: continue
        reads++
        if (++looked > MAX_NEAR_NODES) return false
        if (isActionable(child)) return true
        val grandchildren = WebTreeOrder.childCountOf(child)
        for (j in 0 until grandchildren) {
          if (stopped || looked >= MAX_NEAR_NODES) return false
          val grandchild = childOf(child, j) ?: continue
          reads++
          looked++
          if (isActionable(grandchild)) return true
        }
      }
      return false
    }

    /**
     * Whether [node], with [count] children, is a block whose runs of text are read as lines
     * between the links and other items in it, as a paragraph that holds a link.
     */
    private fun holdsLineAroundControls(node: AccessibilityNodeInfoCompat, count: Int): Boolean {
      // Gecko marks a label clickable, and text inside anything the page listens to clicks on:
      // its runs are still lines.
      if (count < 2 || count > MAX_LINE_RUNS || node.isEditable) return false
      val role = chromeRole(node)
      return role == null || role in LINE_ROLES
    }

    /**
     * Visits the children of [node], a block that holds links or other items among runs of text,
     * reading the runs between them as one item each: "This has", "bold words and a" and "inside"
     * around a link, rather than an item for each run.
     */
    private fun childrenWithLines(
      node: AccessibilityNodeInfoCompat,
      depth: Int,
      ancestors: List<AccessibilityNodeInfoCompat>,
    ) {
      val runs = ArrayList<Pair<AccessibilityNodeInfoCompat, String>>()
      val runIndexes = ArrayList<Int>()
      /** Adds the runs from [from] until [until] as the items of one line. */
      fun addLine(from: Int, until: Int) {
        val line = runs.subList(from, until)
        val texts = line.filter { it.second.isNotBlank() }
        if (texts.size == 1 && texts[0].second.none { it.isLetterOrDigit() }) {
          // Punctuation between links, such as the brackets around a New posts link, is no stop.
        } else if (texts.size < 2) {
          // A single run is read as before, as the item it is.
          for (r in from until until) {
            path.add(runIndexes[r])
            visit(runs[r].first, depth + 1, ancestors, insideControl = false)
            path.removeAt(path.size - 1)
          }
        } else {
          val text = StringBuilder()
          line.forEach { text.append(it.second) }
          val bounds = Rect()
          val runBounds = Rect()
          texts.forEach {
            it.first.getBoundsInScreen(runBounds)
            bounds.union(runBounds)
          }
          path.add(runIndexes[runs.indexOf(texts[0])])
          add(texts[0].first, ancestors, text.toString().trim(), texts.drop(1).map { it.first }, bounds)
          path.removeAt(path.size - 1)
        }
      }
      fun endLine() {
        if (runs.isEmpty()) return
        // Runs that start lines of their own, such as the lines of an email, are items of their
        // own, rather than words joined with no space between them.
        var from = 0
        val text = StringBuilder()
        var last: AccessibilityNodeInfoCompat? = null
        for (r in runs.indices) {
          val (runNode, run) = runs[r]
          if (startsLine(text, last, run, runNode)) {
            addLine(from, r)
            from = r
            text.setLength(0)
          }
          text.append(run)
          if (run.isNotBlank()) last = runNode
        }
        addLine(from, runs.size)
        runs.clear()
        runIndexes.clear()
      }
      val count = WebTreeOrder.childCountOf(node)
      for (i in 0 until count) {
        if (stopped) return
        if (reads >= MAX_NODES ||
            (deadline != Long.MAX_VALUE && reads % 16 == 0 && SystemClock.uptimeMillis() > deadline)) {
          stopped = true
          return
        }
        val child = childOf(node, i)
        if (child == null) {
          lost = true
          continue
        }
        reads++
        val run = runOfText(child, depth = 0, splitLines = true)
        if (run != null) {
          runs.add(child to run)
          runIndexes.add(i)
        } else {
          endLine()
          path.add(i)
          visit(child, depth + 1, ancestors, insideControl = false)
          path.removeAt(path.size - 1)
        }
      }
      endLine()
    }

    /**
     * The text of [node], with [count] children, if it is a block of text runs: a paragraph-like
     * node whose children are at least two runs of text, with no children of their own and nothing
     * to act on among them, such as a paragraph with bold text in it. Null otherwise, and, with
     * [splitLines], if a run starts a line of its own, whose lines are items of their own; without,
     * such a run is joined to the text before it with a space.
     */
    private fun lineOfText(
      node: AccessibilityNodeInfoCompat,
      count: Int,
      minimumRuns: Int = 2,
      focusable: Boolean = false,
      splitLines: Boolean = true,
    ): String? {
      if (count < minimumRuns || count > MAX_LINE_RUNS || node.isEditable) return null
      if (!focusable && isActionable(node)) return null
      val role = chromeRole(node)
      if (role != null && role !in LINE_ROLES) return null
      var texts = 0
      val text = StringBuilder()
      var last: AccessibilityNodeInfoCompat? = null
      for (i in 0 until count) {
        val child = childOf(node, i) ?: return null
        reads++
        val run = runOfText(child, depth = 0, splitLines) ?: return null
        if (startsLine(text, last, run, child)) {
          if (splitLines) return null
          text.append(' ')
        }
        if (run.isNotBlank()) {
          texts++
          last = child
        }
        text.append(run)
      }
      return if (texts >= minimumRuns) text.toString().trim() else null
    }

    /**
     * The text of [node] if it is a run of text within a line: text, or an inline element such as
     * bold text, which Gecko gives runs of text of its own. Null for anything else, such as a
     * heading, a paragraph or something to act on, and, with [splitLines], for an element whose
     * runs are on lines of their own, as [lineOfText] says.
     */
    private fun runOfText(node: AccessibilityNodeInfoCompat, depth: Int, splitLines: Boolean): String? {
      val role = chromeRole(node)
      // Gecko marks text, and elements such as bold, clickable inside anything that the page
      // listens to clicks on, as a label, and text there focusable: they are still runs of text.
      if (isActionable(node) &&
          role != "staticText" &&
          (node.isFocusable || !BrowseRoles.isTextLevel(node))) {
        return null
      }
      // Only runs of text within a line; a heading or paragraph is a line of its own.
      if (role != null && role !in INLINE_ROLES) return null
      val count = WebTreeOrder.childCountOf(node)
      if (count == 0) return textOf(node)
      if (depth >= MAX_RUN_DEPTH || count > MAX_LINE_RUNS) return null
      val text = StringBuilder()
      var last: AccessibilityNodeInfoCompat? = null
      for (i in 0 until count) {
        val child = childOf(node, i) ?: return null
        reads++
        val run = runOfText(child, depth + 1, splitLines) ?: return null
        if (startsLine(text, last, run, child)) {
          if (splitLines) return null
          text.append(' ')
        }
        if (run.isNotBlank()) last = child
        text.append(run)
      }
      return text.toString()
    }

    private fun add(
      node: AccessibilityNodeInfoCompat,
      ancestors: List<AccessibilityNodeInfoCompat>,
      text: String = textOf(node),
      runs: List<AccessibilityNodeInfoCompat> = emptyList(),
      runsBounds: Rect? = null,
    ) {
      val last = items.lastOrNull()
      if (last != null &&
          !isActionable(node) &&
          text.isNotBlank() &&
          text.trim() == last.text.trim() &&
          (ancestors.contains(last.node) || ancestors.lastOrNull() == last.ancestors.lastOrNull())) {
        // The label or image of the control just before, which is read with it: Gecko gives a
        // check box's label and a link's image items of their own.
        return
      }
      val bounds = runsBounds ?: Rect().also { node.getBoundsInScreen(it) }
      items.add(
        BrowseItem(
          node,
          bounds,
          ancestors,
          node.isVisibleToUser && !bounds.isEmpty,
          text,
          runs,
          path.toIntArray(),
        )
      )
      if (throughNext != null && last?.node == throughNext) stopped = true
      val progress = onProgress ?: return
      val now = SystemClock.uptimeMillis()
      // Give a newly waiting move a turn as soon as the reader finishes an item.
      val request = waitingPart
      if (now - lastProgress >= READ_PROGRESS_MS || (request != null && request !== checked)) {
        checked = request
        lastProgress = now
        progress(ArrayList(items))
      }
    }
  }

  /** What [node] says as text: its text, or its description, as a link's. */
  private fun textOf(node: AccessibilityNodeInfoCompat): String =
    (BrowseRoles.withoutBullet(node, node.text)?.takeIf { it.isNotEmpty() }
        ?: node.contentDescription
        ?: "")
      .toString()

  /** Whether [node] is a list's bullet, a marker with no letter or digit. */
  private fun isBullet(node: AccessibilityNodeInfoCompat): Boolean =
    chromeRole(node) == "listMarker" && textOf(node).none { it.isLetterOrDigit() }

  /**
   * Whether [node] is text of nothing but icons: characters of an icon font, in Unicode's private
   * use areas, which have no name to read.
   */
  private fun isIcon(node: AccessibilityNodeInfoCompat): Boolean {
    if (!node.contentDescription.isNullOrBlank()) return false
    val text = node.text
    if (text.isNullOrEmpty()) return false
    var icons = 0
    var i = 0
    while (i < text.length) {
      val c = Character.codePointAt(text, i)
      when {
        Character.getType(c) == Character.PRIVATE_USE.toInt() -> icons++
        !Character.isWhitespace(c) -> return false
      }
      i += Character.charCount(c)
    }
    return icons > 0
  }

  /**
   * Whether [node] is a paragraph or run of text with no text, which takes no focus: Gecko marks
   * everything inside an element that the page listens to clicks on clickable, and a page's HTML
   * can leave empty paragraphs, as a heading inside a paragraph does, which are then read as
   * unlabelled.
   */
  private fun isEmptyText(node: AccessibilityNodeInfoCompat): Boolean =
    !hasText(node) &&
      !node.isFocusable &&
      !node.isEditable &&
      !node.isCheckable &&
      (chromeRole(node) == "paragraph" || BrowseRoles.isTextLevel(node))

  /** Chromium roles of runs of text within a line. */
  private val INLINE_ROLES =
    setOf(
      "staticText", "inlineTextBox", "strong", "emphasis", "mark", "contentDeletion",
      "contentInsertion", "subscript", "superscript", "abbr", "code", "time", "listMarker",
      "lineBreak", "ruby", "rubyAnnotation", "genericContainer", "labelText", "",
    )

  /** Roles of controls that are one item with what is inside them, as links are. */
  /**
   * Roles of what is an item of its own inside a control, even when it takes no focus: a control,
   * or a tree item or option inside another.
   */
  private val ITEM_ROLES by lazy { BUFFER_CONTROL_ROLES + OUTLINE_ROLES + setOf("row") }

  private val BUFFER_CONTROL_ROLES =
    setOf(
      "link", "button", "toggleButton", "popUpButton", "checkBox", "radioButton", "switch", "tab",
      "menuItem", "menuItemCheckBox", "menuItemRadio", "listBoxOption", "disclosureTriangle",
      "comboBoxSelect",
    )

  /** Roles of landmarks, including Gecko's, which names them all landmark. */
  private val LANDMARK_ROLES =
    setOf("landmark", "navigation", "main", "banner", "contentInfo", "complementary", "region", "form", "search")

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
    targetType == NavigationTarget.TARGET_DEFAULT || holderOf(buffer, index, from, targetType) != null

  /**
   * What makes the item at [index] one that a move to [targetType] stops at, coming from the item
   * at [from]: the item itself, or the heading or container it starts. Null if it is no such item.
   */
  private fun holderOf(
    buffer: BrowseBuffer,
    index: Int,
    from: Int,
    targetType: Int,
  ): AccessibilityNodeInfoCompat? =
    when (targetType) {
      NavigationTarget.TARGET_DEFAULT -> buffer.items[index].node
      NavigationTarget.TARGET_HEADING ->
        firstItemOf(buffer, index, from) { node -> headingLevel(node) >= 0 }
          ?: buffer.items[index].headingInside
      NavigationTarget.TARGET_HTML_ELEMENT_HEADING_1,
      NavigationTarget.TARGET_HTML_ELEMENT_HEADING_2,
      NavigationTarget.TARGET_HTML_ELEMENT_HEADING_3,
      NavigationTarget.TARGET_HTML_ELEMENT_HEADING_4,
      NavigationTarget.TARGET_HTML_ELEMENT_HEADING_5,
      NavigationTarget.TARGET_HTML_ELEMENT_HEADING_6 -> {
        val level = targetType - NavigationTarget.TARGET_HTML_ELEMENT_HEADING_1 + 1
        firstItemOf(buffer, index, from) { node -> headingLevel(node) == level }
          ?: buffer.items[index].headingInside?.takeIf { headingLevel(it) == level }
      }
      NavigationTarget.TARGET_CONTAINER,
      NavigationTarget.TARGET_HTML_ELEMENT_LIST,
      NavigationTarget.TARGET_HTML_ELEMENT_TABLE,
      NavigationTarget.TARGET_HTML_ELEMENT_ARIA_LANDMARK -> {
        val filter = NavigationTarget.createContainerFilter(targetType)
        firstItemOf(buffer, index, from, levels = Int.MAX_VALUE) { node ->
          filter.accept(node) ||
            (targetType == NavigationTarget.TARGET_HTML_ELEMENT_ARIA_LANDMARK &&
              (AccessibilityNodeInfoUtils.isWebLandmark(node) ||
                chromeRole(node) in LANDMARK_ROLES)) ||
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
      NavigationTarget.TARGET_HTML_ELEMENT_VISITED_LINK ->
        firstItemOf(buffer, index, from) { node ->
          chromeRole(node) == "link" && targetOf(node) in visitedTargets
        }
      NavigationTarget.TARGET_HTML_ELEMENT_UNVISITED_LINK ->
        firstItemOf(buffer, index, from) { node ->
          chromeRole(node) == "link" && targetOf(node) !in visitedTargets
        }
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
    val chromeRole = BrowseRoles.of(node)
    // Chromium marks table headers as Android headings too; its role tells them apart.
    val heading =
      if (chromeRole.isNullOrEmpty()) AccessibilityNodeInfoUtils.isHeading(node)
      else chromeRole == "heading"
    if (!heading) return -1
    val description = node.roleDescription?.toString() ?: return 0
    return Regex("\\d").find(description)?.value?.toIntOrNull() ?: 0
  }

  /** The role of [node] by Chromium's names, from Chromium's or Gecko's own. */
  private fun chromeRole(node: AccessibilityNodeInfoCompat): String? = BrowseRoles.of(node)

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
  ): AccessibilityNodeInfoCompat? {
    val item = buffer.items[index]
    val candidates = listOf(item.node) + item.ancestors.asReversed().take(levels)
    val holder = candidates.firstOrNull { it != buffer.root && matches(it) } ?: return null
    if (holder == item.node) return holder
    if (from >= 0 && buffer.items[from].ancestors.contains(holder)) return null
    // The heading or container started at an item before, such as a link before its image.
    val before = buffer.items.getOrNull(index - 1)
    return if (before == null || (before.node != holder && !before.ancestors.contains(holder))) holder
    else null
  }

  /** How many of the nodes holding an item are checked for the heading or container it starts. */
  private const val MAX_HOLDING_LEVELS = 4
}
