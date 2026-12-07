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

import android.icu.util.ULocale
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.view.inputmethod.InputMethodInfo
import android.view.inputmethod.InputMethodManager
import android.view.inputmethod.InputMethodSubtype
import androidx.annotation.RequiresApi
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import io.github.aaron_gh.sandfly.screenreader.keyboard.words.WordLanguage

/**
 * The input method subtypes of the SandFly keyboard, one for each Keyboard language while two or
 * more are chosen, and none otherwise. Android 14 and later choose the physical keyboard layout of
 * each subtype, from its language or as set for it in Android's physical keyboard settings, so
 * switching the subtype with the language switches the layout too.
 */
@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
internal class KeyboardSubtypes(private val service: InputMethodService) {
  private val imm = service.getSystemService(InputMethodManager::class.java)

  /** The SandFly keyboard as Android lists it, or null where it isn't listed. */
  private fun info(): InputMethodInfo? =
    imm?.inputMethodList?.firstOrNull {
      it.packageName == service.packageName && it.serviceName == service.javaClass.name
    }

  /**
   * Gives the keyboard a subtype for each of [languages] with two or more, enabled, or none with
   * fewer. Changes nothing where they are already so. Returns whether it changed them.
   */
  fun update(languages: List<WordLanguage>): Boolean {
    val imm = imm ?: return false
    var changed = false
    try {
      val info = info() ?: return false
      val wanted = if (languages.size >= 2) languages.map(::subtypeOf) else emptyList()
      val present = (0 until info.subtypeCount).map(info::getSubtypeAt)
      if (present.toSet() != wanted.toSet()) {
        imm.setAdditionalInputMethodSubtypes(info.id, wanted.toTypedArray())
        changed = true
        LogUtils.i(
          TAG,
          "Input method subtypes: %s",
          if (wanted.isEmpty()) "none" else languages.joinToString { it.code },
        )
      }
      if (wanted.isEmpty()) return changed
      // Read again: the subtypes just added are in the new list only.
      val listed = if (changed) info() ?: return true else info
      val enabled = imm.getEnabledInputMethodSubtypeList(listed, false).map { it.hashCode() }
      val wantedCodes = wanted.map { it.hashCode() }
      if (enabled.toSet() != wantedCodes.toSet()) {
        imm.setExplicitlyEnabledInputMethodSubtypes(listed.id, wantedCodes.toIntArray())
        changed = true
      }
    } catch (e: RuntimeException) {
      LogUtils.e(TAG, "Can't set the input method subtypes: %s", e)
    }
    return changed
  }

  /** Makes the subtype of [language] the keyboard's, where the keyboard has one. */
  fun select(language: WordLanguage) {
    try {
      val info = info() ?: return
      val subtype = subtypeOf(language)
      if ((0 until info.subtypeCount).none { info.getSubtypeAt(it) == subtype }) return
      service.switchInputMethod(info.id, subtype)
    } catch (e: RuntimeException) {
      LogUtils.e(TAG, "Can't switch the input method subtype to %s: %s", language.code, e)
    }
  }

  companion object {
    private const val TAG = "SandFlyKeyboard"

    /** The extra value of a subtype, followed by the code of its [WordLanguage]. */
    private const val EXTRA_LANGUAGE = "SandFlyLanguage="

    /** The language of the keyboard's [subtype], or null for another subtype or none. */
    fun languageOf(subtype: InputMethodSubtype?): WordLanguage? {
      val extra = subtype?.extraValue ?: return null
      if (!extra.startsWith(EXTRA_LANGUAGE)) return null
      return WordLanguage.fromCode(extra.substring(EXTRA_LANGUAGE.length))
    }

    /** The subtype of [language], the same each time, with an ID that doesn't change. */
    private fun subtypeOf(language: WordLanguage): InputMethodSubtype {
      val tag = language.locale.toLanguageTag()
      return InputMethodSubtype.InputMethodSubtypeBuilder()
        .setSubtypeLocale(language.locale.toString())
        .setLanguageTag(tag)
        .setSubtypeMode("keyboard")
        .setSubtypeExtraValue(EXTRA_LANGUAGE + language.code)
        .setSubtypeId(("SandFlyKeyboard/" + language.code).hashCode())
        .setIsAsciiCapable(language.locale.language !in NON_LATIN)
        .setPhysicalKeyboardHint(ULocale.forLanguageTag(tag), "")
        .build()
    }

    /** Languages whose letters aren't Latin, for the ASCII-capable flag of their subtype. */
    private val NON_LATIN = setOf("ru", "uk", "ar")
  }
}
