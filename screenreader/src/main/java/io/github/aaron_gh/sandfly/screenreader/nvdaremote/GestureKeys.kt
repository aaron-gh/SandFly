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

import android.content.Context
import android.content.SharedPreferences
import android.view.KeyEvent
import androidx.annotation.MainThread
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyNames
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.WindowsKeys.WinKey
import org.json.JSONException
import org.json.JSONObject

/**
 * NVDA Remote > Gesture keys: the key or key combination each gesture sends to the computer while
 * gesture keys are on and this phone's input goes to the computer, by gesture preference key
 * without a gesture layout or set. Until they are changed, the gestures have [defaults].
 *
 * While gesture keys are on, a gesture with a key sends it instead of running its command, except a
 * gesture whose command is one of NVDA Remote's own, which always runs it on this phone, so that
 * gesture keys can always be turned off. Gestures without a key run their commands as before.
 */
object GestureKeys {
  /**
   * The keys of the gestures, a JSON object of combinations such as `NVDA+DPAD_DOWN` by gesture
   * preference key. Unset, the gestures have [defaults].
   */
  const val KEY = "pref_nvda_remote_gesture_keys"

  /** Modifier bits of [Combo.modifiers]. */
  const val NVDA = 1
  const val CTRL = 2
  const val ALT = 4
  const val SHIFT = 8
  const val WINDOWS = 16

  /** The modifiers, in the order they are pressed and named, with their saved names. */
  private val MODIFIER_NAMES =
    listOf(NVDA to "NVDA", CTRL to "CTRL", ALT to "ALT", SHIFT to "SHIFT", WINDOWS to "WIN")

  /** The modifiers in the order they are pressed and named. */
  @JvmField val MODIFIERS: List<Int> = MODIFIER_NAMES.map { it.first }

  /** Most saved gestures read; more are left out. */
  private const val MAX_GESTURES = 1000

  /** A key pressed with modifiers: [modifiers] are bits such as [NVDA] and [SHIFT]. */
  data class Combo(val modifiers: Int, val keyCode: Int)

  /**
   * The keys a gesture can send, in the order they are offered. Numpad digits and the numpad period
   * are sent as with Num Lock off, as NVDA's desktop layout uses them.
   */
  @JvmField
  val KEYS: List<Int> =
    buildList {
      add(KeyEvent.KEYCODE_DPAD_UP)
      add(KeyEvent.KEYCODE_DPAD_DOWN)
      add(KeyEvent.KEYCODE_DPAD_LEFT)
      add(KeyEvent.KEYCODE_DPAD_RIGHT)
      add(KeyEvent.KEYCODE_ENTER)
      add(KeyEvent.KEYCODE_ESCAPE)
      add(KeyEvent.KEYCODE_TAB)
      add(KeyEvent.KEYCODE_SPACE)
      add(KeyEvent.KEYCODE_DEL)
      add(KeyEvent.KEYCODE_FORWARD_DEL)
      add(KeyEvent.KEYCODE_INSERT)
      add(KeyEvent.KEYCODE_MOVE_HOME)
      add(KeyEvent.KEYCODE_MOVE_END)
      add(KeyEvent.KEYCODE_PAGE_UP)
      add(KeyEvent.KEYCODE_PAGE_DOWN)
      add(KeyEvent.KEYCODE_MENU)
      for (i in 0 until 12) add(KeyEvent.KEYCODE_F1 + i)
      for (i in 0 until 26) add(KeyEvent.KEYCODE_A + i)
      for (i in 0 until 10) add(KeyEvent.KEYCODE_0 + i)
      add(KeyEvent.KEYCODE_GRAVE)
      add(KeyEvent.KEYCODE_MINUS)
      add(KeyEvent.KEYCODE_EQUALS)
      add(KeyEvent.KEYCODE_LEFT_BRACKET)
      add(KeyEvent.KEYCODE_RIGHT_BRACKET)
      add(KeyEvent.KEYCODE_BACKSLASH)
      add(KeyEvent.KEYCODE_SEMICOLON)
      add(KeyEvent.KEYCODE_APOSTROPHE)
      add(KeyEvent.KEYCODE_COMMA)
      add(KeyEvent.KEYCODE_PERIOD)
      add(KeyEvent.KEYCODE_SLASH)
      for (i in 0 until 10) add(KeyEvent.KEYCODE_NUMPAD_0 + i)
      add(KeyEvent.KEYCODE_NUMPAD_DOT)
      add(KeyEvent.KEYCODE_NUMPAD_ADD)
      add(KeyEvent.KEYCODE_NUMPAD_SUBTRACT)
      add(KeyEvent.KEYCODE_NUMPAD_MULTIPLY)
      add(KeyEvent.KEYCODE_NUMPAD_DIVIDE)
      add(KeyEvent.KEYCODE_NUMPAD_ENTER)
      add(KeyEvent.KEYCODE_CAPS_LOCK)
      add(KeyEvent.KEYCODE_NUM_LOCK)
      add(KeyEvent.KEYCODE_SCROLL_LOCK)
      add(KeyEvent.KEYCODE_SYSRQ)
      add(KeyEvent.KEYCODE_BREAK)
    }

  private val KEY_SET = KEYS.toHashSet()

  private val DEFAULTS =
    listOf(
      R.string.pref_shortcut_right_key to Combo(0, KeyEvent.KEYCODE_DPAD_RIGHT),
      R.string.pref_shortcut_left_key to Combo(0, KeyEvent.KEYCODE_DPAD_LEFT),
      R.string.pref_shortcut_up_key to Combo(0, KeyEvent.KEYCODE_DPAD_UP),
      R.string.pref_shortcut_down_key to Combo(0, KeyEvent.KEYCODE_DPAD_DOWN),
      R.string.pref_shortcut_1finger_2tap_key to Combo(0, KeyEvent.KEYCODE_ENTER),
      R.string.pref_shortcut_2finger_swipe_right_key to Combo(0, KeyEvent.KEYCODE_TAB),
      R.string.pref_shortcut_2finger_swipe_left_key to Combo(SHIFT, KeyEvent.KEYCODE_TAB),
      R.string.pref_shortcut_2finger_1tap_key to Combo(0, KeyEvent.KEYCODE_ESCAPE),
    )

  /** The keys of the gestures until they are changed, by gesture preference key. */
  @JvmStatic
  fun defaults(context: Context): Map<String, Combo> =
    DEFAULTS.associate { (key, combo) -> context.getString(key) to combo }

  /** The keys of the gestures, by gesture preference key. */
  @JvmStatic
  fun read(context: Context, prefs: SharedPreferences): Map<String, Combo> {
    val json = prefs.getString(KEY, null) ?: return defaults(context)
    return try {
      val saved = JSONObject(json)
      val keys = LinkedHashMap<String, Combo>()
      for (gesture in saved.keys()) {
        if (keys.size >= MAX_GESTURES) break
        parse(saved.optString(gesture))?.let { keys[gesture] = it }
      }
      keys
    } catch (e: JSONException) {
      defaults(context)
    }
  }

  /** Gives the gesture of preference key [gestureKey] the key [combo], or no key for null. */
  @JvmStatic
  fun set(context: Context, prefs: SharedPreferences, gestureKey: String, combo: Combo?) {
    val all = read(context, prefs).toMutableMap()
    if (combo == null) all.remove(gestureKey) else all[gestureKey] = combo
    val json = JSONObject()
    for ((key, value) in all.toSortedMap()) json.put(key, format(value))
    prefs.edit().putString(KEY, json.toString()).apply()
  }

  /** Gives the gestures their default keys again. */
  @JvmStatic
  fun reset(prefs: SharedPreferences) {
    prefs.edit().remove(KEY).apply()
  }

  /** [combo] as it is saved, such as `NVDA+SHIFT+TAB`. */
  @JvmStatic
  fun format(combo: Combo): String {
    val parts = MODIFIER_NAMES.filter { combo.modifiers and it.first != 0 }.map { it.second }
    return (parts + (KEY_NAMES[combo.keyCode] ?: combo.keyCode.toString())).joinToString("+")
  }

  /**
   * The names of [KEYS] without "KEYCODE_", from the constants of [KeyEvent], so that saved keys
   * read the same on every device and don't depend on the framework's own name lookup.
   */
  private val KEY_NAMES: Map<Int, String> by lazy {
    KeyEvent::class.java.fields
      .filter {
        it.name.startsWith("KEYCODE_") &&
          it.type == Int::class.javaPrimitiveType &&
          java.lang.reflect.Modifier.isStatic(it.modifiers)
      }
      .mapNotNull { field ->
        val code = field.getInt(null)
        if (code in KEY_SET) code to field.name.removePrefix("KEYCODE_") else null
      }
      .toMap()
  }

  /** The combination saved as [text], or null when it isn't one of [KEYS] with known modifiers. */
  @JvmStatic
  fun parse(text: String?): Combo? {
    if (text.isNullOrEmpty() || text.length > 64) return null
    val parts = text.split('+')
    var modifiers = 0
    for (name in parts.dropLast(1)) {
      modifiers = modifiers or (MODIFIER_NAMES.firstOrNull { it.second == name }?.first ?: return null)
    }
    val last = parts.last()
    // Digit keys are named by their digit, so a name comes before a number.
    val keyCode =
      KEY_NAMES.entries.firstOrNull { it.value == last }?.key
        ?: last.takeIf { it.isNotEmpty() && it.all { c -> c in '0'..'9' } }?.toIntOrNull()
        ?: return null
    return if (keyCode in KEY_SET) Combo(modifiers, keyCode) else null
  }

  /** The name of [keyCode], as the list of keys shows it. */
  @JvmStatic
  fun keyName(context: Context, keyCode: Int): String =
    when (keyCode) {
      KeyEvent.KEYCODE_DPAD_UP -> context.getString(R.string.keycombo_key_arrow_up)
      KeyEvent.KEYCODE_DPAD_DOWN -> context.getString(R.string.keycombo_key_arrow_down)
      KeyEvent.KEYCODE_DPAD_LEFT -> context.getString(R.string.keycombo_key_arrow_left)
      KeyEvent.KEYCODE_DPAD_RIGHT -> context.getString(R.string.keycombo_key_arrow_right)
      KeyEvent.KEYCODE_DEL -> context.getString(R.string.keycombo_key_backspace)
      KeyEvent.KEYCODE_MENU -> context.getString(R.string.nvda_remote_key_applications)
      else -> KeyNames.orAndroidName(context, keyCode)
    }

  /** The name of the modifier [bit]. */
  @JvmStatic
  fun modifierName(context: Context, bit: Int): String =
    when (bit) {
      NVDA -> context.getString(R.string.nvda_remote_key_nvda)
      CTRL -> context.getString(R.string.keycombo_key_modifier_ctrl)
      ALT -> context.getString(R.string.keycombo_key_modifier_alt)
      SHIFT -> context.getString(R.string.keycombo_key_modifier_shift)
      else -> context.getString(R.string.nvda_remote_key_windows)
    }

  /** The name of [combo], such as "NVDA + Arrow Down". */
  @JvmStatic
  fun label(context: Context, combo: Combo): String =
    (MODIFIERS.filter { combo.modifiers and it != 0 }.map { modifierName(context, it) } +
        keyName(context, combo.keyCode))
      .joinToString(" + ")

  /**
   * The Windows keys of [combo], modifiers first: NVDA is Insert, the NVDA key of every NVDA
   * keyboard layout. Null for a key a Windows keyboard doesn't have.
   */
  @JvmStatic
  fun winKeys(combo: Combo): List<WinKey>? {
    val keys = ArrayList<WinKey>(MODIFIERS.size + 1)
    for (bit in MODIFIERS) {
      if (combo.modifiers and bit == 0) continue
      val keyCode =
        when (bit) {
          NVDA -> KeyEvent.KEYCODE_INSERT
          CTRL -> KeyEvent.KEYCODE_CTRL_LEFT
          ALT -> KeyEvent.KEYCODE_ALT_LEFT
          SHIFT -> KeyEvent.KEYCODE_SHIFT_LEFT
          else -> KeyEvent.KEYCODE_META_LEFT
        }
      keys += WindowsKeys.fromAndroid(keyCode, 0) ?: return null
    }
    keys += WindowsKeys.fromAndroid(combo.keyCode, 0) ?: return null
    return keys
  }

  // While gesture keys are on and input goes to the computer: the keys of each gesture, by gesture
  // preference key, or null.
  @Volatile private var active: Map<String, List<WinKey>>? = null

  // Whether the gestures of [active] include a two-finger swipe or two-finger angle gesture.
  @Volatile private var hasTwoFingerSwipe = false

  // The commands whose gestures run them on the phone while gesture keys are on.
  private var ownCommands: Set<String> = emptySet()

  private var owner: Any? = null
  private var send: ((List<WinKey>) -> Unit)? = null

  /**
   * Starts sending the keys of [keys] for their gestures with [send], for [owner], except for
   * gestures whose command is one of [ownCommands]. [twoFingerSwipeKeys] are the preference keys of
   * the two-finger swipes and two-finger angle gestures.
   */
  @MainThread
  internal fun start(
    owner: Any,
    keys: Map<String, Combo>,
    ownCommands: Set<String>,
    twoFingerSwipeKeys: Set<String>,
    send: (List<WinKey>) -> Unit,
  ) {
    val sent = HashMap<String, List<WinKey>>()
    for ((gesture, combo) in keys) winKeys(combo)?.let { sent[gesture] = it }
    this.owner = owner
    this.ownCommands = ownCommands
    this.send = send
    hasTwoFingerSwipe = sent.keys.any { it in twoFingerSwipeKeys }
    active = sent
  }

  /** Stops sending keys for gestures, if [owner] started it. */
  @MainThread
  internal fun stop(owner: Any) {
    if (this.owner !== owner) return
    active = null
    hasTwoFingerSwipe = false
    this.owner = null
    send = null
    ownCommands = emptySet()
  }

  /** Whether gesture keys are on and input goes to the computer. */
  @JvmStatic fun isActive(): Boolean = active != null

  /**
   * Whether gesture keys are on and the gesture of preference key [key] has a key, so that it is
   * recognized even when it runs no command of its own.
   */
  @JvmStatic fun takesGesture(key: String?): Boolean = key != null && active?.containsKey(key) == true

  /**
   * Whether gesture keys are on with a two-finger swipe or two-finger angle gesture, so that
   * two-finger swipes are taken from the app while they are on.
   */
  @JvmStatic fun takesTwoFingerSwipes(): Boolean = hasTwoFingerSwipe && active != null

  /**
   * Sends the key of the gesture of preference key [key], whose command is [action], to the
   * computer. Returns false, and sends nothing, when gesture keys are off, the gesture has no key or
   * its command is one of NVDA Remote's own.
   */
  @JvmStatic
  @MainThread
  fun onGesture(key: String?, action: String?): Boolean {
    val keys = key?.let { active?.get(it) } ?: return false
    if (action != null && action in ownCommands) return false
    val sender = send ?: return false
    sender(keys)
    return true
  }
}
