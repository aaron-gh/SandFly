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

package io.github.aaron_gh.sandfly.screenreader.directtouch

import android.content.Intent
import android.content.pm.PackageManager

data class AppEntry(val packageName: String, val label: String, val enabled: Boolean)

object DirectTouchApps {
  /**
   * The package and label of each app with a launcher icon and of each home screen app, which
   * usually has no launcher icon, without [ownPackage]. Loading the labels is slow, so this runs on
   * a background thread.
   */
  fun appsWithLabels(pm: PackageManager, ownPackage: String): List<Pair<String, String>> {
    val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    return (pm.queryIntentActivities(launcher, 0) + pm.queryIntentActivities(home, 0))
      .map { it.activityInfo.packageName to it.loadLabel(pm).toString() }
      .distinctBy { it.first }
      .filter { (pkg, _) -> pkg != ownPackage }
  }

  /** Enabled apps first, then alphabetical by label ignoring case, with ties broken by package. */
  fun sort(apps: List<AppEntry>): List<AppEntry> =
    apps.sortedWith(
      compareByDescending<AppEntry> { it.enabled }
        .thenBy(String.CASE_INSENSITIVE_ORDER) { it.label }
        .thenBy { it.packageName }
    )
}
