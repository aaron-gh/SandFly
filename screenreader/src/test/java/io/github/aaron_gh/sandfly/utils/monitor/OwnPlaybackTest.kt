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

package io.github.aaron_gh.sandfly.utils.monitor

import android.media.AudioAttributes.CONTENT_TYPE_MUSIC
import android.media.AudioAttributes.CONTENT_TYPE_UNKNOWN
import android.media.AudioAttributes.USAGE_ALARM
import android.media.AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY
import android.media.AudioAttributes.USAGE_MEDIA
import android.media.AudioAttributes.USAGE_VOICE_COMMUNICATION
import android.media.AudioManager.MODE_NORMAL
import android.os.Looper
import android.os.SystemClock
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.VolumeKeyPresses
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OwnPlaybackTest {
  private data class Player(val usage: Int, val speech: Boolean)

  private fun others(players: List<Player>, own: Map<Int, Int>): List<Player> =
    OwnPlayback.withoutOwn(players, own, usageOf = { it.usage }, isSpeech = { it.speech })

  @Before
  fun setUp() {
    OwnPlayback.clear()
  }

  @After
  fun tearDown() {
    OwnPlayback.clear()
  }

  @Test
  fun ownSpeechPlayerOfAUsageIsLeftOut() {
    assertEquals(emptyList<Player>(), others(listOf(Player(USAGE_ALARM, true)), mapOf(USAGE_ALARM to 1)))
  }

  @Test
  fun onlyAsManyPlayersAsCountedAreLeftOut() {
    val players = listOf(Player(USAGE_ALARM, true), Player(USAGE_ALARM, true))
    assertEquals(listOf(Player(USAGE_ALARM, true)), others(players, mapOf(USAGE_ALARM to 1)))
  }

  @Test
  fun otherContentTypesAndUsagesStillCount() {
    val alarmClock = Player(USAGE_ALARM, false)
    val media = Player(USAGE_MEDIA, true)
    assertEquals(listOf(alarmClock, media), others(listOf(alarmClock, media), mapOf(USAGE_ALARM to 1)))
  }

  @Test
  fun nothingIsLeftOutWithoutOwnPlayback() {
    val players = listOf(Player(USAGE_ALARM, true))
    assertEquals(players, others(players, emptyMap()))
  }

  @Test
  fun ownCallUsageReadoutIsNoAppCall() {
    val usages =
      others(listOf(Player(USAGE_VOICE_COMMUNICATION, true)), mapOf(USAGE_VOICE_COMMUNICATION to 1))
        .map { it.usage }
    assertFalse(VolumeKeyPresses.isAppCall(usages, USAGE_ASSISTANCE_ACCESSIBILITY, MODE_NORMAL))
    val withCall =
      others(
          listOf(Player(USAGE_VOICE_COMMUNICATION, true), Player(USAGE_VOICE_COMMUNICATION, true)),
          mapOf(USAGE_VOICE_COMMUNICATION to 1),
        )
        .map { it.usage }
    assertTrue(VolumeKeyPresses.isAppCall(withCall, USAGE_ASSISTANCE_ACCESSIBILITY, MODE_NORMAL))
  }

  @Test
  fun usagesCountPerConnection() {
    val first = Any()
    val second = Any()
    OwnPlayback.update(first, setOf(USAGE_ALARM))
    OwnPlayback.update(second, setOf(USAGE_ALARM, USAGE_MEDIA))
    val counts = OwnPlayback.counts()
    assertEquals(2, counts[USAGE_ALARM])
    assertEquals(1, counts[USAGE_MEDIA])
  }

  @Test
  fun endedUsageCountsForAMoment() {
    val owner = Any()
    OwnPlayback.update(owner, setOf(USAGE_ALARM))
    OwnPlayback.update(owner, emptySet())
    val now = SystemClock.uptimeMillis()
    assertEquals(1, OwnPlayback.counts(now)[USAGE_ALARM])
    assertNull(OwnPlayback.counts(now + OwnPlayback.END_MS)[USAGE_ALARM])
  }

  @Test
  fun listenersAreToldOnceAnEndedUsageNoLongerCounts() {
    var told = 0
    val listener = Runnable { told++ }
    OwnPlayback.addListener(listener)
    try {
      val owner = Any()
      OwnPlayback.update(owner, setOf(USAGE_ALARM))
      assertEquals(0, told)
      OwnPlayback.update(owner, emptySet())
      shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(OwnPlayback.END_MS - 1))
      assertEquals(0, told)
      shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1))
      assertEquals(1, told)
      assertNull(OwnPlayback.counts()[USAGE_ALARM])
    } finally {
      OwnPlayback.removeListener(listener)
    }
  }

  @Test
  fun aContinuingUsageDoesNotEnd() {
    var told = 0
    val listener = Runnable { told++ }
    OwnPlayback.addListener(listener)
    try {
      val owner = Any()
      OwnPlayback.update(owner, setOf(USAGE_ALARM))
      OwnPlayback.update(owner, setOf(USAGE_ALARM))
      shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(OwnPlayback.END_MS * 2))
      assertEquals(0, told)
      assertEquals(1, OwnPlayback.counts()[USAGE_ALARM])
    } finally {
      OwnPlayback.removeListener(listener)
    }
  }

  private data class Typed(val usage: Int, val contentType: Int)

  @Test
  fun ownPlayerIsLeftOutByUsageAndContentType() {
    val track = Typed(USAGE_MEDIA, CONTENT_TYPE_UNKNOWN)
    val music = Typed(USAGE_MEDIA, CONTENT_TYPE_MUSIC)
    assertEquals(
      listOf(music),
      OwnPlayback.withoutPlayers(
        listOf(music, track),
        listOf(USAGE_MEDIA to CONTENT_TYPE_UNKNOWN),
        usageOf = { it.usage },
        contentTypeOf = { it.contentType },
      ),
    )
  }

  @Test
  fun onlyOnePlayerIsLeftOutForEachOwnPlayer() {
    val track = Typed(USAGE_MEDIA, CONTENT_TYPE_UNKNOWN)
    assertEquals(
      listOf(track),
      OwnPlayback.withoutPlayers(
        listOf(track, track),
        listOf(USAGE_MEDIA to CONTENT_TYPE_UNKNOWN),
        usageOf = { it.usage },
        contentTypeOf = { it.contentType },
      ),
    )
  }

  @Test
  fun removedPlayerCountsForAMoment() {
    val owner = Any()
    assertFalse(OwnPlayback.hasPlayers())
    OwnPlayback.setPlayer(owner, USAGE_MEDIA, CONTENT_TYPE_UNKNOWN)
    assertTrue(OwnPlayback.hasPlayers())
    OwnPlayback.removePlayer(owner)
    assertTrue(OwnPlayback.hasPlayers())
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(OwnPlayback.END_MS))
    assertFalse(OwnPlayback.hasPlayers())
  }
}
