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

package io.github.aaron_gh.sandfly.screenreader.controlsounds

import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** R1103: a sound for focus on a progress bar, with Control sounds on. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ProgressBarControlSoundTest {
  private fun node(className: String): AccessibilityNodeInfoCompat =
    AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo()).apply { this.className = className }

  @Test
  fun aProgressBarHasTheProgressBarSound() {
    assertEquals(
      R.raw.control_progress_bar,
      ControlSounds.soundForRole(node("android.widget.ProgressBar")),
    )
  }

  @Test
  fun aSeekBarKeepsTheSliderSound() {
    assertEquals(R.raw.control_slider, ControlSounds.soundForRole(node("android.widget.SeekBar")))
  }

  @Test
  fun aWebProgressIndicatorHasTheProgressBarSound() {
    val web =
      node("android.view.View").apply {
        extras.putCharSequence("AccessibilityNodeInfo.chromeRole", "progressIndicator")
      }
    assertEquals(R.raw.control_progress_bar, ControlSounds.soundForRole(web))
  }
}
