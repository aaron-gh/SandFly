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

package io.github.aaron_gh.sandfly.addon

import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import android.util.Log
import android.widget.Toast

/** Receives the status of an update's install session. */
class InstallReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
    val sessionId = intent.getIntExtra(PackageInstaller.EXTRA_SESSION_ID, -1)
    val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
    when (status) {
      PackageInstaller.STATUS_PENDING_USER_ACTION -> {
        AddonUpdater.onPrompted(sessionId)
        val confirm =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
          } else {
            @Suppress("DEPRECATION") intent.getParcelableExtra(Intent.EXTRA_INTENT)
          }
        try {
          // The add-on's screen is in front, which lets it open Android's confirmation.
          context.startActivity(
            confirm?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) ?: return handOffOrFail(context, sessionId)
          )
        } catch (e: ActivityNotFoundException) {
          // Some MIUI versions have no install prompt for sessions.
          handOffOrFail(context, sessionId)
        }
      }
      // Android stops the add-on to replace it.
      PackageInstaller.STATUS_SUCCESS -> AddonUpdater.deleteStagedApk(context)
      else -> {
        // The APK of an abandoned session's install is that of the newer install.
        if (AddonUpdater.wasAbandoned(sessionId)) return
        Log.w("SandFlyAddonUpdate", "Install status $status: $message")
        if (
          AddonUpdater.shouldHandOffToSystemInstaller(status, message, AddonUpdater.wasPrompted(sessionId))
        ) {
          handOffOrFail(context, sessionId)
          return
        }
        AddonUpdater.deleteStagedApk(context)
        // Canceled by the user.
        if (status != PackageInstaller.STATUS_FAILURE_ABORTED) failed(context)
      }
    }
  }

  /** Gives the APK to the system installer, as the system refused the session. */
  private fun handOffOrFail(context: Context, sessionId: Int) {
    val app = context.applicationContext
    if (!AddonUpdater.handOffToSystemInstaller(app, sessionId) { failed(app) }) {
      AddonUpdater.deleteStagedApk(app)
      failed(app)
    }
  }

  private fun failed(context: Context) {
    Toast.makeText(context, R.string.addon_update_failed, Toast.LENGTH_LONG).show()
  }
}
