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

package io.github.aaron_gh.sandfly.screenreader.pause

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.ViewConfiguration
import android.view.accessibility.AccessibilityNodeInfo
import androidx.annotation.RawRes
import androidx.annotation.StringRes
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.VolumeKeyCommands
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.VolumeKeyVolume
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.TraversalTreeCache
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyCombo
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyComboManager
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyComboModel
import io.github.aaron_gh.sandfly.screenreader.recognition.LiveRecognition
import io.github.aaron_gh.sandfly.utils.Performance
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_AUDIO_PLAYBACK_ACTIVE
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_MICROPHONE_ACTIVE
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem.FLAG_FORCE_FEEDBACK_EVEN_IF_PHONE_CALL_ACTIVE
import io.github.aaron_gh.sandfly.utils.output.SpeechController.QUEUE_MODE_INTERRUPT
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * Pauses Backtalk, like TalkBack's suspend before Android 8. While paused, explore by touch is off,
 * so the screen works as if no screen reader is on, and Backtalk drops accessibility events,
 * gestures and all its feedback. The service stays bound, so resuming is instant.
 *
 * Backtalk resumes from the ongoing notification, the pause keyboard shortcut, the volume key press
 * chosen in Volume key press to resume (three quick presses of volume down by default), or,
 * depending on a setting, when the screen turns on or the lock screen shows.
 *
 * The pause lives only in memory. If the service restarts while paused, Backtalk starts unpaused,
 * because a screen reader stuck paused after a crash would leave the user with no way back.
 *
 * Everything runs on the main thread.
 */
class PauseController(
  private val service: AccessibilityService,
  private val feedback: Pipeline.FeedbackReturner,
  private val keyComboManager: KeyComboManager,
  private val host: Host,
) {

  /** What the service does when Backtalk pauses or resumes. */
  interface Host {
    /** Stops reading, menus and queued feedback, before Backtalk says it is pausing. */
    fun stopForPause()

    /** Turns explore by touch and the parts that depend on it off, or back on. */
    fun onPausedChanged(paused: Boolean)

    /** Runs after Backtalk says it resumed, for feedback that is spoken after that. */
    fun onResumeAnnounced()
  }

  private val prefs = SharedPreferencesUtils.getSharedPreferences(service)
  private val notificationManager = service.getSystemService(NotificationManager::class.java)
  private val keyguardManager = service.getSystemService(KeyguardManager::class.java)
  // The same time between presses as Volume keys' double and triple presses.
  private val volumePresses =
    MultiPressDetector(ViewConfiguration.getDoubleTapTimeout().toLong())
  private val handler = Handler(Looper.getMainLooper())
  private val resumeAfterPresses = Runnable { resume() }
  // Android sends no repeats for a key-down that SandFly keeps, so the long press is timed.
  private val resumeAfterHold = Runnable {
    val key = heldResumeKey
    if (key != NO_KEY && resumeKey().let { it.isLongPress && it.matches(key) }) resume()
  }
  private val volume by lazy { VolumeKeyVolume(service) }

  // The volume key of a long-press resume that is held, whose key-down was kept from Android, or
  // NO_KEY.
  private var heldResumeKey = NO_KEY
  private var dialog: PauseDialog? = null
  private var receiverRegistered = false

  // A key-up goes where its key-down went, even when the pause changes in between. Keys held when
  // Backtalk paused get their key-ups sent to the key combo manager, which saw their key-downs.
  // Keys held when Backtalk resumed pass to the app, which saw theirs.
  private val heldKeys = mutableSetOf<Int>()
  private val keyUpsForKeyCombos = mutableSetOf<Int>()
  private val keyUpsToPass = mutableSetOf<Int>()
  private var keyUpToConsume = NO_KEY

  private val receiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
          ACTION_RESUME -> resume()
          Intent.ACTION_SCREEN_ON -> if (shouldResumeOnScreenOn()) resume()
        }
      }
    }

  init {
    // A notification left over from a service that ended while paused.
    pausedNow = false
    notificationManager?.cancel(R.id.notification_sandfly_paused)
  }

  /** Pauses, after asking first if the user has not turned the question off. */
  fun requestPause() {
    if (pausedNow) {
      return
    }
    val pauseDialog = dialog ?: PauseDialog(service) { pause() }.also { dialog = it }
    if (pauseDialog.shouldShowDialogPref) {
      pauseDialog.show(howToResume())
    } else {
      pause()
    }
  }

  /** Resumes when paused, otherwise asks to pause. For the keyboard shortcut. */
  fun toggle() {
    if (pausedNow) resume() else requestPause()
  }

  fun pause() {
    if (pausedNow || !SandFlyService.isServiceActive()) {
      return
    }
    LogUtils.i(TAG, "Pausing Backtalk")
    LiveRecognition.stop()
    host.stopForPause()
    // The focus highlight would stay on screen while nothing can move it.
    service
      .findFocus(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY)
      ?.performAction(AccessibilityNodeInfo.ACTION_CLEAR_ACCESSIBILITY_FOCUS)
    // Said before the pause, which drops all later feedback. Speech already handed to the speech
    // engine finishes.
    announce(R.raw.chime_down, R.string.sandfly_paused)
    pausedNow = true
    keyUpsForKeyCombos.clear()
    keyUpsForKeyCombos.addAll(heldKeys)
    keyUpsToPass.clear()
    volumePresses.reset()
    handler.removeCallbacks(resumeAfterPresses)
    handler.removeCallbacks(resumeAfterHold)
    heldResumeKey = NO_KEY
    host.onPausedChanged(true)
    registerReceiver()
    showNotification()
  }

  fun resume() {
    if (!pausedNow) {
      return
    }
    LogUtils.i(TAG, "Resuming Backtalk")
    pausedNow = false
    handler.removeCallbacks(resumeAfterPresses)
    handler.removeCallbacks(resumeAfterHold)
    volumePresses.reset()
    if (heldResumeKey != NO_KEY) {
      // Its key-down was kept from Android, so its key-up is too.
      keyUpToConsume = heldResumeKey
      heldResumeKey = NO_KEY
    }
    keyUpsForKeyCombos.clear()
    keyUpsToPass.clear()
    keyUpsToPass.addAll(heldKeys)
    keyUpsToPass.remove(keyUpToConsume)
    unregisterReceiver()
    notificationManager?.cancel(R.id.notification_sandfly_paused)
    // The screen changed without Backtalk seeing it.
    TraversalTreeCache.clear("resume")
    host.onPausedChanged(false)
    announce(R.raw.chime_up, R.string.sandfly_resumed)
    host.onResumeAnnounced()
  }

  /**
   * Touch lock took both volume keys to unlock touch, and takes their key-ups too: a held resume
   * key no longer resumes, and their key-ups are no longer waited for.
   */
  fun onVolumeKeysTaken() {
    forgetVolumeKeys()
    // Unlocking touch ends a series of presses too, as it does for Volume keys.
    handler.removeCallbacks(resumeAfterPresses)
    volumePresses.reset()
  }

  /**
   * The screen turned off, after which a key-up may not arrive: the volume keys held now are
   * forgotten, so that their key-ups aren't waited for.
   */
  fun onScreenOff() {
    forgetVolumeKeys()
  }

  /** Forgets the presses of the volume keys, whose key-ups won't come here. */
  private fun forgetVolumeKeys() {
    handler.removeCallbacks(resumeAfterHold)
    for (keyCode in listOf(KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN)) {
      heldKeys.remove(keyCode)
      keyUpsToPass.remove(keyCode)
      keyUpsForKeyCombos.remove(keyCode)
      if (heldResumeKey == keyCode) heldResumeKey = NO_KEY
      if (keyUpToConsume == keyCode) keyUpToConsume = NO_KEY
    }
  }

  /** Ends the pause without feedback when the service shuts down. */
  fun shutdown() {
    dialog?.dismissDialog()
    handler.removeCallbacks(resumeAfterPresses)
    handler.removeCallbacks(resumeAfterHold)
    heldResumeKey = NO_KEY
    pausedNow = false
    unregisterReceiver()
    notificationManager?.cancel(R.id.notification_sandfly_paused)
  }

  /**
   * Sees every key event before the rest of Backtalk. Returns true to consume the event, false to
   * pass it to the app, or null to let Backtalk handle it as usual.
   *
   * While paused, keys pass to the app, so volume keys still change the volume. The volume key
   * press chosen in Volume key press to resume, or the pause keyboard shortcut, resume Backtalk.
   */
  fun onKeyEvent(event: KeyEvent): Boolean? {
    // While paused, keys don't reach the key combo manager, which knows whether Insert is held.
    keyComboManager.trackSandFlyKey(event)
    val keyCode = event.keyCode
    when (event.action) {
      KeyEvent.ACTION_DOWN -> {
        if (event.repeatCount == 0) {
          heldKeys.add(keyCode)
        } else if (keyCode == keyUpToConsume) {
          return true
        } else if (keyCode in keyUpsToPass) {
          return false
        }
      }
      KeyEvent.ACTION_UP -> {
        heldKeys.remove(keyCode)
        if (keyCode == keyUpToConsume) {
          keyUpToConsume = NO_KEY
          return true
        }
        if (keyUpsToPass.remove(keyCode)) {
          return false
        }
        if (pausedNow && keyUpsForKeyCombos.remove(keyCode)) {
          return keyComboManager.onKeyEvent(event, null)
        }
      }
    }
    if (!pausedNow) {
      return null
    }
    // The setting is read only for volume keys.
    val resumeKey = if (ResumeKey.isVolumeKey(keyCode)) resumeKey() else ResumeKey.NONE
    if (resumeKey.isLongPress && resumeKey.matches(keyCode)) {
      return onLongPressResumeKey(event)
    }
    if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
      // Another press, of this key or another, ends the series.
      handler.removeCallbacks(resumeAfterPresses)
      if (!resumeKey.matches(keyCode)) {
        volumePresses.reset()
      } else if (volumePresses.onPress(event.eventTime, resumeKey.presses)) {
        // Resumes unless another press follows, as when pressing more times to change the volume.
        handler.postDelayed(resumeAfterPresses, volumePresses.maxGapMs)
        return false
      }
      if (isPauseKeyCombo(event)) {
        keyUpToConsume = keyCode
        resume()
        return true
      }
    }
    return false
  }

  /**
   * Handles the volume key whose long press resumes SandFly, while paused. Its key-down is kept
   * from Android, so holding it doesn't change the volume. Once held for the long press, SandFly
   * resumes at once, and the rest of the press is kept from apps. A shorter press changes the
   * volume when it is released, as Android does for a press.
   */
  private fun onLongPressResumeKey(event: KeyEvent): Boolean {
    val keyCode = event.keyCode
    volumePresses.reset()
    handler.removeCallbacks(resumeAfterPresses)
    when (event.action) {
      KeyEvent.ACTION_DOWN -> {
        if (event.repeatCount == 0) {
          heldResumeKey = keyCode
          handler.removeCallbacks(resumeAfterHold)
          // Counted from when the key-down is handled, so a busy main thread delays the resume
          // rather than resuming on a short press whose key-up hasn't been handled yet.
          handler.postDelayed(resumeAfterHold, longPressMs())
          return true
        }
        if (heldResumeKey != keyCode) {
          // Held since before the pause: its key-down went to Android.
          return false
        }
        // For a device that does send repeats; the timer resumes otherwise.
        if (event.eventTime - event.downTime >= longPressMs()) {
          resume()
        }
        return true
      }
      KeyEvent.ACTION_UP -> {
        if (heldResumeKey != keyCode) {
          return false
        }
        handler.removeCallbacks(resumeAfterHold)
        heldResumeKey = NO_KEY
        if (event.isCanceled) {
          return true
        }
        if (event.eventTime - event.downTime >= longPressMs()) {
          resume()
        } else {
          volume.adjust(
            keyCode,
            /* repeated= */ false,
            AudioManager.USE_DEFAULT_STREAM_TYPE,
            /* showUi= */ true,
          )
        }
        return true
      }
    }
    return false
  }

  /** Whether the key-down is the pause keyboard shortcut, matched the way the key combo manager does. */
  private fun isPauseKeyCombo(event: KeyEvent): Boolean {
    val model = keyComboManager.keyComboModel ?: return false
    val target = pauseKeyCombo() ?: return false
    val triggerModifier = model.triggerModifier
    val hasTriggerModifier = triggerModifier != KeyComboModel.NO_MODIFIER
    val modifiers = keyComboManager.modifiersOf(event)
    val pressedTriggerModifier =
      hasTriggerModifier && (modifiers and triggerModifier) == triggerModifier
    if (hasTriggerModifier && !pressedTriggerModifier) {
      return false
    }
    val combo =
      KeyCombo(
        modifiers and triggerModifier.inv(),
        KeyComboManager.getConvertedKeyCode(event),
        pressedTriggerModifier,
      )
    return combo.matchWith(triggerModifier, target) == KeyCombo.EXACT_MATCH
  }

  /** The key combo assigned to pausing, or null when none is. */
  private fun pauseKeyCombo(): KeyCombo? {
    val model = keyComboManager.keyComboModel ?: return null
    val combo =
      model.getKeyComboForKey(service.getString(R.string.keycombo_shortcut_global_pause_sandfly))
    return combo.takeIf {
      it.keyComboCode != KeyComboModel.KEY_COMBO_CODE_UNASSIGNED.toLong()
    }
  }

  private fun resumeMode(): String =
    SharedPreferencesUtils.getStringPref(
      prefs,
      service.resources,
      R.string.pref_resume_backtalk_key,
      R.string.pref_resume_backtalk_default,
    ) ?: service.getString(R.string.resume_screen_keyguard)

  private fun resumeKey(): ResumeKey =
    ResumeKey.from(prefs.getString(service.getString(R.string.pref_resume_volume_key_key), null))

  /** How long a volume key is held for a long press, as set in Volume keys. */
  private fun longPressMs(): Long =
    VolumeKeyCommands.longPressDuration(
      prefs.getString(service.getString(R.string.pref_volume_key_long_press_duration_key), null),
      ViewConfiguration.getLongPressTimeout().toLong(),
    )

  private fun shouldResumeOnScreenOn(): Boolean =
    when (resumeMode()) {
      service.getString(R.string.resume_screen_on) -> true
      service.getString(R.string.resume_screen_manual) -> false
      else -> keyguardManager?.isKeyguardLocked == true
    }

  private fun howToResume(): String {
    val mode = resumeMode()
    val screenOn = mode == service.getString(R.string.resume_screen_on)
    val manual = mode == service.getString(R.string.resume_screen_manual)
    val message =
      when (val key = resumeKey()) {
        ResumeKey.VOLUME_DOWN_TRIPLE ->
          service.getString(
            when {
              screenOn -> R.string.message_resume_screen_on
              manual -> R.string.message_resume_manual
              else -> R.string.message_resume_keyguard
            }
          )
        ResumeKey.NONE ->
          service.getString(
            when {
              screenOn -> R.string.message_resume_screen_on_no_key
              manual -> R.string.message_resume_manual_no_key
              else -> R.string.message_resume_keyguard_no_key
            }
          )
        else ->
          service.getString(
            when {
              screenOn -> R.string.message_resume_screen_on_key
              manual -> R.string.message_resume_manual_key
              else -> R.string.message_resume_keyguard_key
            },
            service.getString(pressText(key)),
          )
      }
    val keyCombo = pauseKeyCombo() ?: return message
    return message +
      " " +
      service.getString(
        R.string.message_resume_key_combo,
        keyComboManager.getKeyComboStringRepresentation(keyCombo),
      )
  }

  @StringRes
  private fun pressText(key: ResumeKey): Int =
    when (key) {
      ResumeKey.VOLUME_DOWN_DOUBLE -> R.string.resume_press_volume_down_double
      ResumeKey.VOLUME_DOWN_LONG -> R.string.resume_press_volume_down_long
      ResumeKey.VOLUME_UP_TRIPLE -> R.string.resume_press_volume_up_triple
      ResumeKey.VOLUME_UP_DOUBLE -> R.string.resume_press_volume_up_double
      ResumeKey.VOLUME_UP_LONG -> R.string.resume_press_volume_up_long
      else -> R.string.resume_press_volume_down_triple
    }

  private fun announce(@RawRes sound: Int, @StringRes text: Int) {
    val options =
      SpeakOptions.create()
        .setQueueMode(QUEUE_MODE_INTERRUPT)
        .setFlags(
          FLAG_FORCE_FEEDBACK_EVEN_IF_AUDIO_PLAYBACK_ACTIVE or
            FLAG_FORCE_FEEDBACK_EVEN_IF_MICROPHONE_ACTIVE or
            FLAG_FORCE_FEEDBACK_EVEN_IF_PHONE_CALL_ACTIVE
        )
    feedback.returnFeedback(
      Performance.EVENT_ID_UNTRACKED,
      Feedback.sound(sound).speech(service.getString(text), options),
    )
  }

  private fun registerReceiver() {
    if (receiverRegistered) {
      return
    }
    val filter =
      IntentFilter().apply {
        addAction(ACTION_RESUME)
        addAction(Intent.ACTION_SCREEN_ON)
      }
    // System broadcasts still arrive at a receiver that is not exported.
    ContextCompat.registerReceiver(service, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    receiverRegistered = true
  }

  private fun unregisterReceiver() {
    if (!receiverRegistered) {
      return
    }
    try {
      service.unregisterReceiver(receiver)
    } catch (e: IllegalArgumentException) {
      LogUtils.w(TAG, "Pause receiver was not registered: %s", e)
    }
    receiverRegistered = false
  }

  private fun showNotification() {
    val intent = Intent(ACTION_RESUME).setPackage(service.packageName)
    val pendingIntent =
      PendingIntent.getBroadcast(
        service,
        /* requestCode= */ 0,
        intent,
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )
    // A channel of its own, of low importance, puts it in the Silent section, apart from Backtalk's
    // other notifications. Android groups notifications from one app in a section, and a tap on
    // this one in a collapsed group does nothing, while paused Backtalk can't help find the group.
    notificationManager?.createNotificationChannel(
      NotificationChannel(
        NOTIFICATION_CHANNEL,
        service.getString(R.string.notification_channel_sandfly_paused),
        NotificationManager.IMPORTANCE_LOW,
      )
    )
    val notification =
      NotificationCompat.Builder(service, NOTIFICATION_CHANNEL)
        .setSmallIcon(R.drawable.quantum_gm_ic_accessibility_new_vd_theme_24)
        .setContentTitle(service.getString(R.string.notification_title_sandfly_paused))
        .setContentText(service.getString(R.string.notification_message_sandfly_paused))
        .setContentIntent(pendingIntent)
        .setOngoing(true)
        .setSilent(true)
        .setShowWhen(false)
        .setCategory(NotificationCompat.CATEGORY_STATUS)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .build()
    try {
      notificationManager?.notify(R.id.notification_sandfly_paused, notification)
    } catch (e: SecurityException) {
      // Without permission to post notifications, the other ways to resume still work.
      LogUtils.w(TAG, "Cannot show the paused notification: %s", e)
    }
  }

  companion object {
    private const val TAG = "PauseController"
    private const val ACTION_RESUME = "com.google.android.accessibility.talkback.RESUME_BACKTALK"
    private const val NOTIFICATION_CHANNEL = "backtalk_paused"

    /** Marks no key. Not KEYCODE_UNKNOWN, which keys that send only a scan code have. */
    private const val NO_KEY = -1

    @Volatile private var pausedNow = false

    /** Whether Backtalk is paused. Backtalk drops events, gestures and feedback while it is. */
    @JvmStatic fun isPaused(): Boolean = pausedNow
  }
}
