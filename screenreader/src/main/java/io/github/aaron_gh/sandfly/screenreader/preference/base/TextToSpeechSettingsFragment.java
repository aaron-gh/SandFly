package io.github.aaron_gh.sandfly.screenreader.preference.base;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import androidx.annotation.StringRes;
import androidx.annotation.VisibleForTesting;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.SeekBarPreference;
import io.github.aaron_gh.sandfly.screenreader.speech.SlowerRepeat;
import io.github.aaron_gh.sandfly.screenreader.speech.SpeechRateBoostNames;
import io.github.aaron_gh.sandfly.screenreader.speech.SpellingRate;
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySeekBarPreference;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.actor.SpeechRateAndPitchActor;
import io.github.aaron_gh.sandfly.screenreader.notifications.NotificationReader;
import io.github.aaron_gh.sandfly.screenreader.notifications.VoiceChoices;
import io.github.aaron_gh.sandfly.screenreader.preference.PreferencesActivityUtils;
import io.github.aaron_gh.sandfly.screenreader.speech.VoiceProfileNames;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.PreferenceSettingsUtils;
import io.github.aaron_gh.sandfly.utils.ServiceStateListener;
import io.github.aaron_gh.sandfly.utils.SettingsUtils;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.material.A11yAlertDialogWrapper;
import io.github.aaron_gh.sandfly.utils.output.EmojiSpeech;
import io.github.aaron_gh.sandfly.utils.output.FailoverTextToSpeech;
import io.github.aaron_gh.sandfly.utils.output.NumberSpeech;
import io.github.aaron_gh.sandfly.utils.output.SpeechEqualizer;
import io.github.aaron_gh.sandfly.utils.output.SpeechRateBoost;
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles;
import io.github.aaron_gh.sandfly.utils.output.VoiceProfiles.VoiceProfile;
import java.text.NumberFormat;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;
import org.checkerframework.checker.nullness.qual.Nullable;

public class TextToSpeechSettingsFragment extends SandFlyBaseFragment {

  private static final int[] SEEK_BAR_KEYS = {
    R.string.pref_speech_volume_seekbar_key_int,
    R.string.pref_speech_rate_seekbar_key_int,
    R.string.pref_speech_pitch_seekbar_key_int,
  };

  private static final String EQUALIZER_SCREEN_KEY = "pref_speech_equalizer_screen";
  private static final String RESET_KEY = "pref_reset_speech_settings";

  private SharedPreferences prefs;

  /** SandFly default's Language and Voice settings, or null if the screen has none. */
  private @Nullable EngineVoiceLists voiceLists;

  private final OnSharedPreferenceChangeListener sharedPreferenceChangeListener =
      (sharedPrefs, key) -> {
        if (TextUtils.equals(key, getString(R.string.pref_speech_rate_key))
            || TextUtils.equals(key, getString(R.string.pref_speech_pitch_key))) {
          updateSeekBarValues();
        } else if (TextUtils.equals(key, SpeechRateBoost.PREF_KEY)) {
          // Changed by the reading control.
          updateRateBoostValue();
        } else if (TextUtils.equals(key, VoiceProfiles.PREF_ACTIVE)) {
          // Switched by a gesture, keyboard shortcut or the Backtalk menu.
          updateVoiceProfileSummary();
        } else if (TextUtils.equals(key, VoiceProfiles.PREF_IDS)) {
          // A profile chosen as the emoji, number or command feedback voice may have been removed.
          setUpEmojiAndNumberVoices();
          setUpCommandFeedbackVoice();
          setUpPopupVoice();
          setUpKeyboardEchoVoice();
        } else if (TextUtils.equals(key, NotificationReader.KEY_COMMAND_VOICE)
            || TextUtils.equals(key, NotificationReader.KEY_POPUP_VOICE)) {
          updateCommandFeedbackOverSpeech();
        } else if (SpeechEqualizer.isKey(key)
            || TextUtils.equals(key, FailoverTextToSpeech.PREF_LOW_LATENCY_AUDIO_KEY)) {
          // Changed by the Equalizer reading controls.
          updateEqualizerSummary();
        } else if (TextUtils.equals(key, FailoverTextToSpeech.PREF_SPEECH_STREAM_KEY)) {
          // Switched by the reading control.
          updateSpeechStreamValue();
        } else if (TextUtils.equals(key, getString(R.string.pref_tts_engine_key))) {
          updateGoogleModelVisibility();
          // Changed by the Speech engine reading control or a settings profile.
          updateVoiceLists();
        } else if (VoiceProfiles.isDefaultVoiceKey(key)) {
          updateVoiceLists();
        }
      };

  public TextToSpeechSettingsFragment() {
    super(R.xml.text_to_speech_preferences);
  }

  @Override
  public CharSequence getTitle() {
    return getText(R.string.title_pref_speech);
  }

  @Override
  public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    super.onCreatePreferences(savedInstanceState, rootKey);
    prefs = SharedPreferencesUtils.getSharedPreferences(requireContext());
    updateGoogleModelVisibility();

    setUpEnginePreference();
    setUpVoiceLists();
    setUpSystemTtsSettingsPreference();
    updateSpeechStreamValue();
    setUpEmojiRate();
    setUpSpellingRate();
    setUpRepeatSlowerBy();
    setUpRateStep();
    if (findPreference(SpeechRateBoost.PREF_KEY) instanceof ListPreference rateBoost) {
      SpeechRateBoostNames.setUp(requireContext(), rateBoost);
    }
    setUpReset();

    setUpSeekBar(
        R.string.pref_speech_volume_seekbar_key_int,
        getResources().getInteger(R.integer.pref_speech_volume_min),
        /* max= */ 100,
        R.string.pref_speech_volume_key,
        Integer::toString);
    setUpSeekBar(
        R.string.pref_speech_rate_seekbar_key_int,
        toPercent(SpeechRateAndPitchActor.RATE_MINIMUM),
        toPercent(SpeechRateAndPitchActor.RATE_MAXIMUM),
        R.string.pref_speech_rate_key,
        TextToSpeechSettingsFragment::fromPercent);
    setUpSeekBar(
        R.string.pref_speech_pitch_seekbar_key_int,
        toPercent(SpeechRateAndPitchActor.PITCH_MINIMUM),
        toPercent(SpeechRateAndPitchActor.PITCH_MAXIMUM),
        R.string.pref_speech_pitch_key,
        TextToSpeechSettingsFragment::fromPercent);
  }

  @Override
  public void onResume() {
    super.onResume();
    prefs.registerOnSharedPreferenceChangeListener(sharedPreferenceChangeListener);
    // The system's default engine, which SandFly default may use, can change while away.
    updateGoogleModelVisibility();
    updateVoiceLists();
    updateSeekBarValues();
    updateVoiceProfileSummary();
    updateEqualizerSummary();
    // Profiles may have been added, renamed or removed on their own screen.
    setUpEmojiAndNumberVoices();
    setUpCommandFeedbackVoice();
    setUpPopupVoice();
    setUpKeyboardEchoVoice();

    boolean serviceActive =
        SandFlyService.getServiceState() == ServiceStateListener.SERVICE_STATE_ACTIVE;
    for (int keyResId : SEEK_BAR_KEYS) {
      setEnabled(requireContext(), keyResId, serviceActive);
    }
  }

  @Override
  public void onPause() {
    super.onPause();
    prefs.unregisterOnSharedPreferenceChangeListener(sharedPreferenceChangeListener);
  }

  @Override
  public void onDestroy() {
    super.onDestroy();
    if (voiceLists != null) {
      voiceLists.shutDown();
    }
  }

  /** Sets up Language and Voice, listing the languages and voices of SandFly default's engine. */
  private void setUpVoiceLists() {
    if (findPreference(VoiceProfiles.PREF_DEFAULT_LANGUAGE) instanceof ListPreference language
        && findPreference(VoiceProfiles.PREF_DEFAULT_VOICE) instanceof ListPreference voice) {
      voiceLists = new EngineVoiceLists(this, prefs, language, voice);
      voiceLists.load(FailoverTextToSpeech.getDefaultVoiceEngine(requireContext()));
    }
  }

  /**
   * Shows SandFly default's language and voice, and lists the voices of its engine again if the
   * engine changed.
   */
  private void updateVoiceLists() {
    if (voiceLists != null) {
      voiceLists.showSaved();
      voiceLists.loadIfChanged(FailoverTextToSpeech.getDefaultVoiceEngine(requireContext()));
    }
  }

  /**
   * Shows the volume speech uses. Before the list, a switch chose between the accessibility and
   * media volumes, and its choice is shown until another is made.
   */
  private void updateSpeechStreamValue() {
    if (findPreferenceByResId(R.string.pref_speech_stream_key) instanceof ListPreference list) {
      list.setValue(FailoverTextToSpeech.chosenSpeechStream(prefs));
    }
  }

  /** Shows Keep Google's newer voice model only while SandFly default speaks with Google's engine. */
  private void updateGoogleModelVisibility() {
    Preference preference = findPreference(FailoverTextToSpeech.PREF_GOOGLE_NEWER_VOICE_MODEL_KEY);
    if (preference == null) {
      return;
    }
    String engine = prefs.getString(getString(R.string.pref_tts_engine_key), "");
    preference.setVisible(
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
            && FailoverTextToSpeech.isGoogleEngine(requireContext(), engine));
  }

  private void setUpEnginePreference() {
    if (!(findPreferenceByResId(R.string.pref_tts_engine_key) instanceof ListPreference enginePref)) {
      return;
    }

    Context context = requireContext();
    List<String> engines = FailoverTextToSpeech.getInstalledTtsEngines(context.getPackageManager());
    CharSequence[] entries = new CharSequence[engines.size() + 1];
    CharSequence[] values = new CharSequence[engines.size() + 1];
    entries[0] = getString(R.string.summary_pref_tts_engine_default);
    values[0] = "";
    for (int i = 0; i < engines.size(); i++) {
      entries[i + 1] = FailoverTextToSpeech.getEngineDisplayName(context, engines.get(i));
      values[i + 1] = engines.get(i);
    }
    enginePref.setEntries(entries);
    enginePref.setEntryValues(values);

    enginePref.setSummaryProvider(
        preference -> {
          CharSequence entry = ((ListPreference) preference).getEntry();
          return (entry == null) ? entries[0] : entry;
        });
    enginePref.setOnPreferenceChangeListener(
        (preference, newValue) -> {
          if (TextUtils.equals(enginePref.getValue(), (String) newValue)) {
            return false;
          }
          // Another engine has other languages and voices.
          VoiceProfiles.saveDefaultEngine(prefs, (String) newValue);
          // Saved already, so this only shows the new value.
          enginePref.setValue((String) newValue);
          updateVoiceLists();
          return false;
        });
  }

  /** Lists the speech voice and the voice profiles, by name, to speak emoji and numbers with. */
  private void setUpEmojiAndNumberVoices() {
    setUpProfileList(EmojiSpeech.PREF_VOICE_PROFILE);
    setUpProfileList(NumberSpeech.PREF_VOICE_PROFILE);
  }

  /** Lists the speech voice and the voice profiles, by name, in the list setting {@code key}. */
  private void setUpProfileList(String key) {
    if (!(findPreference(key) instanceof ListPreference list)) {
      return;
    }
    Map<String, String> names = VoiceProfileNames.names(requireContext(), prefs);
    CharSequence[] entries = new CharSequence[names.size() + 1];
    CharSequence[] values = new CharSequence[names.size() + 1];
    entries[0] = getString(R.string.value_emoji_voice_same);
    values[0] = "";
    int i = 1;
    for (Map.Entry<String, String> name : names.entrySet()) {
      entries[i] = name.getValue();
      values[i] = name.getKey();
      i++;
    }
    list.setEntries(entries);
    list.setEntryValues(values);
    String value = list.getValue();
    if (value == null || list.findIndexOfValue(value) < 0) {
      // A removed profile: the speech voice is used, as the service reads it.
      list.setValue("");
    }
  }

  /**
   * Lists SandFly's voice and the voice profiles, by name, to say the result of commands and text
   * edits with.
   */
  private void setUpCommandFeedbackVoice() {
    if (findPreference(NotificationReader.KEY_COMMAND_VOICE) instanceof ListPreference list) {
      VoiceChoices.setUp(requireContext(), prefs, list, /* notificationVoice= */ false);
      updateCommandFeedbackOverSpeech();
    }
  }

  /** Lists SandFly's voice and the voice profiles, by name, to say popups with. */
  private void setUpPopupVoice() {
    if (findPreference(NotificationReader.KEY_POPUP_VOICE) instanceof ListPreference list) {
      VoiceChoices.setUp(requireContext(), prefs, list, /* notificationVoice= */ false);
      updateCommandFeedbackOverSpeech();
    }
  }

  /** Lists SandFly's voice and the voice profiles, by name, to say keyboard echo with. */
  private void setUpKeyboardEchoVoice() {
    if (findPreference(NotificationReader.KEY_KEYBOARD_ECHO_VOICE) instanceof ListPreference list) {
      VoiceChoices.setUp(requireContext(), prefs, list, /* notificationVoice= */ false);
    }
  }

  /** Read over SandFly's speech applies only while a voice profile is chosen for the feedback. */
  private void updateCommandFeedbackOverSpeech() {
    Preference overSpeech = findPreference(NotificationReader.KEY_COMMAND_OVER_SPEECH);
    if (overSpeech != null) {
      overSpeech.setEnabled(!prefs.getString(NotificationReader.KEY_COMMAND_VOICE, "").isEmpty());
    }
    Preference popupOverSpeech = findPreference(NotificationReader.KEY_POPUP_OVER_SPEECH);
    if (popupOverSpeech != null) {
      popupOverSpeech.setEnabled(!prefs.getString(NotificationReader.KEY_POPUP_VOICE, "").isEmpty());
    }
  }

  /** Lists the emoji speech rates, as percentages of the speech rate. */
  private void setUpEmojiRate() {
    if (!(findPreference(EmojiSpeech.PREF_RATE) instanceof ListPreference list)) {
      return;
    }
    NumberFormat percent = NumberFormat.getPercentInstance();
    CharSequence[] entries = new CharSequence[EmojiSpeech.RATES.length];
    CharSequence[] values = new CharSequence[EmojiSpeech.RATES.length];
    for (int i = 0; i < EmojiSpeech.RATES.length; i++) {
      entries[i] = percent.format(EmojiSpeech.RATES[i] / 100.0);
      values[i] = Integer.toString(EmojiSpeech.RATES[i]);
    }
    list.setEntries(entries);
    list.setEntryValues(values);
    String value = list.getValue();
    if (value == null || list.findIndexOfValue(value) < 0) {
      list.setValue(EmojiSpeech.RATE_DEFAULT);
    }
  }

  /** Lists the spelling speech rates, as percentages of the speech rate. */
  private void setUpSpellingRate() {
    if (!(findPreference(SpellingRate.KEY) instanceof ListPreference list)) {
      return;
    }
    NumberFormat percent = NumberFormat.getPercentInstance();
    CharSequence[] entries = new CharSequence[SpellingRate.PERCENTS.length];
    CharSequence[] values = new CharSequence[SpellingRate.PERCENTS.length];
    for (int i = 0; i < SpellingRate.PERCENTS.length; i++) {
      entries[i] = percent.format(SpellingRate.PERCENTS[i] / 100.0);
      values[i] = Integer.toString(SpellingRate.PERCENTS[i]);
    }
    list.setEntries(entries);
    list.setEntryValues(values);
    String value = list.getValue();
    if (value == null || list.findIndexOfValue(value) < 0) {
      list.setValue(Integer.toString(SpellingRate.PERCENT_DEFAULT));
    }
  }

  /** Lists how much slower Repeat last spoken phrase slower can say the phrase, in percent. */
  private void setUpRepeatSlowerBy() {
    if (!(findPreferenceByResId(R.string.pref_repeat_slower_by_key) instanceof ListPreference list)) {
      return;
    }
    NumberFormat percent = NumberFormat.getPercentInstance();
    CharSequence[] entries = new CharSequence[SlowerRepeat.PERCENTS.length];
    CharSequence[] values = new CharSequence[SlowerRepeat.PERCENTS.length];
    for (int i = 0; i < SlowerRepeat.PERCENTS.length; i++) {
      entries[i] = percent.format(SlowerRepeat.PERCENTS[i] / 100.0);
      values[i] = Integer.toString(SlowerRepeat.PERCENTS[i]);
    }
    list.setEntries(entries);
    list.setEntryValues(values);
    String value = list.getValue();
    if (value == null || list.findIndexOfValue(value) < 0) {
      list.setValue(Integer.toString(SlowerRepeat.PERCENT_DEFAULT));
    }
  }

  private void setUpRateStep() {
    if (!(findPreference(SpeechRateAndPitchActor.PREF_RATE_STEP) instanceof ListPreference list)) {
      return;
    }
    NumberFormat percent = NumberFormat.getPercentInstance();
    int[] steps = SpeechRateAndPitchActor.RATE_STEPS;
    CharSequence[] entries = new CharSequence[steps.length];
    CharSequence[] values = new CharSequence[steps.length];
    for (int i = 0; i < steps.length; i++) {
      entries[i] =
          steps[i] == SpeechRateAndPitchActor.RATE_STEP_RELATIVE
              ? getString(
                  R.string.value_speech_rate_step_relative,
                  percent.format(SpeechRateAndPitchActor.RATE_STEP - 1))
              : percent.format(steps[i] / 100.0);
      values[i] = Integer.toString(steps[i]);
    }
    list.setEntries(entries);
    list.setEntryValues(values);
    String value = list.getValue();
    if (value == null || list.findIndexOfValue(value) < 0) {
      list.setValue(Integer.toString(SpeechRateAndPitchActor.RATE_STEP_RELATIVE));
    }
  }

  /** Shows SandFly default's speech rate boost. */
  private void updateRateBoostValue() {
    if (findPreference(SpeechRateBoost.PREF_KEY) instanceof ListPreference list) {
      list.setValue(SpeechRateBoost.value(prefs, ""));
    }
  }

  /**
   * Names the voice profile in use, if any, since the settings on this screen are Backtalk
   * default's and don't change how a profile sounds.
   */
  private void updateVoiceProfileSummary() {
    Preference preference = findPreferenceByResId(R.string.pref_voice_profiles_screen_key);
    if (preference == null) {
      return;
    }
    VoiceProfile profile = VoiceProfiles.readActive(prefs);
    preference.setSummary(
        (profile == null)
            ? null
            : getString(
                R.string.voice_profile_in_use,
                VoiceProfileNames.nameOf(requireContext(), prefs, profile.id())));
  }

  /**
   * Shows SandFly default's equalizer preset. Watches have no low-latency audio, which the equalizer
   * needs, so they don't show it.
   */
  private void updateEqualizerSummary() {
    Preference preference = findPreference(EQUALIZER_SCREEN_KEY);
    if (preference == null) {
      return;
    }
    if (FormFactorUtils.isAndroidWear()) {
      getPreferenceScreen().removePreferenceRecursively(EQUALIZER_SCREEN_KEY);
      return;
    }
    preference.setSummary(SpeechEqualizerFragment.summary(requireContext(), prefs, ""));
  }

  private void setUpSystemTtsSettingsPreference() {
    Preference preference = findPreferenceByResId(R.string.pref_system_tts_settings_key);
    if (preference == null) {
      return;
    }

    Intent intent = new Intent(SandFlyService.INTENT_TTS_SETTINGS);
    if (FormFactorUtils.isAndroidTv()
        || !SettingsUtils.allowLinksOutOfSettings(requireContext())
        || !PreferenceSettingsUtils.canHandleIntent(requireContext(), intent)) {
      getPreferenceScreen().removePreference(preference);
      return;
    }
    preference.setIntent(intent);
  }

  private void setUpSeekBar(
      @StringRes int seekBarKeyResId,
      int min,
      int max,
      @StringRes int prefKeyResId,
      IntFunction<String> toPrefValue) {
    if (!(findPreferenceByResId(seekBarKeyResId) instanceof SeekBarPreference seekBar)) {
      return;
    }
    seekBar.setMin(min);
    seekBar.setMax(max);
    // Volume, rate and pitch are percentages.
    if (seekBar instanceof AccessibilitySeekBarPreference percentSlider) {
      percentSlider.setValueIsPercent(true);
    }
    seekBar.setOnPreferenceChangeListener(
        (preference, newValue) -> {
          prefs
              .edit()
              .putString(getString(prefKeyResId), toPrefValue.apply((Integer) newValue))
              .apply();
          return true;
        });
  }

  private void updateSeekBarValues() {
    Resources res = getResources();
    setSeekBarValue(
        R.string.pref_speech_volume_seekbar_key_int,
        SharedPreferencesUtils.getIntFromStringPref(
            prefs, res, R.string.pref_speech_volume_key, R.string.pref_speech_volume_default));
    setSeekBarValue(
        R.string.pref_speech_rate_seekbar_key_int,
        toPercent(
            SharedPreferencesUtils.getFloatFromStringPref(
                prefs, res, R.string.pref_speech_rate_key, R.string.pref_speech_rate_default)));
    setSeekBarValue(
        R.string.pref_speech_pitch_seekbar_key_int,
        toPercent(
            SharedPreferencesUtils.getFloatFromStringPref(
                prefs, res, R.string.pref_speech_pitch_key, R.string.pref_speech_pitch_default)));
  }

  private void setSeekBarValue(@StringRes int seekBarKeyResId, int value) {
    if (findPreferenceByResId(seekBarKeyResId) instanceof SeekBarPreference seekBar) {
      seekBar.setValue(value);
    }
  }

  private void setUpReset() {
    Preference reset = findPreference(RESET_KEY);
    if (reset == null) {
      return;
    }
    reset.setOnPreferenceClickListener(
        preference -> {
          A11yAlertDialogWrapper.materialDialogBuilder(requireContext())
              .setTitle(R.string.title_pref_reset_speech_settings)
              .setMessage(R.string.message_reset_speech_settings)
              .setPositiveButton(
                  R.string.reset_button_in_reset_gesture_settings_confirm_dialog,
                  (dialog, which) -> {
                    resetSpeechSettings(requireContext(), prefs);
                    updateSeekBarValues();
                    PreferencesActivityUtils.announceText(
                        getString(R.string.speech_settings_reset), requireContext());
                  })
              .setNegativeButton(android.R.string.cancel, (dialog, which) -> dialog.cancel())
              .create()
              .show();
          return true;
        });
  }

  /**
   * Puts the rate, pitch and volume of SandFly default back to their defaults and makes SandFly
   * default the voice in use. Voice profiles keep their settings.
   */
  @VisibleForTesting
  static void resetSpeechSettings(Context context, SharedPreferences prefs) {
    prefs
        .edit()
        .remove(context.getString(R.string.pref_speech_rate_key))
        .remove(context.getString(R.string.pref_speech_rate_seekbar_key_int))
        .remove(context.getString(R.string.pref_speech_pitch_key))
        .remove(context.getString(R.string.pref_speech_volume_key))
        .remove(SpeechRateBoost.PREF_KEY)
        .putString(VoiceProfiles.PREF_ACTIVE, "")
        .apply();
  }

  static int toPercent(float multiplier) {
    return Math.round(multiplier * 100);
  }

  static String fromPercent(int percent) {
    return Float.toString(percent / 100f);
  }
}
