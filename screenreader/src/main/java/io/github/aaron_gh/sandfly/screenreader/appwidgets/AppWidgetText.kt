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

package io.github.aaron_gh.sandfly.screenreader.appwidgets

import android.text.format.DateFormat
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.AdapterViewAnimator
import android.widget.TextClock
import android.widget.TextView
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.Calendar
import java.util.TimeZone

/**
 * Takes the text a widget shows out of its views, in the order of the view tree, which is the
 * order screen readers read it in. Widgets come from other apps, so the walk is bounded in views,
 * depth, collection items and text length.
 */
object AppWidgetText {
  private const val TAG = "AppWidgetText"

  /** The most views looked at in one widget, collection items included. */
  const val MAX_VIEWS = 2_000

  /** The deepest view looked at. */
  const val MAX_DEPTH = 40

  /** The most items of a list or grid read. */
  const val MAX_ITEMS = 30

  /** The longest text kept from one view. */
  const val MAX_PART = 500

  /** The longest text kept from one widget. */
  const val MAX_TOTAL = 3_000

  /**
   * The items of a list, grid or stack to read, given its index of item. The default makes each
   * item view from the adapter.
   */
  fun interface ItemViews {
    fun itemView(list: AdapterView<*>, position: Int): View?
  }

  /** Makes an item view from the adapter, or null when the adapter fails. */
  @JvmField
  val FROM_ADAPTER = ItemViews { list, position ->
    try {
      list.adapter?.getView(position, null, list)
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Item %d not read: %s", position, e)
      null
    }
  }

  /** Returns the texts shown in [root], in order, without blank or repeated ones. */
  @JvmStatic
  @JvmOverloads
  fun extract(root: View, items: ItemViews = FROM_ADAPTER): List<String> =
    Walk(items).apply { visit(root, 0) }.parts

  /** Joins [parts] into one text for speech. */
  @JvmStatic fun join(parts: List<String>): String = parts.joinToString(", ")

  /** The positions of the items of [list] to read: the item a stack or flipper shows, or the first [MAX_ITEMS]. */
  internal fun positions(list: AdapterView<*>): IntRange {
    val count =
      try {
        list.adapter?.count ?: 0
      } catch (e: RuntimeException) {
        0
      }
    if (count <= 0) return IntRange.EMPTY
    if (list is AdapterViewAnimator) {
      val shown = list.displayedChild
      return if (shown in 0 until count) shown..shown else IntRange.EMPTY
    }
    return 0 until minOf(count, MAX_ITEMS)
  }

  private class Walk(private val items: ItemViews) {
    val parts = ArrayList<String>()
    private var visited = 0
    private var length = 0

    private val full: Boolean
      get() = visited >= MAX_VIEWS || length >= MAX_TOTAL

    /** Adds the texts of [view] and the views inside it. Returns how many it added. */
    fun visit(view: View, depth: Int): Int {
      if (full || depth > MAX_DEPTH) return 0
      visited++
      if (view.visibility != View.VISIBLE || view.alpha == 0f) return 0
      if (view.importantForAccessibility == View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS) {
        return 0
      }
      if (view is TextView) {
        return add(textOf(view)) + add(view.contentDescription.takeIf { textOf(view).isNullOrBlank() })
      }
      var added = 0
      if (view is AdapterView<*>) {
        // The views a list shows are some of its items, laid out; its adapter has them all.
        for (position in positions(view)) {
          if (full) break
          val item = items.itemView(view, position) ?: continue
          added += visit(item, depth + 1)
        }
      } else if (view is ViewGroup) {
        for (i in 0 until view.childCount) {
          if (full) break
          val child = view.getChildAt(i) ?: continue
          added += visit(child, depth + 1)
        }
      }
      // A description of a group stands for views without text, such as icons, but not for text
      // its views show already.
      if (added == 0) added += add(view.contentDescription)
      return added
    }

    private fun add(text: CharSequence?): Int {
      val clean = text?.toString()?.replace(WHITESPACE, " ")?.trim()?.take(MAX_PART)
      if (clean.isNullOrEmpty() || parts.lastOrNull() == clean) return 0
      val room = MAX_TOTAL - length
      if (room <= 0) return 0
      val kept = clean.take(room)
      parts += kept
      length += kept.length
      return 1
    }
  }

  /**
   * The text of [view]. A clock that isn't in a window has no text yet, so its time is formatted
   * from its own format.
   */
  private fun textOf(view: TextView): CharSequence? {
    val text = view.text
    if (!text.isNullOrBlank() || view !is TextClock) return text
    return try {
      val format =
        if (view.is24HourModeEnabled) view.format24Hour ?: view.format12Hour
        else view.format12Hour ?: view.format24Hour
      val zone = view.timeZone?.let(TimeZone::getTimeZone) ?: TimeZone.getDefault()
      val now = Calendar.getInstance(zone)
      if (format != null) {
        DateFormat.format(format, now)
      } else {
        DateFormat.getTimeFormat(view.context).apply { timeZone = zone }.format(now.time)
      }
    } catch (e: RuntimeException) {
      null
    }
  }

  private val WHITESPACE = Regex("\\s+")
}
