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

package io.github.aaron_gh.sandfly.screenreader.keyboardinput

import android.view.KeyEvent
import io.github.aaron_gh.sandfly.screenreader.directtouch.DirectTouchDeclaration
import org.xmlpull.v1.XmlPullParser

/**
 * The keys an app takes from SandFly: every key except [KEPT_KEYS] when [allKeys], and the keys
 * with the codes in [keyCodes], which can name kept keys.
 */
data class KeyTarget(val allKeys: Boolean = false, val keyCodes: Set<Int> = emptySet()) {
  /** Whether SandFly leaves the key with [keyCode] to Android. */
  fun takes(keyCode: Int): Boolean = (allKeys && keyCode !in KEPT_KEYS) || keyCode in keyCodes

  val isNone: Boolean
    get() = !allKeys && keyCodes.isEmpty()

  /** The keys that this or [other] takes. */
  operator fun plus(other: KeyTarget): KeyTarget =
    when {
      other.isNone -> this
      isNone -> other
      else -> KeyTarget(allKeys || other.allKeys, keyCodes + other.keyCodes)
    }

  companion object {
    val NONE = KeyTarget()
    val ALL = KeyTarget(allKeys = true)

    /** Keys that only an app naming them takes: they adjust the volume and unlock touch. */
    val KEPT_KEYS =
      setOf(KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN, KeyEvent.KEYCODE_POWER)
  }
}

/** What an app asked for while it runs: [target], and whether also while it isn't in front. */
data class KeyRequest(val target: KeyTarget, val background: Boolean)

/**
 * One element of a declaration: the keys [keyCodes], or every key when null, in [activity] (any
 * when null) and [state] (any when null), while the app is in front and, when [background], also
 * while it isn't.
 */
data class KeyRule(
  val activity: String?,
  val state: String?,
  val background: Boolean,
  val keyCodes: Set<Int>?,
) {
  val target: KeyTarget
    get() = keyCodes?.let { KeyTarget(keyCodes = it) } ?: KeyTarget.ALL
}

/**
 * What an app declares in the XML resource that its manifest names with
 * [KeyboardInputDeclaration.META_DATA_KEY]:
 * ```
 * <keyboard-input>
 *     <keys activity=".RemoteActivity" />
 *     <keys state="connected" background="true" />
 *     <keys activity=".GameActivity" codes="DPAD_UP DPAD_DOWN SPACE" />
 * </keyboard-input>
 * ```
 */
class KeyboardInputDeclaration(val rules: List<KeyRule>) {

  /** Whether any rule names an activity, so that SandFly has to follow the app's activities. */
  val namesActivities: Boolean = rules.any { it.activity != null }

  /**
   * The keys that the rules give in [activity] and [state], while the app is [inFront] or not. An
   * activity is in front only while its app is, so rules that name one match only then.
   */
  fun target(inFront: Boolean, activity: String?, state: String?): KeyTarget =
    rules
      .filter {
        (it.state == null || it.state == state) &&
          if (inFront) it.activity == null || it.activity == activity
          else it.background && it.activity == null
      }
      .fold(KeyTarget.NONE) { keys, rule -> keys + rule.target }

  companion object {
    /** Application meta-data that names the declaration's XML resource. */
    const val META_DATA_KEY = "io.github.aaron_gh.sandfly.keyboard_input"

    /** Rules after this many are ignored. */
    const val MAX_RULES = 64

    /** Key codes after this many in a rule or request are ignored. */
    const val MAX_KEY_CODES = 256

    private const val MAX_NAME_LENGTH = 256
    private const val MAX_CODES_LENGTH = 8192

    /**
     * Reads a declaration of [packageName] from [parser]. A malformed file gives the rules read
     * before the error, and an element SandFly doesn't know is skipped.
     */
    fun parse(parser: XmlPullParser, packageName: String): KeyboardInputDeclaration {
      val rules = mutableListOf<KeyRule>()
      try {
        var type = parser.next()
        while (type != XmlPullParser.END_DOCUMENT && rules.size < MAX_RULES) {
          if (type == XmlPullParser.START_TAG && parser.depth == 2) {
            readRule(parser, packageName)?.let { rules += it }
          }
          type = parser.next()
        }
      } catch (_: Exception) {
        // Keep the rules read so far.
      }
      return KeyboardInputDeclaration(rules)
    }

    private fun readRule(parser: XmlPullParser, packageName: String): KeyRule? {
      if (parser.name != "keys") {
        return null
      }
      // "*" is any activity, as is no activity attribute.
      val activity =
        attribute(parser, "activity")?.takeUnless { it == "*" }?.let {
          DirectTouchDeclaration.activityName(packageName, it)
        }
      val state = attribute(parser, "state")
      val background =
        when (attribute(parser, "background")?.lowercase()) {
          null,
          "false" -> false
          "true" -> true
          else -> return null
        }
      // Codes that are there but aren't all key codes skip the rule, so that it takes no more keys
      // than the app meant.
      val codes =
        parser.getAttributeValue(null, "codes")?.let {
          if (it.length > MAX_CODES_LENGTH) return null
          keyCodes(it) ?: return null
        }
      return KeyRule(activity, state, background, codes)
    }

    private fun attribute(parser: XmlPullParser, name: String): String? =
      parser
        .getAttributeValue(null, name)
        ?.trim()
        ?.takeIf { it.isNotEmpty() && it.length <= MAX_NAME_LENGTH }

    /**
     * The key codes in [text], separated by spaces or commas: names as KeyEvent writes them, with
     * or without "KEYCODE_", or numbers. Null when one isn't a key code or there are none.
     */
    fun keyCodes(text: String): Set<Int>? {
      val names = text.split(' ', ',', '\n', '\t').map { it.trim() }.filter { it.isNotEmpty() }
      if (names.isEmpty()) {
        return null
      }
      val codes = LinkedHashSet<Int>()
      for (name in names.take(MAX_KEY_CODES)) {
        codes += keyCode(name) ?: return null
      }
      return codes
    }

    private fun keyCode(name: String): Int? {
      name.toIntOrNull()?.let {
        return it.takeIf { code -> isKeyCode(code) }
      }
      val upper = name.uppercase()
      val code = KeyEvent.keyCodeFromString(if (upper.startsWith("KEYCODE_")) upper else "KEYCODE_$upper")
      return code.takeIf { isKeyCode(it) }
    }

    /** Whether [code] is a key code that a key press can have. */
    fun isKeyCode(code: Int): Boolean = code > KeyEvent.KEYCODE_UNKNOWN && code <= KeyEvent.getMaxKeyCode()
  }
}
