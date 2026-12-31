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

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Resources
import androidx.core.content.edit
import io.github.aaron_gh.sandfly.screenreader.R
import io.github.aaron_gh.sandfly.screenreader.preference.base.TypingMethodPrefFragment.TypingMethodPref
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils
import io.github.aaron_gh.sandfly.utils.ValueSteps

/**
 * The typing methods of Typing > Typing methods to switch between, for the Typing method menu
 * command and the Typing method reading control, which set Typing > Typing method.
 */
object TypingMethodControl {

  /** The typing methods this device has, in the order of Typing > Typing method. */
  @JvmStatic
  fun supported(res: Resources): List<TypingMethodPref> =
    TypingMethodPref.entries.filter {
      when (it) {
        TypingMethodPref.METHOD_TAP_TO_TYPE,
        TypingMethodPref.METHOD_KEYBOARD_WITHOUT_GESTURES -> res.getBoolean(R.bool.supports_tap_to_type)
        TypingMethodPref.METHOD_KEYBOARD_DIRECT_TOUCH ->
          res.getBoolean(R.bool.supports_keyboard_direct_touch)
        else -> true
      }
    }

  /**
   * The supported typing methods that Typing > Typing methods to switch between includes, in the
   * order of Typing > Typing method. All of them until the setting is changed.
   */
  @JvmStatic
  fun listed(context: Context, prefs: SharedPreferences): List<TypingMethodPref> {
    val chosen =
      prefs.getStringSet(context.getString(R.string.pref_typing_methods_listed_key), null)
        ?: return supported(context.resources)
    return supported(context.resources).filter { it.method.toString() in chosen }
  }

  /** The typing method in use, one of the methods of [TypingMethodPref], or null if unknown. */
  @JvmStatic
  fun current(context: Context, prefs: SharedPreferences): TypingMethodPref? {
    val method =
      SharedPreferencesUtils.getIntFromStringPref(
        prefs,
        context.resources,
        R.string.pref_typing_confirmation_key,
        R.string.pref_typing_confirmation_default,
      )
    return TypingMethodPref.entries.firstOrNull { it.method == method }
  }

  /** The name of the typing method in use. */
  @JvmStatic
  fun currentName(context: Context, prefs: SharedPreferences): String? =
    current(context, prefs)?.let { context.getString(it.titleId) }

  /** Makes [method] the typing method in use. */
  @JvmStatic
  fun use(context: Context, prefs: SharedPreferences, method: TypingMethodPref) {
    prefs.edit {
      putString(context.getString(R.string.pref_typing_confirmation_key), method.method.toString())
    }
  }

  /**
   * The method after, or before, [current] in [methods], as [ValueSteps] goes, or null with fewer
   * than two methods. From a method not among them, the first method, or the last going back.
   */
  @JvmStatic
  fun step(
    methods: List<TypingMethodPref>,
    current: TypingMethodPref?,
    forward: Boolean,
  ): TypingMethodPref? {
    if (methods.size < 2) return null
    val index = methods.indexOf(current)
    if (index < 0) return if (forward) methods.first() else methods.last()
    return methods[ValueSteps.step(index, methods.size, forward)]
  }

  /**
   * Uses the next or previous listed method and returns its name to speak. With fewer than two
   * methods listed, changes nothing and returns what to say instead.
   */
  @JvmStatic
  fun change(context: Context, prefs: SharedPreferences, next: Boolean): String {
    val methods = listed(context, prefs)
    val method =
      step(methods, current(context, prefs), next)
        ?: return context.getString(
          if (methods.isEmpty()) R.string.typing_methods_listed_none
          else R.string.typing_methods_listed_one
        )
    if (method != current(context, prefs)) {
      use(context, prefs, method)
    }
    return context.getString(method.titleId)
  }

  /** The items of the Typing method menu for [methods], the one in use marked. */
  @JvmStatic
  fun menuItems(
    context: Context,
    prefs: SharedPreferences,
    methods: List<TypingMethodPref>,
  ): List<String> {
    val current = current(context, prefs)
    return methods.map {
      val name = context.getString(it.titleId)
      if (it == current) context.getString(R.string.typing_method_menu_item_in_use, name) else name
    }
  }
}
