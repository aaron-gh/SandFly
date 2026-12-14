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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini

import android.graphics.Bitmap
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.nio.ByteBuffer
import java.security.MessageDigest

/**
 * The key a description is saved under: a SHA-256 hash of every pixel of the described image,
 * with what else the description depends on, such as the language of answers. Only an image with
 * exactly the same pixels has the same key. A perceptual hash would also match the same picture at
 * another size, but it can't tell apart images that differ only in small details, such as two
 * screens or posts with the same layout and other text, so a wrong description would be given.
 */
object DescriptionKey {
  private const val TAG = "DescriptionKey"

  /** Describe image: the crop of the focused item. */
  const val IMAGE = "image"

  /** Describe screen: the screenshot of the screen or window. */
  const val SCREEN = "screen"

  /** Reads row [y] of an image into the first `width` places of [out]. */
  fun interface RowReader {
    fun read(y: Int, out: IntArray)
  }

  /**
   * The key of [bitmap] described as [kind] with [details], leaving out [skipTop] rows at the top
   * and [skipBottom] at the bottom, such as the status bar with its clock. Null when the pixels
   * can't be read. Reads the whole bitmap a row at a time, so it runs off the main thread.
   */
  @JvmStatic
  @JvmOverloads
  fun of(
    bitmap: Bitmap,
    kind: String,
    details: String,
    skipTop: Int = 0,
    skipBottom: Int = 0,
  ): String? {
    if (bitmap.isRecycled || bitmap.config == Bitmap.Config.HARDWARE) return null
    val width = bitmap.width
    return try {
      fromRows(width, bitmap.height, kind, details, skipTop, skipBottom) { y, out ->
        bitmap.getPixels(out, 0, width, 0, y, width, 1)
      }
    } catch (e: IllegalArgumentException) {
      LogUtils.w(TAG, "No key: %s", e)
      null
    } catch (e: IllegalStateException) {
      LogUtils.w(TAG, "No key: %s", e)
      null
    }
  }

  /** A SHA-256 hash of [text], such as the items a screen description was made for. */
  @JvmStatic
  fun ofText(text: String): String =
    hex(MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8)))

  private fun hex(bytes: ByteArray): String = bytes.joinToString("") { "%02x".format(it) }

  /** The key of an image of [width] × [height] pixels that [reader] reads by row; see [of]. */
  @JvmStatic
  fun fromRows(
    width: Int,
    height: Int,
    kind: String,
    details: String,
    skipTop: Int,
    skipBottom: Int,
    reader: RowReader,
  ): String? {
    val top = skipTop.coerceIn(0, height)
    val bottom = (height - skipBottom.coerceAtLeast(0)).coerceAtLeast(top)
    if (width <= 0 || bottom <= top) return null
    val digest = MessageDigest.getInstance("SHA-256")
    digest.update("$kind\n$details\n${width}x$height\n$top-$bottom\n".toByteArray(Charsets.UTF_8))
    val row = IntArray(width)
    val bytes = ByteBuffer.allocate(width * 4)
    for (y in top until bottom) {
      reader.read(y, row)
      bytes.clear()
      bytes.asIntBuffer().put(row)
      digest.update(bytes.array(), 0, width * 4)
    }
    return hex(digest.digest())
  }
}
