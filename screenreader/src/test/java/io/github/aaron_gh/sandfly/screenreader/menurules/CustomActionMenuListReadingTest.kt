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

package io.github.aaron_gh.sandfly.screenreader.menurules

import android.content.Context
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.listreading.ListReading
import io.github.aaron_gh.sandfly.screenreader.listreading.ReadingLists
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CustomActionMenuListReadingTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val menu = CustomActionMenu(null, null)

  @Before
  @After
  fun clear() {
    FormFactorUtils.initialize(context)
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
    ReadingLists.removeAll(context)
  }

  private fun node(packageName: String, className: String): AccessibilityNodeInfoCompat =
    @Suppress("DEPRECATION")
    AccessibilityNodeInfoCompat.obtain().apply {
      this.packageName = packageName
      this.className = className
      viewIdResourceName = "$packageName:id/chat"
    }

  @Test
  fun aListHasReadNewItemsAndThenStopReading() {
    val list = node("com.zhiliaoapp.musically", "android.widget.ListView")
    assertTrue(menu.accept(context, list))
    val items = menu.getMenuItemsForNode(context, list, /* includeAncestors= */ false)
    assertEquals(listOf("Read new items in this list"), items.map { it.title.toString() })
    assertTrue(CustomActionMenu.isListReadingItem(items[0]))
    assertFalse(CustomActionMenu.isMacroItem(items[0]))

    ReadingLists.add(context, ListReading.describe(list)!!)
    assertEquals(
      listOf("Stop reading new items in this list"),
      menu.getMenuItemsForNode(context, list, false).map { it.title.toString() },
    )
  }

  @Test
  fun notOutsideAListNorInSandFly() {
    assertFalse(menu.accept(context, node("com.example", "android.widget.TextView")))
    assertFalse(menu.accept(context, node(context.packageName, "android.widget.ListView")))
  }
}
