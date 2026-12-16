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

import androidx.annotation.MainThread

/**
 * What this phone does while a computer is in the channel: is controlled by it or controls it.
 * Exists only then, and takes SandFly's input and output through the hooks of [hooks] from
 * [attach] to [release]. Main thread.
 */
@MainThread
internal interface RemoteSide {
  /** The hooks it set in ProHooks and OutputMirror, to tell them from another feature's. */
  val hooks: List<Any>

  fun attach()

  fun onMessage(message: NvdaProtocol.Message)

  /** Clears its hooks, if still its own, and releases keys held on either side. */
  fun release()
}
