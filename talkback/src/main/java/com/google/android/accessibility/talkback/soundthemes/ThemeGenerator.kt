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

package com.google.android.accessibility.talkback.soundthemes

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.StringRes
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.individualfeedback.FeedbackItem
import com.google.android.accessibility.talkback.individualfeedback.IndividualFeedbackSettings
import com.google.android.accessibility.talkback.sandflyai.SandflyAi
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import kotlin.math.ceil
import kotlin.math.round
import org.json.JSONException
import org.json.JSONObject

/**
 * Generates the sounds of a sound theme from a description: an AI service writes a prompt for each
 * sound, ElevenLabs makes the audio, and each sound is cut to the length and level of SandFly's own.
 */
object ThemeGenerator {
  /** The generated sounds and their prompts, kept with the theme for later changes. */
  const val PLAN_FILE = "generation.json"

  /** Notes which sounds were generated and how; kept and shared with the theme. */
  private const val NOTICE_FILE = "NOTICE.txt"

  /** The sounds chosen to generate, and what the others play. */
  const val PREF_SOUNDS = "pref_theme_generator_sounds"
  const val PREF_OTHERS = "pref_theme_generator_others"
  const val PREF_DESCRIPTION = "pref_theme_generator_description"
  const val OTHERS_DEFAULT = "default"
  const val OTHERS_NONE = "none"

  private const val MAX_NAME = 60
  private const val MAX_TEXT = 300
  private const val MAX_DESCRIPTION = 1000
  private const val MIN_LENGTH_SECONDS = 0.05
  private const val MAX_LENGTH_SECONDS = 3.0

  /** The sounds chosen until the person chooses others: those heard most. */
  val DEFAULT_SOUNDS =
    setOf(
      "focus", "focus_actionable", "view_entered", "tick", "long_clicked", "scroll_tone", "chime_up",
      "chime_down", "complete", "window_state", "keyboard_opened", "keyboard_closed",
      "insertion_point_moved", "hyperlink", "loading",
    )

  /** A group of sounds, as listed to choose from. */
  class Group(@StringRes val title: Int, val items: List<FeedbackItem>)

  private val GROUP_KEYS: List<Pair<Int, List<String>>> =
    listOf(
      R.string.theme_generator_group_navigation to
        listOf(
          "focus", "focus_actionable", IndividualFeedbackSettings.ACTIONS_AVAILABLE, "view_entered",
          "tick", "long_clicked", "scroll_tone", "chime_up", "chime_down", "complete", "window_state",
          "column_wrap", "column_wrap_back", "next_reading_control", "previous_reading_control",
          "insertion_point_moved", "radial_menu",
        ),
      R.string.theme_generator_group_text to
        listOf("typo", "hyperlink", "formatting", IndividualFeedbackSettings.EMOJI, "browse_mode_on_v4_2", "browse_mode_off_v4_2"),
      R.string.theme_generator_group_system to
        listOf(
          "keyboard_opened", "keyboard_closed", "screen_off", "screen_on", "screen_hidden", "screen_shown",
          "loading", "model_loading", "sandfly_notification", "full_charge", SoundThemes.VOLUME_CHANGE,
        ),
      R.string.theme_generator_group_edge to listOf("edge_gesture_bottom", "edge_gesture_middle", "edge_gesture_top"),
      R.string.theme_generator_group_controls to
        listOf(
          "control_button", "control_checkbox", "control_radio_button", "control_edit_text",
          "control_combo_box", "control_slider", "control_link", "control_image", "control_clock",
          "control_tab", "control_menu_item", "control_list_item", "control_tree_item",
        ),
      R.string.theme_generator_group_braille to
        listOf(
          "display_connected", "display_disconnected", "double_beep", "turn_on", "turn_off",
          "calibration_done", "braille_keyboard_character", "braille_keyboard_space",
          "braille_keyboard_delete", "braille_keyboard_new_line",
        ),
      R.string.theme_generator_group_agent to IndividualFeedbackSettings.AGENT_SOUNDS.map { it.key },
    )

  /** The sounds that can be generated, in groups. Agent sounds only with SandFly Pro. */
  fun groups(): List<Group> {
    val sounds = SoundThemes.SOUNDS.filter { isOffered(it) }
    val byKey = sounds.associateBy { it.key }
    val groups = GROUP_KEYS.map { (title, keys) -> Group(title, keys.mapNotNull { byKey[it] }) }
    val grouped = GROUP_KEYS.flatMap { it.second }.toSet()
    val other = sounds.filter { it.key !in grouped }
    return (groups + Group(R.string.theme_generator_group_other, other)).filter { it.items.isNotEmpty() }
  }

  /** The sounds that can be generated. */
  fun sounds(): List<FeedbackItem> = groups().flatMap { it.items }

  private fun isOffered(item: FeedbackItem): Boolean =
    SandflyAi.isAvailable || IndividualFeedbackSettings.AGENT_SOUNDS.none { it.key == item.key }

  /** The sounds chosen to generate. */
  fun chosen(prefs: SharedPreferences): Set<String> =
    prefs.getStringSet(PREF_SOUNDS, null)?.toSet() ?: DEFAULT_SOUNDS

  // ---------------------------------------------------------------------------------------------
  // Lengths and levels

  /** How long a sound may be after cutting, and how loud, from SandFly's own sound. */
  data class Shape(val maxSeconds: Double, val peakDb: Double)

  private val shapes = HashMap<String, Shape>()

  /** The shape of [item]: twice as long as SandFly's sound at most, at the same peak. */
  fun shape(context: Context, item: FeedbackItem): Shape =
    synchronized(shapes) { shapes[item.key] } ?: readShape(context, item).also { shape ->
      synchronized(shapes) { shapes[item.key] = shape }
    }

  private fun readShape(context: Context, item: FeedbackItem): Shape {
    val name = item.resourceNames.firstOrNull() ?: item.key
    val id = context.resources.getIdentifier(name, "raw", context.packageName)
    val pcm =
      if (id == 0) null
      else try {
        context.resources.openRawResource(id).use { GeneratedAudio.readLimited(it, 4 * 1024 * 1024) }
          ?.let { GeneratedAudio.readWav(it) }
      } catch (e: Exception) {
        null
      }
    if (pcm == null) return Shape(0.3, -7.0)
    // Recorded sounds die away more slowly than SandFly's own.
    val length = (pcm.seconds * 2).coerceIn(0.06, 1.5)
    val peak = GeneratedAudio.peakDb(pcm).coerceIn(-20.0, -3.0)
    return Shape(length, peak)
  }

  /** The length to ask ElevenLabs for: room for the sound, which is then cut. */
  fun requestSeconds(maxSeconds: Double): Double =
    (round((maxSeconds + 0.3) * 10) / 10).coerceIn(ElevenLabsSounds.MIN_SECONDS, ElevenLabsSounds.MAX_SECONDS)

  /** About how many ElevenLabs credits generating [items] uses. */
  fun credits(context: Context, items: Collection<FeedbackItem>): Int =
    ceil(items.sumOf { requestSeconds(shape(context, it).maxSeconds) } * ElevenLabsSounds.CREDITS_PER_SECOND).toInt()

  // ---------------------------------------------------------------------------------------------
  // Plans

  /** A theme's shared style and the prompt of each sound. */
  data class Plan(
    val name: String,
    val description: String,
    val style: String,
    val sounds: Map<String, Sound>,
  ) {
    fun toJson(): String {
      val sounds = JSONObject()
      for ((key, sound) in this.sounds) {
        val entry = JSONObject().put("prompt", sound.prompt)
        sound.maxSeconds?.let { entry.put("max_seconds", it) }
        sounds.put(key, entry)
      }
      return JSONObject()
        .put("name", name)
        .put("description", description)
        .put("style", style)
        .put("model", ElevenLabsSounds.MODEL)
        .put("sounds", sounds)
        .toString(2)
    }
  }

  /** The prompt of one sound, and the length it may be when the person changed it. */
  data class Sound(val prompt: String, val maxSeconds: Double? = null)

  /** The request to the AI service for a plan for [items]. */
  fun planRequest(context: Context, description: String, items: List<FeedbackItem>): String {
    val list =
      items.joinToString("\n") { item ->
        val seconds = shape(context, item).maxSeconds
        "- ${item.key}: ${context.getString(item.title)}. At most ${"%.2f".format(java.util.Locale.ROOT, seconds)} s."
      }
    return """
      You plan a sound theme for SandFly, a screen reader for blind people on Android.

      Each sound is generated by a text-to-sound-effects model from a prompt, then cut after its
      first sound to a maximum length and levelled. People hear these sounds thousands of times a
      day, so they have to be short, start at once, sound pleasant at the hundredth repeat, and be
      easy to tell apart.

      Write one style line that every sound shares: the material or source, the room and the
      recording, such as "close-miked, dry room, no reverb, no music, no background noise". Then
      one prompt per sound. Each prompt describes one concrete physical action that a real
      recording could capture, such as a fingertip on a wooden block or a felt mallet on a small
      glass, never a synthesizer, a beep or a musical instrument unless the description asks for
      one. Say how many hits there are and whether it is higher or lower than related sounds. Make
      paired sounds, such as up and down, opened and closed, on and off, recognisable mirrors of
      each other, and keep different kinds of event clearly different. Keep the most frequent
      sounds (focus, view_entered, insertion_point_moved, scroll_tone) the softest and plainest.
      Keep each prompt under 30 words and do not repeat the style line in it.

      Write the style line and the prompts in English. Write the theme name (at most 5 words) and
      a one-sentence description of the theme in the language of the theme description.

      Theme description: ${description.take(MAX_DESCRIPTION)}

      Sounds:
      $list

      Answer with only a JSON object:
      {"name": "...", "description": "...", "style": "...", "sounds": {"<sound>": "<prompt>", ...}}
    """.trimIndent()
  }

  /** The plan in the AI service's [answer], with a prompt for each of [items], or null. */
  fun parsePlan(answer: String, items: List<FeedbackItem>, description: String): Plan? {
    val json = jsonIn(answer) ?: return null
    val style = clean(json.optString("style"), MAX_TEXT)
    val prompts = json.optJSONObject("sounds") ?: return null
    val sounds = LinkedHashMap<String, Sound>()
    for (item in items) {
      val prompt = clean(prompts.optString(item.key), ElevenLabsSounds.MAX_PROMPT_LENGTH)
      // A sound the answer left out gets a prompt from its name.
      sounds[item.key] = Sound(prompt.ifEmpty { "A short interface sound for " + item.key.replace('_', ' ') })
    }
    if (prompts.length() == 0) return null
    val name = clean(json.optString("name"), MAX_NAME).ifEmpty { clean(description, MAX_NAME) }
    return Plan(name, clean(json.optString("description"), MAX_TEXT), style, sounds)
  }

  /** The request to the AI service to change the prompt of [item] as the person asked. */
  fun changeRequest(context: Context, plan: Plan, item: FeedbackItem, request: String, maxSeconds: Double): String {
    val sound = plan.sounds[item.key]
    return """
      A sound of a screen reader's sound theme is generated from a prompt by a text-to-sound-effects
      model, then cut to a maximum length. Rewrite the prompt so that the sound changes as the
      person asks, and keep everything they did not ask to change. Write the prompt in English,
      under 30 words, without the style line. If the person asks for a longer or shorter sound,
      also give the new maximum length in seconds, from $MIN_LENGTH_SECONDS to $MAX_LENGTH_SECONDS.

      Theme style: ${plan.style}
      Sound: ${item.key}, ${context.getString(item.title)}
      Maximum length: ${"%.2f".format(java.util.Locale.ROOT, maxSeconds)} s
      Current prompt: ${sound?.prompt.orEmpty()}
      The person asks: ${request.take(MAX_DESCRIPTION)}

      Answer with only a JSON object: {"prompt": "...", "max_seconds": <number or null>}
    """.trimIndent()
  }

  /** The changed sound in the AI service's [answer], or null. */
  fun parseChange(answer: String, old: Sound?): Sound? {
    val json = jsonIn(answer) ?: return null
    val prompt = clean(json.optString("prompt"), ElevenLabsSounds.MAX_PROMPT_LENGTH)
    if (prompt.isEmpty()) return null
    val seconds = json.optDouble("max_seconds")
    val length =
      if (seconds.isNaN()) old?.maxSeconds else seconds.coerceIn(MIN_LENGTH_SECONDS, MAX_LENGTH_SECONDS)
    return Sound(prompt, length)
  }

  // Some services wrap JSON in a code block or text.
  private fun jsonIn(answer: String): JSONObject? {
    val start = answer.indexOf('{')
    val end = answer.lastIndexOf('}')
    if (start < 0 || end <= start) return null
    return try {
      JSONObject(answer.substring(start, end + 1))
    } catch (e: JSONException) {
      null
    }
  }

  private fun clean(text: String, max: Int): String =
    text.replace(Regex("\\s+"), " ").trim().take(max)

  /** The plan kept with [theme], or null if its sounds were not generated. */
  fun plan(theme: SoundTheme): Plan? {
    val file = File(theme.directory, PLAN_FILE)
    if (!file.isFile || file.length() > 256 * 1024) return null
    return try {
      val json = JSONObject(file.readText())
      val sounds = LinkedHashMap<String, Sound>()
      val entries = json.optJSONObject("sounds") ?: return null
      for (key in entries.keys()) {
        val entry = entries.optJSONObject(key) ?: continue
        val seconds = entry.optDouble("max_seconds")
        sounds[key] = Sound(entry.optString("prompt"), seconds.takeUnless { it.isNaN() })
      }
      Plan(json.optString("name"), json.optString("description"), json.optString("style"), sounds)
    } catch (e: IOException) {
      null
    } catch (e: JSONException) {
      null
    }
  }

  /** Keeps [plan] with [theme], and the notice that its sounds were generated. */
  @Throws(IOException::class)
  fun savePlan(theme: SoundTheme, plan: Plan) {
    theme.directory.mkdirs()
    val file = File(theme.directory, PLAN_FILE)
    val temporary = File(theme.directory, "$PLAN_FILE.tmp")
    temporary.writeText(plan.toJson())
    if (!temporary.renameTo(file)) {
      temporary.delete()
      throw IOException("Cannot save $PLAN_FILE")
    }
    val notice =
      "Sounds generated with ElevenLabs Sound Effects (${ElevenLabsSounds.MODEL}) from these prompts, " +
        "then cut and levelled by SandFly. ElevenLabs' terms decide how these sounds may be used " +
        "and shared.\n\nStyle: ${plan.style}\n\n" +
        plan.sounds.entries.joinToString("") { (key, sound) -> "$key: ${sound.prompt}\n" }
    File(theme.directory, NOTICE_FILE).writeText(notice)
  }

  // ---------------------------------------------------------------------------------------------
  // Generating

  /** Why a sound couldn't be generated, for the person. */
  fun message(context: Context, error: Throwable): String =
    when {
      error is ElevenLabsSounds.Failure && error.code == "cancelled" -> context.getString(R.string.theme_generator_cancelled)
      error is ElevenLabsSounds.Failure && error.status == 0 -> context.getString(R.string.theme_generator_no_connection)
      error is ElevenLabsSounds.Failure && error.code == "quota_exceeded" ->
        context.getString(R.string.theme_generator_no_credits)
      error is ElevenLabsSounds.Failure && (error.status == 401 || error.code == "invalid_api_key") ->
        context.getString(R.string.theme_generator_bad_key)
      error is ElevenLabsSounds.Failure && error.status in 200..299 ->
        context.getString(R.string.theme_generator_bad_audio)
      error is ElevenLabsSounds.Failure ->
        context.getString(R.string.theme_generator_failed, error.status, error.message.orEmpty().take(200))
      else -> context.getString(R.string.theme_generator_failed_other)
    }

  /**
   * Generates [item] from [plan] and makes it the item's sound in the theme of [prefs]. Blocks; not
   * on the main thread.
   *
   * @throws ElevenLabsSounds.Failure when ElevenLabs refuses, or its audio can't be used
   */
  fun generate(context: Context, prefs: SharedPreferences, key: String, plan: Plan, item: FeedbackItem) {
    val sound = plan.sounds[item.key] ?: throw ElevenLabsSounds.Failure(200, "no_prompt", "")
    val shape = shape(context, item)
    val length = sound.maxSeconds ?: shape.maxSeconds
    val prompt = listOf(sound.prompt.trim().trimEnd('.'), plan.style.trim()).filter { it.isNotEmpty() }.joinToString(". ")
    val audio = ElevenLabsSounds.generate(key, prompt, requestSeconds(length))
    val pcm = GeneratedAudio.readWav(audio) ?: throw ElevenLabsSounds.Failure(200, "format", "")
    val cut = GeneratedAudio.trim(pcm, length, shape.peakDb) ?: throw ElevenLabsSounds.Failure(200, "silent", "")
    val result =
      SoundThemes.setSound(context, prefs, item, ByteArrayInputStream(GeneratedAudio.writeWav(cut)), "wav")
    if (result != SoundThemes.Result.OK) throw ElevenLabsSounds.Failure(200, "save", result.name)
  }
}
