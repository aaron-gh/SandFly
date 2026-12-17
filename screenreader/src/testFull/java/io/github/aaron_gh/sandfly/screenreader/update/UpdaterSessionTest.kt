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

package io.github.aaron_gh.sandfly.screenreader.update

import android.Manifest
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import io.github.aaron_gh.sandfly.screenreader.migration.AppIdMove
import io.github.aaron_gh.sandfly.screenreader.migration.AppIdMove.InstallKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class UpdaterSessionTest {
  private val context = RuntimeEnvironment.getApplication()

  @Test
  fun manifestRequestsSilentUpdates() {
    val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
    val permissions = info.requestedPermissions?.toSet().orEmpty()
    assertTrue(permissions.contains(Manifest.permission.REQUEST_INSTALL_PACKAGES))
    assertTrue(permissions.contains(Manifest.permission.UPDATE_PACKAGES_WITHOUT_USER_ACTION))
  }

  /** The hidden field that setRequireUserAction sets. */
  private fun requireUserAction(params: PackageInstaller.SessionParams): Int =
    PackageInstaller.SessionParams::class.java.getDeclaredField("requireUserAction").getInt(params)

  @Test
  fun updateSessionDoesNotRequireUserAction() {
    val params = Updater.createInstallSessionParams(context.packageName, InstallKind.UPDATE)
    assertEquals(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED, requireUserAction(params))
  }

  @Test
  fun moveSessionLeavesUserActionUnspecified() {
    val params = Updater.createInstallSessionParams(AppIdMove.NEW_PACKAGE, InstallKind.MOVE)
    assertEquals(PackageInstaller.SessionParams.USER_ACTION_UNSPECIFIED, requireUserAction(params))
  }

  @Test
  fun staleSessionsAreAbandoned() {
    val installer = context.packageManager.packageInstaller
    val first = installer.createSession(Updater.createInstallSessionParams(context.packageName, InstallKind.UPDATE))
    val second = installer.createSession(Updater.createInstallSessionParams(context.packageName, InstallKind.UPDATE))

    assertEquals(setOf(first, second), Updater.abandonStaleSessions(installer).toSet())
    assertTrue(installer.mySessions.isEmpty())

    val fresh = installer.createSession(Updater.createInstallSessionParams(context.packageName, InstallKind.UPDATE))
    assertEquals(listOf(fresh), installer.mySessions.map { it.sessionId })
  }

  @Test
  fun noSessionsAbandonsNothing() {
    assertTrue(Updater.abandonStaleSessions(context.packageManager.packageInstaller).isEmpty())
  }

  @Test
  fun onlySessionsTheSystemRefusedGoToTheSystemInstaller() {
    val aborted = PackageInstaller.STATUS_FAILURE_ABORTED
    assertTrue(Updater.shouldHandOffToSystemInstaller(aborted, null, userWasPrompted = false))
    // Canceled by the user.
    assertFalse(Updater.shouldHandOffToSystemInstaller(aborted, null, userWasPrompted = true))
    assertTrue(
      Updater.shouldHandOffToSystemInstaller(
        PackageInstaller.STATUS_FAILURE,
        "INSTALL_FAILED_ABORTED: Permission Denied",
        userWasPrompted = true,
      )
    )
    assertFalse(
      Updater.shouldHandOffToSystemInstaller(
        PackageInstaller.STATUS_FAILURE_CONFLICT,
        "INSTALL_FAILED_UPDATE_INCOMPATIBLE",
        userWasPrompted = false,
      )
    )
    assertFalse(
      Updater.shouldHandOffToSystemInstaller(
        PackageInstaller.STATUS_FAILURE_STORAGE,
        "INSTALL_FAILED_INSUFFICIENT_STORAGE",
        userWasPrompted = false,
      )
    )
  }

  @Test
  fun aSessionThatFailsBeforeAnyPromptGoesToTheSystemInstaller() {
    // MIUI on Android 10: a generic failure before the prompt, whatever its message.
    val failure = PackageInstaller.STATUS_FAILURE
    assertTrue(Updater.shouldHandOffToSystemInstaller(failure, null, userWasPrompted = false))
    assertTrue(
      Updater.shouldHandOffToSystemInstaller(
        failure,
        "INSTALL_FAILED_INTERNAL_ERROR",
        userWasPrompted = false,
      )
    )
    // After the prompt, only a denial by the system.
    assertFalse(Updater.shouldHandOffToSystemInstaller(failure, null, userWasPrompted = true))
    assertFalse(
      Updater.shouldHandOffToSystemInstaller(
        failure,
        "INSTALL_FAILED_INTERNAL_ERROR",
        userWasPrompted = true,
      )
    )
    assertFalse(
      Updater.shouldHandOffToSystemInstaller(
        PackageInstaller.STATUS_FAILURE_BLOCKED,
        null,
        userWasPrompted = false,
      )
    )
  }

  @Test
  fun statusNoteNamesTheStatusMessageAndPrompt() {
    assertEquals(
      "Session 7: STATUS_FAILURE, message: INSTALL_FAILED_INTERNAL_ERROR: Permission Denied, " +
        "before any prompt",
      Updater.statusNote(
        7,
        PackageInstaller.STATUS_FAILURE,
        "INSTALL_FAILED_INTERNAL_ERROR: Permission Denied",
        prompted = false,
        unattended = false,
      ),
    )
    assertEquals(
      "Session 8: STATUS_FAILURE_ABORTED, message: none, after the prompt, while idle",
      Updater.statusNote(
        8,
        PackageInstaller.STATUS_FAILURE_ABORTED,
        null,
        prompted = true,
        unattended = true,
      ),
    )
    assertEquals("status 99", Updater.statusName(99))
    assertEquals(
      "STATUS_PENDING_USER_ACTION",
      Updater.statusName(PackageInstaller.STATUS_PENDING_USER_ACTION),
    )
  }

  @Test
  fun anApkHandedToTheSystemInstallerIsKeptForHalfAnHour() {
    val handOff = 1_000_000L
    assertTrue(Updater.keepsHandedOffApk(handOff + 29 * 60_000L, handOff))
    assertFalse(Updater.keepsHandedOffApk(handOff + 30 * 60_000L, handOff))
    assertFalse(Updater.keepsHandedOffApk(handOff, 0))
    assertFalse(Updater.keepsHandedOffApk(handOff - 1, handOff))
  }

  @Test
  fun sessionIdsKeepTheNewest() {
    val ids = SessionIds(limit = 2)
    assertTrue(ids.add(1))
    assertFalse(ids.add(1))
    ids.add(2)
    ids.add(3)
    assertFalse(ids.contains(1))
    assertTrue(ids.remove(3))
    assertFalse(ids.remove(3))
  }
}
