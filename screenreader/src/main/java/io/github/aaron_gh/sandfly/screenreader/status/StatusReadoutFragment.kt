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

package io.github.aaron_gh.sandfly.screenreader.status

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.preference.CheckBoxPreference
import androidx.preference.Preference
import androidx.preference.PreferenceViewHolder
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.appwidgets.AppWidgetReader
import io.github.aaron_gh.sandfly.screenreader.appwidgets.AppWidgetStore
import io.github.aaron_gh.sandfly.screenreader.monitor.ScreenAnnouncementSettings
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyBaseFragment
import io.github.aaron_gh.sandfly.screenreader.preference.base.announce
import io.github.aaron_gh.sandfly.screenreader.preference.base.positionText
import io.github.aaron_gh.sandfly.screenreader.preference.base.setMoveActions
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils

/**
 * Chooses which items the status gesture speaks, and their order. Each item has Move up and Move
 * down accessibility actions, which screen reader users reach from the actions menu. Right after
 * App widgets, while it or the App widgets item of the screen-on readout is on, Widgets in status
 * readout chooses the widgets both read.
 */
class StatusReadoutFragment : SandFlyBaseFragment() {
  private lateinit var prefs: SharedPreferences
  private lateinit var widgetsRow: Preference

  /** Items this device doesn't have, which aren't shown. */
  private var hidden: Set<StatusItem> = emptySet()

  public override fun getTitle(): CharSequence = getText(R.string.title_pref_status_readout)

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    val context = requireContext()
    prefs = SharedPreferencesUtils.getSharedPreferences(context)
    hidden = if (AppWidgetReader.isSupported(context)) emptySet() else setOf(StatusItem.APP_WIDGETS)
    val screen = preferenceManager.createPreferenceScreen(context)
    shownOrder().forEachIndexed { index, item ->
      screen.addPreference(StatusItemPreference(context, item).apply { order = index * 2 })
    }
    widgetsRow =
      Preference(context).apply {
        key = KEY_WIDGETS_ROW
        isPersistent = false
        isIconSpaceReserved = false
        layoutResource = R.layout.listitem_2texts
        setTitle(R.string.title_pref_status_app_widgets)
        setOnPreferenceClickListener {
          chooseWidgets()
          true
        }
      }
    screen.addPreference(widgetsRow)
    preferenceScreen = screen
    placeWidgetsRow()
  }

  override fun onResume() {
    super.onResume()
    // Widgets can have been added or removed in App widgets.
    placeWidgetsRow()
  }

  private fun shownOrder(): List<StatusItem> = StatusSettings.order(prefs).filter { it !in hidden }

  /**
   * Puts Widgets in status readout right after App widgets, shown while it or the screen-on App
   * widgets item is on and there are widgets.
   */
  private fun placeWidgetsRow() {
    val index = shownOrder().indexOf(StatusItem.APP_WIDGETS)
    widgetsRow.order = index * 2 + 1
    widgetsRow.isVisible =
      index >= 0 &&
        (StatusSettings.isEnabled(prefs, StatusItem.APP_WIDGETS) ||
          ScreenAnnouncementSettings.isOn(prefs, ScreenAnnouncementSettings.SCREEN_ON_APP_WIDGETS)) &&
        AppWidgetStore.read(requireContext()).isNotEmpty()
  }

  /** Asks which widgets the status readout reads, and saves each change at once. */
  private fun chooseWidgets() {
    val context = requireContext()
    val widgets = AppWidgetStore.read(context)
    if (widgets.isEmpty()) return
    MaterialAlertDialogBuilder(requireActivity())
      .setTitle(R.string.title_pref_status_app_widgets)
      .setMultiChoiceItems(
        widgets.map { it.name }.toTypedArray<CharSequence>(),
        widgets.map { it.inStatus }.toBooleanArray(),
      ) { _, which, checked ->
        AppWidgetStore.setInStatus(context, widgets[which].id, checked)
      }
      .setPositiveButton(android.R.string.ok, null)
      .show()
  }

  private fun move(item: StatusItem, offset: Int): Boolean {
    val newIndex = StatusSettings.move(prefs, item, offset, hidden) ?: return false
    shownOrder().forEachIndexed { index, it ->
      findPreference<StatusItemPreference>(it.name)?.order = index * 2
    }
    placeWidgetsRow()
    focusAfterMove(newIndex)
    return true
  }

  /**
   * Moves accessibility focus to the item at its new place. Changing the order rebuilds the list
   * after the adapter syncs and the list lays out again, and until then the focused row shows
   * another item.
   */
  private fun focusAfterMove(index: Int) {
    val list = listView ?: return
    val count = shownOrder().size
    // Widgets in status readout is a row of its own, after App widgets, when it is shown.
    val widgetsIndex = shownOrder().indexOf(StatusItem.APP_WIDGETS)
    val position = if (widgetsRow.isVisible && widgetsIndex in 0 until index) index + 1 else index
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
            list.scrollToPosition(position)
            val row = list.findViewHolderForAdapterPosition(position)?.itemView ?: return
            row.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null)
            announce(row, positionText(row, index, count))
          }
        }
      )
    }
  }

  private inner class StatusItemPreference(context: Context, private val item: StatusItem) :
    CheckBoxPreference(context) {
    init {
      key = item.name
      isPersistent = false
      layoutResource = R.layout.listitem_2texts
      setTitle(item.title)
      if (item.summary != 0) {
        setSummary(item.summary)
      }
      isChecked = StatusSettings.isEnabled(prefs, item)
      setOnPreferenceChangeListener { _, newValue ->
        StatusSettings.setEnabled(prefs, item, newValue as Boolean)
        if (item == StatusItem.APP_WIDGETS) {
          // After the click is handled, as showing the row changes the list.
          listView?.post { if (isAdded) placeWidgetsRow() }
        }
        true
      }
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
      super.onBindViewHolder(holder)
      // Rows are reused for other items, so every bind replaces the actions.
      val order = shownOrder()
      val index = order.indexOf(item)
      setMoveActions(holder.itemView, index, order.size, { order.map { context.getString(it.title) } }) {
        move(item, it)
      }
    }
  }

  private companion object {
    const val KEY_WIDGETS_ROW = "status_app_widgets"
  }
}
