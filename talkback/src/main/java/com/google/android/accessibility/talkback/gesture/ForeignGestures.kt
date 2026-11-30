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

package com.google.android.accessibility.talkback.gesture

import android.accessibilityservice.AccessibilityGestureEvent
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.MotionEvent
import androidx.annotation.RequiresApi
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.TalkBackService
import com.google.android.accessibility.talkback.flags.FeatureFlagReader
import com.google.android.accessibility.utils.Performance.EVENT_ID_UNTRACKED
import com.google.android.accessibility.utils.gestures.GestureManifold
import com.google.common.collect.ImmutableList

/**
 * Recognises SandFly's gestures in touches made somewhere else, such as on another phone under
 * remote control, and runs them as this phone's gestures, with its gesture settings. A single
 * finger held without a gesture explores: [onExplore] gets each place it touches, in pixels of
 * this screen, and null when it lifts. Main thread only. Android 13 and later, like SandFly's own
 * gesture detection.
 */
@RequiresApi(33)
class ForeignGestures(
  private val service: TalkBackService,
  private val onExplore: (Float?, Float?) -> Unit,
) : GestureManifold.Listener {
  private val main = Handler(Looper.getMainLooper())
  private val manifold =
    GestureManifold(
      service,
      this,
      object : GestureManifold.GestureConfigProvider {
        override fun getDoubleTapSlopMultiplier(): Float =
          FeatureFlagReader.gestureDoubleTapSlopMultiplier(service)

        override fun getSpeedUpTouchExploreState(): Boolean =
          FeatureFlagReader.speedUpTouchExploreState(service)

        override fun invalidSwipeGestureEarlyDetection(): Boolean =
          FeatureFlagReader.invalidSwipeGestureEarlyDetection(service)

        override fun useMultipleGestureSet(): Boolean = FeatureFlagReader.useMultipleGestureSet(service)

        override fun enableSplitTapAndHold(): Boolean = FeatureFlagReader.enableSplitTapAndHold(service)
      },
      { _ -> },
      Display.DEFAULT_DISPLAY,
      ImmutableList.copyOf(service.resources.getStringArray(R.array.service_detected_gesture_list)),
    )
  private var exploring = false
  private var completed = false
  private var lastX = 0f
  private var lastY = 0f
  private val startExploring = Runnable {
    if (!completed) {
      exploring = true
      manifold.clear()
      onExplore(lastX, lastY)
    }
  }

  init {
    manifold.setMultiFingerGesturesEnabled(true)
  }

  fun onMotionEvent(event: MotionEvent) {
    lastX = event.x
    lastY = event.y
    when (event.actionMasked) {
      MotionEvent.ACTION_DOWN -> {
        completed = false
        exploring = false
        main.postDelayed(startExploring, EXPLORE_AFTER_MS)
      }
      MotionEvent.ACTION_POINTER_DOWN -> {
        main.removeCallbacks(startExploring)
        if (exploring) {
          exploring = false
          onExplore(null, null)
        }
      }
      MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
        main.removeCallbacks(startExploring)
        if (exploring) {
          exploring = false
          onExplore(null, null)
          return
        }
      }
    }
    if (exploring) {
      if (event.actionMasked == MotionEvent.ACTION_MOVE) onExplore(event.x, event.y)
      return
    }
    manifold.onMotionEvent(EVENT_ID_UNTRACKED, event)
  }

  override fun onGestureStarted(gestureId: Int) {}

  override fun onGestureCompleted(gestureEvent: AccessibilityGestureEvent) {
    completed = true
    main.removeCallbacks(startExploring)
    main.post { service.onGesture(gestureEvent) }
  }

  override fun onGestureCancelled(gestureId: Int) {}

  fun release() {
    main.removeCallbacks(startExploring)
    manifold.clear()
  }

  private companion object {
    // About touch exploration's own delay before a held finger explores.
    const val EXPLORE_AFTER_MS = 200L
  }
}
