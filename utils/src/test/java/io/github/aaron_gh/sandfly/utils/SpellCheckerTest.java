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

package io.github.aaron_gh.sandfly.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.SuggestionSpan;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;
import android.view.textservice.SentenceSuggestionsInfo;
import android.view.textservice.SpellCheckerSession;
import android.view.textservice.SpellCheckerSession.SpellCheckerSessionListener;
import android.view.textservice.SuggestionsInfo;
import android.view.textservice.TextInfo;
import android.view.textservice.TextServicesManager;
import com.google.common.collect.ImmutableList;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowSystemClock;

/** Spell checker results for the text of an edit field. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class SpellCheckerTest {

  private static SuggestionsInfo typo() {
    return new SuggestionsInfo(
        SuggestionsInfo.RESULT_ATTR_LOOKS_LIKE_TYPO, new String[] {"word"});
  }

  private static SuggestionSpan[] spans(CharSequence text) {
    Spanned spanned = (Spanned) text;
    return spanned.getSpans(0, spanned.length(), SuggestionSpan.class);
  }

  @Test
  public void resultsPastTheEndOfTheTextAreSkipped() {
    Context context = RuntimeEnvironment.getApplication();
    String text = "one wrd and a shorter end";
    SentenceSuggestionsInfo info =
        new SentenceSuggestionsInfo(
            new SuggestionsInfo[] {typo(), typo()}, new int[] {4, 25}, new int[] {3, 5});

    CharSequence result =
        SpellChecker.wrapSuggestionSpansForAllMisspelledWords(
            context, text, ImmutableList.of(info));

    SuggestionSpan[] spans = spans(result);
    assertEquals(1, spans.length);
    assertEquals(4, ((Spanned) result).getSpanStart(spans[0]));
    assertEquals(7, ((Spanned) result).getSpanEnd(spans[0]));
  }

  @After
  public void tearDown() {
    SpellChecker.resetSessionUnavailable();
    SpellChecker.shutdown();
    FakeTextServices.listeners.clear();
    FakeTextServices.locales.clear();
    FakeTextServices.noLanguageSessions = false;
    SpellChecker.setLocalChecker(null);
  }

  /** A local checker that doesn't answer, with {@code language} chosen. */
  private static SpellChecker.LocalChecker choosing(Locale language) {
    return new SpellChecker.LocalChecker() {
      @Override
      public List<SpellChecker.Misspelling> check(CharSequence text) {
        return null;
      }

      @Override
      public Locale language() {
        return language;
      }
    };
  }

  /** Report #1123: checks were in the keyboard's language whatever language was chosen. */
  @Test
  @Config(shadows = {FakeTextServices.class, FakeSession.class})
  public void checksAreInTheChosenLanguage() {
    Context context = RuntimeEnvironment.getApplication();
    SpellChecker.setLocalChecker(choosing(Locale.UK));

    SpellChecker.checkInBackground(context, "a wrd", () -> {});

    assertEquals(ImmutableList.of(Locale.UK), FakeTextServices.locales);
  }

  @Test
  @Config(shadows = {FakeTextServices.class, FakeSession.class})
  public void withoutAChosenLanguage_checksAreInTheSpellCheckerSettingsLanguage() {
    Context context = RuntimeEnvironment.getApplication();

    SpellChecker.checkInBackground(context, "a wrd", () -> {});

    // Robolectric has no keyboard subtype, so the spell checker settings' language is asked for.
    assertEquals(1, FakeTextServices.locales.size());
    assertNull(FakeTextServices.locales.get(0));
  }

  @Test
  @Config(shadows = {FakeTextServices.class, FakeSession.class})
  public void aChosenLanguageTheSpellCheckerLacks_isNotReplacedByTheSettingsLanguage() {
    Context context = RuntimeEnvironment.getApplication();
    FakeTextServices.noLanguageSessions = true;
    SpellChecker.setLocalChecker(choosing(Locale.UK));

    SpellChecker.checkInBackground(context, "a wrd", () -> {});

    assertEquals(ImmutableList.of(Locale.UK), FakeTextServices.locales);
    assertFalse(SpellChecker.isChecking("a wrd"));
  }

  /** The app's misspelled words, in the language of its spell checker, where one is chosen. */
  @Test
  public void appMisspellingsAreLeftOutWhereALanguageIsChosen() {
    Context context = RuntimeEnvironment.getApplication();
    SpannableString text = new SpannableString("un cuvant wrd");
    text.setSpan(
        new SuggestionSpan(context, new String[] {"cuvânt"}, SuggestionSpan.FLAG_MISSPELLED),
        3,
        9,
        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    text.setSpan(
        new SuggestionSpan(context, new String[] {"word"}, SuggestionSpan.FLAG_AUTO_CORRECTION),
        10,
        13,
        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    SentenceSuggestionsInfo info =
        new SentenceSuggestionsInfo(new SuggestionsInfo[] {typo()}, new int[] {10}, new int[] {3});

    Spanned chosen =
        (Spanned)
            SpellChecker.wrapSuggestionSpansForAllMisspelledWords(
                context, text, ImmutableList.of(info), /* appMarksLeftOut= */ true);
    SuggestionSpan[] chosenSpans = spans(chosen);
    assertEquals(1, chosenSpans.length);
    assertEquals(10, chosen.getSpanStart(chosenSpans[0]));

    Spanned notChosen =
        (Spanned)
            SpellChecker.wrapSuggestionSpansForAllMisspelledWords(
                context, text, ImmutableList.of(info));
    assertEquals(2, spans(notChosen).length);
  }

  @Test
  public void localChecks_leaveOutAppMisspellingsWhereALanguageIsChosen() {
    Context context = RuntimeEnvironment.getApplication();
    SpannableString text = new SpannableString("un cuvant");
    text.setSpan(
        new SuggestionSpan(context, new String[] {"cuvânt"}, SuggestionSpan.FLAG_MISSPELLED),
        3,
        9,
        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    SpellChecker.setLocalChecker(
        new SpellChecker.LocalChecker() {
          @Override
          public List<SpellChecker.Misspelling> check(CharSequence checked) {
            return ImmutableList.of();
          }

          @Override
          public Locale language() {
            return Locale.UK;
          }
        });

    assertEquals(0, spans(SpellChecker.getTextWithSuggestionSpans(context, text)).length);

    SpellChecker.setLocalChecker(checked -> ImmutableList.of());
    assertEquals(1, spans(SpellChecker.getTextWithSuggestionSpans(context, text)).length);
  }

  /**
   * Report R1252: with the braille keyboard's table in English and the system in Romanian, the
   * downloaded dictionary checked in the Word list language, not the table's.
   */
  @Test
  public void localChecks_areInTheKeyboardsLanguage() {
    Context context = RuntimeEnvironment.getApplication();
    InputMethodManager imm = context.getSystemService(InputMethodManager.class);
    SpannableString text = new SpannableString("un cuvant");
    text.setSpan(
        new SuggestionSpan(context, new String[] {"cuvânt"}, SuggestionSpan.FLAG_MISSPELLED),
        3,
        9,
        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    List<Locale> asked = new ArrayList<>();
    SpellChecker.setLocalChecker(
        new SpellChecker.LocalChecker() {
          @Override
          public List<SpellChecker.Misspelling> check(CharSequence checked) {
            throw new AssertionError("Checked without the keyboard's language");
          }

          @Override
          public List<SpellChecker.Misspelling> check(
              CharSequence checked, Locale keyboardLanguage) {
            asked.add(keyboardLanguage);
            return ImmutableList.of();
          }
        });

    // Robolectric's system language is English: the app's marks are in it, not the keyboard's.
    shadowOf(imm).setCurrentInputMethodSubtype(subtype("ro"));
    assertEquals(0, spans(SpellChecker.getTextWithSuggestionSpans(context, text)).length);
    shadowOf(imm).setCurrentInputMethodSubtype(subtype("en-US"));
    assertEquals(1, spans(SpellChecker.getTextWithSuggestionSpans(context, text)).length);

    assertEquals(
        ImmutableList.of(Locale.forLanguageTag("ro"), Locale.forLanguageTag("en-US")), asked);
  }

  /** A chosen language is passed as the language, not the keyboard's. */
  @Test
  public void localChecks_withAChosenLanguage_getNoKeyboardLanguage() {
    Context context = RuntimeEnvironment.getApplication();
    InputMethodManager imm = context.getSystemService(InputMethodManager.class);
    shadowOf(imm).setCurrentInputMethodSubtype(subtype("ro"));
    List<Locale> asked = new ArrayList<>();
    SpellChecker.setLocalChecker(
        new SpellChecker.LocalChecker() {
          @Override
          public List<SpellChecker.Misspelling> check(CharSequence checked) {
            return null;
          }

          @Override
          public List<SpellChecker.Misspelling> check(
              CharSequence checked, Locale keyboardLanguage) {
            asked.add(keyboardLanguage);
            return ImmutableList.of();
          }

          @Override
          public Locale language() {
            return Locale.UK;
          }
        });

    SpellChecker.getTextWithSuggestionSpans(context, "a wrd");

    assertEquals(1, asked.size());
    assertNull(asked.get(0));
  }

  private static InputMethodSubtype subtype(String tag) {
    return new InputMethodSubtype.InputMethodSubtypeBuilder()
        .setLanguageTag(tag)
        .setSubtypeLocale(tag.replace('-', '_'))
        .build();
  }

  /** A spell checker service that answers when {@link #answer} is called. */
  @Implements(TextServicesManager.class)
  public static class FakeTextServices {
    static final List<SpellCheckerSessionListener> listeners = new ArrayList<>();
    /** The language of each session asked for, null for the spell checker settings'. */
    static final List<Locale> locales = new ArrayList<>();
    /** Whether a session in a given language can't be created, as without such a subtype. */
    static boolean noLanguageSessions;

    @Implementation
    protected SpellCheckerSession newSpellCheckerSession(
        Bundle bundle,
        Locale locale,
        SpellCheckerSessionListener listener,
        boolean referToSpellCheckerLanguageSettings) {
      locales.add(referToSpellCheckerLanguageSettings ? null : locale);
      if (noLanguageSessions && !referToSpellCheckerLanguageSettings) {
        return null;
      }
      listeners.add(listener);
      return Shadow.newInstanceOf(SpellCheckerSession.class);
    }

    /** Answers the latest session: the word at {@code start} is a typo. */
    static void answer(int start, int length) {
      listeners
          .get(listeners.size() - 1)
          .onGetSentenceSuggestions(
              new SentenceSuggestionsInfo[] {
                new SentenceSuggestionsInfo(
                    new SuggestionsInfo[] {typo()}, new int[] {start}, new int[] {length})
              });
    }
  }

  /** A session of {@link FakeTextServices}. */
  @Implements(SpellCheckerSession.class)
  public static class FakeSession {
    @Implementation
    protected void getSentenceSuggestions(TextInfo[] textInfos, int suggestionsLimit) {}

    @Implementation
    protected void close() {}
  }

  @Test
  @Config(shadows = {FakeTextServices.class, FakeSession.class})
  public void textIsReturnedWithoutWaitingUntilItIsChecked() {
    Context context = RuntimeEnvironment.getApplication();

    assertEquals("a wrd", SpellChecker.getTextWithSuggestionSpansWithoutWaiting(context, "a wrd"));
    assertTrue(SpellChecker.isChecking("a wrd"));
    assertEquals("a wrd", SpellChecker.getTextWithSuggestionSpansWithoutWaiting(context, "a wrd"));
    FakeTextServices.answer(2, 3);

    assertFalse(SpellChecker.isChecking("a wrd"));
    assertEquals(
        1, spans(SpellChecker.getTextWithSuggestionSpansWithoutWaiting(context, "a wrd")).length);
    assertEquals(1, FakeTextServices.listeners.size());
  }

  @Test
  @Config(shadows = {FakeTextServices.class, FakeSession.class})
  public void aCheckOfTextBeingCheckedContinuesIt() {
    Context context = RuntimeEnvironment.getApplication();
    List<String> checked = new ArrayList<>();

    SpellChecker.getTextWithSuggestionSpansWithoutWaiting(context, "a wrd");
    SpellChecker.checkInBackground(context, "a wrd", () -> checked.add("cursor"));
    SpellChecker.getTextWithSuggestionSpansWithoutWaiting(context, "a wrd");
    FakeTextServices.answer(2, 3);

    assertEquals(ImmutableList.of("cursor"), checked);
    assertEquals(1, FakeTextServices.listeners.size());
  }

  @Test
  @Config(shadows = {FakeTextServices.class, FakeSession.class})
  public void aTimeoutDoesNotStopTheNextCheck() {
    Context context = RuntimeEnvironment.getApplication();
    List<String> checked = new ArrayList<>();

    SpellChecker.getTextWithSuggestionSpansWithoutWaiting(context, "a wrd");
    ShadowLooper.idleMainLooper(3, TimeUnit.SECONDS);
    assertFalse(SpellChecker.isChecking("a wrd"));

    SpellChecker.checkInBackground(context, "a wrd", () -> checked.add("cursor"));
    FakeTextServices.answer(2, 3);
    assertEquals(ImmutableList.of("cursor"), checked);
  }

  @Test
  public void resultsAreKeptByLanguageForTheLastTexts() {
    for (int i = 0; i <= SpellChecker.MAX_CACHED_TEXTS; i++) {
      SpellChecker.updateCachedResult("text " + i, Locale.UK);
    }

    assertNull(SpellChecker.getCachedResult("text 0", Locale.UK));
    assertNotNull(SpellChecker.getCachedResult("text 1", Locale.UK));
    assertNull(SpellChecker.getCachedResult("text 1", Locale.FRANCE));
    // Read last, so not the next to go.
    SpellChecker.updateCachedResult("another text", Locale.UK);
    assertNotNull(SpellChecker.getCachedResult("text 1", Locale.UK));
    assertNull(SpellChecker.getCachedResult("text 2", Locale.UK));
  }

  @Test
  public void aLongTextReplacesTheOtherResults() {
    String longText = "a".repeat(SpellChecker.MAX_CACHED_CHARACTERS);
    SpellChecker.updateCachedResult("short", null);
    SpellChecker.updateCachedResult(longText, null);
    assertNull(SpellChecker.getCachedResult("short", null));
    assertNotNull(SpellChecker.getCachedResult(longText, null));

    SpellChecker.updateCachedResult("short", null);
    assertNull(SpellChecker.getCachedResult(longText, null));
    assertNotNull(SpellChecker.getCachedResult("short", null));
  }

  @Test
  public void shutdownForgetsTheResults() {
    SpellChecker.updateCachedResult("text", null);
    SpellChecker.shutdown();
    assertNull(SpellChecker.getCachedResult("text", null));
  }

  @Test
  public void localChecker_answersInPlaceOfAndroid() {
    Context context = RuntimeEnvironment.getApplication();
    SpellChecker.setLocalChecker(
        text ->
            ImmutableList.of(
                new SpellChecker.Misspelling(4, 11, new String[] {"receive", "relieve"})));
    try {
      CharSequence result = SpellChecker.getTextWithSuggestionSpans(context, "who recieve it");
      SuggestionSpan[] spans =
          ((Spanned) result).getSpans(0, result.length(), SuggestionSpan.class);
      assertEquals(1, spans.length);
      assertEquals(4, ((Spanned) result).getSpanStart(spans[0]));
      assertEquals("receive", spans[0].getSuggestions()[0]);
      assertTrue((spans[0].getFlags() & SuggestionSpan.FLAG_MISSPELLED) != 0);
    } finally {
      SpellChecker.setLocalChecker(null);
    }
  }

  @Test
  public void localChecker_findsCorrectionsOnlyWhenRead() {
    Context context = RuntimeEnvironment.getApplication();
    List<String> found = new ArrayList<>();
    SpellChecker.Misspelling first =
        new SpellChecker.Misspelling(
            0,
            3,
            () -> {
              found.add("wrd");
              return new String[] {"word"};
            });
    SpellChecker.Misspelling second =
        new SpellChecker.Misspelling(
            4,
            7,
            () -> {
              throw new IllegalStateException("closed");
            });
    SpellChecker.setLocalChecker(text -> ImmutableList.of(first, second));
    try {
      Spanned result = (Spanned) SpellChecker.getTextWithSuggestionSpans(context, "wrd tpo");
      SuggestionSpan[] spans = result.getSpans(0, result.length(), SuggestionSpan.class);
      assertEquals(2, spans.length);
      assertTrue(found.isEmpty());

      SuggestionSpan atStart = result.getSpanStart(spans[0]) == 0 ? spans[0] : spans[1];
      SuggestionSpan atEnd = atStart == spans[0] ? spans[1] : spans[0];
      assertEquals("word", atStart.getSuggestions()[0]);
      assertEquals("word", atStart.getSuggestions()[0]);
      assertEquals(1, found.size());
      // Another check of the text with the same misspellings shares what was found.
      Spanned again = (Spanned) SpellChecker.getTextWithSuggestionSpans(context, "wrd tpo");
      for (SuggestionSpan span : again.getSpans(0, 3, SuggestionSpan.class)) {
        assertEquals("word", span.getSuggestions()[0]);
      }
      assertEquals(1, found.size());
      assertEquals(0, atEnd.getSuggestions().length);
    } finally {
      SpellChecker.setLocalChecker(null);
    }
  }


  @Test
  public void noNewSessionIsTriedForAWhileAfterOneFails() {
    Context context = RuntimeEnvironment.getApplication();
    SpellChecker.resetSessionUnavailable();
    SpellChecker first = new SpellChecker(context, "wrd", new SpellChecker.SpellCheckingListener());

    // Robolectric has no spell checker service, so the session can't be created.
    assertFalse(first.perform());
    assertTrue(SpellChecker.isSessionUnavailable());
    assertEquals("wrd", SpellChecker.getTextWithSuggestionSpans(context, "wrd").toString());

    ShadowSystemClock.advanceBy(Duration.ofMillis(SpellChecker.NO_SESSION_RETRY_DELAY_MS));
    assertFalse(SpellChecker.isSessionUnavailable());
  }

  @Test
  public void checksAreInTheLanguageOfTheKeyboardSubtype() {
    InputMethodSubtype tagged =
        new InputMethodSubtype.InputMethodSubtypeBuilder()
            .setLanguageTag("en-GB")
            .setSubtypeLocale("en_GB")
            .build();
    InputMethodSubtype localeOnly =
        new InputMethodSubtype.InputMethodSubtypeBuilder().setSubtypeLocale("ro_RO").build();
    InputMethodSubtype noLanguage = new InputMethodSubtype.InputMethodSubtypeBuilder().build();

    assertEquals(Locale.UK, SpellChecker.localeOf(tagged));
    assertEquals(Locale.forLanguageTag("ro-RO"), SpellChecker.localeOf(localeOnly));
    assertNull(SpellChecker.localeOf(noLanguage));
    assertNull(SpellChecker.localeOf(null));
  }

  @Test
  public void appMarksAreLeftOutOfChecksInAnotherLanguageThanTheSystems() {
    Locale romanian = Locale.forLanguageTag("ro-RO");
    // The braille keyboard's table in English with the system in Romanian.
    assertTrue(SpellChecker.leavesOutAppMarks(Locale.US, /* languageChosen= */ false, romanian));
    assertTrue(SpellChecker.leavesOutAppMarks(Locale.US, /* languageChosen= */ true, Locale.US));
    assertFalse(
        SpellChecker.leavesOutAppMarks(
            Locale.forLanguageTag("ro"), /* languageChosen= */ false, romanian));
    assertFalse(SpellChecker.leavesOutAppMarks(Locale.UK, /* languageChosen= */ false, Locale.US));
    assertFalse(SpellChecker.leavesOutAppMarks(null, /* languageChosen= */ false, romanian));
    assertFalse(SpellChecker.leavesOutAppMarks(Locale.US, /* languageChosen= */ false, null));
  }

  private static int type(int attributes) {
    return SpellChecker.getSuggestionType(new SuggestionsInfo(attributes, new String[] {"word"}));
  }

  /** Report #761: pasted text was said to have more misspelled words than it had. */
  @Test
  public void onlyWordsOutsideTheDictionaryThatLookWrongAreCounted() {
    assertEquals(SuggestionSpan.FLAG_MISSPELLED, type(SuggestionsInfo.RESULT_ATTR_LOOKS_LIKE_TYPO));
    assertEquals(
        SuggestionSpan.FLAG_MISSPELLED,
        type(
            SuggestionsInfo.RESULT_ATTR_LOOKS_LIKE_TYPO
                | SuggestionsInfo.RESULT_ATTR_HAS_RECOMMENDED_SUGGESTIONS));
    assertEquals(
        SuggestionSpan.FLAG_GRAMMAR_ERROR,
        type(SuggestionsInfo.RESULT_ATTR_LOOKS_LIKE_GRAMMAR_ERROR));

    assertEquals(0, type(SuggestionsInfo.RESULT_ATTR_HAS_RECOMMENDED_SUGGESTIONS));
    assertEquals(
        0,
        type(
            SuggestionsInfo.RESULT_ATTR_IN_THE_DICTIONARY
                | SuggestionsInfo.RESULT_ATTR_HAS_RECOMMENDED_SUGGESTIONS));
    assertEquals(
        0,
        type(
            SuggestionsInfo.RESULT_ATTR_IN_THE_DICTIONARY
                | SuggestionsInfo.RESULT_ATTR_LOOKS_LIKE_TYPO));
    assertEquals(0, type(SuggestionsInfo.RESULT_ATTR_IN_THE_DICTIONARY));
    assertEquals(0, type(0));
  }

  @Test
  public void wordsInTheDictionaryGetNoSpan() {
    Context context = RuntimeEnvironment.getApplication();
    String text = "one two wrd";
    SuggestionsInfo inDictionary =
        new SuggestionsInfo(
            SuggestionsInfo.RESULT_ATTR_IN_THE_DICTIONARY
                | SuggestionsInfo.RESULT_ATTR_HAS_RECOMMENDED_SUGGESTIONS,
            new String[] {"once"});
    SentenceSuggestionsInfo info =
        new SentenceSuggestionsInfo(
            new SuggestionsInfo[] {inDictionary, inDictionary, typo()},
            new int[] {0, 4, 8},
            new int[] {3, 3, 3});

    CharSequence result =
        SpellChecker.wrapSuggestionSpansForAllMisspelledWords(
            context, text, ImmutableList.of(info));

    SuggestionSpan[] spans = spans(result);
    assertEquals(1, spans.length);
    assertEquals(8, ((Spanned) result).getSpanStart(spans[0]));
  }
}
