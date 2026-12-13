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
import android.content.Context
import android.graphics.PixelFormat
import android.util.TypedValue
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.KeyCharacterMap
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import io.github.aaron_gh.sandfly.screenreader.Feedback
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.clipboard.ClipboardHistoryOverlay
import io.github.aaron_gh.sandfly.screenreader.gesture.AppGestures
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.output.SpeechController
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * Opens an app by the start of its name, typed on a physical keyboard. A window at the top of the
 * screen shows the letters typed and the app found; SandFly takes the keys while it shows, so that
 * the app under it gets none. Each letter or digit typed adds to the letters, and SandFly says it
 * and the first app whose name, or a word of it, starts with them, with its number and how many
 * apps do. Up Arrow and Down Arrow go to the previous and next app, Backspace deletes the last
 * letter, Enter opens the app said, and Escape or Back closes the window.
 *
 * Keys pressed with Ctrl, Meta, Left Alt or the SandFly key, modifier keys, and system keys such
 * as the volume keys aren't taken. Another app's screen, a touch on the screen or the screen
 * turning off closes the window. Main thread only.
 */
class KeyboardAppSearch(
  private val service: AccessibilityService,
  private val pipeline: Pipeline.FeedbackReturner,
  /** Whether a key event is the SandFly key, or a key pressed with it. */
  private val isSandFlyKey: (KeyEvent) -> Boolean,
) {
  /** What a key does while the window shows. */
  sealed interface Key {
    /** Adds [char] to the letters. */
    data class Letter(val char: Char) : Key

    data object Delete : Key

    data object Previous : Key

    data object Next : Key

    data object Open : Key

    data object Close : Key

    /** Taken, and does nothing, so that the app under the window doesn't get it. */
    data object Ignore : Key

    /** Not taken: it goes on to SandFly's keyboard shortcuts and the app. */
    data object Pass : Key
  }

  private val search = AppNameSearch(service, pipeline, R.string.keyboard_app_prompt, ::dismiss)
  private var root: View? = null
  private var field: EditText? = null
  private var found: TextView? = null
  /** The app in front when the window showed, whose windows leave it open. */
  private var openedOver: String? = null
  /** Keys whose press was taken, so that their release is taken too, also after the window closes. */
  private val takenKeys = HashSet<Int>()

  val isShowing: Boolean
    get() = root != null

  /** Shows the window, or says the app found again when it shows already. */
  fun show() {
    if (isShowing) {
      search.whenLoaded { if (isShowing) search.sayApp() }
      return
    }
    if (!addWindow()) return
    openedOver = AppGestures.appShown().ifEmpty { null }
    search.start()
    pipeline.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.speech(
          service.getString(R.string.keyboard_app_prompt),
          AppNameSearch.speakOptions(SpeechController.QUEUE_MODE_FLUSH_ALL),
        )
        .sound(R.raw.chime_up),
    )
    render()
  }

  /** Takes the key while the window shows, and the release of a key it took. */
  fun onKeyEvent(event: KeyEvent): Boolean {
    val keyCode = event.keyCode
    if (!isShowing) {
      // A press seen here again means the release of the one taken was missed.
      return if (event.action == KeyEvent.ACTION_UP) takenKeys.remove(keyCode)
      else {
        if (event.action == KeyEvent.ACTION_DOWN) takenKeys.remove(keyCode)
        false
      }
    }
    if (event.action == KeyEvent.ACTION_UP) {
      return takenKeys.remove(keyCode)
    }
    if (event.action != KeyEvent.ACTION_DOWN) return false
    val withShortcutKey =
      event.isCtrlPressed ||
        event.isMetaPressed ||
        (event.metaState and KeyEvent.META_ALT_LEFT_ON) != 0 ||
        isSandFlyKey(event)
    val key = classify(keyCode, event.getUnicodeChar(event.metaState), withShortcutKey, event.isSystem)
    if (key == Key.Pass) return false
    takenKeys += keyCode
    perform(key)
    return true
  }

  /** Closes the window for an app window of [packageName] other than the one it showed over. */
  fun onAppWindowShown(packageName: CharSequence?) {
    if (isShowing && ClipboardHistoryOverlay.closesFor(packageName, openedOver, service.packageName)) {
      LogUtils.d(TAG, "Closing app search for a window of %s", packageName)
      dismiss()
    }
  }

  /** Closes the window when the screen is touched. */
  fun onTouchInteractionStart() {
    cancel()
  }

  /** Closes the window without opening an app, and says so. */
  fun cancel() {
    if (!isShowing) return
    dismiss()
    pipeline.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.speech(
          service.getString(R.string.keyboard_app_closed),
          AppNameSearch.speakOptions(SpeechController.QUEUE_MODE_INTERRUPT),
        )
        .sound(R.raw.chime_down),
    )
  }

  /** Closes the window without any feedback, such as before an app opens or when SandFly pauses. */
  fun dismiss() {
    val view = root ?: return
    root = null
    field = null
    found = null
    openedOver = null
    search.stop()
    try {
      service.getSystemService(WindowManager::class.java)?.removeViewImmediate(view)
    } catch (e: IllegalArgumentException) {
      LogUtils.w(TAG, "App search window was not attached: %s", e)
    }
  }

  fun shutdown() {
    dismiss()
    takenKeys.clear()
    search.shutdown()
  }

  private fun perform(key: Key) {
    if (key == Key.Close) {
      cancel()
      return
    }
    if (key == Key.Ignore) return
    // In the order typed, once the apps are read.
    search.whenLoaded {
      if (!isShowing) return@whenLoaded
      when (key) {
        is Key.Letter -> type(key.char)
        Key.Delete -> deleteLetter()
        Key.Previous -> search.nextApp(forward = false)
        Key.Next -> search.nextApp()
        Key.Open -> search.open()
        else -> {}
      }
      render()
    }
  }

  private fun type(char: Char) {
    if (search.letters.length >= MAX_LETTERS) return
    search.find(listOf(search.letters + char), echo = char.toString())
  }

  private fun deleteLetter() {
    val letters = search.letters
    if (letters.isEmpty()) {
      speak(service.getString(R.string.handwriting_empty))
      return
    }
    search.shorten(letters.dropLast(1))
    speak(service.getString(R.string.template_text_removed, letters.last().toString()))
  }

  /** Shows the letters and the app found. */
  private fun render() {
    val field = field ?: return
    val found = found ?: return
    if (field.text.toString() != search.letters) field.setText(search.letters)
    val app = search.app
    found.text =
      when {
        app != null ->
          service.getString(R.string.handwriting_alternative, app.label, search.position, search.count)
        search.letters.isEmpty() -> ""
        else -> service.getString(R.string.app_search_no_apps)
      }
  }

  private fun addWindow(): Boolean {
    val context = ContextThemeWrapper(service, R.style.SandFlySettings)
    val padding = dp(context, PADDING_DP)
    val prompt = service.getString(R.string.keyboard_app_prompt)
    val content =
      LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(padding, padding, padding, padding)
        setBackgroundColor(themeColor(context, android.R.attr.colorBackground))
        // SandFly speaks what the window shows; the window is for people looking at the screen.
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
      }
    val newField =
      EditText(context).apply {
        hint = prompt
        isFocusable = false
        isCursorVisible = false
        keyListener = null
        setSingleLine()
      }
    val newFound =
      TextView(context).apply { setTextAppearance(android.R.style.TextAppearance_Material_Body1) }
    content.addView(newField)
    content.addView(newFound)
    // Clear of the status bar and the display cutout.
    ViewCompat.setOnApplyWindowInsetsListener(content) { view, insets ->
      val bars =
        insets.getInsets(
          WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
      view.setPadding(padding + bars.left, padding + bars.top, padding + bars.right, padding)
      insets
    }
    val params =
      WindowManager.LayoutParams().apply {
        type = WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
        format = PixelFormat.TRANSLUCENT
        // SandFly takes the keys, so the window needs no input focus; touches go to the screen.
        flags =
          WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        width = WindowManager.LayoutParams.MATCH_PARENT
        height = WindowManager.LayoutParams.WRAP_CONTENT
        gravity = Gravity.TOP
        title = prompt
      }
    try {
      service.getSystemService(WindowManager::class.java).addView(content, params)
    } catch (e: RuntimeException) {
      LogUtils.e(TAG, "Could not show app search: %s", e)
      return false
    }
    root = content
    field = newField
    found = newFound
    return true
  }

  private fun speak(text: String) {
    pipeline.returnFeedback(
      EVENT_ID_UNTRACKED,
      Feedback.speech(text, AppNameSearch.speakOptions(SpeechController.QUEUE_MODE_INTERRUPT)),
    )
  }

  companion object {
    private const val TAG = "KeyboardAppSearch"
    private const val MAX_LETTERS = 100
    private const val PADDING_DP = 16

    /**
     * What the key [keyCode], which types [unicodeChar] (0 for none), does while the window shows.
     * [withShortcutKey] is whether Ctrl, Meta, Left Alt or the SandFly key is held, or the key is
     * the SandFly key; [isSystemKey] is whether it is a key Android handles, such as a volume key.
     */
    @JvmStatic
    fun classify(keyCode: Int, unicodeChar: Int, withShortcutKey: Boolean, isSystemKey: Boolean): Key =
      when {
        KeyEvent.isModifierKey(keyCode) -> Key.Pass
        keyCode == KeyEvent.KEYCODE_BACK -> Key.Close
        withShortcutKey -> Key.Pass
        keyCode == KeyEvent.KEYCODE_ESCAPE -> Key.Close
        isSystemKey -> Key.Pass
        keyCode == KeyEvent.KEYCODE_DPAD_UP -> Key.Previous
        keyCode == KeyEvent.KEYCODE_DPAD_DOWN -> Key.Next
        keyCode == KeyEvent.KEYCODE_ENTER ||
          keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER ||
          keyCode == KeyEvent.KEYCODE_DPAD_CENTER -> Key.Open
        keyCode == KeyEvent.KEYCODE_DEL -> Key.Delete
        // Accents typed with a dead key don't count: names are compared without them.
        unicodeChar != 0 &&
          (unicodeChar and KeyCharacterMap.COMBINING_ACCENT) == 0 &&
          Character.isLetterOrDigit(unicodeChar) -> Key.Letter(unicodeChar.toChar())
        else -> Key.Ignore
      }

    private fun themeColor(context: Context, attr: Int): Int {
      val value = TypedValue()
      context.theme.resolveAttribute(attr, value, true)
      return value.data
    }

    private fun dp(context: Context, value: Int): Int =
      TypedValue.applyDimension(
          TypedValue.COMPLEX_UNIT_DIP,
          value.toFloat(),
          context.resources.displayMetrics,
        )
        .toInt()
  }
}
