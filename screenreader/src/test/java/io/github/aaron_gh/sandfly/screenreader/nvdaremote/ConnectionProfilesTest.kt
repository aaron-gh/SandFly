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

import android.content.Context
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.NvdaProtocol.Role
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ConnectionProfilesTest {
  private lateinit var context: Context
  private lateinit var prefs: NvdaRemotePrefs

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
    context.getSharedPreferences(NvdaRemotePrefs.SECRETS, Context.MODE_PRIVATE).edit().clear().commit()
    prefs = NvdaRemotePrefs(context)
  }

  @Test
  fun defaultIsUsedWithoutProfiles() {
    prefs.channelKey = "home"
    assertEquals(
      NvdaRemotePrefs.Connection(NvdaProtocol.DEFAULT_HOST, NvdaProtocol.DEFAULT_PORT, "home", Role.CONTROLLED),
      prefs.connection(),
    )
    assertNull(prefs.profileInUse())
  }

  @Test
  fun profileStartsWithDefaultAndConnectsWithItsOwnSettings() {
    prefs.channelKey = "home"
    val profile = prefs.addProfile("Office")!!
    assertEquals(NvdaProtocol.DEFAULT_HOST, profile.host)
    assertEquals("home", prefs.profileKey(profile.id))
    prefs.updateProfile(profile.id) { it.copy(host = "relay.example", port = 1234, role = Role.CONTROLS) }
    prefs.setProfileKey(profile.id, "office")
    prefs.useProfile(profile.id)
    assertEquals(NvdaRemotePrefs.Connection("relay.example", 1234, "office", Role.CONTROLS), prefs.connection())
    // Default keeps its own key.
    assertEquals("home", prefs.channelKey)
  }

  @Test
  fun profileWithoutKeyDoesNotConnect() {
    prefs.channelKey = "home"
    val profile = prefs.addProfile("Office")!!
    prefs.setProfileKey(profile.id, "")
    prefs.useProfile(profile.id)
    assertNull(prefs.connection())
  }

  @Test
  fun deletingTheProfileInUseGoesBackToDefault() {
    prefs.channelKey = "home"
    val profile = prefs.addProfile("Office")!!
    prefs.useProfile(profile.id)
    prefs.deleteProfile(profile.id)
    assertTrue(prefs.profiles().isEmpty())
    assertNull(prefs.profileKey(profile.id))
    assertEquals("home", prefs.connection()!!.key)
  }

  @Test
  fun profilesAreSavedWithoutKeys() {
    prefs.channelKey = "secret"
    prefs.addProfile("Office")
    val json = SharedPreferencesUtils.getSharedPreferences(context).getString(NvdaRemotePrefs.KEY_PROFILES, null)!!
    assertTrue(json.contains("Office"))
    assertTrue(!json.contains("secret"))
  }

  @Test
  fun badSavedProfilesAreLeftOut() {
    val json =
      """[{"id":"a","name":"A","host":"h.example","port":"1","mode":"controls"},""" +
        """{"id":"a","name":"Same id","host":"h.example","port":"1"},""" +
        """{"id":"b","name":"Bad host","host":"bad host/x","port":"1"},""" +
        """{"id":"c","name":"Bad port","host":"h.example","port":"0"},""" +
        """{"id":"","name":"No id","host":"h.example","port":"1"},""" +
        """{"id":"d","name":"","host":"h.example","port":"1"},5]"""
    assertEquals(
      listOf(NvdaRemotePrefs.Profile("a", "A", "h.example", 1, Role.CONTROLS)),
      NvdaRemotePrefs.parseProfiles(json),
    )
    assertTrue(NvdaRemotePrefs.parseProfiles("not json").isEmpty())
    val many = (1..200).joinToString(",", "[", "]") { """{"id":"$it","name":"$it","host":"h","port":"1"}""" }
    assertEquals(NvdaRemotePrefs.MAX_PROFILES, NvdaRemotePrefs.parseProfiles(many).size)
  }

  @Test
  fun profilesRoundTrip() {
    val profiles =
      listOf(
        NvdaRemotePrefs.Profile("1", "Home", "nvdaremote.com", 6837, Role.CONTROLLED),
        NvdaRemotePrefs.Profile("2", "Office", "::1", 6000, Role.CONTROLS),
      )
    assertEquals(profiles, NvdaRemotePrefs.parseProfiles(NvdaRemotePrefs.profilesToJson(profiles)))
  }
}
