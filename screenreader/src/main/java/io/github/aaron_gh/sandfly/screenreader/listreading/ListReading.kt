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

package io.github.aaron_gh.sandfly.screenreader.listreading

import android.content.Context
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.Role

/**
 * Read new items in this list, an item of the SandFly menu on an item in a list and a command:
 * finds the list of an item, describes it so that it is found again, and turns reading its new
 * items on or off.
 */
object ListReading {

  /** How many nodes up from the focused item a list is looked for, the item included. */
  private const val MAX_LIST_DEPTH = 8

  /** Returns the list [node] is in, [node] itself when it is a list, or null outside a list. */
  @JvmStatic
  fun listAround(node: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    var current: AccessibilityNodeInfoCompat? = node
    var depth = 0
    while (current != null && depth < MAX_LIST_DEPTH) {
      if (isList(current)) return current
      current = current.parent
      depth++
    }
    return null
  }

  /**
   * Returns the list whose new items Read new items in this list reads for [node]: the list it is
   * in, or [node] when it is a list. Null outside a list, in SandFly, and before the device is first
   * unlocked.
   */
  @JvmStatic
  fun listOf(context: Context, node: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    if (node.packageName?.toString() == context.packageName || !isAvailable(context)) return null
    return listAround(node)
  }

  /** Whether [node] is a list or a grid. */
  fun isList(node: AccessibilityNodeInfoCompat): Boolean =
    when (Role.getRole(node)) {
      Role.ROLE_LIST,
      Role.ROLE_GRID,
      Role.ROLE_STAGGERED_GRID -> true
      else -> false
    }

  /**
   * Returns the description of [list] that finds it again, or null when it is in no app. With
   * [named], it has the name the list of lists shows, which takes reading its window.
   */
  fun describe(list: AccessibilityNodeInfoCompat, named: Boolean = false): ReadingList? {
    val packageName = list.packageName?.toString() ?: return null
    return ReadingList(
      packageName,
      list.viewIdResourceName,
      list.className?.toString(),
      if (list.viewIdResourceName == null) ancestorsOf(list) else emptyList(),
      if (named) nameOf(list) else null,
    )
  }

  /** Returns the class and resource ID of the nodes above [node], nearest first. */
  fun ancestorsOf(node: AccessibilityNodeInfoCompat): List<String> {
    val ancestors = mutableListOf<String>()
    var parent = node.parent
    while (parent != null && ancestors.size < ReadingList.MAX_ANCESTORS) {
      ancestors += ReadingList.ancestorOf(parent.className, parent.viewIdResourceName)
      parent = parent.parent
    }
    return ancestors
  }

  /** Whether [node] is the list [list] describes. */
  fun matches(node: AccessibilityNodeInfoCompat, list: ReadingList): Boolean =
    node.viewIdResourceName == list.viewId &&
      node.className?.toString() == list.className &&
      node.packageName?.toString() == list.packageName &&
      (list.viewId != null || ancestorsOf(node) == list.ancestors)

  /** Whether [list] can scroll back toward its first item. */
  fun canScrollBack(list: AccessibilityNodeInfoCompat): Boolean =
    AccessibilityNodeInfoUtils.supportsAnyAction(
      list,
      AccessibilityNodeInfoCompat.ACTION_SCROLL_BACKWARD,
      AccessibilityActionCompat.ACTION_SCROLL_UP.id,
      AccessibilityActionCompat.ACTION_SCROLL_LEFT.id,
    )

  /**
   * The name the list of lists shows for a list: its description, else its resource ID as words,
   * else the title of its window.
   */
  private fun nameOf(list: AccessibilityNodeInfoCompat): String? =
    list.contentDescription?.toString()?.trim()?.ifEmpty { null }
      ?: AccessibilityNodeInfoUtils.getViewIdText(list)?.trim()?.ifEmpty { null }
      ?: list.window?.title?.toString()?.trim()?.ifEmpty { null }

  /** Whether new items of [list] are read. */
  fun isOn(context: Context, list: ReadingList): Boolean = ReadingLists.find(context, list) != null

  /** Whether lists can be saved now, which they can't before the device is first unlocked. */
  @JvmStatic
  fun isAvailable(context: Context): Boolean = ReadingLists.isAvailable(context)

  /**
   * Turns reading the new items of [node], a list, on when it is off and off when it is on, and
   * says which.
   */
  @JvmStatic
  fun toggle(context: Context, node: AccessibilityNodeInfoCompat, pipeline: Pipeline.FeedbackReturner) {
    val list = describe(node, named = true) ?: return
    val on = !isOn(context, list)
    if (on) ReadingLists.add(context, list) else ReadingLists.remove(context, list)
    SandFlyService.getInstance()?.listReader?.onListsChanged(if (on) node else null)
    pipeline.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.speech(context.getString(if (on) R.string.list_reading_turned_on else R.string.list_reading_turned_off)),
    )
  }

  /**
   * Runs the command Read new items in this list on [focus], the focused item: turns reading the new
   * items of its list on or off, or says that it isn't in a list.
   */
  @JvmStatic
  fun toggleAround(context: Context, focus: AccessibilityNodeInfoCompat?, pipeline: Pipeline.FeedbackReturner) {
    val list = focus?.let { listOf(context, it) }
    if (list == null) {
      pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(context.getString(R.string.list_reading_no_list)))
      return
    }
    toggle(context, list, pipeline)
  }

  /** Returns the label of the menu item for [node], a list: whether it turns reading on or off. */
  @JvmStatic
  fun actionLabel(context: Context, node: AccessibilityNodeInfoCompat): String? {
    val list = describe(node) ?: return null
    return context.getString(
      if (isOn(context, list)) R.string.list_reading_action_off else R.string.list_reading_action_on
    )
  }
}
