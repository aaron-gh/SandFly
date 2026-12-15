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

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.provider.MediaStore
import android.util.Log
import androidx.annotation.VisibleForTesting
import androidx.core.content.ContextCompat

/**
 * The apps that take photos or record video, which use the volume keys as their shutter: those with
 * an activity for [MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA],
 * [MediaStore.INTENT_ACTION_VIDEO_CAMERA] or [MediaStore.ACTION_IMAGE_CAPTURE]. Looked up on first
 * use, and again after a package is added, changed or removed while [start]ed. Main thread only.
 */
class CameraApps(private val context: Context) {
  /** The packages, or null until looked up again. */
  private var packages: Set<String>? = null
  private var started = false

  private val packageReceiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context, intent: Intent) {
        packages = null
      }
    }

  fun start() {
    if (started) return
    started = true
    val filter =
      IntentFilter().apply {
        addAction(Intent.ACTION_PACKAGE_ADDED)
        addAction(Intent.ACTION_PACKAGE_REPLACED)
        addAction(Intent.ACTION_PACKAGE_CHANGED)
        addAction(Intent.ACTION_PACKAGE_REMOVED)
        addDataScheme("package")
      }
    ContextCompat.registerReceiver(
      context,
      packageReceiver,
      filter,
      ContextCompat.RECEIVER_NOT_EXPORTED,
    )
  }

  fun stop() {
    if (!started) return
    started = false
    try {
      context.unregisterReceiver(packageReceiver)
    } catch (_: IllegalArgumentException) {}
    packages = null
  }

  /** Whether [packageName] is a camera app. */
  fun contains(packageName: String?): Boolean {
    if (packageName.isNullOrEmpty()) return false
    val known = packages ?: lookUp().also { if (started) packages = it }
    return packageName in known
  }

  private fun lookUp(): Set<String> {
    val packageManager = context.packageManager
    val found = LinkedHashSet<String>()
    for (action in ACTIONS) {
      val activities =
        try {
          packageManager.queryIntentActivities(Intent(action), 0)
        } catch (e: RuntimeException) {
          Log.w(TAG, "Camera apps unavailable", e)
          continue
        }
      activities.mapNotNullTo(found) { it.activityInfo?.packageName }
    }
    return bounded(found)
  }

  companion object {
    private const val TAG = "CameraApps"

    private val ACTIONS =
      listOf(
        MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA,
        MediaStore.INTENT_ACTION_VIDEO_CAMERA,
        MediaStore.ACTION_IMAGE_CAPTURE,
      )

    /** Most packages kept. */
    @VisibleForTesting const val MAX_PACKAGES = 50

    /** The first [MAX_PACKAGES] of [packages]. */
    @VisibleForTesting
    @JvmStatic
    fun bounded(packages: Collection<String>): Set<String> =
      packages.asSequence().take(MAX_PACKAGES).toSet()
  }
}
