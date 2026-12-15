/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.chart

import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

/** The data of a chart: its kind, title, axes and series of labelled values. */
data class Chart(
  val kind: Kind,
  val title: String?,
  val series: List<Series>,
  val xAxis: String? = null,
  val yAxis: String? = null,
) {
  enum class Kind {
    BAR,
    LINE,
    PIE,
    SCATTER,
    UNKNOWN,
  }

  /** A series, such as one city's temperatures, with its points in order. */
  data class Series(val name: String?, val points: List<Point>)

  /** A point: its label, such as "Jan", its value, and the value as it was written. */
  data class Point(val label: String, val value: Double, val text: String = formatValue(value))

  val allPoints: List<Point>
    get() = series.flatMap { it.points }

  companion object {
    /** Fewest points for labelled values to make a chart. */
    const val MIN_POINTS = 3

    /** Most points and series read; more are left out. */
    const val MAX_POINTS = 2000
    const val MAX_SERIES = 50

    fun formatValue(value: Double): String =
      if (value == Math.rint(value) && Math.abs(value) < 1e15) value.toLong().toString()
      else String.format(Locale.ROOT, "%.6g", value).trimEnd('0').trimEnd('.')

    /** The kind a chart's name or description says, such as "Bar chart of sales". */
    fun kindIn(text: String?): Kind {
      val t = text?.lowercase(Locale.ROOT) ?: return Kind.UNKNOWN
      return when {
        Regex("\\b(pie|donut|doughnut)\\b").containsMatchIn(t) -> Kind.PIE
        Regex("\\b(bar|column|histogram)\\b").containsMatchIn(t) -> Kind.BAR
        Regex("\\b(line|area|spline|time series)\\b").containsMatchIn(t) -> Kind.LINE
        Regex("\\b(scatter|bubble)\\b").containsMatchIn(t) -> Kind.SCATTER
        else -> Kind.UNKNOWN
      }
    }

    /**
     * A number as charts write it: 1,234.5, −3, 45%, $3.2M, 7k. Gives the value and where the
     * number ends in [text], or null when [text] has none at [start] or after.
     */
    private val NUMBER =
      Regex("([-\u2212+]?)[$\u20ac\u00a3\u00a5]?(\\d{1,3}(?:,\\d{3})+|\\d+)(\\.\\d+)?\\s?(%|[kKMB]\\b|bn\\b)?")

    fun findNumber(text: String): Pair<Double, MatchResult>? {
      val match = NUMBER.find(text) ?: return null
      return valueOf(match)?.let { it to match }
    }

    private fun valueOf(match: MatchResult): Double? {
      val (sign, whole, fraction, suffix) = match.destructured
      var value = (whole.replace(",", "") + fraction).toDoubleOrNull() ?: return null
      if (sign == "-" || sign == "\u2212") value = -value
      value *=
        when (suffix) {
          "k", "K" -> 1e3
          "M" -> 1e6
          "B", "bn" -> 1e9
          else -> 1.0
        }
      return value
    }

    /**
     * Charts from accessible chart libraries label each bar, point or slice: "Jan, 32.5. Tokyo.",
     * "Apples: 30%", "x, 5, y, 10". The label is what comes before the first number, the series
     * what comes after it.
     */
    /** What follows the value of a point label, such as the series in "Jan, 7. Tokyo.". */
    fun seriesOf(label: String): String? {
      val match = NUMBER.findAll(label).lastOrNull() ?: return null
      return label.substring(match.range.last + 1).trim().trim('.', ',', ' ').trim()
    }

    /**
     * Whether [labels] read as the points of one series: each has a value, and most share what
     * follows it, as "Users." follows every point of a series in Highcharts.
     */
    fun isSeries(labels: List<String>): Boolean {
      if (labels.size < MIN_POINTS) return false
      val rests = labels.map { seriesOf(it) ?: return false }
      val common = rests.groupingBy { it }.eachCount().maxOf { it.value }
      return common * 5 >= rests.size * 4
    }

    fun fromPointLabels(labels: List<String>, kind: Kind, title: String?): Chart? {
      val bySeries = LinkedHashMap<String?, MutableList<Point>>()
      for (raw in labels.take(MAX_POINTS)) {
        val text = raw.trim()
        // The value is the last number: "Thursday, Jan 1, 12:00 AM, 990. Users."
        val match = NUMBER.findAll(text).lastOrNull() ?: continue
        val value = valueOf(match) ?: continue
        val label = text.substring(0, match.range.first).trim().trimEnd(',', ':', '.', '=', ' ').trim()
        val rest = text.substring(match.range.last + 1).trim().trim('.', ',', ' ').trim()
        val series = rest.takeIf { it.isNotEmpty() }
        if (label.isEmpty() && series == null) continue
        if (bySeries.size >= MAX_SERIES && series !in bySeries) continue
        val points = bySeries.getOrPut(series) { ArrayList() }
        points.add(Point(label.ifEmpty { "${points.size + 1}" }, value, match.value.trim()))
      }
      if (bySeries.values.sumOf { it.size } < MIN_POINTS) return null
      return Chart(kind, title, bySeries.map { (name, points) -> Series(name, points) })
    }

    /** "Jan: 32, Feb: 40, Mar: 28", or one "label value" per line, in a text. */
    fun fromText(text: String, kind: Kind = kindIn(text), title: String? = null): Chart? {
      val pairs = Regex("([^:;,=\\n]{1,60}?)\\s*[:=]\\s*([-\u2212]?[$\u20ac\u00a3]?[\\d][\\d,.]*\\s?%?)")
      val points =
        pairs.findAll(text.take(50_000)).mapNotNull { match ->
          val label = match.groupValues[1].trim()
          val (value, number) = findNumber(match.groupValues[2]) ?: return@mapNotNull null
          if (label.isEmpty()) null else Point(label, value, number.value.trim())
        }.take(MAX_POINTS).toList()
      if (points.size < MIN_POINTS) return null
      return Chart(kind, title, listOf(Series(null, points)))
    }

    /**
     * A table as a chart: labels in the first column, a series in each column with numbers, named
     * by the header row when there is one.
     */
    fun fromTable(rows: List<List<String>>, kind: Kind, title: String?): Chart? {
      if (rows.size < 2) return null
      val header = rows.first().takeIf { row -> row.drop(1).any { findNumber(it) == null && it.isNotBlank() } }
      val data = if (header != null) rows.drop(1) else rows
      val columns = data.maxOfOrNull { it.size } ?: 0
      val series = ArrayList<Series>()
      for (c in 1 until minOf(columns, MAX_SERIES + 1)) {
        val points =
          data.mapNotNull { row ->
            val cell = row.getOrNull(c) ?: return@mapNotNull null
            val (value, number) = findNumber(cell) ?: return@mapNotNull null
            Point(row.firstOrNull().orEmpty().trim(), value, number.value.trim())
          }
        if (points.size >= 2) series.add(Series(header?.getOrNull(c)?.trim(), points.take(MAX_POINTS)))
      }
      if (series.isEmpty()) return null
      return Chart(kind, title, series, xAxis = header?.firstOrNull()?.trim())
    }

    /**
     * The chart of JSON such as an AI service or a script gives: { "kind": "bar", "title": ...,
     * "x": ..., "y": ..., "series": [ { "name": ..., "points": [ { "label": ..., "value": ... } ] } ] }.
     */
    fun fromJson(json: JSONObject): Chart? {
      val kind =
        when (json.optString("kind").lowercase(Locale.ROOT)) {
          "bar", "column", "histogram" -> Kind.BAR
          "line", "area" -> Kind.LINE
          "pie", "donut", "doughnut" -> Kind.PIE
          "scatter" -> Kind.SCATTER
          else -> Kind.UNKNOWN
        }
      val seriesJson = json.optJSONArray("series") ?: JSONArray()
      val series =
        (0 until minOf(seriesJson.length(), MAX_SERIES)).mapNotNull { i ->
          val s = seriesJson.optJSONObject(i) ?: return@mapNotNull null
          val pointsJson = s.optJSONArray("points") ?: return@mapNotNull null
          val points =
            (0 until minOf(pointsJson.length(), MAX_POINTS)).mapNotNull { k ->
              val p = pointsJson.optJSONObject(k) ?: return@mapNotNull null
              val value = p.optDouble("value", Double.NaN)
              if (value.isNaN() || value.isInfinite()) null
              else Point(p.optString("label", "${k + 1}"), value, p.optString("text", formatValue(value)))
            }
          if (points.isEmpty()) null else Series(s.optString("name").takeIf { it.isNotBlank() }, points)
        }
      if (series.isEmpty()) return null
      return Chart(
        kind,
        json.optString("title").takeIf { it.isNotBlank() },
        series,
        json.optString("x").takeIf { it.isNotBlank() },
        json.optString("y").takeIf { it.isNotBlank() },
      )
    }
  }

  fun toJson(): JSONObject =
    JSONObject()
      .put("kind", kind.name.lowercase(Locale.ROOT))
      .put("title", title ?: "")
      .put("x", xAxis ?: "")
      .put("y", yAxis ?: "")
      .put(
        "series",
        JSONArray(
          series.map { s ->
            JSONObject()
              .put("name", s.name ?: "")
              .put(
                "points",
                JSONArray(
                  s.points.map { JSONObject().put("label", it.label).put("value", it.value).put("text", it.text) }
                ),
              )
          }
        ),
      )
}
