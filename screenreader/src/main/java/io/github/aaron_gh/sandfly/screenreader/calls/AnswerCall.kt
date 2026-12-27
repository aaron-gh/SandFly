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

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import android.telecom.TelecomManager
import android.telephony.TelephonyManager
import android.util.Log
import androidx.annotation.MainThread
import io.github.aaron_gh.sandfly.screenreader.calls.CallNotifications.Sent
import io.github.aaron_gh.sandfly.screenreader.permission.PermissionUtils
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes
import java.util.function.Consumer

/**
 * The Answer call command: answers a ringing phone call through Telecom, or an app's call through
 * its call notification.
 */
object AnswerCall {
  private const val TAG = "AnswerCall"
  internal const val COMMAND = "Answer call"

  /** The result of the Answer call and End call commands. */
  enum class Result {
    DONE,
    /** No call rings, or for End call, no call is in progress either. */
    NO_CALL,
    /** SandFly lacks ANSWER_PHONE_CALLS, and has asked for it. */
    PERMISSION_REQUESTED,
    /** Telecom is missing or refused, or the app cancelled its call notification's intent. */
    FAILED,
  }

  /**
   * Answers the ringing call and passes the result to [result], at once or once the notification
   * listener has connected. [callState] is the TelephonyManager call state SandFly follows, which stays
   * idle without READ_PHONE_STATE. A ringing phone call is answered through Telecom; else an app's
   * ringing call through its notification; else, when a call rings, an app's call through a
   * notification without call style ([answerRingingAppCall]), or else through Telecom. The
   * self-managed calls of apps such as WhatsApp and Signal also set the call state, but Telecom
   * ignores them: with no managed call, the notification comes first. The result is logged.
   */
  @JvmStatic
  @MainThread
  fun answer(context: Context, callState: Int, result: Consumer<Result>) {
    answer(context, callState, COMMAND, connect = true, result)
  }

  /**
   * Answers the ringing call as the Answer call command does, logged as [command]. With [connect]
   * false, the notification listener is connected only to check an app's call that rang.
   */
  @JvmStatic
  @MainThread
  fun answer(
    context: Context,
    callState: Int,
    command: String,
    connect: Boolean,
    result: Consumer<Result>,
  ) {
    val done = Consumer<Result> {
      log(context, command, callState, it)
      result.accept(it)
    }
    if (answersByTelecom(callState) { inManagedCall(context) }) {
      done.accept(answerByTelecom(context))
      return
    }
    CallNotifications.answer(context, connect) { sent ->
      done.accept(
        when (sent) {
          Sent.SENT -> Result.DONE
          Sent.FAILED -> Result.FAILED
          Sent.NONE ->
            if (isRinging(callState, audioMode(context))) {
              answerRingingAppCall(context) ?: answerByTelecom(context)
            } else Result.NO_CALL
        }
      )
    }
  }

  /**
   * Answers an app's ringing call whose notification has no call style, as WhatsApp's while the
   * device is locked. Only while no call is in progress, by the audio mode, and Telecom has no
   * managed call, so the ringing call is a self-managed one that Telecom doesn't answer. Null when
   * that isn't so or no such notification is found.
   */
  @MainThread
  private fun answerRingingAppCall(context: Context): Result? {
    val mode = audioMode(context)
    if (
      (mode != AudioManager.MODE_RINGTONE && mode != AudioManager.MODE_NORMAL) ||
        inManagedCall(context) != false
    ) {
      return null
    }
    return when (CallNotifications.answerRinging(context)) {
      Sent.SENT -> Result.DONE
      Sent.FAILED -> Result.FAILED
      Sent.NONE -> null
    }
  }

  /**
   * Whether Answer call goes to Telecom before the call notifications: the [callState] is ringing
   * and [inManagedCall] isn't false.
   */
  internal fun answersByTelecom(callState: Int, inManagedCall: () -> Boolean?): Boolean =
    callState == TelephonyManager.CALL_STATE_RINGING && inManagedCall() != false

  /**
   * Whether Telecom has a managed call, such as a phone call, ringing or in progress; null without
   * READ_PHONE_STATE or Telecom. Telecom doesn't answer or end self-managed calls for other apps.
   */
  @MainThread
  internal fun inManagedCall(context: Context): Boolean? {
    if (
      context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) !=
        PackageManager.PERMISSION_GRANTED
    ) {
      return null
    }
    val telecom = context.getSystemService(TelecomManager::class.java) ?: return null
    return try {
      telecom.isInManagedCall
    } catch (e: SecurityException) {
      Log.w(TAG, "Telecom refused the call check", e)
      null
    }
  }

  // acceptRingingCall is deprecated for wearable companion apps, which have InCallService.
  @Suppress("DEPRECATION")
  private fun answerByTelecom(context: Context): Result {
    if (
      context.checkSelfPermission(Manifest.permission.ANSWER_PHONE_CALLS) !=
        PackageManager.PERMISSION_GRANTED
    ) {
      PermissionUtils.requestPermissions(context, Manifest.permission.ANSWER_PHONE_CALLS)
      return Result.PERMISSION_REQUESTED
    }
    val telecom = context.getSystemService(TelecomManager::class.java) ?: return Result.FAILED
    return try {
      telecom.acceptRingingCall()
      Result.DONE
    } catch (e: SecurityException) {
      Log.w(TAG, "Telecom refused to answer the call", e)
      Result.FAILED
    }
  }

  /**
   * Logs the result of the call [command] and what it was found with, and notes it in the Call log
   * unless Primary action or Secondary action found no call outside one.
   */
  @MainThread
  internal fun log(context: Context, command: String, callState: Int, result: Result) {
    val mode = audioMode(context)
    val line =
      "$command: $result; call state $callState, managed call ${inManagedCall(context)}, " +
        "audio mode $mode, " +
        CallNotifications.describeForLog(context)
    Log.i(TAG, line)
    if (
      result != Result.NO_CALL ||
        callState != TelephonyManager.CALL_STATE_IDLE ||
        mode != AudioManager.MODE_NORMAL ||
        command == COMMAND ||
        command == EndCall.COMMAND
    ) {
      ReportNotes.calls.add(line)
    }
  }

  @JvmStatic
  fun audioMode(context: Context): Int =
    context.getSystemService(AudioManager::class.java)?.mode ?: AudioManager.MODE_NORMAL

  /** Whether a call rings, from the [callState] of TelephonyManager or the [audioMode]. */
  @JvmStatic
  fun isRinging(callState: Int, audioMode: Int): Boolean =
    callState == TelephonyManager.CALL_STATE_RINGING || audioMode == AudioManager.MODE_RINGTONE
}
