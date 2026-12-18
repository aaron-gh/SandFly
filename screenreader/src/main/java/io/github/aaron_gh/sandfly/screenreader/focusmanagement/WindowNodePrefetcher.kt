/*
 * Copyright 2026 Backtalk contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */

package io.github.aaron_gh.sandfly.screenreader.focusmanagement

import android.os.Build
import android.os.SystemClock
import android.text.TextUtils
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.annotation.RequiresApi
import androidx.annotation.VisibleForTesting
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.utils.LongItem
import io.github.aaron_gh.sandfly.utils.WebInterfaceUtils
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * Reads the nodes of a window from the app on several threads at once, before the reading order is
 * built from them on the main thread.
 *
 * Building the order asks the app for one node at a time. Each request waits until the app's main
 * thread has finished what it is doing, and an app that redraws on every frame, such as One UI's
 * notification shade with five or more silent notifications, answers each one only after its next
 * frame: about 8 ms at 120 Hz, or over half a second for the shade. Requests from several threads
 * arrive together and are answered after the same frame, and each answer carries up to 50 nodes.
 * Android drops the extra nodes of an ordinary request when the next request has already been sent,
 * which during a build it always has, so these requests ask for them to be sent with the answer.
 *
 * The nodes land in Android's node cache. Events clear that cache on the main thread, so they stay
 * there until the build on the main thread is done.
 */
object WindowNodePrefetcher {
  private const val TAG = "SandFlyPrefetch"

  private const val THREADS = 8

  /** How long the main thread waits for the nodes before it reads the rest itself. */
  private const val MAX_WAIT_MS = 300L

  /** Stops a window with a very large or looped tree. */
  private const val MAX_NODES = 5000

  /**
   * How long after reading a window its order is built again without reading it first, as long as
   * no event has cleared part of the window from Android's node cache since. Its nodes are then
   * still in that cache, which a second walk would only copy again, and the order reads the few
   * that changed itself.
   */
  private const val WINDOW_AGAIN_MS = 2_000L

  private const val NO_WINDOW_ID = -1

  // The window read last for its order, and when, on the main thread.
  private var lastWindowId = NO_WINDOW_ID
  private var lastWindowReadMs = 0L

  private const val FLAGS =
    AccessibilityNodeInfo.FLAG_PREFETCH_SIBLINGS or
      AccessibilityNodeInfo.FLAG_PREFETCH_DESCENDANTS_HYBRID or
      AccessibilityNodeInfo.FLAG_PREFETCH_UNINTERRUPTIBLE

  /** Android keeps a request client for every thread that asks for nodes, so the threads stay. */
  private val executor by lazy {
    val number = AtomicInteger()
    Executors.newFixedThreadPool(THREADS) { runnable ->
      Thread(runnable, "$TAG-${number.incrementAndGet()}").apply { isDaemon = true }
    }
  }

  /** Threads reading nodes now. All of them can still be waiting for an app that stopped answering. */
  private val running = AtomicInteger()

  /**
   * Reads the nodes below [root] into Android's node cache, waiting at most [MAX_WAIT_MS]. Does
   * nothing for a window of [ownPackage]: its requests are answered on the main thread, which is
   * waiting here. Does nothing either while every thread is still waiting for an earlier window,
   * since none of them could start on this one.
   */
  /**
   * Reads the nodes of the window of [root] before its traversal order is built, as [prefetch]
   * does, unless that window was read within [WINDOW_AGAIN_MS]. Called on the main thread.
   */
  @JvmStatic
  fun prefetchWindow(root: AccessibilityNodeInfoCompat, ownPackage: String) {
    if (shouldReadWindow(root.windowId, SystemClock.uptimeMillis())) {
      prefetch(root, ownPackage)
    }
  }

  /**
   * Whether window [windowId] is to be read before its order is built at [now], and if so, notes
   * the read. Called on the main thread.
   */
  @VisibleForTesting
  @JvmStatic
  fun shouldReadWindow(windowId: Int, now: Long): Boolean {
    if (windowId == lastWindowId && now - lastWindowReadMs < WINDOW_AGAIN_MS) {
      return false
    }
    lastWindowId = windowId
    lastWindowReadMs = now
    return true
  }

  /**
   * Has window [windowId] be read again before its next order, as after its nodes were cleared from
   * Android's node cache. Called on the main thread.
   */
  @JvmStatic
  fun forgetWindow(windowId: Int) {
    if (windowId == lastWindowId) {
      lastWindowId = NO_WINDOW_ID
    }
  }

  /**
   * Has the window read last be read again before its next order when [event] clears part of it
   * from Android's node cache: a subtree change or a scroll there. An app whose list reports subtree
   * changes many times a second has none of the list's nodes in the cache by the next swipe, and
   * the order then read them one request at a time. Called on the main thread.
   */
  @JvmStatic
  fun onAccessibilityEvent(event: AccessibilityEvent) {
    onEvent(event.windowId, event.eventType, event.contentChangeTypes)
  }

  @VisibleForTesting
  @JvmStatic
  fun onEvent(windowId: Int, eventType: Int, contentChangeTypes: Int) {
    if (
      lastWindowId != NO_WINDOW_ID &&
        (windowId == lastWindowId || windowId == NO_WINDOW_ID) &&
        clearsCachedNodes(eventType, contentChangeTypes)
    ) {
      lastWindowId = NO_WINDOW_ID
    }
  }

  /**
   * Whether an event of [eventType] with [contentChangeTypes] makes Android clear the nodes below its
   * source from its node cache.
   */
  @JvmStatic
  fun clearsCachedNodes(eventType: Int, contentChangeTypes: Int): Boolean =
    when (eventType) {
      AccessibilityEvent.TYPE_VIEW_SCROLLED,
      AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> true
      AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED ->
        contentChangeTypes and
          (AccessibilityEvent.CONTENT_CHANGE_TYPE_SUBTREE or
            AccessibilityEvent.CONTENT_CHANGE_TYPE_PANE_DISAPPEARED) != 0
      else -> false
    }

  /** A scroll check can share this deadline between a row read and the full list read. */
  @JvmStatic
  fun readDeadline(): Long = SystemClock.uptimeMillis() + MAX_WAIT_MS

  /**
   * Returns false when the nodes were not all read before [deadline], or not read at all because
   * the threads are busy or the deadline has passed: a search then reads the missing nodes itself,
   * one request at a time. Returns true when there was nothing to read here.
   */
  @JvmStatic
  @JvmOverloads
  fun prefetch(
    root: AccessibilityNodeInfoCompat,
    ownPackage: String,
    deadline: Long = readDeadline(),
  ): Boolean {
    val start = SystemClock.uptimeMillis()
    if (
      Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        TextUtils.equals(root.packageName, ownPackage)
    ) {
      return true
    }
    if (running.get() >= THREADS || start >= deadline) {
      return false
    }
    val walk = Walk(deadline)
    walk.submit(root.unwrap(), inLongItem = LongItem.isInLongItem(root) || LongItem.isLongItem(root))
    val finished = walk.await()
    if (LogUtils.shouldLog(Log.DEBUG)) {
      Log.d(
        TAG,
        "Read ${walk.nodes.get()} nodes in ${SystemClock.uptimeMillis() - start} ms" +
          if (finished) "" else ", not all of them",
      )
    }
    return finished
  }

  /** The most parents whose children [prefetchChildren] reads. */
  private const val MAX_PARENTS = 32

  private const val CHILDREN_FLAGS =
    AccessibilityNodeInfo.FLAG_PREFETCH_SIBLINGS or AccessibilityNodeInfo.FLAG_PREFETCH_UNINTERRUPTIBLE

  /**
   * Reads the children of each of [parents] into Android's node cache, with one request per parent,
   * all at once, waiting at most [MAX_WAIT_MS]. A request reads up to 50 nodes. Null entries and
   * parents of fewer than two children are passed over. The caller makes sure that the nodes are
   * not in SandFly's own windows, whose requests are answered on the main thread.
   */
  @JvmStatic
  fun prefetchChildren(parents: List<AccessibilityNodeInfoCompat?>) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || running.get() >= THREADS) {
      return
    }
    val read =
      parents.asSequence().filterNotNull().distinct().filter { it.childCount > 1 }.take(MAX_PARENTS)
        .map { it.unwrap() }.toList()
    if (read.isEmpty()) {
      return
    }
    val done = CountDownLatch(read.size)
    val stopped = AtomicBoolean()
    for (parent in read) {
      try {
        executor.execute {
          running.incrementAndGet()
          try {
            if (!stopped.get()) {
              parent.getChild(0, CHILDREN_FLAGS)
            }
          } catch (e: RuntimeException) {
            Log.w(TAG, "Could not read children", e)
          } finally {
            running.decrementAndGet()
            done.countDown()
          }
        }
      } catch (e: RejectedExecutionException) {
        done.countDown()
      }
    }
    try {
      done.await(MAX_WAIT_MS, TimeUnit.MILLISECONDS)
    } catch (e: InterruptedException) {
      Thread.currentThread().interrupt()
    }
    stopped.set(true)
  }

  /**
   * Fills Android's cache for a small, positionable list. Start the reads of its top-level rows
   * together because each request can wait for the app's next frame.
   */
  @JvmStatic
  fun prefetchListRows(
    root: AccessibilityNodeInfoCompat,
    ownPackage: String,
    deadline: Long,
  ): Boolean {
    if (
      Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        TextUtils.equals(root.packageName, ownPackage) ||
        running.get() >= THREADS ||
        root.childCount !in 2..16 ||
        SystemClock.uptimeMillis() >= deadline
    ) {
      return false
    }
    val walk = Walk(deadline, stopOnFailure = true)
    val raw = root.unwrap()
    for (index in 0 until raw.childCount) {
      walk.submit(raw, inLongItem = false, rowIndex = index)
    }
    walk.await()
    return true
  }

  /** Read the parts of two adjacent rows using the same per-row reads as [prefetchListRows]. */
  @JvmStatic
  fun readRowParts(
    row: AccessibilityNodeInfoCompat,
    neighbor: AccessibilityNodeInfoCompat,
    ownPackage: String,
    deadline: Long,
  ): Boolean {
    if (
      Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        row.packageName == null ||
        !TextUtils.equals(row.packageName, neighbor.packageName) ||
        TextUtils.equals(row.packageName, ownPackage) ||
        running.get() >= THREADS ||
        row.childCount + neighbor.childCount !in 2..16 ||
        SystemClock.uptimeMillis() >= deadline
    ) {
      return false
    }
    val walk = Walk(deadline, stopOnFailure = true)
    for (parent in listOf(row.unwrap(), neighbor.unwrap())) {
      for (index in 0 until parent.childCount) {
        walk.submit(parent, inLongItem = false, rowIndex = index)
      }
    }
    walk.await()
    return true
  }

  /**
   * Warm only the siblings of child zero, which the app already returned. Never descend into
   * their subtrees. The caller still reads the children in order and checks the result.
   */
  @JvmStatic
  fun warmListSiblings(root: AccessibilityNodeInfoCompat, ownPackage: String, deadline: Long) {
    if (
      Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        root.packageName.isNullOrEmpty() || TextUtils.equals(root.packageName, ownPackage) ||
        running.get() >= THREADS || root.childCount !in 4..24 ||
        SystemClock.uptimeMillis() >= deadline
    ) {
      return
    }
    val walk = Walk(deadline, stopOnFailure = true, rowsOnly = true)
    val raw = root.unwrap()
    for (index in 1 until raw.childCount) {
      walk.submit(raw, inLongItem = false, rowIndex = index)
    }
    walk.await()
  }

  @RequiresApi(Build.VERSION_CODES.TIRAMISU)
  private class Walk(
    private val deadline: Long,
    private val stopOnFailure: Boolean = false,
    private val rowsOnly: Boolean = false,
  ) {
    private val lock = ReentrantLock()
    private val finished = lock.newCondition()
    private var pending = 0
    @Volatile private var stopped = false
    /** Nodes compare by window and node ID. */
    private val seen = ConcurrentHashMap.newKeySet<AccessibilityNodeInfo>()
    val nodes = AtomicInteger()

    fun submit(node: AccessibilityNodeInfo, inLongItem: Boolean, rowIndex: Int = -1) {
      lock.withLock { pending++ }
      try {
        executor.execute {
          running.incrementAndGet()
          try {
            if (rowIndex < 0) {
              readChildren(node, inLongItem)
            } else if (!stopped) {
              if (rowsOnly) {
                if (SystemClock.uptimeMillis() < deadline) node.getChild(rowIndex, 0)
              } else {
                readChild(node, rowIndex, inLongItem)
              }
            }
          } catch (e: Throwable) {
            if (!stopOnFailure && e !is RuntimeException) throw e
            if (stopOnFailure) stopped = true
            Log.w(TAG, "Could not read nodes", e)
          } finally {
            running.decrementAndGet()
            done()
          }
        }
      } catch (e: RejectedExecutionException) {
        done()
      }
    }

    private fun done() {
      lock.withLock {
        pending--
        if (pending == 0) {
          finished.signalAll()
        }
      }
    }

    private fun readChildren(node: AccessibilityNodeInfo, inLongItem: Boolean) {
      // The order reads only the paragraphs in view of a long item. Reading all of them, over 400 in
      // a long ChatGPT answer, took the whole wait after every scroll.
      if (inLongItem && node.childCount > LongItem.MANY_CHILDREN) {
        return
      }
      for (i in 0 until node.childCount) {
        if (stopped) {
          return
        }
        readChild(node, i, inLongItem)
      }
    }

    private fun readChild(node: AccessibilityNodeInfo, index: Int, inLongItem: Boolean) {
      val child = node.getChild(index, FLAGS) ?: return
      if (nodes.incrementAndGet() >= MAX_NODES) {
        stopped = true
        return
      }
      val compat = AccessibilityNodeInfoCompat.wrap(child)
      // The order is not built inside web content, which is read through its own actions.
      if (child.childCount > 0 && seen.add(child) && !WebInterfaceUtils.supportsWebActions(compat)) {
        submit(child, inLongItem || LongItem.isLongItem(compat))
      }
    }

    /** Returns whether every node was read before the deadline. */
    fun await(): Boolean {
      val done =
        lock.withLock {
          while (pending > 0) {
            val left = deadline - SystemClock.uptimeMillis()
            if (left <= 0) {
              break
            }
            finished.await(left, TimeUnit.MILLISECONDS)
          }
          pending == 0
        }
      stopped = true
      return done
    }
  }
}
