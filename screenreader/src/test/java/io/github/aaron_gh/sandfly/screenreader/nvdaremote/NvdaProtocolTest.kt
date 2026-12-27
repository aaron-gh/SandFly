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

import android.text.Spanned
import android.text.style.LocaleSpan
import android.text.style.TtsSpan
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.NvdaProtocol.Message
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.NvdaProtocol.Peer
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.NvdaProtocol.Role
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NvdaProtocolTest {
  @Test
  fun encodesHandshakeAsNvdaDoes() {
    val version = JSONObject(NvdaProtocol.protocolVersion())
    assertEquals("protocol_version", version.getString("type"))
    assertEquals(2, version.getInt("version"))
    val join = JSONObject(NvdaProtocol.join("secret", Role.CONTROLLED))
    assertEquals("join", join.getString("type"))
    assertEquals("secret", join.getString("channel"))
    assertEquals("slave", join.getString("connection_type"))
    assertEquals("master", JSONObject(NvdaProtocol.join("k", Role.CONTROLS)).getString("connection_type"))
  }

  @Test
  fun encodesKeyAndSpeech() {
    val key = JSONObject(NvdaProtocol.key(0x41, 0x1E, false, true))
    assertEquals("key", key.getString("type"))
    assertEquals(0x41, key.getInt("vk_code"))
    assertEquals(0x1E, key.getInt("scan_code"))
    assertEquals(false, key.getBoolean("extended"))
    assertEquals(true, key.getBoolean("pressed"))
    val speak = JSONObject(NvdaProtocol.speak("Hello"))
    assertEquals("speak", speak.getString("type"))
    assertEquals("Hello", speak.getJSONArray("sequence").getString(0))
    assertEquals(0, speak.getInt("priority"))
    assertEquals("cancel", JSONObject(NvdaProtocol.cancel()).getString("type"))
  }

  @Test
  fun decodesChannelJoinedWithClients() {
    val message =
      NvdaProtocol.decode(
        """{"type":"channel_joined","channel":"k","user_ids":[3],"clients":[{"id":3,"connection_type":"master"}]}"""
      )
    assertEquals(Message.ChannelJoined(listOf(Peer(3, Role.CONTROLS))), message)
  }

  @Test
  fun decodesChannelJoinedWithUserIdsOnly() {
    val message = NvdaProtocol.decode("""{"type":"channel_joined","channel":"k","user_ids":[4,5]}""")
    assertEquals(Message.ChannelJoined(listOf(Peer(4, null), Peer(5, null))), message)
  }

  @Test
  fun decodesChannelJoinedWithOwnIdAsNvdaremoteComSendsIt() {
    val message =
      NvdaProtocol.decode(
        """{"type":"channel_joined","clients":[{"id":147008,"connection_type":"slave"}],"origin":147009}"""
      )
    assertEquals(Message.ChannelJoined(listOf(Peer(147008, Role.CONTROLLED))), message)
    assertEquals(
      Message.ChannelJoined(emptyList()),
      NvdaProtocol.decode("""{"type":"channel_joined","clients":[{"id":5,"connection_type":"master"}],"origin":5}"""),
    )
  }

  @Test
  fun decodesClientsJoiningAndLeaving() {
    assertEquals(
      Message.ClientJoined(Peer(7, Role.CONTROLLED)),
      NvdaProtocol.decode("""{"type":"client_joined","user_id":7,"client":{"id":7,"connection_type":"slave"}}"""),
    )
    assertEquals(
      Message.ClientLeft(7),
      NvdaProtocol.decode("""{"type":"client_left","user_id":7,"client":{"id":7,"connection_type":"slave"}}"""),
    )
  }

  /**
   * A protocol v2 relay (NVDA's own server, nvdaremote.com, and compatible relays) stamps
   * client_joined and client_left with the joining or leaving client's own id as origin. These must
   * still be taken, not dropped as spoofs: otherwise a computer joining after this phone is never
   * noticed until the phone reconnects. This is the exact shape such a relay sends (origin ==
   * user_id == id).
   */
  @Test
  fun takesClientJoinedAndLeftThatCarryTheRelayStampedOrigin() {
    assertEquals(
      Message.ClientJoined(Peer(226, Role.CONTROLS)),
      NvdaProtocol.decode(
        """{"type":"client_joined","user_id":226,"origin":226,"client":{"id":226,"connection_type":"master"}}"""
      ),
    )
    assertEquals(
      Message.ClientLeft(226),
      NvdaProtocol.decode(
        """{"type":"client_left","user_id":226,"origin":226,"client":{"id":226,"connection_type":"master"}}"""
      ),
    )
  }

  /** A client forging a join or leave for a different id (origin != client id) is still refused. */
  @Test
  fun rejectsClientJoinedOrLeftWhoseOriginDoesNotMatchTheClientId() {
    assertEquals(
      Message.Other("client_joined"),
      NvdaProtocol.decode(
        """{"type":"client_joined","user_id":7,"origin":3,"client":{"id":7,"connection_type":"master"}}"""
      ),
    )
    assertEquals(
      Message.Other("client_left"),
      NvdaProtocol.decode("""{"type":"client_left","user_id":7,"origin":3}"""),
    )
  }

  @Test
  fun tellsServerErrorsFromRelayedOnes() {
    assertEquals(Message.Error("invalid_parameters", null), NvdaProtocol.decode("""{"type":"error","error":"invalid_parameters"}"""))
    assertEquals(Message.Error("x", 9), NvdaProtocol.decode("""{"type":"error","error":"x","origin":9}"""))
  }

  @Test
  fun serverMessagesFromAnotherClientAreIgnored() {
    assertEquals(Message.Other("client_left"), NvdaProtocol.decode("""{"type":"client_left","user_id":7,"origin":3}"""))
    assertEquals(Message.Other("motd"), NvdaProtocol.decode("""{"type":"motd","motd":"x","origin":3}"""))
    assertEquals(Message.Other("version_mismatch"), NvdaProtocol.decode("""{"type":"version_mismatch","origin":3}"""))
  }

  @Test
  fun decodesKeyFromNvda() {
    assertEquals(
      Message.Key(0x28, 0x50, true, true, 2),
      NvdaProtocol.decode("""{"type":"key","vk_code":40,"scan_code":80,"extended":true,"pressed":true,"origin":2}"""),
    )
    assertNull(NvdaProtocol.decode("""{"type":"key","pressed":true}"""))
  }

  @Test
  fun decodesToneAndOtherMessages() {
    assertEquals(Message.Tone(880, 40, 30, 60, 1), NvdaProtocol.decode("""{"type":"tone","hz":880,"length":40,"left":30,"right":60,"origin":1}"""))
    assertEquals(Message.Other("wave"), NvdaProtocol.decode("""{"type":"wave","fileName":"waves\\x.wav","origin":1}"""))
    assertEquals(Message.Ping, NvdaProtocol.decode("""{"type":"ping"}"""))
    assertEquals(Message.PauseSpeech(true, 1), NvdaProtocol.decode("""{"type":"pause_speech","switch":true,"origin":1}"""))
    assertEquals(Message.Motd("Hi", true), NvdaProtocol.decode("""{"type":"motd","motd":"Hi","force_display":true}"""))
  }

  @Test
  fun rejectsLinesThatAreNotMessages() {
    assertNull(NvdaProtocol.decode(""))
    assertNull(NvdaProtocol.decode("not json"))
    assertNull(NvdaProtocol.decode("""{"no":"type"}"""))
    assertNull(NvdaProtocol.decode("[1,2]"))
    assertNull(NvdaProtocol.decode("""{"type":"set_clipboard_text"}"""))
    assertNull(NvdaProtocol.decode("x".repeat(NvdaProtocol.MAX_LINE_BYTES + 1)))
  }

  @Test
  fun capsClipboardText() {
    val line = JSONObject().put("type", "set_clipboard_text").put("text", "a".repeat(NvdaProtocol.MAX_CLIPBOARD_CHARS + 10)).toString()
    val message = NvdaProtocol.decode(line) as Message.SetClipboardText
    assertEquals(NvdaProtocol.MAX_CLIPBOARD_CHARS, message.text.length)
  }

  @Test
  fun speechSequenceKeepsLanguageAndSpelling() {
    val message =
      NvdaProtocol.decode(
        """{"type":"speak","priority":1,"origin":2,"sequence":["Button","OK",
          ["LangChangeCommand",{"lang":"de_DE","isDefault":false}],"Hallo",
          ["CharacterModeCommand",{"state":true}],"a","b",
          ["CharacterModeCommand",{"state":false}],["LangChangeCommand",{"lang":null}],
          ["PitchCommand",{"offset":30}],["BreakCommand",{"time":100}],["IndexCommand",{"index":3}],"end"]}"""
      ) as Message.Speak
    assertEquals(1, message.priority)
    assertEquals(
      listOf(
        SpeechRun("Button OK", null, false),
        SpeechRun("Hallo", "de_DE", false),
        SpeechRun("a b", "de_DE", true),
        SpeechRun("end", null, false),
      ),
      message.runs,
    )
  }

  @Test
  fun speechSequenceIgnoresUnknownItemsAndBlankText() {
    val runs = SpeechSequence.parse(JSONArray().put(" ").put(5).put(JSONObject()).put(JSONArray().put("Unknown")).put("x"))
    assertEquals(listOf(SpeechRun("x", null, false)), runs)
  }

  @Test
  fun speechSequenceCapsTextAndItems() {
    val sequence = JSONArray()
    repeat(NvdaProtocol.MAX_SEQUENCE_ITEMS * 2) { sequence.put("word".repeat(100)) }
    val runs = SpeechSequence.parse(sequence)
    assertTrue(runs.sumOf { it.text.length } <= NvdaProtocol.MAX_SPEECH_CHARS + NvdaProtocol.MAX_SEQUENCE_ITEMS)
  }

  @Test
  fun rejectsLanguageNamesThatAreNotLanguages() {
    val runs =
      SpeechSequence.parse(JSONArray().put(JSONArray().put("LangChangeCommand").put(JSONObject().put("lang", "x y/../z"))).put("t"))
    assertEquals(listOf(SpeechRun("t", null, false)), runs)
    assertEquals("pt", SpeechSequence.localeOf("pt_BR")?.language)
    assertEquals("BR", SpeechSequence.localeOf("pt_BR")?.country)
    assertNull(SpeechSequence.localeOf(null))
  }

  @Test
  fun speechMarksLanguagesAndSpelledText() {
    val speech =
      SpeechSequence.toSpeech(listOf(SpeechRun("Hello", null, false), SpeechRun("ab", "fr", true))) as Spanned
    assertEquals("Hello a b", speech.toString())
    val locales = speech.getSpans(0, speech.length, LocaleSpan::class.java)
    assertEquals(1, locales.size)
    assertEquals("fr", locales[0].locale!!.language)
    assertEquals(6, speech.getSpanStart(locales[0]))
    val verbatim = speech.getSpans(0, speech.length, TtsSpan::class.java)
    assertEquals(1, verbatim.size)
    assertEquals(TtsSpan.TYPE_VERBATIM, verbatim[0].type)
  }
}
