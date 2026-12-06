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

package io.github.aaron_gh.sandfly.utils

import android.content.pm.PackageManager

/**
 * Checks the permissions SandFly defines for its APIs for other apps, such as
 * io.github.aaron_gh.sandfly.permission.KEYBOARD_INPUT, by what an app declares with
 * `<uses-permission>` in its manifest, not by what Android granted.
 *
 * Android grants a permission that another app defines only if that app is installed when the app
 * that uses it is installed or updated. An app installed or updated before a SandFly version that
 * defines the permission doesn't get it until it is installed again. The permissions are normal, so
 * an app that declares one would get it in any other order.
 */
object ApiPermissions {
  /** Whether [packageName] declares [permission] in its manifest. False if it isn't installed. */
  @JvmStatic
  fun declares(pm: PackageManager, packageName: String, permission: String): Boolean =
    try {
      @Suppress("DEPRECATION")
      pm.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
        .requestedPermissions
        ?.contains(permission) == true
    } catch (_: Exception) {
      false
    }

  /** Whether any of [packages], such as the packages of a calling UID, declares [permission]. */
  @JvmStatic
  fun anyDeclares(pm: PackageManager, packages: Collection<String>, permission: String): Boolean =
    packages.any { declares(pm, it, permission) }

  /** The installed packages that declare [permission]. Slow: reads every package. */
  @JvmStatic
  fun packagesDeclaring(pm: PackageManager, permission: String): Set<String> =
    try {
      @Suppress("DEPRECATION")
      pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
        .filter { it.requestedPermissions?.contains(permission) == true }
        .map { it.packageName }
        .toSet()
    } catch (_: Exception) {
      emptySet()
    }
}
