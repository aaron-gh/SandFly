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

import android.content.Context
import android.net.Network
import android.os.Build
import androidx.annotation.VisibleForTesting
import androidx.annotation.WorkerThread
import io.github.aaron_gh.sandfly.screenreader.BuildConfig
import io.github.aaron_gh.sandfly.screenreader.migration.AppIdMove
import io.github.aaron_gh.sandfly.screenreader.network.NetworkForeground
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** A stable release or development build that is newer than the running one. */
data class UpdateInfo(
  /** The build number, which counts the commits since SandFly began numbering its builds. */
  val build: Int,
  /** Where to download the APK. */
  val downloadUrl: String,
  /**
   * What is new: a stable release's notes, line by line, or for a development build the subjects
   * of the commits that are newer than the running build, newest first.
   */
  val changes: List<String>,
  /** True if the build is SandFly, which installs as a new app. */
  val move: Boolean = false,
  /** The GitHub API address of the APK, tried when [downloadUrl] fails. */
  val apiDownloadUrl: String? = null,
  /** The APK's size in bytes, or -1 when the release doesn't give it. */
  val size: Long = -1L,
  /** The APK's SHA-256 as 64 lowercase hex digits, which the download must match, or null. */
  val sha256: String? = null,
)

/**
 * Checks for a newer stable release, and with [Updater.isDevBuildsEnabled] also for a newer
 * development build.
 *
 * Stable releases are the latest release, and development builds the rolling "dev" pre-release.
 * Whichever has the higher build number is offered, so a development build is offered the next
 * stable release. Backtalk Aaron first checks SandFly's latest release, and offers it as a move
 * whenever there is one.
 *
 * CI writes the release notes as a line "build: <build number>". A development build's notes go on
 * with one line per commit as "- <7-character hash> <subject>", newest first, and a stable
 * release's with its written notes: "## " headings and "* " items. A release is newer only when
 * its build number is higher, so a local build of a newer commit is never offered an older build.
 *
 * The releases are read from sandfly.dev's list first, and from GitHub's API when sandfly.dev fails.
 * sandfly.dev lists an APK for each ABI, phone and watch, with its SHA-256, on dl.sandfly.dev, and
 * the universal APKs of the GitHub releases. The first ABI in [Build.SUPPORTED_ABIS] that has an
 * APK for this kind of device is downloaded, and otherwise the universal APK. Download addresses in
 * the list are only trusted on GitHub and on sandfly.dev's build paths; the APK's SHA-256, when
 * listed, and its signing key are checked before it is installed.
 */
object UpdateChecker {
  private const val TAG = "UpdateChecker"
  private const val RELEASES_URL = "https://api.github.com/repos/aaron-gh/SandFly/releases/"

  /** The latest stable release. */
  private const val STABLE_RELEASE_URL = RELEASES_URL + "latest"

  /** The rolling pre-release of development builds. */
  private const val DEV_RELEASE_URL = RELEASES_URL + "tags/dev"

  /** SandFly's latest stable release, which Backtalk Aaron moves to. */
  private const val MOVE_RELEASE_URL = STABLE_RELEASE_URL

  /** The phone build. */
  @VisibleForTesting const val PHONE_APK_NAME = "sandfly.apk"
  /** The watch build, so that a watch never installs the phone app. */
  @VisibleForTesting const val WATCH_APK_NAME = "sandfly-wear.apk"
  private const val SHORT_HASH_LENGTH = 7
  private const val MAX_CHANGES = 50
  private const val TIMEOUT_MS = 30_000

  /** SandFly's releases as sandfly.dev lists them, which are read before GitHub's. */
  private const val LIST_URL = "https://sandfly.dev/releases.json"
  @VisibleForTesting const val MAX_LIST_BYTES = 256 * 1024
  private const val MAX_LIST_BODY = 64 * 1024
  private const val MAX_LIST_ASSETS = 20
  /** The hosts that GitHub's release downloads are served from. */
  private val DOWNLOAD_HOSTS = setOf("github.com", "objects.githubusercontent.com")
  /** The hosts of the APKs for each ABI: R2's own domain, and the Worker that also serves them. */
  private val BUILD_HOSTS = setOf("dl.sandfly.dev", "sandfly.dev")
  private const val BUILD_PATH = "/builds/"
  /** The ABIs that have an APK of their own. */
  private val BUILD_ABIS = setOf("arm64-v8a", "armeabi-v7a", "x86_64")
  private const val DEVICE_PHONE = "phone"
  private const val DEVICE_WEAR = "wear"
  private val SHA256 = Regex("[0-9a-f]{64}")

  /** GitHub answered with HTTP [code]. */
  class HttpStatusException(val code: Int) : IOException("GitHub returned HTTP $code")

  private val BUILD_LINE = Regex("""build:\s*(\d+)""")

  /**
   * Returns the newer build, or null if this build is current. This blocks on the network.
   *
   * @throws IOException if GitHub cannot be reached or returns an error.
   * @throws JSONException if the release is not in the expected format.
   */
  @WorkerThread
  fun check(context: Context): UpdateInfo? {
    if (context.packageName == AppIdMove.OLD_PACKAGE) {
      checkMove(context)?.let {
        return it
      }
    }
    val devBuilds = Updater.isDevBuildsEnabled(context)
    val wear = FormFactorUtils.isAndroidWear()
    val abis = Build.SUPPORTED_ABIS.toList()
    var attempt = 0
    while (true) {
      val releases = fetchReleases(context, devBuilds)
      try {
        return newest(releases, BuildConfig.COMMIT_COUNT, BuildConfig.COMMIT_HASH, wear, abis)
      } catch (e: ApkMissingException) {
        // CI replaces a development build's APK by deleting it and uploading the new one, which
        // takes a while; a check in between finds the release without it.
        if (attempt++ >= PUBLISHING_RETRIES) throw e
        Thread.sleep(PUBLISHING_WAIT_MS)
      }
    }
  }

  /**
   * Returns the releases from sandfly.dev's list, or from GitHub's API when sandfly.dev can't be
   * reached, answers with an error, or lists no release.
   */
  @WorkerThread
  private fun fetchReleases(context: Context, devBuilds: Boolean): List<String> {
    try {
      val listed = listedReleases(fetchList(context), devBuilds)
      if (listed.isNotEmpty()) return listed
      LogUtils.w(TAG, "sandfly.dev lists no release; asking GitHub")
    } catch (e: Exception) {
      LogUtils.w(TAG, "sandfly.dev failed (%s); asking GitHub", e)
    }
    val urls = listOfNotNull(STABLE_RELEASE_URL, DEV_RELEASE_URL.takeIf { devBuilds })
    return urls.mapNotNull { fetchRelease(context, it) }.ifEmpty {
      throw IOException("GitHub has no SandFly release")
    }
  }

  /** A release names a newer build without its APK: the build is being published. */
  class ApkMissingException(message: String) : JSONException(message)

  private const val PUBLISHING_RETRIES = 3
  private const val PUBLISHING_WAIT_MS = 20_000L

  /** Returns the newest of the [releases] that is newer than the running build, or null. */
  @VisibleForTesting
  fun newest(
    releases: List<String>,
    currentBuild: Int,
    currentHash: String,
    wear: Boolean = false,
    abis: List<String> = emptyList(),
  ): UpdateInfo? =
    releases.mapNotNull { parseRelease(it, currentBuild, currentHash, wear, abis) }.maxByOrNull {
      it.build
    }

  /**
   * Returns SandFly's latest release, whatever its build number, since SandFly is always the way
   * forward. Returns null if there is none yet or it cannot be read, so Backtalk Aaron still gets
   * updates of its own.
   */
  @WorkerThread
  private fun checkMove(context: Context): UpdateInfo? =
    try {
      fetchRelease(context, MOVE_RELEASE_URL)?.let {
        parseMove(it, BuildConfig.COMMIT_HASH, FormFactorUtils.isAndroidWear())
      }
    } catch (e: Exception) {
      LogUtils.w(TAG, "Cannot check for SandFly: %s", e)
      null
    }

  /** Returns the release at [url] as JSON, or null if GitHub has no such release. */
  @WorkerThread
  private fun fetchRelease(context: Context, url: String): String? =
    NetworkForeground.run { fetchReleaseNow(context, url) }

  @WorkerThread
  private fun fetchReleaseNow(context: Context, url: String): String? {
    val connection = openConnection(context, url)
    try {
      connection.setRequestProperty("Accept", "application/vnd.github+json")
      val code = connection.responseCode
      if (code == HttpURLConnection.HTTP_NOT_FOUND) {
        return null
      }
      if (code != HttpURLConnection.HTTP_OK) {
        throw HttpStatusException(code)
      }
      return connection.inputStream.bufferedReader().use { it.readText() }
    } finally {
      connection.disconnect()
    }
  }

  @WorkerThread
  private fun fetchList(context: Context): String =
    NetworkForeground.run {
      val connection = openConnection(context, LIST_URL)
      try {
        connection.setRequestProperty("Accept", "application/json")
        val code = connection.responseCode
        if (code != HttpURLConnection.HTTP_OK) {
          throw IOException("sandfly.dev returned HTTP $code")
        }
        String(connection.inputStream.use { readAtMost(it, MAX_LIST_BYTES) }, Charsets.UTF_8)
      } finally {
        connection.disconnect()
      }
    }

  /** Reads [input] to its end, which must come within [limit] bytes. */
  @VisibleForTesting
  fun readAtMost(input: InputStream, limit: Int): ByteArray {
    val bytes = input.readNBytesCompat(limit + 1)
    if (bytes.size > limit) throw IOException("More than $limit bytes")
    return bytes
  }

  private fun InputStream.readNBytesCompat(limit: Int): ByteArray {
    val out = java.io.ByteArrayOutputStream()
    val buffer = ByteArray(16 * 1024)
    while (out.size() < limit) {
      val read = read(buffer, 0, minOf(buffer.size, limit - out.size()))
      if (read < 0) break
      out.write(buffer, 0, read)
    }
    return out.toByteArray()
  }

  /**
   * The releases in sandfly.dev's list [json], as GitHub's API gives them: the stable release, and
   * with [devBuilds] the development builds. Only APKs downloaded from GitHub, and APKs for an ABI
   * with their SHA-256 from sandfly.dev's build paths, are kept, and a release without any is left
   * out. The list comes from outside, so its sizes are bounded.
   */
  @VisibleForTesting
  fun listedReleases(json: String, devBuilds: Boolean): List<String> {
    if (json.length > MAX_LIST_BYTES) throw JSONException("The list is too long")
    val list = JSONObject(json)
    return listOfNotNull("stable", "dev".takeIf { devBuilds }).mapNotNull { channel ->
      list.optJSONObject(channel)?.let { listedRelease(it) }
    }
  }

  private fun listedRelease(channel: JSONObject): String? {
    var body = channel.optString("body").take(MAX_LIST_BODY)
    val build = channel.optInt("build", 0)
    if (BUILD_LINE.find(body) == null && build > 0) {
      body = "build: $build\n$body"
    }
    val assets = JSONArray()
    val listed = channel.optJSONArray("assets") ?: return null
    for (i in 0 until minOf(listed.length(), MAX_LIST_ASSETS)) {
      val asset = listed.optJSONObject(i) ?: continue
      val name = asset.optString("name")
      val url = asset.optString("url")
      if (name.isEmpty() || name.length > 100) continue
      val kept =
        JSONObject()
          .put("name", name)
          .put("browser_download_url", url)
          .put("size", asset.optLong("size", -1L))
      if (isBuildDownload(url)) {
        val abi = asset.optString("abi")
        val device = asset.optString("device")
        val sha256 = asset.optString("sha256").lowercase()
        if (name != buildApkName(device == DEVICE_WEAR, abi) ||
          device !in setOf(DEVICE_PHONE, DEVICE_WEAR) ||
          !SHA256.matches(sha256)) {
          continue
        }
        kept.put("abi", abi).put("device", device).put("sha256", sha256)
      } else if (!isGitHubDownload(url)) {
        continue
      }
      assets.put(kept)
    }
    if (assets.length() == 0) return null
    return JSONObject()
      .put("body", body)
      .put("prerelease", channel.optBoolean("prerelease"))
      .put("assets", assets)
      .toString()
  }

  /** Whether [url] is an HTTPS address on one of GitHub's download hosts. */
  @VisibleForTesting
  fun isGitHubDownload(url: String): Boolean =
    try {
      val uri = URI(url)
      uri.scheme == "https" && uri.host in DOWNLOAD_HOSTS && uri.userInfo == null &&
        (uri.port == -1 || uri.port == 443)
    } catch (e: Exception) {
      false
    }

  /**
   * Whether [url] is an HTTPS address of an APK for one ABI on sandfly.dev: on the default port,
   * under /builds/, without a query, fragment or "..".
   */
  @VisibleForTesting
  fun isBuildDownload(url: String): Boolean =
    try {
      val uri = URI(url)
      val path = uri.rawPath.orEmpty()
      uri.scheme == "https" && uri.host in BUILD_HOSTS && uri.userInfo == null &&
        (uri.port == -1 || uri.port == 443) &&
        path.startsWith(BUILD_PATH) && !path.contains("..") && !path.contains('%') &&
        uri.rawQuery == null && uri.rawFragment == null
    } catch (e: Exception) {
      false
    }

  /** The name of the APK for [abi], as sandfly.dev lists it. */
  private fun buildApkName(wear: Boolean, abi: String): String? =
    abi.takeIf { it in BUILD_ABIS }?.let { if (wear) "sandfly-wear-$it.apk" else "sandfly-$it.apk" }

  /**
   * The APK this device downloads from the release's [assets]: the one for the first of [abis] that
   * has an APK of this kind of device, with its SHA-256, on sandfly.dev, or else the universal APK.
   * Null if there is neither.
   */
  @VisibleForTesting
  fun chooseAsset(assets: JSONArray, wear: Boolean, abis: List<String>): JSONObject? {
    val all = (0 until minOf(assets.length(), MAX_ASSETS)).mapNotNull { assets.optJSONObject(it) }
    val device = if (wear) DEVICE_WEAR else DEVICE_PHONE
    for (abi in abis) {
      val name = buildApkName(wear, abi) ?: continue
      all
        .firstOrNull {
          it.optString("name") == name &&
            it.optString("device") == device &&
            it.optString("abi") == abi &&
            SHA256.matches(it.optString("sha256")) &&
            isBuildDownload(it.optString("browser_download_url"))
        }
        ?.let {
          return it
        }
    }
    val universal = if (wear) WATCH_APK_NAME else PHONE_APK_NAME
    return all.firstOrNull { it.optString("name") == universal }
  }

  private const val MAX_ASSETS = 100

  /** Parses a SandFly release as a move, which is offered whatever its build. */
  @VisibleForTesting
  fun parseMove(json: String, currentHash: String, wear: Boolean = false): UpdateInfo? =
    parseRelease(json, currentBuild = 0, currentHash, wear)?.copy(move = true)

  /**
   * Opens a connection with the timeouts and user agent that GitHub requests should use, over
   * [network], or the default network if it is null.
   */
  fun openConnection(context: Context, url: String, network: Network? = null): HttpURLConnection {
    val connection =
      (network?.openConnection(URL(url)) ?: URL(url).openConnection()) as HttpURLConnection
    connection.connectTimeout = TIMEOUT_MS
    connection.readTimeout = TIMEOUT_MS
    connection.setRequestProperty("User-Agent", "SandFly/${versionName(context)}")
    return connection
  }

  @VisibleForTesting
  fun parseRelease(
    json: String,
    currentBuild: Int,
    currentHash: String,
    wear: Boolean = false,
    abis: List<String> = emptyList(),
  ): UpdateInfo? {
    val release = JSONObject(json)
    val lines = release.optString("body").lines().map { it.trim() }
    val build =
      lines.firstNotNullOfOrNull { BUILD_LINE.matchEntire(it)?.groupValues?.get(1)?.toIntOrNull() }
        ?: throw JSONException("The release has no build number")
    if (build <= currentBuild) {
      return null
    }

    val asset =
      chooseAsset(release.getJSONArray("assets"), wear, abis)
        ?: throw ApkMissingException("The release has no APK for this device")
    val downloadUrl = asset.getString("browser_download_url")
    val apiDownloadUrl = asset.optString("url").takeIf { it.isNotEmpty() }
    val size = asset.optLong("size", -1L).takeIf { it > 0 } ?: -1L
    val sha256 = asset.optString("sha256").takeIf { SHA256.matches(it) }

    val commits = lines.filter { it.startsWith("- ") }.map { it.removePrefix("- ") }
    val shortHash = currentHash.take(SHORT_HASH_LENGTH)
    val currentIndex =
      if (shortHash.length == SHORT_HASH_LENGTH) {
        commits.indexOfFirst { it.substringBefore(' ') == shortHash }
      } else {
        -1
      }
    val newCommits =
      if (currentIndex >= 0) {
        commits.subList(0, currentIndex)
      } else {
        commits.take((build - currentBuild).coerceAtMost(MAX_CHANGES))
      }
    val notes = if (release.optBoolean("prerelease")) emptyList() else writtenNotes(lines)
    return UpdateInfo(
      build,
      downloadUrl,
      notes.ifEmpty { newCommits.map { it.substringAfter(' ') } },
      apiDownloadUrl = apiDownloadUrl,
      size = size,
      sha256 = sha256,
    )
  }

  /**
   * A stable release's written notes, without the build line, Markdown marks or any list of
   * commits, or nothing when it has none.
   */
  private fun writtenNotes(lines: List<String>): List<String> =
    lines
      .filterNot { it.isEmpty() || BUILD_LINE.matches(it) || it.startsWith("- ") }
      .takeWhile { !it.startsWith("Changes since") }
      .map { it.removePrefix("## ").removePrefix("* ") }

  private fun versionName(context: Context): String =
    try {
      context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
    } catch (e: Exception) {
      ""
    }
}
