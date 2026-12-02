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
package com.google.android.accessibility.talkback.keyboard

import android.content.Context
import android.content.SharedPreferences
import android.text.InputType
import android.view.KeyCharacterMap
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.BaseInputConnection
import android.view.inputmethod.EditorInfo
import androidx.core.content.edit
import com.google.android.accessibility.braille.common.ImeConnection
import com.google.android.accessibility.braille.common.TalkBackSpeaker
import com.google.android.accessibility.braille.common.translate.EditBuffer
import com.google.android.accessibility.braille.interfaces.BrailleCharacter
import com.google.android.accessibility.braille.interfaces.BrailleDisplayForBrailleIme.ResultForDisplay.HoldingsInfo
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.utils.SharedPreferencesUtils
import com.google.android.accessibility.utils.output.SpeechController.SpeakOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Braille input of the SandFly keyboard, with an edit buffer that records what it is given. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BrailleTypingTest {
  private lateinit var context: Context
  private lateinit var prefs: SharedPreferences
  private lateinit var typing: BrailleTyping
  private val calls = mutableListOf<String>()
  private val said = mutableListOf<String>()
  private var holdings = false

  /** Records the cells, spaces, deletions and commits it gets. */
  private inner class Buffer : EditBuffer {
    override fun appendBraille(imeConnection: ImeConnection, cell: BrailleCharacter): String {
      calls += "cell $cell"
      holdings = true
      return ""
    }

    override fun appendSpace(imeConnection: ImeConnection) {
      calls += "space"
      holdings = false
    }

    override fun appendNewline(imeConnection: ImeConnection) {
      calls += "newline"
      holdings = false
    }

    override fun deleteCharacterBackward(imeConnection: ImeConnection) {
      calls += "backspace"
    }

    override fun deleteCharacterForward(imeConnection: ImeConnection) {
      calls += "delete"
    }

    override fun deleteWord(imeConnection: ImeConnection) {}

    override fun commit(imeConnection: ImeConnection) {
      calls += "commit"
      holdings = false
    }

    override fun moveCursorForward(imeConnection: ImeConnection) = false

    override fun moveCursorBackward(imeConnection: ImeConnection) = false

    override fun moveTextFieldCursor(imeConnection: ImeConnection, index: Int) = false

    override fun getHoldingsInfo(imeConnection: ImeConnection): HoldingsInfo =
      throw UnsupportedOperationException()

    override fun hasHoldings(imeConnection: ImeConnection) = holdings
  }

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    prefs = SharedPreferencesUtils.getSharedPreferences(context)
    prefs.edit {
      putBoolean(context.getString(R.string.pref_sandfly_keyboard_braille_input_key), true)
    }
    val connection = BaseInputConnection(View(context), true)
    val info = EditorInfo().apply {
      inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
    }
    val speaker =
      object : TalkBackSpeaker {
        override fun speak(text: CharSequence, delayMs: Int, speakOptions: SpeakOptions) {
          said += text.toString()
        }
      }
    typing = BrailleTyping(context, prefs, { connection }, { info }, { Buffer() }, speaker)
    typing.onStartInput(info)
  }

  private fun event(keyCode: Int, repeat: Int = 0, metaState: Int = 0) =
    KeyEvent(0, 0, KeyEvent.ACTION_DOWN, keyCode, repeat, metaState, KeyCharacterMap.VIRTUAL_KEYBOARD, 0)

  private fun down(keyCode: Int, repeat: Int = 0, metaState: Int = 0) =
    typing.onKeyDown(keyCode, event(keyCode, repeat, metaState))

  private fun press(vararg keyCodes: Int) {
    for (keyCode in keyCodes) assertTrue(down(keyCode))
    for (keyCode in keyCodes) assertTrue(typing.onKeyUp(keyCode))
  }

  @Test
  fun keysPressedTogetherTypeACell() {
    // F and D: dots 1 and 2, b.
    press(KeyEvent.KEYCODE_F, KeyEvent.KEYCODE_D)
    assertTrue(down(KeyEvent.KEYCODE_SPACE))
    assertEquals(listOf("cell 12", "space"), calls)
  }

  @Test
  fun heldKeyRepeatsTypeNothingMore() {
    assertTrue(down(KeyEvent.KEYCODE_F))
    assertTrue(down(KeyEvent.KEYCODE_F, repeat = 1))
    assertTrue(typing.onKeyUp(KeyEvent.KEYCODE_F))
    assertEquals(listOf("cell 1"), calls)
  }

  @Test
  fun oneKeyAtATimeWithTheLeftHand() {
    prefs.edit {
      putString(context.getString(R.string.pref_sandfly_keyboard_braille_presses_key), "one_at_a_time")
      putString(context.getString(R.string.pref_sandfly_keyboard_braille_keys_key), "left_hand")
    }
    // Q then A: dots 1 and 4, c. Space types the cell; a second Space types a space.
    press(KeyEvent.KEYCODE_Q)
    press(KeyEvent.KEYCODE_A)
    assertEquals(listOf("dot 1", "dots 1 4"), said)
    assertTrue(calls.isEmpty())
    assertTrue(down(KeyEvent.KEYCODE_SPACE))
    assertTrue(down(KeyEvent.KEYCODE_SPACE))
    assertEquals(listOf("cell 14", "space"), calls)
    // F isn't a braille key of the left hand: it goes to the app.
    assertFalse(down(KeyEvent.KEYCODE_F))
  }

  @Test
  fun backspaceClearsTheCellBeingBuiltThenDeletes() {
    prefs.edit {
      putString(context.getString(R.string.pref_sandfly_keyboard_braille_presses_key), "one_at_a_time")
    }
    press(KeyEvent.KEYCODE_F)
    assertTrue(down(KeyEvent.KEYCODE_DEL))
    assertEquals("No dots", said.last())
    assertTrue(down(KeyEvent.KEYCODE_DEL))
    assertEquals(listOf("backspace"), calls)
  }

  @Test
  fun enterInsertsANewlineThroughTheEditBuffer() {
    press(KeyEvent.KEYCODE_F)
    assertTrue(down(KeyEvent.KEYCODE_ENTER))
    assertTrue(down(KeyEvent.KEYCODE_NUMPAD_ENTER))
    assertEquals(listOf("cell 1", "newline", "newline"), calls)
  }

  @Test
  fun enterBypassesMessageSendingWhileBrailleInputIsActive() {
    prefs.edit { putBoolean(context.getString(R.string.pref_enter_sends_messages_key), true) }
    val previousKeyboard = SandFlyKeyboardHost.keyboard
    SandFlyKeyboardHost.keyboard =
      object : SandFlyKeyboardHost.Keyboard {
        override val isEditing = true
        override val isChoosing = false
        override val isEditingModeOn = true
        override fun openChooser(kind: CharacterChooser.Kind) = false
        override fun toggleEditingMode() = false
        override fun isBrailleInputActive() = true
      }
    try {
      val messageKeys = MessageEnterKeys(context)
      for (key in listOf(KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER)) {
        assertFalse(
          messageKeys.onKeyEvent(
            event(key),
            { error("Enter looked for a Send target") },
            { error("Enter entered the message-sending path") },
          )
        )
      }
    } finally {
      SandFlyKeyboardHost.keyboard = previousKeyboard
    }
  }

  @Test
  fun otherKeysFinishTheWordAndGoToTheApp() {
    press(KeyEvent.KEYCODE_F)
    assertFalse(down(KeyEvent.KEYCODE_PERIOD))
    assertEquals(listOf("cell 1", "commit"), calls)
    // Keys with a modifier go to the app.
    assertFalse(down(KeyEvent.KEYCODE_F, metaState = KeyEvent.META_CTRL_ON or KeyEvent.META_CTRL_LEFT_ON))
  }

  @Test
  fun offAndInNumberFieldsKeysType() {
    typing.onStartInput(EditorInfo().apply { inputType = InputType.TYPE_CLASS_NUMBER })
    assertFalse(down(KeyEvent.KEYCODE_F))
    typing.onStartInput(EditorInfo().apply { inputType = InputType.TYPE_CLASS_TEXT })
    prefs.edit { putBoolean(context.getString(R.string.pref_sandfly_keyboard_braille_input_key), false) }
    assertFalse(down(KeyEvent.KEYCODE_F))
    assertTrue(calls.isEmpty())
  }
}
