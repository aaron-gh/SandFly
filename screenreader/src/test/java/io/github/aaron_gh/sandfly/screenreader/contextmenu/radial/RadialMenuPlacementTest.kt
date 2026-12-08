/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.screenreader.contextmenu.radial

import org.junit.Assert.assertEquals
import org.junit.Test

class RadialMenuPlacementTest {

  @Test
  fun withoutTouch_middle() {
    assertEquals(1000f, RadialMenuPlacement.centre(null, 2000f, 0f, 0f, 400f), 0f)
  }

  @Test
  fun touchWithRoom_atTouch() {
    assertEquals(600f, RadialMenuPlacement.centre(600f, 2000f, 80f, 120f, 400f), 0f)
  }

  @Test
  fun touchNearStart_keptClearOfStartInset() {
    assertEquals(480f, RadialMenuPlacement.centre(30f, 2000f, 80f, 120f, 400f), 0f)
  }

  @Test
  fun touchNearEnd_keptClearOfEndInset() {
    assertEquals(1480f, RadialMenuPlacement.centre(1990f, 2000f, 80f, 120f, 400f), 0f)
  }

  @Test
  fun touchOffScreen_keptOnScreen() {
    assertEquals(400f, RadialMenuPlacement.centre(-50f, 2000f, 0f, 0f, 400f), 0f)
    assertEquals(1600f, RadialMenuPlacement.centre(2500f, 2000f, 0f, 0f, 400f), 0f)
  }

  @Test
  fun circleJustFits_onlyPlace() {
    assertEquals(450f, RadialMenuPlacement.centre(100f, 1000f, 50f, 150f, 400f), 0f)
  }

  @Test
  fun circleDoesNotFitBetweenInsets_middle() {
    // A watch, whose circle is scaled to the whole screen.
    assertEquals(225f, RadialMenuPlacement.centre(100f, 450f, 10f, 10f, 225f), 0f)
  }

  @Test
  fun notANumber_middle() {
    assertEquals(1000f, RadialMenuPlacement.centre(Float.NaN, 2000f, 0f, 0f, 400f), 0f)
  }
}
