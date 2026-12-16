/*
 * Copyright 2010 Google Inc.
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

import static io.github.aaron_gh.sandfly.screenreader.trainingcommon.TrainingUtils.GUP_SUPPORT_PORTAL_URL;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.Preference.OnPreferenceChangeListener;
import androidx.preference.PreferenceGroup;
import androidx.preference.PreferenceScreen;
import androidx.preference.TwoStatePreference;
import io.github.aaron_gh.sandfly.screenreader.preference.PreferencesActivityUtils;
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferencesActivity.HatsRequesterViewModel;
import io.github.aaron_gh.sandfly.screenreader.HatsSurveyRequester;
import io.github.aaron_gh.sandfly.screenreader.HelpAndFeedbackUtils;
import io.github.aaron_gh.sandfly.screenreader.NotificationActivity;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.distribution.Distribution;
import io.github.aaron_gh.sandfly.screenreader.backup.SettingsBackup;
import io.github.aaron_gh.sandfly.screenreader.SandFlyExitController;
import io.github.aaron_gh.sandfly.screenreader.SandFlyService;
import io.github.aaron_gh.sandfly.screenreader.actor.ImageCaptioner;
import io.github.aaron_gh.sandfly.screenreader.preference.base.PreferenceActionHelper.WebPage;
import io.github.aaron_gh.sandfly.screenreader.preference.search.LiveSearch;
import io.github.aaron_gh.sandfly.screenreader.preference.search.SettingsSearch;
import io.github.aaron_gh.sandfly.screenreader.recognition.LiveRecognition;
import io.github.aaron_gh.sandfly.screenreader.sandflyai.SandflyAi;
import io.github.aaron_gh.sandfly.screenreader.sandflyai.SandflyAiFeatures;
import io.github.aaron_gh.sandfly.screenreader.training.OnboardingInitiator;
import io.github.aaron_gh.sandfly.screenreader.training.TutorialInitiator;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.TrainingUtils;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.tv.TvTutorialInitiator;
import io.github.aaron_gh.sandfly.screenreader.trainingcommon.tv.VendorConfigReader;
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreference;
import io.github.aaron_gh.sandfly.utils.FeatureSupport;
import io.github.aaron_gh.sandfly.utils.FormFactorUtils;
import io.github.aaron_gh.sandfly.utils.NetworkUtils;
import io.github.aaron_gh.sandfly.utils.PreferenceSettingsUtils;
import io.github.aaron_gh.sandfly.utils.SettingsUtils;
import io.github.aaron_gh.sandfly.utils.SharedPreferencesUtils;
import io.github.aaron_gh.sandfly.utils.monitor.InputDeviceMonitor;
import java.util.Optional;

/** Fragment that holds the preference of Talkback settings. */
public class SandFlyPreferenceFragment extends SandFlyBaseFragment {
  /** The item that opens the Accessibility screen of the Android settings. */
  public static final String KEY_ANDROID_ACCESSIBILITY_SETTINGS =
      "pref_android_accessibility_settings";

  private Context context;
  private SharedPreferences prefs;
  private SettingsMetricStore settingsMetricStore;

  private Optional<HatsSurveyRequester> hatsSurveyRequester;

  public SandFlyPreferenceFragment() {
    super(R.xml.preferences);
  }

  @Override
  public CharSequence getTitle() {
    return getText(R.string.sandfly_preferences_title);
  }

  /**
   * Loads the preferences from the XML preference definition and defines an
   * onPreferenceChangeListener
   */
  @Override
  public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    super.onCreatePreferences(savedInstanceState, rootKey);

    context = getContext();
    if (context == null) {
      return;
    }

    prefs = SharedPreferencesUtils.getSharedPreferences(context);
    settingsMetricStore = new SettingsMetricStore(context);

    fixListSummaries(getPreferenceScreen());

    HatsRequesterViewModel viewModel =
        new ViewModelProvider(getActivity()).get(HatsRequesterViewModel.class);
    hatsSurveyRequester = Optional.ofNullable(viewModel.getHatsSurveyRequester());
    hatsSurveyRequester.ifPresent(
        listener -> listener.setOnSurveyAvailableListener(() -> updateSurveyOption()));

    assignNewFeaturesIntent();

    if (!BrailleFragment.isSupported(context)) {
      Preference braille = findPreference("pref_braille_screen");
      if (braille != null) {
        braille.setVisible(false);
      }
    }

    // Google Play updates the Google Play build.
    if (Distribution.IS_PLAY) {
      Preference updates = findPreference("pref_updates_screen");
      if (updates != null) {
        updates.setVisible(false);
      }
      // The Google Play build has no root mode.
      Preference shizukuRoot = findPreference("pref_shizuku_root_screen");
      if (shizukuRoot != null) {
        shizukuRoot.setVisible(false);
      }
    }

    // During setup, do not allow user access below settings.
    if (!SettingsUtils.allowLinksOutOfSettings(context)) {
      hidePreference(R.string.pref_manage_labels_key);
    }

    setUpAccessibilitySettings();

    if (!ImageCaptioner.supportsImageCaption(context)) {
      hidePreference(R.string.pref_auto_image_captioning_key);
    }

    if (FormFactorUtils.isAndroidWear()) {
      // A watch keeps the switches of the SandFly menu.
      Preference sandflyMenu = findPreference(getString(R.string.pref_category_manage_context_menu_key));
      if (sandflyMenu != null) {
        sandflyMenu.setFragment(ContextMenuFragment.class.getName());
      }
      // NVDA Remote takes keyboards and is for phones and tablets.
      Preference nvdaRemote = findPreference("pref_nvda_remote_screen");
      if (nvdaRemote != null) {
        nvdaRemote.setVisible(false);
      }
    }
    addSandflyAi();
  }

  /** Finds settings and commands on every settings screen. */
  @Override
  protected LiveSearch createLiveSearch() {
    SettingsSearch.SettingsFinder finder = new SettingsSearch.SettingsFinder(this);
    LiveSearch search =
        new LiveSearch(
            this,
            getString(android.R.string.search_go),
            R.plurals.settings_search_results,
            finder);
    finder.setSearch(search);
    return search;
  }

  /** Opens the Accessibility screen of the Android settings, where the device has one. */
  private void setUpAccessibilitySettings() {
    Preference preference = findPreference(KEY_ANDROID_ACCESSIBILITY_SETTINGS);
    if (preference == null) {
      return;
    }
    Intent intent = TrainingUtils.getAccessibilitySettingsAndHighLightSandFlyIntent();
    if (!isAccessibilitySettingsAvailable(context, intent)) {
      preference.setVisible(false);
      return;
    }
    preference.setIntent(intent);
  }

  /** Whether {@link #KEY_ANDROID_ACCESSIBILITY_SETTINGS} is shown: not during setup. */
  public static boolean isAccessibilitySettingsAvailable(Context context, Intent intent) {
    return SettingsUtils.allowLinksOutOfSettings(context)
        && PreferenceSettingsUtils.canHandleIntent(context, intent);
  }

  /** Adds SandFly AI's screen after AI services, in builds that include it. */
  private void addSandflyAi() {
    SandflyAiFeatures features = SandflyAi.getFeatures();
    if (features == null) {
      return;
    }
    PreferenceScreen screen = getPreferenceScreen();
    Preference aiServices = findPreference(getString(R.string.pref_ai_services_screen_key));
    int order = aiServices != null ? aiServices.getOrder() + 1 : Preference.DEFAULT_ORDER;
    for (int i = 0; i < screen.getPreferenceCount(); i++) {
      Preference preference = screen.getPreference(i);
      if (order != Preference.DEFAULT_ORDER && preference.getOrder() >= order) {
        preference.setOrder(preference.getOrder() + 1);
      }
    }
    AccessibilitySuitePreference ai = new AccessibilitySuitePreference(context);
    ai.setKey("pref_sandfly_ai_screen");
    ai.setPersistent(false);
    ai.setTitle(features.settingsTitle(context));
    ai.setFragment(features.getSettingsFragment());
    ai.setOrder(order);
    screen.addPreference(ai);
    // Remote control, which the controlled phone uses without SandFly Pro, has a screen of its own.
    String remoteFragment = features.getRemoteFragment();
    String remoteTitle = features.remoteTitle(context);
    if (remoteFragment == null || remoteTitle == null) {
      return;
    }
    int remoteOrder = order == Preference.DEFAULT_ORDER ? order : order + 1;
    for (int i = 0; i < screen.getPreferenceCount(); i++) {
      Preference preference = screen.getPreference(i);
      if (preference != ai && remoteOrder != Preference.DEFAULT_ORDER && preference.getOrder() >= remoteOrder) {
        preference.setOrder(preference.getOrder() + 1);
      }
    }
    AccessibilitySuitePreference remote = new AccessibilitySuitePreference(context);
    remote.setKey("pref_sandfly_remote_screen");
    remote.setPersistent(false);
    remote.setTitle(remoteTitle);
    remote.setFragment(remoteFragment);
    remote.setOrder(remoteOrder);
    screen.addPreference(remote);
  }

  @Override
  public void onResume() {
    super.onResume();
    updateSurveyOption();
    updateTtsOverlay();

    // Disable watermark when user enters TalkBack settings.
    disableSandFlyExitWatermark();
  }

  @Override
  public void onDestroyView() {
    super.onDestroyView();
    hatsSurveyRequester.ifPresent(requester -> requester.setOnSurveyAvailableListener(null));
  }

  private void hidePreference(int preferenceKeyId) {
    PreferenceSettingsUtils.hidePreference(context, getPreferenceScreen(), preferenceKeyId);
  }

  private void assignNewFeaturesIntent() {
    final Preference prefNewFeatures =
        findPreferenceByResId(R.string.pref_new_feature_in_talkback_entry_point_key);

    if (prefNewFeatures == null) {
      return;
    }

    if (FormFactorUtils.isAndroidTv() || FormFactorUtils.isAndroidXr()) {
      return;
    }

    Intent newFeatureIntent;
    if (FormFactorUtils.isAndroidWear()) {
      newFeatureIntent =
          NotificationActivity.createStartIntent(
              context,
              R.string.wear_new_feature_page_title,
              R.string.wear_new_feature_page_content,
              Integer.MIN_VALUE,
              R.string.wear_new_feature_page_button_content_description,
              /* url= */ null);
    } else {
      newFeatureIntent = OnboardingInitiator.createOnboardingIntentForSettings(context);
    }
    prefNewFeatures.setIntent(newFeatureIntent);
  }

  private void updateSurveyOption() {
    final Preference prefSurvey =
        findPreferenceByResId(R.string.pref_survey_setting_entry_point_key);

    if (prefSurvey == null) {
      return;
    }

    if (hatsSurveyRequester.isEmpty()) {
      prefSurvey.setVisible(false);
      return;
    }

    if (!hatsSurveyRequester.get().isSurveyAvailable()) {
      prefSurvey.setVisible(false);
      return;
    }

    prefSurvey.setVisible(true);
    prefSurvey.setOnPreferenceClickListener(
        preference -> {
          hatsSurveyRequester.ifPresent(
              requester -> {
                boolean unused = requester.presentCachedSurvey();
              });
          prefSurvey.setVisible(false);
          return true;
        });
  }

  private void updateTtsOverlay() {
    final TwoStatePreference preference =
        (TwoStatePreference) findPreferenceByResId(R.string.pref_tts_overlay_key);
    if (preference == null) {
      return;
    }
    boolean prefValue =
        SharedPreferencesUtils.getBooleanPref(
            prefs,
            context.getResources(),
            R.string.pref_tts_overlay_key,
            context.getResources().getBoolean(R.bool.pref_tts_overlay_default));
    if (prefValue == preference.isChecked()) {
      return;
    }
    preference.setChecked(prefValue);
  }

  /**
   * Since the "%s" summary is currently broken, this sets the preference change listener for all
   * {@link ListPreference} views to fill in the summary with the current entry value.
   */
  private void fixListSummaries(PreferenceGroup group) {
    if (group == null) {
      return;
    }

    final int count = group.getPreferenceCount();

    for (int i = 0; i < count; i++) {
      final Preference preference = group.getPreference(i);

      if (preference instanceof PreferenceGroup) {
        fixListSummaries((PreferenceGroup) preference);
      } else if (preference instanceof ListPreference) {
        // First make sure the current summary is correct, then set the
        // listener. This is necessary for summaries to show correctly
        // on SDKs < 14.
        preferenceChangeListener.onPreferenceChange(
            preference, ((ListPreference) preference).getValue());

        preference.setOnPreferenceChangeListener(preferenceChangeListener);
      }
    }
  }

  private void disableSandFlyExitWatermark() {
    SandFlyService service = SandFlyService.getInstance();
    if (service == null) {
      return;
    }
    SandFlyExitController sandFlyExitController = service.getSandFlyExitController();
    if (sandFlyExitController != null && sandFlyExitController.isSandFlyExitWatermarkShown()) {
      sandFlyExitController.disableSandFlyExitWatermark(service);
    }
  }

  /**
   * Listens for preference changes and updates the summary to reflect the current setting. This
   * shouldn't be necessary, since preferences are supposed to automatically do this when the
   * summary is set to "%s".
   */
  private final OnPreferenceChangeListener preferenceChangeListener =
      new OnPreferenceChangeListener() {
        @Override
        public boolean onPreferenceChange(Preference preference, Object newValue) {
          if (preference instanceof ListPreference && newValue instanceof String) {
            final ListPreference listPreference = (ListPreference) preference;
            final int index = listPreference.findIndexOfValue((String) newValue);
            final CharSequence[] entries = listPreference.getEntries();

            // Ignore Setting speech rate summary.
            if (listPreference
                .getKey()
                .equals(getContext().getString(R.string.pref_speech_rate_key))) {
              return true;
            }

            if (index >= 0 && index < entries.length) {
              preference.setSummary(entries[index].toString().replaceAll("%", "%%"));
            } else {
              preference.setSummary("");
            }
          }

          return true;
        }
      };
}
