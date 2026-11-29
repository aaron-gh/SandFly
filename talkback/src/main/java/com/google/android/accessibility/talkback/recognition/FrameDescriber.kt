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
package com.google.android.accessibility.talkback.recognition

/** Describes camera frames for the modes that use AI. Main thread, except [canRequest]. */
internal interface FrameDescriber : AutoCloseable {
  /** Whether [describe] would take a frame now. Can be called from any thread. */
  fun canRequest(): Boolean

  /** Describes [jpeg], base64 JPEG, for [modes], if [canRequest]. [question] is for Ask. */
  fun describe(jpeg: String, modes: Set<RecognitionMode>, pointAbove: Boolean, question: String = "")

  /**
   * Drops the answer that is on its way and takes the next frame as soon as it can, as after a new
   * question.
   */
  fun restart()
}
