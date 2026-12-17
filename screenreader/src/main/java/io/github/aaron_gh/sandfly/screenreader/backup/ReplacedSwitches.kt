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

package io.github.aaron_gh.sandfly.screenreader.backup

import io.github.aaron_gh.sandfly.screenreader.compositor.ActionsAvailable
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.RepeatedSymbols
import io.github.aaron_gh.sandfly.screenreader.feedbackpolicy.SoundOrSpeech
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.TextInsideItemsSetting
import io.github.aaron_gh.sandfly.screenreader.monitor.ScreenAnnouncementSettings

/** The switches that lists replaced, which settings saved by an earlier version can hold. */
internal object ReplacedSwitches {
  class Replaced(val listKey: String, val listValue: (Boolean) -> String)

  val BY_KEY: Map<String, Replaced> =
    mapOf(
      ScreenAnnouncementSettings.OLD_SCREEN_ON_BATTERY to
        Replaced(
          ScreenAnnouncementSettings.SCREEN_ON_BATTERY,
          ScreenAnnouncementSettings::oldBatteryValue,
        ),
      RepeatedSymbols.OLD_SWITCH to Replaced(RepeatedSymbols.KEY, RepeatedSymbols::oldValue),
      TextInsideItemsSetting.OLD_SWITCH to
        Replaced(TextInsideItemsSetting.KEY, TextInsideItemsSetting::oldValue),
      ActionsAvailable.OLD_SPEAK to
        Replaced(ActionsAvailable.PREF_SOUND_TIMING, ActionsAvailable::oldValue),
    ) + SoundOrSpeech.ALL.associate { it.oldSwitch to Replaced(it.key, it::oldValue) }
}
