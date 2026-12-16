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

package io.github.aaron_gh.sandfly.screenreader.trainer

import android.view.MotionEvent
import io.github.aaron_gh.sandfly.screenreader.gesture.EdgeSwipeTracker.MenuEdge

/**
 * What the service tells the gesture trainer and Perform gesture ([GestureCapture]), which run in
 * the service's process: every touch on the screen and every gesture recognized, while one of them
 * waits for gestures. Calls are on the main thread, except [recognizes].
 */
object GestureTrainerHooks {
  interface Listener {
    /** The gesture being practised, which is recognized as if it had a command. */
    val practisedGestureId: Int

    fun onTouch(event: MotionEvent)

    /** The touch interaction ended, also one whose motion events stopped coming to the service. */
    fun onTouchInteractionEnded(timeMs: Long, explored: Boolean) {}

    /** Returns true to take the gesture, so that its command isn't performed. */
    fun onGesture(gestureId: Int): Boolean

    /**
     * Whether [gestureId] is recognized as if it had a command: the practised gesture by default.
     * Called also off the main thread.
     */
    fun recognizes(gestureId: Int): Boolean = gestureId == practisedGestureId

    /** Returns true to take the fingerprint gesture, so that its command isn't performed. */
    fun onFingerprintGesture(gestureId: Int): Boolean = false

    /**
     * Whether the back tap or shake of preference key [key] on the Gestures screen is felt as if it
     * had a command, so that the accelerometer is read for it.
     */
    fun recognizesAccelerometerGesture(key: String): Boolean = false

    /**
     * Returns true to take the back tap or shake of preference key [key], so that its command isn't
     * performed.
     */
    fun onAccelerometerGesture(key: String): Boolean = false

    /** Names of sample items for practising the menu along [edge] when it has none, or null. */
    fun practiceMenuItems(edge: MenuEdge): List<String>? = null

    /** The finger lifted in the menu along [edge] at [item], or at no item. */
    fun onEdgeMenuChoice(edge: MenuEdge, item: Int) {}
  }

  /** The trainer while it waits for attempts, Perform gesture while it waits, or null. */
  @JvmStatic
  @Volatile
  var listener: Listener? = null
    set(value) {
      field = value
      listenerChanged?.run()
    }

  /** Runs after [listener] changes. */
  @JvmStatic @Volatile var listenerChanged: Runnable? = null

  @JvmStatic fun isWaitingForAttempts(): Boolean = listener != null

  @JvmStatic
  fun isPractised(gestureId: Int): Boolean = listener?.practisedGestureId == gestureId

  /** Whether [gestureId] is recognized as if it had a command while gestures are taken. */
  @JvmStatic fun recognizes(gestureId: Int): Boolean = listener?.recognizes(gestureId) == true

  @JvmStatic
  fun onTouch(event: MotionEvent) {
    listener?.onTouch(event)
  }

  @JvmStatic
  fun onTouchInteractionEnded(timeMs: Long, explored: Boolean) {
    listener?.onTouchInteractionEnded(timeMs, explored)
  }

  @JvmStatic fun onGesture(gestureId: Int): Boolean = listener?.onGesture(gestureId) ?: false

  @JvmStatic
  fun recognizesAccelerometerGesture(key: String): Boolean =
    listener?.recognizesAccelerometerGesture(key) == true

  @JvmStatic
  fun onAccelerometerGesture(key: String): Boolean = listener?.onAccelerometerGesture(key) ?: false

  @JvmStatic
  fun onFingerprintGesture(gestureId: Int): Boolean =
    listener?.onFingerprintGesture(gestureId) ?: false

  @JvmStatic fun practiceMenuItems(edge: MenuEdge): List<String>? = listener?.practiceMenuItems(edge)

  @JvmStatic
  fun onEdgeMenuChoice(edge: MenuEdge, item: Int) {
    listener?.onEdgeMenuChoice(edge, item)
  }
}
