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

package io.github.aaron_gh.sandfly.screenreader.commands

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Groups of a category's commands, and choosing a command through them. */
class CommandPickerTest {

  private val weather = Commands.Group("weather", "Weather")
  private val mail = Commands.Group("mail", "Mail")

  private fun scriptCommand(group: Commands.Group, id: String, title: String) =
    Commands.Command(
      "SCRIPT:${group.id}/$id",
      "${group.title}: $title",
      keyboardAction = null,
      group = group,
      labelInGroup = title,
    )

  private val scripts =
    Commands.Category(
      1,
      listOf(
        scriptCommand(weather, "now", "Forecast"),
        scriptCommand(mail, "read", "Read message"),
        scriptCommand(weather, "week", "Week"),
      ),
    )

  /** Shows nothing: keeps each list asked for and picks [picks] in turn. */
  private class FakeChooser(private vararg val picks: Int) : CommandPicker.Chooser {
    val lists = mutableListOf<Pair<CharSequence, List<CharSequence>>>()

    override fun choose(title: CharSequence, items: List<CharSequence>, onChoose: (Int) -> Unit) {
      lists += title to items
      onChoose(picks[lists.size - 1])
    }
  }

  @Test
  fun groups_listTheCommandsOfEachGroup_inTheOrderOfTheirFirstCommand() {
    val groups = scripts.groups

    assertEquals(listOf("Weather", "Mail"), groups.map { it.group.title })
    assertEquals(listOf("Forecast", "Week"), groups[0].commands.map { it.labelInGroup })
    assertEquals(listOf("Weather: Forecast", "Weather: Week"), groups[0].commands.map { it.label })
    assertEquals(listOf("Read message"), groups[1].commands.map { it.labelInGroup })
  }

  @Test
  fun groups_keepGroupsWithTheSameTitleApart() {
    val other = Commands.Group("weather2", "Weather")
    val category =
      Commands.Category(1, listOf(scriptCommand(weather, "now", "Now"), scriptCommand(other, "now", "Now")))

    assertEquals(2, category.groups.size)
  }

  @Test
  fun groups_withOneGroup_stillGroup() {
    val category = Commands.Category(1, listOf(scriptCommand(weather, "now", "Forecast")))

    assertEquals(listOf("Weather"), category.groups.map { it.group.title })
  }

  @Test
  fun groups_areEmpty_withoutGroups_orWhenACommandHasNone() {
    val plain = Commands.Command("HOME", "Home", keyboardAction = null)

    assertTrue(Commands.Category(1, listOf(plain)).groups.isEmpty())
    assertTrue(Commands.Category(1, scripts.commands + plain).groups.isEmpty())
    assertTrue(Commands.Category(1, emptyList()).groups.isEmpty())
    assertEquals("Home", plain.labelInGroup)
  }

  @Test
  fun choose_inACategoryWithGroups_listsTheGroupsThenTheCommandsOfTheOneChosen() {
    val chooser = FakeChooser(0, 1)
    var chosen: Commands.Command? = null

    CommandPicker.choose(scripts, "Scripts", chooser) { chosen = it }

    assertEquals("Scripts" to listOf("Weather", "Mail"), chooser.lists[0])
    assertEquals("Weather" to listOf("Forecast", "Week"), chooser.lists[1])
    assertEquals("SCRIPT:weather/week", chosen?.value)
    assertEquals("Weather: Week", chosen?.label)
  }

  @Test
  fun choose_inACategoryWithoutGroups_listsTheCommands() {
    val category =
      Commands.Category(
        1,
        listOf(
          Commands.Command("HOME", "Home", keyboardAction = null),
          Commands.Command("BACK", "Back", keyboardAction = null),
        ),
      )
    val chooser = FakeChooser(1)
    var chosen: Commands.Command? = null

    CommandPicker.choose(category, "Device", chooser) { chosen = it }

    assertEquals(listOf("Device" to listOf<CharSequence>("Home", "Back")), chooser.lists)
    assertEquals("BACK", chosen?.value)
  }
}
