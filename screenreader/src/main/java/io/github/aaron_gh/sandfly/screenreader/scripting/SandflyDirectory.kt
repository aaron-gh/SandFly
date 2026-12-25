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

package io.github.aaron_gh.sandfly.screenreader.scripting

import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.account.AccountDialogs
import io.github.aaron_gh.sandfly.screenreader.account.AccountException
import io.github.aaron_gh.sandfly.screenreader.account.SandflyAccount
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** What the SandFly directory lists, and the name of each kind of upload. */
enum class DirectoryKind(val api: String, val title: Int) {
  SCRIPT("script", R.string.directory_kind_script),
  THEME("theme", R.string.directory_kind_theme),
  MACRO("macro", R.string.directory_kind_macro),
  GESTURE_PROFILE("gesture_profile", R.string.directory_kind_gesture_profile),
  KEYMAP("keymap", R.string.directory_kind_keymap),
  APP("app", R.string.directory_kind_app),
}

/** The orders the SandFly directory lists items in. */
enum class DirectorySort(val api: String, val title: Int) {
  NAME("name", R.string.directory_sort_name),
  NAME_DESCENDING("name_desc", R.string.directory_sort_name_descending),
  ADDED("added", R.string.directory_sort_added),
  UPDATED("updated", R.string.directory_sort_updated),
  RATING("rating", R.string.directory_sort_rating),
  DOWNLOADS("downloads", R.string.directory_sort_downloads),
}

/** A category that uploaders list their items under, with how many listed items it holds. */
data class DirectoryCategory(val id: String, val name: String, val items: Int)

/** An item in the SandFly directory, at its current version. */
data class DirectoryItem(
  val id: String,
  val kind: DirectoryKind,
  val key: String,
  val name: String,
  val author: String?,
  val uploader: String?,
  val description: String?,
  val version: String,
  val signed: Boolean,
  val size: Long,
  val fileName: String,
  val downloads: Long,
  /** Set in the uploader's own list when SandFly's developer deleted the item. */
  val deleted: Boolean = false,
  /** Why SandFly's developer deleted it. */
  val deletedReason: String? = null,
  /** In the uploader's own list: the versions SandFly's developer deleted, each with the reason. */
  val deletedVersions: List<Pair<String, String>> = emptyList(),
  /** The average rating of its reviews, or null without reviews. */
  val rating: Double? = null,
  /** How many reviews it has. */
  val ratings: Int = 0,
  /** The ID of its category, or null without one. */
  val category: String? = null,
  val categoryName: String? = null,
)

data class DirectoryPage(val items: List<DirectoryItem>, val more: Boolean)

/**
 * The SandFly directory: scripts, sound themes and SandFly items such as macros that SandFly users
 * upload, on SandFly's server. Browsing and downloading need no account; uploading needs a SandFly
 * account.
 */
object SandflyDirectory {
  private const val SERVER = SandflyAccount.SERVER
  /** What a script's or theme's origin starts with when it came from the directory. */
  const val ORIGIN = "sandfly-directory"
  private const val SEPARATOR = "\n"
  private const val CONNECT_TIMEOUT_MS = 15_000
  private const val READ_TIMEOUT_MS = 60_000
  private const val MAX_ANSWER_BYTES = 4 * 1024 * 1024
  private const val MAX_IDS = 200

  /** Compares two versions number by number; missing numbers count as 0. */
  fun compareVersions(a: String, b: String): Int {
    val x = numbers(a)
    val y = numbers(b)
    for (i in 0 until maxOf(x.size, y.size)) {
      val c = (x.getOrNull(i) ?: 0L).compareTo(y.getOrNull(i) ?: 0L)
      if (c != 0) return c
    }
    return 0
  }

  private fun numbers(version: String): List<Long> =
    NUMBER.findAll(version).take(MAX_PARTS).mapNotNull { it.value.take(18).toLongOrNull() }.toList()

  private val NUMBER = Regex("\\d+")
  private const val MAX_PARTS = 8

  /** The origin kept with a script or theme installed from the directory item [id]. */
  fun originOf(id: String): String = ORIGIN + SEPARATOR + id

  /** The directory item of [origin], or null when it isn't from the directory. */
  fun itemOf(origin: String): String? =
    origin.takeIf { it.startsWith(ORIGIN + SEPARATOR) }?.substringAfter(SEPARATOR)?.ifEmpty { null }

  /** The address of the current file of the item [id]. [count] counts it as a download. */
  fun fileUrl(id: String, count: Boolean): String =
    "$SERVER/directory/file/${encode(id)}" + if (count) "?count=1" else ""

  /**
   * One page of the items of [kind] found by [query], in [sort] order, in the category [category]
   * ([NO_CATEGORY] for those without one, null for every category).
   */
  @Throws(IOException::class)
  fun list(
    kind: DirectoryKind,
    query: String,
    offset: Int,
    sort: DirectorySort = DirectorySort.NAME,
    category: String? = null,
  ): DirectoryPage {
    val q = query.trim().takeIf { it.isNotEmpty() }?.let { "&q=" + encode(it) }.orEmpty()
    val c = category?.let { "&category=" + encode(it) }.orEmpty()
    val answer = request("GET", "/directory?kind=${kind.api}$q$c&sort=${sort.api}&offset=$offset")
    return DirectoryPage(items(answer.optJSONArray("items")), answer.optBoolean("more"))
  }

  /** What [list] takes as the category of items without one. */
  const val NO_CATEGORY = "none"

  /** The categories for items of [kind], by name. */
  @Throws(IOException::class)
  fun categories(kind: DirectoryKind): List<DirectoryCategory> {
    val array = request("GET", "/directory/categories?kind=${kind.api}").optJSONArray("categories")
    return (0 until (array?.length() ?: 0)).mapNotNull { index ->
      val o = array?.optJSONObject(index) ?: return@mapNotNull null
      DirectoryCategory(o.optString("id").ifEmpty { return@mapNotNull null }, o.optString("name"), o.optInt("items"))
    }
  }

  /** Puts the account's item [id] in the category [category], or in none when null. */
  @Throws(IOException::class)
  fun setCategory(context: Context, id: String, category: String?): DirectoryItem {
    val body = JSONObject().put("id", id).put("category", category ?: JSONObject.NULL)
    val answer = authorized(context, "POST", "/directory/item/category", body)
    return item(answer.getJSONObject("item")) ?: throw IOException("The answer could not be read")
  }

  /** The item of [kind] whose key is [key], such as a script's ID, or null when there is none. */
  @Throws(IOException::class)
  fun find(kind: DirectoryKind, key: String): DirectoryItem? =
    list(kind, key, 0).items.firstOrNull { it.key == key }

  /** The current versions of the items [ids], by ID. Deleted items are left out. */
  @Throws(IOException::class)
  fun versions(ids: Collection<String>): Map<String, DirectoryItem> =
    ids.distinct().chunked(MAX_IDS).flatMap { part ->
      val answer = request("POST", "/directory/versions", JSONObject().put("ids", JSONArray(part)))
      items(answer.optJSONArray("items"))
    }.associateBy { it.id }

  /** The current file of the item [id], at most [maxBytes]. */
  @Throws(IOException::class)
  fun download(id: String, maxBytes: Int, count: Boolean = false): ByteArray =
    open("GET", fileUrl(id, count), null, null) { it.readAtMost(maxBytes + 1) }.also {
      if (it.size > maxBytes) throw IOException("The file is too large")
    }

  @Throws(IOException::class)
  fun report(id: String, reason: String) {
    request("POST", "/directory/report", JSONObject().put("id", id).put("reason", reason))
  }

  // ---------------------------------------------------------------------------------------------
  // Uploads, with the SandFly account

  @Throws(IOException::class)
  fun mine(context: Context): List<DirectoryItem> =
    items(authorized(context, "GET", "/directory/mine", null).optJSONArray("items"))

  @Throws(IOException::class)
  fun delete(context: Context, id: String) {
    authorized(context, "DELETE", "/directory/item?id=" + encode(id), null)
  }

  /** Uploads the item of [kind] in [file]. */
  @Throws(IOException::class)
  fun upload(context: Context, kind: DirectoryKind, file: File): DirectoryItem {
    val token = SandflyAccount.token(context) ?: throw AccountException("token", 401, JSONObject())
    val answer =
      try {
        open("POST", "$SERVER/directory/upload?kind=${kind.api}", token, file) { readJson(it) }
      } catch (e: AccountException) {
        if (e.code == "token" || e.code == "account_banned") SandflyAccount.forget(context)
        throw e
      }
    return item(answer.getJSONObject("item")) ?: throw IOException("The answer could not be read")
  }

  /** What a failed review request means, for the person. */
  fun reviewMessageOf(context: Context, error: Throwable): String =
    if (error is AccountException && error.code == "removed") context.getString(R.string.directory_review_error_removed)
    else messageOf(context, error)

  /** What a failed directory request means, for the person. */
  fun messageOf(context: Context, error: Throwable): String {
    if (error !is AccountException) return AccountDialogs.messageOf(context, error)
    val details = error.details
    return when (error.code) {
      "banned" -> context.getString(R.string.directory_error_banned)
      "taken" -> context.getString(R.string.directory_error_taken)
      "removed" ->
        listOfNotNull(
          context.getString(R.string.directory_error_removed),
          details.text("reason")?.let { context.getString(R.string.directory_review_reason, it) },
        ).joinToString("\n\n")
      "version" -> context.getString(R.string.directory_error_version, details.optString("current"))
      "unchanged" -> context.getString(R.string.directory_error_unchanged)
      "duplicate" -> context.getString(R.string.directory_error_duplicate, details.optString("of"))
      "rights" -> context.getString(R.string.directory_error_rights)
      "large" -> context.getString(R.string.directory_error_large)
      "invalid" -> context.getString(R.string.directory_error_invalid, details.optString("message"))
      "own" -> context.getString(R.string.directory_review_error_own)
      "owner" -> context.getString(R.string.directory_review_error_owner)
      "text" -> context.getString(R.string.directory_review_error_text)
      "revisions" -> context.getString(R.string.directory_review_error_revisions)
      "not found" -> context.getString(R.string.directory_review_error_not_found)
      "category" -> context.getString(R.string.directory_error_category)
      else -> AccountDialogs.messageOf(context, error)
    }
  }

  // ---------------------------------------------------------------------------------------------
  // Reviews and notifications

  /** One page of the reviews of the item [itemId], newest first. */
  @Throws(IOException::class)
  fun reviews(context: Context, itemId: String, offset: Int): ReviewPage {
    val answer = optional(context, "GET", "/directory/reviews?item=${encode(itemId)}&offset=$offset")
    return ReviewPage(
      DirectoryReviews.item(answer.getJSONObject("item")),
      DirectoryReviews.posts(answer.optJSONArray("reviews")),
      answer.optBoolean("more"),
      answer.optJSONObject("mine")?.let(DirectoryReviews::post),
    )
  }

  /** The review [id], or the review the response [id] answers, with its revisions. */
  @Throws(IOException::class)
  fun review(context: Context, id: String): ReviewDetails {
    val answer = optional(context, "GET", "/directory/review?id=${encode(id)}")
    return ReviewDetails(
      DirectoryReviews.item(answer.getJSONObject("item")),
      DirectoryReviews.post(answer.getJSONObject("review")) ?: throw IOException("The answer could not be read"),
      DirectoryReviews.revisions(answer.optJSONArray("revisions")),
      DirectoryReviews.revisions(answer.optJSONArray("response_revisions")),
    )
  }

  /** Writes the account's review of the item [itemId], or changes it. */
  @Throws(IOException::class)
  fun writeReview(context: Context, itemId: String, rating: Int, text: String) {
    authorized(context, "POST", "/directory/review", JSONObject().put("item", itemId).put("rating", rating).put("text", text))
  }

  /** Writes the uploader's response to the review [reviewId], or changes it. */
  @Throws(IOException::class)
  fun writeResponse(context: Context, reviewId: String, text: String) {
    authorized(context, "POST", "/directory/response", JSONObject().put("review", reviewId).put("text", text))
  }

  /** Deletes the account's own review or response [post]. */
  @Throws(IOException::class)
  fun deletePost(context: Context, post: DirectoryPost) {
    val path = if (post.isReview) "/directory/review" else "/directory/response"
    authorized(context, "DELETE", "$path?id=" + encode(post.id), null)
  }

  /** Reports the review or response [id]. */
  @Throws(IOException::class)
  fun reportPost(id: String, reason: String) {
    request("POST", "/directory/reviews/report", JSONObject().put("id", id).put("reason", reason))
  }

  /** One page of the account's notifications, newest first, or only those after [after]. */
  @Throws(IOException::class)
  fun notifications(context: Context, offset: Int, after: Long = 0): NotificationPage {
    val answer = authorized(context, "GET", "/directory/notifications?offset=$offset&after=$after", null)
    return NotificationPage(
      DirectoryReviews.notifications(answer.optJSONArray("notifications")),
      answer.optBoolean("more"),
      answer.optInt("unread"),
    )
  }

  /** Marks the account's notifications up to [upTo] read. */
  @Throws(IOException::class)
  fun markNotificationsRead(context: Context, upTo: Long) {
    authorized(context, "POST", "/directory/notifications/read", JSONObject().put("up_to", upTo))
  }

  /** A request with the account's token when one is signed in, for what it shows only to it. */
  private fun optional(context: Context, method: String, path: String): JSONObject =
    open(method, SERVER + path, SandflyAccount.token(context), null) { readJson(it) }

  private fun authorized(context: Context, method: String, path: String, body: JSONObject?): JSONObject {
    val token = SandflyAccount.token(context) ?: throw AccountException("token", 401, JSONObject())
    return try {
      open(method, SERVER + path, token, body) { readJson(it) }
    } catch (e: AccountException) {
      if (e.code == "token" || e.code == "account_banned") SandflyAccount.forget(context)
      throw e
    }
  }

  // ---------------------------------------------------------------------------------------------
  // Requests

  private fun request(method: String, path: String, body: JSONObject? = null): JSONObject =
    open(method, SERVER + path, null, body) { readJson(it) }

  private fun readJson(input: InputStream): JSONObject {
    val bytes = input.readAtMost(MAX_ANSWER_BYTES + 1)
    if (bytes.size > MAX_ANSWER_BYTES) throw IOException("The answer is too large")
    return try {
      JSONObject(bytes.decodeToString())
    } catch (e: JSONException) {
      throw IOException("The answer could not be read")
    }
  }

  /** Sends a request with [body], a JSON object or a file, and reads a successful answer. */
  private fun <T> open(
    method: String,
    url: String,
    token: String?,
    body: Any?,
    read: (InputStream) -> T,
  ): T {
    val connection = URL(url).openConnection() as HttpURLConnection
    try {
      connection.connectTimeout = CONNECT_TIMEOUT_MS
      connection.readTimeout = READ_TIMEOUT_MS
      connection.instanceFollowRedirects = false
      connection.requestMethod = method
      connection.setRequestProperty("User-Agent", "SandFly")
      token?.let { connection.setRequestProperty("Authorization", "Bearer $it") }
      when (body) {
        is JSONObject -> {
          val bytes = body.toString().toByteArray()
          connection.doOutput = true
          connection.setRequestProperty("Content-Type", "application/json")
          connection.setFixedLengthStreamingMode(bytes.size)
          connection.outputStream.use { it.write(bytes) }
        }
        is File -> {
          connection.doOutput = true
          connection.setRequestProperty("Content-Type", "application/octet-stream")
          connection.setFixedLengthStreamingMode(body.length())
          connection.outputStream.use { out -> body.inputStream().use { it.copyTo(out) } }
        }
      }
      val status = connection.responseCode
      if (status != HttpURLConnection.HTTP_OK) {
        val details =
          try {
            connection.errorStream?.use { JSONObject(it.readAtMost(64 * 1024).decodeToString()) }
          } catch (e: JSONException) {
            null
          } ?: JSONObject()
        throw AccountException(details.optString("error").ifEmpty { "http" }, status, details)
      }
      return connection.inputStream.use(read)
    } finally {
      connection.disconnect()
    }
  }

  private fun items(array: JSONArray?): List<DirectoryItem> =
    (0 until (array?.length() ?: 0)).mapNotNull { array?.optJSONObject(it)?.let(::item) }

  private fun item(o: JSONObject): DirectoryItem? {
    val kind = DirectoryKind.entries.firstOrNull { it.api == o.optString("kind") } ?: return null
    return DirectoryItem(
      id = o.optString("id").ifEmpty { return null },
      kind = kind,
      key = o.optString("key"),
      name = o.optString("name"),
      author = o.text("author"),
      uploader = o.text("uploader"),
      description = o.text("description"),
      version = o.optString("version"),
      signed = o.optBoolean("signed"),
      size = o.optLong("size"),
      fileName = o.optString("file_name"),
      downloads = o.optLong("downloads"),
      deleted = !o.isNull("deleted_at") && o.has("deleted_at"),
      deletedReason = o.text("deleted_reason"),
      deletedVersions =
        o.optJSONArray("deleted_versions").let { versions ->
          (0 until (versions?.length() ?: 0)).mapNotNull { index ->
            val version = versions?.optJSONObject(index) ?: return@mapNotNull null
            version.text("reason")?.let { version.optString("version") to it }
          }
        },
      rating = if (o.isNull("rating")) null else o.optDouble("rating").takeUnless { it.isNaN() },
      ratings = o.optInt("ratings"),
      category = o.text("category"),
      categoryName = o.text("category_name"),
    )
  }

  private fun JSONObject.text(key: String): String? = if (isNull(key)) null else optString(key).ifEmpty { null }

  private fun encode(text: String): String = URLEncoder.encode(text, "UTF-8").replace("+", "%20")
}

/** Reads at most [limit] bytes. */
fun InputStream.readAtMost(limit: Int): ByteArray {
  val out = ByteArrayOutputStream()
  val buffer = ByteArray(16 * 1024)
  while (out.size() < limit) {
    val read = read(buffer, 0, minOf(buffer.size, limit - out.size()))
    if (read < 0) break
    out.write(buffer, 0, read)
  }
  return out.toByteArray()
}
