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

package io.github.aaron_gh.sandfly.screenreader.commands

import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.core.content.edit
import androidx.core.view.children
import androidx.preference.PreferenceScreen
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureOrder
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyBaseFragment
import io.github.aaron_gh.sandfly.screenreader.preference.base.announce
import io.github.aaron_gh.sandfly.screenreader.preference.base.positionText
import io.github.aaron_gh.sandfly.screenreader.preference.base.setMoveActions
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils

/**
 * Gestures > Gesture order: puts gesture profiles, scripts, Gestures on items and Gestures in apps
 * in the order in which they decide the command of a gesture. See [GestureOrder].
 */
class GestureOrderFragment : SandFlyBaseFragment() {
  private lateinit var sources: MutableList<GestureOrder.Source>
  private val adapter = SourcesAdapter()

  public override fun getTitle(): CharSequence = getText(R.string.title_pref_gesture_order)

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    val context = requireContext()
    sources = GestureOrder.read(SharedPreferencesUtils.getSharedPreferences(context)).toMutableList()
    preferenceScreen = preferenceManager.createPreferenceScreen(context)
  }

  override fun onCreateAdapter(preferenceScreen: PreferenceScreen): RecyclerView.Adapter<*> =
    adapter

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    ItemTouchHelper(DragCallback()).attachToRecyclerView(listView)
  }

  private fun move(from: Int, to: Int): Boolean {
    if (from !in sources.indices || to !in sources.indices) {
      return false
    }
    sources.add(to, sources.removeAt(from))
    adapter.notifyItemMoved(from, to)
    val list = listView
    list?.children?.forEach { (list.getChildViewHolder(it) as? SourceViewHolder)?.bindMoveActions() }
    return true
  }

  private fun save() {
    SharedPreferencesUtils.getSharedPreferences(requireContext()).edit {
      putString(GestureOrder.KEY, GestureOrder.value(sources))
    }
  }

  private fun announcePosition(holder: RecyclerView.ViewHolder, @StringRes event: Int? = null) {
    val index = holder.bindingAdapterPosition
    if (index !in sources.indices) {
      return
    }
    val position = positionText(holder.itemView, index, sources.size)
    announce(
      holder.itemView,
      if (event == null) position else getString(event, getString(sources[index].title), position),
    )
  }

  private inner class SourceViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    fun bind(source: GestureOrder.Source) {
      itemView.findViewById<TextView>(android.R.id.title).setText(source.title)
      bindMoveActions()
    }

    fun bindMoveActions() =
      setMoveActions(
        itemView,
        bindingAdapterPosition,
        sources.size,
        { sources.map { itemView.context.getString(it.title) } },
      ) { offset ->
        val from = bindingAdapterPosition
        move(from, from + offset).also {
          if (it) {
            save()
            announcePosition(this)
          }
        }
      }
  }

  private inner class SourcesAdapter : RecyclerView.Adapter<SourceViewHolder>() {
    override fun getItemCount(): Int = sources.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SourceViewHolder =
      SourceViewHolder(
        LayoutInflater.from(parent.context)
          .inflate(R.layout.item_details_order_row, parent, false)
      )

    override fun onBindViewHolder(holder: SourceViewHolder, position: Int) {
      holder.bind(sources[position])
    }
  }

  private inner class DragCallback : ItemTouchHelper.Callback() {
    override fun getMovementFlags(
      recyclerView: RecyclerView,
      viewHolder: RecyclerView.ViewHolder,
    ): Int = makeMovementFlags(ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0)

    override fun onMove(
      recyclerView: RecyclerView,
      viewHolder: RecyclerView.ViewHolder,
      target: RecyclerView.ViewHolder,
    ): Boolean =
      move(viewHolder.bindingAdapterPosition, target.bindingAdapterPosition).also {
        if (it) {
          announcePosition(viewHolder)
        }
      }

    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}

    override fun onSelectedChanged(viewHolder: RecyclerView.ViewHolder?, actionState: Int) {
      super.onSelectedChanged(viewHolder, actionState)
      if (viewHolder != null && actionState == ItemTouchHelper.ACTION_STATE_DRAG) {
        viewHolder.itemView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        announcePosition(viewHolder, R.string.template_item_details_order_picked_up)
      }
    }

    override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
      super.clearView(recyclerView, viewHolder)
      save()
      announcePosition(viewHolder, R.string.template_item_details_order_dropped)
    }
  }
}
