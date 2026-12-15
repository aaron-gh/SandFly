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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ResolveInfo
import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.HomeScreenPages
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Scroll left and Scroll right fling the pages of the home screen instead of performing the page
 * action (report 1068), and only there.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LauncherFlingTest {
  private val context: Context = RuntimeEnvironment.getApplication()

  /** The OnePlus screen of the report. */
  private val screen = Rect(0, 0, 1240, 2772)

  @Before
  fun setUp() {
    HomeScreenPages.invalidate()
  }

  @After
  fun tearDown() {
    HomeScreenPages.invalidate()
  }

  private fun setHomeApp(packageName: String) {
    val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    shadowOf(context.packageManager)
      .addResolveInfoForIntent(
        home,
        ResolveInfo().apply {
          activityInfo =
            ActivityInfo().apply {
              this.packageName = packageName
              name = "$packageName.Launcher"
            }
        },
      )
  }

  @Suppress("DEPRECATION")
  private fun node(
    packageName: String,
    viewId: String?,
    className: String = "android.widget.ScrollView",
    vararg actions: AccessibilityActionCompat,
  ): AccessibilityNodeInfoCompat {
    val info = AccessibilityNodeInfo.obtain()
    info.packageName = packageName
    info.viewIdResourceName = viewId
    info.className = className
    info.isScrollable = true
    val compat = AccessibilityNodeInfoCompat.wrap(info)
    actions.forEach { compat.addAction(it) }
    return compat
  }

  @Test
  fun novaWorkspace_ofTheHomeApp_isTheWorkspace() {
    setHomeApp(NOVA)
    val workspace =
      node(
        NOVA,
        "$NOVA:id/workspace",
        actions = arrayOf(AccessibilityActionCompat.ACTION_PAGE_LEFT),
      )
    assertTrue(LauncherFling.isWorkspace(context, workspace))
  }

  @Test
  fun workspace_ofAnAppThatIsNotTheHomeApp_isNotTheWorkspace() {
    setHomeApp(NOVA)
    val other =
      node(
        "com.android.launcher3",
        "com.android.launcher3:id/workspace",
        actions = arrayOf(AccessibilityActionCompat.ACTION_PAGE_RIGHT),
      )
    assertFalse(LauncherFling.isWorkspace(context, other))
  }

  @Test
  fun workspace_thatDoesNotPageSideways_isNotTheWorkspace() {
    setHomeApp(NOVA)
    val workspace =
      node(
        NOVA,
        "$NOVA:id/workspace",
        actions = arrayOf(AccessibilityActionCompat.ACTION_SCROLL_FORWARD),
      )
    assertFalse(LauncherFling.isWorkspace(context, workspace))
  }

  @Test
  fun workspaceId_orLauncher3WorkspaceClass_pagingSideways_isTheWorkspace() {
    assertTrue(
      LauncherFling.isWorkspace(
        "com.android.launcher3:id/workspace",
        "android.widget.ScrollView",
        pagesSideways = true,
      )
    )
    assertTrue(
      LauncherFling.isWorkspace(null, "com.android.launcher3.Workspace", pagesSideways = true)
    )
  }

  @Test
  fun folders_appList_recentApps_andOtherViews_areNotTheWorkspace() {
    for (id in
      listOf(
        "com.android.launcher3:id/folder_content",
        "com.android.launcher3:id/apps_list_view",
        "com.android.launcher3:id/overview_panel",
        "com.android.launcher3:id/workspace_page",
        "workspace",
      )) {
      assertFalse(id, LauncherFling.isWorkspace(id, "android.widget.ScrollView", true))
    }
    assertFalse(LauncherFling.isWorkspace(null, "android.widget.ScrollView", true))
    assertFalse(LauncherFling.isWorkspace(null, null, true))
  }

  @Test
  fun workspace_thatDoesNotPageSideways_isNeverTheWorkspace() {
    assertFalse(
      LauncherFling.isWorkspace(
        "com.android.launcher3:id/workspace",
        "com.android.launcher3.Workspace",
        pagesSideways = false,
      )
    )
  }

  @Test
  fun scrollLeft_flingsLeft_acrossTheMiddleOfTheWorkspace() {
    val line = LauncherFling.flingLine(screen, screen, left = true)
    assertNotNull(line)
    line!!
    // The workspace inside 8% of the screen on each side: 99 to 1141, 221 to 2551.
    assertEquals(1386f, line[0], 0.5f)
    assertEquals(99 + 1042 * 0.8f, line[1], 0.5f)
    assertEquals(99 + 1042 * 0.2f, line[2], 0.5f)
  }

  @Test
  fun scrollRight_flingsRight_overTheSameLine() {
    val left = LauncherFling.flingLine(screen, screen, left = true)!!
    val right = LauncherFling.flingLine(screen, screen, left = false)!!
    assertEquals(left[0], right[0], 0f)
    assertEquals(left[1], right[2], 0f)
    assertEquals(left[2], right[1], 0f)
  }

  @Test
  fun fling_staysAwayFromTheEdges_whereSystemGesturesAre() {
    val line = LauncherFling.flingLine(screen, screen, left = true)!!
    for (x in listOf(line[1], line[2])) {
      assertTrue(x >= screen.width() * 0.2f)
      assertTrue(x <= screen.width() * 0.8f)
    }
    assertTrue(line[0] > screen.height() * 0.2f && line[0] < screen.height() * 0.8f)
  }

  @Test
  fun fling_goesOverTheMiddleOfAWorkspaceThatDoesNotFillTheScreen() {
    val line = LauncherFling.flingLine(Rect(0, 0, 1240, 1386), screen, left = false)!!
    // From the top inset, 221, to the bottom of the workspace.
    assertEquals((221 + 1386) / 2f, line[0], 0.5f)
  }

  @Test
  fun fling_needsEnoughOfTheWorkspaceOnTheScreen() {
    assertNull(LauncherFling.flingLine(Rect(0, 0, 300, 2772), screen, left = true))
    assertNull(LauncherFling.flingLine(Rect(1300, 0, 2540, 2772), screen, left = true))
  }

  private companion object {
    const val NOVA = "com.teslacoilsw.launcher"
  }
}
