package io.github.aaron_gh.sandfly.screenreader.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SandFlySharedPreferencesUtilsTest {
  @Test
  fun keyComboPreferencesAreRecognised() {
    val code = SandFlySharedPreferencesUtils.getKeyForKeyComboCode("keyboard_phone", "next")
    val modifier =
      SandFlySharedPreferencesUtils.getKeyForTriggerModifierUsed("keyboard_phone", "next", true)
    val oldModifier =
      SandFlySharedPreferencesUtils.getKeyForTriggerModifierUsed("keyboard_phone", "next", false)
    assertTrue(SandFlySharedPreferencesUtils.isKeyComboPreference(code))
    assertTrue(SandFlySharedPreferencesUtils.isKeyComboPreference(modifier))
    assertTrue(SandFlySharedPreferencesUtils.isKeyComboPreference(oldModifier))
  }

  @Test
  fun otherPreferencesAreNot() {
    assertFalse(SandFlySharedPreferencesUtils.isKeyComboPreference("pref_shortcut_down_and_right"))
    assertFalse(SandFlySharedPreferencesUtils.isKeyComboPreference("pref_select_keymap"))
    assertFalse(SandFlySharedPreferencesUtils.isKeyComboPreference(null))
  }
}
