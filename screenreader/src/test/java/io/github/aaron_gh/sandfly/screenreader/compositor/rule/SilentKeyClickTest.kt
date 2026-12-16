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

package io.github.aaron_gh.sandfly.screenreader.compositor.rule

import io.github.aaron_gh.sandfly.utils.Role
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SilentKeyClickTest {

  @Test
  fun textEntryAndKeyboardKeys_areKeys() {
    assertTrue(EventTypeViewClickedFeedbackRule.isKey(Role.ROLE_TEXT_ENTRY_KEY, null, false))
    assertTrue(EventTypeViewClickedFeedbackRule.isKey(Role.ROLE_KEYBOARD_KEY, null, false))
  }

  @Test
  fun openSourceKeyboardKeyClass_isKey() {
    assertTrue(
      EventTypeViewClickedFeedbackRule.isKey(Role.ROLE_NONE, "helium314.keyboard.keyboard.Key", false)
    )
  }

  @Test
  fun nodeTypedOnLift_isKey() {
    assertTrue(EventTypeViewClickedFeedbackRule.isKey(Role.ROLE_BUTTON, "android.view.View", true))
  }

  @Test
  fun otherKeyboardButton_isNotKey() {
    assertFalse(
      EventTypeViewClickedFeedbackRule.isKey(Role.ROLE_BUTTON, "android.widget.ImageButton", false)
    )
  }
}
