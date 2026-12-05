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

package io.github.aaron_gh.sandfly.screenreader

import android.view.accessibility.AccessibilityWindowInfo
import io.github.aaron_gh.sandfly.screenreader.FrontAppWindows.SYSTEM_UI
import io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils
import java.util.function.BooleanSupplier
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Checks which windows decide the app in front. */
class FrontAppWindowsTest {

  private val focused = BooleanSupplier { true }
  private val notFocused = BooleanSupplier { false }
  private val notAsked = BooleanSupplier { throw AssertionError("focus asked for") }

  private fun counts(type: Int, packageName: String?, focus: BooleanSupplier = notAsked) =
    FrontAppWindows.countsAsApp(type, packageName, focus)

  @Test
  fun appWindowsCountWithoutAskingForFocus() {
    assertTrue(counts(AccessibilityWindowInfo.TYPE_APPLICATION, "com.example"))
    assertTrue(counts(AccessibilityWindowInfo.TYPE_APPLICATION, null))
  }

  @Test
  fun systemUiApplicationWindowCountsOnlyWithInputFocus() {
    // Such as a magnification window shown after a triple tap.
    assertFalse(counts(AccessibilityWindowInfo.TYPE_APPLICATION, SYSTEM_UI, notFocused))
    assertTrue(counts(AccessibilityWindowInfo.TYPE_APPLICATION, SYSTEM_UI, focused))
  }

  @Test
  fun systemUiOverlaysDoNotCount() {
    assertFalse(counts(AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY, SYSTEM_UI))
    assertFalse(counts(AccessibilityWindowInfo.TYPE_MAGNIFICATION_OVERLAY, SYSTEM_UI))
    assertTrue(counts(AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY, "io.example.service"))
  }

  @Test
  fun systemWindowsDoNotCount() {
    assertFalse(counts(AccessibilityWindowInfo.TYPE_SYSTEM, SYSTEM_UI))
    assertFalse(counts(AccessibilityWindowInfo.TYPE_INPUT_METHOD, "com.example.keyboard"))
    assertFalse(counts(AccessibilityWindowInfo.TYPE_SPLIT_SCREEN_DIVIDER, SYSTEM_UI))
  }

  @Test
  fun unknownWindowCountsUnlessFromSystemUi() {
    assertTrue(counts(AccessibilityWindowInfoUtils.WINDOW_TYPE_NONE, "com.example"))
    assertFalse(counts(AccessibilityWindowInfoUtils.WINDOW_TYPE_NONE, SYSTEM_UI))
  }
}
