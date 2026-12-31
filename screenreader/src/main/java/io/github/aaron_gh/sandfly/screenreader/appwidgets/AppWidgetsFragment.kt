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

import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.text.InputType
import android.widget.Toast
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationCodeFragment
import io.github.aaron_gh.sandfly.screenreader.notifications.RowAction
import java.util.concurrent.Executors

/**
 * App widgets: adds widgets of other apps to SandFly's widget host, so that their text can be read
 * by their Read widget commands, the status readout and scripts, and shows, renames and removes
 * them.
 */
class AppWidgetsFragment : NotificationCodeFragment(R.string.title_app_widgets) {

  override fun build(screen: PreferenceGroup) {
    val context = requireContext()
    if (!AppWidgetReader.isSupported(context)) return
    AppWidgetStore.sync(context)
    screen.action(getString(R.string.app_widgets_add)) { chooseProvider() }.key = "add"
    for (widget in AppWidgetStore.read(context)) {
      val info = AppWidgetReader.providerInfo(context, widget.id)
      val actions = buildList {
        add(RowAction(getString(R.string.app_widget_show_text)) { showText(widget) })
        if (info != null && AppWidgetReader.isReconfigurable(info)) {
          add(RowAction(getString(R.string.app_widget_configure)) { AppWidgetAddActivity.configure(context, widget.id) })
        }
        add(RowAction(getString(R.string.app_widget_rename)) { rename(widget) })
        add(RowAction(getString(R.string.app_widget_remove)) { removeWidget(widget) })
      }
      val summary = if (info == null) getString(R.string.app_widget_not_available) else null
      val row =
        screen.action(widget.name, summary, actions) {
          choose(widget.name, actions.map { it.label }) { actions[it].run() }
        }
      row.key = "widget${widget.id}"
    }
  }

  private fun showText(widget: SavedWidget) {
    AppWidgetReader.read(requireContext(), widget.id) { result ->
      if (!isAdded) return@read
      val text =
        when (result) {
          is AppWidgetReader.Result.Text ->
            result.parts.joinToString("\n").ifEmpty { getString(R.string.app_widget_no_text) }
          AppWidgetReader.Result.Unavailable -> getString(R.string.app_widget_not_available)
        }
      dialog().setTitle(widget.name).setMessage(text).setPositiveButton(android.R.string.ok, null).show()
    }
  }

  private fun rename(widget: SavedWidget) {
    askText(
      getString(R.string.app_widget_rename),
      text = widget.name,
      inputType = InputType.TYPE_CLASS_TEXT,
    ) { text, _, _ ->
      AppWidgetStore.rename(requireContext(), widget.id, text)
      rebuild()
      null
    }
  }

  private fun removeWidget(widget: SavedWidget) {
    dialog()
      .setTitle(getString(R.string.app_widget_remove_title, widget.name))
      .setPositiveButton(R.string.app_widget_remove) { _, _ ->
        val context = requireContext()
        AppWidgetStore.remove(context, widget.id)
        AppWidgetReader.deleteId(context, widget.id)
        rebuild()
      }
      .setNegativeButton(android.R.string.cancel, null)
      .show()
  }

  /** Asks for the app, then for one of its widgets when it has more than one, and adds it. */
  private fun chooseProvider() {
    val context = requireContext().applicationContext
    if (AppWidgetStore.read(context).size >= AppWidgetStore.MAX_WIDGETS) {
      Toast.makeText(context, R.string.app_widgets_full, Toast.LENGTH_SHORT).show()
      return
    }
    LOADER.execute {
      val providers = providers(context)
      activity?.runOnUiThread {
        if (!isAdded) return@runOnUiThread
        if (providers.isEmpty()) {
          Toast.makeText(context, R.string.app_widgets_none_installed, Toast.LENGTH_SHORT).show()
          return@runOnUiThread
        }
        val apps = providers.groupBy { it.packageName }.values.sortedBy { it.first().app.lowercase() }
        choose(getString(R.string.app_widgets_add), apps.map { it.first().app }) { index ->
          val widgets = apps[index]
          if (widgets.size == 1) {
            add(widgets.single())
          } else {
            choose(widgets.first().app, widgets.map { it.label }) { add(widgets[it]) }
          }
        }
      }
    }
  }

  private fun add(provider: Provider) {
    val name =
      if (provider.label.contains(provider.app, ignoreCase = true)) provider.label
      else getString(R.string.app_widget_label_value, provider.app, provider.label)
    AppWidgetAddActivity.add(requireContext(), provider.component, name)
  }

  /** A widget an app offers. */
  private class Provider(val packageName: String, val app: String, val label: String, val component: ComponentName)

  companion object {
    private const val TAG = "AppWidgetsFragment"

    // Loading the names of the widgets of every app reads their resources.
    private val LOADER = Executors.newSingleThreadExecutor()

    /** The widgets the apps offer for the home screen, without those hidden from widget lists, by name. */
    private fun providers(context: Context): List<Provider> {
      val manager = AppWidgetReader.manager(context) ?: return emptyList()
      val pm = context.packageManager
      return try {
        val apps = HashMap<String, String>()
        manager.installedProviders
          .filter { !hiddenFromPicker(it) }
          .map { info ->
            val packageName = info.provider.packageName
            val app = apps.getOrPut(packageName) { appName(pm, packageName) }
            val label = info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrEmpty() } ?: app
            Provider(packageName, app, label, info.provider)
          }
          .sortedBy { it.label.lowercase() }
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Widgets not listed: %s", e)
        emptyList()
      }
    }

    private fun hiddenFromPicker(info: AppWidgetProviderInfo): Boolean =
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
        info.widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_HIDE_FROM_PICKER != 0

    private fun appName(pm: PackageManager, packageName: String): String =
      try {
        pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
      } catch (e: PackageManager.NameNotFoundException) {
        packageName
      }
  }
}
