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
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.LocalTraversalOrder
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils
import io.github.aaron_gh.sandfly.utils.input.TextEventInterpretation
import io.github.aaron_gh.sandfly.utils.input.TextEventInterpreter

/**
 * Notes for [ReportNotes.textMoves]: each move through text with a reading control, such as
 * Characters or Words, the item it was tried on and who moved, and the app's text events that
 * follow it with what SandFly made of them. Notes give lengths, not texts. Selection events are
 * noted only shortly after a move, so typing doesn't fill the notes.
 */
object TextMoveNotes {
  /** How long after a move the app's selection events are noted. */
  @VisibleForTesting internal const val SELECTION_EVENT_WINDOW_MS = 2000L

  @Volatile private var lastMoveTime = Long.MIN_VALUE / 2

  /**
   * Notes a try to move [forward] or back by [granularity] through [node], item [index] of
   * [count] items of the focus, made by [mover], such as "SandFly" or "the app", and whether it
   * [moved]. Reads nothing from the app.
   */
  @JvmStatic
  fun noteMove(
    granularity: String,
    forward: Boolean,
    node: AccessibilityNodeInfoCompat,
    index: Int,
    count: Int,
    mover: String,
    moved: Boolean,
  ) {
    lastMoveTime = SystemClock.uptimeMillis()
    ReportNotes.textMoves.add(moveNote(granularity, forward, node, index, count, mover, moved))
  }

  @VisibleForTesting
  internal fun moveNote(
    granularity: String,
    forward: Boolean,
    node: AccessibilityNodeInfoCompat,
    index: Int,
    count: Int,
    mover: String,
    moved: Boolean,
  ): String {
    val note =
      StringBuilder(granularity)
        .append(if (forward) " next" else " previous")
        .append(" by ")
        .append(mover)
        .append(if (moved) ": moved" else ": not moved")
        .append(". Item ")
        .append(index + 1)
        .append(" of ")
        .append(count)
        .append(": ")
    appendNode(note, node)
    return note.toString()
  }

  /** The class, package, granularities, text lengths and states of [node]. */
  private fun appendNode(note: StringBuilder, node: AccessibilityNodeInfoCompat) {
    note
      .append(node.className ?: "no class")
      .append(" in ")
      .append(node.packageName ?: "no package")
      .append(", granularities ")
      .append(node.movementGranularities)
      .append(", text ")
      .append(AccessibilityNodeInfoUtils.getText(node)?.length ?: 0)
      .append(", description ")
      .append(node.contentDescription?.length ?: 0)
    if (node.isEditable) note.append(", editable")
    if (AccessibilityNodeInfoUtils.isTextSelectable(node)) note.append(", selectable")
    if (node.isFocused) note.append(", input focus")
    if (!node.isAccessibilityFocused) note.append(", no accessibility focus")
    if (!node.isVisibleToUser) note.append(", not visible")
    if (WebInterfaceUtils.isWebContainer(node)) note.append(", web")
    if (LocalTraversalOrder.isCompose(node)) note.append(", Compose")
  }

  /**
   * Notes the app's text selection or traversal [event] and [outcome], what SandFly made of it, if
   * it is a traversal event or a selection event soon after a move.
   */
  @JvmStatic
  fun noteAppEvent(event: AccessibilityEvent, outcome: String) {
    if (!isNoted(event.eventType, event.eventTime, lastMoveTime)) return
    ReportNotes.textMoves.add(
      appEventNote(
        event.eventType,
        event.packageName,
        event.className,
        event.movementGranularity,
        event.action,
        event.fromIndex,
        event.toIndex,
        event.itemCount,
        event.text.sumOf { it?.length ?: 0 },
        outcome,
      )
    )
  }

  /** Notes each text selection and traversal event the interpreter gets, and what it made of it. */
  @JvmField
  val observer =
    TextEventInterpreter.MoveEventObserver { event, interpretation, dropReason ->
      noteAppEvent(
        event,
        if (dropReason != null) "dropped, $dropReason"
        else "interpreted as " + outcomeOf(interpretation),
      )
    }

  /**
   * Notes that a text event SandFly kept after its filter was passed on to be spoken, or left out
   * as said before the app moved.
   */
  @JvmStatic
  fun noteKept(interpretation: TextEventInterpreter.Interpretation) {
    noteAppEvent(
      interpretation.event,
      if (interpretation.spokenFirst) "left out, said before the app moved" else "passed on to speak",
    )
  }

  /** What [interpretation] says of an event: its kind, or why it is not spoken. */
  @JvmStatic
  fun outcomeOf(interpretation: TextEventInterpretation?): String =
    when {
      interpretation == null -> "nothing"
      interpretation.event == TextEventInterpretation.CHANGE_INVALID ->
        "not spoken: " + interpretation.reason
      else -> TextEventInterpretation.eventTypeToString(interpretation.event)
    }

  @VisibleForTesting
  internal fun isNoted(eventType: Int, eventTime: Long, moveTime: Long): Boolean =
    when (eventType) {
      AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY -> true
      AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED ->
        eventTime - moveTime in 0..SELECTION_EVENT_WINDOW_MS
      else -> false
    }

  @VisibleForTesting
  internal fun appEventNote(
    eventType: Int,
    packageName: CharSequence?,
    className: CharSequence?,
    granularity: Int,
    action: Int,
    fromIndex: Int,
    toIndex: Int,
    itemCount: Int,
    textLength: Int,
    outcome: String,
  ): String {
    val note =
      StringBuilder(AccessibilityEventUtils.typeToString(eventType))
        .append(" from ")
        .append(packageName ?: "no package")
        .append(", class ")
        .append(className ?: "none")
    if (eventType == AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY) {
      note
        .append(", granularity ")
        .append(granularity)
        .append(
          when (action) {
            AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY -> ", next"
            AccessibilityNodeInfoCompat.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY -> ", previous"
            else -> ", action $action"
          }
        )
    }
    return note
      .append(", ")
      .append(fromIndex)
      .append('-')
      .append(toIndex)
      .append(", item count ")
      .append(itemCount)
      .append(", event text ")
      .append(textLength)
      .append(": ")
      .append(outcome)
      .toString()
  }
}
