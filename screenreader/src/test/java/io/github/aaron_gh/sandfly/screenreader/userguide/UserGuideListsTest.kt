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

package io.github.aaron_gh.sandfly.screenreader.userguide

import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.BuildConfig
import io.github.aaron_gh.sandfly.screenreader.keyboard.KeyComboManager
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * The English lists of appendices A and B as Markdown files for GitHub, where the `generate` lines
 * of the guide insert nothing. With the system property [DIRECTORY_PROPERTY], which
 * `-PguideLists` sets for testPhoneFullDebugUnitTest, the files are written to
 * docs/user-guide/en/generated/:
 *
 * ```
 * ./gradlew :screenreader:testPhoneFullDebugUnitTest -PguideLists --tests '*UserGuideListsTest'
 * ```
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "en-rUS")
class UserGuideListsTest {

  private class GuideList(val name: String, val title: String, val description: String)

  private val lists =
    listOf(
      GuideList(
        "gestures",
        "Default gestures",
        "These are the commands that gestures run before you change them, in each gesture layout. " +
          "Gestures not listed run no command until you assign one.",
      ),
      GuideList(
        "keyboard-shortcuts",
        "Default keyboard shortcuts",
        "These are the keyboard shortcuts of each keymap before you change them, written with the " +
          "SandFly key chosen for the keymap. Commands not listed have no shortcut until you assign one.",
      ),
    )

  @Test
  fun writesTheEnglishLists() {
    val context = RuntimeEnvironment.getApplication() as Context
    FormFactorUtils.initialize(context)
    val keyComboManager = KeyComboManager.create(context)
    val directory = System.getProperty(DIRECTORY_PROPERTY)?.takeIf { it.isNotEmpty() }?.let(::File)
    for (list in lists) {
      val generated = UserGuide.generate(context, keyComboManager, list.name)
      assertNotNull(list.name, generated)
      val text = markdown(list, generated!!)
      assertTrue(list.name, Regex("""(?m)^\| [^|\n]+ \| [^|\n]+ \|$""").findAll(text).count() > 20)
      assertFalse(list.name, text.contains("{#"))
      if (directory != null) {
        directory.mkdirs()
        File(directory, "${list.name}.md").writeText(text)
      }
    }
  }

  /**
   * Returns the file for [list]: its title and description, then [generated] with its headings one
   * level up and without IDs, which GitHub shows as text.
   */
  private fun markdown(list: GuideList, generated: String): String {
    val text = StringBuilder()
    text.append("# ").append(list.title).append("\n\n")
    text.append(list.description).append("\n\n")
    text
      .append("SandFly ")
      .append(BuildConfig.SANDFLY_VERSION.removeSuffix("-dev"))
      .append(". The user guide in SandFly, in **Help & feedback** > **User guide**, has the same lists in the language of the device.\n\n")
    for (line in generated.lines()) {
      val heading = HEADING.matchEntire(line)
      if (heading == null) {
        text.append(line.trimEnd()).append('\n')
      } else {
        text.append("#".repeat(heading.groupValues[1].length - 1)).append(' ').append(heading.groupValues[2]).append('\n')
      }
    }
    return text.toString().trimEnd() + "\n"
  }

  private companion object {
    const val DIRECTORY_PROPERTY = "sandfly.guideLists"
    val HEADING = Regex("""^(#{2,6})\s+(.*?)\s*(\{#[A-Za-z0-9_-]+\})?\s*$""")
  }
}
