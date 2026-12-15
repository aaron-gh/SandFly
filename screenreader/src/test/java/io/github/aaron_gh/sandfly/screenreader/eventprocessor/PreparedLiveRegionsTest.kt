/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.screenreader.eventprocessor

import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.ConcurrentNodeQueries.LiveRegionRead
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@LooperMode(LooperMode.Mode.PAUSED)
class PreparedLiveRegionsTest {
  private class Node(
    private val ancestor: Node? = null,
    region: Int = View.ACCESSIBILITY_LIVE_REGION_NONE,
    web: Boolean = true,
    private val window: Int = 7,
  ) : AccessibilityNodeInfoCompat(
    AccessibilityNodeInfo.obtain(View(RuntimeEnvironment.getApplication()))
  ) {
    val reads = mutableListOf<Int?>()

    init {
      packageName = "example.site"
      liveRegion = region
      if (web) addAction(ACTION_NEXT_HTML_ELEMENT)
    }

    override fun getWindowId() = window
    override fun getParent(): Node? {
      reads.add(null)
      return ancestor
    }
    override fun getParent(prefetchingStrategy: Int): Node? {
      reads.add(prefetchingStrategy)
      return ancestor
    }
  }

  @Test fun synchronousCheckRequestsAncestorsButStopsAtTheNearestRegion() {
    val urgent = Node(region = View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE)
    val polite = Node(urgent, View.ACCESSIBILITY_LIVE_REGION_POLITE)
    val changed = Node(polite)
    assertFalse(ProcessorEventQueue.isAssertiveLiveRegionChange(changed))
    assertEquals(listOf(AccessibilityNodeInfoCompat.FLAG_PREFETCH_ANCESTORS or
      AccessibilityNodeInfoCompat.FLAG_PREFETCH_UNINTERRUPTIBLE), changed.reads)
    assertTrue(polite.reads.isEmpty())
    assertTrue(urgent.reads.isEmpty())
    assertTrue(ProcessorEventQueue.isAssertiveLiveRegionChange(Node(Node(urgent))))
    assertTrue(urgent.reads.isEmpty())
  }

  @Test fun synchronousCheckKeepsTheDepthBoundAndMissingSourceBehaviour() {
    assertFalse(ProcessorEventQueue.isAssertiveLiveRegionChange(null))
    val urgent = Node(region = View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE)
    var child = urgent
    repeat(8) { child = Node(child) }
    assertTrue(ProcessorEventQueue.isAssertiveLiveRegionChange(child))
    assertFalse(ProcessorEventQueue.isAssertiveLiveRegionChange(Node(child)))
    assertTrue(urgent.reads.isEmpty())
  }

  @Test fun nativeOrUnknownWindowKeepsOrdinaryParentReads() {
    for (node in listOf(Node(web = false), Node(window = -1))) {
      assertFalse(ProcessorEventQueue.isAssertiveLiveRegionChange(node))
      assertEquals(listOf<Int?>(null), node.reads)
    }
  }

  @Test @Config(sdk = [32]) fun preTiramisuWebAlertsKeepOrdinaryParentReads() {
    val child = Node(Node(region = View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE))
    assertTrue(ProcessorEventQueue.isAssertiveLiveRegionChange(child))
    assertEquals(listOf<Int?>(null), child.reads)
  }

  private fun change(label: String) =
    AccessibilityEvent.obtain(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED).apply { contentDescription = label }
  private fun focus() = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED).apply {
    contentDescription = "focus"
    val node = AccessibilityNodeInfo.obtain(View(RuntimeEnvironment.getApplication())).apply {
      addAction(AccessibilityNodeInfo.ACTION_NEXT_HTML_ELEMENT)
    }
    shadowOf(this).setSourceNode(node)
  }

  @Test fun earlyReadsAreJoinedOnceAndTheAlertStillPrecedesFocusSpeech() {
    var starts = 0; var finishes = 0; var fallbacks = 0
    val handled = mutableListOf<String>()
    val queue = ProcessorEventQueue({ e, _ -> handled.add(e.contentDescription.toString()) },
      { fallbacks++; false }, { changes ->
        starts++
        object : LiveRegionRead {
          override fun finish(): Map<AccessibilityEvent, Boolean> {
            finishes++
            return changes.associateWith { it.contentDescription == "alert" }
          }
          override fun cancel() { fail("An unchanged batch must be consumed") }
        }
      })
    queue.onAccessibilityEvent(change("alert"), null)
    queue.onAccessibilityEvent(change("polite"), null)
    val focus = focus()
    queue.prepareWebFocus(focus)
    assertEquals(1, starts)
    assertEquals(0, finishes)
    assertTrue(handled.isEmpty())
    queue.onAccessibilityEvent(focus, null)
    assertEquals(listOf("alert", "focus"), handled)
    assertEquals(1, finishes)
    assertEquals(0, fallbacks)
  }

  @Test fun aNewContentChangeCancelsAnEarlierAnswerAndRechecksAlertState() {
    var cancelled = 0; var finishes = 0
    val handled = mutableListOf<String>()
    val queue = ProcessorEventQueue({ e, _ -> handled.add(e.contentDescription.toString()) },
      { true }, { changes -> object : LiveRegionRead {
        override fun finish(): Map<AccessibilityEvent, Boolean> {
          finishes++; return changes.associateWith { false }
        }
        override fun cancel() { cancelled++ }
      } })
    queue.onAccessibilityEvent(change("old alert"), null)
    val focus = focus()
    queue.prepareWebFocus(focus)
    queue.onAccessibilityEvent(change("new alert"), null)
    queue.onAccessibilityEvent(focus, null)
    assertEquals(1, cancelled)
    assertEquals(0, finishes)
    assertEquals(listOf("old alert", "new alert", "focus"), handled)
  }

  @Test fun missingPreparedAnswersUseTheOriginalClassifier() {
    var fallbacks = 0
    val handled = mutableListOf<String>()
    val queue = ProcessorEventQueue({ e, _ -> handled.add(e.contentDescription.toString()) },
      { fallbacks++; true }, { object : LiveRegionRead {
        override fun finish(): Map<AccessibilityEvent, Boolean> = emptyMap()
        override fun cancel() {}
      } })
    queue.onAccessibilityEvent(change("alert"), null)
    val focus = focus()
    queue.prepareWebFocus(focus)
    queue.onAccessibilityEvent(focus, null)
    assertEquals(1, fallbacks)
    assertEquals(listOf("alert", "focus"), handled)
  }

  @Test fun clearingFeedbackCancelsOutstandingReads() {
    var cancelled = false
    val queue = ProcessorEventQueue({ _, _ -> }, { false }, { object : LiveRegionRead {
      override fun finish(): Map<AccessibilityEvent, Boolean> = error("Cancelled read was used")
      override fun cancel() { cancelled = true }
    } })
    queue.onAccessibilityEvent(change("change"), null)
    queue.prepareWebFocus(focus())
    queue.clearQueue()
    assertTrue(cancelled)
  }

  @Test fun htmlMoveCanStartReadsBeforeThereIsAFocusSource() {
    val handled = mutableListOf<String>()
    var started = false
    val queue = ProcessorEventQueue({ e, _ -> handled.add(e.contentDescription.toString()) },
      { error("The queued region was already read") }, { changes ->
        started = true
        object : LiveRegionRead {
          override fun finish() = changes.associateWith { it.contentDescription == "urgent" }
          override fun cancel() = error("The batch belongs to this focus")
        }
      })
    queue.onAccessibilityEvent(change("urgent"), null)
    queue.onAccessibilityEvent(change("polite"), null)
    val pending = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED)
    pending.action = AccessibilityNodeInfo.ACTION_NEXT_HTML_ELEMENT
    pending.contentDescription = "target"
    queue.startRegionReads(pending)
    assertTrue(started)
    assertTrue(handled.isEmpty())
    shadowOf(pending).setSourceNode(focus().source)
    queue.onAccessibilityEvent(pending, null)
    assertEquals(listOf("urgent", "target"), handled)
  }

  @Test fun anotherFocusWithTheSameQueuedChangesMustCheckThemAgain() {
    val handled = mutableListOf<String>()
    var cancelled = 0
    var fallbacks = 0
    val queue = ProcessorEventQueue({ e, _ -> handled.add(e.contentDescription.toString()) },
      { fallbacks++; true }, {
        object : LiveRegionRead {
          override fun finish(): Map<AccessibilityEvent, Boolean> = error("Wrong focus event")
          override fun cancel() { cancelled++ }
        }
      })
    queue.onAccessibilityEvent(change("urgent"), null)
    queue.startRegionReads(focus())
    queue.onAccessibilityEvent(focus(), null)
    assertEquals(1, cancelled)
    assertEquals(1, fallbacks)
    assertEquals(listOf("urgent", "focus"), handled)
  }

  @Test fun failedHtmlTargetDoesNotSupplyAnAnswerToAnotherFocus() {
    var cancelled = 0
    val handled = mutableListOf<String>()
    val queue = ProcessorEventQueue({ e, _ -> handled.add(e.contentDescription.toString()) },
      { true }, { object : LiveRegionRead {
        override fun finish(): Map<AccessibilityEvent, Boolean> = error("Used cancelled read")
        override fun cancel() { cancelled++ }
      } })
    queue.onAccessibilityEvent(change("urgent"), null)
    queue.startRegionReads(AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED))
    queue.cancelPreparedRegions()
    queue.onAccessibilityEvent(focus(), null)
    assertEquals(1, cancelled)
    assertEquals(listOf("urgent", "focus"), handled)
  }

  @Test fun anUnpreparedFocusClassifiesSynchronouslyWithoutStartingOptionalWorkers() {
    var starts = 0
    var classifications = 0
    val handled = mutableListOf<String>()
    val queue = ProcessorEventQueue({ e, _ -> handled.add(e.contentDescription.toString()) },
      { classifications++; true }, { starts++; error("Unprepared focus must not start a batch") })
    queue.onAccessibilityEvent(change("alert"), null)
    queue.onAccessibilityEvent(focus(), null)
    assertEquals(0, starts)
    assertEquals(1, classifications)
    assertEquals(listOf("alert", "focus"), handled)
  }

  @Test @Config(sdk = [26]) fun aWindowChangeOnAndroidEightInvalidatesWithoutNewerApis() {
    val queue = ProcessorEventQueue({ _, _ -> }, { false })
    queue.onAccessibilityEvent(AccessibilityEvent.obtain(AccessibilityEvent.TYPE_WINDOWS_CHANGED), null)
    queue.clearQueue()
  }
}
