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

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.AbsoluteSizeSpan
import android.text.style.BackgroundColorSpan
import android.text.style.CharacterStyle
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.text.style.SubscriptSpan
import android.text.style.SuperscriptSpan
import android.text.style.TextAppearanceSpan
import android.text.style.TypefaceSpan
import android.text.style.UnderlineSpan
import android.util.TypedValue
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.annotation.StringRes
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.web.BrowseTextCursor
import io.github.aaron_gh.sandfly.utils.AccessibilityEventListener
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.Filter
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import io.github.aaron_gh.sandfly.utils.StringBuilderUtils.DEFAULT_BREAKING_SEPARATOR
import io.github.aaron_gh.sandfly.utils.output.ColorNameUtils
import io.github.aaron_gh.sandfly.utils.output.TextFormattingUtils
import kotlin.math.roundToInt

/** The formatting of one character, as far as the app gives it. */
data class CharacterFormatting(
  val family: String? = null,
  /** The text size in pixels, or null when the app gives none. */
  val sizePx: Int? = null,
  /** The size against that of the text around it, when [sizePx] is null; 1 for the same size. */
  val relativeSize: Float = 1f,
  val bold: Boolean = false,
  val italic: Boolean = false,
  val underline: Boolean = false,
  val strikethrough: Boolean = false,
  val superscript: Boolean = false,
  val subscript: Boolean = false,
  val color: Int? = null,
  val background: Int? = null,
) {
  companion object {
    /**
     * Returns the formatting of the character at [index] of [text] from the spans on it, applied in
     * the order that Android draws them in. [baseSizePx] is the size of the text without spans.
     */
    @JvmStatic
    fun at(context: Context, text: CharSequence, index: Int, baseSizePx: Float?): CharacterFormatting {
      var family: String? = null
      var size = baseSizePx
      var relativeSize = 1f
      var style = Typeface.NORMAL
      var underline = false
      var strikethrough = false
      var superscript = false
      var subscript = false
      var color: Int? = null
      var background: Int? = null
      for (span in spansAt(text, index)) {
        when (span) {
          is StyleSpan -> style = style or span.style
          is UnderlineSpan -> underline = true
          is StrikethroughSpan -> strikethrough = true
          is SuperscriptSpan -> superscript = true
          is SubscriptSpan -> subscript = true
          is ForegroundColorSpan -> color = span.foregroundColor
          is BackgroundColorSpan -> background = span.backgroundColor
          is RelativeSizeSpan -> {
            relativeSize *= span.sizeChange
            size = size?.times(span.sizeChange)
          }
          is AbsoluteSizeSpan -> {
            relativeSize = 1f
            size =
              if (span.dip) {
                TypedValue.applyDimension(
                  TypedValue.COMPLEX_UNIT_DIP,
                  span.size.toFloat(),
                  context.resources.displayMetrics,
                )
              } else {
                span.size.toFloat()
              }
          }
          is TypefaceSpan -> span.family?.takeIf { it.isNotEmpty() }?.let { family = it }
          is TextAppearanceSpan -> {
            span.family?.takeIf { it.isNotEmpty() }?.let { family = it }
            style = style or span.textStyle
            if (span.textSize > 0) {
              relativeSize = 1f
              size = span.textSize.toFloat()
            }
            span.textColor?.defaultColor?.takeIf { it != 0 }?.let { color = it }
          }
        }
      }
      return CharacterFormatting(
        family,
        size?.roundToInt()?.takeIf { it > 0 },
        relativeSize,
        bold = style and Typeface.BOLD != 0,
        italic = style and Typeface.ITALIC != 0,
        underline,
        strikethrough,
        superscript,
        subscript,
        color,
        // A transparent background shows no color.
        background?.takeIf { Color.alpha(it) != 0 },
      )
    }

    private fun spansAt(text: CharSequence, index: Int): List<CharacterStyle> {
      if (text !is Spanned || index !in text.indices) return emptyList()
      return text.getSpans(index, index + 1, CharacterStyle::class.java).filter {
        index >= text.getSpanStart(it) &&
          index < text.getSpanEnd(it) &&
          !TextFormattingUtils.isComposingSpan(text, it)
      }
    }
  }
}

/**
 * The commands that speak the formatting of the character at the cursor: the font, colors and style
 * together, or each on its own.
 *
 * The character is the one last heard or typed. In a text field being edited, that is the one before
 * the cursor after the cursor went forward, otherwise the one after it, or the first of the selected
 * text. In other text it goes by the cursor of moves by character, word, line and so on, also in
 * browse mode, and is the first character of the focused item when it wasn't moved through.
 *
 * Only what the app gives with its text can be spoken. Android gives the size of the text of its own
 * text views too, from Android 11.
 */
object CursorFormatting {

  /** What a command speaks. */
  enum class Part(
    @StringRes private val command: Int,
    /** Spoken when the app gives none of it. */
    @StringRes val none: Int,
  ) {
    ALL(R.string.shortcut_value_speak_formatting_at_cursor, R.string.cursor_formatting_none),
    FONT(R.string.shortcut_value_speak_font_at_cursor, R.string.cursor_formatting_no_font),
    COLOR(R.string.shortcut_value_speak_color_at_cursor, R.string.cursor_formatting_no_color),
    STYLE(R.string.shortcut_value_speak_style_at_cursor, R.string.cursor_formatting_no_style);

    companion object {
      /** Returns what the command saved as [action] speaks, or null for other commands. */
      @JvmStatic
      fun of(context: Context, action: String): Part? =
        entries.firstOrNull { context.getString(it.command) == action }
    }
  }

  /** A character: [index] in [text], which [node] shows, if it is known which node does. */
  class Place(val text: CharSequence, val index: Int, val node: AccessibilityNodeInfoCompat?)

  /**
   * Returns what to speak for [part] at the cursor in [focused]. [own] and [traversed] are the
   * cursors that [TextPosition.cursorOf] takes, and [caretWentForward] is whether the cursor of the
   * text field being edited last went forward.
   */
  @JvmStatic
  fun describe(
    context: Context,
    focused: AccessibilityNodeInfoCompat?,
    own: TextCursor?,
    traversed: TextCursor?,
    caretWentForward: Boolean,
    part: Part,
  ): CharSequence {
    val place =
      placeOf(focused, own, traversed, caretWentForward)
        ?: return context.getString(R.string.cursor_formatting_no_text)
    // The size takes a call to the app, so it is only asked for when it is spoken.
    val size = if (part == Part.ALL || part == Part.FONT) textSizePx(place.node) else null
    return describe(context, CharacterFormatting.at(context, place.text, place.index, size), part)
      ?: context.getString(part.none)
  }

  /** Returns [part] of [formatting] as speech, or null when the app gives none of it. */
  @VisibleForTesting
  fun describe(context: Context, formatting: CharacterFormatting, part: Part): CharSequence? {
    val said = ArrayList<CharSequence>()
    if (part == Part.ALL || part == Part.FONT) {
      formatting.family?.let { said.add(context.getString(R.string.format_font_family, it)) }
      val size = formatting.sizePx
      when {
        size != null -> said.add(context.getString(R.string.format_size_in_px, size))
        formatting.relativeSize > 1f -> said.add(context.getString(R.string.format_size_bigger))
        formatting.relativeSize < 1f -> said.add(context.getString(R.string.format_size_smaller))
      }
    }
    if (part == Part.ALL || part == Part.STYLE) {
      when {
        formatting.bold && formatting.italic -> said.add(context.getString(R.string.format_bold_italic))
        formatting.bold -> said.add(context.getString(R.string.format_bold))
        formatting.italic -> said.add(context.getString(R.string.format_italic))
      }
      if (formatting.underline) said.add(context.getString(R.string.format_underline))
      if (formatting.strikethrough) said.add(context.getString(R.string.format_strikethrough))
      if (formatting.superscript) said.add(context.getString(R.string.cursor_formatting_superscript))
      if (formatting.subscript) said.add(context.getString(R.string.cursor_formatting_subscript))
    }
    if (part == Part.ALL || part == Part.COLOR) {
      // The hex value only where the color was asked for on its own.
      val hex = part == Part.COLOR
      formatting.color?.let { said.add(color(context, R.string.format_foreground_color, it, hex)) }
      formatting.background?.let {
        said.add(color(context, R.string.format_background_color, it, hex))
      }
    }
    if (said.isEmpty()) return null
    // Appended rather than joined as strings, to keep the spans that spell out hex values.
    val text = SpannableStringBuilder()
    for (phrase in said) {
      if (text.isNotEmpty()) text.append(DEFAULT_BREAKING_SEPARATOR)
      text.append(phrase)
    }
    return text
  }

  private fun color(context: Context, @StringRes label: Int, color: Int, hex: Boolean): CharSequence {
    val text = SpannableStringBuilder(context.getString(label))
    text.append(' ').append(ColorNameUtils.getColorName(context, color))
    if (hex) {
      text.append(DEFAULT_BREAKING_SEPARATOR).append(ColorNameUtils.getColorHexValue(context, color))
    }
    return text
  }

  /** Returns the character whose formatting to speak, or null when [focused] has no text. */
  @VisibleForTesting
  fun placeOf(
    focused: AccessibilityNodeInfoCompat?,
    own: TextCursor?,
    traversed: TextCursor?,
    caretWentForward: Boolean,
  ): Place? {
    focused ?: return null
    if (TextPosition.isBeingEdited(focused)) {
      val text = focused.text
      if (text.isNullOrEmpty() || focused.isShowingHintText) return null
      val start = focused.textSelectionStart
      val end = focused.textSelectionEnd
      val index =
        when {
          start != end -> minOf(start, end)
          // At the start of a line, as after a move down, the line break before it wasn't heard.
          caretWentForward && text.getOrNull(end - 1) != '\n' -> end - 1
          else -> end
        }
      return Place(text, index.coerceIn(text.indices), focused)
    }
    BrowseTextCursor.placeIn(focused)?.let {
      return it
    }
    val cursor = own ?: traversed
    if (cursor != null && cursor.text.isNotEmpty()) {
      val index = if (cursor.forward) cursor.offset - 1 else cursor.offset
      val text = cursor.text.toString()
      val node = textNode(focused) { it.text?.toString() == text }
      return Place(node?.text ?: cursor.text, index.coerceIn(cursor.text.indices), node)
    }
    val node =
      textNode(focused) {
        it.isVisibleToUser && !it.isShowingHintText && !it.text.isNullOrBlank()
      } ?: return null
    return Place(node.text, node.text.indexOfFirst { !it.isWhitespace() }, node)
  }

  /** Returns the first of [node] and the nodes inside it that [accept] takes. */
  private fun textNode(
    node: AccessibilityNodeInfoCompat,
    accept: (AccessibilityNodeInfoCompat) -> Boolean,
  ): AccessibilityNodeInfoCompat? =
    AccessibilityNodeInfoUtils.getSelfOrMatchingDescendant(node, Filter.node { accept(it) })

  /** Returns the text size of [node], if it is an Android text view, which gives it. */
  private fun textSizePx(node: AccessibilityNodeInfoCompat?): Float? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
    val info = node?.unwrap() ?: return null
    val key = AccessibilityNodeInfo.EXTRA_DATA_RENDERING_INFO_KEY
    if (info.availableExtraData?.contains(key) != true) return null
    // A copy, as the node may be one that is kept, such as an item of browse mode.
    val copy = AccessibilityNodeInfo(info)
    if (!copy.refreshWithExtraData(key, Bundle())) return null
    return copy.extraRenderingInfo?.textSizeInPx?.takeIf { it > 0 }
  }
}

/**
 * Keeps whether the cursor of the text field being edited last went forward, by typing or by moving,
 * so that the text last heard is before it rather than after it.
 */
class CaretDirectionTracker : AccessibilityEventListener {

  private var caret = UNKNOWN

  /** Whether the cursor last went forward. */
  var wentForward = false
    private set

  override fun getEventTypes(): Int =
    AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED or
      AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED or
      AccessibilityEvent.TYPE_VIEW_FOCUSED

  override fun onAccessibilityEvent(event: AccessibilityEvent, eventId: EventId?) {
    when (event.eventType) {
      AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED -> {
        wentForward = event.addedCount > 0
        caret = event.fromIndex + maxOf(event.addedCount, 0)
      }
      AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED -> {
        val to = event.toIndex
        // Typing is followed by an event for the place that the cursor is already known to be at.
        if (to == caret) return
        wentForward = caret != UNKNOWN && to > caret
        caret = to
      }
      else -> {
        wentForward = false
        caret = UNKNOWN
      }
    }
  }

  private companion object {
    const val UNKNOWN = -1
  }
}
