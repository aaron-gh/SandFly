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

package io.github.aaron_gh.sandfly.screenreader.keyboardinput

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import io.github.aaron_gh.sandfly.keyboardinput.IKeyboardInput

/**
 * Takes keyboard input requests from apps that bind to it, for the app making each call, which
 * Android names. A request counts only while keyboard input isn't turned off for the app in
 * SandFly's settings.
 */
class KeyboardInputService : Service() {
  private val mainHandler = Handler(Looper.getMainLooper())

  private val binder =
    object : IKeyboardInput.Stub() {
      override fun requestAllKeys(client: IBinder?, background: Boolean) =
        setRequest(client, KeyRequest(KeyTarget.ALL, background))

      override fun requestKeys(client: IBinder?, keyCodes: IntArray?, background: Boolean) {
        val codes =
          keyCodes
            ?.filter { KeyboardInputDeclaration.isKeyCode(it) }
            ?.take(KeyboardInputDeclaration.MAX_KEY_CODES)
            .orEmpty()
            .toSet()
        setRequest(client, KeyRequest(KeyTarget(keyCodes = codes), background))
      }

      override fun stop(client: IBinder?) = setRequest(client, KeyRequest(KeyTarget.NONE, false))

      override fun reset(client: IBinder?) = setRequest(client, null)

      override fun setState(client: IBinder?, state: String?) {
        client ?: return
        val uid = Binder.getCallingUid()
        val packages = callingApps()
        val value = state?.trim()?.takeIf { it.isNotEmpty() && it.length <= MAX_STATE_LENGTH }
        mainHandler.post { KeyboardInputRequests.setState(uid, packages, client, value) }
      }
    }

  /** Read on the binder thread, before posting, as are the caller's packages. */
  private fun setRequest(client: IBinder?, request: KeyRequest?) {
    client ?: return
    val uid = Binder.getCallingUid()
    val packages = callingApps()
    mainHandler.post { KeyboardInputRequests.setRequest(uid, packages, client, request) }
  }

  override fun onBind(intent: Intent): IBinder = binder

  /** The packages of the app making the current call. */
  private fun callingApps(): List<String> =
    packageManager.getPackagesForUid(Binder.getCallingUid())?.toList().orEmpty()

  companion object {
    /** The action that binds this service. */
    const val ACTION_KEYBOARD_INPUT = "io.github.aaron_gh.sandfly.action.KEYBOARD_INPUT"

    private const val MAX_STATE_LENGTH = 256
  }
}
