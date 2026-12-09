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

package io.github.aaron_gh.sandfly.screenreader.soundthemes

import android.app.Dialog
import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.AccessibilityEventListener
import io.github.aaron_gh.sandfly.utils.ClassLoadingCache
import io.github.aaron_gh.sandfly.utils.Performance.EventId

/**
 * Plays the [EventSounds] of typing, and of dialogs and pop-ups opening and pop-ups closing, from
 * the events of apps. Each event returns at once while its sounds have no file.
 *
 * Typing sounds play for every keyboard, on-screen or not, but the braille keyboard, which has
 * typing sounds of its own. A dialog or pop-up is told by the class the app names in its window
 * state event, such as android.app.AlertDialog or android.widget.PopupWindow\$PopupDecorView; a
 * pop-up has closed when its window goes. The window of an on-screen keyboard is a Dialog
 * subclass, but plays Keyboard opened, not Dialog opened.
 */
class EventSoundsMonitor(private val context: Context) : AccessibilityEventListener {
  /** The window of the last dialog that played its sound, and when, so that it plays once. */
  private var dialogWindow = NO_WINDOW
  private var dialogAt = 0L

  /** The window of the pop-up that played its sound, until it closes, and when it opened. */
  private var popupWindow = NO_WINDOW
  private var popupAt = 0L

  override fun getEventTypes(): Int =
    AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED or
      AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
      AccessibilityEvent.TYPE_WINDOWS_CHANGED

  override fun onAccessibilityEvent(event: AccessibilityEvent, eventId: EventId?) {
    when (event.eventType) {
      AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED -> onTextChanged(event)
      AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> onWindowStateChanged(event)
      AccessibilityEvent.TYPE_WINDOWS_CHANGED -> onWindowsChanged(event)
    }
  }

  private fun onTextChanged(event: AccessibilityEvent) {
    if (!EventSounds.anySet(*EventSounds.TYPING_IDS)) return
    // SandFly's own edit, such as Cut, played its own sound.
    if (EventSounds.takeEdit(SystemClock.uptimeMillis())) return
    if (brailleKeyboardCurrent()) return
    val sound =
      EventSounds.typingSound(
        event.beforeText,
        event.text.firstOrNull(),
        event.fromIndex,
        event.removedCount,
        event.addedCount,
        event.isPassword,
      )
    if (sound != 0) EventSounds.play(sound)
  }

  private fun onWindowStateChanged(event: AccessibilityEvent) {
    // A change inside a window, such as its title, isn't a new window.
    if (event.contentChangeTypes != AccessibilityEvent.CONTENT_CHANGE_TYPE_UNDEFINED) return
    val dialog = EventSounds.isSet(R.id.dialog_opened)
    val popup = EventSounds.isSet(R.id.popup_opened) || EventSounds.isSet(R.id.popup_closed)
    if (!dialog && !popup) return
    val className = event.className?.toString() ?: return
    val window = event.windowId
    val now = SystemClock.uptimeMillis()
    when (kindOf(className)) {
      Kind.POPUP -> {
        if (!popup || isRepeat(window, popupWindow, popupAt, now)) return
        popupWindow = window
        popupAt = now
        EventSounds.play(R.id.popup_opened)
      }
      Kind.DIALOG -> {
        if (!dialog || isRepeat(window, dialogWindow, dialogAt, now)) return
        dialogWindow = window
        dialogAt = now
        EventSounds.play(R.id.dialog_opened)
      }
      Kind.OTHER -> {}
    }
  }

  private fun onWindowsChanged(event: AccessibilityEvent) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
    if (event.windowChanges and AccessibilityEvent.WINDOWS_CHANGE_REMOVED == 0) return
    val window = event.windowId
    if (window == NO_WINDOW) return
    if (window == dialogWindow) dialogWindow = NO_WINDOW
    if (window == popupWindow) {
      popupWindow = NO_WINDOW
      EventSounds.play(R.id.popup_closed)
    }
  }

  /**
   * Whether a window state event of [window] is the window that already played its sound: the
   * same window as [last], which played at [at], and not a new pop-up or dialog in a window that
   * stays, such as a launcher's.
   */
  private fun isRepeat(window: Int, last: Int, at: Long, now: Long): Boolean =
    window != NO_WINDOW && window == last && now - at < SAME_WINDOW_MS

  /** Whether the braille keyboard, which plays typing sounds of its own, is the keyboard in use. */
  private fun brailleKeyboardCurrent(): Boolean {
    val ime =
      Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        ?: return false
    return ime.startsWith("${context.packageName}/") && ime.endsWith(BRAILLE_IME_CLASS)
  }

  @VisibleForTesting
  internal enum class Kind {
    DIALOG,
    POPUP,
    OTHER,
  }

  internal companion object {
    private const val NO_WINDOW = -1
    // A window state event of a window that played its sound this recently is the same window.
    private const val SAME_WINDOW_MS = 1_000L
    private const val BRAILLE_IME_CLASS = ".brailleime.BrailleIme"
    // The window of every on-screen keyboard, a subclass of Dialog.
    private const val IME_WINDOW_CLASS = "android.inputmethodservice.SoftInputWindow"

    /**
     * Whether the window of a window state event, by the class the app names, is a pop-up, such as
     * a pop-up menu, a drop-down list or the options of an app on the home screen, or a dialog.
     */
    @VisibleForTesting
    internal fun kindOf(className: String): Kind =
      when {
        className.contains("Popup") -> Kind.POPUP
        className == IME_WINDOW_CLASS -> Kind.OTHER
        className.endsWith("Dialog") ||
          ClassLoadingCache.checkInstanceOf(className, Dialog::class.java) -> Kind.DIALOG
        else -> Kind.OTHER
      }
  }
}
