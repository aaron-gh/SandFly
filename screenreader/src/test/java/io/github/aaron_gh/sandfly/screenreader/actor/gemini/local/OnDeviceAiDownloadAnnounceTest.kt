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

package io.github.aaron_gh.sandfly.screenreader.actor.gemini.local

import io.github.aaron_gh.sandfly.screenreader.actor.gemini.local.LocalModelManager.State
import java.io.RandomAccessFile
import java.nio.file.Files
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnDeviceAiDownloadAnnounceTest {
  @Test
  fun cancellingWhileAnotherModelIsInstalledDoesNotAnnounceDone() {
    val root = Files.createTempDirectory("on_device_ai_announce").toFile()
    try {
      val store = LocalModelStore(root)
      val installed = LocalModel.entries[0]
      val cancelled = LocalModel.entries[1]
      RandomAccessFile(store.file(installed), "rw").use { it.setLength(installed.sizeBytes) }

      assertFalse(OnDeviceAiFragment.shouldAnnounceDownloadDone(State.Idle, cancelled, store))
    } finally {
      root.deleteRecursively()
    }
  }

  @Test
  fun finishingDownloadOfTrackedModelAnnouncesDone() {
    val root = Files.createTempDirectory("on_device_ai_announce").toFile()
    try {
      val store = LocalModelStore(root)
      val finished = LocalModel.entries[0]
      RandomAccessFile(store.file(finished), "rw").use { it.setLength(finished.sizeBytes) }

      assertTrue(OnDeviceAiFragment.shouldAnnounceDownloadDone(State.Idle, finished, store))
    } finally {
      root.deleteRecursively()
    }
  }

  @Test
  fun failedDownloadDoesNotAnnounceDone() {
    val root = Files.createTempDirectory("on_device_ai_announce").toFile()
    try {
      val store = LocalModelStore(root)
      val model = LocalModel.entries[0]
      assertFalse(
        OnDeviceAiFragment.shouldAnnounceDownloadDone(
          State.Failed(ModelFiles.Failure.NETWORK),
          model,
          store,
        )
      )
    } finally {
      root.deleteRecursively()
    }
  }
}
