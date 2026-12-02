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

package com.google.android.accessibility.talkback.braille

import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.accessibility.braille.interfaces.BrailleImeForTalkBack
import com.google.android.accessibility.braille.interfaces.BrailleImeForTalkBack.BrailleTyping

/**
 * Tells the braille keyboard when the number of autocomplete suggestions for its field changes,
 * so that it can announce them. It only looks while the on-screen braille keyboard is shown with
 * the announcement on, a moment after a window opens or closes, or after the text changes and the
 * app updates the screen for it, so a list that the app fills in after a search is counted too.
 */
class FieldSuggestionWatcher(
  private val ime: () -> BrailleImeForTalkBack?,
  private val inputField: () -> AccessibilityNodeInfoCompat?,
) {
  private val handler = Handler(Looper.getMainLooper())
  private var lastCount = UNKNOWN
  private var lastTextChangeMs = NEVER
  private var checkPending = false
  private val countLater = Runnable {
    checkPending = false
    count()
  }

  /** Counts the suggestions shown when the keyboard opens, without announcing them. */
  fun onKeyboardShown() {
    reset()
    schedule()
  }

  fun onKeyboardHidden() {
    reset()
  }

  fun onAccessibilityEvent(event: AccessibilityEvent) {
    val type = event.eventType
    if (
      type != AccessibilityEvent.TYPE_WINDOWS_CHANGED &&
        type != AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED &&
        type != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
    ) {
      return
    }
    val now = SystemClock.uptimeMillis()
    when (type) {
      // Checked first, as apps send these all the time.
      AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED ->
        if (now - lastTextChangeMs > CONTENT_CHANGES_AFTER_TEXT_MS) {
          return
        }
      AccessibilityEvent.TYPE_WINDOWS_CHANGED ->
        if (
          Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
            event.windowChanges and WINDOW_ADDED_OR_REMOVED == 0
        ) {
          return
        }
    }
    if (!isWatching()) {
      return
    }
    if (type == AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) {
      lastTextChangeMs = now
    }
    schedule()
  }

  private fun schedule() {
    if (!checkPending) {
      checkPending = true
      handler.postDelayed(countLater, CHECK_DELAY_MS)
    }
  }

  private fun reset() {
    handler.removeCallbacks(countLater)
    checkPending = false
    lastCount = UNKNOWN
    lastTextChangeMs = NEVER
  }

  private fun isWatching(): Boolean {
    val ime = ime() ?: return false
    return ime.brailleTyping == BrailleTyping.ON_SCREEN && ime.announcesFieldSuggestions()
  }

  private fun count() {
    if (!isWatching()) {
      lastCount = UNKNOWN
      return
    }
    val count = inputField()?.let { FieldSuggestionFinder.find(it)?.total } ?: 0
    val previous = lastCount
    lastCount = count
    if (shouldAnnounce(previous, count)) {
      ime()?.onFieldSuggestionsChanged(count)
    }
  }

  companion object {
    /** The count before the first look since the keyboard opened. */
    const val UNKNOWN = -1

    private const val NEVER = Long.MIN_VALUE / 2

    /** How long after an event to look, so that one look covers a burst of them. */
    private const val CHECK_DELAY_MS = 400L

    /** How long after the text changes the app's updates to the screen are watched. */
    private const val CONTENT_CHANGES_AFTER_TEXT_MS = 2000L

    private const val WINDOW_ADDED_OR_REMOVED =
      AccessibilityEvent.WINDOWS_CHANGE_ADDED or AccessibilityEvent.WINDOWS_CHANGE_REMOVED

    /**
     * Whether to announce [count] suggestions after [previous]: when there are some and their
     * number changed since the last look, but not at the first look after the keyboard opened.
     */
    @JvmStatic
    fun shouldAnnounce(previous: Int, count: Int): Boolean =
      previous != UNKNOWN && count > 0 && count != previous
  }
}
