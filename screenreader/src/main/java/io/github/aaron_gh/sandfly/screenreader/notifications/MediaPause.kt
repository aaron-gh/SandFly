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

import android.content.ComponentName
import android.content.Context
import android.media.AudioManager
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import io.github.aaron_gh.sandfly.screenreader.notificationlist.NotificationListService
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.utils.output.BluetoothKeepAwake

/**
 * Whether reading a notification under "Pause the media while reading" takes transient audio
 * focus. Taking it from a paused player that still holds focus makes some players start playing
 * when focus returns, so it is taken only while media plays.
 */
internal object MediaPause {
  private const val TAG = "MediaPause"

  /** How long after a reading gave focus back the next reading takes it again unchecked. */
  const val REFOCUS_MS = 2_000L

  /**
   * Whether to take focus. [sessionStates] are the playback states of the active media sessions,
   * null when SandFly can't see them. [sinceFocusAbandoned] is how long ago the previous reading
   * gave focus back, or a negative value when it held none: the media it paused may not have
   * started again yet.
   */
  fun shouldPause(
    musicActive: Boolean,
    sessionStates: List<Int?>?,
    sinceFocusAbandoned: Long,
  ): Boolean {
    if (sinceFocusAbandoned in 0 until REFOCUS_MS) return true
    if (sessionStates == null) return musicActive
    if (sessionStates.any { it in PLAYING_STATES }) return true
    // A paused or stopped session: media played by a player without a session is less likely
    // than the paused player's audio output not having stopped yet, or still running silent.
    if (sessionStates.any { it in PAUSED_STATES }) return false
    return musicActive
  }

  /** Reads the device and decides as [shouldPause] does. */
  fun shouldPause(context: Context, sinceFocusAbandoned: Long): Boolean {
    val musicActive =
      context.getSystemService(AudioManager::class.java)?.let { BluetoothKeepAwake.isMusicActive(it) } == true
    val states =
      try {
        context
          .getSystemService(MediaSessionManager::class.java)
          ?.getActiveSessions(ComponentName(context, NotificationListService.COMPONENT_CLASS))
          ?.map { it.playbackState?.state }
      } catch (e: SecurityException) {
        LogUtils.d(TAG, "No access to media sessions")
        null
      }
    val pause = shouldPause(musicActive, states, sinceFocusAbandoned)
    LogUtils.d(
      TAG,
      "Pause media: %b (music active %b, session states %s)",
      pause,
      musicActive,
      states,
    )
    return pause
  }

  private val PLAYING_STATES =
    setOf(
      PlaybackState.STATE_PLAYING,
      PlaybackState.STATE_BUFFERING,
      PlaybackState.STATE_FAST_FORWARDING,
      PlaybackState.STATE_REWINDING,
      PlaybackState.STATE_CONNECTING,
      PlaybackState.STATE_SKIPPING_TO_NEXT,
      PlaybackState.STATE_SKIPPING_TO_PREVIOUS,
      PlaybackState.STATE_SKIPPING_TO_QUEUE_ITEM,
    )

  private val PAUSED_STATES = setOf(PlaybackState.STATE_PAUSED, PlaybackState.STATE_STOPPED)
}
