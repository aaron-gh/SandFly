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

package io.github.aaron_gh.sandfly.screenreader.notifications

import android.app.Notification.VISIBILITY_PRIVATE
import android.app.Notification.VISIBILITY_PUBLIC
import android.app.Notification.VISIBILITY_SECRET
import android.app.NotificationManager.IMPORTANCE_DEFAULT
import android.app.NotificationManager.IMPORTANCE_HIGH
import android.app.NotificationManager.IMPORTANCE_LOW
import android.app.NotificationManager.IMPORTANCE_MIN
import android.service.notification.NotificationListenerService.Ranking.VISIBILITY_NO_OVERRIDE
import io.github.aaron_gh.sandfly.screenreader.notifications.LockScreenNotifications.Policy
import io.github.aaron_gh.sandfly.screenreader.notifications.LockScreenNotifications.Shown
import org.junit.Assert.assertEquals
import org.junit.Test

/** Which notifications the lock screen shows, and whether with their content. */
class LockScreenNotificationsTest {
  private val showAll = Policy(notifications = true, content = true, silent = true)

  private fun shown(
    policy: Policy = showAll,
    visibility: Int = VISIBILITY_PRIVATE,
    override: Int = VISIBILITY_NO_OVERRIDE,
    importance: Int = IMPORTANCE_DEFAULT,
    suppressed: Boolean = false,
  ) = LockScreenNotifications.shown(policy, visibility, override, importance, suppressed)

  @Test
  fun withEverythingShown_aNotificationIsReadWhole() {
    assertEquals(Shown.ALL, shown())
    assertEquals(Shown.ALL, shown(importance = IMPORTANCE_HIGH))
  }

  @Test
  fun withNoNotificationsOnTheLockScreen_noneIsRead() {
    assertEquals(Shown.NONE, shown(policy = showAll.copy(notifications = false)))
  }

  @Test
  fun withSensitiveContentHidden_privateNotificationsAreReadAsTheirAppOnly() {
    val hidden = showAll.copy(content = false)
    assertEquals(Shown.APP_ONLY, shown(policy = hidden))
    assertEquals(Shown.ALL, shown(policy = hidden, visibility = VISIBILITY_PUBLIC))
  }

  @Test
  fun anAppOrChannelThatHidesItsContent_isReadAsItsAppOnly() {
    assertEquals(Shown.APP_ONLY, shown(override = VISIBILITY_PRIVATE))
  }

  @Test
  fun secretNotifications_areNotRead() {
    assertEquals(Shown.NONE, shown(visibility = VISIBILITY_SECRET))
    assertEquals(Shown.NONE, shown(override = VISIBILITY_SECRET))
  }

  @Test
  fun silentNotifications_areReadOnlyWhenTheLockScreenShowsThem() {
    assertEquals(Shown.ALL, shown(importance = IMPORTANCE_LOW))
    assertEquals(Shown.NONE, shown(policy = showAll.copy(silent = false), importance = IMPORTANCE_LOW))
    assertEquals(Shown.NONE, shown(importance = IMPORTANCE_MIN))
  }

  @Test
  fun notificationsDoNotDisturbHides_areNotRead() {
    assertEquals(Shown.NONE, shown(suppressed = true))
  }
}
