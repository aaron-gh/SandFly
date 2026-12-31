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

package io.github.aaron_gh.sandfly.screenreader.dictation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TinyAsrDictationTest {
  @Test
  fun tinyAsrModelsIncludeSileroVadWithSha256() {
    val tinyAsrModels =
      WhisperModels.Model.entries.filter { it.engine == WhisperModels.Engine.TINYASR }
    assertEquals(38, tinyAsrModels.size)
    for (model in tinyAsrModels) {
      assertEquals(64, model.sha256.length)
      assertTrue(model.url(model.parts.last()).startsWith("https://huggingface.co/"))
      val vadPart = model.extraFiles.single()
      assertTrue(vadPart.fileName.contains("silero_vad"))
      assertEquals(64, vadPart.sha256.length)
      assertTrue(vadPart.sizeBytes > 0)
    }
  }
}
