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
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.annotation.VisibleForTesting

/**
 * Reports the external audio outputs, such as Bluetooth and wired headphones, that connect and
 * disconnect, for macros and scripts that run then.
 *
 * Android lists one Bluetooth headset as several outputs, such as A2DP and SCO, which come and go
 * at different times, so outputs are compared by name once none has changed for [SETTLE_MS]. An
 * output that disconnects and connects again within that time isn't reported. Outputs connected
 * when [start] is called aren't reported. Changes go to [listener] on the main thread, and only
 * while it [Listener.wantsChanges].
 */
class AudioDeviceChanges(private val context: Context, private val listener: Listener) {

  /** The kind of an output: Bluetooth, including hearing aids, or wired, including USB. */
  enum class Kind(val key: String) {
    BLUETOOTH("bluetooth"),
    WIRED("wired"),
  }

  /** The output [name] of [kind] connected, or disconnected when [connected] is false. */
  data class Change(val name: String, val kind: Kind, val connected: Boolean)

  interface Listener {
    /** Whether a macro or script runs when an output connects or disconnects. */
    fun wantsChanges(): Boolean

    fun onChanges(changes: List<Change>)
  }

  private val audioManager: AudioManager? = context.getSystemService(AudioManager::class.java)
  private val handler = Handler(Looper.getMainLooper())
  private val settle = Runnable { settle() }
  private var callback: AudioDeviceCallback? = null
  // The outputs connected when the last change settled, by name.
  private var known: Map<String, Kind> = emptyMap()

  /** Starts watching the outputs. Called on the main thread. */
  fun start() {
    if (callback != null) return
    val am = audioManager ?: return
    known = connected(am, context)
    val watcher =
      object : AudioDeviceCallback() {
        // Called once with the outputs connected now when registered; they are already known.
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) = changed()

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) = changed()
      }
    callback = watcher
    am.registerAudioDeviceCallback(watcher, handler)
  }

  /** Stops watching. Called on the main thread. */
  fun shutdown() {
    callback?.let { audioManager?.unregisterAudioDeviceCallback(it) }
    callback = null
    handler.removeCallbacks(settle)
    known = emptyMap()
  }

  private fun changed() {
    handler.removeCallbacks(settle)
    handler.postDelayed(settle, SETTLE_MS)
  }

  private fun settle() {
    val am = audioManager ?: return
    if (callback == null) return
    try {
      val now = connected(am, context)
      val changes = changes(known, now)
      known = now
      if (changes.isNotEmpty() && listener.wantsChanges()) {
        Log.i(TAG, "Audio outputs changed: ${changes.joinToString { "${it.kind.key} ${if (it.connected) "connected" else "disconnected"}" }}")
        listener.onChanges(changes)
      }
    } catch (e: RuntimeException) {
      Log.w(TAG, "Audio output change not handled", e)
    }
  }

  companion object {
    private const val TAG = "AudioDeviceChanges"

    /** How long the outputs must stay the same before a change is reported. */
    const val SETTLE_MS = 1_500L

    /** The outputs that [after] has and [before] hasn't, then those that [before] has and [after] hasn't. */
    @VisibleForTesting
    @JvmStatic
    fun changes(before: Map<String, Kind>, after: Map<String, Kind>): List<Change> =
      after.filterKeys { it !in before }.map { (name, kind) -> Change(name, kind, connected = true) } +
        before.filterKeys { it !in after }.map { (name, kind) -> Change(name, kind, connected = false) }

    /** The kind of an output of [type], or null for one that isn't external, such as the speaker. */
    @VisibleForTesting
    @JvmStatic
    fun kindOf(type: Int): Kind? =
      when (type) {
        AudioDeviceInfo.TYPE_WIRED_HEADSET,
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
        AudioDeviceInfo.TYPE_USB_HEADSET,
        AudioDeviceInfo.TYPE_USB_DEVICE -> Kind.WIRED
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
        AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
        AudioDeviceInfo.TYPE_BLE_HEADSET,
        AudioDeviceInfo.TYPE_BLE_SPEAKER,
        AudioDeviceInfo.TYPE_BLE_BROADCAST,
        AudioDeviceInfo.TYPE_HEARING_AID -> Kind.BLUETOOTH
        else -> null
      }

    /** The external outputs connected now, by name. */
    @JvmStatic
    fun connected(context: Context): Map<String, Kind> =
      context.getSystemService(AudioManager::class.java)?.let { connected(it, context) }.orEmpty()

    private fun connected(am: AudioManager, context: Context): Map<String, Kind> {
      val outputs = LinkedHashMap<String, Kind>()
      // GET_DEVICES_OUTPUTS lists sinks only.
      for (device in am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)) {
        val kind = kindOf(device.type) ?: continue
        outputs.putIfAbsent(AudioDeviceRouter.getDeviceDisplayName(device, context), kind)
      }
      return outputs
    }
  }
}
