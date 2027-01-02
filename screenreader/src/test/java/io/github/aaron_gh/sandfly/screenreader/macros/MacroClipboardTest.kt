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

package io.github.aaron_gh.sandfly.screenreader.macros

import android.content.ClipData
import android.content.Context
import android.os.PersistableBundle
import io.github.aaron_gh.sandfly.utils.ClipboardHistory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** What a macro gets of the clipboard, in {clipboard} and in tests of it. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MacroClipboardTest {
  private val context: Context = RuntimeEnvironment.getApplication()

  private val secret =
    ClipData.newPlainText(null, "secret").apply {
      description.extras =
        PersistableBundle().apply { putBoolean(ClipboardHistory.EXTRA_IS_SENSITIVE, true) }
    }

  private fun textOf(clip: ClipData?, passwords: Boolean) =
    MacroRunner.clipboardText(clip, passwords, context)

  @Test
  fun aCopiedTextIsGivenToEveryMacro() {
    val copied = ClipData.newPlainText(null, "copied")
    assertEquals("copied", textOf(copied, passwords = true))
    assertEquals("copied", textOf(copied, passwords = false))
  }

  @Test
  fun aClipMarkedAsSensitiveIsGivenOnlyToAMacroThatMaySeePasswords() {
    assertEquals("secret", textOf(secret, passwords = true))
    assertThrows(MacroRunner.ClipWithheldException::class.java) {
      textOf(secret, passwords = false)
    }
  }

  @Test
  fun aConditionThatNeedsAWithheldClipIsNeitherMetNorNot() {
    fun isMet(vararg clauses: Macros.Clause, passwords: Boolean = false) =
      MacroRunner.isMet(Macros.Condition(clauses.toList())) { test ->
        test is Macros.ValueIs && textOf(secret, passwords).contains(test.label)
      }
    val hasText = Macros.Clause(Macros.ValueIs("clipboard", "secret"))
    assertNull(isMet(hasText))
    assertNull(isMet(hasText.copy(not = true)))
    assertEquals(true, isMet(hasText, passwords = true))
    assertEquals(false, isMet(hasText.copy(not = true), passwords = true))
    // Another test can decide without the clipboard, before or after it.
    val no = Macros.Clause(Macros.ScreenLocked)
    val yes = no.copy(not = true)
    assertEquals(false, isMet(no, hasText))
    assertEquals(false, isMet(hasText, no))
    assertEquals(true, isMet(yes, hasText.copy(or = true)))
    assertEquals(true, isMet(hasText, yes.copy(or = true)))
    assertNull(isMet(yes, hasText))
    assertNull(isMet(hasText, yes))
    assertNull(isMet(no, hasText.copy(or = true)))
    assertNull(isMet(hasText, no.copy(or = true)))
  }

  @Test
  fun aConditionThatCannotBeCheckedIsNotMet() {
    val condition = Macros.Condition(listOf(Macros.Clause(Macros.ScreenLocked)))
    assertEquals(false, MacroRunner.isMet(condition) { throw IllegalStateException() })
  }

  @Test
  fun aMacroOfTheUsersStartedForAScriptSeesPasswordsOnlyWithThePermission() {
    assertTrue(MacroRunner.maySeePasswords("m1"))
    MacroRunner.startForScript(passwords = false) {
      assertFalse(MacroRunner.maySeePasswords("m1"))
    }
    MacroRunner.startForScript(passwords = true) {
      assertTrue(MacroRunner.maySeePasswords("m1"))
      // A macro of a script follows its own script.
      assertFalse(MacroRunner.maySeePasswords(Macros.EXTERNAL_PREFIX + "missing:commands:c1"))
    }
    // The macros the user runs afterwards see them, also when the start failed.
    assertThrows(IllegalStateException::class.java) {
      MacroRunner.startForScript(passwords = false) { error("not started") }
    }
    assertTrue(MacroRunner.maySeePasswords("m1"))
  }

  @Test
  fun anEmptyClipboardHasNoText() {
    assertEquals("", textOf(null, passwords = true))
    assertEquals("", textOf(null, passwords = false))
  }
}
