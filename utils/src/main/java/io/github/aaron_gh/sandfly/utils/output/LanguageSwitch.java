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

import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.LocaleSpan;
import androidx.annotation.VisibleForTesting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Decides whether speech follows the language an app marks text as. Switching to another
 * language, such as German for a British English voice, and switching to another country's form
 * of the voice's own language, such as US English, are turned off separately. While a voice
 * profile is in use, all speech uses its voice, so speech never switches.
 */
public final class LanguageSwitch {

  /** A stretch of text, from {@code start} to {@code end}, in one language or none. */
  public record Run(int start, int end, @Nullable Locale locale) {}

  /**
   * The language of text that has no mark of its own, such as an app's own language, which says
   * what the app's controls are in but not what each text is in. Unlike other marks, languages are
   * found in the text as in unmarked text, with this language in place of the voice's.
   */
  public static final class DefaultLanguageSpan extends LocaleSpan {
    public DefaultLanguageSpan(Locale locale) {
      super(locale);
    }
  }

  /**
   * Returns a copy of {@code text} with the parts that have no language mark marked with a {@link
   * DefaultLanguageSpan} for {@code language}. Marks the text has are kept. Returns {@code text}
   * itself when {@code language} is null.
   */
  public static CharSequence markDefaultLanguage(CharSequence text, @Nullable Locale language) {
    if (language == null || text.length() == 0) {
      return text;
    }
    SpannableString marked = new SpannableString(text);
    int length = marked.length();
    for (int start = 0, end; start < length; start = end) {
      end = marked.nextSpanTransition(start, length, LocaleSpan.class);
      if (marked.getSpans(start, end, LocaleSpan.class).length == 0) {
        marked.setSpan(new DefaultLanguageSpan(language), start, end, 0);
      }
    }
    return marked;
  }

  /** The keyboard that set {@link #keyboardLanguage}, so that only it clears it. */
  private static @Nullable Object keyboardOwner;

  /**
   * The language that SandFly's own keyboard in use types in while it types in a text field, such
   * as the SandFly keyboard's Keyboard language or the braille keyboard's table, or null.
   */
  private static volatile @Nullable Locale keyboardLanguage;

  /**
   * Sets the language that {@code keyboard}, one of SandFly's keyboards, types in, or null while it
   * types in no language or no text field.
   */
  public static synchronized void setKeyboardLanguage(Object keyboard, @Nullable Locale language) {
    keyboardOwner = keyboard;
    keyboardLanguage = language;
  }

  /**
   * Clears the language that {@code keyboard} set, as it finishes typing, unless another keyboard
   * set its own since.
   */
  public static synchronized void clearKeyboardLanguage(Object keyboard) {
    if (keyboardOwner == keyboard) {
      keyboardOwner = null;
      keyboardLanguage = null;
    }
  }

  /**
   * Returns {@code typed}, text typed into or deleted from a field, marked as being in the language
   * of SandFly's keyboard in use where it has no language mark, so that keyboard echo is said in
   * that language. Returns {@code typed} itself without such a keyboard, or when its language isn't
   * one of the languages added in Voices by language, or is the language that unmarked text is
   * spoken in. The mark is an app's mark: the language switches and voice profiles apply to it, and
   * text in a script the language isn't written in is said in the language found, but the language
   * set for a shared script doesn't replace it.
   */
  public static @Nullable CharSequence markKeyboardLanguage(@Nullable CharSequence typed) {
    @Nullable Locale keyboard = keyboardLanguage;
    if (keyboard == null || typed == null || typed.length() == 0) {
      return typed;
    }
    @Nullable Locale language =
        keyboardLanguageToMark(keyboard, voiceLanguage(), LanguageVoices.state().languages);
    if (language == null) {
      return typed;
    }
    SpannableString marked = new SpannableString(typed);
    int length = marked.length();
    for (int start = 0, end; start < length; start = end) {
      end = marked.nextSpanTransition(start, length, LocaleSpan.class);
      if (marked.getSpans(start, end, LocaleSpan.class).length == 0) {
        marked.setSpan(new LocaleSpan(language), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
      }
    }
    return marked;
  }

  /**
   * Returns the language that the keyboard echo of a keyboard typing in {@code keyboard} is marked
   * as: the form of that language added in Voices by language, among {@code languages}, unless it
   * is the language of {@code own}, which unmarked text is spoken in. Null to leave it unmarked.
   */
  @VisibleForTesting
  static @Nullable Locale keyboardLanguageToMark(
      Locale keyboard, Locale own, List<Locale> languages) {
    String code = LanguageVoices.languageCode(keyboard.getLanguage());
    if (code.isEmpty() || code.equals(LanguageVoices.languageCode(own.getLanguage()))) {
      return null;
    }
    for (Locale language : languages) {
      if (LanguageVoices.languageCode(language.getLanguage()).equals(code)) {
        return language;
      }
    }
    return null;
  }

  private static volatile boolean switchLanguages = true;
  private static volatile boolean switchDialects = true;

  /** The language chosen from the language menu, or null to use the speech engine's own. */
  private static volatile @Nullable Locale chosenLanguage;

  /** The language unmarked text is spoken in. */
  private static volatile Locale voiceLanguage = Locale.getDefault();

  private LanguageSwitch() {}

  /** Sets whether speech switches to other languages, and to other forms of its own language. */
  static void setSwitches(boolean languages, boolean dialects) {
    switchLanguages = languages;
    switchDialects = dialects;
  }

  /** Sets the language chosen from the language menu, or null when it is reset. */
  public static void setChosenLanguage(@Nullable Locale language) {
    boolean changed = !Objects.equals(chosenLanguage, language);
    chosenLanguage = language;
    if (changed) {
      EmojiSpeech.onLanguageChanged();
    }
  }

  /**
   * Sets the language the speech engine speaks unmarked text in, with two-letter codes where it has
   * them, as an engine can give "eng" for English.
   */
  static void setVoiceLanguage(Locale language) {
    Locale normalized = LanguageVoices.normalized(language);
    boolean changed = !normalized.equals(voiceLanguage);
    voiceLanguage = normalized;
    if (changed) {
      EmojiSpeech.onLanguageChanged();
    }
  }

  /** The language text with no mark is spoken in: the one chosen, else the voice's. */
  public static Locale voiceLanguage() {
    Locale chosen = chosenLanguage;
    return chosen != null ? chosen : voiceLanguage;
  }

  /** Returns the language to speak text marked as {@code marked} in, by the switches. */
  static @Nullable Locale localeToSpeak(@Nullable Locale marked) {
    if (VoiceProfiles.isProfileActive()) {
      // Text in a language with a voice profile of its own is said with that profile instead.
      return null;
    }
    Locale chosen = chosenLanguage;
    return localeToSpeak(
        marked, chosen, chosen != null ? chosen : voiceLanguage, switchLanguages, switchDialects);
  }

  /**
   * Returns the language to speak text marked as {@code marked} in.
   *
   * @param marked the language the text is marked as, or null if it isn't marked
   * @param chosen the language chosen from the language menu, or null if none is
   * @param own the voice's language: {@code chosen}, or else the one unmarked text is spoken in
   * @return {@code marked} if speech should switch to it, otherwise {@code chosen}, which is null
   *     to speak in the usual voice
   */
  static @Nullable Locale localeToSpeak(
      @Nullable Locale marked,
      @Nullable Locale chosen,
      Locale own,
      boolean switchLanguages,
      boolean switchDialects) {
    if (marked == null || (switchLanguages && switchDialects) || marked.equals(chosen)) {
      return marked;
    }
    boolean sameLanguage = marked.getLanguage().equals(own.getLanguage());
    return (sameLanguage ? switchDialects : switchLanguages) ? marked : chosen;
  }

  /**
   * Returns the language text marked as {@code marked} is spoken in, which may be the voice's: the
   * language speech switches to, unless the speech engine has no voice for it, in which case the
   * engine speaks it in its own language.
   */
  static Locale spokenLanguage(@Nullable Locale marked) {
    Locale chosen = chosenLanguage;
    Locale voice = voiceLanguage;
    Locale own = chosen != null ? chosen : voice;
    if (VoiceProfiles.isProfileActive()) {
      // Only text in a language with a voice profile of its own changes voice.
      return marked != null && LanguageVoices.profileFor(marked) != null ? marked : own;
    }
    @Nullable Locale toSpeak = localeToSpeak(marked);
    return spokenLanguage(
        toSpeak,
        own,
        voice,
        toSpeak != null && LanguageVoices.profileFor(toSpeak) != null,
        voiceCheck);
  }

  /**
   * Returns the language text is spoken in.
   *
   * @param toSpeak the language speech switches to, from {@link #localeToSpeak}, or null if none
   * @param own the language unmarked text is spoken in: the one chosen, else the voice's
   * @param voice the speech engine's language, which it speaks a language it has no voice for in
   * @param ownProfile whether {@code toSpeak} has a voice profile of its own, which says it
   * @param check whether the engine has a voice for a language, or null if that isn't known
   */
  @VisibleForTesting
  static Locale spokenLanguage(
      @Nullable Locale toSpeak,
      Locale own,
      Locale voice,
      boolean ownProfile,
      @Nullable VoiceCheck check) {
    if (toSpeak == null) {
      return own;
    }
    if (ownProfile
        || unlessVoiceLanguage(toSpeak, voice) == null
        || check == null
        || check.hasVoice(toSpeak)) {
      return toSpeak;
    }
    return voice;
  }

  /** Says whether the speech engine has a voice for a language, as speech finds it now. */
  public interface VoiceCheck {
    /** Returns whether text marked as {@code language} is spoken with a voice for it. */
    boolean hasVoice(Locale language);
  }

  /** The speech engine's voice check, or null while there is no engine. */
  private static volatile @Nullable VoiceCheck voiceCheck;

  /** Sets the speech engine's voice check, as speech starts. */
  static void setVoiceCheck(VoiceCheck check) {
    voiceCheck = check;
  }

  /** Removes {@code check}, as speech shuts down, unless another replaced it. */
  static void clearVoiceCheck(VoiceCheck check) {
    if (voiceCheck == check) {
      voiceCheck = null;
    }
  }

  /**
   * Returns the language {@code text} is spoken in on its own, such as a letter: the language found
   * from its writing while language switching is on, else the chosen language or the voice's.
   */
  public static Locale spokenLanguageOf(CharSequence text) {
    @Nullable Locale found = null;
    if (switchLanguages && text.length() > 0) {
      Locale chosen = chosenLanguage;
      // No guesser: it guesses from words, and keeps state for the utterance being spoken.
      CharSequence marked =
          markDetectedLanguages(
              text,
              chosen,
              chosen != null ? chosen : voiceLanguage,
              LanguageVoices.state(),
              /* guesser= */ null);
      if (marked instanceof Spanned spanned) {
        LocaleSpan[] marks = spanned.getSpans(0, spanned.length(), LocaleSpan.class);
        if (marks.length > 0) {
          found = marks[0].getLocale();
        }
      }
    }
    return spokenLanguage(found);
  }

  /** Tells the language guesser that the texts of a new utterance follow. */
  static void startUtterance() {
    if (!switchLanguages) {
      return;
    }
    @Nullable LanguageGuesser guesser = LanguageVoices.getGuesser();
    if (guesser != null) {
      guesser.startUtterance();
    }
  }

  /**
   * Returns {@code text} with the languages {@link LanguageDetector} finds marked, where the app
   * marked none, and where the app marked text as being in a language that isn't written in the
   * text's script. Returns {@code text} itself if it finds none, or language switching is off.
   */
  static CharSequence markDetectedLanguages(CharSequence text) {
    if (!switchLanguages || text.length() == 0) {
      return text;
    }
    Locale chosen = chosenLanguage;
    return markDetectedLanguages(
        text,
        chosen,
        chosen != null ? chosen : voiceLanguage,
        LanguageVoices.state(),
        LanguageVoices.getGuesser());
  }

  /**
   * Returns {@code text} with the languages {@link LanguageDetector} finds marked, for a voice in
   * {@code voice}. Text the app marked keeps its mark, except where it is written in a script that
   * the marked language isn't written in, such as Cyrillic text in an app that marks all its text
   * as English: there the language found replaces the app's mark. Text marked as the language
   * {@code chosen} from the language menu keeps its mark. In text marked with a {@link
   * DefaultLanguageSpan}, languages are found as in unmarked text, with the marked language in
   * place of the voice's.
   */
  static CharSequence markDetectedLanguages(
      CharSequence text,
      @Nullable Locale chosen,
      Locale voice,
      LanguageVoices.State state,
      @Nullable LanguageGuesser guesser) {
    int length = text.length();
    if (!(text instanceof Spanned spanned)
        || spanned.getSpans(0, length, LocaleSpan.class).length == 0) {
      List<Run> found = LanguageDetector.detect(text, voice, state, guesser);
      if (found.isEmpty()) {
        return text;
      }
      Spannable marked = new SpannableString(text);
      setMarks(marked, found);
      return marked;
    }
    List<Run> found = new ArrayList<>();
    // The app's marks, without the text in other scripts.
    List<Run> appMarks = new ArrayList<>();
    boolean appMarkReplaced = false;
    for (Run run : runs(spanned)) {
      CharSequence part = text.subSequence(run.start(), run.end());
      @Nullable Locale appMark = run.locale();
      List<Run> inPart;
      if (appMark == null) {
        inPart = LanguageDetector.detect(part, voice, state, guesser);
      } else if (appMark.equals(chosen)) {
        inPart = Collections.emptyList();
      } else if (isDefaultLanguage(spanned, run)) {
        inPart = LanguageDetector.detectInDefaultLanguage(part, appMark, voice, state, guesser);
      } else {
        inPart = LanguageDetector.detectInOtherScripts(part, appMark, state, guesser);
      }
      int markedFrom = run.start();
      for (Run detected : inPart) {
        Run inText =
            new Run(
                run.start() + detected.start(), run.start() + detected.end(), detected.locale());
        found.add(inText);
        if (appMark != null) {
          if (inText.start() > markedFrom) {
            appMarks.add(new Run(markedFrom, inText.start(), appMark));
          }
          markedFrom = inText.end();
          appMarkReplaced = true;
        }
      }
      if (appMark != null && markedFrom < run.end()) {
        appMarks.add(new Run(markedFrom, run.end(), appMark));
      }
    }
    if (found.isEmpty()) {
      return text;
    }
    Spannable marked = new SpannableString(text);
    if (appMarkReplaced) {
      for (LocaleSpan mark : marked.getSpans(0, length, LocaleSpan.class)) {
        marked.removeSpan(mark);
      }
      setMarks(marked, appMarks);
    }
    setMarks(marked, found);
    return marked;
  }

  /** Returns whether the mark {@code run} is in, the first one, is a {@link DefaultLanguageSpan}. */
  private static boolean isDefaultLanguage(Spanned text, Run run) {
    LocaleSpan[] here = text.getSpans(run.start(), run.end(), LocaleSpan.class);
    return here.length > 0 && here[0] instanceof DefaultLanguageSpan;
  }

  private static void setMarks(Spannable text, List<Run> runs) {
    for (Run run : runs) {
      text.setSpan(
          new LocaleSpan(run.locale()), run.start(), run.end(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }
  }

  /** Splits {@code text} where its language marks change, into runs in the language marked. */
  static List<Run> runs(Spanned text) {
    int length = text.length();
    List<Run> runs = new ArrayList<>();
    for (int start = 0, end; start < length; start = end) {
      end = text.nextSpanTransition(start, length, LocaleSpan.class);
      // The first mark is the one the text splitter has always used where marks overlap.
      LocaleSpan[] here = text.getSpans(start, end, LocaleSpan.class);
      runs.add(new Run(start, end, here.length == 0 ? null : here[0].getLocale()));
    }
    return runs;
  }

  /**
   * Returns {@code text} marked with the languages speech will use. Text is split into separate
   * utterances wherever its language marks change, and each split adds a pause, so a change that
   * the switches turn off must not leave a mark behind, and neither must a mark in the voice's own
   * language, which unmarked text is spoken in anyway. Returns {@code text} itself when it has no
   * such marks, otherwise a copy with its other spans kept. With a voice profile in use, the copy
   * has no language marks at all.
   */
  static Spannable markSpokenLanguages(Spannable text) {
    int length = text.length();
    LocaleSpan[] marks = text.getSpans(0, length, LocaleSpan.class);
    if (marks.length == 0) {
      return text;
    }
    if (VoiceProfiles.isProfileActive()) {
      // Only text in a language said with a voice profile of its own changes voice.
      Spannable unmarked = new SpannableString(text);
      for (LocaleSpan mark : marks) {
        if (LanguageVoices.profileFor(mark.getLocale()) == null) {
          unmarked.removeSpan(mark);
        }
      }
      return unmarked;
    }
    Locale voice = voiceLanguage;
    if (switchLanguages && switchDialects && !anyMarkIn(marks, voice)) {
      return text;
    }
    List<Run> marked = new ArrayList<>();
    for (Run run : runs(text)) {
      marked.add(
          new Run(run.start(), run.end(), unlessVoiceLanguage(localeToSpeak(run.locale()), voice)));
    }
    Spannable spoken = new SpannableString(text);
    for (LocaleSpan mark : marks) {
      spoken.removeSpan(mark);
    }
    for (Run run : spokenRuns(marked)) {
      spoken.setSpan(
          new LocaleSpan(run.locale()), run.start(), run.end(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }
    return spoken;
  }

  /**
   * Returns {@code locale}, or null when it is {@code voice}, the language that unmarked text is
   * spoken in, so that the text needs no mark. Unicode extensions, such as the units chosen in
   * regional preferences, don't change the voice and are not compared.
   */
  static @Nullable Locale unlessVoiceLanguage(@Nullable Locale locale, Locale voice) {
    return (locale != null && locale.stripExtensions().equals(voice.stripExtensions()))
        ? null
        : locale;
  }

  private static boolean anyMarkIn(LocaleSpan[] marks, Locale voice) {
    for (LocaleSpan mark : marks) {
      if (mark.getLocale() != null && unlessVoiceLanguage(mark.getLocale(), voice) == null) {
        return true;
      }
    }
    return false;
  }

  /**
   * Joins neighbouring runs in the same language, and leaves out the runs in no language, which
   * are spoken in the voice's own.
   */
  static List<Run> spokenRuns(List<Run> runs) {
    List<Run> joined = new ArrayList<>();
    for (Run run : runs) {
      Run last = joined.isEmpty() ? null : joined.get(joined.size() - 1);
      boolean sameLanguage = last != null && Objects.equals(last.locale(), run.locale());
      if (sameLanguage && last.end() == run.start()) {
        joined.set(joined.size() - 1, new Run(last.start(), run.end(), run.locale()));
      } else {
        joined.add(run);
      }
    }
    joined.removeIf(run -> run.locale() == null);
    return joined;
  }
}
