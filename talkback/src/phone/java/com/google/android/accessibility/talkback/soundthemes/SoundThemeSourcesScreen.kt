/*
 * Copyright 2026 Backtalk contributors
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

package com.google.android.accessibility.talkback.soundthemes

import android.content.Context
import androidx.fragment.app.Fragment
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.scripting.DirectoryUpload
import com.google.android.accessibility.talkback.scripting.SoundThemeSourcesFragment
import com.google.android.accessibility.talkback.scripting.ThemeDirectoryFragment
import com.google.android.accessibility.talkback.scripting.ThemeUpdater

/**
 * Sound theme sources, the SandFly directory and theme updates, which use the scripts code of phone
 * builds.
 */
object SoundThemeSourcesScreen {
  @JvmField val screen: Class<out Fragment>? = SoundThemeSourcesFragment::class.java

  @JvmField val directory: Class<out Fragment>? = ThemeDirectoryFragment::class.java

  /** Whether themes can be uploaded and updated. */
  const val UPDATES = true

  /** Uploads the installed theme [id] to the SandFly directory. */
  fun upload(fragment: Fragment, id: String) = DirectoryUpload.uploadTheme(fragment, id)

  /** The newer versions of installed themes that wait for the user. */
  fun available(context: Context): List<SoundThemeOrigins.Available> = ThemeUpdater.available(context)

  /** Checks for updates now, and calls [done] with what the check found. */
  fun check(context: Context, done: (String) -> Unit): Boolean =
    ThemeUpdater.check(context, install = SoundThemeOrigins.isAutomatic(context)) { result ->
      done(
        when {
          result.updated.isNotEmpty() ->
            context.resources.getQuantityString(
              R.plurals.sound_themes_updated,
              result.updated.size,
              result.updated.size,
              result.updated.joinToString(", "),
            )
          result.available > 0 -> context.getString(R.string.scripts_updates_to_approve)
          result.failed > 0 -> context.getString(R.string.scripts_update_check_failed)
          else -> context.getString(R.string.sound_themes_up_to_date)
        }
      )
    }
}
