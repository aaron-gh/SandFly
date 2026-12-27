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

import android.media.AudioManager
import io.github.aaron_gh.sandfly.screenreader.calls.CallNotices.CALL_TYPE_INCOMING
import io.github.aaron_gh.sandfly.screenreader.calls.CallNotices.CALL_TYPE_ONGOING
import io.github.aaron_gh.sandfly.screenreader.calls.CallNotices.CALL_TYPE_SCREENING
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class CallNoticesTest {
  private val own = "io.github.aaron_gh.sandfly"

  private fun incomingCallStyle(key: String = "wa", time: Long = 100) =
    CallNotice(
      key = key,
      packageName = "com.whatsapp",
      postTime = time,
      callType = CALL_TYPE_INCOMING,
      callCategory = true,
      fullScreen = true,
      ongoing = true,
      hasAnswerIntent = true,
      hasDeclineIntent = true,
    )

  private fun ongoingCallStyle(key: String = "wa-ongoing", time: Long = 100) =
    CallNotice(
      key = key,
      packageName = "com.whatsapp",
      postTime = time,
      callType = CALL_TYPE_ONGOING,
      callCategory = true,
      ongoing = true,
      hasHangUpIntent = true,
    )

  @Test
  fun incomingCallStyle_answersWithTheAnswerIntent() {
    assertEquals(
      CallTarget("wa", CallIntent.Answer),
      CallNotices.answerTarget(listOf(incomingCallStyle()), own),
    )
  }

  @Test
  fun incomingCallStyle_endsWithTheDeclineIntent() {
    assertEquals(
      CallTarget("wa", CallIntent.Decline),
      CallNotices.endTarget(listOf(incomingCallStyle()), own),
    )
  }

  @Test
  fun ongoingCallStyle_endsWithTheHangUpIntent_andIsNotAnswered() {
    val notices = listOf(ongoingCallStyle())
    assertEquals(CallTarget("wa-ongoing", CallIntent.HangUp), CallNotices.endTarget(notices, own))
    assertNull(CallNotices.answerTarget(notices, own))
  }

  @Test
  fun screeningCall_answersAndHangsUp() {
    val screening =
      CallNotice(
        key = "s",
        packageName = "com.google.android.dialer",
        postTime = 1,
        callType = CALL_TYPE_SCREENING,
        hasAnswerIntent = true,
        hasHangUpIntent = true,
      )
    assertEquals(CallTarget("s", CallIntent.Answer), CallNotices.answerTarget(listOf(screening), own))
    assertEquals(CallTarget("s", CallIntent.HangUp), CallNotices.endTarget(listOf(screening), own))
  }

  @Test
  fun callCategoryWithoutCallStyle_usesTheActionTitles() {
    val notice =
      CallNotice(
        key = "t",
        packageName = "org.telegram.messenger",
        postTime = 1,
        callCategory = true,
        ongoing = true,
        actionTitles = listOf("Decline", "Answer"),
      )
    assertEquals(CallTarget("t", CallIntent.Action(1)), CallNotices.answerTarget(listOf(notice), own))
    assertEquals(CallTarget("t", CallIntent.Action(0)), CallNotices.endTarget(listOf(notice), own))
  }

  @Test
  fun untitledActionsOfARingingCall_answerLastAndDeclineFirst() {
    val notice =
      CallNotice(
        key = "x",
        packageName = "com.example.voip",
        postTime = 1,
        callCategory = true,
        fullScreen = true,
        actionTitles = listOf("Ablehnen", "Annehmen"),
      )
    assertEquals(CallTarget("x", CallIntent.Action(1)), CallNotices.answerTarget(listOf(notice), own))
    assertEquals(CallTarget("x", CallIntent.Action(0)), CallNotices.endTarget(listOf(notice), own))
  }

  @Test
  fun lockedWhatsAppCall_isAnsweredOnlyWhenRinging() {
    // WhatsApp's incoming call notification while the device is locked: no call style, no
    // full-screen intent, untitled actions.
    val notice =
      CallNotice(
        key = "wa",
        packageName = "com.whatsapp",
        postTime = 1,
        callCategory = true,
        ongoing = true,
        actionTitles = listOf("Odmítnout", "Přijmout"),
      )
    assertNull(CallNotices.answerTarget(listOf(notice), own))
    assertEquals(
      CallTarget("wa", CallIntent.Action(1)),
      CallNotices.ringingAnswerTarget(listOf(notice), own),
    )
    assertEquals(
      CallTarget("wa", CallIntent.Action(0)),
      CallNotices.ringingAnswerTarget(
        listOf(notice.copy(actionTitles = listOf("Answer", "Decline"))),
        own,
      ),
    )
  }

  @Test
  fun ringingAnswerTarget_leavesCallsInProgressAndOtherNotificationsAlone() {
    val base =
      CallNotice(
        key = "c",
        packageName = "com.example.voip",
        postTime = 1,
        callCategory = true,
        ongoing = true,
        actionTitles = listOf("Mute", "Hang up"),
      )
    assertNull(CallNotices.ringingAnswerTarget(listOf(base), own))
    val untitled = base.copy(actionTitles = listOf("A", "B"))
    assertNull(CallNotices.ringingAnswerTarget(listOf(untitled.copy(ongoing = false)), own))
    assertNull(CallNotices.ringingAnswerTarget(listOf(untitled.copy(callCategory = false)), own))
    assertNull(CallNotices.ringingAnswerTarget(listOf(untitled.copy(hasHangUpIntent = true)), own))
    assertNull(
      CallNotices.ringingAnswerTarget(listOf(untitled.copy(actionTitles = listOf("A"))), own)
    )
    assertNull(
      CallNotices.ringingAnswerTarget(listOf(untitled.copy(callType = CALL_TYPE_ONGOING)), own)
    )
    assertNull(CallNotices.ringingAnswerTarget(listOf(untitled.copy(packageName = own)), own))
  }

  @Test
  fun ongoingCallWithoutCallStyle_hangsUpByTitle() {
    val notice =
      CallNotice(
        key = "o",
        packageName = "com.example.voip",
        postTime = 1,
        callCategory = true,
        ongoing = true,
        actionTitles = listOf("Mute", "Speaker", "Hang up"),
      )
    assertNull(CallNotices.answerTarget(listOf(notice), own))
    assertEquals(CallTarget("o", CallIntent.Action(2)), CallNotices.endTarget(listOf(notice), own))
  }

  @Test
  fun ringingCallWithOneUntitledAction_isNotAnswered() {
    val notice =
      CallNotice(
        key = "one",
        packageName = "com.example.voip",
        postTime = 1,
        callCategory = true,
        fullScreen = true,
        actionTitles = listOf("Ablehnen"),
      )
    assertNull(CallNotices.answerTarget(listOf(notice), own))
    assertNull(CallNotices.endTarget(listOf(notice), own))
  }

  @Test
  fun notificationsThatAreNotCalls_areLeftOut() {
    val message =
      CallNotice(
        key = "m",
        packageName = "com.whatsapp",
        postTime = 1,
        fullScreen = true,
        ongoing = true,
        actionTitles = listOf("Reply", "Mark as read"),
      )
    assertNull(CallNotices.answerTarget(listOf(message), own))
    assertNull(CallNotices.endTarget(listOf(message), own))
  }

  @Test
  fun sandFlysOwnNotifications_areLeftOut() {
    val notice = incomingCallStyle().copy(packageName = own)
    assertNull(CallNotices.answerTarget(listOf(notice), own))
    assertNull(CallNotices.endTarget(listOf(notice), own))
  }

  @Test
  fun newestRingingCall_isChosen() {
    val notices = listOf(incomingCallStyle("old", 100), incomingCallStyle("new", 200))
    assertEquals(CallTarget("new", CallIntent.Answer), CallNotices.answerTarget(notices, own))
  }

  @Test
  fun endCall_declinesARingingCallBeforeHangingUpOne() {
    val notices = listOf(incomingCallStyle("ringing", 100), ongoingCallStyle("ongoing", 200))
    assertEquals(CallTarget("ringing", CallIntent.Decline), CallNotices.endTarget(notices, own))
  }

  @Test
  fun answerCall_skipsACallInProgressForTheRingingOne() {
    val notices = listOf(ongoingCallStyle("ongoing", 200), incomingCallStyle("ringing", 100))
    assertEquals(CallTarget("ringing", CallIntent.Answer), CallNotices.answerTarget(notices, own))
  }

  @Test
  fun declineTarget_leavesACallInProgressAlone() {
    val notices = listOf(ongoingCallStyle("ongoing", 200))
    assertNull(CallNotices.declineTarget(notices, own))
    assertEquals(CallTarget("ongoing", CallIntent.HangUp), CallNotices.endTarget(notices, own))
    val ringing = listOf(ongoingCallStyle("ongoing", 200), incomingCallStyle("ringing", 100))
    assertEquals(
      CallTarget("ringing", CallIntent.Decline),
      CallNotices.declineTarget(ringing, own),
    )
  }

  /** Telegram's call in progress: a foreground service notification with one action, End call. */
  private fun telegramCallService(time: Long = 300) =
    CallNotice(
      key = "tg-ongoing",
      packageName = "org.telegram.messenger",
      postTime = time,
      ongoing = true,
      actionTitles = listOf("Ukončit hovor"),
      callService = true,
    )

  @Test
  fun callService_isHungUpWithItsAction_andNotAnswered() {
    val notices = listOf(telegramCallService())
    assertEquals(
      CallTarget("tg-ongoing", CallIntent.Action(0)),
      CallNotices.endTarget(notices, own),
    )
    assertNull(CallNotices.answerTarget(notices, own))
    assertNull(CallNotices.declineTarget(notices, own))
  }

  @Test
  fun callService_comesAfterARingingCall() {
    val notices = listOf(telegramCallService(300), incomingCallStyle("ringing", 100))
    assertEquals(CallTarget("ringing", CallIntent.Decline), CallNotices.endTarget(notices, own))
  }

  @Test
  fun foregroundServiceNotification_isACallService_onlyWithOneActionOfACallAppDuringACall() {
    assertTrue(CallNotices.isCallService(true, 1, callApp = true, inCommunication = true))
    assertFalse(CallNotices.isCallService(false, 1, callApp = true, inCommunication = true))
    assertFalse(CallNotices.isCallService(true, 0, callApp = true, inCommunication = true))
    // A media player's previous, play and next.
    assertFalse(CallNotices.isCallService(true, 3, callApp = true, inCommunication = true))
    assertFalse(CallNotices.isCallService(true, 1, callApp = false, inCommunication = true))
    assertFalse(CallNotices.isCallService(true, 1, callApp = true, inCommunication = false))
  }

  @Test
  fun callApps_areTelegramBuildsAndAppsThatPostedCalls() {
    assertTrue(CallNotices.isCallApp("org.telegram.messenger", emptyList()))
    assertTrue(CallNotices.isCallApp("org.telegram.messenger.web", emptyList()))
    assertTrue(CallNotices.isCallApp("tw.nekomimi.nekogram", listOf("tw.nekomimi.nekogram")))
    assertFalse(CallNotices.isCallApp("org.telegram.messengerx", emptyList()))
    assertFalse(CallNotices.isCallApp("com.example.vpn", listOf("com.whatsapp")))
  }

  @Test
  fun mediaControl_hangsUpOnlyCallsOfCallApps() {
    // Meet's call in progress, from an app that posted no call notification SandFly saw.
    val meet = ongoingCallStyle("meet", 400).copy(packageName = "com.google.android.apps.tachyon")
    val telegram = telegramCallService(300)
    val notices = listOf(meet, telegram)
    assertEquals(
      CallTarget("tg-ongoing", CallIntent.Action(0)),
      CallNotices.endTarget(CallNotices.ofCallApps(notices, emptyList()), own),
    )
    assertNull(CallNotices.endTarget(CallNotices.ofCallApps(listOf(meet), emptyList()), own))
    assertEquals(
      CallTarget("meet", CallIntent.HangUp),
      CallNotices.endTarget(
        CallNotices.ofCallApps(notices, listOf("com.google.android.apps.tachyon")),
        own,
      ),
    )
  }

  @Test
  fun mediaControl_looksForACallOnlyWithACallAppOrARecentCall() {
    val voip = AudioManager.MODE_IN_COMMUNICATION
    // A VoIP call of an app that never posted a call notification: play or pause.
    assertFalse(CallNotices.mediaControlLooksForCall(voip, false, false, false))
    assertTrue(CallNotices.mediaControlLooksForCall(voip, false, true, false))
    assertTrue(CallNotices.mediaControlLooksForCall(voip, false, false, true))
    assertTrue(CallNotices.mediaControlLooksForCall(voip, true, false, false))
    // Telegram rings with the normal audio mode.
    assertTrue(CallNotices.mediaControlLooksForCall(AudioManager.MODE_NORMAL, true, false, false))
    assertFalse(CallNotices.mediaControlLooksForCall(AudioManager.MODE_NORMAL, false, true, true))
    // Play or pause reaches ringing calls and phone calls.
    assertFalse(CallNotices.mediaControlLooksForCall(AudioManager.MODE_RINGTONE, true, true, true))
    assertFalse(CallNotices.mediaControlLooksForCall(AudioManager.MODE_IN_CALL, true, true, true))
  }
}
