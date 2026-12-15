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
  fun readsListsInChartDescriptions() {
    // Samsung Health's sleep chart (GitHub issue 438), with its narrow no-break spaces.
    val sleep =
      "Chart from Galaxy Watch9, Sleep time 6 hours 51 minutes, Bedtime 9:08\u202fPM, wake-up time " +
        "5:16\u202fAM,Awake19%,REM6%,Light50%,Deep23%,Galaxy Watch9, Double tap other records on " +
        "chart to view details."
    assertEquals(true, Chart.namesChart(sleep))
    assertNull(Chart.fromText(sleep))
    val chart = Chart.fromList(sleep, Chart.kindIn(sleep), "Chart from Galaxy Watch9")!!
    assertEquals(Chart.Kind.UNKNOWN, chart.kind)
    val points = chart.series.single().points
    assertEquals(listOf("Awake", "REM", "Light", "Deep"), points.map { it.label })
    assertEquals(listOf(19.0, 6.0, 50.0, 23.0), points.map { it.value })
    assertEquals("19%", points[0].text)
    assertEquals(
      "chart, Chart from Galaxy Watch9, 4 points, lowest REM, 6%, highest Light, 50%, no clear trend",
      speech.summary(chart),
    )
    // The expanded chart describes no stages.
    val expanded =
      ", Sleep time 6 hours 51 minutes, Bedtime 9:08\u202fPM, wake-up time 5:16\u202fAM,, Double tap " +
        "other records on chart to view details."
    assertNull(Chart.fromList(expanded, Chart.Kind.UNKNOWN, null))
    assertNull(Chart.fromText(expanded))
    assertNull(Chart.fromList("Chart, Blood oxygen", Chart.Kind.UNKNOWN, null))
    assertEquals(false, Chart.namesChart("Charts, Top 40"))
    // Repeated labels are a list of names, not a chart.
    assertNull(Chart.fromList("Chart hits, Song 1, Song 2, Song 3", Chart.Kind.UNKNOWN, null))
    // Times aren't labels with values.
    assertNull(Chart.fromText("Bedtime 9:08 PM, wake-up time 5:16 AM, nap 1:30 PM"))
    assertEquals(3, Chart.fromText("Q1: 30, Q2: 40, Q3: 35")!!.series[0].points.size)
  }

  @Test
  fun roundTripsJson() {
    val chart = Chart.fromText("Jan: 10, Feb: 20, Mar: 15", Chart.Kind.LINE)!!
    assertEquals(chart, Chart.fromJson(JSONObject(chart.toJson().toString())))
  }
}
