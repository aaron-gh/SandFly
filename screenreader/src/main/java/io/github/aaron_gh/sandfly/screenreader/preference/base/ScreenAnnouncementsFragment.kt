/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.screenreader.preference.base

import android.os.Bundle
import androidx.preference.Preference
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.appwidgets.AppWidgetReader
import io.github.aaron_gh.sandfly.screenreader.feedbackpolicy.SoundOrSpeech
import io.github.aaron_gh.sandfly.screenreader.monitor.ScreenAnnouncementSettings
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils

/** What Backtalk says when the screen turns off or on and when the phone is unlocked. */
class ScreenAnnouncementsFragment : SandFlyBaseFragment(R.xml.screen_announcement_preferences) {
  override fun getTitle(): CharSequence = getText(R.string.title_pref_screen_announcements)

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    // Before the battery list is created, which would save its default over the old switch's
    // value while the service hasn't migrated it, as after importing old settings.
    val prefs = SharedPreferencesUtils.getSharedPreferences(requireContext())
    ScreenAnnouncementSettings.migrateBattery(prefs)
    SoundOrSpeech.SCREEN_OFF.migrate(prefs)
    SoundOrSpeech.UNLOCKED.migrate(prefs)
    super.onCreatePreferences(savedInstanceState, rootKey)
    // Watches and many TVs have no app widgets.
    findPreference<Preference>(ScreenAnnouncementSettings.SCREEN_ON_APP_WIDGETS)?.isVisible =
      AppWidgetReader.isSupported(requireContext())
  }
}
