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

package com.google.android.accessibility.talkback.shizuku

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.os.Binder
import android.os.IBinder
import android.os.Parcel
import android.os.ParcelFileDescriptor
import android.os.RemoteException
import android.os.SystemClock
import android.util.Log
import java.io.IOException
import java.lang.reflect.Proxy

/**
 * The shell user's part of remote control, for a device controlled from another: vibrations, all
 * the audio the device plays, and the other device's microphone in place of this one's. The shell
 * user holds ACCESS_VIBRATOR_STATE and MODIFY_AUDIO_ROUTING, which apps can't have.
 */
internal class RemoteShell(private val context: () -> Context?) {
  // Vibrations.

  @Volatile private var vibrationWatcher: IVibrationWatcher? = null
  private var vibrationListener: Any? = null

  @Synchronized
  fun watchVibrations(watcher: IVibrationWatcher?): String? {
    vibrationWatcher = watcher
    if (watcher == null || vibrationListener != null) return null
    return try {
      val listener = vibrationListener()
      if (registerWithManager(listener) || registerWithVibrator(listener)) {
        vibrationListener = listener
        null
      } else {
        "This Android version can't report its vibrator"
      }
    } catch (e: Throwable) {
      e.toString()
    }
  }

  /** A Binder that answers onVibrating(boolean), the hidden listener's only call. */
  private inner class StateBinder : Binder() {
    init {
      attachInterface(null, VIBRATOR_LISTENER)
    }

    override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
      if (code != FIRST_CALL_TRANSACTION) return super.onTransact(code, data, reply, flags)
      data.enforceInterface(VIBRATOR_LISTENER)
      val on = data.readInt() != 0
      val time = SystemClock.elapsedRealtime()
      val watcher = vibrationWatcher ?: return true
      // What plays, so that the other device plays the same rather than a buzz.
      val effect = if (on) currentEffect() else null
      try {
        watcher.onVibration(on, time, effect)
      } catch (e: RemoteException) {
        vibrationWatcher = null
      }
      return true
    }
  }

  /**
   * The effect the vibrator plays now, as the vibrator service's dump describes it, such as
   * "Composed{segments=[Primitive{primitive=TICK, scale=0.59, delay=0}]}".
   */
  private fun currentEffect(): String? =
    try {
      val binder = serviceBinder("vibrator_manager")
      if (binder == null) {
        null
      } else {
        val (read, write) = ParcelFileDescriptor.createPipe()
        // Asynchronously, so that a large dump can't fill the pipe while this waits.
        binder.dumpAsync(write.fileDescriptor, arrayOf())
        write.close()
        val dump =
          ParcelFileDescriptor.AutoCloseInputStream(read).bufferedReader().use { it.readText() }
        dump
          .substringAfter("CurrentVibration:", "")
          .lineSequence()
          .takeWhile { !it.trim().startsWith("NextVibration") }
          .firstOrNull { it.trim().startsWith("playedEffect") }
          ?.substringAfter("=")
          ?.trim()
          ?.replace(Regex("\\s+"), " ")
          ?.take(MAX_EFFECT_LENGTH)
      }
    } catch (e: Throwable) {
      null
    }

  /** The binder wrapped in the hidden interface, which the vibrator service's methods take. */
  private fun vibrationListener(): Any {
    val binder = StateBinder()
    val type = Class.forName(VIBRATOR_LISTENER)
    return Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, method, _ ->
      if (method.name == "asBinder") binder else null
    }
  }

  private fun serviceBinder(name: String): IBinder? =
    Class.forName("android.os.ServiceManager")
      .getMethod("getService", String::class.java)
      .invoke(null, name) as? IBinder

  private fun service(name: String, stub: String): Any? {
    val binder = serviceBinder(name) ?: return null
    return Class.forName("$stub\$Stub")
      .getMethod("asInterface", IBinder::class.java)
      .invoke(null, binder)
  }

  /** Android 12 and later: each vibrator of the vibrator manager. */
  private fun registerWithManager(listener: Any): Boolean {
    val manager =
      try {
        service("vibrator_manager", "android.os.IVibratorManagerService")
      } catch (e: ClassNotFoundException) {
        null
      } ?: return false
    val ids = manager.javaClass.getMethod("getVibratorIds").invoke(manager) as IntArray
    val register =
      manager.javaClass.methods.firstOrNull {
        it.name == "registerVibratorStateListener" && it.parameterCount == 2
      } ?: return false
    return ids.map { register.invoke(manager, it, listener) as Boolean }.any { it }
  }

  /** Android 11: the single vibrator service. */
  private fun registerWithVibrator(listener: Any): Boolean {
    val vibrator =
      try {
        service("vibrator", "android.os.IVibratorService")
      } catch (e: ClassNotFoundException) {
        null
      } ?: return false
    val register =
      vibrator.javaClass.methods.firstOrNull {
        it.name == "registerVibratorStateListener" && it.parameterCount == 1
      } ?: return false
    return register.invoke(vibrator, listener) as Boolean
  }

  // Audio the device plays.

  private var capturePolicy: Any? = null
  private var captureThread: Thread? = null

  /**
   * Records what every app plays, other than [excludeUid], with an audio policy that loops the
   * audio back while it still plays, as AudioPlaybackCapture does, but for every usage.
   */
  @Synchronized
  fun captureAudio(excludeUid: Int): ParcelFileDescriptor? {
    stopAudioCapture()
    val context = context() ?: return null
    var policy: Any? = null
    var record: AudioRecord? = null
    var pipe: Array<ParcelFileDescriptor>? = null
    return try {
      val rules = Class.forName("android.media.audiopolicy.AudioMixingRule\$Builder")
      val builder = rules.getConstructor().newInstance()
      val addRule =
        rules.getMethod("addRule", AudioAttributes::class.java, Int::class.javaPrimitiveType)
      for (usage in CAPTURED_USAGES) {
        addRule.invoke(builder, AudioAttributes.Builder().setUsage(usage).build(), RULE_MATCH_USAGE)
      }
      if (excludeUid >= 0) {
        // An exclusion goes through excludeMixRule: addMixRule refuses exclusion values.
        rules
          .getMethod("excludeMixRule", Int::class.javaPrimitiveType, Any::class.java)
          .invoke(builder, RULE_MATCH_UID, excludeUid)
      }
      // No privileged capture: Android limits it to 16 kHz. Apps that refuse capture, and call
      // audio, are left out.
      val rule = rules.getMethod("build").invoke(builder)
      val format =
        AudioFormat.Builder()
          .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
          .setSampleRate(SAMPLE_RATE)
          .setChannelMask(AudioFormat.CHANNEL_IN_STEREO)
          .build()
      val mix = mix(rule, format, ROUTE_FLAG_LOOP_BACK_RENDER)
      val registered = register(context, mix) ?: return null
      policy = registered
      val recorder =
        recordSink(context, mix, format)
          ?: registered.javaClass
            .getMethod("createAudioRecordSink", mix.javaClass)
            .invoke(registered, mix) as AudioRecord
      record = recorder
      recorder.startRecording()
      Log.i(TAG, "Recording what other apps play, state ${recorder.recordingState}")
      val (read, write) = ParcelFileDescriptor.createPipe().also { pipe = it }
      val thread =
        Thread(
          {
            val out = ParcelFileDescriptor.AutoCloseOutputStream(write)
            val buffer = ByteArray(SAMPLE_RATE / 100 * 4)
            try {
              while (!Thread.currentThread().isInterrupted) {
                val count = recorder.read(buffer, 0, buffer.size)
                if (count < 0) break
                if (count > 0) out.write(buffer, 0, count)
              }
            } catch (e: IOException) {
              // SandFly closed the pipe.
            } finally {
              recorder.release()
              try {
                out.close()
              } catch (e: IOException) {}
              unregisterIfCurrent(registered)
            }
          },
          "RemoteAudioCapture",
        )
      thread.start()
      // Set once the thread runs: its end waits for this lock and then unregisters the policy.
      capturePolicy = registered
      captureThread = thread
      read
    } catch (e: Throwable) {
      Log.w(TAG, "Audio capture failed", cause(e))
      // A failed step leaves no recorder, pipe or policy behind.
      record?.release()
      pipe?.forEach { closeQuietly(it) }
      policy?.let { unregister(it) }
      null
    }
  }

  /** Touch mode ended on SandFly's side, which stops the recording: the touch screen goes too. */
  @Synchronized
  fun stopAudioCapture() {
    touchscreen?.close()
    touchscreen = null
    touchscreenFailed = false
    captureThread?.interrupt()
    captureThread = null
    capturePolicy?.let { unregister(it) }
    capturePolicy = null
  }

  @Synchronized
  private fun unregisterIfCurrent(policy: Any) {
    if (capturePolicy === policy) {
      unregister(policy)
      capturePolicy = null
    }
  }

  // The other device's microphone.

  private var micPolicy: Any? = null
  private var micThread: Thread? = null

  /**
   * Feeds the recordings of every app from [pcm], with an audio policy that loops a track of this
   * process into the recordings that ask for the microphone.
   */
  @Synchronized
  fun injectMicrophone(pcm: ParcelFileDescriptor?): String? {
    micThread?.interrupt()
    micThread = null
    micPolicy?.let { unregister(it) }
    micPolicy = null
    if (pcm == null) return null
    val context = context() ?: return "No context".also { pcm.close() }
    var policy: Any? = null
    var track: AudioTrack? = null
    return try {
      val rules = Class.forName("android.media.audiopolicy.AudioMixingRule\$Builder")
      val builder = rules.getConstructor().newInstance()
      val addRule =
        rules.getMethod("addRule", AudioAttributes::class.java, Int::class.javaPrimitiveType)
      val setPreset =
        AudioAttributes.Builder::class.java.getMethod(
          "setCapturePreset",
          Int::class.javaPrimitiveType,
        )
      for (preset in INJECTED_PRESETS) {
        val attributes = AudioAttributes.Builder().also { setPreset.invoke(it, preset) }.build()
        addRule.invoke(builder, attributes, RULE_MATCH_CAPTURE_PRESET)
      }
      val rule = rules.getMethod("build").invoke(builder)
      val format =
        AudioFormat.Builder()
          .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
          .setSampleRate(SAMPLE_RATE)
          .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
          .build()
      val mix = mix(rule, format, ROUTE_FLAG_LOOP_BACK)
      val registered =
        register(context, mix) ?: return "Audio policy refused".also { pcm.close() }
      // From here on, a failure unregisters the policy: while it is registered, every app's
      // microphone recordings get this track instead of the microphone.
      policy = registered
      val source =
        trackSource(context, mix)
          ?: registered.javaClass
            .getMethod("createAudioTrackSource", mix.javaClass)
            .invoke(registered, mix) as AudioTrack
      track = source
      source.play()
      val thread =
        Thread(
          {
            val input = ParcelFileDescriptor.AutoCloseInputStream(pcm)
            val buffer = ByteArray(SAMPLE_RATE / 100 * 2)
            try {
              while (!Thread.currentThread().isInterrupted) {
                val count = input.read(buffer)
                if (count < 0) break
                if (count > 0) source.write(buffer, 0, count)
              }
            } catch (e: IOException) {
              // SandFly closed the pipe.
            } finally {
              source.release()
              try {
                input.close()
              } catch (e: IOException) {}
              synchronized(this) {
                if (micPolicy === registered) {
                  unregister(registered)
                  micPolicy = null
                }
              }
            }
          },
          "RemoteMicrophone",
        )
      thread.start()
      // Set once the thread runs: its end waits for this lock and then unregisters the policy.
      micPolicy = registered
      micThread = thread
      null
    } catch (e: Throwable) {
      Log.w(TAG, "Microphone injection failed", cause(e))
      track?.release()
      policy?.let { unregister(it) }
      closeQuietly(pcm)
      cause(e).toString()
    }
  }

  /**
   * The recorder of [mix], made as AudioPolicy.createAudioRecordSink makes it, but attributed to
   * [context]: the policy's own names this process's package, which Android refuses for the shell's
   * user ID. Android 12 and later; null before.
   */
  // The shell user holds RECORD_AUDIO and CAPTURE_AUDIO_OUTPUT.
  @android.annotation.SuppressLint("MissingPermission")
  private fun recordSink(context: Context, mix: Any, format: AudioFormat): AudioRecord? {
    if (android.os.Build.VERSION.SDK_INT < 31) return null
    val attributes = AudioAttributes.Builder()
    AudioAttributes.Builder::class
      .java
      .getMethod("setInternalCapturePreset", Int::class.javaPrimitiveType)
      .invoke(attributes, SOURCE_REMOTE_SUBMIX)
    val addTag = AudioAttributes.Builder::class.java.getMethod("addTag", String::class.java)
    addTag.invoke(attributes, "addr=" + mix.javaClass.getMethod("getRegistration").invoke(mix))
    addTag.invoke(attributes, "fixedVolume")
    val builder = AudioRecord.Builder()
    AudioRecord.Builder::class
      .java
      .getMethod("setAudioAttributes", AudioAttributes::class.java)
      .invoke(builder, attributes.build())
    return builder
      .setAudioFormat(format)
      .setContext(context)
      .setBufferSizeInBytes(SAMPLE_RATE * 4 / 10)
      .build()
  }

  /** The track that feeds [mix]'s recordings, attributed to [context], as [recordSink]. */
  private fun trackSource(context: Context, mix: Any): AudioTrack? {
    if (android.os.Build.VERSION.SDK_INT < 31) return null
    val attributes = AudioAttributes.Builder()
    AudioAttributes.Builder::class
      .java
      .getMethod("setUsage", Int::class.javaPrimitiveType)
      .invoke(attributes, USAGE_VIRTUAL_SOURCE)
    AudioAttributes.Builder::class.java.getMethod("addTag", String::class.java)
      .invoke(attributes, "addr=" + mix.javaClass.getMethod("getRegistration").invoke(mix))
    val format =
      AudioFormat.Builder()
        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
        .setSampleRate(SAMPLE_RATE)
        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
        .build()
    val builder =
      AudioTrack.Builder()
        .setAudioAttributes(attributes.build())
        .setAudioFormat(format)
        .setBufferSizeInBytes(SAMPLE_RATE / 5)
    try {
      AudioTrack.Builder::class
        .java
        .getMethod("setContext", Context::class.java)
        .invoke(builder, context)
    } catch (e: NoSuchMethodException) {
      // Before Android 14 the track takes the context's attribution another way.
    }
    return builder.build()
  }

  private fun mix(rule: Any, format: AudioFormat, routeFlags: Int): Any {
    val mixes = Class.forName("android.media.audiopolicy.AudioMix\$Builder")
    val builder = mixes.getConstructor(rule.javaClass).newInstance(rule)
    mixes.getMethod("setFormat", AudioFormat::class.java).invoke(builder, format)
    mixes.getMethod("setRouteFlags", Int::class.javaPrimitiveType).invoke(builder, routeFlags)
    return mixes.getMethod("build").invoke(builder)!!
  }

  /** Registers a policy with [mix], or returns null when Android refuses it. */
  private fun register(context: Context, mix: Any): Any? {
    val policies = Class.forName("android.media.audiopolicy.AudioPolicy\$Builder")
    val builder = policies.getConstructor(Context::class.java).newInstance(context)
    policies.getMethod("addMix", mix.javaClass).invoke(builder, mix)
    val policy = policies.getMethod("build").invoke(builder)!!
    val audioManager = audioManager(context)
    val result =
      AudioManager::class
        .java
        .getMethod("registerAudioPolicy", policy.javaClass)
        .invoke(audioManager, policy) as Int
    if (result != 0) {
      Log.w(TAG, "Audio policy not registered: $result")
      return null
    }
    return policy
  }

  /** An AudioManager of [context], which names the shell's package, rather than SandFly's. */
  private fun audioManager(context: Context): AudioManager =
    try {
      AudioManager::class.java.getDeclaredConstructor(Context::class.java).newInstance(context)
    } catch (e: ReflectiveOperationException) {
      context.getSystemService(AudioManager::class.java)
    }

  private fun unregister(policy: Any) {
    try {
      val audioManager = audioManager(context() ?: return)
      AudioManager::class
        .java
        .getMethod("unregisterAudioPolicy", policy.javaClass)
        .invoke(audioManager, policy)
    } catch (e: Throwable) {
      Log.w(TAG, "Audio policy not unregistered: $e")
    }
  }

  /** The exception a reflective call threw, rather than its wrapper. */
  private fun cause(e: Throwable): Throwable =
    (e as? java.lang.reflect.InvocationTargetException)?.targetException ?: e

  private fun closeQuietly(descriptor: ParcelFileDescriptor) {
    try {
      descriptor.close()
    } catch (e: IOException) {}
  }

  // Touches.

  private var touchscreen: VirtualTouchscreen? = null
  private var touchscreenFailed = false

  /**
   * Plays a touch from the other phone on a touch screen of its own, so that the screen reader's
   * touch exploration sees it. Returns false when there is no such touch screen, for the caller to
   * inject the event instead.
   */
  private var touchLogged = false

  @Synchronized
  fun touch(event: android.view.MotionEvent): Boolean {
    if (!touchLogged) {
      touchLogged = true
      Log.i(TAG, "First touch from the other phone, action ${event.actionMasked}")
    }
    if (touchscreenFailed) return false
    if (touchscreen?.idle == true) {
      touchscreen?.close()
      touchscreen = null
    }
    val screen = touchscreen ?: VirtualTouchscreen.create(context()).also { touchscreen = it }
    if (screen == null) {
      // No touch screen at all: injection from now on, for whole touches.
      touchscreenFailed = true
      return false
    }
    return try {
      screen.send(event)
      true
    } catch (e: IOException) {
      Log.w(TAG, "Touch screen failed, making it again: $e")
      screen.close()
      // Once the touch screen has worked, touches stay on one: an injected event here would start
      // or end a touch on another device, which leaves a finger down.
      val again = VirtualTouchscreen.create(context())
      touchscreen = again
      try {
        again?.send(event)
      } catch (e2: IOException) {
        Log.w(TAG, "Touch screen failed again: $e2")
      }
      true
    }
  }

  fun release() {
    synchronized(this) {
      touchscreen?.close()
      touchscreen = null
    }
    watchVibrations(null)
    stopAudioCapture()
    injectMicrophone(null)
  }

  private companion object {
    const val TAG = "RemoteShell"
    const val VIBRATOR_LISTENER = "android.os.IVibratorStateListener"
    const val MAX_EFFECT_LENGTH = 2000
    const val SAMPLE_RATE = 48_000
    // AudioMixingRule and AudioMix constants, which are system APIs.
    const val RULE_MATCH_USAGE = 1
    const val RULE_MATCH_CAPTURE_PRESET = 2
    const val RULE_MATCH_UID = 4
    const val SOURCE_REMOTE_SUBMIX = 8
    const val USAGE_VIRTUAL_SOURCE = 15
    const val ROUTE_FLAG_LOOP_BACK = 2
    const val ROUTE_FLAG_LOOP_BACK_RENDER = 3
    val CAPTURED_USAGES =
      intArrayOf(
        AudioAttributes.USAGE_UNKNOWN,
        AudioAttributes.USAGE_MEDIA,
        AudioAttributes.USAGE_GAME,
        AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY,
        AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE,
        AudioAttributes.USAGE_ASSISTANCE_SONIFICATION,
        AudioAttributes.USAGE_ASSISTANT,
        AudioAttributes.USAGE_NOTIFICATION,
        AudioAttributes.USAGE_NOTIFICATION_RINGTONE,
        AudioAttributes.USAGE_NOTIFICATION_EVENT,
        AudioAttributes.USAGE_ALARM,
        AudioAttributes.USAGE_VOICE_COMMUNICATION,
      )
    // MediaRecorder.AudioSource: DEFAULT, MIC, CAMCORDER, VOICE_RECOGNITION, VOICE_COMMUNICATION,
    // UNPROCESSED, VOICE_PERFORMANCE.
    val INJECTED_PRESETS = intArrayOf(0, 1, 5, 6, 7, 9, 10)
  }
}
