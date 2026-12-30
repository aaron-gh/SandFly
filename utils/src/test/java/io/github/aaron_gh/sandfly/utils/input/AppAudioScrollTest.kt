/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.input

import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import io.github.aaron_gh.sandfly.utils.monitor.TouchMonitor
import io.github.aaron_gh.sandfly.utils.monitor.VoiceActionDelegate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * A scroll that an app makes by itself while it records from the microphone outside a call has no
 * scroll sound, as during media (report 1267).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppAudioScrollTest {
  private val context = RuntimeEnvironment.getApplication()
  private val touch = TouchMonitor()
  private val list = AccessibilityNodeInfo.obtain(View(context))
  private var recording = false
  private var heldDown = false
  private var quiet: Boolean? = null

  private val interpreter =
    object : ScrollEventInterpreter(null, touch, false) {
        override fun readSource(event: AccessibilityEvent): AccessibilityNodeInfo = list
      }
      .apply {
        setScrollActorState { null }
        setVoiceActionDelegate(
          object : VoiceActionDelegate {
            override fun isMicrophoneActiveOutsideCall() = recording

            override fun isRecordingHeldDown() = heldDown
          }
        )
        addListener { _, interpretation, _ -> quiet = interpretation.isMediaPlayerAutoScroll }
      }

  private fun touchEvent(type: Int, time: Long) =
    touch.onAccessibilityEvent(AccessibilityEvent.obtain(type).apply { eventTime = time })

  private fun scroll(time: Long): Boolean {
    quiet = null
    interpreter.onAccessibilityEvent(
      AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_SCROLLED).apply {
        eventTime = time
        scrollY = (time / 10).toInt()
        maxScrollY = 10_000
      },
      null,
    )
    return quiet!!
  }

  @Test
  fun appScrollWhileRecordingIsQuiet() {
    recording = true
    assertTrue(scroll(1_000))
    assertTrue(scroll(2_000))
  }

  @Test
  fun appScrollWithNoRecordingPlaysItsSound() {
    assertFalse(scroll(1_000))
  }

  @Test
  fun fingerScrollWhileRecordingPlaysItsSound() {
    recording = true
    touchEvent(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START, 1_000)
    assertFalse(scroll(1_100))
  }

  @Test
  fun scrollWhileTheRecordButtonIsHeldDownIsQuiet() {
    recording = true
    heldDown = true
    touchEvent(AccessibilityEvent.TYPE_TOUCH_INTERACTION_START, 1_000)
    assertTrue(scroll(1_100))
  }
}
