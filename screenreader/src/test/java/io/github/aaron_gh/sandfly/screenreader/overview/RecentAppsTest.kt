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

import android.accessibilityservice.AccessibilityService
import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
import android.provider.Settings
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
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
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RecentAppsTest {
  class TestService : AccessibilityService() {
    override fun onAccessibilityEvent(event: android.view.accessibility.AccessibilityEvent?) {}

    override fun onInterrupt() {}
  }

  private val context: Application = RuntimeEnvironment.getApplication()

  @Before
  fun setUp() {
    FormFactorUtils.initialize(context)
    RecentAppSteps.stop()
    listOf("a", "b", "c", "keyboard").forEach { install(it) }
    Settings.Secure.putString(
      context.contentResolver,
      Settings.Secure.DEFAULT_INPUT_METHOD,
      "keyboard/.Service",
    )
  }

  @After
  fun tearDown() {
    RecentAppSteps.stop()
  }

  private fun install(name: String) {
    val packageManager = shadowOf(context.packageManager)
    val info =
      ActivityInfo().apply {
        packageName = name
        this.name = "$name.Main"
        applicationInfo = ApplicationInfo().apply { packageName = name }
      }
    packageManager.addOrUpdateActivity(info)
    packageManager.addIntentFilterForActivity(
      ComponentName(name, info.name),
      android.content.IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) },
    )
  }

  private fun show(vararg packages: String) = packages.forEach { RecentApps.onAppShown(context, it) }

  private fun listed() = RecentApps.tasks().map { it.packageName }

  @Test
  fun appsAreListedMostRecentFirst() {
    show("a", "b", "a", "a", "c")
    assertEquals(listOf("c", "a", "b"), listed())
  }

  @Test
  fun keyboardsSandFlyAndAppsWithoutAnIconAreLeftOut() {
    show("a", "keyboard", context.packageName, "com.example.permissions")
    assertEquals(listOf("a"), listed())
    assertFalse(RecentApps.canSwitch())
  }

  @Test
  fun theListIsBounded() {
    repeat(RecentApps.MAX_APPS + 5) {
      install("app$it")
      show("app$it")
    }
    assertEquals(RecentApps.MAX_APPS, listed().size)
    assertEquals("app${RecentApps.MAX_APPS + 4}", listed().first())
  }

  @Test
  fun openStartsTheAppAsItsIconDoes() {
    assertTrue(RecentApps.open(context, "a"))
    val intent = shadowOf(context).nextStartedActivity
    assertEquals(ComponentName("a", "a.Main"), intent.component)
    assertTrue(intent.hasCategory(Intent.CATEGORY_LAUNCHER))
    assertFalse(RecentApps.open(context, "gone"))
  }

  @Test
  fun stepsGoBackAndForwardWithoutReorderingTheList() {
    val service = Robolectric.setupService(TestService::class.java)
    show("c", "b", "a")
    assertTrue(RecentAppSteps.step(service, /* back= */ true))
    assertEquals("b", opened())
    assertTrue(RecentAppSteps.step(service, /* back= */ true))
    assertEquals("c", opened())
    assertTrue(RecentAppSteps.step(service, /* back= */ false))
    assertEquals("b", opened())
    assertEquals(listOf("b", "a", "c"), listed())
  }

  private fun opened(): String? {
    val name = shadowOf(context).nextStartedActivity?.component?.packageName
    name?.let { show(it) }
    return name
  }

  @Test
  fun stopClearsTheList() {
    show("a", "b")
    RecentAppSteps.stop()
    assertEquals(emptyList<String>(), listed())
  }
}
