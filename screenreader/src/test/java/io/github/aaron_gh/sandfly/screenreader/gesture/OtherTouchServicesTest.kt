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

import android.accessibilityservice.AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
import android.accessibilityservice.AccessibilityServiceInfo.FLAG_REQUEST_TOUCH_EXPLORATION_MODE
import io.github.aaron_gh.sandfly.screenreader.gesture.OtherTouchServices.Companion.anyTurnedOff
import io.github.aaron_gh.sandfly.screenreader.gesture.OtherTouchServices.Companion.isOtherTouchService
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OtherTouchServicesTest {
  private val sandFly = "io.github.aaron_gh.sandfly"
  private val talkBack = "com.google.android.marvin.talkback/.TalkBackService"

  @Test
  fun otherServiceExploringByTouch_counts() {
    assertTrue(
      isOtherTouchService(
        talkBack,
        FLAG_REQUEST_TOUCH_EXPLORATION_MODE or FLAG_REPORT_VIEW_IDS,
        sandFly,
      )
    )
  }

  @Test
  fun otherServiceNotExploringByTouch_doesNotCount() {
    assertFalse(isOtherTouchService(talkBack, FLAG_REPORT_VIEW_IDS, sandFly))
  }

  @Test
  fun ownService_doesNotCount() {
    assertFalse(
      isOtherTouchService(
        "$sandFly/com.google.android.marvin.talkback.TalkBackService",
        FLAG_REQUEST_TOUCH_EXPLORATION_MODE,
        sandFly,
      )
    )
  }

  @Test
  fun serviceWithoutId_doesNotCount() {
    assertFalse(isOtherTouchService(null, FLAG_REQUEST_TOUCH_EXPLORATION_MODE, sandFly))
  }

  @Test
  fun serviceLeaving_isTurnedOff() {
    assertTrue(anyTurnedOff(setOf(talkBack), emptySet()))
    assertTrue(anyTurnedOff(setOf(talkBack, "a/.B"), setOf("a/.B")))
  }

  @Test
  fun serviceArrivingOrStaying_isNotTurnedOff() {
    assertFalse(anyTurnedOff(emptySet(), setOf(talkBack)))
    assertFalse(anyTurnedOff(setOf(talkBack), setOf(talkBack, "a/.B")))
    assertFalse(anyTurnedOff(emptySet(), emptySet()))
  }
}
