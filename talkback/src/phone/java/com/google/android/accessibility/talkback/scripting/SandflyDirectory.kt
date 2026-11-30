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

package com.google.android.accessibility.talkback.scripting

import android.content.Context
import androidx.core.content.edit
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** What the SandFly directory lists. */
enum class DirectoryKind(val api: String) {
  SCRIPT("script"),
  THEME("theme"),
}

/** A script or sound theme in the SandFly directory, at its current version. */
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
)

data class DirectoryPage(val items: List<DirectoryItem>, val more: Boolean)

/** The directory account on this phone. */
data class DirectoryAccount(val token: String, val name: String, val email: String)

/** A request the directory refused, with its error [code] and anything it added, as DIRECTORY.md lists. */
class DirectoryException(val code: String, val status: Int, val details: JSONObject) :
  IOException("$code ($status)")

/**
 * The SandFly directory: scripts and sound themes that SandFly users upload, on SandFly's server.
 * Browsing and downloading need no account; uploading needs one, made with an email address.
 */
object SandflyDirectory {
  private const val SERVER = "https://sandfly-ai.aaron-graham-hewitt.workers.dev"
  /** What a script's or theme's origin starts with when it came from the directory. */
  const val ORIGIN = "sandfly-directory"
  private const val SEPARATOR = "\n"
  /** Not in settings files or sync: the token is this phone's sign-in. */
  const val PREFS = "sandfly_directory"
  private const val KEY_TOKEN = "token"
  private const val KEY_NAME = "name"
  private const val KEY_EMAIL = "email"
  private const val CONNECT_TIMEOUT_MS = 15_000
  private const val READ_TIMEOUT_MS = 60_000
  private const val MAX_ANSWER_BYTES = 4 * 1024 * 1024
  private const val MAX_IDS = 200

  /** The origin kept with a script or theme installed from the directory item [id]. */
  fun originOf(id: String): String = ORIGIN + SEPARATOR + id

  /** The directory item of [origin], or null when it isn't from the directory. */
  fun itemOf(origin: String): String? =
    origin.takeIf { it.startsWith(ORIGIN + SEPARATOR) }?.substringAfter(SEPARATOR)?.ifEmpty { null }

  /** The address of the current file of the item [id]. [count] counts it as a download. */
  fun fileUrl(id: String, count: Boolean): String =
    "$SERVER/directory/file/${encode(id)}" + if (count) "?count=1" else ""

  @Throws(IOException::class)
  fun list(kind: DirectoryKind, query: String, offset: Int): DirectoryPage {
    val q = query.trim().takeIf { it.isNotEmpty() }?.let { "&q=" + encode(it) }.orEmpty()
    val answer = request("GET", "/directory?kind=${kind.api}$q&offset=$offset")
    return DirectoryPage(items(answer.optJSONArray("items")), answer.optBoolean("more"))
  }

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
  // Account

  fun account(context: Context): DirectoryAccount? {
    val prefs = prefs(context)
    val token = prefs.getString(KEY_TOKEN, null) ?: return null
    return DirectoryAccount(token, prefs.getString(KEY_NAME, "").orEmpty(), prefs.getString(KEY_EMAIL, "").orEmpty())
  }

  /** Has the directory email a sign-in code to [email]. */
  @Throws(IOException::class)
  fun startSignIn(email: String) {
    request("POST", "/directory/account/start", JSONObject().put("email", email.trim()))
  }

  /**
   * Signs in with the [code] sent to [email]. A new account needs [name]: without it, this throws
   * a [DirectoryException] with the code "name".
   */
  @Throws(IOException::class)
  fun signIn(context: Context, email: String, code: String, name: String?): DirectoryAccount {
    val body = JSONObject().put("email", email.trim()).put("code", code.trim())
    name?.let { body.put("name", it.trim()) }
    val answer = request("POST", "/directory/account/verify", body)
    val account =
      DirectoryAccount(answer.getString("token"), answer.optString("name"), answer.optString("email"))
    prefs(context).edit {
      putString(KEY_TOKEN, account.token)
      putString(KEY_NAME, account.name)
      putString(KEY_EMAIL, account.email)
    }
    return account
  }

  @Throws(IOException::class)
  fun rename(context: Context, name: String) {
    val answer = authorized(context, "POST", "/directory/account/name", JSONObject().put("name", name.trim()))
    prefs(context).edit { putString(KEY_NAME, answer.optString("name")) }
  }

  /** Signs out on this phone. The server forgets the token if it can be reached. */
  fun signOut(context: Context) {
    try {
      authorized(context, "POST", "/directory/account/signout", JSONObject())
    } catch (e: IOException) {
      // Signed out here all the same.
    }
    forget(context)
  }

  private fun forget(context: Context) = prefs(context).edit { clear() }

  @Throws(IOException::class)
  fun mine(context: Context): List<DirectoryItem> =
    items(authorized(context, "GET", "/directory/mine", null).optJSONArray("items"))

  @Throws(IOException::class)
  fun delete(context: Context, id: String) {
    authorized(context, "DELETE", "/directory/item?id=" + encode(id), null)
  }

  /** Uploads the script or theme in [file] as [kind]. */
  @Throws(IOException::class)
  fun upload(context: Context, kind: DirectoryKind, file: File): DirectoryItem {
    val account = account(context) ?: throw DirectoryException("token", 401, JSONObject())
    val answer =
      try {
        open("POST", "$SERVER/directory/upload?kind=${kind.api}", account.token, file) { readJson(it) }
      } catch (e: DirectoryException) {
        if (e.code == "token" || e.code == "banned") forget(context)
        throw e
      }
    return item(answer.getJSONObject("item")) ?: throw IOException("The answer could not be read")
  }

  private fun authorized(context: Context, method: String, path: String, body: JSONObject?): JSONObject {
    val account = account(context) ?: throw DirectoryException("token", 401, JSONObject())
    return try {
      open(method, SERVER + path, account.token, body) { readJson(it) }
    } catch (e: DirectoryException) {
      if (e.code == "token" || e.code == "banned") forget(context)
      throw e
    }
  }

  private fun prefs(context: Context) =
    context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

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
        throw DirectoryException(details.optString("error").ifEmpty { "http" }, status, details)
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
    )
  }

  private fun JSONObject.text(key: String): String? = if (isNull(key)) null else optString(key).ifEmpty { null }

  private fun encode(text: String): String = URLEncoder.encode(text, "UTF-8").replace("+", "%20")
}
