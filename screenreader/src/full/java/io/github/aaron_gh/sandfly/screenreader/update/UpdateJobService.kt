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

import android.app.job.JobParameters
import android.app.job.JobService
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.util.concurrent.Executors

/** Runs [UnattendedInstall] while the device is charging and idle. */
class UpdateJobService : JobService() {
  @Volatile private var stopped = false

  override fun onStartJob(params: JobParameters): Boolean {
    stopped = false
    executor.execute {
      try {
        UnattendedInstall.run(applicationContext) { stopped }
      } catch (e: Throwable) {
        LogUtils.w(TAG, "Installing the update while idle failed: %s", e)
      } finally {
        // The next period tries again.
        jobFinished(params, false)
      }
    }
    return true
  }

  override fun onStopJob(params: JobParameters): Boolean {
    stopped = true
    return false
  }

  private companion object {
    const val TAG = "UpdateJobService"
    val executor = Executors.newSingleThreadExecutor()
  }
}
