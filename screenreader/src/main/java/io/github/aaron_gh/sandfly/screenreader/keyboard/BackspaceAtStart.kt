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

import android.text.TextUtils
import android.view.KeyEvent
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils

/**
 * Decides when Backspace on a physical keyboard has nothing to delete: the text field is empty or
 * the cursor is at the start of the text with nothing selected. A held key plays the sound once,
 * when its repeats reach the start.
 */
class BackspaceAtStart {
  private var playedThisPress = false

  /**
   * Returns whether the Backspace [event], before it goes to the app with [inputFocus] the field
   * it types in, should play the sound for nothing to delete.
   */
  fun onKeyDown(event: KeyEvent, inputFocus: AccessibilityNodeInfoCompat?): Boolean {
    if (event.keyCode != KeyEvent.KEYCODE_DEL || event.isAltPressed || event.isMetaPressed) {
      return false
    }
    return shouldPlay(event.repeatCount, isAtStart(inputFocus))
  }

  @VisibleForTesting
  internal fun shouldPlay(repeatCount: Int, atStart: Boolean): Boolean {
    if (repeatCount == 0) {
      playedThisPress = atStart
      return atStart
    }
    if (!atStart || playedThisPress) {
      return false
    }
    playedThisPress = true
    return true
  }

  companion object {
    /** Whether Backspace in [node] has nothing to delete. */
    @JvmStatic
    fun isAtStart(node: AccessibilityNodeInfoCompat?): Boolean {
      if (node == null || !AccessibilityNodeInfoUtils.isEditField(node)) {
        return false
      }
      return isAtStart(
        node.textSelectionStart,
        node.textSelectionEnd,
        node.isShowingHintText,
        TextUtils.isEmpty(AccessibilityNodeInfoUtils.getText(node)),
        node.isPassword,
      )
    }

    @VisibleForTesting
    internal fun isAtStart(
      selectionStart: Int,
      selectionEnd: Int,
      showingHint: Boolean,
      textEmpty: Boolean,
      password: Boolean,
    ): Boolean {
      if (showingHint) {
        return true
      }
      if (selectionStart >= 0 && selectionEnd >= 0) {
        return selectionStart == 0 && selectionEnd == 0
      }
      // Without a known cursor, only an empty field has nothing to delete. A password field can
      // keep its text from accessibility services.
      return textEmpty && !password
    }
  }
}
