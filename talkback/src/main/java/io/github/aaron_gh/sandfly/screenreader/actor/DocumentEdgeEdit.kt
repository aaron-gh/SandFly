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

package com.google.android.accessibility.talkback.actor

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.accessibility.talkback.Feedback
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.actor.voicecommands.TextOperation
import com.google.android.accessibility.talkback.actor.voicecommands.TextTarget
import com.google.android.accessibility.talkback.actor.voicecommands.TextUnit
import com.google.android.accessibility.talkback.actor.voicecommands.VoiceTextRanges
import java.util.Locale

/**
 * Copy to start of document, Copy to end of document, Delete to start of document and Delete to
 * end of document: the text from the cursor to the start or end of the text of an edit field, as
 * the voice commands "copy to the start" and "delete to the end" find it. Copied text is without
 * the white space at its ends. Deleting needs the cursor of a field with input focus.
 */
object DocumentEdgeEdit {
  /** Receives what to say. */
  fun interface Announcer {
    fun announce(text: CharSequence)
  }

  /**
   * The edit that copies ([copy]) or deletes the text of [field] from the cursor to its start, or
   * its [end], or null after announcing why there is none: a password field, a delete without a
   * known cursor, or the cursor at that start or end already.
   */
  @JvmStatic
  fun feedback(
    context: Context,
    field: AccessibilityNodeInfoCompat,
    copy: Boolean,
    end: Boolean,
    announcer: Announcer,
  ): Feedback.EditText.Builder? {
    if (field.isPassword) {
      announcer.announce(context.getString(R.string.voice_commands_text_password))
      return null
    }
    if (!copy && !hasKnownCursor(field.isFocused, field.textSelectionStart, field.textSelectionEnd)) {
      // Deleting from an end of the text that stands in for the cursor could empty the field.
      announcer.announce(context.getString(R.string.document_edge_edit_no_cursor))
      return null
    }
    val text = if (field.isShowingHintText) "" else field.text?.toString().orEmpty()
    return when (
      val plan = plan(text, field.textSelectionStart, field.textSelectionEnd, copy, end)
    ) {
      is VoiceTextRanges.Plan.Edit ->
        Feedback.edit(
            field,
            if (copy) Feedback.EditText.Action.COPY_RANGE
            else Feedback.EditText.Action.DELETE_RANGE,
          )
          .setRangeStart(plan.start)
          .setRangeEnd(plan.end)
      else -> {
        announcer.announce(
          context.getString(
            if (end) R.string.notification_type_end_of_field
            else R.string.notification_type_beginning_of_field
          )
        )
        null
      }
    }
  }

  /**
   * Whether the cursor of a field is known: the field has input focus and reports a selection. A
   * field with accessibility focus only can report no cursor (-1) or 0 wherever the cursor was.
   */
  @VisibleForTesting
  @JvmStatic
  fun hasKnownCursor(focused: Boolean, selectionStart: Int, selectionEnd: Int): Boolean =
    focused && selectionStart >= 0 && selectionEnd >= 0

  /**
   * What copying ([copy]) or deleting from the selection of [text] to its start, or its [end],
   * does. Going to the end starts at the end of the selection, going to the start at its start.
   */
  @VisibleForTesting
  @JvmStatic
  fun plan(
    text: String,
    selectionStart: Int,
    selectionEnd: Int,
    copy: Boolean,
    end: Boolean,
  ): VoiceTextRanges.Plan =
    VoiceTextRanges.plan(
      text,
      selectionStart,
      selectionEnd,
      if (copy) TextOperation.COPY else TextOperation.DELETE,
      TextTarget.Boundary(TextUnit.TEXT, end),
      // The whole text is one unit in any language.
      Locale.ROOT,
    )
}
