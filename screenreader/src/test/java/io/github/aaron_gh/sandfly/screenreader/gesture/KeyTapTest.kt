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

package io.github.aaron_gh.sandfly.screenreader.gesture

import org.junit.Assert.assertEquals
import org.junit.Test

class KeyTapTest {
  @Test
  fun duration_keepsTheTouchLength() {
    assertEquals(70L, KeyTap.duration(70L, 100L))
  }

  @Test
  fun duration_atLeastTheShortestTap() {
    assertEquals(KeyTap.MIN_TAP_MS, KeyTap.duration(5L, 100L))
  }

  @Test
  fun duration_atMostTheTapTimeout() {
    assertEquals(100L, KeyTap.duration(400L, 100L))
  }

  @Test
  fun duration_shortTapTimeoutKeepsTheShortestTap() {
    assertEquals(KeyTap.MIN_TAP_MS, KeyTap.duration(400L, 10L))
  }
}
