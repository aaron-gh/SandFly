package io.github.aaron_gh.sandfly.screenreader.report

import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StallLogTest {
  private val detector = StallDetector()

  @Test
  fun pingsAndNothingWhileTheMainThreadAnswers() {
    assertEquals(StallDetector.PING, detector.tick(0, true))
    assertEquals(StallDetector.NOTHING, detector.tick(4_000, true))
    assertNull(detector.answered(4_500))
    assertEquals(StallDetector.PING, detector.tick(5_000, true))
  }

  @Test
  fun noPingWhileTheScreenIsOff() {
    assertEquals(StallDetector.NOTHING, detector.tick(0, false))
    assertEquals(StallDetector.PING, detector.tick(5_000, true))
  }

  @Test
  fun recordsEachStageOnceAndReportsTheStallWhenAnswered() {
    detector.tick(0, true)
    assertEquals(StallDetector.NOTHING, detector.tick(2_500, true))
    assertEquals(5_000L, detector.tick(5_000, true))
    assertEquals(StallDetector.NOTHING, detector.tick(7_500, true))
    assertEquals(10_000L, detector.tick(10_000, true))
    assertEquals(StallDetector.NOTHING, detector.tick(15_000, true))
    assertEquals(30_000L, detector.tick(30_000, true))
    assertEquals(60_000L, detector.tick(60_000, true))
    assertEquals(StallDetector.NOTHING, detector.tick(90_000, true))
    assertEquals(95_000L, detector.answered(95_000))
    assertEquals(StallDetector.PING, detector.tick(100_000, true))
  }

  @Test
  fun aStallGoesOnBeingRecordedAfterTheScreenTurnsOff() {
    detector.tick(0, true)
    assertEquals(5_000L, detector.tick(5_000, false))
    assertEquals(10_000L, detector.tick(10_000, false))
  }

  @Test
  fun checksStopWithTheScreenOff_onceThePostHasRun() {
    assertTrue(detector.keepsChecking(true))
    assertFalse(detector.keepsChecking(false))
    detector.tick(0, true)
    // Posted just before the screen turned off: checked until the main thread runs it.
    assertTrue(detector.keepsChecking(false))
    assertNull(detector.answered(1_000))
    assertFalse(detector.keepsChecking(false))
  }

  @Test
  fun aStallThatStartsJustBeforeTheScreenTurnsOff_isRecordedFromItsStart() {
    detector.tick(0, true)
    assertTrue(detector.keepsChecking(false))
    assertEquals(StallDetector.NOTHING, detector.tick(2_500, false))
    assertEquals(5_000L, detector.tick(5_000, false))
    assertTrue(detector.keepsChecking(false))
    assertEquals(7_000L, detector.answered(7_000))
    assertFalse(detector.keepsChecking(false))
    // The screen on again: a new post, timed from then.
    assertEquals(StallDetector.PING, detector.tick(60_000, true))
    assertEquals(StallDetector.NOTHING, detector.tick(62_500, true))
  }

  @Test
  fun aStallShorterThanAndroidsInputTimeout_isNotRecorded() {
    detector.tick(0, true)
    assertEquals(StallDetector.NOTHING, detector.tick(4_999, true))
    assertNull(detector.answered(4_999))
  }

  @Test
  fun checksTwiceAsOftenOnlyWhileTheScreenIsOn() {
    assertEquals(2_500L, StallDetector.checkInterval(true))
    assertEquals(5_000L, StallDetector.checkInterval(false))
  }

  @Test
  fun pruneKeepsTheNewestRecords() {
    val dir = Files.createTempDirectory("stalls").toFile()
    listOf(100L, 300L, 200L, 400L).forEach { File(dir, "$it.txt").writeText("x") }
    StallLog.prune(dir, 2)
    assertEquals(setOf("300.txt", "400.txt"), dir.list()!!.toSet())
    dir.deleteRecursively()
  }
}
