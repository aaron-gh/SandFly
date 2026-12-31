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

import android.content.Context
import java.io.File

/** Watches have no Whisper, GigaAM or Parakeet. */
object WhisperEngines {
  @JvmStatic fun isAvailable(): Boolean = false

  @JvmStatic fun tinyAsrAvailable(): Boolean = false

  fun gpuAvailable(): Boolean = false

  fun transcriber(
    context: Context,
    file: File,
    gpu: Boolean,
    build: String,
    shortContext: Boolean,
    keepLoadedMs: Long,
  ): SpeechTranscriber? = null

  fun gigaamTranscriber(context: Context, file: File, keepLoadedMs: Long): SpeechTranscriber? = null

  fun parakeetTranscriber(
    context: Context,
    files: WhisperModels.ParakeetFiles,
    keepLoadedMs: Long,
  ): SpeechTranscriber? = null

  fun loadsGigaam(file: File): Boolean? = null

  fun tinyAsrTranscriber(
    context: Context,
    files: WhisperModels.TinyAsrFiles,
    keepLoadedMs: Long,
  ): SpeechTranscriber? = null

  fun releaseKept(file: File? = null) {}

  fun setServiceRunning(running: Boolean) {}
}
