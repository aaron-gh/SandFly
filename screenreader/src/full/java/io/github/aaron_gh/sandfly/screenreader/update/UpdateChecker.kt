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
)

/**
 * Checks GitHub for a newer stable release, and with [Updater.isDevBuildsEnabled] also for a newer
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
 * When GitHub's API refuses the check with 403 or 429, as it does past 60 requests an hour from one
 * address, or can't be reached, the same releases are read from sandfly.dev, which asks GitHub
 * itself. That list is only trusted for download addresses on GitHub; the APK's signing key is
 * checked before it is installed, as for any download.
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
  /** SandFly's phone and watch builds, for the move from Backtalk Aaron. */
  @VisibleForTesting const val MOVE_PHONE_APK_NAME = PHONE_APK_NAME
  @VisibleForTesting const val MOVE_WATCH_APK_NAME = WATCH_APK_NAME
  private const val SHORT_HASH_LENGTH = 7
  private const val MAX_CHANGES = 50
  private const val TIMEOUT_MS = 30_000

  /** SandFly's releases as sandfly.dev lists them, when GitHub's API refuses the check. */
  private const val FALLBACK_URL = "https://sandfly.dev/releases.json"
  @VisibleForTesting const val MAX_FALLBACK_BYTES = 256 * 1024
  private const val MAX_FALLBACK_BODY = 64 * 1024
  private const val MAX_FALLBACK_ASSETS = 20
  /** The hosts that GitHub's release downloads are served from. */
  private val DOWNLOAD_HOSTS = setOf("github.com", "objects.githubusercontent.com")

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
    val urls = listOfNotNull(STABLE_RELEASE_URL, DEV_RELEASE_URL.takeIf { Updater.isDevBuildsEnabled(context) })
    var attempt = 0
    while (true) {
      val releases =
        try {
          urls.mapNotNull { fetchRelease(context, it) }
        } catch (e: IOException) {
          if (!usesFallback(e)) throw e
          LogUtils.w(TAG, "GitHub refused the update check (%s); asking sandfly.dev", e)
          try {
            fallbackReleases(fetchFallback(context), Updater.isDevBuildsEnabled(context))
          } catch (fallbackError: Exception) {
            LogUtils.w(TAG, "sandfly.dev has no releases either: %s", fallbackError)
            throw e
          }
        }
      if (releases.isEmpty()) {
        throw IOException("GitHub has no SandFly release")
      }
      try {
        return newest(releases, BuildConfig.COMMIT_COUNT, BuildConfig.COMMIT_HASH, apkName())
      } catch (e: ApkMissingException) {
        // CI replaces a development build's APK by deleting it and uploading the new one, which
        // takes a while; a check in between finds the release without it.
        if (attempt++ >= PUBLISHING_RETRIES) throw e
        Thread.sleep(PUBLISHING_WAIT_MS)
      }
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
    apkName: String = PHONE_APK_NAME,
  ): UpdateInfo? =
    releases.mapNotNull { parseRelease(it, currentBuild, currentHash, apkName) }.maxByOrNull {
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
        parseMove(it, BuildConfig.COMMIT_HASH, moveApkName())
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

  /**
   * Whether the failed request to GitHub's API is answered from sandfly.dev instead: GitHub refused
   * it with 403 or 429, its rate limits, or couldn't be reached. Other answers are GitHub's.
   */
  @VisibleForTesting
  fun usesFallback(e: IOException): Boolean =
    e !is HttpStatusException ||
      e.code == HttpURLConnection.HTTP_FORBIDDEN ||
      e.code == HTTP_TOO_MANY_REQUESTS

  private const val HTTP_TOO_MANY_REQUESTS = 429

  @WorkerThread
  private fun fetchFallback(context: Context): String =
    NetworkForeground.run {
      val connection = openConnection(context, FALLBACK_URL)
      try {
        connection.setRequestProperty("Accept", "application/json")
        val code = connection.responseCode
        if (code != HttpURLConnection.HTTP_OK) {
          throw IOException("sandfly.dev returned HTTP $code")
        }
        String(connection.inputStream.use { readAtMost(it, MAX_FALLBACK_BYTES) }, Charsets.UTF_8)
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
   * with [devBuilds] the development builds. Only APKs downloaded from GitHub are kept, and a release
   * without one is left out. The list comes from outside, so its sizes are bounded.
   */
  @VisibleForTesting
  fun fallbackReleases(json: String, devBuilds: Boolean): List<String> {
    if (json.length > MAX_FALLBACK_BYTES) throw JSONException("The list is too long")
    val list = JSONObject(json)
    return listOfNotNull("stable", "dev".takeIf { devBuilds }).mapNotNull { channel ->
      list.optJSONObject(channel)?.let { fallbackRelease(it) }
    }
  }

  private fun fallbackRelease(channel: JSONObject): String? {
    var body = channel.optString("body").take(MAX_FALLBACK_BODY)
    val build = channel.optInt("build", 0)
    if (BUILD_LINE.find(body) == null && build > 0) {
      body = "build: $build\n$body"
    }
    val assets = JSONArray()
    val listed = channel.optJSONArray("assets") ?: return null
    for (i in 0 until minOf(listed.length(), MAX_FALLBACK_ASSETS)) {
      val asset = listed.optJSONObject(i) ?: continue
      val name = asset.optString("name")
      val url = asset.optString("url")
      if (name.isEmpty() || name.length > 100 || !isGitHubDownload(url)) continue
      assets.put(
        JSONObject()
          .put("name", name)
          .put("browser_download_url", url)
          .put("size", asset.optLong("size", -1L))
      )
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

  /** Parses a SandFly release as a move, which is offered whatever its build. */
  @VisibleForTesting
  fun parseMove(
    json: String,
    currentHash: String,
    apkName: String = MOVE_PHONE_APK_NAME,
  ): UpdateInfo? = parseRelease(json, currentBuild = 0, currentHash, apkName)?.copy(move = true)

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

  private fun apkName(): String =
    if (FormFactorUtils.isAndroidWear()) WATCH_APK_NAME else PHONE_APK_NAME

  private fun moveApkName(): String =
    if (FormFactorUtils.isAndroidWear()) MOVE_WATCH_APK_NAME else MOVE_PHONE_APK_NAME

  @VisibleForTesting
  fun parseRelease(
    json: String,
    currentBuild: Int,
    currentHash: String,
    apkName: String = PHONE_APK_NAME,
  ): UpdateInfo? {
    val release = JSONObject(json)
    val lines = release.optString("body").lines().map { it.trim() }
    val build =
      lines.firstNotNullOfOrNull { BUILD_LINE.matchEntire(it)?.groupValues?.get(1)?.toIntOrNull() }
        ?: throw JSONException("The release has no build number")
    if (build <= currentBuild) {
      return null
    }

    val assets = release.getJSONArray("assets")
    val asset =
      (0 until assets.length())
        .map { assets.getJSONObject(it) }
        .firstOrNull { it.optString("name") == apkName }
        ?: throw ApkMissingException("The release has no $apkName")
    val downloadUrl = asset.getString("browser_download_url")
    val apiDownloadUrl = asset.optString("url").takeIf { it.isNotEmpty() }
    val size = asset.optLong("size", -1L).takeIf { it > 0 } ?: -1L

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
