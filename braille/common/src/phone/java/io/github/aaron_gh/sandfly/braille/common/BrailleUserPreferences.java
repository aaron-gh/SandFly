/*
 * Copyright 2021 Google Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.aaron_gh.sandfly.braille.common;

import static io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages.Code.KOREAN_2006;
import static java.lang.Math.min;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.PointF;
import android.util.Pair;
import android.util.Size;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import io.github.aaron_gh.sandfly.braille.common.Constants.BrailleType;
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages;
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages.Code;
import io.github.aaron_gh.sandfly.braille.common.translate.GoogleTranslationResultCustomizer;
import io.github.aaron_gh.sandfly.braille.common.translate.KoreanTranslationResultCustomizer;
import io.github.aaron_gh.sandfly.braille.translate.GoogleBrailleTranslatorFactory;
import io.github.aaron_gh.sandfly.braille.translate.TranslationResultCustomizer;
import io.github.aaron_gh.sandfly.braille.translate.TranslatorFactory;
import io.github.aaron_gh.sandfly.braille.translate.liblouis.LibLouis;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.primitives.Ints;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.text.ParseException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Controls the braille common user preferences. */
public class BrailleUserPreferences {
  public static final String BRAILLE_SHARED_PREFS_FILENAME = "braille_keyboard";
  private static final String SHARED_PREFS_VERSION = "brailleime_shared_prefs_version";
  private static final int AAS12_0_SHARED_PREFS_VERSION = 1;
  private static final int AAS12_2_SHARED_PREFS_VERSION = 2;
  private static final int AAS13_1_SHARED_PREFS_VERSION = 3;
  private static final int AAS14_1_SHARED_PREFS_VERSION = 4;
  private static final int AAS16_2_SHARED_PREFS_VERSION = 5;
  /** SandFly 27.1: braille display commands moved to Space chords. */
  private static final int SANDFLY_27_1_SHARED_PREFS_VERSION = 6;
  private static int currentVersion = -1;

  private static final boolean CONTRACTED_MODE_DEFAULT = false;
  // Braille keyboard constants.
  private static final boolean SHOW_SWITCH_INPUT_CODE_GESTURE_TIP = true;
  private static final boolean ACCUMULATE_MODE_DEFAULT = true;
  private static final boolean REVERSE_DOTS_MODE_DEFAULT = false;
  private static final boolean FLIP_DOTS_VERTICALLY_DEFAULT = false;
  private static final boolean TABLET_HELD_UP_FACES_AWAY_DEFAULT = true;
  private static final boolean TYPING_SOUNDS_DEFAULT = false;
  private static final boolean SPEAK_SUBMITTING_DEFAULT = true;
  private static final boolean KEEP_OPEN_AFTER_SENDING_DEFAULT = false;
  private static final boolean ANNOUNCE_FIELD_SUGGESTIONS_DEFAULT = true;
  private static final boolean WORD_SUGGESTIONS_DEFAULT = false;
  private static final boolean NEXT_WORD_SUGGESTIONS_DEFAULT = false;
  private static final boolean RETURN_TO_PREVIOUS_KEYBOARD_DEFAULT = false;
  private static final boolean CAPITALIZE_SENTENCES_DEFAULT = false;
  private static final boolean QUICK_CALIBRATION_DEFAULT = true;
  private static final boolean DOT_TRACKING_DEFAULT = true;
  private static final boolean LAUNCH_TUTORIAL_DEFAULT = true;
  private static final int EXIT_KEYBOARD_DEFAULT = 0;
  private static final int SHOW_OPTION_DIALOG_DEFAULT = 0;
  // Braille display constants.
  private static final boolean SHOW_SWITCH_OUTPUT_CODE_GESTURE_TIP = true;
  private static final boolean SHOW_NAVIGATION_COMMAND_UNAVAILABLE_TIP = true;
  private static final boolean SHOW_USB_CONNECT_DIALOG = true;
  private static final boolean WORD_WRAP_DEFAULT = true;
  private static final boolean SHOW_OVERLAY_DEFAULT = false;
  private static final boolean REVERSE_PANNING_BUTTONS = false;
  private static final boolean POPUP_MESSAGE_DEFAULT = false;
  private static final boolean POPUP_MESSAGE_HISTORY_DEFAULT = false;
  private static final boolean CAPTION_DEFAULT = false;
  private static final String BLINKING_INTERVAL_MS_DEFAULT = "750";
  private static final boolean CURSOR_ON_NON_EDITABLE_DEFAULT = true;
  private static final String TIMED_MESSAGE_DURATION_FRACTION_DEFAULT = "1";

  private static final int MAX_SWITCH_BRAILLE_GRADE_COUNT = 5;

  private static final int AUTO_SCROLL_DURATION_MS_DEFAULT = 3000;

  /** Interval of adjust auto scroll duration. Unit is millisecond. */
  public static final int AUTO_SCROLL_DURATION_INTERVAL_MS = 500;

  /** Maximum auto scroll duration. Unit is millisecond. */
  public static final int MAXIMUM_AUTO_SCROLL_DURATION_MS = 20000;

  /** Minimum auto scroll duration. Unit is millisecond. */
  public static final int MINIMUM_AUTO_SCROLL_DURATION_MS = 500;

  private static final boolean AUTO_ADJUST_DURATION_ENABLE_DEFAULT = true;

  private static final int READ_CHARACTER_PER_SECOND = 5;
  private static final int MILLIS_PER_SECOND = 1000;
  private static final int MINIMUM_TIMED_MESSAGE_DURATION_MILLISECOND = 3000;

  /** Timed message duration of messages that stay until a key is pressed. */
  public static final int TIMED_MESSAGE_UNTIL_DISMISSED = -1;

  private static final String DEPRECATED_UEB_1 = "UEB_1";
  private static final String DEPRECATED_UEB_2 = "UEB_2";
  private static final String DEPRECATED_SINHALA_IN = "SINHALA_IN";

  private static final String CONTRACTED_MODE_FOR_CODE_PREFIX = "pref_braille_contracted_mode_";

  private static final String PREF_BD_KEY_OVERRIDES = "pref_bd_key_overrides";

  private BrailleUserPreferences() {}

  // Prefs that are common to BK and BD
  /** Writes current using input {@link Code}. */
  public static void writeCurrentActiveInputCode(Context context, Code code) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putString(context.getString(R.string.pref_brailleime_translator_code), code.name())
        .apply();
  }

  /** Whether current active typing language is eight dot braille. */
  public static boolean isCurrentActiveInputCodeEightDot(Context context) {
    return readCurrentActiveInputCodeAndCorrect(context).isEightDot();
  }

  /** Whether contracted enabled. */
  public static boolean readContractedMode(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_braille_contracted_mode), CONTRACTED_MODE_DEFAULT);
  }

  /** Writes contracted enabled status. */
  public static void writeContractedMode(Context context, boolean contractedMode) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_braille_contracted_mode), contractedMode)
        .apply();
  }

  /**
   * Whether contracted braille was last on with {@code code}, or {@code defaultValue} if it has not
   * been typed with yet.
   */
  public static boolean readContractedModeForCode(
      Context context, Code code, boolean defaultValue) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(CONTRACTED_MODE_FOR_CODE_PREFIX + code.name(), defaultValue);
  }

  /** Remembers whether contracted braille is on with {@code code}. */
  public static void writeContractedModeForCode(
      Context context, Code code, boolean contractedMode) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(CONTRACTED_MODE_FOR_CODE_PREFIX + code.name(), contractedMode)
        .apply();
  }

  /** Returns braille type of current typing language. */
  public static BrailleType getCurrentTypingLanguageType(Context context) {
    return BrailleUserPreferences.isCurrentActiveInputCodeEightDot(context)
        ? BrailleType.EIGHT_DOT
        : BrailleType.SIX_DOT;
  }

  /** Retrieves a {@link List<Code>} contains all user preferred and available {@link Code}. */
  public static List<Code> readAvailablePreferredCodes(Context context) {
    List<Code> codes = BrailleLanguages.extractAvailableCodes(context, readPreferredCodes(context));
    if (codes.isEmpty()) {
      // Such as when the only preferred code is an imported table whose files are gone.
      codes.add(BrailleLanguages.getDefaultCode(context));
    }
    return codes;
  }

  /**
   * Retrieves the user preferred and available {@link Code} that braille displays can show text in,
   * leaving out typing-only tables, or the default code when there is none.
   */
  public static List<Code> readAvailablePreferredOutputCodes(Context context) {
    List<Code> outputCodes = new ArrayList<>();
    for (Code code : readAvailablePreferredCodes(context)) {
      if (!code.isInputOnly()) {
        outputCodes.add(code);
      }
    }
    return outputCodes.isEmpty()
        ? ImmutableList.of(BrailleLanguages.getDefaultCode(context))
        : outputCodes;
  }

  /** Writes user preferred {@link List<Code>}. */
  public static void writePreferredCodes(Context context, List<Code> preferredCodes) {
    Set<String> selectedCodesInStringSet = new HashSet<>();
    for (Code code : preferredCodes) {
      selectedCodesInStringSet.add(code.name());
    }
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putStringSet(
            context.getString(R.string.pref_brailleime_translator_codes_preferred),
            selectedCodesInStringSet)
        .apply();
  }

  /** Removes {@link Code} from preferred list. */
  public static void removePreferredCode(Context context, Code code) {
    List<Code> preferredCodes = new ArrayList<>(readPreferredCodes(context));
    if (preferredCodes.remove(code)) {
      writePreferredCodes(context, preferredCodes);
    }
  }

  /**
   * Retrieves current active input {@link Code}. If it's not in the preferred codes, returns the
   * first preferred code.
   */
  public static Code readCurrentActiveInputCodeAndCorrect(Context context) {
    Code storedCode = readCurrentActiveInputCode(context);
    List<Code> selectedAvailableCodes = readAvailablePreferredCodes(context);
    if (selectedAvailableCodes.contains(storedCode)) {
      return storedCode;
    }
    Code firstPreferredCode = selectedAvailableCodes.get(0);
    // Update current active input code preference.
    writeCurrentActiveInputCode(context, firstPreferredCode);
    return firstPreferredCode;
  }

  /** Gets the next preferred output {@link Code}. */
  public static Code getNextOutputCode(Context context) {
    List<Code> preferredCodes = readAvailablePreferredOutputCodes(context);
    Code currentCode = readCurrentActiveOutputCodeAndCorrect(context);
    int currentCodeIndex = preferredCodes.indexOf(currentCode) + 1;
    if (currentCodeIndex >= preferredCodes.size()) {
      currentCodeIndex = 0;
    }
    return preferredCodes.get(currentCodeIndex);
  }

  /** Gets the next preferred input {@link Code}. */
  public static Code getNextInputCode(Context context) {
    List<Code> preferredCodes = readAvailablePreferredCodes(context);
    Code currentCode = readCurrentActiveInputCodeAndCorrect(context);
    int currentCodeIndex = preferredCodes.indexOf(currentCode) + 1;
    if (currentCodeIndex >= preferredCodes.size()) {
      currentCodeIndex = 0;
    }
    return preferredCodes.get(currentCodeIndex);
  }

  /** Reads translator factory. */
  public static TranslatorFactory readTranslatorFactory(Context context) {
    Class<? extends TranslatorFactory> translatorFactorClass = LibLouis.class;
    return new GoogleBrailleTranslatorFactory(
        TranslatorFactory.forName(TranslatorFactory.getNameFromClass(translatorFactorClass)),
        getTranslationResultCustomizer(context));
  }

  private static TranslationResultCustomizer getTranslationResultCustomizer(Context context) {
    Code code = readCurrentActiveOutputCodeAndCorrect(context);
    if (code == KOREAN_2006) {
      return new KoreanTranslationResultCustomizer(context);
    }
    return new GoogleTranslationResultCustomizer(context);
  }

  /** Reads current using input {@link Code}. */
  private static Code readCurrentActiveInputCode(Context context) {
    String codeName =
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
            .getString(
                context.getString(R.string.pref_brailleime_translator_code),
                BrailleLanguages.getDefaultCode(context).name());
    return BrailleCommonUtils.valueOfSafe(codeName, BrailleLanguages.getDefaultCode(context));
  }

  /** Reads user preferred {@link List<Code>}. */
  private static List<Code> readPreferredCodes(Context context) {
    Set<String> preferredCodesInStringSet =
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
            .getStringSet(
                context.getString(R.string.pref_brailleime_translator_codes_preferred),
                ImmutableSet.of());
    if (preferredCodesInStringSet.isEmpty()) {
      return ImmutableList.of(BrailleLanguages.getDefaultCode(context));
    }
    List<Code> preferredCodesInList = extractValidCodes(preferredCodesInStringSet);
    return preferredCodesInList.isEmpty()
        ? ImmutableList.of(BrailleLanguages.getDefaultCode(context))
        : preferredCodesInList;
  }

  // Prefs that are BK-specific

  /** Reads should notify changing braille keyboard input code preference. */
  public static boolean readShowSwitchBrailleKeyboardInputCodeGestureTip(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_show_switch_input_code_gesture_tip),
            SHOW_SWITCH_INPUT_CODE_GESTURE_TIP);
  }

  /** Writes should notify changing braille keyboard input code preference. */
  public static void writeShowSwitchBrailleKeyboardInputCodeGestureTip(
      Context context, boolean showTip) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_show_switch_input_code_gesture_tip), showTip)
        .apply();
  }

  /** Reads accumulate mode status. */
  public static boolean readAccumulateMode(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_brailleime_accumulate_mode), ACCUMULATE_MODE_DEFAULT);
  }

  /** Writes accumulate mode status. */
  public static void writeAccumulateMode(Context context, boolean accumulateMode) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_brailleime_accumulate_mode), accumulateMode)
        .apply();
  }

  /** Reads reverse dots mode status. */
  public static boolean readReverseDotsMode(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_brailleime_reverse_dots_mode),
            REVERSE_DOTS_MODE_DEFAULT);
  }

  /** Writes reverse dots mode status. */
  public static void writeReverseDotsMode(Context context, boolean reverseDotsMode) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_brailleime_reverse_dots_mode), reverseDotsMode)
        .apply();
  }

  /** Reads whether the top and bottom dots trade places. */
  public static boolean readFlipDotsVertically(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_brailleime_flip_dots_vertically),
            FLIP_DOTS_VERTICALLY_DEFAULT);
  }

  /** Reads whether the braille keyboard plays keyboard sounds as it types. */
  public static boolean readTypingSounds(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(context.getString(R.string.pref_brailleime_typing_sounds), TYPING_SOUNDS_DEFAULT);
  }

  /** Writes whether the braille keyboard plays keyboard sounds as it types. */
  public static void writeTypingSounds(Context context, boolean typingSounds) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_brailleime_typing_sounds), typingSounds)
        .apply();
  }

  /** Reads whether the braille keyboard says "Submitting text" when it sends text. */
  public static boolean readSpeakSubmitting(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_brailleime_speak_submitting),
            SPEAK_SUBMITTING_DEFAULT);
  }

  /** Writes whether the braille keyboard says "Submitting text" when it sends text. */
  public static void writeSpeakSubmitting(Context context, boolean speakSubmitting) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_brailleime_speak_submitting), speakSubmitting)
        .apply();
  }

  /**
   * Reads whether the braille keyboard stays open after Submit text presses the send button next to
   * the field.
   */
  public static boolean readKeepOpenAfterSending(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_brailleime_keep_open_after_sending),
            KEEP_OPEN_AFTER_SENDING_DEFAULT);
  }

  /**
   * Writes whether the braille keyboard stays open after Submit text presses the send button next
   * to the field.
   */
  public static void writeKeepOpenAfterSending(Context context, boolean keepOpen) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_brailleime_keep_open_after_sending), keepOpen)
        .apply();
  }

  /**
   * Reads whether the braille keyboard announces how many autocomplete suggestions the app shows
   * for the field when that changes.
   */
  public static boolean readAnnounceFieldSuggestions(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_brailleime_announce_field_suggestions),
            ANNOUNCE_FIELD_SUGGESTIONS_DEFAULT);
  }

  /** Writes whether the braille keyboard announces autocomplete suggestions. */
  public static void writeAnnounceFieldSuggestions(Context context, boolean announce) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(
            context.getString(R.string.pref_brailleime_announce_field_suggestions), announce)
        .apply();
  }

  /**
   * Reads whether the autocomplete suggestion gestures of the braille keyboard go through word
   * suggestions for the word typed where the app shows no suggestions.
   */
  public static boolean readWordSuggestions(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_brailleime_word_suggestions),
            WORD_SUGGESTIONS_DEFAULT);
  }

  /** Writes whether the braille keyboard has word suggestions. */
  public static void writeWordSuggestions(Context context, boolean on) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_brailleime_word_suggestions), on)
        .apply();
  }

  /**
   * Reads whether word suggestions offer the words most likely to come next where no word is
   * typed before the cursor.
   */
  public static boolean readNextWordSuggestions(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_brailleime_next_word_suggestions),
            NEXT_WORD_SUGGESTIONS_DEFAULT);
  }

  /** Writes whether the braille keyboard has next word suggestions. */
  public static void writeNextWordSuggestions(Context context, boolean on) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_brailleime_next_word_suggestions), on)
        .apply();
  }

  /**
   * Reads whether a space or new line typed on the braille keyboard after an abbreviation of the
   * Abbreviations list puts its text in its place. Off by default.
   */
  public static boolean readExpandAbbreviations(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(context.getString(R.string.pref_brailleime_expand_abbreviations), false);
  }

  /** Writes whether the braille keyboard expands abbreviations. */
  public static void writeExpandAbbreviations(Context context, boolean on) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_brailleime_expand_abbreviations), on)
        .apply();
  }

  /**
   * Reads whether the braille keyboard changes back to the previous keyboard when it's hidden or
   * its text field is left.
   */
  public static boolean readReturnToPreviousKeyboard(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_brailleime_return_to_previous_keyboard),
            RETURN_TO_PREVIOUS_KEYBOARD_DEFAULT);
  }

  /**
   * Writes whether the braille keyboard changes back to the previous keyboard when it's hidden or
   * its text field is left.
   */
  public static void writeReturnToPreviousKeyboard(Context context, boolean returnToPrevious) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(
            context.getString(R.string.pref_brailleime_return_to_previous_keyboard),
            returnToPrevious)
        .apply();
  }

  /**
   * Reads whether holding the fingers of one hand and then adding the other hand's calibrates the
   * braille keyboard dots.
   */
  public static boolean readQuickCalibration(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_brailleime_quick_calibration),
            QUICK_CALIBRATION_DEFAULT);
  }

  /**
   * Writes whether holding the fingers of one hand and then adding the other hand's calibrates the
   * braille keyboard dots.
   */
  public static void writeQuickCalibration(Context context, boolean quickCalibration) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_brailleime_quick_calibration), quickCalibration)
        .apply();
  }

  /**
   * The dot hold delays offered for the braille keyboard, in milliseconds; 0 is the touch and hold
   * delay of the system. Shorter delays would turn dots that a typist presses slowly into holds,
   * which type nothing.
   */
  public static final int[] DOT_HOLD_DELAY_CHOICES_MS = {
    0, 250, 300, 350, 400, 500, 600, 800, 1000, 1500
  };

  /** The shortest dot hold delay of the braille keyboard, in milliseconds. */
  public static final int DOT_HOLD_DELAY_MIN_MS = 250;

  /** The longest dot hold delay of the braille keyboard, in milliseconds. */
  public static final int DOT_HOLD_DELAY_MAX_MS = 1500;

  /**
   * Reads how long dots of the braille keyboard are held, without fingers added or lifted, before
   * they count as held dots for gestures such as hold and swipe, in milliseconds. 0 uses the touch
   * and hold delay of the system.
   */
  public static int readDotHoldDelayMs(Context context) {
    String value =
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
            .getString(context.getString(R.string.pref_brailleime_dot_hold_delay), "0");
    return dotHoldDelayMs(value);
  }

  /** The dot hold delay that a stored {@code value} gives: 0, or within the offered range. */
  @VisibleForTesting
  static int dotHoldDelayMs(@Nullable String value) {
    int ms;
    try {
      ms = value == null ? 0 : Integer.parseInt(value);
    } catch (NumberFormatException e) {
      return 0;
    }
    return ms <= 0 ? 0 : Math.max(DOT_HOLD_DELAY_MIN_MS, Math.min(DOT_HOLD_DELAY_MAX_MS, ms));
  }

  /** The minimum swipe distances offered for the braille keyboard, in millimeters. */
  public static final int[] SWIPE_MIN_DISTANCE_CHOICES_MM = {3, 4, 5, 6, 7, 8, 10, 12, 15};

  /** The minimum swipe distance of the braille keyboard by default, in millimeters. */
  public static final int SWIPE_MIN_DISTANCE_DEFAULT_MM = 5;

  /** The shortest minimum swipe distance of the braille keyboard, in millimeters. */
  public static final int SWIPE_MIN_DISTANCE_MIN_MM = 3;

  /** The longest minimum swipe distance of the braille keyboard, in millimeters. */
  public static final int SWIPE_MIN_DISTANCE_MAX_MM = 15;

  /** Reads how far a finger must move on the braille keyboard for a swipe, in millimeters. */
  public static int readSwipeMinDistanceMm(Context context) {
    String value =
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
            .getString(context.getString(R.string.pref_brailleime_swipe_min_distance), null);
    return swipeMinDistanceMm(value);
  }

  /** The minimum swipe distance that a stored {@code value} gives, within the offered range. */
  @VisibleForTesting
  static int swipeMinDistanceMm(@Nullable String value) {
    return parseWithin(
        value,
        SWIPE_MIN_DISTANCE_DEFAULT_MM,
        SWIPE_MIN_DISTANCE_MIN_MM,
        SWIPE_MIN_DISTANCE_MAX_MM);
  }

  /** The swipe sensitivity of the braille keyboard by default. */
  public static final int SWIPE_SENSITIVITY_DEFAULT = 5;

  /** The lowest swipe sensitivity of the braille keyboard. */
  public static final int SWIPE_SENSITIVITY_MIN = 1;

  /** The highest swipe sensitivity of the braille keyboard. */
  public static final int SWIPE_SENSITIVITY_MAX = 9;

  /**
   * Reads the swipe sensitivity of the braille keyboard, from {@link #SWIPE_SENSITIVITY_MIN} to
   * {@link #SWIPE_SENSITIVITY_MAX}: the higher, the slower and less straight a movement can be and
   * still be a swipe.
   */
  public static int readSwipeSensitivity(Context context) {
    String value =
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
            .getString(context.getString(R.string.pref_brailleime_swipe_sensitivity), null);
    return swipeSensitivity(value);
  }

  /** The swipe sensitivity that a stored {@code value} gives, within the offered range. */
  @VisibleForTesting
  static int swipeSensitivity(@Nullable String value) {
    return parseWithin(
        value, SWIPE_SENSITIVITY_DEFAULT, SWIPE_SENSITIVITY_MIN, SWIPE_SENSITIVITY_MAX);
  }

  /** {@code value} as a number from {@code min} to {@code max}, or {@code fallback}. */
  private static int parseWithin(@Nullable String value, int fallback, int min, int max) {
    if (value == null) {
      return fallback;
    }
    int number;
    try {
      number = Integer.parseInt(value.trim());
    } catch (NumberFormatException e) {
      return fallback;
    }
    return Math.max(min, Math.min(max, number));
  }

  /** The largest ignored edge of the braille keyboard, in millimeters. */
  public static final int IGNORED_EDGE_MAX_MM = 30;

  /**
   * Reads the widths of the ignored edges of the braille keyboard, in millimeters, for the top,
   * right, bottom and left edges as the user holds the device. 0 ignores none.
   */
  public static int[] readIgnoredEdgesMm(Context context) {
    SharedPreferences prefs = getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME);
    int[] keys = {
      R.string.pref_brailleime_ignored_edge_top,
      R.string.pref_brailleime_ignored_edge_right,
      R.string.pref_brailleime_ignored_edge_bottom,
      R.string.pref_brailleime_ignored_edge_left
    };
    int[] mm = new int[keys.length];
    for (int i = 0; i < keys.length; i++) {
      String value = prefs.getString(context.getString(keys[i]), "0");
      try {
        mm[i] = Math.max(0, Math.min(IGNORED_EDGE_MAX_MM, Integer.parseInt(value)));
      } catch (NumberFormatException e) {
        mm[i] = 0;
      }
    }
    return mm;
  }

  /** Reads whether the braille keyboard dots move toward where the fingers land while typing. */
  public static boolean readDotTracking(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_brailleime_dot_tracking), DOT_TRACKING_DEFAULT);
  }

  /**
   * Reads whether a chord that goes down before the one before it has fully lifted is typed as a
   * character of its own.
   */
  public static boolean readOverlappingChords(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(context.getString(R.string.pref_brailleime_overlapping_chords), true);
  }

  /** Writes whether overlapping chords are typed as characters of their own. */
  public static void writeOverlappingChords(Context context, boolean overlappingChords) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(
            context.getString(R.string.pref_brailleime_overlapping_chords), overlappingChords)
        .apply();
  }

  /** Reads whether the braille keyboard builds each cell from dots typed one at a time. */
  public static boolean readOneDotAtATime(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(context.getString(R.string.pref_brailleime_one_dot_at_a_time), false);
  }

  /** Writes whether the braille keyboard builds each cell from dots typed one at a time. */
  public static void writeOneDotAtATime(Context context, boolean oneDotAtATime) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_brailleime_one_dot_at_a_time), oneDotAtATime)
        .apply();
  }

  /** Writes whether the braille keyboard dots move toward where the fingers land while typing. */
  public static void writeDotTracking(Context context, boolean dotTracking) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_brailleime_dot_tracking), dotTracking)
        .apply();
  }

  /** Reads whether the braille keyboard capitalizes the first letter of each sentence. */
  public static boolean readCapitalizeSentences(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_brailleime_capitalize_sentences),
            CAPITALIZE_SENTENCES_DEFAULT);
  }

  /** Writes whether the braille keyboard capitalizes the first letter of each sentence. */
  public static void writeCapitalizeSentences(Context context, boolean capitalizeSentences) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(
            context.getString(R.string.pref_brailleime_capitalize_sentences), capitalizeSentences)
        .apply();
  }

  /** Writes whether the top and bottom dots trade places. */
  public static void writeFlipDotsVertically(Context context, boolean flipDotsVertically) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(
            context.getString(R.string.pref_brailleime_flip_dots_vertically), flipDotsVertically)
        .apply();
  }

  /**
   * Reads whether a tablet held up is taken to face away from the user, as in screen-away mode.
   * When off, it is taken to face the user and uses the tabletop layout.
   */
  public static boolean readTabletHeldUpFacesAway(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_brailleime_tablet_held_up_faces_away),
            TABLET_HELD_UP_FACES_AWAY_DEFAULT);
  }

  /** Writes whether a tablet held up is taken to face away from the user. */
  public static void writeTabletHeldUpFacesAway(Context context, boolean facesAway) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(
            context.getString(R.string.pref_brailleime_tablet_held_up_faces_away), facesAway)
        .apply();
  }

  /** Reads layout mode. */
  public static TouchDots readLayoutMode(Context context) {
    return BrailleCommonUtils.valueOfSafe(
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
            .getString(
                context.getString(R.string.pref_brailleime_layout_mode),
                BrailleUtils.isPhoneSizedDevice(context.getResources())
                    ? TouchDots.AUTO_DETECT.name()
                    : TouchDots.TABLETOP.name()),
        TouchDots.AUTO_DETECT);
  }

  /**
   * Reads the orientation lock for a screen size and mode, or -1 when it is unlocked. The braille
   * keyboard decides what the value means. There is a lock for each screen size, so a foldable can
   * be locked one way folded and another way unfolded, and for tabletop and screen-away modes.
   */
  public static int readOrientationLock(Context context, boolean tablet, boolean tabletop) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getInt(orientationLockKey(context, tablet, tabletop), -1);
  }

  /** Writes the orientation lock for a screen size and mode, or -1 to unlock it. */
  public static void writeOrientationLock(
      Context context, boolean tablet, boolean tabletop, int value) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putInt(orientationLockKey(context, tablet, tabletop), value)
        .apply();
  }

  private static String orientationLockKey(Context context, boolean tablet, boolean tabletop) {
    return context.getString(R.string.pref_brailleime_orientation_lock)
        + (tablet ? "_tablet" : "_phone")
        + (tabletop ? "_tabletop" : "_screen_away");
  }

  /** Writes layout mode. */
  public static void writeLayoutMode(Context context, TouchDots touchDotsMode) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putString(context.getString(R.string.pref_brailleime_layout_mode), touchDotsMode.name())
        .apply();
  }

  /** Reads calibration points for a phone device. */
  public static List<PointF> readCalibrationPointsPhone(
      Context context, boolean isTableTop, int orientation, Size screenSize) throws ParseException {
    return BrailleUserPreferencesTouchDots.readLayoutPointsPhone(
        context,
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME),
        isTableTop,
        orientation,
        screenSize);
  }

  /** Writes calibration points for a phone device. */
  public static void writeCalibrationPointsPhone(
      Context context, boolean isTableTop, int orientation, List<PointF> points, Size screenSize)
      throws ParseException {
    BrailleUserPreferencesTouchDots.writeLayoutPointsPhone(
        context,
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME),
        isTableTop,
        orientation,
        screenSize,
        points);
  }

  /** Reads calibration points for a tablet device. */
  public static List<PointF> readCalibrationPointsTablet(
      Context context, boolean isTabletop, int orientation) throws ParseException {
    return BrailleUserPreferencesTouchDots.readLayoutPointsTablet(
        context,
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME),
        isTabletop,
        orientation);
  }

  /** Writes calibration points for a tablet device. */
  public static void writeCalibrationPointsTablet(
      Context context, boolean isTabletop, int orientation, List<PointF> points, Size screenSize)
      throws ParseException {
    BrailleUserPreferencesTouchDots.writeLayoutPointsTablet(
        context,
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME),
        isTabletop,
        orientation,
        points,
        screenSize);
  }

  /** Sets that tutorial doesn't launch when opens Braille keyboard. */
  public static void setTutorialFinished(Context context) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_brailleime_auto_launch_tutorial), false)
        .apply();
  }

  /** Returns true if it's the first use of Braille keyboard. */
  public static boolean shouldLaunchTutorial(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_brailleime_auto_launch_tutorial),
            LAUNCH_TUTORIAL_DEFAULT);
  }

  /** Sets exit keyboard count. */
  public static void writeExitKeyboardCount(Context context, int count) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putInt(context.getString(R.string.pref_brailleime_exit_keyboard_count), count)
        .apply();
  }

  /** Sets show option dialog count. */
  public static void writeShowOptionDialogCount(Context context, int count) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putInt(context.getString(R.string.pref_brailleime_show_option_dialog_count), count)
        .apply();
  }

  /** Reads exit keyboard count. */
  public static int readExitKeyboardCount(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getInt(
            context.getString(R.string.pref_brailleime_exit_keyboard_count), EXIT_KEYBOARD_DEFAULT);
  }

  /** Reads show option dialog count. */
  public static int readShowOptionDialogCount(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getInt(
            context.getString(R.string.pref_brailleime_show_option_dialog_count),
            SHOW_OPTION_DIALOG_DEFAULT);
  }

  /** Extracts the valid {@link Code} in String Set. */
  public static List<Code> extractValidCodes(Set<String> codes) {
    return codes.stream()
        .map(code -> BrailleCommonUtils.valueOfSafe(code, Code.STUB))
        .filter(code -> !code.equals(Code.STUB))
        .collect(Collectors.toList());
  }

  public static SharedPreferences getSharedPreferences(Context context, String fileName) {
    migrateIfNecessary(context);
    return SharedPreferencesUtils.getSharedPreferences(context, fileName);
  }

  /** Migrates user preferences if necerssary.. */
  public static void migrateIfNecessary(Context context) {
    SharedPreferences brailleKeyboardSharedPreferences =
        SharedPreferencesUtils.getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME);
    if (currentVersion == -1) {
      currentVersion =
          brailleKeyboardSharedPreferences.getInt(
              SHARED_PREFS_VERSION, 0); // 0 could be older versions or never open Talkback.
    }
    SharedPreferences sandFlySharedPreferences =
        SharedPreferencesUtils.getSharedPreferences(context);
    SharedPreferences.Editor brailleKeyboardSharedPreferencesEditor =
        brailleKeyboardSharedPreferences.edit();
    // Since we did not record the version number in older builds, it is difficult to determine if
    // this is the first time the application has been launched. Therefore, the command change
    // dialog will be displayed regardless.
    if (currentVersion < SANDFLY_27_1_SHARED_PREFS_VERSION) {
      writeShowCommandChangeDialog(context, /* showDialog= */ true);
    }
    // 1. Rename released key names to new names.
    // 2. copy the existing (old) prefs from TalkBack SharedPreference to braille keyboard
    // SharedPreference, and then remove the old TalkBack SharedPreference.
    // 3. Mark migrated.
    if (currentVersion < AAS12_0_SHARED_PREFS_VERSION) {
      SharedPreferences.Editor sandFlySharedPreferencesEditor = sandFlySharedPreferences.edit();
      // Start migrating.
      String newAccumulateModeKey = context.getString(R.string.pref_brailleime_accumulate_mode);
      String oldAccumulatedModeKey = getOldKey(newAccumulateModeKey);
      brailleKeyboardSharedPreferencesEditor.putBoolean(
          newAccumulateModeKey,
          sandFlySharedPreferences.getBoolean(oldAccumulatedModeKey, ACCUMULATE_MODE_DEFAULT));
      sandFlySharedPreferencesEditor.remove(oldAccumulatedModeKey);

      String newReverseDotsModeKey = context.getString(R.string.pref_brailleime_reverse_dots_mode);
      String oldReverseDotsModeKey = getOldKey(newReverseDotsModeKey);
      brailleKeyboardSharedPreferencesEditor.putBoolean(
          newReverseDotsModeKey,
          sandFlySharedPreferences.getBoolean(oldReverseDotsModeKey, REVERSE_DOTS_MODE_DEFAULT));
      sandFlySharedPreferencesEditor.remove(oldReverseDotsModeKey);

      String newContractedModeKey = "pref_brailleime_contracted_mode";
      String oldContractedModeKey = getOldKey(newContractedModeKey);
      brailleKeyboardSharedPreferencesEditor.putBoolean(
          newContractedModeKey, sandFlySharedPreferences.getBoolean(oldContractedModeKey, false));
      sandFlySharedPreferencesEditor.remove(oldContractedModeKey);

      String newAutoLaunchKey = context.getString(R.string.pref_brailleime_auto_launch_tutorial);
      String oldAutoLaunchKey = getOldKey(newAutoLaunchKey);
      brailleKeyboardSharedPreferencesEditor.putBoolean(
          newAutoLaunchKey,
          sandFlySharedPreferences.getBoolean(oldAutoLaunchKey, LAUNCH_TUTORIAL_DEFAULT));
      sandFlySharedPreferencesEditor.remove(oldAutoLaunchKey);

      String newExitCountKey = context.getString(R.string.pref_brailleime_exit_keyboard_count);
      String oldExitCountKey = getOldKey(newExitCountKey);
      brailleKeyboardSharedPreferencesEditor.putInt(
          newExitCountKey,
          sandFlySharedPreferences.getInt(oldExitCountKey, EXIT_KEYBOARD_DEFAULT));
      sandFlySharedPreferencesEditor.remove(oldExitCountKey);

      String newShowOptionDialogCountKey =
          context.getString(R.string.pref_brailleime_show_option_dialog_count);
      String oldShowOptionDialogCountKey = getOldKey(newShowOptionDialogCountKey);
      brailleKeyboardSharedPreferencesEditor.putInt(
          newShowOptionDialogCountKey,
          sandFlySharedPreferences.getInt(
              oldShowOptionDialogCountKey, SHOW_OPTION_DIALOG_DEFAULT));
      sandFlySharedPreferencesEditor.remove(oldShowOptionDialogCountKey);

      // Upgrade version.
      brailleKeyboardSharedPreferencesEditor.putInt(
          SHARED_PREFS_VERSION, AAS12_0_SHARED_PREFS_VERSION);
      currentVersion = AAS12_0_SHARED_PREFS_VERSION;

      brailleKeyboardSharedPreferencesEditor.apply();
      sandFlySharedPreferencesEditor.apply();
    }
    // Replace Code.UEB with Code.UEB1 and Code.UEB2. Code.UEB is no longer exists.
    if (currentVersion < AAS12_2_SHARED_PREFS_VERSION) {
      // Update current Code.
      boolean contracted =
          brailleKeyboardSharedPreferences.getBoolean("pref_brailleime_contracted_mode", false);
      String codePrefKey = context.getString(R.string.pref_brailleime_translator_code);
      if (brailleKeyboardSharedPreferences.getString(codePrefKey, "UEB").equals("UEB")) {
        String newCode = contracted ? DEPRECATED_UEB_2 : DEPRECATED_UEB_1;
        brailleKeyboardSharedPreferencesEditor.putString(codePrefKey, newCode);
      }
      // Update selected Codes.
      String selectedCodePrefKey =
          context.getString(R.string.pref_brailleime_translator_codes_preferred);
      Set<String> selectedCodesInStringSet =
          new HashSet<>(
              brailleKeyboardSharedPreferences.getStringSet(
                  selectedCodePrefKey, ImmutableSet.of()));
      if (selectedCodesInStringSet.remove(Code.UEB.name())) {
        selectedCodesInStringSet.add(DEPRECATED_UEB_1);
        selectedCodesInStringSet.add(DEPRECATED_UEB_2);
      }
      if (selectedCodesInStringSet.isEmpty()) {
        selectedCodesInStringSet.add(BrailleLanguages.getDefaultCode(context).name());
      }
      brailleKeyboardSharedPreferencesEditor.putStringSet(
          selectedCodePrefKey, selectedCodesInStringSet);
      // Upgrade version.
      brailleKeyboardSharedPreferencesEditor.putInt(
          SHARED_PREFS_VERSION, AAS12_2_SHARED_PREFS_VERSION);
      currentVersion = AAS12_2_SHARED_PREFS_VERSION;

      brailleKeyboardSharedPreferencesEditor.apply();
    }
    // Replace UEB_1 and UEB_2 to UEB.
    if (currentVersion < AAS13_1_SHARED_PREFS_VERSION) {
      boolean contracted = false;
      // Update input active code.
      String codePrefKey = context.getString(R.string.pref_brailleime_translator_code);
      String inputCode = brailleKeyboardSharedPreferences.getString(codePrefKey, Code.UEB.name());
      if (inputCode.equals(DEPRECATED_UEB_1)) {
        brailleKeyboardSharedPreferencesEditor.putString(codePrefKey, Code.UEB.name());
      } else if (inputCode.equals(DEPRECATED_UEB_2)) {
        brailleKeyboardSharedPreferencesEditor.putString(codePrefKey, Code.UEB.name());
        contracted = true;
      }
      // Update output active code.
      codePrefKey = context.getString(R.string.pref_bd_output_code);
      String outputCode = brailleKeyboardSharedPreferences.getString(codePrefKey, Code.UEB.name());
      if (outputCode.equals(DEPRECATED_UEB_1)) {
        brailleKeyboardSharedPreferencesEditor.putString(codePrefKey, Code.UEB.name());
      } else if (outputCode.equals(DEPRECATED_UEB_2)) {
        brailleKeyboardSharedPreferencesEditor.putString(codePrefKey, Code.UEB.name());
        contracted = true;
      }
      // Update contracted.
      String contractedModePrefKey = context.getString(R.string.pref_braille_contracted_mode);
      brailleKeyboardSharedPreferencesEditor.putBoolean(contractedModePrefKey, contracted);

      // Update selected Codes.
      boolean hasUeb = false;
      String selectedCodePrefKey =
          context.getString(R.string.pref_brailleime_translator_codes_preferred);
      Set<String> selectedCodesInStringSet =
          new HashSet<>(
              brailleKeyboardSharedPreferences.getStringSet(
                  selectedCodePrefKey, ImmutableSet.of()));
      if (selectedCodesInStringSet.remove(DEPRECATED_UEB_1)) {
        hasUeb = true;
      }
      if (selectedCodesInStringSet.remove(DEPRECATED_UEB_2)) {
        hasUeb = true;
      }
      if (hasUeb) {
        selectedCodesInStringSet.add(Code.UEB.name());
      }
      if (selectedCodesInStringSet.isEmpty()) {
        selectedCodesInStringSet.add(BrailleLanguages.getDefaultCode(context).name());
      }
      brailleKeyboardSharedPreferencesEditor.putStringSet(
          selectedCodePrefKey, selectedCodesInStringSet);

      // Upgrade version.
      brailleKeyboardSharedPreferencesEditor.putInt(
          SHARED_PREFS_VERSION, AAS13_1_SHARED_PREFS_VERSION);
      currentVersion = AAS13_1_SHARED_PREFS_VERSION;

      brailleKeyboardSharedPreferencesEditor.apply();
    }
    // Replace SINHALA_IN with SINHALA or SINDHI_IN.
    if (currentVersion < AAS14_1_SHARED_PREFS_VERSION) {
      Locale locale = Locale.getDefault();
      String newCode;
      if (locale.getLanguage().equals(Code.SINDHI_IN.getLocale().getLanguage())
          && locale.getCountry().equals(Code.SINDHI_IN.getLocale().getCountry())) {
        newCode = Code.SINDHI_IN.name();
      } else {
        newCode = Code.SINHALA.name();
      }
      // Update selected Codes.
      String selectedCodePrefKey =
          context.getString(R.string.pref_brailleime_translator_codes_preferred);
      Set<String> selectedCodesInStringSet =
          new HashSet<>(
              brailleKeyboardSharedPreferences.getStringSet(
                  selectedCodePrefKey, ImmutableSet.of()));
      if (selectedCodesInStringSet.remove(DEPRECATED_SINHALA_IN)) {
        selectedCodesInStringSet.add(newCode);
      }
      brailleKeyboardSharedPreferencesEditor.putStringSet(
          selectedCodePrefKey, selectedCodesInStringSet);
      // Update input active code.
      String codePrefKey = context.getString(R.string.pref_brailleime_translator_code);
      String inputCode = brailleKeyboardSharedPreferences.getString(codePrefKey, Code.UEB.name());
      if (inputCode.equals(DEPRECATED_SINHALA_IN)) {
        brailleKeyboardSharedPreferencesEditor.putString(codePrefKey, newCode);
      }
      // Update output active code.
      codePrefKey = context.getString(R.string.pref_bd_output_code);
      String outputCode = brailleKeyboardSharedPreferences.getString(codePrefKey, Code.UEB.name());
      if (outputCode.equals(DEPRECATED_SINHALA_IN)) {
        brailleKeyboardSharedPreferencesEditor.putString(codePrefKey, newCode);
      }
      // Upgrade version.
      brailleKeyboardSharedPreferencesEditor.putInt(
          SHARED_PREFS_VERSION, AAS14_1_SHARED_PREFS_VERSION);
      currentVersion = AAS14_1_SHARED_PREFS_VERSION;

      brailleKeyboardSharedPreferencesEditor.apply();
    }
    // Show command change dialog.
    if (currentVersion < AAS16_2_SHARED_PREFS_VERSION) {
      brailleKeyboardSharedPreferencesEditor.putInt(
          SHARED_PREFS_VERSION, AAS16_2_SHARED_PREFS_VERSION);
      currentVersion = AAS16_2_SHARED_PREFS_VERSION;

      brailleKeyboardSharedPreferencesEditor.apply();
    }
    // Show the command change dialog for the Space chords.
    if (currentVersion < SANDFLY_27_1_SHARED_PREFS_VERSION) {
      brailleKeyboardSharedPreferencesEditor.putInt(
          SHARED_PREFS_VERSION, SANDFLY_27_1_SHARED_PREFS_VERSION);
      currentVersion = SANDFLY_27_1_SHARED_PREFS_VERSION;

      brailleKeyboardSharedPreferencesEditor.apply();
    }
  }

  private static String getOldKey(String key) {
    return key.replace("_brailleime", "");
  }

  // Prefs that are BD-specific
  /**
   * Reads current active output {@link Code}. Use the first match of system language or the first
   * preferred code if empty.
   */
  public static Code readCurrentActiveOutputCodeAndCorrect(Context context) {
    Code returnCode;
    String codeName =
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
            .getString(
                context.getString(R.string.pref_bd_output_code),
                BrailleLanguages.getDefaultCode(context).name());
    returnCode = BrailleCommonUtils.valueOfSafe(codeName, BrailleLanguages.getDefaultCode(context));
    List<Code> availablePreferredCodes = readAvailablePreferredOutputCodes(context);
    if (!availablePreferredCodes.contains(returnCode)) {
      returnCode = availablePreferredCodes.get(0);
    }
    // Update current active output code preference.
    writeCurrentActiveOutputCode(context, returnCode);
    return returnCode;
  }

  public static void writeCurrentActiveOutputCode(Context context, Code code) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putString(context.getString(R.string.pref_bd_output_code), code.name())
        .apply();
  }

  /**
   * Reads the secondary output {@link Code}, for characters that the output table doesn't define,
   * or null if there is none, or it isn't one of the available preferred output codes or is the
   * current output code.
   */
  @Nullable
  public static Code readSecondaryOutputCode(Context context) {
    String codeName =
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
            .getString(context.getString(R.string.pref_bd_secondary_output_code), "");
    Code code;
    try {
      code = Code.valueOf(codeName);
    } catch (IllegalArgumentException e) {
      return null;
    }
    if (!readAvailablePreferredOutputCodes(context).contains(code)
        || code == readCurrentActiveOutputCodeAndCorrect(context)) {
      return null;
    }
    return code;
  }

  /** Writes the secondary output {@link Code}, or none if null. */
  public static void writeSecondaryOutputCode(Context context, @Nullable Code code) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putString(
            context.getString(R.string.pref_bd_secondary_output_code),
            code == null ? "" : code.name())
        .apply();
  }

  /** Reads word wrapping preference. */
  public static boolean readWordWrapping(Context context) {
    return SharedPreferencesUtils.getBooleanPref(
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME),
        context.getResources(),
        R.string.pref_braille_word_wrap_key,
        WORD_WRAP_DEFAULT);
  }

  /** Writes word wrapping preference. */
  public static void writeWordWrapping(Context context, boolean wordWrapping) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_braille_word_wrap_key), wordWrapping)
        .apply();
  }

  /** Reads whether on-screen overlay is enabled by user. */
  public static boolean readOnScreenOverlayEnabled(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(context.getString(R.string.pref_braille_overlay_key), SHOW_OVERLAY_DEFAULT);
  }

  /** Writes whether on-screen overlay is enabled by user. */
  public static void writeOnScreenOverlayEnabled(Context context, boolean enabled) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_braille_overlay_key), enabled)
        .apply();
  }

  /** Reads whether to show search tutorial again. */
  public static boolean readSearchTutorialNeverShow(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(context.getString(R.string.pref_search_tutorial_never_show), false);
  }

  /** Writes whether to search tutorial again. */
  public static void writeSearchTutorialNeverShow(Context context, boolean neverShowAgain) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_search_tutorial_never_show), neverShowAgain)
        .apply();
  }

  /** Reads should notify changing braille display input code preference. */
  public static boolean readShowSwitchBrailleDisplayInputCodeGestureTip(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_bd_show_switch_input_code_gesture_tip),
            SHOW_SWITCH_INPUT_CODE_GESTURE_TIP);
  }

  /** Writes should notify changing braille display input code preference. */
  public static void writeShowSwitchBrailleDisplayInputCodeGestureTip(
      Context context, boolean showTip) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_bd_show_switch_input_code_gesture_tip), showTip)
        .apply();
  }

  /** Reads should notify changing braille display input code preference. */
  public static boolean readShowSwitchBrailleDisplayOutputCodeGestureTip(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_bd_show_switch_output_code_gesture_tip),
            SHOW_SWITCH_OUTPUT_CODE_GESTURE_TIP);
  }

  /** Writes should notify changing braille display output code preference. */
  public static void writeShowSwitchBrailleDisplayOutputCodeGestureTip(
      Context context, boolean showTip) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(
            context.getString(R.string.pref_bd_show_switch_output_code_gesture_tip), showTip)
        .apply();
  }

  /** Writes should notify changing braille display output code preference. */
  public static boolean readShowNavigationCommandUnavailableTip(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_bd_show_navigation_command_unavailable_tip),
            SHOW_NAVIGATION_COMMAND_UNAVAILABLE_TIP);
  }

  /** Writes should notify navigation commands are unavailable tip. */
  public static void writeShowNavigationCommandUnavailableTip(Context context, boolean showTip) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(
            context.getString(R.string.pref_bd_show_navigation_command_unavailable_tip), showTip)
        .apply();
  }

  /** Reads whether to show usb connection dialog. */
  public static boolean readShowUsbConnectDialog(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_bd_show_usb_connect_dialog), SHOW_USB_CONNECT_DIALOG);
  }

  /** Write whether to show usb connection dialog. */
  public static void writeShowUsbConnectDialog(Context context, boolean showAgain) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_bd_show_usb_connect_dialog), showAgain)
        .apply();
  }

  /** Reads whether to do reverse panning buttons preference. */
  public static boolean readReversePanningButtons(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_bd_reverse_panning_buttons), REVERSE_PANNING_BUTTONS);
  }

  /** Writes whether to do reverse panning buttons preference. */
  public static void writeReversePanningButtons(Context context, boolean reversePanningButtons) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(
            context.getString(R.string.pref_bd_reverse_panning_buttons), reversePanningButtons)
        .apply();
  }

  /** Reads the saved text of the braille display keys assigned to other commands, or null. */
  @Nullable
  public static String readDisplayKeyOverridesText(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getString(PREF_BD_KEY_OVERRIDES, null);
  }

  /** Reads the braille display keys assigned to other commands. */
  public static DisplayKeyOverrides readDisplayKeyOverrides(Context context) {
    return DisplayKeyOverrides.parse(readDisplayKeyOverridesText(context));
  }

  /** Writes the braille display keys assigned to other commands. */
  public static void writeDisplayKeyOverrides(Context context, DisplayKeyOverrides overrides) {
    SharedPreferences.Editor editor =
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME).edit();
    if (overrides.isEmpty()) {
      editor.remove(PREF_BD_KEY_OVERRIDES);
    } else {
      editor.putString(PREF_BD_KEY_OVERRIDES, overrides.serialize());
    }
    editor.apply();
  }

  /** Reads the timed message duration fraction user preference. */
  public static String readTimedMessageDurationFraction(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getString(
            context.getString(R.string.pref_bd_timed_message_duration_fraction_key),
            TIMED_MESSAGE_DURATION_FRACTION_DEFAULT);
  }

  /**
   * Calculates the timed message duration in millisecond. Minimum is 3 seconds. Returns {@link
   * #TIMED_MESSAGE_UNTIL_DISMISSED} when messages stay until a key is pressed.
   *
   * <p>Equation: (amount of characters) / 5 * fraction seconds.
   */
  public static int getTimedMessageDurationInMillisecond(Context context, int amountOfCharacter) {
    float fraction = Float.parseFloat(readTimedMessageDurationFraction(context));
    if (fraction <= 0) {
      return TIMED_MESSAGE_UNTIL_DISMISSED;
    }
    return Math.max(
        Math.round(
            amountOfCharacter / ((float) READ_CHARACTER_PER_SECOND) * fraction * MILLIS_PER_SECOND),
        MINIMUM_TIMED_MESSAGE_DURATION_MILLISECOND);
  }

  /** Gets intervals to blink the cursor. */
  public static String[] getAvailableBlinkingIntervalsMs(Context context) {
    return context.getResources().getStringArray(R.array.blinking_interval_entries_values);
  }

  /** Reads the interval to blink the cursor. */
  public static int readBlinkingIntervalMs(Context context) {
    final String interval =
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
            .getString(
                context.getString(R.string.pref_bd_blinking_interval_key),
                BLINKING_INTERVAL_MS_DEFAULT);
    if (Arrays.stream(getAvailableBlinkingIntervalsMs(context)).anyMatch(s -> s.equals(interval))) {
      return Integer.parseInt(interval);
    }
    return Integer.parseInt(BLINKING_INTERVAL_MS_DEFAULT);
  }

  /** Reads whether the cursor is shown on items that aren't editable. */
  /** Whether math on a braille display is in Nemeth Code rather than UEB technical notation. */
  public static boolean readMathCodeIsNemeth(Context context) {
    String value =
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
            .getString(
                context.getString(R.string.pref_bd_math_code_key),
                context.getString(R.string.pref_bd_math_code_default));
    return context.getString(R.string.pref_bd_math_code_nemeth).equals(value);
  }

  /** Whether LaTeX in items is shown as math braille rather than as its characters. */
  public static boolean readLatexAsMath(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_bd_latex_as_math_key),
            context.getResources().getBoolean(R.bool.pref_bd_latex_as_math_default));
  }

  /** Reads whether styled letters, such as mathematical bold letters, show as plain letters. */
  public static boolean readPlainStyledLetters(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_bd_plain_styled_letters_key),
            context.getResources().getBoolean(R.bool.pref_bd_plain_styled_letters_default));
  }

  /** Reads the dots of the cursor on a braille display, such as "78" for dots 7 and 8. */
  public static String readCursorDots(Context context) {
    String dots =
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
            .getString(
                context.getString(R.string.pref_bd_cursor_dots_key),
                context.getString(R.string.pref_bd_cursor_dots_default));
    return dots == null || !dots.matches("[1-8]+")
        ? context.getString(R.string.pref_bd_cursor_dots_default)
        : dots;
  }

  /** Reads the dots that show the review cursor on a braille display that follows it. */
  public static String readReviewCursorDots(Context context) {
    String dots =
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
            .getString(
                context.getString(R.string.pref_bd_review_cursor_dots_key),
                context.getString(R.string.pref_bd_review_cursor_dots_default));
    return dots == null || !dots.matches("[1-8]+")
        ? context.getString(R.string.pref_bd_review_cursor_dots_default)
        : dots;
  }

  /** Reads whether a braille display keeps words whole when it moves to the next line. */
  public static boolean readWordWrap(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_bd_word_wrap_key),
            context.getResources().getBoolean(R.bool.pref_bd_word_wrap_default));
  }

  /** Reads whether a braille display shows the word at the cursor of a text field uncontracted. */
  public static boolean readUncontractedWordAtCursor(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_bd_uncontracted_word_at_cursor_key),
            context.getResources().getBoolean(R.bool.pref_bd_uncontracted_word_at_cursor_default));
  }

  /** Reads where the status cell of a braille display is: "off", "left" or "right". */
  public static String readStatusCell(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getString(
            context.getString(R.string.pref_bd_status_cell_key),
            context.getString(R.string.pref_bd_status_cell_default));
  }

  /** Reads whether SandFly speech is turned off while a braille display is connected. */
  public static boolean readMuteSpeechWithDisplay(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(context.getString(R.string.pref_bd_mute_speech_key), false);
  }

  /** Reads whether touch is locked while a braille display is connected. */
  public static boolean readLockTouchWithDisplay(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(context.getString(R.string.pref_bd_lock_touch_key), false);
  }

  /** The braille display shows SandFly focus. */
  public static final String BRAILLE_FOLLOWS_FOCUS = "sandfly_focus";

  /** The braille display shows the object that braille object navigation moved to, or focus. */
  public static final String BRAILLE_FOLLOWS_OBJECT_NAVIGATION = "object_navigation";

  /** The braille display shows the review cursor's line. */
  public static final String BRAILLE_FOLLOWS_REVIEW = "review_cursor";

  /** The braille display's focus moves only by braille commands. */
  public static final String BRAILLE_FOLLOWS_NOTHING = "nothing";

  /**
   * Reads what the braille focus follows: "sandfly_focus", "review_cursor", "object_navigation" or
   * "nothing".
   */
  public static String readBrailleFollows(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getString(
            context.getString(R.string.pref_bd_braille_follows_key),
            context.getString(R.string.pref_bd_braille_follows_default));
  }

  /** Split braille shows what SandFly speaks. */
  public static final String SPLIT_BRAILLE_SPEECH = "speech";

  /** Split braille shows Live Caption's captions. */
  public static final String SPLIT_BRAILLE_LIVE_CAPTION = "live_caption";

  /** Reads what the split part of a braille display shows: "off", "speech" or "live_caption". */
  public static String readSplitBraille(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getString(
            context.getString(R.string.pref_bd_split_braille_key),
            context.getString(R.string.pref_bd_split_braille_default));
  }

  /** Reads whether a routing key in a text field speaks the character it moves the cursor to. */
  public static boolean readSpeakCharacterAtRouting(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(context.getString(R.string.pref_bd_speak_character_at_routing_key), false);
  }

  /** Reads the cells per item of item overview on a braille display, or 0 when it is off. */
  public static int readItemOverviewCells(Context context) {
    String value =
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
            .getString(
                context.getString(R.string.pref_bd_item_overview_key),
                context.getString(R.string.pref_bd_item_overview_default));
    try {
      return Math.max(0, Integer.parseInt(value));
    } catch (NumberFormatException e) {
      return 0;
    }
  }

  /**
   * Turns item overview on with the cells per item it last had, 10 the first time, or off.
   * Returns whether it is on.
   */
  public static boolean toggleItemOverview(Context context) {
    SharedPreferences prefs = getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME);
    int cells = readItemOverviewCells(context);
    SharedPreferences.Editor editor = prefs.edit();
    if (cells > 0) {
      editor.putString(context.getString(R.string.pref_bd_item_overview_last_key), "" + cells);
      editor.putString(context.getString(R.string.pref_bd_item_overview_key), "0");
    } else {
      editor.putString(
          context.getString(R.string.pref_bd_item_overview_key),
          prefs.getString(context.getString(R.string.pref_bd_item_overview_last_key), "10"));
    }
    editor.apply();
    return cells == 0;
  }

  /** Reads whether displays from other apps show the cells of the braille display in use. */
  public static boolean readMirrorDisplays(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(context.getString(R.string.pref_bd_mirror_displays_key), false);
  }

  public static void writeMirrorDisplays(Context context, boolean mirror) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_bd_mirror_displays_key), mirror)
        .apply();
  }

  public static boolean isMirrorDisplaysKey(Context context, String key) {
    return context.getString(R.string.pref_bd_mirror_displays_key).equals(key);
  }

  /** Reads whether the dots of a cell are typed one key press at a time on a braille display. */
  public static boolean readDisplayOneDotAtATime(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(context.getString(R.string.pref_bd_one_dot_at_a_time_key), false);
  }

  public static boolean readCursorOnNonEditable(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_bd_cursor_on_non_editable_key),
            CURSOR_ON_NON_EDITABLE_DEFAULT);
  }

  /** Adds count when switching braille grade. */
  public static void writeSwitchContactedCount(Context context) {
    int count = readSwitchContractedCount(context) + 1;
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putInt(
            context.getString(R.string.pref_bd_switch_contracted_count_key),
            min(MAX_SWITCH_BRAILLE_GRADE_COUNT + 1, count))
        .apply();
  }

  /** Reads whether to announce tips when switching braille grade. */
  public static boolean readAnnounceSwitchContracted(Context context) {
    return readSwitchContractedCount(context) <= MAX_SWITCH_BRAILLE_GRADE_COUNT;
  }

  private static int readSwitchContractedCount(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getInt(context.getString(R.string.pref_bd_switch_contracted_count_key), 0);
  }

  /** Writes the interval to blink the cursor. */
  public static void writeBlinkingIntervalMs(Context context, int interval) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putString(
            context.getString(R.string.pref_bd_blinking_interval_key), String.valueOf(interval))
        .apply();
  }

  /** Reads the auto scroll duration. */
  public static int readAutoScrollDuration(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getInt(
            context.getString(R.string.pref_bd_auto_scroll_duration_key),
            AUTO_SCROLL_DURATION_MS_DEFAULT);
  }

  /** Writes the auto scroll duration. */
  public static void writeAutoScrollDuration(Context context, int durationMs) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putInt(
            context.getString(R.string.pref_bd_auto_scroll_duration_key),
            Ints.constrainToRange(
                durationMs, MINIMUM_AUTO_SCROLL_DURATION_MS, MAXIMUM_AUTO_SCROLL_DURATION_MS))
        .apply();
  }

  /** Increases the auto scroll duration. */
  public static void increaseAutoScrollDuration(Context context) {
    writeAutoScrollDuration(
        context, readAutoScrollDuration(context) + AUTO_SCROLL_DURATION_INTERVAL_MS);
  }

  /** Increases the auto scroll duration. */
  public static void decreaseAutoScrollDuration(Context context) {
    writeAutoScrollDuration(
        context, readAutoScrollDuration(context) - AUTO_SCROLL_DURATION_INTERVAL_MS);
  }

  /** Reads whether to auto adjust duration. */
  public static boolean readAutoAdjustDurationEnable(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_bd_auto_adjust_duration_enable_key),
            AUTO_ADJUST_DURATION_ENABLE_DEFAULT);
  }

  /** Writes the enable state of auto adjust duration. */
  public static void writeAutoAdjustDurationEnable(Context context, boolean enable) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_bd_auto_adjust_duration_enable_key), enable)
        .apply();
  }

  /** Reads whether to show popup message. */
  public static boolean readPopupMessageEnabled(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_bd_popup_announcement_key), POPUP_MESSAGE_DEFAULT);
  }

  /** Writes whether to show popup message. */
  public static void writePopupMessageEnabled(Context context, boolean enabled) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_bd_popup_announcement_key), enabled)
        .apply();
  }

  /** Reads whether to save popup message. */
  public static boolean readPopupMessageHistoryEnabled(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(
            context.getString(R.string.pref_bd_popup_announcement_history_key),
            POPUP_MESSAGE_HISTORY_DEFAULT);
  }

  /** Writes whether to save popup message. */
  public static void writePopupMessageHistoryEnabled(Context context, boolean enabled) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_bd_popup_announcement_history_key), enabled)
        .apply();
  }

  /** What the pin graphic area of a Dot Pad shows. */
  public enum GraphicArea {
    TEXT,
    FOCUSED_IMAGE
  }

  /** Reads whether the braille display shows what SandFly speaks instead of the focused item. */
  public static boolean readShowSpeech(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(context.getString(R.string.pref_bd_show_speech_key), false);
  }

  /** Writes whether the braille display shows what SandFly speaks. */
  public static void writeShowSpeech(Context context, boolean show) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_bd_show_speech_key), show)
        .apply();
  }

  /** Reads whether the other rows of a multi-line display show the items after the focused one. */
  public static boolean readFollowingItemsEnabled(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(context.getString(R.string.pref_bd_following_items_key), true);
  }

  /** Reads what the pin graphic area of a Dot Pad shows. */
  public static GraphicArea readGraphicArea(Context context) {
    String value =
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
            .getString(
                context.getString(R.string.pref_bd_graphic_area_key),
                context.getString(R.string.pref_bd_graphic_area_text));
    if (context.getString(R.string.pref_bd_graphic_area_focused_image).equals(value)) {
      return GraphicArea.FOCUSED_IMAGE;
    }
    return GraphicArea.TEXT;
  }

  /** Reads whether to show captions. */
  public static boolean readCaptionEnabled(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(context.getString(R.string.pref_bd_caption_key), CAPTION_DEFAULT);
  }

  /** Writes whether to show captions. */
  public static void writeCaptionEnabled(Context context, boolean enabled) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_bd_caption_key), enabled)
        .apply();
  }

  /** Write whether to show caption tutorial dialog. */
  public static void writeShowCaptionTutorialDialogAgain(Context context, boolean showAgain) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(
            context.getString(R.string.pref_bd_show_caption_tutorial_dialog_again), showAgain)
        .apply();
  }

  /** Reads whether to show caption tutorial dialog. */
  public static boolean readShowCaptionTutorialDialogAgain(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(context.getString(R.string.pref_bd_show_caption_tutorial_dialog_again), true);
  }

  /** Writes last time to show caption tutorial dialog. */
  public static void writeShowCaptionTime(Context context, long time) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putLong(context.getString(R.string.pref_bd_show_caption_tutorial_dialog_timestamp), time)
        .apply();
  }

  /** Reads last time to show caption tutorial dialog. */
  public static Instant readShowCaptionTime(Context context) {
    return Instant.ofEpochMilli(
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
            .getLong(
                context.getString(R.string.pref_bd_show_caption_tutorial_dialog_timestamp), 0));
  }

  /**
   * Writes gesture action mappings. If the list is empty, the action is removed from preferences.
   */
  public static void writeGestureAction(
      Context context, Pair<BrailleImeAction, List<String>> actionGesturPair) {
    writeGestureAction(context, actionGesturPair, /* oneHanded= */ false);
  }

  /**
   * Writes gesture action mappings of the gestures in use, or with {@code oneHanded} of the
   * one-handed gestures. If the list is empty, the action is removed from preferences.
   */
  public static void writeGestureAction(
      Context context, Pair<BrailleImeAction, List<String>> actionGesturPair, boolean oneHanded) {
    Map<BrailleImeAction, List<String>> actionGestureMap = readGestureActionMap(context, oneHanded);
    if (actionGesturPair.second.isEmpty()) {
      actionGestureMap.remove(actionGesturPair.first);
    } else {
      actionGestureMap.put(actionGesturPair.first, actionGesturPair.second);
    }
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putString(gestureActionKey(context, oneHanded), new Gson().toJson(actionGestureMap))
        .apply();
  }

  /** Resets gesture action mapping. */
  public static void resetGestureAction(Context context, BrailleImeAction action) {
    resetGestureAction(context, action, /* oneHanded= */ false);
  }

  /** Resets gesture action mapping, of the one-handed gestures with {@code oneHanded}. */
  public static void resetGestureAction(
      Context context, BrailleImeAction action, boolean oneHanded) {
    Map<BrailleImeAction, List<String>> actionGestureMap = readGestureActionMap(context, oneHanded);
    actionGestureMap.remove(action);
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putString(gestureActionKey(context, oneHanded), new Gson().toJson(actionGestureMap))
        .apply();
  }

  /** Resets all gesture action map. */
  public static void resetAllGestureActionMap(Context context) {
    resetAllGestureActionMap(context, /* oneHanded= */ false);
  }

  /**
   * Resets all gesture action map, of the one-handed gestures with {@code oneHanded}, and takes the
   * SandFly commands off the gestures.
   */
  public static void resetAllGestureActionMap(Context context, boolean oneHanded) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .remove(gestureActionKey(context, oneHanded))
        .remove(gestureCommandKey(context, oneHanded))
        .apply();
  }

  /**
   * The SandFly commands given to braille gestures, by gesture ID, of the one-handed gestures with
   * {@code oneHanded}. The values are command values, as for touch gestures.
   */
  public static Map<String, String> readGestureCommandMap(Context context, boolean oneHanded) {
    String raw =
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
            .getString(gestureCommandKey(context, oneHanded), "");
    Map<String, String> map = null;
    try {
      Type type = new TypeToken<LinkedHashMap<String, String>>() {}.getType();
      map = new Gson().fromJson(raw, type);
    } catch (RuntimeException e) {
      android.util.Log.w("BrailleUserPreferences", "Unreadable braille gesture commands: " + e);
    }
    return map == null ? new LinkedHashMap<>() : map;
  }

  /** Gives the gesture {@code gestureId} the SandFly command {@code value}, or none with null. */
  public static void writeGestureCommand(
      Context context, String gestureId, @Nullable String value, boolean oneHanded) {
    Map<String, String> map = readGestureCommandMap(context, oneHanded);
    if (value == null) {
      map.remove(gestureId);
    } else {
      map.put(gestureId, value);
    }
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putString(gestureCommandKey(context, oneHanded), new Gson().toJson(map))
        .apply();
  }

  private static String gestureCommandKey(Context context, boolean oneHanded) {
    String key = context.getString(R.string.pref_brailleime_gesture_commands_key);
    return oneHanded ? key + "_one_handed" : key;
  }

  /** Reads gesture action map. */
  public static Map<BrailleImeAction, List<String>> readGestureActionMap(Context context) {
    return readGestureActionMap(context, /* oneHanded= */ false);
  }

  /**
   * Reads gesture action map, of the one-handed gestures with {@code oneHanded}, which the slate
   * layouts and building cells one dot at a time use.
   */
  public static Map<BrailleImeAction, List<String>> readGestureActionMap(
      Context context, boolean oneHanded) {
    String raw =
        getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
            .getString(gestureActionKey(context, oneHanded), "");
    Type type = new TypeToken<HashMap<BrailleImeAction, List<String>>>() {}.getType();
    Map<BrailleImeAction, List<String>> map = new Gson().fromJson(raw, type);
    return map == null ? new HashMap<>() : map;
  }

  private static String gestureActionKey(Context context, boolean oneHanded) {
    String key = context.getString(R.string.pref_bd_gesture_action_key);
    return oneHanded ? key + "_one_handed" : key;
  }

  /**
   * Whether the braille keyboard uses the one-handed gestures: with a slate layout, or with cells
   * built one dot at a time.
   */
  public static boolean readOneHandedGestures(Context context) {
    return readBuildsCells(context);
  }

  /**
   * Whether the braille keyboard builds each cell from dots typed one at a time: with the setting
   * on, and always with a slate layout.
   */
  public static boolean readBuildsCells(Context context) {
    return readOneDotAtATime(context) || readLayoutMode(context).isSlate();
  }

  /** Writes whether to show change gesture intro again. */
  public static void writeChangeGestureIntroNeverShow(Context context) {
    getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_brailleime_change_gesture_intro_again), true)
        .apply();
  }

  /** Reads whether to show change gesture intro again. */
  public static boolean readChangeGestureIntroNeverShow(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(context.getString(R.string.pref_brailleime_change_gesture_intro_again), false);
  }

  /** Reads whether to show command change dialog. */
  public static boolean readShowCommandChangeDialog(Context context) {
    return getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .getBoolean(context.getString(R.string.pref_bd_show_command_change_dialog), false);
  }

  /** Reads whether to show command change dialog. */
  public static void writeShowCommandChangeDialog(Context context, boolean showDialog) {
    SharedPreferencesUtils.getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .putBoolean(context.getString(R.string.pref_bd_show_command_change_dialog), showDialog)
        .apply();
  }

  @VisibleForTesting
  public static void testing_resetCurrentVersion(Context context) {
    currentVersion = -1;
    SharedPreferencesUtils.getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME)
        .edit()
        .remove(SHARED_PREFS_VERSION)
        .apply();
  }
}
