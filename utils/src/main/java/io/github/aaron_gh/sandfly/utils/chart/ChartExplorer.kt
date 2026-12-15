/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.chart

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import io.github.aaron_gh.sandfly.utils.R
import io.github.aaron_gh.sandfly.utils.math.PartExplorer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/** Words for a chart: its summary and each point. */
class ChartSpeech(private val context: Context) {
  private fun s(id: Int, vararg args: Any) = context.getString(id, *args)

  private fun q(id: Int, count: Int) = context.resources.getQuantityString(id, count, count)

  fun kind(chart: Chart): String =
    s(
      when (chart.kind) {
        Chart.Kind.BAR -> R.string.chart_bar
        Chart.Kind.LINE -> R.string.chart_line
        Chart.Kind.PIE -> R.string.chart_pie
        Chart.Kind.SCATTER -> R.string.chart_scatter
        Chart.Kind.UNKNOWN -> R.string.chart_chart
      }
    )

  /**
   * What the chart shows: kind, title, how many points, and for each series its lowest and
   * highest points and its trend, or for a pie chart its largest slice.
   */
  fun summary(chart: Chart): String {
    val parts = ArrayList<String>()
    parts.add(kind(chart))
    chart.title?.takeIf { it.isNotBlank() }?.let { parts.add(it) }
    if (chart.series.size > 1) {
      parts.add(q(R.plurals.chart_series_count, chart.series.size))
    }
    for (series in chart.series) {
      val points = series.points
      if (points.isEmpty()) continue
      if (chart.series.size > 1) parts.add(series.name ?: s(R.string.chart_unnamed_series))
      parts.add(
        q(
          when (chart.kind) {
            Chart.Kind.BAR -> R.plurals.chart_bars
            Chart.Kind.PIE -> R.plurals.chart_slices
            else -> R.plurals.chart_points
          },
          points.size,
        )
      )
      if (chart.kind == Chart.Kind.PIE) {
        val largest = points.maxBy { it.value }
        parts.add(s(R.string.chart_largest, largest.label, percent(series, largest)))
        continue
      }
      val low = points.minBy { it.value }
      val high = points.maxBy { it.value }
      parts.add(s(R.string.chart_lowest, low.label, low.text))
      parts.add(s(R.string.chart_highest, high.label, high.text))
      trend(points)?.let { parts.add(s(it)) }
    }
    return parts.joinToString(", ")
  }

  /** Rising, falling or no clear trend, from the slope of the line that fits the values best. */
  private fun trend(points: List<Chart.Point>): Int? {
    if (points.size < 3) return null
    val n = points.size
    val meanX = (n - 1) / 2.0
    val meanY = points.sumOf { it.value } / n
    var num = 0.0
    var den = 0.0
    points.forEachIndexed { i, p ->
      num += (i - meanX) * (p.value - meanY)
      den += (i - meanX) * (i - meanX)
    }
    val range = points.maxOf { it.value } - points.minOf { it.value }
    if (den == 0.0 || range == 0.0) return R.string.chart_trend_flat
    // The rise of the fitted line across the chart, as a share of the range of the values.
    val rise = num / den * (n - 1) / range
    return when {
      rise > 0.4 -> R.string.chart_trend_rising
      rise < -0.4 -> R.string.chart_trend_falling
      else -> R.string.chart_trend_flat
    }
  }

  private fun percent(series: Chart.Series, point: Chart.Point): Int {
    val total = series.points.sumOf { abs(it.value) }
    return if (total == 0.0) 0 else (abs(point.value) * 100 / total).roundToInt()
  }

  /** A point: "Jan, 32", with the change from the point before on a line chart, or the share of a slice. */
  fun point(chart: Chart, series: Chart.Series, index: Int): String {
    val point = series.points[index]
    val parts = mutableListOf(point.label, point.text)
    when {
      chart.kind == Chart.Kind.PIE && !point.text.contains('%') ->
        parts.add(s(R.string.chart_percent, percent(series, point)))
      chart.kind == Chart.Kind.LINE && index > 0 -> {
        val change = point.value - series.points[index - 1].value
        if (change != 0.0) {
          parts.add(
            s(if (change > 0) R.string.chart_up else R.string.chart_down, Chart.formatValue(abs(change)))
          )
        }
      }
    }
    return parts.filter { it.isNotEmpty() }.joinToString(", ")
  }
}

/**
 * Moves through a chart: swipe right and left from point to point, each spoken with a tone whose
 * pitch rises with its value, swipe down and up from series to series, and double tap plays the
 * series as a run of tones, as an audio graph.
 */
class ChartNavigator(private val context: Context, val chart: Chart, private val tones: Boolean = true) :
  PartExplorer {
  private val speech = ChartSpeech(context)
  private var seriesIndex = 0
  private var pointIndex = 0
  private val min = chart.allPoints.minOfOrNull { it.value } ?: 0.0
  private val max = chart.allPoints.maxOfOrNull { it.value } ?: 0.0

  private val series: Chart.Series
    get() = chart.series[seriesIndex]

  private fun s(id: Int, vararg args: Any) = context.getString(id, *args)

  /** The pitch of [value]: three octaves from 220 Hz for the lowest value to 1760 Hz for the highest. */
  fun pitch(value: Double): Double {
    val t = if (max > min) (value - min) / (max - min) else 0.5
    return 220.0 * 2.0.pow(3 * t)
  }

  private fun current(): String {
    if (tones) ChartTones.play(listOf(pitch(series.points[pointIndex].value)), TONE_MS, 0)
    return speech.point(chart, series, pointIndex)
  }

  override fun speakCurrent(): String = current()

  override fun currentText(): String = speech.point(chart, series, pointIndex)

  override fun speakAll(): String = speech.summary(chart)

  override fun next(): String {
    if (pointIndex + 1 >= series.points.size) return s(R.string.chart_end)
    pointIndex++
    return current()
  }

  override fun previous(): String {
    if (pointIndex == 0) return s(R.string.chart_start)
    pointIndex--
    return current()
  }

  override fun first(): String {
    pointIndex = 0
    return current()
  }

  override fun last(): String {
    pointIndex = series.points.size - 1
    return current()
  }

  /** Which series and point: "series 2 of 3, Osaka, point 4 of 12". */
  override fun whereAmI(): String {
    val name = series.name ?: s(R.string.chart_unnamed_series)
    return listOf(
        s(R.string.chart_series, seriesIndex + 1, chart.series.size, name),
        s(R.string.chart_point_of, pointIndex + 1, series.points.size),
        speech.point(chart, series, pointIndex),
      )
      .joinToString(", ")
  }

  /** The next series, at the same point. */
  override fun zoomIn(): String = moveSeries(1)

  override fun zoomOut(): String = moveSeries(-1)

  private fun moveSeries(step: Int): String {
    val target = seriesIndex + step
    if (target !in chart.series.indices) {
      return s(if (chart.series.size == 1) R.string.chart_one_series else if (step > 0) R.string.chart_last_series else R.string.chart_first_series)
    }
    seriesIndex = target
    pointIndex = min(pointIndex, series.points.size - 1)
    val name = series.name ?: s(R.string.chart_unnamed_series)
    return s(R.string.chart_series, seriesIndex + 1, chart.series.size, name) + ", " + current()
  }

  /** Plays the series as tones, one for each point, up to [MAX_SWEEP] points. */
  override fun activate(): String {
    val points = series.points
    val step = maxOf(1, (points.size + MAX_SWEEP - 1) / MAX_SWEEP)
    ChartTones.play(points.filterIndexed { i, _ -> i % step == 0 }.map { pitch(it.value) }, SWEEP_TONE_MS, SWEEP_GAP_MS)
    return ""
  }

  override fun stop() = ChartTones.stop()

  companion object {
    private const val TONE_MS = 90
    private const val SWEEP_TONE_MS = 140
    private const val SWEEP_GAP_MS = 30
    private const val MAX_SWEEP = 80
  }
}

/** Short sine tones for charts, played with the accessibility audio usage. */
object ChartTones {
  private const val RATE = 22050
  private const val FADE_MS = 8
  private const val AMPLITUDE = 0.25
  private val handler = Handler(Looper.getMainLooper())
  private var track: AudioTrack? = null

  /** Plays [frequencies] one after another, each [toneMs] long with [gapMs] of silence after it. */
  @Synchronized
  fun play(frequencies: List<Double>, toneMs: Int, gapMs: Int) {
    stop()
    if (frequencies.isEmpty()) return
    val toneSamples = RATE * toneMs / 1000
    val gapSamples = RATE * gapMs / 1000
    val fade = RATE * FADE_MS / 1000
    val pcm = ShortArray(frequencies.size * (toneSamples + gapSamples))
    var offset = 0
    for (frequency in frequencies) {
      for (i in 0 until toneSamples) {
        val envelope = min(1.0, min(i, toneSamples - 1 - i).toDouble() / fade)
        pcm[offset + i] =
          (sin(2 * PI * frequency * i / RATE) * envelope * AMPLITUDE * Short.MAX_VALUE).toInt().toShort()
      }
      offset += toneSamples + gapSamples
    }
    try {
      val t =
        AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build()
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setSampleRate(RATE)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setBufferSizeInBytes(pcm.size * 2)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()
      t.write(pcm, 0, pcm.size)
      t.play()
      track = t
      // Released when done, so that no track is kept for nothing.
      handler.postDelayed({ release(t) }, pcm.size * 1000L / RATE + 200)
    } catch (e: RuntimeException) {
      // No audio track now, such as with too many open: the tones are left out.
    }
  }

  @Synchronized
  private fun release(t: AudioTrack) {
    if (track === t) track = null
    t.release()
  }

  @Synchronized
  fun stop() {
    handler.removeCallbacksAndMessages(null)
    track?.let {
      try {
        it.stop()
      } catch (e: IllegalStateException) {
        // Not playing.
      }
      it.release()
    }
    track = null
  }
}
