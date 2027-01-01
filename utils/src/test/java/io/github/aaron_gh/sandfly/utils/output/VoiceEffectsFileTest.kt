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

package io.github.aaron_gh.sandfly.utils.output

import io.github.aaron_gh.sandfly.utils.output.SpeechEqualizer.Values
import org.json.JSONObject
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceEffectsFileTest {
  private val values = Values(intArrayOf(9, 7, 0, 0, -3, -6, -4, -4, -6, 0, 12), intArrayOf(2, 0, 3))

  private fun file(): JSONObject = JSONObject(VoiceEffectsFile.format(values))

  private fun parse(json: JSONObject): VoiceEffectsFile.Result = VoiceEffectsFile.parse(json.toString())

  @Test
  fun exportedEffectsReadBack() {
    val result = VoiceEffectsFile.parse(VoiceEffectsFile.format(values))
    assertEquals(VoiceEffectsFile.Result.Read(values), result)
  }

  @Test
  fun fileNamesEachBandByFrequencyAndEachEffect() {
    val json = file()
    assertEquals(VoiceEffectsFile.FORMAT, json.getString("format"))
    assertEquals(1, json.getInt("version"))
    assertEquals(9, json.getJSONObject("gains").getInt("64"))
    assertEquals(12, json.getJSONObject("gains").getInt("16000"))
    assertEquals(2, json.getJSONObject("effects").getInt("bassCompression"))
    assertEquals(3, json.getJSONObject("effects").getInt("trebleCompression"))
  }

  @Test
  fun byteOrderMarkIsSkipped() {
    assertEquals(
      VoiceEffectsFile.Result.Read(values),
      VoiceEffectsFile.parse("﻿" + VoiceEffectsFile.format(values)),
    )
  }

  @Test
  fun numbersOutOfRangeAreKeptInRange() {
    val json = file()
    json.getJSONObject("gains").put("64", 99).put("125", -4_000_000_000L)
    json.getJSONObject("effects").put("bassCompression", 7).put("voiceCompression", -1)
    val read = parse(json) as VoiceEffectsFile.Result.Read
    val gains = read.values.gains()
    assertEquals(SpeechEqualizer.MAX_GAIN_DB, gains[0])
    assertEquals(-SpeechEqualizer.MAX_GAIN_DB, gains[1])
    assertArrayEquals(intArrayOf(SpeechEqualizer.MAX_EFFECT_LEVEL, 0, 3), read.values.effects())
  }

  @Test
  fun laterVersionIsNewer() {
    val json = file().put("version", 2).put("loudness", 4)
    assertEquals(VoiceEffectsFile.Result.Newer, parse(json))
  }

  @Test
  fun badVersionOrFormatIsNotRead() {
    assertEquals(VoiceEffectsFile.Result.NotRead, parse(file().put("version", 0)))
    assertEquals(VoiceEffectsFile.Result.NotRead, parse(file().put("version", "1")))
    assertEquals(VoiceEffectsFile.Result.NotRead, parse(file().apply { remove("version") }))
    assertEquals(VoiceEffectsFile.Result.NotRead, parse(file().put("format", "sandfly-items")))
    assertEquals(VoiceEffectsFile.Result.NotRead, parse(file().apply { remove("format") }))
  }

  @Test
  fun unknownOrMissingFieldsAreNotRead() {
    assertEquals(VoiceEffectsFile.Result.NotRead, parse(file().put("name", "Loud")))
    assertEquals(VoiceEffectsFile.Result.NotRead, parse(file().apply { remove("effects") }))
    assertEquals(VoiceEffectsFile.Result.NotRead, parse(file().apply { remove("gains") }))
    val extraBand = file()
    extraBand.getJSONObject("gains").put("32", 3)
    assertEquals(VoiceEffectsFile.Result.NotRead, parse(extraBand))
    val renamedBand = file()
    renamedBand.getJSONObject("gains").remove("64")
    renamedBand.getJSONObject("gains").put("63", 3)
    assertEquals(VoiceEffectsFile.Result.NotRead, parse(renamedBand))
    val missingEffect = file()
    missingEffect.getJSONObject("effects").remove("voiceCompression")
    assertEquals(VoiceEffectsFile.Result.NotRead, parse(missingEffect))
    val unknownEffect = file()
    unknownEffect.getJSONObject("effects").remove("voiceCompression")
    unknownEffect.getJSONObject("effects").put("reverb", 1)
    assertEquals(VoiceEffectsFile.Result.NotRead, parse(unknownEffect))
  }

  @Test
  fun numbersThatArentWholeAreNotRead() {
    val fraction = file()
    fraction.getJSONObject("gains").put("1000", 2.5)
    assertEquals(VoiceEffectsFile.Result.NotRead, parse(fraction))
    val text = file()
    text.getJSONObject("effects").put("bassCompression", "high")
    assertEquals(VoiceEffectsFile.Result.NotRead, parse(text))
    val gainsList = file().put("gains", org.json.JSONArray(List(SpeechEqualizer.BANDS) { 0 }))
    assertEquals(VoiceEffectsFile.Result.NotRead, parse(gainsList))
  }

  @Test
  fun otherTextIsNotRead() {
    assertEquals(VoiceEffectsFile.Result.NotRead, VoiceEffectsFile.parse(""))
    assertEquals(VoiceEffectsFile.Result.NotRead, VoiceEffectsFile.parse("PK\u0003\u0004"))
    assertEquals(VoiceEffectsFile.Result.NotRead, VoiceEffectsFile.parse("[1, 2, 3]"))
    assertEquals(VoiceEffectsFile.Result.NotRead, VoiceEffectsFile.parse("\"sandfly-voice-effects\""))
    assertEquals(VoiceEffectsFile.Result.NotRead, VoiceEffectsFile.parse("{\"format\":"))
  }

  @Test
  fun deepNestingIsNotParsed() {
    val deep = "[".repeat(10_000) + "]".repeat(10_000)
    assertEquals(VoiceEffectsFile.Result.NotRead, VoiceEffectsFile.parse(deep))
    val nested = file()
    nested.getJSONObject("gains").put("64", JSONObject().put("value", 3))
    assertEquals(VoiceEffectsFile.Result.NotRead, parse(nested))
  }

  @Test
  fun bracketsInStringsDontCountAsNesting() {
    assertEquals(1, VoiceEffectsFile.nestingDepth("{\"a\": \"[[{{\\\"]]\"}"))
    assertEquals(3, VoiceEffectsFile.nestingDepth("{\"a\": [{}]}"))
  }

  @Test
  fun largeFilesAreNotRead() {
    val padded = VoiceEffectsFile.format(values).replace("{", "{" + " ".repeat(VoiceEffectsFile.MAX_BYTES))
    assertEquals(VoiceEffectsFile.Result.NotRead, VoiceEffectsFile.parse(padded))
  }

  @Test
  fun presetNameIsTheFileNameWithoutItsEnding() {
    assertEquals("Warm voice", VoiceEffectsFile.presetName("Warm voice.json"))
    assertEquals("Warm voice", VoiceEffectsFile.presetName("Warm voice.JSON"))
    assertEquals("Warm voice", VoiceEffectsFile.presetName("Warm voice.txt"))
    assertEquals("Warm voice (1)", VoiceEffectsFile.presetName("Warm voice (1).json"))
    assertEquals("v1.2 speaker", VoiceEffectsFile.presetName("v1.2 speaker"))
    assertEquals("Warm.json", VoiceEffectsFile.presetName("Warm.json.txt"))
  }

  @Test
  fun presetNameWithoutFileNameIsEmpty() {
    assertEquals("", VoiceEffectsFile.presetName(null))
    assertEquals("", VoiceEffectsFile.presetName(".json"))
    assertEquals("", VoiceEffectsFile.presetName("  .json"))
  }

  @Test
  fun presetNameHasNoControlCharactersAndIsCut() {
    assertEquals("A B", VoiceEffectsFile.presetName("\tA\nB\u0000.json"))
    val long = "x".repeat(SpeechEqualizer.MAX_PRESET_NAME_LENGTH + 20) + ".json"
    assertEquals(SpeechEqualizer.MAX_PRESET_NAME_LENGTH, VoiceEffectsFile.presetName(long).length)
  }
}
