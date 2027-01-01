/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils

import android.view.accessibility.AccessibilityEvent
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import org.junit.After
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
class SourceLookupsTest {
  private val clock = AtomicLong(1_000)
  private val probes = NodeQueryExecutor("test-source-lookups", 1, 1)
  private val lookups = SourceLookups(probes) { clock.get() }
  private val calls = AtomicInteger()
  private val type = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED

  @After fun stop() = probes.shutdown()

  /** A lookup that the window leaves unanswered: nothing, after the full wait. */
  private val unanswered: (String) -> String? = {
    calls.incrementAndGet()
    clock.addAndGet(5_000)
    null
  }

  private fun lookUp(window: Int, mainThread: Boolean = true, lookup: (String) -> String?) =
    lookups.lookUp("event", window, type, mainThread, { lookup(it) }, { "$it copy" })

  private fun lookUpRoot(window: Int, lookup: (String) -> String?) =
    lookups.lookUp("window", window, SourceLookups.ROOT, true, { lookup(it) }, { "$it copy" })

  @Test fun unansweredLookupOnTheMainThreadMarksOnlyItsWindow() {
    assertNull(lookUp(7, lookup = unanswered))
    assertTrue(lookups.isUnanswered(7))
    assertFalse(lookups.isUnanswered(8))
  }

  @Test fun otherThreadsAndEventsWithoutWindowsAlwaysWaitAndMarkNothing() {
    assertNull(lookUp(7, mainThread = false, lookup = unanswered))
    assertNull(lookUp(AccessibilityWindowInfoUtils.WINDOW_ID_NONE, lookup = unanswered))
    assertEquals(2, calls.get())
    assertFalse(lookups.isUnanswered(7))
    assertNull(lookUp(7, lookup = unanswered))
    assertEquals("node", lookUp(7, mainThread = false) { "node" })
  }

  @Test fun slowAnswerOrQuickNothingMarksNothing() {
    assertEquals("node", lookUp(7) { clock.addAndGet(5_000); "node" })
    assertNull(lookUp(7) { clock.addAndGet(100); null })
    assertFalse(lookups.isUnanswered(7))
  }

  @Test fun markedWindowIsAskedOnAWorkerWithABoundedWait() {
    lookUp(7, lookup = unanswered)
    val release = CountDownLatch(1)
    val started = System.nanoTime()
    val result =
      lookUp(7) {
        calls.incrementAndGet()
        release.await(5, TimeUnit.SECONDS)
        clock.addAndGet(5_000)
        null
      }
    val waitedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started)
    assertNull(result)
    assertTrue("waited $waitedMs ms", waitedMs < 2_000)
    // While that lookup runs, the next ones don't wait or ask.
    assertNull(lookUp(7) { calls.incrementAndGet(); "node" })
    release.countDown()
    waitForProbe()
    assertEquals(2, calls.get())
    // Still unanswered: the window stays marked.
    assertTrue(lookups.isUnanswered(7))
  }

  @Test fun quickAnswerOnTheWorkerIsUsedAndEndsTheMark() {
    lookUp(7, lookup = unanswered)
    var asked: String? = null
    assertEquals("node", lookUp(7) { asked = it; "node" })
    // The worker gets the copy, not the event the main thread is handling.
    assertEquals("event copy", asked)
    waitForProbe()
    assertFalse(lookups.isUnanswered(7))
    assertEquals("node", lookUp(7) { "node" })
  }

  @Test fun lateAnswerEndsTheMark() {
    lookUp(7, lookup = unanswered)
    val release = CountDownLatch(1)
    assertNull(lookUp(7) { release.await(5, TimeUnit.SECONDS); "node" })
    release.countDown()
    waitForProbe()
    assertFalse(lookups.isUnanswered(7))
  }

  @Test fun onlyTheNewestWindowsAreRemembered() {
    for (window in 1..SourceLookups.MAX_WINDOWS + 1) {
      lookUp(window, lookup = unanswered)
    }
    assertFalse(lookups.isUnanswered(1))
    assertTrue(lookups.isUnanswered(2))
    assertTrue(lookups.isUnanswered(SourceLookups.MAX_WINDOWS + 1))
  }

  @Test fun unansweredRootMarksItsWindowForSourceLookups() {
    assertNull(lookUpRoot(7, unanswered))
    assertTrue(lookups.isUnanswered(7))
    var asked: String? = null
    assertEquals("node", lookUp(7) { asked = it; "node" })
    assertEquals("event copy", asked)
    waitForProbe()
    assertFalse(lookups.isUnanswered(7))
  }

  @Test fun rootOfAMarkedWindowIsAskedOnAWorkerWithABoundedWait() {
    lookUp(7, lookup = unanswered)
    val release = CountDownLatch(1)
    var asked: String? = null
    val started = System.nanoTime()
    val result =
      lookUpRoot(7) {
        asked = it
        release.await(5, TimeUnit.SECONDS)
        clock.addAndGet(5_000)
        null
      }
    val waitedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started)
    assertNull(result)
    assertTrue("waited $waitedMs ms", waitedMs < 2_000)
    // While that lookup runs, source lookups in the window don't wait or ask.
    assertNull(lookUp(7) { calls.incrementAndGet(); "node" })
    release.countDown()
    waitForProbe()
    assertEquals("window copy", asked)
    assertEquals(1, calls.get())
    assertTrue(lookups.isUnanswered(7))
  }

  @Test fun rootOfAWindowThatAnswersIsAskedDirectly() {
    var asked: String? = null
    assertEquals("root", lookUpRoot(7) { asked = it; clock.addAndGet(100); "root" })
    assertEquals("window", asked)
    assertFalse(lookups.isUnanswered(7))
  }

  /** Waits until the worker has finished the lookup it runs. */
  private fun waitForProbe() {
    probes.submit { Unit }.get(5, TimeUnit.SECONDS)
  }
}
