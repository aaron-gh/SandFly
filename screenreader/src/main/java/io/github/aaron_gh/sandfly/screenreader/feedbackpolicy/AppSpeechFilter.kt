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

package io.github.aaron_gh.sandfly.screenreader.feedbackpolicy

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.media.AudioRecordingConfiguration
import android.os.SystemClock
import android.view.accessibility.AccessibilityWindowInfo
import androidx.annotation.MainThread
import androidx.annotation.VisibleForTesting
import androidx.core.content.edit
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.VolumeKeyPresses
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.record.FocusActionInfo
import io.github.aaron_gh.sandfly.utils.AudioModes
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils
import io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils
import io.github.aaron_gh.sandfly.utils.KeyboardUtils
import io.github.aaron_gh.sandfly.utils.RootRetryTimes
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.ValueSteps
import io.github.aaron_gh.sandfly.utils.monitor.MediaRecorderMonitor
import io.github.aaron_gh.sandfly.utils.monitor.OwnPlayback
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * Leaves unsaid what apps and keyboards that speak by themselves cause SandFly to say:
 * - Speak only focus moved by the user: in all apps or in the chosen apps, focus that the app moved,
 *   announcements, live regions and window titles are not spoken. Focus that the user moved by
 *   touch, gestures, keys, a braille display or commands is.
 * - Speak only focus moved by the user while an assistant or call plays audio: the same in all
 *   apps, while another app plays audio with the assistant or voice communication usage, or while
 *   an assistant's window is shown, such as Gemini over an app or the lock screen while it
 *   records. The default assistant app's own window counts over the lock screen, and unlocked
 *   while it is the active window and an app records. The screen-on and unlock readouts are left
 *   out then too.
 * - Keyboards with their own speech: while one of them is shown, its keys, typed and deleted text
 *   and cursor movement are not spoken.
 *
 * Only speech is left out: focus moves, and sounds and vibrations play, as before. The settings are
 * read by [load]; while they are at their defaults nothing is watched and [isActive] is false.
 *
 * Whatever the settings, the announcements, live regions, window changes, toasts and
 * notifications of [IGNORED_PACKAGES] are never spoken; see [alwaysMutes] and [isIgnoredPackage].
 */
object AppSpeechFilter {
  private const val TAG = "AppSpeechFilter"

  /** Values of Speak only focus moved by the user. */
  const val MODE_OFF = "off"
  const val MODE_ALL_APPS = "all"
  const val MODE_CHOSEN_APPS = "chosen"

  @JvmField val MODES: List<String> = listOf(MODE_OFF, MODE_ALL_APPS, MODE_CHOSEN_APPS)

  /**
   * Packages whose app speech is never spoken. com.oplus.viewtalk, an accessibility service on
   * realme and OPPO phones, announces image descriptions such as "Image may contain…" (#586).
   */
  @VisibleForTesting @JvmField val IGNORED_PACKAGES: Set<String> = setOf("com.oplus.viewtalk")

  /** What caused speech, as far as the filter tells sources apart. */
  enum class Source {
    /** Focus the user moved: touch exploration, gestures, keys, braille display, commands. */
    USER_FOCUS,
    /** Focus an app moved, or that SandFly moved after a window or input focus change. */
    APP_FOCUS,
    /** An announcement, a live region change, a window title or a window change. */
    APP_SPEECH,
    /** Typed and deleted text and cursor movement in an edit field. */
    TEXT_EDIT,
  }

  /** What the filter applies now. */
  data class State(
    val mode: String = MODE_OFF,
    val apps: Set<String> = emptySet(),
    val assistantPlaying: Boolean = false,
    /**
     * Whether an assistant's window is shown, a voice interaction window such as Gemini's over an
     * app or the lock screen, or a window of the assistant app over the lock screen or, active,
     * while an app records. The assistant plays no audio while it records.
     */
    val assistantShown: Boolean = false,
    /** The package of the keyboard with its own speech that is shown, or null. */
    val keyboardPackage: String? = null,
    /** SandFly's own package, whose screens and overlays are always spoken. */
    val ownPackage: String? = null,
  ) {
    /** Whether anything can be left unsaid. */
    val active: Boolean
      get() =
        mode == MODE_ALL_APPS ||
          (mode == MODE_CHOSEN_APPS && apps.isNotEmpty()) ||
          assistantPlaying ||
          assistantShown ||
          keyboardPackage != null
  }

  @Volatile private var state = State()
  @Volatile private var active = false
  // Normalized input method IDs of the keyboards with their own speech.
  @Volatile private var keyboards: Set<String> = emptySet()
  private var assistantAudio: AssistantAudio? = null
  private var recordingWatch: RecordingWatch? = null
  // Whether an app records from the microphone, while assistant windows are watched. Main thread
  // only.
  private var recording = false
  // Whether assistant windows are watched, as Speak only focus moved by the user while an
  // assistant or call plays audio is on.
  @Volatile private var watchesAssistant = false
  // Voice interaction windows and app windows on screen by ID, and whether each is an assistant's:
  // for a voice interaction window, not System UI's or SandFly's own; for an app window, the
  // default assistant app's. Main thread only.
  private val assistantWindows = HashMap<Int, Boolean>()
  // When the root of each window whose root couldn't be fetched is asked for again, so that the
  // windows changes of a slow app launch don't each wait for the app. Main thread only.
  private val rootRetryTimes = RootRetryTimes()

  /** Whether any speech can be left unsaid now; false while the settings are at their defaults. */
  @JvmStatic fun isActive(): Boolean = active

  /** Whether speech from [source] of an item or event of [packageName] is left unsaid now. */
  @JvmStatic
  fun mutes(source: Source, packageName: CharSequence?): Boolean =
    active && mutes(state, source, packageName)

  /**
   * Whether speech from [source] of [packageName] is left unsaid whatever the settings: the
   * announcements, live regions and window changes of [IGNORED_PACKAGES]. Focus in them is spoken.
   */
  @JvmStatic
  fun alwaysMutes(source: Source, packageName: CharSequence?): Boolean =
    source == Source.APP_SPEECH && isIgnoredPackage(packageName)

  /**
   * Whether [packageName] is one of [IGNORED_PACKAGES], whose announcements, live regions, window
   * changes, toasts and notifications are never spoken.
   */
  @JvmStatic
  fun isIgnoredPackage(packageName: CharSequence?): Boolean =
    packageName != null && packageName.toString() in IGNORED_PACKAGES

  /** Whether speech from [source] of [packageName] is left unsaid in [state]. */
  @JvmStatic
  @VisibleForTesting
  fun mutes(state: State, source: Source, packageName: CharSequence?): Boolean {
    val pkg = packageName?.toString()
    if (state.keyboardPackage != null) {
      if (source == Source.TEXT_EDIT) return true
      if ((source == Source.USER_FOCUS || source == Source.APP_FOCUS) && pkg == state.keyboardPackage) {
        return true
      }
    }
    if (source != Source.APP_FOCUS && source != Source.APP_SPEECH) return false
    if (pkg != null && pkg == state.ownPackage) return false
    if (state.assistantPlaying || state.assistantShown) return true
    return when (state.mode) {
      MODE_ALL_APPS -> true
      MODE_CHOSEN_APPS -> pkg != null && pkg in state.apps
      else -> false
    }
  }

  /**
   * Whether focus set by an action of [sourceAction], one of [FocusActionInfo]'s source actions,
   * was moved by the user, including a macro's steps. Focus SandFly moves after a window change, a
   * scroll or input focus is counted as moved by the app, as the app may have caused it.
   */
  @JvmStatic
  fun isMovedByUser(sourceAction: Int): Boolean =
    sourceAction == FocusActionInfo.TOUCH_EXPLORATION ||
      sourceAction == FocusActionInfo.LOGICAL_NAVIGATION ||
      sourceAction == FocusActionInfo.KEYBOARD_SHORTCUT_REFOCUS ||
      sourceAction == FocusActionInfo.COMMAND

  /**
   * Whether the screen-on and unlock readouts are left out now: an assistant's window is shown or
   * another app plays assistant or call audio, while Speak only focus moved by the user while an
   * assistant or call plays audio is on.
   */
  @JvmStatic
  fun leavesOutReadouts(): Boolean {
    val now = state
    return now.assistantPlaying || now.assistantShown
  }

  /**
   * Whether a window of [type], an [AccessibilityWindowInfo] type, may be an assistant's. Android
   * gives voice interaction windows, such as the one Gemini shows over apps and the lock screen, no
   * accessibility window type. App overlays are system windows.
   */
  @VisibleForTesting
  @JvmStatic
  fun isVoiceInteractionType(type: Int): Boolean =
    type == AccessibilityWindowInfoUtils.WINDOW_TYPE_NONE

  /**
   * Whether a voice interaction window with [packageName] at its root counts as an assistant's: not
   * System UI's or SandFly's own. A window without content yet, such as a voice interaction
   * starting window, counts.
   */
  @VisibleForTesting
  @JvmStatic
  fun isAssistantWindowPackage(packageName: CharSequence?, ownPackage: String?): Boolean {
    val pkg = packageName?.toString() ?: return true
    return pkg != "com.android.systemui" && pkg != ownPackage
  }

  /**
   * Whether an app window with [packageName] at its root, shown over the lock screen, counts as an
   * assistant's: the app is one of [assistantPackages], the apps that handle the assist and voice
   * command intents, such as Gemini, whose window on Pixel phones is an activity, not a voice
   * interaction window.
   */
  @VisibleForTesting
  @JvmStatic
  fun isAssistantAppWindow(
    packageName: CharSequence?,
    assistantPackages: Set<String>,
    ownPackage: String?,
  ): Boolean {
    val pkg = packageName?.toString() ?: return false
    return pkg in assistantPackages && isAssistantWindowPackage(pkg, ownPackage)
  }

  /** The packages of the default handlers of the assist and voice command intents. */
  @VisibleForTesting
  @JvmStatic
  fun assistantPackages(context: Context): Set<String> {
    val packageManager = context.packageManager
    val packages = HashSet<String>()
    for (action in arrayOf(Intent.ACTION_ASSIST, Intent.ACTION_VOICE_COMMAND)) {
      val pkg =
        try {
          packageManager
            .resolveActivity(Intent(action), PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo
            ?.packageName
        } catch (e: RuntimeException) {
          null
        }
      // "android" is the chooser, shown when no app is the default.
      if (pkg != null && pkg != "android") packages += pkg
    }
    return packages
  }

  /**
   * Whether a window of the assistant app counts as an assistant window: over the lock screen
   * ([locked]) always, as the user didn't open the app there; unlocked only while it is the
   * [active] window and an app is [recording], so that the app opened by the user is spoken.
   * Android doesn't tell other apps which app records.
   */
  @VisibleForTesting
  @JvmStatic
  fun assistantAppWindowCounts(locked: Boolean, active: Boolean, recording: Boolean): Boolean =
    locked || (active && recording)

  private fun isKeyguardLocked(context: Context): Boolean =
    context.getSystemService(KeyguardManager::class.java)?.isKeyguardLocked == true

  /**
   * Notes whether an assistant's window is shown, after the windows changed. Returns true when one
   * has just been shown, as speech playing then would be recorded with what the user says.
   */
  @JvmStatic
  @MainThread
  fun onWindowsChanged(service: AccessibilityService): Boolean {
    if (!watchesAssistant) return false
    var shownId = -1
    val seen = HashSet<Int>()
    // Read once, and only when an app window is listed.
    var locked: Boolean? = null
    for (window in AccessibilityServiceCompatUtils.getWindows(service)) {
      val voiceInteraction = isVoiceInteractionType(window.type)
      if (!voiceInteraction && window.type != AccessibilityWindowInfo.TYPE_APPLICATION) continue
      val id = window.id
      seen += id
      val counts =
        if (voiceInteraction) {
          assistantWindows[id]
            ?: run {
              val pkg = rootPackage(window)
              val result = isAssistantWindowPackage(pkg, service.packageName)
              LogUtils.i(TAG, "Voice interaction window %d of %s: assistant %b", id, pkg, result)
              // A window without content yet is asked again at the next change.
              if (pkg != null) assistantWindows[id] = result
              result
            }
        } else {
          val active = window.isActive
          // The keyguard is read only when it decides.
          val isLocked =
            !(active && recording) && (locked ?: isKeyguardLocked(service).also { locked = it })
          // Otherwise it is the app opened by the user, whatever its package, and isn't looked up.
          if (!assistantAppWindowCounts(isLocked, active, recording)) continue
          assistantWindows[id]
            ?: run {
              val pkg = rootPackage(window)
              val result =
                isAssistantAppWindow(pkg, assistantPackages(service), service.packageName)
              LogUtils.i(TAG, "App window %d of %s: assistant app %b", id, pkg, result)
              // A window without content yet is asked again at the next change.
              if (pkg != null) assistantWindows[id] = result
              result
            }
        }
      if (counts && shownId == -1) shownId = id
    }
    assistantWindows.keys.retainAll(seen)
    rootRetryTimes.retainShown { it in seen }
    val shown = shownId != -1
    if (shown == state.assistantShown) return false
    if (shown) {
      LogUtils.i(TAG, "Assistant window %d shown, an app records: %b", shownId, recording)
    } else {
      LogUtils.i(TAG, "Assistant window closed")
    }
    update { it.copy(assistantShown = shown) }
    return shown
  }

  /**
   * The package of [window]'s root, or null when it can't be fetched or failed to be fetched too
   * recently. Null is taken as a window without content either way, so the wait between tries
   * doesn't change whether a window counts.
   */
  private fun rootPackage(window: AccessibilityWindowInfo): CharSequence? {
    val id = window.id
    val askedAt = SystemClock.uptimeMillis()
    if (rootRetryTimes.isWaiting(id, askedAt)) return null
    val pkg = AccessibilityWindowInfoUtils.getRootWithoutPrefetch(window)?.packageName
    if (pkg == null) {
      rootRetryTimes.onFailed(id, askedAt, SystemClock.uptimeMillis())
    } else {
      rootRetryTimes.onFetched(id)
    }
    return pkg
  }

  /** The windows on screen by ID and type, for the log. */
  private fun describeWindows(service: AccessibilityService): String =
    AccessibilityServiceCompatUtils.getWindows(service).joinToString { "${it.id}:${it.type}" }

  /** The choice after [mode] in [MODES], or before it, as [ValueSteps] goes. */
  @JvmStatic
  fun step(mode: String, next: Boolean): String =
    MODES[ValueSteps.step(MODES.indexOf(mode).coerceAtLeast(0), MODES.size, next)]

  /**
   * The choice the command turns [mode] into: Off from either other choice, and from Off In chosen
   * apps when there are chosen apps, otherwise In all apps.
   */
  @JvmStatic
  fun toggle(mode: String, hasApps: Boolean): String =
    when {
      mode != MODE_OFF -> MODE_OFF
      hasApps -> MODE_CHOSEN_APPS
      else -> MODE_ALL_APPS
    }

  /** The value of Speak only focus moved by the user, one of [MODES]. */
  @JvmStatic
  fun mode(context: Context, prefs: SharedPreferences): String {
    val value =
      SharedPreferencesUtils.getStringPref(
        prefs,
        context.resources,
        R.string.pref_speak_user_focus_key,
        R.string.pref_speak_user_focus_default,
      )
    return if (value in MODES) value else MODE_OFF
  }

  @JvmStatic
  fun setMode(context: Context, prefs: SharedPreferences, mode: String) {
    prefs.edit { putString(context.getString(R.string.pref_speak_user_focus_key), mode) }
  }

  /** The name of [mode] as the setting lists it. */
  @JvmStatic
  fun modeName(context: Context, mode: String): String =
    context.resources.getStringArray(R.array.pref_speak_user_focus_entries)[
        MODES.indexOf(mode).coerceAtLeast(0)]

  /** The chosen apps' package names. */
  @JvmStatic
  fun apps(context: Context, prefs: SharedPreferences): Set<String> =
    prefs.getStringSet(context.getString(R.string.pref_speak_user_focus_apps_key), null).orEmpty()

  @JvmStatic
  fun setApps(context: Context, prefs: SharedPreferences, apps: Set<String>) {
    prefs.edit { putStringSet(context.getString(R.string.pref_speak_user_focus_apps_key), apps) }
  }

  /** The input method IDs of the keyboards with their own speech. */
  @JvmStatic
  fun keyboards(context: Context, prefs: SharedPreferences): Set<String> =
    prefs.getStringSet(context.getString(R.string.pref_keyboards_with_own_speech_key), null).orEmpty()

  @JvmStatic
  fun setKeyboards(context: Context, prefs: SharedPreferences, keyboards: Set<String>) {
    prefs.edit { putStringSet(context.getString(R.string.pref_keyboards_with_own_speech_key), keyboards) }
  }

  /** [id] as [android.view.inputmethod.InputMethodInfo.getId] gives it, or itself. */
  @VisibleForTesting
  @JvmStatic
  fun normalizeInputMethod(id: String): String =
    ComponentName.unflattenFromString(id)?.flattenToShortString() ?: id

  /**
   * The package of [inputMethod], the keyboard shown, if it is one of [keyboards], which are
   * normalized input method IDs; otherwise null.
   */
  @VisibleForTesting
  @JvmStatic
  fun keyboardPackageOf(inputMethod: String?, keyboards: Set<String>): String? {
    if (inputMethod.isNullOrEmpty()) return null
    val id = normalizeInputMethod(inputMethod)
    if (id !in keyboards) return null
    return ComponentName.unflattenFromString(id)?.packageName ?: id.substringBefore('/')
  }

  /**
   * Whether another app plays assistant or call audio, from the [usages] of the audio playing,
   * SandFly's own speech usage [ownUsage] and the audio [mode]. SandFly's speech never has the
   * assistant usage. When it has the voice communication usage, its players can't be told apart
   * from an app's, and the audio mode of an app call counts instead.
   */
  @VisibleForTesting
  @JvmStatic
  fun othersPlayAssistantOrCall(usages: Collection<Int>, ownUsage: Int, mode: Int): Boolean =
    (AudioAttributes.USAGE_ASSISTANT in usages && ownUsage != AudioAttributes.USAGE_ASSISTANT) ||
      VolumeKeyPresses.isAppCall(usages.toList(), ownUsage, mode)

  /** Reads the settings and starts or stops watching what they need. */
  @JvmStatic
  @MainThread
  fun load(service: AccessibilityService, prefs: SharedPreferences) {
    val mode = mode(service, prefs)
    val apps = apps(service, prefs)
    val watchAudio =
      SharedPreferencesUtils.getBooleanPref(
        prefs,
        service.resources,
        R.string.pref_speak_user_focus_assistant_audio_key,
        R.bool.pref_speak_user_focus_assistant_audio_default,
      )
    val newKeyboards = keyboards(service, prefs).map(::normalizeInputMethod).toSet()
    val keyboardsChanged = newKeyboards != keyboards
    keyboards = newKeyboards
    var keyboardPackage = state.keyboardPackage
    if (newKeyboards.isEmpty()) {
      keyboardPackage = null
    } else if (keyboardsChanged) {
      keyboardPackage = keyboardPackageOf(shownInputMethod(service), newKeyboards)
    }
    if (watchAudio && assistantAudio == null) {
      val appContext = service.applicationContext
      assistantAudio =
        AssistantAudio(
          service.getSystemService(AudioManager::class.java),
          ownUsage = { FailoverTextToSpeech.speechUsage(appContext) },
        ) { playing ->
          if (playing && !state.assistantPlaying) {
            // Shows which window an assistant that isn't recognized by its window uses.
            LogUtils.i(TAG, "Assistant or call audio started, windows %s", describeWindows(service))
          }
          update { it.copy(assistantPlaying = playing) }
        }
    } else if (!watchAudio) {
      assistantAudio?.stop()
      assistantAudio = null
    }
    if (watchAudio && recordingWatch == null) {
      recordingWatch =
        RecordingWatch(service.getSystemService(AudioManager::class.java)) { records ->
          if (records == recording) return@RecordingWatch
          recording = records
          // The assistant app's active window counts while an app records.
          if (onWindowsChanged(service)) {
            (service as? SandFlyService)?.interruptAllFeedback(/* stopTtsSpeechCompletely= */ false)
          }
        }
    } else if (!watchAudio) {
      recordingWatch?.stop()
      recordingWatch = null
      recording = false
    }
    val wasWatchingAssistant = watchesAssistant
    watchesAssistant = watchAudio
    if (!watchAudio) {
      assistantWindows.clear()
      rootRetryTimes.clear()
    }
    update {
      it.copy(
        mode = mode,
        apps = apps,
        assistantPlaying = watchAudio && it.assistantPlaying,
        assistantShown = watchAudio && it.assistantShown,
        keyboardPackage = keyboardPackage,
        ownPackage = service.packageName,
      )
    }
    // Started after the state is set, as it reports what plays now at once.
    assistantAudio?.start()
    recordingWatch?.start()
    if (watchAudio && !wasWatchingAssistant) {
      onWindowsChanged(service)
    }
  }

  /** Stops watching, as SandFly stops. */
  @JvmStatic
  @MainThread
  fun stop() {
    assistantAudio?.stop()
    assistantAudio = null
    recordingWatch?.stop()
    recordingWatch = null
    recording = false
    keyboards = emptySet()
    watchesAssistant = false
    assistantWindows.clear()
    rootRetryTimes.clear()
    update { State() }
  }

  /** Whether the keyboard shown is needed. */
  @JvmStatic fun watchesKeyboards(): Boolean = keyboards.isNotEmpty()

  /**
   * Notes the keyboard shown, by its input method ID, such as "com.example/.Keyboard", or null when
   * none is.
   */
  @JvmStatic
  @MainThread
  fun onKeyboardShown(inputMethod: String?) {
    val keyboardPackage = keyboardPackageOf(inputMethod, keyboards)
    if (keyboardPackage != state.keyboardPackage) {
      update { it.copy(keyboardPackage = keyboardPackage) }
    }
  }

  private fun shownInputMethod(service: AccessibilityService): String? =
    if (AccessibilityServiceCompatUtils.isInputWindowOnScreen(service)) {
      KeyboardUtils.getCurrentInputMethod(service)
    } else {
      null
    }

  private inline fun update(change: (State) -> State) {
    val updated = change(state)
    if (updated == state) return
    LogUtils.d(TAG, "State: %s", updated)
    state = updated
    active = updated.active
  }

  /**
   * Watches the audio that apps play with an [AudioManager.AudioPlaybackCallback], while
   * registered, and tells [onChange] whether another app plays assistant or call audio.
   */
  private class AssistantAudio(
    private val audioManager: AudioManager?,
    private val ownUsage: () -> Int,
    private val onChange: (Boolean) -> Unit,
  ) {
    private var registered = false
    private val callback =
      object : AudioManager.AudioPlaybackCallback() {
        override fun onPlaybackConfigChanged(configs: MutableList<AudioPlaybackConfiguration>) {
          if (registered) update(configs)
        }
      }

    /** Checks again once SandFly's own playback of a usage no longer counts. */
    private val ownPlaybackEnded = Runnable {
      if (registered) audioManager?.let { update(it.activePlaybackConfigurations) }
    }

    fun start() {
      val manager = audioManager ?: return
      if (registered) return
      registered = true
      // The callback runs on the main thread.
      manager.registerAudioPlaybackCallback(callback, null)
      OwnPlayback.addListener(ownPlaybackEnded)
      update(manager.activePlaybackConfigurations)
    }

    fun stop() {
      if (!registered) return
      registered = false
      OwnPlayback.removeListener(ownPlaybackEnded)
      audioManager?.unregisterAudioPlaybackCallback(callback)
    }

    private fun update(configs: List<AudioPlaybackConfiguration>) {
      val manager = audioManager ?: return
      val usages = OwnPlayback.otherUsages(configs)
      onChange(othersPlayAssistantOrCall(usages, ownUsage(), AudioModes.current(manager)))
    }
  }

  /**
   * Watches whether apps record from the microphone with an [AudioManager.AudioRecordingCallback],
   * while registered, and tells [onChange], on the main thread. SandFly's own recordings count too,
   * as Android doesn't say which app records.
   */
  private class RecordingWatch(
    private val audioManager: AudioManager?,
    private val onChange: (Boolean) -> Unit,
  ) {
    private var registered = false
    private val callback =
      object : AudioManager.AudioRecordingCallback() {
        override fun onRecordingConfigChanged(configs: MutableList<AudioRecordingConfiguration>?) {
          if (registered) onChange(MediaRecorderMonitor.recordsMicrophone(configs))
        }
      }

    fun start() {
      val manager = audioManager ?: return
      if (registered) return
      registered = true
      // The callback runs on the main thread.
      manager.registerAudioRecordingCallback(callback, null)
      onChange(MediaRecorderMonitor.recordsMicrophone(manager.activeRecordingConfigurations))
    }

    fun stop() {
      if (!registered) return
      registered = false
      audioManager?.unregisterAudioRecordingCallback(callback)
    }
  }
}
