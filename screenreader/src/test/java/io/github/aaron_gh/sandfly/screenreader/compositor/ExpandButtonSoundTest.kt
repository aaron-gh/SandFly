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

import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSounds
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * R1103: the expand button of a notification is a plain button. The notification above it has the
 * Expand or Collapse action, so a click on the button played no Expanded or Collapsed sound.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExpandButtonSoundTest {
  @Before
  fun setUp() {
    EventSounds.update(
      mapOf("item_expanded" to "/sounds/expanded.wav", "item_collapsed" to "/sounds/collapsed.wav"),
      soundFeedbackOn = true,
    )
  }

  @After
  fun tearDown() {
    EventSounds.update(emptyMap(), soundFeedbackOn = true)
  }

  private fun node(vararg actions: AccessibilityActionCompat): AccessibilityNodeInfoCompat =
    AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo()).apply { actions.forEach(::addAction) }

  @Test
  fun expandedState_followsTheActions() {
    assertEquals(false, ClickFeedback.expandedState(node(AccessibilityActionCompat.ACTION_EXPAND)))
    assertEquals(true, ClickFeedback.expandedState(node(AccessibilityActionCompat.ACTION_COLLAPSE)))
    assertNull(ClickFeedback.expandedState(node(AccessibilityActionCompat.ACTION_CLICK)))
    assertNull(
      ClickFeedback.expandedState(
        node(AccessibilityActionCompat.ACTION_EXPAND, AccessibilityActionCompat.ACTION_COLLAPSE)
      )
    )
  }

  @Test
  fun notificationExpanded_playsExpanded() {
    assertEquals(R.id.item_expanded, ClickFeedback.expandSound(false, true))
  }

  @Test
  fun notificationCollapsed_playsCollapsed() {
    assertEquals(R.id.item_collapsed, ClickFeedback.expandSound(true, false))
  }

  // Such as a notification's reply button, or a notification that the click removed.
  @Test
  fun unchangedOrUnknown_playsNothing() {
    assertEquals(-1, ClickFeedback.expandSound(false, false))
    assertEquals(-1, ClickFeedback.expandSound(true, true))
    assertEquals(-1, ClickFeedback.expandSound(null, true))
    assertEquals(-1, ClickFeedback.expandSound(false, null))
  }

  @Test
  fun themeWithoutTheSounds_playsNothing() {
    EventSounds.update(emptyMap(), soundFeedbackOn = true)
    assertEquals(-1, ClickFeedback.expandSound(false, true))
  }
}
