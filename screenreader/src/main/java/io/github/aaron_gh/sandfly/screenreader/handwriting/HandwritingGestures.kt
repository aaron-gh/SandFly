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
package io.github.aaron_gh.sandfly.screenreader.handwriting

import android.content.SharedPreferences
import androidx.annotation.StringRes
import io.github.aaron_gh.sandfly.screenreader.R
import java.util.Locale

/**
 * A gesture of the handwriting keyboard. One finger writes, so gestures have two to four fingers:
 * a tap, double tap or triple tap, or a swipe in one of four directions.
 */
enum class HandwritingGesture(
  val fingers: Int,
  /** How many taps, or 0 for a swipe. */
  val taps: Int,
  val direction: Direction?,
  @StringRes val title: Int,
) {
  TWO_FINGER_TAP(2, 1, null, R.string.title_pref_shortcut_2finger_1tap),
  TWO_FINGER_DOUBLE_TAP(2, 2, null, R.string.title_pref_shortcut_2finger_2tap),
  TWO_FINGER_TRIPLE_TAP(2, 3, null, R.string.title_pref_shortcut_2finger_3tap),
  TWO_FINGER_SWIPE_UP(2, 0, Direction.UP, R.string.title_pref_shortcut_2finger_swipe_up),
  TWO_FINGER_SWIPE_DOWN(2, 0, Direction.DOWN, R.string.title_pref_shortcut_2finger_swipe_down),
  TWO_FINGER_SWIPE_LEFT(2, 0, Direction.LEFT, R.string.title_pref_shortcut_2finger_swipe_left),
  TWO_FINGER_SWIPE_RIGHT(2, 0, Direction.RIGHT, R.string.title_pref_shortcut_2finger_swipe_right),
  THREE_FINGER_TAP(3, 1, null, R.string.title_pref_shortcut_3finger_1tap),
  THREE_FINGER_DOUBLE_TAP(3, 2, null, R.string.title_pref_shortcut_3finger_2tap),
  THREE_FINGER_TRIPLE_TAP(3, 3, null, R.string.title_pref_shortcut_3finger_3tap),
  THREE_FINGER_SWIPE_UP(3, 0, Direction.UP, R.string.title_pref_shortcut_3finger_swipe_up),
  THREE_FINGER_SWIPE_DOWN(3, 0, Direction.DOWN, R.string.title_pref_shortcut_3finger_swipe_down),
  THREE_FINGER_SWIPE_LEFT(3, 0, Direction.LEFT, R.string.title_pref_shortcut_3finger_swipe_left),
  THREE_FINGER_SWIPE_RIGHT(3, 0, Direction.RIGHT, R.string.title_pref_shortcut_3finger_swipe_right),
  FOUR_FINGER_TAP(4, 1, null, R.string.title_pref_shortcut_4finger_1tap),
  FOUR_FINGER_DOUBLE_TAP(4, 2, null, R.string.title_pref_shortcut_4finger_2tap),
  FOUR_FINGER_TRIPLE_TAP(4, 3, null, R.string.title_pref_shortcut_4finger_3tap),
  FOUR_FINGER_SWIPE_UP(4, 0, Direction.UP, R.string.title_pref_shortcut_4finger_swipe_up),
  FOUR_FINGER_SWIPE_DOWN(4, 0, Direction.DOWN, R.string.title_pref_shortcut_4finger_swipe_down),
  FOUR_FINGER_SWIPE_LEFT(4, 0, Direction.LEFT, R.string.title_pref_shortcut_4finger_swipe_left),
  FOUR_FINGER_SWIPE_RIGHT(4, 0, Direction.RIGHT, R.string.title_pref_shortcut_4finger_swipe_right);

  enum class Direction {
    UP,
    DOWN,
    LEFT,
    RIGHT,
  }

  /**
   * The setting of what this gesture runs, in Typing > Handwriting keyboard gestures: an action of
   * the keyboard or a SandFly command.
   */
  val key: String
    get() = KEY_PREFIX + name.lowercase(Locale.ROOT)

  companion object {
    const val KEY_PREFIX = "pref_handwriting_gesture_"

    /** The most taps of a gesture. */
    const val MAX_TAPS = 3

    /** The tap of [fingers] fingers [taps] times, or null if there's none. */
    @JvmStatic
    fun tap(fingers: Int, taps: Int): HandwritingGesture? =
      entries.firstOrNull { it.fingers == fingers && it.taps == taps && it.direction == null }

    /** The swipe of [fingers] fingers in [direction], or null if there's none. */
    @JvmStatic
    fun swipe(fingers: Int, direction: Direction): HandwritingGesture? =
      entries.firstOrNull { it.fingers == fingers && it.direction == direction }
  }
}

/** What a gesture of the handwriting keyboard does. [value] is stored in the settings. */
enum class HandwritingAction(val value: String, @StringRes val title: Int) {
  NONE("none", R.string.handwriting_action_none),
  SPACE("space", R.string.handwriting_action_space),
  DELETE("delete", R.string.handwriting_action_delete),
  NEW_LINE("new_line", R.string.handwriting_action_new_line),
  NEXT_READING("next_reading", R.string.handwriting_action_next_reading),
  READ_BEFORE_CURSOR("read_before_cursor", R.string.handwriting_action_read_before_cursor),
  READ_ALL("read_all", R.string.handwriting_action_read_all),
  NEXT_CHARACTER("next_character", R.string.handwriting_action_next_character),
  PREVIOUS_CHARACTER("previous_character", R.string.handwriting_action_previous_character),
  NEXT_WORD("next_word", R.string.handwriting_action_next_word),
  PREVIOUS_WORD("previous_word", R.string.handwriting_action_previous_word),
  NEXT_SENTENCE("next_sentence", R.string.handwriting_action_next_sentence),
  PREVIOUS_SENTENCE("previous_sentence", R.string.handwriting_action_previous_sentence),
  NEXT_PARAGRAPH("next_paragraph", R.string.handwriting_action_next_paragraph),
  PREVIOUS_PARAGRAPH("previous_paragraph", R.string.handwriting_action_previous_paragraph),
  START_OF_TEXT("start_of_text", R.string.handwriting_action_start_of_text),
  END_OF_TEXT("end_of_text", R.string.handwriting_action_end_of_text),
  SELECTION_MODE("selection_mode", R.string.handwriting_action_selection_mode),
  SELECT_ALL("select_all", R.string.handwriting_action_select_all),
  CUT("cut", R.string.handwriting_action_cut),
  COPY("copy", R.string.handwriting_action_copy),
  PASTE("paste", R.string.handwriting_action_paste),
  DELETE_ALL("delete_all", R.string.handwriting_action_delete_all),
  TUTORIAL("tutorial", R.string.handwriting_action_tutorial),
  HIDE("hide", R.string.handwriting_action_hide),
  NEXT_KEYBOARD("next_keyboard", R.string.handwriting_action_next_keyboard),
  PREVIOUS_KEYBOARD("previous_keyboard", R.string.handwriting_action_previous_keyboard);

  companion object {
    @JvmStatic fun fromValue(value: String?): HandwritingAction? = entries.firstOrNull { it.value == value }
  }
}

/**
 * What a gesture of the handwriting keyboard runs: an [Action] of the keyboard, or a SandFly
 * [Command], such as moving by the reading control. [stored] is kept in the settings.
 */
sealed class HandwritingBinding {
  abstract val stored: String

  /** Whether the gesture does nothing. */
  val isNone: Boolean
    get() = (this as? Action)?.action == HandwritingAction.NONE

  data class Action(val action: HandwritingAction) : HandwritingBinding() {
    override val stored: String
      get() = action.value
  }

  /** The SandFly command saved as [value]. */
  data class Command(val value: String) : HandwritingBinding() {
    override val stored: String
      get() = COMMAND_PREFIX + value
  }

  companion object {
    /** Starts the stored value of a SandFly command, which no action value starts with. */
    const val COMMAND_PREFIX = "command:"

    /** The binding stored as [value], or null for none or a value that is neither. */
    @JvmStatic
    fun fromStored(value: String?): HandwritingBinding? =
      when {
        value == null -> null
        value.startsWith(COMMAND_PREFIX) ->
          value.substring(COMMAND_PREFIX.length).takeIf { it.isNotEmpty() }?.let { Command(it) }
        else -> HandwritingAction.fromValue(value)?.let { Action(it) }
      }
  }
}

/** What each gesture of the handwriting keyboard runs: the user's choice, or the default. */
object HandwritingGestures {
  /** The gestures the keyboard has always had. The other gestures have no action by default. */
  @JvmField
  val DEFAULTS: Map<HandwritingGesture, HandwritingAction> =
    mapOf(
      HandwritingGesture.TWO_FINGER_TAP to HandwritingAction.READ_BEFORE_CURSOR,
      HandwritingGesture.TWO_FINGER_SWIPE_UP to HandwritingAction.NEXT_READING,
      HandwritingGesture.TWO_FINGER_SWIPE_DOWN to HandwritingAction.NEW_LINE,
      HandwritingGesture.TWO_FINGER_SWIPE_LEFT to HandwritingAction.DELETE,
      HandwritingGesture.TWO_FINGER_SWIPE_RIGHT to HandwritingAction.SPACE,
      HandwritingGesture.THREE_FINGER_TAP to HandwritingAction.TUTORIAL,
      HandwritingGesture.THREE_FINGER_SWIPE_DOWN to HandwritingAction.HIDE,
      HandwritingGesture.THREE_FINGER_SWIPE_LEFT to HandwritingAction.PREVIOUS_KEYBOARD,
      HandwritingGesture.THREE_FINGER_SWIPE_RIGHT to HandwritingAction.NEXT_KEYBOARD,
    )

  @JvmStatic
  fun defaultAction(gesture: HandwritingGesture): HandwritingAction =
    DEFAULTS[gesture] ?: HandwritingAction.NONE

  /** The default binding of every gesture. */
  @JvmStatic
  fun defaults(): Map<HandwritingGesture, HandwritingBinding> =
    HandwritingGesture.entries.associateWith { HandwritingBinding.Action(defaultAction(it)) }

  /** What [gesture] runs, as set in [prefs]. */
  @JvmStatic
  fun read(prefs: SharedPreferences, gesture: HandwritingGesture): HandwritingBinding =
    HandwritingBinding.fromStored(prefs.getString(gesture.key, null))
      ?: HandwritingBinding.Action(defaultAction(gesture))

  /** What every gesture runs, as set in [prefs]. */
  @JvmStatic
  fun read(prefs: SharedPreferences): Map<HandwritingGesture, HandwritingBinding> =
    HandwritingGesture.entries.associateWith { read(prefs, it) }

  /** Sets what [gesture] runs. */
  @JvmStatic
  fun write(prefs: SharedPreferences, gesture: HandwritingGesture, binding: HandwritingBinding) {
    prefs.edit().putString(gesture.key, binding.stored).apply()
  }

  /** The gestures that run the SandFly command saved as [command], in the order of the settings. */
  @JvmStatic
  fun gesturesOf(prefs: SharedPreferences, command: String): List<HandwritingGesture> =
    HandwritingGesture.entries.filter { read(prefs, it) == HandwritingBinding.Command(command) }

  /**
   * Whether a tap of [fingers] fingers more than [taps] times runs something in [bindings], so that
   * the keyboard waits for another tap before it runs what [taps] taps run.
   */
  @JvmStatic
  fun hasMoreTaps(bindings: Map<HandwritingGesture, HandwritingBinding>, fingers: Int, taps: Int): Boolean =
    ((taps + 1)..HandwritingGesture.MAX_TAPS).any { more ->
      val gesture = HandwritingGesture.tap(fingers, more)
      gesture != null && bindings[gesture]?.isNone == false
    }
}
