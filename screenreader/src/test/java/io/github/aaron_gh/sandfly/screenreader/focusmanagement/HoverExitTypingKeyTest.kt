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

package io.github.aaron_gh.sandfly.screenreader.focusmanagement

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForTapAndTouchExploration.isLatinImeKeyClass
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.FocusProcessorForTapAndTouchExploration.typesOnHoverExit
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Keys of keyboards forked from LatinIME before 2019 type themselves when touch exploration's hover
 * exits; keys that LatinIME marks as text entry keys type only on a click.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class HoverExitTypingKeyTest {
  private fun key(className: String?, textEntryKey: Boolean): AccessibilityNodeInfoCompat =
    AccessibilityNodeInfoCompat.obtain().apply {
      this.className = className
      isTextEntryKey = textEntryKey
    }

  @Test
  fun latinImeKeyClasses() {
    assertTrue(isLatinImeKeyClass("helium314.keyboard.keyboard.Key"))
    assertTrue(isLatinImeKeyClass("helium314.keyboard.keyboard.Key\$Spacer"))
    assertTrue(isLatinImeKeyClass("com.android.inputmethod.keyboard.Key"))
    assertTrue(isLatinImeKeyClass("org.dslul.openboard.inputmethod.keyboard.Key"))
  }

  @Test
  fun otherClassesAreNotLatinImeKeys() {
    assertFalse(isLatinImeKeyClass(null))
    assertFalse(isLatinImeKeyClass("android.widget.Button"))
    assertFalse(isLatinImeKeyClass("android.view.View"))
    assertFalse(isLatinImeKeyClass("android.inputmethodservice.Keyboard\$Key"))
    assertFalse(isLatinImeKeyClass("com.example.keyboard.KeyView"))
    assertFalse(isLatinImeKeyClass("Key"))
  }

  @Test
  fun unmarkedLatinImeKeys_typeOnHoverExit() {
    // HeliBoard and OpenBoard.
    assertTrue(typesOnHoverExit(key("helium314.keyboard.keyboard.Key", textEntryKey = false)))
    assertTrue(
      typesOnHoverExit(key("org.dslul.openboard.inputmethod.keyboard.Key", textEntryKey = false))
    )
  }

  @Test
  fun textEntryLatinImeKeys_typeOnlyOnClick() {
    // The AOSP and GrapheneOS keyboards.
    assertFalse(typesOnHoverExit(key("com.android.inputmethod.keyboard.Key", textEntryKey = true)))
  }

  @Test
  fun otherKeys_doNotTypeOnHoverExit() {
    assertFalse(typesOnHoverExit(null))
    assertFalse(typesOnHoverExit(key("android.widget.Button", textEntryKey = false)))
    assertFalse(
      typesOnHoverExit(key("android.inputmethodservice.Keyboard\$Key", textEntryKey = true))
    )
  }
}
