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
import android.graphics.Typeface
import android.provider.Settings
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import android.view.accessibility.AccessibilityEvent
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.individualfeedback.IndividualFeedbackSettings
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity
import io.github.aaron_gh.sandfly.utils.output.OutputMute
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class EventSoundsTest {
  private val context: Context
    get() = RuntimeEnvironment.getApplication()

  private val played = ArrayList<Int>()

  @After
  fun tearDown() {
    EventSounds.update(emptyMap(), soundFeedbackOn = true)
    EventSounds.setPlayer(null)
  }

  @Test
  fun eachEventSoundIsAnIdNamedAfterIt() {
    for (key in EventSounds.KEYS) {
      val id = EventSounds.idOf(key)!!
      assertEquals(key, context.resources.getResourceEntryName(id))
      // Not a sound resource: without a theme's file, nothing plays.
      assertEquals("id", context.resources.getResourceTypeName(id))
    }
  }

  @Test
  fun eventSoundsCanBeGivenByAThemeButHaveNoSwitchOrVibration() {
    assertTrue(SoundThemes.SOUND_KEYS.containsAll(EventSounds.KEYS))
    assertTrue(IndividualFeedbackSettings.SOUNDS.none { it.key in EventSounds.KEYS })
    // Direct touch had theme vibrations by these names before it had sounds.
    val withVibrations = setOf("direct_touch_on", "direct_touch_off")
    assertTrue(SoundThemes.VIBRATION_NAMES.none { it in EventSounds.KEYS - withVibrations })
    assertEquals(EventSounds.KEYS.size, EventSounds.ITEMS.size)
    assertEquals(EventSounds.ITEMS, EventSounds.GROUPS.flatMap { it.items })
  }

  @Test
  fun aThemeFileOfAnEventSoundIsPlayedForItsId() {
    val directory = File(context.createDeviceProtectedStorageContext().filesDir, "sound_themes/backtalk")
    directory.mkdirs()
    val file = File(directory, SoundThemes.fileName("typed_capital", "wav", 1L))
    file.writeBytes(byteArrayOf(1))
    try {
      val prefs = context.getSharedPreferences("event-sounds-test", Context.MODE_PRIVATE)
      val paths = SoundThemes.feedback(context, prefs).soundPaths
      assertEquals(file.path, paths["typed_capital"])
      EventSounds.update(paths, soundFeedbackOn = true)
      assertTrue(EventSounds.isSet(R.id.typed_capital))
      assertFalse(EventSounds.isSet(R.id.typed_character))
      assertEquals(-1, EventSounds.ifSet(R.id.typed_character))
    } finally {
      directory.deleteRecursively()
    }
  }

  @Test
  fun noSoundPlaysWithoutAFileOrWithSoundFeedbackOff() {
    EventSounds.setPlayer { played += it }
    EventSounds.update(mapOf("speech_on" to SoundThemeManifest.NONE), soundFeedbackOn = true)
    EventSounds.play(R.id.speech_on)
    EventSounds.update(mapOf("speech_on" to "/sounds/on.wav"), soundFeedbackOn = false)
    EventSounds.play(R.id.speech_on)
    assertTrue(played.isEmpty())
    EventSounds.update(mapOf("speech_on" to "/sounds/on.wav"), soundFeedbackOn = true)
    EventSounds.play(R.id.speech_on)
    assertEquals(listOf(R.id.speech_on), played)
  }

  @Test
  fun typedCharactersHaveTheSoundOfTheirKind() {
    assertEquals(R.id.typed_character, typed("ab", "abc", from = 2, removed = 0, added = 1))
    assertEquals(R.id.typed_capital, typed("ab", "abC", from = 2, removed = 0, added = 1))
    assertEquals(R.id.typed_space, typed("ab", "ab ", from = 2, removed = 0, added = 1))
    assertEquals(R.id.typed_new_line, typed("ab", "ab\n", from = 2, removed = 0, added = 1))
    assertEquals(R.id.typed_character, typed("", "1", from = 0, removed = 0, added = 1))
    // An emoji is two chars.
    assertEquals(R.id.typed_character, typed("a", "a😀", from = 1, removed = 0, added = 2))
  }

  @Test
  fun aKeyboardThatComposesAWordTypesOneLetterAtATime() {
    // The whole word is replaced for each letter.
    assertEquals(R.id.typed_character, typed("hel", "hell", from = 0, removed = 3, added = 4))
    assertEquals(R.id.typed_space, typed("hello", "hello ", from = 0, removed = 5, added = 6))
    assertEquals(R.id.typed_delete, typed("hell", "hel", from = 0, removed = 4, added = 3))
  }

  @Test
  fun deletingOneCharacterOrMore() {
    assertEquals(R.id.typed_delete, typed("abc", "ab", from = 2, removed = 1, added = 0))
    assertEquals(R.id.text_deleted, typed("abcdef", "ab", from = 2, removed = 4, added = 0))
    assertEquals(R.id.text_deleted, typed("abc", "", from = 0, removed = 3, added = 0))
  }

  @Test
  fun replacedOrPastedTextHasNoTypingSound() {
    assertEquals(0, typed("teh", "the", from = 0, removed = 3, added = 3))
    assertEquals(0, typed("", "pasted text", from = 0, removed = 0, added = 11))
    assertEquals(0, typed("abc", "abc", from = 0, removed = 0, added = 0))
    // Counts that don't fit the text.
    assertEquals(0, typed("a", "ab", from = 5, removed = 0, added = 1))
  }

  @Test
  fun passwordFieldsAreToldByTheCounts() {
    assertEquals(
      R.id.typed_password,
      EventSounds.typingSound(null, "••", 1, 0, 1, password = true),
    )
    assertEquals(R.id.typed_delete, EventSounds.typingSound(null, "•", 1, 1, 0, password = true))
    assertEquals(0, EventSounds.typingSound(null, "••", 0, 0, 2, password = true))
  }

  @Test
  fun aTypedPasswordCharacterIsASoundInPlaceOfBulletOnlyWhenTheSoundPlays() {
    val typed = passwordEvent(addedCount = 1)
    // No sound in the theme.
    EventSounds.setPlayer { played += it }
    assertFalse(EventSounds.typedPasswordSoundPlays(context, typed, "•"))
    // Sound feedback off.
    EventSounds.update(mapOf("typed_password" to "/sounds/pw.wav"), soundFeedbackOn = false)
    assertFalse(EventSounds.typedPasswordSoundPlays(context, typed, "•"))
    // Removed in the theme.
    EventSounds.update(mapOf("typed_password" to SoundThemeManifest.NONE), soundFeedbackOn = true)
    assertFalse(EventSounds.typedPasswordSoundPlays(context, typed, "•"))

    EventSounds.update(mapOf("typed_password" to "/sounds/pw.wav"), soundFeedbackOn = true)
    assertTrue(EventSounds.typedPasswordSoundPlays(context, typed, "•"))
    assertTrue(EventSounds.typedPasswordSoundPlays(context, typed, "●"))
    // A character the field shows, more than one character, a deletion, or not a password field.
    assertFalse(EventSounds.typedPasswordSoundPlays(context, typed, "a"))
    assertFalse(EventSounds.typedPasswordSoundPlays(context, typed, ""))
    assertFalse(EventSounds.typedPasswordSoundPlays(context, passwordEvent(addedCount = 2), "••"))
    assertFalse(
      EventSounds.typedPasswordSoundPlays(context, passwordEvent(addedCount = 0, removedCount = 1), "•")
    )
    assertFalse(
      EventSounds.typedPasswordSoundPlays(context, passwordEvent(addedCount = 1, password = false), "•")
    )

    // Sounds muted by a script.
    val token = OutputMute.start("test", null, false, true, false, 5_000L)
    try {
      assertFalse(EventSounds.typedPasswordSoundPlays(context, typed, "•"))
    } finally {
      OutputMute.release(token)
    }
    assertTrue(EventSounds.typedPasswordSoundPlays(context, typed, "•"))

    // The screen reader stopped.
    EventSounds.setPlayer(null)
    assertFalse(EventSounds.typedPasswordSoundPlays(context, typed, "•"))
  }

  @Test
  fun theBrailleKeyboardKeepsBullet() {
    EventSounds.setPlayer { played += it }
    EventSounds.update(mapOf("typed_password" to "/sounds/pw.wav"), soundFeedbackOn = true)
    val resolver = context.contentResolver
    Settings.Secure.putString(
      resolver,
      Settings.Secure.DEFAULT_INPUT_METHOD,
      "${context.packageName}/io.github.aaron_gh.sandfly.brailleime.BrailleIme",
    )
    try {
      assertFalse(EventSounds.typedPasswordSoundPlays(context, passwordEvent(addedCount = 1), "•"))
    } finally {
      Settings.Secure.putString(resolver, Settings.Secure.DEFAULT_INPUT_METHOD, null)
    }
  }

  @Test
  fun passwordDots() {
    assertTrue(EventSounds.isPasswordMask("•"))
    assertTrue(EventSounds.isPasswordMask("\u25CF"))
    assertFalse(EventSounds.isPasswordMask(null))
    assertFalse(EventSounds.isPasswordMask(""))
    assertFalse(EventSounds.isPasswordMask("•a"))
  }

  @Test
  fun withoutTheTextBeforeOneCharacterAddedStillCounts() {
    assertEquals(R.id.typed_capital, EventSounds.typingSound(null, "aB", 1, 0, 1, password = false))
  }

  @Test
  fun movingByAUnitPlaysItsSoundOnlyWithAFile() {
    assertEquals(0, EventSounds.moveSound(CursorGranularity.WORD))
    EventSounds.update(mapOf("move_word" to "/sounds/word.wav"), soundFeedbackOn = true)
    assertEquals(R.id.move_word, EventSounds.moveSound(CursorGranularity.WORD))
    assertEquals(0, EventSounds.moveSound(CursorGranularity.CHARACTER))
    assertEquals(0, EventSounds.moveSound(CursorGranularity.HEADING))
  }

  @Test
  fun progressPlaysOnceWhenItReaches100() {
    EventSounds.setPlayer { played += it }
    EventSounds.update(mapOf("progress_complete" to "/sounds/done.wav"), soundFeedbackOn = true)
    EventSounds.progressChanged(1, 50.0)
    EventSounds.progressChanged(1, 100.0)
    EventSounds.progressChanged(1, 100.0)
    assertEquals(listOf(R.id.progress_complete), played)
    // Another bar.
    EventSounds.progressChanged(2, 100.0)
    assertEquals(2, played.size)
    EventSounds.progressChanged(2, Double.NaN)
    assertEquals(2, played.size)
  }

  @Test
  fun anEditOfSandFlyTakesTheNextTextChange() {
    EventSounds.setPlayer { played += it }
    EventSounds.update(mapOf("text_cut" to "/sounds/cut.wav"), soundFeedbackOn = true)
    EventSounds.playEdit(R.id.text_cut)
    val now = android.os.SystemClock.uptimeMillis()
    assertTrue(EventSounds.takeEdit(now))
    assertFalse(EventSounds.takeEdit(now))
    assertEquals(listOf(R.id.text_cut), played)
  }

  @Test
  fun boldAndItalicPartsOfText() {
    val text = SpannableString("plain bold italic")
    assertEquals(Typeface.NORMAL, EventSounds.textStyle(text))
    text.setSpan(StyleSpan(Typeface.BOLD), 6, 10, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    assertEquals(Typeface.BOLD, EventSounds.textStyle(text))
    text.setSpan(StyleSpan(Typeface.ITALIC), 11, 17, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    assertEquals(Typeface.BOLD_ITALIC, EventSounds.textStyle(text))
    assertEquals(Typeface.NORMAL, EventSounds.textStyle("plain"))
  }

  @Test
  fun dialogsAndPopupsAreToldByTheirClass() {
    assertEquals(
      EventSoundsMonitor.Kind.POPUP,
      EventSoundsMonitor.kindOf("android.widget.PopupWindow\$PopupDecorView"),
    )
    assertEquals(
      EventSoundsMonitor.Kind.POPUP,
      EventSoundsMonitor.kindOf("com.android.launcher3.popup.PopupContainerWithArrow"),
    )
    assertEquals(EventSoundsMonitor.Kind.DIALOG, EventSoundsMonitor.kindOf("android.app.AlertDialog"))
    assertEquals(
      EventSoundsMonitor.Kind.DIALOG,
      EventSoundsMonitor.kindOf("androidx.appcompat.app.AlertDialog"),
    )
    assertEquals(EventSoundsMonitor.Kind.OTHER, EventSoundsMonitor.kindOf("android.widget.FrameLayout"))
    assertEquals(
      EventSoundsMonitor.Kind.OTHER,
      EventSoundsMonitor.kindOf("android.inputmethodservice.SoftInputWindow"),
    )
  }

  @Test
  fun popupWindowsAreToldByTheirTitle() {
    assertTrue(EventSoundsMonitor.isPopupTitle("Popup Window", null))
    assertTrue(EventSoundsMonitor.isPopupTitle("نافذة منبثقة", "نافذة منبثقة"))
    assertTrue(EventSoundsMonitor.isPopupTitle("Popup Window", "نافذة منبثقة"))
    assertFalse(EventSoundsMonitor.isPopupTitle("Settings", "Popup Window"))
    assertFalse(EventSoundsMonitor.isPopupTitle(null, "Popup Window"))
    assertFalse(EventSoundsMonitor.isPopupTitle("", ""))
  }

  @Test
  fun aPopupWindowPlaysOpenedWhenAddedAndClosedWhenRemoved() {
    EventSounds.setPlayer { played += it }
    EventSounds.update(
      mapOf("popup_opened" to "/sounds/open.wav", "popup_closed" to "/sounds/close.wav"),
      soundFeedbackOn = true,
    )
    val titles = mapOf(7 to "Popup Window", 8 to "Settings", 9 to "Popup Window")
    val packages = mapOf(7 to "com.android.settings", 9 to "com.example.keyboard")
    val monitor = EventSoundsMonitor(context, { titles[it] }, { packages[it] })
    val resolver = context.contentResolver
    Settings.Secure.putString(
      resolver,
      Settings.Secure.DEFAULT_INPUT_METHOD,
      "com.example.keyboard/.Ime",
    )
    try {
      // The window state event of a pop-up window names only its root view's class.
      monitor.onAccessibilityEvent(windowStateChanged(7, "android.widget.FrameLayout"), null)
      assertEquals(emptyList<Int>(), played)
      monitor.onAccessibilityEvent(windowsChanged(7, AccessibilityEvent.WINDOWS_CHANGE_ADDED), null)
      assertEquals(listOf(R.id.popup_opened), played)
      // Another window, and a pop-up of the keyboard, play nothing.
      monitor.onAccessibilityEvent(windowsChanged(8, AccessibilityEvent.WINDOWS_CHANGE_ADDED), null)
      monitor.onAccessibilityEvent(windowsChanged(9, AccessibilityEvent.WINDOWS_CHANGE_ADDED), null)
      monitor.onAccessibilityEvent(windowsChanged(8, AccessibilityEvent.WINDOWS_CHANGE_REMOVED), null)
      assertEquals(listOf(R.id.popup_opened), played)
      monitor.onAccessibilityEvent(windowsChanged(7, AccessibilityEvent.WINDOWS_CHANGE_REMOVED), null)
      assertEquals(listOf(R.id.popup_opened, R.id.popup_closed), played)
    } finally {
      Settings.Secure.putString(resolver, Settings.Secure.DEFAULT_INPUT_METHOD, null)
    }
  }

  @Test
  fun popupWindowsPlayNothingWithoutPopupSounds() {
    EventSounds.setPlayer { played += it }
    EventSounds.update(mapOf("dialog_opened" to "/sounds/dialog.wav"), soundFeedbackOn = true)
    var looked = false
    val monitor =
      EventSoundsMonitor(
        context,
        {
          looked = true
          "Popup Window"
        },
        { null },
      )
    monitor.onAccessibilityEvent(windowsChanged(7, AccessibilityEvent.WINDOWS_CHANGE_ADDED), null)
    assertFalse(looked)
    assertEquals(emptyList<Int>(), played)
  }

  private fun windowStateChanged(windowId: Int, className: String): AccessibilityEvent =
    AccessibilityEvent.obtain(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED).apply {
      this.className = className
      ReflectionHelpers.setField(this, "mSourceWindowId", windowId)
    }

  private fun windowsChanged(windowId: Int, changes: Int): AccessibilityEvent =
    AccessibilityEvent.obtain(AccessibilityEvent.TYPE_WINDOWS_CHANGED).apply {
      ReflectionHelpers.setField(this, "mSourceWindowId", windowId)
      ReflectionHelpers.callInstanceMethod<Any>(
        this,
        "setWindowChanges",
        ClassParameter.from(Int::class.javaPrimitiveType, changes),
      )
    }

  private fun keyboardSoundsMonitor(keyboardShown: Boolean = true): EventSoundsMonitor {
    // No edit of SandFly's own left from another test.
    EventSounds.takeEdit(Long.MAX_VALUE)
    EventSounds.setPlayer { played += it }
    return EventSoundsMonitor(
      context,
      { null },
      { null },
      keyboardShown = { keyboardShown },
      ownSound = { name -> OWN_SOUNDS.getValue(name) },
    )
  }

  private fun setKeyboardTypingSounds(on: Boolean) {
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .putBoolean(context.getString(R.string.pref_keyboard_typing_sounds_key), on)
      .commit()
  }

  private fun textChanged(before: String, after: String, from: Int, removed: Int, added: Int) =
    AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED).apply {
      fromIndex = from
      removedCount = removed
      addedCount = added
      beforeText = before
      text.add(after)
    }

  @Test
  fun keyboardTypingSounds_playTheBrailleKeyboardSoundForEachKey() {
    setKeyboardTypingSounds(true)
    val monitor = keyboardSoundsMonitor()
    monitor.onAccessibilityEvent(textChanged("", "a", 0, 0, 1), null)
    monitor.onAccessibilityEvent(textChanged("a", "aB", 1, 0, 1), null)
    monitor.onAccessibilityEvent(textChanged("aB", "aB ", 2, 0, 1), null)
    monitor.onAccessibilityEvent(textChanged("aB ", "aB \n", 3, 0, 1), null)
    monitor.onAccessibilityEvent(textChanged("aB \n", "aB ", 3, 1, 0), null)
    assertEquals(listOf(CHARACTER, CHARACTER, SPACE, NEW_LINE, DELETE), played)
  }

  @Test
  fun keyboardTypingSounds_noSoundForWordsOrTextDeletedOrWithoutTheSwitch() {
    val monitor = keyboardSoundsMonitor()
    monitor.onAccessibilityEvent(textChanged("", "a", 0, 0, 1), null)
    setKeyboardTypingSounds(true)
    // A word pasted or replaced, and text deleted at once.
    monitor.onAccessibilityEvent(textChanged("", "hello", 0, 0, 5), null)
    monitor.onAccessibilityEvent(textChanged("hello", "", 0, 5, 0), null)
    assertEquals(emptyList<Int>(), played)
  }

  @Test
  fun keyboardTypingSounds_onlyWhileAnOnScreenKeyboardShows() {
    setKeyboardTypingSounds(true)
    keyboardSoundsMonitor(keyboardShown = false)
      .onAccessibilityEvent(textChanged("", "a", 0, 0, 1), null)
    assertEquals(emptyList<Int>(), played)
  }

  @Test
  fun keyboardTypingSounds_theThemeSoundPlaysInstead() {
    setKeyboardTypingSounds(true)
    EventSounds.update(mapOf("typed_space" to "/sounds/space.wav"), soundFeedbackOn = true)
    val monitor = keyboardSoundsMonitor()
    monitor.onAccessibilityEvent(textChanged("a", "a ", 1, 0, 1), null)
    monitor.onAccessibilityEvent(textChanged("a ", "a b", 2, 0, 1), null)
    assertEquals(listOf(R.id.typed_space, CHARACTER), played)
  }

  private fun passwordEvent(
    addedCount: Int,
    removedCount: Int = 0,
    password: Boolean = true,
  ): AccessibilityEvent =
    AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED).apply {
      isPassword = password
      fromIndex = 1
      this.addedCount = addedCount
      this.removedCount = removedCount
      beforeText = "•"
      text.add("••")
    }

  private fun typed(before: String, after: String, from: Int, removed: Int, added: Int): Int =
    EventSounds.typingSound(before, after, from, removed, added, password = false)

  private companion object {
    const val CHARACTER = 101
    const val SPACE = 102
    const val NEW_LINE = 103
    const val DELETE = 104
    val OWN_SOUNDS =
      mapOf(
        "braille_keyboard_character" to CHARACTER,
        "braille_keyboard_space" to SPACE,
        "braille_keyboard_new_line" to NEW_LINE,
        "braille_keyboard_delete" to DELETE,
      )
  }
}
