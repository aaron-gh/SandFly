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

package io.github.aaron_gh.sandfly.screenreader.preference.base

import android.content.Context
import android.os.Bundle
import android.text.InputType
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.widget.FrameLayout
import android.widget.SeekBar
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import androidx.preference.PreferenceViewHolder
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySeekBarPreference
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.widget.KeyboardSafeEditText

/**
 * A slider of a percentage. It speaks its value as a percentage, rather than its position between
 * its minimum and maximum, swipes move it to the next multiple of its increment, and activating it
 * opens a field for an exact percentage.
 */
class PercentSeekBarPreference
@JvmOverloads
constructor(context: Context, attrs: AttributeSet? = null) :
  AccessibilitySeekBarPreference(context, attrs) {

  override fun onBindViewHolder(holder: PreferenceViewHolder) {
    super.onBindViewHolder(holder)
    val seekBar = holder.findViewById(androidx.preference.R.id.seekbar) as? SeekBar ?: return
    describe(seekBar)
    ViewCompat.replaceAccessibilityAction(
      seekBar,
      AccessibilityActionCompat.ACTION_SCROLL_BACKWARD,
      null,
    ) { _, _ ->
      moveTo(seekBar, stepDown(value))
    }
    ViewCompat.replaceAccessibilityAction(
      seekBar,
      AccessibilityActionCompat.ACTION_SCROLL_FORWARD,
      null,
    ) { _, _ ->
      moveTo(seekBar, stepUp(value))
    }
    ViewCompat.replaceAccessibilityAction(seekBar, AccessibilityActionCompat.ACTION_CLICK, null) {
      _,
      _ ->
      askValue()
      true
    }
  }

  /** The next multiple of the increment above [current], so that typed values rejoin the steps. */
  private fun stepUp(current: Int): Int {
    val step = seekBarIncrement.coerceAtLeast(1)
    return Math.floorDiv(current, step) * step + step
  }

  /** The next multiple of the increment below [current]. */
  private fun stepDown(current: Int): Int {
    val step = seekBarIncrement.coerceAtLeast(1)
    return Math.floorDiv(current + step - 1, step) * step - step
  }

  /** Opens a field for a whole percentage from the slider's minimum to its maximum. */
  private fun askValue() {
    val padding = (20 * context.resources.displayMetrics.density).toInt()
    val edit =
      KeyboardSafeEditText(context).apply {
        inputType = InputType.TYPE_CLASS_NUMBER
        imeOptions = EditorInfo.IME_ACTION_DONE
        hint = title
        setText(value.toString())
        selectAll()
      }
    val frame =
      FrameLayout(context).apply {
        setPadding(padding, padding / 2, padding, 0)
        addView(edit)
      }
    val dialog =
      MaterialAlertDialogBuilder(context)
        .setTitle(title)
        .setView(frame)
        .setPositiveButton(android.R.string.ok, null)
        .setNegativeButton(android.R.string.cancel, null)
        .create()
    dialog.setOnShowListener {
      val ok = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
      ok?.setOnClickListener {
        val entered = edit.text.toString().trim().toIntOrNull()?.takeIf { it in min..max }
        if (entered == null) {
          edit.error = context.getString(R.string.percent_slider_invalid, min, max)
          return@setOnClickListener
        }
        dialog.dismiss()
        // As the user's own change, so that the preference's listener runs.
        if (callChangeListener(entered)) {
          value = entered
        }
      }
      edit.setOnEditorActionListener { _, actionId, event ->
        when {
          actionId == EditorInfo.IME_ACTION_DONE -> {
            ok?.performClick()
            true
          }
          event?.keyCode == KeyEvent.KEYCODE_ENTER -> {
            if (event.action == KeyEvent.ACTION_DOWN) ok?.performClick()
            true
          }
          else -> false
        }
      }
    }
    dialog.show()
    edit.requestFocus()
  }

  private fun moveTo(seekBar: SeekBar, newValue: Int): Boolean {
    // Set as the user's own change, so that the preference saves it and calls its listener.
    // A value of the preference: AccessibilitySeekBarPreference takes off the minimum.
    val arguments = Bundle()
    arguments.putFloat(
      AccessibilityNodeInfoCompat.ACTION_ARGUMENT_PROGRESS_VALUE,
      newValue.coerceIn(min, max).toFloat(),
    )
    val moved =
      seekBar.performAccessibilityAction(android.R.id.accessibilityActionSetProgress, arguments)
    describe(seekBar)
    return moved
  }

  private fun describe(seekBar: SeekBar) {
    ViewCompat.setStateDescription(
      seekBar,
      context.getString(R.string.tb_template_percent, value.toString()),
    )
  }
}
