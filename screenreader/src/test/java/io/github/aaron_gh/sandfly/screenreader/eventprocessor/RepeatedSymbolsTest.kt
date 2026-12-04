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

package io.github.aaron_gh.sandfly.screenreader.eventprocessor

import android.text.style.TtsSpan
import io.github.aaron_gh.sandfly.screenreader.directtouch.FakeSharedPreferences
import io.github.aaron_gh.sandfly.utils.output.SpeechCleanupUtils
import android.text.Spanned
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RepeatedSymbolsTest {
  private val prefs = FakeSharedPreferences()

  @After
  fun tearDown() {
    SpeechCleanupUtils.setRepeatedSymbolMinimum(RepeatedSymbols.DEFAULT)
  }

  @Test
  fun fourByDefault() {
    assertEquals(4, RepeatedSymbols.read(prefs))
    RepeatedSymbols.migrate(prefs)
    assertFalse(prefs.contains(RepeatedSymbols.KEY))
  }

  @Test
  fun theOldSwitchKeepsItsValue() {
    for ((on, count) in listOf(true to 4, false to 0)) {
      prefs.edit().clear().putBoolean(RepeatedSymbols.OLD_SWITCH, on).apply()
      assertEquals(count, RepeatedSymbols.read(prefs))
      RepeatedSymbols.migrate(prefs)
      assertEquals(count.toString(), prefs.getString(RepeatedSymbols.KEY, null))
    }
  }

  @Test
  fun aChosenCountIsKeptUnlessForced() {
    prefs.edit().putBoolean(RepeatedSymbols.OLD_SWITCH, false).putString(RepeatedSymbols.KEY, "3").apply()
    RepeatedSymbols.migrate(prefs)
    assertEquals(3, RepeatedSymbols.read(prefs))
    RepeatedSymbols.migrate(prefs, force = true)
    assertEquals(0, RepeatedSymbols.read(prefs))
  }

  @Test
  fun symbolsAreCountedFromTheChosenNumber() {
    for (minimum in listOf(2, 3, 4, 5)) {
      SpeechCleanupUtils.setRepeatedSymbolMinimum(minimum)
      for (length in 1..6) {
        assertEquals("$length of $minimum", length >= minimum, isCounted("a" + "!".repeat(length)))
      }
    }
  }

  private fun isCounted(text: String): Boolean {
    val spoken =
      SpeechCleanupUtils.collapseRepeatedCharactersAndCleanUp(
        RuntimeEnvironment.getApplication(),
        text,
        true,
      )
    return (spoken as? Spanned)?.getSpans(0, spoken.length, TtsSpan::class.java)?.isNotEmpty() == true
  }
}
