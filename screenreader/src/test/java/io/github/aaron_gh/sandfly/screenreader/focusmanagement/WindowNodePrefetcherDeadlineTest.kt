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

package io.github.aaron_gh.sandfly.screenreader.focusmanagement

import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A followed scroll skips its search when the list wasn't read in time. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WindowNodePrefetcherDeadlineTest {
  private fun node(packageName: String): AccessibilityNodeInfoCompat =
    AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain()).apply {
      this.packageName = packageName
    }

  @Test
  fun passedDeadlineReadsNothing() {
    val list = node("app.example")
    assertFalse(WindowNodePrefetcher.prefetch(list, OWN, SystemClock.uptimeMillis()))
    assertFalse(WindowNodePrefetcher.prefetchListRows(list, OWN, SystemClock.uptimeMillis()))
  }

  @Test
  fun listWithNothingToReadIsReadInTime() {
    assertTrue(
      WindowNodePrefetcher.prefetch(node("app.example"), OWN, SystemClock.uptimeMillis() + 300)
    )
  }

  @Test
  fun ownWindowHasNothingToWaitFor() {
    assertTrue(WindowNodePrefetcher.prefetch(node(OWN), OWN, SystemClock.uptimeMillis()))
  }

  private companion object {
    const val OWN = "io.github.aaron_gh.sandfly"
  }
}
