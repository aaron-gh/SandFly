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

package io.github.aaron_gh.sandfly.screenreader.braille

import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.commands.Commands
import io.github.aaron_gh.sandfly.screenreader.macros.Macros
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Report 1127: braille display keys list macros by folder and app, as other command lists do. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BrailleDisplayCommandsTest {
  private lateinit var context: Context

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    FormFactorUtils.initialize(context)
  }

  @After
  fun tearDown() {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    Macros.write(prefs, emptyList())
    prefs.edit().remove(Macros.FOLDERS_KEY).commit()
  }

  private fun macrosCategory() =
    BrailleDisplayCommands.categories(context).single {
      it.title == context.getString(R.string.title_pref_macros)
    }

  @Test
  fun macrosAreListedInTheGroupsOfCommandLists() {
    val prefs = SharedPreferencesUtils.getSharedPreferences(context)
    val app = "com.example.chat"
    val general = Macros.add(prefs, "Battery")
    val inFolder = Macros.add(prefs, "Reply", folder = "Messages")
    val ofApp = Macros.add(prefs, "Send", app = app)
    val commands =
      Commands.categories(context).single { it.titleRes == R.string.title_pref_macros }
    val category = macrosCategory()
    assertEquals(commands.groups.map { it.group.title }, category.groups.map { it.title })
    assertEquals(
      commands.groups.map { part -> part.commands.map { it.value } },
      category.groups.map { group -> group.commands.map { it.value } },
    )
    assertEquals(
      commands.groups.map { part -> part.commands.map { it.labelInGroup } },
      category.groups.map { group -> group.commands.map { it.label } },
    )
    val values = category.groups.flatMap { group -> group.commands.map { it.value } }
    for (macro in listOf(general, inFolder, ofApp)) {
      assertTrue(Macros.commandOf(macro.id) in values)
    }
    // The whole list stays, for labels and lookups by value.
    assertEquals(commands.commands.map { it.value }, category.commands.map { it.value })
  }

  @Test
  fun categoriesWithoutGroupsListTheirCommands() {
    val category = macrosCategory()
    assertTrue(category.groups.isEmpty())
    assertEquals(listOf(Macros.RECORD_COMMAND), category.commands.map { it.value })
  }
}
