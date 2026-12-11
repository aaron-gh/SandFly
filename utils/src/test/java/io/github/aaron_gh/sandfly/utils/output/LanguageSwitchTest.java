/*
 * Copyright 2026 Backtalk contributors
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

package io.github.aaron_gh.sandfly.utils.output;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import io.github.aaron_gh.sandfly.utils.output.LanguageSwitch.Run;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.junit.Test;

public class LanguageSwitchTest {
  private static final Locale GERMAN = Locale.GERMANY;

  @Test
  public void bothOnFollowsTheText() {
    assertEquals(GERMAN, LanguageSwitch.localeToSpeak(GERMAN, null, Locale.UK, true, true));
    assertEquals(Locale.US, LanguageSwitch.localeToSpeak(Locale.US, null, Locale.UK, true, true));
  }

  @Test
  public void unmarkedTextStaysUnmarked() {
    assertNull(LanguageSwitch.localeToSpeak(null, null, Locale.UK, false, false));
  }

  @Test
  public void dialectsOffKeepsTheVoiceButSwitchesLanguage() {
    assertNull(LanguageSwitch.localeToSpeak(Locale.US, null, Locale.UK, true, false));
    assertEquals(GERMAN, LanguageSwitch.localeToSpeak(GERMAN, null, Locale.UK, true, false));
  }

  @Test
  public void languagesOffKeepsTheVoiceButSwitchesDialect() {
    assertNull(LanguageSwitch.localeToSpeak(GERMAN, null, Locale.UK, false, true));
    assertEquals(Locale.US, LanguageSwitch.localeToSpeak(Locale.US, null, Locale.UK, false, true));
  }

  @Test
  public void bothOffKeepsTheVoice() {
    assertNull(LanguageSwitch.localeToSpeak(GERMAN, null, Locale.UK, false, false));
    assertNull(LanguageSwitch.localeToSpeak(Locale.US, null, Locale.UK, false, false));
  }

  @Test
  public void languageWithoutCountryIsTheSameLanguage() {
    assertNull(LanguageSwitch.localeToSpeak(Locale.ENGLISH, null, Locale.UK, true, false));
  }

  @Test
  public void chosenLanguageIsAlwaysSpokenAndTakesOverFromTheVoice() {
    Locale us = Locale.US;
    assertEquals(us, LanguageSwitch.localeToSpeak(us, us, us, false, false));
    // Australian English is a dialect of the chosen US English, so stays in US English.
    Locale australian = Locale.forLanguageTag("en-AU");
    assertEquals(us, LanguageSwitch.localeToSpeak(australian, us, us, true, false));
    assertEquals(us, LanguageSwitch.localeToSpeak(GERMAN, us, us, false, true));
  }

  @Test
  public void textIsSpokenInTheLanguageSwitchedToOnlyWithAVoiceForIt() {
    Locale italian = Locale.ITALY;
    LanguageSwitch.VoiceCheck italianOnly = language -> language.getLanguage().equals("it");
    assertEquals(
        italian, LanguageSwitch.spokenLanguage(italian, Locale.UK, Locale.UK, false, italianOnly));
    // Without a voice for German, the engine says German text in its own language.
    assertEquals(
        Locale.UK, LanguageSwitch.spokenLanguage(GERMAN, Locale.UK, Locale.UK, false, italianOnly));
    assertEquals(
        Locale.UK, LanguageSwitch.spokenLanguage(GERMAN, Locale.US, Locale.UK, false, italianOnly));
    // A language with a voice profile of its own is said by that profile.
    assertEquals(
        GERMAN, LanguageSwitch.spokenLanguage(GERMAN, Locale.UK, Locale.UK, true, italianOnly));
    // The engine's own language needs no other voice.
    assertEquals(
        Locale.UK,
        LanguageSwitch.spokenLanguage(Locale.UK, Locale.UK, Locale.UK, false, language -> false));
    // Before an engine is connected, speech is taken to switch.
    assertEquals(GERMAN, LanguageSwitch.spokenLanguage(GERMAN, Locale.UK, Locale.UK, false, null));
  }

  @Test
  public void unmarkedTextIsSpokenInTheChosenLanguageOrTheVoices() {
    LanguageSwitch.VoiceCheck none = language -> false;
    assertEquals(Locale.US, LanguageSwitch.spokenLanguage(null, Locale.US, Locale.UK, false, none));
    assertEquals(Locale.UK, LanguageSwitch.spokenLanguage(null, Locale.UK, Locale.UK, false, none));
  }

  @Test
  public void markInTheVoicesOwnLanguageIsNotNeeded() {
    // Unmarked text is spoken in the voice's language, so a mark for it would only split the text.
    assertNull(LanguageSwitch.unlessVoiceLanguage(Locale.US, Locale.US));
    assertNull(
        LanguageSwitch.unlessVoiceLanguage(Locale.forLanguageTag("en-US-u-mu-celsius"), Locale.US));
    assertNull(LanguageSwitch.unlessVoiceLanguage(null, Locale.US));
  }

  @Test
  public void markInAnotherDialectOrLanguageIsKept() {
    // These still switch the voice, or not, by the switches.
    assertEquals(Locale.UK, LanguageSwitch.unlessVoiceLanguage(Locale.UK, Locale.US));
    assertEquals(Locale.ENGLISH, LanguageSwitch.unlessVoiceLanguage(Locale.ENGLISH, Locale.US));
    assertEquals(GERMAN, LanguageSwitch.unlessVoiceLanguage(GERMAN, Locale.US));
  }

  @Test
  public void runsSpokenInTheVoicesOwnLanguageLeaveNoMarks() {
    // British text, unmarked text and US text, with dialects off: all are spoken in the voice's
    // own language, so no marks are left to split the text at.
    List<Run> runs =
        Arrays.asList(new Run(0, 5, null), new Run(5, 12, null), new Run(12, 19, null));
    assertEquals(List.of(), LanguageSwitch.spokenRuns(runs));
  }

  @Test
  public void neighbouringRunsInOneLanguageJoin() {
    Locale us = Locale.US;
    List<Run> runs =
        Arrays.asList(
            new Run(0, 4, us), new Run(4, 9, us), new Run(9, 15, null), new Run(15, 20, GERMAN));
    assertEquals(
        List.of(new Run(0, 9, us), new Run(15, 20, GERMAN)), LanguageSwitch.spokenRuns(runs));
  }
}
