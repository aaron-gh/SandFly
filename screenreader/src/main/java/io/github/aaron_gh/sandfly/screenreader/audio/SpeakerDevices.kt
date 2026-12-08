/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.screenreader.audio

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioManager
import androidx.preference.ListPreference
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.audio.AudioDeviceRouter.AudioTarget
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils

/**
 * The Bluetooth, wired and USB outputs, such as a Bluetooth speaker, that move SandFly's audio to
 * another output while they are connected (Change output with these devices), that output (Output
 * with these devices), and the outputs SandFly has seen connected, to choose them from. Outputs are
 * known by the names [AudioDeviceRouter.getDeviceDisplayName] gives them.
 */
object SpeakerDevices {
  /** How many outputs SandFly remembers to offer. */
  private const val MAX_SEEN = 20
  private const val SEPARATOR = "\n"

  /** Returns the names of the outputs listed in Change output with these devices. */
  @JvmStatic
  fun chosen(prefs: SharedPreferences, context: Context): Set<String> =
    prefs.getStringSet(context.getString(R.string.pref_speaker_devices_key), null) ?: emptySet()

  /**
   * Returns the output chosen in Output with these devices: the phone speaker, wired headphones or
   * an output by name.
   */
  @JvmStatic
  fun output(prefs: SharedPreferences, context: Context): AudioTarget =
    when (
      val target =
        AudioTarget.parse(
          SharedPreferencesUtils.getStringPref(
            prefs,
            context.resources,
            R.string.pref_speaker_devices_output_key,
            R.string.pref_speaker_devices_output_default,
          )
        )
    ) {
      AudioTarget.Wired,
      is AudioTarget.SpecificDevice -> target
      else -> AudioTarget.PhoneSpeaker
    }

  /**
   * Returns the target to follow while a [listed] output is connected: the [chosen] output if one
   * of the [connected] outputs, given as type and name, is it and isn't listed itself, otherwise the
   * phone speaker.
   */
  @JvmStatic
  fun target(
    chosen: AudioTarget,
    connected: List<Pair<Int, String>>,
    listed: Set<String>,
  ): AudioTarget {
    val usable = connected.filter { (_, name) -> !isListed(name, listed) }
    val found =
      when (chosen) {
        AudioTarget.Wired -> usable.any { AudioDeviceRouter.isWired(it.first) }
        is AudioTarget.SpecificDevice -> usable.any { it.second.equals(chosen.name, ignoreCase = true) }
        else -> false
      }
    return if (found) chosen else AudioTarget.PhoneSpeaker
  }

  /**
   * Returns the saved values of the Output with these devices choices: Phone speaker, Wired
   * headphones, then each of the [connected] outputs, given as type and name, once by name, leaving
   * out the [listed] ones and the wired ones, which Wired headphones stands for.
   */
  @JvmStatic
  fun outputValues(connected: List<Pair<Int, String>>, listed: Set<String>): List<String> {
    val values = mutableListOf(AudioTarget.VALUE_SPEAKER, AudioTarget.VALUE_WIRED)
    val names = mutableListOf<String>()
    for ((type, name) in connected) {
      if (AudioDeviceRouter.isWired(type) || isListed(name, listed)) continue
      if (name.isBlank() || names.any { it.equals(name, ignoreCase = true) }) continue
      names.add(name)
      values.add(AudioTarget.deviceValue(type, name))
    }
    return values
  }

  /**
   * Fills the Output with these devices list with its choices for the outputs connected now, and
   * says the choice. It is off while no output is listed in Change output with these devices.
   */
  @JvmStatic
  fun updateOutputPreference(preference: ListPreference, context: Context) {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val listed = chosen(prefs, context)
    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    val connected =
      audioManager
        ?.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        .orEmpty()
        .filter { AudioDeviceRouter.isExternalDevice(it) }
        .map { it.type to AudioDeviceRouter.getDeviceDisplayName(it, context) }
    val values = outputValues(connected, listed)
    val names = values.map { nameOf(context, it) }
    preference.entries = names.toTypedArray<CharSequence>()
    preference.entryValues = values.toTypedArray<CharSequence>()
    preference.isEnabled = listed.isNotEmpty()
    val saved =
      SharedPreferencesUtils.getStringPref(
        prefs,
        context.resources,
        R.string.pref_speaker_devices_output_key,
        R.string.pref_speaker_devices_output_default,
      )
    if (saved != preference.value) preference.value = saved
    val index = AudioTarget.indexOfChoice(values, saved)
    preference.summary =
      if (index >= 0) {
        names[index]
      } else {
        "${nameOf(context, saved)} (${context.getString(R.string.value_audio_output_device_disconnected)})"
      }
  }

  /** Returns the name of the Output with these devices choice saved as [value]. */
  private fun nameOf(context: Context, value: String): String =
    when (val target = AudioTarget.parse(value)) {
      AudioTarget.Wired -> context.getString(R.string.value_audio_output_device_wired_headphones)
      is AudioTarget.SpecificDevice -> target.name
      else -> context.getString(R.string.value_audio_output_device_speaker)
    }

  private fun isListed(name: String, listed: Set<String>): Boolean =
    listed.any { it.equals(name, ignoreCase = true) }

  /** Returns the outputs SandFly has seen connected, the most recent first. */
  @JvmStatic
  fun seen(prefs: SharedPreferences, context: Context): List<String> =
    prefs
      .getString(context.getString(R.string.pref_audio_outputs_seen_key), null)
      ?.split(SEPARATOR)
      ?.filter { it.isNotEmpty() } ?: emptyList()

  /** Remembers [names] as the outputs seen most recently. */
  @JvmStatic
  fun remember(prefs: SharedPreferences, context: Context, names: Collection<String>) {
    val seen = seen(prefs, context)
    val updated = merged(names, seen).take(MAX_SEEN)
    if (updated != seen) {
      prefs
        .edit()
        .putString(
          context.getString(R.string.pref_audio_outputs_seen_key),
          updated.joinToString(SEPARATOR),
        )
        .apply()
    }
  }

  /** Returns whether any of the outputs [connected] is one of the [chosen] ones. */
  @JvmStatic
  fun anyChosen(connected: Collection<String>, chosen: Set<String>): Boolean =
    connected.any { name -> chosen.any { it.equals(name, ignoreCase = true) } }

  /**
   * Returns the outputs to choose from: those [connected] now, then those [seen] before, then
   * [chosen] ones not seen lately, each once.
   */
  @JvmStatic
  fun choices(
    connected: Collection<String>,
    seen: List<String>,
    chosen: Set<String>,
  ): List<String> = merged(merged(connected, seen), chosen.sorted())

  /** Returns [first] then the names of [then] not in it, each once, ignoring case. */
  private fun merged(first: Collection<String>, then: Collection<String>): List<String> {
    val result = mutableListOf<String>()
    for (name in first + then) {
      if (name.isNotBlank() && result.none { it.equals(name, ignoreCase = true) }) {
        result.add(name)
      }
    }
    return result
  }
}
