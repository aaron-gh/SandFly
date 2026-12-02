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

package com.google.android.accessibility.talkback.scripting

import android.accessibilityservice.AccessibilityService
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import com.google.android.accessibility.brailleime.keyboardview.AccessibilityOverlayKeyboardView
import com.google.android.accessibility.talkback.Pipeline
import java.lang.reflect.Proxy
import java.util.concurrent.TimeUnit
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScriptOverKeyboardTest {
  class TestService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}
  }

  private val service = Robolectric.setupService(TestService::class.java)
  private val results = mutableListOf<Boolean>()

  @After
  fun takeTouchesAgain() = AccessibilityOverlayKeyboardView.stopAllTouchesPassingThrough()

  @Test
  fun onlyTurnedOnScriptsRunTheirOverKeyboardCommands() {
    val on = script("wispr", enabled = true)
    val off = script("other", enabled = false)
    val scripts = listOf(on, off)

    assertTrue(ScriptStore.runsOverKeyboard(scripts, ScriptCommands.valueOf("wispr", "dictate")))
    assertFalse(ScriptStore.runsOverKeyboard(scripts, ScriptCommands.valueOf("wispr", "plain")))
    assertFalse(ScriptStore.runsOverKeyboard(scripts, ScriptCommands.valueOf("other", "dictate")))
    assertFalse(ScriptStore.runsOverKeyboard(scripts, ScriptCommands.valueOf("wispr", "missing")))
  }

  @Test
  fun touchesPassThroughTheKeyboardUntilTheGestureCompletes() {
    val touch = touch()
    touch.gesture(tap(), overKeyboard = true) { results += it }
    startGestures()

    assertTrue(AccessibilityOverlayKeyboardView.touchesPassThrough())
    shadowOf(service).gesturesDispatched.single().callback().onCompleted(null)
    assertFalse(AccessibilityOverlayKeyboardView.touchesPassThrough())
    assertEquals(listOf(true), results)
  }

  @Test
  fun touchesPassThroughTheKeyboardUntilTheGestureIsCancelled() {
    val touch = touch()
    touch.gesture(tap(), overKeyboard = true) { results += it }
    startGestures()

    shadowOf(service).gesturesDispatched.single().callback().onCancelled(null)
    assertFalse(AccessibilityOverlayKeyboardView.touchesPassThrough())
    assertEquals(listOf(false), results)
  }

  @Test
  fun theKeyboardTakesTouchesAgainWhenTheGestureCantBeDispatched() {
    shadowOf(service).setCanDispatchGestures(false)
    val touch = touch()
    touch.gesture(tap(), overKeyboard = true) { results += it }
    startGestures()

    assertFalse(AccessibilityOverlayKeyboardView.touchesPassThrough())
    assertEquals(listOf(false), results)
  }

  @Test
  fun gesturesOfOtherCommandsAndHooksTypeOnTheKeyboard() {
    val touch = touch()
    touch.gesture(tap(), overKeyboard = false) { results += it }
    startGestures()

    assertFalse(AccessibilityOverlayKeyboardView.touchesPassThrough())
  }

  @Test
  fun closingScriptsTakesTouchesAgainDuringAGesture() {
    val touch = touch()
    touch.gesture(tap(), overKeyboard = true) { results += it }
    startGestures()

    touch.close()
    shadowOf(Looper.getMainLooper()).idle()
    assertFalse(AccessibilityOverlayKeyboardView.touchesPassThrough())
  }

  @Test
  fun anEndingGestureOfOldScriptsLeavesTheNewScriptsGesture() {
    val old = touch()
    val new = touch()
    old.gesture(tap(), overKeyboard = true) { results += it }
    new.gesture(tap(), overKeyboard = true) { results += it }
    startGestures()

    val (oldGesture, newGesture) = shadowOf(service).gesturesDispatched
    oldGesture.callback().onCompleted(null)
    assertTrue(AccessibilityOverlayKeyboardView.touchesPassThrough())
    newGesture.callback().onCompleted(null)
    assertFalse(AccessibilityOverlayKeyboardView.touchesPassThrough())
  }

  @Test
  fun stoppingSandFlyTakesTouchesAgain() {
    val touch = touch()
    touch.gesture(tap(), overKeyboard = true) { results += it }
    startGestures()

    AccessibilityOverlayKeyboardView.stopAllTouchesPassingThrough()
    assertFalse(AccessibilityOverlayKeyboardView.touchesPassThrough())
  }

  private fun touch(): ScriptTouch =
    ScriptTouch(service, ScriptFeedback(service, nothing(), {}, passThroughAlreadyOn()))

  /** Lets the posted gestures start and waits out the pass-through region's delay. */
  private fun startGestures() {
    val looper = shadowOf(Looper.getMainLooper())
    looper.idle()
    looper.idleFor(ScriptTouch.PASS_THROUGH_WAIT_MS, TimeUnit.MILLISECONDS)
  }

  private fun tap(): JSONArray =
    JSONArray().put(
      JSONObject().put("points", JSONArray().put(JSONObject().put("x", 10).put("y", 10)))
    )

  private fun script(id: String, enabled: Boolean): InstalledScript =
    InstalledScript(
      ScriptManifest.parse(
        """{"id":"$id","name":"$id","author":"Me","minApiVersion":1,"testedApiVersion":7,""" +
          """"permissions":["input"],"commands":[{"id":"plain","title":"Plain"},""" +
          """{"id":"dictate","title":"Dictate","overKeyboard":true}]}"""
      ),
      enabled = enabled,
      granted = emptySet(),
      revision = 1,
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
