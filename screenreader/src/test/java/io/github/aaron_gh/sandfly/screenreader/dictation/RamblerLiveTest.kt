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

package io.github.aaron_gh.sandfly.screenreader.dictation

import android.os.Looper
import java.io.DataInputStream
import java.io.OutputStream
import java.net.ServerSocket
import java.security.MessageDigest
import java.time.Duration
import java.util.Base64
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RamblerLiveTest {
  /**
   * A WebSocket server for one connection that answers like the Live API: setupComplete after the
   * setup, the text of a phrase after the first audio, and [lastText], the text of the session,
   * after the end of the audio. Keeps the headers and messages it got.
   */
  private class FakeLiveApi(
    private val lastText: String? = " Hello there. How are you? ",
    private val interim: String = "how are",
  ) : AutoCloseable {
    private val server = ServerSocket(0)
    val headers = mutableMapOf<String, String>()
    val messages = CopyOnWriteArrayList<JSONObject>()
    val url = "ws://127.0.0.1:${server.localPort}/ws"

    init {
      Thread {
          runCatching {
            server.accept().use { socket ->
              val input = DataInputStream(socket.getInputStream())
              val output = socket.getOutputStream()
              handshake(input, output)
              var sentFirst = false
              while (true) {
                val message = JSONObject(readFrame(input) ?: break)
                messages.add(message)
                when {
                  message.has("setup") -> send(output, """{"setupComplete":{}}""", binary = true)
                  message.optJSONObject("realtimeInput")?.has("audio") == true && !sentFirst -> {
                    sentFirst = true
                    send(output, """{"serverContent":{"inputTranscription":{"text":"Hello there."}}}""")
                    send(output, """{"serverContent":{"interimInputTranscription":{"text":"$interim"}}}""")
                  }
                  message.optJSONObject("realtimeInput")?.has("audioStreamEnd") == true && lastText != null ->
                    send(output, """{"serverContent":{"inputTranscription":{"text":"$lastText"}}}""")
                }
              }
            }
          }
        }
        .apply {
          isDaemon = true
          start()
        }
    }

    private fun handshake(input: DataInputStream, output: OutputStream) {
      val lines = generateSequence { readLine(input) }.takeWhile { it.isNotEmpty() }.toList()
      lines.drop(1).forEach { line ->
        headers[line.substringBefore(':').trim().lowercase()] = line.substringAfter(':').trim()
      }
      val accept =
        Base64.getEncoder()
          .encodeToString(
            MessageDigest.getInstance("SHA-1")
              .digest((headers["sec-websocket-key"] + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").toByteArray())
          )
      output.write(
        ("HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n" +
            "Sec-WebSocket-Accept: $accept\r\n\r\n")
          .toByteArray()
      )
      output.flush()
    }

    private fun readLine(input: DataInputStream): String {
      val line = StringBuilder()
      while (true) {
        val c = input.read()
        if (c < 0 || c == '\n'.code) break
        if (c != '\r'.code) line.append(c.toChar())
      }
      return line.toString()
    }

    /** Reads a client frame's text, or null when the client closes. */
    private fun readFrame(input: DataInputStream): String? {
      val first = input.read()
      if (first < 0 || first and 0x0f == 8) return null
      val second = input.read()
      var length = (second and 0x7f).toLong()
      if (length == 126L) length = input.readUnsignedShort().toLong()
      else if (length == 127L) length = input.readLong()
      val mask = ByteArray(4).also { input.readFully(it) }
      val data = ByteArray(length.toInt()).also { input.readFully(it) }
      for (i in data.indices) data[i] = (data[i].toInt() xor mask[i % 4].toInt()).toByte()
      return String(data, Charsets.UTF_8)
    }

    private fun send(output: OutputStream, text: String, binary: Boolean = false) {
      val data = text.toByteArray()
      output.write(if (binary) 0x82 else 0x81)
      output.write(data.size)
      output.write(data)
      output.flush()
    }

    override fun close() = server.close()
  }

  /** Runs the main thread's tasks until [done] or five seconds pass. */
  private fun waitFor(done: () -> Boolean) {
    repeat(100) {
      if (done()) return
      Thread.sleep(50)
      shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
    }
  }

  @Test
  fun theLastTextOfTheSessionReplacesTheOnesBefore() {
    FakeLiveApi().use { api ->
      val heard = AtomicInteger()
      val live =
        RamblerLive(
          "key",
          api.url,
          onSpeech = { heard.incrementAndGet() },
          languages = listOf("bn-IN"),
        )
      live.start()
      val pcm = ByteArray(3200) { it.toByte() }
      live.send(pcm)
      Thread.sleep(300)
      live.send(pcm)
      waitFor { api.messages.size >= 3 }
      var result: String? = "not yet"
      live.finish { result = it }
      waitFor { result != "not yet" }

      assertEquals("Hello there. How are you?", result)
      // Both phrases and the interim text count as speech, for Auto stop after silence.
      assertEquals(3, heard.get())
      assertEquals("key", api.headers["x-goog-api-key"])
      val setup = api.messages[0].getJSONObject("setup")
      assertEquals("models/gemini-3.5-transcribe-live", setup.getString("model"))
      val transcription = setup.getJSONObject("inputAudioTranscription")
      assertEquals("SMART", transcription.getString("mode"))
      assertEquals("[\"bn-IN\"]", transcription.getJSONArray("languageCodes").toString())
      val audio = api.messages[1].getJSONObject("realtimeInput").getJSONObject("audio")
      assertEquals("audio/pcm;rate=16000", audio.getString("mimeType"))
      assertTrue(audio.getString("data").isNotEmpty())
      assertTrue(api.messages.last().getJSONObject("realtimeInput").getBoolean("audioStreamEnd"))
    }
  }

  /** The text of a dictation to [api], whose last text comes after the end of the audio. */
  private fun dictate(api: FakeLiveApi): String? {
    val live = RamblerLive("key", api.url)
    live.start()
    live.send(ByteArray(3200))
    waitFor { live.isPhrasePending }
    var result: String? = "not yet"
    live.finish { result = it }
    waitFor { result != "not yet" }
    return result
  }

  @Test
  fun aCorrectionSaidAfterAPauseReplacesTheText() {
    FakeLiveApi(lastText = "Hello here.").use { assertEquals("Hello here.", dictate(it)) }
  }

  @Test
  fun anEmptyTextAfterSpeechDeletesTheText() {
    FakeLiveApi(lastText = "").use { assertEquals("", dictate(it)) }
  }

  @Test
  fun anEmptyTextWithoutSpeechKeepsTheText() {
    FakeLiveApi(lastText = "", interim = "").use { assertEquals("Hello there.", dictate(it)) }
  }

  @Test
  fun aLastPhraseThatNeverComesMeansTheRecordingIsSentInstead() {
    FakeLiveApi(lastText = null).use { api ->
      val live = RamblerLive("key", api.url)
      live.start()
      live.send(ByteArray(3200))
      // The phrase must have been heard before the end of the audio, or there is none to wait for.
      waitFor { live.isPhrasePending }
      var result: String? = "not yet"
      live.finish { result = it }
      waitFor { result != "not yet" }
      assertNull(result)
    }
  }

  @Test
  fun aSessionThatCantConnectFails() {
    val live = RamblerLive("key", "ws://127.0.0.1:1/ws")
    live.start()
    Thread.sleep(500)
    var result: String? = "not yet"
    live.finish { result = it }
    waitFor { result != "not yet" }
    assertNull(result)
  }

  @Test
  fun setupCompleteRecordsWorkingKeyForPreferredKey() {
    io.github.aaron_gh.sandfly.screenreader.actor.gemini.ApiKeyPool.clearAll()
    val now = System.currentTimeMillis()
    io.github.aaron_gh.sandfly.screenreader.actor.gemini.ApiKeyPool.noteQuotaFailure(
      "gemini", "old-key", "gemini-3.5-transcribe-live", "Too Many Requests", now)
    FakeLiveApi().use { api ->
      dictate(api)
    }
    assertEquals(
      "key",
      io.github.aaron_gh.sandfly.screenreader.actor.gemini.ApiKeyPool.preferredKey(
        "gemini", listOf("old-key", "key"), "gemini-3.5-transcribe-live", now + 20_000L))
    io.github.aaron_gh.sandfly.screenreader.actor.gemini.ApiKeyPool.clearAll()
  }
}
