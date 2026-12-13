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

import android.content.Context
import android.view.Display
import android.view.ViewConfiguration
import androidx.annotation.StringRes
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.macros.Macros
import io.github.aaron_gh.sandfly.screenreader.macros.PassThroughTouch
import io.github.aaron_gh.sandfly.screenreader.macros.TouchSegment
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils
import io.github.aaron_gh.sandfly.utils.gestures.GestureUtils
import io.github.aaron_gh.sandfly.libraries.utils.device.ScreenUtils
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

/**
 * The Swipe on item commands: a one-finger swipe sent to the app from the middle of the item with
 * SandFly focus, and the Hold then swipe on item commands, which hold the touch for the long-press
 * time before the swipe without lifting, as for the record button of a chat app that locks
 * recording on a swipe up. The touch is passed through to the app over the whole screen while it
 * runs, through [PassThroughTouch], as the touch-and-hold steps of macros are.
 */
object ItemSwipe {
  private const val TAG = "ItemSwipe"

  /** How long a swipe of the full [DISTANCE_SHARE] takes. */
  const val SWIPE_MS = 250L

  /**
   * The shortest time a swipe takes: one cut short by the edge of the screen goes as fast as a full
   * one, down to this, so that apps still take it as a fling.
   */
  const val MIN_SWIPE_MS = 100L

  /**
   * How far a swipe goes, as a share of the screen's width or height in its direction. A full-screen
   * pager, such as the videos of TikTok, YouTube Shorts or Instagram Reels, turns the page on a
   * drag past half a page even when it doesn't take the swipe as a fling.
   */
  const val DISTANCE_SHARE = 1f / 2

  /** How far the swipe of a Hold then swipe command goes, as a share like [DISTANCE_SHARE]. */
  const val HOLD_DISTANCE_SHARE = 1f / 3

  /** How far the end of a swipe stays from the edges of the screen, in millimetres. */
  const val EDGE_MARGIN_MM = 5f

  /** The shortest swipe sent, in millimetres; apps take shorter ones as a touch. */
  const val MIN_DISTANCE_MM = 4f

  /** How much longer than the long-press time a touch is held before the swipe. */
  const val HOLD_MARGIN_MS = 300L

  /** A command, saved as [valueRes], that swipes in [direction], after a hold with [hold]. */
  enum class Command(
    @StringRes val valueRes: Int,
    @StringRes val labelRes: Int,
    val direction: Macros.Direction,
    val hold: Boolean,
  ) {
    SWIPE_UP(R.string.shortcut_value_swipe_up_on_item, R.string.shortcut_swipe_up_on_item, Macros.Direction.UP, false),
    SWIPE_DOWN(R.string.shortcut_value_swipe_down_on_item, R.string.shortcut_swipe_down_on_item, Macros.Direction.DOWN, false),
    SWIPE_LEFT(R.string.shortcut_value_swipe_left_on_item, R.string.shortcut_swipe_left_on_item, Macros.Direction.LEFT, false),
    SWIPE_RIGHT(R.string.shortcut_value_swipe_right_on_item, R.string.shortcut_swipe_right_on_item, Macros.Direction.RIGHT, false),
    HOLD_SWIPE_UP(R.string.shortcut_value_hold_swipe_up_on_item, R.string.shortcut_hold_swipe_up_on_item, Macros.Direction.UP, true),
    HOLD_SWIPE_DOWN(R.string.shortcut_value_hold_swipe_down_on_item, R.string.shortcut_hold_swipe_down_on_item, Macros.Direction.DOWN, true),
    HOLD_SWIPE_LEFT(R.string.shortcut_value_hold_swipe_left_on_item, R.string.shortcut_hold_swipe_left_on_item, Macros.Direction.LEFT, true),
    HOLD_SWIPE_RIGHT(R.string.shortcut_value_hold_swipe_right_on_item, R.string.shortcut_hold_swipe_right_on_item, Macros.Direction.RIGHT, true),
  }

  /** A swipe from one point to another, in screen pixels, that takes [durationMs]. */
  data class Line(
    val fromX: Float,
    val fromY: Float,
    val toX: Float,
    val toY: Float,
    val durationMs: Long = SWIPE_MS,
  )

  /** Returns the command saved as [value], or null when it isn't one of these. */
  @JvmStatic
  fun commandOf(context: Context, value: String?): Command? =
    value?.let { v -> Command.entries.firstOrNull { context.getString(it.valueRes) == v } }

  /** Whether the commands can run here: touches need Android 11 or later. */
  @JvmStatic fun isSupported(): Boolean = PassThroughTouch.isSupported()

  /**
   * The swipe in [direction] on [item], the bounds of the focused item, on a screen of
   * [screenWidth] by [screenHeight] with [pxPerMm] pixels per millimetre. It starts at the middle of
   * the part of the item on the screen and goes [share] of the screen's width or height, ending at
   * least [EDGE_MARGIN_MM] from the screen's edges. It takes [SWIPE_MS] for the full distance and
   * as long for a shorter part of it at the same speed, at least [MIN_SWIPE_MS]. Returns null when
   * the item is off the screen, or the swipe would be shorter than [MIN_DISTANCE_MM] because the
   * item is at the edge.
   */
  fun plan(
    item: Zoom.Box,
    screenWidth: Int,
    screenHeight: Int,
    pxPerMm: Float,
    direction: Macros.Direction,
    share: Float = DISTANCE_SHARE,
  ): Line? {
    if (screenWidth <= 0 || screenHeight <= 0 || pxPerMm <= 0f) return null
    val left = max(item.left, 0)
    val top = max(item.top, 0)
    val right = min(item.right, screenWidth)
    val bottom = min(item.bottom, screenHeight)
    if (right <= left || bottom <= top) return null
    val maxX = screenWidth - 1f
    val maxY = screenHeight - 1f
    val x = ((left + right) / 2f).coerceIn(0f, maxX)
    val y = ((top + bottom) / 2f).coerceIn(0f, maxY)
    val toX = end(x, direction.dx * screenWidth * share, maxX, pxPerMm)
    val toY = end(y, direction.dy * screenHeight * share, maxY, pxPerMm)
    val distance = hypot(toX - x, toY - y)
    if (distance < MIN_DISTANCE_MM * pxPerMm) return null
    val full = hypot(direction.dx * screenWidth * share, direction.dy * screenHeight * share)
    val durationMs = (SWIPE_MS * distance / full).roundToLong().coerceIn(MIN_SWIPE_MS, SWIPE_MS)
    return Line(x, y, toX, toY, durationMs)
  }

  /**
   * Where a swipe from [from] that moves [distance] ends on a side of the screen whose largest
   * point is [last]: kept [EDGE_MARGIN_MM] from its edges, or where it starts when it starts closer.
   */
  private fun end(from: Float, distance: Float, last: Float, pxPerMm: Float): Float {
    val margin = min(EDGE_MARGIN_MM * pxPerMm, last / 10)
    return (from + distance).coerceIn(min(from, margin), max(from, last - margin))
  }

  /**
   * The parts of the touch for [line]: the swipe alone, or with [holdMs] a touch held still for that
   * long and then, without lifting, the swipe.
   */
  internal fun segments(line: Line, holdMs: Long?): List<TouchSegment> =
    if (holdMs == null) {
      listOf(TouchSegment(line.fromX, line.fromY, line.toX, line.toY, line.durationMs, false))
    } else {
      TouchSegment.plan(line.fromX, line.fromY, line.toX, line.toY, holdMs)
    }

  /**
   * Runs [command] on [focus], the item with SandFly focus. Returns null when the touch is sent, or
   * else what to say: no item has focus, or the touch is not available (before Android 11, while
   * another feature passes touch through, for an item on another display or at the edge of the
   * screen in the direction of the swipe).
   */
  @JvmStatic
  fun perform(service: SandFlyService, focus: AccessibilityNodeInfoCompat?, command: Command): String? {
    focus ?: return service.getString(R.string.touch_hold_no_focus)
    val unavailable = service.getString(R.string.touch_hold_unavailable)
    if (!isSupported() || PassThroughTouch.isLockedElsewhere(service)) return unavailable
    val displayId = AccessibilityWindowInfoUtils.getDisplayId(focus.window)
    if (displayId != Display.DEFAULT_DISPLAY) return unavailable
    val bounds = AccessibilityNodeInfoUtils.getNodeBoundsInScreen(focus)
    val size = ScreenUtils.getRealScreenSize(service)
    val pxPerMm = service.resources.displayMetrics.ydpi / GestureUtils.CM_PER_INCH / 10f
    val share = if (command.hold) HOLD_DISTANCE_SHARE else DISTANCE_SHARE
    val line =
      plan(Zoom.Box(bounds.left, bounds.top, bounds.right, bounds.bottom), size.x, size.y, pxPerMm, command.direction, share)
        ?: return unavailable
    val holdMs = if (command.hold) ViewConfiguration.getLongPressTimeout() + HOLD_MARGIN_MS else null
    LogUtils.d(TAG, "%s: %s, hold %s ms", command, line, holdMs)
    val started =
      PassThroughTouch.perform(service, segments(line, holdMs), stopped = { false }) { performed ->
        if (!performed) LogUtils.w(TAG, "%s not performed", command)
      }
    return if (started) null else unavailable
  }
}
