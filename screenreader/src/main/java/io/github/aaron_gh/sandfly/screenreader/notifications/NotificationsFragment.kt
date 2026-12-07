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

package io.github.aaron_gh.sandfly.screenreader.notifications

import android.os.Bundle
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.notificationlist.SensitiveNotifications
import io.github.aaron_gh.sandfly.screenreader.preference.base.CommandSwitchPreference
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyBaseFragment
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuGrants

/** Settings > Notifications: how SandFly reads notifications, and SandFly's notification list. */
class NotificationsFragment : SandFlyBaseFragment(R.xml.notification_preferences) {
  override fun getTitle(): CharSequence = getString(R.string.notification_category_title)

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    super.onCreatePreferences(savedInstanceState, rootKey)
    NotificationSettingsEntries.setUpPreferences(this)
  }

  override fun onResume() {
    super.onResume()
    updateSensitiveContent()
  }

  /**
   * Show sensitive notification content is on while the app op lets SandFly's notification
   * listener get the text of sensitive notifications, which can't be turned off from SandFly.
   * Turning it on allows the app op through Shizuku; without Shizuku, the summary has the adb
   * command, which the actions menu copies. Not shown before Android 15, which hides nothing.
   */
  private fun updateSensitiveContent() {
    val pref = findPreference<CommandSwitchPreference>(PREF_SENSITIVE_CONTENT) ?: return
    val context = requireContext()
    if (!SensitiveNotifications.applies()) {
      pref.isVisible = false
      return
    }
    val allowed = SensitiveNotifications.isAllowed(context)
    // Allowed with adb while SandFly was running: Android trusts the listener once it connects again.
    SensitiveNotifications.onAllowedChecked(context, allowed)
    val command = SensitiveNotifications.grantCommand(context)
    pref.isChecked = allowed
    pref.isEnabled = !allowed
    pref.command = if (allowed) null else command
    pref.summary = if (allowed) null else getString(R.string.summary_pref_speakerphone_needs_permission, command)
    pref.onToggle =
      CommandSwitchPreference.Toggle { checked, done ->
        if (!checked) {
          done.accept(false)
          return@Toggle
        }
        ShizukuGrants.request(context, ShizukuGrants.Grant.RECEIVE_SENSITIVE_NOTIFICATIONS) { granted ->
          done.accept(granted)
          if (isAdded) updateSensitiveContent() else SensitiveNotifications.onAllowedChecked(context, granted)
        }
      }
  }

  private companion object {
    const val PREF_SENSITIVE_CONTENT = "pref_notification_sensitive_content"
  }
}
