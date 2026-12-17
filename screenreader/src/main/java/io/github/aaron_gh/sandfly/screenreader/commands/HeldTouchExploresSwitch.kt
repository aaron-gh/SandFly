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

package io.github.aaron_gh.sandfly.screenreader.commands

import android.content.Context
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuiteSwitchPreference
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.gesture.HeldTouchExplores

/**
 * The Explore after gestures that run before lifting switch of a gesture profile, an app in
 * Gestures in apps or a rule of Gestures on items. It shows [own], or Default's switch when [own]
 * is null, and passes [save] the value to keep: null when the switch is set the same as Default's.
 */
internal object HeldTouchExploresSwitch {
  fun create(context: Context, own: Boolean?, save: (Boolean?) -> Unit): AccessibilitySuiteSwitchPreference =
    AccessibilitySuiteSwitchPreference(context).apply {
      isPersistent = false
      isIconSpaceReserved = false
      setTitle(R.string.title_pref_held_touch_explores)
      isChecked = own ?: HeldTouchExplores.isOnByDefault(context)
      setOnPreferenceChangeListener { _, newValue ->
        save(HeldTouchExplores.ownValue(context, newValue == true))
        true
      }
    }
}
