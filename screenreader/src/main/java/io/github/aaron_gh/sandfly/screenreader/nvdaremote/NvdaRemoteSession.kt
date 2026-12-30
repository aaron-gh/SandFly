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

import android.net.ConnectivityManager
import android.net.Network
import android.os.Handler
import android.os.Looper
import androidx.annotation.MainThread
import androidx.annotation.StringRes
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.NvdaProtocol.Message
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.NvdaProtocol.Role
import io.github.aaron_gh.sandfly.screenreader.sandflyai.ProHooks
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.OutputMirror
import io.github.aaron_gh.sandfly.utils.output.SpeechController

/**
 * One NVDA Remote session: this phone in a channel of a relay server, as [connection]'s role. While
 * a computer of the other role is in the channel, a [RemoteSide] takes SandFly's input and output
 * through ProHooks and OutputMirror. It ends when the user disconnects, the server sends an error,
 * its certificate isn't trusted, or another feature, such as SandFly Pro's remote control, takes
 * those hooks: the two never run at once. A dropped connection reconnects, at once when the phone
 * changes networks. Main thread.
 */
@MainThread
internal class NvdaRemoteSession(
  private val service: SandFlyService,
  private val settings: NvdaRemotePrefs.Connection,
  private val onEnded: (NvdaRemoteSession) -> Unit,
) : RelayConnection.Events {
  private val main = Handler(Looper.getMainLooper())
  private val prefs = NvdaRemotePrefs(service)
  private val connection =
    RelayConnection(
      main,
      settings.key,
      settings.role,
      { listener ->
        TlsRelayTransport(
          settings.host,
          settings.port,
          prefs.trustedFingerprint(settings.host, settings.port),
          listener,
        )
      },
      this,
    )

  /** The other clients in the channel, by ID, with their roles where the server gives them. */
  private val peers = LinkedHashMap<Int, Role?>()
  private var side: RemoteSide? = null
  private var ended = false
  private var joinedBefore = false
  private var network: Network? = null
  private var networkCallback: ConnectivityManager.NetworkCallback? = null
  private val checkHooks: () -> Unit = { main.post { verifyHooks() } }

  fun start() {
    if (foreignHooks()) {
      say(R.string.nvda_remote_other_remote)
      end(null)
      return
    }
    ProHooks.hookWatcher = checkHooks
    OutputMirror.watcher = checkHooks
    watchNetwork()
    say(R.string.nvda_remote_connecting)
    showNotice(R.string.nvda_remote_connecting)
    connection.start()
  }

  /** Ends the session at the user's request, or silently when SandFly stops. */
  fun disconnect(announce: Boolean = true) {
    end(if (announce) R.string.nvda_remote_disconnected else null)
  }

  /** The side while a computer is in the channel, for commands of the controlling side. */
  fun side(): RemoteSide? = side

  /** Sends [line] to the channel, from any thread. */
  fun send(line: String, droppable: Boolean) {
    if (Looper.myLooper() == Looper.getMainLooper()) {
      if (!ended) connection.send(line, droppable)
    } else {
      main.post { if (!ended) connection.send(line, droppable) }
    }
  }

  override fun onStateChanged(state: RelayConnection.State) {
    if (ended) return
    when (state) {
      RelayConnection.State.JOINED -> {
        say(R.string.nvda_remote_connected)
        showNotice(R.string.nvda_remote_connected)
        joinedBefore = true
      }
      RelayConnection.State.RECONNECTING -> {
        // The computer's keys and this phone's output stop until the channel is joined again.
        peers.clear()
        updateSide(announce = false)
        if (joinedBefore) say(R.string.nvda_remote_reconnecting)
        joinedBefore = false
        showNotice(R.string.nvda_remote_reconnecting)
      }
      RelayConnection.State.CONNECTING,
      RelayConnection.State.STOPPED -> {}
    }
    NvdaRemote.changed()
  }

  override fun onMessage(message: Message) {
    if (ended) return
    when (message) {
      is Message.ChannelJoined -> {
        peers.clear()
        for (peer in message.peers.take(NvdaProtocol.MAX_PEERS)) peers[peer.id] = peer.role
        updateSide(announce = true)
      }
      is Message.ClientJoined -> {
        if (peers.size < NvdaProtocol.MAX_PEERS) peers[message.peer.id] = message.peer.role
        updateSide(announce = true)
      }
      is Message.ClientLeft -> {
        peers.remove(message.id)
        updateSide(announce = true)
      }
      is Message.Motd -> {
        if (message.text.isNotBlank() &&
          (message.forceDisplay || prefs.isNewMotd(settings.host, message.text))
        ) {
          speak(service.getString(R.string.nvda_remote_motd, message.text))
        }
      }
      is Message.Error -> LogUtils.w(TAG, "Error from client %s: %s", message.origin, message.code)
      else -> {
        val origin = originOf(message) ?: return
        if (origin in peers && isComputer(peers[origin])) side?.onMessage(message)
      }
    }
  }

  override fun onUntrusted(fingerprint: String) {
    if (ended) return
    end(null)
    CertificateDialog(service, settings.host, settings.port, fingerprint) {
      // The same connection again, also one from a link.
      NvdaRemote.connectWith(settings)
    }.showDialog()
  }

  override fun onServerError(code: String) {
    if (ended) return
    LogUtils.w(TAG, "Server error: %s", code)
    if (code == "version_mismatch") {
      end(R.string.nvda_remote_version_mismatch)
    } else {
      endWith(service.getString(R.string.nvda_remote_server_error, code))
    }
  }

  /** Whether a client of [role] is a computer this phone works with: of the other role. */
  private fun isComputer(role: Role?): Boolean = role == null || role != settings.role

  private fun updateSide(announce: Boolean) {
    val wanted = peers.values.any { isComputer(it) }
    if (wanted && side == null) {
      if (foreignHooks()) {
        end(R.string.nvda_remote_ended_other_remote)
        return
      }
      val created =
        when (settings.role) {
          Role.CONTROLLED -> ControlledSide(service, ::send, ::say)
          Role.CONTROLS -> ControllingSide(service, ::send, ::say)
        }
      side = created
      created.attach()
      if (announce) say(R.string.nvda_remote_computer_connected)
      NvdaRemote.changed()
    } else if (!wanted && side != null) {
      releaseSide()
      if (announce) say(R.string.nvda_remote_computer_disconnected)
      NvdaRemote.changed()
    }
  }

  private fun releaseSide() {
    val old = side ?: return
    side = null
    try {
      old.release()
    } catch (e: RuntimeException) {
      LogUtils.e(TAG, "Release failed: %s", e)
    }
  }

  /** Any hook set that isn't this session's own. */
  private fun foreignHooks(): Boolean {
    val own = side?.hooks.orEmpty()
    return currentHooks().any { hook -> own.none { it === hook } }
  }

  /** Ends the session when another feature took a hook or one of its own was replaced. */
  private fun verifyHooks() {
    if (ended) return
    val current = currentHooks()
    val replaced = side?.hooks.orEmpty().any { own -> current.none { it === own } }
    if (replaced || foreignHooks()) end(R.string.nvda_remote_ended_other_remote)
  }

  private fun currentHooks(): List<Any> =
    listOfNotNull(
      ProHooks.commandInterceptor,
      ProHooks.keyInterceptor,
      ProHooks.eventListener,
      ProHooks.gesturesActElsewhere,
      OutputMirror.listener,
      OutputMirror.audioListener,
    )

  private fun watchNetwork() {
    val manager = service.getSystemService(ConnectivityManager::class.java) ?: return
    val callback =
      object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(available: Network) {
          if (ended) return
          val previous = network
          network = available
          // A new network: the old connection's address is gone, though its socket may not know
          // yet. After no network, connect at once rather than after the wait.
          if (previous != available &&
            (previous != null || connection.state == RelayConnection.State.RECONNECTING)
          ) {
            connection.reconnectNow()
          }
        }

        override fun onLost(lost: Network) {
          if (lost == network) network = null
        }
      }
    try {
      manager.registerDefaultNetworkCallback(callback, main)
      networkCallback = callback
    } catch (e: RuntimeException) {
      // Too many callbacks registered, or no permission: reconnecting waits for the backoff.
      LogUtils.w(TAG, "No network callback: %s", e)
    }
  }

  private fun end(@StringRes message: Int?) {
    endWith(message?.let { service.getString(it) })
  }

  private fun endWith(message: String?) {
    if (ended) return
    ended = true
    releaseSide()
    connection.stop()
    networkCallback?.let {
      try {
        service.getSystemService(ConnectivityManager::class.java)?.unregisterNetworkCallback(it)
      } catch (e: RuntimeException) {
        // Already unregistered.
      }
    }
    networkCallback = null
    if (ProHooks.hookWatcher === checkHooks) ProHooks.hookWatcher = null
    if (OutputMirror.watcher === checkHooks) OutputMirror.watcher = null
    NvdaRemoteService.stop(service)
    message?.let { speak(it) }
    onEnded(this)
  }

  private fun showNotice(@StringRes text: Int) {
    NvdaRemoteService.show(service, service.getString(text) + ": " + settings.host)
  }

  private fun say(@StringRes text: Int) {
    speak(service.getString(text))
  }

  private fun speak(text: String) {
    service.speechController.speak(
      text,
      EVENT_ID_UNTRACKED,
      SpeechController.SpeakOptions.create()
        .setQueueMode(SpeechController.QUEUE_MODE_QUEUE)
        .setFlags(FeedbackItem.FLAG_FORCE_FEEDBACK_ALL),
    )
  }

  private fun originOf(message: Message): Int? =
    when (message) {
      is Message.Speak -> message.origin
      is Message.Cancel -> message.origin
      is Message.PauseSpeech -> message.origin
      is Message.Tone -> message.origin
      is Message.Key -> message.origin
      is Message.SetClipboardText -> message.origin
      else -> null
    }

  private companion object {
    const val TAG = "NvdaRemoteSession"
  }
}
