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

package io.github.aaron_gh.sandfly.screenreader.update

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.os.PowerManager
import androidx.annotation.VisibleForTesting
import androidx.annotation.WorkerThread
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.migration.AppIdMove
import io.github.aaron_gh.sandfly.screenreader.shizuku.PlayInstaller
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuShell
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.concurrent.TimeUnit

/**
 * Install updates automatically: while the device is charging and idle with the screen off, and
 * only then, checks for an update, whether or not the automatic check ran already, and installs it
 * without the system prompt. That needs Android 12 or later with SandFly as its own installer of
 * record, or the shell through Shizuku with Appear installed from Google Play. Otherwise, or when
 * Android asks the user anyway, the update's notification stays as after an automatic check.
 *
 * Runs as a periodic job while the service runs and the setting is on.
 */
object UnattendedInstall {
  private const val TAG = "UnattendedInstall"
  private const val JOB_ID = 0x5AF1_0D1E
  private val INTERVAL_MS = TimeUnit.HOURS.toMillis(1)
  /** Version codes are this plus the build number. */
  private const val VERSION_BASE = 100_000_000L

  fun isEnabled(context: Context): Boolean =
    SharedPreferencesUtils.getBooleanPref(
      SharedPreferencesUtils.getSharedPreferences(context),
      context.resources,
      R.string.pref_auto_install_updates_key,
      R.bool.pref_auto_install_updates_default,
    )

  /** Schedules the job if the setting is on, and cancels it if it is off. */
  fun schedule(context: Context) {
    val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
    if (!isEnabled(context)) {
      scheduler.cancel(JOB_ID)
      return
    }
    if (scheduler.getPendingJob(JOB_ID) != null) {
      return
    }
    val job =
      JobInfo.Builder(JOB_ID, ComponentName(context, UpdateJobService::class.java))
        .setRequiresCharging(true)
        .setRequiresDeviceIdle(true)
        // An update can be over 100 MB.
        .setRequiredNetworkType(JobInfo.NETWORK_TYPE_UNMETERED)
        .setPeriodic(INTERVAL_MS)
        .build()
    if (scheduler.schedule(job) != JobScheduler.RESULT_SUCCESS) {
      LogUtils.w(TAG, "Cannot schedule installing updates while idle")
    }
  }

  /** Cancels the job, as the service stops. */
  fun cancel(context: Context) {
    context.getSystemService(JobScheduler::class.java)?.cancel(JOB_ID)
  }

  fun isScreenOn(context: Context): Boolean =
    context.getSystemService(PowerManager::class.java)?.isInteractive != false

  /** Checks for an update and installs it. Called by the job on a worker thread. */
  @WorkerThread
  fun run(context: Context, stopped: () -> Boolean) {
    if (!isEnabled(context) || isScreenOn(context)) {
      return
    }
    val update = UpdateChecker.check(context) ?: return
    if (update.move || stopped()) {
      return
    }
    if (!installsWithoutUser(context)) {
      LogUtils.i(TAG, "Build %d needs the system prompt to install", update.build)
      Updater.notifyIfNew(context, update)
      return
    }
    Updater.installUnattended(context, update, stopped)
  }

  /** Whether Android installs an update of SandFly without asking the user. */
  private fun installsWithoutUser(context: Context): Boolean {
    if (PlayInstaller.isEnabled(context) && ShizukuShell.isAllowed()) {
      return true
    }
    return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
      context.packageManager.canRequestPackageInstalls() &&
      installerOf(context) == context.packageName
  }

  private fun installerOf(context: Context): String? =
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
      } else {
        @Suppress("DEPRECATION") context.packageManager.getInstallerPackageName(context.packageName)
      }
    } catch (e: Exception) {
      null
    }

  /**
   * Whether a downloaded APK is the update to install: an update of this app ([isUpdate]), signed
   * only with SandFly's key where Android can read its certificates ([signerHashes], null where it
   * can't), whose version is that of [build], a build newer than [currentBuild].
   */
  @VisibleForTesting
  fun isExpectedApk(
    isUpdate: Boolean,
    signerHashes: List<String>?,
    versionCode: Long,
    build: Int,
    currentBuild: Int,
  ): Boolean =
    isUpdate &&
      (signerHashes == null ||
        (signerHashes.isNotEmpty() && signerHashes.all { it == AppIdMove.NEW_CERT_SHA256 })) &&
      build > currentBuild &&
      versionCode == VERSION_BASE + build
}
