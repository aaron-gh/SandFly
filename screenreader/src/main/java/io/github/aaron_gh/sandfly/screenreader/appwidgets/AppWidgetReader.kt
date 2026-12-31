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
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.SizeF
import android.view.ContextThemeWrapper
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import androidx.annotation.MainThread
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.R
import java.util.IdentityHashMap
import java.util.function.Consumer

/**
 * Reads the text of the widgets added in App widgets, with a widget host of SandFly's own.
 *
 * The host doesn't listen for updates: the system keeps the views each provider sent last, and a
 * read makes the widget's view from them, lays it out at the widget's size outside any window,
 * takes its text, and lets the view go. Nothing is inflated between reads, and there is nothing to
 * stop listening to. Lists and grids of widgets that load their items from the app's service are
 * given up to [WAIT_MS] to load.
 */
object AppWidgetReader {
  private const val TAG = "AppWidgetReader"

  /** SandFly's widget host. Host ids are SandFly's own, so any number works; it must not change. */
  private const val HOST_ID = 0x5AF1

  /** The longest a read waits for the items of lists to load. */
  @VisibleForTesting const val WAIT_MS = 2_500L

  /** How long the items of lists have to stay the same before they are read. */
  private const val SETTLE_MS = 400L

  /** How often a read looks at the lists that are loading. */
  private const val POLL_MS = 100L

  /** The size given to a widget that can grow, in dp, when it can be that large. */
  private const val WIDTH_DP = 320
  private const val HEIGHT_DP = 180
  private const val MIN_DP = 40
  private const val MAX_DP = 800

  /** The adapter of lists that load their items from the app's service. */
  private const val REMOTE_ADAPTER = "android.widget.RemoteViewsAdapter"

  /** What a read found. */
  sealed interface Result {
    /** The texts the widget shows, in order, which can be none. */
    data class Text(val parts: List<String>) : Result

    /** The widget is gone, its app is uninstalled, or its view couldn't be made. */
    data object Unavailable : Result
  }

  @Volatile private var host: ReaderHost? = null

  /** Whether this device has app widgets. Watches and many TVs don't. */
  @JvmStatic
  fun isSupported(context: Context): Boolean =
    context.packageManager.hasSystemFeature(PackageManager.FEATURE_APP_WIDGETS) && manager(context) != null

  fun manager(context: Context): AppWidgetManager? =
    try {
      AppWidgetManager.getInstance(context.applicationContext ?: context)
    } catch (e: RuntimeException) {
      null
    }

  @Synchronized
  private fun host(context: Context): ReaderHost =
    host ?: ReaderHost(context.applicationContext ?: context).also { host = it }

  /** A new widget id of SandFly's host, for a widget to be bound to. */
  fun allocateId(context: Context): Int = host(context).allocateAppWidgetId()

  /** Deletes a widget of SandFly's host, which the provider is told of. */
  fun deleteId(context: Context, id: Int) {
    try {
      host(context).deleteAppWidgetId(id)
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Widget %d not deleted: %s", id, e)
    }
  }

  /** The ids of the widgets the system keeps for SandFly's host, or null without app widgets. */
  fun hostIds(context: Context): IntArray? = if (isSupported(context)) host(context).appWidgetIds else null

  /** The provider of widget [id], or null when the widget or its app is gone. */
  fun providerInfo(context: Context, id: Int): AppWidgetProviderInfo? =
    try {
      manager(context)?.getAppWidgetInfo(id)
    } catch (e: RuntimeException) {
      null
    }

  /** Whether the widget's settings can be opened again after it was added. */
  fun isReconfigurable(info: AppWidgetProviderInfo): Boolean =
    info.configure != null &&
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
      info.widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_RECONFIGURABLE != 0

  /** Whether the widget's settings have to be opened as it is added. */
  fun needsConfiguration(info: AppWidgetProviderInfo): Boolean =
    info.configure != null &&
      (Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
        info.widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_CONFIGURATION_OPTIONAL == 0)

  /** Opens the settings of widget [id], whose result [activity] gets with [requestCode]. */
  fun startConfiguration(activity: Activity, id: Int, requestCode: Int) {
    host(activity).startAppWidgetConfigureActivityForResult(activity, id, 0, requestCode, null)
  }

  /**
   * The size a widget is read at, in dp: its smallest size, or one a phone's home screen gives
   * a widget that can grow, within the size it can grow to.
   */
  @VisibleForTesting
  internal fun sizeDp(info: AppWidgetProviderInfo, density: Float): Pair<Int, Int> {
    fun dp(px: Int) = (px / density).toInt()
    val horizontal = info.resizeMode and AppWidgetProviderInfo.RESIZE_HORIZONTAL != 0
    val vertical = info.resizeMode and AppWidgetProviderInfo.RESIZE_VERTICAL != 0
    val maxWidth = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) dp(info.maxResizeWidth) else 0
    val maxHeight = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) dp(info.maxResizeHeight) else 0
    var width = dp(info.minWidth)
    var height = dp(info.minHeight)
    if (horizontal && width < WIDTH_DP) width = if (maxWidth > 0) minOf(WIDTH_DP, maxOf(maxWidth, width)) else WIDTH_DP
    if (vertical && height < HEIGHT_DP) height = if (maxHeight > 0) minOf(HEIGHT_DP, maxOf(maxHeight, height)) else HEIGHT_DP
    return width.coerceIn(MIN_DP, MAX_DP) to height.coerceIn(MIN_DP, MAX_DP)
  }

  /** The options that tell the provider the size the widget is read at, for its layout. */
  fun sizeOptions(context: Context, info: AppWidgetProviderInfo): Bundle {
    val (width, height) = sizeDp(info, context.resources.displayMetrics.density)
    return Bundle().apply {
      putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, width)
      putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, width)
      putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, height)
      putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, height)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        putParcelableArrayList(
          AppWidgetManager.OPTION_APPWIDGET_SIZES,
          arrayListOf(SizeF(width.toFloat(), height.toFloat())),
        )
      }
    }
  }

  /** Reads widget [id] and calls [onDone] with what it shows, at once or within [WAIT_MS]. */
  @MainThread
  fun read(context: Context, id: Int, onDone: (Result) -> Unit) {
    val app = context.applicationContext ?: context
    val info = providerInfo(app, id)
    if (info == null || !isSupported(app)) {
      onDone(Result.Unavailable)
      return
    }
    val density = app.resources.displayMetrics.density
    val (width, height) = sizeDp(info, density)
    val view =
      try {
        // Widget layouts take colors and styles from the host's theme.
        host(app).createView(ContextThemeWrapper(app, android.R.style.Theme_DeviceDefault), id, info)
          as? ReaderHostView
      } catch (e: Exception) {
        LogUtils.w(TAG, "Widget %d not made: %s", id, e)
        null
      } catch (e: OutOfMemoryError) {
        // The provider's views are untrusted; a huge picture in one must not end SandFly.
        LogUtils.w(TAG, "Widget %d too large", id)
        null
      }
    if (view == null || view.failed) {
      release()
      onDone(Result.Unavailable)
      return
    }
    Reading(view, (width * density).toInt(), (height * density).toInt(), onDone).start()
  }

  /**
   * Reads widget [id] for the Read widget command, and calls [onDone] with the text to speak: its
   * texts, or that it has none or isn't available.
   */
  @JvmStatic
  @MainThread
  fun readForSpeech(context: Context, id: Int, onDone: Consumer<String>) {
    read(context, id) { result ->
      val text =
        when (result) {
          is Result.Text ->
            if (result.parts.isEmpty()) context.getString(R.string.app_widget_no_text)
            else AppWidgetText.join(result.parts)
          Result.Unavailable -> context.getString(R.string.app_widget_not_available)
        }
      onDone.accept(text)
    }
  }

  /**
   * Reads [widgets] for the status readout, and calls [onDone] with "name: text" for each that
   * shows text, in order.
   */
  @JvmStatic
  @MainThread
  fun readForStatus(context: Context, widgets: List<SavedWidget>, onDone: Consumer<List<String>>) {
    if (widgets.isEmpty()) {
      onDone.accept(emptyList())
      return
    }
    val texts = arrayOfNulls<String>(widgets.size)
    var left = widgets.size
    widgets.forEachIndexed { index, widget ->
      read(context, widget.id) { result ->
        val parts = (result as? Result.Text)?.parts.orEmpty()
        if (parts.isNotEmpty()) {
          texts[index] = context.getString(R.string.app_widget_label_value, widget.name, AppWidgetText.join(parts))
        }
        if (--left == 0) onDone.accept(texts.filterNotNull())
      }
    }
  }

  /** Drops the views the host keeps, which nothing updates. */
  private fun release() {
    host?.release()
  }

  /** The lists in [view] whose items may still load: those without an adapter yet, or with one that loads from the app. */
  private fun loadingLists(view: View, depth: Int = 0, out: MutableList<AdapterView<*>> = ArrayList()): List<AdapterView<*>> {
    if (depth > AppWidgetText.MAX_DEPTH || out.size >= MAX_LOADING_LISTS) return out
    if (view is AdapterView<*>) {
      // A list without items is hidden for its empty view, so its own visibility doesn't count.
      val adapter = view.adapter
      if (adapter == null || adapter.javaClass.name == REMOTE_ADAPTER) out += view
      return out
    }
    if (view.visibility != View.VISIBLE || view !is ViewGroup) return out
    for (i in 0 until view.childCount) {
      view.getChildAt(i)?.let { loadingLists(it, depth + 1, out) }
    }
    return out
  }

  private const val MAX_LOADING_LISTS = 10

  /** One read of a widget's view, which waits for lists to load when it has any. */
  private class Reading(
    private val view: ReaderHostView,
    private val width: Int,
    private val height: Int,
    private val onDone: (Result) -> Unit,
  ) {
    private val handler = Handler(Looper.getMainLooper())
    private val started = SystemClock.uptimeMillis()
    private var lastChange = started
    private var done = false
    private val counts = IdentityHashMap<AdapterView<*>, Int>()
    // The item views made for each list. An item of a list that loads from the app fills its view
    // when it has loaded, so the same view is given back to the adapter.
    private val itemViews = IdentityHashMap<AdapterView<*>, Array<View?>>()
    private val step = Runnable { step() }

    fun start() {
      if (!layOut()) {
        finish(failed = true)
        return
      }
      if (loadingLists(view).isEmpty()) finish() else step()
    }

    private fun step() {
      if (done) return
      val now = SystemClock.uptimeMillis()
      var waiting = false
      try {
        for (list in loadingLists(view)) {
          val adapter = list.adapter
          if (adapter == null) {
            waiting = true
            continue
          }
          val count = adapter.count
          if (counts[list] != count) {
            counts[list] = count
            lastChange = now
            // Asking for the items starts loading them.
            AppWidgetText.positions(list).forEach { itemView(list, it) }
          }
        }
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Widget lists not read: %s", e)
        finish()
        return
      }
      if ((!waiting && now - lastChange >= SETTLE_MS) || now - started >= WAIT_MS) {
        finish()
      } else {
        handler.postDelayed(step, POLL_MS)
      }
    }

    private fun itemView(list: AdapterView<*>, position: Int): View? {
      val views = itemViews.getOrPut(list) { arrayOfNulls(AppWidgetText.MAX_ITEMS) }
      val slot = position.takeIf { it in views.indices }
      return try {
        list.adapter?.getView(position, slot?.let { views[it] }, list)?.also { if (slot != null) views[slot] = it }
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Widget item %d not read: %s", position, e)
        null
      }
    }

    /** Lays the view out at the widget's size. The second pass applies a layout chosen for that size. */
    private fun layOut(): Boolean =
      try {
        repeat(2) {
          view.measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY),
          )
          view.layout(0, 0, width, height)
        }
        true
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Widget not laid out: %s", e)
        false
      }

    private fun finish(failed: Boolean = false) {
      if (done) return
      done = true
      handler.removeCallbacks(step)
      val result =
        if (failed || !layOut() || view.failed) {
          Result.Unavailable
        } else {
          try {
            Result.Text(AppWidgetText.extract(view) { list, position -> itemView(list, position) })
          } catch (e: RuntimeException) {
            LogUtils.w(TAG, "Widget text not read: %s", e)
            Result.Unavailable
          }
        }
      itemViews.clear()
      counts.clear()
      release()
      onDone(result)
    }
  }

  /** The host, whose views note when the widget's views couldn't be made. */
  private class ReaderHost(context: Context) : AppWidgetHost(context, HOST_ID) {
    override fun onCreateView(context: Context, appWidgetId: Int, appWidget: AppWidgetProviderInfo?): AppWidgetHostView =
      ReaderHostView(context)

    fun release() {
      clearViews()
    }
  }

  private class ReaderHostView(context: Context) : AppWidgetHostView(context) {
    /** Whether the view shows the error view, as the widget's views couldn't be applied. */
    var failed = false
      private set

    override fun getErrorView(): View {
      failed = true
      return super.getErrorView()
    }
  }
}
