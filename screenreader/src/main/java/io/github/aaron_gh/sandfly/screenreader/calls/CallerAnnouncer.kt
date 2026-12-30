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

package io.github.aaron_gh.sandfly.screenreader.calls

import android.app.Notification
import android.content.Context
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.telephony.TelephonyManager
import android.text.TextUtils
import android.util.Log
import androidx.annotation.MainThread
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils
import io.github.aaron_gh.sandfly.screenreader.compositor.rule.EventTypeNotificationStateChangedFeedbackRule
import io.github.aaron_gh.sandfly.screenreader.monitor.CallStateMonitor
import io.github.aaron_gh.sandfly.screenreader.notificationlist.NotificationListService
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationReader
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.SpeechController
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.Locale
import java.util.function.BooleanSupplier
import java.util.function.IntSupplier

/**
 * The caller of an incoming call: Announce caller, which says the call notification once, a set
 * number of times, repeats it while the call rings, or leaves it unsaid, and the Say caller command.
 * The caller is said as the call notification's announcement says it.
 *
 * Repeats run only while a call rings: from the first announcement until the setting's number of
 * announcements is said, neither the call state, the audio mode nor an incoming call notification in
 * the shade shows a ringing call, the call state changes, the setting changes, [MAX_REPEAT_MS] has
 * passed, or SandFly stops. The call notification's announcements count as announcements. Without
 * notification access, an app's call is repeated only while the audio mode is the ringtone's.
 */
class CallerAnnouncer
@JvmOverloads
constructor(
  private val context: Context,
  private val speak: (CharSequence) -> Unit,
  private val callState: IntSupplier,
  private val isSpeaking: BooleanSupplier,
  private val audioMode: IntSupplier = IntSupplier { AnswerCall.audioMode(context) },
  /** The caller of the newest incoming call in the shade, or null; null without notification access. */
  private val callerInShade: () -> CharSequence? = {
    CallNotifications.incomingCallInShade(context)?.let { callerText(context, it) }
  },
  private val listenerConnected: BooleanSupplier = BooleanSupplier {
    NotificationListService.instance != null
  },
  /** The call notifications in the shade, without their text, for the log; null without access. */
  private val callsInShade: () -> String? = { CallNotifications.describeCallsInShade(context) },
  private val clock: () -> Long = SystemClock::uptimeMillis,
  private val handler: Handler = Handler(Looper.getMainLooper()),
  private val speakFirst: (CharSequence) -> Unit = speak,
) : CallStateMonitor.CallStateChangedListener {

  /** Announce caller choices, with the number of announcements per call. */
  enum class Mode(val announcements: Int) {
    ONCE(1),
    TWICE(2),
    THREE_TIMES(3),
    FOUR_TIMES(4),
    FIVE_TIMES(5),
    REPEAT(Int.MAX_VALUE),
    OFF(0),
  }

  /** The caller of the last incoming call notification, until the call state changes. */
  private var lastCaller: CharSequence? = null
  private var lastCallerAt = 0L
  /** When repeats started, or null while none run. */
  private var repeatsStartedAt: Long? = null
  /** The announcements of the ringing call since repeats started, call notification included. */
  private var announced = 0
  /** Whether the caller has been announced the number of times chosen, until the call state changes. */
  private var countReached = false
  /** The caller and time for [countReached]: another caller, or a later call, counts again. */
  private var countReachedFor: CharSequence? = null
  private var countReachedAt = 0L

  /**
   * A call notification from the notification listener or an accessibility event that was not an
   * incoming call. [spoken] is whether its announcement was said as it arrived, which only
   * notifications from accessibility events are.
   */
  private class NotIncoming(
    val packageName: CharSequence?,
    val notification: Notification,
    val dnd: Boolean,
    val allowedDuringDnd: Boolean,
    val at: Long,
    val spoken: Boolean = false,
  )

  /**
   * The last call notification that was not an incoming call, posted while no call rang or was in
   * progress, until the call state changes. Some phone apps, such as OnePlus's, post the
   * notification of an incoming call just before the call state turns ringing; it is handled again
   * if the call state turns ringing within [LATE_RINGING_MS].
   */
  private var notIncoming: NotIncoming? = null

  private val repeat =
    object : Runnable {
      override fun run() {
        val started = repeatsStartedAt ?: return
        val announcements = mode(context).announcements
        if (announced >= announcements || clock() - started >= MAX_REPEAT_MS) {
          markCountReached()
          stopRepeats()
          return
        }
        val inShade = callerInShade()
        if (inShade == null && !AnswerCall.isRinging(callState.asInt, audioMode.asInt)) {
          // Answered, declined or ended, or an app's call without notification access.
          stopRepeats()
          return
        }
        if (isSpeaking.asBoolean) {
          handler.postDelayed(this, BUSY_RETRY_MS)
          return
        }
        val caller = inShade ?: lastCaller
        if (caller == null) {
          stopRepeats()
          return
        }
        ReportNotes.calls.add("Caller said again: ${volumeNote(context)}")
        speak(caller)
        announced++
        if (announced >= announcements) {
          markCountReached()
          stopRepeats()
          return
        }
        handler.postDelayed(this, REPEAT_MS)
      }
    }

  /** Notes the notification of an incoming call, from an accessibility event. */
  @MainThread
  fun onIncomingCall(notification: Notification) {
    // A call notification before it, which wasn't an incoming call, is this call's.
    notIncoming = null
    val caller = callerText(context, notification)
    if (caller.isBlank()) return
    lastCaller = caller
    lastCallerAt = clock()
  }

  /**
   * Notes in the Call log, and logs at debug level, without its text, a call notification of
   * [packageName] from an accessibility event or the notification listener: whether it is
   * [incoming], has a title, text and a full-screen intent, and the call state and audio mode.
   */
  @MainThread
  fun logCallNotification(packageName: CharSequence?, notification: Notification, incoming: Boolean) {
    val (title, text) =
      try {
        val extras = notification.extras
        !extras?.getCharSequence(Notification.EXTRA_TITLE).isNullOrBlank() to
          !extras?.getCharSequence(Notification.EXTRA_TEXT).isNullOrBlank()
      } catch (e: RuntimeException) {
        // BadParcelableException from an app's extras.
        null to null
      }
    val line =
      String.format(
        Locale.ROOT,
        "Call notification of %s: incoming call %b, title %s, text %s, full screen %b," +
          " call state %d, audio mode %d",
        packageName,
        incoming,
        title,
        text,
        notification.fullScreenIntent != null,
        callState.asInt,
        audioMode.asInt,
      )
    ReportNotes.calls.add(line)
    LogUtils.d(TAG, "%s", line)
  }

  /** Notes in the Call log and logs why the caller of an incoming call isn't announced. */
  @MainThread
  fun noteNotAnnounced(reason: String) {
    ReportNotes.calls.add("Caller not announced: $reason")
    LogUtils.d(TAG, "Do not announce call: %s", reason)
  }

  /** Notes in the Call log that the caller of an incoming call is announced, and at what volume. */
  @MainThread
  fun noteAnnounced() {
    ReportNotes.calls.add("Caller announced: ${volumeNote(context)}")
  }

  /** Whether the notification of an incoming call is announced as it arrives. */
  fun announcesIncomingCalls(): Boolean = mode(context) != Mode.OFF

  /**
   * Called when the notification of an incoming call is announced, to repeat it while the call
   * rings with Announce caller set to more than one announcement. The announcement is the first.
   * Returns false when the call notification isn't announced: the caller has been announced the
   * number of times chosen already.
   */
  @MainThread
  fun onIncomingCallAnnounced(): Boolean {
    val mode = mode(context)
    if (
      repeatsStartedAt == null &&
        countReached &&
        TextUtils.equals(countReachedFor, lastCaller) &&
        clock() - countReachedAt < MAX_REPEAT_MS
    ) {
      LogUtils.d(TAG, "Caller announced %d times already", mode.announcements)
      return false
    }
    if (mode.announcements <= 1) {
      // Once: an update of the same call notification is not announced again.
      markCountReached()
      stopRepeats()
      return true
    }
    countReached = false
    handler.removeCallbacks(repeat)
    if (repeatsStartedAt == null) {
      LogUtils.d(TAG, "Repeating the caller while the call rings: %s", mode)
      repeatsStartedAt = clock()
      announced = 0
    }
    announced++
    if (announced >= mode.announcements) {
      markCountReached()
      stopRepeats()
      return true
    }
    handler.postDelayed(repeat, REPEAT_MS)
    return true
  }

  private fun markCountReached() {
    countReached = true
    countReachedFor = lastCaller
    countReachedAt = clock()
  }

  /** Whether [notification] of [packageName], in the call category, is an incoming call. */
  fun isIncomingCall(packageName: CharSequence?, notification: Notification): Boolean =
    CallNotifications.isIncomingCall(packageName, notification) ||
      AnswerCall.isRinging(callState.asInt, audioMode.asInt)

  /**
   * Handles an incoming call [notification] of [packageName] received from the notification
   * listener while the device is locked (where Android only gives accessibility events a redacted
   * public version that often omits the call category and caller details). Returns true when the
   * caller was announced.
   */
  @MainThread
  fun onCallNotificationFromListener(
    packageName: CharSequence?,
    notification: Notification,
    dnd: Boolean,
    allowedDuringDnd: Boolean,
  ): Boolean {
    if (notification.category != Notification.CATEGORY_CALL) return false
    val incoming = isIncomingCall(packageName, notification)
    logCallNotification(packageName, notification, incoming)
    if (!incoming) {
      notIncoming =
        if (callState.asInt == TelephonyManager.CALL_STATE_IDLE) {
          NotIncoming(packageName, notification, dnd, allowedDuringDnd, clock())
        } else null
      return false
    }
    notIncoming = null
    return announceFromListener(packageName, notification, dnd, allowedDuringDnd)
  }

  /**
   * Notes a call notification of [packageName] from an accessibility event that was not an incoming
   * call, unless a call rings or is in progress. [spoken] is whether its announcement is said, which
   * Do Not Disturb has allowed; the call state turning ringing within [LATE_RINGING_MS] then repeats
   * it as Announce caller says, or says it if it wasn't said.
   */
  @MainThread
  fun onNotIncomingCallEvent(packageName: CharSequence?, notification: Notification, spoken: Boolean) {
    notIncoming =
      if (callState.asInt == TelephonyManager.CALL_STATE_IDLE) {
        NotIncoming(packageName, notification, dnd = false, allowedDuringDnd = true, at = clock(), spoken = spoken)
      } else null
  }

  /**
   * Takes [late], whose announcement was said as it arrived, as the incoming call's: that
   * announcement counts as the first, and the caller is repeated as Announce caller says. Returns
   * false when Announce caller is off or the number of announcements chosen was said already.
   */
  @MainThread
  private fun takeSpokenAsIncoming(late: NotIncoming): Boolean {
    onIncomingCall(late.notification)
    if (!announcesIncomingCalls()) {
      noteNotAnnounced(NOT_ANNOUNCED_OFF)
      return false
    }
    if (!onIncomingCallAnnounced()) {
      noteNotAnnounced(NOT_ANNOUNCED_COUNT)
      return false
    }
    ReportNotes.calls.add("Caller announced with the call notification: ${volumeNote(context)}")
    return true
  }

  /** Announces the incoming call [notification] from the notification listener, as allowed. */
  @MainThread
  private fun announceFromListener(
    packageName: CharSequence?,
    notification: Notification,
    dnd: Boolean,
    allowedDuringDnd: Boolean,
  ): Boolean {
    onIncomingCall(notification)
    if (dnd && !allowedDuringDnd) {
      noteNotAnnounced(NOT_ANNOUNCED_DND)
      return false
    }
    if (!announcesIncomingCalls()) {
      noteNotAnnounced(NOT_ANNOUNCED_OFF)
      return false
    }
    if (!onIncomingCallAnnounced()) {
      noteNotAnnounced(NOT_ANNOUNCED_COUNT)
      return false
    }
    val caller = lastCaller?.takeIf { it.isNotBlank() } ?: callerText(context, notification)
    if (caller.isNotBlank()) {
      noteAnnounced()
      speakFirst(caller)
    } else {
      noteNotAnnounced("the notification has no text")
    }
    return true
  }

  /** What Say caller says: the caller of the ringing call, or that no call rings. */
  @MainThread
  fun sayCallerText(): CharSequence {
    val state = callState.asInt
    val mode = audioMode.asInt
    val recent = lastCaller?.takeIf { clock() - lastCallerAt < RECENT_MS }
    val inShade = callerInShade()
    val connected = listenerConnected.asBoolean
    if (LogUtils.getLogLevel() <= Log.DEBUG) LogUtils.d(
      TAG,
      "Say caller: call state %d, audio mode %d, caller in the shade %b, recent caller %b," +
        " last caller %d ms ago, listener %b, calls in the shade: %s",
      state,
      mode,
      inShade != null,
      recent != null,
      if (lastCaller == null) -1L else clock() - lastCallerAt,
      connected,
      if (connected) callsInShade() else null,
    )
    return choose(
      inShade = inShade,
      recent = recent,
      ringing = AnswerCall.isRinging(state, mode),
      inCall = isInCall(state, mode),
      listenerConnected = connected,
    )
      ?: context.getString(
        if (AnswerCall.isRinging(state, mode)) R.string.say_caller_unknown
        else R.string.answer_call_no_call
      )
  }

  override fun onCallStateChanged(oldState: Int, newState: Int) {
    ReportNotes.calls.add("Call state $oldState to $newState, audio mode ${audioMode.asInt}")
    val late = notIncoming
    notIncoming = null
    if (newState == TelephonyManager.CALL_STATE_RINGING) {
      if (
        late != null &&
          oldState == TelephonyManager.CALL_STATE_IDLE &&
          clock() - late.at <= LATE_RINGING_MS
      ) {
        ReportNotes.calls.add(
          "Call notification of ${late.packageName} taken as incoming: call state turned ringing"
        )
        val announced =
          if (late.spoken) {
            takeSpokenAsIncoming(late)
          } else {
            announceFromListener(late.packageName, late.notification, late.dnd, late.allowedDuringDnd)
          }
        if (announced) {
          late.packageName?.let { NotificationReader.noteCall(it.toString(), late.notification) }
        }
      }
      return
    }
    // Answered, declined or ended.
    stopRepeats()
    countReached = false
    lastCaller = null
  }

  /** Called when SandFly stops. */
  @MainThread
  fun shutdown() {
    stopRepeats()
    countReached = false
    lastCaller = null
    notIncoming = null
  }

  private fun stopRepeats() {
    handler.removeCallbacks(repeat)
    if (repeatsStartedAt != null) LogUtils.d(TAG, "Caller repeats stopped")
    repeatsStartedAt = null
    announced = 0
  }

  companion object {
    private const val TAG = "CallerAnnouncer"

    /** How long after an announcement the caller is said again. */
    const val REPEAT_MS = 5_000L
    /** How long a repeat waits for SandFly to stop speaking before it checks again. */
    const val BUSY_RETRY_MS = 1_000L
    /** How long repeats run at most, in case a ringing state is never cleared. */
    const val MAX_REPEAT_MS = 180_000L
    /** How long the caller of a call notification is kept for Say caller without the shade. */
    const val RECENT_MS = 60_000L
    /**
     * How long after a call notification that was not an incoming call the call state may turn
     * ringing for it to be taken as the incoming call's.
     */
    const val LATE_RINGING_MS = 2_000L

    /** Why the caller isn't announced, for [noteNotAnnounced]. */
    const val NOT_ANNOUNCED_DND = "Do Not Disturb"
    const val NOT_ANNOUNCED_OFF = "Announce caller is off"
    const val NOT_ANNOUNCED_COUNT = "announced the number of times chosen"

    private const val MODE_TWICE = "twice"
    private const val MODE_THREE_TIMES = "three_times"
    private const val MODE_FOUR_TIMES = "four_times"
    private const val MODE_FIVE_TIMES = "five_times"
    private const val MODE_REPEAT = "repeat"
    private const val MODE_OFF = "off"

    /** The Announce caller setting. */
    @JvmStatic
    fun mode(context: Context): Mode =
      parse(
        SharedPreferencesUtils.getStringPref(
          SharedPreferencesUtils.getSharedPreferences(context),
          context.resources,
          R.string.pref_announce_caller_key,
          R.string.pref_announce_caller_default,
        )
      )

    @JvmStatic
    fun parse(value: String?): Mode =
      when (value) {
        MODE_TWICE -> Mode.TWICE
        MODE_THREE_TIMES -> Mode.THREE_TIMES
        MODE_FOUR_TIMES -> Mode.FOUR_TIMES
        MODE_FIVE_TIMES -> Mode.FIVE_TIMES
        MODE_REPEAT -> Mode.REPEAT
        MODE_OFF -> Mode.OFF
        else -> Mode.ONCE
      }

    /**
     * The caller Say caller says, or null when no call rings: the incoming call in the shade, else
     * while a call rings the caller of the [recent] call notification, else without the shade and
     * outside a call, the [recent] one, which may be an app's call that rings.
     */
    @JvmStatic
    fun choose(
      inShade: CharSequence?,
      recent: CharSequence?,
      ringing: Boolean,
      inCall: Boolean,
      listenerConnected: Boolean,
    ): CharSequence? =
      when {
        inShade != null -> inShade
        ringing -> recent
        listenerConnected || inCall -> null
        else -> recent
      }

    /** Whether a call is in progress, from the call state or the audio mode. */
    @JvmStatic
    fun isInCall(callState: Int, audioMode: Int): Boolean =
      callState == TelephonyManager.CALL_STATE_OFFHOOK ||
        audioMode == AudioManager.MODE_IN_CALL ||
        audioMode == AudioManager.MODE_IN_COMMUNICATION

    /** The text of a call notification, as its announcement says it. */
    @JvmStatic
    fun callerText(context: Context, notification: Notification): CharSequence =
      try {
        CompositorUtils.joinCharSequences(
          EventTypeNotificationStateChangedFeedbackRule.getNotificationCategoryStateText(
            context,
            notification,
          ),
          EventTypeNotificationStateChangedFeedbackRule.getNotificationDetailsStateText(
            notification
          ),
        )
      } catch (e: RuntimeException) {
        // BadParcelableException from an app's extras.
        LogUtils.w(TAG, "Can't read a call notification: %s", e)
        ""
      }

    /**
     * For the Call log: the Caller audio channel setting, the volume the caller is said at now, the
     * ringer mode, which silences the ring volume, and whether a Caller voice is set.
     */
    @JvmStatic
    fun volumeNote(context: Context): String {
      val prefs = SharedPreferencesUtils.getSharedPreferences(context)
      val chosen = prefs.getString(FailoverTextToSpeech.PREF_CALLER_STREAM_KEY, null)
      val used =
        FailoverTextToSpeech.callerStream(context)
          ?: "${FailoverTextToSpeech.speechStream(context)} (SandFly audio channel)"
      val ringerMode = context.getSystemService(AudioManager::class.java)?.ringerMode
      val voice = !prefs.getString(NotificationReader.KEY_CALLER_VOICE, null).isNullOrEmpty()
      return "Caller audio channel ${chosen ?: "not set"}, volume used $used, ringer mode " +
        "$ringerMode, Caller voice ${if (voice) "set" else "not set"}"
    }

    private fun statusName(status: Int): String =
      when (status) {
        SpeechController.STATUS_SPOKEN -> "spoken"
        SpeechController.STATUS_INTERRUPTED -> "interrupted"
        SpeechController.STATUS_NOT_SPOKEN -> "not spoken"
        SpeechController.STATUS_ERROR,
        SpeechController.STATUS_ERROR_DONT_NOTIFY_OBSERVER -> "error"
        else -> "status $status"
      }

    /** Creates one that speaks through [pipeline], also during a call and over media. */
    @JvmStatic
    fun create(
      context: Context,
      pipeline: Pipeline.FeedbackReturner,
      callState: IntSupplier,
      isSpeaking: BooleanSupplier,
    ): CallerAnnouncer =
      CallerAnnouncer(
        context,
        { text -> speakCaller(pipeline, text, first = false) },
        callState,
        isSpeaking,
        speakFirst = { text -> speakCaller(pipeline, text, first = true) },
      )

    private fun speakCaller(
      pipeline: Pipeline.FeedbackReturner,
      text: CharSequence,
      first: Boolean,
    ) {
      val flags =
        FeedbackItem.FLAG_CALLER_FEEDBACK or
          FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_AUDIO_PLAYBACK_ACTIVE or
          FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_MICROPHONE_ACTIVE or
          FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_PHONE_CALL_ACTIVE or
          if (first) 0 else FeedbackItem.FLAG_NO_HISTORY
      val queueMode =
        if (first) SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH
        else SpeechController.QUEUE_MODE_QUEUE
      pipeline.returnFeedback(
        EVENT_ID_UNTRACKED,
        Feedback.speech(
          text,
          SpeechController.SpeakOptions.create()
          .setQueueMode(queueMode)
          .setFlags(flags)
          .setCompletedAction { status ->
            ReportNotes.calls.add("Caller speech ended: ${statusName(status)}")
          },
        ),
      )
    }
  }
}
