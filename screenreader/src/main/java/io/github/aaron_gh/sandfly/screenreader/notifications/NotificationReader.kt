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

import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.text.SpannableString
import android.text.Spanned
import android.text.format.DateFormat
import android.text.style.LocaleSpan
import android.util.LruCache
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import androidx.annotation.MainThread
import androidx.annotation.VisibleForTesting
import androidx.core.content.ContextCompat
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.calls.CallerAnnouncer
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.EventTypeNotificationStateChangedFeedbackRule
import io.github.aaron_gh.sandfly.screenreader.feedbackpolicy.AppSpeechFilter
import io.github.aaron_gh.sandfly.screenreader.monitor.BatteryLevelAnnouncements
import io.github.aaron_gh.sandfly.screenreader.notificationlist.NotificationListService
import io.github.aaron_gh.sandfly.screenreader.scripting.Scripts
import io.github.aaron_gh.sandfly.screenreader.translation.AutomaticTranslation
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.CommandVoice
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.SpeechController
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles
import io.github.aaron_gh.sandfly.utils.SettingsUtils
import io.github.aaron_gh.sandfly.utils.mlkit.RemoteLanguageIdentifier
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import com.google.mlkit.nl.languageid.LanguageIdentifier
import java.util.Date
import java.util.Locale

/**
 * Reads notifications as the notification settings say: which ones, how, when, and what stops
 * them. Every notification that would be spoken passes through [handle], which reads it, sets it
 * aside for a delay, or leaves it unread, and records it in [NotificationHistory].
 *
 * Calls are not handled here, so the caller is always said.
 */
object NotificationReader {
  private const val TAG = "NotificationReader"
  /** The voice profile the result of a command or of a text edit is said with; empty for SandFly's. */
  const val KEY_COMMAND_VOICE = "pref_command_feedback_voice_profile"
  /** Whether that voice talks over SandFly's speech instead of waiting for it to end. */
  const val KEY_COMMAND_OVER_SPEECH = "pref_command_feedback_over_speech"
  /** The voice profile popups (toasts) are said with; empty for SandFly's. */
  const val KEY_POPUP_VOICE = "pref_popup_voice_profile"
  /** The voice profile keyboard echo is said with; empty for SandFly's. */
  const val KEY_KEYBOARD_ECHO_VOICE = "pref_keyboard_echo_voice_profile"
  /** The voice profile the caller of an incoming call is said with; empty for SandFly's. */
  const val KEY_CALLER_VOICE = "pref_caller_voice_profile"
  /** Whether that voice talks over SandFly's speech instead of waiting for it to end. */
  const val KEY_POPUP_OVER_SPEECH = "pref_popup_over_speech"
  /** Whether a popup waits for the one before it, or replaces it. On by default. */
  const val KEY_POPUP_QUEUE = "pref_popup_queue"
  /**
   * Whether the result of a command waits for the one before it, or interrupts it. On by default.
   */
  const val KEY_COMMAND_QUEUE = "pref_command_feedback_queue"
  private const val LANGUAGE_WAIT_MS = 600L
  private const val MAX_REPEATING = 10
  private const val VOLUME_KEY_PAIR_MS = 400L
  /** The most notifications set aside for a delay; older ones are dropped in a burst. */
  private const val MAX_WAITING = 20
  /** How often, and for how long at most, another voice waits for SandFly to stop speaking. */
  private const val QUIET_CHECK_MS = 200L
  private const val QUIET_WAIT_MS = 10_000L
  /**
   * The longest a notification in another voice waits for SandFly to stop speaking, kept below
   * [START_WAIT_MS].
   */
  private const val NOTIFICATION_QUIET_WAIT_MS = 45_000L
  /** The most voice profiles whose engines are kept running for notifications. */
  private const val MAX_VOICES = 8
  /**
   * The key in [voices] of SandFly's voice on an engine connection of its own, which reads
   * notifications at another volume than SandFly's speech plays at.
   */
  @VisibleForTesting internal const val SANDFLY_VOICE = "sandfly"
  /** How long after both volume keys go down their ups are taken. */
  private const val VOLUME_UP_WAIT_MS = 2_000L
  /** Marks the callbacks of readouts that wait for SandFly to be quiet, to drop them on stop. */
  private val QUIET_TOKEN = Any()
  /** Marks the callbacks of summary lines that wait for SandFly to be quiet. */
  private val SUMMARY_TOKEN = Any()
  /** The longest the stop settings stay on for a summary whose end isn't reported. */
  private const val SUMMARY_MAX_MS = 15 * 60_000L
  /**
   * How long after the screen turns on the lock screen notifications are read, so that the lock
   * screen has shown them and its own speech, which would interrupt them, has come first.
   */
  private const val LOCK_SCREEN_DELAY_MS = 1_000L
  /** How long the notification listener has to connect before the lock screen is read again. */
  private const val LOCK_SCREEN_RETRY_MS = 1_500L
  private const val LOCK_SCREEN_KEEP_LISTENER_MS = 60_000L
  /** Marks the callbacks of notifications waiting for the listener's Do Not Disturb ranking. */
  private val DND_TOKEN = Any()
  private const val DND_CHECK_MS = 200L
  private const val DND_CHECKS = 5
  /** How long the notification listener waits for a notification's accessibility event. */
  private const val EVENT_WAIT_MS = 1_500L
  /** How long a notification's accessibility event is remembered, and how many. */
  private const val EVENT_MEMORY_MS = 10_000L
  private const val MAX_RECENT_EVENTS = 50
  /** How long after a touch ends the notifications that arrived during it are read. */
  private const val AFTER_TOUCH_MS = 500L
  /**
   * The longest the first notification held for a touch waits for it to end, in case the end is
   * missed. Later ones don't extend it, so a touch that seems never to end doesn't gather them.
   */
  private const val TOUCH_WAIT_MS = 10_000L
  /** How often notifications handed to speech are checked for having been lost by it. */
  private const val SPEECH_CHECK_MS = 2_000L
  /** How long SandFly's speech can be quiet while reading a notification before it is ended. */
  private const val SPEECH_QUIET_MS = 6_000L
  /**
   * How long a notification handed to speech has to start while no other is read, which covers
   * waiting for SandFly to be quiet and a voice profile's engine starting and failing over to
   * SandFly's voice, before it is given up.
   */
  private const val START_WAIT_MS = 60_000L

  private val handler = Handler(Looper.getMainLooper())
  private var context: Context? = null
  private var feedback: Pipeline.FeedbackReturner? = null
  private var stopSpeech: Runnable? = null
  /** Stops one notification in SandFly's speech, by its completed action. */
  private var stopSpeechItem: ((SpeechController.UtteranceCompleteRunnable) -> Unit)? = null
  private var stateReader: DeviceStateReader? = null
  private var sensors: StopSensors? = null
  private var languageIdentifier: LanguageIdentifier? = null
  private var schedules: SpokenSchedules? = null
  private var batteryLevels: BatteryLevelAnnouncements? = null
  /** The voices of the voice profiles that notifications are read with, by profile ID. */
  private val voices = HashMap<String, NotificationVoice>()
  /**
   * Whether a summary is being read, from its start until its last line ends or it is stopped.
   * The stop settings apply meanwhile, as while a notification is read.
   */
  private var summaryReading = false
  /** The voice profile the summary is read with, empty for SandFly's own voice. */
  private var summaryVoiceKey = ""
  /** Counts summaries, so the end of one stopped earlier doesn't end the next. */
  private var summaryNumber = 0
  /** Whether the summary being read is of the lock screen notifications, which a touch stops. */
  private var lockScreenReading = false
  /** Whether the lock screen notifications were read since the screen turned on. */
  private var lockScreenReadThisWake = false
  private var isSandFlySpeaking: () -> Boolean = { false }
  private var isSilenced: (Boolean, Boolean) -> Boolean = { _, _ -> false }
  private var isTouching: () -> Boolean = { false }
  private var cachedSettings: NotificationSettings? = null
  private val decider = NotificationDecider()
  private val appNames = LruCache<String, String>(100)

  /** The notification being read now. */
  private var reading: Readout? = null
  /** Notifications handed to speech that haven't started. */
  private val queued = mutableListOf<Readout>()
  /** Notifications set aside for a delay. */
  private val waiting = mutableListOf<Readout>()
  /** Notifications for another voice than the one reading, read once it has finished. */
  private val heldForVoice = mutableListOf<Readout>()
  /** Notifications that arrived while the screen was touched, read once the touch ends. */
  private val heldForTouch = mutableListOf<Readout>()
  private val releaseHeld = Runnable { releaseTouchHeld() }
  /** Notifications read while the screen was off, said again until it turns on. */
  private val repeating = mutableListOf<Readout>()
  private var focusRequest: AudioFocusRequest? = null
  /** When a reading last gave back the audio focus it took, in uptime milliseconds. */
  private var focusAbandonedAt = -1L
  private var volumeUpDownAt = 0L
  private var volumeDownDownAt = 0L
  /** The volume keys whose ups are taken, after both went down to stop speech, and until when. */
  private val swallowVolumeUps = mutableSetOf<Int>()
  private var swallowVolumeUpsUntil = 0L

  private class Readout(
    val info: NotificationInfo,
    val decision: Decision,
    var text: CharSequence,
    val settings: NotificationSettings,
    /** Whether what happens to it goes in the history: not for a notification said again. */
    val recorded: Boolean = true,
  ) {
    var started = false
    var cancelled = false
    /** Whether it ended, read or not. */
    var done = false
    /** Whether speech was silenced when it was to be said. */
    var silenced = false
    /** Whether it is said in SandFly's voice after its voice profile's engine failed. */
    var fellBack = false
    /** The ID of the voice profile it is read with, or empty for SandFly's voice. */
    var voiceKey = ""
    /** When it was handed to speech. */
    var handedAt = 0L
    /** Since when SandFly's speech has been quiet while reading it, or 0. */
    var quietSince = 0L
    /** Whether its text went to translation, so SandFly's speech doesn't translate it again. */
    var translationChecked = false
    /** Whether its text is a translation. */
    var translated = false
    /** Its completed action in SandFly's speech, which identifies it there. */
    var speechAction: SpeechController.UtteranceCompleteRunnable? = null
    /** Its listener in its voice profile's engine, which identifies it there. */
    var voiceListener: NotificationVoice.Listener? = null
    val speak = Runnable { NotificationReader.speak(this) }

    fun copy() =
      Readout(info, decision, text, settings, recorded = false).also {
        it.translationChecked = translationChecked
        it.translated = translated
      }
  }

  private val stopAfterLimit = Runnable { stop() }
  private val checkSpeech = Runnable { checkSpeech() }
  private val repeat =
    object : Runnable {
      override fun run() {
        val context = context ?: return
        if (repeating.isEmpty() || ScreenState.isOn(context) || !settings(context).enabled) {
          repeating.clear()
          return
        }
        repeating.forEach { speak(it.copy(), repeat = true) }
        val minutes = repeating.first().settings.repeatMinutes
        if (minutes > 0) handler.postDelayed(this, minutes * 60_000L)
      }
    }

  private val screenOnReceiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context, intent: Intent) {
        repeating.clear()
        handler.removeCallbacks(repeat)
      }
    }

  private val settingsListener =
    SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
      if (key == null || key.startsWith("pref_notification") || key == NotificationSettings.Companion.Keys.ENABLED) {
        cachedSettings = null
      }
      if (key != null && key.startsWith("pref_notification")) decider.forget()
      if (
        key == NotificationSettings.Companion.Keys.VOICE_PROFILE ||
          key == NotificationSettings.Companion.Keys.CLOCK_VOICE_PROFILE ||
          key == BatteryLevelAnnouncements.KEY_VOICE ||
          key == KEY_COMMAND_VOICE ||
          key == KEY_POPUP_VOICE ||
          key == KEY_CALLER_VOICE ||
          key == KEY_KEYBOARD_ECHO_VOICE ||
          key == NotificationSettings.Companion.Keys.APPS ||
          key == NotificationSettings.Companion.Keys.RULES ||
          key == VoiceProfiles.PREF_IDS ||
          VoiceProfiles.isProfileKey(key) ||
          key == NotificationSettings.Companion.Keys.STREAM ||
          (isSandFlyVoiceKey(key) && usesOwnStream(prefs))
      ) {
        updateVoices(prefs)
      }
      // Turned back on, by any of its switches: the listener may have been released while it was
      // off.
      if (
        (key == NotificationSettings.Companion.Keys.ENABLED && prefs.getBoolean(key, true)) ||
          (key == context?.getString(R.string.pref_announce_caller_key) &&
            CallerAnnouncer.parse(prefs.getString(key, null)) != CallerAnnouncer.Mode.OFF)
      ) {
        context?.let { NotificationListService.onSandFlyStarted(it) }
      }
    }

  /**
   * Follows a change of Android's default speech engine, which [SANDFLY_VOICE] speaks with when no
   * voice profile is in use and SandFly has no engine of its own chosen.
   */
  private val defaultEngineObserver =
    object : ContentObserver(handler) {
      override fun onChange(selfChange: Boolean) {
        val context = context ?: return
        val prefs = SharedPreferencesUtils.getSharedPreferences(context)
        if (usesOwnStream(prefs)) updateVoices(prefs)
      }
    }

  /**
   * Whether notifications are read at another volume than SandFly's speech plays at, by
   * [SANDFLY_VOICE] on an engine connection of its own.
   */
  private fun usesOwnStream(prefs: SharedPreferences): Boolean =
    NotificationStream.of(prefs.getString(NotificationSettings.Companion.Keys.STREAM, null)) !=
      NotificationStream.SPEECH

  /**
   * Called when SandFly starts, with how to speak and how to stop notification speech, whether
   * SandFly is speaking, and whether its speech is silenced now, such as during a call. The
   * silence check counts audio playback only when its first value is false, and calls only
   * when its second value is false.
   */
  @JvmStatic
  @MainThread
  fun attach(
    context: Context,
    feedback: Pipeline.FeedbackReturner,
    stopSpeech: Runnable,
    stopSpeechItem: (SpeechController.UtteranceCompleteRunnable) -> Unit,
    isSandFlySpeaking: () -> Boolean,
    isSilenced: (overMedia: Boolean, duringCalls: Boolean) -> Boolean,
    isTouching: () -> Boolean,
  ) {
    if (this.context != null) detach()
    val app = context.applicationContext
    this.context = app
    this.feedback = feedback
    this.stopSpeech = stopSpeech
    this.stopSpeechItem = stopSpeechItem
    this.isSandFlySpeaking = isSandFlySpeaking
    this.isSilenced = isSilenced
    this.isTouching = isTouching
    cachedSettings = null
    stateReader = DeviceStateReader(app)
    sensors = StopSensors(app) { stop() }
    ContextCompat.registerReceiver(
      app,
      screenOnReceiver,
      IntentFilter(Intent.ACTION_SCREEN_ON),
      ContextCompat.RECEIVER_NOT_EXPORTED,
    )
    SharedPreferencesUtils.getSharedPreferences(app).registerOnSharedPreferenceChangeListener(settingsListener)
    runCatching {
      app.contentResolver.registerContentObserver(
        Settings.Secure.getUriFor(Settings.Secure.TTS_DEFAULT_SYNTH),
        false,
        defaultEngineObserver,
      )
    }
    schedules =
      SpokenSchedules(
          app,
          readSummary = { readSummary() },
          sayTime = { text -> announce(text, interrupt = false, clockProfile(settings(app))) },
        )
        .also { it.start() }
    batteryLevels =
      BatteryLevelAnnouncements(app) { text ->
        announce(text, interrupt = false, batteryProfile(app))
      }
        .also { it.start() }
    updateVoices(SharedPreferencesUtils.getSharedPreferences(app))
  }

  /** Called when SandFly stops. */
  @JvmStatic
  @MainThread
  fun detach() {
    val app = context ?: return
    cancelAll()
    schedules?.stop()
    schedules = null
    batteryLevels?.stop()
    batteryLevels = null
    voices.values.forEach { it.shutdown() }
    voices.clear()
    isSandFlySpeaking = { false }
    isSilenced = { _, _ -> false }
    isTouching = { false }
    cachedSettings = null
    runCatching { app.unregisterReceiver(screenOnReceiver) }
    SharedPreferencesUtils.getSharedPreferences(app).unregisterOnSharedPreferenceChangeListener(settingsListener)
    runCatching { app.contentResolver.unregisterContentObserver(defaultEngineObserver) }
    languageIdentifier?.close()
    languageIdentifier = null
    sensors?.stop()
    sensors = null
    stateReader = null
    feedback = null
    stopSpeech = null
    stopSpeechItem = null
    context = null
  }

  /** Tells which app is in front, for the rules. */
  @JvmStatic
  fun onActiveApp(packageName: CharSequence?) {
    if (packageName.isNullOrEmpty()) return
    stateReader?.foregroundApp = packageName.toString()
  }

  /** Whether a notification is being read now. */
  @JvmStatic val isReading: Boolean
    get() = reading?.started == true

  /**
   * Reads [notification], posted by [event]'s app, as the settings say, including what happens
   * while the screen is [touching] and while Do Not Disturb, [dnd], is on. Returns
   * false when it is left to the screen reader's usual speech: for calls, and when SandFly isn't
   * running.
   */
  @JvmStatic
  @MainThread
  fun handle(event: AccessibilityEvent, notification: Notification, touching: Boolean, dnd: Boolean): Boolean {
    val packageName = event.packageName?.toString() ?: return false
    if (readsFromListener() && notification.category != Notification.CATEGORY_CALL) {
      // The listener has the whole notification; the event may have only its public version.
      LogUtils.d(TAG, "Leaving a notification of %s to the listener", packageName)
      return true
    }
    noteEvent(packageName, notification)
    return handle(packageName, event, notification, touching, dnd)
  }

  /**
   * Whether notifications are read as the notification listener receives them, rather than from
   * their accessibility events: while the device is locked, when Android puts only a private
   * notification's public version in the event, which many apps leave out, so the event has no
   * notification at all.
   */
  @JvmStatic
  fun readsFromListener(): Boolean {
    val context = context ?: return false
    return NotificationListService.instance != null &&
      context.getSystemService(KeyguardManager::class.java)?.isDeviceLocked == true
  }

  /**
   * Handles a notification of [packageName], from its accessibility [event], or from the
   * notification listener when Android sent no event for it.
   */
  private fun handle(
    packageName: String,
    event: AccessibilityEvent?,
    notification: Notification,
    touching: Boolean,
    dnd: Boolean,
  ): Boolean {
    val context = context ?: return false
    if (stateReader == null) return false
    if (notification.category == Notification.CATEGORY_CALL) return false
    if (NotificationInfo.isSamsungPlaceholder(packageName, notification)) return true
    val touchBehavior = settings(context).touch
    if (touching && touchBehavior == TouchBehavior.SKIP) {
      noteUnread(packageName, notification, Outcome.TOUCHING)
      return true
    }
    // Read right away, or held until the touch ends.
    val hold = touching && touchBehavior == TouchBehavior.AFTER_TOUCH
    if (dnd) {
      when (settings(context).dnd) {
        DndMode.ALL -> {}
        DndMode.NONE -> {
          noteUnread(packageName, notification, Outcome.DO_NOT_DISTURB)
          return true
        }
        DndMode.ALLOWED -> {
          // The event is used after it is handled.
          @Suppress("DEPRECATION") val copy = event?.let { AccessibilityEvent.obtain(it) }
          whenDndDecided(packageName, notification, 1) { allowed ->
            if (allowed) read(packageName, copy, notification, hold)
            else noteUnread(packageName, notification, Outcome.DO_NOT_DISTURB)
          }
          return true
        }
      }
    }
    read(packageName, event, notification, hold)
    return true
  }

  /** Notifications that came as accessibility events lately, as [eventKey]s, and when. */
  private val recentEvents = ArrayDeque<Pair<String, Long>>()

  private fun eventKey(packageName: String, notification: Notification): String =
    "$packageName|${notification.`when`}|${notification.extras?.getCharSequence(Notification.EXTRA_TITLE)}"

  private fun noteEvent(packageName: String, notification: Notification) {
    val now = SystemClock.uptimeMillis()
    while (recentEvents.isNotEmpty() && now - recentEvents.first().second > EVENT_MEMORY_MS) {
      recentEvents.removeFirst()
    }
    while (recentEvents.size >= MAX_RECENT_EVENTS) recentEvents.removeFirst()
    recentEvents.addLast(eventKey(packageName, notification) to now)
  }

  /**
   * A new notification, or one whose text changed, that the notification listener received.
   * Android sends screen readers no accessibility event for a notification that Do Not Disturb
   * holds back, or for an update posted to alert only once, such as a camera app's latest motion
   * alert replacing the one before. If no event comes for it within [EVENT_WAIT_MS], it is handled
   * as an event would be. Progress and ongoing notifications are left out, as their text changes
   * as they run. [importance] is its channel's.
   */
  @JvmStatic
  @MainThread
  fun onListenerPosted(packageName: String, notification: Notification, importance: Int) {
    val context = context ?: return
    val flags = notification.flags
    if (packageName == context.packageName ||
      notification.category == Notification.CATEGORY_CALL ||
      notification.category == Notification.CATEGORY_PROGRESS ||
      (notification.extras?.getInt(Notification.EXTRA_PROGRESS_MAX, 0) ?: 0) > 0 ||
      flags and (Notification.FLAG_ONGOING_EVENT or Notification.FLAG_FOREGROUND_SERVICE) != 0 ||
      flags and Notification.FLAG_GROUP_SUMMARY != 0 ||
      importance < NotificationManager.IMPORTANCE_LOW ||
      !settings(context).enabled
    ) {
      return
    }
    val key = eventKey(packageName, notification)
    handler.postDelayed(
      {
        if (readsFromListener() || recentEvents.none { it.first == key }) {
          LogUtils.d(TAG, "No accessibility event for a notification of %s; handling it", packageName)
          val dnd = SettingsUtils.getDoNotDisturbState(context) > 0
          handle(packageName, null, notification, touching = isTouching(), dnd = dnd)
        }
      },
      EVENT_WAIT_MS,
    )
  }

  /**
   * Plays the SandFly notification sound for [notification], from [event], when SandFly posted it on
   * a channel that has no sound, since its main channel is silent and some phones, such as
   * Samsung's, don't let the user pick a sound for it. Nothing plays during Do Not Disturb unless
   * it lets the notification through.
   */
  @JvmStatic
  @MainThread
  fun playOwnNotificationSound(event: AccessibilityEvent, notification: Notification, dnd: Boolean) {
    val context = context ?: return
    val feedback = feedback ?: return
    if (event.packageName?.toString() != context.packageName) return
    val channel =
      context.getSystemService(NotificationManager::class.java)
        ?.getNotificationChannel(notification.channelId ?: return) ?: return
    if (!ownNotificationSounds(notification, channel.importance, channel.sound != null)) return
    if (dnd &&
      NotificationListService.instance?.matchesInterruptionFilter(context.packageName, notification) != true
    ) {
      return
    }
    feedback.returnFeedback(EVENT_ID_UNTRACKED, Feedback.sound(R.raw.sandfly_notification))
  }

  /**
   * Whether a notification of SandFly's own gets the SandFly notification sound: one that alerts,
   * on a channel of at least default [importance] without a sound of its own, and that isn't
   * ongoing or a progress bar.
   */
  @JvmStatic
  fun ownNotificationSounds(notification: Notification, importance: Int, channelHasSound: Boolean): Boolean =
    !channelHasSound &&
      importance >= NotificationManager.IMPORTANCE_DEFAULT &&
      notification.flags and
        (Notification.FLAG_ONGOING_EVENT or Notification.FLAG_FOREGROUND_SERVICE) == 0 &&
      notification.category != Notification.CATEGORY_PROGRESS &&
      (notification.extras?.getInt(Notification.EXTRA_PROGRESS_MAX, 0) ?: 0) <= 0 &&
      !(notification.extras?.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE) ?: false)

  /** Whether a call is announced while Do Not Disturb is on. */
  @JvmStatic
  @MainThread
  fun callAllowedDuringDnd(event: AccessibilityEvent, notification: Notification): Boolean {
    val packageName = event.packageName?.toString() ?: return false
    return callAllowedDuringDnd(packageName, notification)
  }

  /** Whether a call of [packageName] is announced while Do Not Disturb is on. */
  @JvmStatic
  @MainThread
  fun callAllowedDuringDnd(packageName: String, notification: Notification): Boolean {
    val context = context ?: return false
    return when (settings(context).dnd) {
      DndMode.ALL -> true
      DndMode.NONE -> false
      DndMode.ALLOWED ->
        NotificationListService.instance?.matchesInterruptionFilter(packageName, notification) == true
    }
  }

  /** Whether a call is announced while Do Not Disturb is on, using a known listener check. */
  @JvmStatic
  @MainThread
  fun callAllowedDuringDnd(allowedByFilter: Boolean): Boolean {
    val context = context ?: return false
    return when (settings(context).dnd) {
      DndMode.ALL -> true
      DndMode.NONE -> false
      DndMode.ALLOWED -> allowedByFilter
    }
  }

  /**
   * Tells [then] whether Do Not Disturb lets [notification] through. The listener can have the
   * notification's ranking a moment after the accessibility event, so it is asked again a few
   * times. Without notification access, nothing is let through.
   */
  private fun whenDndDecided(packageName: String, notification: Notification, attempt: Int, then: (Boolean) -> Unit) {
    val listener = NotificationListService.instance
    val allowed = listener?.matchesInterruptionFilter(packageName, notification)
    if (listener == null || allowed != null || attempt >= DND_CHECKS) {
      LogUtils.d(TAG, "Do Not Disturb lets a notification of %s through: %s", packageName, allowed)
      then(allowed == true)
      return
    }
    handler.postAtTime(
      { whenDndDecided(packageName, notification, attempt + 1, then) },
      DND_TOKEN,
      SystemClock.uptimeMillis() + DND_CHECK_MS,
    )
  }

  /** Called when a touch of the screen ends, to read the notifications that arrived during it. */
  @JvmStatic
  @MainThread
  fun onTouchEnded() {
    if (heldForTouch.isEmpty()) return
    handler.removeCallbacks(releaseHeld)
    handler.postDelayed(releaseHeld, AFTER_TOUCH_MS)
  }

  private fun releaseTouchHeld() {
    handler.removeCallbacks(releaseHeld)
    val held = heldForTouch.toList()
    heldForTouch.clear()
    LogUtils.d(TAG, "Reading %d notifications held while the screen was touched", held.size)
    held.forEach { schedule(it) }
  }

  private fun read(
    packageName: String,
    event: AccessibilityEvent?,
    notification: Notification,
    holdForTouch: Boolean,
  ) {
    val context = context ?: return
    val stateReader = stateReader ?: return
    val settings = settings(context)
    val info = NotificationInfo.from(packageName, appName(context, packageName), notification)
    val categoryName =
      EventTypeNotificationStateChangedFeedbackRule.getNotificationCategoryStateText(context, notification)
        .toString()
    val time = DateFormat.getTimeFormat(context).format(Date(info.postedAtMillis.takeIf { it > 0 } ?: System.currentTimeMillis()))
    val decision =
      decider.decide(info, settings, stateReader.read(settings), System.currentTimeMillis(), categoryName, time)
    var text: CharSequence = decision.text
    if (decision.read) {
      // Scripts that change spoken notifications see the text the settings made, also for one
      // from the notification listener, which comes without an event.
      @Suppress("DEPRECATION")
      val scriptEvent =
        event
          ?: AccessibilityEvent.obtain(AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED).apply {
            setPackageName(packageName)
            className = Notification::class.java.name
            parcelableData = notification
            notification.extras?.getCharSequence(Notification.EXTRA_TEXT)?.let { this.text.add(it) }
          }
      Scripts.rewriteSpeech(AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED, scriptEvent, null, text)
        ?.let { text = it }
    }
    if (settings.history) {
      // A notification to be read is marked read once its speech starts.
      val outcome =
        when {
          !decision.read -> decision.outcome
          text.isBlank() -> Outcome.EMPTY
          else -> Outcome.WAITING
        }
      NotificationHistory.add(
        NotificationHistory.Entry(info, System.currentTimeMillis(), outcome, text.toString(), decision.rules)
      )
    }
    if (!decision.read || text.isBlank()) {
      LogUtils.d(TAG, "Not reading a notification of %s: %s", packageName, decision.outcome)
      return
    }
    val readout = Readout(info, decision, text, settings)
    val next = { if (holdForTouch) holdForTouch(readout) else schedule(readout) }
    // Private notifications aren't translated, so that their text is never sent to a service.
    val translated = { if (decision.private) next() else translate(context, readout, next) }
    if (settings.detectLanguage && !decision.private) {
      detectLanguage(context, readout) { translated() }
    } else {
      translated()
    }
  }

  /**
   * Translates [readout]'s text into the target language, while notifications are translated, then
   * runs [next].
   */
  private fun translate(context: Context, readout: Readout, next: () -> Unit) {
    if (!AutomaticTranslation.translatesNotifications()) return next()
    val original = readout.text
    AutomaticTranslation.translate(original) { text ->
      readout.translationChecked = true
      readout.translated = text !== original
      readout.text = text
      next()
    }
  }

  private fun holdForTouch(readout: Readout) {
    while (heldForTouch.size >= MAX_WAITING) record(heldForTouch.removeAt(0), Outcome.TOO_MANY)
    if (!isTouching()) {
      // The touch ended while the language, a translation or Do Not Disturb was looked up.
      handler.removeCallbacks(releaseHeld)
      handler.postDelayed(releaseHeld, AFTER_TOUCH_MS)
    } else if (heldForTouch.isEmpty()) {
      handler.postDelayed(releaseHeld, TOUCH_WAIT_MS)
    }
    heldForTouch += readout
    LogUtils.d(TAG, "Holding a notification of %s until the touch ends", readout.info.packageName)
  }

  /**
   * Records in the history a notification that SandFly left unread before the settings were
   * applied, such as one that arrived while Do Not Disturb was on.
   */
  @JvmStatic
  @MainThread
  fun noteUnread(event: AccessibilityEvent, notification: Notification, outcome: Outcome) {
    val packageName = event.packageName?.toString() ?: return
    noteUnread(packageName, notification, outcome)
  }

  private fun noteUnread(packageName: String, notification: Notification, outcome: Outcome) {
    val context = context ?: return
    if (notification.category == Notification.CATEGORY_CALL || !settings(context).history) return
    val info = NotificationInfo.from(packageName, appName(context, packageName), notification)
    NotificationHistory.add(NotificationHistory.Entry(info, System.currentTimeMillis(), outcome, info.content, emptyList()))
  }

  /**
   * Records in the history an incoming call, which is announced as calls always are, whatever the
   * notification settings say.
   */
  @JvmStatic
  @MainThread
  fun noteCall(event: AccessibilityEvent, notification: Notification) {
    val packageName = event.packageName?.toString() ?: return
    noteCall(packageName, notification)
  }

  /** Records in the history an incoming call of [packageName]. */
  @JvmStatic
  @MainThread
  fun noteCall(packageName: String, notification: Notification) {
    val context = context ?: return
    if (!settings(context).history) return
    val info = NotificationInfo.from(packageName, appName(context, packageName), notification)
    NotificationHistory.add(
      NotificationHistory.Entry(info, System.currentTimeMillis(), Outcome.CALL, info.content, emptyList())
    )
  }

  /** Reads every notification in the shade. Returns false when SandFly isn't running. */
  @JvmStatic
  @MainThread
  fun readSummary(): Boolean {
    val context = context ?: return false
    val settings = settings(context)
    stopSummary()
    summaryReading = true
    summaryNumber++
    summaryVoiceKey = announcingVoiceKey(context, settings)
    sensors?.start(settings)
    handler.postAtTime({ endSummary() }, SUMMARY_TOKEN, SystemClock.uptimeMillis() + SUMMARY_MAX_MS)
    SpokenSchedules.readSummary(context) { text, interrupt, last ->
      announceSummaryLine(text, interrupt, last)
    }
    return true
  }

  /** Says a line of the summary; the summary ends after the [last]. */
  private fun announceSummaryLine(text: CharSequence, interrupt: Boolean, last: Boolean) {
    val context = context ?: return
    if (!summaryReading) return
    val settings = settings(context)
    val overMedia = settings.media != MediaBehavior.SKIP
    val duringCalls = settings.duringCalls
    val voice = voiceFor(summaryVoiceKey)
    val number = summaryNumber
    val end = { if (summaryNumber == number) endSummary() }
    if (voice != null && !isSilenced(overMedia, duringCalls)) {
      whenSandFlyIsQuiet(SystemClock.uptimeMillis(), SUMMARY_TOKEN) {
        if (!summaryReading) return@whenSandFlyIsQuiet
        if (isSilenced(overMedia, duringCalls)) {
          if (last) endSummary()
          return@whenSandFlyIsQuiet
        }
        // Queued: readSummary has stopped the earlier summary, and flushing the engine would also
        // end a notification read in the same voice.
        voice.speak(
          text,
          flush = false,
          locale = null,
          listener = if (last) summaryEndListener(end) else null,
          usage = streamUsage(context, settings),
        )
      }
      return
    }
    announce(text, interrupt, profile = "", onDone = if (last) Runnable { end() } else null)
  }

  /** Calls [end] when the summary's last line is said in a voice profile, stopped or not. */
  private fun summaryEndListener(end: () -> Unit) =
    object : NotificationVoice.Listener {
      override fun onStart() {}

      override fun onDone(spoken: Boolean) = end()

      override fun onUnavailable() = end()
    }

  /**
   * Called when the screen turns on while the phone is locked: reads the notifications on the lock
   * screen once, with Read lock screen notifications when the screen turns on on. Nothing is said
   * when there are none or the phone is unlocked by then.
   */
  @JvmStatic
  @MainThread
  fun onScreenOnLocked() {
    val context = context ?: return
    if (lockScreenReadThisWake) return
    if (!SharedPreferencesUtils.getSharedPreferences(context).getBoolean(LockScreenNotifications.KEY, false)) {
      return
    }
    lockScreenReadThisWake = true
    // A summary being read, such as the daily one, goes on instead.
    if (summaryReading) return
    val settings = settings(context)
    summaryReading = true
    lockScreenReading = true
    summaryNumber++
    summaryVoiceKey = announcingVoiceKey(context, settings)
    val number = summaryNumber
    handler.postAtTime({ endSummary() }, SUMMARY_TOKEN, SystemClock.uptimeMillis() + SUMMARY_MAX_MS)
    // After the screen-on readout and what the lock screen says.
    handler.postAtTime(
      {
        whenSandFlyIsQuiet(SystemClock.uptimeMillis(), SUMMARY_TOKEN) {
          readLockScreen(number, retry = true)
        }
      },
      SUMMARY_TOKEN,
      SystemClock.uptimeMillis() + LOCK_SCREEN_DELAY_MS,
    )
  }

  private fun readLockScreen(number: Int, retry: Boolean) {
    val context = context ?: return
    if (summaryNumber != number || !summaryReading) return
    if (context.getSystemService(KeyguardManager::class.java)?.isKeyguardLocked != true) {
      endSummary()
      return
    }
    val lines = LockScreenNotifications.lines(context)
    if (lines == null) {
      // The listener connects only while something needs it, which this setting does; give it
      // time once, as after SandFly started.
      if (retry && NotificationListService.isAccessGranted(context)) {
        NotificationListService.keepConnected(context, LOCK_SCREEN_KEEP_LISTENER_MS)
        handler.postAtTime(
          { readLockScreen(number, retry = false) },
          SUMMARY_TOKEN,
          SystemClock.uptimeMillis() + LOCK_SCREEN_RETRY_MS,
        )
      } else {
        LogUtils.d(TAG, "Lock screen notifications not read: no notification listener")
        endSummary()
      }
      return
    }
    LogUtils.d(TAG, "Reading %d lock screen notifications", lines.size)
    if (lines.isEmpty()) {
      endSummary()
      return
    }
    sensors?.start(settings(context))
    lines.forEachIndexed { index, line ->
      announceSummaryLine(line, interrupt = false, last = index == lines.lastIndex)
    }
  }

  /**
   * Stops reading the lock screen notifications: when the screen is touched or turns off, or the
   * phone is unlocked. The screen turning off also lets them be read at the next screen on.
   */
  @JvmStatic
  @MainThread
  fun onLockScreenLeft(screenOff: Boolean) {
    if (screenOff) lockScreenReadThisWake = false
    if (!lockScreenReading) return
    LogUtils.d(TAG, "Stopping the lock screen notifications")
    // stopSummary stops a voice profile; the lines in SandFly's voice are stopped here.
    val sandFlyVoice = summaryVoiceKey.isEmpty()
    stopSummary()
    if (sandFlyVoice) stopSpeech?.run()
  }

  /** Stops the summary being read, if one is. */
  private fun stopSummary() {
    if (!summaryReading) return
    LogUtils.d(TAG, "Stopping the summary")
    SpokenSchedules.cancelSummary()
    handler.removeCallbacksAndMessages(SUMMARY_TOKEN)
    // SandFly's own voice is stopped by the speech that follows the user's action.
    if (summaryVoiceKey.isNotEmpty()) voices[summaryVoiceKey]?.stop()
    endSummary()
  }

  private fun endSummary() {
    if (!summaryReading) return
    summaryReading = false
    lockScreenReading = false
    summaryVoiceKey = ""
    handler.removeCallbacksAndMessages(SUMMARY_TOKEN)
    if (reading == null) sensors?.stop()
  }

  /**
   * Turns notification speech on or off, or the other way when [on] is null, and says which.
   * Returns the new state.
   */
  @JvmStatic
  @MainThread
  fun setSpeechOn(context: Context, on: Boolean?, announce: Boolean): Boolean {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val key = NotificationSettings.Companion.Keys.ENABLED
    val now = on ?: !prefs.getBoolean(key, true)
    prefs.edit().putBoolean(key, now).apply()
    if (!now) stop()
    if (announce) {
      feedback?.returnFeedback(
        EVENT_ID_UNTRACKED,
        Feedback.speech(
          context.getString(if (now) R.string.notification_speech_now_on else R.string.notification_speech_now_off),
          SpeakOptions.create()
            .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT)
            .setFlags(FeedbackItem.FLAG_FORCE_FEEDBACK_ALL),
        ),
      )
    }
    return now
  }

  /** Says again the last notification that was read. Returns false when there is none. */
  @JvmStatic
  @MainThread
  fun readLastAgain(): Boolean {
    val entry = NotificationHistory.lastRead() ?: return false
    val context = context ?: return false
    val settings = settings(context)
    val voiceProfile = settings.app(entry.info.packageName).voiceProfile
    speak(
      Readout(
        entry.info,
        Decision(Outcome.READ, entry.spoken, voiceProfile = voiceProfile),
        entry.spoken,
        settings,
        recorded = false,
      ),
      repeat = true,
    )
    return true
  }

  /** Stops the notification being read, and those waiting to be. */
  @JvmStatic
  @MainThread
  fun stop() {
    val current = reading
    LogUtils.d(TAG, "Stopping notification speech")
    cancelAll()
    if (current != null) record(current, Outcome.STOPPED)
    SpokenSchedules.cancelSummary()
    stopSpeech?.run()
    voices.values.forEach { it.stop() }
  }

  /**
   * Called when voice input, such as dictation, starts while speech plays from the speaker, so the
   * microphone doesn't pick up notifications: the one being read stops, and those handed to speech
   * or held behind them end unread, as speech is silenced. SandFly's speech is stopped by the
   * caller; the voice profiles' engines are stopped here.
   */
  @JvmStatic
  @MainThread
  fun onVoiceInputStarted() {
    val handed = listOfNotNull(reading) + queued
    if (handed.isEmpty()) return
    LogUtils.d(TAG, "Voice input started; silencing %d notifications", handed.size)
    handed.forEach {
      it.silenced = true
      it.cancelled = true
    }
    voices.values.forEach { it.stop() }
    stopSpeech?.run()
    // Ends those still waiting to be taken by speech. The notifications held behind them are then
    // left unread, as speech is silenced.
    handed.forEach { onDone(it, SpeechController.STATUS_INTERRUPTED) }
  }

  /**
   * Called when a notification goes away: a notification being read that the user dismissed, or
   * that its app took back, stops when the settings say so.
   */
  @JvmStatic
  @MainThread
  fun onNotificationRemoved(packageName: String, postedAtMillis: Long, title: String, reason: Int) {
    val context = context ?: return
    val settings = settings(context)
    val byUser =
      reason == NotificationListenerService.REASON_CANCEL ||
        reason == NotificationListenerService.REASON_CLICK ||
        reason == NotificationListenerService.REASON_CANCEL_ALL ||
        (settings.watchDismissStops && reason == NotificationListenerService.REASON_LISTENER_CANCEL)
    val byApp = reason == NotificationListenerService.REASON_APP_CANCEL
    val stops = (byUser && settings.dismissStops) || (byApp && settings.appCancelStops)
    if (!stops) return
    fun matches(readout: Readout) =
      readout.info.packageName == packageName &&
        readout.info.postedAtMillis == postedAtMillis &&
        (title.isEmpty() || readout.info.title == title)
    waiting.filter(::matches).forEach { cancel(it) }
    heldForVoice.filter(::matches).forEach {
      heldForVoice.remove(it)
      record(it, Outcome.CANCELLED)
    }
    queued.filter(::matches).forEach(::stopOne)
    repeating.removeAll(::matches)
    // Only the notification that went; the others waiting are still read.
    reading?.takeIf(::matches)?.let {
      record(it, Outcome.STOPPED)
      stopOne(it)
    }
  }

  /**
   * Called when the user makes a gesture or presses a shortcut. The notifications handed to voice
   * profiles' engines stop, as those in SandFly's voice are cut off by the speech that follows.
   *
   * With [textEditing] true, for the commands that copy, paste or select text, they go on while
   * a voice profile is chosen for command feedback: the result is said in SandFly's voice if the
   * profile is reading, so that the notification isn't cut off by a command.
   */
  @JvmStatic
  @MainThread
  fun onUserAction(textEditing: Boolean) {
    stopSummary()
    if (textEditing && hasCommandVoice()) return
    val handed = (listOfNotNull(reading) + queued).filter { it.voiceKey.isNotEmpty() }
    if (handed.isEmpty()) return
    LogUtils.d(TAG, "User action; stopping %d notifications in voice profiles", handed.size)
    handed.forEach { stopOne(it) }
  }

  /** Stops [readout] alone, waiting in speech or being read, and goes on with the others. */
  private fun stopOne(readout: Readout) {
    readout.cancelled = true
    if (readout.voiceKey.isEmpty()) {
      readout.speechAction?.let { stopSpeechItem?.invoke(it) }
    } else {
      // One the engine hasn't been given yet ends when it would be given.
      readout.voiceListener?.let { voices[readout.voiceKey]?.stop(it) }
    }
  }

  /**
   * Stops reading when both volume keys are pressed together, if the settings say so. Returns
   * whether [event] was used.
   */
  @JvmStatic
  @MainThread
  fun onKeyEvent(event: KeyEvent): Boolean {
    val keyCode = event.keyCode
    if (keyCode != KeyEvent.KEYCODE_VOLUME_UP && keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) return false
    if (event.action == KeyEvent.ACTION_UP) {
      if (SystemClock.uptimeMillis() > swallowVolumeUpsUntil) swallowVolumeUps.clear()
      return swallowVolumeUps.remove(keyCode)
    }
    if (event.repeatCount > 0 || (!isReading && !summaryReading)) return false
    val context = context ?: return false
    if (!SharedPreferencesUtils.getSharedPreferences(context)
        .getBoolean(NotificationSettings.Companion.Keys.VOLUME_KEYS, false)) {
      return false
    }
    val now = SystemClock.uptimeMillis()
    val other: Long
    if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
      volumeUpDownAt = now
      other = volumeDownDownAt
    } else {
      volumeDownDownAt = now
      other = volumeUpDownAt
    }
    if (now - other < VOLUME_KEY_PAIR_MS) {
      volumeUpDownAt = 0
      volumeDownDownAt = 0
      // Both keys' ups follow.
      swallowVolumeUps.clear()
      swallowVolumeUps += listOf(KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN)
      swallowVolumeUpsUntil = now + VOLUME_UP_WAIT_MS
      stop()
      return true
    }
    return false
  }

  private fun schedule(readout: Readout) {
    val delay = readout.settings.delaySeconds * 1000L
    if (delay <= 0) {
      speak(readout)
      return
    }
    while (waiting.size >= MAX_WAITING) cancel(waiting.first(), Outcome.TOO_MANY)
    waiting += readout
    handler.postDelayed(readout.speak, delay)
  }

  private fun speak(readout: Readout, repeat: Boolean = false) {
    waiting.remove(readout)
    if (readout.cancelled) return
    val feedback = feedback ?: return
    val app = context ?: return
    val settings = readout.settings
    val (voiceKey, voice) = readingVoice(app, readout.decision.voiceProfile ?: settings.voiceProfile, settings)
    readout.voiceKey = voiceKey
    // Another voice reading, or about to, would talk over this one.
    val others = (listOfNotNull(reading) + queued).filter { !it.cancelled && it.voiceKey != readout.voiceKey }
    val busy = reading != null || others.isNotEmpty()
    var flags = 0
    var interrupt = false
    if (busy && !repeat) {
      interrupt = readout.decision.priority || settings.queueBehavior == QueueBehavior.INTERRUPT
      if (!interrupt && settings.queueBehavior == QueueBehavior.SKIP) {
        LogUtils.d(TAG, "Not reading a notification while another is read")
        record(readout, Outcome.BUSY)
        return
      }
      if (interrupt) {
        flags =
          FeedbackItem.FLAG_CLEAR_QUEUED_UTTERANCES_WITH_SAME_UTTERANCE_GROUP or
            FeedbackItem.FLAG_INTERRUPT_CURRENT_UTTERANCE_WITH_SAME_UTTERANCE_GROUP
      }
    }
    if (others.isNotEmpty()) {
      if (!interrupt) {
        LogUtils.d(TAG, "Holding a notification of %s until another voice finishes", readout.info.packageName)
        while (heldForVoice.size >= MAX_WAITING) record(heldForVoice.removeAt(0), Outcome.TOO_MANY)
        heldForVoice += readout
        return
      }
      // Queued first: stopping them ends them at once, and what they held back would go ahead.
      queued += readout
      readout.handedAt = SystemClock.uptimeMillis()
      for (key in others.map { it.voiceKey }.toSet()) {
        if (key.isEmpty()) stopSpeech?.run() else voices[key]?.stop()
      }
    }
    // SandFly's speech is silenced while audio plays, unless it is told otherwise.
    val overMedia = settings.media != MediaBehavior.SKIP
    if (overMedia) flags = flags or FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_AUDIO_PLAYBACK_ACTIVE
    val duringCalls = settings.duringCalls
    if (duringCalls) flags = flags or FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_PHONE_CALL_ACTIVE
    if (readout !in queued) {
      queued += readout
      readout.handedAt = SystemClock.uptimeMillis()
    }
    watchSpeech()
    if (voice != null && !isSilenced(overMedia, duringCalls)) {
      val overSpeech = readsOverSpeech(voiceKey, settings.overOtherVoice, limitsSpeech())
      whenSandFlyIsQuiet(
        SystemClock.uptimeMillis(),
        maxWait = if (overSpeech) 0L else NOTIFICATION_QUIET_WAIT_MS,
      ) {
        if (readout.cancelled || isSilenced(overMedia, duringCalls)) {
          if (!readout.cancelled) readout.silenced = true
          onDone(readout, SpeechController.STATUS_INTERRUPTED)
          return@whenSandFlyIsQuiet
        }
        if (settings.soundBefore) feedback.returnFeedback(EVENT_ID_UNTRACKED, Feedback.sound(R.raw.chime_down))
        // A translation is read in the voice profile's own voice, not one for its language.
        voice.speak(
          if (readout.translated) readout.text.toString() else readout.text,
          flush = interrupt,
          locale = if (readout.translated) null else localeOf(readout.text),
          usage = streamUsage(app, settings),
          listener =
            object : NotificationVoice.Listener {
              init {
                readout.voiceListener = this
              }

              override fun onStart() = onStarted(readout)

              override fun onDone(spoken: Boolean) =
                onDone(readout, if (spoken) SpeechController.STATUS_SPOKEN else SpeechController.STATUS_INTERRUPTED)

              override fun onUnavailable() {
                if (readout.cancelled) {
                  onDone(readout, SpeechController.STATUS_INTERRUPTED)
                  return
                }
                LogUtils.e(TAG, "Reading a notification of %s in SandFly's voice", readout.info.packageName)
                readout.fellBack = true
                // SandFly's voice reads it now, so notifications for it aren't held behind it.
                readout.voiceKey = ""
                readout.handedAt = SystemClock.uptimeMillis()
                speakInSandFlyVoice(readout, flags, sound = false)
              }
            },
        )
      }
      return
    }
    speakInSandFlyVoice(readout, flags, sound = settings.soundBefore)
  }

  /**
   * Hands [readout], queued, to SandFly's speech with [flags], after a chime if [sound]. While
   * speech is silenced, such as during a call, it ends unread: SandFly's speech would drop it
   * without saying it ended, and it would hold back the notifications for other voices.
   */
  private fun speakInSandFlyVoice(readout: Readout, flags: Int, sound: Boolean) {
    val feedback = feedback ?: return
    val settings = readout.settings
    if (isSilenced(settings.media != MediaBehavior.SKIP, settings.duringCalls)) {
      LogUtils.d(TAG, "Not reading a notification of %s while speech is silenced", readout.info.packageName)
      readout.silenced = true
      onDone(readout, SpeechController.STATUS_INTERRUPTED)
      return
    }
    val options =
      SpeakOptions.create()
        .setQueueMode(SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH)
        .setFlags(flags)
        .setUtteranceGroup(SpeechController.UTTERANCE_GROUP_NOTIFICATIONS)
        .setStartingAction { onStarted(readout) }
        .setCompletedAction(
          SpeechController.UtteranceCompleteRunnable { status -> onDone(readout, status) }
            .also { readout.speechAction = it }
        )
    if (readout.translationChecked) options.setSpeechParams(AutomaticTranslation.untranslated())
    val speech = Feedback.speech(readout.text, options)
    if (sound) speech.sound(R.raw.chime_down)
    // Nothing is said while SandFly is paused.
    if (!feedback.returnFeedback(EVENT_ID_UNTRACKED, speech)) {
      LogUtils.d(TAG, "Not reading a notification of %s: SandFly's speech didn't take it", readout.info.packageName)
      readout.silenced = true
      onDone(readout, SpeechController.STATUS_INTERRUPTED)
    }
  }

  private fun onStarted(readout: Readout) {
    // A start reported after the end would leave it read forever, holding back other voices.
    if (readout.done) return
    if (readout.cancelled) {
      // Dismissed after it was handed to speech. SandFly's speech is starting it, so it's stopped
      // once that is done.
      if (readout.voiceKey.isEmpty()) handler.post { stopOne(readout) } else stopOne(readout)
      return
    }
    queued.remove(readout)
    LogUtils.d(TAG, "Reading a notification of %s", readout.info.packageName)
    reading = readout
    readout.started = true
    watchSpeech()
    record(readout, if (readout.fellBack) Outcome.READ_IN_SANDFLY_VOICE else Outcome.READ)
    decider.markSpoken(readout.info.packageName, readout.decision, System.currentTimeMillis())
    val settings = readout.settings
    sensors?.start(settings)
    handler.removeCallbacks(stopAfterLimit)
    if (readout.decision.maxSeconds > 0) {
      handler.postDelayed(stopAfterLimit, readout.decision.maxSeconds * 1000L)
    }
    if (settings.media == MediaBehavior.PAUSE) requestFocus()
  }

  private fun onDone(readout: Readout, status: Int) {
    if (!readout.done && !readout.started) {
      // Speech that ends as spoken without having started was silenced by SandFly's speech.
      val silenced = readout.silenced || status == SpeechController.STATUS_SPOKEN
      record(readout, if (silenced) Outcome.SILENCED else Outcome.CANCELLED)
    }
    readout.done = true
    queued.remove(readout)
    if (reading === readout) {
      reading = null
      if (!summaryReading) sensors?.stop()
      handler.removeCallbacks(stopAfterLimit)
      abandonFocus()
    }
    releaseHeldForVoice()
    val context = context ?: return
    val minutes = readout.settings.repeatMinutes
    if (status == SpeechController.STATUS_SPOKEN && readout.started && !readout.cancelled && minutes > 0 &&
      !ScreenState.isOn(context) && repeating.none { it.info === readout.info }) {
      repeating += readout
      while (repeating.size > MAX_REPEATING) repeating.removeAt(0)
      handler.removeCallbacks(repeat)
      handler.postDelayed(repeat, minutes * 60_000L)
    }
  }

  /** Checks the notifications handed to speech until none is left, as [checkSpeech] says. */
  private fun watchSpeech() {
    handler.removeCallbacks(checkSpeech)
    if (reading != null || queued.isNotEmpty()) handler.postDelayed(checkSpeech, SPEECH_CHECK_MS)
  }

  /**
   * Ends the notifications that speech lost, as nothing else would end them and they would hold
   * back the notifications for other voices for good, which would show as waiting to be read:
   * one SandFly's speech stopped saying without reporting it, and ones that didn't start while no
   * other was read, such as text that SandFly's speech dropped. A voice profile's engine that
   * stops saying a notification ends it itself.
   */
  private fun checkSpeech() {
    val now = SystemClock.uptimeMillis()
    reading?.takeIf { it.voiceKey.isEmpty() }?.let { readout ->
      if (isSandFlySpeaking()) {
        readout.quietSince = 0L
      } else if (readout.quietSince == 0L) {
        readout.quietSince = now
      } else if (now - readout.quietSince >= SPEECH_QUIET_MS) {
        LogUtils.e(TAG, "SandFly's speech stopped reading a notification of %s without ending it", readout.info.packageName)
        onDone(readout, SpeechController.STATUS_INTERRUPTED)
      }
    }
    if (reading == null) {
      queued.filter { now - it.handedAt >= START_WAIT_MS }.forEach { readout ->
        if (readout.done || readout.started) return@forEach
        LogUtils.e(TAG, "A notification of %s didn't start within %d ms", readout.info.packageName, now - readout.handedAt)
        readout.cancelled = true
        onDone(readout, SpeechController.STATUS_INTERRUPTED)
      }
    }
    watchSpeech()
  }

  /** The voice profile that the result of a command or of a text edit is said with, or empty. */
  private fun commandVoiceId(prefs: SharedPreferences): String = prefs.getString(KEY_COMMAND_VOICE, null).orEmpty()

  /** Whether a voice profile other than the one SandFly speaks with is chosen for command feedback. */
  @JvmStatic
  fun hasCommandVoice(): Boolean {
    val context = context ?: return false
    return voiceFor(commandVoiceId(SharedPreferencesUtils.getSharedPreferences(context)))
      ?.let { it.currentProfile?.id() != VoiceProfiles.active()?.id() } == true
  }

  /** How long a text waits for its voice to start, before SandFly's voice says it. */
  private const val FEEDBACK_START_MS = 2_000L

  /** A text that a feedback voice says, and the callback of the speech controller. */
  private class FeedbackSaid(
    /** The feedback voice that sent it. */
    val owner: CommandVoice,
    val voice: NotificationVoice,
    val over: Boolean,
    /** The utterance group of the item, so that the texts of one group can be stopped alone. */
    val group: Int,
    val callback: CommandVoice.Callback?,
  ) : NotificationVoice.Listener {
    var started = false
    var finished = false
    var giveUp: Runnable? = null
    /** Set when it is stopped because the voice didn't start it in time, for SandFly's voice to say it. */
    var fallBack = false

    override fun onStart() {
      started = true
      callback?.onStart()
    }

    override fun onDone(spoken: Boolean) {
      if (!finish()) return
      if (fallBack && !started) callback?.onUnavailable() else callback?.onDone(spoken)
    }

    override fun onUnavailable() {
      if (!finish()) return
      // Said over SandFly's speech, it ended already: there is nothing to fall back for.
      if (started || over) callback?.onDone(false) else callback?.onUnavailable()
    }

    /** Marks it ended, once. Returns whether this call ended it. */
    fun finish(): Boolean {
      if (finished) return false
      finished = true
      giveUp?.let { handler.removeCallbacks(it) }
      feedbackSaid.remove(this)
      return true
    }
  }

  /** What the feedback voices have said and not finished, so that it can be stopped alone. */
  private val feedbackSaid = mutableListOf<FeedbackSaid>()

  /**
   * A voice profile for speech that [SpeechControllerImpl] hands over: the result of commands, or
   * popups. The speech controller does the muting, the filters, the history and the queue; this
   * says the text of an item in the profile's voice, and stops only what it said itself.
   */
  private class FeedbackVoice(
    private val voiceKey: String,
    private val overSpeechKey: String?,
  ) : CommandVoice {
    private fun chosenVoice(): NotificationVoice? {
      val context = context ?: return null
      val id = SharedPreferencesUtils.getSharedPreferences(context).getString(voiceKey, null).orEmpty()
      // The profile SandFly speaks with is SandFly's voice: its speech says the text.
      return voiceFor(id)?.takeIf { it.currentProfile?.id() != VoiceProfiles.active()?.id() }
    }

    /** The texts of the feedback voices that haven't ended, in [voice]. */
    private fun ours(voice: NotificationVoice): List<FeedbackSaid> = feedbackSaid.filter { it.voice === voice }

    // The engine can only be stopped whole, so a text is never sent to a voice that is reading
    // anything else, such as a notification: stopping the text would cut that off.
    override fun isActive(): Boolean {
      val voice = chosenVoice() ?: return false
      return !voice.hasRequestsOtherThan(ours(voice))
    }

    override fun engine(): String? {
      val profile = chosenVoice()?.currentProfile ?: return null
      val context = context ?: return null
      return profile.engine.ifEmpty { FailoverTextToSpeech.getSystemDefaultEngine(context) }
    }

    override fun isOverSpeech(): Boolean {
      val context = context ?: return false
      if (overSpeechKey == null) return false
      return SharedPreferencesUtils.getSharedPreferences(context).getBoolean(overSpeechKey, false)
    }

    override fun say(
      text: CharSequence,
      group: Int,
      usage: Int?,
      pitch: Float,
      callback: CommandVoice.Callback?,
    ) {
      val voice = chosenVoice()
      if (voice == null) {
        callback?.onUnavailable()
        return
      }
      val request = FeedbackSaid(this, voice, isOverSpeech(), group, callback)
      feedbackSaid += request
      // A text whose voice hasn't started in time is said in SandFly's voice, in the queue, rather
      // than after the speech that followed it. Said over SandFly's speech, it is dropped. It is
      // stopped only when the engine hasn't taken it yet or it is alone in the engine, whose queue
      // can't be stopped in part.
      val giveUp = Runnable {
        if (request.started || request.finished) return@Runnable
        if (!voice.isWaiting(request) && voice.hasRequestsOtherThan(listOf(request))) {
          return@Runnable
        }
        request.fallBack = !request.over
        voice.stop(request)
        if (request.finish()) {
          if (request.fallBack) callback?.onUnavailable() else callback?.onDone(false)
        }
      }
      request.giveUp = giveUp
      handler.postDelayed(giveUp, FEEDBACK_START_MS)
      // Never flushed: the voice profile may be reading notifications too.
      voice.speak(text, flush = false, locale = null, listener = request, usage = usage, pitch = pitch)
    }

    override fun stop(includingOverSpeech: Boolean) {
      for (request in feedbackSaid.toList()) {
        if (request.owner !== this) continue
        if (request.over && !includingOverSpeech) continue
        request.voice.stop(request)
      }
    }

    override fun stopGroup(group: Int, includingOverSpeech: Boolean) {
      for (request in feedbackSaid.toList()) {
        if (request.owner !== this || request.group != group) continue
        if (request.over && !includingOverSpeech) continue
        request.voice.stop(request)
      }
    }
  }

  /** The voice profile chosen for command feedback, for [SpeechControllerImpl]. */
  @JvmField val commandVoice: CommandVoice = FeedbackVoice(KEY_COMMAND_VOICE, KEY_COMMAND_OVER_SPEECH)

  /** The voice profile chosen for popups, for [SpeechControllerImpl]. */
  @JvmField val popupVoice: CommandVoice = FeedbackVoice(KEY_POPUP_VOICE, KEY_POPUP_OVER_SPEECH)

  /**
   * The voice profile chosen for the caller of an incoming call, for [SpeechControllerImpl]. It
   * waits in the queue.
   */
  @JvmField val callerVoice: CommandVoice = FeedbackVoice(KEY_CALLER_VOICE, null)

  /**
   * The voice profile chosen for keyboard echo, for [SpeechControllerImpl]. It waits in the queue,
   * where the echo of the next key interrupts it.
   */
  @JvmField val keyboardEchoVoice: CommandVoice = FeedbackVoice(KEY_KEYBOARD_ECHO_VOICE, null)

  /**
   * Says [text] in voice profile [profile], empty for SandFly's speech, or in the notification
   * voice at the notification volume when null: summaries and time announcements.
   */
  private fun announce(
    text: CharSequence,
    interrupt: Boolean,
    profile: String? = null,
    onDone: Runnable? = null,
  ) {
    val context = context ?: return
    val settings = settings(context)
    val overMedia = settings.media != MediaBehavior.SKIP
    val duringCalls = settings.duringCalls
    val voice = voiceFor(profile ?: announcingVoiceKey(context, settings))
    val usage = if (profile == null) streamUsage(context, settings) else null
    if (voice != null && !isSilenced(overMedia, duringCalls)) {
      whenSandFlyIsQuiet(SystemClock.uptimeMillis()) {
        if (isSilenced(overMedia, duringCalls)) return@whenSandFlyIsQuiet
        voice.speak(text, interrupt, null, null, usage)
      }
      return
    }
    val options =
      SpeakOptions.create()
        .setQueueMode(if (interrupt) SpeechController.QUEUE_MODE_INTERRUPT else SpeechController.QUEUE_MODE_QUEUE)
        .setUtteranceGroup(SpeechController.UTTERANCE_GROUP_NOTIFICATIONS)
        .setFlags(
          (if (overMedia) FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_AUDIO_PLAYBACK_ACTIVE else 0) or
            (if (duringCalls) FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_PHONE_CALL_ACTIVE else 0)
        )
    if (onDone != null) options.setCompletedAction { onDone.run() }
    val feedback = feedback
    if (feedback == null) {
      onDone?.run()
      return
    }
    feedback.returnFeedback(EVENT_ID_UNTRACKED, Feedback.speech(text, options))
  }

  /**
   * The voice profile the time is said with, empty for SandFly's own voice, or null for the
   * notification voice.
   */
  private fun clockProfile(settings: NotificationSettings): String? =
    settings.clockVoiceProfile.takeIf { it != NotificationSettings.CLOCK_VOICE_NOTIFICATIONS }

  /**
   * The voice profile the battery level is said with, empty for SandFly's own voice, or null for
   * the notification voice.
   */
  private fun batteryProfile(context: Context): String? =
    SharedPreferencesUtils.getSharedPreferences(context)
      .getString(BatteryLevelAnnouncements.KEY_VOICE, null)
      .orEmpty()
      .takeIf { it != NotificationSettings.CLOCK_VOICE_NOTIFICATIONS }

  /** The voice profile the time is said with, empty for SandFly's own voice. */
  private fun clockVoice(settings: NotificationSettings): String =
    if (settings.clockVoiceProfile == NotificationSettings.CLOCK_VOICE_NOTIFICATIONS) {
      settings.voiceProfile
    } else {
      settings.clockVoiceProfile
    }

  /** The voice profile the battery level is said with, empty for SandFly's own voice. */
  private fun batteryVoice(context: Context, settings: NotificationSettings): String {
    val value =
      SharedPreferencesUtils.getSharedPreferences(context)
        .getString(BatteryLevelAnnouncements.KEY_VOICE, null)
        .orEmpty()
    return if (value == NotificationSettings.CLOCK_VOICE_NOTIFICATIONS) settings.voiceProfile else value
  }

  /**
   * The audio usage notifications are read with, or null when it is the one SandFly's speech plays
   * with, so that SandFly's speech can read them.
   */
  private fun streamUsage(context: Context, settings: NotificationSettings): Int? =
    settings.stream.usage?.takeIf { it != FailoverTextToSpeech.speechUsage(context) }

  /**
   * The key in [voices] and the voice a notification for voice profile [id] is read with, or an
   * empty key and null for SandFly's speech. The profile SandFly speaks with is SandFly's speech,
   * unless notifications are read at another volume: then [SANDFLY_VOICE] reads them.
   */
  private fun readingVoice(
    context: Context,
    id: String,
    settings: NotificationSettings,
  ): Pair<String, NotificationVoice?> {
    val voice = voiceFor(id)?.takeIf { it.currentProfile?.id() != VoiceProfiles.active()?.id() }
    if (voice != null) return id to voice
    if (streamUsage(context, settings) == null) return "" to null
    return voiceFor(SANDFLY_VOICE)?.let { SANDFLY_VOICE to it } ?: ("" to null)
  }

  /**
   * The key in [voices] of the voice summaries and announcements in the notification voice are said
   * with, or empty for SandFly's speech. Unlike notifications, they are said in the voice profile
   * SandFly speaks with too, when it is the notification voice, unless notifications are read at
   * another volume: then [SANDFLY_VOICE] says both, in one queue.
   */
  private fun announcingVoiceKey(context: Context, settings: NotificationSettings): String =
    announcingKey(
      settings.voiceProfile,
      voiceFor(settings.voiceProfile) != null,
      readingVoice(context, settings.voiceProfile, settings).first,
    )

  /**
   * The key of the voice announcements in the notification voice are said with, from the
   * notification voice profile [profile], whether it has a voice, [hasVoice], and the key of the
   * voice notifications are read with, [readingKey].
   */
  @VisibleForTesting
  @JvmStatic
  fun announcingKey(profile: String, hasVoice: Boolean, readingKey: String): String =
    when {
      readingKey == SANDFLY_VOICE -> SANDFLY_VOICE
      hasVoice -> profile
      else -> readingKey
    }

  /** Whether [key] is one of the settings of SandFly's voice that [SANDFLY_VOICE] follows. */
  private fun isSandFlyVoiceKey(key: String?): Boolean {
    val context = context ?: return false
    return key == FailoverTextToSpeech.PREF_TTS_ENGINE_KEY ||
      VoiceProfiles.isDefaultVoiceKey(key) ||
      key == FailoverTextToSpeech.PREF_SPEAK_IN_PHRASES_KEY ||
      key == context.getString(R.string.pref_speech_rate_key) ||
      key == context.getString(R.string.pref_speech_pitch_key) ||
      key == context.getString(R.string.pref_speech_volume_key)
  }

  /**
   * SandFly's voice as a voice profile: the voice profile it speaks with, or its own engine,
   * language, voice and speech settings.
   */
  private fun sandFlyVoiceProfile(context: Context, prefs: SharedPreferences): VoiceProfiles.VoiceProfile {
    VoiceProfiles.readActive(prefs)?.let { return it }
    val res = context.resources
    val voice = VoiceProfiles.readDefaultVoice(prefs)
    return VoiceProfiles.VoiceProfile(
      SANDFLY_VOICE,
      "",
      FailoverTextToSpeech.getSelectedEngine(context).orEmpty(),
      voice.language(),
      voice.voice(),
      SharedPreferencesUtils.getIntFromStringPref(
        prefs,
        res,
        R.string.pref_speech_volume_key,
        R.string.pref_speech_volume_default,
      ),
      SharedPreferencesUtils.getFloatFromStringPref(
        prefs,
        res,
        R.string.pref_speech_rate_key,
        R.string.pref_speech_rate_default,
      ),
      SharedPreferencesUtils.getFloatFromStringPref(
        prefs,
        res,
        R.string.pref_speech_pitch_key,
        R.string.pref_speech_pitch_default,
      ),
      prefs.getBoolean(FailoverTextToSpeech.PREF_SPEAK_IN_PHRASES_KEY, false),
    )
  }

  /**
   * The voice of the voice profile [id], or null for SandFly's: when [id] is empty or the profile is
   * gone.
   */
  private fun voiceFor(id: String): NotificationVoice? {
    if (id.isEmpty()) return null
    return voices[id]?.takeIf { it.currentProfile != null }
  }

  /**
   * Sets up, removes or changes the voices of the voice profiles that the settings read notifications
   * with: the one for every notification, and those of apps and rules.
   */
  private fun updateVoices(prefs: SharedPreferences) {
    val context = context ?: return
    val settings = NotificationSettings.read(prefs)
    val ids = VoiceProfiles.ids(prefs)
    val wanted =
      (listOf(
          settings.voiceProfile,
          clockVoice(settings),
          batteryVoice(context, settings),
          commandVoiceId(prefs),
          prefs.getString(KEY_POPUP_VOICE, null).orEmpty(),
          prefs.getString(KEY_CALLER_VOICE, null).orEmpty(),
          prefs.getString(KEY_KEYBOARD_ECHO_VOICE, null).orEmpty(),
        ) +
          settings.apps.values.mapNotNull { it.voiceProfile } +
          settings.rules.flatMap { rule ->
            rule.actions.filter { it.type == RuleAction.Type.VOICE }.map { it.value }
          })
        .filter { it.isNotEmpty() && it in ids }
        .distinct()
        .take(MAX_VOICES)
    // SandFly's voice reads notifications on an engine connection of its own while they are read
    // at another volume than SandFly's speech plays at.
    val ownStream = settings.stream != NotificationStream.SPEECH
    val keys = if (ownStream) wanted + SANDFLY_VOICE else wanted
    for (id in voices.keys - keys.toSet()) voices.remove(id)?.shutdown()
    for (id in wanted) {
      val profile = VoiceProfiles.read(prefs, id)
      val voice = voices.getOrPut(id) { NotificationVoice(context) }
      if (voice.currentProfile != profile) voice.use(profile)
    }
    if (ownStream) {
      val profile = sandFlyVoiceProfile(context, prefs)
      val voice = voices.getOrPut(SANDFLY_VOICE) { NotificationVoice(context) }
      if (voice.currentProfile != profile) voice.use(profile)
    }
  }

  /** Reads the notifications held for another voice, once nothing is read. */
  private fun releaseHeldForVoice() {
    if (reading != null || queued.isNotEmpty() || heldForVoice.isEmpty()) return
    val held = heldForVoice.toList()
    heldForVoice.clear()
    // The first goes to its voice; those for another voice are held again behind it.
    held.forEach { speak(it) }
  }

  /**
   * Whether a notification for the voice with key [voiceKey] is read over SandFly's speech rather
   * than after it: with Read over SandFly's speech in a different voice, [overOtherVoice], on, and
   * speech not [limited]. [SANDFLY_VOICE] is SandFly's own voice, which always waits.
   */
  @VisibleForTesting
  @JvmStatic
  fun readsOverSpeech(voiceKey: String, overOtherVoice: Boolean, limited: Boolean): Boolean =
    overOtherVoice && !limited && voiceKey != SANDFLY_VOICE

  /**
   * Whether speech other than of focus the user moved is left out now, by Speak only focus moved
   * by the user in the app in front or while an assistant or call plays audio, so a notification
   * in another voice doesn't talk over SandFly's speech.
   */
  private fun limitsSpeech(): Boolean =
    AppSpeechFilter.mutes(AppSpeechFilter.Source.APP_SPEECH, stateReader?.foregroundApp)

  /**
   * Runs [then] once SandFly isn't speaking, so another voice doesn't talk over it, or after
   * [maxWait] at most.
   */
  private fun whenSandFlyIsQuiet(
    since: Long,
    token: Any = QUIET_TOKEN,
    maxWait: Long = QUIET_WAIT_MS,
    then: () -> Unit,
  ) {
    if (!isSandFlySpeaking() || SystemClock.uptimeMillis() - since >= maxWait) {
      then()
      return
    }
    handler.postAtTime(
      { whenSandFlyIsQuiet(since, token, maxWait, then) },
      token,
      SystemClock.uptimeMillis() + QUIET_CHECK_MS,
    )
  }

  /** The notification settings, read again only after they change. */
  private fun settings(context: Context): NotificationSettings =
    cachedSettings
      ?: NotificationSettings.read(SharedPreferencesUtils.getSharedPreferences(context)).also { cachedSettings = it }

  /** The language a detected language marked [text] with, or null. */
  private fun localeOf(text: CharSequence): Locale? =
    (text as? Spanned)?.getSpans(0, text.length, LocaleSpan::class.java)?.firstOrNull()?.locale

  private fun cancel(readout: Readout, outcome: Outcome = Outcome.CANCELLED) {
    readout.cancelled = true
    handler.removeCallbacks(readout.speak)
    if (waiting.remove(readout)) record(readout, outcome)
  }

  /** Records in the history what happened to [readout]. */
  private fun record(readout: Readout, outcome: Outcome) {
    if (!readout.recorded) return
    LogUtils.d(TAG, "A notification of %s: %s", readout.info.packageName, outcome)
    if (readout.settings.history) NotificationHistory.mark(readout.info, outcome)
  }

  private fun cancelAll() {
    summaryReading = false
    summaryVoiceKey = ""
    handler.removeCallbacksAndMessages(SUMMARY_TOKEN)
    waiting.toList().forEach { cancel(it) }
    queued.forEach { it.cancelled = true }
    queued.clear()
    heldForVoice.forEach { record(it, Outcome.CANCELLED) }
    heldForVoice.clear()
    handler.removeCallbacksAndMessages(QUIET_TOKEN)
    handler.removeCallbacksAndMessages(DND_TOKEN)
    heldForTouch.forEach { record(it, Outcome.CANCELLED) }
    heldForTouch.clear()
    handler.removeCallbacks(releaseHeld)
    reading?.cancelled = true
    reading = null
    repeating.clear()
    handler.removeCallbacks(repeat)
    sensors?.stop()
    handler.removeCallbacks(stopAfterLimit)
    handler.removeCallbacks(checkSpeech)
    abandonFocus()
  }

  /** Marks the text with the language it is written in, so it is said in that language. */
  private fun detectLanguage(context: Context, readout: Readout, then: () -> Unit) {
    val identifier =
      languageIdentifier
        ?: try {
          RemoteLanguageIdentifier(0.6f).also { languageIdentifier = it }
        } catch (e: RuntimeException) {
          LogUtils.w(TAG, "No language identification: %s", e)
          null
        }
    if (identifier == null) {
      then()
      return
    }
    var done = false
    val finish = Runnable {
      if (!done) {
        done = true
        then()
      }
    }
    handler.postDelayed(finish, LANGUAGE_WAIT_MS)
    identifier
      .identifyLanguage(readout.text.toString())
      .addOnSuccessListener { tag ->
        if (!done && tag != "und") {
          val locale = Locale.forLanguageTag(tag)
          val current = context.resources.configuration.locales[0]
          if (locale.language != current.language) {
            readout.text =
              SpannableString(readout.text).apply {
                setSpan(LocaleSpan(locale), 0, length, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
              }
          }
        }
        handler.removeCallbacks(finish)
        finish.run()
      }
      .addOnFailureListener {
        handler.removeCallbacks(finish)
        finish.run()
      }
  }

  private fun requestFocus() {
    val context = context ?: return
    if (focusRequest != null) return
    val audio = context.getSystemService(AudioManager::class.java) ?: return
    val sinceAbandoned =
      if (focusAbandonedAt < 0) -1L else SystemClock.uptimeMillis() - focusAbandonedAt
    // Only media playing now is paused: a paused player that holds focus may start playing when
    // it gets focus back.
    if (!MediaPause.shouldPause(context, sinceAbandoned)) return
    val request =
      AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
        .setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        )
        .build()
    if (audio.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
      focusRequest = request
    }
  }

  private fun abandonFocus() {
    val request = focusRequest ?: return
    focusRequest = null
    focusAbandonedAt = SystemClock.uptimeMillis()
    context?.getSystemService(AudioManager::class.java)?.abandonAudioFocusRequest(request)
  }

  /** The name of [packageName]'s app, or the package name when it has none. */
  fun appName(context: Context, packageName: String): String {
    appNames.get(packageName)?.let { return it }
    val name =
      try {
        val pm = context.packageManager
        pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
      } catch (e: PackageManager.NameNotFoundException) {
        packageName
      }
    appNames.put(packageName, name)
    return name
  }

  /** Whether the screen is on. */
  private object ScreenState {
    fun isOn(context: Context): Boolean =
      context.getSystemService(android.os.PowerManager::class.java)?.isInteractive != false
  }
}
