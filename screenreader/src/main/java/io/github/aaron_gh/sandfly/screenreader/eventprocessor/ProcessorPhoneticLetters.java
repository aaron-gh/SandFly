/*
 * Copyright (C) 2015 The Android Open Source Project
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

package io.github.aaron_gh.sandfly.screenreader.eventprocessor;

import static android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE;
import static androidx.core.view.accessibility.AccessibilityWindowInfoCompat.TYPE_INPUT_METHOD;
import static io.github.aaron_gh.sandfly.screenreader.Feedback.HINT;
import static java.nio.charset.StandardCharsets.UTF_8;

import android.content.Context;
import android.os.SystemClock;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.style.LocaleSpan;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import androidx.annotation.VisibleForTesting;
import androidx.annotation.Nullable;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.Feedback;
import io.github.aaron_gh.sandfly.screenreader.Pipeline;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.compositor.CompositorUtils;
import io.github.aaron_gh.sandfly.screenreader.compositor.GlobalVariables;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventListener;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityWindowInfoUtils;
import io.github.aaron_gh.sandfly.utils.LocaleUtils;
import io.github.aaron_gh.sandfly.utils.PackageManagerUtils;
import io.github.aaron_gh.sandfly.utils.Performance.EventId;
import io.github.aaron_gh.sandfly.utils.Role;
import io.github.aaron_gh.sandfly.utils.SpannableUtils;
import io.github.aaron_gh.sandfly.utils.output.CapitalLetterSpan;
import io.github.aaron_gh.sandfly.utils.output.FeedbackItem;
import io.github.aaron_gh.sandfly.utils.output.LanguageSwitch;
import io.github.aaron_gh.sandfly.utils.output.SpeechController;
import io.github.aaron_gh.sandfly.utils.output.SpeechController.SpeakOptions;
import io.github.aaron_gh.sandfly.utils.output.SpeechControllerImpl;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Manages phonetic letters. If the user waits on a key or selected character, the word from the
 * phonetic alphabet that represents it. This class currently is a mix of event-interpreter and
 * feedback-mapper.
 */
public class ProcessorPhoneticLetters implements AccessibilityEventListener {

  private static final String TAG = "ProcPhoneticLetters";

  /** Timeout before reading a phonetic letter. */
  private static final int DELAY_READING_PHONETIC_LETTER = 250;

  /** How long after a cursor move made here the app's selection event for it may arrive. */
  private static final int OWN_CURSOR_ECHO_MS = 400;

  private static final String FALLBACK_LOCALE = "en-US";
  private static final int MASK_EVENT_CANCEL_PHONETIC_LETTERS =
      ~(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
          | AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED
          | AccessibilityEvent.TYPE_VIEW_LONG_CLICKED
          | AccessibilityEvent.TYPE_VIEW_HOVER_ENTER
          | AccessibilityEvent.TYPE_ANNOUNCEMENT
          // When gesture detection occurs in TalkBack, the events dispatch order is different than
          // when gestures are detected by the framework. When gestures are detected in TalkBack,
          // the TYPE_TOUCH_INTERACTION_END comes after the onGesture; that's why the phonetic hints
          // are interrupted. We put the TYPE_TOUCH_INTERACTION_END event in here so that the
          // phonetic letter won't be interrupted.
          | AccessibilityEvent.TYPE_TOUCH_INTERACTION_END
          |
          // Do not cancel phonetic letter feedback for TYPE_WINDOWS_CHANGED event.
          // In other use cases, windows change are fired with other types of
          // events (e.g. TYPE_WINDOW_STATE_CHANGED, touch interaction on screen, etc.).
          // We could add TYPE_WINDOWS_CHANGED here as an exemption.
          AccessibilityEvent.TYPE_WINDOWS_CHANGED);

  /** Event types that are handled by ProcessorPhoneticLetters. */
  private static final int MASK_EVENTS_HANDLED_BY_PROCESSOR_PHONETIC_LETTERS =
      MASK_EVENT_CANCEL_PHONETIC_LETTERS
          | AccessibilityEvent.TYPE_VIEW_TEXT_TRAVERSED_AT_MOVEMENT_GRANULARITY;

  private static final int MASK_POTENTIAL_KEYBOARD_EVENTS =
      AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED | AccessibilityEvent.TYPE_VIEW_HOVER_ENTER;

  private final SandFlyService service;

  /** Callback to return generated feedback to pipeline. */
  private Pipeline.FeedbackReturner pipeline;

  // Maps Language -> letter -> Phonetic letter.
  private final Map<String, Map<String, String>> phoneticLetters = new HashMap<>();

  private final GlobalVariables globalVariables;

  /**
   * When the phonetic letter posted for an event is due, in {@link SystemClock#uptimeMillis}, or 0
   * when none is posted, so that a problem report shows what cancelled one.
   */
  private long pendingUntil = 0;

  /** Until when a text selection event is the echo of a cursor move made here, or 0. */
  private long ownCursorEchoUntil = 0;
  private @Nullable AccessibilityNodeInfoCompat ownCursorEchoNode;

  public ProcessorPhoneticLetters(SandFlyService service, GlobalVariables globalVariables) {
    this.service = service;
    this.globalVariables = globalVariables;
  }

  public void setPipeline(Pipeline.FeedbackReturner pipeline) {
    this.pipeline = pipeline;
  }

  @Override
  public int getEventTypes() {
    return MASK_EVENTS_HANDLED_BY_PROCESSOR_PHONETIC_LETTERS;
  }

  @Override
  public void onAccessibilityEvent(AccessibilityEvent event, EventId eventId) {
    if (shouldCancelPhoneticLetter(event) && !isOwnCursorEcho(event)) {
      // The pending phonetic letter should be interrupted when receiving event
      // TYPE_GESTURE_DETECTION_START. Since the system wouldn't sent this event when using TalkBack
      // gesture detection, SandFlyService needs to notify it manually.
      if (pendingUntil != 0 && SystemClock.uptimeMillis() < pendingUntil) {
        Log.i(
            TAG,
            "Phonetic letter cancelled by "
                + AccessibilityEventUtils.typeToString(event.getEventType())
                + " from "
                + event.getPackageName());
      }
      pendingUntil = 0;
      cancelPhoneticLetter(eventId);
    }

    // In place of the letter, the compositor says what getPhoneticInPlaceOfLetter returns.
    if (!globalVariables.getSpeakPhoneticLettersEnabled(/* typing= */ false)
        || globalVariables.getPhoneticLetterTakesPlaceOfLetter(/* typing= */ false)) {
      return;
    }

    if (AccessibilityEventUtils.isCharacterTraversalEvent(event)) {
      processTraversalEvent(event, eventId);
    }
  }

  /**
   * Returns the spelling for the given {@code event} if it corresponds to an accessibility-focus
   * change on an on-screen keyboard.
   *
   * <p>If phonetic spelling when typing is turned off in the settings, or it is a password input
   * field, it will return nothing.
   */
  public Optional<CharSequence> getPhoneticLetterForKeyboardFocusEvent(AccessibilityEvent event) {
    if (globalVariables == null
        || !globalVariables.getSpeakPhoneticLettersEnabled(/* typing= */ true)
        || !isKeyboardEvent(event)) {
      return Optional.empty();
    }

    final CharSequence text = AccessibilityEventUtils.getEventTextOrDescription(event);
    if (TextUtils.isEmpty(text)) {
      return Optional.empty();
    }

    String localeString = null;
    // For new version of Gboard, contentDescription of the node is wrapped in the locale of the
    // IME.
    if (text instanceof Spannable) {
      Spannable spannable = (Spannable) text;
      LocaleSpan[] spans = spannable.getSpans(0, text.length(), LocaleSpan.class);
      for (LocaleSpan span : spans) {
        // Quit the loop when a LocaleSpan is detected. We expect just one LocaleSpan.
        localeString = span.getLocale().toLanguageTag();
        break;
      }
    }
    // Use system locale as the fallback option.
    if (localeString == null) {
      localeString = Locale.getDefault().toLanguageTag();
    }

    return Optional.ofNullable(getPhoneticLetter(localeString, text.toString()));
  }

  private boolean isKeyboardEvent(AccessibilityEvent event) {
    if ((event.getEventType() & MASK_POTENTIAL_KEYBOARD_EVENTS) == 0) {
      return false;
    }

    // For platform since lollipop, check that the current window is an
    // Input Method.
    final AccessibilityNodeInfo source = AccessibilityEventUtils.getSource(event);
    AccessibilityWindowInfo window = AccessibilityNodeInfoUtils.getWindow(source);
    return (AccessibilityWindowInfoUtils.getType(window) == TYPE_INPUT_METHOD);
  }

  /** Handle an event that indicates a text is being traversed at character granularity. */
  private void processTraversalEvent(AccessibilityEvent event, EventId eventId) {
    CharSequence text = null;
    if (Role.getSourceRole(event) == Role.ROLE_EDIT_TEXT) {
      text = AccessibilityEventUtils.getEventAggregateText(event);
    }
    if (TextUtils.isEmpty(text)) {
      // The logic of getting text from source node needs to be synced with that defined in {@link
      // TextEventInterpreter#interpretSelectionChange} for character-granularity tranversal.
      @Nullable AccessibilityNodeInfoCompat sourceNode =
          AccessibilityEventUtils.sourceCompat(event);
      text = AccessibilityNodeInfoUtils.getNodeText(sourceNode);
      if (TextUtils.isEmpty(text)) {
        Log.i(TAG, "Phonetic letter: traversal event with no text from " + event.getPackageName());
        return;
      }
    }

    String letter;
    if ((event.getAction() == AccessibilityNodeInfoCompat.ACTION_NEXT_AT_MOVEMENT_GRANULARITY
            || event.getAction()
                == AccessibilityNodeInfoCompat.ACTION_PREVIOUS_AT_MOVEMENT_GRANULARITY)
        && event.getFromIndex() >= 0
        && event.getFromIndex() < text.length()) {
      letter = String.valueOf(text.charAt(event.getFromIndex()));
    } else {
      Log.i(
          TAG,
          "Phonetic letter: traversal event index "
              + event.getFromIndex()
              + " outside text of length "
              + text.length()
              + " from "
              + event.getPackageName());
      return;
    }
    speakPhoneticLetterForTraversedText(
        TextUtils.equals(event.getPackageName(), PackageManagerUtils.SANDFLY_PACKAGE),
        letter,
        eventId);
  }

  public void speakPhoneticLetterForTraversedText(
      boolean isSandFlyPackage, String letter, EventId eventId) {
    // In place of the letter, GranularityTraversal says what getPhoneticInPlaceOfLetter returns.
    if (!globalVariables.getSpeakPhoneticLettersEnabled(/* typing= */ false)
        || globalVariables.getPhoneticLetterTakesPlaceOfLetter(/* typing= */ false)) {
      return;
    }
    CharSequence phoneticLetter = getTraversedPhoneticLetter(isSandFlyPackage, letter);
    if (phoneticLetter != null) {
      postPhoneticLetterRunnable(phoneticLetter, eventId);
      pendingUntil = SystemClock.uptimeMillis() + DELAY_READING_PHONETIC_LETTER;
    } else if (!letter.isEmpty() && !Character.isWhitespace(letter.codePointAt(0))) {
      Log.i(
          TAG,
          "No phonetic letter for U+"
              + Integer.toHexString(letter.codePointAt(0)).toUpperCase(Locale.ROOT)
              + " in "
              + traversalLocale(isSandFlyPackage));
    }
  }

  /**
   * Returns what to say in place of a letter that the user moved over by character, typed, or
   * deleted, when they chose to hear the letter and its phonetic word together, or the word alone.
   * For a capital letter, it has the capital letter feedback that the user chose. {@code typing}
   * picks the setting for letters typed or deleted over the one for letters reviewed.
   */
  public Optional<CharSequence> getPhoneticInPlaceOfLetter(
      boolean isSandFlyPackage, @Nullable CharSequence letter, boolean typing) {
    if (!globalVariables.getPhoneticLetterTakesPlaceOfLetter(typing) || TextUtils.isEmpty(letter)) {
      return Optional.empty();
    }
    return inPlaceOf(
        letter, getTraversedPhoneticLetter(isSandFlyPackage, letter.toString()), typing);
  }

  /**
   * Returns what to say for {@code text}, just selected or deselected, {@code refined} for speech. A
   * single character has the capital letter feedback that it has when moved over, and, selected
   * {@code byCharacter}, its phonetic word, like {@link #getPhoneticInPlaceOfLetter}.
   */
  public CharSequence getSelectionSpeech(
      boolean isSandFlyPackage,
      @Nullable CharSequence text,
      CharSequence refined,
      boolean byCharacter) {
    if (byCharacter) {
      Optional<CharSequence> phonetic =
          getPhoneticInPlaceOfLetter(isSandFlyPackage, text, /* typing= */ false);
      if (phonetic.isPresent()) {
        return phonetic.get();
      }
    }
    return withCapitalLetterFeedback(
        service,
        refined,
        globalVariables.getGlobalSayCapital(),
        globalVariables.getCapitalLetterFeedback());
  }

  /**
   * Returns {@code text} with "capital" before it, or marked for the pitch or sound of {@code
   * capitalFeedback}, if it is one capital letter that more is said after, such as "selected".
   */
  @VisibleForTesting
  static CharSequence withCapitalLetterFeedback(
      Context context, CharSequence text, boolean sayCapital, int capitalFeedback) {
    if (sayCapital) {
      return CompositorUtils.prependCapital(text, context);
    }
    if ((capitalFeedback != SpeechControllerImpl.CAPITAL_LETTERS_TYPE_PITCH
            && capitalFeedback != SpeechControllerImpl.CAPITAL_LETTERS_TYPE_SOUND_FEEDBACK)
        || text.length() != 1
        || !Character.isUpperCase(text.charAt(0))) {
      return text;
    }
    SpannableString marked = new SpannableString(text);
    marked.setSpan(new CapitalLetterSpan(), 0, 1, SPAN_EXCLUSIVE_EXCLUSIVE);
    return marked;
  }

  /**
   * Returns what to say for {@code letter} when spelling the last spoken phrase, or {@code null} to
   * say the letter.
   */
  public @Nullable CharSequence getPhoneticForSpelling(CharSequence letter) {
    return getPhoneticInPlaceOfLetter(/* isSandFlyPackage= */ false, letter, /* typing= */ false)
        .orElse(null);
  }

  /**
   * Returns what to say in place of the on-screen keyboard key that {@code event} focuses, like
   * {@link #getPhoneticInPlaceOfLetter}.
   */
  public Optional<CharSequence> getPhoneticInPlaceOfKeyboardKey(AccessibilityEvent event) {
    if (!globalVariables.getPhoneticLetterTakesPlaceOfLetter(/* typing= */ true)) {
      return Optional.empty();
    }
    Optional<CharSequence> word = getPhoneticLetterForKeyboardFocusEvent(event);
    if (!word.isPresent()) {
      return Optional.empty();
    }
    return inPlaceOf(
        AccessibilityEventUtils.getEventTextOrDescription(event), word.get(), /* typing= */ true);
  }

  /**
   * Returns {@code letter} and {@code word} together, as in "h hotel", or {@code word} alone, as
   * the user chose for typing or reviewing, with the feedback that {@code letter} would have if it
   * is a capital letter: "capital" before the letter or word, or the pitch or sound for all of it.
   */
  private Optional<CharSequence> inPlaceOf(
      @Nullable CharSequence letter, @Nullable CharSequence word, boolean typing) {
    if (TextUtils.isEmpty(word)) {
      return Optional.empty();
    }
    boolean withLetter =
        !globalVariables.getSpeakPhoneticLetterInsteadOfLetter(typing) && letter != null;
    boolean isCapital =
        letter != null
            && TextUtils.getTrimmedLength(letter) == 1
            && Character.isUpperCase(letter.toString().trim().charAt(0));
    int capitalFeedback = isCapital ? globalVariables.getCapitalLetterFeedback() : -1;

    // "capital" goes before the letter, or before the word if the letter isn't said.
    CharSequence first = withLetter ? letter : word;
    if (capitalFeedback == SpeechControllerImpl.CAPITAL_LETTERS_TYPE_SPEAK_CAP) {
      first =
          SpannableUtils.getSpannedFormattedString(
              service.getString(R.string.template_capital_letter), first);
    }
    SpannableStringBuilder spoken = new SpannableStringBuilder(first);
    if (withLetter) {
      spoken.append(' ').append(word);
    }
    if (capitalFeedback == SpeechControllerImpl.CAPITAL_LETTERS_TYPE_PITCH
        || capitalFeedback == SpeechControllerImpl.CAPITAL_LETTERS_TYPE_SOUND_FEEDBACK) {
      spoken.setSpan(new CapitalLetterSpan(), 0, spoken.length(), SPAN_EXCLUSIVE_EXCLUSIVE);
    }
    return Optional.of(spoken);
  }

  /**
   * Returns the phonetic word for a letter that the user moved over, typed or deleted: in the
   * language picked with the language switcher, or the system language for SandFly's own text or
   * when none is picked, else in the language the letter is spoken in, such as Japanese for kana
   * with a system language that has no phonetic words for them.
   */
  private @Nullable CharSequence getTraversedPhoneticLetter(
      boolean isSandFlyPackage, String letter) {
    return getPhoneticLetterWithMap(
        Arrays.asList(
            traversalLocale(isSandFlyPackage),
            LanguageSwitch.spokenLanguageOf(letter).toLanguageTag()),
        letter,
        this::getPhoneticLetterMap);
  }

  /**
   * Returns the locale of text that the user moves through: the one the user picked with the
   * language switcher, except for Backtalk's own text, which is always in the system language.
   */
  private String traversalLocale(boolean isSandFlyPackage) {
    if (isSandFlyPackage || service.getUserPreferredLocale() == null) {
      return Locale.getDefault().toLanguageTag();
    }
    return service.getUserPreferredLocale().toLanguageTag();
  }

  public String getPhoneticText(CharSequence text) {
    if (TextUtils.isEmpty(text)) {
      return "";
    }

    List<String> resultList = new ArrayList<>();
    String localeString = Locale.getDefault().toLanguageTag();
    final String colon = ": ";

    for (int i = 0; i < text.length(); i++) {
      String letterString = String.valueOf(text.charAt(i));
      if (letterString.isEmpty()) {
        continue;
      }

      CharSequence phoneticLetter = getPhoneticLetter(localeString, letterString);

      if (phoneticLetter != null) {
        // A colon symbol to separate the letter and its corresponding phonetic word if the word
        // exists.
        letterString = letterString.concat(colon);
        letterString = letterString.concat(phoneticLetter.toString());
      }
      resultList.add(letterString);
    }

    return resultList.isEmpty() ? "" : String.join(", ", resultList);
  }

  /**
   * Normalizes a BCP-47 locale tag to the key of the phonetic letters JSON node to look up.
   *
   * <p>Chinese locale tags come in many forms (zh, zh-Hans, zh-Hant-TW, zh-SG, ...), but the JSON
   * only has zh, zh-CN and zh-TW nodes, and LocaleUtils.parseLocaleString does not handle script
   * subtags (see the TODO there), so the subtags are inspected directly: simplified variants
   * (script Hans, or region CN or SG) resolve to zh-CN, and traditional variants (script Hant, or
   * region TW, HK or MO) resolve to zh-TW, with the script taking priority over the region. Any
   * other locale tag is returned unchanged.
   */
  @VisibleForTesting
  static String normalizePhoneticLocale(String locale) {
    String[] subtags = locale.split("-", 3);
    if (!"zh".equalsIgnoreCase(subtags[0])) {
      return locale;
    }
    String script = null;
    String region = null;
    for (int i = 1; i < subtags.length; i++) {
      if (subtags[i].length() == 1) {
        // Singleton subtag such as x- or u-: everything after it is extension or private-use
        // data, not a script or region subtag.
        break;
      }
      if (subtags[i].length() == 4) {
        script = subtags[i];
      } else if (subtags[i].length() == 2) {
        region = subtags[i];
      }
    }
    if ("Hans".equalsIgnoreCase(script)) {
      return "zh-CN";
    }
    if ("Hant".equalsIgnoreCase(script)) {
      return "zh-TW";
    }
    if ("CN".equalsIgnoreCase(region) || "SG".equalsIgnoreCase(region)) {
      return "zh-CN";
    }
    if ("TW".equalsIgnoreCase(region)
        || "HK".equalsIgnoreCase(region)
        || "MO".equalsIgnoreCase(region)) {
      return "zh-TW";
    }
    return "zh";
  }

  // Map a character to a phonetic letter. If the locale cannot be parsed, falls back to english.
  private @Nullable CharSequence getPhoneticLetter(String locale, String letter) {
    return getPhoneticLetterWithMap(locale, letter, this::getPhoneticLetterMap);
  }

  /**
   * Map a character to a phonetic letter, using {@code phoneticLetterMap} to get the letter
   * descriptions for a locale node. Apart from the loader this is a pure function, so tests can
   * supply real or stubbed letter maps.
   *
   * <p>The locale is normalized first (Chinese script/region variants collapse to the zh-CN /
   * zh-TW / zh nodes), and the normalized tag only decides which JSON node is read and drives the
   * base-language fallback. The lowercasing locale and the {@link LocaleSpan} attached to the
   * result come from the original tag, so users of variants that share a node (such as zh-HK or
   * zh-SG) still get the utterance spoken with their own voice.
   */
  @VisibleForTesting
  static @Nullable CharSequence getPhoneticLetterWithMap(
      String locale, String letter, Function<String, Map<String, String>> phoneticLetterMap) {
    return getPhoneticLetterWithMap(Arrays.asList(locale), letter, phoneticLetterMap);
  }

  /**
   * Maps a character to a phonetic letter in the first of {@code locales} that has one, as {@link
   * #getPhoneticLetterWithMap(String, String, Function)} does for one locale, marked with that
   * locale. English is tried after all of them, marked with the first.
   */
  @VisibleForTesting
  static @Nullable CharSequence getPhoneticLetterWithMap(
      List<String> locales,
      String letter,
      Function<String, Map<String, String>> phoneticLetterMap) {
    for (String locale : locales) {
      @Nullable String value = lookUpPhoneticLetter(locale, letter, phoneticLetterMap);
      if (value != null) {
        return withLocale(value, locale);
      }
    }
    // As a last resort, fall back to English, so that Latin letters get phonetic words in a
    // language with a country, such as ru-RU, as they do in one without, such as ru.
    String first = locales.get(0);
    @Nullable String value =
        phoneticLetterMap
            .apply(FALLBACK_LOCALE)
            .get(letter.toLowerCase(Locale.forLanguageTag(first)));
    return value == null ? null : withLocale(value, first);
  }

  /** Returns the phonetic word for {@code letter} in {@code locale} or its base language. */
  private static @Nullable String lookUpPhoneticLetter(
      String locale, String letter, Function<String, Map<String, String>> phoneticLetterMap) {
    String normalizedLocale = normalizePhoneticLocale(locale);
    Locale normalizedParsed = LocaleUtils.parseLocaleString(normalizedLocale);
    if (normalizedParsed == null) {
      normalizedParsed = Locale.getDefault();
    }
    String normalizedLetter = letter.toLowerCase(Locale.forLanguageTag(locale));
    String value = phoneticLetterMap.apply(normalizedLocale).get(normalizedLetter);
    if (value == null && !normalizedParsed.getCountry().isEmpty()) {
      // Get the letter for the base language, if possible.
      value = phoneticLetterMap.apply(normalizedParsed.getLanguage()).get(normalizedLetter);
    }
    return value;
  }

  /** Returns {@code word} marked with {@code locale}, so that TTS keeps the user's voice. */
  private static CharSequence withLocale(String word, String locale) {
    SpannableString ss = new SpannableString(word);
    ss.setSpan(new LocaleSpan(Locale.forLanguageTag(locale)), 0, ss.length(), 0);
    return ss;
  }

  /**
   * Get the mapping from letter to phonetic letter for a given locale. The map is loaded as needed.
   */
  private Map<String, String> getPhoneticLetterMap(String locale) {
    Map<String, String> map = this.phoneticLetters.get(locale);
    if (map == null) {
      // If there is no entry for the local, the map will be left
      // empty.  This prevents future load attempts for that locale.
      map = new HashMap<String, String>();
      this.phoneticLetters.put(locale, map);

      InputStream stream = service.getResources().openRawResource(R.raw.phonetic_letters);
      BufferedReader reader = null;
      try {
        reader = new BufferedReader(new InputStreamReader(stream, UTF_8));
        StringBuilder stringBuilder = new StringBuilder();
        String input;
        while ((input = reader.readLine()) != null) {
          stringBuilder.append(input);
        }
        stream.close();
        reader.close();

        JSONObject locales = new JSONObject(stringBuilder.toString());
        JSONObject phoneticLetters = locales.getJSONObject(locale);

        if (phoneticLetters != null) {
          Iterator<?> keys = phoneticLetters.keys();
          while (keys.hasNext()) {
            String letter = (String) keys.next();
            map.put(letter, phoneticLetters.getString(letter));
          }
        }
      } catch (java.io.IOException e) {
        LogUtils.e(TAG, e.toString());
      } catch (JSONException e) {
        LogUtils.e(TAG, e.toString());
      }
    }
    return map;
  }

  /** Returns true if a pending phonetic letter should be interrupted. */
  private boolean shouldCancelPhoneticLetter(AccessibilityEvent event) {
    return (event.getEventType() & MASK_EVENT_CANCEL_PHONETIC_LETTERS) != 0;
  }

  /** Starts the phonetic letter timeout. Call this whenever a letter has been paused on. */
  private void postPhoneticLetterRunnable(CharSequence phoneticLetter, EventId eventId) {
    SpeakOptions speakOptions =
        SpeakOptions.create()
            .setQueueMode(SpeechController.QUEUE_MODE_QUEUE)
            .setFlags(
                FeedbackItem.FLAG_NO_HISTORY
                    | FeedbackItem.FLAG_FORCE_FEEDBACK_ALL);
    pipeline.returnFeedback(
        eventId,
        Feedback.speech(phoneticLetter, speakOptions)
            .setDelayMs(DELAY_READING_PHONETIC_LETTER)
            .setInterruptGroup(HINT)
            .setInterruptLevel(1)
            .setSenderName(TAG));
  }

  /** Removes the phonetic letter timeout and completion action. */
  /**
   * Told that the next text selection event of {@code node} is the echo of a cursor move made here.
   * A field answers a cursor move with a selection event of its own, and that event would otherwise
   * cancel the letter said for the move before it is heard.
   */
  public void expectOwnCursorEcho(AccessibilityNodeInfoCompat node) {
    ownCursorEchoNode = node;
    ownCursorEchoUntil = SystemClock.uptimeMillis() + OWN_CURSOR_ECHO_MS;
  }

  /**
   * Whether {@code event} is the echo of a cursor move made here, and takes it. Only an event from
   * the node that was moved is the echo; another node's selection event is not, and cancels the
   * letter as it always did.
   */
  private boolean isOwnCursorEcho(AccessibilityEvent event) {
    if (ownCursorEchoUntil == 0 || SystemClock.uptimeMillis() > ownCursorEchoUntil) {
      return false;
    }
    if (event.getEventType() != AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED) {
      return false;
    }
    AccessibilityNodeInfoCompat source =
        event.getSource() == null ? null : AccessibilityNodeInfoCompat.obtain(event.getSource());
    boolean own = ownCursorEchoNode == null || ownCursorEchoNode.equals(source);
    ownCursorEchoNode = null;
    ownCursorEchoUntil = 0;
    return own;
  }

  public void cancelPhoneticLetter(EventId eventId) {
    pipeline.returnFeedback(eventId, Feedback.interrupt(HINT, /* level= */ 1));
  }
}
