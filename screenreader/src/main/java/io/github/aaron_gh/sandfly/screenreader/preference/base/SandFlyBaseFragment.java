/*
 * Copyright (C) 2021 The Android Open Source Project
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
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.preference.Preference;
import androidx.preference.PreferenceGroup;
import androidx.preference.PreferenceScreen;
import io.github.aaron_gh.sandfly.material.preference.AccessibilitySuitePreferenceCategory;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.preference.SandFlyPreferenceFilter;
import io.github.aaron_gh.sandfly.screenreader.preference.search.LiveSearch;
import io.github.aaron_gh.sandfly.screenreader.preference.search.SettingsSearch;
import io.github.aaron_gh.sandfly.utils.preference.BasePreferencesFragment;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Panel holding a set of base fragment for preferences. */
public abstract class SandFlyBaseFragment extends BasePreferencesFragment {
  private static final int INVALID_VALUE = -1;

  private final int xmlResId;

  @Nullable private LiveSearch liveSearch;

  public SandFlyBaseFragment() {
    xmlResId = INVALID_VALUE;
  }

  public SandFlyBaseFragment(int xmlResId) {
    this.xmlResId = xmlResId;
  }

  /**
   * This function is used to get the sub title which the fragment likes to show on app bar. The
   * child class implements this function and will show sub title on app bar. If the child class
   * doesn't implement this function, sub title will not show anything.
   *
   * @return The sub title of the fragment will show on app bar.
   */
  @Override
  public @Nullable CharSequence getSubTitle() {
    return null;
  }

  @Override
  public int getXmlResId() {
    return xmlResId;
  }

  /** Preferences managed by this fragment. */
  @Override
  public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    if (xmlResId != INVALID_VALUE) {
      super.onCreatePreferences(savedInstanceState, rootKey);

      final Context context = getContext();
      if (context == null) {
        return;
      }
      SandFlyPreferenceFilter sandFlyPreferenceFilter = new SandFlyPreferenceFilter(context);
      sandFlyPreferenceFilter.filterPreferences(getPreferenceScreen());
    }
  }

  /**
   * Returns the search field of the screen, which stays above its list, or null for a screen
   * without one. Called once, as the fragment is created, before {@link #onCreatePreferences}.
   */
  @Nullable
  protected LiveSearch createLiveSearch() {
    return null;
  }

  /** Returns the search field that {@link #createLiveSearch} made, or null. */
  @Nullable
  protected LiveSearch getLiveSearch() {
    return liveSearch;
  }

  @Override
  public void onCreate(@Nullable Bundle savedInstanceState) {
    liveSearch = createLiveSearch();
    if (liveSearch != null) {
      liveSearch.restore(savedInstanceState);
    }
    super.onCreate(savedInstanceState);
  }

  @NonNull
  @Override
  public View onCreateView(
      @NonNull LayoutInflater inflater,
      @Nullable ViewGroup container,
      @Nullable Bundle savedInstanceState) {
    View view = super.onCreateView(inflater, container, savedInstanceState);
    LiveSearch search = liveSearch;
    if (search == null) {
      return view;
    }
    LayoutInflater themedInflater = inflater.cloneInContext(requireContext());
    return search.createView(
        view,
        parent -> onCreateRecyclerView(themedInflater, parent, savedInstanceState),
        onCreateAdapter(search.getResultsScreen()));
  }

  @Override
  public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);
    SettingsSearch.showFound(this);
  }

  @Override
  public void onSaveInstanceState(@NonNull Bundle outState) {
    super.onSaveInstanceState(outState);
    if (liveSearch != null) {
      liveSearch.save(outState);
    }
  }

  @Override
  public void onDestroyView() {
    if (liveSearch != null) {
      liveSearch.destroyView();
    }
    super.onDestroyView();
  }

  /**
   * Collapses every category of the screen, and the categories inside them. Call after the
   * preferences have their final visibility.
   */
  protected void collapseCategories() {
    PreferenceScreen screen = getPreferenceScreen();
    if (screen != null) {
      collapseCategories(screen);
    }
  }

  /**
   * Collapses every category of {@code group}, and the categories inside them: for a screen built
   * into a group that then replaces the rows of the screen shown. Call after the preferences have
   * their final visibility.
   */
  protected void collapseCategories(PreferenceGroup group) {
    Context context = getContext();
    if (context == null) {
      return;
    }
    collapseCategories(
        group,
        context.getString(R.string.category_collapsed),
        context.getString(R.string.category_expanded));
  }

  /**
   * Forgets which categories of the screen, and the categories inside them, the user expanded, so
   * that {@link #collapseCategories()} collapses them all. Call before it.
   */
  protected void forgetExpandedCategories() {
    PreferenceScreen screen = getPreferenceScreen();
    if (screen != null) {
      forgetExpandedCategories(screen);
    }
  }

  private static void forgetExpandedCategories(PreferenceGroup group) {
    for (int i = 0; i < group.getPreferenceCount(); i++) {
      if (group.getPreference(i) instanceof AccessibilitySuitePreferenceCategory category) {
        forgetExpandedCategories(category);
        category.forgetExpanded();
      }
    }
  }

  private static void collapseCategories(
      PreferenceGroup group, CharSequence collapsed, CharSequence expanded) {
    for (int i = 0; i < group.getPreferenceCount(); i++) {
      Preference preference = group.getPreference(i);
      if (preference instanceof AccessibilitySuitePreferenceCategory category) {
        collapseCategories(category, collapsed, expanded);
        category.setCollapsible(collapsed, expanded);
      }
    }
  }

  /** Turns a preference on or off, selecting the preference by key-resource-ID. */
  public void setEnabled(Context context, int preferenceKeyResId, boolean enable) {
    Preference preference = findPreference(context.getString(preferenceKeyResId));
    if (preference != null) {
      preference.setEnabled(enable);
    }
  }

  /** Returns the preference associated with the specified resource identifier. */
  public Preference findPreferenceByResId(@StringRes int resId) {
    return findPreference(getString(resId));
  }
}
