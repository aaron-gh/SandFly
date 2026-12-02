/*
 * Copyright 2026 Backtalk contributors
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

package com.google.android.accessibility.talkback.compositor

import com.google.android.accessibility.talkback.focusmanagement.action.NavigationAction
import com.google.android.accessibility.talkback.focusmanagement.record.FocusActionInfo
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Which focus moves may be spoken before the app's focus event, by what moved the focus. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EarlyFocusSourceTest {
  private fun info(source: Int, navigation: Boolean = false, muted: Boolean = false) =
    FocusActionInfo.builder()
      .setSourceAction(source)
      .apply {
        if (navigation) {
          setNavigationAction(
            NavigationAction.Builder().setAction(NavigationAction.DIRECTIONAL_NAVIGATION).build()
          )
        }
      }
      .setForceMuteFeedback(muted)
      .build()

  @Test
  fun swipeNavigationIsSpokenEarly() {
    assertTrue(
      EventFilter.isSpokenEarlyBySource(info(FocusActionInfo.LOGICAL_NAVIGATION, navigation = true))
    )
  }

  @Test
  fun logicalNavigationWithoutANavigationActionIsNot() {
    assertFalse(EventFilter.isSpokenEarlyBySource(info(FocusActionInfo.LOGICAL_NAVIGATION)))
  }

  @Test
  fun touchExplorationIsSpokenEarly() {
    assertTrue(EventFilter.isSpokenEarlyBySource(info(FocusActionInfo.TOUCH_EXPLORATION)))
  }

  @Test
  fun mutedTouchExplorationIsNot() {
    assertFalse(
      EventFilter.isSpokenEarlyBySource(info(FocusActionInfo.TOUCH_EXPLORATION, muted = true))
    )
  }

  @Test
  fun otherSourcesAreNot() {
    assertFalse(EventFilter.isSpokenEarlyBySource(info(FocusActionInfo.SCREEN_STATE_CHANGE)))
  }
}
