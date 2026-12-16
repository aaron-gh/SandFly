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

package io.github.aaron_gh.sandfly.screenreader.permission

import android.Manifest.permission
import android.content.Intent
import android.content.pm.PackageManager.PERMISSION_DENIED
import android.content.pm.PackageManager.PERMISSION_GRANTED
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Answers from [PermissionRequestActivity] and how receivers read them. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PermissionAnswerTest {
  private val phone = arrayOf(permission.READ_PHONE_STATE)

  @Test
  fun mismatchedArraysAreNotGranted() {
    assertFalse(PermissionUtils.isGranted(phone, intArrayOf(), permission.READ_PHONE_STATE))
    assertFalse(
      PermissionUtils.isGranted(
        arrayOf(permission.RECORD_AUDIO, permission.READ_PHONE_STATE),
        intArrayOf(PERMISSION_GRANTED),
        permission.READ_PHONE_STATE,
      )
    )
    assertFalse(PermissionUtils.isGranted(phone, null, permission.READ_PHONE_STATE))
    assertFalse(PermissionUtils.isGranted(null, null, permission.READ_PHONE_STATE))
  }

  @Test
  fun grantedAndDeniedAreReadFromTheAnswer() {
    assertTrue(
      PermissionUtils.isGranted(phone, intArrayOf(PERMISSION_GRANTED), permission.READ_PHONE_STATE)
    )
    assertFalse(
      PermissionUtils.isGranted(phone, intArrayOf(PERMISSION_DENIED), permission.READ_PHONE_STATE)
    )
    assertFalse(
      PermissionUtils.isGranted(phone, intArrayOf(PERMISSION_GRANTED), permission.RECORD_AUDIO)
    )
  }

  @Test
  fun answersOnlyNamedPermissions() {
    assertTrue(PermissionUtils.answers(phone, permission.READ_PHONE_STATE))
    assertFalse(PermissionUtils.answers(phone, permission.RECORD_AUDIO))
    assertFalse(PermissionUtils.answers(arrayOf(), permission.READ_PHONE_STATE))
    assertFalse(PermissionUtils.answers(null, permission.READ_PHONE_STATE))
  }

  @Test
  fun screenWithoutPermissionsCloses() {
    val activity =
      Robolectric.buildActivity(PermissionRequestActivity::class.java, requestIntent(null))
        .setup()
        .get()
    assertTrue(activity.isFinishing)
  }

  @Test
  fun interruptedAnswerIsSentToThisAppWithEmptyArrays() {
    val activity =
      Robolectric.buildActivity(PermissionRequestActivity::class.java, requestIntent(phone))
        .setup()
        .get()
    activity.onRequestPermissionsResult(1, arrayOf(), intArrayOf())

    assertTrue(activity.isFinishing)
    val answer = shadowOf(RuntimeEnvironment.getApplication()).broadcastIntents.last()
    assertEquals(PermissionRequestActivity.ACTION_DONE, answer.action)
    assertEquals(activity.packageName, answer.`package`)
    assertArrayEquals(
      arrayOf<String>(),
      answer.getStringArrayExtra(PermissionRequestActivity.PERMISSIONS),
    )
    assertArrayEquals(intArrayOf(), answer.getIntArrayExtra(PermissionRequestActivity.GRANT_RESULTS))
  }

  private fun requestIntent(permissions: Array<String>?): Intent =
    Intent(RuntimeEnvironment.getApplication(), PermissionRequestActivity::class.java).apply {
      if (permissions != null) putExtra(PermissionRequestActivity.PERMISSIONS, permissions)
    }
}
