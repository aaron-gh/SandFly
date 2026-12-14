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

import android.content.SharedPreferences;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.LocaleSpan;
import android.text.style.TtsSpan;
import androidx.annotation.VisibleForTesting;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles.VoiceProfile;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Says numbers written in ASCII digits, such as "2:30 PM" or "1,000.5", with a voice profile of
 * their own, chosen as the number voice. A number is marked with {@link Mark}, and spoken as a
 * fragment of its own, only where the text around it is said with another voice: a number in
 * text said with the number voice itself stays in the text, so that it adds no pause.
 */
public final class NumberSpeech {
  private static final String TAG = "NumberSpeech";

  /** The ID of the voice profile numbers are spoken with, or empty for the speech voice. */
  public static final String PREF_VOICE_PROFILE = "pref_number_voice_profile";

  /**
   * Marks a fragment of speech that is a number, for the number voice. Speech parameters with this
   * key are passed on to the speech engine as text, which engines ignore.
   */
  public static final String SPEECH_PARAM_NUMBER = "sandfly_number";

  /** The number voice, or null if numbers are spoken with the voice of the text around them. */
  private static volatile @Nullable VoiceProfile voice;

  private NumberSpeech() {}

  /** Reads the number voice. */
  public static void setVoice(SharedPreferences prefs) {
    voice = readProfile(prefs);
  }

  /** Sets the number voice, or null for none. */
  @VisibleForTesting
  static void setVoice(@Nullable VoiceProfile profile) {
    voice = profile;
  }

  /** Forgets the number voice when the service stops. */
  public static void release() {
    voice = null;
  }

  /** Returns the voice profile chosen as the number voice, or null if there is none. */
  static @Nullable VoiceProfile readProfile(SharedPreferences prefs) {
    String id = prefs.getString(PREF_VOICE_PROFILE, "");
    boolean exists = !TextUtils.isEmpty(id) && VoiceProfiles.ids(prefs).contains(id);
    return exists ? VoiceProfiles.read(prefs, id) : null;
  }

  /** Returns whether a change to {@code key} can change the number voice. */
  static boolean isVoiceKey(@Nullable String key) {
    return PREF_VOICE_PROFILE.equals(key)
        || VoiceProfiles.isProfileKey(key)
        || SpeechEqualizer.isKey(key);
  }

  /** Marks speech that is a number, so that it is spoken as a fragment of its own. */
  public static final class Mark {
    private Mark() {}
  }

  /** Returns whether {@code start} to {@code end} of {@code text} is all marked as a number. */
  public static boolean isMarked(Spanned text, int start, int end) {
    for (Mark mark : text.getSpans(start, end, Mark.class)) {
      if (text.getSpanStart(mark) <= start && text.getSpanEnd(mark) >= end) {
        return true;
      }
    }
    return false;
  }

  /** Returns whether a mark of a number starts at {@code index} of {@code text}. */
  public static boolean startsMark(Spanned text, int index) {
    for (Mark mark : text.getSpans(index, index, Mark.class)) {
      if (text.getSpanStart(mark) == index) {
        return true;
      }
    }
    return false;
  }

  /** Returns whether any of {@code text} is marked as a number. */
  private static boolean isAnyMarked(Spanned text) {
    return text.getSpans(0, text.length(), Mark.class).length > 0;
  }

  /** Returns whether {@code text} may have numbers to mark: there is a number voice and a digit. */
  static boolean mayMark(CharSequence text) {
    return voice != null && hasDigit(text);
  }

  /**
   * Returns {@code text} with each number that the number voice says marked with {@link Mark}, in
   * a copy, or {@code text} itself when none is. Call it once the languages speech uses are marked,
   * as a number is marked only where the text around it is said with another voice. Language marks
   * are taken off the numbers, as the number voice says them in its own language. Text with marks
   * already is returned as it is.
   */
  static Spannable markNumbers(Spannable text) {
    @Nullable VoiceProfile numbers = voice;
    if (numbers == null || !hasDigit(text) || isAnyMarked(text)) {
      return text;
    }
    try {
      return markNumbers(text, numbers);
    } catch (RuntimeException e) {
      // Speech must never be lost: speak the text as it is.
      LogUtils.e(TAG, "Can't mark numbers: %s", e);
      return text;
    }
  }

  private static Spannable markNumbers(Spannable text, VoiceProfile numbers) {
    List<int[]> marked = new ArrayList<>();
    for (int[] range : findNumbers(text)) {
      int start = range[0];
      int end = range[1];
      if (crossesTtsSpan(text, start, end) || overlaps(text, start, end, EmojiSpeech.Mark.class)) {
        continue;
      }
      LocaleSpan[] here = text.getSpans(start, start + 1, LocaleSpan.class);
      if (saidWithNumberVoice(numbers, here.length == 0 ? null : here[0].getLocale())) {
        marked.add(range);
      }
    }
    if (marked.isEmpty()) {
      return text;
    }
    SpannableString copy = new SpannableString(text);
    for (int[] range : EmojiSpeech.joinRanges(text, marked)) {
      unmarkLanguages(copy, range[0], range[1]);
      copy.setSpan(new Mark(), range[0], range[1], Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }
    return copy;
  }

  /**
   * Returns whether a number in text marked as being in {@code marked}, as speech uses it, is said
   * with the number voice {@code numbers}: whether the text around it is said with another voice.
   * That is the voice of the language, if it has a voice profile of its own, or else the voice
   * profile in use. With none in use, the text is said with another voice unless the number voice
   * is in the language the text is spoken in.
   */
  @VisibleForTesting
  static boolean saidWithNumberVoice(VoiceProfile numbers, @Nullable Locale marked) {
    @Nullable VoiceProfile language = LanguageVoices.profileFor(marked);
    if (language != null) {
      return !numbers.sameVoiceAs(language);
    }
    @Nullable VoiceProfile active = VoiceProfiles.active();
    if (active != null) {
      return !numbers.sameVoiceAs(active);
    }
    if (numbers.language().isEmpty()) {
      return true;
    }
    String numbersLanguage =
        LanguageVoices.normalized(Locale.forLanguageTag(numbers.language())).getLanguage();
    String spoken = LanguageVoices.normalized(LanguageSwitch.spokenLanguage(marked)).getLanguage();
    return !numbersLanguage.equals(spoken);
  }

  /**
   * Returns the numbers in {@code text} as start and end pairs, in order. A number is a run of ASCII
   * digits, with one of : . , - – / between two digits, such as "2:30", "1,000.5", "10-20" or
   * "555-0123", a "+" before it, a "%" after it, and an "AM" or "PM" after it, as in "2 PM" or
   * "2:30 p.m.". Digits that are part of a word, such as "mp3", "2nd" or "2টা", are left out.
   */
  @VisibleForTesting
  static List<int[]> findNumbers(CharSequence text) {
    List<int[]> found = new ArrayList<>();
    int length = text.length();
    int i = 0;
    while (i < length) {
      if (!isDigit(text.charAt(i))) {
        i++;
        continue;
      }
      int start = i;
      if (start > 0 && text.charAt(start - 1) == '+' && !isWordCharBefore(text, start - 1)) {
        start--;
      }
      int end = i;
      while (true) {
        while (end < length && isDigit(text.charAt(end))) {
          end++;
        }
        if (end + 1 < length && isJoiner(text.charAt(end)) && isDigit(text.charAt(end + 1))) {
          end++;
        } else {
          break;
        }
      }
      if (end < length && text.charAt(end) == '%') {
        end++;
      } else {
        int unitEnd = amPmEnd(text, end);
        if (unitEnd > end) {
          end = unitEnd;
        }
      }
      boolean partOfWord =
          isWordCharBefore(text, start) || (end < length && isWordChar(text, end));
      if (!partOfWord) {
        found.add(new int[] {start, end});
      }
      i = end;
    }
    return found;
  }

  /**
   * Returns the end of an "AM" or "PM" after a number ending at {@code end}, after a space or none,
   * such as "am", "PM" or "p.m.", or -1 if there is none.
   */
  private static int amPmEnd(CharSequence text, int end) {
    int length = text.length();
    int i = end;
    if (i < length && isSpace(text.charAt(i))) {
      i++;
    }
    if (i >= length) {
      return -1;
    }
    char first = Character.toLowerCase(text.charAt(i));
    if (first != 'a' && first != 'p') {
      return -1;
    }
    i++;
    boolean dotted = i < length && text.charAt(i) == '.';
    if (dotted) {
      i++;
    }
    if (i >= length || Character.toLowerCase(text.charAt(i)) != 'm') {
      return -1;
    }
    i++;
    if (dotted && i < length && text.charAt(i) == '.') {
      i++;
    }
    return (i < length && isWordChar(text, i)) ? -1 : i;
  }

  private static boolean isDigit(char c) {
    return c >= '0' && c <= '9';
  }

  private static boolean hasDigit(CharSequence text) {
    for (int i = 0; i < text.length(); i++) {
      if (isDigit(text.charAt(i))) {
        return true;
      }
    }
    return false;
  }

  /** Returns whether {@code c} joins two runs of digits into one number. */
  private static boolean isJoiner(char c) {
    return c == ':' || c == '.' || c == ',' || c == '-' || c == '–' || c == '/';
  }

  private static boolean isSpace(char c) {
    return Character.isWhitespace(c) || Character.isSpaceChar(c);
  }

  /**
   * Returns whether the character at {@code index} is part of a word: a letter, a digit, or a mark
   * that goes with a letter, such as a Bengali vowel sign.
   */
  private static boolean isWordChar(CharSequence text, int index) {
    int c = Character.codePointAt(text, index);
    if (Character.isLetterOrDigit(c)) {
      return true;
    }
    int type = Character.getType(c);
    return type == Character.NON_SPACING_MARK
        || type == Character.COMBINING_SPACING_MARK
        || type == Character.ENCLOSING_MARK;
  }

  /** Returns whether the character before {@code index} is part of a word. */
  private static boolean isWordCharBefore(CharSequence text, int index) {
    if (index <= 0) {
      return false;
    }
    int before = Character.codePointBefore(text, index);
    return isWordChar(text, index - Character.charCount(before));
  }

  /**
   * Returns whether a {@link TtsSpan} covers part of {@code start} to {@code end} and goes past it,
   * so that the number can't be a fragment of its own without cutting the span.
   */
  private static boolean crossesTtsSpan(Spanned text, int start, int end) {
    for (TtsSpan span : text.getSpans(start, end, TtsSpan.class)) {
      int spanStart = text.getSpanStart(span);
      int spanEnd = text.getSpanEnd(span);
      if (spanStart < end && spanEnd > start && (spanStart < start || spanEnd > end)) {
        return true;
      }
    }
    return false;
  }

  /** Returns whether a span of {@code type} covers part of {@code start} to {@code end}. */
  private static boolean overlaps(Spanned text, int start, int end, Class<?> type) {
    for (Object span : text.getSpans(start, end, type)) {
      if (text.getSpanStart(span) < end && text.getSpanEnd(span) > start) {
        return true;
      }
    }
    return false;
  }

  /** Takes the language marks off {@code start} to {@code end}, keeping them either side. */
  private static void unmarkLanguages(Spannable text, int start, int end) {
    for (LocaleSpan span : text.getSpans(start, end, LocaleSpan.class)) {
      int spanStart = text.getSpanStart(span);
      int spanEnd = text.getSpanEnd(span);
      if (spanStart >= end || spanEnd <= start) {
        continue;
      }
      int flags = text.getSpanFlags(span);
      text.removeSpan(span);
      if (spanStart < start) {
        text.setSpan(span, spanStart, start, flags);
      }
      if (spanEnd > end) {
        text.setSpan(spanStart < start ? copyOf(span) : span, end, spanEnd, flags);
      }
    }
  }

  /** Returns a new language mark like {@code span}, for a second part of the text it marked. */
  private static LocaleSpan copyOf(LocaleSpan span) {
    return span instanceof LanguageSwitch.DefaultLanguageSpan
        ? new LanguageSwitch.DefaultLanguageSpan(span.getLocale())
        : new LocaleSpan(span.getLocale());
  }
}
