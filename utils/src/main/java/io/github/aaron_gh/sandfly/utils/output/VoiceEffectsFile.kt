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
import org.json.JSONException
import org.json.JSONObject
import org.json.JSONTokener

/**
 * Files of the voice effects of one output or saved preset, to share: the gain of each equalizer
 * band and the level of each effect, as a JSON object.
 *
 * ```
 * {
 *   "format": "sandfly-voice-effects",
 *   "version": 1,
 *   "gains": {"64": 0, "125": 0, "250": 0, "500": 0, "1000": 0, "2000": 0, "3000": 0,
 *             "4000": 0, "6000": 0, "8000": 0, "16000": 0},
 *   "effects": {"bassCompression": 0, "voiceCompression": 0, "trebleCompression": 0}
 * }
 * ```
 *
 * "gains" has the gain of each band in dB, from -[SpeechEqualizer.MAX_GAIN_DB] to
 * [SpeechEqualizer.MAX_GAIN_DB], by its centre frequency in Hz. "effects" has the level of each
 * effect, from 0, off, to [SpeechEqualizer.MAX_EFFECT_LEVEL], high. Every field is needed, and a
 * file with any other field, or a number that isn't whole, is not read. Numbers out of range are
 * kept within it.
 */
object VoiceEffectsFile {
  const val FORMAT = "sandfly-voice-effects"
  const val VERSION = 1

  /** The largest file read, in bytes. A file of this format is under 1 KB. */
  const val MAX_BYTES = 16 * 1024

  /** How deeply objects nest in a file of this format: the file, then "gains" and "effects". */
  private const val MAX_DEPTH = 2

  private const val FIELD_FORMAT = "format"
  private const val FIELD_VERSION = "version"
  private const val FIELD_GAINS = "gains"
  private const val FIELD_EFFECTS = "effects"

  /** The file name endings that [presetName] leaves out. */
  private val FILE_EXTENSIONS = listOf(".json", ".txt")

  private val CONTROL_CHARACTERS = Regex("\\p{Cntrl}")

  private val FIELDS = setOf(FIELD_FORMAT, FIELD_VERSION, FIELD_GAINS, FIELD_EFFECTS)

  /** The name of each effect in files, by its index in [Values.effects]. */
  private val EFFECT_NAMES =
    arrayOf("bassCompression", "voiceCompression", "trebleCompression").also {
      check(it.size == SpeechEqualizer.EFFECTS)
    }

  /** What reading a file gave. */
  sealed class Result {
    /** The gains and effect levels of the file. */
    data class Read(val values: Values) : Result()

    /** The file is not JSON, not a voice effects file, or has a field or value that isn't allowed. */
    data object NotRead : Result()

    /** The file is of a later version of the format. */
    data object Newer : Result()
  }

  /** The text of a file of [values]. */
  @JvmStatic
  fun format(values: Values): String {
    val gains = JSONObject()
    for ((band, gain) in values.gains().withIndex()) {
      gains.put(SpeechEqualizer.FREQUENCIES[band].toString(), gain)
    }
    val effects = JSONObject()
    for ((effect, level) in values.effects().withIndex()) {
      effects.put(EFFECT_NAMES[effect], level)
    }
    return JSONObject()
      .put(FIELD_FORMAT, FORMAT)
      .put(FIELD_VERSION, VERSION)
      .put(FIELD_GAINS, gains)
      .put(FIELD_EFFECTS, effects)
      .toString(2) + "\n"
  }

  /** Reads the file in [text]. */
  @JvmStatic
  fun parse(text: String): Result {
    // Editors on Windows can start UTF-8 text with a byte order mark.
    val body = text.removePrefix("\uFEFF")
    // Checked before parsing, which nests a call per level and can run out of stack.
    if (body.length > MAX_BYTES || nestingDepth(body) > MAX_DEPTH) return Result.NotRead
    val json =
      try {
        JSONTokener(body).nextValue() as? JSONObject
      } catch (e: JSONException) {
        null
      } ?: return Result.NotRead
    if (json.opt(FIELD_FORMAT) != FORMAT) return Result.NotRead
    val version = wholeNumber(json.opt(FIELD_VERSION)) ?: return Result.NotRead
    if (version > VERSION) return Result.Newer
    if (version < 1) return Result.NotRead
    for (field in json.keys()) {
      if (field !in FIELDS) return Result.NotRead
    }
    val gains = json.opt(FIELD_GAINS) as? JSONObject ?: return Result.NotRead
    val effects = json.opt(FIELD_EFFECTS) as? JSONObject ?: return Result.NotRead
    if (gains.length() != SpeechEqualizer.BANDS || effects.length() != SpeechEqualizer.EFFECTS) {
      return Result.NotRead
    }
    val gainValues = IntArray(SpeechEqualizer.BANDS)
    for (band in 0 until SpeechEqualizer.BANDS) {
      val gain =
        wholeNumber(gains.opt(SpeechEqualizer.FREQUENCIES[band].toString()))
          ?: return Result.NotRead
      gainValues[band] =
        gain.coerceIn(-SpeechEqualizer.MAX_GAIN_DB.toLong(), SpeechEqualizer.MAX_GAIN_DB.toLong()).toInt()
    }
    val levels = IntArray(SpeechEqualizer.EFFECTS)
    for (effect in 0 until SpeechEqualizer.EFFECTS) {
      val level = wholeNumber(effects.opt(EFFECT_NAMES[effect])) ?: return Result.NotRead
      levels[effect] = level.coerceIn(0L, SpeechEqualizer.MAX_EFFECT_LEVEL.toLong()).toInt()
    }
    return Result.Read(Values(gainValues, levels))
  }

  /**
   * A preset name made from [fileName], the name of a file of this format: without ".json" or
   * ".txt" at its end, with control characters as spaces, and cut as
   * [SpeechEqualizer.cleanPresetName] cuts names; empty if none.
   */
  @JvmStatic
  fun presetName(fileName: String?): String {
    var name = fileName.orEmpty()
    for (extension in FILE_EXTENSIONS) {
      if (name.endsWith(extension, ignoreCase = true)) {
        name = name.dropLast(extension.length)
        break
      }
    }
    return SpeechEqualizer.cleanPresetName(name.replace(CONTROL_CHARACTERS, " "))
  }

  /** [item] if it is a whole number, or null. */
  private fun wholeNumber(item: Any?): Long? =
    when (item) {
      is Int -> item.toLong()
      is Long -> item
      else -> null
    }

  /** How deeply objects and arrays nest in the JSON [text], not counting those in strings. */
  internal fun nestingDepth(text: String): Int {
    var depth = 0
    var deepest = 0
    var inString = false
    var escaped = false
    for (c in text) {
      if (inString) {
        when {
          escaped -> escaped = false
          c == '\\' -> escaped = true
          c == '"' -> inString = false
        }
        continue
      }
      when (c) {
        '"' -> inString = true
        '{',
        '[' -> {
          depth++
          if (depth > deepest) deepest = depth
        }
        '}',
        ']' -> if (depth > 0) depth--
      }
    }
    return deepest
  }
}
