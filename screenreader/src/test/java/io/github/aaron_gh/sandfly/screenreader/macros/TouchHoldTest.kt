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

package io.github.aaron_gh.sandfly.screenreader.macros

import android.view.Display
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TouchHoldTest {
  private val home = "com.sec.android.app.launcher"
  private val isHome: (CharSequence?) -> Boolean = { it?.toString() == home }

  @Test
  fun touchAndHoldTouchesItemsOfTheHomeApp() {
    assertTrue(TouchHold.touchesFor(home, Display.DEFAULT_DISPLAY, isHome))
  }

  @Test
  fun touchAndHoldLongClicksItemsOfOtherAppsOrDisplays() {
    assertFalse(TouchHold.touchesFor("com.whatsapp", Display.DEFAULT_DISPLAY, isHome))
    assertFalse(TouchHold.touchesFor(null, Display.DEFAULT_DISPLAY, isHome))
    assertFalse(TouchHold.touchesFor(home, 2, isHome))
  }

  @Test
  fun touchIsHeldPastTheLongPressTime() {
    assertEquals(400L + TouchHold.LONG_PRESS_MARGIN_MS, TouchHold.longPressHoldMs(400L))
    assertEquals(1500L + TouchHold.LONG_PRESS_MARGIN_MS, TouchHold.longPressHoldMs(1500L))
    assertEquals(10_000L, TouchHold.longPressHoldMs(60_000L))
  }
}
