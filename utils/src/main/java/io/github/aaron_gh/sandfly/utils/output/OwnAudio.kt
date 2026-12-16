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

package io.github.aaron_gh.sandfly.utils.output

/**
 * Tells Audio output routing that SandFly's speech or a sound is about to play, or that speech
 * ended, so that routing stopped while the screen is off is set up again before the audio plays.
 * Called on the thread that plays the audio.
 */
object OwnAudio {
  @Volatile private var listener: Runnable? = null

  /** Sets what is told, or null. */
  @JvmStatic
  fun setListener(listener: Runnable?) {
    this.listener = listener
  }

  /** Clears the listener if it is still [listener]. */
  @JvmStatic
  fun removeListener(listener: Runnable) {
    if (this.listener === listener) this.listener = null
  }

  /** Speech or a sound is about to play, or speech ended. */
  @JvmStatic
  fun noteAudio() {
    listener?.run()
  }
}
