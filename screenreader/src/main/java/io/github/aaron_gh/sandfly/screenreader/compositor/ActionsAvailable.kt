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

package io.github.aaron_gh.sandfly.screenreader.compositor

import android.content.SharedPreferences
import android.text.TextUtils
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.Role

/**
 * The Actions available sound or speech, for items with actions of their app beyond the standard
 * ones, such as Reply and Forward on a chat message.
 */
object ActionsAvailable {
  /**
   * What plays: [TIMING_FOCUS], [TIMING_AFTER_SPEECH], [SPEECH] or [TIMING_OFF]. Before the list had
   * [SPEECH], the switch [OLD_SPEAK] spoke "Actions available" along with the sound.
   */
  const val PREF_SOUND_TIMING = "pref_actions_available_sound_timing"
  const val TIMING_OFF = "off"
  const val TIMING_FOCUS = "focus"
  const val TIMING_AFTER_SPEECH = "after_speech"
  const val SPEECH = "speech"
  private val VALUES = setOf(TIMING_OFF, TIMING_FOCUS, TIMING_AFTER_SPEECH, SPEECH)

  /** The switch that spoke "Actions available" after the item. */
  const val OLD_SPEAK = "pref_speak_actions_available"

  /** The list's value, or for an old switch not yet migrated, its value. */
  @JvmStatic
  fun read(prefs: SharedPreferences): String =
    if (prefs.getBoolean(OLD_SPEAK, false)) {
      SPEECH
    } else {
      prefs.getString(PREF_SOUND_TIMING, null)?.takeIf { it in VALUES } ?: TIMING_FOCUS
    }

  /** Whether the Actions available sound plays at all. */
  @JvmStatic
  fun isSoundOn(prefs: SharedPreferences): Boolean =
    read(prefs).let { it == TIMING_FOCUS || it == TIMING_AFTER_SPEECH }

  @JvmStatic
  fun isSoundAfterSpeech(prefs: SharedPreferences): Boolean =
    read(prefs) == TIMING_AFTER_SPEECH

  @JvmStatic fun isSpoken(prefs: SharedPreferences): Boolean = read(prefs) == SPEECH

  /** The list's value for the old switch [on], for settings profiles without the list. */
  @JvmStatic fun oldValue(on: Boolean): String = if (on) SPEECH else TIMING_FOCUS

  /**
   * Sets the list to [SPEECH] if the old switch is on, and removes the switch, which settings
   * imported from an earlier version can hold.
   */
  @JvmStatic
  fun migrate(prefs: SharedPreferences) {
    if (!prefs.contains(OLD_SPEAK)) return
    val editor = prefs.edit()
    if (prefs.getBoolean(OLD_SPEAK, false)) editor.putString(PREF_SOUND_TIMING, SPEECH)
    editor.remove(OLD_SPEAK).apply()
  }

  /**
   * Whether [node] has actions of its app: custom actions, whose IDs are not Android's, with a
   * label. Android's actions, such as click, long click, scroll, focus, select, expand, collapse,
   * dismiss and drag, don't count, even with a label of the app's, so a plain button has none. Keys
   * of on-screen keyboards don't count.
   */
  @JvmStatic
  fun has(node: AccessibilityNodeInfoCompat?): Boolean {
    if (node == null || !hasCustomAction(node.actionList)) {
      return false
    }
    val role = Role.getRole(node)
    return role != Role.ROLE_TEXT_ENTRY_KEY && role != Role.ROLE_KEYBOARD_KEY
  }

  /** Whether [actions] has a custom action with a label. */
  @JvmStatic
  fun hasCustomAction(actions: List<AccessibilityActionCompat>?): Boolean =
    actions != null &&
      actions.any { AccessibilityNodeInfoUtils.isCustomAction(it) && !TextUtils.isEmpty(it.label) }
}
