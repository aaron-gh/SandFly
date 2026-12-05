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

package io.github.aaron_gh.sandfly.screenreader.preference.base

import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.commands.Commands
import io.github.aaron_gh.sandfly.screenreader.scripting.ManifestReader
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptManifest
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptPackage
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptPermission
import io.github.aaron_gh.sandfly.screenreader.scripting.ScriptStore
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** The commands of installed scripts, by script, in Commands and in the gesture command list. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScriptCommandGroupsTest {

  private val context = RuntimeEnvironment.getApplication()
  private val store by lazy { ScriptStore.get(context) }
  private val installed = mutableListOf<String>()

  @Before
  fun setUp() {
    FormFactorUtils.initialize(context)
  }

  @After
  fun tearDown() {
    installed.forEach { store.remove(it) }
  }

  /** Installs a script [id] named [name] with [commands], each an ID and a title. */
  private fun install(id: String, name: String, vararg commands: Pair<String, String>) {
    val list = commands.joinToString(", ") { "{ id = '${it.first}', title = '${it.second}' }" }
    val source =
      """local manifest = { id = '$id', name = '$name', author = 'a', minApiVersion = 1,
        |  testedApiVersion = 1, permissions = { 'input' }, commands = { $list } }
        |""".trimMargin()
    val manifest = ScriptManifest.parse(ManifestReader.read(source))
    store.install(ScriptPackage(mapOf("main.lua" to source.encodeToByteArray()), manifest), setOf(ScriptPermission.INPUT))
    installed += id
  }

  private fun scripts(): Commands.Category =
    Commands.categories(context).single { it.titleRes == R.string.title_pref_scripts }

  @Test
  fun scripts_groupTheCommandsByScript_namedWithoutTheScriptInTheirGroup() {
    install("weather", "Weather", "now" to "Forecast", "week" to "Week")
    install("mail", "Mail", "read" to "Read message")

    val groups = scripts().groups

    assertEquals(listOf("Weather", "Mail"), groups.map { it.group.title })
    assertEquals(listOf("Forecast", "Week"), groups[0].commands.map { it.labelInGroup })
    assertEquals(listOf("Read message"), groups[1].commands.map { it.labelInGroup })
  }

  @Test
  fun aScriptCommand_keepsTheScriptsNameOutsideItsGroup() {
    install("weather", "Weather", "now" to "Forecast")

    val command = scripts().commands.single()

    assertEquals("Weather: Forecast", command.label)
    assertEquals("Weather: Forecast", Commands.label(context, command.value))
  }

  @Test
  fun oneScript_isGroupedToo() {
    install("weather", "Weather", "now" to "Forecast")

    assertEquals(listOf("Weather"), scripts().groups.map { it.group.title })
  }

  @Test
  fun theGestureCommandList_hasAGroupRowPerScript_beforeItsCommands() {
    install("weather", "Weather", "now" to "Forecast", "week" to "Week")
    install("mail", "Mail", "read" to "Read message")

    val items = GestureListPreference.buildActionItems(context, null)
    val start = items.indexOfFirst { it.viewType == GestureListPreference.TYPE_TITLE && it.text == context.getString(R.string.title_pref_scripts) }
    val scripts = items.subList(start + 1, start + 6)

    assertEquals(
      listOf(
        GestureListPreference.TYPE_GROUP to "Weather",
        GestureListPreference.TYPE_ACTION_ITEM to "Forecast",
        GestureListPreference.TYPE_ACTION_ITEM to "Week",
        GestureListPreference.TYPE_GROUP to "Mail",
        GestureListPreference.TYPE_ACTION_ITEM to "Read message",
      ),
      scripts.map { it.viewType to it.text },
    )
    assertEquals("Weather: Forecast", scripts[1].fullText)
    assertEquals("SCRIPT:weather/now", scripts[1].value)
    assertEquals(GestureListPreference.TYPE_TITLE, items[start + 6].viewType)
  }

  @Test
  fun commandsOfOtherCategories_keepTheirNamesForSearch() {
    val home = GestureListPreference.buildActionItems(context, null).first { it.viewType == GestureListPreference.TYPE_ACTION_ITEM }

    assertEquals(home.text, home.fullText)
  }
}
