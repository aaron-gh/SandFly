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

package io.github.aaron_gh.sandfly.screenreader.scripting

import java.io.File
import java.nio.file.Files
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ScriptSharedFilesTest {
  @get:Rule val folder = TemporaryFolder()
  private lateinit var root: File
  private lateinit var card: File
  private lateinit var outside: File
  private lateinit var files: ScriptSharedFiles

  @Before
  fun setUp() {
    root = folder.newFolder("0")
    card = folder.newFolder("1234-ABCD")
    outside = folder.newFolder("data")
    File(outside, "secret.txt").writeText("secret")
    File(root, "Android/data/app").mkdirs()
    File(root, "Android/data/app/a.txt").writeText("a")
    files = ScriptSharedFiles(listOf(root, card))
  }

  @Test
  fun writesReadsListsAndDeletes() {
    files.write("Documents/log.txt", "one", append = false)
    files.write("Documents/log.txt", ", två", append = true)
    files.write("${card.path}/card.txt", "card", append = false)

    assertEquals("one, två", files.read("Documents/../Documents/log.txt"))
    assertEquals("card", File(card, "card.txt").readText())
    assertNull(files.read("Documents/none.txt"))
    assertNull(files.list("None"))
    // Without the Android folder.
    assertEquals(listOf("Documents"), names(""))
    assertEquals(listOf("log.txt"), names("Documents"))
    assertFalse(files.delete("Documents"))
    assertTrue(files.delete("Documents/log.txt"))
    assertTrue(files.delete("Documents"))
  }

  @Test
  fun pathsOutsideSharedStorageAreRefused() {
    // A folder whose path only starts with the same text.
    File(root.path + "0").mkdir()
    for (path in
      listOf(
        "../data/secret.txt",
        "Documents/../../data/secret.txt",
        File(outside, "secret.txt").path,
        root.path + "0/a.txt",
        root.parent!!,
        "/data/data/io.github.aaron_gh.sandfly/files/a",
        "/",
        "..",
        "a\u0000b",
        "a".repeat(2000),
      )) {
      refused(path)
    }
  }

  @Test
  fun linksOutOfSharedStorageAreRefused() {
    Files.createSymbolicLink(File(root, "link").toPath(), outside.toPath())
    Files.createSymbolicLink(File(root, "apps").toPath(), File(root, "Android").toPath())
    refused("link/secret.txt")
    refused("link")
    refused("apps/data/app/a.txt")
  }

  @Test
  fun theFilesOfAppsAreRefusedHoweverTheFolderIsWritten() {
    for (name in
      listOf("Android", "android", "ANDROID", "Android.", "Android ", "Andr\u200Boid", "\uFEFFAndroid", "Android\u3164", "An\u00ADdroid")) {
      refused("$name/data/app/a.txt")
      refused("./$name")
    }
    refused("Documents/../Android/data/app/a.txt")
    refused("${root.path}/Android/obb")
    refused("${card.path}/Android/data")
    // Only that folder.
    files.write("Android files/a.txt", "a", append = false)
    files.write("Documents/Android/a.txt", "a", append = false)
  }

  @Test
  fun sizesAreLimited() {
    val text = "a".repeat(1024 * 1024)
    files.write("full.txt", text, append = false)
    assertEquals(text, files.read("full.txt"))
    assertThrows(ScriptApiException::class.java) { files.write("full.txt", "a", append = true) }
    assertThrows(ScriptApiException::class.java) { files.write("more.txt", text + "a", append = false) }
    File(root, "more.txt").writeText(text + "a")
    assertThrows(ScriptApiException::class.java) { files.read("more.txt") }
    assertThrows(ScriptApiException::class.java) { files.list("") { true } }
  }

  @Test
  fun theTopFolderIsOnlyListed() {
    for (path in listOf("", ".", root.path, card.path)) {
      refused(path, list = false)
      files.list(path)
    }
  }

  private fun refused(path: String, list: Boolean = true) {
    assertThrows(path, ScriptApiException::class.java) { files.read(path) }
    assertThrows(path, ScriptApiException::class.java) { files.write(path, "x", append = false) }
    assertThrows(path, ScriptApiException::class.java) { files.delete(path) }
    if (list) assertThrows(path, ScriptApiException::class.java) { files.list(path) }
  }

  private fun names(path: String): List<String> =
    files.list(path)!!.let { list -> (0 until list.length()).map { (list.get(it) as JSONObject).getString("name") } }
}
