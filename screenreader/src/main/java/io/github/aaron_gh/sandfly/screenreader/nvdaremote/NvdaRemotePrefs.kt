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

package io.github.aaron_gh.sandfly.screenreader.nvdaremote

import android.content.Context
import android.content.SharedPreferences
import androidx.core.os.UserManagerCompat
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.util.UUID
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * NVDA Remote's settings. The relay server, port, mode, connection profiles, the profile in use and
 * Connect when SandFly starts are in SandFly's settings. The channel keys, the certificate
 * fingerprints the user trusted and the last message of the day are in a file of their own,
 * [SECRETS], in credential-protected storage, which settings export, sync and profiles leave out.
 *
 * A connection profile has its own relay server, port, channel key and mode. With a profile in use,
 * NVDA Remote connects with it; otherwise, with Default, the settings of the NVDA Remote screen.
 */
class NvdaRemotePrefs(private val context: Context) {
  private val prefs: SharedPreferences = SharedPreferencesUtils.getSharedPreferences(context)

  /** The secrets file, or null before the phone is first unlocked, when it can't be read. */
  private val secrets: SharedPreferences?
    get() =
      if (UserManagerCompat.isUserUnlocked(context)) {
        context.getSharedPreferences(SECRETS, Context.MODE_PRIVATE)
      } else {
        null
      }

  /** What a session connects to and as what. */
  data class Connection(val host: String, val port: Int, val key: String, val role: NvdaProtocol.Role)

  /** A connection profile: [id] and [name], and what it connects to; its channel key is apart. */
  data class Profile(
    val id: String,
    val name: String,
    val host: String,
    val port: Int,
    val role: NvdaProtocol.Role,
  )

  val host: String
    get() = cleanHost(prefs.getString(KEY_HOST, null)) ?: NvdaProtocol.DEFAULT_HOST

  val port: Int
    get() = parsePort(prefs.getString(KEY_PORT, null)) ?: NvdaProtocol.DEFAULT_PORT

  val role: NvdaProtocol.Role
    get() =
      if (prefs.getString(KEY_MODE, MODE_CONTROLLED) == MODE_CONTROLS) {
        NvdaProtocol.Role.CONTROLS
      } else {
        NvdaProtocol.Role.CONTROLLED
      }

  val connectOnStart: Boolean
    get() = prefs.getBoolean(KEY_CONNECT_ON_START, false)

  var channelKey: String?
    get() = cleanKey(secrets?.getString(KEY_CHANNEL, null))
    set(value) {
      secrets?.edit()?.putString(KEY_CHANNEL, cleanKey(value))?.apply()
    }

  /** The connection to make: of the profile in use, or Default; null without a channel key. */
  fun connection(): Connection? {
    profileInUse()?.let { profile ->
      val key = profileKey(profile.id) ?: return null
      return Connection(profile.host, profile.port, key, profile.role)
    }
    val key = channelKey ?: return null
    return Connection(host, port, key, role)
  }

  /** The connection profiles, in order. */
  fun profiles(): List<Profile> = parseProfiles(prefs.getString(KEY_PROFILES, null))

  fun writeProfiles(profiles: List<Profile>) {
    prefs.edit().putString(KEY_PROFILES, profilesToJson(profiles.take(MAX_PROFILES))).apply()
  }

  /** The profile in use, or null for Default, also when the profile was deleted. */
  fun profileInUse(): Profile? {
    val id = prefs.getString(KEY_PROFILE, "").orEmpty()
    if (id.isEmpty()) return null
    return profiles().firstOrNull { it.id == id }
  }

  /** Uses the profile [id] from now on, or Default for "". */
  fun useProfile(id: String) {
    prefs.edit().putString(KEY_PROFILE, id).apply()
  }

  /** The channel key of the profile [id], or null. */
  fun profileKey(id: String): String? = cleanKey(secrets?.getString(PROFILE_KEY_PREFIX + id, null))

  fun setProfileKey(id: String, key: String?) {
    val clean = cleanKey(key)
    val edit = secrets?.edit() ?: return
    if (clean == null) edit.remove(PROFILE_KEY_PREFIX + id) else edit.putString(PROFILE_KEY_PREFIX + id, clean)
    edit.apply()
  }

  /**
   * Adds a profile called [name] with the settings of Default, its channel key too, and returns
   * it, or null when there are [MAX_PROFILES] already.
   */
  fun addProfile(name: String): Profile? {
    val all = profiles()
    if (all.size >= MAX_PROFILES) return null
    val profile = Profile(UUID.randomUUID().toString(), cleanName(name), host, port, role)
    writeProfiles(all + profile)
    setProfileKey(profile.id, channelKey)
    return profile
  }

  /** Deletes the profile [id] and its channel key; Default is used if it was in use. */
  fun deleteProfile(id: String) {
    writeProfiles(profiles().filterNot { it.id == id })
    setProfileKey(id, null)
    if (prefs.getString(KEY_PROFILE, "") == id) useProfile("")
  }

  /** Changes the profile [id] with [change]. */
  fun updateProfile(id: String, change: (Profile) -> Profile) {
    writeProfiles(profiles().map { if (it.id == id) change(it) else it })
  }

  /** The fingerprint of the certificate the user trusted for [host] and [port], or null. */
  fun trustedFingerprint(host: String, port: Int): String? =
    fingerprints().optString(serverOf(host, port)).takeIf { it.isNotEmpty() }

  /** Trusts the certificate with [fingerprint] for [host] and [port], keeping the last few servers. */
  fun trust(host: String, port: Int, fingerprint: String) {
    val secrets = secrets ?: return
    val old = fingerprints()
    val kept = JSONObject()
    val server = serverOf(host, port)
    // Insertion order: the oldest servers go first.
    val others = old.keys().asSequence().filter { it != server }.toList()
    for (other in others.takeLast(MAX_TRUSTED - 1)) kept.put(other, old.optString(other))
    kept.put(server, fingerprint.lowercase())
    secrets.edit().putString(KEY_FINGERPRINTS, kept.toString()).apply()
  }

  /** Whether [text] differs from the last message of the day of [host], and keeps it. */
  fun isNewMotd(host: String, text: String): Boolean {
    val secrets = secrets ?: return true
    val value = host + "\n" + text.hashCode()
    if (secrets.getString(KEY_MOTD, null) == value) return false
    secrets.edit().putString(KEY_MOTD, value).apply()
    return true
  }

  private fun fingerprints(): JSONObject =
    try {
      JSONObject(secrets?.getString(KEY_FINGERPRINTS, null) ?: "{}")
    } catch (e: JSONException) {
      JSONObject()
    }

  companion object {
    /** The file of the channel key and trusted certificates, which backups leave out. */
    const val SECRETS = "nvda_remote"

    const val KEY_HOST = "pref_nvda_remote_host"
    const val KEY_PORT = "pref_nvda_remote_port"
    const val KEY_MODE = "pref_nvda_remote_mode"
    const val KEY_CONNECT_ON_START = "pref_nvda_remote_connect_on_start"

    /** The connection profiles, a JSON array, without their channel keys. */
    const val KEY_PROFILES = "pref_nvda_remote_profiles"

    /** The ID of the profile in use, or "" for Default. */
    const val KEY_PROFILE = "pref_nvda_remote_profile"
    const val MAX_PROFILES = 50
    private const val MAX_NAME = 100
    private const val PROFILE_KEY_PREFIX = "profile_key:"
    const val MODE_CONTROLLED = "controlled"
    const val MODE_CONTROLS = "controls"
    private const val KEY_CHANNEL = "channel_key"
    private const val KEY_FINGERPRINTS = "trusted_fingerprints"
    private const val KEY_MOTD = "last_motd"
    private const val MAX_TRUSTED = 16
    private const val MAX_HOST = 253
    private const val MAX_KEY = 256

    /** [value] as a host name or address, or null if it isn't one. */
    fun cleanHost(value: String?): String? {
      val host = value?.trim()?.removePrefix("[")?.removeSuffix("]") ?: return null
      if (host.isEmpty() || host.length > MAX_HOST) return null
      return host.takeIf { it.all { c -> c.isLetterOrDigit() || c == '.' || c == '-' || c == ':' } }
    }

    fun parsePort(value: String?): Int? = value?.trim()?.toIntOrNull()?.takeIf { it in 1..65535 }

    fun cleanKey(value: String?): String? =
      value?.trim()?.takeIf { it.isNotEmpty() && it.length <= MAX_KEY && it.none { c -> c.isISOControl() } }

    private fun serverOf(host: String, port: Int) = host.lowercase() + ":" + port

    /** [name] trimmed, without control characters, and at most [MAX_NAME] characters. */
    fun cleanName(name: String): String =
      name.filterNot { it.isISOControl() }.trim().take(MAX_NAME)

    fun modeOf(role: NvdaProtocol.Role): String =
      if (role == NvdaProtocol.Role.CONTROLS) MODE_CONTROLS else MODE_CONTROLLED

    private fun roleOf(mode: String?): NvdaProtocol.Role =
      if (mode == MODE_CONTROLS) NvdaProtocol.Role.CONTROLS else NvdaProtocol.Role.CONTROLLED

    /** The profiles saved as [json], leaving out those that aren't valid. */
    fun parseProfiles(json: String?): List<Profile> {
      if (json.isNullOrEmpty()) return emptyList()
      return try {
        val array = JSONArray(json)
        val ids = HashSet<String>()
        (0 until minOf(array.length(), MAX_PROFILES)).mapNotNull { index ->
          val item = array.optJSONObject(index) ?: return@mapNotNull null
          val id = item.optString("id")
          val host = cleanHost(item.optString("host")) ?: return@mapNotNull null
          val port = parsePort(item.optString("port")) ?: return@mapNotNull null
          val name = cleanName(item.optString("name"))
          if (id.isEmpty() || id.length > MAX_NAME || name.isEmpty() || !ids.add(id)) return@mapNotNull null
          Profile(id, name, host, port, roleOf(item.optString("mode")))
        }
      } catch (e: JSONException) {
        emptyList()
      }
    }

    fun profilesToJson(profiles: List<Profile>): String {
      val array = JSONArray()
      for (profile in profiles) {
        array.put(
          JSONObject()
            .put("id", profile.id)
            .put("name", profile.name)
            .put("host", profile.host)
            .put("port", profile.port.toString())
            .put("mode", modeOf(profile.role))
        )
      }
      return array.toString()
    }
  }
}
