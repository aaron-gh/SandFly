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
import android.os.Looper
import android.os.SystemClock
import androidx.annotation.VisibleForTesting
import com.google.android.accessibility.utils.output.SpeechEqualizer.Output
import com.google.android.libraries.accessibility.utils.log.LogUtils
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.Executor

/**
 * The kind of output speech plays on, for the voice effects of each output in [SpeechEqualizer].
 * [Watcher] finds it when outputs are connected or removed, when the communication device or the
 * low-latency track's output changes, when [recheckAll] is called, and when speech starts, at most
 * every [RECHECK_MS], so that a change in Android's output switcher is found by the next speech.
 */
object SpeechOutput {
  private const val TAG = "SpeechOutput"

  /** How long after outputs change to look again, as Android can move audio a moment later. */
  private const val SETTLE_MS = 1000L

  /** The shortest time between the checks [Watcher.speechStarted] makes. */
  private const val RECHECK_MS = 2000L

  /** The kind of output speech plays on, and the name of the Bluetooth device, if it is one. */
  private data class Found(val output: Output, val device: String?)

  private val NONE = Found(Output.ALL, null)

  @Volatile private var current = NONE

  /** The names of the connected Bluetooth outputs, while a [Watcher] runs; null otherwise. */
  @Volatile private var bluetoothNames: List<String>? = null

  /** The watchers running now. */
  private val watchers = CopyOnWriteArraySet<Watcher>()

  /** Run on the main thread when [current] changes. */
  private val listeners = CopyOnWriteArraySet<Runnable>()

  private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

  /** Guards writes to [current] against a watcher stopping at the same time. */
  private val lock = Any()

  /** The output speech plays on, or [Output.ALL] if it is not known or of no [Output] kind. */
  @JvmStatic fun current(): Output = current.output

  /** The name of the Bluetooth device speech plays on, or null if it plays on none. */
  @JvmStatic fun currentDevice(): String? = current.device

  /** Makes every running watcher check the output now and once Android has settled. */
  @JvmStatic
  fun recheckAll() {
    for (watcher in watchers) watcher.routeChanged()
  }

  /** Runs [listener] on the main thread whenever the output speech plays on changes. */
  @JvmStatic
  fun addListener(listener: Runnable) {
    listeners.add(listener)
  }

  @JvmStatic
  fun removeListener(listener: Runnable) {
    listeners.remove(listener)
  }

  /**
   * [device]'s name, if it is a Bluetooth output with one no longer than
   * [SpeechEqualizer.MAX_DEVICE_NAME_LENGTH].
   */
  private fun bluetoothName(device: AudioDeviceInfo): String? =
    if (outputOf(device.type) == Output.BLUETOOTH) {
      device.productName
        ?.toString()
        ?.trim()
        ?.takeIf { it.isNotEmpty() && it.length <= SpeechEqualizer.MAX_DEVICE_NAME_LENGTH }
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

  /** The names of the Bluetooth outputs among [outputs]. */
  private fun bluetoothNamesOf(outputs: Array<AudioDeviceInfo>?): List<String> =
    outputs?.mapNotNull { bluetoothName(it) }?.distinct().orEmpty()

  /**
   * The names of the Bluetooth outputs connected now, for the Voice effects screen, or none if
   * Android can't list them. While a [Watcher] runs, the names it keeps, without asking Android.
   */
  @JvmStatic
  fun connectedBluetoothNames(context: Context): List<String> =
    bluetoothNames
      ?: try {
        bluetoothNamesOf(
          context.getSystemService(AudioManager::class.java)?.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        )
      } catch (e: Throwable) {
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
   * call starts. [checksWhenSpeaking] says whether [speechStarted] checks the output: false while
   * no voice has separate effects for an output.
   */
  class Watcher(
    context: Context,
    private val usage: () -> Int,
    private val checksWhenSpeaking: () -> Boolean,
    private val callbackHandler: Handler,
    private val onChange: Runnable,
  ) {
    private val audioManager: AudioManager? = context.getSystemService(AudioManager::class.java)
    private val thread = HandlerThread(TAG).apply { start() }
    private val handler = Handler(thread.looper)
    @Volatile private var lastCheck = 0L
    // What this watcher found last, or null before its first check. Several speech connections
    // each have a watcher.
    private var found: Found? = null
    @Volatile private var stopped = false
    private val check = Runnable { check() }
    private val devices =
      object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) = outputsChanged()

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) =
          outputsChanged()
      }
    private var communicationListener: Any? = null

    init {
      watchers.add(this)
      try {
        // Called once with the outputs connected now.
        audioManager?.registerAudioDeviceCallback(devices, handler)
      } catch (e: Throwable) {
        LogUtils.w(TAG, "Cannot watch the outputs: %s", e)
      }
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        // Routing to a communication device moves accessibility audio without an output change.
        try {
          val listener = AudioManager.OnCommunicationDeviceChangedListener { routeChanged() }
          audioManager?.addOnCommunicationDeviceChangedListener(Executor { handler.post(it) }, listener)
          communicationListener = listener
        } catch (e: Throwable) {
          LogUtils.w(TAG, "Cannot watch the communication device: %s", e)
        }
      }
      handler.post(check)
    }

    /** Checks the output again, unless it was checked less than [RECHECK_MS] ago. */
    fun speechStarted() {
      if (SystemClock.uptimeMillis() - lastCheck >= RECHECK_MS && checksWhenSpeaking()) {
        lastCheck = SystemClock.uptimeMillis()
        handler.post(check)
      }
    }

    /** Checks the output now and once Android has settled, as the route of speech changed. */
    fun routeChanged() {
      if (stopped) return
      handler.removeCallbacks(check)
      handler.post(check)
      handler.postDelayed(check, SETTLE_MS)
    }

    private fun outputsChanged() {
      if (stopped) return
      try {
        bluetoothNames = bluetoothNamesOf(audioManager?.getDevices(AudioManager.GET_DEVICES_OUTPUTS))
      } catch (e: Throwable) {
        LogUtils.w(TAG, "Cannot list the outputs: %s", e)
      }
      routeChanged()
    }

    private fun check() {
      if (stopped) return
      lastCheck = SystemClock.uptimeMillis()
      // Before the first answer, an output that can't be found counts as none of the kinds.
      val next = find() ?: (if (found == null) NONE else return)
      val previous: Found
      synchronized(lock) {
        // A watcher stopped while Android answered must not change what a newer one found.
        if (stopped) return
        previous = current
        current = next
      }
      if (previous != next) {
        for (listener in listeners) mainHandler.post(listener)
      }
      if (next == found) return
      LogUtils.d(TAG, "Speech output: %s %s", next.output, next.device ?: "")
      found = next
      callbackHandler.post { if (!stopped) onChange.run() }
    }

    private fun find(): Found? {
      val am = audioManager ?: return null
      return try {
        val usage = usage()
        // The low-latency track can play away from where Android routes this usage.
        LowLatencyAudio.detourFor(usage)?.let {
          return foundOf(it)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          val attributes =
            AudioAttributes.Builder()
              .setUsage(usage)
              .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
              .build()
          am.getAudioDevicesForAttributes(attributes).firstOrNull()?.let {
            return foundOf(it)
          }
        }
        likelyFound(am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).toList())
      } catch (e: Throwable) {
        LogUtils.w(TAG, "Cannot find the speech output: %s", e)
        null
      }
    }

    /**
     * Stops watching, and ends the thread. When no watcher is left, the output is no longer known.
     */
    fun stop() {
      synchronized(lock) {
        stopped = true
        watchers.remove(this)
        if (watchers.isEmpty()) {
          current = NONE
          bluetoothNames = null
        }
      }
      try {
        audioManager?.unregisterAudioDeviceCallback(devices)
      } catch (e: Throwable) {
        // Not registered.
      }
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (communicationListener as? AudioManager.OnCommunicationDeviceChangedListener)?.let {
          try {
            audioManager?.removeOnCommunicationDeviceChangedListener(it)
          } catch (e: Throwable) {
            // Not registered.
          }
        }
      }
      handler.removeCallbacksAndMessages(null)
      thread.quitSafely()
    }
  }
}
