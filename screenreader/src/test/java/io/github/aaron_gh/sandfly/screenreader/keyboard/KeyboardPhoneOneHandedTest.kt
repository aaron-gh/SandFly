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

package io.github.aaron_gh.sandfly.screenreader.keyboard

import android.content.Context
import android.os.Looper
import android.view.KeyEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.commands.Commands
import io.github.aaron_gh.sandfly.screenreader.focusmanagement.AccessibilityFocusMonitor
import io.github.aaron_gh.sandfly.screenreader.keyboard.SandFlyPhysicalKeyboardShortcut as Key
import io.github.aaron_gh.sandfly.screenreader.tutorial.TutorialHooks
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.ServiceStateListener
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import java.time.Duration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

/** The keyboard phone one-handed keymap: one key at a time, held down for the other direction. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class KeyboardPhoneOneHandedTest {
  private lateinit var context: Context
  private lateinit var manager: KeyComboManager
  /** The commands that keys ran. */
  private val ran = mutableListOf<String>()
  private var time = 1_000L

  private val rightShift = KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_RIGHT_ON
  private val alt = KeyEvent.META_ALT_ON or KeyEvent.META_ALT_LEFT_ON

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    FormFactorUtils.initialize(context)
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
    TutorialHooks.listener =
      object : TutorialHooks.Listener {
        override fun onGesture(gestureId: Int, action: String) = false

        override fun onKeys(keys: String?, command: String): Boolean {
          ran += command
          return true
        }

        override fun onSystemKeys(keyCode: Int) = false

        override fun onBrowseMode(enabled: Boolean) {}

        override fun onContinuousReading(active: Boolean) {}
      }
  }

  @After
  fun tearDown() {
    TutorialHooks.listener = null
  }

  private fun start(sandFlyKey: SandFlyKey = SandFlyKey.RIGHT_SHIFT) {
    val keymap = Keymap.KEYBOARD_PHONE_ONE_HANDED
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .putString(
        context.getString(R.string.pref_select_keymap_key),
        context.getString(keymap.valueRes),
      )
      .putString(keymap.sandFlyKeyPref, context.getString(sandFlyKey.valueRes))
      .commit()
    manager =
      KeyComboManager.create(context).apply {
        onServiceStateChanged(ServiceStateListener.SERVICE_STATE_ACTIVE)
      }
  }

  private fun model(sandFlyKey: SandFlyKey): NewKeyComboModel {
    val keymap = Keymap.KEYBOARD_PHONE_ONE_HANDED
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .putString(keymap.sandFlyKeyPref, context.getString(sandFlyKey.valueRes))
      .commit()
    return NewKeyComboModel(context, keymap)
  }

  private fun browseMode(on: Boolean) {
    ReflectionHelpers.setField(manager, "browseModeEnabled", on)
  }

  /** Puts SandFly focus on an option, away from a text field with input focus, or on nothing. */
  private fun focus(onOption: Boolean) {
    val field =
      AccessibilityNodeInfoCompat.wrap(
        AccessibilityNodeInfo.obtain().apply {
          isFocused = true
          isEditable = true
          text = "field"
        }
      )
    val option =
      AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain().apply { text = "option" })
    val monitor =
      object : AccessibilityFocusMonitor(null, null, null) {
        override fun getInputFocus() = field

        override fun getAccessibilityFocus(useInputFocusIfEmpty: Boolean) =
          if (onOption) option else null
      }
    ReflectionHelpers.setField(manager, "accessibilityFocusMonitor", monitor)
  }

  private fun key(action: Int, keyCode: Int, metaState: Int = 0): Boolean {
    time += 10
    return manager.onKeyEvent(KeyEvent(time, time, action, keyCode, 0, metaState), null)
  }

  /** Presses and releases [keyCode], then waits, so the next press is new. */
  private fun press(keyCode: Int): Boolean {
    val taken = key(KeyEvent.ACTION_DOWN, keyCode)
    key(KeyEvent.ACTION_UP, keyCode)
    time += 1_000
    return taken
  }

  /** Holds [keyCode] down until its held shortcut runs, then releases it. */
  private fun hold(keyCode: Int, metaState: Int = 0): Boolean {
    val taken = key(KeyEvent.ACTION_DOWN, keyCode, metaState)
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(KeyPresses.HOLD_MS + 50))
    time += KeyPresses.HOLD_MS + 50
    key(KeyEvent.ACTION_UP, keyCode)
    time += 1_000
    return taken
  }

  /** Presses the SandFly key, Right Shift, twice. */
  private fun sandFlyKeyTwice() {
    key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SHIFT_RIGHT, rightShift)
    key(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_SHIFT_RIGHT)
    key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SHIFT_RIGHT, rightShift)
    key(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_SHIFT_RIGHT)
    time += 1_000
  }

  private fun value(action: Key): String = Commands.valueOfKeyboardAction(context, action)

  private fun last(): String = ran.last()

  @Test
  fun noDefaultNeedsTwoKeysTogetherButKeyboardInputAndTextFieldCommands() {
    val model = model(SandFlyKey.RIGHT_SHIFT)
    val twoKeys =
      model.keyComboMap.filter { (_, it) ->
        it.keyComboCode != KeyComboModel.KEY_COMBO_CODE_UNASSIGNED.toLong() &&
          !it.isModifierKeys &&
          (it.isTriggerModifierUsed ||
            it.modifiers and
              (KeyEvent.META_SHIFT_ON or KeyEvent.META_ALT_ON or KeyEvent.META_CTRL_ON) != 0)
      }.keys
    // The SandFly keyboard's commands in text fields, where single keys are typing.
    val textFieldCommands =
      listOf(
          R.string.shortcut_value_search_emoji,
          R.string.shortcut_value_toggle_editing_mode,
          R.string.shortcut_value_spell_password_field,
          R.string.shortcut_value_choose_symbol,
        )
        .map { Commands.shortcutKey(context.getString(it)) }
    assertEquals(
      (textFieldCommands + context.getString(R.string.keycombo_shortcut_toggle_keyboard_input))
        .toSet(),
      twoKeys,
    )
  }

  @Test
  fun keysPressedRunTheirShortcutAndHeldTheOtherDirection() {
    start()
    assertTrue(press(KeyEvent.KEYCODE_SPACE))
    assertEquals(value(Key.NAVIGATE_NEXT_DEFAULT), last())
    assertTrue(press(KeyEvent.KEYCODE_H))
    assertEquals(value(Key.NAVIGATE_NEXT_HEADING), last())
    assertTrue(hold(KeyEvent.KEYCODE_H))
    assertEquals(value(Key.NAVIGATE_PREVIOUS_HEADING), last())
    hold(KeyEvent.KEYCODE_DEL)
    assertEquals(value(Key.HOME), last())
    press(KeyEvent.KEYCODE_DEL)
    assertEquals(value(Key.BACK), last())
    hold(KeyEvent.KEYCODE_N)
    assertEquals(value(Key.RECENT_APPS), last())
    val count = ran.size
    // B held has no shortcut outside browse mode, so B goes on as B.
    press(KeyEvent.KEYCODE_B)
    assertEquals(value(Key.NAVIGATE_LAST), last())
    assertEquals(count + 1, ran.size)
  }

  @Test
  fun sandFlyKeyTwiceMovesBackAnywhereAndHeldTurnsBrowseModeOnOrOff() {
    start()
    sandFlyKeyTwice()
    assertEquals(value(Key.NAVIGATE_PREVIOUS_DEFAULT), last())
    hold(KeyEvent.KEYCODE_SHIFT_RIGHT, rightShift)
    assertEquals(value(Key.TOGGLE_BROWSE_MODE_EXTRA), last())
  }

  @Test
  fun keyReleasedWhileKeyboardInputIsOffLeavesKeysPressedTwiceWorking() {
    start()
    // An app such as LinDeck takes every key while Back, pressed before, is still down.
    key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK)
    ReflectionHelpers.setField(manager, "keyboardInputOff", true)
    key(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK)
    ReflectionHelpers.setField(manager, "keyboardInputOff", false)
    time += 1_000
    sandFlyKeyTwice()
    assertEquals(value(Key.NAVIGATE_PREVIOUS_DEFAULT), last())
  }

  @Test
  fun heldLettersInBrowseModeMoveBack() {
    start()
    browseMode(true)
    press(KeyEvent.KEYCODE_B)
    assertEquals(value(Key.NAVIGATE_NEXT_BUTTON), last())
    hold(KeyEvent.KEYCODE_B)
    assertEquals(value(Key.NAVIGATE_PREVIOUS_BUTTON), last())
    hold(KeyEvent.KEYCODE_K)
    assertEquals(value(Key.NAVIGATE_PREVIOUS_LINK_EXTRA), last())
    // Outside browse mode, K held is keyboard practice.
    browseMode(false)
    hold(KeyEvent.KEYCODE_K)
    assertEquals(value(Key.TOGGLE_KEY_PRACTICE), last())
  }

  @Test
  fun enterHeldPressesLongWhereSandFlyFocusIs() {
    start()
    focus(onOption = true)
    // Space types into the text field with input focus; the SandFly key twice moves out of it.
    assertFalse(press(KeyEvent.KEYCODE_SPACE))
    sandFlyKeyTwice()
    assertTrue(hold(KeyEvent.KEYCODE_ENTER))
    assertEquals(value(Key.PERFORM_LONG_CLICK), last())
    assertTrue(press(KeyEvent.KEYCODE_ENTER))
    assertEquals(value(Key.PERFORM_CLICK), last())
    // Without SandFly focus, Enter goes to the app.
    focus(onOption = false)
    val count = ran.size
    assertFalse(key(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
    key(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER)
    assertEquals(count, ran.size)
  }

  @Test
  fun withAltAsTheSandFlyKeySpaceHeldMovesBack() {
    val model = model(SandFlyKey.ALT)
    assertEquals(
      KeyCombo(0, 0, KeyEvent.KEYCODE_SPACE, false).withPressType(KeyCombo.HELD_DOWN),
      model.getKeyComboForKey(context.getString(R.string.keycombo_shortcut_navigate_previous_default)),
    )
    assertEquals(
      KeyCombo.modifierKeys(0, true).withPressType(KeyCombo.PRESSED_TWICE),
      model.getKeyComboForKey(context.getString(R.string.keycombo_shortcut_global_play_pause_media)),
    )
    start(SandFlyKey.ALT)
    hold(KeyEvent.KEYCODE_SPACE)
    assertEquals(value(Key.NAVIGATE_PREVIOUS_DEFAULT), last())
    hold(KeyEvent.KEYCODE_ALT_LEFT, alt)
    assertEquals(value(Key.TOGGLE_BROWSE_MODE_EXTRA), last())
  }

  @Test
  fun heldBrowseModeShortcutsAreWrittenAndEligible() {
    val bHeld =
      KeyCombo(0, 0, KeyEvent.KEYCODE_B, false)
        .withPressType(KeyCombo.HELD_DOWN)
        .withInBrowseMode(true)
    assertEquals(
      bHeld,
      model(SandFlyKey.SYM)
        .getKeyComboForKey(context.getString(R.string.keycombo_shortcut_navigate_previous_button)),
    )
    assertEquals(bHeld, KeyText.parse(KeyText.of(bHeld)!!))
    assertTrue(NewKeyComboModel(context, Keymap.KEYBOARD_PHONE_ONE_HANDED).isEligibleKeyCombo(bHeld))
    assertFalse(
      NewKeyComboModel(context, Keymap.KEYBOARD_PHONE_ONE_HANDED)
        .isEligibleKeyCombo(
          KeyCombo(0, 0, KeyEvent.KEYCODE_B, false)
            .withPressType(KeyCombo.PRESSED_TWICE)
            .withInBrowseMode(true)
        )
    )
  }
}
