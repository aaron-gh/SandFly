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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.os.SystemClock
import androidx.annotation.VisibleForTesting
import java.util.function.LongSupplier

/**
 * Puts the timers of a touch that Android passed on late after the rest of its events.
 *
 * Android can hold a touch back before it starts the touch interaction, as it does to check for a
 * magnification triple tap, and then passes on the events held back all at once: a Samsung S23
 * passed on every touch 240 to 400 ms after it went down. A timer counted from the touch's event
 * times, as the touch exploration delay is, has then run out by the time the first event is
 * handled, and, posted for a time that has passed, it ran ahead of the touch's other events still
 * on their way. The first tap of a double tap was then explored before the double tap was known:
 * the item under the finger was focused and spoken, and the double tap activated it or the item
 * focused before.
 *
 * An event counts as passed on late when it happened over [LATE_MS] before Android started the
 * touch interaction, as the time of its [android.view.accessibility.AccessibilityEvent.TYPE_TOUCH_INTERACTION_START]
 * says. A touch that only waited on a busy main thread doesn't: its later events are already
 * waiting there in order, and its timers run between them by their times.
 *
 * Used on the main thread only.
 */
class LateTouchTimers
@VisibleForTesting
internal constructor(private val clock: LongSupplier) {

  constructor() : this(LongSupplier { SystemClock.uptimeMillis() })

  /** When Android last started a touch interaction, in [SystemClock.uptimeMillis] time. */
  private var interactionStartMs = Long.MIN_VALUE / 2

  /** Whether the motion event being handled was passed on late. */
  var late = false
    private set

  /** Notes that Android started a touch interaction at [eventTimeMs]. */
  fun onTouchInteractionStart(eventTimeMs: Long) {
    interactionStartMs = eventTimeMs
  }

  /**
   * Notes whether the motion event that happened at [eventTimeMs], handled now, was passed on late,
   * and returns how long before its touch interaction started it happened.
   */
  fun onMotionEvent(eventTimeMs: Long): Long {
    val heldMs = interactionStartMs - eventTimeMs
    late = heldMs > LATE_MS
    return heldMs
  }

  /**
   * When a timer due at [timeMs], posted while a motion event is handled, is to run: then, or, for
   * an event passed on late, no sooner than [BURST_WAIT_MS] from now, after the other events of
   * its touch that are still on their way.
   */
  fun runTime(timeMs: Long): Long =
    if (late) maxOf(timeMs, clock.asLong + BURST_WAIT_MS) else timeMs

  companion object {
    /**
     * How long before its touch interaction started an event can have happened without counting as
     * passed on late. Android starts the interaction as it passes on the first finger down.
     */
    @VisibleForTesting const val LATE_MS = 50L

    /**
     * How long after a late event its touch's timers run at the soonest. A Samsung S23 passed on
     * the four events of a double tap held back within 15 ms.
     */
    @VisibleForTesting const val BURST_WAIT_MS = 50L
  }
}
