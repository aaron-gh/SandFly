/*
 * Copyright 2027 SandFly contributors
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

package io.github.aaron_gh.sandfly.brailleime

/**
 * Refuses a request to show the braille keyboard that comes right after the user hid it in the same
 * field. Some windows request the keyboard again as soon as it hides, such as a preference dialog
 * on Android 11 that grows when the keyboard hides (R1304), so the hide gesture and Submit text
 * left the keyboard up.
 */
class ShowAfterHide {
  private var hiddenUptimeMs = NEVER
  private var hiddenPackage: String? = null
  private var hiddenFieldId = 0

  /** Notes that the user hid the keyboard at [uptimeMs] in the field [fieldId] of [packageName]. */
  fun onHidden(uptimeMs: Long, packageName: String?, fieldId: Int) {
    hiddenUptimeMs = uptimeMs
    hiddenPackage = packageName
    hiddenFieldId = fieldId
  }

  /** Forgets the hide, once the keyboard shows or the input moves to another field. */
  fun clear() {
    hiddenUptimeMs = NEVER
    hiddenPackage = null
  }

  /**
   * Whether a request at [uptimeMs] to show the keyboard in the field [fieldId] of [packageName] is
   * refused: within [IGNORE_MS] of the user hiding it in that field.
   */
  fun refuses(uptimeMs: Long, packageName: String?, fieldId: Int): Boolean {
    if (hiddenUptimeMs == NEVER || packageName == null) return false
    val elapsed = uptimeMs - hiddenUptimeMs
    return elapsed in 0 until IGNORE_MS && packageName == hiddenPackage && fieldId == hiddenFieldId
  }

  companion object {
    /** How long after a hide a request to show in the same field is refused. */
    const val IGNORE_MS = 500L

    private const val NEVER = Long.MIN_VALUE
  }
}
