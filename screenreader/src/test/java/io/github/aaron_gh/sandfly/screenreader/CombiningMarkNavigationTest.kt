/*
 * Copyright 2026 SandFly contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.screenreader

import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorPhoneticLetters
import io.github.aaron_gh.sandfly.utils.Performance
import io.github.aaron_gh.sandfly.utils.output.CopySelection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Words and characters the framework's own rule cannot reach, in text the framework moves through.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CombiningMarkNavigationTest {
  /** Three sentences with the clusters a Malayalam word is written with: ന്റ, chillus, ക്ക, ത്ത. */
  private val threeSentences =
    "ഞാൻ അവിടെ പോയിരുന്നു. ഇത് മലയാളത്തിന്റെ ടൈപ്പിംഗ് ടെസ്റ്റിംഗിന്റെ ഭാഗമായി ചെയ്യുന്ന ഒരു എഴുത്താണ്. എന്തൊക്കെയുണ്ട് സുഹൃത്തുക്കളെ പുതിയ വിശേഷങ്ങൾ."

  /** Every word of [threeSentences], in order, once each. */
  private val threeSentencesWords =
    listOf(
      "ഞാൻ",
      "അവിടെ",
      "പോയിരുന്നു",
      "ഇത്",
      "മലയാളത്തിന്റെ",
      "ടൈപ്പിംഗ്",
      "ടെസ്റ്റിംഗിന്റെ",
      "ഭാഗമായി",
      "ചെയ്യുന്ന",
      "ഒരു",
      "എഴുത്താണ്",
      "എന്തൊക്കെയുണ്ട്",
      "സുഹൃത്തുക്കളെ",
      "പുതിയ",
      "വിശേഷങ്ങൾ",
    )

  private fun editText(nodeText: String, selection: Int = -1) =
    AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain()).apply {
      className = "android.widget.EditText"
      packageName = "example.app"
      text = nodeText
      isEditable = true
      isFocused = true
      if (selection >= 0) {
        setTextSelection(selection, selection)
      }
    }

  private fun traversal() = GranularityTraversal(null, CopySelection(), null)

  @Test
  fun aMalayalamWordIsMovedOverBackwards() {
    val node = editText("ഞാൻ ഇവിടെ ഉണ്ട്")
    assertNotNull(traversal().traverseWordInFrameworkText(node, false, false, null))
  }

  @Test
  fun aMalayalamWordIsMovedOverForwards() {
    val node = editText("ഞാൻ ഇവിടെ ഉണ്ട്")
    assertNotNull(traversal().traverseWordInFrameworkText(node, true, false, null))
  }

  @Test
  fun wordsThatEndInALetterOrDigitAreLeftToTheFramework() {
    assertNull(traversal().traverseWordInFrameworkText(editText("one two"), false, false, null))
    assertNull(traversal().traverseWordInFrameworkText(editText("one two"), true, false, null))
  }

  @Test
  fun everyWordOfThreeSentencesIsMovedOverOnceGoingForward() {
    val traversal = traversal()
    assertEquals(threeSentencesWords, wordsForward(traversal, threeSentences))
  }

  @Test
  fun everyWordOfThreeSentencesIsMovedOverOnceInAnEditBox() {
    // An edit box is where the words repeated: the app answers every cursor move with a selection
    // event of its own, which must not be spoken on top of the word SandFly spoke.
    val traversal = traversal()
    val node = editText(threeSentences, selection = 0)
    val words = mutableListOf<String>()
    var cursor = 0
    while (true) {
      node.setTextSelection(cursor, cursor)
      val range = traversal.traverseWordInFrameworkText(node, true, false, null) ?: break
      words += threeSentences.substring(range[0], range[1])
      cursor = range[1]
    }
    assertEquals(threeSentencesWords, words)
  }

  @Test
  fun everyWordOfThreeSentencesIsMovedOverOnceInAnEditBoxWhileSelecting() {
    // Copying mode: the selection is extended over each word rather than a cursor moved, and it
    // must extend over every word of the sentence the same way.
    val traversal = traversal()
    val node = editText(threeSentences, selection = 0)
    val words = mutableListOf<String>()
    var cursor = 0
    while (true) {
      node.setTextSelection(0, cursor)
      val range =
        traversal.traverseWordInFrameworkText(
          node,
          true,
          /* selectionMode= */ true,
          null,
        ) ?: break
      words += threeSentences.substring(range[0], range[1])
      cursor = range[1]
    }
    assertEquals(threeSentencesWords, words)
  }

  /** Says no phonetic letters, so a test walks only the selection. */
  private class SilentPhoneticLetters : ProcessorPhoneticLetters(null, null) {
    override fun speakPhoneticLetterForTraversedText(
      isSandFlyPackage: Boolean,
      letter: String,
      eventId: Performance.EventId?,
    ) {}
  }

  /**
   * A traversal in copying mode that records the selection it asks the app for, and applies it to
   * the node as the app does, so a move can be walked on.
   */
  private fun copyingTraversal(
    node: AccessibilityNodeInfoCompat,
    selections: MutableList<Pair<Int, Int>>,
  ): GranularityTraversal {
    val traversal =
      GranularityTraversal(SilentPhoneticLetters(), CopySelection(), /* context= */ null)
    traversal.setPipelineFeedbackReturner { feedback ->
      for (part in feedback.failovers()) {
        val action = part.nodeAction() ?: continue
        if (action.actionId() != AccessibilityNodeInfoCompat.ACTION_SET_SELECTION) {
          continue
        }
        val args = action.args()!!
        val start = args.getInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT)
        val end = args.getInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT)
        selections += start to end
        node.setTextSelection(start, end)
      }
      true
    }
    return traversal
  }

  @Test
  fun theSelectionKeepsGrowingAcrossAWordBoundary() {
    val text = "ഞാൻ അവിടെ"
    val node = editText(text, selection = 0)
    val selections = mutableListOf<Pair<Int, Int>>()
    val traversal = copyingTraversal(node, selections)
    var cursor = 0
    while (true) {
      node.setTextSelection(0, cursor)
      val range =
        traversal.traverseCharacterInFrameworkText(
          node,
          true,
          /* selectionMode= */ true,
          null,
        ) ?: break
      cursor = range[1]
    }
    // The selection keeps its start and its end grows at every stop, across the space between the
    // two words, so it grows rather than being cleared at the word boundary.
    assertTrue(selections.isNotEmpty())
    assertTrue(selections.all { (start, _) -> start == 0 })
    assertTrue(selections.zipWithNext().all { (first, second) -> second.second > first.second })
    assertEquals(text.length, selections.last().second)
  }

  @Test
  fun goingBackOneWordShrinksTheSelectionByOneWord() {
    val text = "ഞാൻ അവിടെ പോയിരുന്നു ഇത് ഒരു"
    val node = editText(text, selection = 0)
    val selections = mutableListOf<Pair<Int, Int>>()
    val traversal = copyingTraversal(node, selections)
    var end = 0
    repeat(3) {
      node.setTextSelection(0, end)
      end = traversal.traverseWordInFrameworkText(node, true, true, null)!![1]
    }
    val beforeTheFourth = end
    node.setTextSelection(0, end)
    val fourth = traversal.traverseWordInFrameworkText(node, true, true, null)!!
    assertTrue(fourth[0] > beforeTheFourth)
    node.setTextSelection(0, fourth[1])
    val back = traversal.traverseWordInFrameworkText(node, false, true, null)!!
    assertEquals(fourth[0], back[0])
    // One step back drops only the word that was added, and the selection keeps its start.
    assertEquals(0 to fourth[0], selections.last())
    assertTrue(selections.last().second < fourth[1])
  }

  @Test
  fun goingBackOneCharacterShrinksTheSelectionByOneCharacter() {
    val text = "ഞാൻ അവിടെ"
    val node = editText(text, selection = 0)
    val selections = mutableListOf<Pair<Int, Int>>()
    val traversal = copyingTraversal(node, selections)
    var end = 0
    repeat(4) {
      node.setTextSelection(0, end)
      end = traversal.traverseCharacterInFrameworkText(node, true, true, null)!![1]
    }
    val beforeTheLast = end
    node.setTextSelection(0, end)
    val last = traversal.traverseCharacterInFrameworkText(node, true, true, null)!!
    node.setTextSelection(0, last[1])
    val back = traversal.traverseCharacterInFrameworkText(node, false, true, null)!!
    assertEquals(beforeTheLast, back[0])
    assertEquals(0 to beforeTheLast, selections.last())
  }

  @Test
  fun everyMoveBackwardWalksTheSameSentence() {
    val traversal = traversal()
    val sentence = "ഞാൻ അവിടെ പോയിരുന്നു"
    val words = mutableListOf<String>()
    var cursor = sentence.length
    while (true) {
      val range = traversal.wordInFrameworkText(sentence, cursor, false) ?: break
      words.add(0, sentence.substring(range[0], range[1]))
      cursor = range[0]
    }
    assertEquals(listOf("ഞാൻ", "അവിടെ", "പോയിരുന്നു"), words)
  }

  @Test
  fun onlyTextWithACombiningMarkIsMovedOverHere() {
    assertTrue(GranularityTraversal.hasWordsEndingInCombiningMark("ഞാൻ അവിടെ"))
    assertFalse(GranularityTraversal.hasWordsEndingInCombiningMark("one two"))
    // An emoji has no combining mark, so the framework's own emoji handling stays in charge.
    assertFalse(GranularityTraversal.hasWordsEndingInCombiningMark("\uD83D\uDE00"))
  }

  @Test
  fun textOfADictionaryScriptIsLeftToTheFramework() {
    // Japanese is broken into words by a dictionary, and the framework is the one that does it.
    assertNull(traversal().wordInFrameworkText("\u304B\u3099\u304F", 0, true))
  }

  @Test
  fun aCharacterInsideALetterIsMovedOver() {
    val traversal = traversal()
    // സു is one cluster to the framework, and the letter is a character of its own here.
    assertNotNull(traversal.characterInsideCluster("സുഖം", 0, true))
    // The vowel sign after a letter is a character of its own too.
    assertNotNull(traversal.characterInsideCluster("കു", 2, false))
  }

  @Test
  fun aCharacterTheFrameworkMovesOverWholeIsLeftToIt() {
    val traversal = traversal()
    assertNull(traversal.characterInsideCluster("ab", 0, true))
    assertNull(traversal.characterInsideCluster("a\uD83D\uDE00b", 1, true))
    assertNull(traversal().traverseCharacterInFrameworkText(editText("ab"), true, false, null))
  }

  /** Walks [text] forward word by word, as a swipe does, and returns what each move went over. */
  private fun wordsForward(traversal: GranularityTraversal, text: String): List<String> {
    val words = mutableListOf<String>()
    var cursor = 0
    while (true) {
      val range = traversal.wordInFrameworkText(text, cursor, true) ?: break
      words += text.substring(range[0], range[1])
      cursor = range[1]
    }
    return words
  }
}
