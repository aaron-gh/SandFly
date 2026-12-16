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
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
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
  private const val MAX_ABANDONED_SESSIONS = 8
  /** The install prompt's notification goes away after this, in case the update was installed. */
  private val CONFIRM_NOTIFICATION_TIMEOUT_MS = TimeUnit.MINUTES.toMillis(10)
  internal const val PREF_LAST_CHECK_TIME = "update_last_check_time"
  internal const val PREF_LAST_NOTIFIED_BUILD = "update_last_notified_build"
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
    // A download interrupted by the process ending leaves its APK behind.
    if (!isBusy) {
      File(context.filesDir, DOWNLOAD_DIRECTORY).deleteRecursively()
    }
    mainHandler.removeCallbacks(startupCheck)
    mainHandler.removeCallbacks(periodicCheck)
    mainHandler.postDelayed(startupCheck, STARTUP_DELAY_MS)
    mainHandler.postDelayed(periodicCheck, POLL_INTERVAL_MS)
  }

  /** Stops automatic checks. Called when the service stops. */
  @JvmStatic
  fun stopAutomaticChecks() {
    mainHandler.removeCallbacks(startupCheck)
    mainHandler.removeCallbacks(periodicCheck)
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
          return@execute
        }
      prefs.edit().putLong(PREF_LAST_CHECK_TIME, System.currentTimeMillis()).apply()
      if (update != null && update.build > prefs.getInt(PREF_LAST_NOTIFIED_BUILD, 0)) {
        // A notification that Android won't show doesn't count, so the build is still announced
        // once notifications are allowed.
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
          LogUtils.w(TAG, "Build %d is available, but notifications are off", update.build)
          return@execute
        }
        prefs.edit().putInt(PREF_LAST_NOTIFIED_BUILD, update.build).apply()
        showNotification(context, update)
      }
    }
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
          mainHandler.post { toast(context, R.string.update_check_failed) }
          return@execute
        }
      SharedPreferencesUtils.getSharedPreferences(context)
        .edit()
        .putLong(PREF_LAST_CHECK_TIME, System.currentTimeMillis())
        .apply()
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
        install(activity, update.downloadUrl, update.apiDownloadUrl, update.size)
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
   * SandFly installs as a new app. Anything else is refused.
   */
  @JvmStatic
  @JvmOverloads
  fun install(
    context: Context,
    downloadUrl: String,
    apiDownloadUrl: String? = null,
    size: Long = -1L,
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
    downloadExecutor.execute {
      try {
        val apk =
          try {
            download(appContext, downloadUrl, apiDownloadUrl, size)
          } finally {
            // Set before downloading ends, so that the update counts as busy throughout.
            installing.set(true)
            downloading.set(false)
            cancelProgress(appContext)
          }
        try {
          installApk(appContext, apk)
        } finally {
          apk.delete()
        }
      } catch (e: WrongPackageException) {
        LogUtils.e(TAG, "Refused the update: %s", e.message)
        mainHandler.post { toast(appContext, R.string.update_wrong_package, Toast.LENGTH_LONG) }
      } catch (e: DownloadFailedException) {
        LogUtils.e(TAG, "Cannot download the update: %s", e)
        mainHandler.post { toast(appContext, R.string.update_download_failed) }
      } catch (e: Exception) {
        LogUtils.e(TAG, "Cannot install the update: %s", e)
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
   */
  private fun download(context: Context, url: String, apiUrl: String?, size: Long): File {
    // Not the cache directory: with little free storage, Android deletes cache files to make room
    // for the install session, which would delete this APK before it is copied there.
    val directory = File(context.filesDir, DOWNLOAD_DIRECTORY)
    directory.mkdirs()
    val file = File(directory, APK_FILE_NAME)
    file.delete()
    val fast = if (FormFactorUtils.isAndroidWear()) FastNetwork.request(context) else null
    val progress = ProgressNotifier(context)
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
  private class ProgressNotifier(private val context: Context) {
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
      showProgress(context, percent, text)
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
  private val abandonedSessions = LinkedHashSet<Int>()

  private fun rememberAbandoned(sessionId: Int) {
    synchronized(abandonedSessions) {
      abandonedSessions.add(sessionId)
      while (abandonedSessions.size > MAX_ABANDONED_SESSIONS) {
        abandonedSessions.remove(abandonedSessions.first())
      }
    }
  }

  private fun forgetAbandoned(sessionId: Int): Boolean =
    synchronized(abandonedSessions) { abandonedSessions.remove(sessionId) }

  private fun installApk(context: Context, apk: File) {
    val info =
      readArchive(context, apk) ?: throw DownloadFailedException("The download is not an APK")
    val apkPackage = info.packageName
    val kind =
      AppIdMove.installKind(
        apkPackage,
        context.packageName,
        isSameSigner(context, info),
        isSignedBySandFly(info),
      )
    when (kind) {
      AppIdMove.InstallKind.REFUSE ->
        throw WrongPackageException("The APK is $apkPackage, and this app is ${context.packageName}")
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
        return
      }
      LogUtils.w(TAG, "Installing the update through Shizuku failed; installing normally")
    }
    val installer = context.packageManager.packageInstaller
    // An abandoned session's prompt no longer installs anything.
    for (stale in abandonStaleSessions(installer)) {
      rememberAbandoned(stale)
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
        // The installer fills in the status, so the intent must be mutable.
        val flags =
          PendingIntent.FLAG_UPDATE_CURRENT or
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
        val statusIntent = PendingIntent.getBroadcast(context, sessionId, intent, flags)
        session.commit(statusIntent.intentSender)
      }
    } catch (e: Exception) {
      installer.abandonSession(sessionId)
      throw e
    }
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

  /** Handles a status update from the install session. */
  fun onInstallStatus(context: Context, intent: Intent) {
    val appContext = context.applicationContext
    val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
    val sessionId = intent.getIntExtra(PackageInstaller.EXTRA_SESSION_ID, -1)
    when (status) {
      PackageInstaller.STATUS_PENDING_USER_ACTION -> {
        val confirmIntent =
          IntentCompat.getParcelableExtra(intent, Intent.EXTRA_INTENT, Intent::class.java)
        if (confirmIntent == null) {
          toast(appContext, R.string.update_install_failed)
          return
        }
        showConfirmNotification(appContext, confirmIntent, sessionId)
        try {
          appContext.startActivity(confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: ActivityNotFoundException) {
          LogUtils.e(TAG, "Cannot open the install prompt: %s", e)
          toast(appContext, R.string.update_install_failed)
        }
      }
      // For an update, the system stops Backtalk to replace it, and restarts the service if it
      // was on. A move installs a new app, and this one keeps running until that one is on.
      PackageInstaller.STATUS_SUCCESS -> {
        cancelConfirm(appContext, sessionId)
        val installed = intent.getStringExtra(UpdateReceiver.EXTRA_INSTALLED_PACKAGE)
        if (installed != null && installed != appContext.packageName) {
          onMoved(appContext, installed)
        }
      }
      PackageInstaller.STATUS_FAILURE_ABORTED -> {
        cancelConfirm(appContext, sessionId)
        // Some installers report an abort after the install finished. Stay quiet if the
        // installed version is already the one this session was installing.
        if (!forgetAbandoned(sessionId) && !isInstalled(appContext, intent)) {
          toast(appContext, R.string.update_install_canceled)
        }
      }
      else -> {
        cancelConfirm(appContext, sessionId)
        LogUtils.e(
          TAG,
          "Install failed with status %d: %s",
          status,
          intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE),
        )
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
