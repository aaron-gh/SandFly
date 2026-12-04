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

package io.github.aaron_gh.sandfly.screenreader.scripting

import android.app.Application
import android.os.Looper
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScriptWindowActivityTest {
  private val context: Application = RuntimeEnvironment.getApplication()
  private val dialogs = ScriptDialogs(context)
  private val events = mutableListOf<String>()

  @After
  fun closeAll() {
    dialogs.close()
    idle()
  }

  @Test
  fun backClosesTheTopWindowThenTheActivity() {
    open(1, "Notes")
    val activity = start().get()
    assertEquals("Notes", activity.title)
    assertEquals("a", ScriptWindows.front)

    open(2, "Note")
    assertNull(shadowOf(context).nextStartedActivity)
    assertEquals("Note", activity.title)

    activity.onBackPressedDispatcher.onBackPressed()
    assertEquals("Notes", activity.title)
    assertEquals(listOf("close 2"), events)
    assertTrue(dialogs.hasOpen("a"))

    activity.onBackPressedDispatcher.onBackPressed()
    assertEquals(listOf("close 2", "close 1"), events)
    assertFalse(dialogs.hasOpen("a"))
  }

  @Test
  fun windowsOutliveAnActivityThatAndroidDestroys() {
    open(1, "Notes")
    val first = start()
    val intent = first.get().intent
    dialogs.add("a", 1, JSONObject("""{"type":"label","id":"l","label":"L"}"""), null)
    idle()
    first.pause().stop().destroy()

    assertTrue(dialogs.hasOpen("a"))
    assertNull(ScriptWindows.front)
    val again = Robolectric.buildActivity(ScriptWindowActivity::class.java, intent).setup().get()
    assertEquals("Notes", again.title)
    assertEquals(emptyList<String>(), events)
  }

  @Test
  fun removingTheActivityClosesItsWindows() {
    open(1, "Notes")
    val activity = start()
    activity.get().finish()
    activity.pause().stop().destroy()

    assertEquals(listOf("close 1"), events)
    assertFalse(dialogs.hasOpen("a"))
  }

  @Test
  fun anActivityWithoutItsScriptCloses() {
    open(1, "Notes")
    val intent = shadowOf(context).nextStartedActivity
    dialogs.close("a")
    idle()

    val activity = Robolectric.buildActivity(ScriptWindowActivity::class.java, intent).create().get()
    assertTrue(activity.isFinishing)
  }

  @Test
  fun aWindowOpenedAfterTheLastOneStartsTheActivityAgain() {
    open(1, "Notes")
    val first = start()
    dialogs.close("a", 1)
    idle()
    open(2, "Note")

    val next = start()
    first.pause().stop().destroy()
    assertEquals("Note", next.get().title)
    assertEquals(listOf("close 1"), events)
  }

  private fun open(id: Int, title: String) {
    val items = JSONArray("""[{"type":"edit","id":"e","label":"E"}]""")
    dialogs.activityForm("a", "Script A", id, title, items) {
      events += it.getString("event") + " " + it.getInt("dialog")
    }
    idle()
  }

  private fun start(): ActivityController<ScriptWindowActivity> =
    Robolectric.buildActivity(ScriptWindowActivity::class.java, shadowOf(context).nextStartedActivity).setup()

  private fun idle() = shadowOf(Looper.getMainLooper()).idle()
}
