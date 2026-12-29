/*
 * Copyright (C) 2012 Google Inc.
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

package io.github.aaron_gh.sandfly.braille.brailledisplay.controller;

import static io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences.BRAILLE_SHARED_PREFS_FILENAME;

import android.content.Context;
import android.content.SharedPreferences;
import io.github.aaron_gh.sandfly.braille.brailledisplay.R;
import io.github.aaron_gh.sandfly.braille.common.BrailleUserPreferences;
import io.github.aaron_gh.sandfly.braille.common.translate.BrailleLanguages.Code;
import io.github.aaron_gh.sandfly.braille.translate.BrailleTranslator;
import io.github.aaron_gh.sandfly.braille.translate.PlainLettersTranslator;
import io.github.aaron_gh.sandfly.braille.translate.SplitTranslator;
import io.github.aaron_gh.sandfly.braille.translate.TranslatorFactory;
import io.github.aaron_gh.sandfly.braille.translate.UncontractedWordAtCursorTranslator;
import com.google.common.base.Preconditions;
import java.util.ArrayList;
import java.util.List;

/**
 * Controls the translators used in the braille display.
 *
 * <p>Threading: This class is not thread safe, except {@link
 * TranslatorManager#getOutputTranslator()} may be called from any thread. Note that the result from
 * calling those functions may not be consistent while the selected tables change. This shouldn't be
 * a problem if a caller uses the callback API to re-translate the display content on configuration
 * changes.
 */
public class TranslatorManager implements SharedPreferences.OnSharedPreferenceChangeListener {
  private static final String TAG = "TranslatorManager";
  private final Context context;
  private final TranslatorFactory translatorFactory;
  private final SharedPreferences sharedPreferences;
  private volatile BrailleTranslator outputTranslator;
  private volatile BrailleTranslator inputTranslator;
  private final List<OutputCodeChangedListener> outputCodeChangedListeners = new ArrayList<>();
  private final List<InputCodeChangedListener> inputCodeChangedListeners = new ArrayList<>();

  /** Callback interface to be invoked when output code has changed. */
  public interface OutputCodeChangedListener {
    /**
     * Called when output code has changed, including when the translation service is initialized so
     * that code is available.
     */
    void onOutputCodeChanged();
  }

  /** Callback interface to be invoked when input code has changed. */
  public interface InputCodeChangedListener {
    /**
     * Called when output code has changed, including when the translation service is initialized so
     * that code is available.
     */
    void onInputCodeChanged();
  }

  /**
   * Constructs an instance, creating a connection to the translation service and setting up this
   * instance to provide tables for the current user configuration.
   */
  public TranslatorManager(final Context context) {
    this.context = context;
    translatorFactory = BrailleUserPreferences.readTranslatorFactory(context);
    sharedPreferences =
        BrailleUserPreferences.getSharedPreferences(context, BRAILLE_SHARED_PREFS_FILENAME);
  }

  /** Starts translator functions. */
  public void start() {
    sharedPreferences.registerOnSharedPreferenceChangeListener(this);
    updateInputTranslator();
    updateOutputTranslators();
  }

  /**
   * Frees resources used by this instance, most notably the connection to the translation service.
   */
  public void shutdown() {
    sharedPreferences.unregisterOnSharedPreferenceChangeListener(this);
    outputTranslator = null;
    inputTranslator = null;
  }

  /** Adds a listener to be called when output translation tables have changed. */
  public void addOnOutputTablesChangedListener(OutputCodeChangedListener listener) {
    outputCodeChangedListeners.add(listener);
  }

  /** Adds a listener to be called when inpput translation tables have changed. */
  public void addOnInputTablesChangedListener(InputCodeChangedListener listener) {
    inputCodeChangedListeners.add(listener);
  }

  /** Removes an output table change listener. */
  public void removeOnOutputTablesChangedListener(OutputCodeChangedListener listener) {
    outputCodeChangedListeners.remove(listener);
  }

  /** Removes an input table change listener. */
  public void removeOnInputTablesChangedListener(InputCodeChangedListener listener) {
    inputCodeChangedListeners.remove(listener);
  }

  /** Returns the translator to use on output. */
  public BrailleTranslator getOutputTranslator() {
    Preconditions.checkNotNull(outputTranslator, "Call start()");
    return outputTranslator;
  }

  /** Returns the translator to use on input. */
  public BrailleTranslator getInputTranslator() {
    Preconditions.checkNotNull(inputTranslator, "Call start()");
    return inputTranslator;
  }

  @Override
  public void onSharedPreferenceChanged(SharedPreferences prefs, String key) {
    if (context.getString(R.string.pref_bd_output_code).equals(key)) {
      updateOutputTranslators();
      if (BrailleUserPreferences.readCurrentActiveInputCodeAndCorrect(context).isInputOnly()) {
        updateInputTranslator();
      }
    } else if (context.getString(R.string.pref_brailleime_translator_code).equals(key)
        || context.getString(R.string.pref_bd_uncontracted_word_at_cursor_key).equals(key)) {
      updateInputTranslator();
    } else if (context.getString(R.string.pref_bd_plain_styled_letters_key).equals(key)) {
      updateOutputTranslators();
    } else if (context.getString(R.string.pref_braille_contracted_mode).equals(key)) {
      updateOutputTranslators();
      updateInputTranslator();
    } else if (context.getString(R.string.pref_bd_secondary_output_code).equals(key)
        || context.getString(R.string.pref_brailleime_translator_codes_preferred).equals(key)) {
      // The secondary table is one of the preferred tables.
      updateOutputTranslators();
    }
  }

  private void updateOutputTranslators() {
    Code code = BrailleUserPreferences.readCurrentActiveOutputCodeAndCorrect(context);
    boolean contracted = BrailleUserPreferences.readContractedMode(context);
    Code secondaryCode = BrailleUserPreferences.readSecondaryOutputCode(context);
    BrailleTranslator newTranslator =
        translatorFactory.create(
            context,
            code.name(),
            contracted,
            secondaryCode == null ? null : secondaryCode.name());
    if (BrailleUserPreferences.readPlainStyledLetters(context)) {
      newTranslator = new PlainLettersTranslator(newTranslator);
    }
    boolean changed = !newTranslator.equals(outputTranslator);
    outputTranslator = newTranslator;
    if (changed) {
      callOnOutputCodeChangedListeners();
    }
  }

  private void updateInputTranslator() {
    Code code = BrailleUserPreferences.readCurrentActiveInputCodeAndCorrect(context);
    boolean contracted = BrailleUserPreferences.readContractedMode(context);
    BrailleTranslator newTranslator = createInputTranslator(code, contracted);
    if (contracted && BrailleUserPreferences.readUncontractedWordAtCursor(context)) {
      newTranslator =
          new UncontractedWordAtCursorTranslator(
              newTranslator, createInputTranslator(code, /* contracted= */ false));
    }
    boolean changed = !newTranslator.equals(inputTranslator);
    inputTranslator = newTranslator;
    if (changed) {
      callOnInputCodeChangedListeners();
    }
  }

  private void callOnOutputCodeChangedListeners() {
    for (OutputCodeChangedListener listener : outputCodeChangedListeners) {
      listener.onOutputCodeChanged();
    }
  }

  private BrailleTranslator createInputTranslator(Code code, boolean contracted) {
    BrailleTranslator translator = translatorFactory.create(context, code.name(), contracted);
    if (code.isInputOnly()) {
      // A typing-only table, such as Unicode braille, has no braille for the text of the field,
      // which is shown in the reading table instead.
      Code outputCode = BrailleUserPreferences.readCurrentActiveOutputCodeAndCorrect(context);
      translator =
          new SplitTranslator(
              translator, translatorFactory.create(context, outputCode.name(), contracted));
    }
    return translator;
  }

  private void callOnInputCodeChangedListeners() {
    for (InputCodeChangedListener listener : inputCodeChangedListeners) {
      listener.onInputCodeChanged();
    }
  }
}
