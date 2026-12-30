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

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceGroup;
import androidx.preference.TwoStatePreference;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.AccessibilityAudioVolumeKeys;
import io.github.aaron_gh.sandfly.screenreader.eventprocessor.SpeechVolumeKeys;
import io.github.aaron_gh.sandfly.screenreader.keyboard.MuteKey;
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuGrants;
import io.github.aaron_gh.sandfly.screenreader.shizuku.ShizukuShell;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import kotlin.Unit;

/** Volume keys: what the volume keys do while SandFly is on. */
public class VolumeKeysFragment extends AdvancedSettingFragment {
  public VolumeKeysFragment() {
    super(R.xml.volume_keys_preferences, R.string.title_pref_volume_keys);
  }

  @Override
  public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    super.onCreatePreferences(savedInstanceState, rootKey);
    setVisible(
        R.string.pref_volume_keys_speech_volume_while_speaking_key,
        AccessibilityAudioVolumeKeys.isSamsung() || SpeechVolumeKeys.isSupported(requireContext()));
    boolean muteKey = MuteKey.isAvailable();
    setVisible(R.string.pref_mute_key_dictates_key, muteKey);
    setVisible(R.string.pref_mute_key_press_key, muteKey);
    TwoStatePreference screenOff = findPreference(getString(R.string.pref_volume_keys_screen_off_key));
    if (screenOff != null) {
      // The root shell process can't load the native helper.
      screenOff.setVisible(
          !FormFactorUtils.isAndroidWear()
              && ShizukuShell.isAvailable(requireContext())
              && !ShizukuShell.usesRoot());
      screenOff.setOnPreferenceChangeListener(
          (preference, value) -> {
            if (!Boolean.TRUE.equals(value)
                || !ShizukuGrants.INSTANCE.isReady()
                || ShizukuGrants.INSTANCE.hasShizukuPermission()) {
              return true;
            }
            ShizukuGrants.INSTANCE.withShizukuPermission(
                allowed -> {
                  if (allowed) {
                    screenOff.setChecked(true);
                  }
                  return Unit.INSTANCE;
                });
            return false;
          });
    }
    TwoStatePreference takeAll = findPreference(getString(R.string.pref_volume_keys_take_all_key));
    if (takeAll != null) {
      showSinglePresses(takeAll.isChecked());
      takeAll.setOnPreferenceChangeListener(
          (preference, newValue) -> {
            showSinglePresses((Boolean) newValue);
            return true;
          });
    }
    ListPreference feedback = findPreference(getString(R.string.pref_volume_change_feedback_key));
    if (feedback == null) {
      return;
    }
    showMediaSwitches(feedback.getValue());
    feedback.setOnPreferenceChangeListener(
        (preference, newValue) -> {
          showMediaSwitches((String) newValue);
          return true;
        });
  }

  /**
   * Shows Volume up press and Volume down press, also those of When the screen is locked, only while
   * SandFly handles every press.
   */
  private void showSinglePresses(boolean takesAll) {
    setVisible(R.string.pref_volume_up_press_key, takesAll);
    setVisible(R.string.pref_volume_down_press_key, takesAll);
    setVisible(R.string.pref_volume_up_press_locked_key, takesAll);
    setVisible(R.string.pref_volume_down_press_locked_key, takesAll);
  }

  /**
   * Shows the media playback switch of the tone and of speech, and the lock screen, interrupt and
   * silent switches of speech, only when {@code value} has it.
   */
  private void showMediaSwitches(@Nullable String value) {
    boolean both = getString(R.string.value_volume_change_feedback_tone_and_spoken).equals(value);
    setVisible(
        R.string.pref_volume_change_tone_during_media_key,
        both || getString(R.string.value_volume_change_feedback_tone).equals(value));
    boolean spoken = both || getString(R.string.value_volume_change_feedback_spoken).equals(value);
    setVisible(R.string.pref_volume_change_speech_during_media_key, spoken);
    setVisible(R.string.pref_volume_change_speech_locked_key, spoken);
    setVisible(R.string.pref_volume_change_interrupts_speech_key, spoken);
    setVisible(R.string.pref_volume_change_silent_while_speaking_key, spoken);
  }

  private void setVisible(int keyResId, boolean visible) {
    Preference preference = findPreference(getString(keyResId));
    if (preference != null) {
      preference.setVisible(visible);
    }
  }

  @Override
  public void onDisplayPreferenceDialog(Preference preference) {
    if (preference instanceof GestureListPreference gesturePreference) {
      GestureListPreference.showCommandList(this, gesturePreference);
    } else {
      super.onDisplayPreferenceDialog(preference);
    }
  }

  @Override
  public void onResume() {
    super.onResume();
    // On a watch the command list is a screen of its own, which changes the command meanwhile.
    PreferenceGroup screen = getPreferenceScreen();
    for (int i = 0; i < screen.getPreferenceCount(); i++) {
      if (screen.getPreference(i) instanceof GestureListPreference preference) {
        preference.refresh();
      }
    }
  }
}
