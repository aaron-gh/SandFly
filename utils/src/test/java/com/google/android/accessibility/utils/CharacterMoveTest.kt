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

package com.google.android.accessibility.utils

import android.os.Bundle
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A field's cursor move right after a move by character is that move (report #723). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CharacterMoveTest {
  @After
  fun forget() {
    PerformActionUtils.setLastCharacterMove(Long.MIN_VALUE / 2)
  }

  private fun granularity(value: Int) =
    Bundle().apply {
      putInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_MOVEMENT_GRANULARITY_INT, value)
    }

  @Test
  fun nextAndPreviousByCharacter_areCharacterMoves() {
    val character = granularity(AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_CHARACTER)
    assertTrue(
      PerformActionUtils.isCharacterMove(
        AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY,
        character,
      )
    )
    assertTrue(
      PerformActionUtils.isCharacterMove(
        AccessibilityNodeInfoCompat.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY,
        character,
      )
    )
  }

  @Test
  fun otherGranularitiesAndActions_areNotCharacterMoves() {
    assertFalse(
      PerformActionUtils.isCharacterMove(
        AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY,
        granularity(AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD),
      )
    )
    assertFalse(
      PerformActionUtils.isCharacterMove(
        AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY,
        null,
      )
    )
    assertFalse(
      PerformActionUtils.isCharacterMove(
        AccessibilityNodeInfoCompat.ACTION_SET_SELECTION,
        granularity(AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_CHARACTER),
      )
    )
  }

  @Test
  fun cursorMoveSoonAfterTheMove_isTheMove() {
    PerformActionUtils.setLastCharacterMove(10_000)
    assertTrue(PerformActionUtils.isCharacterMoveAt(10_000))
    assertTrue(PerformActionUtils.isCharacterMoveAt(10_040))
    assertTrue(PerformActionUtils.isCharacterMoveAt(11_000))
  }

  @Test
  fun cursorMoveBeforeOrLongAfterTheMove_isNot() {
    PerformActionUtils.setLastCharacterMove(10_000)
    assertFalse(PerformActionUtils.isCharacterMoveAt(9_999))
    assertFalse(PerformActionUtils.isCharacterMoveAt(11_001))
  }

  @Test
  fun withoutAnyMove_noCursorMoveIsOne() {
    assertFalse(PerformActionUtils.isCharacterMoveAt(0))
    assertFalse(PerformActionUtils.isCharacterMoveAt(1_000_000_000))
  }
}
