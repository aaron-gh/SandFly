/*
 * Copyright (C) 2021 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.github.aaron_gh.sandfly.utils.preference;

import android.os.Bundle;
import android.os.Parcel;
import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentTransaction;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import io.github.aaron_gh.sandfly.utils.PreferenceSettingsUtils;
import io.github.aaron_gh.sandfly.libraries.utils.log.LogUtils;
import io.github.aaron_gh.sandfly.utils.R;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Provides interfaces and common methods for a11y preference activity used. This class inherits
 * {@link BasePreferencesActivity} and provide common functions for a11y preference activity.
 */
public abstract class PreferencesActivity extends BasePreferencesActivity {
  private static final String TAG = "PreferencesActivity";

  // Android ends the process, and with it the screen reader, when the saved state of a stopped
  // activity is larger than its binder buffer takes, about 500 KB.
  private static final int MAX_SAVED_STATE_BYTES = 256 * 1024;

  /**
   * Creates a {@link PreferenceFragmentCompat} when {@link PreferencesActivity} is called, except
   * for Wear.
   */
  protected abstract PreferenceFragmentCompat createPreferenceFragment();

  @Override
  protected void onCreate(@Nullable Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);

    prepareActionBar(/* icon= */ null);

    // Also without Google Play services: this layout keeps the list below the action bar, and
    // without it Android 15 and later draw the first item under the action bar.
    setContentView(R.layout.preference_with_survey);

    // Creates UI for the preferenceFragment created by the child class of BasePreferencesActivity.
    if (!isDefaultFragmentTransactionHandled()) {
      PreferenceFragmentCompat preferenceFragment = createPreferenceFragment();
      // Also after a saved state that dropSavedStateIfTooLarge emptied.
      if (preferenceFragment != null
          && getSupportFragmentManager().findFragmentById(getContainerId()) == null) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(getContainerId(), preferenceFragment, getFragmentTag());
        transaction.commit();
      }
    }
  }

  @Override
  protected void onSaveInstanceState(@NonNull Bundle outState) {
    super.onSaveInstanceState(outState);
    dropSavedStateIfTooLarge(outState);
  }

  /**
   * Empties {@code outState} when it is larger than {@link #MAX_SAVED_STATE_BYTES}, so that the
   * activity opens at its first screen after the process restarts, instead of the process ending
   * as the activity stops. Returns whether it did.
   */
  public static boolean dropSavedStateIfTooLarge(Bundle outState) {
    int size;
    Parcel parcel = Parcel.obtain();
    try {
      parcel.writeBundle(outState);
      size = parcel.dataSize();
    } catch (RuntimeException e) {
      // Android's own write would fail in the same way.
      size = Integer.MAX_VALUE;
    } finally {
      parcel.recycle();
    }
    if (size <= MAX_SAVED_STATE_BYTES) {
      return false;
    }
    LogUtils.w(TAG, "Saved state of %d bytes dropped", size);
    outState.clear();
    return true;
  }

  /**
   * If action-bar "navigate up" button is pressed, end this sub-activity when there is no fragment
   * in the stack. Otherwise, it will go to last fragment.
   */
  @Override
  public boolean onNavigateUp() {
    if (getSupportFragmentManager().getBackStackEntryCount() == 0) {
      // Closes the activity if there is no fragment inside the stack. Otherwise the activity will
      // has a blank screen since there is no any fragment.
      finishAfterTransition();
    } else {
      getSupportFragmentManager().popBackStackImmediate();
    }
    return true;
  }

  @Override
  protected final int getContainerId() {
    return R.id.preference_root;
  }

  /**
   * Finds preference from createPreferenceFragment() called only in onCreate(). gets non-updated
   * preferences, because base class stores only 1 createPreferenceFragment() call.
   */
  public Preference findPreference(String key) {
    return PreferenceSettingsUtils.findPreference(this, key);
  }

  /** The implementation of the activity should supports HaTS survey layout or not. */
  protected boolean supportHatsSurvey() {
    return false;
  }

  /**
   * Gets tag of the fragment(s) are to be used.
   *
   * @return tag of the fragment.
   */
  protected @Nullable String getFragmentTag() {
    return null;
  }
}
