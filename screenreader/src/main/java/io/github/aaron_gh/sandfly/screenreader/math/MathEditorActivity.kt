/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.math

import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Menu
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.ClipboardHistory
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.math.MathNode
import io.github.aaron_gh.sandfly.utils.math.MathSpeech
import io.github.aaron_gh.sandfly.utils.math.NemethReader
import io.github.aaron_gh.sandfly.utils.widget.KeyboardSafeEditText

/**
 * The Insert math screen: a field for the math, what it reads as, the text it is written as, and
 * Insert, which puts that text into the text field that had focus.
 */
class MathEditorActivity : AppCompatActivity() {
  private val prefs by lazy { SharedPreferencesUtils.getSharedPreferences(this) }
  private val speech by lazy { MathSpeech(this) }
  private var format = MathEditor.Format.LATEX_DOLLARS
  private var result = ""

  private lateinit var input: EditText
  private lateinit var nemeth: CheckBox
  private lateinit var writeAs: Button
  private lateinit var spoken: TextView
  private lateinit var written: TextView

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setTitle(R.string.math_editor_title)
    format = MathEditor.Format.fromName(prefs.getString(PREF_FORMAT, null))

    val title =
      TextView(this).apply {
        setText(R.string.math_editor_title)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
        setPadding(dp(16), dp(12), dp(16), dp(4))
        ViewCompat.setAccessibilityHeading(this, true)
      }
    val inputLabel = label(R.string.math_editor_input)
    input =
      KeyboardSafeEditText(this).apply {
        id = View.generateViewId()
        setHint(R.string.math_editor_input_hint)
        inputType =
          InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or
            InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        setText(savedInstanceState?.getString(STATE_TEXT) ?: MathEditor.initialText)
        setSelection(text?.length ?: 0)
        addTextChangedListener(
          object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) = refresh()
          }
        )
      }
    inputLabel.labelFor = input.id
    nemeth =
      CheckBox(this).apply {
        setText(R.string.math_editor_nemeth_input)
        isChecked = prefs.getBoolean(PREF_NEMETH, false)
        setOnCheckedChangeListener { _, checked ->
          prefs.edit().putBoolean(PREF_NEMETH, checked).apply()
          applyNemethInput()
        }
      }
    writeAs = button("") { chooseFormat(it) }
    spoken = value()
    written = value()
    val buttons =
      LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        if (MathEditor.canInsert) addView(button(R.string.math_editor_insert) { insert() }, weight())
        addView(button(android.R.string.copy) { copy() }, weight())
        addView(button(R.string.math_editor_close) { close() }, weight())
      }
    val content =
      LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        addView(title)
        addView(inputLabel)
        addView(input)
        addView(nemeth)
        addView(writeAs)
        addView(label(R.string.math_editor_spoken))
        addView(spoken)
        addView(label(R.string.math_editor_written))
        addView(written)
      }
    val root =
      LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        addView(
          ScrollView(this@MathEditorActivity).apply { addView(content) },
          LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f),
        )
        addView(buttons)
      }
    ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
      val bars =
        insets.getInsets(
          WindowInsetsCompat.Type.systemBars() or
            WindowInsetsCompat.Type.displayCutout() or
            WindowInsetsCompat.Type.ime()
        )
      view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
      WindowInsetsCompat.CONSUMED
    }
    setContentView(root)
    onBackPressedDispatcher.addCallback(
      this,
      object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() = close()
      },
    )
    applyNemethInput()
    refresh()
    input.requestFocus()
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString(STATE_TEXT, input.text.toString())
  }

  /** Asks the braille keyboard for Unicode braille cells while Type Nemeth braille is on. */
  private fun applyNemethInput() {
    input.privateImeOptions = if (nemeth.isChecked) NemethReader.BRAILLE_CELLS_IME_OPTION else null
    getSystemService(InputMethodManager::class.java)?.restartInput(input)
  }

  private fun refresh() {
    writeAs.text = getString(R.string.math_editor_write_as, getString(format.title))
    val text = input.text.toString()
    if (text.isBlank()) {
      result = ""
      setValue(spoken, "")
      setValue(written, "")
      return
    }
    val math: MathNode = MathEditor.parse(text)
    setValue(spoken, speech.speak(math))
    result = format.write(math)
    setValue(written, result)
  }

  /** Shows [text]; an empty value is left out of what screen readers read. */
  private fun setValue(view: TextView, text: String) {
    view.text = text
    view.importantForAccessibility =
      if (text.isEmpty()) View.IMPORTANT_FOR_ACCESSIBILITY_NO else View.IMPORTANT_FOR_ACCESSIBILITY_YES
  }

  private fun chooseFormat(anchor: View) {
    val menu = PopupMenu(this, anchor)
    MathEditor.Format.entries.forEachIndexed { i, entry ->
      menu.menu.add(Menu.NONE, i, i, entry.title).apply {
        isCheckable = true
        isChecked = entry == format
      }
    }
    menu.setOnMenuItemClickListener { item ->
      format = MathEditor.Format.entries[item.itemId]
      prefs.edit().putString(PREF_FORMAT, format.name).apply()
      refresh()
      true
    }
    menu.show()
  }

  private fun insert() {
    if (result.isEmpty()) return
    MathEditor.insert(this, result)
    finish()
  }

  private fun copy() {
    if (result.isEmpty()) return
    ClipboardHistory.copy(this, result)
  }

  private fun close() {
    MathEditor.close()
    finish()
  }

  private fun label(@StringRes text: Int): TextView =
    TextView(this).apply {
      setText(text)
      setPadding(dp(16), dp(12), dp(16), dp(2))
      ViewCompat.setAccessibilityHeading(this, true)
    }

  private fun value(): TextView =
    TextView(this).apply {
      setPadding(dp(16), dp(2), dp(16), dp(8))
      setTextIsSelectable(true)
    }

  private fun button(@StringRes title: Int, onClick: (View) -> Unit): Button =
    button(getString(title), onClick)

  private fun button(title: String, onClick: (View) -> Unit): Button =
    Button(this).apply {
      text = title
      isAllCaps = false
      setOnClickListener { onClick(it) }
    }

  private fun weight() = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)

  private fun dp(value: Int): Int =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics)
      .toInt()

  companion object {
    private const val STATE_TEXT = "text"
    private const val PREF_FORMAT = "pref_math_editor_format"
    private const val PREF_NEMETH = "pref_math_editor_nemeth"
  }
}
