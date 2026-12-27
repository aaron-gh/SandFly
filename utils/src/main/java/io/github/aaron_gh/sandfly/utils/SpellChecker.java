/*
 * Copyright (C) 2023 Google Inc.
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

import static android.text.style.SuggestionSpan.FLAG_AUTO_CORRECTION;
import static android.text.style.SuggestionSpan.FLAG_MISSPELLED;
import static android.view.textservice.SuggestionsInfo.RESULT_ATTR_HAS_RECOMMENDED_SUGGESTIONS;
import static android.view.textservice.SuggestionsInfo.RESULT_ATTR_IN_THE_DICTIONARY;
import static android.view.textservice.SuggestionsInfo.RESULT_ATTR_LOOKS_LIKE_TYPO;

import android.content.Context;
import android.content.res.Resources;
import android.os.Handler;
import android.os.LocaleList;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.SuggestionSpan;
import android.util.Log;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;
import android.view.textservice.SentenceSuggestionsInfo;
import android.view.textservice.SpellCheckerSession;
import android.view.textservice.SpellCheckerSession.SpellCheckerSessionListener;
import android.view.textservice.SuggestionsInfo;
import android.view.textservice.TextInfo;
import android.view.textservice.TextServicesManager;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import com.google.auto.value.AutoValue;
import com.google.common.collect.ImmutableList;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import org.checkerframework.checker.nullness.qual.NonNull;

/**
 * This class supports spell checking, by using {@link
 * android.service.textservice.SpellCheckerService}.
 *
 * <p>Synchronous use: call {@link #getTextWithSuggestionSpans(Context,
 * AccessibilityNodeInfoCompat)} or {@link #getTextWithSuggestionSpans(Context, CharSequence)} to
 * start a spell checker session and obtain a text whose misspelled words are wrapped by
 * SuggestionSpans.
 *
 * <p>Asynchronous use: create a {@link SpellChecker} with a {@link SpellCheckingListener}, then
 * invoke {@link #perform()} to start a spell checking session. The {@link #listener} will be
 * invoked when the spell checking session is finished.
 */
public class SpellChecker {

  private static final String TAG = "SpellChecker";
  private static final int FLAG_UNKNOWN_RESULT = 0;
  private static final long SPELL_CHECKING_MAX_WAITING_TIME_MS = 500;
  private static final long BACKGROUND_CHECK_MAX_WAITING_TIME_MS = 2000;
  private static final int MISSPELLED_WORD_SUGGESTIONS_MAX_NUM = 5;
  @VisibleForTesting static final int MAX_CACHED_TEXTS = 4;
  @VisibleForTesting static final int MAX_CACHED_CHARACTERS = 50_000;
  // Without a spell checker service, creating a session fails. A text field reporting cursor moves
  // many times a second would otherwise try again on every move.
  @VisibleForTesting static final long NO_SESSION_RETRY_DELAY_MS = 10_000;
  private static final int RESULT_ATTR_LOOKS_LIKE_GRAMMAR_ERROR =
      FeatureSupport.supportGrammarError()
          ? SuggestionsInfo.RESULT_ATTR_LOOKS_LIKE_GRAMMAR_ERROR
          : 0x0008;

  private static final int FLAG_GRAMMAR_ERROR =
      FeatureSupport.supportGrammarError() ? SuggestionSpan.FLAG_GRAMMAR_ERROR : 0x0008;

  @SuppressWarnings("NonFinalStaticField")
  private static boolean enabled = true;

  private final CharSequence text;
  private final TextServicesManager textServicesManager;
  private final SpellCheckingListener listener;
  /**
   * The language the check is in: the one chosen in SandFly's settings, else the keyboard's, or null
   * for Android's spell checker settings'.
   */
  private final @Nullable Locale locale;
  /** Whether {@link #locale} is chosen in SandFly's settings rather than the keyboard's. */
  private final boolean languageChosen;
  /**
   * Whether the app's misspelled words and grammar errors are left out of the result, as they are
   * in another language than {@link #locale}.
   */
  private final boolean appMarksLeftOut;
  private @Nullable SpellCheckerSession session;
  /** Runs when the result of a background check is in the cache. */
  private Runnable onChecked = () -> {};

  private static final Cache resultCache = new Cache();
  private static final Handler mainHandler = new Handler(Looper.getMainLooper());
  private static @Nullable SpellChecker backgroundCheck;
  // Uptime until which no new session is tried, after one couldn't be created.
  private static volatile long noSessionUntilMs;
  private static final Runnable backgroundCheckTimeout =
      () -> {
        LogUtils.e(TAG, "Spell checking timeout.");
        cancelBackgroundCheck();
      };

  /**
   * Creates a spell checker to check spelling and grammar in the given text with a {@link
   * SpellCheckerSessionListener}.
   */
  public SpellChecker(Context context, CharSequence text, SpellCheckingListener listener) {
    this(context, text, listener, chosenLanguage());
  }

  /**
   * A check in {@code chosen}, the language chosen in SandFly's settings, or in the keyboard's
   * where it is null.
   */
  private SpellChecker(
      Context context,
      CharSequence text,
      SpellCheckingListener listener,
      @Nullable Locale chosen) {
    this.text = text instanceof Spannable ? text : new SpannableString(text);
    this.listener = listener;
    this.languageChosen = chosen != null;
    this.locale = chosen != null ? chosen : keyboardLocale(context);
    this.appMarksLeftOut = leavesOutAppMarks(locale, languageChosen, systemLocale());
    this.textServicesManager =
        (TextServicesManager) context.getSystemService(Context.TEXT_SERVICES_MANAGER_SERVICE);
  }

  /**
   * Returns the language of the keyboard in use, such as the braille keyboard's table language, or
   * null if it has none. Android's spell checker settings set to the system languages use the
   * system language, not the keyboard's.
   */
  private static @Nullable Locale keyboardLocale(Context context) {
    try {
      InputMethodManager imm =
          (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
      return imm == null ? null : localeOf(imm.getCurrentInputMethodSubtype());
    } catch (RuntimeException e) {
      LogUtils.w(TAG, "No keyboard language: %s", e.toString());
      return null;
    }
  }

  /**
   * The language chosen for spell checking in SandFly's settings, used in place of the keyboard's,
   * or null where none is.
   */
  private static @Nullable Locale chosenLanguage() {
    @Nullable LocalChecker checker = localChecker;
    if (checker == null) {
      return null;
    }
    try {
      return checker.language();
    } catch (RuntimeException e) {
      LogUtils.w(TAG, "No chosen language: %s", e.toString());
      return null;
    }
  }

  /**
   * Whether {@code span}, which the app marked in its text, is kept. Where {@code appMarksLeftOut},
   * the app's misspelled words and grammar errors, found in the language of the app's spell
   * checker, are not.
   */
  @VisibleForTesting
  static boolean isAppSpanKept(SuggestionSpan span, boolean appMarksLeftOut) {
    return !appMarksLeftOut || (span.getFlags() & (FLAG_MISSPELLED | FLAG_GRAMMAR_ERROR)) == 0;
  }

  /**
   * Whether a check in {@code locale} leaves out the app's misspelled words and grammar errors:
   * where the language is chosen in SandFly's settings, or is the keyboard's, such as the braille
   * keyboard's table language, and not the system language {@code system}. Apps check in the
   * system language where Android's spell checker is set to the system languages, whatever the
   * keyboard's.
   */
  @VisibleForTesting
  static boolean leavesOutAppMarks(
      @Nullable Locale locale, boolean languageChosen, @Nullable Locale system) {
    if (languageChosen) {
      return true;
    }
    return locale != null
        && system != null
        && !system.getLanguage().isEmpty()
        && !locale.getLanguage().equals(system.getLanguage());
  }

  /** The system language, which apps' spell checking takes, or null if it can't be read. */
  private static @Nullable Locale systemLocale() {
    try {
      LocaleList locales = Resources.getSystem().getConfiguration().getLocales();
      return locales.isEmpty() ? null : locales.get(0);
    } catch (RuntimeException e) {
      LogUtils.w(TAG, "No system language: %s", e.toString());
      return null;
    }
  }

  /** Returns the language of keyboard subtype {@code subtype}, or null if it has none. */
  @VisibleForTesting
  static @Nullable Locale localeOf(@Nullable InputMethodSubtype subtype) {
    if (subtype == null) {
      return null;
    }
    String tag = subtype.getLanguageTag();
    if (TextUtils.isEmpty(tag)) {
      String subtypeLocale = subtype.getLocale();
      tag = subtypeLocale == null ? "" : subtypeLocale.replace('_', '-');
    }
    if (TextUtils.isEmpty(tag)) {
      return null;
    }
    Locale locale = Locale.forLanguageTag(tag);
    return locale.getLanguage().isEmpty() ? null : locale;
  }

  public static void setEnabled(boolean enabled) {
    SpellChecker.enabled = enabled;
  }

  /** A misspelled word that a {@link LocalChecker} found, and its corrections, best first. */
  public static final class Misspelling {
    final int start;
    final int end;
    private @Nullable String[] suggestions;
    private @Nullable Supplier<String[]> finder;

    public Misspelling(int start, int end, String[] suggestions) {
      this.start = start;
      this.end = end;
      this.suggestions = suggestions;
    }

    /**
     * A misspelled word whose corrections {@code finder} finds the first time they are read. Most
     * uses need only where the misspelled words are, or the corrections of the one at the cursor.
     */
    public Misspelling(int start, int end, Supplier<String[]> finder) {
      this.start = start;
      this.end = end;
      this.finder = finder;
    }

    synchronized String[] suggestions() {
      @Nullable String[] found = suggestions;
      if (found == null) {
        @Nullable Supplier<String[]> find = finder;
        finder = null;
        try {
          found = (find == null) ? null : find.get();
        } catch (RuntimeException e) {
          LogUtils.e(TAG, "Can't find corrections: %s", e);
        }
        if (found == null) {
          found = new String[0];
        }
        suggestions = found;
      }
      return found;
    }
  }

  /**
   * The span of a {@link Misspelling}, whose corrections are found when they are first read rather
   * than for every misspelled word of a text.
   */
  private static final class MisspellingSpan extends SuggestionSpan {
    private final Misspelling misspelling;

    MisspellingSpan(Context context, Misspelling misspelling) {
      super(context, new String[0], FLAG_MISSPELLED);
      this.misspelling = misspelling;
    }

    @Override
    public String[] getSuggestions() {
      return misspelling.suggestions();
    }
  }

  /**
   * A spell checker that answers at once on the main thread, such as the SandFly keyboard's
   * downloaded dictionary, used in place of Android's spell checker while it answers.
   */
  public interface LocalChecker {
    /**
     * The misspelled words of {@code text} in order, or null to ask Android's spell checker
     * instead.
     */
    @Nullable List<Misspelling> check(CharSequence text);

    /**
     * As {@link #check(CharSequence)}, where no language is chosen and the keyboard in use is in
     * {@code keyboardLanguage}, such as the braille keyboard's table language, or null where it has
     * none. The check is in that language, or null where it can't be.
     */
    default @Nullable List<Misspelling> check(
        CharSequence text, @Nullable Locale keyboardLanguage) {
      return check(text);
    }

    /**
     * The language chosen for spell checking, used by Android's spell checker in place of the
     * keyboard's, or null for the keyboard's.
     */
    default @Nullable Locale language() {
      return null;
    }
  }

  private static @Nullable LocalChecker localChecker;

  /** Sets the spell checker used in place of Android's, or null for none. */
  public static void setLocalChecker(@Nullable LocalChecker checker) {
    localChecker = checker;
  }

  /**
   * {@code text} with the misspelled words that {@link #localChecker} finds, and those the app
   * marked, wrapped in {@link SuggestionSpan}s; null where it doesn't answer or not on the main
   * thread.
   */
  private static @Nullable CharSequence checkLocally(Context context, CharSequence text) {
    LocalChecker checker = localChecker;
    if (checker == null || Looper.myLooper() != Looper.getMainLooper()) {
      return null;
    }
    @Nullable Locale chosen = chosenLanguage();
    @Nullable Locale keyboard = chosen == null ? keyboardLocale(context) : null;
    @Nullable List<Misspelling> found;
    try {
      found = checker.check(text, keyboard);
    } catch (RuntimeException e) {
      LogUtils.e(TAG, "Local spell check failed: %s", e);
      return null;
    }
    if (found == null) {
      return null;
    }
    Spanned spanned = (text instanceof Spannable) ? (Spanned) text : new SpannableString(text);
    List<SpellingSuggestion> local = new ArrayList<>();
    for (Misspelling misspelling : found) {
      if (misspelling.start < 0
          || misspelling.end <= misspelling.start
          || misspelling.end > spanned.length()) {
        continue;
      }
      local.add(
          SpellingSuggestion.create(
              misspelling.start,
              misspelling.end,
              spanned.subSequence(misspelling.start, misspelling.end),
              new MisspellingSpan(context, misspelling)));
    }
    SuggestionSpan[] appSpans = spanned.getSpans(0, spanned.length(), SuggestionSpan.class);
    boolean appMarksLeftOut =
        leavesOutAppMarks(chosen != null ? chosen : keyboard, chosen != null, systemLocale());
    List<SpellingSuggestion> fromApp = new ArrayList<>();
    for (SuggestionSpan span : appSpans) {
      if (isAppSpanKept(span, appMarksLeftOut)) {
        fromApp.add(createSpellingSuggestion(spanned, span));
      }
    }
    return wrapSuggestionSpans(text, mergeSuggestions(fromApp, local));
  }

  /**
   * Returns {@link AccessibilityNodeInfoCompat}'s text whose misspelled words are wrapped around
   * {@link SuggestionSpan}s. Misspelled words and suggestions found out by the spell checker.
   */
  public static CharSequence getTextWithSuggestionSpans(
      Context context, AccessibilityNodeInfoCompat node) {
    return getTextWithSuggestionSpans(context, node.getText());
  }

  /** Dumps all {@link SuggestionSpan} within the given text. */
  public static void dumpSuggestionSpans(AccessibilityNodeInfoCompat node, CharSequence text) {
    // Reading the corrections of every misspelled word finds those not found yet.
    if (!LogUtils.shouldLog(Log.VERBOSE)) {
      return;
    }
    if (TextUtils.isEmpty(text) || !(text instanceof Spannable)) {
      LogUtils.v(TAG, "No SuggestionSpan.");
      return;
    }

    int cursorStartPosition = node.getTextSelectionStart();
    int cursorEndPosition = node.getTextSelectionEnd();
    LogUtils.v(TAG, "cursor position=[%d-%d]", cursorStartPosition, cursorEndPosition);
    Spanned spanned = (Spanned) text;
    SuggestionSpan[] suggestionSpans = spanned.getSpans(0, spanned.length(), SuggestionSpan.class);
    for (SuggestionSpan suggestionSpan : suggestionSpans) {
      int start = spanned.getSpanStart(suggestionSpan);
      int end = spanned.getSpanEnd(suggestionSpan);
      LogUtils.v(
          TAG,
          "%s[%d-%d] suggestion=%s",
          spanned.subSequence(start, end),
          start,
          end,
          Arrays.toString(suggestionSpan.getSuggestions()));
    }
  }

  /**
   * Returns a {@link CharSequence} whose misspelled words are wrapped around {@link
   * SuggestionSpan}s. Misspelled words and suggestions found out by the spell checker.
   */
  public static CharSequence getTextWithSuggestionSpans(Context context, CharSequence text) {
    return getTextWithSuggestionSpans(context, text, new SpellCheckingListener());
  }

  private static CharSequence getTextWithSuggestionSpans(
      Context context, CharSequence text, final SpellCheckingListener listener) {
    if (!enabled) {
      LogUtils.v(TAG, "Active spell check is disabled.");
      return text;
    }

    if (TextUtils.isEmpty(text)) {
      LogUtils.v(TAG, "Text is empty.");
      return new SpannableString("");
    }

    @Nullable CharSequence checkedLocally = checkLocally(context, text);
    if (checkedLocally != null) {
      return checkedLocally;
    }

    final SpellChecker spellChecker = new SpellChecker(context, text, listener, chosenLanguage());
    @Nullable Locale locale = spellChecker.locale;
    @Nullable CharSequence cached = resultCache.get(text, locale);
    if (cached != null) {
      LogUtils.v(TAG, "Get result from the cache.");
      return cached;
    }

    if (isSessionUnavailable()) {
      return text;
    }

    final AtomicReference<Looper> threadLooper = new AtomicReference<>();
    final Thread thread =
        new Thread(
            () -> {
              // Creates a looper to perform spell checker and wait for the result.
              Looper.prepare();
              threadLooper.set(Looper.myLooper());
              try {
                if (!spellChecker.perform()) {
                  LogUtils.e(TAG, "Fail to perform spell checker.");
                  return;
                }
                Looper.loop();
              } finally {
                spellChecker.close();
              }
            });
    thread.start();
    try {
      // Waits for the result.
      thread.join(SPELL_CHECKING_MAX_WAITING_TIME_MS);
    } catch (InterruptedException e) {
      LogUtils.e(TAG, "Fail to wait for the thread of spell checking.");
    }

    if (!spellChecker.listener.isFinished()) {
      LogUtils.e(TAG, "Spell checking timeout.");
      // Ends the thread, which closes the session.
      Looper looper = threadLooper.get();
      if (looper != null) {
        looper.quitSafely();
      }
      return text;
    }

    CharSequence result =
        wrapSuggestionSpansForAllMisspelledWords(
            context, text, spellChecker.listener.getResult(), spellChecker.appMarksLeftOut);
    updateCachedResult(result, locale);
    return result;
  }

  /**
   * As {@link #getTextWithSuggestionSpans(Context, CharSequence)}, but on the main thread, text that
   * has yet to be checked is returned as it is, and {@link #isChecking} until the spell checker has
   * answered or timed out.
   */
  public static CharSequence getTextWithSuggestionSpansWithoutWaiting(
      Context context, CharSequence text) {
    if (Looper.myLooper() == Looper.getMainLooper()) {
      if (!isChecking(text)) {
        checkInBackground(context, text, () -> {});
      }
      if (isChecking(text)) {
        return text;
      }
    }
    return getTextWithSuggestionSpans(context, text);
  }

  /** Whether {@code text} is being checked in the background. Call on the main thread. */
  public static boolean isChecking(@Nullable CharSequence text) {
    return backgroundCheck != null && TextUtils.equals(backgroundCheck.text, text);
  }

  /** Stops the check in the background and forgets the texts checked. Call on the main thread. */
  public static void shutdown() {
    cancelBackgroundCheck();
    resultCache.clear();
  }

  /**
   * Spell checks the text without waiting for the result. Runs {@code onChecked} on the main thread
   * once the result is in the cache, where {@link #getTextWithSuggestionSpans} finds it. A new check
   * cancels one still running, or continues it for the same text. {@code onChecked} doesn't run if the spell checker doesn't answer.
   * Call on the main thread.
   */
  public static void checkInBackground(Context context, CharSequence text, Runnable onChecked) {
    if (!enabled || TextUtils.isEmpty(text)) {
      onChecked.run();
      return;
    }
    // A local check answers at once; getTextWithSuggestionSpans checks again.
    if (localChecker != null && checkLocally(context, text) != null) {
      cancelBackgroundCheck();
      onChecked.run();
      return;
    }
    SpellCheckingListener listener = new SpellCheckingListener();
    SpellChecker check = new SpellChecker(context, text, listener, chosenLanguage());
    @Nullable Locale locale = check.locale;
    if (resultCache.get(text, locale) != null) {
      onChecked.run();
      return;
    }
    if (isChecking(text) && Objects.equals(backgroundCheck.locale, locale)) {
      backgroundCheck.onChecked = onChecked;
      return;
    }
    cancelBackgroundCheck();
    check.onChecked = onChecked;
    listener.onFinishedCallback =
        () -> {
          if (backgroundCheck != check) {
            return;
          }
          cancelBackgroundCheck();
          updateCachedResult(
              wrapSuggestionSpansForAllMisspelledWords(
                  context, text, listener.getResult(), check.appMarksLeftOut),
              locale);
          check.onChecked.run();
        };
    // The session answers on the looper of the thread that creates it, here the main thread.
    if (!check.perform()) {
      check.close();
      return;
    }
    backgroundCheck = check;
    mainHandler.postDelayed(backgroundCheckTimeout, BACKGROUND_CHECK_MAX_WAITING_TIME_MS);
  }

  /** Whether a session couldn't be created a short time ago, so none is tried yet. */
  @VisibleForTesting
  static boolean isSessionUnavailable() {
    return SystemClock.uptimeMillis() < noSessionUntilMs;
  }

  @VisibleForTesting
  static void resetSessionUnavailable() {
    noSessionUntilMs = 0;
  }

  private static void cancelBackgroundCheck() {
    mainHandler.removeCallbacks(backgroundCheckTimeout);
    if (backgroundCheck != null) {
      backgroundCheck.close();
      backgroundCheck = null;
    }
  }

  private void close() {
    if (session != null) {
      session.close();
      session = null;
    }
  }

  /**
   * Creates a spell checker session to get spelling suggestions. The session is asynchronous. The
   * result is able to obtain from the {@link SpellCheckingListener}.
   */
  @CanIgnoreReturnValue
  public boolean perform() {
    LogUtils.v(
        TAG,
        "Start a session for [%s] in %s",
        text,
        locale == null ? "the settings' language" : locale + (languageChosen ? ", chosen" : ""));
    if (TextUtils.isEmpty(text)) {
      LogUtils.e(TAG, "Spell checking in an empty text.");
      return false;
    }

    if (textServicesManager == null) {
      LogUtils.e(TAG, "TextServicesManager is null.");
      return false;
    }

    if (isSessionUnavailable()) {
      return false;
    }

    if (locale != null) {
      // Null if the spell checker has no subtype in the keyboard's language.
      session =
          textServicesManager.newSpellCheckerSession(
              /* bundle= */ null,
              locale,
              listener,
              /* referToSpellCheckerLanguageSettings= */ false);
    }
    // A language chosen in SandFly's settings isn't replaced by the spell checker settings' language.
    if (session == null && !languageChosen) {
      session =
          textServicesManager.newSpellCheckerSession(
              /* bundle= */ null,
              /* locale= */ null, // Refers to the spell checker language settings page.
              listener,
              /* referToSpellCheckerLanguageSettings= */ true);
    }
    if (session == null) {
      LogUtils.e(TAG, "Fail to create a SpellingCheckerSession.");
      noSessionUntilMs = SystemClock.uptimeMillis() + NO_SESSION_RETRY_DELAY_MS;
      return false;
    }

    // Results are returned via SpellCheckingListener.onGetSentenceSuggestions() asynchronously.
    session.getSentenceSuggestions(
        new TextInfo[] {new TextInfo(text.toString())}, MISSPELLED_WORD_SUGGESTIONS_MAX_NUM);
    return true;
  }

  private static List<SpellingSuggestion> mergeSuggestions(
      Context context,
      CharSequence text,
      ImmutableList<SentenceSuggestionsInfo> results,
      boolean appMarksLeftOut) {
    // Merges two suggestions list in order of misspelled words index.
    if (TextUtils.isEmpty(text)) {
      return ImmutableList.of();
    }

    Spanned spanned = (text instanceof Spannable) ? (Spanned) text : new SpannableString(text);

    // Converts the spelling checker results to a SpellingSuggestion list.
    List<SpellingSuggestion> suggestionsForSpellCheck = new ArrayList<>();
    if (!results.isEmpty()) {
      SentenceSuggestionsInfo sentenceSuggestionsInfo = null;
      // Since the spell checking session is created with only one sentence, so there is only one
      // SentenceSuggestionsInfo in results list.
      for (SentenceSuggestionsInfo info : results) {
        if (info != null) {
          sentenceSuggestionsInfo = info;
          break;
        }
      }

      if (sentenceSuggestionsInfo == null) {
        return ImmutableList.of();
      }

      int count = sentenceSuggestionsInfo.getSuggestionsCount();
      for (int i = 0; i < count; i++) {
        SuggestionsInfo suggestionsInfo = sentenceSuggestionsInfo.getSuggestionsInfoAt(i);
        int start = sentenceSuggestionsInfo.getOffsetAt(i);
        int end = start + sentenceSuggestionsInfo.getLengthAt(i);
        // The spell checker can return offsets for text that has since changed.
        if (start < 0 || end < start || end > spanned.length()) {
          continue;
        }
        @Nullable
        SpellingSuggestion spellingSuggestion =
            createSpellingSuggestion(
                context, suggestionsInfo, start, end, spanned.subSequence(start, end));
        if (spellingSuggestion == null) {
          continue;
        }
        suggestionsForSpellCheck.add(spellingSuggestion);
      }
    }

    // Converts the SuggestionSpan list which is from the node text to a SpellingSuggestion list.
    SuggestionSpan[] originalSuggestionSpans =
        spanned.getSpans(0, spanned.length(), SuggestionSpan.class);
    List<SpellingSuggestion> suggestionsForOriginalSuggestionSpan = new ArrayList<>();
    for (SuggestionSpan suggestionSpan : originalSuggestionSpans) {
      if (isAppSpanKept(suggestionSpan, appMarksLeftOut)) {
        suggestionsForOriginalSuggestionSpan.add(createSpellingSuggestion(spanned, suggestionSpan));
      }
    }

    return mergeSuggestions(suggestionsForOriginalSuggestionSpan, suggestionsForSpellCheck);
  }

  /** Merges two SpellingSuggestion lists and sorts by the start index. */
  private static List<SpellingSuggestion> mergeSuggestions(
      List<SpellingSuggestion> list1, List<SpellingSuggestion> list2) {
    List<SpellingSuggestion> spellingSuggestions = new ArrayList<>();
    int index1 = 0;
    int index2 = 0;
    int count1 = list1.size();
    int count2 = list2.size();
    while (index1 < count1 && index2 < count2) {
      SpellingSuggestion spellingSuggestion1 = list1.get(index1);
      SpellingSuggestion spellingSuggestion2 = list2.get(index2);
      if (spellingSuggestion1.ahead(spellingSuggestion2)) {
        spellingSuggestions.add(spellingSuggestion1);
        index1++;
      } else if (spellingSuggestion1.contain(spellingSuggestion2)
          || spellingSuggestion1.isMisspelledWordEqual(spellingSuggestion2)) {
        spellingSuggestions.add(spellingSuggestion1);
        index1++;
        // spellingSuggestion2 is inside of or equal spellingSuggestion1, so it can be skipped.
        index2++;
      } else if (spellingSuggestion2.contain(spellingSuggestion1)) {
        spellingSuggestions.add(spellingSuggestion2);
        index2++;
        // spellingSuggestion1 is inside of spellingSuggestion2, so it can be skipped.
        index1++;
      } else {
        // spellingSuggestion2 is ahead of spellingSuggestion1.
        spellingSuggestions.add(spellingSuggestion2);
        index2++;
      }
    }

    // Adds remaining items to the new list.
    while (index1 < count1) {
      spellingSuggestions.add(list1.get(index1));
      index1++;
    }
    while (index2 < count2) {
      spellingSuggestions.add(list2.get(index2));
      index2++;
    }
    return spellingSuggestions;
  }

  private static CharSequence wrapSuggestionSpans(
      CharSequence text, List<SpellingSuggestion> spellingSuggestions) {
    if (TextUtils.isEmpty(text)) {
      return text;
    }

    SpannableString spannableString = new SpannableString(text.toString());
    for (SpellingSuggestion suggestion : spellingSuggestions) {
      spannableString.setSpan(
          suggestion.suggestionSpan(),
          suggestion.start(),
          suggestion.end(),
          Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
      // Without the corrections, which a local check finds only when they are read.
      LogUtils.v(TAG, "Misspelled [%d-%d]", suggestion.start(), suggestion.end());
    }
    return spannableString;
  }

  @VisibleForTesting
  static CharSequence wrapSuggestionSpansForAllMisspelledWords(
      Context context,
      CharSequence text,
      ImmutableList<SentenceSuggestionsInfo> sentenceSuggestionsInfos) {
    return wrapSuggestionSpansForAllMisspelledWords(
        context, text, sentenceSuggestionsInfos, /* appMarksLeftOut= */ false);
  }

  /**
   * {@code text} with the misspelled words of {@code sentenceSuggestionsInfos} and those the app
   * marked, without the app's misspelled words where {@code appMarksLeftOut}.
   */
  @VisibleForTesting
  static CharSequence wrapSuggestionSpansForAllMisspelledWords(
      Context context,
      CharSequence text,
      ImmutableList<SentenceSuggestionsInfo> sentenceSuggestionsInfos,
      boolean appMarksLeftOut) {
    return wrapSuggestionSpans(
        text, mergeSuggestions(context, text, sentenceSuggestionsInfos, appMarksLeftOut));
  }

  @Nullable
  private static SpellingSuggestion createSpellingSuggestion(
      Context context,
      SuggestionsInfo suggestionsInfo,
      int suggestionSpanStartIndex,
      int suggestionEndIndex,
      CharSequence misspelledWord) {
    int suggestionType = getSuggestionType(suggestionsInfo);
    if (suggestionType == FLAG_UNKNOWN_RESULT) {
      return null;
    }
    return SpellingSuggestion.create(
        suggestionSpanStartIndex,
        suggestionEndIndex,
        misspelledWord,
        suggestionsInfoToSuggestionSpan(context, suggestionsInfo, suggestionType));
  }

  private static SpellingSuggestion createSpellingSuggestion(
      Spanned text, SuggestionSpan suggestionSpan) {
    int start = text.getSpanStart(suggestionSpan);
    int end = text.getSpanEnd(suggestionSpan);
    return SpellingSuggestion.create(start, end, text.subSequence(start, end), suggestionSpan);
  }

  private static SuggestionSpan suggestionsInfoToSuggestionSpan(
      Context context, SuggestionsInfo suggestionsInfo, int flag) {
    int count = suggestionsInfo.getSuggestionsCount();
    if (count <= 0) {
      return new SuggestionSpan(context, new String[0], flag);
    }
    String[] suggestions = new String[count];
    for (int i = 0; i < count; i++) {
      suggestions[i] = suggestionsInfo.getSuggestionAt(i);
    }
    return new SuggestionSpan(context, suggestions, flag);
  }

  /**
   * Returns whether a word is misspelled or a grammar error, or {@link #FLAG_UNKNOWN_RESULT} for
   * neither. As in Android's text fields, only a word not in the dictionary that looks like a typo
   * or a grammar error is one. Recommended suggestions alone, which spell checkers can give for a
   * word in the dictionary, don't make it one.
   */
  @VisibleForTesting
  static int getSuggestionType(SuggestionsInfo suggestionsInfo) {
    int attribute = suggestionsInfo.getSuggestionsAttributes();
    if ((attribute & RESULT_ATTR_IN_THE_DICTIONARY) != 0) {
      return FLAG_UNKNOWN_RESULT;
    } else if ((attribute & RESULT_ATTR_LOOKS_LIKE_TYPO) != 0) {
      return FLAG_MISSPELLED;
    } else if ((attribute & RESULT_ATTR_LOOKS_LIKE_GRAMMAR_ERROR) != 0) {
      return FLAG_GRAMMAR_ERROR;
    }
    return FLAG_UNKNOWN_RESULT;
  }

  @VisibleForTesting
  static void updateCachedResult(
      CharSequence textWithSuggestionSpans, @Nullable Locale locale) {
    resultCache.put(textWithSuggestionSpans, locale);
  }

  @VisibleForTesting
  static @Nullable CharSequence getCachedResult(CharSequence text, @Nullable Locale locale) {
    return resultCache.get(text, locale);
  }

  /**
   * A callback to obtain spelling suggestions from the {@link
   * android.service.textservice.SpellCheckerService}
   */
  @VisibleForTesting
  static class SpellCheckingListener implements SpellCheckerSessionListener {

    // Do not set the text directly. Sets text text via setText() to ensure it's spannable.
    private ImmutableList<SentenceSuggestionsInfo> results = ImmutableList.of();
    private boolean isFinished;
    private @Nullable Runnable onFinishedCallback;

    public SpellCheckingListener() {}

    /**
     * Invoked when the spell checking is finished.
     *
     * @param results misspelled errors and suggestions..
     */
    public void onFinished(ImmutableList<SentenceSuggestionsInfo> results) {
      setResult(results);
      isFinished = true;

      Looper looper = Looper.myLooper();
      // Quits the looper to finish waiting for the result.
      if (looper != null && looper != Looper.getMainLooper()) {
        looper.quitSafely();
      }
      if (onFinishedCallback != null) {
        onFinishedCallback.run();
      }
    }

    @Override
    public void onGetSuggestions(SuggestionsInfo[] results) {}

    @Override
    public void onGetSentenceSuggestions(SentenceSuggestionsInfo[] results) {
      LogUtils.v(TAG, "onGetSentenceSuggestions");
      SentenceSuggestionsInfo[] filteredResults =
          results == null
              ? null
              : Arrays.stream(results)
                  .filter(Objects::nonNull)
                  .toArray(SentenceSuggestionsInfo[]::new);
      if (filteredResults == null || filteredResults.length == 0) {
        onFinished(ImmutableList.of());
        return;
      }
      dumpSuggestionsInfos(filteredResults);
      onFinished(ImmutableList.copyOf(filteredResults));
    }

    private void setResult(ImmutableList<SentenceSuggestionsInfo> results) {
      this.results = results;
    }

    @VisibleForTesting
    ImmutableList<SentenceSuggestionsInfo> getResult() {
      return results;
    }

    @VisibleForTesting
    boolean isFinished() {
      return isFinished;
    }

    private static void dumpSuggestionsInfos(SentenceSuggestionsInfo[] results) {
      if (!LogUtils.shouldLog(Log.VERBOSE)) {
        return;
      }
      for (SentenceSuggestionsInfo sentenceSuggestionsInfo : results) {
        LogUtils.v(TAG, "getSuggestionsCount=%d", sentenceSuggestionsInfo.getSuggestionsCount());
        for (int i = 0; i < sentenceSuggestionsInfo.getSuggestionsCount(); i++) {
          SuggestionsInfo suggestionsInfo = sentenceSuggestionsInfo.getSuggestionsInfoAt(i);
          if ((suggestionsInfo.getSuggestionsAttributes() & RESULT_ATTR_IN_THE_DICTIONARY) != 0) {
            continue;
          }
          StringBuilder suggestions = new StringBuilder("suggestions=");
          for (int j = 0; j < suggestionsInfo.getSuggestionsCount(); j++) {
            suggestions.append(suggestionsInfo.getSuggestionAt(j));
            suggestions.append("/");
          }
          LogUtils.v(
              TAG,
              "suggestionInfo[%d] start=%d length=%d flag=%s suggestions=%s",
              i,
              sentenceSuggestionsInfo.getOffsetAt(i),
              sentenceSuggestionsInfo.getLengthAt(i),
              suggestionsAttributeToString(suggestionsInfo.getSuggestionsAttributes()),
              suggestions);
        }
      }
    }

    private static String suggestionsAttributeToString(int attribute) {
      StringBuilder builder = new StringBuilder();
      if ((attribute & RESULT_ATTR_LOOKS_LIKE_TYPO) != 0) {
        builder.append("RESULT_ATTR_LOOKS_LIKE_TYPO/");
      }
      if ((attribute & RESULT_ATTR_HAS_RECOMMENDED_SUGGESTIONS) != 0) {
        builder.append("RESULT_ATTR_HAS_RECOMMENDED_SUGGESTIONS/");
      }
      if ((attribute & RESULT_ATTR_LOOKS_LIKE_GRAMMAR_ERROR) != 0) {
        builder.append("RESULT_ATTR_LOOKS_LIKE_GRAMMAR_ERROR/");
      }
      return builder.toString();
    }
  }

  /** A wrapper of {@link SuggestionSpan}. */
  @AutoValue
  public abstract static class SpellingSuggestion {
    public abstract int start();

    public abstract int end();

    public abstract CharSequence misspelledWord();

    public abstract SuggestionSpan suggestionSpan();

    public static SpellingSuggestion create(
        int start, int end, CharSequence misspelledWord, SuggestionSpan suggestionSpan) {
      return new AutoValue_SpellChecker_SpellingSuggestion(
          start, end, misspelledWord, suggestionSpan);
    }

    /**
     * Returns true if index of the given {@link SpellingSuggestion} is in front of this
     * suggestions.
     */
    private boolean ahead(SpellingSuggestion spellingSuggestion) {
      return (start() < spellingSuggestion.start()) && (end() < spellingSuggestion.end());
    }

    /**
     * Returns true if the misspelled words of the given {@link SpellingSuggestion} is part of the
     * misspelled words.
     */
    private boolean contain(SpellingSuggestion spellingSuggestion) {
      return ((start() < spellingSuggestion.start()) && (end() > spellingSuggestion.end()))
          || ((start() == spellingSuggestion.start()) && (end() > spellingSuggestion.end()))
          || ((start() < spellingSuggestion.start()) && (end() == spellingSuggestion.end()));
    }

    private boolean isMisspelledWordEqual(SpellingSuggestion spellingSuggestion) {
      return (start() == spellingSuggestion.start()) && (end() == spellingSuggestion.end());
    }

    @Override
    public final @NonNull String toString() {
      return String.format(
          Locale.getDefault(),
          "[%d-%d][%s][flag=%s][suggestion=%s]",
          start(),
          end(),
          misspelledWord(),
          getSuggestionFlag(suggestionSpan().getFlags()),
          Arrays.toString(suggestionSpan().getSuggestions()));
    }

    private static String getSuggestionFlag(int attribute) {
      StringBuilder flags = new StringBuilder();
      if ((attribute & FLAG_MISSPELLED) != 0) {
        flags.append("FLAG_MISSPELLED/");
      }
      if ((attribute & FLAG_AUTO_CORRECTION) != 0) {
        flags.append("FLAG_AUTO_CORRECTION/");
      }
      if ((attribute & FLAG_GRAMMAR_ERROR) != 0) {
        flags.append("FLAG_GRAMMAR_ERROR/");
      }
      return flags.toString();
    }
  }

  /**
   * The results of the spell checker for the last texts checked. The latest one is kept whatever its
   * length, as it is read right after the check.
   */
  private static class Cache {

    private static class Result {
      /**
       * Typo or grammar errors in the text found by the spell checker are wrapped around {@link
       * SuggestionSpan}s.
       */
      private final CharSequence textWithSuggestionSpans;

      /** The keyboard language the result is in, or null for the spell checker settings'. */
      @Nullable private final Locale locale;

      private Result(CharSequence textWithSuggestionSpans, @Nullable Locale locale) {
        this.textWithSuggestionSpans = textWithSuggestionSpans;
        this.locale = locale;
      }
    }

    /** The result used last comes last. */
    private final ArrayList<Result> results = new ArrayList<>();

    private int characters;

    private Cache() {}

    private synchronized @Nullable CharSequence get(CharSequence text, @Nullable Locale locale) {
      for (int i = results.size() - 1; i >= 0; i--) {
        Result result = results.get(i);
        if (TextUtils.equals(result.textWithSuggestionSpans, text)
            && Objects.equals(result.locale, locale)) {
          results.remove(i);
          results.add(result);
          return result.textWithSuggestionSpans;
        }
      }
      return null;
    }

    private synchronized void put(CharSequence textWithSuggestionSpans, @Nullable Locale locale) {
      if (TextUtils.isEmpty(textWithSuggestionSpans)) {
        return;
      }
      if (get(textWithSuggestionSpans, locale) != null) {
        // Now the last one.
        remove(results.size() - 1);
      }
      results.add(new Result(textWithSuggestionSpans, locale));
      characters += textWithSuggestionSpans.length();
      while (results.size() > 1
          && (results.size() > MAX_CACHED_TEXTS || characters > MAX_CACHED_CHARACTERS)) {
        remove(0);
      }
    }

    private void remove(int index) {
      characters -= results.remove(index).textWithSuggestionSpans.length();
    }

    private synchronized void clear() {
      results.clear();
      characters = 0;
    }
  }
}
