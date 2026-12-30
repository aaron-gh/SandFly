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

import android.graphics.Bitmap
import android.graphics.Rect
import android.provider.MediaStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ImageSharerPicturesTest {
  @Test
  fun pictureValues_saveAPendingPngInScreenshots() {
    val values = ImageSharer.pictureValues("SandFly-20261230-120000-000.png")
    assertEquals(
      "SandFly-20261230-120000-000.png",
      values.getAsString(MediaStore.MediaColumns.DISPLAY_NAME),
    )
    assertEquals("image/png", values.getAsString(MediaStore.MediaColumns.MIME_TYPE))
    assertEquals("Pictures/Screenshots", values.getAsString(MediaStore.MediaColumns.RELATIVE_PATH))
    assertEquals(1, values.getAsInteger(MediaStore.MediaColumns.IS_PENDING))
  }

  @Test
  fun crop_takesTheFocusedItem() {
    val screenshot = Bitmap.createBitmap(100, 200, Bitmap.Config.ARGB_8888)
    val part = ImageSharer.crop(screenshot, Rect(10, 20, 60, 120))!!
    assertEquals(50, part.width)
    assertEquals(100, part.height)
    assertSame(screenshot, ImageSharer.crop(screenshot, null))
  }

  @Test
  fun crop_ofAnItemOffTheScreen_givesNothing() {
    val screenshot = Bitmap.createBitmap(100, 200, Bitmap.Config.ARGB_8888)
    assertNull(ImageSharer.crop(screenshot, Rect(150, 250, 200, 300)))
  }
}
