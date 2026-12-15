/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.math

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.utils.output.SpeechController
import io.github.aaron_gh.sandfly.utils.Performance
import io.github.aaron_gh.sandfly.utils.chart.Chart
import io.github.aaron_gh.sandfly.utils.chart.ChartNavigator
import io.github.aaron_gh.sandfly.utils.math.MathNavigator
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
    if (!ChartReading.isImage(node)) {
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
    navigator = explorer
    source = AccessibilityNodeInfoCompat.obtain(node)
    speak(intro)
    showBraille(explorer)
  }

  @JvmStatic
  fun stop() {
    navigator?.stop()
    chartImages?.stop()
    if (navigator is MathNavigator) SandFlyService.getInstance()?.showMathOnBrailleDisplay(null, null)
    navigator = null
    source = null
  }

  /** The whole equation on the braille display, with the current part marked. */
  private fun showBraille(explorer: PartExplorer) {
    if (explorer !is MathNavigator) return
    val service = SandFlyService.getInstance() ?: return
    val part = explorer.current.node
    service.showMathOnBrailleDisplay(
      NemethWriter.write(explorer.root, part),
      UebMathWriter.write(explorer.root, part),
    )
  }

  /** Handles [gestureId] while exploring. Returns false for gestures it leaves to SandFly. */
  @JvmStatic
  fun onGesture(service: AccessibilityService, gestureId: Int): Boolean {
    val explorer = navigator ?: return false
    if (!stillFocused(service)) {
      stop()
      return false
    }
    val words =
      when (gestureId) {
        AccessibilityService.GESTURE_SWIPE_RIGHT -> explorer.next()
        AccessibilityService.GESTURE_SWIPE_LEFT -> explorer.previous()
        AccessibilityService.GESTURE_SWIPE_DOWN -> explorer.zoomIn()
        AccessibilityService.GESTURE_SWIPE_UP -> explorer.zoomOut()
        AccessibilityService.GESTURE_DOUBLE_TAP -> explorer.activate()
        else -> {
          stop()
          speak(service.getString(R.string.math_explorer_stopped))
          return false
        }
      }
    if (words.isNotEmpty()) speak(words)
    showBraille(explorer)
    return true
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
