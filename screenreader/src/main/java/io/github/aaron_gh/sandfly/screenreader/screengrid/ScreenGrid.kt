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

package io.github.aaron_gh.sandfly.screenreader.screengrid

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.WindowManager
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.appcompat.widget.AppCompatTextView
import androidx.annotation.VisibleForTesting
import androidx.core.os.HandlerCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.libraries.utils.device.ScreenUtils
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.clipboard.ClipboardHistoryOverlay
import io.github.aaron_gh.sandfly.screenreader.dialog.BaseDialog
import io.github.aaron_gh.sandfly.screenreader.gesture.AppGestures
import io.github.aaron_gh.sandfly.screenreader.macros.PassThroughTouch
import io.github.aaron_gh.sandfly.screenreader.macros.TouchSegment
import io.github.aaron_gh.sandfly.screenreader.scripting.Scripts
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.SpeechController

/**
 * The screen grid: a transparent accessibility overlay over the whole screen, divided into cells
 * of the Columns and Rows settings, for apps that show nothing to SandFly. Each cell reads as "Row
 * 3, column 2", followed by the names of the saved points in it, and is found by touch and by
 * swipes like any item. Activating a cell closes the grid and taps the screen at the centre of the
 * cell, so that the screen the app shows next can be explored. "Name this point", a SandFly menu
 * item shown only on a cell (RuleScreenGridPoint), saves the centre of the cell under a name for
 * the screen (activity) of the app the grid was opened over (see [ScreenGridPoints]). The Saved
 * points command taps one of the points of that screen; with the grid open, the window is made untouchable for the tap so that it reaches
 * the app, and the grid stays open.
 *
 * The grid closes on Back, when the screen of another app comes in front, when the screen turns
 * off, when a call starts, and when SandFly pauses, suspends or stops. Android 11 and later, as the
 * taps are dispatched gestures. Main thread only.
 */
object ScreenGrid {
  private const val TAG = "ScreenGrid"

  private const val MIN_COLUMNS = 2
  private const val MAX_COLUMNS = 10
  private const val MIN_ROWS = 2
  private const val MAX_ROWS = 20

  /** Accessibility focus moves into a new window once it is in the window list. */
  private const val FOCUS_DELAY_MS = 300L

  /** How long the app gets to respond to a tap before the grid takes touches again. */
  private const val SETTLE_MS = 600L
  private const val REFOCUS_DELAY_MS = 150L

  /** How often, and how many times, a tap waits for another feature's touch to end. */
  private const val LOCK_RETRY_MS = 100L
  private const val LOCK_RETRIES = 10

  private const val BORDER_DP = 1
  private const val TEXT_SP = 12f

  private val handler = Handler(Looper.getMainLooper())
  private val token = Any()

  private var service: SandFlyService? = null
  private var root: GridLayoutView? = null
  private var windowParams: WindowManager.LayoutParams? = null

  /** The package of the app the grid was opened over, whose points it shows and saves. */
  private var app: String? = null

  /** The activity of [app] the grid was opened over, or null when it isn't known. */
  private var screen: String? = null
  private var nameDialog: NameDialog? = null
  private var backKeyDown = false

  @JvmStatic
  val isShowing: Boolean
    get() = root != null

  /** Opens the grid over the app in front, or closes it when it is open. */
  @JvmStatic
  fun toggle(service: SandFlyService): Boolean {
    if (isShowing) {
      close()
      speak(service, service.getString(R.string.screen_grid_closed))
      return true
    }
    return open(service)
  }

  /** Whether the commands can run: Android 11 and later, which dispatch gestures. */
  @JvmStatic fun isSupported(): Boolean = PassThroughTouch.isSupported()

  private fun open(service: SandFlyService): Boolean {
    if (!isSupported()) return false
    val packageName = frontApp(service)
    if (packageName == null) {
      speak(service, service.getString(R.string.screen_grid_no_app))
      return false
    }
    val prefs = SharedPreferencesUtils.getSharedPreferences(service)
    val columns = columns(service, prefs)
    val rows = rows(service, prefs)
    val grid = GridLayoutView(service, columns)
    for (row in 1..rows) {
      for (column in 1..columns) {
        grid.addView(cell(service, row, column))
      }
    }
    val size = ScreenUtils.getRealScreenSize(service)
    val params =
      WindowManager.LayoutParams().apply {
        type = WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
        format = PixelFormat.TRANSLUCENT
        flags =
          WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        gravity = Gravity.TOP or Gravity.START
        x = 0
        y = 0
        width = size.x
        height = size.y
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
          layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
          fitInsetsTypes = 0
        }
        title = service.getString(R.string.screen_grid_title)
      }
    try {
      service.getSystemService(WindowManager::class.java).addView(grid, params)
    } catch (e: RuntimeException) {
      LogUtils.e(TAG, "Could not show the screen grid: %s", e)
      return false
    }
    this.service = service
    root = grid
    windowParams = params
    app = packageName
    screen = Scripts.activityOf(packageName)
    // The names of the points in each cell depend on where the cells are, known once laid out,
    // also after the screen turns.
    grid.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> if (root === grid) refreshCells() }
    LogUtils.i(TAG, "Screen grid of %d x %d shown", columns, rows)
    speak(service, service.getString(R.string.screen_grid_title), uninterruptible = true)
    HandlerCompat.postDelayed(
      handler,
      { if (root === grid) focus(grid.getChildAt(0)) },
      token,
      FOCUS_DELAY_MS,
    )
    return true
  }

  /** Removes the grid, and the dialog for a name over it, without a word. */
  @JvmStatic
  fun close() {
    val view = root ?: return
    val service = service
    root = null
    windowParams = null
    app = null
    screen = null
    this.service = null
    backKeyDown = false
    nameDialog?.let {
      nameDialog = null
      it.dismissDialog()
    }
    // After the dialog, whose dismissal posts a focus move.
    handler.removeCallbacksAndMessages(token)
    try {
      service?.getSystemService(WindowManager::class.java)?.removeViewImmediate(view)
    } catch (e: IllegalArgumentException) {
      LogUtils.w(TAG, "Screen grid window was not attached: %s", e)
    }
  }

  /**
   * Called before SandFly performs the global [action]: Back closes the dialog for a name, or else
   * the grid, and actions that show another screen close the grid. Returns whether the action was
   * used up.
   */
  @JvmStatic
  fun onGlobalAction(action: Int): Boolean {
    val service = service ?: return false
    if (action == AccessibilityService.GLOBAL_ACTION_BACK) {
      back(service)
      return true
    }
    if (action in ClipboardHistoryOverlay.LEAVING_ACTIONS) close()
    return false
  }

  /**
   * Takes Back and Escape presses while the grid shows, as its window doesn't take input focus.
   * The dialog for a name takes them itself. Returns whether [event] is used up.
   */
  @JvmStatic
  fun onKeyEvent(event: KeyEvent): Boolean {
    if (event.keyCode != KeyEvent.KEYCODE_BACK && event.keyCode != KeyEvent.KEYCODE_ESCAPE) {
      return false
    }
    return when (event.action) {
      KeyEvent.ACTION_DOWN -> {
        backKeyDown = isShowing && nameDialog == null
        backKeyDown
      }
      KeyEvent.ACTION_UP -> {
        if (!backKeyDown) return false
        backKeyDown = false
        service?.let(::back)
        true
      }
      else -> false
    }
  }

  /**
   * Called when an app window of [packageName] is shown or comes in front: the grid closes for
   * another app's screen. SandFly's own windows and System UI's leave it open.
   */
  @JvmStatic
  fun onAppWindowShown(packageName: CharSequence?) {
    val service = service ?: return
    if (ClipboardHistoryOverlay.closesFor(packageName, app, service.packageName)) {
      LogUtils.d(TAG, "Closing the screen grid for a window of %s", packageName)
      close()
    }
  }

  /** Fits the grid to the screen after it turns or changes size. */
  @JvmStatic
  fun onConfigurationChanged(@Suppress("UNUSED_PARAMETER") newConfig: Configuration) {
    val service = service ?: return
    val view = root ?: return
    val params = windowParams ?: return
    val size = ScreenUtils.getRealScreenSize(service)
    if (params.width == size.x && params.height == size.y) return
    params.width = size.x
    params.height = size.y
    update(service, view, params)
  }

  /** Whether [window] is the grid's window. */
  @JvmStatic
  fun isOwnWindow(context: Context, window: AccessibilityWindowInfo): Boolean =
    isShowing &&
      window.type == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY &&
      TextUtils.equals(window.title, context.getString(R.string.screen_grid_title))

  /**
   * Opens a menu of the saved points of the screen the grid is over, or else of the screen of the
   * app in front. Choosing one taps the screen there.
   */
  @JvmStatic
  fun showSavedPoints(service: SandFlyService, eventId: EventId?): Boolean {
    if (!isSupported()) return false
    val gridApp = app
    val packageName = gridApp ?: frontApp(service)
    if (packageName == null) {
      speak(service, service.getString(R.string.screen_grid_no_app))
      return false
    }
    val appPoints = ScreenGridPoints.points(service, packageName)
    if (appPoints.isEmpty()) {
      speak(service, service.getString(R.string.saved_points_none))
      return false
    }
    val points =
      ScreenGridPoints.onScreen(appPoints, if (gridApp != null) screen else Scripts.activityOf(packageName))
    if (points.isEmpty()) {
      speak(service, service.getString(R.string.saved_points_empty))
      return false
    }
    val menuManager = service.menuManager ?: return false
    return menuManager.showChoices(
      service.getString(R.string.saved_points_title),
      points.map { it.name },
      { index -> points.getOrNull(index)?.let { tapPoint(service, it) } },
      eventId ?: EVENT_ID_UNTRACKED,
    )
  }

  /** The number of columns of the grid, from the Columns setting. */
  @VisibleForTesting
  fun columns(context: Context, prefs: SharedPreferences): Int =
    number(prefs, context.getString(R.string.pref_screen_grid_columns_key), context.getString(R.string.pref_screen_grid_columns_default))
      .coerceIn(MIN_COLUMNS, MAX_COLUMNS)

  /** The number of rows of the grid, from the Rows setting. */
  @VisibleForTesting
  fun rows(context: Context, prefs: SharedPreferences): Int =
    number(prefs, context.getString(R.string.pref_screen_grid_rows_key), context.getString(R.string.pref_screen_grid_rows_default))
      .coerceIn(MIN_ROWS, MAX_ROWS)

  private fun number(prefs: SharedPreferences, key: String, default: String): Int =
    (prefs.getString(key, default) ?: default).toIntOrNull() ?: default.toInt()

  /** The app in front, or null when it is SandFly or unknown. */
  private fun frontApp(service: SandFlyService): String? =
    AppGestures.appShown().takeIf { it.isNotEmpty() && it != service.packageName }

  private fun back(service: SandFlyService) {
    val dialog = nameDialog
    if (dialog != null) {
      dialog.dismissDialog()
      return
    }
    close()
    speak(service, service.getString(R.string.screen_grid_closed))
  }

  private fun cell(context: Context, row: Int, column: Int): CellView =
    CellView(context, row, column).apply {
      text = context.getString(R.string.quick_settings_cell, row, column)
      setOnClickListener { tapAndClose(this) }
    }

  /** Shows each cell's place and the names of the saved points in it. */
  private fun refreshCells() {
    val service = service ?: return
    val grid = root ?: return
    val packageName = app ?: return
    val points = ScreenGridPoints.onScreen(ScreenGridPoints.points(service, packageName), screen)
    val size = ScreenUtils.getRealScreenSize(service)
    for (i in 0 until grid.childCount) {
      val cell = grid.getChildAt(i) as? CellView ?: continue
      val place = service.getString(R.string.quick_settings_cell, cell.row, cell.column)
      val area = cell.screenArea()
      val names =
        if (area == null) emptyList()
        else ScreenGridPoints.inArea(points, size.x, size.y, area.left, area.top, area.right, area.bottom).map { it.name }
      val text =
        if (names.isEmpty()) place
        else service.getString(R.string.quick_settings_cell_with_item, place, names.joinToString(", "))
      // A new text lays the grid out again, which calls this again.
      if (!TextUtils.equals(cell.text, text)) cell.text = text
    }
  }

  /** Closes the grid and taps the screen at the centre of [cell]. */
  private fun tapAndClose(cell: CellView) {
    val service = service ?: return
    val area = cell.screenArea() ?: return
    close()
    tap(service, area.exactCenterX(), area.exactCenterY(), refocus = null, attempt = 0)
  }

  /** Taps the screen at [point], through the grid when it is open. */
  private fun tapPoint(service: SandFlyService, point: SavedPoint) {
    val size = ScreenUtils.getRealScreenSize(service)
    val x = point.pixelX(size.x)
    val y = point.pixelY(size.y)
    tap(service, x, y, cellAt(x, y), attempt = 0)
  }

  /**
   * Taps the screen at [x], [y], with the grid, when it is open, untouchable for the tap, and puts
   * focus on [refocus] afterwards. A tap waits up to a second for the touch of another feature,
   * such as a double tap passed to the app, to end.
   */
  private fun tap(service: SandFlyService, x: Float, y: Float, refocus: CellView?, attempt: Int) {
    if (PassThroughTouch.isLockedElsewhere(service)) {
      if (attempt < LOCK_RETRIES) {
        HandlerCompat.postDelayed(handler, { tap(service, x, y, refocus, attempt + 1) }, token, LOCK_RETRY_MS)
      } else {
        speak(service, service.getString(R.string.screen_grid_tap_failed))
      }
      return
    }
    val grid = root
    if (grid != null) setTouchable(service, grid, false)
    val segment = TouchSegment(x, y, x, y, ViewConfiguration.getTapTimeout().toLong(), false)
    val started =
      PassThroughTouch.perform(service, listOf(segment), stopped = { false }) { performed ->
        if (!performed) speak(service, service.getString(R.string.screen_grid_tap_failed))
        if (grid != null && root === grid) afterTap(service, grid, refocus)
      }
    if (!started) {
      if (grid != null && root === grid) setTouchable(service, grid, true)
      speak(service, service.getString(R.string.screen_grid_tap_failed))
    }
  }

  /** Lets the app respond to the tap, then makes the grid touchable again, focus on [refocus]. */
  private fun afterTap(service: SandFlyService, grid: GridLayoutView, refocus: CellView?) {
    HandlerCompat.postDelayed(
      handler,
      {
        if (root === grid) {
          setTouchable(service, grid, true)
          if (refocus != null) {
            HandlerCompat.postDelayed(handler, { if (root === grid) focus(refocus) }, token, REFOCUS_DELAY_MS)
          }
        }
      },
      token,
      SETTLE_MS,
    )
  }

  /**
   * Makes the grid's window untouchable, so that a dispatched tap reaches the app, or touchable
   * again. Android leaves untouchable windows out of the window list.
   */
  private fun setTouchable(service: SandFlyService, grid: GridLayoutView, touchable: Boolean) {
    val params = windowParams ?: return
    params.flags =
      if (touchable) params.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
      else params.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
    update(service, grid, params)
  }

  private fun update(service: SandFlyService, view: View, params: WindowManager.LayoutParams) {
    try {
      service.getSystemService(WindowManager::class.java).updateViewLayout(view, params)
    } catch (e: IllegalArgumentException) {
      LogUtils.w(TAG, "Screen grid window was not attached: %s", e)
    }
  }

  /** The cell of the grid at [x], [y] on the screen, or null. */
  private fun cellAt(x: Float, y: Float): CellView? {
    val grid = root ?: return null
    for (i in 0 until grid.childCount) {
      val cell = grid.getChildAt(i) as? CellView ?: continue
      val area = cell.screenArea() ?: continue
      if (x >= area.left && x < area.right && y >= area.top && y < area.bottom) return cell
    }
    return null
  }

  /**
   * Whether [node] is a cell of the grid: one of SandFly's nodes with the bounds of a cell. For the
   * Name this point item of the SandFly menu.
   */
  @JvmStatic
  fun isCell(context: Context, node: AccessibilityNodeInfoCompat): Boolean = cellOf(context, node) != null

  /** Asks for a name for the centre of the cell [node], and saves it as a point of the app. */
  @JvmStatic
  fun nameCell(context: Context, node: AccessibilityNodeInfoCompat): Boolean {
    val cell = cellOf(context, node) ?: return false
    askName(cell)
    return true
  }

  private fun cellOf(context: Context, node: AccessibilityNodeInfoCompat): CellView? {
    val grid = root ?: return null
    if (!TextUtils.equals(node.packageName, context.packageName)) return null
    val bounds = Rect()
    node.getBoundsInScreen(bounds)
    for (i in 0 until grid.childCount) {
      val cell = grid.getChildAt(i) as? CellView ?: continue
      if (cell.screenArea() == bounds) return cell
    }
    return null
  }

  /**
   * Asks for a name for the centre of [cell], and saves it as a point of the screen of the app, or
   * of every screen when the screen isn't known.
   */
  private fun askName(cell: CellView) {
    val service = service ?: return
    val packageName = app ?: return
    if (nameDialog != null) return
    val area = cell.screenArea() ?: return
    val size = ScreenUtils.getRealScreenSize(service)
    if (size.x <= 0 || size.y <= 0) return
    val place = SavedPoint("", area.exactCenterX() / size.x, area.exactCenterY() / size.y, screen)
    val existing =
      ScreenGridPoints.onScreen(ScreenGridPoints.points(service, packageName), screen).firstOrNull {
        ScreenGridPoints.isSamePlace(it, place)
      }
    val grid = root ?: return
    val dialog =
      NameDialog(service, existing?.name.orEmpty()) { name ->
        if (root !== grid) return@NameDialog
        val point = place.copy(name = name)
        if (ScreenGridPoints.save(service, packageName, point)) {
          refreshCells()
          speak(service, service.getString(R.string.screen_grid_point_saved, point.name.trim().take(ScreenGridPoints.MAX_NAME)))
        } else {
          speak(service, service.getString(R.string.screen_grid_points_full, ScreenGridPoints.MAX_POINTS))
        }
      }
    dialog.onDismissed = {
      if (nameDialog === dialog) nameDialog = null
      HandlerCompat.postDelayed(handler, { if (root === grid) focus(cell) }, token, FOCUS_DELAY_MS)
    }
    nameDialog = dialog
    dialog.setSoftInputMode(true)
    dialog.showDialog()
    dialog.updateButton()
  }

  private fun focus(view: View?) {
    view?.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null)
  }

  private fun speak(service: SandFlyService, text: String, uninterruptible: Boolean = false) {
    val options =
      SpeechController.SpeakOptions.create()
        .setFlags(FeedbackItem.FLAG_NO_HISTORY or FeedbackItem.FLAG_FORCE_FEEDBACK_ALL)
    if (uninterruptible) options.setQueueMode(SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH)
    service.feedbackReturner?.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(text, options))
  }

  /** Lays its children out in rows of [columns] cells that fill it, left to right. */
  private class GridLayoutView(context: Context, private val columns: Int) : ViewGroup(context) {
    init {
      layoutDirection = View.LAYOUT_DIRECTION_LTR
    }

    private val rows: Int
      get() = (childCount + columns - 1) / columns

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
      val width = MeasureSpec.getSize(widthMeasureSpec)
      val height = MeasureSpec.getSize(heightMeasureSpec)
      setMeasuredDimension(width, height)
      val rows = rows
      if (rows == 0) return
      for (i in 0 until childCount) {
        val column = i % columns
        val row = i / columns
        val cellWidth = edge(width, columns, column + 1) - edge(width, columns, column)
        val cellHeight = edge(height, rows, row + 1) - edge(height, rows, row)
        getChildAt(i).measure(
          MeasureSpec.makeMeasureSpec(cellWidth, MeasureSpec.EXACTLY),
          MeasureSpec.makeMeasureSpec(cellHeight, MeasureSpec.EXACTLY),
        )
      }
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
      val width = r - l
      val height = b - t
      val rows = rows
      if (rows == 0) return
      for (i in 0 until childCount) {
        val column = i % columns
        val row = i / columns
        getChildAt(i).layout(
          edge(width, columns, column),
          edge(height, rows, row),
          edge(width, columns, column + 1),
          edge(height, rows, row + 1),
        )
      }
    }

    private fun edge(size: Int, count: Int, index: Int): Int = size * index / count
  }

  /** A cell, read as its place and the names of the saved points in it. */
  @SuppressLint("ViewConstructor")
  private class CellView(context: Context, val row: Int, val column: Int) : AppCompatTextView(context) {
    init {
      gravity = Gravity.CENTER
      setTextSize(TypedValue.COMPLEX_UNIT_SP, TEXT_SP)
      setTextColor(Color.WHITE)
      setShadowLayer(2f, 0f, 0f, Color.BLACK)
      val border = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, BORDER_DP.toFloat(), resources.displayMetrics)
      background =
        GradientDrawable().apply {
          setColor(Color.TRANSPARENT)
          setStroke(border.toInt().coerceAtLeast(1), Color.argb(160, 255, 255, 255))
        }
      importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
      isFocusable = true
      isClickable = true
    }

    /** The cell's area on the screen, or null before it is laid out. */
    fun screenArea(): Rect? {
      if (width <= 0 || height <= 0) return null
      val location = IntArray(2)
      getLocationOnScreen(location)
      return Rect(location[0], location[1], location[0] + width, location[1] + height)
    }
  }

  /** Asks for the name of a point, with [initial] filled in, and gives it to [onName]. */
  private class NameDialog(
    service: SandFlyService,
    private val initial: String,
    private val onName: (String) -> Unit,
  ) : BaseDialog(service, R.string.screen_grid_name_point, service.feedbackReturner) {
    var onDismissed: (() -> Unit)? = null
    private var field: EditText? = null

    override fun handleDialogClick(buttonClicked: Int) {
      if (buttonClicked == android.content.DialogInterface.BUTTON_POSITIVE) {
        val name = field?.text?.toString()?.trim().orEmpty()
        if (name.isNotEmpty()) onName(name)
      } else {
        dismissDialog()
      }
    }

    override fun handleDialogDismiss() {
      field = null
      onDismissed?.invoke()
      onDismissed = null
    }

    override fun getMessageString(): String? = null

    override fun getCustomizedView(inflater: LayoutInflater): View {
      val padding =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20f, inflater.context.resources.displayMetrics).toInt()
      val edit =
        EditText(inflater.context).apply {
          setText(initial)
          setSelection(initial.length)
          hint = context.getString(R.string.title_pref_voice_profile_name)
          inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
          imeOptions = EditorInfo.IME_ACTION_DONE
          isSingleLine = true
          filters = arrayOf(android.text.InputFilter.LengthFilter(ScreenGridPoints.MAX_NAME))
          setPadding(padding, paddingTop, padding, paddingBottom)
          setOnEditorActionListener { _, actionId, _ ->
            if (actionId != EditorInfo.IME_ACTION_DONE) return@setOnEditorActionListener false
            val name = text.toString().trim()
            if (name.isNotEmpty()) {
              onName(name)
              dismissDialog()
            }
            true
          }
          addTextChangedListener(
            object : TextWatcher {
              override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

              override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

              override fun afterTextChanged(s: Editable?) = updateButton()
            }
          )
          requestFocus()
        }
      field = edit
      return edit
    }

    /** Lets OK save only a name that isn't blank. */
    fun updateButton() {
      setButtonEnabled(
        android.content.DialogInterface.BUTTON_POSITIVE,
        !field?.text?.toString().isNullOrBlank(),
      )
    }
  }
}
