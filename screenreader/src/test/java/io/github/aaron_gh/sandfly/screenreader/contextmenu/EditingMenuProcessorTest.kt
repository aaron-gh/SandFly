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

import android.content.Context
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** R1172: Copy in the Editing menu copies the item focused when the menu opened. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class EditingMenuProcessorTest {
  private val context: Context = RuntimeEnvironment.getApplication()

  private class Run(val command: String, val target: AccessibilityNodeInfoCompat?)

  private fun menuFor(
    focused: AccessibilityNodeInfoCompat?,
    runs: MutableList<Run>,
  ): ContextMenu {
    val menu = ContextMenu(context)
    EditingMenuProcessor.prepareEditingMenu(context, menu, focused) { command, target ->
      runs.add(Run(command, target))
      true
    }
    return menu
  }

  private fun item(menu: ContextMenu, title: String): ContextMenuItem =
    (0 until menu.size()).map { menu.getItem(it) }.first { it.title.toString() == title }

  @Test
  fun copyRunsOnTheItemFocusedWhenTheMenuOpened() {
    val focused = AccessibilityNodeInfoCompat.obtain()
    focused.text = "Camera"
    val runs = mutableListOf<Run>()
    val menu = menuFor(focused, runs)

    item(menu, context.getString(android.R.string.copy)).onClickPerformed()

    assertEquals(1, runs.size)
    assertEquals(context.getString(R.string.shortcut_value_copy), runs[0].command)
    assertSame(focused, runs[0].target)
  }

  @Test
  fun addToClipboardRunsOnTheItemFocusedWhenTheMenuOpened() {
    val focused = AccessibilityNodeInfoCompat.obtain()
    val runs = mutableListOf<Run>()
    val menu = menuFor(focused, runs)

    item(menu, context.getString(R.string.shortcut_add_to_clipboard)).onClickPerformed()

    assertEquals(context.getString(R.string.shortcut_value_add_to_clipboard), runs[0].command)
    assertSame(focused, runs[0].target)
  }

  @Test
  fun withNothingFocusedCopyUsesFocusWhenItRuns() {
    val runs = mutableListOf<Run>()
    val menu = menuFor(null, runs)

    item(menu, context.getString(android.R.string.copy)).onClickPerformed()

    assertNull(runs[0].target)
  }

  @Test
  fun itemsStillRunAfterTheMenuCloses() {
    val menu = menuFor(AccessibilityNodeInfoCompat.obtain(), mutableListOf())

    for (i in 0 until menu.size()) {
      assertEquals(ContextMenuItem.DeferredType.WINDOWS_STABLE, menu.getItem(i).deferredType)
    }
  }
}
