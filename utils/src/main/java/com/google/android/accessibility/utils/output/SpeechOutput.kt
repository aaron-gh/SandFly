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

package com.google.android.accessibility.utils.output

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.SystemClock
import androidx.annotation.VisibleForTesting
import com.google.android.accessibility.utils.output.SpeechEqualizer.Output
import com.google.android.libraries.accessibility.utils.log.LogUtils

/**
 * The kind of output speech plays on, for the voice effects of each output in [SpeechEqualizer].
 * [Watcher] finds it when outputs are connected or removed, and when speech starts, at most every
 * [RECHECK_MS], so that a change in Android's output switcher is found by the next speech.
 */
object SpeechOutput {
  private const val TAG = "SpeechOutput"

  /** How long after outputs change to look again, as Android can move audio a moment later. */
  private const val SETTLE_MS = 1000L

  /** The shortest time between the checks [Watcher.speechStarted] makes. */
  private const val RECHECK_MS = 2000L

  /** The kind of output speech plays on, and the name of the Bluetooth device, if it is one. */
  private data class Found(val output: Output, val device: String?)

  @Volatile private var current = Found(Output.ALL, null)

  /** The output speech plays on, or [Output.ALL] if it is not known or of no [Output] kind. */
  @JvmStatic fun current(): Output = current.output

  /** The name of the Bluetooth device speech plays on, or null if it plays on none. */
  @JvmStatic fun currentDevice(): String? = current.device

  /** [device]'s name, if it is a Bluetooth output with one. */
  private fun bluetoothName(device: AudioDeviceInfo): String? =
    if (outputOf(device.type) == Output.BLUETOOTH) {
      device.productName?.toString()?.trim()?.takeIf { it.isNotEmpty() }
    } else {
      null
    }

  /** The kind of output and Bluetooth device name of [device]. */
  private fun foundOf(device: AudioDeviceInfo): Found =
    Found(outputOf(device.type), bluetoothName(device))

  /**
   * Before Android 13: the output media most likely goes to among the connected [outputs], with
   * the name of the Bluetooth device it is.
   */
  private fun likelyFound(outputs: List<AudioDeviceInfo>): Found {
    val output = likelyOutput(outputs.map { it.type })
    val device =
      if (output == Output.BLUETOOTH) {
        outputs
          .firstOrNull { it.type != AudioDeviceInfo.TYPE_BLUETOOTH_SCO && bluetoothName(it) != null }
          ?.let { bluetoothName(it) }
      } else {
        null
      }
    return Found(output, device)
  }

  /**
   * The names of the Bluetooth outputs connected now, for the Voice effects screen, or none if
   * Android can't list them.
   */
  @JvmStatic
  fun connectedBluetoothNames(context: Context): List<String> =
    try {
      context
        .getSystemService(AudioManager::class.java)
        ?.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        ?.mapNotNull { bluetoothName(it) }
        ?.distinct()
        .orEmpty()
    } catch (e: RuntimeException) {
      emptyList()
    }

  /** The kind of output of [AudioDeviceInfo] type [type], or [Output.ALL] for others. */
  @VisibleForTesting
  @JvmStatic
  fun outputOf(type: Int?): Output =
    when (type) {
      AudioDeviceInfo.TYPE_BUILTIN_SPEAKER,
      AudioDeviceInfo.TYPE_BUILTIN_SPEAKER_SAFE,
      AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> Output.SPEAKER
      AudioDeviceInfo.TYPE_WIRED_HEADSET,
      AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
      AudioDeviceInfo.TYPE_USB_HEADSET,
      AudioDeviceInfo.TYPE_USB_DEVICE -> Output.WIRED
      AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
      AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
      AudioDeviceInfo.TYPE_BLE_HEADSET,
      AudioDeviceInfo.TYPE_BLE_SPEAKER,
      AudioDeviceInfo.TYPE_BLE_BROADCAST,
      AudioDeviceInfo.TYPE_HEARING_AID -> Output.BLUETOOTH
      else -> Output.ALL
    }

  /**
   * Before Android 13, which says where audio of each kind goes: the output media most likely goes
   * to among [types], the connected outputs.
   */
  @VisibleForTesting
  @JvmStatic
  fun likelyOutput(types: List<Int>): Output =
    when {
      types.any { outputOf(it) == Output.BLUETOOTH && it != AudioDeviceInfo.TYPE_BLUETOOTH_SCO } ->
        Output.BLUETOOTH
      types.any { outputOf(it) == Output.WIRED } -> Output.WIRED
      else -> Output.SPEAKER
    }

  /**
   * Finds the output that audio of [usage] plays on, and calls [onChange] on [callbackHandler]
   * when it changes. Its own thread asks Android, which can take hundreds of milliseconds while a
   * call starts.
   */
  class Watcher(
    context: Context,
    private val usage: () -> Int,
    private val callbackHandler: Handler,
    private val onChange: Runnable,
  ) {
    private val audioManager: AudioManager? = context.getSystemService(AudioManager::class.java)
    private val thread = HandlerThread(TAG).apply { start() }
    private val handler = Handler(thread.looper)
    @Volatile private var lastCheck = 0L
    // What this watcher found last. Several speech connections each have a watcher.
    private var found = Found(Output.ALL, null)
    @Volatile private var stopped = false
    private val check = Runnable { check() }
    private val devices =
      object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) = outputsChanged()

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) =
          outputsChanged()
      }

    init {
      try {
        // Called once with the outputs connected now.
        audioManager?.registerAudioDeviceCallback(devices, handler)
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Cannot watch the outputs: %s", e)
      }
      handler.post(check)
    }

    /** Checks the output again, unless it was checked less than [RECHECK_MS] ago. */
    fun speechStarted() {
      if (SystemClock.uptimeMillis() - lastCheck >= RECHECK_MS) {
        lastCheck = SystemClock.uptimeMillis()
        handler.post(check)
      }
    }

    private fun outputsChanged() {
      handler.removeCallbacks(check)
      handler.post(check)
      handler.postDelayed(check, SETTLE_MS)
    }

    private fun check() {
      if (stopped) return
      lastCheck = SystemClock.uptimeMillis()
      val next = find() ?: return
      current = next
      if (next == found) return
      LogUtils.d(TAG, "Speech output: %s %s", next.output, next.device ?: "")
      found = next
      callbackHandler.post { if (!stopped) onChange.run() }
    }

    private fun find(): Found? {
      val am = audioManager ?: return null
      return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          val attributes =
            AudioAttributes.Builder()
              .setUsage(usage())
              .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
              .build()
          am.getAudioDevicesForAttributes(attributes).firstOrNull()?.let {
            return foundOf(it)
          }
        }
        likelyFound(am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).toList())
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Cannot find the speech output: %s", e)
        null
      }
    }

    /** Stops watching, and ends the thread. */
    fun stop() {
      stopped = true
      try {
        audioManager?.unregisterAudioDeviceCallback(devices)
      } catch (e: RuntimeException) {
        // Not registered.
      }
      handler.removeCallbacksAndMessages(null)
      thread.quitSafely()
    }
  }
}
