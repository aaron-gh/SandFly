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
import android.app.PendingIntent
import android.app.usage.UsageStatsManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.text.format.DateFormat
import androidx.annotation.MainThread
import androidx.annotation.VisibleForTesting
import androidx.core.content.ContextCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.EventTypeNotificationStateChangedFeedbackRule
import io.github.aaron_gh.sandfly.screenreader.notificationlist.NotificationListService
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.preference.BasePreferencesActivity
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Speech at set times: the time, every so often outside its quiet hours, and a summary of the
 * notifications once a day. The alarms are allowed while the device is idle (Doze), exact when SandFly has Alarms and
 * reminders, and set again after each one and when the settings, time or time zone change. With Use alarm clock alarms,
 * the time announcements are alarm clock alarms, which some phones don't delay as they do exact alarms.
 */
class SpokenSchedules(
  private val context: Context,
  /** Reads the summary of the notifications. */
  private val readSummary: () -> Unit,
  /** Says the time, in the voice its setting chooses. */
  private val sayTime: (CharSequence) -> Unit,
) {
  private val alarms = context.getSystemService(AlarmManager::class.java)
  private val prefs = SharedPreferencesUtils.getSharedPreferences(context)
  private val clockAction = context.packageName + ACTION_CLOCK_SUFFIX
  private val summaryAction = context.packageName + ACTION_SUMMARY_SUFFIX
  private val clockAlarm = alarmIntent(clockAction)
  private val summaryAlarm = alarmIntent(summaryAction)
  /** What an alarm clock alarm shows when its icon or time is chosen: Notifications > Summary and time. */
  private val clockShowIntent =
    PendingIntent.getActivity(
      context,
      0,
      Intent(context, SandFlyPreferencesActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        .putExtra(BasePreferencesActivity.FRAGMENT_NAME, NotificationSchedulesFragment::class.java.name),
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
  /** Keeps the CPU on until the speech starts, as the alarm's own wake lock ends on return. */
  private val wakeLock =
    context.getSystemService(PowerManager::class.java)
      ?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, WAKE_LOCK_TAG)
      ?.apply { setReferenceCounted(false) }
  private var started = false
  private var lastClockAt = 0L
  /** When the clock alarm is set for, to log how late it went off. */
  private var clockAlarmAt = 0L

  private val settingsListener =
    SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
      if (key == KEY_CLOCK_LAST_INTERVAL) return@OnSharedPreferenceChangeListener
      if (key == null || key.startsWith(CLOCK_PREFIX) || key.startsWith(SUMMARY_PREFIX)) {
        reschedule("settings changed")
      }
    }

  private val receiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context, intent: Intent) {
        if (!started) return
        when (intent.action) {
          clockAction -> {
            wakeLock?.acquire(CLOCK_WAKE_MS)
            onClock()
          }
          summaryAction -> {
            wakeLock?.acquire(SUMMARY_WAKE_MS)
            onSummary()
          }
          else -> reschedule(intent.action.orEmpty().substringAfterLast('.'))
        }
      }
    }

  @MainThread
  fun start() {
    if (started) return
    started = true
    prefs.registerOnSharedPreferenceChangeListener(settingsListener)
    val filter =
      IntentFilter().apply {
        addAction(clockAction)
        addAction(summaryAction)
        addAction(Intent.ACTION_TIME_CHANGED)
        addAction(Intent.ACTION_TIMEZONE_CHANGED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          addAction(AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED)
        }
      }
    ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    reschedule("start")
  }

  @MainThread
  fun stop() {
    if (!started) return
    started = false
    prefs.unregisterOnSharedPreferenceChangeListener(settingsListener)
    context.unregisterReceiver(receiver)
    alarms?.cancel(clockAlarm)
    alarms?.cancel(summaryAlarm)
    if (wakeLock?.isHeld == true) wakeLock.release()
  }

  private fun alarmIntent(action: String): PendingIntent =
    PendingIntent.getBroadcast(
      context,
      0,
      Intent(action).setPackage(context.packageName),
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

  /** Sets the alarms again after [reason], noting the clock alarm for problem reports. */
  private fun reschedule(reason: String) {
    val kind = schedule() ?: return
    ReportNotes.clockAlarms.add(alarmSetNote(clockAlarmAt, kind, reason))
  }

  /**
   * Sets the alarms. Returns the kind of the clock alarm, or null when the time isn't said at
   * intervals.
   */
  private fun schedule(): ClockAlarm? {
    val alarms = alarms ?: return null
    alarms.cancel(clockAlarm)
    alarms.cancel(summaryAlarm)
    val interval = NotificationSettings.int(prefs, KEY_CLOCK_INTERVAL, 0)
    val now = System.currentTimeMillis()
    var clockKind: ClockAlarm? = null
    if (interval > 0) {
      // Kept for the Time announcements on or off command, also when the interval was set before
      // it existed and is turned off later in settings.
      rememberClockInterval(prefs, interval)
      clockAlarmAt = nextClockTime(now, interval, quiet = clockQuietHours(prefs))
      clockKind =
        if (prefs.getBoolean(KEY_CLOCK_ALARM_CLOCK, false)) {
          setAlarmClock(alarms, clockAlarmAt)
        } else if (set(alarms, clockAlarmAt, clockAlarm)) {
          ClockAlarm.EXACT
        } else {
          ClockAlarm.INEXACT
        }
    }
    if (prefs.getBoolean(KEY_SUMMARY_DAILY, false)) {
      val minutes = NotificationSettings.int(prefs, KEY_SUMMARY_TIME, 8 * 60)
      set(alarms, nextDailyTime(now, minutes), summaryAlarm)
    }
    return clockKind
  }

  /**
   * Sets the clock alarm as an alarm clock alarm, which Android shows as the next alarm. Needs
   * Alarms and reminders; without it, the alarm is inexact.
   */
  private fun setAlarmClock(alarms: AlarmManager, at: Long): ClockAlarm {
    if (canScheduleExact(alarms)) {
      try {
        alarms.setAlarmClock(AlarmManager.AlarmClockInfo(at, clockShowIntent), clockAlarm)
        LogUtils.d(TAG, "Alarm clock alarm at %tT", at)
        return ClockAlarm.ALARM_CLOCK
      } catch (e: SecurityException) {
        // Alarms and reminders was turned off just now.
      }
    }
    return if (set(alarms, at, clockAlarm)) ClockAlarm.EXACT else ClockAlarm.INEXACT
  }

  /**
   * Sets an alarm that goes off in Doze too: exact with Alarms and reminders, otherwise when
   * Android chooses, which can be several minutes late. Returns whether it is exact.
   */
  private fun set(alarms: AlarmManager, at: Long, operation: PendingIntent): Boolean {
    if (canScheduleExact(alarms)) {
      try {
        alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, operation)
        LogUtils.d(TAG, "Exact alarm at %tT", at)
        return true
      } catch (e: SecurityException) {
        // Alarms and reminders was turned off just now.
      }
    }
    alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, operation)
    LogUtils.d(TAG, "Inexact alarm at %tT, Alarms and reminders is off", at)
    return false
  }

  private fun onClock() {
    val due = clockAlarmAt
    val now = System.currentTimeMillis()
    LogUtils.d(TAG, "Clock alarm %d ms after its time", now - due)
    val state = deviceState()
    val next = schedule()?.let { alarmSetNote(clockAlarmAt, it, reason = null) }
    val skipped = clockSkipReason(now)
    ReportNotes.clockAlarms.add(alarmFiredNote(due, now - due, state, skipped, next))
    if (skipped != null) {
      LogUtils.d(TAG, "Time not said: %s", skipped)
      return
    }
    lastClockAt = SystemClock.elapsedRealtime()
    val text = clockText(context, prefs.getString(KEY_CLOCK_FORMAT, null).orEmpty())
    if (text.isNotBlank()) sayTime(text)
  }

  /** Why the time isn't said for a clock alarm that went off at [now], or null when it is. */
  private fun clockSkipReason(now: Long): String? {
    val elapsed = SystemClock.elapsedRealtime()
    if (lastClockAt != 0L && elapsed - lastClockAt < MIN_CLOCK_GAP_MS) {
      return "said less than a minute before"
    }
    // An inexact alarm that went off late, inside quiet hours.
    val quiet = clockQuietHours(prefs)
    if (quiet != null && quiet.contains(minuteOfDay(now))) return "quiet hours"
    return null
  }

  /** The screen, Doze, Battery Saver and standby state when an alarm goes off, for the notes. */
  private fun deviceState(): String {
    val parts = ArrayList<String>()
    try {
      context.getSystemService(PowerManager::class.java)?.let { power ->
        parts += "screen " + if (power.isInteractive) "on" else "off"
        parts += "device idle " + if (power.isDeviceIdleMode) "on" else "off"
        parts += "Battery Saver " + if (power.isPowerSaveMode) "on" else "off"
        parts +=
          "battery optimization " +
            if (power.isIgnoringBatteryOptimizations(context.packageName)) "off" else "on"
      }
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        context.getSystemService(UsageStatsManager::class.java)?.let {
          parts += "standby bucket " + it.appStandbyBucket
        }
      }
    } catch (e: RuntimeException) {
      // A system service that failed leaves the rest of the state out.
      parts += "state not read"
    }
    return parts.joinToString(", ")
  }

  private fun onSummary() {
    reschedule("summary")
    readSummary()
  }

  /**
   * The quiet hours of the time announcements: the time isn't said from [start] up to [end], in
   * minutes after midnight. [end] before [start] crosses midnight; equal times are no quiet hours.
   */
  data class QuietHours(val start: Int, val end: Int) {
    fun contains(minuteOfDay: Int): Boolean = isBetween(minuteOfDay, start, end)
  }

  /** How the clock alarm is set, as the time announcement log names it. */
  enum class ClockAlarm(val note: String) {
    /** AlarmManager.setAlarmClock(), shown as the next alarm. */
    ALARM_CLOCK("Alarm clock alarm"),
    /** AlarmManager.setExactAndAllowWhileIdle(). */
    EXACT("Exact alarm"),
    /** AlarmManager.setAndAllowWhileIdle(), as Alarms and reminders is off. */
    INEXACT("Inexact alarm"),
  }

  companion object {
    private const val TAG = "SpokenSchedules"
    private const val WAKE_LOCK_TAG = "SandFly:SpokenSchedules"
    private const val ACTION_CLOCK_SUFFIX = ".SPOKEN_SCHEDULE_CLOCK"
    private const val ACTION_SUMMARY_SUFFIX = ".SPOKEN_SCHEDULE_SUMMARY"
    private const val CLOCK_WAKE_MS = 15_000L
    private const val SUMMARY_WAKE_MS = 60_000L
    private const val MINUTE_MS = 60_000L
    private const val MINUTES_PER_DAY = 24 * 60
    /** The clock is never said twice within this time, whatever the alarms do. */
    private const val MIN_CLOCK_GAP_MS = 60_000L
    private const val KEEP_FOR_SUMMARY_MS = 60_000L
    private const val RETRY_MS = 1_500L
    private const val CLOCK_PREFIX = "pref_notification_clock"
    private const val SUMMARY_PREFIX = "pref_notification_summary"
    /** Runs the summary's later lines, so that stopping notification speech drops them. */
    private val summaryHandler = Handler(Looper.getMainLooper())
    const val KEY_CLOCK_INTERVAL = "pref_notification_clock_interval"
    const val KEY_CLOCK_FORMAT = "pref_notification_clock_format"
    /** Sets the time announcements with AlarmManager.setAlarmClock(). */
    const val KEY_CLOCK_ALARM_CLOCK = "pref_notification_clock_alarm_clock"
    const val KEY_SUMMARY_DAILY = "pref_notification_summary_daily"
    const val KEY_SUMMARY_TIME = "pref_notification_summary_time"
    const val KEY_SUMMARY_NEWEST_FIRST = "pref_notification_summary_newest_first"
    const val KEY_SUMMARY_NAME = "pref_notification_summary_name"
    const val KEY_SUMMARY_GAP = "pref_notification_summary_gap"
    const val KEY_CLOCK_QUIET_HOURS = "pref_notification_clock_quiet_hours"
    const val KEY_CLOCK_QUIET_START = "pref_notification_clock_quiet_start"
    const val KEY_CLOCK_QUIET_END = "pref_notification_clock_quiet_end"
    const val DEFAULT_CLOCK_QUIET_START = 22 * 60
    const val DEFAULT_CLOCK_QUIET_END = 7 * 60
    /** The interval that turning time announcements on again sets. */
    const val KEY_CLOCK_LAST_INTERVAL = "pref_notification_clock_last_interval"
    /** The interval, in minutes, that turning time announcements on sets when none was set before. */
    const val DEFAULT_CLOCK_INTERVAL = 60

    /** Keeps [minutes], if above 0, as the interval that turning time announcements on sets. */
    @JvmStatic
    fun rememberClockInterval(prefs: SharedPreferences, minutes: Int) {
      if (minutes <= 0) return
      val value = minutes.toString()
      if (prefs.getString(KEY_CLOCK_LAST_INTERVAL, null) != value) {
        prefs.edit().putString(KEY_CLOCK_LAST_INTERVAL, value).apply()
      }
    }

    /**
     * Turns time announcements off, keeping the interval, or on at the interval kept, or every
     * [DEFAULT_CLOCK_INTERVAL] minutes when none was kept. The alarms follow the setting. Returns
     * whether time announcements are on.
     */
    @JvmStatic
    fun toggleClock(prefs: SharedPreferences): Boolean {
      val interval = NotificationSettings.int(prefs, KEY_CLOCK_INTERVAL, 0)
      if (interval > 0) {
        prefs
          .edit()
          .putString(KEY_CLOCK_LAST_INTERVAL, interval.toString())
          .putString(KEY_CLOCK_INTERVAL, "0")
          .apply()
        return false
      }
      val last = NotificationSettings.int(prefs, KEY_CLOCK_LAST_INTERVAL, 0)
      val restored = if (last > 0) last else DEFAULT_CLOCK_INTERVAL
      prefs.edit().putString(KEY_CLOCK_INTERVAL, restored.toString()).apply()
      return true
    }

    /** The quiet hours of the time announcements, or null while they are off. */
    fun clockQuietHours(prefs: SharedPreferences): QuietHours? {
      if (!prefs.getBoolean(KEY_CLOCK_QUIET_HOURS, false)) return null
      return QuietHours(
        NotificationSettings.int(prefs, KEY_CLOCK_QUIET_START, DEFAULT_CLOCK_QUIET_START)
          .coerceIn(0, MINUTES_PER_DAY - 1),
        NotificationSettings.int(prefs, KEY_CLOCK_QUIET_END, DEFAULT_CLOCK_QUIET_END)
          .coerceIn(0, MINUTES_PER_DAY - 1),
      )
    }

    /** The minutes after midnight that the clock in [zone] shows at [at]. */
    fun minuteOfDay(at: Long, zone: TimeZone = TimeZone.getDefault()): Int =
      Math.floorMod(Math.floorDiv(at + zone.getOffset(at), MINUTE_MS), MINUTES_PER_DAY.toLong()).toInt()

    /**
     * A note that the clock alarm is set for [at], as [kind], after [reason], or without a reason
     * when null.
     */
    @VisibleForTesting
    internal fun alarmSetNote(
      at: Long,
      kind: ClockAlarm,
      reason: String?,
      zone: TimeZone = TimeZone.getDefault(),
    ): String {
      val note = StringBuilder(kind.note).append(" for ").append(clockOf(at, zone))
      if (kind == ClockAlarm.INEXACT) note.append(", Alarms and reminders off")
      if (reason != null) note.append(", set after ").append(reason)
      return note.toString()
    }

    /**
     * A note that the clock alarm for [due] went off [lateMs] after it, with the device [state],
     * why the time was [skipped], if it was, and the note of the [next] alarm.
     */
    @VisibleForTesting
    internal fun alarmFiredNote(
      due: Long,
      lateMs: Long,
      state: String,
      skipped: String?,
      next: String?,
      zone: TimeZone = TimeZone.getDefault(),
    ): String {
      val note = StringBuilder("Alarm")
      if (due > 0L) {
        note
          .append(" for ")
          .append(clockOf(due, zone))
          .append(" went off ")
          .append(String.format(Locale.ROOT, "%.1f s", lateMs / 1000.0))
          .append(" after it")
      } else {
        note.append(" went off")
      }
      note.append("; ").append(state)
      note.append(if (skipped == null) "; time said" else "; time not said: $skipped")
      if (next != null) note.append("; next: ").append(next)
      return note.toString()
    }

    private fun clockOf(at: Long, zone: TimeZone): String =
      SimpleDateFormat("HH:mm:ss", Locale.ROOT).apply { timeZone = zone }.format(Date(at))

    /**
     * The first minute after [now] at which the clock in [zone] shows a multiple of
     * [intervalMinutes] from midnight, outside [quiet]. Walks real minutes, so a clock change for
     * daylight saving time never gives a time at or before [now].
     */
    fun nextClockTime(
      now: Long,
      intervalMinutes: Int,
      zone: TimeZone = TimeZone.getDefault(),
      quiet: QuietHours? = null,
    ): Long {
      val interval = intervalMinutes.coerceAtLeast(1)
      var at = Math.floorDiv(now, MINUTE_MS) * MINUTE_MS + MINUTE_MS
      repeat(2 * MINUTES_PER_DAY) {
        val minuteOfDay = minuteOfDay(at, zone)
        if (minuteOfDay % interval == 0 && quiet?.contains(minuteOfDay) != true) return at
        at += MINUTE_MS
      }
      return now + interval * MINUTE_MS
    }

    /** The next time it is [minuteOfDay] minutes past midnight, after [now]. */
    fun nextDailyTime(now: Long, minuteOfDay: Int): Long {
      val calendar = Calendar.getInstance().apply {
        timeInMillis = now
        set(Calendar.HOUR_OF_DAY, minuteOfDay / 60)
        set(Calendar.MINUTE, minuteOfDay % 60)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
      if (calendar.timeInMillis <= now) calendar.add(Calendar.DAY_OF_YEAR, 1)
      return calendar.timeInMillis
    }

    private fun canScheduleExact(alarms: AlarmManager): Boolean =
      Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()

    /**
     * Whether the time is said at intervals but Alarms and reminders is off, so the alarms are
     * inexact and the time can be said minutes late.
     */
    fun needsExactAlarms(context: Context): Boolean {
      val alarms = context.getSystemService(AlarmManager::class.java) ?: return false
      val prefs = SharedPreferencesUtils.getSharedPreferences(context)
      return NotificationSettings.int(prefs, KEY_CLOCK_INTERVAL, 0) > 0 && !canScheduleExact(alarms)
    }

    /**
     * The battery level for {battery}, such as "76 percent", or empty when it is unknown. The word,
     * not the % sign, which some text-to-speech engines don't say.
     */
    fun batteryText(context: Context, level: Int, scale: Int): String {
      if (level < 0 || scale <= 0) return ""
      val percent = level * 100 / scale
      return context.resources.getQuantityString(R.plurals.notification_clock_battery, percent, percent)
    }

    /** The time as [format] says, with {time}, {date} and {battery} filled in. */
    fun clockText(context: Context, format: String): String {
      val now = Date()
      val battery = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
      val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
      val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
      val percent = batteryText(context, level, scale)
      val template = format.ifBlank { context.getString(R.string.notification_clock_format_default) }
      return NotificationText.tidySeparators(
        template
          .replace("{time}", DateFormat.getTimeFormat(context).format(now))
          .replace("{date}", DateFormat.getLongDateFormat(context).format(now))
          .replace("{battery}", percent)
      )
    }

    /**
     * Reads every notification in the shade, as the notification settings say how, with a
     * greeting and how many there are. Needs notification access. [speak] is given each line,
     * whether it interrupts, and whether it is the last.
     */
    @JvmStatic
    @MainThread
    fun readSummary(context: Context, speak: (CharSequence, Boolean, Boolean) -> Unit) {
      cancelSummary()
      readSummary(context, speak, retry = true)
    }

    private fun readSummary(
      context: Context,
      speak: (CharSequence, Boolean, Boolean) -> Unit,
      retry: Boolean,
    ) {
      val prefs = SharedPreferencesUtils.getSharedPreferences(context)
      val listener = NotificationListService.instance
      fun say(text: CharSequence, interrupt: Boolean = false, last: Boolean = true) =
        speak(text, interrupt, last)
      if (listener == null) {
        // The listener connects only while something needs it; it is needed now for a minute.
        if (retry && NotificationListService.isAccessGranted(context)) {
          NotificationListService.keepConnected(context, KEEP_FOR_SUMMARY_MS)
          summaryHandler.postDelayed({ readSummary(context, speak, retry = false) }, RETRY_MS)
          return
        }
        say(context.getString(R.string.notification_summary_no_access), interrupt = true)
        return
      }
      val settings = NotificationSettings.read(prefs)
      val decider = NotificationDecider()
      val notifications =
        runCatching { listener.activeNotifications }.getOrNull().orEmpty()
          .filter { NotificationListService.isCounted(context, it) }
          .sortedBy { it.postTime }
          .let { if (prefs.getBoolean(KEY_SUMMARY_NEWEST_FIRST, false)) it.reversed() else it }
      val format = context.getString(R.string.notification_summary_item_format)
      val state = DeviceStateReader(context).read(settings)
      val lines =
        notifications.mapNotNull { sbn ->
          val info =
            NotificationInfo.from(sbn.packageName, NotificationReader.appName(context, sbn.packageName), sbn.notification)
          if (info.groupSummary || info.ongoing) return@mapNotNull null
          val category =
            EventTypeNotificationStateChangedFeedbackRule.getNotificationCategoryStateText(context, sbn.notification)
              .toString()
          decider.describe(info, settings, format, state, category)
        }
      val name = prefs.getString(KEY_SUMMARY_NAME, null).orEmpty().trim()
      val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
      val greeting =
        context.getString(
          when {
            hour < 12 -> R.string.notification_summary_morning
            hour < 18 -> R.string.notification_summary_afternoon
            else -> R.string.notification_summary_evening
          }
        )
      val intro =
        listOfNotNull(
            if (name.isEmpty()) greeting else context.getString(R.string.notification_summary_greeting_name, greeting, name),
            context.resources.getQuantityString(R.plurals.notification_summary_count, lines.size, lines.size),
          )
          .joinToString(" ")
      LogUtils.d(TAG, "Reading a summary of %d notifications", lines.size)
      say(intro, interrupt = true, last = lines.isEmpty())
      val gap = NotificationSettings.int(prefs, KEY_SUMMARY_GAP, 0).coerceIn(0, 10)
      if (gap == 0) {
        lines.forEachIndexed { index, line -> say(line, last = index == lines.lastIndex) }
        return
      }
      lines.forEachIndexed { index, line ->
        summaryHandler.postDelayed(
          { say(line, last = index == lines.lastIndex) },
          (index + 1) * gap * 1000L,
        )
      }
    }

    /** Drops the summary's lines that are still to be said. */
    @JvmStatic
    @MainThread
    fun cancelSummary() = summaryHandler.removeCallbacksAndMessages(null)
  }
}
