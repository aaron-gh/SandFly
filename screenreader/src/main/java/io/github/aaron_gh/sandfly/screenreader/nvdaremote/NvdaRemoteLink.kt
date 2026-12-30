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

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction

/**
 * NVDA Remote links, as NVDA's Remote Access and the NVDA Remote add-on copy them:
 * `nvdaremote://host:port?key=KEY&mode=MODE`, where the mode is the one the receiver takes:
 * `leader` or `master` controls the computer, `follower` or `slave` is controlled by it. The port
 * may be left out for the default. Links come from other people's messages and the clipboard, so
 * anything but a link of that form is refused.
 */
object NvdaRemoteLink {
  private const val SCHEME = "nvdaremote://"

  /** The longest link read. */
  private const val MAX_LINK = 1024

  /** How much of a text is searched for links, and how many links in it are tried. */
  private const val MAX_TEXT = 20_000
  private const val MAX_TRIED = 10
  private const val MAX_PARAMS = 16

  private val LINK = Regex("nvdaremote://[^\\s\"'<>]+", RegexOption.IGNORE_CASE)

  /** Punctuation that ends a sentence or encloses a link rather than belonging to it. */
  private const val TRAILING = ".,;:!?)]}>"

  /** The first valid link in [text], or null. */
  fun find(text: CharSequence?): NvdaRemotePrefs.Connection? {
    if (text.isNullOrEmpty()) return null
    val searched = if (text.length > MAX_TEXT) text.subSequence(0, MAX_TEXT) else text
    for (match in LINK.findAll(searched).take(MAX_TRIED)) {
      val link = match.value
      val trimmed = link.trimEnd { it in TRAILING }
      (parse(trimmed) ?: parse(link))?.let {
        return it
      }
    }
    return null
  }

  /** The connection that [link] asks for, or null when it isn't a valid NVDA Remote link. */
  fun parse(link: String): NvdaRemotePrefs.Connection? {
    if (link.length > MAX_LINK || !link.regionMatches(0, SCHEME, 0, SCHEME.length, ignoreCase = true)) {
      return null
    }
    val rest = link.substring(SCHEME.length)
    if ('#' in rest) return null
    val queryStart = rest.indexOf('?')
    if (queryStart < 0) return null
    val authority = rest.substring(0, queryStart).removeSuffix("/")
    val (host, port) = hostAndPort(authority) ?: return null
    val params = query(rest.substring(queryStart + 1)) ?: return null
    val key = NvdaRemotePrefs.cleanKey(params["key"]) ?: return null
    val role =
      when (params["mode"]?.lowercase()) {
        "leader",
        "master" -> NvdaProtocol.Role.CONTROLS
        "follower",
        "slave" -> NvdaProtocol.Role.CONTROLLED
        else -> return null
      }
    return NvdaRemotePrefs.Connection(host, port, key, role)
  }

  /** The host and port of [authority]: `host`, `host:port`, `[v6]` or `[v6]:port`. */
  private fun hostAndPort(authority: String): Pair<String, Int>? {
    if (authority.isEmpty() || '/' in authority || '@' in authority) return null
    val host: String
    val portText: String?
    if (authority.startsWith("[")) {
      val end = authority.indexOf(']')
      if (end < 0) return null
      host = authority.substring(1, end)
      val after = authority.substring(end + 1)
      portText =
        when {
          after.isEmpty() -> null
          after.startsWith(":") -> after.substring(1)
          else -> return null
        }
      if (':' !in host) return null
    } else {
      val colon = authority.indexOf(':')
      if (colon != authority.lastIndexOf(':')) return null
      host = if (colon < 0) authority else authority.substring(0, colon)
      portText = if (colon < 0) null else authority.substring(colon + 1)
    }
    val cleanHost = NvdaRemotePrefs.cleanHost(host)?.takeIf { it == host } ?: return null
    val port =
      if (portText == null) {
        NvdaProtocol.DEFAULT_PORT
      } else {
        if (portText.isEmpty() || portText.length > 5 || !portText.all { it in '0'..'9' }) return null
        NvdaRemotePrefs.parsePort(portText) ?: return null
      }
    return cleanHost to port
  }

  /** The parameters of [query], decoded; null for a malformed query or a parameter given twice. */
  private fun query(query: String): Map<String, String>? {
    val params = HashMap<String, String>()
    val parts = query.split('&')
    if (parts.size > MAX_PARAMS) return null
    for (part in parts) {
      if (part.isEmpty()) continue
      val equals = part.indexOf('=')
      val name = decode(if (equals < 0) part else part.substring(0, equals)) ?: return null
      val value = if (equals < 0) "" else decode(part.substring(equals + 1)) ?: return null
      if (params.put(name, value) != null) return null
    }
    return params
  }

  /** [text] with `+` as a space and `%XX` escapes as UTF-8, or null for a bad escape. */
  private fun decode(text: String): String? {
    val bytes = ByteArrayOutputStream(text.length)
    var i = 0
    while (i < text.length) {
      val c = text[i]
      when {
        c == '+' -> bytes.write(' '.code)
        c == '%' -> {
          if (i + 2 >= text.length) return null
          val high = Character.digit(text[i + 1], 16)
          val low = Character.digit(text[i + 2], 16)
          if (high < 0 || low < 0) return null
          bytes.write(high * 16 + low)
          i += 2
        }
        c.code < 0x80 -> bytes.write(c.code)
        else -> {
          val codePoint = text.codePointAt(i)
          bytes.write(String(Character.toChars(codePoint)).toByteArray(Charsets.UTF_8))
          i += Character.charCount(codePoint) - 1
        }
      }
      i++
    }
    return try {
      Charsets.UTF_8
        .newDecoder()
        .onMalformedInput(CodingErrorAction.REPORT)
        .onUnmappableCharacter(CodingErrorAction.REPORT)
        .decode(ByteBuffer.wrap(bytes.toByteArray()))
        .toString()
    } catch (e: CharacterCodingException) {
      null
    }
  }
}
