/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.screenreader.notifications

import android.app.AlarmManager
import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.robolectric.RuntimeEnvironment
import java.time.Instant
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowAlarmManager

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SpokenSchedulesTest {
  private val chicago = TimeZone.getTimeZone("America/Chicago")

  private fun utc(text: String) = Instant.parse(text).toEpochMilli()

  @Test
  fun timeIsSaidInTheNotificationVoiceUntilAVoiceIsChosenForIt() {
    val prefs =
      RuntimeEnvironment.getApplication()
        .getSharedPreferences("clock-voice", Context.MODE_PRIVATE)
    assertEquals(
      NotificationSettings.CLOCK_VOICE_NOTIFICATIONS,
      NotificationSettings.read(prefs).clockVoiceProfile,
    )

    prefs.edit().putString(NotificationSettings.Companion.Keys.CLOCK_VOICE_PROFILE, "").commit()
    assertEquals("", NotificationSettings.read(prefs).clockVoiceProfile)
  }

  @Test
  fun turningTimeAnnouncementsOnAgainRestoresTheInterval() {
    val prefs =
      RuntimeEnvironment.getApplication()
        .getSharedPreferences("clock-toggle", Context.MODE_PRIVATE)
    prefs.edit().clear().putString(SpokenSchedules.KEY_CLOCK_INTERVAL, "30").commit()

    assertFalse(SpokenSchedules.toggleClock(prefs))
    assertEquals(0, NotificationSettings.int(prefs, SpokenSchedules.KEY_CLOCK_INTERVAL, -1))

    assertTrue(SpokenSchedules.toggleClock(prefs))
    assertEquals(30, NotificationSettings.int(prefs, SpokenSchedules.KEY_CLOCK_INTERVAL, -1))
  }

  @Test
  fun turningTimeAnnouncementsOnWithNoIntervalSetUsesTheDefault() {
    val prefs =
      RuntimeEnvironment.getApplication()
        .getSharedPreferences("clock-toggle-default", Context.MODE_PRIVATE)
    prefs.edit().clear().commit()

    assertTrue(SpokenSchedules.toggleClock(prefs))
    assertEquals(
      SpokenSchedules.DEFAULT_CLOCK_INTERVAL,
      NotificationSettings.int(prefs, SpokenSchedules.KEY_CLOCK_INTERVAL, -1),
    )
  }

  @Test
  fun intervalChosenBeforeTurningOffInSettingsIsRestored() {
    val prefs =
      RuntimeEnvironment.getApplication()
        .getSharedPreferences("clock-toggle-settings", Context.MODE_PRIVATE)
    prefs.edit().clear().commit()
    SpokenSchedules.rememberClockInterval(prefs, 15)
    SpokenSchedules.rememberClockInterval(prefs, 0)
    prefs.edit().putString(SpokenSchedules.KEY_CLOCK_INTERVAL, "0").commit()

    assertTrue(SpokenSchedules.toggleClock(prefs))
    assertEquals(15, NotificationSettings.int(prefs, SpokenSchedules.KEY_CLOCK_INTERVAL, -1))
  }

  @Test
  fun intervalInUseWhenSchedulesStartIsRestoredAfterTurningOffInSettings() {
    val context = RuntimeEnvironment.getApplication()
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    prefs
      .edit()
      .remove(SpokenSchedules.KEY_CLOCK_LAST_INTERVAL)
      .putString(SpokenSchedules.KEY_CLOCK_INTERVAL, "15")
      .commit()
    val schedules = SpokenSchedules(context, {}, {})
    schedules.start()
    prefs.edit().putString(SpokenSchedules.KEY_CLOCK_INTERVAL, "0").commit()
    schedules.stop()

    assertTrue(SpokenSchedules.toggleClock(prefs))
    assertEquals(15, NotificationSettings.int(prefs, SpokenSchedules.KEY_CLOCK_INTERVAL, -1))
  }

  @Test
  fun quietHoursAcrossMidnightIncludeStartButNotEnd() {
    val quiet = SpokenSchedules.QuietHours(22 * 60, 7 * 60)
    assertTrue(quiet.contains(22 * 60))
    assertTrue(quiet.contains(23 * 60 + 59))
    assertTrue(quiet.contains(0))
    assertTrue(quiet.contains(6 * 60 + 59))
    assertFalse(quiet.contains(7 * 60))
    assertFalse(quiet.contains(12 * 60))
    assertFalse(quiet.contains(21 * 60 + 59))
  }

  @Test
  fun quietHoursWithinADay() {
    val quiet = SpokenSchedules.QuietHours(13 * 60, 15 * 60)
    assertFalse(quiet.contains(12 * 60 + 59))
    assertTrue(quiet.contains(13 * 60))
    assertTrue(quiet.contains(14 * 60 + 30))
    assertFalse(quiet.contains(15 * 60))
    assertFalse(SpokenSchedules.QuietHours(8 * 60, 8 * 60).contains(8 * 60))
  }

  @Test
  fun nextClockTimeSkipsQuietHours() {
    val utcZone = TimeZone.getTimeZone("UTC")
    val quiet = SpokenSchedules.QuietHours(22 * 60, 7 * 60)
    // 21:50: 22:00 to 06:45 are quiet, 07:00 is said.
    assertEquals(
      utc("2026-12-14T07:00:00Z"),
      SpokenSchedules.nextClockTime(utc("2026-12-13T21:50:00Z"), 15, utcZone, quiet),
    )
    // 21:31: 21:45 is before quiet hours.
    assertEquals(
      utc("2026-12-13T21:45:00Z"),
      SpokenSchedules.nextClockTime(utc("2026-12-13T21:31:00Z"), 15, utcZone, quiet),
    )
    // Inside quiet hours at 03:00.
    assertEquals(
      utc("2026-12-14T07:00:00Z"),
      SpokenSchedules.nextClockTime(utc("2026-12-14T03:00:00Z"), 60, utcZone, quiet),
    )
    // Quiet hours within a day: 13:00 to 15:00.
    assertEquals(
      utc("2026-12-13T15:00:00Z"),
      SpokenSchedules.nextClockTime(
        utc("2026-12-13T12:00:00Z"),
        60,
        utcZone,
        SpokenSchedules.QuietHours(13 * 60, 15 * 60),
      ),
    )
  }

  @Test
  fun quietHoursAreReadOnlyWhileOn() {
    val prefs =
      RuntimeEnvironment.getApplication()
        .getSharedPreferences("clock-quiet", Context.MODE_PRIVATE)
    prefs.edit().clear().putInt(SpokenSchedules.KEY_CLOCK_QUIET_START, 23 * 60).commit()
    assertEquals(null, SpokenSchedules.clockQuietHours(prefs))
    prefs.edit().putBoolean(SpokenSchedules.KEY_CLOCK_QUIET_HOURS, true).commit()
    assertEquals(SpokenSchedules.QuietHours(23 * 60, 7 * 60), SpokenSchedules.clockQuietHours(prefs))
  }

  @Test
  fun repeatedHourAfterFallBackGoesToTheNextHour() {
    // 1:00 CST, the second 1:00 of the night.
    assertEquals(
      utc("2026-11-01T08:00:00Z"),
      SpokenSchedules.nextClockTime(utc("2026-11-01T07:00:00.500Z"), 60, chicago),
    )
    // 2:30 CST.
    assertEquals(
      utc("2026-11-01T09:00:00Z"),
      SpokenSchedules.nextClockTime(utc("2026-11-01T08:30:00Z"), 60, chicago),
    )
  }

  @Test
  fun lastQuarterBeforeFallBackGoesToTheRepeatedOneOClock() {
    // 1:45 CDT; the clock shows 1:00 CST 15 minutes later.
    assertEquals(
      utc("2026-11-01T07:00:00Z"),
      SpokenSchedules.nextClockTime(utc("2026-11-01T06:45:00.100Z"), 15, chicago),
    )
  }

  @Test
  fun skippedHourInSpringGoesToThreeOClock() {
    // 1:30 CST; 2:00 does not happen, 3:00 CDT does.
    for (interval in listOf(60, 180)) {
      assertEquals(
        utc("2026-03-08T08:00:00Z"),
        SpokenSchedules.nextClockTime(utc("2026-03-08T07:30:00Z"), interval, chicago),
      )
    }
  }

  @Test
  fun alarmsAcrossClockChangesAlwaysMoveForward() {
    val zones = listOf(chicago, TimeZone.getTimeZone("Europe/London"), TimeZone.getTimeZone("Australia/Lord_Howe"))
    val days = listOf("2026-03-07T00:00:00Z", "2026-03-28T00:00:00Z", "2026-04-04T00:00:00Z",
      "2026-10-03T00:00:00Z", "2026-10-24T00:00:00Z", "2026-10-31T00:00:00Z")
    for (zone in zones) for (day in days) for (interval in listOf(15, 30, 60, 180)) {
      var now = utc(day)
      val end = now + 3 * 24 * 3_600_000L
      while (now < end) {
        val next = SpokenSchedules.nextClockTime(now, interval, zone)
        assertTrue("${zone.id} $interval at $now", next > now)
        assertTrue("${zone.id} $interval at $now", next - now <= (interval + 60) * 60_000L)
        now = next
      }
    }
  }

  @Test
  fun fallBackDayHasTwentyFiveHourlyAlarms() {
    var now = utc("2026-11-01T05:00:00Z") // midnight CDT
    var count = 0
    while (true) {
      now = SpokenSchedules.nextClockTime(now, 60, chicago)
      if (now > utc("2026-11-02T06:00:00Z")) break // midnight CST
      count++
    }
    assertEquals(25, count)
  }

  @Test
  fun batteryIsSaidAsAWordNotAPercentSign() {
    val context = RuntimeEnvironment.getApplication()
    assertEquals("76 percent", SpokenSchedules.batteryText(context, 76, 100))
    assertEquals("50 percent", SpokenSchedules.batteryText(context, 100, 200))
    assertEquals("", SpokenSchedules.batteryText(context, -1, 100))
  }

  @Test
  fun alarmsAndRemindersIsNeededOnlyWhileTheTimeIsSaidWithoutIt() {
    val context = RuntimeEnvironment.getApplication()
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    ShadowAlarmManager.setCanScheduleExactAlarms(false)
    prefs.edit().putString(SpokenSchedules.KEY_CLOCK_INTERVAL, "0").commit()
    assertFalse(SpokenSchedules.needsExactAlarms(context))
    prefs.edit().putString(SpokenSchedules.KEY_CLOCK_INTERVAL, "30").commit()
    assertTrue(SpokenSchedules.needsExactAlarms(context))
    ShadowAlarmManager.setCanScheduleExactAlarms(true)
    assertFalse(SpokenSchedules.needsExactAlarms(context))
  }

  @Test
  fun alarmNotesNameTheTimeExactnessAndLateness() {
    val zone = TimeZone.getTimeZone("UTC")
    val quarter = utc("2027-01-02T08:15:00Z")
    assertEquals(
      "Exact alarm for 08:15:00, set after start",
      SpokenSchedules.alarmSetNote(
        quarter,
        SpokenSchedules.ClockAlarm.EXACT,
        reason = "start",
        zone = zone,
      ),
    )
    val next =
      SpokenSchedules.alarmSetNote(
        quarter + 15 * 60_000L,
        SpokenSchedules.ClockAlarm.INEXACT,
        reason = null,
        zone = zone,
      )
    assertEquals("Inexact alarm for 08:30:00, Alarms and reminders off", next)
    assertEquals(
      "Alarm clock alarm for 08:15:00, set after settings changed",
      SpokenSchedules.alarmSetNote(
        quarter,
        SpokenSchedules.ClockAlarm.ALARM_CLOCK,
        reason = "settings changed",
        zone = zone,
      ),
    )
    assertEquals(
      "Alarm for 08:15:00 went off 155.2 s after it; screen on; time said; next: $next",
      SpokenSchedules.alarmFiredNote(quarter, 155_200L, "screen on", null, next, zone),
    )
    assertEquals(
      "Alarm went off; screen off; time not said: quiet hours",
      SpokenSchedules.alarmFiredNote(0L, 5L, "screen off", "quiet hours", null, zone),
    )
  }

  @Test
  fun startingTheScheduleNotesTheClockAlarm() {
    val context = RuntimeEnvironment.getApplication()
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    prefs.edit().putString(SpokenSchedules.KEY_CLOCK_INTERVAL, "15").commit()
    ShadowAlarmManager.setCanScheduleExactAlarms(true)
    ReportNotes.clockAlarms.clear()
    val schedules = SpokenSchedules(context, {}, {})
    schedules.start()
    schedules.stop()

    val notes = ReportNotes.clockAlarms.read().orEmpty()
    assertTrue(notes, notes.contains("Exact alarm for "))
    assertTrue(notes, notes.contains(", set after start"))
    prefs.edit().putString(SpokenSchedules.KEY_CLOCK_INTERVAL, "0").commit()
  }

  @Test
  fun useAlarmClockAlarmsSetsTheTimeAsTheNextAlarmClock() {
    val context = RuntimeEnvironment.getApplication()
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val alarms = context.getSystemService(AlarmManager::class.java)!!
    prefs
      .edit()
      .putString(SpokenSchedules.KEY_CLOCK_INTERVAL, "15")
      .putBoolean(SpokenSchedules.KEY_CLOCK_ALARM_CLOCK, true)
      .commit()
    ShadowAlarmManager.setCanScheduleExactAlarms(true)
    ReportNotes.clockAlarms.clear()
    val schedules = SpokenSchedules(context, {}, {})
    schedules.start()
    try {
      val next = alarms.nextAlarmClock
      assertNotNull(next)
      assertEquals(0L, next!!.triggerTime % (15 * 60_000L))
      assertTrue(next.triggerTime > System.currentTimeMillis())
      assertNotNull(next.showIntent)
      var notes = ReportNotes.clockAlarms.read().orEmpty()
      assertTrue(notes, notes.contains("Alarm clock alarm for "))

      // Turning the switch off sets an exact alarm instead.
      prefs.edit().putBoolean(SpokenSchedules.KEY_CLOCK_ALARM_CLOCK, false).commit()
      assertNull(alarms.nextAlarmClock)
      assertEquals(1, shadowOf(alarms).scheduledAlarms.size)
      notes = ReportNotes.clockAlarms.read().orEmpty()
      assertTrue(notes, notes.contains("Exact alarm for "))
    } finally {
      schedules.stop()
      prefs
        .edit()
        .putString(SpokenSchedules.KEY_CLOCK_INTERVAL, "0")
        .remove(SpokenSchedules.KEY_CLOCK_ALARM_CLOCK)
        .commit()
    }
    assertNull(alarms.nextAlarmClock)
  }

  @Test
  fun useAlarmClockAlarmsWithoutAlarmsAndRemindersSetsAnInexactAlarm() {
    val context = RuntimeEnvironment.getApplication()
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val alarms = context.getSystemService(AlarmManager::class.java)!!
    prefs
      .edit()
      .putString(SpokenSchedules.KEY_CLOCK_INTERVAL, "15")
      .putBoolean(SpokenSchedules.KEY_CLOCK_ALARM_CLOCK, true)
      .commit()
    ShadowAlarmManager.setCanScheduleExactAlarms(false)
    ReportNotes.clockAlarms.clear()
    val schedules = SpokenSchedules(context, {}, {})
    schedules.start()
    try {
      assertNull(alarms.nextAlarmClock)
      assertEquals(1, shadowOf(alarms).scheduledAlarms.size)
      val notes = ReportNotes.clockAlarms.read().orEmpty()
      assertTrue(notes, notes.contains("Inexact alarm for "))
    } finally {
      schedules.stop()
      ShadowAlarmManager.setCanScheduleExactAlarms(true)
      prefs
        .edit()
        .putString(SpokenSchedules.KEY_CLOCK_INTERVAL, "0")
        .remove(SpokenSchedules.KEY_CLOCK_ALARM_CLOCK)
        .commit()
    }
  }
}
