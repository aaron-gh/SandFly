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

package io.github.aaron_gh.sandfly.screenreader.soundthemes

import android.accessibilityservice.AccessibilityService
import android.app.Dialog
import android.content.Context
import android.content.res.Resources
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.AccessibilityEventListener
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils
import io.github.aaron_gh.sandfly.utils.ClassLoadingCache
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.Performance.EventId

/**
 * Plays the [EventSounds] of typing, and of dialogs and pop-ups opening and pop-ups closing, from
 * the events of apps. Each event returns at once while its sounds have no file.
 *
 * Typing sounds play for every keyboard, on-screen or not, but the braille keyboard, which has
 * typing sounds of its own. With Typing > Typing sounds on, a character typed or deleted while an
 * on-screen keyboard shows plays the braille keyboard's typing sound where the theme gives none.
 *
 * A dialog is told by the class the app names in its window state event, such as
 * android.app.AlertDialog. The window of an on-screen keyboard is a Dialog subclass, but
 * plays Keyboard opened, not Dialog opened. A pop-up is a new window with Android's title for a
 * pop-up window, which every android.widget.PopupWindow has, such as a pop-up menu or a drop-down
 * list, or a window state event whose class names a pop-up, such as the options of an app on the
 * home screen. Its window state event names only android.widget.FrameLayout. A pop-up has closed
 * when its window goes.
 */
class EventSoundsMonitor
@VisibleForTesting
internal constructor(
  private val context: Context,
  /** The title of the window with an ID, or null. */
  private val windowTitle: (Int) -> CharSequence?,
  /** The package of the content of the window with an ID, or null. */
  private val windowPackage: (Int) -> CharSequence?,
  /** Whether an on-screen keyboard shows. */
  private val keyboardShown: () -> Boolean = { false },
  /** The raw resource of SandFly's sound with a name, or 0 when there is none, as on watches. */
  private val ownSound: (String) -> Int = { 0 },
) : AccessibilityEventListener {
  constructor(
    service: AccessibilityService
  ) : this(
    service,
    { id -> windowOf(service, id)?.title },
    { id -> windowOf(service, id)?.root?.packageName },
    { AccessibilityServiceCompatUtils.isInputWindowOnScreen(service) },
    ownSoundsOf(service),
  )

  /** The window of the last dialog that played its sound, and when, so that it plays once. */
  private var dialogWindow = NO_WINDOW
  private var dialogAt = 0L

  /** The window of the pop-up that played its sound, until it closes, and when it opened. */
  private var popupWindow = NO_WINDOW
  private var popupAt = 0L

  override fun getEventTypes(): Int =
    AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED or
      AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
      AccessibilityEvent.TYPE_WINDOWS_CHANGED

  override fun onAccessibilityEvent(event: AccessibilityEvent, eventId: EventId?) {
    when (event.eventType) {
      AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED -> onTextChanged(event)
      AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> onWindowStateChanged(event)
      AccessibilityEvent.TYPE_WINDOWS_CHANGED -> onWindowsChanged(event)
    }
  }

  private fun onTextChanged(event: AccessibilityEvent) {
    val keyboardSounds = keyboardTypingSounds()
    if (!keyboardSounds && !EventSounds.anySet(*EventSounds.TYPING_IDS)) return
    // SandFly's own edit, such as Cut, played its own sound.
    if (EventSounds.takeEdit(SystemClock.uptimeMillis())) return
    if (EventSounds.brailleKeyboardCurrent(context)) return
    val sound =
      EventSounds.typingSound(
        event.beforeText,
        event.text.firstOrNull(),
        event.fromIndex,
        event.removedCount,
        event.addedCount,
        event.isPassword,
      )
    if (sound == 0) return
    if (EventSounds.isSet(sound)) {
      EventSounds.play(sound)
      return
    }
    if (!keyboardSounds || !keyboardShown()) return
    val name = EventSounds.keyboardTypingSoundName(sound) ?: return
    EventSounds.playOwn(ownSound(name))
  }

  /** Whether Typing > Typing sounds is on. */
  private fun keyboardTypingSounds(): Boolean =
    SharedPreferencesUtils.getBooleanPref(
      SharedPreferencesUtils.getSharedPreferences(context),
      context.resources,
      R.string.pref_keyboard_typing_sounds_key,
      R.bool.pref_keyboard_typing_sounds_default,
    )

  private fun onWindowStateChanged(event: AccessibilityEvent) {
    // A change inside a window, such as its title, isn't a new window.
    if (event.contentChangeTypes != AccessibilityEvent.CONTENT_CHANGE_TYPE_UNDEFINED) return
    val dialog = EventSounds.isSet(R.id.dialog_opened)
    val popup = EventSounds.isSet(R.id.popup_opened) || EventSounds.isSet(R.id.popup_closed)
    if (!dialog && !popup) return
    val className = event.className?.toString() ?: return
    val window = event.windowId
    val now = SystemClock.uptimeMillis()
    when (kindOf(className)) {
      Kind.POPUP -> {
        if (!popup || isRepeat(window, popupWindow, popupAt, now)) return
        popupWindow = window
        popupAt = now
        EventSounds.playWindowSound(R.id.popup_opened)
      }
      Kind.DIALOG -> {
        if (!dialog || isRepeat(window, dialogWindow, dialogAt, now)) return
        dialogWindow = window
        dialogAt = now
        EventSounds.playWindowSound(R.id.dialog_opened)
      }
      Kind.OTHER -> {}
    }
  }

  private fun onWindowsChanged(event: AccessibilityEvent) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
    val window = event.windowId
    if (window == NO_WINDOW) return
    if (event.windowChanges and AccessibilityEvent.WINDOWS_CHANGE_ADDED != 0) {
      onWindowAdded(window)
    }
    if (event.windowChanges and AccessibilityEvent.WINDOWS_CHANGE_REMOVED == 0) return
    if (window == dialogWindow) dialogWindow = NO_WINDOW
    if (window == popupWindow) {
      popupWindow = NO_WINDOW
      EventSounds.playWindowSound(R.id.popup_closed)
    }
  }

  /** Plays Pop-up opened for a new [window] that is a pop-up window of an app. */
  private fun onWindowAdded(window: Int) {
    if (!EventSounds.isSet(R.id.popup_opened) && !EventSounds.isSet(R.id.popup_closed)) return
    if (!isPopupTitle(windowTitle(window), popupWindowTitle())) return
    // Pop-ups of the on-screen keyboard, such as the characters of a held key, are part of typing.
    val packageName = windowPackage(window)?.toString()
    if (packageName != null && packageName == keyboardPackage()) return
    val now = SystemClock.uptimeMillis()
    if (isRepeat(window, popupWindow, popupAt, now)) return
    popupWindow = window
    popupAt = now
    EventSounds.playWindowSound(R.id.popup_opened)
  }

  /** The package of the on-screen keyboard in use, or null. */
  private fun keyboardPackage(): String? =
    Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
      ?.substringBefore('/')

  /**
   * Whether a window state event of [window] is the window that already played its sound: the
   * same window as [last], which played at [at], and not a new pop-up or dialog in a window that
   * stays, such as a launcher's.
   */
  private fun isRepeat(window: Int, last: Int, at: Long, now: Long): Boolean =
    window != NO_WINDOW && window == last && now - at < SAME_WINDOW_MS

  @VisibleForTesting
  internal enum class Kind {
    DIALOG,
    POPUP,
    OTHER,
  }

  internal companion object {
    private const val NO_WINDOW = -1

    /**
     * Finds SandFly's sounds by name, once each: the braille keyboard's typing sounds are in a
     * module whose R class this one can't see, and only on phones. Used on the main thread.
     */
    @Suppress("DiscouragedApi") // The braille module's R class isn't visible here.
    private fun ownSoundsOf(context: Context): (String) -> Int {
      val ids = HashMap<String, Int>()
      return { name ->
        ids.getOrPut(name) { context.resources.getIdentifier(name, "raw", context.packageName) }
      }
    }

    // A window state event of a window that played its sound this recently is the same window.
    private const val SAME_WINDOW_MS = 1_000L
    // The window of every on-screen keyboard, a subclass of Dialog.
    private const val IME_WINDOW_CLASS = "android.inputmethodservice.SoftInputWindow"
    // Android's title for a pop-up window, in English.
    private const val POPUP_WINDOW_TITLE_ENGLISH = "Popup Window"

    /** The ID of Android's title for a pop-up window, or 0. */
    private val popupWindowTitleId: Int by lazy {
      @Suppress("DiscouragedApi") // Android's own string, which has no public ID.
      Resources.getSystem().getIdentifier("popup_window_default_title", "string", "android")
    }

    /** Android's title for a pop-up window, in the device's language, or null. */
    private fun popupWindowTitle(): String? =
      runCatching {
          popupWindowTitleId.takeIf { it != 0 }?.let { Resources.getSystem().getString(it) }
        }
        .getOrNull()

    /**
     * Whether a window [title] is the one Android gives every pop-up window, [popupTitle] in the
     * device's language, or in English for an app in another language.
     */
    @VisibleForTesting
    internal fun isPopupTitle(title: CharSequence?, popupTitle: String?): Boolean {
      if (title.isNullOrEmpty()) return false
      val text = title.toString()
      return text == POPUP_WINDOW_TITLE_ENGLISH || (!popupTitle.isNullOrEmpty() && text == popupTitle)
    }

    private fun windowOf(service: AccessibilityService, id: Int) =
      AccessibilityServiceCompatUtils.getWindows(service).firstOrNull { it.id == id }

    /**
     * Whether the window of a window state event, by the class the app names, is a pop-up, such as
     * a pop-up menu, a drop-down list or the options of an app on the home screen, or a dialog.
     */
    @VisibleForTesting
    internal fun kindOf(className: String): Kind =
      when {
        className.contains("Popup") -> Kind.POPUP
        className == IME_WINDOW_CLASS -> Kind.OTHER
        className.endsWith("Dialog") ||
          ClassLoadingCache.checkInstanceOf(className, Dialog::class.java) -> Kind.DIALOG
        else -> Kind.OTHER
      }
  }
}
