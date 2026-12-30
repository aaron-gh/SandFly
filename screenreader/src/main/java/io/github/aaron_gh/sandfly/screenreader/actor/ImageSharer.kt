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
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.annotation.VisibleForTesting
import androidx.core.content.FileProvider
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.BuildConfig
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.quickmenu.QuickMenuOverlay
import io.github.aaron_gh.sandfly.screenreader.utils.FocusIndicatorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.screencapture.ScreenshotCapture
import io.github.aaron_gh.sandfly.utils.screencapture.ScreenshotCapture.WindowOrFullScreenScreenshotCallback
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.function.BiConsumer
import java.util.function.Consumer

/**
 * Share image of focused item and Share screenshot: takes a screenshot of the screen, crops it to
 * the focused item for the first, saves it as a PNG file in the cache and opens the Android share
 * sheet with it. Only the latest [KEPT_FILES] files are kept. Save screenshot of focused item
 * saves the cropped image in Pictures/Screenshots instead, see [saveToPictures].
 *
 * [capture] takes the screenshot for other commands, such as Read text in image.
 *
 * Secure windows, such as some banking apps, are black in the screenshot. While Hide screen is on,
 * the screenshot is taken window by window from Android 14, and not at all before.
 */
object ImageSharer {
  private const val TAG = "ImageSharer"

  /** The cache directory of the files, as file_paths.xml shares it. */
  @VisibleForTesting const val DIRECTORY = "shared_images"

  /** The files kept, so that an app that still reads an earlier one can finish. */
  @VisibleForTesting const val KEPT_FILES = 3

  private const val FILE_PREFIX = "SandFly-"
  private const val FILE_SUFFIX = ".png"
  private const val AUTHORITY = BuildConfig.APPLICATION_ID + ".providers.FileProvider"

  /** Where Save screenshot of focused item saves, beside the screenshots of Android. */
  private val SCREENSHOTS_PATH = Environment.DIRECTORY_PICTURES + "/Screenshots"

  // How long the app on screen gets to redraw without the focus indicator or overlays.
  private const val REDRAW_MS = 150L
  // Android allows only a few screenshots a second.
  private const val RETRY_MS = 400L
  private const val RETRIES = 2
  // How long the screenshot may take before the request is given up.
  private const val TIMEOUT_MS = 3000L

  private val handler by lazy { Handler(Looper.getMainLooper()) }

  // The request in progress, until its screenshot arrives or it times out.
  private var current: Request? = null

  private class Request(
    val service: AccessibilityService,
    val bounds: Rect?,
    val focusHidden: Boolean,
    // Taken window by window, as a screenshot of the display shows the Hide screen curtain.
    val byWindow: Boolean,
    val speak: Consumer<String>,
    val then: BiConsumer<Bitmap, Rect?>,
  ) {
    val timeout = Runnable { if (current === this) fail(this) }
  }

  /**
   * Shares a screenshot of [node], or of the whole screen when [wholeScreen] is true. [speak] says
   * why it can't. Returns false when nothing is shared.
   */
  @JvmStatic
  fun share(
    service: AccessibilityService,
    node: AccessibilityNodeInfoCompat?,
    wholeScreen: Boolean,
    speak: Consumer<String>,
  ): Boolean =
    capture(service, node, wholeScreen, speak) { screenshot, bounds ->
      save(service, bounds, speak, screenshot)
    }

  /**
   * Save screenshot of focused item: saves a screenshot of [node] as a PNG file in
   * Pictures/Screenshots, through the media store, which needs no storage permission. From Android
   * 14, a window that blocks screenshots is reported instead of saving a black image. [speak] says
   * "Screenshot saved" or why it can't. Returns false when nothing is saved.
   */
  @JvmStatic
  fun saveToPictures(
    service: AccessibilityService,
    node: AccessibilityNodeInfoCompat?,
    speak: Consumer<String>,
  ): Boolean {
    val store =
      BiConsumer<Bitmap, Rect?> { screenshot, bounds ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          storeInPictures(service, bounds, speak, screenshot)
        } else {
          // Not reached: screenshots need Android 11.
          screenshot.recycle()
        }
      }
    if (
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
        node != null &&
        current == null
    ) {
      return checkWindowThenCapture(service, node, speak, store)
    }
    return capture(service, node, /* wholeScreen= */ false, speak, store)
  }

  /**
   * Takes a screenshot of the window of [node] first, as only that says whether the app blocks
   * screenshots; a screenshot of the display shows such a window black.
   */
  @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
  private fun checkWindowThenCapture(
    service: AccessibilityService,
    node: AccessibilityNodeInfoCompat,
    speak: Consumer<String>,
    store: BiConsumer<Bitmap, Rect?>,
  ): Boolean {
    val callback =
      object : AccessibilityService.TakeScreenshotCallback {
        override fun onSuccess(result: AccessibilityService.ScreenshotResult) {
          result.hardwareBuffer.close()
          capture(service, node, /* wholeScreen= */ false, speak, store)
        }

        override fun onFailure(errorCode: Int) {
          if (errorCode == AccessibilityService.ERROR_TAKE_SCREENSHOT_SECURE_WINDOW) {
            speak.accept(service.getString(R.string.screenshot_secure_window))
          } else {
            // Such as too soon after another screenshot, which the screenshot itself retries.
            capture(service, node, /* wholeScreen= */ false, speak, store)
          }
        }
      }
    try {
      service.takeScreenshotOfWindow(node.windowId, service.mainExecutor, callback)
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Window not checked for screenshots: %s", e)
      return capture(service, node, /* wholeScreen= */ false, speak, store)
    }
    return true
  }

  /** Writes the image to Pictures/Screenshots on its own thread, and says whether it is saved. */
  @RequiresApi(Build.VERSION_CODES.Q)
  private fun storeInPictures(
    service: AccessibilityService,
    bounds: Rect?,
    speak: Consumer<String>,
    bitmap: Bitmap,
  ) {
    val context = service.applicationContext
    Thread(
        {
          val saved =
            try {
              writeToPictures(context, bitmap, bounds)
            } finally {
              bitmap.recycle()
            }
          handler.post {
            val message = if (saved) R.string.screenshot_saved else R.string.share_image_failed
            speak.accept(context.getString(message))
          }
        },
        TAG,
      )
      .start()
  }

  @RequiresApi(Build.VERSION_CODES.Q)
  private fun writeToPictures(context: Context, screenshot: Bitmap, bounds: Rect?): Boolean {
    val resolver = context.contentResolver
    var uri: Uri? = null
    var image: Bitmap? = null
    try {
      val cropped = crop(screenshot, bounds) ?: return false
      image = cropped
      val values = pictureValues(fileName(System.currentTimeMillis(), TimeZone.getDefault()))
      val inserted =
        resolver.insert(
          MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
          values,
        ) ?: throw IOException("No media store entry")
      uri = inserted
      val out = resolver.openOutputStream(inserted) ?: throw IOException("No output stream")
      out.use {
        if (!cropped.compress(Bitmap.CompressFormat.PNG, /* quality= */ 100, it)) {
          throw IOException("PNG compression failed")
        }
      }
      val done = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
      resolver.update(inserted, done, null, null)
      uri = null
      return true
    } catch (e: IOException) {
      LogUtils.w(TAG, "Could not save the screenshot: %s", e)
    } catch (e: RuntimeException) {
      // Such as shared storage that isn't mounted.
      LogUtils.w(TAG, "Could not save the screenshot: %s", e)
    } catch (e: OutOfMemoryError) {
      LogUtils.w(TAG, "No memory for the screenshot")
    } finally {
      if (image != null && image !== screenshot) {
        image.recycle()
      }
      // A failed file is removed, so that no empty or partial image is left.
      uri?.let { runCatching { resolver.delete(it, null, null) } }
    }
    return false
  }

  /** The media store entry of a PNG image named [name] in Pictures/Screenshots, still pending. */
  @VisibleForTesting
  @RequiresApi(Build.VERSION_CODES.Q)
  fun pictureValues(name: String): ContentValues =
    ContentValues().apply {
      put(MediaStore.MediaColumns.DISPLAY_NAME, name)
      put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
      put(MediaStore.MediaColumns.RELATIVE_PATH, SCREENSHOTS_PATH)
      // Hidden from other apps until it is written.
      put(MediaStore.MediaColumns.IS_PENDING, 1)
    }

  /** Whether a screenshot is being taken, so that a request now would be ignored. */
  @JvmStatic fun isCapturing(): Boolean = current != null

  /**
   * Takes a screenshot of the screen and gives it, with the bounds of [node] to crop it to, or null
   * bounds when [wholeScreen] is true, to [then] on the main thread. The screenshot belongs to
   * [then], which recycles it. [speak] says why there is none. Returns false when no screenshot is
   * taken.
   */
  @JvmStatic
  fun capture(
    service: AccessibilityService,
    node: AccessibilityNodeInfoCompat?,
    wholeScreen: Boolean,
    speak: Consumer<String>,
    then: BiConsumer<Bitmap, Rect?>,
  ): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
      speak.accept(service.getString(R.string.share_image_failed))
      return false
    }
    var bounds: Rect? = null
    if (!wholeScreen) {
      if (node == null) {
        speak.accept(service.getString(R.string.continuous_copy_no_focus))
        return false
      }
      bounds = Rect().also { node.getBoundsInScreen(it) }
      if (bounds.isEmpty) {
        speak.accept(service.getString(R.string.share_image_failed))
        return false
      }
    }
    if (current != null) {
      // The previous request is still taking its screenshot.
      return true
    }
    val byWindow =
      DimScreenActor.isDimScreenEnabled(service, SharedPreferencesUtils.getSharedPreferences(service))
    if (byWindow && Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      // Only Android 14 and later capture windows without the curtain.
      speak.accept(service.getString(R.string.screenshot_screen_hidden))
      return false
    }
    val hidden = FocusIndicatorUtils.hideForScreenshot(service)
    if (!hidden && bounds != null) {
      // The focus indicator is left out of the image.
      val stroke =
        FocusIndicatorUtils.getSandFlyFocusStrokeWidth(
          SharedPreferencesUtils.getSharedPreferences(service),
          service.resources,
        )
      bounds.inset(stroke, stroke)
    }
    val request = Request(service, bounds, hidden, byWindow, speak, then)
    current = request
    handler.postDelayed(request.timeout, TIMEOUT_MS)
    // A screenshot of the display shows SandFly's overlays, such as the reading control just
    // changed to run this command.
    val overlaysHidden = QuickMenuOverlay.hideAllForScreenshot()
    if (hidden || overlaysHidden) {
      handler.postDelayed({ if (current === request) captureSupported(request) }, REDRAW_MS)
    } else {
      captureSupported(request)
    }
    return true
  }

  private fun captureSupported(request: Request) {
    if (request.byWindow && Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      WindowScreenshot.take(request.service) { screenshot -> finish(request, screenshot) }
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      capture(request, RETRIES)
    }
  }

  private fun finish(request: Request, screenshot: Bitmap?) {
    if (current !== request) {
      screenshot?.recycle()
      return
    }
    if (screenshot == null) {
      fail(request)
      return
    }
    end(request)
    request.then.accept(screenshot, request.bounds)
  }

  @RequiresApi(Build.VERSION_CODES.R)
  private fun capture(request: Request, retries: Int) {
    ScreenshotCapture.takeScreenshotByNode(
      request.service,
      /* node= */ null,
      object : WindowOrFullScreenScreenshotCallback() {
        override fun onFailure(errorCode: Int) {
          super.onFailure(errorCode)
          if (current !== request) return
          if (
            errorCode == AccessibilityService.ERROR_TAKE_SCREENSHOT_INTERVAL_TIME_SHORT &&
              retries > 0
          ) {
            handler.postDelayed({ if (current === request) capture(request, retries - 1) }, RETRY_MS)
          } else {
            fail(request)
          }
        }

        override fun onSuccess(screenshot: AccessibilityService.ScreenshotResult) {
          super.onSuccess(screenshot)
          finish(request, bitmap)
        }
      },
    )
  }

  private fun end(request: Request) {
    current = null
    handler.removeCallbacks(request.timeout)
    if (request.focusHidden) {
      FocusIndicatorUtils.restoreAfterScreenshot(request.service)
    }
  }

  private fun fail(request: Request) {
    end(request)
    request.speak.accept(request.service.getString(R.string.share_image_failed))
  }

  /** Writes the file on its own thread, as PNG compression takes a while, and then shares it. */
  private fun save(
    service: AccessibilityService,
    bounds: Rect?,
    speak: Consumer<String>,
    bitmap: Bitmap,
  ) {
    val context = service.applicationContext
    Thread(
        {
          val uri =
            try {
              write(context, bitmap, bounds)
            } finally {
              bitmap.recycle()
            }
          handler.post {
            if (uri == null) {
              speak.accept(context.getString(R.string.share_image_failed))
            } else {
              open(service, speak, uri)
            }
          }
        },
        TAG,
      )
      .start()
  }

  private fun write(context: Context, screenshot: Bitmap, bounds: Rect?): Uri? {
    val dir = File(context.cacheDir, DIRECTORY)
    if (!dir.isDirectory && !dir.mkdirs()) {
      LogUtils.w(TAG, "Could not make the directory for shared images")
      return null
    }
    val file = File(dir, fileName(System.currentTimeMillis(), TimeZone.getDefault()))
    var image: Bitmap? = null
    try {
      val cropped = crop(screenshot, bounds) ?: return null
      image = cropped
      FileOutputStream(file).use { out ->
        if (!cropped.compress(Bitmap.CompressFormat.PNG, /* quality= */ 100, out)) {
          throw IOException("PNG compression failed")
        }
      }
      for (old in oldFiles(dir.listFiles())) {
        old.delete()
      }
      return FileProvider.getUriForFile(context, AUTHORITY, file)
    } catch (e: IOException) {
      LogUtils.w(TAG, "Could not save the shared image: %s", e)
    } catch (e: IllegalArgumentException) {
      LogUtils.w(TAG, "Could not share the image file: %s", e)
    } catch (e: OutOfMemoryError) {
      LogUtils.w(TAG, "No memory for the shared image")
    } finally {
      if (image != null && image !== screenshot) {
        image.recycle()
      }
    }
    file.delete()
    return null
  }

  /**
   * Returns the part of [screenshot] inside [bounds], all of it for null bounds, or null when the
   * bounds are outside it.
   */
  @JvmStatic
  fun crop(screenshot: Bitmap, bounds: Rect?): Bitmap? {
    if (bounds == null) return screenshot
    val inside = Rect(bounds)
    if (!inside.intersect(0, 0, screenshot.width, screenshot.height)) {
      LogUtils.w(TAG, "The focused item is outside the screenshot")
      return null
    }
    return Bitmap.createBitmap(
      screenshot,
      inside.left,
      inside.top,
      inside.width(),
      inside.height(),
    )
  }

  private fun open(service: AccessibilityService, speak: Consumer<String>, uri: Uri) {
    val send =
      Intent(Intent.ACTION_SEND)
        .setType("image/png")
        .putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    send.clipData = ClipData.newRawUri("", uri)
    val chooser =
      Intent.createChooser(send, /* title= */ null)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
    try {
      service.startActivity(chooser)
    } catch (e: ActivityNotFoundException) {
      LogUtils.w(TAG, "No share sheet: %s", e)
      speak.accept(service.getString(R.string.share_image_failed))
    }
  }

  /** Returns the name of a file saved at [timeMillis], which sorts by time. */
  @VisibleForTesting
  fun fileName(timeMillis: Long, timeZone: TimeZone): String {
    val format = SimpleDateFormat("yyyyMMdd-HHmmss-SSS", Locale.US)
    format.timeZone = timeZone
    return FILE_PREFIX + format.format(Date(timeMillis)) + FILE_SUFFIX
  }

  /** Returns the shared image files in [files] beyond the latest [KEPT_FILES]. */
  @VisibleForTesting
  fun oldFiles(files: Array<File>?): List<File> =
    files
      .orEmpty()
      .filter { it.isFile && it.name.startsWith(FILE_PREFIX) && it.name.endsWith(FILE_SUFFIX) }
      .sortedByDescending { it.name }
      .drop(KEPT_FILES)
}
