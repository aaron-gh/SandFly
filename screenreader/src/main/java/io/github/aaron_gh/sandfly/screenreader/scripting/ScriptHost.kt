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

import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.RemoteInput
import io.github.aaron_gh.sandfly.utils.NodeOverrides
import io.github.aaron_gh.sandfly.utils.output.SpeechControllerImpl
import io.github.aaron_gh.sandfly.utils.output.SpeechControllerImpl.SpeechFilter

interface ScriptHost {
  fun onAccessibilityEvent(event: AccessibilityEvent)

  fun rewriteFocusSpeech(node: AccessibilityNodeInfoCompat, speech: CharSequence): CharSequence?

  fun rewriteEventSpeech(event: AccessibilityEvent, speech: CharSequence): CharSequence?

  fun filterSpeech(speech: CharSequence): CharSequence?

  fun rule(node: AccessibilityNodeInfoCompat, aspect: RuleAspect): NodeRule?

  /** Whether a rule can set the place of a node in the reading order. */
  fun ordersNodes(): Boolean = true

  fun isHidden(node: AccessibilityNodeInfoCompat): Boolean

  fun isGrouped(node: AccessibilityNodeInfoCompat): Boolean =
    rule(node, RuleAspect.GROUP)?.group == true

  fun isSilenced(node: AccessibilityNodeInfoCompat): Boolean

  fun currentActivity(): String?

  /**
   * Returns the activity last in front in the app [packageName], from its window changes, or null
   * when none is known. Known whether or not scripts run.
   */
  fun activityOf(packageName: String): String? = null

  fun currentWindowTitle(): String?

  fun onPausedChanged(paused: Boolean)

  fun onGesture(name: String, fallback: Runnable): Boolean

  /** Returns whether a running script binds the gesture [name]. */
  fun bindsGesture(name: String): Boolean = false

  /** Returns whether a loaded script binds the gesture [name], also while a SandFly screen is shown. */
  fun loadedScriptsBindGesture(name: String): Boolean = false

  /**
   * Offers a key press to scripts, and returns whether a script took it. [fallback] runs SandFly's
   * own command for keys pressed with the SandFly modifier when the script's command hands them
   * back. Keys pressed without it that a script hands back in time are not taken, so they go on as
   * if no script ran. [repeated] is true for key repeats of a key held down.
   */
  fun onKeys(
    modifiers: Int,
    keyCode: Int,
    withSandFlyModifier: Boolean,
    repeated: Boolean,
    fallback: Runnable,
  ): Boolean

  fun menuItems(): List<ScriptMenuItem>

  /**
   * Runs the script command saved as [value], as listed in Commands. Returns false if its script
   * is not running on the screen shown.
   */
  fun runScriptCommand(value: String): Boolean = false

  /** Whether the script command saved as [value] has `overKeyboard`, so it runs over the braille keyboard. */
  fun runsOverKeyboard(value: String): Boolean = false

  fun readingControls(): List<ScriptReadingControl>

  fun itemActions(node: AccessibilityNodeInfoCompat): List<ScriptItemAction>

  /**
   * Turns every script off, or back on, without changing each script's own switch. Returns whether
   * scripts are now on, or null if this device cannot run them.
   */
  fun toggleAll(): Boolean?

  /**
   * Whether a script running in the app shown asked for every key to go to Android, as with SandFly
   * keyboard input off. Called for every key event, so it must be fast.
   */
  fun passesAllKeys(): Boolean = false

  /** Ends every script's request to pass all keys, until a script asks again. */
  fun stopPassingAllKeys() {}

  /** A SandFly command [value] about to run, by gesture, key, menu or a script or macro. */
  fun onCommand(value: String) {}

  /** Whether a loaded script has an onAudioDevice hook. Can be called on any thread. */
  fun wantsAudioDevices(): Boolean = false

  /** The audio output [name] of [type], bluetooth or wired, connected, or disconnected. */
  fun onAudioDevice(name: String, type: String, connected: Boolean) {}

  fun shutdown()
}

enum class RuleAspect {
  ANY,
  LABEL,
  SPEAK,
  ROLE,
  STATE,
  HINT,
  HEADING,
  GROUP,
  ORDER,
  ACTIVATE,
  SILENCE,
  LIFT,
  TOUCH,
}

class NodeRule(
  val label: CharSequence?,
  val speak: CharSequence?,
  val hide: Boolean,
  val hideInside: Boolean,
  val role: Int?,
  val state: CharSequence?,
  val hint: CharSequence?,
  val heading: Boolean?,
  val group: Boolean,
  val order: NodeOverrides.Order?,
  val sources: List<String>,
  /** The item inside this one that a double-tap presses, if a rule chose one. */
  val activate: ((AccessibilityNodeInfoCompat) -> AccessibilityNodeInfoCompat?)? = null,
  val silence: Boolean = false,
  val silenceInside: Boolean = false,
  /** Whether lifting the finger from the item activates it. */
  val liftToActivate: Boolean = false,
  /** How many milliseconds a finger held on the item takes to long-press it, if a rule says. */
  val longPressAfter: Int? = null,
  /** Whether activating the item touches it on the screen instead of clicking it. */
  val touchToActivate: Boolean = false,
) {
  val hidesDescendants: Boolean
    get() = hideInside || group
}

/** What scripts can do with the running SandFly beyond giving feedback. Called on the main thread. */
interface ScriptServices {
  /** Runs the command saved as [value], as a gesture assigned to it would. */
  fun runCommand(value: String): Boolean

  fun stopSpeech()

  fun isSpeaking(): Boolean

  /** Whether touch already passes through to apps, held by the person or another SandFly screen. */
  fun isPassThroughActive(): Boolean

  /** The text of the last thing SandFly said, as Copy last spoken phrase copies it. */
  fun lastSpeech(): String?

  /** Shows [text] on a connected braille display for a while, as an announcement. */
  fun showBraille(text: CharSequence)
}

class ScriptMenuItem(
  val title: String,
  private val action: (AccessibilityNodeInfoCompat?) -> Unit,
) {
  fun run(node: AccessibilityNodeInfoCompat?) = action(node)
}

/**
 * An action a script adds to an item's Actions menu. [first] puts it before the app's own actions;
 * otherwise it comes after them.
 */
class ScriptItemAction(
  val title: String,
  val first: Boolean = false,
  private val action: () -> Unit,
) {
  fun run() = action()
}

/**
 * A reading control of a script, or one the user made. A control with [actions] lists actions for
 * the focused item, as Actions does: swiping steps through them and double-tap runs the one said.
 * It is a reading control only for items it has actions for.
 */
class ScriptReadingControl(
  val key: String,
  val title: String,
  private val activator: (() -> Boolean)? = null,
  private val choice: (() -> CharSequence?)? = null,
  private val actions: ((AccessibilityNodeInfoCompat) -> List<ScriptItemAction>)? = null,
  private val adjuster: (Boolean) -> Unit = {},
) {
  fun adjust(isNext: Boolean) = adjuster(isNext)

  /** Whether the control lists actions for the focused item. */
  val listsActions: Boolean
    get() = actions != null

  /** The actions the control lists for [node]. */
  fun actionsFor(node: AccessibilityNodeInfoCompat): List<ScriptItemAction> =
    actions?.invoke(node).orEmpty()

  /** Whether the control can be used with [node] focused: a control with actions needs some. */
  fun isAvailableFor(node: AccessibilityNodeInfoCompat?): Boolean =
    actions == null || (node != null && actionsFor(node).isNotEmpty())

  /** Whether double-tap does something while this control is selected. */
  val activates: Boolean
    get() = activator != null

  /** Does what double-tap does while this control is selected. Returns false if nothing ran. */
  fun activate(): Boolean = activator?.invoke() ?: false

  /** What is spoken when this control is selected: its title and what it has chosen, if any. */
  fun announcement(): CharSequence = choice?.invoke()?.let { "$title, $it" } ?: title
}

object Scripts {
  @Volatile private var host: ScriptHost? = null
  @Volatile private var capture: ((String) -> Unit)? = null
  @Volatile private var bindingsListener: Runnable? = null

  @JvmStatic
  fun setHost(newHost: ScriptHost?) {
    host = newHost
    NodeOverrides.set(newHost?.let(::RuleOverrides))
    SpeechControllerImpl.setSpeechFilter(newHost?.let { SpeechFilter(it::filterSpeech) })
  }

  @JvmStatic
  fun rewriteSpeech(
    eventType: Int,
    event: AccessibilityEvent?,
    node: AccessibilityNodeInfoCompat?,
    speech: CharSequence,
  ): CharSequence? {
    val current = host ?: return null
    return when (eventType) {
      AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED ->
        node?.let { current.rewriteFocusSpeech(it, speech) }
      AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED,
      AccessibilityEvent.TYPE_ANNOUNCEMENT -> event?.let { current.rewriteEventSpeech(it, speech) }
      else -> null
    }
  }

  /**
   * Whether a script rule silences {@code node}, so that its changes, selections and announcements
   * are not spoken.
   */
  @JvmStatic
  fun isSilenced(node: AccessibilityNodeInfoCompat?): Boolean =
    node != null && host?.isSilenced(node) == true

  /** Whether a script rule has lifting the finger from {@code node} activate it. */
  @JvmStatic
  fun liftsToActivate(node: AccessibilityNodeInfoCompat?): Boolean =
    node != null && rule(node, RuleAspect.LIFT)?.liftToActivate == true

  /** Whether a script rule has activating {@code node} touch it on the screen. */
  @JvmStatic
  fun touchesToActivate(node: AccessibilityNodeInfoCompat?): Boolean =
    node != null && rule(node, RuleAspect.TOUCH)?.touchToActivate == true

  /**
   * How many milliseconds a finger held on {@code node} takes to long-press it, or 0 if no script
   * rule has the node lift to activate and long-press.
   */
  @JvmStatic
  fun longPressAfterMs(node: AccessibilityNodeInfoCompat?): Int =
    node?.let { rule(it, RuleAspect.LIFT) }?.takeIf { it.liftToActivate }?.longPressAfter ?: 0

  @JvmStatic fun currentActivity(): String? = host?.currentActivity()

  @JvmStatic fun activityOf(packageName: String): String? = host?.activityOf(packageName)

  @JvmStatic fun currentWindowTitle(): String? = host?.currentWindowTitle()

  fun rule(node: AccessibilityNodeInfoCompat, aspect: RuleAspect = RuleAspect.ANY): NodeRule? =
    host?.rule(node, aspect)

  @JvmStatic
  fun ruleLabel(node: AccessibilityNodeInfoCompat): CharSequence? =
    rule(node, RuleAspect.LABEL)?.label

  @JvmStatic
  fun ruleHint(node: AccessibilityNodeInfoCompat): CharSequence? = rule(node, RuleAspect.HINT)?.hint

  @JvmStatic
  fun groupItems(node: AccessibilityNodeInfoCompat): List<AccessibilityNodeInfoCompat>? =
    group(node)?.let { if (it.label != null) emptyList() else ScriptGroups.items(node, ::rule) }

  @JvmStatic
  fun actionTarget(
    node: AccessibilityNodeInfoCompat,
    longClick: Boolean,
  ): AccessibilityNodeInfoCompat {
    if (!longClick) {
      rule(node, RuleAspect.ACTIVATE)?.activate?.invoke(node)?.let {
        return it
      }
    }
    return if (group(node) != null) ScriptGroups.actionTarget(node, longClick) else node
  }

  /**
   * Returns whether a running script binds the gesture [gestureId], or a script command's gesture
   * is being chosen by performing it, so that SandFly recognizes gestures it otherwise recognizes
   * only when a command is assigned to them, such as edge gestures and pinches.
   */
  @JvmStatic
  fun bindsGesture(gestureId: Int): Boolean {
    val name = ScriptInput.gestureName(gestureId) ?: return false
    return capture != null || host?.bindsGesture(name) == true
  }

  @JvmStatic
  fun onGesture(gestureId: Int, fallback: Runnable): Boolean =
    offerGesture(ScriptInput.gestureName(gestureId), fallback)

  @JvmStatic
  fun onFingerprintGesture(gestureId: Int, fallback: Runnable): Boolean =
    offerGesture(ScriptInput.fingerprintGestureName(gestureId), fallback)

  /** Offers the back tap or shake of preference key [key] on the Gestures screen to scripts. */
  @JvmStatic
  fun onAccelerometerGesture(key: String, fallback: Runnable): Boolean =
    offerGesture(ScriptInput.accelerometerGestureName(key), fallback)

  /**
   * Returns whether a loaded script binds the back tap or shake of preference key [key], so that
   * the accelerometer is read for it.
   */
  @JvmStatic
  fun bindsAccelerometerGesture(key: String): Boolean {
    val name = ScriptInput.accelerometerGestureName(key) ?: return false
    return host?.loadedScriptsBindGesture(name) == true
  }

  /** Sets what runs, on any thread, after the gestures and keys that loaded scripts bind change. */
  @JvmStatic
  fun setBindingsListener(listener: Runnable?) {
    bindingsListener = listener
  }

  /** The gestures and keys that loaded scripts bind changed. Called on any thread. */
  @JvmStatic
  fun onBindingsChanged() {
    bindingsListener?.run()
  }

  @JvmStatic
  fun onKeys(
    modifiers: Int,
    keyCode: Int,
    withSandFlyModifier: Boolean,
    repeated: Boolean,
    fallback: Runnable,
  ): Boolean =
    // Keys from NVDA Remote run no script code.
    !RemoteInput.isDispatching &&
      ((withSandFlyModifier &&
      !KeyEvent.isModifierKey(keyCode) &&
      captured(ScriptInput.keysBinding(ScriptInput.Keys(modifiers, keyCode)))) ||
      host?.onKeys(modifiers, keyCode, withSandFlyModifier, repeated, fallback) == true)

  fun captureNext(listener: ((String) -> Unit)?) {
    capture = listener
  }

  @JvmStatic fun menuItems(): List<ScriptMenuItem> = host?.menuItems().orEmpty()

  /** Runs the script command saved as {@code value}. Returns false if its script is not running. */
  @JvmStatic fun runCommand(value: String): Boolean = host?.runScriptCommand(value) == true

  @JvmStatic fun runsOverKeyboard(value: String): Boolean = host?.runsOverKeyboard(value) == true

  /** Tells scripts that the SandFly command [value] is about to run. */
  @JvmStatic fun onCommand(value: String) { host?.onCommand(value) }

  @JvmStatic
  fun readingControls(): List<ScriptReadingControl> = host?.readingControls().orEmpty()

  @JvmStatic
  fun itemActions(node: AccessibilityNodeInfoCompat): List<ScriptItemAction> =
    host?.itemActions(node).orEmpty()

  @JvmStatic fun toggleAll(): Boolean? = host?.toggleAll()

  /** Whether a script running in the app shown passes every key to Android. */
  @JvmStatic fun passesAllKeys(): Boolean = host?.passesAllKeys() == true

  /** Ends every script's request to pass all keys, until a script asks again. */
  @JvmStatic
  fun stopPassingAllKeys() {
    host?.stopPassingAllKeys()
  }

  private fun group(node: AccessibilityNodeInfoCompat): NodeRule? =
    rule(node, RuleAspect.GROUP)?.takeIf { it.group }

  private fun offerGesture(name: String?, fallback: Runnable): Boolean =
    name != null &&
      (captured(ScriptInput.gestureBinding(name)) || host?.onGesture(name, fallback) == true)

  private fun captured(binding: String): Boolean {
    val listener = capture ?: return false
    capture = null
    listener(binding)
    return true
  }
}

private class RuleOverrides(private val host: ScriptHost) : NodeOverrides.Source {
  override fun role(node: AccessibilityNodeInfoCompat): Int? =
    host.rule(node, RuleAspect.ROLE)?.role

  override fun state(node: AccessibilityNodeInfoCompat): CharSequence? =
    host.rule(node, RuleAspect.STATE)?.state

  override fun hidden(node: AccessibilityNodeInfoCompat): Boolean = host.isHidden(node)

  override fun heading(node: AccessibilityNodeInfoCompat): Boolean? =
    host.rule(node, RuleAspect.HEADING)?.heading

  override fun grouped(node: AccessibilityNodeInfoCompat): Boolean = host.isGrouped(node)

  override fun order(node: AccessibilityNodeInfoCompat): NodeOverrides.Order? =
    host.rule(node, RuleAspect.ORDER)?.order

  override fun ordersNodes(): Boolean = host.ordersNodes()
}
