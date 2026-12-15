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

package io.github.aaron_gh.sandfly.screenreader.eventprocessor

import android.app.Application
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ResolveInfo
import android.net.Uri
import android.os.Looper
import android.provider.MediaStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CameraAppsTest {
  private val context: Application = RuntimeEnvironment.getApplication()
  private val cameraApps = CameraApps(context)

  @After
  fun tearDown() {
    cameraApps.stop()
  }

  private fun install(packageName: String, action: String) {
    val activity =
      ActivityInfo().apply {
        this.packageName = packageName
        name = "$packageName.Main"
      }
    shadowOf(context.packageManager)
      .addResolveInfoForIntent(Intent(action), ResolveInfo().apply { activityInfo = activity })
  }

  @Test
  fun appsWithACameraActivity_areCameraApps() {
    install("com.example.camera", MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
    install("com.example.video", MediaStore.INTENT_ACTION_VIDEO_CAMERA)
    install("com.example.capture", MediaStore.ACTION_IMAGE_CAPTURE)
    cameraApps.start()
    assertTrue(cameraApps.contains("com.example.camera"))
    assertTrue(cameraApps.contains("com.example.video"))
    assertTrue(cameraApps.contains("com.example.capture"))
  }

  @Test
  fun otherApps_areNotCameraApps() {
    install("com.example.camera", MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
    cameraApps.start()
    assertFalse(cameraApps.contains("com.example.mail"))
    assertFalse(cameraApps.contains(null))
    assertFalse(cameraApps.contains(""))
  }

  @Test
  fun appInstalledLater_isFoundAfterThePackageBroadcast() {
    cameraApps.start()
    assertFalse(cameraApps.contains("com.example.camera"))
    install("com.example.camera", MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
    context.sendBroadcast(
      Intent(Intent.ACTION_PACKAGE_ADDED, Uri.parse("package:com.example.camera"))
    )
    shadowOf(Looper.getMainLooper()).idle()
    assertTrue(cameraApps.contains("com.example.camera"))
  }

  @Test
  fun bounded_keepsTheFirstPackages() {
    val many = (1..CameraApps.MAX_PACKAGES + 10).map { "com.example.app$it" }
    val kept = CameraApps.bounded(many)
    assertEquals(CameraApps.MAX_PACKAGES, kept.size)
    assertTrue("com.example.app1" in kept)
  }
}
