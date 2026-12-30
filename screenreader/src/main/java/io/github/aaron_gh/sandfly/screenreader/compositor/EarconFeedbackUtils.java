/*
 * Copyright (C) 2023 Google Inc.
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
package io.github.aaron_gh.sandfly.screenreader.compositor;

import static android.view.View.ACCESSIBILITY_LIVE_REGION_NONE;
import static android.view.accessibility.AccessibilityEvent.TYPE_VIEW_SELECTED;
import static android.view.accessibility.AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED;

import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import androidx.annotation.Nullable;
import androidx.annotation.RawRes;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.RangeInfoCompat;
import io.github.aaron_gh.sandfly.screenreader.R;
import io.github.aaron_gh.sandfly.screenreader.soundthemes.EventSounds;
import io.github.aaron_gh.sandfly.utils.AccessibilityEventUtils;
import io.github.aaron_gh.sandfly.utils.AccessibilityNodeInfoUtils;
import io.github.aaron_gh.sandfly.utils.Role;
import java.util.Locale;

/**
 * Provides earcon, earcon rate and earcon volume values for the event feedback rules to compose
 * {@link EventFeedback}
 */
public final class EarconFeedbackUtils {

  /**
   * Least time between two Progress changed sounds. Apps that report every step of a fast bar,
   * such as a web page's, would otherwise play a stream of them.
   */
  @VisibleForTesting static final long PROGRESS_SOUND_INTERVAL_MS = 250;

  /** When the Progress changed sound last played, in uptime, or 0. Main thread. */
  private static long progressSoundAt = 0;

  /**
   * Returns the progress bar earcon when the progress bar values changes.
   *
   * <p>Note: If the source node is not progress bar, it returns the default value. And {@link
   * TYPE_WINDOW_CONTENT_CHANGED} and {@link TYPE_VIEW_SELECTED} usually inform that progress bar
   * changes.
   */
  @RawRes
  public static int getProgressBarChangeEarcon(
      AccessibilityEvent event, AccessibilityNodeInfoCompat srcNode, Locale preferredLocale) {
    int eventType = event.getEventType();
    if (srcNode == null
        || Role.getRole(srcNode) != Role.ROLE_PROGRESS_BAR
        || (eventType != TYPE_WINDOW_CONTENT_CHANGED && eventType != TYPE_VIEW_SELECTED)) {
      return -1;
    }

    CharSequence eventDescription =
        AccessibilityEventFeedbackUtils.getEventContentDescriptionOrEventAggregateText(
            event, preferredLocale);
    if ((AccessibilityEventUtils.getSource(event) == null
        || srcNode.isFocused()
        || srcNode.isAccessibilityFocused()
        || srcNode.getLiveRegion() != ACCESSIBILITY_LIVE_REGION_NONE)) {
      if (!event.getText().isEmpty() && !srcNode.getText().equals(eventDescription)) {
        return -1;
      }
      // A theme's sound for reaching 100% plays as well, at its own rate.
      if (EventSounds.isSet(R.id.progress_complete)) {
        EventSounds.progressChanged(srcNode.hashCode(), progressPercent(event, srcNode));
      }
      return progressSound(SystemClock.uptimeMillis());
    }
    return -1;
  }

  /**
   * The Progress changed sound for a change of a progress bar at {@code now}, or -1 if it played
   * less than {@link #PROGRESS_SOUND_INTERVAL_MS} before.
   */
  @VisibleForTesting
  static int progressSound(long now) {
    if (progressSoundAt != 0
        && now >= progressSoundAt
        && now - progressSoundAt < PROGRESS_SOUND_INTERVAL_MS) {
      return -1;
    }
    progressSoundAt = now;
    return R.raw.progress_changed;
  }

  /** How far the progress bar {@code srcNode} has got, in percent, or NaN if it can't be told. */
  private static double progressPercent(
      AccessibilityEvent event, AccessibilityNodeInfoCompat srcNode) {
    @Nullable RangeInfoCompat rangeInfo = srcNode.getRangeInfo();
    if (rangeInfo == null) {
      return AccessibilityEventUtils.getProgressPercent(event);
    }
    return (rangeInfo.getType() == RangeInfoCompat.RANGE_TYPE_PERCENT)
        ? rangeInfo.getCurrent()
        : AccessibilityNodeInfoUtils.getProgressPercent(srcNode);
  }

  /**
   * Returns the progress bar earcon rate when the progress bar values changes.
   *
   * <p>Note: If the source node is not progress bar, it returns the default value. And {@link
   * TYPE_WINDOW_CONTENT_CHANGED} and {@link TYPE_VIEW_SELECTED} usually inform that progress bar
   * changes.
   */
  public static double getProgressBarChangeEarconRate(
      AccessibilityEvent event, AccessibilityNodeInfoCompat srcNode) {
    int eventType = event.getEventType();
    if (srcNode == null
        || Role.getRole(srcNode) != Role.ROLE_PROGRESS_BAR
        || (eventType != TYPE_WINDOW_CONTENT_CHANGED && eventType != TYPE_VIEW_SELECTED)) {
      return 1;
    }

    double value = progressPercent(event, srcNode);
    if (!Double.isFinite(value)) {
      return 1;
    }
    return Math.pow(2.0, ((Math.max(0, Math.min(100, value)) / 50.0) - 1));
  }

  /**
   * Returns the progress bar earcon volume when the progress bar values changes.
   *
   * <p>Note: If the source node is not progress bar, it returns the default value. And {@link
   * TYPE_WINDOW_CONTENT_CHANGED} and {@link TYPE_VIEW_SELECTED} usually inform that progress bar
   * changes.
   */
  public static double getProgressBarChangeEarconVolume(
      AccessibilityEvent event, AccessibilityNodeInfoCompat srcNode) {
    int eventType = event.getEventType();
    if (Role.getRole(srcNode) == Role.ROLE_PROGRESS_BAR
        && (eventType == TYPE_WINDOW_CONTENT_CHANGED || eventType == TYPE_VIEW_SELECTED)) {
      return 0.5;
    }
    return 1.0d;
  }

  private EarconFeedbackUtils() {}
}
