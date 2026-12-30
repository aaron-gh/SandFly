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
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import java.util.Locale

/**
 * Word suggestions of the SandFly keyboard's word lists, and its abbreviations, for the on-screen
 * braille keyboard. The phone app sets [instance]; without word lists, as on watches, it is null.
 * Main thread.
 */
interface BrailleWordSource {
  /**
   * Starts reading the word list of [locale], the braille typing language, for a field of [info],
   * so that it is there for the first word.
   */
  fun prepare(context: Context, info: EditorInfo, locale: Locale?)

  /**
   * Corrections and longer words for the word before the cursor of [connection] followed by
   * [pending], the print of braille typed and not yet in the field, best first; with [nextWords],
   * where no word is typed, the words most likely to come next. Empty where there are none.
   */
  fun suggestions(
    context: Context,
    connection: InputConnection,
    pending: String,
    info: EditorInfo,
    locale: Locale?,
    nextWords: Boolean,
  ): List<String>

  /**
   * Replaces the word before the cursor of [connection] with [word] and a space, or types them
   * where the next word goes, an edit that SandFly doesn't speak. Returns false where there is
   * neither.
   */
  fun type(connection: InputConnection, word: String): Boolean

  /**
   * Puts the text of the abbreviation that the text before the cursor of [connection] ends with,
   * before [ending], the space or new line just typed, in its place, followed by [ending]. Not in
   * fields of [info] that take no suggestions. Returns the text put in place of the abbreviation, or
   * null where there is none.
   */
  fun expandAbbreviation(
    context: Context,
    connection: InputConnection,
    info: EditorInfo,
    ending: Char,
  ): String?

  /**
   * Puts back the abbreviation last expanded where the cursor of [connection] is still at the end
   * of its expansion. Returns what to say, or null where nothing was put back.
   */
  fun undoAbbreviationExpansion(context: Context, connection: InputConnection): String?

  companion object {
    @JvmStatic @Volatile var instance: BrailleWordSource? = null
  }
}
