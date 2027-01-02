/*
 * Copyright 2027 SandFly contributors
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

import android.content.Intent
import android.net.Uri
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class VoiceEffectsShareTest {
  @get:Rule val folder = TemporaryFolder()

  private val content = Uri.parse("content://com.example.files/document/Warm.json")

  @Test
  fun writeSharedFile_keepsOnlyTheNewestFile() {
    val dir = File(folder.root, VoiceEffectsFileLauncher.SHARE_DIRECTORY)
    VoiceEffectsFileLauncher.writeSharedFile(dir, "First.json", "first")
    val second = VoiceEffectsFileLauncher.writeSharedFile(dir, "Second.json", "second")

    assertEquals(listOf(second), dir.listFiles()!!.toList())
    assertEquals("second", second!!.readText())
  }

  @Test
  fun fileOf_view_givesTheContentUri() {
    val intent = Intent(Intent.ACTION_VIEW).setDataAndType(content, "application/json")
    assertEquals(content, VoiceEffectsImportActivity.fileOf(intent))
  }

  @Test
  fun fileOf_send_givesTheStream() {
    val intent =
      Intent(Intent.ACTION_SEND).setType("application/json").putExtra(Intent.EXTRA_STREAM, content)
    assertEquals(content, VoiceEffectsImportActivity.fileOf(intent))
  }

  @Test
  fun fileOf_refusesFileUris() {
    val file = Uri.parse("file:///data/data/io.github.aaron_gh.sandfly/shared_prefs/prefs.xml")
    assertNull(VoiceEffectsImportActivity.fileOf(Intent(Intent.ACTION_VIEW, file)))
    assertNull(
      VoiceEffectsImportActivity.fileOf(
        Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, file)
      )
    )
  }

  @Test
  fun fileOf_refusesOtherActionsAndMissingFiles() {
    assertNull(VoiceEffectsImportActivity.fileOf(Intent(Intent.ACTION_EDIT, content)))
    assertNull(VoiceEffectsImportActivity.fileOf(Intent(Intent.ACTION_SEND)))
    assertNull(VoiceEffectsImportActivity.fileOf(Intent(Intent.ACTION_VIEW)))
  }
}
