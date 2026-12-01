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

package com.google.android.accessibility.talkback.recognition

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveTorchTest {
  @Test fun darkBelowTenLux() {
    assertTrue(LiveTorch.isDark(0f, dark = false))
    assertTrue(LiveTorch.isDark(9.9f, dark = false))
    assertFalse(LiveTorch.isDark(10f, dark = false))
    assertFalse(LiveTorch.isDark(30f, dark = false))
  }

  @Test fun staysDarkUntilFiftyLux() {
    assertTrue(LiveTorch.isDark(10f, dark = true))
    assertTrue(LiveTorch.isDark(49.9f, dark = true))
    assertFalse(LiveTorch.isDark(50f, dark = true))
    assertFalse(LiveTorch.isDark(1_000f, dark = true))
  }

  @Test fun readingsBetweenTheLimitsKeepTheState() {
    var dark = false
    for (lux in floatArrayOf(30f, 5f, 30f, 45f, 20f)) dark = LiveTorch.isDark(lux, dark)
    assertTrue(dark)
    for (lux in floatArrayOf(60f, 30f, 12f)) dark = LiveTorch.isDark(lux, dark)
    assertFalse(dark)
  }

  @Test fun lightModesStopTheAutomaticTorch() {
    assertTrue(LiveTorch.allowsAuto(emptySet()))
    assertTrue(LiveTorch.allowsAuto(setOf(RecognitionMode.SCENES, RecognitionMode.TEXT)))
    assertFalse(LiveTorch.allowsAuto(setOf(RecognitionMode.SCENES, RecognitionMode.LIGHT)))
    assertFalse(LiveTorch.allowsAuto(setOf(RecognitionMode.LIGHT_TONE)))
  }

  @Test fun handSettingWinsOverTheLightSensor() {
    assertTrue(LiveTorch.isLit(manual = true, auto = false, dark = false))
    assertFalse(LiveTorch.isLit(manual = false, auto = true, dark = true))
    assertTrue(LiveTorch.isLit(manual = null, auto = true, dark = true))
    assertFalse(LiveTorch.isLit(manual = null, auto = true, dark = false))
    assertFalse(LiveTorch.isLit(manual = null, auto = false, dark = true))
  }
}
