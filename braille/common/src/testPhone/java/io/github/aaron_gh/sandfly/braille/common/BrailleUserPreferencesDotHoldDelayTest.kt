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

package io.github.aaron_gh.sandfly.braille.common

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BrailleUserPreferencesDotHoldDelayTest {
  private val context: Context = RuntimeEnvironment.getApplication()

  @Test
  fun systemDelayByDefault() {
    assertEquals(0, BrailleUserPreferences.readDotHoldDelayMs(context))
  }

  @Test
  fun readsTheStoredDelay() {
    BrailleUserPreferences.getSharedPreferences(
        context,
        BrailleUserPreferences.BRAILLE_SHARED_PREFS_FILENAME,
      )
      .edit()
      .putString(context.getString(R.string.pref_brailleime_dot_hold_delay), "300")
      .commit()
    assertEquals(300, BrailleUserPreferences.readDotHoldDelayMs(context))
  }

  @Test
  fun storedValuesOutsideTheRange_areLimited() {
    assertEquals(0, BrailleUserPreferences.dotHoldDelayMs(null))
    assertEquals(0, BrailleUserPreferences.dotHoldDelayMs("x"))
    assertEquals(0, BrailleUserPreferences.dotHoldDelayMs("-5"))
    assertEquals(
      BrailleUserPreferences.DOT_HOLD_DELAY_MIN_MS,
      BrailleUserPreferences.dotHoldDelayMs("10"),
    )
    assertEquals(
      BrailleUserPreferences.DOT_HOLD_DELAY_MAX_MS,
      BrailleUserPreferences.dotHoldDelayMs("99999"),
    )
  }

  @Test
  fun offeredChoices_areWithinTheRange() {
    for (ms in BrailleUserPreferences.DOT_HOLD_DELAY_CHOICES_MS) {
      assertEquals(ms, BrailleUserPreferences.dotHoldDelayMs(ms.toString()))
      assertTrue(ms == 0 || ms >= BrailleUserPreferences.DOT_HOLD_DELAY_MIN_MS)
    }
  }
}
