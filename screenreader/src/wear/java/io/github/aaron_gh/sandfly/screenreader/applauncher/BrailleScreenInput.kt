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
package io.github.aaron_gh.sandfly.screenreader.applauncher

import android.accessibilityservice.AccessibilityService
import io.github.aaron_gh.sandfly.screenreader.ActorState
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.output.SpeechController

/** Watches have no braille keyboard, so braille typed on the screen isn't available. */
@Suppress("UNUSED_PARAMETER")
class BrailleScreenInput(
  private val service: AccessibilityService,
  private val pipeline: Pipeline.FeedbackReturner,
  actorState: ActorState,
  host: BrailleScreenInputHost,
) {
  val isShowing: Boolean
    get() = false

  fun showCommands() {
    notAvailable()
  }

  fun showApps() {
    notAvailable()
  }

  fun showCommandLine() {
    notAvailable()
  }

  fun recordCell(onCell: (String?) -> Unit): Boolean = false

  fun find(forward: Boolean, wrap: Boolean, newText: Boolean) {
    notAvailable()
  }

  fun switchToBrailleKeyboard(): Boolean = false

  fun onBrailleKeyboardShown() {}

  fun onBrailleKeyboardHidden() {}

  fun onWindowsChanged() {}

  fun shutdown() {}

  private fun notAvailable() {
    pipeline.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.speech(
        service.getString(R.string.braille_app_not_available),
        AppNameSearch.speakOptions(SpeechController.QUEUE_MODE_INTERRUPT),
      ),
    )
  }
}
