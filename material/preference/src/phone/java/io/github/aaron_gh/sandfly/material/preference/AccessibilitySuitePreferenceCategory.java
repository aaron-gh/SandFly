/*
 * Copyright (C) 2022 The Android Open Source Project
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
package io.github.aaron_gh.sandfly.material.preference;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import androidx.core.view.AccessibilityDelegateCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat;
import androidx.core.view.accessibility.AccessibilityViewCommand;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceViewHolder;
import java.util.ArrayList;
import java.util.List;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * The class is used to inherit the {@link PreferenceCategory} for the phone platform. A category
 * made collapsible with {@link #setCollapsible} hides its preferences until it is activated. The
 * state is exposed to accessibility services as an expand and collapse action, a button role and a
 * state description, and is kept per category key.
 */
public class AccessibilitySuitePreferenceCategory extends PreferenceCategory {
  private static final String STATE_FILE = "collapsible_categories";
  private static final CategoryDelegate CATEGORY_DELEGATE = new CategoryDelegate();
  private static final AccessibilityViewCommand EXPAND = (view, args) -> toggle(view, false);
  private static final AccessibilityViewCommand COLLAPSE = (view, args) -> toggle(view, true);

  private boolean collapsible;
  private boolean collapsed;
  private boolean enabledByCaller = true;
  private @Nullable CharSequence collapsedSummary;
  private @Nullable CharSequence expandedSummary;
  private final List<Preference> hiddenByCollapse = new ArrayList<>();

  public AccessibilitySuitePreferenceCategory(Context context) {
    super(context);
  }

  public AccessibilitySuitePreferenceCategory(Context context, @Nullable AttributeSet attrs) {
    super(context, attrs);
  }

  /**
   * Makes the category collapsible. It starts collapsed unless the user expanded it before. The
   * summaries describe the state. Call after the preferences in the category have their final
   * visibility.
   */
  public void setCollapsible(CharSequence collapsedSummary, CharSequence expandedSummary) {
    this.collapsedSummary = collapsedSummary;
    this.expandedSummary = expandedSummary;
    collapsible = true;
    collapsed = !loadExpanded();
    if (collapsed) {
      applyCollapsed();
    }
    updateSummary();
  }

  /**
   * Forgets which categories with keys starting with {@code keyPrefix} were expanded, so that they
   * start collapsed.
   */
  public static void forgetExpanded(Context context, String keyPrefix) {
    SharedPreferences store = context.getSharedPreferences(STATE_FILE, Context.MODE_PRIVATE);
    SharedPreferences.Editor editor = null;
    for (String key : store.getAll().keySet()) {
      if (key.startsWith(keyPrefix)) {
        if (editor == null) {
          editor = store.edit();
        }
        editor.remove(key);
      }
    }
    if (editor != null) {
      editor.apply();
    }
  }

  /** Forgets whether the category was expanded, so that it starts collapsed. */
  public void forgetExpanded() {
    SharedPreferences store = stateStore();
    if (store != null && store.contains(getKey())) {
      store.edit().remove(getKey()).apply();
    }
  }

  public boolean isCollapsed() {
    return collapsed;
  }

  /** Whether {@code preference} is hidden only because the category is collapsed. */
  public boolean isHiddenByCollapse(Preference preference) {
    return collapsed && hiddenByCollapse.contains(preference);
  }

  public void setCollapsed(boolean collapsed) {
    if (!collapsible || collapsed == this.collapsed) {
      return;
    }
    this.collapsed = collapsed;
    if (collapsed) {
      applyCollapsed();
    } else {
      for (Preference preference : hiddenByCollapse) {
        preference.setVisible(true);
      }
      hiddenByCollapse.clear();
    }
    saveExpanded(!collapsed);
    updateSummary();
  }

  /** Hides the visible preferences. Preferences shown again while collapsed are hidden again. */
  private void applyCollapsed() {
    for (int i = 0; i < getPreferenceCount(); i++) {
      Preference preference = getPreference(i);
      if (preference.isVisible()) {
        if (!hiddenByCollapse.contains(preference)) {
          hiddenByCollapse.add(preference);
        }
        preference.setVisible(false);
      }
    }
  }

  private boolean hasVisibleChildren() {
    for (int i = 0; i < getPreferenceCount(); i++) {
      if (getPreference(i).isVisible()) {
        return true;
      }
    }
    return false;
  }

  /** Whether the category has anything to expand or collapse. */
  private boolean isToggleable() {
    return collapsible && (!hiddenByCollapse.isEmpty() || hasVisibleChildren());
  }

  private void updateSummary() {
    setSummary(collapsed ? collapsedSummary : expandedSummary);
  }

  private @Nullable SharedPreferences stateStore() {
    return getKey() == null
        ? null
        : getContext().getSharedPreferences(STATE_FILE, Context.MODE_PRIVATE);
  }

  private boolean loadExpanded() {
    SharedPreferences store = stateStore();
    return store != null && store.getBoolean(getKey(), false);
  }

  private void saveExpanded(boolean expanded) {
    SharedPreferences store = stateStore();
    if (store != null) {
      store.edit().putBoolean(getKey(), expanded).apply();
    }
  }

  @Override
  public void onBindViewHolder(PreferenceViewHolder holder) {
    super.onBindViewHolder(holder);
    View view = holder.itemView;
    // The row can be reused for another category, so it names the category it shows now, and its
    // delegate reads the category from it.
    view.setTag(R.id.collapsible_category, collapsible ? this : null);
    // Set before the list wraps the row's delegate in its own after binding. Wrapping the list's
    // delegate instead makes a loop once the row is bound again, as the list then keeps the
    // wrapper as the row's own delegate.
    ViewCompat.setAccessibilityDelegate(view, CATEGORY_DELEGATE);
    // The settings list replaces the row's delegate with its own, which doesn't call this one. The
    // list's delegate asks the category for the node info, and actions kept on the view work with
    // any delegate.
    boolean toggleable = collapsible && isToggleable();
    ViewCompat.replaceAccessibilityAction(
        view,
        AccessibilityActionCompat.ACTION_EXPAND,
        null,
        toggleable && collapsed ? EXPAND : null);
    ViewCompat.replaceAccessibilityAction(
        view,
        AccessibilityActionCompat.ACTION_COLLAPSE,
        null,
        toggleable && !collapsed ? COLLAPSE : null);
    // The state is spoken as the state description, not as the summary text.
    View summaryView = holder.findViewById(android.R.id.summary);
    if (summaryView != null) {
      summaryView.setImportantForAccessibility(
          collapsible ? View.IMPORTANT_FOR_ACCESSIBILITY_NO : View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
    }
    if (collapsible && collapsed) {
      // Hides preferences shown while the category was collapsed.
      applyCollapsed();
    }
  }

  /** Expands or collapses the category bound to {@code view}. Returns whether it could. */
  private static boolean toggle(View view, boolean collapse) {
    @Nullable AccessibilitySuitePreferenceCategory category = CategoryDelegate.categoryOf(view);
    if (category == null || !category.isToggleable()) {
      return false;
    }
    category.setCollapsed(collapse);
    return true;
  }

  /**
   * Adds the button role, the expanded state and the expand or collapse action of {@code category}
   * to {@code info}, when there is something to expand or collapse.
   */
  private static void describe(
      AccessibilitySuitePreferenceCategory category, AccessibilityNodeInfoCompat info) {
    if (!category.isToggleable()) {
      return;
    }
    info.setClassName(Button.class.getName());
    info.addAction(
        category.collapsed
            ? AccessibilityActionCompat.ACTION_EXPAND
            : AccessibilityActionCompat.ACTION_COLLAPSE);
    if (Build.VERSION.SDK_INT >= 36) {
      info.unwrap()
          .setExpandedState(
              category.collapsed
                  ? AccessibilityNodeInfo.EXPANDED_STATE_COLLAPSED
                  : AccessibilityNodeInfo.EXPANDED_STATE_FULL);
    }
  }

  /** Called by the settings list's accessibility delegate for the row of this category. */
  @SuppressWarnings("deprecation")
  @Override
  public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfoCompat info) {
    super.onInitializeAccessibilityNodeInfo(info);
    if (collapsible) {
      describe(this, info);
    }
  }

  /**
   * Exposes the button role, the expanded state and the expand and collapse actions of the
   * category bound to the row, in lists that keep the row's own delegate.
   */
  private static final class CategoryDelegate extends AccessibilityDelegateCompat {
    private static @Nullable AccessibilitySuitePreferenceCategory categoryOf(View host) {
      Object tag = host.getTag(R.id.collapsible_category);
      return tag instanceof AccessibilitySuitePreferenceCategory
          ? (AccessibilitySuitePreferenceCategory) tag
          : null;
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfoCompat info) {
      super.onInitializeAccessibilityNodeInfo(host, info);
      @Nullable AccessibilitySuitePreferenceCategory category = categoryOf(host);
      if (category != null) {
        describe(category, info);
      }
    }
  }

  @Override
  public void setEnabled(boolean enabled) {
    enabledByCaller = enabled;
    super.setEnabled(enabled);
  }

  @Override
  public boolean isEnabled() {
    return collapsible ? enabledByCaller : super.isEnabled();
  }

  @Override
  public boolean isSelectable() {
    return isToggleable() ? enabledByCaller : super.isSelectable();
  }

  @Override
  protected void onClick() {
    if (isToggleable()) {
      setCollapsed(!collapsed);
    } else {
      super.onClick();
    }
  }
}
