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

import android.os.Handler
import androidx.annotation.MainThread
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * Keeps this phone in a channel of a relay server: connects, sends the protocol version and joins
 * [channel] as [role], and after the connection drops connects again after [backoff]'s wait, until
 * [stop]. Each connection attempt has a transport of its own, and only the current one's calls
 * count: a transport that was replaced or closed can't end or change the connection that followed
 * it.
 *
 * A protocol version the server doesn't speak stops the connection for good, as does an untrusted
 * certificate. A plain error from the server does not: the phone reconnects after [backoff]'s wait,
 * so that an unattended phone stays reachable through a transient relay error. An error that
 * another client sent through the server is ignored. Only the first channel_joined of a connection
 * counts: the server's reply to the join comes before anything from the channel. Runs on
 * [handler]'s thread.
 */
@MainThread
class RelayConnection(
  private val handler: Handler,
  private val channel: String,
  private val role: NvdaProtocol.Role,
  private val newTransport: (RelayTransport.Listener) -> RelayTransport,
  private val events: Events,
  private val backoff: ReconnectBackoff = ReconnectBackoff(),
) {
  interface Events {
    fun onStateChanged(state: State)

    /** A message from the server or another client, other than errors that stop the connection. */
    fun onMessage(message: NvdaProtocol.Message)

    /** The certificate of the server isn't trusted; the connection stopped. */
    fun onUntrusted(fingerprint: String)

    /**
     * The server doesn't speak this protocol ([code] is "version_mismatch"); the connection
     * stopped for good. A plain server error no longer reaches here: it reconnects instead.
     */
    fun onServerError(code: String)
  }

  enum class State {
    CONNECTING,
    /** In the channel. */
    JOINED,
    /** Waiting to connect again after the connection dropped. */
    RECONNECTING,
    STOPPED,
  }

  var state = State.STOPPED
    private set

  private var transport: RelayTransport? = null
  private val retry = Runnable { connect() }

  fun start() {
    if (state != State.STOPPED) return
    connect()
  }

  /** Ends the connection; no reconnection follows. */
  fun stop() {
    handler.removeCallbacks(retry)
    val old = transport
    transport = null
    setState(State.STOPPED)
    old?.close()
  }

  /** Connects again at once, such as after the phone moved to another network. */
  fun reconnectNow() {
    if (state == State.STOPPED) return
    handler.removeCallbacks(retry)
    backoff.reset()
    val old = transport
    transport = null
    old?.close()
    connect()
  }

  /** Sends [line] while in the channel. Returns whether it was queued. */
  fun send(line: String, droppable: Boolean): Boolean {
    if (state != State.JOINED) return false
    return transport?.send(line, droppable) == true
  }

  private fun connect() {
    if (state != State.RECONNECTING) setState(State.CONNECTING)
    val listener =
      object : RelayTransport.Listener {
        override fun onOpen(transport: RelayTransport) =
          onCurrent(transport) {
            transport.send(NvdaProtocol.protocolVersion(), droppable = false)
            transport.send(NvdaProtocol.join(channel, role), droppable = false)
          }

        override fun onMessage(transport: RelayTransport, message: NvdaProtocol.Message) =
          onCurrent(transport) { handle(message) }

        override fun onUntrusted(transport: RelayTransport, fingerprint: String) =
          onCurrent(transport) {
            stop()
            events.onUntrusted(fingerprint)
          }

        override fun onClosed(transport: RelayTransport, reason: String) =
          onCurrent(transport) { scheduleReconnect() }
      }
    val created = newTransport(listener)
    transport = created
    created.start()
  }

  /** Runs [block] on the handler's thread if [from] is still the current transport then. */
  private fun onCurrent(from: RelayTransport, block: () -> Unit) {
    handler.post { if (transport === from) block() }
  }

  /** Drops the current transport and connects again after the backoff's wait. */
  private fun scheduleReconnect() {
    transport = null
    setState(State.RECONNECTING)
    handler.postDelayed(retry, backoff.next())
  }

  private fun handle(message: NvdaProtocol.Message) {
    when {
      message is NvdaProtocol.Message.ChannelJoined -> {
        if (state == State.JOINED) return
        backoff.reset()
        setState(State.JOINED)
        events.onMessage(message)
      }
      message is NvdaProtocol.Message.Error && message.origin == null -> {
        // A transient relay error must not leave an unattended phone unreachable: reconnect after
        // the backoff, as for a dropped connection. Only a version mismatch and an untrusted
        // certificate stop the connection.
        LogUtils.w(TAG, "Server error %s: reconnecting", message.code)
        val old = transport
        scheduleReconnect()
        old?.close()
      }
      message is NvdaProtocol.Message.VersionMismatch -> {
        stop()
        events.onServerError("version_mismatch")
      }
      else -> events.onMessage(message)
    }
  }

  private fun setState(next: State) {
    if (state == next) return
    state = next
    events.onStateChanged(next)
  }
}

private const val TAG = "NvdaRemoteRelay"
