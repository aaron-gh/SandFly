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

package io.github.aaron_gh.sandfly.screenreader.granularediting

import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CharacterCountTest {
  private val context = RuntimeEnvironment.getApplication()

  @Suppress("DEPRECATION") // obtain(): a node to give text to.
  private fun editBox(
    text: String?,
    password: Boolean = false,
    hint: Boolean = false,
    selection: Pair<Int, Int>? = null,
  ) =
    AccessibilityNodeInfoCompat.obtain().apply {
      className = "android.widget.EditText"
      isEditable = true
      this.text = text
      isPassword = password
      isShowingHintText = hint
      selection?.let { setTextSelection(it.first, it.second) }
    }

  @Suppress("DEPRECATION") // obtain(): a node to give text to.
  private fun item(text: String? = null, description: String? = null) =
    AccessibilityNodeInfoCompat.obtain().apply {
      className = "android.widget.TextView"
      this.text = text
      contentDescription = description
    }

  @Test
  fun charactersCountWhatIsSeen() {
    assertEquals(0, CharacterCount.characters(""))
    assertEquals(5, CharacterCount.characters("ab cd"))
    assertEquals(1, CharacterCount.characters("e\u0301"))
    assertEquals(2, CharacterCount.characters("a\uD83D\uDE00"))
  }

  @Test
  fun wordsLeaveOutSpacesAndPunctuation() {
    assertEquals(0, CharacterCount.words(""))
    assertEquals(0, CharacterCount.words("  ... !"))
    assertEquals(4, CharacterCount.words("Hello, world! It's 42."))
  }

  @Test
  fun saysCharactersAndWords() {
    assertEquals("11 characters, 2 words", CharacterCount.describe(context, editBox("Hello world")))
    assertEquals("1 character, 1 word", CharacterCount.describe(context, editBox("a")))
    assertEquals("0 characters, 0 words", CharacterCount.describe(context, editBox(null)))
  }

  @Test
  fun hintCountsAsNoText() {
    assertEquals(
      "0 characters, 0 words",
      CharacterCount.describe(context, editBox("Message", hint = true)),
    )
  }

  @Test
  fun passwordSaysOnlyCharacters() {
    assertEquals("3 characters", CharacterCount.describe(context, editBox("abc", password = true)))
  }

  @Test
  fun selectionIsSaidAfterTheWords() {
    assertEquals(
      "11 characters, 2 words, 5 selected",
      CharacterCount.describe(context, editBox("Hello world", selection = 0 to 5)),
    )
    assertEquals(
      "11 characters, 2 words, 1 selected",
      CharacterCount.describe(context, editBox("Hello world", selection = 6 to 5)),
    )
  }

  @Test
  fun cursorWithoutSelectionSaysNoSelection() {
    assertEquals(
      "11 characters, 2 words",
      CharacterCount.describe(context, editBox("Hello world", selection = 3 to 3)),
    )
  }

  @Test
  fun selectedCharactersStayInsideTheText() {
    assertEquals(0, CharacterCount.selectedCharacters("abc", -1, -1))
    assertEquals(3, CharacterCount.selectedCharacters("abc", 0, 10))
    assertEquals(2, CharacterCount.selectedCharacters("abc", 3, 1))
    assertEquals(1, CharacterCount.selectedCharacters("a\uD83D\uDE00", 1, 3))
  }

  @Test
  fun focusedItemCountsItsText() {
    assertEquals(
      "11 characters, 2 words",
      CharacterCount.describeItem(context, item("Hello world")),
    )
    assertEquals(
      "4 characters, 1 word",
      CharacterCount.describeItem(context, item(description = "Send")),
    )
    assertEquals("0 characters, 0 words", CharacterCount.describeItem(context, item()))
  }

  @Test
  fun focusedEditBoxCountsAsTheField() {
    assertEquals(
      "3 characters, 1 word, 3 selected",
      CharacterCount.describeItem(context, editBox("abc", selection = 0 to 3)),
    )
  }

  @Test
  fun textsAreCountedTogether() {
    assertEquals(
      "9 characters, 3 words",
      CharacterCount.describe(context, listOf("Ann", "Hi you"), words = true),
    )
    assertEquals(
      "9 characters",
      CharacterCount.describe(context, listOf("abc", "defghi"), words = false),
    )
  }
}
