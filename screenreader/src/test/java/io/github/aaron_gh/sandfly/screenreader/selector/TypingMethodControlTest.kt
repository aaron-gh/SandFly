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

package io.github.aaron_gh.sandfly.screenreader.selector

import androidx.core.content.edit
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.directtouch.FakeSharedPreferences
import io.github.aaron_gh.sandfly.screenreader.preference.base.TypingMethodPrefFragment.TypingMethodPref
import io.github.aaron_gh.sandfly.utils.ValueSteps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TypingMethodControlTest {
  private val context = RuntimeEnvironment.getApplication()
  private val prefs = FakeSharedPreferences()
  private val listedKey = context.getString(R.string.pref_typing_methods_listed_key)

  private fun list(vararg methods: TypingMethodPref) {
    prefs.edit { putStringSet(listedKey, methods.map { it.method.toString() }.toMutableSet()) }
  }

  private fun use(method: TypingMethodPref) = TypingMethodControl.use(context, prefs, method)

  private fun name(method: TypingMethodPref) = context.getString(method.titleId)

  @Test
  fun listed_isEveryMethodUntilSet() {
    assertEquals(TypingMethodPref.entries.toList(), TypingMethodControl.listed(context, prefs))
  }

  @Test
  fun listed_keepsTheOrderOfTypingMethod() {
    list(TypingMethodPref.METHOD_TAP_TO_TYPE, TypingMethodPref.METHOD_DOUBLE_TAP)
    assertEquals(
      listOf(TypingMethodPref.METHOD_DOUBLE_TAP, TypingMethodPref.METHOD_TAP_TO_TYPE),
      TypingMethodControl.listed(context, prefs),
    )
  }

  @Test
  @Config(sdk = [29])
  fun supported_leavesOutMethodsTheDeviceDoesNotHave() {
    val supported = TypingMethodControl.supported(context.resources)
    assertFalse(TypingMethodPref.METHOD_TAP_TO_TYPE in supported)
    assertFalse(TypingMethodPref.METHOD_KEYBOARD_WITHOUT_GESTURES in supported)
    assertFalse(TypingMethodPref.METHOD_KEYBOARD_DIRECT_TOUCH in supported)
    assertTrue(TypingMethodPref.METHOD_DOUBLE_TAP in supported)
  }

  @Test
  fun current_isTheDefaultUntilSet() {
    assertEquals(TypingMethodPref.METHOD_LIFT_TO_TYPE_MOST, TypingMethodControl.current(context, prefs))
  }

  @Test
  fun step_goesAroundTheEnds() {
    val two = listOf(TypingMethodPref.METHOD_DOUBLE_TAP, TypingMethodPref.METHOD_TAP_TO_TYPE)
    assertEquals(
      TypingMethodPref.METHOD_DOUBLE_TAP,
      TypingMethodControl.step(two, TypingMethodPref.METHOD_TAP_TO_TYPE, forward = true),
    )
    assertEquals(
      TypingMethodPref.METHOD_TAP_TO_TYPE,
      TypingMethodControl.step(two, TypingMethodPref.METHOD_DOUBLE_TAP, forward = false),
    )
  }

  @Test
  fun step_withWrappingOff_staysAtTheEnds() {
    val two = listOf(TypingMethodPref.METHOD_DOUBLE_TAP, TypingMethodPref.METHOD_TAP_TO_TYPE)
    var method: TypingMethodPref? = null
    assertTrue(
      ValueSteps.run(false) {
        method = TypingMethodControl.step(two, TypingMethodPref.METHOD_TAP_TO_TYPE, true)
      }
    )
    assertEquals(TypingMethodPref.METHOD_TAP_TO_TYPE, method)
  }

  @Test
  fun step_fromAMethodNotListed_goesToTheFirstOrLast() {
    val two = listOf(TypingMethodPref.METHOD_DOUBLE_TAP, TypingMethodPref.METHOD_TAP_TO_TYPE)
    assertEquals(
      TypingMethodPref.METHOD_DOUBLE_TAP,
      TypingMethodControl.step(two, TypingMethodPref.METHOD_LIFT_TO_TYPE_ALL, forward = true),
    )
    assertEquals(
      TypingMethodPref.METHOD_TAP_TO_TYPE,
      TypingMethodControl.step(two, TypingMethodPref.METHOD_LIFT_TO_TYPE_ALL, forward = false),
    )
  }

  @Test
  fun step_withFewerThanTwo_isNull() {
    assertNull(TypingMethodControl.step(emptyList(), null, forward = true))
    assertNull(
      TypingMethodControl.step(
        listOf(TypingMethodPref.METHOD_DOUBLE_TAP),
        TypingMethodPref.METHOD_DOUBLE_TAP,
        forward = true,
      )
    )
  }

  @Test
  fun change_usesTheNextListedMethodAndSaysItsName() {
    list(
      TypingMethodPref.METHOD_DOUBLE_TAP,
      TypingMethodPref.METHOD_LIFT_TO_TYPE_ALL,
      TypingMethodPref.METHOD_TAP_TO_TYPE,
    )
    use(TypingMethodPref.METHOD_LIFT_TO_TYPE_ALL)
    assertEquals(
      name(TypingMethodPref.METHOD_TAP_TO_TYPE),
      TypingMethodControl.change(context, prefs, next = true),
    )
    assertEquals(TypingMethodPref.METHOD_TAP_TO_TYPE, TypingMethodControl.current(context, prefs))
    assertEquals(
      name(TypingMethodPref.METHOD_TAP_TO_TYPE),
      TypingMethodControl.currentName(context, prefs),
    )
    assertEquals(
      name(TypingMethodPref.METHOD_LIFT_TO_TYPE_ALL),
      TypingMethodControl.change(context, prefs, next = false),
    )
    assertEquals(
      TypingMethodPref.METHOD_LIFT_TO_TYPE_ALL,
      TypingMethodControl.current(context, prefs),
    )
  }

  @Test
  fun change_withOneMethod_changesNothing() {
    list(TypingMethodPref.METHOD_DOUBLE_TAP)
    use(TypingMethodPref.METHOD_LIFT_TO_TYPE_ALL)
    assertEquals(
      context.getString(R.string.typing_methods_listed_one),
      TypingMethodControl.change(context, prefs, next = true),
    )
    assertEquals(
      TypingMethodPref.METHOD_LIFT_TO_TYPE_ALL,
      TypingMethodControl.current(context, prefs),
    )
  }

  @Test
  fun change_withNoMethod_changesNothing() {
    list()
    assertEquals(
      context.getString(R.string.typing_methods_listed_none),
      TypingMethodControl.change(context, prefs, next = true),
    )
  }

  @Test
  fun menuItems_markTheMethodInUse() {
    use(TypingMethodPref.METHOD_TAP_TO_TYPE)
    val methods = listOf(TypingMethodPref.METHOD_DOUBLE_TAP, TypingMethodPref.METHOD_TAP_TO_TYPE)
    assertEquals(
      listOf(
        name(TypingMethodPref.METHOD_DOUBLE_TAP),
        context.getString(
          R.string.typing_method_menu_item_in_use,
          name(TypingMethodPref.METHOD_TAP_TO_TYPE),
        ),
      ),
      TypingMethodControl.menuItems(context, prefs, methods),
    )
  }
}
