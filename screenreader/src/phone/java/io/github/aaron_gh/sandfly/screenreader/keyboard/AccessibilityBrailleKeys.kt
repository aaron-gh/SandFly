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
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.input.AccessibilityTextInput

/**
 * Braille input from the braille keys of a physical keyboard ([BrailleTyping]) in fields edited
 * with any keyboard, through SandFly's own input connection (Android 13+). With the SandFly
 * keyboard in use, the keyboard types them itself.
 */
object AccessibilityBrailleKeys : AccessibilityTextInput.Listener {
  private var typing: BrailleTyping? = null

  /** Starts following the fields that take input, as SandFly starts. */
  @JvmStatic
  fun start(context: Context) {
    if (!AccessibilityTextInput.isSupported()) return
    val appContext = context.applicationContext
    typing =
      BrailleTyping(
        appContext,
        SharedPreferencesUtils.getSharedPreferences(appContext),
        { AccessibilityTextInput.inputConnection() },
        { AccessibilityTextInput.editorInfo() },
      )
    AccessibilityTextInput.addListener(this)
    AccessibilityTextInput.editorInfo()?.let { typing?.onStartInput(it) }
  }

  @JvmStatic
  fun stop() {
    AccessibilityTextInput.removeListener(this)
    typing = null
  }

  /** Handles a key of a physical keyboard; returns whether braille input took it. */
  @JvmStatic
  fun onKeyEvent(event: KeyEvent): Boolean {
    val typing = typing ?: return false
    // The SandFly keyboard types braille keys itself.
    if (SandFlyKeyboardHost.isEditing() != null) return false
    return when (event.action) {
      KeyEvent.ACTION_DOWN ->
        AccessibilityTextInput.isEditing() && typing.onKeyDown(event.keyCode, event)
      KeyEvent.ACTION_UP -> typing.onKeyUp(event.keyCode)
      else -> false
    }
  }

  override fun onStartInput(editorInfo: EditorInfo, restarting: Boolean) {
    typing?.onStartInput(editorInfo)
  }

  override fun onFinishInput() {
    typing?.onFinishInput()
  }

  override fun onUpdateSelection(
    oldSelStart: Int,
    oldSelEnd: Int,
    newSelStart: Int,
    newSelEnd: Int,
  ) {
    typing?.onUpdateSelection(
      newSelStart,
      newSelEnd,
      AccessibilityTextInput.composingStart(),
      AccessibilityTextInput.composingEnd(),
    )
  }
}
