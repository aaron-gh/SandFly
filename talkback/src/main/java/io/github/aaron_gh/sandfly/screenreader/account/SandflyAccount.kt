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

package com.google.android.accessibility.talkback.account

import android.content.Context
import androidx.core.content.edit
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONException
import org.json.JSONObject

/** The SandFly account signed in on this device. */
data class Account(val token: String, val id: String, val name: String, val email: String)

/** A request SandFly's server refused, with its error [code] and anything it added. */
class AccountException(val code: String, val status: Int, val details: JSONObject) :
  IOException("$code ($status)")

/**
 * SandFly accounts, on SandFly's server: an email address and a name. Every sign-in sends a code to
 * the address. The SandFly directory and Settings sync use the account.
 */
object SandflyAccount {
  /** SandFly's server, which also serves the SandFly directory and SandFly Pro. */
  const val SERVER = "https://sandfly-ai.aaron-graham-hewitt.workers.dev"
  /** Not in settings files or sync: the token is this device's sign-in. */
  const val PREFS = "sandfly_account"
  private const val KEY_TOKEN = "token"
  private const val KEY_ID = "id"
  private const val KEY_NAME = "name"
  private const val KEY_EMAIL = "email"
  private const val CONNECT_TIMEOUT_MS = 15_000
  private const val READ_TIMEOUT_MS = 30_000
  private const val MAX_ANSWER_BYTES = 64 * 1024

  private val listeners = mutableListOf<() -> Unit>()

  fun get(context: Context): Account? {
    val prefs = prefs(context)
    val token = prefs.getString(KEY_TOKEN, null) ?: return null
    return Account(
      token,
      prefs.getString(KEY_ID, "").orEmpty(),
      prefs.getString(KEY_NAME, "").orEmpty(),
      prefs.getString(KEY_EMAIL, "").orEmpty(),
    )
  }

  /** The sign-in token of this device, or null when no account is signed in. */
  @JvmStatic fun token(context: Context): String? = prefs(context).getString(KEY_TOKEN, null)

  /** Called on any thread when an account signs in or out, or its name changes. */
  fun addListener(listener: () -> Unit) = synchronized(listeners) { listeners.add(listener) }

  fun removeListener(listener: () -> Unit) = synchronized(listeners) { listeners.remove(listener) }

  private fun changed() = synchronized(listeners) { listeners.toList() }.forEach { it() }

  /** Has SandFly's server email a sign-in code to [email]. */
  @Throws(IOException::class)
  fun startSignIn(email: String) {
    request("POST", "/account/start", null, JSONObject().put("email", email.trim()))
  }

  /**
   * Signs in with the [code] sent to [email]. A new account needs [name]: without it, this throws an
   * [AccountException] with the code "name", and the code can be used again with a name.
   */
  @Throws(IOException::class)
  fun signIn(context: Context, email: String, code: String, name: String?): Account {
    val body = JSONObject().put("email", email.trim()).put("code", code.trim())
    name?.let { body.put("name", it.trim()) }
    val answer = request("POST", "/account/verify", null, body)
    val account =
      Account(answer.getString("token"), answer.optString("id"), answer.optString("name"), answer.optString("email"))
    prefs(context).edit(commit = true) {
      putString(KEY_TOKEN, account.token)
      putString(KEY_ID, account.id)
      putString(KEY_NAME, account.name)
      putString(KEY_EMAIL, account.email)
    }
    changed()
    return account
  }

  @Throws(IOException::class)
  fun rename(context: Context, name: String) {
    val answer = authorized(context, "POST", "/account/name", JSONObject().put("name", name.trim()))
    prefs(context).edit(commit = true) { putString(KEY_NAME, answer.optString("name")) }
    changed()
  }

  /** Signs out on this device. The server forgets the token if it can be reached. */
  fun signOut(context: Context) {
    try {
      authorized(context, "POST", "/account/signout", JSONObject())
    } catch (e: IOException) {
      // Signed out here all the same.
    }
    forget(context)
  }

  /** Forgets the account on this device, as when the server no longer knows its token. */
  @JvmStatic
  fun forget(context: Context) {
    if (prefs(context).contains(KEY_TOKEN)) {
      prefs(context).edit(commit = true) { clear() }
      changed()
    }
  }

  private fun authorized(context: Context, method: String, path: String, body: JSONObject?): JSONObject {
    val token = token(context) ?: throw AccountException("token", 401, JSONObject())
    return try {
      request(method, path, token, body)
    } catch (e: AccountException) {
      if (e.code == "token" || e.code == "account_banned") forget(context)
      throw e
    }
  }

  private fun prefs(context: Context) =
    context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

  private fun request(method: String, path: String, token: String?, body: JSONObject?): JSONObject {
    val connection = URL(SERVER + path).openConnection() as HttpURLConnection
    try {
      connection.connectTimeout = CONNECT_TIMEOUT_MS
      connection.readTimeout = READ_TIMEOUT_MS
      connection.instanceFollowRedirects = false
      connection.requestMethod = method
      connection.setRequestProperty("User-Agent", "SandFly")
      token?.let { connection.setRequestProperty("Authorization", "Bearer $it") }
      if (body != null) {
        val bytes = body.toString().toByteArray()
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json")
        connection.setFixedLengthStreamingMode(bytes.size)
        connection.outputStream.use { it.write(bytes) }
      }
      val status = connection.responseCode
      if (status != HttpURLConnection.HTTP_OK) {
        val details = connection.errorStream?.use { parse(it) } ?: JSONObject()
        throw AccountException(details.optString("error").ifEmpty { "http" }, status, details)
      }
      return connection.inputStream.use { parse(it) }
    } finally {
      connection.disconnect()
    }
  }

  private fun parse(input: InputStream): JSONObject {
    val out = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (out.size() <= MAX_ANSWER_BYTES) {
      val read = input.read(buffer)
      if (read < 0) break
      out.write(buffer, 0, read)
    }
    if (out.size() > MAX_ANSWER_BYTES) throw IOException("The answer is too large")
    return try {
      JSONObject(out.toString("UTF-8"))
    } catch (e: JSONException) {
      throw IOException("The answer could not be read")
    }
  }
}
