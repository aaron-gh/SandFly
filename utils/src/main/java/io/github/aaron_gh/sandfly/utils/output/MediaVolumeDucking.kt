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

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioManager
import android.os.Build
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.util.function.IntConsumer
import kotlin.math.roundToInt

/**
 * Audio output > Audio ducking level: lowers the media volume while SandFly speaks to a percentage
 * of what it was, and sets it back after. Android's own ducking, through audio focus, lowers other
 * audio by a fixed amount instead, and is used with [SYSTEM].
 *
 * The volume is set back only while it is still the lowered volume on the same outputs. A change
 * made meanwhile, by the user or by an app, stays. The volumes are saved before the change, so that
 * [restoreSaved], when SandFly starts, sets back a volume left lowered when SandFly stopped.
 *
 * Main thread only.
 */
class MediaVolumeDucking(private val media: MediaVolume, private val store: Store) {

  /** The media volume. */
  interface MediaVolume {
    /** The volume step of the media volume. */
    fun volume(): Int

    /** The lowest step of the media volume. */
    fun minVolume(): Int

    fun setVolume(volume: Int)

    /** Whether media plays now and its volume can be lowered: not fixed and not muted. */
    fun canLower(): Boolean

    /** The outputs connected now; the volume steps belong to the output in use. */
    fun outputs(): String
  }

  /** Keeps a lowered volume across a stop of SandFly. */
  interface Store {
    fun save(duck: Duck)

    fun load(): Duck?

    fun clear()
  }

  /** A lowered volume: [lowered] from [original], with [outputs] connected. */
  data class Duck(val original: Int, val lowered: Int, val outputs: String)

  /** The percentage of the media volume kept while SandFly speaks, or [SYSTEM]. */
  private var percent = SYSTEM

  private var duck: Duck? = null

  /** Called with each volume this class is about to set. */
  private var beforeChange: IntConsumer? = null

  /** Sets what is told each volume this class is about to set, before it sets it. */
  fun setBeforeChange(beforeChange: IntConsumer?) {
    this.beforeChange = beforeChange
  }

  /**
   * Sets the percentage of the media volume kept while speaking, or [SYSTEM], and returns whether
   * it changed. A volume lowered now is set back when it changes.
   */
  fun setPercent(percent: Int): Boolean {
    if (percent == this.percent) {
      return false
    }
    restore()
    this.percent = percent
    return true
  }

  /** Whether this class lowers the media volume, rather than Android's ducking. */
  fun isEnabled(): Boolean = percent in MIN_PERCENT..MAX_PERCENT

  /** Whether the media volume is lowered now. */
  fun isLowered(): Boolean = duck != null

  /** Lowers the media volume, if media plays and it isn't lowered already. */
  fun lower() {
    if (!isEnabled() || duck != null || !media.canLower()) {
      return
    }
    val volume = media.volume()
    val lowered = loweredVolume(volume, media.minVolume(), percent)
    if (lowered >= volume) {
      return
    }
    val newDuck = Duck(volume, lowered, media.outputs())
    // Saved first, so that a stop of SandFly before speech ends leaves it to be set back.
    store.save(newDuck)
    duck = newDuck
    LogUtils.v(TAG, "Lower media volume from %d to %d.", volume, lowered)
    setVolume(lowered)
  }

  /** Sets back the media volume lowered by [lower], unless it changed meanwhile. */
  fun restore() {
    val lowered = duck ?: return
    duck = null
    store.clear()
    restore(lowered)
  }

  /** Sets back a media volume left lowered when SandFly stopped before speech ended. */
  fun restoreSaved() {
    if (duck != null) {
      return
    }
    val saved = store.load() ?: return
    store.clear()
    LogUtils.v(TAG, "Media volume left lowered at %d.", saved.lowered)
    restore(saved)
  }

  private fun restore(lowered: Duck) {
    val volume = media.volume()
    if (volume != lowered.lowered || media.outputs() != lowered.outputs) {
      // Changed meanwhile, or on another output: that volume stays.
      LogUtils.v(TAG, "Media volume changed to %d while lowered; kept.", volume)
      return
    }
    LogUtils.v(TAG, "Restore media volume from %d to %d.", volume, lowered.original)
    setVolume(lowered.original)
  }

  private fun setVolume(volume: Int) {
    beforeChange?.accept(volume)
    media.setVolume(volume)
  }

  /** The media volume of [audioManager], with STREAM_MUSIC. */
  private class AudioManagerMediaVolume(private val audioManager: AudioManager) : MediaVolume {
    override fun volume(): Int = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)

    override fun minVolume(): Int =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        audioManager.getStreamMinVolume(AudioManager.STREAM_MUSIC)
      } else {
        0
      }

    override fun setVolume(volume: Int) {
      try {
        // No flags: no volume panel and no sound.
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, volume, 0)
      } catch (e: SecurityException) {
        LogUtils.w(TAG, "Cannot set the media volume: %s", e)
      }
    }

    override fun canLower(): Boolean =
      audioManager.isMusicActive &&
        !audioManager.isVolumeFixed &&
        // Setting a volume would unmute it.
        !audioManager.isStreamMute(AudioManager.STREAM_MUSIC)

    override fun outputs(): String =
      audioManager
        .getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        .map { it.id }
        .sorted()
        .joinToString(",")
  }

  /** Keeps a lowered volume in preferences of its own, which backups leave out. */
  private class PreferenceStore(private val prefs: SharedPreferences) : Store {
    override fun save(duck: Duck) {
      prefs
        .edit()
        .putInt(KEY_ORIGINAL, duck.original)
        .putInt(KEY_LOWERED, duck.lowered)
        .putString(KEY_OUTPUTS, duck.outputs)
        .apply()
    }

    override fun load(): Duck? {
      val original = prefs.getInt(KEY_ORIGINAL, -1)
      val lowered = prefs.getInt(KEY_LOWERED, -1)
      val outputs = prefs.getString(KEY_OUTPUTS, null)
      if (original < 0 || lowered < 0 || outputs == null) {
        return null
      }
      return Duck(original, lowered, outputs)
    }

    override fun clear() {
      if (prefs.contains(KEY_LOWERED)) {
        prefs.edit().clear().apply()
      }
    }
  }

  companion object {
    private const val TAG = "MediaVolumeDucking"
    private const val PREFS_NAME = "media_volume_ducking"
    private const val KEY_ORIGINAL = "original"
    private const val KEY_LOWERED = "lowered"
    private const val KEY_OUTPUTS = "outputs"

    /** Android's ducking, through audio focus. */
    const val SYSTEM = 0

    private const val MIN_PERCENT = 1
    private const val MAX_PERCENT = 99

    /** Lowers the media volume of [audioManager], keeping the volumes in [context]'s storage. */
    @JvmStatic
    fun create(context: Context, audioManager: AudioManager): MediaVolumeDucking =
      MediaVolumeDucking(
        AudioManagerMediaVolume(audioManager),
        PreferenceStore(SharedPreferencesUtils.getSharedPreferences(context, PREFS_NAME)),
      )

    /**
     * The percentage of the Audio ducking level setting's [value]: a percentage from 1 to 99, or
     * [SYSTEM] for any other value.
     */
    @JvmStatic
    fun percentOf(value: String?): Int {
      val percent = value?.toIntOrNull() ?: return SYSTEM
      return if (percent in MIN_PERCENT..MAX_PERCENT) percent else SYSTEM
    }

    /**
     * The volume step for [percent] of [volume], rounded, and at least one step and [minVolume],
     * so that media isn't muted. [volume] itself when that is no lower.
     */
    @JvmStatic
    fun loweredVolume(volume: Int, minVolume: Int, percent: Int): Int {
      val floor = maxOf(minVolume, 1)
      if (volume <= floor) {
        return volume
      }
      val lowered = (volume * percent / 100.0).roundToInt()
      return lowered.coerceIn(floor, volume)
    }
  }
}
