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

import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils
import io.github.aaron_gh.sandfly.utils.PackageManagerUtils
import io.github.aaron_gh.sandfly.utils.Performance
import io.github.aaron_gh.sandfly.utils.Performance.EventId
import io.github.aaron_gh.sandfly.utils.input.TextEventInterpreter
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem
import io.github.aaron_gh.sandfly.utils.output.SpeechController
import io.github.aaron_gh.sandfly.utils.output.SpeechHistory

/**
 * Notes for [ReportNotes.typing]: each text change in another app's field, with its indices,
 * counts and lengths and what the text event interpreter made of it, and each utterance SandFly
 * queues in the [SPEECH_WINDOW_MS] after one, with the event it is for. Typing in SandFly's own
 * fields, such as the report form, is left out.
 *
 * Speech is quoted only when it is short, no password field has focus, and it is not part of the
 * field's text before or after the change, such as text that an app's hint, label or keyboard adds
 * to what is said; otherwise only its length is given (#1101, #1113).
 */
object TypingNotes {
  /** How long after a text change the speech queued is noted. */
  @VisibleForTesting internal const val SPEECH_WINDOW_MS = 2000L

  /** The longest speech quoted. */
  @VisibleForTesting internal const val MAX_QUOTED = 40

  /** How many events of the window are kept to name the event an utterance is for. */
  private const val MAX_SOURCES = 20

  private const val NEVER = Long.MIN_VALUE / 2

  @Volatile private var lastChangeTime = NEVER

  /** The text of the field before and after the last change. */
  @Volatile private var fieldTexts: List<String> = emptyList()

  /** The package and class of the events of the window, by event ID, oldest first. */
  private val sources = LinkedHashMap<EventId, String>()

  /** Notes each text change event the interpreter gets, and what it made of it. */
  @JvmField
  val observer =
    TextEventInterpreter.MoveEventObserver { event, interpretation, dropReason ->
      onTextChange(
        event,
        if (dropReason != null) "dropped, $dropReason"
        else TextMoveNotes.outcomeOf(interpretation),
      )
    }

  /** Notes each utterance queued shortly after a text change. */
  @JvmField
  val speechListener =
    object : SpeechController.SpeechControllerListener {
      override fun onUtteranceQueued(utterance: FeedbackItem) {
        onSpeech(utterance.eventId, utterance.aggregateText, SpeechHistory.isPasswordFocused())
      }

      override fun onUtteranceStarted(utterance: FeedbackItem) {}

      override fun onUtteranceCompleted(utteranceIndex: Int, status: Int) {}
    }

  /** Notes text change [event] and [outcome], unless it is from SandFly's own app. */
  @JvmStatic
  fun onTextChange(event: AccessibilityEvent, outcome: String) {
    if (event.eventType != AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) return
    if (PackageManagerUtils.isSandFlyPackage(event.packageName)) {
      lastChangeTime = NEVER
      fieldTexts = emptyList()
      return
    }
    lastChangeTime = SystemClock.uptimeMillis()
    fieldTexts =
      (listOf(event.beforeText) + event.text).mapNotNull { it?.toString() }.filter {
        it.isNotEmpty()
      }
    ReportNotes.typing.add(
      changeNote(
        event.packageName,
        event.className,
        event.fromIndex,
        event.removedCount,
        event.addedCount,
        event.beforeText?.length ?: -1,
        event.text.size,
        event.text.sumOf { it?.length ?: 0 },
        event.contentDescription?.length ?: 0,
        event.isPassword,
        outcome,
      )
    )
  }

  /**
   * Keeps the package and class of [event] by [eventId] while speech after a text change is noted,
   * so that the speech for it can name them. Reads nothing from the app.
   */
  @JvmStatic
  fun onEvent(event: AccessibilityEvent, eventId: EventId?) {
    if (eventId == null) return
    if (
      event.eventType != AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED &&
        !isInWindow(SystemClock.uptimeMillis(), lastChangeTime)
    ) {
      return
    }
    val source = StringBuilder(event.packageName ?: "no package")
    source.append(", class ").append(event.className ?: "none")
    if (event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
      source.append(", content change types ").append(event.contentChangeTypes)
    }
    synchronized(sources) {
      sources[eventId] = source.toString()
      while (sources.size > MAX_SOURCES) sources.remove(sources.keys.first())
    }
  }

  /** Notes [text], queued for [eventId], if a text change was shortly before. */
  @JvmStatic
  fun onSpeech(eventId: EventId?, text: CharSequence?, passwordFocused: Boolean) {
    val now = SystemClock.uptimeMillis()
    if (!isInWindow(now, lastChangeTime)) return
    val source = eventId?.let { synchronized(sources) { sources[it] } }
    ReportNotes.typing.add(
      speechNote(
        now - lastChangeTime,
        eventId?.let(::eventName),
        source,
        text?.toString().orEmpty(),
        fieldTexts,
        passwordFocused,
      )
    )
  }

  @VisibleForTesting
  internal fun isInWindow(now: Long, changeTime: Long): Boolean =
    now - changeTime in 0..SPEECH_WINDOW_MS

  @VisibleForTesting
  internal fun changeNote(
    packageName: CharSequence?,
    className: CharSequence?,
    fromIndex: Int,
    removedCount: Int,
    addedCount: Int,
    beforeLength: Int,
    textItems: Int,
    textLength: Int,
    descriptionLength: Int,
    password: Boolean,
    outcome: String,
  ): String {
    val note =
      StringBuilder("Text change from ")
        .append(packageName ?: "no package")
        .append(", class ")
        .append(className ?: "none")
        .append(", from ")
        .append(fromIndex)
        .append(", removed ")
        .append(removedCount)
        .append(", added ")
        .append(addedCount)
        .append(", before ")
        .append(if (beforeLength < 0) "none" else beforeLength.toString())
        .append(", text ")
        .append(textLength)
        .append(" in ")
        .append(textItems)
        .append(if (textItems == 1) " item" else " items")
        .append(", description ")
        .append(descriptionLength)
    if (password) note.append(", password")
    return note.append(": ").append(outcome).toString()
  }

  /**
   * The note of [text], queued [delay] ms after a text change of a field whose texts were
   * [fieldTexts], for event [event] from [source]. [text] is quoted as [TypingNotes] says.
   */
  @VisibleForTesting
  internal fun speechNote(
    delay: Long,
    event: String?,
    source: String?,
    text: String,
    fieldTexts: List<String>,
    passwordFocused: Boolean,
  ): String {
    val note = StringBuilder("Said ").append(delay).append(" ms after it, for ")
    note.append(event ?: "no event")
    if (source != null) note.append(" from ").append(source)
    note.append(": ")
    val trimmed = text.trim()
    val inField = fieldTexts.any { it.contains(trimmed, ignoreCase = true) }
    when {
      trimmed.isEmpty() -> note.append("nothing")
      passwordFocused -> note.append(length(trimmed)).append(", password focused")
      inField -> note.append(length(trimmed)).append(", in the field's text")
      trimmed.length > MAX_QUOTED -> note.append(length(trimmed))
      else -> note.append('"').append(trimmed).append('"')
    }
    return note.toString()
  }

  private fun length(text: String): String =
    if (text.length == 1) "1 character" else "${text.length} characters"

  /** The type of [eventId], such as TYPE_VIEW_TEXT_CHANGED or a gesture. */
  private fun eventName(eventId: EventId): String =
    if (eventId.eventType == Performance.EVENT_TYPE_ACCESSIBILITY) {
      AccessibilityEventUtils.typeToString(eventId.eventSubtype)
    } else {
      eventId.toString().substringBefore(" displayId:")
    }

  @VisibleForTesting
  internal fun reset() {
    lastChangeTime = NEVER
    fieldTexts = emptyList()
    synchronized(sources) { sources.clear() }
  }
}
