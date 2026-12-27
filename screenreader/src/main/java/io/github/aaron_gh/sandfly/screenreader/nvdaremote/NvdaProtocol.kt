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

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * NVDA Remote protocol version 2, as NVDA's Remote Access, the NVDA Remote add-on and their relay
 * servers use it: one JSON object per line, with its kind in "type". The relay server passes each
 * message of a client to the other clients in the channel, with the sender's ID in "origin";
 * messages of the server itself have no origin, except channel_joined from nvdaremote.com, which
 * carries the joining client's own ID.
 */
object NvdaProtocol {
  const val VERSION = 2
  const val DEFAULT_PORT = 6837
  const val DEFAULT_HOST = "nvdaremote.com"

  /** The longest line read or sent, in bytes. */
  const val MAX_LINE_BYTES = 256 * 1024

  /** The most text kept from one speech message. */
  const val MAX_SPEECH_CHARS = 10_000

  /** The most clipboard text taken from one message. */
  const val MAX_CLIPBOARD_CHARS = 64 * 1024

  /** The most items read from one speech sequence. */
  const val MAX_SEQUENCE_ITEMS = 512

  /** The most clients read from one channel_joined message. */
  const val MAX_PEERS = 32

  /** NVDA's speech priorities: normal, next (after the current utterance) and now. */
  const val PRIORITY_NORMAL = 0
  const val PRIORITY_NEXT = 1
  const val PRIORITY_NOW = 2

  /** What a client does in a channel, by its connection_type. */
  enum class Role(val wire: String) {
    /** Controls the other computers in the channel: NVDA's "master" or "leader". */
    CONTROLS("master"),
    /** Is controlled: NVDA's "slave" or "follower". */
    CONTROLLED("slave");

    companion object {
      fun fromWire(value: String?): Role? = entries.firstOrNull { it.wire == value }
    }
  }

  /** A client in the channel, by the ID the relay server gave it. */
  data class Peer(val id: Int, val role: Role?)

  sealed class Message {
    /** The server joined this client to the channel, which already had [peers]. */
    data class ChannelJoined(val peers: List<Peer>) : Message()

    data class ClientJoined(val peer: Peer) : Message()

    data class ClientLeft(val id: Int) : Message()

    /** The server checks that the connection is alive. */
    data object Ping : Message()

    data class Motd(val text: String, val forceDisplay: Boolean) : Message()

    /** An error: from the server when [origin] is null, otherwise passed on from a client. */
    data class Error(val code: String, val origin: Int?) : Message()

    data object VersionMismatch : Message()

    data class Speak(val runs: List<SpeechRun>, val priority: Int, val origin: Int?) : Message()

    data class Cancel(val origin: Int?) : Message()

    data class PauseSpeech(val paused: Boolean, val origin: Int?) : Message()

    data class Tone(
      val hz: Int,
      val lengthMs: Int,
      val left: Int,
      val right: Int,
      val origin: Int?,
    ) : Message()

    data class Key(
      val vkCode: Int,
      val scanCode: Int,
      val extended: Boolean,
      val pressed: Boolean,
      val origin: Int?,
    ) : Message()

    data class SetClipboardText(val text: String, val origin: Int?) : Message()

    /** Any other message, such as wave, display or send_SAS, which SandFly doesn't use. */
    data class Other(val type: String) : Message()
  }

  fun protocolVersion(): String =
    JSONObject().put("type", "protocol_version").put("version", VERSION).toString()

  fun join(channel: String, role: Role): String =
    JSONObject()
      .put("type", "join")
      .put("channel", channel)
      .put("connection_type", role.wire)
      .toString()

  /** Speech as NVDA sends it: a sequence of one string, at normal priority. */
  fun speak(text: String): String =
    JSONObject()
      .put("type", "speak")
      .put("sequence", JSONArray().put(text.take(MAX_SPEECH_CHARS)))
      .put("priority", PRIORITY_NORMAL)
      .toString()

  fun cancel(): String = JSONObject().put("type", "cancel").toString()

  fun key(vkCode: Int, scanCode: Int, extended: Boolean, pressed: Boolean): String =
    JSONObject()
      .put("type", "key")
      .put("vk_code", vkCode)
      .put("scan_code", scanCode)
      .put("extended", extended)
      .put("pressed", pressed)
      .toString()

  /** Reads one line, without its line break. Returns null for a line that isn't a message. */
  fun decode(line: String): Message? {
    // A character takes at least one byte, so a longer string can't fit.
    if (line.isEmpty() || line.length > MAX_LINE_BYTES) return null
    val json =
      try {
        JSONObject(line)
      } catch (e: JSONException) {
        return null
      }
    val type = json.optString("type")
    if (type.isEmpty() || type.length > 64) return null
    val origin = if (json.has("origin")) json.optInt("origin", -1).takeIf { it >= 0 } else null
    // Another client can send any type, which the server passes on with its origin. Most server
    // control messages never carry one, so an origin on them means a client forged them: drop
    // those. client_joined and client_left are the exception: a protocol v2 relay stamps them
    // with the joining or leaving client's own id as origin (NVDA's server send_to_others does),
    // so they are accepted below and their origin, if any, is checked against that id instead.
    if (origin != null && type in CONTROL_TYPES_WITHOUT_ORIGIN) return Message.Other(type)
    return when (type) {
      "channel_joined" -> Message.ChannelJoined(peersOf(json).filter { it.id != origin })
      "client_joined" -> {
        val peer = peerOf(json.optJSONObject("client"), json.optInt("user_id", -1)) ?: return null
        // A v2 relay sets origin to the joining client's own id; a different origin is a spoof.
        if (origin != null && origin != peer.id) Message.Other(type) else Message.ClientJoined(peer)
      }
      "client_left" -> {
        val id =
          json.optJSONObject("client")?.optInt("id", -1)?.takeIf { it >= 0 }
            ?: json.optInt("user_id", -1)
        when {
          id < 0 -> null
          // As with client_joined, origin is the leaving client's own id; reject a mismatch.
          origin != null && origin != id -> Message.Other(type)
          else -> Message.ClientLeft(id)
        }
      }
      "ping" -> Message.Ping
      "motd" ->
        Message.Motd(
          json.optString("motd").take(MAX_SPEECH_CHARS),
          json.optBoolean("force_display", false),
        )
      "error" -> Message.Error(json.optString("error").take(64), origin)
      "version_mismatch" -> Message.VersionMismatch
      "speak" -> {
        val sequence = json.optJSONArray("sequence") ?: return null
        Message.Speak(SpeechSequence.parse(sequence), json.optInt("priority", PRIORITY_NORMAL), origin)
      }
      "cancel" -> Message.Cancel(origin)
      "pause_speech" -> Message.PauseSpeech(json.optBoolean("switch", false), origin)
      "tone" ->
        Message.Tone(
          json.optInt("hz", 440),
          json.optInt("length", 50),
          json.optInt("left", 50),
          json.optInt("right", 50),
          origin,
        )
      "key" -> {
        if (!json.has("vk_code")) return null
        Message.Key(
          json.optInt("vk_code", 0),
          json.optInt("scan_code", 0),
          json.optBoolean("extended", false),
          json.optBoolean("pressed", false),
          origin,
        )
      }
      "set_clipboard_text" -> {
        val text = json.opt("text") as? String ?: return null
        Message.SetClipboardText(text.take(MAX_CLIPBOARD_CHARS), origin)
      }
      else -> Message.Other(type)
    }
  }

  // Server control messages that never legitimately carry an origin, so an origin on one of them
  // means a client forged it. client_joined and client_left are deliberately NOT here: a protocol
  // v2 relay does stamp them with an origin (the joining or leaving client's id), so decode accepts
  // them and checks that origin against the client id instead of rejecting on its presence.
  private val CONTROL_TYPES_WITHOUT_ORIGIN = setOf("ping", "motd", "version_mismatch")

  /**
   * The other clients in a channel_joined message: from "clients", with their roles, or from
   * "user_ids" of servers that send only those.
   */
  private fun peersOf(json: JSONObject): List<Peer> {
    val peers = ArrayList<Peer>()
    val clients = json.optJSONArray("clients")
    if (clients != null) {
      for (i in 0 until minOf(clients.length(), MAX_PEERS)) {
        peerOf(clients.optJSONObject(i), -1)?.let { peers += it }
      }
    }
    if (peers.isEmpty()) {
      val ids = json.optJSONArray("user_ids") ?: return peers
      for (i in 0 until minOf(ids.length(), MAX_PEERS)) {
        val id = ids.optInt(i, -1)
        if (id >= 0) peers += Peer(id, null)
      }
    }
    return peers
  }

  private fun peerOf(client: JSONObject?, fallbackId: Int): Peer? {
    val id = client?.optInt("id", fallbackId) ?: fallbackId
    if (id < 0) return null
    return Peer(id, Role.fromWire(client?.optString("connection_type")))
  }
}
