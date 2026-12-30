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

package io.github.aaron_gh.sandfly.screenreader.monitor

import android.content.Context
import android.os.SystemClock
import androidx.annotation.VisibleForTesting
import io.github.aaron_gh.sandfly.screenreader.R

/**
 * Whether a volume announcement says the name of the volume. Of announcements of one volume that
 * follow each other, only the first says it, such as "60 percent, Music volume" and then "50
 * percent". The name is said again for another volume, or after [NAME_AGAIN_AFTER_MS] without an
 * announcement of that volume.
 */
class VolumeNames @VisibleForTesting internal constructor() {
  private var lastStream = NONE
  private var lastAt = 0L

  /**
   * Records an announcement of [stream] at [now], in uptime ms, and returns whether it says the
   * name of the volume.
   */
  @Synchronized
  fun saysName(stream: Int, now: Long): Boolean {
    val says = stream != lastStream || now - lastAt > NAME_AGAIN_AFTER_MS
    lastStream = stream
    lastAt = now
    return says
  }

  /**
   * Makes the next announcement say the name, after one that said something else, such as "Ringer
   * silent".
   */
  @Synchronized
  fun forget() {
    lastStream = NONE
  }

  companion object {
    /** How long after an announcement of a volume the next one of it says the name again. */
    const val NAME_AGAIN_AFTER_MS = 3_000L

    private const val NONE = Int.MIN_VALUE

    /** The announcements of all of SandFly's volume changes. */
    @JvmField val shared = VolumeNames()

    /**
     * Returns [withName], the announcement of the new volume of [stream] with its name, or only
     * [percent] where the previous announcement was of the same volume a moment ago.
     */
    @JvmStatic
    fun announcement(context: Context, stream: Int, percent: Int, withName: String): String =
      if (shared.saysName(stream, SystemClock.uptimeMillis())) withName
      else context.getString(R.string.tb_template_percent, percent.toString())
  }
}
