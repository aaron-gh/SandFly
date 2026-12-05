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
package io.github.aaron_gh.sandfly.screenreader.handwriting

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.text.Editable
import android.text.Selection
import android.text.SpannableStringBuilder
import android.view.View
import android.view.inputmethod.BaseInputConnection
import io.github.aaron_gh.sandfly.screenreader.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * The editing actions of the handwriting keyboard on a text field, edited through its input
 * connection as the keyboard edits an app's field, and what they say.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HandwritingEditorTest {
  private lateinit var context: Context
  private lateinit var editor: HandwritingEditor

  /** A text field: its text, and the input connection the keyboard edits it through. */
  private class Field(context: Context, text: String, start: Int, end: Int = start) :
    BaseInputConnection(View(context), true) {
    val content: Editable = SpannableStringBuilder(text).also { Selection.setSelection(it, start, end) }

    override fun getEditable(): Editable = content

    val text: String
      get() = content.toString()

    val start: Int
      get() = Selection.getSelectionStart(content)

    val end: Int
      get() = Selection.getSelectionEnd(content)
  }

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    editor = HandwritingEditor(context)
  }

  private fun run(field: Field, action: HandwritingAction): String? = editor.perform(action, field)?.toString()

  @Test
  fun characterMovesSayTheCharacterMovedOver() {
    val field = Field(context, "ab c", 0)
    assertEquals("a", run(field, HandwritingAction.NEXT_CHARACTER))
    assertEquals(1, field.start)
    assertEquals("b", run(field, HandwritingAction.NEXT_CHARACTER))
    assertEquals("space", run(field, HandwritingAction.NEXT_CHARACTER).orEmpty().lowercase())
    assertEquals("c", run(field, HandwritingAction.NEXT_CHARACTER))
    assertEquals(4, field.start)
    assertEquals(context.getString(R.string.notification_type_end_of_field), run(field, HandwritingAction.NEXT_CHARACTER))
    assertEquals(4, field.start)
    assertEquals("c", run(field, HandwritingAction.PREVIOUS_CHARACTER))
    assertEquals(3, field.start)
    assertEquals(3, field.end)
  }

  @Test
  fun characterMoveKeepsAnEmojiWhole() {
    val field = Field(context, "a😀b", 1)
    run(field, HandwritingAction.NEXT_CHARACTER)
    assertEquals(3, field.start)
  }

  @Test
  fun wordMovesGoToTheEndAndStartOfWords() {
    val field = Field(context, "Hello big, world.", 0)
    assertEquals("Hello", run(field, HandwritingAction.NEXT_WORD))
    assertEquals(5, field.start)
    assertEquals("big", run(field, HandwritingAction.NEXT_WORD))
    assertEquals(9, field.start)
    assertEquals("world", run(field, HandwritingAction.NEXT_WORD))
    assertEquals(16, field.start)
    assertEquals("world", run(field, HandwritingAction.PREVIOUS_WORD))
    assertEquals(11, field.start)
    assertEquals("big", run(field, HandwritingAction.PREVIOUS_WORD))
    assertEquals(6, field.start)
  }

  @Test
  fun sentenceMovesPassOneSentence() {
    val field = Field(context, "One two. Three four? Five.", 0)
    assertEquals("One two.", run(field, HandwritingAction.NEXT_SENTENCE))
    assertEquals(9, field.start)
    assertEquals("Three four?", run(field, HandwritingAction.NEXT_SENTENCE))
    assertEquals(21, field.start)
    assertEquals("Three four?", run(field, HandwritingAction.PREVIOUS_SENTENCE))
    assertEquals(9, field.start)
  }

  @Test
  fun paragraphMovesPassALineBreak() {
    val field = Field(context, "First line\n\nSecond\nThird", 0)
    assertEquals("First line", run(field, HandwritingAction.NEXT_PARAGRAPH))
    assertEquals(11, field.start)
    // The empty line is passed over with the paragraph after it.
    assertEquals("Second", run(field, HandwritingAction.NEXT_PARAGRAPH))
    assertEquals(19, field.start)
    assertEquals("Third", run(field, HandwritingAction.NEXT_PARAGRAPH))
    assertEquals(24, field.start)
    assertEquals("Third", run(field, HandwritingAction.PREVIOUS_PARAGRAPH))
    assertEquals(19, field.start)
    assertEquals("Second", run(field, HandwritingAction.PREVIOUS_PARAGRAPH))
    assertEquals(12, field.start)
  }

  @Test
  fun startAndEndOfText() {
    val field = Field(context, "Some text", 4)
    assertEquals(string(R.string.notification_type_end_of_field), run(field, HandwritingAction.END_OF_TEXT))
    assertEquals(9, field.start)
    assertEquals(string(R.string.notification_type_beginning_of_field), run(field, HandwritingAction.START_OF_TEXT))
    assertEquals(0, field.start)
    assertEquals(0, field.end)
  }

  @Test
  fun selectionModeMakesMovesSelect() {
    val field = Field(context, "Hello world", 0)
    assertEquals(string(R.string.notification_type_selection_mode_on), run(field, HandwritingAction.SELECTION_MODE))
    assertTrue(editor.isSelecting)
    assertEquals("Hello, selected", run(field, HandwritingAction.NEXT_WORD))
    assertEquals(0, field.start)
    assertEquals(5, field.end)
    assertEquals("world, selected", run(field, HandwritingAction.NEXT_WORD))
    assertEquals(11, field.end)
    assertEquals("d, unselected", run(field, HandwritingAction.PREVIOUS_CHARACTER))
    assertEquals("Hello worl", field.getSelectedText(0).toString())
    val off = run(field, HandwritingAction.SELECTION_MODE).orEmpty()
    assertTrue(off, off.startsWith(string(R.string.notification_type_selection_mode_off)))
    assertTrue(off, off.contains("Hello worl"))
    assertFalse(editor.isSelecting)
    // With selection mode off, a move leaves the selection.
    assertEquals("d", run(field, HandwritingAction.NEXT_CHARACTER))
    assertEquals(11, field.start)
    assertEquals(11, field.end)
  }

  @Test
  fun selectionModeSelectsToTheEndOfText() {
    val field = Field(context, "Hello world", 6)
    run(field, HandwritingAction.SELECTION_MODE)
    val said = run(field, HandwritingAction.END_OF_TEXT).orEmpty()
    assertTrue(said, said.contains("world, selected"))
    assertEquals("world", field.getSelectedText(0).toString())
  }

  @Test
  fun selectAllSelectsTheWholeText() {
    val field = Field(context, "Hello world", 3)
    assertEquals("Selected text: Hello world", run(field, HandwritingAction.SELECT_ALL))
    assertEquals(0, field.start)
    assertEquals(11, field.end)
    assertTrue(editor.isSelecting)
  }

  @Test
  fun copyCutAndPasteUseTheClipboard() {
    val clipboard = context.getSystemService(ClipboardManager::class.java)
    val field = Field(context, "Hello world", 0, 5)
    assertEquals("copied, Hello", run(field, HandwritingAction.COPY))
    assertEquals("Hello", clipboard.primaryClip!!.getItemAt(0).text.toString())
    assertEquals("Hello world", field.text)

    Selection.setSelection(field.content, 5, 11)
    assertEquals("cut,  world", run(field, HandwritingAction.CUT))
    assertEquals("Hello", field.text)
    assertEquals(" world", clipboard.primaryClip!!.getItemAt(0).text.toString())

    Selection.setSelection(field.content, 0)
    assertEquals("pasted,  world", run(field, HandwritingAction.PASTE))
    assertEquals(" worldHello", field.text)
  }

  @Test
  fun cutOfTheWholeTextSaysItIsCleared() {
    val field = Field(context, "Hi", 0, 2)
    val said = run(field, HandwritingAction.CUT).orEmpty()
    assertTrue(said, said.endsWith(string(R.string.value_text_cleared)))
    assertEquals("", field.text)
  }

  @Test
  fun copyAndCutWithoutASelectionSayThereIsNone() {
    val field = Field(context, "Hello", 2)
    assertEquals(string(R.string.cannot_copy_feedback), run(field, HandwritingAction.COPY))
    assertEquals(string(R.string.cannot_cut_feedback), run(field, HandwritingAction.CUT))
    assertEquals("Hello", field.text)
  }

  @Test
  fun pasteOfASensitiveClipSaysPassword() {
    val clip = ClipData.newPlainText(null, "secret")
    clip.description.extras = android.os.PersistableBundle().apply { putBoolean("android.content.extra.IS_SENSITIVE", true) }
    context.getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
    val field = Field(context, "", 0)
    assertEquals("pasted, password", run(field, HandwritingAction.PASTE))
    assertEquals("secret", field.text)
  }

  @Test
  fun selectAllAndDeleteClearsTheText() {
    val field = Field(context, "Hello world", 4)
    assertEquals(string(R.string.value_text_cleared), run(field, HandwritingAction.DELETE_ALL))
    assertEquals("", field.text)
    assertEquals(string(R.string.handwriting_empty), run(field, HandwritingAction.DELETE_ALL))
  }

  @Test
  fun readAllSaysTheWholeText() {
    val field = Field(context, "One. Two.", 5)
    assertEquals("One. Two.", run(field, HandwritingAction.READ_ALL))
    assertEquals(5, field.start)
    assertEquals(string(R.string.handwriting_empty), run(Field(context, "", 0), HandwritingAction.READ_ALL))
  }

  @Test
  fun keyboardActionsAreNotEditing() {
    val field = Field(context, "Hello", 2)
    assertNull(run(field, HandwritingAction.SPACE))
    assertNull(run(field, HandwritingAction.HIDE))
    assertEquals("Hello", field.text)
  }

  @Test
  fun ownFieldGetsOnlyTheMenuActions() {
    val field = Field(context, "Hello", 2)
    assertTrue(editor.performInOwnField(HandwritingAction.SELECT_ALL, field))
    assertFalse(editor.performInOwnField(HandwritingAction.NEXT_WORD, field))
    assertFalse(editor.performInOwnField(HandwritingAction.READ_ALL, field))
  }

  private fun string(id: Int): String = context.getString(id)
}
