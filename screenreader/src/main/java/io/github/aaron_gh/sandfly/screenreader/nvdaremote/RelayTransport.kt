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

/**
 * One connection attempt to a relay server, which connects once and is then closed. Its listener
 * is told which transport each call comes from, so that calls of a transport that was replaced
 * can be told apart and ignored.
 */
interface RelayTransport {
  interface Listener {
    /** The connection is open and trusted: lines can be sent. On the transport's own thread. */
    fun onOpen(transport: RelayTransport)

    /** A message arrived. On the transport's own thread. */
    fun onMessage(transport: RelayTransport, message: NvdaProtocol.Message)

    /**
     * The server's certificate isn't trusted, by Android's certificate authorities with the host
     * name nor by a fingerprint confirmed before. Nothing was sent. [onClosed] follows.
     */
    fun onUntrusted(transport: RelayTransport, fingerprint: String)

    /** The connection ended, or never opened. Called once, last. */
    fun onClosed(transport: RelayTransport, reason: String)
  }

  fun start()

  /**
   * Queues [line] to be sent. When the queue is full, a [droppable] line is dropped and false
   * returned; any other line closes the connection, which can't keep up.
   */
  fun send(line: String, droppable: Boolean): Boolean

  /** Closes the connection. Its listener is still told [Listener.onClosed]. */
  fun close()
}
