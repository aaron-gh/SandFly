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

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.annotation.VisibleForTesting

/**
 * Whether this phone can run Parakeet: the sherpa-onnx library is packaged only for 64-bit ARM, and
 * loading the model reads its 652 MB encoder into memory before ONNX Runtime builds its session from
 * it, about 1.3 GB at the peak, inside SandFly's own process.
 */
object ParakeetSupport {
  private const val ABI = "arm64-v8a"
  private const val GIB = 1024L * 1024 * 1024

  /**
   * Phones sold with 6 GB of memory or more. Android reports less than the memory a phone is sold
   * with, so 85% of it is enough, as for on-device AI. With 4 GB, little more than the load peak is
   * free while an app is open, and Android would stop apps, or SandFly itself, to make room.
   */
  const val MIN_TOTAL_RAM_BYTES = 6 * GIB * 85 / 100

  // The ABI and memory don't change while SandFly runs.
  @Volatile private var supported: Boolean? = null

  /** Whether a phone whose app processes run [primaryAbi] and with [totalRamBytes] can. */
  fun supports(primaryAbi: String?, totalRamBytes: Long): Boolean =
    primaryAbi == ABI && totalRamBytes >= MIN_TOTAL_RAM_BYTES

  /** Whether this phone can run Parakeet. */
  fun isSupported(context: Context): Boolean {
    if (!WhisperEngines.isAvailable()) return false
    supported?.let {
      return it
    }
    val memory = ActivityManager.MemoryInfo()
    context.applicationContext.getSystemService(ActivityManager::class.java)?.getMemoryInfo(memory)
    return supports(Build.SUPPORTED_ABIS.firstOrNull(), memory.totalMem).also { supported = it }
  }

  /** Sets the result of [isSupported], or with null, checks the phone again. */
  @VisibleForTesting
  fun setSupportedForTesting(value: Boolean?) {
    supported = value
  }
}
