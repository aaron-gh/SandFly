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

package com.google.android.accessibility.talkback.compositor

import android.os.SystemClock
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat

/**
 * The item SandFly gave input focus to after moving its own focus there and speaking it, as Tab
 * does: the app's input focus event for it would say it again. Main thread.
 */
object OwnInputFocus {
  // How long after the request the app's event counts as its answer.
  private const val MAX_AGE_MS = 1_000L

  private var node: AccessibilityNodeInfoCompat? = null
  private var time = 0L

  /** Notes that SandFly is about to give [node] input focus, having already spoken it. */
  @JvmStatic
  fun note(node: AccessibilityNodeInfoCompat) {
    this.node = node
    time = SystemClock.uptimeMillis()
  }

  /**
   * Whether [source], the item of an input focus event, is the one SandFly gave input focus to
   * just before. Answers true once.
   */
  @JvmStatic
  fun take(source: AccessibilityNodeInfoCompat?): Boolean {
    val noted = node ?: return false
    if (SystemClock.uptimeMillis() - time > MAX_AGE_MS) {
      node = null
      return false
    }
    if (source == null || noted != source) {
      return false
    }
    node = null
    return true
  }
}
