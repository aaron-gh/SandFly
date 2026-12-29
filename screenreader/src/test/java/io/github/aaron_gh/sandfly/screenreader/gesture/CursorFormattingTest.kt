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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.graphics.Color
import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.style.AbsoluteSizeSpan
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.text.style.SubscriptSpan
import android.text.style.SuperscriptSpan
import android.text.style.TypefaceSpan
import android.text.style.UnderlineSpan
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.EditText
import android.widget.TextView
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.commands.Commands
import io.github.aaron_gh.sandfly.screenreader.gesture.CursorFormatting.Part
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Checks the commands that speak the formatting at the cursor. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CursorFormattingTest {

  private val context = RuntimeEnvironment.getApplication()

  @Before
  fun setUp() {
    // The list of commands needs it; other tests may or may not have done it already.
    FormFactorUtils.initialize(context)
  }

  /** "plain bold": the second word is bold, red on yellow, 40 pixels and monospace. */
  private val text =
    SpannableString("plain bold").apply {
      set(StyleSpan(Typeface.BOLD), 6, 10)
      set(ForegroundColorSpan(Color.RED), 6, 10)
      set(BackgroundColorSpan(Color.YELLOW), 6, 10)
      set(AbsoluteSizeSpan(40), 6, 10)
      set(TypefaceSpan("monospace"), 6, 10)
    }

  private fun SpannableString.set(span: Any, start: Int, end: Int, flags: Int = 0) =
    setSpan(span, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE or flags)

  private fun at(text: CharSequence, index: Int, size: Float? = null) =
    CharacterFormatting.at(context, text, index, size)

  private fun say(text: CharSequence, index: Int, part: Part, size: Float? = null) =
    CursorFormatting.describe(context, at(text, index, size), part)?.toString()

  @Test
  fun speaksEachPartAndAllOfThem() {
    assertEquals("font family monospace, 40 pixels", say(text, 6, Part.FONT))
    assertEquals("color red, #FF0000, background color yellow, #FFFF00", say(text, 6, Part.COLOR))
    assertEquals("bold", say(text, 6, Part.STYLE))
    assertEquals(
      "font family monospace, 40 pixels, bold, color red, background color yellow",
      say(text, 6, Part.ALL),
    )
  }

  @Test
  fun formattingEndsWhereItsSpanDoes() {
    for (part in Part.entries) assertNull(say(text, 5, part))
    assertEquals("bold", say(text, 9, Part.STYLE))
    // Past the text, and text without spans.
    assertNull(say(text, 10, Part.STYLE))
    assertNull(say("plain", 0, Part.ALL))
  }

  @Test
  fun overlappingStylesAddUpAndTheLastColorWins() {
    val mixed =
      SpannableString("abc").apply {
        set(StyleSpan(Typeface.BOLD), 0, 3)
        set(StyleSpan(Typeface.ITALIC), 1, 3)
        set(UnderlineSpan(), 1, 2)
        set(StrikethroughSpan(), 1, 2)
        set(ForegroundColorSpan(Color.RED), 0, 3)
        set(ForegroundColorSpan(Color.BLUE), 1, 3)
      }
    assertEquals("bold", say(mixed, 0, Part.STYLE))
    assertEquals("bold italic, underline, strikethrough", say(mixed, 1, Part.STYLE))
    assertEquals("color red, #FF0000", say(mixed, 0, Part.COLOR))
    assertEquals("color blue, #0000FF", say(mixed, 1, Part.COLOR))
  }

  @Test
  fun relativeSizesGoByTheSizeOfTheTextWhenItIsKnown() {
    val big = SpannableString("abc").apply { set(RelativeSizeSpan(1.5f), 1, 3) }
    assertEquals("30 pixels", say(big, 1, Part.FONT, size = 20f))
    assertEquals("20 pixels", say(big, 0, Part.FONT, size = 20f))
    assertEquals("bigger size", say(big, 1, Part.FONT))
    val small = SpannableString("abc").apply { set(RelativeSizeSpan(0.5f), 0, 3) }
    assertEquals("smaller size", say(small, 1, Part.FONT))
  }

  @Test
  fun superscriptAndSubscriptAreStyles() {
    val formula =
      SpannableString("x2H2").apply {
        set(SuperscriptSpan(), 1, 2)
        set(SubscriptSpan(), 3, 4)
      }
    assertNull(say(formula, 0, Part.STYLE))
    assertEquals("superscript", say(formula, 1, Part.STYLE))
    assertEquals("subscript", say(formula, 3, Part.ALL))
  }

  @Test
  fun composingUnderlineAndTransparentBackgroundAreNotFormatting() {
    val typed =
      SpannableString("word").apply {
        set(UnderlineSpan(), 0, 4, Spanned.SPAN_COMPOSING)
        set(BackgroundColorSpan(Color.TRANSPARENT), 0, 4)
      }
    assertNull(say(typed, 1, Part.ALL))
  }

  @Test
  fun textFieldGoesByItsCursor() {
    val field = field(cursor = 6)
    // After a move back, or from another place, the character after the cursor.
    assertIndex(6, field, caretWentForward = false)
    // After typing or a move forward, the one before it, which was heard.
    assertIndex(5, field, caretWentForward = true)
    // At the ends there is one character to go by.
    assertIndex(9, field(cursor = 10), caretWentForward = false)
    assertIndex(0, field(cursor = 0), caretWentForward = true)
    // The start of selected text, either way that it was selected.
    assertIndex(2, field(cursor = 8).apply { setTextSelection(2, 8) }, caretWentForward = true)
    assertIndex(2, field(cursor = 8).apply { setTextSelection(8, 2) }, caretWentForward = false)
  }

  @Test
  fun textFieldAtTheStartOfALineGoesByThatLine() {
    val lines = field(cursor = 4).apply { this.text = "one\ntwo" }
    assertIndex(4, lines, caretWentForward = true)
  }

  @Test
  fun textFieldIgnoresCursorsOfOtherText() {
    val other = TextCursor("Other", 2)
    assertEquals(6, CursorFormatting.placeOf(field(cursor = 6), other, other, false)?.index)
  }

  @Test
  fun emptyFieldAndHintHaveNoText() {
    assertNull(CursorFormatting.placeOf(field(cursor = 0).apply { text = "" }, null, null, false))
    val hint = field(cursor = 0).apply { isShowingHintText = true }
    assertNull(CursorFormatting.placeOf(hint, null, null, false))
    assertEquals(
      context.getString(R.string.cursor_formatting_no_text),
      CursorFormatting.describe(context, null, null, null, false, Part.ALL),
    )
  }

  @Test
  fun otherTextGoesByTheTextLastMovedOver() {
    val item = node(TextView::class.java.name, text)
    fun index(cursor: TextCursor) = CursorFormatting.placeOf(item, cursor, null, false)?.index
    assertEquals(6, index(TextCursor(text.toString(), 7, forward = true)))
    assertEquals(6, index(TextCursor(text.toString(), 6, forward = false)))
    assertEquals(9, index(TextCursor(text.toString(), 10, forward = false)))
    // The formatting is that of the item's text, as the cursor's text can have none.
    val cursor = TextCursor(text.toString(), 7, forward = true)
    assertEquals(
      "bold",
      CursorFormatting.describe(context, item, null, cursor, false, Part.STYLE).toString(),
    )
  }

  @Test
  fun anItemNotMovedThroughGoesByItsFirstCharacter() {
    val label = SpannableString("  Title").apply { set(StyleSpan(Typeface.ITALIC), 2, 7) }
    val row = node("android.widget.LinearLayout", null)
    shadowOf(row.unwrap()).addChild(node(TextView::class.java.name, label).unwrap())
    assertEquals(
      "italic",
      CursorFormatting.describe(context, row, null, null, false, Part.STYLE).toString(),
    )
  }

  @Test
  fun saysWhenTheAppGivesNoFormatting() {
    val item = node(TextView::class.java.name, "plain")
    val messages =
      mapOf(
        Part.ALL to "No formatting reported by the app",
        Part.FONT to "No font reported by the app",
        Part.COLOR to "No color reported by the app",
        Part.STYLE to "No style reported by the app",
      )
    for ((part, message) in messages) {
      assertEquals(
        message,
        CursorFormatting.describe(context, item, null, null, false, part).toString(),
      )
    }
  }

  @Test
  fun caretDirectionFollowsTypingAndMoves() {
    val tracker = CaretDirectionTracker()
    fun selection(to: Int) =
      tracker.onAccessibilityEvent(
        AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED).apply {
          fromIndex = to
          toIndex = to
        },
        null,
      )
    fun change(from: Int, added: Int, removed: Int) =
      tracker.onAccessibilityEvent(
        AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED).apply {
          fromIndex = from
          addedCount = added
          removedCount = removed
        },
        null,
      )
    // The first place known is not a move.
    selection(4)
    assertFalse(tracker.wentForward)
    selection(5)
    assertTrue(tracker.wentForward)
    selection(3)
    assertFalse(tracker.wentForward)
    // Typing, and the event for the cursor after it.
    change(from = 3, added = 1, removed = 0)
    selection(4)
    assertTrue(tracker.wentForward)
    // Deleting.
    change(from = 3, added = 0, removed = 1)
    selection(3)
    assertFalse(tracker.wentForward)
    selection(8)
    tracker.onAccessibilityEvent(
      AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_FOCUSED),
      null,
    )
    assertFalse(tracker.wentForward)
  }

  @Test
  fun eachCommandHasItsPart() {
    val commands =
      mapOf(
        R.string.shortcut_value_speak_formatting_at_cursor to Part.ALL,
        R.string.shortcut_value_speak_font_at_cursor to Part.FONT,
        R.string.shortcut_value_speak_color_at_cursor to Part.COLOR,
        R.string.shortcut_value_speak_style_at_cursor to Part.STYLE,
      )
    for ((value, part) in commands) assertEquals(part, Part.of(context, context.getString(value)))
    assertNull(Part.of(context, context.getString(R.string.shortcut_value_speak_position)))
  }

  @Test
  fun commandsHaveNoKeyboardActionSoNoDefaultShortcut() {
    val commands =
      Commands.categories(context).flatMap { it.commands }.filter { Part.of(context, it.value) != null }
    assertEquals(Part.entries.size, commands.size)
    for (command in commands) assertNull(command.label, command.keyboardAction)
  }

  private fun assertIndex(index: Int, field: AccessibilityNodeInfoCompat, caretWentForward: Boolean) =
    assertEquals(index, CursorFormatting.placeOf(field, null, null, caretWentForward)?.index)

  private fun field(cursor: Int) =
    node(EditText::class.java.name, text).apply {
      isEditable = true
      isFocused = true
      setTextSelection(cursor, cursor)
    }

  private fun node(className: String, text: CharSequence?): AccessibilityNodeInfoCompat =
    AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo().apply { setSource(View(context)) }).apply {
      this.className = className
      this.text = text
      isVisibleToUser = true
    }
}
