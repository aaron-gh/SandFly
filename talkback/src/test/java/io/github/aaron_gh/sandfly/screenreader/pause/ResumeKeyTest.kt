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

package com.google.android.accessibility.talkback.pause

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Checks Volume key press to resume (GitHub #328). */
class ResumeKeyTest {

  @Test
  fun unknownOrMissingValueIsThreePressesOfVolumeDown() {
    assertEquals(ResumeKey.VOLUME_DOWN_TRIPLE, ResumeKey.from(null))
    assertEquals(ResumeKey.VOLUME_DOWN_TRIPLE, ResumeKey.from("SOMETHING_ELSE"))
  }

  @Test
  fun storedValuesMapToTheirKeys() {
    assertEquals(ResumeKey.VOLUME_UP_DOUBLE, ResumeKey.from("VOLUME_UP_DOUBLE"))
    assertEquals(KeyEvent.KEYCODE_VOLUME_UP, ResumeKey.VOLUME_UP_LONG.keyCode)
    assertTrue(ResumeKey.VOLUME_UP_LONG.isLongPress)
    assertFalse(ResumeKey.VOLUME_DOWN_DOUBLE.isLongPress)
    assertEquals(ResumeKey.NONE, ResumeKey.from("NONE"))
  }

  @Test
  fun noneNeverMatches_notEvenKeyCodeZero() {
    assertFalse(ResumeKey.NONE.matches(KeyEvent.KEYCODE_UNKNOWN))
    assertFalse(ResumeKey.NONE.matches(KeyEvent.KEYCODE_VOLUME_DOWN))
    assertTrue(ResumeKey.VOLUME_DOWN_TRIPLE.matches(KeyEvent.KEYCODE_VOLUME_DOWN))
    assertFalse(ResumeKey.VOLUME_DOWN_TRIPLE.matches(KeyEvent.KEYCODE_VOLUME_UP))
  }

  @Test
  fun onlyVolumeKeysAreVolumeKeys() {
    assertTrue(ResumeKey.isVolumeKey(KeyEvent.KEYCODE_VOLUME_UP))
    assertTrue(ResumeKey.isVolumeKey(KeyEvent.KEYCODE_VOLUME_DOWN))
    assertFalse(ResumeKey.isVolumeKey(KeyEvent.KEYCODE_UNKNOWN))
    assertFalse(ResumeKey.isVolumeKey(KeyEvent.KEYCODE_VOLUME_MUTE))
  }

  @Test
  fun quickPressesReachTheChosenNumber() {
    val detector = MultiPressDetector(maxGapMs = 300)
    assertFalse(detector.onPress(1000, 2))
    assertTrue(detector.onPress(1200, 2))
    detector.reset()
    assertFalse(detector.onPress(2000, 3))
    assertFalse(detector.onPress(2250, 3))
    assertTrue(detector.onPress(2500, 3))
  }

  @Test
  fun morePressesInTheSeriesDontCount() {
    val detector = MultiPressDetector(maxGapMs = 300)
    assertFalse(detector.onPress(1000, 2))
    assertTrue(detector.onPress(1200, 2))
    assertFalse(detector.onPress(1400, 2))
    assertFalse(detector.onPress(1600, 2))
    // After a gap, a new series counts.
    assertFalse(detector.onPress(2500, 2))
    assertTrue(detector.onPress(2700, 2))
  }

  @Test
  fun noPressesNeverCount() {
    val detector = MultiPressDetector(maxGapMs = 300)
    assertFalse(detector.onPress(1000, 0))
    assertFalse(detector.onPress(1100, 0))
  }

  @Test
  fun aSlowPressStartsAgain() {
    val detector = MultiPressDetector(maxGapMs = 300)
    assertFalse(detector.onPress(1000, 2))
    assertFalse(detector.onPress(2000, 2))
    assertTrue(detector.onPress(2300, 2))
  }

  @Test
  fun resetStartsAgain() {
    val detector = MultiPressDetector(maxGapMs = 300)
    assertFalse(detector.onPress(1000, 2))
    detector.reset()
    assertFalse(detector.onPress(1100, 2))
    assertTrue(detector.onPress(1200, 2))
  }
}
