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

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.R

/**
 * Adds a widget to SandFly's widget host, with no window of its own: it binds the widget, asking
 * Android's permission to create widgets when SandFly doesn't have it yet, then opens the widget's
 * settings when it has them, and saves the widget. It also opens the settings of a widget added
 * before. A widget whose add is refused or cancelled is deleted again.
 */
class AppWidgetAddActivity : Activity() {
  private var widgetId = 0
  private var reconfigure = false
  private var provider: ComponentName? = null
  private var name: String? = null

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    if (savedInstanceState != null) {
      // Recreated while Android's dialog or the widget's settings are open: their result comes here.
      widgetId = savedInstanceState.getInt(STATE_ID)
      reconfigure = savedInstanceState.getBoolean(STATE_RECONFIGURE)
      provider = savedInstanceState.getString(EXTRA_PROVIDER)?.let(ComponentName::unflattenFromString)
      name = savedInstanceState.getString(EXTRA_NAME)
      return
    }
    val configureId = intent.getIntExtra(EXTRA_CONFIGURE_ID, 0)
    if (configureId > 0) {
      widgetId = configureId
      reconfigure = true
      configure()
      return
    }
    provider = intent.getStringExtra(EXTRA_PROVIDER)?.let(ComponentName::unflattenFromString)
    name = intent.getStringExtra(EXTRA_NAME)
    bind()
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putInt(STATE_ID, widgetId)
    outState.putBoolean(STATE_RECONFIGURE, reconfigure)
    outState.putString(EXTRA_PROVIDER, provider?.flattenToString())
    outState.putString(EXTRA_NAME, name)
  }

  private fun bind() {
    val provider = provider
    val manager = AppWidgetReader.manager(this)
    if (provider == null || manager == null || !AppWidgetReader.isSupported(this)) {
      fail()
      return
    }
    if (AppWidgetStore.read(this).size >= AppWidgetStore.MAX_WIDGETS) {
      fail()
      return
    }
    // An add that didn't finish, such as one whose process ended, left its widget.
    AppWidgetStore.pendingId(this)?.let { AppWidgetReader.deleteId(this, it) }
    try {
      widgetId = AppWidgetReader.allocateId(this)
      AppWidgetStore.setPendingId(this, widgetId)
      val info = manager.installedProviders.firstOrNull { it.provider == provider }
      val options = info?.let { AppWidgetReader.sizeOptions(this, it) } ?: Bundle()
      if (manager.bindAppWidgetIdIfAllowed(widgetId, provider, options)) {
        configureOrSave()
        return
      }
      // Android asks whether SandFly may create widgets and read them.
      startActivityForResult(
        Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
          .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
          .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider)
          .putExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS, options),
        REQUEST_BIND,
      )
    } catch (e: RuntimeException) {
      // The app was uninstalled meanwhile, or the device has no dialog to ask with.
      LogUtils.w(TAG, "Widget not bound: %s", e)
      fail()
    }
  }

  override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
    super.onActivityResult(requestCode, resultCode, data)
    when (requestCode) {
      REQUEST_BIND -> if (resultCode == RESULT_OK) configureOrSave() else fail()
      REQUEST_CONFIGURE ->
        when {
          reconfigure -> finish()
          resultCode == RESULT_OK -> save()
          else -> fail()
        }
    }
  }

  private fun configureOrSave() {
    val info = AppWidgetReader.providerInfo(this, widgetId)
    when {
      info == null -> fail()
      AppWidgetReader.needsConfiguration(info) -> configure()
      else -> save()
    }
  }

  private fun configure() {
    try {
      AppWidgetReader.startConfiguration(this, widgetId, REQUEST_CONFIGURE)
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Widget settings not opened: %s", e)
      if (reconfigure) finish() else fail()
    }
  }

  private fun save() {
    val info = AppWidgetReader.providerInfo(this, widgetId)
    val label = name ?: info?.loadLabel(packageManager)
    val clean = AppWidgetStore.clean(label) ?: info?.provider?.packageName
    if (info == null || clean == null || !AppWidgetStore.add(this, SavedWidget(widgetId, info.provider, clean))) {
      fail()
      return
    }
    AppWidgetStore.setPendingId(this, null)
    finish()
  }

  private fun fail() {
    if (widgetId > 0 && !reconfigure) {
      AppWidgetReader.deleteId(this, widgetId)
      AppWidgetStore.setPendingId(this, null)
    }
    Toast.makeText(this, R.string.app_widget_not_added, Toast.LENGTH_SHORT).show()
    finish()
  }

  companion object {
    private const val TAG = "AppWidgetAddActivity"
    private const val EXTRA_PROVIDER = "provider"
    private const val EXTRA_NAME = "name"
    private const val EXTRA_CONFIGURE_ID = "configure_id"
    private const val STATE_ID = "widget_id"
    private const val STATE_RECONFIGURE = "reconfigure"
    private const val REQUEST_BIND = 1
    private const val REQUEST_CONFIGURE = 2

    /** Starts adding the widget of [provider], named [name]. */
    fun add(context: Context, provider: ComponentName, name: String) {
      context.startActivity(
        Intent(context, AppWidgetAddActivity::class.java)
          .putExtra(EXTRA_PROVIDER, provider.flattenToString())
          .putExtra(EXTRA_NAME, name)
      )
    }

    /** Opens the settings of widget [id]. */
    fun configure(context: Context, id: Int) {
      context.startActivity(Intent(context, AppWidgetAddActivity::class.java).putExtra(EXTRA_CONFIGURE_ID, id))
    }
  }
}
