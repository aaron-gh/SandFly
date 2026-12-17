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

package io.github.aaron_gh.sandfly.screenreader.compositor.rule

import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSounds
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * R1103: a quick settings tile takes its new state after the click event and reports it only with
 * a change of its state description, which played no switch sound.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class StateDescriptionSoundTest {
  @Before
  fun setUp() {
    EventSounds.update(
      mapOf(
        "focus_switch_on" to "/sounds/on.wav",
        "focus_switch_off" to "/sounds/off.wav",
        "item_expanded" to "/sounds/expanded.wav",
      ),
      soundFeedbackOn = true,
    )
  }

  @After
  fun tearDown() {
    EventSounds.update(emptyMap(), soundFeedbackOn = true)
  }

  private fun tile(on: Boolean): AccessibilityNodeInfoCompat =
    AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo()).apply {
      className = "android.widget.Switch"
      isCheckable = true
      isChecked = on
      stateDescription = if (on) "On" else "Off"
    }

  private fun changed(types: Int): AccessibilityEvent =
    AccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED).apply {
      contentChangeTypes = types
    }

  private val stateChanged = changed(AccessibilityEvent.CONTENT_CHANGE_TYPE_STATE_DESCRIPTION)

  @Test
  fun tileSwitchedOn_playsSwitchOn() {
    assertEquals(
      R.id.focus_switch_on,
      EventTypeWindowContentChangedFeedbackRule.stateSound(stateChanged, tile(true), "On"),
    )
  }

  @Test
  fun tileSwitchedOff_playsSwitchOff() {
    assertEquals(
      R.id.focus_switch_off,
      EventTypeWindowContentChangedFeedbackRule.stateSound(stateChanged, tile(false), "Off"),
    )
  }

  @Test
  fun descriptionAndStateChangedTogether_playsTheState() {
    val both =
      changed(
        AccessibilityEvent.CONTENT_CHANGE_TYPE_CONTENT_DESCRIPTION or
          AccessibilityEvent.CONTENT_CHANGE_TYPE_STATE_DESCRIPTION
      )
    assertEquals(
      R.id.focus_switch_on,
      EventTypeWindowContentChangedFeedbackRule.stateSound(both, tile(true), "Wi-Fi, On"),
    )
  }

  // Expanded and Collapsed play with the click or the action that expanded the item.
  @Test
  fun expandedItem_playsNothing() {
    val item =
      AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo()).apply {
        addAction(AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_COLLAPSE)
        stateDescription = "Expanded"
      }
    assertEquals(
      -1,
      EventTypeWindowContentChangedFeedbackRule.stateSound(stateChanged, item, "Expanded"),
    )
  }

  @Test
  fun nothingSaid_playsNothing() {
    assertEquals(
      -1,
      EventTypeWindowContentChangedFeedbackRule.stateSound(stateChanged, tile(true), ""),
    )
  }

  @Test
  fun textChange_playsNothing() {
    val text = changed(AccessibilityEvent.CONTENT_CHANGE_TYPE_TEXT)
    assertEquals(
      -1,
      EventTypeWindowContentChangedFeedbackRule.stateSound(text, tile(true), "Connected"),
    )
  }

  @Test
  fun progressBar_playsNothing() {
    val bar =
      AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo()).apply {
        className = "android.widget.ProgressBar"
        stateDescription = "50%"
      }
    assertEquals(-1, EventTypeWindowContentChangedFeedbackRule.stateSound(stateChanged, bar, "50%"))
  }

  @Test
  fun themeWithoutTheSound_playsNothing() {
    EventSounds.update(emptyMap(), soundFeedbackOn = true)
    assertEquals(
      -1,
      EventTypeWindowContentChangedFeedbackRule.stateSound(stateChanged, tile(true), "On"),
    )
  }
}
