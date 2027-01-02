/*
 * Copyright 2027 SandFly contributors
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

package io.github.aaron_gh.sandfly.screenreader.translation

import org.junit.Assert.assertEquals
import org.junit.Test

/** Translating right after a message about translating, which is in the speech history. */
class TranslateCommandStatusTest {

  @Test
  fun messageAboutTranslatingIsReplacedByThePhraseBeforeIt() {
    assertEquals(
      "Guten Tag",
      TranslateCommand.textInPlaceOfStatus(
        last = "Translation failed: no connection",
        statusSpoken = "Translation failed: no connection",
        statusSource = "Guten Tag",
      ),
    )
  }

  @Test
  fun otherPhrasesAreTranslated() {
    assertEquals(
      "Guten Tag",
      TranslateCommand.textInPlaceOfStatus(
        last = "Guten Tag",
        statusSpoken = "Translation failed: no connection",
        statusSource = "Hello",
      ),
    )
    assertEquals(
      "Guten Tag",
      TranslateCommand.textInPlaceOfStatus(last = "Guten Tag", statusSpoken = null, statusSource = ""),
    )
  }

  @Test
  fun nothingSpokenStaysNothing() {
    assertEquals(
      "",
      TranslateCommand.textInPlaceOfStatus(last = "", statusSpoken = "", statusSource = "Hello"),
    )
  }
}
