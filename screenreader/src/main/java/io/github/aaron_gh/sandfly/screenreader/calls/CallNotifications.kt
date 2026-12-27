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
import android.app.PendingIntent
import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Parcelable
import android.os.SystemClock
import android.util.Log
import androidx.annotation.MainThread
import io.github.aaron_gh.sandfly.screenreader.notificationlist.NotificationListService
import io.github.aaron_gh.sandfly.screenreader.notificationlist.NotificationReplyActivity
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes
import java.util.function.Consumer

/**
 * Answers and ends the calls of apps, such as WhatsApp, through their call notifications: the
 * notifications in the shade while the notification listener is connected, or else those of
 * ringing calls from recent accessibility events. With notification access, a command that finds
 * no call connects the listener for a short time and looks again.
 */
object CallNotifications {
  private const val TAG = "CallNotifications"

  // Notification.EXTRA_CALL_TYPE and the call intents, also set by NotificationCompat.CallStyle
  // before Android 12.
  private const val EXTRA_CALL_TYPE = "android.callType"
  private const val EXTRA_ANSWER_INTENT = "android.answerIntent"
  private const val EXTRA_DECLINE_INTENT = "android.declineIntent"
  private const val EXTRA_HANG_UP_INTENT = "android.hangUpIntent"

  /** How long a ringing call's notification from an accessibility event is used for. */
  private const val EVENT_RINGING_MS = 60_000L
  private const val MAX_EVENTS = 8
  /** Apps [callApps] keeps at most. */
  private const val MAX_CALL_APPS = 16
  /** Call notifications [describeCallsInShade] describes at most. */
  private const val MAX_DESCRIBED = 5
  /**
   * How long a command keeps the notification listener connected. Short: while it is connected and
   * the device is locked, notifications are read from it rather than from their events.
   */
  private const val KEEP_CONNECTED_MS = 15_000L
  /** How long a command waits for the notification listener to connect. */
  private const val CONNECT_WAIT_MS = 2_000L
  private const val CONNECT_POLL_MS = 200L

  enum class Sent {
    SENT,
    /** No call notification has the intent. */
    NONE,
    /** The app cancelled the intent. */
    FAILED,
  }

  private class Seen(val packageName: String, val notification: Notification, val uptime: Long)

  /** Call notifications from accessibility events, by package, oldest first. Main thread only. */
  private val seen = LinkedHashMap<String, Seen>()

  /** Apps that posted call notifications since SandFly started, oldest first. Main thread only. */
  private val callApps = LinkedHashSet<String>()

  private val handler = Handler(Looper.getMainLooper())

  private class Candidate(val notice: CallNotice, val notification: Notification)

  /** Notes a notification from an accessibility event, and keeps it for the commands if a call. */
  @JvmStatic
  @MainThread
  fun onNotificationEvent(context: Context, packageName: CharSequence?, notification: Notification) {
    val name = packageName?.toString() ?: return
    if (name == context.packageName) return
    noticeOf(name, name, System.currentTimeMillis(), notification) ?: return
    seen.remove(name)
    seen[name] = Seen(name, notification, SystemClock.uptimeMillis())
    while (seen.size > MAX_EVENTS) seen.remove(seen.keys.first())
    callApps.remove(name)
    callApps.add(name)
    while (callApps.size > MAX_CALL_APPS) callApps.remove(callApps.first())
  }

  /**
   * For Media control when Telecom has no call: answers the newest ringing call of a call app (see
   * [CallNotices.isCallApp]), or else, while the audio mode is a VoIP call's, hangs up its newest
   * call in progress, and passes the result to [done]. Calls of other apps are left alone. To
   * answer, the notification listener is connected only to check a call from an accessibility
   * event, as [attempt] does with connect false; to hang up, it is connected to look for the call
   * only when a call app has posted a call notification. The result is noted in the Call log.
   */
  @JvmStatic
  @MainThread
  fun answerOrEnd(context: Context, done: Consumer<Sent>) {
    val noted =
      Consumer<Sent> { sent ->
        ReportNotes.calls.add(
          "Media control: $sent; audio mode ${AnswerCall.audioMode(context)}, " +
            describeForLog(context)
        )
        done.accept(sent)
      }
    val ofCallApps = { candidates: List<Candidate> ->
      CallNotices.ofCallApps(candidates.map { it.notice }, callApps)
    }
    val answered =
      Consumer<Sent> { sent ->
        if (sent != Sent.NONE || !inCommunication(context)) {
          noted.accept(sent)
        } else {
          attempt(context, connect = callApps.isNotEmpty(), noted) {
            CallNotices.endTarget(ofCallApps(it), context.packageName)
          }
        }
      }
    attempt(context, connect = false, answered) {
      CallNotices.answerTarget(ofCallApps(it), context.packageName)
    }
  }

  /**
   * Whether Media control looks for an app's call with [answerOrEnd], as
   * [CallNotices.mediaControlLooksForCall] decides.
   */
  @JvmStatic
  @MainThread
  fun mayHaveAppCall(context: Context): Boolean {
    val now = SystemClock.uptimeMillis()
    return CallNotices.mediaControlLooksForCall(
      audioMode = AnswerCall.audioMode(context),
      recentCall = seen.values.any { now - it.uptime < EVENT_RINGING_MS },
      callAppKnown = callApps.isNotEmpty(),
      listenerConnected = NotificationListService.instance != null,
    )
  }

  /**
   * Answers the newest ringing call of an app, and passes the result to [done]. With [connect]
   * false, the notification listener is connected only to check a call from an accessibility
   * event, as [attempt] does.
   */
  @JvmStatic
  @MainThread
  fun answer(context: Context, connect: Boolean, done: Consumer<Sent>) {
    attempt(context, connect, done) {
      CallNotices.answerTarget(it.map { candidate -> candidate.notice }, context.packageName)
    }
  }

  /**
   * Answers the call [CallNotices.ringingAnswerTarget] finds, for when an app's call rings and
   * Telecom has no managed call. Doesn't connect the notification listener.
   */
  @JvmStatic
  @MainThread
  fun answerRinging(context: Context): Sent =
    sendChosen(context) {
      CallNotices.ringingAnswerTarget(it.map { candidate -> candidate.notice }, context.packageName)
    }

  /**
   * Declines the newest ringing call of an app, or else, with [inProgress], hangs up its newest
   * call in progress, and passes the result to [done]. With [connect] false, the notification
   * listener is connected only to check a call from an accessibility event, as [attempt] does.
   */
  @JvmStatic
  @MainThread
  fun end(context: Context, connect: Boolean, inProgress: Boolean, done: Consumer<Sent>) {
    attempt(context, connect, done) {
      val notices = it.map { candidate -> candidate.notice }
      if (inProgress) CallNotices.endTarget(notices, context.packageName)
      else CallNotices.declineTarget(notices, context.packageName)
    }
  }

  /**
   * Sends the intent [choose] picks, and passes the result to [done]. When there is none, [connect]
   * is true, the listener isn't connected and SandFly has notification access, connects the
   * listener and tries again once it has connected.
   *
   * With [connect] false, for commands that do something else when there is no call, the listener
   * is connected only when [choose] picks a call from an accessibility event and SandFly has
   * notification access: that call may be over, so it is looked for in the shade instead.
   */
  private fun attempt(
    context: Context,
    connect: Boolean,
    done: Consumer<Sent>,
    choose: (List<Candidate>) -> CallTarget?,
  ) {
    if (
      !connect &&
        NotificationListService.instance == null &&
        NotificationListService.isAccessGranted(context) &&
        choose(candidates(context)) != null
    ) {
      whenConnected(context) { done.accept(sendChosen(context, choose)) }
      return
    }
    val sent = sendChosen(context, choose)
    if (
      sent != Sent.NONE ||
        !connect ||
        NotificationListService.instance != null ||
        !NotificationListService.isAccessGranted(context)
    ) {
      done.accept(sent)
      return
    }
    whenConnected(context) { done.accept(sendChosen(context, choose)) }
  }

  private fun sendChosen(context: Context, choose: (List<Candidate>) -> CallTarget?): Sent {
    val candidates = candidates(context)
    val target = choose(candidates) ?: return Sent.NONE
    return send(context, candidates, target)
  }

  /**
   * Connects the notification listener and runs [then] once it is connected, or after
   * [CONNECT_WAIT_MS] at most.
   */
  private fun whenConnected(context: Context, then: Runnable) {
    NotificationListService.keepConnected(context, KEEP_CONNECTED_MS)
    val deadline = SystemClock.uptimeMillis() + CONNECT_WAIT_MS
    handler.postDelayed(
      object : Runnable {
        override fun run() {
          if (
            NotificationListService.instance != null || SystemClock.uptimeMillis() >= deadline
          ) {
            then.run()
          } else {
            handler.postDelayed(this, CONNECT_POLL_MS)
          }
        }
      },
      CONNECT_POLL_MS,
    )
  }

  /**
   * The newest notification of an incoming call of another app in the shade, or null when there is
   * none or the notification listener isn't connected.
   */
  @JvmStatic
  @MainThread
  fun incomingCallInShade(context: Context): Notification? =
    shadeCandidates(inCommunication = false)
      ?.filter { it.notice.packageName != context.packageName && CallNotices.isIncoming(it.notice) }
      ?.maxByOrNull { it.notice.postTime }
      ?.notification

  /**
   * The call notifications in the shade, for the log: each one's app, call type, whether it has a
   * full-screen intent, answer, decline and hang-up intents, how many actions, and whether it counts
   * as an incoming call. No text. Null when the notification listener isn't connected.
   */
  @JvmStatic
  @MainThread
  fun describeCallsInShade(context: Context): String? =
    shadeCandidates(inCommunication(context))?.let { calls ->
      if (calls.isEmpty()) "none"
      else
        calls.take(MAX_DESCRIBED).joinToString("; ") {
          val notice = it.notice
          "${notice.packageName} type=${notice.callType} category=${notice.callCategory}" +
            " fullScreen=${notice.fullScreen} ongoing=${notice.ongoing}" +
            " answer=${notice.hasAnswerIntent} decline=${notice.hasDeclineIntent}" +
            " hangUp=${notice.hasHangUpIntent} actions=${notice.actionTitles.size}" +
            " incoming=${CallNotices.isIncoming(notice)}" +
            (if (notice.callService) " service" else "") +
            if (notice.packageName == context.packageName) " own" else ""
        }
    }

  /**
   * For the log of the Answer call and End call commands: whether the notification listener is
   * connected and SandFly has notification access, and the call notifications in the shade, or
   * else the apps of those of ringing calls from accessibility events. No text.
   */
  @JvmStatic
  @MainThread
  fun describeForLog(context: Context): String {
    val access = NotificationListService.isAccessGranted(context)
    val shade = describeCallsInShade(context)
    return if (shade != null) {
      "notification listener connected, calls in the shade: $shade"
    } else {
      val now = SystemClock.uptimeMillis()
      val events =
        seen.values
          .filter { now - it.uptime < EVENT_RINGING_MS }
          .joinToString(", ") { it.packageName }
          .ifEmpty { "none" }
      "notification listener not connected, notification access $access," +
        " calls from events: $events"
    }
  }

  /** Whether [notification], from an accessibility event of [packageName], is an incoming call. */
  @JvmStatic
  fun isIncomingCall(packageName: CharSequence?, notification: Notification): Boolean {
    val name = packageName?.toString() ?: return false
    val notice = noticeOf(name, name, System.currentTimeMillis(), notification) ?: return false
    return CallNotices.isIncoming(notice)
  }

  /**
   * The call notifications in the shade, or without the notification listener, those of calls that
   * rang in the last [EVENT_RINGING_MS].
   */
  private fun candidates(context: Context): List<Candidate> {
    shadeCandidates(inCommunication(context))?.let {
      return it
    }
    val now = SystemClock.uptimeMillis()
    seen.values.removeAll { now - it.uptime >= EVENT_RINGING_MS }
    return seen.values.mapNotNull { event ->
      noticeOf(
          event.packageName,
          event.packageName,
          System.currentTimeMillis() - (now - event.uptime),
          event.notification,
        )
        ?.takeIf { CallNotices.isIncoming(it) }
        ?.let { Candidate(it, event.notification) }
    }
  }

  /** Whether the audio mode is a VoIP call's, as during a Telegram call. */
  private fun inCommunication(context: Context): Boolean =
    AnswerCall.audioMode(context) == AudioManager.MODE_IN_COMMUNICATION

  /**
   * The call notifications in the shade, with, when [inCommunication], the calls in progress found
   * by [CallNotices.isCallService]. Null when the notification listener isn't connected or can't
   * read them.
   */
  private fun shadeCandidates(inCommunication: Boolean): List<Candidate>? {
    val listener = NotificationListService.instance ?: return null
    val active =
      try {
        listener.activeNotifications
      } catch (e: RuntimeException) {
        // SecurityException while the listener disconnects, or a notification that can't be read.
        Log.w(TAG, "Can't read the notifications", e)
        null
      } ?: return null
    return active.mapNotNull { posted ->
      val notification = posted.notification ?: return@mapNotNull null
      noticeOf(posted.key, posted.packageName, posted.postTime, notification, inCommunication)
        ?.let { Candidate(it, notification) }
    }
  }

  private fun send(context: Context, candidates: List<Candidate>, target: CallTarget): Sent {
    val notification =
      candidates.firstOrNull { it.notice.key == target.key }?.notification ?: return Sent.NONE
    val found: PendingIntent? =
      try {
        when (val chosen = target.intent) {
          CallIntent.Answer -> notification.extras?.let { pendingIntent(it, EXTRA_ANSWER_INTENT) }
          CallIntent.Decline -> notification.extras?.let { pendingIntent(it, EXTRA_DECLINE_INTENT) }
          CallIntent.HangUp -> notification.extras?.let { pendingIntent(it, EXTRA_HANG_UP_INTENT) }
          is CallIntent.Action -> notification.actions?.getOrNull(chosen.index)?.actionIntent
        }
      } catch (e: RuntimeException) {
        Log.w(TAG, "Can't read the call intent", e)
        null
      }
    val intent = found ?: return Sent.NONE
    // A call that rang is answered or declined once.
    seen.remove(target.key)
    return try {
      intent.send(context, 0, null, null, null, null, NotificationReplyActivity.startOptions())
      val line = "Sent ${target.intent} of a call of ${intent.creatorPackage}${kindOf(intent)}"
      Log.i(TAG, line)
      ReportNotes.calls.add(line)
      Sent.SENT
    } catch (e: PendingIntent.CanceledException) {
      Log.w(TAG, "Call intent cancelled", e)
      ReportNotes.calls.add("${target.intent} of a call of ${intent.creatorPackage} cancelled")
      Sent.FAILED
    }
  }

  /** For the Call log: whether [intent] starts an activity, a broadcast or a service. */
  private fun kindOf(intent: PendingIntent): String =
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) ""
    else
      when {
        intent.isActivity -> ", an activity"
        intent.isBroadcast -> ", a broadcast"
        intent.isService || intent.isForegroundService -> ", a service"
        else -> ""
      }

  /**
   * The [CallNotice] of [notification], or null when it isn't a call or can't be read. With
   * [inCommunication], a call in progress outside the call category, as
   * [CallNotices.isCallService] finds, is one too.
   */
  private fun noticeOf(
    key: String,
    packageName: String,
    postTime: Long,
    notification: Notification,
    inCommunication: Boolean = false,
  ): CallNotice? {
    val callCategory = notification.category == Notification.CATEGORY_CALL
    return try {
      val extras: Bundle? = notification.extras
      val callType =
        extras?.getInt(EXTRA_CALL_TYPE, CallNotices.CALL_TYPE_UNKNOWN)
          ?: CallNotices.CALL_TYPE_UNKNOWN
      val callService =
        inCommunication &&
          callType == CallNotices.CALL_TYPE_UNKNOWN &&
          !callCategory &&
          CallNotices.isCallService(
            foregroundService = notification.flags and Notification.FLAG_FOREGROUND_SERVICE != 0,
            actionCount = notification.actions?.size ?: 0,
            callApp = CallNotices.isCallApp(packageName, callApps),
            inCommunication = inCommunication,
          )
      if (callType == CallNotices.CALL_TYPE_UNKNOWN && !callCategory && !callService) {
        null
      } else CallNotice(
        key = key,
        packageName = packageName,
        postTime = postTime,
        callType = callType,
        callCategory = callCategory,
        fullScreen = notification.fullScreenIntent != null,
        ongoing = notification.flags and Notification.FLAG_ONGOING_EVENT != 0,
        hasAnswerIntent = extras != null && pendingIntent(extras, EXTRA_ANSWER_INTENT) != null,
        hasDeclineIntent = extras != null && pendingIntent(extras, EXTRA_DECLINE_INTENT) != null,
        hasHangUpIntent = extras != null && pendingIntent(extras, EXTRA_HANG_UP_INTENT) != null,
        actionTitles = notification.actions?.map { it.title?.toString().orEmpty() }.orEmpty(),
        callService = callService,
      )
    } catch (e: RuntimeException) {
      // BadParcelableException from an app's extras.
      Log.w(TAG, "Can't read a notification of $packageName", e)
      null
    }
  }

  @Suppress("DEPRECATION") // getParcelable(String, Class) needs Android 13.
  private fun pendingIntent(extras: Bundle, key: String): PendingIntent? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      extras.getParcelable(key, PendingIntent::class.java)
    } else {
      extras.getParcelable<Parcelable>(key) as? PendingIntent
    }
}
