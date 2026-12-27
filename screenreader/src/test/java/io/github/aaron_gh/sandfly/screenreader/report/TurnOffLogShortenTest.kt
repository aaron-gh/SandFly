package io.github.aaron_gh.sandfly.screenreader.report

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TurnOffLogShortenTest {

  private val head = "12-27 17:51:37.461 pid 6756\nApp in front: android\n\n"

  private fun line(i: Int) = "12-27 17:43:%02d.000  6756  6756 D talkback: Line %05d".format(i % 60, i)

  @Test
  fun recentTurnOffKeepsItsWholeLog() {
    val log = (0 until 1000).joinToString("\n") { line(it) }
    assertEquals(head + log, TurnOffLog.shorten(head + log, recent = true))
  }

  @Test
  fun olderTurnOffKeepsItsHeadAndTheEndOfItsLog() {
    val log = (0 until 1000).joinToString("\n") { line(it) }
    val shortened = TurnOffLog.shorten(head + log, recent = false)
    assertTrue(shortened.startsWith(head))
    assertTrue(shortened.endsWith(line(999)))
    assertTrue(shortened.length - head.length <= 10_000)
    assertTrue(shortened.substring(head.length).startsWith("12-27 17:43:"))
  }

  @Test
  fun androidsWindowLinesAreLeftOut() {
    val log = "12-27 17:49:57.388  6756  6756 I InsetsController: onStateChanged\n" + line(1)
    assertEquals(head + line(1), TurnOffLog.shorten(head + log, recent = true))
  }
}
