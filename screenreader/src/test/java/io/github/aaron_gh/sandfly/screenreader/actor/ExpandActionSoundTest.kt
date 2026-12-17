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

package io.github.aaron_gh.sandfly.screenreader.actor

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
 * R1103: expanding or collapsing a notification with the actions menu sends no click event, so the
 * Expanded and Collapsed sounds didn't play.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExpandActionSoundTest {
  private val played = ArrayList<Int>()

  @Before
  fun setUp() {
    EventSounds.setPlayer { played += it }
    EventSounds.update(
      mapOf("item_expanded" to "/sounds/expanded.wav", "item_collapsed" to "/sounds/collapsed.wav"),
      soundFeedbackOn = true,
    )
  }

  @After
  fun tearDown() {
    EventSounds.update(emptyMap(), soundFeedbackOn = true)
    EventSounds.setPlayer(null)
  }

  @Test
  fun expandAndCollapse_playTheirSounds() {
    NodeActionPerformer.playStateSound(AccessibilityNodeInfoCompat.ACTION_EXPAND)
    NodeActionPerformer.playStateSound(AccessibilityNodeInfoCompat.ACTION_COLLAPSE)
    assertEquals(listOf(R.id.item_expanded, R.id.item_collapsed), played)
  }

  @Test
  fun otherActions_playNothing() {
    NodeActionPerformer.playStateSound(AccessibilityNodeInfoCompat.ACTION_CLICK)
    NodeActionPerformer.playStateSound(AccessibilityNodeInfoCompat.ACTION_DISMISS)
    NodeActionPerformer.playStateSound(AccessibilityNodeInfoCompat.ACTION_SCROLL_FORWARD)
    assertEquals(emptyList<Int>(), played)
  }

  @Test
  fun themeWithoutTheSounds_playsNothing() {
    EventSounds.update(emptyMap(), soundFeedbackOn = true)
    NodeActionPerformer.playStateSound(AccessibilityNodeInfoCompat.ACTION_EXPAND)
    assertEquals(emptyList<Int>(), played)
  }
}
