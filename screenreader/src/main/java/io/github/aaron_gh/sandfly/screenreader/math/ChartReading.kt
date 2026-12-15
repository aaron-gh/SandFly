/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.math

import android.accessibilityservice.AccessibilityService
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Base64
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.Pipeline
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.actor.ImageSharer
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiTextRequests
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.AiUse
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.DataFieldUtils
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.GeminiActor
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.progress.DefaultProgressToneProvider
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.progress.ProgressTonePlayer
import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.LocalModelManager
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils
import io.github.aaron_gh.sandfly.utils.NetworkUtils
import io.github.aaron_gh.sandfly.utils.Performance.EVENT_ID_UNTRACKED
import io.github.aaron_gh.sandfly.utils.Role
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.chart.Chart
import org.json.JSONObject

/**
 * Charts on screen: tables of numbers, charts whose bars, points or slices are labelled with their
 * values (as accessible chart libraries label them), and lists of labelled values in text.
 */
object ChartReading {
  /** Most descendants read to find a chart. */
  private const val MAX_NODES = 300

  /** The chart [node] shows or holds, or null. */
  @JvmStatic
  fun chartOf(node: AccessibilityNodeInfoCompat): Chart? =
    try {
      val label = (node.contentDescription ?: node.text)?.toString()
      val kind = Chart.kindIn(label)
      table(node)?.let { Chart.fromTable(it, kind, label) }
        ?: Chart.fromPointLabels(leafLabels(node), kind, label)
        ?: node.text?.let { Chart.fromText(it.toString(), kind) }
        ?: node.contentDescription?.let { Chart.fromText(it.toString(), kind) }
    } catch (e: RuntimeException) {
      // An item from an app that went away.
      null
    }

  /** Whether [node] is an image that may be a chart, to read with AI. */
  @JvmStatic
  fun isImage(node: AccessibilityNodeInfoCompat): Boolean =
    Role.getRole(node) == Role.ROLE_IMAGE || Role.getRole(node) == Role.ROLE_IMAGE_BUTTON ||
      AccessibilityNodeInfoUtils.getChromeRole(node).toString() in setOf("image", "img", "graphicsDocument", "canvas")

  /** The cells of the table [node] is or holds, row by row, or null. */
  private fun table(node: AccessibilityNodeInfoCompat): List<List<String>>? {
    val table = findDescendant(node) { it.collectionInfo != null && it.collectionInfo.rowCount > 1 } ?: return null
    val info = table.collectionInfo
    val rows = Array(minOf(info.rowCount, Chart.MAX_POINTS)) { arrayOfNulls<String>(minOf(info.columnCount, Chart.MAX_SERIES + 1)) }
    var read = 0
    val queue = ArrayDeque(listOf(table))
    while (queue.isNotEmpty() && read < MAX_NODES) {
      val current = queue.removeFirst()
      read++
      val item = current.collectionItemInfo
      if (current != table && item != null && item.rowIndex in rows.indices && item.columnIndex in rows[0].indices) {
        rows[item.rowIndex][item.columnIndex] = textOf(current)
        continue
      }
      for (i in 0 until current.childCount) current.getChild(i)?.let { queue.add(it) }
    }
    val cells = rows.map { row -> row.map { it.orEmpty() } }.filter { row -> row.any { it.isNotBlank() } }
    return cells.takeIf { it.size > 1 }
  }

  /** The labels of the items without children under [node], in order. */
  private fun leafLabels(node: AccessibilityNodeInfoCompat): List<String> {
    val labels = ArrayList<String>()
    var read = 0
    fun visit(current: AccessibilityNodeInfoCompat) {
      if (read++ > MAX_NODES) return
      if (current.childCount == 0) {
        (current.contentDescription ?: current.text)?.toString()?.takeIf { it.isNotBlank() }?.let { labels.add(it) }
        return
      }
      // A bar or point with its own label and parts inside, such as a label text.
      val own = current.contentDescription?.toString()
      if (current != node && own != null && Chart.findNumber(own) != null) {
        labels.add(own)
        return
      }
      for (i in 0 until current.childCount) current.getChild(i)?.let { visit(it) }
    }
    visit(node)
    return labels
  }

  private fun textOf(node: AccessibilityNodeInfoCompat): String {
    (node.text ?: node.contentDescription)?.let {
      return it.toString()
    }
    val sb = StringBuilder()
    for (i in 0 until minOf(node.childCount, 20)) {
      node.getChild(i)?.let { sb.append(textOf(it)).append(' ') }
    }
    return sb.toString().trim()
  }

  private fun findDescendant(
    node: AccessibilityNodeInfoCompat,
    match: (AccessibilityNodeInfoCompat) -> Boolean,
  ): AccessibilityNodeInfoCompat? {
    val queue = ArrayDeque(listOf(node))
    var read = 0
    while (queue.isNotEmpty() && read++ < MAX_NODES) {
      val current = queue.removeFirst()
      if (match(current)) return current
      for (i in 0 until current.childCount) current.getChild(i)?.let { queue.add(it) }
    }
    return null
  }
}

/**
 * Reads the data of a chart drawn as an image, with the AI service for image descriptions, which
 * gives it as JSON. It is asked only when on-device AI answers or the user has agreed to send
 * images to it, as Describe image asks. Main thread only.
 */
class ChartImageReader(
  private val service: AccessibilityService,
  private val pipeline: Pipeline.FeedbackReturner,
  private val speak: (String) -> Unit,
) {
  private val handler = Handler(Looper.getMainLooper())
  private var ai: AiTextRequests? = null
  private var generation = 0
  private val tones =
    ProgressTonePlayer(
      DefaultProgressToneProvider(),
      { tone -> pipeline.returnFeedback(EVENT_ID_UNTRACKED, tone.tone) },
      { GeminiActor.keepWaitingTimeMs(service) },
      ::onTimeout,
    )

  /** Whether the AI service can be asked about an image now. */
  fun available(): Boolean {
    if (!AiTextRequests.isSetUp(service, AiUse.DESCRIPTIONS)) return false
    if (LocalModelManager.get(service).answersRequests()) return true
    val agreed =
      SharedPreferencesUtils.getBooleanPref(
        SharedPreferencesUtils.getSharedPreferences(service),
        service.resources,
        R.string.pref_detailed_image_description_key,
        R.bool.pref_detailed_image_description_default,
      )
    return agreed && NetworkUtils.isNetworkConnected(service)
  }

  /** Reads the chart in the image of [node]; [onChart] gets it on the main thread. */
  fun read(node: AccessibilityNodeInfoCompat, onChart: (Chart) -> Unit): Boolean {
    if (!available()) {
      speak(service.getString(R.string.chart_ai_unavailable))
      return false
    }
    if (ImageSharer.isCapturing()) return true
    val id = ++generation
    stop()
    return ImageSharer.capture(service, node, /* wholeScreen= */ false, { speak(it) }) { screenshot, bounds ->
      if (id != generation) screenshot.recycle() else crop(id, screenshot, bounds, onChart)
    }
  }

  private fun crop(id: Int, screenshot: Bitmap, bounds: Rect?, onChart: (Chart) -> Unit) {
    Thread(
        {
          var part: Bitmap? = null
          var image: Bitmap? = null
          try {
            part = ImageSharer.crop(screenshot, bounds)
            image =
              part?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && it.config == Bitmap.Config.HARDWARE) {
                  it.copy(Bitmap.Config.ARGB_8888, false) ?: it
                } else {
                  it
                }
              }
          } catch (e: Throwable) {
            // Such as an OutOfMemoryError, which would otherwise stop SandFly.
            LogUtils.w(TAG, "Chart image not cropped: %s", e)
          } finally {
            if (part != null && part !== image && part !== screenshot) part.recycle()
            if (image !== screenshot) screenshot.recycle()
          }
          val cropped = image
          handler.post {
            when {
              id != generation -> cropped?.recycle()
              cropped == null -> speak(service.getString(R.string.share_image_failed))
              else -> ask(id, cropped, onChart)
            }
          }
        },
        TAG,
      )
      .start()
  }

  private fun ask(id: Int, image: Bitmap, onChart: (Chart) -> Unit) {
    val requests = ai ?: AiTextRequests(service, use = AiUse.DESCRIPTIONS, announce = { speak(it) }).also { ai = it }
    tones.play(/* playTone= */ true, /* delayPlayTone= */ false)
    DataFieldUtils.encodeImageInBackground(image, /* recycle= */ true) { jpeg ->
      if (id != generation) return@encodeImageInBackground
      if (jpeg == null) {
        tones.stop()
        speak(service.getString(R.string.share_image_failed))
        return@encodeImageInBackground
      }
      requests.askAboutImage(PROMPT, Base64.encodeToString(jpeg, Base64.NO_WRAP)) { answer, failure ->
        if (id != generation) return@askAboutImage
        tones.stop()
        when {
          answer != null -> {
            val chart = parse(answer)
            if (chart != null) onChart(chart) else speak(service.getString(R.string.chart_ai_no_data))
          }
          // A cancelled request ends without a word.
          failure != null -> speak(failure.userMessage(service))
        }
      }
    }
  }

  private fun onTimeout() {
    generation++
    ai?.cancel()
    speak(GeminiActor.timeoutMessage(service))
  }

  fun stop() {
    tones.stop()
    ai?.cancel()
  }

  companion object {
    private const val TAG = "ChartImageReader"

    const val PROMPT =
      "This image is a chart or graph. Read its data. Answer with JSON only, no other text: " +
        "{\"kind\": \"bar\" or \"line\" or \"pie\" or \"scatter\", \"title\": \"...\", " +
        "\"x\": \"x axis title\", \"y\": \"y axis title\", \"series\": [{\"name\": \"...\", " +
        "\"points\": [{\"label\": \"category or x value\", \"value\": number}]}]}. " +
        "Give every bar, point or slice in order, with values read from the axis as exactly as " +
        "you can. If it isn't a chart, answer {}."

    /** The chart in an answer: JSON, perhaps in a code block. */
    fun parse(answer: String): Chart? {
      val start = answer.indexOf('{')
      val end = answer.lastIndexOf('}')
      if (start < 0 || end <= start) return null
      return try {
        Chart.fromJson(JSONObject(answer.substring(start, end + 1)))
      } catch (e: org.json.JSONException) {
        null
      }
    }
  }
}
