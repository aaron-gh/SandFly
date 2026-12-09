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

package io.github.aaron_gh.sandfly.screenreader.report

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import androidx.annotation.MainThread
import androidx.annotation.VisibleForTesting
import androidx.annotation.WorkerThread
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Notes for [ReportNotes.windows]: the windows on the screen when Report a problem is opened from
 * the SandFly menu or by its command, while the app is still behind, and how many items the apps'
 * windows have, so that a report shows whether an app gave SandFly any items.
 * Notes give window titles, as window names are spoken, and counts and class names, not the text
 * of items.
 *
 * The items are counted on a thread of their own, within [MAX_NODES], [MAX_DEPTH] and [BUDGET_MS]
 * for all windows together; a note opened while the last one is still being made is skipped.
 */
object WindowNotes {
  private const val TAG = "WindowNotes"

  /** The most items counted in all windows of one note. */
  @VisibleForTesting internal const val MAX_NODES = 3000

  /** The deepest item counted below a window's root. */
  @VisibleForTesting internal const val MAX_DEPTH = 64

  /** How long the counting of one note may take. */
  @VisibleForTesting internal const val BUDGET_MS = 500L

  /** The most application windows whose items are counted. */
  private const val MAX_COUNTED_WINDOWS = 3

  /** How much of a window title a note keeps. */
  @VisibleForTesting internal const val MAX_TITLE = 40

  private val running = AtomicBoolean(false)

  /**
   * Notes the windows on the default display, after [what] happened, such as Report a problem being
   * chosen in the SandFly menu. The window list is taken now; the items are counted on another thread.
   */
  @JvmStatic
  @MainThread
  fun noteScreen(service: AccessibilityService, what: String) {
    if (!running.compareAndSet(false, true)) return
    val windows =
      try {
        service.windows.orEmpty()
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "No window list: %s", e)
        running.set(false)
        return
      }
    val own = service.packageName
    try {
      Thread(
          {
            try {
              ReportNotes.windows.add(describe(what, windows, own))
            } catch (e: Throwable) {
              // Such as an OutOfMemoryError or a binder failure; the note is left out.
              LogUtils.w(TAG, "Windows not noted: %s", e)
            } finally {
              running.set(false)
            }
          },
          TAG,
        )
        .start()
    } catch (e: Throwable) {
      // No thread could be started, such as without memory for its stack.
      LogUtils.w(TAG, "Windows not noted: %s", e)
      running.set(false)
    }
  }

  @WorkerThread
  private fun describe(what: String, windows: List<AccessibilityWindowInfo>, own: String): String {
    val note = StringBuilder(what).append(". Windows, top first:")
    if (windows.isEmpty()) return note.append(" none").toString()
    val budget = Budget(SystemClock::uptimeMillis)
    var counted = 0
    for (window in windows) {
      val root = window.root
      val pkg = root?.packageName
      note.append("\n  ")
      appendWindow(
        note,
        window.id,
        window.type,
        window.layer,
        pkg,
        window.title,
        window.isActive,
        window.isFocused,
      )
      if (root == null) {
        note.append(": no root")
        continue
      }
      val counts =
        if (
          window.type == AccessibilityWindowInfo.TYPE_APPLICATION &&
            pkg?.toString() != own &&
            counted < MAX_COUNTED_WINDOWS
        ) {
          counted++
          countTree(root, budget, NodeInfoTree)
        } else {
          null
        }
      note.append(": root ").append(root.className ?: "no class")
      if (counts != null) note.append(", ").append(counts.describe())
    }
    return note.toString()
  }

  @VisibleForTesting
  internal fun appendWindow(
    note: StringBuilder,
    id: Int,
    type: Int,
    layer: Int,
    pkg: CharSequence?,
    title: CharSequence?,
    active: Boolean,
    focused: Boolean,
  ) {
    note
      .append("window ")
      .append(id)
      .append(", ")
      .append(AccessibilityWindowInfoUtils.typeToString(type))
      .append(", layer ")
      .append(layer)
      .append(", ")
      .append(pkg ?: "no package")
    val whole = title?.toString().orEmpty().replace('\n', ' ')
    note
      .append(", title \"")
      .append(if (whole.length > MAX_TITLE) whole.take(MAX_TITLE) + "…" else whole)
      .append('"')
    if (active) note.append(", active")
    if (focused) note.append(", focused")
  }

  /** The time left for counting, shared by the windows of one note. */
  @VisibleForTesting
  internal class Budget(private val clock: () -> Long, budgetMs: Long = BUDGET_MS) {
    private val end = clock() + budgetMs
    var nodesLeft = MAX_NODES

    fun timeLeft(): Boolean = clock() < end
  }

  /** How a tree of items is read, so that it can be counted without an app. */
  @VisibleForTesting
  internal interface Tree<N> {
    fun childCount(node: N): Int

    fun child(node: N, index: Int): N?

    fun isVisible(node: N): Boolean

    /** Whether the item has text or a description. Reads only whether it is empty. */
    fun hasText(node: N): Boolean

    /** Whether the item can be clicked, long clicked, focused, checked or edited. */
    fun isActionable(node: N): Boolean
  }

  /** The counts of the items of one window. */
  @VisibleForTesting
  internal class Counts {
    var nodes = 0
    var visible = 0
    var withText = 0
    var actionable = 0

    /** Why counting stopped early, or null when every item was counted. */
    var stopped: String? = null

    fun describe(): String {
      val text =
        StringBuilder()
          .append(nodes)
          .append(" items, ")
          .append(visible)
          .append(" visible, ")
          .append(withText)
          .append(" with text or description, ")
          .append(actionable)
          .append(" actionable")
      stopped?.let { text.append(" (stopped at the ").append(it).append(')') }
      return text.toString()
    }
  }

  /**
   * Counts the items below and including [root], depth first without recursion, until [budget]
   * runs out of items or time, or below [MAX_DEPTH]. References to items end with the count.
   */
  @VisibleForTesting
  internal fun <N> countTree(root: N, budget: Budget, tree: Tree<N>): Counts {
    val counts = Counts()
    val stack = ArrayDeque<Pair<N, Int>>()
    stack.addLast(root to 0)
    while (stack.isNotEmpty()) {
      if (budget.nodesLeft <= 0) {
        counts.stopped = "item limit"
        break
      }
      if (!budget.timeLeft()) {
        counts.stopped = "time limit"
        break
      }
      val (node, depth) = stack.removeLast()
      budget.nodesLeft--
      counts.nodes++
      if (tree.isVisible(node)) counts.visible++
      if (tree.hasText(node)) counts.withText++
      if (tree.isActionable(node)) counts.actionable++
      val childCount = tree.childCount(node)
      if (childCount == 0) continue
      if (depth >= MAX_DEPTH) {
        counts.stopped = "depth limit"
        continue
      }
      // Last child first, so that items are counted in their order.
      for (i in childCount - 1 downTo 0) {
        if (stack.size >= budget.nodesLeft) {
          // The items already waiting use up the limit.
          counts.stopped = "item limit"
          break
        }
        tree.child(node, i)?.let { stack.addLast(it to depth + 1) }
      }
    }
    return counts
  }

  private object NodeInfoTree : Tree<AccessibilityNodeInfo> {
    override fun childCount(node: AccessibilityNodeInfo): Int = node.childCount

    override fun child(node: AccessibilityNodeInfo, index: Int): AccessibilityNodeInfo? =
      node.getChild(index)

    override fun isVisible(node: AccessibilityNodeInfo): Boolean = node.isVisibleToUser

    override fun hasText(node: AccessibilityNodeInfo): Boolean =
      !node.text.isNullOrEmpty() || !node.contentDescription.isNullOrEmpty()

    override fun isActionable(node: AccessibilityNodeInfo): Boolean =
      node.isClickable ||
        node.isLongClickable ||
        node.isFocusable ||
        node.isCheckable ||
        node.isEditable
  }
}
