/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.math

import android.accessibilityservice.AccessibilityService
import android.view.KeyEvent
import android.view.accessibility.AccessibilityNodeInfo
import io.github.aaron_gh.sandfly.braille.interfaces.BrailleExplorerKeys
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.utils.output.SpeechController
import io.github.aaron_gh.sandfly.utils.Performance
import io.github.aaron_gh.sandfly.utils.chart.Chart
import io.github.aaron_gh.sandfly.utils.chart.ChartNavigator
import io.github.aaron_gh.sandfly.utils.math.MathBrailleParts
import io.github.aaron_gh.sandfly.utils.math.MathNavigator
import io.github.aaron_gh.sandfly.utils.math.MathNode
import io.github.aaron_gh.sandfly.utils.math.PartExplorer
import io.github.aaron_gh.sandfly.utils.math.SequenceNavigator
import io.github.aaron_gh.sandfly.utils.math.NemethWriter
import io.github.aaron_gh.sandfly.utils.math.UebMathWriter
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem

/**
 * The math explorer: moves through the parts of the equation in the focused item, as MathCAT does
 * for NVDA. Swipe right and left move between the items on one level, and past the end of a part
 * out to the level above; swipe down moves into an item, such as a fraction's numerator, swipe up
 * moves back out, and double tap reads the whole equation. A braille display shows the equation
 * with the current part marked by dots 7 and 8. Any other gesture, or focus moving to another
 * item, ends it.
 */
object MathExplorer {
  private var navigator: PartExplorer? = null
  private var source: AccessibilityNodeInfoCompat? = null

  @JvmStatic val isActive: Boolean
    get() = navigator != null

  /** Starts exploring the math of [node]. Returns false, after saying so, when it has none. */
  @JvmStatic
  fun start(service: AccessibilityService, node: AccessibilityNodeInfoCompat?): Boolean {
    val math = node?.let { MathReading.mathOf(it) }
    val sequence = if (math == null) node?.let { MathReading.sequenceOf(it) } else null
    if (node == null || math == null && sequence == null) {
      speak(service.getString(R.string.math_none))
      return false
    }
    val explorer: PartExplorer =
      if (math != null) MathNavigator(service, math) else SequenceNavigator(service, sequence!!)
    begin(node, explorer, service.getString(R.string.math_explorer_started, explorer.speakCurrent()))
    return true
  }

  private var chartImages: ChartImageReader? = null

  /**
   * Starts exploring the chart of [node]: its data, or for an image, the data the AI service for
   * image descriptions reads from it. Returns false, after saying so, when there is none.
   */
  @JvmStatic
  fun startChart(service: AccessibilityService, node: AccessibilityNodeInfoCompat?): Boolean {
    if (node == null) {
      speak(service.getString(R.string.chart_none))
      return false
    }
    ChartReading.chartOf(node)?.let {
      beginChart(service, node, it)
      return true
    }
    if (!ChartReading.isImage(node) && !ChartReading.isAppChart(node)) {
      speak(service.getString(R.string.chart_none))
      return false
    }
    val pipeline = SandFlyService.getInstance()?.feedbackReturner ?: return false
    val reader = chartImages ?: ChartImageReader(service, pipeline) { speak(it) }.also { chartImages = it }
    val target = AccessibilityNodeInfoCompat.obtain(node)
    return reader.read(node) { chart -> beginChart(service, target, chart) }
  }

  /** Explores [chart], given by a script, on the item that has focus. */
  @JvmStatic
  fun exploreChart(service: AccessibilityService, chart: Chart): Boolean {
    val focused =
      try {
        service.findFocus(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY)
      } catch (e: RuntimeException) {
        null
      } ?: return false
    beginChart(service, AccessibilityNodeInfoCompat.wrap(focused), chart)
    return true
  }

  private fun beginChart(service: AccessibilityService, node: AccessibilityNodeInfoCompat, chart: Chart) {
    val explorer = ChartNavigator(service, chart)
    begin(
      node,
      explorer,
      service.getString(R.string.chart_explorer_started, explorer.speakAll()) + ". " + explorer.speakCurrent(),
    )
  }

  private fun begin(node: AccessibilityNodeInfoCompat, explorer: PartExplorer, intro: String) {
    stop()
    BrailleExplorerKeys.start(brailleKeys)
    navigator = explorer
    source = AccessibilityNodeInfoCompat.obtain(node)
    speak(intro)
    showBraille(explorer)
  }

  @JvmStatic
  fun stop() {
    BrailleExplorerKeys.stop(brailleKeys)
    navigator?.stop()
    chartImages?.stop()
    if (navigator != null) SandFlyService.getInstance()?.showMathOnBrailleDisplay(null, null)
    navigator = null
    source = null
  }

  /** The whole equation on the braille display, with the current part marked. */
  /**
   * The equation on the braille display with the current part marked; for a chart or sequence,
   * the current part in words.
   */
  private fun showBraille(explorer: PartExplorer) {
    val service = SandFlyService.getInstance() ?: return
    if (explorer !is MathNavigator) {
      val words = explorer.currentText()
      service.showMathOnBrailleDisplay(words, words)
      return
    }
    val part = explorer.current.node
    service.showMathOnBrailleDisplay(
      NemethWriter.write(explorer.root, part),
      UebMathWriter.write(explorer.root, part),
    )
  }

  /** Handles [gestureId] while exploring. Returns false for gestures it leaves to SandFly. */
  @JvmStatic
  fun onGesture(service: AccessibilityService, gestureId: Int): Boolean {
    if (navigator == null) return false
    val move =
      when (gestureId) {
        AccessibilityService.GESTURE_SWIPE_RIGHT -> Move.NEXT
        AccessibilityService.GESTURE_SWIPE_LEFT -> Move.PREVIOUS
        AccessibilityService.GESTURE_SWIPE_DOWN -> Move.IN
        AccessibilityService.GESTURE_SWIPE_UP -> Move.OUT
        AccessibilityService.GESTURE_DOUBLE_TAP -> Move.ACTIVATE
        else -> {
          stop()
          speak(service.getString(R.string.math_explorer_stopped))
          return false
        }
      }
    return perform(service, move)
  }

  /** The moves the explorer makes, from gestures, keys and braille display commands. */
  private enum class Move {
    NEXT,
    PREVIOUS,
    IN,
    OUT,
    FIRST,
    LAST,
    ACTIVATE,
    WHERE_AM_I,
    CURRENT,
  }

  /** Makes [move] and says it. Returns false, ending the explorer, when focus has left the item. */
  private fun perform(service: AccessibilityService, move: Move, target: MathNode? = null): Boolean {
    val explorer = navigator ?: return false
    if (!stillFocused(service)) {
      stop()
      return false
    }
    val words =
      when (move) {
        Move.NEXT -> explorer.next()
        Move.PREVIOUS -> explorer.previous()
        Move.IN -> explorer.zoomIn()
        Move.OUT -> explorer.zoomOut()
        Move.FIRST -> explorer.first()
        Move.LAST -> explorer.last()
        Move.ACTIVATE -> explorer.activate()
        Move.WHERE_AM_I -> explorer.whereAmI()
        Move.CURRENT ->
          target?.let { (explorer as? MathNavigator)?.moveTo(it) } ?: explorer.speakCurrent()
      }
    if (words.isNotEmpty()) speak(words)
    showBraille(explorer)
    return true
  }

  /** Keys taken on their way down, whose release is taken too. */
  private val takenKeys = HashSet<Int>()

  /**
   * Keys while exploring, as MathCAT takes them in NVDA: Left and Right move between parts, Down
   * moves in and Up out, Home and End go to the first and last part, Enter says where the part
   * is, Space reads it again, Shift+Space does what double tap does, and Escape ends the
   * explorer. Only keys without modifiers, and Shift+Space, are taken.
   */
  @JvmStatic
  fun onKeyEvent(event: KeyEvent): Boolean {
    if (event.action == KeyEvent.ACTION_UP) return takenKeys.remove(event.keyCode)
    if (navigator == null || event.action != KeyEvent.ACTION_DOWN) return false
    val service = SandFlyService.getInstance() ?: return false
    val modifiers =
      event.metaState and
        (KeyEvent.META_SHIFT_MASK or KeyEvent.META_CTRL_MASK or KeyEvent.META_ALT_MASK or KeyEvent.META_META_MASK)
    val shiftOnly = modifiers != 0 && modifiers and KeyEvent.META_SHIFT_MASK == modifiers
    val move =
      when {
        modifiers == 0 ->
          when (event.keyCode) {
            KeyEvent.KEYCODE_DPAD_RIGHT -> Move.NEXT
            KeyEvent.KEYCODE_DPAD_LEFT -> Move.PREVIOUS
            KeyEvent.KEYCODE_DPAD_DOWN -> Move.IN
            KeyEvent.KEYCODE_DPAD_UP -> Move.OUT
            KeyEvent.KEYCODE_MOVE_HOME -> Move.FIRST
            KeyEvent.KEYCODE_MOVE_END -> Move.LAST
            KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> Move.WHERE_AM_I
            KeyEvent.KEYCODE_SPACE -> Move.CURRENT
            KeyEvent.KEYCODE_ESCAPE -> {
              stop()
              speak(service.getString(R.string.math_explorer_stopped))
              takenKeys.add(event.keyCode)
              return true
            }
            else -> null
          }
        shiftOnly && event.keyCode == KeyEvent.KEYCODE_SPACE -> Move.ACTIVATE
        else -> null
      } ?: return false
    if (!perform(service, move)) return false
    takenKeys.add(event.keyCode)
    return true
  }

  /** Braille display commands while exploring, offered by the display before it acts on them. */
  private val brailleKeys =
    BrailleExplorerKeys.Listener { action, textIndex ->
      val service = SandFlyService.getInstance() ?: return@Listener false
      when (action) {
        BrailleExplorerKeys.Action.NEXT -> perform(service, Move.NEXT)
        BrailleExplorerKeys.Action.PREVIOUS -> perform(service, Move.PREVIOUS)
        BrailleExplorerKeys.Action.ZOOM_IN -> perform(service, Move.IN)
        BrailleExplorerKeys.Action.ZOOM_OUT -> perform(service, Move.OUT)
        BrailleExplorerKeys.Action.FIRST -> perform(service, Move.FIRST)
        BrailleExplorerKeys.Action.LAST -> perform(service, Move.LAST)
        BrailleExplorerKeys.Action.ACTIVATE -> perform(service, Move.ACTIVATE)
        BrailleExplorerKeys.Action.WHERE_AM_I -> perform(service, Move.WHERE_AM_I)
        BrailleExplorerKeys.Action.ROUTE -> perform(service, Move.CURRENT, routedPart(textIndex))
        BrailleExplorerKeys.Action.EXIT -> {
          stop()
          speak(service.getString(R.string.math_explorer_stopped))
          true
        }
        BrailleExplorerKeys.Action.OTHER -> {
          // Any other command ends the explorer and then does what it does.
          stop()
          false
        }
      }
    }

  /** The part of the equation under a routing key, in the braille the display shows. */
  private fun routedPart(textIndex: Int): MathNode? {
    val explorer = navigator as? MathNavigator ?: return null
    if (textIndex < 0) return null
    val nemeth = BrailleExplorerKeys.isNemethShown()
    return MathBrailleParts.partAt(explorer.root, textIndex) { root, part ->
      if (nemeth) NemethWriter.write(root, part) else UebMathWriter.write(root, part)
    }
  }


  /** Whether accessibility focus is still on the item being explored. */
  private fun stillFocused(service: AccessibilityService): Boolean {
    val focused =
      try {
        service.findFocus(AccessibilityNodeInfo.FOCUS_ACCESSIBILITY)
      } catch (e: RuntimeException) {
        null
      } ?: return false
    return AccessibilityNodeInfoCompat.wrap(focused) == source
  }

  private fun speak(text: CharSequence) {
    SandFlyService.getInstance()
      ?.speechController
      ?.speak(
        text,
        Performance.EVENT_ID_UNTRACKED,
        SpeechController.SpeakOptions.create()
          .setFlags(FeedbackItem.FLAG_FORCE_FEEDBACK_ALL)
          .setQueueMode(SpeechController.QUEUE_MODE_INTERRUPT),
      )
  }
}
