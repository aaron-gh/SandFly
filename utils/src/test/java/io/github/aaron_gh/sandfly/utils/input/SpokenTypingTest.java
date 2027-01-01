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

package io.github.aaron_gh.sandfly.utils.input;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Matching the braille keyboard's spoken characters to the text changes the app reports. */
public class SpokenTypingTest {
  private final SpokenTyping spokenTyping = new SpokenTyping();

  @Test
  public void changeOfOneSpokenCharacterIsUsedUp() {
    spokenTyping.record("a", 1000);
    assertTrue(spokenTyping.consume("a", 1010));
    assertFalse(spokenTyping.consume("a", 1020));
  }

  @Test
  public void changeCanCarrySeveralSpokenCharacters() {
    spokenTyping.record("a", 1000);
    spokenTyping.record("b", 1050);
    spokenTyping.record("c", 1100);
    assertTrue(spokenTyping.consume("ab", 1110));
    assertTrue(spokenTyping.consume("c", 1120));
  }

  @Test
  public void textNotSpokenIsNotMatched() {
    spokenTyping.record("a", 1000);
    assertFalse(spokenTyping.consume("b", 1010));
    assertFalse(spokenTyping.consume("ab", 1010));
    assertTrue(spokenTyping.consume("a", 1020));
  }

  @Test
  public void unreportedOlderCharactersAreDroppedWithAMatch() {
    // The field took no "x"; its record must not hold up the later ones.
    spokenTyping.record("x", 1000);
    spokenTyping.record("a", 1050);
    assertTrue(spokenTyping.consume("a", 1060));
    assertFalse(spokenTyping.consume("x", 1070));
  }

  @Test
  public void recordsExpire() {
    spokenTyping.record("a", 1000);
    assertFalse(spokenTyping.consume("a", 1000 + SpokenTyping.MAX_AGE_MS + 1));
  }

  @Test
  public void recordsAreLimited() {
    for (int i = 0; i < SpokenTyping.MAX_RECORDS + 5; i++) {
      spokenTyping.record("z", 1000 + i);
    }
    StringBuilder all = new StringBuilder();
    for (int i = 0; i < SpokenTyping.MAX_RECORDS; i++) {
      all.append('z');
    }
    assertTrue(spokenTyping.consume(all, 1100));
    assertFalse(spokenTyping.consume("z", 1100));
  }

  @Test
  public void emptyTextIsNeitherRecordedNorMatched() {
    spokenTyping.record("", 1000);
    assertFalse(spokenTyping.consume("", 1010));
  }

  /** Na, ma and a halant; then na, ma, sa and the halant, which moved after the sa. */
  private static final String HALF_MA = "\u0928\u092e\u094d";

  private static final String HALF_SA = "\u0928\u092e\u0938\u094d";

  @Test
  public void replacementReportedWholeIsUsedUp() {
    spokenTyping.recordReplacement(HALF_MA, HALF_SA, 1000);
    assertTrue(spokenTyping.consumeReplacement(HALF_MA, HALF_SA, 1010));
    assertFalse(spokenTyping.consumeReplacement(HALF_MA, HALF_SA, 1020));
  }

  @Test
  public void replacementReportedAsTheChangedPartIsMatched() {
    spokenTyping.recordReplacement(HALF_MA, HALF_SA, 1000);
    assertTrue(spokenTyping.consumeReplacement("\u094d", "\u0938\u094d", 1010));
  }

  @Test
  public void otherReplacementsAreNotMatched() {
    spokenTyping.recordReplacement(HALF_MA, HALF_SA, 1000);
    // An app's correction of another word.
    assertFalse(spokenTyping.consumeReplacement("teh", "the", 1010));
    // Not the text the keyboard's translation gave.
    assertFalse(spokenTyping.consumeReplacement("\u094d", "\u0915\u094d", 1010));
    // A plain addition is matched by consume(), not as a replacement.
    assertFalse(spokenTyping.consumeReplacement("", "\u0938", 1010));
    assertTrue(spokenTyping.consumeReplacement(HALF_MA, HALF_SA, 1020));
  }

  @Test
  public void replacementsInARowReportedInOneChangeAreMatched() {
    spokenTyping.recordReplacement("a_", "a)", 1000);
    spokenTyping.recordReplacement("a)", "a]", 1050);
    assertTrue(spokenTyping.consumeReplacement("a_", "a]", 1060));
  }

  @Test
  public void replacementRecordsExpire() {
    spokenTyping.recordReplacement(HALF_MA, HALF_SA, 1000);
    assertFalse(
        spokenTyping.consumeReplacement(HALF_MA, HALF_SA, 1000 + SpokenTyping.MAX_AGE_MS + 1));
  }

  @Test
  public void clearForgetsReplacements() {
    spokenTyping.recordReplacement(HALF_MA, HALF_SA, 1000);
    spokenTyping.clear();
    assertFalse(spokenTyping.consumeReplacement(HALF_MA, HALF_SA, 1010));
  }

  @Test
  public void isReplacementChecksThePlaceOfTheChange() {
    assertTrue(SpokenTyping.isReplacement("abcb", "abxb", "c", "x"));
    assertTrue(SpokenTyping.isReplacement("abab", "abxb", "a", "x"));
    assertFalse(SpokenTyping.isReplacement("abc", "axc", "c", "x"));
    assertFalse(SpokenTyping.isReplacement("abc", "abxy", "c", "x"));
  }
}
