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

package io.github.aaron_gh.sandfly.screenreader.overview

/**
 * The order in which Previous app and Next app move through the recent apps. Opening an app puts it
 * first in the recent apps, so the order is kept from the first step until the home screen or an app
 * that the steps didn't open is shown. The app opened by the last step then comes first, and the
 * apps that were only stepped through stay where they were.
 *
 * Holds task ids and package names only.
 */
internal class AppStepOrder {
  private class Item(val key: Any, val packages: Set<String>)

  private var items = emptyList<Item>()

  /** The app opened by the last step, or the app on screen before the first step. */
  private var current: Item? = null
  private var stepping = false

  /** Packages shown before the first step and by the steps. */
  private val visited = HashSet<String>()
  private var lastStepAt = 0L

  /** Whether a step has opened an app since [start]. */
  var moved = false
    private set

  /** Starts at [index] in [tasks], or before the first task with -1. [front] is the app windows. */
  fun start(tasks: List<RecentTask>, index: Int, front: List<String>) {
    items = tasks.map { item(it) }
    current = items.getOrNull(index)
    stepping = true
    moved = false
    visited.clear()
    visited += front
  }

  fun onStep(task: RecentTask, now: Long) {
    val item = item(task)
    current = item
    visited += item.packages
    moved = true
    lastStepAt = now
  }

  /** Whether the next step continues the steps taken, with the app windows [front] on screen. */
  fun continues(front: List<String>, now: Long): Boolean =
    stepping && (front.isEmpty() || isOpening(now) || front.any { it in visited })

  /** Ends the steps when [packageName] isn't the app that the last step opened. */
  fun onAppShown(packageName: String, home: Boolean, now: Long) {
    if (stepping && !home) {
      if (current?.packages?.contains(packageName) == true) return
      if (isOpening(now)) {
        // The app before it, or another app that the opened one shows.
        visited += packageName
        return
      }
    }
    stepping = false
    if (!home) {
      items = items.filterNot { packageName in it.packages }
    }
  }

  fun end() {
    stepping = false
  }

  fun clear() {
    items = emptyList()
    current = null
    stepping = false
    moved = false
    visited.clear()
  }

  /** [tasks] in the order of the steps, with the app on screen in its place. */
  fun sequence(tasks: List<RecentTask>): List<RecentTask> = arrange(tasks, items.map { it.key })

  fun currentIndex(tasks: List<RecentTask>): Int = tasks.indexOfFirst { it.key == current?.key }

  /** [tasks] with the apps that were only stepped through where they were before the steps. */
  fun settled(tasks: List<RecentTask>): List<RecentTask> {
    val last = current?.key ?: return tasks
    // These were used after the last step.
    val newer = tasks.map { it.key }.takeWhile { it != last }.toSet()
    return arrange(tasks, items.map { it.key }.filter { it != last && it !in newer })
  }

  private fun isOpening(now: Long): Boolean = moved && now - lastStepAt < OPENING_MS

  private fun item(task: RecentTask) =
    Item(task.key, setOfNotNull(task.packageName, task.topPackage))

  /** Puts the tasks named by [keys] in that order, in the places that they have among [tasks]. */
  private fun arrange(tasks: List<RecentTask>, keys: List<Any>): List<RecentTask> {
    val byKey = tasks.associateBy { it.key }
    val order = keys.filter { it in byKey }
    val arranged = order.toSet()
    val next = order.iterator()
    return tasks.map { if (it.key in arranged) byKey.getValue(next.next()) else it }
  }

  companion object {
    /** How long after a step windows of other apps count as part of it. */
    const val OPENING_MS = 2_000L
  }
}
