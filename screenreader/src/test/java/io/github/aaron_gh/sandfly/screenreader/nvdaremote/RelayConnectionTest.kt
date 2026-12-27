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
import android.os.Looper
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.NvdaProtocol.Message
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.RelayConnection.State
import java.time.Duration
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RelayConnectionTest {
  private class FakeTransport(val listener: RelayTransport.Listener) : RelayTransport {
    val sent = mutableListOf<String>()
    var started = false
    var closed = false

    override fun start() {
      started = true
    }

    override fun send(line: String, droppable: Boolean): Boolean {
      sent += line
      return true
    }

    override fun close() {
      closed = true
    }

    fun open() = listener.onOpen(this)

    fun receive(line: String) = listener.onMessage(this, NvdaProtocol.decode(line)!!)

    fun drop() = listener.onClosed(this, "dropped")
  }

  private val transports = mutableListOf<FakeTransport>()
  private val states = mutableListOf<State>()
  private val messages = mutableListOf<Message>()
  private val serverErrors = mutableListOf<String>()
  private val untrusted = mutableListOf<String>()

  private val connection =
    RelayConnection(
      Handler(Looper.getMainLooper()),
      "key",
      NvdaProtocol.Role.CONTROLLED,
      { listener -> FakeTransport(listener).also { transports += it } },
      object : RelayConnection.Events {
        override fun onStateChanged(state: State) {
          states += state
        }

        override fun onMessage(message: Message) {
          messages += message
        }

        override fun onUntrusted(fingerprint: String) {
          untrusted += fingerprint
        }

        override fun onServerError(code: String) {
          serverErrors += code
        }
      },
      ReconnectBackoff { 1.0 },
    )

  private fun idle() = shadowOf(Looper.getMainLooper()).idle()

  private fun idleFor(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

  private fun join(transport: FakeTransport) {
    transport.open()
    transport.receive("""{"type":"channel_joined","channel":"key","clients":[]}""")
    idle()
  }

  @Test
  fun sendsVersionAndJoinWhenOpen() {
    connection.start()
    val first = transports.single()
    assertTrue(first.started)
    first.open()
    idle()
    assertEquals("protocol_version", JSONObject(first.sent[0]).getString("type"))
    assertEquals("join", JSONObject(first.sent[1]).getString("type"))
    assertEquals("slave", JSONObject(first.sent[1]).getString("connection_type"))
    assertEquals(State.CONNECTING, connection.state)
    first.receive("""{"type":"channel_joined","channel":"key","clients":[]}""")
    idle()
    assertEquals(State.JOINED, connection.state)
  }

  @Test
  fun reconnectsAfterDropWithBackoff() {
    connection.start()
    join(transports[0])
    transports[0].drop()
    idle()
    assertEquals(State.RECONNECTING, connection.state)
    assertEquals(1, transports.size)
    idleFor(ReconnectBackoff.INITIAL_MS)
    assertEquals(2, transports.size)
    assertTrue(transports[1].started)
  }

  @Test
  fun callbacksOfAReplacedTransportAreIgnored() {
    connection.start()
    join(transports[0])
    // The network changed: a new connection replaces the first.
    connection.reconnectNow()
    assertTrue(transports[0].closed)
    join(transports[1])
    assertEquals(State.JOINED, connection.state)
    // The first transport's reader ends late, and still sends what it had read.
    transports[0].receive("""{"type":"cancel","origin":1}""")
    transports[0].drop()
    idleFor(ReconnectBackoff.MAX_MS)
    assertEquals(State.JOINED, connection.state)
    assertEquals(2, transports.size)
    assertFalse(transports[1].closed)
    assertFalse(messages.any { it is Message.Cancel })
  }

  @Test
  fun callbacksAfterStopAreIgnored() {
    connection.start()
    join(transports[0])
    connection.stop()
    assertTrue(transports[0].closed)
    transports[0].drop()
    idleFor(ReconnectBackoff.MAX_MS)
    assertEquals(State.STOPPED, connection.state)
    assertEquals(1, transports.size)
  }

  @Test
  fun serverErrorReconnectsInsteadOfEnding() {
    connection.start()
    join(transports[0])
    transports[0].receive("""{"type":"error","error":"invalid_parameters"}""")
    idle()
    // A plain server error no longer ends the session: the phone reconnects, so that an unattended
    // phone stays reachable through a transient relay error. It is not reported as a fatal error.
    assertTrue(serverErrors.isEmpty())
    assertEquals(State.RECONNECTING, connection.state)
    assertTrue(transports[0].closed)
    idleFor(ReconnectBackoff.INITIAL_MS)
    assertEquals(2, transports.size)
    assertTrue(transports[1].started)
  }

  @Test
  fun versionMismatchStopsWithoutReconnecting() {
    connection.start()
    join(transports[0])
    transports[0].receive("""{"type":"version_mismatch"}""")
    idle()
    assertEquals(listOf("version_mismatch"), serverErrors)
    assertEquals(State.STOPPED, connection.state)
    idleFor(ReconnectBackoff.MAX_MS)
    assertEquals(1, transports.size)
  }

  @Test
  fun errorFromAnotherClientDoesNotStopTheConnection() {
    connection.start()
    join(transports[0])
    transports[0].receive("""{"type":"error","error":"x","origin":4}""")
    idle()
    assertEquals(State.JOINED, connection.state)
    assertTrue(serverErrors.isEmpty())
    assertFalse(transports[0].closed)
  }

  @Test
  fun untrustedCertificateStopsWithoutReconnecting() {
    connection.start()
    transports[0].listener.onUntrusted(transports[0], "ab")
    transports[0].drop()
    idleFor(ReconnectBackoff.MAX_MS)
    assertEquals(listOf("ab"), untrusted)
    assertEquals(State.STOPPED, connection.state)
    assertEquals(1, transports.size)
  }

  /** Sends the keys of Next item as ControllingSide does: downs, then ups in reverse. */
  private fun sendNextItem(): Boolean {
    val context = RuntimeEnvironment.getApplication()
    val keys = ControllingSide.gestureKeys(context).getValue(context.getString(R.string.shortcut_value_next))
    var queued = true
    for (key in keys) queued = connection.send(NvdaProtocol.key(key.vk, key.scan, key.extended, true), false) && queued
    for (key in keys.asReversed()) queued = connection.send(NvdaProtocol.key(key.vk, key.scan, key.extended, false), false) && queued
    return queued
  }

  private fun sentKeys(transport: FakeTransport): List<Pair<Int, Boolean>> =
    transport.sent.map { JSONObject(it) }
      .filter { it.getString("type") == "key" }
      .map { it.getInt("vk_code") to it.getBoolean("pressed") }

  @Test
  fun joinsNvdaremoteComWithComputerAlreadyInChannel() {
    connection.start()
    transports[0].open()
    // nvdaremote.com puts this client's own ID in origin.
    transports[0].receive(
      """{"type":"channel_joined","clients":[{"id":147008,"connection_type":"slave"}],"origin":147009}"""
    )
    idle()
    assertEquals(State.JOINED, connection.state)
    assertEquals(listOf<Message>(Message.ChannelJoined(listOf(NvdaProtocol.Peer(147008, NvdaProtocol.Role.CONTROLLED)))), messages)
    assertTrue(sendNextItem())
    assertEquals(listOf(0x28 to true, 0x28 to false), sentKeys(transports[0]))
  }

  @Test
  fun joinsNvdaremoteComWithComputerJoiningLater() {
    connection.start()
    transports[0].open()
    transports[0].receive("""{"type":"channel_joined","clients":[],"origin":147009}""")
    transports[0].receive("""{"type":"client_left","client":{"id":147008,"connection_type":"slave"}}""")
    transports[0].receive("""{"type":"client_joined","client":{"id":147010,"connection_type":"slave"}}""")
    idle()
    assertEquals(State.JOINED, connection.state)
    assertEquals(
      listOf(
        Message.ChannelJoined(emptyList()),
        Message.ClientLeft(147008),
        Message.ClientJoined(NvdaProtocol.Peer(147010, NvdaProtocol.Role.CONTROLLED)),
      ),
      messages,
    )
    assertTrue(sendNextItem())
    assertEquals(listOf(0x28 to true, 0x28 to false), sentKeys(transports[0]))
  }

  @Test
  fun channelJoinedFromAnotherClientIsIgnored() {
    connection.start()
    join(transports[0])
    messages.clear()
    transports[0].receive("""{"type":"channel_joined","clients":[{"id":9,"connection_type":"master"}],"origin":3}""")
    idle()
    assertTrue(messages.isEmpty())
    assertEquals(listOf(State.CONNECTING, State.JOINED), states)
  }

  @Test
  fun sendsOnlyWhileJoined() {
    connection.start()
    assertFalse(connection.send("x", droppable = true))
    join(transports[0])
    assertTrue(connection.send("x", droppable = true))
  }

  @Test
  fun backoffDoublesUpToFiveMinutesWithJitter() {
    val low = ReconnectBackoff { 0.0 }
    assertEquals(500L, low.next())
    assertEquals(1_000L, low.next())
    assertEquals(2_000L, low.next())
    val high = ReconnectBackoff { 1.0 }
    var last = 0L
    repeat(40) { last = high.next() }
    assertEquals(ReconnectBackoff.MAX_MS, last)
    high.reset()
    assertEquals(ReconnectBackoff.INITIAL_MS, high.next())
    val any = ReconnectBackoff()
    repeat(30) {
      val wait = any.next()
      assertTrue(wait in 500L..ReconnectBackoff.MAX_MS)
    }
  }
}
