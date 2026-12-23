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

package io.github.aaron_gh.sandfly.screenreader.contextmenu

import android.os.Looper
import android.view.Menu
import io.github.aaron_gh.sandfly.screenreader.ActorState
import io.github.aaron_gh.sandfly.screenreader.SandFlyService
import io.github.aaron_gh.sandfly.screenreader.contextmenu.ContextMenuItem.DeferredType
import io.github.aaron_gh.sandfly.utils.input.WindowEventInterpreter.EventInterpretation
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode
import org.robolectric.util.ReflectionHelpers

/**
 * R1172: an Editing menu item deferred until the windows are stable runs once, after a timeout,
 * when no stable-windows interpretation comes after the menu closes.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@LooperMode(LooperMode.Mode.PAUSED)
class ListMenuManagerDeferredActionTest {
  private lateinit var service: SandFlyService
  private lateinit var menus: ListMenuManager
  private var runs = 0

  @Before
  fun setUp() {
    service = Robolectric.buildService(SandFlyService::class.java).get()
    menus = ListMenuManager(service, { true }, ActorState(null), null, null, null)
  }

  private fun deferredCopy(): ListMenuManager.DeferredAction {
    val item = ContextMenu.createMenuItem(service, Menu.NONE, Menu.NONE, Menu.NONE, "Copy")
    item.setOnMenuItemClickListener {
      runs++
      true
    }
    item.setDeferredType(DeferredType.WINDOWS_STABLE)
    val action = ListMenuManager.DeferredAction(item, DeferredType.WINDOWS_STABLE)
    ReflectionHelpers.setField(menus, "deferredAction", action)
    menus.runWhenWindowsStableTimesOut(action)
    return action
  }

  private fun stableWindows() {
    val interpretation = EventInterpretation()
    interpretation.setWindowsStable(true)
    menus.handle(interpretation, null)
  }

  private fun idleFor(ms: Long) {
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
  }

  @Test
  fun runsAfterTheTimeoutWithoutStableWindows() {
    deferredCopy()
    idleFor(ListMenuManager.windowsStableTimeoutMs() - 1)
    assertEquals(0, runs)
    idleFor(1)
    assertEquals(1, runs)
    stableWindows()
    idleFor(ListMenuManager.windowsStableTimeoutMs())
    assertEquals(1, runs)
    assertNull(ReflectionHelpers.getField(menus, "deferredAction"))
  }

  @Test
  fun runsOnceWhenStableWindowsComeFirst() {
    deferredCopy()
    stableWindows()
    idleFor(0)
    assertEquals(1, runs)
    idleFor(ListMenuManager.windowsStableTimeoutMs())
    assertEquals(1, runs)
  }

  @Test
  fun aLaterMenuItemIsNotRunByTheEarlierTimeout() {
    deferredCopy()
    idleFor(ListMenuManager.windowsStableTimeoutMs() / 2)
    stableWindows()
    idleFor(0)
    assertEquals(1, runs)
    // A second item, chosen before the first one's timeout, waits for its own.
    deferredCopy()
    idleFor(ListMenuManager.windowsStableTimeoutMs() / 2)
    assertEquals(1, runs)
    idleFor(ListMenuManager.windowsStableTimeoutMs() / 2)
    assertEquals(2, runs)
  }
}
