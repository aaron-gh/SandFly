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

package io.github.aaron_gh.sandfly.screenreader.scripting

import android.view.accessibility.AccessibilityWindowInfo
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Checks which window gives scripts the app in front. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScriptActivationFrontWindowTest {

  private fun window(
    id: Int,
    type: Int,
    active: Boolean = false,
    focused: Boolean = false,
  ): AccessibilityWindowInfo =
    AccessibilityWindowInfo().also {
      shadowOf(it).apply {
        setId(id)
        setType(type)
        setActive(active)
        setFocused(focused)
      }
    }

  @Test
  fun activeAppWindowIsInFront() {
    val app = window(1, AccessibilityWindowInfo.TYPE_APPLICATION, active = true, focused = true)
    val keyboard = window(2, AccessibilityWindowInfo.TYPE_INPUT_METHOD)

    assertSame(app, ScriptActivation.frontWindow(listOf(keyboard, app)))
  }

  @Test
  fun touchedKeyboardLeavesTheAppWithInputFocusInFront() {
    // Android makes the touched keyboard the active window until the finger lifts.
    val keyboard = window(2, AccessibilityWindowInfo.TYPE_INPUT_METHOD, active = true)
    val app = window(1, AccessibilityWindowInfo.TYPE_APPLICATION, focused = true)

    assertSame(app, ScriptActivation.frontWindow(listOf(keyboard, app)))
  }

  @Test
  fun touchedKeyboardWithoutInputFocusLeavesTheTopAppWindowInFront() {
    val keyboard = window(2, AccessibilityWindowInfo.TYPE_INPUT_METHOD, active = true)
    val app = window(1, AccessibilityWindowInfo.TYPE_APPLICATION)

    assertSame(app, ScriptActivation.frontWindow(listOf(keyboard, app)))
  }

  @Test
  fun activeSystemWindowStaysInFront() {
    val shade = window(3, AccessibilityWindowInfo.TYPE_SYSTEM, active = true)
    val app = window(1, AccessibilityWindowInfo.TYPE_APPLICATION, focused = true)

    assertSame(shade, ScriptActivation.frontWindow(listOf(shade, app)))
  }

  @Test
  fun activeOverlayLeavesTheAppInFront() {
    val overlay = window(4, AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY, active = true)
    val app = window(1, AccessibilityWindowInfo.TYPE_APPLICATION, focused = true)

    assertSame(app, ScriptActivation.frontWindow(listOf(overlay, app)))
  }

  @Test
  fun onlyKeyboardGivesNoWindow() {
    val keyboard = window(2, AccessibilityWindowInfo.TYPE_INPUT_METHOD, active = true)

    assertNull(ScriptActivation.frontWindow(listOf(keyboard)))
  }
}
