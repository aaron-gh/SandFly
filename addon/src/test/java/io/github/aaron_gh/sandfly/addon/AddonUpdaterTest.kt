package io.github.aaron_gh.sandfly.addon

import android.content.pm.PackageInstaller
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AddonUpdaterTest {
  private fun release(build: Int, vararg assets: String) =
    """{"tag_name": "v0.4.0", "body": "build: $build\n\n* Notes", "assets": [${
      assets.joinToString(",") { """{"name": "$it", "browser_download_url": "https://github.com/x/$it", "size": 700000}""" }
    }]}"""

  @Test
  fun aNewerBuildWithTheAddOnIsAnUpdate() {
    val result = AddonUpdater.parse(release(1300, "sandfly.apk", "sandfly-addon.apk"), 1250)
    assertEquals(
      AddonUpdater.Result.Available(AddonUpdater.Update("0.4.0", 1300, "https://github.com/x/sandfly-addon.apk", 700000)),
      result,
    )
  }

  @Test
  fun theSameOrOlderBuildIsCurrent() {
    assertEquals(AddonUpdater.Result.Current, AddonUpdater.parse(release(1250, "sandfly-addon.apk"), 1250))
    assertEquals(AddonUpdater.Result.Current, AddonUpdater.parse(release(1200, "sandfly-addon.apk"), 1250))
  }

  @Test
  fun aReleaseWithoutTheAddOnIsCurrent() {
    assertEquals(AddonUpdater.Result.Current, AddonUpdater.parse(release(1300, "sandfly.apk"), 1250))
  }

  @Test
  fun aReleaseWithoutABuildNumberFails() {
    assertEquals(AddonUpdater.Result.Failed, AddonUpdater.parse("""{"body": "Notes"}""", 1250))
    assertEquals(AddonUpdater.Result.Failed, AddonUpdater.parse("not json", 1250))
  }

  @Test
  fun onlySessionsTheSystemRefusedGoToTheSystemInstaller() {
    val aborted = PackageInstaller.STATUS_FAILURE_ABORTED
    assertTrue(AddonUpdater.shouldHandOffToSystemInstaller(aborted, null, userWasPrompted = false))
    assertFalse(AddonUpdater.shouldHandOffToSystemInstaller(aborted, null, userWasPrompted = true))
    assertTrue(
      AddonUpdater.shouldHandOffToSystemInstaller(
        PackageInstaller.STATUS_FAILURE,
        "INSTALL_FAILED_ABORTED: Permission Denied",
        userWasPrompted = true,
      )
    )
    assertFalse(AddonUpdater.shouldHandOffToSystemInstaller(PackageInstaller.STATUS_FAILURE, null, false))
    assertFalse(
      AddonUpdater.shouldHandOffToSystemInstaller(
        PackageInstaller.STATUS_FAILURE_CONFLICT,
        "INSTALL_FAILED_UPDATE_INCOMPATIBLE",
        userWasPrompted = false,
      )
    )
  }

  @Test
  fun theDownloadedApkIsKeptForHalfAnHour() {
    val stagedAt = 1_000_000L
    assertTrue(AddonUpdater.keepsStagedApk(stagedAt + 29 * 60_000L, stagedAt))
    assertFalse(AddonUpdater.keepsStagedApk(stagedAt + 30 * 60_000L, stagedAt))
    assertFalse(AddonUpdater.keepsStagedApk(stagedAt, 0))
    // A clock that moved back doesn't keep it.
    assertFalse(AddonUpdater.keepsStagedApk(stagedAt - 1, stagedAt))
  }
}
