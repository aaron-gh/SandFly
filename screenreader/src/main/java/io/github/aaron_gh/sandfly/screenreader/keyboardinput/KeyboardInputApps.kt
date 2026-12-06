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

package io.github.aaron_gh.sandfly.screenreader.keyboardinput

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager

/** Reads which apps declare keyboard input in their manifest, and which hold the permission. */
object KeyboardInputApps {
  /** The permission an app holds to use [KeyboardInputService]. */
  @JvmStatic
  fun permissionName(context: Context): String = "${context.packageName}.permission.KEYBOARD_INPUT"

  /** The declarations of every installed app that has one. Slow: reads every app's meta-data. */
  fun readAll(pm: PackageManager): Map<String, KeyboardInputDeclaration> {
    val apps =
      try {
        @Suppress("DEPRECATION") pm.getInstalledApplications(PackageManager.GET_META_DATA)
      } catch (_: Exception) {
        return emptyMap()
      }
    return apps
      .filter { it.metaData?.containsKey(KeyboardInputDeclaration.META_DATA_KEY) == true }
      .mapNotNull { info -> read(pm, info)?.let { info.packageName to it } }
      .toMap()
  }

  /** The declaration of [packageName], or null when it has none or isn't installed. */
  fun read(pm: PackageManager, packageName: String): KeyboardInputDeclaration? =
    try {
      @Suppress("DEPRECATION")
      read(pm, pm.getApplicationInfo(packageName, PackageManager.GET_META_DATA))
    } catch (_: Exception) {
      null
    }

  private fun read(pm: PackageManager, appInfo: ApplicationInfo): KeyboardInputDeclaration? {
    val metaData = appInfo.metaData ?: return null
    if (!metaData.containsKey(KeyboardInputDeclaration.META_DATA_KEY)) {
      return null
    }
    val parser =
      try {
        appInfo.loadXmlMetaData(pm, KeyboardInputDeclaration.META_DATA_KEY)
      } catch (_: Exception) {
        null
      }
        // The key names no XML resource, so the declaration is empty: no keys until asked.
        ?: return KeyboardInputDeclaration(emptyList())
    return try {
      KeyboardInputDeclaration.parse(parser, appInfo.packageName)
    } finally {
      parser.close()
    }
  }

  /** The packages of the apps that declare keyboard input or hold the permission. */
  fun packages(context: Context): Set<String> {
    val pm = context.packageManager
    val holders =
      try {
        pm.getPackagesHoldingPermissions(arrayOf(permissionName(context)), 0).map { it.packageName }
      } catch (_: Exception) {
        emptyList()
      }
    return readAll(pm).keys + holders
  }
}
