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
package io.github.aaron_gh.sandfly.screenreader.keyboard

import android.content.Context
import android.content.SharedPreferences
import android.text.InputType
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences
import io.github.aaron_gh.sandfly.braille.common.ImeConnection
import io.github.aaron_gh.sandfly.braille.common.SandFlySpeaker
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleTranslateUtils
import io.github.aaron_gh.sandfly.braille.common.translate.EditBuffer
import io.github.aaron_gh.sandfly.braille.common.translate.EditBufferUtils
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.keyboardecho.KeyboardEchoSettings
import io.github.aaron_gh.sandfly.utils.input.TextEventFilter.TypingInput
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * Braille input of the SandFly keyboard: braille keys of the physical keyboard ([BrailleKeys]) type
 * cells, which go through the braille table and contracted braille setting of the braille keyboard,
 * as cells typed on its screen do. Space types a space, or with one key at a time the cell being
 * built; Backspace and Delete delete. Enter types a line break in multi-line fields. Other keys, and
 * Enter in other fields, finish the word typed in braille and go to the app. Keys with a modifier are
 * left to the app and SandFly.
 *
 * It applies in text fields other than number, phone and date fields, while Typing > Physical
 * keyboard > Braille input is on. The braille keyboard's keyboard echo setting decides whether the
 * cells and words typed are spoken; SandFly then doesn't speak the text changes too.
 */
internal class BrailleTyping(
  private val context: Context,
  private val prefs: SharedPreferences,
  private val connection: () -> InputConnection?,
  private val editorInfo: () -> EditorInfo?,
  /** Makes the edit buffer of the braille table in use, or null. Replaced in tests. */
  private val createBuffer: (Context) -> EditBuffer? = ::defaultBuffer,
  /** The edit buffer's speech. Replaced in tests. */
  private val speaker: SandFlySpeaker = HostSpeaker,
) {
  private val keys = BrailleKeys()

  private var buffer: EditBuffer? = null
  private var bufferKey: String? = null

  /** Whether the field being edited takes braille input. */
  private var fieldTakesBraille = false

  /** Braille keys whose press was taken, so that their release is taken too. */
  private val takenDots = mutableSetOf<Int>()

  fun isOn(): Boolean = isOn(context, prefs)

  /** Whether braille keys type braille in the field being edited. */
  val active: Boolean
    get() = fieldTakesBraille && isOn()

  fun onStartInput(info: EditorInfo) {
    keys.reset()
    takenDots.clear()
    fieldTakesBraille = takesBraille(info.inputType)
  }

  fun onFinishInput() {
    finish()
    keys.reset()
    takenDots.clear()
    fieldTakesBraille = false
  }

  /**
   * Puts the word typed in braille and still held, with the cell being built, in the field, as
   * braille input turns off or before a key goes to the app. Returns whether there was one.
   */
  fun finish(): Boolean {
    val cell = keys.takePending()
    val (buffer, conn) =
      if (cell != 0) bufferAndConnection() ?: return false
      else (buffer ?: return false) to (imeConnection() ?: return false)
    if (cell != 0) append(buffer, conn, cell)
    if (!buffer.hasHoldings(conn)) return cell != 0
    mark()
    buffer.commit(conn)
    return true
  }

  fun onUpdateSelection(newSelStart: Int, newSelEnd: Int, candidatesStart: Int, candidatesEnd: Int) {
    val conn = imeConnection() ?: return
    buffer?.onSelectionUpdated(conn, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
  }

  /** Handles a key down; returns whether braille input took it. */
  fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
    if (!active) {
      // Turned off in Settings while a word typed in braille was held.
      finishBeforeKey()
      return false
    }
    if (KeyEvent.isModifierKey(keyCode)) return false
    if (event.metaState and MODIFIERS != 0) {
      finishBeforeKey()
      return false
    }
    keys.layout =
      BrailleKeys.Layout.of(
        prefs.getString(context.getString(R.string.pref_sandfly_keyboard_braille_keys_key), null)
      )
    keys.oneAtATime = oneAtATime(context, prefs)
    val dot = keys.layout.dotOf(keyCode)
    if (dot != 0) {
      takenDots += keyCode
      if (event.repeatCount > 0) return true
      val built = keys.press(dot)
      if (built >= 0) {
        speaker.speak(
          if (built == 0) context.getString(R.string.braille_input_no_dots)
          else BrailleTranslateUtils.getDotsText(context.resources, cell(built)),
          SandFlySpeaker.AnnounceType.INTERRUPT,
        )
      }
      return true
    }
    when (keyCode) {
      KeyEvent.KEYCODE_SPACE -> {
        // With keys pressed together, Space while braille keys are down does nothing.
        if (keys.anyHeld) return true
        val (buffer, conn) = bufferAndConnection() ?: return false
        val cell = keys.takePending()
        if (cell != 0) {
          if (event.repeatCount == 0) append(buffer, conn, cell)
        } else {
          mark()
          buffer.appendSpace(conn)
        }
        return true
      }
      KeyEvent.KEYCODE_DEL -> {
        if (keys.clearPending()) {
          speaker.speak(
            context.getString(R.string.braille_input_no_dots),
            SandFlySpeaker.AnnounceType.INTERRUPT,
          )
          return true
        }
        val (buffer, conn) = bufferAndConnection() ?: return false
        mark()
        buffer.deleteCharacterBackward(conn)
        return true
      }
      KeyEvent.KEYCODE_FORWARD_DEL -> {
        val (buffer, conn) = bufferAndConnection() ?: return false
        mark()
        buffer.deleteCharacterForward(conn)
        return true
      }
      KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> {
        if (EditBufferUtils.isMultiLineField(editorInfo()?.inputType ?: 0)) {
          val (buffer, conn) = bufferAndConnection() ?: return false
          val cell = keys.takePending()
          if (cell != 0) append(buffer, conn, cell)
          mark()
          buffer.appendNewline(conn)
          return true
        }
      }
    }
    // Arrows, punctuation and other keys, and Enter in single-line fields, go to the app after the
    // word typed in braille.
    finishBeforeKey()
    return false
  }

  /** Handles a key up; returns whether braille input took it. */
  fun onKeyUp(keyCode: Int): Boolean {
    if (!takenDots.remove(keyCode)) return false
    val dot = keys.layout.dotOf(keyCode)
    if (dot == 0) return true
    val cell = keys.release(dot)
    if (cell != 0) {
      bufferAndConnection()?.let { (buffer, conn) -> append(buffer, conn, cell) }
    }
    return true
  }

  private fun finishBeforeKey() {
    if (buffer == null && keys.pending == 0) return
    finish()
  }

  private fun append(buffer: EditBuffer, conn: ImeConnection, dots: Int) {
    mark()
    buffer.appendBraille(conn, cell(dots))
  }

  private fun cell(dots: Int) = BrailleCharacter(BrailleKeys.dotNumbers(dots))

  /** Lets SandFly leave out the text changes of the edits that follow, which the buffer says. */
  private fun mark() {
    if (echoesCharacters()) SandFlyKeyboardHost.markBrailleEdit()
  }

  private fun echoesCharacters(): Boolean =
    KeyboardEchoSettings.echoesCharacters(
      KeyboardEchoSettings.read(prefs, context.resources, TypingInput.BRAILLE_KEYBOARD)
    )

  private fun imeConnection(): ImeConnection? {
    val conn = connection() ?: return null
    val info = editorInfo() ?: return null
    return ImeConnection(
      conn,
      info,
      if (echoesCharacters()) ImeConnection.AnnounceType.NORMAL
      else ImeConnection.AnnounceType.SILENCE,
    )
  }

  /** The edit buffer of the braille table and contracted setting in use, and the connection. */
  private fun bufferAndConnection(): Pair<EditBuffer, ImeConnection>? {
    val conn = imeConnection() ?: return null
    val key = bufferKey(context)
    if (buffer == null || key != bufferKey) {
      buffer?.commit(conn)
      buffer =
        try {
          createBuffer(context)
        } catch (e: RuntimeException) {
          LogUtils.e(TAG, "No braille edit buffer: %s", e)
          null
        }
      bufferKey = key
    }
    val buffer = buffer ?: return null
    return buffer to conn
  }

  /** Speaks through SandFly, as the braille keyboard's speech does. */
  private object HostSpeaker : SandFlySpeaker {
    override fun speak(text: CharSequence, delayMs: Int, speakOptions: SpeakOptions) {
      SandFlyKeyboardHost.speak(text, delayMs, speakOptions)
    }
  }

  companion object {
    private const val TAG = "SandFlyKeyboardBraille"

    const val PRESSES_TOGETHER = "together"
    const val PRESSES_ONE_AT_A_TIME = "one_at_a_time"

    private const val MODIFIERS =
      KeyEvent.META_SHIFT_MASK or
        KeyEvent.META_ALT_MASK or
        KeyEvent.META_CTRL_MASK or
        KeyEvent.META_META_MASK or
        KeyEvent.META_SYM_ON or
        KeyEvent.META_FUNCTION_ON

    fun isOn(context: Context, prefs: SharedPreferences): Boolean =
      prefs.getBoolean(
        context.getString(R.string.pref_sandfly_keyboard_braille_input_key),
        context.resources.getBoolean(R.bool.pref_sandfly_keyboard_braille_input_default),
      )

    fun oneAtATime(context: Context, prefs: SharedPreferences): Boolean =
      prefs.getString(
        context.getString(R.string.pref_sandfly_keyboard_braille_presses_key),
        context.getString(R.string.pref_sandfly_keyboard_braille_presses_default),
      ) == PRESSES_ONE_AT_A_TIME

    /** Whether a field of [inputType] takes braille: text fields, not number or date fields. */
    fun takesBraille(inputType: Int): Boolean =
      inputType and InputType.TYPE_MASK_CLASS == InputType.TYPE_CLASS_TEXT

    /** What the edit buffer depends on: the braille table and contracted braille. */
    private fun bufferKey(context: Context): String {
      val code = BrailleUserPreferences.readCurrentActiveInputCodeAndCorrect(context)
      val contracted =
        BrailleUserPreferences.readContractedMode(context) && code.isSupportsContracted(context)
      return code.name + "/" + contracted
    }

    private fun defaultBuffer(context: Context): EditBuffer? {
      val code = BrailleUserPreferences.readCurrentActiveInputCodeAndCorrect(context)
      val contracted =
        BrailleUserPreferences.readContractedMode(context) && code.isSupportsContracted(context)
      return BrailleLanguages.createEditBuffer(
        context,
        HostSpeaker,
        code,
        BrailleUserPreferences.readTranslatorFactory(context),
        contracted,
      )
    }
  }
}
