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

package io.github.aaron_gh.sandfly.screenreader.keyboard

import io.github.aaron_gh.sandfly.screenreader.directtouch.FakeSharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CtrlToAppsTest {
  private val prefs = FakeSharedPreferences()

  @Test
  fun offByDefault() {
    assertFalse(CtrlToApps.isOn(prefs, "io.github.aaron_gh.lindeck"))
    assertFalse(CtrlToApps.isOn(prefs, null))
  }

  @Test
  fun toggleAddsAndRemovesTheApp() {
    assertTrue(CtrlToApps.toggle(prefs, "io.github.aaron_gh.lindeck"))
    assertTrue(CtrlToApps.toggle(prefs, "com.microsoft.rdc.androidx"))
    assertEquals(
      setOf("io.github.aaron_gh.lindeck", "com.microsoft.rdc.androidx"),
      prefs.getStringSet(CtrlToApps.PREF_APPS, null),
    )
    assertFalse(CtrlToApps.toggle(prefs, "io.github.aaron_gh.lindeck"))
    assertFalse(CtrlToApps.isOn(prefs, "io.github.aaron_gh.lindeck"))
    assertTrue(CtrlToApps.isOn(prefs, "com.microsoft.rdc.androidx"))
  }

  @Test
  fun setOnKeepsOtherApps() {
    CtrlToApps.setOn(prefs, "a.b", true)
    CtrlToApps.setOn(prefs, "c.d", true)
    CtrlToApps.setOn(prefs, "a.b", false)
    assertEquals(setOf("c.d"), prefs.getStringSet(CtrlToApps.PREF_APPS, null))
  }
}
