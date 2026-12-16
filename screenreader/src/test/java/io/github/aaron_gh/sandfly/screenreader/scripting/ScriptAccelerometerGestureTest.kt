/*
 * Copyright 2026 Backtalk contributors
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

import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScriptAccelerometerGestureTest {
  private val context: Context = RuntimeEnvironment.getApplication()

  @Test
  fun backTapsAndShakeHaveNamesForTheirGesturesScreenKeys() {
    val names =
      mapOf(
        R.string.pref_shortcut_back_tap_double_key to "backDoubleTap",
        R.string.pref_shortcut_back_tap_triple_key to "backTripleTap",
        R.string.pref_shortcut_back_tap_quadruple_key to "backQuadrupleTap",
        R.string.pref_shortcut_shake_key to "shake",
      )
    for ((key, name) in names) {
      assertEquals(name, ScriptInput.accelerometerGestureName(context.getString(key)))
      assertTrue(ScriptInput.isGesture(name))
      assertTrue(name in ScriptInput.gestureNames)
    }
    assertNull(ScriptInput.accelerometerGestureName("pref_shortcut_unknown"))
  }

  @Test
  fun backTapsAndShakeHaveTheirGesturesScreenTitles() {
    assertEquals(
      context.getString(R.string.title_pref_shortcut_back_tap_triple),
      ScriptInput.gestureTitle(context, "backTripleTap"),
    )
    assertEquals(
      context.getString(R.string.title_pref_shortcut_shake),
      ScriptInput.gestureTitle(context, "shake"),
    )
  }
}
