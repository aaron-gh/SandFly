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

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.EventTypeNotificationStateChangedFeedbackRule
import io.github.aaron_gh.sandfly.screenreader.notificationlist.NotificationListService
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils

/**
 * The notifications that the lock screen shows, for reading them when the screen turns on while
 * the phone is locked. Android's lock screen settings decide which it shows and whether it shows
 * their content, so only what they let the lock screen show is read: none when it shows no
 * notifications, none that are secret, silent ones only when it shows silent notifications, and
 * only the app of one whose content it hides.
 */
object LockScreenNotifications {
  private const val TAG = "LockScreenNotifications"

  /** Read lock screen notifications when the screen turns on. Off by default. */
  const val KEY = "pref_notification_summary_lock_screen"

  // Android's lock screen settings, in Settings.Secure.
  private const val SHOW_NOTIFICATIONS = "lock_screen_show_notifications"
  private const val SHOW_PRIVATE = "lock_screen_allow_private_notifications"
  private const val SHOW_SILENT = "lock_screen_show_silent_notifications"

  /** How much of a notification the lock screen shows. */
  enum class Shown {
    NONE,
    APP_ONLY,
    ALL,
  }

  /** Android's lock screen settings: whether it shows notifications, their content, silent ones. */
  data class Policy(val notifications: Boolean, val content: Boolean, val silent: Boolean)

  /**
   * Android's lock screen settings. One that can't be read counts as hiding, so that nothing the
   * lock screen hides is read aloud; Android's own defaults show all three.
   */
  fun policy(context: Context): Policy {
    fun on(name: String): Boolean =
      try {
        Settings.Secure.getInt(context.contentResolver, name, 1) != 0
      } catch (e: SecurityException) {
        LogUtils.w(TAG, "Can't read %s: %s", name, e)
        false
      }
    return Policy(on(SHOW_NOTIFICATIONS), on(SHOW_PRIVATE), on(SHOW_SILENT))
  }

  /**
   * How much the lock screen shows of a notification with [visibility], its app's or channel's
   * lock screen [visibilityOverride] ([NotificationListenerService.Ranking.VISIBILITY_NO_OVERRIDE]
   * for none), its [importance] and whether Do Not Disturb keeps it out of the list
   * ([suppressedFromList]).
   */
  @VisibleForTesting
  fun shown(
    policy: Policy,
    visibility: Int,
    visibilityOverride: Int,
    importance: Int,
    suppressedFromList: Boolean,
  ): Shown {
    if (!policy.notifications || suppressedFromList) return Shown.NONE
    if (visibility == Notification.VISIBILITY_SECRET ||
      visibilityOverride == Notification.VISIBILITY_SECRET) {
      return Shown.NONE
    }
    if (importance <= NotificationManager.IMPORTANCE_MIN) return Shown.NONE
    if (importance < NotificationManager.IMPORTANCE_DEFAULT && !policy.silent) return Shown.NONE
    val hidesContent =
      visibilityOverride == Notification.VISIBILITY_PRIVATE ||
        (visibility == Notification.VISIBILITY_PRIVATE && !policy.content)
    return if (hidesContent) Shown.APP_ONLY else Shown.ALL
  }

  /**
   * What is said for each notification on the lock screen, in the order of Android's ranking, as
   * the notification settings say how. Null while SandFly's notification listener isn't connected.
   */
  fun lines(context: Context): List<String>? {
    val listener = NotificationListService.instance ?: return null
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val settings = NotificationSettings.read(prefs)
    val policy = policy(context)
    if (!policy.notifications) return emptyList()
    val rankingMap = runCatching { listener.currentRanking }.getOrNull()
    val format = context.getString(R.string.notification_summary_item_format)
    val state = DeviceStateReader(context).read(settings)
    val decider = NotificationDecider()
    return runCatching { listener.activeNotifications }.getOrNull().orEmpty()
      .filter { NotificationListService.isCounted(context, it) }
      .map { it to ranking(rankingMap, it) }
      .sortedBy { (_, ranking) -> ranking?.rank ?: Int.MAX_VALUE }
      .mapNotNull { (sbn, ranking) ->
        val shown = shown(policy, sbn, ranking)
        if (shown == Shown.NONE) return@mapNotNull null
        val info =
          NotificationInfo.from(
            sbn.packageName,
            NotificationReader.appName(context, sbn.packageName),
            sbn.notification,
          )
        if (info.groupSummary || info.ongoing) return@mapNotNull null
        val category =
          EventTypeNotificationStateChangedFeedbackRule.getNotificationCategoryStateText(
              context,
              sbn.notification,
            )
            .toString()
        decider.describe(
          info,
          settings,
          format,
          state,
          category,
          contentHidden = shown == Shown.APP_ONLY,
        )
      }
  }

  private fun ranking(
    map: NotificationListenerService.RankingMap?,
    sbn: StatusBarNotification,
  ): NotificationListenerService.Ranking? {
    val ranking = NotificationListenerService.Ranking()
    return if (map != null && map.getRanking(sbn.key, ranking)) ranking else null
  }

  /** The lock screen visibility a channel sets, which rankings give from Android 12. */
  private fun visibilityOverride(ranking: NotificationListenerService.Ranking?): Int =
    if (ranking != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      ranking.lockscreenVisibilityOverride
    } else {
      NotificationListenerService.Ranking.VISIBILITY_NO_OVERRIDE
    }

  private fun shown(
    policy: Policy,
    sbn: StatusBarNotification,
    ranking: NotificationListenerService.Ranking?,
  ): Shown =
    shown(
      policy,
      sbn.notification.visibility,
      visibilityOverride(ranking),
      ranking?.importance ?: NotificationManager.IMPORTANCE_DEFAULT,
      ranking != null &&
        ranking.suppressedVisualEffects and
          NotificationManager.Policy.SUPPRESSED_EFFECT_NOTIFICATION_LIST != 0,
    )
}
