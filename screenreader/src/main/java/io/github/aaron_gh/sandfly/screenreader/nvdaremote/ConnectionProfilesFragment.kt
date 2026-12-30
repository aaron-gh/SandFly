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

import android.text.InputType
import androidx.preference.PreferenceGroup
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationCodeFragment

/**
 * NVDA Remote > Connection profiles: the profiles, each with its own relay server, port, channel
 * key and mode, and Add connection profile, which starts with the settings of the NVDA Remote
 * screen.
 */
class ConnectionProfilesFragment : NotificationCodeFragment(R.string.title_pref_nvda_remote_profiles) {

  override fun build(screen: PreferenceGroup) {
    val remotePrefs = NvdaRemotePrefs(requireContext())
    val profiles = remotePrefs.profiles()
    if (profiles.size < NvdaRemotePrefs.MAX_PROFILES) {
      screen.action(getString(R.string.title_pref_add_nvda_remote_profile)) { add() }
    }
    for (profile in profiles) {
      screen.link(profile.name, profile.host, ConnectionProfileFragment::class.java) {
        putString(ConnectionProfileFragment.ARG_ID, profile.id)
      }
    }
  }

  private fun add() {
    val remotePrefs = NvdaRemotePrefs(requireContext())
    var number = remotePrefs.profiles().size + 1
    while (nameTaken(remotePrefs, getString(R.string.nvda_remote_profile_new_name, number), null)) {
      number++
    }
    val suggested = getString(R.string.nvda_remote_profile_new_name, number)
    askText(
      getString(R.string.title_pref_add_nvda_remote_profile),
      hint = suggested,
      inputType = InputType.TYPE_CLASS_TEXT,
    ) { entered, _, _ ->
      val name = NvdaRemotePrefs.cleanName(entered).ifEmpty { suggested }
      when {
        nameTaken(remotePrefs, name, null) -> getString(R.string.nvda_remote_profile_name_taken, name)
        else -> {
          remotePrefs.addProfile(name)
          rebuild()
          null
        }
      }
    }
  }
}

/**
 * One NVDA Remote connection profile: Connect or Disconnect, its relay server, port, channel key and
 * mode, Rename and Delete. Its channel key is kept as the key of the NVDA Remote screen is: on this
 * phone only.
 */
class ConnectionProfileFragment : NotificationCodeFragment(R.string.title_pref_nvda_remote_profiles) {

  private val id: String by lazy { requireArguments().getString(ARG_ID).orEmpty() }

  private val onChange: () -> Unit = { if (isAdded) rebuild() }

  private val remotePrefs: NvdaRemotePrefs
    get() = NvdaRemotePrefs(requireContext())

  private val profile: NvdaRemotePrefs.Profile?
    get() = remotePrefs.profiles().firstOrNull { it.id == id }

  override fun getTitle(): CharSequence = profile?.name ?: getText(R.string.title_pref_nvda_remote_profiles)

  override fun onResume() {
    super.onResume()
    NvdaRemote.addListener(onChange)
  }

  override fun onPause() {
    NvdaRemote.removeListener(onChange)
    super.onPause()
  }

  override fun build(screen: PreferenceGroup) {
    val profile = profile
    if (profile == null) {
      // Deleted, or restored settings without it.
      activity?.onBackPressedDispatcher?.onBackPressed()
      return
    }
    if (NvdaRemote.isActive()) {
      screen.action(getString(R.string.nvda_remote_disconnect)) { NvdaRemote.disconnect() }
    } else {
      screen.action(getString(R.string.nvda_remote_connect)) {
        remotePrefs.useProfile(id)
        NvdaRemote.connect()
      }
    }
    screen.action(getString(R.string.title_pref_nvda_remote_host), profile.host) {
      askText(
        getString(R.string.title_pref_nvda_remote_host),
        profile.host,
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI,
      ) { entered, _, _ ->
        val host = NvdaRemotePrefs.cleanHost(entered) ?: return@askText ""
        update { it.copy(host = host) }
        null
      }
    }
    screen.action(getString(R.string.title_pref_nvda_remote_port), profile.port.toString()) {
      askText(
        getString(R.string.title_pref_nvda_remote_port),
        profile.port.toString(),
        inputType = InputType.TYPE_CLASS_NUMBER,
      ) { entered, _, _ ->
        val port = NvdaRemotePrefs.parsePort(entered) ?: return@askText ""
        update { it.copy(port = port) }
        null
      }
    }
    screen.action(getString(R.string.title_pref_nvda_remote_key)) {
      askText(
        getString(R.string.title_pref_nvda_remote_key),
        remotePrefs.profileKey(id).orEmpty(),
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
      ) { entered, _, _ ->
        remotePrefs.setProfileKey(id, entered)
        null
      }
    }
    val modes =
      listOf<CharSequence>(
        getString(R.string.nvda_remote_mode_controlled),
        getString(R.string.nvda_remote_mode_controls),
      )
    val roles = listOf(NvdaProtocol.Role.CONTROLLED, NvdaProtocol.Role.CONTROLS)
    val mode = roles.indexOf(profile.role)
    screen.action(getString(R.string.title_pref_nvda_remote_mode), modes[mode]) {
      choose(getString(R.string.title_pref_nvda_remote_mode), modes, mode) { chosen ->
        update { it.copy(role = roles[chosen]) }
      }
    }
    screen.action(getString(R.string.voice_profile_rename)) { rename() }
    screen.action(getString(R.string.voice_profile_delete)) {
      confirm(getString(R.string.voice_profile_delete_confirm, profile.name), R.string.voice_profile_delete) {
        remotePrefs.deleteProfile(id)
        activity?.onBackPressedDispatcher?.onBackPressed()
      }
    }
  }

  private fun rename() {
    val profile = profile ?: return
    askText(
      getString(R.string.voice_profile_rename),
      profile.name,
      hint = getString(R.string.title_pref_voice_profile_name),
      inputType = InputType.TYPE_CLASS_TEXT,
    ) { entered, _, _ ->
      val name = NvdaRemotePrefs.cleanName(entered)
      when {
        name.isEmpty() -> ""
        nameTaken(remotePrefs, name, id) -> getString(R.string.nvda_remote_profile_name_taken, name)
        else -> {
          update { it.copy(name = name) }
          requireActivity().title = name
          null
        }
      }
    }
  }

  private fun update(change: (NvdaRemotePrefs.Profile) -> NvdaRemotePrefs.Profile) {
    remotePrefs.updateProfile(id, change)
    rebuild()
  }

  companion object {
    const val ARG_ID = "id"
  }
}

/** Whether a profile other than [exceptId], or Default, is called [name]. */
private fun NotificationCodeFragment.nameTaken(
  remotePrefs: NvdaRemotePrefs,
  name: String,
  exceptId: String?,
): Boolean =
  name.equals(getString(R.string.gesture_profile_default), ignoreCase = true) ||
    remotePrefs.profiles().any { it.id != exceptId && it.name.equals(name, ignoreCase = true) }
