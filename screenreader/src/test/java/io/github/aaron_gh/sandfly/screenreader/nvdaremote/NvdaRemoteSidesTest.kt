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

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.view.KeyEvent
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.commands.Commands
import io.github.aaron_gh.sandfly.screenreader.keyboard.SandFlyPhysicalKeyboardShortcut
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.NvdaProtocol.Message
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
class NvdaRemoteSidesTest {
  private lateinit var context: Context
  private var now = 1_000L

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    FormFactorUtils.initialize(context)
  }

  private fun key(vk: Int, pressed: Boolean, extended: Boolean = false) =
    Message.Key(vk, 0, extended, pressed, 1)

  @Test
  fun remoteKeysCarryModifiersAndRepeats() {
    val keys = RemoteKeyState { now }
    keys.translate(key(WindowsKeys.VK_LSHIFT, true))
    val down = keys.translate(key(0x41, true)).single()
    assertEquals(KeyEvent.ACTION_DOWN, down.event.action)
    assertEquals(KeyEvent.KEYCODE_A, down.event.keyCode)
    assertTrue(down.event.isShiftPressed)
    assertEquals('A', down.typed)
    now += 30
    val repeat = keys.translate(key(0x41, true)).single()
    assertEquals(1, repeat.event.repeatCount)
    assertEquals(down.event.downTime, repeat.event.downTime)
    val up = keys.translate(key(0x41, false)).single()
    assertEquals(KeyEvent.ACTION_UP, up.event.action)
    assertNull(up.typed)
    keys.translate(key(WindowsKeys.VK_LSHIFT, false))
    assertEquals(0, keys.heldCount)
  }

  @Test
  fun remoteKeysIgnoreUnknownKeysAndStrayUps() {
    val keys = RemoteKeyState { now }
    assertTrue(keys.translate(key(WindowsKeys.VK_NONE, true)).isEmpty())
    assertTrue(keys.translate(key(0, true)).isEmpty())
    assertTrue(keys.translate(key(0xAE, true, extended = true)).isEmpty())
    assertTrue(keys.translate(key(0x41, false)).isEmpty())
  }

  @Test
  fun heldRemoteKeysAreCapped() {
    val keys = RemoteKeyState { now }
    for (vk in 0x41 until 0x41 + RemoteKeyState.MAX_HELD) keys.translate(key(vk, true))
    assertEquals(RemoteKeyState.MAX_HELD, keys.heldCount)
    val events = keys.translate(key(0x5A, true))
    assertEquals(2, events.size)
    assertEquals(KeyEvent.ACTION_UP, events[0].event.action)
    assertEquals(KeyEvent.KEYCODE_A, events[0].event.keyCode)
    assertEquals(KeyEvent.KEYCODE_Z, events[1].event.keyCode)
    assertEquals(RemoteKeyState.MAX_HELD, keys.heldCount)
  }

  @Test
  fun releaseAllReleasesModifiersLast() {
    val keys = RemoteKeyState { now }
    keys.translate(key(WindowsKeys.VK_LCONTROL, true))
    keys.translate(key(0x43, true))
    val ups = keys.releaseAll()
    assertEquals(listOf(KeyEvent.KEYCODE_C, KeyEvent.KEYCODE_CTRL_LEFT), ups.map { it.keyCode })
    assertTrue(ups.all { it.action == KeyEvent.ACTION_UP })
    assertEquals(0, keys.heldCount)
  }

  @Test
  fun metaBackspaceAndMetaEnterBecomeBackAndHome() {
    val keys = RemoteKeyState { now }
    keys.translate(key(WindowsKeys.VK_LWIN, true))
    val back = keys.translate(key(0x08, true)).single()
    assertEquals(KeyEvent.KEYCODE_BACK, back.event.keyCode)
    assertFalse(back.event.isMetaPressed)
    assertNull(back.typed)
    assertEquals(KeyEvent.KEYCODE_BACK, keys.translate(key(0x08, true)).single().event.keyCode)
    // The up stays Back after Meta goes up first.
    keys.translate(key(WindowsKeys.VK_LWIN, false))
    val backUp = keys.translate(key(0x08, false)).single()
    assertEquals(KeyEvent.ACTION_UP, backUp.event.action)
    assertEquals(KeyEvent.KEYCODE_BACK, backUp.event.keyCode)

    keys.translate(key(0x5C, true, extended = true))
    assertEquals(KeyEvent.KEYCODE_HOME, keys.translate(key(0x0D, true)).single().event.keyCode)
    assertEquals(KeyEvent.KEYCODE_NUMPAD_ENTER, keys.translate(key(0x0D, true, extended = true)).single().event.keyCode)
    val ups = keys.releaseAll()
    assertEquals(
      listOf(KeyEvent.KEYCODE_HOME, KeyEvent.KEYCODE_NUMPAD_ENTER, KeyEvent.KEYCODE_META_RIGHT),
      ups.map { it.keyCode },
    )
    assertFalse(ups[0].isMetaPressed)
    assertTrue(ups[1].isMetaPressed)
  }

  @Test
  fun backspaceAndEnterWithoutMetaStayKeys() {
    val keys = RemoteKeyState { now }
    assertEquals(KeyEvent.KEYCODE_DEL, keys.translate(key(0x08, true)).single().event.keyCode)
    // Meta pressed while Backspace is held doesn't change the held key.
    keys.translate(key(WindowsKeys.VK_LWIN, true))
    assertEquals(KeyEvent.KEYCODE_DEL, keys.translate(key(0x08, true)).single().event.keyCode)
    assertEquals(KeyEvent.KEYCODE_DEL, keys.translate(key(0x08, false)).single().event.keyCode)
    keys.translate(key(WindowsKeys.VK_LWIN, false))
    keys.translate(key(WindowsKeys.VK_LCONTROL, true))
    assertEquals(KeyEvent.KEYCODE_ENTER, keys.translate(key(0x0D, true)).single().event.keyCode)
  }

  @Test
  fun remoteFallbackKeysGoBackAndHome() {
    val back = AccessibilityService.GLOBAL_ACTION_BACK
    val home = AccessibilityService.GLOBAL_ACTION_HOME
    assertEquals(back, RemoteKeyInput.globalAction(KeyEvent.KEYCODE_BACK, 0, escapeToConnection = false))
    assertEquals(home, RemoteKeyInput.globalAction(KeyEvent.KEYCODE_HOME, KeyEvent.META_SHIFT_ON, escapeToConnection = false))
    assertEquals(back, RemoteKeyInput.globalAction(KeyEvent.KEYCODE_ESCAPE, 0, escapeToConnection = false))
    assertEquals(
      home,
      RemoteKeyInput.globalAction(KeyEvent.KEYCODE_ESCAPE, KeyEvent.META_ALT_ON or KeyEvent.META_ALT_LEFT_ON, escapeToConnection = false),
    )
    assertNull(RemoteKeyInput.globalAction(KeyEvent.KEYCODE_ESCAPE, 0, escapeToConnection = true))
    assertNull(RemoteKeyInput.globalAction(KeyEvent.KEYCODE_DEL, KeyEvent.META_META_ON, escapeToConnection = false))
    assertNull(RemoteKeyInput.globalAction(KeyEvent.KEYCODE_ENTER, 0, escapeToConnection = false))
  }

  @Test
  fun numpadDigitsFromNvdaTypeDigits() {
    val keys = RemoteKeyState { now }
    val down = keys.translate(key(0x67, true)).single()
    assertEquals(KeyEvent.KEYCODE_NUMPAD_7, down.event.keyCode)
    assertEquals('7', down.typed)
  }

  @Test
  fun policyAllowsNavigationAndRefusesSettingsScriptsAndShizuku() {
    val policy = RemoteCommandPolicy(context)
    fun value(id: Int) = context.getString(id)
    assertTrue(policy.allows(value(R.string.shortcut_value_next)))
    assertTrue(policy.allows(value(R.string.shortcut_value_perform_click_action)))
    assertTrue(policy.allows(value(R.string.shortcut_value_back)))
    assertTrue(policy.allows(value(R.string.shortcut_value_pause_or_resume_feedback)))
    assertFalse(policy.allows(value(R.string.shortcut_value_toggle_scripts)))
    assertFalse(policy.allows(value(R.string.shortcut_value_script_commands)))
    assertFalse(policy.allows(value(R.string.shortcut_value_turn_off_sandfly)))
    assertFalse(policy.allows(value(R.string.shortcut_value_pause_sandfly)))
    assertFalse(policy.allows(value(R.string.shortcut_value_toggle_touch_lock)))
    assertFalse(policy.allows(value(R.string.shortcut_value_restart_phone)))
    assertFalse(policy.allows(value(R.string.shortcut_value_power_off_phone)))
    assertFalse(policy.allows(value(R.string.shortcut_value_speech_rate_increase)))
    assertFalse(policy.allows(value(R.string.shortcut_value_verbosity_settings)))
    assertFalse(policy.allows(value(R.string.shortcut_value_nvda_remote_connect)))
    assertFalse(policy.allows(value(R.string.shortcut_value_dictate)))
    assertFalse(policy.allows(Commands.keyboardValue(context, SandFlyPhysicalKeyboardShortcut.OPEN_SANDFLY_SETTINGS)))
    assertFalse(policy.allows(Commands.keyboardValue(context, SandFlyPhysicalKeyboardShortcut.TOGGLE_PASS_KEYS_TO_APP)))
    assertFalse(policy.allows("SCRIPT_COMMAND:anything"))
    assertFalse(policy.allows("SFPRO_REMOTE_CONTROL"))
  }

  @Test
  fun gesturesSendTheKeysThatDoTheSameOnTheComputer() {
    val keys = ControllingSide.gestureKeys(context)
    val next = keys.getValue(context.getString(R.string.shortcut_value_next))
    assertEquals(listOf(WindowsKeys.WinKey(0x28, 0x50, true)), next)
    val previousContainer = keys.getValue(context.getString(R.string.shortcut_value_prev_container))
    assertEquals(listOf(WindowsKeys.VK_LSHIFT, 0x09), previousContainer.map { it.vk })
    assertNull(keys[context.getString(R.string.shortcut_value_nvda_remote_switch)])
    assertNull(keys[context.getString(R.string.shortcut_value_toggle_scripts)])
  }

  @Test
  fun prefsCleanHostPortAndKey() {
    assertEquals("nvdaremote.com", NvdaRemotePrefs.cleanHost(" nvdaremote.com "))
    assertEquals("::1", NvdaRemotePrefs.cleanHost("[::1]"))
    assertNull(NvdaRemotePrefs.cleanHost("bad host/x"))
    assertNull(NvdaRemotePrefs.cleanHost(""))
    assertEquals(6837, NvdaRemotePrefs.parsePort("6837"))
    assertNull(NvdaRemotePrefs.parsePort("0"))
    assertNull(NvdaRemotePrefs.parsePort("70000"))
    assertEquals("key", NvdaRemotePrefs.cleanKey(" key "))
    assertNull(NvdaRemotePrefs.cleanKey("a\nb"))
    assertNull(NvdaRemotePrefs.cleanKey("x".repeat(300)))
  }

  @Test
  fun prefsKeepTrustedFingerprintsPerServer() {
    val prefs = NvdaRemotePrefs(context)
    prefs.trust("Example.com", 6837, "AB")
    assertEquals("ab", prefs.trustedFingerprint("example.com", 6837))
    assertNull(prefs.trustedFingerprint("example.com", 6838))
    for (i in 0 until 40) prefs.trust("host$i", 1, "f$i")
    assertNull(prefs.trustedFingerprint("example.com", 6837))
    assertEquals("f39", prefs.trustedFingerprint("host39", 1))
    prefs.channelKey = "secret"
    assertEquals("secret", prefs.channelKey)
    assertEquals(
      "secret",
      context.getSharedPreferences(NvdaRemotePrefs.SECRETS, Context.MODE_PRIVATE).getString("channel_key", null),
    )
  }
}
