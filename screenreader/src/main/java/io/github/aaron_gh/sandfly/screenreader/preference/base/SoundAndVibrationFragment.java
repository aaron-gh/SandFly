/*
 * Copyright (C) 2020 The Android Open Source Project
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
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.content.SharedPreferences;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.text.TextUtils;
import androidx.fragment.app.FragmentActivity;
import androidx.preference.ListPreference;
import androidx.preference.MultiSelectListPreference;
import androidx.preference.Preference;
import androidx.preference.SeekBarPreference;
import androidx.preference.TwoStatePreference;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.audio.AccessibilityAudioReset;
import io.github.aaron_gh.sandfly.screenreader.audio.AudioDeviceRouter;
import io.github.aaron_gh.sandfly.screenreader.audio.SpeakerDevices;
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuGrants;
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuShell;
import io.github.aaron_gh.sandfly.screenreader.speakerphone.SpeakerphoneSettings;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.PreferenceSettingsUtils;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.output.BluetoothKeepAwake;
import io.github.aaron_gh.sandfly.utils.output.CapturePolicy;
import io.github.aaron_gh.sandfly.utils.output.HapticPatternParser;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Fragment to display sound and vibration settings. */
public class SoundAndVibrationFragment extends SandFlyBaseFragment {
  private static final int PERCENT_MIN = 5;
  private static final int PERCENT_STEP = 5;

  /** Preferences managed by this activity. */
  private SharedPreferences prefs;

  private final int titleResId;

  public SoundAndVibrationFragment() {
    this(R.xml.sound_and_vibration_preferences, R.string.title_pref_sound_and_vibration);
  }

  /** A screen with some of the sound settings, which this class keeps up to date. */
  protected SoundAndVibrationFragment(int xmlResId, int titleResId) {
    super(xmlResId);
    this.titleResId = titleResId;
  }

  @Override
  public CharSequence getTitle() {
    return getText(titleResId);
  }

  /** Listens to shared preference changes and updates the preference items accordingly. */
  private final OnSharedPreferenceChangeListener sharedPreferenceChangeListener =
      (sharedPrefs, key) -> {
        FragmentActivity activity = getActivity();
        if (TextUtils.equals(key, getString(R.string.pref_use_audio_focus_key))) {
          updateTwoStatePreferenceStatus(
              activity, R.string.pref_use_audio_focus_key, R.bool.pref_use_audio_focus_default);
        } else if (TextUtils.equals(key, getString(R.string.pref_soundback_key))) {
          updateTwoStatePreferenceStatus(
              activity, R.string.pref_soundback_key, R.bool.pref_soundback_default);
        } else if (TextUtils.equals(key, getString(R.string.pref_vibration_key))) {
          if (FeatureSupport.isVibratorSupported(getContext())) {
            updateTwoStatePreferenceStatus(
                activity, R.string.pref_vibration_key, R.bool.pref_vibration_default);
          }
        } else if (TextUtils.equals(key, getString(R.string.pref_audio_output_device_key))) {
          updateAudioOutputPreference();
        } else if (TextUtils.equals(key, getString(R.string.pref_speaker_devices_key))) {
          updateSpeakerDevicesPreference();
          updateSpeakerDevicesOutputPreference();
        } else if (TextUtils.equals(key, getString(R.string.pref_speaker_devices_output_key))) {
          updateSpeakerDevicesOutputPreference();
        } else if (TextUtils.equals(key, BluetoothKeepAwake.PREF_DURATION)) {
          updateKeepAwakeNoisePreference();
        }
      };

  /** Updates the settings that use Shizuku when Shizuku starts, stops or allows SandFly. */
  private final Function0<Unit> shizukuStateListener =
      () -> {
        if (isAdded()) {
          updateSpeakerphonePreference();
          updateResetAccessibilityAudioPreference();
        }
        return Unit.INSTANCE;
      };

  private final AudioDeviceCallback audioDeviceCallback =
      new AudioDeviceCallback() {
        @Override
        public void onAudioDevicesAdded(AudioDeviceInfo[] addedDevices) {
          updateAudioOutputPreference();
          updateSpeakerDevicesPreference();
          updateSpeakerDevicesOutputPreference();
        }

        @Override
        public void onAudioDevicesRemoved(AudioDeviceInfo[] removedDevices) {
          updateAudioOutputPreference();
          updateSpeakerDevicesPreference();
          updateSpeakerDevicesOutputPreference();
        }
      };

  /**
   * The speakerphone setting needs a permission that the user grants with adb, and Android only has
   * it from Android 12. Until it is granted, the setting is off, says how to grant it and has an
   * action that copies the command.
   */
  private void updateSpeakerphonePreference() {
    Preference pref = findPreference(getString(R.string.pref_speakerphone_away_from_ear_key));
    if (pref == null) {
      return;
    }
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
      PreferenceSettingsUtils.hidePreference(
          getContext(), getPreferenceScreen(), R.string.pref_speakerphone_away_from_ear_key);
      return;
    }
    boolean granted = SpeakerphoneSettings.INSTANCE.canControlCalls(getContext());
    String command = SpeakerphoneSettings.INSTANCE.grantCommand(getContext());
    // With Shizuku running, turning the setting on grants the permission.
    pref.setEnabled(granted || ShizukuGrants.INSTANCE.isReady());
    pref.setSummary(
        granted
            ? getString(R.string.summary_pref_speakerphone_away_from_ear)
            : getString(R.string.summary_pref_speakerphone_needs_permission, command));
    if (pref instanceof CommandSwitchPreference) {
      CommandSwitchPreference commandPreference = (CommandSwitchPreference) pref;
      commandPreference.setCommand(granted ? null : command);
      commandPreference.setGrant(ShizukuGrants.Grant.MANAGE_ONGOING_CALLS);
      commandPreference.setNeedsGrant(true);
      commandPreference.setOnGrantFinished(
          () -> {
            if (isAdded()) {
              updateSpeakerphonePreference();
            }
          });
    }
  }

  /**
   * Resetting accessibility audio runs as the shell user, through Shizuku. Until Shizuku allows
   * SandFly, the setting shows the adb command that resets it once, and has an action that copies
   * it. Turning it on asks Shizuku to allow SandFly.
   */
  private void updateResetAccessibilityAudioPreference() {
    Preference pref = findPreference(getString(R.string.pref_reset_accessibility_audio_key));
    if (pref == null) {
      return;
    }
    // It works only through Shizuku.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        || !ShizukuShell.isAvailable(requireContext())) {
      PreferenceSettingsUtils.hidePreference(
          getContext(), getPreferenceScreen(), R.string.pref_reset_accessibility_audio_key);
      return;
    }
    boolean allowed = ShizukuShell.INSTANCE.isAllowed();
    String command = AccessibilityAudioReset.INSTANCE.command(requireContext());
    boolean checked = pref instanceof TwoStatePreference && ((TwoStatePreference) pref).isChecked();
    pref.setEnabled(allowed || checked || ShizukuGrants.INSTANCE.isReady());
    pref.setSummary(
        allowed
            ? null
            : getString(R.string.summary_pref_reset_accessibility_audio_needs_shizuku, command));
    if (pref instanceof CommandSwitchPreference) {
      CommandSwitchPreference commandPreference = (CommandSwitchPreference) pref;
      commandPreference.setCommand(allowed ? null : command);
      commandPreference.setOnToggle(
          (on, done) -> {
            if (!on || ShizukuShell.INSTANCE.isAllowed()) {
              done.accept(true);
              return;
            }
            if (!ShizukuGrants.INSTANCE.isReady()) {
              done.accept(false);
              return;
            }
            ShizukuGrants.INSTANCE.withShizukuPermission(
                granted -> {
                  done.accept(granted);
                  if (isAdded()) {
                    updateResetAccessibilityAudioPreference();
                  }
                  return Unit.INSTANCE;
                });
          });
    }
  }

  private void updateAudioOutputPreference() {
    FragmentActivity activity = getActivity();
    if (activity == null) {
      return;
    }
    Preference preference =
        PreferenceSettingsUtils.findPreference(activity, getString(R.string.pref_audio_output_device_key));
    if (preference instanceof ListPreference) {
      ListPreference listPref = (ListPreference) preference;
      // The Audio output device reading control saves the setting while this screen is open.
      String saved =
          SharedPreferencesUtils.getStringPref(
              SharedPreferencesUtils.getSharedPreferences(activity),
              getResources(),
              R.string.pref_audio_output_device_key,
              R.string.pref_audio_output_device_default);
      if (!TextUtils.equals(saved, listPref.getValue())) {
        listPref.setValue(saved);
      }
      AudioDeviceRouter.updatePreference(listPref, activity);
    }
  }

  /** Fills the phone speaker devices with the outputs connected now and those seen before. */
  private void updateSpeakerDevicesPreference() {
    FragmentActivity activity = getActivity();
    if (activity == null) {
      return;
    }
    Preference preference = findPreference(getString(R.string.pref_speaker_devices_key));
    if (!(preference instanceof MultiSelectListPreference)) {
      return;
    }
    MultiSelectListPreference devicesPref = (MultiSelectListPreference) preference;
    List<String> connected = new ArrayList<>();
    AudioManager audioManager = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
    if (audioManager != null) {
      for (AudioDeviceInfo device : audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)) {
        if (AudioDeviceRouter.Companion.isExternalDevice(device)) {
          connected.add(AudioDeviceRouter.Companion.getDeviceDisplayName(device, activity));
        }
      }
    }
    Set<String> chosen = SpeakerDevices.chosen(prefs, activity);
    List<String> choices =
        SpeakerDevices.choices(connected, SpeakerDevices.seen(prefs, activity), chosen);
    CharSequence[] names = choices.toArray(new CharSequence[0]);
    devicesPref.setEntries(names);
    devicesPref.setEntryValues(names);
    devicesPref.setEnabled(!choices.isEmpty());
    if (choices.isEmpty()) {
      devicesPref.setSummary(R.string.summary_pref_speaker_devices_no_devices);
    } else if (chosen.isEmpty()) {
      devicesPref.setSummary(R.string.summary_pref_speaker_devices_none);
    } else {
      devicesPref.setSummary(TextUtils.join(", ", new TreeSet<>(chosen)));
    }
  }

  /** Fills Output with these devices with the outputs connected now. */
  private void updateSpeakerDevicesOutputPreference() {
    FragmentActivity activity = getActivity();
    if (activity == null) {
      return;
    }
    if (findPreference(getString(R.string.pref_speaker_devices_output_key))
        instanceof ListPreference output) {
      SpeakerDevices.updateOutputPreference(output, activity);
    }
  }

  @Override
  public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    super.onCreatePreferences(savedInstanceState, rootKey);
    prefs = SharedPreferencesUtils.getSharedPreferences(getContext());
    setUpPercentSlider(R.string.pref_soundback_volume_seekbar_key_int);
    // The volume is kept as text, as the list it replaced kept it.
    if (findPreference(getString(R.string.pref_soundback_volume_seekbar_key_int))
        instanceof SeekBarPreference volume) {
      volume.setOnPreferenceChangeListener(
          (preference, newValue) -> {
            prefs
                .edit()
                .putString(getString(R.string.pref_soundback_volume_key), newValue.toString())
                .apply();
            return true;
          });
    }
    setUpPercentSlider(R.string.pref_vibration_strength_key);
    if (findPreference(getString(R.string.pref_vibration_strength_key))
        instanceof SeekBarPreference strength) {
      strength.setMin(1);
      strength.setMax(Math.round(HapticPatternParser.MAX_STRENGTH * 100));
    }
    // Apps can set an audio capture policy only from Android 10.
    Preference keepOffCasts = findPreference(CapturePolicy.PREF_KEEP_OFF_CASTS);
    if (keepOffCasts != null && Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
      keepOffCasts.setVisible(false);
    }
    // Only vibrators that vary their strength can play a weaker vibration.
    Vibrator vibrator = getContext().getSystemService(Vibrator.class);
    if (vibrator == null || !vibrator.hasVibrator() || !vibrator.hasAmplitudeControl()) {
      PreferenceSettingsUtils.hidePreference(
          getContext(), getPreferenceScreen(), R.string.pref_vibration_strength_key);
    }
    setUpVibrationType(vibrator);
    updateKeepAwakeNoisePreference();
    setUpAudioDuckingLevel();
  }

  /** Names the Audio ducking level choices: System default, then the media volume kept. */
  private void setUpAudioDuckingLevel() {
    if (!(findPreference(getString(R.string.pref_audio_ducking_level_key))
        instanceof ListPreference level)) {
      return;
    }
    CharSequence[] values = level.getEntryValues();
    CharSequence[] entries = new CharSequence[values.length];
    NumberFormat percent = NumberFormat.getPercentInstance();
    for (int i = 0; i < values.length; i++) {
      String value = values[i].toString();
      entries[i] =
          value.equals(getString(R.string.pref_audio_ducking_level_default))
              ? getString(R.string.value_audio_output_device_default)
              : getString(
                  R.string.value_audio_ducking_level_media_volume,
                  percent.format(Integer.parseInt(value) / 100.0));
    }
    level.setEntries(entries);
  }

  /** Shows Keep-awake noise level only while Keep Bluetooth devices awake isn't off. */
  private void updateKeepAwakeNoisePreference() {
    Preference noise = findPreference(BluetoothKeepAwake.PREF_NOISE);
    if (noise != null) {
      noise.setVisible(
          BluetoothKeepAwake.durationOf(prefs.getString(BluetoothKeepAwake.PREF_DURATION, null))
              != BluetoothKeepAwake.OFF);
    }
  }

  /** Lists only the Vibration types the vibrator can play, and hides the list if there is one. */
  private void setUpVibrationType(@Nullable Vibrator vibrator) {
    if (!(findPreference(getString(R.string.pref_vibration_type_key))
        instanceof ListPreference type)) {
      return;
    }
    List<String> available = HapticPatternParser.availableTypes(vibrator);
    if (available.size() < 2) {
      PreferenceSettingsUtils.hidePreference(
          getContext(), getPreferenceScreen(), R.string.pref_vibration_type_key);
      return;
    }
    String[] values = getResources().getStringArray(R.array.pref_vibration_type_values);
    CharSequence[] names = getResources().getTextArray(R.array.pref_vibration_type_entries);
    List<CharSequence> entries = new ArrayList<>();
    List<CharSequence> entryValues = new ArrayList<>();
    for (int i = 0; i < values.length; i++) {
      if (available.contains(values[i])) {
        entries.add(names[i]);
        entryValues.add(values[i]);
      }
    }
    type.setEntries(entries.toArray(new CharSequence[0]));
    type.setEntryValues(entryValues.toArray(new CharSequence[0]));
    // With no choice made, or one this vibrator cannot play, the most detailed type plays.
    if (type.getValue() == null || !available.contains(type.getValue())) {
      type.setValue(available.get(0));
    }
  }

  /** Sets a slider to go from 5 to 100 percent in steps of 5. */
  private void setUpPercentSlider(int keyResId) {
    if (findPreference(getString(keyResId)) instanceof SeekBarPreference slider) {
      slider.setMin(PERCENT_MIN);
      slider.setMax(100);
      slider.setSeekBarIncrement(PERCENT_STEP);
    }
  }

  private void updateSoundVolumeSlider() {
    if (findPreference(getString(R.string.pref_soundback_volume_seekbar_key_int))
        instanceof SeekBarPreference volume) {
      volume.setValue(
          SharedPreferencesUtils.getIntFromStringPref(
              prefs,
              getResources(),
              R.string.pref_soundback_volume_key,
              R.string.pref_soundback_volume_default));
    }
  }

  @Override
  public void onResume() {
    super.onResume();
    FragmentActivity activity = this.getActivity();
    prefs.registerOnSharedPreferenceChangeListener(sharedPreferenceChangeListener);
    updateSoundVolumeSlider();

    updateTwoStatePreferenceStatus(
        activity, R.string.pref_use_audio_focus_key, R.bool.pref_use_audio_focus_default);
    updateTwoStatePreferenceStatus(
        activity, R.string.pref_soundback_key, R.bool.pref_soundback_default);
    if (FeatureSupport.isVibratorSupported(getContext())) {
      updateTwoStatePreferenceStatus(
          activity, R.string.pref_vibration_key, R.bool.pref_vibration_default);
    }

    updateAudioOutputPreference();
    updateSpeakerDevicesPreference();
    updateSpeakerDevicesOutputPreference();
    updateSpeakerphonePreference();
    updateResetAccessibilityAudioPreference();
    ShizukuGrants.addStateListener(shizukuStateListener);
    Preference audioPref =
        PreferenceSettingsUtils.findPreference(activity, getString(R.string.pref_audio_output_device_key));
    if (audioPref instanceof ListPreference) {
      ListPreference listPref = (ListPreference) audioPref;
      listPref.setOnPreferenceClickListener(
          p -> {
            AudioDeviceRouter.updatePreference(listPref, activity);
            return false;
          });
      listPref.setOnPreferenceChangeListener(
          (p, newValue) -> {
            listPref.setValue((String) newValue);
            AudioDeviceRouter.updatePreference(listPref, activity);
            AudioDeviceRouter router = AudioDeviceRouter.getInstance();
            if (router != null) {
              router.setPreferredDevice((String) newValue);
            }
            return true;
          });
    }

    AudioManager audioManager = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
    if (audioManager != null) {
      audioManager.registerAudioDeviceCallback(audioDeviceCallback, new Handler(Looper.getMainLooper()));
    }
  }

  @Override
  public void onPause() {
    super.onPause();
    ShizukuGrants.removeStateListener(shizukuStateListener);
    prefs.unregisterOnSharedPreferenceChangeListener(sharedPreferenceChangeListener);

    FragmentActivity activity = getActivity();
    if (activity != null) {
      AudioManager audioManager = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
      if (audioManager != null) {
        audioManager.unregisterAudioDeviceCallback(audioDeviceCallback);
      }
    }
  }

  /**
   * Updates the status of preference to on or off after the selector or context menu change the
   * state while the activity is visible.
   *
   * @param activity FragmentActivity which contain Fragments.
   * @param preferenceKeyResId key string id of Preference which likes to find
   * @param preferenceDefaultKeyResId default key string id of Preference which likes to find
   */
  private static void updateTwoStatePreferenceStatus(
      FragmentActivity activity, int preferenceKeyResId, int preferenceDefaultKeyResId) {

    @Nullable Preference preference =
        PreferenceSettingsUtils.findPreference(activity, activity.getString(preferenceKeyResId));
    if (preference instanceof TwoStatePreference) {
      // Make sure that we have the latest value of preference before continuing.
      boolean enabledState =
          SharedPreferencesUtils.getBooleanPref(
              SharedPreferencesUtils.getSharedPreferences(activity.getApplicationContext()),
              activity.getResources(),
              preferenceKeyResId,
              preferenceDefaultKeyResId);

      ((TwoStatePreference) preference).setChecked(enabledState);
    }
  }
}
