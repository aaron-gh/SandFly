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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.content.Context
import androidx.core.content.edit
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureOrder.Source
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GestureOrderTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)

  @After
  fun tearDown() {
    prefs.edit { remove(GestureOrder.KEY) }
    GestureOrder.load(prefs)
  }

  @Test
  fun defaultIsProfileScriptsItemsApp() {
    assertEquals(listOf(Source.PROFILE, Source.SCRIPTS, Source.ITEMS, Source.APP), GestureOrder.parse(null))
    assertEquals(GestureOrder.DEFAULT, GestureOrder.parse(""))
  }

  @Test
  fun savedOrderRoundTrips() {
    val order = listOf(Source.APP, Source.SCRIPTS, Source.PROFILE, Source.ITEMS)
    assertEquals(order, GestureOrder.parse(GestureOrder.value(order)))
  }

  @Test
  fun unknownAndRepeatedNamesAreLeftOutAndMissingOnesFollow() {
    assertEquals(
      listOf(Source.ITEMS, Source.APP, Source.PROFILE, Source.SCRIPTS),
      GestureOrder.parse("items, braille,items,app"),
    )
  }

  @Test
  fun scriptsComeAfterSourcesBeforeThem() {
    GestureOrder.load(prefs)
    assertTrue(GestureOrder.beforeScripts(Source.PROFILE))
    assertFalse(GestureOrder.beforeScripts(Source.ITEMS))
    assertFalse(GestureOrder.beforeScripts(Source.APP))

    prefs.edit { putString(GestureOrder.KEY, "app,items,scripts,profile") }
    GestureOrder.load(prefs)
    assertTrue(GestureOrder.beforeScripts(Source.APP))
    assertTrue(GestureOrder.beforeScripts(Source.ITEMS))
    assertFalse(GestureOrder.beforeScripts(Source.PROFILE))
  }
}
