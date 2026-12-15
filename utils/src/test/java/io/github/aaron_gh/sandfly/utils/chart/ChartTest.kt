/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils.chart

import android.content.Context
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ChartTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val speech = ChartSpeech(context)

  @Test
  fun readsPointLabels() {
    // As Highcharts labels points: label, value, series.
    val chart =
      Chart.fromPointLabels(
        listOf("Jan, 7. Tokyo.", "Feb, 6.9. Tokyo.", "Mar, 9.5. Tokyo.", "Jan, -0.2. London.", "Feb, 0.8. London.", "Mar, 5.7. London."),
        Chart.kindIn("Line chart of monthly temperatures"),
        "Monthly temperatures",
      )!!
    assertEquals(Chart.Kind.LINE, chart.kind)
    assertEquals(listOf("Tokyo", "London"), chart.series.map { it.name })
    assertEquals(-0.2, chart.series[1].points[0].value, 0.0)
  }

  @Test
  fun readsTablesAndText() {
    val table = Chart.fromTable(listOf(listOf("Fruit", "Sold"), listOf("Apples", "30"), listOf("Pears", "1,200"), listOf("Plums", "12%")), Chart.Kind.BAR, null)!!
    assertEquals("Sold", table.series[0].name)
    assertEquals(1200.0, table.series[0].points[1].value, 0.0)
    val text = Chart.fromText("Apples: 30%, Pears: 50%, Plums: 20%", Chart.Kind.PIE)!!
    assertEquals(3, text.series[0].points.size)
    assertNull(Chart.fromText("Meet at 10: bring 2 books"))
    assertEquals(3.2e6, Chart.findNumber("$3.2M")!!.first, 0.0)
  }

  @Test
  fun summarises() {
    val chart = Chart.fromText("Jan: 10, Feb: 20, Mar: 25, Apr: 40", Chart.Kind.BAR)!!
    assertEquals("bar chart, 4 bars, lowest Jan, 10, highest Apr, 40, rising", speech.summary(chart))
    val pie = Chart.fromText("Apples: 30, Pears: 50, Plums: 20", Chart.Kind.PIE)!!
    assertEquals("pie chart, 3 slices, largest Pears, 50 percent", speech.summary(pie))
  }

  @Test
  fun explores() {
    val line = Chart.fromText("Jan: 10, Feb: 20, Mar: 15", Chart.Kind.LINE)!!
    val nav = ChartNavigator(context, line, tones = false)
    assertEquals("Jan, 10", nav.speakCurrent())
    assertEquals("Feb, 20, up 10", nav.next())
    assertEquals("Mar, 15, down 5", nav.next())
    assertEquals("end of series", nav.next())
    assertEquals("only series", nav.zoomIn())
    assertEquals(220.0, nav.pitch(10.0), 0.01)
    assertEquals(1760.0, nav.pitch(20.0), 0.01)
  }

  @Test
  fun roundTripsJson() {
    val chart = Chart.fromText("Jan: 10, Feb: 20, Mar: 15", Chart.Kind.LINE)!!
    assertEquals(chart, Chart.fromJson(JSONObject(chart.toJson().toString())))
  }
}
