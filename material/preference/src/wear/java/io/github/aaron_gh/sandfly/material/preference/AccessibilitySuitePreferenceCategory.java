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
import android.util.AttributeSet;
import androidx.preference.Preference;
import io.github.aaron_gh.sandfly.material.preference.compose.ComposePreferenceCategory;
import org.checkerframework.checker.nullness.qual.Nullable;

/** The class is used to inherit the {@link ComposePreferenceCategory} for the wear platform. */
public class AccessibilitySuitePreferenceCategory extends ComposePreferenceCategory {
  public AccessibilitySuitePreferenceCategory(Context context) {
    super(context);
  }

  public AccessibilitySuitePreferenceCategory(Context context, @Nullable AttributeSet attrs) {
    super(context, attrs);
  }

  /** Categories are not collapsible on the wear platform. */
  public void setCollapsible(CharSequence collapsedSummary, CharSequence expandedSummary) {}

  /** Categories are not collapsible on the wear platform. */
  public static void forgetExpanded(Context context, String keyPrefix) {}

  /** Categories are not collapsible on the wear platform. */
  public void forgetExpanded() {}

  public boolean isCollapsed() {
    return false;
  }

  public void setCollapsed(boolean collapsed) {}

  public boolean isHiddenByCollapse(Preference preference) {
    return false;
  }
}
