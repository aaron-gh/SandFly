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

package io.github.aaron_gh.sandfly.screenreader.eventprocessor

import android.content.Context
import android.content.SharedPreferences
import android.hardware.display.DisplayManager
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.util.Log
import android.view.Display
import android.view.KeyEvent
import android.view.ViewConfiguration
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.report.VolumeKeyLog
import io.github.aaron_gh.sandfly.screenreader.shizuku.ScreenOffVolumeKeys
import io.github.aaron_gh.sandfly.utils.monitor.OwnPlayback
import io.github.aaron_gh.sandfly.utils.monitor.ScreenMonitor
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech

/**
 * Volume keys > Volume up/down press, double press, triple press and long press: runs their
 * commands, and changes the volume itself for presses that are kept from Android but run no
 * command. The single press commands apply only with SandFly handles every volume key press. Also
 * runs the commands of Volume up/down long press while touching the screen, and of Volume up and
 * down together. While the device is locked, the presses with a command in When the screen is
 * locked run that one instead, Volume up and down together too.
 */
class VolumeKeyCommands(
  private val context: Context,
  perform: (String) -> Unit,
  /** Runs when a kept press changes the volume. */
  private val onVolumeAdjusted: () -> Unit,
  /** The stream to suggest to Android for a kept press. */
  private val suggestedStream: () -> Int,
  /** What the kept presses that run no command do instead of changing the volume, if anything. */
  private val volumeChangeReplacement: VolumeChangeReplacement? = null,
  /** Whether a phone call is going on, not only ringing. */
  private val phoneCall: () -> Boolean = { false },
  /**
   * Changes the speech volume for a kept press that changes it in place of another volume. Returns
   * false for other presses.
   */
  private val changeSpeechVolume: (Int) -> Boolean = { false },
  /** Whether a finger is on the screen, for the long presses while touching the screen. */
  private val touching: () -> Boolean = { false },
  /**
   * Changes the volume as a press of the key with a finger on the screen does, for a press kept for
   * its long press while touching the screen that ended sooner.
   */
  private val shortPressWhileTouching: (Int) -> Unit = {},
  /** Runs after a long press while touching the screen ran its command. */
  private val onCommandWhileTouching: () -> Unit = {},
) {
  /**
   * Something that the presses of a volume key with a command do in place of changing the volume
   * when they run no command, such as moving the cursor in a text field.
   */
  interface VolumeChangeReplacement {
    /** Whether the presses of [keyCode] being counted do something else instead. */
    fun replaces(keyCode: Int): Boolean

    /** Does it once for a press of [keyCode], or a repeat while the key is held. */
    fun replace(keyCode: Int)
  }

  private val audioManager = context.getSystemService(AudioManager::class.java)
  private val volume = VolumeKeyVolume(context)
  private val powerManager = context.getSystemService(PowerManager::class.java)
  private val handler = Handler(Looper.getMainLooper())
  private val screenOffKeys = ScreenOffVolumeKeys(context, perform)

  /** Volume keys > Volume up/down long press while touching the screen. */
  private val touchLongPresses =
    VolumeKeyLongPressWhileTouching(
      object : VolumeKeyPresses.Timer {
        private var task: Runnable? = null

        override fun schedule(delayMs: Long, task: Runnable) {
          cancel()
          this.task = task
          handler.postDelayed(task, delayMs)
        }

        override fun cancel() {
          task?.let { handler.removeCallbacks(it) }
          task = null
        }
      },
      object : VolumeKeyLongPressWhileTouching.Callbacks {
        override fun touching(): Boolean = this@VolumeKeyCommands.touching()

        override fun perform(command: String) {
          VolumeKeyLog.note("Volume key long press while touching command: $command")
          perform(command)
          onCommandWhileTouching()
        }

        override fun shortPress(keyCode: Int) = shortPressWhileTouching(keyCode)
      },
    )

  /** Volume keys > Volume up and down together. */
  private val together =
    VolumeKeysTogether(
      object : VolumeKeysTogether.Callbacks {
        override fun perform(command: String) {
          VolumeKeyLog.note("Volume up and down together command: $command")
          perform(command)
        }
      }
    )

  /** Volume keys > SandFly handles every volume key press. */
  private var takesAllPresses = false

  /** Volume keys > Hide volume panel. */
  private var hidesVolumePanel = false

  /** Volume keys > Volume key commands during calls. */
  private var commandsDuringCalls = false

  /** Whether the presses being counted started during a call, so they change the call volume. */
  private var callPresses = false

  private val presses =
    VolumeKeyPresses(
      object : VolumeKeyPresses.Timer {
        private var task: Runnable? = null

        override fun schedule(delayMs: Long, task: Runnable) {
          cancel()
          this.task = task
          handler.postDelayed(task, delayMs)
        }

        override fun cancel() {
          task?.let { handler.removeCallbacks(it) }
          task = null
        }
      },
      object : VolumeKeyPresses.Callbacks {
        override fun perform(command: String) {
          VolumeKeyLog.note("Volume key press command: $command")
          perform(command)
        }

        override fun adjustVolume(keyCode: Int, repeated: Boolean) {
          if (callPresses) {
            // As Android changes it during a call, whatever Hide volume panel and the cursor do.
            volume.adjust(keyCode, repeated, AudioManager.STREAM_VOICE_CALL, showUi = true)
            onVolumeAdjusted()
            return
          }
          val replacement = volumeChangeReplacement
          if (replacement != null && replacement.replaces(keyCode)) {
            replacement.replace(keyCode)
            return
          }
          if (changeSpeechVolume(keyCode)) {
            return
          }
          volume.adjust(keyCode, repeated, suggestedStream(), showUi = !hidesVolumePanel)
          onVolumeAdjusted()
        }

        override fun passed(keyCode: Int, reason: String) = logOff(keyCode, reason)
      },
    )

  /** Reads the commands of the presses, and what the other presses do, from [prefs]. */
  fun reload(prefs: SharedPreferences) {
    takesAllPresses =
      prefs.getBoolean(
        context.getString(R.string.pref_volume_keys_take_all_key),
        context.resources.getBoolean(R.bool.pref_volume_keys_take_all_default),
      )
    hidesVolumePanel =
      prefs.getBoolean(
        context.getString(R.string.pref_volume_keys_hide_panel_key),
        context.resources.getBoolean(R.bool.pref_volume_keys_hide_panel_default),
      )
    commandsDuringCalls =
      prefs.getBoolean(
        context.getString(R.string.pref_volume_keys_during_calls_key),
        context.resources.getBoolean(R.bool.pref_volume_keys_during_calls_default),
      )
    val unassigned = context.getString(R.string.shortcut_value_unassigned)
    fun command(keyRes: Int): String? =
      prefs.getString(context.getString(keyRes), unassigned)?.takeIf {
        it.isNotEmpty() && it != unassigned
      }
    val systemLongPress = ViewConfiguration.getLongPressTimeout().toLong()
    val up = VolumeKeyPresses.KeyCommands(
      double = command(R.string.pref_volume_up_double_press_key),
      triple = command(R.string.pref_volume_up_triple_press_key),
      long = command(R.string.pref_volume_up_long_press_key),
      single = if (takesAllPresses) command(R.string.pref_volume_up_press_key) else null,
    )
    val down = VolumeKeyPresses.KeyCommands(
      double = command(R.string.pref_volume_down_double_press_key),
      triple = command(R.string.pref_volume_down_triple_press_key),
      long = command(R.string.pref_volume_down_long_press_key),
      single = if (takesAllPresses) command(R.string.pref_volume_down_press_key) else null,
    )
    // Volume keys > When the screen is locked: presses without a command there use the ones above.
    val lockedUpOwn = VolumeKeyPresses.KeyCommands(
      double = command(R.string.pref_volume_up_double_press_locked_key),
      triple = command(R.string.pref_volume_up_triple_press_locked_key),
      long = command(R.string.pref_volume_up_long_press_locked_key),
      single = if (takesAllPresses) command(R.string.pref_volume_up_press_locked_key) else null,
    )
    val lockedDownOwn = VolumeKeyPresses.KeyCommands(
      double = command(R.string.pref_volume_down_double_press_locked_key),
      triple = command(R.string.pref_volume_down_triple_press_locked_key),
      long = command(R.string.pref_volume_down_long_press_locked_key),
      single = if (takesAllPresses) command(R.string.pref_volume_down_press_locked_key) else null,
    )
    val lockedUp = lockedUpOwn.orElse(up)
    val lockedDown = lockedDownOwn.orElse(down)
    val timeouts = VolumeKeyPresses.Timeouts(
      multiPress = ViewConfiguration.getDoubleTapTimeout().toLong(),
      longPress =
        longPressDuration(
          prefs.getString(context.getString(R.string.pref_volume_key_long_press_duration_key), null),
          systemLongPress,
        ),
      repeat = ViewConfiguration.getKeyRepeatDelay().toLong(),
      repeatStart = systemLongPress,
    )
    presses.setCommands(up, down, timeouts, lockedUp, lockedDown)
    val upTouching = command(R.string.pref_volume_up_long_press_touching_key)
    val downTouching = command(R.string.pref_volume_down_long_press_touching_key)
    touchLongPresses.setCommands(upTouching, downTouching, timeouts.longPress)
    val bothKeys = command(R.string.pref_volume_up_down_together_key)
    val lockedBothKeysOwn = command(R.string.pref_volume_up_down_together_locked_key)
    together.setCommand(bothKeys, lockedBothKeysOwn ?: bothKeys)
    VolumeKeyLog.setCommands(
      describeCommands(
        up,
        down,
        upTouching,
        downTouching,
        bothKeys,
        lockedUpOwn,
        lockedDownOwn,
        lockedBothKeysOwn,
      )
    )
    // The device is locked whenever the display is off.
    screenOffKeys.configure(
      prefs.getBoolean(context.getString(R.string.pref_volume_keys_screen_off_key), false),
      lockedUp,
      lockedDown,
      timeouts,
      FailoverTextToSpeech.speechUsage(context),
    )
  }

  fun setScreenOffAllowed(allowed: Boolean) = screenOffKeys.setActive(allowed)

  fun refreshScreenOffKeys() = screenOffKeys.refresh()

  /**
   * Notes which volume keys are pressed. Called for every key event before anything else can
   * consume it, whether or not any press has a command.
   */
  fun onKeyEventSeen(event: KeyEvent) {
    if (!VolumeKeyPresses.isVolumeKey(event.keyCode)) {
      return
    }
    when (event.action) {
      KeyEvent.ACTION_DOWN -> {
        presses.onKeyState(event.keyCode, /* down= */ true)
        touchLongPresses.onKeyState(event.keyCode, /* down= */ true)
        if (event.repeatCount == 0) {
          together.onKeyState(event.keyCode, /* down= */ true, event.eventTime)
        }
      }
      KeyEvent.ACTION_UP -> {
        presses.onKeyState(event.keyCode, /* down= */ false)
        touchLongPresses.onKeyState(event.keyCode, /* down= */ false)
        together.onKeyState(event.keyCode, /* down= */ false, event.eventTime)
      }
    }
  }

  /**
   * Handles a volume key event for Volume up and down together, and returns whether it is kept from
   * Android and from everything after. Called before everything but touch lock, which takes both
   * keys first while touch is locked. When both keys are taken, the presses counted so far are
   * forgotten and [onTaken] runs. [offReason] says why the keys may not be taken now, or gives null
   * when they may; it is asked only when the second key goes down in time.
   */
  fun onKeysTogether(event: KeyEvent, offReason: () -> String?, onTaken: () -> Unit): Boolean {
    if (!VolumeKeyPresses.isVolumeKey(event.keyCode)) {
      return false
    }
    val keyCode = event.keyCode
    return when (event.action) {
      KeyEvent.ACTION_DOWN -> {
        val repeated = event.repeatCount > 0
        val kept =
          together.onKeyEvent(
            keyCode,
            true,
            repeated,
            event.eventTime,
            locked = { ScreenMonitor.isDeviceLocked(context) },
          ) {
            val reason = offReason()
            if (reason != null) {
              logOff(keyCode, "both keys: $reason")
            }
            reason == null
          }
        if (kept && !repeated) {
          VolumeKeyLog.note("Volume up and down together taken")
          cancel()
          onTaken()
        }
        kept
      }
      KeyEvent.ACTION_UP -> together.onKeyEvent(keyCode, false, false, event.eventTime) { false }
      else -> false
    }
  }

  /**
   * Handles a volume key event for Volume up/down long press while touching the screen, and
   * returns whether it is kept from the volume change of a finger on the screen and from Android.
   * The press of a key with such a command is kept while a finger is on the screen, outside calls
   * unless Volume key commands during calls is on. [offReason] says why volume keys may not be
   * taken now apart from the finger on the screen, or gives null when they may; it is given whether
   * presses during a phone call are allowed.
   */
  fun onKeyEventWhileTouching(event: KeyEvent, offReason: (Boolean) -> String?): Boolean {
    if (!touchLongPresses.isUsed || !VolumeKeyPresses.isVolumeKey(event.keyCode)) {
      return false
    }
    val keyCode = event.keyCode
    return when (event.action) {
      KeyEvent.ACTION_DOWN ->
        touchLongPresses.onKeyDown(keyCode, event.repeatCount > 0) {
          val reason =
            if (!commandsDuringCalls && (phoneCall() || isInCall())) "call"
            else offReason(commandsDuringCalls)
          if (reason != null) {
            logOff(keyCode, "while touching: $reason")
          }
          reason == null
        }
      KeyEvent.ACTION_UP -> touchLongPresses.onKeyUp(event.keyCode)
      else -> false
    }
  }

  /**
   * Handles a volume key event and returns whether it is kept from Android. [offReason] says why
   * presses may not be counted now, or gives null when they may, and is asked only when a volume
   * key with a command is pressed, or any volume key while one of the switches keeps every press.
   * It is given whether the press is counted during a call, with Volume key commands during calls
   * on, when a phone call doesn't stop the presses.
   */
  fun onKeyEvent(event: KeyEvent, offReason: (Boolean) -> String?): Boolean {
    if (
      (!presses.isUsed && !takesAllPresses && !hidesVolumePanel) ||
        !VolumeKeyPresses.isVolumeKey(event.keyCode)
    ) {
      return false
    }
    // Asked again when the key is held, after the event may have been recycled.
    val keyCode = event.keyCode
    return when (event.action) {
      KeyEvent.ACTION_DOWN -> {
        val repeated = event.repeatCount > 0
        // Repeats go where the press went, and a later press of the same key goes with the first.
        val call = commandsDuringCalls && !repeated && (phoneCall() || isInCall())
        val others =
          if (call) {
            VolumeKeyPresses.OtherPresses.CALL
          } else {
            otherPresses(
              takesAllPresses,
              hidesVolumePanel,
              powerManager?.isInteractive == true,
              volumeChangeReplacement?.replaces(keyCode) == true,
            )
          }
        if (!repeated) {
          // Set before the press, which may change the volume at once or end earlier presses.
          callPresses = call
        }
        // The first press of a series chooses the commands of When the screen is locked or not.
        val locked = !repeated && ScreenMonitor.isDeviceLocked(context)
        presses.onKeyDown(keyCode, repeated, others, locked) {
          val reason =
            offReason(call)
              ?: if (call) null else if (isInCall()) "app call audio playing" else assistantReason()
          if (reason != null) {
            logOff(keyCode, reason)
          }
          reason == null
        }
      }
      KeyEvent.ACTION_UP -> presses.onKeyUp(keyCode)
      else -> false
    }
  }

  /**
   * Logs at info level, which problem reports include, why a press of [keyCode] runs no command,
   * so that a report shows why the presses changed the volume instead.
   */
  private fun logOff(keyCode: Int, reason: String) {
    val text = "Volume key presses off for ${KeyEvent.keyCodeToString(keyCode)}: $reason"
    Log.i(TAG, text)
    VolumeKeyLog.note(text)
  }

  /**
   * The state of the presses, for problem reports: whether any press has a command, the presses
   * being counted and the volume keys down.
   */
  fun describeState(): String =
    (if (presses.isUsed) "" else "no press commands; ") +
      presses.describe() +
      (if (touchLongPresses.isUsed) "; " + touchLongPresses.describe() else "") +
      (if (together.isUsed) "; " + together.describe() else "")

  /** Whether any press of [keyCode] has a command, for the device locked or not as it is now. */
  fun hasAnyCommand(keyCode: Int): Boolean =
    presses.hasAnyCommand(keyCode, ScreenMonitor.isDeviceLocked(context))

  /**
   * Whether a single, double, triple or long press of [keyCode] has [command], for the device locked
   * or not as it is now.
   */
  fun hasCommand(keyCode: Int, command: String): Boolean =
    presses.hasCommand(keyCode, command, ScreenMonitor.isDeviceLocked(context))

  /** Forgets the presses so far, such as when another feature took the volume keys. */
  fun cancel() {
    presses.cancel()
    touchLongPresses.cancel()
  }

  /** Forgets the presses and the keys held, whose releases may not come with the screen off. */
  fun onScreenOff() {
    presses.onScreenOff()
    touchLongPresses.onScreenOff()
    together.forget()
  }

  /**
   * Why presses are left to Android while another app plays assistant audio, or null when none
   * does: only Android can change the assistant volume for a press, so a press kept for a long press
   * and then changing the volume itself would change nothing.
   */
  private fun assistantReason(): String? =
    if (volume.assistantPlaying()) "assistant audio playing" else null

  /**
   * Whether an app call is going on, which the volume keys are left to unless Volume key commands
   * during calls is on. Phone calls are left to them by the [canUse] of [onKeyEvent]. A call audio
   * mode that stays after a call, as on some phones, or that an app keeps with no call, doesn't
   * count.
   */
  private fun isInCall(): Boolean {
    val audioManager = audioManager ?: return false
    return VolumeKeyPresses.isAppCall(
      OwnPlayback.otherUsages(audioManager.activePlaybackConfigurations),
      FailoverTextToSpeech.speechUsage(context),
      audioManager.mode,
    )
  }

  companion object {
    private const val TAG = "VolumeKeyCommands"

    /** Shortest and longest stored long press times accepted, in milliseconds. */
    private const val MIN_LONG_PRESS_MS = 100L
    private const val MAX_LONG_PRESS_MS = 2000L

    /**
     * The long press time for the [stored] setting value, or [systemDefault] for the System default
     * value and for a value outside the accepted range.
     */
    @JvmStatic
    internal fun longPressDuration(stored: String?, systemDefault: Long): Long =
      stored?.toLongOrNull()?.takeIf { it in MIN_LONG_PRESS_MS..MAX_LONG_PRESS_MS } ?: systemDefault

    /**
     * The presses of [up] and [down] that have commands, the long presses while touching the
     * screen, [upTouching] and [downTouching], both keys together, [together], and the presses with
     * commands of their own while the screen is locked, [lockedUp], [lockedDown] and
     * [lockedTogether], with their command values, for problem reports, such as "up long press
     * READ_FROM_TOP", or null when none has one.
     */
    @JvmStatic
    internal fun describeCommands(
      up: VolumeKeyPresses.KeyCommands,
      down: VolumeKeyPresses.KeyCommands,
      upTouching: String?,
      downTouching: String?,
      together: String? = null,
      lockedUp: VolumeKeyPresses.KeyCommands = VolumeKeyPresses.KeyCommands.NONE,
      lockedDown: VolumeKeyPresses.KeyCommands = VolumeKeyPresses.KeyCommands.NONE,
      lockedTogether: String? = null,
    ): String? {
      fun pressesOf(key: String, commands: VolumeKeyPresses.KeyCommands, touching: String?) =
        listOf(
          "press" to commands.single,
          "double press" to commands.double,
          "triple press" to commands.triple,
          "long press" to commands.long,
          "long press while touching" to touching,
        ).mapNotNull { (press, command) -> command?.let { "$key $press $it" } }
      return (pressesOf("up", up, upTouching) +
          pressesOf("down", down, downTouching) +
          listOfNotNull(together?.let { "up and down together $it" }) +
          pressesOf("locked up", lockedUp, null) +
          pressesOf("locked down", lockedDown, null) +
          listOfNotNull(lockedTogether?.let { "locked up and down together $it" }))
        .joinToString(", ")
        .ifEmpty { null }
    }

    /**
     * Whether presses may be counted while the device is not interactive. Android passes the volume
     * keys to accessibility services in that state only while the lock screen shows on a display
     * that is not off, as with an always-on display.
     */
    @JvmStatic
    fun canCountWhileNotInteractive(context: Context): Boolean {
      if (!ScreenMonitor.isDeviceLocked(context)) {
        return false
      }
      val display =
        context.getSystemService(DisplayManager::class.java)?.getDisplay(Display.DEFAULT_DISPLAY)
      return display != null && display.state != Display.STATE_OFF
    }

    /**
     * What the presses with no command do: with the screen on, Volume keys > SandFly handles every
     * volume key press, [takesAll], keeps them and changes no volume, and Hide volume panel,
     * [hidesPanel], keeps them and changes the volume without Android's volume panel. When they are
     * [replaced], such as by cursor movement in a text field, they do that instead, whatever the
     * switches.
     */
    @JvmStatic
    internal fun otherPresses(
      takesAll: Boolean,
      hidesPanel: Boolean,
      interactive: Boolean,
      replaced: Boolean = false,
    ): VolumeKeyPresses.OtherPresses =
      when {
        !interactive -> VolumeKeyPresses.OtherPresses.ANDROID
        replaced -> VolumeKeyPresses.OtherPresses.VOLUME
        takesAll -> VolumeKeyPresses.OtherPresses.NOTHING
        hidesPanel -> VolumeKeyPresses.OtherPresses.VOLUME
        else -> VolumeKeyPresses.OtherPresses.ANDROID
      }
  }
}
