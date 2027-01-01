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

import android.content.ClipboardManager
import android.content.Context
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.widget.KeyboardSafeEditText

/**
 * Dialog editor showing a Paste keys button and one labeled single-line edit box per saved API
 * key plus one trailing empty box. Typing a key into the last box appends a new empty box below;
 * clearing an earlier box removes it and its label after focus leaves that box so the boxes below
 * move up and renumber. Line breaks and invisible characters are stripped on save.
 */
internal class ApiKeyBoxes private constructor(
  private val context: Context,
  val view: View,
  private val container: LinearLayout,
) {
  private data class Entry(val label: TextView, val box: KeyboardSafeEditText)

  private val entries = mutableListOf<Entry>()
  private var updating = false

  fun keys(): List<String> =
    entries.map { GeminiApiKey.clean(it.box.text?.toString()) }.filter { it.isNotEmpty() }.distinct()

  /**
   * Parses keys separated by line breaks from [raw] (up to [MAX_PASTE_CHARS] total characters,
   * [MAX_PASTED_KEYS] keys, and [MAX_KEY_LENGTH] characters per key), appends any new keys into
   * separate boxes, and keeps one trailing empty box. Returns the number of newly added keys.
   */
  internal fun pasteText(raw: CharSequence?): Int {
    if (raw.isNullOrBlank()) {
      showToast(context.getString(R.string.gemini_api_key_paste_empty))
      return 0
    }
    val clipped = raw.length > MAX_PASTE_CHARS
    var slice = if (clipped) raw.subSequence(0, MAX_PASTE_CHARS) else raw
    if (clipped) {
      // Drop any partial line cut at MAX_PASTE_CHARS so a truncated key is never added.
      val lastNewline = slice.lastIndexOf('\n')
      slice = if (lastNewline >= 0) slice.subSequence(0, lastNewline) else ""
    }
    val existing = keys().toMutableSet()
    val toAdd = mutableListOf<String>()
    var leftOut = 0
    for (line in slice.lineSequence()) {
      val cleaned = GeminiApiKey.clean(line)
      if (cleaned.isEmpty()) continue
      if (cleaned.length > MAX_KEY_LENGTH) {
        leftOut++
        continue
      }
      if (cleaned in existing) continue
      if (toAdd.size >= MAX_PASTED_KEYS) {
        leftOut++
        continue
      }
      existing.add(cleaned)
      toAdd.add(cleaned)
    }
    if (toAdd.isEmpty() && leftOut == 0 && !clipped) {
      showToast(context.getString(R.string.gemini_api_key_paste_none_new))
      return 0
    }
    if (toAdd.isNotEmpty()) {
      updating = true
      try {
        val last = entries.lastOrNull()
        if (last != null && GeminiApiKey.clean(last.box.text?.toString()).isEmpty()) {
          entries.removeAt(entries.lastIndex)
          container.removeView(last.label)
          container.removeView(last.box)
        }
        toAdd.forEach { addBox(it, focus = false, renumber = false) }
        addBox("", focus = false, renumber = false)
        renumberLabels()
      } finally {
        updating = false
      }
    }
    val message =
      when {
        leftOut > 0 || clipped ->
          context.resources.getQuantityString(
            R.plurals.gemini_api_key_pasted_skipped,
            toAdd.size,
            toAdd.size,
          )
        else ->
          context.resources.getQuantityString(R.plurals.gemini_api_key_pasted, toAdd.size, toAdd.size)
      }
    showToast(message)
    return toAdd.size
  }

  private fun pasteFromClipboard() {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val clip = clipboard?.primaryClip
    val raw =
      if (clip != null && clip.itemCount > 0 && clip.description.hasMimeType("text/*")) {
        clip.getItemAt(0)?.text
      } else {
        null
      }
    pasteText(raw)
  }

  private fun showToast(message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
  }

  private fun populate(savedKeys: List<String>) {
    savedKeys.forEach { addBox(it, focus = false, renumber = false) }
    addBox("", focus = savedKeys.isEmpty(), renumber = false)
    renumberLabels()
    if (savedKeys.isNotEmpty()) {
      entries.firstOrNull()?.box?.let { first -> first.post { first.requestFocus() } }
    }
  }

  private fun renumberLabels() {
    entries.forEachIndexed { index, entry ->
      entry.label.text = context.getString(R.string.gemini_api_key_hint_numbered, index + 1)
    }
  }

  private fun addBox(initialText: String, focus: Boolean, renumber: Boolean = true) {
    val box =
      KeyboardSafeEditText(context).apply {
        id = View.generateViewId()
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        isSingleLine = true
        setText(initialText)
        if (focus) {
          post { requestFocus() }
        }
      }
    val label = TextView(context).apply { labelFor = box.id }
    val entry = Entry(label, box)
    box.addTextChangedListener(
      object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

        override fun afterTextChanged(s: Editable?) {
          if (updating) return
          updating = true
          try {
            val cleaned = GeminiApiKey.clean(s?.toString())
            val index = entries.indexOf(entry)
            if (index != -1 && cleaned.isNotEmpty() && index == entries.lastIndex) {
              addBox("", focus = false)
            }
          } finally {
            updating = false
          }
        }
      }
    )
    box.setOnFocusChangeListener { _, hasFocus ->
      if (hasFocus || updating) return@setOnFocusChangeListener
      box.post {
        if (updating || box.isFocused) return@post
        val index = entries.indexOf(entry)
        if (index != -1 && index < entries.lastIndex && entries.size > 1) {
          val cleaned = GeminiApiKey.clean(box.text?.toString())
          if (cleaned.isEmpty()) {
            entries.removeAt(index)
            container.removeView(entry.label)
            container.removeView(entry.box)
            renumberLabels()
          }
        }
      }
    }
    entries.add(entry)
    container.addView(label)
    container.addView(box)
    if (renumber) renumberLabels()
  }

  companion object {
    internal const val MAX_PASTE_CHARS = 16_384
    internal const val MAX_PASTED_KEYS = 50
    internal const val MAX_KEY_LENGTH = 256

    fun create(context: Context, savedKeys: List<String>): ApiKeyBoxes {
      val padding = (24 * context.resources.displayMetrics.density).toInt()
      val container =
        LinearLayout(context).apply {
          orientation = LinearLayout.VERTICAL
          setPadding(padding, 0, padding, 0)
        }
      val pasteButton =
        Button(context).apply {
          setText(R.string.gemini_api_key_paste)
        }
      container.addView(pasteButton)
      val scrollView = ScrollView(context).apply { addView(container) }
      return ApiKeyBoxes(context, scrollView, container).apply {
        pasteButton.setOnClickListener { pasteFromClipboard() }
        populate(savedKeys)
      }
    }
  }
}
