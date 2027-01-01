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

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser

/** The gestures of the handwriting keyboard, their default actions and their settings. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HandwritingGesturesTest {
  private lateinit var context: Context
  private lateinit var prefs: SharedPreferences

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    prefs = SharedPreferencesUtils.getSharedPreferences(context)
    prefs.edit { clear() }
  }

  @Test
  fun defaultsAreTheGesturesTheKeyboardHadBefore() {
    val bindings = HandwritingGestures.read(prefs)
    assertEquals(action(HandwritingAction.READ_BEFORE_CURSOR), bindings[HandwritingGesture.TWO_FINGER_TAP])
    assertEquals(action(HandwritingAction.SPACE), bindings[HandwritingGesture.TWO_FINGER_SWIPE_RIGHT])
    assertEquals(action(HandwritingAction.DELETE), bindings[HandwritingGesture.TWO_FINGER_SWIPE_LEFT])
    assertEquals(action(HandwritingAction.NEW_LINE), bindings[HandwritingGesture.TWO_FINGER_SWIPE_DOWN])
    assertEquals(action(HandwritingAction.NEXT_READING), bindings[HandwritingGesture.TWO_FINGER_SWIPE_UP])
    assertEquals(action(HandwritingAction.TUTORIAL), bindings[HandwritingGesture.THREE_FINGER_TAP])
    assertEquals(action(HandwritingAction.HIDE), bindings[HandwritingGesture.THREE_FINGER_SWIPE_DOWN])
    assertEquals(action(HandwritingAction.NEXT_KEYBOARD), bindings[HandwritingGesture.THREE_FINGER_SWIPE_RIGHT])
    assertEquals(action(HandwritingAction.PREVIOUS_KEYBOARD), bindings[HandwritingGesture.THREE_FINGER_SWIPE_LEFT])
    val others = HandwritingGesture.entries - HandwritingGestures.DEFAULTS.keys
    assertEquals(12, others.size)
    for (gesture in others) {
      assertEquals(gesture.name, action(HandwritingAction.NONE), bindings[gesture])
    }
    assertEquals(HandwritingGestures.defaults(), bindings)
  }

  @Test
  fun defaultsDoNotWaitForADoubleTap() {
    val bindings = HandwritingGestures.read(prefs)
    for (fingers in 2..4) {
      assertFalse(HandwritingGestures.hasMoreTaps(bindings, fingers, 1))
    }
  }

  @Test
  fun chosenActionReplacesTheDefault() {
    prefs.edit {
      putString(HandwritingGesture.TWO_FINGER_SWIPE_UP.key, HandwritingAction.PREVIOUS_WORD.value)
      putString(HandwritingGesture.FOUR_FINGER_DOUBLE_TAP.key, HandwritingAction.SELECTION_MODE.value)
      putString(HandwritingGesture.THREE_FINGER_TAP.key, HandwritingAction.NONE.value)
    }
    val bindings = HandwritingGestures.read(prefs)
    assertEquals(action(HandwritingAction.PREVIOUS_WORD), bindings[HandwritingGesture.TWO_FINGER_SWIPE_UP])
    assertEquals(action(HandwritingAction.SELECTION_MODE), bindings[HandwritingGesture.FOUR_FINGER_DOUBLE_TAP])
    assertEquals(action(HandwritingAction.NONE), bindings[HandwritingGesture.THREE_FINGER_TAP])
    assertTrue(HandwritingGestures.hasMoreTaps(bindings, 4, 1))
    assertFalse(HandwritingGestures.hasMoreTaps(bindings, 4, 2))
    assertFalse(HandwritingGestures.hasMoreTaps(bindings, 2, 1))
  }

  @Test
  fun unknownStoredActionFallsBackToTheDefault() {
    prefs.edit { putString(HandwritingGesture.TWO_FINGER_SWIPE_RIGHT.key, "removed_action") }
    assertEquals(
      action(HandwritingAction.SPACE),
      HandwritingGestures.read(prefs)[HandwritingGesture.TWO_FINGER_SWIPE_RIGHT],
    )
  }

  @Test
  fun commandIsStoredWithItsPrefixAndReadBack() {
    val next = context.getString(R.string.shortcut_value_next_by_navigation_setting)
    val command = HandwritingBinding.Command(next)
    assertEquals("command:$next", command.stored)
    HandwritingGestures.write(prefs, HandwritingGesture.TWO_FINGER_SWIPE_UP, command)
    assertEquals("command:$next", prefs.getString(HandwritingGesture.TWO_FINGER_SWIPE_UP.key, null))
    assertEquals(command, HandwritingGestures.read(prefs, HandwritingGesture.TWO_FINGER_SWIPE_UP))
    // The other gestures keep their defaults.
    assertEquals(action(HandwritingAction.NEW_LINE), HandwritingGestures.read(prefs)[HandwritingGesture.TWO_FINGER_SWIPE_DOWN])
  }

  @Test
  fun actionWrittenIsReadBack() {
    HandwritingGestures.write(prefs, HandwritingGesture.FOUR_FINGER_SWIPE_LEFT, action(HandwritingAction.END_OF_TEXT))
    assertEquals("end_of_text", prefs.getString(HandwritingGesture.FOUR_FINGER_SWIPE_LEFT.key, null))
    assertEquals(action(HandwritingAction.END_OF_TEXT), HandwritingGestures.read(prefs, HandwritingGesture.FOUR_FINGER_SWIPE_LEFT))
  }

  @Test
  fun storedValuesMapToBindings() {
    assertEquals(action(HandwritingAction.SPACE), HandwritingBinding.fromStored("space"))
    assertEquals(HandwritingBinding.Command("NEXT_GRANULARITY"), HandwritingBinding.fromStored("command:NEXT_GRANULARITY"))
    // The value after the prefix is kept whole, even with another colon.
    assertEquals(HandwritingBinding.Command("script:a:b"), HandwritingBinding.fromStored("command:script:a:b"))
    assertNull(HandwritingBinding.fromStored(null))
    assertNull(HandwritingBinding.fromStored("command:"))
    assertNull(HandwritingBinding.fromStored("removed_action"))
    // No action value looks like a command.
    for (action in HandwritingAction.entries) {
      assertFalse(action.value.startsWith(HandwritingBinding.COMMAND_PREFIX))
    }
  }

  @Test
  fun commandOnDoubleTapMakesATapWait() {
    HandwritingGestures.write(
      prefs,
      HandwritingGesture.THREE_FINGER_DOUBLE_TAP,
      HandwritingBinding.Command(context.getString(R.string.shortcut_value_select_next_setting)),
    )
    val bindings = HandwritingGestures.read(prefs)
    assertTrue(HandwritingGestures.hasMoreTaps(bindings, 3, 1))
    assertFalse(HandwritingGestures.hasMoreTaps(bindings, 2, 1))
    assertFalse(bindings[HandwritingGesture.THREE_FINGER_DOUBLE_TAP]!!.isNone)
    assertTrue(bindings[HandwritingGesture.FOUR_FINGER_TAP]!!.isNone)
  }

  @Test
  fun gesturesOfACommandAreThoseThatRunIt() {
    val next = context.getString(R.string.shortcut_value_next_by_navigation_setting)
    val previous = context.getString(R.string.shortcut_value_previous_by_navigation_setting)
    assertEquals(emptyList<HandwritingGesture>(), HandwritingGestures.gesturesOf(prefs, next))
    HandwritingGestures.write(prefs, HandwritingGesture.FOUR_FINGER_SWIPE_DOWN, HandwritingBinding.Command(next))
    HandwritingGestures.write(prefs, HandwritingGesture.TWO_FINGER_DOUBLE_TAP, HandwritingBinding.Command(next))
    HandwritingGestures.write(prefs, HandwritingGesture.FOUR_FINGER_SWIPE_UP, HandwritingBinding.Command(previous))
    assertEquals(
      listOf(HandwritingGesture.TWO_FINGER_DOUBLE_TAP, HandwritingGesture.FOUR_FINGER_SWIPE_DOWN),
      HandwritingGestures.gesturesOf(prefs, next),
    )
    assertEquals(listOf(HandwritingGesture.FOUR_FINGER_SWIPE_UP), HandwritingGestures.gesturesOf(prefs, previous))
    // Removing the setting gives the gesture its default action back.
    prefs.edit { remove(HandwritingGesture.FOUR_FINGER_SWIPE_DOWN.key) }
    assertEquals(listOf(HandwritingGesture.TWO_FINGER_DOUBLE_TAP), HandwritingGestures.gesturesOf(prefs, next))
    assertEquals(action(HandwritingAction.NONE), HandwritingGestures.read(prefs, HandwritingGesture.FOUR_FINGER_SWIPE_DOWN))
  }

  @Test
  fun everyGestureIsFoundByItsFingersAndTapsOrDirection() {
    for (gesture in HandwritingGesture.entries) {
      val found =
        gesture.direction?.let { HandwritingGesture.swipe(gesture.fingers, it) }
          ?: HandwritingGesture.tap(gesture.fingers, gesture.taps)
      assertEquals(gesture, found)
    }
    assertEquals(null, HandwritingGesture.tap(5, 1))
    assertEquals(null, HandwritingGesture.tap(2, 4))
  }

  @Test
  fun actionListHasEveryActionInOrder() {
    val values = context.resources.getStringArray(R.array.pref_handwriting_gesture_action_values)
    val entries = context.resources.getStringArray(R.array.pref_handwriting_gesture_action_entries)
    assertEquals(HandwritingAction.entries.map { it.value }, values.toList())
    assertEquals(HandwritingAction.entries.map { context.getString(it.title) }, entries.toList())
  }

  @Test
  fun settingsScreenHasEveryGestureWithItsDefault() {
    val defaults = mutableMapOf<String, String>()
    val parser = context.resources.getXml(R.xml.handwriting_gestures_preferences)
    val android = "http://schemas.android.com/apk/res/android"
    while (parser.next() != XmlPullParser.END_DOCUMENT) {
      if (parser.eventType != XmlPullParser.START_TAG || parser.name == "PreferenceScreen") continue
      defaults[parser.getAttributeValue(android, "key")] = parser.getAttributeValue(android, "defaultValue")
    }
    parser.close()
    assertEquals(
      HandwritingGesture.entries.associate { it.key to HandwritingGestures.defaultAction(it).value },
      defaults,
    )
  }

  private fun action(action: HandwritingAction): HandwritingBinding = HandwritingBinding.Action(action)
}
