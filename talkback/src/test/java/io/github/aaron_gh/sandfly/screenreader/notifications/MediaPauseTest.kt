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

package com.google.android.accessibility.talkback.notifications

import android.media.session.PlaybackState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaPauseTest {
  @Test
  fun pausedPlayer_noFocus() {
    assertFalse(MediaPause.shouldPause(false, listOf(PlaybackState.STATE_PAUSED), -1))
  }

  @Test
  fun justPausedPlayerWithAudioStillActive_noFocus() {
    assertFalse(MediaPause.shouldPause(true, listOf(PlaybackState.STATE_PAUSED), -1))
    assertFalse(MediaPause.shouldPause(true, listOf(PlaybackState.STATE_STOPPED), -1))
  }

  @Test
  fun playingSession_focus() {
    assertTrue(MediaPause.shouldPause(false, listOf(PlaybackState.STATE_PLAYING), -1))
    assertTrue(
      MediaPause.shouldPause(
        true,
        listOf(PlaybackState.STATE_PAUSED, PlaybackState.STATE_BUFFERING),
        -1,
      )
    )
  }

  @Test
  fun noSessions_followsMusicActive() {
    assertTrue(MediaPause.shouldPause(true, emptyList(), -1))
    assertFalse(MediaPause.shouldPause(false, emptyList(), -1))
    assertTrue(MediaPause.shouldPause(true, listOf(null, PlaybackState.STATE_NONE), -1))
  }

  @Test
  fun sessionsNotReadable_followsMusicActive() {
    assertTrue(MediaPause.shouldPause(true, null, -1))
    assertFalse(MediaPause.shouldPause(false, null, -1))
  }

  @Test
  fun rightAfterPreviousReadingPaused_focus() {
    // The player the previous reading paused hasn't started again yet.
    assertTrue(MediaPause.shouldPause(false, listOf(PlaybackState.STATE_PAUSED), 100))
    assertFalse(
      MediaPause.shouldPause(false, listOf(PlaybackState.STATE_PAUSED), MediaPause.REFOCUS_MS)
    )
  }
}
