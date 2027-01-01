/*
 * Copyright 2027 SandFly contributors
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

package io.github.aaron_gh.sandfly.screenreader.report

import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.os.Looper
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class InspectNotesTest {
  private val context: Context = RuntimeEnvironment.getApplication()

  private val button =
    AccessibilityNodeInfoCompat.wrap(
      AccessibilityNodeInfo().apply {
        className = "android.widget.Button"
        packageName = "com.example"
        text = "Secret text"
      }
    )

  @Before
  @After
  fun clear() {
    InspectNotes.clear()
    ReportNotes.inspect.clear()
  }

  private fun lines(): List<String> = ReportNotes.inspect.read().orEmpty().lines()

  @Test
  fun noItem_notesSourceAndTasks() {
    InspectNotes.onNoItem(context, "SandFly menu")
    val line = lines().single()
    assertTrue(line, line.endsWith(" SandFly menu: no item. Tasks: none"))
  }

  @Test
  fun startThenResume_notesBothWithoutText() {
    InspectNotes.onStarted(context, "Command", button)
    InspectNotes.onCreated()
    InspectNotes.onResumed()
    // Later resumes, such as after returning to the screen, aren't noted.
    InspectNotes.onResumed()
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(InspectNotes.RESUME_WAIT_MS))
    val lines = lines()
    assertEquals(lines.toString(), 3, lines.size)
    assertTrue(lines[0], lines[0].contains("Command: Button in com.example, item details started"))
    assertTrue(lines[1], lines[1].contains("Item details created "))
    assertTrue(lines[2], lines[2].contains("Item details resumed "))
    assertFalse(lines.toString(), lines.any { it.contains("Secret") })
  }

  @Test
  fun startWithoutResume_notesIt() {
    InspectNotes.onStarted(context, "Command", button)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(InspectNotes.RESUME_WAIT_MS))
    val last = lines().last()
    assertTrue(last, last.contains("Item details not resumed 3000 ms after the start, not created"))
  }

  @Test
  fun resumeWithoutStart_isNotNoted() {
    InspectNotes.onCreated()
    InspectNotes.onResumed()
    assertEquals(null, ReportNotes.inspect.read())
  }

  @Test
  fun failure_notesTheException() {
    InspectNotes.onFailed(context, "Command", button, IllegalStateException("x"))
    val line = lines().single()
    assertTrue(line, line.contains("not started: java.lang.IllegalStateException"))
  }

  @Test
  fun taskText_namesActivitiesById() {
    val info =
      ActivityManager.RecentTaskInfo().apply {
        taskId = 12
        baseActivity = ComponentName("io.github.aaron_gh.sandfly", "a.b.ItemDetailsActivity")
        topActivity = ComponentName("io.github.aaron_gh.sandfly", "a.b.ItemDetailsActivity")
        numActivities = 1
        isRunning = true
      }
    assertEquals(
      "task 12, base ItemDetailsActivity, top ItemDetailsActivity, 1 activities, running",
      InspectNotes.taskText(info),
    )
    assertEquals("no info", InspectNotes.taskText(null))
  }
}
