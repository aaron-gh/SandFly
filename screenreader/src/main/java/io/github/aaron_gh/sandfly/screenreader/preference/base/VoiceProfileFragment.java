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

package io.github.aaron_gh.sandfly.screenreader.preference.base;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;
import androidx.preference.SeekBarPreference;
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySeekBarPreference;
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuiteListPreference;
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreference;
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuiteSwitchPreference;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.actor.SpeechRateAndPitchActor;
import io.github.aaron_gh.sandfly.screenreader.speech.SpeechRateBoostNames;
import io.github.aaron_gh.sandfly.screenreader.speech.VoiceProfileNames;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech;
import io.github.aaron_gh.sandfly.utils.output.SpeechRateBoost;
import io.github.aaron_gh.sandfly.utils.output.VoiceProfileSample;
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles;
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles.VoiceProfile;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntFunction;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * One voice profile's settings: its name, engine, language, voice, volume, rate, pitch, and whether
 * it sends long text a sentence at a time. The languages and voices are the ones its engine has,
 * listed by starting the engine while the screen is open.
 */
public class VoiceProfileFragment extends SandFlyBaseFragment {

  /** The ID of the profile to show. */
  static final String ARG_PROFILE_ID = "profile_id";

  private SharedPreferences prefs;
  private String id = "";

  /** The Language and Voice settings, or null if the profile doesn't exist. */
  private @Nullable EngineVoiceLists voiceLists;
  private @Nullable Preference moveUp;
  private @Nullable Preference moveDown;
  private @Nullable Preference equalizer;
  private @Nullable Preference googleNewerModel;
  private @Nullable ListPreference rateBoost;

  /** Says the sample for Play sample, or null until it is first pressed. */
  private @Nullable VoiceProfileSample sample;

  // The rate, pitch and equalizer also change from gestures and the reading controls.
  private final OnSharedPreferenceChangeListener prefsListener =
      (sharedPrefs, key) -> {
        if (key != null && key.startsWith(VoiceProfiles.key(id, ""))) {
          updateSeekBars();
          updateRateBoost();
          updateEqualizerSummary();
        }
      };

  @Override
  public CharSequence getTitle() {
    Bundle args = getArguments();
    String profileId = (args == null) ? "" : args.getString(ARG_PROFILE_ID, "");
    Context context = requireContext();
    return VoiceProfileNames.nameOf(
        context, SharedPreferencesUtils.getSharedPreferences(context), profileId);
  }

  @Override
  public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    Context context = requireContext();
    prefs = SharedPreferencesUtils.getSharedPreferences(context);
    Bundle args = getArguments();
    id = (args == null) ? "" : args.getString(ARG_PROFILE_ID, "");
    // Backtalk's settings are in device protected storage. Without this, the profile would be
    // saved to a second settings file, which the service moves over the real one when it starts,
    // losing every other setting.
    getPreferenceManager().setStorageDeviceProtected();
    PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(context);
    setPreferenceScreen(screen);
    if (!VoiceProfiles.ids(prefs).contains(id)) {
      return;
    }

    addName(context, screen);
    addEngine(context, screen);
    EngineVoiceLists lists =
        new EngineVoiceLists(
            this,
            prefs,
            addList(
                context, screen, VoiceProfiles.LANGUAGE, R.string.title_pref_voice_profile_language),
            addList(context, screen, VoiceProfiles.VOICE, R.string.title_pref_voice_profile_voice));
    voiceLists = lists;
    addSeekBar(
        new AccessibilitySeekBarPreference(context),
        screen,
        VoiceProfiles.VOLUME,
        R.string.title_pref_speech_volume,
        getResources().getInteger(R.integer.pref_speech_volume_min),
        /* max= */ 100,
        Integer::toString);
    addSeekBar(
        new SpeechRatePreference(context),
        screen,
        VoiceProfiles.RATE,
        R.string.title_pref_sandfly_speech_rate,
        TextToSpeechSettingsFragment.toPercent(SpeechRateAndPitchActor.RATE_MINIMUM),
        TextToSpeechSettingsFragment.toPercent(SpeechRateAndPitchActor.RATE_MAXIMUM),
        TextToSpeechSettingsFragment::fromPercent);
    ListPreference boost = new AccessibilitySuiteListPreference(context);
    boost.setKey(SpeechRateBoost.key(id));
    boost.setDefaultValue(SpeechRateBoost.OFF);
    boost.setTitle(R.string.title_pref_speech_rate_boost);
    boost.setDialogTitle(R.string.title_pref_speech_rate_boost);
    boost.setSummaryProvider(ListPreference.SimpleSummaryProvider.getInstance());
    boost.setIconSpaceReserved(false);
    screen.addPreference(boost);
    SpeechRateBoostNames.setUp(context, boost);
    rateBoost = boost;
    addSeekBar(
        new AccessibilitySeekBarPreference(context),
        screen,
        VoiceProfiles.PITCH,
        R.string.title_pref_speech_pitch,
        TextToSpeechSettingsFragment.toPercent(SpeechRateAndPitchActor.PITCH_MINIMUM),
        TextToSpeechSettingsFragment.toPercent(SpeechRateAndPitchActor.PITCH_MAXIMUM),
        TextToSpeechSettingsFragment::fromPercent);

    Preference playSample = new AccessibilitySuitePreference(context);
    playSample.setTitle(R.string.title_pref_voice_profile_play_sample);
    playSample.setPersistent(false);
    playSample.setIconSpaceReserved(false);
    playSample.setOnPreferenceClickListener(
        preference -> {
          playSample();
          return true;
        });
    screen.addPreference(playSample);

    if (!FormFactorUtils.isAndroidWear()) {
      // Watches have no low-latency audio, which the equalizer needs.
      equalizer = new AccessibilitySuitePreference(context);
      equalizer.setTitle(R.string.title_pref_speech_equalizer);
      equalizer.setPersistent(false);
      equalizer.setIconSpaceReserved(false);
      SpeechEqualizerFragment.setUp(equalizer, id);
      screen.addPreference(equalizer);
    }

    AccessibilitySuiteSwitchPreference phrases = new AccessibilitySuiteSwitchPreference(context);
    phrases.setKey(VoiceProfiles.key(id, VoiceProfiles.PHRASES));
    phrases.setDefaultValue(false);
    phrases.setTitle(R.string.title_pref_speak_in_phrases);
    phrases.setSummary(R.string.summary_pref_speak_in_phrases);
    phrases.setIconSpaceReserved(false);
    screen.addPreference(phrases);

    googleNewerModel = new AccessibilitySuiteSwitchPreference(context);
    googleNewerModel.setKey(VoiceProfiles.key(id, VoiceProfiles.GOOGLE_NEWER_MODEL));
    googleNewerModel.setDefaultValue(false);
    googleNewerModel.setTitle(R.string.title_pref_google_newer_voice_model);
    googleNewerModel.setIconSpaceReserved(false);
    screen.addPreference(googleNewerModel);
    updateGoogleModelVisibility(profile().engine());

    AccessibilitySuiteSwitchPreference keepStarted = new AccessibilitySuiteSwitchPreference(context);
    keepStarted.setKey(VoiceProfiles.key(id, VoiceProfiles.KEEP_STARTED));
    keepStarted.setDefaultValue(false);
    keepStarted.setTitle(R.string.title_pref_voice_profile_keep_engine_started);
    keepStarted.setIconSpaceReserved(false);
    screen.addPreference(keepStarted);

    if (FormFactorUtils.isAndroidWear()) {
      // Phones move profiles in the list, by dragging or with actions; watches move them here.
      moveUp = addMove(context, screen, R.string.voice_profile_move_up, -1);
      moveDown = addMove(context, screen, R.string.voice_profile_move_down, 1);
      updateMoves();
    }

    Preference delete = new AccessibilitySuitePreference(context);
    delete.setTitle(R.string.title_pref_delete_voice_profile);
    delete.setPersistent(false);
    delete.setIconSpaceReserved(false);
    delete.setOnPreferenceClickListener(
        preference -> {
          confirmDelete();
          return true;
        });
    screen.addPreference(delete);

    lists.load(profile().engine());
  }

  @Override
  public void onResume() {
    super.onResume();
    prefs.registerOnSharedPreferenceChangeListener(prefsListener);
    updateSeekBars();
    updateEqualizerSummary();
  }

  private void updateEqualizerSummary() {
    if (equalizer != null) {
      equalizer.setSummary(SpeechEqualizerFragment.summary(requireContext(), prefs, id));
    }
  }

  @Override
  public void onPause() {
    super.onPause();
    prefs.unregisterOnSharedPreferenceChangeListener(prefsListener);
    if (sample != null) {
      sample.stop();
    }
  }

  @Override
  public void onDestroy() {
    super.onDestroy();
    if (voiceLists != null) {
      voiceLists.shutDown();
    }
    if (sample != null) {
      sample.shutdown();
      sample = null;
    }
  }

  /**
   * Says a sample sentence with this profile as it is set, in the profile's language where SandFly
   * has the sentence in it.
   */
  private void playSample() {
    if (!VoiceProfiles.ids(prefs).contains(id)) {
      return;
    }
    VoiceProfile profile = profile();
    Context context = requireContext();
    if (sample == null) {
      sample = new VoiceProfileSample(context);
    }
    sample.play(
        prefs,
        profile,
        sampleText(context, profile.language()),
        () -> {
          if (isAdded()) {
            getListView().announceForAccessibility(getString(R.string.voice_profile_sample_failed));
          }
        });
  }

  private static String sampleText(Context context, String language) {
    if (language.isEmpty()) {
      return context.getString(R.string.voice_profile_sample_text);
    }
    Configuration configuration = new Configuration(context.getResources().getConfiguration());
    configuration.setLocale(Locale.forLanguageTag(language));
    return context
        .createConfigurationContext(configuration)
        .getString(R.string.voice_profile_sample_text);
  }

  private Preference addMove(Context context, PreferenceScreen screen, int titleResId, int step) {
    Preference move = new AccessibilitySuitePreference(context);
    move.setTitle(titleResId);
    move.setPersistent(false);
    move.setIconSpaceReserved(false);
    move.setOnPreferenceClickListener(
        preference -> {
          move(step);
          return true;
        });
    screen.addPreference(move);
    return move;
  }

  /** Moves this profile {@code step} places down the list, and says where it went. */
  private void move(int step) {
    List<String> ids = VoiceProfiles.ids(prefs);
    int from = ids.indexOf(id);
    int to = from + step;
    if (from < 0 || to < 0 || to >= ids.size()) {
      return;
    }
    String neighbour = ids.get(to);
    ids.remove(from);
    ids.add(to, id);
    VoiceProfiles.setOrder(prefs, ids);
    updateMoves();
    int movedResId =
        (step < 0) ? R.string.voice_profile_moved_above : R.string.voice_profile_moved_below;
    getListView()
        .announceForAccessibility(
            getString(movedResId, VoiceProfileNames.nameOf(requireContext(), prefs, neighbour)));
  }

  /** Nothing moves above Backtalk default or below the last profile. */
  private void updateMoves() {
    if (moveUp == null || moveDown == null) {
      return;
    }
    List<String> ids = VoiceProfiles.ids(prefs);
    int position = ids.indexOf(id);
    moveUp.setEnabled(position > 0);
    moveDown.setEnabled(position >= 0 && position < ids.size() - 1);
  }

  private VoiceProfile profile() {
    return VoiceProfiles.read(prefs, id);
  }

  private void addName(Context context, PreferenceScreen screen) {
    Preference name = new AccessibilitySuitePreference(context);
    name.setTitle(R.string.title_pref_voice_profile_name);
    name.setSummary(VoiceProfileNames.nameOf(context, prefs, id));
    name.setPersistent(false);
    name.setIconSpaceReserved(false);
    name.setOnPreferenceClickListener(
        preference -> {
          askForName(preference);
          return true;
        });
    screen.addPreference(name);
  }

  private void askForName(Preference namePref) {
    Context context = requireContext();
    VoiceProfilesFragment.askForName(
        context,
        prefs,
        R.string.title_pref_voice_profile_name,
        id,
        VoiceProfileNames.nameOf(context, prefs, id),
        name -> {
          if (VoiceProfiles.rename(prefs, id, name, getString(R.string.voice_profile_default))) {
            String saved = profile().name();
            namePref.setSummary(saved);
            requireActivity().setTitle(saved);
          }
        });
  }

  /** Shows Keep Google's newer voice model only while the profile's engine is Google's. */
  private void updateGoogleModelVisibility(String engine) {
    if (googleNewerModel != null) {
      googleNewerModel.setVisible(
          Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
              && FailoverTextToSpeech.isGoogleEngine(requireContext(), engine));
    }
  }

  private void addEngine(Context context, PreferenceScreen screen) {
    List<String> engines = FailoverTextToSpeech.getInstalledTtsEngines(context.getPackageManager());
    String current = profile().engine();
    List<CharSequence> entries = new ArrayList<>();
    List<CharSequence> values = new ArrayList<>();
    for (String engine : engines) {
      entries.add(FailoverTextToSpeech.getEngineDisplayName(context, engine));
      values.add(engine);
    }
    if (!current.isEmpty() && !engines.contains(current)) {
      entries.add(getString(R.string.voice_profile_not_installed, current));
      values.add(current);
    }
    ListPreference enginePref =
        addList(context, screen, VoiceProfiles.ENGINE, R.string.title_pref_tts_engine);
    enginePref.setEntries(entries.toArray(new CharSequence[0]));
    enginePref.setEntryValues(values.toArray(new CharSequence[0]));
    enginePref.setSummary("%s");
    enginePref.setOnPreferenceChangeListener(
        (preference, newValue) -> {
          String engine = (String) newValue;
          // Another engine has other languages and voices. All three are saved together, so that a
          // profile in use changes engine once, rather than first setting the old engine's voice.
          prefs
              .edit()
              .putString(VoiceProfiles.key(id, VoiceProfiles.ENGINE), engine)
              .putString(VoiceProfiles.key(id, VoiceProfiles.LANGUAGE), "")
              .putString(VoiceProfiles.key(id, VoiceProfiles.VOICE), "")
              .apply();
          // Saved already, so these only show the new values.
          enginePref.setValue(engine);
          updateGoogleModelVisibility(engine);
          if (voiceLists != null) {
            voiceLists.showSaved();
            voiceLists.load(engine);
          }
          return false;
        });
  }

  private ListPreference addList(
      Context context, PreferenceScreen screen, String field, int titleResId) {
    ListPreference list = new AccessibilitySuiteListPreference(context);
    list.setKey(VoiceProfiles.key(id, field));
    list.setDefaultValue("");
    list.setTitle(titleResId);
    list.setDialogTitle(titleResId);
    list.setIconSpaceReserved(false);
    screen.addPreference(list);
    return list;
  }

  private void addSeekBar(
      SeekBarPreference seekBar,
      PreferenceScreen screen,
      String field,
      int titleResId,
      int min,
      int max,
      IntFunction<String> toPrefValue) {
    seekBar.setKey(VoiceProfiles.key(id, field) + "_seekbar");
    seekBar.setPersistent(false);
    seekBar.setTitle(titleResId);
    seekBar.setMin(min);
    seekBar.setMax(max);
    seekBar.setIconSpaceReserved(false);
    // Volume, rate and pitch are percentages.
    if (seekBar instanceof AccessibilitySeekBarPreference percentSlider) {
      percentSlider.setValueIsPercent(true);
    }
    seekBar.setOnPreferenceChangeListener(
        (preference, newValue) -> {
          prefs
              .edit()
              .putString(VoiceProfiles.key(id, field), toPrefValue.apply((Integer) newValue))
              .apply();
          return true;
        });
    screen.addPreference(seekBar);
  }

  private void updateSeekBars() {
    if (!VoiceProfiles.ids(prefs).contains(id)) {
      return;
    }
    VoiceProfile profile = profile();
    setSeekBarValue(VoiceProfiles.VOLUME, profile.volume());
    setSeekBarValue(VoiceProfiles.RATE, TextToSpeechSettingsFragment.toPercent(profile.rate()));
    setSeekBarValue(VoiceProfiles.PITCH, TextToSpeechSettingsFragment.toPercent(profile.pitch()));
  }

  /** Shows the speech rate boost, which the reading control also changes. */
  private void updateRateBoost() {
    if (rateBoost != null) {
      rateBoost.setValue(SpeechRateBoost.value(prefs, id));
    }
  }

  private void setSeekBarValue(String field, int value) {
    Preference preference = findPreference(VoiceProfiles.key(id, field) + "_seekbar");
    if (preference instanceof SeekBarPreference bar) {
      bar.setValue(value);
    }
  }

  private void confirmDelete() {
    String name = VoiceProfileNames.nameOf(requireContext(), prefs, id);
    new AlertDialog.Builder(requireContext())
        .setMessage(getString(R.string.voice_profile_delete_confirm, name))
        .setPositiveButton(
            R.string.voice_profile_delete,
            (dialog, which) -> {
              VoiceProfiles.delete(prefs, id);
              requireActivity().getOnBackPressedDispatcher().onBackPressed();
            })
        .setNegativeButton(android.R.string.cancel, null)
        .show();
  }
}
