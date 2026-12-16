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

package io.github.aaron_gh.sandfly.braille.translate.liblouis

import io.github.aaron_gh.sandfly.braille.translate.liblouis.ImportedTableFiles.Problem
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ImportedTableFilesTest {

  @Test
  fun safeNameKeepsTableAndIncludeFiles() {
    assertEquals("ne-custom.ctb", ImportedTableFiles.safeName("ne-custom.ctb"))
    assertEquals("chars.cti", ImportedTableFiles.safeName("chars.cti"))
    assertEquals("digits.uti", ImportedTableFiles.safeName("digits.uti"))
    assertEquals("display.dis", ImportedTableFiles.safeName("display.dis"))
    assertEquals("g1.UTB", ImportedTableFiles.safeName("g1.UTB"))
    assertEquals("old.tbl", ImportedTableFiles.safeName("old.tbl"))
  }

  @Test
  fun safeNameRefusesOtherFiles() {
    assertNull(ImportedTableFiles.safeName(null))
    assertNull(ImportedTableFiles.safeName(""))
    assertNull(ImportedTableFiles.safeName("notes.txt"))
    assertNull(ImportedTableFiles.safeName("table"))
    assertNull(ImportedTableFiles.safeName("table."))
    assertNull(ImportedTableFiles.safeName(".ctb"))
    assertNull(ImportedTableFiles.safeName(".hidden.ctb"))
    assertNull(ImportedTableFiles.safeName(".."))
  }

  @Test
  fun safeNameDropsPathsAndUnsafeCharacters() {
    assertEquals("x.ctb", ImportedTableFiles.safeName("../../x.ctb"))
    assertEquals("x.ctb", ImportedTableFiles.safeName("..\\..\\x.ctb"))
    assertEquals("x.ctb", ImportedTableFiles.safeName("primary:Download/x.ctb"))
    assertTrue(ImportedTableFiles.safeName("my table (1).ctb")!!.matches(Regex("my_table__1_-[0-9a-f]{8}\\.ctb")))
    assertTrue(ImportedTableFiles.safeName("a,b.ctb")!!.matches(Regex("a_b-[0-9a-f]{8}\\.ctb")))
    assertTrue(ImportedTableFiles.safeName("नेप.utb")!!.matches(Regex("___-[0-9a-f]{8}\\.utb")))
  }

  @Test
  fun safeNamesOfNamesInOtherScriptsDiffer() {
    val nepali = ImportedTableFiles.safeName("नेपाली.ctb")!!
    val hindi = ImportedTableFiles.safeName("हिन्दी.ctb")!!
    assertTrue(nepali != hindi)
    // The same name is kept under the same file, so importing it again replaces it.
    assertEquals(nepali, ImportedTableFiles.safeName("Download/नेपाली.ctb"))
    // A kept name is its own safe name, as the list of tables checks.
    assertEquals(nepali, ImportedTableFiles.safeName(nepali))
  }

  @Test
  fun safeNameShortensLongNamesInOtherScripts() {
    val name = ImportedTableFiles.safeName("न".repeat(300) + ".ctb")!!
    assertEquals(100, name.length)
    assertTrue(name.endsWith(".ctb"))
    assertTrue(name != ImportedTableFiles.safeName("न".repeat(299) + ".ctb"))
  }

  @Test
  fun shownNameKeepsTheNameWithoutTheExtension() {
    assertEquals("नेपाली", ImportedTableFiles.shownName("नेपाली.ctb"))
    assertEquals("my table (1)", ImportedTableFiles.shownName("primary:Download/my table (1).ctb"))
    assertEquals("ne.custom", ImportedTableFiles.shownName("ne.custom.utb"))
    assertEquals("ab", ImportedTableFiles.shownName("a\u0000b.ctb"))
    assertNull(ImportedTableFiles.shownName(null))
    assertNull(ImportedTableFiles.shownName(" .ctb"))
  }

  @Test
  fun safeNameShortensLongNamesKeepingTheExtension() {
    val name = ImportedTableFiles.safeName("a".repeat(300) + ".ctb")!!
    assertEquals(100, name.length)
    assertTrue(name.endsWith(".ctb"))
  }

  @Test
  fun tablesAreCtbUtbAndTbl() {
    assertTrue(ImportedTableFiles.isTable("a.ctb"))
    assertTrue(ImportedTableFiles.isTable("a.utb"))
    assertTrue(ImportedTableFiles.isTable("a.tbl"))
    assertFalse(ImportedTableFiles.isTable("a.cti"))
    assertFalse(ImportedTableFiles.isTable("a.uti"))
    assertFalse(ImportedTableFiles.isTable("a.dis"))
  }

  @Test
  fun metadataOfBundledTable() {
    val metadata = ImportedTableFiles.metadata(File("src/phone/tables/en-ueb-g2.ctb").readText())
    assertEquals("Unified English contracted braille", metadata.displayName)
    assertEquals("en", metadata.language)
    assertTrue(metadata.contracted)
    assertFalse(metadata.eightDot)
  }

  @Test
  fun metadataTakesFirstValues() {
    val metadata =
      ImportedTableFiles.metadata(
        """
        # My table
        #-display-name: Nepali custom
        #-display-name: Other
        #+language: ne
        #+dots: 8
        #+contraction: no
        include chars.cti
        """
          .trimIndent()
      )
    assertEquals("Nepali custom", metadata.displayName)
    assertEquals("ne", metadata.language)
    assertTrue(metadata.eightDot)
    assertFalse(metadata.contracted)
  }

  @Test
  fun metadataWithoutFieldsOrWithBadLanguage() {
    val none = ImportedTableFiles.metadata("sign \\x0041 1\n")
    assertNull(none.displayName)
    assertNull(none.language)
    assertFalse(none.eightDot)
    assertFalse(none.contracted)
    assertNull(ImportedTableFiles.metadata("#+language: ../x\n").language)
    assertTrue(ImportedTableFiles.metadata("#+grade: 2\n").contracted)
  }

  @Test
  fun includesAreTheIncludeStatements() {
    val text =
      """
      # include commented.cti
      include chars.cti
        include  digits.uti # comment
      includex not.cti
      sign \x0041 1
      """
        .trimIndent()
    assertEquals(listOf("chars.cti", "digits.uti"), ImportedTableFiles.includes(text))
  }

  @Test
  fun decodeReadsUtf16WithByteOrderMarkAndUtf8() {
    val text = "include ä.cti\n"
    assertEquals(text, ImportedTableFiles.decode(byteArrayOf(0xFF.toByte(), 0xFE.toByte()) + text.toByteArray(Charsets.UTF_16LE)))
    assertEquals(text, ImportedTableFiles.decode(byteArrayOf(0xFE.toByte(), 0xFF.toByte()) + text.toByteArray(Charsets.UTF_16BE)))
    assertEquals(text, ImportedTableFiles.decode(text.toByteArray(Charsets.UTF_8)))
    assertEquals(
      text,
      ImportedTableFiles.decode(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) + text.toByteArray(Charsets.UTF_8)),
    )
  }

  /** The include lists of [texts], as [ImportedTableFiles.problem] takes them. */
  private fun includes(texts: Map<String, String>) = texts.mapValues { ImportedTableFiles.includes(it.value) }

  @Test
  fun noProblemWhenIncludesAreImportedOrBundled() {
    val files =
      mapOf(
        "mine.ctb" to "include chars.cti\ninclude en-ueb-g1.ctb\n",
        "chars.cti" to "include digits.uti\n",
        "digits.uti" to "",
      )
    assertNull(ImportedTableFiles.problem(includes(files)) { it == "en-ueb-g1.ctb" })
  }

  @Test
  fun missingIncludeIsNamedWithItsTable() {
    val files = mapOf("mine.ctb" to "include chars.cti\n", "chars.cti" to "include gone.uti\n")
    assertEquals(Problem.MissingInclude("mine.ctb", "gone.uti"), ImportedTableFiles.problem(includes(files)) { false })
  }

  @Test
  fun includeLoopIsAProblem() {
    val files = mapOf("mine.ctb" to "include a.cti\n", "a.cti" to "include b.cti\n", "b.cti" to "include a.cti\n")
    assertEquals(Problem.IncludeLoop("mine.ctb"), ImportedTableFiles.problem(includes(files)) { false })
    assertEquals(Problem.IncludeLoop("self.ctb"), ImportedTableFiles.problem(includes(mapOf("self.ctb" to "include self.ctb\n"))) { false })
  }

  @Test
  fun includesTooDeepAreAProblem() {
    val depth = ImportedTableFiles.MAX_INCLUDE_DEPTH + 1
    val files = HashMap<String, String>()
    files["top.ctb"] = "include f0.cti\n"
    for (i in 0 until depth) files["f$i.cti"] = if (i < depth - 1) "include f${i + 1}.cti\n" else ""
    assertEquals(Problem.IncludeLoop("top.ctb"), ImportedTableFiles.problem(includes(files)) { false })
  }

  @Test
  fun sharedIncludesAreNotALoop() {
    val files =
      mapOf(
        "a.ctb" to "include x.cti\ninclude y.cti\n",
        "b.ctb" to "include y.cti\n",
        "x.cti" to "include z.cti\n",
        "y.cti" to "include z.cti\n",
        "z.cti" to "",
      )
    assertNull(ImportedTableFiles.problem(includes(files)) { false })
  }

  @Test
  fun includeFilesAloneHaveNoProblem() {
    assertNull(ImportedTableFiles.problem(includes(mapOf("a.cti" to "include gone.cti\n"))) { false })
  }

  @Test
  fun affectedTablesAreChangedOrIncludeAChangedFile() {
    val files =
      includes(
        mapOf(
          "a.ctb" to "include x.cti\n",
          "b.ctb" to "include y.cti\ninclude en-ueb-g1.ctb\n",
          "c.ctb" to "",
          "x.cti" to "include z.cti\n",
          "y.cti" to "",
          "z.cti" to "",
        )
      )
    assertEquals(listOf("a.ctb"), ImportedTableFiles.affectedTables(files, setOf("z.cti")))
    assertEquals(listOf("b.ctb", "c.ctb"), ImportedTableFiles.affectedTables(files, setOf("c.ctb", "y.cti")))
    assertEquals(emptyList<String>(), ImportedTableFiles.affectedTables(files, setOf("unused.cti")))
    assertEquals(listOf("a.ctb", "b.ctb", "c.ctb"), ImportedTableFiles.affectedTables(files, setOf("a.ctb", "b.ctb", "c.ctb")))
  }

  @Test
  fun everyImportedTableHasACode() {
    assertEquals(30, ImportedTableFiles.MAX_TABLES)
  }
}
