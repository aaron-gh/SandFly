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

package io.github.aaron_gh.sandfly.utils.output

import io.github.aaron_gh.sandfly.utils.output.MediaVolumeDucking.Duck
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MediaVolumeDuckingTest {
  private class FakeMedia : MediaVolumeDucking.MediaVolume {
    var current = 10
    var min = 0
    var playing = true
    var connected = "1,2"
    val set = mutableListOf<Int>()

    override fun volume() = current

    override fun minVolume() = min

    override fun setVolume(volume: Int) {
      current = volume
      set += volume
    }

    override fun canLower() = playing

    override fun outputs() = connected
  }

  private class FakeStore : MediaVolumeDucking.Store {
    var duck: Duck? = null

    override fun save(duck: Duck) {
      this.duck = duck
    }

    override fun load() = duck

    override fun clear() {
      duck = null
    }
  }

  private val media = FakeMedia()
  private val store = FakeStore()
  private val ducking = MediaVolumeDucking(media, store)

  @Test
  fun percentOf_readsPercentagesAndSystem() {
    assertEquals(MediaVolumeDucking.SYSTEM, MediaVolumeDucking.percentOf(null))
    assertEquals(MediaVolumeDucking.SYSTEM, MediaVolumeDucking.percentOf("system"))
    assertEquals(MediaVolumeDucking.SYSTEM, MediaVolumeDucking.percentOf("0"))
    assertEquals(MediaVolumeDucking.SYSTEM, MediaVolumeDucking.percentOf("100"))
    assertEquals(MediaVolumeDucking.SYSTEM, MediaVolumeDucking.percentOf("-5"))
    assertEquals(20, MediaVolumeDucking.percentOf("20"))
    assertEquals(5, MediaVolumeDucking.percentOf("5"))
  }

  @Test
  fun loweredVolume_roundsAndKeepsOneStep() {
    assertEquals(5, MediaVolumeDucking.loweredVolume(10, 0, 50))
    assertEquals(2, MediaVolumeDucking.loweredVolume(15, 0, 10))
    assertEquals(1, MediaVolumeDucking.loweredVolume(15, 0, 5))
    assertEquals(1, MediaVolumeDucking.loweredVolume(3, 0, 5))
    assertEquals(4, MediaVolumeDucking.loweredVolume(15, 4, 10))
  }

  @Test
  fun loweredVolume_lowVolumeIsKept() {
    assertEquals(1, MediaVolumeDucking.loweredVolume(1, 0, 10))
    assertEquals(0, MediaVolumeDucking.loweredVolume(0, 0, 10))
    assertEquals(3, MediaVolumeDucking.loweredVolume(3, 3, 10))
  }

  @Test
  fun systemDucking_lowersNothing() {
    assertFalse(ducking.isEnabled())
    ducking.lower()
    assertFalse(ducking.isLowered())
    assertTrue(media.set.isEmpty())
  }

  @Test
  fun lowerAndRestore_setsTheVolumeBack() {
    ducking.setPercent(30)
    ducking.lower()
    assertTrue(ducking.isLowered())
    assertEquals(3, media.current)
    assertEquals(Duck(10, 3, "1,2"), store.duck)

    ducking.restore()
    assertFalse(ducking.isLowered())
    assertEquals(10, media.current)
    assertNull(store.duck)
  }

  @Test
  fun lower_twiceLowersOnce() {
    ducking.setPercent(50)
    ducking.lower()
    ducking.lower()
    assertEquals(listOf(5), media.set)
  }

  @Test
  fun lower_withoutMediaPlayingDoesNothing() {
    media.playing = false
    ducking.setPercent(50)
    ducking.lower()
    assertFalse(ducking.isLowered())
    assertTrue(media.set.isEmpty())
    assertNull(store.duck)
  }

  @Test
  fun restore_keepsAVolumeChangedMeanwhile() {
    ducking.setPercent(50)
    ducking.lower()
    media.current = 7
    ducking.restore()
    assertEquals(7, media.current)
    assertEquals(listOf(5), media.set)
    assertFalse(ducking.isLowered())
    assertNull(store.duck)
  }

  @Test
  fun restore_onOtherOutputsSetsNothing() {
    ducking.setPercent(50)
    ducking.lower()
    media.connected = "1,2,3"
    ducking.restore()
    assertEquals(listOf(5), media.set)
  }

  @Test
  fun setPercent_restoresALoweredVolume() {
    ducking.setPercent(50)
    ducking.lower()
    assertTrue(ducking.setPercent(MediaVolumeDucking.SYSTEM))
    assertEquals(10, media.current)
    assertFalse(ducking.isLowered())
    assertFalse(ducking.setPercent(MediaVolumeDucking.SYSTEM))
  }

  @Test
  fun restoreSaved_setsBackAVolumeLeftLowered() {
    store.duck = Duck(12, 4, "1,2")
    media.current = 4
    ducking.restoreSaved()
    assertEquals(12, media.current)
    assertNull(store.duck)
  }

  @Test
  fun restoreSaved_keepsAVolumeChangedSince() {
    store.duck = Duck(12, 4, "1,2")
    media.current = 6
    ducking.restoreSaved()
    assertEquals(6, media.current)
    assertTrue(media.set.isEmpty())
    assertNull(store.duck)
  }

  @Test
  fun beforeChange_getsEachVolumeBeforeItIsSet() {
    val told = mutableListOf<Int>()
    ducking.setBeforeChange { volume ->
      // Told before the change.
      assertEquals(if (told.isEmpty()) 10 else 5, media.current)
      told += volume
    }
    ducking.setPercent(50)
    ducking.lower()
    ducking.restore()
    assertEquals(listOf(5, 10), told)
  }
}
