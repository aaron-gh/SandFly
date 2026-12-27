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

package io.github.aaron_gh.sandfly.screenreader.gesture

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityManager
import androidx.annotation.RequiresApi
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils

/**
 * Runs [onServiceOff] shortly after another accessibility service that requests touch exploration
 * turns off, such as TalkBack after SandFly was turned on next to it.
 *
 * Whether a service detects gestures itself is one value per display in Android, which every
 * service sets. When the other service turns off, it releases its gesture detection and clears that
 * value, and Android then detects gestures itself: gestures that only SandFly detects, such as
 * rotation, two-finger scrubs and quadruple taps, stop working. [onServiceOff] sets SandFly's
 * gesture detection up again. It runs [DELAY_MS] after the service leaves, because the other
 * service releases its detection after Android has unbound it.
 *
 * Called on the main thread.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
class OtherTouchServices(context: Context, private val onServiceOff: Runnable) {
  private val manager = context.getSystemService(AccessibilityManager::class.java)
  private val packageName = context.packageName
  private val executor = context.mainExecutor
  private val handler = Handler(Looper.getMainLooper())
  private val listener = AccessibilityManager.AccessibilityServicesStateChangeListener { update() }
  private val runOnServiceOff = Runnable { onServiceOff.run() }
  private var services: Set<String> = emptySet()
  private var started = false

  /** Reads the enabled services and starts watching them. */
  fun start() {
    if (started || manager == null) {
      return
    }
    started = true
    services = read()
    manager.addAccessibilityServicesStateChangeListener(executor, listener)
  }

  fun stop() {
    if (!started) {
      return
    }
    started = false
    manager?.removeAccessibilityServicesStateChangeListener(listener)
    handler.removeCallbacks(runOnServiceOff)
    services = emptySet()
  }

  private fun update() {
    if (!started) {
      return
    }
    val now = read()
    if (anyTurnedOff(services, now)) {
      LogUtils.i(TAG, "Another service that explores by touch turned off")
      handler.removeCallbacks(runOnServiceOff)
      handler.postDelayed(runOnServiceOff, DELAY_MS)
    }
    services = now
  }

  /** The IDs of the other enabled services that request touch exploration. */
  private fun read(): Set<String> =
    try {
      manager
        ?.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        ?.filter { isOtherTouchService(it.id, it.flags, packageName) }
        ?.mapNotNull { it.id }
        ?.toSet() ?: emptySet()
    } catch (e: RuntimeException) {
      LogUtils.e(TAG, "Cannot read the enabled services: %s", e)
      services
    }

  companion object {
    private const val TAG = "OtherTouchServices"

    /** How long after another service turns off to run the callback. */
    @VisibleForTesting const val DELAY_MS = 500L

    /**
     * Returns whether the service with [serviceId] and [flags] requests touch exploration and isn't
     * from [packageName].
     */
    @VisibleForTesting
    @JvmStatic
    fun isOtherTouchService(serviceId: String?, flags: Int, packageName: String): Boolean =
      serviceId != null &&
        (flags and AccessibilityServiceInfo.FLAG_REQUEST_TOUCH_EXPLORATION_MODE) != 0 &&
        ComponentName.unflattenFromString(serviceId)?.packageName != packageName

    /** Returns whether a service in [before] is missing from [now]. */
    @VisibleForTesting
    @JvmStatic
    fun anyTurnedOff(before: Set<String>, now: Set<String>): Boolean = !now.containsAll(before)
  }
}
