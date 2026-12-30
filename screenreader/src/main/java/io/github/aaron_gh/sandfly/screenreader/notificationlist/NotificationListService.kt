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

package io.github.aaron_gh.sandfly.screenreader.notificationlist

import android.app.Notification
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.calls.CallerAnnouncer
import io.github.aaron_gh.sandfly.screenreader.monitor.ScreenAnnouncementSettings
import io.github.aaron_gh.sandfly.screenreader.notifications.LockScreenNotifications
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationInfo
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationReader
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationSettings
import io.github.aaron_gh.sandfly.screenreader.notifications.SpokenSchedules
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSounds
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils

/**
 * Receives the notifications for [NotificationList]. Android binds it while the user has given
 * Backtalk notification access. It unbinds itself while the list is turned off, and the list binds
 * it again when it opens.
 */
open class NotificationListService : NotificationListenerService() {

  private val switchListener =
    SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
      if (key == getString(R.string.pref_notification_list_key) ||
        key == NotificationSettings.Companion.Keys.DISMISS ||
        key == NotificationSettings.Companion.Keys.APP_CANCEL ||
        key == NotificationSettings.Companion.Keys.DND ||
        key == NotificationSettings.Companion.Keys.ENABLED ||
        key == getString(R.string.pref_announce_caller_key) ||
        key == LockScreenNotifications.KEY ||
        key in ScreenAnnouncementSettings.NOTIFICATION_COUNT_KEYS) {
        if (!isNeeded(this)) {
          unbind()
        } else if (key == getString(R.string.pref_notification_list_key) && listEnabled()) {
          connectList()
        }
      }
      if ((key == getString(R.string.pref_notification_list_key) ||
          key == getString(R.string.pref_notification_list_skip_media_key)) && instance === this) {
        recount()
      }
    }

  private fun listEnabled() = NotificationList.isEnabled(this)

  private val handler = Handler(Looper.getMainLooper())
  /** Unbinds once a time it was kept connected for is over and nothing else needs it. */
  private val unbindWhenUnneeded = Runnable { if (!isNeeded(this)) unbind() else checkLater() }

  private fun checkLater() {
    handler.removeCallbacks(unbindWhenUnneeded)
    val left = keepConnectedUntil - SystemClock.uptimeMillis()
    if (left > 0) handler.postDelayed(unbindWhenUnneeded, left + 1_000L)
  }

  override fun onListenerConnected() {
    if (!isNeeded(this)) {
      unbind()
      return
    }
    instance = this
    rebindHandler.removeCallbacksAndMessages(null)
    // Notifications already in the shade aren't new.
    countedKeys.clear()
    runCatching { activeNotifications }.getOrNull()?.forEach {
      postedTexts[it.key] = Posted(textOf(it.notification), it.notification.`when`)
      if (countsHere(it)) countedKeys.add(it.key)
    }
    SharedPreferencesUtils.getSharedPreferences(this)
      .registerOnSharedPreferenceChangeListener(switchListener)
    if (listEnabled()) connectList()
    checkLater()
  }

  private fun connectList() {
    val active = runCatching { activeNotifications }.onFailure { Log.w(TAG, "No notifications", it) }
    NotificationList.onConnected(active.getOrNull(), currentRanking)
  }

  override fun onListenerDisconnected() {
    disconnected()
  }

  private fun unbind() {
    runCatching { requestUnbind() }.onFailure { Log.w(TAG, "Can't unbind", it) }
    disconnected()
  }

  private fun disconnected() {
    countedKeys.clear()
    handler.removeCallbacks(unbindWhenUnneeded)
    SharedPreferencesUtils.getSharedPreferences(this)
      .unregisterOnSharedPreferenceChangeListener(switchListener)
    if (instance === this) {
      instance = null
    }
    NotificationList.onDisconnected()
  }

  private data class Posted(val text: String, val time: Long)

  /**
   * The text and time of each notification posted while connected, by key, so that an update that
   * only changes its progress isn't taken for a new notification.
   */
  private val postedTexts = LinkedHashMap<String, Posted>()

  /** The keys of the notifications in the shade that [countsHere] counts. */
  private val countedKeys = HashSet<String>()

  /**
   * Whether the screen-on count counts [notification]: as [isCounted], and not a media player's
   * while SandFly's notification list leaves them out, so that the count matches the list.
   */
  private fun countsHere(notification: StatusBarNotification): Boolean =
    isCounted(this, notification) &&
      !(listEnabled() &&
        NotificationList.leavesOutMedia(this) &&
        NotificationInfo.isMedia(notification.notification))

  /** Counts the notifications in the shade again, after a setting that [countsHere] reads changes. */
  private fun recount() {
    countedKeys.clear()
    runCatching { activeNotifications }.getOrNull()?.forEach {
      if (countsHere(it)) countedKeys.add(it.key)
    }
  }

  override fun onNotificationPosted(notification: StatusBarNotification, ranking: RankingMap?) {
    if (listEnabled()) NotificationList.onPosted(notification, ranking)
    // An update can make a notification ongoing or no longer ongoing.
    if (countsHere(notification)) {
      countedKeys.add(notification.key)
    } else {
      countedKeys.remove(notification.key)
    }
    val posted = Posted(textOf(notification.notification), notification.notification.`when`)
    val before = postedTexts.put(notification.key, posted)
    // The same text posted again at a new time alerts again, such as the same message twice,
    // unless the app asked to alert once or the notification is ongoing.
    val flags = notification.notification.flags
    val alertsAgain =
      before != null &&
        before.time != posted.time &&
        flags and (Notification.FLAG_ONLY_ALERT_ONCE or Notification.FLAG_ONGOING_EVENT) == 0
    if (before?.text != posted.text || alertsAgain) {
      while (postedTexts.size > MAX_POSTED_KEYS) postedTexts.remove(postedTexts.keys.first())
      if (notification.notification.category == Notification.CATEGORY_CALL) {
        if (notification.packageName != packageName && NotificationReader.readsFromListener()) {
          val dndAllowed =
            Ranking()
              .takeIf { ranking?.getRanking(notification.key, it) == true }
              ?.matchesInterruptionFilter()
              ?: (matchesInterruptionFilter(notification.packageName, notification.notification) ==
                true)
          SandFlyService.getInstance()?.onCallNotificationFromListener(
            notification.packageName,
            notification.notification,
            dndAllowed,
          )
        }
      } else {
        val importance =
          Ranking().takeIf { ranking?.getRanking(notification.key, it) == true }?.importance
            ?: NotificationManager.IMPORTANCE_DEFAULT
        NotificationReader.onListenerPosted(notification.packageName, notification.notification, importance)
      }
    }
  }

  private fun textOf(notification: Notification): String {
    val extras = notification.extras ?: return ""
    return "${extras.getCharSequence(Notification.EXTRA_TITLE)}|${extras.getCharSequence(Notification.EXTRA_TEXT)}"
  }

  override fun onNotificationRemoved(notification: StatusBarNotification, ranking: RankingMap?) {
    postedTexts.remove(notification.key)
    countedKeys.remove(notification.key)
    if (listEnabled()) NotificationList.onRemoved(notification, ranking)
  }

  override fun onNotificationRemoved(
    notification: StatusBarNotification,
    ranking: RankingMap?,
    reason: Int,
  ) {
    onNotificationRemoved(notification, ranking)
    // Notification dismissed and All notifications cleared, while SandFly is on.
    DismissedNotificationSounds.soundFor(reason, SystemClock.uptimeMillis()).let {
      if (it != 0) EventSounds.playSound(it)
    }
    val title =
      notification.notification.extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim()
    NotificationReader.onNotificationRemoved(
      notification.packageName,
      notification.notification.`when`,
      title.orEmpty(),
      reason,
    )
  }

  /**
   * Whether Do Not Disturb lets [notification], posted by [packageName], through, or null when it
   * isn't in the listener's ranking yet.
   */
  fun matchesInterruptionFilter(packageName: String, notification: Notification): Boolean? {
    val posted =
      runCatching { activeNotifications }.getOrNull()?.lastOrNull {
        it.packageName == packageName &&
          it.notification.`when` == notification.`when` &&
          it.notification.channelId == notification.channelId
      } ?: return null
    val ranking = Ranking()
    val map = currentRanking ?: return null
    if (!map.getRanking(posted.key, ranking)) return null
    return ranking.matchesInterruptionFilter()
  }

  override fun onNotificationRankingUpdate(ranking: RankingMap?) {
    if (listEnabled()) NotificationList.onRankingUpdate(ranking)
  }

  override fun onDestroy() {
    handler.removeCallbacks(unbindWhenUnneeded)
    SharedPreferencesUtils.getSharedPreferences(this)
      .unregisterOnSharedPreferenceChangeListener(switchListener)
    if (instance === this) {
      instance = null
    }
    super.onDestroy()
  }

  companion object {
    /** The component name that Android stores; the manifest declares a subclass with it. */
    const val COMPONENT_CLASS = "com.google.android.accessibility.talkback.notificationlist.NotificationListService"

    private const val TAG = "NotificationListService"
    private const val MAX_POSTED_KEYS = 500

    /**
     * Whether the listener is needed: for SandFly's notification list, or to stop reading a
     * notification that goes away. Only while SandFly is on: a bound listener keeps SandFly's
     * process running, and with it, the audio and speech engine it held, after SandFly is turned
     * off, which can leave another screen reader turned on then silent.
     */
    fun isNeeded(context: Context): Boolean =
      SandFlyService.getInstance() != null &&
        (NotificationList.isEnabled(context) ||
          SystemClock.uptimeMillis() < keepConnectedUntil ||
          SharedPreferencesUtils.getSharedPreferences(context).let {
            // With notification speech on, it reads notifications that Android sends no
            // accessibility event for, such as those on silent channels.
            NotificationSettings.read(it).let { s -> s.needsListener || s.enabled } ||
              it.getBoolean(SpokenSchedules.KEY_SUMMARY_DAILY, false) ||
              it.getBoolean(LockScreenNotifications.KEY, false) ||
              ScreenAnnouncementSettings.anyNotificationCount(it) ||
              CallerAnnouncer.mode(context) != CallerAnnouncer.Mode.OFF
          })

    /**
     * Whether [notification] is one that the user would count in the shade, as the notification
     * summary reads them: not ongoing, a group summary, One UI's "N more notifications", or one of
     * SandFly's own without a channel.
     */
    fun isCounted(context: Context, notification: StatusBarNotification): Boolean {
      val flags = notification.notification.flags
      return (notification.packageName != context.packageName ||
        notification.notification.channelId != null) &&
        !NotificationInfo.isSamsungPlaceholder(notification.packageName, notification.notification) &&
        flags and
          (Notification.FLAG_GROUP_SUMMARY or
            Notification.FLAG_ONGOING_EVENT or
            Notification.FLAG_NO_CLEAR) == 0
    }

    /**
     * How many notifications in the shade [isCounted] counts, or null while the listener isn't
     * connected, such as without notification access. Without a connected listener but with
     * access, the listener is asked to connect, for the next time.
     */
    @JvmStatic
    fun countedNotifications(context: Context): Int? {
      instance?.let {
        return it.countedKeys.size
      }
      if (isAccessGranted(context)) onSandFlyStarted(context)
      return null
    }

    /** Connects the listener when SandFly starts, if it is needed. */
    @JvmStatic
    fun onSandFlyStarted(context: Context) {
      if (instance == null && isNeeded(context)) rebind(context)
    }

    /** Disconnects the listener when SandFly stops. */
    @JvmStatic
    fun onSandFlyStopped() {
      instance?.unbind()
    }

    private var keepConnectedUntil = 0L

    /** Keeps the listener connected for [millis], such as to read a summary. */
    fun keepConnected(context: Context, millis: Long) {
      keepConnectedUntil = SystemClock.uptimeMillis() + millis
      instance?.checkLater() ?: rebind(context)
    }

    /** Whether the user gave SandFly notification access. */
    fun isAccessGranted(context: Context): Boolean = NotificationList.isAccessGranted(context)

    /**
     * Asks Android to connect the listener again, after a setting that needs it is turned on.
     * Android ignores that while it takes the listener for connected, as it can after an update
     * killed SandFly's process twice, so if the listener hasn't connected soon after, it is unbound
     * and asked for again.
     */
    fun rebind(context: Context) {
      val appContext = context.applicationContext
      val component = ComponentName(appContext, NotificationListService.COMPONENT_CLASS)
      runCatching { requestRebind(component) }.onFailure { Log.w(TAG, "Can't rebind", it) }
      rebindHandler.removeCallbacksAndMessages(null)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
        rebindHandler.postDelayed(
          {
            if (instance == null && isNeeded(appContext) && isAccessGranted(appContext)) {
              Log.w(TAG, "Not connected after a rebind; unbinding and rebinding")
              runCatching {
                requestUnbind(component)
                requestRebind(component)
              }.onFailure { Log.w(TAG, "Can't rebind", it) }
            }
          },
          REBIND_CHECK_MS,
        )
      }
    }

    private val rebindHandler = Handler(Looper.getMainLooper())

    /** How long the listener has to connect after a rebind before it is unbound and asked again. */
    private const val REBIND_CHECK_MS = 3_000L

    /** The connected listener, through which notifications are dismissed. */
    var instance: NotificationListService? = null
      private set
  }
}
