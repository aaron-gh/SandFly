/*
 * Copyright 2025 Google Inc.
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

package com.google.android.accessibility.talkback.preference.base;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.StringRes;
import android.text.TextUtils;
import androidx.preference.Preference;
import com.google.android.accessibility.material.preference.AccessibilitySuitePreferenceCategory;
import com.google.android.accessibility.material.preference.AccessibilitySuiteRadioButtonPreference;
import com.google.android.accessibility.talkback.R;
import com.google.android.accessibility.utils.FeatureSupport;
import com.google.android.accessibility.utils.SharedPreferencesUtils;
import com.google.android.accessibility.utils.material.A11yAlertDialogWrapper;

/** Fragment to customize focus latency. */
public class FocusDelayPrefFragment extends TalkbackBaseFragment {
  /** Tracks whether single-tap activation was automatically enabled for a short Focus delay. */
  public static final String PREF_SINGLE_TAP_AUTO_ENABLED = "pref_single_tap_auto_enabled";

  private AccessibilitySuitePreferenceCategory focusDelayPrefCategory;
  private Context context;
  private SharedPreferences prefs;

  /** Preference items for focus delay. */
  public enum FocusDelayPref {
    // Up to 300, the stored value is 50 ms more than the delay that applies, as in TalkBack; the
    // titles give the delay that applies. See TouchInteractionMonitor.appliedTouchFocusDelay.
    DELAY_60_MS(R.string.value_focus_delay_10ms_no_delay, 60),
    DELAY_75_MS(R.string.value_focus_delay_25ms, 75),
    DELAY_100_MS(R.string.value_focus_delay_50ms, 100),
    DELAY_150_MS(R.string.value_focus_delay_100ms_default, 150),
    DELAY_200_MS(R.string.value_touch_explore_time_out_150ms, 200),
    DELAY_250_MS(R.string.value_touch_explore_time_out_200ms, 250),
    DELAY_300_MS(R.string.value_touch_explore_time_out_250ms, 300),
    DELAY_500_MS(R.string.value_focus_delay_500ms, 500),
    DELAY_750_MS(R.string.value_focus_delay_750ms, 750),
    DELAY_1000_MS(R.string.value_focus_delay_1000ms, 1000),
    DELAY_1500_MS(R.string.value_focus_delay_1500ms, 1500),
    DELAY_2000_MS(R.string.value_focus_delay_2000ms, 2000);

    @StringRes private final int titleId;
    private final int delay;

    FocusDelayPref(int titleId, int delay) {
      this.titleId = titleId;
      this.delay = delay;
    }

    @StringRes
    public int getTitleId() {
      return titleId;
    }

    public int getDelay() {
      return delay;
    }
  }

  public FocusDelayPrefFragment() {
    super(R.xml.focus_delay_preferences);
  }

  @Override
  public CharSequence getTitle() {
    return getText(R.string.title_pref_touch_focus_timeout);
  }

  @Override
  public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    super.onCreatePreferences(savedInstanceState, rootKey);
    context = getContext();

    if (context == null || !FeatureSupport.supportCustomizingFocusIndicator()) {
      return;
    }
    prefs = SharedPreferencesUtils.getSharedPreferences(context);

    initFocusDelayPref();
  }

  @Override
  public boolean onPreferenceTreeClick(Preference preference) {
    if (preference.getParent() != null && preference.getParent().equals(focusDelayPrefCategory)) {
      CharSequence prefTitle = preference.getTitle();
      int oldValue =
          SharedPreferencesUtils.getIntFromStringPref(
              prefs,
              context.getResources(),
              R.string.pref_touch_focus_time_out_key,
              R.string.pref_touch_focus_time_out_default);
      boolean itemChanged = false;
      for (FocusDelayPrefFragment.FocusDelayPref source :
          FocusDelayPrefFragment.FocusDelayPref.values()) {
        if (TextUtils.equals(prefTitle, getString(source.getTitleId()))) {
          itemChanged = oldValue != source.getDelay();
          break;
        }
      }

      if (itemChanged) {
        setFocusDelay(prefTitle);
      }
    }

    return super.onPreferenceTreeClick(preference);
  }

  private void setFocusDelay(CharSequence value) {
    for (FocusDelayPrefFragment.FocusDelayPref source :
        FocusDelayPrefFragment.FocusDelayPref.values()) {
      if (TextUtils.equals(value, getString(source.getTitleId()))) {
        if (source.getDelay() < FocusDelayPref.DELAY_150_MS.getDelay() && !isSingleTapOn()) {
          confirmShortDelay(source, value);
        } else {
          saveFocusDelay(source, value);
        }
        break;
      }
    }
  }

  /**
   * Turns Single-tap activation off again when it was turned on for a Focus delay under 0.1
   * seconds and the delay is now 0.1 seconds or longer.
   */
  public static void restoreSingleTap(Context context, SharedPreferences prefs, int delay) {
    if (delay >= FocusDelayPref.DELAY_150_MS.getDelay()
        && prefs.getBoolean(PREF_SINGLE_TAP_AUTO_ENABLED, false)) {
      prefs
          .edit()
          .putBoolean(context.getString(R.string.pref_single_tap_key), false)
          .remove(PREF_SINGLE_TAP_AUTO_ENABLED)
          .apply();
    }
  }

  private void saveFocusDelay(FocusDelayPref source, CharSequence value) {
    restoreSingleTap(context, prefs, source.getDelay());
    SharedPreferencesUtils.putStringPref(
        prefs,
        context.getResources(),
        R.string.pref_touch_focus_time_out_key,
        String.valueOf(source.getDelay()));
    updateCheckedState(value);
  }

  private boolean isSingleTapOn() {
    return SharedPreferencesUtils.getBooleanPref(
        prefs, context.getResources(), R.string.pref_single_tap_key, R.bool.pref_single_tap_default);
  }

  /**
   * With a delay shorter than 0.1 seconds, the first tap of a double tap is explored, so the
   * double-tap command moves to a single tap on the focused item. Says so, and changes both
   * settings only once confirmed.
   */
  private void confirmShortDelay(FocusDelayPref source, CharSequence value) {
    A11yAlertDialogWrapper.materialDialogBuilder(context)
        .setTitle(R.string.title_pref_touch_focus_timeout)
        .setMessage(getString(R.string.message_focus_delay_single_tap, value))
        .setNegativeButton(android.R.string.cancel, (dialog, which) -> dialog.dismiss())
        .setPositiveButton(
            android.R.string.ok,
            (dialog, which) -> {
              prefs
                  .edit()
                  .putBoolean(getString(R.string.pref_single_tap_key), true)
                  .putBoolean(PREF_SINGLE_TAP_AUTO_ENABLED, true)
                  .apply();
              saveFocusDelay(source, value);
            })
        .setOnDismissListener(dialog -> showSavedDelay())
        .create()
        .show();
  }

  /** Checks the choice of the Focus delay that is saved, as after a cancelled change. */
  private void showSavedDelay() {
    int focusDelay =
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            context.getResources(),
            R.string.pref_touch_focus_time_out_key,
            R.string.pref_touch_focus_time_out_default);
    for (FocusDelayPref source : FocusDelayPref.values()) {
      if (focusDelay == source.getDelay()) {
        updateCheckedState(getString(source.getTitleId()));
        break;
      }
    }
  }

  private void initFocusDelayPref() {
    focusDelayPrefCategory =
        (AccessibilitySuitePreferenceCategory)
            findPreference(getString(R.string.pref_touch_focus_time_out_key));
    int focusDelay =
        SharedPreferencesUtils.getIntFromStringPref(
            prefs,
            context.getResources(),
            R.string.pref_touch_focus_time_out_key,
            R.string.pref_touch_focus_time_out_default);
    for (FocusDelayPrefFragment.FocusDelayPref source :
        FocusDelayPrefFragment.FocusDelayPref.values()) {
      if (focusDelay == source.getDelay()) {
        updateCheckedState(getString(source.getTitleId()));
        break;
      }
    }
  }

  private void updateCheckedState(CharSequence selectedPref) {
    int count = focusDelayPrefCategory.getPreferenceCount();
    for (int i = 0; i < count; i++) {
      AccessibilitySuiteRadioButtonPreference pref =
          (AccessibilitySuiteRadioButtonPreference) focusDelayPrefCategory.getPreference(i);
      boolean shouldCheck = TextUtils.equals(selectedPref, pref.getTitle());
      pref.setChecked(shouldCheck);
    }
  }
}
