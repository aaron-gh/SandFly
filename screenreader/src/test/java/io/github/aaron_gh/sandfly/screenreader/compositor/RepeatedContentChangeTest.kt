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

package io.github.aaron_gh.sandfly.screenreader.compositor

import android.text.SpannableString
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Content changes that say again what the item's last change said. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RepeatedContentChangeTest {
  @Before
  fun clear() {
    WindowContentChangeAnnouncementFilter.invalidateRecordNode()
  }

  @Test
  fun sameTextOfSameItem_repeats() {
    WindowContentChangeAnnouncementFilter.noteChangeSaid("caller", "Alex")
    assertTrue(WindowContentChangeAnnouncementFilter.repeatsLastChange("caller", "Alex"))
    assertTrue(
      WindowContentChangeAnnouncementFilter.repeatsLastChange("caller", SpannableString("Alex"))
    )
  }

  @Test
  fun newText_isSaid() {
    WindowContentChangeAnnouncementFilter.noteChangeSaid("time", "0:05")
    assertFalse(WindowContentChangeAnnouncementFilter.repeatsLastChange("time", "0:06"))
  }

  @Test
  fun sameTextOfAnotherItem_isSaid() {
    WindowContentChangeAnnouncementFilter.noteChangeSaid("first", "Pause")
    assertFalse(WindowContentChangeAnnouncementFilter.repeatsLastChange("second", "Pause"))
  }

  @Test
  fun textSaidBeforeAnother_isSaidAgain() {
    WindowContentChangeAnnouncementFilter.noteChangeSaid("button", "Pause")
    WindowContentChangeAnnouncementFilter.noteChangeSaid("button", "Play")
    assertFalse(WindowContentChangeAnnouncementFilter.repeatsLastChange("button", "Pause"))
  }

  @Test
  fun touch_forgetsLastChange() {
    WindowContentChangeAnnouncementFilter.noteChangeSaid("caller", "Alex")
    WindowContentChangeAnnouncementFilter.invalidateRecordNode()
    assertFalse(WindowContentChangeAnnouncementFilter.repeatsLastChange("caller", "Alex"))
  }

  @Test
  fun nothingSaid_noRepeat() {
    assertFalse(WindowContentChangeAnnouncementFilter.repeatsLastChange("caller", "Alex"))
  }
}
