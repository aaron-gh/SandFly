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

package io.github.aaron_gh.sandfly.screenreader

import android.os.SystemClock
import io.github.aaron_gh.sandfly.utils.monitor.RecentUserInput

/**
 * A recording that an app started while a touch was passed to it, such as a voice message recorded
 * while the record button is held with a double tap and hold (reports 746 and 748). While it lasts,
 * speech counts as answering the user only after input that follows the hold: the touch that holds
 * the button and its lift, which locks the recording in WhatsApp, don't count. What the app shows,
 * names and scrolls when the recording starts or locks is then not spoken into the recording.
 */
internal class HeldRecording {
  private var held = false
  private var holdDown = false
  // Input up to this uptime is the hold's own.
  private var holdInputUntilMs = 0L

  /** A recording has started; [touchPassedToApp] is whether a touch is passed to an app now. */
  fun onRecordingStarted(touchPassedToApp: Boolean) {
    held = touchPassedToApp
    holdDown = touchPassedToApp
    holdInputUntilMs = SystemClock.uptimeMillis()
  }

  /** A touch has ended, after [RecentUserInput.mark] for it. The first one ends the hold. */
  fun onTouchInteractionEnded() {
    if (held && holdDown) {
      holdDown = false
      holdInputUntilMs = SystemClock.uptimeMillis()
    }
  }

  fun onRecordingStopped() {
    held = false
    holdDown = false
  }

  /** Whether a held recording goes on and the touch that started it is still down. */
  fun isHoldDown(): Boolean = held && holdDown

  /** Whether a held recording goes on and the user has done nothing since the hold. */
  fun isQuiet(): Boolean = held && !RecentUserInput.isRecentAfter(holdInputUntilMs)
}
