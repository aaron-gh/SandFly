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

import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * Notes for problem reports on typing from the popup of alternative characters of Gboard 18.8 and
 * later, which Gboard types itself when touch exploration's hover ends: SandFly's long press of the
 * key, the end of the touch, and each text change that follows, received and kept for keyboard
 * echo. A text change received but not kept was dropped by the text event filter; none received
 * means the app or Gboard sent none. Also, for any Gboard version, each announcement Gboard makes
 * during a touch, such as when its popup opens, with Gboard's version, the typing method and whether
 * SandFly explores the keyboard itself, and whether SandFly found the popup when it does. Notes name
 * no texts, only classes, places and counts. (#609, #647, #793)
 */
object GboardPopupNotes {
  private const val TAG = "GboardPopupNotes"

  /** How long after the touch ends text changes are noted. */
  @VisibleForTesting const val TEXT_CHANGE_WINDOW_MS = 3000L

  @Volatile private var touchEndTime = -1L

  /** SandFly has long-pressed a key of a Gboard that runs its popup from touch exploration. */
  @JvmStatic
  fun onLongPress(key: AccessibilityNodeInfoCompat?) {
    note("Long press of a Gboard key, class ${key?.className}")
  }

  /** The touch that long-pressed a Gboard key has ended on [lastItem]. */
  @JvmStatic
  fun onTouchEnd(lastItem: AccessibilityNodeInfoCompat?) {
    touchEndTime = SystemClock.uptimeMillis()
    note(
      "Touch ended after the long press, last item class ${lastItem?.className}, " +
        "package ${lastItem?.packageName}"
    )
  }

  /**
   * Gboard [version] made an announcement during a touch, with typing method
   * [typingMethod]. [exploredBySandFly] is whether SandFly explores the touch on the keyboard itself
   * rather than Android's touch exploration, and [popupFound] whether it found the popup.
   */
  @JvmStatic
  fun onAnnouncementDuringTouch(
    version: String?,
    typingMethod: Int,
    exploredBySandFly: Boolean,
    popupFound: Boolean,
  ) {
    note(
      "Gboard $version announcement during a touch: typing method $typingMethod, keyboard " +
        "explored by ${if (exploredBySandFly) "SandFly" else "Android"}, popup found " +
        (if (popupFound) "yes" else "no")
    )
  }

  /**
   * SandFly, exploring a touch on Gboard itself, found the popup from [source], Gboard's pane event
   * or hover.
   */
  @JvmStatic
  fun onPopupFound(source: String) {
    note("Popup found from Gboard's $source")
  }

  /**
   * SandFly found no popup from Gboard's hover on an item with [ancestors], their classes, places
   * and numbers of children.
   */
  @JvmStatic
  fun onNoPopupFound(ancestors: String) {
    note("No popup found from Gboard's hover: $ancestors")
  }

  /** The touch that SandFly explored on Gboard went on to Android's touch exploration. */
  @JvmStatic
  fun onKeyboardLeft() {
    note("Touch left Gboard's window after a long press: explored by Android")
  }

  /** Notes a text change [event] that SandFly received. */
  @JvmStatic
  fun onEventReceived(event: AccessibilityEvent) {
    if (event.eventType != AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) return
    val after = msAfterTouchEnd(event.eventTime) ?: return
    note(
      "Text change received $after ms after the touch ended: added ${event.addedCount}, " +
        "removed ${event.removedCount}, class ${event.className}"
    )
  }

  /** Notes a text change [event] that the text event filter kept for keyboard echo. */
  @JvmStatic
  fun onTextEventKept(event: AccessibilityEvent) {
    if (event.eventType != AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) return
    val after = msAfterTouchEnd(event.eventTime) ?: return
    note("Text change kept for keyboard echo, $after ms after the touch ended")
  }

  @VisibleForTesting
  internal fun msAfterTouchEnd(eventTime: Long, end: Long = touchEndTime): Long? {
    if (end < 0) return null
    val after = eventTime - end
    return if (after in -TEXT_CHANGE_WINDOW_MS..TEXT_CHANGE_WINDOW_MS) after else null
  }

  private fun note(text: String) {
    LogUtils.i(TAG, "%s", text)
    ReportNotes.gboardPopup.add(text)
  }
}
