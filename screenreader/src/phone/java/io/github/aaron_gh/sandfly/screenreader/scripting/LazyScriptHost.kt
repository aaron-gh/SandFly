/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.screenreader.scripting

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import android.view.accessibility.AccessibilityEvent
import androidx.core.content.ContextCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.brailleime.keyboardview.AccessibilityOverlayKeyboardView
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.TraversalTreeCache
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * Runs the script engine only while there is something for it to do. The native library, the
 * script thread and the work on every window change cost nothing for people who use no scripts,
 * and scripts do not run, keep timers or use the network while Backtalk is paused, or while the
 * screen is off unless the user chose to keep them running then.
 */
class LazyScriptHost(
  private val service: AccessibilityService,
  private val feedback: Pipeline.FeedbackReturner,
  private val resume: Runnable,
  private val services: ScriptServices,
) : ScriptHost, ScriptStore.Listener {
  private val store = ScriptStore.get(service)
  // Outlives the engine, so that a restart still knows which activity is in front.
  private val activation = ScriptActivation(service)
  @Volatile private var manager: ScriptManager? = null
  private var paused = false
  private var screenOn = service.getSystemService(PowerManager::class.java)?.isInteractive != false
  private var unavailable = false
  private var closed = false

  private val screenReceiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context, intent: Intent) {
        screenOn = intent.action != Intent.ACTION_SCREEN_OFF
        manager?.setScreenOn(screenOn)
        update()
        if (screenOn && store.all().isNotEmpty()) ScriptUpdater.checkIfDue(service)
        if (screenOn) ThemeUpdater.checkIfDue(service)
      }
    }

  init {
    ScriptThread.onStuck = ::onStuck
    store.addListener(this)
    val screenChanges =
      IntentFilter().apply {
        addAction(Intent.ACTION_SCREEN_ON)
        addAction(Intent.ACTION_SCREEN_OFF)
      }
    ContextCompat.registerReceiver(
      service,
      screenReceiver,
      screenChanges,
      ContextCompat.RECEIVER_NOT_EXPORTED,
    )
    update()
    if (store.all().isNotEmpty()) ScriptUpdater.checkIfDue(service)
    ThemeUpdater.checkIfDue(service)
  }

  override fun onScriptsChanged() = update()

  override fun onPausedChanged(paused: Boolean) {
    this.paused = paused
    update()
  }

  override fun toggleAll(): Boolean? {
    if (unavailable) return null
    store.allOff = !store.allOff
    update()
    return !store.allOff
  }

  override fun shutdown() {
    closed = true
    if (ScriptThread.onStuck == ::onStuck) ScriptThread.onStuck = null
    store.removeListener(this)
    service.unregisterReceiver(screenReceiver)
    update()
    // The braille keyboard outlives SandFly's service, and must not stay untouchable.
    AccessibilityOverlayKeyboardView.stopAllTouchesPassingThrough()
  }

  /**
   * Gives up on a script thread that one call has held up for too long: its script is turned off
   * and logged, and the other scripts run on a new thread. The old thread ends if the call does.
   */
  private fun onStuck(scriptId: String?, thread: Thread) {
    val running = manager ?: return
    if (!running.runsOn(thread)) return
    LogUtils.e(TAG, "Script thread held up by %s; starting a new one", scriptId)
    manager = null
    running.shutdown()
    TraversalTreeCache.clear("scripts restarted")
    if (scriptId != null) {
      ScriptLog.add(
        scriptId,
        ScriptLog.Level.ERROR,
        "Turned off: one call ran for more than ${ScriptThread.STUCK_MS / 1000} seconds",
      )
      store.setEnabled(scriptId, false)
    }
    update()
  }

  private fun canRun() = !closed && !paused && !unavailable && !store.allOff

  private fun update() {
    val running = manager
    val wanted =
      canRun() &&
        ScriptLoading.engineNeeded(
          screenOn,
          store.anyAlwaysLoaded(),
          running?.hasOnDemandScripts == true,
          store.anyKeptWithScreenOff(),
        )
    if (wanted && running == null) {
      start()
    } else if (!wanted && running != null) {
      manager = null
      running.shutdown()
      TraversalTreeCache.clear("scripts stopped")
    }
  }

  private fun start() {
    try {
      LuaEngine.checkAvailable()
      manager =
        ScriptManager(
          service,
          ScriptFeedback(service, feedback, resume, services),
          activation,
          ::update,
          screenOn,
        )
    } catch (e: LinkageError) {
      LogUtils.e(TAG, "Scripts are unavailable: %s", e)
      unavailable = true
    }
  }

  override fun onCommand(value: String) = ScriptActionRecorder.onCommand(value)

  override fun onAccessibilityEvent(event: AccessibilityEvent) {
    val running = manager
    if (running != null) {
      running.onAccessibilityEvent(event)
    } else if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
      activation.onWindowStateChanged(event)
    }
  }

  override fun rewriteFocusSpeech(
    node: AccessibilityNodeInfoCompat,
    speech: CharSequence,
  ): CharSequence? = manager?.rewriteFocusSpeech(node, speech)

  override fun rewriteEventSpeech(event: AccessibilityEvent, speech: CharSequence): CharSequence? =
    manager?.rewriteEventSpeech(event, speech)

  override fun filterSpeech(speech: CharSequence): CharSequence? = manager?.filterSpeech(speech)

  override fun rule(node: AccessibilityNodeInfoCompat, aspect: RuleAspect): NodeRule? =
    manager?.rule(node, aspect)

  override fun ordersNodes(): Boolean = manager?.ordersNodes() == true

  override fun isHidden(node: AccessibilityNodeInfoCompat): Boolean =
    manager?.isHidden(node) == true

  override fun isGrouped(node: AccessibilityNodeInfoCompat): Boolean =
    manager?.isGrouped(node) == true

  override fun isSilenced(node: AccessibilityNodeInfoCompat): Boolean =
    manager?.isSilenced(node) == true

  override fun currentActivity(): String? = manager?.currentActivity()

  override fun activityOf(packageName: String): String? = activation.activityOf(packageName)

  override fun currentWindowTitle(): String? = manager?.currentWindowTitle()

  override fun onGesture(name: String, fallback: Runnable): Boolean =
    manager?.onGesture(name, fallback) == true

  override fun bindsGesture(name: String): Boolean = manager?.bindsGesture(name) == true

  override fun loadedScriptsBindGesture(name: String): Boolean =
    manager?.loadedScriptsBindGesture(name) == true

  override fun onKeys(
    modifiers: Int,
    keyCode: Int,
    withSandFlyModifier: Boolean,
    repeated: Boolean,
    fallback: Runnable,
  ): Boolean =
    manager?.onKeys(modifiers, keyCode, withSandFlyModifier, repeated, fallback) == true

  override fun menuItems(): List<ScriptMenuItem> = manager?.menuItems().orEmpty()

  override fun runScriptCommand(value: String): Boolean {
    if (!canRun() || !screenOn) return false
    if (manager == null && store.onDemandScriptOf(value) != null) start()
    return manager?.runScriptCommand(value) == true
  }

  override fun runsOverKeyboard(value: String): Boolean = store.runsOverKeyboard(value)

  override fun readingControls(): List<ScriptReadingControl> =
    manager?.readingControls().orEmpty()

  override fun itemActions(node: AccessibilityNodeInfoCompat): List<ScriptItemAction> =
    manager?.itemActions(node).orEmpty()

  override fun passesAllKeys(): Boolean = manager?.passesAllKeys() == true

  override fun stopPassingAllKeys() {
    manager?.stopPassingAllKeys()
  }

  private companion object {
    const val TAG = "LazyScriptHost"
  }
}
