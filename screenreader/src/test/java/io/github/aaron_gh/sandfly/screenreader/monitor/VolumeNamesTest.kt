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

package io.github.aaron_gh.sandfly.screenreader.monitor

import android.media.AudioManager.STREAM_ACCESSIBILITY
import android.media.AudioManager.STREAM_MUSIC
import io.github.aaron_gh.sandfly.screenreader.monitor.VolumeNames.Companion.NAME_AGAIN_AFTER_MS
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class VolumeNamesTest {
  private val names = VolumeNames()

  @Test
  fun consecutiveAnnouncementsOfOneVolume_sayTheNameOnlyFirst() {
    assertTrue(names.saysName(STREAM_MUSIC, 1_000))
    assertFalse(names.saysName(STREAM_MUSIC, 2_000))
    assertFalse(names.saysName(STREAM_MUSIC, 2_000 + NAME_AGAIN_AFTER_MS))
  }

  @Test
  fun anotherVolume_saysItsName() {
    assertTrue(names.saysName(STREAM_MUSIC, 1_000))
    assertTrue(names.saysName(STREAM_ACCESSIBILITY, 1_500))
    assertTrue(names.saysName(STREAM_MUSIC, 2_000))
  }

  @Test
  fun afterAPause_theNameIsSaidAgain() {
    assertTrue(names.saysName(STREAM_MUSIC, 1_000))
    assertTrue(names.saysName(STREAM_MUSIC, 1_001 + NAME_AGAIN_AFTER_MS))
  }

  @Test
  fun afterForget_theNameIsSaidAgain() {
    assertTrue(names.saysName(STREAM_MUSIC, 1_000))
    names.forget()
    assertTrue(names.saysName(STREAM_MUSIC, 1_100))
  }
}
