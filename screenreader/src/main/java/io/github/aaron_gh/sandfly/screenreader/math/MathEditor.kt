/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.math

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.ClipboardHistory
import io.github.aaron_gh.sandfly.screenreader.granularediting.GranularEditing
import io.github.aaron_gh.sandfly.utils.Role
import io.github.aaron_gh.sandfly.utils.math.LatexWriter
import io.github.aaron_gh.sandfly.utils.math.MathNode
import io.github.aaron_gh.sandfly.utils.math.MathText
import io.github.aaron_gh.sandfly.utils.math.NemethWriter
import io.github.aaron_gh.sandfly.utils.math.UebMathWriter
import io.github.aaron_gh.sandfly.utils.math.UnicodeMathWriter

/**
 * Insert math: a screen where math is typed, dictated or brailled in words, symbols, LaTeX or
 * Nemeth, heard back as speech, and inserted into the text field that had focus as LaTeX, plain
 * text or braille.
 */
object MathEditor {
  /** How the math is written into the text field. */
  enum class Format(val title: Int) {
    LATEX_DOLLARS(R.string.math_format_latex_dollars),
    LATEX_DISPLAY(R.string.math_format_latex_display),
    LATEX_PARENS(R.string.math_format_latex_parens),
    LATEX_PLAIN(R.string.math_format_latex_plain),
    PLAIN_TEXT(R.string.math_format_plain_text),
    NEMETH(R.string.math_format_nemeth),
    UEB(R.string.math_format_ueb);

    fun write(math: MathNode): String =
      when (this) {
        LATEX_DOLLARS -> "$" + LatexWriter.write(math) + "$"
        LATEX_DISPLAY -> "$$" + LatexWriter.write(math) + "$$"
        LATEX_PARENS -> "\\(" + LatexWriter.write(math) + "\\)"
        LATEX_PLAIN -> LatexWriter.write(math)
        PLAIN_TEXT -> UnicodeMathWriter.write(math)
        NEMETH -> NemethWriter.write(math)
        UEB -> UebMathWriter.write(math)
      }

    companion object {
      fun fromName(name: String?): Format = entries.firstOrNull { it.name == name } ?: LATEX_DOLLARS
    }
  }

  private const val INSERT_TRIES = 10
  private const val INSERT_INTERVAL_MS = 300L

  private val handler = Handler(Looper.getMainLooper())

  /** The text field the math goes into, or null when the screen only copies. */
  private var target: AccessibilityNodeInfoCompat? = null
  private var selectionStart = -1
  private var selectionEnd = -1

  /** Math to edit when the screen opens: the selected text of the field. */
  var initialText: String = ""
    private set

  val canInsert: Boolean
    get() = target != null

  /**
   * Opens the screen for the text field [node], or, when [node] isn't one, for copying. Selected
   * text in the field is opened for editing and replaced on insert.
   */
  @JvmStatic
  fun open(context: Context, node: AccessibilityNodeInfoCompat?): Boolean {
    handler.removeCallbacksAndMessages(null)
    val editable =
      node != null && !node.isPassword &&
        (node.isEditable || Role.getRole(node) == Role.ROLE_EDIT_TEXT)
    target = if (editable) AccessibilityNodeInfoCompat.obtain(node) else null
    initialText = ""
    selectionStart = -1
    selectionEnd = -1
    if (editable && node != null && !node.isShowingHintText) {
      val text = GranularEditing.fieldText(node)
      val start = node.textSelectionStart
      val end = node.textSelectionEnd
      if (start in 0..text.length && end in 0..text.length) {
        selectionStart = minOf(start, end)
        selectionEnd = maxOf(start, end)
        initialText = text.substring(selectionStart, selectionEnd)
      }
    }
    context.startActivity(
      Intent(context, MathEditorActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    )
    return true
  }

  /** The math in [text], read in whichever form it is written. */
  fun parse(text: String): MathNode = MathText.parse(text)

  /**
   * Inserts [math] at the cursor of the text field, or in place of its selection, once the screen
   * has closed and the field's window is back. When the field is gone, the math is copied instead.
   */
  fun insert(context: Context, math: String) {
    val appContext = context.applicationContext
    val field = target ?: return
    target = null
    val start = selectionStart
    val end = selectionEnd
    var tries = 0
    val attempt =
      object : Runnable {
        override fun run() {
          if (write(field, math, start, end)) return
          if (++tries < INSERT_TRIES) {
            handler.postDelayed(this, INSERT_INTERVAL_MS)
            return
          }
          ClipboardHistory.copy(appContext, math)
          Toast.makeText(appContext, R.string.math_not_inserted, Toast.LENGTH_LONG).show()
        }
      }
    handler.postDelayed(attempt, INSERT_INTERVAL_MS)
  }

  fun close() {
    target = null
  }

  private fun write(field: AccessibilityNodeInfoCompat, math: String, start: Int, end: Int): Boolean {
    if (!field.refresh()) return false
    val text = if (field.isShowingHintText) "" else GranularEditing.fieldText(field)
    val from = if (start in 0..text.length) start else text.length
    val to = if (end in from..text.length) end else from
    val newText = text.substring(0, from) + math + text.substring(to)
    val arguments = Bundle()
    arguments.putCharSequence(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, newText)
    if (!field.performAction(AccessibilityNodeInfoCompat.ACTION_SET_TEXT, arguments)) return false
    val cursor = from + math.length
    val selection = Bundle()
    selection.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT, cursor)
    selection.putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT, cursor)
    field.performAction(AccessibilityNodeInfoCompat.ACTION_SET_SELECTION, selection)
    return true
  }
}
