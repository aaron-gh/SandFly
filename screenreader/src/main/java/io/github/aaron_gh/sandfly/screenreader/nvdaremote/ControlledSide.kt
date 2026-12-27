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

import android.content.ClipData
import android.content.ClipboardManager
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import androidx.annotation.MainThread
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.sandflyai.ProHooks
import io.github.aaron_gh.sandfly.utils.output.OutputMirror
import io.github.aaron_gh.sandfly.utils.output.SpeechController

/**
 * This phone controlled by NVDA on a computer. Keys from NVDA go through SandFly's key handling,
 * as keys of a keyboard on this phone, and those SandFly doesn't take go to the focused input. What
 * SandFly speaks goes to NVDA, which speaks it.
 *
 * Keys run whatever the active keymap maps, exactly as a keyboard attached to this phone would;
 * NVDA Remote keeps no command policy of its own. Scripts don't get the keys.
 */
@MainThread
internal class ControlledSide(
  private val service: SandFlyService,
  private val send: (line: String, droppable: Boolean) -> Unit,
  private val say: (Int) -> Unit,
) : RemoteSide {
  private val keys = RemoteKeyState()
  private val input = RemoteKeyInput(service)

  private val mirror =
    object : OutputMirror.Listener {
      override fun onSpeech(text: CharSequence, queueMode: Int, flags: Int) {
        if (queueMode and SpeechController.QUEUE_MODE_BIT_INTERRUPT != 0) {
          send(NvdaProtocol.cancel(), true)
        }
        send(NvdaProtocol.speak(text.toString()), true)
      }

      override fun onSpeechInterrupted() {
        send(NvdaProtocol.cancel(), true)
      }
    }

  /** Claims the key hook for this session so another remote feature's takeover is noticed; takes no key. */
  private val keyWatcher: (KeyEvent) -> Boolean = { false }

  /** Claims the event hook for this session so another remote feature's takeover is noticed. */
  private val touchWatcher: (AccessibilityEvent) -> Unit = {}

  /**
   * Claims the command hook for this session so a takeover is noticed, but refuses nothing: NVDA
   * Remote runs whatever the active keymap maps, exactly as a keyboard on this phone would.
   */
  private val commandGuard: (String) -> Boolean = { false }

  override val hooks: List<Any> = listOf(mirror, keyWatcher, touchWatcher, commandGuard)

  override fun attach() {
    OutputMirror.listener = mirror
    ProHooks.keyInterceptor = keyWatcher
    ProHooks.eventListener = touchWatcher
    ProHooks.commandInterceptor = commandGuard
  }

  override fun onMessage(message: NvdaProtocol.Message) {
    when (message) {
      is NvdaProtocol.Message.Key -> onKey(message)
      is NvdaProtocol.Message.SetClipboardText -> setClipboard(message.text)
      else -> {}
    }
  }

  override fun release() {
    dispatch(keys.releaseAll().map { RemoteKeyState.Key(it, null) })
    input.reset()
    if (OutputMirror.listener === mirror) OutputMirror.listener = null
    if (ProHooks.keyInterceptor === keyWatcher) ProHooks.keyInterceptor = null
    if (ProHooks.eventListener === touchWatcher) ProHooks.eventListener = null
    if (ProHooks.commandInterceptor === commandGuard) ProHooks.commandInterceptor = null
  }

  private fun onKey(message: NvdaProtocol.Message.Key) {
    dispatch(keys.translate(message))
  }

  /** Gives each key to SandFly, and those it doesn't take to the focused input. */
  private fun dispatch(events: List<RemoteKeyState.Key>) {
    for (key in events) {
      val taken =
        try {
          RemoteInput.isDispatching = true
          service.onRemoteKeyEvent(key.event)
        } catch (e: RuntimeException) {
          LogUtils.e(TAG, "Key from NVDA failed: %s", e)
          true
        } finally {
          RemoteInput.isDispatching = false
        }
      if (!taken) input.deliver(key.event, key.typed)
    }
  }

  private fun setClipboard(text: String) {
    val clipboard = service.getSystemService(ClipboardManager::class.java) ?: return
    try {
      clipboard.setPrimaryClip(ClipData.newPlainText(service.getString(R.string.nvda_remote_title), text))
      say(R.string.nvda_remote_clipboard_set)
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Clipboard not set: %s", e)
    }
  }

  private companion object {
    const val TAG = "NvdaRemoteControlled"
  }
}

/** Whether SandFly is handling a key from NVDA Remote now, which scripts don't get. Main thread. */
object RemoteInput {
  @JvmStatic var isDispatching = false
    internal set
}
