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
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.view.Display
import android.view.accessibility.AccessibilityWindowInfo
import androidx.annotation.RequiresApi
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.mlkit.vision.text.Text
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.FrontAppWindows
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.utils.FocusIndicatorUtils
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.ocr.LanguageTextRecognizer
import io.github.aaron_gh.sandfly.utils.ocr.OcrController
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.SpeechController
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

/**
 * Read subtitles: while on, takes a screenshot about once a second, recognizes the text in the
 * bottom third of the screen, or in the item that had focus when it started, and speaks the lines
 * that are new (see [SubtitleText]). The text is recognized on the device, as for Read text on
 * screen. Stops when the command runs again, the screen turns off, another app comes to the front
 * or screenshots keep failing. On Android 14 and later, says once a run when the app in front
 * blocks screenshots, as its windows are black in them. Main thread only.
 */
class SubtitleReader(
  private val service: AccessibilityService,
  private val pipeline: Pipeline.FeedbackReturner,
) {
  private val handler = Handler(Looper.getMainLooper())
  // Copies and crops the screenshots. Its thread ends once it has been idle for a while, and it is
  // never shut down, so that a screenshot that arrives late still has somewhere to go.
  private val worker =
    ThreadPoolExecutor(0, 1, WORKER_IDLE_SECONDS, TimeUnit.SECONDS, LinkedBlockingQueue()) {
      Thread(it, TAG).apply { isDaemon = true }
    }
  private val tick = Runnable { capture() }
  private var recognizer: LanguageTextRecognizer? = null

  // Counts the starts and stops; screenshots and results of an earlier run are dropped.
  private var generation = 0
  private var running = false
  // The part of the screen to read, or null for the bottom third.
  private var area: Rect? = null
  // The package of the app in front when reading started.
  private var app: String? = null
  // The lines recognized last, to compare the next ones with.
  private var previous: List<String> = emptyList()
  private var failures = 0
  private var closed = false
  // The app window last checked for blocking screenshots, and whether one did.
  private var checkedWindow = NO_WINDOW
  private var secureSaid = false

  /**
   * Starts reading, in [node] when [inFocusedItem] is true, or stops when reading is on. Returns
   * false when reading can't start.
   */
  fun toggle(node: AccessibilityNodeInfoCompat?, inFocusedItem: Boolean): Boolean {
    if (running) {
      stop(announce = true)
      return true
    }
    if (closed) return false
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
      speak(service.getString(R.string.share_image_failed), interrupt = true)
      return false
    }
    var bounds: Rect? = null
    if (inFocusedItem) {
      if (node == null) {
        speak(service.getString(R.string.continuous_copy_no_focus), interrupt = true)
        return false
      }
      bounds = Rect().also { node.getBoundsInScreen(it) }
      // The focus indicator is left out.
      val stroke =
        FocusIndicatorUtils.getSandFlyFocusStrokeWidth(
          SharedPreferencesUtils.getSharedPreferences(service),
          service.resources,
        )
      bounds.inset(stroke, stroke)
      if (bounds.isEmpty) {
        speak(service.getString(R.string.share_image_failed), interrupt = true)
        return false
      }
    }
    running = true
    generation++
    area = bounds
    app = frontApp()
    previous = emptyList()
    failures = 0
    checkedWindow = NO_WINDOW
    secureSaid = false
    speak(service.getString(R.string.subtitle_reading_on), interrupt = true)
    handler.post(tick)
    return true
  }

  /** Stops reading for good. */
  fun shutdown() {
    stop(announce = false)
    closed = true
  }

  private fun stop(announce: Boolean) {
    if (!running) return
    running = false
    generation++
    handler.removeCallbacks(tick)
    area = null
    app = null
    previous = emptyList()
    recognizer?.close()
    recognizer = null
    if (announce) speak(service.getString(R.string.subtitle_reading_off), interrupt = true)
  }

  private fun next() {
    if (running) handler.postDelayed(tick, INTERVAL_MS)
  }

  private fun capture() {
    if (!running || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
    if (!isScreenOn()) {
      stop(announce = false)
      return
    }
    val (window, front) = frontAppWindow() ?: (null to null)
    if (app == null) app = front
    if (front != null && front != app) {
      stop(announce = true)
      return
    }
    if (window != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      checkSecure(window.id)
    }
    // Android allows only a few screenshots a second; a command that takes one goes first.
    if (ImageSharer.isCapturing()) {
      next()
      return
    }
    takeScreenshot(generation, area)
  }

  @RequiresApi(Build.VERSION_CODES.R)
  private fun takeScreenshot(id: Int, bounds: Rect?) {
    val callback =
      object : AccessibilityService.TakeScreenshotCallback {
        override fun onSuccess(result: AccessibilityService.ScreenshotResult) {
          // On the worker thread.
          val image = cropped(result, bounds)
          handler.post { onScreenshot(id, image) }
        }

        override fun onFailure(errorCode: Int) {
          handler.post { onFailure(id, errorCode) }
        }
      }
    try {
      service.takeScreenshot(Display.DEFAULT_DISPLAY, worker, callback)
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Screenshot not taken: %s", e)
      onFailure(id, AccessibilityService.ERROR_TAKE_SCREENSHOT_INTERNAL_ERROR)
    }
  }

  /**
   * The part of the screenshot in [result] to read, copied out of graphics memory, or null. Copying
   * a hardware bitmap takes a while, so this runs on the worker thread.
   */
  @RequiresApi(Build.VERSION_CODES.R)
  private fun cropped(result: AccessibilityService.ScreenshotResult, bounds: Rect?): Bitmap? =
    try {
      result.hardwareBuffer.use { buffer ->
        val hardware = Bitmap.wrapHardwareBuffer(buffer, result.colorSpace) ?: return@use null
        val screen =
          try {
            hardware.copy(Bitmap.Config.ARGB_8888, /* isMutable= */ false)
          } finally {
            hardware.recycle()
          } ?: return@use null
        val part =
          bounds?.let { Rect(it) } ?: Rect(0, screen.height * 2 / 3, screen.width, screen.height)
        when {
          !part.intersect(0, 0, screen.width, screen.height) -> {
            screen.recycle()
            null
          }
          part.width() == screen.width && part.height() == screen.height -> screen
          else ->
            try {
              Bitmap.createBitmap(screen, part.left, part.top, part.width(), part.height())
            } finally {
              screen.recycle()
            }
        }
      }
    } catch (e: Throwable) {
      // Such as an OutOfMemoryError, which would otherwise stop SandFly.
      LogUtils.w(TAG, "Screenshot not cropped: %s", e)
      null
    }

  /**
   * Says once a run that subtitles can't be read when the app window [windowId] blocks screenshots.
   * Each window is checked once, unless Android asks to wait.
   */
  @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
  private fun checkSecure(windowId: Int) {
    if (secureSaid || windowId == checkedWindow) return
    checkedWindow = windowId
    val id = generation
    val callback =
      object : AccessibilityService.TakeScreenshotCallback {
        override fun onSuccess(result: AccessibilityService.ScreenshotResult) {
          result.hardwareBuffer.close()
        }

        override fun onFailure(errorCode: Int) {
          if (id != generation) return
          when (errorCode) {
            AccessibilityService.ERROR_TAKE_SCREENSHOT_SECURE_WINDOW ->
              if (!secureSaid) {
                secureSaid = true
                speak(service.getString(R.string.subtitle_reading_secure_app), interrupt = false)
              }
            AccessibilityService.ERROR_TAKE_SCREENSHOT_INTERVAL_TIME_SHORT ->
              if (checkedWindow == windowId) checkedWindow = NO_WINDOW
          }
        }
      }
    try {
      service.takeScreenshotOfWindow(windowId, service.mainExecutor, callback)
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Window not checked: %s", e)
    }
  }

  private fun onScreenshot(id: Int, image: Bitmap?) {
    if (id != generation) {
      image?.recycle()
      return
    }
    if (image == null) {
      onFailure(id, AccessibilityService.ERROR_TAKE_SCREENSHOT_INTERNAL_ERROR)
      return
    }
    failures = 0
    val recognizer = recognizer ?: LanguageTextRecognizer(service).also { recognizer = it }
    // The image stays as it is until recognition ends. The listener runs on the main thread. The
    // next screenshot is taken only after it, so recognitions never overlap.
    recognizer.process(image, /* rotation= */ 0).addOnCompleteListener { task ->
      image.recycle()
      if (id != generation) return@addOnCompleteListener
      if (task.isSuccessful) {
        onText(lines(task.result))
      } else {
        LogUtils.w(TAG, "Text not recognized: %s", task.exception)
      }
      next()
    }
  }

  private fun onText(lines: List<String>) {
    if (lines.isEmpty()) return
    val new = SubtitleText.newLines(previous, lines)
    previous = lines
    if (new.isNotEmpty()) speak(new.joinToString("\n"), interrupt = false)
  }

  private fun onFailure(id: Int, errorCode: Int) {
    if (id != generation) return
    // Another screenshot was taken just before; the next one waits its turn.
    if (errorCode != AccessibilityService.ERROR_TAKE_SCREENSHOT_INTERVAL_TIME_SHORT) {
      failures++
      LogUtils.w(TAG, "Screenshot failed: %d", errorCode)
      if (failures >= MAX_FAILURES) {
        stop(announce = false)
        speak(service.getString(R.string.share_image_failed), interrupt = true)
        return
      }
    }
    next()
  }

  /** The lines of [text] from top to bottom, as Read text on screen reads them. */
  private fun lines(text: Text): List<String> =
    OcrController.ocrResultToSortedList(text.textBlocks)
      .orEmpty()
      .flatMap { block -> block.lines }
      .filter { it.confidence >= TextReading.MIN_CONFIDENCE }
      .map { it.text }

  private fun isScreenOn(): Boolean =
    (service.getSystemService(Context.POWER_SERVICE) as PowerManager?)?.isInteractive ?: true

  /** The package of the topmost app window, or null when none is known. */
  private fun frontApp(): String? = frontAppWindow()?.second

  /** The topmost app window that isn't System UI's and its package, or null when none is known. */
  private fun frontAppWindow(): Pair<AccessibilityWindowInfo, String>? =
    AccessibilityServiceCompatUtils.getWindows(service).firstNotNullOfOrNull { window ->
      if (window.type != AccessibilityWindowInfo.TYPE_APPLICATION) return@firstNotNullOfOrNull null
      window.root
        ?.packageName
        ?.toString()
        ?.takeIf { it != FrontAppWindows.SYSTEM_UI }
        ?.let { window to it }
    }

  private fun speak(text: String, interrupt: Boolean) {
    pipeline.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.speech(
        text,
        SpeakOptions.create()
          .setQueueMode(
            if (interrupt) SpeechController.QUEUE_MODE_INTERRUPT
            else SpeechController.QUEUE_MODE_QUEUE
          )
          .setFlags(FeedbackItem.FLAG_FORCE_FEEDBACK_ALL),
      ),
    )
  }

  companion object {
    private const val TAG = "SubtitleReader"

    /** The time from the end of one recognition to the next screenshot. */
    private const val INTERVAL_MS = 1000L

    /** Screenshots that fail in a row before reading stops. */
    private const val MAX_FAILURES = 3

    private const val WORKER_IDLE_SECONDS = 10L

    private const val NO_WINDOW = -1
  }
}
