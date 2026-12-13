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

package io.github.aaron_gh.sandfly.screenreader.report

import java.io.File
import java.util.Calendar
import java.util.Date
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LogSharerTest {
  @get:Rule val folder = TemporaryFolder()

  private fun date(minute: Int): Date =
    Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 12, 14, minute, 9) }.time

  @Test
  fun text_startsWithTheVersionAndTheDevice() {
    val text =
      LogSharer.text("SandFly 27.0, build 4380", listOf("Android 17 (API 37)", "vivo I2405"), "log")
    assertEquals("SandFly 27.0, build 4380\nAndroid 17 (API 37)\nvivo I2405\n\nlog", text)
  }

  @Test
  fun fileName_namesTheTime() {
    assertEquals("sandfly-log-2026-12-12_14-05-09.txt", LogSharer.fileName(date(5)))
  }

  @Test
  fun writeFile_keepsOnlyTheNewestFile() {
    val dir = File(folder.root, LogSharer.DIRECTORY)
    LogSharer.writeFile(dir, date(5), "first")
    val second = LogSharer.writeFile(dir, date(6), "second")

    assertEquals(listOf(second), dir.listFiles()!!.toList())
    assertEquals("second", second!!.readText())
  }
}
