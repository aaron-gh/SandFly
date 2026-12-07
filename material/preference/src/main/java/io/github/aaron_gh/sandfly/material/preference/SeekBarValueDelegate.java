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

package io.github.aaron_gh.sandfly.material.preference;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.SeekBar;
import androidx.core.view.AccessibilityDelegateCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.RangeInfoCompat;
import androidx.preference.SeekBarPreference;
import java.text.NumberFormat;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * The accessibility of the seek bar of a {@link SeekBarPreference}. The seek bar runs from 0 to the
 * preference's maximum minus its minimum, so accessibility services get the preference's range and
 * value instead, and ACTION_SET_PROGRESS takes a value of the preference. A preference whose value
 * is a percentage, without a state description of its own, says its value as a percentage rather
 * than its position in the range.
 */
final class SeekBarValueDelegate extends AccessibilityDelegateCompat {
  private final SeekBarPreference preference;
  private final boolean valueIsPercent;

  SeekBarValueDelegate(SeekBarPreference preference, boolean valueIsPercent) {
    this.preference = preference;
    this.valueIsPercent = valueIsPercent;
  }

  @Override
  public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfoCompat info) {
    super.onInitializeAccessibilityNodeInfo(host, info);
    if (!(host instanceof SeekBar seekBar)) {
      return;
    }
    int min = preference.getMin();
    int value = min + seekBar.getProgress();
    info.setRangeInfo(
        RangeInfoCompat.obtain(
            RangeInfoCompat.RANGE_TYPE_INT, min, preference.getMax(), value));
    if (valueIsPercent && TextUtils.isEmpty(ViewCompat.getStateDescription(host))) {
      info.setStateDescription(NumberFormat.getPercentInstance().format(value / 100.0));
    }
  }

  @Override
  public boolean performAccessibilityAction(View host, int action, @Nullable Bundle args) {
    String key = AccessibilityNodeInfoCompat.ACTION_ARGUMENT_PROGRESS_VALUE;
    if (action == android.R.id.accessibilityActionSetProgress
        && args != null
        && args.containsKey(key)) {
      Bundle progress = new Bundle(args);
      progress.putFloat(key, args.getFloat(key) - preference.getMin());
      return super.performAccessibilityAction(host, action, progress);
    }
    return super.performAccessibilityAction(host, action, args);
  }
}
