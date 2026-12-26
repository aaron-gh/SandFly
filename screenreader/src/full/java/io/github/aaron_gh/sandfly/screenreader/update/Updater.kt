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

package io.github.aaron_gh.sandfly.screenreader.update

import android.app.Activity
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.annotation.VisibleForTesting
import androidx.annotation.WorkerThread
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.FileProvider
import androidx.core.content.IntentCompat
import androidx.core.content.pm.PackageInfoCompat
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import io.github.aaron_gh.sandfly.screenreader.BuildConfig
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.DownloadProgress
import io.github.aaron_gh.sandfly.screenreader.migration.AppIdMove
import io.github.aaron_gh.sandfly.screenreader.monitor.CallDurationAnnouncer
import io.github.aaron_gh.sandfly.screenreader.network.NetworkForeground
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes
import io.github.aaron_gh.sandfly.screenreader.utils.NotificationUtils
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.PreferenceSettingsUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.material.A11yAlertDialogWrapper
import io.github.aaron_gh.sandfly.screenreader.shizuku.PlayInstaller
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuShell
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.io.File
import java.io.IOException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Checks for new stable releases, and optionally development builds, shows a notification when one
 * is available, and installs it.
 *
 * Automatic checks run when the service starts, and then about once a day while it runs, or once an
 * hour with development builds, which are tried as soon as they are pushed.
 *
 * Backtalk Aaron installs SandFly next to itself. The accessibility settings for SandFly then
 * open, so the user can turn it on.
 */
object Updater {
  private const val TAG = "Updater"
  private const val NOTIFICATION_ID = 0x0BAC7A1C
  private const val PROGRESS_NOTIFICATION_ID = 0x0BAC7A1D
  private const val CONFIRM_NOTIFICATION_ID = 0x0BAC7A1E
  /** The install prompt's notification goes away after this, in case the update was installed. */
  private val CONFIRM_NOTIFICATION_TIMEOUT_MS = TimeUnit.MINUTES.toMillis(10)
  internal const val PREF_LAST_CHECK_TIME = "update_last_check_time"
  internal const val PREF_LAST_NOTIFIED_BUILD = "update_last_notified_build"
  /** When the downloaded APK was last given to an install session or the system installer. */
  private const val PREF_HANDOFF_TIME = "update_handoff_time"
  /** How long an APK given to an installer is kept, for the system installer to read. */
  private val HANDOFF_KEEP_MS = TimeUnit.MINUTES.toMillis(30)
  private const val APK_MIME_TYPE = "application/vnd.android.package-archive"
  private const val FILE_PROVIDER_SUFFIX = ".providers.FileProvider"
  private const val APK_FILE_NAME = "sandfly.apk"
  private const val PART_SUFFIX = ".part"
  private const val PROGRESS_INTERVAL_MS = 1_000L
  private const val DOWNLOAD_DIRECTORY = "update"
  /** How long to wait for the shell install before falling back; SandFly usually restarts first. */
  private const val INSTALL_TIMEOUT_SECONDS = 150L
  private val CHECK_INTERVAL_MS = TimeUnit.DAYS.toMillis(1)
  private val DEV_CHECK_INTERVAL_MS = TimeUnit.HOURS.toMillis(1)
  private val POLL_INTERVAL_MS = TimeUnit.MINUTES.toMillis(15)
  // Gives the network time to come up when the service starts at boot.
  private val STARTUP_DELAY_MS = TimeUnit.SECONDS.toMillis(30)
  // Lets the screen that opens be announced before the toast.
  private const val TOAST_AFTER_SCREEN_DELAY_MS = 1500L
  // Settings.ACTION_ACCESSIBILITY_DETAILS_SETTINGS and its permission, which the SDK hides.
  private const val ACTION_ACCESSIBILITY_DETAILS_SETTINGS =
    "android.settings.ACCESSIBILITY_DETAILS_SETTINGS"
  private const val PERMISSION_OPEN_DETAILS =
    "android.permission.OPEN_ACCESSIBILITY_DETAILS_SETTINGS"

  private val mainHandler = Handler(Looper.getMainLooper())
  private val executor = Executors.newSingleThreadExecutor()
  // Downloads have a thread of their own, so a check made meanwhile is answered.
  private val downloadExecutor = Executors.newSingleThreadExecutor()
  private val downloading = AtomicBoolean(false)
  private val installing = AtomicBoolean(false)

  /** Whether an update is downloading or being handed to the installer. */
  @JvmStatic
  val isBusy: Boolean
    get() = downloading.get() || installing.get()
  private var serviceContext: Context? = null

  private val startupCheck = Runnable { serviceContext?.let { checkAutomatically(it, true) } }

  private val periodicCheck =
    object : Runnable {
      override fun run() {
        val context = serviceContext ?: return
        checkAutomatically(context, false)
        mainHandler.postDelayed(this, POLL_INTERVAL_MS)
      }
    }

  /** Starts automatic checks. Called when the service starts. */
  @JvmStatic
  fun startAutomaticChecks(context: Context) {
    serviceContext = context.applicationContext
    // A download interrupted by the process ending leaves its APK behind. An APK just given to an
    // install session or the system installer is kept while the system installer may read it.
    if (!isBusy) {
      val directory = File(context.filesDir, DOWNLOAD_DIRECTORY)
      val handOffTime =
        SharedPreferencesUtils.getSharedPreferences(context).getLong(PREF_HANDOFF_TIME, 0)
      if (keepsHandedOffApk(System.currentTimeMillis(), handOffTime)) {
        directory.listFiles()?.filter { it.name != APK_FILE_NAME }?.forEach { it.deleteRecursively() }
      } else {
        directory.deleteRecursively()
      }
    }
    mainHandler.removeCallbacks(startupCheck)
    mainHandler.removeCallbacks(periodicCheck)
    mainHandler.postDelayed(startupCheck, STARTUP_DELAY_MS)
    mainHandler.postDelayed(periodicCheck, POLL_INTERVAL_MS)
    UnattendedInstall.schedule(context)
  }

  /** Stops automatic checks. Called when the service stops. */
  @JvmStatic
  fun stopAutomaticChecks() {
    mainHandler.removeCallbacks(startupCheck)
    mainHandler.removeCallbacks(periodicCheck)
    serviceContext?.let { UnattendedInstall.cancel(it) }
    serviceContext = null
  }

  /** Sets up the "Check for updates" preference in the main settings screen. */
  @JvmStatic
  fun setUpPreferences(fragment: PreferenceFragmentCompat) {
    val preference =
      fragment.findPreference<Preference>(fragment.getString(R.string.pref_check_for_updates_key))
        ?: return
    preference.summary =
      fragment.getString(
        R.string.summary_pref_check_for_updates_version,
        BuildConfig.SANDFLY_VERSION,
        BuildConfig.COMMIT_COUNT,
      )
    preference.setOnPreferenceClickListener {
      fragment.activity?.let { checkManually(it) }
      true
    }
    // The idle install is scheduled while the service runs.
    fragment
      .findPreference<Preference>(fragment.getString(R.string.pref_auto_install_updates_key))
      ?.setOnPreferenceChangeListener { _, _ ->
        // After the new value is saved.
        mainHandler.post { serviceContext?.let { UnattendedInstall.schedule(it) } }
        true
      }
  }

  private fun isAutomaticCheckEnabled(context: Context): Boolean =
    SharedPreferencesUtils.getBooleanPref(
      SharedPreferencesUtils.getSharedPreferences(context),
      context.resources,
      R.string.pref_auto_update_check_key,
      R.bool.pref_auto_update_check_default,
    )

  /** Returns true if development builds are offered as well as stable releases. */
  @JvmStatic
  fun isDevBuildsEnabled(context: Context): Boolean =
    SharedPreferencesUtils.getBooleanPref(
      SharedPreferencesUtils.getSharedPreferences(context),
      context.resources,
      R.string.pref_dev_builds_key,
      R.bool.pref_dev_builds_default,
    )

  private fun checkAutomatically(context: Context, ignoreInterval: Boolean) {
    if (!isAutomaticCheckEnabled(context)) {
      return
    }
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val now = System.currentTimeMillis()
    val lastCheck = prefs.getLong(PREF_LAST_CHECK_TIME, 0)
    // A clock that moved back also makes a check due.
    val interval = if (isDevBuildsEnabled(context)) DEV_CHECK_INTERVAL_MS else CHECK_INTERVAL_MS
    if (!ignoreInterval && now >= lastCheck && now - lastCheck < interval) {
      return
    }
    executor.execute {
      val update =
        try {
          UpdateChecker.check(context)
        } catch (e: Exception) {
          LogUtils.w(TAG, "Automatic update check failed: %s", e)
          note("Automatic check failed: $e")
          return@execute
        }
      note(checkNote("Automatic check", update))
      prefs.edit().putLong(PREF_LAST_CHECK_TIME, System.currentTimeMillis()).apply()
      discardStaleDownloads(context, update)
      if (update != null) {
        notifyIfNew(context, update)
      }
    }
  }

  /**
   * Deletes what earlier downloads left that no install can use, which otherwise stays until the
   * service starts: a part of a download other than [offered]'s, the update now offered, and an
   * APK given to an installer once its version is installed or 30 minutes have passed. A part of
   * [offered] is kept, for the download to resume. Runs on the download thread, after a download or
   * install that is under way; [done] runs after.
   */
  private fun discardStaleDownloads(
    context: Context,
    offered: UpdateInfo?,
    done: () -> Unit = {},
  ) {
    val appContext = context.applicationContext
    downloadExecutor.execute {
      try {
        if (!isBusy) {
          discardStaleDownloadsNow(appContext, offered)
        }
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Cannot delete old downloads: %s", e)
      } finally {
        done()
      }
    }
  }

  private fun discardStaleDownloadsNow(context: Context, offered: UpdateInfo?) {
    val directory = File(context.filesDir, DOWNLOAD_DIRECTORY)
    val files = directory.listFiles() ?: return
    val part = File(directory, APK_FILE_NAME + PART_SUFFIX)
    val partIdentity = ResumableDownload.storedIdentity(part)
    val keepsPart =
      offered != null &&
        partIdentity != null &&
        partIdentity == ResumableDownload.identity(offered.downloadUrl, offered.size)
    val handOffTime =
      SharedPreferencesUtils.getSharedPreferences(context).getLong(PREF_HANDOFF_TIME, 0)
    for (file in files) {
      val keep =
        when (file.name) {
          part.name,
          part.name + ResumableDownload.INFO_SUFFIX -> keepsPart
          APK_FILE_NAME ->
            keepsHandedOffApk(System.currentTimeMillis(), handOffTime) &&
              !isInstalledVersion(context, file)
          else -> false
        }
      if (!keep) {
        note("Deleted ${file.name} of an earlier download")
        file.deleteRecursively()
      }
    }
  }

  /** Whether [apk] is an APK of this app whose version, or a later one, is installed. */
  private fun isInstalledVersion(context: Context, apk: File): Boolean {
    val info = readArchive(context, apk) ?: return false
    if (info.packageName != context.packageName) {
      return false
    }
    val installed =
      try {
        context.packageManager.getPackageInfo(context.packageName, 0)
      } catch (e: PackageManager.NameNotFoundException) {
        return false
      }
    return PackageInfoCompat.getLongVersionCode(installed) >=
      PackageInfoCompat.getLongVersionCode(info)
  }

  /** After this app was updated, by SandFly or otherwise: deletes the downloads it left. */
  fun onPackageReplaced(context: Context, done: () -> Unit) {
    discardStaleDownloads(context, offered = null, done = done)
  }

  /** Shows the notification for [update] unless it was shown for that build already. */
  internal fun notifyIfNew(context: Context, update: UpdateInfo) {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    if (update.build <= prefs.getInt(PREF_LAST_NOTIFIED_BUILD, 0)) {
      return
    }
    // A notification that Android won't show doesn't count, so the build is still announced
    // once notifications are allowed.
    if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
      LogUtils.w(TAG, "Build %d is available, but notifications are off", update.build)
      return
    }
    prefs.edit().putInt(PREF_LAST_NOTIFIED_BUILD, update.build).apply()
    showNotification(context, update)
  }

  /** Checks now, and offers to install a newer build. */
  @JvmStatic
  fun checkManually(activity: Activity) {
    val context = activity.applicationContext
    toast(context, R.string.update_checking)
    executor.execute {
      val update =
        try {
          UpdateChecker.check(context)
        } catch (e: Exception) {
          LogUtils.w(TAG, "Update check failed: %s", e)
          note("Check failed: $e")
          mainHandler.post { toast(context, R.string.update_check_failed) }
          return@execute
        }
      note(checkNote("Check", update))
      SharedPreferencesUtils.getSharedPreferences(context)
        .edit()
        .putLong(PREF_LAST_CHECK_TIME, System.currentTimeMillis())
        .apply()
      discardStaleDownloads(context, update)
      mainHandler.post {
        when {
          update == null -> toast(context, R.string.update_up_to_date)
          activity.isFinishing || activity.isDestroyed -> showNotification(context, update)
          else -> showUpdateDialog(activity, update)
        }
      }
    }
  }

  private fun notificationText(context: Context, update: UpdateInfo): String =
    if (update.move) {
      context.getString(R.string.update_move_notification_text)
    } else {
      context.getString(R.string.update_notification_text, update.build)
    }

  private fun describe(context: Context, update: UpdateInfo): String =
    (listOf(notificationText(context, update)) + update.changes).joinToString("\n")

  private fun showUpdateDialog(activity: Activity, update: UpdateInfo) {
    val title: String
    val message: String
    if (update.move) {
      title = activity.getString(R.string.update_move_title)
      message = activity.getString(R.string.update_move_dialog_message)
    } else {
      title = activity.getString(R.string.update_dialog_title, update.build)
      message =
        update.changes
          .joinToString("\n")
          .ifEmpty { activity.getString(R.string.update_notification_text, update.build) }
    }
    A11yAlertDialogWrapper.materialDialogBuilder(activity)
      .setTitle(title)
      .setMessage(message)
      .setPositiveButton(R.string.update_dialog_install) { _, _ ->
        install(activity, update.downloadUrl, update.apiDownloadUrl, update.size, update.sha256)
      }
      .setNegativeButton(android.R.string.cancel) { dialog, _ -> dialog.dismiss() }
      .setCancelable(true)
      .create()
      .show()
  }

  private fun showNotification(context: Context, update: UpdateInfo) {
    val intent =
      Intent(context, UpdateReceiver::class.java)
        .setAction(UpdateReceiver.ACTION_INSTALL)
        .putExtra(UpdateReceiver.EXTRA_DOWNLOAD_URL, update.downloadUrl)
        .putExtra(UpdateReceiver.EXTRA_API_DOWNLOAD_URL, update.apiDownloadUrl)
        .putExtra(UpdateReceiver.EXTRA_SIZE, update.size)
        .putExtra(UpdateReceiver.EXTRA_SHA256, update.sha256)
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        0,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    val title =
      context.getString(
        if (update.move) R.string.update_move_title else R.string.update_notification_title
      )
    val text = notificationText(context, update)
    val notification =
      NotificationUtils.createDefaultNotificationBuilder(context)
        .setTicker(title)
        .setContentTitle(title)
        .setContentText(text)
        .setStyle(NotificationCompat.BigTextStyle().bigText(describe(context, update)))
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()
    context.getSystemService(NotificationManager::class.java)?.notify(NOTIFICATION_ID, notification)
  }

  /**
   * Downloads the APK and opens the system install prompt. A build of this app updates it, and
   * SandFly installs as a new app. Anything else is refused, as is a download whose SHA-256 isn't
   * [sha256], when that is given.
   */
  @JvmStatic
  @JvmOverloads
  fun install(
    context: Context,
    downloadUrl: String,
    apiDownloadUrl: String? = null,
    size: Long = -1L,
    sha256: String? = null,
  ) {
    val appContext = context.applicationContext
    // With the Play-installer setting on and Shizuku, the shell installs the update, so SandFly
    // doesn't need permission to install apps itself.
    val throughShizuku = PlayInstaller.isEnabled(appContext) && ShizukuShell.isAllowed()
    if (!throughShizuku && !appContext.packageManager.canRequestPackageInstalls()) {
      val intent =
        Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:" + appContext.packageName),
          )
          .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      try {
        appContext.startActivity(intent)
      } catch (e: ActivityNotFoundException) {
        LogUtils.w(TAG, "Cannot open the install apps setting: %s", e)
      }
      mainHandler.postDelayed(
        { toast(appContext, R.string.update_allow_install, Toast.LENGTH_LONG) },
        TOAST_AFTER_SCREEN_DELAY_MS,
      )
      return
    }
    if (!downloading.compareAndSet(false, true)) {
      toast(appContext, R.string.update_already_downloading)
      return
    }
    // The download's progress and the install prompt are notifications.
    if (context is Activity && !NotificationUtils.hasPostNotificationPermission(appContext)) {
      NotificationUtils.requestPostNotificationPermissionIfNeeded(context)
    }
    toast(appContext, R.string.update_downloading)
    note("Downloading $downloadUrl, $size bytes")
    downloadExecutor.execute {
      try {
        val apk =
          try {
            download(appContext, downloadUrl, apiDownloadUrl, size, sha256).also {
              note("Downloaded ${it.length()} bytes")
            }
          } finally {
            // Set before downloading ends, so that the update counts as busy throughout.
            installing.set(true)
            downloading.set(false)
            cancelProgress(appContext)
          }
        // A committed session's APK is kept, for the system installer if the session fails.
        val committed =
          try {
            installApk(appContext, apk)
          } catch (e: Exception) {
            apk.delete()
            throw e
          }
        if (!committed) {
          apk.delete()
        }
      } catch (e: WrongPackageException) {
        LogUtils.e(TAG, "Refused the update: %s", e.message)
        note("Refused the APK: ${e.message}")
        mainHandler.post { toast(appContext, R.string.update_wrong_package, Toast.LENGTH_LONG) }
      } catch (e: DownloadFailedException) {
        LogUtils.e(TAG, "Cannot download the update: %s", e)
        note("Download failed: $e")
        mainHandler.post { toast(appContext, R.string.update_download_failed) }
      } catch (e: Exception) {
        LogUtils.e(TAG, "Cannot install the update: %s", e)
        note("Install failed: $e")
        mainHandler.post { toast(appContext, R.string.update_install_failed) }
      } finally {
        installing.set(false)
      }
    }
  }

  /**
   * Downloads the APK, showing its progress in a notification. Each attempt resumes what the
   * previous one downloaded, and a part left by a failed download is resumed by the next install of
   * the same build. A watch downloads over its own Wi-Fi when it comes up, not through the phone.
   * A download that doesn't match [sha256], when that is given, is deleted.
   */
  private fun download(
    context: Context,
    url: String,
    apiUrl: String?,
    size: Long,
    sha256: String?,
    showsProgress: Boolean = true,
  ): File {
    // Not the cache directory: with little free storage, Android deletes cache files to make room
    // for the install session, which would delete this APK before it is copied there.
    val directory = File(context.filesDir, DOWNLOAD_DIRECTORY)
    directory.mkdirs()
    val file = File(directory, APK_FILE_NAME)
    file.delete()
    val fast = if (FormFactorUtils.isAndroidWear()) FastNetwork.request(context) else null
    val progress = ProgressNotifier(context, showsProgress)
    val download =
      ResumableDownload(
        File(directory, APK_FILE_NAME + PART_SUFFIX),
        ResumableDownload.identity(url, size),
        size,
        { UpdateChecker.openConnection(context, it, fast?.network) },
        progress::onProgress,
      )
    try {
      DownloadRetry.run { attempt ->
        val attemptUrl = DownloadRetry.urlFor(attempt, url, apiUrl)
        NetworkForeground.run { download.attempt(attemptUrl, attemptUrl == apiUrl) }
      }
      download.finish(file)
      try {
        DownloadRetry.checkSha256(file, sha256)
      } catch (e: IOException) {
        file.delete()
        throw e
      }
      return file
    } catch (e: PermanentDownloadException) {
      download.discard()
      throw DownloadFailedException(e)
    } catch (e: IOException) {
      // The part stays for the next install of this build.
      throw DownloadFailedException(e)
    } finally {
      fast?.release()
    }
  }

  /** Shows the download's percentage and time left, at most once a second. */
  private class ProgressNotifier(private val context: Context, private val shows: Boolean) {
    private val throughput = DownloadThroughput()
    private var shownAt = 0L
    private var shownText: String? = null

    fun onProgress(done: Long, total: Long) {
      val now = SystemClock.elapsedRealtime()
      throughput.add(now, done)
      if (shownText != null && now - shownAt < PROGRESS_INTERVAL_MS) return
      val percent = if (total > 0) DownloadProgress.percent(done, total) else -1
      val text =
        if (percent < 0) {
          ""
        } else {
          throughput.secondsLeft(done, total)?.let {
            context.getString(
              R.string.update_download_progress_time,
              percent,
              CallDurationAnnouncer.formatDuration(DownloadThroughput.roundSecondsLeft(it)),
            )
          } ?: context.getString(R.string.update_download_progress, percent)
        }
      shownAt = now
      if (text == shownText) return
      shownText = text
      if (shows) {
        showProgress(context, percent, text)
      }
    }
  }

  private fun showProgress(context: Context, percent: Int, text: String) {
    if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
    val notification =
      NotificationUtils.createDefaultNotificationBuilder(context)
        .setContentTitle(context.getString(R.string.update_downloading))
        .setContentText(text.ifEmpty { null })
        .setProgress(100, percent.coerceAtLeast(0), percent < 0)
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setSilent(true)
        .build()
    context.getSystemService(NotificationManager::class.java)
      ?.notify(PROGRESS_NOTIFICATION_ID, notification)
  }

  private fun cancelProgress(context: Context) {
    context.getSystemService(NotificationManager::class.java)?.cancel(PROGRESS_NOTIFICATION_ID)
  }

  /** Removes the install prompt's notification for [sessionId]. */
  private fun cancelConfirm(context: Context, sessionId: Int) {
    context.getSystemService(NotificationManager::class.java)
      ?.cancel(sessionId.toString(), CONFIRM_NOTIFICATION_ID)
  }

  /**
   * Shows the install prompt in a notification too, since Android doesn't open it from the
   * background on some devices, such as a watch whose screen went off during the download.
   */
  private fun showConfirmNotification(context: Context, confirmIntent: Intent, sessionId: Int) {
    if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
    // One request code per session, so a newer session's prompt doesn't reuse an older one's.
    val pendingIntent =
      PendingIntent.getActivity(
        context,
        sessionId,
        Intent(confirmIntent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    val title = context.getString(R.string.update_ready_title)
    val notification =
      NotificationUtils.createDefaultNotificationBuilder(context)
        .setTicker(title)
        .setContentTitle(title)
        .setContentText(context.getString(R.string.update_ready_text))
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .setTimeoutAfter(CONFIRM_NOTIFICATION_TIMEOUT_MS)
        .build()
    context.getSystemService(NotificationManager::class.java)
      ?.notify(sessionId.toString(), CONFIRM_NOTIFICATION_ID, notification)
  }

  private class WrongPackageException(message: String) : Exception(message)

  /** The update could not be downloaded, or what was downloaded is not a readable APK. */
  private class DownloadFailedException : Exception {
    constructor(cause: Throwable) : super(cause)

    constructor(message: String) : super(message)
  }

  /**
   * The session for [apkPackage]. On Android 12 and later, an update installs without the system
   * prompt when SandFly is the installer of record, which it is after it installed itself once;
   * otherwise Android still asks. A move installs a new app, which always needs the prompt.
   */
  @VisibleForTesting
  internal fun createInstallSessionParams(
    apkPackage: String,
    kind: AppIdMove.InstallKind,
  ): PackageInstaller.SessionParams =
    PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
      setAppPackageName(apkPackage)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && kind == AppIdMove.InstallKind.UPDATE) {
        setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
      }
    }

  /**
   * Abandons this app's install sessions left by an earlier install that the user didn't confirm,
   * or that the process ended during. Only one install runs at a time, so none of them is in use.
   * Returns the IDs of the sessions abandoned.
   */
  @VisibleForTesting
  internal fun abandonStaleSessions(installer: PackageInstaller): List<Int> {
    val sessions =
      try {
        installer.mySessions
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Cannot list install sessions: %s", e)
        return emptyList()
      }
    val abandoned = ArrayList<Int>()
    for (session in sessions) {
      try {
        // Noted first, as its abort can arrive before this returns.
        abandonedSessions.add(session.sessionId)
        installer.abandonSession(session.sessionId)
        abandoned.add(session.sessionId)
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Cannot abandon install session %d: %s", session.sessionId, e)
      }
    }
    return abandoned
  }

  /**
   * Sessions abandoned for a newer install. Android reports each as aborted, which isn't the user
   * canceling, so no toast is shown for them.
   */
  private val abandonedSessions = SessionIds()
  /** Sessions whose install prompt Android asked to show. */
  private val promptedSessions = SessionIds()
  /** Sessions whose APK was handed to the system installer, once each. */
  private val handedOffSessions = SessionIds()

  /**
   * Whether a session that ended with [status] and [statusMessage] was refused by the system rather
   * than by the user, so the APK goes to the system installer instead: it aborted or failed before
   * any prompt, or the system denied the session, as stock MIUI and HyperOS do. MIUI on Android 10
   * fails the session with STATUS_FAILURE before the prompt, and its message differs between
   * versions. Failures that name a problem with the APK, its storage or the installed app aren't
   * handed over, as the system installer fails the same way.
   */
  @VisibleForTesting
  internal fun shouldHandOffToSystemInstaller(
    status: Int,
    statusMessage: String?,
    userWasPrompted: Boolean,
  ): Boolean =
    when (status) {
      PackageInstaller.STATUS_FAILURE_ABORTED,
      PackageInstaller.STATUS_FAILURE ->
        !userWasPrompted || statusMessage?.contains("permission denied", ignoreCase = true) == true
      else -> false
    }

  private fun note(text: String) {
    ReportNotes.updates.add(text)
  }

  /** An update log note for the result of a check named [kind]. */
  private fun checkNote(kind: String, update: UpdateInfo?): String =
    if (update == null) {
      "$kind: no newer build"
    } else {
      "$kind: build ${update.build}, ${update.downloadUrl}, ${update.size} bytes"
    }

  /** An update log note for a status Android sent for an install session. */
  @VisibleForTesting
  internal fun statusNote(
    sessionId: Int,
    status: Int,
    statusMessage: String?,
    prompted: Boolean,
    unattended: Boolean,
  ): String =
    "Session $sessionId: ${statusName(status)}, message: ${statusMessage ?: "none"}" +
      (if (prompted) ", after the prompt" else ", before any prompt") +
      (if (unattended) ", while idle" else "")

  /** The name of PackageInstaller [status]. */
  @VisibleForTesting
  internal fun statusName(status: Int): String =
    when (status) {
      PackageInstaller.STATUS_PENDING_USER_ACTION -> "STATUS_PENDING_USER_ACTION"
      PackageInstaller.STATUS_SUCCESS -> "STATUS_SUCCESS"
      PackageInstaller.STATUS_FAILURE -> "STATUS_FAILURE"
      PackageInstaller.STATUS_FAILURE_BLOCKED -> "STATUS_FAILURE_BLOCKED"
      PackageInstaller.STATUS_FAILURE_ABORTED -> "STATUS_FAILURE_ABORTED"
      PackageInstaller.STATUS_FAILURE_INVALID -> "STATUS_FAILURE_INVALID"
      PackageInstaller.STATUS_FAILURE_CONFLICT -> "STATUS_FAILURE_CONFLICT"
      PackageInstaller.STATUS_FAILURE_STORAGE -> "STATUS_FAILURE_STORAGE"
      PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> "STATUS_FAILURE_INCOMPATIBLE"
      else -> "status $status"
    }

  /** Whether the APK given to an installer at [handOffTime] is still kept at [now]. */
  @VisibleForTesting
  internal fun keepsHandedOffApk(now: Long, handOffTime: Long): Boolean =
    handOffTime in 1..now && now - handOffTime < HANDOFF_KEEP_MS

  /** Reads [apk] and returns it with what installing it does, refusing an APK of another app. */
  private fun verify(context: Context, apk: File): Pair<PackageInfo, AppIdMove.InstallKind> {
    val info =
      readArchive(context, apk) ?: throw DownloadFailedException("The download is not an APK")
    val kind =
      AppIdMove.installKind(
        info.packageName,
        context.packageName,
        isSameSigner(context, info),
        isSignedBySandFly(info),
      )
    if (kind == AppIdMove.InstallKind.REFUSE) {
      throw WrongPackageException(
        "The APK is ${info.packageName}, and this app is ${context.packageName}"
      )
    }
    return info to kind
  }

  /**
   * Installs [apk]. Returns true when an install session was committed, whose APK is kept for the
   * system installer in case the session fails.
   */
  private fun installApk(context: Context, apk: File, unattended: UpdateInfo? = null): Boolean {
    val (info, kind) = verify(context, apk)
    val apkPackage = info.packageName
    when (kind) {
      AppIdMove.InstallKind.REFUSE -> {}
      AppIdMove.InstallKind.MOVE -> {
        LogUtils.i(TAG, "Installing SandFly")
        mainHandler.post { toast(context, R.string.update_move_installing, Toast.LENGTH_LONG) }
      }
      AppIdMove.InstallKind.UPDATE -> {}
    }
    // An update to this app, with the Play-installer setting on and Shizuku, is installed by the
    // shell so that it keeps recording Google Play as the installer. If that fails, fall back to
    // the normal install.
    if (kind == AppIdMove.InstallKind.UPDATE &&
      PlayInstaller.isEnabled(context) &&
      ShizukuShell.isAllowed()) {
      val installed = CountDownLatch(1)
      val worked = AtomicBoolean(false)
      PlayInstaller.installUpdateAsPlay(
        context,
        apk,
        { ok ->
          worked.set(ok)
          installed.countDown()
        },
      )
      // On success SandFly restarts before this returns, so the await just times out.
      installed.await(INSTALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
      if (worked.get()) {
        return false
      }
      LogUtils.w(TAG, "Installing the update through Shizuku failed; installing normally")
      note("Install through Shizuku failed")
    }
    val installer = context.packageManager.packageInstaller
    // An abandoned session's prompt no longer installs anything.
    for (stale in abandonStaleSessions(installer)) {
      cancelConfirm(context, stale)
    }
    // The session names the APK's app ID: this app's for an update, and the new one for a move,
    // which installs as a new app next to this one.
    val params = createInstallSessionParams(apkPackage, kind)
    val sessionId = installer.createSession(params)
    try {
      installer.openSession(sessionId).use { session ->
        session.openWrite(APK_FILE_NAME, 0, apk.length()).use { output ->
          apk.inputStream().use { it.copyTo(output) }
          session.fsync(output)
        }
        val intent =
          Intent(context, UpdateReceiver::class.java)
            .setAction(UpdateReceiver.ACTION_INSTALL_STATUS)
            .addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            .putExtra(UpdateReceiver.EXTRA_INSTALLED_PACKAGE, apkPackage)
            .putExtra(
              UpdateReceiver.EXTRA_INSTALLED_VERSION,
              PackageInfoCompat.getLongVersionCode(info),
            )
        // An install while the device is idle: what to notify about if it can't finish alone.
        if (unattended != null) {
          intent
            .putExtra(UpdateReceiver.EXTRA_UNATTENDED, true)
            .putExtra(UpdateReceiver.EXTRA_BUILD, unattended.build)
            .putExtra(UpdateReceiver.EXTRA_DOWNLOAD_URL, unattended.downloadUrl)
            .putExtra(UpdateReceiver.EXTRA_API_DOWNLOAD_URL, unattended.apiDownloadUrl)
            .putExtra(UpdateReceiver.EXTRA_SIZE, unattended.size)
            .putExtra(UpdateReceiver.EXTRA_SHA256, unattended.sha256)
        }
        // The installer fills in the status, so the intent must be mutable.
        val flags =
          PendingIntent.FLAG_UPDATE_CURRENT or
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
        val statusIntent = PendingIntent.getBroadcast(context, sessionId, intent, flags)
        notePendingHandOff(context)
        session.commit(statusIntent.intentSender)
      }
    } catch (e: Exception) {
      note("Session $sessionId failed before Android took it: $e")
      installer.abandonSession(sessionId)
      throw e
    }
    val version = PackageInfoCompat.getLongVersionCode(info)
    note("Session $sessionId committed: $apkPackage, version $version, ${apk.length()} bytes")
    return true
  }

  /** Keeps the downloaded APK when the service starts in the next 30 minutes. */
  private fun notePendingHandOff(context: Context) {
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .putLong(PREF_HANDOFF_TIME, System.currentTimeMillis())
      .apply()
  }

  private fun stagedApk(context: Context): File =
    File(File(context.filesDir, DOWNLOAD_DIRECTORY), APK_FILE_NAME)

  private fun deleteStagedApk(context: Context) {
    stagedApk(context).delete()
  }

  /**
   * The system package installer's screen for [apkUri]: the system app that handles
   * ACTION_INSTALL_PACKAGE, else the one that views APKs. Null when there is none.
   */
  @Suppress("DEPRECATION") // ACTION_INSTALL_PACKAGE still opens the system installer.
  private fun systemInstallerIntent(context: Context, apkUri: Uri): Intent? {
    val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
    for (action in listOf(Intent.ACTION_INSTALL_PACKAGE, Intent.ACTION_VIEW)) {
      val intent = Intent(action).setDataAndType(apkUri, APK_MIME_TYPE).addFlags(flags)
      val activity =
        try {
          context.packageManager
            .queryIntentActivities(
              intent,
              PackageManager.MATCH_SYSTEM_ONLY or PackageManager.MATCH_DEFAULT_ONLY,
            )
            .firstNotNullOfOrNull { it.activityInfo?.takeIf { info -> info.exported } }
        } catch (e: RuntimeException) {
          null
        } ?: continue
      return intent.setComponent(ComponentName(activity.packageName, activity.name))
    }
    return null
  }

  /**
   * Hands the APK of [sessionId], which the system refused, to the system package installer, as
   * stock MIUI and HyperOS refuse install sessions of apps they don't allow. The APK is checked
   * again first. Its screen opens, and the install prompt's notification opens it too. Once for
   * each session; returns false if the APK is gone or this session's was handed over already.
   */
  private fun handOffToSystemInstaller(context: Context, sessionId: Int): Boolean {
    val apk = stagedApk(context)
    if (!apk.isFile || !handedOffSessions.add(sessionId)) {
      return false
    }
    downloadExecutor.execute {
      try {
        verify(context, apk)
        val uri =
          FileProvider.getUriForFile(context, context.packageName + FILE_PROVIDER_SUFFIX, apk)
        val intent = systemInstallerIntent(context, uri) ?: throw ActivityNotFoundException()
        notePendingHandOff(context)
        LogUtils.w(TAG, "Handing the update to the system installer, %s", intent.component)
        note("Session $sessionId handed to ${intent.component?.flattenToShortString()}")
        mainHandler.post {
          showConfirmNotification(context, intent, sessionId)
          try {
            context.startActivity(intent)
          } catch (e: RuntimeException) {
            // The notification still opens it.
            LogUtils.e(TAG, "Cannot open the system installer: %s", e)
            note("Cannot open the system installer: $e")
          }
        }
      } catch (e: Throwable) {
        LogUtils.e(TAG, "Cannot hand the update to the system installer: %s", e)
        note("Session $sessionId: cannot hand the APK to the system installer: $e")
        apk.delete()
        mainHandler.post { toast(context, R.string.update_install_failed) }
      }
    }
    return true
  }

  /** Reads the app ID and, where Android can, the signing certificates of a downloaded APK. */
  private fun readArchive(context: Context, apk: File): PackageInfo? {
    val flags =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        PackageManager.GET_SIGNING_CERTIFICATES
      } else {
        0
      }
    return context.packageManager.getPackageArchiveInfo(apk.path, flags)
  }

  /**
   * Returns false only if the APK is known to be signed with a different key than this app. When
   * Android cannot read the APK's certificates, the system still checks the key of an update, and
   * the new app checks the old one's key before it takes any settings.
   */
  private fun isSameSigner(context: Context, info: PackageInfo?): Boolean {
    if (info == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
      return true
    }
    val signers = info.signingInfo?.apkContentsSigners
    if (signers.isNullOrEmpty()) {
      return true
    }
    return signers.all {
      context.packageManager.hasSigningCertificate(
        context.packageName,
        it.toByteArray(),
        PackageManager.CERT_INPUT_RAW_X509,
      )
    }
  }

  /**
   * Returns false only if the APK is known not to be signed with SandFly's key. When Android cannot
   * read the APK's certificates, each app checks the other's key before any settings are shared.
   */
  private fun isSignedBySandFly(info: PackageInfo?): Boolean {
    if (info == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
      return true
    }
    val signers = info.signingInfo?.apkContentsSigners
    if (signers.isNullOrEmpty()) {
      return true
    }
    return signers.all { AppIdMove.sha256Of(it) == AppIdMove.NEW_CERT_SHA256 }
  }

  /**
   * Downloads [update], checks that it is the next build of this app signed with SandFly's key, and
   * installs it without the system prompt, while the device is idle. Returns without installing
   * once [stopped] or the screen turns on. Called on a worker thread.
   */
  @WorkerThread
  internal fun installUnattended(context: Context, update: UpdateInfo, stopped: () -> Boolean) {
    if (installing.get() || !downloading.compareAndSet(false, true)) {
      return
    }
    try {
      val apk =
        try {
          download(
            context,
            update.downloadUrl,
            update.apiDownloadUrl,
            update.size,
            update.sha256,
            showsProgress = false,
          )
        } finally {
          installing.set(true)
          downloading.set(false)
        }
      installVerified(context, apk, update, stopped)
    } finally {
      installing.set(false)
    }
  }

  private fun installVerified(
    context: Context,
    apk: File,
    update: UpdateInfo,
    stopped: () -> Boolean,
  ) {
    try {
      val (info, kind) = verify(context, apk)
      if (
        !UnattendedInstall.isExpectedApk(
          kind == AppIdMove.InstallKind.UPDATE,
          signerHashes(info),
          PackageInfoCompat.getLongVersionCode(info),
          update.build,
          BuildConfig.COMMIT_COUNT,
        )
      ) {
        throw WrongPackageException("The APK isn't build ${update.build} signed by SandFly")
      }
      if (stopped() || UnattendedInstall.isScreenOn(context)) {
        apk.delete()
        return
      }
      LogUtils.i(TAG, "Installing build %d while the device is idle", update.build)
      if (!installApk(context, apk, update)) {
        apk.delete()
      }
    } catch (e: Exception) {
      apk.delete()
      throw e
    }
  }

  /** The SHA-256 of each certificate [info] is signed with, or null where Android can't tell. */
  private fun signerHashes(info: PackageInfo): List<String>? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
      return null
    }
    return info.signingInfo?.apkContentsSigners?.map { AppIdMove.sha256Of(it) }.orEmpty()
  }

  /**
   * After an install while the device was idle ended with [status] instead of installing: abandons
   * a session that needs the user, which Android can't ask while the screen is off, and leaves the
   * update's notification as an automatic check does.
   */
  private fun onUnattendedStatus(context: Context, intent: Intent, status: Int, sessionId: Int) {
    if (status == PackageInstaller.STATUS_SUCCESS) {
      deleteStagedApk(context)
      return
    }
    if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
      abandonedSessions.add(sessionId)
      try {
        context.packageManager.packageInstaller.abandonSession(sessionId)
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Cannot abandon install session %d: %s", sessionId, e)
      }
    } else if (abandonedSessions.remove(sessionId)) {
      return
    }
    LogUtils.w(
      TAG,
      "The install while idle ended with status %d: %s",
      status,
      intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE),
    )
    deleteStagedApk(context)
    val url = intent.getStringExtra(UpdateReceiver.EXTRA_DOWNLOAD_URL) ?: return
    notifyIfNew(
      context,
      UpdateInfo(
        build = intent.getIntExtra(UpdateReceiver.EXTRA_BUILD, 0),
        downloadUrl = url,
        changes = emptyList(),
        apiDownloadUrl = intent.getStringExtra(UpdateReceiver.EXTRA_API_DOWNLOAD_URL),
        size = intent.getLongExtra(UpdateReceiver.EXTRA_SIZE, -1L),
        sha256 = intent.getStringExtra(UpdateReceiver.EXTRA_SHA256),
      ),
    )
  }

  /** Handles a status update from the install session. */
  fun onInstallStatus(context: Context, intent: Intent) {
    val appContext = context.applicationContext
    val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
    val sessionId = intent.getIntExtra(PackageInstaller.EXTRA_SESSION_ID, -1)
    val statusMessage = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
    note(
      statusNote(
        sessionId,
        status,
        statusMessage,
        promptedSessions.contains(sessionId),
        intent.getBooleanExtra(UpdateReceiver.EXTRA_UNATTENDED, false),
      )
    )
    if (intent.getBooleanExtra(UpdateReceiver.EXTRA_UNATTENDED, false)) {
      onUnattendedStatus(appContext, intent, status, sessionId)
      return
    }
    when (status) {
      PackageInstaller.STATUS_PENDING_USER_ACTION -> {
        promptedSessions.add(sessionId)
        val confirmIntent =
          IntentCompat.getParcelableExtra(intent, Intent.EXTRA_INTENT, Intent::class.java)
        if (confirmIntent == null) {
          note("Session $sessionId: no install prompt")
          if (!handOffToSystemInstaller(appContext, sessionId)) {
            deleteStagedApk(appContext)
            toast(appContext, R.string.update_install_failed)
          }
          return
        }
        showConfirmNotification(appContext, confirmIntent, sessionId)
        try {
          appContext.startActivity(confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: ActivityNotFoundException) {
          // Some MIUI versions have no install prompt for sessions.
          LogUtils.e(TAG, "Cannot open the install prompt: %s", e)
          note("Session $sessionId: cannot open the install prompt: $e")
          cancelConfirm(appContext, sessionId)
          if (!handOffToSystemInstaller(appContext, sessionId)) {
            deleteStagedApk(appContext)
            toast(appContext, R.string.update_install_failed)
          }
        }
      }
      // For an update, the system stops Backtalk to replace it, and restarts the service if it
      // was on. A move installs a new app, and this one keeps running until that one is on.
      PackageInstaller.STATUS_SUCCESS -> {
        cancelConfirm(appContext, sessionId)
        deleteStagedApk(appContext)
        val installed = intent.getStringExtra(UpdateReceiver.EXTRA_INSTALLED_PACKAGE)
        if (installed != null && installed != appContext.packageName) {
          onMoved(appContext, installed)
        }
      }
      PackageInstaller.STATUS_FAILURE_ABORTED -> {
        cancelConfirm(appContext, sessionId)
        // The APK of an abandoned session's install is that of the newer install.
        if (abandonedSessions.remove(sessionId)) {
          return
        }
        // Some installers report an abort after the install finished. Stay quiet if the
        // installed version is already the one this session was installing.
        if (isInstalled(appContext, intent)) {
          deleteStagedApk(appContext)
          return
        }
        if (
          shouldHandOffToSystemInstaller(status, statusMessage, promptedSessions.contains(sessionId))
            && handOffToSystemInstaller(appContext, sessionId)
        ) {
          LogUtils.w(TAG, "The system aborted the install session: %s", statusMessage)
          return
        }
        deleteStagedApk(appContext)
        toast(appContext, R.string.update_install_canceled)
      }
      else -> {
        cancelConfirm(appContext, sessionId)
        LogUtils.e(TAG, "Install failed with status %d: %s", status, statusMessage)
        if (
          shouldHandOffToSystemInstaller(status, statusMessage, promptedSessions.contains(sessionId))
            && handOffToSystemInstaller(appContext, sessionId)
        ) {
          return
        }
        deleteStagedApk(appContext)
        toast(appContext, R.string.update_install_failed)
      }
    }
  }

  /** Returns true if the APK that the install session was installing is already installed. */
  private fun isInstalled(context: Context, intent: Intent): Boolean {
    val packageName = intent.getStringExtra(UpdateReceiver.EXTRA_INSTALLED_PACKAGE) ?: return false
    val version = intent.getLongExtra(UpdateReceiver.EXTRA_INSTALLED_VERSION, -1L)
    if (version < 0) {
      return false
    }
    return try {
      val current = context.packageManager.getPackageInfo(packageName, 0)
      PackageInfoCompat.getLongVersionCode(current) >= version
    } catch (e: PackageManager.NameNotFoundException) {
      false
    }
  }

  /** Opens the accessibility settings for the newly installed SandFly, so the user turns it on. */
  private fun onMoved(context: Context, packageName: String) {
    LogUtils.i(TAG, "Installed SandFly, %s", packageName)
    val component = ComponentName(packageName, AppIdMove.SERVICE_CLASS)
    val intents = buildList {
      // The screen for a single service is on Android 12 and later, but Android lets only the
      // system installer open it. Some phones may grant it, so try it when it is granted.
      if (
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
          context.checkSelfPermission(PERMISSION_OPEN_DETAILS) == PackageManager.PERMISSION_GRANTED
      ) {
        add(
          Intent(ACTION_ACCESSIBILITY_DETAILS_SETTINGS)
            .putExtra(Intent.EXTRA_COMPONENT_NAME, component.flattenToString())
        )
      }
      // Otherwise the accessibility settings open, and Pixel phones highlight the new app.
      add(
        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).also {
          PreferenceSettingsUtils.attachSettingsHighlightBundle(it, component)
        }
      )
    }
    for (intent in intents) {
      try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        break
      } catch (e: ActivityNotFoundException) {
        LogUtils.w(TAG, "Cannot open %s: %s", intent.action, e)
      } catch (e: SecurityException) {
        LogUtils.w(TAG, "Cannot open %s: %s", intent.action, e)
      }
    }
    mainHandler.postDelayed(
      { toast(context, R.string.update_move_turn_on, Toast.LENGTH_LONG) },
      TOAST_AFTER_SCREEN_DELAY_MS,
    )
  }

  private fun toast(context: Context, @StringRes message: Int, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(context, message, duration).show()
  }
}
