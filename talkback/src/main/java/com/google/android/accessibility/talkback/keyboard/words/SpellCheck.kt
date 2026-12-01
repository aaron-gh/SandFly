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
package com.google.android.accessibility.talkback.keyboard.words

/** A spelling check for [WordSuggester]: whether words are words of the language. */
fun interface SpellCheck {
  /**
   * Whether [word] is spelled right, or null if that isn't known. [typed] is the word the user
   * typed, for which a check that answers later may wait briefly; other words are only looked up.
   */
  fun isCorrect(word: String, typed: Boolean): Boolean?
}
