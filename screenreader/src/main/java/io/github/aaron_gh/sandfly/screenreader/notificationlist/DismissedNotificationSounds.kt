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

import android.service.notification.NotificationListenerService
import androidx.annotation.MainThread
import io.github.aaron_gh.sandfly.screenreader.R

/**
 * The sounds of notifications that the user dismissed, by the reason the notification listener
 * gives: Notification dismissed for one, and All notifications cleared once for Clear all, which
 * removes each notification with its own call. Notifications removed by their app, by a click or
 * by a listener play nothing.
 */
object DismissedNotificationSounds {
  /**
   * Removals this soon after the last one belong to the same dismissal: Clear all removes the
   * notifications one by one, and a dismissed group removes its notifications with it.
   */
  private const val CLEAR_ALL_MS = 1_000L
  private const val SAME_DISMISSAL_MS = 300L

  private var lastRemovalAt = 0L
  private var lastSound = 0

  /** The sound of a notification removed for [reason] at [now], in uptime, or 0 for none. */
  @JvmStatic
  @MainThread
  fun soundFor(reason: Int, now: Long): Int {
    val sound =
      when (reason) {
        NotificationListenerService.REASON_CANCEL -> R.raw.notification_removed
        NotificationListenerService.REASON_CANCEL_ALL -> R.raw.notifications_cleared
        else -> return 0
      }
    val window = if (lastSound == R.raw.notifications_cleared) CLEAR_ALL_MS else SAME_DISMISSAL_MS
    val sameDismissal =
      lastSound != 0 && now >= lastRemovalAt && now - lastRemovalAt < window
    lastRemovalAt = now
    if (sameDismissal && (sound == lastSound || lastSound == R.raw.notifications_cleared)) {
      return 0
    }
    lastSound = sound
    return sound
  }

  /** Forgets the last sound, for tests. */
  internal fun reset() {
    lastRemovalAt = 0L
    lastSound = 0
  }
}
