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

/** Choosing one command of a category in lists shown one after the other. */
object CommandPicker {

  /** Shows a list titled [title] of [items], and calls [onChoose] with the index of the one chosen. */
  fun interface Chooser {
    fun choose(title: CharSequence, items: List<CharSequence>, onChoose: (Int) -> Unit)
  }

  /**
   * Shows the commands of [category] in a list titled [title], and calls [then] with the one
   * chosen. A category with [Commands.Category.groups], such as Scripts, lists its groups first,
   * then the commands of the group chosen, named [Commands.Command.labelInGroup].
   */
  fun choose(
    category: Commands.Category,
    title: CharSequence,
    chooser: Chooser,
    then: (Commands.Command) -> Unit,
  ) {
    val groups = category.groups
    if (groups.isEmpty()) {
      val commands = category.commands
      chooser.choose(title, commands.map { it.label }) { then(commands[it]) }
      return
    }
    chooser.choose(title, groups.map { it.group.title }) { index ->
      val group = groups[index]
      chooser.choose(group.group.title, group.commands.map { it.labelInGroup }) {
        then(group.commands[it])
      }
    }
  }
}
