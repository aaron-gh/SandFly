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
package io.github.aaron_gh.sandfly.screenreader.report

import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils
import io.github.aaron_gh.sandfly.utils.AccessibilityServiceCompatUtils
import io.github.aaron_gh.sandfly.utils.Performance
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The last notes of one kind for problem reports, whatever the log level, kept in memory only. A
 * note the same as the one before it counts as a repeat of it, so a check that runs on every event
 * fills one line.
 */
class ReportNotes(@get:VisibleForTesting internal val maxEntries: Int) {
  private class Entry(val time: String, val text: String, var repeats: Int = 0)

  private val entries = ArrayDeque<Entry>()

  fun add(text: String) {
    synchronized(entries) {
      val last = entries.lastOrNull()
      if (last != null && last.text == text) {
        last.repeats++
        return
      }
      val time = SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.ROOT).format(Date())
      entries.addLast(Entry(time, text))
      while (entries.size > maxEntries) entries.removeFirst()
    }
  }

  /** The notes, oldest first, or null if there are none. */
  fun read(): String? =
    synchronized(entries) {
      if (entries.isEmpty()) null
      else
        entries.joinToString("\n") {
          "${it.time} ${it.text}" + if (it.repeats > 0) " (${it.repeats + 1} times)" else ""
        }
    }

  @VisibleForTesting
  fun clear() {
    synchronized(entries) { entries.clear() }
  }

  companion object {
    private const val MAX_ENTRIES = 40

    /** A change and its speech take two notes or more. */
    private const val TYPING_ENTRIES = 60

    /**
     * Whether a list item activated before Back was kept and focused again after it, and why not.
     */
    @JvmField val focusAfterBack = ReportNotes(MAX_ENTRIES)

    /**
     * Each activation and long press of the focused item: the class and package of the item, how
     * SandFly sent it, such as with the item's click action or Android's tap on the focus, and
     * whether it was taken. Notes name no texts.
     */
    @JvmField val activation = ReportNotes(MAX_ENTRIES)

    /**
     * Each Inspect focused item: its source, the item, whether the item details screen started and
     * was resumed, and SandFly's tasks; see [InspectNotes].
     */
    @JvmField val inspect = ReportNotes(MAX_ENTRIES)

    /** How long the tests of macros' Show in Actions only when conditions took, per item. */
    @JvmField val macroConditions = ReportNotes(MAX_ENTRIES)

    /**
     * Speech that apps cause by themselves: announcements, live regions, window changes, toasts
     * and notifications, with the package and class of the event and the start of the text, so
     * that a report shows which app sent a text whatever the log level.
     */
    @JvmField val appSpeech = ReportNotes(MAX_APP_SPEECH_ENTRIES)

    private const val MAX_APP_SPEECH_ENTRIES = 60

    /** How much of a text an [appSpeech] note keeps. */
    @VisibleForTesting internal const val MAX_APP_SPEECH_TEXT = 40

    /**
     * An [appSpeech] note: what [kind] of speech it is, the [packageName] and [className] of the
     * event, its [windowId], the package of its [sourcePackage] node when it differs, whether it
     * was [leftOut], and the start of [text].
     */
    @JvmStatic
    fun appSpeechNote(
      kind: String,
      packageName: CharSequence?,
      className: CharSequence?,
      windowId: Int,
      sourcePackage: CharSequence?,
      leftOut: Boolean,
      text: CharSequence?,
    ): String {
      val note = StringBuilder(kind).append(" from ").append(packageName ?: "no package")
      if (className != null) note.append(", class ").append(className)
      if (windowId != -1) note.append(", window ").append(windowId)
      if (sourcePackage != null && sourcePackage.toString() != packageName?.toString()) {
        note.append(", item in ").append(sourcePackage)
      }
      note.append(if (leftOut) ", left out: " else ", spoken: ")
      val whole = text?.toString().orEmpty().replace('\n', ' ')
      note
        .append('"')
        .append(
          if (whole.length > MAX_APP_SPEECH_TEXT) whole.take(MAX_APP_SPEECH_TEXT) + "…" else whole
        )
        .append('"')
      return note.toString()
    }
    /**
     * Each Rewind and Fast forward: the app shown, the media session used and its playback state,
     * and whether the session or the media key did it.
     */
    @JvmField val mediaCommands = ReportNotes(MAX_ENTRIES)

    /** What played and recorded, each time that changed; see [AudioNotes]. */
    @JvmField val audio = ReportNotes(MAX_AUDIO_ENTRIES)

    // Players start and stop with each utterance, so the audio notes need more lines.
    private const val MAX_AUDIO_ENTRIES = 100

    /**
     * Each step of Audio output routing: the keep-alive track started and stopped, the
     * communication device set, cleared or changed by Android, outputs added and removed, calls and
     * voice input that routing stops for, and the routing state on each screen change. On some
     * phones logcat keeps only the last seconds of SandFly's lines.
     */
    @JvmField val audioOutput = ReportNotes(MAX_AUDIO_OUTPUT_ENTRIES)

    private const val MAX_AUDIO_OUTPUT_ENTRIES = 60

    /**
     * Typing from Gboard's popup of alternative characters, and Gboard's announcements during
     * touches.
     */
    @JvmField val gboardPopup = ReportNotes(MAX_ENTRIES)

    /**
     * Each change of the touch exploration passthrough region SandFly gives Android, where touches
     * go to apps without touch exploration or gestures, and what Android reports about its
     * navigation when the Gestures screen opens on a phone whose gesture navigation SandFly doesn't
     * recognize, and taps on navigation bar buttons that take touches directly that weren't said.
     */
    @JvmField val passthrough = ReportNotes(MAX_ENTRIES)

    /**
     * Each touch at an edge with an edge menu: whether the menu was used, and whether the touch
     * ended on an item. Touches that don't reach SandFly leave no note.
     */
    @JvmField val edgeMenu = ReportNotes(MAX_ENTRIES)

    /**
     * Each time one message blocked the main thread for 100 ms or more, and what it was doing then,
     * as the log itself often doesn't reach back to it. Only while debug logging is on.
     */
    @JvmField val shortStalls = ReportNotes(MAX_ENTRIES)

    /**
     * Each press of the send button next to a field by the braille keyboard's submit gesture, and
     * what the field's window had when there was none.
     */
    @JvmField val sendButton = ReportNotes(MAX_ENTRIES)

    /**
     * Each scroll that SandFly makes, such as for a swipe past the end of a list or to show an
     * item: the action, the scrolled view by its class, view ID and app, and why. Without text.
     */
    @JvmField val scrolls = ReportNotes(MAX_ENTRIES)

    /** [node] by its class, view ID and app, without its text, for the notes. */
    @JvmStatic
    fun nodeName(node: AccessibilityNodeInfoCompat?): String {
      if (node == null) return "none"
      val name = StringBuilder(node.className?.toString()?.substringAfterLast('.') ?: "view")
      node.viewIdResourceName?.let { name.append(' ').append(it.substringAfter(":id/")) }
      node.packageName?.let { name.append(" in ").append(it) }
      return name.toString()
    }

    /**
     * Each time the screen turns off: what SandFly was speaking, whether that speech keeps the
     * screen on, whether it was reading continuously and whether the window that keeps the screen
     * on was shown, as screen off stops speech.
     */
    @JvmField val screenOff = ReportNotes(MAX_ENTRIES)

    /**
     * Each time the alarm of the time announcements is set and goes off: the time it is set for,
     * whether it is exact, how late it went off and the screen, Doze, Battery Saver and standby
     * state then, as logcat doesn't keep the lines until the report on some phones.
     */
    @JvmField val clockAlarms = ReportNotes(MAX_ENTRIES)

    /**
     * A [screenOff] note. [source] is what caused the speech, as [speechSource] names it, or null
     * when nothing was spoken; [flags] are its feedback flags, [textLength] the length of its text
     * and [queuedMs] how long ago it was queued. [screenKeptOn] is from KeepScreenOn.describe.
     */
    @JvmStatic
    fun screenOffNote(
      source: String?,
      flags: String?,
      textLength: Int,
      queuedMs: Long,
      reading: Boolean,
      screenKeptOn: String,
    ): String {
      val note = StringBuilder("Screen off. Speech: ")
      if (source == null) {
        note.append("none")
      } else {
        note
          .append(source)
          .append(", ")
          .append(textLength)
          .append(" characters, queued ")
          .append(String.format(Locale.ROOT, "%.1f s", queuedMs.coerceAtLeast(0) / 1000.0))
          .append(" before, flags: ")
          .append(if (flags.isNullOrEmpty()) "none" else flags)
      }
      note
        .append(". Continuous reading: ")
        .append(if (reading) "on" else "off")
        .append(". Screen: ")
        .append(screenKeptOn)
      return note.toString()
    }

    /** The event that caused speech, such as TYPE_VIEW_ACCESSIBILITY_FOCUSED or a gesture. */
    @JvmStatic
    fun speechSource(eventId: EventId?): String {
      if (eventId == null) return "no event"
      return when (eventId.eventType) {
        Performance.EVENT_TYPE_ACCESSIBILITY ->
          AccessibilityEventUtils.typeToString(eventId.eventSubtype)
        Performance.EVENT_TYPE_GESTURE ->
          AccessibilityServiceCompatUtils.gestureIdToString(eventId.eventSubtype)
        else ->
          Performance.EVENT_TYPE_NAMES.getOrNull(eventId.eventType)
            ?: "event type ${eventId.eventType}"
      }
    }

    /**
     * The keymap each keyboard shortcut dialog opens for, and each key pressed in it, with what it
     * did and what the dialog shows after it. Keys that Android or another app takes don't reach
     * the dialog and are missing.
     */
    @JvmField val shortcutDialog = ReportNotes(MAX_ENTRIES)

    /**
     * Each try in the gesture trainer: the gesture, whether it was recognized, the findings and
     * measures, and each finger's path, time down and largest contact, with touches that Android
     * cancelled marked.
     */
    @JvmField val gestureTrainer = ReportNotes(MAX_ENTRIES)

    /**
     * Each move through text with a reading control and the app's text events after it; see
     * [TextMoveNotes].
     */
    @JvmField val textMoves = ReportNotes(MAX_TEXT_MOVE_ENTRIES)

    /**
     * What the search fields of settings screens did: each change of the field's text, with its
     * length and the Unicode types of characters that aren't letters, digits or spaces but not the
     * text, the Search key, input focus, the searches made again and why, and what the list shows
     * then.
     */
    @JvmField val searchField = ReportNotes(MAX_SEARCH_FIELD_ENTRIES)

    // Each letter typed is a note, and another for the results.
    private const val MAX_SEARCH_FIELD_ENTRIES = 60

    /**
     * Each proofreading check with the downloaded dictionary that took 100 ms or more on the main
     * thread: how long, and the text's numbers of characters, words and misspelled words.
     */
    @JvmField val proofreading = ReportNotes(MAX_ENTRIES)

    /**
     * Each text change in another app's field and the speech queued shortly after it, see
     * [TypingNotes].
     */
    @JvmField val typing = ReportNotes(TYPING_ENTRIES)

    // A move by the app is one note for the move and one or two for its events.
    private const val MAX_TEXT_MOVE_ENTRIES = 60

    /**
     * The windows on the screen each time Report a problem was opened from the SandFly menu or by
     * its command, with the number of items in the apps' windows; see [WindowNotes].
     */
    @JvmField val windows = ReportNotes(MAX_WINDOW_ENTRIES)

    // Each note has a line for every window.
    private const val MAX_WINDOW_ENTRIES = 10

    /**
     * Touch ends that the main thread handled late and hovers that took long to focus their item;
     * see [LateInputNotes].
     */
    @JvmField val lateInput = ReportNotes(MAX_ENTRIES)

    /**
     * Each step of an update: the build a check found, the address downloaded, the end of the
     * download, each install session with the status and message Android gave it, and hand-offs to
     * the system installer. Logcat may drop these lines before a report reads it.
     */
    @JvmField val updates = ReportNotes(MAX_ENTRIES)

    /**
     * Each call notification, without its text: whether it is an incoming call, whether the caller
     * was announced and why not, the volume the caller was said at and how the speech ended, and
     * each call state change. SandFly's debug lines are left out of the log unless debug logging is
     * on, and the log of a report sent after a call often no longer reaches back to the call.
     */
    @JvmField val calls = ReportNotes(MAX_ENTRIES)

    /**
     * Automatic translation, without texts: its settings when they change, and for each utterance
     * the language found, why it was left untranslated, or the service's result.
     */
    @JvmField val translation = ReportNotes(MAX_TRANSLATION_ENTRIES)

    private const val MAX_TRANSLATION_ENTRIES = 60

    /**
     * A [shortcutDialog] note for the key down of [keyName] with [metaState], from SandFly's
     * accessibility service or the dialog's window, whether the dialog [taken] it, and the shortcut
     * [shown] and the [error] shown after it.
     */
    @JvmStatic
    fun shortcutKeyNote(
      keyName: String,
      metaState: Int,
      fromService: Boolean,
      taken: Boolean,
      shown: CharSequence?,
      error: CharSequence?,
    ): String {
      val note =
        StringBuilder(keyName)
          .append(", meta 0x")
          .append(Integer.toHexString(metaState))
          .append(if (fromService) ", from SandFly" else ", from the dialog")
          .append(if (taken) ", taken" else ", passed on")
          .append(", shows \"")
          .append(shown ?: "")
          .append('"')
      if (!error.isNullOrEmpty()) note.append(", error \"").append(error).append('"')
      return note.toString()
    }
  }
}
