/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.gesture

import android.accessibilityservice.AccessibilityService
import io.github.aaron_gh.sandfly.utils.gestures.GestureManifold

/** Decides which half of the screen a four-finger tap was on. */
object FourFingerTapHalf {
  /**
   * Returns [GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_TOP] when all of [ys], where the fingers
   * went down, are in the top half of a screen [height] pixels high,
   * [GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_BOTTOM] when all are in the bottom half, and
   * [AccessibilityService.GESTURE_4_FINGER_SINGLE_TAP] when the fingers are in both halves.
   */
  @JvmStatic
  fun of(ys: FloatArray, height: Int): Int {
    val middle = height / 2f
    return when {
      ys.isEmpty() -> AccessibilityService.GESTURE_4_FINGER_SINGLE_TAP
      ys.all { it < middle } -> GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_TOP
      ys.none { it < middle } -> GestureManifold.GESTURE_4_FINGER_SINGLE_TAP_BOTTOM
      else -> AccessibilityService.GESTURE_4_FINGER_SINGLE_TAP
    }
  }
}
