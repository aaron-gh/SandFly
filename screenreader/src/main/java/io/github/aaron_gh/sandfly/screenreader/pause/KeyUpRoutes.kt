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

package io.github.aaron_gh.sandfly.screenreader.pause

import android.view.KeyEvent

/**
 * Sends the key-up of a key held while SandFly pauses or resumes where its key-down went. Keys held
 * when SandFly paused get their key-ups sent to the key combo manager, which saw their key-downs.
 * Keys held when SandFly resumed pass to the app, which saw theirs. The key that resumed SandFly has
 * its key-up kept.
 *
 * Pausing and resuming turn explore by touch off and on, which restarts Android's key event stream
 * to accessibility services, so the key-up of a key held then may never arrive. A new press of the
 * key drops the route that waited for it, so the route doesn't take the key-up of the new press.
 */
internal class KeyUpRoutes {

  /** Where a key event goes in place of the usual handling. */
  enum class Route {
    /** Kept from the app and from the rest of SandFly. */
    CONSUME,
    /** Passed to the app. */
    PASS,
    /** Sent to the key combo manager. */
    KEY_COMBOS,
  }

  private val heldKeys = mutableSetOf<Int>()
  private val keyUpsForKeyCombos = mutableSetOf<Int>()
  private val keyUpsToPass = mutableSetOf<Int>()
  private var keyUpToConsume = NO_KEY

  /**
   * Notes a key event and returns where it goes, or null when it is handled as usual. [paused] is
   * whether SandFly is paused now.
   */
  fun onKeyEvent(keyCode: Int, action: Int, repeatCount: Int, paused: Boolean): Route? {
    when (action) {
      KeyEvent.ACTION_DOWN -> {
        if (repeatCount == 0) {
          // A new press: the key-up of an earlier press of this key never arrived.
          forget(keyCode)
          heldKeys.add(keyCode)
        } else if (keyCode == keyUpToConsume) {
          return Route.CONSUME
        } else if (keyCode in keyUpsToPass) {
          return Route.PASS
        }
      }
      KeyEvent.ACTION_UP -> {
        heldKeys.remove(keyCode)
        if (keyCode == keyUpToConsume) {
          keyUpToConsume = NO_KEY
          return Route.CONSUME
        }
        if (keyUpsToPass.remove(keyCode)) {
          return Route.PASS
        }
        if (paused && keyUpsForKeyCombos.remove(keyCode)) {
          return Route.KEY_COMBOS
        }
      }
    }
    return null
  }

  /** SandFly paused: the key-ups of the keys held now go to the key combo manager. */
  fun onPaused() {
    keyUpsForKeyCombos.clear()
    keyUpsForKeyCombos.addAll(heldKeys)
    keyUpsToPass.clear()
  }

  /**
   * SandFly resumed: the key-up of [resumeKey], whose key-down was kept, is kept too, unless it is
   * [NO_KEY]. The key-ups of the other keys held now pass to the app.
   */
  fun onResumed(resumeKey: Int) {
    if (resumeKey != NO_KEY) {
      keyUpToConsume = resumeKey
    }
    keyUpsForKeyCombos.clear()
    keyUpsToPass.clear()
    keyUpsToPass.addAll(heldKeys)
    keyUpsToPass.remove(keyUpToConsume)
  }

  /** Keeps the key-up of [keyCode], whose key-down was kept. */
  fun consumeKeyUp(keyCode: Int) {
    keyUpToConsume = keyCode
  }

  /** Forgets that [keyCode] is held, and where its key-up goes, as when its key-up won't arrive. */
  fun forget(keyCode: Int) {
    heldKeys.remove(keyCode)
    keyUpsToPass.remove(keyCode)
    keyUpsForKeyCombos.remove(keyCode)
    if (keyUpToConsume == keyCode) keyUpToConsume = NO_KEY
  }

  companion object {
    /** Marks no key. Not KEYCODE_UNKNOWN, which keys that send only a scan code have. */
    const val NO_KEY = -1
  }
}
