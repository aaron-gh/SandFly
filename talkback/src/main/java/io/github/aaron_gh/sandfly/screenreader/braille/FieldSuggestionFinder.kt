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

package com.google.android.accessibility.talkback.braille

import android.view.accessibility.AccessibilityWindowInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.accessibility.utils.AccessibilityNodeInfoUtils
import com.google.android.accessibility.utils.AccessibilityWindowInfoUtils
import com.google.android.accessibility.utils.Role
import java.util.ArrayDeque

/**
 * Finds the autocomplete suggestions that an app shows for a text field, for the braille keyboard,
 * which covers the screen while the user types. In order, it looks for:
 * - a popup window anchored to the field, as an AutoCompleteTextView dropdown;
 * - another popup window of the field's window that holds a list, as the autofill and datalist
 *   dropdowns of Chrome, which are anchored to a view of their own;
 * - a list after the field in its window, as the contacts that Messages filters while a name is
 *   typed in the recipient field.
 */
object FieldSuggestionFinder {
  /** Stops a search through a huge window from holding up the keyboard. */
  private const val MAX_NODES = 600

  /** How many levels above the field to look for a list that follows it. */
  private const val MAX_ANCESTOR_LEVELS = 6

  /** Most suggestions taken from one list. */
  private const val MAX_ITEMS = 60

  /** Most views read for the label of one suggestion. */
  private const val MAX_LABEL_NODES = 12

  /** How many levels around a suggestion to look for the view that takes the click. */
  private const val MAX_CLICK_DEPTH = 2

  /**
   * The suggestions found: the views that can be clicked and their labels, in order, and how many
   * the list has, which can be more than are on the screen.
   */
  class Suggestions(
    val items: List<AccessibilityNodeInfoCompat>,
    val labels: List<String>,
    val total: Int,
  )

  /** Limits the views read by one search. */
  private class Budget(var left: Int = MAX_NODES) {
    fun take(): Boolean = left-- > 0
  }

  /** Returns the suggestions shown for [field], or null when there are none. */
  @JvmStatic
  fun find(field: AccessibilityNodeInfoCompat): Suggestions? {
    val budget = Budget()
    val window = AccessibilityNodeInfoUtils.getWindow(field.unwrap())
    if (window != null) {
      findInPopups(field, window, budget)?.let {
        return it
      }
    }
    return findAfterField(field, budget)
  }

  /** The label read for a suggestion, or null when it has no text. */
  @JvmStatic
  fun label(item: AccessibilityNodeInfoCompat): String? {
    val own = AccessibilityNodeInfoUtils.getNodeText(item)
    if (!own.isNullOrBlank()) {
      return own.toString().trim()
    }
    val parts = ArrayList<CharSequence?>()
    val queue = ArrayDeque<AccessibilityNodeInfoCompat>()
    for (i in 0 until item.childCount) {
      item.getChild(i)?.let { queue.add(it) }
    }
    var read = 0
    while (queue.isNotEmpty() && read < MAX_LABEL_NODES) {
      val node = queue.removeFirst()
      read++
      if (!node.isVisibleToUser) {
        continue
      }
      val text = AccessibilityNodeInfoUtils.getNodeText(node)
      if (!text.isNullOrBlank()) {
        parts.add(text)
        continue
      }
      for (i in 0 until node.childCount) {
        node.getChild(i)?.let { queue.add(it) }
      }
    }
    return joinLabel(parts)
  }

  /** Joins the texts of the views in a suggestion, leaving out empty ones and repeats. */
  @JvmStatic
  fun joinLabel(parts: List<CharSequence?>): String? {
    val texts = LinkedHashSet<String>()
    for (part in parts) {
      val text = part?.toString()?.trim()
      if (!text.isNullOrEmpty()) {
        texts.add(text)
      }
    }
    return if (texts.isEmpty()) null else texts.joinToString(", ")
  }

  /** Clicks [item], or the view in or around it that takes clicks. */
  @JvmStatic
  fun click(item: AccessibilityNodeInfoCompat): Boolean {
    if (item.isClickable) {
      return item.performAction(AccessibilityNodeInfoCompat.ACTION_CLICK)
    }
    val queue = ArrayDeque<Pair<AccessibilityNodeInfoCompat, Int>>()
    queue.add(item to 0)
    while (queue.isNotEmpty()) {
      val (node, depth) = queue.removeFirst()
      if (node != item && node.isClickable && node.isVisibleToUser) {
        return node.performAction(AccessibilityNodeInfoCompat.ACTION_CLICK)
      }
      if (depth < MAX_CLICK_DEPTH) {
        for (i in 0 until node.childCount) {
          node.getChild(i)?.let { queue.add(it to depth + 1) }
        }
      }
    }
    // A list item that isn't marked clickable can still take the click, as in a ListView.
    if (item.performAction(AccessibilityNodeInfoCompat.ACTION_CLICK)) {
      return true
    }
    var parent = item.parent
    var depth = 0
    while (parent != null && depth < MAX_CLICK_DEPTH && !isList(parent)) {
      if (parent.isClickable) {
        return parent.performAction(AccessibilityNodeInfoCompat.ACTION_CLICK)
      }
      parent = parent.parent
      depth++
    }
    return false
  }

  private fun findInPopups(
    field: AccessibilityNodeInfoCompat,
    window: AccessibilityWindowInfo,
    budget: Budget,
  ): Suggestions? {
    var other: Suggestions? = null
    for (i in 0 until window.childCount) {
      val popup = window.getChild(i) ?: continue
      val root = AccessibilityWindowInfoUtils.getRootCompat(popup) ?: continue
      if (field == AccessibilityWindowInfoUtils.getAnchor(popup)) {
        val list = findList(root, budget)
        val suggestions =
          if (list != null) fromList(list, after = null) else fromClickables(root, budget)
        if (suggestions != null) {
          return suggestions
        }
      } else if (other == null) {
        // Only a list, so that a text selection toolbar over the field isn't taken for one.
        other = findList(root, budget)?.let { fromList(it, after = null) }
      }
    }
    return other
  }

  /**
   * A list that follows the field in its window: one after the field in a container around it, or
   * the list that the field itself is in, with the items after the field.
   */
  private fun findAfterField(field: AccessibilityNodeInfoCompat, budget: Budget): Suggestions? {
    var child = field
    var parent = field.parent
    var level = 0
    while (parent != null && level < MAX_ANCESTOR_LEVELS && budget.left > 0) {
      if (isList(parent)) {
        return fromList(parent, after = child)
      }
      var afterField = false
      for (i in 0 until parent.childCount) {
        val sibling = parent.getChild(i) ?: continue
        if (!afterField) {
          afterField = sibling == child
          continue
        }
        val list = findList(sibling, budget) ?: continue
        fromList(list, after = null)?.let {
          return it
        }
      }
      child = parent
      parent = parent.parent
      level++
    }
    return null
  }

  /** The first list shown in [root], searched breadth first. */
  private fun findList(
    root: AccessibilityNodeInfoCompat,
    budget: Budget,
  ): AccessibilityNodeInfoCompat? {
    val queue = ArrayDeque<AccessibilityNodeInfoCompat>().apply { add(root) }
    while (queue.isNotEmpty() && budget.take()) {
      val node = queue.removeFirst()
      if (!node.isVisibleToUser) {
        continue
      }
      if (isList(node)) {
        return node
      }
      for (i in 0 until node.childCount) {
        node.getChild(i)?.let { queue.add(it) }
      }
    }
    return null
  }

  /** The items of [list] that have a label, after the item [after] when it is given. */
  private fun fromList(
    list: AccessibilityNodeInfoCompat,
    after: AccessibilityNodeInfoCompat?,
  ): Suggestions? {
    val items = ArrayList<AccessibilityNodeInfoCompat>()
    val labels = ArrayList<String>()
    var started = after == null
    for (i in 0 until list.childCount) {
      if (items.size >= MAX_ITEMS) {
        break
      }
      val item = list.getChild(i) ?: continue
      if (!started) {
        started = item == after
        continue
      }
      if (!item.isVisibleToUser || item.isEditable) {
        continue
      }
      val label = label(item) ?: continue
      items.add(item)
      labels.add(label)
    }
    if (items.isEmpty()) {
      return null
    }
    val rows = list.collectionInfo?.rowCount ?: 0
    val columns = list.collectionInfo?.columnCount ?: 0
    // The list says how many items it has, also those off the screen, unless the field is in it.
    val total = if (after == null && columns <= 1) maxOf(rows, items.size) else items.size
    return Suggestions(items, labels, total)
  }

  /** The views shown in a popup anchored to the field that take clicks and have a label. */
  private fun fromClickables(root: AccessibilityNodeInfoCompat, budget: Budget): Suggestions? {
    val items = ArrayList<AccessibilityNodeInfoCompat>()
    val labels = ArrayList<String>()
    val queue = ArrayDeque<AccessibilityNodeInfoCompat>().apply { add(root) }
    while (queue.isNotEmpty() && items.size < MAX_ITEMS && budget.take()) {
      val node = queue.removeFirst()
      if (!node.isVisibleToUser) {
        continue
      }
      val label = if (node.isClickable && !node.isEditable) label(node) else null
      if (label != null) {
        items.add(node)
        labels.add(label)
        continue
      }
      for (i in 0 until node.childCount) {
        node.getChild(i)?.let { queue.add(it) }
      }
    }
    return if (items.isEmpty()) null else Suggestions(items, labels, items.size)
  }

  private fun isList(node: AccessibilityNodeInfoCompat): Boolean {
    val role = Role.getRole(node)
    return role == Role.ROLE_LIST || role == Role.ROLE_GRID
  }
}
