/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.math

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.utils.output.SpeechController
import io.github.aaron_gh.sandfly.utils.Performance
import io.github.aaron_gh.sandfly.utils.math.MathNavigator
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem

/**
 * The math explorer: moves through the parts of the equation in the focused item. Swipe right and
 * left move between the items on one level, swipe down moves into an item, such as a fraction's
 * numerator, swipe up moves back out, and double tap reads the whole equation. Any other gesture,
 * or focus moving to another item, ends it.
 */
object MathExplorer {
  private var navigator: MathNavigator? = null
  private var source: AccessibilityNodeInfoCompat? = null

  @JvmStatic val isActive: Boolean
    get() = navigator != null

  /** Starts exploring the math of [node]. Returns false, after saying so, when it has none. */
  @JvmStatic
  fun start(service: AccessibilityService, node: AccessibilityNodeInfoCompat?): Boolean {
    val math = node?.let { MathReading.mathOf(it) }
    if (node == null || math == null) {
      speak(service.getString(R.string.math_none))
      return false
    }
    val explorer = MathNavigator(service, math)
    navigator = explorer
    source = AccessibilityNodeInfoCompat.obtain(node)
    speak(service.getString(R.string.math_explorer_started, explorer.speakCurrent()))
    return true
  }

  @JvmStatic
  fun stop() {
    navigator = null
    source = null
  }

  /** Handles [gestureId] while exploring. Returns false for gestures it leaves to SandFly. */
  @JvmStatic
  fun onGesture(service: AccessibilityService, gestureId: Int): Boolean {
    val explorer = navigator ?: return false
    if (!stillFocused(service)) {
      stop()
      return false
    }
    when (gestureId) {
      AccessibilityService.GESTURE_SWIPE_RIGHT -> explorer.next()
      AccessibilityService.GESTURE_SWIPE_LEFT -> explorer.previous()
      AccessibilityService.GESTURE_SWIPE_DOWN -> explorer.down()
      AccessibilityService.GESTURE_SWIPE_UP -> explorer.up()
      AccessibilityService.GESTURE_DOUBLE_TAP -> {
        speak(explorer.speakAll())
        return true
      }
      else -> {
        stop()
        speak(service.getString(R.string.math_explorer_stopped))
        return false
      }
    }
    // At an end, the current part is read again.
    speak(explorer.speakCurrent())
    return true
  }

  /** Whether accessibility focus is still on the item being explored. */
  private fun stillFocused(service: AccessibilityService): Boolean {
    val focused =
      try {
        service.findFocus(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY)
      } catch (e: RuntimeException) {
        null
      } ?: return false
    return AccessibilityNodeInfoCompat.wrap(focused) == source
  }

  private fun speak(text: CharSequence) {
    SandFlyService.getInstance()
      ?.speechController
      ?.speak(
        text,
        Performance.EVENT_ID_UNTRACKED,
        SpeechController.SpeakOptions.create()
          .setFlags(FeedbackItem.FLAG_FORCE_FEEDBACK_ALL)
          .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT),
      )
  }
}
