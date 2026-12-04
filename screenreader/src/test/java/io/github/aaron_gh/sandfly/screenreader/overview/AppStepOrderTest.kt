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

package io.github.aaron_gh.sandfly.screenreader.overview

import android.os.Process
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppStepOrderTest {
  private val order = AppStepOrder()
  private val late = AppStepOrder.OPENING_MS

  private fun task(id: Int, packageName: String) =
    RecentTask(
      id = id,
      packageName = packageName,
      component = null,
      user = Process.myUserHandle(),
      appLabel = packageName,
      title = null,
    )

  private val a = task(1, "a")
  private val b = task(2, "b")
  private val c = task(3, "c")
  private val d = task(4, "d")

  /** Steps from a to b to c, which leaves the system's tasks in the order c, b, a, d. */
  private fun stepBackTwice() {
    order.start(listOf(a, b, c, d), index = 0, front = listOf("a"))
    order.onStep(b, now = 0)
    order.onAppShown("b", home = false, now = 100)
    order.onStep(c, now = 3_000)
    order.onAppShown("c", home = false, now = 3_100)
  }

  @Test
  fun stepsKeepTheOrderTheyStartedWith() {
    stepBackTwice()
    val sequence = order.sequence(listOf(c, b, a, d))
    assertEquals(listOf(a, b, c, d), sequence)
    assertEquals(2, order.currentIndex(sequence))
    assertTrue(order.continues(listOf("c"), now = 1_000_000))
  }

  @Test
  fun homeEndsTheStepsWithTheFrontAppOnTop() {
    stepBackTwice()
    order.onAppShown("launcher", home = true, now = 3_200)
    assertFalse(order.continues(listOf("launcher"), now = 3_300))
    assertFalse(order.continues(listOf("c"), now = 3_300))
    assertEquals(listOf(c, a, b, d), order.settled(listOf(c, b, a, d)))
  }

  @Test
  fun anotherAppEndsTheSteps() {
    stepBackTwice()
    order.onAppShown("d", home = false, now = 3_000 + late)
    assertFalse(order.continues(listOf("d"), now = 10_000))
    assertEquals(listOf(d, c, a, b), order.settled(listOf(d, c, b, a)))
  }

  @Test
  fun anAppUsedAfterTheStepsKeepsItsNewPlace() {
    stepBackTwice()
    order.onAppShown("b", home = false, now = 3_000 + late)
    order.onAppShown("c", home = false, now = 20_000)
    assertEquals(listOf(c, b, a, d), order.settled(listOf(c, b, a, d)))
  }

  @Test
  fun appsShownByTheOpenedAppArePartOfTheStep() {
    order.start(listOf(a, b, c), index = 0, front = listOf("a"))
    order.onStep(b, now = 0)
    order.onAppShown("browser", home = false, now = late - 1)
    assertTrue(order.continues(listOf("browser"), now = 60_000))
  }

  @Test
  fun aClosedCurrentAppLeavesTheTasksAsTheyAre() {
    stepBackTwice()
    order.end()
    assertEquals(listOf(b, a, d), order.settled(listOf(b, a, d)))
  }

  @Test
  fun withoutSteps_theTasksStayAsTheyAre() {
    assertEquals(listOf(c, a, b), order.settled(listOf(c, a, b)))
  }

  @Test
  fun clear_forgetsTheOrder() {
    stepBackTwice()
    order.clear()
    assertEquals(listOf(c, b, a, d), order.settled(listOf(c, b, a, d)))
    assertFalse(order.continues(listOf("c"), now = 3_200))
  }
}
