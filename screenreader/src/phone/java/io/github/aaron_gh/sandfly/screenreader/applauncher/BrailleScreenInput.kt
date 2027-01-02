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
package io.github.aaron_gh.sandfly.screenreader.applauncher

import android.accessibilityservice.AccessibilityService
import android.os.PowerManager
import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.ComponentCallbacks
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Size
import android.view.inputmethod.EditorInfo
import android.view.accessibility.AccessibilityWindowInfo
import androidx.core.content.ContextCompat
import io.github.aaron_gh.sandfly.braille.common.BrailleImeAction
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences
import io.github.aaron_gh.sandfly.braille.common.BrailleUtils
import io.github.aaron_gh.sandfly.braille.common.DisplayKeyOverrides
import io.github.aaron_gh.sandfly.braille.common.TouchDots
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages.Code
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleTranslateUtils
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleCharacter
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleWord
import io.github.aaron_gh.sandfly.braille.translate.BrailleTranslator
import io.github.aaron_gh.sandfly.brailleime.BrailleIme
import io.github.aaron_gh.sandfly.brailleime.BrailleImeGestureAction
import io.github.aaron_gh.sandfly.brailleime.BrailleImeGestureController
import io.github.aaron_gh.sandfly.brailleime.BrailleImeTypingSounds
import io.github.aaron_gh.sandfly.brailleime.BrailleInputOptions
import io.github.aaron_gh.sandfly.brailleime.HeldOrientationTracker
import io.github.aaron_gh.sandfly.brailleime.LayoutOrientator
import io.github.aaron_gh.sandfly.brailleime.OrientationMonitor
import io.github.aaron_gh.sandfly.brailleime.Utils
import io.github.aaron_gh.sandfly.brailleime.input.BrailleInputView
import io.github.aaron_gh.sandfly.brailleime.input.DotHoldSwipe
import io.github.aaron_gh.sandfly.brailleime.input.DotStartSwipe
import io.github.aaron_gh.sandfly.brailleime.input.DotsOrientation
import io.github.aaron_gh.sandfly.brailleime.input.Gesture
import io.github.aaron_gh.sandfly.brailleime.input.Swipe
import io.github.aaron_gh.sandfly.screenreader.ActorState
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.actor.voicecommands.TypedCommandHistory
import io.github.aaron_gh.sandfly.screenreader.actor.voicecommands.TypedCommandRecall
import io.github.aaron_gh.sandfly.screenreader.backup.SettingsProfiles
import io.github.aaron_gh.sandfly.screenreader.braillecommands.BrailleCommands
import io.github.aaron_gh.sandfly.screenreader.commands.CommandAssignments
import io.github.aaron_gh.sandfly.screenreader.gesture.AppGestures
import io.github.aaron_gh.sandfly.screenreader.handwriting.HandwritingOverlay
import io.github.aaron_gh.sandfly.utils.FeatureSupport
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.input.AccessibilityTextInput
import io.github.aaron_gh.sandfly.utils.input.SoftKeyboardHiding
import io.github.aaron_gh.sandfly.utils.output.SpeechController
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * Braille typed on the whole screen, as on the braille keyboard, in one of these modes:
 * - Braille commands: each cell runs the command that Braille commands gives it.
 * - App search: the cells are read as uncontracted braille of the braille keyboard's current
 *   language, and SandFly says the first app whose name, or a word of it, starts with them. Swipes
 *   work as on the braille keyboard: up and down with one finger for the previous and next app,
 *   left to delete, up with two fingers to open the app. Right with one finger lists the app's
 *   shortcuts, which up and down move through, up with two fingers opens, and left leaves.
 * - Find: the cells are read as uncontracted braille, as in app search, and form the text that Find
 *   text, Find next text and Find previous text look for on the screen. Right with one finger
 *   types a space, left deletes, up or right with two fingers finds.
 * - Command line: the cells are read as uncontracted braille, as in Find, and form a voice command,
 *   which up or right with two fingers runs as the same text said would. Up and down with one finger
 *   go to older and newer commands typed before.
 *   In app search, Find and the command line, the braille keyboard's Switch to next braille table
 *   gesture changes the language.
 * - Recording one cell for the Braille commands screen.
 *
 * The braille keyboard's Next braille mode gesture goes from braille commands to app search, then
 * to typing on the braille keyboard when a text field is being edited. Down with two fingers
 * closes.
 */
class BrailleScreenInput(
  private val service: AccessibilityService,
  private val pipeline: Pipeline.FeedbackReturner,
  actorState: ActorState,
  private val host: BrailleScreenInputHost,
) {
  private enum class Mode {
    COMMANDS,
    APPS,
    FIND,
    COMMAND_LINE,
    RECORD,
    /** Braille typed into the text field being edited, through SandFly's input connection. */
    TYPING,
    /** Recording one gesture for a command. */
    RECORD_GESTURE,
  }

  private val handler = Handler(Looper.getMainLooper())
  private val title = service.getString(R.string.title_braille_commands)
  private val overlay = HandwritingOverlay(service, pipeline, actorState, title)
  private val search = AppNameSearch(service, pipeline, R.string.braille_app_prompt, ::closeForApp)
  /** Whether app search was entered from braille commands, which show again once an app opens. */
  private var appsFromCommands = false
  private val closeIdle = Runnable {
    when (mode) {
      Mode.FIND -> cancelFind()
      Mode.COMMAND_LINE -> cancelCommandLine()
      else -> cancel()
    }
  }
  private var orientator: LayoutOrientator? = null
  private var inputView: BrailleInputView? = null
  private var translator: BrailleTranslator? = null
  private var orientation = Configuration.ORIENTATION_UNDEFINED
  private var screenSize: Size? = null
  /** Whether this turned the orientation monitor on, which the dots read when touched. */
  private var enabledOrientationMonitor = false

  private var mode = Mode.COMMANDS
  /**
   * Whether braille commands showed since the surface showed, including app search and Find text
   * entered from them, for settings profiles used with braille commands.
   */
  private var commandsShown = false
    set(value) {
      if (field == value) return
      field = value
      SettingsProfiles.onBrailleCommands(value)
    }
  /** Gets the cell recorded, or null when recording ends without one. */
  private var onRecorded: ((String?) -> Unit)? = null
  /** Gets the ID of the gesture recorded, or null when recording ends without one. */
  private var onGestureRecorded: ((String?) -> Unit)? = null
  /** Types and edits in the typing mode, with the braille keyboard's gestures and feedback. */
  private var typingController: BrailleImeGestureController? = null
  /** Whether the surface listens for text fields that start and finish taking input. */
  private var followingFields = false
  /** Goes back to braille commands once the field typed in no longer takes input. */
  private val leaveTyping = Runnable {
    if (isShowing && mode == Mode.TYPING && !canTypeHere()) enter(Mode.COMMANDS)
  }
  /** Changes to typing when a text field takes input while braille commands show. */
  private val fieldListener =
    object : AccessibilityTextInput.Listener {
      override fun onStartInput(editorInfo: EditorInfo, restarting: Boolean) {
        handler.removeCallbacks(leaveTyping)
        handler.post {
          if (isShowing && mode == Mode.COMMANDS && canTypeHere()) enter(Mode.TYPING)
        }
      }

      override fun onFinishInput() {
        typingController?.resetCell()
        if (mode == Mode.TYPING) {
          handler.removeCallbacks(leaveTyping)
          handler.postDelayed(leaveTyping, LEAVE_TYPING_MS)
        }
      }

      override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
      ) {}
    }
  /** The app in front when the surface showed, whose braille commands apply. */
  private var appShown: String? = null

  /**
   * Whether braille commands show again when the braille keyboard closes: the surface closed for the
   * keyboard, and wasn't shown over it.
   */
  private var returnAfterKeyboard = false
  /** Whether the braille keyboard was shown when the surface showed. */
  private var shownOverKeyboard = false
  private val showAfterKeyboard = Runnable {
    if (!returnAfterKeyboard || isShowing) return@Runnable
    returnAfterKeyboard = false
    // Not over the lock screen, or while the screen is off.
    val power = service.getSystemService(PowerManager::class.java)
    val keyguard = service.getSystemService(KeyguardManager::class.java)
    if (power?.isInteractive == false || keyguard?.isKeyguardLocked == true) return@Runnable
    showCommands()
  }
  private val reclaimPassthrough = Runnable { overlay.claimPassthrough() }

  /** The text found last since the surface showed, which Find next and previous text look for. */
  private var findText: String? = null
  /** Which way the text being typed is looked for, and whether past the bottom from the top. */
  private var findForward = true
  private var findWrap = false
  /** Whether the surface showed only for the text to find, and closes once it is found. */
  private var closeAfterFind = false
  /** The words of the text to find, or of the command, typed before the one in [cells]. */
  private val findWords = mutableListOf<BrailleWord>()
  /** Whether the surface showed only for the command line, and closes once the command runs. */
  private var closeAfterCommand = false
  private val recall = TypedCommandRecall()

  /** Lays the dots out again when the screen turns, or a foldable folds or unfolds. */
  private val configurationCallbacks =
    object : ComponentCallbacks {
      override fun onConfigurationChanged(newConfig: Configuration) {
        val view = inputView ?: return
        val size = Utils.getDisplaySizeInPixels(service)
        if (newConfig.orientation == orientation && size == screenSize) return
        orientation = newConfig.orientation
        screenSize = size
        view.onOrientationChanged(orientation, size)
      }

      @Deprecated("Deprecated in Java") override fun onLowMemory() {}
    }

  /** Closes the surface when the screen turns off, so that it doesn't cover the lock screen. */
  private val screenOffReceiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context, intent: Intent) {
        if (isShowing) cancel()
      }
    }
  private var screenOffRegistered = false

  /** SandFly's windows shown before the last command ran, which don't count as covering. */
  private var overlaysBefore: Set<Int> = emptySet()

  /**
   * Closes braille commands when a command showed a SandFly window over them, such as a menu, or
   * leaves them to the braille keyboard when the command opened it. With Keep braille commands open
   * over SandFly menus and dialogs, they go back on top of the window instead.
   */
  private val coveredCheck = Runnable {
    if (!isShowing || mode != Mode.COMMANDS || (otherOverlays() - overlaysBefore).isEmpty()) {
      return@Runnable
    }
    when {
      host.isBrailleKeyboardShown() -> onBrailleKeyboardShown()
      BrailleCommands.staysOverWindows(prefs) && keepOnTop() -> {}
      else -> {
        dismiss()
        pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.sound(R.raw.chime_down))
      }
    }
  }

  /** Puts the surface back on top of SandFly's windows shown over it, see [keepOnTop]. */
  private val raiseCheck = Runnable {
    // Under the circle menu the surface stays where it is; a command that opened it closes the
    // surface in [coveredCheck].
    if (!keepOnTop() && !isShowing) {
      // The surface couldn't be added again.
      dismiss()
      pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.sound(R.raw.chime_down))
    }
  }
  /** How many times [keepOnTop] waited for a touch on the surface to end. */
  private var raiseWaits = 0
  /** When the first of the [raiseCount] recent raises happened. */
  private var raisesSince = 0L
  private var raiseCount = 0

  /** The cells typed so far in app search. */
  private val cells = BrailleWord()

  private val prefs = SharedPreferencesUtils.getSharedPreferences(service)
  /** Where the braille display keys assigned to commands are saved. */
  private val braillePrefs =
    BrailleUserPreferences.getSharedPreferences(
      service,
      BrailleUserPreferences.BRAILLE_SHARED_PREFS_FILENAME,
    )
  private val assignedCheck = Runnable { updateAssigned() }
  /** Kept in a field: SharedPreferences holds its listeners weakly. */
  private val assignmentListener =
    SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
      // A change of several settings at once is read once.
      handler.removeCallbacks(assignedCheck)
      handler.post(assignedCheck)
    }

  init {
    prefs.registerOnSharedPreferenceChangeListener(assignmentListener)
    braillePrefs.registerOnSharedPreferenceChangeListener(assignmentListener)
    updateAssigned()
  }

  val isShowing: Boolean
    get() = overlay.isShowing

  /** Shows braille commands, or changes to them. */
  fun showCommands() {
    show(Mode.COMMANDS)
  }

  /** Shows app search, or changes to it. */
  fun showApps() {
    show(Mode.APPS)
  }

  /**
   * Shows the surface to record one cell, and gives its dot numbers to [onCell], or null when the
   * surface closes first. Returns false when the surface can't show.
   */
  fun recordCell(onCell: (String?) -> Unit): Boolean {
    if (isShowing) dismiss()
    if (!show(Mode.RECORD)) return false
    onRecorded = onCell
    return true
  }

  /**
   * Shows the surface to record one gesture, a swipe or a swipe while dots are held, and gives its
   * ID to [onGesture], or null when the surface closes first. Returns false when the surface can't
   * show.
   */
  fun recordGesture(onGesture: (String?) -> Unit): Boolean {
    if (isShowing) dismiss()
    if (!show(Mode.RECORD_GESTURE)) return false
    onGestureRecorded = onGesture
    return true
  }

  /**
   * Focuses the next item on the screen that contains the text to find, or the previous one when
   * [forward] is false; with [wrap], from the top when none is after the focused item. With
   * [newText], or before any text was found since the surface showed, asks for the text first.
   */
  fun find(forward: Boolean, wrap: Boolean, newText: Boolean) {
    val text = findText
    if (!newText && text != null && isShowing && mode != Mode.RECORD) {
      if (mode != Mode.COMMANDS) enter(Mode.COMMANDS, quiet = true)
      search(text, forward, wrap)
      return
    }
    if (isShowing && mode == Mode.RECORD) return
    findForward = forward
    findWrap = wrap
    // Asked again while typing the text, the surface still closes after the search if it would have.
    if (!isShowing) closeAfterFind = true else if (mode != Mode.FIND) closeAfterFind = false
    if (!show(Mode.FIND)) closeAfterFind = false
  }

  /**
   * Shows the command line, which runs a voice command typed in braille, or changes to it. Once the
   * command runs or the command line closes, braille commands show again when the command line was
   * entered from them; otherwise the surface closes.
   */
  fun showCommandLine() {
    if (isShowing && mode == Mode.RECORD) return
    if (!isShowing) closeAfterCommand = true
    else if (mode != Mode.COMMAND_LINE) closeAfterCommand = false
    if (!show(Mode.COMMAND_LINE)) closeAfterCommand = false
  }

  /**
   * Called when the braille keyboard shows. A keyboard that opens over the surface, such as for a
   * text field activated with a braille command, takes the touches of the whole screen, so the
   * surface closes and shows again when the keyboard closes.
   */
  fun onBrailleKeyboardShown() {
    handler.removeCallbacks(showAfterKeyboard)
    handler.removeCallbacks(reclaimPassthrough)
    if (!isShowing || mode == Mode.RECORD || shownOverKeyboard) return
    dismiss(releasePassthrough = false)
    returnAfterKeyboard = true
  }

  /**
   * Called when the braille keyboard closes: braille commands show again if they closed for it, and
   * a surface shown over the keyboard takes back the touches the keyboard let go of.
   */
  fun onBrailleKeyboardHidden() {
    shownOverKeyboard = false
    if (isShowing) {
      // After the keyboard has let go of the region.
      handler.post(reclaimPassthrough)
    } else if (returnAfterKeyboard) {
      // A keyboard that closes and opens again, as when focus moves between text fields, leaves the
      // surface closed.
      handler.removeCallbacks(showAfterKeyboard)
      handler.postDelayed(showAfterKeyboard, RETURN_AFTER_KEYBOARD_MS)
    }
  }

  /**
   * Leaves typing to the braille keyboard while the surface shows, as Switch to braille keyboard
   * does. Returns false, and says so, when no text field is being edited.
   */
  fun switchToBrailleKeyboard(): Boolean {
    if (!typeOnBrailleKeyboard()) {
      speak(service.getString(R.string.braille_mode_no_text_field))
      return false
    }
    return true
  }

  /**
   * Closes the surface and leaves typing to the braille keyboard, or returns false when no text
   * field is being edited.
   */
  private fun typeOnBrailleKeyboard(): Boolean {
    if (!host.canType()) return false
    val shown = host.isBrailleKeyboardShown()
    val returnToCommands = !shownOverKeyboard
    // Closed first: a keyboard that opens takes touches of its own, which closing would undo.
    dismiss(releasePassthrough = !shown)
    returnAfterKeyboard = returnToCommands
    if (shown) {
      speak(service.getString(R.string.title_pref_brailleime))
    } else {
      // The keyboard says its name when it opens.
      if (!host.switchToBrailleKeyboard()) returnAfterKeyboard = false
    }
    return true
  }

  /** Shows the surface in [newMode], or changes to it, or says why it can't show. */
  private fun show(newMode: Mode): Boolean {
    if (isShowing) {
      if (mode != Mode.RECORD) {
        if (newMode == Mode.APPS && mode != Mode.APPS) appsFromCommands = mode == Mode.COMMANDS
        enter(newMode)
      }
      return true
    }
    // Touches reach the surface only where they can pass touch exploration by, from Android 11.
    if (!FeatureSupport.supportPassthrough()) {
      speak(service.getString(R.string.braille_app_not_available))
      return false
    }
    translator =
      createTranslator(BrailleUserPreferences.readCurrentActiveInputCodeAndCorrect(service))
    if (translator == null) {
      speak(service.getString(R.string.braille_app_not_available))
      return false
    }
    // Taken before the surface shows, which may count as a window of SandFly's.
    appShown = AppGestures.appForGestures().takeIf { it.isNotEmpty() }
    shownOverKeyboard = host.isBrailleKeyboardShown()
    returnAfterKeyboard = false
    handler.removeCallbacks(showAfterKeyboard)
    val orientator = LayoutOrientator(service, orientatorCallback).also { orientator = it }
    orientator.startIfNeeded()
    val size = Utils.getDisplaySizeInPixels(service)
    val view =
      BrailleInputView(
        service,
        inputCallback,
        size,
        inputOptions(),
        isTabletop(orientator),
      )
    view.setAccumulationMode(BrailleUserPreferences.readAccumulateMode(service))
    if (!overlay.show(view)) {
      orientator.stop()
      this.orientator = null
      translator = null
      appShown = null
      return false
    }
    inputView = view
    OrientationMonitor.init(service)
    OrientationMonitor.getInstance().let {
      if (!it.isEnabled) {
        it.enable()
        enabledOrientationMonitor = true
      }
    }
    orientation = service.resources.configuration.orientation
    screenSize = size
    service.registerComponentCallbacks(configurationCallbacks)
    ContextCompat.registerReceiver(
      service,
      screenOffReceiver,
      IntentFilter(Intent.ACTION_SCREEN_OFF),
      ContextCompat.RECEIVER_NOT_EXPORTED,
    )
    screenOffRegistered = true
    if (AccessibilityTextInput.isSupported()) {
      // The surface types into fields itself; other keyboards would only be covered.
      SoftKeyboardHiding.set(service, KEYBOARD_HIDING_REASON, true)
      AccessibilityTextInput.addListener(fieldListener)
      followingFields = true
    }
    pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.sound(R.raw.chime_up))
    enter(newMode)
    return true
  }

  /** Whether braille typed on the surface can go into a text field taking input now. */
  private fun canTypeHere(): Boolean =
    AccessibilityTextInput.isSupported() && BrailleIme.accessibilityTyping()?.isEditing == true

  private fun createTranslator(code: Code): BrailleTranslator? =
    try {
      BrailleUserPreferences.readTranslatorFactory(service)
        .create(service, code.name, /* contractedMode= */ false)
    } catch (e: RuntimeException) {
      LogUtils.e(TAG, "No braille translator for %s: %s", code, e)
      null
    }

  private fun inputOptions(): BrailleInputOptions =
    BrailleInputOptions.builder()
      .setReverseDots(BrailleUserPreferences.readReverseDotsMode(service))
      .setFlipDotsVertically(BrailleUserPreferences.readFlipDotsVertically(service))
      .setBrailleType(BrailleUserPreferences.getCurrentTypingLanguageType(service))
      .setSlateLayout(
        BrailleInputOptions.SlateLayout.of(BrailleUserPreferences.readLayoutMode(service))
      )
      .setTutorialMode(false)
      .build()

  /**
   * Changes to the next of the braille keyboard's languages, as its Switch to next braille table
   * gesture does, and clears the cells typed in the language before.
   */
  private fun nextTable() {
    restartIdleTimer()
    val current = BrailleUserPreferences.readCurrentActiveInputCodeAndCorrect(service)
    val next = BrailleUserPreferences.getNextInputCode(service)
    val nextTranslator = createTranslator(next) ?: return
    // Contracted braille stays as it was with each language on the braille keyboard.
    val contracted = BrailleUserPreferences.readContractedMode(service)
    BrailleUserPreferences.writeContractedModeForCode(service, current, contracted)
    BrailleUserPreferences.writeContractedMode(
      service,
      BrailleUserPreferences.readContractedModeForCode(service, next, contracted),
    )
    BrailleUserPreferences.writeCurrentActiveInputCode(service, next)
    translator = nextTranslator
    inputView?.setOptions(inputOptions())
    cells.clear()
    findWords.clear()
    if (mode == Mode.APPS) search.shorten("")
    speak(
      service.getString(R.string.switch_to_language_announcement, next.getUserFacingName(service))
    )
  }

  /** Whether [gesture] is the braille keyboard's Switch to next braille table gesture. */
  private fun isNextTableGesture(gesture: Gesture): Boolean =
    BrailleImeGestureAction.getAction(service, gesture)
      .contains(BrailleImeAction.NEXT_BRAILLE_TABLE)

  /** Changes to [newMode] and says it, unless [quiet]. */
  private fun enter(newMode: Mode, quiet: Boolean = false) {
    val previous = mode
    mode = newMode
    if (newMode == Mode.COMMANDS) commandsShown = true
    cells.clear()
    findWords.clear()
    handler.removeCallbacks(closeIdle)
    handler.removeCallbacks(coveredCheck)
    if (previous == Mode.APPS && newMode != Mode.APPS) search.stop()
    if (previous == Mode.TYPING && newMode != Mode.TYPING) {
      typingController?.resetCell()
      typingController = null
    }
    when (newMode) {
      Mode.APPS -> {
        search.start()
        speak(service.getString(R.string.braille_app_prompt))
        restartIdleTimer()
      }
      Mode.COMMANDS -> {
        if (quiet) return
        val profile = BrailleCommands.activeName(prefs)
        speak(
          if (profile == null) title
          else service.getString(R.string.braille_commands_with_profile, profile)
        )
      }
      Mode.FIND -> {
        speak(service.getString(R.string.braille_find_prompt))
        restartIdleTimer()
      }
      Mode.COMMAND_LINE -> {
        recall.reset()
        speak(service.getString(R.string.typed_command_prompt))
        restartIdleTimer()
      }
      Mode.RECORD -> {
        speak(service.getString(R.string.braille_command_record_prompt))
        restartIdleTimer()
      }
      Mode.RECORD_GESTURE -> {
        speak(service.getString(R.string.braille_gesture_record_prompt))
        restartIdleTimer()
      }
      Mode.TYPING -> {
        val typing = BrailleIme.accessibilityTyping()
        typingController =
          typing?.let { t ->
            BrailleImeGestureController(service, t.actor()).also {
              it.setCommandRunner { value ->
                runCommandValue(value)
                true
              }
            }
          }
        if (!quiet) speak(service.getString(R.string.braille_mode_typing))
      }
    }
  }

  /** Changes to the next mode: app search after braille commands, then the braille keyboard. */
  private fun nextMode() {
    when (mode) {
      Mode.COMMANDS -> {
        appsFromCommands = true
        enter(Mode.APPS)
      }
      Mode.APPS ->
        when {
          canTypeHere() -> enter(Mode.TYPING)
          // From Android 13 the surface types itself, and doesn't change the keyboard.
          AccessibilityTextInput.isSupported() || !typeOnBrailleKeyboard() -> enter(Mode.COMMANDS)
        }
      Mode.TYPING -> enter(Mode.COMMANDS)
      Mode.FIND -> cancelFind()
      Mode.COMMAND_LINE -> cancelCommandLine()
      Mode.RECORD,
      Mode.RECORD_GESTURE -> {}
    }
  }

  /**
   * Called before an app opens from app search: goes back to braille commands when app search was
   * entered from them, and closes the surface otherwise.
   */
  private fun closeForApp() {
    if (appsFromCommands && isShowing) {
      enter(Mode.COMMANDS, quiet = true)
    } else {
      dismiss()
    }
  }

  /** Closes the surface without opening an app or running a command. */
  private fun cancel() {
    if (!isShowing) return
    val closed = mode
    dismiss()
    val text =
      when (closed) {
        Mode.APPS -> service.getString(R.string.braille_app_closed)
        Mode.COMMANDS,
        Mode.TYPING -> service.getString(R.string.braille_commands_closed)
        Mode.COMMAND_LINE -> service.getString(R.string.typed_command_closed)
        Mode.FIND,
        Mode.RECORD,
        Mode.RECORD_GESTURE -> null
      }
    if (text != null) speak(text)
    pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.sound(R.raw.chime_down))
  }

  /**
   * Closes the surface without any feedback, such as when SandFly stops. With [releasePassthrough]
   * false, the region touches pass through is left to the braille keyboard that holds it.
   */
  private fun dismiss(releasePassthrough: Boolean = true) {
    handler.removeCallbacks(closeIdle)
    handler.removeCallbacks(coveredCheck)
    handler.removeCallbacks(raiseCheck)
    raiseWaits = 0
    handler.removeCallbacks(reclaimPassthrough)
    handler.removeCallbacks(leaveTyping)
    if (followingFields) {
      followingFields = false
      AccessibilityTextInput.removeListener(fieldListener)
      SoftKeyboardHiding.set(service, KEYBOARD_HIDING_REASON, false)
    }
    typingController?.resetCell()
    typingController = null
    returnAfterKeyboard = false
    appsFromCommands = false
    orientator?.stop()
    orientator = null
    if (enabledOrientationMonitor) {
      enabledOrientationMonitor = false
      // The braille keyboard registers a callback while it is shown, and keeps the monitor on.
      OrientationMonitor.getInstance().let { if (!it.hasCallback()) it.disable() }
    }
    if (inputView != null) service.unregisterComponentCallbacks(configurationCallbacks)
    if (screenOffRegistered) {
      screenOffRegistered = false
      service.unregisterReceiver(screenOffReceiver)
    }
    inputView = null
    translator = null
    appShown = null
    findText = null
    closeAfterFind = false
    closeAfterCommand = false
    findWords.clear()
    cells.clear()
    search.stop()
    overlay.remove(releasePassthrough)
    mode = Mode.COMMANDS
    commandsShown = false
    onRecorded?.let {
      onRecorded = null
      it(null)
    }
    onGestureRecorded?.let {
      onGestureRecorded = null
      it(null)
    }
  }

  fun shutdown() {
    dismiss()
    handler.removeCallbacks(showAfterKeyboard)
    search.shutdown()
    prefs.unregisterOnSharedPreferenceChangeListener(assignmentListener)
    braillePrefs.unregisterOnSharedPreferenceChangeListener(assignmentListener)
    handler.removeCallbacks(assignedCheck)
    HeldOrientationTracker.setLauncherAssigned(false)
  }

  /**
   * Whether the dots are laid out for a device lying flat, as the braille keyboard decides it. Until
   * the sensors tell, landscape is taken as lying flat.
   */
  private fun isTabletop(orientator: LayoutOrientator): Boolean =
    when (BrailleUserPreferences.readLayoutMode(service)) {
      TouchDots.TABLETOP -> true
      TouchDots.AUTO_DETECT ->
        orientator.detectedLayout
          .map { it == TouchDots.TABLETOP }
          .orElseGet {
            service.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
          }
      else -> false
    }

  private val orientatorCallback =
    object : LayoutOrientator.LayoutOrientatorCallback {
      override fun useSensorsToDetectLayout(): Boolean =
        BrailleUserPreferences.readLayoutMode(service) == TouchDots.AUTO_DETECT

      override fun onDetectionChanged(isTabletop: Boolean, firstChangedEvent: Boolean) {
        inputView?.setTabletopMode(isTabletop)
      }

      override fun uprightFacesUser(): Boolean {
        val facesAway = BrailleUserPreferences.readTabletHeldUpFacesAway(service)
        return !facesAway &&
          DotsOrientation.heldFacingUser(
            HeldOrientationTracker.getLastHeld(),
            BrailleUtils.isPhoneSizedDevice(service.resources),
            facesAway,
          )
      }
    }

  /**
   * Whether the cells are read as text in the braille keyboard's language: app search, Find and the
   * command line.
   */
  private fun typesText(): Boolean =
    mode == Mode.APPS || mode == Mode.FIND || mode == Mode.COMMAND_LINE

  /** Whether [gesture] is the braille keyboard's Next braille mode gesture. */
  private fun isNextModeGesture(gesture: Gesture): Boolean =
    BrailleImeGestureAction.getAction(service, gesture).contains(BrailleImeAction.NEXT_BRAILLE_MODE)

  private val inputCallback =
    object : BrailleInputView.Callback {
      override fun wasHeldUprightInScreenAway(): Boolean =
        orientatorCallback.useSensorsToDetectLayout().not() ||
          orientator?.wasHeldUprightInScreenAway() != false

      override fun onBrailleProduced(brailleCharacter: BrailleCharacter): String {
        when (mode) {
          Mode.APPS -> {
            restartIdleTimer()
            search.whenLoaded { addCell(brailleCharacter) }
          }
          Mode.COMMANDS -> runCell(brailleCharacter)
          Mode.FIND,
          Mode.COMMAND_LINE -> {
            restartIdleTimer()
            addFindCell(brailleCharacter)
          }
          Mode.RECORD -> {
            val record = onRecorded
            onRecorded = null
            BrailleImeTypingSounds.play(service, BrailleImeTypingSounds.Key.CHARACTER)
            dismiss()
            record?.invoke(brailleCharacter.toString())
          }
          Mode.RECORD_GESTURE -> {
            restartIdleTimer()
            speak(service.getString(R.string.braille_gesture_record_prompt))
          }
          Mode.TYPING -> {
            val typing = BrailleIme.accessibilityTyping()
            val controller = typingController
            if (typing != null && controller != null) {
              typing.fromScreen { controller.performTyping(brailleCharacter) }
            }
          }
        }
        return ""
      }

      override fun onSwipeProduced(swipe: Swipe): Boolean {
        if (mode == Mode.RECORD_GESTURE) return recordGesture(swipe)
        if ((typesText() || mode == Mode.TYPING) && isNextTableGesture(swipe)) {
          nextTable()
          return true
        }
        if (mode == Mode.FIND) return onFindSwipe(swipe)
        if (mode == Mode.COMMAND_LINE) return onCommandLineSwipe(swipe)
        if (runAssignedCommand(swipe)) return true
        if (swipe.touchCount == 2 && swipe.direction == Swipe.Direction.DOWN) {
          cancel()
          return true
        }
        if (mode != Mode.RECORD && isNextModeGesture(swipe)) {
          nextMode()
          return true
        }
        if (mode == Mode.TYPING) return typeGesture(swipe)
        if (mode == Mode.COMMANDS) return runKeyboardActionAsCommand(swipe)
        if (mode != Mode.APPS) return false
        restartIdleTimer()
        if (search.inShortcuts) return onShortcutSwipe(swipe)
        val action: () -> Unit =
          when (swipe.touchCount to swipe.direction) {
            1 to Swipe.Direction.RIGHT -> search::showShortcuts
            1 to Swipe.Direction.UP -> { -> search.nextApp(forward = false) }
            1 to Swipe.Direction.DOWN -> { -> search.nextApp() }
            1 to Swipe.Direction.LEFT -> ::deleteCell
            2 to Swipe.Direction.UP -> search::open
            3 to Swipe.Direction.UP -> search::openInSplit
            2 to Swipe.Direction.LEFT -> ::clear
            else -> return false
          }
        // Cells typed before the apps loaded go first.
        search.whenLoaded(action)
        return true
      }

      override fun onDotHoldAndDotSwipe(dotHoldSwipe: DotHoldSwipe): Boolean =
        onDotGesture(dotHoldSwipe)

      /**
       * Only in braille commands and typing, where swipes follow the braille keyboard gestures, and
       * only when the swipe from the dot does something there; elsewhere it is a plain swipe.
       */
      override fun hasDotStartSwipeAction(dotStartSwipe: DotStartSwipe): Boolean =
        when (mode) {
          Mode.TYPING -> typingController?.hasAction(dotStartSwipe) == true
          Mode.COMMANDS ->
            BrailleImeGestureAction.getCommand(service, dotStartSwipe) != null ||
              isNextModeGesture(dotStartSwipe) ||
              keyboardActionCommand(dotStartSwipe) != null
          else -> false
        }

      override fun onDotStartSwipe(dotStartSwipe: DotStartSwipe): Boolean =
        onDotGesture(dotStartSwipe)

      /** Runs a swipe with held dots, or a swipe from a dot, in [mode]. */
      private fun onDotGesture(gesture: Gesture): Boolean {
        if (mode == Mode.RECORD_GESTURE) return recordGesture(gesture)
        if ((typesText() || mode == Mode.TYPING) && isNextTableGesture(gesture)) {
          nextTable()
          return true
        }
        if (mode != Mode.FIND && mode != Mode.COMMAND_LINE && runAssignedCommand(gesture)) {
          return true
        }
        if (mode == Mode.TYPING && !isNextModeGesture(gesture)) {
          return typeGesture(gesture)
        }
        // Find goes back to braille commands, as Next braille mode goes on from them.
        if (mode == Mode.RECORD || !isNextModeGesture(gesture)) {
          return mode == Mode.COMMANDS && runKeyboardActionAsCommand(gesture)
        }
        nextMode()
        return true
      }

      override fun onHoldProduced(pointersHeldCount: Int): Boolean = false
    }

  /** Moves through the shortcuts of the app found, opens one, or goes back to the app. */
  private fun onShortcutSwipe(swipe: Swipe): Boolean {
    when (swipe.touchCount to swipe.direction) {
      1 to Swipe.Direction.UP -> search.nextShortcut(forward = false)
      1 to Swipe.Direction.DOWN -> search.nextShortcut()
      2 to Swipe.Direction.UP -> search.openShortcut()
      1 to Swipe.Direction.LEFT -> search.closeShortcuts()
      else -> return false
    }
    return true
  }

  /** Types, deletes or finds the text to find, or leaves Find. */
  private fun onFindSwipe(swipe: Swipe): Boolean {
    restartIdleTimer()
    when (swipe.touchCount to swipe.direction) {
      2 to Swipe.Direction.DOWN -> cancelFind()
      1 to Swipe.Direction.RIGHT -> addFindSpace()
      1 to Swipe.Direction.LEFT -> deleteFindCell()
      2 to Swipe.Direction.LEFT -> clearFind()
      2 to Swipe.Direction.UP,
      2 to Swipe.Direction.RIGHT -> confirmFind()
      else -> return isNextModeGesture(swipe).also { if (it) cancelFind() }
    }
    return true
  }

  /** Types, deletes, recalls or runs the command, or leaves the command line. */
  private fun onCommandLineSwipe(swipe: Swipe): Boolean {
    restartIdleTimer()
    when (swipe.touchCount to swipe.direction) {
      2 to Swipe.Direction.DOWN -> cancelCommandLine()
      1 to Swipe.Direction.RIGHT -> addFindSpace()
      1 to Swipe.Direction.LEFT -> deleteFindCell()
      2 to Swipe.Direction.LEFT -> clearFind()
      1 to Swipe.Direction.UP -> {
        val earlier = recall.previous()
        if (earlier == null) speak(service.getString(R.string.typed_command_no_history))
        else showRecalled(earlier)
      }
      1 to Swipe.Direction.DOWN -> showRecalled(recall.next())
      2 to Swipe.Direction.UP,
      2 to Swipe.Direction.RIGHT -> runCommandLine()
      else -> return isNextModeGesture(swipe).also { if (it) cancelCommandLine() }
    }
    return true
  }

  /**
   * Puts [text], a command typed before, in place of the cells typed, as uncontracted braille, and
   * says it. With null, the cells stay as they are and are said again.
   */
  private fun showRecalled(text: String?) {
    if (text != null) {
      val words = toWords(text)
      if (words == null) {
        LogUtils.w(TAG, "Cannot translate a typed command to braille")
      } else {
        findWords.clear()
        cells.clear()
        if (words.isNotEmpty()) {
          cells.append(words.last())
          findWords.addAll(words.dropLast(1))
        }
      }
    }
    speak(typedFindText().ifEmpty { service.getString(R.string.handwriting_empty) })
  }

  /** The words of [text] in uncontracted braille, or null when they can't be translated. */
  private fun toWords(text: String): List<BrailleWord>? {
    val translator = translator ?: return null
    val words = mutableListOf<BrailleWord>()
    for (word in text.split(' ')) {
      if (word.isEmpty()) continue
      val result =
        try {
          translator.translate(word, 0)
        } catch (e: RuntimeException) {
          LogUtils.w(TAG, "Cannot translate to braille: %s", e)
          null
        } ?: return null
      val wordCells = result.cells()
      if (!wordCells.isEmpty) words += BrailleWord(wordCells)
    }
    return words
  }

  /**
   * Runs the command typed as a voice command, after going back to braille commands or closing the
   * surface, or asks for it again when none is typed.
   */
  private fun runCommandLine() {
    val text = typedFindText()
    if (text.isBlank()) {
      speak(service.getString(R.string.typed_command_prompt))
      return
    }
    TypedCommandHistory.add(text)
    if (closeAfterCommand) dismiss() else enter(Mode.COMMANDS, quiet = true)
    overlaysBefore = otherOverlays()
    host.runTypedCommand(text)
    // A command that shows a menu or dialog over braille commands leaves them to touch.
    if (isShowing && mode == Mode.COMMANDS) {
      handler.removeCallbacks(coveredCheck)
      handler.postDelayed(coveredCheck, COVERED_CHECK_MS)
    }
  }

  /** Leaves the command line without running a command. */
  private fun cancelCommandLine() {
    if (closeAfterCommand) {
      dismiss()
      pipeline.returnFeedback(
        EVENT_ID_UNTRACKED,
        Feedback.speech(
            service.getString(R.string.typed_command_closed),
            AppNameSearch.speakOptions(SpeechController.QUEUE_MODE_INTERRUPT),
          )
          .sound(R.raw.chime_down),
      )
    } else {
      enter(Mode.COMMANDS)
    }
  }

  /** The text to find, or the command, typed so far. */
  private fun typedFindText(): String =
    (findWords + cells).map { print(it) }.filter { it.isNotBlank() }.joinToString(" ")

  private fun findCellCount(): Int = findWords.sumOf { it.size() } + cells.size()

  /** How many cells the text to find or the command can have. */
  private fun maxTextCells(): Int = if (mode == Mode.COMMAND_LINE) MAX_COMMAND_CELLS else MAX_CELLS

  private fun addFindCell(cell: BrailleCharacter) {
    if (findCellCount() >= maxTextCells()) return
    val before = print(cells)
    cells.append(cell)
    val after = print(cells)
    BrailleImeTypingSounds.play(service, BrailleImeTypingSounds.Key.CHARACTER)
    val added = if (after.startsWith(before)) after.substring(before.length) else after
    speak(added.ifBlank { BrailleTranslateUtils.getDotsText(service.resources, cell) })
  }

  private fun addFindSpace() {
    if (cells.isEmpty || findCellCount() >= maxTextCells()) return
    findWords.add(BrailleWord(cells))
    cells.clear()
    BrailleImeTypingSounds.play(service, BrailleImeTypingSounds.Key.SPACE)
    speak(service.getString(R.string.handwriting_space))
  }

  /** Deletes the last cell, or the space before the word being typed when it has none. */
  private fun deleteFindCell() {
    if (cells.isEmpty) {
      if (findWords.isEmpty()) {
        speak(service.getString(R.string.handwriting_empty))
        return
      }
      cells.append(findWords.removeAt(findWords.size - 1))
      BrailleImeTypingSounds.play(service, BrailleImeTypingSounds.Key.DELETE)
      speak(
        service.getString(
          R.string.template_text_removed,
          service.getString(R.string.handwriting_space),
        )
      )
      return
    }
    val before = print(cells)
    val cell = cells.remove(cells.size() - 1)
    val after = print(cells)
    BrailleImeTypingSounds.play(service, BrailleImeTypingSounds.Key.DELETE)
    val deleted =
      (if (before.startsWith(after)) before.substring(after.length) else before).ifBlank {
        BrailleTranslateUtils.getDotsText(service.resources, cell)
      }
    speak(service.getString(R.string.template_text_removed, deleted))
  }

  private fun clearFind() {
    val text = typedFindText()
    findWords.clear()
    cells.clear()
    if (text.isBlank()) {
      speak(service.getString(R.string.handwriting_empty))
      return
    }
    BrailleImeTypingSounds.play(service, BrailleImeTypingSounds.Key.DELETE)
    speak(service.getString(R.string.template_text_removed, text))
  }

  /** Looks for the text typed, or asks for it again when none is typed. */
  private fun confirmFind() {
    val text = typedFindText()
    if (text.isBlank()) {
      speak(service.getString(R.string.braille_find_prompt))
      return
    }
    val forward = findForward
    val wrap = findWrap
    leaveFind()
    findText = text
    search(text, forward, wrap)
  }

  /** Leaves Find without looking for anything. */
  private fun cancelFind() {
    if (closeAfterFind) {
      dismiss()
      pipeline.returnFeedback(EVENT_ID_UNTRACKED, Feedback.sound(R.raw.chime_down))
    } else {
      enter(Mode.COMMANDS)
    }
  }

  /** Goes back to braille commands, or closes the surface when it showed only for Find. */
  private fun leaveFind() {
    if (closeAfterFind) dismiss() else enter(Mode.COMMANDS, quiet = true)
  }

  /** Focuses the next or previous item that contains [text], or says that none does. */
  private fun search(text: String, forward: Boolean, wrap: Boolean) {
    val found =
      host.findText(text, forward, wrap) {
        // Said before the item found, which the focus change says next.
        pipeline.returnFeedback(
          EVENT_ID_UNTRACKED,
          Feedback.speech(
            service.getString(R.string.braille_find_wrapped),
            AppNameSearch.speakOptions(
              SpeechController.QUEUE_MODE_INTERRUPT_AND_UNINTERRUPTIBLE_BY_NEW_SPEECH
            ),
          ),
        )
      }
    if (!found) speak(service.getString(R.string.granular_editing_not_found))
  }

  /**
   * Gives [gesture] to the command being recorded for, or says that it can't be used. Returns
   * true: the gesture is taken either way.
   */
  private fun recordGesture(gesture: Gesture): Boolean {
    if (!BrailleImeGestureAction.isValid(gesture)) {
      restartIdleTimer()
      speak(service.getString(io.github.aaron_gh.sandfly.brailleime.R.string.custom_gesture_cannot_used))
      return true
    }
    val record = onGestureRecorded
    onGestureRecorded = null
    BrailleImeTypingSounds.play(service, BrailleImeTypingSounds.Key.CHARACTER)
    dismiss()
    record?.invoke(gesture.id)
    return true
  }

  /** Runs the SandFly command given to [gesture], if any; returns whether it had one. */
  private fun runAssignedCommand(gesture: Gesture): Boolean {
    if (mode == Mode.RECORD || mode == Mode.RECORD_GESTURE) return false
    val value = BrailleImeGestureAction.getCommand(service, gesture) ?: return false
    if (mode == Mode.TYPING) {
      // Through the typing gestures, which type the cell being built first.
      return typeGesture(gesture)
    }
    runCommandValue(value)
    return true
  }

  /** Types or edits in the field with the braille keyboard's action for [gesture]. */
  private fun typeGesture(gesture: Gesture): Boolean {
    val typing = BrailleIme.accessibilityTyping() ?: return false
    val controller = typingController ?: return false
    return typing.fromScreen {
      when (gesture) {
        is DotHoldSwipe -> controller.performDotHoldAndSwipeAction(gesture)
        is DotStartSwipe -> controller.performDotStartSwipeAction(gesture)
        is Swipe -> controller.performSwipeAction(gesture)
        else -> false
      }
    }
  }

  /**
   * In braille commands, runs the SandFly command that matches the braille keyboard action of
   * [gesture]: the space and delete swipes move to the next and previous item, the cursor swipes
   * move by the reading control, the reading control swipes choose it, and the options swipe opens
   * the SandFly menu. Returns whether there was one.
   */
  private fun runKeyboardActionAsCommand(gesture: Gesture): Boolean {
    val value = keyboardActionCommand(gesture) ?: return false
    runCommandValue(service.getString(value))
    return true
  }

  /** The command value resource that [runKeyboardActionAsCommand] runs for [gesture], or null. */
  private fun keyboardActionCommand(gesture: Gesture): Int? {
    val action =
      BrailleImeGestureAction.getAction(service, gesture).firstOrNull { it == it.rootAction }
        ?: return null
    return when (action) {
      BrailleImeAction.ADD_SPACE_OR_NEXT_ITEM -> R.string.shortcut_value_next
      BrailleImeAction.DELETE_CHARACTER_OR_PREVIOUS_ITEM -> R.string.shortcut_value_previous
      BrailleImeAction.MOVE_CURSOR_FORWARD -> R.string.shortcut_value_selected_setting_next_action
      BrailleImeAction.MOVE_CURSOR_BACKWARD ->
        R.string.shortcut_value_selected_setting_previous_action
      BrailleImeAction.NEXT_GRANULARITY -> R.string.shortcut_value_select_next_setting
      BrailleImeAction.PREVIOUS_GRANULARITY -> R.string.shortcut_value_select_previous_setting
      BrailleImeAction.HELP_AND_OTHER_ACTIONS -> R.string.shortcut_value_sandfly_breakout
      else -> null
    }
  }

  /** Runs the command saved as [value], then watches for a window it shows over the surface. */
  private fun runCommandValue(value: String) {
    overlaysBefore = otherOverlays()
    host.runCommand(value)
    if (isShowing && mode == Mode.COMMANDS) {
      handler.removeCallbacks(coveredCheck)
      handler.postDelayed(coveredCheck, COVERED_CHECK_MS)
    }
  }

  /** Runs the command that braille commands give [cell], or says that it has none. */
  private fun runCell(cell: BrailleCharacter) {
    val app = AppGestures.appForGestures().takeIf { it.isNotEmpty() && it != service.packageName }
    val value = BrailleCommands.action(service, prefs, cell.toString(), app ?: appShown)
    if (value == null || value == service.getString(R.string.shortcut_value_unassigned)) {
      speak(
        service.getString(
          R.string.braille_command_none,
          BrailleTranslateUtils.getDotsText(service.resources, cell),
        )
      )
      return
    }
    overlaysBefore = otherOverlays()
    host.runCommand(value)
    // A command that shows a menu or dialog over the surface leaves it to touch.
    if (isShowing && mode == Mode.COMMANDS) {
      handler.removeCallbacks(coveredCheck)
      handler.postDelayed(coveredCheck, COVERED_CHECK_MS)
    }
  }

  /**
   * Called when the windows on the screen change. With Keep braille commands open over SandFly
   * menus and dialogs, a SandFly window shown over the surface, also long after a command, such as a
   * description result, gets the surface put back on top of it.
   */
  fun onWindowsChanged() {
    if (!isShowing || !BrailleCommands.staysOverWindows(prefs)) return
    handler.removeCallbacks(raiseCheck)
    raiseWaits = 0
    handler.postDelayed(raiseCheck, RAISE_CHECK_MS)
  }

  /**
   * Adds the surface again over SandFly's windows shown over it, such as the SandFly menu or a
   * description result, so that typed cells keep running commands, and the commands that move and
   * activate move through and activate the window's items, while touches don't reach the window.
   * A touch on the surface in progress is waited for, up to [RAISE_MAX_WAITS] times. Returns false
   * where the surface can't stay on top: under the circle menu, which is used by touch, or when it
   * can't be added again, which removes it. The braille keyboard is left to
   * [onBrailleKeyboardShown].
   */
  private fun keepOnTop(): Boolean {
    handler.removeCallbacks(raiseCheck)
    if (!isShowing || host.isBrailleKeyboardShown()) return true
    val above = titlesAbove()
    if (above.isEmpty()) return true
    if (service.getString(R.string.title_pref_radial_menu) in above) return false
    val touching = inputView?.isTouchInteracting == true
    if (touching && raiseWaits < RAISE_MAX_WAITS) {
      raiseWaits++
      handler.postDelayed(raiseCheck, RAISE_WAIT_MS)
      return true
    }
    raiseWaits = 0
    // Against another window that also puts itself on top, which would never end.
    val now = SystemClock.uptimeMillis()
    if (now - raisesSince > RAISE_PERIOD_MS) {
      raisesSince = now
      raiseCount = 0
    }
    if (++raiseCount > MAX_RAISES_IN_PERIOD) {
      LogUtils.w(TAG, "Not raising braille commands again over %s", above)
      return true
    }
    LogUtils.i(TAG, "Braille commands raised over %s", above)
    return overlay.raise(cancelTouch = touching)
  }

  /**
   * The titles of SandFly's windows with something in them shown over the surface, such as the
   * SandFly menu.
   */
  private fun titlesAbove(): List<String> {
    val windows = service.windows
    val own =
      windows.firstOrNull {
        it.type == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY && it.title?.toString() == title
      } ?: return emptyList()
    return windows
      .filter { window ->
        window.type == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY &&
          window.layer > own.layer &&
          window.title?.toString() != title &&
          window.root?.let { it.childCount > 0 && it.packageName == service.packageName } == true
      }
      .map { it.title?.toString().orEmpty() }
  }

  /**
   * The IDs of SandFly's windows other than this surface with something in them, such as the
   * SandFly menu or the braille keyboard.
   */
  private fun otherOverlays(): Set<Int> =
    service.windows
      .filter { window ->
        window.type == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY &&
          window.title?.toString() != title &&
          window.root?.let { it.childCount > 0 && it.packageName == service.packageName } == true
      }
      .map { it.id }
      .toSet()

  /** The print text of the cells typed, read as uncontracted braille. */
  private fun print(word: BrailleWord): String =
    if (word.isEmpty) "" else translator?.translateToPrintPartial(word).orEmpty()

  /**
   * Adds [cell] to the cells and says the first app whose name starts with them. A cell that adds no
   * letter, such as a capital or number sign, is kept and said; one that leaves no app is dropped.
   */
  private fun addCell(cell: BrailleCharacter) {
    if (!isShowing || mode != Mode.APPS || cells.size() >= MAX_CELLS) return
    val before = print(cells)
    cells.append(cell)
    val after = print(cells)
    BrailleImeTypingSounds.play(service, BrailleImeTypingSounds.Key.CHARACTER)
    val added = if (after.startsWith(before)) after.substring(before.length) else after
    val echo = added.ifBlank { BrailleTranslateUtils.getDotsText(service.resources, cell) }
    if (AppNameSearch.normalize(after) == AppNameSearch.normalize(before)) {
      speak(echo)
      return
    }
    if (!search.find(listOf(after), echo)) cells.remove(cells.size() - 1)
  }

  private fun deleteCell() {
    if (cells.isEmpty) {
      speak(service.getString(R.string.handwriting_empty))
      return
    }
    val before = print(cells)
    val cell = cells.remove(cells.size() - 1)
    val after = print(cells)
    BrailleImeTypingSounds.play(service, BrailleImeTypingSounds.Key.DELETE)
    val deleted =
      (if (before.startsWith(after)) before.substring(after.length) else before).ifBlank {
        BrailleTranslateUtils.getDotsText(service.resources, cell)
      }
    search.shorten(after)
    speak(service.getString(R.string.template_text_removed, deleted))
  }

  private fun clear() {
    if (cells.isEmpty) {
      speak(service.getString(R.string.handwriting_empty))
      return
    }
    val text = print(cells)
    cells.clear()
    search.shorten("")
    BrailleImeTypingSounds.play(service, BrailleImeTypingSounds.Key.DELETE)
    speak(
      if (text.isBlank()) service.getString(R.string.handwriting_empty)
      else service.getString(R.string.template_text_removed, text)
    )
  }

  /**
   * Tells the held orientation tracker whether a command that shows this surface is assigned to a
   * gesture, key, menu or braille display key, so the dots are laid out for how the phone was held
   * before they opened.
   */
  private fun updateAssigned() {
    val overrides = BrailleUserPreferences.readDisplayKeyOverrides(service)
    HeldOrientationTracker.setLauncherAssigned(
      listOf(
          R.string.shortcut_value_braille_app_name,
          R.string.shortcut_value_braille_commands,
          R.string.shortcut_value_braille_command_line,
        )
        .map { service.getString(it) }
        .any { value ->
          CommandAssignments.isAssigned(prefs.all, value) ||
            overrides.keysFor(DisplayKeyOverrides.screenReaderTarget(value)).isNotEmpty()
        }
    )
  }

  private fun restartIdleTimer() {
    handler.removeCallbacks(closeIdle)
    handler.postDelayed(closeIdle, IDLE_CLOSE_MS)
  }

  private fun speak(text: String) {
    pipeline.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.speech(text, AppNameSearch.speakOptions(SpeechController.QUEUE_MODE_INTERRUPT)),
    )
  }

  private companion object {
    const val TAG = "BrailleScreenInput"
    /** App search and recording close after this long without a touch. */
    const val IDLE_CLOSE_MS = 15_000L
    /** How long braille commands wait to show after the braille keyboard closes. */
    const val RETURN_AFTER_KEYBOARD_MS = 300L
    /** How long typing waits for the field to take input again before braille commands show. */
    const val LEAVE_TYPING_MS = 400L
    const val KEYBOARD_HIDING_REASON = "braille surface"
    /** How long after a command the surface looks for a window the command showed over it. */
    const val COVERED_CHECK_MS = 700L
    /** How long after the windows change the surface looks for a window shown over it. */
    const val RAISE_CHECK_MS = 100L
    /** How long the surface waits for a touch on it to end before going on top. */
    const val RAISE_WAIT_MS = 50L
    /** How many times the surface waits for a touch, 2 seconds, before ending it to go on top. */
    const val RAISE_MAX_WAITS = 40
    /** At most [MAX_RAISES_IN_PERIOD] raises within [RAISE_PERIOD_MS]. */
    const val RAISE_PERIOD_MS = 2_000L
    const val MAX_RAISES_IN_PERIOD = 5
    const val MAX_CELLS = 100
    const val MAX_COMMAND_CELLS = 500
  }
}
