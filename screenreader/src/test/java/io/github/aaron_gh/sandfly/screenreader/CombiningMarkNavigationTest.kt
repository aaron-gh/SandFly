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
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.screenreader

import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.ProcessorPhoneticLetters
import io.github.aaron_gh.sandfly.utils.Performance
import io.github.aaron_gh.sandfly.utils.input.CursorGranularity
import io.github.aaron_gh.sandfly.utils.output.CopySelection
import java.util.Locale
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
 * Words the framework's own rule cannot reach, in text the framework moves through. A move is made
 * here only where the app's own move goes over different text, so a walk over a text is SandFly's
 * moves and the app's, one after the other.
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

  /** Text an app moves through itself, as the text of a page in a news app is. */
  private fun webText(nodeText: String) =
    AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain()).apply {
      className = "android.widget.TextView"
      packageName = "example.app"
      text = nodeText
      isVisibleToUser = true
      isEnabled = true
      addAction(AccessibilityNodeInfoCompat.ACTION_NEXT_HTML_ELEMENT)
      movementGranularities = AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD
    }

  /**
   * A page that takes the cursor it is given, but shows it only in a node read after the move, as a
   * view's selection is read through a refreshed node and not through the one the move was asked
   * on.
   */
  private class PageReadAfterTheMove(info: AccessibilityNodeInfo) :
    AccessibilityNodeInfoCompat(info) {
    private var taken = -1 to -1
    private var shown = -1 to -1

    fun takes(start: Int, end: Int) {
      taken = start to end
    }

    override fun getTextSelectionStart(): Int = shown.first

    override fun getTextSelectionEnd(): Int = shown.second

    override fun refresh(): Boolean {
      shown = taken
      return true
    }
  }

  /** [webText] of a page that shows the cursor it took only in a node read after the move. */
  private fun pageReadAfterTheMove(nodeText: String) =
    PageReadAfterTheMove(AccessibilityNodeInfo.obtain()).apply {
      className = "android.widget.TextView"
      packageName = "example.app"
      text = nodeText
      isVisibleToUser = true
      isEnabled = true
      addAction(AccessibilityNodeInfoCompat.ACTION_NEXT_HTML_ELEMENT)
      movementGranularities = AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD
    }

  /** A traversal whose moves the page takes, one after the other, as a page in a browser does. */
  private fun readingTraversal(node: PageReadAfterTheMove): GranularityTraversal {
    // The character move says a phonetic letter for the character it went over, so it needs one.
    val traversal =
      GranularityTraversal(SilentPhoneticLetters(), CopySelection(), /* context= */ null)
    traversal.setPipelineFeedbackReturner { feedback ->
      for (part in feedback.failovers()) {
        val action = part.nodeAction() ?: continue
        if (action.actionId() != AccessibilityNodeInfoCompat.ACTION_SET_SELECTION) {
          continue
        }
        val args = action.args()!!
        node.takes(
          args.getInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_START_INT),
          args.getInt(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SELECTION_END_INT),
        )
      }
      true
    }
    return traversal
  }

  /** The app's own move, the one the framework makes where SandFly leaves the move to it. */
  private fun appMove(text: String, forward: Boolean, cursor: Int): IntArray? =
    FrameworkTextSegments.move(
      text,
      AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD,
      forward,
      cursor,
      Locale.getDefault(),
    )

  @Test
  fun aWordTheAppCannotReachIsMovedOverHere() {
    // The framework's move stops at a word that ends in a vowel sign, so the word after it is
    // reached here.
    val text = "ഞാൻ ഇവിടെ ഉണ്ട്"
    assertNull(traversal().wordInFrameworkText(text, 0, true))
    assertNotNull(traversal().wordInFrameworkText(text, 3, true))
  }

  @Test
  fun aMalayalamWordIsMovedOverBackwards() {
    val node = editText("ഞാൻ ഇവിടെ ഉണ്ട്")
    assertNotNull(traversal().traverseWordInFrameworkText(node, false, false, null))
  }

  @Test
  fun wordsThatEndInALetterOrDigitAreLeftToTheFramework() {
    assertNull(traversal().traverseWordInFrameworkText(editText("one two"), false, false, null))
    assertNull(traversal().traverseWordInFrameworkText(editText("one two"), true, false, null))
  }

  @Test
  fun everyWordOfThreeSentencesIsMovedOverOnceGoingForward() {
    assertEquals(threeSentencesWords, wordsForward(threeSentences))
  }

  @Test
  fun everyWordOfThreeSentencesIsMovedOverOnceInAnEditBox() {
    val traversal = traversal()
    val node = editText(threeSentences, selection = 0)
    assertEquals(threeSentencesWords, wordsInAnEditBox(traversal, node, threeSentences, false))
  }

  @Test
  fun everyWordOfThreeSentencesIsMovedOverOnceInAnEditBoxWhileSelecting() {
    // Copying mode: the selection is extended over each word rather than a cursor moved, and it
    // must extend over every word of the sentence the same way.
    val traversal = traversal()
    val node = editText(threeSentences, selection = 0)
    assertEquals(threeSentencesWords, wordsInAnEditBox(traversal, node, threeSentences, true))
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
  fun goingBackFromACollapsedCursorSelectsOneMoreWordAtEachStep() {
    val text = "ഞാൻ അവിടെ പോയിരുന്നു ഇത്"
    val node = editText(text, selection = text.length)
    val selections = mutableListOf<Pair<Int, Int>>()
    val traversal = copyingTraversal(node, selections)
    repeat(3) {
      assertNotNull(traversal.traverseWordInFrameworkText(node, false, true, null))
    }
    // Each step back keeps the end of the selection and takes in the word before it, instead of
    // starting again from the same end and collapsing the selection.
    assertEquals(
      listOf("ഇത്", "പോയിരുന്നു ഇത്", "അവിടെ പോയിരുന്നു ഇത്"),
      selections.map { (start, end) -> text.substring(start, end) },
    )
    assertTrue(selections.all { (_, end) -> end == text.length })
  }

  @Test
  fun goingBackOverEveryWordKeepsTheStartOfTheSelection() {
    val text = "അവിടെ പോയിരുന്നു ഇത്"
    val node = editText(text, selection = text.length)
    val selections = mutableListOf<Pair<Int, Int>>()
    val traversal = copyingTraversal(node, selections)
    // Every word of the text ends in a mark, so every step back is one SandFly makes, and the
    // selection keeps the end it began at.
    repeat(3) {
      assertNotNull(traversal.traverseWordInFrameworkText(node, false, true, null))
    }
    assertEquals(0 to text.length, selections.last())
    // There is nothing before the start of the text, so the move is left at the edge.
    assertNull(traversal.traverseWordInFrameworkText(node, false, true, null))
  }

  @Test
  fun goingBackOneWordShrinksTheSelectionByOneWord() {
    val text = "ഞാൻ അവിടെ പോയിരുന്നു ഇത്"
    val node = editText(text, selection = 0)
    val selections = mutableListOf<Pair<Int, Int>>()
    val traversal = copyingTraversal(node, selections)
    var cursor = 0
    repeat(2) {
      node.setTextSelection(0, cursor)
      val range =
        traversal.traverseWordInFrameworkText(node, true, true, null)
          ?: appMove(text, true, cursor)!!
      cursor = range[1]
    }
    val beforeTheLast = cursor
    node.setTextSelection(0, cursor)
    val back = traversal.traverseWordInFrameworkText(node, false, true, null)!!
    // One step back drops only the word that was added last, and the selection keeps its start.
    assertTrue(back[0] < beforeTheLast)
    assertEquals(0 to back[0], selections.last())
  }

  @Test
  fun everyMoveBackwardWalksTheSameSentence() {
    val sentence = "ഞാൻ അവിടെ പോയിരുന്നു"
    val words = mutableListOf<String>()
    var cursor = sentence.length
    while (true) {
      val range =
        traversal().wordInFrameworkText(sentence, cursor, false)
          ?: appMove(sentence, false, cursor) ?: break
      words.add(0, sentence.substring(range[0], range[1]))
      cursor = range[0]
    }
    assertEquals(listOf("ഞാൻ", "അവിടെ", "പോയിരുന്നു"), words)
  }

  @Test
  fun copyingModeMakesEveryWordMoveOverASentenceTheAppCannotWalk() {
    // The words end in vowel signs, and the app's own move cannot cross them. In copying mode every
    // move must be SandFly's: a move left to the app leaves the selection at the first word, which
    // is what a build with the range comparison deciding copying mode did on a phone.
    val text = "അവിടെ പോയിരുന്നു ഇത്"
    val node = editText(text, selection = 0)
    val selections = mutableListOf<Pair<Int, Int>>()
    val traversal = copyingTraversal(node, selections)
    val words = mutableListOf<String>()
    var cursor = 0
    while (cursor < text.length) {
      node.setTextSelection(0, cursor)
      val range = traversal.traverseWordInFrameworkText(node, true, true, null) ?: break
      words += text.substring(range[0], range[1])
      cursor = range[1]
    }
    assertEquals(listOf("അവിടെ", "പോയിരുന്നു", "ഇത്"), words)
    // Every move was SandFly's, and each one grew the selection by a word.
    assertEquals(3, selections.size)
  }

  @Test
  fun aWordMoveOverStaticTextTheAppCannotWalkIsMadeHere() {
    // The app moves through this text itself, and its own rule stops at the first word that ends in
    // a vowel sign, so the text would never be read past it.
    val node = webText("ഞാൻ അവിടെ പോയിരുന്നു")
    assertFalse(GranularityTraversal.shouldHandleGranularityTraversalInSandFly(node))
    assertTrue(traversal().handlesWordTheAppCannotMove(node, CursorGranularity.WORD))
    // Another granularity, and text whose words the app reaches, are left to the app.
    assertFalse(traversal().handlesWordTheAppCannotMove(node, CursorGranularity.LINE))
    assertFalse(traversal().handlesWordTheAppCannotMove(webText("one two"), CursorGranularity.WORD))
  }

  @Test
  fun aWordMoveOverStaticTextMovesOverTheFirstWordAndThenTheSecond() {
    // A text the app moves through gives no text to read out, and SandFly's own traversal walks the
    // node's own text from there: the first word, and then the next one, not the first again.
    val text = "ഞാൻ അവിടെ പോയിരുന്നു"
    val node = webText(text)
    val traversal = traversal()
    assertTrue(
      traversal.traverseAtGranularity(
        node, AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD, /* forward= */ true, null)
    )
    // The cursor is at the end of the word the move went over: ഞാൻ, then അവിടെ.
    assertEquals("ഞാൻ".length, traversal.getCursorPosition(node))
    assertTrue(
      traversal.traverseAtGranularity(
        node, AccessibilityNodeInfoCompat.MOVEMENT_GRANULARITY_WORD, /* forward= */ true, null)
    )
    assertEquals("ഞാൻ അവിടെ".length, traversal.getCursorPosition(node))
  }

  @Test
  fun aTextWithAWordTheAppCannotReachIsWalkedHereInCopyingMode() {
    assertTrue(GranularityTraversal.hasWordTheAppCannotReach("ഞാൻ അവിടെ"))
    // A text whose words the app reaches has none of these words, so copying mode is the app's.
    assertFalse(GranularityTraversal.hasWordTheAppCannotReach("one two"))
    assertFalse(GranularityTraversal.hasWordTheAppCannotReach("one \u2764\uFE0F two"))
  }

  @Test
  fun onlyTheWordTheAppCannotReachIsMovedOverHere() {
    // The app reaches "one" and not the word that ends in a combining acute.
    val text = "cafe\u0301 one"
    assertNotNull(traversal().wordInFrameworkText(text, 0, true))
    assertNull(traversal().wordInFrameworkText(text, 5, true))
  }

  @Test
  fun textWithAnEmojiIsMovedOverOnlyWhereTheFrameworkGoesElsewhere() {
    // VS16 is a mark, and text with one is not moved over here for that reason alone: the framework
    // reaches the words, and its own emoji handling covers the emoji.
    assertNull(traversal().wordInFrameworkText("one \u2764\uFE0F two", 0, true))
  }

  @Test
  fun textOfADictionaryScriptIsLeftToTheFramework() {
    // Japanese is broken into words by a dictionary, and the framework is the one that does it.
    assertNull(traversal().wordInFrameworkText("\u304B\u3099\u304F", 0, true))
  }

  @Test
  fun aCharacterInsideALetterIsMovedOverHere() {
    val traversal = traversal()
    // സു is one cluster to the app, and the letter and its vowel sign are characters of their own.
    assertNotNull(traversal.characterInFrameworkText("സുഖം", 0, true))
    assertNotNull(traversal.characterInFrameworkText("കു", 2, false))
  }

  @Test
  fun aCharacterTheAppMovesOverWholeIsLeftToIt() {
    val traversal = traversal()
    assertNull(traversal.characterInFrameworkText("ab", 0, true))
    // A Latin letter and its accent are one character to the app, and stay one here.
    assertNull(traversal.characterInFrameworkText("e\u0301", 0, true))
  }

  @Test
  fun aCharacterMoveOverATextWithAMarkIsMadeHereEvenWhereTheFrameworkAgrees() {
    // At the first letter the app's own move and SandFly's go over the same one character, so the
    // framework's rule alone would leave the move to the app. The text still has a mark the app
    // cannot reach, and a field that moves over a whole cluster or more at a time would go past
    // it, so the move is made here.
    val text = "ക കു"
    assertNull(traversal().characterInFrameworkText(text, 0, true))
    assertTrue(GranularityTraversal.hasCharacterTheAppCannotReach(text))
    val node = editText(text, selection = 0)
    val selections = mutableListOf<Pair<Int, Int>>()
    val range =
      copyingTraversal(node, selections).traverseCharacterInFrameworkText(node, true, false, null)
    assertNotNull(range)
    assertEquals(0, range!![0])
    assertEquals(1, range[1])
  }

  @Test
  fun aCharacterMoveOverALatinTextIsLeftToTheApp() {
    assertFalse(GranularityTraversal.hasCharacterTheAppCannotReach("one two"))
    val node = editText("one two", selection = 0)
    assertNull(
      copyingTraversal(node, mutableListOf())
        .traverseCharacterInFrameworkText(node, true, false, null)
    )
  }

  @Test
  fun aCharacterMoveOverWebTextWithAMarkIsMadeHere() {
    val node = webText("ക കു")
    assertNotNull(
      copyingTraversal(node, mutableListOf())
        .traverseCharacterInFrameworkText(node, true, false, null)
    )
  }

  @Test
  fun aCursorThePageTookIsReadInTheNodeTheNextMoveAsks() {
    // The page takes every cursor it is given, and shows it only in a node read after the move. The
    // node the next move asks is the one read before it, so its cursor has to be read again there:
    // read as it was before the move, a cursor that was taken looks refused, and the page's text is
    // left to it from then on.
    val text = "ക കു"
    val node = pageReadAfterTheMove(text)
    val traversal = readingTraversal(node)
    assertNotNull(traversal.traverseCharacterInFrameworkText(node, true, false, null))
    assertNotNull(traversal.traverseCharacterInFrameworkText(node, true, false, null))
  }

  @Test
  fun webTextWhoseCursorWasNotTakenIsLeftToTheWebView() {
    val node = webText("ക കു")
    val traversal = copyingTraversal(node, mutableListOf())
    assertNotNull(traversal.traverseCharacterInFrameworkText(node, true, false, null))
    // The web view put its cursor somewhere else than it was asked to, so its text is its own.
    node.setTextSelection(2, 2)
    assertNull(traversal.traverseCharacterInFrameworkText(node, true, false, null))
  }

  @Test
  fun theSelectionKeepsGrowingAcrossAWordBoundary() {
    val text = "ഞാൻ അവിടെ"
    val node = editText(text, selection = 0)
    val selections = mutableListOf<Pair<Int, Int>>()
    val traversal = copyingTraversal(node, selections)
    var cursor = 0
    while (cursor < text.length) {
      node.setTextSelection(0, cursor)
      // Copying mode moves every character of this text itself: an app that clears the selection at
      // a space, or ignores the selection it is given, would stop the walk there.
      val range = traversal.traverseCharacterInFrameworkText(node, true, true, null) ?: break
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
  fun goingBackOneCharacterShrinksTheSelectionByOneCharacter() {
    // A word that ends in a vowel sign, so every character move here is SandFly's.
    val text = "അവിടെ"
    val node = editText(text, selection = 0)
    val selections = mutableListOf<Pair<Int, Int>>()
    val traversal = copyingTraversal(node, selections)
    var cursor = 0
    repeat(2) {
      node.setTextSelection(0, cursor)
      cursor = traversal.traverseCharacterInFrameworkText(node, true, true, null)!![1]
    }
    val beforeTheLast = cursor
    node.setTextSelection(0, cursor)
    val back = traversal.traverseCharacterInFrameworkText(node, false, true, null)!!
    // One step back drops only the character that was added last, and keeps the start.
    assertTrue(back[0] < beforeTheLast)
    assertEquals(0 to back[0], selections.last())
  }

  /** Walks [text] forward word by word, as a swipe does, and returns what each move went over. */
  private fun wordsForward(text: String): List<String> {
    val words = mutableListOf<String>()
    var cursor = 0
    while (cursor < text.length) {
      val range = traversal().wordInFrameworkText(text, cursor, true) ?: appMove(text, true, cursor)
      if (range == null) {
        break
      }
      words += text.substring(range[0], range[1])
      cursor = range[1]
    }
    return words
  }

  /** Walks [text] forward in an edit box, SandFly's move where it makes it and the app's otherwise. */
  private fun wordsInAnEditBox(
    traversal: GranularityTraversal,
    node: AccessibilityNodeInfoCompat,
    text: String,
    selectionMode: Boolean,
  ): List<String> {
    val words = mutableListOf<String>()
    var cursor = 0
    while (cursor < text.length) {
      node.setTextSelection(if (selectionMode) 0 else cursor, cursor)
      val sandFly = traversal.traverseWordInFrameworkText(node, true, selectionMode, null)
      // Copying mode makes every word move itself: an app that ignores the selection it is given
      // would leave the second word unreached, so there is no app move to fall back on there.
      val range = if (sandFly != null) sandFly else if (selectionMode) null else appMove(text, true, cursor)
      if (range == null) {
        break
      }
      words += text.substring(range[0], range[1])
      cursor = range[1]
    }
    return words
  }
}
