/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.screenreader.preference.base

import android.content.Context
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.annotation.StringRes
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import androidx.preference.Preference
import androidx.preference.PreferenceGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import io.github.aaron_gh.sandfly.screenreader.R

/**
 * Sets the accessibility actions that move the item at [index] of [count] in a list: Move up, Move
 * down, Move to top, Move to bottom and, when [names] gives the names of all the items in order,
 * Move before…, which asks for the item to go before. [move] moves the item by an offset.
 */
fun setMoveActions(
  row: View,
  index: Int,
  count: Int,
  names: (() -> List<CharSequence>)? = null,
  move: (offset: Int) -> Boolean,
) {
  setMoveAction(row, R.id.accessibility_custom_action_0, R.string.action_move_up, index > 0) {
    move(-1)
  }
  setMoveAction(
    row,
    R.id.accessibility_custom_action_1,
    R.string.action_move_down,
    index in 0 until count - 1,
  ) {
    move(1)
  }
  setMoveAction(row, R.id.accessibility_custom_action_4, R.string.action_move_to_top, index > 0) {
    move(MoveOffsets.toTop(index))
  }
  setMoveAction(
    row,
    R.id.accessibility_custom_action_5,
    R.string.action_move_to_bottom,
    index in 0 until count - 1,
  ) {
    move(MoveOffsets.toBottom(index, count))
  }
  setMoveAction(
    row,
    R.id.accessibility_custom_action_6,
    R.string.action_move_before,
    names != null && index in 0 until count && count > 2,
  ) {
    chooseMoveBefore(row.context, index, names?.invoke().orEmpty(), move)
    true
  }
}

/** The IDs of the accessibility actions that [setMoveActions] sets. */
@JvmField
val MOVE_ACTION_IDS =
  listOf(
    R.id.accessibility_custom_action_0,
    R.id.accessibility_custom_action_1,
    R.id.accessibility_custom_action_4,
    R.id.accessibility_custom_action_5,
    R.id.accessibility_custom_action_6,
  )

/**
 * The options that move the item at [index] of [count], as [setMoveActions] has them, for a menu of
 * the item's options: the text of each and what it does.
 */
fun moveOptions(
  context: Context,
  index: Int,
  count: Int,
  names: (() -> List<CharSequence>)? = null,
  move: (offset: Int) -> Boolean,
): List<Pair<Int, () -> Unit>> {
  val options = ArrayList<Pair<Int, () -> Unit>>()
  if (index > 0) options += R.string.action_move_up to { move(-1) }
  if (index in 0 until count - 1) options += R.string.action_move_down to { move(1) }
  if (index > 0) options += R.string.action_move_to_top to { move(MoveOffsets.toTop(index)) }
  if (index in 0 until count - 1) {
    options += R.string.action_move_to_bottom to { move(MoveOffsets.toBottom(index, count)) }
  }
  if (names != null && index in 0 until count && count > 2) {
    options += R.string.action_move_before to { chooseMoveBefore(context, index, names(), move) }
  }
  return options
}

/** Shows the other items of [names], and moves the item at [index] before the one chosen. */
private fun chooseMoveBefore(
  context: Context,
  index: Int,
  names: List<CharSequence>,
  move: (offset: Int) -> Boolean,
) {
  if (index !in names.indices) {
    return
  }
  val others = names.indices.filter { it != index }
  MaterialAlertDialogBuilder(context)
    .setTitle(R.string.action_move_before)
    .setItems(others.map { names[it] }.toTypedArray()) { _, which ->
      move(MoveOffsets.before(index, others[which]))
    }
    .setNegativeButton(android.R.string.cancel, null)
    .show()
}

/** The offsets by which the move options move an item. */
object MoveOffsets {
  /** The offset that moves the item at [index] to the top. */
  @JvmStatic fun toTop(index: Int): Int = -index

  /** The offset that moves the item at [index] of [count] to the bottom. */
  @JvmStatic fun toBottom(index: Int, count: Int): Int = count - 1 - index

  /**
   * The offset that moves the item at [index] to right before the item now at [before]: the items
   * between them close the gap, so moving down ends one place above [before].
   */
  @JvmStatic fun before(index: Int, before: Int): Int = if (before > index) before - 1 - index else before - index
}

private fun setMoveAction(
  row: View,
  id: Int,
  @StringRes label: Int,
  canMove: Boolean,
  move: () -> Boolean,
) {
  if (!canMove) {
    ViewCompat.removeAccessibilityAction(row, id)
    return
  }
  val text = row.context.getString(label)
  ViewCompat.replaceAccessibilityAction(row, AccessibilityActionCompat(id, text), text) { _, _ ->
    move()
  }
}

fun announce(view: View, text: CharSequence) {
  @Suppress("DEPRECATION") // There is no replacement for a one-off message.
  view.announceForAccessibility(text)
}

fun positionText(view: View, index: Int, count: Int): String =
  view.context.getString(R.string.template_list_position, index + 1, count)

/**
 * Moves accessibility focus in [list] to [preference] once the list has laid out again, and says
 * [announcement].
 */
fun focusAfterLayout(list: RecyclerView, preference: Preference?, announcement: String?) {
  list.post {
    list.addOnLayoutChangeListener(
      object : View.OnLayoutChangeListener {
        override fun onLayoutChange(
          v: View,
          left: Int,
          top: Int,
          right: Int,
          bottom: Int,
          oldLeft: Int,
          oldTop: Int,
          oldRight: Int,
          oldBottom: Int,
        ) {
          list.removeOnLayoutChangeListener(this)
          val adapter = list.adapter as? PreferenceGroup.PreferencePositionCallback
          val position = preference?.let { adapter?.getPreferenceAdapterPosition(it) } ?: -1
          if (position >= 0) {
            list.scrollToPosition(position)
            list
              .findViewHolderForAdapterPosition(position)
              ?.itemView
              ?.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null)
          }
          announcement?.let { announce(list, it) }
        }
      }
    )
    list.requestLayout()
  }
}
