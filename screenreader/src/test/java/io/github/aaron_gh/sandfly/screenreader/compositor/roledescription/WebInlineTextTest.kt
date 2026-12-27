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

package io.github.aaron_gh.sandfly.screenreader.compositor.roledescription

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The texts of a web element's children, such as the words around bold text, read as one line. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WebInlineTextTest {
  private fun join(vararg texts: CharSequence) =
    TreeNodesDescription.joinWebTexts(texts.toList(), emptySet()).toString()

  @Test
  fun boldTextInASentence_isReadWithoutPauses() {
    assertEquals("One has strong text here.", join("", "One has ", "strong text", " here."))
  }

  @Test
  fun inlineTextBeforePunctuation_isJoinedToIt() {
    assertEquals("Read the manual.", join("Read the ", "manual", "."))
  }

  @Test
  fun textsWithoutSpaceBetweenThem_areSeparated() {
    assertEquals("Bullet, List item", join("Bullet", "List item"))
  }

  @Test
  fun textLevelElementsInAWord_areJoinedToIt() {
    val h = StringBuilder("H")
    val two = StringBuilder("2")
    val o = StringBuilder("O")
    val textLevel: Set<CharSequence> =
      java.util.Collections.newSetFromMap(java.util.IdentityHashMap<CharSequence, Boolean>()).apply {
        add(h)
        add(two)
        add(o)
      }
    assertEquals(
      "Water is H2O",
      TreeNodesDescription.joinWebTexts(listOf("Water is ", h, two, o), textLevel).toString(),
    )
  }

  @Test
  fun emptyTexts_areLeftOut() {
    assertEquals("Code value", join("", "Code ", "", "value"))
  }
}
