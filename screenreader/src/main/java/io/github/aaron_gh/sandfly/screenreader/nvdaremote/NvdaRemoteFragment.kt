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

package io.github.aaron_gh.sandfly.screenreader.nvdaremote

import android.os.Bundle
import android.text.InputType
import androidx.preference.EditTextPreference
import androidx.preference.Preference
import androidx.preference.TwoStatePreference
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.preference.base.SandFlyBaseFragment

/**
 * NVDA Remote settings: Connect or Disconnect, the relay server, port and channel key, the mode,
 * Use gesture keys and Gesture keys, and Connect when SandFly starts. Changes apply the next time NVDA Remote connects.
 */
class NvdaRemoteFragment : SandFlyBaseFragment(R.xml.nvda_remote_preferences) {
  private val onChange: () -> Unit = { updateConnect() }

  override fun getTitle(): CharSequence = getString(R.string.nvda_remote_title)

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    super.onCreatePreferences(savedInstanceState, rootKey)
    val prefs = NvdaRemotePrefs(requireContext())
    findPreference<Preference>(KEY_CONNECT)?.setOnPreferenceClickListener {
      NvdaRemote.toggleConnection()
      updateConnect()
      true
    }
    findPreference<EditTextPreference>(NvdaRemotePrefs.KEY_HOST)?.apply {
      setSummaryProvider { NvdaRemotePrefs(requireContext()).host }
      setOnBindEditTextListener { it.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI }
      setOnPreferenceChangeListener { _, value -> NvdaRemotePrefs.cleanHost(value as? String) != null }
    }
    findPreference<EditTextPreference>(NvdaRemotePrefs.KEY_PORT)?.apply {
      setSummaryProvider { NvdaRemotePrefs(requireContext()).port.toString() }
      setOnBindEditTextListener { it.inputType = InputType.TYPE_CLASS_NUMBER }
      setOnPreferenceChangeListener { _, value -> NvdaRemotePrefs.parsePort(value as? String) != null }
    }
    (findPreference<Preference>(KEY_GESTURE_KEYS) as? TwoStatePreference)?.setOnPreferenceChangeListener { _, _ ->
      NvdaRemote.toggleGestureKeys()
      updateConnect()
      false
    }
    // The key is kept in NVDA Remote's own file, which backups leave out, not in this preference.
    findPreference<EditTextPreference>(KEY_CHANNEL)?.apply {
      setOnBindEditTextListener {
        it.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        it.setText(prefs.channelKey.orEmpty())
      }
      setOnPreferenceChangeListener { _, value ->
        prefs.channelKey = value as? String
        false
      }
    }
  }

  override fun onResume() {
    super.onResume()
    NvdaRemote.addListener(onChange)
    updateConnect()
  }

  override fun onPause() {
    NvdaRemote.removeListener(onChange)
    super.onPause()
  }

  private fun updateConnect() {
    findPreference<Preference>(KEY_CONNECT)?.setTitle(
      if (NvdaRemote.isActive()) R.string.nvda_remote_disconnect else R.string.nvda_remote_connect
    )
    // Gesture keys work while this phone controls a computer, and end with the connection.
    (findPreference<Preference>(KEY_GESTURE_KEYS) as? TwoStatePreference)?.apply {
      val on = NvdaRemote.gestureKeysOn()
      isEnabled = on != null
      isChecked = on == true
    }
  }

  private companion object {
    const val KEY_CONNECT = "pref_nvda_remote_connect_action"
    const val KEY_CHANNEL = "pref_nvda_remote_channel_key_entry"
    const val KEY_GESTURE_KEYS = "pref_nvda_remote_use_gesture_keys"
  }
}
