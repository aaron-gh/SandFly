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

package io.github.aaron_gh.sandfly.screenreader.soundthemes

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.SystemClock
import android.provider.Settings
import android.text.Spanned
import android.text.style.StyleSpan
import androidx.annotation.StringRes
import android.view.accessibility.AccessibilityEvent
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.individualfeedback.FeedbackItem
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.Role
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech
import io.github.aaron_gh.sandfly.utils.output.OutputMute
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * Sounds for events that have no sound of SandFly's own, such as typing a capital letter or focus
 * on a heading. Each plays only a sound that the sound theme in use gives it, so nothing changes
 * until a sound is chosen for it. They have no vibration and no switch in Individual sounds and
 * vibrations: removing the sound turns them off.
 *
 * Each sound has an ID resource of the same name (ids_event_sounds.xml), which the feedback
 * controller plays like a sound resource: the theme's file, or nothing without one. The places that
 * find these events first ask [isSet], so that an event without a sound costs nothing more.
 */
object EventSounds {
  /** A heading on the Sounds screen and the sounds under it. */
  class Group(@StringRes val title: Int, val items: List<FeedbackItem>)

  private class Event(val key: String, val id: Int, @StringRes val title: Int)

  private val TYPING =
    listOf(
      Event("typed_character", R.id.typed_character, R.string.theme_sound_typed_character),
      Event("typed_capital", R.id.typed_capital, R.string.theme_sound_typed_capital),
      Event("typed_space", R.id.typed_space, R.string.theme_sound_typed_space),
      Event("typed_new_line", R.id.typed_new_line, R.string.theme_sound_typed_new_line),
      Event("typed_password", R.id.typed_password, R.string.theme_sound_typed_password),
      Event("typed_delete", R.id.typed_delete, R.string.theme_sound_typed_delete),
    )

  private val EDITING =
    listOf(
      Event("text_deleted", R.id.text_deleted, R.string.theme_sound_text_deleted),
      Event("text_cut", R.id.text_cut, R.string.theme_sound_text_cut),
      Event("text_copied", R.id.text_copied, R.string.theme_sound_text_copied),
      Event("text_pasted", R.id.text_pasted, R.string.theme_sound_text_pasted),
    )

  private val MOVING =
    listOf(
      Event("move_character", R.id.move_character, R.string.theme_sound_move_character),
      Event("move_word", R.id.move_word, R.string.theme_sound_move_word),
      Event("move_line", R.id.move_line, R.string.theme_sound_move_line),
      Event("move_paragraph", R.id.move_paragraph, R.string.theme_sound_move_paragraph),
    )

  private val FOCUS =
    listOf(
      Event("focus_heading", R.id.focus_heading, R.string.theme_sound_focus_heading),
      Event("focus_bold", R.id.focus_bold, R.string.theme_sound_focus_bold),
      Event("focus_italic", R.id.focus_italic, R.string.theme_sound_focus_italic),
      Event("focus_disabled", R.id.focus_disabled, R.string.theme_sound_focus_disabled),
      Event("focus_checked", R.id.focus_checked, R.string.theme_sound_focus_checked),
      Event("focus_not_checked", R.id.focus_not_checked, R.string.theme_sound_focus_not_checked),
      Event("focus_switch_on", R.id.focus_switch_on, R.string.theme_sound_focus_switch_on),
      Event("focus_switch_off", R.id.focus_switch_off, R.string.theme_sound_focus_switch_off),
      Event("list_first_item", R.id.list_first_item, R.string.theme_sound_list_first_item),
      Event("list_last_item", R.id.list_last_item, R.string.theme_sound_list_last_item),
    )

  private val SCREEN =
    listOf(
      Event("dialog_opened", R.id.dialog_opened, R.string.theme_sound_dialog_opened),
      Event("popup_opened", R.id.popup_opened, R.string.theme_sound_popup_opened),
      Event("popup_closed", R.id.popup_closed, R.string.theme_sound_popup_closed),
      Event("item_expanded", R.id.item_expanded, R.string.theme_sound_item_expanded),
      Event("item_collapsed", R.id.item_collapsed, R.string.theme_sound_item_collapsed),
      Event("progress_complete", R.id.progress_complete, R.string.theme_sound_progress_complete),
    )

  private val SANDFLY =
    listOf(
      Event("sandfly_on", R.id.sandfly_on, R.string.theme_sound_sandfly_on),
      Event("sandfly_off", R.id.sandfly_off, R.string.theme_sound_sandfly_off),
      Event("speech_on", R.id.speech_on, R.string.theme_sound_speech_on),
      Event("speech_off", R.id.speech_off, R.string.theme_sound_speech_off),
      Event("direct_touch_on", R.id.direct_touch_on, R.string.theme_sound_direct_touch_on),
      Event("direct_touch_off", R.id.direct_touch_off, R.string.theme_sound_direct_touch_off),
      Event("translation_on", R.id.translation_on, R.string.theme_sound_translation_on),
      Event("translation_off", R.id.translation_off, R.string.theme_sound_translation_off),
      Event("speech_translated", R.id.speech_translated, R.string.theme_sound_speech_translated),
    )

  private fun group(@StringRes title: Int, events: List<Event>) =
    Group(title, events.map { FeedbackItem(it.key, it.title) })

  /** The groups of the Sounds screen, in order. */
  @JvmField
  val GROUPS: List<Group> =
    listOf(
      group(R.string.title_pref_typing, TYPING),
      group(R.string.shortcut_title_text_editing, EDITING),
      group(R.string.theme_sounds_category_moving, MOVING),
      group(R.string.theme_sounds_category_focus, FOCUS),
      group(R.string.theme_sounds_category_screen, SCREEN),
      group(R.string.commands_category_sandfly, SANDFLY),
    )

  /** Every event sound, in the order of the Sounds screen. */
  @JvmField val ITEMS: List<FeedbackItem> = GROUPS.flatMap { it.items }

  /** The ID of each sound, by its name. */
  private val IDS: Map<String, Int> =
    (TYPING + EDITING + MOVING + FOCUS + SCREEN + SANDFLY).associate { it.key to it.id }

  val KEYS: Set<String> = IDS.keys

  /** The ID of the sound named [key], or null if it isn't one of these. */
  @VisibleForTesting fun idOf(key: String): Int? = IDS[key]

  /** Whether [item] is one of these sounds, which have no sound of SandFly's own. */
  @JvmStatic fun isEventSound(item: FeedbackItem): Boolean = item.key in IDS

  /** Plays a sound by its ID, without a vibration. */
  fun interface Player {
    fun play(id: Int)
  }

  /** The files of the sounds the theme in use gives, by ID, while sound feedback is on. */
  @Volatile private var files: Map<Int, String> = emptyMap()
  @Volatile private var player: Player? = null

  /**
   * Takes the sounds of the theme in use, [customSounds] by name, as given to the feedback
   * controller. With [soundFeedbackOn] false, none plays.
   */
  @JvmStatic
  fun update(customSounds: Map<String, String>, soundFeedbackOn: Boolean) {
    files =
      if (!soundFeedbackOn) emptyMap()
      else
        IDS.entries
          .mapNotNull { (key, id) ->
            customSounds[key]?.takeIf { it != SoundThemeManifest.NONE }?.let { id to it }
          }
          .toMap()
  }

  /** Sets what plays the sounds for [play], or null when the screen reader stops. */
  @JvmStatic
  fun setPlayer(player: Player?) {
    this.player = player
  }

  /** Whether the sound [id] has a file in the theme in use. */
  @JvmStatic fun isSet(id: Int): Boolean = files.containsKey(id)

  /** [id] if it has a sound, for an earcon, or -1. */
  @JvmStatic fun ifSet(id: Int): Int = if (isSet(id)) id else -1

  /** Plays the sound [id], if it has one. */
  @JvmStatic
  fun play(id: Int) {
    if (isSet(id)) player?.play(id)
  }

  /**
   * Plays one of SandFly's own sounds, by its raw resource ID, with its vibration. For sounds of
   * device events that come outside the feedback pipeline, such as a notification dismissed.
   */
  @Volatile private var soundPlayer: Player? = null

  /** Sets what plays the sounds for [playSound], or null when the screen reader stops. */
  @JvmStatic
  fun setSoundPlayer(player: Player?) {
    soundPlayer = player
  }

  /** Plays SandFly's sound [rawId], or the theme's sound in its place, with its vibration. */
  @JvmStatic
  fun playSound(rawId: Int) {
    soundPlayer?.play(rawId)
  }

  // ---------------------------------------------------------------------------------------------
  // Window sounds

  /**
   * The switch in Sound and vibration that leaves out the Window change sound of a window change
   * for which Dialog opened, Pop-up opened or Pop-up closed played.
   */
  const val PREF_REPLACE_WINDOW_SOUND = "pref_dialog_sounds_replace_window_sound"

  /** When Dialog opened, Pop-up opened or Pop-up closed last played, in uptime, or 0. */
  @Volatile private var windowSoundAt = 0L

  /** How long after a dialog or pop-up sound the window change it played for is announced. */
  private const val WINDOW_SOUND_MS = 2_000L

  /** How much earlier than the window change's first event its dialog or pop-up sound can be. */
  private const val WINDOW_SOUND_EARLY_MS = 300L

  /** Plays the dialog or pop-up sound [id], if it has one, and notes when it played. */
  @JvmStatic
  fun playWindowSound(id: Int) {
    if (!isSet(id) || player == null) return
    windowSoundAt = SystemClock.uptimeMillis()
    player?.play(id)
  }

  /**
   * Whether the Window change sound is left out of the announcement, at [now], of a window change
   * that started at [changeStart], or 0 if unknown: a dialog or pop-up sound played for it, and
   * the switch [PREF_REPLACE_WINDOW_SOUND] is on.
   */
  @JvmStatic
  fun replacesWindowSound(prefs: SharedPreferences, changeStart: Long, now: Long): Boolean =
    isWindowSoundOf(windowSoundAt, changeStart, now) &&
      prefs.getBoolean(PREF_REPLACE_WINDOW_SOUND, false)

  /** [replacesWindowSound] with the preferences of [context], read only after such a sound. */
  @JvmStatic
  fun replacesWindowSound(context: Context, changeStart: Long, now: Long): Boolean =
    isWindowSoundOf(windowSoundAt, changeStart, now) &&
      SharedPreferencesUtils.getSharedPreferences(context)
        .getBoolean(PREF_REPLACE_WINDOW_SOUND, false)

  /**
   * Whether a dialog or pop-up sound that played at [at] belongs to the window change that started
   * at [changeStart], or 0 if unknown, and is announced at [now].
   */
  @VisibleForTesting
  @JvmStatic
  fun isWindowSoundOf(at: Long, changeStart: Long, now: Long): Boolean =
    at > 0L &&
      at <= now &&
      now - at <= WINDOW_SOUND_MS &&
      (changeStart <= 0L || at >= changeStart - WINDOW_SOUND_EARLY_MS)

  /** When SandFly last played the sound of an edit it made, in uptime, or 0. */
  @Volatile private var editedAt = 0L

  /** How long after SandFly's own edit the text change of the app is taken for that edit. */
  private const val EDIT_CHANGE_MS = 500L

  /**
   * Plays the sound [id] of an edit that SandFly made, such as Cut, if it has one. The text change
   * that the app then reports plays no typing sound of its own; see [takeEdit].
   */
  @JvmStatic
  fun playEdit(id: Int) {
    if (!isSet(id)) return
    editedAt = SystemClock.uptimeMillis()
    player?.play(id)
  }

  /**
   * Whether a text change at [now] is the app's report of the edit whose sound [playEdit] played.
   * The first change after it is.
   */
  @JvmStatic
  fun takeEdit(now: Long): Boolean {
    val at = editedAt
    if (at == 0L) return false
    editedAt = 0L
    return now - at in 0..EDIT_CHANGE_MS
  }

  /** Whether any of the sounds of [ids] has a file. */
  @JvmStatic fun anySet(vararg ids: Int): Boolean = ids.any { files.containsKey(it) }

  /**
   * Plays the sound [id] on a player of its own, which goes on after the screen reader has shut its
   * sounds down, as when it turns off.
   */
  @JvmStatic
  fun playDetached(context: Context, id: Int) {
    val path = files[id] ?: return
    val player = MediaPlayer()
    try {
      player.setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(FailoverTextToSpeech.speechUsage(context))
          .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
          .build()
      )
      player.setDataSource(path)
      player.setOnCompletionListener { it.release() }
      player.setOnErrorListener { mp, _, _ ->
        mp.release()
        true
      }
      player.prepare()
      player.start()
    } catch (e: Exception) {
      // A file the player can't read.
      LogUtils.w(TAG, "Cannot play %s: %s", path, e)
      player.release()
    }
  }

  // ---------------------------------------------------------------------------------------------
  // Typing

  /** The typing sound IDs, to ask whether any is set before working out which one plays. */
  @JvmField
  val TYPING_IDS: IntArray =
    intArrayOf(
      R.id.typed_character,
      R.id.typed_capital,
      R.id.typed_space,
      R.id.typed_new_line,
      R.id.typed_password,
      R.id.typed_delete,
      R.id.text_deleted,
    )

  /**
   * The sound of a text change, or 0 for none: [before] became [after], with [removed] characters
   * at [from] replaced by [added] ones, as a text change event reports it. Keyboards that compose
   * a word replace the whole word for each letter, so the part that stays the same at either end
   * is left out. One character added is typed, one taken away is deleted, more taken away is text
   * deleted; other changes, such as a word replaced or pasted, have no sound.
   */
  @VisibleForTesting
  @JvmStatic
  fun typingSound(
    before: CharSequence?,
    after: CharSequence?,
    from: Int,
    removed: Int,
    added: Int,
    password: Boolean,
  ): Int {
    if (from < 0 || removed < 0 || added < 0 || (removed == 0 && added == 0)) return 0
    // Password fields report bullets or nothing, so only the counts tell what changed.
    if (password || before == null || after == null) {
      return when {
        password && added == 1 && removed == 0 -> R.id.typed_password
        !password && after != null && added == 1 && removed == 0 && from < after.length ->
          characterSound(after[from])
        added == 0 && removed == 1 -> R.id.typed_delete
        added == 0 && removed > 1 -> R.id.text_deleted
        else -> 0
      }
    }
    if (from + removed > before.length || from + added > after.length) return 0
    var start = from
    var oldEnd = from + removed
    var newEnd = from + added
    while (start < oldEnd && start < newEnd && before[start] == after[start]) start++
    while (oldEnd > start && newEnd > start && before[oldEnd - 1] == after[newEnd - 1]) {
      oldEnd--
      newEnd--
    }
    val netRemoved = oldEnd - start
    val netAdded = newEnd - start
    return when {
      netRemoved == 0 && netAdded == 1 -> characterSound(after[start])
      // A surrogate pair, such as an emoji, is one character typed.
      netRemoved == 0 &&
        netAdded == 2 &&
        Character.isSurrogatePair(after[start], after[start + 1]) -> R.id.typed_character
      netAdded == 0 && netRemoved == 1 -> R.id.typed_delete
      netAdded == 0 && netRemoved > 1 -> R.id.text_deleted
      else -> 0
    }
  }

  /**
   * The name of SandFly's own sound for the typing sound [id], which Typing sounds plays where the
   * sound theme gives [id] no sound: the braille keyboard's typing sounds. Null for sounds other
   * than one character typed or deleted.
   */
  @JvmStatic
  fun keyboardTypingSoundName(id: Int): String? =
    when (id) {
      R.id.typed_character,
      R.id.typed_capital,
      R.id.typed_password -> "braille_keyboard_character"
      R.id.typed_space -> "braille_keyboard_space"
      R.id.typed_new_line -> "braille_keyboard_new_line"
      R.id.typed_delete -> "braille_keyboard_delete"
      else -> null
    }

  /** Plays SandFly's own sound [resId], such as a typing sound, without a vibration. */
  @JvmStatic
  fun playOwn(resId: Int) {
    if (resId != 0) player?.play(resId)
  }

  /**
   * Whether the text change [event] of a password field is one character typed whose sound plays,
   * so that the sound is heard in place of "bullet". [addedText] is the text the change added,
   * which must be password dots only, not a character the field shows. Not with the braille
   * keyboard, which plays typing sounds of its own, or while sounds are muted.
   */
  @JvmStatic
  fun typedPasswordSoundPlays(
    context: Context,
    event: AccessibilityEvent,
    addedText: CharSequence?,
  ): Boolean =
    event.isPassword &&
      isSet(R.id.typed_password) &&
      player != null &&
      !OutputMute.areSoundsMuted() &&
      isPasswordMask(addedText) &&
      typingSound(
        event.beforeText,
        event.text.firstOrNull(),
        event.fromIndex,
        event.removedCount,
        event.addedCount,
        password = true,
      ) == R.id.typed_password &&
      !brailleKeyboardCurrent(context)

  /** Whether [text] is only the dots that password fields show in place of characters. */
  @VisibleForTesting
  @JvmStatic
  fun isPasswordMask(text: CharSequence?): Boolean =
    !text.isNullOrEmpty() && text.all { it in PASSWORD_DOTS }

  /** Whether the braille keyboard, which plays typing sounds of its own, is the keyboard in use. */
  @JvmStatic
  fun brailleKeyboardCurrent(context: Context): Boolean {
    val ime =
      Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        ?: return false
    return ime.startsWith("${context.packageName}/") && ime.endsWith(BRAILLE_IME_CLASS)
  }

  private fun characterSound(c: Char): Int =
    when {
      c == '\n' || c == '\r' -> R.id.typed_new_line
      Character.isWhitespace(c) || Character.isSpaceChar(c) -> R.id.typed_space
      Character.isUpperCase(c) -> R.id.typed_capital
      else -> R.id.typed_character
    }

  // ---------------------------------------------------------------------------------------------
  // Progress

  /** The progress bar seen last, by its node's hash, and whether it was below 100%. */
  private var progressNode = 0
  private var progressBelow = false

  /**
   * Plays the sound of progress reaching 100% when the progress bar [node], by its node's hash,
   * reports [percent] at 100% or more, once, unless the same bar was at 100% already. Main thread.
   */
  @JvmStatic
  fun progressChanged(node: Int, percent: Double) {
    if (percent.isNaN()) return
    val complete = percent >= 100.0
    val wasBelow = node != progressNode || progressBelow
    progressNode = node
    progressBelow = !complete
    if (complete && wasBelow) play(R.id.progress_complete)
  }

  // ---------------------------------------------------------------------------------------------
  // Moving through text

  /** The sound of moving by [granularity], if it has one, or 0. */
  @JvmStatic
  fun moveSound(granularity: CursorGranularity?): Int {
    val id =
      when (granularity) {
        CursorGranularity.CHARACTER -> R.id.move_character
        CursorGranularity.WORD -> R.id.move_word
        CursorGranularity.LINE -> R.id.move_line
        CursorGranularity.PARAGRAPH -> R.id.move_paragraph
        else -> return 0
      }
    return if (isSet(id)) id else 0
  }

  // ---------------------------------------------------------------------------------------------
  // Focus

  private val FOCUS_IDS =
    intArrayOf(
      R.id.focus_heading,
      R.id.focus_bold,
      R.id.focus_italic,
      R.id.focus_disabled,
      R.id.focus_checked,
      R.id.focus_not_checked,
      R.id.focus_switch_on,
      R.id.focus_switch_off,
    )

  /**
   * SandFly's own sounds of the kind of field [node] is, by raw resource ID: Password field for a
   * password field, and Required field for a field that must be filled in, as the app marks it.
   */
  @JvmStatic
  fun fieldSounds(node: AccessibilityNodeInfoCompat): List<Int> {
    val password = node.isPassword
    val required = node.isFieldRequired
    if (!password && !required) return emptyList()
    val sounds = ArrayList<Int>(2)
    if (password) sounds += R.raw.password_field
    if (required) sounds += R.raw.required_field
    return sounds
  }

  /** Whether the first or last item sound has a file, so that the list position is wanted. */
  @JvmStatic
  fun listSoundsSet(): Boolean = anySet(R.id.list_first_item, R.id.list_last_item)

  /** List positions for [focusSounds]. */
  const val NOT_AT_LIST_END = 0
  const val FIRST_IN_LIST = 1
  const val LAST_IN_LIST = 2

  /** Children of a focused item looked at for a checkbox or switch read as part of it. */
  private const val MAX_CHILDREN = 8

  /**
   * The sounds of focus on [node] that have a file, in the order they play: its checked or switch
   * state, unavailable, heading, bold and italic text, and [listPosition].
   */
  @JvmStatic
  fun focusSounds(node: AccessibilityNodeInfoCompat, listPosition: Int): List<Int> {
    if (files.isEmpty()) return emptyList()
    val sounds = ArrayList<Int>(2)
    if (anySet(*FOCUS_IDS)) {
      checkedSound(checkableOf(node))?.let { if (isSet(it)) sounds += it }
      if (!node.isEnabled && isSet(R.id.focus_disabled)) sounds += R.id.focus_disabled
      if (isSet(R.id.focus_heading) && AccessibilityNodeInfoUtils.isHeading(node)) {
        sounds += R.id.focus_heading
      }
      if (anySet(R.id.focus_bold, R.id.focus_italic)) {
        val style = textStyle(node.text)
        if (style and Typeface.BOLD != 0 && isSet(R.id.focus_bold)) sounds += R.id.focus_bold
        if (style and Typeface.ITALIC != 0 && isSet(R.id.focus_italic)) sounds += R.id.focus_italic
      }
    }
    when (listPosition) {
      FIRST_IN_LIST -> if (isSet(R.id.list_first_item)) sounds += R.id.list_first_item
      LAST_IN_LIST -> if (isSet(R.id.list_last_item)) sounds += R.id.list_last_item
    }
    return sounds
  }

  /**
   * [node] if it is checkable, or else the first checkable child read as part of it, such as the
   * switch of a row in Settings, or null.
   */
  private fun checkableOf(node: AccessibilityNodeInfoCompat): AccessibilityNodeInfoCompat? {
    if (node.isCheckable) return node
    if (
      !anySet(
        R.id.focus_checked,
        R.id.focus_not_checked,
        R.id.focus_switch_on,
        R.id.focus_switch_off,
      )
    ) {
      return null
    }
    for (i in 0 until minOf(node.childCount, MAX_CHILDREN)) {
      val child = node.getChild(i) ?: continue
      if (child.isCheckable && !AccessibilityNodeInfoUtils.isAccessibilityFocusable(child)) {
        return child
      }
    }
    return null
  }

  /** The checked or switch sound of a checkable [node], whether or not it has a file. */
  private fun checkedSound(node: AccessibilityNodeInfoCompat?): Int? {
    if (node == null || !node.isCheckable) return null
    val role = Role.getRole(node)
    return if (role == Role.ROLE_SWITCH || role == Role.ROLE_TOGGLE_BUTTON) {
      if (node.isChecked) R.id.focus_switch_on else R.id.focus_switch_off
    } else {
      if (node.isChecked) R.id.focus_checked else R.id.focus_not_checked
    }
  }

  /**
   * The [Typeface] style bits of the bold and italic parts of [text], if any part is bold or
   * italic.
   */
  @JvmStatic
  fun textStyle(text: CharSequence?): Int {
    if (text !is Spanned) return Typeface.NORMAL
    var style = Typeface.NORMAL
    for (span in text.getSpans(0, text.length, StyleSpan::class.java)) {
      style = style or span.style
    }
    return style
  }

  /**
   * The sound of the state that a click gave [node]: checked or switched on or off, or expanded
   * or collapsed, if that sound has a file, or -1. [checkable] is the item whose checked state is
   * said, [node] or one of its children, or null.
   */
  @JvmStatic
  fun clickStateSound(
    node: AccessibilityNodeInfoCompat?,
    checkable: AccessibilityNodeInfoCompat?,
  ): Int {
    val checked = checkedSound(checkable)
    if (checked != null) return ifSet(checked)
    if (node == null) return -1
    return when {
      AccessibilityNodeInfoUtils.isCollapsible(node) -> ifSet(R.id.item_expanded)
      AccessibilityNodeInfoUtils.isExpandable(node) -> ifSet(R.id.item_collapsed)
      else -> -1
    }
  }

  private const val TAG = "EventSounds"
  private const val BRAILLE_IME_CLASS = ".brailleime.BrailleIme"
  // Bullet, black circle, white bullet and triangular bullet.
  private const val PASSWORD_DOTS = "\u2022\u25CF\u25E6\u2023"
}
