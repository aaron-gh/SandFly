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

package io.github.aaron_gh.sandfly.screenreader.clipboard

import android.annotation.SuppressLint
import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.TypedValue
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.WindowManager
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckedTextView
import android.widget.Checkable
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.core.os.HandlerCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.actor.SystemActionPerformer
import io.github.aaron_gh.sandfly.screenreader.backup.ItemFileLauncher
import io.github.aaron_gh.sandfly.screenreader.preference.PreferencesActivityUtils
import io.github.aaron_gh.sandfly.screenreader.preference.search.SettingsSearch
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuClipboard
import io.github.aaron_gh.sandfly.utils.ClipboardHistory
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.monitor.ScreenMonitor
import io.github.aaron_gh.sandfly.utils.widget.KeyboardSafeEditText
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * The texts copied, newest first, in an accessibility overlay over the screen the history was
 * opened from, which stays open under it. Each text can be pasted into the edit box the history was
 * opened from, copied again, added to the end of the clipboard's text, edited, exported to a text
 * file or removed, and the whole history exported to a text file. Opened for an edit box, a click
 * on a text pastes it; otherwise, and on a long click, it shows the text's actions, which are also
 * the row's accessibility actions. Select shows the texts as check boxes, and removes or exports
 * the checked ones. The search field at the top lists only the texts that contain its text,
 * ignoring case; Select, Export to file and the count spoken after a search use the texts found.
 * The list shows long texts shortened, and the actions use the whole text. Edit
 * and Export to file take place in [ClipboardHistoryActivity], while the window is closed; it shows
 * again when they end, without the checked texts.
 *
 * Opened for an edit box, the window doesn't take input focus, so that the edit box's window keeps
 * it and its app can read the clipboard for Paste. Opened without one, the window takes input
 * focus, as SandFly can read the clipboard only then. A click on the search field gives the window
 * input focus, for the keyboard; the edit box's app gets it back when the window closes, which
 * the paste waits for.
 *
 * Back closes a question before deleting texts, the actions of a text or Select, then the window.
 * Another app's screen, such as an incoming call, an alarm or an app opened from a notification,
 * closes the window, as does a call ringing or starting. Main thread only.
 */
object ClipboardHistoryOverlay {
  private const val TAG = "ClipboardHistoryOverlay"
  private const val TITLE_LENGTH = 500
  private const val MAX_LINES = 3
  private const val PADDING_DP = 16
  private const val MIN_ROW_HEIGHT_DP = 48
  private const val SYSTEM_UI_PACKAGE = "com.android.systemui"

  /** The accessibility action IDs of a row's actions, in order. */
  private val ROW_ACTION_IDS =
    intArrayOf(
      R.id.accessibility_custom_action_0,
      R.id.accessibility_custom_action_1,
      R.id.accessibility_custom_action_2,
      R.id.accessibility_custom_action_3,
      R.id.accessibility_custom_action_4,
      R.id.accessibility_custom_action_5,
    )

  // Accessibility focus moves into a new window once it is in the window list, and onto a new page
  // once it is laid out.
  private const val WINDOW_FOCUS_DELAY_MS = 300L
  private const val PAGE_FOCUS_DELAY_MS = 100L

  /** How long after the last change to the search field the list shows the texts found. */
  private const val SEARCH_DELAY_MS = 400L

  /** Configuration changes that rebuild the window. */
  private const val REBUILD_CHANGES =
    ActivityInfo.CONFIG_UI_MODE or
      ActivityInfo.CONFIG_LOCALE or
      ActivityInfo.CONFIG_LAYOUT_DIRECTION or
      ActivityInfo.CONFIG_FONT_SCALE or
      ActivityInfo.CONFIG_DENSITY or
      ActivityInfo.CONFIG_ORIENTATION or
      ActivityInfo.CONFIG_SCREEN_SIZE or
      ActivityInfo.CONFIG_SMALLEST_SCREEN_SIZE or
      ActivityInfo.CONFIG_SCREEN_LAYOUT

  /** Global actions that show another screen, which close the window, and the screen grid. */
  internal val LEAVING_ACTIONS =
    setOf(
      AccessibilityService.GLOBAL_ACTION_HOME,
      AccessibilityService.GLOBAL_ACTION_RECENTS,
      AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS,
      AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS,
      AccessibilityService.GLOBAL_ACTION_POWER_DIALOG,
      AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN,
      AccessibilityService.GLOBAL_ACTION_ACCESSIBILITY_ALL_APPS,
      SystemActionPerformer.GLOBAL_ACTION_SYSTEM_NOTIFICATIONS,
      SystemActionPerformer.GLOBAL_ACTION_SYSTEM_QUICK_SETTINGS,
      SystemActionPerformer.GLOBAL_ACTION_SYSTEM_OVERVIEW,
    )

  private val handler = Handler(Looper.getMainLooper())
  private val focusToken = Any()
  private val searchToken = Any()

  private var service: AccessibilityService? = null
  private var root: LinearLayout? = null
  private var windowParams: WindowManager.LayoutParams? = null
  private var shownConfig: Configuration? = null

  /** The edit box the history was opened from, which Paste pastes into. */
  private var pasteTarget: AccessibilityNodeInfo? = null

  /** The item with accessibility focus when the history opened, focused again when it closes. */
  private var focusBefore: AccessibilityNodeInfo? = null

  /** The package of the screen the history was opened over, or null if not known. */
  private var openedOver: CharSequence? = null

  /** The text of the search field; the list shows the texts that contain it. */
  private var query = ""

  /** Whether the keyboard shows for the search field once the window has input focus. */
  private var keyboardWanted = false

  /** The text whose actions are shown, or null while the list is shown. */
  private var chosen: String? = null

  /** What the window showed before [ClipboardHistoryActivity] opened, to show again after it. */
  private class Suspended(
    val target: AccessibilityNodeInfo?,
    val before: AccessibilityNodeInfo?,
    val over: CharSequence?,
    val entry: String?,
    val exported: List<String>?,
    val query: String,
  )

  private var suspended: Suspended? = null

  // The list's parts, while it is shown.
  private var entries: List<String> = emptyList()
  private var historyEmpty = true
  private var listAdapter: ArrayAdapter<String>? = null
  private var searchField: EditText? = null
  private var emptyView: TextView? = null
  private var exportButton: View? = null
  private var selectButton: View? = null
  private var clearButton: View? = null

  // Select, while it is shown: the texts checked, and the buttons for them.
  private var selecting = false
  private val selection = ClipboardSelection()
  private var removeCheckedButton: View? = null
  private var exportCheckedButton: View? = null

  /** What Back does while a question before deleting texts is shown: the page shown before it. */
  private var confirmBack: (() -> Unit)? = null

  // Whether a Back or Escape press went down while the window showed: its release is the window's.
  private var backKeyDown = false

  private val onChange: () -> Unit = { if (root != null && chosen == null) refreshList() }

  // The clipboard can be read once the window has input focus, which it doesn't have yet when it
  // is added. While Shizuku adds each copy, the history has the clipboard's text already.
  private val onWindowFocus =
    ViewTreeObserver.OnWindowFocusChangeListener { hasFocus ->
      if (hasFocus) {
        recordClipboard()
        if (keyboardWanted) {
          keyboardWanted = false
          searchField?.let(::showKeyboard)
        }
      }
    }

  @JvmStatic
  val isShowing: Boolean
    get() = root != null

  /** Opens the clipboard history from the service, for the edit box with focus. */
  @JvmStatic
  fun open(context: Context): Boolean =
    open(context, (context as? AccessibilityService)?.let(::editBoxWithFocus))

  /**
   * Opens the clipboard history from the service, for [editBox], found before a SandFly window
   * took the focus. Opened again while open, it keeps the edit box it was opened for.
   */
  @JvmStatic
  fun open(context: Context, editBox: AccessibilityNodeInfo?): Boolean {
    val service = context as? AccessibilityService ?: return false
    // The history can hold private text.
    if (ScreenMonitor.isDeviceLocked(service)) return false
    // A paste from a history closed before stops once the history opens again.
    PasteAttempts.cancel()
    suspended = null
    val wasShowing = isShowing
    val target = editBox?.takeIf { it.isEditable } ?: if (wasShowing) pasteTarget else null
    val before =
      if (wasShowing) focusBefore else service.findFocus(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY)
    val over =
      if (wasShowing) {
        openedOver
      } else {
        target?.packageName ?: before?.packageName ?: service.rootInActiveWindow?.packageName
      }
    val search = if (wasShowing) query else ""
    close(restoreFocus = false)
    return show(service, target, before, over, search = search)
  }

  /**
   * Removes the window, such as when the screen turns off or SandFly stops. The window doesn't show
   * again after [ClipboardHistoryActivity].
   */
  @JvmStatic
  fun close() {
    suspended = null
    close(restoreFocus = false)
  }

  /** The text that [ClipboardHistoryActivity] edits, or null when it doesn't edit one. */
  @JvmStatic
  val editedEntry: String?
    get() = suspended?.entry

  /**
   * The texts that [ClipboardHistoryActivity] exports, newest first, or null when it exports the
   * whole history.
   */
  @JvmStatic
  val exportedEntries: List<String>?
    get() = suspended?.exported

  /**
   * Shows the window again once [ClipboardHistoryActivity] has ended, as it was before, with focus
   * on [focusText]'s row, or else on the title. Does nothing when the window was closed meanwhile,
   * such as when the screen turned off.
   */
  @JvmStatic
  fun resume(focusText: String?) {
    val state = suspended ?: return
    suspended = null
    val service = SandFlyService.getInstance() ?: return
    if (isShowing || ScreenMonitor.isDeviceLocked(service)) return
    val target = state.target?.takeIf { it.refresh() }
    show(service, target, state.before, state.over, state.query, focusText)
  }

  /** Forgets the window, which doesn't show again after [ClipboardHistoryActivity]. */
  @JvmStatic
  fun forgetSuspended() {
    suspended = null
  }

  /** Shows the list again from the actions of a text or from Select, or else closes the window. */
  @JvmStatic
  fun back(): Boolean {
    if (!isShowing) return false
    confirmBack?.let {
      confirmBack = null
      it()
      return true
    }
    val text = chosen
    when {
      text != null -> showList(focusText = text)
      !selecting && hideKeyboard() -> {}
      selecting -> showList(focusText = null)
      else -> close(restoreFocus = true)
    }
    return true
  }

  /**
   * Called before SandFly performs the global [action]: Back goes back in the window, and actions
   * that show another screen close it. Returns whether the action was used up.
   */
  @JvmStatic
  fun onGlobalAction(action: Int): Boolean {
    if (!isShowing) return false
    if (action == AccessibilityService.GLOBAL_ACTION_BACK) return back()
    if (action in LEAVING_ACTIONS) close()
    return false
  }

  /**
   * Called when an app window of [packageName] is shown, or comes in front: the window closes when
   * it is another app's than the one it was opened over. SandFly's own windows, the history's
   * included, leave it open.
   */
  @JvmStatic
  fun onAppWindowShown(packageName: CharSequence?) {
    val service = service ?: return
    if (closesFor(packageName, openedOver, service.packageName)) {
      LogUtils.d(TAG, "Closing the clipboard history for a window of %s", packageName)
      close()
    }
  }

  /** Called when a call starts ringing or is answered or made, whose screen the window would hide. */
  @JvmStatic
  fun onCallStarted() {
    close()
  }

  /**
   * Whether a window of [windowPackage] shown over the history opened over [openedOver] closes it.
   * Windows of no known package, SandFly's own, of [ownPackage], and System UI's, such as the
   * clipboard preview that Copy shows, don't.
   */
  @JvmStatic
  fun closesFor(
    windowPackage: CharSequence?,
    openedOver: CharSequence?,
    ownPackage: CharSequence,
  ): Boolean =
    !windowPackage.isNullOrEmpty() &&
      !TextUtils.equals(windowPackage, ownPackage) &&
      !TextUtils.equals(windowPackage, SYSTEM_UI_PACKAGE) &&
      !TextUtils.equals(windowPackage, openedOver)

  /** Takes Back and Escape presses while the window shows. Returns whether [event] is used up. */
  @JvmStatic
  fun onKeyEvent(event: KeyEvent): Boolean {
    if (event.keyCode != KeyEvent.KEYCODE_BACK && event.keyCode != KeyEvent.KEYCODE_ESCAPE) {
      return false
    }
    return when (event.action) {
      KeyEvent.ACTION_DOWN -> {
        backKeyDown = isShowing
        backKeyDown
      }
      KeyEvent.ACTION_UP -> {
        if (!backKeyDown) return false
        backKeyDown = false
        back()
        true
      }
      else -> false
    }
  }

  /** Builds the window again for [newConfig], such as a new theme, language or screen size. */
  @JvmStatic
  fun onConfigurationChanged(newConfig: Configuration) {
    val service = service ?: return
    val shown = shownConfig ?: return
    if ((shown.diff(newConfig) and REBUILD_CHANGES) == 0) return
    val target = pasteTarget
    val before = focusBefore
    val over = openedOver
    val search = query
    close(restoreFocus = false)
    show(service, target, before, over, search)
  }

  /**
   * Pastes [text] into [target], an edit box: puts it on the clipboard and at the top of the
   * history, then pastes, trying again while the edit box's app is busy. Plays the complete sound
   * when the paste failed. Returns false when [text] is empty.
   */
  @JvmStatic
  fun pasteEntry(service: AccessibilityService, target: AccessibilityNodeInfo, text: String): Boolean {
    if (!ClipboardHistory.copy(service, text)) return false
    startPaste(service, target)
    return true
  }

  /** Whether [window] is the clipboard history's window. */
  @JvmStatic
  fun isOwnWindow(context: Context, window: AccessibilityWindowInfo): Boolean =
    isShowing &&
      window.type == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY &&
      TextUtils.equals(window.title, context.getString(R.string.title_clipboard_history))

  /** The edit box with accessibility focus, or else with input focus. */
  @JvmStatic
  fun editBoxWithFocus(service: AccessibilityService): AccessibilityNodeInfo? =
    listOf(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY, AccessibilityNodeInfo.FOCUS_INPUT)
      .firstNotNullOfOrNull { focus -> service.findFocus(focus)?.takeIf { it.isEditable } }

  private fun show(
    service: AccessibilityService,
    target: AccessibilityNodeInfo?,
    before: AccessibilityNodeInfo?,
    over: CharSequence?,
    search: String,
    focusText: String? = null,
  ): Boolean {
    val context = ContextThemeWrapper(service, R.style.SandFlySettings)
    val padding = dp(context, PADDING_DP)
    val content =
      LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(padding, padding, padding, padding)
        setBackgroundColor(themeColor(context, android.R.attr.colorBackground))
        // No view takes input focus until the search field is clicked. After a key press, out of
        // touch mode, Android gives input focus to the first focusable view as the window opens
        // and as views become focusable. The search field then got the keys that move SandFly
        // focus once SandFly focus reached it; the list or a button would get Enter in its place.
        descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
      }
    // Clear of the status and navigation bars and the display cutout, where the window covers them.
    ViewCompat.setOnApplyWindowInsetsListener(content) { view, insets ->
      val bars =
        insets.getInsets(
          WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
      // Clear of the keyboard too, while it shows for the search field.
      val bottom = maxOf(bars.bottom, insets.getInsets(WindowInsetsCompat.Type.ime()).bottom)
      view.setPadding(padding + bars.left, padding + bars.top, padding + bars.right, padding + bottom)
      insets
    }
    val params =
      WindowManager.LayoutParams().apply {
        type = WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
        format = PixelFormat.TRANSLUCENT
        // Without input focus, the edit box's window keeps it, and its app can paste.
        flags = if (target != null) WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE else 0
        // The keyboard shows only when the search field is clicked.
        softInputMode =
          WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
            WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
        width = WindowManager.LayoutParams.MATCH_PARENT
        height = WindowManager.LayoutParams.MATCH_PARENT
        title = service.getString(R.string.title_clipboard_history)
      }
    try {
      service.getSystemService(WindowManager::class.java).addView(content, params)
    } catch (e: RuntimeException) {
      LogUtils.e(TAG, "Could not show the clipboard history: %s", e)
      return false
    }
    this.service = service
    root = content
    windowParams = params
    query = search
    pasteTarget = target
    focusBefore = before
    openedOver = over
    shownConfig = Configuration(service.resources.configuration)
    ClipboardHistory.addListener(onChange)
    content.viewTreeObserver.addOnWindowFocusChangeListener(onWindowFocus)
    recordClipboard()
    showList(focusText = focusText, focusDelayMs = WINDOW_FOCUS_DELAY_MS)
    return true
  }

  private fun close(restoreFocus: Boolean) {
    val view = root ?: return
    val service = service
    val target = pasteTarget
    val before = focusBefore
    handler.removeCallbacksAndMessages(focusToken)
    handler.removeCallbacksAndMessages(searchToken)
    ClipboardHistory.removeListener(onChange)
    view.viewTreeObserver.removeOnWindowFocusChangeListener(onWindowFocus)
    root = null
    windowParams = null
    query = ""
    keyboardWanted = false
    this.service = null
    shownConfig = null
    pasteTarget = null
    focusBefore = null
    openedOver = null
    chosen = null
    confirmBack = null
    entries = emptyList()
    historyEmpty = true
    listAdapter = null
    forgetButtons()
    selecting = false
    selection.clear()
    try {
      service?.getSystemService(WindowManager::class.java)?.removeViewImmediate(view)
    } catch (e: IllegalArgumentException) {
      LogUtils.w(TAG, "Clipboard history window was not attached: %s", e)
    }
    if (restoreFocus) {
      (target ?: before)?.let {
        if (it.refresh()) it.performAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS)
      }
    }
  }

  /** Adds the clipboard's text to the history, if SandFly may read it now. */
  private fun recordClipboard() {
    val service = service ?: return
    if (!ShizukuClipboard.isWatching()) ClipboardHistory.recordClipboard(service)
  }

  /**
   * Shows the list of texts, and puts accessibility focus on [focusText]'s row, or else on the
   * title, after [focusDelayMs]. With [select], the texts are check boxes, with buttons for the
   * checked ones, and [checked] checked.
   */
  private fun showList(
    focusText: String?,
    focusDelayMs: Long = PAGE_FOCUS_DELAY_MS,
    select: Boolean = false,
    checked: List<String> = emptyList(),
  ) {
    val page = root ?: return
    val context = page.context
    // Select has no search field.
    if (select) hideKeyboard()
    chosen = null
    confirmBack = null
    selecting = select
    selection.clear()
    if (select) checked.forEach(selection::toggle)
    forgetButtons()
    page.removeAllViews()
    val title = heading(page, context.getString(R.string.title_clipboard_history))
    if (!select) searchField = addSearchField(page)
    // Each text's actions are also its row's accessibility actions.
    val adapter =
      if (select) {
        rows(context, emptyList(), checked = { position ->
          entries.getOrNull(position)?.let(selection::isChecked) == true
        })
      } else {
        rows(context, emptyList(), actions = { position ->
          entries.getOrNull(position)?.let { entryActions(context, it) }.orEmpty()
        })
      }
    val list = ListView(context)
    list.adapter = adapter
    list.setOnItemClickListener { _, view, position, _ ->
      val text = entries.getOrNull(position) ?: return@setOnItemClickListener
      when {
        select -> {
          // Set before the list sends the click event, which then reads the new state.
          (view as? Checkable)?.isChecked = selection.toggle(text)
          updateButtons()
        }
        pasteTarget != null -> paste(text)
        else -> showActions(text)
      }
    }
    if (!select) {
      list.setOnItemLongClickListener { _, _, position, _ ->
        val text = entries.getOrNull(position)
        text?.let(::showActions)
        text != null
      }
    }
    val empty =
      TextView(context).apply {
        setText(R.string.clipboard_history_empty)
        setTextAppearance(android.R.style.TextAppearance_Material_Body1)
      }
    page.addView(list, fillHeight())
    page.addView(empty, fillHeight())
    list.emptyView = empty
    emptyView = empty
    listAdapter = adapter
    if (select) {
      removeCheckedButton =
        button(page, R.string.notification_remove) {
          val removed = selection.checkedIn(entries)
          val remove = {
            ClipboardHistory.removeAll(context, removed)
            showList(focusText = null)
          }
          if (removed.size <= 1) {
            remove()
          } else {
            val question =
              context.resources.getQuantityString(R.plurals.confirm_delete_checked, removed.size, removed.size)
            // Cancel and Back show Select again, with the same texts checked.
            showConfirm(question, onConfirm = remove) {
              showList(focusText = null, select = true, checked = removed)
            }
          }
        }
      // Watches have no file picker.
      if (ItemFileLauncher.isAvailable) {
        exportCheckedButton =
          button(page, R.string.item_file_export) {
            openActivity(
              ClipboardHistoryActivity.MODE_EXPORT,
              entry = null,
              exported = selection.checkedIn(entries),
            )
          }
      }
      button(page, android.R.string.cancel) { showList(focusText = null) }
    } else {
      selectButton =
        button(page, R.string.clipboard_history_select) { showList(focusText = null, select = true) }
      if (ItemFileLauncher.isAvailable) {
        exportButton =
          button(page, R.string.item_file_export) {
            // With a search, the texts found.
            openActivity(
              ClipboardHistoryActivity.MODE_EXPORT,
              entry = null,
              exported = entries.takeIf { isSearching() },
            )
          }
      }
      clearButton =
        button(page, R.string.clipboard_history_clear) {
          val count = entries.size
          val clear = {
            ClipboardHistory.clear(context)
            // The list shows that it is empty; the button goes with the texts.
            showList(focusText = null)
            focusLater(PAGE_FOCUS_DELAY_MS) { emptyView }
          }
          if (count <= 1) {
            clear()
          } else {
            val question = context.resources.getQuantityString(R.plurals.confirm_delete_all, count, count)
            showConfirm(question, onConfirm = clear) { showList(focusText = null) }
          }
        }
      button(page, R.string.clipboard_history_settings) {
        openActivity(ClipboardHistoryActivity.MODE_SETTINGS, entry = null)
      }
      button(page, R.string.close_string) { close(restoreFocus = true) }
    }
    refreshList()
    val index = focusText?.let { entries.indexOf(it) } ?: -1
    if (index >= 0) {
      list.setSelection(index)
      focusLater(focusDelayMs) { list.getChildAt(index - list.firstVisiblePosition) }
    } else {
      focusLater(focusDelayMs) { title }
    }
  }

  /**
   * Shows the texts that contain the search field's text. With [announce], says how many are
   * found, while the field has text.
   */
  private fun refreshList(announce: Boolean = false) {
    val service = service ?: return
    val adapter = listAdapter ?: return
    val all = ClipboardHistory.entries(service)
    historyEmpty = all.isEmpty()
    entries = matching(all, query)
    selection.retain(entries)
    adapter.setNotifyOnChange(false)
    adapter.clear()
    adapter.addAll(entries.map(::shortened))
    adapter.notifyDataSetChanged()
    emptyView?.setText(if (historyEmpty) R.string.clipboard_history_empty else R.string.keyboard_shortcuts_no_results)
    updateButtons()
    if (announce && isSearching()) {
      PreferencesActivityUtils.announceText(
        if (entries.isEmpty()) {
          service.getString(R.string.keyboard_shortcuts_no_results)
        } else {
          service.resources.getQuantityString(
            R.plurals.clipboard_history_search_results,
            entries.size,
            entries.size,
          )
        },
        service,
      )
    }
  }

  private fun isSearching() = query.isNotBlank()

  /**
   * Shows the list's buttons only when there are texts, and the search field also while it has
   * text. Clear history, which removes every text, is hidden during a search. Enables Select's
   * buttons only when a text is checked.
   */
  private fun updateButtons() {
    val visibility = if (entries.isEmpty()) View.GONE else View.VISIBLE
    selectButton?.visibility = visibility
    exportButton?.visibility = visibility
    clearButton?.visibility = if (isSearching()) View.GONE else visibility
    searchField?.visibility = if (historyEmpty && !isSearching()) View.GONE else View.VISIBLE
    val anyChecked = selection.count > 0
    removeCheckedButton?.isEnabled = anyChecked
    exportCheckedButton?.isEnabled = anyChecked
  }

  private fun forgetButtons() {
    handler.removeCallbacksAndMessages(searchToken)
    searchField = null
    emptyView = null
    exportButton = null
    selectButton = null
    clearButton = null
    removeCheckedButton = null
    exportCheckedButton = null
  }

  /**
   * Shows [question] in place of the list, with Delete, which runs [onConfirm], and Cancel, which
   * runs [onCancel], as Back does.
   */
  private fun showConfirm(question: CharSequence, onConfirm: () -> Unit, onCancel: () -> Unit) {
    val page = root ?: return
    hideKeyboard()
    chosen = null
    listAdapter = null
    forgetButtons()
    selecting = false
    selection.clear()
    page.removeAllViews()
    val title = heading(page, question)
    // Takes the place of the list, so that the buttons are at the bottom as on the other pages.
    page.addView(View(page.context), fillHeight())
    button(page, R.string.confirm_delete) {
      confirmBack = null
      onConfirm()
    }
    button(page, android.R.string.cancel) {
      confirmBack = null
      onCancel()
    }
    confirmBack = onCancel
    focusLater(PAGE_FOCUS_DELAY_MS) { title }
  }

  /** Shows what can be done with [text], in place of the list. */
  private fun showActions(text: String) {
    val page = root ?: return
    val context = page.context
    hideKeyboard()
    chosen = text
    confirmBack = null
    listAdapter = null
    forgetButtons()
    selecting = false
    selection.clear()
    page.removeAllViews()
    val title = heading(page, shortened(text)).apply { maxLines = MAX_LINES }
    val actions = entryActions(context, text)
    val list = ListView(context)
    list.adapter = rows(context, actions.map { context.getString(it.first) })
    list.setOnItemClickListener { _, _, position, _ -> actions.getOrNull(position)?.second?.invoke() }
    page.addView(list, fillHeight())
    button(page, android.R.string.cancel) { showList(focusText = text) }
    // The first action, as in SandFly's other menus; the title only repeats the text.
    focusLater(PAGE_FOCUS_DELAY_MS) { list.getChildAt(0) ?: title }
  }

  /** What can be done with [text]: each action's title and what it does. */
  private fun entryActions(context: Context, text: String): List<Pair<Int, () -> Unit>> =
    listOfNotNull(
      pasteTarget?.let { android.R.string.paste to { paste(text) } },
      android.R.string.copy to { done(text) { ClipboardHistory.copy(context, text) } },
      // As the Add to clipboard command does, with the whole text rather than the shortened one.
      R.string.shortcut_add_to_clipboard to { done(text) { ClipboardHistory.append(context, text) } },
      R.string.notification_edit to { openActivity(ClipboardHistoryActivity.MODE_EDIT, text) },
      // Watches have no file picker.
      if (ItemFileLauncher.isAvailable) {
        R.string.item_file_export to {
          openActivity(ClipboardHistoryActivity.MODE_EXPORT, entry = null, exported = listOf(text))
        }
      } else {
        null
      },
      R.string.notification_remove to { done(text) { ClipboardHistory.remove(context, text) } },
    )

  /** Runs [action] on [text], then shows the list with focus on the text, if it is still there. */
  private fun done(text: String, action: () -> Unit) {
    action()
    showList(focusText = text)
  }

  /**
   * Closes the window and opens [ClipboardHistoryActivity] in [mode], for [entry] when it edits
   * one, and for [exported] when it exports those texts rather than the whole history. The window
   * shows again when the activity ends.
   */
  private fun openActivity(mode: String, entry: String?, exported: List<String>? = null) {
    val service = service ?: return
    val state = Suspended(pasteTarget, focusBefore, openedOver, entry, exported, query)
    close(restoreFocus = false)
    suspended = state
    try {
      service.startActivity(
        Intent(service, ClipboardHistoryActivity::class.java)
          .putExtra(ClipboardHistoryActivity.EXTRA_MODE, mode)
          .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
      )
    } catch (e: RuntimeException) {
      LogUtils.e(TAG, "Could not open the clipboard history activity: %s", e)
      resume(entry ?: exported?.singleOrNull())
    }
  }

  /** Copies [text], closes the history and pastes it into the edit box it was opened from. */
  private fun paste(text: String) {
    val service = service ?: return
    val target = pasteTarget ?: return
    if (!ClipboardHistory.copy(service, text)) return
    close(restoreFocus = true)
    startPaste(service, target)
  }

  private fun startPaste(service: AccessibilityService, target: AccessibilityNodeInfo) {
    // The edit box's window kept input focus, so the paste normally works at once; it is tried
    // again while the edit box's app is busy.
    PasteAttempts.start(
      0L,
      { SandFlyService.getInstance() === service },
      { pasteInto(target) },
      {
        (service as? SandFlyService)
          ?.feedbackReturner
          ?.returnFeedback(EVENT_ID_UNTRACKED, Feedback.sound(R.raw.complete))
      },
    )
  }

  /**
   * Pastes into [target], giving it input focus first: an edit box pastes only with input focus,
   * and it may have had only accessibility focus.
   */
  private fun pasteInto(target: AccessibilityNodeInfo): Boolean {
    if (!target.refresh()) return false
    if (!target.isFocused) target.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
    return target.performAction(AccessibilityNodeInfo.ACTION_PASTE)
  }

  /**
   * Adds the search field to [page]. Its text, once it stops changing, filters the list. A click
   * gives the window input focus, when it doesn't have it, and shows the keyboard.
   */
  private fun addSearchField(page: LinearLayout): EditText =
    KeyboardSafeEditText(page.context).also { field ->
      field.hint = page.context.getString(R.string.clipboard_history_search_hint)
      field.inputType = android.text.InputType.TYPE_CLASS_TEXT
      field.imeOptions = EditorInfo.IME_ACTION_SEARCH
      field.isSingleLine = true
      field.isSaveEnabled = false
      // Takes input focus only when clicked, not when the window opens, so that accessibility
      // focus stays where the window puts it.
      field.isFocusableInTouchMode = false
      field.setText(query)
      field.doAfterTextChanged { text ->
        query = text?.toString().orEmpty()
        handler.removeCallbacksAndMessages(searchToken)
        HandlerCompat.postDelayed(handler, { refreshList(announce = true) }, searchToken, SEARCH_DELAY_MS)
      }
      field.setOnEditorActionListener { _, actionId, event ->
        when (SettingsSearch.editorAction(actionId, event?.action, event?.repeatCount ?: 0)) {
          SettingsSearch.EditorAction.SEARCH -> {
            handler.removeCallbacksAndMessages(searchToken)
            refreshList(announce = true)
            hideKeyboard()
            true
          }
          SettingsSearch.EditorAction.CONSUME -> true
          SettingsSearch.EditorAction.IGNORE -> false
        }
      }
      field.setOnClickListener { takeInputFocus(field) }
      page.addView(field, wrapHeight())
    }

  /**
   * Gives the window input focus for [field], if it was opened without it, and shows the keyboard
   * once it has it.
   */
  private fun takeInputFocus(field: EditText) {
    val view = root ?: return
    val params = windowParams ?: return
    view.descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
    field.isFocusableInTouchMode = true
    field.requestFocus()
    if ((params.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE) == 0) {
      if (view.hasWindowFocus()) showKeyboard(field) else keyboardWanted = true
      return
    }
    params.flags = params.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE.inv()
    try {
      service?.getSystemService(WindowManager::class.java)?.updateViewLayout(view, params)
      keyboardWanted = true
    } catch (e: IllegalArgumentException) {
      LogUtils.w(TAG, "Could not give the clipboard history input focus: %s", e)
    }
  }

  private fun showKeyboard(field: EditText) {
    if (!field.isAttachedToWindow) return
    field.requestFocus()
    field.context.getSystemService(InputMethodManager::class.java)?.showSoftInput(field, 0)
  }

  /**
   * Hides the keyboard, if it shows for the search field, which has input focus. Returns whether it
   * showed.
   */
  private fun hideKeyboard(): Boolean {
    keyboardWanted = false
    val view = root ?: return false
    if (searchField?.isFocused != true || !view.hasWindowFocus()) return false
    val shown = ViewCompat.getRootWindowInsets(view)?.isVisible(WindowInsetsCompat.Type.ime()) == true
    if (!shown) return false
    view.context
      .getSystemService(InputMethodManager::class.java)
      ?.hideSoftInputFromWindow(view.windowToken, 0)
    return true
  }

  private fun focusLater(delayMs: Long, view: () -> View?) {
    handler.removeCallbacksAndMessages(focusToken)
    HandlerCompat.postDelayed(
      handler,
      { view()?.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null) },
      focusToken,
      delayMs,
    )
  }

  private fun heading(page: LinearLayout, text: CharSequence): TextView =
    TextView(page.context).also {
      it.text = text
      it.ellipsize = TextUtils.TruncateAt.END
      it.setTextAppearance(android.R.style.TextAppearance_Material_Title)
      ViewCompat.setAccessibilityHeading(it, true)
      page.addView(it, wrapHeight())
    }

  private fun button(page: LinearLayout, @StringRes text: Int, onClick: () -> Unit): Button =
    Button(page.context).also {
      it.setText(text)
      it.setOnClickListener { onClick() }
      page.addView(it, wrapHeight())
    }

  private fun wrapHeight() =
    LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

  private fun fillHeight() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)

  /**
   * Rows of [items], each shown in up to [MAX_LINES] lines and read whole, with the actions that
   * [actions] gives for its position as its accessibility actions. With [checked], the rows are
   * check boxes, checked as it gives for their position.
   */
  private fun rows(
    context: Context,
    items: List<String>,
    actions: ((Int) -> List<Pair<Int, () -> Unit>>)? = null,
    checked: ((Int) -> Boolean)? = null,
  ): ArrayAdapter<String> =
    object : ArrayAdapter<String>(context, 0, items.toMutableList()) {
      override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
        ((convertView as? ActionRowView) ?: ActionRowView(context)).apply {
          text = getItem(position)
          rowActions = actions?.invoke(position).orEmpty()
          checkBox = checked != null
          isChecked = checked?.invoke(position) == true
        }
    }

  /**
   * A list row like [android.R.layout.simple_list_item_1] with [rowActions] as accessibility
   * actions. The actions are added to the list's own ones, such as the click that taps the row.
   * With [checkBox], the row is a check box, like [android.R.layout.simple_list_item_multiple_choice].
   */
  // An overlay of the service, without an AppCompat theme to apply.
  @SuppressLint("AppCompatCustomView")
  private class ActionRowView(context: Context) : CheckedTextView(context) {
    var rowActions: List<Pair<Int, () -> Unit>> = emptyList()

    var checkBox = false
      set(value) {
        if (field == value) return
        field = value
        setCheckMarkDrawable(
          if (value) themeAttr(context, android.R.attr.listChoiceIndicatorMultiple) else 0
        )
      }

    init {
      themeAttr(context, android.R.attr.textAppearanceListItem).takeIf { it != 0 }?.let { setTextAppearance(it) }
      gravity = Gravity.CENTER_VERTICAL
      minHeight = dp(context, MIN_ROW_HEIGHT_DP)
      val padding = dp(context, PADDING_DP)
      setPaddingRelative(padding, 0, padding, 0)
      maxLines = MAX_LINES
      ellipsize = TextUtils.TruncateAt.END
    }

    // Outside Select, read as the text it shows.
    override fun getAccessibilityClassName(): CharSequence =
      if (checkBox) super.getAccessibilityClassName() else TextView::class.java.name

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
      super.onInitializeAccessibilityNodeInfo(info)
      // A CheckedTextView is always checkable; the row only in Select.
      info.isCheckable = checkBox
      if (!checkBox) info.isChecked = false
      rowActions.take(ROW_ACTION_IDS.size).forEachIndexed { index, (title, _) ->
        info.addAction(AccessibilityNodeInfo.AccessibilityAction(ROW_ACTION_IDS[index], context.getString(title)))
      }
    }

    override fun performAccessibilityAction(action: Int, arguments: Bundle?): Boolean {
      val index = ROW_ACTION_IDS.indexOf(action)
      val rowAction = rowActions.getOrNull(index) ?: return super.performAccessibilityAction(action, arguments)
      rowAction.second()
      return true
    }
  }

  /**
   * The [entries] that contain [query], trimmed, ignoring case, in their order; all of them when
   * it is blank.
   */
  @JvmStatic
  fun matching(entries: List<String>, query: String): List<String> {
    val words = query.trim()
    if (words.isEmpty()) return entries
    return entries.filter { it.contains(words, ignoreCase = true) }
  }

  /** [text], cut to [TITLE_LENGTH] characters, as the list shows and reads it. */
  @JvmStatic
  fun shortened(text: String): String =
    if (text.length > TITLE_LENGTH) text.take(TITLE_LENGTH) + "…" else text

  private fun themeAttr(context: Context, attr: Int): Int {
    val value = TypedValue()
    context.theme.resolveAttribute(attr, value, true)
    return value.resourceId
  }

  private fun themeColor(context: Context, attr: Int): Int {
    val value = TypedValue()
    context.theme.resolveAttribute(attr, value, true)
    return value.data
  }

  private fun dp(context: Context, value: Int): Int =
    TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        context.resources.displayMetrics,
      )
      .toInt()
}
