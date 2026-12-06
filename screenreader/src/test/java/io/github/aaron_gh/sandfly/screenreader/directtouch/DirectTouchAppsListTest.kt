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

package io.github.aaron_gh.sandfly.screenreader.directtouch

import android.app.Application
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** The app lists of Direct touch and Double tap taps the screen include home screen apps. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DirectTouchAppsListTest {
  private val context: Application = RuntimeEnvironment.getApplication()

  private fun install(pkg: String, label: String, category: String) {
    val activity =
      ActivityInfo().apply {
        packageName = pkg
        name = "$pkg.Main"
        nonLocalizedLabel = label
        applicationInfo =
          ApplicationInfo().apply {
            packageName = pkg
            nonLocalizedLabel = label
          }
      }
    val packageManager = shadowOf(context.packageManager)
    packageManager.addOrUpdateActivity(activity)
    packageManager.addResolveInfoForIntent(
      Intent(Intent.ACTION_MAIN).addCategory(category),
      ResolveInfo().apply { activityInfo = activity },
    )
  }

  private fun apps() =
    DirectTouchApps.appsWithLabels(context.packageManager, "io.github.aaron_gh.sandfly").filter {
      it.first.startsWith("com.example.") || it.first == "io.github.aaron_gh.sandfly"
    }

  @Test
  fun homeScreenAppWithoutLauncherIconIsListedByItsLabel() {
    install("com.example.mail", "Mail", Intent.CATEGORY_LAUNCHER)
    install("com.example.launcher", "System Home Screen", Intent.CATEGORY_HOME)
    assertEquals(
      listOf("com.example.mail" to "Mail", "com.example.launcher" to "System Home Screen"),
      apps(),
    )
  }

  @Test
  fun appWithLauncherIconAndHomeActivityIsListedOnce() {
    install("com.example.settings", "Settings", Intent.CATEGORY_LAUNCHER)
    install("com.example.settings", "Settings", Intent.CATEGORY_HOME)
    assertEquals(listOf("com.example.settings" to "Settings"), apps())
  }

  @Test
  fun ownPackageIsLeftOut() {
    install("io.github.aaron_gh.sandfly", "SandFly", Intent.CATEGORY_LAUNCHER)
    assertEquals(emptyList<Pair<String, String>>(), apps())
  }
}
