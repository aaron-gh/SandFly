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

package io.github.aaron_gh.sandfly.screenreader.preference.search

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.inputmethod.BaseInputConnection
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.annotation.PluralsRes
import androidx.annotation.VisibleForTesting
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceScreen
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SimpleItemAnimator
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreference
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.preference.PreferencesActivityUtils
import io.github.aaron_gh.sandfly.screenreader.preference.base.announce
import io.github.aaron_gh.sandfly.screenreader.preference.base.focusAfterLayout
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes
import io.github.aaron_gh.sandfly.utils.widget.KeyboardSafeEditText
import java.util.Locale

/**
 * A search field above the list of a settings screen, which stays at the top while the list
 * scrolls. [UPDATE_DELAY_MS] after its text last changed, what [finder] finds for the words of the
 * text is listed in place of the screen's list, and the number found is said. Without words, the
 * screen's list shows again, as it was. The Search key of the keyboard lists the results at once
 * and closes the keyboard.
 *
 * The field takes input focus only once it is clicked, so that a screen opened out of touch mode
 * doesn't give it input focus.
 *
 * Choosing a result runs [Result.open], or opens [Result.fragment]; a result with a row of its own,
 * such as a switch, is handled by its row. When the screen resumes, or its
 * window gets focus back after a dialog, the results are found again: rows still found are updated
 * in place. On return to the screen, the chosen result's row is focused, or, where it is no longer
 * found, the row in its place.
 */
class LiveSearch(
  private val fragment: PreferenceFragmentCompat,
  private val hint: CharSequence,
  @PluralsRes private val countText: Int,
  private val finder: Finder,
) {

  /** Something found. */
  class Result
  @JvmOverloads
  constructor(
    /** Names the result. A row keeps showing a result while the results' IDs stay the same. */
    val id: String,
    val title: CharSequence,
    val summary: CharSequence?,
    /** Runs when the result is chosen; null for a result that opens [fragment]. */
    val open: Runnable?,
    /** The settings screen that the result opens, with [args], where [open] is null. */
    val fragment: String? = null,
    val args: Bundle? = null,
    /**
     * Makes the result's own row, such as a switch, which shows the result by itself and handles
     * its clicks, in place of a row with [title] and [summary]. Called when the rows are made again.
     */
    val row: (() -> Preference)? = null,
  )

  /** Finds results. */
  fun interface Finder {
    /**
     * Returns the results for [words], which aren't empty, or null while what is searched isn't
     * ready; call [refresh] once it is.
     */
    fun find(words: List<String>): List<Result>?
  }

  /** Makes the list of the results, styled as the screen's list, for [parent]. */
  fun interface ListFactory {
    fun create(parent: ViewGroup): RecyclerView
  }

  private val handler = Handler(Looper.getMainLooper())
  private val update = Runnable { show(announce = true) }

  /** The text of the field. */
  private var query = ""

  /** The words whose results are listed, empty while the screen's list shows, null before either. */
  private var shownWords: List<String>? = null

  private var results: List<Result> = emptyList()

  /** Whether the number found is said once a search that waits for [finder] can run. */
  private var countPending = false

  /** The result last chosen and its place, until it is focused again or the words change. */
  private var chosenId: String? = null
  private var chosenIndex = -1

  private var field: EditText? = null
  private var screenList: View? = null
  private var resultsList: RecyclerView? = null

  /** The rows of the results, made by the screen's preference manager, so that they open screens. */
  val resultsScreen: PreferenceScreen by lazy {
    fragment.preferenceManager.createPreferenceScreen(fragment.requireContext())
  }

  private val windowFocus =
    ViewTreeObserver.OnWindowFocusChangeListener { hasFocus ->
      // Back from a dialog, such as a keyboard shortcut's, which can change what is found.
      if (hasFocus) {
        note("Window focus back: finding again")
        refresh()
        chosenId = null
      }
    }

  init {
    fragment.lifecycle.addObserver(
      LifecycleEventObserver { _, event ->
        // After the screen's own onResume, which updates its rows.
        if (event == Lifecycle.Event.ON_RESUME) {
          if (resultsList != null && !shownWords.isNullOrEmpty()) {
            note("Screen resumed: finding again")
          }
          refresh(focusChosen = true)
        }
      }
    )
  }

  /** Whether the results are listed in place of the screen's list. */
  val isShowingResults: Boolean
    get() = !shownWords.isNullOrEmpty()

  fun restore(savedInstanceState: Bundle?) {
    query = savedInstanceState?.getString(STATE_QUERY).orEmpty()
  }

  fun save(outState: Bundle) {
    outState.putString(STATE_QUERY, query)
  }

  /**
   * Returns the view of the screen: the field above [screenView], the screen's own view, and the
   * list of the results that [listFactory] makes, with [adapter] showing [resultsScreen].
   */
  fun createView(
    screenView: View,
    listFactory: ListFactory,
    adapter: RecyclerView.Adapter<*>,
  ): View {
    val context = fragment.requireContext()
    val padding = (16 * context.resources.displayMetrics.density).toInt()
    val edit = createField(context)
    val frame = FrameLayout(context)
    frame.addView(
      screenView,
      FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT),
    )
    val list = listFactory.create(frame)
    // The regular list and the results list save their scroll positions under separate IDs.
    list.id = R.id.live_search_results_list
    list.adapter = adapter
    // A row updated in place is bound again in its own view, so accessibility focus stays on it.
    (list.itemAnimator as? SimpleItemAnimator)?.supportsChangeAnimations = false
    list.visibility = View.GONE
    frame.addView(
      list,
      FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT),
    )
    field = edit
    screenList = screenView
    resultsList = list
    // The results of a search made before the view was made again, such as on return from a
    // screen that a result opened, are kept.
    show(announce = false, force = true)
    // Outside the lists, so that it stays at the top while they scroll.
    return LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      addView(
        edit,
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
          )
          .apply { setMargins(padding, padding / 2, padding, 0) },
      )
      addView(frame, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
    }
  }

  private fun createField(context: Context): EditText =
    KeyboardSafeEditText(context).apply {
      hint = this@LiveSearch.hint
      inputType = InputType.TYPE_CLASS_TEXT
      imeOptions = EditorInfo.IME_ACTION_SEARCH
      isSingleLine = true
      // The search keeps the query, and lists its results.
      isSaveEnabled = false
      setText(query)
      // No input focus until clicked: out of touch mode, Android gives input focus to the first
      // field of a window as it opens.
      isFocusable = false
      setOnClickListener { takeInputFocus(this) }
      setOnFocusChangeListener { _, hasFocus -> note("Field input focus: %b", hasFocus) }
      doAfterTextChanged { text ->
        // A copy of the field's text that keeps its watcher also reports its changes here, such as
        // when the field's description is made from it; only the field's own text is searched.
        if (text !== this.text) {
          note("Change of a copy of the field's text ignored")
          return@doAfterTextChanged
        }
        val changed = text?.toString().orEmpty()
        // Without the text itself: which change listed other results, such as a keyboard's.
        val others = changed.filter { !it.isLetterOrDigit() && it != ' ' }
        note(
          "Field text: %d characters, was %d, %d not letters, digits or spaces (Unicode types %s)," +
            " composing %d-%d",
          changed.length,
          query.length,
          others.length,
          others.map { Character.getType(it) }.distinct().joinToString(","),
          text?.let { BaseInputConnection.getComposingSpanStart(it) } ?: -1,
          text?.let { BaseInputConnection.getComposingSpanEnd(it) } ?: -1,
        )
        query = changed
        handler.removeCallbacks(update)
        handler.postDelayed(update, UPDATE_DELAY_MS)
      }
      setOnEditorActionListener { view, actionId, event ->
        when (SettingsSearch.editorAction(actionId, event?.action, event?.repeatCount ?: 0)) {
          SettingsSearch.EditorAction.SEARCH -> {
            note("Search key")
            handler.removeCallbacks(update)
            show(announce = true)
            (context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
              ?.hideSoftInputFromWindow(view.windowToken, 0)
            true
          }
          SettingsSearch.EditorAction.CONSUME -> true
          SettingsSearch.EditorAction.IGNORE -> false
        }
      }
      addOnAttachStateChangeListener(
        object : View.OnAttachStateChangeListener {
          override fun onViewAttachedToWindow(v: View) {
            v.viewTreeObserver.addOnWindowFocusChangeListener(windowFocus)
          }

          override fun onViewDetachedFromWindow(v: View) {
            v.viewTreeObserver.removeOnWindowFocusChangeListener(windowFocus)
          }
        }
      )
    }

  private fun takeInputFocus(edit: EditText) {
    if (!edit.isFocusable) {
      edit.isFocusable = true
      edit.isFocusableInTouchMode = true
    }
    edit.requestFocus()
    (edit.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
      ?.showSoftInput(edit, 0)
  }

  /** Empties the field, which shows the screen's list again. */
  fun clear() {
    field?.setText("")
    query = ""
    handler.removeCallbacks(update)
    show(announce = false)
  }

  /** Call from the screen's onDestroyView. */
  fun destroyView() {
    handler.removeCallbacks(update)
    field = null
    screenList = null
    resultsList = null
  }

  /**
   * Finds the results again, after what is searched changed or became ready, and says
   * [announcement]. Rows still found are updated in place. Where the rows change and the chosen
   * result is no longer found, focus moves to the row in its place.
   */
  @JvmOverloads
  fun refresh(announcement: CharSequence? = null) {
    if (resultsList != null && !shownWords.isNullOrEmpty()) {
      note("Screen changed: finding again")
    }
    refresh(focusChosen = false, announcement = announcement)
  }

  private fun refresh(focusChosen: Boolean, announcement: CharSequence? = null) {
    val list = resultsList ?: return
    val rebuilt = show(announce = false, force = true)
    val chosen = chosenId
    val focus =
      if (isShowingResults && chosen != null && (rebuilt || focusChosen)) {
        rowToFocus(results.map { it.id }, chosen, chosenIndex)
      } else {
        -1
      }
    if (focus >= 0) {
      chosenId = null
      focusAfterLayout(list, resultsScreen.getPreference(focus), announcement?.toString())
    } else if (announcement != null) {
      announce(list, announcement)
    }
    if (focusChosen) {
      chosenId = null
    }
  }

  /**
   * Lists the results of the field's words, unless they are listed already and not [force]d. With
   * [announce], says how many were found. Returns whether the rows were made again rather than
   * updated in place.
   */
  private fun show(announce: Boolean, force: Boolean = false): Boolean {
    val list = resultsList ?: return false
    val words = SettingsSearch.words(query)
    if (!force && words == shownWords) {
      return false
    }
    if (words.isEmpty()) {
      if (shownWords?.isNotEmpty() != false) {
        note("Showing the screen's list")
      }
      shownWords = words
      countPending = false
      chosenId = null
      results = emptyList()
      if (resultsScreen.preferenceCount > 0) {
        resultsScreen.removeAll()
      }
      showResults(false)
      return false
    }
    val found = finder.find(words)
    if (found == null) {
      note("Search of %d characters waits for its items", query.trim().length)
      countPending = countPending || announce
      return false
    }
    val newWords = words != shownWords
    if (newWords) {
      chosenId = null
    }
    shownWords = words
    val rebuilt = setResults(found)
    showResults(true)
    if (newWords) {
      note("Showing %d results for %d characters", found.size, query.trim().length)
      list.scrollToPosition(0)
    }
    if (announce || countPending) {
      countPending = false
      val context = list.context
      PreferencesActivityUtils.announceText(
        if (found.isEmpty()) context.getString(R.string.keyboard_shortcuts_no_results)
        else context.resources.getQuantityString(countText, found.size, found.size),
        context,
      )
    }
    return rebuilt
  }

  private fun showResults(shown: Boolean) {
    resultsList?.visibility = if (shown) View.VISIBLE else View.GONE
    screenList?.visibility = if (shown) View.GONE else View.VISIBLE
  }

  /** Shows [found] in the rows. Returns whether the rows were made again rather than updated. */
  private fun setResults(found: List<Result>): Boolean {
    val screen = resultsScreen
    val rebuild = results.map { it.id } != found.map { it.id } || screen.preferenceCount != found.size
    results = found
    if (rebuild) {
      if (screen.preferenceCount > 0) {
        note("Rows made again: %d, were %d", found.size, screen.preferenceCount)
      }
      screen.removeAll()
      for ((index, result) in found.withIndex()) {
        screen.addPreference(result.row?.invoke()?.apply { order = index } ?: row(index))
      }
    }
    for ((index, result) in found.withIndex()) {
      if (result.row != null) continue
      val row = screen.getPreference(index)
      row.title = result.title
      row.summary = result.summary
      row.fragment = result.fragment
      row.extras.clear()
      result.args?.let { row.extras.putAll(it) }
    }
    return rebuild
  }

  private fun row(index: Int): Preference =
    AccessibilitySuitePreference(fragment.requireContext()).apply {
      isPersistent = false
      isIconSpaceReserved = false
      isSingleLineTitle = false
      order = index
      setOnPreferenceClickListener { choose(index) }
    }

  /** Runs the result of the row at [index]; returns false where the screen opens its fragment. */
  private fun choose(index: Int): Boolean {
    val result = results.getOrNull(index) ?: return true
    chosenId = result.id
    chosenIndex = index
    val open = result.open ?: return false
    if (fragment.isAdded) {
      open.run()
    }
    return true
  }

  /**
   * Logs [format] with [args], and adds it to the report log's search field notes, as the log has
   * these lines only with debug logging.
   */
  private fun note(format: String, vararg args: Any?) {
    val text = String.format(Locale.ROOT, format, *args)
    LogUtils.d(TAG, "%s", text)
    ReportNotes.searchField.add(text)
  }

  companion object {
    private const val TAG = "LiveSearch"
    private const val STATE_QUERY = "live_search_query"

    /** How long after the last change to the field its results are listed. */
    const val UPDATE_DELAY_MS = 400L

    /**
     * Returns the place in [ids] of the result [chosen], which was at [chosenIndex], or, when it is
     * no longer there, the place it had, or the last place, or -1 without results.
     */
    @VisibleForTesting
    internal fun rowToFocus(ids: List<String>, chosen: String, chosenIndex: Int): Int {
      if (ids.isEmpty()) {
        return -1
      }
      val index = ids.indexOf(chosen)
      return if (index >= 0) index else chosenIndex.coerceIn(0, ids.size - 1)
    }
  }
}
