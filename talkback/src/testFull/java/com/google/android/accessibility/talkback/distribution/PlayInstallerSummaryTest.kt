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

package com.google.android.accessibility.talkback.distribution

import com.google.android.accessibility.talkback.R
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayInstallerSummaryTest {
  @Test
  fun off_describesTheSwitch() {
    assertEquals(
      R.string.summary_pref_play_installer,
      Distribution.playInstallerSummary(wanted = false, isPlay = false) { true },
    )
  }

  @Test
  fun onAndRecorded_describesTheSwitch() {
    assertEquals(
      R.string.summary_pref_play_installer,
      Distribution.playInstallerSummary(wanted = true, isPlay = true) { true },
    )
  }

  @Test
  fun onBeforeTheReinstall_waitsForShizuku() {
    assertEquals(
      R.string.summary_pref_play_installer_pending,
      Distribution.playInstallerSummary(wanted = true, isPlay = false) { false },
    )
  }

  @Test
  fun onAfterAReinstallThatAndroidDidNotRecord_saysSo() {
    assertEquals(
      R.string.summary_pref_play_installer_not_recorded,
      Distribution.playInstallerSummary(wanted = true, isPlay = false) { true },
    )
  }
}
