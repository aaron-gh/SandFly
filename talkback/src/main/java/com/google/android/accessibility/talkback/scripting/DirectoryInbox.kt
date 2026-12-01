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

package com.google.android.accessibility.talkback.scripting

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.annotation.MainThread
import androidx.annotation.VisibleForTesting
import androidx.annotation.WorkerThread
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.edit
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.account.SandflyAccount
import com.google.android.accessibility.talkback.preference.TalkBackPreferencesActivity
import com.google.android.accessibility.utils.preference.BasePreferencesActivity
import com.google.android.libraries.accessibility.utils.log.LogUtils
import java.util.concurrent.Executors

/**
 * Checks the SandFly account's directory notifications every hour while the service runs, and
 * posts an Android notification for each new one: a review of the account's upload, a response to
 * its review, or SandFly's change to what it wrote. Nothing runs without an account signed in.
 */
object DirectoryInbox {
  private const val TAG = "DirectoryInbox"
  private const val CHANNEL = "sandfly_directory"
  private const val CHECK_INTERVAL_MS = 60L * 60 * 1000
  private const val FIRST_CHECK_DELAY_MS = 3L * 60 * 1000
  /** Not in settings files or sync: what this device has notified. */
  private const val PREFS = "sandfly_directory_inbox"
  private const val KEY_ACCOUNT = "account"
  private const val KEY_NOTIFIED = "notified"
  /** The most notifications one check posts one by one; more are posted as one. */
  @VisibleForTesting const val MAX_SINGLE = 5
  private const val SUMMARY_TAG = "summary"
  private const val NOTIFICATION_ID = 7302

  private val executor = Executors.newSingleThreadExecutor { Thread(it, TAG) }
  private val mainHandler = Handler(Looper.getMainLooper())
  private var appContext: Context? = null
  private val periodicCheck =
    object : Runnable {
      override fun run() {
        appContext?.let { checkNow(it) }
        mainHandler.postDelayed(this, CHECK_INTERVAL_MS)
      }
    }

  /** Starts the hourly checks. Called as the service starts. */
  @JvmStatic
  @MainThread
  fun startFollowing(context: Context) {
    appContext = context.applicationContext
    mainHandler.removeCallbacks(periodicCheck)
    mainHandler.postDelayed(periodicCheck, FIRST_CHECK_DELAY_MS)
  }

  /** Stops the hourly checks. Called as the service stops. */
  @JvmStatic
  @MainThread
  fun stopFollowing() {
    mainHandler.removeCallbacks(periodicCheck)
    appContext = null
  }

  fun checkNow(context: Context) {
    val app = context.applicationContext
    executor.execute {
      try {
        check(app)
      } catch (e: Throwable) {
        LogUtils.e(TAG, "Directory notifications not checked: %s", e)
      }
    }
  }

  /** Notes that the notifications up to [id] were shown, so that they aren't posted, and removes those posted. */
  fun seen(context: Context, id: Long) {
    val account = SandflyAccount.get(context)?.id ?: return
    val prefs = prefs(context)
    synchronized(this) {
      if (prefs.getString(KEY_ACCOUNT, null) != account || prefs.getLong(KEY_NOTIFIED, 0) < id) {
        prefs.edit(commit = true) {
          putString(KEY_ACCOUNT, account)
          putLong(KEY_NOTIFIED, id)
        }
      }
    }
    cancelPosted(context)
  }

  private fun cancelPosted(context: Context) {
    val manager = context.getSystemService(NotificationManager::class.java) ?: return
    manager.activeNotifications.filter { it.id == NOTIFICATION_ID }.forEach { manager.cancel(it.tag, it.id) }
  }

  @WorkerThread
  private fun check(context: Context) {
    val account = SandflyAccount.get(context) ?: return
    val prefs = prefs(context)
    val known = prefs.getString(KEY_ACCOUNT, null) == account.id
    val after = if (known) prefs.getLong(KEY_NOTIFIED, 0) else 0
    // The first page is the newest; older ones beyond it were never going to be posted one by one.
    val page = SandflyDirectory.notifications(context, 0, after)
    val newest = page.notifications.maxOfOrNull { it.id } ?: return
    // Notifications an account had before this device signed in aren't posted; the list shows them.
    val fresh = if (known) toPost(page.notifications, after) else emptyList()
    val canNotify = NotificationManagerCompat.from(context).areNotificationsEnabled()
    // Notifications that Android won't show stay new, so they are posted once allowed.
    if (fresh.isNotEmpty() && !canNotify) return
    synchronized(this) {
      prefs.edit(commit = true) {
        putString(KEY_ACCOUNT, account.id)
        putLong(KEY_NOTIFIED, maxOf(newest, if (known) prefs.getLong(KEY_NOTIFIED, 0) else 0))
      }
    }
    if (fresh.size > MAX_SINGLE) {
      postSummary(context, fresh.size)
    } else {
      fresh.forEach { post(context, it) }
    }
  }

  /** The unread notifications in [list] newer than [after], oldest first. */
  @VisibleForTesting
  fun toPost(list: List<DirectoryNotification>, after: Long): List<DirectoryNotification> =
    list.filter { it.id > after && !it.read }.sortedBy { it.id }

  private fun channel(context: Context): NotificationManager? {
    val manager = context.getSystemService(NotificationManager::class.java) ?: return null
    manager.createNotificationChannel(
      NotificationChannel(CHANNEL, context.getString(R.string.sandfly_directory), NotificationManager.IMPORTANCE_DEFAULT)
    )
    return manager
  }

  private fun post(context: Context, n: DirectoryNotification) {
    val manager = channel(context) ?: return
    val title = DirectoryReviews.notificationTitle(context, n)
    val text = DirectoryReviews.notificationText(context, n)
    val notification =
      NotificationCompat.Builder(context, CHANNEL)
        .setSmallIcon(R.drawable.quantum_gm_ic_accessibility_new_vd_theme_24)
        .setContentTitle(title)
        .apply {
          if (text != null) {
            setContentText(text)
            setStyle(NotificationCompat.BigTextStyle().bigText(text))
          }
        }
        .setContentIntent(open(context, n.id.toString(), DirectoryReviewFragment::class.java.name) {
          putString(DirectoryReviewFragment.ARG_REVIEW, n.reviewId)
        })
        .setAutoCancel(true)
        .setCategory(NotificationCompat.CATEGORY_SOCIAL)
        .build()
    try {
      manager.notify(n.id.toString(), NOTIFICATION_ID, notification)
    } catch (e: SecurityException) {
      LogUtils.w(TAG, "Cannot show the directory notification: %s", e)
    }
  }

  private fun postSummary(context: Context, count: Int) {
    val manager = channel(context) ?: return
    val notification =
      NotificationCompat.Builder(context, CHANNEL)
        .setSmallIcon(R.drawable.quantum_gm_ic_accessibility_new_vd_theme_24)
        .setContentTitle(context.resources.getQuantityString(R.plurals.directory_notifications_new, count, count))
        .setContentIntent(open(context, SUMMARY_TAG, DirectoryNotificationsFragment::class.java.name) {})
        .setAutoCancel(true)
        .setCategory(NotificationCompat.CATEGORY_SOCIAL)
        .build()
    try {
      manager.notify(SUMMARY_TAG, NOTIFICATION_ID, notification)
    } catch (e: SecurityException) {
      LogUtils.w(TAG, "Cannot show the directory notification: %s", e)
    }
  }

  private fun open(context: Context, tag: String, fragment: String, arguments: Bundle.() -> Unit): PendingIntent {
    val intent =
      Intent(context, TalkBackPreferencesActivity.TalkBackSubSettings::class.java)
        .putExtra(BasePreferencesActivity.FRAGMENT_NAME, fragment)
        .putExtra(BasePreferencesActivity.FRAGMENT_ARGS, Bundle().apply(arguments))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    return PendingIntent.getActivity(
      context,
      ("directory:$tag").hashCode(),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
