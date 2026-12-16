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

package io.github.aaron_gh.sandfly.screenreader.sandflyai

import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import androidx.annotation.MainThread

/**
 * Points where SandFly Pro's module takes over input: commands, keys and accessibility events.
 * Each is null, and does nothing, unless the module sets it.
 */
object ProHooks {
  /**
   * Gets every command before it runs, by its saved value; true when it was handled instead.
   * [isAutomatedCommand] tells the commands that scripts and macros run apart.
   */
  @JvmStatic
  @Volatile
  var commandInterceptor: ((String) -> Boolean)? = null
    set(value) {
      field = value
      hookWatcher?.invoke()
    }

  /**
   * Gets key events before SandFly; true when it was handled and goes no further. A key press
   * stays where its first down went: when the interceptor takes that down, it gets the repeats
   * and the up too, and their result is ignored; when it doesn't, it never sees the rest of that
   * press. Called on the main thread.
   */
  @JvmStatic
  @Volatile
  var keyInterceptor: ((KeyEvent) -> Boolean)? = null
    set(value) {
      field = value
      hookWatcher?.invoke()
    }

  /** Told about every accessibility event SandFly receives, on the main thread. */
  @JvmStatic
  @Volatile
  var eventListener: ((AccessibilityEvent) -> Unit)? = null
    set(value) {
      field = value
      hookWatcher?.invoke()
    }

  /**
   * True while gestures act on another screen than this phone's own, such as a remote-controlled
   * phone: double-tap and hold then runs its gesture's command, rather than Android's long press
   * and drag at the focus on this screen. Called on the touch thread.
   */
  @JvmStatic
  @Volatile
  var gesturesActElsewhere: (() -> Boolean)? = null
    set(value) {
      field = value
      hookWatcher?.invoke()
    }

  /**
   * Told when any hook above is set or cleared, on the thread that changed it, so that a remote
   * control feature using them can tell when another one took them over.
   */
  @JvmStatic @Volatile var hookWatcher: (() -> Unit)? = null

  @JvmStatic fun doGesturesActElsewhere(): Boolean = gesturesActElsewhere?.invoke() == true

  private val automated = ThreadLocal<Boolean>()

  /** Keys, by device and key code, whose press [keyInterceptor] took. */
  private val keysTaken = HashSet<Long>()

  /**
   * Whether the command [commandInterceptor] is given now is one that a script or macro runs,
   * rather than one from a gesture, key, braille display or menu.
   */
  @JvmStatic fun isAutomatedCommand(): Boolean = automated.get() == true

  @JvmStatic
  fun interceptCommand(value: String?): Boolean =
    !value.isNullOrEmpty() && commandInterceptor?.invoke(value) == true

  /** [interceptCommand] for a command that a script or macro runs. */
  @JvmStatic
  fun interceptAutomatedCommand(value: String?): Boolean {
    val interceptor = commandInterceptor
    if (value.isNullOrEmpty() || interceptor == null) return false
    val outer = automated.get()
    automated.set(true)
    try {
      return interceptor(value)
    } finally {
      automated.set(outer)
    }
  }

  /**
   * Gives [event] to [keyInterceptor], or to the interceptor that took the first down of its
   * press. Returns whether SandFly leaves it.
   */
  @JvmStatic
  @MainThread
  fun interceptKey(event: KeyEvent): Boolean {
    val key = keyOf(event)
    return when {
      event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0 -> {
        val taken = keyInterceptor?.invoke(event) == true
        if (taken) keysTaken.add(key) else keysTaken.remove(key)
        taken
      }
      event.action == KeyEvent.ACTION_DOWN || event.action == KeyEvent.ACTION_UP -> {
        val up = event.action == KeyEvent.ACTION_UP
        val taken = if (up) keysTaken.remove(key) else key in keysTaken
        // Taken even when the interceptor was removed since: SandFly didn't see the down.
        if (taken) keyInterceptor?.invoke(event)
        taken
      }
      else -> keyInterceptor?.invoke(event) == true
    }
  }

  /**
   * Something before [keyInterceptor], such as touch lock, took [event]. An up whose down the
   * interceptor took still goes to it, so that it isn't left waiting for that up.
   */
  @JvmStatic
  @MainThread
  fun onKeyTakenBefore(event: KeyEvent) {
    if (event.action == KeyEvent.ACTION_UP && keysTaken.remove(keyOf(event))) {
      keyInterceptor?.invoke(event)
    }
  }

  private fun keyOf(event: KeyEvent): Long =
    (event.deviceId.toLong() shl 32) or (event.keyCode.toLong() and 0xffffffffL)

  @JvmStatic
  fun onAccessibilityEvent(event: AccessibilityEvent) {
    eventListener?.invoke(event)
  }
}
