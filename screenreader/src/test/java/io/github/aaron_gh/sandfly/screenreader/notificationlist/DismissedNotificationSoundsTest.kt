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

package io.github.aaron_gh.sandfly.screenreader.notificationlist

import android.service.notification.NotificationListenerService.REASON_APP_CANCEL
import android.service.notification.NotificationListenerService.REASON_CANCEL
import android.service.notification.NotificationListenerService.REASON_CANCEL_ALL
import android.service.notification.NotificationListenerService.REASON_CLICK
import android.service.notification.NotificationListenerService.REASON_GROUP_SUMMARY_CANCELED
import android.service.notification.NotificationListenerService.REASON_LISTENER_CANCEL
import io.github.aaron_gh.sandfly.screenreader.R
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** Reports #1103 and #1215: sounds for a dismissed notification and for Clear all. */
class DismissedNotificationSoundsTest {
  @Before
  fun setUp() {
    DismissedNotificationSounds.reset()
  }

  private fun sound(reason: Int, at: Long) = DismissedNotificationSounds.soundFor(reason, at)

  @Test
  fun aNotificationTheUserDismissesPlaysNotificationDismissed() {
    assertEquals(R.raw.notification_removed, sound(REASON_CANCEL, 1_000))
  }

  @Test
  fun clearAllPlaysAllNotificationsClearedOnceForEveryNotification() {
    assertEquals(
      R.raw.notifications_cleared,
      DismissedNotificationSounds.soundFor(REASON_CANCEL_ALL, 1_000),
    )
    // The rest of the shade goes one notification at a time.
    for (at in listOf(1_050L, 1_400L, 2_100L, 2_900L)) {
      assertEquals(0, DismissedNotificationSounds.soundFor(REASON_CANCEL_ALL, at))
    }
    // Long after, another Clear all.
    assertEquals(
      R.raw.notifications_cleared,
      DismissedNotificationSounds.soundFor(REASON_CANCEL_ALL, 10_000),
    )
  }

  @Test
  fun twoDismissalsInARowEachPlay() {
    assertEquals(R.raw.notification_removed, sound(REASON_CANCEL, 1_000))
    assertEquals(R.raw.notification_removed, sound(REASON_CANCEL, 1_800))
  }

  @Test
  fun removalsThatTheUserDidntDismissPlayNothing() {
    val reasons =
      listOf(REASON_APP_CANCEL, REASON_CLICK, REASON_LISTENER_CANCEL, REASON_GROUP_SUMMARY_CANCELED)
    for (reason in reasons) {
      assertEquals(0, sound(reason, 1_000))
    }
  }
}
