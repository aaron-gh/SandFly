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

package com.google.android.accessibility.talkback.report

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PreferenceChangeLogTest {
  @After
  fun tearDown() {
    PreferenceChangeLog.clear()
  }

  @Test
  fun empty_readsNull() {
    assertNull(PreferenceChangeLog.read())
  }

  @Test
  fun keepsTheLastKeys_oldestFirst() {
    for (i in 1..PreferenceChangeLog.MAX_ENTRIES + 5) PreferenceChangeLog.onChanged("key$i")
    val lines = PreferenceChangeLog.read()!!.lines()
    assertEquals(PreferenceChangeLog.MAX_ENTRIES, lines.size)
    assertTrue(lines.first().endsWith(" key6"))
    assertTrue(lines.last().endsWith(" key${PreferenceChangeLog.MAX_ENTRIES + 5}"))
  }

  @Test
  fun aKeyChangedAgainInARow_isCounted() {
    repeat(3) { PreferenceChangeLog.onChanged("rate") }
    PreferenceChangeLog.onChanged(null)
    val lines = PreferenceChangeLog.read()!!.lines()
    assertEquals(2, lines.size)
    assertTrue(lines[0].endsWith(" rate (3 times)"))
    assertTrue(lines[1].endsWith(" (all removed)"))
  }
}
