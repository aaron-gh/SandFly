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

package io.github.aaron_gh.sandfly.screenreader.nvdaremote

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.R

/**
 * Keeps SandFly in the foreground while an NVDA Remote session runs, so that Android keeps its
 * network connection, and shows the session's notification with Disconnect. The session itself
 * runs in SandFly's accessibility service. Started with startService, so that Android refusing the
 * foreground doesn't crash SandFly; the session then runs without it.
 */
class NvdaRemoteService : Service() {
  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent?.action == ACTION_DISCONNECT) {
      NvdaRemote.disconnect()
      return START_NOT_STICKY
    }
    if (!NvdaRemote.isActive()) {
      stopSelf()
      return START_NOT_STICKY
    }
    try {
      createChannel(this)
      ServiceCompat.startForeground(
        this,
        NOTIFICATION_ID,
        notification(this, intent?.getStringExtra(EXTRA_TEXT).orEmpty()),
        if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_REMOTE_MESSAGING else 0,
      )
    } catch (e: Exception) {
      // ForegroundServiceStartNotAllowedException when no exemption from the background start
      // limits applies.
      LogUtils.w(TAG, "Not in the foreground: %s", e)
      stopSelf()
    }
    return START_NOT_STICKY
  }

  override fun onBind(intent: Intent?): IBinder? = null

  companion object {
    private const val TAG = "NvdaRemoteService"
    private const val CHANNEL_ID = "nvda_remote"
    private const val NOTIFICATION_ID = 0x0E72
    private const val ACTION_DISCONNECT = "io.github.aaron_gh.sandfly.screenreader.nvdaremote.DISCONNECT"
    private const val EXTRA_TEXT = "text"

    /** Starts the service, or shows [text] in its notification while it runs. */
    fun show(context: Context, text: String) {
      try {
        context.startService(Intent(context, NvdaRemoteService::class.java).putExtra(EXTRA_TEXT, text))
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Not started: %s", e)
      }
    }

    fun stop(context: Context) {
      context.stopService(Intent(context, NvdaRemoteService::class.java))
    }

    private fun createChannel(context: Context) {
      context
        .getSystemService(NotificationManager::class.java)
        ?.createNotificationChannel(
          NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.nvda_remote_title),
            NotificationManager.IMPORTANCE_LOW,
          )
        )
    }

    private fun notification(context: Context, text: String): Notification {
      val disconnect =
        PendingIntent.getService(
          context,
          0,
          Intent(context, NvdaRemoteService::class.java).setAction(ACTION_DISCONNECT),
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
      return NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.icon)
        .setContentTitle(context.getString(R.string.nvda_remote_title))
        .setContentText(text)
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setSilent(true)
        .addAction(0, context.getString(R.string.nvda_remote_disconnect), disconnect)
        .build()
    }
  }
}
