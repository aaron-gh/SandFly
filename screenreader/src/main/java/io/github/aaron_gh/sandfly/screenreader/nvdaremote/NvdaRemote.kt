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
import android.view.accessibility.AccessibilityNodeInfo
import androidx.annotation.MainThread
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.utils.ClipboardHistory
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.SpeechController

/**
 * NVDA Remote in SandFly's process: at most one session, which connects this phone through an NVDA
 * Remote relay server to NVDA on a computer. Nothing runs, and no key or command is taken, while no
 * session runs. Main thread.
 */
@MainThread
object NvdaRemote {
  private val main = Handler(Looper.getMainLooper())
  private var service: SandFlyService? = null
  private var session: NvdaRemoteSession? = null
  private val listeners = ArrayList<() -> Unit>()

  @JvmStatic
  fun onServiceConnected(service: SandFlyService) {
    this.service = service
    val prefs = NvdaRemotePrefs(service)
    if (prefs.connectOnStart && prefs.connection() != null) connect()
  }

  @JvmStatic
  fun onServiceDestroyed() {
    session?.disconnect(announce = false)
    session = null
    service = null
  }

  /** Whether a session runs, connected or not. */
  @JvmStatic fun isActive(): Boolean = session != null

  /**
   * Connects with the connection profile in use, or the settings of the NVDA Remote screen, unless a
   * session runs.
   */
  @JvmStatic
  fun connect() {
    val s = service ?: return
    if (session != null) return
    connectWith(NvdaRemotePrefs(s).connection())
  }

  /** Connects with [connection], unless a session runs; null says there is no channel key. */
  internal fun connectWith(connection: NvdaRemotePrefs.Connection?) {
    val s = service ?: return
    if (session != null) return
    if (connection == null) {
      say(s, R.string.nvda_remote_no_key)
      return
    }
    val created =
      NvdaRemoteSession(s, connection) { ended ->
        if (session === ended) session = null
        changed()
      }
    session = created
    created.start()
    changed()
  }

  /**
   * The command Connect with NVDA Remote link: connects with the first NVDA Remote link in the text
   * of the focused item, or else on the clipboard, after ending a running session. Before a link
   * that lets the computer control this phone connects, a dialog asks to allow it.
   */
  @JvmStatic
  fun connectWithLink() {
    val s = service ?: return
    val connection = NvdaRemoteLink.find(focusedText(s)) ?: NvdaRemoteLink.find(ClipboardHistory.current(s))
    if (connection == null) {
      say(s, R.string.nvda_remote_no_link)
      return
    }
    if (connection.role == NvdaProtocol.Role.CONTROLLED) {
      AllowControlDialog(s, connection.host) {
        session?.disconnect(announce = false)
        connectWith(connection)
      }.showDialog()
    } else {
      session?.disconnect(announce = false)
      connectWith(connection)
    }
  }

  /** The text of the item with SandFly focus and of the items in it, a few levels down. */
  private fun focusedText(service: SandFlyService): String {
    val text = StringBuilder()
    try {
      val root = service.findFocus(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY) ?: return ""
      val queue = ArrayDeque<Pair<AccessibilityNodeInfo, Int>>()
      queue.add(root to 0)
      var visited = 0
      while (queue.isNotEmpty() && visited < MAX_FOCUSED_NODES) {
        val (node, depth) = queue.removeFirst()
        visited++
        node.text?.let { text.append(it).append('\n') }
        node.contentDescription?.let { text.append(it).append('\n') }
        if (depth < MAX_FOCUSED_DEPTH) {
          for (i in 0 until minOf(node.childCount, MAX_FOCUSED_NODES)) {
            node.getChild(i)?.let { queue.add(it to depth + 1) }
          }
        }
      }
    } catch (e: RuntimeException) {
      // The window changed while it was read.
    }
    return text.toString()
  }

  @JvmStatic
  fun disconnect() {
    session?.disconnect()
  }

  /** The command Connect or disconnect NVDA Remote. */
  @JvmStatic
  fun toggleConnection() {
    if (session != null) disconnect() else connect()
  }

  /**
   * The command Switch NVDA Remote input between phone and computer, while this phone controls a
   * computer.
   */
  @JvmStatic
  fun switchInput() {
    val side = session?.side() as? ControllingSide
    if (side != null) {
      side.switchInput()
    } else {
      service?.let { say(it, R.string.nvda_remote_switch_unavailable) }
    }
  }

  /**
   * The command Turn NVDA Remote gesture keys on or off, while this phone controls a computer. Also
   * the Use gesture keys switch of the NVDA Remote screen.
   */
  @JvmStatic
  fun toggleGestureKeys() {
    val side = session?.side() as? ControllingSide
    if (side != null) {
      side.toggleGestureKeys()
      changed()
    } else {
      service?.let { say(it, R.string.nvda_remote_switch_unavailable) }
    }
  }

  /** Whether gesture keys are on, or null while this phone controls no computer. */
  @JvmStatic
  fun gestureKeysOn(): Boolean? = (session?.side() as? ControllingSide)?.gestureKeysOn

  /** Called on the main thread when a session starts, connects, finds a computer or ends. */
  fun addListener(listener: () -> Unit) {
    listeners += listener
  }

  fun removeListener(listener: () -> Unit) {
    listeners -= listener
  }

  internal fun changed() {
    main.post { listeners.toList().forEach { it() } }
  }

  private const val MAX_FOCUSED_NODES = 50
  private const val MAX_FOCUSED_DEPTH = 3

  private fun say(service: SandFlyService, text: Int) {
    service.speechController.speak(
      service.getString(text),
      EVENT_ID_UNTRACKED,
      SpeechController.SpeakOptions.create()
        .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT)
        .setFlags(FeedbackItem.FLAG_FORCE_FEEDBACK_ALL),
    )
  }
}
