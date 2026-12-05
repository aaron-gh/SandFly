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
    val actions = HandwritingGestures.read(prefs)
    assertEquals(HandwritingAction.READ_BEFORE_CURSOR, actions[HandwritingGesture.TWO_FINGER_TAP])
    assertEquals(HandwritingAction.SPACE, actions[HandwritingGesture.TWO_FINGER_SWIPE_RIGHT])
    assertEquals(HandwritingAction.DELETE, actions[HandwritingGesture.TWO_FINGER_SWIPE_LEFT])
    assertEquals(HandwritingAction.NEW_LINE, actions[HandwritingGesture.TWO_FINGER_SWIPE_DOWN])
    assertEquals(HandwritingAction.NEXT_READING, actions[HandwritingGesture.TWO_FINGER_SWIPE_UP])
    assertEquals(HandwritingAction.TUTORIAL, actions[HandwritingGesture.THREE_FINGER_TAP])
    assertEquals(HandwritingAction.HIDE, actions[HandwritingGesture.THREE_FINGER_SWIPE_DOWN])
    assertEquals(HandwritingAction.NEXT_KEYBOARD, actions[HandwritingGesture.THREE_FINGER_SWIPE_RIGHT])
    assertEquals(HandwritingAction.PREVIOUS_KEYBOARD, actions[HandwritingGesture.THREE_FINGER_SWIPE_LEFT])
    val others = HandwritingGesture.entries - HandwritingGestures.DEFAULTS.keys
    assertEquals(12, others.size)
    for (gesture in others) {
      assertEquals(gesture.name, HandwritingAction.NONE, actions[gesture])
    }
  }

  @Test
  fun defaultsDoNotWaitForADoubleTap() {
    val actions = HandwritingGestures.read(prefs)
    for (fingers in 2..4) {
      assertFalse(HandwritingGestures.hasMoreTaps(actions, fingers, 1))
    }
  }

  @Test
  fun chosenActionReplacesTheDefault() {
    prefs.edit {
      putString(HandwritingGesture.TWO_FINGER_SWIPE_UP.key, HandwritingAction.PREVIOUS_WORD.value)
      putString(HandwritingGesture.FOUR_FINGER_DOUBLE_TAP.key, HandwritingAction.SELECTION_MODE.value)
      putString(HandwritingGesture.THREE_FINGER_TAP.key, HandwritingAction.NONE.value)
    }
    val actions = HandwritingGestures.read(prefs)
    assertEquals(HandwritingAction.PREVIOUS_WORD, actions[HandwritingGesture.TWO_FINGER_SWIPE_UP])
    assertEquals(HandwritingAction.SELECTION_MODE, actions[HandwritingGesture.FOUR_FINGER_DOUBLE_TAP])
    assertEquals(HandwritingAction.NONE, actions[HandwritingGesture.THREE_FINGER_TAP])
    assertTrue(HandwritingGestures.hasMoreTaps(actions, 4, 1))
    assertFalse(HandwritingGestures.hasMoreTaps(actions, 4, 2))
    assertFalse(HandwritingGestures.hasMoreTaps(actions, 2, 1))
  }

  @Test
  fun unknownStoredActionFallsBackToTheDefault() {
    prefs.edit { putString(HandwritingGesture.TWO_FINGER_SWIPE_RIGHT.key, "removed_action") }
    assertEquals(HandwritingAction.SPACE, HandwritingGestures.read(prefs)[HandwritingGesture.TWO_FINGER_SWIPE_RIGHT])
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
}
