package io.github.aaron_gh.sandfly.screenreader.gesture

import android.content.ComponentName
import android.content.Context
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.SystemClock
import android.view.KeyEvent
import io.github.aaron_gh.sandfly.screenreader.notificationlist.NotificationListService
import io.github.aaron_gh.sandfly.screenreader.report.ReportNotes
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * Moves the playing media back or forward.
 *
 * The playing app's media session is used when SandFly may see it, which it may while its
 * notification access is on: the position moves [STEP_MS] if the app can seek, or the app's own
 * rewind or fast forward runs. Otherwise the rewind or fast forward media key is sent.
 */
object MediaSeek {

  private const val TAG = "MediaSeek"

  /** How far a step moves the position. */
  const val STEP_MS = 10_000L

  /** What a step did. */
  enum class Result {
    /** The playing app's session moved the position, or ran its own rewind or fast forward. */
    SESSION,
    /** No session could, and the media key was sent. */
    MEDIA_KEY,
    /** Notification access is off, so no session was seen, and the media key was sent. */
    NO_ACCESS,
  }

  /**
   * Moves the playing media [STEP_MS] forward, or back if not [forward], and notes for problem
   * reports which session it used, in [app], the app shown, and what it did.
   */
  @JvmStatic
  fun seek(context: Context, forward: Boolean, app: String): Result {
    val command = if (forward) "Fast forward" else "Rewind"
    val sessions = sessions(context)
    val controller = sessions?.let { activeController(it) }
    val result =
      when {
        controller != null && seek(controller, forward) -> Result.SESSION
        sessions == null -> Result.NO_ACCESS
        else -> Result.MEDIA_KEY
      }
    ReportNotes.mediaCommands.add(
      "$command in ${app.ifEmpty { "no app" }}: " +
        when {
          sessions == null -> "no notification access"
          controller == null -> "no media session"
          else -> describe(controller)
        } +
        if (result == Result.SESSION) "; done by the session" else "; media key sent"
    )
    if (result != Result.SESSION) {
      sendMediaKey(context, forward)
    }
    return result
  }

  private fun sendMediaKey(context: Context, forward: Boolean) {
    val audioManager = context.getSystemService(AudioManager::class.java) ?: return
    val keyCode =
      if (forward) KeyEvent.KEYCODE_MEDIA_FAST_FORWARD else KeyEvent.KEYCODE_MEDIA_REWIND
    audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
    audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
  }

  private fun seek(controller: MediaController, forward: Boolean): Boolean {
    val state = controller.playbackState ?: return false
    val actions = state.actions
    if (actions and PlaybackState.ACTION_SEEK_TO != 0L && state.position >= 0) {
      val duration =
        controller.metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.takeIf { it > 0 }
      val target =
        newPosition(
          currentPosition(state, SystemClock.elapsedRealtime()),
          if (forward) STEP_MS else -STEP_MS,
          duration,
        )
      controller.transportControls.seekTo(target)
      return true
    }
    if (forward && actions and PlaybackState.ACTION_FAST_FORWARD != 0L) {
      controller.transportControls.fastForward()
      return true
    }
    if (!forward && actions and PlaybackState.ACTION_REWIND != 0L) {
      controller.transportControls.rewind()
      return true
    }
    return false
  }

  /** The session's package and the playback state a step depends on, for problem reports. */
  private fun describe(controller: MediaController): String {
    val state = controller.playbackState ?: return "${controller.packageName}, no playback state"
    return describe(controller.packageName, state.state, state.position, state.actions)
  }

  /** The position at [now], in [SystemClock.elapsedRealtime] terms, of media in [state]. */
  internal fun currentPosition(state: PlaybackState, now: Long): Long {
    if (state.state != PlaybackState.STATE_PLAYING || state.lastPositionUpdateTime <= 0) {
      return state.position
    }
    val elapsed = (now - state.lastPositionUpdateTime).coerceAtLeast(0)
    return state.position + (elapsed * state.playbackSpeed).toLong()
  }

  /** [position] moved by [step], kept within the media, of [duration] if known. */
  internal fun newPosition(position: Long, step: Long, duration: Long?): Long {
    val moved = (position + step).coerceAtLeast(0)
    return if (duration == null) moved else moved.coerceAtMost(duration)
  }

  /**
   * The playback state of the session of [packageName], in [playbackState] at [position] with
   * [actions], as a problem report note says it.
   */
  internal fun describe(
    packageName: String,
    playbackState: Int,
    position: Long,
    actions: Long,
  ): String {
    fun has(action: Long) = if (actions and action != 0L) "yes" else "no"
    return "$packageName, state $playbackState, position $position, " +
      "seek ${has(PlaybackState.ACTION_SEEK_TO)}, " +
      "rewind ${has(PlaybackState.ACTION_REWIND)}, " +
      "fast forward ${has(PlaybackState.ACTION_FAST_FORWARD)}"
  }

  /** The active media sessions, or null when SandFly may not see them. */
  private fun sessions(context: Context): List<MediaController>? {
    val manager = context.getSystemService(MediaSessionManager::class.java) ?: return null
    return try {
      manager.getActiveSessions(ComponentName(context, NotificationListService.COMPONENT_CLASS))
    } catch (e: SecurityException) {
      // Notification access is off.
      LogUtils.d(TAG, "No access to media sessions")
      null
    }
  }

  /** The session of the app playing media, or the most recent one. */
  private fun activeController(sessions: List<MediaController>): MediaController? =
    sessions.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
      ?: sessions.firstOrNull()
}
