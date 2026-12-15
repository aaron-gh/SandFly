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

import android.view.accessibility.AccessibilityEvent
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A swipe for a scroll command whose scroll action the home app reported as failed is dropped
 * when the home app reports that its page moved (report 1044: One UI Home went from page 1 to 3).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class HomeScreenSwipeTest {
  @Test
  fun scrollsAndAnnouncementsShowThatTheHomeScreenMoved() {
    assertTrue(SidewaysSwipe.movesHomeScreen(AccessibilityEvent.TYPE_VIEW_SCROLLED))
    assertTrue(SidewaysSwipe.movesHomeScreen(AccessibilityEvent.TYPE_ANNOUNCEMENT))
  }

  @Test
  fun otherEventsDoNot() {
    assertFalse(SidewaysSwipe.movesHomeScreen(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED))
    assertFalse(SidewaysSwipe.movesHomeScreen(AccessibilityEvent.TYPE_VIEW_FOCUSED))
    assertFalse(SidewaysSwipe.movesHomeScreen(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED))
  }
}
