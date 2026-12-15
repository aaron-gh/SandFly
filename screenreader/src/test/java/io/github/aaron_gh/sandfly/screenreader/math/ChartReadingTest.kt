/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.math

import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.CollectionInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.CollectionItemInfoCompat
import io.github.aaron_gh.sandfly.utils.chart.Chart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog

/** Charts as Chrome describes them: tables, and points of ARIA graphics and Highcharts. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ChartReadingTest {
  private class Node(
    private val label: String? = null,
    private val text: String? = null,
    vararg nodes: Node,
    role: String? = null,
  ) : AccessibilityNodeInfoCompat(AccessibilityNodeInfo.obtain()) {
    val nodes = nodes.toList()
    var up: Node? = null

    init {
      nodes.forEach { it.up = this }
      if (role != null) extras.putCharSequence("AccessibilityNodeInfo.chromeRole", role)
    }

    override fun getChildCount(): Int = nodes.size

    override fun getChild(index: Int): AccessibilityNodeInfoCompat = nodes[index]

    override fun getParent(): AccessibilityNodeInfoCompat? = up

    override fun getContentDescription(): CharSequence? = label

    override fun getText(): CharSequence? = text

    override fun equals(other: Any?): Boolean = this === other

    override fun hashCode(): Int = System.identityHashCode(this)
  }

  private fun cell(text: String, row: Int, column: Int) =
    Node(text = text).apply {
      setCollectionItemInfo(CollectionItemInfoCompat.obtain(row, 1, column, 1, row == 0))
    }

  init {
    ShadowLog.stream = System.out
  }

  @Test
  fun readsItemsOutsideChrome() {
    // A node of an app, with no role from Chrome: the SandFly menu asks about every one.
    val item = Node("Wi-Fi", "Wi-Fi")
    assertEquals(false, ChartReading.isImage(item))
    assertEquals(null, ChartReading.chartOf(item))
    assertEquals(
      false,
      io.github.aaron_gh.sandfly.screenreader.menurules.RuleMath()
        .accept(org.robolectric.RuntimeEnvironment.getApplication(), item),
    )
  }

  @Test
  fun findsTheTableOfACell() {
    val target = cell("1,200", 2, 1)
    val rows =
      listOf(
        listOf(cell("Fruit", 0, 0), cell("Sold", 0, 1)),
        listOf(cell("Apples", 1, 0), cell("30", 1, 1)),
        listOf(cell("Pears", 2, 0), target),
        listOf(cell("Plums", 3, 0), cell("45", 3, 1)),
      )
    // Chrome gives each row collection info of its own.
    val rowNodes =
      rows.map { cells ->
        Node(null, null, *cells.toTypedArray()).apply {
          setCollectionInfo(CollectionInfoCompat.obtain(1, 2, false, 0))
        }
      }
    Node("Fruit sold", null, *rowNodes.toTypedArray()).apply {
      setCollectionInfo(CollectionInfoCompat.obtain(4, 2, false, 0))
    }
    val chart = ChartReading.chartOf(target)
    assertNotNull(chart)
    assertEquals(listOf(30.0, 1200.0, 45.0), chart!!.series[0].points.map { it.value })
  }

  @Test
  fun findsTheChartOfAPoint() {
    val mon = Node("Mon, 12", null, Node(text = "Mon"), role = "graphicsSymbol")
    Node(
      "Line chart of temperature",
      null,
      mon,
      Node("Tue, 15", null, Node(text = "Tue"), role = "graphicsSymbol"),
      Node("Wed, 9", null, Node(text = "Wed"), role = "graphicsSymbol"),
      role = "graphicsDocument",
    )
    val chart = ChartReading.chartOf(mon)
    assertNotNull(chart)
    assertEquals(Chart.Kind.LINE, chart!!.kind)
    assertEquals(3, chart.series[0].points.size)
  }

  @Test
  fun leavesOutChartDescriptions() {
    val point = Node("Thursday, Jan 1, 12:00 AM, 990. Users.")
    val users =
      Node(
        "Users, line 1 of 2 with 3 data points",
        null,
        point,
        Node("Thursday, Jan 1, 01:00 AM, 652. Users."),
        Node("Thursday, Jan 1, 02:00 AM, 965. Users."),
      )
    val average =
      Node(
        "Average, line 2 of 2 with 3 data points",
        null,
        Node("Thursday, Jan 1, 12:00 AM, 865. Average."),
        Node("Thursday, Jan 1, 01:00 AM, 832. Average."),
        Node("Thursday, Jan 1, 02:00 AM, 775. Average."),
      )
    val description =
      Node(
        null,
        null,
        Node(text = "Application users last 24 hours"),
        Node(text = "Line chart with 2 lines."),
        Node(text = "The chart has 1 X axis displaying Time. Data range: 23.2 hours."),
        Node(text = "The chart has 1 Y axis displaying Unique users. Data ranges from 652 to 10089."),
      )
    Node("Application users last 24 hours, Line chart with 2 lines.", null, description, Node(null, null, users, average))
    val chart = ChartReading.chartOf(point)!!
    assertEquals(listOf("Users", "Average"), chart.series.map { it.name })
    assertEquals(Chart.Kind.LINE, chart.kind)
    assertEquals("Application users last 24 hours", chart.title)
    assertEquals(990.0, chart.series[0].points[0].value, 0.0)
  }

  @Test
  fun readsSamsungHealthCharts() {
    // The trees of Samsung Health's Sleep screen and expanded sleep chart (GitHub issue 438).
    val summary =
      "Chart from Galaxy Watch9, Sleep time 6 hours 51 minutes, Bedtime 9:08\u202fPM, wake-up time " +
        "5:16\u202fAM,Awake19%,REM6%,Light50%,Deep23%,Galaxy Watch9, Double tap other records on " +
        "chart to view details."
    val sleep =
      Node(summary, null, Node(), Node(), Node(), Node()).apply { className = "android.widget.FrameLayout" }
    Node(summary, null, Node(null, null, sleep))
    val chart = ChartReading.chartOf(sleep)!!
    assertEquals("Chart from Galaxy Watch9", chart.title)
    assertEquals(listOf("Awake", "REM", "Light", "Deep"), chart.series.single().points.map { it.label })
    val menu = io.github.aaron_gh.sandfly.screenreader.menurules.RuleMath()
    val context = org.robolectric.RuntimeEnvironment.getApplication()
    assertEquals(true, menu.accept(context, sleep))

    // A chart with no data in the tree: read with AI.
    val oxygen = Node("Chart, Blood oxygen").apply { className = "android.view.View" }
    Node(null, null, oxygen, Node(null, null, Node(text = "100"), Node(text = "80")))
    assertEquals(null, ChartReading.chartOf(oxygen))
    assertEquals(true, ChartReading.isAppChart(oxygen))
    assertEquals(true, menu.accept(context, oxygen))

    val expanded =
      Node(
          ", Sleep time 6 hours 51 minutes, Bedtime 9:08\u202fPM, wake-up time 5:16\u202fAM,, Double " +
            "tap other records on chart to view details.",
          null,
          Node(),
          Node(),
        )
        .apply {
          className = "android.widget.FrameLayout"
          viewIdResourceName = "com.sec.android.app.shealth:id/id_xy_chart"
        }
    Node(null, null, expanded)
    assertEquals(null, ChartReading.chartOf(expanded))
    assertEquals(true, ChartReading.isAppChart(expanded))

    // Not charts: the Expand chart button, the sleep stages list, a heading.
    val button =
      Node("Expand chart").apply {
        className = "android.widget.Button"
        viewIdResourceName = "com.sec.android.app.shealth:id/sleep_menu_chart"
      }
    assertEquals(false, ChartReading.isAppChart(button))
    assertEquals(false, menu.accept(context, button))
    val stages =
      Node(
          "Awake, 1 hour 20 minutes, 19 percent,  Typical range,  REM, 25 minutes, 6 percent,  " +
            "Typical range,  Light, 3 hours 29 minutes, 52 percent,  Typical range,  Deep, 1 hour " +
            "37 minutes, 23 percent"
        )
        .apply { className = "android.view.View" }
    assertEquals(false, menu.accept(context, stages))
    assertEquals(false, ChartReading.isAppChart(Node("Chart", "Chart")))
    assertEquals(false, ChartReading.isAppChart(Node("Paragraph").apply { viewIdResourceName = "app:id/paragraph" }))
  }
}
