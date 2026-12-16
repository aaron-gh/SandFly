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

package io.github.aaron_gh.sandfly.screenreader.update

import android.app.job.JobInfo
import android.app.job.JobScheduler
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.migration.AppIdMove
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class UnattendedInstallTest {
  private val context = RuntimeEnvironment.getApplication()
  private val scheduler = context.getSystemService(JobScheduler::class.java)
  private val sandfly = AppIdMove.NEW_CERT_SHA256

  private fun setEnabled(enabled: Boolean) {
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .putBoolean(context.getString(R.string.pref_auto_install_updates_key), enabled)
      .commit()
  }

  @Test
  fun offByDefault() {
    assertFalse(UnattendedInstall.isEnabled(context))
    UnattendedInstall.schedule(context)
    assertTrue(scheduler.allPendingJobs.isEmpty())
  }

  @Test
  fun runsOnlyWhileChargingIdleAndOnAnUnmeteredNetwork() {
    setEnabled(true)
    UnattendedInstall.schedule(context)
    val job = scheduler.allPendingJobs.single()
    assertTrue(job.isRequireCharging)
    assertTrue(job.isRequireDeviceIdle)
    assertEquals(JobInfo.NETWORK_TYPE_UNMETERED, job.networkType)
    assertTrue(job.isPeriodic)

    // Scheduling again keeps the job.
    UnattendedInstall.schedule(context)
    assertEquals(1, scheduler.allPendingJobs.size)
  }

  @Test
  fun turningTheSettingOffOrStoppingCancelsTheJob() {
    setEnabled(true)
    UnattendedInstall.schedule(context)
    setEnabled(false)
    UnattendedInstall.schedule(context)
    assertTrue(scheduler.allPendingJobs.isEmpty())

    setEnabled(true)
    UnattendedInstall.schedule(context)
    UnattendedInstall.cancel(context)
    assertNull(scheduler.allPendingJobs.firstOrNull())
  }

  @Test
  fun onlyTheNextBuildSignedBySandFlyIsInstalled() {
    val version = 100_000_000L + 4700
    assertTrue(UnattendedInstall.isExpectedApk(true, listOf(sandfly), version, 4700, 4600))
    // Before Android 9 the system checks the signer.
    assertTrue(UnattendedInstall.isExpectedApk(true, null, version, 4700, 4600))
    // A move to another app, another signer, or none read.
    assertFalse(UnattendedInstall.isExpectedApk(false, listOf(sandfly), version, 4700, 4600))
    assertFalse(UnattendedInstall.isExpectedApk(true, listOf("00"), version, 4700, 4600))
    assertFalse(UnattendedInstall.isExpectedApk(true, listOf(sandfly, "00"), version, 4700, 4600))
    assertFalse(UnattendedInstall.isExpectedApk(true, emptyList(), version, 4700, 4600))
    // A version that isn't the build's, or a build that isn't newer.
    assertFalse(UnattendedInstall.isExpectedApk(true, listOf(sandfly), version + 1, 4700, 4600))
    assertFalse(UnattendedInstall.isExpectedApk(true, listOf(sandfly), 100_000_000L + 4600, 4600, 4600))
  }
}
