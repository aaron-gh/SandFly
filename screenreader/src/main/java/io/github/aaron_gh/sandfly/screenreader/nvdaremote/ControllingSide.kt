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

package io.github.aaron_gh.sandfly.screenreader.nvdaremote

import android.content.Context
import android.view.KeyEvent
import androidx.annotation.MainThread
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.gesture.GestureShortcutMapping
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.WindowsKeys.WinKey
import io.github.aaron_gh.sandfly.screenreader.sandflyai.ProHooks
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.SpeechController

/**
 * This phone controlling NVDA on a computer. While input goes to the computer, the keys of this
 * phone's keyboards go to NVDA as Windows keys, and the gestures and commands of [GESTURE_KEYS] as
 * the keys that do the same on the computer; other commands run on this phone. What NVDA speaks,
 * SandFly speaks, and NVDA's beeps play.
 *
 * The keyboard shortcuts of NVDA Remote's own commands stay on this phone, and so does the
 * SandFly key when one of them uses it. Keys of the phone itself, such as the volume keys, Back and
 * Home, always stay.
 *
 * With gesture keys on, gestures with a key in [GestureKeys] send that key instead, before their
 * commands are run.
 */
@MainThread
internal class ControllingSide(
  private val service: SandFlyService,
  private val send: (line: String, droppable: Boolean) -> Unit,
  private val say: (Int) -> Unit,
) : RemoteSide {
  private val tones = TonePlayer()
  private val ownCommands =
    setOf(
      service.getString(R.string.shortcut_value_nvda_remote_connect),
      service.getString(R.string.shortcut_value_nvda_remote_switch),
      service.getString(R.string.shortcut_value_nvda_remote_gesture_keys),
      service.getString(R.string.shortcut_value_nvda_remote_connect_link),
    )
  private val gestureKeys = gestureKeys(service)

  /** Keys sent down to the computer, by Android key code, so that their ups follow. */
  private val down = LinkedHashMap<Int, WinKey>()

  /** Whether keys and gestures go to the computer. */
  var toComputer = true
    private set

  /**
   * Whether gestures with a key in NVDA Remote > Gesture keys send it to the computer, while input
   * goes there.
   */
  var gestureKeysOn = false
    private set

  private val keyHook: (KeyEvent) -> Boolean = { onKey(it) }
  private val commandHook: (String) -> Boolean = { onCommand(it) }

  override val hooks: List<Any> = listOf(keyHook, commandHook)

  override fun attach() {
    ProHooks.keyInterceptor = keyHook
    ProHooks.commandInterceptor = commandHook
  }

  override fun onMessage(message: NvdaProtocol.Message) {
    when (message) {
      is NvdaProtocol.Message.Speak -> speak(message)
      is NvdaProtocol.Message.Cancel -> service.speechController.interrupt(false)
      is NvdaProtocol.Message.PauseSpeech -> if (message.paused) service.speechController.interrupt(false)
      is NvdaProtocol.Message.Tone -> tones.play(message.hz, message.lengthMs, message.left, message.right)
      else -> {}
    }
  }

  override fun release() {
    if (gestureKeysOn) {
      gestureKeysOn = false
      applyGestureKeys()
    }
    releaseKeys()
    tones.release()
    if (ProHooks.keyInterceptor === keyHook) ProHooks.keyInterceptor = null
    if (ProHooks.commandInterceptor === commandHook) ProHooks.commandInterceptor = null
  }

  /** The command Switch NVDA Remote input between phone and computer. */
  fun switchInput() {
    toComputer = !toComputer
    if (!toComputer) releaseKeys()
    applyGestureKeys()
    say(if (toComputer) R.string.nvda_remote_input_computer else R.string.nvda_remote_input_phone)
  }

  /**
   * The command Turn NVDA Remote gesture keys on or off. Turning them on sends input to the
   * computer. They stay off while no gesture runs one of NVDA Remote's commands, the gestures that
   * keep running them on the phone, so that they can be turned off again.
   */
  fun toggleGestureKeys() {
    if (!gestureKeysOn && !hasOwnCommandGesture()) {
      say(R.string.nvda_remote_gesture_keys_no_gesture)
      return
    }
    gestureKeysOn = !gestureKeysOn
    if (gestureKeysOn) toComputer = true
    applyGestureKeys()
    say(if (gestureKeysOn) R.string.nvda_remote_gesture_keys_on else R.string.nvda_remote_gesture_keys_off)
  }

  /** Whether a gesture of the gesture set in use runs one of NVDA Remote's commands. */
  private fun hasOwnCommandGesture(): Boolean {
    val mapping = service.gestureShortcutMapping ?: return false
    return ownCommands.any { mapping.getGestureFromActionKey(it) != null }
  }

  /** Starts or stops sending the keys of gestures, as gesture keys and input have it now. */
  private fun applyGestureKeys() {
    if (gestureKeysOn && toComputer) {
      GestureKeys.start(
        this,
        GestureKeys.read(service, SharedPreferencesUtils.getSharedPreferences(service)),
        ownCommands,
        GestureShortcutMapping.twoFingerSwipeKeys(service),
      ) { keys ->
        pressKeys(keys)
      }
    } else {
      GestureKeys.stop(this)
    }
    service.updateTwoFingerSwipesTaken()
  }

  private fun speak(message: NvdaProtocol.Message.Speak) {
    val text = SpeechSequence.toSpeech(message.runs)
    if (text.isEmpty()) return
    // NVDA's "now" speaks at once; "next" and normal speech queue after what is speaking.
    val queueMode =
      if (message.priority == NvdaProtocol.PRIORITY_NOW) {
        SpeechController.QUEUE_MODE_INTERRUPT
      } else {
        SpeechController.QUEUE_MODE_QUEUE
      }
    service.speechController.speak(
      text,
      EVENT_ID_UNTRACKED,
      SpeechController.SpeakOptions.create()
        .setQueueMode(queueMode)
        .setFlags(FeedbackItem.FLAG_FORCE_FEEDBACK_ALL),
    )
  }

  /** Takes a key of this phone's keyboards for the computer. Returns whether it was taken. */
  private fun onKey(event: KeyEvent): Boolean {
    val keyCode = event.keyCode
    when (event.action) {
      KeyEvent.ACTION_DOWN -> {
        if (event.repeatCount > 0) {
          // A repeat of a key whose down was taken: Windows repeats the down too.
          down[keyCode]?.let { sendKey(it, pressed = true) }
          return true
        }
        if (!toComputer || keepsOnPhone(event) || down.size >= RemoteKeyState.MAX_HELD) return false
        val key = WindowsKeys.fromAndroid(keyCode, event.metaState) ?: return false
        down[keyCode] = key
        sendKey(key, pressed = true)
        return true
      }
      KeyEvent.ACTION_UP -> {
        down.remove(keyCode)?.let { sendKey(it, pressed = false) }
        return true
      }
      else -> return false
    }
  }

  /** NVDA Remote's own keyboard shortcuts, and the SandFly key when one of them uses it. */
  private fun keepsOnPhone(event: KeyEvent): Boolean {
    val keys = service.keyComboManager ?: return false
    if (ownCommands.any { keys.isShortcutOf(event, it) }) return true
    val sandFlyKey = keys.sandFlyKey
    return sandFlyKey != null &&
      sandFlyKey.isKey(event) &&
      ownCommands.any { keys.hasShortcutWithSandFlyKey(it) }
  }

  /** Sends the keys of a gesture or command to the computer. Returns whether it was sent. */
  private fun onCommand(value: String): Boolean {
    if (!toComputer || value in ownCommands || ProHooks.isAutomatedCommand()) return false
    val keys = gestureKeys[value] ?: return false
    pressKeys(keys)
    return true
  }

  /** Presses [keys] on the computer together, in order, and releases them in reverse. */
  private fun pressKeys(keys: List<WinKey>) {
    for (key in keys) sendKey(key, pressed = true)
    for (key in keys.asReversed()) sendKey(key, pressed = false)
  }

  private fun releaseKeys() {
    // Other keys before modifiers, so that no shortcut is left half pressed.
    val order = down.entries.sortedBy { if (KeyEvent.isModifierKey(it.key)) 1 else 0 }
    for ((_, key) in order) sendKey(key, pressed = false)
    down.clear()
  }

  private fun sendKey(key: WinKey, pressed: Boolean) {
    // Key messages aren't dropped: a lost key up would leave the key held on the computer.
    send(NvdaProtocol.key(key.vk, key.scan, key.extended, pressed), false)
  }

  companion object {
    /** The keys sent for SandFly commands, modifiers first, by command value. */
    fun gestureKeys(context: Context): Map<String, List<WinKey>> {
      fun key(keyCode: Int) = WindowsKeys.fromAndroid(keyCode, 0)!!
      val shift = key(KeyEvent.KEYCODE_SHIFT_LEFT)
      val ctrl = key(KeyEvent.KEYCODE_CTRL_LEFT)
      return mapOf(
        R.string.shortcut_value_next to listOf(key(KeyEvent.KEYCODE_DPAD_DOWN)),
        R.string.shortcut_value_previous to listOf(key(KeyEvent.KEYCODE_DPAD_UP)),
        R.string.shortcut_value_next_by_navigation_setting to listOf(key(KeyEvent.KEYCODE_DPAD_RIGHT)),
        R.string.shortcut_value_previous_by_navigation_setting to listOf(key(KeyEvent.KEYCODE_DPAD_LEFT)),
        R.string.shortcut_value_next_container to listOf(key(KeyEvent.KEYCODE_TAB)),
        R.string.shortcut_value_prev_container to listOf(shift, key(KeyEvent.KEYCODE_TAB)),
        R.string.shortcut_value_perform_click_action to listOf(key(KeyEvent.KEYCODE_ENTER)),
        R.string.shortcut_value_perform_long_click_action to listOf(key(KeyEvent.KEYCODE_MENU)),
        R.string.shortcut_value_back to listOf(key(KeyEvent.KEYCODE_ESCAPE)),
        R.string.shortcut_value_home to listOf(key(KeyEvent.KEYCODE_META_LEFT)),
        R.string.shortcut_value_scroll_forward to listOf(key(KeyEvent.KEYCODE_PAGE_DOWN)),
        R.string.shortcut_value_scroll_back to listOf(key(KeyEvent.KEYCODE_PAGE_UP)),
        R.string.shortcut_value_first_in_screen to listOf(ctrl, key(KeyEvent.KEYCODE_MOVE_HOME)),
        R.string.shortcut_value_last_in_screen to listOf(ctrl, key(KeyEvent.KEYCODE_MOVE_END)),
        R.string.shortcut_value_pause_or_resume_feedback to listOf(ctrl),
      )
        .mapKeys { context.getString(it.key) }
    }
  }
}
