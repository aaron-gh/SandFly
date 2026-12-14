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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.app.NotificationManager
import android.provider.Settings
import io.github.aaron_gh.sandfly.screenreader.R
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
class DoNotDisturbToggleTest {
  private val context = RuntimeEnvironment.getApplication()
  private val notifications = context.getSystemService(NotificationManager::class.java)

  @Before
  fun setUp() {
    setAccess(true)
    notifications.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
  }

  @Test
  fun offTurnsOnWithPriorityOnly() {
    val result = DoNotDisturbToggle.toggle(context)
    assertEquals(context.getString(R.string.do_not_disturb_turned_on), result.text)
    assertTrue(result.changed)
    assertEquals(
      NotificationManager.INTERRUPTION_FILTER_PRIORITY,
      notifications.currentInterruptionFilter,
    )
    assertNull(shadowOf(context).nextStartedActivity)
  }

  @Test
  fun onTurnsOff() {
    notifications.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
    val result = DoNotDisturbToggle.toggle(context)
    assertEquals(context.getString(R.string.do_not_disturb_turned_off), result.text)
    assertTrue(result.changed)
    assertEquals(NotificationManager.INTERRUPTION_FILTER_ALL, notifications.currentInterruptionFilter)
  }

  @Test
  fun alarmsOnlyAndTotalSilenceCountAsOn() {
    for (filter in
      listOf(NotificationManager.INTERRUPTION_FILTER_ALARMS, NotificationManager.INTERRUPTION_FILTER_NONE)) {
      notifications.setInterruptionFilter(filter)
      val result = DoNotDisturbToggle.toggle(context)
      assertEquals(context.getString(R.string.do_not_disturb_turned_off), result.text)
      assertEquals(NotificationManager.INTERRUPTION_FILTER_ALL, notifications.currentInterruptionFilter)
    }
  }

  @Test
  fun withoutAccess_nothingChangesAndTheAccessSettingOpens() {
    setAccess(false)
    val result = DoNotDisturbToggle.toggle(context)
    assertEquals(context.getString(R.string.do_not_disturb_needs_access), result.text)
    assertFalse(result.changed)
    assertEquals(NotificationManager.INTERRUPTION_FILTER_ALL, notifications.currentInterruptionFilter)
    assertEquals(
      Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS,
      shadowOf(context).nextStartedActivity.action,
    )
  }

  private fun setAccess(granted: Boolean) {
    shadowOf(notifications).setNotificationPolicyAccessGranted(granted)
  }
}
