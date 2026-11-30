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

package com.google.android.accessibility.talkback.sandflyai

import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

/**
 * Points where SandFly Pro's module takes over input: commands, keys and accessibility events.
 * Each is null, and does nothing, unless the module sets it.
 */
object ProHooks {
  /** Gets every command before it runs, by its saved value; true when it was handled instead. */
  @JvmStatic @Volatile var commandInterceptor: ((String) -> Boolean)? = null

  /** Gets every key event before SandFly; true when it was handled and goes no further. */
  @JvmStatic @Volatile var keyInterceptor: ((KeyEvent) -> Boolean)? = null

  /** Told about every accessibility event SandFly receives, on the main thread. */
  @JvmStatic @Volatile var eventListener: ((AccessibilityEvent) -> Unit)? = null

  @JvmStatic
  fun interceptCommand(value: String?): Boolean =
    !value.isNullOrEmpty() && commandInterceptor?.invoke(value) == true

  @JvmStatic fun interceptKey(event: KeyEvent): Boolean = keyInterceptor?.invoke(event) == true

  @JvmStatic
  fun onAccessibilityEvent(event: AccessibilityEvent) {
    eventListener?.invoke(event)
  }
}
