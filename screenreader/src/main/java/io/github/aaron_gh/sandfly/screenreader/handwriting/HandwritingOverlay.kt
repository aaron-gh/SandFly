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
package io.github.aaron_gh.sandfly.screenreader.handwriting

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PixelFormat
import android.graphics.Region
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.DisplayMetrics
import android.view.Display
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import io.github.aaron_gh.sandfly.screenreader.ActorState
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Feedback.PassThroughMode.Action.LOCK_PASS_THROUGH
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.actor.DimScreenActor
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * A writing surface on the whole screen, over everything. While it shows, touches on the screen go
 * straight to [onTouch], or to the view given to [show], instead of through touch exploration, as
 * the circle menu takes touches.
 */
class HandwritingOverlay(
  private val service: AccessibilityService,
  private val pipeline: Pipeline.FeedbackReturner,
  private val actorState: ActorState,
  /** The window's title. */
  private val title: String,
  private val onTouch: (MotionEvent) -> Unit = {},
) {
  private val windowManager = service.getSystemService(WindowManager::class.java)
  private var view: View? = null
  private var passthroughRegionSet = false

  val isShowing: Boolean
    get() = view != null

  val width: Float
    get() = view?.width?.toFloat() ?: 0f

  val height: Float
    get() = view?.height?.toFloat() ?: 0f

  /** Shows the surface, or [content] instead when given, and returns false when it can't. */
  @SuppressLint("ClickableViewAccessibility")
  fun show(content: View? = null): Boolean {
    if (isShowing) return true
    val surface =
      content
        ?: object : View(service as Context) {
          override fun onTouchEvent(event: MotionEvent): Boolean {
            onTouch(event)
            return true
          }
        }
    surface.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    // Nothing drawn above the curtain, such as the dots of braille commands.
    if (actorState.dimScreen.hidesOwnWindows()) {
      DimScreenActor.hideOwnView(surface)
    }
    val params =
      WindowManager.LayoutParams().apply {
        type = WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
        format = PixelFormat.TRANSLUCENT
        flags =
          WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        width = WindowManager.LayoutParams.MATCH_PARENT
        height = WindowManager.LayoutParams.MATCH_PARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
          layoutInDisplayCutoutMode =
            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        title = this@HandwritingOverlay.title
      }
    try {
      windowManager.addView(surface, params)
    } catch (e: RuntimeException) {
      LogUtils.e(TAG, "Could not show the handwriting surface: %s", e)
      return false
    }
    view = surface
    showing += this
    setPassthroughRegion()
    return true
  }

  /**
   * Removes the surface. With [releasePassthrough] false, the region touches pass through is left
   * as it is, for a window that took it over, such as the braille keyboard.
   */
  fun remove(releasePassthrough: Boolean = true) {
    val current = view ?: return
    view = null
    showing -= this
    if (releasePassthrough) clearPassthroughRegion() else passthroughRegionSet = false
    try {
      windowManager.removeViewImmediate(current)
    } catch (e: IllegalArgumentException) {
      LogUtils.w(TAG, "Handwriting surface was not attached: %s", e)
    }
  }

  /**
   * Adds the surface again, over the windows shown after it, such as a SandFly menu, so that
   * touches reach the surface and not them. The region touches pass through stays as it is. With
   * [cancelTouch], the surface is first sent the end of a cancelled touch, for a touch in progress,
   * which the window's removal would leave without an end. Returns false, with the surface removed,
   * when it can't be added again.
   */
  fun raise(cancelTouch: Boolean = false): Boolean {
    val current = view ?: return false
    val params = current.layoutParams as? WindowManager.LayoutParams ?: return false
    if (cancelTouch) {
      val now = SystemClock.uptimeMillis()
      val cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, 0f, 0f, 0)
      try {
        current.dispatchTouchEvent(cancel)
      } finally {
        cancel.recycle()
      }
    }
    try {
      windowManager.removeViewImmediate(current)
    } catch (e: IllegalArgumentException) {
      LogUtils.w(TAG, "Handwriting surface was not attached: %s", e)
    }
    try {
      windowManager.addView(current, params)
    } catch (e: RuntimeException) {
      LogUtils.e(TAG, "Could not show the handwriting surface again: %s", e)
      view = null
      showing -= this
      untouchable -= this
      clearPassthroughRegion()
      return false
    }
    return true
  }

  /**
   * Sends touches on the whole screen to the surface again, after a window that held the region,
   * such as the braille keyboard, let go of it.
   */
  fun claimPassthrough() {
    if (isShowing && !passthroughRegionSet) setPassthroughRegion()
  }

  /** Sends touches on the whole screen straight to the surface, instead of through touch exploration. */
  private fun setPassthroughRegion() {
    // Pass-through mode and the braille keyboard use the same region, so leave it alone for them.
    if (
      Build.VERSION.SDK_INT < Build.VERSION_CODES.R ||
        actorState.passThroughModeState.isPassThroughModeActive
    ) {
      return
    }
    val display =
      service.getSystemService(DisplayManager::class.java)?.getDisplay(Display.DEFAULT_DISPLAY) ?: return
    val metrics = DisplayMetrics()
    @Suppress("DEPRECATION") display.getRealMetrics(metrics)
    // Through pass-through mode, which puts back the region it had, such as direct touch's.
    pipeline.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.passThroughMode(LOCK_PASS_THROUGH, Region(0, 0, metrics.widthPixels, metrics.heightPixels)),
    )
    passthroughRegionSet = true
  }

  private fun clearPassthroughRegion() {
    if (passthroughRegionSet) {
      passthroughRegionSet = false
      pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.passThroughMode(LOCK_PASS_THROUGH, null))
    }
  }

  /** Makes the surface take touches, or lets them reach the windows under it. */
  private fun setTouchable(touchable: Boolean) {
    val current = view ?: return
    val params = current.layoutParams as? WindowManager.LayoutParams ?: return
    val flags =
      if (touchable) params.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
      else params.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
    if (flags == params.flags) return
    params.flags = flags
    try {
      windowManager.updateViewLayout(current, params)
    } catch (e: IllegalArgumentException) {
      LogUtils.w(TAG, "Handwriting surface was not attached: %s", e)
    }
  }

  companion object {
    private const val TAG = "HandwritingOverlay"

    /** How long Android takes to stop sending touches to a surface made untouchable. */
    private const val UNTOUCHABLE_WAIT_MS = 150L

    /** How long after [tapThrough]'s tap the surfaces take touches again. */
    private const val TOUCHABLE_AGAIN_MS = 200L

    private val handler = Handler(Looper.getMainLooper())

    /** The surfaces showing. Used on the main thread only. */
    private val showing = LinkedHashSet<HandwritingOverlay>()

    /** The surfaces [tapThrough] made untouchable. */
    private val untouchable = LinkedHashSet<HandwritingOverlay>()

    private val touchableAgain = Runnable {
      for (overlay in untouchable) overlay.setTouchable(true)
      untouchable.clear()
    }

    /**
     * Runs [tap], a tap Android sends to the screen, such as its tap on the accessibility focus,
     * once the surfaces showing let touches through to the windows under them, so that the tap
     * reaches the app and not a surface over the whole screen. The surfaces take touches again a
     * moment after the tap. Returns false, without running [tap], when no surface is showing.
     * Called on the main thread.
     */
    @JvmStatic
    fun tapThrough(tap: Runnable): Boolean {
      if (showing.isEmpty()) return false
      handler.removeCallbacks(touchableAgain)
      for (overlay in showing) {
        overlay.setTouchable(false)
        untouchable += overlay
      }
      handler.postDelayed(tap, UNTOUCHABLE_WAIT_MS)
      handler.postDelayed(touchableAgain, UNTOUCHABLE_WAIT_MS + TOUCHABLE_AGAIN_MS)
      return true
    }
  }
}
