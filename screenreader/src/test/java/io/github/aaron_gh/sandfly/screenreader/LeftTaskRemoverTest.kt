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
import java.time.Duration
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
  private var overview = false

  @Before
  fun setUp() {
    app = RuntimeEnvironment.getApplication()
    LeftTaskRemover.resetForTesting()
    LeftTaskRemover.installForTesting(app)
    LeftTaskRemover.isHome = { _, name -> name == HOME }
    LeftTaskRemover.isOverviewInFront = { overview }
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
    shown(OTHER)
    screen.pause().stop()
    shown(HOME)
    settle()
    assertEquals(1, removals)
  }

  @Test
  fun homeAfterAnotherApp_waitsForTheHomeScreenToSettle() {
    shown(OTHER)
    shown(HOME)
    idle()
    assertEquals(0, removals)
    settle()
    assertEquals(1, removals)
  }

  @Test
  fun homeRightAfterSandFly_keepsTasks() {
    val screen = startScreen()
    shown(HOME)
    screen.pause().stop()
    settle()
    shown(HOME)
    settle()
    assertEquals(0, removals)
  }

  @Test
  fun homeBeforeScreenStops_removesOnceStopped() {
    val screen = startScreen()
    shown(OTHER)
    screen.pause()
    // Shown while SandFly's screen is still started, as after Back from another app's screen.
    shown(HOME)
    settle()
    assertEquals(0, removals)
    screen.stop()
    settle()
    assertEquals(1, removals)
  }

  @Test
  fun systemUiAndOwnOverlays_dontCountAsAnotherApp() {
    val screen = startScreen()
    screen.pause().stop()
    shown("com.android.systemui")
    LeftTaskRemover.onAppShown(app, app.packageName, false)
    shown(HOME)
    settle()
    assertEquals(0, removals)
  }

  @Test
  fun ownOverlay_doesntCountAsSandFlyScreen() {
    shown(OTHER)
    LeftTaskRemover.onAppShown(app, app.packageName, false)
    shown(HOME)
    settle()
    assertEquals(1, removals)
  }

  @Test
  fun screenOfAnotherProcess_countsAsSandFlyUsedLast() {
    shown(OTHER)
    // Such as the tutorial, whose activities this process's callbacks don't see.
    LeftTaskRemover.onAppShown(app, app.packageName, true)
    shown(HOME)
    settle()
    assertEquals(0, removals)

    shown(OTHER)
    shown(HOME)
    settle()
    assertEquals(1, removals)
  }

  @Test
  fun overviewInFront_keepsTasks() {
    overview = true
    shown(OTHER)
    shown(HOME)
    settle()
    assertEquals(0, removals)

    overview = false
    shown(HOME)
    settle()
    assertEquals(1, removals)
  }

  @Test
  fun anotherAppBeforeSettling_keepsTasks() {
    shown(OTHER)
    shown(HOME)
    shown(OTHER)
    settle()
    assertEquals(0, removals)
  }

  @Test
  fun removedOnce_untilAnotherAppIsUsedAgain() {
    shown(OTHER)
    shown(HOME)
    settle()
    shown(HOME)
    settle()
    assertEquals(1, removals)

    shown(OTHER)
    shown(HOME)
    settle()
    assertEquals(2, removals)
  }

  @Test
  fun taskLeft_triesAgainAtNextHome() {
    removeAll = false
    shown(OTHER)
    shown(HOME)
    settle()
    shown(HOME)
    settle()
    assertEquals(2, removals)
  }

  @Test
  fun staysInRecents_scriptWindowsEditorsAndShownTasks() {
    val pkg = "io.github.aaron_gh.sandfly.screenreader"
    val settings = "$pkg.preference.SandFlyPreferencesActivity"
    assertTrue(LeftTaskRemover.staysInRecents("$pkg.scripting.ScriptWindowActivity", null, false))
    assertTrue(LeftTaskRemover.staysInRecents(settings, "$pkg.scripting.ScriptCodeActivity", false))
    assertTrue(
      LeftTaskRemover.staysInRecents(null, "$pkg.notificationlist.NotificationReplyActivity", false)
    )
    assertTrue(LeftTaskRemover.staysInRecents(settings, settings, true))
    assertFalse(LeftTaskRemover.staysInRecents(settings, settings, false))
    assertFalse(
      LeftTaskRemover.staysInRecents("$pkg.trainingcommon.TrainingActivity", null, false)
    )
  }

  private fun shown(packageName: String) = LeftTaskRemover.onAppShown(app, packageName, false)

  private fun startScreen(): ActivityController<Activity> =
    Robolectric.buildActivity(Activity::class.java).create().start().resume()

  private fun idle() = shadowOf(Looper.getMainLooper()).idle()

  private fun settle() =
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(LeftTaskRemover.SETTLE_MS))

  private companion object {
    const val HOME = "com.example.launcher"
    const val OTHER = "com.example.app"
  }
}
