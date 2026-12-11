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
import android.view.KeyEvent
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.utils.FormFactorUtils
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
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
class KeymapBehaviorTest {
  private lateinit var context: Context

  @Before
  fun setUp() {
    context = RuntimeEnvironment.getApplication()
    FormFactorUtils.initialize(context)
    SharedPreferencesUtils.getSharedPreferences(context).edit().clear().commit()
  }

  private fun behavior(keymap: Keymap) = KeymapBehaviors.of(context, keymap, custom = null)

  private fun set(setting: KeymapSetting, scope: String, value: String) {
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .putString(KeymapBehaviors.prefKey(setting, scope), value)
      .commit()
  }

  private fun use(keymap: Keymap) {
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .putString(context.getString(R.string.pref_select_keymap_key), context.getString(keymap.valueRes))
      .commit()
  }

  @Test
  fun eachKeymapKeepsItsOwnDefaults() {
    for (keymap in listOf(Keymap.SANDFLY, Keymap.VOICEOVER)) {
      val behavior = behavior(keymap)
      assertEquals(TextFieldEditing.ON_REACHING, behavior.textFields)
      assertEquals(KeysWithoutSandFlyKey.BROWSE_MODE, behavior.keys)
      assertTrue(behavior.sequences)
      assertFalse(behavior.presses)
    }
    for (keymap in listOf(Keymap.NVDA, Keymap.JAWS, Keymap.ORCA)) {
      val behavior = behavior(keymap)
      assertEquals(TextFieldEditing.ON_REACHING, behavior.textFields)
      assertEquals(KeysWithoutSandFlyKey.DESKTOP, behavior.keys)
      assertFalse(behavior.sequences)
      assertFalse(behavior.presses)
    }
    for (keymap in
      listOf(
        Keymap.KEYBOARD_PHONE,
        Keymap.KEYBOARD_PHONE_SINGLE_KEYS,
        Keymap.KEYBOARD_PHONE_ONE_HANDED,
        Keymap.BLACKBERRY,
      )) {
      val behavior = behavior(keymap)
      assertEquals(TextFieldEditing.ON_ACTIVATION, behavior.textFields)
      assertEquals(KeysWithoutSandFlyKey.KEYBOARD_PHONE, behavior.keys)
      assertFalse(behavior.sequences)
      assertTrue(behavior.presses)
    }
  }

  @Test
  fun customKeymapDefaultsComeFromTheKeymapItWasCopiedFrom() {
    val fromSandFly = CustomKeymap("1", "A", usesSequences = true)
    assertEquals(
      KeysWithoutSandFlyKey.OUTSIDE_EDITING,
      KeymapBehaviors.of(context, Keymap.SANDFLY, fromSandFly).keys,
    )
    val fromNvda = CustomKeymap("2", "B", usesSequences = false, arrowsNavigate = true)
    assertEquals(KeysWithoutSandFlyKey.DESKTOP, KeymapBehaviors.of(context, Keymap.SANDFLY, fromNvda).keys)
    val fromPhone = CustomKeymap("3", "C", usesSequences = false, arrowsNavigate = true, plainKeys = true)
    val phone = KeymapBehaviors.of(context, Keymap.SANDFLY, fromPhone)
    assertEquals(KeysWithoutSandFlyKey.KEYBOARD_PHONE, phone.keys)
    assertEquals(TextFieldEditing.ON_ACTIVATION, phone.textFields)
    assertTrue(phone.presses)
  }

  private fun assign(keymap: CustomKeymap, command: Int, keys: KeyCombo) {
    KeyComboPersister(context, keymap.persisterPrefix).saveKeyCombo(context.getString(command), keys)
  }

  /** Report 897: Right Arrow as the next item stopped in every text field it reached. */
  @Test
  fun arrowKeysThatMoveItemsMakeTextFieldsStartEditingOnTabOrActivation() {
    val keymap = CustomKeymap("1", "A", usesSequences = true)
    val behavior = { KeymapBehaviors.of(context, Keymap.SANDFLY, keymap) }
    assertEquals(TextFieldEditing.ON_REACHING, behavior().textFields)

    // With the SandFly key or another modifier, the arrow keys don't change the default.
    assign(keymap, R.string.keycombo_shortcut_navigate_next_default, sandFlyArrow)
    assign(keymap, R.string.keycombo_shortcut_navigate_previous, shiftArrow)
    assertEquals(TextFieldEditing.ON_REACHING, behavior().textFields)

    assign(
      keymap,
      R.string.keycombo_shortcut_navigate_next_default,
      KeyCombo(KeyComboModel.NO_MODIFIER, KeyEvent.KEYCODE_DPAD_RIGHT, /* triggerModifierUsed= */ false),
    )
    assertEquals(TextFieldEditing.ON_TAB_OR_ACTIVATION, behavior().textFields)
    assertEquals(
      TextFieldEditing.ON_TAB_OR_ACTIVATION.value,
      behavior().defaultValue(KeymapSetting.TEXT_FIELDS),
    )

    // A value the user chose stays.
    set(KeymapSetting.TEXT_FIELDS, KeymapBehaviors.ALL, TextFieldEditing.ON_REACHING.value)
    assertEquals(TextFieldEditing.ON_REACHING, behavior().textFields)
    set(KeymapSetting.TEXT_FIELDS, keymap.scope, TextFieldEditing.ON_ACTIVATION.value)
    assertEquals(TextFieldEditing.ON_ACTIVATION, behavior().textFields)
  }

  @Test
  fun theModelsDefaultFollowsArrowShortcutsSavedAfterItWasMade() {
    val model = NewKeyComboModel(context, Keymap.SANDFLY)
    assertEquals(TextFieldEditing.ON_REACHING, model.behavior.textFields)
    model.saveKeyCombo(
      context.getString(R.string.keycombo_shortcut_navigate_next_default),
      KeyCombo(KeyComboModel.NO_MODIFIER, KeyEvent.KEYCODE_DPAD_RIGHT, /* triggerModifierUsed= */ false),
    )
    assertEquals(TextFieldEditing.ON_TAB_OR_ACTIVATION, model.behavior.textFields)
    assertEquals(
      TextFieldEditing.ON_TAB_OR_ACTIVATION.value,
      model.behavior.defaultValue(KeymapSetting.TEXT_FIELDS),
    )
  }

  @Test
  fun aLeftArrowThatMovesToThePreviousItemCountsToo() {
    val keymap = CustomKeymap("2", "B", usesSequences = true)
    assign(
      keymap,
      R.string.keycombo_shortcut_navigate_previous,
      KeyCombo(KeyComboModel.NO_MODIFIER, KeyEvent.KEYCODE_DPAD_LEFT, /* triggerModifierUsed= */ false),
    )
    assertEquals(
      TextFieldEditing.ON_TAB_OR_ACTIVATION,
      KeymapBehaviors.of(context, Keymap.SANDFLY, keymap).textFields,
    )
  }

  @Test
  fun anArrowKeyOnlyWhileEditingOrInBrowseModeDoesNotCount() {
    val keymap = CustomKeymap("3", "C", usesSequences = true)
    val right =
      KeyCombo(KeyComboModel.NO_MODIFIER, KeyEvent.KEYCODE_DPAD_RIGHT, /* triggerModifierUsed= */ false)
    assign(keymap, R.string.keycombo_shortcut_navigate_next, right.withWhileEditing(true))
    assign(keymap, R.string.keycombo_shortcut_navigate_next_default, right.withInBrowseMode(true))
    assertEquals(
      TextFieldEditing.ON_REACHING,
      KeymapBehaviors.of(context, Keymap.SANDFLY, keymap).textFields,
    )
  }

  private val sandFlyArrow =
    KeyCombo(KeyComboModel.NO_MODIFIER, KeyEvent.KEYCODE_DPAD_RIGHT, /* triggerModifierUsed= */ true)
  private val shiftArrow =
    KeyCombo(KeyEvent.META_SHIFT_ON, KeyEvent.KEYCODE_DPAD_LEFT, /* triggerModifierUsed= */ false)

  @Test
  fun aKeymapTakesTheDefaultForAllKeymapsUnlessItHasItsOwn() {
    val nvda = behavior(Keymap.NVDA)
    val sandFly = behavior(Keymap.SANDFLY)
    set(KeymapSetting.TEXT_FIELDS, KeymapBehaviors.ALL, TextFieldEditing.ON_ACTIVATION.value)
    assertEquals(TextFieldEditing.ON_ACTIVATION, nvda.textFields)
    assertEquals(TextFieldEditing.ON_ACTIVATION, sandFly.textFields)
    assertEquals(TextFieldEditing.ON_ACTIVATION.value, nvda.defaultValue(KeymapSetting.TEXT_FIELDS))

    set(KeymapSetting.TEXT_FIELDS, nvda.scope, TextFieldEditing.ON_TAB_OR_ACTIVATION.value)
    assertEquals(TextFieldEditing.ON_TAB_OR_ACTIVATION, nvda.textFields)
    assertEquals(TextFieldEditing.ON_ACTIVATION, sandFly.textFields)

    // Default in a keymap takes the default for all keymaps again.
    set(KeymapSetting.TEXT_FIELDS, nvda.scope, KeymapBehaviors.DEFAULT)
    assertEquals(TextFieldEditing.ON_ACTIVATION, nvda.textFields)
    // Each keymap's default for all keymaps gives each its own.
    set(KeymapSetting.TEXT_FIELDS, KeymapBehaviors.ALL, KeymapBehaviors.DEFAULT)
    assertEquals(TextFieldEditing.ON_REACHING, nvda.textFields)
    assertEquals(TextFieldEditing.ON_REACHING.value, nvda.defaultValue(KeymapSetting.TEXT_FIELDS))
  }

  @Test
  fun keysWithoutTheSandFlyKeyChangeHowTheKeymapWorks() {
    val model = NewKeyComboModel(context, Keymap.SANDFLY)
    assertFalse(model.arrowsNavigate())
    assertFalse(model.keysWorkOutsideBrowseMode())
    set(KeymapSetting.KEYS, model.behavior.scope, KeysWithoutSandFlyKey.DESKTOP.value)
    assertTrue(model.arrowsNavigate())
    assertTrue(model.keysWorkOutsideBrowseMode())
    assertFalse(model.plainKeys())
    set(KeymapSetting.KEYS, model.behavior.scope, KeysWithoutSandFlyKey.KEYBOARD_PHONE.value)
    assertTrue(model.plainKeys())
    // Double presses and held keys are a setting of their own.
    assertFalse(model.usesPresses())
    set(KeymapSetting.PRESSES, model.behavior.scope, KeymapBehaviors.ON)
    assertTrue(model.usesPresses())
    set(KeymapSetting.SEQUENCES, model.behavior.scope, KeymapBehaviors.OFF)
    assertFalse(model.usesSequences())
  }

  @Test
  fun everyKeymapTakesKeysWithoutTheSandFlyKey() {
    for (keymap in Keymap.entries) {
      val model = NewKeyComboModel(context, keymap)
      assertTrue(keymap.name, model.isEligibleKeyCombo(KeyCombo(0, 0, KeyEvent.KEYCODE_F2, false)))
    }
  }

  @Test
  fun arrowKeyNavigationIsOnByDefaultWhereKeysWorkAsOnAKeyboardPhone() {
    use(Keymap.NVDA)
    assertFalse(ArrowKeyNav.isOn(context))
    set(KeymapSetting.KEYS, context.getString(Keymap.NVDA.valueRes), KeysWithoutSandFlyKey.KEYBOARD_PHONE.value)
    assertTrue(ArrowKeyNav.isOn(context))
    ArrowKeyNav.setOn(context, false)
    assertFalse(ArrowKeyNav.isOn(context))
  }

  @Test
  fun textFieldsWaitForActivationAndTabFollowTheKeymapInUse() {
    use(Keymap.NVDA)
    assertFalse(KeyComboManagerHelper.textFieldsWaitForActivation(context))
    assertTrue(KeyComboManagerHelper.tabStartsEditing(context))
    set(KeymapSetting.TEXT_FIELDS, KeymapBehaviors.ALL, TextFieldEditing.ON_TAB_OR_ACTIVATION.value)
    assertTrue(KeyComboManagerHelper.textFieldsWaitForActivation(context))
    assertTrue(KeyComboManagerHelper.tabStartsEditing(context))
    set(KeymapSetting.TEXT_FIELDS, KeymapBehaviors.ALL, TextFieldEditing.ON_ACTIVATION.value)
    assertFalse(KeyComboManagerHelper.tabStartsEditing(context))
    // On reaching still waits while arrow key navigation is on, whose arrow keys a field would take.
    set(KeymapSetting.TEXT_FIELDS, KeymapBehaviors.ALL, TextFieldEditing.ON_REACHING.value)
    ArrowKeyNav.setOn(context, true)
    assertTrue(KeyComboManagerHelper.textFieldsWaitForActivation(context))
  }

  @Test
  fun nativeTabHonorsCustomizedShortcuts() {
    val next = SandFlyPhysicalKeyboardShortcut.NAVIGATE_NEXT_FOCUSABLE
    val previous = SandFlyPhysicalKeyboardShortcut.NAVIGATE_PREVIOUS_FOCUSABLE
    val tab = KeyCombo(0, KeyEvent.KEYCODE_TAB, false)
    val shiftTab = KeyCombo(KeyEvent.META_SHIFT_ON, KeyEvent.KEYCODE_TAB, false)
    assertTrue(KeyComboManager.matchesNativeTab(next, tab))
    assertTrue(KeyComboManager.matchesNativeTab(previous, shiftTab))
    assertFalse(KeyComboManager.matchesNativeTab(next, shiftTab))
    assertFalse(KeyComboManager.matchesNativeTab(previous, tab))
    assertFalse(KeyComboManager.matchesNativeTab(next, KeyCombo(0, KeyEvent.KEYCODE_TAB, true)))
    assertFalse(
      KeyComboManager.matchesNativeTab(next, KeyCombo(0, KeyEvent.KEYCODE_N, KeyEvent.KEYCODE_TAB, false))
    )
  }

  @Test
  fun copyClearAndFileValues() {
    val from = context.getString(Keymap.NVDA.valueRes)
    set(KeymapSetting.TEXT_FIELDS, from, TextFieldEditing.ON_ACTIVATION.value)
    set(KeymapSetting.PRESSES, from, KeymapBehaviors.ON)
    KeymapBehaviors.copy(context, from, "custom_keymap_9")
    assertEquals(
      mapOf("text_fields" to "on_activation", "presses" to "on"),
      KeymapBehaviors.ownValues(context, "custom_keymap_9"),
    )
    KeymapBehaviors.clear(context, "custom_keymap_9")
    assertTrue(KeymapBehaviors.ownValues(context, "custom_keymap_9").isEmpty())
    // Values that aren't values of their setting aren't kept.
    KeymapBehaviors.setOwnValues(
      context,
      "custom_keymap_9",
      mapOf("text_fields" to "sometimes", "keys" to "desktop", "other" to "x"),
    )
    assertEquals(mapOf("keys" to "desktop"), KeymapBehaviors.ownValues(context, "custom_keymap_9"))
    assertNull(KeymapBehaviors.sharedValue(SharedPreferencesUtils.getSharedPreferences(context), KeymapSetting.KEYS))
  }

  @Test
  fun deletingACustomKeymapForgetsItsSettings() {
    val custom = CustomKeymaps.create(context, "Mine", usesSequences = false, SandFlyKey.META, emptyMap())
    set(KeymapSetting.KEYS, custom.scope, KeysWithoutSandFlyKey.DESKTOP.value)
    CustomKeymaps.delete(context, custom)
    assertTrue(KeymapBehaviors.ownValues(context, custom.scope).isEmpty())
  }

  @Test
  fun sequencePrefixCommandsAreTheShortcutsThatSequencesTake() {
    val model = NewKeyComboModel(context, Keymap.NVDA)
    // NVDA key + R is Recognize text on screen.
    assertTrue(
      context.getString(R.string.keycombo_shortcut_recognize_screen_text) in
        KeymapBehaviorPreferences.sequencePrefixCommands(model)
    )
    val behavior = model.behavior
    assertTrue(KeymapBehaviorPreferences.turnsSequencesOn(behavior, KeymapBehaviors.ON))
    assertFalse(KeymapBehaviorPreferences.turnsSequencesOn(behavior, KeymapBehaviors.DEFAULT))
    assertFalse(KeymapBehaviorPreferences.turnsSequencesOn(behavior, KeymapBehaviors.OFF))
  }
}
