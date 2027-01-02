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

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GuideMarkdownTest {

  private val strings =
    GuideMarkdown.Strings(
      title = "SandFly User Guide",
      contents = "Contents",
      appendix = { letter, title -> "Appendix $letter: $title" },
      backToContents = "Back to contents",
    )

  private class Files(val included: Map<String, String> = emptyMap(), val generated: Map<String, String> = emptyMap()) :
    GuideMarkdown.Sources {
    override fun include(name: String): String? = included[name]

    override fun generate(name: String): String? = generated[name]
  }

  private fun render(vararg chapters: Pair<String, String>, sources: GuideMarkdown.Sources = Files()): String =
    GuideMarkdown.render(
      chapters.map { GuideMarkdown.Chapter(it.first, it.second.trimIndent(), "en") },
      sources,
      strings,
      lang = "en",
      rtl = false,
      dark = false,
    )

  @Test
  fun numbersChaptersSectionsAndAppendices() {
    val html =
      render(
        "01-a.md" to
          """
          ## Get started {#start}
          ### Install {#start-install}
          ### Turn on {#start-on}
          #### With the shortcut {#start-on-shortcut}
          """,
        "02-b.md" to "## Speech {#speech}",
        "appendix-a.md" to
          """
          ## Gestures {#appendix-gestures}
          ### One finger {#appendix-gestures-one}
          """,
      )
    assertTrue(html.contains("<h2 id=\"start\">1 Get started</h2>"))
    assertTrue(html.contains("<h3 id=\"start-on\">1.2 Turn on</h3>"))
    assertTrue(html.contains("<h4 id=\"start-on-shortcut\">1.2.1 With the shortcut</h4>"))
    assertTrue(html.contains("<h2 id=\"speech\">2 Speech</h2>"))
    assertTrue(html.contains("<h2 id=\"appendix-gestures\">Appendix A: Gestures</h2>"))
    assertTrue(html.contains("<h3 id=\"appendix-gestures-one\">A.1 One finger</h3>"))
    // The contents list chapters and sections, not subsections.
    assertTrue(html.contains("<li><a href=\"#start-install\">1.1 Install</a></li>"))
    assertFalse(html.contains("<a href=\"#start-on-shortcut\">"))
  }

  @Test
  fun linksShowTheNumberAndTitleOfTheirHeading() {
    val html =
      render(
        "01-a.md" to
          """
          ## Speech {#speech}
          ### Change the rate {#speech-rate}
          See [](#speech-rate). Or [the rate](#speech-rate), [missing](#nothing) and [web](https://example.com).
          """
      )
    assertTrue(html.contains("See <a href=\"#speech-rate\">1.1 Change the rate</a>."))
    assertTrue(html.contains("<a href=\"#speech-rate\">the rate</a>"))
    assertTrue(html.contains(", missing and"))
    assertTrue(html.contains("<a href=\"https://example.com\">web</a>"))
  }

  @Test
  fun rendersListsTablesCodeNotesAndPaths() {
    val html =
      render(
        "01-a.md" to
          """
          ## Speech {#speech}

          1. Go to **Speech** > **Voice profiles**.
          2. Choose a profile.
             - Inside
             - Also inside
          3. Done.

          | Setting | Default |
          | --- | --- |
          | **Rate** | `1.0` \| fast |

          ```
          sf.speak("<hi>")
          ```

          Note: Text `a*b*c` stays_as_is.
          """
      )
    assertTrue(html.contains("<ol>\n<li>Go to <strong>Speech</strong><span class=\"sep\">"))
    assertTrue(html.contains("<li>Choose a profile.\n<ul>\n<li>Inside</li>\n<li>Also inside</li>\n</ul>\n</li>"))
    assertTrue(html.contains("<li>Done.</li>\n</ol>"))
    assertTrue(html.contains("<th scope=\"col\">Setting</th>"))
    assertTrue(html.contains("<td><code>1.0</code> | fast</td>"))
    assertTrue(html.contains("<pre><code>sf.speak(&quot;&lt;hi&gt;&quot;)</code></pre>"))
    assertTrue(html.contains("<p class=\"note\">Note: Text <code>a*b*c</code> stays_as_is.</p>"))
  }

  @Test
  fun chineseNotesAreNotes() {
    val html =
      render(
        "01-a.md" to
          """
          ## 入门 {#getting-started}

          注意：这是注释。

          **注意：** 这也是注释。

          普通段落。
          """
      )
    assertTrue(html.contains("<p class=\"note\">注意：这是注释。</p>"))
    assertTrue(html.contains("<p class=\"note\"><strong>注意：</strong> 这也是注释。</p>"))
    assertTrue(html.contains("<p>普通段落。</p>"))
  }

  @Test
  fun malayalamNotesAreNotes() {
    val html =
      render(
        "01-a.md" to
          """
          ## ആരംഭിക്കുക {#getting-started}

          കുറിപ്പ്: ഇതൊരു കുറിപ്പാണ്.

          **കുറിപ്പ്:** ഇതും ഒരു കുറിപ്പാണ്.

          സാധാരണ ഖണ്ഡിക.
          """
      )
    assertTrue(html.contains("<p class=\"note\">കുറിപ്പ്: ഇതൊരു കുറിപ്പാണ്.</p>"))
    assertTrue(html.contains("<p class=\"note\"><strong>കുറിപ്പ്:</strong> ഇതും ഒരു കുറിപ്പാണ്.</p>"))
    assertTrue(html.contains("<p>സാധാരണ ഖണ്ഡിക.</p>"))
  }

  @Test
  fun includedDocumentsMoveDownALevelAndKeepTheirLinks() {
    val scripting =
      """
      # Writing SandFly scripts

      Read [the manifest](#the-manifest), the [speech API](speech-api.md) and [examples](scripting/examples).

      ## The manifest

      ### Where a script runs
      """.trimIndent()
    val html =
      render(
        "appendix-d.md" to
          """
          ## Scripting API {#api-scripting}
          <!-- include: scripting.md -->
          """,
        "appendix-e.md" to
          """
          ## Speech API {#api-speech}
          <!-- include: speech-api.md -->
          """,
        sources = Files(mapOf("scripting.md" to scripting, "speech-api.md" to "# Speech\n\nText.")),
      )
    assertFalse(html.contains("Writing SandFly scripts"))
    assertTrue(html.contains("<h3 id=\"scripting-the-manifest\">A.1 The manifest</h3>"))
    assertTrue(html.contains("<h4 id=\"scripting-where-a-script-runs\">A.1.1 Where a script runs</h4>"))
    assertTrue(html.contains("<a href=\"#scripting-the-manifest\">the manifest</a>"))
    assertTrue(html.contains("<a href=\"#api-speech\">speech API</a>"))
    assertTrue(html.contains("<a href=\"${GuideMarkdown.REPOSITORY_DOCS}scripting/examples\">examples</a>"))
  }

  @Test
  fun includedDocumentsKeepExplicitHeadingIds() {
    val html =
      render(
        "appendix-d.md" to
          """
          ## API skryptów {#api-scripting}
          <!-- include: scripting.md -->
          """,
        sources =
          Files(
            included = mapOf("scripting.md" to "# API\n\n## Reguły {#rules}\n\nZobacz [](#rules)."),
          ),
      )
    assertTrue(html.contains("<h3 id=\"scripting-rules\">A.1 Reguły</h3>"))
    assertTrue(html.contains("<a href=\"#scripting-rules\">A.1 Reguły</a>"))
  }

  @Test
  fun generatedPartsAreInserted() {
    val html =
      render(
        "appendix-a.md" to
          """
          ## Gestures {#appendix-gestures}
          <!-- generate: gestures -->
          """,
        sources = Files(generated = mapOf("gestures" to "### SandFly {#appendix-gestures-sandfly}\n\n| Gesture | Command |\n| --- | --- |\n| Swipe right | Next |")),
      )
    assertTrue(html.contains("<h3 id=\"appendix-gestures-sandfly\">A.1 SandFly</h3>"))
    assertTrue(html.contains("<td>Swipe right</td><td>Next</td>"))
  }

  /** The link to the list in generated/, for GitHub, is left out of the page; other text stays. */
  @Test
  fun linkToTheGeneratedFileIsLeftOut() {
    val html =
      render(
        "appendix-a.md" to
          """
          ## Gestures {#appendix-gestures}
          <!-- generate: gestures -->

          The lists are in [Default gestures](generated/gestures.md).

          Text after the list.
          """,
        sources = Files(generated = mapOf("gestures" to "| Gesture | Command |\n| --- | --- |\n| Swipe right | Next |")),
      )
    assertTrue(html.contains("<td>Swipe right</td><td>Next</td>"))
    assertFalse(html.contains("generated/gestures.md"))
    assertFalse(html.contains("The lists are in"))
    assertTrue(html.contains("Text after the list."))
  }

  @Test
  fun firstHeadingIsTheTitleOfTheGuideOrTheHeadingOfASection() {
    val chapters =
      listOf(GuideMarkdown.Chapter("01-a.md", "## Get started {#start}\n### Install & `set up` {#start-install}\nText.", "en"))
    val whole = GuideMarkdown.render(chapters, Files(), strings, lang = "en", rtl = false, dark = false)
    assertEquals("SandFly User Guide", GuideMarkdown.firstHeading(whole))
    val section =
      GuideMarkdown.render(
        chapters,
        Files(),
        strings,
        lang = "en",
        rtl = false,
        dark = false,
        section = "start-install",
      )
    assertEquals("1.1 Install & set up", GuideMarkdown.firstHeading(section))
    assertEquals(null, GuideMarkdown.firstHeading("<p>No heading</p>"))
  }

  @Test
  fun sectionPageHasOnlyTheSectionAndLinksOutToOthers() {
    val chapters =
      listOf(
        "01-a.md" to
          """
          ## Get started {#start}
          ### Install {#start-install}
          See [](#start-on-shortcut) and [](#start-install-play).
          #### From Google Play {#start-install-play}
          Text.
          ### Turn on {#start-on}
          #### With the shortcut {#start-on-shortcut}
          """,
        "02-b.md" to "## Speech {#speech}",
      )
    val html =
      GuideMarkdown.render(
        chapters.map { GuideMarkdown.Chapter(it.first, it.second.trimIndent(), "en") },
        Files(),
        strings,
        lang = "en",
        rtl = false,
        dark = false,
        section = "start-install",
      )
    assertTrue(html.contains("<h3 id=\"start-install\">1.1 Install</h3>"))
    assertTrue(html.contains("<h4 id=\"start-install-play\">1.1.1 From Google Play</h4>"))
    assertFalse(html.contains("id=\"start-on\""))
    assertFalse(html.contains("id=\"speech\""))
    assertFalse(html.contains("<nav"))
    // Links within the section stay on the page; others open their own section.
    assertTrue(html.contains("<a href=\"#start-install-play\">1.1.1 From Google Play</a>"))
    assertTrue(html.contains("<a href=\"?section=start-on-shortcut\">1.2.1 With the shortcut</a>"))
    assertTrue(html.contains("<a href=\"?section=contents\">Back to contents</a>"))
  }

  @Test
  fun unknownSectionShowsTheWholeGuide() {
    val html =
      GuideMarkdown.render(
        listOf(GuideMarkdown.Chapter("01-a.md", "## A {#a}\n### B {#a-b}", "en")),
        Files(),
        strings,
        lang = "en",
        rtl = false,
        dark = false,
        section = "nothing",
      )
    assertTrue(html.contains("<nav"))
    assertTrue(html.contains("<h3 id=\"a-b\">"))
  }

  /**
   * Every section that the Help action of a settings screen opens is in the English guide. A
   * translated guide without it shows the English chapter.
   */
  @Test
  fun settingsHelpSectionsExistInTheGuides() {
    val root = File("../docs").takeIf { it.isDirectory } ?: File("docs")
    val sections =
      SettingsGuideSections.SECTIONS.values.toSet() +
        SettingsGuideSections.PRO_SETTINGS +
        SettingsGuideSections.PRO_SYNC +
        SettingsGuideSections.APP_KEYBOARD_SHORTCUTS
    for (language in listOf("en", "ru")) {
      val ids =
        File(root, "user-guide/$language").listFiles { file -> file.name.endsWith(".md") }.orEmpty().flatMap {
          Regex("""\{#([A-Za-z0-9_-]+)\}""").findAll(it.readText()).map { match -> match.groupValues[1] }.toList()
        }.toSet()
      assertTrue(ids.isNotEmpty())
      assertEquals("$language guide", emptyList<String>(), sections.filter { it !in ids }.sorted())
    }
  }

  @Test
  fun aSectionMissingInATranslationShowsTheEnglishChapter() {
    val chapters =
      listOf(
        GuideMarkdown.Chapter("01-a.md", "## A {#a}", "nl"),
        GuideMarkdown.Chapter("02-b.md", "## B {#b}", "nl"),
      )
    val english = mapOf("01-a.md" to "## A {#a}", "02-b.md" to "## B {#b}\n### New {#b-new}")
    val shown = GuideMarkdown.withSection(chapters, "b-new") { english[it] }
    assertEquals(listOf("nl", "en"), shown.map { it.lang })
    assertTrue(shown[1].text.contains("{#b-new}"))
    assertEquals(chapters, GuideMarkdown.withSection(chapters, "b") { english[it] })
    assertEquals(chapters, GuideMarkdown.withSection(chapters, null) { english[it] })
  }

  @Test
  fun problemsFindsBrokenLinksAndHeadings() {
    val chapters =
      listOf(
        GuideMarkdown.Chapter("01-a.md", "## A {#a}\n### B\n##### C {#c}\nSee [](#nothing).", "en"),
        GuideMarkdown.Chapter("02-b.md", "### First {#a}", "en"),
      )
    val problems = GuideMarkdown.problems(chapters, Files())
    assertTrue(problems.any { it.contains("heading without an ID: ### B") })
    assertTrue(problems.any { it.contains("level 5 heading") })
    assertTrue(problems.any { it.contains("link to a missing heading: #nothing") })
    assertTrue(problems.any { it.contains("02-b.md: starts with a level 3 heading") })
    assertTrue(problems.any { it.contains("ID used more than once: a") })
  }

  /** The guide in docs/user-guide/en has no broken links, missing IDs or misplaced headings. */
  @Test
  fun englishGuideHasNoProblems() {
    val root = File("../docs").takeIf { it.isDirectory } ?: File("docs")
    val english = File(root, "user-guide/en")
    val chapters =
      english.listFiles { file -> file.name.endsWith(".md") }.orEmpty().sortedBy { it.name }.map {
        GuideMarkdown.Chapter(it.name, it.readText(), "en")
      }
    assertTrue(chapters.isNotEmpty())
    val included =
      listOf("scripting.md", "speech-api.md", "braille-display-api.md", "direct-touch-api.md", "keyboard-input-api.md", "reference/item-files.md")
        .associate { it.substringAfterLast('/') to File(root, it).readText() }
    // Generated lists come from the device; any text stands in for them.
    val sources =
      Files(included, mapOf("gestures" to "Gestures.", "keyboard-shortcuts" to "Shortcuts."))
    assertEquals(emptyList<String>(), GuideMarkdown.problems(chapters, sources))
  }

  /** The guide in docs/user-guide/id has no broken links, missing IDs or misplaced headings. */
  @Test
  fun indonesianGuideHasNoProblems() {
    val root = File("../docs").takeIf { it.isDirectory } ?: File("docs")
    val indonesian = File(root, "user-guide/id")
    val chapters =
      indonesian.listFiles { file -> file.name.endsWith(".md") }.orEmpty().sortedBy { it.name }.map {
        GuideMarkdown.Chapter(it.name, it.readText(), "id")
      }
    assertTrue(chapters.isNotEmpty())
    val included =
      listOf("scripting.md", "speech-api.md", "braille-display-api.md", "direct-touch-api.md", "keyboard-input-api.md", "reference/item-files.md")
        .associate { it.substringAfterLast('/') to File(root, it).readText() }
    val sources =
      Files(included, mapOf("gestures" to "Gestur.", "keyboard-shortcuts" to "Pintasan."))
    assertEquals(emptyList<String>(), GuideMarkdown.problems(chapters, sources))
  }

  /** The guide in docs/user-guide/nl has no broken links, missing IDs or misplaced headings. */
  @Test
  fun dutchGuideHasNoProblems() {
    val root = File("../docs").takeIf { it.isDirectory } ?: File("docs")
    val dutch = File(root, "user-guide/nl")
    val chapters =
      dutch.listFiles { file -> file.name.endsWith(".md") }.orEmpty().sortedBy { it.name }.map {
        GuideMarkdown.Chapter(it.name, it.readText(), "nl")
      }
    assertTrue(chapters.isNotEmpty())
    val included =
      listOf("scripting.md", "speech-api.md", "braille-display-api.md", "direct-touch-api.md", "keyboard-input-api.md", "reference/item-files.md")
        .associate { it.substringAfterLast('/') to File(root, it).readText() }
    val sources =
      Files(included, mapOf("gestures" to "Gebaren.", "keyboard-shortcuts" to "Sneltoetsen."))
    assertEquals(emptyList<String>(), GuideMarkdown.problems(chapters, sources))
  }

  /** The guide in docs/user-guide/es has no broken links, missing IDs or misplaced headings. */
  @Test
  fun spanishGuideHasNoProblems() {
    val root = File("../docs").takeIf { it.isDirectory } ?: File("docs")
    val spanish = File(root, "user-guide/es")
    val english = File(root, "user-guide/en")
    // As in the app, the chapters are the files of en/, and a translation of an included document
    // in es/ takes the place of the English one.
    val chapters =
      english.listFiles { file -> file.name.endsWith(".md") }.orEmpty().sortedBy { it.name }.map {
        GuideMarkdown.Chapter(it.name, File(spanish, it.name).readText(), "es")
      }
    assertTrue(chapters.isNotEmpty())
    val included =
      listOf("scripting.md", "speech-api.md", "braille-display-api.md", "direct-touch-api.md", "keyboard-input-api.md", "reference/item-files.md")
        .associate { path ->
          val name = path.substringAfterLast('/')
          name to (File(spanish, name).takeIf { it.isFile } ?: File(root, path)).readText()
        }
    val sources =
      Files(included, mapOf("gestures" to "Gestos.", "keyboard-shortcuts" to "Combinaciones de teclas."))
    assertEquals(emptyList<String>(), GuideMarkdown.problems(chapters, sources))
  }

  /** The guide in docs/user-guide/it has no broken links, missing IDs or misplaced headings. */
  @Test
  fun italianGuideHasNoProblems() {
    val root = File("../docs").takeIf { it.isDirectory } ?: File("docs")
    val italian = File(root, "user-guide/it")
    val english = File(root, "user-guide/en")
    // As in the app, the chapters are the files of en/, and a translation of an included document
    // in it/ takes the place of the English one.
    val chapters =
      english.listFiles { file -> file.name.endsWith(".md") }.orEmpty().sortedBy { it.name }.map {
        GuideMarkdown.Chapter(it.name, File(italian, it.name).readText(), "it")
      }
    assertTrue(chapters.isNotEmpty())
    val included =
      listOf("scripting.md", "speech-api.md", "braille-display-api.md", "direct-touch-api.md", "keyboard-input-api.md", "reference/item-files.md")
        .associate { path ->
          val name = path.substringAfterLast('/')
          name to (File(italian, name).takeIf { it.isFile } ?: File(root, path)).readText()
        }
    val sources =
      Files(included, mapOf("gestures" to "Gesti.", "keyboard-shortcuts" to "Scorciatoie da tastiera."))
    assertEquals(emptyList<String>(), GuideMarkdown.problems(chapters, sources))
  }

  /** The guide in docs/user-guide/ml has no broken links, missing IDs or misplaced headings. */
  @Test
  fun malayalamGuideHasNoProblems() {
    val root = File("../docs").takeIf { it.isDirectory } ?: File("docs")
    val malayalam = File(root, "user-guide/ml")
    val english = File(root, "user-guide/en")
    // As in the app, the chapters are the files of en/, and a translation of an included document
    // in ml/ takes the place of the English one.
    val chapters =
      english.listFiles { file -> file.name.endsWith(".md") }.orEmpty().sortedBy { it.name }.map {
        GuideMarkdown.Chapter(it.name, File(malayalam, it.name).readText(), "ml")
      }
    assertTrue(chapters.isNotEmpty())
    val included =
      listOf("scripting.md", "speech-api.md", "braille-display-api.md", "direct-touch-api.md", "keyboard-input-api.md", "reference/item-files.md")
        .associate { path ->
          val name = path.substringAfterLast('/')
          name to (File(malayalam, name).takeIf { it.isFile } ?: File(root, path)).readText()
        }
    val sources =
      Files(included, mapOf("gestures" to "ജെസ്ച്ചറുകൾ.", "keyboard-shortcuts" to "കീബോർഡ് ഷോർട്ട്കട്ടുകൾ."))
    assertEquals(emptyList<String>(), GuideMarkdown.problems(chapters, sources))
  }

  /** The Polish guide ships the same chapters as English, with translated API references. */
  @Test
  fun polishGuideHasNoProblems() {
    val root = File("../docs").takeIf { it.isDirectory } ?: File("docs")
    val polish = File(root, "user-guide/pl")
    val english = File(root, "user-guide/en")
    val chapters =
      english.listFiles { file -> file.name.endsWith(".md") }.orEmpty().sortedBy { it.name }.map {
        GuideMarkdown.Chapter(it.name, File(polish, it.name).readText(), "pl")
      }
    assertTrue(chapters.isNotEmpty())
    val included =
      listOf("scripting.md", "speech-api.md", "braille-display-api.md", "direct-touch-api.md", "keyboard-input-api.md", "item-files.md")
        .associateWith { File(polish, it).readText() }
    val sources =
      Files(included, mapOf("gestures" to "Gesty.", "keyboard-shortcuts" to "Skróty klawiszowe."))
    assertEquals(emptyList<String>(), GuideMarkdown.problems(chapters, sources))
  }

  /** The Russian guide ships the same chapters as English, with the API references in English. */
  @Test
  fun russianGuideHasNoProblems() {
    val root = File("../docs").takeIf { it.isDirectory } ?: File("docs")
    val russian = File(root, "user-guide/ru")
    val english = File(root, "user-guide/en")
    val chapters =
      english.listFiles { file -> file.name.endsWith(".md") }.orEmpty().sortedBy { it.name }.map {
        GuideMarkdown.Chapter(it.name, File(russian, it.name).readText(), "ru")
      }
    assertTrue(chapters.isNotEmpty())
    val included =
      listOf("scripting.md", "speech-api.md", "braille-display-api.md", "direct-touch-api.md", "keyboard-input-api.md", "reference/item-files.md")
        .associate { it.substringAfterLast('/') to File(root, it).readText() }
    val sources =
      Files(included, mapOf("gestures" to "Жесты.", "keyboard-shortcuts" to "Быстрые клавиши."))
    assertEquals(emptyList<String>(), GuideMarkdown.problems(chapters, sources))
  }
  /** The Ukrainian guide ships the same chapters as English, with translated API references. */
  @Test
  fun ukrainianGuideHasNoProblems() {
    val root = File("../docs").takeIf { it.isDirectory } ?: File("docs")
    val ukrainian = File(root, "user-guide/uk")
    val english = File(root, "user-guide/en")
    val chapters =
      english.listFiles { file -> file.name.endsWith(".md") }.orEmpty().sortedBy { it.name }.map {
        GuideMarkdown.Chapter(it.name, File(ukrainian, it.name).readText(), "uk")
      }
    assertTrue(chapters.isNotEmpty())
    val included =
      listOf("scripting.md", "speech-api.md", "braille-display-api.md", "direct-touch-api.md", "keyboard-input-api.md", "item-files.md")
        .associateWith { File(ukrainian, it).readText() }
    val sources =
      Files(included, mapOf("gestures" to "Жести.", "keyboard-shortcuts" to "Комбінації клавіш."))
    assertEquals(emptyList<String>(), GuideMarkdown.problems(chapters, sources))
  }
}
