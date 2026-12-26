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

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Receives taps on the update notification, status updates from the install session, and the
 * update of this app.
 */
class UpdateReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    when (intent.action) {
      ACTION_INSTALL ->
        intent.getStringExtra(EXTRA_DOWNLOAD_URL)?.let {
          Updater.install(
            context,
            it,
            intent.getStringExtra(EXTRA_API_DOWNLOAD_URL),
            intent.getLongExtra(EXTRA_SIZE, -1L),
            intent.getStringExtra(EXTRA_SHA256),
          )
        }
      ACTION_INSTALL_STATUS -> Updater.onInstallStatus(context, intent)
      Intent.ACTION_MY_PACKAGE_REPLACED -> {
        val result = goAsync()
        Updater.onPackageReplaced(context) { result.finish() }
      }
    }
  }

  companion object {
    const val ACTION_INSTALL = "com.google.android.accessibility.talkback.update.INSTALL"
    const val ACTION_INSTALL_STATUS =
      "com.google.android.accessibility.talkback.update.INSTALL_STATUS"
    const val EXTRA_DOWNLOAD_URL = "download_url"
    const val EXTRA_API_DOWNLOAD_URL = "api_download_url"
    /** The APK's size in bytes from the release. */
    const val EXTRA_SIZE = "size"
    /** The APK's SHA-256 from the release list, which the download must match. */
    const val EXTRA_SHA256 = "sha256"
    /** The app ID of the APK that the install session installs. */
    const val EXTRA_INSTALLED_PACKAGE = "installed_package"
    /** The version code of the APK that the install session installs. */
    const val EXTRA_INSTALLED_VERSION = "installed_version"
    /** Whether the install session runs while the device is idle, with nobody to ask. */
    const val EXTRA_UNATTENDED = "unattended"
    /** The build number of the update the install session installs. */
    const val EXTRA_BUILD = "build"
  }
}
