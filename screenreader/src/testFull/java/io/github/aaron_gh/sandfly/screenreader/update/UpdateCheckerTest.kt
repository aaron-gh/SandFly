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
      UpdateChecker.parseRelease(json, 10, "", wear = false)!!.downloadUrl,
    )
    assertEquals(
      "https://example.com/sandfly-wear.apk",
      UpdateChecker.parseRelease(json, 10, "", wear = true)!!.downloadUrl,
    )
  }

  @Test(expected = JSONException::class)
  fun aWatchNeverTakesThePhoneBuild() {
    UpdateChecker.parseRelease(release(11), 10, "", wear = true)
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

  private fun listedList(stableAssetUrl: String = "$download/v0.8.0/sandfly.apk"): String =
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
  fun listedListGivesTheSameUpdates() {
    val stableOnly = UpdateChecker.listedReleases(listedList(), devBuilds = false)
    assertEquals(1, stableOnly.size)
    val stable = UpdateChecker.newest(stableOnly, 4500, "")!!
    assertEquals(4600, stable.build)
    assertEquals("$download/v0.8.0/sandfly.apk", stable.downloadUrl)
    assertEquals(1000L, stable.size)
    assertEquals(listOf("New", "A feature"), stable.changes)
    assertNull(stable.apiDownloadUrl)

    val both = UpdateChecker.listedReleases(listedList(), devBuilds = true)
    val dev = UpdateChecker.newest(both, 4500, "")!!
    assertEquals(4700, dev.build)
    assertEquals(listOf("Fix a thing"), dev.changes)
  }

  @Test
  fun listedUniversalApksDownloadOnlyFromGitHub() {
    assertTrue(UpdateChecker.listedReleases(listedList("https://example.com/sandfly.apk"), false).isEmpty())
    assertTrue(UpdateChecker.listedReleases(listedList("http://github.com/x/sandfly.apk"), false).isEmpty())
    assertTrue(
      UpdateChecker.listedReleases(listedList("https://github.com.example.com/sandfly.apk"), false).isEmpty()
    )
    assertTrue(UpdateChecker.listedReleases(listedList("https://user@github.com/sandfly.apk"), false).isEmpty())
    assertTrue(UpdateChecker.isGitHubDownload("https://github.com/aaron-gh/SandFly/releases/download/dev/sandfly.apk"))
    assertFalse(UpdateChecker.isGitHubDownload("not a url"))
  }

  @Test
  fun listedBuildNumberIsAddedWhenTheNotesLackIt() {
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
    assertEquals(4600, UpdateChecker.newest(UpdateChecker.listedReleases(list, false), 1, "")!!.build)
  }

  @Test
  fun listedListIsBounded() {
    assertEquals(3, UpdateChecker.readAtMost(ByteArrayInputStream(ByteArray(3)), 3).size)
    val thrown =
      try {
        UpdateChecker.readAtMost(ByteArrayInputStream(ByteArray(4)), 3)
        null
      } catch (e: IOException) {
        e
      }
    assertTrue(thrown != null)
    assertTrue(UpdateChecker.listedReleases("{}", true).isEmpty())
  }

  private val sha = "0123456789abcdef".repeat(4)
  private val builds = "https://dl.sandfly.dev/builds/4800-abcdef123"

  private fun buildAsset(abi: String, wear: Boolean = false, url: String? = null): JSONObject {
    val name = if (wear) "sandfly-wear-$abi.apk" else "sandfly-$abi.apk"
    return JSONObject()
      .put("name", name)
      .put("url", url ?: "$builds/$name")
      .put("size", 5000)
      .put("sha256", sha)
      .put("abi", abi)
      .put("device", if (wear) "wear" else "phone")
  }

  /** A list whose dev channel has the APKs [assets] and the GitHub universal APKs. */
  private fun listWithBuilds(vararg assets: JSONObject): String {
    val all =
      JSONArray()
        .put(JSONObject().put("name", "sandfly.apk").put("url", "$download/dev/sandfly.apk").put("size", 9000))
        .put(
          JSONObject()
            .put("name", "sandfly-wear.apk")
            .put("url", "$download/dev/sandfly-wear.apk")
            .put("size", 8000)
        )
    assets.forEach { all.put(it) }
    return JSONObject()
      .put(
        "dev",
        JSONObject().put("tag", "dev").put("build", 4800).put("prerelease", true)
          .put("body", "build: 4800\n\n- abcdef1 Fix a thing").put("assets", all),
      )
      .toString()
  }

  private val allBuilds =
    listOf("arm64-v8a", "armeabi-v7a", "x86_64").flatMap { listOf(buildAsset(it), buildAsset(it, wear = true)) }

  private fun choose(list: String, wear: Boolean, abis: List<String>): UpdateInfo =
    UpdateChecker.newest(UpdateChecker.listedReleases(list, devBuilds = true), 4700, "", wear, abis)!!

  @Test
  fun theApkOfTheFirstSupportedAbiIsChosen() {
    val list = listWithBuilds(*allBuilds.toTypedArray())
    val arm = choose(list, wear = false, listOf("arm64-v8a", "armeabi-v7a", "armeabi"))
    assertEquals("$builds/sandfly-arm64-v8a.apk", arm.downloadUrl)
    assertEquals(5000L, arm.size)
    assertEquals(sha, arm.sha256)
    assertNull(arm.apiDownloadUrl)
    assertEquals(listOf("Fix a thing"), arm.changes)
    assertEquals(
      "$builds/sandfly-x86_64.apk",
      choose(list, wear = false, listOf("x86_64", "arm64-v8a")).downloadUrl,
    )
    assertEquals(
      "$builds/sandfly-armeabi-v7a.apk",
      choose(list, wear = false, listOf("armeabi-v7a", "armeabi")).downloadUrl,
    )
  }

  @Test
  fun aLaterAbiIsChosenWhenTheFirstHasNoApk() {
    val list = listWithBuilds(buildAsset("armeabi-v7a"))
    assertEquals(
      "$builds/sandfly-armeabi-v7a.apk",
      choose(list, wear = false, listOf("arm64-v8a", "armeabi-v7a")).downloadUrl,
    )
  }

  @Test
  fun aWatchTakesItsOwnAbiApk() {
    val list = listWithBuilds(*allBuilds.toTypedArray())
    assertEquals(
      "$builds/sandfly-wear-armeabi-v7a.apk",
      choose(list, wear = true, listOf("armeabi-v7a", "armeabi")).downloadUrl,
    )
    // Only phone APKs for the ABI: the watch takes the universal watch APK.
    val phoneOnly = listWithBuilds(buildAsset("arm64-v8a"))
    val watch = choose(phoneOnly, wear = true, listOf("arm64-v8a"))
    assertEquals("$download/dev/sandfly-wear.apk", watch.downloadUrl)
    assertNull(watch.sha256)
  }

  @Test
  fun anAbiWithoutAnApk_takesTheUniversalApkFromGitHub() {
    val list = listWithBuilds(*allBuilds.toTypedArray())
    val update = choose(list, wear = false, listOf("riscv64"))
    assertEquals("$download/dev/sandfly.apk", update.downloadUrl)
    assertEquals(9000L, update.size)
    assertNull(update.sha256)
    assertEquals("$download/dev/sandfly.apk", choose(list, wear = false, emptyList()).downloadUrl)
  }

  @Test
  fun githubReleasesHaveOnlyTheUniversalApk() {
    // The same asset in a GitHub API release, without sha256, abi or device, is never chosen.
    val json = JSONObject(release(11))
    json
      .getJSONArray("assets")
      .put(JSONObject().put("name", "sandfly-arm64-v8a.apk").put("browser_download_url", "$builds/sandfly-arm64-v8a.apk"))
    val update = UpdateChecker.parseRelease(json.toString(), 10, "", abis = listOf("arm64-v8a"))!!
    assertEquals("https://example.com/sandfly.apk", update.downloadUrl)
  }

  @Test
  fun listedAbiApksNeedTheirShaAndMatchingNames() {
    val noSha = buildAsset("arm64-v8a").apply { remove("sha256") }
    val badSha = buildAsset("arm64-v8a").put("sha256", "abc")
    val wrongDevice = buildAsset("arm64-v8a").put("device", "wear")
    val wrongAbi = buildAsset("arm64-v8a").put("abi", "x86_64")
    val unknownAbi = buildAsset("arm64-v8a").put("abi", "riscv64")
    val otherHost = buildAsset("arm64-v8a", url = "https://example.com/builds/4800-abcdef123/sandfly-arm64-v8a.apk")
    for (asset in listOf(noSha, badSha, wrongDevice, wrongAbi, unknownAbi, otherHost)) {
      val update = choose(listWithBuilds(asset), wear = false, listOf("arm64-v8a"))
      assertEquals(asset.toString(), "$download/dev/sandfly.apk", update.downloadUrl)
    }
    // Upper-case hex digits are kept as lower case.
    val upper = buildAsset("arm64-v8a").put("sha256", sha.uppercase())
    assertEquals(sha, choose(listWithBuilds(upper), wear = false, listOf("arm64-v8a")).sha256)
  }

  @Test
  fun aListWithOnlyAbiApksIsEnough() {
    val list =
      JSONObject()
        .put(
          "dev",
          JSONObject().put("build", 4800).put("body", "build: 4800")
            .put("assets", JSONArray().put(buildAsset("arm64-v8a"))),
        )
        .toString()
    assertEquals("$builds/sandfly-arm64-v8a.apk", choose(list, wear = false, listOf("arm64-v8a")).downloadUrl)
    // A device with another ABI finds no APK: the build is treated as still being published.
    val thrown =
      try {
        choose(list, wear = false, listOf("x86_64"))
        null
      } catch (e: UpdateChecker.ApkMissingException) {
        e
      }
    assertTrue(thrown != null)
  }

  @Test
  fun buildDownloadsOnlyFromSandflyDevBuildPaths() {
    assertTrue(UpdateChecker.isBuildDownload("https://dl.sandfly.dev/builds/4800-abcdef123/sandfly-x86_64.apk"))
    assertTrue(UpdateChecker.isBuildDownload("https://sandfly.dev/builds/4800-abcdef123/sandfly-x86_64.apk"))
    assertTrue(UpdateChecker.isBuildDownload("https://dl.sandfly.dev:443/builds/4800-abcdef123/sandfly.apk"))
    assertFalse(UpdateChecker.isBuildDownload("http://dl.sandfly.dev/builds/4800-abcdef123/sandfly.apk"))
    assertFalse(UpdateChecker.isBuildDownload("https://dl.sandfly.dev:8443/builds/4800-abcdef123/sandfly.apk"))
    assertFalse(UpdateChecker.isBuildDownload("https://dl.sandfly.dev/releases.json"))
    assertFalse(UpdateChecker.isBuildDownload("https://dl.sandfly.dev/builds/../install/x.apk"))
    assertFalse(UpdateChecker.isBuildDownload("https://dl.sandfly.dev/builds/%2e%2e/x.apk"))
    assertFalse(UpdateChecker.isBuildDownload("https://dl.sandfly.dev/builds/x.apk?a=b"))
    assertFalse(UpdateChecker.isBuildDownload("https://dl.sandfly.dev/builds/x.apk#a"))
    assertFalse(UpdateChecker.isBuildDownload("https://user@dl.sandfly.dev/builds/x.apk"))
    assertFalse(UpdateChecker.isBuildDownload("https://dl.sandfly.dev.example.com/builds/x.apk"))
    assertFalse(UpdateChecker.isBuildDownload("https://example.sandfly.dev/builds/x.apk"))
    assertFalse(UpdateChecker.isBuildDownload("https://github.com/builds/x.apk"))
    assertFalse(UpdateChecker.isBuildDownload("not a url"))
    // GitHub addresses stay GitHub's alone.
    assertFalse(UpdateChecker.isGitHubDownload("https://dl.sandfly.dev/builds/4800-abcdef123/sandfly.apk"))
  }
}
