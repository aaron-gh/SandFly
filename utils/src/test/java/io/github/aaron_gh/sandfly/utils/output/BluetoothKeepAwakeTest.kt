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

import android.media.AudioDeviceInfo
import io.github.aaron_gh.sandfly.utils.output.BluetoothKeepAwake.ALWAYS
import io.github.aaron_gh.sandfly.utils.output.BluetoothKeepAwake.OFF
import io.github.aaron_gh.sandfly.utils.output.BluetoothKeepAwake.durationOf
import io.github.aaron_gh.sandfly.utils.output.BluetoothKeepAwake.isBluetooth
import io.github.aaron_gh.sandfly.utils.output.BluetoothKeepAwake.noise
import io.github.aaron_gh.sandfly.utils.output.BluetoothKeepAwake.noiseLevelOf
import io.github.aaron_gh.sandfly.utils.output.BluetoothKeepAwake.remainingMs
import io.github.aaron_gh.sandfly.utils.output.BluetoothKeepAwake.withinDuration
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.sqrt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class BluetoothKeepAwakeTest {
  private val never = Long.MIN_VALUE

  @Test
  fun durationOf_readsTheListValues() {
    assertEquals(OFF, durationOf(null))
    assertEquals(OFF, durationOf("0"))
    assertEquals(30_000L, durationOf("30000"))
    assertEquals(900_000L, durationOf("900000"))
    assertEquals(ALWAYS, durationOf("-1"))
  }

  @Test
  fun durationOf_unknownValueIsOff() {
    assertEquals(OFF, durationOf("abc"))
    assertEquals(OFF, durationOf("-5"))
  }

  @Test
  fun noiseLevelOf_silentAndOutOfRangeAreDigitalSilence() {
    assertNull(noiseLevelOf(null))
    assertNull(noiseLevelOf(BluetoothKeepAwake.NOISE_SILENT))
    assertNull(noiseLevelOf("0"))
    assertNull(noiseLevelOf("-200"))
    assertEquals(-70, noiseLevelOf("-70"))
  }

  @Test
  fun off_neverPlays() {
    assertFalse(withinDuration(OFF, lastAudioAt = 1_000L, now = 1_001L))
  }

  @Test
  fun timed_playsUntilTheDurationAfterTheLastAudio() {
    assertTrue(withinDuration(60_000L, lastAudioAt = 1_000L, now = 1_000L))
    assertTrue(withinDuration(60_000L, lastAudioAt = 1_000L, now = 60_999L))
    assertFalse(withinDuration(60_000L, lastAudioAt = 1_000L, now = 61_000L))
  }

  @Test
  fun timed_withoutAudioYetDoesNotPlay() {
    assertFalse(withinDuration(60_000L, lastAudioAt = never, now = 0L))
  }

  @Test
  fun always_playsWithoutAudio() {
    assertTrue(withinDuration(ALWAYS, lastAudioAt = never, now = 10_000_000L))
  }

  @Test
  fun remainingMs_countsFromTheLastAudio() {
    assertEquals(45_000L, remainingMs(60_000L, lastAudioAt = 5_000L, now = 20_000L))
    assertEquals(0L, remainingMs(60_000L, lastAudioAt = 5_000L, now = 90_000L))
  }

  @Test
  fun remainingMs_alwaysAndOffHaveNoEnd() {
    assertNull(remainingMs(ALWAYS, lastAudioAt = 5_000L, now = 20_000L))
    assertNull(remainingMs(OFF, lastAudioAt = 5_000L, now = 20_000L))
  }

  @Test
  fun isBluetooth_coversBluetoothOutputsOnly() {
    assertTrue(isBluetooth(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP))
    assertTrue(isBluetooth(AudioDeviceInfo.TYPE_BLE_HEADSET))
    assertTrue(isBluetooth(AudioDeviceInfo.TYPE_HEARING_AID))
    assertFalse(isBluetooth(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER))
    assertFalse(isBluetooth(AudioDeviceInfo.TYPE_WIRED_HEADPHONES))
    assertFalse(isBluetooth(null))
  }

  @Test
  fun noise_silentIsDigitalZero() {
    assertTrue(noise(null, BluetoothKeepAwake.LOOP_FRAMES).all { it == 0.toShort() })
  }

  @Test
  fun noise_hasTheChosenLevel() {
    for (level in listOf(-90, -80, -70, -60, -50)) {
      val measured = rmsDb(noise(level, BluetoothKeepAwake.LOOP_FRAMES))
      assertTrue("$level dBFS measured $measured", abs(measured - level) < 1.0)
    }
  }

  @Test
  fun noise_isLouderAtHigherLevels() {
    val levels = listOf(-90, -80, -70, -60, -50).map { rmsDb(noise(it, 4_800)) }
    assertEquals(levels.sorted(), levels)
  }

  @Test
  fun noise_staysFarBelowFullScale() {
    val peak = noise(-50, BluetoothKeepAwake.LOOP_FRAMES).maxOf { abs(it.toInt()) }
    // -50 dBFS RMS is about 104 of 32767, and its peak about 180.
    assertTrue("peak $peak", peak in 100..200)
  }

  @Test
  fun noise_isTheSameEachTime() {
    assertTrue(noise(-70, 1_000).contentEquals(noise(-70, 1_000)))
  }

  private fun rmsDb(samples: ShortArray): Double {
    val sum = samples.sumOf { it.toDouble() * it.toDouble() }
    return 20 * log10(sqrt(sum / samples.size) / Short.MAX_VALUE)
  }
}
