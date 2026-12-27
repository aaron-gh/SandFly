package io.github.aaron_gh.sandfly.screenreader.report

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ReportLogCompactTest {

  @Test
  fun dropsActorsLinesAndShortensPipelineLines() {
    val long = "x".repeat(500)
    val log =
      "11-11 12:24:53.416  2407  2407 D talkback: Pipeline: execute() success=$long\n" +
        "11-11 12:24:53.417  2407  2407 D talkback: Actors: act() eventId=$long\n" +
        "11-11 12:24:53.418  2407  2407 D talkback: Other: kept\n"
    val lines = ProblemReportSender.compact(log).lines()
    assertEquals(3, lines.size)
    assertEquals(301, lines[0].length)
    assertEquals("11-11 12:24:53.418  2407  2407 D talkback: Other: kept", lines[1])
    assertEquals("", lines[2])
  }

  @Test
  fun pipelineFeedbackLinesKeepTheirEventAndActions() {
    val log =
      "12-27 21:24:07.898 21300 21300 D talkback: Pipeline: execute() feedback=Feedback{" +
        "eventId=type:EVENT_TYPE_GESTURE subtype:GESTURE_SWIPE_RIGHT displayId:0 time:161298682, " +
        "failovers=[Part= focusDirection= action=NAVIGATE  direction=1  targetNode= null  " +
        "defaultToInputFocus  scroll  wrap  inputMode=0  granularity=DEFAULT    ]}"
    assertEquals(
      "12-27 21:24:07.898 21300 21300 D talkback: Pipeline: execute() GESTURE_SWIPE_RIGHT: NAVIGATE",
      ProblemReportSender.compact(log),
    )
  }

  @Test
  fun dropsAndroidsWindowAndAudioTrackLines() {
    val log =
      "12-27 21:24:20.510 21300 28078 D AudioTrack: setVolume(1.000000, 1.000000) pid : 21300\n" +
        "12-27 21:24:20.529 21300 21300 I VRI[SandFlyPreferencesActivity]@98b0df7: Relayout\n" +
        "12-27 17:49:57.388  6756  6756 I InsetsController: onStateChanged: host=x\n" +
        "12-27 21:24:20.530 21300 21300 D talkback: Other: kept"
    assertEquals(
      "12-27 21:24:20.530 21300 21300 D talkback: Other: kept",
      ProblemReportSender.compact(log),
    )
  }

  @Test
  fun leavesOtherLogsAlone() {
    val log = "a\nb"
    assertEquals(log, ProblemReportSender.compact(log))
  }
}
