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

package com.google.android.accessibility.talkback.compositor

import com.google.android.accessibility.talkback.feedbackpolicy.AppSpeechFilter.Source
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppSpeechCompositionTest {
  @Test
  fun appSpeech_isCheckedAgainstTheSendingPackageOnly() {
    assertEquals(
      "a.sender",
      Compositor.filteredPackage(Source.APP_SPEECH, "a.sender", "b.node", null),
    )
  }

  @Test
  fun appSpeechWithoutSender_isCheckedAgainstTheSourceNode() {
    assertEquals("b.node", Compositor.filteredPackage(Source.APP_SPEECH, null, "b.node", "c.i"))
    assertEquals("c.i", Compositor.filteredPackage(Source.APP_SPEECH, null, null, "c.i"))
  }

  @Test
  fun focus_isCheckedAgainstTheSourceNodeFirst() {
    assertEquals("b.node", Compositor.filteredPackage(Source.APP_FOCUS, "a.sender", "b.node", null))
    assertEquals("a.sender", Compositor.filteredPackage(Source.USER_FOCUS, "a.sender", null, "c.i"))
    assertNull(Compositor.filteredPackage(Source.TEXT_EDIT, null, null, null))
  }

  @Test
  fun actionsSound_playsAfterSpeechOnlyWhileSpeechIsHeard() {
    assertTrue(Compositor.playsActionsEarconAfterSpeech(1, true, false))
    assertFalse(Compositor.playsActionsEarconAfterSpeech(1, true, true))
    assertFalse(Compositor.playsActionsEarconAfterSpeech(1, false, false))
    assertFalse(Compositor.playsActionsEarconAfterSpeech(-1, true, false))
  }
}
