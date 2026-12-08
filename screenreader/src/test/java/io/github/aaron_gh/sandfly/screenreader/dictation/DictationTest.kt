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

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.Locale
import org.json.JSONObject
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DictationTest {
  @Test
  fun transcriptionIsTheTextOfTheModelOutputSteps() {
    val answer =
      JSONObject(
        """{"id":"interactions/1","status":"completed","steps":[
          {"type":"user_input","content":[{"type":"text","text":"ignored"}]},
          {"type":"model_output","content":[{"type":"text","text":"Let's meet at 3:00 PM.","annotations":[]}]}
        ]}"""
      )
    assertEquals("Let's meet at 3:00 PM.", DictationRequests.interactionText(answer))
  }

  @Test
  fun transcriptionIsReadFromOutputsToo() {
    val answer = JSONObject("""{"outputs":[{"type":"text","text":" Hello "}]}""")
    assertEquals("Hello", DictationRequests.interactionText(answer))
  }

  @Test
  fun wavHasAHeaderBeforeTheSamples() {
    val pcm = byteArrayOf(1, 0, -1, -1)
    val wav = AudioCapture.toWav(pcm)
    assertEquals(48, wav.size)
    assertEquals("RIFF", String(wav, 0, 4, Charsets.US_ASCII))
    assertEquals("WAVE", String(wav, 8, 4, Charsets.US_ASCII))
    assertEquals("data", String(wav, 36, 4, Charsets.US_ASCII))
    assertArrayEquals(pcm, wav.copyOfRange(44, 48))
  }

  @Test
  fun samplesRunFromMinusOneToOne() {
    val floats = AudioCapture.toFloats(byteArrayOf(0, 0x40, 0, -128))
    assertEquals(0.5f, floats[0], 0.0001f)
    assertEquals(-1f, floats[1], 0.0001f)
  }

  @Test
  fun trimKeepsSpeechAndMarginsOnly() {
    // Three seconds; speech from 1 s to 1.5 s.
    val pcm = ByteArray(AudioCapture.SAMPLE_RATE * 2 * 3) { (it / 2).toByte() }
    val speech = AudioCapture.SAMPLE_RATE * 2 until AudioCapture.SAMPLE_RATE * 3
    val trimmed = AudioCapture.trim(pcm, speech, beforeMs = 500, afterMs = 250)
    val start = AudioCapture.SAMPLE_RATE
    val end = AudioCapture.SAMPLE_RATE * 3 + AudioCapture.SAMPLE_RATE / 2
    assertArrayEquals(pcm.copyOfRange(start, end), trimmed)
    // Margins past either end stop at the recording's ends.
    assertArrayEquals(pcm, AudioCapture.trim(pcm, speech, beforeMs = 5_000, afterMs = 5_000))
    assertArrayEquals(pcm, AudioCapture.trim(pcm, null, beforeMs = 0, afterMs = 0))
  }

  @Test
  fun ramblerLanguages() {
    assertTrue(DictationSettings.ramblerSupports(Locale.US))
    assertTrue(DictationSettings.ramblerSupports(Locale.forLanguageTag("vi-VN")))
    assertFalse(DictationSettings.ramblerSupports(Locale.forLanguageTag("cy-GB")))
  }

  @Test
  fun keyboardLanguageIsTheSubtypesWhenItDiffersFromThePhones() {
    val phone = Locale.US
    assertEquals(
      Locale.forLanguageTag("uk-UA"),
      DictationSettings.subtypeLanguage("uk-UA", "uk_UA", "keyboard", phone),
    )
    // Without a language tag, the older locale string.
    assertEquals(
      Locale.forLanguageTag("uk-UA"),
      DictationSettings.subtypeLanguage("", "uk_UA", "keyboard", phone),
    )
    assertNull(DictationSettings.subtypeLanguage("en-GB", "en_GB", "keyboard", phone))
    assertNull(DictationSettings.subtypeLanguage("", "", "keyboard", phone))
    assertNull(DictationSettings.subtypeLanguage("", "zz", "keyboard", phone))
    // A layout for several languages, such as Yandex Keyboard's Russian/English one.
    assertNull(DictationSettings.subtypeLanguage("mul", "mul", "keyboard", phone))
    assertNull(DictationSettings.subtypeLanguage("uk-UA", "uk_UA", "voice", phone))
  }

  @Test
  fun fieldLanguageLeavesOutKeyboardLanguagesNotInDictationLanguages() {
    val russian = Locale.forLanguageTag("ru-RU")
    val english = Locale.US
    // Without Dictation languages, the keyboard's language.
    assertEquals(english, DictationSettings.fieldLanguage(english, emptySet(), russian))
    assertNull(DictationSettings.fieldLanguage(null, emptySet(), russian))
    // An English keyboard on a Russian phone with Russian only: the phone's language.
    assertNull(DictationSettings.fieldLanguage(english, setOf("ru"), russian))
    // A keyboard language among them stays.
    assertEquals(english, DictationSettings.fieldLanguage(english, setOf("en", "ru"), russian))
    // Neither the keyboard's nor the phone's language among them: their only one.
    assertEquals(
      Locale.forLanguageTag("ru"),
      DictationSettings.fieldLanguage(null, setOf("ru"), english),
    )
    assertEquals(
      Locale.forLanguageTag("ru"),
      DictationSettings.fieldLanguage(Locale.GERMANY, setOf("ru"), english),
    )
    // Several, none of them the keyboard's or the phone's: the keyboard's, as without them.
    assertEquals(
      Locale.GERMANY,
      DictationSettings.fieldLanguage(Locale.GERMANY, setOf("ru", "uk"), english),
    )
    assertNull(DictationSettings.fieldLanguage(null, setOf("ru", "uk"), english))
    // Codes as Android gives them.
    assertEquals(
      Locale.forLanguageTag("iw-IL"),
      DictationSettings.fieldLanguage(Locale.forLanguageTag("iw-IL"), setOf("he"), english),
    )
    assertEquals(
      Locale.TAIWAN,
      DictationSettings.fieldLanguage(Locale.TAIWAN, setOf("zh-Hant"), english),
    )
  }

  @Test
  fun whisperDetectsTheLanguageAmongTwoOrMoreDictationLanguages() {
    // None or one: Whisper is told the language instead.
    assertEquals(emptyList<String>(), WhisperLanguages.candidates(emptySet()))
    assertEquals(emptyList<String>(), WhisperLanguages.candidates(setOf("ru")))
    assertEquals(listOf("en", "ru"), WhisperLanguages.candidates(setOf("ru", "en")))
    // By Whisper's codes, both kinds of Chinese being one language to it.
    assertEquals(
      listOf("he", "jw", "no", "tl", "zh"),
      WhisperLanguages.candidates(setOf("he", "jv", "no", "fil", "zh-Hans", "zh-Hant")),
    )
    assertEquals(emptyList<String>(), WhisperLanguages.candidates(setOf("zh-Hans", "zh-Hant")))
    assertEquals("he", WhisperLanguages.code(Locale.forLanguageTag("iw-IL")))
    assertEquals("no", WhisperLanguages.code(Locale.forLanguageTag("nb-NO")))
  }

  @Test
  fun whisperTranscribesInTheMostProbableDictationLanguage() {
    val languages = listOf("en", "ru", "uk")
    assertEquals(
      "uk",
      WhisperLanguages.mostProbable(languages, floatArrayOf(0.05f, 0.30f, 0.41f)),
    )
    // A language the model doesn't know, as -1, is never chosen.
    assertEquals(
      "en",
      WhisperLanguages.mostProbable(listOf("en", "yue"), floatArrayOf(0.001f, -1f)),
    )
    assertNull(WhisperLanguages.mostProbable(listOf("yue"), floatArrayOf(-1f)))
    assertNull(WhisperLanguages.mostProbable(languages, floatArrayOf()))
  }

  /** Answers each request with [answer] and keeps the request's headers and body. */
  private class FakeService(private val answer: String) : AutoCloseable {
    var body = ""
    var headers = mapOf<String, String>()
    var path = ""
    private val server =
      HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        createContext("/") { exchange ->
          path = exchange.requestURI.path
          body = exchange.requestBody.readBytes().toString(Charsets.UTF_8)
          headers = exchange.requestHeaders.mapValues { it.value.first() }
          val bytes = answer.toByteArray()
          exchange.sendResponseHeaders(200, bytes.size.toLong())
          exchange.responseBody.use { it.write(bytes) }
        }
        start()
      }
    val address = "http://127.0.0.1:${server.address.port}"

    override fun close() = server.stop(0)
  }

  @Test
  fun ramblerRequestAsksForSmartTranscriptionOfInlineAudio() {
    FakeService("""{"steps":[{"type":"model_output","content":[{"type":"text","text":"Hi."}]}]}""").use {
      val text =
        DictationRequests.transcribe("key", byteArrayOf(1, 2, 3), url = "${it.address}/v1beta/interactions")
      assertEquals("Hi.", text)
      val body = JSONObject(it.body)
      assertEquals("gemini-3.5-transcribe", body.getString("model"))
      assertFalse(body.getBoolean("store"))
      val audio = body.getJSONArray("input").getJSONObject(0)
      assertEquals("audio", audio.getString("type"))
      assertEquals("audio/wav", audio.getString("mime_type"))
      assertEquals("AQID", audio.getString("data"))
      assertEquals(
        "smart",
        body.getJSONObject("generation_config").getJSONObject("transcription_config").getString("mode"),
      )
      assertEquals("key", it.headers["X-goog-api-key"])
    }
  }

  @Test
  fun ramblerRequestHasTheLanguagesOnlyWhenChosen() {
    for (languages in listOf(emptyList(), listOf("bn-IN", "en-IN"))) {
      FakeService("""{"output_text":"Hi."}""").use {
        DictationRequests.transcribe("key", byteArrayOf(1), languages, "${it.address}/v1beta/interactions")
        val config =
          JSONObject(it.body).getJSONObject("generation_config").getJSONObject("transcription_config")
        assertEquals(
          languages.ifEmpty { null },
          config.optJSONArray("language_codes")?.let { codes -> List(codes.length(), codes::getString) },
        )
      }
    }
  }

  @Test
  fun chatCorrectionSendsThePromptAndReadsTheAnswer() {
    FakeService("""{"choices":[{"message":{"content":"Hello, Sam."},"finish_reason":"stop"}]}""").use {
      val answer = DictationRequests.askChat("${it.address}/v1/chat/completions", "secret", "model-1", "fix it")
      assertEquals("Hello, Sam.", answer)
      val body = JSONObject(it.body)
      assertEquals("model-1", body.getString("model"))
      assertEquals("fix it", body.getJSONArray("messages").getJSONObject(0).getString("content"))
      assertEquals("Bearer secret", it.headers["Authorization"])
    }
  }

  @Test
  fun geminiCorrectionReadsTheCandidateText() {
    FakeService("""{"candidates":[{"content":{"parts":[{"text":"Hello, "},{"text":"Sam."}]}}]}""").use {
      val answer = DictationRequests.askGemini("key", "gemini-x", "fix it", base = "${it.address}/models/")
      assertEquals("Hello, Sam.", answer)
      assertEquals("/models/gemini-x:generateContent", it.path)
      val config = JSONObject(it.body).getJSONObject("generationConfig").getJSONObject("thinkingConfig")
      assertEquals("minimal", config.getString("thinkingLevel"))
    }
  }

  @Test
  fun geminiCorrectionIsAskedAgainWithoutTheThinkingSettingWhenItIsRejected() {
    val bodies = mutableListOf<String>()
    val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    server.createContext("/") { exchange ->
      val body = exchange.requestBody.readBytes().toString(Charsets.UTF_8)
      bodies += body
      val rejected = body.contains("thinkingConfig")
      val bytes = """{"candidates":[{"content":{"parts":[{"text":"Hello."}]}}]}""".toByteArray()
      exchange.sendResponseHeaders(if (rejected) 400 else 200, bytes.size.toLong())
      exchange.responseBody.use { it.write(bytes) }
    }
    server.start()
    try {
      val base = "http://127.0.0.1:${server.address.port}/models/"
      repeat(2) {
        assertEquals("Hello.", DictationRequests.askGemini("key", "gemini-old", "fix it", base = base))
      }
      // The second request isn't sent with the setting first.
      assertEquals(3, bodies.size)
    } finally {
      server.stop(0)
    }
  }
}
