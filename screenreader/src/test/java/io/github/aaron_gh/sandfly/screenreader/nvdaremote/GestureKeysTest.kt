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
import android.content.SharedPreferences
import android.view.KeyEvent
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.GestureKeys.Combo
import io.github.aaron_gh.sandfly.screenreader.nvdaremote.WindowsKeys.WinKey
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
class GestureKeysTest {
  private lateinit var context: Context
  private lateinit var prefs: SharedPreferences
  private val owner = Any()

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    prefs = context.getSharedPreferences("gesture_keys_test", Context.MODE_PRIVATE)
    prefs.edit().clear().commit()
  }

  @After
  fun tearDown() {
    GestureKeys.stop(owner)
  }

  private fun key(id: Int) = context.getString(id)

  @Test
  fun defaultsAreTheRequestedKeys() {
    val keys = GestureKeys.read(context, prefs)
    assertEquals(Combo(0, KeyEvent.KEYCODE_DPAD_RIGHT), keys[key(R.string.pref_shortcut_right_key)])
    assertEquals(Combo(0, KeyEvent.KEYCODE_DPAD_LEFT), keys[key(R.string.pref_shortcut_left_key)])
    assertEquals(Combo(0, KeyEvent.KEYCODE_DPAD_UP), keys[key(R.string.pref_shortcut_up_key)])
    assertEquals(Combo(0, KeyEvent.KEYCODE_DPAD_DOWN), keys[key(R.string.pref_shortcut_down_key)])
    assertEquals(Combo(0, KeyEvent.KEYCODE_ENTER), keys[key(R.string.pref_shortcut_1finger_2tap_key)])
    assertEquals(Combo(0, KeyEvent.KEYCODE_TAB), keys[key(R.string.pref_shortcut_2finger_swipe_right_key)])
    assertEquals(
      Combo(GestureKeys.SHIFT, KeyEvent.KEYCODE_TAB),
      keys[key(R.string.pref_shortcut_2finger_swipe_left_key)],
    )
    assertEquals(Combo(0, KeyEvent.KEYCODE_ESCAPE), keys[key(R.string.pref_shortcut_2finger_1tap_key)])
    assertEquals(8, keys.size)
  }

  @Test
  fun combinationsAreSavedAndParsed() {
    val sayAll = Combo(GestureKeys.NVDA, KeyEvent.KEYCODE_DPAD_DOWN)
    assertEquals("NVDA+DPAD_DOWN", GestureKeys.format(sayAll))
    assertEquals(sayAll, GestureKeys.parse("NVDA+DPAD_DOWN"))
    val all = Combo(GestureKeys.MODIFIERS.fold(0) { a, b -> a or b }, KeyEvent.KEYCODE_F5)
    assertEquals(all, GestureKeys.parse(GestureKeys.format(all)))
    for (keyCode in GestureKeys.KEYS) {
      val combo = Combo(GestureKeys.CTRL, keyCode)
      assertEquals(combo, GestureKeys.parse(GestureKeys.format(combo)))
    }
  }

  @Test
  fun badCombinationsAreRefused() {
    assertNull(GestureKeys.parse(null))
    assertNull(GestureKeys.parse(""))
    assertNull(GestureKeys.parse("NVDA+"))
    assertNull(GestureKeys.parse("HYPER+TAB"))
    assertNull(GestureKeys.parse("VOLUME_UP"))
    assertNull(GestureKeys.parse("POWER"))
    assertNull(GestureKeys.parse("nvda+tab"))
    assertNull(GestureKeys.parse("NVDA+".repeat(20) + "TAB"))
  }

  @Test
  fun everyKeyIsAWindowsKey() {
    for (keyCode in GestureKeys.KEYS) {
      assertNotNull(KeyEvent.keyCodeToString(keyCode), GestureKeys.winKeys(Combo(0, keyCode)))
    }
  }

  @Test
  fun modifiersArePressedFirstAndNvdaIsInsert() {
    val keys = GestureKeys.winKeys(Combo(GestureKeys.NVDA or GestureKeys.SHIFT, KeyEvent.KEYCODE_DPAD_DOWN))!!
    assertEquals(
      listOf(
        WindowsKeys.fromAndroid(KeyEvent.KEYCODE_INSERT, 0),
        WindowsKeys.fromAndroid(KeyEvent.KEYCODE_SHIFT_LEFT, 0),
        WindowsKeys.fromAndroid(KeyEvent.KEYCODE_DPAD_DOWN, 0),
      ),
      keys,
    )
    assertEquals(WindowsKeys.VK_INSERT, keys[0].vk)
  }

  @Test
  fun keysAreChangedRemovedAndReset() {
    val right = key(R.string.pref_shortcut_right_key)
    val left = key(R.string.pref_shortcut_left_key)
    val combo = Combo(GestureKeys.NVDA, KeyEvent.KEYCODE_A)
    GestureKeys.set(context, prefs, right, combo)
    GestureKeys.set(context, prefs, left, null)
    val keys = GestureKeys.read(context, prefs)
    assertEquals(combo, keys[right])
    assertFalse(left in keys)
    assertEquals(7, keys.size)
    GestureKeys.reset(prefs)
    assertEquals(GestureKeys.defaults(context), GestureKeys.read(context, prefs))
  }

  @Test
  fun badSavedValuesAreLeftOut() {
    prefs.edit().putString(GestureKeys.KEY, "{\"a\":\"TAB\",\"b\":\"NOPE\",\"c\":true}").commit()
    assertEquals(mapOf("a" to Combo(0, KeyEvent.KEYCODE_TAB)), GestureKeys.read(context, prefs))
    prefs.edit().putString(GestureKeys.KEY, "not json").commit()
    assertEquals(GestureKeys.defaults(context), GestureKeys.read(context, prefs))
  }

  @Test
  fun gesturesSendTheirKeysWhileOn() {
    val right = key(R.string.pref_shortcut_right_key)
    val twoFingerRight = key(R.string.pref_shortcut_2finger_swipe_right_key)
    val toggle = key(R.string.shortcut_value_nvda_remote_gesture_keys)
    val sent = ArrayList<List<WinKey>>()
    assertFalse(GestureKeys.onGesture(right, "NEXT"))
    assertFalse(GestureKeys.takesGesture(right))

    GestureKeys.start(owner, GestureKeys.defaults(context), setOf(toggle), setOf(twoFingerRight)) {
      sent += it
    }
    assertTrue(GestureKeys.isActive())
    assertTrue(GestureKeys.takesGesture(right))
    assertFalse(GestureKeys.takesGesture("pref_shortcut_up_and_down"))
    assertTrue(GestureKeys.takesTwoFingerSwipes())
    assertTrue(GestureKeys.onGesture(right, "NEXT"))
    assertEquals(listOf(WindowsKeys.fromAndroid(KeyEvent.KEYCODE_DPAD_RIGHT, 0)), sent.single())
    // The gesture of an NVDA Remote command runs it, whatever key it has.
    assertFalse(GestureKeys.onGesture(right, toggle))
    assertFalse(GestureKeys.onGesture("pref_shortcut_up_and_down", "NEXT"))
    assertEquals(1, sent.size)

    // Only the side that started them stops them.
    GestureKeys.stop(Any())
    assertTrue(GestureKeys.isActive())
    GestureKeys.stop(owner)
    assertFalse(GestureKeys.isActive())
    assertFalse(GestureKeys.takesTwoFingerSwipes())
    assertFalse(GestureKeys.onGesture(right, "NEXT"))
  }

  @Test
  fun twoFingerSwipesAreTakenOnlyWithAKey() {
    val right = key(R.string.pref_shortcut_right_key)
    GestureKeys.start(owner, mapOf(right to Combo(0, KeyEvent.KEYCODE_TAB)), emptySet(), setOf("other")) {}
    assertFalse(GestureKeys.takesTwoFingerSwipes())
  }
}
