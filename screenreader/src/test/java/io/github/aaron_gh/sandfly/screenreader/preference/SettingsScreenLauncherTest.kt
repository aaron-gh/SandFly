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

package io.github.aaron_gh.sandfly.screenreader.preference

import android.app.Activity
import android.content.Intent
import io.github.aaron_gh.sandfly.screenreader.preference.base.SelectorMenuFragment
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.preference.BasePreferencesActivity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Checks where a settings screen opened by a command starts, and with which flags. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SettingsScreenLauncherTest {
  private val context = RuntimeEnvironment.getApplication()

  private val taskFlags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

  @Before
  fun setUp() {
    FormFactorUtils.initialize(context)
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
    SettingsScreenLauncher.install(context)
  }

  @After
  fun tearDown() {
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
  }

  private fun commandIntent(): Intent =
    Intent(context, SandFlyPreferencesActivity::class.java)
      .addFlags(taskFlags)
      .putExtra(BasePreferencesActivity.FRAGMENT_NAME, SelectorMenuFragment::class.java.name)

  @Test
  fun flagsOnTopDropOnlyTaskFlags() {
    val flags =
      taskFlags or
        Intent.FLAG_ACTIVITY_CLEAR_TOP or
        Intent.FLAG_ACTIVITY_MULTIPLE_TASK or
        Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
    assertEquals(
      Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS,
      SettingsScreenLauncher.flagsOnTop(flags),
    )
    assertEquals(0, SettingsScreenLauncher.flagsOnTop(0))
  }

  @Test
  fun withoutSettingsInFrontTheIntentKeepsItsFlags() {
    SettingsScreenLauncher.start(context, commandIntent())

    val started = shadowOf(context).nextStartedActivity
    assertEquals(taskFlags, started.flags and taskFlags)
  }

  @Test
  fun withSettingsInFrontTheScreenOpensOnTopWithoutTaskFlags() {
    val controller =
      Robolectric.buildActivity(SandFlyPreferencesActivity.SandFlySubSettings::class.java).setup()
    val settings = controller.get()
    assertSame(settings, SettingsScreenLauncher.frontScreen())

    SettingsScreenLauncher.start(context, commandIntent())

    val started = shadowOf(settings).nextStartedActivity
    assertEquals(0, started.flags and taskFlags)
    assertEquals(
      SelectorMenuFragment::class.java.name,
      started.getStringExtra(BasePreferencesActivity.FRAGMENT_NAME),
    )
    // Without FLAG_ACTIVITY_NEW_TASK, only an activity can start it: the application would throw.
    controller.pause().stop().destroy()
  }

  @Test
  fun settingsInTheBackgroundAreNotInFront() {
    val controller =
      Robolectric.buildActivity(SandFlyPreferencesActivity.SandFlySubSettings::class.java).setup()
    controller.pause()
    assertNull(SettingsScreenLauncher.frontScreen())

    SettingsScreenLauncher.start(context, commandIntent())

    assertEquals(taskFlags, shadowOf(context).nextStartedActivity.flags and taskFlags)
    controller.stop().destroy()
  }

  @Test
  fun otherActivitiesAreNotSettingsScreens() {
    val controller = Robolectric.buildActivity(Activity::class.java).setup()
    assertNull(SettingsScreenLauncher.frontScreen())
    controller.pause().stop().destroy()
  }
}
