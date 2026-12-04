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

package io.github.aaron_gh.sandfly.utils.output

import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EngineCallsTest {
  private var stuck = 0
  private val calls = EngineCalls(stuckMs = 300) { stuck++ }
  private val made = java.util.Collections.synchronizedList(mutableListOf<String>())
  private val engineAnswers = CountDownLatch(1)

  @After
  fun tearDown() {
    engineAnswers.countDown()
    calls.shutdown()
  }

  private fun speak(text: String, onDropped: (() -> Unit)? = null) =
    calls.call(LIMIT_MS, "late", keep = true, replaceable = true, onDropped = onDropped) {
      made.add(text)
      "said"
    }

  /** Leaves the engine in a call that it doesn't answer until [engineAnswers]. */
  private fun hang() {
    calls.call(LIMIT_MS, Unit, keep = true) { engineAnswers.await() }
  }

  private fun answerAndFinish() {
    engineAnswers.countDown()
    calls.call(5_000, Unit) {}
  }

  @Test
  fun aCallGivesItsResultInOrder() {
    assertEquals("said", speak("one"))
    assertEquals("said", speak("two"))
    assertEquals(listOf("one", "two"), made)
  }

  @Test(expected = IllegalArgumentException::class)
  fun aCallThrowsWhatTheEngineThrows() {
    calls.call(LIMIT_MS, Unit) { throw IllegalArgumentException() }
  }

  @Test
  fun aCallMadeByTheEngineThreadRunsAtOnce() {
    assertEquals("said", calls.call(LIMIT_MS, "late") { speak("inner") })
  }

  @Test
  fun anEngineThatDoesNotAnswerHoldsUpTheCallerOnceOnly() {
    hang()
    val start = System.nanoTime()
    repeat(20) { assertEquals("late", speak("speech $it")) }
    assertTrue(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start) < LIMIT_MS * 3)
    answerAndFinish()
    assertEquals(20, made.size)
  }

  @Test
  fun speechReplacedBeforeTheEngineAnswersIsDroppedAndReported() {
    hang()
    var dropped = 0
    speak("old") { dropped++ }
    calls.dropReplaced()
    speak("new") { dropped++ }
    answerAndFinish()
    assertEquals(listOf("new"), made)
    assertEquals(1, dropped)
  }

  @Test
  fun aSettingThatIsNotAnsweredInTimeIsNotMadeLater() {
    hang()
    assertNull(calls.call(LIMIT_MS, null) { made.add("voice") })
    answerAndFinish()
    assertTrue(made.isEmpty())
  }

  @Test
  fun tooManyWaitingCallsAreDropped() {
    hang()
    var dropped = 0
    repeat(150) { speak("$it") { dropped++ } }
    assertTrue(dropped > 0)
  }

  @Test
  fun anEngineStuckInOneCallIsReportedOnce() {
    hang()
    speak("soon")
    assertEquals(0, stuck)
    Thread.sleep(300)
    speak("later")
    speak("much later")
    assertEquals(1, stuck)
  }

  private companion object {
    const val LIMIT_MS = 100L
  }
}
