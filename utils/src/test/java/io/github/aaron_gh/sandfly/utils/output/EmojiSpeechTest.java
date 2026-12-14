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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.LocaleSpan;
import android.text.style.StyleSpan;
import android.text.style.TtsSpan;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class EmojiSpeechTest {
  private Context context;
  // Every language has a voice, so marked languages switch. Replaces a check left by another test's
  // speech engine.
  private final LanguageSwitch.VoiceCheck everyVoice = language -> true;

  @Before
  public void setUp() {
    context = RuntimeEnvironment.getApplication();
    LanguageSwitch.setVoiceLanguage(Locale.US);
    LanguageSwitch.setVoiceCheck(everyVoice);
  }

  @After
  public void tearDown() {
    LanguageSwitch.clearVoiceCheck(everyVoice);
    EmojiSpeech.setOwnSpeech(/* voice= */ false, /* multiple= */ 1f);
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_ENGINE);
    EmojiSpeech.setRepeatCount(0);
    EmojiSpeech.setAfterName(EmojiSpeech.AFTER_NAME_NOTHING);
  }

  private String spoken(String mode, CharSequence text) {
    EmojiSpeech.setMode(context, mode);
    return EmojiSpeech.process(context, text).toString();
  }

  @Test
  public void emojiAroundFindsWholeEmojiInALongRun() {
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_NAMES);
    String family = "👨‍👩‍👧‍👦";
    String text = "a" + family.repeat(10) + "b";
    // Inside the eighth family, more than 64 characters from the start of the run.
    int eighth = 1 + 7 * family.length();
    int[] around = EmojiSpeech.emojiAround(context, text, eighth + 3);
    assertEquals(eighth, around[0]);
    assertEquals(eighth + family.length(), around[1]);
  }

  @Test
  public void emojiAroundPairsFlagsFromTheStartOfTheRun() {
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_NAMES);
    String flags = "🇨🇦🇫🇷".repeat(20);
    // Each flag is two regional indicators, each two UTF-16 units.
    int[] around = EmojiSpeech.emojiAround(context, flags, 4 * 33 + 2);
    assertEquals(4 * 33, around[0]);
    assertEquals(4 * 34, around[1]);
  }

  @Test
  public void namesInSeveralLanguagesAtOnce() {
    SpannableStringBuilder text = new SpannableStringBuilder("👍 👍 👍 👍");
    // Each thumbs up is two UTF-16 units, with a space after it.
    text.setSpan(new LocaleSpan(Locale.GERMAN), 3, 5, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    text.setSpan(new LocaleSpan(Locale.FRENCH), 6, 8, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    text.setSpan(
        new LocaleSpan(Locale.forLanguageTag("es")), 9, 11, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    String spoken = spoken(EmojiSpeech.MODE_NAMES, text);
    assertEquals("thumbs up Daumen hoch pouce vers le haut pulgar hacia arriba", spoken);
  }

  @Test
  public void engineGetsTheTextItself() {
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_ENGINE);
    CharSequence text = "Hi 😀";
    assertSame(text, EmojiSpeech.process(context, text));
  }

  @Test
  public void textWithoutEmojiIsUntouched() {
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_NAMES);
    CharSequence text = "Hello © 2026";
    assertSame(text, EmojiSpeech.process(context, text));
  }

  @Test
  public void namesReplaceEmoji() {
    assertEquals("Hi grinning face there", spoken(EmojiSpeech.MODE_NAMES, "Hi 😀 there"));
    assertEquals(
        "ok thumbs up: medium skin tone thanks",
        spoken(EmojiSpeech.MODE_NAMES, "ok👍🏽thanks"));
    assertEquals(
        "family: man, woman, girl grinning face",
        spoken(EmojiSpeech.MODE_NAMES, "👨‍👩‍👧😀"));
  }

  @Test
  public void namesReplaceEmojiWithoutTheSelector() {
    // Telegram's reactions list, which sends ❤ without variation selector 16.
    assertEquals(
        "2 people reacted with red heart",
        spoken(EmojiSpeech.MODE_NAMES, "2 people reacted with ❤"));
    assertEquals("Hello © 2026 ▶", spoken(EmojiSpeech.MODE_NAMES, "Hello © 2026 ▶"));
  }

  @Test
  public void noneLeavesEmojiOut() {
    assertEquals("I love it   so much", spoken(EmojiSpeech.MODE_NONE, "I love it 👍🏽 so much"));
    assertEquals("well done", spoken(EmojiSpeech.MODE_NONE, "well👍🏽done"));
  }

  @Test
  public void noneStillNamesTextThatIsOnlyEmoji() {
    assertEquals("thumbs up: medium skin tone", spoken(EmojiSpeech.MODE_NONE, "👍🏽"));
    assertEquals("grinning face grinning face", spoken(EmojiSpeech.MODE_NONE, " 😀😀").trim());
  }

  @Test
  public void namesFollowTheLanguageOfTheText() {
    SpannableStringBuilder text = new SpannableStringBuilder("Hi 👍 und 👍");
    text.setSpan(new LocaleSpan(Locale.GERMANY), 6, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    assertEquals("Hi thumbs up und Daumen hoch", spoken(EmojiSpeech.MODE_NAMES, text));
  }

  @Test
  public void namesFollowTheLanguageFoundInTheText() {
    // No language is marked: speech finds Russian from the Cyrillic letters.
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_NAMES);
    Spanned result = (Spanned) EmojiSpeech.process(context, "Добрый день 👍");
    assertEquals("Добрый день большой палец вверх", result.toString());
    LocaleSpan[] marks = result.getSpans(0, result.length(), LocaleSpan.class);
    assertEquals(1, marks.length);
    assertEquals("ru", marks[0].getLocale().getLanguage());
    // The name at the end of the text is spoken in Russian too.
    assertEquals(0, result.getSpanStart(marks[0]));
    assertEquals(result.length(), result.getSpanEnd(marks[0]));
  }

  @Test
  public void namesStayInTheVoicesLanguageWithoutAVoiceForTheText() {
    LanguageSwitch.VoiceCheck russianOnly = language -> language.getLanguage().equals("ru");
    LanguageSwitch.setVoiceCheck(russianOnly);
    try {
      assertEquals(
          "Добрый день большой палец вверх",
          spoken(EmojiSpeech.MODE_NAMES, "Добрый день 👍"));
      // No voice for German: the engine says the text in English, so the name is English.
      SpannableStringBuilder text = new SpannableStringBuilder("Hallo 👍");
      text.setSpan(new LocaleSpan(Locale.GERMANY), 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
      assertEquals("Hallo thumbs up", spoken(EmojiSpeech.MODE_NAMES, text));
    } finally {
      LanguageSwitch.clearVoiceCheck(russianOnly);
    }
  }

  @Test
  public void namesAreInTheEmojiVoicesLanguage() {
    // The emoji voice is English: it says the names of emoji in German text too.
    EmojiSpeech.setOwnSpeech(/* voice= */ true, Locale.US, /* multiple= */ 1f);
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_NAMES);
    SpannableStringBuilder text = new SpannableStringBuilder("Hallo 👍");
    text.setSpan(new LocaleSpan(Locale.GERMANY), 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    CharSequence spoken = EmojiSpeech.process(context, text);
    assertEquals("Hallo thumbs up", spoken.toString());
    assertEquals(List.of("thumbs up"), marks(spoken));
  }

  @Test
  public void markOfOnlyTheEmojiCoversItsName() {
    SpannableStringBuilder text = new SpannableStringBuilder("ok 👍");
    LocaleSpan german = new LocaleSpan(Locale.GERMAN);
    text.setSpan(german, 3, 5, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_NAMES);
    Spanned result = (Spanned) EmojiSpeech.process(context, text);
    assertEquals("ok Daumen hoch", result.toString());
    assertEquals(3, result.getSpanStart(german));
    assertEquals(result.length(), result.getSpanEnd(german));
  }

  @Test
  public void otherSpansAreKept() {
    SpannableStringBuilder text = new SpannableStringBuilder("Bold 😀 text");
    StyleSpan bold = new StyleSpan(android.graphics.Typeface.BOLD);
    text.setSpan(bold, 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_NAMES);
    Spanned result = (Spanned) EmojiSpeech.process(context, text);
    assertEquals(0, result.getSpanStart(bold));
    assertEquals(result.length(), result.getSpanEnd(bold));
  }

  @Test
  public void emojiCountedAsSymbolsFollowTheEmojiCount() {
    // As SpeechCleanupUtils counts repeated symbols.
    SpannableStringBuilder text = new SpannableStringBuilder("lol 😂😂😂😂");
    text.setSpan(
        new TtsSpan.TextBuilder("4 😂").build(), 4, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    assertEquals(
        "lol face with tears of joy face with tears of joy face with tears of joy"
            + " face with tears of joy",
        spoken(EmojiSpeech.MODE_NAMES, text));
    EmojiSpeech.setRepeatCount(3);
    assertEquals("lol 4 face with tears of joy", spoken(EmojiSpeech.MODE_NAMES, text));
    assertEquals("lol  ", spoken(EmojiSpeech.MODE_NONE, text));
    assertEquals("4 face with tears of joy", spoken(EmojiSpeech.MODE_NONE, text.subSequence(4, 12)));
  }

  @Test
  public void repeatedEmojiAreCountedFromTheSetting() {
    String text = "yes 😀😀 great 👍🏽👍🏽👍🏽 👍🏽👍 ok";
    assertEquals(
        "yes grinning face grinning face great thumbs up: medium skin tone thumbs up: medium skin"
            + " tone thumbs up: medium skin tone thumbs up: medium skin tone thumbs up ok",
        spoken(EmojiSpeech.MODE_NAMES, text));
    EmojiSpeech.setRepeatCount(2);
    // Only the same emoji, skin tone and all, right after itself is counted.
    assertEquals(
        "yes 2 grinning face great 3 thumbs up: medium skin tone thumbs up: medium skin tone"
            + " thumbs up ok",
        spoken(EmojiSpeech.MODE_NAMES, text));
    EmojiSpeech.setRepeatCount(3);
    assertEquals(
        "yes grinning face grinning face great 3 thumbs up: medium skin tone thumbs up: medium"
            + " skin tone thumbs up ok",
        spoken(EmojiSpeech.MODE_NAMES, text));
    EmojiSpeech.setRepeatCount(4);
    assertEquals("4 grinning face", spoken(EmojiSpeech.MODE_NAMES, "😀😀😀😀"));
    assertEquals("grinning face grinning face grinning face", spoken(EmojiSpeech.MODE_NAMES, "😀😀😀"));
  }

  @Test
  public void countingIsOnlyForNames() {
    EmojiSpeech.setRepeatCount(2);
    assertEquals("yes    ok", spoken(EmojiSpeech.MODE_NONE, "yes 😀😀 ok"));
    CharSequence text = "yes 😀😀 ok";
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_ENGINE);
    assertSame(text, EmojiSpeech.process(context, text));
  }

  @Test
  public void suffixFollowsEachName() {
    EmojiSpeech.setAfterName(EmojiSpeech.AFTER_NAME_WORD);
    EmojiSpeech.setRepeatCount(2);
    assertEquals(
        "yes 2 grinning face emoji great thumbs up emoji ok",
        spoken(EmojiSpeech.MODE_NAMES, "yes 😀😀 great 👍 ok"));
    // The engine reads emoji itself, so nothing is added.
    assertEquals("yes 😀 ok", spoken(EmojiSpeech.MODE_ENGINE, "yes 😀 ok"));
  }

  @Test
  public void soundAfterNamesMarksEmojiWithoutTheWord() {
    EmojiSpeech.setAfterName(EmojiSpeech.AFTER_NAME_SOUND);
    assertTrue(EmojiSpeech.playsSound());
    assertFalse(EmojiSpeech.speaksSuffix());
    assertTrue(EmojiSpeech.marksEmoji());
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_NAMES);
    CharSequence named = EmojiSpeech.process(context, "yes 😀 great 👍");
    assertEquals("yes grinning face great thumbs up", named.toString());
    assertEquals(Arrays.asList("grinning face", "thumbs up"), marks(named));
    // The engine reads the emoji, each marked for the sound after it.
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_ENGINE);
    CharSequence engine = EmojiSpeech.process(context, "yes 😀 great 👍");
    assertEquals("yes 😀 great 👍", engine.toString());
    assertEquals(Arrays.asList("😀", "👍"), marks(engine));
  }

  @Test
  public void afterNamesKeepsTheSwitchItReplaced() {
    SharedPreferences prefs = context.getSharedPreferences("after_name", Context.MODE_PRIVATE);
    prefs.edit().clear().commit();
    assertEquals(EmojiSpeech.AFTER_NAME_NOTHING, EmojiSpeech.readAfterName(prefs));
    prefs.edit().putBoolean("pref_emoji_suffix", true).commit();
    // Read from the switch before it is moved, as after importing older settings.
    assertEquals(EmojiSpeech.AFTER_NAME_WORD, EmojiSpeech.readAfterName(prefs));
    EmojiSpeech.migrateSuffix(prefs);
    assertEquals(
        EmojiSpeech.AFTER_NAME_WORD, prefs.getString(EmojiSpeech.PREF_AFTER_NAME, null));
    // A value of the setting's own stays.
    prefs.edit().putString(EmojiSpeech.PREF_AFTER_NAME, EmojiSpeech.AFTER_NAME_SOUND).commit();
    EmojiSpeech.migrateSuffix(prefs);
    assertEquals(EmojiSpeech.AFTER_NAME_SOUND, EmojiSpeech.readAfterName(prefs));
    // A damaged value falls back to the switch.
    prefs.edit().putString(EmojiSpeech.PREF_AFTER_NAME, "loud").commit();
    assertEquals(EmojiSpeech.AFTER_NAME_WORD, EmojiSpeech.readAfterName(prefs));
    prefs.edit().clear().putBoolean("pref_emoji_suffix", false).commit();
    EmojiSpeech.migrateSuffix(prefs);
    assertEquals(
        EmojiSpeech.AFTER_NAME_NOTHING, prefs.getString(EmojiSpeech.PREF_AFTER_NAME, null));
  }

  @Test
  public void copyingGetsRepeatedEmojiBack() {
    EmojiSpeech.setRepeatCount(2);
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_NAMES);
    String text = "yes 😀😀 great 👍🏽👍🏽👍🏽 ok";
    assertEquals(text, EmojiSpeech.restoreOriginalText(EmojiSpeech.process(context, text)).toString());
  }

  @Test
  public void copyingGetsTheEmojiBack() {
    String[] texts = {"Hi 😀 there", "ok👍🏽thanks", "👨‍👩‍👧😀", "I ❤️ it, © 2026", "👍🏽"};
    for (String mode : new String[] {EmojiSpeech.MODE_NAMES, EmojiSpeech.MODE_NONE}) {
      EmojiSpeech.setMode(context, mode);
      for (String text : texts) {
        CharSequence spoken = EmojiSpeech.process(context, text);
        assertEquals(mode, text, EmojiSpeech.restoreOriginalText(spoken).toString());
      }
    }
  }

  @Test
  public void copyingGetsCountedEmojiBack() {
    SpannableStringBuilder text = new SpannableStringBuilder("lol 😂😂😂😂 ok 😀");
    text.setSpan(new TtsSpan.TextBuilder("4 😂").build(), 4, 12, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    for (String mode : new String[] {EmojiSpeech.MODE_NAMES, EmojiSpeech.MODE_NONE}) {
      EmojiSpeech.setMode(context, mode);
      CharSequence spoken = EmojiSpeech.process(context, text);
      assertEquals(mode, text.toString(), EmojiSpeech.restoreOriginalText(spoken).toString());
    }
  }

  @Test
  public void copyingSurvivesSplittingIntoFragments() {
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_NAMES);
    CharSequence spoken = EmojiSpeech.process(context, "One 😀. Two 👍🏽.");
    // Speech is split into fragments, then joined again for copying.
    SpannableStringBuilder joined = new SpannableStringBuilder();
    joined.append(spoken.subSequence(0, 18)).append(spoken.subSequence(18, spoken.length()));
    assertEquals("One 😀. Two 👍🏽.", EmojiSpeech.restoreOriginalText(joined).toString());
  }

  @Test
  public void emojiEndForSpelling() {
    String text = "a👍🏽b";
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_ENGINE);
    assertEquals(-1, EmojiSpeech.emojiEnd(context, text, 1));
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_NAMES);
    assertEquals(-1, EmojiSpeech.emojiEnd(context, text, 0));
    assertEquals(5, EmojiSpeech.emojiEnd(context, text, 1));
  }

  /** The start and end of each emoji mark in {@code text}, in order. */
  private static List<String> marks(CharSequence text) {
    List<String> found = new ArrayList<>();
    if (!(text instanceof Spanned spanned)) {
      return found;
    }
    EmojiSpeech.Mark[] marks = spanned.getSpans(0, text.length(), EmojiSpeech.Mark.class);
    Arrays.sort(marks, (a, b) -> spanned.getSpanStart(a) - spanned.getSpanStart(b));
    for (EmojiSpeech.Mark mark : marks) {
      found.add(text.subSequence(spanned.getSpanStart(mark), spanned.getSpanEnd(mark)).toString());
    }
    return found;
  }

  @Test
  public void nothingIsMarkedWithoutAnEmojiVoiceOrRate() {
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_ENGINE);
    String text = "Hi 😀 there";
    assertSame(text, EmojiSpeech.process(context, text));
    assertFalse(EmojiSpeech.marksEmoji());
  }

  @Test
  public void emojiTheEngineReadsAreMarkedForTheirRate() {
    EmojiSpeech.setOwnSpeech(/* voice= */ false, /* multiple= */ 1.5f);
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_ENGINE);
    CharSequence spoken = EmojiSpeech.process(context, "Hi 😀 there 👍🏽");
    assertEquals("Hi 😀 there 👍🏽", spoken.toString());
    assertEquals(List.of("😀", "👍🏽"), marks(spoken));
  }

  @Test
  public void emojiWithOnlySpacesBetweenAreOneMark() {
    EmojiSpeech.setOwnSpeech(/* voice= */ true, /* multiple= */ 1f);
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_ENGINE);
    assertEquals(List.of("😀😀 👍"), marks(EmojiSpeech.process(context, "ok 😀😀 👍 ok")));
  }

  @Test
  public void namesAreMarked() {
    EmojiSpeech.setOwnSpeech(/* voice= */ true, /* multiple= */ 1f);
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_NAMES);
    CharSequence spoken = EmojiSpeech.process(context, "Hi 😀 there 😀👍 ok");
    assertEquals("Hi grinning face there grinning face thumbs up ok", spoken.toString());
    assertEquals(List.of("grinning face", "grinning face thumbs up"), marks(spoken));
  }

  @Test
  public void emojiUnderATtsSpanAreNotMarked() {
    EmojiSpeech.setOwnSpeech(/* voice= */ false, /* multiple= */ 2f);
    EmojiSpeech.setMode(context, EmojiSpeech.MODE_ENGINE);
    SpannableStringBuilder text = new SpannableStringBuilder("lol 😂😂 ok 😀");
    text.setSpan(new TtsSpan.TextBuilder("2 😂").build(), 4, 8, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    assertEquals(List.of("😀"), marks(EmojiSpeech.process(context, text)));
  }

  @Test
  public void joinRangesJoinsAcrossSpacesOnly() {
    String text = "ab  cdxe";
    List<int[]> joined =
        EmojiSpeech.joinRanges(
            text, List.of(new int[] {4, 6}, new int[] {0, 2}, new int[] {7, 8}));
    assertEquals(2, joined.size());
    assertEquals(0, joined.get(0)[0]);
    assertEquals(6, joined.get(0)[1]);
    assertEquals(7, joined.get(1)[0]);
    assertEquals(8, joined.get(1)[1]);
  }

  @Test
  public void rateIsOneOfTheChoices() {
    assertEquals(1.5f, EmojiSpeech.rateMultiple("150"), 0.001f);
    assertEquals(0.5f, EmojiSpeech.rateMultiple("50"), 0.001f);
    assertEquals(1f, EmojiSpeech.rateMultiple("999"), 0.001f);
    assertEquals(1f, EmojiSpeech.rateMultiple("fast"), 0.001f);
    assertEquals(1f, EmojiSpeech.rateMultiple(null), 0.001f);
  }

  @Test
  public void rateStaysInTheSpeechRange() {
    assertEquals(3f, EmojiSpeech.rateFor(2f, 1.5f), 0.001f);
    assertEquals(6f, EmojiSpeech.rateFor(5f, 3f), 0.001f);
    assertEquals(0.1f, EmojiSpeech.rateFor(0.1f, 0.5f), 0.001f);
  }
}
