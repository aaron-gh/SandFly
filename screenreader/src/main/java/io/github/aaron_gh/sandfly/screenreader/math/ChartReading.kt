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

  /** How many items up from a point or cell a chart or table is looked for. */
  private const val MAX_ANCESTORS = 12

  /**
   * The chart [node] shows or holds, or the chart it is a point of, or the table it is a cell
   * of. Null when there is none.
   */
  @JvmStatic
  fun chartOf(node: AccessibilityNodeInfoCompat): Chart? =
    try {
      ownChart(node) ?: chartAround(node)
    } catch (e: RuntimeException) {
      // An item from an app that went away, or a node an app couldn't give.
      LogUtils.w(TAG, "Chart not read: %s", e)
      null
    }

  private const val TAG = "ChartReading"

  private fun ownChart(node: AccessibilityNodeInfoCompat): Chart? {
    val label = (node.contentDescription ?: node.text)?.toString()
    val kind = Chart.kindIn(label)
    return table(node)?.let { Chart.fromTable(it, kind, label) }
      ?: Chart.fromPointLabels(leafLabels(node), kind, label)
      ?: node.text?.let { Chart.fromText(it.toString(), kind) }
      ?: node.contentDescription?.let { Chart.fromText(it.toString(), kind) }
      // A chart of an app that describes its data in a list, as Samsung Health does:
      // "Chart from Galaxy Watch9, Sleep time 6 hours 51 minutes, ..., Awake19%,REM6%,Light50%".
      ?: label?.takeIf { Chart.namesChart(it) }?.let { Chart.fromList(it, kind, titleOf(it)) }
  }

  /**
   * The table of a cell, or the chart of a point: an item above it that names a kind of chart,
   * such as "Line chart with 2 lines", or is a graphics document.
   */
  private fun chartAround(node: AccessibilityNodeInfoCompat): Chart? {
    val inTable = node.collectionItemInfo != null
    var best: Chart? = null
    // The outermost name of a kind of chart, as Highcharts names its whole chart around the
    // names of its series. Chrome gives an item the title of the group it is in.
    var named: Pair<Chart.Kind, String?>? = nameIn(node.containerTitle)
    var current = node.parent
    var steps = 0
    while (current != null && steps++ < MAX_ANCESTORS) {
      val label = labelOf(current)
      val kind = Chart.kindIn(label)
      // A chart's label can describe it at length: its title is the first part.
      val title = titleOf(label)
      // The table, not a row, which Chrome also gives collection info.
      if (inTable && current.collectionInfo != null && current.collectionInfo.rowCount > 1) {
        return table(current)?.let { Chart.fromTable(it, kind, label) }
      }
      val role = chromeRole(current)
      if (kind != Chart.Kind.UNKNOWN || role in GRAPHICS_ROLES) {
        // The container with the most points: a chart's, with all its series, rather than one
        // series' group.
        Chart.fromPointLabels(leafLabels(current), kind, title)?.let {
          if (best == null || it.allPoints.size > best!!.allPoints.size) best = it
        }
      }
      (nameIn(label) ?: nameIn(current.containerTitle))?.let { named = it }
      current = current.parent
    }
    val found = best ?: return null
    val (kind, title) = named ?: return found
    // A series' name, from the group it is in, isn't the chart's title.
    val chartTitle = title?.takeIf { name -> found.series.none { it.name == name } }
    return found.copy(kind = kind, title = chartTitle ?: found.title)
  }

  /** The kind and title a chart's name gives, such as "Sales, Bar chart with 4 bars", or null. */
  private fun nameIn(label: CharSequence?): Pair<Chart.Kind, String?>? {
    val kind = Chart.kindIn(label?.toString())
    return if (kind == Chart.Kind.UNKNOWN) null else kind to titleOf(label?.toString())
  }

  private fun titleOf(label: String?): String? =
    label?.substringBefore(", ")?.take(MAX_TITLE)?.takeIf { it.isNotBlank() }

  private const val MAX_TITLE = 100

  /** Longest label of a single point; longer ones describe a whole series or chart. */
  private const val MAX_POINT_LABEL = 200

  /** The name of a container: its description, text, or the title Chrome gives a region. */
  private fun labelOf(node: AccessibilityNodeInfoCompat): String? =
    (node.contentDescription ?: node.text ?: node.containerTitle)?.toString()?.takeIf { it.isNotBlank() }

  /** Chrome roles of the containers of charts drawn with SVG and ARIA graphics roles. */
  private val GRAPHICS_ROLES = setOf("graphicsDocument", "graphicsObject", "figure")

  /** Whether [node] is an image that may be a chart, to read with AI. */
  @JvmStatic
  fun isImage(node: AccessibilityNodeInfoCompat): Boolean =
    Role.getRole(node) == Role.ROLE_IMAGE || Role.getRole(node) == Role.ROLE_IMAGE_BUTTON ||
      chromeRole(node) in setOf("image", "img", "graphicsDocument", "canvas")

  /**
   * Whether [node] is a chart of an app drawn without its data, to read with AI: an item of an
   * app, not a web page, that isn't a control, has no text, and whose description begins with
   * "Chart" or "Graph", as "Chart, Blood oxygen" in Samsung Health, or whose resource ID or class
   * names a chart, as id_xy_chart or LineChart.
   */
  @JvmStatic
  fun isAppChart(node: AccessibilityNodeInfoCompat): Boolean {
    // A chart is drawn: an item with text, such as a heading "Chart", isn't one.
    if (chromeRole(node).isNotEmpty() || !node.text.isNullOrEmpty()) return false
    if (Role.getRole(node) !in CHART_ROLES) return false
    val label = node.contentDescription?.toString()?.trim()
    if (label != null && CHART_NAME.containsMatchIn(label)) return true
    val id = node.viewIdResourceName?.substringAfterLast('/')
    if (id != null && CHART_ID.matches(id)) return true
    val className = node.className?.toString()?.substringAfterLast('.')
    return className != null && (className.endsWith("Chart") || className.endsWith("Graph"))
  }

  /** Roles of the views apps draw charts in, not controls. */
  private val CHART_ROLES = setOf(Role.ROLE_NONE, Role.ROLE_VIEW_GROUP, Role.ROLE_IMAGE)

  /** A description that begins by naming its item a chart: "Chart, Blood oxygen". */
  private val CHART_NAME = Regex("^(chart|graph)\\b", RegexOption.IGNORE_CASE)

  /** A resource ID whose last word is chart or graph: id_xy_chart, sleepChart. */
  private val CHART_ID = Regex("(.*[_.])?(chart|graph)|.*[a-z0-9](Chart|Graph)")

  /** Chrome's role of [node], or "" for a node that isn't a web element, which has none. */
  private fun chromeRole(node: AccessibilityNodeInfoCompat): String =
    AccessibilityNodeInfoUtils.getChromeRole(node)?.toString().orEmpty()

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

  /**
   * The labels of the points under [node], in order: labels with numbers of items without
   * children, or of items labelled with a number, kept in groups of siblings where most items are
   * such points, as a series of a chart is. Labels that only describe the chart, such as "The
   * chart has 1 X axis", stand alone and are left out.
   */
  private fun leafLabels(node: AccessibilityNodeInfoCompat): List<String> {
    val groups = ArrayList<MutableList<String>>()
    var read = 0
    fun visit(current: AccessibilityNodeInfoCompat, group: MutableList<String>, siblings: IntArray) {
      if (read++ > MAX_NODES) return
      if (current.childCount == 0) {
        siblings[0]++
        (current.contentDescription ?: current.text)?.toString()?.takeIf { Chart.findNumber(it) != null }
          ?.let { group.add(it) }
        return
      }
      // A bar or point with its own label and a part or two inside, such as a label text. An
      // item with more inside is a group, such as a series, whose label describes it.
      val own = current.contentDescription?.toString()
      if (current != node && own != null && Chart.findNumber(own) != null &&
        own.length < MAX_POINT_LABEL && current.childCount < Chart.MIN_POINTS) {
        siblings[0]++
        group.add(own)
        return
      }
      siblings[0]++
      val inner = ArrayList<String>()
      val count = IntArray(1)
      for (i in 0 until current.childCount) current.getChild(i)?.let { visit(it, inner, count) }
      if (inner.size * 2 >= count[0] && Chart.isSeries(inner)) groups.add(inner)
    }
    val top = ArrayList<String>()
    visit(node, top, IntArray(1))
    if (Chart.isSeries(top)) groups.add(0, top)
    return groups.flatten()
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
