/*
 * Copyright 2026 Backtalk contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.screenreader.scripting

import org.junit.Assert.assertEquals
import org.junit.Test

class ScriptItemActionsWaitTest {
  private var now = 1_000L
  private val budget = ScriptItemActions.WaitBudget(50, 300) { now }

  @Test
  fun requestsOfOneGesture_shareTheWait() {
    assertEquals(50, budget.left())
    budget.spend(50)
    now += 60
    assertEquals(0, budget.left())
    now += 10
    budget.spend(0)
    assertEquals(0, budget.left())
  }

  @Test
  fun nextGesture_waitsAgain() {
    budget.left()
    budget.spend(30)
    now += 10
    assertEquals(20, budget.left())
    budget.spend(30)
    now += 300
    assertEquals(50, budget.left())
  }
}
