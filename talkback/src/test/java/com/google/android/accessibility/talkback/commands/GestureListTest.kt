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

package com.google.android.accessibility.talkback.commands

import com.google.android.accessibility.talkback.commands.GestureList.Gesture
import com.google.android.accessibility.talkback.commands.GestureList.Section
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GestureListTest {
  private val unassigned = "UNASSIGNED"

  private val sections =
    listOf(
      Section(
        "One finger",
        listOf(
          Gesture("up", "Swipe up", "PREVIOUS"),
          Gesture("down", "Swipe down", "NEXT"),
          Gesture("up_right", "Swipe up then right", unassigned),
        ),
      ),
      Section(
        "Two fingers",
        listOf(Gesture("2up", "Two-finger swipe up", unassigned)),
      ),
      Section("Three fingers", listOf(Gesture("3up", "Three-finger swipe up", "HOME"))),
    )

  @Test
  fun listsTheGesturesThatRunACommandInTheirSections() {
    val shown = GestureList.inUse(sections, profile = null, unassigned)
    assertEquals(listOf("One finger", "Three fingers"), shown.map { it.title })
    assertEquals(listOf("up", "down"), shown[0].gestures.map { it.baseKey })
    assertEquals("HOME", shown[1].gestures.single().value)
  }

  @Test
  fun theProfileInUseReplacesTheCommandsOfTheGesturesScreen() {
    val profile = mapOf("down" to unassigned, "up_right" to "READ_FROM_TOP", "2up" to "BACK")
    val shown = GestureList.inUse(sections, profile, unassigned)
    assertEquals(
      listOf("up" to "PREVIOUS", "up_right" to "READ_FROM_TOP"),
      shown[0].gestures.map { it.baseKey to it.value },
    )
    assertEquals("BACK", shown[1].gestures.single().value)
    assertEquals(listOf("One finger", "Two fingers", "Three fingers"), shown.map { it.title })
  }

  @Test
  fun appListHasOnlyTheAppsGesturesInTheOrderOfTheGesturesScreen() {
    val app = mapOf("3up" to "BACK", "down" to unassigned, "gone" to "HOME")
    val shown = GestureList.inApp(sections, app)
    assertEquals(listOf("One finger", "Three fingers"), shown.map { it.title })
    assertEquals(listOf(Gesture("down", "Swipe down", unassigned)), shown[0].gestures)
    assertEquals(listOf(Gesture("3up", "Three-finger swipe up", "BACK")), shown[1].gestures)
  }

  @Test
  fun noGesturesGiveAnEmptyList() {
    assertTrue(GestureList.inApp(sections, emptyMap()).isEmpty())
    val none = listOf(Section("One finger", listOf(Gesture("up", "Swipe up", unassigned))))
    assertTrue(GestureList.inUse(none, profile = null, unassigned).isEmpty())
  }
}
