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

package io.github.aaron_gh.sandfly.screenreader.actor

import android.accessibilityservice.AccessibilityService
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.view.accessibility.AccessibilityWindowInfo
import androidx.annotation.RequiresApi
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.function.Consumer

/**
 * A screenshot of the screen taken window by window, without accessibility overlays such as the
 * Hide screen curtain and SandFly's menus. A screenshot of the display shows the curtain, so it is
 * black while the screen is hidden. Each window is placed where it is on screen, in screen
 * coordinates; secure windows and the space between windows are black.
 */
@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
class WindowScreenshot
private constructor(
  private val service: AccessibilityService,
  private val places: List<Place>,
  private val width: Int,
  private val height: Int,
  private val then: Consumer<Bitmap?>,
) {
  /** A window and where its top left corner is on screen. */
  private class Place(val windowId: Int, val left: Int, val top: Int) {
    // Set on the main thread before the image is put together on its own thread.
    var image: Bitmap? = null
  }

  private val handler = Handler(Looper.getMainLooper())
  private var waiting = places.size
  private var done = false
  private val timeout = Runnable { finish() }

  private fun start() {
    handler.postDelayed(timeout, TIMEOUT_MS)
    for (place in places) {
      // Android limits how often each window is captured, not how many windows are.
      service.takeScreenshotOfWindow(
        place.windowId,
        service.mainExecutor,
        object : AccessibilityService.TakeScreenshotCallback {
          override fun onSuccess(result: AccessibilityService.ScreenshotResult) {
            val image = wrap(result)
            if (done) {
              image?.recycle()
              return
            }
            place.image = image
            arrived()
          }

          override fun onFailure(errorCode: Int) {
            // Secure windows fail and stay black.
            LogUtils.w(TAG, "Window %d not captured: error %d", place.windowId, errorCode)
            if (!done) arrived()
          }
        },
      )
    }
  }

  private fun arrived() {
    if (--waiting == 0) finish()
  }

  /** Puts the window images together on their own thread, as copying them takes a while. */
  private fun finish() {
    if (done) return
    done = true
    handler.removeCallbacks(timeout)
    val captured = places.filter { it.image != null }
    if (captured.isEmpty()) {
      then.accept(null)
      return
    }
    Thread(
        {
          var screen: Bitmap? = null
          try {
            screen = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(screen)
            canvas.drawColor(Color.BLACK)
            // From the bottom window up. A hardware bitmap can't be drawn on a software canvas.
            for (place in captured) {
              val copy = place.image?.copy(Bitmap.Config.ARGB_8888, false) ?: continue
              canvas.drawBitmap(copy, place.left.toFloat(), place.top.toFloat(), null)
              copy.recycle()
            }
          } catch (e: Throwable) {
            // Such as an OutOfMemoryError, which would otherwise stop SandFly.
            LogUtils.w(TAG, "Window screenshots not put together: %s", e)
            screen?.recycle()
            screen = null
          } finally {
            for (place in captured) {
              place.image?.recycle()
              place.image = null
            }
          }
          val result = screen
          handler.post { then.accept(result) }
        },
        TAG,
      )
      .start()
  }

  companion object {
    private const val TAG = "WindowScreenshot"

    // Given up on windows that haven't answered by then.
    private const val TIMEOUT_MS = 2500L

    /**
     * Takes a screenshot of every window on the default display but accessibility overlays and
     * gives it to [then] on the main thread, which then owns it, or null when no window was
     * captured. Main thread only.
     */
    @JvmStatic
    fun take(service: AccessibilityService, then: Consumer<Bitmap?>) {
      val size = service.getSystemService(WindowManager::class.java)?.currentWindowMetrics?.bounds
      val places = places(service)
      if (size == null || size.isEmpty || places.isEmpty()) {
        then.accept(null)
        return
      }
      WindowScreenshot(service, places, size.width(), size.height(), then).start()
    }

    /** The windows to capture, from the bottom one up. */
    private fun places(service: AccessibilityService): List<Place> =
      service.windows
        .filter { it.type != AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY }
        .sortedBy { it.layer }
        .map { window -> origin(window).let { Place(window.id, it.left, it.top) } }

    /**
     * Where [window]'s surface starts on screen, from its root node. The window's bounds leave out
     * the parts that windows above cover, such as the status bar, so they are used only without a
     * root node.
     */
    private fun origin(window: AccessibilityWindowInfo): Rect {
      val inScreen = Rect()
      val root = window.root
      if (root != null) {
        val inWindow = Rect()
        root.getBoundsInScreen(inScreen)
        root.getBoundsInWindow(inWindow)
        if (!inScreen.isEmpty && !inWindow.isEmpty) {
          inScreen.offset(-inWindow.left, -inWindow.top)
          return inScreen
        }
      }
      window.getBoundsInScreen(inScreen)
      return inScreen
    }

    private fun wrap(result: AccessibilityService.ScreenshotResult): Bitmap? =
      try {
        result.hardwareBuffer.use { Bitmap.wrapHardwareBuffer(it, result.colorSpace) }
      } catch (e: IllegalArgumentException) {
        LogUtils.w(TAG, "Window screenshot not converted: %s", e)
        null
      }
  }
}
