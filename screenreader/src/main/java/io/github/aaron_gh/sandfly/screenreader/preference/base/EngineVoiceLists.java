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

package io.github.aaron_gh.sandfly.screenreader.preference.base;

import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import androidx.fragment.app.Fragment;
import androidx.preference.ListPreference;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import io.github.aaron_gh.sandfly.screenreader.R;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * The Language and Voice settings of a voice: a voice profile's, or SandFly default's on the
 * Speech screen. Their lists are the languages and voices of the voice's engine, listed by starting
 * the engine while the screen is open. Call {@link #shutDown} when the screen closes.
 */
final class EngineVoiceLists {

  private static final String TAG = "EngineVoiceLists";

  /** How long the engine's voices are listed again for, after it starts. */
  private static final long VOICE_LISTING_MS = 15_000;

  private static final long VOICE_LISTING_INTERVAL_MS = 500;

  private final Fragment fragment;
  private final SharedPreferences prefs;
  private final ListPreference languagePref;
  private final ListPreference voicePref;
  private final Handler mainHandler = new Handler(Looper.getMainLooper());

  private @Nullable TextToSpeech tts;
  private int ttsGeneration;

  /** The engine whose voices are listed, empty for the system's default, or null before any. */
  private @Nullable String loadedEngine;

  /** When the engine whose voices are listed started. */
  private long listingSince;

  /** The engine's voices, by language and then name, or null while they load. */
  private @Nullable List<Voice> voices;

  /**
   * Sets up {@code languagePref} and {@code voicePref}, whose keys are the settings of the voice's
   * language and voice in {@code prefs}.
   */
  EngineVoiceLists(
      Fragment fragment,
      SharedPreferences prefs,
      ListPreference languagePref,
      ListPreference voicePref) {
    this.fragment = fragment;
    this.prefs = prefs;
    this.languagePref = languagePref;
    this.voicePref = voicePref;
    languagePref.setOnPreferenceChangeListener(
        (preference, newValue) -> {
          String language = (String) newValue;
          String voice = voice();
          if (!voice.isEmpty() && !hasVoice(language, voice)) {
            voicePref.setValue("");
          }
          updateLists(language);
          return true;
        });
    voicePref.setOnPreferenceChangeListener(
        (preference, newValue) -> {
          String voice = (String) newValue;
          // A voice chosen with the engine's default language also sets the language, so that
          // what goes by the voice's language, such as switching braille tables, finds it.
          @Nullable String language = language().isEmpty() ? languageOfVoice(voice) : null;
          if (language == null) {
            return true;
          }
          // Saved together, so that the service applies the voice once.
          prefs
              .edit()
              .putString(languagePref.getKey(), language)
              .putString(voicePref.getKey(), voice)
              .apply();
          languagePref.setValue(language);
          voicePref.setValue(voice);
          updateLists(language);
          return false;
        });
  }

  /** The saved language: a language tag, or empty for the engine's default. */
  private String language() {
    return savedString(languagePref.getKey());
  }

  /** The saved voice's name, or empty for the language's default voice. */
  private String voice() {
    return savedString(voicePref.getKey());
  }

  private String savedString(String key) {
    try {
      String value = prefs.getString(key, "");
      return value == null ? "" : value;
    } catch (ClassCastException e) {
      return "";
    }
  }

  /** Shows the saved language and voice, as after they were changed elsewhere. */
  void showSaved() {
    String language = language();
    languagePref.setValue(language);
    voicePref.setValue(voice());
    updateLists(language);
  }

  /** Lists the voices of {@code engine} unless they are listed already. */
  void loadIfChanged(@Nullable String engine) {
    if (!Objects.equals(loadedEngine, engine == null ? "" : engine)) {
      load(engine);
    }
  }

  /**
   * Starts {@code engine}, or the system's default engine when it is empty or null, to list its
   * voices, which fill the language and voice lists.
   */
  void load(@Nullable String engine) {
    shutDownTts();
    loadedEngine = engine == null ? "" : engine;
    voices = null;
    updateLists(language());
    int generation = ++ttsGeneration;
    // An engine that can't be started reports so from inside the constructor, before tts is set,
    // so the result is handled once the constructor has returned.
    TextToSpeech.OnInitListener listener =
        status -> mainHandler.post(() -> onTtsReady(generation, status));
    tts =
        loadedEngine.isEmpty()
            ? new TextToSpeech(fragment.requireContext().getApplicationContext(), listener)
            : new TextToSpeech(
                fragment.requireContext().getApplicationContext(), listener, loadedEngine);
  }

  /** Stops listing voices and shuts down the engine started for it. */
  void shutDown() {
    mainHandler.removeCallbacksAndMessages(null);
    ttsGeneration++;
    shutDownTts();
  }

  private void onTtsReady(int generation, int status) {
    if (generation != ttsGeneration || tts == null || !fragment.isAdded()) {
      return;
    }
    if (status != TextToSpeech.SUCCESS) {
      shutDownTts();
      voices = new ArrayList<>();
      updateLists(language());
      return;
    }
    listingSince = SystemClock.uptimeMillis();
    listVoices(generation);
  }

  /**
   * Lists the engine's voices into the language and voice lists, and lists them again for {@link
   * #VOICE_LISTING_MS}, as an engine that has just started can list some or all of its voices
   * seconds later. The lists show as loading until the engine lists a voice.
   */
  private void listVoices(int generation) {
    TextToSpeech tts = this.tts;
    if (generation != ttsGeneration || tts == null || !fragment.isAdded()) {
      return;
    }
    List<Voice> loaded = new ArrayList<>();
    try {
      Set<Voice> engineVoices = tts.getVoices();
      if (engineVoices != null) {
        for (Voice voice : engineVoices) {
          // An engine may leave out a voice's language, which every list here needs.
          if (voice == null || voice.getName() == null || voice.getLocale() == null) {
            continue;
          }
          Set<String> features = voice.getFeatures();
          if (features == null
              || !features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) {
            loaded.add(voice);
          }
        }
      }
    } catch (RuntimeException e) {
      // The engine may have stopped.
      LogUtils.e(TAG, "Failed to list voices: %s", e.toString());
    }
    loaded.sort(
        Comparator.comparing((Voice voice) -> voice.getLocale().getDisplayName())
            .thenComparing(Voice::getName));
    boolean done = SystemClock.uptimeMillis() - listingSince >= VOICE_LISTING_MS;
    if ((!loaded.isEmpty() || done) && !sameVoices(loaded, voices)) {
      voices = loaded;
      updateLists(language());
    }
    if (done) {
      shutDownTts();
    } else {
      mainHandler.postDelayed(() -> listVoices(generation), VOICE_LISTING_INTERVAL_MS);
    }
  }

  private static boolean sameVoices(List<Voice> listed, @Nullable List<Voice> shown) {
    if (shown == null || listed.size() != shown.size()) {
      return false;
    }
    for (int i = 0; i < listed.size(); i++) {
      if (!listed.get(i).getName().equals(shown.get(i).getName())) {
        return false;
      }
    }
    return true;
  }

  private void shutDownTts() {
    if (tts != null) {
      try {
        tts.shutdown();
      } catch (RuntimeException e) {
        // Already stopped.
      }
      tts = null;
    }
  }

  /** Fills the language list, and the voice list with the voices in {@code language}. */
  private void updateLists(String language) {
    if (!fragment.isAdded()) {
      return;
    }
    List<Voice> voices = this.voices;
    languagePref.setEnabled(voices != null);
    voicePref.setEnabled(voices != null);
    if (voices == null) {
      languagePref.setSummary(R.string.voice_profile_loading);
      voicePref.setSummary(R.string.voice_profile_loading);
      return;
    }

    Map<String, String> languages = new LinkedHashMap<>();
    languages.put("", fragment.getString(R.string.voice_profile_engine_default));
    for (Voice voice : voices) {
      languages.put(voice.getLocale().toLanguageTag(), voice.getLocale().getDisplayName());
    }
    String currentLanguage = language();
    if (!languages.containsKey(currentLanguage)) {
      languages.put(
          currentLanguage,
          fragment.getString(
              R.string.voice_profile_not_installed,
              Locale.forLanguageTag(currentLanguage).getDisplayName()));
    }
    setEntries(languagePref, languages);

    Map<String, String> names = new LinkedHashMap<>();
    names.put("", fragment.getString(R.string.voice_profile_engine_default));
    for (Voice voice : voices) {
      String tag = voice.getLocale().toLanguageTag();
      if (language.isEmpty()) {
        names.put(
            voice.getName(),
            fragment.getString(
                R.string.voice_profile_voice_in_language,
                voice.getName(),
                voice.getLocale().getDisplayName()));
      } else if (tag.equals(language)) {
        names.put(voice.getName(), voice.getName());
      }
    }
    String currentVoice = voice();
    if (!names.containsKey(currentVoice) && !hasVoice(language, currentVoice)) {
      names.put(
          currentVoice, fragment.getString(R.string.voice_profile_not_installed, currentVoice));
    }
    setEntries(voicePref, names);
  }

  /** Returns the language tag of the engine's voice called {@code voice}, or null. */
  private @Nullable String languageOfVoice(String voice) {
    List<Voice> voices = this.voices;
    if (voices == null || voice.isEmpty()) {
      return null;
    }
    for (Voice candidate : voices) {
      if (candidate.getName().equals(voice)) {
        return candidate.getLocale().toLanguageTag();
      }
    }
    return null;
  }

  /** Whether the engine has {@code voice}, in {@code language} unless that is empty. */
  private boolean hasVoice(String language, String voice) {
    List<Voice> voices = this.voices;
    if (voices == null) {
      return true;
    }
    for (Voice candidate : voices) {
      if (candidate.getName().equals(voice)
          && (language.isEmpty() || candidate.getLocale().toLanguageTag().equals(language))) {
        return true;
      }
    }
    return false;
  }

  private static void setEntries(ListPreference list, Map<String, String> entries) {
    list.setEntries(entries.values().toArray(new CharSequence[0]));
    list.setEntryValues(entries.keySet().toArray(new CharSequence[0]));
    list.setSummary("%s");
  }
}
