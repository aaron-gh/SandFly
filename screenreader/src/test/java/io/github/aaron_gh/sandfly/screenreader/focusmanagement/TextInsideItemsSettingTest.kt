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

import io.github.aaron_gh.sandfly.screenreader.directtouch.FakeSharedPreferences
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TextInsideItemsSettingTest {
  private val prefs = FakeSharedPreferences()

  @Test
  fun offByDefault() {
    assertEquals(TextInsideItemsSetting.OFF, TextInsideItemsSetting.read(prefs))
    TextInsideItemsSetting.migrate(prefs)
    assertFalse(prefs.contains(TextInsideItemsSetting.KEY))
  }

  @Test
  fun theOldSwitchKeepsItsValue() {
    for ((on, choice) in listOf(true to TextInsideItemsSetting.ALWAYS, false to TextInsideItemsSetting.OFF)) {
      prefs.edit().clear().putBoolean(TextInsideItemsSetting.OLD_SWITCH, on).apply()
      assertEquals(choice, TextInsideItemsSetting.read(prefs))
      TextInsideItemsSetting.migrate(prefs)
      assertEquals(choice, prefs.getString(TextInsideItemsSetting.KEY, null))
    }
  }

  @Test
  fun aChosenValueIsKeptUnlessForced() {
    prefs
      .edit()
      .putBoolean(TextInsideItemsSetting.OLD_SWITCH, true)
      .putString(TextInsideItemsSetting.KEY, TextInsideItemsSetting.NOT_IN_LABEL)
      .apply()
    TextInsideItemsSetting.migrate(prefs)
    assertEquals(TextInsideItemsSetting.NOT_IN_LABEL, TextInsideItemsSetting.read(prefs))
    TextInsideItemsSetting.migrate(prefs, force = true)
    assertEquals(TextInsideItemsSetting.ALWAYS, TextInsideItemsSetting.read(prefs))
  }

  @Test
  fun anUnknownValueReadsAsTheOldSwitch() {
    prefs.edit().putString(TextInsideItemsSetting.KEY, "sometimes").apply()
    assertEquals(TextInsideItemsSetting.OFF, TextInsideItemsSetting.read(prefs))
  }

  @Test
  fun theCommandGoesThroughTheChoices() {
    assertEquals(TextInsideItemsSetting.NOT_IN_LABEL, TextInsideItemsSetting.next(TextInsideItemsSetting.OFF))
    assertEquals(TextInsideItemsSetting.ALWAYS, TextInsideItemsSetting.next(TextInsideItemsSetting.NOT_IN_LABEL))
    assertEquals(TextInsideItemsSetting.OFF, TextInsideItemsSetting.next(TextInsideItemsSetting.ALWAYS))
  }

  @Test
  fun eachChoiceMapsToTheNodeChoice() {
    assertEquals(
      AccessibilityNodeInfoUtils.FOCUS_TEXT_INSIDE_ITEMS_OFF,
      TextInsideItemsSetting.toNodeChoice(TextInsideItemsSetting.OFF),
    )
    assertEquals(
      AccessibilityNodeInfoUtils.FOCUS_TEXT_INSIDE_ITEMS_NOT_IN_LABEL,
      TextInsideItemsSetting.toNodeChoice(TextInsideItemsSetting.NOT_IN_LABEL),
    )
    assertEquals(
      AccessibilityNodeInfoUtils.FOCUS_TEXT_INSIDE_ITEMS_ALWAYS,
      TextInsideItemsSetting.toNodeChoice(TextInsideItemsSetting.ALWAYS),
    )
  }
}
