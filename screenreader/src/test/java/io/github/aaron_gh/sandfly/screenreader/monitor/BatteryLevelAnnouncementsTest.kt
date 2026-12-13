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

import io.github.aaron_gh.sandfly.screenreader.monitor.BatteryLevelAnnouncements.Companion.intervalEndedBetween
import io.github.aaron_gh.sandfly.screenreader.monitor.BatteryLevelAnnouncements.Companion.nextTickDelay
import io.github.aaron_gh.sandfly.screenreader.monitor.BatteryLevelAnnouncements.Companion.parse
import io.github.aaron_gh.sandfly.screenreader.monitor.BatteryLevelAnnouncements.Companion.parseLevels
import io.github.aaron_gh.sandfly.screenreader.monitor.BatteryLevelAnnouncements.Companion.reachesLevel
import io.github.aaron_gh.sandfly.screenreader.monitor.BatteryLevelAnnouncements.Companion.reachesStep
import io.github.aaron_gh.sandfly.screenreader.monitor.BatteryLevelAnnouncements.Interval
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BatteryLevelAnnouncementsTest {
  private val minute = 60_000L

  @Test
  fun parse_readsEveryValueOfTheList() {
    assertNull(parse("off"))
    assertNull(parse(null))
    assertNull(parse("unknown"))
    assertEquals(Interval(percent = 5), parse("percent_5"))
    assertEquals(Interval(percent = 10), parse("percent_10"))
    assertEquals(Interval(minutes = 15), parse("minutes_15"))
    assertEquals(Interval(minutes = 30), parse("minutes_30"))
    assertEquals(Interval(minutes = 60), parse("minutes_60"))
  }

  @Test
  fun parse_readsChosenLevels() {
    assertEquals(
      Interval(levels = setOf(10, 25, 70)),
      parse("levels", setOf("70", "10", "25", "abc", "0", "101")),
    )
    assertEquals(Interval(levels = emptySet()), parse("levels", null))
    assertEquals(Interval(percent = 10), parse("percent_10", setOf("20")))
  }

  @Test
  fun parseLevels_keepsOnlyPercentages() {
    assertEquals(setOf(5, 95), parseLevels(setOf("5", "95", "-5", "", "x")))
    assertEquals(emptySet<Int>(), parseLevels(null))
  }

  @Test
  fun reachesLevel_whileDischarging_atEachChosenLevel() {
    val levels = setOf(10, 20, 25, 50, 70)
    assertTrue(reachesLevel(26, 25, levels))
    assertTrue(reachesLevel(71, 70, levels))
    assertFalse(reachesLevel(25, 24, levels))
    assertFalse(reachesLevel(30, 26, levels))
    assertFalse(reachesLevel(40, 30, levels))
    // A jump over a level.
    assertTrue(reachesLevel(52, 48, levels))
    assertFalse(reachesLevel(26, 25, emptySet()))
  }

  @Test
  fun reachesLevel_whileCharging_atEachChosenLevel() {
    val levels = setOf(10, 20, 25, 50, 70)
    assertTrue(reachesLevel(24, 25, levels))
    assertTrue(reachesLevel(49, 50, levels))
    assertFalse(reachesLevel(50, 51, levels))
    assertFalse(reachesLevel(51, 69, levels))
    assertTrue(reachesLevel(68, 72, levels))
  }

  @Test
  fun reachesLevel_unchangedLevel_isNotReached() {
    assertFalse(reachesLevel(25, 25, setOf(25)))
  }

  @Test
  fun reachesStep_whileDischarging_atEachMultiple() {
    assertTrue(reachesStep(21, 20, 10))
    assertFalse(reachesStep(20, 19, 10))
    assertFalse(reachesStep(29, 21, 10))
    assertTrue(reachesStep(1, 0, 10))
    assertTrue(reachesStep(6, 5, 5))
    assertFalse(reachesStep(7, 6, 5))
  }

  @Test
  fun reachesStep_whileCharging_atEachMultiple() {
    assertTrue(reachesStep(19, 20, 10))
    assertFalse(reachesStep(20, 21, 10))
    assertTrue(reachesStep(99, 100, 10))
    assertTrue(reachesStep(94, 95, 5))
    assertFalse(reachesStep(95, 99, 5))
  }

  @Test
  fun reachesStep_aJumpOverAMultiple() {
    assertTrue(reachesStep(21, 19, 10))
    assertTrue(reachesStep(18, 22, 10))
    assertTrue(reachesStep(34, 26, 5))
  }

  @Test
  fun reachesStep_noChangeOrNoStep_isFalse() {
    assertFalse(reachesStep(20, 20, 10))
    assertFalse(reachesStep(21, 20, 0))
  }

  @Test
  fun nextTickDelay_countsFromWhenTheSettingStarted() {
    val since = 1_000_000L
    val interval = 15 * minute
    assertEquals(interval, nextTickDelay(since, since, interval))
    assertEquals(10 * minute, nextTickDelay(since + 5 * minute, since, interval))
    // A tick that ran a little late still keeps to the intervals.
    assertEquals(interval - 50, nextTickDelay(since + interval + 50, since, interval))
    // After the screen was off for a while, the next interval end.
    assertEquals(4 * minute, nextTickDelay(since + 41 * minute, since, interval))
  }

  @Test
  fun nextTickDelay_beforeTheStartOrWithNoInterval() {
    assertEquals(15 * minute, nextTickDelay(0L, 1_000L, 15 * minute))
    assertEquals(0L, nextTickDelay(1_000L, 0L, 0L))
  }

  @Test
  fun intervalEndedBetween_whileTheScreenWasOff() {
    val since = 1_000_000L
    val hour = 60 * minute
    // Off from minute 50 to minute 70: the first hour ended meanwhile.
    assertTrue(intervalEndedBetween(since, since + 50 * minute, since + 70 * minute, hour))
    // Off from minute 5 to minute 50: no hour ended.
    assertFalse(intervalEndedBetween(since, since + 5 * minute, since + 50 * minute, hour))
    // Off at the start, on exactly at the end of the first hour.
    assertTrue(intervalEndedBetween(since, since, since + hour, hour))
    // Off for several hours: one end is enough.
    assertTrue(intervalEndedBetween(since, since + 10 * minute, since + 5 * hour, hour))
  }

  @Test
  fun intervalEndedBetween_noTimeOrNoInterval_isFalse() {
    assertFalse(intervalEndedBetween(0L, 30 * minute, 30 * minute, 15 * minute))
    assertFalse(intervalEndedBetween(0L, 30 * minute, 10 * minute, 15 * minute))
    assertFalse(intervalEndedBetween(0L, 0L, 60 * minute, 0L))
  }
}
