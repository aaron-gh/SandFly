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

package com.google.android.accessibility.talkback.gesture

import android.content.Context
import android.os.Looper
import android.os.SystemClock
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.utils.SharedPreferencesUtils
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class QuickTasksTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)
  private val up by lazy { context.getString(R.string.pref_shortcut_up_key) }
  private val threeFingerUp by lazy { context.getString(R.string.pref_shortcut_3finger_swipe_up_key) }

  @Before
  fun setUp() {
    prefs.edit().clear().commit()
  }

  @After
  fun tearDown() {
    QuickTasks.stop()
  }

  @Test
  fun startsWithTheDefaultGestures() {
    assertEquals(QuickTasks.defaults(context), QuickTasks.read(context, prefs))
    assertEquals(
      context.getString(R.string.shortcut_value_increase_volume),
      QuickTasks.rowValue(context, prefs, QuickTasks.rowKey(up)),
    )
    assertEquals(GestureProfiles.DEFAULT_VALUE, QuickTasks.rowValue(context, prefs, QuickTasks.rowKey(threeFingerUp)))
    assertNull(QuickTasks.rowValue(context, prefs, up))
  }

  @Test
  fun rowsChangeTheGesturesOfQuickTasks() {
    assertTrue(QuickTasks.setRowValue(context, prefs, QuickTasks.rowKey(threeFingerUp), "READ_FROM_TOP"))
    assertTrue(QuickTasks.setRowValue(context, prefs, QuickTasks.rowKey(up), GestureProfiles.DEFAULT_VALUE))
    assertFalse(QuickTasks.setRowValue(context, prefs, up, "READ_FROM_TOP"))

    assertFalse(QuickTasks.takesGesture(threeFingerUp))
    QuickTasks.start(context) {}
    assertTrue(QuickTasks.takesGesture(threeFingerUp))
    assertFalse(QuickTasks.takesGesture(up))
    val now = SystemClock.uptimeMillis()
    assertEquals("READ_FROM_TOP", QuickTasks.action(threeFingerUp, now))
    // A gesture taken out of Quick Tasks ends them.
    assertNull(QuickTasks.action(up, now))
    assertNull(QuickTasks.action(threeFingerUp, now))
  }

  @Test
  fun twoFingerSwipesAreTakenOnlyWhileQuickTasksWithOneAreOn() {
    val changes = mutableListOf<Boolean>()
    QuickTasks.setTwoFingerSwipesListener { changes.add(it) }
    try {
      assertFalse(QuickTasks.takesTwoFingerSwipes())
      QuickTasks.start(context) {}
      assertTrue(QuickTasks.takesTwoFingerSwipes())
      // A gesture that isn't one of them ends Quick Tasks.
      assertNull(QuickTasks.action(threeFingerUp, SystemClock.uptimeMillis()))
      assertFalse(QuickTasks.takesTwoFingerSwipes())
      assertEquals(listOf(true, false), changes)

      // Without two-finger swipes, Quick Tasks leave them to the app.
      val twoFingerUp = context.getString(R.string.pref_shortcut_2finger_swipe_up_key)
      val twoFingerDown = context.getString(R.string.pref_shortcut_2finger_swipe_down_key)
      for (key in listOf(twoFingerUp, twoFingerDown)) {
        QuickTasks.setRowValue(context, prefs, QuickTasks.rowKey(key), GestureProfiles.DEFAULT_VALUE)
      }
      QuickTasks.start(context) {}
      assertFalse(QuickTasks.takesTwoFingerSwipes())
      QuickTasks.stop()
      assertEquals(listOf(true, false), changes)

      // Running out of time ends them too.
      QuickTasks.reset(prefs)
      QuickTasks.start(context) {}
      shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(QuickTasks.TIMEOUT_MS + 100))
      assertFalse(QuickTasks.takesTwoFingerSwipes())
      assertEquals(listOf(true, false, true, false), changes)
    } finally {
      QuickTasks.setTwoFingerSwipesListener(null)
    }
  }

  @Test
  fun resetGivesTheDefaultsBack() {
    QuickTasks.setRowValue(context, prefs, QuickTasks.rowKey(up), GestureProfiles.DEFAULT_VALUE)
    QuickTasks.reset(prefs)
    assertEquals(QuickTasks.defaults(context), QuickTasks.read(context, prefs))
  }
}
