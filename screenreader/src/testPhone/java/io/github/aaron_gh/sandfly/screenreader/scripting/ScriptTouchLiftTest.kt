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

package io.github.aaron_gh.sandfly.screenreader.scripting

import android.accessibilityservice.AccessibilityService
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.macros.PassThroughTouch
import java.lang.reflect.Proxy
import java.util.concurrent.TimeUnit
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Script touches start only once the finger of a hold gesture is off the screen. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScriptTouchLiftTest {
  class TestService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}
  }

  private val service = Robolectric.setupService(TestService::class.java)
  private val results = mutableListOf<Boolean>()
  private var fingerDown = true
  private val touch =
    ScriptTouch(service, ScriptFeedback(service, nothing(), {}, passThroughAlreadyOn())) { fingerDown }

  @Test
  fun noGestureWhileTheFingerIsDown() {
    touch.gesture(tap(), overKeyboard = false) { results += it }
    advance(2_000)

    assertTrue(shadowOf(service).gesturesDispatched.isEmpty())
    assertTrue(results.isEmpty())
  }

  @Test
  fun gestureStartsOnceTheFingerLifts() {
    touch.gesture(tap(), overKeyboard = false) { results += it }
    advance(1_000)
    fingerDown = false
    advance(PassThroughTouch.LIFT_POLL_MS + ScriptTouch.PASS_THROUGH_WAIT_MS)

    shadowOf(service).gesturesDispatched.single().callback().onCompleted(null)
    assertEquals(listOf(true), results)
  }

  @Test
  fun gestureWithNoFingerDownStartsAtOnce() {
    fingerDown = false
    touch.gesture(tap(), overKeyboard = false) { results += it }
    advance(ScriptTouch.PASS_THROUGH_WAIT_MS)

    assertEquals(1, shadowOf(service).gesturesDispatched.size)
  }

  @Test
  fun gestureIsGivenUpWhenTheFingerStaysDown() {
    touch.gesture(tap(), overKeyboard = false) { results += it }
    advance(PassThroughTouch.MAX_LIFT_WAIT_MS + PassThroughTouch.LIFT_POLL_MS)
    fingerDown = false
    advance(1_000)

    assertTrue(shadowOf(service).gesturesDispatched.isEmpty())
    assertEquals(listOf(false), results)
  }

  @Test
  fun waitingStopsWhenScriptsAreOff() {
    touch.gesture(tap(), overKeyboard = false) { results += it }
    advance(500)
    touch.close()
    advance(PassThroughTouch.LIFT_POLL_MS + ScriptTouch.PASS_THROUGH_WAIT_MS)

    assertTrue(shadowOf(service).gesturesDispatched.isEmpty())
    assertEquals(listOf(false), results)
  }

  private fun advance(ms: Long) {
    val looper = shadowOf(Looper.getMainLooper())
    looper.idle()
    looper.idleFor(ms, TimeUnit.MILLISECONDS)
  }

  private fun tap(): JSONArray =
    JSONArray().put(
      JSONObject().put("points", JSONArray().put(JSONObject().put("x", 10).put("y", 10)))
    )

  /** Services that say the screen already passes touches through, so the test owns no region. */
  private fun passThroughAlreadyOn(): ScriptServices =
    Proxy.newProxyInstance(javaClass.classLoader, arrayOf(ScriptServices::class.java)) { _, method, _ ->
      if (method.returnType == Boolean::class.javaPrimitiveType) true else null
    } as ScriptServices

  private fun nothing(): Pipeline.FeedbackReturner =
    Proxy.newProxyInstance(javaClass.classLoader, arrayOf(Pipeline.FeedbackReturner::class.java)) { _, method, _ ->
      if (method.returnType == Boolean::class.javaPrimitiveType) true else null
    } as Pipeline.FeedbackReturner
}
