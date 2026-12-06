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

import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** An app counts as having a permission when its manifest declares it, granted or not. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ApiPermissionsTest {
  private val pm = RuntimeEnvironment.getApplication().packageManager

  private fun install(packageName: String, vararg requested: String) {
    shadowOf(pm)
      .installPackage(
        PackageInfo().apply {
          this.packageName = packageName
          applicationInfo = ApplicationInfo().apply { this.packageName = packageName }
          requestedPermissions = arrayOf(*requested)
        }
      )
  }

  @Test
  fun declares_trueForADeclaredPermissionThatIsNotGranted() {
    install(APP, PERMISSION)
    assertTrue(ApiPermissions.declares(pm, APP, PERMISSION))
  }

  @Test
  fun declares_falseWithoutTheDeclaration() {
    install(APP, "android.permission.INTERNET")
    assertFalse(ApiPermissions.declares(pm, APP, PERMISSION))
  }

  @Test
  fun declares_falseForAPackageThatIsNotInstalled() {
    assertFalse(ApiPermissions.declares(pm, "com.example.missing", PERMISSION))
  }

  @Test
  fun anyDeclares_trueWhenOnePackageOfTheUidDeclares() {
    install(APP)
    install(OTHER, PERMISSION)
    assertTrue(ApiPermissions.anyDeclares(pm, listOf(APP, OTHER), PERMISSION))
    assertFalse(ApiPermissions.anyDeclares(pm, listOf(APP), PERMISSION))
  }

  @Test
  fun packagesDeclaring_listsOnlyDeclaringPackages() {
    install(APP, PERMISSION)
    install(OTHER)
    assertEquals(setOf(APP), ApiPermissions.packagesDeclaring(pm, PERMISSION))
  }

  private companion object {
    const val APP = "com.example.app"
    const val OTHER = "com.example.other"
    const val PERMISSION = "io.github.aaron_gh.sandfly.permission.KEYBOARD_INPUT"
  }
}
