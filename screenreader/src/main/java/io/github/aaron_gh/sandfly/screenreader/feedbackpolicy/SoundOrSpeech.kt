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

package io.github.aaron_gh.sandfly.screenreader.feedbackpolicy

import android.content.SharedPreferences
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.compositor.ActionsAvailable
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions
import java.util.function.IntPredicate

/**
 * An announcement that plays a sound ([SOUND]), is spoken ([SPEECH]), both ([SOUND_AND_SPEECH]) or
 * is [OFF]. Each replaced an on/off switch for the speech, [oldSwitch], whose on is [SPEECH]. With
 * the switch on, the sound also played; with it off, the sound played alone if [offWasSound] and
 * otherwise nothing did.
 *
 * [SOUND] is also spoken when its sound doesn't play: sound feedback is off, the sound is turned off
 * in Individual sounds and vibrations, or the sound theme has no file for it. The sound is still
 * requested then, for its vibration.
 */
class SoundOrSpeech
private constructor(
  /** The list. */
  @JvmField val key: String,
  @JvmField val oldSwitch: String,
  private val oldSwitchDefault: Boolean,
  private val offWasSound: Boolean,
) {
  /** The list's value, or the old switch's matching value while [migrate] hasn't run. */
  fun read(prefs: SharedPreferences): String =
    prefs.getString(key, null)?.takeIf { it in VALUES }
      ?: oldValue(prefs.getBoolean(oldSwitch, oldSwitchDefault))

  fun playsSound(prefs: SharedPreferences): Boolean = modePlaysSound(read(prefs))

  /**
   * Whether the announcement is spoken: [SPEECH] and [SOUND_AND_SPEECH], or [SOUND] when
   * [soundResId] doesn't play.
   */
  fun speaks(prefs: SharedPreferences, soundResId: Int): Boolean =
    modeSpeaks(read(prefs), soundResId)

  /** The list's value for the old switch [on]. */
  fun oldValue(on: Boolean): String =
    when {
      on -> SPEECH
      offWasSound -> SOUND
      else -> OFF
    }

  /**
   * Gives the list the old switch's matching value, unless the list has a value or [force], as
   * after importing a file that holds the old switch.
   */
  @JvmOverloads
  fun migrate(prefs: SharedPreferences, force: Boolean = false) {
    if (!prefs.contains(oldSwitch) || (!force && prefs.contains(key))) return
    prefs.edit().putString(key, oldValue(prefs.getBoolean(oldSwitch, oldSwitchDefault))).apply()
  }

  companion object {
    const val SOUND = "sound"
    const val SPEECH = "speech"
    const val OFF = "off"
    const val SOUND_AND_SPEECH = "sound_and_speech"
    private val VALUES = setOf(SOUND, SPEECH, OFF, SOUND_AND_SPEECH)

    /** Whether a sound plays, by its resource ID; null while the screen reader is off. */
    @Volatile private var playable: IntPredicate? = null

    /** Sets what tells whether a sound plays, or null when the screen reader stops. */
    @JvmStatic
    fun setPlayable(playable: IntPredicate?) {
      this.playable = playable
    }

    /** Whether the sound [soundResId] plays. */
    @JvmStatic fun soundPlays(soundResId: Int): Boolean = playable?.test(soundResId) ?: true

    /** Whether the list value [mode] plays the sound: [SOUND] and [SOUND_AND_SPEECH]. */
    @JvmStatic fun modePlaysSound(mode: String): Boolean = mode == SOUND || mode == SOUND_AND_SPEECH

    /**
     * Whether the list value [mode] speaks the announcement: [SPEECH] and [SOUND_AND_SPEECH], or
     * [SOUND] when the sound [soundResId] doesn't play.
     */
    @JvmStatic
    fun modeSpeaks(mode: String, soundResId: Int): Boolean =
      mode == SPEECH || mode == SOUND_AND_SPEECH || (mode == SOUND && !soundPlays(soundResId))

    /**
     * The sound [soundResId] and [announcement] that the list value [mode] plays and speaks. Sounds
     * mix with speech, so the speech doesn't stop the sound.
     */
    @JvmStatic
    fun feedback(
      mode: String,
      soundResId: Int,
      announcement: CharSequence,
      speakOptions: SpeakOptions?,
    ): Feedback.Part.Builder {
      val feedback = Feedback.part()
      if (modePlaysSound(mode)) feedback.sound(soundResId)
      if (modeSpeaks(mode, soundResId)) feedback.speech(announcement, speakOptions)
      return feedback
    }

    /** "Battery fully charged" and the Full charge sound. */
    @JvmField
    val FULL_CHARGE =
      SoundOrSpeech(
        "pref_full_charge_announcement",
        "pref_announce_full_charge",
        oldSwitchDefault = false,
        offWasSound = false,
      )

    /** "Showing" or "Keyboard hidden" and the Keyboard opened and Keyboard closed sounds. */
    @JvmField
    val KEYBOARD_SHOWN_HIDDEN =
      SoundOrSpeech(
        "pref_keyboard_shown_hidden_announcement",
        "pref_announce_keyboard_shown_hidden",
        oldSwitchDefault = true,
        offWasSound = true,
      )

    /** "Browse mode on" or "Browse mode off" and the browse mode sounds. */
    @JvmField
    val BROWSE_MODE =
      SoundOrSpeech(
        "pref_browse_mode_announcement",
        "pref_announce_browse_mode",
        oldSwitchDefault = true,
        offWasSound = true,
      )

    /** "Screen off" and the Screen off sound, before the screen-off readout. */
    @JvmField
    val SCREEN_OFF =
      SoundOrSpeech(
        "pref_screen_off_announcement",
        "pref_screen_off_say_screen_off",
        oldSwitchDefault = true,
        offWasSound = true,
      )

    /** "Device unlocked" and the Unlock sound, before the unlock readout. */
    @JvmField
    val UNLOCKED =
      SoundOrSpeech(
        "pref_unlock_announcement",
        "pref_unlock_say_unlocked",
        oldSwitchDefault = true,
        offWasSound = true,
      )

    /**
     * A list that replaced no switch: [SPEECH] until it is set, as the announcement was spoken
     * before it had a list. Its old switch is a name never stored, so [migrate] does nothing.
     */
    private fun withoutOldSwitch(key: String) =
      SoundOrSpeech(key, "$key$NO_OLD_SWITCH", oldSwitchDefault = true, offWasSound = false)

    private const val NO_OLD_SWITCH = ".no_old_switch"

    /** "Charging started" or "Charging stopped" and the Charging started and stopped sounds. */
    @JvmField val CHARGING = withoutOldSwitch("pref_charging_announcement")

    /** "Drag started", "Dragged item dropped" or "Drag cancelled" and the drag sounds. */
    @JvmField val DRAG_AND_DROP = withoutOldSwitch("pref_drag_and_drop_announcement")

    /** The lists that replaced a switch, which [migrateAll] and settings files carry over. */
    @JvmField
    val ALL: List<SoundOrSpeech> =
      listOf(FULL_CHARGE, KEYBOARD_SHOWN_HIDDEN, BROWSE_MODE, SCREEN_OFF, UNLOCKED)

    /** Migrates every list, and the Actions available switch. */
    @JvmStatic
    fun migrateAll(prefs: SharedPreferences) {
      ALL.forEach { it.migrate(prefs) }
      ActionsAvailable.migrate(prefs)
    }
  }
}
