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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Only the same pixels, described the same way, have the same key. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DescriptionKeyTest {
  private val width = 40
  private val height = 60

  private fun picture(): IntArray = IntArray(width * height) { (it * 2654435761L).toInt() or (0xFF shl 24) }

  private fun key(
    pixels: IntArray,
    kind: String = DescriptionKey.IMAGE,
    details: String = "English",
    skipTop: Int = 0,
    skipBottom: Int = 0,
    w: Int = width,
    h: Int = height,
  ): String? =
    DescriptionKey.fromRows(w, h, kind, details, skipTop, skipBottom) { y, out ->
      System.arraycopy(pixels, y * w, out, 0, w)
    }

  @Test
  fun theSamePixels_haveTheSameKey() {
    assertEquals(key(picture()), key(picture()))
  }

  @Test
  fun onePixelChanged_changesTheKey() {
    val changed = picture()
    changed[width * 30 + 7] = changed[width * 30 + 7] xor 1
    assertNotEquals(key(picture()), key(changed))
  }

  @Test
  fun theLanguageOrKindOrSize_changesTheKey() {
    val base = key(picture())
    assertNotEquals(base, key(picture(), details = "Russian"))
    assertNotEquals(base, key(picture(), kind = DescriptionKey.SCREEN))
    // The same pixels in other rows and columns.
    assertNotEquals(base, key(picture(), w = height, h = width))
  }

  @Test
  fun rowsLeftOut_suchAsTheStatusBar_doNotChangeTheKey() {
    val clockChanged = picture()
    clockChanged[3] = 0
    val contentChanged = picture()
    contentChanged[width * 20] = 0
    val base = key(picture(), skipTop = 5, skipBottom = 4)
    assertEquals(base, key(clockChanged, skipTop = 5, skipBottom = 4))
    assertNotEquals(base, key(contentChanged, skipTop = 5, skipBottom = 4))
    assertNotEquals(key(picture()), key(clockChanged))
  }

  @Test
  fun nothingLeft_hasNoKey() {
    assertNull(key(picture(), skipTop = 40, skipBottom = 30))
  }
}
