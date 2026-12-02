/*
 * Copyright 2026 SandFly contributors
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

package com.google.android.accessibility.talkback.focusmanagement

import android.graphics.Rect
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.accessibility.utils.traversal.OrderedTraversalStrategy
import com.google.common.util.concurrent.MoreExecutors
import java.time.Duration
import java.util.concurrent.AbstractExecutorService
import java.util.concurrent.TimeUnit
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

/**
 * The whole order of a Jetpack Compose window is built on another thread once the window is quiet,
 * and saved only if nothing changed meanwhile.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TraversalTreeCacheBackgroundBuildTest {
  private val testWindow = 31
  private var nextId = 1L
  private var builds = 0
  private val realRead = TraversalTreeCache.readRootForBackground
  private val realExecutor = TraversalTreeCache.newBackgroundExecutor
  private lateinit var root: Node
  private lateinit var item: Node

  private inner class Node(val name: String, text: String? = null) :
    AccessibilityNodeInfoCompat(info(text)) {
    val kids = ArrayList<Node>()
    var up: Node? = null

    fun add(vararg children: Node): Node {
      for (child in children) {
        kids.add(child)
        child.up = this
      }
      return this
    }

    override fun getChildCount(): Int = kids.size

    override fun getChild(index: Int): AccessibilityNodeInfoCompat? {
      if (this === root && index == 0) {
        builds++
      }
      return kids[index]
    }

    override fun getParent(): AccessibilityNodeInfoCompat? = up

    override fun toString() = name
  }

  private fun info(text: String?) =
    AccessibilityNodeInfo.obtain().apply {
      ReflectionHelpers.setField(this, "mSourceNodeId", nextId++)
      ReflectionHelpers.setField(this, "mWindowId", testWindow)
      setBoundsInScreen(Rect(0, 0, 100, 100))
      isVisibleToUser = true
      this.text = text
      availableExtraData = listOf("androidx.compose.ui.semantics.id")
    }

  @Before
  fun setUp() {
    TraversalTreeCache.readRootForBackground = { root }
    TraversalTreeCache.newBackgroundExecutor = { MoreExecutors.newDirectExecutorService() }
    TraversalTreeCache.clear("test")
    event(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)
    TraversalTreeCache.startBackgroundBuilds("test.package")
    item = Node("item", text = "Item")
    root = Node("root").add(Node("list").add(item))
    // A swipe in the window finds Compose content, builds the whole order and saves it.
    assertNull(LocalTraversalOrder.start(item, root, /* buildFull= */ null))
    TraversalTreeCache.rememberPivot(item)
    TraversalTreeCache.put(root, OrderedTraversalStrategy(root))
    builds = 0
  }

  @After
  fun tearDown() {
    TraversalTreeCache.shutdown()
    TraversalTreeCache.readRootForBackground = realRead
    TraversalTreeCache.newBackgroundExecutor = realExecutor
    TraversalTreeCache.clear("test")
    event(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)
  }

  private fun event(type: Int, changes: Int = 0) {
    val event = AccessibilityEvent(type)
    ReflectionHelpers.setField(event, "mSourceWindowId", testWindow)
    if (changes != 0) {
      event.contentChangeTypes = changes
    }
    TraversalTreeCache.onAccessibilityEvent(event)
  }

  private fun subtreeChange() =
    event(
      AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED,
      AccessibilityEvent.CONTENT_CHANGE_TYPE_SUBTREE,
    )

  private fun idle(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

  @Test
  fun theOrderIsBuiltAgainOnceTheWindowIsQuiet() {
    subtreeChange()
    assertNull(TraversalTreeCache.rootFor(item))
    idle(100)
    // Another change: the window has not been quiet yet.
    subtreeChange()
    idle(100)
    assertEquals(0, builds)
    idle(60)
    assertEquals(1, builds)
    assertNotNull(TraversalTreeCache.rootFor(item))
  }

  @Test
  fun aNewScreenInTheSameWindowIsReadBeforeTheBackgroundOrderIsSaved() {
    val added = Node("parcels", text = "Parcels")
    val newRoot = Node("new root").add(added, item)
    TraversalTreeCache.readRootForBackground = { newRoot }

    subtreeChange()
    idle(150)

    assertSame(newRoot, TraversalTreeCache.rootFor(item))
    assertSame(newRoot, TraversalTreeCache.rootFor(added))
  }

  @Test
  fun anUnavailableWindowDoesNotSaveAnOrderFromTheKeptRoot() {
    TraversalTreeCache.readRootForBackground = { null }

    subtreeChange()
    idle(150)

    assertEquals(0, builds)
    assertNull(TraversalTreeCache.rootFor(item))
  }

  /** Runs tasks when the test says, so that events can arrive while a build runs. */
  private class ManualExecutor : AbstractExecutorService() {
    private val tasks = ArrayList<Runnable>()
    private var shut = false

    override fun execute(command: Runnable) {
      tasks.add(command)
    }

    fun runAll() {
      val run = ArrayList(tasks)
      tasks.clear()
      run.forEach { it.run() }
    }

    override fun shutdown() {
      shut = true
    }

    override fun shutdownNow(): MutableList<Runnable> {
      shut = true
      return ArrayList(tasks)
    }

    override fun isShutdown() = shut

    override fun isTerminated() = shut

    override fun awaitTermination(timeout: Long, unit: TimeUnit) = true
  }

  @Test
  fun anOrderBuiltWhileTheWindowChangedIsNotSavedAndIsBuiltAgain() {
    val executor = ManualExecutor()
    TraversalTreeCache.newBackgroundExecutor = { executor }
    subtreeChange()
    idle(150)
    executor.runAll()
    assertEquals(1, builds)
    // A change arrives while the order is being built.
    subtreeChange()
    idle(0)
    assertNull(TraversalTreeCache.rootFor(item))
    // Built again once the window is quiet.
    idle(150)
    executor.runAll()
    idle(0)
    assertEquals(2, builds)
    assertNotNull(TraversalTreeCache.rootFor(item))
  }

  @Test
  fun aWindowThatKeepsChangingIsNotBuiltAgainAndAgain() {
    val executor = ManualExecutor()
    TraversalTreeCache.newBackgroundExecutor = { executor }
    subtreeChange()
    for (i in 0 until 5) {
      idle(150)
      executor.runAll()
      subtreeChange()
      idle(0)
    }
    assertEquals(3, builds)
  }

  @Test
  fun noBuildWithoutRecentNavigationInTheWindow() {
    idle(31_000)
    subtreeChange()
    idle(200)
    assertEquals(0, builds)
    assertNull(TraversalTreeCache.rootFor(item))
  }

  @Test
  fun noBuildAfterShutdown() {
    TraversalTreeCache.shutdown()
    subtreeChange()
    idle(200)
    assertEquals(0, builds)
  }
}
