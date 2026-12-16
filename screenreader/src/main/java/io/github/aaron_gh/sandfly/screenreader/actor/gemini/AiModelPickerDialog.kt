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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import androidx.annotation.VisibleForTesting
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doAfterTextChanged
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.preference.PreferencesActivityUtils
import io.github.aaron_gh.sandfly.screenreader.preference.search.LiveSearch
import io.github.aaron_gh.sandfly.screenreader.preference.search.SettingsSearch
import io.github.aaron_gh.sandfly.utils.widget.KeyboardSafeEditText

/**
 * A single-choice list of AI models with a search field above it. [LiveSearch.UPDATE_DELAY_MS]
 * after the field's text last changed, the list shows the models that have every word of the text,
 * and the number found is said. The Search key of the keyboard lists them at once and closes the
 * keyboard. The field takes input focus only once it is clicked.
 */
object AiModelPickerDialog {

  /** A row of the list. */
  data class Option(
    val id: String,
    val label: CharSequence,
    /** Listed only while the field has no words, such as Automatic; not searched. */
    val fixed: Boolean = false,
  )

  /** The option of [choice], showing its name and ID. */
  fun option(choice: GeminiModel.Choice): Option =
    Option(choice.id, if (choice.name == choice.id) choice.id else "${choice.name}, ${choice.id}")

  /** Shows the list, with the option [selectedId] checked, and calls [onSelect] with the choice. */
  fun show(
    context: Context,
    title: CharSequence,
    options: List<Option>,
    selectedId: String?,
    onSelect: (Option) -> Unit,
  ) {
    val handler = Handler(Looper.getMainLooper())
    val padding = (16 * context.resources.displayMetrics.density).toInt()
    var shown = options
    var shownWords = emptyList<String>()
    val adapter =
      ArrayAdapter<CharSequence>(context, android.R.layout.simple_list_item_single_choice).apply {
        addAll(options.map { it.label })
      }
    val list =
      ListView(context).apply {
        choiceMode = ListView.CHOICE_MODE_SINGLE
        this.adapter = adapter
      }
    val field = KeyboardSafeEditText(context)
    val empty =
      TextView(context).apply {
        setText(R.string.keyboard_shortcuts_no_results)
        setPadding(padding, padding, padding, padding)
      }

    fun check() {
      list.clearChoices()
      val index = shown.indexOfFirst { it.id == selectedId }
      if (index >= 0) list.setItemChecked(index, true)
    }

    fun update(announce: Boolean) {
      val words = SettingsSearch.words(field.text)
      if (words == shownWords) return
      shownWords = words
      shown = visible(options, words)
      adapter.setNotifyOnChange(false)
      adapter.clear()
      adapter.addAll(shown.map { it.label })
      adapter.notifyDataSetChanged()
      check()
      list.setSelection(0)
      if (announce && words.isNotEmpty()) {
        PreferencesActivityUtils.announceText(
          if (shown.isEmpty()) context.getString(R.string.keyboard_shortcuts_no_results)
          else context.resources.getQuantityString(R.plurals.settings_search_results, shown.size, shown.size),
          context,
        )
      }
    }

    val search = Runnable { update(announce = true) }
    field.apply {
      hint = context.getString(R.string.ai_models_search_hint)
      inputType = InputType.TYPE_CLASS_TEXT
      imeOptions = EditorInfo.IME_ACTION_SEARCH
      isSingleLine = true
      isSaveEnabled = false
      // No input focus until clicked, so that the dialog opens with focus on the list.
      isFocusable = false
      setOnClickListener {
        isFocusable = true
        isFocusableInTouchMode = true
        requestFocus()
        (context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
          ?.showSoftInput(this, 0)
      }
      doAfterTextChanged {
        handler.removeCallbacks(search)
        handler.postDelayed(search, LiveSearch.UPDATE_DELAY_MS)
      }
      setOnEditorActionListener { view, actionId, event ->
        when (SettingsSearch.editorAction(actionId, event?.action, event?.repeatCount ?: 0)) {
          SettingsSearch.EditorAction.SEARCH -> {
            handler.removeCallbacks(search)
            update(announce = true)
            (context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
              ?.hideSoftInputFromWindow(view.windowToken, 0)
            true
          }
          SettingsSearch.EditorAction.CONSUME -> true
          SettingsSearch.EditorAction.IGNORE -> false
        }
      }
    }

    val content =
      LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        addView(
          field,
          LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            .apply { setMargins(padding, padding / 2, padding, 0) },
        )
        addView(
          list,
          LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
        )
        addView(
          empty,
          LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
        )
      }
    list.emptyView = empty

    val dialog =
      AlertDialog.Builder(context)
        .setTitle(title)
        .setView(content)
        .setNegativeButton(android.R.string.cancel, null)
        .create()
    list.setOnItemClickListener { _, _, position, _ ->
      val option = shown.getOrNull(position) ?: return@setOnItemClickListener
      dialog.dismiss()
      onSelect(option)
    }
    dialog.setOnDismissListener { handler.removeCallbacks(search) }
    // The field stays above the list while the keyboard shows.
    dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
    check()
    list.setSelection(shown.indexOfFirst { it.id == selectedId }.coerceAtLeast(0))
    dialog.show()
  }

  /**
   * The options listed for [words]: every option without words; otherwise the options that aren't
   * [Option.fixed] and have every word in their label, in their order.
   */
  @VisibleForTesting
  internal fun visible(options: List<Option>, words: List<String>): List<Option> {
    if (words.isEmpty()) return options
    val searched = options.filterNot { it.fixed }
    return SettingsSearch.find(searched.map { SettingsSearch.Candidate(it.label) }, words).map {
      searched[it]
    }
  }
}
