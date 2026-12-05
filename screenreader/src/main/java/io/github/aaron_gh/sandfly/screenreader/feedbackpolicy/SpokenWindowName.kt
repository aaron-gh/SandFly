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

package io.github.aaron_gh.sandfly.screenreader.feedbackpolicy

import java.util.Locale

/**
 * The last window name spoken, so that the first item focused in that window is not spoken when it
 * says only the same name, as YouTube's toolbar heading "YouTube" does after the window name
 * "YouTube". Each spoken name leaves out at most one item.
 */
object SpokenWindowName {
  /** The focus event came 0.6 seconds after the window name in YouTube. */
  const val WITHIN_MS = 3000L

  private var windowId = -1
  private var packageName: String? = null
  private var name: String? = null
  private var spokenMs = 0L

  /** Records a window name that was spoken, of the window with [windowId], or -1 if not known. */
  @JvmStatic
  @Synchronized
  fun spoken(windowId: Int, packageName: CharSequence?, name: CharSequence?, nowMs: Long) {
    this.windowId = windowId
    this.packageName = packageName?.toString()
    this.name = normalize(name)
    spokenMs = nowMs
  }

  /**
   * Whether [speech], of an item focused without a gesture in the window with [windowId] of
   * [packageName], is only the window name spoken last, with at most its type after a comma. A
   * match uses up the name.
   */
  @JvmStatic
  @Synchronized
  fun repeatedBy(windowId: Int, packageName: CharSequence?, speech: CharSequence?, nowMs: Long): Boolean {
    val last = name ?: return false
    if (nowMs - spokenMs !in 0 until WITHIN_MS) {
      return false
    }
    val sameWindow =
      if (windowId != -1 && this.windowId != -1) {
        windowId == this.windowId
      } else {
        packageName != null && packageName.toString() == this.packageName
      }
    if (!sameWindow) {
      return false
    }
    val text = speech?.toString()?.trim()?.lowercase(Locale.ROOT) ?: return false
    val repeated =
      normalize(text) == last ||
        (text.startsWith(last) && text.length > last.length && text[last.length] == ',')
    if (repeated) {
      name = null
    }
    return repeated
  }

  @JvmStatic
  @Synchronized
  fun clear() {
    name = null
  }

  private fun normalize(text: CharSequence?): String? =
    text?.toString()?.trim()?.trimEnd('.', '!')?.trim()?.lowercase(Locale.ROOT)?.takeIf {
      it.isNotEmpty()
    }
}
