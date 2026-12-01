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

package com.google.android.accessibility.talkback.focusmanagement

import com.google.android.accessibility.talkback.focusmanagement.FocusProcessorForTapAndTouchExploration.typesOnHoverExit
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Keys of keyboards built on LatinIME type themselves when touch exploration's hover exits. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class HoverExitTypingKeyTest {
  @Test
  fun latinImeKeyboardKeysTypeOnHoverExit() {
    assertTrue(typesOnHoverExit("helium314.keyboard.keyboard.Key"))
    assertTrue(typesOnHoverExit("helium314.keyboard.keyboard.Key\$Spacer"))
    assertTrue(typesOnHoverExit("com.android.inputmethod.keyboard.Key"))
    assertTrue(typesOnHoverExit("org.dslul.openboard.inputmethod.keyboard.Key"))
    assertTrue(typesOnHoverExit("org.futo.inputmethod.keyboard.Key"))
    assertTrue(typesOnHoverExit("rkr.simplekeyboard.inputmethod.keyboard.Key"))
  }

  @Test
  fun otherKeysDoNot() {
    assertFalse(typesOnHoverExit(null))
    assertFalse(typesOnHoverExit("android.widget.Button"))
    assertFalse(typesOnHoverExit("android.view.View"))
    assertFalse(typesOnHoverExit("android.inputmethodservice.Keyboard\$Key"))
    assertFalse(typesOnHoverExit("com.example.keyboard.KeyView"))
    assertFalse(typesOnHoverExit("Key"))
  }
}
