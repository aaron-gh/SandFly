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

package io.github.aaron_gh.sandfly.screenreader

import android.app.Activity
import android.app.Application
import android.os.Looper
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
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
class LeftTaskRemoverTest {
  private lateinit var app: Application
  private var removals = 0
  private var removeAll = true

  @Before
  fun setUp() {
    app = RuntimeEnvironment.getApplication()
    LeftTaskRemover.resetForTesting()
    LeftTaskRemover.installForTesting(app)
    LeftTaskRemover.isHome = { _, name -> name == HOME }
    LeftTaskRemover.remover = {
      removals++
      removeAll
    }
  }

  @After
  fun tearDown() {
    LeftTaskRemover.resetForTesting()
  }

  @Test
  fun homeAfterAnotherApp_removesTasks() {
    val screen = startScreen()
    LeftTaskRemover.onAppShown(app, OTHER)
    screen.pause().stop()
    LeftTaskRemover.onAppShown(app, HOME)
    assertEquals(1, removals)
  }

  @Test
  fun homeRightAfterSandFly_keepsTasks() {
    val screen = startScreen()
    LeftTaskRemover.onAppShown(app, HOME)
    screen.pause().stop()
    idle()
    LeftTaskRemover.onAppShown(app, HOME)
    assertEquals(0, removals)
  }

  @Test
  fun homeBeforeScreenStops_removesOnceStopped() {
    val screen = startScreen()
    LeftTaskRemover.onAppShown(app, OTHER)
    screen.pause()
    // Shown while SandFly's screen is still started, as after Back from another app's screen.
    LeftTaskRemover.onAppShown(app, HOME)
    assertEquals(0, removals)
    screen.stop()
    idle()
    assertEquals(1, removals)
  }

  @Test
  fun systemUiAndOwnWindows_dontCountAsAnotherApp() {
    val screen = startScreen()
    screen.pause().stop()
    LeftTaskRemover.onAppShown(app, "com.android.systemui")
    LeftTaskRemover.onAppShown(app, app.packageName)
    LeftTaskRemover.onAppShown(app, HOME)
    assertEquals(0, removals)
  }

  @Test
  fun removedOnce_untilSandFlyScreenStartsAgain() {
    LeftTaskRemover.onAppShown(app, OTHER)
    LeftTaskRemover.onAppShown(app, HOME)
    LeftTaskRemover.onAppShown(app, OTHER)
    LeftTaskRemover.onAppShown(app, HOME)
    assertEquals(1, removals)

    val screen = startScreen()
    screen.pause().stop()
    LeftTaskRemover.onAppShown(app, OTHER)
    LeftTaskRemover.onAppShown(app, HOME)
    assertEquals(2, removals)
  }

  @Test
  fun shownTaskLeft_triesAgainAtNextHome() {
    removeAll = false
    LeftTaskRemover.onAppShown(app, OTHER)
    LeftTaskRemover.onAppShown(app, HOME)
    LeftTaskRemover.onAppShown(app, HOME)
    assertEquals(2, removals)
  }

  @Test
  fun affectedMakers() {
    assertTrue(LeftTaskRemover.isAffectedMaker("OnePlus"))
    assertTrue(LeftTaskRemover.isAffectedMaker("OPPO"))
    assertTrue(LeftTaskRemover.isAffectedMaker("realme"))
    assertFalse(LeftTaskRemover.isAffectedMaker("Google"))
    assertFalse(LeftTaskRemover.isAffectedMaker(null))
  }

  private fun startScreen(): ActivityController<Activity> =
    Robolectric.buildActivity(Activity::class.java).create().start().resume()

  private fun idle() = shadowOf(Looper.getMainLooper()).idle()

  private companion object {
    const val HOME = "com.example.launcher"
    const val OTHER = "com.example.app"
  }
}
