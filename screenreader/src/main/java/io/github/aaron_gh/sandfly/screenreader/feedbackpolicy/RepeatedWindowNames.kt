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

/**
 * Finds window names that an app repeats in a row, as YouTube does when leaving a Shorts video:
 * several window events within a few seconds, each with the name just spoken.
 *
 * Another name in between, or another app, starts a new row. Only a short time apart counts, so
 * that a dialog opened again is named again. With [appChangesOnly], any name from the app of the
 * last name counts as repeated, at any time apart.
 */
class RepeatedWindowNames {
  private var lastPackage: String? = null
  private var lastName: String? = null
  private var lastMs = 0L

  /** Records the name, and returns whether it repeats the last one. */
  @JvmOverloads
  fun isRepeated(
    packageName: CharSequence?,
    name: CharSequence?,
    nowMs: Long,
    appChangesOnly: Boolean = false,
  ): Boolean {
    val app = packageName?.toString()
    val text = name?.toString()?.trim()?.lowercase()
    val repeated =
      app != null &&
        !text.isNullOrEmpty() &&
        app == lastPackage &&
        (appChangesOnly || (text == lastName && nowMs - lastMs < REPEAT_MS))
    lastPackage = app
    lastName = text
    lastMs = nowMs
    return repeated
  }

  companion object {
    /** YouTube's repeats were up to 2.4 seconds apart. */
    const val REPEAT_MS = 3000L
  }
}
