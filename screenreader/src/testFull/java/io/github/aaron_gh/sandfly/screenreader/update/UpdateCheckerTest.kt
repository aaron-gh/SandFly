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

import java.io.ByteArrayInputStream
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {
  private fun release(build: Int, vararg commits: String, apk: String = "sandfly.apk"): String =
    JSONObject()
      .put("body", (listOf("build: $build", "") + commits.map { "- $it" }).joinToString("\n"))
      .put(
        "assets",
        JSONArray()
          .put(
            JSONObject().put("name", apk).put("browser_download_url", "https://example.com/$apk")
          ),
      )
      .toString()

  @Test
  fun apiDownloadAddressIsReadFromTheAsset() {
    val json = JSONObject(release(11))
    json
      .getJSONArray("assets")
      .getJSONObject(0)
      .put("url", "https://api.github.com/repos/a/b/releases/assets/1")
    val update = UpdateChecker.parseRelease(json.toString(), 10, "")
    assertEquals("https://api.github.com/repos/a/b/releases/assets/1", update!!.apiDownloadUrl)
    assertEquals("https://example.com/sandfly.apk", update.downloadUrl)
  }

  @Test
  fun assetSizeIsRead() {
    val json = JSONObject(release(11))
    json.getJSONArray("assets").getJSONObject(0).put("size", 12345)
    assertEquals(12345L, UpdateChecker.parseRelease(json.toString(), 10, "")!!.size)
    assertEquals(-1L, UpdateChecker.parseRelease(release(11), 10, "")!!.size)
  }

  @Test
  fun apiDownloadAddressIsOptional() {
    assertNull(UpdateChecker.parseRelease(release(11), 10, "")!!.apiDownloadUrl)
  }

  @Test
  fun olderOrSameBuildIsNotAnUpdate() {
    assertNull(UpdateChecker.parseRelease(release(10), 10, ""))
    assertNull(UpdateChecker.parseRelease(release(9), 10, ""))
  }

  @Test
  fun newerBuildIsAnUpdate() {
    val update = UpdateChecker.parseRelease(release(11, "bbbbbbb Two", "aaaaaaa One"), 10, "aaaaaaa0")
    assertEquals(11, update!!.build)
    assertEquals(listOf("Two"), update.changes)
    assertFalse(update.move)
  }

  @Test
  fun aStableReleaseOffersItsNotesRatherThanItsCommits() {
    val json =
      JSONObject(release(12, "bbbbbbb Two", "aaaaaaa One"))
        .put(
          "body",
          listOf("build: 12", "", "## New", "", "* Dictation.", "", "## Fixes", "* A crash.")
            .joinToString("\n"),
        )
        .toString()
    val update = UpdateChecker.parseRelease(json, 10, "aaaaaaa0")
    assertEquals(listOf("New", "Dictation.", "Fixes", "A crash."), update!!.changes)
  }

  @Test
  fun aDevelopmentBuildOffersItsCommits() {
    val json =
      JSONObject(release(12, "bbbbbbb Two", "aaaaaaa One")).put("prerelease", true).toString()
    val update = UpdateChecker.parseRelease(json, 10, "aaaaaaa0")
    assertEquals(listOf("Two"), update!!.changes)
  }

  @Test
  fun moveIsOfferedWhateverTheBuild() {
    val json = release(5, "bbbbbbb SandFly", "aaaaaaa Old", apk = "sandfly.apk")
    val move = UpdateChecker.parseMove(json, "aaaaaaa0")
    assertTrue(move!!.move)
    assertEquals(5, move.build)
    assertEquals("https://example.com/sandfly.apk", move.downloadUrl)
    assertEquals(listOf("SandFly"), move.changes)
  }

  @Test(expected = JSONException::class)
  fun moveNeverTakesABacktalkBuild() {
    UpdateChecker.parseMove(release(5, apk = "backtalk.apk"), "aaaaaaa0")
  }

  @Test
  fun theNewestReleaseIsOffered() {
    val stable = release(12, "ccccccc Stable")
    val dev = release(15, "ddddddd Dev", "ccccccc Stable")
    assertEquals(15, UpdateChecker.newest(listOf(stable, dev), 10, "")!!.build)
    assertEquals(12, UpdateChecker.newest(listOf(stable, release(11)), 10, "")!!.build)
  }

  @Test
  fun aDevelopmentBuildIsOfferedTheNextStableRelease() {
    assertEquals(12, UpdateChecker.newest(listOf(release(12)), 11, "")!!.build)
    assertNull(UpdateChecker.newest(listOf(release(12), release(11)), 12, ""))
  }

  private fun releaseWithBothBuilds(build: Int): String {
    val release = JSONObject(release(build))
    release
      .getJSONArray("assets")
      .put(
        JSONObject()
          .put("name", "sandfly-wear.apk")
          .put("browser_download_url", "https://example.com/sandfly-wear.apk")
      )
    return release.toString()
  }

  @Test
  fun eachDeviceGetsItsOwnBuild() {
    val json = releaseWithBothBuilds(11)
    assertEquals(
      "https://example.com/sandfly.apk",
      UpdateChecker.parseRelease(json, 10, "", UpdateChecker.PHONE_APK_NAME)!!.downloadUrl,
    )
    assertEquals(
      "https://example.com/sandfly-wear.apk",
      UpdateChecker.parseRelease(json, 10, "", UpdateChecker.WATCH_APK_NAME)!!.downloadUrl,
    )
  }

  @Test(expected = JSONException::class)
  fun aWatchNeverTakesThePhoneBuild() {
    UpdateChecker.parseRelease(release(11), 10, "", UpdateChecker.WATCH_APK_NAME)
  }

  @Test
  fun newerBuildWithoutItsApk_isBeingPublished() {
    // CI deletes the old APK before uploading the new one.
    val release = JSONObject().put("body", "build: 900").put("assets", JSONArray()).toString()
    val thrown =
      try {
        UpdateChecker.parseRelease(release, currentBuild = 800, currentHash = "abc")
        null
      } catch (e: UpdateChecker.ApkMissingException) {
        e
      }
    assertTrue(thrown != null)
  }

  private val download = "https://github.com/aaron-gh/SandFly/releases/download"

  private fun fallbackList(stableAssetUrl: String = "$download/v0.8.0/sandfly.apk"): String =
    JSONObject()
      .put(
        "stable",
        JSONObject()
          .put("tag", "v0.8.0")
          .put("build", 4600)
          .put("prerelease", false)
          .put("body", "build: 4600\n\n## New\n* A feature")
          .put(
            "assets",
            JSONArray()
              .put(JSONObject().put("name", "sandfly.apk").put("url", stableAssetUrl).put("size", 1000))
          ),
      )
      .put(
        "dev",
        JSONObject()
          .put("tag", "dev")
          .put("build", 4700)
          .put("prerelease", true)
          .put("body", "build: 4700\n\n- abcdef1 Fix a thing")
          .put(
            "assets",
            JSONArray()
              .put(
                JSONObject()
                  .put("name", "sandfly.apk")
                  .put("url", "https://objects.githubusercontent.com/x/sandfly.apk")
                  .put("size", 2000)
              )
          ),
      )
      .toString()

  @Test
  fun onlyRateLimitsAndNetworkErrorsUseTheFallback() {
    assertTrue(UpdateChecker.usesFallback(UpdateChecker.HttpStatusException(403)))
    assertTrue(UpdateChecker.usesFallback(UpdateChecker.HttpStatusException(429)))
    assertTrue(UpdateChecker.usesFallback(UnknownHostException("api.github.com")))
    assertTrue(UpdateChecker.usesFallback(SocketTimeoutException()))
    assertFalse(UpdateChecker.usesFallback(UpdateChecker.HttpStatusException(500)))
    assertFalse(UpdateChecker.usesFallback(UpdateChecker.HttpStatusException(401)))
  }

  @Test
  fun fallbackListGivesTheSameUpdates() {
    val stableOnly = UpdateChecker.fallbackReleases(fallbackList(), devBuilds = false)
    assertEquals(1, stableOnly.size)
    val stable = UpdateChecker.newest(stableOnly, 4500, "")!!
    assertEquals(4600, stable.build)
    assertEquals("$download/v0.8.0/sandfly.apk", stable.downloadUrl)
    assertEquals(1000L, stable.size)
    assertEquals(listOf("New", "A feature"), stable.changes)
    assertNull(stable.apiDownloadUrl)

    val both = UpdateChecker.fallbackReleases(fallbackList(), devBuilds = true)
    val dev = UpdateChecker.newest(both, 4500, "")!!
    assertEquals(4700, dev.build)
    assertEquals(listOf("Fix a thing"), dev.changes)
  }

  @Test
  fun fallbackDownloadsOnlyFromGitHub() {
    assertTrue(UpdateChecker.fallbackReleases(fallbackList("https://example.com/sandfly.apk"), false).isEmpty())
    assertTrue(UpdateChecker.fallbackReleases(fallbackList("http://github.com/x/sandfly.apk"), false).isEmpty())
    assertTrue(
      UpdateChecker.fallbackReleases(fallbackList("https://github.com.example.com/sandfly.apk"), false).isEmpty()
    )
    assertTrue(UpdateChecker.fallbackReleases(fallbackList("https://user@github.com/sandfly.apk"), false).isEmpty())
    assertTrue(UpdateChecker.isGitHubDownload("https://github.com/aaron-gh/SandFly/releases/download/dev/sandfly.apk"))
    assertFalse(UpdateChecker.isGitHubDownload("not a url"))
  }

  @Test
  fun fallbackBuildNumberIsAddedWhenTheNotesLackIt() {
    val list =
      JSONObject()
        .put(
          "stable",
          JSONObject()
            .put("build", 4600)
            .put("body", "")
            .put(
              "assets",
              JSONArray().put(JSONObject().put("name", "sandfly.apk").put("url", "$download/v1/sandfly.apk")),
            ),
        )
        .toString()
    assertEquals(4600, UpdateChecker.newest(UpdateChecker.fallbackReleases(list, false), 1, "")!!.build)
  }

  @Test
  fun fallbackListIsBounded() {
    assertEquals(3, UpdateChecker.readAtMost(ByteArrayInputStream(ByteArray(3)), 3).size)
    val thrown =
      try {
        UpdateChecker.readAtMost(ByteArrayInputStream(ByteArray(4)), 3)
        null
      } catch (e: IOException) {
        e
      }
    assertTrue(thrown != null)
    assertTrue(UpdateChecker.fallbackReleases("{}", true).isEmpty())
  }
}
