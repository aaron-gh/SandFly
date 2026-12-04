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

package io.github.aaron_gh.sandfly.screenreader.overview

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnPreDraw
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.preference.base.announce
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuGrants
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuShell
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

/**
 * SandFly's own overview, opened by the Overview action instead of the launcher's. It lists the
 * recent tasks as a column of rows that the screen reader moves through in order, most recent first,
 * or last with Most recent app at the bottom: the most recent is the app the overview was opened
 * from. A double tap switches to a task; Close, Split screen and App info are actions of its row.
 * Close all and System overview are floating buttons at the bottom left and bottom right. With
 * Columns above 1, the rows are a grid, filled a row at a time, its cells at least as tall as they
 * are wide and stretched to fill the window when the grid is shorter. The Overview action, performed
 * again while this is on screen, switches to the previous app.
 *
 * Without Shizuku, it lists the apps of SandFly's own list, without Close, Split screen and Close
 * all.
 */
class OverviewActivity : AppCompatActivity() {
  private lateinit var scroll: ScrollView
  /** Holds [column], at the top of the window or at the bottom with [newestLast]. */
  private lateinit var content: LinearLayout
  /** The message and the tasks' rows, in [columns] columns. */
  private lateinit var column: GridLayout
  private lateinit var message: TextView
  private lateinit var closeAll: ExtendedFloatingActionButton
  private lateinit var systemOverview: ExtendedFloatingActionButton

  /** Whether the most recent task is listed last, with the list opening scrolled to its end. */
  private var newestLast = false

  /** The number of columns: 1 is a list. */
  private var columns = 1

  /** A row per task, kept so that a focused row stays focused when the list changes. */
  private val rows = HashMap<Any, TextView>()
  private var tasks: List<RecentTask> = emptyList()

  /** Whether [tasks] is SandFly's own list of apps, which can be opened but not closed. */
  private var ownList = false

  /** The view in the list that has accessibility focus, if one has. */
  private var focusedView: View? = null

  /** The button below the list that has accessibility focus, if one has. */
  private var focusedButton: View? = null

  /** Whether the list has just opened, so focus goes to the most recent task. */
  private var opening = false

  /**
   * The place in the list of an app that was just closed, where focus goes next. SandFly's actions
   * menu took focus from its row, so the row being read can't be followed.
   */
  private var focusIndex: Int? = null

  /** The view that gets accessibility focus when the overview's window has input focus. */
  private var pendingFocus: View? = null
  private var loaded = false

  /** Whether the system's overview is open behind this one. */
  private var overSystemOverview = false

  /** Back returns to where the system's overview was opened, not to the system's overview. */
  private val leaveSystemOverview =
    object : OnBackPressedCallback(false) {
      override fun handleOnBackPressed() {
        val task = tasks.firstOrNull()
        if (task != null && !SystemOverviewRedirect.openedFromHome()) {
          switchTo(task)
        } else {
          SandFlyService.getInstance()?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)
          finish()
        }
      }
    }

  private var loading = false
  private var loadAgain = false

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setTitle(R.string.overview_title)
    column = GridLayout(this).apply { accessibilityDelegate = ColumnDelegate() }
    content =
      LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        addView(
          column,
          LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
          ),
        )
      }
    message = textRow()
    closeAll =
      button(R.string.overview_close_all, Gravity.BOTTOM or Gravity.START) { closeAll() }.apply {
        visibility = View.GONE
      }
    systemOverview =
      button(R.string.overview_system, Gravity.BOTTOM or Gravity.END) { openSystemOverview() }
    scroll =
      ScrollView(this).apply {
        isFillViewport = true
        clipToPadding = false
        addView(content)
      }
    // The list scrolls clear of the buttons, which cover its end.
    systemOverview.addOnLayoutChangeListener { view, _, _, _, _, _, _, _, _ ->
      val bottom = view.height + 2 * dp(BUTTON_MARGIN_DP)
      if (scroll.paddingBottom != bottom) {
        scroll.setPadding(0, 0, 0, bottom)
        scroll.post { sizeCells() }
      }
    }
    // Cell sizes follow the window's size and the space the buttons leave.
    scroll.addOnLayoutChangeListener { _, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
      if (right - left != oldRight - oldLeft || bottom - top != oldBottom - oldTop) {
        scroll.post { sizeCells() }
      }
    }
    val root =
      FrameLayout(this).apply {
        addView(scroll, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        addView(closeAll)
        addView(systemOverview)
        accessibilityDelegate = ButtonFocusTracker()
      }
    ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
      val bars =
        insets.getInsets(
          WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
      view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
      insets
    }
    setContentView(root)
    onBackPressedDispatcher.addCallback(this, leaveSystemOverview)
    readIntent()
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    readIntent()
  }

  private fun readIntent() {
    overSystemOverview = intent.getBooleanExtra(EXTRA_OVER_SYSTEM_OVERVIEW, false)
    leaveSystemOverview.isEnabled = overSystemOverview
  }

  private fun openSystemOverview() {
    val service = SandFlyService.getInstance()
    if (overSystemOverview) {
      service?.let { SystemOverviewRedirect.showCoveredOverview(it) }
    } else {
      SystemOverviewRedirect.keepSystemOverview()
      service?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_RECENTS)
    }
    finish()
  }

  override fun onStart() {
    super.onStart()
    newestLast = RecentTasks.isNewestLast(this)
    // A short list sits at the bottom, beside the buttons.
    content.gravity = if (newestLast) Gravity.BOTTOM else Gravity.TOP
    columns = RecentTasks.columns(this)
    column.columnCount = columns
    // The message spans the whole width.
    message.layoutParams = cellParams(span = columns)
    opening = true
    loaded = false
    ShizukuShell.hold(this)
    show()
    load()
  }

  override fun onResume() {
    super.onResume()
    resumed++
    SystemOverviewRedirect.onOverviewShown()
  }

  override fun onPause() {
    resumed--
    super.onPause()
  }

  override fun onStop() {
    ShizukuShell.release()
    super.onStop()
    // Like the system's overview, this one closes when the user leaves it.
    if (!isChangingConfigurations) {
      finish()
    }
  }

  private fun load() {
    if (loading) {
      loadAgain = true
      return
    }
    loading = true
    if (!RecentTasks.isAvailable(this)) {
      RecentApps.load(this) { onLoaded(it, own = true) }
      return
    }
    RecentTasks.load(this) { result ->
      if (result != null) {
        onLoaded(result, own = false)
      } else {
        RecentApps.load(this) { onLoaded(it, own = true) }
      }
    }
  }

  private fun onLoaded(result: List<RecentTask>, own: Boolean) {
    loading = false
    if (isFinishing || isDestroyed) return
    if (loadAgain) {
      loadAgain = false
      load()
      return
    }
    loaded = true
    ownList = own
    tasks = result
    show()
  }

  private fun show() {
    val views = ArrayList<View>()
    when {
      !loaded -> R.string.overview_loading
      tasks.isEmpty() -> R.string.overview_empty
      else -> null
    }?.let {
      message.setText(it)
      views += message
    }
    rows.keys.retainAll(tasks.map { it.key }.toSet())
    shownTasks().forEachIndexed { position, task ->
      views += row(task).also { bind(it, task, position) }
    }
    closeAll.visibility = if (tasks.isNotEmpty() && !ownList) View.VISIBLE else View.GONE
    var focusAfter: View? = null
    var scrollToEnd = false
    if (opening && loaded) {
      // Otherwise focus can start on whatever the screen reader focused last in this window. Focus
      // the user moved to a button while the list loaded stays there.
      opening = false
      if (focusedButton == null && (focusedView == null || focusedView === message)) {
        focusedView = null
        focusAfter = if (newestLast) views.last() else views.first()
      }
      scrollToEnd = newestLast
    }
    focusIndex?.let { index ->
      focusIndex = null
      focusAfter = views[minOf(index, views.size - 1)]
    }
    // The view being read was removed: focus moves to the one that takes its place.
    focusedView
      ?.takeIf { it !in views }
      ?.let { column.indexOfChild(it) }
      ?.takeIf { it >= 0 }
      ?.let { index ->
        focusedView = null
        focusAfter = views[minOf(index, views.size - 1)]
      }
    setChildren(views)
    sizeCells()
    if (scrollToEnd) {
      scroll.doOnPreDraw { scroll.scrollTo(0, content.height) }
    }
    focusAfter?.let { focus(it) }
  }

  /**
   * Makes the grid's cells at least as tall as they are wide, up to half the space above the
   * buttons, and as tall as that space divided among the grid's rows when they fit there. A list
   * keeps rows of its text's height.
   */
  private fun sizeCells() {
    val gridRows = if (columns > 1 && tasks.isNotEmpty()) (tasks.size + columns - 1) / columns else null
    var height = dp(ROW_MIN_HEIGHT_DP)
    if (gridRows != null && scroll.width > 0) {
      val viewport = scroll.height - scroll.paddingTop - scroll.paddingBottom
      height = maxOf(height, minOf(scroll.width / columns, viewport / 2), viewport / gridRows)
    }
    for (row in rows.values) {
      row.gravity = if (gridRows != null) Gravity.CENTER else Gravity.TOP or Gravity.START
      if (row.minHeight != height) {
        row.minHeight = height
      }
    }
  }

  /** The tasks in the order they are listed. */
  private fun shownTasks(): List<RecentTask> = if (newestLast) tasks.asReversed() else tasks

  /**
   * Moves accessibility focus to [view] once the overview's window has input focus. While SandFly's
   * actions menu is open, it has the focus, and the screen reader says the overview's title when it
   * closes: focus moved before then isn't said.
   */
  private fun focus(view: View) {
    pendingFocus = view
    if (hasWindowFocus()) {
      view.post { focusPending() }
    }
  }

  private fun focusPending() {
    val view = pendingFocus ?: return
    pendingFocus = null
    if (view.parent === column) {
      view.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null)
    }
  }

  override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    if (hasFocus && pendingFocus != null) {
      column.postDelayed({ focusPending() }, REFOCUS_DELAY_MS)
    }
  }

  private fun row(task: RecentTask): TextView =
    rows.getOrPut(task.key) {
      textRow().apply {
        val delegate = RowDelegate()
        accessibilityDelegate = delegate
        setTag(R.id.overview_row_delegate, delegate)
      }
    }

  /**
   * Delete closes the app whose row the screen reader is on. Input focus can be on another row,
   * since the screen reader moves only its own focus.
   */
  override fun dispatchKeyEvent(event: KeyEvent): Boolean {
    if (event.keyCode == KeyEvent.KEYCODE_DEL || event.keyCode == KeyEvent.KEYCODE_FORWARD_DEL) {
      val task = (focusedView?.getTag(R.id.overview_row_delegate) as? RowDelegate)?.task
      if (task != null && !ownList) {
        if (event.action == KeyEvent.ACTION_UP) {
          close(task)
        }
        return true
      }
    }
    return super.dispatchKeyEvent(event)
  }

  private fun bind(row: TextView, task: RecentTask, position: Int) {
    val name = task.name(this)
    row.text = name
    row.contentDescription = name
    row.setOnClickListener { switchTo(task) }
    (row.getTag(R.id.overview_row_delegate) as RowDelegate).set(task, position)
  }

  private fun switchTo(task: RecentTask) {
    RecentTasks.open(this, task) { worked ->
      if (!worked) {
        announce(column, getString(R.string.overview_failed))
        // The task may be gone: Android removes a task it couldn't restore.
        load()
      }
      // On success, the task covers the overview, which closes when it stops.
    }
  }

  private fun close(task: RecentTask) {
    RecentTasks.close(this, task) { worked ->
      if (!worked) {
        announce(column, getString(R.string.overview_failed))
        return@close
      }
      announce(column, getString(R.string.overview_closed, task.appLabel))
      shownTasks().indexOfFirst { it.id == task.id }.takeIf { it >= 0 }?.let { focusIndex = it }
      tasks = tasks.filter { it.id != task.id }
      show()
      load()
    }
  }

  private fun closeAll() {
    val all = tasks
    var left = all.size
    var failed = false
    for (task in all) {
      RecentTasks.close(this, task) { worked ->
        failed = failed || !worked
        if (--left == 0) {
          if (failed) {
            announce(column, getString(R.string.overview_failed))
            load()
          } else {
            // Like the system's overview, Close all leaves for the home screen.
            SandFlyService.getInstance()?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)
            finish()
          }
        }
      }
    }
  }

  /** Puts [task] in split screen beside the app the overview was opened from. */
  private fun split(task: RecentTask) {
    val front = tasks.firstOrNull() ?: return
    RecentTasks.split(this, front, task) { worked ->
      if (!worked) {
        announce(column, getString(R.string.overview_split_failed))
      }
    }
  }

  /**
   * Opens the app's App info page in Settings, in the task's profile: the work profile's page for a
   * work app, which Settings' own intent can't open from the personal profile.
   */
  private fun openAppInfo(task: RecentTask) {
    runCatching {
      getSystemService(LauncherApps::class.java)
        .startAppDetailsActivity(
          task.component ?: ComponentName(task.packageName, ""),
          task.user,
          null,
          null,
        )
    }
      .recoverCatching {
        startActivity(
          Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", task.packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
      }
  }

  /** Tells the screen reader the list's size, and notes which of its views has focus. */
  private inner class ColumnDelegate : View.AccessibilityDelegate() {
    @Suppress("DEPRECATION") // CollectionInfo's constructor needs Android 13.
    override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfo) {
      super.onInitializeAccessibilityNodeInfo(host, info)
      if (tasks.isNotEmpty()) {
        info.collectionInfo =
          AccessibilityNodeInfo.CollectionInfo.obtain(
            (tasks.size + columns - 1) / columns,
            columns,
            false,
          )
      }
    }

    override fun onRequestSendAccessibilityEvent(
      host: ViewGroup,
      child: View,
      event: AccessibilityEvent,
    ): Boolean {
      when (event.eventType) {
        AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED -> focusedView = child
        AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUS_CLEARED ->
          if (focusedView === child) {
            focusedView = null
          }
      }
      return super.onRequestSendAccessibilityEvent(host, child, event)
    }
  }

  /** Notes which of the buttons below the list has focus. */
  private inner class ButtonFocusTracker : View.AccessibilityDelegate() {
    override fun onRequestSendAccessibilityEvent(
      host: ViewGroup,
      child: View,
      event: AccessibilityEvent,
    ): Boolean {
      if (child !== scroll) {
        when (event.eventType) {
          AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED -> focusedButton = child
          AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUS_CLEARED ->
            if (focusedButton === child) {
              focusedButton = null
            }
        }
      }
      return super.onRequestSendAccessibilityEvent(host, child, event)
    }
  }

  /** Gives a task's row its place in the list and the actions Close, Split screen and App info. */
  private inner class RowDelegate : View.AccessibilityDelegate() {
    var task: RecentTask? = null
      private set
    /** The row's place in the list. */
    private var position = 0

    fun set(task: RecentTask, position: Int) {
      this.task = task
      this.position = position
    }

    @Suppress("DEPRECATION") // CollectionItemInfo's constructor needs Android 13.
    override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfo) {
      super.onInitializeAccessibilityNodeInfo(host, info)
      val task = task ?: return
      info.collectionItemInfo =
        AccessibilityNodeInfo.CollectionItemInfo.obtain(
          position / columns,
          1,
          position % columns,
          1,
          false,
        )
      if (!ownList) {
        info.addAction(AccessibilityAction(R.id.overview_close_action, getString(R.string.overview_close)))
      }
      // The most recent task is the one a split goes beside.
      if (!ownList && task.id != tasks.firstOrNull()?.id) {
        info.addAction(AccessibilityAction(R.id.overview_split_action, getString(R.string.overview_split)))
      }
      info.addAction(AccessibilityAction(R.id.overview_app_info_action, getString(R.string.overview_app_info)))
    }

    override fun performAccessibilityAction(host: View, action: Int, args: Bundle?): Boolean {
      val task = task ?: return super.performAccessibilityAction(host, action, args)
      when (action) {
        R.id.overview_close_action -> close(task)
        R.id.overview_split_action -> split(task)
        R.id.overview_app_info_action -> openAppInfo(task)
        else -> return super.performAccessibilityAction(host, action, args)
      }
      return true
    }
  }

  /**
   * Puts [views] in the column in order, moving only the views that are out of place. A view taken
   * out of the window loses accessibility focus, so the others stay where they are.
   */
  private fun setChildren(views: List<View>) {
    val wanted = views.toSet()
    for (i in column.childCount - 1 downTo 0) {
      if (column.getChildAt(i) !in wanted) {
        column.removeViewAt(i)
      }
    }
    views.forEachIndexed { index, view ->
      if (column.getChildAt(index) !== view) {
        (view.parent as? ViewGroup)?.removeView(view)
        column.addView(view, index)
      }
    }
  }

  private fun textRow(): TextView =
    TextView(this).apply {
      val padding = dp(16)
      setPadding(padding, padding, padding, padding)
      minHeight = dp(ROW_MIN_HEIGHT_DP)
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
      isFocusable = true
      layoutParams = cellParams()
    }

  /** A cell of the grid [span] columns wide, the columns sharing the width equally. */
  private fun cellParams(span: Int = 1): GridLayout.LayoutParams =
    GridLayout.LayoutParams(
        GridLayout.spec(GridLayout.UNDEFINED),
        GridLayout.spec(GridLayout.UNDEFINED, span, 1f),
      )
      .apply {
        width = 0
        setGravity(Gravity.FILL)
      }

  /** A floating button at [gravity] in the window. */
  private fun button(
    @StringRes text: Int,
    gravity: Int,
    onClick: () -> Unit,
  ): ExtendedFloatingActionButton =
    ExtendedFloatingActionButton(this).apply {
      setText(text)
      isAllCaps = false
      setOnClickListener { onClick() }
      layoutParams =
        FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            gravity,
          )
          .apply { dp(BUTTON_MARGIN_DP).let { setMargins(it, it, it, it) } }
    }

  private fun dp(value: Int): Int =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics)
      .toInt()

  companion object {
    private const val EXTRA_OVER_SYSTEM_OVERVIEW = "over_system_overview"

    /** Longer than the screen reader takes to say the window's title when its menu closes. */
    private const val REFOCUS_DELAY_MS = 300L

    /** The height of a row in the list, and the least height of a cell in the grid. */
    private const val ROW_MIN_HEIGHT_DP = 48

    /** Space around the floating buttons. */
    private const val BUTTON_MARGIN_DP = 16

    /**
     * The number of resumed overviews. onStop can come long after the user has left, while onPause
     * comes at once. SandFly's menus are overlays, which don't pause the overview.
     */
    private var resumed = 0

    /** The app windows on screen when the overview was last opened, as [RecentTasks.frontPackages]. */
    private var openedFromPackages: List<String> = emptyList()

    /** Whether the overview is on screen. */
    @JvmStatic fun isShown(): Boolean = resumed > 0

    /**
     * The app windows on screen when the overview on screen was opened, or null when the overview
     * isn't on screen.
     */
    fun openedFrom(): List<String>? = if (isShown()) openedFromPackages else null

    /**
     * Opens the overview in place of the system's, if the user has chosen it. When Shizuku runs but
     * doesn't allow SandFly, the user is first asked to allow it. The system's overview is kept on
     * the lock screen, and opens when there is neither Shizuku nor an app to switch to in SandFly's
     * own list.
     */
    @JvmStatic
    fun openInsteadOfSystem(service: AccessibilityService): Boolean {
      if (!RecentTasks.isEnabled(service)) {
        return false
      }
      val shizuku = ShizukuShell.isAvailable(service) && ShizukuGrants.isReady()
      if (!shizuku && !RecentApps.canSwitch()) {
        SystemOverviewRedirect.sayShizukuMissing(service)
        return false
      }
      if (service.getSystemService(KeyguardManager::class.java).isKeyguardLocked) {
        return false
      }
      openedFromPackages = RecentTasks.frontPackages(service)
      // The overview lists the app it was opened from first.
      openedFromPackages.singleOrNull()?.let { RecentApps.onAppShown(service, it) }
      val appContext = service.applicationContext
      if (!shizuku) {
        open(appContext)
        return true
      }
      ShizukuGrants.withShizukuPermission { allowed ->
        if (allowed || RecentApps.canSwitch()) {
          open(appContext)
        } else {
          SandFlyService.getInstance()?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_RECENTS)
        }
      }
      return true
    }

    private fun open(appContext: Context) {
      appContext.startActivity(
        Intent(appContext, OverviewActivity::class.java)
          .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
      )
    }

    /**
     * Opens the overview on top of the system's, which is already on screen. The app windows under
     * the system's overview aren't known, so [PreviousApp] takes the first task to be on screen.
     */
    fun openOverSystemOverview(service: AccessibilityService) {
      openedFromPackages = emptyList()
      val appContext = service.applicationContext
      appContext.startActivity(
        Intent(appContext, OverviewActivity::class.java)
          .putExtra(EXTRA_OVER_SYSTEM_OVERVIEW, true)
          .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
      )
    }
  }
}
