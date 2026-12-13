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

package io.github.aaron_gh.sandfly.screenreader.report

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.annotation.MainThread
import androidx.annotation.VisibleForTesting
import androidx.annotation.WorkerThread
import androidx.core.content.FileProvider
import androidx.core.content.edit
import androidx.fragment.app.Fragment
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.BuildConfig
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.material.A11yAlertDialogWrapper
import java.io.File
import java.lang.ref.WeakReference
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

/**
 * Help and feedback > Share log: writes the log that Send feedback includes with Include SandFly
 * log to a text file in the cache, after SandFly's version and the device, and opens the Android
 * share sheet with it. Only the newest file is kept.
 */
object LogSharer {
  private const val TAG = "LogSharer"

  /** The cache directory of the file, as file_paths.xml shares it. */
  @VisibleForTesting const val DIRECTORY = "shared_logs"

  private const val AUTHORITY = BuildConfig.APPLICATION_ID + ".providers.FileProvider"
  private const val NOTE_SHOWN_KEY = "share_log_note_shown"

  // One thread at most, which ends when idle.
  private val executor = ThreadPoolExecutor(0, 1, 30, TimeUnit.SECONDS, LinkedBlockingQueue())
  private val mainHandler = Handler(Looper.getMainLooper())

  // While the log is read and written. Taps on Share log until then are ignored.
  private var preparing = false

  /** Shares the log from [fragment], after a note on what the log holds the first time. */
  @MainThread
  @JvmStatic
  fun share(fragment: Fragment) {
    if (preparing) return
    val context = fragment.requireContext()
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    if (prefs.getBoolean(NOTE_SHOWN_KEY, false)) {
      prepare(fragment)
      return
    }
    A11yAlertDialogWrapper.materialDialogBuilder(fragment.requireActivity())
      .setTitle(R.string.title_pref_share_log)
      .setMessage(R.string.share_log_note)
      .setPositiveButton(R.string.script_share) { _, _ ->
        prefs.edit { putBoolean(NOTE_SHOWN_KEY, true) }
        if (fragment.isAdded) prepare(fragment)
      }
      .setNegativeButton(android.R.string.cancel) { dialog, _ -> dialog.dismiss() }
      .setCancelable(true)
      .create()
      .show()
  }

  private fun prepare(fragment: Fragment) {
    val appContext = fragment.requireContext().applicationContext
    preparing = true
    fragment.view?.announceForAccessibility(appContext.getString(R.string.share_log_preparing))
    // The fragment can close while the log is read; it isn't kept for that.
    val shownFragment = WeakReference(fragment)
    executor.execute {
      val uri =
        try {
          write(appContext, ProblemReportSender.logForSharing(appContext))
        } catch (e: Throwable) {
          // Building the log copies up to 400,000 characters several times, which can run out of
          // memory on a small device.
          LogUtils.e(TAG, "Log not shared: %s", e)
          null
        }
      mainHandler.post {
        preparing = false
        val shown = shownFragment.get()?.takeIf { it.isAdded }
        if (uri == null) {
          Toast.makeText(appContext, R.string.share_log_failed, Toast.LENGTH_LONG).show()
        } else if (shown != null) {
          send(shown, uri)
        }
      }
    }
  }

  /** Writes [log] after the version and the device to a new file, and gives its address. */
  @WorkerThread
  private fun write(context: Context, log: String?): Uri? {
    if (log.isNullOrBlank()) return null
    val text =
      text(ProblemReportSender.versionText(), ProblemReportSender.deviceInformation(), log)
    val file = writeFile(File(context.cacheDir, DIRECTORY), Date(), text) ?: return null
    return FileProvider.getUriForFile(context, AUTHORITY, file)
  }

  /** Writes [text] to a file in [dir], named after [date], in place of the files there before. */
  @VisibleForTesting
  @WorkerThread
  internal fun writeFile(dir: File, date: Date, text: String): File? {
    if (!dir.isDirectory && !dir.mkdirs()) return null
    dir.listFiles().orEmpty().forEach { it.deleteRecursively() }
    return File(dir, fileName(date)).apply { writeText(text) }
  }

  @VisibleForTesting
  internal fun fileName(date: Date): String =
    "sandfly-log-" + SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(date) + ".txt"

  @VisibleForTesting
  internal fun text(version: String, device: List<String>, log: String): String =
    (listOf(version) + device).joinToString("\n") + "\n\n" + log

  private fun send(fragment: Fragment, uri: Uri) {
    val send =
      Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    send.clipData = ClipData.newRawUri("", uri)
    try {
      fragment.startActivity(Intent.createChooser(send, /* title= */ null))
    } catch (e: ActivityNotFoundException) {
      Toast.makeText(fragment.requireContext(), R.string.share_log_failed, Toast.LENGTH_LONG).show()
    }
  }
}
