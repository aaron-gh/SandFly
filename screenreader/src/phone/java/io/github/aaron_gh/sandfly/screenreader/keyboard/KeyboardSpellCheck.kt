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
import android.os.SystemClock
import io.github.aaron_gh.sandfly.hunspell.Hunspell
import io.github.aaron_gh.sandfly.screenreader.keyboard.words.SpellCheck
import io.github.aaron_gh.sandfly.screenreader.keyboard.words.WordLanguage
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils
import java.io.Closeable

/**
 * The spell checker settings that a [KeyboardSpellCheck] is for: the checker, its language and,
 * for the downloaded dictionary, whether it is downloaded.
 */
internal data class SpellChoice(
  val checker: SpellingSettings.Checker,
  val language: WordLanguage?,
  val downloaded: Boolean,
) {
  companion object {
    /** The choice of [checker] for [language], downloaded if its dictionary is. */
    fun of(context: Context, checker: SpellingSettings.Checker, language: WordLanguage?) =
      SpellChoice(
        checker,
        language,
        checker == SpellingSettings.Checker.DICTIONARY &&
          language != null &&
          SpellDictionaries.isDownloaded(context, language),
      )
  }
}

/**
 * The spell checker of the SandFly keyboard for one [SpellChoice]: the downloaded Hunspell
 * dictionary ([SpellDictionaries]) or Android's spell checker ([SystemSpellCheck]), once open.
 */
internal class KeyboardSpellCheck(val choice: SpellChoice) : SpellCheck, Closeable {
  @Volatile private var hunspell: Hunspell? = null
  @Volatile private var system: SystemSpellCheck? = null
  @Volatile var isClosed = false
    private set

  /** Whether the downloaded dictionary is open. */
  val hasDictionary: Boolean
    get() = hunspell != null

  override fun isCorrect(word: String, typed: Boolean): Boolean? {
    hunspell?.let {
      return it.spell(word)
    }
    val system = system ?: return null
    return if (typed) system.check(word, SYSTEM_WAIT_MS) else system.cached(word)
  }

  /** Uses [dictionary]. */
  @Synchronized
  fun useDictionary(dictionary: Hunspell) {
    if (isClosed) {
      dictionary.close()
      return
    }
    hunspell = dictionary
    system?.close()
    system = null
  }

  /** Uses [check], where there is no dictionary. */
  @Synchronized
  fun useSystem(check: SystemSpellCheck) {
    if (isClosed || hunspell != null) {
      check.close()
      return
    }
    system?.close()
    system = check
  }

  @Synchronized
  override fun close() {
    isClosed = true
    hunspell?.close()
    hunspell = null
    system?.close()
    system = null
  }

  companion object {
    private const val TAG = "SandFlyKeyboardSpelling"

    /** Opens the downloaded dictionary of [language], or returns null. Not on the main thread. */
    fun openDictionary(context: Context, language: WordLanguage): Hunspell? {
      val start = SystemClock.elapsedRealtime()
      val hunspell =
        try {
          Hunspell.open(
            SpellDictionaries.affFile(context, language),
            SpellDictionaries.dicFile(context, language),
          )
        } catch (e: Throwable) {
          // An out of memory leaves auto-correct without a spell checker.
          LogUtils.e(TAG, "Can't open the %s dictionary: %s", language.code, e)
          null
        }
      LogUtils.i(
        TAG,
        "Dictionary %s opened: %b in %d ms",
        language.code,
        hunspell != null,
        SystemClock.elapsedRealtime() - start,
      )
      return hunspell
    }

    /**
     * The longest wait for Android's spell checker when a word ends, on the main thread. Gboard
     * answers in a few tens of milliseconds; without an answer, the word list decides.
     */
    private const val SYSTEM_WAIT_MS = 120L
  }
}
