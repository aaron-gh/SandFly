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
import android.content.pm.PackageManager
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.core.content.edit
import androidx.core.content.pm.PackageInfoCompat
import androidx.core.util.Consumer
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.io.File

/**
 * Changes the package Android records as having installed SandFly. Some apps, such as some banking
 * apps, turn off accessibility services that Android records as installed from anywhere but Google
 * Play, which stops a blind user who installed SandFly from a release using it. At the user's
 * choice, and only for SandFly itself, this records Google Play as the installer so those apps keep
 * working.
 *
 * Android only lets the installer be recorded when an app is installed, and only by the shell or
 * the system, so SandFly reinstalls its own APK through Shizuku, naming Google Play. The app is the
 * same one the user installed; only what apps are told about where it came from changes. Reinstall-
 * ing restarts SandFly, so speech stops for a moment. The in-app updater installs updates through
 * Shizuku whenever Shizuku allows SandFly, naming Google Play while this is on, so an update keeps
 * the recorded installer.
 */
object PlayInstaller {
  private const val TAG = "PlayInstaller"

  /** Google Play's package, which apps look for when they check the installer. */
  const val PLAY = "com.android.vending"

  /** The real installer, kept so that turning the setting off puts it back. */
  private const val PREF_REAL_INSTALLER = "real_installer"

  /** Whether the user wants Google Play recorded, kept so SandFly can restore it after a reset. */
  private const val PREF_WANTED = "play_installer_wanted"

  /**
   * The build that SandFly last reinstalled itself in to record Google Play, so that a reinstall
   * after which Android still doesn't record it isn't repeated at every start. Each reinstall
   * restarts SandFly, and each start reinstalled it again.
   */
  private const val PREF_REINSTALLED_BUILD = "play_installer_reinstalled_build"

  /** Whether SandFly has tried to restore the installer this run, so it does so at most once. */
  @Volatile private var reapplied = false

  /** Whether Android records Google Play as SandFly's installer now. */
  fun isPlay(context: Context): Boolean = installer(context) == PLAY

  /**
   * Whether the user has turned the setting on, whatever the installer reads now. Until the setting
   * is changed, it is on when Google Play is recorded as the installer, as after an install from
   * sandfly.dev/install with Appear installed from Google Play, and that is kept so that an update
   * that drops it doesn't turn the setting off.
   */
  fun isWanted(context: Context): Boolean {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    if (prefs.contains(PREF_WANTED)) {
      return prefs.getBoolean(PREF_WANTED, false)
    }
    val play = isPlay(context)
    if (play) {
      prefs.edit { putBoolean(PREF_WANTED, true) }
    }
    return play
  }

  /**
   * Whether SandFly reinstalled this build through Shizuku to record Google Play, and Android still
   * records another installer. On some phones Android doesn't keep the installer the reinstall
   * names, and SandFly doesn't reinstall again until the next build.
   */
  fun isReinstalledWithoutPlay(context: Context): Boolean {
    val appContext = context.applicationContext
    return isWanted(appContext) &&
      !isPlay(appContext) &&
      ShizukuShell.isAllowed() &&
      SharedPreferencesUtils.getSharedPreferences(appContext).getLong(PREF_REINSTALLED_BUILD, -1L) ==
        build(appContext)
  }

  @Suppress("DEPRECATION") // getInstallerPackageName is the only way before Android 11.
  private fun installer(context: Context): String? =
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
      } else {
        context.packageManager.getInstallerPackageName(context.packageName)
      }
    } catch (e: RuntimeException) {
      null
    }

  /** The adb command that a user without Shizuku can run themselves to do the same thing. */
  fun command(context: Context, play: Boolean): String =
    if (play) "adb install -r -i $PLAY sandfly.apk" else "adb install -r sandfly.apk"

  /**
   * Reinstalls SandFly through Shizuku so that Android records Google Play as the installer, or
   * the real one again. [onDone] gets whether it worked, and false at once without Shizuku. The
   * real installer is kept the first time, so that turning the setting off restores it.
   *
   * SandFly restarts during the reinstall, so [onDone] may not run; the setting reads the result
   * the next time it is shown.
   */
  fun set(context: Context, play: Boolean, onDone: Consumer<Boolean>) {
    val appContext = context.applicationContext
    val prefs = SharedPreferencesUtils.getSharedPreferences(appContext)
    if (play && !isPlay(appContext)) {
      prefs.edit { putString(PREF_REAL_INSTALLER, installer(appContext).orEmpty()) }
    }
    // Kept before the reinstall, which restarts SandFly, so the choice survives and can be
    // restored after an update or a reset.
    prefs.edit(commit = true) {
      putBoolean(PREF_WANTED, play)
      if (play) putLong(PREF_REINSTALLED_BUILD, build(appContext))
    }
    install(appContext, target(appContext, play)) { worked ->
      // The reinstall restarts SandFly when it works, so this runs mostly when it failed. A failed
      // one doesn't count as done for this build.
      if (!worked) forgetReinstall(appContext)
      onDone.accept(worked)
    }
  }

  /**
   * Restores Google Play as the installer if the user wants it and it isn't recorded now, which
   * happens after an update that Shizuku couldn't do. Does nothing, and never prompts, unless
   * Shizuku already allows SandFly. Runs at most once per build, since the reinstall restarts
   * SandFly and this runs again then: on some phones, Android doesn't record Google Play.
   */
  fun reapplyIfNeeded(context: Context) {
    val appContext = context.applicationContext
    if (reapplied || !isWanted(appContext) || isPlay(appContext) || !ShizukuShell.isAllowed()) {
      return
    }
    reapplied = true
    val prefs = SharedPreferencesUtils.getSharedPreferences(appContext)
    val build = build(appContext)
    if (prefs.getLong(PREF_REINSTALLED_BUILD, -1L) == build) {
      Log.w(TAG, "Installer is ${installer(appContext)} after reinstalling build $build; not again")
      return
    }
    // Kept before the reinstall, which restarts SandFly before it returns.
    prefs.edit(commit = true) { putLong(PREF_REINSTALLED_BUILD, build) }
    install(appContext, PLAY) { worked ->
      LogUtils.i(TAG, "Restored Google Play as the installer: %s", worked)
      // A failed reinstall doesn't restart SandFly, so trying again at the next start can't loop.
      if (!worked) forgetReinstall(appContext)
    }
  }

  private fun forgetReinstall(context: Context) {
    SharedPreferencesUtils.getSharedPreferences(context).edit { remove(PREF_REINSTALLED_BUILD) }
  }

  /**
   * Installs a downloaded update [apk] through Shizuku. The shell's install is an adb install, which
   * Android's developer verification doesn't check, so an update installs where SandFly's own
   * install would be refused. Records Google Play as the installer while the setting is on, and
   * otherwise the installer recorded now. [onDone] gets whether it worked. Used only when Shizuku
   * allows SandFly.
   */
  fun installUpdate(context: Context, apk: File, onDone: Consumer<Boolean>) {
    val appContext = context.applicationContext
    val descriptor =
      try {
        ParcelFileDescriptor.open(apk, ParcelFileDescriptor.MODE_READ_ONLY)
      } catch (e: Exception) {
        onDone.accept(false)
        return
      }
    ShizukuShell.install(
      appContext,
      listOf(descriptor),
      listOf(apk.length()),
      appContext.packageName,
      updateInstaller(appContext),
    ) { worked -> onDone.accept(worked) }
  }

  /**
   * The installer an update through Shizuku records: Google Play while the setting is on, and
   * otherwise the one recorded now, or SandFly itself, as its own install records, when there is
   * none or it is Google Play.
   */
  private fun updateInstaller(context: Context): String {
    if (isEnabled(context)) {
      return PLAY
    }
    return installer(context)?.takeIf { it.isNotEmpty() && it != PLAY } ?: context.packageName
  }

  /**
   * Whether the setting is on, so that the in-app updater installs updates through Shizuku. It
   * follows the user's choice, not the installer now, so an update restores Google Play even if a
   * reset dropped it.
   */
  fun isEnabled(context: Context): Boolean = isWanted(context)

  /** Reinstalls SandFly's own APKs through Shizuku, recording [installer]. */
  private fun install(context: Context, installer: String, onDone: (Boolean) -> Unit) {
    val apks = apkFiles(context)
    if (apks.isEmpty()) {
      onDone(false)
      return
    }
    val descriptors =
      try {
        apks.map { ParcelFileDescriptor.open(it, ParcelFileDescriptor.MODE_READ_ONLY) }
      } catch (e: Exception) {
        onDone(false)
        return
      }
    ShizukuShell.install(context, descriptors, apks.map { it.length() }, context.packageName, installer, onDone)
  }

  /** SandFly's installed APKs: the base, and the splits if the release has any. */
  private fun apkFiles(context: Context): List<File> {
    val info = context.applicationInfo
    val paths = mutableListOf(info.sourceDir)
    info.splitSourceDirs?.let { paths.addAll(it) }
    return paths.filterNotNull().map { File(it) }.filter { it.exists() }
  }

  /** SandFly's build number, which changes with each update. */
  private fun build(context: Context): Long =
    try {
      PackageInfoCompat.getLongVersionCode(
        context.packageManager.getPackageInfo(context.packageName, 0)
      )
    } catch (e: PackageManager.NameNotFoundException) {
      -1L
    }

  /** The installer to record: Google Play, or the real one kept before, or SandFly itself. */
  private fun target(context: Context, play: Boolean): String {
    if (play) {
      return PLAY
    }
    val real =
      SharedPreferencesUtils.getSharedPreferences(context).getString(PREF_REAL_INSTALLER, null)
    // The install needs an installer name, so without a real one SandFly names itself, which is
    // clearly not Google Play.
    return real?.takeIf { it.isNotEmpty() } ?: context.packageName
  }
}
