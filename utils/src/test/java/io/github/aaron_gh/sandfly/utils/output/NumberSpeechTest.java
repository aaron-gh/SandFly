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

package io.github.aaron_gh.sandfly.utils.output;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.LocaleSpan;
import android.text.style.TtsSpan;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles.VoiceProfile;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** Numbers said with the number voice in text said with another voice. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class NumberSpeechTest {
  private static final Locale BENGALI = Locale.forLanguageTag("bn-IN");

  private Context context;
  private SharedPreferences prefs;
  private VoiceProfile english;
  private VoiceProfile bengali;

  @Before
  public void setUp() {
    context = RuntimeEnvironment.getApplication();
    prefs = context.getSharedPreferences("NumberSpeechTest", Context.MODE_PRIVATE);
    prefs.edit().clear().commit();
    english = addProfile("English", "eloquence", "en-US");
    bengali = addProfile("Bengali", "google", "bn-IN");
    prefs
        .edit()
        .putString(LanguageVoices.PREF_LANGUAGES, "bn-IN")
        .putString(LanguageVoices.voiceKey("bn-IN"), bengali.id())
        .commit();
    LanguageVoices.read(prefs);
    LanguageSwitch.setVoiceLanguage(Locale.US);
    // English is the voice in use, and Bengali has a voice of its own.
    VoiceProfiles.setActive(english);
  }

  @After
  public void tearDown() {
    NumberSpeech.release();
    VoiceProfiles.setActive(null);
    prefs.edit().clear().commit();
    LanguageVoices.read(prefs);
  }

  private VoiceProfile addProfile(String name, String engine, String language) {
    String id = VoiceProfiles.create(prefs, name, engine, "100", "1.0", "1.0", false, "", false);
    prefs.edit().putString(VoiceProfiles.key(id, VoiceProfiles.LANGUAGE), language).commit();
    return VoiceProfiles.read(prefs, id);
  }

  private static List<String> numbers(String text) {
    List<String> found = new ArrayList<>();
    for (int[] range : NumberSpeech.findNumbers(text)) {
      found.add(text.substring(range[0], range[1]));
    }
    return found;
  }

  private static List<String> marks(Spanned text) {
    List<String> marked = new ArrayList<>();
    for (NumberSpeech.Mark mark : text.getSpans(0, text.length(), NumberSpeech.Mark.class)) {
      marked.add(text.subSequence(text.getSpanStart(mark), text.getSpanEnd(mark)).toString());
    }
    return marked;
  }

  private static Spannable inBengali(String text) {
    SpannableString marked = new SpannableString(text);
    marked.setSpan(new LocaleSpan(BENGALI), 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    return marked;
  }

  private FeedbackItem split(CharSequence text) {
    FeedbackItem item = new FeedbackItem((EventId) null);
    item.addFragment(new FeedbackFragment(text, null));
    FeedbackProcessingUtils.addFormattingCharacteristics(
        context,
        item,
        /* usePunctuation= */ false,
        new SpeechControllerImpl.InlineFormattingHistory(""),
        TextFormattingUtils.OPTION_NONE,
        TextFormattingUtils.FEEDBACK_MODE_NONE,
        /* removeUnnecessarySpans= */ false);
    return item;
  }

  private static boolean isNumber(FeedbackFragment fragment) {
    return fragment.getSpeechParams().getBoolean(NumberSpeech.SPEECH_PARAM_NUMBER, false);
  }

  private static String joined(FeedbackItem item) {
    StringBuilder text = new StringBuilder();
    for (FeedbackFragment fragment : item.getFragments()) {
      text.append(fragment.getText());
    }
    return text.toString();
  }

  @Test
  public void findsTimes() {
    assertEquals(List.of("2:30"), numbers("at 2:30 today"));
    assertEquals(List.of("2 PM"), numbers("আজ 2 PM এ"));
    assertEquals(List.of("2:30 pm"), numbers("2:30 pm"));
    assertEquals(List.of("2pm"), numbers("at 2pm."));
    assertEquals(List.of("10:15 a.m."), numbers("10:15 a.m. today"));
    // Android puts a narrow no-break space before AM and PM.
    assertEquals(List.of("2:30 PM"), numbers("2:30 PM"));
    // Words that start like AM and PM aren't.
    assertEquals(List.of("2"), numbers("2 apples"));
    assertEquals(List.of("2"), numbers("2 amazing"));
  }

  @Test
  public void findsDecimalsAndThousands() {
    assertEquals(List.of("1,000.5"), numbers("মোট 1,000.5 টাকা"));
    assertEquals(List.of("3.14", "50%"), numbers("3.14 and 50%"));
    // A full stop after a number ends the sentence.
    assertEquals(List.of("12"), numbers("It costs 12."));
  }

  @Test
  public void findsRangesAndDates() {
    assertEquals(List.of("10-20"), numbers("10-20 জন"));
    assertEquals(List.of("10–20"), numbers("10–20"));
    assertEquals(List.of("14/12/2026"), numbers("14/12/2026"));
  }

  @Test
  public void findsPhoneNumbers() {
    assertEquals(List.of("555-0123"), numbers("Call 555-0123"));
    assertEquals(List.of("+880", "1712-345678"), numbers("+880 1712-345678"));
  }

  @Test
  public void leavesDigitsInWords() {
    assertEquals(List.of(), numbers("mp3 2nd v2"));
    // A Bengali word ending: two o'clock.
    assertEquals(List.of(), numbers("2টা"));
    // A + after a letter isn't the start of a phone number.
    assertEquals(List.of("5"), numbers("x+5"));
  }

  @Test
  public void off_marksNothing() {
    Spannable text = inBengali("আজ 2 PM এ");
    assertSame(text, NumberSpeech.markNumbers(text));
    FeedbackItem item = split("আজ 2:30 PM এ");
    for (FeedbackFragment fragment : item.getFragments()) {
      assertFalse(isNumber(fragment));
    }
  }

  @Test
  public void marksNumbersInTextOfAnotherVoice_withoutTheirLanguage() {
    NumberSpeech.setVoice(english);
    Spannable marked = NumberSpeech.markNumbers(inBengali("আজ 2 PM এ"));
    assertEquals(List.of("2 PM"), marks(marked));
    int start = marked.toString().indexOf('2');
    assertEquals(0, marked.getSpans(start, start + 4, LocaleSpan.class).length);
    // The text either side keeps its language.
    assertEquals(1, marked.getSpans(0, 2, LocaleSpan.class).length);
    assertEquals(1, marked.getSpans(marked.length() - 1, marked.length(), LocaleSpan.class).length);
  }

  @Test
  public void joinsNumbersWithOnlySpacesBetween() {
    NumberSpeech.setVoice(english);
    Spannable marked = NumberSpeech.markNumbers(inBengali("ফোন +880 1712 345678 এ"));
    assertEquals(List.of("+880 1712 345678"), marks(marked));
  }

  @Test
  public void noMarks_inTextOfTheNumberVoice() {
    // English is the voice in use and the number voice.
    NumberSpeech.setVoice(english);
    Spannable text = new SpannableString("Meet at 2:30 PM");
    assertSame(text, NumberSpeech.markNumbers(text));
    // Bengali text, with Bengali as the number voice.
    NumberSpeech.setVoice(bengali);
    Spannable bengaliText = inBengali("আজ 2 PM এ");
    assertSame(bengaliText, NumberSpeech.markNumbers(bengaliText));
  }

  @Test
  public void noMarks_whereATtsSpanGoesPastTheNumber() {
    NumberSpeech.setVoice(english);
    Spannable text = inBengali("আজ 2 PM এ");
    text.setSpan(
        new TtsSpan.TextBuilder("two").build(), 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    assertSame(text, NumberSpeech.markNumbers(text));
  }

  @Test
  public void numberFragmentsGoToTheNumberVoice() {
    NumberSpeech.setVoice(english);
    String text = "আজ 2:30 PM এ";
    FeedbackItem item = split(inBengali(text));
    assertEquals(text, joined(item));
    List<FeedbackFragment> numbers = new ArrayList<>();
    for (FeedbackFragment fragment : item.getFragments()) {
      if (isNumber(fragment)) {
        numbers.add(fragment);
      }
    }
    assertEquals(1, numbers.size());
    assertEquals("2:30 PM", numbers.get(0).getText().toString().trim());
    // Said in the language of the number voice, not the language of the text around it.
    assertNull(numbers.get(0).getLocale());
  }

  @Test
  public void plainTextIsSplitForNumbers() {
    // Bengali is the voice in use, and says this text; English is the number voice.
    VoiceProfiles.setActive(bengali);
    NumberSpeech.setVoice(english);
    FeedbackItem item = split("Meet at 2 PM");
    assertEquals(2, item.getFragments().size());
    assertFalse(isNumber(item.getFragments().get(0)));
    assertTrue(isNumber(item.getFragments().get(1)));
    assertEquals("2 PM", item.getFragments().get(1).getText().toString());
  }

  @Test
  public void withoutAProfileInUse_comparesLanguages() {
    VoiceProfiles.setActive(null);
    LanguageSwitch.VoiceCheck check = language -> true;
    LanguageSwitch.setVoiceCheck(check);
    try {
      // Unmarked text is spoken in English, the language of the number voice.
      assertFalse(NumberSpeech.saidWithNumberVoice(english, null));
      // Text marked as German is spoken in German.
      assertTrue(NumberSpeech.saidWithNumberVoice(english, Locale.GERMANY));
      // Bengali has a voice of its own.
      assertTrue(NumberSpeech.saidWithNumberVoice(english, BENGALI));
      assertFalse(NumberSpeech.saidWithNumberVoice(bengali, BENGALI));
    } finally {
      LanguageSwitch.clearVoiceCheck(check);
    }
  }
}
