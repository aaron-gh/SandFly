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

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CurtainWindowMakersTest {
  @Test
  fun oppoRealmeAndOnePlusUseTalkBacksWindow() {
    assertTrue(DimScreenActor.usesTalkBackWindow("OnePlus", "OnePlus"))
    assertTrue(DimScreenActor.usesTalkBackWindow("OPPO", "OPPO"))
    assertTrue(DimScreenActor.usesTalkBackWindow("realme", "realme"))
    // Some realme and OnePlus phones report OPPO as the maker and their own name as the brand.
    assertTrue(DimScreenActor.usesTalkBackWindow("OPPO", "realme"))
    assertTrue(DimScreenActor.usesTalkBackWindow(" Oneplus ", null))
  }

  @Test
  fun otherPhonesKeepTheFullCurtain() {
    assertFalse(DimScreenActor.usesTalkBackWindow("samsung", "samsung"))
    assertFalse(DimScreenActor.usesTalkBackWindow("Google", "google"))
    assertFalse(DimScreenActor.usesTalkBackWindow("vivo", "vivo"))
    assertFalse(DimScreenActor.usesTalkBackWindow(null, null))
  }
}
