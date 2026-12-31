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

package io.github.aaron_gh.sandfly.screenreader.appwidgets

import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.commands.Commands

/**
 * The Read widget command of each widget in App widgets, which a gesture, a keyboard shortcut, a
 * menu, a macro or a voice command can run. Each is saved as [PREFIX] and the widget id.
 */
object AppWidgetCommands {
  /** Starts every saved value of these commands. It must never change once released. */
  private const val PREFIX = "APP_WIDGET:"

  fun valueOf(id: Int): String = "$PREFIX$id"

  @JvmStatic fun isCommand(value: String?): Boolean = idOf(value) != null

  /** The widget id of the command saved as [value], or null when it isn't one of these. */
  @JvmStatic
  fun idOf(value: String?): Int? =
    value?.takeIf { it.startsWith(PREFIX) }?.substring(PREFIX.length)?.toIntOrNull()?.takeIf { it > 0 }

  /** The name of the command saved as [value], or null when it isn't one or its widget was removed. */
  @JvmStatic
  fun label(context: Context, value: String?): String? {
    val id = idOf(value) ?: return null
    val widget = AppWidgetStore.find(context, id) ?: return null
    return context.getString(R.string.shortcut_read_app_widget, widget.name)
  }

  /** The commands of the App widgets category, in the order the widgets were added. */
  fun commands(context: Context): List<Commands.Command> =
    AppWidgetStore.read(context).map {
      Commands.Command(
        valueOf(it.id),
        context.getString(R.string.shortcut_read_app_widget, it.name),
        keyboardAction = null,
      )
    }
}
