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
import android.os.Looper
import android.telephony.TelephonyManager.CALL_STATE_IDLE
import android.telephony.TelephonyManager.CALL_STATE_OFFHOOK
import android.telephony.TelephonyManager.CALL_STATE_RINGING
import android.util.Log
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.time.Duration
import java.util.function.BooleanSupplier
import java.util.function.IntSupplier
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CallerAnnouncerTest {
  private lateinit var context: Context
  private val spoken = mutableListOf<String>()
  private var callState = CALL_STATE_IDLE
  private var audioMode = AudioManager.MODE_NORMAL
  private var speaking = false
  private var inShade: CharSequence? = null
  private var listener = false
  private lateinit var announcer: CallerAnnouncer

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    announcer =
      CallerAnnouncer(
        context = context,
        speak = { spoken += it.toString() },
        callState = IntSupplier { callState },
        isSpeaking = BooleanSupplier { speaking },
        audioMode = IntSupplier { audioMode },
        callerInShade = { inShade },
        listenerConnected = BooleanSupplier { listener },
      )
  }

  @After
  fun tearDown() {
    announcer.shutdown()
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .remove(context.getString(R.string.pref_announce_caller_key))
      .commit()
  }

  private fun setMode(value: String) {
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .putString(context.getString(R.string.pref_announce_caller_key), value)
      .commit()
  }

  private fun idle(ms: Long) {
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
  }

  /** Returns whether the call notification is announced. */
  private fun ring(caller: String): Boolean {
    callState = CALL_STATE_RINGING
    announcer.onIncomingCall(
      Notification.Builder(context, "calls")
        .setCategory(Notification.CATEGORY_CALL)
        .setContentTitle(caller)
        .setContentText("Incoming call")
        .build()
    )
    return announcer.onIncomingCallAnnounced()
  }

  @Test
  fun settingValues_areParsed_withOnceForAnythingElse() {
    assertEquals(CallerAnnouncer.Mode.ONCE, CallerAnnouncer.parse("once"))
    assertEquals(CallerAnnouncer.Mode.TWICE, CallerAnnouncer.parse("twice"))
    assertEquals(CallerAnnouncer.Mode.THREE_TIMES, CallerAnnouncer.parse("three_times"))
    assertEquals(CallerAnnouncer.Mode.FOUR_TIMES, CallerAnnouncer.parse("four_times"))
    assertEquals(CallerAnnouncer.Mode.FIVE_TIMES, CallerAnnouncer.parse("five_times"))
    assertEquals(CallerAnnouncer.Mode.REPEAT, CallerAnnouncer.parse("repeat"))
    assertEquals(CallerAnnouncer.Mode.OFF, CallerAnnouncer.parse("off"))
    assertEquals(CallerAnnouncer.Mode.ONCE, CallerAnnouncer.parse(null))
    assertEquals(CallerAnnouncer.Mode.ONCE, CallerAnnouncer.parse("unknown"))
  }

  @Test
  fun defaultMode_isOnce_andAnnouncesCalls() {
    assertEquals(CallerAnnouncer.Mode.ONCE, CallerAnnouncer.mode(context))
    assertTrue(announcer.announcesIncomingCalls())
    setMode("off")
    assertTrue(!announcer.announcesIncomingCalls())
  }

  @Test
  fun once_doesNotRepeat() {
    ring("Sam")
    idle(30_000)
    assertEquals(emptyList<String>(), spoken)
  }

  @Test
  fun once_doesNotAnnounceAnUpdateOfTheCallNotificationAgain() {
    assertTrue(ring("Sam"))
    assertFalse(ring("Sam"))
    // Another caller text, such as the name after the number, is announced.
    assertTrue(ring("Alex"))
    assertFalse(ring("Alex"))
    // The next call is announced.
    callState = CALL_STATE_IDLE
    announcer.onCallStateChanged(CALL_STATE_RINGING, CALL_STATE_IDLE)
    assertTrue(ring("Alex"))
  }

  @Test
  fun settingValues_matchTheList() {
    val values = context.resources.getStringArray(R.array.pref_announce_caller_values)
    assertEquals(
      listOf("once", "twice", "three_times", "four_times", "five_times", "repeat", "off"),
      values.toList(),
    )
    assertEquals(
      values.size,
      context.resources.getStringArray(R.array.pref_announce_caller_entries).size,
    )
    assertEquals(
      listOf(1, 2, 3, 4, 5, Int.MAX_VALUE, 0),
      values.map { CallerAnnouncer.parse(it).announcements },
    )
  }

  @Test
  fun twice_countsTheCallNotificationAsTheFirst() {
    setMode("twice")
    ring("Sam")
    idle(CallerAnnouncer.REPEAT_MS)
    assertEquals(1, spoken.size)
    assertTrue(spoken[0].contains("Sam"))
    idle(60_000)
    assertEquals(1, spoken.size)
  }

  @Test
  fun counts_sayTheCallerThatNumberOfTimesInAll() {
    for ((value, announcements) in
      listOf("three_times" to 3, "four_times" to 4, "five_times" to 5)) {
      setMode(value)
      spoken.clear()
      ring("Sam")
      idle(CallerAnnouncer.REPEAT_MS * (announcements - 2))
      assertEquals(value, announcements - 2, spoken.size)
      idle(CallerAnnouncer.REPEAT_MS)
      assertEquals(value, announcements - 1, spoken.size)
      idle(60_000)
      assertEquals(value, announcements - 1, spoken.size)
      callState = CALL_STATE_IDLE
      announcer.onCallStateChanged(CALL_STATE_RINGING, CALL_STATE_IDLE)
    }
  }

  @Test
  fun counts_includeAnotherCallNotificationAnnouncement() {
    setMode("three_times")
    ring("Sam")
    idle(CallerAnnouncer.REPEAT_MS)
    assertEquals(1, spoken.size)
    // The call notification is announced again: the third announcement.
    announcer.onIncomingCallAnnounced()
    idle(60_000)
    assertEquals(1, spoken.size)
  }

  @Test
  fun counts_aCallNotificationAnnouncedAgainAfterTheCountIsNotAnnounced() {
    setMode("twice")
    ring("Sam")
    idle(CallerAnnouncer.REPEAT_MS)
    assertEquals(1, spoken.size)
    assertFalse(announcer.onIncomingCallAnnounced())
    idle(60_000)
    assertEquals(1, spoken.size)
    // The next call counts again.
    callState = CALL_STATE_IDLE
    announcer.onCallStateChanged(CALL_STATE_RINGING, CALL_STATE_IDLE)
    ring("Sam")
    idle(CallerAnnouncer.REPEAT_MS)
    assertEquals(2, spoken.size)
  }

  @Test
  fun counts_anotherCallerCountsAgain() {
    setMode("twice")
    ring("Sam")
    idle(CallerAnnouncer.REPEAT_MS)
    ring("Alex")
    idle(CallerAnnouncer.REPEAT_MS)
    assertEquals(2, spoken.size)
    assertTrue(spoken[1].contains("Alex"))
  }

  @Test
  fun counts_doNotCountWaitsForSpeech() {
    setMode("twice")
    ring("Sam")
    speaking = true
    idle(CallerAnnouncer.REPEAT_MS + 3 * CallerAnnouncer.BUSY_RETRY_MS)
    assertEquals(0, spoken.size)
    speaking = false
    idle(CallerAnnouncer.BUSY_RETRY_MS)
    assertEquals(1, spoken.size)
    idle(60_000)
    assertEquals(1, spoken.size)
  }

  @Test
  fun counts_stopWhenTheCallIsAnswered() {
    setMode("five_times")
    ring("Sam")
    idle(CallerAnnouncer.REPEAT_MS)
    callState = CALL_STATE_OFFHOOK
    announcer.onCallStateChanged(CALL_STATE_RINGING, CALL_STATE_OFFHOOK)
    idle(60_000)
    assertEquals(1, spoken.size)
  }

  @Test
  fun counts_startAgainForTheNextCall() {
    setMode("twice")
    ring("Sam")
    idle(60_000)
    assertEquals(1, spoken.size)
    callState = CALL_STATE_IDLE
    announcer.onCallStateChanged(CALL_STATE_RINGING, CALL_STATE_IDLE)
    ring("Alex")
    idle(60_000)
    assertEquals(2, spoken.size)
    assertTrue(spoken[1].contains("Alex"))
  }

  @Test
  fun counts_followALowerCountChosenWhileTheCallRings() {
    setMode("five_times")
    ring("Sam")
    idle(CallerAnnouncer.REPEAT_MS)
    assertEquals(1, spoken.size)
    setMode("twice")
    idle(60_000)
    assertEquals(1, spoken.size)
  }

  @Test
  fun repeat_saysTheCallerEveryFiveSecondsWhileTheCallRings() {
    setMode("repeat")
    ring("Sam")
    idle(CallerAnnouncer.REPEAT_MS - 1)
    assertEquals(0, spoken.size)
    idle(1)
    assertEquals(1, spoken.size)
    assertTrue(spoken[0].contains("Sam"))
    idle(CallerAnnouncer.REPEAT_MS)
    assertEquals(2, spoken.size)
  }

  @Test
  fun repeat_stopsWhenTheCallIsAnswered() {
    setMode("repeat")
    ring("Sam")
    idle(CallerAnnouncer.REPEAT_MS)
    callState = CALL_STATE_OFFHOOK
    announcer.onCallStateChanged(CALL_STATE_RINGING, CALL_STATE_OFFHOOK)
    idle(30_000)
    assertEquals(1, spoken.size)
  }

  @Test
  fun repeat_stopsWhenNothingShowsARingingCall() {
    setMode("repeat")
    ring("Sam")
    // An app's call: no call state change, and it is no longer in the shade.
    callState = CALL_STATE_IDLE
    idle(30_000)
    assertEquals(0, spoken.size)
  }

  @Test
  fun repeat_followsTheShadeForAnAppCall() {
    setMode("repeat")
    ring("Sam")
    callState = CALL_STATE_IDLE
    inShade = "Call, Alex, WhatsApp voice call"
    idle(CallerAnnouncer.REPEAT_MS)
    assertEquals(listOf("Call, Alex, WhatsApp voice call"), spoken)
    inShade = null
    idle(30_000)
    assertEquals(1, spoken.size)
  }

  @Test
  fun repeat_waitsForSpeechToEnd() {
    setMode("repeat")
    ring("Sam")
    speaking = true
    idle(CallerAnnouncer.REPEAT_MS + 3 * CallerAnnouncer.BUSY_RETRY_MS)
    assertEquals(0, spoken.size)
    speaking = false
    idle(CallerAnnouncer.BUSY_RETRY_MS)
    assertEquals(1, spoken.size)
  }

  @Test
  fun repeat_stopsWhenTheSettingChanges() {
    setMode("repeat")
    ring("Sam")
    setMode("once")
    idle(30_000)
    assertEquals(0, spoken.size)
  }

  @Test
  fun repeat_endsAfterTheLongestRingingTime() {
    setMode("repeat")
    ring("Sam")
    idle(CallerAnnouncer.MAX_REPEAT_MS + 60_000)
    val count = spoken.size
    assertTrue(count <= (CallerAnnouncer.MAX_REPEAT_MS / CallerAnnouncer.REPEAT_MS).toInt())
    idle(60_000)
    assertEquals(count, spoken.size)
  }

  @Test
  fun repeat_stopsOnShutdown() {
    setMode("repeat")
    ring("Sam")
    announcer.shutdown()
    idle(30_000)
    assertEquals(0, spoken.size)
  }

  @Test
  fun sayCaller_saysTheRingingCaller_alsoWithAnnouncementsOff() {
    setMode("off")
    ring("Sam")
    assertTrue(announcer.sayCallerText().toString().contains("Sam"))
  }

  @Test
  fun sayCaller_withoutACall_saysNoIncomingCall() {
    assertEquals(
      context.getString(R.string.answer_call_no_call),
      announcer.sayCallerText().toString(),
    )
  }

  @Test
  fun sayCaller_afterTheCallEnds_saysNoIncomingCall() {
    ring("Sam")
    callState = CALL_STATE_IDLE
    announcer.onCallStateChanged(CALL_STATE_RINGING, CALL_STATE_IDLE)
    assertEquals(
      context.getString(R.string.answer_call_no_call),
      announcer.sayCallerText().toString(),
    )
  }

  @Test
  fun sayCaller_whileRingingWithoutANotification_saysIncomingCall() {
    callState = CALL_STATE_RINGING
    assertEquals(
      context.getString(R.string.say_caller_unknown),
      announcer.sayCallerText().toString(),
    )
  }

  @Test
  fun choose_prefersTheShade_thenARingingCall() {
    assertEquals("shade", CallerAnnouncer.choose("shade", "recent", false, true, true))
    assertEquals("recent", CallerAnnouncer.choose(null, "recent", true, true, true))
    assertNull(CallerAnnouncer.choose(null, null, true, false, false))
  }

  @Test
  fun choose_withoutARingingCall_usesTheRecentCallOnlyWithoutTheShadeAndOutsideACall() {
    assertNull(CallerAnnouncer.choose(null, "recent", false, false, true))
    assertNull(CallerAnnouncer.choose(null, "recent", false, true, false))
    assertEquals("recent", CallerAnnouncer.choose(null, "recent", false, false, false))
  }

  @Test
  fun inCall_isFoundFromTheCallStateOrTheAudioMode() {
    assertTrue(CallerAnnouncer.isInCall(CALL_STATE_OFFHOOK, AudioManager.MODE_NORMAL))
    assertTrue(CallerAnnouncer.isInCall(CALL_STATE_IDLE, AudioManager.MODE_IN_COMMUNICATION))
    assertTrue(!CallerAnnouncer.isInCall(CALL_STATE_RINGING, AudioManager.MODE_RINGTONE))
  }

  @Test
  fun debugLog_readsTheShadeOnlyWithTheListener_andKeepsWhatSayCallerSays() {
    val level = LogUtils.getLogLevel()
    LogUtils.setLogLevel(Log.DEBUG)
    try {
      var shadeReads = 0
      val logging =
        CallerAnnouncer(
          context = context,
          speak = { spoken += it.toString() },
          callState = IntSupplier { callState },
          isSpeaking = BooleanSupplier { speaking },
          audioMode = IntSupplier { audioMode },
          callerInShade = { inShade },
          listenerConnected = BooleanSupplier { listener },
          callsInShade = {
            shadeReads++
            "none"
          },
        )
      callState = CALL_STATE_RINGING
      assertEquals(context.getString(R.string.say_caller_unknown), logging.sayCallerText().toString())
      assertEquals(0, shadeReads)
      listener = true
      inShade = "Alex"
      assertEquals("Alex", logging.sayCallerText().toString())
      assertEquals(1, shadeReads)
      logging.logCallNotification(
        "com.example.dialer",
        Notification.Builder(context, "calls").setCategory(Notification.CATEGORY_CALL).build(),
        incoming = true,
      )
      logging.shutdown()
    } finally {
      LogUtils.setLogLevel(level)
    }
  }

  @Test
  fun listenerCall_announcesCallerImmediatelyAndRepeats() {
    setMode("twice")
    val firstSpoken = mutableListOf<String>()
    val firstAnnouncer =
      CallerAnnouncer(
        context = context,
        speak = { spoken += it.toString() },
        callState = IntSupplier { callState },
        isSpeaking = BooleanSupplier { speaking },
        audioMode = IntSupplier { audioMode },
        callerInShade = { inShade },
        listenerConnected = BooleanSupplier { true },
        speakFirst = { firstSpoken += it.toString() },
      )
    val callNotification =
      Notification.Builder(context, "calls")
        .setCategory(Notification.CATEGORY_CALL)
        .setContentTitle("Sam")
        .setContentText("Incoming call")
        .setFullScreenIntent(
          android.app.PendingIntent.getActivity(
            context,
            0,
            android.content.Intent(),
            android.app.PendingIntent.FLAG_IMMUTABLE,
          ),
          true,
        )
        .build()
    callState = CALL_STATE_RINGING
    assertTrue(
      firstAnnouncer.onCallNotificationFromListener(
        "com.google.android.dialer",
        callNotification,
        dnd = false,
        allowedDuringDnd = false,
      )
    )
    assertEquals(1, firstSpoken.size)
    assertTrue(firstSpoken[0].contains("Sam"))
    assertEquals(0, spoken.size)
    idle(CallerAnnouncer.REPEAT_MS)
    assertEquals(1, spoken.size)
    assertTrue(spoken[0].contains("Sam"))
    idle(60_000)
    assertEquals(1, spoken.size)
    firstAnnouncer.shutdown()
  }

  @Test
  fun listenerCall_respectsDndAndOff_whileKeepingSayCaller() {
    setMode("twice")
    val callNotification =
      Notification.Builder(context, "calls")
        .setCategory(Notification.CATEGORY_CALL)
        .setContentTitle("Sam")
        .setContentText("Incoming call")
        .build()
    callState = CALL_STATE_RINGING
    assertFalse(
      announcer.onCallNotificationFromListener(
        "com.google.android.dialer",
        callNotification,
        dnd = true,
        allowedDuringDnd = false,
      )
    )
    assertEquals(0, spoken.size)
    assertTrue(announcer.sayCallerText().toString().contains("Sam"))

    setMode("off")
    assertFalse(
      announcer.onCallNotificationFromListener(
        "com.google.android.dialer",
        callNotification,
        dnd = false,
        allowedDuringDnd = true,
      )
    )
    assertTrue(announcer.sayCallerText().toString().contains("Sam"))
  }

  @Test
  fun listenerCall_ignoresNonIncomingOrNonCallNotification() {
    setMode("twice")
    val missedCall =
      Notification.Builder(context, "missed")
        .setCategory(Notification.CATEGORY_MISSED_CALL)
        .setContentTitle("Sam")
        .build()
    assertFalse(
      announcer.onCallNotificationFromListener(
        "com.google.android.dialer",
        missedCall,
        dnd = false,
        allowedDuringDnd = true,
      )
    )
    val ongoingCall =
      Notification.Builder(context, "calls")
        .setCategory(Notification.CATEGORY_CALL)
        .setContentTitle("Sam")
        .setOngoing(true)
        .build()
    assertFalse(
      announcer.onCallNotificationFromListener(
        "com.google.android.dialer",
        ongoingCall,
        dnd = false,
        allowedDuringDnd = true,
      )
    )
  }

  private fun plainCallNotification(caller: String) =
    Notification.Builder(context, "calls")
      .setCategory(Notification.CATEGORY_CALL)
      .setContentTitle(caller)
      .setContentText("Incoming call")
      .build()

  @Test
  fun listenerCall_postedJustBeforeTheCallStateRings_isAnnouncedWhenItRings() {
    setMode("twice")
    val firstSpoken = mutableListOf<String>()
    val lateAnnouncer =
      CallerAnnouncer(
        context = context,
        speak = { spoken += it.toString() },
        callState = IntSupplier { callState },
        isSpeaking = BooleanSupplier { speaking },
        audioMode = IntSupplier { audioMode },
        callerInShade = { inShade },
        listenerConnected = BooleanSupplier { true },
        speakFirst = { firstSpoken += it.toString() },
      )
    try {
      // OnePlus's phone app posts the call's notification before the call state turns ringing.
      assertFalse(
        lateAnnouncer.onCallNotificationFromListener(
          "com.android.incallui",
          plainCallNotification("Sam"),
          dnd = false,
          allowedDuringDnd = true,
        )
      )
      assertEquals(0, firstSpoken.size)
      idle(300)
      callState = CALL_STATE_RINGING
      lateAnnouncer.onCallStateChanged(CALL_STATE_IDLE, CALL_STATE_RINGING)
      assertEquals(1, firstSpoken.size)
      assertTrue(firstSpoken[0].contains("Sam"))
      assertTrue(lateAnnouncer.sayCallerText().toString().contains("Sam"))
      idle(CallerAnnouncer.REPEAT_MS)
      assertEquals(1, spoken.size)
      assertTrue(spoken[0].contains("Sam"))
    } finally {
      lateAnnouncer.shutdown()
    }
  }

  @Test
  fun listenerCall_notIncoming_isLeftAloneWhenTheCallStateRingsLateOrDuringACall() {
    val firstSpoken = mutableListOf<String>()
    val lateAnnouncer =
      CallerAnnouncer(
        context = context,
        speak = { spoken += it.toString() },
        callState = IntSupplier { callState },
        isSpeaking = BooleanSupplier { speaking },
        audioMode = IntSupplier { audioMode },
        callerInShade = { inShade },
        listenerConnected = BooleanSupplier { true },
        speakFirst = { firstSpoken += it.toString() },
      )
    try {
      lateAnnouncer.onCallNotificationFromListener(
        "com.android.incallui",
        plainCallNotification("Sam"),
        dnd = false,
        allowedDuringDnd = true,
      )
      idle(CallerAnnouncer.LATE_RINGING_MS + 1)
      callState = CALL_STATE_RINGING
      lateAnnouncer.onCallStateChanged(CALL_STATE_IDLE, CALL_STATE_RINGING)
      assertEquals(0, firstSpoken.size)

      // A call in progress: its notification isn't taken for a call that rings while it goes on.
      callState = CALL_STATE_OFFHOOK
      lateAnnouncer.onCallStateChanged(CALL_STATE_RINGING, CALL_STATE_OFFHOOK)
      lateAnnouncer.onCallNotificationFromListener(
        "com.android.incallui",
        Notification.Builder(context, "calls")
          .setCategory(Notification.CATEGORY_CALL)
          .setContentTitle("Alex")
          .setOngoing(true)
          .build(),
        dnd = false,
        allowedDuringDnd = true,
      )
      callState = CALL_STATE_RINGING
      lateAnnouncer.onCallStateChanged(CALL_STATE_OFFHOOK, CALL_STATE_RINGING)
      assertEquals(0, firstSpoken.size)

      // Do Not Disturb as it was when the notification was posted.
      callState = CALL_STATE_IDLE
      lateAnnouncer.onCallStateChanged(CALL_STATE_RINGING, CALL_STATE_IDLE)
      lateAnnouncer.onCallNotificationFromListener(
        "com.android.incallui",
        plainCallNotification("Kim"),
        dnd = true,
        allowedDuringDnd = false,
      )
      callState = CALL_STATE_RINGING
      lateAnnouncer.onCallStateChanged(CALL_STATE_IDLE, CALL_STATE_RINGING)
      assertEquals(0, firstSpoken.size)
      assertTrue(lateAnnouncer.sayCallerText().toString().contains("Kim"))
    } finally {
      lateAnnouncer.shutdown()
    }
  }

  private fun announcerWithFirst(firstSpoken: MutableList<String>) =
    CallerAnnouncer(
      context = context,
      speak = { spoken += it.toString() },
      callState = IntSupplier { callState },
      isSpeaking = BooleanSupplier { speaking },
      audioMode = IntSupplier { audioMode },
      callerInShade = { inShade },
      listenerConnected = BooleanSupplier { true },
      speakFirst = { firstSpoken += it.toString() },
    )

  @Test
  fun eventCall_spokenJustBeforeTheCallStateRings_isRepeatedWhileItRings() {
    setMode("repeat")
    val firstSpoken = mutableListOf<String>()
    val lateAnnouncer = announcerWithFirst(firstSpoken)
    try {
      // OnePlus's phone app posts the call's notification before the call state turns ringing; its
      // accessibility event was announced as a call notification.
      lateAnnouncer.onNotIncomingCallEvent("com.android.incallui", plainCallNotification("Sam"), spoken = true)
      idle(600)
      callState = CALL_STATE_RINGING
      lateAnnouncer.onCallStateChanged(CALL_STATE_IDLE, CALL_STATE_RINGING)
      // Said already with the notification, not again at once.
      assertEquals(0, firstSpoken.size)
      assertTrue(lateAnnouncer.sayCallerText().toString().contains("Sam"))
      idle(CallerAnnouncer.REPEAT_MS)
      assertEquals(1, spoken.size)
      assertTrue(spoken[0].contains("Sam"))
      idle(CallerAnnouncer.REPEAT_MS)
      assertEquals(2, spoken.size)
      // Answered: no more repeats.
      callState = CALL_STATE_OFFHOOK
      lateAnnouncer.onCallStateChanged(CALL_STATE_RINGING, CALL_STATE_OFFHOOK)
      idle(CallerAnnouncer.REPEAT_MS * 2)
      assertEquals(2, spoken.size)
    } finally {
      lateAnnouncer.shutdown()
    }
  }

  @Test
  fun eventCall_notSpoken_isSaidWhenTheCallStateRings() {
    val firstSpoken = mutableListOf<String>()
    val lateAnnouncer = announcerWithFirst(firstSpoken)
    try {
      lateAnnouncer.onNotIncomingCallEvent("com.android.incallui", plainCallNotification("Sam"), spoken = false)
      idle(300)
      callState = CALL_STATE_RINGING
      lateAnnouncer.onCallStateChanged(CALL_STATE_IDLE, CALL_STATE_RINGING)
      assertEquals(1, firstSpoken.size)
      assertTrue(firstSpoken[0].contains("Sam"))
    } finally {
      lateAnnouncer.shutdown()
    }
  }

  @Test
  fun eventCall_ringingLateOrDuringACall_isLeftAlone() {
    setMode("repeat")
    val firstSpoken = mutableListOf<String>()
    val lateAnnouncer = announcerWithFirst(firstSpoken)
    try {
      lateAnnouncer.onNotIncomingCallEvent("com.android.incallui", plainCallNotification("Sam"), spoken = true)
      idle(CallerAnnouncer.LATE_RINGING_MS + 1)
      callState = CALL_STATE_RINGING
      lateAnnouncer.onCallStateChanged(CALL_STATE_IDLE, CALL_STATE_RINGING)
      idle(CallerAnnouncer.REPEAT_MS * 2)
      assertEquals(0, firstSpoken.size)
      assertEquals(0, spoken.size)

      // Posted during a call: not taken for a call that rings after it.
      callState = CALL_STATE_OFFHOOK
      lateAnnouncer.onCallStateChanged(CALL_STATE_RINGING, CALL_STATE_OFFHOOK)
      lateAnnouncer.onNotIncomingCallEvent("com.android.incallui", plainCallNotification("Alex"), spoken = true)
      callState = CALL_STATE_RINGING
      lateAnnouncer.onCallStateChanged(CALL_STATE_OFFHOOK, CALL_STATE_RINGING)
      idle(CallerAnnouncer.REPEAT_MS * 2)
      assertEquals(0, spoken.size)
    } finally {
      lateAnnouncer.shutdown()
    }
  }

  @Test
  fun eventCall_followedByTheIncomingCallNotification_countsOnce() {
    setMode("twice")
    val firstSpoken = mutableListOf<String>()
    val lateAnnouncer = announcerWithFirst(firstSpoken)
    try {
      lateAnnouncer.onNotIncomingCallEvent("com.android.incallui", plainCallNotification("Sam"), spoken = true)
      // The app's next notification for the call is an incoming call, announced as one.
      lateAnnouncer.onIncomingCall(plainCallNotification("Sam"))
      assertTrue(lateAnnouncer.onIncomingCallAnnounced())
      callState = CALL_STATE_RINGING
      lateAnnouncer.onCallStateChanged(CALL_STATE_IDLE, CALL_STATE_RINGING)
      // The second of two announcements.
      idle(CallerAnnouncer.REPEAT_MS)
      assertEquals(1, spoken.size)
      idle(CallerAnnouncer.REPEAT_MS * 2)
      assertEquals(1, spoken.size)
    } finally {
      lateAnnouncer.shutdown()
    }
  }

  @Test
  fun listenerCall_isNotedInTheCallLog_withTheVolumeUsed_andNoCaller() {
    ReportNotes.calls.clear()
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    prefs.edit().putString(FailoverTextToSpeech.PREF_CALLER_STREAM_KEY, "ring").commit()
    try {
      callState = CALL_STATE_RINGING
      assertTrue(
        announcer.onCallNotificationFromListener(
          "com.android.incallui",
          Notification.Builder(context, "calls")
            .setCategory(Notification.CATEGORY_CALL)
            .setContentTitle("Sam")
            .setContentText("Incoming call")
            .build(),
          dnd = false,
          allowedDuringDnd = true,
        )
      )
      setMode("off")
      announcer.onCallNotificationFromListener(
        "com.android.incallui",
        Notification.Builder(context, "calls")
          .setCategory(Notification.CATEGORY_CALL)
          .setContentTitle("Alex")
          .setContentText("Incoming call")
          .build(),
        dnd = false,
        allowedDuringDnd = true,
      )
      val log = ReportNotes.calls.read().orEmpty()
      assertTrue(log, log.contains("Call notification of com.android.incallui: incoming call true"))
      assertTrue(log, log.contains("Caller announced: Caller audio channel ring, volume used ring"))
      assertTrue(log, log.contains("Caller not announced: Announce caller is off"))
      assertFalse(log, log.contains("Sam") || log.contains("Alex"))
    } finally {
      prefs.edit().remove(FailoverTextToSpeech.PREF_CALLER_STREAM_KEY).commit()
      ReportNotes.calls.clear()
    }
  }
}
