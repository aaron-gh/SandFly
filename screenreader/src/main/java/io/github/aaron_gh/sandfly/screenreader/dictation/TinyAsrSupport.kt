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

package io.github.aaron_gh.sandfly.screenreader.dictation

import android.os.Process
import androidx.annotation.VisibleForTesting

/**
 * Whether this device can run TinyASR: the native library is built for arm64-v8a and x86_64 only
 * (in phone builds), so with the app's ABI filters [Process.is64Bit] tells without loading
 * native code.
 */
object TinyAsrSupport {
  @Volatile private var supportedForTesting: Boolean? = null

  /** Whether this device can run TinyASR. */
  fun isSupported(): Boolean =
    supportedForTesting ?: (WhisperEngines.tinyAsrBuilt() && Process.is64Bit())

  /** Sets the result of [isSupported], or with null, checks the device again. */
  @VisibleForTesting
  fun setSupportedForTesting(value: Boolean?) {
    supportedForTesting = value
  }
}
