/*
 * Copyright 2027 SandFly contributors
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

package io.github.aaron_gh.sandfly.brailleime

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShowAfterHideTest {
  private val app = "io.github.aaron_gh.sandfly"

  @Test
  fun refusesShowInTheSameFieldRightAfterHide() {
    val guard = ShowAfterHide()
    guard.onHidden(1_000, app, 7)
    assertTrue(guard.refuses(1_140, app, 7))
    assertTrue(guard.refuses(1_000 + ShowAfterHide.IGNORE_MS - 1, app, 7))
  }

  @Test
  fun allowsShowLaterOrInAnotherField() {
    val guard = ShowAfterHide()
    guard.onHidden(1_000, app, 7)
    assertFalse(guard.refuses(1_000 + ShowAfterHide.IGNORE_MS, app, 7))
    assertFalse(guard.refuses(1_100, app, 8))
    assertFalse(guard.refuses(1_100, "com.example", 7))
    assertFalse(guard.refuses(900, app, 7))
  }

  @Test
  fun allowsShowWithoutHideOrAfterClear() {
    val guard = ShowAfterHide()
    assertFalse(guard.refuses(1_000, app, 7))
    guard.onHidden(1_000, app, 7)
    guard.clear()
    assertFalse(guard.refuses(1_100, app, 7))
  }
}
