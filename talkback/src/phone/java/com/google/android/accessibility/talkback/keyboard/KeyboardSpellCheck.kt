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
package com.google.android.accessibility.talkback.keyboard

import com.google.android.accessibility.hunspell.Hunspell
import com.google.android.accessibility.talkback.keyboard.words.SpellCheck
import com.google.android.accessibility.talkback.keyboard.words.WordLanguage
import java.io.Closeable

/**
 * The spelling check of the SandFly keyboard for one language: its Hunspell dictionary
 * ([SpellDictionaries]) once that is open, and Android's spell checker ([SystemSpellCheck]) until
 * then or without one.
 */
internal class KeyboardSpellCheck(val language: WordLanguage) : SpellCheck, Closeable {
  @Volatile private var hunspell: Hunspell? = null
  @Volatile private var system: SystemSpellCheck? = null
  @Volatile var isClosed = false
    private set

  /** Whether an attempt to open the dictionary is under way. Main thread. */
  var attempting = false

  /** When the last attempt to open the dictionary started, on the elapsed realtime clock. */
  var attemptedAt = 0L

  /** Whether the Hunspell dictionary is in use. */
  val hasDictionary: Boolean
    get() = hunspell != null

  /** Whether Android's spell checker is in use. */
  val hasSystem: Boolean
    get() = system != null

  override fun isCorrect(word: String, typed: Boolean): Boolean? {
    hunspell?.let {
      return it.spell(word)
    }
    val system = system ?: return null
    return if (typed) system.check(word, SYSTEM_WAIT_MS) else system.cached(word)
  }

  /** Uses [dictionary] from now on, in place of Android's spell checker. */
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

  /** Uses [check] while there is no dictionary. */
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

  private companion object {
    /**
     * The longest wait for Android's spell checker when a word ends, on the main thread. Gboard
     * answers in a few tens of milliseconds; without an answer, the word list decides.
     */
    const val SYSTEM_WAIT_MS = 120L
  }
}
