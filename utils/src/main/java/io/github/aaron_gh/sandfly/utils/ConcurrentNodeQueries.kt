/* Copyright 2026 SandFly contributors. Licensed under the Apache License, Version 2.0. */
package io.github.aaron_gh.sandfly.utils

import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.Trace
import android.util.Log
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import java.util.IdentityHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Future
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.function.Supplier

/** Independent web-node reads with bounded queues and bounded joins. */
object ConcurrentNodeQueries {
  private const val TAG = "WebNodeQueries"
  private const val THREADS = 8
  private const val PATH_WAIT_MS = 80L
  private const val TREE_WAIT_MS = 300L
  private const val FLAGS = AccessibilityNodeInfo.FLAG_PREFETCH_DESCENDANTS_HYBRID or
    AccessibilityNodeInfo.FLAG_PREFETCH_UNINTERRUPTIBLE
  private val executor = NodeQueryExecutor(TAG, THREADS, 16)
  private val liveRegionExecutor = NodeQueryExecutor("WebLiveRegions", THREADS, 16)

  @JvmStatic fun start() { executor.start(); liveRegionExecutor.start() }
  @JvmStatic fun shutdown() { executor.shutdown(); liveRegionExecutor.shutdown() }
  @JvmStatic fun cancel(read: Future<*>) { executor.cancel(read) }

  @JvmStatic fun canRead(node: AccessibilityNodeInfoCompat) = eligible(node)

  private fun eligible(node: AccessibilityNodeInfoCompat) =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && node.windowId >= 0 &&
      !PackageManagerUtils.isSandFlyPackage(node.packageName)

  @JvmStatic
  fun <T> readAlongsidePath(node: AccessibilityNodeInfoCompat, read: Supplier<T>): Future<T>? {
    if (!eligible(node) || !WebInterfaceUtils.supportsWebActions(node)) return null
    return try { executor.submit { read.get() } } catch (_: RejectedExecutionException) { null }
  }

  /** Absent entries were not answered in this attempt; null entries are confirmed removed. */
  @JvmStatic
  fun refreshForRecovery(nodes: List<AccessibilityNodeInfoCompat>, maxWaitMs: Long): Map<AccessibilityNodeInfoCompat, AccessibilityNodeInfoCompat?> =
    readForRecovery(nodes, maxWaitMs, true) { if (it.refresh()) it else null }

  data class ParentRead(val child: AccessibilityNodeInfoCompat, val parent: AccessibilityNodeInfoCompat)

  /** An optional current-link check; an old child's saved parent ID alone proves no membership. */
  @JvmStatic
  fun refreshParentsForRecovery(nodes: List<AccessibilityNodeInfoCompat>, maxWaitMs: Long): Map<AccessibilityNodeInfoCompat, ParentRead?> {
    if (nodes.size > THREADS * 2) return emptyMap()
    val end = SystemClock.uptimeMillis() + minOf(PATH_WAIT_MS, maxWaitMs.coerceAtLeast(0))
    return readForRecovery(nodes, maxWaitMs, false) { copy ->
      if (!copy.refresh() || SystemClock.uptimeMillis() >= end || Thread.currentThread().isInterrupted) null
      else copy.getParent(0)?.let { ParentRead(copy, it) }
    }
  }

  private fun <T> readForRecovery(nodes: List<AccessibilityNodeInfoCompat>, maxWaitMs: Long,
    allowCallerRead: Boolean, readNode: (AccessibilityNodeInfoCompat) -> T?): Map<AccessibilityNodeInfoCompat, T?> {
    if (nodes.isEmpty() || maxWaitMs <= 0 || !executor.isAccepting || !eligible(nodes[0])) return emptyMap()
    data class Answer<T>(val node: AccessibilityNodeInfoCompat, val refreshed: T?)
    val pending = nodes.take(64)
    val answers = ConcurrentLinkedQueue<Answer<T>>()
    val done = CountDownLatch(pending.size)
    val stopped = AtomicBoolean()
    val tasks = mutableListOf<Future<*>>()
    val end = SystemClock.uptimeMillis() + minOf(PATH_WAIT_MS, maxWaitMs)
    try {
      for (original in pending) {
        if (Thread.currentThread().isInterrupted || SystemClock.uptimeMillis() >= end) break
        val copy = AccessibilityNodeInfoCompat.obtain(original)
        val read = {
          try {
            if (!stopped.get() && !Thread.currentThread().isInterrupted && SystemClock.uptimeMillis() < end) {
              val value = readNode(copy)
              if (!stopped.get()) answers.add(Answer(original, value))
            }
          } catch (failure: RuntimeException) { Log.w(TAG, "Could not refresh saved node", failure) }
          finally { done.countDown() }
        }
        try { tasks.add(executor.submit { read() }) }
        catch (_: RejectedExecutionException) {
          if (allowCallerRead) read() else done.countDown()
        }
      }
      done.await((end - SystemClock.uptimeMillis()).coerceAtLeast(0), TimeUnit.MILLISECONDS)
    } catch (_: InterruptedException) { Thread.currentThread().interrupt() }
    finally { stopped.set(true); tasks.forEach(executor::cancel) }
    return answers.associate { it.node to it.refreshed }
  }

  private fun walk(root: AccessibilityNodeInfoCompat, recurse: Boolean, stopAfter: Int,
    maxWaitMs: Long, flags: Int = FLAGS, descend: (AccessibilityNodeInfoCompat) -> Boolean = { true },
    maxReads: Int = 5000,
    accepts: (AccessibilityNodeInfoCompat) -> Boolean): BoundedNodeWalk.Result<AccessibilityNodeInfoCompat> {
    val end = SystemClock.uptimeMillis() + maxWaitMs.coerceIn(0, TREE_WAIT_MS)
    return BoundedNodeWalk<AccessibilityNodeInfoCompat>(executor, { (end - SystemClock.uptimeMillis()).coerceAtLeast(0) },
      { it.childCount }, { AccessibilityNodeInfoCompat.obtain(it) },
      { parent, index -> parent.getChild(index, flags) }, accepts,
      { recurse && descend(it) }, stopAfter, maxReads = maxReads).run(root)
  }

  /**
   * Whether a descendant of [root] shown on the screen matches [filter], reading at most [maxNodes]
   * nodes, on worker threads for at most [maxWaitMs]. An app busy drawing, such as One UI Home as
   * it shows its pages again, answers each read late; the main thread then waits only [maxWaitMs].
   * Not found in time counts as no match.
   */
  @JvmStatic
  fun hasMatchingVisibleDescendant(root: AccessibilityNodeInfoCompat, filter: Filter<AccessibilityNodeInfoCompat>,
    maxNodes: Int, maxWaitMs: Long): Boolean {
    if (!eligible(root) || !executor.isAccepting) {
      return AccessibilityNodeInfoUtils.hasMatchingVisibleDescendant(root, filter, maxNodes)
    }
    val result = walk(root, true, 1, maxWaitMs, descend = { it.isVisibleToUser }, maxReads = maxNodes) {
      it.isVisibleToUser && filter.accept(it)
    }
    if (!result.complete && result.matches == 0) {
      Log.d(TAG, "Visible descendant search stopped after %d ms".format(maxWaitMs))
    }
    return result.matches > 0
  }

  @JvmStatic
  fun hasExactlyOneVisibleChild(parent: AccessibilityNodeInfoCompat): Boolean {
    val web = eligible(parent) && WebInterfaceUtils.supportsWebActions(parent)
    if (!eligible(parent) || parent.childCount < (if (web) THREADS else 2)) {
      return AccessibilityNodeInfoUtils.hasExactlyOneVisibleChild(parent)
    }
    // One UI Home's pages are the children of its pager. While it draws its Apps screen or Home
    // screen it answers each read late, and five pages read one at a time held the main thread for
    // 0.7 s. Not answered in time counts as more than one.
    val result = walk(parent, false, 2, if (web) TREE_WAIT_MS else APP_CHILDREN_WAIT_MS, flags = 0) {
      it.isVisibleToUser
    }
    // One answer alone cannot prove that there is no second visible child.
    return result.complete && result.matches == 1
  }

  /** How long the main thread waits for the children of a node outside web content. */
  private const val APP_CHILDREN_WAIT_MS = 50L

  private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

  /**
   * Whether the app of [node] answers a read of [node] within [maxWaitMs], read on a worker thread.
   * An app busy drawing, such as One UI Home as it shows its Apps screen, answers every read late,
   * and many reads of its nodes on the main thread then hold up touches. If the answer is late,
   * [onLateAnswer] runs on the main thread once it comes or the read fails, unless workers have
   * been stopped. True without a read where workers don't read the node: before Android 13, in
   * SandFly's own windows, and while workers are stopped or all busy.
   */
  @JvmStatic
  fun answersWithin(node: AccessibilityNodeInfoCompat, maxWaitMs: Long, onLateAnswer: Runnable): Boolean =
    answersWithin(node, maxWaitMs, onLateAnswer) { it.refresh() }

  @VisibleForTesting
  internal fun answersWithin(node: AccessibilityNodeInfoCompat, maxWaitMs: Long, onLateAnswer: Runnable,
    read: (AccessibilityNodeInfoCompat) -> Unit): Boolean {
    if (!eligible(node) || !executor.isAccepting) return true
    val copy = AccessibilityNodeInfoCompat.obtain(node)
    // WAITING until the read ends in time (ANSWERED) or the caller stops waiting (LATE).
    val state = AtomicInteger(WAITING)
    val answered = CountDownLatch(1)
    try {
      executor.submit {
        try {
          read(copy)
        } catch (failure: RuntimeException) {
          Log.w(TAG, "Could not read the node to check that its app answers", failure)
        } finally {
          // Marked before the waiting caller wakes, so it can't take an answer in time as late.
          val inTime = state.compareAndSet(WAITING, ANSWERED)
          answered.countDown()
          if (!inTime && executor.isAccepting) mainHandler.post(onLateAnswer)
        }
      }
    } catch (_: RejectedExecutionException) {
      return true
    }
    try {
      answered.await(maxWaitMs.coerceAtLeast(0), TimeUnit.MILLISECONDS)
    } catch (_: InterruptedException) {
      Thread.currentThread().interrupt()
    }
    return !state.compareAndSet(WAITING, LATE)
  }

  private const val WAITING = 0
  private const val ANSWERED = 1
  private const val LATE = 2

  @JvmStatic
  fun hasMatchingDescendant(root: AccessibilityNodeInfoCompat, filter: Filter<AccessibilityNodeInfoCompat>): Boolean {
    if (!eligible(root) || !WebInterfaceUtils.supportsWebActions(root)) {
      return AccessibilityNodeInfoUtils.hasMatchingDescendant(root, filter)
    }
    return walk(root, true, 1, TREE_WAIT_MS) { filter.accept(it) }.matches > 0
  }

  data class DocumentSearch(val node: AccessibilityNodeInfoCompat?, val complete: Boolean)

  @JvmStatic
  fun findDocument(root: AccessibilityNodeInfoCompat, matches: Filter<AccessibilityNodeInfoCompat>, maxWaitMs: Long): DocumentSearch? {
    if (!eligible(root)) return null
    if (maxWaitMs <= 0) return DocumentSearch(null, false)
    if (matches.accept(root)) return DocumentSearch(root, true)
    val result = walk(root, true, 1, maxWaitMs, flags = 0,
      descend = { !WebInterfaceUtils.supportsWebActions(it) }) { matches.accept(it) }
    return DocumentSearch(result.found, result.complete || result.found != null)
  }

  interface LiveRegionRead {
    fun finish(): Map<AccessibilityEvent, Boolean>
    fun cancel()
  }

  /** Only the explicitly prepared batch uses workers; unprepared events keep the normal path. */
  @JvmStatic
  fun beginLiveRegions(events: List<AccessibilityEvent>, maxDepth: Int): LiveRegionRead {
    data class Answer(val original: AccessibilityEvent, val assertive: Boolean)
    val eligible = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) emptyList()
      else events.filter { it.windowId >= 0 && !PackageManagerUtils.isSandFlyPackage(it.packageName) }
    val answers = ConcurrentLinkedQueue<Answer>()
    val stopped = AtomicBoolean()
    val tasks = mutableListOf<Future<*>>()
    val end = SystemClock.uptimeMillis() + TREE_WAIT_MS
    for (original in eligible) {
      val copy = AccessibilityEvent.obtain(original)
      try {
        tasks.add(liveRegionExecutor.submit {
          Trace.beginSection("WebNodes.liveRegion.read")
          try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !stopped.get() && !Thread.currentThread().isInterrupted && SystemClock.uptimeMillis() < end) {
              var node = copy.getSource(AccessibilityNodeInfo.FLAG_PREFETCH_ANCESTORS or
                AccessibilityNodeInfo.FLAG_PREFETCH_UNINTERRUPTIBLE)
              var depth = 0
              var result: Boolean? = null
              while (node != null && depth <= maxDepth && !stopped.get() && !Thread.currentThread().isInterrupted && SystemClock.uptimeMillis() < end) {
                val live = node.liveRegion
                if (live != View.ACCESSIBILITY_LIVE_REGION_NONE) {
                  result = live == View.ACCESSIBILITY_LIVE_REGION_ASSERTIVE
                  break
                }
                if (depth == maxDepth) { result = false; break }
                node = node.getParent(AccessibilityNodeInfo.FLAG_PREFETCH_ANCESTORS or
                  AccessibilityNodeInfo.FLAG_PREFETCH_UNINTERRUPTIBLE)
                depth++
              }
              if (node == null) result = false
              if (!stopped.get()) result?.let { answers.add(Answer(original, it)) }
            }
          } catch (failure: RuntimeException) { Log.w(TAG, "Could not read live region", failure) }
          finally { Trace.endSection() }
        })
      } catch (_: RejectedExecutionException) {}
    }
    return object : LiveRegionRead {
      // Called on the main thread before focus speech: takes the answers already in without
      // waiting, and leaves the rest to the caller's synchronous check.
      override fun finish(): Map<AccessibilityEvent, Boolean> {
        cancel()
        val result = IdentityHashMap<AccessibilityEvent, Boolean>()
        answers.forEach { result[it.original] = it.assertive }
        return result
      }
      override fun cancel() { stopped.set(true); tasks.forEach(liveRegionExecutor::cancel) }
    }
  }
}
