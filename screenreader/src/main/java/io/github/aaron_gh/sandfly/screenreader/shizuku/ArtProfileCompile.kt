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

package io.github.aaron_gh.sandfly.screenreader.shizuku

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import androidx.annotation.VisibleForTesting
import androidx.profileinstaller.ProfileInstaller
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.BuildConfig
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.util.concurrent.Executor
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

/**
 * Compiles SandFly with its ART profile through Shizuku or root, once for each build, as Android
 * does by itself only later, while the device is idle and charging. The profile that the build
 * brings is written first, so that the compile covers the code SandFly uses at once. A compile that
 * fails isn't tried again by itself for the same build.
 *
 * Everything here runs on the main thread, except writing the profile.
 */
object ArtProfileCompile {
  private const val TAG = "ArtProfileCompile"

  /** The build number SandFly was last compiled for. */
  @VisibleForTesting const val PREF_COMPILED_BUILD = "art_profile_compiled_build"

  /** How long after Shizuku allows SandFly the compile starts, so that it doesn't slow startup. */
  private const val AUTO_DELAY_MS = 30_000L

  private val mainHandler = Handler(Looper.getMainLooper())
  /** Writes the profile, and ends its thread when idle. */
  private val profileExecutor =
    ThreadPoolExecutor(1, 1, 5L, TimeUnit.SECONDS, LinkedBlockingQueue()) { Thread(it, TAG) }
      .apply { allowCoreThreadTimeOut(true) }
  private var running = false
  private var autoContext: Context? = null
  private val autoCompile = Runnable {
    val context = autoContext ?: return@Runnable
    autoContext = null
    if (!needsCompile(prefs(context), BuildConfig.COMMIT_COUNT) || !ShizukuShell.isAllowed()) {
      return@Runnable
    }
    compile(context) { worked ->
      LogUtils.i(TAG, "Compiled for build %d: %b", BuildConfig.COMMIT_COUNT, worked)
      // Tried once for this build, as Android compiles it later anyway.
      markCompiled(context)
    }
  }

  /**
   * Shizuku runs and allows SandFly: compiles SandFly after a while unless it was compiled for this
   * build.
   */
  @JvmStatic
  fun onShizukuAllowed(context: Context) {
    val appContext = context.applicationContext
    if (!needsCompile(prefs(appContext), BuildConfig.COMMIT_COUNT)) return
    autoContext = appContext
    mainHandler.removeCallbacks(autoCompile)
    mainHandler.postDelayed(autoCompile, AUTO_DELAY_MS)
  }

  /** Stops a compile that hasn't started yet, when the service stops. */
  @JvmStatic
  fun cancel() {
    mainHandler.removeCallbacks(autoCompile)
    autoContext = null
  }

  /** Whether SandFly can be compiled this way: with Shizuku or root, which [ShizukuShell] uses. */
  @JvmStatic fun isAvailable(context: Context): Boolean = ShizukuShell.isAvailable(context)

  @VisibleForTesting
  @JvmStatic
  fun needsCompile(prefs: SharedPreferences, build: Int): Boolean =
    prefs.getInt(PREF_COMPILED_BUILD, -1) != build

  /**
   * Writes the profile and compiles SandFly with it. [onDone] gets on the main thread whether it
   * worked, and false at once while a compile runs.
   */
  @JvmStatic
  fun compile(context: Context, onDone: (Boolean) -> Unit) {
    val appContext = context.applicationContext
    val packageName = appContext.packageName
    if (running || ShizukuCommand.COMPILE_SPEED_PROFILE.shellCommand(packageName) == null) {
      onDone(false)
      return
    }
    running = true
    val compileNow = Runnable {
      ShizukuShell.run(appContext, ShizukuCommand.COMPILE_SPEED_PROFILE, packageName) { worked ->
        running = false
        if (worked) markCompiled(appContext)
        onDone(worked)
      }
    }
    try {
      profileExecutor.execute {
        try {
          // Synchronous: the results go to the callback through the given executor, at once.
          ProfileInstaller.writeProfile(appContext, Executor { it.run() }, profileResults)
        } catch (e: Throwable) {
          // The compile still uses the profile Android collected while SandFly ran.
          LogUtils.w(TAG, "Could not write the profile: %s", e)
        }
        mainHandler.post(compileNow)
      }
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Could not start writing the profile: %s", e)
      mainHandler.post(compileNow)
    }
  }

  private val profileResults =
    object : ProfileInstaller.DiagnosticsCallback {
      override fun onDiagnosticReceived(code: Int, data: Any?) {}

      override fun onResultReceived(code: Int, data: Any?) {
        LogUtils.d(TAG, "Profile written: result %d", code)
      }
    }

  private fun markCompiled(context: Context) {
    prefs(context).edit().putInt(PREF_COMPILED_BUILD, BuildConfig.COMMIT_COUNT).apply()
  }

  private fun prefs(context: Context): SharedPreferences =
    SharedPreferencesUtils.getSharedPreferences(context)
}
